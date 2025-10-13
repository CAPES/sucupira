package br.gov.capes.sucupira.coletaonline.relatorios.dto;

public class RegistroRelatorioTurmaConferenciaDTO extends AbstractRegistroRelatorioConferenciaDTO implements Comparable<RegistroRelatorioTurmaConferenciaDTO> {

	private static final long serialVersionUID = 7261644309185382094L;

	private Long idPrograma;
	
	private String codigoPrograma;
	
	private String nomePrograma;
	
	private String areaAvaliacao;
	
	private String siglaIes;
	
	private String nomeIes;
	
	private Long idTurma;
	
	private String nomeTurma;
	
	private String periodoAno;
	
	private Long idDisciplina;
	
	private String nomeDisciplina;
	
	private String quantidadeCreditos;
	
	private String cargaHorariaTotal;
	
	private String codigoCurso;
	
	private String nomeCurso;
	
	private String nivelCurso;
	
	private Long idPessoaResponsavel;
	
	private String nomePessoaResponsavel;
	
	private String tipoResponsavel;
	
	private String indicadorResponsavel;
	
	private String cargaHorariaDocente;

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

	public Long getIdTurma() {
		return idTurma;
	}

	public void setIdTurma(Long idTurma) {
		this.idTurma = idTurma;
	}

	public String getNomeTurma() {
		return nomeTurma;
	}

	public void setNomeTurma(String nomeTurma) {
		this.nomeTurma = nomeTurma;
	}

	public String getPeriodoAno() {
		return periodoAno;
	}

	public void setPeriodoAno(String periodoAno) {
		this.periodoAno = periodoAno;
	}

	public Long getIdDisciplina() {
		return idDisciplina;
	}

	public void setIdDisciplina(Long idDisciplina) {
		this.idDisciplina = idDisciplina;
	}

	public String getNomeDisciplina() {
		return nomeDisciplina;
	}

	public void setNomeDisciplina(String nomeDisciplina) {
		this.nomeDisciplina = nomeDisciplina;
	}

	public String getQuantidadeCreditos() {
		return quantidadeCreditos;
	}

	public void setQuantidadeCreditos(String quantidadeCreditos) {
		this.quantidadeCreditos = quantidadeCreditos;
	}

	public String getCargaHorariaTotal() {
		return cargaHorariaTotal;
	}

	public void setCargaHorariaTotal(String cargaHorariaTotal) {
		this.cargaHorariaTotal = cargaHorariaTotal;
	}

	public String getCodigoCurso() {
		return codigoCurso;
	}

	public void setCodigoCurso(String codigoCurso) {
		this.codigoCurso = codigoCurso;
	}

	public String getNomeCurso() {
		return nomeCurso;
	}

	public void setNomeCurso(String nomeCurso) {
		this.nomeCurso = nomeCurso;
	}

	public String getNivelCurso() {
		return nivelCurso;
	}

	public void setNivelCurso(String nivelCurso) {
		this.nivelCurso = nivelCurso;
	}

	public Long getIdPessoaResponsavel() {
		return idPessoaResponsavel;
	}

	public void setIdPessoaResponsavel(Long idPessoaResponsavel) {
		this.idPessoaResponsavel = idPessoaResponsavel;
	}

	public String getNomePessoaResponsavel() {
		return nomePessoaResponsavel;
	}

	public void setNomePessoaResponsavel(String nomePessoaResponsavel) {
		this.nomePessoaResponsavel = nomePessoaResponsavel;
	}

	public String getTipoResponsavel() {
		return tipoResponsavel;
	}

	public void setTipoResponsavel(String tipoResponsavel) {
		this.tipoResponsavel = tipoResponsavel;
	}

	public String getIndicadorResponsavel() {
		return indicadorResponsavel;
	}

	public void setIndicadorResponsavel(String indicadorResponsavel) {
		this.indicadorResponsavel = indicadorResponsavel;
	}

	public String getCargaHorariaDocente() {
		return cargaHorariaDocente;
	}

	public void setCargaHorariaDocente(String cargaHorariaDocente) {
		this.cargaHorariaDocente = cargaHorariaDocente;
	}

	@Override
	public int compareTo(RegistroRelatorioTurmaConferenciaDTO o) {
		if (o != null) {
			int cNomeIes = this.getNomeIes().compareTo(o.getNomeIes());
			if (cNomeIes != 0) {
				return cNomeIes;
			} else {
				int cNomePrograma = this.getNomePrograma().compareTo(o.getNomePrograma());
				if (cNomePrograma != 0) {
					return cNomePrograma;
				} else {
					int cGrauAcademido = this.getNivelCurso().compareTo(o.getNivelCurso());
					if (cGrauAcademido != 0) {
						return cGrauAcademido;
					} else {
						if (this.getNomeTurma() == null && o.getNomeTurma() == null) {
							return 0;
						} else if (this.getNomeTurma() != null && o.getNomeTurma() == null) {
							return 1;
						} else if (this.getNomeTurma() == null && o.getNomeTurma() != null) {
							return -1;
						} else {
							return this.getNomeTurma().compareTo(o.getNomeTurma());
						}
					}
				}
			}
		}
		return 0;
	}
	
}
