package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProducaoRelevante;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * Classe DAO que centraliza as consultas referentes a Produção Revelante
 * 
 * @author Mário Melo
 *
 */
public class ProducaoRelevanteDao extends GenericDao {
	
	/**
	 * Retorna as {@link ProducaoRelevante} baseado no programa
	 * 
	 * @param idPrograma
	 * @return
	 */
	public HashMap<Long, List<ProducaoRelevante>> findByPrograma(long idPrograma, Long idIes){
		String hql = 	" SELECT pr, autor FROM ProducaoRelevante pr " +
						" JOIN pr.programa programa " +
						" JOIN pr.producao producao " +
						" JOIN producao.tipo tipo " +
						" JOIN producao.autores autor " +
						" JOIN producao.instituicaoEnsino ies " +
						" WHERE programa.id = :idPrograma " +
						" AND autor.numeroOrdem = (" +
						"	SELECT MIN(autorPrincipal.numeroOrdem) " +
						"	FROM AutorProducao autorPrincipal " +
						"	WHERE autorPrincipal.producao.id = producao.id" +
						" ) ";
		
		if( ! ValidatorUtil.isEmpty(idIes) ) {
			hql += " AND ies.id = :idIes ";
		}
		
		hql += " ORDER BY pr.nrOrdem, tipo.nome ";
		
		Query q = getEntityManager().createQuery(hql);
		
		if( ! ValidatorUtil.isEmpty(idIes) ) {
			q.setParameter("idIes", idIes);
		}
		
		q.setParameter("idPrograma", idPrograma);
		
		HashMap<Long, List<ProducaoRelevante>> mapProducoes = new HashMap<Long, List<ProducaoRelevante>>();
		mapProducoes.put(TipoProducao.ARTISTICA, new ArrayList<ProducaoRelevante>());
		mapProducoes.put(TipoProducao.BIBLIOGRAFICA, new ArrayList<ProducaoRelevante>());
		mapProducoes.put(TipoProducao.TECNICA, new ArrayList<ProducaoRelevante>());
		mapProducoes.put(TipoProducao.TRABALHO_CONCLUSAO, new ArrayList<ProducaoRelevante>());
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			ProducaoRelevante pr = (ProducaoRelevante) obj[i++];
			pr.getProducao().setAutorPrincipal((AutorProducao)obj[i++]);
			
			if(!mapProducoes.get(pr.getProducao().getTipo().getId()).contains(pr))
				mapProducoes.get(pr.getProducao().getTipo().getId()).add(pr);
			
		}
		
		return mapProducoes;
	}
	
	/**
	 * Retorna as {@link ProducaoRelevante} baseado no programa
	 * 
	 * @param idPrograma
	 * @return
	 */
	public List<ProducaoRelevante> findProjetadoByPrograma(long idPrograma){
		String sql = 	" SELECT pr.ID_RELEVANCIA_PRODUCAO, pr.ID_PRODUCAO_INTELECTUAL, " +
						" pr.id_programa, pr.NR_ORDEM " +
						" FROM ppg_online.RELEVANCIA_PRODUCAO pr " +
						" WHERE pr.id_programa = :idPrograma " +
						" ORDER BY pr.NR_ORDEM ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		
		List<ProducaoRelevante> producoesRelevantes = new ArrayList<ProducaoRelevante>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			ProducaoRelevante pr = new ProducaoRelevante();
			pr.setProducao(new Producao());
			pr.setPrograma(new Programa());
			pr.setId(((BigDecimal)obj[i++]).longValue());
			pr.getProducao().setId(((BigDecimal)obj[i++]).longValue());
			pr.getPrograma().setId(((BigDecimal)obj[i++]).longValue());
			pr.setNrOrdem(((BigDecimal)obj[i++]).longValue());
			
			producoesRelevantes.add(pr);
		}
		
		return producoesRelevantes;
	}
	
	/**
	 * Retorna as {@link ProducaoRelevante} baseado no programa
	 * 
	 * @param idPrograma
	 * @return
	 */
	public List<ProducaoRelevante> findByProgramaTipoProducao(long idPrograma, long idTipoProducao){
		String hql = 	" SELECT pr " +
						" FROM ProducaoRelevante pr " +
						" WHERE pr.programa.id = :idPrograma " +
						" AND producao.tipo.id = :idTipoProducao " +
						" ORDER BY pr.nrOrdem ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idTipoProducao", idTipoProducao);
		
		@SuppressWarnings("unchecked")
		List<ProducaoRelevante> producoesRelevantes = q.getResultList();
		
		return producoesRelevantes;
	}
	
	/**
	 * Verifica se uma produção é relevante
	 * 
	 * @param idProducao
	 * @param idPrograma
	 * @return
	 */
	public boolean isProducaoRelevante(long idProducao){
		String sql = 	" SELECT COUNT(ID_RELEVANCIA_PRODUCAO) " +
						" FROM ppg_online.RELEVANCIA_PRODUCAO " +
						" WHERE ID_PRODUCAO_INTELECTUAL = :idProducao ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idProducao", idProducao);
		
		int count = ((BigDecimal)q.getSingleResult()).intValue();
		
		return count > 0;
	}
	
	/**
	 * Recupera as produções em {@link ProducaoRelevante}
	 * 
	 * @param producoes
	 * @return
	 */
	public List<ProducaoRelevante> findByProducoes(List<Producao> producoes) {
		String sql = 	" SELECT producao_relevante.id_RELEVANCIA_PRODUCAO, " +
						" producao.ID_PRODUCAO_INTELECTUAL, producao.nm_producao " +
						" FROM ppg_online.RELEVANCIA_PRODUCAO producao_relevante " +
						" JOIN ppg_online.producao producao ON producao.ID_PRODUCAO_INTELECTUAL = producao_relevante.ID_PRODUCAO_INTELECTUAL " +
						" WHERE " + SQLUtil.gerarStringInPersistDB("producao_relevante.ID_PRODUCAO_INTELECTUAL",producoes);

		Query q = getEntityManager().createNativeQuery(sql);
		List<ProducaoRelevante> producoesRelevantes = new ArrayList<ProducaoRelevante>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			ProducaoRelevante pr = new ProducaoRelevante();
			pr.setProducao(new Producao());
			pr.setId(((BigDecimal)obj[i++]).longValue());
			pr.getProducao().setId(((BigDecimal)obj[i++]).longValue());
			pr.getProducao().setNome((String)obj[i++]);
			
			producoesRelevantes.add(pr);
		}
		
		return producoesRelevantes;
	}
	
	/**
	 * Recupera as produções em {@link ProducaoRelevante}
	 * 
	 * @param producoes
	 * @return
	 */
	public HashMap<Long, ProducaoRelevante> findByProducoesMap(List<Producao> producoes) {
		String sql = 	" SELECT DISTINCT producao_relevante.id_RELEVANCIA_PRODUCAO, producao.ID_PRODUCAO_INTELECTUAL, producao.nm_producao " +
						" FROM ppg_online.RELEVANCIA_PRODUCAO producao_relevante " +
						" JOIN ppg_online.producao producao ON producao.ID_PRODUCAO_INTELECTUAL = producao_relevante.ID_PRODUCAO_INTELECTUAL " +
						" WHERE " + SQLUtil.gerarStringInPersistDB("producao_relevante.ID_PRODUCAO_INTELECTUAL", producoes);

		Query q = getEntityManager().createNativeQuery(sql);
		HashMap<Long, ProducaoRelevante> map = new HashMap<Long, ProducaoRelevante>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			ProducaoRelevante pr = new ProducaoRelevante();
			pr.setProducao(new Producao());
			pr.setId(((BigDecimal)obj[i++]).longValue());
			pr.getProducao().setId(((BigDecimal)obj[i++]).longValue());
			pr.getProducao().setNome((String)obj[i++]);
			
			map.put(pr.getProducao().getId(), pr);
		}
		
		return map;
	}
	
	public List<ProducaoRelevante> findByProgramaDataProducao(long idPrograma, Date dataProducao, PaginacaoListagem paginacao){
		
		String projecaoBase = " SELECT relevante.ID_RELEVANCIA_PRODUCAO ";
		
		String sqlBase = " FROM PPG_ONLINE.RELEVANCIA_PRODUCAO relevante " +
				 		 "	JOIN PPG_ONLINE.PRODUCAO producao ON relevante.ID_PRODUCAO_INTELECTUAL = producao.ID_PRODUCAO_INTELECTUAL ";
		
		String whereBase = " WHERE producao.ID_PROGRAMA = :idPrograma " +
				 		   "	AND producao.ID_TP_PRODUCAO <> :trabalhoConclusao " +
				 		   "	AND producao.DH_EXCLUSAO IS NULL " +
				 		   "	AND TRUNC(producao.DT_PRODUCAO) >= :dataProducao ";
		
		String orderBase = " ORDER BY relevante.NR_ORDEM ";
		
		String projecao = " SELECT relevante.ID_RELEVANCIA_PRODUCAO, relevante.NR_ORDEM, " +
				 		  "		  producao.ID_PRODUCAO_INTELECTUAL, producao.NM_PRODUCAO, producao.DT_PRODUCAO, tipo.NM_TP_PRODUCAO, subTipo.NM_TP_SUBTP_PRODUCAO," +
				 		  "		  area.ID_AREA_CONCENTRACAO_PROGRAMA, area.NM_AREA_CONCENTRACAO_PROGRAMA, linha.ID_LINHA_PESQUISA, linha.NM_LINHA_PESQUISA, " +
				 		  "		  projeto.ID_PROJETO_PESQUISA, projeto.NM_PROJETO, " +
				 		  "		  COALESCE(autor.ID_REL_AUTOR, 0) as id_rel, COALESCE(pessoa_autor.id_pessoa, 0) as id_pess, " +
				 		  "		  COALESCE(pessoa_autor.nm_pessoa, autor.NM_AUTOR) as nome_autor ";
		
		String join = "	JOIN PPG_ONLINE.TP_PRODUCAO tipo ON tipo.ID_TP_PRODUCAO = producao.ID_TP_PRODUCAO " +
				 	  "	JOIN PPG_ONLINE.TP_SUBTP_PRODUCAO subTipo ON subTipo.ID_TP_SUBTP_PRODUCAO = producao.ID_TP_SUBTP_PRODUCAO " +
				 	  "	JOIN PPG_ONLINE.AUTOR autor ON autor.ID_PRODUCAO_INTELECTUAL = producao.ID_PRODUCAO_INTELECTUAL " +
					  "		AND autor.nr_ordem = ( " +
					  "			SELECT MIN(principal.nr_ordem) " +
					  "			FROM ppg_online.autor principal " +
					  "			WHERE principal.id_producao_intelectual = autor.id_producao_intelectual) " +
					  "	LEFT JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = autor.ID_REL_AUTOR  " +
					  "	LEFT JOIN corporativo.papel_pessoa papel_pessoa ON papel_pessoa.id_papel_pessoa = rel_pessoa.id_sub_papel  " +
					  "	LEFT JOIN corporativo.pessoa pessoa_autor ON pessoa_autor.id_pessoa = papel_pessoa.id_pessoa " +
					  "	LEFT JOIN PPG_ONLINE.AREA_CONCENTRACAO_PROGRAMA area ON area.ID_AREA_CONCENTRACAO_PROGRAMA = producao.ID_AREA_CONCENTRACAO_PROGRAMA " +
					  "	LEFT JOIN PPG_ONLINE.LINHA_PESQUISA linha ON linha.ID_LINHA_PESQUISA = producao.ID_LINHA_PESQUISA " +
					  "	LEFT JOIN PPG_ONLINE.PROJETO_PESQUISA projeto ON projeto.ID_PROJETO_PESQUISA = producao.ID_PROJETO_PESQUISA ";
		
		Query q = null;
		
		if (paginacao != null){
			
			String sql = projecaoBase+sqlBase+whereBase+orderBase;
			
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(*) FROM ("+sql+")");
			count.setParameter("idPrograma", idPrograma);
			count.setParameter("trabalhoConclusao", TipoProducao.TRABALHO_CONCLUSAO);
			count.setParameter("dataProducao", dataProducao, TemporalType.DATE);
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			
			Query base = getEntityManager().createNativeQuery(sql);
			base.setParameter("idPrograma", idPrograma);
			base.setParameter("trabalhoConclusao", TipoProducao.TRABALHO_CONCLUSAO);
			base.setParameter("dataProducao", dataProducao, TemporalType.DATE);
			base.setFirstResult(paginacao.getFirstResult());
			base.setMaxResults(paginacao.getMaxResult());
			
			List<Object> lista = base.getResultList();
			if (ValidatorUtil.isEmpty(lista))
				return new ArrayList<>();
			
			List<Long> ids = new ArrayList<>();
			for (Object obj : lista){
				if (obj instanceof Object[])
					ids.add(parseLong(((Object[]) obj)[0]));
				else
					ids.add(parseLong(obj));
			}
			
			q = getEntityManager().createNativeQuery(projecao+sqlBase+join+" WHERE "+SQLUtil.gerarStringIn("relevante.ID_RELEVANCIA_PRODUCAO", ids)+orderBase);
		} else {
		
			q = getEntityManager().createNativeQuery(projecao+sqlBase+join+whereBase+orderBase);
			q.setParameter("idPrograma", idPrograma);
			q.setParameter("trabalhoConclusao", TipoProducao.TRABALHO_CONCLUSAO);
			q.setParameter("dataProducao", dataProducao, TemporalType.DATE);
		}
		
		List<Object[]> lista = q.getResultList();
		List<ProducaoRelevante> resultado = new ArrayList<>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			ProducaoRelevante relevante = new ProducaoRelevante();
			relevante.setId(parseLong(obj[i++]));
			relevante.setNrOrdem(parseLong(obj[i++]));
			
			Producao producao = new Producao(parseLong(obj[i++]));
			producao.setNome(parseString(obj[i++]));
			producao.setDataProducao(parseDate(obj[i++]));
			producao.setTipo(new TipoProducao(0));
			producao.getTipo().setNome(parseString(obj[i++]));
			producao.setSubtipo(new SubtipoProducao(0));
			producao.getSubtipo().setNome(parseString(obj[i++]));
			producao.setAreaConcentracao(new AreaConcentracaoPrograma(parseLong(obj[i++])));
			producao.getAreaConcentracao().setNome(parseString(obj[i++]));
			producao.setLinhaPesquisa(new LinhaPesquisa());
			producao.getLinhaPesquisa().setId(parseLong(obj[i++]));
			producao.getLinhaPesquisa().setNome(parseString(obj[i++]));
			producao.setProjeto(new ProjetoPesquisa(parseLong(obj[i++])));
			producao.getProjeto().setNome(parseString(obj[i++]));
			producao.setAutorPrincipal(new AutorProducao());
			producao.getAutorPrincipal().setRelacionamento(new RelacionamentoPessoa(parseLong(obj[i++])));
			producao.getAutorPrincipal().setPessoa(new PessoaFisica(parseLong(obj[i++])));
			producao.getAutorPrincipal().getPessoa().setNmPessoa(parseString(obj[i++]));
			
			relevante.setProducao(producao);
			
			resultado.add(relevante);
			
		}
		
		return resultado;
		
	}
}
