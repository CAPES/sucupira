package br.gov.capes.sucupira.ppgcoleta.envio.dao;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * Responsável por realizar as consultas projetadas de linhas de pesquisa no envio do coleta
 * 
 * @author Thalisson Muriel
 *
 */
public class LinhaPesquisaColetaDao extends GenericDao{
	
	/**
	 * Responsável por recuperar as {@link LinhaPesquisa} de acordo com o {@link Programa}
	 * 
	 * @see LinhaPesquisaHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idPrograma
	 * @return
	 * @throws DAOException
	 * @throws SQLException 
	 * @throws IOException 
	 */
	public List<LinhaPesquisa> findByPrograma(long idPrograma, int ano, boolean trazerAssociadasProducao) throws SQLException {

		String sql = 	" SELECT linha.id_linha_pesquisa, linha.nm_linha_pesquisa, " +
						" linha.ds_linha_pesquisa,linha.DH_INICIO, linha.DH_FIM, " +
						" area.id_area_concentracao_programa, area.nm_area_concentracao_programa, " +
						" area.DH_INICIO as DH_INICIO_area, area.DH_FIM as DH_FIM_area " +
						
						" FROM ppg_online.linha_pesquisa linha " +
						" LEFT JOIN ppg_online.area_concentracao_programa area ON linha.id_area_concentracao_programa = area.id_area_concentracao_programa " +
						
						" WHERE linha.id_programa = :idPrograma " +
						" AND ( " +
						"	( " +
						"		EXTRACT(YEAR FROM linha.DH_INICIO) <= :ano " +
						"		AND ( " +
						"			linha.DH_FIM IS NULL " +
						"			OR EXTRACT(YEAR FROM linha.DH_FIM) >= :ano " +
						"		) " +
						"	) ";
		
		if(trazerAssociadasProducao){
			sql += 	" OR ( " +
					"	EXISTS ( " +
					"		SELECT 1 " +
					"		FROM ppg_online.producao producao " +
					"		WHERE producao.id_linha_pesquisa = linha.id_linha_pesquisa " +
					"		AND EXTRACT(YEAR FROM producao.dt_producao) = :ano " +
					"	) " +
					" ) ";
		}
		
		sql += " ) ";
						
		sql += " ORDER BY linha.nm_linha_pesquisa ASC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);
		
		List<LinhaPesquisa> linhas = new ArrayList<LinhaPesquisa>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			LinhaPesquisa linha = new LinhaPesquisa();
			
			int j = 0;
			
			linha.setId(((BigDecimal)obj[j++]).longValue());
			linha.setNome((String)obj[j++]);
			linha.setDescricao(parseString(obj[j++]));
			linha.setDhInicio((Date) obj[j++]);
			linha.setDhFim((Date) obj[j++]);
			
			linha.getAreaConcentracaoPrograma().setId(parseLong(obj[j++]));
			linha.getAreaConcentracaoPrograma().setNome(parseString(obj[j++]));
			linha.getAreaConcentracaoPrograma().setDataInclusao(parseDate(obj[j++]));
			linha.getAreaConcentracaoPrograma().setDataExclusao(parseDate(obj[j++]));
			
			linhas.add(linha);
		}
		
		return linhas;
	}
	
	/**
	 * Responsável por recuperar a quantidade total de {@link LinhaPesquisa} do {@link Programa}
	 * 
	 * @param idPrograma
	 * @return
	 * @throws DAOException
	 */
	public long findQtdByPrograma(long idPrograma, int ano) {
		try {
			
			String sql = 	" SELECT COUNT(DISTINCT linha.id_linha_pesquisa) " +
							" FROM ppg_online.linha_pesquisa linha " +
							
							" WHERE linha.id_programa = :idPrograma " +
							" AND EXTRACT(YEAR FROM linha.dh_inicio) <= :ano " +
							" AND ( " +
							"	EXTRACT(YEAR FROM linha.dh_fim) >= :ano " +
							"	OR linha.dh_fim IS NULL " +
							" ) " +
							" AND upper(linha.NM_LINHA_PESQUISA) <> :linhaPesquisaSemArea ";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("ano", ano);
			q.setParameter("idPrograma", idPrograma);
			q.setParameter("linhaPesquisaSemArea", ParametroHelper.getInstance().getParametro(ParametrosGerais.LINHA_PESQUISA_SEM_AREA).toUpperCase());
			
			Long qtdLinhas = ((BigDecimal)q.getSingleResult()).longValue();
			
			return qtdLinhas;
		} catch (NoResultException e) {
			return 0;
		}
	}

}
