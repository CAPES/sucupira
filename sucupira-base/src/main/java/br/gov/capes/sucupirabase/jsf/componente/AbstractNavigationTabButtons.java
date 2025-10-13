package br.gov.capes.sucupirabase.jsf.componente;

import java.util.SortedMap;

import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Abstração que serve como base para implementação de Managed Beans em casos de uso 
 * com navegação de abas e botões.
 * 
 */
public abstract class AbstractNavigationTabButtons<T> extends SucupiraMBean<T> implements INavigationTabButtons {
	
	/** Armazena as abas do caso de uso e as organiza numericamente 
	 *  para serem usadas na construção das telas e nas operações da interface {@link INavigationTabButtons} */
	protected SortedMap<Integer, Tab> mapaAbas;

	public SortedMap<Integer, Tab> getMapaAbas() {
		return mapaAbas;
	}

	public void setMapaAbas(SortedMap<Integer, Tab> mapaAbas) {
		this.mapaAbas = mapaAbas;
	}
	
	@Override
	public String mudarAba(int abaOrigem, int abaDestino) throws Exception {
		if (!mapaAbas.containsKey(abaDestino)) 
			return null;
		
		if (mapaAbas.containsKey(abaOrigem))
			mapaAbas.get(abaOrigem).setHabilitada(true);
		
		mapaAbas.get(abaDestino).setHabilitada(false);		
		return redirect(mapaAbas.get(abaDestino).getMbean().iniciaAba());
	}

	@Override
	public String avancar(int abaAtual) throws Exception {
		
		if (ultimaAba(abaAtual))
			return finalizar();
		
		return mudarAba(abaAtual, abaAtual+1);
	}
	
	public String voltar(int abaAtual) throws Exception {
		return mudarAba(abaAtual, abaAtual-1);
	}

	public boolean ultimaAba(int abaAtual) {
		return abaAtual == mapaAbas.lastKey();
	}
	
}
