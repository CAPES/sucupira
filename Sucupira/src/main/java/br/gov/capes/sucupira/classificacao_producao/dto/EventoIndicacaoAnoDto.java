package br.gov.capes.sucupira.classificacao_producao.dto;

public class EventoIndicacaoAnoDto {

	private int anoBase;
	
	private Integer periodo;
	
	public EventoIndicacaoAnoDto() {
	}

	public EventoIndicacaoAnoDto(int anoBase, Integer periodo) {
		super();
		this.anoBase = anoBase;
		this.periodo = periodo;
	}

	public int getAnoBase() {
		return anoBase;
	}

	public void setAnoBase(int anoBase) {
		this.anoBase = anoBase;
	}

	public Integer getPeriodo() {
		return periodo;
	}

	public void setPeriodo(Integer periodo) {
		this.periodo = periodo;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + anoBase;
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		EventoIndicacaoAnoDto other = (EventoIndicacaoAnoDto) obj;
		if (anoBase != other.anoBase)
			return false;
		return true;
	}
	
}
