package br.gov.capes.sucupira.coletaonline.dao;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.coletaonline.relatorios.util.ItemProducaoRelatorioDto;
import br.gov.capes.sucupira.coletaonline.relatorios.util.MembroRelatorioDto;
import br.gov.capes.sucupira.coletaonline.relatorios.util.ProducaoRelatorioDto;

/**
 * Consultas que retornam o objeto de {@link ProducaoRelatorioDto}
 * @author Jusabe Samuel
 *
 */
public class ProducaoRelatorioDtoDao extends GenericDao{

	/**
	 * Retorna as {@link Producao} do online
	 * @param idIes
	 * @param idPrograma
	 * @param trazerTodasIes
	 * @param idTipoProducao
	 * @param idSubtipoProducao
	 * @param ano
	 * @return
	 */
	public List<ProducaoRelatorioDto> findProducoesOnline(long idIes, long idPrograma, boolean trazerTodasIes, long idTipoProducao, long idSubtipoProducao, int ano, boolean apenasQuadrienio) {
		
		String sql = 	" SELECT DISTINCT producao.ID_PRODUCAO_INTELECTUAL, producao.NM_PRODUCAO, producao.DT_PRODUCAO, " + 
						" tipo.ID_TP_PRODUCAO, tipo.NM_TP_PRODUCAO, subtipo.ID_TP_SUBTP_PRODUCAO, subtipo.NM_TP_SUBTP_PRODUCAO, producao.IN_TRAB_VINCULADO, " +
						" COALESCE(relevante.ID_RELEVANCIA_PRODUCAO, 0) as id_prod_relevante, " +
						" area.NM_AREA_CONCENTRACAO_PROGRAMA, linha.NM_LINHA_PESQUISA, projeto.NM_PROJETO, " +
						" ies.sg_instituicao_ensino, pessoa_ies.nm_pessoa as nm_ies, " +
						" programa.nm_programa, programa.cd_programa_ppg, COALESCE(idVeiculo.CD_IDENTIFICADOR_VEICULO, '-'), COALESCE(estrato.SG_ESTRATO, '-'), " +
						" COALESCE(estrato.IN_PERIODICO, 2), COALESCE(item.ID_FORMULARIO_PRODUCAO, 0), " +
						" COALESCE(item.ID_ITEM_FORMULARIO_PRODUCAO, 0) as id_tem, item.DS_TITULO_ITEM, valor.TX_VALOR, item.NR_ORDEM as nr_ordem_item, " +
		
						" COALESCE(autor.ID_AUTOR, 0) as id_autor_p, autor.NR_ORDEM as nr_ordem_autor, COALESCE(autor.NM_AUTOR, pessoa.nm_pessoa) as nome_autor, " +
						" COALESCE(rel.id_tipo_relacionamento, 0) as id_tipo_rel " +
						
						//Producao, tipo, subtipo
						" FROM ppg_online.producao producao " +
						" JOIN PPG_ONLINE.TP_PRODUCAO tipo ON tipo.ID_TP_PRODUCAO = producao.ID_TP_PRODUCAO " +
						" JOIN PPG_ONLINE.TP_SUBTP_PRODUCAO subtipo ON subtipo.ID_TP_SUBTP_PRODUCAO = producao.ID_TP_SUBTP_PRODUCAO " +
						
						//Programa e Instituição de Ensino
						" JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = producao.id_programa " +
						" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = producao.id_instituicao_ensino " +
						" JOIN corporativo.pessoa pessoa_ies ON pessoa_ies.id_pessoa = ies.id_instituicao_ensino " +
		
						//Contexto
						" LEFT JOIN PPG_ONLINE.AREA_CONCENTRACAO_PROGRAMA area ON area.ID_AREA_CONCENTRACAO_PROGRAMA = producao.ID_AREA_CONCENTRACAO_PROGRAMA " +
						" LEFT JOIN PPG_ONLINE.LINHA_PESQUISA linha ON linha.ID_LINHA_PESQUISA = producao.ID_LINHA_PESQUISA " +
						" LEFT JOIN PPG_ONLINE.PROJETO_PESQUISA projeto ON projeto.ID_PROJETO_PESQUISA = producao.ID_PROJETO_PESQUISA " +
		
						//Metadados de formulario
						" LEFT JOIN PPG_ONLINE.ITEM_FORM_PRODUCAO_VALOR valor ON valor.ID_PRODUCAO_INTELECTUAL = producao.ID_PRODUCAO_INTELECTUAL " +
						" LEFT JOIN PPG_ONLINE.ITEM_FORMULARIO_PRODUCAO item ON item.ID_ITEM_FORMULARIO_PRODUCAO = valor.ID_ITEM_FORMULARIO_PRODUCAO " +
						
						
						" LEFT JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON areaC.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " +
						" LEFT JOIN CORPORATIVO.AREA_AVALIACAO areaA ON areaA.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO " +
				
				 		" LEFT JOIN ( " + getClassificacoes(apenasQuadrienio, ano) + " ) estrato ON estrato.ID_PRODUCAO_INTELECTUAL = producao.ID_PRODUCAO_INTELECTUAL AND estrato.NM_AREA_AVALIACAO = areaA.NM_AREA_AVALIACAO " +
		
						//ISSN da Produção
						" LEFT JOIN PPG_QUALIS.VEICULO_PUBLICACAO veiculo ON veiculo.ID_veiculo_publicacao = valor.ID_VALOR_CLASSE AND valor.ID_ITEM_FORMULARIO_PRODUCAO = 975 " +	
						" LEFT JOIN PPG_QUALIS.IDENTIFICADOR_VEICULO idVeiculo ON idVeiculo.ID_IDENTIFICADOR_VEICULO = veiculo.ID_IDENTIFICADOR_VEICULO " +
						
						//Autor
						" LEFT JOIN PPG_ONLINE.AUTOR autor ON autor.ID_PRODUCAO_INTELECTUAL = producao.ID_PRODUCAO_INTELECTUAL " +
						" LEFT JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON rel.ID_RELACIONAMENTO = autor.ID_REL_AUTOR " +
						" LEFT JOIN CORPORATIVO.PAPEL_PESSOA subpapel ON subpapel.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL " +
						" LEFT JOIN CORPORATIVO.PESSOA pessoa ON pessoa.id_pessoa = subpapel.id_pessoa " +
						
						//Produção Relevante
						" LEFT JOIN ppg_online.RELEVANCIA_PRODUCAO relevante ON relevante.ID_PRODUCAO_INTELECTUAL = producao.ID_PRODUCAO_INTELECTUAL " +
						
						" WHERE tipo.ID_TP_PRODUCAO <> :idTipoTrabalho " +
						" AND producao.dh_exclusao IS NULL " +
						" AND item.DH_EXCLUSAO IS NULL ";

		if(idPrograma > 0)
			sql += " AND producao.id_programa = :idPrograma ";
		
		if(!trazerTodasIes){
			if(idIes > 0)
				sql += " AND producao.id_instituicao_ensino = :idIes ";
		}
		
		if(idTipoProducao > 0)
			sql += " AND producao.ID_TP_PRODUCAO = :idTipoProducao ";
		
		if(idSubtipoProducao > 0)
			sql += " AND producao.ID_TP_SUBTP_PRODUCAO = :idSubtipoProducao ";
		
		if(ano > 0)
			sql += " AND EXTRACT(YEAR FROM producao.DT_PRODUCAO) = :ano ";
		
		sql += " ORDER BY producao.NM_PRODUCAO, item.NR_ORDEM, autor.NR_ORDEM ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idTipoTrabalho", TipoProducao.TRABALHO_CONCLUSAO);
		q.setParameter("publicado", 6);
		q.setParameter("concluido", 7);
		q.setParameter("param", ParametrosGerais.ID_LISTA_ISSN);
		
		if(idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		
		if(!trazerTodasIes){
			if(idIes > 0)
				q.setParameter("idIes", idIes);
		}
		
		if(idTipoProducao > 0)
			q.setParameter("idTipoProducao", idTipoProducao);
		
		if(idSubtipoProducao > 0)
			q.setParameter("idSubtipoProducao", idSubtipoProducao);
		
		if(ano > 0)
			q.setParameter("ano", ano);
		
		LinkedHashMap<Long, ProducaoRelatorioDto> producoes = new LinkedHashMap<Long, ProducaoRelatorioDto>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;

			ProducaoRelatorioDto p = new ProducaoRelatorioDto();
			p.autores = new ArrayList<MembroRelatorioDto>();
			p.itens = new ArrayList<ItemProducaoRelatorioDto>();
			
			p.id = parseLong(obj[i++]);
			p.nome = (String)obj[i++];
			p.dataProducao = (Date)obj[i++];
			Long idTipo = parseLong(obj[i++]);
			p.tipo = (String)obj[i++];
			Long idSubtipo = parseLong(obj[i++]);
			p.subTipo = (String)obj[i++];
			p.possuiTrabalhoVinculado = parseLong(obj[i++]) == 1;
			p.relevante = parseLong(obj[i++]) > 1;
			
			p.area = (String)obj[i++];
			p.linhaPesquisa = (String)obj[i++];
			p.projetoPesquisa = (String)obj[i++];
			
			p.siglaIes = (String)obj[i++];
			p.nomeIes = (String)obj[i++];
			
			p.nomePrograma = (String)obj[i++];
			p.codigoPrograma = (String)obj[i++];
			
			if (idTipo == TipoProducao.BIBLIOGRAFICA && idSubtipo == SubtipoProducao.ARTIGO_EM_PERIODICO) {
				p.issn = (String)obj[i++];
			
			     p.estrato = (String)obj[i++];
			if ((parseLong(obj[i++]) == 0) || (apenasQuadrienio == false))
					p.estrato = "-";
			} else
				i += 3;
			
			p.setIdFormulario(parseLong(obj[i++]));
			
			ItemProducaoRelatorioDto item = new ItemProducaoRelatorioDto();
			item.id = parseLong(obj[i++]);
			
			if(item.id == 0)
				i += 3;
			else{
				item.nome = (String)obj[i++];
				item.valor = (String)obj[i++];
				item.numeroOrdem = parseLong(obj[i++]);
			}
			
			MembroRelatorioDto membro = new MembroRelatorioDto();
			membro.id = parseLong(obj[i++]);
			
			if(membro.id > 0){
				membro.numeroOrdem = parseLong(obj[i++]);
				membro.nome = (String)obj[i++];
				
				long idTipoRelAutor = parseLong(obj[i++]);
				if(idTipoRelAutor == 0)
					membro.categoria = "Sem Categoria";
				else{
					membro.categoria = TipoRelacionamentoPessoa.getTipoDescricao(idTipoRelAutor);
				}
			}
				
			if(!producoes.containsKey(p.getId()))
				producoes.put(p.getId(), p);
			
			if(item.id > 0 || membro.id > 0 || ValidatorUtil.isNotEmpty(p.issn) || ValidatorUtil.isNotEmpty(p.estrato)) {
				
				if(item.id > 0 && !producoes.get(p.getId()).itens.contains(item))
					producoes.get(p.getId()).itens.add(item);
					
				if(membro.id > 0 && !producoes.get(p.getId()).autores.contains(membro))
					producoes.get(p.getId()).autores.add(membro);
				
				if(ValidatorUtil.isNotEmpty(p.issn) && producoes.get(p.getId()).issn.equals("-"))
					producoes.get(p.getId()).issn = p.issn;
				
				if(ValidatorUtil.isNotEmpty(p.estrato) && producoes.get(p.getId()).estrato.equals("-"))
					producoes.get(p.getId()).estrato = p.estrato;
			}
		}
		Collection<ProducaoRelatorioDto> values = producoes.values();
		return new ArrayList<ProducaoRelatorioDto>(values);
	}
	
	private String getClassificacoes(boolean apenasQuadrienio, int ano ){
		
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
			sql += joinQuadrienio(ano);
		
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
					 "	ORDER BY a.nm_area_avaliacao ";
		
		return sql;
	}
	
	private String joinQuadrienio(int ano){
		
		String sql = " AND f.ID_EVENTO_CLASSIFICACAO IN ( " +
				     " SELECT evento.ID_EVENTO_CLASSIFICACAO " +
				     " FROM PPG_QUALIS.EVENTO_CLASSIFICACAO evento " +
				     " JOIN PPG_QUALIS.ANO_EVENTO_CLASSIFICACAO ano ON evento.ID_EVENTO_CLASSIFICACAO = ano.ID_EVENTO_CLASSIFICACAO " +
				     " WHERE ano.AN_EVENTO_CLASSIFICACAO = :ano "+
				     " GROUP BY evento.ID_EVENTO_CLASSIFICACAO " +
				     " HAVING count(ano.ID_ANO_EVENTO_CLASSIFICACAO) = 1) ";
        Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("ano", ano);
		return sql;
	
	}
	
	/**
	 * Verifica se existe algum evento qualis de quadriênio para o ano informado
	 * @param ano
	 * @return
	 */
	public boolean anoPossuiEventoQualisQuadrienio(long ano){
		
		String sql = " SELECT 1 " + 
					 " FROM PPG_QUALIS.ANO_EVENTO_CLASSIFICACAO " +
					 " WHERE ID_EVENTO_CLASSIFICACAO IN ( " +
					 " SELECT ID_EVENTO_CLASSIFICACAO " +
					 " FROM PPG_QUALIS.ANO_EVENTO_CLASSIFICACAO " +
					 " GROUP BY ID_EVENTO_CLASSIFICACAO " +
					 " HAVING count(ID_ANO_EVENTO_CLASSIFICACAO) = 4) " +
					 " AND AN_EVENTO_CLASSIFICACAO = :ano";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("ano", ano);
		
		return q.getResultList().size() > 0;
	}
	
}
