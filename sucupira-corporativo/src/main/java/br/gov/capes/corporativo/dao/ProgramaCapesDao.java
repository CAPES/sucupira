package br.gov.capes.corporativo.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.corporativo.dominio.ProgramaCapes;

/**
 * Dao que responsável por realizar as consultas referentes ao Programa Capes
 * 
 * @author Rafael Santos
 *
 */
public class ProgramaCapesDao extends GenericDao {
	
	/**
	 * Recupera o {@link ProgramaCapes} baseado no id da pessoa e no programa
	 * 
	 * @param idPessoa
	 * @param programa
	 * @return
	 * @throws DAOException
	 */
	public List<ProgramaCapes> findProgramaCapesByPessoaFinanciador(long idPessoa, long idPrograma) throws DAOException{
		String hql =" SELECT distinct pc.id, pc.nmProgramaCapes " +
					" FROM ProgramaFinanciador pf " +
					" LEFT JOIN pf.programaCapes pc " +
					" WHERE pf.financiador.papelPessoa.pessoa.id = :idPessoa " +
					" AND pf.programa.id = :idPrograma " +
					" AND pf.dtFim IS NULL order by pc.nmProgramaCapes";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idPrograma", idPrograma);
		
		List<ProgramaCapes> listaProgramas = new ArrayList<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for(Object[] o :  lista){
			int i =0;
			
			ProgramaCapes pcapes = new ProgramaCapes();
			
			if(o[i] != null){
				pcapes.setId((Long)o[i++]);
				pcapes.setNmProgramaCapes((String)o[i++]);
			
			}else{
				pcapes.setId(0);
				pcapes.setNmProgramaCapes("Não infomado.");
			}
			
			listaProgramas.add(pcapes);
		}
		
		return listaProgramas;
	}
	
	/**
	 * Retorna o {@link ProgramaCapes} baseado no id da Pessoa
	 * 
	 * @param idPessoa
	 * @return
	 * @throws DAOException
	 */
	
	public List<ProgramaCapes> findProgramaCapesByPessoa(long idPessoa) throws DAOException{
		String hql =" SELECT distinct pc.id, pc.nmProgramaCapes " +
					" FROM ProgramaFinanciador pf " +
					" JOIN pf.programaCapes pc " +
					" WHERE pf.financiador.papelPessoa.pessoa.id = :idPessoa " +
					
					" AND pf.dtFim IS NULL order by pc.nmProgramaCapes";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		
		List<ProgramaCapes> listaProgramas = new ArrayList<>();
		
		List<Object[]> lista = q.getResultList();
		
		for(Object[] o :  lista){
			int i =0;
			ProgramaCapes pcapes = new ProgramaCapes();
			pcapes.setId((Long)o[i++]);
			pcapes.setNmProgramaCapes((String)o[i++]);
			
			listaProgramas.add(pcapes);
		}
		
		return listaProgramas;
	}
	
}
