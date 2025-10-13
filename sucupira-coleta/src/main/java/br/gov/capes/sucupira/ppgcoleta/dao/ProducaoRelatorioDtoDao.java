package br.gov.capes.sucupira.ppgcoleta.dao;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.ppgcoleta.relatoriogeral.ItemProducaoRelatorioDto;
import br.gov.capes.sucupira.ppgcoleta.relatoriogeral.MembroRelatorioDto;
import br.gov.capes.sucupira.ppgcoleta.relatoriogeral.ProducaoRelatorioDto;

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
	public List<ProducaoRelatorioDto> findProducoesOnline(long idIes, long idPrograma, boolean trazerTodasIes, long idTipoProducao, long idSubtipoProducao, int ano) {
		
		String sql = 	" SELECT DISTINCT producao.ID_PRODUCAO_INTELECTUAL, producao.NM_PRODUCAO, producao.DT_PRODUCAO, " + 
						" tipo.NM_TP_PRODUCAO, subtipo.NM_TP_SUBTP_PRODUCAO, producao.IN_TRAB_VINCULADO, " +
						" COALESCE(relevante.ID_RELEVANCIA_PRODUCAO, 0) as id_prod_relevante, " +
						" area.NM_AREA_CONCENTRACAO_PROGRAMA, linha.NM_LINHA_PESQUISA, projeto.NM_PROJETO, " +
		
						" COALESCE(item.ID_ITEM_FORMULARIO_PRODUCAO, 0) as id_tem, item.DS_TITULO_ITEM, valor.TX_VALOR, item.NR_ORDEM as nr_ordem_item, " +
		
						" COALESCE(autor.ID_AUTOR, 0) as id_autor_p, autor.NR_ORDEM as nr_ordem_autor, COALESCE(autor.NM_AUTOR, pessoa.nm_pessoa) as nome_autor, " +
						" COALESCE(rel.id_tipo_relacionamento, 0) as id_tipo_rel " +
						
						//Producao, tipo, subtipo
						" FROM ppg_online.producao producao " +
						" JOIN PPG_ONLINE.TP_PRODUCAO tipo ON tipo.ID_TP_PRODUCAO = producao.ID_TP_PRODUCAO " +
						" JOIN PPG_ONLINE.TP_SUBTP_PRODUCAO subtipo ON subtipo.ID_TP_SUBTP_PRODUCAO = producao.ID_TP_SUBTP_PRODUCAO " +
		
						//Contexto
						" LEFT JOIN PPG_ONLINE.AREA_CONCENTRACAO_PROGRAMA area ON area.ID_AREA_CONCENTRACAO_PROGRAMA = producao.ID_AREA_CONCENTRACAO_PROGRAMA " +
						" LEFT JOIN PPG_ONLINE.LINHA_PESQUISA linha ON linha.ID_LINHA_PESQUISA = producao.ID_LINHA_PESQUISA " +
						" LEFT JOIN PPG_ONLINE.PROJETO_PESQUISA projeto ON projeto.ID_PROJETO_PESQUISA = producao.ID_PROJETO_PESQUISA " +
		
						//Metadados de formulario
						" LEFT JOIN PPG_ONLINE.ITEM_FORM_PRODUCAO_VALOR valor ON valor.ID_PRODUCAO_INTELECTUAL = producao.ID_PRODUCAO_INTELECTUAL " +
						" LEFT JOIN PPG_ONLINE.ITEM_FORMULARIO_PRODUCAO item ON item.ID_ITEM_FORMULARIO_PRODUCAO = valor.ID_ITEM_FORMULARIO_PRODUCAO " +
		
						//Autor
						" LEFT JOIN PPG_ONLINE.AUTOR autor ON autor.ID_PRODUCAO_INTELECTUAL = producao.ID_PRODUCAO_INTELECTUAL " +
						" LEFT JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON rel.ID_RELACIONAMENTO = autor.ID_REL_AUTOR " +
						" LEFT JOIN CORPORATIVO.PAPEL_PESSOA subpapel ON subpapel.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL " +
						" LEFT JOIN CORPORATIVO.PESSOA pessoa ON pessoa.id_pessoa = subpapel.id_pessoa " +
						
						//Produção Relevante
						" LEFT JOIN ppg_online.RELEVANCIA_PRODUCAO relevante ON relevante.ID_PRODUCAO_INTELECTUAL = producao.ID_PRODUCAO_INTELECTUAL " +
						
						" WHERE tipo.ID_TP_PRODUCAO <> :idTipoTrabalho " +
						" AND producao.dh_exclusao IS NULL ";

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
			p.tipo = (String)obj[i++];
			p.subTipo = (String)obj[i++];
			p.possuiTrabalhoVinculado = parseLong(obj[i++]) == 1;
			p.relevante = parseLong(obj[i++]) > 1;
			
			p.area = (String)obj[i++];
			p.linhaPesquisa = (String)obj[i++];
			p.projetoPesquisa = (String)obj[i++];
			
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
			
			if(item.id > 0 || membro.id > 0){
				
				if(item.id > 0 && !producoes.get(p.getId()).itens.contains(item))
					producoes.get(p.getId()).itens.add(item);
					
				if(membro.id > 0 && !producoes.get(p.getId()).autores.contains(membro))
					producoes.get(p.getId()).autores.add(membro);
			}
		}
		Collection<ProducaoRelatorioDto> values = producoes.values();
		return new ArrayList<ProducaoRelatorioDto>(values);
	}
	
}
