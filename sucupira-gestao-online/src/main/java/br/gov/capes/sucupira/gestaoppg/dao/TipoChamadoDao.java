package br.gov.capes.sucupira.gestaoppg.dao;

import java.util.List;

import javax.inject.Named;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoChamado;

/**
 * 
 * Responsável realizar as consultas que diz respeito aos Tipos de Chamado
 * 
 * @author Cristiano Gomes
 *
 */

@Named
public class TipoChamadoDao extends GenericDao {
	
	
	public TipoChamado findTipoChamado(String nmTipoChamado){
		String sql = " SELECT ID_TIPO_CHAMADO, NM_TIPO_CHAMADO, DS_TIPO_CHAMADO " +
				" FROM PPG_GESTAO.TIPO_CHAMADO " +
				" WHERE UPPER(NM_TIPO_CHAMADO) = UPPER(:nmTipoChamado) " +
				" ORDER BY ID_TIPO_CHAMADO DESC ";

		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("nmTipoChamado", nmTipoChamado);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		TipoChamado tipoChamado = new TipoChamado();

		if (ValidatorUtil.isNotEmpty(lista)){
			for (Object[] obj : lista){
				int i = 0;
				
				tipoChamado.setId(parseLong(obj[i++]));
				tipoChamado.setNome(parseString(obj[i++]));
				tipoChamado.setDescricao(parseString(obj[i++]));
			}
		}
		
		return tipoChamado;
	}
	/**
	 * 
	 * Verifica se existe algum ChamadoAtendimento associado eo Tipo de Chamado
	 * Retorna TRUE se o tipo de chamado estiver em uso
	 * 
	 * @param idTipoChamado
	 * @return
	 */
	public boolean existeReferencia(Long idTipoChamado){
		String hql = " SELECT COUNT(chamado.id) " +
					 " FROM ChamadoAtendimento chamado " +
					 " WHERE chamado.tipo.id = :idTipoChamado ";
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("idTipoChamado", idTipoChamado);
		
		Long result = (Long) q.getSingleResult();
		
		return (result > 0);
	}
	
	/**
	 * 
	 * Varifica se já existe algum tipo de chamado cadastrado com o mesmo nome
	 * Retorna TRUE se o já existir um chamado com o mesmo nome
	 * 
	 * @param nomeChamado
	 * @return
	 */
	public boolean existeChamadoMesmoNome(String nomeChamado){
		String hql = " SELECT COUNT(chamado.id) " +
					 " FROM TipoChamado chamado " +
					 " WHERE UPPER(chamado.nome) = :nomeChamado ";
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("nomeChamado", nomeChamado.toUpperCase());
		
		Long result = (Long) q.getSingleResult();
		
		return (result > 0);
	}
}
