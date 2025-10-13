package br.gov.capes.sucupira.qualis.service.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItem;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoDadoItemFormulario;
import br.gov.capes.sucupira.qualis.dominio.TipoSituacaoFaseEventoArea;
import br.gov.capes.sucupira.qualis.service.dto.ClassificacaoVeiculoDTO;
import br.gov.capes.sucupira.qualis.service.dto.ProducaoDTO;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class ClassificacaoVeiculoServiceDao extends GenericDao{
	
	/**
	 * 
	 * 
	 * @param idsProducao
	 * @return
	 */
	public List<ClassificacaoVeiculoDTO> findClassificacoesByProducoes(List<Long> idsProducao){
		String sql = "SELECT producao.id_producao_intelectual, producao.nm_producao AS nome_producao, c.id_veiculo_publicacao, " +
				"identificador.cd_identificador_veiculo, veiculo.ds_titulo_padronizado, a.nm_area_avaliacao, f.id_evento_classificacao, e.sg_estrato " +
				"FROM ( " +
				"    SELECT itemValor.ID_VALOR_CLASSE as idVeiculo, p.ID_PRODUCAO_INTELECTUAL, p.NM_PRODUCAO " +
				"    FROM PPG_ONLINE.ITEM_FORM_PRODUCAO_VALOR itemValor " +
				"    JOIN PPG_ONLINE.ITEM_FORMULARIO_PRODUCAO item " +
				"      ON item.ID_ITEM_FORMULARIO_PRODUCAO = itemValor.ID_ITEM_FORMULARIO_PRODUCAO " +
				"    JOIN PPG_ONLINE.PRODUCAO p " +
				"      ON p.ID_PRODUCAO_INTELECTUAL = itemValor.ID_PRODUCAO_INTELECTUAL " +
				"    WHERE item.id_lista = :idLista AND item.id_tipo_dado = :idTipoDado " +
				") producao " +
				"JOIN ( " +
				"  SELECT c.id_veiculo_publicacao AS id_veiculo_publicacao, f.id_area_avaliacao, " +
				"  MAX(c.id_classificacao_veiculo) AS id_classificacao_veiculo, " +
				"  MAX(f.id_situacao_fase_evento_area) " +
				"  FROM ppg_qualis.classificacao_veiculo c " +
				"  JOIN ppg_qualis.fase_evento_area f " +
				"    ON c.id_evento_area_avaliacao = f.id_fase_evento_area " +
				"  JOIN ppg_qualis.situacao_fase_evento_area s " +
				"    ON f.id_situacao_fase_evento_area = s.id_situacao_fase_evento_area " +
				"  WHERE s.id_tp_sit_fase_evento_area IN (:concluido, :publicado) " +
				"  GROUP BY c.id_veiculo_publicacao, f.id_area_avaliacao " +
				") ultimasClassificacoes " +
				"  ON producao.idVeiculo = ultimasClassificacoes.id_veiculo_publicacao " +
				"JOIN ppg_qualis.classificacao_veiculo c " +
				"    ON ultimasClassificacoes.id_classificacao_veiculo = c.id_classificacao_veiculo " +
				"JOIN ppg_qualis.fase_evento_area f " +
				"  ON c.id_evento_area_avaliacao = f.id_fase_evento_area " +
				"JOIN corporativo.area_avaliacao a " +
				"  ON f.id_area_avaliacao = a.id_area_avaliacao " +
				"JOIN ppg_qualis.veiculo_publicacao veiculo " +
				"  ON veiculo.id_veiculo_publicacao = c.id_veiculo_publicacao " +
				"LEFT JOIN ppg_qualis.identificador_veiculo identificador " +
				"  ON identificador.id_identificador_veiculo = veiculo.id_identificador_veiculo " +
				"LEFT JOIN ppg_qualis.estrato e " +
				"  ON c.id_estrato = e.id_estrato " +
				"WHERE c.id_tp_subtp_producao = :idSubtipoProducao " +
				//"AND producao.ID_PRODUCAO_INTELECTUAL = 586306 " +
				" AND " + SQLUtil.gerarStringIn("producao.id_producao_intelectual", idsProducao) +
				"ORDER BY a.nm_area_avaliacao";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idLista", ListaValorItem.ID_VEICULO);
		q.setParameter("idTipoDado", TipoDadoItemFormulario.AUTOCOMPLETE);
		q.setParameter("concluido", TipoSituacaoFaseEventoArea.CONCLUIDO);
		q.setParameter("publicado", TipoSituacaoFaseEventoArea.PUBLICADO);
		q.setParameter("idSubtipoProducao", SubtipoProducao.ARTIGO_EM_PERIODICO);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<ClassificacaoVeiculoDTO> classificacoes = new ArrayList<ClassificacaoVeiculoDTO>();
		
		for(int i = 0; i < lista.size(); i++){
			ClassificacaoVeiculoDTO c = new ClassificacaoVeiculoDTO();
			c.setProducao(new ProducaoDTO());
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			c.setIdVeiculo(parseLong(obj[j++]));
			c.setVeiculo(parseString(obj[j++]));
			c.setIssn(parseString(obj[j++]));
			c.setEstrato(parseString(obj[j++]));
			c.setArea(parseString(obj[j++]));
			c.getProducao().setId(parseLong(obj[j++]));
			c.getProducao().setNome(parseString(obj[j++]));
			
			classificacoes.add(c);
		}
		
		return classificacoes;
	}
	
}