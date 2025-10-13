package br.gov.capes.sucupira.gestaoppg.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.ListDataModel;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dao.AreaConhecimentoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.TipoAreaConhecimento;
import br.gov.capes.corporativo.negocio.ProcessadorAreaConhecimento;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por realizar as operações que envolve área de conhecimento
 * 
 * @author Thalisson Muriel
 *
 */
@Named("areaConhecimentoMBean")
@SessionScoped
public class AreaConhecimentoMBean extends SucupiraMBean<AreaConhecimento>{
	
	public final static String INDEX = "/gestaoppg/index";
	
	public final static String CADASTRAR = "/gestaoppg/areaConhecimento/formAreaConhecimento";
	
	public final static String LISTAGEM = "/gestaoppg/areaConhecimento/listaAreaConhecimento";
	
	public final static String VIEW = "/gestaoppg/areaConhecimento/viewAreaConhecimento";
	
	/** Associa a entidade AreaConhecimento a entidade AreaConhecimentoMBean */
	@Inject
	private AreaConhecimentoDao dao;
	
	/** Associa a entidade ProcessadorAreaConhecimento a entidade AreaConhecimentoMBean */
	@EJB
	private ProcessadorAreaConhecimento processador;
	
	/** Indica as áreas encontradas na consulta */
	private List<AreaConhecimento> areas;
	
	/** Utilizado para auxiliar na consulta */
	private AreaConhecimento area;
	
	/** Indica se a consulta é pelo nome ou código da área de conhecimento */
	private boolean checkAreaConhecimento;
	
	/** Indica se a consulta é pela abrangência da área de conhecimento */
	private boolean checkAbrangencia;
	
	/** Indica o nome da área de conhecimento */
	private String nomeAreaConhecimento;
	
	private Long idAbrangencia;
	
	/**
	 * Construtor padrão
	 */
	public AreaConhecimentoMBean(){
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		obj = new AreaConhecimento();
		obj.setTipoAreaConhecimento(new TipoAreaConhecimento());
		obj.setAreaConhecimento(new AreaConhecimento());
		obj.setAreaAvaliacao(new AreaAvaliacao());
		
		area = new AreaConhecimento();
		area.setTipoAreaConhecimento(new TipoAreaConhecimento());
		
		areas = new ArrayList<AreaConhecimento>();
		model = new ListDataModel<AreaConhecimento>(areas);
		
		checkAreaConhecimento = false;
		checkAbrangencia = false;
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
	}
	
	/**
	 * Responsável por inicializar o cadastro de uma área de conhecimento
	 * 
	 * @return
	 */
	public String preCadastrar(){
		checkTransacao("gestaoppg.areaConhecimento.gerenciar");
		iniciarOperacao();
		reset();
		return CADASTRAR;
	}
	
	/**
	 * Recupera todos os tipos de área de conhecimento
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getTiposAreaConhecimento() throws Exception {
		return toSelectItens(dao.findTiposAreasConhecimento(), "id", "denominacao");
	}
	
	/**
	 * Recupera todos os tipos de área de conhecimento
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getTiposAreaConhecimentoAll() throws Exception {
		return toSelectItens(dao.findAll(TipoAreaConhecimento.class), "id", "denominacao");
	}
	
	/**
	 * Recupera todas as áreas de conhecimento
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> autocompleteByTipo(String codigoNome) throws Exception {
		if(obj.getTipoAreaConhecimento().isArea()){
			return toSelectItens(dao.findGrandeAreaNomeCodigoTipo(codigoNome), "id", "codigoNome");
		}else if(obj.getTipoAreaConhecimento().isSubArea()){
			return toSelectItens(dao.findByNomeCodigoTipo(codigoNome, TipoAreaConhecimento.AREA, false), "id", "codigoNome");
		}else if(obj.getTipoAreaConhecimento().isEspecialidade()){
			return toSelectItens(dao.findByNomeCodigoTipo(codigoNome, TipoAreaConhecimento.SUB_AREA, false), "id", "codigoNome");
		}else
			return toSelectItens(new ArrayList<AreaConhecimento>(), "id", "codigoNome");
	}
	
	/**
	 * Autocomplete das áreas de conhecimento
	 * 
	 * @param codigoNome
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> autocomplete(String codigoNome) throws Exception {
		return toSelectItens(dao.findByNomeCodigoTipo(codigoNome, null, true), "id", "codigoNome");
	}
	
	/**
	 * Recupera todas as áreas de avaliação ativas
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasAvaliacao() throws ConfiguracaoAmbienteException, Exception {
		return toSelectItens(getDao(AreaAvaliacaoDao.class).findAllAtivos(), "id", "nome");
	}
	
	/**
	 * Responsável por inicializar o predecessor ao selecionar a abrangência
	 * 
	 * @param event
	 */
	public void selecionaAbrangencia(AjaxBehaviorEvent event) {		
		obj.setAreaConhecimento(new AreaConhecimento());
	}
	
	/**
	 * Cadastra uma área de conhecimento
	 * 
	 * @return
	 * @throws Exception
	 */
	public String cadastrar() throws Exception{
		checkTransacao("gestaoppg.areaConhecimento.gerenciar");
		
		try {
			if(!validate())
				return null;
			
			obj.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
			gerarCodigo();
			AreaAvaliacao areaAvaliacao = new AreaAvaliacao();
			areaAvaliacao = (getDao(AreaAvaliacaoDao.class).findByPrimaryKey(AreaAvaliacao.class, obj.getAreaAvaliacao().getId()));
			processador.cadastrar(obj, areaAvaliacao);
			
			addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Área de Conhecimento");
			
			finalizarOperacao();
			
			return INDEX;
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por realizar o cadastro da área de conhecimento
	 * 	
	 * @throws DAOException
	 * @throws NegocioException
	 */
	private void gerarCodigo() throws DAOException, NegocioException {
		
		long idTipoAreaConhecimentoSelecionado = obj.getTipoAreaConhecimento().getId();		
		AreaConhecimento areaConhecimentoPredecessora = dao.findByPrimaryKey(obj.getAreaConhecimento());		
		
		String codGrandeArea = areaConhecimentoPredecessora.getCodigo().substring(0,1);
		String codArea = areaConhecimentoPredecessora.getCodigo().substring(1,3);
		String codSubArea = areaConhecimentoPredecessora.getCodigo().substring(3,5);
		String codEspecialidade = areaConhecimentoPredecessora.getCodigo().substring(5,7);
		
		
		List<AreaConhecimento> areasFilhaDaPredessessora = dao.findByAreaPaiGeracaoCodigo(areaConhecimentoPredecessora.getId());		
		String nextSeq = "01";
		
		if( ! ValidatorUtil.isEmpty(areasFilhaDaPredessessora)) {
			
			List<String> sequenceAreas = new ArrayList<String>();
			
			for(AreaConhecimento area : areasFilhaDaPredessessora) {				
				
				if(idTipoAreaConhecimentoSelecionado == TipoAreaConhecimento.AREA) {
					sequenceAreas.add(area.getCodigo().substring(1, 3));
					continue;
				}
				
				if(idTipoAreaConhecimentoSelecionado == TipoAreaConhecimento.SUB_AREA) {
					sequenceAreas.add(area.getCodigo().substring(3, 5));
					continue;
				}
				
				if(idTipoAreaConhecimentoSelecionado == TipoAreaConhecimento.ESPECIALIDADE) {
					sequenceAreas.add(area.getCodigo().substring(5, 7));
					continue;
				}
				
			}		
			
			Collections.sort(sequenceAreas);
			
			Integer numAreas = Integer.valueOf(sequenceAreas.get(sequenceAreas.size()-1));
			
			if(numAreas == 99)
				throw new NegocioException("Não é possível realizar o cadastro desta " + obj.getAreaConhecimento().getNome() + ", pois o Predecessor Hierárquico selecionado já possuí a quantidade máxima de associações. ");
			
			if(numAreas < 9)
				nextSeq =  "0"+(++numAreas);
			else 
				nextSeq =  ""+(++numAreas);		
			 
		}		
		
		if(idTipoAreaConhecimentoSelecionado == TipoAreaConhecimento.AREA) {
			codArea = nextSeq;
		}
		
		if(idTipoAreaConhecimentoSelecionado == TipoAreaConhecimento.SUB_AREA) {
			codSubArea = nextSeq;
		}
		
		if(idTipoAreaConhecimentoSelecionado == TipoAreaConhecimento.ESPECIALIDADE) {
			codEspecialidade = nextSeq;
		}	
		
		
		String numeroSemDigitoVerificador = codGrandeArea + codArea + codSubArea + codEspecialidade;
		
		int i = 8;
		int j = 0;
		int soma = 0;
		
		while( i != 1 ) {
			soma += (Integer.valueOf(Character.toString(numeroSemDigitoVerificador.charAt(j))))*i ;			
			i--;
			j++;
		}
		
		Integer digitoVerificador = 11 - (soma % 11);
		
		if(digitoVerificador >= 10) {
			digitoVerificador = 0;
		}
		
		String codigo = codGrandeArea + codArea + codSubArea + codEspecialidade + digitoVerificador;
		obj.setCodigo(codigo);		
		
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos.
	 * 
	 * @return
	 */
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getTipoAreaConhecimento(), "Abrangência", lista);
		ValidatorUtil.validateRequired(obj.getNome(), "Nome", lista);
		ValidatorUtil.validateRequired(obj.getAreaConhecimento(), "Predecessor Hierárquico", lista);
		ValidatorUtil.validateRequired(obj.getAreaAvaliacao(), "Área de Avaliação", lista);
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		else 
			return false;
	}
	
	/**
	 * Responsável por redirecionar para a página de listagem.
	 * 
	 * @return
	 */
	public String listar(){
		checkTransacao("gestaoppg.areaConhecimento.gerenciar", "gestaoppg_areaConhecimento_listarVisualizar");
		
		reset();
		return LISTAGEM;
	}
	
	/**
	 * Responsável por realizar a consulta das áreas de conhecimento.
	 * 
	 * @return
	 */
	public String consultar(){
		checkTransacao("gestaoppg.areaConhecimento.gerenciar", "gestaoppg_areaConhecimento_listarVisualizar");
		
		nomeAreaConhecimento = null;
		idAbrangencia = null;
		
		ListaMensagens lista = new ListaMensagens();
		
		if(checkAreaConhecimento){
			ValidatorUtil.validateRequiredFiltroBusca(area.getNome(), "Área de Conhecimento", lista);
			nomeAreaConhecimento = area.getNome().trim();
		}
		
		if(checkAbrangencia){
			ValidatorUtil.validateRequiredFiltroBusca(area.getTipoAreaConhecimento(), "Abrangência", lista);
			idAbrangencia = area.getTipoAreaConhecimento().getId();
		}
		
		addMensagens(lista);
		
		if(!lista.isEmpty())
			return null;
		
		carregarDadosListagem();
		
		if(areas.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		
		return LISTAGEM;
	}
	
	public void carregarDadosListagem(){
		areas = dao.findByAreaConhecimentoTipo(nomeAreaConhecimento, idAbrangencia, getPaginacao());
		model = new ListDataModel<AreaConhecimento>(areas);
	}
	
	/**
	 * Responsável por visualizar uma área de conhecimento.
	 * 
	 * @return
	 */
	public void visualizar() throws Exception{
		checkTransacao("gestaoppg.areaConhecimento.gerenciar", "gestaoppg_areaConhecimento_listarVisualizar");

		long idAreaConhecimento = getParameterLong("idAreaConhecimento");
		
		obj = getGenericDao().findByPrimaryKey(AreaConhecimento.class, idAreaConhecimento);
	}
	
	/**
	 * Responsável por recuperar a área de conhecimento que será alterada.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String preAlterar() throws DAOException{
		checkTransacao("gestaoppg.areaConhecimento.gerenciar");
		
		iniciarOperacao();
		obj = model.getRowData();
		obj = getGenericDao().findByPrimaryKey(obj);
		return CADASTRAR;
	}
	
	/**
	 * Responsável por alterar uma área de conhecimento.
	 * 
	 * @return
	 */
	public String alterar() throws Exception{
		checkTransacao("gestaoppg.areaConhecimento.gerenciar");
		
		try {
			if(!validate())
				return null;
			
			obj.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
			
			processador.alterar(obj);
			
			addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Área de Conhecimento");
			
			finalizarOperacao();
			
			return consultar();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por remover uma área de conhecimento.
	 * 
	 * @return
	 */
	/*public String remover() throws Exception{
		checkTransacao("gestaoppg.areaConhecimento.gerenciar");
		
		try {
			iniciarOperacao();
			
			obj = model.getRowData();
			
			processador.remover(obj);
			areas.remove(obj);
			addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Área de Conhecimento");
			
			finalizarOperacao();
			
			return voltarListagem();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}*/
	
	/**
	 * Cancela o cadastro de uma área de conhecimento.
	 * 
	 * @return
	 */
	public String cancelar(){
		reset();
		return INDEX;
	}
	
	/**
	 * Responsável por voltar para a página de listagem.
	 * 
	 * @return
	 */
	public String voltarListagem(){
		checkTransacao("gestaoppg.areaConhecimento.gerenciar");
		
		obj = new AreaConhecimento();
		return LISTAGEM;
	}
	
	/**
	 * Verifica se a abrangência foi selecionada.
	 * 
	 * @return
	 */
	public boolean isAbrangenciaSelecionada(){
		if(obj.getTipoAreaConhecimento() != null && obj.getTipoAreaConhecimento().getId() > 0)
			return true;
		else
			return false;
	}

	public List<AreaConhecimento> getAreas() {
		return areas;
	}

	public void setAreas(List<AreaConhecimento> areas) {
		this.areas = areas;
	}

	public AreaConhecimento getArea() {
		return area;
	}

	public void setArea(AreaConhecimento area) {
		this.area = area;
	}

	public boolean isCheckAreaConhecimento() {
		return checkAreaConhecimento;
	}

	public void setCheckAreaConhecimento(boolean checkAreaConhecimento) {
		this.checkAreaConhecimento = checkAreaConhecimento;
	}

	public boolean isCheckAbrangencia() {
		return checkAbrangencia;
	}

	public void setCheckAbrangencia(boolean checkAbrangencia) {
		this.checkAbrangencia = checkAbrangencia;
	}

}
