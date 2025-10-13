package br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio;

import java.util.Date;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoAlteracaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoAlteracaoCursoDao;

/**
 * Responsável por realizar as validações das regras de negócio do desativação de programa/curso
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorDescredenciamento extends ProcessadorSolicitacao<SolicitacaoCoordenador>{
	
	/** Responsável pelas consultas de solicitação de alteração de curso */
	@Inject
	private SolicitacaoAlteracaoCursoDao solCursoDao;
	
	/** Responsável pelas consultas de coordenador */
	@Inject
	private PessoaDao pessoaDao;
	
	/**
	 * Responsável por solicitar uma desativação através do coordenador de programa
	 * 
	 * @param solicitacao
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void solicitar(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException,ArqException{
		validate(solicitacao);
		
		solicitacao.setTipo(getGenericDao().findByPrimaryKey(TipoSolicitacao.class, TipoSolicitacao.DESATIVACAO_CURSO_PROGRAMA));	
		
		solicitacao.setNumero(processadorSequencial.gerarProximoNumeroSequencial(solicitacao.getTipo()));
		solicitacao.setAno(CalendarUtil.getAnoAtual());		
		solicitacao.setDataSolicitacao(new Date());
		solicitacao.setObservacao(solicitacao.getDescricao());
		
		dao.save(solicitacao);
		anexarDocumentos(solicitacao);
		
		for(SolicitacaoAlteracaoCurso s : solicitacao.getSolicitacaoAlteracaoCurso()){
			s.setSolicitacao(solicitacao);
			dao.save(s);
		}
		
		if(solicitacao.getRelacionamento().getSubPapel().getTipoPapel().isCoordenadorPrograma()) {
			alterarStatus(solicitacao, StatusSolicitacao.ENVIADA);
		} else {
			alterarStatus(solicitacao, StatusSolicitacao.AUTORIZADA);
		}
		
	}
	
	/**
	 * Responsável por reenviar uma solicitação de desativação através do coordenador de programa
	 * 
	 * @param solicitacao
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void reEnviar(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException,ArqException{
		String justificativa = solicitacao.getDescricao();
		String usuario = solicitacao.getUsuarioUltimaAlteracao();
		
		solicitacao.setObservacao(solicitacao.getDescricao());
		
		if(solicitacao.getRelacionamento().getSubPapel().getTipoPapel().isCoordenadorPrograma()) {
			alterarStatus(solicitacao, StatusSolicitacao.ENVIADA);
		} else {
			alterarStatus(solicitacao, StatusSolicitacao.AUTORIZADA);
		}
		
		solicitacao.setDescricao(justificativa);
		solicitacao.setUsuarioUltimaAlteracao(usuario);
		
		for (SolicitacaoAlteracaoCurso solicitacaoAlteracaoCurso : solicitacao.getSolicitacaoAlteracaoCurso()) {
			update(solicitacaoAlteracaoCurso);
		}
		
		dao.update(solicitacao);
		anexarDocumentos(solicitacao);
	}
	
	/**
	 * Responsável por autorizar a solicitação de desativação através do Pró-Reitor
	 * 
	 * @param solicitacao
	 * @throws DAOException
	 */
	public void autorizar(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException{
		alterarStatus(solicitacao, StatusSolicitacao.AUTORIZADA);
		notificarUsuario(solicitacao);
	}
	
	/**
	 * Responsável por homologar a solicitação de desativação através da CAPES
	 * 
	 * @param solicitacao
	 * @throws DAOException
	 */
	public void homologar(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException{
		alterarStatus(solicitacao, StatusSolicitacao.HOMOLOGADA);
		notificarUsuario(solicitacao);
	}
	
	/**
	 * Responsável por retornar a solicitação de desativação
	 * 
	 * @param solicitacao
	 * @throws DAOException
	 */
	public void retornar(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException{
		alterarStatus(solicitacao, StatusSolicitacao.RETORNADA);
		notificarUsuario(solicitacao);
	}
	
	/**
	 * Responsável por recusar a solicitação de desativação
	 * 
	 * @param solicitacao
	 * @throws DAOException
	 */
	public void recusar(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException{
		alterarStatus(solicitacao, StatusSolicitacao.RECUSADA);
		notificarUsuario(solicitacao);
	}
	
	/**
	 * Responsável por validar as regras de negócio que envolve uma desativação de 
	 * curso/programa
	 * 
	 * @param solicitacao
	 * @throws NegocioException
	 * @throws DAOException 
	 */
	private void validate(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException{
		if(ValidatorUtil.isEmpty(solicitacao.getSolicitacaoAlteracaoCurso()))
			throw new NegocioException("É necessário informar no mínimo um curso para a desativação.");
		
		if(dao.existeSolicitacaoDescredenciamento(SucupiraUtil.getIds(solicitacao.getCursos()))){
			throw new NegocioException("Não é possível realizar a desativação, " +
						"pois já existe uma solicitação em progresso para o curso selecionado.");
		}
	}
	
	/**
	 * Responsável por enviar um email de notificação
	 * 
	 * @param solicitacao
	 * @throws DAOException 
	 */
	protected void notificarUsuario(SolicitacaoCoordenador solicitacao) throws DAOException{
		String conteudo ="";
		
		if(solicitacao.getRelacionamento().getSubPapel().getTipoPapel().isCoordenadorPrograma()) {
			conteudo = "Caro Coordenador de Programa,<br><br>" +
					"Sua solicitação de desativação de curso/programa, com os seguintes dados:<br><br>" +
					"Instituição de Ensino: <b>" + solicitacao.getIes().getNmPessoa() + "</b><br>" +
					"Programa: <b>" + solicitacao.getPrograma().getDescricao() + "</b><br>" +
					"Cursos: <b>" + solicitacao.getDescricaoCursos() + "</b><br>" +
					"Data da Solicitação: <b>" + StringUtil.formataData(solicitacao.getDataSolicitacao()) + "</b><br>" +
					"Justificativa: <b>" + solicitacao.getDescricao() + "</b><br><br>" +
					"foi analisada por <b>" + pessoaDao.findNomeByIdentificador(solicitacao.getUsuarioUltimaAlteracao()) + 
					"</b>, no dia <b>" + StringUtil.formataData(new Date()) + "</b>, na qual " +
					"apresenta a situação atual de <b>" + solicitacao.getStatus().getDescricao() + "</b>.";
		} else {
			conteudo = "Caro Pró-Reitor,<br><br>" +
					"Sua solicitação de desativação de curso/programa, com os seguintes dados:<br><br>" +
					"Instituição de Ensino: <b>" + solicitacao.getIes().getNmPessoa() + "</b><br>" +
					"Programa: <b>" + solicitacao.getPrograma().getDescricao() + "</b><br>" +
					"Cursos: <b>" + solicitacao.getDescricaoCursos() + "</b><br>" +
					"Data da Solicitação: <b>" + StringUtil.formataData(solicitacao.getDataSolicitacao()) + "</b><br>" +
					"Justificativa: <b>" + solicitacao.getDescricao() + "</b><br><br>" +
					"foi analisada por <b>" + pessoaDao.findNomeByIdentificador(solicitacao.getUsuarioUltimaAlteracao()) + 
					"</b>, no dia <b>" + StringUtil.formataData(new Date()) + "</b>, na qual " +
					"apresenta a situação atual de <b>" + solicitacao.getStatus().getDescricao() + "</b>.";			
		}
		
		CorreioEletronico ce = getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(solicitacao.getRelacionamento().getSubPapel().getPessoa().getId());
		String contato = ce.getDsCorreioEletronico();		
		
		enviarEmail(contato,"Solicitação de desativação de Curso/Programa", conteudo);
	}

}
