package br.gov.capes.sucupira.qualis.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

import javax.persistence.Query;

import com.google.common.collect.Lists;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddAutorProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDiscente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddParticipanteExterno;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaIes;
import br.gov.capes.sucupira.qualis.dominio.ClassificacaoProducao;
import br.gov.capes.sucupira.qualis.dominio.Estrato;
import br.gov.capes.sucupira.qualis.dominio.FaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.SituacaoFaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.SugestaoClassificacaoProducao;
import br.gov.capes.sucupira.qualis.dominio.TipoSituacaoFaseEventoArea;
import br.gov.capes.sucupira.qualis.relatorio.DadosRelatorioHistoricoClassificacaoProducao;

/**
 * Responsável realizar as consultas que diz respeito às classificações de produções.
 *
 * @author Igor Linnik
 *
 */
public class ClassificacaoProducaoDao extends GenericDao{
	
	/**
	 * Recupera uma mapa de veículos de publicação e classificação de veículos de acordo com uma fase (evento/área).
	 * 
	 * @param idFaseEventoArea
	 * @return
	 */
	public Map<AddProducao, ClassificacaoProducao> findMapaProducoesClassificacao(long idFaseEventoArea){
		String hql = "SELECT cp.id_classificacao_producao, cp.id_add_producao_intelectual " +
				"FROM ppg_qualis.classificacao_producao cp " +
				"WHERE cp.id_evento_area_avaliacao = :idFaseEventoArea";
		
		Query q = getEntityManager().createNativeQuery(hql);
		q.setParameter("idFaseEventoArea", idFaseEventoArea);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<AddProducao, ClassificacaoProducao> mapaVeiculosClassificacao = new HashMap<AddProducao, ClassificacaoProducao>();
		
		for(int i = 0; i < lista.size(); i++){
			AddProducao p = new AddProducao();
			ClassificacaoProducao c = new ClassificacaoProducao();
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			c.setId(parseLong(obj[j++]));
			p.setId(parseLong(obj[j++]));
			
			mapaVeiculosClassificacao.put(p, c);
		}
		
		return mapaVeiculosClassificacao;
	}
	
	
	/**
	 * 
	 */
	public List<ClassificacaoProducao> findIdsByFaseVeiculos(long idFaseEventoArea, Collection<AddProducao> producoes){
		String hql = "SELECT classificacao.id " +
				"FROM ClassificacaoProducao classificacao " +
				"WHERE classificacao.faseEvento.id = :idFaseEventoArea " +
				"AND " + SQLUtil.gerarStringInPersistDB("classificacao.producao.id", producoes);
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idFaseEventoArea", idFaseEventoArea);
		
		@SuppressWarnings("unchecked")
		List<Long> lista = q.getResultList();
		
		List<ClassificacaoProducao> idsClassificacoes = new ArrayList<ClassificacaoProducao>();
		
		for(Long id : lista){
			ClassificacaoProducao c = new ClassificacaoProducao();
			c.setId(id);
			idsClassificacoes.add(c);
		}
		
		return idsClassificacoes;
	}
	
	
	
	/**
	 * Responsável por recuperar as classificações de veículos.
	 * 
	 * @param issn
	 * @param titulo
	 * @param idArea
	 * @param idEvento
	 * @param idSubtipoProducao
	 * @return
	 */
	public List<ClassificacaoProducao> findGeral(String titulo, String sgEstrato, long idArea, long idEvento, Long idSubtipoProducao, Collection<Long> idSituacoes, Long ano, PaginacaoListagem paginacao){
		boolean whereTitulo = (titulo != null && !titulo.isEmpty() ? true : false);
		boolean whereSubTipoProducao = (idSubtipoProducao != null && idSubtipoProducao > 0 ? true : false);
		boolean whereEstrato = (sgEstrato != null ? true : false);
		boolean whereAno = (ano != null && ano > 0 ? true : false);
		
		String select = "SELECT /*+PARALLEL(optimizer_index_caching,20)*/ distinct c.id_classificacao_producao, estrato.id_estrato, estrato.sg_estrato, " +
			" c.id_add_producao_intelectual, c.ds_titulo_producao, c.dt_producao,tipo_prod.NM_TP_PRODUCAO, subtipo_prod.NM_TP_SUBTP_PRODUCAO,   " +
			" fase.id_fase_evento_area, area.id_area_avaliacao, " +
			" area.nm_area_avaliacao, evento.id_evento_classificacao, evento.nm_evento_classificacao, " +
			" evento.dt_inicio_evento_classificacao, evento.dt_fim_evento_classificacao, c.id_tp_subtp_producao ";
		
		String sql =				
				" from ppg_qualis.classificacao_producao c " +
				" inner join ppg_qualis.fase_evento_area fase " +
				"	ON fase.id_fase_evento_area = c.id_evento_area_avaliacao " +
				"		AND fase.id_area_avaliacao = :idArea " +
				"		AND fase.id_evento_classificacao = :idEvento " +
				" inner join corporativo.area_avaliacao area on area.id_area_avaliacao = fase.ID_AREA_AVALIACAO " +
				" inner join ppg_qualis.evento_classificacao evento on evento.id_evento_classificacao = fase.id_evento_classificacao " +
				" inner join ppg_qualis.situacao_fase_evento_area sit on sit.id_situacao_fase_evento_area = fase.id_situacao_fase_evento_area " +
				" inner join ppg_qualis.tipo_situacao_fase_evento_area tipo_sit on tipo_sit.id_tp_sit_fase_evento_area = sit.id_tp_sit_fase_evento_area " +
				" inner join ppg_online.TP_SUBTP_PRODUCAO subtipo_prod on subtipo_prod.ID_TP_SUBTP_PRODUCAO = c.ID_TP_SUBTP_PRODUCAO " +
				" inner join ppg_online.tp_producao tipo_prod on tipo_prod.ID_TP_PRODUCAO = subtipo_prod.ID_TP_PRODUCAO " +
				" INNER JOIN ( " +
				" 	select distinct ID_ADD_PRODUCAO_INTELECTUAL  " +
				" 	from ppg_qualis.acesso_producao_intelectual acesso " +
				" 	inner join ppg_qualis.fase_evento_area f on f.id_fase_evento_area = acesso.ID_FASE_EVENTO_AREA " +
				" 	where acesso.in_acesso_coordenador = :acessoCoordenador and f.ID_AREA_AVALIACAO = :idArea and f.id_evento_classificacao = :idEvento " +
				" ) tabela " +
				"	ON c.ID_ADD_PRODUCAO_INTELECTUAL = tabela.ID_ADD_PRODUCAO_INTELECTUAL " +
				" left join ppg_qualis.estrato estrato on estrato.id_estrato = c.id_estrato " +
				" where " + SQLUtil.gerarStringIn("tipo_sit.id_tp_sit_fase_evento_area", idSituacoes);
		
		if(whereTitulo)
			sql += "AND UPPER(c.ds_titulo_producao) LIKE UPPER(:titulo) ";
		
		if(whereAno)
			sql += "AND extract(year from c.dt_producao) = :ano ";
		
		if(whereSubTipoProducao)
			sql += "AND c.id_tp_subtp_producao = :idSubtipoProducao ";
		
		if(whereEstrato){
			if(sgEstrato != "")
				sql += "AND UPPER(estrato.sg_estrato) = :sgEstrato ";
			else
				sql += "AND estrato.sg_estrato IS NULL ";
		}
		
		sql += " ORDER BY c.ds_titulo_producao ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		q.setParameter("acessoCoordenador", Boolean.TRUE);
		q.setParameter("idArea", idArea);
		q.setParameter("idEvento", idEvento);
		
		if(whereTitulo)
			q.setParameter("titulo", "%"+titulo.toUpperCase().trim()+"%");
		
		if(whereAno)
			q.setParameter("ano", ano.intValue());	
		
		if(whereSubTipoProducao)
			q.setParameter("idSubtipoProducao", idSubtipoProducao);
		
		if(whereEstrato && sgEstrato != "")
			q.setParameter("sgEstrato", sgEstrato.toUpperCase());
		
		if(paginacao != null){
			String countHql = ("SELECT /*+PARALLEL(optimizer_index_caching,20)*/ COUNT(distinct c.id_classificacao_producao) " + sql);
			
			Query count = getEntityManager().createNativeQuery(countHql);
			count.setParameter("acessoCoordenador", Boolean.TRUE);
			count.setParameter("idArea", idArea);
			count.setParameter("idEvento", idEvento);
			
			if(whereTitulo)
				count.setParameter("titulo", "%"+titulo.toUpperCase().trim()+"%");
			
			if(whereAno)
				count.setParameter("ano", ano.intValue());
			
			if(whereSubTipoProducao)
				count.setParameter("idSubtipoProducao", idSubtipoProducao);
			
			if(whereEstrato && sgEstrato != "")
				count.setParameter("sgEstrato", sgEstrato.toUpperCase());
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<ClassificacaoProducao> classificacoes = new ArrayList<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int j = 0;

			ClassificacaoProducao c = new ClassificacaoProducao();
			c.setSugestoesClassificacao(new ArrayList<SugestaoClassificacaoProducao>());
			c.inicializaDados();
			
			c.setId(parseLong(obj[j++]));
			c.getEstrato().setId(parseLong(obj[j++]));
			c.getEstrato().setSigla(parseString(obj[j++]));
			c.getProducao().setId(parseLong(obj[j++]));
			c.getProducao().setIdProducao(c.getProducao().getId());
			c.setNomeProducao(parseString(obj[j++]));
			c.setDataProducao(parseDate(obj[j++]));
			c.getProducao().setNome(c.getNomeProducao());
			c.getProducao().setTipoProducao(parseString(obj[j++]));
			c.getProducao().setSubtipoProducao(parseString(obj[j++]));
			c.getSubtipoProducao().setNome(c.getProducao().getSubtipoProducao());
			c.getFaseEvento().setId(parseLong(obj[j++]));
			c.getFaseEvento().inicializaDados();
			c.getFaseEvento().getArea().setId(parseLong(obj[j++]));
			c.getFaseEvento().getArea().setNome(parseString(obj[j++]));
			c.getFaseEvento().getEvento().setId(parseLong(obj[j++]));
			c.getFaseEvento().getEvento().setNome(parseString(obj[j++]));
			c.getFaseEvento().getEvento().setDataInicial(parseDate(obj[j++]));
			c.getFaseEvento().getEvento().setDataFinal(parseDate(obj[j++]));
			c.getSubtipoProducao().setId(parseLong(obj[j++]));
			c.getProducao().setIdSubtipoProducao(c.getSubtipoProducao().getId());
			
			classificacoes.add(c);
		}
		
		if(!classificacoes.isEmpty()){
			
			List<List<ClassificacaoProducao>> conjuntoSugestoes = Lists.partition(classificacoes, 1000);
			Map<ClassificacaoProducao, List<SugestaoClassificacaoProducao>> mapaClassificacaoSugestao = new HashMap<>();
			for (List<ClassificacaoProducao> listaClassificacoes : conjuntoSugestoes)
				mapaClassificacaoSugestao.putAll(findSugestoesByClassificacao(listaClassificacoes));
			if(ValidatorUtil.isNotEmpty(mapaClassificacaoSugestao)){
				for(ClassificacaoProducao c : classificacoes){
					List<SugestaoClassificacaoProducao> sugestoes = mapaClassificacaoSugestao.get(c);
					if(ValidatorUtil.isNotEmpty(sugestoes)){
						c.setSugestoesClassificacao(sugestoes);
					}
				}
			}
		}
		
		return classificacoes;
	}
	
	/**
	 * Retorna as sugestões de classificação de produção, agrupado pela classificação
	 * @param classificacoes
	 * @return
	 */
	public Map<ClassificacaoProducao, List<SugestaoClassificacaoProducao>> findSugestoesByClassificacao(Collection<ClassificacaoProducao> classificacoes){
		
		String sql = "SELECT DISTINCT s.id_sugestao_classificacao_prod, " +
				" e.id_estrato, e.nr_estrato, e.sg_estrato, s.id_classificacao_producao " +
				" FROM ppg_qualis.sugestao_classificacao_prod s " +
				" JOIN ppg_qualis.estrato e ON s.id_estrato = e.id_estrato " +
				" WHERE " + SQLUtil.gerarStringInPersistDB("s.id_classificacao_producao", classificacoes);
			
		Query query = getEntityManager().createNativeQuery(sql);
		
		Map<ClassificacaoProducao, List<SugestaoClassificacaoProducao>> mapa = new HashMap<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = query.getResultList();
		for(Object[] obj : lista){
			int j = 0;
			
			SugestaoClassificacaoProducao sugestao = new SugestaoClassificacaoProducao();
			sugestao.setClassificacao(new ClassificacaoProducao());
			sugestao.setEstrato(new Estrato());
			
			sugestao.setId(parseLong(obj[j++]));
			sugestao.getEstrato().setId(parseLong(obj[j++]));
			sugestao.getEstrato().setValor(parseInteger(obj[j++]));
			sugestao.getEstrato().setSigla(parseString(obj[j++]));
			sugestao.getClassificacao().setId(parseLong(obj[j++]));
			
			if(!mapa.containsKey(sugestao.getClassificacao())){
				mapa.put(sugestao.getClassificacao(), new ArrayList<SugestaoClassificacaoProducao>());
			}
			
			mapa.get(sugestao.getClassificacao()).add(sugestao);
		}
		
		return mapa;
	}
	
	public Map<FaseEventoArea, ArrayList<ClassificacaoProducao>> findClassificacoesGroupByFaseEventoArea(long idEvento, Collection<AreaAvaliacao> areas){
		String sql = "SELECT cp.id_classificacao_producao, estrato.id_estrato, estrato.sg_estrato, " +
				//Novos campos
				"ppg.CD_PROGRAMA_SNPG, " + 
				"ppg.NM_PROGRAMA, " +
				"ie.SG_INSTITUICAO_ENSINO, " + 
				//Fim
				"prod.id_add_producao_intelectual, prod.nm_producao, prod.nm_tipo_producao, prod.nm_subtipo_producao, prod.dt_producao, " +
				"f.id_fase_evento_area, a.id_area_avaliacao, " +
				"a.nm_area_avaliacao, e.id_evento_classificacao, e.nm_evento_classificacao, " +
				"e.dt_inicio_evento_classificacao, e.dt_fim_evento_classificacao " +
				
				"FROM ppg_qualis.classificacao_producao cp " +
				"JOIN ppg_qualis.estrato estrato " +
				"	ON cp.id_estrato = estrato.id_estrato " +
				
				"JOIN ppg_coleta.add_producao_intelectual prod " +
				"	ON cp.id_add_producao_intelectual = prod.id_add_producao_intelectual " +
				
				//Inicio  Novos joins
				"JOIN ppg_coleta.ADD_FOTO_PROGRAMA afp ON afp.ID_ADD_FOTO_PROGRAMA = prod.ID_ADD_FOTO_PROGRAMA "+ 
				"JOIN ppg_gestao.programa_ppg ppg ON ppg.ID_PROGRAMA = afp.ID_PROGRAMA "+
				"JOIN ppg_gestao.PROGRAMA_INSTITUICAO_ENSINO pie ON pie.ID_PROGRAMA = ppg.ID_PROGRAMA "+
				"JOIN corporativo.INSTITUICAO_ENSINO ie ON ie.ID_INSTITUICAO_ENSINO = pie.ID_INSTITUICAO_ENSINO "+ 
				//Fim
				
				"JOIN ppg_qualis.fase_evento_area f " +
				"	ON cp.id_evento_area_avaliacao = f.id_fase_evento_area " +
				"JOIN ppg_qualis.situacao_fase_evento_area s " +
				"	ON f.id_situacao_fase_evento_area = s.id_situacao_fase_evento_area " +
				"JOIN ppg_qualis.evento_classificacao e " +
				"	ON f.id_evento_classificacao = e.id_evento_classificacao " +
				"JOIN corporativo.area_avaliacao a " +
				"	ON f.id_area_avaliacao = a.id_area_avaliacao " +
				"WHERE  " +
				" s.id_tp_sit_fase_evento_area = :publicada " +
				"AND e.id_evento_classificacao = :idEvento " +
				"AND " + SQLUtil.gerarStringInPersistDB("a.id_area_avaliacao", areas) + 
				"ORDER BY a.nm_area_avaliacao, prod.nm_tipo_producao, prod.nm_subtipo_producao ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("publicada", TipoSituacaoFaseEventoArea.PUBLICADO);
		q.setParameter("idEvento", idEvento);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		SortedMap<FaseEventoArea, ArrayList<ClassificacaoProducao>> classificacoes = new TreeMap<FaseEventoArea, ArrayList<ClassificacaoProducao>>();
		
		for(int i = 0; i < lista.size(); i++){
			ClassificacaoProducao c = new ClassificacaoProducao();
			c.inicializaDados();
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			c.setId(parseLong(obj[j++]));
			c.getEstrato().setId(parseLong(obj[j++]));
			c.getEstrato().setSigla(parseString(obj[j++]));

			//Novos campos
			AddPrograma programa = new AddPrograma();
			programa.setCodigoPrograma(parseString(obj[j++]));
			programa.setNomePrograma(parseString(obj[j++]));
			
			c.getProducao().setAddPrograma(programa);
			AddProgramaIes programaIes = new AddProgramaIes();
			programaIes.setSiglaIes(parseString(obj[j++]));
			
			c.getProducao().setAddProgramaIes(programaIes);
			
			//Fim
			c.getProducao().setId(parseLong(obj[j++]));
			c.getProducao().setNome(parseString(obj[j++]));
			c.getProducao().setTipoProducao(parseString(obj[j++]));
			c.getProducao().setSubtipoProducao(parseString(obj[j++]));
			c.getProducao().setDataProducao(parseDate(obj[j++]));
			c.getFaseEvento().setId(parseLong(obj[j++]));
			c.getFaseEvento().inicializaDados();
			c.getFaseEvento().getArea().setId(parseLong(obj[j++]));
			c.getFaseEvento().getArea().setNome(parseString(obj[j++]));
			c.getFaseEvento().getEvento().setId(parseLong(obj[j++]));
			c.getFaseEvento().getEvento().setNome(parseString(obj[j++]));
			c.getFaseEvento().getEvento().setDataInicial(parseDate(obj[j++]));
			c.getFaseEvento().getEvento().setDataFinal(parseDate(obj[j++]));
			
			if(!classificacoes.containsKey(c.getFaseEvento()))
				classificacoes.put(c.getFaseEvento(), new ArrayList<ClassificacaoProducao>());
			
			classificacoes.get(c.getFaseEvento()).add(c);
		}
		
		return classificacoes;
	}	
	
	
	
	/**
	 * Responsável por realizar uma consulta geral das classificações das produções.
	 * 
	 * @param issn
	 * @param titulo
	 * @param estrato
	 * @param idEvento
	 * @param areas
	 * @return
	 */
	public List<ClassificacaoProducao> findGeralPublico(String titulo, String estrato, long idEvento, List<AreaAvaliacao> areas, Long idSubTipoProducao) {
		boolean whereTitulo = ValidatorUtil.isNotEmpty(titulo);
		boolean whereEstrato = ValidatorUtil.isNotEmpty(estrato);
		boolean whereSubTipoProducao = ValidatorUtil.isNotEmpty(idSubTipoProducao);

		String sql = "SELECT distinct fase.ID_EVENTO_CLASSIFICACAO,"
				+ "estrato.SG_ESTRATO, " 
				+ "producao.nm_producao, " 
				+ "area.NM_AREA_AVALIACAO, " 
				+ "tipoSituacao.NM_TP_SIT_FASE_EVENTO_AREA " 
				+ "FROM PPG_QUALIS.classificacao_producao classificacao "
				+ "INNER JOIN PPG_QUALIS.FASE_EVENTO_AREA fase ON fase.ID_FASE_EVENTO_AREA = classificacao.ID_EVENTO_AREA_AVALIACAO "
				+ "INNER JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = fase.ID_AREA_AVALIACAO "
				+ "INNER JOIN PPG_QUALIS.SITUACAO_FASE_EVENTO_AREA situacao ON situacao.ID_SITUACAO_FASE_EVENTO_AREA = fase.ID_SITUACAO_FASE_EVENTO_AREA "
				+ "INNER JOIN PPG_QUALIS.TIPO_SITUACAO_FASE_EVENTO_AREA tipoSituacao ON tipoSituacao.ID_TP_SIT_FASE_EVENTO_AREA = situacao.ID_TP_SIT_FASE_EVENTO_AREA "
				+ "INNER JOIN ppg_coleta.add_producao_intelectual producao ON producao.id_add_producao_intelectual = classificacao.id_add_producao_intelectual "				
				+ "JOIN PPG_QUALIS.ESTRATO estrato ON classificacao.ID_ESTRATO = estrato.ID_ESTRATO "
				+ "LEFT JOIN PPG_QUALIS.DOCUMENTO_CLASSIFICACAO doc "
				+ "	ON fase.id_fase_evento_area = doc.id_fase_evento_area "
				+ "WHERE fase.ID_EVENTO_CLASSIFICACAO = :idEvento "
				+ "AND tipoSituacao.ID_TP_SIT_FASE_EVENTO_AREA = :publicado ";
		
		if(isNotEmpty(areas))
			sql += "AND " + SQLUtil.gerarStringInPersistDB("area.ID_AREA_AVALIACAO", areas);

		if(whereTitulo)
			sql += " AND UPPER(producao.nm_producao) LIKE UPPER(:titulo) ";
		
		if(whereEstrato)
			sql += " AND UPPER(estrato.sg_estrato) LIKE UPPER(:estrato) ";
		
		if(whereSubTipoProducao)
			sql += " AND producao.id_subtipo_producao = :idSubTipoProducao ";

		sql += "ORDER BY area.nm_area_avaliacao, estrato.SG_ESTRATO, producao.nm_producao ";

		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idEvento", idEvento);
		q.setParameter("publicado", TipoSituacaoFaseEventoArea.PUBLICADO);
		
		if(whereTitulo)
			q.setParameter("titulo", "%" + titulo.toUpperCase().trim() + "%");
		
		if(whereEstrato)
			q.setParameter("estrato", "%" + estrato.toUpperCase().trim() + "%");
		
		if(whereSubTipoProducao)
			q.setParameter("idSubTipoProducao", idSubTipoProducao);

		@SuppressWarnings("unchecked")
		List<Object[]> resultado = q.getResultList();

		List<ClassificacaoProducao> classificacoes = new ArrayList<ClassificacaoProducao>();

		for(Object[] obj : resultado){
			int i = 0;

			ClassificacaoProducao c = new ClassificacaoProducao();
			c.inicializaDados();
			c.setProducao(new AddProducao());			
			c.setEstrato(new Estrato());
			c.setFaseEvento(new FaseEventoArea());
			c.getFaseEvento().setArea(new AreaAvaliacao());
			c.getFaseEvento().setSituacao(new SituacaoFaseEventoArea());
			c.getFaseEvento().getSituacao().setTipo(new TipoSituacaoFaseEventoArea());
            c.getFaseEvento().setId(parseLong(obj[i++]));
            String sigla = parseString(obj[i++]);

			if (ValidatorUtil.isNotEmpty(sigla))
				c.getEstrato().setSigla(sigla);
			else
				c.getEstrato().setSigla("-");
			c.getProducao().setNome(parseString(obj[i++]));
			c.getFaseEvento().getArea().setNome(parseString(obj[i++]));
			c.getFaseEvento().getSituacao().getTipo()
					.setNome(parseString(obj[i++]));
			

			classificacoes.add(c);
		}

		return classificacoes;
	}
	
	
	/**
	 * Responsável por gerar o relatório de histórico de classificações.
	 * 
	 * @param issn
	 * @param titulo
	 * @param idArea
	 * @param anoEvento
	 * @return
	 */
	public List<DadosRelatorioHistoricoClassificacaoProducao> relatorioHistoricoClassificacao(String titulo, long idArea, int anoEvento, long idTipoProducao){	
		boolean whereTitulo = ValidatorUtil.isNotEmpty(titulo);
		
		String hql = "SELECT classificacao.id_classificacao_producao, producao.id_add_producao_intelectual, " +
				"producao.nm_producao, estrato.sg_estrato, area.nm_area_avaliacao, EXTRACT(YEAR FROM evento.dt_fim_evento_classificacao) " +
				"FROM ppg_qualis.classificacao_producao classificacao " +
				"INNER JOIN ppg_qualis.fase_evento_area fase " +
				"	ON fase.id_fase_evento_area = classificacao.id_evento_area_avaliacao " +
				"INNER JOIN ppg_qualis.evento_classificacao evento " +
				"	ON evento.id_evento_classificacao = fase.id_evento_classificacao " +
				"INNER JOIN corporativo.area_avaliacao area " +
				"	ON area.id_area_avaliacao = fase.id_area_avaliacao " +
				"INNER JOIN ppg_qualis.situacao_fase_evento_area situacaoFase " +
				"	ON fase.id_situacao_fase_evento_area = situacaoFase.id_situacao_fase_evento_area " +
				"INNER JOIN ppg_coleta.add_producao_intelectual producao " +
				"	ON producao.id_add_producao_intelectual = classificacao.id_add_producao_intelectual " +				
				"LEFT JOIN ppg_qualis.estrato estrato " +
				"	ON classificacao.id_estrato = estrato.id_estrato " +
				"WHERE situacaoFase.id_tp_sit_fase_evento_area = :publicado " +
				"AND area.id_area_avaliacao = :idArea " +
				"AND evento.id_tp_producao = :idTipoProducao " +
				"AND (EXTRACT(YEAR FROM evento.dt_fim_evento_classificacao) >= :anoInicio " +
				"		AND EXTRACT(YEAR FROM evento.dt_fim_evento_classificacao) <= :anoFim) ";
		
		if(whereTitulo)
			hql += "AND UPPER(producao.nm_producao) LIKE UPPER(:titulo) ";
		
		hql += "ORDER BY producao.nm_producao, area.nm_area_avaliacao";
		
		Query q = getEntityManager().createNativeQuery(hql);
		q.setParameter("publicado", TipoSituacaoFaseEventoArea.PUBLICADO);
		q.setParameter("idArea", idArea);
		q.setParameter("idTipoProducao", idTipoProducao);
		q.setParameter("anoInicio", anoEvento - 4);
		q.setParameter("anoFim", anoEvento);
		
		if(whereTitulo)
			q.setParameter("titulo", "%"+titulo.toUpperCase().trim()+"%");
		
		@SuppressWarnings("unchecked")
		List<Object[]> resultado = q.getResultList();
		
		List<DadosRelatorioHistoricoClassificacaoProducao> historico = new ArrayList<DadosRelatorioHistoricoClassificacaoProducao>();
		
		for(Object[] obj : resultado){
			int i = 1;
			
			DadosRelatorioHistoricoClassificacaoProducao dado = new DadosRelatorioHistoricoClassificacaoProducao();						
			
			long idAddProd = ((BigDecimal)obj[i++]).longValue();
			String tituloPadronizado = (String)obj[i++];			
			String sigla = (String)obj[i++];
			String nomeArea = (String)obj[i++];
			int anoBase = ((BigDecimal)obj[i++]).intValue();
						
			dado.getProducao().setId(idAddProd);
			dado.getProducao().setNome(tituloPadronizado);			
			dado.setArea(nomeArea);
						
			if(!historico.contains(dado))
				historico.add(dado);
			
			if(anoBase == anoEvento)
				historico.get(historico.indexOf(dado)).setEstrato1(sigla);
			else if(anoBase == anoEvento -1)
				historico.get(historico.indexOf(dado)).setEstrato2(sigla);
			else if(anoBase == anoEvento -2)
				historico.get(historico.indexOf(dado)).setEstrato3(sigla);
			else if(anoBase == anoEvento-3)
				historico.get(historico.indexOf(dado)).setEstrato4(sigla);
			else if(anoBase == anoEvento-4)
				historico.get(historico.indexOf(dado)).setEstrato5(sigla);
		}
		
		return historico;
	}
	
	/**
	 * Responsável por recuperar os autores da produções informadas.
	 * 
	 * @KeyMap idProducao
	 * 
	 * @param producoes
	 * @return
	 */
	public Map<Long, List<AddAutorProducao>> findAutoresProducao(List<Long> producoes){
				 
		String sql = " SELECT addAutor.id_add_producao_intelectual, " +
			 	 " addAutor.id_add_autor_producao, addAutor.nr_ordem, addAutor.NM_AUTOR, " +
			 	 " addDocente.id_add_docente as id_add_doc_ban, addDocente.nm_docente as nm_add_doc_ban, " +
			 	 " addParticipante.id_add_participante_externo as id_add_part_ban, addParticipante.nm_participante_externo as nm_add_part_ban, " +
			 	 " addDiscente.id_add_discente as id_add_dis_ban, addDiscente.nm_discente as nm_add_dis_ban, addDiscente.NM_GRAU_ACADEMICO as nm_nivel_dis " + 
			 	 
			 	 " FROM ppg_coleta.add_producao_autor addAutor " +
				 " LEFT JOIN ppg_coleta.add_docente addDocente ON addDocente.id_add_docente = addAutor.id_add_docente " +
				 " LEFT JOIN ppg_coleta.add_discente addDiscente ON addDiscente.id_add_discente = addAutor.id_add_discente " +
				 " LEFT JOIN ppg_coleta.add_participante_externo addParticipante ON addParticipante.id_add_participante_externo = addAutor.id_add_participante_externo " +
				 
				 " WHERE " + SQLUtil.gerarStringIn("addAutor.id_add_producao_intelectual", producoes) +
				 " ORDER BY addAutor.id_add_producao_intelectual, addAutor.nr_ordem ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		HashMap<Long, List<AddAutorProducao>> mapAutores = new HashMap<Long, List<AddAutorProducao>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			long idAddProducao = parseLong(obj[i++]);
			
			AddAutorProducao addAutor = new AddAutorProducao();
			addAutor.setId(parseLong(obj[i++]));
			addAutor.setNumeroOrdem(parseLong(obj[i++]));
			addAutor.setNomeAutor(parseString(obj[i++]));
			addAutor.setAddDocente(new AddDocente(parseLong(obj[i++])));
			addAutor.getAddDocente().setNome(parseString(obj[i++]));
			addAutor.setAddParticipante(new AddParticipanteExterno(parseLong(obj[i++])));
			addAutor.getAddParticipante().setNome(parseString(obj[i++]));
			addAutor.setAddDiscente(new AddDiscente(parseLong(obj[i++])));
			addAutor.getAddDiscente().setNome(parseString(obj[i++]));
			addAutor.getAddDiscente().setNmGrauAcademico(parseString(obj[i++]));
												
			if(!mapAutores.containsKey(idAddProducao))
				mapAutores.put(idAddProducao, new ArrayList<AddAutorProducao>());
			
			List<AddAutorProducao> listaAutor = mapAutores.get(idAddProducao);
			if(!listaAutor.contains(addAutor))
				listaAutor.add(addAutor);
						
		}
		
		return mapAutores;
	}
	
}