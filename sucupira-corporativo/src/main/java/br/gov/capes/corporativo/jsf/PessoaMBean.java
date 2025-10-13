package br.gov.capes.corporativo.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.RequestScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.jsf.AbstractMBean;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;

/**
 * Managed Bean responável por centralizar as ações da classe Pessoa
 * 
 * @author
 */
@Named
@RequestScoped
public class PessoaMBean extends AbstractMBean{
	
	/**
	 * Retorna a pessoa física selecionada em um combo
	 * 
	 * @return
	 */
	public List<SelectItem> getComboPessoaFisica(){
		
		List<SelectItem> itens  = new ArrayList<SelectItem>();
		
		itens.add(new SelectItem(TipoIdentificadorRegistrado.CPF,"CPF"));
		itens.add(new SelectItem(TipoIdentificadorRegistrado.PASSAPORTE,"PASSAPORTE"));
		itens.add(new SelectItem(TipoIdentificadorRegistrado.IDENTIFICADOR_CAPES,"IDENTIFICADOR CAPES"));
		
		return itens;
	}
	
	public List<SelectItem> getComboPessoaFisicaSemIdentificador(){
		
		List<SelectItem> itens  = new ArrayList<SelectItem>();
		
		itens.add(new SelectItem(TipoIdentificadorRegistrado.CPF,"CPF"));
		itens.add(new SelectItem(TipoIdentificadorRegistrado.PASSAPORTE,"PASSAPORTE"));
		
		return itens;
	}
	
	/**
	 * Método que preenche as informações do participante externo sendo Brasileiro 
	 * em um combo
	 * 
	 * @return
	 */
	public List<SelectItem> getComboParticipanteBrasileiro(){		
		List<SelectItem> itens  = new ArrayList<SelectItem>();		
		itens.add(new SelectItem(TipoIdentificadorRegistrado.CPF,"CPF"));		
		return itens;
	}
	
	public List<SelectItem> getComboPessoaFisicaOrcid(){
		
		List<SelectItem> itens  = new ArrayList<SelectItem>();
		
		itens.add(new SelectItem(TipoIdentificadorRegistrado.CPF,"CPF"));
		itens.add(new SelectItem(TipoIdentificadorRegistrado.ORCID,"ORCID"));
		
		return itens;
	}
	
}