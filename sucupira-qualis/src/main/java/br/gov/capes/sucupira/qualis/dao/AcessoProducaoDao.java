package br.gov.capes.sucupira.qualis.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupira.qualis.dominio.AcessoProducao;
import br.gov.capes.sucupira.qualis.dominio.ClassificacaoProducao;
import br.gov.capes.sucupira.qualis.dominio.Estrato;
import br.gov.capes.sucupira.qualis.dominio.TipoSituacaoFaseEventoArea;

/**
 * 
 * @author Rafael Amorim
 *
 */

public class AcessoProducaoDao extends QualisDao{

	/**
	 *  Responsável por recuperar as permissões de acesso aos veículos de publicação de acordo com o evento.
	 *  
	 * @param idEvento
	 * @return
	 */
	public List<AcessoProducao> findByEvento(long idEvento, Long idArea){
		boolean whereArea = (idArea != null && idArea > 0 ? true : false);
		
		String sql = " SELECT /*+PARALLEL(optimizer_index_caching,20)*/ a.ID_ACESSO_PRODUCAO_INTELECTUAL, a.in_acesso_coordenador, a.in_acesso_comissao, " +
				"fase.id_fase_evento_area, area.id_area_avaliacao, area.nm_area_avaliacao, pessoa.id_pessoa, pessoa.nm_pessoa, " + 
				" evento.id_evento_classificacao, evento.nm_evento_classificacao, p.ID_ADD_PRODUCAO_INTELECTUAL, p.NM_PRODUCAO, p.ID_SUBTIPO_PRODUCAO " +
				" FROM PPG_QUALIS.ACESSO_PRODUCAO_INTELECTUAL a " + 
				" JOIN ppg_qualis.fase_evento_area fase 	ON fase.id_fase_evento_area = a.ID_FASE_EVENTO_AREA " +
				" JOIN ppg_qualis.evento_classificacao evento 	ON fase.id_evento_classificacao = evento.id_evento_classificacao " +
				" JOIN corporativo.area_avaliacao area 	ON fase.id_area_avaliacao = area.id_area_avaliacao " +
				" JOIN corporativo.pessoa pessoa 	ON area.id_pessoa_coordenador = pessoa.id_pessoa " +
				" JOIN PPG_COLETA.ADD_PRODUCAO_INTELECTUAL p ON a.ID_ADD_PRODUCAO_INTELECTUAL = p.ID_ADD_PRODUCAO_INTELECTUAL " +
				" WHERE evento.id_evento_classificacao = :idEvento " +
				" AND p.ID_TIPO_PRODUCAO = :idTipo ";
		
		if(whereArea)
			sql += "AND area.id_area_avaliacao = :idArea ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idEvento", idEvento);
		q.setParameter("idTipo", TipoProducao.ARTISTICA);
		
		if(whereArea)
			q.setParameter("idArea", idArea);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<AcessoProducao> acessos = new ArrayList<AcessoProducao>();
		
		for(int i = 0; i < lista.size(); i++){
			AcessoProducao a = new AcessoProducao();
			a.inicializaDados();
			a.getEventoArea().inicializaDados();
			a.getEventoArea().getArea().setCoordenador(new PessoaFisica());
			a.setProducao(new AddProducao());
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			a.setId((Long)parseLong(obj[j++]));
			a.setAcessoCoordenador(parseBoolean(obj[j++]));
			a.setAcessoComissao(parseBoolean(obj[j++]));
			a.getEventoArea().setId(parseLong(obj[j++]));
			a.getEventoArea().getArea().setId(parseLong(obj[j++]));
			a.getEventoArea().getArea().setNome(parseString(obj[j++]));
			a.getEventoArea().getArea().getCoordenador().setId(parseLong(obj[j++]));
			a.getEventoArea().getArea().getCoordenador().setNmPessoa(parseString(obj[j++]));
			a.getEventoArea().getEvento().setId(parseLong(obj[j++]));
			a.getEventoArea().getEvento().setNome(parseString(obj[j++]));
			a.getProducao().setId(parseLong(obj[j++]));
			a.getProducao().setNome(parseString(obj[j++]));
			a.getProducao().setIdSubtipoProducao(parseLong(obj[j++]));
			
			acessos.add(a);
		}
		
		return acessos;
		
	}
	
	public boolean existeAcessoCoordenador(long idFaseEventoArea){
		String sql = "SELECT COUNT(acesso.id_acesso_producao_intelectual) " +
				"FROM ppg_qualis.acesso_producao_intelectual acesso " +
				"JOIN ppg_qualis.fase_evento_area fase " +
				"ON acesso.id_fase_evento_area = fase.id_fase_evento_area " +
				"WHERE acesso.in_acesso_coordenador = :acessoCoordenador " +
				"AND fase.id_fase_evento_area = :idFaseEventoArea";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("acessoCoordenador", Boolean.TRUE);
		q.setParameter("idFaseEventoArea", idFaseEventoArea);
		
		Long qtdAcessos = parseLong(q.getSingleResult());
		
		return qtdAcessos > 0;
	}
	
	/**
	 * Verifica se existe algum acesso liberado no evento.
	 * 
	 * @param idEvento
	 * @return
	 */
	public boolean existeAcessoByEventolong(long idEvento){
		try {
			String hql = " SELECT COUNT(acesso.id) " +
						 " FROM AcessoProducao acesso " +
						 " JOIN acesso.eventoArea fase " +
						 " JOIN fase.evento evento " +
						 " WHERE evento.id = :idEvento ";
						
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idEvento", idEvento);
			
			Long acessos = (Long)q.getSingleResult();
			
			return acessos > 0;
		} catch (NoResultException e) {
			return false;
		}
	}
	
	/**
	 * Recupera as produções de acordo com a área de avaliação e evento de classificação.
	 * 
	 * @param idArea
	 * @param idEvento
	 * @return
	 */
	public List<AddProducao> findComAcessoByFaseEventoArea(long idArea, long idEvento){
		String select = " SELECT prod.id_add_producao_intelectual, prod.nm_producao, prod.ID_SUBTIPO_PRODUCAO, " +
					 	"prod.NM_SUBTIPO_PRODUCAO, prod.dt_producao, c.id_classificacao_producao, " +
					 	"estrato.id_estrato, estrato.sg_estrato ";
		
		String sql = " FROM (	" +
					 " 	SELECT acesso.id_add_producao_intelectual AS id_producao_intelectual " + 
					 " 	FROM PPG_QUALIS.ACESSO_PRODUCAO_INTELECTUAL acesso " + 
					 " 	JOIN ppg_qualis.fase_evento_area fase " +
					 "		ON acesso.id_fase_evento_area = fase.id_fase_evento_area " + 	
					 " 	WHERE acesso.in_acesso_coordenador = :acessoCoordenador " + 	
					 " 	AND fase.id_area_avaliacao = :idArea " + 	
					 " 	AND fase.id_evento_classificacao = :idEvento " + 
					 " ) producoes " + 
					 " LEFT JOIN ( " +
					 " 	SELECT c.id_add_producao_intelectual AS id_producao_intelectual, f.id_area_avaliacao, " +  
					 " 	MAX(c.id_classificacao_producao) AS id_classificacao_producao, MAX(f.id_situacao_fase_evento_area) " + 
					 " 	FROM ppg_qualis.classificacao_producao c " + 
					 " 	JOIN ppg_qualis.fase_evento_area f " +
					 "		ON c.id_evento_area_avaliacao = f.id_fase_evento_area " + 
					 " 	JOIN ppg_qualis.situacao_fase_evento_area s " +
					 "		ON f.id_situacao_fase_evento_area = s.id_situacao_fase_evento_area " + 
					 " 	WHERE f.id_area_avaliacao = :idArea " +
					 " 	AND s.id_tp_sit_fase_evento_area IN (:concluido, :publicado) " +
					 " 	GROUP BY c.id_add_producao_intelectual, f.id_area_avaliacao " +
					 " ) ultimasClassificacao " +
					 "	ON producoes.id_producao_intelectual = ultimasClassificacao.id_producao_intelectual " + 
					 "JOIN PPG_COLETA.ADD_PRODUCAO_INTELECTUAL prod " +
					 "	ON producoes.id_producao_intelectual = prod.id_add_producao_intelectual " +
					 "LEFT JOIN ppg_qualis.classificacao_producao c " +
					 "	ON c.id_classificacao_producao = ultimasClassificacao.id_classificacao_producao " +
					 "		AND producoes.id_producao_intelectual = ultimasClassificacao.id_producao_intelectual " +
					 "LEFT JOIN ppg_qualis.estrato estrato " +
					 "	ON c.id_estrato = estrato.id_estrato " +
					 "ORDER BY prod.NM_PRODUCAO ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		q.setParameter("acessoCoordenador", Boolean.TRUE);
		q.setParameter("concluido", TipoSituacaoFaseEventoArea.CONCLUIDO);
		q.setParameter("publicado", TipoSituacaoFaseEventoArea.PUBLICADO);
		q.setParameter("idArea", idArea);
		q.setParameter("idEvento", idEvento);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<AddProducao> producoes = new ArrayList<AddProducao>();
		
		for(Object[] obj : lista){
			
			int i = 0;
			
			AddProducao p = new AddProducao(((BigDecimal) obj[i++]).longValue());
			p.setNome((String) obj[i++]);
			p.setIdSubtipoProducao(((BigDecimal) obj[i++]).longValue());
			p.setSubtipoProducao((String) obj[i++]);
			p.setDataProducao(parseDate(obj[i++]));
			p.setTransientsQualis(new HashMap<String,Object>());
			p.getTransientsQualis().put("ultimaClassificacao", new ClassificacaoProducao());
			((ClassificacaoProducao) p.getTransientsQualis().get("ultimaClassificacao")).setEstrato(new Estrato());
			((ClassificacaoProducao) p.getTransientsQualis().get("ultimaClassificacao")).setId(parseLong(obj[i++]));
			((ClassificacaoProducao) p.getTransientsQualis().get("ultimaClassificacao")).getEstrato().setId(parseLong(obj[i++]));
			((ClassificacaoProducao) p.getTransientsQualis().get("ultimaClassificacao")).getEstrato().setSigla(parseString(obj[i++]));
			
			producoes.add(p);
		}
		
		return producoes;
	}
	
}