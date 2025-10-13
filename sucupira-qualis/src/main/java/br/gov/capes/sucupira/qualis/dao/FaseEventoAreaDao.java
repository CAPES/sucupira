package br.gov.capes.sucupira.qualis.dao;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.qualis.dominio.FaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.SituacaoFaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.TipoSituacaoFaseEventoArea;
import br.gov.capes.sucupira.qualis.relatorio.DadosRelatorioFaseEvento;

/**
 * Responsável realizar as consultas que diz respeito das fases do eventos e áreas.
 *
 * @author Thalisson Muriel
 *
 */
public class FaseEventoAreaDao extends GenericDao{
	
	/**
	 * Recupera as fases de acordo com o evento.
	 * 
	 * @param idEvento
	 * @return
	 */
	public List<FaseEventoArea> findByEvento(long idEvento){
		String hql = " SELECT fase " +
				"FROM FaseEventoArea fase " +
				"WHERE fase.evento.id = :idEvento " +
				"ORDER BY fase.area.nome ASC";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idEvento", idEvento);
		
		@SuppressWarnings("unchecked")
		List<FaseEventoArea> fases = (List<FaseEventoArea>)q.getResultList();
		
		return fases;
	}
	
	/**
	 * Responsável por recuperar as áreas de avaliação associadas a um evento de classificação.
	 * 
	 * @param idEvento
	 * @return
	 */
	public List<AreaAvaliacao> findAreasByEvento(long idEvento){
		String sql = "SELECT a.id_area_avaliacao, a.nm_area_avaliacao " +
				"FROM ppg_qualis.fase_evento_area f " +
				"JOIN corporativo.area_avaliacao a " +
				"	ON f.id_area_avaliacao = a.id_area_avaliacao " +
				"WHERE f.id_evento_classificacao = :idEvento " +
				"ORDER BY a.nm_area_avaliacao ASC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idEvento", idEvento);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<AreaAvaliacao> areas = new ArrayList<AreaAvaliacao>();
		
		for(Object[] obj: lista){
			int i = 0;
			
			AreaAvaliacao area = new AreaAvaliacao();
			area.setId(parseLong(obj[i++]));
			area.setNome(parseString(obj[i++]));
			
			areas.add(area);
		}
		
		return areas;
	}
	
	/**
	 * Responsável por recuperar as áreas que já estão associadas a alguma clientela e em um evento.
	 * 
	 * @param idEvento
	 * @param idAreas
	 * @return
	 */
	public Map<AreaAvaliacao, Boolean> findAreasAssociadasClientela(long idEvento, List<Long> idAreas){
		String hql = " SELECT clientela.area " +
				"FROM ClientelaQualis clientela " +
				"WHERE clientela.evento.id = :idEvento " +
				"AND " + SQLUtil.gerarStringIn("clientela.area.id", idAreas) +
				"ORDER BY clientela.area.nome ASC";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idEvento", idEvento);
		
		@SuppressWarnings("unchecked")
		List<AreaAvaliacao> areas = (List<AreaAvaliacao>)q.getResultList();
		
		Map<AreaAvaliacao, Boolean> mapaAreas = new HashMap<AreaAvaliacao, Boolean>();
		
		for(AreaAvaliacao a  : areas)
			mapaAreas.put(a, true);
		
		return mapaAreas;
	}
	
	/**
	 * Recupera as fases dos eventos de acordo com o evento e área.
	 * 
	 * @param idEvento
	 * @param idArea
	 * @return
	 */
	public List<FaseEventoArea> findByEventoArea(long idEvento, Long idArea, long idTipoProducao){
		boolean whereArea = (idArea != null && idArea > 0 ? true : false);
		
		String hql = "SELECT fase.id, fase.area.id, fase.area.nome, " +
				"fase.area.coordenador.id, fase.area.coordenador.nmPessoa, " +
				"fase.evento.id, fase.evento.nome, fase.situacao.id, " +
				"fase.situacao.tipo.id, fase.situacao.tipo.nome " +
				"FROM FaseEventoArea fase " +
				"WHERE fase.evento.id = :idEvento " +
				"AND fase.evento.tipoProducao.id = :idTipoProducao ";
		
		if(whereArea)
			hql += "AND fase.area.id = :idArea ";
		
		hql += "ORDER BY fase.area.nome ASC";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idEvento", idEvento);
		q.setParameter("idTipoProducao", idTipoProducao);
		
		if(whereArea)
			q.setParameter("idArea", idArea);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<FaseEventoArea> areas = new ArrayList<FaseEventoArea>();
		
		for(int i = 0; i < lista.size(); i++){
			FaseEventoArea fase = new FaseEventoArea();
			fase.inicializaDados();
			fase.getSituacao().setTipo(new TipoSituacaoFaseEventoArea());
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			fase.setId(parseLong(obj[j++]));
			fase.getArea().setId(parseLong(obj[j++]));
			fase.getArea().setNome(parseString(obj[j++]));
			fase.getArea().setCoordenador(new PessoaFisica(parseLong(obj[j++])));
			fase.getArea().getCoordenador().setNmPessoa(parseString(obj[j++]));
			fase.getEvento().setId(parseLong(obj[j++]));
			fase.getEvento().setNome(parseString(obj[j++]));
			fase.getSituacao().setId(parseLong(obj[j++]));
			fase.getSituacao().getTipo().setId(parseLong(obj[j++]));
			fase.getSituacao().getTipo().setNome(parseString(obj[j++]));
			
			areas.add(fase);
		}
		
		return areas;
	}
	
	/**
	 * Recupera as fases dos eventos de acordo com o evento e situações.
	 * 
	 * @param idEvento
	 * @param idTipoProducao
	 * @param situacoes
	 * @return
	 */
	public List<FaseEventoArea> findByEventoSituacoes(long idEvento, long idTipoProducao, List<Long> situacoes){
		String hql = "SELECT fase.id, fase.area.id, fase.area.nome, " +
				"fase.area.coordenador.id, fase.area.coordenador.nmPessoa, " +
				"fase.evento.id, fase.evento.nome, fase.situacao.id, " +
				"fase.situacao.tipo.id, fase.situacao.tipo.nome " +
				"FROM FaseEventoArea fase " +
				"WHERE fase.evento.id = :idEvento " +
				"AND fase.evento.tipoProducao.id = :idTipoProducao " +
				"AND " + SQLUtil.gerarStringIn("fase.situacao.tipo.id", situacoes);
		
		hql += "ORDER BY fase.area.nome ASC";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idEvento", idEvento);
		q.setParameter("idTipoProducao", idTipoProducao);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<FaseEventoArea> areas = new ArrayList<FaseEventoArea>();
		
		for(int i = 0; i < lista.size(); i++){
			FaseEventoArea fase = new FaseEventoArea();
			fase.inicializaDados();
			fase.getSituacao().setTipo(new TipoSituacaoFaseEventoArea());
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			fase.setId(parseLong(obj[j++]));
			fase.getArea().setId(parseLong(obj[j++]));
			fase.getArea().setNome(parseString(obj[j++]));
			fase.getArea().setCoordenador(new PessoaFisica(parseLong(obj[j++])));
			fase.getArea().getCoordenador().setNmPessoa(parseString(obj[j++]));
			fase.getEvento().setId(parseLong(obj[j++]));
			fase.getEvento().setNome(parseString(obj[j++]));
			fase.getSituacao().setId(parseLong(obj[j++]));
			fase.getSituacao().getTipo().setId(parseLong(obj[j++]));
			fase.getSituacao().getTipo().setNome(parseString(obj[j++]));
			
			areas.add(fase);
		}
		
		return areas;
	}
	
	/**
	 *  Recupera as fases dos eventos de acordo com o evento e área.
	 *  
	 * @param idArea
	 * @param idEvento
	 * @return
	 */
	public FaseEventoArea findByAreaEvento(long idArea, long idEvento){
		String hql = "SELECT fase " +
				"FROM FaseEventoArea fase " +
				"WHERE fase.evento.id = :idEvento " +
				"AND fase.area.id = :idArea ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idEvento", idEvento);
		q.setParameter("idArea", idArea);
		
		FaseEventoArea fase = (FaseEventoArea) q.getSingleResult();
		
		return fase;
	}
	
	/**
	 * Recupera as áreas de avaliação das fases dos eventos de acordo com o evento e a situação.
	 * 
	 * @param idEvento
	 * @param idsTipoSituacao
	 * @return
	 */
	public List<AreaAvaliacao> findAreasByEventoSituacao(long idEvento, Collection<Long> idsTipoSituacao){
		String hql = " SELECT fase.area " +
				"FROM FaseEventoArea fase " +
				"JOIN fase.situacao situacao " +
				"WHERE fase.evento.id = :idEvento " +
				"AND " + SQLUtil.gerarStringIn("situacao.tipo.id", idsTipoSituacao) +
				"ORDER BY fase.area.nome ASC";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idEvento", idEvento);
		
		@SuppressWarnings("unchecked")
		List<AreaAvaliacao> areas = (List<AreaAvaliacao>)q.getResultList();
		
		return areas;
	}
	
	/**
	 * Recupera as fases de acordo com o evento.
	 * 
	 * @param idEvento
	 * @return
	 */
	public List<DadosRelatorioFaseEvento> findRelatorioByEventosSituacoes(long idEvento){
		String hql = " SELECT situacao " +
				"FROM SituacaoFaseEventoArea situacao " +
				"WHERE situacao.fase.evento.id = :idEvento " +
				"ORDER BY situacao.fase.area.nome ASC";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idEvento", idEvento);
		
		@SuppressWarnings("unchecked")
		List<SituacaoFaseEventoArea> lista = (List<SituacaoFaseEventoArea>)q.getResultList();
		
		List<DadosRelatorioFaseEvento> fases = new ArrayList<DadosRelatorioFaseEvento>();
		
		for(SituacaoFaseEventoArea s : lista){
			DadosRelatorioFaseEvento f = new DadosRelatorioFaseEvento();
			f.setFase(s.getFase());
			
			if(!fases.contains(f))
				fases.add(f);
			
			if(s.getTipo().isAberto())
				fases.get(fases.indexOf(f)).setAberto(true);
			else if(s.getTipo().isAguardandoLiberacaoCoordenador())
				fases.get(fases.indexOf(f)).setLiberadoCoordenador(true);
			else if(s.getTipo().isAguardandoLiberacaoConsultor())
				fases.get(fases.indexOf(f)).setLiberadoConsultor(true);
			else if(s.getTipo().isArquivado())
				fases.get(fases.indexOf(f)).setArquivado(true);
			else if(s.getTipo().isChancelado() && !s.getFase().getSituacao().getTipo().isEstornado())
				fases.get(fases.indexOf(f)).setChancelado(true);
			else if(s.getTipo().isEmClassificacao())
				fases.get(fases.indexOf(f)).setClassificacao(true);
			else if(s.getTipo().isPublicado())
				fases.get(fases.indexOf(f)).setPublicado(true);
		}
		
		return fases;
	}
	
	/**
	 * Verifica se é possível alterar uma fase de acordo com o evento e área de avaliação.
	 * 
	 * @param idArea
	 * @param idEvento
	 * @return
	 */
	public boolean isPermiteAlterarFaseEventoArea(long idArea, long idEvento){
		String sql = "SELECT COUNT(fase.id_fase_evento_area) " +
					 "FROM PPG_QUALIS.FASE_EVENTO_AREA fase " +
					 "JOIN PPG_QUALIS.SITUACAO_FASE_EVENTO_AREA situacao " +
					 "	ON situacao.id_situacao_fase_evento_area = fase.id_situacao_fase_evento_area " +
					 "WHERE fase.ID_EVENTO_CLASSIFICACAO = :idEvento " +
					 "AND fase.ID_AREA_AVALIACAO = :idArea " +
					 "AND situacao.ID_TP_SIT_FASE_EVENTO_AREA NOT IN (:homologado, :publicado, :concluido, :arquivado)";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idEvento", idEvento);
		q.setParameter("idArea", idArea);
		q.setParameter("homologado", TipoSituacaoFaseEventoArea.CHANCELADO);
		q.setParameter("publicado", TipoSituacaoFaseEventoArea.PUBLICADO);
		q.setParameter("concluido", TipoSituacaoFaseEventoArea.CONCLUIDO);
		q.setParameter("arquivado", TipoSituacaoFaseEventoArea.ARQUIVADO);
		
		return parseInteger(q.getSingleResult()) > 0;
	}
	
	/**
	 * Verifica se a fase está sendo liberada o acesso no momento.
	 * 
	 * @param idArea
	 * @param idEvento
	 * @return
	 */
	public boolean isLiberandoAcesso(long idArea, long idEvento){
		String sql = "SELECT COUNT(fase.id_fase_evento_area) " +
					 "FROM PPG_QUALIS.FASE_EVENTO_AREA fase " +
					 "JOIN PPG_QUALIS.SITUACAO_FASE_EVENTO_AREA situacao " +
					 "	ON situacao.id_situacao_fase_evento_area = fase.id_situacao_fase_evento_area " +
					 "WHERE fase.ID_EVENTO_CLASSIFICACAO = :idEvento " +
					 "AND fase.ID_AREA_AVALIACAO = :idArea " +
					 "AND situacao.ID_TP_SIT_FASE_EVENTO_AREA = :liberandoAcesso";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idEvento", idEvento);
		q.setParameter("idArea", idArea);
		q.setParameter("liberandoAcesso", TipoSituacaoFaseEventoArea.LIBERANDO_ACESSO);
		
		return parseInteger(q.getSingleResult()) > 0;
	}
	
	/**
	 * Responsável por recuperar todas as fases e suas situações de acordo com o evento e área.
	 * 
	 * @param idEvento
	 * @param idArea
	 * @param idTipoProducao
	 * @return
	 */
	public List<FaseEventoArea> findFasesAllSituacoes(long idEvento, Long idArea, long idTipoProducao){
		boolean whereArea = (idArea != null && idArea > 0 ? true : false);
		
		String sql = "SELECT f.id_fase_evento_area, a.id_area_avaliacao, " +
				"a.nm_area_avaliacao, e.id_evento_classificacao, e.nm_evento_classificacao, " +
				"s.id_tp_sit_fase_evento_area, s.dh_ultima_alteracao, p.nm_pessoa " +
				"FROM ppg_qualis.fase_evento_area f " +
				"JOIN ppg_qualis.evento_classificacao e " +
				"	ON f.id_evento_classificacao = e.id_evento_classificacao " +
				"JOIN corporativo.area_avaliacao a " +
				"	ON f.id_area_avaliacao = a.id_area_avaliacao " +
				"JOIN ppg_qualis.situacao_fase_evento_area s " +
				"	ON f.id_fase_evento_area = s.id_fase_evento_area " +
				"LEFT JOIN corporativo.identificador_registrado i " +
				"	ON i.ds_identificador_registrado = s.ds_usuario_ultima_alteracao " +
				"LEFT JOIN corporativo.pessoa p " +
				"	ON p.id_pessoa = i.id_pessoa " +
				"WHERE e.id_evento_classificacao = :idEvento " +
				"AND e.id_tp_producao = :idTipoProducao ";
		
		if(whereArea)
			sql += "AND a.id_area_avaliacao = :idArea ";
		
		sql += "GROUP BY a.id_area_avaliacao, f.id_fase_evento_area, e.id_evento_classificacao, " +
			"s.id_tp_sit_fase_evento_area, a.nm_area_avaliacao, e.nm_evento_classificacao, s.dh_ultima_alteracao, p.nm_pessoa ";
		sql += "ORDER BY a.nm_area_avaliacao ASC, s.dh_ultima_alteracao DESC, a.id_area_avaliacao, " +
			"f.id_fase_evento_area, e.id_evento_classificacao, s.id_tp_sit_fase_evento_area, e.nm_evento_classificacao, p.nm_pessoa";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idEvento", idEvento);
		q.setParameter("idTipoProducao", idTipoProducao);
		
		if(whereArea)
			q.setParameter("idArea", idArea);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<FaseEventoArea> fases = new ArrayList<FaseEventoArea>();
		
		for(int i = 0; i < lista.size(); i++){
			FaseEventoArea fase = new FaseEventoArea();
			fase.inicializaDados();
			fase.getSituacao().setTipo(new TipoSituacaoFaseEventoArea());
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			fase.setId(parseLong(obj[j++]));
			fase.getArea().setId(parseLong(obj[j++]));
			fase.getArea().setNome(parseString(obj[j++]));
			fase.getEvento().setId(parseLong(obj[j++]));
			fase.getEvento().setNome(parseString(obj[j++]));
			fase.getSituacao().getTipo().setId(parseLong(obj[j++]));
			fase.getSituacao().setDhUltimaAlteracao(parseDate(obj[j++]));
			fase.getSituacao().setDsUsuarioUltimaAlteracao(parseString(obj[j++]));
			
			if(!fases.contains(fase)){
				fase.setHistorico(new ArrayList<SituacaoFaseEventoArea>());
				fases.add(fase);
			}
			
			fases.get(fases.indexOf(fase)).getHistorico().add(fase.getSituacao());
		}
		
		return fases;
	}
	
}