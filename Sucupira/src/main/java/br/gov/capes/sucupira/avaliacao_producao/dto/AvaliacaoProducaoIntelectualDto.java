package br.gov.capes.sucupira.avaliacao_producao.dto;

public class AvaliacaoProducaoIntelectualDto {
	
	private Long idAddProducao;
	
	private Long idPrograma;
	
	private Long idDistribuicao;
	
	private String nomeProducao;
	
	private String nomeAutor;
	
	private String nomeTipoProducao;
	
	private String nomeSubtipoProducao;
	
	private Integer ano;
	
	private Long idProducaoRelevante;
	
	private String justificativa;
	
	private Long idAnexo;
	
	
	public Long getIdAddProducao() {
		return idAddProducao;
	}
	public void setIdAddProducao(Long idAddProducao) {
		this.idAddProducao = idAddProducao;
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
	public Integer getAno() {
		return ano;
	}
	public void setAno(Integer ano) {
		this.ano = ano;
	}
	public Long getIdProducaoRelevante() {
		return idProducaoRelevante;
	}
	public void setIdProducaoRelevante(Long idProducaoRelevante) {
		this.idProducaoRelevante = idProducaoRelevante;
	}
	public String getJustificativa() {
		return justificativa;
	}
	public void setJustificativa(String justificativa) {
		this.justificativa = justificativa;
	}
	public Long getIdPrograma() {
		return idPrograma;
	}
	public void setIdPrograma(Long idPrograma) {
		this.idPrograma = idPrograma;
	}
	public Long getIdAnexo() {
		return idAnexo;
	}
	public void setIdAnexo(Long idAnexo) {
		this.idAnexo = idAnexo;
	}
	public Long getIdDistribuicao() {
		return idDistribuicao;
	}
	public void setIdDistribuicao(Long idDistribuicao) {
		this.idDistribuicao = idDistribuicao;
	}
	

}
