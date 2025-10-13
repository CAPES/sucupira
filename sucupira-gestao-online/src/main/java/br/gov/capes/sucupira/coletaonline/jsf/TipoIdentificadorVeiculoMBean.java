package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.List;

import javax.enterprise.context.RequestScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.comum.factory_dominio.facade.FacadeFabricaDominio;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.TipoIdentificadorVeiculoPublicacaoAdapter;
import br.gov.capes.sucupirabase.jsf.AbstractSucupiraMBean;

/**
 * Responsável por realizar as operações que envolvem os tipos de identificador de veículos
 * 
 * @author Bernardo Souza
 *
 */
@Named
@RequestScoped
public class TipoIdentificadorVeiculoMBean extends AbstractSucupiraMBean {
	
	/**
	 * Construtor padrão
	 */
	public TipoIdentificadorVeiculoMBean(){
	}
	
	/**
	 * Retorna uma lista com todos os tipos disponíveis
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getAllTiposCombo() throws Exception{
		TipoIdentificadorVeiculoPublicacaoAdapter aux = FacadeFabricaDominio.getFabricaQualis().newTipoIdentificadorVeiculoPublicacao();
		return toSelectItens(getGenericDao().findAll(aux.getClass()), "id", "sigla");
	}

}