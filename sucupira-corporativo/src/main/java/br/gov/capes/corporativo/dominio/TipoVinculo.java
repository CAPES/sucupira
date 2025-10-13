package br.gov.capes.corporativo.dominio;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Entidade que representa o tipo de vínculo com a Instituição de Ensino
 * 
 * @author Mário Melo
 *
 */
public enum TipoVinculo {

	SERVIDOR_CLT('1', "CLT"),
	RJU('2', "Servidor Público"),
	TEMPORARIO('3', "Aposentado"),
	CONT_PRAZO_DETERMINADO('4', "Colaborador"),
	NENHUM('5', "Bolsa de Fixação");
	
	/** Identificador da entidade */
	private char id;
	
	/** Indica a denominação do tipo de vínculo */
	private String denominacao;
	
	/**
	 * Construtor parametrizado
	 * 
	 * @param id
	 * @param denominacao
	 */
	private TipoVinculo(char id, String denominacao){
		this.id = id;
		this.denominacao = denominacao;
	}
	
	public char getId() {
		return id;
	}
	
	public void setId(char id) {
		this.id = id;
	}
	
	public String getDenominacao() {
		return denominacao;
	}
	
	public void setDenominacao(String denominacao) {
		this.denominacao = denominacao;
	}
	
	/**
	 * Retorna a denominação do tipo de vínculo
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
	 * Retorna a denominação do tipo de vínculo
	 * 
	 * @param id
	 * @return
	 */
	public static String getDenominacaoById( Long id ) {
		for ( TipoVinculo sit : TipoVinculo.values() ) {
			if ((sit.getId()+"").equals(id+""))
				return sit.getDenominacao();
		}
		return null;
	}
	
	/**
	 * Retorna o tipo de vínculo
	 * 
	 * @return
	 */
	public static Collection<TipoVinculo> tiposExibicao() {
		List<TipoVinculo> lista = new ArrayList<TipoVinculo>();
		for ( TipoVinculo sit : TipoVinculo.values() )
				lista.add( sit );
		return lista;
	}
	
	public static boolean possuiId(Long id){
		for ( TipoVinculo sit : TipoVinculo.values() ){
			return((sit.getId()+"").equals(id+""));
		}
		return false;
	}
	
}
