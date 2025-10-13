package br.gov.capes.sucupira.coletaonline.relatorios.dto;

public class RegistroRelatorioProjetoPesquisaMembroConferenciaDTO extends AbstractRegistroRelatorioConferenciaDTO implements Comparable<RegistroRelatorioProjetoPesquisaMembroConferenciaDTO> {

	private static final long serialVersionUID = 5028938715945126747L;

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
	
	private Long idPessoaMembro;
	
	private String nomeMembro;
	
	private String categoriaMembro;
	
	private String membroResposavel;
	
	private String dataInicioMembro;
	
	private String dataFimMembro;
	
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

	public String getNomeMembro() {
		return nomeMembro;
	}

	public void setNomeMembro(String nomeMembro) {
		this.nomeMembro = nomeMembro;
	}

	public String getCategoriaMembro() {
		return categoriaMembro;
	}

	public void setCategoriaMembro(String categoriaMembro) {
		this.categoriaMembro = categoriaMembro;
	}

	public String getMembroResposavel() {
		return membroResposavel;
	}

	public void setMembroResposavel(String membroResposavel) {
		this.membroResposavel = membroResposavel;
	}

	public String getDataInicioMembro() {
		return dataInicioMembro;
	}

	public void setDataInicioMembro(String dataInicioMembro) {
		this.dataInicioMembro = dataInicioMembro;
	}

	public String getDataFimMembro() {
		return dataFimMembro;
	}

	public void setDataFimMembro(String dataFimMembro) {
		this.dataFimMembro = dataFimMembro;
	}

	public Long getIdPessoaMembro() {
		return idPessoaMembro;
	}

	public void setIdPessoaMembro(Long idPessoaMembro) {
		this.idPessoaMembro = idPessoaMembro;
	}

	@Override
	public int compareTo(RegistroRelatorioProjetoPesquisaMembroConferenciaDTO o) {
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
						if (this.getNomeMembro() == null && o.getNomeMembro() == null) {
							return 0;
						} else if (this.getNomeMembro() != null && o.getNomeMembro() == null) {
							return 1;
						} else if (this.getNomeMembro() == null && o.getNomeMembro() != null) {
							return -1;
						} else {
							return this.getNomeMembro().compareTo(o.getNomeMembro());
						}
					}
				}
			}
		}
		return 0;
	}
	
}
