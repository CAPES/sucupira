package br.gov.capes.sucupira.coletaonline.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.coletaonline.relatorios.util.RelatorioProducaoBibliograficaDto;

public class RelatorioProducaoBibliograficaDtoDao extends GenericDao {
	
	public List<RelatorioProducaoBibliograficaDto> findProducoesByPrograma (long ano, long idPrograma, List<Long> estratos, boolean apenasQuadrienio) {
		
		String sql = " SELECT " +
						" EXTRACT(YEAR FROM producao.DT_PRODUCAO), " +
						" programa.NM_PROGRAMA, " +
						" iesPessoa.NM_PESSOA, " +
						" areaA.NM_AREA_AVALIACAO, " +
						" COALESCE(idVeiculo.CD_IDENTIFICADOR_VEICULO,'-'), " +
						" producao.NM_PRODUCAO, " +
						" COALESCE(veiculo.DS_TITULO_PADRONIZADO,'-'), " +
						" area.NM_AREA_CONCENTRACAO_PROGRAMA, " +
						" linha.NM_LINHA_PESQUISA,  " +
						" COALESCE(projeto.NM_PROJETO,'-'), " +
						" COALESCE(autor.NM_AUTOR, pessoa.nm_pessoa), " +
						" COALESCE(viewClass.SG_ESTRATO,'-'), " +
						" COALESCE(viewClass.IN_PERIODICO, 2), " +
						" COALESCE(rel.id_tipo_relacionamento,0) " +
				
				" FROM PPG_GESTAO.PROGRAMA_PPG programa " +
				
				// IES
				" JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO progIes ON progIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
				" JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.id_instituicao_ensino = progIes.id_instituicao_ensino " +
				" JOIN CORPORATIVO.PESSOA iesPessoa ON iesPessoa.id_pessoa = ies.id_instituicao_ensino " +
				
				// Produção, Tipo e Subtipo
				" JOIN PPG_ONLINE.PRODUCAO producao ON producao.ID_PROGRAMA = programa.ID_PROGRAMA and producao.id_instituicao_ensino = ies.id_instituicao_ensino  " +
				" JOIN PPG_ONLINE.TP_PRODUCAO tipo ON tipo.ID_TP_PRODUCAO = producao.ID_TP_PRODUCAO " +
				" JOIN PPG_ONLINE.TP_SUBTP_PRODUCAO subtipo ON subtipo.ID_TP_SUBTP_PRODUCAO = producao.ID_TP_SUBTP_PRODUCAO " +
				
				//Contexto
				" LEFT JOIN PPG_ONLINE.AREA_CONCENTRACAO_PROGRAMA area ON area.ID_AREA_CONCENTRACAO_PROGRAMA = producao.ID_AREA_CONCENTRACAO_PROGRAMA " +
				" LEFT JOIN PPG_ONLINE.LINHA_PESQUISA linha ON linha.ID_LINHA_PESQUISA = producao.ID_LINHA_PESQUISA " +
				" LEFT JOIN PPG_ONLINE.PROJETO_PESQUISA projeto ON projeto.ID_PROJETO_PESQUISA = producao.ID_PROJETO_PESQUISA " +
				" LEFT JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON areaC.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " +
				" LEFT JOIN CORPORATIVO.AREA_AVALIACAO areaA ON areaA.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO " +
				
				//Autor
				" LEFT JOIN PPG_ONLINE.AUTOR autor ON autor.ID_PRODUCAO_INTELECTUAL = producao.ID_PRODUCAO_INTELECTUAL " +
				" LEFT JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON rel.ID_RELACIONAMENTO = autor.ID_REL_AUTOR " +
				" LEFT JOIN CORPORATIVO.PAPEL_PESSOA subpapel ON subpapel.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL " +
				" LEFT JOIN CORPORATIVO.PESSOA pessoa ON pessoa.id_pessoa = subpapel.id_pessoa " +
				
				//ISSN
				" LEFT JOIN ( " + getClassificacoes(apenasQuadrienio) + " ) viewClass ON viewClass.ID_PRODUCAO_INTELECTUAL = producao.ID_PRODUCAO_INTELECTUAL AND viewClass.NM_AREA_AVALIACAO = areaA.NM_AREA_AVALIACAO " +
				" LEFT JOIN PPG_QUALIS.VEICULO_PUBLICACAO veiculo ON veiculo.ID_VEICULO_PUBLICACAO = viewClass.ID_VEICULO_PUBLICACAO " +
				" LEFT JOIN PPG_QUALIS.IDENTIFICADOR_VEICULO idVeiculo ON idVeiculo.ID_IDENTIFICADOR_VEICULO = veiculo.ID_IDENTIFICADOR_VEICULO " +
				
				//WHERE
				" WHERE tipo.ID_TP_PRODUCAO = :tipoProducao " +
				" AND subtipo.ID_TP_SUBTP_PRODUCAO = :subTipoProducao " +
				" AND autor.NR_ORDEM = 1 ";
		
		if (ano > 0)
			sql += " AND EXTRACT(YEAR FROM producao.DT_PRODUCAO) = :ano ";
		if (idPrograma > 0)
			sql += " AND programa.ID_PROGRAMA = :idPrograma";
		if (ValidatorUtil.isNotEmpty(estratos)) 
			sql += " AND  " + SQLUtil.gerarStringIn("viewClass.ID_ESTRATO", estratos);
		
		sql += " ORDER BY producao.NM_PRODUCAO ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("tipoProducao", TipoProducao.BIBLIOGRAFICA);
		q.setParameter("subTipoProducao", SubtipoProducao.ARTIGO_EM_PERIODICO);
		q.setParameter("publicado", 6);
		q.setParameter("concluido", 7);
		q.setParameter("param", ParametrosGerais.ID_LISTA_ISSN);
		
		if (ano > 0);
			q.setParameter("ano", ano);
		if (idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		
		List<RelatorioProducaoBibliograficaDto> producoes = new ArrayList<RelatorioProducaoBibliograficaDto>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {
			int i = 0;
			
			RelatorioProducaoBibliograficaDto p = new RelatorioProducaoBibliograficaDto();
			p.anoProducao = parseLong(obj[i++]);
			p.nomePrograma = (String) obj[i++];
			p.nomeIes = (String) obj[i++];
			p.areaAvaliacao = (String) obj[i++];
			p.cdVeiculo = (String) obj[i++];
			p.nomeProducao = (String) obj[i++];
			p.tituloPadronizado = (String) obj[i++];
			p.areaConcentracao = (String) obj[i++];
			p.linhaPesquisa = (String) obj[i++];
			p.projeto = (String) obj[i++];
			p.nomeAutor = (String) obj[i++];
			p.siglaEstrato = (String) obj[i++];
			
			if (parseLong(obj[i++]) == 0)
				p.siglaEstrato = "NP";
			
			long idTipoRelAutor = parseLong(obj[i++]);
			if (idTipoRelAutor == 0)
				p.tipoRelacionamento = "Sem Categoria";
			else
				p.tipoRelacionamento = TipoRelacionamentoPessoa.getTipoDescricao(idTipoRelAutor);
			
			producoes.add(p);
		}
		
		return producoes;
	}
	
	private String getClassificacoes(boolean apenasQuadrienio){
		String sql = "  SELECT producao.id_producao_intelectual, producao.nm_producao AS nome_producao, c.id_veiculo_publicacao, identificador.cd_identificador_veiculo, " + 
					 " veiculo.ds_titulo_padronizado, a.id_area_avaliacao, a.nm_area_avaliacao, f.ID_EVENTO_CLASSIFICACAO, e.id_estrato, e.sg_estrato, c.in_periodico, e.nm_evento_classificacao " +
					 "	FROM ( " +
					 "		SELECT itemValor.ID_VALOR_CLASSE as idVeiculo, p.ID_PRODUCAO_INTELECTUAL, p.NM_PRODUCAO " +
					 "		FROM PPG_ONLINE.ITEM_FORM_PRODUCAO_VALOR itemValor " +
					 "		JOIN PPG_ONLINE.ITEM_FORMULARIO_PRODUCAO item ON item.ID_ITEM_FORMULARIO_PRODUCAO = itemValor.ID_ITEM_FORMULARIO_PRODUCAO " +
					 "		JOIN PPG_ONLINE.PRODUCAO p ON p.ID_PRODUCAO_INTELECTUAL = itemValor.ID_PRODUCAO_INTELECTUAL " +
					 "		WHERE item.ID_LISTA = (SELECT p.DS_PARAMETRO_SISTEMA FROM PARAMETRO.PARAMETRO_SISTEMA p WHERE p.NM_PARAMETRO_SISTEMA = :param)" +
					 "	) producao " +
					 "	JOIN ( " +
					 "		SELECT c.id_veiculo_publicacao AS id_veiculo_publicacao, f.id_area_avaliacao, " + 
					 "		MAX(c.id_classificacao_veiculo) AS id_classificacao_veiculo, " + 
					 "		MAX(f.id_situacao_fase_evento_area) " + 
					 "		FROM ppg_qualis.classificacao_veiculo c " + 
					 "		JOIN ppg_qualis.fase_evento_area f ON c.id_evento_area_avaliacao = f.id_fase_evento_area ";
		
		if (apenasQuadrienio)
			sql += joinQuadrienio();
		
			sql +=	 "	JOIN ppg_qualis.situacao_fase_evento_area s ON f.id_situacao_fase_evento_area = s.id_situacao_fase_evento_area " + 
					 "	WHERE s.id_tp_sit_fase_evento_area IN (:publicado, :concluido) " +
					 "	GROUP BY c.id_veiculo_publicacao, f.id_area_avaliacao " +  
					 "	) ultimasClassificacoes ON producao.idVeiculo = ultimasClassificacoes.id_veiculo_publicacao " + 
					 "	JOIN ppg_qualis.classificacao_veiculo c ON ultimasClassificacoes.id_classificacao_veiculo = c.id_classificacao_veiculo " + 
					 "	JOIN ppg_qualis.fase_evento_area f ON c.id_evento_area_avaliacao = f.id_fase_evento_area " +
					 "	JOIN PPG_QUALIS.EVENTO_CLASSIFICACAO e on e.ID_EVENTO_CLASSIFICACAO = f.ID_EVENTO_CLASSIFICACAO " +
					 "	INNER JOIN PPG_QUALIS.ANO_EVENTO_CLASSIFICACAO ano ON e.ID_EVENTO_CLASSIFICACAO = ano.id_evento_classificacao" +
					 "	JOIN corporativo.area_avaliacao a ON f.id_area_avaliacao = a.id_area_avaliacao " + 
					 "	JOIN ppg_qualis.veiculo_publicacao veiculo ON veiculo.id_veiculo_publicacao = c.id_veiculo_publicacao " +
					 "	LEFT JOIN ppg_qualis.identificador_veiculo identificador ON identificador.id_identificador_veiculo = veiculo.id_identificador_veiculo " +
					 "	LEFT JOIN ppg_qualis.estrato e ON c.id_estrato = e.id_estrato " +
					 "	WHERE ano.an_evento_classificacao = :ano" +
					 "	ORDER BY a.nm_area_avaliacao ";
		
		return sql;
	}
	
	private String joinQuadrienio(){
		return 	" AND f.ID_EVENTO_CLASSIFICACAO IN ( " +
				" SELECT evento.ID_EVENTO_CLASSIFICACAO " +
				" FROM PPG_QUALIS.EVENTO_CLASSIFICACAO evento " +
				" JOIN PPG_QUALIS.ANO_EVENTO_CLASSIFICACAO ano ON evento.ID_EVENTO_CLASSIFICACAO = ano.ID_EVENTO_CLASSIFICACAO " +
				" GROUP BY evento.ID_EVENTO_CLASSIFICACAO " +
				" HAVING count(ano.ID_ANO_EVENTO_CLASSIFICACAO) = 4) ";
	}

}