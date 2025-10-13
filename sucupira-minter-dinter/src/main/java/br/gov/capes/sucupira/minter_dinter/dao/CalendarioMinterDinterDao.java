package br.gov.capes.sucupira.minter_dinter.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.minter_dinter.dominio.CalendarioMinterDinter;

public class CalendarioMinterDinterDao extends GenericDao {

	/**
	 * Realiza uma busca geral dos calendários minter/dinter
	 * @param nome
	 * @param idEvento
	 * @param inicio
	 * @param fim
	 * @param paginacao
	 * @return
	 */
	public List<CalendarioMinterDinter> findGeral(String nome, long idEvento, Date inicio, Date fim, PaginacaoListagem paginacao) {
		
		String select = " SELECT calendario.id, calendario.denominacao, " +
						" calendario.dataInicial, calendario.dataFinal, calendario.dataExclusao, " +
						" evento.id, evento.denominacao " ;
		
		String hql= " FROM CalendarioMinterDinter calendario " +
					" JOIN calendario.evento evento " +
					" WHERE evento.id IN (:minterDinterAcademico, :minterDinterProfissional) ";
		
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

		List<CalendarioMinterDinter> calendarios = new ArrayList<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			CalendarioMinterDinter c = new CalendarioMinterDinter();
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
		query.setParameter("minterDinterAcademico", Evento.PROPOSTA_MINTER_DINTER_ACADEMICO);
		query.setParameter("minterDinterProfissional", Evento.PROPOSTA_MINTER_DINTER_PROFISSIONAL);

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

	public CalendarioMinterDinter findCalendarioMinterDinterAcademicoVigente(){
		return getCalendarioMinterDinterVigente(Evento.PROPOSTA_MINTER_DINTER_ACADEMICO);
	}
	
	public CalendarioMinterDinter findCalendarioMinterDinterProfissionalVigente(){
		return getCalendarioMinterDinterVigente(Evento.PROPOSTA_MINTER_DINTER_PROFISSIONAL);
	}
	
	/**
	 * Recupera o quantitativo de projetos minter/dinter associados ao {@link CalendarioMinterDinter}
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
	
	public boolean existeProjetoMinterDinterVinculadoByCalendario(long idCalendario){
		return getQtdProjetosMinterDinterByCalendario(idCalendario) > 0;
	}
	
	/**
	 * Retorna o {@link CalendarioMinterDinter} projeto minter/dinter vigente
	 * 
	 * @return
	 */
	private CalendarioMinterDinter getCalendarioMinterDinterVigente(long idEvento) {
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
		
		CalendarioMinterDinter calendario = null;
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			calendario = new CalendarioMinterDinter();
			calendario.setId(((BigDecimal) obj[i++]).longValue());
			calendario.setDenominacao((String) obj[i++]);
			
		}
		
		return calendario;
	}

	public CalendarioMinterDinter findCalendarioByProjeto(long idProjeto) {
		
		String hql = " SELECT calendario.id, calendario.denominacao, " +
				" calendario.dataInicial, calendario.dataFinal, " +
				" evento.id, evento.denominacao " +
				" FROM PropostaMinterDinter projeto " +
				" JOIN projeto.calendario calendario " +
				" JOIN calendario.evento evento " +
				" WHERE projeto.id = :projeto ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("projeto", idProjeto);
		
		CalendarioMinterDinter calendario = new CalendarioMinterDinter();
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

	public Collection<CalendarioMinterDinter> findAll() {
		return findGeral(null, 0, null, null, null);
	}
	
}
