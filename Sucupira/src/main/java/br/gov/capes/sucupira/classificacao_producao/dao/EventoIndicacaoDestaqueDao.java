package br.gov.capes.sucupira.classificacao_producao.dao;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Named;
import javax.persistence.Query;
import javax.persistence.TemporalType;

import org.hibernate.SQLQuery;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.ParserUtil;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoAno;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoSubtipo;
import br.gov.capes.sucupira.classificacao_producao.dominio.TipoEventoIndicacaoDestaque;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;

@Named
public class EventoIndicacaoDestaqueDao extends GenericDao {
	
	private static final long serialVersionUID = 4300995137371318604L;

	public List<EventoIndicacaoDestaque> findGeral(String nome, long tipoEventoId, long tipoProducaoId, 
			long subtipoProducaoId, int anoBase, PaginacaoListagem paginacao){
		
		String sql = "SELECT ei.ID_EVENTO_INDICACAO, ei.NM_EVENTO_INDICACAO, " + 
				"	   		 ei.DT_INICIO_INDICACAO, ei.DT_FIM_INDICACAO, " + 
				"	   		 tipo.ID_TIPO_EVENTO_INDICACAO, tipo.NM_TIPO_EVENTO_INDICACAO, " + 
				"	   		 anoEvento.anos " + 
				"	  FROM PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO ei " + 
				"		JOIN PPG_CLASSIFICACAO_PRODUCAO.TIPO_EVENTO_INDICACAO tipo " + 
				"			ON tipo.ID_TIPO_EVENTO_INDICACAO = ei.ID_TIPO_EVENTO_INDICACAO " + 
				"		JOIN ( " + 
				"			SELECT ano.ID_EVENTO_INDICACAO, " + 
				"				   LISTAGG(ano.AN_BASE,',') " + 
				"	   					WITHIN GROUP (ORDER BY ano.ID_EVENTO_INDICACAO) AS ANOS " + 
				"			FROM PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO_ANO ano " + 
				"			GROUP BY ano.ID_EVENTO_INDICACAO " + 
				"		) anoEvento ON anoEvento.ID_EVENTO_INDICACAO = ei.ID_EVENTO_INDICACAO " + 
				"	  WHERE 1 = 1 ";
		
		if (ValidatorUtil.isNotEmpty(nome)) {
			sql += "AND "+SQLUtil.gerarLikeSemAcentos("ei.NM_EVENTO_INDICACAO", ":nome");
		}
		
		if (tipoEventoId > 0) {
			sql += "		AND ei.ID_TIPO_EVENTO_INDICACAO = :tipoEventoId ";
		}
		
		if (tipoProducaoId > 0) {
			sql += "		AND EXISTS ( " + 
					"			SELECT 1 FROM PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO_SUBTP_PROD eisp  " + 
					"			WHERE eisp.ID_EVENTO_INDICACAO = ei.ID_EVENTO_INDICACAO  " + 
					"				AND eisp.ID_TP_PRODUCAO = :tipoProducaoId) ";
		}
		
		if (subtipoProducaoId > 0) {
			sql += "		AND EXISTS ( " + 
					"			SELECT 1 FROM PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO_SUBTP_PROD eisp  " + 
					"			WHERE eisp.ID_EVENTO_INDICACAO = ei.ID_EVENTO_INDICACAO  " + 
					"				AND eisp.ID_TP_SUBTP_PRODUCAO = :subtipoProducaoId) ";
		}
		
		if (anoBase > 0) {
			sql += "		AND EXISTS ( " + 
					"			SELECT 1 FROM PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO_ANO eia " + 
					"			WHERE eia.ID_EVENTO_INDICACAO = ei.ID_EVENTO_INDICACAO  " + 
					"				AND eia.AN_BASE = :anoBase) ";
		}
		
		Query q = getEntityManager().createNativeQuery(sql);
		if (ValidatorUtil.isNotEmpty(nome)) {
			q.setParameter("nome", "%"+nome+"%");
		}
		if (tipoEventoId > 0) {
			q.setParameter("tipoEventoId", tipoEventoId);
		}
		if (tipoProducaoId > 0) {
			q.setParameter("tipoProducaoId", tipoProducaoId);
		}
		if (subtipoProducaoId > 0) {
			q.setParameter("subtipoProducaoId", subtipoProducaoId);
		}
		if (anoBase > 0) {
			q.setParameter("anoBase", anoBase);
		}
		
		if (paginacao != null) {
			
			String count = "SELECT COUNT(1) FROM ("+sql+") ";
			Query qCount = getEntityManager().createNativeQuery(count);
			
			if (ValidatorUtil.isNotEmpty(nome)) {
				qCount.setParameter("nome", "%"+nome+"%");
			}
			if (tipoEventoId > 0) {
				qCount.setParameter("tipoEventoId", tipoEventoId);
			}
			if (tipoProducaoId > 0) {
				qCount.setParameter("tipoProducaoId", tipoProducaoId);
			}
			if (subtipoProducaoId > 0) {
				qCount.setParameter("subtipoProducaoId", subtipoProducaoId);
			}
			if (anoBase > 0) {
				qCount.setParameter("anoBase", anoBase);
			}
			
			paginacao.setTotalRegistros(ParserUtil.parseInteger(qCount.getSingleResult()));
			q.setMaxResults(paginacao.getMaxResult());
			q.setFirstResult(paginacao.getFirstResult());
		}
		
		List<EventoIndicacaoDestaque> resultado = new ArrayList<EventoIndicacaoDestaque>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista) {
			int i = 0;
			
			EventoIndicacaoDestaque evento = new EventoIndicacaoDestaque();
			evento.setId(ParserUtil.parseLong(obj[i++]));
			evento.setNome(ParserUtil.parseString(obj[i++]));
			evento.setInicioIndicacao(ParserUtil.parseDate(obj[i++]));
			evento.setFimIndicacao(ParserUtil.parseDate(obj[i++]));
			
			evento.setTipoEvento(new TipoEventoIndicacaoDestaque());
			evento.getTipoEvento().setId(ParserUtil.parseLong(obj[i++]));
			evento.getTipoEvento().setNome(parseString(obj[i++]));
			
			evento.setAnosString(ParserUtil.parseString(obj[i++]));
			
			resultado.add(evento);
		}
		
		return resultado;
	}
	
	public List<EventoIndicacaoDestaque> findByTipoEvento(long tipoEventoId){
		
		String sql = "SELECT ei.ID_EVENTO_INDICACAO, ei.NM_EVENTO_INDICACAO, " + 
				"	   		 ei.DT_INICIO_INDICACAO, ei.DT_FIM_INDICACAO, " + 
				"	   		 tipo.ID_TIPO_EVENTO_INDICACAO, tipo.NM_TIPO_EVENTO_INDICACAO, " + 
				"	   		 anoEvento.AN_BASE, subtpEvento.ID_TP_PRODUCAO, " + 
				"	   		 subtpEvento.ID_TP_SUBTP_PRODUCAO " + 
				"	  FROM PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO ei " + 
				"		JOIN PPG_CLASSIFICACAO_PRODUCAO.TIPO_EVENTO_INDICACAO tipo " + 
				"			ON tipo.ID_TIPO_EVENTO_INDICACAO = ei.ID_TIPO_EVENTO_INDICACAO " + 
				"		JOIN PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO_ANO anoEvento " + 
				"			ON anoEvento.ID_EVENTO_INDICACAO = ei.ID_EVENTO_INDICACAO " + 
				"		LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO_SUBTP_PROD subtpEvento " + 
				"			ON subtpEvento.ID_EVENTO_INDICACAO = ei.ID_EVENTO_INDICACAO "+
				"	  WHERE ei.ID_TIPO_EVENTO_INDICACAO = :tipoEventoId " +
				"    ORDER BY ei.NM_EVENTO_INDICACAO ASC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("tipoEventoId", tipoEventoId);
		
		List<EventoIndicacaoDestaque> resultado = new ArrayList<EventoIndicacaoDestaque>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista) {
			int i = 0;
			
			EventoIndicacaoDestaque evento = new EventoIndicacaoDestaque();
			evento.setId(ParserUtil.parseLong(obj[i++]));
			evento.setNome(ParserUtil.parseString(obj[i++]));
			evento.setInicioIndicacao(ParserUtil.parseDate(obj[i++]));
			evento.setFimIndicacao(ParserUtil.parseDate(obj[i++]));
			
			evento.setTipoEvento(new TipoEventoIndicacaoDestaque());
			evento.getTipoEvento().setId(ParserUtil.parseLong(obj[i++]));
			evento.getTipoEvento().setNome(parseString(obj[i++]));
			
			EventoIndicacaoAno ano = new EventoIndicacaoAno();
			ano.setEvento(evento);
			ano.setAnoBase(parseInteger(obj[i++]));
			
			EventoIndicacaoSubtipo subtipo = new EventoIndicacaoSubtipo();
			subtipo.setEvento(evento);
			subtipo.setTipoProducao(new TipoProducao(parseLong(obj[i++])));
			subtipo.setSubtipoProducao(new SubtipoProducao(parseLong(obj[i++])));
			
			if (resultado.contains(evento)) {
				resultado.get(resultado.indexOf(evento)).getAnos().add(ano);
				resultado.get(resultado.indexOf(evento)).getSubtipos().add(subtipo);
			} else {
				evento.setAnos(new ArrayList<EventoIndicacaoAno>());
				evento.getAnos().add(ano);
				
				evento.setSubtipos(new ArrayList<EventoIndicacaoSubtipo>());
				evento.getSubtipos().add(subtipo);
				resultado.add(evento);
			}
		}
		
		return resultado;
	}
	
	public List<EventoIndicacaoDestaque> findByIdEvento(long eventoId){
		
		String sql = "SELECT ei.ID_EVENTO_INDICACAO, ei.NM_EVENTO_INDICACAO, " + 
				"	   		 ei.DT_INICIO_INDICACAO, ei.DT_FIM_INDICACAO, " + 
				"	   		 tipo.ID_TIPO_EVENTO_INDICACAO, tipo.NM_TIPO_EVENTO_INDICACAO, " + 
				"	   		 anoEvento.AN_BASE, subtpEvento.ID_TP_PRODUCAO, " + 
				"	   		 subtpEvento.ID_TP_SUBTP_PRODUCAO " + 
				"	  FROM PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO ei " + 
				"		JOIN PPG_CLASSIFICACAO_PRODUCAO.TIPO_EVENTO_INDICACAO tipo " + 
				"			ON tipo.ID_TIPO_EVENTO_INDICACAO = ei.ID_TIPO_EVENTO_INDICACAO " + 
				"		JOIN PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO_ANO anoEvento " + 
				"			ON anoEvento.ID_EVENTO_INDICACAO = ei.ID_EVENTO_INDICACAO " + 
				"		LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO_SUBTP_PROD subtpEvento " + 
				"			ON subtpEvento.ID_EVENTO_INDICACAO = ei.ID_EVENTO_INDICACAO "+
				"	  WHERE ei.ID_EVENTO_INDICACAO =  :eventoId";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("eventoId", eventoId);
		
		List<EventoIndicacaoDestaque> resultado = new ArrayList<EventoIndicacaoDestaque>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista) {
			int i = 0;
			
			EventoIndicacaoDestaque evento = new EventoIndicacaoDestaque();
			evento.setId(ParserUtil.parseLong(obj[i++]));
			evento.setNome(ParserUtil.parseString(obj[i++]));
			evento.setInicioIndicacao(ParserUtil.parseDate(obj[i++]));
			evento.setFimIndicacao(ParserUtil.parseDate(obj[i++]));
			
			evento.setTipoEvento(new TipoEventoIndicacaoDestaque());
			evento.getTipoEvento().setId(ParserUtil.parseLong(obj[i++]));
			evento.getTipoEvento().setNome(parseString(obj[i++]));
			
			EventoIndicacaoAno ano = new EventoIndicacaoAno();
			ano.setEvento(evento);
			ano.setAnoBase(parseInteger(obj[i++]));
			
			EventoIndicacaoSubtipo subtipo = new EventoIndicacaoSubtipo();
			subtipo.setEvento(evento);
			subtipo.setTipoProducao(new TipoProducao(parseLong(obj[i++])));
			subtipo.setSubtipoProducao(new SubtipoProducao(parseLong(obj[i++])));
			
			if (resultado.contains(evento)) {
				resultado.get(resultado.indexOf(evento)).getAnos().add(ano);
				resultado.get(resultado.indexOf(evento)).getSubtipos().add(subtipo);
			} else {
				evento.setAnos(new ArrayList<EventoIndicacaoAno>());
				evento.getAnos().add(ano);
				
				evento.setSubtipos(new ArrayList<EventoIndicacaoSubtipo>());
				evento.getSubtipos().add(subtipo);
				resultado.add(evento);
			}
		}
		
		return resultado;
	}	
	
	public List<EventoIndicacaoDestaque> findVigenteByTipoEvento(long tipoEventoId){
		
		String sql = "	SELECT ei.ID_EVENTO_INDICACAO, ei.NM_EVENTO_INDICACAO, " + 
					 "   		 ei.DT_INICIO_INDICACAO, ei.DT_FIM_INDICACAO " + 
					 "  FROM PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO ei " + 
					 "	WHERE ei.ID_TIPO_EVENTO_INDICACAO = :tipoEventoId  " + 
					 "		AND (:hoje BETWEEN ei.DT_INICIO_INDICACAO AND ei.DT_FIM_INDICACAO )";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("tipoEventoId", tipoEventoId);
		q.setParameter("hoje", new Date(),TemporalType.DATE);
		
		List<EventoIndicacaoDestaque> resultado = new ArrayList<EventoIndicacaoDestaque>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista) {
			int i = 0;
			
			EventoIndicacaoDestaque evento = new EventoIndicacaoDestaque();
			evento.setId(ParserUtil.parseLong(obj[i++]));
			evento.setNome(ParserUtil.parseString(obj[i++]));
			evento.setInicioIndicacao(ParserUtil.parseDate(obj[i++]));
			evento.setFimIndicacao(ParserUtil.parseDate(obj[i++]));
			
			resultado.add(evento);
		}
		
		return resultado;
	}
	
	public List<EventoIndicacaoDestaque> findAnteriorByTipoEvento(long tipoEventoId){
		
		String sql = "	SELECT ei.ID_EVENTO_INDICACAO, ei.NM_EVENTO_INDICACAO, " + 
					 "   		 ei.DT_INICIO_INDICACAO, ei.DT_FIM_INDICACAO " + 
					 "  FROM PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO ei " + 
					 "	WHERE ei.ID_TIPO_EVENTO_INDICACAO = :tipoEventoId  " + 
					 "		AND ei.DT_FIM_INDICACAO < :hoje ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("tipoEventoId", tipoEventoId);
		q.setParameter("hoje", new Date(),TemporalType.DATE);
		
		List<EventoIndicacaoDestaque> resultado = new ArrayList<EventoIndicacaoDestaque>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista) {
			int i = 0;
			
			EventoIndicacaoDestaque evento = new EventoIndicacaoDestaque();
			evento.setId(ParserUtil.parseLong(obj[i++]));
			evento.setNome(ParserUtil.parseString(obj[i++]));
			evento.setInicioIndicacao(ParserUtil.parseDate(obj[i++]));
			evento.setFimIndicacao(ParserUtil.parseDate(obj[i++]));
			
			resultado.add(evento);
		}
		
		return resultado;
	}
	
	public List<EventoIndicacaoAno> findEventoIndicacaoAnoByEventoIndicacaoId(long eventoIndicacaoId){
		
		String sql = "SELECT anoEvento.ID_EVENTO_INDICACAO, anoEvento.AN_BASE " + 
				"	  FROM PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO_ANO anoEvento " + 
				"	  WHERE anoEvento.ID_EVENTO_INDICACAO = :eventoIndicacaoId ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("eventoIndicacaoId", eventoIndicacaoId);
		
		List<EventoIndicacaoAno> resultado = new ArrayList<EventoIndicacaoAno>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista) {
			int i = 0;
			
			EventoIndicacaoAno eventoAno = new EventoIndicacaoAno();
			eventoAno.setEvento(new EventoIndicacaoDestaque());
			eventoAno.getEvento().setId(parseLong(obj[i++]));
			eventoAno.setAnoBase(parseInteger(obj[i++]));
			
			resultado.add(eventoAno);
		}
		
		return resultado;
	}
	
	public List<EventoIndicacaoSubtipo> findEventoIndicacaoSubtipoByEventoIndicacaoId(long eventoIndicacaoId){
		
		String sql = "SELECT subtpEvento.ID_EVENTO_INDICACAO, subtpEvento.ID_TP_PRODUCAO, " + 
				"			 subtpEvento.ID_TP_SUBTP_PRODUCAO " + 
				"	  FROM PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO_SUBTP_PROD subtpEvento " + 
				"	  WHERE subtpEvento.ID_EVENTO_INDICACAO = :eventoIndicacaoId ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("eventoIndicacaoId", eventoIndicacaoId);
		
		List<EventoIndicacaoSubtipo> resultado = new ArrayList<EventoIndicacaoSubtipo>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista) {
			int i = 0;
			
			EventoIndicacaoSubtipo eventoSubtipo = new EventoIndicacaoSubtipo();
			eventoSubtipo.setEvento(new EventoIndicacaoDestaque());
			eventoSubtipo.getEvento().setId(parseLong(obj[i++]));
			eventoSubtipo.setTipoProducao(new TipoProducao(parseLong(obj[i++])));
			eventoSubtipo.setSubtipoProducao(new SubtipoProducao(parseLong(obj[i++])));
			
			resultado.add(eventoSubtipo);
		}
		
		return resultado;
	}
	
	@TransactionAttribute(TransactionAttributeType.MANDATORY)
	public void persistAno(List<EventoIndicacaoAno> eventoAnos) throws DAOException {
		
		if (ValidatorUtil.isNotEmpty(eventoAnos)) {
			for (EventoIndicacaoAno ano :eventoAnos) {
				setaInfoUsuario(ano);
				getSession().saveOrUpdate(ano);
			}
			getSession().flush();
		}
	}
	
	@TransactionAttribute(TransactionAttributeType.MANDATORY)
	public void persistSubtipo(List<EventoIndicacaoSubtipo> eventoSubtipos) throws DAOException {
		if (ValidatorUtil.isNotEmpty(eventoSubtipos)) {
			for (EventoIndicacaoSubtipo subtipo :eventoSubtipos) {
				setaInfoUsuario(subtipo);
				getSession().saveOrUpdate(subtipo);
			}
			getSession().flush();
		}
	}
	
	@TransactionAttribute(TransactionAttributeType.MANDATORY)
	public void deleteAno(List<EventoIndicacaoAno> eventoAnos) throws DAOException {
		if (ValidatorUtil.isNotEmpty(eventoAnos)) {
			for (EventoIndicacaoAno ano :eventoAnos) {
				SQLQuery q = getSession().createSQLQuery(" DELETE PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO_ANO " 
						+  " WHERE ID_EVENTO_INDICACAO = :eventoId "
						+ "		AND AN_BASE = :anoBase ");
				q.setParameter("eventoId", ano.getEventoDestaqueId());
				q.setParameter("anoBase", ano.getAnoBase());
				q.executeUpdate();	
			}
		}
	}
	
	@TransactionAttribute(TransactionAttributeType.MANDATORY)
	public void deleteSubtipo(List<EventoIndicacaoSubtipo> eventoSubtipos) throws DAOException {
		if (ValidatorUtil.isNotEmpty(eventoSubtipos)) {
			for (EventoIndicacaoSubtipo subtipo : eventoSubtipos) {
				SQLQuery q = getSession().createSQLQuery(" DELETE  PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO_SUBTP_PROD " 
						+  " WHERE ID_EVENTO_INDICACAO = :eventoId "
						+ "		AND ID_TP_PRODUCAO = :tipoProducaoId "
						+ "		AND ID_TP_SUBTP_PRODUCAO = :subtipoProducaoId ");
				q.setParameter("eventoId", subtipo.getEventoDestaqueId());
				q.setParameter("tipoProducaoId", subtipo.getTipoProducaoId());
				q.setParameter("subtipoProducaoId", subtipo.getSubtipoProducaoId());
				q.executeUpdate();
			}
		}
	}
			
	public List<Long> findPeriodosByEvento(long idEvento){
		
		String sql = " SELECT distinct NR_PERIODO " + 
					 " FROM PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO_ANO " + 
					 " WHERE ID_EVENTO_INDICACAO = :idEvento " + 
					 " ORDER BY NR_PERIODO ASC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idEvento", idEvento);
		
		List<Object> lista = q.getResultList();
		List<Long> periodos = new ArrayList<>();
		
		for (Object obj : lista) {
			periodos.add(parseLong(obj));
		}
		
		return periodos;
	}
	
	public List<Integer> findAnosByEventoPeriodo(long idEvento, Long nrPeriodo){
		
		String sql = " SELECT distinct AN_BASE " + 
					 " FROM PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO_ANO " + 
					 " WHERE ID_EVENTO_INDICACAO = :idEvento " +
					 " AND NR_PERIODO = :nrPeriodo ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idEvento", idEvento);
		q.setParameter("nrPeriodo", nrPeriodo);
		
		List<Object> lista = q.getResultList();
		List<Integer> anos = new ArrayList<>();
		
		for (Object obj : lista) {
			anos.add(parseInteger(obj));
		}
		
		return anos;
	}
	
	public List<EventoIndicacaoDestaque> findEventosSemDataExpirada(List<AreaAvaliacao> areas) {
        String sql = " SELECT DISTINCT (evento.ID_EVENTO_INDICACAO) as idEvento, evento.NM_EVENTO_INDICACAO as nmEvento" +
                " FROM ppg_classificacao_producao.ficha_destaque_area fichaarea " +
                " JOIN ppg_classificacao_producao.ficha_avaliacao_destaque ficha ON fichaarea.id_ficha_destaque = ficha.id_ficha_avaliacao_destaque " +
                " JOIN ppg_classificacao_producao.evento_indicacao         evento ON ficha.id_evento_indicacao = evento.id_evento_indicacao  " +
                " JOIN ppg_classificacao_producao.agenda_avaliacao_destaque agenda on evento.id_evento_indicacao = agenda.id_evento_indicacao " +
                "  AND fichaarea.id_area_avaliacao = agenda.id_area_avaliacao " +
                " WHERE agenda.dt_inicio  <= :dataAtual and agenda.dt_fim  >= :dataAtual";
        
        if(ValidatorUtil.isNotEmpty(areas))
        	sql += " AND " + SQLUtil.gerarStringIn("agenda.id_area_avaliacao", areas);
        		
        sql += "ORDER BY evento.NM_EVENTO_INDICACAO ASC";
        
        Query q = getEntityManager().createNativeQuery(sql);
        q.setParameter("dataAtual", new Date());
        
        List<Object[]> lista = q.getResultList();
        List<EventoIndicacaoDestaque> eventos = new ArrayList<>();

        for (Object[] obj : lista) {
            EventoIndicacaoDestaque evento = new EventoIndicacaoDestaque(parseLong(obj[0]));
            evento.setNome(parseString(obj[1]));
            eventos.add(evento);
        }
        return eventos;
    }

	
	public List<EventoIndicacaoDestaque> findEventosDestaquesSemFichaAtiva(){
		
		String sql = " SELECT evento.ID_EVENTO_INDICACAO, evento.NM_EVENTO_INDICACAO, evento.ID_TIPO_EVENTO_INDICACAO " + 
					 " FROM PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO evento " + 
					 " WHERE NOT EXISTS ( " + 
					 " 		SELECT 1 " + 
					 "  	FROM PPG_CLASSIFICACAO_PRODUCAO.FICHA_AVALIACAO_DESTAQUE ficha " + 
					 "  	WHERE ficha.ID_EVENTO_INDICACAO = evento.ID_EVENTO_INDICACAO " + 
					 "  	AND ficha.IN_ATIVO = 1 " + 
					 " ) " +
					 " ORDER BY evento.NM_EVENTO_INDICACAO ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		List<Object[]> lista = q.getResultList();
		List<EventoIndicacaoDestaque> eventos = new ArrayList<EventoIndicacaoDestaque>();
		
		for (Object[] obj : lista) {
			int i = 0;
			
			EventoIndicacaoDestaque evento = new EventoIndicacaoDestaque(parseLong(obj[i++]));
			evento.setNome(parseString(obj[i++]));
			evento.setTipoEvento(new TipoEventoIndicacaoDestaque(parseLong(obj[i++])));
			
			eventos.add(evento);
		}
		
		return eventos;
	}

	private List<EventoIndicacaoDestaque> findEventosComFichaValidada(String whereClause) {
        String sql = " SELECT DISTINCT (evento.ID_EVENTO_INDICACAO) as idEvento, evento.NM_EVENTO_INDICACAO as nmEvento" +
                " FROM PPG_CLASSIFICACAO_PRODUCAO.FICHA_DESTAQUE_AREA fichaArea " +
                " JOIN PPG_CLASSIFICACAO_PRODUCAO.FICHA_AVALIACAO_DESTAQUE ficha ON fichaArea.ID_FICHA_DESTAQUE = ficha.ID_FICHA_AVALIACAO_DESTAQUE " +
                " JOIN PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO evento ON ficha.ID_EVENTO_INDICACAO = evento.ID_EVENTO_INDICACAO " +
                whereClause;

        sql += "ORDER BY evento.NM_EVENTO_INDICACAO ASC";
        
        Query q = getEntityManager().createNativeQuery(sql);
        List<Object[]> lista = q.getResultList();
        List<EventoIndicacaoDestaque> eventos = new ArrayList<EventoIndicacaoDestaque>();

        for (Object[] obj : lista) {
            EventoIndicacaoDestaque evento = new EventoIndicacaoDestaque(parseLong(obj[0]));
            evento.setNome(parseString(obj[1]));
            eventos.add(evento);
        }
        return eventos;
    }

	
	public List<EventoIndicacaoDestaque> findEventosComFichaValidadaByAreas(List<AreaAvaliacao> areas) {
		String whereClause = "";
		
		if(ValidatorUtil.isNotEmpty(areas))
			whereClause = " WHERE " + SQLUtil.gerarStringIn("fichaArea.ID_AREA_AVALIACAO", areas);
		
	    return findEventosComFichaValidada(whereClause);
	}

	public List<EventoIndicacaoDestaque> findAllEventosComFichaValidada() {
	    return findEventosComFichaValidada("");
    }
	
}
