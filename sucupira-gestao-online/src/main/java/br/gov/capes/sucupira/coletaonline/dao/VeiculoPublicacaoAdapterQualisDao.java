package br.gov.capes.sucupira.coletaonline.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.comum.factory_dominio.facade.FacadeFabricaDominio;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.IdentificadorVeiculoAdapter;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.VeiculoPublicacaoAdapter;

public class VeiculoPublicacaoAdapterQualisDao extends GenericDao {
	
	
	public IdentificadorVeiculoAdapter findIdentificadorByVeiculo(long idVeiculo){
		String hql = "SELECT i " +
				"FROM IdentificadorVeiculo i " +
				"WHERE i.veiculo.id = :idVeiculo";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idVeiculo", idVeiculo);
		
		@SuppressWarnings("unchecked")
		List<Object> list = q.getResultList();
		
		IdentificadorVeiculoAdapter identificador = FacadeFabricaDominio.getFabricaQualis().newIdentificadorVeiculo();
		
		if(! list.isEmpty())
			identificador = (IdentificadorVeiculoAdapter) list.get(0);
		
		return identificador;
	}
	
	/**
	 * Responsável por recuperar as publicações de veículos de acordo com o código ou nome.
	 * 
	 * @param nomeCodigo
	 * @return
	 */
	public List<VeiculoPublicacaoAdapter> findByTituloCodigo(String nomeCodigo){
		String sql = "SELECT v.id_veiculo_publicacao, v.ds_titulo_padronizado, " +
				"i.id_identificador_veiculo, i.cd_identificador_veiculo " +
				"FROM ppg_qualis.identificador_veiculo i " +
				"JOIN ppg_qualis.veiculo_publicacao v " +
				"	ON i.id_veiculo_publicacao = v.id_veiculo_publicacao " +
				"WHERE (UPPER(v.ds_titulo_padronizado) LIKE :nomeCodigo " +
				"OR UPPER(REPLACE(i.cd_identificador_veiculo, '-')) LIKE :nomeCodigo " +
				"OR UPPER(i.cd_identificador_veiculo) LIKE :nomeCodigo) " +
				"ORDER BY v.ds_titulo_padronizado";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("nomeCodigo", "%"+nomeCodigo.toUpperCase()+"%");
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<VeiculoPublicacaoAdapter> veiculos = new ArrayList<VeiculoPublicacaoAdapter>();
		
		for(int i = 0; i < lista.size(); i++){
			VeiculoPublicacaoAdapter v = FacadeFabricaDominio.getFabricaQualis().newVeiculoPublicacao();
			IdentificadorVeiculoAdapter aux = FacadeFabricaDominio.getFabricaQualis().newIdentificadorVeiculo();
			v.setIdentificador(aux);
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			v.setId(parseLong(obj[j++]));
			v.setTitulo((String)obj[j++]);
			v.getIdentificador().setId(parseLong(obj[j++]));
			v.getIdentificador().setCodigo((String)obj[j++]);
			
			veiculos.add(v);
		}
		
		return veiculos;
	}
	
	
	public String findTituloById(long idVeiculo) {
		String sql = 	" SELECT veiculo.ds_titulo_padronizado " +
						" FROM ppg_qualis.veiculo_publicacao veiculo " +
						" WHERE veiculo.id_veiculo_publicacao = :idVeiculo ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idVeiculo", idVeiculo);
		
		String titulo = null;
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		if(!lista.isEmpty())
			titulo = (String)lista.get(0);
		
		return titulo != null ? titulo : "";
	}
	

}
