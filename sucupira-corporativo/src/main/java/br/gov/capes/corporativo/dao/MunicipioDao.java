package br.gov.capes.corporativo.dao;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.Municipio;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.Uf;

/**
 * Responsável realizar as consultas que diz respeito aos Municípios
 * 
 * @author Thalisson Muriel
 *
 */
public class MunicipioDao extends GenericDao{
	
	/**
	 * Recupera os {@link Municipio} de acordo com o nome
	 * 
	 * @param nome
	 * @return
	 */
	public List<Municipio> findAllProjetado(){
		String hql = 	" SELECT DISTINCT m.id, m.nmMunicipio " +
						" FROM Municipio m " +
						" ORDER BY m.nmMunicipio ";
		
		Query q = getEntityManager().createQuery(hql);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<Municipio> municipios = new ArrayList<Municipio>();
		
		for(Object[] obj: lista){
			
			Municipio municipio = new Municipio();
			municipio.setId((Long)obj[0]);
			municipio.setNmMunicipio((String)obj[1]);
			
			municipios.add(municipio);
		}
		
		return municipios;
	}
	
	/**
	 * Recupera o {@link Municipio} de acordo com o nome
	 * 
	 * @param nome
	 * @return
	 */
	public List<Municipio> findByNome(String nome){
		String hql = "SELECT DISTINCT m.id, m.nmMunicipio, uf.nmUf, pais.nmPais " +
					" FROM Municipio m " +
                    " JOIN m.uf uf" +
                    " JOIN uf.pais pais " +
					" WHERE "+SQLUtil.gerarLikeSemAcentos("m.nmMunicipio", ":nome")+
					" ORDER BY m.nmMunicipio";
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("nome", "%"+nome.toUpperCase()+"%");
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<Municipio> municipios = new ArrayList<Municipio>();
		
		for(int i = 0; i < lista.size(); i++){
			Municipio municipio = new Municipio();
			
			Object[] obj = (Object[]) lista.get(i);
			
			municipio.setId((Long)obj[0]);
			municipio.setNmMunicipio((String)obj[1]);

			municipio.setUf(new Uf());
			municipio.getUf().setPais(new Pais());

			municipio.getUf().setNmUf((String)obj[2]);
            municipio.getUf().getPais().setNmPais((String)obj[3]);
			
			municipios.add(municipio);
		}
		
		return municipios;
	}
	
	/**
	 * Método responsável por buscar buscar os {@link Municipio} de uma UF
	 * 
	 * @param idUF
	 * @return
	 */
	public Collection<Municipio> findBrasileirosByUF(long idUF) {	
		
		StringBuilder hql = new StringBuilder(	" SELECT m.id, m.nmMunicipio " +
												" FROM Municipio m " +
												" JOIN m.uf uf " +
												" WHERE uf.pais.id = :idPaisBrasil ");
		
		if(idUF > 0){
			hql.append(" AND uf.id = :idUF ");
		}
		
		hql.append(" ORDER BY m.nmMunicipio ");
		
		Query q = getEntityManager().createQuery(hql.toString());
		q.setParameter("idPaisBrasil", Pais.PAIS_BRASIL);
		
		if(idUF > 0){
			q.setParameter("idUF", idUF);
		}
		
		Collection<Municipio> lista = new ArrayList<Municipio>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		for(Object[] obj : result){
			int i = 0;
			
			Municipio m = new Municipio();
			m.setId(parseLong(obj[i++]));
			m.setNmMunicipio(parseString(obj[i++]));
			
			lista.add(m);
		}
		return lista;
	}

	/**
	 * Recupera o {@link Municipio} de acordo com o nome e o estado
	 * 
	 * @param nome
	 * @return
	 */
	public Municipio findByNomeEstado(String nome, String estado){
			String hql = "SELECT DISTINCT(m) " +
					"FROM Municipio m " +
					"WHERE m.nmMunicipio LIKE '%"+nome+"%' " +
					"AND m.uf.nmUf LIKE '%"+estado+"%' " +
					"ORDER BY m.nmMunicipio";
			
			Query q = getEntityManager().createQuery(hql);			
			
			return  (Municipio) q.getSingleResult();
	}
	
	/**
	 * Recupera o {@link Municipio} de acordo com o nome
	 * 
	 * @param nome
	 * @return
	 */
	public List<Municipio> findMunicipioUfNomeByNome(String nome){
		String hql = "SELECT DISTINCT m.id, m.nmMunicipio, m.uf.nmUf, m.uf.sgUf" +
					" FROM Municipio m " +
					" WHERE "+SQLUtil.gerarLikeSemAcentos("m.nmMunicipio", ":nome")+
					" ORDER BY m.nmMunicipio";
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("nome", "%"+nome.toUpperCase()+"%");
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<Municipio> municipios = new ArrayList<Municipio>();
		
		for(int i = 0; i < lista.size(); i++){
			Municipio municipio = new Municipio();
			
			Object[] obj = (Object[]) lista.get(i);
			
			municipio.setId((Long)obj[0]);
			municipio.setNmMunicipio((String)obj[1]);
			municipio.setUf(new Uf());
			municipio.getUf().setNmUf(parseString(obj[2]));
			municipio.getUf().setSgUf(parseString(obj[3]));
			
			municipios.add(municipio);
		}
		
		return municipios;
	}
}

