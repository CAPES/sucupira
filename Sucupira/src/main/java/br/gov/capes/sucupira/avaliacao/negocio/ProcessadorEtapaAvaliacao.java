package br.gov.capes.sucupira.avaliacao.negocio;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.sucupira.avaliacao.dao.EtapaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por persistir e realizar as validações das regras de negócio que 
 * envolvem as etapas de avaliações
 *
 * @author Anelisa Diógenes
 *
 */
@Stateless
public class ProcessadorEtapaAvaliacao extends ProcessadorSucupira{
	
	/** Responsável pelas consultas relacionadas a Etapa de Avaliação */
	@Inject
	private EtapaAvaliacaoDao dao;
	
	/**
	 * Responsável por salvar no banco de dados uma etapa de avaliação
	 * 
	 * @param etapa
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void cadastrar(EtapaAvaliacao etapa) throws DAOException, NegocioException{
		validate(etapa);
		saveOrUpdate(etapa);
	}
	
	/**
	 * Responsável por remover uma etapa de avaliação
	 * 
	 * @param etapa
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void remover(EtapaAvaliacao etapa) throws DAOException, NegocioException{
		if(dao.existeFichaAssociada(etapa.getId()))
			throw new NegocioException("Não é possivel remover esta etapa, pois ela se encontra associada a uma ficha de avaliação.");
		
		if(dao.existeContextoAssociado(etapa.getId()))
			throw new NegocioException("Não é possivel remover esta etapa, pois ela se encontra associada a um contexto de avaliação.");
		
		
		dao.remove(etapa);
	}
	
	/**
	 * Responsável por realizar as validações que envolvem as etapas de avaliações
	 * 
	 * @param etapa
	 * @throws NegocioException
	 */
	private void validate(EtapaAvaliacao etapa) throws NegocioException{
		if(dao.existeEtapa(etapa.getId(), etapa.getNmEtapaAvaliacao()))
			throw new NegocioException("Já existe uma Etapa de Avaliação cadastrada com esse nome.");	
	}
	
}