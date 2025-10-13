package br.gov.capes.sucupira.gestaoppg.dao;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Named;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;

/**
 * DAO responsável por realizar consultas referentes aos eventos
 * 
 * @author Jusabe Samuel
 *
 */
@Named
public class EventoDao extends GenericDao {
	
	/**
	 * Método responsável por retornar os {@link Evento} pelo nome do evento
	 * 
	 * @param denominacaoConsulta
	 * @return
	 * @throws DAOException
	 */
	public List<Evento> consultarPeloNomeEvento(String denominacaoConsulta) throws DAOException {
		String hql = "SELECT e " +
				"FROM Evento e " +
				"WHERE UPPER(e.denominacao) LIKE :denominacaoConsulta " +
				"AND e.dataFim = null";
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("denominacaoConsulta", "%"+denominacaoConsulta.toUpperCase()+"%");
		
		@SuppressWarnings("unchecked")
		List<Evento> eventos = q.getResultList();
		
		return eventos;
	}

	/**
	 * Retorna o {@link Evento} ativo com o nome igual ao passado por parâmetro
	 * 
	 * @param denominacao
	 * @return
	 */
	public Evento findByNomeIgual(String denominacao) {
		String hql = " SELECT e " +
				" FROM Evento e " +
				" WHERE lower(e.denominacao) = :denominacao " +
				" AND e.dataFim = null";
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("denominacao", denominacao.toLowerCase());
		
		@SuppressWarnings("unchecked")
		List<Evento> eventos = q.getResultList();
		
		if(!eventos.isEmpty())
			return eventos.get(0);
		
		return null;
	}
	
	/**
	 * Retorna todos os {@link Evento} ativos passando um conjunto de eventos
	 * @param in
	 * @param eventosToFind
	 * @return
	 */
	public List<Evento> findAllAtivos(boolean in, List<Evento> eventosToFind) {
		String hql = 	" SELECT e " +
						" FROM Evento e " +
						" WHERE e.dataFim IS NULL " + 
						" AND " + (in ? SQLUtil.gerarStringInPersistDB("e.id", eventosToFind) : SQLUtil.gerarStringNotInPersistDB("e.id", eventosToFind));
		
		Query q = getEntityManager().createQuery(hql);
		
		@SuppressWarnings("unchecked")
		List<Evento> eventos = q.getResultList();
		
		return eventos;
	}
	
	public List<Evento> findEventosSubmissaoMinterDinter(){
		List<Evento> eventos = new ArrayList<Evento>();
		eventos.add(new Evento(Evento.PROPOSTA_MINTER_DINTER_ACADEMICO));
		eventos.add(new Evento(Evento.PROPOSTA_MINTER_DINTER_PROFISSIONAL));
		return findAllAtivos(true, eventos);
	}

	public List<Evento> findEventosSubmissaoAPCN(){
		List<Evento> eventos = new ArrayList<Evento>();
		eventos.add(new Evento(Evento.PROPOSTA_CURSOS_NOVOS_ACADEMICO));
		eventos.add(new Evento(Evento.PROPOSTA_CURSOS_NOVOS_PROFISSIONAL));
		return findAllAtivos(true, eventos);
	}
	
}
