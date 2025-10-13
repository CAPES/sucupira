package br.gov.capes.sucupira.avaliacao.jsf.recurso;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.annotation.PostConstruct;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.sucupira.avaliacao.dao.*;
import br.gov.capes.sucupira.avaliacao.dominio.*;
import org.omnifaces.cdi.ViewScoped;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.componente.dominio.ETipoExportacao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.report.ParametrosRelatorio;
import br.gov.capes.arq.report.xls.AbstractXlsReportBuilder;
import br.gov.capes.arq.report.xls.XlsReportBuilder;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.avaliacao.helper.FichaAvaliacaoHelper;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.pcn.dao.PropostaCursoDao;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@ViewScoped
public class ConsultadorRecursoMBean extends SucupiraMBean<Recurso> {

	@Inject
	private ControladorPaginacaoListagem controladorPaginacao;

	@Inject
	private FichaAvaliacaoHelper helper;

	@Inject
	private TipoAvaliacaoDao tipoAvaliacaoDao;

	@Inject
	private RecursoAvaliacaoProgramaDao recursoProgramaDao;

	@Inject
	private RecursoAvaliacaoPropostaDao recursoPropostaDao;

	@Inject
	private RecursoDocumentoDao recursoDocumentoDao;

	@Inject
	private RecursoInformacaoAdicionalDao recursoInformacaoAdicionalDao;

	@Inject
	private RecursoDocumentoAdicionalDao recursoDocumentoAdicionalDao;

	private String processoSei;
	private TipoAvaliacao tipo;
	private Long numRecurso;
	private Integer anoRecurso;
	private InstituicaoEnsino instituicaoEnsino;
	private Programa programa;
	private ProgramaModalidade modalidade;
	private AreaAvaliacao areaAvaliacao;
	private int notaRecurso;
	private StatusRecurso statusRecurso;
	private boolean somenteAlteradoNota;
	private ETipoExportacao opcaoExportacao;

	private boolean checkNumAnoRecurso;
	private boolean checkInstituicao;
	private boolean checkPrograma;
	private boolean checkModalidade;
	private boolean checkAreaAvaliacao;
	private boolean checkNumProcessoSei;
	private boolean checkNotaRecurso;
	private boolean checkStatusRecurso;

	private boolean disableCheckNumAnoRecurso;
	private boolean disableCheckInstituicao;
	private boolean disableCheckPrograma;
	private boolean disableCheckModalidade;
	private boolean disableCheckAreaAvaliacao;
	private boolean disableCheckNumProcessoSei;
	private boolean disableCheckNotaRecurso;
	private boolean disableCheckStatusRecurso;

	private boolean disableTipoRecurso;
	private boolean disableNumRecurso;
	private boolean disableAnoRecurso;
	private boolean disableInstituicao;
	private boolean disablePrograma;
	private boolean disableModalidade;
	private boolean disableAreaAvaliacao;
	private boolean disableNumProcessoSei;
	private boolean disableNotaRecurso;
	private boolean disableStatusRecurso;
	private boolean disableAlteradoNota;

	private boolean exibeNumAnoRecurso;
	private boolean exibeInstituicao;
	private boolean exibePrograma;
	private boolean exibeModalidade;
	private boolean exibeAreaAvaliacao;
	private boolean exibeNumProcessoSei;
	private boolean exibeNotaRecurso;
	private boolean exibeStatusRecurso;
	private boolean exibeAlteradoNota;
	private boolean exibeRelatorio;

	private List<Recurso> listaRecursos;

	private List<Recurso> listaRecursosProgramas;
	private List<Recurso> listaRecursosPropostas;

	private Map<Recurso, Boolean> mapaSelecionados;

	private long idTipoConsulta, numConsulta, idIesConsulta, idModalidadeConsulta, idAreaConsulta, idProgramaConsulta;

	private int anoConsulta, notaConsulta;

	private String programaConsulta, processoSeiConsulta;

	private boolean recursoAlteracaoNotaConsulta;

	private StatusRecurso statusConsulta;

	private SucupiraTempFile relatorio;

	public ConsultadorRecursoMBean() {

	}

	@PostConstruct
	public void init(){
		processoSei = null;
		numRecurso = null;
		anoRecurso = getAnoAtual();
		instituicaoEnsino = new InstituicaoEnsino();
		programa = new Programa();
		areaAvaliacao = new AreaAvaliacao();
		modalidade = new ProgramaModalidade();
		statusRecurso = null;
		tipo = new TipoAvaliacao();

		disableCheckNumAnoRecurso = disableCheckInstituicao = disableCheckPrograma 
				= disableCheckModalidade = disableCheckAreaAvaliacao 
				= disableCheckNumProcessoSei = disableCheckNotaRecurso 
				= disableCheckStatusRecurso = false;

		disableTipoRecurso = disableNumRecurso = disableAnoRecurso = disableInstituicao 
				= disablePrograma = disableModalidade = disableAreaAvaliacao 
				= disableNumProcessoSei = disableNotaRecurso = disableStatusRecurso 
				= disableAlteradoNota = false;

		exibeNumAnoRecurso = exibeInstituicao = exibePrograma = exibeModalidade 
				= exibeAreaAvaliacao = exibeNumProcessoSei = exibeNotaRecurso 
				= exibeStatusRecurso = exibeAlteradoNota = exibeRelatorio = true;

		mapaSelecionados = new HashMap<Recurso, Boolean>();

		opcaoExportacao = ETipoExportacao.HTML;
	}

	public void resetFiltoConsulta() {
		idTipoConsulta = 0;
		numConsulta = 0;
		anoConsulta = 0;
		idIesConsulta = 0;
		idProgramaConsulta = 0;
		programaConsulta = null;
		idModalidadeConsulta = 0;
		idAreaConsulta = 0;
		processoSeiConsulta = null;
		notaConsulta = 0;
		statusConsulta = null;
		recursoAlteracaoNotaConsulta = false;
		listaRecursos = new ArrayList<>();
		controladorPaginacao.setPaginacao(new PaginacaoListagem(1));
	}

	public boolean validate() {
		erros = new ListaMensagens();

		if (ValidatorUtil.validateRequired(tipo, "Tipo de Recurso", erros))
			idTipoConsulta = tipo.getId();

		if (checkNumAnoRecurso){
			if (ValidatorUtil.isEmpty(numRecurso) && ValidatorUtil.isEmpty(anoRecurso))
				erros.addErro("Número/Ano Recurso: Deve-se preencher, ao menos, um dos campos para realizar a consulta.");
			else {
				numConsulta = ValidatorUtil.isNotEmpty(numRecurso) ? numRecurso : 0;
				anoConsulta = ValidatorUtil.isNotEmpty(anoRecurso) ? anoRecurso : 0;
			}

		}

		if (checkInstituicao && ValidatorUtil.validateRequiredFiltroBusca(instituicaoEnsino, "Instituição de Ensino", erros))
			idIesConsulta = instituicaoEnsino.getId();

		if (checkPrograma){

			if (ValidatorUtil.isNotEmpty(programa)){
				idProgramaConsulta = programa.getId();
			} else if (programa != null && ValidatorUtil.isNotEmpty(programa.getNome())){
				programaConsulta = programa.getNome();
			} else {
				ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", erros);
			}

		}

		if (checkModalidade && ValidatorUtil.validateRequiredFiltroBusca(modalidade, "Modalidade", erros))
			idModalidadeConsulta = modalidade.getId();

		if (checkAreaAvaliacao && ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", erros))
			idAreaConsulta = areaAvaliacao.getId();

		if (checkNumProcessoSei && ValidatorUtil.validateRequiredFiltroBusca(processoSei, "Número Processo SEI", erros))
			processoSeiConsulta = processoSei;

		if (checkNotaRecurso && ValidatorUtil.validateRequiredFiltroBusca(notaRecurso, "Nota atribuida pelo recurso", erros))
			notaConsulta = notaRecurso;

		if (checkStatusRecurso && ValidatorUtil.validateRequiredFiltroBusca(statusRecurso, "Situação do Recurso", erros))
			statusConsulta = statusRecurso;

		recursoAlteracaoNotaConsulta = somenteAlteradoNota;

		if (!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}

		return true;
	}

	public String consulta() throws Exception{

		resetFiltoConsulta();
		if(!validate())
			return null;

		if (opcaoExportacao.equals(ETipoExportacao.XLS)){
			gerarRelatorioXls();
			return null;
		}

		carregarDadosListagem();
		if (listaRecursos.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);

		return null;
	}

	private void gerarRelatorioXls() throws IOException {

		relatorio = null;

		if (idTipoConsulta == TipoAvaliacao.AVALIACAO_DE_PROGRAMAS) {
			List<Recurso> resultadoRelatorio = recursoProgramaDao.findGeral(numConsulta, anoConsulta, statusConsulta, processoSeiConsulta, idIesConsulta, idProgramaConsulta, 
					programaConsulta,idAreaConsulta, idModalidadeConsulta, notaConsulta, recursoAlteracaoNotaConsulta, null);

			if (resultadoRelatorio.isEmpty()){
				addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
				return;
			}

			XlsReportBuilder xlsBuilder = new XlsReportBuilder(); 
			xlsBuilder.addReport("Relatório", new RecursoAvaliacaoProgramaReportXLS(resultadoRelatorio));
			relatorio = xlsBuilder.finish();
		} else if (idTipoConsulta == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS){
			List<Recurso> resultadoRelatorio = recursoPropostaDao.findGeral(numConsulta, anoConsulta, statusConsulta, processoSeiConsulta, idIesConsulta, idProgramaConsulta, 
					programaConsulta, idAreaConsulta, idModalidadeConsulta, notaConsulta, recursoAlteracaoNotaConsulta, 0, null);

			if (resultadoRelatorio.isEmpty()){
				addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
				return;
			}

			XlsReportBuilder xlsBuilder = new XlsReportBuilder(); 
			xlsBuilder.addReport("Relatório", new RecursoAvaliacaoPropostaReportXLS(resultadoRelatorio));
			relatorio = xlsBuilder.finish();
		}

	}

	/**
	 * Método responsável pelo download de arquivo
	 * 
	 * @return
	 * @throws IOException 
	 * @throws Exception
	 */
	public String realizarDownloadXLS() throws IOException{
		getCurrentResponse().setContentType("application/vnd.ms-excel");
		getCurrentResponse().setHeader("Content-Disposition", "attachment; filename=relatorio.xls");

		OutputStream out = getCurrentResponse().getOutputStream();
		try(InputStream is = new FileInputStream(relatorio)){
			byte[] buf = new byte[819200];
			int c = 0;
			while ((c = is.read(buf, 0, buf.length)) > 0) {
				out.write(buf, 0, c);
				out.flush();
			}
		}

		getFacesContext().responseComplete();

		return null;
	}

	public void carregarDadosListagem() throws Exception {
		if (idTipoConsulta == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS){
			listaRecursos = recursoPropostaDao.findGeral(numConsulta, anoConsulta, statusConsulta, processoSeiConsulta, idIesConsulta, idProgramaConsulta, programaConsulta, 
					idAreaConsulta, idModalidadeConsulta, notaConsulta, recursoAlteracaoNotaConsulta, 0, controladorPaginacao.getPaginacao());

			if (!listaRecursos.isEmpty()){
				List<Long> ids = new ArrayList<>();
				for(Recurso r : listaRecursos){
					ids.add(((RecursoAvaliacaoProposta) r).getFichaProposta().getProposta().getId());
				}

				Map<Long, List<PropostaCurso>> mapaPropCurso = getDao(PropostaCursoDao.class).findPropostaCursoByProposta(ids);
				for(Recurso r : listaRecursos){
					for (PropostaCurso pc : mapaPropCurso.get(((RecursoAvaliacaoProposta) r).getFichaProposta().getProposta().getId())){
						if (pc.getGrauAcademico().isMestradoAcademicoOrProfissional())
							((RecursoAvaliacaoProposta) r).getFichaProposta().setPossuiMestrado(true);
						else if (pc.getGrauAcademico().isDoutoradoAcademicoOrProfissional())
							((RecursoAvaliacaoProposta) r).getFichaProposta().setPossuiDoutorado(true);
					}
				}
			}
		} else if (idTipoConsulta == TipoAvaliacao.AVALIACAO_DE_PROGRAMAS){
			listaRecursos = recursoProgramaDao.findGeral(numConsulta, anoConsulta, statusConsulta, processoSeiConsulta, idIesConsulta, idProgramaConsulta, programaConsulta, 
					idAreaConsulta, idModalidadeConsulta, notaConsulta, recursoAlteracaoNotaConsulta, controladorPaginacao.getPaginacao());
		}
	}

	public List<Recurso> getRecursosSelecionados(){
		List<Recurso> selecionados = new ArrayList<>();
		for (Entry<Recurso, Boolean> pares : mapaSelecionados.entrySet()){
			if (pares.getValue())
				selecionados.add(pares.getKey());
		}

		return selecionados;
	}

	public void iniciaVisualizacao(){
		long idRecurso = getParameterLong("recurso");
		long idTipo = getParameterLong("tipo");

		getGenericDao().checkExitencia(Recurso.class, idRecurso);

		objView = null;

		if (idTipo == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS){
			objView = recursoPropostaDao.findById(idRecurso);

			objView.getFichaAvaliacao().getPreenchimentoFicha().setReconsideracao(
					getDao(ReconsideracaoDao.class).findByPreenchimentoFicha(objView.getFichaAvaliacao().getPreenchimentoFicha().getId()));
			PropostaPrograma proposta = getDao(PropostaProgramaDao.class).findProjetadoByPrimaryKey(((RecursoAvaliacaoProposta) objView).getFichaProposta().getProposta().getId());
			proposta.setPropostasCurso(getDao(PropostaCursoDao.class).findByPropostaPrograma(proposta.getId()));
			((RecursoAvaliacaoProposta) objView).getFichaProposta().setProposta(proposta);

			for (PropostaCurso pc : proposta.getPropostasCurso()){
				if (pc.getGrauAcademico().isMestradoAcademicoOrProfissional())
					((RecursoAvaliacaoProposta) objView).getFichaProposta().setPossuiMestrado(true);
				else if (pc.getGrauAcademico().isDoutoradoAcademicoOrProfissional())
					((RecursoAvaliacaoProposta) objView).getFichaProposta().setPossuiDoutorado(true);
			}
		} else if (idTipo == TipoAvaliacao.AVALIACAO_DE_PROGRAMAS){
			objView = recursoProgramaDao.findById(idRecurso);

			((RecursoAvaliacaoPrograma) objView).setFichaPrograma(getDao(FichaAvaliacaoProgramaDao.class).findById(objView.getFichaAvaliacao().getId()));
			Programa programa = getDao(ProgramaDao.class).findById(((RecursoAvaliacaoPrograma) objView).getFichaPrograma().getPrograma().getId());
			programa.setCursos(getDao(CursoDao.class).findAtivosByPrograma(programa.getId(), true));
			programa.setCoordenadorPrograma(getDao(CoordenadorProgramaDao.class).findCoordenadorProgramaVigenteByProgramaIes(programa.getId(), programa.getIesPrincipal().getId(), null));
			((RecursoAvaliacaoPrograma) objView).getFichaPrograma().setPrograma(programa);

			for (Curso c : programa.getCursos()){
				if (c.getGrauAcademico().isMestradoAcademicoOrProfissional())
					((RecursoAvaliacaoPrograma) objView).getFichaPrograma().setPossuiMestrado(true);
				else if (c.getGrauAcademico().isDoutoradoAcademicoOrProfissional())
					((RecursoAvaliacaoPrograma) objView).getFichaPrograma().setPossuiDoutorado(true);
			}
		}

		objView.setDocumentos(recursoDocumentoDao.findByRecurso(idRecurso));
		objView.setInformacoesAdicionais(recursoInformacaoAdicionalDao.findByRecurso(idRecurso));

		for (RecursoInformacaoAdicional informacaoAdicional : objView.getInformacoesAdicionais()){
			informacaoAdicional.setDocumentos(recursoDocumentoAdicionalDao.findByInformacaoAdicional(informacaoAdicional.getId()));
		}
	}

	public boolean exibeDescredenciamento(Recurso r){
		if (r != null){

			if (r instanceof RecursoAvaliacaoPrograma){
				FichaAvaliacaoPrograma fap = ((RecursoAvaliacaoPrograma) r).getFichaPrograma();
				return fap.isPossuiMestrado() && fap.isPossuiDoutorado() && ((RecursoAvaliacaoPrograma) r).getNotaRecurso() == 3;
			}
		}
		return false;
	}

	public String buscarProcessoSeiAtualizado(Recurso r){
		String processoSei = recursoInformacaoAdicionalDao.findNumeroProcessoSeiAtualizadoByRecurso(r.getId());
		return ValidatorUtil.isEmpty(processoSei) ? r.getNumeroProcessoSei() : processoSei;
	}

	public void preencherListaRecursosByProponenteProposta() {
		listaRecursos = recursoPropostaDao.findGeral(0, 0 , StatusRecurso.PUBLICADO, null, 0, 0, null, 0, 0, 0, false, getUsuarioPublico().getPessoaFisica().getId(), null);
	}

	public void preencherListaRecursosByCoordenadorPrograma() {
		listaRecursosProgramas = recursoProgramaDao.findGeral(0, 0, StatusRecurso.PUBLICADO, null, 0, getUsuarioLogado().getPrograma().getId(), null, 0, 0, 0, false, null);
		listaRecursosPropostas = recursoPropostaDao.findGeral(0, 0, StatusRecurso.PUBLICADO, null, 0, getUsuarioLogado().getPrograma().getId(), null, 0, 0, 0, false, 0, null);
	}

	public void preencherListaRecursosByProReitor() {
		listaRecursosProgramas = recursoProgramaDao.findGeral(0, 0, StatusRecurso.PUBLICADO, null, getUsuarioLogado().getIes().getId(), 0, null, 0, 0, 0, false, null);
		listaRecursosPropostas = recursoPropostaDao.findGeral(0, 0, StatusRecurso.PUBLICADO, null, getUsuarioLogado().getIes().getId(), 0, null, 0, 0, 0, false, 0, null);
	}

	public boolean isRecursoCursosNovos(){
		return idTipoConsulta == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS;
	}

	public boolean isRecursoPrograma(){
		return idTipoConsulta == TipoAvaliacao.AVALIACAO_DE_PROGRAMAS;
	}

	public boolean isExibeComboPrograma(){
		return (checkInstituicao && ValidatorUtil.isNotEmpty(instituicaoEnsino));
	}

	public boolean isResultadoListagem(){
		return opcaoExportacao.equals(ETipoExportacao.HTML);
	}

	public boolean isResultadoRelatorio(){
		return opcaoExportacao.equals(ETipoExportacao.XLS);
	}

	public List<SelectItem> getProgramasPorIes(){
		if (ValidatorUtil.isNotEmpty(instituicaoEnsino))
			return toSelectItens(getDao(ProgramaDao.class).findByIES(instituicaoEnsino.getId(), true, true), "id", "descricao");

		return null;
	}

	public List<SelectItem> getTiposRecurso(){
		return toSelectItens(tipoAvaliacaoDao.findByIds(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS,TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS), "id", "nmTipoAvaliacao");
	}

	public List<SelectItem> getPeriodosPorTipo(){
		List<PeriodoAvaliacao> periodos = new ArrayList<>();
		if (ValidatorUtil.isNotEmpty(tipo))
			periodos = getDao(PeriodoAvaliacaoDao.class).findPeriodoAvaliacao(tipo.getId(), 0, 0);

		return toSelectItens(periodos, "id", "nmPeriodoAvaliacao");
	}

	public List<SelectItem> getConceitos(){
		return toSelectItens(helper.getNotasAvaliacao(true));
	}

	public List<SelectItem> getStatusRecursos(){
		return toSelectItens(Arrays.asList(StatusRecurso.values()));
	}

	public List<ETipoExportacao> getOpcoesExportacao(){
		return Arrays.asList(ETipoExportacao.HTML, ETipoExportacao.XLS);
	}

	public ControladorPaginacaoListagem getControladorPaginacao() {
		return controladorPaginacao;
	}

	public void setControladorPaginacao(ControladorPaginacaoListagem controladorPaginacao) {
		this.controladorPaginacao = controladorPaginacao;
	}

	public String getProcessoSei() {
		return processoSei;
	}

	public void setProcessoSei(String processoSei) {
		this.processoSei = processoSei;
	}

	public TipoAvaliacao getTipo() {
		return tipo;
	}

	public void setTipo(TipoAvaliacao tipo) {
		this.tipo = tipo;
	}

	public Long getNumRecurso() {
		return numRecurso;
	}

	public void setNumRecurso(Long numRecurso) {
		this.numRecurso = numRecurso;
	}

	public Integer getAnoRecurso() {
		return anoRecurso;
	}

	public void setAnoRecurso(Integer anoRecurso) {
		this.anoRecurso = anoRecurso;
	}

	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public ProgramaModalidade getModalidade() {
		return modalidade;
	}

	public void setModalidade(ProgramaModalidade modalidade) {
		this.modalidade = modalidade;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public int getNotaRecurso() {
		return notaRecurso;
	}

	public void setNotaRecurso(int notaRecurso) {
		this.notaRecurso = notaRecurso;
	}

	public StatusRecurso getStatusRecurso() {
		return statusRecurso;
	}

	public void setStatusRecurso(StatusRecurso statusRecurso) {
		this.statusRecurso = statusRecurso;
	}

	public boolean isSomenteAlteradoNota() {
		return somenteAlteradoNota;
	}

	public void setSomenteAlteradoNota(boolean somenteAlteradoNota) {
		this.somenteAlteradoNota = somenteAlteradoNota;
	}

	public ETipoExportacao getOpcaoExportacao() {
		return opcaoExportacao;
	}

	public void setOpcaoExportacao(ETipoExportacao opcaoExportacao) {
		this.opcaoExportacao = opcaoExportacao;
	}

	public boolean isCheckNumAnoRecurso() {
		return checkNumAnoRecurso;
	}

	public void setCheckNumAnoRecurso(boolean checkNumAnoRecurso) {
		this.checkNumAnoRecurso = checkNumAnoRecurso;
	}

	public boolean isCheckInstituicao() {
		return checkInstituicao;
	}

	public void setCheckInstituicao(boolean checkInstituicao) {
		this.checkInstituicao = checkInstituicao;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public boolean isCheckModalidade() {
		return checkModalidade;
	}

	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}

	public boolean isCheckAreaAvaliacao() {
		return checkAreaAvaliacao;
	}

	public void setCheckAreaAvaliacao(boolean checkAreaAvaliacao) {
		this.checkAreaAvaliacao = checkAreaAvaliacao;
	}

	public boolean isCheckNumProcessoSei() {
		return checkNumProcessoSei;
	}

	public void setCheckNumProcessoSei(boolean checkNumProcessoSei) {
		this.checkNumProcessoSei = checkNumProcessoSei;
	}

	public boolean isCheckNotaRecurso() {
		return checkNotaRecurso;
	}

	public void setCheckNotaRecurso(boolean checkNotaRecurso) {
		this.checkNotaRecurso = checkNotaRecurso;
	}

	public boolean isCheckStatusRecurso() {
		return checkStatusRecurso;
	}

	public void setCheckStatusRecurso(boolean checkStatusRecurso) {
		this.checkStatusRecurso = checkStatusRecurso;
	}

	public List<Recurso> getListaRecursos() {
		return listaRecursos;
	}

	public void setListaRecursos(List<Recurso> listaRecursos) {
		this.listaRecursos = listaRecursos;
	}

	public long getIdTipoConsulta() {
		return idTipoConsulta;
	}

	public void setIdTipoConsulta(long idTipoConsulta) {
		this.idTipoConsulta = idTipoConsulta;
	}

	public long getNumConsulta() {
		return numConsulta;
	}

	public void setNumConsulta(long numConsulta) {
		this.numConsulta = numConsulta;
	}

	public long getIdIesConsulta() {
		return idIesConsulta;
	}

	public void setIdIesConsulta(long idIesConsulta) {
		this.idIesConsulta = idIesConsulta;
	}

	public long getIdModalidadeConsulta() {
		return idModalidadeConsulta;
	}

	public void setIdModalidadeConsulta(long idModalidadeConsulta) {
		this.idModalidadeConsulta = idModalidadeConsulta;
	}

	public long getIdAreaConsulta() {
		return idAreaConsulta;
	}

	public void setIdAreaConsulta(long idAreaConsulta) {
		this.idAreaConsulta = idAreaConsulta;
	}

	public long getIdProgramaConsulta() {
		return idProgramaConsulta;
	}

	public void setIdProgramaConsulta(long idProgramaConsulta) {
		this.idProgramaConsulta = idProgramaConsulta;
	}

	public int getAnoConsulta() {
		return anoConsulta;
	}

	public void setAnoConsulta(int anoConsulta) {
		this.anoConsulta = anoConsulta;
	}

	public int getNotaConsulta() {
		return notaConsulta;
	}

	public void setNotaConsulta(int notaConsulta) {
		this.notaConsulta = notaConsulta;
	}

	public String getProgramaConsulta() {
		return programaConsulta;
	}

	public void setProgramaConsulta(String programaConsulta) {
		this.programaConsulta = programaConsulta;
	}

	public String getProcessoSeiConsulta() {
		return processoSeiConsulta;
	}

	public void setProcessoSeiConsulta(String processoSeiConsulta) {
		this.processoSeiConsulta = processoSeiConsulta;
	}

	public boolean isRecursoAlteracaoNotaConsulta() {
		return recursoAlteracaoNotaConsulta;
	}

	public void setRecursoAlteracaoNotaConsulta(boolean recursoAlteracaoNotaConsulta) {
		this.recursoAlteracaoNotaConsulta = recursoAlteracaoNotaConsulta;
	}

	public StatusRecurso getStatusConsulta() {
		return statusConsulta;
	}

	public void setStatusConsulta(StatusRecurso statusConsulta) {
		this.statusConsulta = statusConsulta;
	}

	public SucupiraTempFile getRelatorio() {
		return relatorio;
	}

	public void setRelatorio(SucupiraTempFile relatorio) {
		this.relatorio = relatorio;
	}

	public Map<Recurso, Boolean> getMapaSelecionados() {
		return mapaSelecionados;
	}

	public void setMapaSelecionados(Map<Recurso, Boolean> mapaSelecionados) {
		this.mapaSelecionados = mapaSelecionados;
	}

	public boolean isDisableCheckNumAnoRecurso() {
		return disableCheckNumAnoRecurso;
	}

	public void setDisableCheckNumAnoRecurso(boolean disableCheckNumAnoRecurso) {
		this.disableCheckNumAnoRecurso = disableCheckNumAnoRecurso;
	}

	public boolean isDisableCheckInstituicao() {
		return disableCheckInstituicao;
	}

	public void setDisableCheckInstituicao(boolean disableCheckInstituicao) {
		this.disableCheckInstituicao = disableCheckInstituicao;
	}

	public boolean isDisableCheckPrograma() {
		return disableCheckPrograma;
	}

	public void setDisableCheckPrograma(boolean disableCheckPrograma) {
		this.disableCheckPrograma = disableCheckPrograma;
	}

	public boolean isDisableCheckModalidade() {
		return disableCheckModalidade;
	}

	public void setDisableCheckModalidade(boolean disableCheckModalidade) {
		this.disableCheckModalidade = disableCheckModalidade;
	}

	public boolean isDisableCheckAreaAvaliacao() {
		return disableCheckAreaAvaliacao;
	}

	public void setDisableCheckAreaAvaliacao(boolean disableCheckAreaAvaliacao) {
		this.disableCheckAreaAvaliacao = disableCheckAreaAvaliacao;
	}

	public boolean isDisableCheckNumProcessoSei() {
		return disableCheckNumProcessoSei;
	}

	public void setDisableCheckNumProcessoSei(boolean disableCheckNumProcessoSei) {
		this.disableCheckNumProcessoSei = disableCheckNumProcessoSei;
	}

	public boolean isDisableCheckNotaRecurso() {
		return disableCheckNotaRecurso;
	}

	public void setDisableCheckNotaRecurso(boolean disableCheckNotaRecurso) {
		this.disableCheckNotaRecurso = disableCheckNotaRecurso;
	}

	public boolean isDisableCheckStatusRecurso() {
		return disableCheckStatusRecurso;
	}

	public void setDisableCheckStatusRecurso(boolean disableCheckStatusRecurso) {
		this.disableCheckStatusRecurso = disableCheckStatusRecurso;
	}

	public boolean isDisableNumRecurso() {
		return disableNumRecurso;
	}

	public void setDisableNumRecurso(boolean disableNumRecurso) {
		this.disableNumRecurso = disableNumRecurso;
	}

	public boolean isDisableAnoRecurso() {
		return disableAnoRecurso;
	}

	public void setDisableAnoRecurso(boolean disableAnoRecurso) {
		this.disableAnoRecurso = disableAnoRecurso;
	}

	public boolean isDisableInstituicao() {
		return disableInstituicao;
	}

	public void setDisableInstituicao(boolean disableInstituicao) {
		this.disableInstituicao = disableInstituicao;
	}

	public boolean isDisablePrograma() {
		return disablePrograma;
	}

	public void setDisablePrograma(boolean disablePrograma) {
		this.disablePrograma = disablePrograma;
	}

	public boolean isDisableModalidade() {
		return disableModalidade;
	}

	public void setDisableModalidade(boolean disableModalidade) {
		this.disableModalidade = disableModalidade;
	}

	public boolean isDisableAreaAvaliacao() {
		return disableAreaAvaliacao;
	}

	public void setDisableAreaAvaliacao(boolean disableAreaAvaliacao) {
		this.disableAreaAvaliacao = disableAreaAvaliacao;
	}

	public boolean isDisableNumProcessoSei() {
		return disableNumProcessoSei;
	}

	public void setDisableNumProcessoSei(boolean disableNumProcessoSei) {
		this.disableNumProcessoSei = disableNumProcessoSei;
	}

	public boolean isDisableNotaRecurso() {
		return disableNotaRecurso;
	}

	public void setDisableNotaRecurso(boolean disableNotaRecurso) {
		this.disableNotaRecurso = disableNotaRecurso;
	}

	public boolean isDisableStatusRecurso() {
		return disableStatusRecurso;
	}

	public void setDisableStatusRecurso(boolean disableStatusRecurso) {
		this.disableStatusRecurso = disableStatusRecurso;
	}

	public boolean isDisableAlteradoNota() {
		return disableAlteradoNota;
	}

	public void setDisableAlteradoNota(boolean disableAlteradoNota) {
		this.disableAlteradoNota = disableAlteradoNota;
	}

	public boolean isExibeNumAnoRecurso() {
		return exibeNumAnoRecurso;
	}

	public void setExibeNumAnoRecurso(boolean exibeNumAnoRecurso) {
		this.exibeNumAnoRecurso = exibeNumAnoRecurso;
	}

	public boolean isExibeInstituicao() {
		return exibeInstituicao;
	}

	public void setExibeInstituicao(boolean exibeInstituicao) {
		this.exibeInstituicao = exibeInstituicao;
	}

	public boolean isExibePrograma() {
		return exibePrograma;
	}

	public void setExibePrograma(boolean exibePrograma) {
		this.exibePrograma = exibePrograma;
	}

	public boolean isExibeModalidade() {
		return exibeModalidade;
	}

	public void setExibeModalidade(boolean exibeModalidade) {
		this.exibeModalidade = exibeModalidade;
	}

	public boolean isExibeAreaAvaliacao() {
		return exibeAreaAvaliacao;
	}

	public void setExibeAreaAvaliacao(boolean exibeAreaAvaliacao) {
		this.exibeAreaAvaliacao = exibeAreaAvaliacao;
	}

	public boolean isExibeNumProcessoSei() {
		return exibeNumProcessoSei;
	}

	public void setExibeNumProcessoSei(boolean exibeNumProcessoSei) {
		this.exibeNumProcessoSei = exibeNumProcessoSei;
	}

	public boolean isExibeNotaRecurso() {
		return exibeNotaRecurso;
	}

	public void setExibeNotaRecurso(boolean exibeNotaRecurso) {
		this.exibeNotaRecurso = exibeNotaRecurso;
	}

	public boolean isExibeStatusRecurso() {
		return exibeStatusRecurso;
	}

	public void setExibeStatusRecurso(boolean exibeStatusRecurso) {
		this.exibeStatusRecurso = exibeStatusRecurso;
	}

	public boolean isExibeAlteradoNota() {
		return exibeAlteradoNota;
	}

	public void setExibeAlteradoNota(boolean exibeAlteradoNota) {
		this.exibeAlteradoNota = exibeAlteradoNota;
	}

	public boolean isExibeRelatorio() {
		return exibeRelatorio;
	}

	public void setExibeRelatorio(boolean exibeRelatorio) {
		this.exibeRelatorio = exibeRelatorio;
	}

	public boolean isDisableTipoRecurso() {
		return disableTipoRecurso;
	}

	public void setDisableTipoRecurso(boolean disableTipoRecurso) {
		this.disableTipoRecurso = disableTipoRecurso;
	}

	private class RecursoAvaliacaoProgramaReportXLS extends AbstractXlsReportBuilder<Recurso>{

		private List<Recurso> lista;

		public RecursoAvaliacaoProgramaReportXLS(List<Recurso> lista) {
			this.lista = lista;
		}

		@Override
		public void buildHeader() {
			addRow("Nº/Ano Recurso", "Nº Processo SEI","Status do Recurso","Instituição de Ensino","Programa", "Código Programa","Modalidade","Área de Avaliação","Nota foi alterada?",
					"Nota Final","Descredencia o doutorado?");
		}

		@Override
		public void buildBody(ParametrosRelatorio parametros) {

			for (Recurso r : lista){
				RecursoAvaliacaoPrograma rap = (RecursoAvaliacaoPrograma) r;
				addRow(rap.getNumeroAno(),rap.getNumeroProcessoSei(),rap.getStatusRecurso().getTitulo(),rap.getInstituicaoEnsino().getNomeSigla(),
						rap.getNomeProgramaSemCodigo(),rap.getCodigoPrograma() ,rap.getModalidade().getNome(),rap.getAreaAvaliacao().getNome(),(rap.isAlteraNota() ? "SIM" : "NÃO"),
						(rap.isAlteraNota() ? String.valueOf(rap.getNotaRecurso()) : "-"), (rap.isAlteraNota() ? (rap.isDescredenciaDoutorado() ? "SIM" : "NÃO") : "-"));
			}
		}

		@Override
		public void buildRow(Recurso obj) {
			// TODO Auto-generated method stub

		}

	}

	private class RecursoAvaliacaoPropostaReportXLS extends AbstractXlsReportBuilder<Recurso>{

		private List<Recurso> lista;

		public RecursoAvaliacaoPropostaReportXLS(List<Recurso> lista) {
			this.lista = lista;
		}

		@Override
		public void buildHeader() {
			addRow("Nº/Ano Recurso","Nº Processo SEI","Status do Recurso", "Nº/Ano Proposta","Instituição de Ensino","Programa", "Código Programa","Modalidade","Área de Avaliação",
					"Nota mestrado foi alterada?","Nota Final Mestrado","Nota doutorado foi alterada?","Nota Final Doutorado");
		}

		@Override
		public void buildBody(ParametrosRelatorio parametros) {

			List<Long> ids = new ArrayList<>();
			for(Recurso r : lista){
				ids.add(((RecursoAvaliacaoProposta) r).getFichaProposta().getProposta().getId());
			}

			Map<Long, List<PropostaCurso>> mapaPropCurso = getDao(PropostaCursoDao.class).findPropostaCursoByProposta(ids);
			for(Recurso r : lista){
				for (PropostaCurso pc : mapaPropCurso.get(((RecursoAvaliacaoProposta) r).getFichaProposta().getProposta().getId())){
					if (pc.getGrauAcademico().isMestradoAcademicoOrProfissional())
						((RecursoAvaliacaoProposta) r).getFichaProposta().setPossuiMestrado(true);
					else if (pc.getGrauAcademico().isDoutoradoAcademicoOrProfissional())
						((RecursoAvaliacaoProposta) r).getFichaProposta().setPossuiDoutorado(true);
				}
			}

			for (Recurso r : lista){
				RecursoAvaliacaoProposta rap = (RecursoAvaliacaoProposta) r;
				addRow(rap.getNumeroAno(),rap.getNumeroProcessoSei(),rap.getStatusRecurso().getTitulo(), rap.getFichaAvaliacao().getNumeroAno(),
						rap.getInstituicaoEnsino().getNomeSigla(),rap.getNomeProgramaSemCodigo(), rap.geCodigoPrograma(), rap.getModalidade().getNome(),rap.getAreaAvaliacao().getNome(),
						rap.getFichaAvaliacao().isPossuiMestrado() ? (rap.isAlteraNotaMestrado() ? "SIM" : "NÃO") : "-",
								rap.getFichaAvaliacao().isPossuiMestrado() ? (rap.isAlteraNotaMestrado() ? String.valueOf(rap.getNotaMestradoRecurso()) : "-") : "-", 
										rap.getFichaAvaliacao().isPossuiDoutorado() ? (rap.isAlteraNotaDoutorado() ? "SIM" : "NÃO") : "-",
												rap.getFichaAvaliacao().isPossuiDoutorado() ? (rap.isAlteraNotaDoutorado() ? String.valueOf(rap.getNotaDoutoradoRecurso()) : "-") : "-");
			}
		}

		@Override
		public void buildRow(Recurso obj) {

		}

	}

	public List<Recurso> getListaRecursosProgramas() {
		return listaRecursosProgramas;
	}

	public void setListaRecursosProgramas(List<Recurso> listaRecursosProgramas) {
		this.listaRecursosProgramas = listaRecursosProgramas;
	}

	public List<Recurso> getListaRecursosPropostas() {
		return listaRecursosPropostas;
	}

	public void setListaRecursosPropostas(List<Recurso> listaRecursosPropostas) {
		this.listaRecursosPropostas = listaRecursosPropostas;
	}
}
