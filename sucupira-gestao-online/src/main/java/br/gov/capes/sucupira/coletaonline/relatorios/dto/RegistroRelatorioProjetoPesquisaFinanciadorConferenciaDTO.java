package br.gov.capes.sucupira.coletaonline.relatorios.dto;

public class RegistroRelatorioProjetoPesquisaFinanciadorConferenciaDTO extends AbstractRegistroRelatorioConferenciaDTO implements Comparable<RegistroRelatorioProjetoPesquisaFinanciadorConferenciaDTO> {

	private static final long serialVersionUID = 4166733637098770212L;

	private Long idPrograma;
	
	private String codigoPrograma;
	
	private String nomePrograma;
	
	private String areaAvaliacao;
	
	private String siglaIes;
	
	private String nomeIes;
	
	private Long idProjeto;
	
	private String nomeProjeto;
	
	private String dataInicioProjeto;
	
	private String natureza;
	
	private String situacao;
	
	private String dataSituacao;
	
	private String dataInicioLinha;

	private String linhaPesquisa;
	
	private String areaConcentracao;
	
	private String nomeFinanciador;
	
	private String naturezaFinanciador;
	
	private String tipoDocumentoFinanciador;
	
	private String numeroDocumentoFinanciador;
	
	private String financiadorEstrangeiro;
	
	private String dataInicioFinanciador;
	
	private String dataFimFinanciador;
	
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

	public Long getIdProjeto() {
		return idProjeto;
	}

	public void setIdProjeto(Long siglaIesDiscente) {
		this.idProjeto = siglaIesDiscente;
	}

	public String getNomeProjeto() {
		return nomeProjeto;
	}

	public void setNomeProjeto(String nomeIesDiscente) {
		this.nomeProjeto = nomeIesDiscente;
	}

	public String getSituacao() {
		return situacao;
	}

	public void setSituacao(String tipoDocumento) {
		this.situacao = tipoDocumento;
	}

	public String getDataSituacao() {
		return dataSituacao;
	}

	public void setDataSituacao(String numeroDocumento) {
		this.dataSituacao = numeroDocumento;
	}

	public String getLinhaPesquisa() {
		return linhaPesquisa;
	}

	public void setLinhaPesquisa(String nomeDiscente) {
		this.linhaPesquisa = nomeDiscente;
	}

	public String getDataInicioLinha() {
		return dataInicioLinha;
	}

	public void setDataInicioLinha(String genero) {
		this.dataInicioLinha = genero;
	}

	public String getAreaConcentracao() {
		return areaConcentracao;
	}

	public void setAreaConcentracao(String dataNascimento) {
		this.areaConcentracao = dataNascimento;
	}

	public void setIdPrograma(Long idPrograma) {
		this.idPrograma = idPrograma;
	}

	public String getDataInicioProjeto() {
		return dataInicioProjeto;
	}

	public void setDataInicioProjeto(String idDiscente) {
		this.dataInicioProjeto = idDiscente;
	}

	public String getNatureza() {
		return natureza;
	}

	public void setNatureza(String idPessoa) {
		this.natureza = idPessoa;
	}

	public Long getIdPrograma() {
		return idPrograma;
	}

	public String getNomeFinanciador() {
		return nomeFinanciador;
	}

	public void setNomeFinanciador(String nomeFinanciador) {
		this.nomeFinanciador = nomeFinanciador;
	}

	public String getNaturezaFinanciador() {
		return naturezaFinanciador;
	}

	public void setNaturezaFinanciador(String naturezaFinanciador) {
		this.naturezaFinanciador = naturezaFinanciador;
	}

	public String getTipoDocumentoFinanciador() {
		return tipoDocumentoFinanciador;
	}

	public void setTipoDocumentoFinanciador(String tipoDocumentoFinanciador) {
		this.tipoDocumentoFinanciador = tipoDocumentoFinanciador;
	}

	public String getNumeroDocumentoFinanciador() {
		return numeroDocumentoFinanciador;
	}

	public void setNumeroDocumentoFinanciador(String numeroDocumentoFinanciador) {
		this.numeroDocumentoFinanciador = numeroDocumentoFinanciador;
	}

	public String getFinanciadorEstrangeiro() {
		return financiadorEstrangeiro;
	}

	public void setFinanciadorEstrangeiro(String financiadorEstrangeiro) {
		this.financiadorEstrangeiro = financiadorEstrangeiro;
	}

	public String getDataInicioFinanciador() {
		return dataInicioFinanciador;
	}

	public void setDataInicioFinanciador(String dataInicioFinanciador) {
		this.dataInicioFinanciador = dataInicioFinanciador;
	}

	public String getDataFimFinanciador() {
		return dataFimFinanciador;
	}

	public void setDataFimFinanciador(String dataFimFinanciador) {
		this.dataFimFinanciador = dataFimFinanciador;
	}

	@Override
	public int compareTo(RegistroRelatorioProjetoPesquisaFinanciadorConferenciaDTO o) {
		if (o != null) {
			int cNomeIes = this.getNomeIes().compareTo(o.getNomeIes());
			if (cNomeIes != 0) {
				return cNomeIes;
			} else {
				int cNomePrograma = this.getNomePrograma().compareTo(o.getNomePrograma());
				if (cNomePrograma != 0) {
					return cNomePrograma;
				} else {
					int cNomeProjeto = this.getNomeProjeto().compareTo(o.getNomeProjeto());
					if (cNomeProjeto != 0) {
						return cNomeProjeto;
					} else {
						if (this.getNomeFinanciador() == null && o.getNomeFinanciador() == null) {
							return 0;
						} else if (this.getNomeFinanciador() != null && o.getNomeFinanciador() == null) {
							return 1;
						} else if (this.getNomeFinanciador() == null && o.getNomeFinanciador() != null) {
							return -1;
						} else {
							return this.getNomeFinanciador().compareTo(o.getNomeFinanciador());
						}
					}
				}
			}
		}
		return 0;
	}
	
}
