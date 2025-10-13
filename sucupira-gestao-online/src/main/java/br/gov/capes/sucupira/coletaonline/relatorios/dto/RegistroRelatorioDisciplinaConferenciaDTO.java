package br.gov.capes.sucupira.coletaonline.relatorios.dto;

public class RegistroRelatorioDisciplinaConferenciaDTO extends AbstractRegistroRelatorioConferenciaDTO implements Comparable<RegistroRelatorioDisciplinaConferenciaDTO> {

	private static final long serialVersionUID = 8637900513128758577L;

	private Long idPrograma;
	
	private String codigoPrograma;
	
	private String nomePrograma;
	
	private String areaAvaliacao;
	
	private String siglaIes;
	
	private String nomeIes;
	
	private Long idDisciplina;
	
	private String nomeDisciplina;
	
	private String siglaDisciplina;
	
	private String numeroDisciplina;
	
	private Long quantidadeCreditos;
	
	private String dataInicio;
	
	private String dataFim;
	
	private String obrigatoria;
	
	private String codigoCurso;
	
	private String nomeCurso;
	
	private String nivelCurso;
	
	private Long cargaHoraria;
	
	private String areaConcentracao;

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

	public String getSiglaDisciplina() {
		return siglaDisciplina;
	}

	public void setSiglaDisciplina(String siglaDisciplina) {
		this.siglaDisciplina = siglaDisciplina;
	}

	public String getNumeroDisciplina() {
		return numeroDisciplina;
	}

	public void setNumeroDisciplina(String numeroDisciplina) {
		this.numeroDisciplina = numeroDisciplina;
	}

	public Long getQuantidadeCreditos() {
		return quantidadeCreditos;
	}

	public void setQuantidadeCreditos(Long quantidadeCreditos) {
		this.quantidadeCreditos = quantidadeCreditos;
	}

	public String getDataInicio() {
		return dataInicio;
	}

	public void setDataInicio(String dataInicio) {
		this.dataInicio = dataInicio;
	}

	public String getDataFim() {
		return dataFim;
	}

	public void setDataFim(String dataFim) {
		this.dataFim = dataFim;
	}

	public String getObrigatoria() {
		return obrigatoria;
	}

	public void setObrigatoria(String obrigatoria) {
		this.obrigatoria = obrigatoria;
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

	public Long getCargaHoraria() {
		return cargaHoraria;
	}

	public void setCargaHoraria(Long cargaHoraria) {
		this.cargaHoraria = cargaHoraria;
	}

	public String getAreaConcentracao() {
		return areaConcentracao;
	}

	public void setAreaConcentracao(String areaConcentracao) {
		this.areaConcentracao = areaConcentracao;
	}

	@Override
	public int compareTo(RegistroRelatorioDisciplinaConferenciaDTO o) {
		if (o != null) {
			int cNomeIes = this.getNomeIes().compareTo(o.getNomeIes());
			if (cNomeIes != 0) {
				return cNomeIes;
			} else {
				int cNomePrograma = this.getNomePrograma().compareTo(o.getNomePrograma());
				if (cNomePrograma != 0) {
					return cNomePrograma;
				} else {
					int cNomeDisciplina = this.getNomeDisciplina().compareTo(o.getNomeDisciplina());
					if (cNomeDisciplina != 0) {
						return cNomeDisciplina;
					} else {
						return this.getNivelCurso().compareTo(o.getNivelCurso());
					}
				}
			}
		}
		return 0;
	}
}
