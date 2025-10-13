package br.gov.capes.arq.parametrizacao;

import java.util.Date;

import javax.inject.Named;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;

/**
 * DAO para busca de parâmetros
 * 
 * @author Mário Melo
 *
 */
@Named
public class ParametroDao extends GenericDao {

	/**
	 * Responsável por recuperar um parâmetro
	 * 
	 * @param codigo
	 * @return
	 * @throws DAOException
	 */
	public String getParametro(String codigo) {
		Parametro parametro = findByCodigo(codigo);
		if (parametro==null){
			return null;
		}
		return parametro.getValor();
	}
	
	public int getAsInt(String codigo) throws DAOException {
		String param = getParametro(codigo);
		return Integer.parseInt(param);
	}
	
	public double getAsDouble(String codigo) throws DAOException {
		String param = getParametro(codigo);
		return Double.parseDouble(param);
	}
	
	public Date getAsDate(String codigo) throws DAOException {
		String param = getParametro(codigo);
		return new Date(Long.parseLong(param));
	}

	public boolean getAsBoolean(String codigo) throws DAOException {
		return new Boolean(getParametro(codigo));
	}

	/** Busca parêmetro pela chave primária */
	
	public Parametro findByCodigo(String codigo) {
		return findByExactField(Parametro.class, "codigo", codigo);
	}
	
	public boolean atualizarParametro(Parametro param){
		String sql = "UPDATE PARAMETRO.PARAMETRO_SISTEMA " +
				"		SET DS_PARAMETRO_SISTEMA = :valor " +
				"	  WHERE NM_PARAMETRO_SISTEMA = :codigo";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("valor", param.getValor());
		q.setParameter("codigo", param.getCodigo());
		
		int i = q.executeUpdate();
		
		return i == 1;
	}
	
}

