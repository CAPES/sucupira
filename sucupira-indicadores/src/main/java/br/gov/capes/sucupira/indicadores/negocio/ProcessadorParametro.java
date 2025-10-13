package br.gov.capes.sucupira.indicadores.negocio;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.sucupira.indicadores.dao.ParametroDao;
import br.gov.capes.sucupira.indicadores.dominio.ParametroInd;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador responsável pelas operações dos parâmetros dos indicadores
 * 
 * @author Rafael Amorim
 *
 */

@Stateless
public class ProcessadorParametro extends ProcessadorSucupira {
	
	@Inject
	private ParametroDao dao;
	
	/**
	 * insere o parametro no banco
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public void cadastrar(ParametroInd p) throws DAOException, NegocioException{
		
		validate(p);
		
		save(p);
		
	}
	
	public void remover(ParametroInd p) throws DAOException, NegocioException{
		
		validateRemover(p);
		
		p.setAtivo(false);
		save(p);
		
	}
	
	public void alterar(ParametroInd p) throws DAOException, NegocioException{
		
		validateAlterar(p);
		save(p);
		
	}
	
	private void validate(ParametroInd p) throws NegocioException, DAOException {
		
		if (dao.existeParametroByNomeNomeUrl(p.getNome(), p.getUrl()))
			throw new NegocioException("Já existe um Parâmetro cadastrado com o 'Nome' e/ou 'Nome na URL' informado(s).");
		
	}
	
	private void validateRemover(ParametroInd p) throws NegocioException{
		if (dao.isParametroEmUso(p.getId()))
			throw new NegocioException("O Parâmetro não pode ser removido, pois ele está sendo usado por um ou mais Indicador(es) ativo(s).");
		
	}
	
private void validateAlterar(ParametroInd p) throws NegocioException{
	
		if (dao.isParametroEmUso(p.getId()))
			throw new NegocioException("Este Parâmetro está sendo utilizado por um ou mais Indicadores.");
		
		if (dao.existeParametroByNomeNomeUrlId(p.getId(),p.getNome(), p.getUrl()))
			throw new NegocioException("O nome e/ou url informado já foi informado para outro parâmetro.");
		
	}
	
}
