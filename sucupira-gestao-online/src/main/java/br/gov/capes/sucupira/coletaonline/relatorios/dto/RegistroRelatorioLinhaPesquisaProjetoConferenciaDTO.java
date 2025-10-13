package br.gov.capes.sucupira.coletaonline.relatorios.dto;

public class RegistroRelatorioLinhaPesquisaProjetoConferenciaDTO extends AbstractRegistroRelatorioConferenciaDTO implements Comparable<RegistroRelatorioLinhaPesquisaProjetoConferenciaDTO> {

	private static final long serialVersionUID = -5318025661359617878L;

	private Long idPrograma;
	
	private String codigoPrograma;
	
	private String nomePrograma;
	
	private String areaAvaliacao;
	
	private String siglaIes;
	
	private String nomeIes;
	
	private Long idLinhaPesquisa;
	
	private String nomeLinhaPesquisa;
	
	private Long idAreaConcentracao;
	
	private String nomeAreaConcentracao;
	
	private String dataInicioLinha;
	
	private String dataFimLinha;
	
	private Long idProjetoPesquisa;
	
	private String nomeProjeto;
	
	private String dataInicioProjeto;
	
	private String naturezaProjeto;
	
	private String situacao;
	
	private String dataSituacao;
	
	private String dataInicioProjetoLinha;
	
	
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

	@Override
	public int compareTo(RegistroRelatorioLinhaPesquisaProjetoConferenciaDTO o) {
		if (o != null) {
			int cNomeIes = this.getNomeIes().compareTo(o.getNomeIes());
			if (cNomeIes != 0) {
				return cNomeIes;
			} else {
				int cNomePrograma = this.getNomePrograma().compareTo(o.getNomePrograma());
				if (cNomePrograma != 0) {
					return cNomePrograma;
				} else {
					int cNomeLinhaPesquisa = this.getNomeLinhaPesquisa().compareTo(o.getNomeLinhaPesquisa());
					if (cNomeLinhaPesquisa != 0) {
						return cNomeLinhaPesquisa;
					} else {
						return this.getNomeProjeto().compareTo(o.getNomeProjeto());
					}
				}
			}
		}
		return 0;
	}

	public Long getIdLinhaPesquisa() {
		return idLinhaPesquisa;
	}

	public void setIdLinhaPesquisa(Long idLinhaPesquisa) {
		this.idLinhaPesquisa = idLinhaPesquisa;
	}

	public String getNomeLinhaPesquisa() {
		return nomeLinhaPesquisa;
	}

	public void setNomeLinhaPesquisa(String nomeLinhaPesquisa) {
		this.nomeLinhaPesquisa = nomeLinhaPesquisa;
	}

	public Long getIdAreaConcentracao() {
		return idAreaConcentracao;
	}

	public void setIdAreaConcentracao(Long idAreaConcentracao) {
		this.idAreaConcentracao = idAreaConcentracao;
	}

	public String getDataInicioLinha() {
		return dataInicioLinha;
	}

	public void setDataInicioLinha(String dataInicioLinha) {
		this.dataInicioLinha = dataInicioLinha;
	}

	public Long getIdProjetoPesquisa() {
		return idProjetoPesquisa;
	}

	public void setIdProjetoPesquisa(Long idProjetoPesquisa) {
		this.idProjetoPesquisa = idProjetoPesquisa;
	}

	public String getNomeProjeto() {
		return nomeProjeto;
	}

	public void setNomeProjeto(String nomeProjeto) {
		this.nomeProjeto = nomeProjeto;
	}

	public String getDataInicioProjeto() {
		return dataInicioProjeto;
	}

	public void setDataInicioProjeto(String dataInicioProjeto) {
		this.dataInicioProjeto = dataInicioProjeto;
	}

	public String getNaturezaProjeto() {
		return naturezaProjeto;
	}

	public void setNaturezaProjeto(String naturezaProjeto) {
		this.naturezaProjeto = naturezaProjeto;
	}

	public String getSituacao() {
		return situacao;
	}

	public void setSituacao(String situacao) {
		this.situacao = situacao;
	}

	public String getDataSituacao() {
		return dataSituacao;
	}

	public void setDataSituacao(String dataSituacao) {
		this.dataSituacao = dataSituacao;
	}

	public String getDataInicioProjetoLinha() {
		return dataInicioProjetoLinha;
	}

	public void setDataInicioProjetoLinha(String dataInicioProjetoLinha) {
		this.dataInicioProjetoLinha = dataInicioProjetoLinha;
	}

	public String getNomeAreaConcentracao() {
		return nomeAreaConcentracao;
	}

	public void setNomeAreaConcentracao(String nomeAreaConcentracao) {
		this.nomeAreaConcentracao = nomeAreaConcentracao;
	}

	public String getDataFimLinha() {
		return dataFimLinha;
	}

	public void setDataFimLinha(String dataFimLinha) {
		this.dataFimLinha = dataFimLinha;
	}
	
}
