package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import br.gov.capes.arq.util.EnumPersistentValue;

/**
 * Enum responsável por agrupar os tipos de natureza de uma editora
 * @author thiagoadelino
 *
 */
public enum ETipoNaturezaEditora {

	UNIVERSITARIO ("U", "Universitário"),
	PARTICULAR ("P", "Particular");
	
	/**
	 * Identificador do tipo natureza da editora
	 */
	private String tpNaturezaEditora;
	
	/**
	 * Descrição do tipo natureza da editora.
	 */
	private String dsTpNaturezaEditora;
	
	private final static Map<String, ETipoNaturezaEditora> mapa = createMapa();
	
	private ETipoNaturezaEditora(String tpNaturezaEditora, String dsTpNaturezaEditora){
		this.tpNaturezaEditora = tpNaturezaEditora;
		this.dsTpNaturezaEditora = dsTpNaturezaEditora;
	}
	
	
	public static List<ETipoNaturezaEditora> tiposExibicao() {
		List<ETipoNaturezaEditora> lista = new ArrayList<ETipoNaturezaEditora>();
		for ( ETipoNaturezaEditora tip : ETipoNaturezaEditora.values() )
				lista.add( tip );
		return lista;
	}
	
	public static ETipoNaturezaEditora getByTpNaturezaEditora(String tpNaturezaEditora){
		return mapa.get(tpNaturezaEditora);
	}
	
	private static Map<String, ETipoNaturezaEditora> createMapa(){
		Map<String, ETipoNaturezaEditora> mapa = new HashMap<String, ETipoNaturezaEditora>();
		mapa.put(PARTICULAR.tpNaturezaEditora, PARTICULAR);
		mapa.put(UNIVERSITARIO.tpNaturezaEditora, UNIVERSITARIO);
		return mapa;
	}
	
	@EnumPersistentValue
	public String getTpNaturezaEditora() {
		return tpNaturezaEditora;
	}

	public void setTpNaturezaEditora(String tpNaturezaEditora) {
		this.tpNaturezaEditora = tpNaturezaEditora;
	}

	public String getDsTpNaturezaEditora() {
		return dsTpNaturezaEditora;
	}

	public void setDsTpNaturezaEditora(String dsTpNaturezaEditora) {
		this.dsTpNaturezaEditora = dsTpNaturezaEditora;
	}
}