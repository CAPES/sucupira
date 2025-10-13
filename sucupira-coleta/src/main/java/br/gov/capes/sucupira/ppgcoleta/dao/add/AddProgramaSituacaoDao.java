package br.gov.capes.sucupira.ppgcoleta.dao.add;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaSituacao;

/**
 * Realiza consultas sobre a entidade {@link AddProgramaSituacao}
 * @author Jusabe Samuel
 */
public class AddProgramaSituacaoDao extends GenericDao{

	/**
	 * Retorna o histórios de situação do {@link AddPrograma}
	 * @param idAddPrograma
	 * @return
	 */
	public List<AddProgramaSituacao> findAll(long idAddPrograma){
		
		String sql = " SELECT addSituacao.id_add_foto_programa_situacao, addSituacao.id_add_foto_programa, " +
					 " addSituacao.id_papel_pessoa, addSituacao.ds_tipo_papel, addSituacao.nm_pessoa, " +
					 " addSituacao.dh_situacao, addSituacao.tp_situacao, " +
					 " addSituacao.ds_observacao " +
					 
					 " FROM ppg_coleta.add_foto_programa_situacao addSituacao " +
					 " WHERE addSituacao.id_add_foto_programa = :idAddPrograma " +
					 
					 " ORDER BY addSituacao.dh_situacao DESC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idAddPrograma", idAddPrograma);

		List<AddProgramaSituacao> result = new ArrayList<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			AddProgramaSituacao addSituacao = new AddProgramaSituacao();
			addSituacao.setId(parseLong(obj[i++]));
			addSituacao.setAddPrograma(new AddPrograma(parseLong(obj[i++])));
			addSituacao.setIdPapelPessoa(parseLong(obj[i++]));
			addSituacao.setDsTipoPapel(parseString(obj[i++]));
			addSituacao.setNmPessoa(parseString(obj[i++]));
			addSituacao.setDataSituacao(parseDate(obj[i++]));
			addSituacao.setTipoSituacao(parseLong(obj[i++]));
			addSituacao.setObservacao(parseString(obj[i++]));
			
			result.add(addSituacao);
		}
		
		return result;
	}
	
	/**
	 * Retorna um mapa com o históricos de situações dos {@link AddPrograma}
	 * @param idAddPrograma
	 * @return
	 */
	public Map<AddPrograma,List<AddProgramaSituacao>> findByAddPrograma(List<Long> idsAddPrograma){
		
		String sql = " SELECT addSituacao.id_add_foto_programa_situacao, addSituacao.id_add_foto_programa, " +
					 " addSituacao.id_papel_pessoa, addSituacao.ds_tipo_papel, addSituacao.nm_pessoa, " +
					 " addSituacao.dh_situacao, addSituacao.tp_situacao, " +
					 " addSituacao.ds_observacao " +
					 
					 " FROM ppg_coleta.add_foto_programa_situacao addSituacao " +
					 " WHERE " +SQLUtil.gerarStringIn("addSituacao.id_add_foto_programa", idsAddPrograma)+
					 
					 " ORDER BY addSituacao.dh_situacao ASC ";
		
		Query q = getEntityManager().createNativeQuery(sql);

		Map<AddPrograma,List<AddProgramaSituacao>> result = new HashMap<AddPrograma,List<AddProgramaSituacao>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			AddProgramaSituacao addSituacao = new AddProgramaSituacao();
			addSituacao.setId(parseLong(obj[i++]));
			addSituacao.setAddPrograma(new AddPrograma(parseLong(obj[i++])));
			addSituacao.setIdPapelPessoa(parseLong(obj[i++]));
			addSituacao.setDsTipoPapel(parseString(obj[i++]));
			addSituacao.setNmPessoa(parseString(obj[i++]));
			addSituacao.setDataSituacao(parseDate(obj[i++]));
			addSituacao.setTipoSituacao(parseLong(obj[i++]));
			addSituacao.setObservacao(parseString(obj[i++]));
			
			if (!result.containsKey(addSituacao.getAddPrograma()))
				result.put(addSituacao.getAddPrograma(), new ArrayList<AddProgramaSituacao>());
			
			if (!result.get(addSituacao.getAddPrograma()).contains(addSituacao))
				result.get(addSituacao.getAddPrograma()).add(addSituacao);

		}
		
		return result;
	}
	
}
