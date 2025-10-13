package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.comum.factory_dominio.facade.FacadeFabricaDominio;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.IdentificadorVeiculoAdapter;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.VeiculoPublicacaoAdapter;

public class IdentificadorVeiculoAdapterDao extends GenericDao{
	
	public IdentificadorVeiculoAdapter findByCodigo(String codigo){
		String sql = " select veiculo.ID_IDENTIFICADOR_VEICULO, veiculo.CD_IDENTIFICADOR_VEICULO "+
				 " from ppg_qualis.identificador_veiculo veiculo "+ 
				" where veiculo.CD_IDENTIFICADOR_VEICULO = :codigo ";
		
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("codigo", codigo);
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			IdentificadorVeiculoAdapter idVeiculo = FacadeFabricaDominio.getFabricaQualis().newIdentificadorVeiculo();
			VeiculoPublicacaoAdapter  veiculo = FacadeFabricaDominio.getFabricaQualis().newVeiculoPublicacao();
			idVeiculo.setVeiculo(veiculo);
			int i =0;
			
			idVeiculo.setId(((BigDecimal)obj[i++]).longValue());
			idVeiculo.getVeiculo().setTitulo(((String) obj[i++]).toString());
			return idVeiculo;
		}
		
		
		return null;
	}

}
