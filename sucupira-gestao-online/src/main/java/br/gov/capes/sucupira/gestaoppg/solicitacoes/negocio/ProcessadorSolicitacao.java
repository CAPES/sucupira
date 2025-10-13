package br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio;



import java.util.Date;

import javax.ejb.EJB;
import javax.inject.Inject;

import br.gov.capes.arq.email.MailBody;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.PapelPessoaDao;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.helper.UsuarioHelper;
import br.gov.capes.corporativo.service.ServicoPessoa;
import br.gov.capes.sucupira.gestaoppg.dao.SolicitacaoAlteracaoDataMinterDinterDao;
import br.gov.capes.sucupira.gestaoppg.dominio.HistoricoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.InteressadoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoAlteracaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por implementar algumas operações em comum às solicitações.
 * 
 * @author Thalisson Muriel
 *
 */

public abstract class ProcessadorSolicitacao<T> extends ProcessadorSucupira {
	
	/** Responsável por fazer as validações de regra referentes ao Documento atrelado a Solicitação de Alteração */
	@EJB
	private ProcessadorSolicitacaoDocumento processadorDocumento;
	
	/** Responsável pelas consultas referentes a solicitação de coordenador */
	@Inject
	protected SolicitacaoCoordenadorDao dao;
	
	@Inject
	protected SolicitacaoAlteracaoDataMinterDinterDao solicitacaoDataMinterDinterDao;
	
	/** Responsável por alterar a ordem em que as solicitações são feitas */
	@Inject
	protected ProcessadorAlteracaoSequencialSolicitacao processadorSequencial;
	
	/** Representa a gerência de pessoas */
	@Inject
	protected ServicoPessoa servicoPessoa;
	
	public abstract void solicitar(T solicitacao) throws NegocioException, DAOException,ArqException;
	
	public abstract void reEnviar(T solicitacao) throws NegocioException, DAOException,ArqException;
	
	public abstract void autorizar(T solicitacao) throws NegocioException, DAOException,ArqException;
	
	public abstract void retornar(T solicitacao) throws NegocioException, DAOException,ArqException;
	
	public abstract void recusar(T solicitacao) throws NegocioException, DAOException,ArqException;
	
	public abstract void homologar(T solicitacao) throws NegocioException, DAOException,ArqException, Exception;
	
	protected abstract void notificarUsuario(T solicitacao) throws NegocioException, DAOException,ArqException;
	
	/**
	 * Responsável por alterar o status de uma solicitação, e registrar no histórico
	 * 
	 * @param solicitacao
	 * @param status
	 * @throws NegocioException
	 * @throws DAOException
	 */
	protected void alterarStatus(SolicitacaoCoordenador solicitacao, int status) throws NegocioException, DAOException{
		HistoricoSolicitacao historico = registrarHistoricoMudancaStatus(solicitacao, status);
		
		getGenericDao().updateField(SolicitacaoCoordenador.class, solicitacao.getId(), "situacao.id", historico.getId());
		solicitacao.setStatus(new StatusSolicitacao(status));
		solicitacao.setSituacao(historico);
	}
	
	/**
	 * Responsável por guardar o histórico de mudança de situação das solicitações
	 * 
	 * @param solicitacao
	 * @param status
	 * @throws DAOException 
	 */
	private HistoricoSolicitacao registrarHistoricoMudancaStatus(SolicitacaoCoordenador solicitacao, int status) throws DAOException{
		HistoricoSolicitacao historico = new HistoricoSolicitacao();
		
		historico.setSolicitacao(solicitacao);
		historico.setStatus(status);
		if (getUsuarioLogado() != null)
			historico.setPapelPessoa(getPapelPessoaUsuarioLogado(status));
		else {
			
			PapelPessoa pp = getDao(PapelPessoaDao.class).findPapelPessoaByPessoaTipoPapel(getUsuarioPublico().getPessoaFisica().getId(), TipoPapelPessoa.USUARIO_SISTEMA);
			
			if (pp == null){
				pp = new PapelPessoa();
				TipoPapelPessoa tipoPP = new TipoPapelPessoa();
				tipoPP.setId(TipoPapelPessoa.USUARIO_SISTEMA);
				pp.setTipoPapel(tipoPP);
				pp.setPessoa(getUsuarioPublico().getPessoaFisica());
				pp.setDhUltimaAlteracao(new Date());
				pp.setDsUsuarioUltimaAlteracao(getUsuarioPublico().getLogin());
				servicoPessoa.cadastrarPapel(pp);
			}
			historico.setPapelPessoa(pp);
		}
		historico.setDataCadastro(new Date());
		historico.setObservacao(solicitacao.getObservacao());
		
		getGenericDao().save(historico);
		
		return historico;
	}
	
	
	/**
	 * Método que retorna o papelPessoa do usuárioLogado
	 * 
	 * @return
	 */
	private PapelPessoa getPapelPessoaUsuarioLogado(int status) {		
		PapelPessoa pp = null;
		
		/*Prioriza papéis de maior abrangência*/
		if( getUsuarioLogado().isUsuarioInGrupo(Grupo.GESTOR_DAV_CGAA,Grupo.GESTOR_DAV_CGI,Grupo.GESTOR_DAV_CGPA) ) {
			pp =  UsuarioHelper.getPapelPessoaUsuarioLogadoTipo(getUsuarioLogado().getLogin(), TipoPapelPessoa.TIPO_PAPEL_GESTOR_DAV);
		} else if( getUsuarioLogado().isUsuarioInGrupo(Grupo.GESTOR_CAPES) ) {
			pp =  UsuarioHelper.getPapelPessoaUsuarioLogadoTipo(getUsuarioLogado().getLogin(), TipoPapelPessoa.TIPO_PAPEL_GESTOR_CAPES);
		} else if( getUsuarioLogado().isUsuarioInGrupo(Grupo.COORDENADOR_PROGRAMA) && (status == StatusSolicitacao.ENVIADA || status == StatusSolicitacao.AUTORIZADA || status == StatusSolicitacao.RETORNADA)) {
			pp =  UsuarioHelper.getPapelPessoaUsuarioLogadoTipo(getUsuarioLogado().getLogin(), TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA);
		} else if( getUsuarioLogado().isUsuarioInGrupo(Grupo.COORDENADOR_AREA_AVALIACAO) || getUsuarioLogado().isUsuarioInGrupo(Grupo.COORDENADOR_AREA_AVALIACAO_LEGADO) || status == StatusSolicitacao.HOMOLOGADO_AREA_AVALIACAO) {			
			pp =  UsuarioHelper.getPapelPessoaUsuarioLogadoTipo(getUsuarioLogado().getLogin(), TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_AREA);
			
			if(ValidatorUtil.isEmpty(pp)){
				pp =  UsuarioHelper.getPapelPessoaUsuarioLogadoTipo(getUsuarioLogado().getLogin(), TipoPapelPessoa.REPRESENTANTE_AREA);
				
				if(ValidatorUtil.isEmpty(pp))
					pp =  UsuarioHelper.getPapelPessoaUsuarioLogadoTipo(getUsuarioLogado().getLogin(), TipoPapelPessoa.CONSULTOR);
			}
			
		} else if( getUsuarioLogado().isUsuarioInGrupo(Grupo.PRO_REITOR) ) {
			pp = UsuarioHelper.getPapelPessoaUsuarioLogadoTipo(getUsuarioLogado().getLogin(), TipoPapelPessoa.TIPO_PAPEL_PRO_REITOR);
		} else {
			pp =  UsuarioHelper.getPapelPessoaUsuarioLogadoTipo(getUsuarioLogado().getLogin(), TipoPapelPessoa.CONSULTOR);
		}		
		
		if(ValidatorUtil.isEmpty(pp)) {
			return UsuarioHelper.getPapelPessoaUsuarioLogado(getUsuarioLogado().getLogin());
		} else {
			return pp;
		}		
	}
	
	/**
	 * Responsável por enviar as informações necessárias dos anexos para o Processador de Documentos
	 * AVISO: É obrigatório preencher a lista de Documentos dentro do objeto Solicitação antes de usar esse método,
	 * 		pois, o procedimento realizado leva em conta a possível alteração ou nova associação de documentos a solicitação.
	 * Ele fara uma busca na base e fara um merge da lista de documentos com as informações salva na base.
	 * 
	 * @param solicitacao
	 * @param tipoDocumento
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	protected void anexarDocumentos(SolicitacaoCoordenador solicitacao) throws DAOException, NegocioException {
		processadorDocumento.cadastrar(solicitacao);
	}
	
	/**
	 * Responsável por enviar um email de notificação
	 * 
	 * @param solicitacao
	 * @throws DAOException 
	 */
	protected void enviarEmail(String email, String assunto, String conteudo) {
		
		if(ValidatorUtil.isEmpty(email) || ValidatorUtil.isEmpty(assunto) || ValidatorUtil.isEmpty(conteudo)) {
			return;
		}
		
		MailBody mailBody = new MailBody();
		
		mailBody.setEmail(email);
		mailBody.setAssunto(StringUtil.convertUtf8ToIso88591(assunto));    
		mailBody.setMensagem(conteudo);
		
		serviceEmail.send(mailBody);
	}
	
	/**
	 * Responsável por registrar um interessado
	 * 
	 * @param solicitacao
	 * @throws DAOException
	 */
	protected InteressadoSolicitacao registrarInteressado(SolicitacaoCoordenador solicitacao) throws DAOException{
		InteressadoSolicitacao interessado = new InteressadoSolicitacao();
		
		interessado.setSolicitacao(getGenericDao().findByPrimaryKey(solicitacao));
		
		interessado.setRelacionamento(solicitacao.getRelacionamento());
		
		if (ValidatorUtil.isNotEmpty(solicitacao.getRelacionamento())) {
			if(solicitacao.getRelacionamento().getSubPapel().getTipoPapel().isCoordenadorPrograma() || solicitacao.getRelacionamento().getSubPapel().getTipoPapel().isProReitor()) {
				interessado.setProgramaInstituicaoEnsino(solicitacao.getProgramaInstituicaoEnsino());			
			} else
				interessado.setProgramaInstituicaoEnsino(null);
		} else 
			interessado.setProgramaInstituicaoEnsino(null);
		
		interessado.setDataSolicitacao(new Date());	
		
		getGenericDao().save(interessado);
		
		return interessado;
	}
	
	/**
	 * Salva a data de execução da solicitação
	 * @param solAltCurso
	 * @throws DAOException
	 */
	protected void saveDataExecucaoSolicitacao(SolicitacaoAlteracaoCurso solAltCurso) throws DAOException {
		solAltCurso.setDataExecucao(new Date());
		save(solAltCurso);
	}

}
