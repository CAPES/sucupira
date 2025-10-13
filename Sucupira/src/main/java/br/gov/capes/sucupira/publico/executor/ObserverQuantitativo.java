package br.gov.capes.sucupira.publico.executor;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ObserverQuantitativo {

	Map<EQuantitativo, ResultadoQuantitativo> resultados;

	public ObserverQuantitativo() {
		this.resultados = new ConcurrentHashMap<EQuantitativo, ResultadoQuantitativo>();
	}
	
	public void adicionarQuantitativo(EQuantitativo key) {
		resultados.put(key, new ResultadoQuantitativo());
	}
	
	public ResultadoQuantitativo getResultado(EQuantitativo key) {
		return resultados.get(key);
	}
	
	public boolean isProcedimentoFinalizado(EQuantitativo key) {
		return getResultado(key).finalizado;
	}
}