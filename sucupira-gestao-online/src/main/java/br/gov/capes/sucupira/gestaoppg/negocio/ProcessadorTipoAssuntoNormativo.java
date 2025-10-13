package br.gov.capes.sucupira.gestaoppg.negocio;

import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dao.PortariaDao;
import br.gov.capes.sucupira.gestaoppg.dao.TipoAssuntoNormativoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoAssuntoNormativo;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador que realiza as operações de persistência relativas ao tipo de {@link TipoAssuntoNormativo}
 * @author Jusabe Samuel
 */
@Stateless
public class ProcessadorTipoAssuntoNormativo extends ProcessadorSucupira {

	@Inject
	private TipoAssuntoNormativoDao assuntoNormativoDao;
	
	@Inject
	private PortariaDao portariaDao;
	
	/**
	 * Valida o salvar ou alterar de um {@link TipoAssuntoNormativo}
	 * @param tAssunto
	 * @throws NegocioException 
	 */
	public void validateSalvarAlterar(TipoAssuntoNormativo tAssunto) throws NegocioException {
		if(tAssunto == null)
			throw new NegocioException("Dados do ato normativo não preenchidos.");
		
		if(ValidatorUtil.isEmpty(tAssunto.getNome()))
			throw new NegocioException("Dados obrigatórios do ato normativo não foram preenchidos.");
		
		List<TipoAssuntoNormativo> tiposBanco = assuntoNormativoDao.findGeral(tAssunto.getNome(), false);
		if (ValidatorUtil.isNotEmpty(tiposBanco)) {
			for (TipoAssuntoNormativo t : tiposBanco) {
				if (t.getId() != tAssunto.getId())
					throw new NegocioException("O nome do ato normativo informado já existe no sistema.");
			}
		}
	}
	
	/**
	 * Responsável por salvar ou alterar o {@link TipoAssuntoNormativo}
	 * @param tAssunto
	 * @throws NegocioException 
	 * @throws DAOException 
	 */
	public void salvarAlterar(TipoAssuntoNormativo tAssunto) throws NegocioException, DAOException {
		validateSalvarAlterar(tAssunto);
		
		if (ValidatorUtil.isEmpty(tAssunto))
			tAssunto.setInAtivo(true);
		
		save(tAssunto);
	}
	
	/**
	 * Responsável por ativar ou desativar um {@link TipoAssuntoNormativo}
	 * @param tAssunto
	 * @throws DAOException 
	 */
	public void ativarDesativar(TipoAssuntoNormativo tAssunto) throws DAOException {
		tAssunto.setInAtivo(!tAssunto.isInAtivo());
		update(tAssunto);
	}
	
	private void validateRemover(TipoAssuntoNormativo tAssunto) throws NegocioException {
		if(portariaDao.getQtdPortarias(0, tAssunto.getId()) > 0)
			throw new NegocioException("Não é possível remover o tipo de ato normativo pois o mesmo possui portarias associadas.");
	}

	/**
	 * Remove um {@link TipoAssuntoNormativo}
	 * @param tAssunto
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void remover(TipoAssuntoNormativo tAssunto) throws NegocioException, DAOException {
		validateRemover(tAssunto);
		remove(tAssunto);
	}
}