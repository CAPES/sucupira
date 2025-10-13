package br.gov.capes.sucupira.coletaonline.dao;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteAfastamento;
import br.gov.capes.sucupira.coletaonline.dominio.MotivoAfastamento;

/**
 * DAO responsável por realizar consultas referentes ao afastamento do docente
 * 
 * @author Thiago Adelino
 *
 */
public class DocenteAfastamentoDao extends GenericDao {

	/**
	 * Responsável por retornar os {@link DocenteAfastamento}
	 * 
	 * @param idDocente
	 * @return
	 * @throws DAOException
	 */
	@SuppressWarnings("unchecked")
	public List<DocenteAfastamento> findAfastamentosDocente(long idDocente) {
		String hql = " FROM DocenteAfastamento WHERE docente.id = :idDocente  ";
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idDocente", idDocente);
		
		return q.getResultList();
	}
	
	/**
	 * Retorna os {@link DocenteAfastamento} de forma projetada
	 * 
	 * @param idDocente
	 * @return
	 */
	public List<DocenteAfastamento> findProjetadoByDocente(long idDocente) {
		String hql = 	" SELECT DISTINCT da.id, motivoAfastamento.id, motivoAfastamento.denominacao, " +
						" da.docente.id, da.dataInicioAfastamento, da.dataFimAfastamento, COALESCE(iesA.id , 0), COALESCE(iesA.nmPessoa, '-') " +
						" FROM DocenteAfastamento da " +
						" JOIN da.motivoAfastamento motivoAfastamento " +
						" LEFT JOIN da.iesAfastamento iesA " +
						" WHERE da.docente.id = :idDocente ";

		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idDocente", idDocente);
		
		List<DocenteAfastamento> afastamentos = new ArrayList<DocenteAfastamento>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			DocenteAfastamento da = new DocenteAfastamento();
			da.setMotivoAfastamento(new MotivoAfastamento());
			da.setDocente(new Docente());
			da.setIesAfastamento(new InstituicaoEnsino());
			
			da.setId((Long)obj[i++]);
			da.getMotivoAfastamento().setId((Long)obj[i++]);
			da.getMotivoAfastamento().setDenominacao((String)obj[i++]);
			da.getDocente().setId((Long)obj[i++]);
			da.setDataInicioAfastamento((Date)obj[i++]);
			da.setDataFimAfastamento((Date)obj[i++]);			
			da.getIesAfastamento().setId((Long)obj[i++]);
			da.getIesAfastamento().setNmPessoa((String)obj[i++]);
			
			
			afastamentos.add(da);
		}
		
		return afastamentos;
	}
	
	/**
	 * Responsável por encontrar {@link DocenteAfastamento} com data concomitante
	 * 
	 * @param dataInicio
	 * @param dataFim
	 * @param idDocente
	 * @return
	 */
	public Collection<DocenteAfastamento> findAfastamentoDataConcomitante(Date dataInicio, Date dataFim, long idDocente){
		
		String hql = "FROM DocenteAfastamento WHERE docente.id = :idDocente " +
				" AND ((dataInicioAfastamento BETWEEN :inicio AND :fim  ) "+
				" OR   (:inicio BETWEEN dataInicioAfastamento AND dataFimAfastamento))";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("inicio", dataInicio);
		q.setParameter("fim", dataFim);
		q.setParameter("idDocente", idDocente);
		
		return q.getResultList();
	}
	
	/**
	 * Retorna o {@link DocenteAfastamento} baseado no id do mesmo
	 * 
	 * @param idDocenteAfastamento
	 * @return
	 */
	public DocenteAfastamento findByDocenteAfastamento(long idDocenteAfastamento){
		String hql = 	" SELECT da.id, motivoAfastamento.id, motivoAfastamento.denominacao, " +
						" da.docente.id, da.dataInicioAfastamento, da.dataFimAfastamento " +
						" FROM DocenteAfastamento da " +
						" JOIN da.motivoAfastamento motivoAfastamento " +
						" WHERE da.id = :idDocenteAfastamento ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idDocenteAfastamento", idDocenteAfastamento);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			DocenteAfastamento da = new DocenteAfastamento();
			da.setId((Long)obj[i++]);
			da.getMotivoAfastamento().setId((Long)obj[i++]);
			da.getMotivoAfastamento().setDenominacao((String)obj[i++]);
			da.getDocente().setId((Long)obj[i++]);
			da.setDataInicioAfastamento((Date)obj[i++]);
			da.setDataFimAfastamento((Date)obj[i++]);
			
			return da;
		}
		
		return null;
	}
}
