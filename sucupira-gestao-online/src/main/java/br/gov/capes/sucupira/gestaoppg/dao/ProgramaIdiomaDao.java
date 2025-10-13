package br.gov.capes.sucupira.gestaoppg.dao;

import java.util.List;

import javax.inject.Named;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.Idioma;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaIdioma;

/**
 * Responsável por realizar consultas na entidade {@link ProgramaIdioma}
 * 
 * @author Jusabe Samuel
 *
 */
@Named
public class ProgramaIdiomaDao extends GenericDao{

	/**
	 * Retorna o nome em inglês de um programa
	 * 
	 * @param idPrograma
	 * @return
	 */
	public String findNomeByProgramaIdioma(long idPrograma, String sgIdioma){
		
		String hql = 	" SELECT p.id, p.nomeIngles " +
						" FROM ProgramaIdioma p " +
						" JOIN p.idioma idioma " +
						" WHERE p.programa.id = :idPrograma " +
						" AND idioma.sgIdioma = :sgIdioma ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("sgIdioma", sgIdioma);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			return (String)obj[1];
		}
		
		return null;
	}
	
	/**
	 * Retorma o programaIdioma baseado no programa e no ID do idioma
	 * @param idPrograma
	 * @param idIdioma
	 * @return
	 */
	public ProgramaIdioma findByProgramaSgIdioma(long idPrograma, long idIdioma){
		
		String hql = 	" SELECT p.id, p.programa.id, " +
						" idioma.id, idioma.sgIdioma, idioma.nmIdioma, " +
						" p.nomeIngles " +
						" FROM ProgramaIdioma p " +
						" JOIN p.idioma idioma " +
						" WHERE p.programa.id = :idPrograma " +
						" AND idioma.id = :idIdioma ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idIdioma", idIdioma);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			ProgramaIdioma p = new ProgramaIdioma();
			p.setIdioma(new Idioma());

			p.setId(parseLong(obj[i++]));
			p.setPrograma(new Programa(parseLong(obj[i++])));
			p.getIdioma().setId(parseLong(obj[i++]));
			p.getIdioma().setSgIdioma(parseString(obj[i++]));
			p.getIdioma().setNmIdioma(parseString(obj[i++]));
			p.setNomeIngles(parseString(obj[i++]));
		
			return p;
		}
		
		return null;
	}
	
	/**
	 * Retorna o id do {@link ProgramaIdioma} referente ao programa
	 * 
	 * @param idPrograma
	 * @return
	 */
	public ProgramaIdioma findProgramaIdiomaByIdPrograma(long idPrograma){
		String hql = "SELECT pi FROM ProgramaIdioma pi " +
				"WHERE pi.programa.id = :idPrograma";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPrograma", idPrograma);
		
		@SuppressWarnings("unchecked")
		List<ProgramaIdioma> programaIdioma = q.getResultList();	
		
		if(ValidatorUtil.isNotEmpty(programaIdioma))
			return programaIdioma.get(0);
		
		return null;
	}
	
	/**
	 * Verifica se tem um {@link ProgramaIdioma} referente ao id do Programa
	 * 
	 * @param idPrograma
	 * @return
	 */
	public boolean existeProgramaIdioma(long idPrograma){
		String hql = "SELECT pi.programa.id FROM ProgramaIdioma pi WHERE " +
					" pi.programa.id = :idPrograma ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPrograma", idPrograma);
		
		return (q.getResultList().size() > 0);
	}
	
	/**
	 * Retorna o id do {@link ProgramaIdioma} referente ao programa
	 * 
	 * @param idPrograma
	 * @return
	 */
	public long findIdProgramaIdiomaByIdPrograma(long idPrograma){
		String hql = "SELECT pi.id FROM ProgramaIdioma pi WHERE " +
					" pi.programa.id = :idPrograma ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPrograma", idPrograma);
		
		@SuppressWarnings("unchecked")
		List<Long> programaIdioma = q.getResultList();		
		
		return programaIdioma.get(0);
	}
	
}