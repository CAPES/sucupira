package br.gov.capes.corporativo.jsf;

import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.AbstractMBean;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.corporativo.dao.InstituicaoEnsinoDao;
import br.gov.capes.corporativo.dominio.Pais;

/**
 * Managed Bean responsável por centralizar todas as operações sobre a entidade de 
 * insituição de ensino
 * 
 * @author Mário Melo
 *
 */
@Named
@SessionScoped
public class InstituicaoEnsinoMBean extends AbstractMBean{
	
	@Inject
	private InstituicaoEnsinoDao dao;
	
	/**
	 * Autocomplete de instituições de ensino
	 * 
	 * @param codigoSiglaNome
	 * @return
	 * @throws Exception 
	 */
	public List<SelectItem> autocomplete(String codigoSiglaNome) throws Exception{
		Long idPais = getParameterLong("idPais");
		
		return toSelectItens(dao.findByCodigoSiglaNomePais(codigoSiglaNome.trim(),idPais), "id", "codigoNome");
	}
	
	/**
	 * Autocomplete de instituições de ensino sem filtro por país
	 * 
	 * @param codigoSiglaNome
	 * @return
	 * @throws Exception 
	 */
	public List<SelectItem> autocompleteAllInstituicoes(String codigoSiglaNome) throws Exception{

		return toSelectItens(dao.findCodigoSiglaNome(codigoSiglaNome.trim(),null), "id", "codigoNomePais");
	}
	
	/**
	 * Recupera o link para cadastro de instituições de ensino
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String getCadastrarIes() throws DAOException{
		return ParametroHelper.getInstance().getParametro(ParametrosGerais.LINK_CADASTRO_IES);
	}
	
	/**
	 * Autocomplete de instituições de ensino nacionais
	 * 
	 * @param codigoSiglaNome
	 * @return
	 * @throws Exception 
	 */
	public List<SelectItem> autocompleteNacionaisInativasComProgramas(String codigoSiglaNome) throws Exception{
		return toSelectItens(dao.findByIESInativadas(codigoSiglaNome.trim(),Pais.PAIS_BRASIL), "id", "codigoNome");
	}
	
	public List<SelectItem> autocompleteNacionaisComProgramas(String codigoSiglaNome) throws Exception{
		return toSelectItens(dao.findByIesExcludeInativos(codigoSiglaNome.trim(),Pais.PAIS_BRASIL), "id", "codigoNome");
	}
	
	public List<SelectItem> autocompleteNacionais(String codigoSiglaNome) throws Exception{
		return toSelectItens(dao.findByCodigoSiglaNomePais(codigoSiglaNome.trim(),Pais.PAIS_BRASIL), "id", "codigoNome");
	}
	
	public List<SelectItem> autocompleteNacionaisComoPromotoraMinterDinter(String codigoSiglaNome) throws Exception{
		return toSelectItens(dao.findCodigoSiglaNomeComoPromotoraMinterDinter(codigoSiglaNome.trim()), "id", "codigoNome");
	}
	public List<SelectItem> autocompleteNacionaisComoReceptoraMinterDinter(String codigoSiglaNome) throws Exception{
		return toSelectItens(dao.findCodigoSiglaNomeComoReceptoraMinterDinter(codigoSiglaNome.trim()), "id", "codigoNome");
	}
	
	public List<SelectItem> autoCompletePublico(String codigoSiglaNome) {
		return toSelectItens(dao.findBySituacaoPrograma(codigoSiglaNome.trim()), "id", "codigoNome");
	}
	
}