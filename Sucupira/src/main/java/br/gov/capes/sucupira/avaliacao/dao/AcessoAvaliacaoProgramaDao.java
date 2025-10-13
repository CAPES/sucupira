package br.gov.capes.sucupira.avaliacao.dao;

import javax.persistence.NoResultException;
import javax.persistence.NonUniqueResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.sucupira.avaliacao.dominio.AcessoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.ContextoAvaliacao;

public class AcessoAvaliacaoProgramaDao extends GenericDao {

	public AcessoAvaliacaoPrograma findByContextoAvaliacao(long idContextoAvaliacao) throws DAOException{
		String sql = " SELECT acesso.ID_ACESSO_AVALIACAO_PROGRAMA, " +
					 "		  acesso.ID_CONTEXTO_AVALIACAO, " +
					 "		  acesso.DT_INICIO, " +
					 "		  acesso.DT_FIM " +
					 " FROM PPG_AVALIACAO.ACESSO_AVALIACAO_PROGRAMA acesso " +
					 " WHERE acesso.ID_CONTEXTO_AVALIACAO = :idContexto ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idContexto", idContextoAvaliacao);
		
		try {
			Object[] obj = (Object[]) q.getSingleResult();
			AcessoAvaliacaoPrograma acesso = new AcessoAvaliacaoPrograma();
			acesso.setId(parseLong(obj[0]));
			acesso.setClientela(new ContextoAvaliacao(parseLong(obj[1])));
			acesso.setInicio(parseDate(obj[2]));
			acesso.setFim(parseDate(obj[3]));
			
			return acesso;
		} catch (NoResultException e) {
			return null;
		} catch (NonUniqueResultException e) {
			throw new DAOException("A liberação de acesso deve ser única para a clientela.");
		}
	}
	
}
