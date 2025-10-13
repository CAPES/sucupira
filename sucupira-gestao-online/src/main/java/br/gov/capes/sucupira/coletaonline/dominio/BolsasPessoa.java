package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.ArrayList;
import java.util.List;

import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.discentelegado.dominio.PessoaBolsaLegado;

/**
 * Associação entre Pessoa e suas bolsas (PessoaBolsaLegado). 
 *
 * @author Thalisson Muriel
 *
 */
public class BolsasPessoa {
	
	private PessoaFisica pessoa;
	
	/** Transient que indica as bolsas de uma pessoa física */
	private List<PessoaBolsaLegado> bolsas;
	
	/**
	 * Responsável por inicializar os objetos.
	 */
	public void inicializaDados(){
		pessoa = new PessoaFisica();
		bolsas = new ArrayList<PessoaBolsaLegado>();
	}

	public PessoaFisica getPessoa() {
		return pessoa;
	}

	public void setPessoa(PessoaFisica pessoa) {
		this.pessoa = pessoa;
	}

	public List<PessoaBolsaLegado> getBolsas() {
		return bolsas;
	}

	public void setBolsas(List<PessoaBolsaLegado> bolsas) {
		this.bolsas = bolsas;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + pessoa.getId());
		return result;
	}
	
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof BolsasPessoa){
			if(this.getPessoa().getId() != 0)
				return ((BolsasPessoa)obj).getPessoa().getId() == this.getPessoa().getId();
		}
		return false;
	}
	
}