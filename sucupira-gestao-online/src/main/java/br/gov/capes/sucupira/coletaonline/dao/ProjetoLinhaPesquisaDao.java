package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.TreeSet;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoLinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;

/**
 * DAO responsável por realizar consultas sobrea a entidade {@link ProjetoLinhaPesquisa}
 * @author Jusabe Samuel
 */
public class ProjetoLinhaPesquisaDao extends GenericDao{

	/**
	 * Busca os {@link ProjetoLinhaPesquisa} agrupados por {@link ProjetoPesquisa}
	 * @param idsProjetos
	 * @return
	 */
	public HashMap<ProjetoPesquisa, List<ProjetoLinhaPesquisa>> findByProjetoPesquisa(Collection<Long> idsProjetos){
		return privateFindGeral(idsProjetos, 0, false, null);
	}
	
	/**
	 * Busca o {@link ProjetoLinhaPesquisa} de um ano grupados por {@link ProjetoPesquisa}
	 * @param idsProjetos
	 * @param ano
	 * @return
	 */
	public HashMap<ProjetoPesquisa, ProjetoLinhaPesquisa> findByProjetoPesquisaAno(Collection<Long> idsProjetos, int ano){
		HashMap<ProjetoPesquisa, ProjetoLinhaPesquisa> mapaRetorno = new HashMap<>();
		HashMap<ProjetoPesquisa, List<ProjetoLinhaPesquisa>> mapa = privateFindGeral(idsProjetos, ano, false, null);
		for(Entry<ProjetoPesquisa, List<ProjetoLinhaPesquisa>> entry : mapa.entrySet()){
			mapaRetorno.put(entry.getKey(), entry.getValue().get(0));
		}
		return mapaRetorno;
	}
	
	/**
	 * Busca os {@link ProjetoLinhaPesquisa} de um {@link ProjetoPesquisa}
	 * @param idProjeto
	 * @return
	 */
	public TreeSet<ProjetoLinhaPesquisa> findByProjetoPesquisa(long idProjeto){
		HashMap<ProjetoPesquisa, List<ProjetoLinhaPesquisa>> mapa = privateFindGeral(Arrays.asList(idProjeto), 0, false, null);
		List<ProjetoLinhaPesquisa> listaMapa = mapa.get(new ProjetoPesquisa(idProjeto));
		TreeSet<ProjetoLinhaPesquisa> retorno = null;
		if(listaMapa != null){
			retorno = new TreeSet<>();
			for(ProjetoLinhaPesquisa p : listaMapa){
				retorno.add(p);
			}
		}
		return retorno;
	}
	
	/**
	 * Busca pelos {@link ProjetoLinhaPesquisa} de um {@link ProjetoPesquisa} que não estão presentes em uma lista informada.
	 * @param idProjeto
	 * @param idsProjetoLinhaPesquisa
	 * @return
	 */
	public List<ProjetoLinhaPesquisa> findByProjetoPesquisaNotInProjetoLinhaPesquisa(long idProjeto, Collection<Long> idsProjetoLinhaPesquisa){
		HashMap<ProjetoPesquisa, List<ProjetoLinhaPesquisa>> mapa = privateFindGeral(Arrays.asList(idProjeto), 0, false, idsProjetoLinhaPesquisa);
		List<ProjetoLinhaPesquisa> listaMapa = mapa.get(new ProjetoPesquisa(idProjeto));
		if(listaMapa == null){
			listaMapa = new ArrayList<>();
		}
		return listaMapa;
	}
	
	/**
	 * Busca todos os {@link ProjetoLinhaPesquisa} agrupados pelo {@link ProjetoPesquisa}
	 * @param idsProjetos
	 * @param ano
	 * @param inOrNotInIdsProjetoLinhaPesquisa
	 * @param idsProjetoLinhaPesquisa
	 * @return
	 */
	public HashMap<ProjetoPesquisa, List<ProjetoLinhaPesquisa>> privateFindGeral(Collection<Long> idsProjetos, int ano, boolean inOrNotInIdsProjetoLinhaPesquisa, Collection<Long> idsProjetoLinhaPesquisa){
		
		String sql = " SELECT projeto_linha.id_projeto_linha_pesquisa, projeto_linha.dt_inicio, " +
					 " projeto_linha.id_projeto_pesquisa, " +
					 " linha.id_linha_pesquisa, linha.nm_linha_pesquisa, linha.DS_LINHA_PESQUISA, " +
					 " linha.dh_inicio as dh_inicio_linha, linha.dh_fim as dh_fim_linha," +
					 " area.id_area_concentracao_programa, area.nm_area_concentracao_programa, " +
					 " area.dh_inicio as dh_inicio_area, area.dh_fim as dh_fim_area " +
					 
					 " FROM ppg_online.projeto_linha_pesquisa projeto_linha " +
					 " JOIN ppg_online.linha_pesquisa linha ON linha.id_linha_pesquisa = projeto_linha.id_linha_pesquisa " +
					 " LEFT JOIN ppg_online.area_concentracao_programa area ON area.id_area_concentracao_programa = linha.id_area_concentracao_programa " +
					 
					 " WHERE 1=1 ";
		
		if(isNotEmpty(idsProjetos)){
			sql += " AND " + SQLUtil.gerarStringIn("projeto_linha.id_projeto_pesquisa", idsProjetos);
		}
		
		if(isNotEmpty(idsProjetoLinhaPesquisa)){
			if(inOrNotInIdsProjetoLinhaPesquisa){
				sql += " AND " + SQLUtil.gerarStringIn("projeto_linha.id_projeto_linha_pesquisa", idsProjetoLinhaPesquisa);
			}else{
				sql += " AND " + SQLUtil.gerarStringNotIn("projeto_linha.id_projeto_linha_pesquisa", idsProjetoLinhaPesquisa);
			}
		}
		
		if(ano > 0){
			sql += " AND projeto_linha.dt_inicio = ( " +
					 "	SELECT MAX(max_ano.dt_inicio) " +
					 "	FROM ppg_online.projeto_linha_pesquisa max_ano " +
					 "	WHERE max_ano.id_projeto_pesquisa = projeto_linha.id_projeto_pesquisa" +
					 "	AND EXTRACT(YEAR FROM max_ano.dt_inicio) <= :ano " +
					 " ) ";
		}
		
		sql += " ORDER BY projeto_linha.dt_inicio ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if(ano > 0){
			q.setParameter("ano", ano);
		}
		
		HashMap<ProjetoPesquisa, List<ProjetoLinhaPesquisa>> mapa = new HashMap<ProjetoPesquisa, List<ProjetoLinhaPesquisa>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			ProjetoLinhaPesquisa projetoLinha = new ProjetoLinhaPesquisa();
			projetoLinha.setId(parseLong(obj[i++]));
			projetoLinha.setDataInicio(parseDate(obj[i++]));
			projetoLinha.setProjetoPesquisa(new ProjetoPesquisa(parseLong(obj[i++])));
			
			projetoLinha.setLinhaPesquisa(new LinhaPesquisa());
			projetoLinha.getLinhaPesquisa().setId(parseLong(obj[i++]));
			projetoLinha.getLinhaPesquisa().setNome(parseString(obj[i++]));
			projetoLinha.getLinhaPesquisa().setDescricao(parseString(obj[i++]));
			projetoLinha.getLinhaPesquisa().setDhInicio(parseDate(obj[i++]));
			projetoLinha.getLinhaPesquisa().setDhFim(parseDate(obj[i++]));
			
			projetoLinha.getLinhaPesquisa().setAreaConcentracaoPrograma(new AreaConcentracaoPrograma(parseLong(obj[i++])));
			projetoLinha.getLinhaPesquisa().getAreaConcentracaoPrograma().setNome(parseString(obj[i++]));
			projetoLinha.getLinhaPesquisa().getAreaConcentracaoPrograma().setDataInclusao(parseDate(obj[i++]));
			projetoLinha.getLinhaPesquisa().getAreaConcentracaoPrograma().setDataExclusao(parseDate(obj[i++]));
			
			if(!mapa.containsKey(projetoLinha.getProjetoPesquisa())){
				mapa.put(projetoLinha.getProjetoPesquisa(), new ArrayList<ProjetoLinhaPesquisa>());
			}
			
			mapa.get(projetoLinha.getProjetoPesquisa()).add(projetoLinha);
		}
		
		return mapa;
	}
	
	public long findQuantitativoProjetoLinhaPesquisa(long ano, long idIes, long idPrograma) {
		
		String sql = 	" SELECT COUNT(linha.ID_LINHA_PESQUISA) " + 
						" FROM PPG_ONLINE.PROJETO_PESQUISA projeto " + 
						" JOIN PPG_ONLINE.PROJETO_LINHA_PESQUISA projetoLinha ON projetoLinha.ID_PROJETO_PESQUISA = projeto.ID_PROJETO_PESQUISA " + 
						" JOIN PPG_ONLINE.LINHA_PESQUISA linha ON projetoLinha.ID_LINHA_PESQUISA = linha.ID_LINHA_PESQUISA " + 
						" JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO progIes ON (progIes.ID_PROGRAMA = linha.ID_PROGRAMA AND progIes.ID_PROGRAMA = projeto.ID_PROGRAMA) " + 
						" WHERE extract (year from linha.DH_INICIO) <= :ano " + 
						" AND (linha.DH_FIM IS NULL OR extract (year from linha.DH_FIM) >= :ano) " + 
						" AND extract (year from projetoLinha.DT_INICIO) <= :ano " ;

		if(idPrograma > 0)
			sql +=  " AND linha.ID_PROGRAMA = :idPrograma " + 
					" AND projeto.ID_PROGRAMA = :idPrograma ";
		if(idIes > 0)
			sql += 	" AND progIes.ID_INSTITUICAO_ENSINO = :idIes";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ano", ano);
		if(idIes > 0)
			q.setParameter("idIes", idIes);
		if(idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		
		Long quant = ((BigDecimal) q.getSingleResult()).longValue();
		
		return quant;
	}
	
}
