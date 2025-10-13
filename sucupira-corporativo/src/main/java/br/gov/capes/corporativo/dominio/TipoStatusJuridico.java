package br.gov.capes.corporativo.dominio;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.faces.model.SelectItem;

/**
 * Entidade que representa o tipo de status de pessoa jurídica
 * 
 * @author Mário Melo
 *
 */
public enum TipoStatusJuridico {

	PRIVADO('P', "Privado"),
	MUNICIPAL('M', "Municipal"),
	ESTADUAL('E', "Estadual"),
	FEDERAL('F', "Federal");
	
	/** Identificador da entidade */
	private char id;
	
	/** Denominação sobre o tipo de status jurídico */
	private String denominacao;
	
	/**
	 * Construtor parametrizado
	 * 
	 * @param id
	 * @param denominacao
	 */
	private TipoStatusJuridico(char id, String denominacao){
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
	 * Retorna a denominação do tipo de status jurídico
	 * 
	 * @param id
	 * @return
	 */
	public static String getDenominacaoById( char id ) {
		for ( TipoStatusJuridico sit : TipoStatusJuridico.values() ) {
			if ( sit.getId() == id )
				return sit.getDenominacao();
		}
		return null;
	}
	
	/**
	 * Responsável pela exibição do tipo de status jurídico
	 * 
	 * @return
	 */
	public static List<TipoStatusJuridico> tiposExibicao() {
		List<TipoStatusJuridico> lista = new ArrayList<TipoStatusJuridico>();
		for ( TipoStatusJuridico sit : TipoStatusJuridico.values() )
				lista.add( sit );
		return lista;
	}
	
	/**
	 * Método que recupera o status para relacionar no combo
	 * 
	 * @return
	 */
	public static Collection<SelectItem> getAllStatusJuridicoCombo() {
		
		SelectItem privado = new SelectItem(TipoStatusJuridico.PRIVADO.getId(), "Privado");
		SelectItem municipal = new SelectItem(TipoStatusJuridico.MUNICIPAL.getId(), "Municipal");
		SelectItem estadual = new SelectItem(TipoStatusJuridico.ESTADUAL.getId(), "Estadual");
		SelectItem federal = new SelectItem(TipoStatusJuridico.FEDERAL.getId(), "Federal");
		
		Collection<SelectItem> itens = new ArrayList<SelectItem>();
		
		itens.add(federal);
		itens.add(estadual);
		itens.add(municipal);
		itens.add(privado);
		
		return itens;
	} 
	
}