package br.gov.capes.sucupira.ppgcoleta.dao;

import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.DadosIndicacaoDestaqueDto;

public class DadosIndicacaoDestaqueDao extends GenericDao {

	public DadosIndicacaoDestaqueDto findIndicacaoProducaoById(long idIndicacao) {
		
		String sql = " SELECT destaque.DS_JUSTIFICATIVA, documento.ID_DOCUMENTO, documento.NM_DOCUMENTO, destaque.ID_ADD_PRODUCAO_INTELECTUAL " +
				 	 " FROM PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_PRODUCAO destaque " +
				 	 " LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_DOCUMENTO documento " +
				 	 " 		ON destaque.ID_INDICACAO_DESTAQUE_PRODUCAO = documento.ID_INDICACAO_DESTAQUE_PRODUCAO " +
				 	 " WHERE destaque.ID_INDICACAO_DESTAQUE_PRODUCAO = :idIndicacao";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idIndicacao", idIndicacao);
		
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista) {
			int i = 0;
			
			DadosIndicacaoDestaqueDto dto = new DadosIndicacaoDestaqueDto();
			dto.setJustificativa(parseString(obj[i++]));
			dto.setIdDocumento(parseLong(obj[i++]));
			dto.setNomeDocumento(parseString(obj[i++]));
			dto.setIdAddProducao(parseLong(obj[i++]));
			
			return dto;
		}
		
		return null;
	}
	
}
