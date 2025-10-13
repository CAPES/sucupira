package br.gov.capes.sucupira.avaliacao.analise_ficha.dto;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;

public class ResultadoAnaliseDto {

	private AbstractFichaAvaliacao ficha;
	
	private String niveis;
	
	private Map<String,Integer> ocorrencias;
	
	private Map<Long,String> modelosAnalise;
	
	private Map<Long,String> resultadosAnalise;
	
	private Date ultimaAtualizacao;

	public ResultadoAnaliseDto(AbstractFichaAvaliacao ficha) {
		this.ficha = ficha;
		ocorrencias = new HashMap<String, Integer>();
		modelosAnalise = new HashMap<Long, String>();
		resultadosAnalise = new HashMap<Long, String>();
	}
	
	public AbstractFichaAvaliacao getFicha() {
		return ficha;
	}

	public void setFicha(AbstractFichaAvaliacao ficha) {
		this.ficha = ficha;
	}

	public Map<String, Integer> getOcorrencias() {
		return ocorrencias;
	}

	public void setOcorrencias(Map<String, Integer> ocorrencias) {
		this.ocorrencias = ocorrencias;
	}

	public Map<Long, String> getResultadosAnalise() {
		return resultadosAnalise;
	}

	public void setResultadosAnalise(Map<Long, String> resultadosAnalise) {
		this.resultadosAnalise = resultadosAnalise;
	}

	public Map<Long, String> getModelosAnalise() {
		return modelosAnalise;
	}

	public void setModelosAnalise(Map<Long, String> modelosAnalise) {
		this.modelosAnalise = modelosAnalise;
	}

	public String getNiveis() {
		return niveis;
	}

	public void setNiveis(String niveis) {
		this.niveis = niveis;
	}

	public Date getUltimaAtualizacao() {
		return ultimaAtualizacao;
	}

	public void setUltimaAtualizacao(Date ultimaAtualizacao) {
		this.ultimaAtualizacao = ultimaAtualizacao;
	}

	public String getTextoOcorrencias() {
		StringBuilder sb = new StringBuilder();
		
		for (Entry<String, Integer> pares : ocorrencias.entrySet()) {
			sb.append(pares.getKey()+": "+pares.getValue());
			sb.append("<br/>");
		}
		
		return sb.toString();
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((ficha == null) ? 0 : ficha.hashCode());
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
		ResultadoAnaliseDto other = (ResultadoAnaliseDto) obj;
		if (ficha == null) {
			if (other.ficha != null)
				return false;
		} else if (!ficha.equals(other.ficha))
			return false;
		return true;
	}
	
}
