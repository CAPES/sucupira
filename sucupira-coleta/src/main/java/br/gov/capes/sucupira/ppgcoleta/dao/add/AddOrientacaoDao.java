package br.gov.capes.sucupira.ppgcoleta.dao.add;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDiscente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddOrientacao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddParticipanteExterno;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPosDoc;

/**
 * Responsável por realizar consultas sobre {@link AddOrientacao}
 * @author Jusabe Samuel
 *
 */
public class AddOrientacaoDao extends GenericDao {

	
	
public List<Map<String, Object>> findByIdProducaoIdEventoProducao(long idProducao, long eventoIndicacaoId){
		
		String sql ="SELECT addProducao.ID_ADD_PRODUCAO_INTELECTUAL, " + 
					"		addProducao.NM_PRODUCAO, " + 
					" 		addProducao.NM_TIPO_PRODUCAO, "+
					"		addProducao.NM_SUBTIPO_PRODUCAO," + 
					"		idp.ID_INDICACAO_DESTAQUE_PRODUCAO, " + 
					"		addproducao.DT_DEFESA AS data_producao," + 
					"		orientadorPrincipal.ID_ADD_DOCENTE AS id_add_docente," + 
					"		orientadorPrincipal.nm_orientador AS nm_docente," +
					" 		orientadorPrincipal.IN_PRINCIPAL" + 
					" FROM PPG_COLETA.ADD_PRODUCAO_INTELECTUAL addProducao " + 
					"	INNER JOIN ( " + 
					"		SELECT " + 
					"			orientadorTcc.ID_ADD_PRODUCAO_INTELECTUAL, " + 
					"			orientadorTcc.IN_PRINCIPAL, " + 
					"			docente.ID_ADD_DOCENTE," + 
					"			docente.NM_DOCENTE AS NM_ORIENTADOR " + 
					"		FROM PPG_COLETA.ADD_ORIENTACAO_TCC orientadorTcc " + 
					"			JOIN PPG_COLETA.ADD_ORIENTACAO orientador ON orientador.ID_ADD_ORIENTACAO = orientadorTcc.ID_ADD_ORIENTACAO " + 
					"			JOIN PPG_COLETA.ADD_DOCENTE docente ON docente.ID_ADD_DOCENTE = orientador.ID_ADD_DOCENTE " + 
					"	) orientadorPrincipal ON orientadorPrincipal.ID_ADD_PRODUCAO_INTELECTUAL = addProducao.ID_ADD_PRODUCAO_INTELECTUAL" + 
					" LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_PRODUCAO idp " +
					" ON idp.ID_ADD_PRODUCAO_INTELECTUAL  = addProducao.ID_ADD_PRODUCAO_INTELECTUAL AND idp.ID_EVENTO_INDICACAO = :idevento" + 
					" WHERE 1=1  " +
					" AND addProducao.id_add_producao_intelectual = : idProducao ";
		
		sql += " ORDER BY addProducao.NM_PRODUCAO ASC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("orientadorPrincipal", Boolean.TRUE);
		q.setParameter("idevento", eventoIndicacaoId);
		q.setParameter("idProducao", idProducao);
	
		List<Object[]> list = q.getResultList();
		
		List<Map<String, Object>> mapa = new ArrayList<Map<String, Object>>();
		
		for (Object[] obj : list) {
			int i = 0;
			
			Map<String, Object> map = new HashMap<String, Object>();
			map.put("idAddProducao", obj[i++]);
			map.put("nomeProducao", obj[i++]);
			map.put("nometipoProducao", obj[i++]);
			map.put("nomeSubtipoProducao", obj[i++]);
			map.put("idIndicacaoDestaque", obj[i++]);
			map.put("dataProducao", obj[i++]);
			map.put("idAddDocente", obj[i++]);
			map.put("nomeDocente", obj[i++]);
			map.put("principal", obj[i++]);
			
			mapa.add(map);
		}
		
		return mapa;
	}
	
	
	
	/**
	 * Preenche as orientações de cada discente
	 * @param discentes
	 */
	public void fillOrientacao(List<AddDiscente> discentes){
		
		String select =	 " SELECT DISTINCT addOrientacao.id_add_discente, " +
						 " addOrientacao.id_add_orientacao, addOrientacao.in_principal, " +
						 " addOrientacao.dt_inicio_orientacao, addOrientacao.dt_fim_orientacao, " +
						 " addDocente.id_add_docente, addDocente.nm_docente, " +
						 " addParticipante.id_add_participante_externo, addParticipante.nm_participante_externo, " +
						 " addPosDoc.ID_ADD_POS_DOC, addPosDoc.NM_PESSOA_POS_DOC ";
						 
		String sql = " FROM ppg_coleta.add_orientacao addOrientacao " +
					 " LEFT JOIN ppg_coleta.add_docente addDocente ON addDocente.id_add_docente = addOrientacao.id_add_docente " +
					 " LEFT JOIN ppg_coleta.add_participante_externo addParticipante ON addParticipante.id_add_participante_externo = addOrientacao.id_add_participante_externo " +
					 " LEFT JOIN PPG_COLETA.ADD_POS_DOC addPosDoc ON addPosDoc.ID_ADD_POS_DOC = addOrientacao.ID_ADD_POS_DOC " +
					 " WHERE " + SQLUtil.gerarStringInPersistDB("addOrientacao.id_add_discente", discentes);
		
		sql += " ORDER BY addOrientacao.id_add_discente ";
		
		Query q = getEntityManager().createNativeQuery(select+sql);
		
		HashMap<Long, List<AddOrientacao>> mapOrientacao = new HashMap<Long, List<AddOrientacao>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj: lista){
			int i = 0;
			
			long idAddDiscente = parseLong(obj[i++]);
		
			if(!mapOrientacao.containsKey(idAddDiscente))
				mapOrientacao.put(idAddDiscente, new ArrayList<AddOrientacao>());
		
			AddOrientacao addOrientacao = new AddOrientacao();
			addOrientacao.setId(parseLong(obj[i++]));
			addOrientacao.setPrincipal(parseBoolean(obj[i++]));
			addOrientacao.setDataInicio(parseDate(obj[i++]));
			addOrientacao.setDataFim(parseDate(obj[i++]));
			addOrientacao.setAddDocente(new AddDocente(parseLong(obj[i++])));
			addOrientacao.getAddDocente().setNome(parseString(obj[i++]));
			addOrientacao.setAddParticipante(new AddParticipanteExterno(parseLong(obj[i++])));
			addOrientacao.getAddParticipante().setNome(parseString(obj[i++]));
			addOrientacao.setAddPosDoc(new AddPosDoc(parseLong(obj[i++])));
			addOrientacao.getAddPosDoc().setNomePessoaPosDoc(parseString(obj[i++]));
			
			if(addOrientacao.getId() > 0){
				List<AddOrientacao> listaOrientacao = mapOrientacao.get(idAddDiscente);
				if(!listaOrientacao.contains(addOrientacao))
					listaOrientacao.add(addOrientacao);
			}
		}
		
		for(AddDiscente d : discentes)
			d.setOrientadores(mapOrientacao.get(d.getId()));
	}
}
