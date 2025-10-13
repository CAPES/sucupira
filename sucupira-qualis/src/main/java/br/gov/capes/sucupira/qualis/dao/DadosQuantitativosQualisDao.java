package br.gov.capes.sucupira.qualis.dao;

import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.qualis.relatorio.DadosQuantitativosQualis;
import br.gov.capes.sucupira.qualis.relatorio.DetalheDadosQuantitativosQualis;

/**
 * 
 * @author Thalisson Muriel
 *
 */
public class DadosQuantitativosQualisDao extends GenericDao{
	
//	public DadosDetalhesVeiculo findDetalheVeiculo(Long idVeiculo){
//		String sql = "select c.ID_CLASSIFICACAO_VEICULO, f.ID_FASE_EVENTO_AREA, " +
//				"ev.ID_EVENTO_CLASSIFICACAO, ev.NM_EVENTO_CLASSIFICACAO, " +
//				"a.ID_AREA_AVALIACAO, a.NM_AREA_AVALIACAO, " +
//				"c.ID_VEICULO_UNIFICADO, e.SG_ESTRATO, c.IN_PERIODICO, " +
//				"v.ID_VEICULO_PUBLICACAO, v.DS_TITULO_PADRONIZADO, " +
//				"i.ID_IDENTIFICADOR_VEICULO, i.CD_IDENTIFICADOR_VEICULO " +
//				"from PPG_QUALIS.CLASSIFICACAO_VEICULO c " +
//				"join PPG_QUALIS.VEICULO_PUBLICACAO v " +
//				"	on c.ID_VEICULO_PUBLICACAO = v.ID_VEICULO_PUBLICACAO " +
//				"left join PPG_QUALIS.IDENTIFICADOR_VEICULO i " +
//				"	on v.ID_IDENTIFICADOR_VEICULO = i.ID_IDENTIFICADOR_VEICULO " +
//				"join PPG_QUALIS.FASE_EVENTO_AREA f " +
//				"	on f.ID_FASE_EVENTO_AREA = c.ID_EVENTO_AREA_AVALIACAO " +
//				"join PPG_QUALIS.SITUACAO_FASE_EVENTO_AREA s " +
//				"	on s.ID_SITUACAO_FASE_EVENTO_AREA = f.ID_SITUACAO_FASE_EVENTO_AREA " +
//				"join PPG_QUALIS.EVENTO_CLASSIFICACAO ev " +
//				"	on ev.ID_EVENTO_CLASSIFICACAO = f.ID_EVENTO_CLASSIFICACAO " +
//				"join CORPORATIVO.AREA_AVALIACAO a " +
//				"	on a.ID_AREA_AVALIACAO = f.ID_AREA_AVALIACAO " +
//				"left join PPG_QUALIS.ESTRATO e " +
//				"	on e.ID_ESTRATO = c.ID_ESTRATO " +
//				"where c.ID_VEICULO_PUBLICACAO = :idVeiculo " +
//				"and s.ID_TP_SIT_FASE_EVENTO_AREA in (5,6) " +
//				"order by ev.ID_EVENTO_CLASSIFICACAO DESC, a.NM_AREA_AVALIACAO, f.ID_FASE_EVENTO_AREA";
//		
//		Query q = getEntityManager().createNativeQuery(sql);
//		q.setParameter("idVeiculo", idVeiculo);
//		
//		@SuppressWarnings("unchecked")
//		List<Object[]> lista = q.getResultList();
//		
//		DadosDetalhesVeiculo dados = new DadosDetalhesVeiculo();
//		
//		for(Object[] obj : lista){
//			ClassificacaoVeiculo c = new ClassificacaoVeiculo();
//			c.inicializaDados();
//			c.getFaseEvento().setEvento(new EventoClassificacao());
//			c.getFaseEvento().setArea(new AreaAvaliacao());
//			c.setVeiculoUnificado(new VeiculoPublicacao());
//			c.getVeiculo().setIdentificador(new IdentificadorVeiculo());
//			
//			int i = 0;
//			
//			c.setId(parseLong(obj[i++]));
//			c.getFaseEvento().setId(parseLong(obj[i++]));
//			c.getFaseEvento().getEvento().setId(parseLong(obj[i++]));
//			c.getFaseEvento().getEvento().setNome(parseString(obj[i++]));
//			c.getFaseEvento().getArea().setId(parseLong(obj[i++]));
//			c.getFaseEvento().getArea().setNome(parseString(obj[i++]));
//			c.getVeiculoUnificado().setId(parseLong(obj[i++]));
//			c.getEstrato().setSigla(parseString(obj[i++]));
//			c.setPeriodico(parseBoolean(obj[i++]));
//			c.getVeiculo().setId(parseLong(obj[i++]));
//			c.getVeiculo().setTitulo(parseString(obj[i++]));
//			c.getVeiculo().getIdentificador().setId(parseLong(obj[i++]));
//			c.getVeiculo().getIdentificador().setCodigo(parseString(obj[i++]));
//			
//			DadoDetalheClassificacao ddc = new DadoDetalheClassificacao();
//			ddc.setIdFase(c.getFaseEvento().getId());
//			ddc.setEvento(c.getFaseEvento().getEvento().getNome());
//			ddc.setArea(c.getFaseEvento().getArea().getNome());
//			ddc.setEstrato(c.getEstrato().getSigla());
//			ddc.setPeriodico(c.isPeriodico());
//			
//			if(!dados.getMapaFases().containsKey(c.getFaseEvento().getEvento()))
//				dados.getMapaFases().put(c.getFaseEvento().getEvento(), new ArrayList<DadoDetalheClassificacao>());
//			
//			dados.getMapaFases().get(c.getFaseEvento().getEvento()).add(ddc);
//			
//			if(ValidatorUtil.isNotEmpty(c.getVeiculoUnificado())){
//				int indice = dados.getMapaFases().get(c.getFaseEvento().getEvento()).indexOf(ddc);
//				dados.getMapaFases().get(c.getFaseEvento().getEvento()).get(indice).getVeiculosUnificados().add(c.getVeiculoUnificado());
//			}
//			
//			dados.setVeiculo(c.getVeiculo());
//		}
//		
//		return dados;
//	}
//	
//	public DadosDetalhesVeiculo findProducoesPorAno(long idArea, long idVeiculo){
//		String sql = 
//				"  SELECT distinct v.id_veiculo_publicacao, " + 
//				"  v.ds_titulo_padronizado,  " +
//				"  i.cd_identificador_veiculo,  " +
//				"  addPrograma.id_area_avaliacao,  " +
//				"  addPrograma.nm_area_avaliacao,  " +
//				"  p.id_add_producao_intelectual, " + 
//				"  p.nm_producao, " +
//				"  p.nm_producao, Extract(year FROM p.dt_producao) " +
//				"FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT addPrograma " +
//				"JOIN ppg_gestao.calendario_evento calendario " +
//				"	ON calendario.id_calendario_evento = addPrograma.id_calendario_evento " +
//				"		AND addPrograma.TP_SITUACAO = :homologadaProReitoria " +
//				"		AND addPrograma.ID_AREA_AVALIACAO = :idArea " +
//				"JOIN ppg_coleta.add_producao_intelectual p " +
//				"	ON p.id_add_foto_programa =  addPrograma.id_add_foto_programa  " +
//				"JOIN ppg_coleta.add_producao_detalhe pd " +
//				"	ON p.id_add_producao_intelectual = pd.id_add_producao_intelectual  " +
//                " 		AND pd.id_valor_lista IS NOT NULL  " +
//				" 		AND pd.id_lista = :idLista " +
//				" 		AND pd.id_tipo_dado = :idTipoDado " +
//				" 		AND pd.id_valor_lista = :idVeiculo " +		
//				" 		AND addPrograma.ID_AREA_AVALIACAO " +	
//				"JOIN ppg_qualis.veiculo_publicacao v " +
//				"	ON v.id_veiculo_publicacao = :idVeiculo AND pd.id_valor_lista = v.id_veiculo_publicacao " +	
//				"LEFT JOIN ppg_qualis.identificador_veiculo i " +
//				"	ON i.id_identificador_veiculo = v.id_identificador_veiculo " +
//				" WHERE v.id_tp_subtp_producao = :idSubtipoProducao " +
//				" GROUP BY addPrograma.id_area_avaliacao,  " +
//				" 	pd.id_valor_lista,  " +
//				" 	p.id_add_producao_intelectual, " + 
//				" 	addPrograma.nm_area_avaliacao,  " +
//				" 	p.nm_producao,               " +          
//				" 	v.id_veiculo_publicacao,  " +
//				" 	v.ds_titulo_padronizado,  " +
//				" 	i.cd_identificador_veiculo,  " +
//				" 	addPrograma.id_area_avaliacao,  " +
//				" 	addPrograma.nm_area_avaliacao,  " +
//				" 	p.id_add_producao_intelectual, " + 
//				" 	p.nm_producao," +
//				" 	p.dt_producao " +
//				" ORDER BY addPrograma.nm_area_avaliacao, p.nm_producao";
//		
//		Query q = getEntityManager().createNativeQuery(sql);
//		q.setParameter("idLista", ListaValorItem.ID_VEICULO);
//		q.setParameter("idTipoDado", TipoDadoItemFormulario.AUTOCOMPLETE);		
//		q.setParameter("idSubtipoProducao", SubtipoProducao.ARTIGO_EM_PERIODICO);
//		q.setParameter("homologadaProReitoria", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
//		q.setParameter("idArea", idArea);
//		q.setParameter("idVeiculo", idVeiculo);
//		
//		@SuppressWarnings("unchecked")
//		List<Object> lista = q.getResultList();
//		
//		Map<String, List<DadosRelatorioVeiculo>> mapa = new TreeMap<String, List<DadosRelatorioVeiculo>>();
//		
//		for(int i = 0; i < lista.size(); i++){
//			DadosRelatorioVeiculo d = new DadosRelatorioVeiculo();
//			d.setProducoes(new ArrayList<Pair<Long, String>>());
//			
//			Object[] obj = (Object[]) lista.get(i);
//			int j = 0;
//			
//			d.setIdVeiculo(parseLong(obj[j++]));
//			d.setVeiculo(parseString(obj[j++]));
//			d.setIssn(parseString(obj[j++]));
//			d.setIdArea(parseLong(obj[j++]));
//			d.setArea(parseString(obj[j++]));
//			
//			Pair<Long, String> producao = new Pair<Long, String>(parseLong(obj[j++]), parseString(obj[j++]));
//			
//			if(!mapa.containsKey(d.getArea()))
//				mapa.put(d.getArea(), new ArrayList<DadosRelatorioVeiculo>());
//			
//			if(!mapa.get(d.getArea()).contains(d))
//				mapa.get(d.getArea()).add(d);
//			
//			List<Pair<Long, String>> listaProducoes = mapa.get(d.getArea()).get(mapa.get(d.getArea()).indexOf(d)).getProducoes();
//			
//			if(!listaProducoes.contains(producao))
//				listaProducoes.add(producao);
//		}
//		
//		return null;
//	}
	
	public DadosQuantitativosQualis findQuantitativosByEvento(long idEvento){
		return findQuantitativosByEventoAreaVeiculo(idEvento, null, null);
	}
	
	public DadosQuantitativosQualis findQuantitativosByArea(long idArea){
		return findQuantitativosByEventoAreaVeiculo(null, idArea, null);
	}
	
	public DadosQuantitativosQualis findQuantitativosByEventoArea(long idEvento, long idArea){
		return findQuantitativosByEventoAreaVeiculo(idEvento, idArea, null);
	}
	
	public DadosQuantitativosQualis findQuantitativosByVeiculo(long idVeiculo){
		return findQuantitativosByEventoAreaVeiculo(null, null, idVeiculo);
	}
	
	private DadosQuantitativosQualis findQuantitativosByEventoAreaVeiculo(Long idEvento, Long idArea, Long idVeiculo){
		boolean whereEvento = ValidatorUtil.isNotEmpty(idEvento);
		boolean whereArea = ValidatorUtil.isNotEmpty(idArea);
		boolean whereVeiculo = ValidatorUtil.isNotEmpty(idVeiculo);
		
		if(!whereEvento && !whereArea && !whereVeiculo)
			return new DadosQuantitativosQualis();
		
		String sql = "select /*+PARALLEL(optimizer_index_caching,20)*/ q.ID_VEICULO_PUBLICACAO, " +
			"q.ID_EVENTO_CLASSIFICACAO, q.NM_EVENTO_CLASSIFICACAO, " +
			"q.ID_AREA_AVALIACAO, q.NM_AREA_AVALIACAO, " +
			"q.ID_ADD_PRODUCAO_INTELECTUAL, q.NM_PRODUCAO, " +
			"q.SG_ESTRATO, q.AN_PRODUCAO_INTELECTUAL " +
			"from PPG_QUALIS.QUANTITATIVOS_EVENTO_CLAS q " +
			"where 1 = 1 ";
		
		if(whereEvento)
			sql += "AND q.ID_EVENTO_CLASSIFICACAO = :idEvento ";
		
		if(whereArea)
			sql += "AND q.ID_AREA_AVALIACAO = :idArea ";
		
		if(whereVeiculo)
			sql += "AND q.ID_VEICULO_PUBLICACAO = :idVeiculo ";
		
		sql += "order by q.ID_EVENTO_CLASSIFICACAO DESC, q.NM_AREA_AVALIACAO, q.NM_PRODUCAO";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if(whereEvento)
			q.setParameter("idEvento", idEvento);
		
		if(whereArea)
			q.setParameter("idArea", idArea);
		
		if(whereVeiculo)
			q.setParameter("idVeiculo", idVeiculo);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		DadosQuantitativosQualis quantitativos = new DadosQuantitativosQualis();
		
		for(int i = 0; i < lista.size(); i++){
			DetalheDadosQuantitativosQualis dado = new DetalheDadosQuantitativosQualis();
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			dado.getVeiculo().setId(parseLong(obj[j++]));
			dado.getEvento().setId(parseLong(obj[j++]));
			dado.getEvento().setNome(parseString(obj[j++]));
			dado.getArea().setId(parseLong(obj[j++]));
			dado.getArea().setNome(parseString(obj[j++]));
			dado.getProducao().setId(parseLong(obj[j++]));
			dado.getProducao().setNome(parseString(obj[j++]));
			dado.setEstrato(parseString(obj[j++]));
			dado.setAnoProducao(parseInteger(obj[j++]));
			
			quantitativos.addDado(dado);
		}
		
		return quantitativos;
	}
	
}