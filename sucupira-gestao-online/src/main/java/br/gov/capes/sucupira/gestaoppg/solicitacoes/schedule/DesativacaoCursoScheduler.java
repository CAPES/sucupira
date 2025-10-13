package br.gov.capes.sucupira.gestaoppg.solicitacoes.schedule;


import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.annotation.Resource;
import javax.ejb.Schedule;
import javax.ejb.SessionContext;
import javax.ejb.Singleton;
import javax.inject.Inject;

import org.jboss.weld.context.bound.BoundSessionContext;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoAlteracaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.gestaoppg.negocio.ProgramaHelper;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorScheduler;

/**
 * Bean para fazer a rotina diária de verificação de cursos e programas que desvem ser desativados
 * e para notificar os coordenadores da desativação
 * 
 * @author Caio Cesar
 *
 */
@Singleton
public class DesativacaoCursoScheduler extends ProcessadorScheduler {
	
	@Inject
    private BoundSessionContext sessionContext;
	
	@Resource
	private SessionContext session;
	
	/**
	 * Método programado para rodar diariamente às 0h e 1m mudar a situacao de cursos e programas
	 * e notificar os coordenadores da desativação
	 * 
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	@Schedule(hour="0", minute="1", persistent=false)
	public void checarCursosProgramas() throws DAOException, NegocioException {
		
		sessionContext.associate(session.getContextData());
		sessionContext.activate();
		
		try{
			
			if(verificarPermissaoProcessamentoServidor(ParametroHelper.getInstance().getParametro(ParametrosGerais.SERVIDOR_ENVIO_EMAIL_NOTIFICACAO_CURSO)))
				desativarCursos();
			
		} catch (Exception e) {
			throw new NegocioException(e);
		} finally {
			sessionContext.invalidate();
            sessionContext.deactivate();
		}
	}

	private void desativarCursos() throws DAOException {
		//faz um for sobre todas as solicitações de desativação de curso que foram marcadas para uma data anterior ou igual a atual
		for (SolicitacaoCoordenador solicitacao : getDao(SolicitacaoCoordenadorDao.class).findDesativacao()) {
			
			List<SolicitacaoAlteracaoCurso> solAteracaoCurso = (List<SolicitacaoAlteracaoCurso>) solicitacao.getSolicitacaoAlteracaoCurso();
			
			List<Curso> cursos = new ArrayList<Curso>();
			Programa programa = null;
			
			/*
			 * Desativação dos cursos
			 * 
			 */
			if(!solAteracaoCurso.isEmpty())
				programa = getGenericDao().findByPrimaryKey(Programa.class, solAteracaoCurso.get(0).getCurso().getPrograma().getId());
			
			for(SolicitacaoAlteracaoCurso solCurso : solicitacao.getSolicitacaoAlteracaoCurso()) {
				Curso curso = solCurso.getCurso();
				SituacaoCurso situacaoCurso = new SituacaoCurso();
				situacaoCurso.setCurso(curso);
				
				situacaoCurso.setDataAlteracaoSituacao(new Date());
				
				situacaoCurso.setDataCadastro(new Date());
				situacaoCurso.setTipoSituacao(getGenericDao().findByPrimaryKey(TipoSituacao.class, TipoSituacao.EM_DESATIVACAO));
				getGenericDao().persist(situacaoCurso, "WEBSUCUPIRA", new Date());
				curso.setSituacaoCurso(situacaoCurso);
				
				getGenericDao().persist(curso, "WEBSUCUPIRA", new Date());
				cursos.add(curso);
				
			}
			
			/*
			 * desativação do Programa.
			 */
			TipoSituacao tipoSituacao = ProgramaHelper.situacaoProgramaDeAcordoComSituacaoDosCursos(programa, cursos,true);
			
			SituacaoPrograma situacao = new SituacaoPrograma();		
			situacao.setPrograma(programa);
			situacao.setDataAlteracaoSituacao(new Date());
			situacao.setDhUltimaAlteracao(new Date());
			situacao.setDataCadastro(new Date());
			situacao.setDsUsuarioUltimaAlteracao("WEBSUCUPIRA");
			situacao.setTipoSituacao(tipoSituacao);
			
			programa.setSituacaoPrograma(situacao);
			
			if(situacao != null)
				getGenericDao().persist(situacao, "WEBSUCUPIRA", new Date());
			
			getGenericDao().persist(programa, "WEBSUCUPIRA", new Date());
		}
	}
	
	

}
