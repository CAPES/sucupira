package br.gov.capes.sucupira.qualis.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.ETipoSituacaoAddPrograma;
import br.gov.capes.sucupira.qualis.dominio.ClassificacaoProducao;
import br.gov.capes.sucupira.qualis.dominio.Estrato;
import br.gov.capes.sucupira.qualis.dominio.QualisEvento;
import br.gov.capes.sucupira.qualis.dominio.QualisEventoPublicacao;
import br.gov.capes.sucupira.qualis.dominio.SugestaoClassificacaoProducao;
import br.gov.capes.sucupira.qualis.dominio.TipoSituacaoFaseEventoArea;

/**
 * Responsável realizar as consultas que diz respeito as produções de publicação.
 *
 * @author Igor Linnik
 *
 */
public class ProducaoPublicacaoQualisDao extends QualisDao{
	

	
	/**
	 * Recupera os veículos de publicação onde a comissão possui permissão para o acesso.
	 * 
	 * @param idArea
	 * @param idEvento
	 * @param issn
	 * @param titulo
	 * @param idSubtipoProducao
	 * @param paginacao
	 * @return
	 */
	public List<AddProducao> findComPermissaoComissao(long idArea, long idEvento, String titulo, String sgEstrato, Long idSubtipoProducao, Long idRelacionamento, Long anoProducao, PaginacaoListagem paginacao){
		boolean whereTitulo = (titulo != null && !titulo.isEmpty() ? true : false);
		boolean whereEstrato = (sgEstrato != null ? true : false);
		boolean whereSubtipoProducao = (idSubtipoProducao != null && idSubtipoProducao > 0 ? true : false);
		boolean whereAnoProducao = (anoProducao != null && anoProducao > 0 ? true : false);
		
		String select = "SELECT /*+PARALLEL(optimizer_index_caching,20)*/ DISTINCT classificacao.id_producao_intelectual as id_producao, classificacao.id_add_producao_intelectual, trim(classificacao.ds_titulo_producao),  " +
				" classificacao.dt_producao, subtipoProducao.id_tp_subtp_producao, subtipoProducao.nm_tp_subtp_producao, ultimaClassificacao.id_classificacao_producao, estratoUltimaClassificacao.id_estrato, " +
				" estratoUltimaClassificacao.sg_estrato, classificacao.id_classificacao_producao as id ";
		
		String sql = "FROM ppg_qualis.classificacao_producao classificacao " +
				" INNER JOIN ppg_qualis.fase_evento_area eventoArea " +
				"	ON classificacao.id_evento_area_avaliacao = eventoArea.id_fase_evento_area " +
				"		AND eventoArea.id_area_avaliacao = :idArea " +
				"		AND eventoArea.id_evento_classificacao = :idEvento " +
				" INNER JOIN ppg_qualis.situacao_fase_evento_area situacao " +
				"	ON eventoArea.id_situacao_fase_evento_area = situacao.id_situacao_fase_evento_area " +
				"		AND situacao.id_tp_sit_fase_evento_area IN (:liberadoCoordenador, :liberadoConsultor, :emClassificacao, :estornado) " +
				" INNER JOIN ppg_qualis.acesso_producao_intelectual acesso " +
				"	ON eventoArea.id_fase_evento_area = acesso.id_fase_evento_area " +
				"		AND acesso.id_add_producao_intelectual = classificacao.id_add_producao_intelectual " +
				" INNER JOIN ppg_online.tp_subtp_producao subtipoProducao " +
				"	ON classificacao.id_tp_subtp_producao = subtipoProducao.id_tp_subtp_producao " +
				" LEFT JOIN ppg_qualis.sugestao_classificacao_prod sugestao " +
				"	ON sugestao.id_classificacao_producao = classificacao.id_classificacao_producao " +
				"		AND sugestao.id_comissao_clientela_qualis = :idRelacionamento " +
				" LEFT JOIN ppg_qualis.estrato estrato ON estrato.id_estrato = sugestao.id_estrato " +
				" LEFT JOIN (" + getUltimasClassificacoesProducao(idArea) + ") ultimasClassificacao " +
				"	ON classificacao.id_producao_intelectual = ultimasClassificacao.id_producao_intelectual " +
				" LEFT JOIN ppg_qualis.classificacao_producao ultimaClassificacao " +
				"	ON ultimasClassificacao.id_classificacao_producao = ultimaClassificacao.id_classificacao_producao " +
				" LEFT JOIN ppg_qualis.estrato estratoUltimaClassificacao " +
				"	ON ultimaClassificacao.id_estrato = estratoUltimaClassificacao.id_estrato " +
				" WHERE acesso.in_acesso_coordenador = :acessoComissao " +
				" AND acesso.in_acesso_comissao = :acessoComissao ";
		
		if(whereTitulo)
			sql += "AND UPPER(classificacao.ds_titulo_producao) LIKE UPPER(:titulo) ";
		
		if(whereEstrato){
			if(sgEstrato != "")
				sql += "AND UPPER(estrato.sg_estrato) LIKE :sgEstrato ";
			else
				sql += "AND estrato.sg_estrato IS NULL ";
		}
		
		if(whereSubtipoProducao)
			sql += "AND subtipoProducao.id_tp_subtp_producao = :idSubtipoProducao ";
		
		if(whereAnoProducao)
			sql += "AND EXTRACT ( YEAR FROM classificacao.dt_producao ) = :anoProducao ";
		
		sql += "ORDER BY trim(classificacao.ds_titulo_producao), subtipoProducao.nm_tp_subtp_producao, classificacao.id_add_producao_intelectual ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		q.setParameter("liberadoCoordenador", TipoSituacaoFaseEventoArea.AGUARDANDO_LIBERACAO_COORDENADOR);
		q.setParameter("liberadoConsultor", TipoSituacaoFaseEventoArea.AGUARDANDO_LIBERACAO_CONSULTOR);
		q.setParameter("emClassificacao", TipoSituacaoFaseEventoArea.EM_CLASSIFICACAO);
		q.setParameter("estornado", TipoSituacaoFaseEventoArea.ESTORNADO);
		q.setParameter("acessoComissao", Boolean.TRUE);
		q.setParameter("idArea", idArea);
		q.setParameter("idEvento", idEvento);
		q.setParameter("idRelacionamento", idRelacionamento);
		
		if(whereTitulo)
			q.setParameter("titulo", "%"+titulo.trim()+"%");
		
		if(whereAnoProducao)
			q.setParameter("anoProducao", anoProducao.intValue());
		
		if(whereEstrato && sgEstrato != "")
			q.setParameter("sgEstrato", sgEstrato.toUpperCase());
		
		if(whereSubtipoProducao)
			q.setParameter("idSubtipoProducao", idSubtipoProducao);
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT /*+PARALLEL(optimizer_index_caching,20)*/ COUNT(DISTINCT acesso.id_acesso_producao_intelectual) " + sql);
			count.setParameter("liberadoCoordenador", TipoSituacaoFaseEventoArea.AGUARDANDO_LIBERACAO_COORDENADOR);
			count.setParameter("liberadoConsultor", TipoSituacaoFaseEventoArea.AGUARDANDO_LIBERACAO_CONSULTOR);
			count.setParameter("emClassificacao", TipoSituacaoFaseEventoArea.EM_CLASSIFICACAO);
			count.setParameter("estornado", TipoSituacaoFaseEventoArea.ESTORNADO);
			count.setParameter("acessoComissao", Boolean.TRUE);
			count.setParameter("idArea", idArea);
			count.setParameter("idEvento", idEvento);
			count.setParameter("idRelacionamento", idRelacionamento);
			
			if(whereTitulo)
				count.setParameter("titulo", "%"+titulo.trim()+"%");
			
			if(whereAnoProducao)
				count.setParameter("anoProducao", anoProducao.intValue());			
			
			if(whereEstrato && sgEstrato != "")
				count.setParameter("sgEstrato", sgEstrato);
			
			if(whereSubtipoProducao)
				count.setParameter("idSubtipoProducao", idSubtipoProducao);
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<AddProducao> producoes = new ArrayList<AddProducao>();
		
		for(int i = 0; i < lista.size(); i++){
			AddProducao prod = new AddProducao();
			
			prod.setTransientsQualis(new HashMap<String,Object>());
			
			prod.getTransientsQualis().put("classificacao", new ClassificacaoProducao());
			
			prod.getTransientsQualis().put("classificacaoAnterior", new ClassificacaoProducao());
			((ClassificacaoProducao) prod.getTransientsQualis().get("classificacaoAnterior")).setEstrato(new Estrato());
			
			prod.getTransientsQualis().put("sugestao", new SugestaoClassificacaoProducao());
			((SugestaoClassificacaoProducao) prod.getTransientsQualis().get("sugestao")).setEstrato(new Estrato());
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			prod.setIdProducao(parseLong(obj[j++]));
			prod.setId(parseLong(obj[j++]));
			prod.setNome(parseString(obj[j++]));
			prod.setDataProducao(parseDate(obj[j++]));
			
			prod.setIdSubtipoProducao(parseLong(obj[j++]));
			prod.setSubtipoProducao(parseString(obj[j++]));
			
			((ClassificacaoProducao) prod.getTransientsQualis().get("classificacaoAnterior")).setId(parseLong(obj[j++]));
			((ClassificacaoProducao) prod.getTransientsQualis().get("classificacaoAnterior")).getEstrato().setId(parseLong(obj[j++]));
			((ClassificacaoProducao) prod.getTransientsQualis().get("classificacaoAnterior")).getEstrato().setSigla(parseString(obj[j++]));
			((ClassificacaoProducao) prod.getTransientsQualis().get("classificacao")).setId(parseLong(obj[j++]));
			
			
			if(!producoes.contains(prod))
				producoes.add(prod);
		}
		
		return producoes;
	}
	
	/**
	 * Recupera os veículos de acordo com a área de avaliação.
	 * 
	 * @param idArea
	 * @return
	 */
	public List<AddProducao> findByArea(long idArea, String titulo, Long idSubtipoProducao, Collection<Integer> anos, PaginacaoListagem paginacao){
		boolean whereTitulo = (titulo != null && !titulo.isEmpty() ? true : false);
		boolean whereSubtipoProducao = (idSubtipoProducao != null && idSubtipoProducao > 0 ? true : false);
		
		String select = " SELECT /*+PARALLEL(optimizer_index_caching,20)*/ prod.id_producao_intelectual, MAX(prod.id_add_producao_intelectual), prod.NM_PRODUCAO, " +
						" prod.dt_producao, prod.ID_SUBTIPO_PRODUCAO, prod.NM_SUBTIPO_PRODUCAO ";
		
		String sql = " FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT addPrograma " +
					 " JOIN ppg_gestao.calendario_evento calendario ON calendario.id_calendario_evento = addPrograma.id_calendario_evento " +
					 " JOIN PPG_COLETA.ADD_PRODUCAO_INTELECTUAL prod ON prod.ID_ADD_FOTO_PROGRAMA = addPrograma.ID_ADD_FOTO_PROGRAMA " +
					 
					 " WHERE prod.ID_TIPO_PRODUCAO = :idTipoArtistica " +
					 " AND addPrograma.ID_AREA_AVALIACAO = :idArea " +
					 " AND addPrograma.TP_SITUACAO = :homologadaProReitoria " +
					 " AND " + SQLUtil.gerarStringIn("calendario.an_base", anos);
		
		if(whereTitulo)
			sql += "AND UPPER(prod.NM_PRODUCAO) LIKE UPPER(:titulo) ";
		
		if(whereSubtipoProducao)
			sql += "AND prod.ID_SUBTIPO_PRODUCAO = :idSubtipoProducao ";
		
		String groupBy = "GROUP BY prod.id_producao_intelectual, prod.nm_producao, prod.id_subtipo_producao, " +
			"prod.nm_subtipo_producao, prod.dt_producao " +
			"ORDER BY prod.nm_subtipo_producao, prod.nm_producao";
		
		Query q = getEntityManager().createNativeQuery(select + sql + groupBy);
		
		q.setParameter("idArea", idArea);
		q.setParameter("idTipoArtistica", TipoProducao.ARTISTICA);
		q.setParameter("homologadaProReitoria", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
		
		if(whereTitulo)
			q.setParameter("titulo", "%"+titulo.trim().toUpperCase()+"%");
		
		if(whereSubtipoProducao)
			q.setParameter("idSubtipoProducao", idSubtipoProducao);
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT /*+PARALLEL(optimizer_index_caching,20)*/ COUNT(DISTINCT prod.id_producao_intelectual) " + sql);
			
			count.setParameter("idArea", idArea);
			count.setParameter("idTipoArtistica", TipoProducao.ARTISTICA);
			count.setParameter("homologadaProReitoria", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
			
			if(whereTitulo)
				count.setParameter("titulo", "%"+titulo.trim().toUpperCase()+"%");
			
			if(whereSubtipoProducao)
				count.setParameter("idSubtipoProducao", idSubtipoProducao);
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<AddProducao> producoes = new ArrayList<AddProducao>();
		
		for(Object[] obj : lista){
			int i = 0;
			
			AddProducao p = new AddProducao();
			p.setIdProducao(parseLong(obj[i++]));
			p.setId(parseLong(obj[i++]));
			p.setNome((String) obj[i++]);
			p.setDataProducao(parseDate(obj[i++]));
			p.setIdSubtipoProducao(((BigDecimal) obj[i++]).longValue());
			p.setSubtipoProducao((String) obj[i++]);
				
			producoes.add(p);
		}
		
		return producoes;
	}
	public List<QualisEvento> findEventos(){

		String select = " SELECT DISTINCT evento.ID_EVENTO_CLASSIFICACAO , evento.NM_EVENTO_CLASSIFICACAO ";

		String sql = " FROM PPG_CLASSIFICACAO_PRODUCAO.QUALIS_EVENTO qualisEvento" +
				"  JOIN PPG_CLASSIFICACAO_PRODUCAO.EVENTO_CLASSIFICACAO evento ON evento.ID_EVENTO_CLASSIFICACAO = qualisEvento.ID_EVENTO_CLASSIFICACAO  " +
				"  JOIN CORPORATIVO.AREA_AVALIACAO areaAval ON areaAval.ID_AREA_AVALIACAO = qualisEvento.ID_AREA_AVALIACAO " +
				"  JOIN DOC.DOCUMENTO documento ON documento.ID_DOCUMENTO = qualisEvento.ID_DOCUMENTO " +
				"  JOIN CORPORATIVO.TIPO_DOCUMENTO tpDocumento ON tpDocumento.ID_TIPO_DOCUMENTO = documento.ID_TIPO_DOCUMENTO ";

		Query q = getEntityManager().createNativeQuery(select + sql);

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();

		List<QualisEvento> eventos = new ArrayList<QualisEvento>();

		for(Object[] obj : lista){
			int i = 0;

			QualisEvento p = new QualisEvento();
			p.setId(parseLong(obj[i++]));
			p.setNmEventoClassificacao(parseString(obj[i++]));
			eventos.add(p);
		}
		return eventos;
	}
	public List<QualisEventoPublicacao> findPublicacaoEventos(int idClassificacao, int idAreaAvaliacao){
		String select = " SELECT evento.ID_EVENTO_CLASSIFICACAO , evento.NM_EVENTO_CLASSIFICACAO," +
				"       areaAval.ID_AREA_AVALIACAO , areaAval.NM_AREA_AVALIACAO ,"+
				"       documento.ID_DOCUMENTO, documento.NM_ARQUIVO ";
		String sql = "   FROM PPG_CLASSIFICACAO_PRODUCAO.QUALIS_EVENTO qualisEvento" +
				"  JOIN PPG_CLASSIFICACAO_PRODUCAO.EVENTO_CLASSIFICACAO evento ON evento.ID_EVENTO_CLASSIFICACAO = qualisEvento.ID_EVENTO_CLASSIFICACAO" +
				"  JOIN CORPORATIVO.AREA_AVALIACAO areaAval ON areaAval.ID_AREA_AVALIACAO = qualisEvento.ID_AREA_AVALIACAO" +
				"  JOIN DOC.DOCUMENTO documento ON documento.ID_DOCUMENTO = qualisEvento.ID_DOCUMENTO" +
				"  JOIN CORPORATIVO.TIPO_DOCUMENTO tpDocumento ON tpDocumento.ID_TIPO_DOCUMENTO = documento.ID_TIPO_DOCUMENTO" +
				" WHERE 1=1\n" +
				"   AND evento.ID_EVENTO_CLASSIFICACAO = :idClassificacao"+
				"   AND areaAval.ID_AREA_AVALIACAO = :idAreaAvaliacao";
		Query q = getEntityManager().createNativeQuery(select + sql);
		q.setParameter("idClassificacao", idClassificacao);
		q.setParameter("idAreaAvaliacao", idAreaAvaliacao);
		List<Object[]> lista = q.getResultList();

		List<QualisEventoPublicacao> eventos = new ArrayList<QualisEventoPublicacao>();

		for(Object[] obj : lista){
			int i = 0;

			QualisEventoPublicacao p = new QualisEventoPublicacao();
			p.setId(parseLong(obj[i++]));
			p.setNmEventoClassificacao(parseString(obj[i++]));
			p.setIdAreaAvaliacao(parseLong(obj[i++]));
			p.setNmAreaAvaliacao(parseString(obj[i++]));
			p.setIdDocumento(parseLong(obj[i++]));
			p.setNmArquivo(parseString(obj[i++]));
			eventos.add(p);
		}
		return eventos;
	}
}