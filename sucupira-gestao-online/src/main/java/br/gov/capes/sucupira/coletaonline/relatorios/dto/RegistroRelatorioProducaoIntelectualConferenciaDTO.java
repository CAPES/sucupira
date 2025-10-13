package br.gov.capes.sucupira.coletaonline.relatorios.dto;

public class RegistroRelatorioProducaoIntelectualConferenciaDTO extends AbstractRegistroRelatorioConferenciaDTO implements Comparable<RegistroRelatorioProducaoIntelectualConferenciaDTO> {

	private static final long serialVersionUID = -4047182013059336070L;

	private Long idPrograma;
	
	private String codigoPrograma;
	
	private String nomePrograma;
	
	private String areaAvaliacao;
	
	private String siglaIes;
	
	private String nomeIes;
	
	private Long anoProducao;
	
	private Long idProducao;
	
	private String nomeProducao;
	
	private String vinculadoTCC;
	
	private String importadoLattes;
	
	private String inconsistente;
	
	private String tipoProducao;
	
	private String subtipoProducao;
	
	private String issn;
	
	private String titulo;
	
	private String estrato;
	
	private String areaConcentracao;
	
	private String linhaPesquisa;
	
	private String projeto;
	
	private String nomeAutorPrincipal;
	
	private String categoriaAutorPrincipal;
	
	private String producaoRelevante;

	public Long getIdPrograma() {
		return idPrograma;
	}

	public void setIdPrograma(Long idPrograma) {
		this.idPrograma = idPrograma;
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

	public String getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(String areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public String getSiglaIes() {
		return siglaIes;
	}

	public void setSiglaIes(String siglaIes) {
		this.siglaIes = siglaIes;
	}

	public String getNomeIes() {
		return nomeIes;
	}

	public void setNomeIes(String nomeIes) {
		this.nomeIes = nomeIes;
	}

	public Long getAnoProducao() {
		return anoProducao;
	}

	public void setAnoProducao(Long anoProducao) {
		this.anoProducao = anoProducao;
	}

	public Long getIdProducao() {
		return idProducao;
	}

	public void setIdProducao(Long idProducao) {
		this.idProducao = idProducao;
	}

	public String getNomeProducao() {
		return nomeProducao;
	}

	public void setNomeProducao(String nomeProducao) {
		this.nomeProducao = nomeProducao;
	}

	public String getVinculadoTCC() {
		return vinculadoTCC;
	}

	public void setVinculadoTCC(String vinculadoTCC) {
		this.vinculadoTCC = vinculadoTCC;
	}

	public String getImportadoLattes() {
		return importadoLattes;
	}

	public void setImportadoLattes(String importadoLattes) {
		this.importadoLattes = importadoLattes;
	}

	public String getInconsistente() {
		return inconsistente;
	}

	public void setInconsistente(String inconsistente) {
		this.inconsistente = inconsistente;
	}

	public String getTipoProducao() {
		return tipoProducao;
	}

	public void setTipoProducao(String tipoProducao) {
		this.tipoProducao = tipoProducao;
	}

	public String getSubtipoProducao() {
		return subtipoProducao;
	}

	public void setSubtipoProducao(String subtipoProducao) {
		this.subtipoProducao = subtipoProducao;
	}

	public String getAreaConcentracao() {
		return areaConcentracao;
	}

	public void setAreaConcentracao(String areaConcentracao) {
		this.areaConcentracao = areaConcentracao;
	}

	public String getLinhaPesquisa() {
		return linhaPesquisa;
	}

	public void setLinhaPesquisa(String linhaPesquisa) {
		this.linhaPesquisa = linhaPesquisa;
	}

	public String getProjeto() {
		return projeto;
	}

	public void setProjeto(String projeto) {
		this.projeto = projeto;
	}

	public String getNomeAutorPrincipal() {
		return nomeAutorPrincipal;
	}

	public void setNomeAutorPrincipal(String nomeAutorPrincipal) {
		this.nomeAutorPrincipal = nomeAutorPrincipal;
	}

	public String getCategoriaAutorPrincipal() {
		return categoriaAutorPrincipal;
	}

	public void setCategoriaAutorPrincipal(String categoriaAutorPrincipal) {
		this.categoriaAutorPrincipal = categoriaAutorPrincipal;
	}

	public String getProducaoRelevante() {
		return producaoRelevante;
	}

	public void setProducaoRelevante(String producaoRelevante) {
		this.producaoRelevante = producaoRelevante;
	}

	@Override
	public int compareTo(RegistroRelatorioProducaoIntelectualConferenciaDTO o) {
		if (o != null) {
			int cNomeIes = this.getNomeIes().compareTo(o.getNomeIes());
			if (cNomeIes != 0) {
				return cNomeIes;
			} else {
				int cNomePrograma = this.getNomePrograma().compareTo(o.getNomePrograma());
				if (cNomePrograma != 0) {
					return cNomePrograma;
				} else {
					return this.getNomeProducao().compareTo(o.getNomeProducao());
				}
			}
		}
		return 0;
	}

	public String getIssn() {
		return issn;
	}

	public void setIssn(String issn) {
		this.issn = issn;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getEstrato() {
		return estrato;
	}

	public void setEstrato(String estrato) {
		this.estrato = estrato;
	}
	
}
