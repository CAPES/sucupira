package br.gov.capes.sucupira.coletaonline.relatorios.dto;

public class RegistroRelatorioProducaoIntelectualAutorConferenciaDTO extends AbstractRegistroRelatorioConferenciaDTO implements Comparable<RegistroRelatorioProducaoIntelectualAutorConferenciaDTO> {

	private static final long serialVersionUID = -276632176877601340L;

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
	
	private String areaConcentracao;
	
	private String linhaPesquisa;
	
	private String projeto;
	
	private Long idPessoaAutor;
	
	private String nomeAutor;
	
	private Long numeroOrdem;
	
	private String categoriaAutor;
	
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

	public String getProducaoRelevante() {
		return producaoRelevante;
	}

	public void setProducaoRelevante(String producaoRelevante) {
		this.producaoRelevante = producaoRelevante;
	}

	public Long getIdPessoaAutor() {
		return idPessoaAutor;
	}

	public void setIdPessoaAutor(Long idPessoaAutor) {
		this.idPessoaAutor = idPessoaAutor;
	}

	public String getNomeAutor() {
		return nomeAutor;
	}

	public void setNomeAutor(String nomeAutor) {
		this.nomeAutor = nomeAutor;
	}

	public Long getNumeroOrdem() {
		return numeroOrdem;
	}

	public void setNumeroOrdem(Long numeroOrdem) {
		this.numeroOrdem = numeroOrdem;
	}

	public String getCategoriaAutor() {
		return categoriaAutor;
	}

	public void setCategoriaAutor(String categoriaAutor) {
		this.categoriaAutor = categoriaAutor;
	}

	@Override
	public int compareTo(RegistroRelatorioProducaoIntelectualAutorConferenciaDTO o) {
		if (o != null) {
			int cNomeIes = this.getNomeIes().compareTo(o.getNomeIes());
			if (cNomeIes != 0) {
				return cNomeIes;
			} else {
				int cNomePrograma = this.getNomePrograma().compareTo(o.getNomePrograma());
				if (cNomePrograma != 0) {
					return cNomePrograma;
				} else {
					int cNomeProducao = this.getNomeProducao().compareTo(o.getNomeProducao());
					if (cNomeProducao != 0) {
						return cNomeProducao;
					} else {
						return this.getNumeroOrdem().compareTo(o.getNumeroOrdem());
					}
				}
			}
		}
		return 0;
	}
	
}
