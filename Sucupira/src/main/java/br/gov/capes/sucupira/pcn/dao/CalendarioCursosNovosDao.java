package br.gov.capes.sucupira.pcn.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.pcn.dominio.CalendarioCursosNovos;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

public class CalendarioCursosNovosDao extends GenericDao {

	/**
	 * Realiza uma busca geral dos calendários de cursos novos
	 * @param nome
	 * @param idEvento
	 * @param inicio
	 * @param fim
	 * @param paginacao
	 * @return
	 */
	public List<CalendarioCursosNovos> findGeral(String nome, long idEvento, Date inicio, Date fim, PaginacaoListagem paginacao) {
		
		String select = " SELECT calendario.id, calendario.denominacao, " +
						" calendario.dataInicial, calendario.dataFinal, calendario.dataExclusao, " +
						" evento.id, evento.denominacao " ;
		
		String hql= " FROM CalendarioCursosNovos calendario " +
					" JOIN calendario.evento evento " +
					" WHERE evento.id IN (:cursosNovosAcademico, :cursosNovosProfissional) ";
		
		if (isNotEmpty(nome)){
			hql += " AND UPPER(calendario.denominacao) LIKE UPPER(:nome) ";
		}
		if (idEvento > 0){
			hql += " AND evento.id = :evento ";
		}
		if (inicio != null && fim != null){
			hql +=  " AND (trunc(calendario.dataInicial) between :dataInicial AND :dataFinal) " +
					" AND (trunc(calendario.dataFinal) between :dataInicial AND :dataFinal) ";
		}else if (inicio != null){ 
			hql += " AND (:dataInicial <= trunc(calendario.dataInicial)) ";
		}else if (fim != null){ 
			hql += " AND (trunc(calendario.dataFinal) <= :dataFinal) ";
		}
		
		hql +=" ORDER BY calendario.dataInicial DESC, calendario.dataFinal DESC  ";
		
		Query q = getEntityManager().createQuery(select + hql);
		setParametrosConsultaGeral(q, nome, idEvento, inicio, fim);
		
		if (paginacao != null){
			Query qCount = getEntityManager().createQuery("SELECT COUNT (DISTINCT calendario.id) " + hql);
			setParametrosConsultaGeral(qCount, nome, idEvento, inicio, fim);
			
			paginacao.setTotalRegistros(((Long) qCount.getSingleResult()).intValue());
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}

		List<CalendarioCursosNovos> calendarios = new ArrayList<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			CalendarioCursosNovos c = new CalendarioCursosNovos();
			c.setId(parseLong(obj[i++]));
			c.setDenominacao(parseString(obj[i++]));
			c.setDataInicial(parseDate(obj[i++]));
			c.setDataFinal(parseDate(obj[i++]));
			c.setDataExclusao(parseDate(obj[i++]));
			c.setEvento(new Evento(parseLong(obj[i++])));
			c.getEvento().setDenominacao(parseString(obj[i++]));
			
			calendarios.add(c);
			
		}
		
		return calendarios;
	}
	
	/**
	 * Preenche os parametros da consulta geral, passando a query
	 * @param query
	 * @param nome
	 * @param idEvento
	 * @param inicio
	 * @param fim
	 */
	private void setParametrosConsultaGeral(Query query, String nome, long idEvento, Date inicio, Date fim) {
		query.setParameter("cursosNovosAcademico", Evento.PROPOSTA_CURSOS_NOVOS_ACADEMICO);
		query.setParameter("cursosNovosProfissional", Evento.PROPOSTA_CURSOS_NOVOS_PROFISSIONAL);

		if (isNotEmpty(nome)){
			query.setParameter("nome", "%"+nome+"%");
		}
		if (idEvento > 0){
			query.setParameter("evento", idEvento);
		}
		if (inicio != null && fim != null){
			query.setParameter("dataInicial", inicio);
			query.setParameter("dataFinal", fim);
		} else if (inicio != null){ 
			query.setParameter("dataInicial", inicio);
		}else if (fim != null){ 
			query.setParameter("dataFinal", fim);
		}
	}

	public CalendarioCursosNovos findCalendarioCursosNovosAcademicoVigente(){
		return getCalendarioCursosNovosVigente(Evento.PROPOSTA_CURSOS_NOVOS_ACADEMICO);
	}
	
	public CalendarioCursosNovos findCalendarioCursosNovosProfissionalVigente(){
		return getCalendarioCursosNovosVigente(Evento.PROPOSTA_CURSOS_NOVOS_PROFISSIONAL);
	}
	
	/**
	 * Recupera o quantitativo de propostas de cursos novos associados ao {@link CalendarioCursosNovos}
	 * 
	 * @param idCalendario
	 * @return
	 */
	public long getQtdPropostasCursosNovosByCalendario(Long idCalendario){
		String sql = 	" SELECT COUNT(*) " +
						" FROM PPG_PCN.prop_programa " +
						" WHERE id_calendario_evento = :idCalendario ";
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idCalendario", idCalendario);
		
		BigDecimal qtd = (BigDecimal) q.getSingleResult();
		return qtd.longValue();
		
	}
	
	public boolean existePropostasCursosNovosVinculadoByCalendario(long idCalendario){
		return getQtdPropostasCursosNovosByCalendario(idCalendario) > 0;
	}
	
	/**
	 * Retorna o {@link CalendarioCursosNovos} vigente
	 * 
	 * @return
	 */
	private CalendarioCursosNovos getCalendarioCursosNovosVigente(long idEvento) {
		String sql = 	" SELECT calendario.id_calendario_evento, calendario.DS_CALENDARIO " +
						" FROM ppg_gestao.calendario_evento calendario " +
						" WHERE calendario.dt_exclusao IS NULL " +
						" AND calendario.id_evento = :idEvento " +
						" AND (calendario.dt_inicio <= sysdate " +
						" 		AND (calendario.dt_fim >= sysdate " +
						"			 OR calendario.dt_fim IS NULL) " +
						" ) ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idEvento", idEvento);
		
		List<Object[]> lista = q.getResultList();
		
		CalendarioCursosNovos calendario = null;
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			calendario = new CalendarioCursosNovos();
			calendario.setId(((BigDecimal) obj[i++]).longValue());
			calendario.setDenominacao((String) obj[i++]);
			
		}
		
		return calendario;
	}

	public CalendarioCursosNovos findCalendarioByProposta(long idProposta) {
		
		String hql = " SELECT calendario.id, calendario.denominacao, " +
				" calendario.dataInicial, calendario.dataFinal, " +
				" evento.id, evento.denominacao " +
				" FROM PropostaPrograma proposta " +
				" JOIN proposta.calendario calendario " +
				" JOIN calendario.evento evento " +
				" WHERE proposta.id = :proposta ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("proposta", idProposta);
		
		CalendarioCursosNovos calendario = new CalendarioCursosNovos();
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			calendario.setId(parseLong(obj[i++]));
			calendario.setDenominacao(parseString(obj[i++]));
			calendario.setDataInicial(parseDate(obj[i++]));
			calendario.setDataFinal(parseDate(obj[i++]));
			calendario.setEvento(new Evento(parseLong(obj[i++])));
			calendario.getEvento().setDenominacao(parseString(obj[i++]));
			
			break;
			
		}
		
		return calendario;
	}
	
	public Map<PropostaPrograma,CalendarioCursosNovos> findByPropostas(List<Long> idsProposta) {
		
		String hql = " SELECT proposta.id, calendario.id, calendario.denominacao, " +
					 " 		  calendario.dataInicial, calendario.dataFinal, " +
					 " 		  evento.id, evento.denominacao " +
					 " FROM PropostaPrograma proposta " +
					 " 	JOIN proposta.calendario calendario " +
					 " 	JOIN calendario.evento evento " +
					 " WHERE "+SQLUtil.gerarStringIn("proposta.id", idsProposta);
		
		Query q = getEntityManager().createQuery(hql);
		
		Map<PropostaPrograma,CalendarioCursosNovos> calendarios = new HashMap<PropostaPrograma,CalendarioCursosNovos>();
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			PropostaPrograma p = new PropostaPrograma(parseLong(obj[i++]));
			
			CalendarioCursosNovos calendario = new CalendarioCursosNovos();
			calendario.setId(parseLong(obj[i++]));
			calendario.setDenominacao(parseString(obj[i++]));
			calendario.setDataInicial(parseDate(obj[i++]));
			calendario.setDataFinal(parseDate(obj[i++]));
			calendario.setEvento(new Evento(parseLong(obj[i++])));
			calendario.getEvento().setDenominacao(parseString(obj[i++]));
			
			calendarios.put(p, calendario);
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
	public CalendarioCursosNovos findByCalendario(Long calendario){
		
		String sql = "SELECT calendario.ID_CALENDARIO_EVENTO, " +
				"			 calendario.DS_CALENDARIO, " +
				"			 calendario.DT_INICIO, " +
				"			 calendario.DT_FIM, " +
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
			CalendarioCursosNovos cal = new CalendarioCursosNovos();
			cal.setId(parseLong(obj[i++]));
			cal.setDenominacao(parseString(obj[i++]));
			cal.setDataInicial(parseDate(obj[i++]));
			cal.setDataFinal(parseDate(obj[i++]));
			cal.setEvento(new Evento(parseLong(obj[i++])));
			cal.getEvento().setDenominacao(parseString(obj[i++]));
			
			return cal;
		} catch (NoResultException nre) {
			return null;
		}
	}
	
	/**
	 * Realiza uma busca de todos os calendários de cursos novos
	 * @param nome
	 * @param idEvento
	 * @param inicio
	 * @param fim
	 * @param paginacao
	 * @return
	 */
	
	public List<CalendarioCursosNovos> findAll() {
		return findGeral(null, 0, null, null, null);
	}
}
