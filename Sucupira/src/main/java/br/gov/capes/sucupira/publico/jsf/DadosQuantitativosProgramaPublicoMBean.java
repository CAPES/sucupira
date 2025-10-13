package br.gov.capes.sucupira.publico.jsf;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.RequestScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.publico.dw.dao.DWAreaAvaliacaoDao;
import br.gov.capes.sucupira.publico.dw.dao.DWAreaConhecimentoDao;
import br.gov.capes.sucupira.publico.dw.dao.DWConceitoDao;
import br.gov.capes.sucupira.publico.dw.dao.DWCursoDao;
import br.gov.capes.sucupira.publico.dw.dao.DWDEntidadeEnsinoDao;
import br.gov.capes.sucupira.publico.dw.dao.DWDModalidadeEnsinoDao;
import br.gov.capes.sucupira.publico.dw.dao.DWProgramaDao;
import br.gov.capes.sucupira.publico.dw.dao.DWRegiaoDao;
import br.gov.capes.sucupira.publico.dw.dao.DWUfDao;
import br.gov.capes.sucupira.publico.dw.dominio.DWDAreaAvaliacao;
import br.gov.capes.sucupira.publico.dw.dominio.DWDAreaConhecimento;
import br.gov.capes.sucupira.publico.dw.dominio.DWDEntidadeEnsino;
import br.gov.capes.sucupira.publico.dw.dominio.DWDModalidade;
import br.gov.capes.sucupira.publico.dw.dominio.DWDPrograma;
import br.gov.capes.sucupira.publico.dw.dominio.DWUf;
import br.gov.capes.sucupira.publico.dw.dominio.DwConceito;
import br.gov.capes.sucupira.publico.dw.dominio.DwRegiao;
import br.gov.capes.sucupira.publico.dw.relatorio.ProcessadorRelatorioQuantitativo;

@Named
@RequestScoped
public class DadosQuantitativosProgramaPublicoMBean extends BaseConsultaPublicaMBean<Programa> implements BaseConsultaPublica{
	
	private static final String QUANTITATIVO_AREA_AVALIACAO = "/public/consultas/coleta/programa/quantitativos/quantitativoAreaAvaliacao";
	
	private static final String QUANTITATIVO_CONCEITOS = "/public/consultas/coleta/programa/quantitativos/quantitativoConceito";
	
	private static final String QUANTITATIVO_POR_REGIAO = "/public/consultas/coleta/programa/quantitativos/quantitativoRegiao";
	
	private static final String QUANTITATIVO_AREA_CONHECIMENTO = "/public/consultas/coleta/programa/quantitativos/quantitativoAreaConhecimento";
	
	private static final String QUANTITATIVO_UF = "/public/consultas/coleta/programa/quantitativos/quantitativoUf";
	
	private static final String QUANTITATIVO_IES = "/public/consultas/coleta/programa/quantitativos/quantitativoIes";
	
	private static final String QUANTITATIVO_PROGRAMA = "/public/consultas/coleta/programa/quantitativos/quantitativoPrograma";
	
	private static final String BUSCA_AVANCADA = "/public/consultas/coleta/programa/quantitativos/quantitativoBuscaAvancada";
	
	private Map<Object, Map<String, Object>> mapaQuantitativoProgramas;
	
	private Map<Object, Map<String, Object>> mapaQuantitativoCursos;
	
	private List<DWDAreaConhecimento> areasConhecimento;
	
	private List<DWDAreaAvaliacao> areasAvaliacao;
	
	private List<DWDEntidadeEnsino> instituicoes;
	
	private List<DWDPrograma> listaProgramas;
	
	private List<DwConceito> conceitos;
	
	private List<DwRegiao> regioes;
	
	private List<DWUf> ufs;
	
	private final int anoBase = CalendarUtil.getAnoAtual();
	
	// Parametros para a busca avançada
	private boolean checkIes;
	private boolean checkRegiao;
	private boolean checkSiglaUf;
	private boolean checkAreaAvaliacao;
	private boolean checkConceitoCurso;
	private boolean checkConceitoPrograma;
	private boolean checkModalidadeEnsino;
	private boolean checkModalidade;
	
	private Long buscaIdIes;
	private Long buscaRegiao;
	private String buscaUf;
	private Long buscaIdAreaAvaliacao;
	private String buscaConceitoCurso;
	private String buscaConceitoPrograma;
	private Long idModalidadeEnsino;
	private String modalidade;
	
	@EJB
	private ProcessadorRelatorioQuantitativo processador;
	
	public void carregarQuantitativoProgramaCursoPorAreaAvalicao() throws Exception{
		reset();
		areasAvaliacao = getDao(DWAreaAvaliacaoDao.class).findAllAreas();
		mapaQuantitativoProgramas = getDao(DWProgramaDao.class).findMapaQuantitativoProgramaByAreaAvaliacao(anoBase,getAreaAvaliacao(),
				getAreaConhecimento(),getIes(),getSiglaUf(),getCodigoRegiao(),getConceito());
		mapaQuantitativoCursos = getDao(DWCursoDao.class).findMapaQuantitativoCurso(anoBase,getAreaAvaliacao(),
				getAreaConhecimento(),getIes(),getSiglaUf(),getCodigoRegiao(),getConceito());
	}
	
	public void carregarQuantitativoProgramaCursoPorAreaConhecimento() throws Exception{
		reset();
		areasConhecimento = getDao(DWAreaConhecimentoDao.class).findAreasById(getAreaAvaliacao());
		mapaQuantitativoProgramas = getDao(DWProgramaDao.class).findMapaQuantitativoProgramaByAreaConhecimento(anoBase,getAreaAvaliacao(),
				getAreaConhecimento(),getIes(),getSiglaUf(),getCodigoRegiao(),getConceito());
		mapaQuantitativoCursos = getDao(DWCursoDao.class).findMapaQuantitativoCursoByAreaConhecimento(anoBase,getAreaAvaliacao(),
				getAreaConhecimento(),getIes(),getSiglaUf(),getCodigoRegiao(),getConceito());
	}
	
	public void carregarQuantitativoPrograma() throws Exception{
		reset();
		listaProgramas = getDao(DWProgramaDao.class).findGeral(anoBase,getAreaAvaliacao(),
				getAreaConhecimento(),getIes(),getSiglaUf(),getCodigoRegiao(),getConceito(), null, null, null);
		mapaQuantitativoProgramas = getDao(DWProgramaDao.class).findMapaPrograma(anoBase,getAreaAvaliacao(),
				getAreaConhecimento(),getIes(),getSiglaUf(),getCodigoRegiao(),getConceito(), null, null, null);
	}
	
	public void carregarQuantitativoProgramaCursoPorRegiao() throws Exception{
		reset();
		regioes = getDao(DWRegiaoDao.class).findAllRegioes();
		mapaQuantitativoProgramas = getDao(DWProgramaDao.class).findMapaQuantitativoProgramaByRegiao(anoBase,getAreaAvaliacao(),
				getAreaConhecimento(),getIes(),getSiglaUf(),getCodigoRegiao(),getConceito());
		mapaQuantitativoCursos = getDao(DWCursoDao.class).findMapaQuantitativoCursoByRegiao(anoBase,getAreaAvaliacao(),
				getAreaConhecimento(),getIes(),getSiglaUf(),getCodigoRegiao(),getConceito());
	}
	
	public void carregarQuantitativoProgramaCursoPorUf() throws Exception{
		reset();
		ufs = getDao(DWUfDao.class).getAllUfByRegiao(getCodigoRegiao());
		mapaQuantitativoProgramas = getDao(DWProgramaDao.class).findMapaQuantitativoProgramaByRegiaoUf(anoBase,getAreaAvaliacao(),
				getAreaConhecimento(),getIes(),getSiglaUf(),getCodigoRegiao(),getConceito());
		mapaQuantitativoCursos = getDao(DWCursoDao.class).findMapaQuantitativoCursoByRegiaoUf(anoBase,getAreaAvaliacao(),
				getAreaConhecimento(),getIes(),getSiglaUf(),getCodigoRegiao(),getConceito());
	}
	
	public void carregarQuantitativoProgramaCursoPorIes() throws Exception{
		reset();
		instituicoes = getDao(DWDEntidadeEnsinoDao.class).findGeral(anoBase,getAreaAvaliacao(),
				getAreaConhecimento(),getIes(),getSiglaUf(),getCodigoRegiao(),getConceito());
		mapaQuantitativoProgramas = getDao(DWProgramaDao.class).findMapaQuantitativoProgramaByInstituicao(anoBase,getAreaAvaliacao(),
				getAreaConhecimento(),getIes(),getSiglaUf(),getCodigoRegiao(),getConceito());
		mapaQuantitativoCursos = getDao(DWCursoDao.class).findMapaQuantitativoCursoByInstituicao(anoBase,getAreaAvaliacao(),
				getAreaConhecimento(),getIes(),getSiglaUf(),getCodigoRegiao(),getConceito());
	}
	
	public void carregarQuantitativoProgramaCursoPorConceito() throws Exception{
		reset();
		conceitos = getDao(DWConceitoDao.class).findAllConceito();
		mapaQuantitativoProgramas = getDao(DWProgramaDao.class).findMapaQuantitativoProgramaConceito(anoBase,getAreaAvaliacao(),
				getAreaConhecimento(),getIes(),getSiglaUf(),getCodigoRegiao(),getConceito());
		mapaQuantitativoCursos = getDao(DWCursoDao.class).findMapaQuantitativoCursoConceito(anoBase,getAreaAvaliacao(),
				getAreaConhecimento(),getIes(),getSiglaUf(),getCodigoRegiao(),getConceito());
	}
	
	public String gerarRelatorioPrograma() throws Exception{
		
		String tituloArquivo = "relatório";
		
		if (isExisteParametro("buscaAvancada"))
			realizarBuscaAvancada();
		else
			carregarQuantitativoPrograma();
		
		
		if (ValidatorUtil.isNotEmpty(listaProgramas)) {
			processador.gerarRelatorioPrograma(listaProgramas,mapaQuantitativoProgramas, getCurrentResponse().getOutputStream());
			tituloArquivo = "quantitativo_programas";
		}
		
		getCurrentResponse().setContentType("application/xlsx");
		getCurrentResponse().setHeader("Content-Disposition", "attachment; filename=\"" + tituloArquivo + ".xls\""); 
		getFacesContext().responseComplete();
		
		return null;
		
	}
	
	public String gerarRelatorioIes() throws Exception{
		
		String tituloArquivo = "relatório";
		
		carregarQuantitativoProgramaCursoPorIes();
		if (ValidatorUtil.isNotEmpty(instituicoes)) {
			processador.gerarRelatorio(instituicoes,mapaQuantitativoProgramas,mapaQuantitativoCursos, getCurrentResponse().getOutputStream());
			tituloArquivo = "quantitativo_instituicao_ensino";
		}
		
		getCurrentResponse().setContentType("application/xlsx");
		getCurrentResponse().setHeader("Content-Disposition", "attachment; filename=\"" + tituloArquivo + ".xlsx\""); 
		getFacesContext().responseComplete();
		
		return null;
		
	}
	
	public String gerarRelatorioAreaConhecimento() throws Exception{
		
		String tituloArquivo = "relatório";
		
		carregarQuantitativoProgramaCursoPorAreaConhecimento();
		if (ValidatorUtil.isNotEmpty(areasConhecimento)) {
			processador.gerarRelatorio(areasConhecimento,mapaQuantitativoProgramas,mapaQuantitativoCursos, getCurrentResponse().getOutputStream());
			tituloArquivo = "quantitativo_area_conhecimento";
		}
		
		getCurrentResponse().setContentType("application/xlsx");
		getCurrentResponse().setHeader("Content-Disposition", "attachment; filename=\"" + tituloArquivo + ".xlsx\""); 
		getFacesContext().responseComplete();
		
		return null;
		
	}

	public String gerarRelatorioAreaAvaliacao() throws Exception{
		
		String tituloArquivo = "relatório";
		
		carregarQuantitativoProgramaCursoPorAreaAvalicao();
		if (ValidatorUtil.isNotEmpty(areasAvaliacao)) {
			processador.gerarRelatorio(areasAvaliacao,mapaQuantitativoProgramas,mapaQuantitativoCursos, getCurrentResponse().getOutputStream());
			tituloArquivo = "quantitativo_area_avaliacao";
		}
		
		getCurrentResponse().setContentType("application/xlsx");
		getCurrentResponse().setHeader("Content-Disposition", "attachment; filename=\"" + tituloArquivo + ".xlsx\""); 
		getFacesContext().responseComplete();
		
		return null;
		
	}
	
	public String gerarRelatorioRegiao() throws Exception{
		
		String tituloArquivo = "relatório";
		
		carregarQuantitativoProgramaCursoPorRegiao();;
		if (ValidatorUtil.isNotEmpty(regioes)) {
			processador.gerarRelatorio(regioes,mapaQuantitativoProgramas,mapaQuantitativoCursos, getCurrentResponse().getOutputStream());
			tituloArquivo = "quantitativo_regiao";
		}
		
		getCurrentResponse().setContentType("application/xlsx");
		getCurrentResponse().setHeader("Content-Disposition", "attachment; filename=\"" + tituloArquivo + ".xlsx\""); 
		getFacesContext().responseComplete();
		
		return null;
		
	}
	
	public String gerarRelatorioUf() throws Exception{
		
		String tituloArquivo = "relatório";
		
		carregarQuantitativoProgramaCursoPorUf();
		if (ValidatorUtil.isNotEmpty(ufs)) {
			processador.gerarRelatorio(ufs,mapaQuantitativoProgramas,mapaQuantitativoCursos, getCurrentResponse().getOutputStream());
			tituloArquivo = "quantitativo_uf";
		}
		
		getCurrentResponse().setContentType("application/xlsx");
		getCurrentResponse().setHeader("Content-Disposition", "attachment; filename=\"" + tituloArquivo + ".xlsx\""); 
		getFacesContext().responseComplete();
		
		return null;
		
	}
	
	public String gerarRelatorioConceito() throws Exception{
		
		String tituloArquivo = "relatório";
		
		carregarQuantitativoProgramaCursoPorConceito();
		if (ValidatorUtil.isNotEmpty(conceitos)) {
			processador.gerarRelatorio(conceitos,mapaQuantitativoProgramas,mapaQuantitativoCursos, getCurrentResponse().getOutputStream());
			tituloArquivo = "quantitativo_conceito";
		}
		
		getCurrentResponse().setContentType("application/xlsx");
		getCurrentResponse().setHeader("Content-Disposition", "attachment; filename=\"" + tituloArquivo + ".xlsx\""); 
		getFacesContext().responseComplete();
		
		return null;
		
	}
	
	/**
	 * Retorna o quantitativo geral de programas
	 * @return
	 */
	public long getTotalProgramas(){
		return getTotalProgramas(null);
	}
	
	/**
	 * Retorna o quantitativo geral de programas de um deteminado nível
	 * @param nivel
	 * @return
	 */
	public long getTotalProgramas(String nivel){
		long total = 0;
		
		if(ValidatorUtil.isNotEmpty(mapaQuantitativoProgramas)){
			for(Object key1 : mapaQuantitativoProgramas.keySet()){
				if(nivel == null){
					for(Object value : mapaQuantitativoProgramas.get(key1).values()){
						total += parseLong(value);
					}
				}else{
					Object value = mapaQuantitativoProgramas.get(key1).get(nivel);
					total += parseLong(value);
				}
			}
		}
		
		return total;
	}
	
	/**
	 * Retorna o quantitativo geral de cursos
	 * @return
	 */
	public long getTotalCursos(){
		return getTotalCursos(null);
	}
	
	/**
	 * Retorna o quantitativo geral de cursos de um determinado nível
	 * @return
	 */
	public long getTotalCursos(String nivel){
		long total = 0;
		
		if(ValidatorUtil.isNotEmpty(mapaQuantitativoCursos)){
			
			if(ValidatorUtil.isNotEmpty(instituicoes)){
				for(DWDEntidadeEnsino ies : instituicoes){
					Map<String, Object> mapaNivelQtd = mapaQuantitativoCursos.get(ies.getId());
					if(mapaNivelQtd != null){
						if(nivel == null){
							for(Object value : mapaQuantitativoCursos.get(ies.getId()).values()){
								total += parseLong(value);
							}
						}else{
							Object value = mapaQuantitativoCursos.get(ies.getId()).get(nivel);
							total += parseLong(value);
						}
					}
				}
			}else{
				for(Object key1 : mapaQuantitativoCursos.keySet()){
					if(nivel == null){
						for(Object value : mapaQuantitativoCursos.get(key1).values()){
							total += parseLong(value);
						}
					}else{
						Object value = mapaQuantitativoCursos.get(key1).get(nivel);
						total += parseLong(value);
					}
				}
			}
			
		}
		
		return total;
	}
	
	private long parseLong(Object obj){
		if(obj instanceof Number){
			return ((Number)obj).longValue();
		}
		return 0;
	}
	
	private void carregarDadosBuscaAvancada() throws ConfiguracaoAmbienteException, SQLException {
		
		checkIes = false;
		checkAreaAvaliacao = false;
		checkRegiao = false;
		checkSiglaUf = false;
		checkConceitoCurso = false;
		checkConceitoPrograma = false;
		
		buscaIdIes = null;
		buscaIdAreaAvaliacao = null;
		buscaIdIes = null;
		buscaRegiao = null;
		buscaUf = null;
		buscaConceitoCurso = "0";
		buscaConceitoPrograma = "0";
				
	}
	
	public List<SelectItem> autoCompleteIes(String nomeSigla) throws ConfiguracaoAmbienteException, SQLException {
		return toSelectItens(getDao(DWDEntidadeEnsinoDao.class).findAutoCompleteByNomeSigla(anoBase, nomeSigla), "id", "nomeSigla");
	}
	
	public List<SelectItem> getComboRegioes() throws ConfiguracaoAmbienteException, SQLException {
		return toSelectItens(getDao(DWRegiaoDao.class).findAllRegioes(), "codigoRegiao", "nomeRegiao");
	}
	
	public List<SelectItem> getComboUfs() throws ConfiguracaoAmbienteException, SQLException {
		return toSelectItens(getDao(DWUfDao.class).getAllUfByRegiao(null), "sgUf", "sgUf");
	}
	
	public List<SelectItem> getComboAreasAvaliacao() throws ConfiguracaoAmbienteException, SQLException {
		return toSelectItens(getDao(DWAreaAvaliacaoDao.class).findAllAreas(), "id", "nome");
	}

	public List<SelectItem> getComboConceitos() throws ConfiguracaoAmbienteException, SQLException {
		return toSelectItens(getDao(DWConceitoDao.class).findAllConceito(), "codigoConceitoPrograma", "codigoConceitoPrograma");
	}
	
	public List<SelectItem> getComboModalidadeEnsino() throws ConfiguracaoAmbienteException, SQLException {
		return toSelectItens(getDao(DWDModalidadeEnsinoDao.class).findAll(), "id", "nomeModalidade");
	}
	
	public List<SelectItem> getComboModalidade() throws ConfiguracaoAmbienteException, SQLException {
		List<SelectItem> itens = new ArrayList<>();
		itens.add(new SelectItem(DWDModalidade.ACADEMICO_DESC, DWDModalidade.ACADEMICO_DESC));
		itens.add(new SelectItem(DWDModalidade.PROFISSIONAL_DESC, DWDModalidade.PROFISSIONAL_DESC));
		
		return itens;
	}
	
	public String entrarBuscaAvancada() throws ConfiguracaoAmbienteException, SQLException {	
		carregarDadosBuscaAvancada();
		
		return BUSCA_AVANCADA;
	}
	
	public boolean validateBuscaAvancada() {
		ListaMensagens lista = new ListaMensagens();
		
		if (checkIes) 
			ValidatorUtil.validateRequiredFiltroBusca(buscaIdIes, "Instituição de Ensino", lista);
		
		if (checkRegiao) 
			ValidatorUtil.validateRequiredFiltroBusca(buscaRegiao, "Região", lista);
		
		if (checkSiglaUf) 
			ValidatorUtil.validateRequiredFiltroBusca(buscaUf, "UF", lista);
		
		if (checkAreaAvaliacao) 
			ValidatorUtil.validateRequiredFiltroBusca(buscaIdAreaAvaliacao, "Área de Avaliação", lista);
		
		if (checkConceitoCurso) 
			ValidatorUtil.validateRequiredFiltroBusca(buscaConceitoCurso, "Nota do Curso", lista);
		
		if (checkConceitoPrograma) 
			ValidatorUtil.validateRequiredFiltroBusca(buscaConceitoPrograma, "Nota do Programa", lista);
		
		if (checkModalidadeEnsino)
			ValidatorUtil.validateRequiredFiltroBusca(idModalidadeEnsino, "Modalidade de ensino", lista);
		
		if (checkModalidade)
			ValidatorUtil.validateRequiredFiltroBusca(modalidade, "Modalidade", lista);
		
		if (!lista.isEmpty())
			addMensagens(lista);
		
		return lista.isEmpty();
	}
		
	public void realizarBuscaAvancada() throws ConfiguracaoAmbienteException, SQLException {
		
		if (!isExisteParametro("busca_avancada") && !validateBuscaAvancada()) {
			return;
		}
		
		Long consultaIes = null;
		Long consultaRegiao = null;
		String consultaUf = null;
		Long consultaArea = null;
		String consultaConceitoCurso = null;
		String consultaConceitoPrograma = null;
		Long modalidadeEnsino = null;
		String modalidade = null;
		
		if (checkIes && ValidatorUtil.isNotEmpty(buscaIdIes))
			consultaIes = buscaIdIes;
		
		if (checkRegiao && ValidatorUtil.isNotEmpty(buscaRegiao)) 
			consultaRegiao = buscaRegiao;
		
		if (checkSiglaUf && ValidatorUtil.isNotEmpty(buscaUf))
			consultaUf = buscaUf;
		
		if (checkAreaAvaliacao && ValidatorUtil.isNotEmpty(buscaIdAreaAvaliacao))
			consultaArea = buscaIdAreaAvaliacao;
		
		if (checkConceitoCurso && ValidatorUtil.isNotEmpty(buscaConceitoCurso))
			consultaConceitoCurso = buscaConceitoCurso;
		
		if (checkConceitoPrograma && ValidatorUtil.isNotEmpty(buscaConceitoPrograma))
			consultaConceitoPrograma = buscaConceitoPrograma;
		
		if (checkModalidadeEnsino && ValidatorUtil.isNotEmpty(idModalidadeEnsino))
			modalidadeEnsino = idModalidadeEnsino;
			
		if (checkModalidade && ValidatorUtil.isNotEmpty(this.modalidade))
			modalidade = this.modalidade;
				
		listaProgramas = getDao(DWProgramaDao.class).findGeral(anoBase,
					consultaArea, null, consultaIes, consultaUf, consultaRegiao, consultaConceitoCurso, consultaConceitoPrograma, modalidadeEnsino, modalidade);
		
		mapaQuantitativoProgramas = getDao(DWProgramaDao.class).findMapaPrograma(anoBase,
								consultaArea, null, consultaIes, consultaUf, consultaRegiao, consultaConceitoCurso, consultaConceitoPrograma, modalidadeEnsino, modalidade);
		
		if(ValidatorUtil.isEmpty(listaProgramas))
			addMensagemAviso("Não existem dados cadastrados para a pesquisa realizada.");
		
	}

	public String listarAreaAvaliacao(){
		return QUANTITATIVO_AREA_AVALIACAO;
	}
	
	public String listarConceito(){
		return QUANTITATIVO_CONCEITOS;
	}
	
	public String listarRegiao(){
		return QUANTITATIVO_POR_REGIAO;
	}
	
	public String listarUf(){
		return QUANTITATIVO_UF;
	}
	
	public String listarAreaConhecimento(){
		return QUANTITATIVO_AREA_CONHECIMENTO;
	}
	
	public String listarIes(){
		return QUANTITATIVO_IES;
	}
	
	public String listarProgramas(){
		return QUANTITATIVO_PROGRAMA;
	}
	
	public String getComplementoUrl(String chave, String valor){
		String complemento = chave+"="+valor;
		
		if (isExisteAreaAvaliacao())
			complemento += "&amp;areaAvaliacao="+getAreaAvaliacao();
		if (isExisteAreaConhecimento())
			complemento += "&amp;areaConhecimento="+getAreaConhecimento();
		if (isExisteIes())
			complemento += "&amp;ies="+getIes();
		if (isExisteRegiao())
			complemento += "&amp;cdRegiao="+getCodigoRegiao();
		if (isExisteUf())
			complemento += "&amp;sgUf="+getSiglaUf();
		if (isExisteConceito())
			complemento += "&amp;conceito="+getConceito();
		
		return complemento;
	}
	
	public List<DWDAreaAvaliacao> getAreasAvaliacao() throws ConfiguracaoAmbienteException, SQLException{	
		return areasAvaliacao;
	}	
	
	public List<DWDAreaConhecimento> getAreasConhecimentoByAreaAvaliacao() throws ConfiguracaoAmbienteException, SQLException{
		return areasConhecimento;
	}	
	
	public List<DWDPrograma> getListaProgramas() throws ConfiguracaoAmbienteException, SQLException{
		return listaProgramas;
	}
	
	public List<DwRegiao> getRegioes() throws ConfiguracaoAmbienteException, SQLException{
		return regioes;
	}
	
	public List<DWUf> getUfs() throws ConfiguracaoAmbienteException, SQLException{
		return ufs;
	}
	
	public List<DWDEntidadeEnsino> getInstituicoes() throws ConfiguracaoAmbienteException, SQLException{
		return instituicoes;
	}
	
	public List<DwConceito> getConceitos(){
		return conceitos;
	}
	
	public Long getAreaAvaliacao(){
		return getParameterLong("areaAvaliacao");
	}
	
	public String getAreaConhecimento(){
		return getParameter("areaConhecimento");
	}
	
	public Long getCodigoRegiao(){
		return getParameterLong("cdRegiao");
	}
	
	public String getSiglaUf(){
		return getParameter("sgUf");
	}
	
	public Long getIes(){
		return getParameterLong("ies");
	}
	
	public String getConceito(){
		return getParameter("conceito");
	}
	
	public boolean isExisteConceito(){
		return ValidatorUtil.isNotEmpty(getConceito());
	}
	
	public boolean isExisteAreaAvaliacao(){
		return ValidatorUtil.isNotEmpty(getAreaAvaliacao());
	}
	
	public boolean isExisteAreaConhecimento(){
		return ValidatorUtil.isNotEmpty(getAreaConhecimento());
	}
	
	public boolean isExisteIes(){
		return ValidatorUtil.isNotEmpty(getIes());
	}
	
	public boolean isExisteRegiao(){
		return ValidatorUtil.isNotEmpty(getCodigoRegiao());
	}
	
	public boolean isExisteUf(){
		return ValidatorUtil.isNotEmpty(getSiglaUf());
	}
	
	@Override
	public String entrarConsultaPublica() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void reset() throws Exception {
		
	}

	@Override
	public boolean validate() {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public String consultar() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String visualizar() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	public Map<Object, Map<String, Object>> getMapaQuantitativoProgramas() {
		return mapaQuantitativoProgramas;
	}

	public void setMapaQuantitativoProgramas(
			Map<Object, Map<String, Object>> mapaQuantitativoProgramas) {
		this.mapaQuantitativoProgramas = mapaQuantitativoProgramas;
	}

	public Map<Object, Map<String, Object>> getMapaQuantitativoCursos() {
		return mapaQuantitativoCursos;
	}

	public void setMapaQuantitativoCursos(
			Map<Object, Map<String, Object>> mapaQuantitativoCursos) {
		this.mapaQuantitativoCursos = mapaQuantitativoCursos;
	}

	public boolean isCheckIes() {
		return checkIes;
	}

	public void setCheckIes(boolean checkIes) {
		this.checkIes = checkIes;
	}

	public boolean isCheckSiglaUf() {
		return checkSiglaUf;
	}

	public void setCheckSiglaUf(boolean checkSiglaUf) {
		this.checkSiglaUf = checkSiglaUf;
	}
	public boolean isCheckRegiao() {
		return checkRegiao;
	}

	public void setCheckRegiao(boolean checkRegiao) {
		this.checkRegiao = checkRegiao;
	}

	public boolean isCheckAreaAvaliacao() {
		return checkAreaAvaliacao;
	}

	public void setCheckAreaAvaliacao(boolean checkAreaAvaliacao) {
		this.checkAreaAvaliacao = checkAreaAvaliacao;
	}

	public Long getBuscaIdIes() {
		return buscaIdIes;
	}

	public void setBuscaIdIes(Long buscaIdIes) {
		this.buscaIdIes = buscaIdIes;
	}

	public String getBuscaUf() {
		return buscaUf;
	}

	public void setBuscaUf(String buscaUf) {
		this.buscaUf = buscaUf;
	}

	public Long getBuscaRegiao() {
		return buscaRegiao;
	}

	public void setBuscaRegiao(Long buscaRegiao) {
		this.buscaRegiao = buscaRegiao;
	}

	public Long getBuscaIdAreaAvaliacao() {
		return buscaIdAreaAvaliacao;
	}

	public void setBuscaIdAreaAvaliacao(Long buscaIdAreaAvaliacao) {
		this.buscaIdAreaAvaliacao = buscaIdAreaAvaliacao;
	}

	public boolean isCheckConceitoCurso() {
		return checkConceitoCurso;
	}

	public void setCheckConceitoCurso(boolean checkConceitoCurso) {
		this.checkConceitoCurso = checkConceitoCurso;
	}

	public boolean isCheckConceitoPrograma() {
		return checkConceitoPrograma;
	}

	public void setCheckConceitoPrograma(boolean checkConceitoPrograma) {
		this.checkConceitoPrograma = checkConceitoPrograma;
	}

	public String getBuscaConceitoCurso() {
		return buscaConceitoCurso;
	}

	public void setBuscaConceitoCurso(String buscaConceitoCurso) {
		this.buscaConceitoCurso = buscaConceitoCurso;
	}

	public String getBuscaConceitoPrograma() {
		return buscaConceitoPrograma;
	}

	public void setBuscaConceitoPrograma(String buscaConceitoPrograma) {
		this.buscaConceitoPrograma = buscaConceitoPrograma;
	}

	public boolean isCheckModalidadeEnsino() {
		return checkModalidadeEnsino;
	}

	public void setCheckModalidadeEnsino(boolean checkModalidadeEnsino) {
		this.checkModalidadeEnsino = checkModalidadeEnsino;
	}

	public boolean isCheckModalidade() {
		return checkModalidade;
	}

	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}

	public Long getIdModalidadeEnsino() {
		return idModalidadeEnsino;
	}

	public void setIdModalidadeEnsino(Long idModalidadeEnsino) {
		this.idModalidadeEnsino = idModalidadeEnsino;
	}

	public String getModalidade() {
		return modalidade;
	}

	public void setModalidade(String modalidade) {
		this.modalidade = modalidade;
	}
		
}
