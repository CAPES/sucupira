package br.gov.capes.sucupira.qualis.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CollectionUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddAutorProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupira.qualis.dao.ClassificacaoProducaoDao;
import br.gov.capes.sucupira.qualis.dao.ComissaoClientelaQualisDao;
import br.gov.capes.sucupira.qualis.dao.EstratoDao;
import br.gov.capes.sucupira.qualis.dao.EventoClassificacaoDao;
import br.gov.capes.sucupira.qualis.dao.ProducaoPublicacaoQualisDao;
import br.gov.capes.sucupira.qualis.dao.SugestaoClassificacaoProducaoDao;
import br.gov.capes.sucupira.qualis.dominio.CalculoEstatisticaProducaoQualis;
import br.gov.capes.sucupira.qualis.dominio.ComissaoClientelaQualis;
import br.gov.capes.sucupira.qualis.dominio.Estrato;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.SugestaoClassificacaoProducao;
import br.gov.capes.sucupira.qualis.negocio.ProcessadorClassificacaoProducao;
import br.gov.capes.sucupira.qualis.negocio.ProcessadorDocumentoQualis;
import jxl.read.biff.BiffException;

/**
 * Responsável por realizar as operações que envolve a indicação das classificações dos veículos.
 *
 * @author Igor Linnik
 *
 */
@Named
@SessionScoped
public class IndicarClassificacaoProducaoMBean extends AbstractRelatorioClassificacao{
	
	private final static String TRANSACAO = "qualis_indicarClassificacao_gerenciar";
	
	private final static String CONSULTA_AREAS = "/gestao_qualis/indicarClassificacao/producao/consultaAreasIndicarClassificacao";
	
	private final static String FORM_INDICAR = "/gestao_qualis/indicarClassificacao/producao/formIndicarClassificacao";
	
	@EJB
	private ProcessadorClassificacaoProducao processador;
	
	@EJB
	private ProcessadorDocumentoQualis processadorDocumento;
	
	/** Indica o evento de classificação utilizado na consulta. */
	private EventoClassificacao evento;
	
	/** Indica a área de avaliação selecionar para a classificação dos veículos. */
	private AreaAvaliacao area;
	
	/** Indica os eventos de classificação encontrados na consulta. */
	private List<EventoClassificacao> eventos;
	
	/** Indica as área de avaliação encontradas na consulta de acordo com o evento de classificação. */
	private List<AreaAvaliacao> areas;
	
	/** Variáveis usadas como parâmetro para a consulta de produções */
	private String nomeTituloConsulta;
	private String sgEstratoConsulta;
	private Long anoProducaoConsulta;
	
	private List<Estrato> estratos;	
	
	private boolean checkTitulo;
	
	private boolean checkAno;
	
	private boolean checkEstrato;	
	
	private String issn;
	
	private String titulo;
	
	private Long ano;
	
	private Estrato estrato;
	
	private boolean periodico;
	
	private SubtipoProducao subtipoProducao;
	
	private List<AddProducao> producoes;
	
	private ComissaoClientelaQualis comissao;
	
	private Map<AddProducao, SugestaoClassificacaoProducao> mapaSugestoesExistentes;
	
	private List<AddProducao> producoesPublicacao;
	
	private CalculoEstatisticaProducaoQualis estatistica;
	
	/**
	 * Construtor padrão.
	 */
	public IndicarClassificacaoProducaoMBean(){
		reset();
		resetConsultaPeriodicos();
	}
	
	/**
	 * Inicializa os objetos.
	 */
	private void reset(){
		subtipoProducao = new SubtipoProducao();
		evento = new EventoClassificacao();
		
		area = new AreaAvaliacao();
		titulo = "";
		ano = null;
		estrato = new Estrato();
		checkEstrato = false;
		checkTitulo = false;
		checkAno = false;
		areas = new ArrayList<AreaAvaliacao>();
		estratos = new ArrayList<Estrato>();
		
		producoes = new ArrayList<AddProducao>();
		
		mapaSugestoesExistentes = new HashMap<AddProducao, SugestaoClassificacaoProducao>();
		
		comissao = new ComissaoClientelaQualis();
		
		setPaginacao(new PaginacaoListagem(1));
		
		inicializaArquivos();
	}
	
	/**
	 * Inicializa os objetos da consulta dos periódicos.
	 */
	private void resetConsultaPeriodicos(){
		
		checkTitulo = false;
		checkAno = false;
		checkEstrato = false;
		
		
		issn = new String();
		titulo = new String();
		ano = null;
		estrato = new Estrato();
		periodico = true;
		
		producoes = new ArrayList<AddProducao>();
		mapaSugestoesExistentes = new HashMap<AddProducao, SugestaoClassificacaoProducao>();
	}
	
	/**
	 * Responsável por redirecionar para o cadastro indicação de classificação de veículos.
	 * 
	 * @return
	 */
	public String iniciar(){
		checkTransacao(TRANSACAO);
		
		reset();
		
		Collection<Long> idsArea = CollectionUtil.getIds(getUsuarioLogado().getConsultor().getAreasQualis());
		if(ValidatorUtil.isEmpty(idsArea)){
			addMensagemErro("Não existem eventos de classificação para serem avaliados.");
			return null;
		}
		
		eventos = getDao(EventoClassificacaoDao.class).findByConsultorAreas(getUsuarioLogado().getId(), TipoProducao.ARTISTICA, idsArea);
		
		return redirect(CONSULTA_AREAS);
	}
	
	/**
	 * Responsável por consultar as áreas de avaliação de um evento de classificação do consultor.
	 * 
	 * @return
	 */
	public String consultarAreas(){
		if(ValidatorUtil.isEmpty(evento))
			areas = new ArrayList<AreaAvaliacao>();
		else
			areas = getDao(EventoClassificacaoDao.class).findAreasQualisArtisticoByEventoConsultorAreas(evento.getId(), subtipoProducao.getId(),
						getUsuarioLogado().getId(), CollectionUtil.getIds(getUsuarioLogado().getConsultor().getAreasQualis()));
		
		return redirect(CONSULTA_AREAS);
	}
	
	/**
	 * Valida os campos informados para a seleção a área de avaliação
	 * @return
	 */
	private boolean validateSelecionarArea(){
		ListaMensagens lista = new ListaMensagens();
		ValidatorUtil.validateRequired(subtipoProducao, "Tipo de Produção", lista);
		ValidatorUtil.validateRequired(evento, "Evento de Classificação", lista);
		addMensagens(lista);
		return lista.isEmpty();
	}
	
	/**
	 * Seleciona uma área de avaliação para a classificação do veículo.
	 * 
	 * @param a
	 * @return
	 * @throws Exception 
	 */
	public String selecionarArea(AreaAvaliacao a) throws Exception{
		if(!validateSelecionarArea())
			return null;
		
		iniciarOperacao();
		
		inicializaArquivos();
		
		subtipoProducao = getGenericDao().findByPrimaryKey(subtipoProducao);
		evento = getGenericDao().findByPrimaryKey(evento);
		area = getGenericDao().findByPrimaryKey(a);
		
		estratos = getDao(EstratoDao.class).findListBySubtipos(subtipoProducao.getId());
		
		mapaSugestoesExistentes = getDao(SugestaoClassificacaoProducaoDao.class).findByEventoArea(getUsuarioLogado().getId(), evento.getId(), area.getId(), subtipoProducao.getId());
		
		comissao = getDao(ComissaoClientelaQualisDao.class).findByEventoArea(getUsuarioLogado().getPessoaFisica().getId(), evento.getId(), area.getId());
		
		producoes = getDao(ProducaoPublicacaoQualisDao.class).findComPermissaoComissao(area.getId(), evento.getId(), null, null, subtipoProducao.getId(), comissao.getId(), null, null);
		
		montaClassificacao(producoes);
		
		producoesPublicacao = new ArrayList<AddProducao>(producoes);
		for(AddProducao p : producoesPublicacao){
			if(p.getTransientsQualis().get("sugestao") == null)
				p.getTransientsQualis().put("sugestao", new SugestaoClassificacaoProducao());
		}
		
		producoes = new ArrayList<AddProducao>();		
		
		return redirect(FORM_INDICAR);
	}
	
	/**
	 * Valida os filtros da consulta de produções
	 * @return
	 */
	private boolean validateConsultarProducoes(){
		ListaMensagens lista = new ListaMensagens();
		if(checkTitulo){
			ValidatorUtil.validateRequiredFiltroBusca(titulo, "Título", lista);
		}
		if(checkAno){
			ValidatorUtil.validateRequiredFiltroBusca(ano, "Ano da Produção", lista);
		}
		
		addMensagens(lista);
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por recuperar os periodicos.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String consultarProducoes() throws DAOException{
		if(!validateConsultarProducoes()){
			return null;
		}
		
		setVariaveisConsultarProducoes();
		
		carregarDadosListagem();
		
		if(ValidatorUtil.isEmpty(producoes))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(FORM_INDICAR);
	}
	
	/**
	 * Seta as variáveis para consultar as produções
	 */
	private void setVariaveisConsultarProducoes() {
		nomeTituloConsulta = null;
		sgEstratoConsulta = null;
		anoProducaoConsulta = null;
		if(checkTitulo){
			nomeTituloConsulta = titulo;
		}
		if(checkAno){
			anoProducaoConsulta = ano;
		}
		if(checkEstrato){
			if(estrato.getId() != 0){
				estrato = getDao(ProducaoPublicacaoQualisDao.class).findByPrimaryKey(estrato);
				sgEstratoConsulta = estrato.getSigla();
			} else{
				sgEstratoConsulta = "";
			}
		}
		setPaginacao(new PaginacaoListagem(1));
	}
	
	@Override
	public void carregarDadosListagem() throws DAOException{
		producoes = getDao(ProducaoPublicacaoQualisDao.class).findComPermissaoComissao(
																		area.getId(), 
																		evento.getId(), 
																		nomeTituloConsulta, 
																		sgEstratoConsulta, 
																		subtipoProducao.getId(), 
																		comissao.getId(), 
																		anoProducaoConsulta, 
																		getPaginacao()
															);
		
		atualizaListagemClassificacoesImportadas();
		
		preencherAutores();
		
		if(ValidatorUtil.isNotEmpty(producoes))
			montaClassificacao(producoes);
	}
	
	/**
	 * Preenche os autores das produções.
	 */
	private void preencherAutores(){
		List<Long> idsProducoes = new ArrayList<Long>();
		
		if(ValidatorUtil.isNotEmpty(producoes)){
			for(AddProducao p : producoes)
				idsProducoes.add(p.getId());
				
			Map<Long, List<AddAutorProducao>> mapAutores = getDao(ClassificacaoProducaoDao.class).findAutoresProducao(idsProducoes);
			for(AddProducao p : producoes){
				p.setAutores(mapAutores.get(p.getId()));				
			}
		}
	}
	
	/**
	 * Preenche os autores das todas as produções para a exportação.
	 */
	private void preencherAutoresRelatorio(){
		List<Long> idsProducoes = new ArrayList<Long>();
		
		if(ValidatorUtil.isNotEmpty(producoesPublicacao)){
			for(AddProducao p : producoesPublicacao)
				idsProducoes.add(p.getId());
				
			Map<Long, List<AddAutorProducao>> mapAutores = getDao(ClassificacaoProducaoDao.class).findAutoresProducao(idsProducoes);
			for(AddProducao p : producoesPublicacao){
				p.setAutores(mapAutores.get(p.getId()));				
			}
		}
	}
	
	private void montaClassificacao(List<AddProducao> producoes){
		if(ValidatorUtil.isNotEmpty(producoes)){
			for(AddProducao p : producoes){
				if(mapaSugestoesExistentes.containsKey(p)){
					p.getTransientsQualis().put("sugestao", mapaSugestoesExistentes.get(p));
					
					if(((SugestaoClassificacaoProducao)p.getTransientsQualis().get("sugestao")).getEstrato() == null ||((SugestaoClassificacaoProducao)p.getTransientsQualis().get("sugestao")).getEstrato().getId() == 0){
						mapaSugestoesExistentes.get(p).setEstrato(new Estrato());
						((SugestaoClassificacaoProducao)p.getTransientsQualis().get("sugestao")).setEstrato(new Estrato());
					}
					else{
						Estrato estratoClonado = mapaSugestoesExistentes.get(p).getEstrato() == null ?  null : mapaSugestoesExistentes.get(p).getEstrato().clone();
						((SugestaoClassificacaoProducao)p.getTransientsQualis().get("sugestao")).setEstrato(estratoClonado);
					}
				}
				else{
					SugestaoClassificacaoProducao s = new SugestaoClassificacaoProducao();
					s.setEstrato(new Estrato());
					
					p.getTransientsQualis().put("sugestao", s);
					mapaSugestoesExistentes.put(p, s);
				}
			}
		}
	}
	
	/**
	 * 
	 * @return
	 * @throws Exception
	 */
	public String exportarArquivo() throws Exception{
		montaClassificacao(producoes);
		
		List<AddProducao> producoes = new ArrayList<AddProducao>();
		producoes.addAll(producoesPublicacao);
		
		if(ValidatorUtil.isNotEmpty(producoes)){
			for(AddProducao p : producoes){
				if(this.producoes.contains(p))
					producoes.set(producoes.indexOf(p), this.producoes.get(this.producoes.indexOf(p)));
			}
		}
		
		setRelatorioComissao();
		preencherAutoresRelatorio();
		gerarRelatorioProducao(evento, area, subtipoProducao, producoes);
		
		return redirect(FORM_INDICAR);
	}
	
	/**
	 * Responsável por cadastrar uma indicação de classificação.
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String cadastrar() throws Exception{
		try {
			checkTransacao(TRANSACAO);
			
			if(ValidatorUtil.isNotEmpty(producoesPublicacao)){
				for(AddProducao p : producoesPublicacao){
					if(producoes.contains(p))
						producoesPublicacao.set(producoesPublicacao.indexOf(p), producoes.get(producoes.indexOf(p)));
				}
			}
			
			processador.sugerirClassificacoes(evento, area, subtipoProducao, producoesPublicacao);
			
			for(AddProducao p : producoesPublicacao)
				if(ValidatorUtil.isEmpty(((SugestaoClassificacaoProducao)p.getTransientsQualis().get("sugestao")).getEstrato()))
					((SugestaoClassificacaoProducao)p.getTransientsQualis().get("sugestao")).setEstrato(new Estrato());
			
			
			addMensagemInformacao(MensagensArquitetura.INFORMACOES_SALVAS_COM_SUCESSO);
			
			return null;
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	public void calculaIndices(){
		if(ValidatorUtil.isNotEmpty(producoesPublicacao)){
			for(AddProducao p : producoesPublicacao){
				if(producoes.contains(p))
					producoesPublicacao.set(producoesPublicacao.indexOf(p), producoes.get(producoes.indexOf(p)));
			}
		}
		
		estatistica = new CalculoEstatisticaProducaoQualis(producoesPublicacao);
	}
	
	private void atualizaListagemClassificacoesImportadas(){
		if(ValidatorUtil.isNotEmpty(producoesPublicacao) && ValidatorUtil.isNotEmpty(producoes)){
			for(AddProducao p : producoesPublicacao)
				if(producoes.contains(p))
					producoes.set(producoes.indexOf(p), p);
		}
	}
	
	/**
	 * Anexa um documento que representa um arquivo xls com os índices dos veículos.
	 * 
	 * @return
	 * @throws Exception 
	 * @throws BiffException 
	 */
	public String importarArquivo() throws Exception{
		Map<Long, String> dados = getConteudoRelatorioProducao();
		
		if(isExisteMensagensErro())
			return null;
		
		if(ValidatorUtil.isEmpty(dados)) {
			addMensagemErro("Este não é um arquivo válido para realizar a importação das classificações.");
			return null;
		}
		
		for(AddProducao p : producoesPublicacao){
			if(dados.containsKey(p.getId())){
				String estrato = dados.get(p.getId());
				
				if(p.getTransientsQualis().get("sugestao") == null)
					p.getTransientsQualis().put("sugestao", new SugestaoClassificacaoProducao());
				
				if(ValidatorUtil.isEmpty(estrato))
					((SugestaoClassificacaoProducao)p.getTransientsQualis().get("sugestao")).setEstrato(new Estrato());
				else{
					for(Estrato e : estratos){
						if(StringUtil.trim(e.getSigla()).equals(estrato)){
							((SugestaoClassificacaoProducao)p.getTransientsQualis().get("sugestao")).setEstrato(e.clone());
							break;
						}
					}
					
					if(ValidatorUtil.isEmpty(((SugestaoClassificacaoProducao)p.getTransientsQualis().get("sugestao")).getEstrato()))
						((SugestaoClassificacaoProducao)p.getTransientsQualis().get("sugestao")).setEstrato(new Estrato());
				}
				
				mapaSugestoesExistentes.put(p, (SugestaoClassificacaoProducao) p.getTransientsQualis().get("sugestao"));
			}
		}
		
		atualizaListagemClassificacoesImportadas();
		
		addMensagemAviso("Atenção: confira os dados abaixo e clique em salvar, antes de prosseguir.");
		
		return redirect(FORM_INDICAR);
	}
	
	public void selecionaEstrato(AddProducao p) {
		if(((SugestaoClassificacaoProducao)p.getTransientsQualis().get("sugestao")).getEstrato() == null || ((SugestaoClassificacaoProducao)p.getTransientsQualis().get("sugestao")).getEstrato().getId() == 0)
			((SugestaoClassificacaoProducao)p.getTransientsQualis().get("sugestao")).setEstrato(new Estrato());
		else{
			for(Estrato e : estratos){
				if(((SugestaoClassificacaoProducao)p.getTransientsQualis().get("sugestao")).getEstrato().equals(e)){
					((SugestaoClassificacaoProducao)p.getTransientsQualis().get("sugestao")).setEstrato(e.clone());
					break;
				}
			}
		}
	}
	
	
	
	
	
	/**
	 * Recupera os eventos de classificação que o consultor está envolvido.
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public Collection<SelectItem> getEventosClassificacao() throws DAOException, ConfiguracaoAmbienteException{
		return toSelectItens(eventos, "id", "nome");
	}
	
	public Collection<SelectItem> getEstratos() throws DAOException, ConfiguracaoAmbienteException{
		return toSelectItens(estratos, "id", "sigla");
	}
	
	public EventoClassificacao getEvento() {
		return evento;
	}

	public void setEvento(EventoClassificacao evento) {
		this.evento = evento;
	}

	public AreaAvaliacao getArea() {
		return area;
	}

	public void setArea(AreaAvaliacao area) {
		this.area = area;
	}

	public List<AreaAvaliacao> getAreas() {
		return areas;
	}

	public void setAreas(List<AreaAvaliacao> areas) {
		this.areas = areas;
	}
	
	public boolean isCheckTitulo() {
		return checkTitulo;
	}

	public void setCheckTitulo(boolean checkTitulo) {
		this.checkTitulo = checkTitulo;
	}	

	public String getIssn() {
		return issn;
	}

	public void setIssn(String issn) {
		this.issn = issn;
	}

	public boolean isCheckEstrato() {
		return checkEstrato;
	}

	public void setCheckEstrato(boolean checkEstrato) {
		this.checkEstrato = checkEstrato;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public Estrato getEstrato() {
		return estrato;
	}

	public void setEstrato(Estrato estrato) {
		this.estrato = estrato;
	}

	public SubtipoProducao getSubtipoProducao() {
		return subtipoProducao;
	}

	public void setSubtipoProducao(SubtipoProducao subtipoProducao) {
		this.subtipoProducao = subtipoProducao;
	}

	
	
	
	public void setEstratos(List<Estrato> estratos) {
		this.estratos = estratos;
	}
	
	public Boolean getPeriodico() {
		return periodico;
	}

	public void setPeriodico(Boolean periodico) {
		this.periodico = periodico;
	}	
	
	
	public CalculoEstatisticaProducaoQualis getEstatistica() {
		return estatistica;
	}

	public List<AddProducao> getProducoesPublicacao() {
		return producoesPublicacao;
	}

	public void setProducoesPublicacao(List<AddProducao> producoesPublicacao) {
		this.producoesPublicacao = producoesPublicacao;
	}

	public void setEstatistica(CalculoEstatisticaProducaoQualis estatistica) {
		this.estatistica = estatistica;
	}
	
	public List<AddProducao> getProducoes() {
		return producoes;
	}

	public void setProducoes(List<AddProducao> producoes) {
		this.producoes = producoes;
	}

	public boolean isCheckAno() {
		return checkAno;
	}

	public void setCheckAno(boolean checkAno) {
		this.checkAno = checkAno;
	}

	public Long getAno() {
		return ano;
	}

	public void setAno(Long ano) {
		this.ano = ano;
	}
	
	
	
}