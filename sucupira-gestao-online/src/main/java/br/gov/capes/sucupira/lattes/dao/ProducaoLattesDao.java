package br.gov.capes.sucupira.lattes.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.lattes.dominio.ProducaoLattes;

/**
 * 
 * @author Thalisson Muriel
 *
 */
public class ProducaoLattesDao extends GenericDao{
	
	/**
	 * 
	 * @param idCurriculo
	 * @param ano
	 * @return
	 */
	public List<ProducaoLattes> findByCurriculoAnoPrograma(long idCurriculo, int ano, long idPrograma){
		String sql = "select /*+PARALLEL(optimizer_index_caching,20)*/ " +
				"pl.ID_PRODUCAO_LATTES, pl.TX_XML_DETALHAMENTO, " +
				"pl.AN_BASE, pl.ID_NATUREZA_PRODUCAO, tipo.NM_TP_PRODUCAO, " +
				"pl.ID_TIPO_PRODUCAO, subtipo.NM_TP_SUBTP_PRODUCAO, " +
				"pl.DS_TITULO_PRODUCAO, pl.CD_SEQUENCIA_PRODUCAO_LATTES, " +
				"pl.in_grande_colaboracao, pl.in_cadastro_todos_autores, " +
				"clp.ID_CURRICULO_LATTES_PRODUCAO, clp.ID_CURRICULO_LATTES, " +
				"clp.ID_PRODUCAO_LATTES as id, clp.ID_PRODUCAO_INTELECTUAL " +
				"from PPG_INTEGRACAO_LATTES.CURRICULO_LATTES_PRODUCAO clp " +
				"join PPG_INTEGRACAO_LATTES.PRODUCAO_LATTES pl " +
				"  on clp.ID_PRODUCAO_LATTES = pl.ID_PRODUCAO_LATTES " +
				"	and pl.AN_BASE = :ano " +
				"	and clp.ID_CURRICULO_LATTES = :idCurriculo " +
				"join ppg_online.tp_producao tipo " +
				"	on pl.ID_NATUREZA_PRODUCAO = tipo.ID_TP_PRODUCAO " +
				"join ppg_online.tp_subtp_producao subtipo " +
				"	on pl.ID_TIPO_PRODUCAO = subtipo.ID_TP_SUBTP_PRODUCAO " +
				"left join ppg_online.producao producao " +
				"	on clp.ID_PRODUCAO_INTELECTUAL = producao.ID_PRODUCAO_INTELECTUAL " +
				"where producao.id_programa = :idPrograma ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ano", ano);
		q.setParameter("idCurriculo", idCurriculo);
		q.setParameter("idPrograma", idPrograma);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<ProducaoLattes> producoesLattes = new ArrayList<ProducaoLattes>();
		
		for(Object[] obj: lista){
			int i = 0;
			
			ProducaoLattes producao = new ProducaoLattes();
			producao.inicializa();
			producao.getCurriculoProducaoLattes().inicializa();
			
			producao.setId(parseLong(obj[i++]));
			producao.setXmlProducao(parseString(obj[i++]));
			producao.setAno(parseInteger(obj[i++]));
			producao.getTipo().setId(parseLong(obj[i++]));
			producao.getTipo().setNome(parseString(obj[i++]));
			producao.getSubtipo().setId(parseLong(obj[i++]));
			producao.getSubtipo().setNome(parseString(obj[i++]));
			producao.setTitulo(parseString(obj[i++]));
			producao.setCdSeqProdLattes(parseString(obj[i++]));
			producao.setGrandeColaboracao(parseBoolean(obj[i++]));
			producao.setCadastroTodosAutores(parseBoolean(obj[i++]));
			
			producao.getCurriculoProducaoLattes().setId(parseLong(obj[i++]));
			producao.getCurriculoProducaoLattes().getCurriculo().setId(parseLong(obj[i++]));
			producao.getCurriculoProducaoLattes().getProducaoLattes().setId(parseLong(obj[i++]));
			producao.getCurriculoProducaoLattes().getProducao().setId(parseLong(obj[i++]));
			
			producoesLattes.add(producao);
		}
		
		return producoesLattes;
	}

}