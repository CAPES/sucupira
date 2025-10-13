package br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio;

import java.util.ArrayList;
import java.util.List;

/**
 * 
 * Classe que armazena alguns dados que já foram migrados mas já foram removidos pelo programa de destino 
 * @author Rafael Amorim
 *
 */
public class DadosMigradosRemovidosDestino {
	
	private List<Long> participantes;
	
	private List<Long> discentes;
	
	public DadosMigradosRemovidosDestino() {
		participantes = new ArrayList<>();
		discentes = new ArrayList<>();
	}

	public List<Long> getParticipantes() {
		return participantes;
	}

	public void setParticipantes(List<Long> participantes) {
		this.participantes = participantes;
	}

	public List<Long> getDiscentes() {
		return discentes;
	}

	public void setDiscentes(List<Long> discentes) {
		this.discentes = discentes;
	}
	
	

}
