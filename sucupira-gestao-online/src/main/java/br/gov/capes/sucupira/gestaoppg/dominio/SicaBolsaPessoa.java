package br.gov.capes.sucupira.gestaoppg.dominio;

import java.io.Serializable;

import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.saclegado.dominio.SicaBolsa;

/**
 * Associação entre Pessoa e a Bolsa de Produtividade e Pesquisa (SicaBolsa).
 *
 * @author Thalisson Muriel
 *
 */
public class SicaBolsaPessoa implements Serializable{
	
	private PessoaFisica pessoa;
	
	private SicaBolsa sicaBolsa;
	
	/**
	 * Responsável por inicializar os objetos.
	 */
	public void inicializaDados(){
		pessoa = new PessoaFisica();
		sicaBolsa = new SicaBolsa();
	}

	public PessoaFisica getPessoa() {
		return pessoa;
	}

	public void setPessoa(PessoaFisica pessoa) {
		this.pessoa = pessoa;
	}

	public SicaBolsa getSicaBolsa() {
		return sicaBolsa;
	}

	public void setSicaBolsa(SicaBolsa sicaBolsa) {
		this.sicaBolsa = sicaBolsa;
	}
	
}