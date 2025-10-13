package br.gov.capes.corporativo_pre.dao;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo_pre.dominio.PessoaPre;

/**
 * Responsável por conter consulta sobre os registro da entidade {@link PessoaPre}
 * @author taekob
 *
 */
public class PessoaPreDao extends GenericDao {

	/**
	 * Retorna a {@link Pessoa} baseado no identificador, tipo e país
	 * 
	 * @param dsIdentificadorRegistrado
	 * @param tipoIdentificador
	 * @param paisExpedidor
	 * @return
	 */
	public Long findPessoaPre(String dsIdentificadorRegistrado, Long tipoIdentificador, Long paisExpedidor) {
		try {
			String hql = " SELECT p.ID_PESSOA FROM CORPORATIVO_PRE.PESSOA p " +
						 "	JOIN CORPORATIVO_PRE.IDENTIFICADOR_REGISTRADO ir ON ir.ID_PESSOA = p.ID_PESSOA" +
						 " WHERE ir.DS_IDENTIFICADOR_REGISTRADO = :dsIdentificador" +
						 "	AND ir.ID_TIPO_IDENTIFICADOR = :tipoIdentificador" +
						 "	AND ir.ID_PAIS_EXPEDIDOR = :paisExpedidor";

			Query q = getEntityManager().createNativeQuery(hql);

			q.setParameter("dsIdentificador", dsIdentificadorRegistrado);
			q.setParameter("tipoIdentificador", tipoIdentificador);
			q.setParameter("paisExpedidor", paisExpedidor);

			return parseLong(q.getSingleResult());
		} catch (NoResultException e) {
			return null;
		}
	}
	
}
