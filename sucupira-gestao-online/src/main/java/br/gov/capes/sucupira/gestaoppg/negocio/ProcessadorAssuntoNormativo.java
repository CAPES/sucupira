package br.gov.capes.sucupira.gestaoppg.negocio;

import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.sucupira.gestaoppg.dao.AssuntoNormativoDao;
import br.gov.capes.sucupira.gestaoppg.dao.PortariaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.AssuntoNormativo;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador que realiza as operações de persistência relativas ao {@link AssuntoNormativo}
 * @author Jusabe Samuel
 */
@Stateless
public class ProcessadorAssuntoNormativo extends ProcessadorSucupira {
	
	@Inject
	private AssuntoNormativoDao assuntoNormativoDao;
	
	@Inject
	private PortariaDao portariaDao;
	
	/**
	 * Valida o salvar ou alterar de um {@link AssuntoNormativo}
	 * @param assuntoNormativo
	 * @throws NegocioException 
	 */
	public void validateSalvarAlterar(AssuntoNormativo assuntoNormativo) throws NegocioException {
		List<AssuntoNormativo> assuntos = assuntoNormativoDao.findGeral(assuntoNormativo.getNome(), false);
		if(!assuntos.isEmpty()){
			for(AssuntoNormativo assunto : assuntos){
				getGenericDao().detach(assunto);
				if(assunto.getId() != assuntoNormativo.getId()){
					throw new NegocioException("O Assunto de Portaria informado já existe no sistema.");
				}
			}
		}
	}
	
	/**
	 * Responsável por salvar ou alterar o {@link AssuntoNormativo}
	 * @param assuntoNormativo
	 * @throws NegocioException 
	 * @throws DAOException 
	 */
	public void salvarAlterar(AssuntoNormativo assuntoNormativo) throws NegocioException, DAOException {
		validateSalvarAlterar(assuntoNormativo);
		if(assuntoNormativo.getId() == 0){
			assuntoNormativo.setInAtivo(true);
		}
		save(assuntoNormativo);
	}
	
	/**
	 * Responsável por ativar ou desativar um {@link AssuntoNormativo}
	 * @param assuntoNormativo
	 * @throws DAOException 
	 */
	public void ativarDesativar(AssuntoNormativo assuntoNormativo) throws DAOException {
		assuntoNormativo.setInAtivo(!assuntoNormativo.isInAtivo());
		update(assuntoNormativo);
	}
	
	/**
	 * Remove um {@link AssuntoNormativo}
	 * @param assunto
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void remover(AssuntoNormativo assunto) throws NegocioException, DAOException{
		if(portariaDao.getQtdPortarias(assunto.getId(), 0) > 0){
			throw new NegocioException("Não é possível remover o assunto normativo pois o mesmo possui portarias associadas.");
		}
		remove(assunto);
	}
	
}