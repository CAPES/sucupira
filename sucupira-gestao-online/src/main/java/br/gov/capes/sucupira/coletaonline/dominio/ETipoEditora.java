package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import br.gov.capes.arq.util.EnumPersistentValue;

/**
 * Enum responsável por agrupar os tipos de editora existentes
 * @author thiagoadelino
 *
 */
public enum ETipoEditora {
	PUBLICO ("U", "Público"),
	PRIVADO ("P", "Privado");
	
	/**
	 * Identificador do tipo de editora
	 */
	private String tpEditora;
	
	/**
	 * Descrição do tipo de editora.
	 */
	private String dsTpEditora;
	
	
	private final static Map<String, ETipoEditora> mapa = createMapa();
	
	private ETipoEditora(String tpEditora, String dsTpEditora){
		this.tpEditora = tpEditora;
		this.dsTpEditora = dsTpEditora;
	}
	
	public static List<ETipoEditora> tiposExibicao() {
		List<ETipoEditora> lista = new ArrayList<ETipoEditora>();
		for ( ETipoEditora tip : ETipoEditora.values() )
				lista.add( tip );
		return lista;
	}
	
	public static ETipoEditora getByTpEditora(String tpEditora){
		return mapa.get(tpEditora);
	}
	
	private static Map<String, ETipoEditora> createMapa(){
		
		Map<String, ETipoEditora> mapa = new HashMap<String, ETipoEditora>();
		mapa.put(PUBLICO.tpEditora, PUBLICO);
		mapa.put(PRIVADO.tpEditora, PRIVADO);
		return mapa;
	}
	
	@EnumPersistentValue
	public String getTpEditora() {
		return tpEditora;
	}

	public void setTpEditora(String tpEditora) {
		this.tpEditora = tpEditora;
	}

	public String getDsTpEditora() {
		return dsTpEditora;
	}

	public void setDsTpEditora(String dsTpEditora) {
		this.dsTpEditora = dsTpEditora;
	}
}