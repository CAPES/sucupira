package br.gov.capes.sucupira.qualis.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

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
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.qualis.dao.AcessoVeiculoPublicacaoDao;
import br.gov.capes.sucupira.qualis.dao.ColetaDao;
import br.gov.capes.sucupira.qualis.dao.EventoClassificacaoDao;
import br.gov.capes.sucupira.qualis.dao.FaseEventoAreaDao;
import br.gov.capes.sucupira.qualis.dao.VeiculoPublicacaoQualisDao;
import br.gov.capes.sucupira.qualis.dominio.AcessoVeiculoPublicacao;
import br.gov.capes.sucupira.qualis.dominio.AnoEventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.FaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.MovimentoAcessoVeiculo;
import br.gov.capes.sucupira.qualis.dominio.TipoSituacaoFaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.VeiculoPublicacao;
import br.gov.capes.sucupira.qualis.negocio.ProcessadorCadastroAcessoClassificacoes;

/**
 * Responsável por liberar o acesso aos coordenadores de área dos relatórios com a lista de periódicos a serem classificados.
 *
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class AcessoVeiculoPublicacaoMBean extends AbstractRelatorioClassificacao{
	
	private final static String TRANSACAO = "qualis_liberarAcessoCoordenadorArea_gerenciar";
	
	private final static String FORM = "/gestao_qualis/acessoCoordenador/formAcessoCoordenador";
	
	private final static String FORM_PERIODICOS = "/gestao_qualis/acessoCoordenador/listaPeriodicos";
	
	private final static String FORM_GERAL = "/gestao_qualis/acessoCoordenador/formAcessoGeral";
	
	@EJB
	private ProcessadorCadastroAcessoClassificacoes processador;
	
	private boolean checkIssn;
	
	private boolean checkTitulo;
	
	private boolean checkProducao;
	
	/** Indica o evento de classificação utilizado na consulta. */
	private EventoClassificacao evento;
	
	/** Indica a área de avaliação utilizada na consulta. */
	private AreaAvaliacao area;
	
	/** Indica a área de avaliação utilizada na consulta. */
	private AreaAvaliacao areaConsulta;
	
	private String issn;
	
	private String titulo;
	
	private SubtipoProducao subtipoProducao;
	
	/** Indica as área de avaliação encontradas na consulta de acordo com o evento de classificação. */
	private List<AreaAvaliacao> areas;
	
	private List<FaseEventoArea> fases;
	
	private List<VeiculoPublicacao> periodicos;
	
	private Map<VeiculoPublicacao, Boolean> checkedPeriodicos;
	
	private List<AcessoVeiculoPublicacao> acessosExistentes;
	
	private List<Long> idsVeiculosColeta;
	
	private String nomeAreaRelatorio;
	
	private String nomeArea;
	
	private String nomeEvento;
	
	private boolean marcarTodos;
	
	private boolean marcarTodosPagina;
	
	private Map<FaseEventoArea, Boolean> checkedFases;
	
	/**
	 * Construtor padrão.
	 */
	public AcessoVeiculoPublicacaoMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos.
	 */
	private void reset(){
		evento = new EventoClassificacao();
		area = new AreaAvaliacao();
		areaConsulta = new AreaAvaliacao();
		
		resetConsultaPeriodicos();
		
		areas = new ArrayList<AreaAvaliacao>();
		
		fases = new ArrayList<FaseEventoArea>();
		
		periodicos = new ArrayList<VeiculoPublicacao>();
		checkedPeriodicos = new HashMap<VeiculoPublicacao, Boolean>();
		acessosExistentes = new ArrayList<AcessoVeiculoPublicacao>();
		
		idsVeiculosColeta = new ArrayList<Long>();
		
		nomeAreaRelatorio = new String();
		
		checkedFases = new TreeMap<FaseEventoArea, Boolean>();
		
		inicializaArquivos();
	}
	
	/**
	 * Inicializa os objetos da consulta dos periódicos.
	 */
	private void resetConsultaPeriodicos(){
		checkIssn = false;
		checkTitulo = false;
		checkProducao = false;
		
		issn = new String();
		titulo = new String();
		subtipoProducao = new SubtipoProducao();
		
		areaConsulta = new AreaAvaliacao();
		
		getPaginacao().setPaginaAtual(1);
	}
	
	/**
	 * Responsável por redirecionar para o cadastro do acesso do coordenador.
	 * 
	 * @return
	 */
	public String iniciar(){
		checkTransacao(TRANSACAO);
		reset();
		return redirect(FORM);
	}
	
	/**
	 * Responsável por redirecionar para o cadastro do acesso do coordenador.
	 * 
	 * @return
	 */
	public String iniciarGeral(){
		checkTransacao(TRANSACAO);
		reset();
		return redirect(FORM_GERAL);
	}
	
	/**
	 * Responsável por realizar as consultas das áreas de avaliação.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String consultarAreas() throws DAOException{
		erros = new ListaMensagens();
		
		periodicos = new ArrayList<VeiculoPublicacao>();
		checkedPeriodicos = new HashMap<VeiculoPublicacao, Boolean>();
		acessosExistentes = new ArrayList<AcessoVeiculoPublicacao>();
		idsVeiculosColeta = new ArrayList<Long>();
		fases = new ArrayList<FaseEventoArea>();
		
		if(ValidatorUtil.isEmpty(evento) || ValidatorUtil.isEmpty(area))
			return redirect(FORM);
		
		fases = getDao(FaseEventoAreaDao.class).findByEventoArea(evento.getId(), area.getId(), TipoProducao.BIBLIOGRAFICA);
		
		if(ValidatorUtil.isEmpty(fases))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(FORM);
	}
	
	/**
	 * Responsável por realizar as consultas das áreas de avaliação.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String consultarFases() throws DAOException{
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(evento, "Evento de Classificação", erros);
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return redirect(FORM_GERAL);
		}
		
		fases = getDao(FaseEventoAreaDao.class).findByEventoSituacoes(evento.getId(), TipoProducao.BIBLIOGRAFICA, TipoSituacaoFaseEventoArea.getTiposLiberacaoAcessoCoordenador());
		
		if(ValidatorUtil.isEmpty(fases))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		checkedFases = new TreeMap<FaseEventoArea, Boolean>();
		for(FaseEventoArea f : fases)
			checkedFases.put(f, false);
		
		return redirect(FORM_GERAL);
	}
	
	/**
	 * Responsável por selecionar os periódicos especificos que poderão ter acesso.
	 * 
	 * @param fase
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public String alterarPeriodicos(FaseEventoArea fase) throws DAOException, ConfiguracaoAmbienteException{
		checkTransacao(TRANSACAO);
		
		if(!isPermiteAlterarAcessos())
			return null;
		
		idsVeiculosColeta = new ArrayList<Long>();
		periodicos = new ArrayList<VeiculoPublicacao>();
		
		nomeEvento = fase.getEvento().getNome().toUpperCase();
		nomeArea = fase.getArea().getNome().toUpperCase();
		marcarTodos = true;
		
		areaConsulta = fase.getArea();
		
		synchronized(this) {
			resetConsultaPeriodicos();
			
			idsVeiculosColeta = getDao(ColetaDao.class).findIdsVeiculosColetaByAreaAno(fase.getArea().getId(), getAnos());
			acessosExistentes = getDao(AcessoVeiculoPublicacaoDao.class).findByEvento(fase.getEvento().getId(), fase.getArea().getId());
			
			if(ValidatorUtil.isEmpty(idsVeiculosColeta)){
				addMensagemErro("Esta área de avaliação não possui veículos de publicação.");
				return null;
			}
			
			if(ValidatorUtil.isNotEmpty(acessosExistentes)){
				for(AcessoVeiculoPublicacao acesso : acessosExistentes)
					checkedPeriodicos.put(acesso.getVeiculo(), acesso.isAcessoCoordenador());	
			}else{
				for(Long idVeiculo : idsVeiculosColeta){
					VeiculoPublicacao v = new VeiculoPublicacao();
					v.setId(idVeiculo);
					
					if(!checkedPeriodicos.containsKey(v))
						checkedPeriodicos.put(v, marcarTodos);
				}
			}
			
			if(ValidatorUtil.isNotEmpty(acessosExistentes) && acessosExistentes.size() != idsVeiculosColeta.size()){
				for(Long idVeiculo : idsVeiculosColeta){
					VeiculoPublicacao v = new VeiculoPublicacao();
					v.setId(idVeiculo);
					
					if(!checkedPeriodicos.containsKey(v))
						checkedPeriodicos.put(v, false);
				}
			}
			
			return redirect(FORM_PERIODICOS);
		}
	}
	
	/**
	 * Responsável por recuperar os periodicos.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String consultarPeriodicos() throws DAOException{
		erros = new ListaMensagens();
		
		if(checkIssn)
			ValidatorUtil.validateRequiredFiltroBusca(issn, "ISSN", erros);
		
		if(checkTitulo)
			ValidatorUtil.validateRequiredFiltroBusca(titulo, "Título", erros);

		if(checkProducao)
			ValidatorUtil.validateRequiredFiltroBusca(subtipoProducao, "Tipo de Produção", erros);

		if(!erros.isEmpty()){
			addMensagens(erros);
			return FORM_PERIODICOS;
		}
		
		getPaginacao().setPaginaAtual(1);
		
		carregarDadosListagem();
		
		if(ValidatorUtil.isEmpty(periodicos))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(FORM_PERIODICOS);
	}
	
	@Override
	public void carregarDadosListagem() throws DAOException{
		String codigoIssn = null;
		String nomeTitulo = null;
		
		marcarTodosPagina = false;
		
		if(checkIssn)
			codigoIssn = issn;
		
		if(checkTitulo)
			nomeTitulo = titulo;
		
		if(ValidatorUtil.isNotEmpty(area))
			periodicos = getDao(VeiculoPublicacaoQualisDao.class).findByArea(areaConsulta.getId(), codigoIssn, nomeTitulo, SubtipoProducao.ARTIGO_EM_PERIODICO, idsVeiculosColeta, getPaginacao());
		
		if(ValidatorUtil.isNotEmpty(periodicos)){
			for(VeiculoPublicacao v : periodicos)
				if(!checkedPeriodicos.containsKey(v))
					checkedPeriodicos.put(v, marcarTodos);
		}
	}
	
	/**
	 * Responsável por marcar todos os veículos de uma página.
	 * 
	 * @param e
	 */
	public void marcarTodosVeiculosPagina(ValueChangeEvent e){
		marcarTodosPagina = (boolean) e.getNewValue();
		
		if(marcarTodosPagina){
			if(ValidatorUtil.isNotEmpty(periodicos)){
				for(VeiculoPublicacao v : periodicos)
					if(checkedPeriodicos.containsKey(v))
						checkedPeriodicos.put(v, Boolean.TRUE);
			}
		}else{
			if(ValidatorUtil.isNotEmpty(periodicos)){
				for(VeiculoPublicacao v : periodicos)
					if(checkedPeriodicos.containsKey(v))
						checkedPeriodicos.put(v, Boolean.FALSE);
			}
		}
	}
	
	private Collection<Integer> getAnos(){
		Collection<Integer> anos = new ArrayList<Integer>();
		
		if(ValidatorUtil.isEmpty(evento.getAnosEvento())){
			evento = getGenericDao().findByPrimaryKey(evento);
			evento.getAnosEvento().iterator();
		}
		
		if(ValidatorUtil.isNotEmpty(evento) && ValidatorUtil.isNotEmpty(evento.getAnosEvento()))
			for(AnoEventoClassificacao a : evento.getAnosEvento())
				anos.add(a.getAno());
		
		return anos;
	}
	
	/**
	 * Responsável por adicionar os periódicos selecionados para liberar o acesso.
	 * 
	 * @return
	 */
	public String concluirPeriodicos(){
		idsVeiculosColeta = new ArrayList<Long>();
		return redirect(FORM);
	}
	
	public String cancelarPeriodicos(){
		idsVeiculosColeta = new ArrayList<Long>();
		return redirect(FORM);
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos.
	 * 
	 * @return
	 */
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(evento, "Evento de Classificação", lista);
		ValidatorUtil.validateRequired(area, "Área de Avaliação", lista);
		
		if(ValidatorUtil.isNotEmpty(fases)){
			if(ValidatorUtil.isNotEmpty(fases.get(0).getEvento()) && !fases.get(0).getEvento().equals(evento))
				lista.addErro("O evento de classificação foi alterada. É necessário realizar novamente a consulta para liberar o acesso para o novo evento de classificação.");
			
			if(ValidatorUtil.isNotEmpty(fases.get(0).getArea()) && !fases.get(0).getArea().equals(area))
				lista.addErro("A área de avaliação foi alterada. É necessário realizar novamente a consulta para liberar o acesso para a nova área de avaliação.");
		}
		
		if(lista.isEmpty() && !getDao(FaseEventoAreaDao.class).isPermiteAlterarFaseEventoArea(area.getId(), evento.getId()))
			lista.addErro("Não é possível liberar o acesso ao coordenador em razão de alguns veículos deste evento e área de avaliação já terem sido homologados.");
		
		if(!lista.isEmpty())
			addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Verifica se a área e o evento possui algum veículo já homologado.
	 * 
	 * @return
	 */
	public boolean isPermiteAlterarAcessos(){
		ListaMensagens lista = new ListaMensagens();
		
		if(!getDao(FaseEventoAreaDao.class).isPermiteAlterarFaseEventoArea(area.getId(), evento.getId()))
			lista.addErro("Não é possível liberar o acesso ao coordenador em razão de alguns veículos deste evento e área de avaliação já terem sido homologados.");
		
		if(!lista.isEmpty())
			addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por cadastrar o acesso aos veículos de publicação para os coordenadores de área.
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String cadastrar() throws Exception{
		try {
			checkTransacao(TRANSACAO);
			
			if(!validate())
				return null;
			
			MovimentoAcessoVeiculo movimento = new MovimentoAcessoVeiculo();
			movimento.setEvento(evento);
			movimento.setArea(area);
			movimento.setMarcarTodos(marcarTodos);
			movimento.setIdsVeiculosColeta(idsVeiculosColeta);
			movimento.setAcessosExistentes(acessosExistentes);
			movimento.setCheckedPeriodicos(checkedPeriodicos);
			movimento.setUsuario(getUsuarioLogado());
			
			processador.validate(movimento);
			
			processador.processar(movimento);
			
			addMensagemAviso("O acesso ao coordenador de área está sendo liberado. A conclusão ou qualquer anormalidade será informada por e-mail.");
			
			finalizarOperacao();
			
			reset();
			
			return iniciar();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por cadastrar o acesso aos veículos de publicação para os coordenadores de área.
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String cadastrarAcessoGeral() throws Exception{
		try {
			checkTransacao(TRANSACAO);
			
			List<FaseEventoArea> fases = new ArrayList<FaseEventoArea>();
			for(Entry<FaseEventoArea, Boolean> entry : checkedFases.entrySet())
				if(entry.getValue())
					fases.add(entry.getKey());
			
			if(ValidatorUtil.isEmpty(fases)){
				addMensagemErro("É necessário selecionar pelo menos uma área de avaliação para a liberação dos acessos aos coordenadores.");
				return null;
			}
			
			processador.processar(fases, getUsuarioLogado());
			
			addMensagemAviso("Os acessos aos coordenadores de área estão sendo liberados. A conclusão ou qualquer anormalidade será informada por e-mail.");
			
			finalizarOperacao();
			
			reset();
			
			return iniciarGeral();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * 
	 * @param fase
	 * @throws Exception
	 */
	private void gerarArquivo(FaseEventoArea fase) throws Exception{
		if(!getDao(AcessoVeiculoPublicacaoDao.class).existeAcessoCoordenador(fase.getId())){
			addMensagemErro("Não existem veículos de publicação com permissão de acesso ao coordenador de área.");
			return;
		}
		
		nomeAreaRelatorio = fase.getArea().getNome();
		
		setRelatorioDav();
		
		gerarRelatorio(fase.getEvento(), fase.getArea(), subtipoProducao, null);
	}
	
	/**
	 * 
	 * @return
	 * @throws Exception
	 */
	public String exportarArquivo(FaseEventoArea fase) throws Exception{
		gerarArquivo(fase);
		return redirect(FORM);
	}
	
	/**
	 * 
	 * @param fase
	 * @return
	 * @throws Exception
	 */
	public String exportarArquivoGeral(FaseEventoArea fase) throws Exception{
		gerarArquivo(fase);
		return redirect(FORM_GERAL);
	}
	
	public String selecionarTodosVeiculos(){
		if(!marcarTodos)
			for(Entry<VeiculoPublicacao, Boolean> e : checkedPeriodicos.entrySet())
				e.setValue(true);
		else 
			for(Entry<VeiculoPublicacao, Boolean> e : checkedPeriodicos.entrySet())
				e.setValue(false);
		
		marcarTodos = !marcarTodos;
		
		return null;
	}
	
	public boolean isMarcarTodos(){
		return marcarTodos;
	}
	
	/**
	 * Responsável por inicializar o mapa de áreas/periódicos ao selecionar um evento de classificação.
	 * 
	 * @param e
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public void selecionaEventoClassificacao() throws DAOException, ConfiguracaoAmbienteException{
		fases = new ArrayList<FaseEventoArea>();
		areas = new ArrayList<AreaAvaliacao>();
		area = new AreaAvaliacao();
		
		if(ValidatorUtil.isNotEmpty(evento))
			areas = getDao(FaseEventoAreaDao.class).findAreasByEvento(evento.getId());
	}
	
	/**
	 * Responsável por recuperar todos os eventos de classificação ativos.
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getEventos() throws DAOException, Exception{
		return toSelectItens(getDao(EventoClassificacaoDao.class).findEventosClassificacaoAtivosByTipoProducao(TipoProducao.BIBLIOGRAFICA), "id", "nome");
	}
	
	/**
	 * Responsável por recuperar todas as áreas de avaliação ativas.
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasAvaliacao() throws DAOException, Exception{
		return toSelectItens(areas, "id", "nome");
	}
	
	public String getMensagemExportando(){
		return "Exportando Arquivo de Veículos de Publicação da Área de " + nomeAreaRelatorio;
	}
	
	public String getArquivoDownload(){
		return "Clique aqui para realizar o download do arquivo de Veículos de Publicação da Área de " + nomeAreaRelatorio;
	}
	
	@Override
	public String getMensagemAviso(){
		return "O relatório exportado de veículos de publicação está sendo gerado, por favor aguarde. Isso poderá levar alguns minutos.";
	}

	public boolean isCheckIssn() {
		return checkIssn;
	}

	public void setCheckIssn(boolean checkIssn) {
		this.checkIssn = checkIssn;
	}

	public boolean isCheckTitulo() {
		return checkTitulo;
	}

	public void setCheckTitulo(boolean checkTitulo) {
		this.checkTitulo = checkTitulo;
	}

	public boolean isCheckProducao() {
		return checkProducao;
	}

	public void setCheckProducao(boolean checkProducao) {
		this.checkProducao = checkProducao;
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

	public String getIssn() {
		return issn;
	}

	public void setIssn(String issn) {
		this.issn = issn;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public SubtipoProducao getSubtipoProducao() {
		return subtipoProducao;
	}

	public void setSubtipoProducao(SubtipoProducao subtipoProducao) {
		this.subtipoProducao = subtipoProducao;
	}

	public List<FaseEventoArea> getFases() {
		return fases;
	}

	public void setFases(List<FaseEventoArea> fases) {
		this.fases = fases;
	}

	public List<VeiculoPublicacao> getPeriodicos() {
		return periodicos;
	}

	public void setPeriodicos(List<VeiculoPublicacao> periodicos) {
		this.periodicos = periodicos;
	}

	public Map<VeiculoPublicacao, Boolean> getCheckedPeriodicos() {
		return checkedPeriodicos;
	}

	public void setCheckedPeriodicos(
			Map<VeiculoPublicacao, Boolean> checkedPeriodicos) {
		this.checkedPeriodicos = checkedPeriodicos;
	}

	public List<AcessoVeiculoPublicacao> getAcessosExistentes() {
		return acessosExistentes;
	}

	public void setAcessosExistentes(List<AcessoVeiculoPublicacao> acessosExistentes) {
		this.acessosExistentes = acessosExistentes;
	}

	public String getNomeArea() {
		return nomeArea;
	}

	public String getNomeEvento() {
		return nomeEvento;
	}

	public boolean isMarcarTodosPagina() {
		return marcarTodosPagina;
	}

	public void setMarcarTodosPagina(boolean marcarTodosPagina) {
		this.marcarTodosPagina = marcarTodosPagina;
	}

	public void setAreas(List<AreaAvaliacao> areas) {
		this.areas = areas;
	}

	public Map<FaseEventoArea, Boolean> getCheckedFases() {
		return checkedFases;
	}

	public void setCheckedFases(Map<FaseEventoArea, Boolean> checkedFases) {
		this.checkedFases = checkedFases;
	}

}