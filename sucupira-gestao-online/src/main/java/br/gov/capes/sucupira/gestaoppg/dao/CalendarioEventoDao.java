package br.gov.capes.sucupira.gestaoppg.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Named;
import javax.persistence.NoResultException;
import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.gestaoppg.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;

/**
 * Método responsável por centralizar as consultas de calendário de evento
 * 
 * @author Jusabe Samuel
 *
 */

@Named
public class CalendarioEventoDao extends GenericDao{

	/**
	 * Método responsável pelas consultas nos campos de {@link CalendarioEvento}
	 * 
	 * @param denominacao
	 * @param evento
	 * @param dataInicial
	 * @param dataFinal
	 * @param eventoSolicitacao
	 * @param paginacao
	 * @return
	 */
	public List<CalendarioEvento> consultaPorCampos(String denominacao, List<Long> idEventos, Date dataInicial, Date dataFinal, 
			boolean eventoSolicitacao, PaginacaoListagem paginacao) {
		
		boolean checkDenominacao = (denominacao != "" ? true : false);
		boolean checkEvento = ValidatorUtil.isNotEmpty(idEventos) ? true : false;
		boolean checkPeriodo = (dataInicial != null && dataFinal != null ? true : false);
		
		String select = "SELECT e " ;
		String hql	= "FROM CalendarioEvento e WHERE 1=1";
		
		if(eventoSolicitacao)
			hql += " AND " + SQLUtil.gerarStringNotIn("e.evento.id", Evento.PROPOSTA_CURSOS_NOVOS_ACADEMICO, 
					Evento.PROPOSTA_CURSOS_NOVOS_PROFISSIONAL, Evento.COLETA_INFORMACAO);
		
		if(!eventoSolicitacao){
			hql += " AND e.evento.id = " + Evento.QUALIS  + " ";
		}
		if(checkDenominacao)
			hql += " AND " + SQLUtil.gerarLikeSemAcentos("e.denominacao", ":denominacao") + " ";
		
		if(checkEvento)
			hql += " AND " + SQLUtil.gerarStringIn("e.evento.id", idEventos) + " ";
		
		if(checkPeriodo){
			hql += " AND (trunc(e.dataInicial) between :dataInicial AND :dataFinal)" +
					"AND (trunc(e.dataFinal) between :dataInicial AND :dataFinal)";
		} else if (dataInicial != null) {
			hql += " AND (:dataInicial <= trunc(e.dataInicial))";
		} else if (dataFinal != null) {
			hql += " AND (trunc(e.dataFinal) <= :dataFinal)";
		}
		
		
		hql +=" ORDER BY  e.anoBase DESC, e.dataInicial DESC, e.dataFinal DESC  ";
		
		Query q = getEntityManager().createQuery(select + hql);
		
		if(checkDenominacao)
			q.setParameter("denominacao", "%"+denominacao.toUpperCase()+"%");
		
		if(checkPeriodo){
			q.setParameter("dataInicial", dataInicial, TemporalType.DATE);
			q.setParameter("dataFinal", dataFinal, TemporalType.DATE);
		} else if (dataInicial != null){
			q.setParameter("dataInicial", dataInicial, TemporalType.DATE);
		} else if (dataFinal != null) {
			q.setParameter("dataFinal", dataFinal, TemporalType.DATE);				
		}
		
		if(paginacao != null){
			Query count = getEntityManager().createQuery("SELECT COUNT (e.id) " + hql);
			
			if(checkDenominacao)
				count.setParameter("denominacao", "%"+denominacao.toUpperCase()+"%");
			
			if(checkPeriodo){
				count.setParameter("dataInicial", dataInicial, TemporalType.DATE);
				count.setParameter("dataFinal", dataFinal, TemporalType.DATE);
			} else if (dataInicial != null){
				count.setParameter("dataInicial", dataInicial, TemporalType.DATE);
			} else if (dataFinal != null) {
				count.setParameter("dataFinal", dataFinal, TemporalType.DATE);				
			}
			
			paginacao.setTotalRegistros(((Long)count.getSingleResult()).intValue());
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<CalendarioEvento> calendarios = q.getResultList();
		
		return calendarios;
	}
	
	/**
	 * Responsável pelo número de calendário ativos pelo evento
	 * 
	 * @param idEvento
	 * @return
	 */
	public long countCalendarioAtivoByEvento(long idEvento){
		String hql = " SELECT COUNT(c.id) " +
				" FROM CalendarioEvento c " +
				" WHERE c.dataExclusao IS NULL " +
				" AND c.evento.id = :idEvento ";
	
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idEvento", idEvento);
		
		Long numCalendario = (Long) q.getSingleResult();
		
		return numCalendario.longValue();
	}

	/**
	 * Recupera os calendários vigentes
	 * 
	 * @return
	 * @throws DAOException
	 */
	public List<CalendarioEvento> getCalendariosVigenteColeta() throws DAOException {
		
		String hql = " SELECT c " +
					 " FROM CalendarioEvento c " +
					 " WHERE c.evento.id = :idEvento " +
					 " AND c.dataExclusao IS NULL " +
					 " AND c.dataInicial <= sysdate " +
					 " AND (c.dataFinal >= sysdate OR c.dataFinal IS NULL) " +
					 " AND (c.publico=1 OR c.publico IS NULL) "+
					 " ORDER BY c.anoBase DESC ";
	
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idEvento", Evento.COLETA_INFORMACAO);			
		
		@SuppressWarnings("unchecked")
		List<CalendarioEvento> calendarios = q.getResultList();
		
		return calendarios;
	}
	
	/**
	 * Responsável por recuperar o {@link PeriodoAvaliacao} vigentes
	 * 
	 * @return
	 */
	public List<PeriodoAvaliacao> findPeriodoAvaliacao(){
		String sql = "SELECT per_aval.ID_PERIODO_AVALIACAO,per_aval.NM_PERIODO_AVALIACAO, cal_ev.AN_BASE  "
				+ "FROM PPG_AVALIACAO.PERIODO_AVAL_CALENDARIO per_aval_cal "
				+ "JOIN PPG_AVALIACAO.PERIODO_AVALIACAO per_aval ON per_aval.ID_PERIODO_AVALIACAO = per_aval_cal.ID_PERIODO_AVALIACAO "
				+ "JOIN PPG_GESTAO.CALENDARIO_EVENTO cal_ev ON per_aval_cal.ID_CALENDARIO_EVENTO = cal_ev.ID_CALENDARIO_EVENTO "
				+ "WHERE cal_ev.DT_FIM > TO_CHAR(SYSDATE, 'DD/MM/YYYY')";
		
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<PeriodoAvaliacao> retorno = new ArrayList<PeriodoAvaliacao>();
				
		for(Object[] obj : lista){
			PeriodoAvaliacao periodo = new PeriodoAvaliacao();
			periodo.setId(parseLong(obj[0]));
			periodo.setLabel(parseString(obj[1]));
			periodo.setAnoBase(parseInteger(obj[2]));
			retorno.add(periodo);
		}
		
		return retorno;
				
	}
	
	public Map<Long, Integer> findPeriodoAvaliacaoVigentes(){
		String sql = "SELECT per_aval.ID_PERIODO_AVALIACAO, cal_ev.AN_BASE "
				+ "FROM PPG_AVALIACAO.PERIODO_AVAL_CALENDARIO per_aval_cal "
				+ "JOIN PPG_AVALIACAO.PERIODO_AVALIACAO per_aval ON per_aval.ID_PERIODO_AVALIACAO = per_aval_cal.ID_PERIODO_AVALIACAO "
				+ "JOIN PPG_GESTAO.CALENDARIO_EVENTO cal_ev ON per_aval_cal.ID_CALENDARIO_EVENTO = cal_ev.ID_CALENDARIO_EVENTO "
				+ "WHERE cal_ev.DT_FIM > TO_CHAR(SYSDATE, 'DD/MM/YYYY')";
		
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		Map<Long, Integer> retorno = new HashMap<Long, Integer>();
		
		for(Object[] obj : lista){
			retorno.put(parseLong(obj[0]), parseInteger(obj[1]));
		}
		
		return retorno;
				
	}
	
	/**
	 * Verifica se já existe um {@link CalendarioEvento} de determinado evento em um dado período
	 * 
	 * @param inicio
	 * @param fim
	 * @param idEvento
	 * @return
	 * @throws DAOException
	 */
	public boolean existeCalendario(Date inicio, Date fim, long idEvento, long idCalendario, Integer anoBase) throws DAOException{
		try {
			String hql = "SELECT COUNT(DISTINCT c.id) " +
					 "FROM CalendarioEvento c " +
					 "WHERE c.evento.id = :idEvento AND c.dataExclusao IS NULL " +
					 "AND (" +
					 "	    (:inicio BETWEEN c.dataInicial AND c.dataFinal) " +
					 "	 OR (:fim BETWEEN c.dataInicial AND c.dataFinal) " +
					 "	 OR (c.dataInicial BETWEEN :inicio AND :fim) " +
					 "	 OR (c.dataFinal BETWEEN :inicio AND :fim) " +
					 "	   ) ";
			
			if(idCalendario > 0)
				hql += "AND c.id != :idCalendario";
			
			if(anoBase != null && anoBase > 0)
				hql += " AND c.anoBase = :anoBase ";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("inicio", inicio);
			q.setParameter("fim", fim);
			q.setParameter("idEvento", idEvento);
			
			if(idCalendario > 0)
				q.setParameter("idCalendario", idCalendario);
			
			if(anoBase != null && anoBase > 0)
				q.setParameter("anoBase", anoBase);
			
			
			Long qtdCalendarios = (Long)q.getSingleResult();		
			
			return qtdCalendarios > 0;
		} catch (NoResultException e) {
			return false;
		}
	}
	
	/**
	 * Responsável por recuperar os calendários vigentes do qualis.
	 * 
	 * @return
	 * @throws DAOException
	 */
	public List<CalendarioEvento> getCalendariosQualis() throws DAOException{
		
		String hql = "SELECT c " +
				 "FROM CalendarioEvento c " +
				 "WHERE c.evento.id = :idEvento " +
				 "AND c.dataExclusao IS NULL " +
				 "AND (c.dataFinal >= :dataAtual OR c.dataFinal IS NULL)";

		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("idEvento", Evento.QUALIS);
		q.setParameter("dataAtual", new Date());
		
		@SuppressWarnings("unchecked")
		List<CalendarioEvento> calendarios = q.getResultList();
		
		if(ValidatorUtil.isEmpty(calendarios))
			return new ArrayList<>();
		
		return calendarios;
	}
	
	/**
	 * Responsável por recuperar os calendários vigentes do qualis.
	 * 
	 * @return
	 * @throws DAOException
	 */
	public List<Integer> getAnosCalendariosQualis() throws DAOException{
		
		String hql = "SELECT c.anoBase " +
				 "FROM CalendarioEvento c " +
				 "WHERE c.evento.id = :idEvento " +
				 "AND c.dataExclusao IS NULL " +
				 "AND (c.dataFinal >= :dataAtual OR c.dataFinal IS NULL) " +
				 "ORDER BY c.anoBase";

		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("idEvento", Evento.QUALIS);
		q.setParameter("dataAtual", new Date());
		
		@SuppressWarnings("unchecked")
		List<Integer> anos = q.getResultList();
		
		if(ValidatorUtil.isEmpty(anos))
			return new ArrayList<>();
		
		return anos;
	}
	
	/**
	 * Método que verifica se existem calendários de solicitação ativos, recebendo o id do 
	 * evento como parâmetro
	 * 
	 * @param eventoSolicitacao
	 * @return
	 */
	public boolean existeCalendarioAtivoSolicitacoes(Long idEventoSolicitacao){

		String sql = "SELECT count(calendario.id_calendario_evento)" +
				" FROM ppg_gestao.calendario_evento calendario" +
				" JOIN ppg_gestao.evento evento ON evento.id_evento = calendario.id_evento" +
				" WHERE evento.id_evento = :idEventoSolicitacao" +
				" AND calendario.dt_exclusao is null " +
				" AND calendario.dt_inicio <= :dataAtual " +
				" AND (calendario.dt_fim >= :dataAtual OR calendario.dt_fim IS NULL) ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("dataAtual", new Date(), TemporalType.TIMESTAMP);
		q.setParameter("idEventoSolicitacao", idEventoSolicitacao);
		
		Long count = ((BigDecimal) q.getSingleResult()).longValue();
		if(count > 0)
			return true;
		
		return false;
	}

	/**
	 * Recupera as propostas de programa pelo {@link CalendarioEvento}
	 * 
	 * @param idCalendario
	 * @return
	 */
	public long getQtdPropProgramaByCalendario(Long idCalendario){
		String sql = 	" SELECT COUNT(*) " +
						" FROM PPG_PCN.prop_programa " +
						" WHERE id_calendario_evento = :idCalendario ";
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idCalendario", idCalendario);
		
		BigDecimal qtd = (BigDecimal) q.getSingleResult();
		return qtd.longValue();
		
	}
	
	/**
	 * Recupera o quantitativo de projetos minter/dinter associados ao {@link CalendarioEvento}
	 * 
	 * @param idCalendario
	 * @return
	 */
	public long getQtdProjetosMinterDinterByCalendario(Long idCalendario){
		String sql = 	" SELECT COUNT(*) " +
						" FROM PPG_MINTER_DINTER.proposta_minter_dinter " +
						" WHERE id_calendario_evento = :idCalendario ";
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idCalendario", idCalendario);
		
		BigDecimal qtd = (BigDecimal) q.getSingleResult();
		return qtd.longValue();
		
	}
	
	/**
	 * 
	 * Retorna, através de consulta projetada, as informações do calendário passado
	 * 
	 * @param calendario
	 * @return
	 */
	public CalendarioEvento findCalendarioByCalendario(Long calendario){
		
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
			CalendarioEvento cal = new CalendarioEvento();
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
	
	// Método do portal Público.
	/**
	 * Responsável por recuperar todos os {@link CalendarioEvento}
	 * 
	 * @param denominacao
	 * @param evento
	 * @param dataInicial
	 * @param dataFinal
	 * @param eventoSolicitacao
	 * @param paginacao
	 * @return
	 */
	public List<CalendarioEvento> consultaPorCamposPUBLICO(PaginacaoListagem paginacao) {
		String select = " SELECT calendario " ;
		String hql	= " FROM CalendarioEvento calendario " +
					  " WHERE calendario.dataExclusao IS NULL " +
					  " AND ( (calendario.evento.id IN (:eventoAPCNAcademico, :eventoAPCNProfissional) ) " +
					  " OR (calendario.evento.id = :eventoColeta ) ) " +
		  			  " ORDER BY calendario.anoBase, calendario.evento.denominacao ";
		
		Query q = getEntityManager().createQuery(select + hql);
		q.setParameter("eventoAPCNAcademico", Evento.PROPOSTA_CURSOS_NOVOS_ACADEMICO);
		q.setParameter("eventoAPCNProfissional", Evento.PROPOSTA_CURSOS_NOVOS_PROFISSIONAL);
		q.setParameter("eventoColeta", Evento.COLETA_INFORMACAO);
		
		if(paginacao != null){
			Query count = getEntityManager().createQuery("SELECT COUNT (calendario.id) " + hql);
			
			paginacao.setTotalRegistros(((Long)count.getSingleResult()).intValue());
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<CalendarioEvento> calendarios = q.getResultList();
		
		return calendarios;
	}
	
	/**
	 * Retorna um calendário pela modalidade, evento e datas
	 * @param idEvento
	 * @param dataInicio
	 * @param dataFim
	 * @param modalidades
	 * @return
	 */
	public List<CalendarioEvento> findCalendarioComModalidades(long idEvento, Date dataInicio, Date dataFim, List<ProgramaModalidade> modalidades){
		
		String sql = " SELECT DISTINCT calendario.ID_CALENDARIO_EVENTO, calendario.ds_calendario " +
				" FROM PPG_GESTAO.CALENDARIO_EVENTO calendario" +
				" LEFT JOIN PPG_GESTAO.CALENDARIO_MODALIDADE_PROGRAMA calendarioModalidade ON calendarioModalidade.ID_CALENDARIO_EVENTO = calendario.ID_CALENDARIO_EVENTO" +
				" WHERE calendario.ID_EVENTO = :idEvento " +
				" AND ( " +
				"	(:inicio BETWEEN calendario.DT_INICIO AND calendario.DT_FIM) " +
				"	OR " +
				"	(:fim BETWEEN calendario.DT_INICIO AND calendario.DT_FIM)" +
				"	OR " +
				"	(calendario.DT_INICIO BETWEEN :inicio AND :fim)" +
				"	 OR " +
				"	(calendario.DT_FIM BETWEEN :inicio AND :fim)" +
				" ) ";
		
		if(isNotEmpty(modalidades)){
			sql +=  " AND "+SQLUtil.gerarStringInPersistDB("calendarioModalidade.ID_PROGRAMA_MODALIDADE", modalidades);
		}
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setMaxResults(1);
		q.setParameter("idEvento", idEvento);
		q.setParameter("inicio", dataInicio, TemporalType.DATE);
		q.setParameter("fim", dataFim, TemporalType.DATE);
		
		List<CalendarioEvento> calendarios = new ArrayList<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			CalendarioEvento calendario = new CalendarioEvento();
			calendario.setId(parseLong(obj[0]));
			calendario.setDenominacao(parseString(obj[1]));
			calendarios.add(calendario);
		}
		
		return calendarios;
	}
	
	public List<PeriodoAvaliacao> findPeriodosAvaliacao(){
		String sql = "SELECT DISTINCT per_aval.ID_PERIODO_AVALIACAO, per_aval.NM_PERIODO_AVALIACAO "
				+ "FROM PPG_AVALIACAO.PERIODO_AVAL_CALENDARIO per_aval_cal "
				+ "JOIN PPG_AVALIACAO.PERIODO_AVALIACAO per_aval ON per_aval.ID_PERIODO_AVALIACAO = per_aval_cal.ID_PERIODO_AVALIACAO "
				+ "JOIN PPG_GESTAO.CALENDARIO_EVENTO cal_ev ON per_aval_cal.ID_CALENDARIO_EVENTO = cal_ev.ID_CALENDARIO_EVENTO "
				+ "WHERE per_aval.id_tp_avaliacao = 1 " 
				+ "ORDER BY per_aval.NM_PERIODO_AVALIACAO ";
		
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<PeriodoAvaliacao> retorno = new ArrayList<PeriodoAvaliacao>();
				
		for(Object[] obj : lista){
			PeriodoAvaliacao periodo = new PeriodoAvaliacao();
			periodo.setId(parseLong(obj[0]));
			periodo.setLabel(parseString(obj[1]));
			retorno.add(periodo);
		}
		
		return retorno;
				
	}
	
	public Map<Long, Integer> findPeriodosAvaliacaoVigentes(){
		String sql = "SELECT DISTINCT per_aval.ID_PERIODO_AVALIACAO, cal_ev.AN_BASE "
				+ "FROM PPG_AVALIACAO.PERIODO_AVAL_CALENDARIO per_aval_cal "
				+ "JOIN PPG_AVALIACAO.PERIODO_AVALIACAO per_aval ON per_aval.ID_PERIODO_AVALIACAO = per_aval_cal.ID_PERIODO_AVALIACAO "
				+ "JOIN PPG_GESTAO.CALENDARIO_EVENTO cal_ev ON per_aval_cal.ID_CALENDARIO_EVENTO = cal_ev.ID_CALENDARIO_EVENTO "
				+ "WHERE per_aval.id_tp_avaliacao = 1 " 
				+ "ORDER BY cal_ev.AN_BASE ";
		
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		Map<Long, Integer> retorno = new HashMap<Long, Integer>();
		
		for(Object[] obj : lista){
			retorno.put(parseLong(obj[0]), parseInteger(obj[1]));
		}
		
		return retorno;
				
	}
	
	public List<PeriodoAvaliacao> findPeriodosAvaliacaoAnosBaseCalendario(){
		String sql = "SELECT DISTINCT per_aval.ID_PERIODO_AVALIACAO, MIN(cal_ev.an_base), MAX(cal_ev.an_base) "
				+ " FROM PPG_AVALIACAO.PERIODO_AVAL_CALENDARIO per_aval_cal "
				+ " JOIN PPG_AVALIACAO.PERIODO_AVALIACAO per_aval ON per_aval.ID_PERIODO_AVALIACAO = per_aval_cal.ID_PERIODO_AVALIACAO "
				+ " JOIN PPG_GESTAO.CALENDARIO_EVENTO cal_ev ON per_aval_cal.ID_CALENDARIO_EVENTO = cal_ev.ID_CALENDARIO_EVENTO "
				+ " WHERE per_aval.id_tp_avaliacao = 1 " 
				+ " AND cal_ev.an_base > 2020 "
				+ " GROUP BY per_aval.ID_PERIODO_AVALIACAO "
				+ " ORDER BY per_aval.ID_PERIODO_AVALIACAO ";
		
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<PeriodoAvaliacao> retorno = new ArrayList<PeriodoAvaliacao>();
				
		for(Object[] obj : lista){
			PeriodoAvaliacao periodo = new PeriodoAvaliacao();
			periodo.setId(parseLong(obj[0]));
			periodo.setLabel(parseString(obj[1]) + " - " + parseString(obj[2]));
			
			retorno.add(periodo);
		}
		
		return retorno;
				
	}
}