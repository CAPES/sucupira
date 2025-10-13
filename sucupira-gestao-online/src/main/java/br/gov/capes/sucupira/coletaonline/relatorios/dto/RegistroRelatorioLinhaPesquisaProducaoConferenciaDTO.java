package br.gov.capes.sucupira.coletaonline.relatorios.dto;

public class RegistroRelatorioLinhaPesquisaProducaoConferenciaDTO extends AbstractRegistroRelatorioConferenciaDTO implements Comparable<RegistroRelatorioLinhaPesquisaProducaoConferenciaDTO> {

	private static final long serialVersionUID = 3981262389726205703L;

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
	
	private Long idProducao;
	
	private String nomeProducao;
	
	private Long idTipoProducao;
	
	private String nomeTipoProducao;
	
	private Long idSubtipoProducao;
	
	private String nomeSubtipoProducao;
	
	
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
	public int compareTo(RegistroRelatorioLinhaPesquisaProducaoConferenciaDTO o) {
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
						return this.getNomeProducao().compareTo(o.getNomeProducao());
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

	public String getNomeAreaConcentracao() {
		return nomeAreaConcentracao;
	}

	public void setNomeAreaConcentracao(String nomeAreaConcentracao) {
		this.nomeAreaConcentracao = nomeAreaConcentracao;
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

	public Long getIdTipoProducao() {
		return idTipoProducao;
	}

	public void setIdTipoProducao(Long idTipoProducao) {
		this.idTipoProducao = idTipoProducao;
	}

	public String getNomeTipoProducao() {
		return nomeTipoProducao;
	}

	public void setNomeTipoProducao(String nomeTipoProducao) {
		this.nomeTipoProducao = nomeTipoProducao;
	}

	public Long getIdSubtipoProducao() {
		return idSubtipoProducao;
	}

	public void setIdSubtipoProducao(Long idSubtipoProducao) {
		this.idSubtipoProducao = idSubtipoProducao;
	}

	public String getNomeSubtipoProducao() {
		return nomeSubtipoProducao;
	}

	public void setNomeSubtipoProducao(String nomeSubtipoProducao) {
		this.nomeSubtipoProducao = nomeSubtipoProducao;
	}

	public String getDataFimLinha() {
		return dataFimLinha;
	}

	public void setDataFimLinha(String dataFimLinha) {
		this.dataFimLinha = dataFimLinha;
	}
	
}
