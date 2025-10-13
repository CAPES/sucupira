package br.gov.capes.sucupira.ppgcoleta.envio.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaIesPeriodo;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * Dao que opera consultas sobre {@link ProgramaInstituicaoEnsino} para o coleta
 * @author Jusabe Samuel
 *
 */
public class ProgramaInstituicaoEnsinoColetaDao extends GenericDao{

	/**
	 * Responsável por recuperar todos os {@link ProgramaInstituicaoEnsino} vinculados a um programa
	 * de forma projetada
	 * @param ano
	 * @param idPrograma
	 * @param idInstituicaoEnsino
	 * @return
	 */
	public List<ProgramaInstituicaoEnsino> findGeralProjetado(int ano, long idPrograma){
		String sql = 	" SELECT DISTINCT pIes.id_programa_instituicao_ensino, pIes.in_ies_principal, " +
						" pIes.id_instituicao_ensino, pIes.id_programa,periodo.id_programa_ies_periodo, periodo.dh_inicio, periodo.dh_fim " +
						
						" FROM ppg_gestao.programa_instituicao_ensino pIes " +
						" JOIN ppg_gestao.programa_ies_periodo periodo on periodo.id_programa_ies_periodo = pIes.id_programa_ies_periodo " +
						" WHERE pIes.id_programa = :idPrograma " +
						" AND EXTRACT(YEAR FROM periodo.DH_INICIO) <= :ano " +
						" AND ( " +
						"	periodo.DH_FIM IS NULL " +
						"	OR EXTRACT(YEAR FROM periodo.DH_FIM) >= :ano " +
						" ) " ;
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);
		
		List<ProgramaInstituicaoEnsino> programasIes = new ArrayList<ProgramaInstituicaoEnsino>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int j = 0;

			ProgramaInstituicaoEnsino programaIes = new ProgramaInstituicaoEnsino();
			
			programaIes.setId(parseLong(obj[j++]));
			programaIes.setPrincipal(parseBoolean(obj[j++]));
			programaIes.getInstituicaoEnsino().setId(parseLong(obj[j++]));
			programaIes.getPrograma().setId(parseLong(obj[j++]));
			
			ProgramaIesPeriodo periodo = new ProgramaIesPeriodo();
			periodo.setId(parseLong(obj[j++]));
			periodo.setDataInclusao(parseDate(obj[j++]));
			periodo.setDataExclusao(parseDate(obj[j++]));
			
			programaIes.setPeriodoAtual(periodo);
			
			programasIes.add(programaIes);
		}
		
		return programasIes;
	}
	
	/**
	 * Método responsável por verificar se o programa é em rede
	 * 
	 * @param idPrograma
	 * @return
	 */
	public boolean isProgramaEmAssociacao(long idPrograma){
		try {
			String sql = " SELECT COUNT(pies.ID_PROGRAMA_INSTITUICAO_ENSINO) " +
					 " FROM ppg_gestao.programa_instituicao_ensino pies " +
					 " WHERE pies.ID_PROGRAMA = :idPrograma " +
					 " AND pies.DH_FIM IS NULL ";
			
			
			Query q = getEntityManager().createNativeQuery(sql);
			
			q.setParameter("idPrograma", idPrograma);
			
			int num =  ((BigDecimal) q.getSingleResult()).intValue();
			
			return num>1;
		} catch (NoResultException e){
			e.printStackTrace();
			return false;
		}
	}
}
