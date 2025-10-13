package br.gov.capes.corporativo.dominio;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Enum que representa o Regime de Trabalho
 * 
 * @author Mário Melo
 *
 */
public enum TipoRegimeTrabalho {

	INTEGRAL('1', "Integral"), PARCIAL('2', "Parcial"), DEDICACAO_EXCLUSIVA('3', "Dedicação Exclusiva");
	
	/** Identificador da entidade */
	private char id;
	
	/** Denominação do regime do trabalho */
	private String denominacao;
	
	/**
	 * Construtor parametrizado
	 * 
	 * @param id
	 * @param denominacao
	 */
	private TipoRegimeTrabalho(char id, String denominacao){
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
	 * Retorna a denominação do tipo de regime de trabalho
	 * 
	 * @param id
	 * @return
	 */
	public static String getDenominacaoById( int id ) {
		for ( TipoRegimeTrabalho sit : TipoRegimeTrabalho.values() ) {
			if ( sit.getId() == id )
				return sit.getDenominacao();
		}
		return null;
	}
	
	/**
	 * Retorna a denominação do tipo de regime de trabalho
	 * 
	 * @param id
	 * @return
	 */
	public static String getDenominacaoById( Long id ) {
		for ( TipoRegimeTrabalho sit : TipoRegimeTrabalho.values() ) {
			if ((sit.getId()+"").equals(id+""))
				return sit.getDenominacao();
		}
		return null;
	}
	
	/**
	 * Verifica se possiu tipo de regime de trabalho
	 * 
	 * @param id
	 * @return
	 */
	public static boolean possuiId( char id ) {
		for ( TipoRegimeTrabalho sit : TipoRegimeTrabalho.values() ) {
			if ( sit.getId() == id )
				return true;
		}
		return false;
	}	
	
	/**
	 * Método que vai exibir o tipo de Regime de trabalho
	 * 
	 * @return
	 */
	public static Collection<TipoRegimeTrabalho> tiposExibicao() {
		List<TipoRegimeTrabalho> lista = new ArrayList<TipoRegimeTrabalho>();
		for ( TipoRegimeTrabalho sit : TipoRegimeTrabalho.values() )
				lista.add( sit );
		return lista;
	}
	
}
