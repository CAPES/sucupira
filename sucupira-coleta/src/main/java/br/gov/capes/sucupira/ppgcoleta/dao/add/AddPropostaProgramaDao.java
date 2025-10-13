package br.gov.capes.sucupira.ppgcoleta.dao.add;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaIes;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPropostaPrograma;

/**
 * Dao responsável por buscar os dad
 * @author Jusabe Samuel
 *
 */
public class AddPropostaProgramaDao extends GenericDao {
	
	/**
	 * Recupera todos os dados da proposta de programa de acordo com a instituição, 
	 * programa e calendário
	 * 
	 * @param idAddPrograma
	 * @return
	 */
	public List<AddPropostaPrograma> findByAddPrograma(long idAddPrograma){
		String hql = "SELECT proposta " +
				"FROM AddPropostaPrograma proposta " +
				"WHERE proposta.addPrograma.id = :idAddPrograma " +
				"ORDER BY ordemItemMetadado, ordemDetalheItemMetadado ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idAddPrograma", idAddPrograma);
		
		@SuppressWarnings("unchecked")
		List<AddPropostaPrograma> lista = q.getResultList();
		
		return lista;
	}

	/**
	 * Retorna as propostas de forma projetada
	 * @param idCalendario
	 * @param idsIes
	 * @param idsPrograma
	 * @param idsAreaAvaliacao
	 * @param idTipoSituacao
	 * @param paginacao
	 * @return
	 */
	public List<AddPropostaPrograma> findGeral(long idCalendario, long[] idsIes, long[] idsPrograma, long[] idsAreaAvaliacao, long[] idsAreaConhecimento, long idTipoSituacao, PaginacaoListagem paginacao) {
			
		String select = " SELECT addPrograma.id_add_foto_programa, addPrograma.dh_foto, " +
						" calendario.id_calendario_evento, calendario.ds_calendario, calendario.an_base, " +
					 	" addPrograma.cd_programa, addPrograma.nm_programa, addPrograma.nm_area_avaliacao, " +
					 	" addProgramaIes.sg_ies, addProgramaIes.nm_ies, " +
					 
					 	" addProposta.id_add_proposta_programa, addProposta.nm_item_metadado, " +
					 	" addProposta.nm_detalhe_item_metadado, addProposta.TX_CONTEUDO_METADADO ";
		
		StringBuilder sql = new StringBuilder();
		
		if(isNotEmpty(idTipoSituacao)){
			sql.append(" FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT addPrograma ");
		}else{
			sql.append(" FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA addPrograma ");
		}
		
		sql.append(		" JOIN ppg_coleta.add_foto_programa_ies addProgramaIes ON addProgramaIes.id_add_foto_programa = addPrograma.id_add_foto_programa " +
						" JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON calendario.ID_CALENDARIO_EVENTO = addPrograma.ID_CALENDARIO_EVENTO " +
						" JOIN ppg_coleta.add_proposta_programa addProposta ON addProposta.id_add_foto_programa = addPrograma.id_add_foto_programa " +
						
						" WHERE addProgramaIes.in_principal_programa_ies = :principal ");
		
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
		
		if(isNotEmpty(idsAreaConhecimento))
			sql.append(" AND " + SQLUtil.gerarStringIn("addPrograma.id_area", idsAreaConhecimento));
		
		if(isNotEmpty(idsAreaAvaliacao))
			sql.append(" AND " + SQLUtil.gerarStringIn("addPrograma.id_area_avaliacao", idsAreaAvaliacao));

		if(isNotEmpty(idCalendario))
			sql.append(" AND addPrograma.id_calendario_evento = :idCalendario ");
		
		sql.append(" ORDER BY addPrograma.nm_programa, addPrograma.cd_programa, addProposta.nm_item_metadado, addProposta.nm_detalhe_item_metadado ");
		
		Query q = getEntityManager().createNativeQuery(select+sql.toString());
		q.setParameter("principal", Boolean.TRUE);
		
		if(isNotEmpty(idCalendario))
			q.setParameter("idCalendario", idCalendario);

		if(isNotEmpty(idTipoSituacao))
			q.setParameter("idTipoSituacao", idTipoSituacao);
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT addProposta.id_add_proposta_programa)  " + sql.toString());
			count.setParameter("principal", Boolean.TRUE);

			if(isNotEmpty(idCalendario))
				count.setParameter("idCalendario", idCalendario);
			
			if(isNotEmpty(idTipoSituacao))
				count.setParameter("idTipoSituacao", idTipoSituacao);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<AddPropostaPrograma> propostas = new ArrayList<AddPropostaPrograma>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj: lista){
			int i = 0;
			
			AddPropostaPrograma add = new AddPropostaPrograma();
			
			add.setAddPrograma(new AddPrograma(parseLong(obj[i++])));
			add.getAddPrograma().setDataFoto(parseDate(obj[i++]));
			
			add.getAddPrograma().setCalendario(new CalendarioEvento(parseLong(obj[i++])));
			add.getAddPrograma().getCalendario().setDenominacao(parseString(obj[i++]));
			add.getAddPrograma().getCalendario().setAnoBase(parseInteger(obj[i++]));
			
			add.getAddPrograma().setCodigoPrograma(parseString(obj[i++]));
			add.getAddPrograma().setNomePrograma(parseString(obj[i++]));
			add.getAddPrograma().setNomeAreaAvaliacao(parseString(obj[i++]));

			add.getAddPrograma().setAddProgramaIesPrincipal(new AddProgramaIes());
			add.getAddPrograma().getAddProgramaIesPrincipal().setSiglaIes(parseString(obj[i++]));
			add.getAddPrograma().getAddProgramaIesPrincipal().setNomeIes(parseString(obj[i++]));
			
			add.setId(parseLong(obj[i++]));
			add.setItemMetadado(parseString(obj[i++]));
			add.setDetalheItemMetadado(parseString(obj[i++]));
			add.setConteudoMetadado(parseString(obj[i++]));
			
			propostas.add(add);
		}
		
		return propostas;
	}
	
}
