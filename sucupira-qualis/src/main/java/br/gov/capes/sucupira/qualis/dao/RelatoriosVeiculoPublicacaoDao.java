package br.gov.capes.sucupira.qualis.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import javax.persistence.Query;

import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItem;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoDadoItemFormulario;
import br.gov.capes.sucupira.ppgcoleta.dominio.ETipoSituacaoAddPrograma;
import br.gov.capes.sucupira.qualis.relatorio.DadosQuantitativoVeiculoProducoes;
import br.gov.capes.sucupira.qualis.relatorio.DadosRelatorioVeiculo;

/**
 * 
 * @author Thalisson Muriel
 *
 */
public class RelatoriosVeiculoPublicacaoDao extends QualisDao{
	
	/**
	 * 
	 * 
	 * @param idArea
	 * @param ano
	 * @param paginacao
	 * @return
	 */
	public List<DadosQuantitativoVeiculoProducoes> findVeiculosQuantitativoProducoes(long idArea, int ano){
		Collection<Integer> anos = new ArrayList<Integer>();
		anos.add(ano);
		
		String veiculosFoto = "SELECT DISTINCT pd.id_valor_lista AS id_veiculo_foto, " +
				"COUNT(DISTINCT p.id_producao_intelectual) AS qtdProducoes " +
				"FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT addPrograma " +
				" JOIN ppg_gestao.calendario_evento calendario ON calendario.id_calendario_evento = addPrograma.id_calendario_evento " +
				" JOIN ppg_coleta.add_producao_intelectual p ON p.ID_ADD_FOTO_PROGRAMA = addPrograma.ID_ADD_FOTO_PROGRAMA " +
				" JOIN ppg_coleta.add_producao_detalhe pd ON p.id_add_producao_intelectual = pd.id_add_producao_intelectual " +
				"WHERE pd.id_valor_lista IS NOT NULL " +
				" AND pd.id_lista = :idLista " +
				" AND pd.id_tipo_dado = :idTipoDado " +
				" AND addPrograma.ID_AREA_AVALIACAO = :idArea " +
				" AND addPrograma.TP_SITUACAO = :homologadaProReitoria " +
				" AND " + SQLUtil.gerarStringIn("EXTRACT(YEAR FROM p.dt_producao)", anos) +
				" AND " + SQLUtil.gerarStringIn("calendario.an_base", anos) +
				"GROUP BY pd.id_valor_lista";
		
		String select = "SELECT v.id_veiculo_publicacao, v.ds_titulo_padronizado, i.cd_identificador_veiculo," +
				"estrato.sg_estrato, veiculosFoto.qtdProducoes, base.nm_base_indexadora, COALESCE(biv.vl_base_indexadora_ano, '-') ";
		
		String sql = "FROM ppg_qualis.veiculo_publicacao v " +
				"LEFT JOIN ppg_qualis.identificador_veiculo i " +
				"	ON i.id_identificador_veiculo = v.id_identificador_veiculo " +
				"JOIN ppg_online.tp_subtp_producao subtipoProducao " +
				"	ON v.id_tp_subtp_producao = subtipoProducao.id_tp_subtp_producao " +
				"JOIN ( " + veiculosFoto + ") veiculosFoto " +
				"	ON v.id_veiculo_publicacao = veiculosFoto.id_veiculo_foto " +
				"LEFT JOIN (" + getUltimasClassificacoes(idArea) + ") ultimasClassificacao " +
				"	ON v.id_veiculo_publicacao = ultimasClassificacao.id_veiculo_publicacao " +
				"LEFT JOIN ppg_qualis.classificacao_veiculo classificacao " +
				"	ON ultimasClassificacao.id_classificacao_veiculo = classificacao.id_classificacao_veiculo " +
				"		AND v.id_veiculo_publicacao = classificacao.id_veiculo_publicacao " +
				"LEFT JOIN ppg_qualis.estrato estrato " +
				"	ON classificacao.id_estrato = estrato.id_estrato " +
				"LEFT JOIN ppg_qualis.base_indexadora_veiculo biv " +
				"	ON v.id_veiculo_publicacao = biv.id_veiculo_publicacao AND biv.an_base_classificacao = :ano " +
				"LEFT JOIN ppg_qualis.base_indexadora base " +
				"	ON biv.id_base_indexadora = base.id_base_indexadora " +
				"WHERE subtipoProducao.id_tp_subtp_producao = :idSubtipoProducao " +
				"ORDER BY v.ds_titulo_padronizado, estrato.nr_estrato DESC";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		q.setParameter("idLista", ListaValorItem.ID_VEICULO);
		q.setParameter("idTipoDado", TipoDadoItemFormulario.AUTOCOMPLETE);
		q.setParameter("homologadaProReitoria", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
		q.setParameter("idSubtipoProducao", SubtipoProducao.ARTIGO_EM_PERIODICO);
		q.setParameter("idArea", idArea);
		q.setParameter("ano", ano);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<DadosQuantitativoVeiculoProducoes> dadosRelatorio = new ArrayList<DadosQuantitativoVeiculoProducoes>();
		
		for(int i = 0; i < lista.size(); i++){
			DadosQuantitativoVeiculoProducoes d = new DadosQuantitativoVeiculoProducoes();
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			d.setIdVeiculo(parseLong(obj[j++]));
			d.setVeiculo(parseString(obj[j++]));
			d.setIssn(parseString(obj[j++]));
			d.setClassificacao(parseString(obj[j++]));
			d.setQtdProducoes(parseInteger(obj[j++]));
			
			String nomeBase = parseString(obj[j++]);
			String valorBase = parseString(obj[j++]);
			
			if(!dadosRelatorio.contains(d))
				dadosRelatorio.add(d);
			
			if(ValidatorUtil.isNotEmpty(nomeBase)){
				if(nomeBase.equals("JCR"))
					dadosRelatorio.get(dadosRelatorio.indexOf(d)).setJcr(valorBase);
				else if(nomeBase.equals("SCImago"))
					dadosRelatorio.get(dadosRelatorio.indexOf(d)).setSjr(valorBase);
			}
		}
		
		return dadosRelatorio;
	}
	
	/**
	 * 
	 * @param ano
	 * @param idVeiculo
	 * @return
	 */
	public Map<String, List<DadosRelatorioVeiculo>> findVeiculosRelatorioIndividual(int ano, long idVeiculo){
		String sql = 
				"  SELECT distinct v.id_veiculo_publicacao, " + 
				"  v.ds_titulo_padronizado,  " +
				"  i.cd_identificador_veiculo,  " +
				"  addPrograma.id_area_avaliacao,  " +
				"  addPrograma.nm_area_avaliacao,  " +
				"  p.id_add_producao_intelectual, " + 
				"  p.nm_producao " +
				"FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT addPrograma " +
				"JOIN ppg_gestao.calendario_evento calendario " +
				"	ON calendario.id_calendario_evento = addPrograma.id_calendario_evento AND calendario.an_base = :ano AND addPrograma.TP_SITUACAO = :homologadaProReitoria " +
				"JOIN ppg_coleta.add_producao_intelectual p " +
				"	ON p.id_add_foto_programa =  addPrograma.id_add_foto_programa  " +
				"JOIN ppg_coleta.add_producao_detalhe pd " +
				"	ON p.id_add_producao_intelectual = pd.id_add_producao_intelectual  " +
                " 		AND pd.id_valor_lista IS NOT NULL  " +
				" 		AND pd.id_lista = :idLista " +
				" 		AND pd.id_tipo_dado = :idTipoDado " +
				" 		AND pd.id_valor_lista = :idVeiculo " +		
				"JOIN ppg_qualis.veiculo_publicacao v " +
				"	ON v.id_veiculo_publicacao = :idVeiculo AND pd.id_valor_lista = v.id_veiculo_publicacao " +	
				"LEFT JOIN ppg_qualis.identificador_veiculo i " +
				"	ON i.id_identificador_veiculo = v.id_identificador_veiculo " +
				" WHERE  v.id_tp_subtp_producao = :idSubtipoProducao and Extract(year FROM p.dt_producao) = :ano " +
				" GROUP  BY addPrograma.id_area_avaliacao,  " +
				" pd.id_valor_lista,  " +
				"                  p.id_add_producao_intelectual, " + 
				"                  addPrograma.nm_area_avaliacao,  " +
				"                  p.nm_producao,               " +          
				"                  v.id_veiculo_publicacao,  " +
				"                  v.ds_titulo_padronizado,  " +
				"                  i.cd_identificador_veiculo,  " +
				"                  addPrograma.id_area_avaliacao,  " +
				"                  addPrograma.nm_area_avaliacao,  " +
				"                  p.id_add_producao_intelectual, " + 
				"                  p.nm_producao                      " +    
				" ORDER  BY addPrograma.nm_area_avaliacao, p.nm_producao  ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idLista", ListaValorItem.ID_VEICULO);
		q.setParameter("idTipoDado", TipoDadoItemFormulario.AUTOCOMPLETE);		
		q.setParameter("idSubtipoProducao", SubtipoProducao.ARTIGO_EM_PERIODICO);
		q.setParameter("homologadaProReitoria", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
		q.setParameter("ano", ano);
		q.setParameter("idVeiculo", idVeiculo);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<String, List<DadosRelatorioVeiculo>> mapa = new TreeMap<String, List<DadosRelatorioVeiculo>>();
		
		for(int i = 0; i < lista.size(); i++){
			DadosRelatorioVeiculo d = new DadosRelatorioVeiculo();
			d.setProducoes(new ArrayList<Pair<Long, String>>());
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			d.setIdVeiculo(parseLong(obj[j++]));
			d.setVeiculo(parseString(obj[j++]));
			d.setIssn(parseString(obj[j++]));
			d.setIdArea(parseLong(obj[j++]));
			d.setArea(parseString(obj[j++]));
			
			Pair<Long, String> producao = new Pair<Long, String>(parseLong(obj[j++]), parseString(obj[j++]));
			
			if(!mapa.containsKey(d.getArea()))
				mapa.put(d.getArea(), new ArrayList<DadosRelatorioVeiculo>());
			
			if(!mapa.get(d.getArea()).contains(d))
				mapa.get(d.getArea()).add(d);
			
			List<Pair<Long, String>> listaProducoes = mapa.get(d.getArea()).get(mapa.get(d.getArea()).indexOf(d)).getProducoes();
			
			if(!listaProducoes.contains(producao))
				listaProducoes.add(producao);
		}
		
		return mapa;
	}
	
	/**
	 * 
	 * @param ano
	 * @param idArea
	 * @return
	 */
	public Map<String, List<DadosRelatorioVeiculo>> findVeiculosRelatorioQuantitativoArea(int ano, long idArea){
		String sqlUltimasFotos = 
				" SELECT distinct  (addPrograma.id_add_foto_programa_ies) AS idFotoPrograma " +
				" FROM   ppg_coleta.add_foto_programa_ies addPrograma  " +
				"       join ppg_coleta.add_foto_programa_ies_situacao   addSituacao  ON addSituacao.id_add_foto_prog_ies_situacao =     addPrograma.id_add_foto_programa_ies_st " + 
				"      join ppg_gestao.calendario_evento calendario  ON calendario.id_calendario_evento =   addPrograma.id_calendario_evento  " +
				"WHERE addPrograma.id_area_avaliacao = :idArea " +
				"AND ( calendario.an_base, addPrograma.id_programa,   addSituacao.dh_situacao )  " +
				"     = ( " + 
				"     SELECT calendario_max.an_base, " + 
				"             addPrograma_max.id_programa, " + 
				"             Max(addSituacao_max.dh_situacao)  " +
				"     FROM  ppg_coleta.add_foto_programa_ies addPrograma_max " + 
				"     join  ppg_coleta.add_foto_programa_ies_situacao  addSituacao_max   ON     addSituacao_max.id_add_foto_prog_ies_situacao =   addPrograma_max.id_add_foto_programa_ies_st " + 
				"     join ppg_gestao.calendario_evento  calendario_max   ON calendario_max.id_calendario_evento = addPrograma_max.id_calendario_evento  " +
				"     WHERE  calendario_max.an_base = :ano  " +
				"      AND addSituacao_max.tp_situacao IN = :homologadaProReitoria " + 
				"      AND addPrograma.id_programa =   addPrograma_max.id_programa " + 
				"      AND calendario.an_base =   calendario_max.an_base " +
				"	   AND addPrograma.id_area_avaliacao = :idArea " +
				"      GROUP  BY calendario_max.an_base, addPrograma_max.id_programa " +
				"      ) ";        
		
		Query queryUltimasFotos = getEntityManager().createNativeQuery(sqlUltimasFotos); 
		queryUltimasFotos.setParameter("homologadaProReitoria", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());		
		queryUltimasFotos.setParameter("ano", ano);
		queryUltimasFotos.setParameter("idArea", idArea);
		
		@SuppressWarnings("unchecked")
		List<BigDecimal> listaIds = queryUltimasFotos.getResultList();
		
		List<Long> ids = new ArrayList<Long>();
		for(BigDecimal id : listaIds) 
			ids.add(id.longValue());
		
		String sql = 
				"  SELECT distinct v.id_veiculo_publicacao, " + 
				"  v.ds_titulo_padronizado,  " +
				"  i.cd_identificador_veiculo,  " +
				"  pies.id_area_avaliacao,  " +
				"  pies.nm_area_avaliacao,  " +
				"  p.id_add_producao_intelectual, " + 
				"  p.nm_producao " +
				"  FROM ppg_qualis.veiculo_publicacao v " + 
				"  left join ppg_qualis.identificador_veiculo i ON i.id_identificador_veiculo = v.id_identificador_veiculo " +				
				"  join ppg_coleta.add_foto_programa_ies pies  ON  " + SQLUtil.gerarStringIn("pies.id_add_foto_programa_ies", ids)  +
				"  join ppg_coleta.add_producao_intelectual p   ON p.id_add_foto_programa_ies =  pies.id_add_foto_programa_ies  " +
				"  join ppg_coleta.add_producao_detalhe pd  ON p.id_add_producao_intelectual = pd.id_add_producao_intelectual  " +
			                        " AND pd.id_valor_lista IS NOT NULL  " +
									" AND pd.id_lista = :idLista " +
									" AND pd.id_tipo_dado = :idTipoDado " +
				" WHERE v.id_tp_subtp_producao = :idSubtipoProducao and Extract(year FROM p.dt_producao) = :ano " +
				"AND pies.id_area_avaliacao = :idArea " +
				" GROUP  BY pies.id_area_avaliacao,  " +
				" pd.id_valor_lista,  " +
				"                  p.id_add_producao_intelectual, " + 
				"                  pies.nm_area_avaliacao,  " +
				"                  p.nm_producao,               " +          
				"                  v.id_veiculo_publicacao,  " +
				"                  v.ds_titulo_padronizado,  " +
				"                  i.cd_identificador_veiculo,  " +
				"                  pies.id_area_avaliacao,  " +
				"                  pies.nm_area_avaliacao,  " +
				"                  p.id_add_producao_intelectual, " + 
				"                  p.nm_producao                      " +    
				" ORDER  BY pies.nm_area_avaliacao,   p.nm_producao  ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idLista", ListaValorItem.ID_VEICULO);
		q.setParameter("idTipoDado", TipoDadoItemFormulario.AUTOCOMPLETE);		
		q.setParameter("idSubtipoProducao", SubtipoProducao.ARTIGO_EM_PERIODICO);
		q.setParameter("ano", ano);
		q.setParameter("idArea", idArea);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<String, List<DadosRelatorioVeiculo>> mapa = new TreeMap<String, List<DadosRelatorioVeiculo>>();
		
		for(int i = 0; i < lista.size(); i++){
			DadosRelatorioVeiculo d = new DadosRelatorioVeiculo();
			d.setProducoes(new ArrayList<Pair<Long, String>>());
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			d.setIdVeiculo(parseLong(obj[j++]));
			d.setVeiculo(parseString(obj[j++]));
			d.setIssn(parseString(obj[j++]));
			d.setIdArea(parseLong(obj[j++]));
			d.setArea(parseString(obj[j++]));
			
			Pair<Long, String> producao = new Pair<Long, String>(parseLong(obj[j++]), parseString(obj[j++]));
			
			if(!mapa.containsKey(d.getArea()))
				mapa.put(d.getArea(), new ArrayList<DadosRelatorioVeiculo>());
			
			if(!mapa.get(d.getArea()).contains(d))
				mapa.get(d.getArea()).add(d);
			
			List<Pair<Long, String>> listaProducoes = mapa.get(d.getArea()).get(mapa.get(d.getArea()).indexOf(d)).getProducoes();
			
			if(!listaProducoes.contains(producao))
				listaProducoes.add(producao);
		}
		
		return mapa;
	}
	
}