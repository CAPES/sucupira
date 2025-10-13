package br.gov.capes.sucupira.pcn.negocio.concluirProposta;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;
import javax.ejb.Asynchronous;
import javax.ejb.EJB;
import javax.ejb.LocalBean;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.ejb.TransactionManagement;
import javax.ejb.TransactionManagementType;
import javax.inject.Inject;
import javax.persistence.NoResultException;
import javax.transaction.SystemException;
import javax.transaction.UserTransaction;

import org.jboss.weld.context.bound.BoundSessionContext;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.SolicitacaoAlteracaoCursoAdapter;
import br.gov.capes.comum.ppg_pcn.adapter.negocio.IProcessadorConcluirProposta;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.RecursoAvaliacaoPropostaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.RecursoAvaliacaoProposta;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoAlteracaoCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaAreaConcentracao;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.exception.concluirproposta.ConcluirPropostaException;
import br.gov.capes.sucupira.pcn.exception.concluirproposta.ConcluirPropostaNegocioException;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorPropostaPrograma;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador responsável por executar todos os passos da conclusão de uma proposta. 
 * @author Jusabe Samuel
 */
@LocalBean
@Stateless
@TransactionManagement(TransactionManagementType.BEAN)
public class ProcessadorConcluirProposta extends ProcessadorSucupira implements IProcessadorConcluirProposta{

	@Resource
	private UserTransaction userTransaction;
	
	@Resource
    private SessionContext sessionContext;
	
	@Inject
    private BoundSessionContext boundSessionContext;
	
	@EJB
	private ProcessadorConcluirPropostaPrograma processadorConcluirPropostaPrograma;
	
	@EJB
	private ProcessadorConcluirPropostaProgramaInstituicaoEnsino processadorConcluirPropostaProgramaInstituicaoEnsino;
	
	@EJB
	private ProcessadorConcluirPropostaDisciplina processadorConcluirPropostaDisciplina;
	
	@EJB
	private ProcessadorConcluirPropostaDocente processadorConcluirPropostaDocente;
	
	@EJB
	private ProcessadorConcluirPropostaLinhaPesquisa processadorConcluirPropostaLinhaPesquisa;

	@EJB
	private ProcessadorConcluirPropostaCoordenador processadorConcluirPropostaCoordenador;
	
	@EJB
	private ProcessadorPropostaPrograma processadorProposta;
	
	@Inject
	private RecursoAvaliacaoPropostaDao recursoPropostaDao;
	
	@Inject
	private FichaAvaliacaoPropostaDao fichaAvaliacaoPropostaDao;
	
	/**
	 * Ponto de entrada para processar a conclusão da proposta
	 * @param fichasPropostas
	 * @param usuario
	 * @param reconsideracao
	 * @throws Exception
	 */
	@Override
	@Asynchronous
	@TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
	public void processarConclusao(List<?> fichas, UsuarioSucupira usuario, boolean reconsideracao) throws Exception{
		
		List<AbstractFichaAvaliacao> fichasPropostas = (List<AbstractFichaAvaliacao>) fichas;
		try {
			
			activateSessionContext(usuario);
			
			//Está sendo recuperado logo o email do usuário, pois quando ocorre alguma exceção
			//a transação é invalidada e não consegue mais realizar consultas
			String emailPrincipalUsuarioLogado = getDao(CorreioEletronicoDao.class).findEmailPrincipal(getUsuarioLogado().getId());
			
			try{
			
				List<FichaAvaliacaoProposta> fichasValidas = validatePropostasPrograma(fichasPropostas);
				
				Map<PropostaPrograma, List<String>> mapaPropostaMensagens = new HashMap<PropostaPrograma, List<String>>();
	
				List<PropostaPrograma> propostasConcluidas = concluirPropostasPrograma(fichasValidas, reconsideracao, mapaPropostaMensagens, emailPrincipalUsuarioLogado);
				
				enviarEmailSucesso(propostasConcluidas, mapaPropostaMensagens, emailPrincipalUsuarioLogado);
			
			}catch(Exception e){
				
				PropostaPrograma propostaComErro = null;
				if(e instanceof ConcluirPropostaException){
					ConcluirPropostaException concluirException = (ConcluirPropostaException)e;
					propostaComErro = concluirException.getPropostaPrograma();
				}
				
				enviarEmailErroConcluirProposta(e, propostaComErro, emailPrincipalUsuarioLogado);
				
				e.printStackTrace();
				throw e;
			}
			
		}finally{
			
			deactivateSessionContext();
			
		}
	}

	/**
	 * Valida cada proposta passada e retorna a lista de fichas válidas para conclusão
	 * @param fichasPropostas
	 * @return
	 * @throws ConcluirPropostaNegocioException
	 */
	private List<FichaAvaliacaoProposta> validatePropostasPrograma(List<AbstractFichaAvaliacao> fichasPropostas) throws ConcluirPropostaNegocioException {
		List<FichaAvaliacaoProposta> fichasValidas = new ArrayList<FichaAvaliacaoProposta>();
		
		for(AbstractFichaAvaliacao afa : fichasPropostas){
			FichaAvaliacaoProposta fichaAvaliacao = getGenericDao().findByPrimaryKey(FichaAvaliacaoProposta.class, afa.getId());
			validarProposta(fichaAvaliacao.getProposta());
			fichasValidas.add(fichaAvaliacao);
		}
		
		return fichasValidas;
	}

	/**
	 * Conclui todas as propostas válidas previamente verificadas
	 * @param fichasValidas
	 * @param reconsideracao
	 * @param mapaPropostaMensagens
	 * @return
	 * @throws Exception
	 */
	private List<PropostaPrograma> concluirPropostasPrograma(List<FichaAvaliacaoProposta> fichasValidas, boolean reconsideracao, Map<PropostaPrograma, List<String>> mapaPropostaMensagens, String emailPrincipalUsuarioLogado) throws Exception {

		List<PropostaPrograma> propostasConcluidas = new ArrayList<PropostaPrograma>();
		
		Map<PropostaAreaConcentracao, AreaConcentracaoPrograma> mapaPropostaAreaConcentracao =  new HashMap<PropostaAreaConcentracao, AreaConcentracaoPrograma>();
		
		userTransaction.setTransactionTimeout(10*60);
		
		for(FichaAvaliacaoProposta fichaAvaliacao : fichasValidas){	
			
			try{
				
				userTransaction.begin();
				
					processadorConcluirPropostaDocente.cadastrarPessoasDocente(fichaAvaliacao.getProposta(), false);
				
				userTransaction.commit();
				
				userTransaction.begin();
				
					Programa programa = processadorConcluirPropostaPrograma.cadastrarProgramaCurso(fichaAvaliacao, reconsideracao, mapaPropostaAreaConcentracao, false);
					
					processadorConcluirPropostaProgramaInstituicaoEnsino.cadastrarProgramaInstituicaoEnsino(fichaAvaliacao.getProposta(), programa);
					
					processadorProposta.atualizarSituacao(fichaAvaliacao.getProposta(), TipoSituacaoProposta.PROPOSTA_RECOMENDADA);
					
					processadorConcluirPropostaCoordenador.cadastrarCoordenador(fichaAvaliacao.getProposta(), programa);
					
					propostasConcluidas.add(fichaAvaliacao.getProposta());
					
				userTransaction.commit();
				
			}catch(Exception e){
				userTransaction.rollback();

				//Manda um email com as propostas que foram salvas com sucesso
				if(isNotEmpty(propostasConcluidas)){
					enviarEmailSucesso(propostasConcluidas, mapaPropostaMensagens, emailPrincipalUsuarioLogado);
				}

				//Se for ConcluirPropostaException então propaga a exceção
				if(e instanceof ConcluirPropostaException){
					throw e;
				}

				//Mas se for qualquer outra exceção, então encapsula dentro de uma ConcluirPropostaException
				throw new ConcluirPropostaException(fichaAvaliacao.getProposta(), e);
				
			}
			
		}
		
		return propostasConcluidas;
	}
	
	/**
	 * Realiza a persistência das entidades AreaConcentracao, LinhaPesquisa, Docente e Disciplina para a proposta informada.
	 * @throws SystemException 
	 * @throws ConcluirPropostaException 
	 */
	public void finalizaConclusaoProposta(SolicitacaoAlteracaoCursoAdapter solAltCurso) throws Exception{
		
		SolicitacaoAlteracaoCurso solicitacao = (SolicitacaoAlteracaoCurso) solAltCurso;
		Curso curso = solicitacao.getCurso();
		Programa programa= curso.getPrograma();
		FichaAvaliacaoProposta fichaAvaliacao = null;
		Map<PropostaAreaConcentracao, AreaConcentracaoPrograma> mapaPropostaAreaConcentracao =  new HashMap<PropostaAreaConcentracao, AreaConcentracaoPrograma>();
		Map<PropostaPrograma, List<String>> mapaPropostaMensagens = new HashMap<PropostaPrograma, List<String>>();
		
		try {
			fichaAvaliacao = (FichaAvaliacaoProposta) fichaAvaliacaoPropostaDao.findFichaBySolicitacaoAlteracaoCurso(solAltCurso.getId());
		}
		catch(NoResultException ex) {
			throw new NegocioException("Não é possível realizar a homologação, pois o programa não possui uma Proposta de Curso Novo associada.");
		}
		
		userTransaction.setTransactionTimeout(10*60);
		
		try{
			
			userTransaction.begin();
			
				processadorConcluirPropostaDocente.cadastrarPessoasDocente(fichaAvaliacao.getProposta(), true);
			
			userTransaction.commit();
			
			userTransaction.begin();
				
				processadorConcluirPropostaPrograma.saveAreaConcentracaoPrograma(fichaAvaliacao, programa, mapaPropostaAreaConcentracao);
				
				processadorConcluirPropostaLinhaPesquisa.cadastrarLinhas(fichaAvaliacao.getProposta(), programa, mapaPropostaAreaConcentracao);
				
				processadorConcluirPropostaDisciplina.cadastrarDisciplinas(fichaAvaliacao.getProposta(), programa, mapaPropostaAreaConcentracao);
				
				List<Docente> docentesCadastrados = processadorConcluirPropostaDocente.cadastrarDocentes(fichaAvaliacao.getProposta(), programa, mapaPropostaMensagens);
			
			userTransaction.commit();
			
			userTransaction.begin();
			
				processadorConcluirPropostaDocente.cadastrarVinculosDocente(docentesCadastrados);
			
			userTransaction.commit();
			
		}catch(Exception e){
			userTransaction.rollback();

			//Se for ConcluirPropostaException então propaga a exceção
			if(e instanceof ConcluirPropostaException){
				throw e;
			}

			//Mas se for qualquer outra exceção, então encapsula dentro de uma ConcluirPropostaException
			throw new ConcluirPropostaException(fichaAvaliacao.getProposta(), e);	
		}
	}

	/**
	 * Valida as regras de negócio sobre a proposta que será finalizada
	 * @param proposta
	 * @return
	 * @throws NegocioException
	 */
	private void validarProposta(PropostaPrograma proposta) throws ConcluirPropostaNegocioException{
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		if (ValidatorUtil.isNotEmpty(proposta.getPrograma())){

			List<Curso> cursos = getDao(CursoDao.class).findAtivosByPrograma(proposta.getPrograma().getId(), true);
			if (cursos.size() == 2){
				erros.addErro("O programa vinculado a proposta "+proposta.getNumeroAno()+" já possui todos os cursos possíveis para sua modalidade.");
			}
			
		} else {
			
			Programa p = getDao(ProgramaDao.class).findProgramaByPropostaPrograma(proposta.getId());
			if (ValidatorUtil.isNotEmpty(p)){
				erros.addErro("A proposta "+proposta.getNumeroAno()+" já foi tranformada em um programa.");
			}
			
		}
		
		for (PropostaCurso pCurso : proposta.getPropostasCurso()) {
			if ((proposta.getModalidade().isAcademica() && pCurso.getGrauAcademico().isGrauModalidadeProfissional())
				|| (proposta.getModalidade().isProfissional() && pCurso.getGrauAcademico().isGrauModalidadeAcademica())){
				erros.addErro("A proposta apresenta modalidade "+proposta.getModalidade().getNome()+" e curso de outra modalidade.");
				break;
			}
		}
		
		RecursoAvaliacaoProposta recurso = recursoPropostaDao.findByPropostaPrograma(proposta.getId());
		if (ValidatorUtil.isNotEmpty(recurso) && !recurso.isPublicado())
			erros.addErro("Existe um recurso ("+recurso.getNumeroAno()+") na situação '"+recurso.getStatusRecurso().getTitulo()+"' criado para essa proposta.");
		
		if (!erros.isEmpty()){
			throw new ConcluirPropostaNegocioException(proposta, erros);
		}
	}
	
	/**
	 * Envia um email informando as propostas que concluiram com sucesso.
	 * @param propostasConcluidas
	 * @param msg
	 */
	private void enviarEmailSucesso(List<PropostaPrograma> propostasConcluidas, Map<PropostaPrograma, List<String>> msg, String emailPrincipalUsuarioLogado) {
		
		if (!propostasConcluidas.isEmpty()){
			
			StringBuilder builder = new StringBuilder();
			
			builder.append("Prezado(a) Gestor(a) DAV,<br><br>");
			builder.append("O processo de finalização das propostas foi concluído com sucesso! Segue abaixo a relação das propostas finalizadas: <br><br>");
			
			for (PropostaPrograma p : propostasConcluidas){
				builder.append("<p>"+p.getNumeroAno()+"</p>");
				if (msg.containsKey(p)){
					builder.append("<ul> Observações");
					for (String msgs : msg.get(p)){
						builder.append("<li>"+msgs+"</li>");
					}
					builder.append("</ul>");
				}
			}
			builder.append("<br><br>");
			builder.append("Para visualizar o programa gerado, basta acessar: <br>");
			builder.append("<b>Painel de Módulos</b> > <b>Gestão da Avaliação de Cursos Novos</b> > <b>Resultados</b> > <b>Concluir Propostas Recomendadas</b> > <b>Avaliação ou Recomendação</b>. <br>");
			builder.append("Realizar a consulta marcando a opção 'Trazer Propostas Transformadas em Programas'.<br>");
			builder.append("Clicar no ícone 'Visualizar Programa'.");
			
			if(isNotEmpty(emailPrincipalUsuarioLogado)){
				enviarEmail(emailPrincipalUsuarioLogado, "Finalização de Propostas", builder.toString());
			}
		}
		
	}

	/**
	 * Envia o email de erro caso algum erro tenha acontecido
	 * @param exception 
	 * @param usuario
	 * @param exception
	 */
	private void enviarEmailErroConcluirProposta(Exception exception, PropostaPrograma propostaPrograma, String emailPrincipalUsuarioLogado) {
		
		if(exception instanceof ConcluirPropostaException){
			
			ConcluirPropostaException concluirException = (ConcluirPropostaException)exception;
			
			if(concluirException instanceof ConcluirPropostaNegocioException){
				enviarEmailErroRegraNegocio(((ConcluirPropostaNegocioException)concluirException).getListaMensagens(), emailPrincipalUsuarioLogado);
			}else{
				enviarEmailErroConclusao(concluirException, propostaPrograma, emailPrincipalUsuarioLogado);
			}
			
		}else{
			enviarEmailErroConclusao(null, propostaPrograma, emailPrincipalUsuarioLogado);
		}
		
	}

	private void enviarEmailErroConclusao(ConcluirPropostaException exception, PropostaPrograma propostaPrograma, String emailPrincipalUsuarioLogado) {
		
		Calendar cal = Calendar.getInstance();
		StringBuilder builder = new StringBuilder();
		
		builder.append("Prezado(a) Gestor(a) DAV,<br><br> ");
		builder.append("ocorreu um problema durante a transformação ");
		if(propostaPrograma != null){
			builder.append("da proposta "+propostaPrograma.getNumeroAno());
		}else{
			builder.append("de uma proposta");
		}
		builder.append(" em programa e o processamento foi cancelado às "+StringUtil.formataHora(cal.getTime()));
		builder.append(" do dia "+StringUtil.formataData(cal.getTime())+". O setor responsável já foi notificado");
		builder.append(" e tomará medidas para solucionar o problema.");
		
		if(exception != null){
			builder.append("<br><br><p><b> Problema ocorridos durante o processo de finalização: </b></p>");
			builder.append("<ul> ");
			builder.append("	<li>"+exception.getMessage()+"</li>");
			builder.append("</ul> ");
		}
		
		if(isNotEmpty(emailPrincipalUsuarioLogado)){
			enviarEmail(emailPrincipalUsuarioLogado, "Finalização de Propostas", builder.toString());
		}
		
	}
	
	/**
	 * Monta e envia um email contendo os problemas de regras de negócio ao tentar remover uma proposta
	 * @param erros
	 */
	private void enviarEmailErroRegraNegocio(ListaMensagemNegocio erros, String emailPrincipalUsuarioLogado) {
		StringBuilder builder = new StringBuilder();
		
		builder.append("Prezado(a) Gestor(a) DAV," +
						"<br><br>" +
						"Alguma proposta de programa apresentou inconsistência durante o processo de finalização. " +
						"Por isso, o processamento foi cancelado. Logo abaixo, encontram-se os motivos para esse cancelamento." +
						"<br><br>");
		
		for (String e : erros.getMensagens()){
			builder.append("<p>"+e+"</p>");
		}
		
		if(isNotEmpty(emailPrincipalUsuarioLogado)){
			enviarEmail(emailPrincipalUsuarioLogado, "Finalização de Propostas", builder.toString());
		}
	}
	
	/**
	 * Ativa o contexto de sessão e seta o usuário logado na sessão
	 * @param usuario
	 */
	private void activateSessionContext(UsuarioSucupira usuario) {
		boundSessionContext.associate(sessionContext.getContextData());
		boundSessionContext.activate();
		getInfoUsuario().newUsuario(usuario);
	}
	
	/**
	 * Desativa o contexto de sessão
	 */
	private void deactivateSessionContext() {
		boundSessionContext.deactivate();
	}
	
}
