package br.gov.capes.sucupira.mobile.dto;

public class InformacoesConsolidadasIESDTO {
	/** Quantidade de Pendências */
	private Long pendencias;
	/** Quantidade de programas */
	private Long programas;
	/** Quantidade de discentes */
	private Long discentes;
	/** Quantidade de docentes */
	private Long docentes;

	public Long getPendencias() {
		return pendencias;
	}

	public void setPendencias(Long pendencias) {
		this.pendencias = pendencias;
	}

	public Long getProgramas() {
		return programas;
	}

	public void setProgramas(Long programas) {
		this.programas = programas;
	}

	public Long getDiscentes() {
		return discentes;
	}

	public void setDiscentes(Long discentes) {
		this.discentes = discentes;
	}

	public Long getDocentes() {
		return docentes;
	}

	public void setDocentes(Long docentes) {
		this.docentes = docentes;
	}
	
	
}
