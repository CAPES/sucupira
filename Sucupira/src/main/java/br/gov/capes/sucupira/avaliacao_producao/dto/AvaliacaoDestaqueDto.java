package br.gov.capes.sucupira.avaliacao_producao.dto;

public class AvaliacaoDestaqueDto {
	
	private Long idPrograma;
	
	private Long idArea;
	
	private Long idFicha;
	
	private Long idIndicacao;
	
	private Long idAddDiscente;
	
	private Long idAddProducao;
	
	private String nomeProducao;
	
	private String nomeAutor;
	
	private Integer ano;
	
	private String nomeTipoProducao;
	
	private String nomeSubtipoProducao;
	
	private String grauAcademicoEgresso;
	
	private Integer anoTitulacaoEgresso;

	public Long getIdPrograma() {
		return idPrograma;
	}

	public void setIdPrograma(Long idPrograma) {
		this.idPrograma = idPrograma;
	}

	public String getNomeProducao() {
		return nomeProducao;
	}

	public void setNomeProducao(String nomeProducao) {
		this.nomeProducao = nomeProducao;
	}

	public String getNomeAutor() {
		return nomeAutor;
	}

	public void setNomeAutor(String nomeAutor) {
		this.nomeAutor = nomeAutor;
	}

	public Integer getAno() {
		return ano;
	}

	public void setAno(Integer ano) {
		this.ano = ano;
	}

	public Long getIdFicha() {
		return idFicha;
	}

	public void setIdFicha(Long idFicha) {
		this.idFicha = idFicha;
	}

	public Long getIdIndicacao() {
		return idIndicacao;
	}

	public void setIdIndicacao(Long idIndicacao) {
		this.idIndicacao = idIndicacao;
	}

	public Long getIdAddDiscente() {
		return idAddDiscente;
	}

	public void setIdAddDiscente(Long idAddDiscente) {
		this.idAddDiscente = idAddDiscente;
	}

	public String getNomeTipoProducao() {
		return nomeTipoProducao;
	}

	public void setNomeTipoProducao(String nomeTipoProducao) {
		this.nomeTipoProducao = nomeTipoProducao;
	}

	public String getNomeSubtipoProducao() {
		return nomeSubtipoProducao;
	}

	public void setNomeSubtipoProducao(String nomeSubtipoProducao) {
		this.nomeSubtipoProducao = nomeSubtipoProducao;
	}

	public Long getIdAddProducao() {
		return idAddProducao;
	}

	public void setIdAddProducao(Long idAddProducao) {
		this.idAddProducao = idAddProducao;
	}

	public String getGrauAcademicoEgresso() {
		return grauAcademicoEgresso;
	}

	public void setGrauAcademicoEgresso(String grauAcademicoEgresso) {
		this.grauAcademicoEgresso = grauAcademicoEgresso;
	}

	public Integer getAnoTitulacaoEgresso() {
		return anoTitulacaoEgresso;
	}

	public void setAnoTitulacaoEgresso(Integer anoTitulacaoEgresso) {
		this.anoTitulacaoEgresso = anoTitulacaoEgresso;
	}

	public Long getIdArea() {
		return idArea;
	}

	public void setIdArea(Long idArea) {
		this.idArea = idArea;
	}
	
}
