package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.coletaonline.dominio.FinanciadorProjeto;


/**
 * Responsável por realizar as consultas referentes a FinanciadorProjeto
 * 
 * @author Jusabe Samuel
 *
 */
public class FinanciadorProjetoDao extends GenericDao{
	
	/**
	 * Responsável por recuperar todos os {@link FinanciadorProjeto}
	 * 
	 * @param idProjeto
	 * @return
	 * @throws DAOException
	 */
	public List<FinanciadorProjeto> findByProjeto(long idProjeto) throws DAOException{
		HashMap<Long, List<FinanciadorProjeto>> mapa = findByProjeto(Arrays.asList(idProjeto));
		return mapa.containsKey(idProjeto) ? mapa.get(idProjeto) : new ArrayList<FinanciadorProjeto>();
	}
	
	/**
	 * Responsável por recuperar todos os {@link FinanciadorProjeto}
	 * 
	 * @param idProjeto
	 * @return
	 * @throws DAOException
	 */
	public HashMap<Long, List<FinanciadorProjeto>> findByProjeto(List<Long> idsProjeto) throws DAOException{
		String sql = 	" SELECT DISTINCT projeto.id_projeto_pesquisa, " +
						" finProjeto.id_financiador_projeto, finProjeto.dh_inicio, finProjeto.dh_fim, " +
						" natureza.id_natureza_financiamento, natureza.nm_natureza_financiamento, " +
						" finProjeto.id_programa, finProjeto.id_programa_financiador, " +
						" programa_externo.id_programa_externo, programa_externo.nm_programa_externo, " +
						" programa_capes.id_programa_capes, programa_capes.nm_programa_capes, " +
						" pessoa.id_pessoa, pessoa.nm_pessoa " +
						
						" FROM ppg_online.projeto_pesquisa projeto " +
						" JOIN ppg_online.agencia_fomento_projeto finProjeto ON finProjeto.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +
						" JOIN ppg_online.natureza_financiamento natureza ON natureza.id_natureza_financiamento = finProjeto.id_natureza_financiamento " +
						" JOIN ppg_online.agencia_fomento_programa agencia_fomento_programa ON agencia_fomento_programa.id_programa_financiador = finProjeto.id_programa_financiador " +
						" LEFT JOIN corporativo.programa_capes programa_capes ON programa_capes.id_programa_capes = agencia_fomento_programa.id_programa_capes " +
						" LEFT JOIN ppg_gestao.programa_fomento_externo programa_externo ON programa_externo.id_programa_externo = agencia_fomento_programa.id_programa_externo " +
						" JOIN ppg_gestao.agencia_fomento agencia_fomento ON agencia_fomento.id_agencia_fomento = agencia_fomento_programa.id_agencia_fomento " +
						" JOIN corporativo.papel_pessoa papel ON papel.id_papel_pessoa = agencia_fomento.id_agencia_fomento " +
						" JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = papel.id_pessoa " +
						" WHERE " + SQLUtil.gerarStringIn("projeto.id_projeto_pesquisa", idsProjeto) + 
						" ORDER BY pessoa.nm_pessoa ASC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		HashMap<Long, List<FinanciadorProjeto>> mapa = new HashMap<Long, List<FinanciadorProjeto>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			long idProjetoPesquisa = ((BigDecimal)obj[i++]).longValue();
			if(!mapa.containsKey(idProjetoPesquisa))
				mapa.put(idProjetoPesquisa, new ArrayList<FinanciadorProjeto>());
			
			FinanciadorProjeto f = new FinanciadorProjeto();
			f.inicializaDados();
			
			f.setId(((BigDecimal)obj[i++]).longValue());
			f.setDataInicio((Date)obj[i++]);
			f.setDataFim((Date)obj[i++]);
			
			f.getNatureza().setId(((BigDecimal)obj[i++]).longValue());
			f.getNatureza().setDenominacao((String)obj[i++]);
			f.getProjeto().setId(idProjetoPesquisa);
			f.getPrograma().setId(((BigDecimal)obj[i++]).longValue());
			f.getProgramaFinanciador().setId(((BigDecimal)obj[i++]).longValue());
			f.getProgramaFinanciador().getProgramaExterno().setId(parseLong(obj[i++]));
			f.getProgramaFinanciador().getProgramaExterno().setNmProgramaExterno((String)obj[i++]);
			f.getProgramaFinanciador().getProgramaCapes().setId(parseLong(obj[i++]));
			f.getProgramaFinanciador().getProgramaCapes().setNmProgramaCapes((String)obj[i++]);
			f.getProgramaFinanciador().getFinanciador().getPessoa().setId(((BigDecimal)obj[i++]).longValue());
			f.getProgramaFinanciador().getFinanciador().getPessoa().setNmPessoa((String)obj[i++]);
			
			mapa.get(idProjetoPesquisa).add(f);
		}
		
		return mapa;
	}
	
}
