package br.gov.capes.sucupira.minter_dinter.dto;

import java.io.Serializable;

import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;

public class RegistroRelatorioSolicitacaoMinterDinterTFSDto implements Serializable {

	private static final long serialVersionUID = 9078531528130284193L;
	
	private String tipoSolicitacao;
	
	private Long numeroSolicitacao;
	
	private Long anoSolicitacao;
	
	private String codigoPrograma;
	
	private String nomePrograma;
	
	private String siglaIESPromotora;
	
	private String nomeIESPromotora;
	
	private String siglaIESReceptora;
	
	private String nomeIESReceptora;
	
	private String areaAvaliacao;
	
	private String modalidade;
	
	private String nivel;
	
	private String tipoProjeto;
	
	private String dataInicioTurma;
	
	private Integer codigoStatusSolicitacao;
	
	private String dataSolicitacao;
	
	private String dataHomologacaoProReitor;
	
	private String dataHomologacaoCapes;

	public String getTipoSolicitacao() {
		return tipoSolicitacao;
	}

	public void setTipoSolicitacao(String tipoSolicitacao) {
		this.tipoSolicitacao = tipoSolicitacao;
	}

	public Long getNumeroSolicitacao() {
		return numeroSolicitacao;
	}

	public void setNumeroSolicitacao(Long numeroSolicitacao) {
		this.numeroSolicitacao = numeroSolicitacao;
	}

	public Long getAnoSolicitacao() {
		return anoSolicitacao;
	}

	public void setAnoSolicitacao(Long anoSolicitacao) {
		this.anoSolicitacao = anoSolicitacao;
	}

	public String getCodigoPrograma() {
		return codigoPrograma;
	}

	public void setCodigoPrograma(String codigoPrograma) {
		this.codigoPrograma = codigoPrograma;
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}

	public String getSiglaIESPromotora() {
		return siglaIESPromotora;
	}

	public void setSiglaIESPromotora(String siglaIESPromotora) {
		this.siglaIESPromotora = siglaIESPromotora;
	}

	public String getNomeIESPromotora() {
		return nomeIESPromotora;
	}

	public void setNomeIESPromotora(String nomeIESPromotora) {
		this.nomeIESPromotora = nomeIESPromotora;
	}

	public String getSiglaIESReceptora() {
		return siglaIESReceptora;
	}

	public void setSiglaIESReceptora(String siglaIESReceptora) {
		this.siglaIESReceptora = siglaIESReceptora;
	}

	public String getNomeIESReceptora() {
		return nomeIESReceptora;
	}

	public void setNomeIESReceptora(String nomeIESReceptora) {
		this.nomeIESReceptora = nomeIESReceptora;
	}

	public String getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(String areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public String getModalidade() {
		return modalidade;
	}

	public void setModalidade(String modalidade) {
		this.modalidade = modalidade;
	}

	public String getNivel() {
		return nivel;
	}

	public void setNivel(String nivel) {
		this.nivel = nivel;
	}

	public String getTipoProjeto() {
		return tipoProjeto;
	}

	public void setTipoProjeto(String tipoProjeto) {
		this.tipoProjeto = tipoProjeto;
	}

	public String getDataInicioTurma() {
		return dataInicioTurma;
	}

	public void setDataInicioTurma(String dataInicioTurma) {
		this.dataInicioTurma = dataInicioTurma;
	}

	public Integer getCodigoStatusSolicitacao() {
		return codigoStatusSolicitacao;
	}
	
	public String getStatusSolicitacao() {
		if (getCodigoStatusSolicitacao() != null) {
			return StatusSolicitacao.getDescricao(getCodigoStatusSolicitacao());
		} else {
			return null;
		}
	}

	public void setCodigoStatusSolicitacao(Integer codigoStatusSolicitacao) {
		this.codigoStatusSolicitacao = codigoStatusSolicitacao;
	}

	public String getDataSolicitacao() {
		return dataSolicitacao;
	}

	public void setDataSolicitacao(String dataSolicitacao) {
		this.dataSolicitacao = dataSolicitacao;
	}

	public String getDataHomologacaoProReitor() {
		return dataHomologacaoProReitor;
	}

	public void setDataHomologacaoProReitor(String dataHomologacaoProReitor) {
		this.dataHomologacaoProReitor = dataHomologacaoProReitor;
	}

	public String getDataHomologacaoCapes() {
		return dataHomologacaoCapes;
	}

	public void setDataHomologacaoCapes(String dataHomologacaoCapes) {
		this.dataHomologacaoCapes = dataHomologacaoCapes;
	}
	
	public static String[] getCabecalhoRelatorio() {
		return new String[] {
				"Tipo de Solicitação", 
				"Número da Solicitação", 
				"Ano da solicitação",
				"Código do Programa", 
				"Nome do Programa", 
				"Sigla da IES Promotora", 
				"Nome da IES Promotora", 
				"Sigla da IES Receptora", 
				"Nome da IES Receptora", 
				"Área de Avaliação",
				"Modalidade", 
				"Nível", 
				"Tipo de Projeto", 
				"Data de início da turma", 
				"Situação", 
				"Data da Solicitação",
				"Data da Homologação do Pró-Reitor", 
				"Data da Homologação da CAPES"};
	}

	public String[] getLinhaParaRelatorio() {
		return new String[] { 
				getTipoSolicitacao(), 
				getNumeroSolicitacao().toString(),
				getAnoSolicitacao().toString(), 
				getCodigoPrograma(),
				getNomePrograma(), 
				getSiglaIESPromotora(),
				getNomeIESPromotora(),
				getSiglaIESReceptora(),
				getNomeIESReceptora(), 
				getAreaAvaliacao(),
				getModalidade(), 
				getNivel(),
				getTipoProjeto(),
				getDataInicioTurma(),
				getStatusSolicitacao(),
				getDataSolicitacao(),
				getDataHomologacaoProReitor(),
				getDataHomologacaoCapes()};
	}
	
}
