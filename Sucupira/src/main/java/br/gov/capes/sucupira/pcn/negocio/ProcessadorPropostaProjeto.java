package br.gov.capes.sucupira.pcn.negocio;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.pcn.dao.PropostaProjetoPesquisaDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocenteProjeto;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.PropostaProjetoPesquisa;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve os 
 * projetos de pesquisa vinculados à proposta
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorPropostaProjeto extends ProcessadorSucupira{
	
	/**
	 * Método que realiza o cadastro do projeto de pesquisa associado a proposta
	 * 
	 * @param projeto
	 * @throws DAOException
	 */
	public void cadastrarProjeto(PropostaProjetoPesquisa projeto) throws DAOException{
		
		if(!ValidatorUtil.isEmpty(projeto.getDocentesRemovidos())){
			for(PropostaDocenteProjeto docenteProjeto: projeto.getDocentesRemovidos()){
				if(docenteProjeto.getId()>0)
					remove(docenteProjeto);
			}
		}
		
		projeto.setDocentesRemovidos(new ArrayList<PropostaDocenteProjeto>());
		
		saveOrUpdate(projeto);
		
		if(!ValidatorUtil.isEmpty(projeto.getDocentes())){
			for(PropostaDocenteProjeto docenteProjeto: projeto.getDocentes()){
				docenteProjeto.setPropostaProjeto(projeto);
				saveOrUpdate(docenteProjeto);
			}
		}
	}
	
	/**
	 * Método que realiza a remoção do projeto de pesquisa
	 * 
	 * @param projeto
	 * @throws DAOException
	 */
	public void removerProjeto(PropostaProjetoPesquisa projeto) throws DAOException{
		List<PropostaProjetoPesquisa> projetosRemovidos = new ArrayList<PropostaProjetoPesquisa>();
		projetosRemovidos.add(projeto);
		
		Map<Long, List<PropostaDocenteProjeto>> mapaDocentes = getDao(PropostaProjetoPesquisaDao.class).findDocentesByPropostaProjetoPesquisa(projetosRemovidos);
		
		projeto.setDocentes(mapaDocentes.get(projeto.getId()));
		
		if(!ValidatorUtil.isEmpty(projeto.getDocentes())){
			for(PropostaDocenteProjeto docenteProjeto : projeto.getDocentes()){
				if(docenteProjeto.getId()>0)
					remove(docenteProjeto);
			}
			projeto.setDocentes(new ArrayList<PropostaDocenteProjeto>());
		}
		
		if(projeto.getId()>0)
			remove(projeto);
	}
	
	
	/**
	 * Responsável por cadastrar os projetos da proposta
	 * 
	 * @throws NegocioException 
	 * @throws DAOException 
	 */
	public void cadastrar(PropostaPrograma proposta) throws NegocioException, DAOException{

	}

}
