package br.gov.capes.sucupira.gestaoppg.dao;

import java.util.Date;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioModalidadePrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;

/**
 * Responsável realizar as consultas que diz respeito à associação entre calendário e 
 * modalidade do programa
 * 
 * @author Thalisson Muriel
 *
 */
public class CalendarioModalidadeProgramaDao extends GenericDao{
	
	/**
	 * Responsável por recuperar o calendário vigente de proposta de programa/curso
	 * 
	 * @return
	 * @throws DAOException
	 */
	public CalendarioModalidadePrograma getCalendarioVigentePropostaByModalidade(long idModalidade) throws DAOException{
		try {
			String hql = "SELECT cmp " +
					 "FROM CalendarioModalidadePrograma cmp " +
					 "WHERE cmp.modalidade.id = :idModalidade " +
					 "AND cmp.calendario.evento.id IN (:idEventoAcademico, :idEventoProfissional ) " +
					 "AND cmp.calendario.dataExclusao IS NULL " +
					 "AND cmp.calendario.dataInicial <= :dataHoraAtual "+
					 " AND cmp.calendario.dataFinal >= :dataHoraAtual ";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idModalidade", idModalidade);
			q.setParameter("idEventoAcademico", Evento.PROPOSTA_CURSOS_NOVOS_ACADEMICO);
			q.setParameter("idEventoProfissional", Evento.PROPOSTA_CURSOS_NOVOS_PROFISSIONAL);
			q.setParameter("dataHoraAtual", new Date(), TemporalType.TIMESTAMP);
			CalendarioModalidadePrograma calendario = (CalendarioModalidadePrograma)q.getSingleResult();
			
			return calendario;
		} catch (NoResultException e) {
			return null;
		}
	}
	
	/**
	 * Busca todas as modalidades do calendário
	 * 
	 * @param idCalendario
	 * @return
	 */
	public List<CalendarioModalidadePrograma> findByCalendario(long idCalendario){
		
		String hql = 	" SELECT cmp " +
						" FROM CalendarioModalidadePrograma cmp " +
						" WHERE cmp.calendario.id = :idCalendario ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idCalendario", idCalendario);
		
		List<CalendarioModalidadePrograma> calendarios = q.getResultList();
		
		return calendarios;
	}

}