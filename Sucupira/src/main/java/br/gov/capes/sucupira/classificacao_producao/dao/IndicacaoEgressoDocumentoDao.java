package br.gov.capes.sucupira.classificacao_producao.dao;

import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueEgresso;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoEgressoDocumento;

public class IndicacaoEgressoDocumentoDao extends GenericDao {

	private static final long serialVersionUID = 1663173847293454587L;

	public IndicacaoEgressoDocumento findByIndicacao(long id) {
		
		String sql = "SELECT d.ID_INDICACAO_EGRESSO_DOCUMENTO, d.ID_INDICACAO_DESTAQUE_EGRESSO," +
					 " d.NM_DOCUMENTO, d.ID_DOCUMENTO " +
					 " FROM PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_EGRESSO_DOCUMENTO d " +
				 	 " WHERE d.ID_INDICACAO_DESTAQUE_EGRESSO = :id";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("id", id);
		
		IndicacaoEgressoDocumento doc = new IndicacaoEgressoDocumento();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista) {
			int i = 0;
			doc.setId(parseLong(obj[i++]));
			doc.setIndicacaoDestaqueEgresso(new IndicacaoDestaqueEgresso(parseShort(obj[i++])));
			doc.setNomeDocumento(parseString(obj[i++]));
			doc.setIdDocumento(parseLong(obj[i++]));
		}
		
		return doc;
	}
}
