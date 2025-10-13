package br.gov.capes.sucupira.classificacao_producao.dto;

public class FichaDestaquePreenchidaDto {
	
	private long idFichaDestaquePreenchida;
	
	private long idIndicacao;
	
	private boolean selecionado;
	
	private String nomeProducaoEgresso;
	
	private String nomeDocente;
	
	private String nomeAutorPrincipal;
	
	private String sgIes;
	
	private String nomePrograma;
	
	private String codigoPrograma;
	
	private long idSituacaoFicha;
	
	private String situacaoFicha;
	
	private long idPessoaConsultor;
	
	private String responsavelPreenchimento;
	
	private boolean isEventoEgresso;
	
	private long idEvento;
	
	private long idArea;
	
	private boolean exibeBotaoSelecionar;
	
	private boolean exibeBotaoRelatorio;
	
	private boolean exibeCheckBox;
	
	private boolean desabilitaBotaoSelecionar;
	
	private String txJustificativa;
	
	private long idTipoProducao;
	
	private String modalidadePrograma;
	
	private String nomeArea;

	public long getIdFichaDestaquePreenchida() {
		return idFichaDestaquePreenchida;
	}

	public void setIdFichaDestaquePreenchida(long idFichaDestaquePreenchida) {
		this.idFichaDestaquePreenchida = idFichaDestaquePreenchida;
	}

	public boolean isSelecionado() {
		return selecionado;
	}

	public void setSelecionado(boolean selecionado) {
		this.selecionado = selecionado;
	}

	public String getNomeProducaoEgresso() {
		return nomeProducaoEgresso;
	}

	public void setNomeProducaoEgresso(String nomeProducaoEgresso) {
		this.nomeProducaoEgresso = nomeProducaoEgresso;
	}

	public String getNomeDocente() {
		return nomeDocente;
	}

	public void setNomeDocente(String nomeDocente) {
		this.nomeDocente = nomeDocente;
	}

	public String getNomeAutorPrincipal() {
		return nomeAutorPrincipal;
	}

	public void setNomeAutorPrincipal(String nomeAutorPrincipal) {
		this.nomeAutorPrincipal = nomeAutorPrincipal;
	}

	public String getSgIes() {
		return sgIes;
	}

	public void setSgIes(String sgIes) {
		this.sgIes = sgIes;
	}

	public String getNomeCodigoPrograma() {
		return nomePrograma + " (" + codigoPrograma + ")";
	}

	public String getSituacaoFicha() {
		return situacaoFicha;
	}

	public void setSituacaoFicha(String situacaoFicha) {
		this.situacaoFicha = situacaoFicha;
	}

	public String getResponsavelPreenchimento() {
		return responsavelPreenchimento;
	}

	public void setResponsavelPreenchimento(String responsavelPreenchimento) {
		this.responsavelPreenchimento = responsavelPreenchimento;
	}

	public long getIdIndicacao() {
		return idIndicacao;
	}

	public void setIdIndicacao(long idIndicacao) {
		this.idIndicacao = idIndicacao;
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}

	public String getCodigoPrograma() {
		return codigoPrograma;
	}

	public void setCodigoPrograma(String codigoPrograma) {
		this.codigoPrograma = codigoPrograma;
	}

	public boolean isEventoEgresso() {
		return isEventoEgresso;
	}

	public void setEventoEgresso(boolean isEventoEgresso) {
		this.isEventoEgresso = isEventoEgresso;
	}

	public long getIdEvento() {
		return idEvento;
	}

	public void setIdEvento(long idEvento) {
		this.idEvento = idEvento;
	}

	public long getIdArea() {
		return idArea;
	}

	public void setIdArea(long idArea) {
		this.idArea = idArea;
	}

	public boolean isExibeBotaoSelecionar() {
		return exibeBotaoSelecionar;
	}

	public void setExibeBotaoSelecionar(boolean exibeBotaoSelecionar) {
		this.exibeBotaoSelecionar = exibeBotaoSelecionar;
	}

	public boolean isExibeBotaoRelatorio() {
		return exibeBotaoRelatorio;
	}

	public void setExibeBotaoRelatorio(boolean exibeBotaoRelatorio) {
		this.exibeBotaoRelatorio = exibeBotaoRelatorio;
	}

	public boolean isExibeCheckBox() {
		return exibeCheckBox;
	}

	public void setExibeCheckBox(boolean exibeCheckBox) {
		this.exibeCheckBox = exibeCheckBox;
	}

	public long getIdSituacaoFicha() {
		return idSituacaoFicha;
	}

	public void setIdSituacaoFicha(long idSituacaoFicha) {
		this.idSituacaoFicha = idSituacaoFicha;
	}

	public long getIdPessoaConsultor() {
		return idPessoaConsultor;
	}

	public void setIdPessoaConsultor(long idPessoaConsultor) {
		this.idPessoaConsultor = idPessoaConsultor;
	}

	public boolean isDesabilitaBotaoSelecionar() {
		return desabilitaBotaoSelecionar;
	}

	public void setDesabilitaBotaoSelecionar(boolean desabilitaBotaoSelecionar) {
		this.desabilitaBotaoSelecionar = desabilitaBotaoSelecionar;
	}

	public String getTxJustificativa() {
		return txJustificativa;
	}

	public void setTxJustificativa(String txJustificativa) {
		this.txJustificativa = txJustificativa;
	}

	public long getIdTipoProducao() {
		return idTipoProducao;
	}
	
	public void setIdTipoProducao(long idTipoProducao) {
		this.idTipoProducao = idTipoProducao;
	}

	public String getModalidadePrograma() {
		return modalidadePrograma;
	}

	public void setModalidadePrograma(String modalidadePrograma) {
		this.modalidadePrograma = modalidadePrograma;
	}

	public String getNomeArea() {
		return nomeArea;
	}

	public void setNomeArea(String nomeArea) {
		this.nomeArea = nomeArea;
	}
}
