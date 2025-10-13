package br.gov.capes.sucupira.avaliacao.negocio;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dao.GrupoConceitoDao;
import br.gov.capes.sucupira.avaliacao.dominio.GrupoConceito;
import br.gov.capes.sucupira.avaliacao.dominio.ItemGrupoConceito;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por persistir os dados do Grupo de Conceito
 * 
 * @author Cristiano Alves
 *
 */
@Stateless
public class ProcessadorGrupoConcento extends ProcessadorSucupira {

	/** Responsável pelas consultas referentes a grupo de conceito */
	@Inject
	private GrupoConceitoDao dao;
	
	/**
	 * Responsável por realizar o cadastro de um Grupo de Conceito
	 * 
	 * @param grupoConceito
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void cadastrar(GrupoConceito grupoConceito) throws DAOException, NegocioException{
		GrupoConceito grupoExistente = dao.findGrupoMesmoNome(grupoConceito.getNome());
		
		if(!ValidatorUtil.isEmpty(grupoExistente))
			if(grupoExistente.isAtivo())
				throw new NegocioException("Já existe um Grupo de Conceito cadastrado com o mesmo nome.");
		
		if(grupoExistente != null){
			List<ItemGrupoConceito> novosItens = grupoConceito.getItens();
			
			List<ItemGrupoConceito> itensAntigos = getGenericDao().findByField(ItemGrupoConceito.class, "grupoConceito.id", grupoExistente.getId());
			
			for (ItemGrupoConceito item : itensAntigos)
				remove(item);
			
			grupoConceito = grupoExistente;
			
			grupoConceito.setItens(new ArrayList<ItemGrupoConceito>());
			grupoConceito.setItens(novosItens);
		}
		
		grupoConceito.setAtivo(true);
		saveOrUpdate(grupoConceito);

		for (ItemGrupoConceito item : grupoConceito.getItens()) {
			item.setGrupoConceito(grupoConceito);
			saveOrUpdate(item);
		}
	}
	
	/**
	 * Responsável por realizar a alteração de um Grupo de Conceito
	 * 
	 * @param grupoConceito
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void alterar(GrupoConceito grupoConceito) throws DAOException, NegocioException{
		
		if(dao.existeGrupoConceito(grupoConceito.getId(), grupoConceito.getNome()))
			throw new NegocioException("Já existe um Grupo de Conceito cadastrado com o mesmo nome.");
		
		update(grupoConceito);

		if(!ValidatorUtil.isEmpty(grupoConceito.getItensRemovidos())){
			for (ItemGrupoConceito itemRemovido : grupoConceito.getItensRemovidos()) {
				remove(itemRemovido);
			}
		}
		
		atualizarOrdem(grupoConceito);
		
		for (ItemGrupoConceito item : grupoConceito.getItens()) {
			item.setGrupoConceito(grupoConceito);
			saveOrUpdate(item);
		}
	}

	/**
	 * Responsável por realizar a atualização da ordem dos itens de um Grupo de Conceito
	 * 
	 * @param grupoConceito
	 * @throws DAOException
	 */
	public void atualizarOrdem(GrupoConceito grupoConceito) throws DAOException{
		for (ItemGrupoConceito item : grupoConceito.getItens()) {
			if(item.getOrdem() != item.getOrdemAnterior()){
				if(item.getId() == 0)
					item.setGrupoConceito(grupoConceito);
				
				ItemGrupoConceito itemAux = new ItemGrupoConceito();
				long ordemAux = item.getOrdem();
				long ordemAnterioAux = item.getOrdemAnterior();
				
				for (ItemGrupoConceito itemGrupoConceito : grupoConceito.getItens()) {
					if(itemGrupoConceito.getOrdem() == ordemAux){
						itemAux = itemGrupoConceito;
						itemGrupoConceito.setOrdem(-1);
						
						saveOrUpdate(itemGrupoConceito);
						break;
					}
				}
				
				saveOrUpdate(item);
				itemAux.setOrdem(ordemAnterioAux);
				saveOrUpdate(itemAux);
			}
		}
	}
	
	/**
	 * Responsável por remover um Grupo de Conceito
	 * 
	 * @param grupoConceito
	 * @throws DAOException
	 */
	public void remover(GrupoConceito grupoConceito) throws NegocioException, DAOException {
		if(dao.grupoConceitoEmUso(grupoConceito))
			throw new NegocioException("Grupo de Conceito não pode ser removido.");
		
		getGenericDao().updateField(GrupoConceito.class, grupoConceito.getId(), "ativo", false);
	}
}
