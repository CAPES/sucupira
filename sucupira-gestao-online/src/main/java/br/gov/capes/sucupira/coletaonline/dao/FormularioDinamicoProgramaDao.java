package br.gov.capes.sucupira.coletaonline.dao;

import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.ItemFormularioDinamico;
import br.gov.capes.sucupira.coletaonline.dominio.MetadadosPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.TipoDadoItemFormulario;
import br.gov.capes.sucupira.coletaonline.dominio.ValorItemFormularioDinamico;

public class FormularioDinamicoProgramaDao extends GenericDao {
	
	private static final long serialVersionUID = 9094755463581655413L;

	
	/**
	 * Responsável por recuperar todos {@link ItemFormularioDinamico}
	 * 
	 * @return
	 */
	public List<ItemFormularioDinamico> findItens(long idMetadado){
		String hql = "SELECT distinct item " +
				"FROM ItemFormularioDinamico item " +
				"WHERE item.metadado.id = :idMetadado " +
				"	AND item.dataExclusao IS NULL " +
				"ORDER BY item.numeroOrdem";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idMetadado", idMetadado);
		
		@SuppressWarnings("unchecked")
		List<ItemFormularioDinamico> itens = q.getResultList();
		
		for(ItemFormularioDinamico i : itens){
			if(i.getTipoDado().isAutocomplete())
				i.getListaValor().getListaValoresItemFormulario().iterator();
		}
		
		return itens;
	}
	
	/**
	 * @param idItemDinamico
	 * @param idPrograma
	 * @return
	 */
	public ValorItemFormularioDinamico findItemValor(long idItemDinamico, long idPrograma){
		String sql = " SELECT valor.id_item_form_dinamico_valor, valor.TX_VALOR, valor.ds_valor " +
				" FROM ppg_online.item_form_dinamico_valor valor  " +
				" WHERE valor.id_item_formulario_dinamico = :idItemDinamico " +
				"	AND valor.id_programa = :idPrograma ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idItemDinamico", idItemDinamico);
		q.setParameter("idPrograma", idPrograma);
		
		ValorItemFormularioDinamico valor = new ValorItemFormularioDinamico();
		
		try {
			Object[] obj = (Object[]) q.getSingleResult();
			valor.setId(parseLong(obj[0]));
			valor.setTextoValor(parseString(obj[1]));
			valor.setValor(parseString(obj[2]));
		} catch (NoResultException e) {
			return null;
		}
		
		return valor;
	}
	
	/**
	 * @param idMetadado
	 * @param idPrograma
	 * @return
	 */
	public List<ItemFormularioDinamico> findItensComValores(long idMetadado, long idPrograma){
		List<ItemFormularioDinamico> itens = findItens(idMetadado);
		for(ItemFormularioDinamico i : itens){
			ValorItemFormularioDinamico valor = findItemValor(i.getId(), idPrograma);
			if(!ValidatorUtil.isEmpty(valor)) {
				i.setValorItem(valor);
				String value = ValidatorUtil.isEmpty(valor.getTextoValor()) ? valor.getValor() : valor.getTextoValor();
				i.setValor(value);				
			}
		}
		return itens;
	}

	
	/**
	 * @param idItem
	 * @return
	 */
	public ItemFormularioDinamico findItemById(long idItem){
		String sql = "SELECT " +
				" item.ID_METADADOS_PROGRAMA, item.ID_ITEM_FORMULARIO_DINAMICO, item.DS_TITULO_ITEM, item.NR_ORDEM, " +
				" tipo.ID_TIPO_DADO_ITEM_FORMULARIO, tipo.NM_TIPO_DADO_ITEM_FORMULARIO " + 
				" FROM PPG_ONLINE.item_formulario_dinamico item " + 
				" JOIN PPG_ONLINE.TIPO_DADO_ITEM_FORMULARIO tipo ON tipo.ID_TIPO_DADO_ITEM_FORMULARIO = item.ID_TIPO_DADO_ITEM_FORMULARIO " + 
				" WHERE item.ID_ITEM_FORMULARIO_DINAMICO = :idItem " +
				" AND item.IN_ATIVO = :ativo " + 
				" AND item.DH_EXCLUSAO IS NULL ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ativo", Boolean.TRUE);
		q.setParameter("idItem", idItem);
		
		@SuppressWarnings("unchecked")
		List<Object[]> objetos = q.getResultList();
		
		ItemFormularioDinamico item = new ItemFormularioDinamico();
		for (Object[] obj : objetos){
			int i = 0;
			item.setMetadado(new MetadadosPrograma());
			item.getMetadado().setId(parseLong(obj[i++]));
			item.setId(parseLong(obj[i++]));
			item.setLabel(parseString(obj[i++]));
			item.setNumeroOrdem(parseLong(obj[i++]));
			item.setTipoDado(new TipoDadoItemFormulario());
			item.getTipoDado().setId(parseLong(obj[i++]));
			item.getTipoDado().setNome(parseString(obj[i++]));
			
		}
		
		return item;
	}


}
