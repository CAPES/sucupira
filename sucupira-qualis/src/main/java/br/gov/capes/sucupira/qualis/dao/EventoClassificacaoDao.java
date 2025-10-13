package br.gov.capes.sucupira.qualis.dao;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.FaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.TipoSituacaoFaseEventoArea;

/**
 * Responsável realizar as consultas que diz respeito aos eventos de classificação.
 *
 * @author Thalisson Muriel
 *
 */
public class EventoClassificacaoDao extends GenericDao{
	
	/**
	 * Verifica se já existe um evento de classificação cadastrado.
	 * 
	 * @param idEvento
	 * @param nome
	 * @param idTipoProducao
	 * @return
	 */
	public boolean existeEventoClassificacao(long idEvento, String nome, long idTipoProducao){
		try {
			String hql = "SELECT COUNT(evento.id) " +
					"FROM EventoClassificacao evento " +
					"WHERE UPPER(evento.nome) = :nome " +
					"AND evento.tipoProducao.id = :idTipoProducao ";
			
			if(idEvento > 0)
				hql += "AND evento.id != :idEvento ";
			
			Query q = getEntityManager().createQuery(hql);
			
			q.setParameter("nome", nome.toUpperCase());
			q.setParameter("idTipoProducao", idTipoProducao);
			
			if(idEvento > 0)
				q.setParameter("idEvento", idEvento);
			
			Long eventos = (Long)q.getSingleResult();
			
			return eventos > 0;
		} catch (NoResultException e) {
			return false;
		}
	}
	
	/**
	 * Verifica se um determinado período está contido no período de um determinado evento de classificação.
	 * 
	 * @param idEvento
	 * @param dataInicial
	 * @param dataFinal
	 * @return
	 */
	public boolean existePeriodoContido(long idEvento, Date dataInicial, Date dataFinal){
		try {
			String hql = "SELECT COUNT(evento.id) " +
					"FROM EventoClassificacao evento " +
					"WHERE evento.id = :idEvento " +
					"AND (evento.dataInicial <= :dataInicial AND :dataInicial <= evento.dataFinal) " +
					"AND (evento.dataInicial <= :dataFinal AND :dataFinal <= evento.dataFinal) ";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idEvento", idEvento);
			q.setParameter("dataInicial", dataInicial, TemporalType.DATE);
			q.setParameter("dataFinal", dataFinal, TemporalType.DATE);
			
			Long eventos = (Long)q.getSingleResult();
			
			return eventos > 0;
		} catch (NoResultException e) {
			return false;
		}
	}
	
	/**
	 * ESSE MÉTODO É UTILIZADO PARA RESOLVER UM PROBLEMA NA PAGINAÇÃO DE EVENTOS DE CLASSIFICAÇÃO. 
	 * Ele retorna os ids dos eventos e gera a paginação da listagem de eventos de classificação.
	 * 
	 * @param nome
	 * @param idTipoProducao
	 * @param idArea
	 * @param paginacao
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public List<Long> findIdsEventosClassificacao(String nome, Long idTipoProducao, Long idArea, PaginacaoListagem paginacao){
		boolean whereNome = (nome != null && !nome.isEmpty() ? true : false);
		boolean whereTipoProducao = (idTipoProducao != null && idTipoProducao > 0 ? true : false);
		boolean whereArea = (idArea != null && idArea > 0 ? true : false);
		
		String select = " SELECT DISTINCT(evento.id) ";				
		String from = 	" FROM EventoClassificacao evento " +
				 		"	 JOIN evento.fasesEventoArea faseEventoArea " +
				 		"	 JOIN faseEventoArea.area area " +
				 		"	 JOIN evento.tipoProducao tipoProducao " +
				 		" WHERE 1=1 ";
		
		if(whereNome)
			from += "AND UPPER(evento.nome) LIKE :nome ";
		
		if(whereTipoProducao)
			from += "AND tipoProducao.id = :idTipoProducao ";
		
		if(whereArea)
			from += "AND area.id = :idArea ";
		
		Query q = getEntityManager().createQuery(select + from);
		
		if(whereNome)
			q.setParameter("nome", "%"+nome.toUpperCase().trim()+"%");
		
		if(whereTipoProducao)
			q.setParameter("idTipoProducao", idTipoProducao);
		
		if(whereArea)
			q.setParameter("idArea", idArea);
		
		if(paginacao != null){
			
			Query count = getEntityManager().createQuery(" SELECT COUNT(DISTINCT evento.id) " + from);
			
			if(whereNome)
				count.setParameter("nome", "%"+nome.toUpperCase().trim()+"%");
			
			if(whereTipoProducao)
				count.setParameter("idTipoProducao", idTipoProducao);
			
			if(whereArea)
				count.setParameter("idArea", idArea);
			
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
				
		return  q.getResultList();		
	}
	
	
	/**
	 * Responsável por realizar uma consulta geral de eventos de classificação.
	 * 
	 * @param nome
	 * @param idTipoProducao
	 * @param idArea
	 * @param paginacao
	 * @return
	 */
	public List<EventoClassificacao> findGeral(String nome, Long idTipoProducao, Long idArea, PaginacaoListagem paginacao){
		boolean whereNome = (nome != null && !nome.isEmpty() ? true : false);
		boolean whereTipoProducao = (idTipoProducao != null && idTipoProducao > 0 ? true : false);
		boolean whereArea = (idArea != null && idArea > 0 ? true : false);
		
		List<Long> idsEventos = findIdsEventosClassificacao(nome, idTipoProducao, idArea, paginacao);
				
		String hql = "SELECT evento.id, evento.nome, evento.dataFinal, tipoProducao.id, " +
					 "tipoProducao.nome, faseEventoArea.id, area.id, area.nome " +
					 "FROM EventoClassificacao evento " +
					 "JOIN evento.fasesEventoArea faseEventoArea " +
					 "JOIN faseEventoArea.area area " +
					 "JOIN evento.tipoProducao tipoProducao " +
					 "WHERE 1=1 ";
					
		if(ValidatorUtil.isNotEmpty(idsEventos))
			hql += " AND " + SQLUtil.gerarStringIn("evento.id", idsEventos);
		
		if(whereNome)
			hql += " AND UPPER(evento.nome) LIKE :nome ";
		
		if(whereTipoProducao)
			hql += " AND tipoProducao.id = :idTipoProducao ";
		
		if(whereArea)
			hql += " AND area.id = :idArea ";
		
		hql += " ORDER BY evento.nome, area.nome ";
		
		Query q = getEntityManager().createQuery(hql);
		
		if(whereNome)
			q.setParameter("nome", "%"+nome.toUpperCase().trim()+"%");
		
		if(whereTipoProducao)
			q.setParameter("idTipoProducao", idTipoProducao);
		
		if(whereArea)
			q.setParameter("idArea", idArea);
				
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<EventoClassificacao> eventos = new ArrayList<EventoClassificacao>();
		
		for(Object[] obj: lista){
			int i = 0;
			
			EventoClassificacao evento = new EventoClassificacao();
			evento.inicializaDados();
			evento.setId((Long)obj[i++]);
			evento.setNome((String)obj[i++]);
			evento.setDataFinal(parseDate(obj[i++]));
			
			evento.getTipoProducao().setId((Long)obj[i++]);
			evento.getTipoProducao().setNome((String)obj[i++]);
			
			FaseEventoArea faseEventoFase = new FaseEventoArea();
			faseEventoFase.inicializaDados();
			faseEventoFase.setId((Long)obj[i++]);
			faseEventoFase.getArea().setId((Long)obj[i++]);
			faseEventoFase.getArea().setNome((String)obj[i++]);
			
			if(!eventos.contains(evento)){
				evento.setFasesEventoArea(new ArrayList<FaseEventoArea>());
				eventos.add(evento);
			}
			
			eventos.get(eventos.indexOf(evento)).getFasesEventoArea().add(faseEventoFase);
		}
		
		return eventos;
	}
	
	/**
	 * Responsável por recuperar os eventos de classificação.
	 * 
	 * @param eventosAtivos
	 * @return
	 */
	private List<EventoClassificacao> findEventosClassificacao(Boolean eventosAtivos, Long idTipoProducao){
		boolean whereTipoProducao = idTipoProducao != null && idTipoProducao > 0;
		
		String hql = "SELECT DISTINCT evento.id_evento_classificacao, evento.nm_evento_classificacao " +
				"FROM ppg_qualis.evento_classificacao evento " +
				"WHERE 1 = 1 ";
		
		if(eventosAtivos != null){
			if(eventosAtivos)
				hql += "AND evento.dt_fim_evento_classificacao >= :dataAtual ";
			else
				hql += "AND evento.dt_fim_evento_classificacao < :dataAtual ";
		}
		
		if(whereTipoProducao)
			hql += "AND evento.id_tp_producao = :idTipoProducao ";
		
		hql += "ORDER BY evento.nm_evento_classificacao";
		
		Query q = getEntityManager().createNativeQuery(hql);
		
		if(eventosAtivos != null)
			q.setParameter("dataAtual", CalendarUtil.descartarHoras(new Date()));
		
		if(whereTipoProducao)
			q.setParameter("idTipoProducao", idTipoProducao);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<EventoClassificacao> eventos = new ArrayList<EventoClassificacao>();
		
		for(Object[] obj: lista){
			int i = 0;
			
			EventoClassificacao evento = new EventoClassificacao();
			evento.inicializaDados();
			evento.setId(parseLong(obj[i++]));
			evento.setNome(parseString(obj[i++]));
			
			if(!eventos.contains(evento))
				eventos.add(evento);
		}
		
		return eventos;
	}
	
	/**
	 * Responsável por recuperar todos os eventos de classificação existentes.
	 * 
	 * @return
	 */
	public List<EventoClassificacao> findAllEventosClassificacao(){
		return findEventosClassificacao(null, null);
	}
	
	/**
	 * Responsável por recuperar todos os eventos de classificação existentes de acordo com o tipo de produção.
	 * 
	 * @return
	 */
	public List<EventoClassificacao> findAllEventosClassificacaoByTipoProducao(long idTipoProducao){
		return findEventosClassificacao(null, idTipoProducao);
	}
	
	/**
	 * Responsável por recuperar apenas os eventos de classificação vigentes.
	 * 
	 * @return
	 */
	public List<EventoClassificacao> findEventosClassificacaoAtivos(){
		return findEventosClassificacao(true, null);
	}
	
	/**
	 * Responsável por recuperar apenas os eventos de classificação vigentes de acordo com o tipo de produção.
	 * 
	 * @param idTipoProducao
	 * @return
	 */
	public List<EventoClassificacao> findEventosClassificacaoAtivosByTipoProducao(long idTipoProducao){
		return findEventosClassificacao(true, idTipoProducao);
	}
	
	/**
	 * Responsável por recuperar apenas os eventos de classificação inativos.
	 * 
	 * @return
	 */
	public List<EventoClassificacao> findEventosClassificacaoInativos(){
		return findEventosClassificacao(false, null);
	}
	
	/**
	 * Responsável por recuperar apenas os eventos de classificação inativos de acordo com o tipo de produção.
	 * 
	 * @param idTipoProducao
	 * @return
	 */
	public List<EventoClassificacao> findEventosClassificacaoInativosByTipoProducao(long idTipoProducao){
		return findEventosClassificacao(false, idTipoProducao);
	}
	
	/**
	 * Verifica se existe alguma clientela associada ao evento de classificação.
	 * 
	 * @param idEvento
	 * @return
	 */
	public boolean existeClientelaAssociada(long idEvento){
		try {
			String hql = "SELECT COUNT(clientela.id) " +
					"FROM ClientelaQualis clientela " +
					"WHERE clientela.evento.id = :idEvento";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idEvento", idEvento);
			
			Long clientelas = (Long)q.getSingleResult();
			
			return clientelas > 0;
		} catch (NoResultException e) {
			return false;
		}
	}
	
	/**
	 * Responsável por recuperar os eventos de classificação de acordo com uma área de avaliação.
	 * 
	 * @param idArea
	 * @param idTipoProducao
	 * @return
	 */
	public List<EventoClassificacao> findByAreaTipoProducao(long idArea, long idTipoProducao){
		String sql = "SELECT DISTINCT e.id_evento_classificacao, e.nm_evento_classificacao " +
				"FROM ppg_qualis.clientela_qualis c " +
				"JOIN ppg_qualis.comissao_clientela_qualis comissao " +
				"	ON c.id_clientela_qualis = comissao.id_clientela_qualis " +
				"JOIN ppg_qualis.fase_evento_area f " +
				"  ON c.id_area_avaliacao = f.id_area_avaliacao " +
				"    AND c.id_evento_classificacao = f.id_evento_classificacao ";
				
				if(idTipoProducao == TipoProducao.BIBLIOGRAFICA)
					sql += " JOIN ppg_qualis.acesso_veiculo_publicacao acesso 	ON f.id_fase_evento_area = acesso.id_evento_area_avaliacao ";
				else if(idTipoProducao == TipoProducao.ARTISTICA)
					sql += " JOIN PPG_QUALIS.ACESSO_PRODUCAO_INTELECTUAL acesso ON f.id_fase_evento_area = acesso.ID_FASE_EVENTO_AREA ";
								
				sql +=  " JOIN ppg_qualis.evento_classificacao e " +
				"  ON f.id_evento_classificacao = e.id_evento_classificacao " +
				"WHERE f.id_area_avaliacao = :idArea " +
				"AND TRUNC(e.dt_fim_evento_classificacao)  >= :dataAtual " +
				"AND e.id_tp_producao = :idTipoProducao " +
				"AND acesso.in_acesso_coordenador = :possuiAcesso " +
				"ORDER BY e.nm_evento_classificacao";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idArea", idArea);
		q.setParameter("idTipoProducao", idTipoProducao);
		q.setParameter("dataAtual", CalendarUtil.descartarHoras(new Date()));
		q.setParameter("possuiAcesso", Boolean.TRUE);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<EventoClassificacao> eventos = new ArrayList<EventoClassificacao>();
		
		for(Object[] obj: lista){
			int i = 0;
			
			EventoClassificacao evento = new EventoClassificacao();
			evento.inicializaDados();
			evento.setId(parseLong(obj[i++]));
			evento.setNome(parseString(obj[i++]));
			
			if(!eventos.contains(evento))
				eventos.add(evento);
		}
		
		return eventos;
	}
	
	
	/**
	 * Responsável por recuperar os eventos de classificação de acordo com uma área de avaliação.
	 * 
	 * @param idArea
	 * @return
	 */
	public List<EventoClassificacao> findByAreaTipo(long idArea, long idTipoProducao){
		String hql = "SELECT DISTINCT evento.id, evento.nome " +
				"FROM FaseEventoArea fase " +
				"WHERE fase.area.id = :idArea " +
				"AND EXTRACT(YEAR FROM evento.dataFinal) >= :anoAtual " +
				"AND evento.tipoProducao.id = :idTipoProducao " +
				"ORDER BY evento.nome";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idArea", idArea);
		q.setParameter("anoAtual", CalendarUtil.getAnoAtual());
		q.setParameter("idTipoProducao", idTipoProducao);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<EventoClassificacao> eventos = new ArrayList<EventoClassificacao>();
		
		for(Object[] obj: lista){
			int i = 0;
			
			EventoClassificacao evento = new EventoClassificacao();
			evento.inicializaDados();
			evento.setId((Long)obj[i++]);
			evento.setNome((String)obj[i++]);
			
			if(!eventos.contains(evento))
				eventos.add(evento);
		}
		
		return eventos;
	}
	
	/**
	 * Responsável por recuperar os eventos onde um consultor esteja envolvido.
	 * 
	 * @param idPessoa
	 * @param idsArea
	 * @return
	 */
	public List<EventoClassificacao> findByConsultorAreas(long idPessoa, long idTipoProducao, Collection<Long> idsArea){
		String sql = "SELECT DISTINCT evento.id_evento_classificacao, evento.nm_evento_classificacao " +
				"FROM ppg_qualis.comissao_clientela_qualis consultor " +
				"JOIN ppg_qualis.clientela_qualis clientela " +
				"	ON consultor.id_clientela_qualis = clientela.id_clientela_qualis " +
				"JOIN ppg_qualis.evento_classificacao evento " +
				"	ON clientela.id_evento_classificacao = evento.id_evento_classificacao " +
				"JOIN ppg_qualis.fase_evento_area faseEventoArea " +
				"	ON evento.id_evento_classificacao = faseEventoArea.id_evento_classificacao " +
				"JOIN corporativo.relacionamento_pessoa relPessoa " +
				"	ON consultor.id_relacionamento = relPessoa.id_relacionamento " +
				"JOIN corporativo.papel_pessoa papel " +
				"	ON relPessoa.id_sub_papel = papel.id_papel_pessoa " +
				"JOIN corporativo.pessoa pessoa " +
				"	ON papel.id_pessoa = pessoa.id_pessoa " +
				"WHERE consultor.in_clientela = :possuiAcesso " +
				"AND consultor.in_acesso = :possuiAcesso " +
				"AND pessoa.id_pessoa = :idPessoa " +
				"AND evento.id_tp_producao = :idTipoProducao " +
				"AND (clientela.dh_inicio_clientela >= :dataAtual OR :dataAtual <= clientela.dh_fim_clientela) " +
				"AND " + SQLUtil.gerarStringIn("faseEventoArea.id_area_avaliacao", idsArea) + 
				"ORDER BY evento.nm_evento_classificacao ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("possuiAcesso", Boolean.TRUE);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idTipoProducao", idTipoProducao);
		q.setParameter("dataAtual", new Date(), TemporalType.DATE);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<EventoClassificacao> eventos = new ArrayList<EventoClassificacao>();
		
		for(Object[] obj: lista){
			int i = 0;
			
			EventoClassificacao evento = new EventoClassificacao();
			evento.inicializaDados();
			evento.setId(parseLong(obj[i++]));
			evento.setNome(parseString(obj[i++]));
			
			if(!eventos.contains(evento))
				eventos.add(evento);
		}
		
		return eventos;
	}
	
	/**
	 * 
	 * @param idEvento
	 * @param idPessoa
	 * @param idsArea
	 * @return
	 */
	public List<AreaAvaliacao> findAreasByEventoConsultorAreas(long idEvento, long idPessoa, Collection<Long> idsArea){
		String sql = "SELECT DISTINCT area.id_area_avaliacao, area.nm_area_avaliacao " +
				"FROM ppg_qualis.comissao_clientela_qualis consultor " +
				"JOIN ppg_qualis.clientela_qualis clientela " +
				"	ON consultor.id_clientela_qualis = clientela.id_clientela_qualis " +
				"JOIN ppg_qualis.evento_classificacao evento " +
				"	ON clientela.id_evento_classificacao = evento.id_evento_classificacao " +
				"JOIN ppg_qualis.fase_evento_area faseEventoArea " +
				"	ON evento.id_evento_classificacao = faseEventoArea.id_evento_classificacao " +
				"JOIN corporativo.area_avaliacao area " +
				"	ON faseEventoArea.id_area_avaliacao = area.id_area_avaliacao " +
				"JOIN corporativo.relacionamento_pessoa relPessoa " +
				"	ON consultor.id_relacionamento = relPessoa.id_relacionamento " +
				"JOIN corporativo.papel_pessoa papel " +
				"	ON relPessoa.id_sub_papel = papel.id_papel_pessoa " +
				"JOIN corporativo.pessoa pessoa " +
				"	ON papel.id_pessoa = pessoa.id_pessoa " +
				"WHERE consultor.in_clientela = :possuiAcesso " +
				"AND consultor.in_acesso = :possuiAcesso " +
				"AND pessoa.id_pessoa = :idPessoa " +
				"AND evento.id_evento_classificacao = :idEvento " +
				"AND (clientela.dh_inicio_clientela >= :dataAtual OR :dataAtual <= clientela.dh_fim_clientela) " +
				"AND " + SQLUtil.gerarStringIn("faseEventoArea.id_area_avaliacao", idsArea) +
				"ORDER BY area.nm_area_avaliacao";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("possuiAcesso", Boolean.TRUE);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idEvento", idEvento);
		q.setParameter("dataAtual", new Date(), TemporalType.DATE);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<AreaAvaliacao> areas = new ArrayList<AreaAvaliacao>();
		
		for(Object[] obj: lista){
			int i = 0;
			
			AreaAvaliacao area = new AreaAvaliacao();
			area.setId(parseLong(obj[i++]));
			area.setNome(parseString(obj[i++]));
			
			if(!areas.contains(area))
				areas.add(area);
		}
		
		return areas;
	}
	
	/**
	 * 
	 * 
	 * @param idEvento
	 * @param idSubtipo
	 * @param idPessoa
	 * @param idsArea
	 * @return
	 */
	public List<AreaAvaliacao> findAreasQualisArtisticoByEventoConsultorAreas(long idEvento, long idSubtipo, long idPessoa, Collection<Long> idsArea){
		String sql = "SELECT DISTINCT area.id_area_avaliacao, area.nm_area_avaliacao " +
				"FROM ppg_qualis.consultor_subtipo_producao consultorSubtipo " +
				"JOIN ppg_qualis.comissao_clientela_qualis consultor " +
				"	ON consultor.id_comissao_clientela_qualis = consultorSubtipo.id_comissao_clientela_qualis " +
				"JOIN ppg_qualis.clientela_qualis clientela " +
				"	ON consultor.id_clientela_qualis = clientela.id_clientela_qualis " +
				"JOIN ppg_qualis.evento_classificacao evento " +
				"	ON clientela.id_evento_classificacao = evento.id_evento_classificacao " +
				"JOIN ppg_qualis.fase_evento_area faseEventoArea " +
				"	ON evento.id_evento_classificacao = faseEventoArea.id_evento_classificacao " +
				"JOIN corporativo.area_avaliacao area " +
				"	ON faseEventoArea.id_area_avaliacao = area.id_area_avaliacao " +
				"JOIN corporativo.relacionamento_pessoa relPessoa " +
				"	ON consultor.id_relacionamento = relPessoa.id_relacionamento " +
				"JOIN corporativo.papel_pessoa papel " +
				"	ON relPessoa.id_sub_papel = papel.id_papel_pessoa " +
				"JOIN corporativo.pessoa pessoa " +
				"	ON papel.id_pessoa = pessoa.id_pessoa " +
				"WHERE consultor.in_acesso = :possuiAcesso " +
				"AND pessoa.id_pessoa = :idPessoa " +
				"AND consultorSubtipo.id_tp_subtp_producao = :idSubtipo " +
				"AND evento.id_evento_classificacao = :idEvento " +
				"AND (clientela.dh_inicio_clientela >= :dataAtual OR :dataAtual <= clientela.dh_fim_clientela) " +
				"AND " + SQLUtil.gerarStringIn("faseEventoArea.id_area_avaliacao", idsArea);
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("possuiAcesso", Boolean.TRUE);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idSubtipo", idSubtipo);
		q.setParameter("idEvento", idEvento);
		q.setParameter("dataAtual", new Date(), TemporalType.DATE);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<AreaAvaliacao> areas = new ArrayList<AreaAvaliacao>();
		
		for(Object[] obj: lista){
			int i = 0;
			
			AreaAvaliacao area = new AreaAvaliacao();
			area.setId(parseLong(obj[i++]));
			area.setNome(parseString(obj[i++]));
			
			if(!areas.contains(area))
				areas.add(area);
		}
		
		return areas;
	}
	
	/**
	 * Responsável por recuperar todos os eventos de classificação no portal público.
	 * 
	 * @param idTipoProducao
	 * @return
	 */
	public List<EventoClassificacao> findEventosPublico(Long idTipoProducao){
		String sql = "SELECT DISTINCT e.id_evento_classificacao, e.nm_evento_classificacao " +
			"FROM ppg_qualis.evento_classificacao e " +
			"JOIN ppg_qualis.fase_evento_area f " +
			"  ON e.id_evento_classificacao = f.id_evento_classificacao " +
			"JOIN ppg_qualis.situacao_fase_evento_area s " +
			"  ON f.id_situacao_fase_evento_area = s.id_situacao_fase_evento_area " +
			"WHERE s.id_tp_sit_fase_evento_area IN (:concluido,:publicado,:arquivado) " +
			"AND e.id_tp_producao = :idTipoProducao " +
			"AND e.in_visivel_publico = :visivel " +
			"ORDER BY e.nm_evento_classificacao";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idTipoProducao", idTipoProducao);
		q.setParameter("visivel", Boolean.TRUE);
		q.setParameter("concluido", TipoSituacaoFaseEventoArea.CONCLUIDO);
		q.setParameter("publicado", TipoSituacaoFaseEventoArea.PUBLICADO);
		q.setParameter("arquivado", TipoSituacaoFaseEventoArea.ARQUIVADO);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<EventoClassificacao> eventos = new ArrayList<EventoClassificacao>();
		
		for(Object[] obj: lista){
			int i = 0;
			
			EventoClassificacao evento = new EventoClassificacao();
			evento.setId(parseLong(obj[i++]));
			evento.setNome(parseString(obj[i++]));
			
			if(!eventos.contains(evento))
				eventos.add(evento);
		}
		
		return eventos;
	}
	
	/**
	 * Responsável por recuperar todos os eventos de classificação de periódicos no portal público.
	 * 
	 * @param idTipoProducao
	 * @return
	 */
	public List<EventoClassificacao> findEventosPublicoPeriodico(){
		return findEventosPublico(TipoProducao.BIBLIOGRAFICA);
	}
	
	/**
	 * Responsável por recuperar todos os eventos de classificação do artístico no portal público.
	 * 
	 * @param idTipoProducao
	 * @return
	 */
	public List<EventoClassificacao> findEventosPublicoArtistico(){
		return findEventosPublico(TipoProducao.ARTISTICA);
	}
	
}