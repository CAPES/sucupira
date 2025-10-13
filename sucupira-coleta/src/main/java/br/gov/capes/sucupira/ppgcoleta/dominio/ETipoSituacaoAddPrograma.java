package br.gov.capes.sucupira.ppgcoleta.dominio;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Enum com os tipos de situação possíveis para uma foto
 * @author Jusabe Samuel
 */
public enum ETipoSituacaoAddPrograma {

	ENVIADA(1, "ENVIADA"),
	HOMOLOGADA_PRO_REITOR(3, "HOMOLOGADO PELA PRÓ-REITORIA"),
	RETORNADA(4, "RETORNADA"),
	NEGADA(5, "NEGADA");
	
	private final long id;
	private final String nome;
	private final static Map<Long, ETipoSituacaoAddPrograma> mapa = crateMapa();
	
	private ETipoSituacaoAddPrograma(long id, String nome){
		this.id = id;
		this.nome = nome;
	}
	
	public long getId(){
		return id;
	}
	
	public String getNome(){
		return nome;
	}
	
	public static ETipoSituacaoAddPrograma getById(long id){
		return mapa.get(id);
	}
	
	public static String getNomeById(long id){
		if(mapa.containsKey(id)){
			return mapa.get(id).nome;
		}
		return null;
	}
	
	public static List<ETipoSituacaoAddPrograma> valuesAsList(){
		List<ETipoSituacaoAddPrograma> lista = new ArrayList<>();
		for(ETipoSituacaoAddPrograma tipo : ETipoSituacaoAddPrograma.values()){
			lista.add(tipo);
		}
		return lista;
	}
	
	private static Map<Long, ETipoSituacaoAddPrograma> crateMapa(){
		Map<Long, ETipoSituacaoAddPrograma> mapa = new HashMap<>();
		mapa.put(ENVIADA.id, ENVIADA);
		mapa.put(HOMOLOGADA_PRO_REITOR.id, HOMOLOGADA_PRO_REITOR);
		mapa.put(RETORNADA.id, RETORNADA);
		mapa.put(NEGADA.id, NEGADA);
		return mapa;
	}
}
