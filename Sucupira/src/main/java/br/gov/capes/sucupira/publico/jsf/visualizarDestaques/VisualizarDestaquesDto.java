package br.gov.capes.sucupira.publico.jsf.visualizarDestaques;

public class VisualizarDestaquesDto {
	
	private Long idAddProducao;
	private String nomeProducao;
	private String nomeAutor;
	private String nomeTipoProducao;
	private String nomeSubtipoProducao;			
	private Integer ano;
	private Integer idProducaoRelevante;
	private String justificativa;
	private Integer idAnexo;
	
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
	
	public Integer getIdProducaoRelevante() {
		return idProducaoRelevante;
	}
	
	public void setIdProducaoRelevante(Integer idProducaoRelevante) {
		this.idProducaoRelevante = idProducaoRelevante;
	}

	public String getJustificativa() {
		return justificativa;
	}

	public void setJustificativa(String justificativa) {
		this.justificativa = justificativa;
	}

	public Integer getIdAnexo() {
		return idAnexo;
	}

	public void setIdAnexo(Integer idAnexo) {
		this.idAnexo = idAnexo;
	}

	public boolean isAnexo() {
		return this.idAnexo > 0;
	}

}
