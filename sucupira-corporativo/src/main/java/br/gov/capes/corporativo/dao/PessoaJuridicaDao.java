package br.gov.capes.corporativo.dao;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;

/**
 * Classe Dao que centraliza as consultas envolvendo a entidade Pessoa Juridica
 * 
 * @author Thiago Adelino
 *
 */
public class PessoaJuridicaDao extends GenericDao{
	
	/**
	 * Método que retorna um registro de {@link PessoaJuridica} a partir do tipo do 
	 * identificador e o número
	 * 
	 * @param idTipoIdentificadorRegistrado
	 * @param numeroIdentificador
	 * @return
	 */
	public PessoaJuridica findPessoaJuridicaByIdentificador(long idTipoIdentificadorRegistrado, String numeroIdentificador) {
		StringBuilder hql = new StringBuilder();
		hql.append("SELECT p  " +
				" FROM IdentificadorRegistrado ir, PessoaJuridica pj " +
				" JOIN ir.pessoa p  " +
				" WHERE pj.id = p.id " +
				" AND ir.numeroIdentificadorRegistrado = '"+numeroIdentificador+"' " +
				" AND ir.tipoIdentificadorRegistrado.id = :idTipoIdentificadorRegistrado ");

		Query q = getEntityManager().createQuery(hql.toString());
		q.setParameter("idTipoIdentificadorRegistrado", idTipoIdentificadorRegistrado);
		q.setMaxResults(1);

		@SuppressWarnings("unchecked")
		List<PessoaJuridica> p = q.getResultList();

		if(!ValidatorUtil.isEmpty(p))
			return p.get(0);
		else
			return null;
	}

	/**
	 * Retorna um map com as {@link PessoaJuridica} baseada nos ids
	 * 
	 * @param idsPessoa
	 * @return
	 */
	public HashMap<Long, PessoaJuridica> findPessoaJuridicabyIds(Collection<Long> idsPessoa){
		String hql = " SELECT pj.id, pj " +
					 " FROM PessoaJuridica pj " +
					 " WHERE " + SQLUtil.gerarStringIn("pj.id", idsPessoa);
		
		Query q = getEntityManager().createQuery(hql);
	
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();

		HashMap<Long, PessoaJuridica> mapa = new HashMap<Long, PessoaJuridica>();
		for(Object[] obj : lista){
			int i = 0;
			
			mapa.put((Long)obj[i++], (PessoaJuridica)obj[i++]);
		}
		return mapa;
	}
	
	/**
	 * Método que retorna as {@link PessoaJuridica} a partir do nome para autocomplete
	 * 
	 * @param idTipoIdentificadorRegistrado
	 * @param numeroIdentificador
	 * @return
	 */
	public List<PessoaJuridica> findByNome(String nome) {
		String sql = " SELECT pj.ID_PESSOA_JURIDICA," +
				     "		  pj.NM_FANTASIA_PESSOA_JURIDICA," +
				     "		  p.NM_PESSOA, " +
				     "		  ir.ID_IDENTIFICADOR_REGISTRADO, " +
				     "		  ir.DS_IDENTIFICADOR_REGISTRADO," +
				     "		  ir.ID_TIPO_IDENTIFICADOR " +
				     " FROM CORPORATIVO.PESSOA_JURIDICA pj " +
				     "	JOIN CORPORATIVO.PESSOA p ON p.ID_PESSOA = pj.ID_PESSOA_JURIDICA " +
				     "	LEFT JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO ir ON ir.ID_PESSOA = pj.ID_PESSOA_JURIDICA AND ir.ID_TIPO_IDENTIFICADOR = :tipoCNPJ " +
				     " WHERE p.tp_pessoa IN (:tpJuridica, :tpIes) " +
				     "	AND " +SQLUtil.gerarLikeSemAcentos("p.NM_PESSOA", ":nome") +
				     "	OR " +SQLUtil.gerarLikeSemAcentos("pj.NM_FANTASIA_PESSOA_JURIDICA", ":nome");

		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("tipoCNPJ", TipoIdentificadorRegistrado.CNPJ);
		q.setParameter("tpJuridica", Pessoa.TIPO_JURIDICA);
		q.setParameter("tpIes", Pessoa.TIPO_IES);
		q.setParameter("nome", "%"+nome+"%");

		List<PessoaJuridica> p = new ArrayList<PessoaJuridica>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			int i = 0;
			
			PessoaJuridica pj = new PessoaJuridica();
			pj.setId(parseLong(obj[i++]));
			pj.setNmFantasiaPessoaJuridica(parseString(obj[i++]));
			pj.setNmPessoa(parseString(obj[i++]));
			pj.setIdentificadorRegistrado(new IdentificadorRegistrado());
			pj.getIdentificadorRegistrado().setId(parseLong(obj[i++]));
			pj.getIdentificadorRegistrado().setNumeroIdentificadorRegistrado(parseString(obj[i++]));
			pj.getIdentificadorRegistrado().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(parseLong(obj[i++])));
			
			p.add(pj);
		}
		
		return p;
	}
}
