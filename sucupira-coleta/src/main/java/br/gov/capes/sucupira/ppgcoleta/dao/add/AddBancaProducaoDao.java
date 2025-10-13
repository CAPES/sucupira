package br.gov.capes.sucupira.ppgcoleta.dao.add;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddBancaProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDiscente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddEgresso;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddParticipanteExterno;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPosDoc;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;

/**
 * Responsável pelas consultas sobre {@link AddBancaProducao}
 * @author Jusabe Samuel
 *
 */
public class AddBancaProducaoDao extends GenericDao{

	/**
	 * Preence a banca examinadora de cada trabaho de conclusão
	 * @param trabalhos
	 */
	public void fillBancaExaminadora(List<AddProducao> trabalhos){
		
		String select =	 " SELECT DISTINCT addBanca.id_add_producao_intelectual, " +
						 " addBanca.id_add_producao_banca, " +
						 " addDocenteBanca.id_add_docente as id_add_doc_ban, addDocenteBanca.nm_docente as nm_add_doc_ban, " +
						 " addParticipanteBanca.id_add_participante_externo as id_add_part_ban, addParticipanteBanca.nm_participante_externo as nm_add_part_ban, " +
						 " addPosDoc.ID_ADD_POS_DOC, addPosDoc.NM_PESSOA_POS_DOC, " +
                         " addEgresso.ID_ADD_EGRESSO, addEgresso.NM_PESSOA, " +
						 " addDiscenteBanca.id_add_discente as id_add_dis_ban, addDiscenteBanca.nm_discente as nm_add_dis_ban, addDiscenteBanca.NM_GRAU_ACADEMICO as nm_nivel_dis " ;
						 
		String sql = " FROM ppg_coleta.add_producao_banca addBanca " +
					 " LEFT JOIN ppg_coleta.add_docente addDocenteBanca ON addDocenteBanca.id_add_docente = addBanca.id_add_docente " +
					 " LEFT JOIN ppg_coleta.add_discente addDiscenteBanca ON addDiscenteBanca.id_add_discente = addBanca.id_add_discente " +
					 " LEFT JOIN ppg_coleta.add_participante_externo addParticipanteBanca ON addParticipanteBanca.id_add_participante_externo = addBanca.id_add_participante_externo " +
					 " LEFT JOIN PPG_COLETA.ADD_POS_DOC addPosDoc ON addPosDoc.ID_ADD_POS_DOC = addBanca.ID_ADD_POS_DOC " +
                     " LEFT JOIN PPG_COLETA.ADD_EGRESSO addEgresso ON addEgresso.ID_ADD_EGRESSO = addBanca.ID_ADD_EGRESSO " +
					 
					 " WHERE " + SQLUtil.gerarStringInPersistDB("addBanca.id_add_producao_intelectual", trabalhos) +
					 " ORDER BY addBanca.id_add_producao_intelectual ";
		
		Query q = getEntityManager().createNativeQuery(select+sql);
		
		HashMap<Long, List<AddBancaProducao>> mapTrabalho = new HashMap<Long, List<AddBancaProducao>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj: lista){
			int i = 0;
			
			long idTrabalho = parseLong(obj[i++]);
		
			if(!mapTrabalho.containsKey(idTrabalho))
				mapTrabalho.put(idTrabalho, new ArrayList<AddBancaProducao>());
		
			AddBancaProducao addBanca = new AddBancaProducao();
			addBanca.setId(parseLong(obj[i++]));
			addBanca.setAddDocente(new AddDocente(parseLong(obj[i++])));
			addBanca.getAddDocente().setNome(parseString(obj[i++]));
			addBanca.setAddParticipante(new AddParticipanteExterno(parseLong(obj[i++])));
			addBanca.getAddParticipante().setNome(parseString(obj[i++]));

			addBanca.setAddPosDoc(new AddPosDoc(parseLong(obj[i++])));
			addBanca.getAddPosDoc().setNomePessoaPosDoc(parseString(obj[i++]));

			addBanca.setAddEgresso(new AddEgresso());
			addBanca.getAddEgresso().setId(parseLong(obj[i++]));
			addBanca.getAddEgresso().setNome(parseString(obj[i++]));

			addBanca.setAddDiscente(new AddDiscente(parseLong(obj[i++])));
			addBanca.getAddDiscente().setNome(parseString(obj[i++]));
			addBanca.getAddDiscente().setNmGrauAcademico(parseString(obj[i++]));
			
			if(addBanca.getId() > 0){
				List<AddBancaProducao> listaBanca = mapTrabalho.get(idTrabalho);
				if(!listaBanca.contains(addBanca))
					listaBanca.add(addBanca);
			}
		}
		
		for(AddProducao p : trabalhos)
			p.setBanca(mapTrabalho.get(p.getId()));
	}
	
}
