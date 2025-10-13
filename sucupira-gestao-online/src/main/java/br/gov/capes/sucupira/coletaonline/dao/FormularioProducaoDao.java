package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioProducaoArea;
import br.gov.capes.sucupira.coletaonline.dominio.ItemFormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItem;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItemFormulario;
import br.gov.capes.sucupira.coletaonline.dominio.TipoDadoItemFormulario;
import br.gov.capes.sucupira.coletaonline.dominio.ValorItemFormularioProducao;

/**
 * Responsável realizar as consultas que diz respeito aos formulários de produção
 * 
 * @author Thalisson Muriel
 *
 */
public class FormularioProducaoDao extends GenericDao {
	
	private static final long serialVersionUID = 9094755463581655413L;

	/**
	 * Verifica se já existe um formulário de produção com o mesmo nome

	 * @return
	 */
	public boolean existeFormularioProducaoAreas(long idSubtipo, long idTipoProducao, long idFormulario, long anoReferencia, List<AreaAvaliacao> areas){
		try {
			String hql = "SELECT COUNT(formulario.id) " +
					"      FROM FormularioProducao formulario " +
					"           JOIN formulario.subtipo subtipo " +
					"           JOIN formulario.tipo tipo " +
					"     WHERE tipo.id = :idTipoProducao " +
					"       AND subtipo.id = :idSubtipo " +
					"       AND formulario.dataFim IS NULL " +
					"       AND formulario.anoReferencia = :anoReferencia ";
			
			if(idFormulario > 0)
				hql += "AND formulario.id != :idFormulario";
			
			
			if (ValidatorUtil.isNotEmpty(areas)) // Se buscar com areas, verificar se existe o formulario associado as áreas informadas
				hql += " AND formulario.id IN (SELECT fpa.formulario.id FROM FormularioProducaoArea fpa WHERE " + SQLUtil.gerarStringIn("fpa.area.id", areas) + ") ";
			else // Se buscar sem área, verificar se existe o formulário sem área
				hql += " AND formulario.id NOT IN (SELECT fpa.formulario.id FROM FormularioProducaoArea fpa ) ";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idTipoProducao", idTipoProducao);
			q.setParameter("idSubtipo", idSubtipo);
			q.setParameter("anoReferencia", new Long(anoReferencia).intValue());
			
			if(idFormulario > 0)
				q.setParameter("idFormulario", idFormulario);
						
			Long qtFormularios = (Long)q.getSingleResult();
			
			if(qtFormularios > 0)
				return true;
			else
				return false;
		} catch (NoResultException e) {
			return false;
		}
	}
	
	/**
	 * Responsável por realizar uma consulta geral dos {@link FormularioProducao}
	 * 
	 * @param nome
	 * @param idCalendario
	 * @param situacao
	 * @param paginacao
	 * @return
	 */
	public List<FormularioProducao> findGeral(String nome,  Boolean situacao, Boolean situacaoCalendario, PaginacaoListagem paginacao){
		boolean whereFormulario = (nome != null && !nome.isEmpty() ? true : false);
		boolean whereSituacao = (situacao != null ? true : false);
		
		String select = "SELECT formulario ";
		
		String hql = "FROM FormularioProducao formulario " +
				" WHERE 1 = 1 ";
		
		if(whereFormulario)
			hql += "AND " + SQLUtil.gerarLikeSemAcentos("formulario.nome", ":nomeFormulario") + " ";
		
		
		if(whereSituacao){
			if(situacao)
				hql += "AND formulario.dataFim IS NULL ";
			else
				hql += "AND formulario.dataFim IS NOT NULL ";
		}
		
		hql += "ORDER BY formulario.nome ";
		
		Query q = getEntityManager().createQuery(select+hql);
		
		if(whereFormulario)
			q.setParameter("nomeFormulario", "%"+nome.toUpperCase()+"%");
		
		
		if(paginacao != null){
			Query count = getEntityManager().createQuery("SELECT COUNT(formulario.id) " + hql);
			
			if(whereFormulario)
				count.setParameter("nomeFormulario", "%"+nome.toUpperCase()+"%");
			
			
			paginacao.setTotalRegistros(((Long)count.getSingleResult()).intValue());
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<FormularioProducao> formularios = q.getResultList();
		
		return formularios;
	}
	
	/**
	 * Responsável por recuperar todos {@link ItemFormularioProducao}
	 * 
	 * @return
	 */
	public List<ItemFormularioProducao> findItens(long idFormulario){
		String hql = "SELECT distinct item " +
				"FROM ItemFormularioProducao item " +
				"WHERE item.formulario.id = :idFormulario " +
				"	AND item.ativo = :ativo " +
				"	AND item.dataExclusao IS NULL " +
				"ORDER BY item.numeroOrdem";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idFormulario", idFormulario);
		q.setParameter("ativo", Boolean.TRUE);
		
		@SuppressWarnings("unchecked")
		List<ItemFormularioProducao> itens = q.getResultList();
		
		for(ItemFormularioProducao i : itens){
			if(i.getTipoDado().isAutocomplete())
				i.getListaValor().getListaValoresItemFormulario().iterator();
		}
		
		return itens;
	}
	
	/**
	 * Recupera o {@link FormularioProducao} de acordo com o tipo, subtipo, área e ano 
	 * 
	 * @param idTipo
	 * @param idSubtipo
	 * @return
	 */
	public FormularioProducao findByTipoSubTipoAreaEAno(long idTipo, long idSubtipo, long idArea, int ano){
		if (ValidatorUtil.isEmpty(idTipo) || ValidatorUtil.isEmpty(idSubtipo) || ValidatorUtil.isEmpty(ano)) {
			return null;
		}
		
		try {
			StringBuilder sql = new StringBuilder();
			// Formulário específico para a área
			sql.append(" SELECT FP.ID_FORMULARIO_PRODUCAO, FP.NM_FORMULARIO_PRODUCAO ");
			sql.append("   FROM PPG_ONLINE.FORMULARIO_PRODUCAO FP ");
			sql.append("        INNER JOIN PPG_ONLINE.FORMULARIO_PRODUCAO_AREA FPA ON FPA.ID_FORMULARIO_PRODUCAO = FP.ID_FORMULARIO_PRODUCAO ");
			sql.append("  WHERE FP.DH_FIM IS NULL  ");
			sql.append("    AND FP.ID_TP_PRODUCAO = :idTipo ");
			sql.append("    AND FP.ID_TP_SUBTP_PRODUCAO = :idSubtipo ");
			sql.append("    AND (:idArea > 0 AND FPA.ID_AREA_AVALIACAO = :idArea OR :idArea = 0 AND 1 = 2) ");
			sql.append("    AND FP.AN_REFERENCIA = (SELECT MAX(FP2.AN_REFERENCIA) ");
			sql.append("                              FROM PPG_ONLINE.FORMULARIO_PRODUCAO FP2 ");
			sql.append("                                   INNER JOIN PPG_ONLINE.FORMULARIO_PRODUCAO_AREA FPA2 ON FPA2.ID_FORMULARIO_PRODUCAO = FP2.ID_FORMULARIO_PRODUCAO ");
			sql.append("                             WHERE FP2.DH_FIM IS NULL ");
			sql.append("                               AND FP2.ID_TP_PRODUCAO = FP.ID_TP_PRODUCAO ");
			sql.append("                               AND FP2.ID_TP_SUBTP_PRODUCAO = FP.ID_TP_SUBTP_PRODUCAO ");
			sql.append("                               AND FPA2.ID_AREA_AVALIACAO = FPA.ID_AREA_AVALIACAO ");
			sql.append("                               AND FP2.AN_REFERENCIA <= :ano) ");
			sql.append(" UNION ALL ");
			// Formulário Genérico
			sql.append("  SELECT FP.ID_FORMULARIO_PRODUCAO, FP.NM_FORMULARIO_PRODUCAO ");
			sql.append("   FROM PPG_ONLINE.FORMULARIO_PRODUCAO FP ");
			sql.append("  WHERE FP.DH_FIM IS NULL  ");
			sql.append("    AND FP.ID_TP_PRODUCAO = :idTipo ");
			sql.append("    AND FP.ID_TP_SUBTP_PRODUCAO = :idSubtipo ");
			sql.append("    AND FP.AN_REFERENCIA = (SELECT MAX(FP2.AN_REFERENCIA) ");
			sql.append("                              FROM PPG_ONLINE.FORMULARIO_PRODUCAO FP2 ");
			sql.append("                             WHERE FP2.DH_FIM IS NULL ");
			sql.append("                               AND FP2.ID_TP_PRODUCAO = FP.ID_TP_PRODUCAO ");
			sql.append("                               AND FP2.ID_TP_SUBTP_PRODUCAO = FP.ID_TP_SUBTP_PRODUCAO ");
			sql.append("    						   AND NOT EXISTS (SELECT 1 ");
			sql.append("                      				FROM PPG_ONLINE.FORMULARIO_PRODUCAO_AREA FPA  ");
			sql.append("                     				WHERE FPA.ID_FORMULARIO_PRODUCAO = FP2.ID_FORMULARIO_PRODUCAO) ");
			sql.append("                               AND FP2.AN_REFERENCIA <= :ano) ");
			sql.append("    AND NOT EXISTS (SELECT 1 ");
			sql.append("                      FROM PPG_ONLINE.FORMULARIO_PRODUCAO_AREA FPA  ");
			sql.append("                     WHERE FPA.ID_FORMULARIO_PRODUCAO = FP.ID_FORMULARIO_PRODUCAO) ");
			
			Query q = getEntityManager().createNativeQuery(sql.toString());
			q.setParameter("idTipo", idTipo);
			q.setParameter("idSubtipo", idSubtipo);
			q.setParameter("idArea", idArea);
			q.setParameter("ano", ano);
						
			@SuppressWarnings("unchecked")
			List<Object[]> lista = q.getResultList();
			
			if(ValidatorUtil.isNotEmpty(lista)) {
				FormularioProducao fp = new FormularioProducao();
				
				int i = 0;
				
				fp.setId(parseLong(lista.get(0)[i++]));
				fp.setNome(parseString(lista.get(0)[i++]));
				return fp;
			}
			return null;
		} catch (NoResultException e) {
			return null;
		}
	}
	
	/**
	 * Recupera os {@link FormularioProducao} agrupando por tipo e subtipo
	 * 
	 * @return
	 */
	public Map<Pair<Long, Long>, List<FormularioProducao>> findFormularios(){
		String hql = 	" SELECT DISTINCT formulario, fpa " +
						" FROM FormularioProducaoArea fpa " +
						" RIGHT JOIN fpa.formulario formulario " +
						" JOIN formulario.itens item " +
						" WHERE formulario.dataFim IS NULL " +
						" ORDER BY formulario.anoReferencia DESC ";
	
		Query q = getEntityManager().createQuery(hql);
		
		Map<Pair<Long, Long>, List<FormularioProducao>> mapa = new HashMap<Pair<Long, Long>, List<FormularioProducao>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<FormularioProducao> formularios = new ArrayList<>();
		
		for(Object obj[] : lista){
			
			FormularioProducao formulario = (FormularioProducao) obj[0];
			FormularioProducaoArea fpa = (FormularioProducaoArea) obj[1];
			
			boolean jaAdicionado = false;
			for (FormularioProducao form : formularios) {
				if (formulario.getId() == form.getId()) {
					jaAdicionado = true;
					if (fpa != null)
						form.getAreas().add(fpa.getArea());
					break;
				}
			}
			
			if (!jaAdicionado) {
				
				if (fpa != null) {
					formulario.setAreas(new ArrayList<AreaAvaliacao>());
					formulario.getAreas().add(fpa.getArea());
				}
				
				if(ValidatorUtil.isNotEmpty(formulario.getItens()))
					formulario.getItens().iterator();
				
				for(ItemFormularioProducao item : formulario.getItens())
					if(item.getTipoDado().isAutocomplete())
						item.getListaValor().getClasse();
				
				formularios.add(formulario);
			} 
			
			
		}
		
		for (FormularioProducao formulario : formularios) {
			Pair<Long, Long> par = new Pair<Long, Long>(formulario.getTipo().getId(), formulario.getSubtipo().getId());
			
			boolean contemPar = false;
			for (Pair<Long, Long> p : mapa.keySet()) {
				if (par.equals(p)) {
					contemPar = true;
					mapa.get(p).add(formulario);
					break;
				}
			}
			
			if (!contemPar) {
				List<FormularioProducao> l = new ArrayList<FormularioProducao>();
				l.add(formulario);
				mapa.put(par, l);
			}
			
		}
		
		
		return mapa;
	}
	
	/**
	 * Retorna um map com as informações de lista
	 * @param idFormulario
	 * @param idTipoProducao
	 * @param idSubtipoProducao
	 * @return
	 */
	public HashMap<Long, List<ListaValorItemFormulario>> findListaValorItemFormularioByTipoSubTipoProducao(long idFormulario, long idTipoProducao, long idSubtipoProducao){
		
		Collection<Long> idsFormulario = new ArrayList<Long>();
		if(idFormulario > 0)
			idsFormulario.add(idFormulario);
		
		return findListaValorItemFormularioByTipoSubTipoProducao(idsFormulario, idTipoProducao, idSubtipoProducao);
	}
	
	/**
	 * Retorna um map com as informações de lista
	 * @param idFormulario
	 * @param idTipoProducao
	 * @param idSubtipoProducao
	 * @return
	 */
	public HashMap<Long, List<ListaValorItemFormulario>> findListaValorItemFormularioByTipoSubTipoProducao(Collection<Long> idsFormulario, long idTipoProducao, long idSubtipoProducao){
		String sql = "SELECT DISTINCT l.ID_LISTA, li.ID_LISTA_ITEM, li.DS_VALOR_ITEM_LISTA " +
				"	  FROM PPG_ONLINE.ITEM_FORMULARIO_PRODUCAO ifp " +
				"		JOIN PPG_ONLINE.FORMULARIO_PRODUCAO fp ON fp.ID_FORMULARIO_PRODUCAO = ifp.ID_FORMULARIO_PRODUCAO" +
				"		JOIN PPG_ONLINE.LISTA l ON l.ID_LISTA = ifp.ID_LISTA" +
				"		JOIN PPG_ONLINE.LISTA_ITEM li ON li.ID_LISTA = l.ID_LISTA" +
				"	  WHERE fp.DH_FIM IS NULL " +
				"		AND ifp.IN_ATIVO = :ativo " +
				"		AND ifp.DH_EXCLUSAO IS NULL ";
		
		if(isNotEmpty(idsFormulario))
			sql += " AND " + SQLUtil.gerarStringIn("fp.ID_FORMULARIO_PRODUCAO", idsFormulario);
		if(idTipoProducao > 0)
			sql += " AND fp.ID_TP_PRODUCAO = :idTipoProducao ";
		if(idSubtipoProducao > 0)
			sql += " AND fp.ID_TP_SUBTP_PRODUCAO = :idSubtipoProducao ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ativo", Boolean.TRUE);
		
		if(idTipoProducao > 0)
			q.setParameter("idTipoProducao", idTipoProducao);
		if(idSubtipoProducao > 0)
			q.setParameter("idSubtipoProducao", idSubtipoProducao);
		
		HashMap<Long, List<ListaValorItemFormulario>> resultado = new HashMap<Long, List<ListaValorItemFormulario>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> objetos = q.getResultList();
		for (Object[] obj : objetos){
			
			int i = 0;
			
			Long idLista = parseLong(obj[i++]);
			ListaValorItemFormulario listavalor = new ListaValorItemFormulario();
			listavalor.setListaValorItem(new ListaValorItem());
			listavalor.getListaValorItem().setId(idLista);
			listavalor.setId(parseInteger(obj[i++]));
			listavalor.setValor(parseString(obj[i++]));
			
			if (!resultado.containsKey(idLista))
				resultado.put(idLista, new ArrayList<ListaValorItemFormulario>());
			
			if (!resultado.get(idLista).contains(listavalor))
				resultado.get(idLista).add(listavalor);
		}
		
		return resultado;
	}
	
	
	/**
	 * Retorna uma lista de valor de itens de producao
	 * @param idProducao
	 * @return
	 */
	public ItemFormularioProducao findListaValorItemFormulario(Long idProducao){
		String sql = " SELECT DISTINCT  ifp.DS_TITULO_ITEM, "
				   + " vlrItemForm.DH_ULTIMA_ALTERACAO "
				   + " FROM PPG_ONLINE.PRODUCAO p "
				   + " JOIN PPG_ONLINE.TP_PRODUCAO tpP ON tpP.ID_TP_PRODUCAO = p.ID_TP_PRODUCAO "
				   + " JOIN PPG_GESTAO.PROGRAMA_PPG ppg  ON ppg.ID_PROGRAMA  = p.ID_PROGRAMA "
				   + " JOIN PPG_ONLINE.ITEM_FORM_PRODUCAO_VALOR vlrItemForm ON vlrItemForm.ID_PRODUCAO_INTELECTUAL = p.ID_PRODUCAO_INTELECTUAL "
				   + " JOIN PPG_ONLINE.ITEM_FORMULARIO_PRODUCAO ifp  ON ifp.ID_ITEM_FORMULARIO_PRODUCAO = vlrItemForm.ID_ITEM_FORMULARIO_PRODUCAO "
				   + " JOIN PPG_ONLINE.FORMULARIO_PRODUCAO fp ON fp.ID_FORMULARIO_PRODUCAO = ifp.ID_FORMULARIO_PRODUCAO "
				   + " WHERE 1=1 "
				   + " AND ifp.IN_ATIVO = 1 "
				   + " AND ifp.DH_EXCLUSAO IS NULL "
				   + " AND EXTRACT(YEAR FROM vlrItemForm.DH_ULTIMA_ALTERACAO) < fp.AN_REFERENCIA"
				   + " AND p.ID_PRODUCAO_INTELECTUAL = :idProducao ";
		
	
		        Query q = getEntityManager().createNativeQuery(sql);
	
		     	q.setParameter("idProducao", idProducao);
		     	
		@SuppressWarnings("unchecked")
		List<Object[]> objetos = q.getResultList();
		ItemFormularioProducao item = new ItemFormularioProducao();
		for (Object[] obj : objetos){
			int i = 0;
			item.setLabel(parseString(obj[i++]));
			item.setDhUltimaAlteracao(parseDate(obj[i++]));
			break;
		}
		
		return item;
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	public ItemFormularioProducao findItemById(long idItem){
		String sql = "SELECT " +
				" item.ID_FORMULARIO_PRODUCAO, item.ID_ITEM_FORMULARIO_PRODUCAO, item.DS_TITULO_ITEM, item.NR_ORDEM, " +
				" tipo.ID_TIPO_DADO_ITEM_FORMULARIO, tipo.NM_TIPO_DADO_ITEM_FORMULARIO " + 
				" FROM PPG_ONLINE.item_formulario_producao item " + 
				" JOIN PPG_ONLINE.TIPO_DADO_ITEM_FORMULARIO tipo ON tipo.ID_TIPO_DADO_ITEM_FORMULARIO = item.ID_TIPO_DADO_ITEM_FORMULARIO " + 
				" WHERE item.ID_ITEM_FORMULARIO_PRODUCAO = :idItem " +
				" AND item.IN_ATIVO = :ativo " + 
				" AND item.DH_EXCLUSAO IS NULL ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ativo", Boolean.TRUE);
		q.setParameter("idItem", idItem);
		
		@SuppressWarnings("unchecked")
		List<Object[]> objetos = q.getResultList();
		
		ItemFormularioProducao item = new ItemFormularioProducao();
		for (Object[] obj : objetos){
			int i = 0;
			item.setFormulario(new FormularioProducao());
			item.getFormulario().setId(parseLong(obj[i++]));
			item.setId(parseLong(obj[i++]));
			item.setLabel(parseString(obj[i++]));
			item.setNumeroOrdem(parseLong(obj[i++]));
			item.setTipoDado(new TipoDadoItemFormulario());
			item.getTipoDado().setId(parseLong(obj[i++]));
			item.getTipoDado().setNome(parseString(obj[i++]));
			
		}
		
		return item;
	}
	
	public boolean isItemDeFormularioDeProducaoUtilizado(long idItem){
		String sql = "SELECT 1 " +
					 "  FROM PPG_ONLINE.ITEM_FORMULARIO_PRODUCAO IFP " +
					 " WHERE IFP.ID_ITEM_FORMULARIO_PRODUCAO = :idItem " +
					 "   AND EXISTS (SELECT 1 " +
                     "                 FROM PPG_ONLINE.ITEM_FORM_PRODUCAO_VALOR IFPV " + 
                     "                WHERE IFPV.ID_ITEM_FORMULARIO_PRODUCAO = IFP.ID_ITEM_FORMULARIO_PRODUCAO) ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idItem", idItem);
		
		return q.getResultList().size() > 0;
	}
	
	public List<BigDecimal> getIdItemSeTipoUploadByIdProucao(long idProducao) {
		
		String sql = " SELECT item.ID_ITEM_FORMULARIO_PRODUCAO FROM " + 
				"	ppg_online.item_formulario_producao item " + 
				" where item.ID_FORMULARIO_PRODUCAO = " + 
				"	(SELECT DISTINCT item.ID_FORMULARIO_PRODUCAO " + 
				"	FROM ppg_online.item_form_producao_valor valor " + 
				"   LEFT JOIN ppg_online.item_formulario_producao item " + 
				"   ON item.ID_ITEM_FORMULARIO_PRODUCAO = valor.ID_ITEM_FORMULARIO_PRODUCAO" + 
				"   WHERE valor.ID_PRODUCAO_INTELECTUAL = :idProducao " + 
				"   AND item.IN_ATIVO = 1)" + 
				"   AND item.ID_TIPO_DADO_ITEM_FORMULARIO = " + TipoDadoItemFormulario.UPLOAD;
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idProducao", idProducao);
		
		List<BigDecimal> list = q.getResultList();
		
		return list;
	}
	
	public List<String> getValoresItensPreenchidos(long idProducao, List<BigDecimal> idItens) {
		
		String sql = "SELECT valor.TX_VALOR  FROM" + 
				" ppg_online.item_form_producao_valor valor " + 
				" WHERE " + SQLUtil.gerarStringIn("valor.ID_ITEM_FORMULARIO_PRODUCAO", idItens)+
				" AND valor.ID_PRODUCAO_INTELECTUAL = :idProducao";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idProducao", idProducao);
		
		List<String> list = q .getResultList();
		
		return list;
	}
	
	public ValorItemFormularioProducao getValorItem(long idProducao, long idItem) {
		
		String sql = "SELECT valor.id_item_form_producao_valor, valor.TX_VALOR  FROM" + 
				" ppg_online.item_form_producao_valor valor " + 
				" WHERE valor.ID_ITEM_FORMULARIO_PRODUCAO = :idItem" +
				" AND valor.ID_PRODUCAO_INTELECTUAL = :idProducao";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idProducao", idProducao);
		q.setParameter("idItem", idItem);
		
		List<Object[]> list = q .getResultList();
		
		ValorItemFormularioProducao valor = new ValorItemFormularioProducao();
		for(Object[] obj : list) {
			int i = 0;
			
			valor.setId(parseLong(obj[i++]));
			valor.setValor(parseString(obj[i++]));
		}
		
		return valor;
	}

}
