package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.Date;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.sucupira.coletaonline.dao.TipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve Tipo de Produção
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorTipoProducao extends ProcessadorSucupira{
	
	@Inject
	private TipoProducaoDao dao;
	
	/**
	 * Responsável por cadastrar um {@link TipoProducao}
	 * 
	 * @param tipo
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void cadastrar(TipoProducao tipo) throws NegocioException, DAOException{
		validate(tipo);
		
		tipo.setNome(tipo.getNome().toUpperCase());
		tipo.setDataInicio(new Date());
		tipo.setDataFim(null);
		
		save(tipo);
	}
	
	/**
	 * Responsável por atualizar as informações de um {@link TipoProducao}
	 * 
	 * @param tipo
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void alterar(TipoProducao tipo) throws NegocioException, DAOException{
		validate(tipo);
		tipo.setNome(tipo.getNome().toUpperCase());
		update(tipo);
	}
	
	/**
	 * Responsável por validar os dados referentes a {@link TipoProducao}
	 * 
	 * @param tipo
	 * @throws NegocioException
	 */
	private void validate(TipoProducao tipo) throws NegocioException{
		if(dao.existeTipoProducao(tipo.getId(), tipo.getNome()))
			throw new NegocioException("O Tipo de Produção informado já existe no sistema.");
	}

}
