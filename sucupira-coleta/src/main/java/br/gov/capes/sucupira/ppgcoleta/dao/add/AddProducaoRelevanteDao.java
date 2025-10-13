package br.gov.capes.sucupira.ppgcoleta.dao.add;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddAutorProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddContexto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducaoRelevante;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaIes;

public class AddProducaoRelevanteDao extends GenericDao{

	/**
	 * Consulta responsável por pesquisar por produções intelectuais relevantes na foto
	 * @param idCalendario
	 * @param idsIes
	 * @param idsPrograma
	 * @param idsAreaAvaliacao
	 * @param idTipoSituacao
	 * @param paginacao
	 * @return
	 */
	public List<AddProducaoRelevante> findGeral(long idCalendario, long[] idsIes, long[] idsPrograma, long[] idsAreaAvaliacao, long[] idsAreaConhecimento, long idTipoSituacao, PaginacaoListagem paginacao) {
		
		String select =	 " SELECT DISTINCT addPrograma.id_add_foto_programa, addPrograma.dh_foto, " +
						 " calendario.id_calendario_evento, calendario.ds_calendario, calendario.an_base, " +
						 " addPrograma.cd_programa, addPrograma.nm_programa, addPrograma.nm_area_avaliacao, " +
						 " addProgramaIes.sg_ies, addProgramaIes.nm_ies, " +
						 
						 " addProducaoRelevante.id_add_producao_relevante, addProducaoRelevante.nr_ordem, " +
						 " addProducao.id_add_producao_intelectual, addProducao.nm_producao, addProducao.in_glosa, " +
						 " addProducao.nm_tipo_producao, addProducao.nm_subtipo_producao, " +
						 " addProducao.dt_producao, " +

						 " addContexto.nm_area_concentracao, addContexto.nm_linha_pesquisa, addContexto.nm_projeto ";
		
		StringBuilder sql = new StringBuilder();
		
		if(isNotEmpty(idTipoSituacao)){
			sql.append(" FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT addPrograma ");
		}else{
			sql.append(" FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA addPrograma ");
		}
						 
		sql.append(	 " JOIN ppg_coleta.add_producao_relevante addProducaoRelevante ON addProducaoRelevante.id_add_foto_programa = addPrograma.id_add_foto_programa " +
					 " JOIN ppg_coleta.add_producao_intelectual addProducao ON addProducao.id_add_producao_intelectual = addProducaoRelevante.id_add_producao_intelectual " +
					 " JOIN ppg_coleta.add_foto_programa_ies addProgramaIes ON addProgramaIes.id_add_foto_programa_ies = addProducao.id_add_foto_programa_ies " +
					 " LEFT JOIN ppg_coleta.add_contexto addContexto ON addContexto.id_add_contexto = addProducao.id_add_contexto " +
					 " JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON calendario.ID_CALENDARIO_EVENTO = addPrograma.ID_CALENDARIO_EVENTO " +
					 
					 " WHERE 1=1 ");
		
		if(isNotEmpty(idTipoSituacao)){
			sql.append(" AND addPrograma.tp_situacao = :idTipoSituacao ");
		}
	
		if(isNotEmpty(idsIes)){
			sql.append(" AND EXISTS ( " +
					"	SELECT 1 " +
					"	FROM PPG_COLETA.ADD_FOTO_PROGRAMA_IES filtro " +
					"	WHERE filtro.id_add_foto_programa = addPrograma.id_add_foto_programa " + 
					"	AND " + SQLUtil.gerarStringIn("filtro.id_ies", idsIes) +
					" ) ");
		}
		
		if(isNotEmpty(idsPrograma))
			sql.append(" AND " + SQLUtil.gerarStringIn("addPrograma.id_programa", idsPrograma));
		
		if(isNotEmpty(idsAreaAvaliacao))
			sql.append(" AND " + SQLUtil.gerarStringIn("addPrograma.id_area_avaliacao", idsAreaAvaliacao));
		
		if(isNotEmpty(idsAreaConhecimento))
			sql.append(" AND " + SQLUtil.gerarStringIn("addPrograma.id_area", idsAreaConhecimento));
		
		if(isNotEmpty(idCalendario))
			sql.append(" AND addPrograma.id_calendario_evento = :idCalendario ");
		
		sql.append(" ORDER BY addPrograma.nm_programa, addPrograma.cd_programa, addProducao.nm_producao ");
		
		Query q = getEntityManager().createNativeQuery(select+sql);
		
		if(isNotEmpty(idCalendario))
			q.setParameter("idCalendario", idCalendario);
		
		if(isNotEmpty(idTipoSituacao))
			q.setParameter("idTipoSituacao", idTipoSituacao);
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT addProducaoRelevante.id_add_producao_relevante)  " + sql);

			if(isNotEmpty(idCalendario))
				count.setParameter("idCalendario", idCalendario);
			
			if(isNotEmpty(idTipoSituacao))
				count.setParameter("idTipoSituacao", idTipoSituacao);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<AddProducaoRelevante> producoes = new ArrayList<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj: lista){
			int i = 0;
			
			AddProducaoRelevante addProducaoRelevante = new AddProducaoRelevante();
			addProducaoRelevante.setAddPrograma(new AddPrograma());
			addProducaoRelevante.setAddProducao(new AddProducao());
			addProducaoRelevante.getAddProducao().setAddProgramaIes(new AddProgramaIes());
			addProducaoRelevante.getAddProducao().setAddContexto(new AddContexto());
			addProducaoRelevante.getAddProducao().setAutores(new ArrayList<AddAutorProducao>());
			
			addProducaoRelevante.getAddPrograma().setId(parseLong(obj[i++]));
			addProducaoRelevante.getAddPrograma().setDataFoto(parseDate(obj[i++]));
			
			addProducaoRelevante.getAddPrograma().setCalendario(new CalendarioEvento(parseLong(obj[i++])));
			addProducaoRelevante.getAddPrograma().getCalendario().setDenominacao(parseString(obj[i++]));
			addProducaoRelevante.getAddPrograma().getCalendario().setAnoBase(parseInteger(obj[i++]));
			
			addProducaoRelevante.getAddPrograma().setCodigoPrograma(parseString(obj[i++]));
			addProducaoRelevante.getAddPrograma().setNomePrograma(parseString(obj[i++]));
			addProducaoRelevante.getAddPrograma().setNomeAreaAvaliacao(parseString(obj[i++]));
			addProducaoRelevante.getAddProducao().getAddProgramaIes().setSiglaIes(parseString(obj[i++]));
			addProducaoRelevante.getAddProducao().getAddProgramaIes().setNomeIes(parseString(obj[i++]));
			
			addProducaoRelevante.setId(parseLong(obj[i++]));
			addProducaoRelevante.setNrOrdem(parseLong(obj[i++]));

			addProducaoRelevante.getAddProducao().setId(parseLong(obj[i++]));
			addProducaoRelevante.getAddProducao().setNome(parseString(obj[i++]));
			addProducaoRelevante.getAddProducao().setGlosa(parseBoolean(obj[i++]));
			addProducaoRelevante.getAddProducao().setTipoProducao(parseString(obj[i++]));
			addProducaoRelevante.getAddProducao().setSubtipoProducao(parseString(obj[i++]));
			addProducaoRelevante.getAddProducao().setDataProducao(parseDate(obj[i++]));

			addProducaoRelevante.getAddProducao().getAddContexto().setNomeAreaConcentracao(parseString(obj[i++]));
			addProducaoRelevante.getAddProducao().getAddContexto().setNomeLinhaPesquisa(parseString(obj[i++]));
			addProducaoRelevante.getAddProducao().getAddContexto().setNomeProjeto(parseString(obj[i++]));
			
			producoes.add(addProducaoRelevante);
		}
		
		return producoes;
	}
	
}
