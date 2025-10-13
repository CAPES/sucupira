package br.gov.capes.sucupira.minter_dinter.jsf;

import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.DocumentoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorPropostaMinterDinter;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

/**
 * Classe responsável pela resposta de análise de proposta Minter/Dinter
 * 
 * @author Breno Pessoa
 *
 */
@Named
@SessionScoped
public class RespostaAnalisePropostaMinterDinterMBean extends ProgramaIesMBean<PropostaMinterDinter> implements ConsultadorMinterDinter {

	private final static String RESPOSTA = "/gestao_minter_dinter/proposta/formRespostaAnalise.xhtml";
	
	private final static String TRANSACAO = "minterDinter_responderProposta_gerenciar";
	
	/** Responsável pelas validações de regra de negócio de proposta Minter/Dinter */
	@EJB
	ProcessadorPropostaMinterDinter processadorProposta;
	
	/** Representa as informações referente ao consultador de propostas Minter/Dinter */
	@Inject
	private ConsultadorPropostaMinterDinterMBean consultador;
	
	/** Responsável por validar as informações de CPF e senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/** Responsável pelas consultas referentes a proposta Minter/Dinter */
	@Inject
	private PropostaMinterDinterDao dao;
	
	/** Representa as informações de Documento associado ao Minter/Dinter */
	private DocumentoMinterDinter documento;
	
	/**
	 * Construtor padrão
	 */
	public RespostaAnalisePropostaMinterDinterMBean() {
		reset();
	}
	
	/**
	 * Inicializa os dados 
	 */
	public void reset(){
		documento = new DocumentoMinterDinter();
		obj = new PropostaMinterDinter();
		obj.inicializaDados();
	}
	
	@Override
	public String iniciarConsulta() throws Exception {
		return listar();
	}

	/**
	 * Método responsável na listagem de informações referente ao consultador para a consulta
	 * 
	 * @return
	 * @throws Exception
	 */
	public String listar() throws Exception {
		checkTransacao(TRANSACAO);
		consultador.reset();
		
		if(isModuloCoordenadorPrograma() && getUsuarioLogado().isUsuarioInGrupo(Grupo.COORDENADOR_PROGRAMA) && !(getUsuarioLogado().isUsuarioInGrupo(Grupo.getGrupoDAV()))){
			
			consultador.setCheckIesPromotora(true);
			consultador.setCheckPrograma(true);
			
			consultador.setDisabledIesPromotora(true);
			consultador.setDisabledPrograma(true);
			
			
			InstituicaoEnsino ies = dao.findByPrimaryKey(InstituicaoEnsino.class, getUsuarioLogado().getCoordenador().getProgramaIes().getInstituicaoEnsino().getId());
			Programa programa = dao.findByPrimaryKey(Programa.class, getUsuarioLogado().getCoordenador().getPrograma().getId());
			
			consultador.getObj().setIesPromotora(ies);
			consultador.getObj().setPrograma(programa);
		}
		else if(isModuloProReitor() && getUsuarioLogado().isUsuarioInGrupo(Grupo.PRO_REITOR)){
			
			InstituicaoEnsino ies = dao.findByPrimaryKey(InstituicaoEnsino.class, getUsuarioLogado().getProReitor().getIesAtual().getId());
			
			consultador.getObj().setIesPromotora(ies);
			consultador.setCheckIesPromotora(true);
			consultador.setDisabledIesPromotora(true);
		}
		
		consultador.setExibirAvaliacao(false);
		consultador.setConsultador(this);
		consultador.setOperacao(true);
		consultador.setTextoOperacao("Responder");
		
		return consultador.iniciarConsulta(true,false,false);
	}
	
	/**
	 * Responsável na seleção de documentos modificados
	 * 
	 * @param doc
	 * @return
	 * @throws Exception
	 */
	public String marcarModificado(DocumentoMinterDinter doc) throws Exception{
		
		List<DocumentoMinterDinter> documentos = obj.getDocumentos();
		for(DocumentoMinterDinter d : documentos){
			d.setExibir(false);
		}
		
		doc.setExibir(true);
		doc.setArquivo(null);
		return RESPOSTA;
	}
	
	/**
	 * Método responsável por incializar a resposta de proposta Minter/Dinter
	 * 
	 * @param proposta
	 * @return
	 * @throws Exception
	 */
	public String preResponder(PropostaMinterDinter proposta) throws Exception{
		checkTransacao(TRANSACAO);
		
		reset();
		iniciarOperacao();
		consultador.setDisabledDocumentos(true);
		consultador.recuperarDadosProposta(proposta);
		obj = consultador.getObjView();
		
		return RESPOSTA;
	}
	
	@Override
	public void recuperarDadosProposta() throws DAOException {
		obj = consultador.getObj();
	}

	@Override
	public String finalizarConsulta() throws ArqException {
		checkTransacao(TRANSACAO);
		iniciarOperacao();
		return redirect(RESPOSTA);
	}
	
	/**
	 * Método responsável pela resposta de proposta Minter/Dinter
	 * 
	 * @return
	 * @throws Exception
	 */
	public String responder() throws Exception{

		if (!validate(true))
			return null;
		
		processadorProposta.atualizarSituacao(obj,TipoSituacaoProjeto.ENVIADA,obj.getDocumentos());
		finalizarOperacao();
		addMensagemInformacao("A proposta foi respondida com sucesso.");
		return cancelar();
			
	}

	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @param justificar
	 * @return
	 */
	public boolean validate(boolean justificar){
		ListaMensagens lista = new ListaMensagens();
		
		if (justificar){
		
			ValidatorUtil.validateRequired(obj.getJustificativa(), "Justificativa", lista);
			
		}
		
		if(!ValidatorUtil.isEmpty(obj.getJustificativa())){
			
			ValidatorUtil.validateMaxCaracteres(obj.getJustificativa(), 4000, "Justificativa", lista);
			
		} else if (ValidatorUtil.isEmpty(obj.getJustificativa()) && !justificar){
			
			obj.setJustificativa(" ");
			
		}
		
		confirm.validate(lista);
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		else 
			return false;
	}
	
	/**
	 * Responsável em cancelar a alteração de documento
	 * 
	 * @param doc
	 * @return
	 */
	public String cancelaAlteracaoDocumento(DocumentoMinterDinter doc){
		doc.setModificar(false);
		doc.setExibir(false);
		return null;
	}
	
	/**
	 * Verifica a exibição da aba Minter/Dinter no portal coordenador
	 * 
	 * @return
	 */
	public boolean isExibeAbaMinterDinterPortalCoord(){
		
		Long idIes = null;
		Long idPrograma = null;
		
		if(isModuloCoordenadorPrograma() && getUsuarioLogado().isUsuarioInGrupo(Grupo.COORDENADOR_PROGRAMA) && !(getUsuarioLogado().isUsuarioInGrupo(Grupo.getGrupoDAV()))){
			idIes = getUsuarioLogado().getCoordenador().getProgramaIes().getInstituicaoEnsino().getId();
			idPrograma = getUsuarioLogado().getCoordenador().getPrograma().getId();
		}
		else if(isModuloProReitor() && getUsuarioLogado().isUsuarioInGrupo(Grupo.PRO_REITOR)){
			idIes = getUsuarioLogado().getProReitor().getIesAtual().getId();
		}
		
		
		long qtPropostasPendenteAnaliseCoordPrograma = dao.qtPropostasPendenteAnaliseCoordPrograma(idIes, idPrograma);

		return qtPropostasPendenteAnaliseCoordPrograma > 0;
	}
	
	public DocumentoMinterDinter getDocumento() {
		return documento;
	}

	public void setDocumento(DocumentoMinterDinter documento) {
		this.documento = documento;
	}
}
