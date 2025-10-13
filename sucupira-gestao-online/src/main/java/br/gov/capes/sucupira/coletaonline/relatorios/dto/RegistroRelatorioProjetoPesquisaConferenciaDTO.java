package br.gov.capes.sucupira.coletaonline.relatorios.dto;

public class RegistroRelatorioProjetoPesquisaConferenciaDTO extends AbstractRegistroRelatorioConferenciaDTO implements Comparable<RegistroRelatorioProjetoPesquisaConferenciaDTO> {

	private static final long serialVersionUID = -4952288129399379547L;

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
	
	private Long quantidadeMembros;
	
	private Long quantidadeFinanciadores;
	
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

	public Long getQuantidadeMembros() {
		return quantidadeMembros;
	}

	public void setQuantidadeMembros(Long racaCor) {
		this.quantidadeMembros = racaCor;
	}

	public Long getQuantidadeFinanciadores() {
		return quantidadeFinanciadores;
	}

	public void setQuantidadeFinanciadores(Long portadorDeficiencia) {
		this.quantidadeFinanciadores = portadorDeficiencia;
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

	@Override
	public int compareTo(RegistroRelatorioProjetoPesquisaConferenciaDTO o) {
		if (o != null) {
			int cNomeIes = this.getNomeIes().compareTo(o.getNomeIes());
			if (cNomeIes != 0) {
				return cNomeIes;
			} else {
				int cNomePrograma = this.getNomePrograma().compareTo(o.getNomePrograma());
				if (cNomePrograma != 0) {
					return cNomePrograma;
				} else {
					return this.getNomeProjeto().compareTo(o.getNomeProjeto());
				}
			}
		}
		return 0;
	}
	
}
