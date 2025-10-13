package br.gov.capes.sucupira.qualis.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.qualis.dominio.TipoSituacaoFaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.VeiculoPublicacao;

/**
 * Responsável realizar as consultas que diz respeito às unificações de veículos.
 *
 * @author Thalisson Muriel
 *
 */
public class UnificacaoVeiculosDao extends GenericDao{
	
	/**
	 * Responsável por recuperar as unificações de veículos do último evento de acordo com a área de avaliação.
	 * 
	 * @param idArea
	 * @return
	 */
	public Map<Long, List<Long>> findVeiculosUnificadosByArea(long idArea, List<Long> idsVeiculos){
		String sql = "SELECT c.id_veiculo_publicacao AS id_veiculo_unificado, " +
				"c.id_veiculo_unificado AS id_veiculo_principal " +
				"FROM ppg_qualis.classificacao_veiculo c " +
				"JOIN ppg_qualis.fase_evento_area f " +
				"	ON c.id_evento_area_avaliacao = f.id_fase_evento_area " +
				"		AND f.id_area_avaliacao = :idArea " +
				"		AND f.id_evento_classificacao = " +
				"(" +
				"		SELECT MAX(f.id_evento_classificacao) " +
				"		FROM ppg_qualis.fase_evento_area f " +
				"		JOIN ppg_qualis.situacao_fase_evento_area s " +
				"  			ON f.id_situacao_fase_evento_area = s.id_situacao_fase_evento_area " +
				"		WHERE f.id_area_avaliacao = :idArea " +
				"		AND s.id_tp_sit_fase_evento_area IN (:concluido, :publicado) " +
				") " +
				"WHERE c.id_veiculo_unificado IS NOT NULL " +
				"AND " + SQLUtil.gerarStringIn("c.id_veiculo_unificado", idsVeiculos);
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idArea", idArea);
		q.setParameter("concluido", TipoSituacaoFaseEventoArea.CONCLUIDO);
		q.setParameter("publicado", TipoSituacaoFaseEventoArea.PUBLICADO);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<Long, List<Long>> mapaUnificacoesVeiculos = new HashMap<Long, List<Long>>();
		
		for(int i = 0; i < lista.size(); i++){
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			Long idVeiculoUnificado = parseLong(obj[j++]);
			Long idVeiculoPrincipal = parseLong(obj[j++]);
			
			if(!mapaUnificacoesVeiculos.containsKey(idVeiculoPrincipal))
				mapaUnificacoesVeiculos.put(idVeiculoPrincipal, new ArrayList<Long>());
			
			mapaUnificacoesVeiculos.get(idVeiculoPrincipal).add(idVeiculoUnificado);
		}
		
		return mapaUnificacoesVeiculos;
	}
	
	/**
	 * Responsável por recuperar as veículos de publicação onde nas classificações foram considerados como não periódicos.
	 * 
	 * @param idArea
	 * @return
	 */
	public List<Long> findVeiculosNaoPeriodicos(long idArea){
		String sql = "SELECT c.id_veiculo_publicacao " +
				"FROM ppg_qualis.classificacao_veiculo c " +
				"JOIN ppg_qualis.fase_evento_area f " +
				"	ON c.id_evento_area_avaliacao = f.id_fase_evento_area " +
				"JOIN ( " +
				"  SELECT c.id_veiculo_publicacao AS id_veiculo_publicacao, f.id_area_avaliacao, " +
				"  MAX(c.id_classificacao_veiculo) AS id_classificacao_veiculo, " +
				"  MAX(f.id_situacao_fase_evento_area) " +
				"  FROM ppg_qualis.classificacao_veiculo c " +
				"  JOIN ppg_qualis.fase_evento_area f " +
				"    ON c.id_evento_area_avaliacao = f.id_fase_evento_area " +
				"  JOIN ppg_qualis.situacao_fase_evento_area s " +
				"    ON f.id_situacao_fase_evento_area = s.id_situacao_fase_evento_area " +
				"  WHERE f.id_area_avaliacao = :idArea " +
				"  AND s.id_tp_sit_fase_evento_area IN (:concluido, :publicado) " +
				"  GROUP BY c.id_veiculo_publicacao, f.id_area_avaliacao " +
				") classificacoesAnteriores " +
				"	ON c.id_veiculo_publicacao = classificacoesAnteriores.id_veiculo_publicacao " +
				"		AND f.id_area_avaliacao = classificacoesAnteriores.id_area_avaliacao " +
				"WHERE c.in_periodico = 0 ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idArea", idArea);
		q.setParameter("concluido", TipoSituacaoFaseEventoArea.CONCLUIDO);
		q.setParameter("publicado", TipoSituacaoFaseEventoArea.PUBLICADO);
		
		@SuppressWarnings("unchecked")
		List<Long> lista = q.getResultList();
		
		return lista;
	}
	
	/**
	 * Responsável por recuperar as veículos de publicação unificados.
	 * 
	 * @param idArea
	 * @param issn
	 * @param titulo
	 * @return
	 */
	public Map<AreaAvaliacao, List<VeiculoPublicacao>> relatorioVeiculosUnificados(Long idEvento, Long idArea, String issn, String titulo){
		boolean whereArea = (idArea != null && idArea > 0);
		boolean whereIssn = (issn != null && !issn.isEmpty());
		boolean whereTitulo = (titulo != null && !titulo.isEmpty());
		
		String sql = "SELECT c.id_veiculo_unificado AS veiculo_principal, " +
				"issn_veiculo_principal.id_identificador_veiculo AS id_issn_veiculo_principal, " +
				"issn_veiculo_principal.cd_identificador_veiculo AS issn_veiculo_principal, " +
				"veiculo_principal.ds_titulo_padronizado AS titulo_veiculo_principal, " +
				"c.id_veiculo_publicacao AS veiculo_unificado, " +
				"issn_veiculo_unificado.id_identificador_veiculo AS id_issn_veiculo_unificado, " +
				"issn_veiculo_unificado.cd_identificador_veiculo AS issn_veiculo_unificado, " +
				"veiculo_unificado.ds_titulo_padronizado AS titulo_veiculo_unificado, " +
				"area.id_area_avaliacao, area.nm_area_avaliacao " +
				"FROM ppg_qualis.classificacao_veiculo c " +
				"JOIN ppg_qualis.fase_evento_area f " +
				"  ON f.id_fase_evento_area = c.id_evento_area_avaliacao" +
				"		AND f.id_evento_classificacao = :idEvento ";
		
		if(whereArea)
			sql += "AND f.id_area_avaliacao = :idArea ";
		
		sql +=	"JOIN corporativo.area_avaliacao area " +
				"  ON f.id_area_avaliacao = area.id_area_avaliacao " +
				"JOIN ppg_qualis.veiculo_publicacao veiculo_principal " +
				"  ON c.id_veiculo_unificado = veiculo_principal.id_veiculo_publicacao " +
				"LEFT JOIN ppg_qualis.identificador_veiculo issn_veiculo_principal " +
				"  ON veiculo_principal.id_identificador_veiculo = issn_veiculo_principal.id_identificador_veiculo " +
				"JOIN ppg_qualis.veiculo_publicacao veiculo_unificado " +
				"  ON c.id_veiculo_publicacao = veiculo_unificado.id_veiculo_publicacao " +
				"LEFT JOIN ppg_qualis.identificador_veiculo issn_veiculo_unificado " +
				"  ON veiculo_unificado.id_identificador_veiculo = issn_veiculo_unificado.id_identificador_veiculo " +
				"WHERE c.id_tp_subtp_producao = :periodico " +
				"AND id_veiculo_unificado IS NOT NULL ";
		
		if(whereTitulo)
			sql += "AND (TRIM(UPPER(veiculo_principal.ds_titulo_padronizado)) LIKE :titulo " +
					"OR TRIM(UPPER(veiculo_unificado.ds_titulo_padronizado)) LIKE :titulo) ";
		
		if(whereIssn)
			sql += "AND (TRIM(UPPER(issn_veiculo_principal.cd_identificador_veiculo)) LIKE :issn " +
					"OR TRIM(UPPER(issn_veiculo_unificado.cd_identificador_veiculo)) LIKE :issn) ";
		
		sql += "ORDER BY area.nm_area_avaliacao, titulo_veiculo_principal, titulo_veiculo_unificado";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("periodico", SubtipoProducao.ARTIGO_EM_PERIODICO);
		q.setParameter("idEvento", idEvento);
		
		if(whereArea)
			q.setParameter("idArea", idArea);
		
		if(whereIssn)
			q.setParameter("issn", "%"+issn.toUpperCase()+"%");
		
		if(whereTitulo)
			q.setParameter("titulo", "%"+titulo.toUpperCase()+"%");
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<AreaAvaliacao, List<VeiculoPublicacao>> mapaAreaVeiculos = new LinkedHashMap<AreaAvaliacao, List<VeiculoPublicacao>>();
		
		for(int i = 0; i < lista.size(); i++){
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			AreaAvaliacao area = new AreaAvaliacao();
			VeiculoPublicacao veiculoPrincipal = new VeiculoPublicacao();
			VeiculoPublicacao veiculoUnificado = new VeiculoPublicacao();
			
			veiculoPrincipal.inicializaDados();
			veiculoPrincipal.setId(parseLong(obj[j++]));
			veiculoPrincipal.getIdentificador().setId(parseLong(obj[j++]));
			veiculoPrincipal.getIdentificador().setCodigo(parseString(obj[j++]));
			veiculoPrincipal.setTitulo(parseString(obj[j++]));
			
			veiculoUnificado.inicializaDados();
			veiculoUnificado.setId(parseLong(obj[j++]));
			veiculoUnificado.getIdentificador().setId(parseLong(obj[j++]));
			veiculoUnificado.getIdentificador().setCodigo(parseString(obj[j++]));
			veiculoUnificado.setTitulo(parseString(obj[j++]));
			veiculoUnificado.setIdVeiculoUnificado(veiculoPrincipal.getId());
			
			area.setId(parseLong(obj[j++]));
			area.setNome(parseString(obj[j++]));
			
			if(!mapaAreaVeiculos.containsKey(area))
				mapaAreaVeiculos.put(area, new ArrayList<VeiculoPublicacao>());
			
			if(!mapaAreaVeiculos.get(area).contains(veiculoPrincipal))
				mapaAreaVeiculos.get(area).add(veiculoPrincipal);
			
			if(!mapaAreaVeiculos.get(area).get(mapaAreaVeiculos.get(area).indexOf(veiculoPrincipal)).getVeiculosUnificados().contains(veiculoUnificado))
				mapaAreaVeiculos.get(area).get(mapaAreaVeiculos.get(area).indexOf(veiculoPrincipal)).getVeiculosUnificados().add(veiculoUnificado);
		}
		
		return mapaAreaVeiculos;
	}
	
}