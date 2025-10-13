package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
/**
 * Define quais são os tipos de códigos para as situações de discentes válidas
 * 
 * @author Jusabe Samuel
 *
 */
public enum TipoCodigoDiscenteSituacao {

	ENTRADA('+', "Este status representa a entrada de novos discentes ao programa", true),
	SAIDA('-', "Este status representa a saída (conclusão ou desassociação) dos discentes no programa", true),
	INVARIACAO('#', "Este status representa a invariação na quantidade de discentes pertencentes ao programa", true),
//	SAIDA_ANOS_ANTERIORES('<', "Status represente a saída dos anos anteriores ao ano informado. USADO APENAS A NÍVEL DE APLICAÇÃO", false),
//	ENTRADA_ANOS_FUTUROS('>', "Status represente a entrada dos anos futuros ao ano base informado. USADO APENAS A NÍVEL DE APLICAÇÃO", false),
	ENTRADA_ANOS_ANTERIORES(')', "Status represente a entrada dos anos anteriores ao ano base informado. USADO APENAS A NÍVEL DE APLICAÇÃO", false);
	
	/** Identificador da entidade */
	private char id;
	
	/** Representa a denominação da situação */
	private String denominacao;
	
	/** Indica se a situação é visível */
	private boolean visivel;
	
	private TipoCodigoDiscenteSituacao(char id, String denominacao, boolean visivel){
		this.id = id;
		this.denominacao = denominacao;
		this.visivel = visivel;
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
	
	public static String getDenominacaoById( int id ) {
		for ( TipoCodigoDiscenteSituacao sit : TipoCodigoDiscenteSituacao.values() ) {
			if ( sit.getId() == id )
				return sit.getDenominacao();
		}
		return null;
	}
	
	public static String getDenominacaoById( Character id ) {
		for ( TipoCodigoDiscenteSituacao sit : TipoCodigoDiscenteSituacao.values() ) {
			if ((sit.getId()+"").equals(id+""))
				return sit.getDenominacao();
		}
		return null;
	}
	
	public static Collection<TipoCodigoDiscenteSituacao> tiposExibicao() {
		List<TipoCodigoDiscenteSituacao> lista = new ArrayList<TipoCodigoDiscenteSituacao>();
		for ( TipoCodigoDiscenteSituacao sit : TipoCodigoDiscenteSituacao.values() )
			if(sit.isVisivel())
				lista.add( sit );
		return lista;
	}

	public boolean isVisivel() {
		return visivel;
	}

	public void setVisivel(boolean visivel) {
		this.visivel = visivel;
	}
	
}
