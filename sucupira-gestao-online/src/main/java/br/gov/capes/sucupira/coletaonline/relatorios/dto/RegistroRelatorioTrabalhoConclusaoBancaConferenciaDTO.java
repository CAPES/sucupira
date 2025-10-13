package br.gov.capes.sucupira.coletaonline.relatorios.dto;

public class RegistroRelatorioTrabalhoConclusaoBancaConferenciaDTO extends AbstractRegistroRelatorioConferenciaDTO implements Comparable<RegistroRelatorioTrabalhoConclusaoBancaConferenciaDTO> {

	private static final long serialVersionUID = -1547584781342138325L;

	private Long idPrograma;
	
	private String codigoPrograma;
	
	private String nomePrograma;
	
	private String areaAvaliacao;
	
	private String siglaIes;
	
	private String nomeIes;
	
	private Long idTrabalhoConclusao;
	
	private String nomeTrabalhoConclusao;
	
	private String areaConcentracao;
	
	private String linhaPesquisa;
	
	private String nomeProjeto;
	
	private Long idPessoaAutor;
	
	private String nomeAutor;
	
	private String siglaIesAutor;
	
	private String nomeIesAutor;
	
	private String tipoTrabalhoConclusao;
	
	private String dataDefesa;
	
	private String orientadorParticipouBanca;
	
	private Long idPessoaOrientador;
	
	private String nomeOrientador;
	
	private String paisOrientador;
	
	private String orientadorPrincipal;
	
	private String tipoOrientador;
	
	private String categoriaOrientadorDocente;
	
	private String inicioOrientacao;
	
	private String fimOrientacao;
	
	private Long idPessoaBanca;
	
	private String nomePessoaBanca;
	
	private String tipoIdentificadorPessoaBanca;
	
	private String identificadorPessoaBanca;
	
	private String paisPessoaBanca;
	
	private String papelPessoaBanca;
	
	private String categoriaPessoaBanca;
	
	private String siglaIesPessoaBanca;
	
	private String nomeIesPessoaBanca;

	private Long quantidadeFinanciadores;
	
	private String consistente;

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

	public String getNomeProjeto() {
		return nomeProjeto;
	}

	public void setNomeProjeto(String nomeProjeto) {
		this.nomeProjeto = nomeProjeto;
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

	public String getTipoTrabalhoConclusao() {
		return tipoTrabalhoConclusao;
	}

	public void setTipoTrabalhoConclusao(String tipoTrabalhoConclusao) {
		this.tipoTrabalhoConclusao = tipoTrabalhoConclusao;
	}

	public String getDataDefesa() {
		return dataDefesa;
	}

	public void setDataDefesa(String dataDefesa) {
		this.dataDefesa = dataDefesa;
	}

	public String getOrientadorParticipouBanca() {
		return orientadorParticipouBanca;
	}

	public void setOrientadorParticipouBanca(String orientadorParticipouBanca) {
		this.orientadorParticipouBanca = orientadorParticipouBanca;
	}

	public Long getIdPessoaOrientador() {
		return idPessoaOrientador;
	}

	public void setIdPessoaOrientador(Long idPessoaOrientador) {
		this.idPessoaOrientador = idPessoaOrientador;
	}

	public String getNomeOrientador() {
		return nomeOrientador;
	}

	public void setNomeOrientador(String nomeOrientador) {
		this.nomeOrientador = nomeOrientador;
	}

	public String getPaisOrientador() {
		return paisOrientador;
	}

	public void setPaisOrientador(String paisOrientador) {
		this.paisOrientador = paisOrientador;
	}

	public String getOrientadorPrincipal() {
		return orientadorPrincipal;
	}

	public void setOrientadorPrincipal(String orientadorPrincipal) {
		this.orientadorPrincipal = orientadorPrincipal;
	}

	public String getTipoOrientador() {
		return tipoOrientador;
	}

	public void setTipoOrientador(String tipoOrientador) {
		this.tipoOrientador = tipoOrientador;
	}

	public String getCategoriaOrientadorDocente() {
		return categoriaOrientadorDocente;
	}

	public void setCategoriaOrientadorDocente(String categoriaOrientadorDocente) {
		this.categoriaOrientadorDocente = categoriaOrientadorDocente;
	}

	public String getInicioOrientacao() {
		return inicioOrientacao;
	}

	public void setInicioOrientacao(String inicioOrientacao) {
		this.inicioOrientacao = inicioOrientacao;
	}

	public String getFimOrientacao() {
		return fimOrientacao;
	}

	public void setFimOrientacao(String fimOrientacao) {
		this.fimOrientacao = fimOrientacao;
	}

	public Long getQuantidadeFinanciadores() {
		return quantidadeFinanciadores;
	}

	public void setQuantidadeFinanciadores(Long quantidadeFinanciadores) {
		this.quantidadeFinanciadores = quantidadeFinanciadores;
	}

	public Long getIdPessoaBanca() {
		return idPessoaBanca;
	}

	public void setIdPessoaBanca(Long idPessoaBanca) {
		this.idPessoaBanca = idPessoaBanca;
	}

	public String getNomePessoaBanca() {
		return nomePessoaBanca;
	}

	public void setNomePessoaBanca(String nomePessoaBanca) {
		this.nomePessoaBanca = nomePessoaBanca;
	}

	public String getTipoIdentificadorPessoaBanca() {
		return tipoIdentificadorPessoaBanca;
	}

	public void setTipoIdentificadorPessoaBanca(String tipoIdentificadorPessoaBanca) {
		this.tipoIdentificadorPessoaBanca = tipoIdentificadorPessoaBanca;
	}

	public String getIdentificadorPessoaBanca() {
		return identificadorPessoaBanca;
	}

	public void setIdentificadorPessoaBanca(String identificadorPessoaBanca) {
		this.identificadorPessoaBanca = identificadorPessoaBanca;
	}

	public String getPaisPessoaBanca() {
		return paisPessoaBanca;
	}

	public void setPaisPessoaBanca(String paisPessoaBanca) {
		this.paisPessoaBanca = paisPessoaBanca;
	}

	public String getPapelPessoaBanca() {
		return papelPessoaBanca;
	}

	public void setPapelPessoaBanca(String papelPessoaBanca) {
		this.papelPessoaBanca = papelPessoaBanca;
	}

	public String getCategoriaPessoaBanca() {
		return categoriaPessoaBanca;
	}

	public void setCategoriaPessoaBanca(String categoriaPessoaBanca) {
		this.categoriaPessoaBanca = categoriaPessoaBanca;
	}

	public String getSiglaIesPessoaBanca() {
		return siglaIesPessoaBanca;
	}

	public void setSiglaIesPessoaBanca(String siglaIesPessoaBanca) {
		this.siglaIesPessoaBanca = siglaIesPessoaBanca;
	}

	public String getNomeIesPessoaBanca() {
		return nomeIesPessoaBanca;
	}

	public void setNomeIesPessoaBanca(String nomeIesPessoaBanca) {
		this.nomeIesPessoaBanca = nomeIesPessoaBanca;
	}

	public String getConsistente() {
		return consistente;
	}

	public void setConsistente(String consistente) {
		this.consistente = consistente;
	}

	public String getSiglaIesAutor() {
		return siglaIesAutor;
	}

	public void setSiglaIesAutor(String siglaIesAutor) {
		this.siglaIesAutor = siglaIesAutor;
	}

	public String getNomeIesAutor() {
		return nomeIesAutor;
	}

	public void setNomeIesAutor(String nomeIesAutor) {
		this.nomeIesAutor = nomeIesAutor;
	}

	@Override
	public int compareTo(RegistroRelatorioTrabalhoConclusaoBancaConferenciaDTO o) {
		if (o != null) {
			int cNomeIes = this.getNomeIes().compareTo(o.getNomeIes());
			if (cNomeIes != 0) {
				return cNomeIes;
			} else {
				int cNomePrograma = this.getNomePrograma().compareTo(o.getNomePrograma());
				if (cNomePrograma != 0) {
					return cNomePrograma;
				} else {
					int cNomeAutor = this.getNomeAutor().compareTo(o.getNomeAutor());;
					if (cNomeAutor != 0) {
						return cNomeAutor;
					} else {
						return this.getNomePessoaBanca().compareTo(o.getNomePessoaBanca());
					}
				}
			}
		}
		return 0;
	}
	
}
