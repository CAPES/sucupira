package br.gov.capes.sucupira.qualis.dao;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.qualis.dominio.ClassificacaoVeiculo;
import br.gov.capes.sucupira.qualis.dominio.Estrato;
import br.gov.capes.sucupira.qualis.dominio.FaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.IdentificadorVeiculo;
import br.gov.capes.sucupira.qualis.dominio.SituacaoFaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.SugestaoClassificacaoVeiculo;
import br.gov.capes.sucupira.qualis.dominio.TipoSituacaoFaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.VeiculoPublicacao;
import br.gov.capes.sucupira.qualis.relatorio.DadosRelatorioHistoricoClassificacao;

/**
 * Responsável realizar as consultas que diz respeito às classificações de veículos.
 *
 * @author Thalisson Muriel
 *
 */
public class ClassificacaoVeiculoDao extends GenericDao{
	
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
	public List<ClassificacaoVeiculo> findGeral(String issn, String titulo, Long idEstrato, Boolean periodico, long idArea, long idEvento, long idSubtipoProducao, Collection<Long> idSituacoes,  boolean trazerApenasPontaDaUnificacao, List<Long> idsVeiculosUnificados,  PaginacaoListagem paginacao){
		boolean whereIssn = (issn != null && !issn.isEmpty() ? true : false);
		boolean whereTitulo = (titulo != null && !titulo.isEmpty() ? true : false);
		boolean whereArea = (idArea > 0 ? true : false);
		boolean whereEvento = (idEvento > 0 ? true : false);
		boolean whereTipoProducao = (idSubtipoProducao > 0 ? true : false);
		boolean whereEstrato = (idEstrato != null ? true : false);
		boolean whereUnificados = !idsVeiculosUnificados.isEmpty();
		
		String select = "SELECT /*+PARALLEL(optimizer_index_caching,20)*/ classificacao.id_classificacao_veiculo, classificacao.in_periodico, subtipoProducao.id_tp_subtp_producao, subtipoProducao.nm_tp_subtp_producao, " +
				"faseEventoArea.id_fase_evento_area, faseEventoArea.id_evento_classificacao, faseEventoArea.id_area_avaliacao, situacao.id_situacao_fase_evento_area, " +
				"situacao.id_tp_sit_fase_evento_area, COALESCE(estrato.id_estrato, 0), COALESCE(estrato.sg_estrato, ' '), COALESCE(estrato.nr_estrato, 0), " +
				"veiculo.id_veiculo_publicacao, veiculo.ds_titulo_padronizado, identificador.id_identificador_veiculo, identificador.cd_identificador_veiculo, " +
				"iL.id_identificador_veiculo AS idIssnL, iL.cd_identificador_veiculo AS IssnL, COALESCE(classificacao.id_veiculo_unificado, 0) AS idVeiculoUnificado ";
		
		String sql = "FROM ppg_qualis.fase_evento_area faseEventoArea " +
				"JOIN ppg_qualis.classificacao_veiculo classificacao " +
				"	ON faseEventoArea.id_area_avaliacao = :idArea " +
				"	 AND faseEventoArea.id_evento_classificacao = :idEvento " +
				"	 AND faseEventoArea.id_fase_evento_area = classificacao.id_evento_area_avaliacao " +
				"JOIN ppg_qualis.situacao_fase_evento_area situacao " +
				"	ON faseEventoArea.id_situacao_fase_evento_area = situacao.id_situacao_fase_evento_area " +
				"JOIN ppg_qualis.acesso_veiculo_publicacao acesso " +
				"	ON faseEventoArea.id_fase_evento_area = acesso.id_evento_area_avaliacao " +
				"	 AND acesso.id_veiculo_publicacao = classificacao.id_veiculo_publicacao " +
				"JOIN ppg_qualis.veiculo_publicacao veiculo " +
				"	ON classificacao.id_veiculo_publicacao = veiculo.id_veiculo_publicacao " +
				"JOIN ppg_online.tp_subtp_producao subtipoProducao " +
				"	ON veiculo.id_tp_subtp_producao = subtipoProducao.id_tp_subtp_producao " +
				"LEFT JOIN ppg_qualis.identificador_veiculo identificador " +
				"	ON identificador.id_identificador_veiculo = veiculo.id_identificador_veiculo " +
				"LEFT JOIN ppg_qualis.identificador_veiculo iL " +
				"	ON iL.id_identificador_veiculo = veiculo.id_identificador_veiculo_l " +
				"LEFT JOIN ppg_qualis.estrato estrato " +
				"	ON classificacao.id_estrato = estrato.id_estrato " +
				"WHERE " + SQLUtil.gerarStringIn("situacao.id_tp_sit_fase_evento_area", idSituacoes) +
				"AND acesso.in_acesso_coordenador = :acessoCoordenador ";
		
		if(trazerApenasPontaDaUnificacao && !whereIssn && !whereTitulo) 
			sql += " AND classificacao.id_veiculo_unificado is null ";
		
		if(whereUnificados)
			sql += " AND " + SQLUtil.gerarStringIn("veiculo.id_veiculo_publicacao", idsVeiculosUnificados);
		
		if(whereIssn)
			sql += "AND UPPER(identificador.cd_identificador_veiculo) LIKE UPPER(:issn) ";
		
		if(whereTitulo)
			sql += "AND UPPER(veiculo.ds_titulo_padronizado) LIKE UPPER(:titulo) ";
		
		if(whereTipoProducao)
			sql += "AND subtipoProducao.id_tp_subtp_producao = :idSubtipoProducao ";
		
		if(whereEstrato){
			if(idEstrato > 0)
				sql += "AND classificacao.in_periodico = 1 AND estrato.id_estrato = :idEstrato ";
			else
				sql += "AND classificacao.in_periodico = 1 AND estrato.id_estrato IS NULL ";
		}
		
		if(periodico != null)
			sql += "AND classificacao.in_periodico = :periodico ";
		
		sql += "ORDER BY veiculo.ds_titulo_padronizado, veiculo.id_veiculo_publicacao ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		q.setParameter("acessoCoordenador", Boolean.TRUE);
		q.setParameter("idArea", idArea);
		q.setParameter("idEvento", idEvento);
		
		if(whereIssn)
			q.setParameter("issn", "%"+issn.trim()+"%");
		
		if(whereTitulo)
			q.setParameter("titulo", "%"+titulo.toUpperCase().trim()+"%");
		
		if(whereTipoProducao)
			q.setParameter("idSubtipoProducao", idSubtipoProducao);
		
		if(whereEstrato && idEstrato > 0)
			q.setParameter("idEstrato", idEstrato);
		
		if(periodico != null)
			q.setParameter("periodico", periodico);
		
		if(paginacao != null){
			String countSql = ("SELECT /*+PARALLEL(optimizer_index_caching,20)*/ COUNT(DISTINCT classificacao.id_classificacao_veiculo) " + sql);
			
			Query count = getEntityManager().createNativeQuery(countSql);
			count.setParameter("acessoCoordenador", Boolean.TRUE);
			
			if(whereIssn)
				count.setParameter("issn", "%"+issn.trim()+"%");
			
			if(whereTitulo)
				count.setParameter("titulo", "%"+titulo.toUpperCase().trim()+"%");
			
			if(whereArea)
				count.setParameter("idArea", idArea);
			
			if(whereEvento)
				count.setParameter("idEvento", idEvento);
			
			if(whereTipoProducao)
				count.setParameter("idSubtipoProducao", idSubtipoProducao);
			
			if(whereEstrato && idEstrato > 0)
				count.setParameter("idEstrato", idEstrato);
			
			if(periodico != null)
				count.setParameter("periodico", periodico);
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<ClassificacaoVeiculo> classificacoes = new ArrayList<ClassificacaoVeiculo>();
		
		for(int i = 0; i < lista.size(); i++){
			ClassificacaoVeiculo classificacao = new ClassificacaoVeiculo();
			classificacao.inicializaDados();
			classificacao.getVeiculo().inicializaDados();
			classificacao.setVeiculoUnificado(new VeiculoPublicacao());
			classificacao.getVeiculoUnificado().setClassificacao(new ClassificacaoVeiculo());
			classificacao.getFaseEvento().inicializaDados();
			classificacao.getFaseEvento().getSituacao().setTipo(new TipoSituacaoFaseEventoArea());
			classificacao.setSugestoesClassificacao(new ArrayList<SugestaoClassificacaoVeiculo>());
			
			SugestaoClassificacaoVeiculo sugestao = new SugestaoClassificacaoVeiculo();
			sugestao.inicializaDados();
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			classificacao.setId(parseLong(obj[j++]));
			classificacao.setPeriodico(parseBoolean(obj[j++]));
			classificacao.getSubtipoProducao().setId(parseLong(obj[j++]));
			classificacao.getSubtipoProducao().setNome(parseString(obj[j++]));
			classificacao.getFaseEvento().setId(parseLong(obj[j++]));
			classificacao.getFaseEvento().getEvento().setId(parseLong(obj[j++]));
			classificacao.getFaseEvento().getArea().setId(parseLong(obj[j++]));
			classificacao.getFaseEvento().getSituacao().setId(parseLong(obj[j++]));
			classificacao.getFaseEvento().getSituacao().getTipo().setId(parseLong(obj[j++]));
			classificacao.getEstrato().setId(parseLong(obj[j++]));
			classificacao.getEstrato().setSigla(parseString(obj[j++]));
			classificacao.getEstrato().setValor(parseInteger(obj[j++]));
			classificacao.getVeiculo().setId(parseLong(parseLong(obj[j++])));
			classificacao.getVeiculo().setTitulo(parseString(obj[j++]));
			classificacao.getVeiculo().getIdentificador().setId(parseLong(obj[j++]));
			classificacao.getVeiculo().getIdentificador().setCodigo(parseString(obj[j++]));
			classificacao.getVeiculo().getIdentificadorL().setId(parseLong(obj[j++]));
			classificacao.getVeiculo().getIdentificadorL().setCodigo(parseString(obj[j++]));
			classificacao.getVeiculoUnificado().setId(parseLong(obj[j++]));
			
			classificacao.getVeiculo().setClassificacao(classificacao);
			
			classificacoes.add(classificacao);
		}
		
		if(!classificacoes.isEmpty()){
			Map<ClassificacaoVeiculo, List<SugestaoClassificacaoVeiculo>> mapaClassificacaoSugestao = findSugestoesByClassificacao(classificacoes);
			if(ValidatorUtil.isNotEmpty(mapaClassificacaoSugestao)){
				for(ClassificacaoVeiculo c : classificacoes){
					List<SugestaoClassificacaoVeiculo> sugestoes = mapaClassificacaoSugestao.get(c);
					if(ValidatorUtil.isNotEmpty(sugestoes))
						c.setSugestoesClassificacao(sugestoes);
				}
			}
		}
		
		return classificacoes;
	}
	
	public List<ClassificacaoVeiculo> findClassificacoesVeiculosUnificados(String issn, String titulo, Long idEstrato, Boolean periodico, long idArea, long idEvento, long idSubtipoProducao, Collection<Long> idSituacoes){
		boolean whereIssn = (issn != null && !issn.isEmpty() ? true : false);
		boolean whereTitulo = (titulo != null && !titulo.isEmpty() ? true : false);		
		boolean whereTipoProducao = (idSubtipoProducao > 0 ? true : false);
		boolean whereEstrato = (idEstrato != null ? true : false);
		
		String select = "SELECT /*+PARALLEL(optimizer_index_caching,20)*/ classificacao.id_classificacao_veiculo, classificacao.in_periodico, subtipoProducao.id_tp_subtp_producao, subtipoProducao.nm_tp_subtp_producao, " +
				"faseEventoArea.id_fase_evento_area, faseEventoArea.id_evento_classificacao, faseEventoArea.id_area_avaliacao, situacao.id_situacao_fase_evento_area, " +
				"situacao.id_tp_sit_fase_evento_area, COALESCE(estrato.id_estrato, 0), COALESCE(estrato.sg_estrato, ' '), COALESCE(estrato.nr_estrato, 0), " +
				"veiculo.id_veiculo_publicacao, veiculo.ds_titulo_padronizado, identificador.id_identificador_veiculo, identificador.cd_identificador_veiculo, " +
				"iL.id_identificador_veiculo AS idIssnL, classificacao.cd_identificador_veiculo_l AS IssnL, COALESCE(classificacao.id_veiculo_unificado, 0) AS idVeiculoUnificado ";
		
		String sql = "FROM ppg_qualis.fase_evento_area faseEventoArea " +
				"JOIN ppg_qualis.classificacao_veiculo classificacao " +
				"	ON faseEventoArea.id_area_avaliacao = :idArea " +
				"	 AND faseEventoArea.id_evento_classificacao = :idEvento " +
				"	 AND faseEventoArea.id_fase_evento_area = classificacao.id_evento_area_avaliacao " +
				"JOIN ppg_qualis.situacao_fase_evento_area situacao " +
				"	ON faseEventoArea.id_situacao_fase_evento_area = situacao.id_situacao_fase_evento_area " +
				"JOIN ppg_qualis.acesso_veiculo_publicacao acesso " +
				"	ON faseEventoArea.id_fase_evento_area = acesso.id_evento_area_avaliacao " +
				"	 AND acesso.id_veiculo_publicacao = classificacao.id_veiculo_publicacao " +
				"JOIN ppg_qualis.veiculo_publicacao veiculo " +
				"	ON classificacao.id_veiculo_publicacao = veiculo.id_veiculo_publicacao " +
				"JOIN ppg_online.tp_subtp_producao subtipoProducao " +
				"	ON veiculo.id_tp_subtp_producao = subtipoProducao.id_tp_subtp_producao " +
				"LEFT JOIN ppg_qualis.identificador_veiculo identificador " +
				"	ON identificador.id_identificador_veiculo = veiculo.id_identificador_veiculo " +
				"LEFT JOIN ppg_qualis.identificador_veiculo iL " +
				"	ON iL.id_identificador_veiculo = veiculo.id_identificador_veiculo_l " +
				"LEFT JOIN ppg_qualis.estrato estrato " +
				"	ON classificacao.id_estrato = estrato.id_estrato " +
				"WHERE " + SQLUtil.gerarStringIn("situacao.id_tp_sit_fase_evento_area", idSituacoes) +
				"AND acesso.in_acesso_coordenador = :acessoCoordenador " +
				"AND classificacao.id_veiculo_unificado is not null ";
		
		if(whereIssn)
			sql += "AND UPPER(identificador.cd_identificador_veiculo) = UPPER(:issn) ";
		
		if(whereTitulo)
			sql += "AND UPPER(veiculo.ds_titulo_padronizado) LIKE UPPER(:titulo) ";
		
		if(whereTipoProducao)
			sql += "AND subtipoProducao.id_tp_subtp_producao = :idSubtipoProducao ";
		
		if(whereEstrato){
			if(idEstrato > 0)
				sql += "AND classificacao.in_periodico = 1 AND estrato.id_estrato = :idEstrato ";
			else
				sql += "AND classificacao.in_periodico = 1 AND estrato.id_estrato IS NULL ";
		}
		
		if(periodico != null)
			sql += "AND classificacao.in_periodico = :periodico ";
		
		sql += "ORDER BY veiculo.ds_titulo_padronizado, veiculo.id_veiculo_publicacao ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		q.setParameter("acessoCoordenador", Boolean.TRUE);
		q.setParameter("idArea", idArea);
		q.setParameter("idEvento", idEvento);
		
		if(whereIssn)
			q.setParameter("issn", issn.trim());
		
		if(whereTitulo)
			q.setParameter("titulo", "%"+titulo.toUpperCase().trim()+"%");
		
		if(whereTipoProducao)
			q.setParameter("idSubtipoProducao", idSubtipoProducao);
		
		if(whereEstrato && idEstrato > 0)
			q.setParameter("idEstrato", idEstrato);
		
		if(periodico != null)
			q.setParameter("periodico", periodico);
		
			
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<ClassificacaoVeiculo> classificacoes = new ArrayList<ClassificacaoVeiculo>();
		
		for(int i = 0; i < lista.size(); i++){
			ClassificacaoVeiculo classificacao = new ClassificacaoVeiculo();
			classificacao.inicializaDados();
			classificacao.getVeiculo().inicializaDados();
			classificacao.setVeiculoUnificado(new VeiculoPublicacao());
			classificacao.getVeiculoUnificado().setClassificacao(new ClassificacaoVeiculo());
			classificacao.getFaseEvento().inicializaDados();
			classificacao.getFaseEvento().getSituacao().setTipo(new TipoSituacaoFaseEventoArea());
			classificacao.setSugestoesClassificacao(new ArrayList<SugestaoClassificacaoVeiculo>());
			
			SugestaoClassificacaoVeiculo sugestao = new SugestaoClassificacaoVeiculo();
			sugestao.inicializaDados();
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			classificacao.setId(parseLong(obj[j++]));
			classificacao.setPeriodico(parseBoolean(obj[j++]));
			classificacao.getSubtipoProducao().setId(parseLong(obj[j++]));
			classificacao.getSubtipoProducao().setNome(parseString(obj[j++]));
			classificacao.getFaseEvento().setId(parseLong(obj[j++]));
			classificacao.getFaseEvento().getEvento().setId(parseLong(obj[j++]));
			classificacao.getFaseEvento().getArea().setId(parseLong(obj[j++]));
			classificacao.getFaseEvento().getSituacao().setId(parseLong(obj[j++]));
			classificacao.getFaseEvento().getSituacao().getTipo().setId(parseLong(obj[j++]));
			classificacao.getEstrato().setId(parseLong(obj[j++]));
			classificacao.getEstrato().setSigla(parseString(obj[j++]));
			classificacao.getEstrato().setValor(parseInteger(obj[j++]));
			classificacao.getVeiculo().setId(parseLong(parseLong(obj[j++])));
			classificacao.getVeiculo().setTitulo(parseString(obj[j++]));
			classificacao.getVeiculo().getIdentificador().setId(parseLong(obj[j++]));
			classificacao.getVeiculo().getIdentificador().setCodigo(parseString(obj[j++]));
			classificacao.getVeiculo().getIdentificadorL().setId(parseLong(obj[j++]));
			classificacao.getVeiculo().getIdentificadorL().setCodigo(parseString(obj[j++]));
			classificacao.getVeiculoUnificado().setId(parseLong(obj[j++]));
			
			classificacao.getVeiculo().setClassificacao(classificacao);
			
			classificacoes.add(classificacao);
		}
		
		if(!classificacoes.isEmpty()){
			Map<ClassificacaoVeiculo, List<SugestaoClassificacaoVeiculo>> mapaClassificacaoSugestao = findSugestoesByClassificacao(classificacoes);
			if(ValidatorUtil.isNotEmpty(mapaClassificacaoSugestao)){
				for(ClassificacaoVeiculo c : classificacoes){
					List<SugestaoClassificacaoVeiculo> sugestoes = mapaClassificacaoSugestao.get(c);
					if(ValidatorUtil.isNotEmpty(sugestoes))
						c.setSugestoesClassificacao(sugestoes);
				}
			}
		}
		
		return classificacoes;
	}
	
	
	/**
	 * Retorna as sugestões das classificação de veículos, agrupado pela classificação.
	 * 
	 * @param classificacoes
	 * @return
	 */
	public Map<ClassificacaoVeiculo, List<SugestaoClassificacaoVeiculo>> findSugestoesByClassificacao(Collection<ClassificacaoVeiculo> classificacoes){
		String sql = "SELECT /*+PARALLEL(optimizer_index_caching,20)*/ DISTINCT s.id_sugestao_classificacao_veic, " +
				"e.id_estrato, e.nr_estrato, e.sg_estrato, s.id_classificacao_veiculo " +
				"FROM ppg_qualis.sugestao_classificacao_veiculo s " +
				"JOIN ppg_qualis.comissao_clientela_qualis c " +
				"	ON s.id_comissao_clientela_qualis = c.id_comissao_clientela_qualis " +
				"JOIN ppg_qualis.estrato e " +
				"	ON s.id_estrato = e.id_estrato " +
				"WHERE c.in_acesso = :acessoPermitido " +
				"AND " + SQLUtil.gerarStringInPersistDB("s.id_classificacao_veiculo", classificacoes);
		
		Query query = getEntityManager().createNativeQuery(sql);
		query.setParameter("acessoPermitido", Boolean.TRUE);
		
		Map<ClassificacaoVeiculo, List<SugestaoClassificacaoVeiculo>> mapa = new HashMap<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = query.getResultList();
		for(Object[] obj : lista){
			int j = 0;
			
			SugestaoClassificacaoVeiculo sugestao = new SugestaoClassificacaoVeiculo();
			sugestao.inicializaDados();
			
			sugestao.setId(parseLong(obj[j++]));
			sugestao.getEstrato().setId(parseLong(obj[j++]));
			sugestao.getEstrato().setValor(parseInteger(obj[j++]));
			sugestao.getEstrato().setSigla(parseString(obj[j++]));
			sugestao.getClassificacao().setId(parseLong(obj[j++]));
			
			if(!mapa.containsKey(sugestao.getClassificacao()))
				mapa.put(sugestao.getClassificacao(), new ArrayList<SugestaoClassificacaoVeiculo>());
			
			mapa.get(sugestao.getClassificacao()).add(sugestao);
		}
		
		return mapa;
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
	public List<DadosRelatorioHistoricoClassificacao> relatorioHistoricoClassificacao(String issn, String titulo, long idArea, int anoEvento, long idTipoProducao){	
		boolean whereIssn = ValidatorUtil.isNotEmpty(issn);
		boolean whereTitulo = ValidatorUtil.isNotEmpty(titulo);
		
		String hql = "SELECT classificacao.id_classificacao_veiculo, veiculo.id_veiculo_publicacao, " +
				"veiculo.ds_titulo_padronizado, identificador.cd_identificador_veiculo, " +
				"estrato.sg_estrato, area.nm_area_avaliacao, evento.an_referencia " +
				"FROM ppg_qualis.classificacao_veiculo classificacao " +
				"INNER JOIN ppg_qualis.fase_evento_area fase " +
				"	ON fase.id_fase_evento_area = classificacao.id_evento_area_avaliacao " +
				"INNER JOIN ppg_qualis.evento_classificacao evento " +
				"	ON evento.id_evento_classificacao = fase.id_evento_classificacao " +
				"		AND evento.an_referencia IS NOT NULL " +
				"INNER JOIN corporativo.area_avaliacao area " +
				"	ON area.id_area_avaliacao = fase.id_area_avaliacao " +
				"INNER JOIN ppg_qualis.situacao_fase_evento_area situacaoFase " +
				"	ON fase.id_situacao_fase_evento_area = situacaoFase.id_situacao_fase_evento_area " +
				"INNER JOIN ppg_qualis.veiculo_publicacao veiculo " +
				"	ON veiculo.id_veiculo_publicacao = classificacao.id_veiculo_publicacao " +
				"LEFT JOIN ppg_qualis.identificador_veiculo identificador " +
				"	ON identificador.id_identificador_veiculo = veiculo.id_identificador_veiculo " +
				"LEFT JOIN ppg_qualis.estrato estrato " +
				"	ON classificacao.id_estrato = estrato.id_estrato " +
				"WHERE situacaoFase.id_tp_sit_fase_evento_area = :publicado " +
				"AND area.id_area_avaliacao = :idArea " +
				"AND evento.id_tp_producao = :idTipoProducao " +
				"AND (evento.an_referencia >= :anoInicio AND evento.an_referencia <= :anoFim) ";
		
		if(whereIssn)
			hql += "AND UPPER(identificador.cd_identificador_veiculo) LIKE UPPER(:issn) ";
		
		if(whereTitulo)
			hql += "AND UPPER(veiculo.ds_titulo_padronizado) LIKE UPPER(:titulo) ";
		
		hql += "ORDER BY veiculo.ds_titulo_padronizado, area.nm_area_avaliacao, evento.id_evento_classificacao";
		
		Query q = getEntityManager().createNativeQuery(hql);
		q.setParameter("publicado", TipoSituacaoFaseEventoArea.PUBLICADO);
		q.setParameter("idArea", idArea);
		q.setParameter("idTipoProducao", idTipoProducao);
		q.setParameter("anoInicio", anoEvento - 4);
		q.setParameter("anoFim", anoEvento);
		
		if(whereIssn)
			q.setParameter("issn", "%"+issn.toUpperCase().trim()+"%");
		
		if(whereTitulo)
			q.setParameter("titulo", "%"+titulo.toUpperCase().trim()+"%");
		
		@SuppressWarnings("unchecked")
		List<Object[]> resultado = q.getResultList();
		
		List<DadosRelatorioHistoricoClassificacao> historico = new ArrayList<DadosRelatorioHistoricoClassificacao>();
		
		for(Object[] obj : resultado){
			int i = 1;
			
			DadosRelatorioHistoricoClassificacao dado = new DadosRelatorioHistoricoClassificacao();						
			
			long idVeiculo = parseLong(obj[i++]);
			String tituloPadronizado = parseString(obj[i++]);
			String codigo = parseString(obj[i] == null ? "" : obj[i]);
			i++;
			String sigla = parseString(obj[i] == null ? "" : obj[i]);
			i++;
			String nomeArea = parseString(obj[i++]);
			int anoBase = parseInteger(obj[i++]);
			
			dado.getVeiculo().setId(idVeiculo);
			dado.getVeiculo().setTitulo(tituloPadronizado);
			dado.getVeiculo().getIdentificador().setCodigo(codigo.trim());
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
	 * Recupera uma mapa de veículos de publicação e classificação de veículos de acordo com uma fase (evento/área).
	 * 
	 * @param idFaseEventoArea
	 * @return
	 */
	public Map<VeiculoPublicacao, ClassificacaoVeiculo> findMapaVeiculosClassificacao(long idFaseEventoArea){
		String hql = "SELECT c.id_classificacao_veiculo, c.id_veiculo_publicacao " +
				"FROM ppg_qualis.classificacao_veiculo c " +
				"WHERE c.id_evento_area_avaliacao = :idFaseEventoArea";
		
		Query q = getEntityManager().createNativeQuery(hql);
		q.setParameter("idFaseEventoArea", idFaseEventoArea);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<VeiculoPublicacao, ClassificacaoVeiculo> mapaVeiculosClassificacao = new HashMap<VeiculoPublicacao, ClassificacaoVeiculo>();
		
		for(int i = 0; i < lista.size(); i++){
			VeiculoPublicacao v = new VeiculoPublicacao();
			ClassificacaoVeiculo c = new ClassificacaoVeiculo();
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			c.setId(parseLong(obj[j++]));
			v.setId(parseLong(obj[j++]));
			
			mapaVeiculosClassificacao.put(v, c);
		}
		
		return mapaVeiculosClassificacao;
	}
	
	/**
	 * 
	 */
	public List<ClassificacaoVeiculo> findIdsByFaseVeiculos(long idFaseEventoArea, Collection<VeiculoPublicacao> veiculos){
		String hql = "SELECT classificacao.id " +
				"FROM ClassificacaoVeiculo classificacao " +
				"WHERE classificacao.faseEvento.id = :idFaseEventoArea " +
				"AND " + SQLUtil.gerarStringInPersistDB("classificacao.veiculo.id", veiculos);
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idFaseEventoArea", idFaseEventoArea);
		
		@SuppressWarnings("unchecked")
		List<Long> lista = q.getResultList();
		
		List<ClassificacaoVeiculo> idsClassificacoes = new ArrayList<ClassificacaoVeiculo>();
		
		for(Long id : lista){
			ClassificacaoVeiculo c = new ClassificacaoVeiculo();
			c.setId(id);
			idsClassificacoes.add(c);
		}
		
		return idsClassificacoes;
	}
	
	public List<ClassificacaoVeiculo> findIdsByEventoAreas(long idEvento, long idArea){
		AreaAvaliacao area = new AreaAvaliacao(idArea);
		
		Collection<AreaAvaliacao> areas = new ArrayList<AreaAvaliacao>();
		areas.add(area);
		
		return findIdsByEventoAreas(idEvento, areas);
	}
	
	public List<ClassificacaoVeiculo> findIdsByEventoAreas(long idEvento, Collection<AreaAvaliacao> areas){
		String hql = "SELECT classificacao.id " +
				"FROM ClassificacaoVeiculo classificacao " +
				"WHERE classificacao.faseEvento.evento.id = :idEvento " +
				"AND " + SQLUtil.gerarStringInPersistDB("classificacao.faseEvento.area.id", areas);
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idEvento", idEvento);
		
		@SuppressWarnings("unchecked")
		List<Long> lista = q.getResultList();
		
		List<ClassificacaoVeiculo> idsClassificacoes = new ArrayList<ClassificacaoVeiculo>();
		
		for(Long id : lista){
			ClassificacaoVeiculo c = new ClassificacaoVeiculo();
			c.setId(id);
			idsClassificacoes.add(c);
		}
		
		return idsClassificacoes;
	}
	
	/**
	 * 
	 * @param idEvento
	 * @param areas
	 * @return
	 */
	public Map<FaseEventoArea, ArrayList<ClassificacaoVeiculo>> findClassificacoesGroupByFaseEventoArea(long idEvento, Collection<AreaAvaliacao> areas){
		String sql = "SELECT c.id_classificacao_veiculo, estrato.id_estrato, estrato.sg_estrato, " +
				"v.id_veiculo_publicacao, v.ds_titulo_padronizado, c.ds_titulo_veiculo, i.id_identificador_veiculo, " +
				"i.cd_identificador_veiculo, c.cd_identificador_veiculo as issn, f.id_fase_evento_area, a.id_area_avaliacao, " +
				"a.nm_area_avaliacao, e.id_evento_classificacao, e.nm_evento_classificacao, " +
				"e.dt_inicio_evento_classificacao, e.dt_fim_evento_classificacao " +
				"FROM ppg_qualis.classificacao_veiculo c " +
				"JOIN ppg_qualis.estrato estrato " +
				"	ON c.id_estrato = estrato.id_estrato " +
				"JOIN ppg_qualis.veiculo_publicacao v " +
				"	ON c.id_veiculo_publicacao = v.id_veiculo_publicacao " +
				"LEFT JOIN ppg_qualis.identificador_veiculo i " +
				"	ON v.id_identificador_veiculo = i.id_identificador_veiculo " +
				"JOIN ppg_qualis.fase_evento_area f " +
				"	ON c.id_evento_area_avaliacao = f.id_fase_evento_area " +
				"JOIN ppg_qualis.situacao_fase_evento_area s " +
				"	ON f.id_situacao_fase_evento_area = s.id_situacao_fase_evento_area " +
				"JOIN ppg_qualis.evento_classificacao e " +
				"	ON f.id_evento_classificacao = e.id_evento_classificacao " +
				"JOIN corporativo.area_avaliacao a " +
				"	ON f.id_area_avaliacao = a.id_area_avaliacao " +
				"WHERE c.in_periodico = :periodico " +
				"AND s.id_tp_sit_fase_evento_area = :publicada " +
				"AND e.id_evento_classificacao = :idEvento " +
				"AND " + SQLUtil.gerarStringInPersistDB("a.id_area_avaliacao", areas) + 
				"ORDER BY a.nm_area_avaliacao, v.ds_titulo_padronizado";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("periodico", Boolean.TRUE);
		q.setParameter("publicada", TipoSituacaoFaseEventoArea.PUBLICADO);
		q.setParameter("idEvento", idEvento);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		SortedMap<FaseEventoArea, ArrayList<ClassificacaoVeiculo>> classificacoes = new TreeMap<FaseEventoArea, ArrayList<ClassificacaoVeiculo>>();
		
		for(int i = 0; i < lista.size(); i++){
			ClassificacaoVeiculo c = new ClassificacaoVeiculo();
			c.inicializaDados();
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			c.setId(parseLong(obj[j++]));
			c.getEstrato().setId(parseLong(obj[j++]));
			c.getEstrato().setSigla(parseString(obj[j++]));
			c.getVeiculo().setId(parseLong(obj[j++]));
			c.getVeiculo().setTitulo(parseString(obj[j++]));
			c.setTituloVeiculo(parseString(obj[j++]));
			c.getVeiculo().setIdentificador(new IdentificadorVeiculo());
			c.getVeiculo().getIdentificador().setId(parseLong(obj[j++]));
			c.getVeiculo().getIdentificador().setCodigo(parseString(obj[j++]));
			c.setIssn(parseString(obj[j++]));
			c.getFaseEvento().setId(parseLong(obj[j++]));
			c.getFaseEvento().inicializaDados();
			c.getFaseEvento().getArea().setId(parseLong(obj[j++]));
			c.getFaseEvento().getArea().setNome(parseString(obj[j++]));
			c.getFaseEvento().getEvento().setId(parseLong(obj[j++]));
			c.getFaseEvento().getEvento().setNome(parseString(obj[j++]));
			c.getFaseEvento().getEvento().setDataInicial(parseDate(obj[j++]));
			c.getFaseEvento().getEvento().setDataFinal(parseDate(obj[j++]));
			
			if(!classificacoes.containsKey(c.getFaseEvento()))
				classificacoes.put(c.getFaseEvento(), new ArrayList<ClassificacaoVeiculo>());
			
			classificacoes.get(c.getFaseEvento()).add(c);
		}
		
		return classificacoes;
	}
	
	public Map<FaseEventoArea, ArrayList<ClassificacaoVeiculo>> findClassificacoesGroupByFaseEventoAreaExcel(long idEvento, Collection<AreaAvaliacao> areas){
		String sql = "SELECT distinct estrato.id_estrato, estrato.sg_estrato, " +
				"v2.ds_titulo_padronizado, i.id_identificador_veiculo, " +
				"i.cd_identificador_veiculo, c.cd_identificador_veiculo as issn, f.id_fase_evento_area, a.id_area_avaliacao, " +
				"a.nm_area_avaliacao, e.id_evento_classificacao, e.nm_evento_classificacao, " +
				"e.dt_inicio_evento_classificacao, e.dt_fim_evento_classificacao " +
				"FROM ppg_qualis.classificacao_veiculo c " +
				"JOIN ppg_qualis.estrato estrato " +
				"	ON c.id_estrato = estrato.id_estrato " +
				"JOIN ppg_qualis.veiculo_publicacao v " +
				"	ON c.id_veiculo_publicacao = v.id_veiculo_publicacao " +
				"LEFT JOIN ppg_qualis.identificador_veiculo i " +
				"	ON v.id_identificador_veiculo = i.id_identificador_veiculo " +
		       " JOIN ppg_qualis.veiculo_publicacao v2 ON v2.id_veiculo_publicacao = i.id_veiculo_publicacao  " +
				"JOIN ppg_qualis.fase_evento_area f " +
				"	ON c.id_evento_area_avaliacao = f.id_fase_evento_area " +
				"JOIN ppg_qualis.situacao_fase_evento_area s " +
				"	ON f.id_situacao_fase_evento_area = s.id_situacao_fase_evento_area " +
				"JOIN ppg_qualis.evento_classificacao e " +
				"	ON f.id_evento_classificacao = e.id_evento_classificacao " +
				"JOIN corporativo.area_avaliacao a " +
				"	ON f.id_area_avaliacao = a.id_area_avaliacao " +
				"WHERE c.in_periodico = :periodico " +
				"AND s.id_tp_sit_fase_evento_area = :publicada " +
				"AND e.id_evento_classificacao = :idEvento " +
				"AND " + SQLUtil.gerarStringInPersistDB("a.id_area_avaliacao", areas) + 
				"ORDER BY a.nm_area_avaliacao, v2.ds_titulo_padronizado";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("periodico", Boolean.TRUE);
		q.setParameter("publicada", TipoSituacaoFaseEventoArea.PUBLICADO);
		q.setParameter("idEvento", idEvento);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		SortedMap<FaseEventoArea, ArrayList<ClassificacaoVeiculo>> classificacoes = new TreeMap<FaseEventoArea, ArrayList<ClassificacaoVeiculo>>();
		
		for(int i = 0; i < lista.size(); i++){
			ClassificacaoVeiculo c = new ClassificacaoVeiculo();
			c.inicializaDados();
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			c.getEstrato().setId(parseLong(obj[j++]));
			c.getEstrato().setSigla(parseString(obj[j++]));
			c.getVeiculo().setTitulo(parseString(obj[j++]));
			//c.setTituloVeiculo(parseString(obj[j++]));
			c.getVeiculo().setIdentificador(new IdentificadorVeiculo());
			c.getVeiculo().getIdentificador().setId(parseLong(obj[j++]));
			c.getVeiculo().getIdentificador().setCodigo(parseString(obj[j++]));
			c.setIssn(parseString(obj[j++]));
			c.getFaseEvento().setId(parseLong(obj[j++]));
			c.getFaseEvento().inicializaDados();
			c.getFaseEvento().getArea().setId(parseLong(obj[j++]));
			c.getFaseEvento().getArea().setNome(parseString(obj[j++]));
			c.getFaseEvento().getEvento().setId(parseLong(obj[j++]));
			c.getFaseEvento().getEvento().setNome(parseString(obj[j++]));
			c.getFaseEvento().getEvento().setDataInicial(parseDate(obj[j++]));
			c.getFaseEvento().getEvento().setDataFinal(parseDate(obj[j++]));
			
			if(!classificacoes.containsKey(c.getFaseEvento()))
				classificacoes.put(c.getFaseEvento(), new ArrayList<ClassificacaoVeiculo>());
			
			classificacoes.get(c.getFaseEvento()).add(c);
		}
		
		return classificacoes;
	}
	
	/**
	 * Responsável por realizar uma consulta geral das classificações dos periódicos.
	 * 
	 * @param issn
	 * @param titulo
	 * @param estrato
	 * @param idEvento
	 * @param areas
	 * @return
	 */
	public List<ClassificacaoVeiculo> findGeralPublico(String issn, String titulo, Long estrato, long idEvento, List<AreaAvaliacao> areas, PaginacaoListagem paginacaoListagem) {
		String translateComAcento = "ÂÀÁÄÃâãàáäÊÈÉËêèéëÎÍÌÏîíìïÔÕÒÓÖôõòóöÛÙÚÜûúùüÇçÑñÝŸýÿ";
		String translateSemAcento = StringUtil.normaliza(translateComAcento);
	
		boolean whereIssn = ValidatorUtil.isNotEmpty(issn);
		boolean whereTitulo = ValidatorUtil.isNotEmpty(titulo);
		boolean whereEstrato = ValidatorUtil.isNotEmpty(estrato);
		
		
		String tituloVeiculo = whereTitulo ? StringUtil.normaliza(titulo).trim().toUpperCase() : titulo;
			
		String sql = "SELECT DISTINCT veiculo.ds_titulo_padronizado, classificacao.cd_identificador_veiculo,  estrato.SG_ESTRATO,  " + 
				"        	area.NM_AREA_AVALIACAO,  tipoSituacao.NM_TP_SIT_FASE_EVENTO_AREA, area_mae.NM_AREA_AVALIACAO AS area_mae" + 
				"	FROM PPG_QUALIS.CLASSIFICACAO_VEICULO classificacao  " + 
				"   INNER JOIN PPG_QUALIS.FASE_EVENTO_AREA fase ON fase.ID_EVENTO_CLASSIFICACAO = :idEvento " + 
				" 		AND fase.ID_FASE_EVENTO_AREA = classificacao.ID_EVENTO_AREA_AVALIACAO	" + 
				"   INNER JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = fase.ID_AREA_AVALIACAO  " + 
				"   INNER JOIN PPG_QUALIS.SITUACAO_FASE_EVENTO_AREA situacao ON situacao.ID_SITUACAO_FASE_EVENTO_AREA = fase.ID_SITUACAO_FASE_EVENTO_AREA  " + 
				"   INNER JOIN PPG_QUALIS.TIPO_SITUACAO_FASE_EVENTO_AREA tipoSituacao ON tipoSituacao.ID_TP_SIT_FASE_EVENTO_AREA = situacao.ID_TP_SIT_FASE_EVENTO_AREA  " + 
				"   INNER JOIN PPG_QUALIS.ESTRATO estrato ON classificacao.ID_ESTRATO = estrato.ID_ESTRATO  " + 
				"	INNER JOIN PPG_QUALIS.VEICULO_PUBLICACAO veiculo ON veiculo.id_veiculo_publicacao = classificacao.id_veiculo_publicacao " +
				"   INNER JOIN ppg_qualis.identificador_veiculo issnPrincipal " +
				"	ON veiculo.id_veiculo_publicacao = issnPrincipal.id_veiculo_publicacao " +
				"   LEFT JOIN PPG_QUALIS.AREA_MAE_PERIODICO amp " +
				"   ON amp.ID_VEICULO_PUBLICACAO  = veiculo.id_veiculo_publicacao " +
				"   AND amp.ID_EVENTO_CLASSIFICACAO = fase.ID_EVENTO_CLASSIFICACAO " +
				"   LEFT JOIN CORPORATIVO.AREA_AVALIACAO area_mae " +
				"   ON area_mae.ID_AREA_AVALIACAO  = amp.ID_AREA_AVALIACAO " +  
			    "	WHERE 1 = 1  " +
				"   AND classificacao.in_periodico = :periodico AND tipoSituacao.ID_TP_SIT_FASE_EVENTO_AREA IN (:publicado, :arquivado)";
		
		if(isNotEmpty(areas))
			sql += "AND " + SQLUtil.gerarStringInPersistDB("area.ID_AREA_AVALIACAO", areas);

		if(whereIssn)
			sql += " AND UPPER(classificacao.cd_identificador_veiculo) = UPPER(:issn) ";

		
		if(whereTitulo)
			sql += "AND (" +
					"	translate(TRIM(UPPER(veiculo.ds_titulo_padronizado)), '" + translateComAcento + "','" + translateSemAcento + "') LIKE :titulo " +
					"	OR translate(TRIM(UPPER(veiculo.ds_titulo_padronizado_ascii)), '" + translateComAcento + "','" + translateSemAcento + "') LIKE :titulo " +
					")";

		if(whereEstrato)
			sql += " AND estrato.id_estrato = :estrato ";

		sql += "  AND issnPrincipal.id_identificador_veiculo  IS NOT NULL ";
		sql += "  ORDER BY  area.nm_area_avaliacao, veiculo.ds_titulo_padronizado ";

		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idEvento", idEvento);
		q.setParameter("publicado", TipoSituacaoFaseEventoArea.PUBLICADO);
		q.setParameter("arquivado", TipoSituacaoFaseEventoArea.ARQUIVADO);
		q.setParameter("periodico", Boolean.TRUE);

		if (whereIssn)
			q.setParameter("issn", issn.toUpperCase().trim());

		if (whereEstrato)
			q.setParameter("estrato", estrato);
			
		if(whereTitulo)
				q.setParameter("titulo", "%"+tituloVeiculo+"%");
		
		
		if (paginacaoListagem != null) {
			if( paginacaoListagem.getTotalRegistros() == 0){
				Query count = getEntityManager().createNativeQuery(" SELECT COUNT(rownum) FROM ( " + sql + " )");
				
				count.setParameter("idEvento", idEvento);
				count.setParameter("publicado", TipoSituacaoFaseEventoArea.PUBLICADO);
				count.setParameter("arquivado", TipoSituacaoFaseEventoArea.ARQUIVADO);
				count.setParameter("periodico", Boolean.TRUE);
	
				if (whereIssn)
					count.setParameter("issn", issn.toUpperCase().trim());
	
				if (whereTitulo)
					count.setParameter("titulo", "%" + StringUtil.normaliza(titulo.toLowerCase().trim()) + "%");
	
				if (whereEstrato)
					count.setParameter("estrato", estrato);
				
				paginacaoListagem.setTotalRegistros(Integer.parseInt("" + count.getSingleResult()));
			}
			q.setFirstResult(paginacaoListagem.getFirstResult());
			q.setMaxResults(paginacaoListagem.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> resultado = q.getResultList();

		List<ClassificacaoVeiculo> classificacoes = new ArrayList<ClassificacaoVeiculo>();

		for(Object[] obj : resultado){
			int i = 0;

			ClassificacaoVeiculo c = new ClassificacaoVeiculo();
			c.inicializaDados();
			c.setVeiculo(new VeiculoPublicacao());
			c.getVeiculo().setIdentificador(new IdentificadorVeiculo());
			c.setEstrato(new Estrato());
			c.setFaseEvento(new FaseEventoArea());
			c.getFaseEvento().setArea(new AreaAvaliacao());
			c.getFaseEvento().setSituacao(new SituacaoFaseEventoArea());
			c.getFaseEvento().getSituacao().setTipo(new TipoSituacaoFaseEventoArea());
			
			c.getVeiculo().setTitulo(parseString(obj[i++]));
			c.getVeiculo().getIdentificador().setCodigo(parseString(obj[i++]));

			String sigla = parseString(obj[i++]);

			if (ValidatorUtil.isNotEmpty(sigla))
				c.getEstrato().setSigla(sigla);
			else
				c.getEstrato().setSigla("-");

			c.getFaseEvento().getArea().setNome(parseString(obj[i++]));
			c.getFaseEvento().getSituacao().getTipo()
					.setNome(parseString(obj[i++]));
			c.setAreaMae(parseString(obj[i++]));

			classificacoes.add(c);
		}

		return classificacoes;
	}
	
}