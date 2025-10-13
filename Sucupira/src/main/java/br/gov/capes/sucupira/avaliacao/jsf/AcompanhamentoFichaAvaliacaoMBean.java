package br.gov.capes.sucupira.avaliacao.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ConversationScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.avaliacao.dao.AcompanhamentoFichaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.EtapaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.helper.FichaAvaliacaoHelper;
import br.gov.capes.sucupira.gestaoppg.dominio.AbstractCalendario;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.minter_dinter.dao.CalendarioMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.CalendarioMinterDinter;
import br.gov.capes.sucupira.pcn.dao.CalendarioCursosNovosDao;
import br.gov.capes.sucupira.pcn.dominio.CalendarioCursosNovos;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@ConversationScoped
public class AcompanhamentoFichaAvaliacaoMBean extends SucupiraMBean {

	private static final String TRANSACAO_PROGRAMA = "avaliacaoProgramas_acompanhamentoFichasAvaliacao_consultar";
	
	private static final String LISTAGEM = "/avaliacao/acompanhamento/listaAcompanhamento";
	
	@Inject
	private AcompanhamentoFichaAvaliacaoDao dao;

	@Inject
	private PeriodoAvaliacaoDao periodoAvaliacaoDao;
	
	@Inject
	private FichaAvaliacaoHelper helper;
	
	/** Objetos associados aos filtros na tela de consulta */
	private InstituicaoEnsino instituicao;
	private Programa programa;
	private AreaAvaliacao areaAvaliacao;
	private AreaConhecimento areaConhecimento;
	private ProgramaModalidade modalidade;
	private TipoAvaliacao tipoAvaliacao;
	private PeriodoAvaliacao periodo;
	private EtapaAvaliacao etapa;
	private AbstractCalendario calendario;
	
	/** Variáveis utilizadas para determinar se quais filtros estão ativos para consulta*/
	private boolean checkIes;
	private boolean checkPrograma;
	private boolean checkAreaAvaliacao;
	private boolean checkAreaConhecimento;
	private boolean checkModalidade;
	private boolean checkTpAvaliacao;
	private boolean checkPeriodo;
	private boolean checkEtapa;
	private boolean checkCalendario;
	private boolean checkReconsideracao;
	
	/** Variáveis utilizadas como parâmetros para consulta */
	private long idProgramaConsulta;
	private String nmProgramaConsulta;
	private long idIesConsulta;
	private long idAreaAvalConsulta;
	private long idAreaConConsulta;
	private long idModalidadeConsulta;
	private long idPeriodoConsulta;
	private long idEtapaConsulta;
	private long idCalendarioConsulta;
	
	private List<AreaAvaliacao> areasAvaliacao;
	private List<TipoSituacaoFichaPreenchida> situacoes;
	private Map<AreaAvaliacao, Map<TipoSituacaoFichaPreenchida, List<AbstractFichaAvaliacao>>> mapaFicha;
	
	private AreaAvaliacao areaVisualizacao;
	private TipoSituacaoFichaPreenchida situacaoVisualizacao;
	
	private boolean exibirTipoRelatorio;
	private String tipoExibicaoRelatorio;
	
	@PostConstruct
	private void reset() throws DAOException{
		instituicao = new InstituicaoEnsino();
		programa = new Programa();
		areaAvaliacao = new AreaAvaliacao();
		areaConhecimento = new AreaConhecimento();
		modalidade = new ProgramaModalidade();
		periodo = new PeriodoAvaliacao();
		etapa = new EtapaAvaliacao();
		
		checkIes = false;
		checkPrograma = false;
		checkAreaAvaliacao = false;
		checkAreaConhecimento = false;
		checkModalidade = false;
		checkPeriodo = false;
		checkEtapa = false;
		checkCalendario = false;
		checkReconsideracao = false;
		
		exibirTipoRelatorio = true;
		tipoExibicaoRelatorio = "html";
		
		areasAvaliacao = getDao(AreaAvaliacaoDao.class).findAllAtivos();
		situacoes = getGenericDao().findAll(TipoSituacaoFichaPreenchida.class,"id","ASC");
		setPaginacao(new PaginacaoListagem(1));
		
		mapaFicha = new HashMap<AreaAvaliacao, Map<TipoSituacaoFichaPreenchida, List<AbstractFichaAvaliacao>>>();
	}
	
	public String iniciaCursosNovos() throws DAOException{
		reset();
		tipoAvaliacao = new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS);
		calendario = new CalendarioCursosNovos();
		
		iniciarConversacao();
		return redirect(LISTAGEM);
	}
	
	public String iniciaMinterDinter() throws DAOException{
		reset();
		tipoAvaliacao = new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER);
		calendario = new CalendarioMinterDinter();
		
		iniciarConversacao();
		return LISTAGEM;
	}
	
	public String iniciaProgramas() throws DAOException{
		checkTransacao(TRANSACAO_PROGRAMA);
		reset();
		tipoAvaliacao = new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
		checkPeriodo = true;
		
		iniciarConversacao();
		return LISTAGEM;
	}

	private void resetFiltrosConsulta(){
		idProgramaConsulta = 0;
		nmProgramaConsulta = "";
		idIesConsulta = 0;
		idAreaAvalConsulta = 0;
		idAreaConConsulta = 0;
		idModalidadeConsulta = 0;
		idPeriodoConsulta = 0;
		idEtapaConsulta = 0;
		idCalendarioConsulta = 0;
	}
	
	public String consultar() throws Exception{
		resetFiltrosConsulta();
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(tipoAvaliacao, "Tipo de Avaliação", lista);
		
		if (checkIes && ValidatorUtil.validateRequiredFiltroBusca(instituicao, "Instituição de Ensino", lista))
			idIesConsulta = instituicao.getId();
		
		if (checkPrograma){
			if (ValidatorUtil.isNotEmpty(programa))
				idProgramaConsulta = programa.getId();
			else if (ValidatorUtil.isNotEmpty(programa.getNome()))
				nmProgramaConsulta = programa.getNome();
			else
				lista.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Programa");
		}
		
		if (checkAreaAvaliacao && ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", lista))
			idAreaAvalConsulta = areaAvaliacao.getId();
		
		if (checkAreaConhecimento && ValidatorUtil.validateRequiredFiltroBusca(areaConhecimento, "Área de Conhecimento", lista))
			idAreaConConsulta = areaConhecimento.getId();
		
		if (checkModalidade && ValidatorUtil.validateRequiredFiltroBusca(modalidade, "Modalidade", lista))
			idModalidadeConsulta = modalidade.getId();
		
		if (checkPeriodo && ValidatorUtil.validateRequiredFiltroBusca(periodo, "Período de Avaliação", lista))
			idPeriodoConsulta = periodo.getId();
		
		if (checkEtapa && ValidatorUtil.validateRequiredFiltroBusca(etapa, "Etapa de Avaliação", lista))
			idEtapaConsulta = etapa.getId();
		
		if (checkCalendario && ValidatorUtil.validateRequiredFiltroBusca(calendario, "Calendário de Evento", lista))
			idCalendarioConsulta = calendario.getId();
		
		if (!lista.isEmpty()){
			addMensagens(lista);
			return null;
		}
		if (tipoExibicaoRelatorio.equalsIgnoreCase("html")){
			carregarDadosListagem();
			if (mapaFicha.isEmpty())
				addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		} else
			return relatorioXls();
		
		return null;
	}
	
	private String relatorioXls() throws IOException {
		Map<AreaAvaliacao, Map<TipoSituacaoFichaPreenchida, 
			List<AbstractFichaAvaliacao>>> mapaFichaRelatorio = new HashMap<AreaAvaliacao, Map<TipoSituacaoFichaPreenchida,List<AbstractFichaAvaliacao>>>();
		
		if (tipoAvaliacao.isCursosNovos())
			mapaFichaRelatorio = dao.findFichaProposta(idProgramaConsulta,nmProgramaConsulta,idIesConsulta,idAreaAvalConsulta,idAreaConConsulta,
					idModalidadeConsulta,idPeriodoConsulta,idEtapaConsulta,idCalendarioConsulta,checkReconsideracao);
		if (tipoAvaliacao.isMinterDinter())
			mapaFichaRelatorio = dao.findFichaProjeto(idProgramaConsulta,nmProgramaConsulta,idIesConsulta,idAreaAvalConsulta,idAreaConConsulta,
					idModalidadeConsulta,idPeriodoConsulta,idEtapaConsulta,idCalendarioConsulta,checkReconsideracao);
		if (tipoAvaliacao.isPrograma())
			mapaFichaRelatorio = dao.findFichaPrograma(idProgramaConsulta,nmProgramaConsulta,idIesConsulta,idAreaAvalConsulta,idAreaConConsulta,
					idModalidadeConsulta,idPeriodoConsulta,idEtapaConsulta,checkReconsideracao);
		
		String[] cabecalho = new String[2+situacoes.size()];
		cabecalho[0] = "Área de Avaliação";
		cabecalho[1] = "Total de Programas";
		for (int i = 2,j=0; j < situacoes.size(); i++, j++){
			cabecalho[i] = situacoes.get(j).getDescricao();
		}
		
		List<String[]> linhas = new ArrayList<String[]>();
		linhas.add(cabecalho);
		for (AreaAvaliacao area : areasAvaliacao){
			String[] linha = new String[2+situacoes.size()];
			linha[0] = area.getNome();
			linha[1] = String.valueOf(getTotalProgramasAreaRelatorio(mapaFichaRelatorio,area));
			for (int i = 2,j=0; j < situacoes.size(); i++, j++){
				if (mapaFichaRelatorio.containsKey(area)){
					if (mapaFichaRelatorio.get(area).containsKey(situacoes.get(j)))
						linha[i] = String.valueOf(mapaFichaRelatorio.get(area).get(situacoes.get(j)).size());
					else
						linha[i] = "-";
				} else {
					linha[i] = "-";
				}
			}
			linhas.add(linha);
		}
		
		return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
	}

	private long getTotalProgramasAreaRelatorio(Map<AreaAvaliacao, Map<TipoSituacaoFichaPreenchida, 
			List<AbstractFichaAvaliacao>>> mapaFichaRelatorio, AreaAvaliacao area){
		long total = 0;
		if (mapaFichaRelatorio.containsKey(area))
			for (Entry<TipoSituacaoFichaPreenchida, List<AbstractFichaAvaliacao>> entry : mapaFichaRelatorio.get(area).entrySet())
				total += entry.getValue().size();
			
		return total;
	}
	
	@Override
	public void carregarDadosListagem() throws Exception {
		if (tipoAvaliacao.isCursosNovos())
			mapaFicha = dao.findFichaProposta(idProgramaConsulta,nmProgramaConsulta,idIesConsulta,idAreaAvalConsulta,idAreaConConsulta,
					idModalidadeConsulta,idPeriodoConsulta,idEtapaConsulta,idCalendarioConsulta,checkReconsideracao);
		if (tipoAvaliacao.isMinterDinter())
			mapaFicha = dao.findFichaProjeto(idProgramaConsulta,nmProgramaConsulta,idIesConsulta,idAreaAvalConsulta,idAreaConConsulta,
					idModalidadeConsulta,idPeriodoConsulta,idEtapaConsulta,idCalendarioConsulta,checkReconsideracao);
		if (tipoAvaliacao.isPrograma())
			mapaFicha = dao.findFichaPrograma(idProgramaConsulta,nmProgramaConsulta,idIesConsulta,idAreaAvalConsulta,idAreaConConsulta,
					idModalidadeConsulta,idPeriodoConsulta,idEtapaConsulta,checkReconsideracao);
		
		List<AbstractFichaAvaliacao> fichas = new ArrayList<>();
		for (Map<TipoSituacaoFichaPreenchida, List<AbstractFichaAvaliacao>> mapaSituacao : mapaFicha.values()){
			for (List<AbstractFichaAvaliacao> listaFichas : mapaSituacao.values()){
				for (AbstractFichaAvaliacao ficha : listaFichas){
					fichas.add(ficha);
				}
			}

		}
			//fichas.addAll(CollectionUtil.getAllInOne(mapaSituacao.values()));
		
		Map<AbstractFichaAvaliacao, Boolean> reconsideracaoFichas = helper.isEmReconsideracao(fichas);
		for (Map<TipoSituacaoFichaPreenchida, List<AbstractFichaAvaliacao>> mapaSituacao : mapaFicha.values()){
			for (List<AbstractFichaAvaliacao> listaFichas : mapaSituacao.values()){
				for (AbstractFichaAvaliacao ficha : listaFichas){
					if (reconsideracaoFichas.containsKey(ficha))
						ficha.setEmReconsideracao(reconsideracaoFichas.get(ficha));
				}
			}
		}

	}
	
	public long getTotalProgramasArea(AreaAvaliacao area){
		long total = 0;
		if (mapaFicha.containsKey(area))
			for (Entry<TipoSituacaoFichaPreenchida, List<AbstractFichaAvaliacao>> entry : mapaFicha.get(area).entrySet())
				total += entry.getValue().size();
			
		return total;
	}
	
	public void visualizar(AreaAvaliacao area, TipoSituacaoFichaPreenchida situacao){
		areaVisualizacao = area;
		situacaoVisualizacao = situacao;
	}
	
	public List<SelectItem> getPeriodosAvaliacao(){
		return toSelectItens(periodoAvaliacaoDao.findPeriodoAvaliacao(tipoAvaliacao.getId(), 0, 0),"id", "nmPeriodoAvaliacao");
	}
	
	public List<SelectItem> getEtapasAvaliacao(){
		return toSelectItens(getDao(EtapaAvaliacaoDao.class).findByTipoAvaliacaoSubtipoEtapa(tipoAvaliacao.getId(), 0, 0),"id", "nmEtapaAvaliacao");
	}
	
	public List<SelectItem> getTiposAvaliacao() throws DAOException{
		return toSelectItens(getGenericDao().findAll(TipoAvaliacao.class), "id", "nmTipoAvaliacao");
	}
	
	public List<SelectItem> getCalendarios() {
		if (tipoAvaliacao.isCursosNovos())
			return toSelectItens(getDao(CalendarioCursosNovosDao.class).findAll(), "id", "denominacao");
		if (tipoAvaliacao.isMinterDinter())
			return toSelectItens(getDao(CalendarioMinterDinterDao.class).findAll(), "id", "denominacao");
		
		return null;
	}
	
	public InstituicaoEnsino getInstituicao() {
		return instituicao;
	}
	public void setInstituicao(InstituicaoEnsino instituicao) {
		this.instituicao = instituicao;
	}
	public Programa getPrograma() {
		return programa;
	}
	public void setPrograma(Programa programa) {
		this.programa = programa;
	}
	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}
	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}
	public AreaConhecimento getAreaConhecimento() {
		return areaConhecimento;
	}
	public void setAreaConhecimento(AreaConhecimento areaConhecimento) {
		this.areaConhecimento = areaConhecimento;
	}
	public ProgramaModalidade getModalidade() {
		return modalidade;
	}
	public void setModalidade(ProgramaModalidade modalidade) {
		this.modalidade = modalidade;
	}
	public TipoAvaliacao getTipoAvaliacao() {
		return tipoAvaliacao;
	}
	public void setTipoAvaliacao(TipoAvaliacao tipoAvaliacao) {
		this.tipoAvaliacao = tipoAvaliacao;
	}
	public PeriodoAvaliacao getPeriodo() {
		return periodo;
	}
	public void setPeriodo(PeriodoAvaliacao periodo) {
		this.periodo = periodo;
	}
	public boolean isCheckIes() {
		return checkIes;
	}
	public void setCheckIes(boolean checkIes) {
		this.checkIes = checkIes;
	}
	public boolean isCheckPrograma() {
		return checkPrograma;
	}
	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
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
	public boolean isCheckModalidade() {
		return checkModalidade;
	}
	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}
	public boolean isCheckTpAvaliacao() {
		return checkTpAvaliacao;
	}
	public void setCheckTpAvaliacao(boolean checkTpAvaliacao) {
		this.checkTpAvaliacao = checkTpAvaliacao;
	}
	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}
	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}
	public EtapaAvaliacao getEtapa() {
		return etapa;
	}
	public void setEtapa(EtapaAvaliacao etapa) {
		this.etapa = etapa;
	}
	public boolean isCheckEtapa() {
		return checkEtapa;
	}
	public void setCheckEtapa(boolean checkEtapa) {
		this.checkEtapa = checkEtapa;
	}
	public List<AreaAvaliacao> getAreasAvaliacao() {
		return areasAvaliacao;
	}
	public void setAreasAvaliacao(List<AreaAvaliacao> areasAvaliacao) {
		this.areasAvaliacao = areasAvaliacao;
	}
	public Map<AreaAvaliacao, Map<TipoSituacaoFichaPreenchida, List<AbstractFichaAvaliacao>>> getMapaFicha() {
		return mapaFicha;
	}
	public void setMapaFicha(Map<AreaAvaliacao, Map<TipoSituacaoFichaPreenchida, List<AbstractFichaAvaliacao>>> mapaFicha) {
		this.mapaFicha = mapaFicha;
	}
	public List<TipoSituacaoFichaPreenchida> getSituacoes() {
		return situacoes;
	}
	public void setSituacoes(List<TipoSituacaoFichaPreenchida> situacoes) {
		this.situacoes = situacoes;
	}
	public AreaAvaliacao getAreaVisualizacao() {
		return areaVisualizacao;
	}
	public void setAreaVisualizacao(AreaAvaliacao areaVisualizacao) {
		this.areaVisualizacao = areaVisualizacao;
	}
	public TipoSituacaoFichaPreenchida getSituacaoVisualizacao() {
		return situacaoVisualizacao;
	}
	public void setSituacaoVisualizacao(TipoSituacaoFichaPreenchida situacaoVisualizacao) {
		this.situacaoVisualizacao = situacaoVisualizacao;
	}
	public AbstractCalendario getCalendario() {
		return calendario;
	}
	public void setCalendario(AbstractCalendario calendario) {
		this.calendario = calendario;
	}
	public boolean isCheckCalendario() {
		return checkCalendario;
	}
	public void setCheckCalendario(boolean checkCalendario) {
		this.checkCalendario = checkCalendario;
	}
	public boolean isCheckReconsideracao() {
		return checkReconsideracao;
	}
	public void setCheckReconsideracao(boolean checkReconsideracao) {
		this.checkReconsideracao = checkReconsideracao;
	}
	public boolean isExibirTipoRelatorio() {
		return exibirTipoRelatorio;
	}
	public void setExibirTipoRelatorio(boolean exibirTipoRelatorio) {
		this.exibirTipoRelatorio = exibirTipoRelatorio;
	}
	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}
	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}
	
}
