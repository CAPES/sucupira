package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.faces.model.SelectItem;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.AvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

public abstract class AbstractConsultadorAvaliacaoPrograma extends SucupiraMBean {
	
	/** Objetos associados aos filtros na tela de consulta */
	protected InstituicaoEnsino instituicao;
	protected Programa programa;
	protected AreaAvaliacao areaAvaliacao;
	protected AreaConhecimento areaConhecimento;
	protected ProgramaModalidade modalidade;
	protected TipoSituacao tipoSituacao;
	protected TipoSituacaoAvaliacaoPrograma tipoSituacaoAval;
	protected PeriodoAvaliacao periodo;
	
	/** Variáveis utilizadas para determinar se quais filtros estão ativos para consulta*/
	protected boolean checkIes;
	protected boolean checkPrograma;
	protected boolean checkAreaAvaliacao;
	protected boolean checkAreaConhecimento;
	protected boolean checkModalidade;
	protected boolean checkTpSituacao;
	protected boolean checkTpSituacaoAval;
	
	/** Indica se o campo de consulta para o tipo da solicitação será desabilitado */
	protected boolean disabledSituacao;
	
	/** Indica se será o desbilitado a instituição de ensino da consulta */
	protected boolean disabledIes;
	
	/** Indica se será o desbilitado a área de Avaliação da consulta */
	protected boolean disabledAreaAvaliacao;
	
	/** Indica se será o combo de instituição de ensino será exibido na consulta. */
	protected boolean exibirComboIes;
	
	/** Indica o caso de uso de reconsideração. */
	protected boolean reconsiderar;
	
	protected boolean exibirBtnVoltar;
	
	/** Variáveis utilizadas como parâmetros para consulta */
	protected long idProgramaConsulta;
	protected String nmProgramaConsulta;
	protected long idIesConsulta;
	protected long idAreaAvalConsulta;
	protected long idAreaConConsulta;
	protected long idModalidadeConsulta;
	protected long idTpSituacaoConsulta;
	protected long idTpSituacaoAvalConsulta;

	protected List<AvaliacaoPrograma> listaProgramas;
	protected Map<Programa,Map<CalendarioEvento,Long>> mapaColetaCalendario;
	
	protected List<InstituicaoEnsino> instituicoesEnsino;
	public List<SelectItem> getComboIes() {
		return toSelectItens(instituicoesEnsino, "id", "nmPessoa");
	}
	
	protected void reset(){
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
		
		disabledSituacao = false;
		disabledIes = false;
		disabledAreaAvaliacao = false;
		
		listaProgramas = new ArrayList<AvaliacaoPrograma>();
		setPaginacao(new PaginacaoListagem(1));
	}
	
	protected void resetFiltrosConsulta(){
		idProgramaConsulta = 0;
		nmProgramaConsulta = "";
		idIesConsulta = 0;
		idAreaAvalConsulta = 0;
		idAreaConConsulta = 0;
		idModalidadeConsulta = 0;
		idTpSituacaoConsulta = 0;
		idTpSituacaoAvalConsulta = 0;
	}
	
	protected boolean consultarFiltros() {
		resetFiltrosConsulta();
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
		
		if (checkTpSituacaoAval){
			if (ValidatorUtil.isNotEmpty(tipoSituacaoAval))
				idTpSituacaoAvalConsulta = tipoSituacaoAval.getId();
			else
				lista.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Situação da Avaliação");
		}
		
		if (!lista.isEmpty()){
			addMensagens(lista);
			return false;
		}
		
		return true;
	}
	
	public List<SelectItem> getSituacoesAvaliacao() throws DAOException{
		List<TipoSituacaoAvaliacaoPrograma> situacoes = getGenericDao().findAll(TipoSituacaoAvaliacaoPrograma.class,"ordem","ASC");
		return toSelectItens(situacoes, "id", "descricao");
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

	public boolean isDisabledSituacao() {
		return disabledSituacao;
	}

	public void setDisabledSituacao(boolean disabledSituacao) {
		this.disabledSituacao = disabledSituacao;
	}

	public boolean isDisabledIes() {
		return disabledIes;
	}

	public void setDisabledIes(boolean disabledIes) {
		this.disabledIes = disabledIes;
	}

	public boolean isDisabledAreaAvaliacao() {
		return disabledAreaAvaliacao;
	}

	public void setDisabledAreaAvaliacao(boolean disabledAreaAvaliacao) {
		this.disabledAreaAvaliacao = disabledAreaAvaliacao;
	}

	public List<AvaliacaoPrograma> getListaProgramas() {
		return listaProgramas;
	}

	public void setListaProgramas(List<AvaliacaoPrograma> listaProgramas) {
		this.listaProgramas = listaProgramas;
	}

	public Map<Programa, Map<CalendarioEvento, Long>> getMapaColetaCalendario() {
		return mapaColetaCalendario;
	}

	public void setMapaColetaCalendario(
			Map<Programa, Map<CalendarioEvento, Long>> mapaColetaCalendario) {
		this.mapaColetaCalendario = mapaColetaCalendario;
	}

	public boolean isExibirComboIes() {
		return exibirComboIes;
	}

	public void setExibirComboIes(boolean exibirComboIes) {
		this.exibirComboIes = exibirComboIes;
	}

	public boolean isReconsiderar() {
		return reconsiderar;
	}

	public void setReconsiderar(boolean reconsiderar) {
		this.reconsiderar = reconsiderar;
	}

	public boolean isExibirBtnVoltar() {
		return exibirBtnVoltar;
	}

	public void setExibirBtnVoltar(boolean exibirBtnVoltar) {
		this.exibirBtnVoltar = exibirBtnVoltar;
	}

	public List<InstituicaoEnsino> getInstituicoesEnsino() {
		return instituicoesEnsino;
	}

	public void setInstituicoesEnsino(List<InstituicaoEnsino> instituicoesEnsino) {
		this.instituicoesEnsino = instituicoesEnsino;
	}
	
}