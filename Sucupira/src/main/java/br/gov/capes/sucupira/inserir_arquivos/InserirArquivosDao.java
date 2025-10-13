package br.gov.capes.sucupira.inserir_arquivos;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;

public class InserirArquivosDao extends GenericDao {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public List<Long> getIdsDocumentos(long idAreaAvaliacao) {
		String sql = "  SELECT distinct(dm.id_documento), dm.ID_DOCUMENTO_METADADO " + 
				"		FROM ppg_online.documento_metadado dm  " + 
				"       JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.id_programa = dm.id_programa" + 
				"       JOIN corporativo.area_conhecimento area_conhecimento ON area_conhecimento.id_area_conhecimento = programa.ID_AREA_CONHECIMENTO_ATUAL" + 
				"       JOIN corporativo.area_avaliacao area_Avaliacao ON area_Avaliacao.id_area_avaliacao = area_conhecimento.id_area_avaliacao" + 
				"		JOIN DOC.DOCUMENTO doc ON doc.ID_DOCUMENTO = dm.ID_DOCUMENTO " + 
				" 		WHERE area_Avaliacao.id_area_avaliacao = :idAreaAvaliacao";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idAreaAvaliacao", idAreaAvaliacao);
		
		List<Long> result = new ArrayList<>();
		List<Object[]> list = q.getResultList();
		
		for(Object[] obj : list) {
			int i = 0;
			
			result.add(((BigDecimal)obj[i++]).longValue());
		}
		
		return result;
	}
	
}
