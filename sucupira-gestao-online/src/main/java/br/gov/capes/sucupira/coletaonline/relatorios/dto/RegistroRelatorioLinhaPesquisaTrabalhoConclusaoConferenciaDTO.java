package br.gov.capes.sucupira.coletaonline.relatorios.dto;

public class RegistroRelatorioLinhaPesquisaTrabalhoConclusaoConferenciaDTO extends AbstractRegistroRelatorioConferenciaDTO implements Comparable<RegistroRelatorioLinhaPesquisaTrabalhoConclusaoConferenciaDTO> {

	private static final long serialVersionUID = 2430266436630626698L;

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
	
	private Long idTrabalhoConclusao;
	
	private String nomeTrabalhoConclusao;
	
	private Long idTipoTrabalho;
	
	private String nomeTipoTrabalho;
	
	private String dataDefesa;
	
	private String nomeDiscente;
	
	private String nomeGrauAcademico;
	
	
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
	public int compareTo(RegistroRelatorioLinhaPesquisaTrabalhoConclusaoConferenciaDTO o) {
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
						return this.getNomeTrabalhoConclusao().compareTo(o.getNomeTrabalhoConclusao());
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

	public Long getIdTrabalhoConclusao() {
		return idTrabalhoConclusao;
	}

	public void setIdTrabalhoConclusao(Long idTrabalhoConclusao) {
		this.idTrabalhoConclusao = idTrabalhoConclusao;
	}

	public String getNomeTrabalhoConclusao() {
		return nomeTrabalhoConclusao;
	}

	public void setNomeTrabalhoConclusao(String nomeTrabalhoConclusao) {
		this.nomeTrabalhoConclusao = nomeTrabalhoConclusao;
	}

	public Long getIdTipoTrabalho() {
		return idTipoTrabalho;
	}

	public void setIdTipoTrabalho(Long idTipoTrabalho) {
		this.idTipoTrabalho = idTipoTrabalho;
	}

	public String getNomeTipoTrabalho() {
		return nomeTipoTrabalho;
	}

	public void setNomeTipoTrabalho(String nomeTipoTrabalho) {
		this.nomeTipoTrabalho = nomeTipoTrabalho;
	}

	public String getDataDefesa() {
		return dataDefesa;
	}

	public void setDataDefesa(String dataDefesa) {
		this.dataDefesa = dataDefesa;
	}

	public String getNomeDiscente() {
		return nomeDiscente;
	}

	public void setNomeDiscente(String nomeDiscente) {
		this.nomeDiscente = nomeDiscente;
	}

	public String getNomeGrauAcademico() {
		return nomeGrauAcademico;
	}

	public void setNomeGrauAcademico(String nomeGrauAcademico) {
		this.nomeGrauAcademico = nomeGrauAcademico;
	}

	public String getDataFimLinha() {
		return dataFimLinha;
	}

	public void setDataFimLinha(String dataFimLinha) {
		this.dataFimLinha = dataFimLinha;
	}
	
}
