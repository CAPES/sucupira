package br.gov.capes.sucupira.coletaonline.relatorios.dao;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.dbutils.QueryRunner;

import br.gov.capes.arq.dao.GenericOracleDao;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.EventoClassificacaoProducaoIntelectualDto;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.RelatorioClassificacaoProducaoIntelectualDto;

public class RelatorioClassificacaoProducaoIntelectualDao extends GenericOracleDao {
	
	private static final long serialVersionUID = 1170769626685097921L;
	
	private static final Integer ID_LISTA_FORMULARIO_PTT_CORRESPONDENCIA = 324;
	private static final Integer ID_ITEM_FORMULARIO_NOME_EVENTO_ANAIS = 686;
	private static final Integer ANO_BASE = 2017;
	private static final Integer ANO_BASE_LIMITE_PRODUCAO_CLASSIFICACAO = 2023;
	//private static final String ANO_BASE_LIMITE_PRODUCAO_CLASSIFICACAO = ParametroHelper.getInstance().getParametro(ParametrosGerais.ANO_BASE_LIMITE_PRODUCAO_CLASSIFICACAO);
	
	public Map<EventoClassificacaoProducaoIntelectualDto, List<RelatorioClassificacaoProducaoIntelectualDto>> findAllProducoesByPrograma(String cdPrograma) throws SQLException{
		
		QueryRunner q = new QueryRunner(ds);
		
		String sql = " SELECT p.ID_ADD_PRODUCAO_INTELECTUAL, " + 
				"        p.CD_PROGRAMA, " + 
				"        p.NM_PROGRAMA, " + 
				"        p.SG_IES, " + 
				"        p.NM_IES, " + 
				"        p.AN_BASE, " + 
				"        p.NM_PRODUCAO, " + 
				"        p.NM_EVENTO_CLASSIFICACAO, " + 
				"		 p.ID_TIPO_PRODUCAO, " +
				"        p.NM_TIPO_PRODUCAO, " +
				"		 p.ID_SUBTIPO_PRODUCAO, " +
				"        p.NM_SUBTIPO_PRODUCAO, " + 
				"        p.SG_ESTRATO, " + 
				"		 p.IN_GLOSA, " +
				"        p.CD_IDENTIFICADOR_VEICULO, " + 
				"        p.DS_TITULO_PADRONIZADO, " + 
				"        pttCorrespondecia.VL_ITEM_FORMULARIO as vl_correspondencia, " + 
				"        eventoAnais.VL_ITEM_FORMULARIO as valor_nm_evento, " +
				"  	     autor.NM_AUTOR" +	
				" FROM ADD_SNPG.producao_intelectual p " + 
				" JOIN ADD_SNPG.producao_autor autor ON autor.ID_ADD_PRODUCAO_INTELECTUAL = p.ID_ADD_PRODUCAO_INTELECTUAL " +
				" LEFT JOIN ADD_SNPG.producao_detalhe pttCorrespondecia ON pttCorrespondecia.ID_ADD_PRODUCAO_INTELECTUAL = p.ID_ADD_PRODUCAO_INTELECTUAL " + 
				" AND pttCorrespondecia.id_lista = " + ID_LISTA_FORMULARIO_PTT_CORRESPONDENCIA +
				" LEFT JOIN ADD_SNPG.producao_detalhe eventoAnais ON eventoAnais.ID_ADD_PRODUCAO_INTELECTUAL = p.ID_ADD_PRODUCAO_INTELECTUAL " + 
				" AND eventoAnais.id_item_formulario = " + ID_ITEM_FORMULARIO_NOME_EVENTO_ANAIS +
				" WHERE p.an_base >=  " + ANO_BASE + 
				" AND p.an_base !=  " + ANO_BASE_LIMITE_PRODUCAO_CLASSIFICACAO +
				" AND p.cd_programa = ? " + 
				" AND p.nm_evento_classificacao IS NOT NULL " +
				" ORDER BY p.NM_EVENTO_CLASSIFICACAO, p.NM_PRODUCAO asc";
		
		List<Object> params = new ArrayList<Object>();
		params.add(cdPrograma);
					 
		List<Object[]> lista = q.query(con, sql, resultSetList, params.toArray());
		
		if(ValidatorUtil.isEmpty(lista))
			return null;
		
		Map<EventoClassificacaoProducaoIntelectualDto, List<RelatorioClassificacaoProducaoIntelectualDto>> mapEventoProducoes = 
				new HashMap<EventoClassificacaoProducaoIntelectualDto, List<RelatorioClassificacaoProducaoIntelectualDto>>();
		
		for(Object[] obj: lista) {
			int i = 0;
			
			RelatorioClassificacaoProducaoIntelectualDto producaoDto = new RelatorioClassificacaoProducaoIntelectualDto();
			producaoDto.setIdAddProducao(parseLong(obj[i++]));
			producaoDto.setCdPrograma(parseString(obj[i++]));
			producaoDto.setNomePrograma(parseString(obj[i++]));
			producaoDto.setSgIes(parseString(obj[i++]));
			producaoDto.setNomeIes(parseString(obj[i++]));
			producaoDto.setAnoBase(parseInteger(obj[i++]));
			producaoDto.setNomeProducao(parseString(obj[i++]));
			producaoDto.setNomeEventoClassificacao(parseString(obj[i++]));
			producaoDto.setIdTpProducao(parseLong(obj[i++]));
			producaoDto.setNomeTpProducao(parseString(obj[i++]));
			producaoDto.setIdSubTpProducao(parseLong(obj[i++]));
			producaoDto.setNomeSubTpProducao(parseString(obj[i++]));
			producaoDto.setEstrato(parseString(obj[i++]));
			producaoDto.setInGlosa(parseBoolean(obj[i++]));
			producaoDto.setCdIdentificadorVeiculo(parseString(obj[i++]));
			producaoDto.setTituloPadronizado(parseString(obj[i++]));
			producaoDto.setPttCorrespondencia(parseString(obj[i++]));
			producaoDto.setEventoAnais(parseString(obj[i++]));
			producaoDto.setNomeAutor(parseString(obj[i++]));
			
			EventoClassificacaoProducaoIntelectualDto eventoDto = new EventoClassificacaoProducaoIntelectualDto();
			eventoDto.setNomeEvento(producaoDto.getNomeEventoClassificacao());
			
			if(!producaoDto.getNomeEventoClassificacao().equalsIgnoreCase("NÃO CLASSIFICADO")) {
				eventoDto.setIdTpProducao(producaoDto.getIdTpProducao());
				
				if(producaoDto.getIdSubTpProducao() == SubtipoProducao.ARTIGO_EM_PERIODICO || producaoDto.getIdSubTpProducao() == SubtipoProducao.TRABALHO_EM_ANAIS)
					eventoDto.setIdSubTpProducao(producaoDto.getIdSubTpProducao());
			}
			
			if(!mapEventoProducoes.containsKey(eventoDto)) {
				mapEventoProducoes.put(eventoDto, new ArrayList<RelatorioClassificacaoProducaoIntelectualDto>());
				mapEventoProducoes.get(eventoDto).add(producaoDto);
			} else {
				if(mapEventoProducoes.get(eventoDto).contains(producaoDto)) {
					int index = mapEventoProducoes.get(eventoDto).indexOf(producaoDto);
					String autor = mapEventoProducoes.get(eventoDto).get(index).getNomeAutor();
					if(ValidatorUtil.isNotEmpty(autor))
						mapEventoProducoes.get(eventoDto).get(index).setNomeAutor(autor + ", " +producaoDto.getNomeAutor());
				} else 
					mapEventoProducoes.get(eventoDto).add(producaoDto);
			}
		}
		
		return mapEventoProducoes;
	}
	
	public boolean checkExistenciaProducoesByPrograma(String cdPrograma) throws SQLException{
		
		QueryRunner q = new QueryRunner(ds);
		
		String sql = " SELECT count(1) " + 
				" FROM ADD_SNPG.producao_intelectual pi " + 
				" WHERE pi.cd_programa = ? " +
				" AND pi.an_base >= " + ANO_BASE;
		
		List<Object> params = new ArrayList<Object>();
		params.add(cdPrograma);
					 
		List<Object[]> result = q.query(con, sql, resultSetList, params.toArray());
		BigDecimal total = (BigDecimal) result.get(0)[0];
		int res = total.compareTo(new BigDecimal(0));
		
		return res > 0;
	}
}
