package br.gov.capes.sucupira.coletaonline.relatorios.dto;

public class EventoClassificacaoProducaoIntelectualDto {
	
	private String nomeEvento;
	
	private Long idTpProducao;
	
	private Long idSubTpProducao;

	public String getNomeEvento() {
		return nomeEvento;
	}

	public void setNomeEvento(String nomeEvento) {
		this.nomeEvento = nomeEvento;
	}

	public Long getIdTpProducao() {
		return idTpProducao;
	}

	public void setIdTpProducao(Long idTpProducao) {
		this.idTpProducao = idTpProducao;
	}

	public Long getIdSubTpProducao() {
		return idSubTpProducao;
	}

	public void setIdSubTpProducao(Long idSubTpProducao) {
		this.idSubTpProducao = idSubTpProducao;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((nomeEvento == null) ? 0 : nomeEvento.hashCode());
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
		EventoClassificacaoProducaoIntelectualDto other = (EventoClassificacaoProducaoIntelectualDto) obj;
		if (nomeEvento == null) {
			if (other.nomeEvento != null)
				return false;
		} else if (!nomeEvento.equals(other.nomeEvento))
			return false;
		return true;
	}

	
	
}
