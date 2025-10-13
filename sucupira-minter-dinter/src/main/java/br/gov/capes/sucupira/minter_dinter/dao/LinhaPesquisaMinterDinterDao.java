package br.gov.capes.sucupira.minter_dinter.dao;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.minter_dinter.dominio.AreaConcentracaoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.LinhaPesquisaMinterDinter;

public class LinhaPesquisaMinterDinterDao extends GenericDao {

	public List<LinhaPesquisaMinterDinter> findByProjeto(long idProjeto){
		
		String sql = " SELECT linhaMD.ID_LINHA_PESQUISA_MINT_DINT, " +
					 "		  linhaMD.ID_LINHA_PESQUISA, " +
					 "		  linhaMD.NM_LINHA_PESQ_MINTER_DINTER, " +
					 " 		  linhaMD.DS_LINHA_PESQ_MINTER_DINTER, " +
					 "		  linhaMD.DT_INICIO, " +
					 "		  linhaMD.DT_FIM, " +
					 "		  areaMD.ID_AREA_CONCENT_MINTER_DINTER, " +
					 "		  areaMD.ID_AREA_CONCENTRACAO_PROGRAMA, " +
					 "		  areaMD.NM_AREA_CONCENTRACAO " +
					 " FROM PPG_MINTER_DINTER.LINHA_PESQUISA_MINTER_DINTER linhaMD " +
					 " 	JOIN PPG_MINTER_DINTER.AREA_CONCENT_MINTER_DINTER areaMD ON linhaMD.ID_AREA_CONCENT_MINTER_DINTER = areaMD.ID_AREA_CONCENT_MINTER_DINTER " +
					 " WHERE linhaMD.ID_PROPOSTA_MINTER_DINTER = :idProjeto ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idProjeto", idProjeto);
				
		List<Object[]> lista = q.getResultList();
		List<LinhaPesquisaMinterDinter> linhas = new ArrayList<LinhaPesquisaMinterDinter>();
		
		for (Object[] obj : lista){
			int i = 0;
			LinhaPesquisaMinterDinter linha = new LinhaPesquisaMinterDinter();
			linha.setId(((BigDecimal) obj[i++]).longValue());
			linha.setIdLinhaPesquisa(parseLong(obj[i++]));
			linha.setNome((String) obj[i++]);
			linha.setDescricao(parseString(obj[i++]));
			linha.setDataInicio((Date) obj[i++]);
			linha.setDataFim((Date) obj[i++]);
			linha.setAreaConcentracao(new AreaConcentracaoMinterDinter(parseLong(obj[i++])));
			linha.getAreaConcentracao().setIdAreaConcentracao(parseLong(obj[i++]));
			linha.getAreaConcentracao().setNome((String) obj[i++]);
			linha.setSelecionada(true);
			if (!linhas.contains(linha))
				linhas.add(linha);

		}
		
		return linhas;
		
	}
	
	/**
	 * Recupera as linhas de pesquisa associadas ao projeto minter/dinter passado, que tenham vinculo com alguma das área de concentração passadas
	 * 
	 * @param idProjeto
	 * @param areasConcentracao - lista com ids das AreaConcentracaoMinterDinter consideradas na consulta
	 * @return
	 * @throws SQLException
	 */
	public List<LinhaPesquisaMinterDinter> findByProjetoAreasConcentracao(long idProjeto, List<Long> areasConcentracao){
		
		String sql = " SELECT linhaMD.ID_LINHA_PESQUISA_MINT_DINT, " +
					 "		  linhaMD.ID_LINHA_PESQUISA, " +
					 "		  linhaMD.NM_LINHA_PESQ_MINTER_DINTER, " +
					 " 		  linhaMD.DS_LINHA_PESQ_MINTER_DINTER, " +
					 "		  linhaMD.DT_INICIO, " +
					 "		  linhaMD.DT_FIM, " +
					 "		  areaMD.ID_AREA_CONCENT_MINTER_DINTER, " +
					 "		  areaMD.NM_AREA_CONCENTRACAO " +
					 " FROM PPG_MINTER_DINTER.LINHA_PESQUISA_MINTER_DINTER linhaMD " +
					 " 	JOIN PPG_MINTER_DINTER.AREA_CONCENT_MINTER_DINTER areaMD ON linhaMD.ID_AREA_CONCENT_MINTER_DINTER = areaMD.ID_AREA_CONCENT_MINTER_DINTER " +
					 " WHERE linhaMD.ID_PROPOSTA_MINTER_DINTER = :idProjeto " +
					 "	AND areaMD.ID_PROPOSTA_MINTER_DINTER = :idProjeto " +
					 "	AND "+SQLUtil.gerarStringIn("areaMD.ID_AREA_CONCENT_MINTER_DINTER", areasConcentracao);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idProjeto", idProjeto);
				
		List<Object[]> lista = q.getResultList();
		List<LinhaPesquisaMinterDinter> linhas = new ArrayList<LinhaPesquisaMinterDinter>();
		
		for (Object[] obj : lista){
			int i = 0;
			LinhaPesquisaMinterDinter linha = new LinhaPesquisaMinterDinter();
			linha.setId(((BigDecimal) obj[i++]).longValue());
			linha.setIdLinhaPesquisa(parseLong(obj[i++]));
			linha.setNome((String) obj[i++]);
			linha.setDescricao(parseString(obj[i++]));
			linha.setDataInicio((Date) obj[i++]);
			linha.setDataFim((Date) obj[i++]);
			linha.setAreaConcentracao(new AreaConcentracaoMinterDinter(parseLong(obj[i++])));
			linha.getAreaConcentracao().setNome((String) obj[i++]);
			linha.setSelecionada(true);
			if (!linhas.contains(linha))
				linhas.add(linha);

		}
		
		return linhas;
		
	}
}
