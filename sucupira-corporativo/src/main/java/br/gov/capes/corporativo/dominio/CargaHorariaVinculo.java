package br.gov.capes.corporativo.dominio;

import java.util.ArrayList;
import java.util.List;

/**
 * Indica a carga horária para o vínculo do emprego
 * 20 - 20h	
 * 30 - 30h
 * 40 - 40h
 * DE - Dedicação Exclusiva	
 * 
 * @author Mário Melo
 *
 */
public enum CargaHorariaVinculo {
	
	CH_20("20", "20h"),
	CH_30("30", "30h"),
	CH_40("40", "40h"),
	CH_DE("DE","Dedicação Exclusiva");
	
	/** Identificador da entidade */
	private String id;
	
	/** Denominação da vínculo */
	private String denominacao;
	
	/**
	 * Construtor parametrizado
	 * 
	 * @param id
	 * @param denominacao
	 */
	private CargaHorariaVinculo(String id, String denominacao){
		this.id = id;
		this.denominacao = denominacao;
	}
	
	public String getId() {
		return id;
	}
	
	public void setId(String id) {
		this.id = id;
	}
	
	public String getDenominacao() {
		return denominacao;
	}
	
	public void setDenominacao(String denominacao) {
		this.denominacao = denominacao;
	}
	
	/**
	 * Retorna a denominação referente a carga horária
	 * 
	 * @param id
	 * @return
	 */
	public static String getDenominacaoById( int id ) {
		for ( TipoVinculo sit : TipoVinculo.values() ) {
			if ( sit.getId() == id )
				return sit.getDenominacao();
		}
		return null;
	}
	
	/**
	 * Método responsável pro recuperar a carga horária
	 * 
	 * @return
	 */
	public static List<CargaHorariaVinculo> getCargasExibicao() {
		List<CargaHorariaVinculo> lista = new ArrayList<CargaHorariaVinculo>();
		for ( CargaHorariaVinculo sit : CargaHorariaVinculo.values() )
				lista.add( sit );
		return lista;
	}
}
