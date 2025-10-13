package br.gov.capes.sucupira.gestaoppg.dao;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioColetaDados;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;

/**
 * Dao que opera as consultas sobre a entidade de {@link CalendarioColetaDadosDao}
 * @author Jusabe Samuel
 */
public class CalendarioColetaDadosDao extends GenericDao{

	public List<CalendarioColetaDados> findGeral(){
		return findGeral(null, 0);
	}
	
	/**
	 * Busca os calendários com base nos filtros passados
	 * @param denominacao
	 * @param anoBase
	 * @return
	 */
	public List<CalendarioColetaDados> findGeral(String denominacao, int anoBase){
		
		String hql = " SELECT calendario.id, calendario.denominacao, calendario.anoBase " +
					 " FROM CalendarioColetaDados calendario " +
					 " WHERE calendario.evento.id = :idEvento ";
		
		if(isNotEmpty(denominacao)){
			hql += " AND " + SQLUtil.gerarLikeSemAcentos("calendario.denominacao", ":denominacao");
		}
		if(anoBase > 0){
			hql += " AND calendario.anoBase = :anoBase ";
		}
		
		hql += " ORDER BY calendario.anoBase DESC, calendario.denominacao ";

		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idEvento", Evento.COLETA_INFORMACAO);
		if(isNotEmpty(denominacao)){
			q.setParameter("denominacao", denominacao);
		}
		if(anoBase > 0){
			q.setParameter("anoBase", anoBase);
		}
		
		List<CalendarioColetaDados> calendarios = new ArrayList<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			CalendarioColetaDados calendario = new CalendarioColetaDados();
			calendario.setId(parseLong(obj[i++]));
			calendario.setDenominacao(parseString(obj[i++]));
			calendario.setAnoBase(parseInteger(obj[i++]));
			
			calendarios.add(calendario);
		}
		
		return calendarios;
	}
	
	public long findIdByAnoBase(int anoBase) {
		try {
			String hql = " SELECT calendario.id " +
					 " FROM CalendarioColetaDados calendario " +
					 " WHERE calendario.evento.id = :idEvento ";
			
			if(anoBase > 0)
				hql += " AND calendario.anoBase = :anoBase ";
			
			Query q = getEntityManager().createQuery(hql);
			
			q.setParameter("idEvento", Evento.COLETA_INFORMACAO);
			if(anoBase > 0)
				q.setParameter("anoBase", anoBase);
			
			return (long) q.getSingleResult();
		} catch (NoResultException nre) {
			return 0; 
		}
	}
	
	public List<CalendarioColetaDados> findVigente(long idPrograma){
		return findVigente(Arrays.asList(idPrograma));
	}
	
	public List<CalendarioColetaDados> findVigente(List<Long> idsPrograma){
		
		String hql = " SELECT DISTINCT calendario.id, calendario.denominacao, calendario.anoBase " +
					 " FROM ClientelaDetalhePeriodo clientela " +
					 " JOIN clientela.calendario calendario " +
					 " JOIN clientela.clientelaPrograma clientelaPrograma " +
					 " WHERE clientela.dataExclusao IS NULL " +
					 " AND (SYSDATE BETWEEN clientela.dataInicio AND clientela.dataFim) ";
		
		if(isNotEmpty(idsPrograma)){
			hql += " AND " + SQLUtil.gerarStringIn("clientelaPrograma.programa.id", idsPrograma);
		}
		
		hql += " ORDER BY calendario.anoBase DESC, calendario.denominacao ";

		Query q = getEntityManager().createQuery(hql);
		
		List<CalendarioColetaDados> calendarios = new ArrayList<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			CalendarioColetaDados calendario = new CalendarioColetaDados();
			calendario.setId(parseLong(obj[i++]));
			calendario.setDenominacao(parseString(obj[i++]));
			calendario.setAnoBase(parseInteger(obj[i++]));
			
			calendarios.add(calendario);
		}
		
		
		return calendarios;
	}

	/**
	 * 
	 * Retorna, calendário(s) em peíodo de homologação de Programas
	 * 
	 * @param idsPrograma
	 * @return
	 */
	public List<CalendarioColetaDados> findCalendariosEmPeriodoDeHomologacaoDeProgramas(List<Long> idsPrograma){

		String hql = " SELECT DISTINCT calendario.id, calendario.denominacao, calendario.anoBase " +
				 " FROM ClientelaDetalhePeriodo clientela " +
				 " JOIN clientela.calendario calendario " +
				 " JOIN clientela.clientelaPrograma clientelaPrograma " +
				 " WHERE clientela.dataExclusao IS NULL " +
				 "   AND SYSDATE > clientela.dataFim " + 
			     "   AND SYSDATE <= clientela.dataFinalHomologacao ";
	
		if(isNotEmpty(idsPrograma)){
			hql += " AND " + SQLUtil.gerarStringIn("clientelaPrograma.programa.id", idsPrograma);
		}
		
		hql += " ORDER BY calendario.anoBase DESC, calendario.denominacao ";
	
		Query q = getEntityManager().createQuery(hql);
		
		List<CalendarioColetaDados> calendarios = new ArrayList<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			CalendarioColetaDados calendario = new CalendarioColetaDados();
			calendario.setId(parseLong(obj[i++]));
			calendario.setDenominacao(parseString(obj[i++]));
			calendario.setAnoBase(parseInteger(obj[i++]));
			
			calendarios.add(calendario);
		}
		
		return calendarios;
	}

	/**
	 * 
	 * Retorna, através de consulta projetada, as informações do calendário passado
	 * 
	 * @param calendario
	 * @return
	 */
	public CalendarioColetaDados findById(Long calendario){
		
		String sql = "SELECT calendario.ID_CALENDARIO_EVENTO, " +
				"			 calendario.DS_CALENDARIO, " +
				"			 calendario.DT_INICIO, " +
				"			 calendario.DT_FIM, " +
				"			 calendario.AN_BASE," +
				"			 evento.ID_EVENTO, " +
				"			 evento.NM_EVENTO" +
				"	  FROM PPG_GESTAO.CALENDARIO_EVENTO calendario" +
				"		JOIN PPG_GESTAO.EVENTO evento ON evento.ID_EVENTO = calendario.ID_EVENTO" +
				"	  WHERE calendario.ID_CALENDARIO_EVENTO = :idCalendario";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idCalendario", calendario);
		
		q.setMaxResults(1);
		try {
			
			Object[] obj = (Object[]) q.getSingleResult();
			
			int i = 0;
			CalendarioColetaDados cal = new CalendarioColetaDados();
			cal.setId(parseLong(obj[i++]));
			cal.setDenominacao(parseString(obj[i++]));
			cal.setDataInicial(parseDate(obj[i++]));
			cal.setDataFinal(parseDate(obj[i++]));
			cal.setAnoBase(parseInteger(obj[i++]));
			cal.setEvento(new Evento(parseLong(obj[i++])));
			cal.getEvento().setDenominacao(parseString(obj[i++]));
			
			return cal;
		} catch (NoResultException nre) {
			return null;
		}
	}
	
	// as fotos anteriores a 2013 não devem ficar disponíveis no módulo público da Plataforma Sucupira (#26499)
	public List<CalendarioColetaDados> findGeralAPartir2013(){
		
		String hql = " SELECT calendario.id, calendario.denominacao, calendario.anoBase " +
					 " FROM CalendarioColetaDados calendario " +
					 " WHERE calendario.evento.id = :idEvento " +
					 " AND calendario.anoBase > 2012" +
					 " ORDER BY calendario.anoBase DESC, calendario.denominacao ";

		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idEvento", Evento.COLETA_INFORMACAO);
		
		List<CalendarioColetaDados> calendarios = new ArrayList<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			CalendarioColetaDados calendario = new CalendarioColetaDados();
			calendario.setId(parseLong(obj[i++]));
			calendario.setDenominacao(parseString(obj[i++]));
			calendario.setAnoBase(parseInteger(obj[i++]));
			
			calendarios.add(calendario);
		}
		
		return calendarios;
	}
	
}
