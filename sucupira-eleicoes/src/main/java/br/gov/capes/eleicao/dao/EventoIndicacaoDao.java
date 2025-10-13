package br.gov.capes.eleicao.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;
import javax.persistence.Query;
import javax.transaction.UserTransaction;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.eleicao.dominio.Elegivel;
import br.gov.capes.eleicao.dominio.Eleitor;
import br.gov.capes.eleicao.dominio.EventoIndicacao;
import br.gov.capes.eleicao.dominio.Indicacao;

/**
 * Responsável por realizar as consultas que diz respeito aos eventos de indicação de coordenador de área.
 *
 * @author Thalisson Muriel
 *
 */
public class EventoIndicacaoDao extends GenericDao{
	
	/** Contador de registros para save */
	private long contadorRegistros;
	
	@Resource
	private UserTransaction tx;
	
	/**
	 * Responsável por recuperar os eventos de um determinado eleitor.
	 * 
	 * @param idEleitor
	 * @return
	 */
	public List<EventoIndicacao> findByIdEleitor(long idEleitor){
		String sql = "SELECT DISTINCT evento.id_evento_indicacao, evento.nm_evento_indicacao, " +
				"evento.dt_inicio_evento_indicacao, evento.dt_fim_evento_indicacao " +
				"FROM ppg_eleicao.evento_indicacao evento " +
				"JOIN ppg_eleicao.pessoa_eleitor eleitor " +
				"	ON evento.id_evento_indicacao = eleitor.id_evento_indicacao " +
				"WHERE eleitor.id_pessoa_fisica = :idEleitor " +
				"AND eleitor.in_ativo = :ativo " +
				"ORDER BY evento.nm_evento_indicacao";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idEleitor", idEleitor);
		q.setParameter("ativo", true);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<EventoIndicacao> eventos = new ArrayList<EventoIndicacao>();
		
		for(Object[] obj: lista){
			int i = 0;
			
			EventoIndicacao evento = new EventoIndicacao();
			evento.setId(parseLong(obj[i++]));
			evento.setNome(parseString(obj[i++]));
			evento.setDataInicio(parseDate(obj[i++]));
			evento.setDataFim(parseDate(obj[i++]));
			
			if(!eventos.contains(evento))
				eventos.add(evento);
		}
		
		return eventos;
	}
	
	/**
	 * Responsável por recuperar todos os eventos de indicação vigentes.
	 * 
	 * @return
	 */
	public List<EventoIndicacao> findVigentes(){
		String sql = "SELECT DISTINCT evento.id_evento_indicacao, evento.nm_evento_indicacao " +
				"FROM ppg_eleicao.evento_indicacao evento " +
				"WHERE dt_fim_evento_indicacao >= :dataAtual " +
				"ORDER BY evento.nm_evento_indicacao";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("dataAtual", CalendarUtil.descartarHoras(new Date()));
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<EventoIndicacao> eventos = new ArrayList<EventoIndicacao>();
		
		for(Object[] obj: lista){
			int i = 0;
			
			EventoIndicacao evento = new EventoIndicacao();
			evento.setId(parseLong(obj[i++]));
			evento.setNome(parseString(obj[i++]));
			
			if(!eventos.contains(evento))
				eventos.add(evento);
		}
		
		return eventos;
	}
	
	public List<EventoIndicacao> findGeral(String nome, boolean soVigentes){
		String sql = " SELECT ID_EVENTO_INDICACAO, DT_INICIO_EVENTO_INDICACAO, DT_FIM_EVENTO_INDICACAO, NM_EVENTO_INDICACAO " +
					 " FROM PPG_ELEICAO.EVENTO_INDICACAO " +
					 " WHERE 1=1 ";
		
		if (soVigentes)
			sql += " AND DT_INICIO_EVENTO_INDICACAO <= :dataAtual AND DT_FIM_EVENTO_INDICACAO >= :dataAtual ";
		
		if (!isEmpty(nome))
			sql += " AND " + SQLUtil.gerarLikeSemAcentos("nm_evento_indicacao", "'%' || :nome || '%'");
		
		sql += " ORDER BY nm_evento_indicacao ";
		Query q = getEntityManager().createNativeQuery(sql);
		
		if (soVigentes)
			q.setParameter("dataAtual", CalendarUtil.descartarHoras(new Date()));
		
		if (!isEmpty(nome))
			q.setParameter("nome", nome);
		
		List<EventoIndicacao> eventos = new ArrayList<>();
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj : lista){
			int i = 0;
			
			EventoIndicacao e = new EventoIndicacao();
			
			e.setId(((BigDecimal) obj[i++]).longValue());
			e.setDataInicio((Date) obj[i++]);
			e.setDataFim((Date) obj[i++]);
			e.setNome((String)obj[i++]);
			
			eventos.add(e);
		}
		
		return eventos;
	}
	
	public boolean existeEventoByNome(String nome){
		
		String hql = "SELECT COUNT(evento.id) " +
				"FROM EventoIndicacao evento " +
				"WHERE UPPER(evento.nome) = :nome ";
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("nome", nome.toUpperCase());
		
		Long eventos = (Long)q.getSingleResult();
		
		return eventos > 0;
		
	}

	public List<Long> findIdsPessoasBySql(String sql){
		
		try {
			Query q = getEntityManager().createNativeQuery(sql);
			
			List<Long> ids = new ArrayList<>();
			List<Object> lista = q.getResultList();
			
			for(Object obj : lista){
				Long id = ((BigDecimal) obj).longValue();
				ids.add(id);
			}
			
			return ids;
		}catch (Exception e) {
			
			return null;
		}
	}
	
	/**
	 * Responsável por copiar um formulário
	 * @param formularioOrigem
	 * @param anoDestino
	 * @param usuario
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void copiarEvento(EventoIndicacao evento, List<Elegivel> elegiveis, List<Eleitor> eleitores) throws Exception {
		
		tx.setTransactionTimeout(60*60); //Timeout de 1 hora
		tx.begin();
		
		try{
			contadorRegistros = 0;
			
			save(evento);
			
			copiarElegiveis(elegiveis, eleitores);
			
			getSession().flush();
			getSession().clear();
			tx.commit();
		
		}catch(Exception e){
			tx.rollback();
			throw e;
		}
	}
	
	public void copiarElegiveis(List<Elegivel> elegiveis, List<Eleitor> eleitores) throws Exception{
		
		for (Elegivel e : elegiveis){
			save(e);
		}
		
		copiarEleitores(eleitores);
	}
	
	public void copiarEleitores(List<Eleitor> eleitores) throws Exception{
		
		for (Eleitor e : eleitores){
			save(e);
		}
		
	}
	
	public void alterarEvento(EventoIndicacao evento, List<Elegivel> elegiveisRemovidos, List<Elegivel> elegiveisAdicionados, List<Elegivel> elegiveisRecuperados,
			List<Eleitor> eleitoresRemovidos, List<Eleitor> eleitoresAdicionados, List<Eleitor> eleitoresRecuperados,
			List<Long> indicacoesRemovidas, List<Long> indicacoesRecuperados) throws Exception{
		
		tx.setTransactionTimeout(60*60); //Timeout de 1 hora
		tx.begin();
		
		try{
			contadorRegistros = 0;
			
			String sql = " UPDATE PPG_ELEICAO.EVENTO_INDICACAO " +
						 " set NM_EVENTO_INDICACAO = '" + evento.getNome() + 
						 "', DS_EVENTO_INDICACAO = '" + evento.getDescricao() +
						 "', DT_INICIO_EVENTO_INDICACAO = '" + CalendarUtil.format(evento.getDataInicio(),"dd/MM/yy") + 
						 "', DT_FIM_EVENTO_INDICACAO = '" + CalendarUtil.format(evento.getDataFim(),"dd/MM/yy") + "'" +
						 ", dh_Ultima_Alteracao = sysdate " +
						 " where ID_EVENTO_INDICACAO = " + evento.getId();
			
			org.hibernate.Query q1 = getSession().createSQLQuery(sql);
			q1.executeUpdate();
			
			alterarElegiveis(evento, elegiveisRemovidos, elegiveisAdicionados, elegiveisRecuperados, eleitoresRemovidos, eleitoresAdicionados, eleitoresRecuperados, indicacoesRemovidas, indicacoesRecuperados);
			
			getSession().flush();
			getSession().clear();
			tx.commit();
		
		}catch(Exception e){
			tx.rollback();
			throw e;
		}
		
		
	}
	
	public void alterarElegiveis(EventoIndicacao evento, List<Elegivel> elegiveisRemovidos, List<Elegivel> elegiveisAdicionados, List<Elegivel> elegiveisRecuperados,
			List<Eleitor> eleitoresRemovidos, List<Eleitor> eleitoresAdicionados, List<Eleitor> eleitoresRecuperados, 
			List<Long> indicacoesRemovidas, List<Long> indicacoesRecuperados) throws DAOException{
		
		List<Long> idsRemovidos = new ArrayList<>();
		Map<Long, List<Long>> mapaGruposIdElegiveis = new HashMap<>();
		
		for (Elegivel e : elegiveisRemovidos)
			idsRemovidos.add(e.getId());
		
		for (Elegivel e : elegiveisAdicionados)
			save(e);
		
		for (Elegivel e : elegiveisRecuperados){
			if (!mapaGruposIdElegiveis.containsKey(e.getGrupo().getId()))
				mapaGruposIdElegiveis.put(e.getGrupo().getId(), new ArrayList<Long>());
			
			mapaGruposIdElegiveis.get(e.getGrupo().getId()).add(e.getId());
		}
		if(!isEmpty(idsRemovidos)){
			String hql = "UPDATE " + Elegivel.class.getSimpleName() + " SET ativo = :campo, dhUltimaAlteracao = sysdate WHERE " + SQLUtil.gerarStringIn("id", idsRemovidos);
		
			org.hibernate.Query q = getSession().createQuery(hql);
			q.setParameter("campo", false);
			q.executeUpdate();
		}
		
		if(!isEmpty(mapaGruposIdElegiveis)){
			
			for (Long idGrupo : mapaGruposIdElegiveis.keySet()){	
				String hql = "UPDATE " + Elegivel.class.getSimpleName() + " SET ativo = :campo, dhUltimaAlteracao = sysdate, id_grupo_elegivel = :idGrupo  WHERE " + SQLUtil.gerarStringIn("id_pessoa_elegivel", mapaGruposIdElegiveis.get(idGrupo));
			
				org.hibernate.Query q = getSession().createQuery(hql);
				q.setParameter("campo", true);
				q.setParameter("idGrupo", idGrupo);
				q.executeUpdate();
			}
		}
		
		
		alterarEleitor(evento, eleitoresRemovidos, eleitoresAdicionados, eleitoresRecuperados, indicacoesRemovidas, indicacoesRecuperados);
		
	}
	
	public void alterarEleitor(EventoIndicacao evento, List<Eleitor> eleitoresRemovidos, List<Eleitor> eleitoresAdicionados, List<Eleitor> eleitoresRecuperados, List<Long> indicacoesRemovidas, List<Long> indicacoesRecuperados) throws DAOException{
		
		List<Long> idsRemovidos = new ArrayList<>();
		Map<Long, List<Long>> mapaGruposIdEleitores = new HashMap<>();
		
		for (Eleitor e : eleitoresRemovidos)
			idsRemovidos.add(e.getId());
		
		for (Eleitor e : eleitoresRecuperados){
			if (!mapaGruposIdEleitores.containsKey(e.getGrupo().getId()))
				mapaGruposIdEleitores.put(e.getGrupo().getId(), new ArrayList<Long>());
			
			mapaGruposIdEleitores.get(e.getGrupo().getId()).add(e.getId());
		}
		
		if(!isEmpty(indicacoesRemovidas)){
			String hql = "UPDATE " + Indicacao.class.getSimpleName() + " SET ativo = :campo, dhUltimaAlteracao = sysdate WHERE " + SQLUtil.gerarStringIn("id", indicacoesRemovidas);
			
			org.hibernate.Query q = getSession().createQuery(hql);
			q.setParameter("campo", false);
			q.executeUpdate();
		}
		
		if(!isEmpty(idsRemovidos)){
			String hql = "UPDATE " + Eleitor.class.getSimpleName() + " SET ativo = :campo, dhUltimaAlteracao = sysdate WHERE " + SQLUtil.gerarStringIn("id", idsRemovidos);
		
			org.hibernate.Query q = getSession().createQuery(hql);
			q.setParameter("campo", false);
			q.executeUpdate();
		}
		
		for (Eleitor e : eleitoresAdicionados)
			save(e);
		
		if(!isEmpty(indicacoesRecuperados)){
			String hql = "UPDATE " + Indicacao.class.getSimpleName() + " SET ativo = :campo, dhUltimaAlteracao = sysdate WHERE " + SQLUtil.gerarStringIn("id", indicacoesRecuperados);
			
			org.hibernate.Query q = getSession().createQuery(hql);
			q.setParameter("campo", true);
			q.executeUpdate();
		}
		
		if(!isEmpty(mapaGruposIdEleitores)){
			
			for (Long idGrupo : mapaGruposIdEleitores.keySet()){
				String sql = "UPDATE PPG_ELEICAO.PESSOA_ELEITOR SET in_ativo = :campo, dh_ultima_alteracao = sysdate, id_grupo_eleitor = :idGrupo WHERE " + SQLUtil.gerarStringIn("id_pessoa_eleitor", mapaGruposIdEleitores.get(idGrupo));
			
				org.hibernate.Query q = getSession().createSQLQuery(sql);
				q.setParameter("campo", true);
				q.setParameter("idGrupo", idGrupo);
				q.executeUpdate();
			}
		}
		
	}
	
	public void atualizarGrupos(EventoIndicacao evento, List<Eleitor> eleitoresAdd, List<Eleitor> eleitoresRec, List<Eleitor> eleitoresRem,
			List<Elegivel> elegiveisAdd, List<Elegivel> elegiveisRec, List<Elegivel> elegiveisRem, List<Long> indicacoesRecuperados) throws Exception{
		
		tx.setTransactionTimeout(60*60); //Timeout de 1 hora
		tx.begin();
		
		try{
			contadorRegistros = 0;
			
			atualizarElegiveis(evento, eleitoresAdd, eleitoresRec, eleitoresRem, elegiveisAdd, elegiveisRec, elegiveisRem, indicacoesRecuperados);
			
			getSession().flush();
			getSession().clear();
			tx.commit();
		
		}catch(Exception e){
			tx.rollback();
			throw e;
		}
		
	}
	
	public void atualizarElegiveis(EventoIndicacao evento, List<Eleitor> eleitoresAdd, List<Eleitor> eleitoresRec, List<Eleitor> eleitoresRem,
			List<Elegivel> elegiveisAdd, List<Elegivel> elegiveisRec, List<Elegivel> elegiveisRem, List<Long> indicacoesRecuperados) throws DAOException{
		
		List<Long> idsRemovidos = new ArrayList<>();
		List<Long> idsRecuperados = new ArrayList<>();
		
		for (Elegivel e : elegiveisRem)
			idsRemovidos.add(e.getId());
		
		for (Elegivel e : elegiveisAdd)
			save(e);
		
		for (Elegivel e : elegiveisRec)
			idsRecuperados.add(e.getId());
		
		if(!isEmpty(idsRemovidos)){
			String hql = "UPDATE " + Elegivel.class.getSimpleName() + " SET ativo = :campo, dhUltimaAlteracao = sysdate WHERE " + SQLUtil.gerarStringIn("id", idsRemovidos);
		
			org.hibernate.Query q = getSession().createQuery(hql);
			q.setParameter("campo", false);
			q.executeUpdate();
		}
		
		if(!isEmpty(idsRecuperados)){
			String hql = "UPDATE " + Elegivel.class.getSimpleName() + " SET ativo = :campo, dhUltimaAlteracao = sysdate WHERE " + SQLUtil.gerarStringIn("id", idsRecuperados);
		
			org.hibernate.Query q = getSession().createQuery(hql);
			q.setParameter("campo", true);
			q.executeUpdate();
		}
		
		atualizarEleitores(evento, eleitoresAdd, eleitoresRec, eleitoresRem, indicacoesRecuperados);
		
	}
	
	public void atualizarEleitores(EventoIndicacao evento, List<Eleitor> eleitoresAdd, List<Eleitor> eleitoresRec, List<Eleitor> eleitoresRem, List<Long> indicacoesRecuperados) throws DAOException{
		
		List<Long> idsRemovidos = new ArrayList<>();
		List<Long> idsRecuperados = new ArrayList<>();
		
		for (Eleitor e : eleitoresRem)
			idsRemovidos.add(e.getId());
		
		for (Eleitor e : eleitoresRec)
			idsRecuperados.add(e.getId());
				
		if(!isEmpty(idsRemovidos)){
			String hql = "UPDATE " + Eleitor.class.getSimpleName() + " SET ativo = :campo, dhUltimaAlteracao = sysdate WHERE " + SQLUtil.gerarStringIn("id", idsRemovidos);
		
			org.hibernate.Query q = getSession().createQuery(hql);
			q.setParameter("campo", false);
			q.executeUpdate();
		}
		
		for (Eleitor e : eleitoresAdd)
			save(e);
		
		if(!isEmpty(indicacoesRecuperados)){
			String hql = "UPDATE " + Indicacao.class.getSimpleName() + " SET ativo = :campo, dhUltimaAlteracao = sysdate WHERE " + SQLUtil.gerarStringIn("id", indicacoesRecuperados);
			
			org.hibernate.Query q = getSession().createQuery(hql);
			q.setParameter("campo", true);
			q.executeUpdate();
		}
		
		if(!isEmpty(idsRecuperados)){
			String hql = "UPDATE " + Eleitor.class.getSimpleName() + " SET ativo = :campo, dhUltimaAlteracao = sysdate WHERE " + SQLUtil.gerarStringIn("id", idsRecuperados);
		
			org.hibernate.Query q = getSession().createQuery(hql);
			q.setParameter("campo", true);
			q.executeUpdate();
		}
		
	}
	
	@Override
	public void save(PersistDB obj) throws DAOException {
		setaInfoUsuario(obj);
		getSession().persist(obj);
		
		if(contadorRegistros > 0 && contadorRegistros % 500 == 0){
			getSession().flush();
			getSession().clear();
		}
		
		contadorRegistros++;
	}
	
}