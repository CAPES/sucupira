package br.gov.capes.sucupira.coletaonline.jsf;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.omnifaces.cdi.ViewScoped;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.ContentNotFoundException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteIesDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteSituacaoCursoDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorDiscente;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.helper.BolsaServiceHelper;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

/**
 * Managedbean responsável por controlar o fluxo do caso de uso de transferência de discente.
 * @author thiagoad
 *
 */
@Named
@ViewScoped
public class ManutencaoDiscenteIesMBean  extends ProgramaIesMBean<Discente> implements Serializable{

	private static final String FORM_DISCENTE_ASSOCIACAO_IES = "/coleta_online/discenteIes/formDiscenteIes";
	
	/** Tela de listagem de discente */
	private static final String LISTAGEM = "/coleta_online/discente/listagemManutencaoDiscente";
	
	private static final String TRANSACAO = "coletaOnline_discente_transferir";
	
	private InstituicaoEnsino ies;
	
	private Date dataTransferencia;
	
	@EJB
	private ProcessadorDiscente processador;
	
	@Inject
	private DiscenteDao discenteDao;
	
	@Inject
	private BolsaServiceHelper bolsaServiceHelper;
	
	private Discente objView;
	
	private List<InstituicaoEnsino> iesCombo;
	
	private List<NomeAbnt> abreviaturas;
	
	@PostConstruct
	private void init() throws Exception{
		ies = new InstituicaoEnsino();
		dataTransferencia = null;
		preTransferir();
	}
	
	public String cancelarOperacao() throws DAOException, ConfiguracaoAmbienteException, Exception{
		super.cancelar();
		return LISTAGEM;
	}
	
	public boolean isAutorizado(){
		return BeanUtil.getBean(SegurancaMBean.class).isAutorizado(TRANSACAO);
	}
	
	private void preTransferir() throws DAOException, ConfiguracaoAmbienteException, ContentNotFoundException, NegocioException{
		checkTransacao(TRANSACAO);
		long idDiscente = getParameterLong("idDiscente");
		
		getGenericDao().checkExitencia(Discente.class, idDiscente);

		objView = discenteDao.findByPrimaryKey(Discente.class, idDiscente);

		if(objView.getPrograma().getId()!=getProgramaAtual().getId())
			throw new ContentNotFoundException("O discente selecionado não existe no programa atual.");
		
		if(objView.getPessoa().getPais()!= null && ValidatorUtil.isEmpty(objView.getPessoa().getPais().getNmNacionalidade())) {
			objView.getPessoa().getPais().setNmNacionalidade(objView.getPessoa().getPais().getNmPais());
		}		

		objView.setDataMatricula(getDao(DiscenteSituacaoCursoDao.class).findDataMatriculaDiscente(objView.getId()));

		objView.setCorreioDiscente(getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(objView.getPessoa().getId()));

		objView.setOrientadores(discenteDao.findOrientadores(objView.getId()));

		objView.setHistoricoSituacao(getDao(DiscenteSituacaoCursoDao.class).findAllProjetadoByDiscente(objView.getId()));

		objView.getPrograma().setSelecionado(getDao(ProgramaDao.class).isProgramaEmAssociacao(objView.getPrograma().getId()));
		
		objView.setAssociacoesDiscente(getDao(DiscenteIesDao.class).findAllByDiscente(objView.getId()));
		iesCombo = getDao(ProgramaInstituicaoEnsinoDao.class).findProjetadoByPrograma(getProgramaAtual().getId(),null, null);
		abreviaturas = getDao(NomeAbntDao.class).findProjetadoByPessoaFisica(objView.getPessoa().getId());
	}
	
	public List<SelectItem> getAllIesPrograma(){
		return toSelectItens(iesCombo, "id", "nomeSigla");
	}
	
	public String transferir() throws NegocioException, Exception{
		checkTransacao(TRANSACAO);
		
		if(!validate())
			return null;
		
		processador.adicionarAssociacaoDiscenteIes(CloneUtil.clone(objView), ies, dataTransferencia);
		addMensagemInformacao("Discente Transferido com sucesso.");
		return LISTAGEM;
	}
	
	private boolean validate() {
		erros = new ListaMensagens();
		
		if(ValidatorUtil.isEmpty(ies))
			ValidatorUtil.validateRequired(ies, "Instituição de Ensino", erros);
		if(getDataTransferencia() == null)
			ValidatorUtil.validateRequired(getDataTransferencia(), "Data da Transferência", erros);
		if(!ValidatorUtil.isEmpty(getDataTransferencia())) {
			boolean isValid = ValidatorUtil.validateCampoDate(getDataTransferencia(), "Data da Transferência", erros);
			if(!isValid)
				setDataTransferencia(null);
		}
			
		
		addMensagens(erros);
		
		if(erros.isEmpty())
			return true;
		else 
			return false;
	}

	public InstituicaoEnsino getIes() {
		return ies;
	}

	public void setIes(InstituicaoEnsino ies) {
		this.ies = ies;
	}

	public Date getDataTransferencia() {
		return dataTransferencia;
	}

	public void setDataTransferencia(Date dataTransferencia) {
		this.dataTransferencia = dataTransferencia;
	}
	
	public Discente getObjView() {
		return objView;
	}
	public void setObjView(Discente objView) {
		this.objView = objView;
	}

	public List<NomeAbnt> getAbreviaturas() {
		return abreviaturas;
	}

	public void setAbreviaturas(List<NomeAbnt> abreviaturas) {
		this.abreviaturas = abreviaturas;
	}

}
