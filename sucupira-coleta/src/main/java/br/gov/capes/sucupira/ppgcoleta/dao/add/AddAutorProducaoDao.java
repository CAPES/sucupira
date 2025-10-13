package br.gov.capes.sucupira.ppgcoleta.dao.add;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddAutorProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDiscente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddEgresso;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddParticipanteExterno;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPosDoc;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;

/**
 * Responsável pelas consultas sobre os autores na foto {@link AddAutorProducao}
 * @author Jusabe Samuel
 *
 */
public class AddAutorProducaoDao extends GenericDao{
	
	
	public Map<Long, AddAutorProducao> findAutorPrincipalProducao(List<Long> idsAddProducao){
		String sql = "SELECT  " + 
				"	autor.ID_ADD_AUTOR_PRODUCAO,  " + 
				"	autor.ID_ADD_PRODUCAO_INTELECTUAL,  " + 
				"	COALESCE(discente.NM_DISCENTE,  " + 
				"		COALESCE(docente.NM_DOCENTE,  " + 
				"			COALESCE(participante.NM_PARTICIPANTE_EXTERNO,  " + 
				"				COALESCE(posDoc.NM_PESSOA_POS_DOC ,  " + 
				"						COALESCE(egresso.NM_PESSOA ,autor.NM_AUTOR))))) AS NM_AUTOR  " + 
				"FROM PPG_COLETA.ADD_PRODUCAO_AUTOR autor  " + 
				"LEFT JOIN PPG_COLETA.ADD_DISCENTE discente ON discente.ID_ADD_DISCENTE = autor.ID_ADD_DISCENTE  " + 
				"LEFT JOIN PPG_COLETA.ADD_DOCENTE docente ON docente.ID_ADD_DOCENTE = autor.ID_ADD_DOCENTE  " + 
				"LEFT JOIN PPG_COLETA.ADD_PARTICIPANTE_EXTERNO participante ON participante.ID_ADD_PARTICIPANTE_EXTERNO = autor.ID_ADD_PARTICIPANTE_EXTERNO  " + 
				"LEFT JOIN PPG_COLETA.ADD_POS_DOC posDoc ON posDoc.ID_ADD_POS_DOC = autor.ID_ADD_POS_DOC  " + 
				"LEFT JOIN PPG_COLETA.ADD_EGRESSO egresso ON egresso.ID_ADD_EGRESSO = autor.ID_ADD_EGRESSO  " + 
				"WHERE autor.NR_ORDEM = (  " + 
				"	SELECT MIN(autorPrincipal.NR_ORDEM)  " + 
				"	FROM PPG_COLETA.ADD_PRODUCAO_AUTOR autorPrincipal  " + 
				"	WHERE autorPrincipal.ID_ADD_PRODUCAO_INTELECTUAL = autor.ID_ADD_PRODUCAO_INTELECTUAL  " + 
				") " +
				" AND " + SQLUtil.gerarStringIn("autor.id_add_producao_intelectual", idsAddProducao);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		HashMap<Long, AddAutorProducao> mapAutores = new HashMap<Long, AddAutorProducao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;

			long idAddAutor = parseLong(obj[i++]);
			long idAddProducao = parseLong(obj[i++]);
			String nomeAutor = parseString(obj[i++]);
			
			AddAutorProducao autor = new AddAutorProducao();
			autor.setId(idAddAutor);
			autor.setAddProducao(new AddProducao(idAddProducao));
			autor.setNomeAutor(nomeAutor);
			
			mapAutores.put(idAddProducao, autor);
		}
		
		return mapAutores;
	}
	

	/**
	 * Preenche a lista de autores para cada produção
	 * @param producoes
	 */
	public void fillAutoresProducao(List<AddProducao> producoes){
		
				 
		String sql = " SELECT DISTINCT addAutor.id_add_producao_intelectual, " +
				 	 " addAutor.id_add_autor_producao, addAutor.nr_ordem, addAutor.NM_AUTOR, " +
				 	 " addDocente.id_add_docente as id_add_doc_ban, addDocente.nm_docente as nm_add_doc_ban, " +
				 	 " addParticipante.id_add_participante_externo as id_add_part_ban, addParticipante.nm_participante_externo as nm_add_part_ban, " +
					 " addPosDoc.ID_ADD_POS_DOC, addPosDoc.NM_PESSOA_POS_DOC, " +
                     " addEgresso.ID_ADD_EGRESSO, addEgresso.NM_PESSOA, " +
				 	 " addDiscente.id_add_discente as id_add_dis_ban, addDiscente.nm_discente as nm_add_dis_ban, addDiscente.NM_GRAU_ACADEMICO as nm_nivel_dis " + 
				 	 
				 	 " FROM ppg_coleta.add_producao_autor addAutor " +
					 " LEFT JOIN ppg_coleta.add_docente addDocente ON addDocente.id_add_docente = addAutor.id_add_docente " +
					 " LEFT JOIN ppg_coleta.add_discente addDiscente ON addDiscente.id_add_discente = addAutor.id_add_discente " +
					 " LEFT JOIN ppg_coleta.add_participante_externo addParticipante ON addParticipante.id_add_participante_externo = addAutor.id_add_participante_externo " +
					 " LEFT JOIN PPG_COLETA.ADD_POS_DOC addPosDoc ON addPosDoc.ID_ADD_POS_DOC = addAutor.ID_ADD_POS_DOC "+
                     " LEFT JOIN PPG_COLETA.ADD_EGRESSO addEgresso ON addEgresso.ID_ADD_EGRESSO = addAutor.ID_ADD_EGRESSO "+
					 
					 " WHERE " + SQLUtil.gerarStringInPersistDB("addAutor.id_add_producao_intelectual", producoes) +
					 " ORDER BY addAutor.id_add_producao_intelectual, addAutor.nr_ordem ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		HashMap<Long, List<AddAutorProducao>> mapAutores = new HashMap<Long, List<AddAutorProducao>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			long idAddProducao = parseLong(obj[i++]);
			
			AddAutorProducao addAutor = new AddAutorProducao();
			addAutor.setId(parseLong(obj[i++]));
			addAutor.setNumeroOrdem(parseLong(obj[i++]));
			addAutor.setNomeAutor(parseString(obj[i++]));
			addAutor.setAddDocente(new AddDocente(parseLong(obj[i++])));
			addAutor.getAddDocente().setNome(parseString(obj[i++]));
			addAutor.setAddParticipante(new AddParticipanteExterno(parseLong(obj[i++])));
			addAutor.getAddParticipante().setNome(parseString(obj[i++]));

			addAutor.setAddPosDoc(new AddPosDoc(parseLong(obj[i++])));
			addAutor.getAddPosDoc().setNomePessoaPosDoc(parseString(obj[i++]));

            addAutor.setAddEgresso(new AddEgresso());
            addAutor.getAddEgresso().setId(parseLong(obj[i++]));
            addAutor.getAddEgresso().setNome(parseString(obj[i++]));

			addAutor.setAddDiscente(new AddDiscente(parseLong(obj[i++])));
			addAutor.getAddDiscente().setNome(parseString(obj[i++]));
			addAutor.getAddDiscente().setNmGrauAcademico(parseString(obj[i++]));
			
			if(!mapAutores.containsKey(idAddProducao))
				mapAutores.put(idAddProducao, new ArrayList<AddAutorProducao>());
			
			List<AddAutorProducao> listaAutor = mapAutores.get(idAddProducao);
			if(!listaAutor.contains(addAutor))
				listaAutor.add(addAutor);
		}
		
		for(AddProducao p : producoes)
			p.setAutores(mapAutores.get(p.getId()));
	}
	

	public List<Map<String, Object>> findAutoresDocenteProducaoByIdEventoProducao(long idProducao, long eventoIndicacaoId){
		
		String sql ="SELECT addProducao.ID_ADD_PRODUCAO_INTELECTUAL, " + 
					"		idp.ID_INDICACAO_DESTAQUE_PRODUCAO, " + 
					"		autores.ID_ADD_AUTOR_PRODUCAO AS ID_ADD_AUTOR_PRODUCAO," + 
					"		autores.ID_ADD_DOCENTE as id_add_docente,	"+
					" 		autores.NM_AUTOR " + 
					" FROM PPG_COLETA.ADD_PRODUCAO_INTELECTUAL addProducao " + 
					" JOIN ( " + 
					"		SELECT " +
					"			autor.ID_ADD_AUTOR_PRODUCAO, " +
					" 			autor.ID_ADD_PRODUCAO_INTELECTUAL, " + 
					"			docente.ID_ADD_DOCENTE, " + 
					"			COALESCE(docente.NM_DOCENTE,autor.NM_AUTOR) AS NM_AUTOR " + 
					"		FROM PPG_COLETA.ADD_PRODUCAO_AUTOR autor " + 
					"		inner JOIN PPG_COLETA.ADD_DOCENTE docente ON docente.ID_ADD_DOCENTE = autor.ID_ADD_DOCENTE " + 
					" ) autores ON autores.ID_ADD_PRODUCAO_INTELECTUAL = addProducao.ID_ADD_PRODUCAO_INTELECTUAL " + 
					" LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_PRODUCAO idp " +
					" 	ON idp.ID_ADD_PRODUCAO_INTELECTUAL  = addProducao.ID_ADD_PRODUCAO_INTELECTUAL AND idp.ID_EVENTO_INDICACAO = :idevento" + 
					" WHERE 1=1  " +
					" AND addProducao.id_add_producao_intelectual = :idProducao " +
					" ORDER BY addProducao.NM_PRODUCAO ASC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idevento", eventoIndicacaoId);
		q.setParameter("idProducao", idProducao);
	
		List<Object[]> list = q.getResultList();
		
		List<Map<String, Object>> mapa = new ArrayList<Map<String, Object>>();
		
		for (Object[] obj : list) {
			int i = 0;
			  
			Map<String, Object> map = new HashMap<String, Object>();
			map.put("idAddProducao", obj[i++]);
			map.put("idIndicacaoDestaque", obj[i++]);
			map.put("idAddAutor", obj[i++]);
			map.put("idAddDocente", obj[i++]);
			map.put("nomeDocente", obj[i++]);
			
			mapa.add(map);
		}
		
		return mapa;
	}
	
	
}
