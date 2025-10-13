package br.gov.capes.sucupira.gestaoppg.solicitacoes.schedule;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.annotation.Resource;
import javax.ejb.Lock;
import javax.ejb.LockType;
import javax.ejb.Schedule;
import javax.ejb.SessionContext;
import javax.ejb.Singleton;
import javax.inject.Inject;

import org.jboss.weld.context.bound.BoundSessionContext;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.seguranca.dominio.Usuario;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoAlteracaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoAlteracaoCursoDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio.ProcessadorInicioFuncionamentoCurso;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio.ProcessadorSolicitacaoAlteracaoProgCurso;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorScheduler;

/**
 * Schedule responsável por alterar as situações de programas e cursos
 * a partir das solicitações de inicio de funcionamento e mudança de início de funcionamento 
 * @author Jusabe Samuel
 */
@Singleton
public class MudancaDataInicioProgramaCursoScheduler extends ProcessadorScheduler{

	@Inject
    private BoundSessionContext sessionContext;
	
	@Resource
	private SessionContext session;
	
	@Inject
	private SolicitacaoAlteracaoCursoDao solicitacaoAlteracaoCursoDao;
	
	@Inject
	private ProcessadorSolicitacaoAlteracaoProgCurso processadorSolicitacaoAlteracaoProgCurso;
	
	@Inject 
	private ProcessadorInicioFuncionamentoCurso processadorInicioFuncionamentoCurso;
	
	@Inject
	private InfoUsuarioBean infoUsuarioBean;
	
	private AtomicBoolean busy = new AtomicBoolean(false);
	
	@Schedule(hour="0", minute="5", persistent=false)
	@Lock(LockType.READ)
	public void run() throws Exception{
		
		if (!busy.compareAndSet(false, true)) {
            return;
        }
		
		if(!verificarPermissaoProcessamentoServidor(ParametroHelper.getInstance().getParametro(ParametrosGerais.SERVIDOR_ENVIO_EMAIL_NOTIFICACAO_CURSO))) {
			return;
		}
			
		sessionContext.associate(new HashMap<String, Object>());
		sessionContext.activate();
		
		Usuario u = new Usuario();
		u.setLogin("WEBSUCUPIRA");
		UsuarioSucupira us = new UsuarioSucupira(u);
		infoUsuarioBean.newUsuario(us);
		
		
		List<SolicitacaoAlteracaoCurso> solicitacaoAtual = new ArrayList<>(Arrays.asList(new SolicitacaoAlteracaoCurso()));
		try{

			//Busca as solicitações de INICIO_FUNCIONAMENTO_CURSO que não foram executadas ainda com base na data de hoje
			List<SolicitacaoAlteracaoCurso> solicitacoesInicioFuncionamentoCurso = solicitacaoAlteracaoCursoDao.findGeral(TipoSolicitacao.INICIO_FUNCIONAMENTO_CURSO, StatusSolicitacao.HOMOLOGADA, true, true);
			if(!solicitacoesInicioFuncionamentoCurso.isEmpty()){
				processadorInicioFuncionamentoCurso.executarSolicitacao(solicitacoesInicioFuncionamentoCurso,  solicitacaoAtual);
			}
			
			//Busca as solicitações de MUDANCA_DATA_INICIO_CURSO que não foram executadas ainda com base na data de hoje
			List<SolicitacaoAlteracaoCurso> solicitacoesMudancaDataInicioCurso = solicitacaoAlteracaoCursoDao.findGeral(TipoSolicitacao.MUDANCA_DATA_INICIO_CURSO, StatusSolicitacao.HOMOLOGADA, true, true);
			if(!solicitacoesMudancaDataInicioCurso.isEmpty()){
				processadorSolicitacaoAlteracaoProgCurso.executarSolicitacaoAlteracaoDataCurso(solicitacoesMudancaDataInicioCurso);
			}
		}
		catch (Exception ex) {
			handleErro(solicitacaoAtual.get(0), ex);
			throw ex;
		}
		finally {
			busy.set(false);
			sessionContext.invalidate();
            sessionContext.deactivate();
		}
	}
	
	private void handleErro(SolicitacaoAlteracaoCurso solicitacaoCurso, Exception ex) throws DAOException {
		if(ValidatorUtil.isEmpty(solicitacaoCurso) || ValidatorUtil.isEmpty(solicitacaoCurso.getSolicitacao()))
			return;
		
		SolicitacaoCoordenador solicitacao = getDao(SolicitacaoCoordenadorDao.class).findByPrimaryKey(solicitacaoCurso.getSolicitacao());
		PessoaFisica pessoa = getDao(PessoaDao.class).findPessoaByIdentificadorRegistrado(solicitacao.getDsUsuarioUltimaAlteracao(), TipoIdentificadorRegistrado.CPF);
		CorreioEletronico ce = getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(pessoa.getId());
		String contato = ce.getDsCorreioEletronico();
		
		String assunto = "[ERRO] Homologação de processamento de Início de Curso";
		String conteudo = 
				"Caro Gestor DAV,<br><br>" +
						"Ocorreu um erro no processamento da Homologação da Solicitação de Início de Funcionamento de Curso, com os seguintes dados:<br><br>" +
						"Instituição de Ensino: <b>" + solicitacao.getIes().getNmPessoa() + "</b><br>" +
						"Programa: <b>" + solicitacao.getPrograma().getDescricao() + "</b><br>" +
						"Cursos: <b>" + solicitacao.getDescricaoCursos() + "</b><br>" +
						"Data da Solicitação: <b>" + StringUtil.formataData(solicitacao.getDataSolicitacao()) + "</b><br>" ;
		
		enviarEmail(contato, assunto,  conteudo);
		
	}
}
