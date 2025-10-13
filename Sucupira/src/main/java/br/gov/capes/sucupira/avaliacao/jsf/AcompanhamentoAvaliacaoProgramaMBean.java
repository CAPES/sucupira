package br.gov.capes.sucupira.avaliacao.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.annotation.PostConstruct;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.avaliacao.dao.AvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@ViewScoped
public class AcompanhamentoAvaliacaoProgramaMBean extends SucupiraMBean {

	private static final String TRANSACAO = "avaliacaoProgramas_acompanhamentoAvaliacao_consultar"; 
	
	private static final String LISTAGEM = "/avaliacao_programas/consulta/listaAcompanhamento";
	
	@Inject
	private AvaliacaoProgramaDao dao;
	
	/** Objetos associados aos filtros na tela de consulta */
	private InstituicaoEnsino instituicao;
	private Programa programa;
	private AreaAvaliacao areaAvaliacao;
	private AreaConhecimento areaConhecimento;
	private ProgramaModalidade modalidade;
	private TipoSituacao tipoSituacao;
	private TipoSituacaoAvaliacaoPrograma tipoSituacaoAval;
	private PeriodoAvaliacao periodo;
	
	/** Variáveis utilizadas para determinar se quais filtros estão ativos para consulta*/
	private boolean checkIes;
	private boolean checkPrograma;
	private boolean checkAreaAvaliacao;
	private boolean checkAreaConhecimento;
	private boolean checkModalidade;
	private boolean checkTpSituacao;
	private boolean checkTpSituacaoAval;
	
	/** Variáveis utilizadas como parâmetros para consulta */
	private long idProgramaConsulta;
	private String nmProgramaConsulta;
	private long idIesConsulta;
	private long idAreaAvalConsulta;
	private long idAreaConConsulta;
	private long idModalidadeConsulta;
	private long idTpSituacaoConsulta;
	private long idTpSituacaoAvalConsulta;
	
	/** Coleções utilizadas na listagem */
	private List<TipoSituacaoAvaliacaoPrograma> situacaoAvaliacao;
	private List<AreaAvaliacao> areasAvaliacao;
	private Map<AreaAvaliacao,Map<TipoSituacaoAvaliacaoPrograma,List<Programa>>> mapaListagem;
	
	private AreaAvaliacao areaVisualizacao;
	private TipoSituacaoAvaliacaoPrograma situacaoVisualizacao;
	private List<AreaAvaliacao> listaAreas;
	
	private boolean exibirTipoRelatorio;
	private String tipoExibicaoRelatorio;
	
	@PostConstruct
	private void reset() throws DAOException{
		instituicao = new InstituicaoEnsino();
		programa = new Programa();
		areaAvaliacao = new AreaAvaliacao();
		areaConhecimento = new AreaConhecimento();
		modalidade = new ProgramaModalidade();
		tipoSituacao = new TipoSituacao();
		tipoSituacaoAval = new TipoSituacaoAvaliacaoPrograma();
		periodo = new PeriodoAvaliacao();
		
		checkIes = false;
		checkPrograma = false;
		checkAreaAvaliacao = false;
		checkAreaConhecimento = false;
		checkModalidade = false;
		checkTpSituacao = false;
		checkTpSituacaoAval = false;
		
		mapaListagem = new HashMap<AreaAvaliacao, Map<TipoSituacaoAvaliacaoPrograma,List<Programa>>>();
		situacaoAvaliacao = getGenericDao().findAll(TipoSituacaoAvaliacaoPrograma.class,"ordem","ASC");
		areasAvaliacao = getDao(AreaAvaliacaoDao.class).findAllAtivos();
		
		exibirTipoRelatorio = true;
		tipoExibicaoRelatorio = "html";
		
		listaAreas = new ArrayList<AreaAvaliacao>();
		
		setPaginacao(new PaginacaoListagem(1));
	}
	
	private void resetFiltrosConsulta(){
		idProgramaConsulta = 0;
		nmProgramaConsulta = "";
		idIesConsulta = 0;
		idAreaAvalConsulta = 0;
		idAreaConConsulta = 0;
		idModalidadeConsulta = 0;
		idTpSituacaoConsulta = 0;
		idTpSituacaoAvalConsulta = 0;
		listaAreas = new ArrayList<AreaAvaliacao>();
	}
	
	public String iniciaListagem() throws DAOException{
		checkTransacao(TRANSACAO);
		reset();
		return LISTAGEM;
	}
	
	public boolean validate() {
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(periodo, "Período de Avaliação", lista);
		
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
		
		if (checkTpSituacao && ValidatorUtil.validateRequiredFiltroBusca(tipoSituacao, "Situação do Programa", lista))
			idTpSituacaoConsulta = tipoSituacao.getId();
		
		if (checkTpSituacaoAval && ValidatorUtil.validateRequiredFiltroBusca(tipoSituacaoAval, "Situação da Avaliação", lista))
			idTpSituacaoAvalConsulta = tipoSituacaoAval.getId();
		
		if (!lista.isEmpty()){
			addMensagens(lista);
			return false;
		}
		
		return true;
	}
	
	public String consultar() throws DAOException, IOException{
		resetFiltrosConsulta();
		
		if(!validate())
			return null;
		
		if (ValidatorUtil.isNotEmpty(areaAvaliacao) && checkAreaAvaliacao) {
			AreaAvaliacao area = getDao(AreaAvaliacaoDao.class).findProjetadoById(areaAvaliacao.getId());
			listaAreas.add(area);
		} else
			listaAreas = getDao(AreaAvaliacaoDao.class).findAllAtivos();
		
		if (tipoExibicaoRelatorio.equalsIgnoreCase("html")){
			
			mapaListagem = dao.quantitativoAvaliacaoPrograma(idProgramaConsulta, nmProgramaConsulta, idIesConsulta, idAreaConConsulta, idAreaAvalConsulta, 
					idModalidadeConsulta, idTpSituacaoConsulta, idTpSituacaoAvalConsulta, periodo.getId());
			
			if (mapaListagem.isEmpty())
				addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		} else
			return relatorioXls();
		
		return null;
	}

	private String relatorioXls() throws IOException {
		Map<AreaAvaliacao, Map<TipoSituacaoAvaliacaoPrograma, List<Programa>>> mapaRelatorio = dao.quantitativoAvaliacaoPrograma(idProgramaConsulta, nmProgramaConsulta, 
				idIesConsulta, idAreaConConsulta, idAreaAvalConsulta, idModalidadeConsulta, idTpSituacaoConsulta, idTpSituacaoAvalConsulta, periodo.getId());
		
		String[] cabecalho = new String[2+situacaoAvaliacao.size()];
		cabecalho[0] = "Área de Avaliação";
		cabecalho[1] = "Total de Programas";
		for (int i = 2,j=0; j < situacaoAvaliacao.size(); i++, j++){
			cabecalho[i] = situacaoAvaliacao.get(j).getDescricao();
		}
		
		List<String[]> linhas = new ArrayList<String[]>();
		linhas.add(cabecalho);
		for (AreaAvaliacao area : listaAreas){
			String[] linha = new String[2+situacaoAvaliacao.size()];
			linha[0] = area.getNome();
			linha[1] = String.valueOf(getTotalProgramasAreaRelatorio(mapaRelatorio,area));
			for (int i = 2,j=0; j < situacaoAvaliacao.size(); i++, j++){
				if (mapaRelatorio.containsKey(area)){
					if (mapaRelatorio.get(area).containsKey(situacaoAvaliacao.get(j)))
						linha[i] = String.valueOf(mapaRelatorio.get(area).get(situacaoAvaliacao.get(j)).size());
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

	private long getTotalProgramasAreaRelatorio(Map<AreaAvaliacao, Map<TipoSituacaoAvaliacaoPrograma, List<Programa>>> mapaRelatorio, AreaAvaliacao area){
		long total = 0;
		if (mapaListagem.containsKey(area))
			for (Entry<TipoSituacaoAvaliacaoPrograma, List<Programa>> entry : mapaListagem.get(area).entrySet())
				total += entry.getValue().size();
			
		return total;
	}
	
	public long getTotalProgramasArea(AreaAvaliacao area){
		long total = 0;
		if (mapaListagem.containsKey(area))
			for (Entry<TipoSituacaoAvaliacaoPrograma, List<Programa>> entry : mapaListagem.get(area).entrySet())
				total += entry.getValue().size();
			
		return total;
	}
	
	public void visualizar(AreaAvaliacao area, TipoSituacaoAvaliacaoPrograma situacao){
		areaVisualizacao = area;
		situacaoVisualizacao = situacao;
	}
	
	public List<SelectItem> getSituacoesAvaliacao() throws DAOException{
		return toSelectItens(getGenericDao().findAll(TipoSituacaoAvaliacaoPrograma.class,"ordem","ASC"), "id", "descricao");
	}
	
	public List<SelectItem> getPeriodosAvaliacao(){
		return toSelectItens(getDao(PeriodoAvaliacaoDao.class).findPeriodoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS, 0, 0),"id", "nmPeriodoAvaliacao");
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

	public TipoSituacao getTipoSituacao() {
		return tipoSituacao;
	}

	public void setTipoSituacao(TipoSituacao tipoSituacao) {
		this.tipoSituacao = tipoSituacao;
	}

	public TipoSituacaoAvaliacaoPrograma getTipoSituacaoAval() {
		return tipoSituacaoAval;
	}

	public void setTipoSituacaoAval(TipoSituacaoAvaliacaoPrograma tipoSituacaoAval) {
		this.tipoSituacaoAval = tipoSituacaoAval;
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

	public boolean isCheckTpSituacao() {
		return checkTpSituacao;
	}

	public void setCheckTpSituacao(boolean checkTpSituacao) {
		this.checkTpSituacao = checkTpSituacao;
	}

	public boolean isCheckTpSituacaoAval() {
		return checkTpSituacaoAval;
	}

	public void setCheckTpSituacaoAval(boolean checkTpSituacaoAval) {
		this.checkTpSituacaoAval = checkTpSituacaoAval;
	}

	public long getIdProgramaConsulta() {
		return idProgramaConsulta;
	}

	public void setIdProgramaConsulta(long idProgramaConsulta) {
		this.idProgramaConsulta = idProgramaConsulta;
	}

	public String getNmProgramaConsulta() {
		return nmProgramaConsulta;
	}

	public void setNmProgramaConsulta(String nmProgramaConsulta) {
		this.nmProgramaConsulta = nmProgramaConsulta;
	}

	public long getIdIesConsulta() {
		return idIesConsulta;
	}

	public void setIdIesConsulta(long idIesConsulta) {
		this.idIesConsulta = idIesConsulta;
	}

	public long getIdAreaAvalConsulta() {
		return idAreaAvalConsulta;
	}

	public void setIdAreaAvalConsulta(long idAreaAvalConsulta) {
		this.idAreaAvalConsulta = idAreaAvalConsulta;
	}

	public long getIdAreaConConsulta() {
		return idAreaConConsulta;
	}

	public void setIdAreaConConsulta(long idAreaConConsulta) {
		this.idAreaConConsulta = idAreaConConsulta;
	}

	public long getIdModalidadeConsulta() {
		return idModalidadeConsulta;
	}

	public void setIdModalidadeConsulta(long idModalidadeConsulta) {
		this.idModalidadeConsulta = idModalidadeConsulta;
	}

	public long getIdTpSituacaoConsulta() {
		return idTpSituacaoConsulta;
	}

	public void setIdTpSituacaoConsulta(long idTpSituacaoConsulta) {
		this.idTpSituacaoConsulta = idTpSituacaoConsulta;
	}

	public long getIdTpSituacaoAvalConsulta() {
		return idTpSituacaoAvalConsulta;
	}

	public void setIdTpSituacaoAvalConsulta(long idTpSituacaoAvalConsulta) {
		this.idTpSituacaoAvalConsulta = idTpSituacaoAvalConsulta;
	}

	public List<TipoSituacaoAvaliacaoPrograma> getSituacaoAvaliacao() {
		return situacaoAvaliacao;
	}

	public void setSituacaoAvaliacao(
			List<TipoSituacaoAvaliacaoPrograma> situacaoAvaliacao) {
		this.situacaoAvaliacao = situacaoAvaliacao;
	}

	public List<AreaAvaliacao> getAreasAvaliacao() {
		return areasAvaliacao;
	}

	public void setAreasAvaliacao(List<AreaAvaliacao> areasAvaliacao) {
		this.areasAvaliacao = areasAvaliacao;
	}

	public Map<AreaAvaliacao, Map<TipoSituacaoAvaliacaoPrograma, List<Programa>>> getMapaListagem() {
		return mapaListagem;
	}

	public void setMapaListagem(
			Map<AreaAvaliacao, Map<TipoSituacaoAvaliacaoPrograma, List<Programa>>> mapaListagem) {
		this.mapaListagem = mapaListagem;
	}

	public AreaAvaliacao getAreaVisualizacao() {
		return areaVisualizacao;
	}

	public TipoSituacaoAvaliacaoPrograma getSituacaoVisualizacao() {
		return situacaoVisualizacao;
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

	public List<AreaAvaliacao> getListaAreas() {
		return listaAreas;
	}

	public void setListaAreas(List<AreaAvaliacao> listaAreas) {
		this.listaAreas = listaAreas;
	}
	
}
