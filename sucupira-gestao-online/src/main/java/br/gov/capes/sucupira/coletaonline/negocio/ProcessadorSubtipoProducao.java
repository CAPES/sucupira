package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.Date;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.SubtipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.SubtipoProducaoVigenciaDao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducaoVigencia;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve Subtipo de Produção.
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorSubtipoProducao extends ProcessadorSucupira{
	
	/** Representa as consultas referente ao sub tipo de produção */
	@Inject
	private SubtipoProducaoDao dao;
	
	/** Representa as consultas referente sub tipo de produção em vingência */
	@Inject
	private SubtipoProducaoVigenciaDao daoSbTpProdVigencia;
	
	/**
	 * Responsável por cadastrar um {@link SubtipoProducao}
	 * 
	 * @param subtipo
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void cadastrar(SubtipoProducao subtipo) throws NegocioException, DAOException{
		subtipo.setTipo(getGenericDao().findByPrimaryKey(subtipo.getTipo()));
		subtipo.setNome(subtipo.getNome().trim().toUpperCase());
		subtipo.setInAtivo(Boolean.TRUE);
		
		if(ValidatorUtil.isEmpty(subtipo.getTipoProducaoQualis()))
			subtipo.setTipoProducaoQualis(null);
		
		validate(subtipo);
		
		save(subtipo);
		
		salvarHistoricoAtivarDesativar(subtipo);
	}
	
	/**
	 * Responsável por atualizar as informações de um {@link SubtipoProducao}
	 * 
	 * @param subtipo
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void alterar(SubtipoProducao subtipo) throws NegocioException, DAOException{
		subtipo.setTipo(getGenericDao().findByPrimaryKey(subtipo.getTipo()));
		subtipo.setNome(subtipo.getNome().toUpperCase());
		
		if(ValidatorUtil.isEmpty(subtipo.getTipoProducaoQualis()))
			subtipo.setTipoProducaoQualis(null);
		
		validate(subtipo);
		
		update(subtipo);
		
		salvarHistoricoAtivarDesativar(subtipo);
	}
	
	/**
	 * Método responsável em ativar ou desativar um {@link SubtipoProducao} em vingência
	 * 
	 * @param subtipo
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void salvarHistoricoAtivarDesativar (SubtipoProducao subtipo) throws DAOException, NegocioException{
		SubtipoProducaoVigencia subtpProdVigencia;
			
		if (subtipo.isAtivo()){
			subtpProdVigencia = new SubtipoProducaoVigencia();
			subtpProdVigencia.setSubtipoProducao(subtipo);
			subtpProdVigencia.setDataInicio(new Date());
			if(daoSbTpProdVigencia.existeDataInicio(subtipo.getId(), new Date())){
				subtipo.setInAtivo(false);
				update(subtipo);
				throw new NegocioException("Não é possível ativar esse Subtipo.");
			}
			save(subtpProdVigencia);
		}
		else{
			subtpProdVigencia = daoSbTpProdVigencia.findBySubtipoProducao(subtipo.getId());
			if(subtpProdVigencia == null){
				subtpProdVigencia = new SubtipoProducaoVigencia();
				subtpProdVigencia.setSubtipoProducao(subtipo);
				subtpProdVigencia.setDataInicio(new Date());
				subtpProdVigencia.setDataFim(new Date());
				save(subtpProdVigencia);
			}
			else{
				subtpProdVigencia.setDataFim(new Date());
				update(subtpProdVigencia);
			}

		}
	}
	
	/**
	 * Verifica se os campos obrigatórios referentes a {@link SubtipoProducao}
	 * foram preenchidos
	 *  
	 * @param subtipo
	 * @throws NegocioException
	 */
	private void validate(SubtipoProducao subtipo) throws NegocioException{
		if(dao.existeSubtipoProducao(subtipo.getId(), subtipo.getTipo().getId(), subtipo.getNome()))
			throw new NegocioException("O Subtipo de Produção informado já existe no sistema.");
		
		if(!subtipo.getTipo().isAtivo())
			throw new NegocioException("O Tipo de Produção informado está inativo.");
	}

}
