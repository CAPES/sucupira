package br.gov.capes.sucupira.qualis.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.comum.ppg_qualis.adapter.dao.ITipoIdentificadorVeiculoPublicacaoDao;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.TipoIdentificadorVeiculoPublicacaoAdapter;
import br.gov.capes.sucupira.qualis.dominio.TipoIdentificadorVeiculoPublicacao;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class TipoIdentificadorVeiculoPublicacaoDao extends GenericDao implements ITipoIdentificadorVeiculoPublicacaoDao{
	
	/**
	 * Recupera os tipos de identificadores registrados de acordo com o tipo de produção qualis.
	 * 
	 * @param idTipoProducaoQualis
	 * @return
	 */
	public List<TipoIdentificadorVeiculoPublicacaoAdapter> findByTipoProducao(Long idTipoProducaoQualis) {
		String sql = "SELECT DISTINCT tipoIdentVeic.id_tipo_identificador, tipoIdentVeic.sg_tipo_identificador " +
				"FROM ppg_qualis.tipo_identificador_tipo_prod tipoIdentTipoProd " +
				"JOIN ppg_qualis.tipo_identificador_veiculo tipoIdentVeic " +
				"	ON tipoIdentTipoProd.id_tipo_identificador = tipoIdentVeic.id_tipo_identificador " +
				"JOIN ppg_online.tp_subtp_producao subTipoProducao " +
				"	ON tipoIdentTipoProd.id_tp_subtp_producao = subTipoProducao.id_tp_subtp_producao " +
				"WHERE subTipoProducao.id_tp_producao_qualis = :idTipoProducaoQualis";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idTipoProducaoQualis", idTipoProducaoQualis);
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		List<TipoIdentificadorVeiculoPublicacaoAdapter> tipos = new ArrayList<TipoIdentificadorVeiculoPublicacaoAdapter>();
		
		for(Object[] obj: result){
			int i = 0;
			TipoIdentificadorVeiculoPublicacao tipo = new TipoIdentificadorVeiculoPublicacao();
			Long idTipo = ((BigDecimal)obj[i++]).longValue();
			String sgTipo = ((String)obj[i++]);
			tipo.setId(idTipo);
			tipo.setSigla(sgTipo);
			tipos.add(tipo);
		}
		
		return tipos;
	}
	
}