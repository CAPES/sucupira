package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dao.EtapaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAreaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAreaQuesitoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.QuesitoFichaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAreaItemQuesito;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAreaQuesito;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.ItemQuesitoFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.QuesitoFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorAtribuicaoPesoFicha;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por realizar a atribuição de pesos à ficha de avaliação.
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class AtribuicaoPesoFichaMBean extends SucupiraMBean<FichaAvaliacao>{
	
	private final static String LISTAGEM = "/avaliacao/atribuicaoPesos/listaAtribuicaoPesos";
	
	private final static String FORM = "/avaliacao/atribuicaoPesos/formAtribuicaoPesos";
	
	private final static String TRANSACAO = "gestaoCursosNovos.pesosFichaAvaliacao.atribuir";
	
	/** Responsável validações de regra de negócio de atribuição de peso a ficha */
	@EJB
	private ProcessadorAtribuicaoPesoFicha processador;
	
	/** Indica o tipo da avaliação utilizado na consulta */
	private TipoAvaliacao tipo;
	
	/** Indica o período da avaliação utilizado na consulta */
	private PeriodoAvaliacao periodo;
	
	/** Indica a etapa da avaliação utilizada na consulta */
	private EtapaAvaliacao etapa;
	
	/** Indica a modalidade do programa utilizada na consulta */
	private ProgramaModalidade modalidade;
	
	/** Indica a ficha da avaliação utilizada na consulta */
	private FichaAvaliacao ficha;
	
	/** Indica as áreas de avaliação encontradas na consulta */
	private List<AreaAvaliacao> areas;
	
	/** Representa as fichas de área de avaliação */
	private List<FichaAreaAvaliacao> fichaAreas;
	
	/** Indica a associação da ficha e da área de avaliação */
	private FichaAreaAvaliacao fichaArea;
	
	/** Indica os quesitos da ficha de avaliação */
	private List<FichaAreaQuesito> quesitosArea;
	
	/** Indica a seleção de toodos os itens */
	private boolean selecionaTodos;
	
	/**
	 * Construtor padrão
	 */
	public AtribuicaoPesoFichaMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		tipo = new TipoAvaliacao();
		periodo = new PeriodoAvaliacao();
		etapa = new EtapaAvaliacao();
		ficha = new FichaAvaliacao();
		modalidade = new ProgramaModalidade();
		selecionaTodos = false;
		
		fichaArea = new FichaAreaAvaliacao();
		quesitosArea = new ArrayList<FichaAreaQuesito>();
		
		areas = new ArrayList<AreaAvaliacao>();
		fichaAreas = new ArrayList<FichaAreaAvaliacao>();
	}
	
	/**
	 * Responsável por redirecionar para a página do caso de uso
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String iniciar() throws DAOException{
		checkTransacao(TRANSACAO);
		
		reset();
		areas = getDao(AreaAvaliacaoDao.class).findAllAreasAvaliacao();
		
		return redirect(LISTAGEM);
	}
	
	/**
	 * Valida os campos de atribuição
	 * 
	 * @return
	 */
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequiredFiltroBusca(tipo, "Tipo da Avaliação", lista);
		ValidatorUtil.validateRequiredFiltroBusca(periodo, "Período da Avaliação", lista);
		ValidatorUtil.validateRequiredFiltroBusca(etapa, "Etapa da Avaliação", lista);
		ValidatorUtil.validateRequiredFiltroBusca(ficha, "Ficha da Avaliação", lista);
		ValidatorUtil.validateRequiredFiltroBusca(modalidade, "Modalidade do Programa", lista);
		
		if(!lista.isEmpty()){
			addMensagens(lista);
			return false;
		}
		
		return true;
	}
	
	/**
	 * Responsável por realizar a consulta das fichas de avaliação
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public String consultar() throws ConfiguracaoAmbienteException, DAOException{
		checkTransacao(TRANSACAO);
		
		if(!validate())
			return LISTAGEM;
		
		List<FichaAreaAvaliacao> fichaAreasBanco = getDao(FichaAreaAvaliacaoDao.class).findAreasAvaliacao(0, periodo.getId(), tipo.getId(), etapa.getId(), 
						ficha.getId(), modalidade.getId());
		
		if(ValidatorUtil.isEmpty(areas))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		else{
			fichaAreas = new ArrayList<FichaAreaAvaliacao>();
			for(AreaAvaliacao area : areas){
				FichaAreaAvaliacao fichaArea = new FichaAreaAvaliacao();
				fichaArea.inicializaDados();
				fichaArea.setArea(area);
				
				for(FichaAreaAvaliacao f : fichaAreasBanco){
					if(f.getArea().equals(area)){
						fichaArea = f;
						break;
					}
				}
				
				fichaAreas.add(fichaArea);
			}
			
			identificaAreasConsistentes(fichaAreas);
		}
		
		return redirect(LISTAGEM);
	}
	
	/**
	 * Responsável por identificar as áreas consistentes
	 * 
	 */
	private void identificaAreasConsistentes(List<FichaAreaAvaliacao> fichaAreas){
		Map<Long, Boolean> mapa = getDao(FichaAreaAvaliacaoDao.class).indicaAreasConsistentes(fichaAreas);
		for(FichaAreaAvaliacao fichaArea : fichaAreas)
			if(mapa.containsKey(fichaArea.getId()))
				fichaArea.setConsistente(true);
	}
	
	/**
	 * Responsável por selecionar uma área para atribuição dos pesos
	 * 
	 * @param fichaAreaAvaliacao
	 * @return
	 * @throws DAOException 
	 */
	public String selecionaArea(FichaAreaAvaliacao fichaAreaAvaliacao) throws DAOException{
		checkTransacao(TRANSACAO);
		
		if(!validate())
			return LISTAGEM;
		
		iniciarOperacao();
		
		quesitosArea = new ArrayList<FichaAreaQuesito>();
		fichaArea = new FichaAreaAvaliacao();
		
		modalidade = getGenericDao().findByPrimaryKey(modalidade);
		
		fichaArea = getDao(FichaAreaAvaliacaoDao.class).findByFichaArea(ficha.getId(), fichaAreaAvaliacao.getArea().getId());
		if(ValidatorUtil.isEmpty(this.fichaArea)){
			fichaArea = fichaAreaAvaliacao;
			fichaArea.setFicha(getGenericDao().findByPrimaryKey(ficha));
		}
		
		inicializaQuesitosArea();
		
		if(!ValidatorUtil.isEmpty(fichaArea))
			recuperaQuesitosExistentes();
		
		return redirect(FORM);
	}
	
	/**
	 * Seleciona uma FichaAreaAvaliacao para que possa ser aproveitado os quesitos
	 * 
	 * @param fichaAreaAvaliacao
	 * @return
	 * @throws DAOException 
	 */
	public String selecionaAreaToExport(FichaAreaAvaliacao fichaAreaAvaliacao) throws DAOException{
		selecionaTodos = false;
		selecionaArea(fichaAreaAvaliacao);
		
		for(FichaAreaAvaliacao faa : fichaAreas){
			faa.setSelecionada(false);
		}
		
		return null;
	}
	
	/**
	 * Responsável por aproveitar os quesitos de uma área para outras
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws DAOException
	 */
	public String aproveitarPesos() throws ConfiguracaoAmbienteException, DAOException{
		
		try {

			processador.aproveitarPesos(fichaAreas, quesitosArea,fichaArea);
			addMensagemInformacao("Os pesos foram aproveitados com sucesso.");
			return redirect(consultar());
			
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
		
	}
	
	/**
	 * Responsável por marcar/desmarcar todas as áreas
	 * 
	 * @param e
	 */
	public void marcarTodos(ValueChangeEvent e){
		selecionaTodos = (boolean)e.getNewValue();
		for(FichaAreaAvaliacao f : fichaAreas)
			if(!(f.equals(fichaArea) || f.getSituacao().isChancelada()))
				f.setSelecionada(selecionaTodos);
	}
	
	/**
	 * Responsável por inicializar a lista de quesitos e itens
	 */
	private void inicializaQuesitosArea(){
		quesitosArea = new ArrayList<FichaAreaQuesito>();
		
		List<QuesitoFichaAvaliacao> quesitos = getDao(QuesitoFichaAvaliacaoDao.class).findByFichaAvaliacao(ficha.getId());
		
		for(QuesitoFichaAvaliacao quesito : quesitos){
			FichaAreaQuesito areaQuesito = new FichaAreaQuesito();
			areaQuesito.setFicha(ficha);
			areaQuesito.setQuesito(quesito);
			areaQuesito.setItens(new ArrayList<FichaAreaItemQuesito>());
			
			for(ItemQuesitoFichaAvaliacao item : quesito.getItens()){
				FichaAreaItemQuesito areaItemQuesito = new FichaAreaItemQuesito();
				areaItemQuesito.setQuesito(quesito);
				areaItemQuesito.setItemQuesito(item);
				areaItemQuesito.setFichaAreaQuesito(areaQuesito);
				
				areaQuesito.getItens().add(areaItemQuesito);
			}
			
			quesitosArea.add(areaQuesito);
		}
	}
	
	/**
	 * Responsável por recuperar os quesitos e itens já existentes no banco
	 */
	private void recuperaQuesitosExistentes(){
		List<FichaAreaQuesito> fichaAreaQuesitos  = getDao(FichaAreaQuesitoDao.class).findByFichaAvaliacao(fichaArea.getId(), fichaArea.getFicha().getId());
		
		for(FichaAreaQuesito areaQuesito : quesitosArea){
			for(FichaAreaQuesito areaQuesitoBanco : fichaAreaQuesitos){
				if(areaQuesito.getQuesito().getNome().equals(areaQuesitoBanco.getQuesito().getNome())){
					
					int j = 0;
					for(FichaAreaItemQuesito areaItem : areaQuesito.getItens()){
						for(FichaAreaItemQuesito areaItemBanco : areaQuesitoBanco.getItens()){
							if(areaItem.getItemQuesito().getNome().equals(areaItemBanco.getItemQuesito().getNome())){
								areaItemBanco.setSelecionado(true);
								areaItemBanco.setItemQuesito(areaItem.getItemQuesito());
								areaQuesito.getItens().set(j, areaItemBanco);
								break;
							}
						}
						j++;
					}
					
					areaQuesito.setId(areaQuesitoBanco.getId());
					areaQuesito.setPeso(areaQuesitoBanco.getPeso());
					areaQuesito.setFichaArea(areaQuesitoBanco.getFichaArea());
					
					break;
				}
			}
		}
	}
	
	/**
	 * Responsável por visualizar os dados dos pesos das áreas
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public void visualizar() throws DAOException{
		checkTransacao(TRANSACAO);
		
		long idArea = getParameterLong("idArea");
		long idFicha = getParameterLong("idFicha");
		
		fichaArea = getGenericDao().findByPrimaryKey(FichaAreaAvaliacao.class, idArea);
		quesitosArea = getDao(FichaAreaQuesitoDao.class).findByFichaAvaliacao(idArea, idFicha);
	}
	
	/**
	 * Responsável por cancelar o preenchimento dos pesos da área selecionada
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws DAOException
	 */
	public String cancelarPreenchimentoPesos() throws ConfiguracaoAmbienteException, DAOException{
		finalizarOperacao();
		return redirect(LISTAGEM);
	}
	
	/**
	 * Responsável por cadastrar uma atribuição de pesos para uma ficha de avaliação
	 * 
	 * @return
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public String cadastrar() throws DAOException{

		try {
			
			processador.cadastrar(fichaArea, quesitosArea, true);
			addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Atribuição de Pesos à Ficha de Avaliação");
			
			finalizarOperacao();
			
			return consultar();
			
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por inicializar o período e etapa de avaliação ao selecionar o 
	 * tipo da avaliação
	 */
	public void selecionaTipoAvaliacao(){
		modalidade = new ProgramaModalidade();
		periodo = new PeriodoAvaliacao();
		etapa = new EtapaAvaliacao();
		ficha = new FichaAvaliacao();
	}
	
	/**
	 * Responsável por inicializar a etapa de avaliação ao selecionar o período da avaliação
	 */
	public void selecionaPeriodoAvaliacao(){
		modalidade = new ProgramaModalidade();
		etapa = new EtapaAvaliacao();
		ficha = new FichaAvaliacao();
	}
	
	/**
	 * Responsável por inicializar a ficha de avaliação ao selecionar a etapa da avaliação
	 */
	public void selecionaEtapaAvaliacao(){
		modalidade = new ProgramaModalidade();
		ficha = new FichaAvaliacao();
	}
	
	public void selecionaModalidade(){
		ficha = new FichaAvaliacao();
	}
	
	/**
	 * Responsável por recuperar todos os tipos de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getTiposAvaliacao() throws Exception {
		return toSelectItens(getGenericDao().findAll(TipoAvaliacao.class, "nmTipoAvaliacao", "ASC"), "id", "nmTipoAvaliacao");
	}
	
	/**
	 * Responsável por recuperar os períodos de avaliação de acordo com o tipo de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getPeriodosAvaliacao() throws Exception {
		return toSelectItens(getGenericDao().findByField(PeriodoAvaliacao.class, 
			"tipoAvaliacao.id", tipo.getId(), "nmPeriodoAvaliacao", "ASC"), "id", "nmPeriodoAvaliacao");
	}
	
	/**
	 * Responsável por recuperar as etapas de avaliação de acordo com o tipo e período de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getEtapasAvaliacao() throws Exception {
		return toSelectItens(getDao(EtapaAvaliacaoDao.class).
			findByTipoPeriodo(tipo.getId(), periodo.getId()), "id", "nmEtapaAvaliacao");
	}
	
	/**
	 * Responsável por recuperar as fichas de avaliação de acordo com a etapa
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getFichasAvaliacao() throws Exception {
		return toSelectItens(getDao(FichaAvaliacaoDao.class).findGeral(tipo.getId(), periodo.getId(), etapa.getId(), modalidade.getId()), "id", "nome");
	}
	
	/**
	 * Responsável por recuperar todas as modalidades de programa
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getModalidadesPrograma() throws Exception {
		return toSelectItens(getGenericDao().findAll(ProgramaModalidade.class, "nome", "ASC"), "id", "nome");
	}

	public TipoAvaliacao getTipo() {
		return tipo;
	}

	public void setTipo(TipoAvaliacao tipo) {
		this.tipo = tipo;
	}

	public PeriodoAvaliacao getPeriodo() {
		return periodo;
	}

	public void setPeriodo(PeriodoAvaliacao periodo) {
		this.periodo = periodo;
	}

	public EtapaAvaliacao getEtapa() {
		return etapa;
	}

	public void setEtapa(EtapaAvaliacao etapa) {
		this.etapa = etapa;
	}

	public ProgramaModalidade getModalidade() {
		return modalidade;
	}

	public void setModalidade(ProgramaModalidade modalidade) {
		this.modalidade = modalidade;
	}

	public FichaAvaliacao getFicha() {
		return ficha;
	}

	public void setFicha(FichaAvaliacao ficha) {
		this.ficha = ficha;
	}

	public List<AreaAvaliacao> getAreas() {
		return areas;
	}

	public void setAreas(List<AreaAvaliacao> areas) {
		this.areas = areas;
	}

	public FichaAreaAvaliacao getFichaArea() {
		return fichaArea;
	}

	public void setFichaArea(FichaAreaAvaliacao fichaArea) {
		this.fichaArea = fichaArea;
	}

	public List<FichaAreaQuesito> getQuesitosArea() {
		return quesitosArea;
	}

	public void setQuesitosArea(List<FichaAreaQuesito> quesitosArea) {
		this.quesitosArea = quesitosArea;
	}

	public List<FichaAreaAvaliacao> getFichaAreas() {
		return fichaAreas;
	}

	public void setFichaAreas(List<FichaAreaAvaliacao> fichaAreas) {
		this.fichaAreas = fichaAreas;
	}

	public boolean isSelecionaTodos() {
		return selecionaTodos;
	}

	public void setSelecionaTodos(boolean selecionaTodos) {
		this.selecionaTodos = selecionaTodos;
	}

}