package br.gov.capes.sucupira.gestaoppg.jsf;

import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sae.dao.ConsultasSAEDao;
import br.gov.capes.sae.dominio.ModalidadeSAE;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * MBean responsável por realizar operações que envolvem o auto complete do programa
 * 
 * @author Mário Melo
 *
 */
@Named("programaAutoCompleteMBean")
@SessionScoped
public class ProgramaAutoCompleteMBean extends SucupiraMBean<Programa>{
	
	/** Responsável pelas consultas de programa de pós-graduação */
	@Inject
	private ProgramaDao dao; 
	
	/**
	 * Autocomplete de programas.
	 * 
	 * @param codigoNome
	 * @return
	 * @throws Exception 
	 */
	public List<SelectItem> autocomplete(String codigoNome) throws Exception{
		/* alteração no parâmetro "somenteAtivos" para considerar todos os programas na consulta*/
		return toSelectItens(dao.findCodigoNome(codigoNome, false), "id", "descricao");
	}
	
	/**
	 * Autocomplete de programa sem restrição de situação
	 * @param codigoNome
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> autocompleteSemRestricao(String codigoNome) throws Exception{
		return toSelectItens(dao.findCodigoNome(codigoNome, false), "id", "descricao");
	}
	
	/**
	 * Autocomplete de programas pela área de avaliação.
	 * 
	 * @param codigoNome
	 * @return
	 * @throws Exception 
	 */
	public List<SelectItem> autocompleteByAreaAvaliacao(String codigoNome) throws Exception{
		
		List<Long> areas = SucupiraUtil.getIdsObjetos(getDao(ConsultasSAEDao.class).findAreaByIdPessoaByModalidade(getUsuarioLogado().getPessoaFisica().getId(), true, ModalidadeSAE.SEMINARIO_PREPARACAO));
		
		if (!ValidatorUtil.isEmpty(areas))	
			return toSelectItens(dao.findCodigoNomeAreaAvaliacao(codigoNome, areas), "id", "descricao");
				
		return toSelectItens(dao.findCodigoNome(codigoNome, true), "id", "descricao");
	}
}