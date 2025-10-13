package br.gov.capes.sucupira.qualis.dao;

import java.math.BigDecimal;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_qualis.adapter.dao.IIdentificadorVeiculoDao;
import br.gov.capes.sucupira.qualis.dominio.IdentificadorVeiculo;
import br.gov.capes.sucupira.qualis.dominio.VeiculoPublicacao;

/**
 * Responsável realizar as consultas que diz respeito aos identificadores de veículos.
 *
 * @author Thalisson Muriel
 *
 */
public class IdentificadorVeiculoDao extends GenericDao implements IIdentificadorVeiculoDao{
	
	/**
	 * Responsável por recuperar o identificador de um veículo de publicação.
	 * 
	 * @param idVeiculo
	 * @return
	 */
	public IdentificadorVeiculo findByVeiculo(long idVeiculo){
		try {
			String sql = "SELECT identificador.id_identificador_veiculo, identificador.cd_identificador_veiculo " +
					"FROM ppg_qualis.identificador_veiculo identificador " +
					"WHERE identificador.id_veiculo_publicacao = :idVeiculo";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idVeiculo", idVeiculo);
			
			Object[] obj = (Object[]) q.getSingleResult();
			
			IdentificadorVeiculo identificador = new IdentificadorVeiculo();
			
			if(ValidatorUtil.isNotEmpty(obj)){
				identificador.setId(parseLong(obj[0]));
				identificador.setCodigo(parseString(obj[1]));
			}
			
			return identificador;
		} catch (NoResultException e) {
			return null;
		}
	}
	
	/**
	 * Método que busca o identificador do veículo com base no Código.
	 */
	public IdentificadorVeiculo findByCodigo(String codigo){
		String sql = " select veiculo.ID_IDENTIFICADOR_VEICULO, veiculo.CD_IDENTIFICADOR_VEICULO "+
				 " from ppg_qualis.identificador_veiculo veiculo "+ 
				" where veiculo.CD_IDENTIFICADOR_VEICULO = :codigo ";
		
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("codigo", codigo);
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			IdentificadorVeiculo idVeiculo = new IdentificadorVeiculo();
			VeiculoPublicacao  veiculo = new VeiculoPublicacao();
			idVeiculo.setVeiculo(veiculo);
			int i =0;
			
			idVeiculo.setId(((BigDecimal)obj[i++]).longValue());
			idVeiculo.getVeiculo().setTitulo(((String) obj[i++]).toString());
			return idVeiculo;
		}
		
		
		return null;
	}
	
	/**
	 * Recupera um identificador de acordo com o seu código e tipo.
	 * 
	 * @param codigo
	 * @param idTipo
	 * @return
	 */
	public IdentificadorVeiculo findByCodigo(String codigo, int idTipo){
		try {
			String sql = "SELECT i.id_identificador_veiculo, i.cd_identificador_veiculo, " +
					"i.id_tipo_identificador, i.in_ativo, i.id_veiculo_publicacao " +
					"FROM ppg_qualis.identificador_veiculo i " + 
					"WHERE i.cd_identificador_veiculo = :codigo " +
					"AND i.id_tipo_identificador = :idTipo";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("codigo", codigo);
			q.setParameter("idTipo", idTipo);
			
			@SuppressWarnings("unchecked")
			List<Object[]> lista = q.getResultList();
			
			for(Object[] obj : lista){
				IdentificadorVeiculo identificador = new IdentificadorVeiculo();
				identificador.inicializaDados();
				int i = 0;
				
				identificador.setId(parseLong(obj[i++]));
				identificador.setCodigo(parseString(obj[i++]));
				identificador.getTipo().setId(parseLong(obj[i++]));
				identificador.setAtivo(parseBoolean(obj[i++]));
				identificador.getVeiculo().setId(parseLong(obj[i++]));
				
				return identificador;
			}
			
			return null;
		} catch (NoResultException e) {
			return null;
		}
	}
	
	/**
	 * Verifica se existe um determinado identificador com um determinado tipo.
	 * 
	 * @param codigo
	 * @param tipo
	 * @return
	 */
	public boolean existeCodigoIdentificadorByTipo(String codigo, Integer tipo){
		try{
			String sql = "SELECT COUNT(i.id_identificador_veiculo) " +
					"FROM ppg_qualis.identificador_veiculo i " +
					"JOIN ppg_qualis.tipo_identificador_veiculo t " +
					"  ON i.id_tipo_identificador = t.id_tipo_identificador " +
					"WHERE UPPER(i.cd_identificador_veiculo) = :codigo " +
					"AND t.id_tipo_identificador = :tipo";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("codigo", codigo.toUpperCase().trim());
			q.setParameter("tipo", tipo);
			
			boolean existeCodigo = (parseLong(q.getSingleResult()) > 0 ? true : false);
			
			return existeCodigo;
		}catch(NoResultException nre){
			return false;
		}
	}
	
	/**
	 * Método que verifica se já existe um periódico com o identifcador associado na base de dados.
	 * @param codigo
	 * @return
	 */
	public boolean  existeCodigoIdentificador(String codigo){
		try{
			String sql = " select count(veiculo.ID_IDENTIFICADOR_VEICULO) "+
					 	 " from ppg_qualis.identificador_veiculo veiculo "+ 
					 	 " where veiculo.CD_IDENTIFICADOR_VEICULO = :codigo ";
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("codigo", codigo);
			boolean existeCodigo = (((BigDecimal)q.getSingleResult()).longValue()>0 ? true : false);
			return existeCodigo;
		}catch(NoResultException nre){
			return false;
		}
	}

}