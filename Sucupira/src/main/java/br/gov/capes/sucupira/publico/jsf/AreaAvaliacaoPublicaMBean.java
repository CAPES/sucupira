package br.gov.capes.sucupira.publico.jsf;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.faces.model.DataModel;
import javax.faces.model.ListDataModel;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dao.AreaConhecimentoDao;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;

/**
 * Responsável pela consulta pública da Área de Avaliação
 * 
 * @author Rafael Amorim
 *
 */

@Named
@ViewScoped
public class AreaAvaliacaoPublicaMBean extends BaseConsultaPublicaMBean implements BaseConsultaPublica{

	private static final String LISTA = "/public/consultas/coleta/areaAvaliacao/listaAreaAvaliacao";
	
	private boolean checkAreaAvaliacao;
	private boolean checkAreaConhecimento;
	
	/** Indica o nome da área de avaliação */
	private String nomeAreaAvaliacao;
	
	/** Indica o nome da área de avaliação para a consulta */
	private String nomeAreaAvaliacaoConsulta;
	
	/** Identificador da área de conhecimento */
	private long idAreaConhecimento;
	
	/** Indica o nome da área de conhecimento */
	private String nomeAreaConhecimento;
	
	/** Área de conhecimento para a consulta */
	private long idAreaConhecimentoConsulta;
	
	/** Representa as áreas de avaliação */
	private List<HashMap<String, Object>> areasAvaliacao;
	
	/** Representa a área de avaliação */
	private AreaAvaliacao areaAvaliacao;
	
	/** Representa o modelo da área de conhecimento */
	protected DataModel<HashMap<String, Object>> modelAreaConhecimento;
	
	/**
	 * Construtor padrão
	 */
	public AreaAvaliacaoPublicaMBean() {
		reset();
	}

	@Override
	public String entrarConsultaPublica() throws Exception {
		reset();
		return LISTA;
	}

	/**
	 * Inicializa os objetos
	 */
	@Override
	public void reset() {
		checkAreaAvaliacao = false;
		checkAreaConhecimento = false;
		nomeAreaAvaliacao = "";
		areasAvaliacao = new ArrayList<HashMap<String, Object>>();
		areaAvaliacao = new AreaAvaliacao();
		modelAreaConhecimento = new ListDataModel<>();
		nomeAreaConhecimento = "";
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTA);
	}

	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 */
	@Override
	public boolean validate() {
		
		ListaMensagens lista = new ListaMensagens();
		
		if (checkAreaAvaliacao)
			ValidatorUtil.validateRequired(nomeAreaAvaliacao, "Área de Avaliação", lista);
		
		if (checkAreaConhecimento)
			ValidatorUtil.validateRequired(idAreaConhecimento, "Área de Conhecimento", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}

	/**
	 * Responsável pela consulta de área de avaliação associada a área de conhecimento
	 */
	@Override
	public String consultar() throws Exception {
		if (!validate())
			return null;
		
		areasAvaliacao = new ArrayList<HashMap<String, Object>>();
		
		nomeAreaAvaliacaoConsulta = "";
		idAreaConhecimentoConsulta = 0;
		
		if (checkAreaAvaliacao)
			nomeAreaAvaliacaoConsulta = nomeAreaAvaliacao;
		
		if (checkAreaConhecimento)
			idAreaConhecimentoConsulta = idAreaConhecimento;
		
		setPaginacao(new PaginacaoListagem(1));
		carregarDadosListagem();
		
		if(areasAvaliacao.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		if(getPaginacao() == null)
			setPaginacao(new PaginacaoListagem(1));
		
		return LISTA;
	}

	@Override
	public String visualizar() {
		
		long identificador = getParameterLong("idAreaAvaliacao");
		
		areaAvaliacao = getDao(AreaAvaliacaoDao.class).findAreaAvaliacao(identificador);
		
		CorreioEletronico email = getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(areaAvaliacao.getCoordenador().getId());
		if(!ValidatorUtil.isEmpty(email))
			areaAvaliacao.getCoordenador().setEmail(email.getDsCorreioEletronico());
		
		if(!ValidatorUtil.isEmpty(areaAvaliacao.getAdjunto())){
			CorreioEletronico emailAdjunto = getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(areaAvaliacao.getAdjunto().getId());
			if(!ValidatorUtil.isEmpty(emailAdjunto))
				areaAvaliacao.getAdjunto().setEmail(emailAdjunto.getDsCorreioEletronico());
		}
	
		modelAreaConhecimento = new ListDataModel<HashMap<String, Object>>((List<HashMap<String, Object>>) getDao(AreaAvaliacaoDao.class).findAreasConhecimento(areaAvaliacao.getId()));
		
		return null;
	}
	
	/**
	 * Método responsável por carregar os dados da listagem
	 */
	public void carregarDadosListagem(){
		areasAvaliacao = getDao(AreaAvaliacaoDao.class).consultaPublica(nomeAreaAvaliacaoConsulta, idAreaConhecimentoConsulta, getPaginacao());
	}
	
	@Override
	public String cancelar() {
		return super.redirectConsultas();
	}
	
	/**
	 * Autocomplete das áreas de conhecimento
	 * 
	 * @param codigoNome
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> autocomplete(String codigoNome) throws Exception {
		return toSelectItens(getDao(AreaConhecimentoDao.class).findByNomeCodigoTipo(codigoNome, null, true), "id", "codigoNome");
	}

	public boolean isCheckAreaAvaliacao() {
		return checkAreaAvaliacao;
	}

	public void setCheckAreaAvaliacao(boolean checkAreaAvaliacao) {
		this.checkAreaAvaliacao = checkAreaAvaliacao;
	}

	public boolean isCheckAreaConhecimento() {
		return checkAreaConhecimento;
	}

	public void setCheckAreaConhecimento(boolean checkAreaConhecimento) {
		this.checkAreaConhecimento = checkAreaConhecimento;
	}

	public String getNomeAreaAvaliacao() {
		return nomeAreaAvaliacao;
	}

	public void setNomeAreaAvaliacao(String nomeAreaAvaliacao) {
		this.nomeAreaAvaliacao = nomeAreaAvaliacao;
	}
	
	public long getIdAreaConhecimento() {
		return idAreaConhecimento;
	}

	public void setIdAreaConhecimento(long idAreaConhecimento) {
		this.idAreaConhecimento = idAreaConhecimento;
	}
	
	public String getNomeAreaConhecimento() {
		return nomeAreaConhecimento;
	}

	public void setNomeAreaConhecimento(String nomeAreaConhecimento) {
		this.nomeAreaConhecimento = nomeAreaConhecimento;
	}

	public List<HashMap<String, Object>> getAreasAvaliacao() {
		return areasAvaliacao;
	}

	public void setAreasAvaliacao(List<HashMap<String, Object>> areasAvaliacao) {
		this.areasAvaliacao = areasAvaliacao;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public DataModel<HashMap<String, Object>> getModelAreaConhecimento() {
		return modelAreaConhecimento;
	}

	public void setModelAreaConhecimento(
			DataModel<HashMap<String, Object>> modelAreaConhecimento) {
		this.modelAreaConhecimento = modelAreaConhecimento;
	}
}
