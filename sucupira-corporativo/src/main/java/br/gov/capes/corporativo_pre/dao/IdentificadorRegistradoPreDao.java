package br.gov.capes.corporativo_pre.dao;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.Uf;
import br.gov.capes.corporativo_pre.dominio.IdentificadorRegistradoPre;
import br.gov.capes.corporativo_pre.dominio.PessoaPre;

/**
 * Responsável por realizar as consultas que diz respeito aos identificadores registrados
 * 
 * @author Thalisson Muriel
 *
 */
public class IdentificadorRegistradoPreDao extends GenericDao{

	/**
	 * Responsável por recuperar o documento atual das pessoas informadas
	 * 
	 * @param idsPessoa
	 * @return
	 */
	public Map<Long, IdentificadorRegistradoPre> findUltimoIdentificadorByPessoas(Collection<Long> idsPessoa) {
		String sql = "SELECT identificador.id_identificador_registrado, identificador.ds_identificador_registrado, " +
				"identificador.nm_orgao_expedidor, identificador.id_pessoa, tipoId.id_tipo_identificador, " +
				"tipoId.ds_tipo_identificador, pais.id_pais, pais.nm_pais, uf.id_uf, uf.nm_uf " +
				"FROM corporativo_pre.identificador_registrado identificador " +
				"JOIN corporativo.tipo_identificador_registrado tipoId " +
				"	ON identificador.id_tipo_identificador = tipoId.id_tipo_identificador " +
				"LEFT JOIN corporativo.pais pais " +
				"	ON identificador.id_pais_expedidor = pais.id_pais " +
				"LEFT JOIN corporativo.uf uf " +
				"	ON identificador.id_uf_orgao_expedidor = uf.id_uf " +
				"WHERE " + SQLUtil.gerarStringIn("identificador.id_pessoa", idsPessoa) +
				" and identificador.id_tipo_identificador in " + SQLUtil.gerarStringIn(	TipoIdentificadorRegistrado.CPF,TipoIdentificadorRegistrado.CNPJ, 
																						TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL,
																						TipoIdentificadorRegistrado.PASSAPORTE) +
				"ORDER BY identificador.id_tipo_identificador";

		Query q = getEntityManager().createNativeQuery(sql);   

		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<Long, IdentificadorRegistradoPre> mapa = new HashMap<Long, IdentificadorRegistradoPre>();
		
		for (int i = 0; i < lista.size(); i++) {
			IdentificadorRegistradoPre identificador = new IdentificadorRegistradoPre();
			identificador.setPessoa(new PessoaPre());
			identificador.setTipo(new TipoIdentificadorRegistrado());
			identificador.setPaisExpedidor(new Pais());
			identificador.setUfOrgaoExpediror(new Uf());

			Object[] obj = (Object[]) lista.get(i);
			int j = 0;

			identificador.setId(((BigDecimal)obj[j++]).longValue());
			identificador.setNumero((String)obj[j++]);
			identificador.setOrgaoExpedidor((String)obj[j++]);
			identificador.getPessoa().setId(((BigDecimal)obj[j++]).longValue());
			identificador.getTipo().setId(((BigDecimal)obj[j++]).longValue());
			identificador.getTipo().setDsTipoIdentificador((String)obj[j++]);

			Object idPais = obj[j++];
			identificador.getPaisExpedidor().setId(idPais != null ? ((BigDecimal)idPais).longValue() : 0);

			Object nmPais = obj[j++];
			identificador.getPaisExpedidor().setNmPais(nmPais != null ? (String)nmPais : "");

			Object idUf = obj[j++];
			identificador.getUfOrgaoExpediror().setId(idUf != null ? ((BigDecimal)idUf).longValue() : 0);

			Object nmUf = obj[j++];
			identificador.getUfOrgaoExpediror().setNmUf(nmUf != null ? (String)nmUf : "");

			if(!mapa.containsKey(identificador.getPessoa().getId()))
				mapa.put(identificador.getPessoa().getId(), identificador);
		}
		
		return mapa;
	}
	
	/**
	 * Responsável por recuperar o ID do identificador de uma pessoa
	 * 
	 * @param idPessoa
	 * @param idTipo
	 * @param numero
	 * @return
	 */
	public long findIdIdentificador(long idTipo, String numero) {
		try {
			String sql = "SELECT identificador.id_identificador_registrado " +
					"FROM corporativo_pre.identificador_registrado identificador " +
					"WHERE identificador.id_tipo_identificador = :idTipo " +
					"AND identificador.ds_identificador_registrado = :numero " +
					"ORDER BY identificador.id_tipo_identificador";

			Query q = getEntityManager().createNativeQuery(sql);   
			q.setParameter("idTipo", idTipo);
			q.setParameter("numero", numero);

			Long idIdentificador = ((BigDecimal)q.getSingleResult()).longValue();
			
			return idIdentificador;
		} catch (NoResultException e) {
			return 0;
		}
	}
	/**
	 * Responsável por recuperar o ID do identificador de uma pessoa, baseado no tipo do id
	 * número e o id do País Expeditor
	 *  
	 * @param idTipo
	 * @param numero
	 * @param idPaisExpedidor
	 * @return
	 */
	public long findIdIdentificador(long idTipo, String numero, long idPaisExpedidor) {
		try {
			String sql = "SELECT distinct identificador.id_identificador_registrado " +
					"FROM corporativo_pre.identificador_registrado identificador " +
					"WHERE identificador.id_tipo_identificador = :idTipo " +
					" AND identificador.ds_identificador_registrado = :numero " +
					" AND identificador.id_pais_expedidor = :idPaisExpedidor  " +
					"ORDER BY identificador.id_tipo_identificador";

			Query q = getEntityManager().createNativeQuery(sql);   
			q.setParameter("idTipo", idTipo);
			q.setParameter("numero", numero);
			q.setParameter("idPaisExpedidor", idPaisExpedidor);

			Long idIdentificador = ((BigDecimal)q.getSingleResult()).longValue();
			
			return idIdentificador;
		} catch (NoResultException e) {
			return 0;
		}
	}
	
	/**
	 * Responsável por recuperar o identificador de acordo com o tipo e o número
	 * 
	 * @param tipo
	 * @param numero
	 * @return
	 */
	public IdentificadorRegistradoPre findByTipoNumero(long tipo, String numero){
		
		String hql = "SELECT ir " +
				"FROM IdentificadorRegistradoPre ir " +    
				"WHERE ir.tipo.id = :idTipo AND " +
				"ir.numero = :numero ";
		
		Query q = getEntityManager().createQuery(hql);

		q.setParameter("idTipo", tipo);
		q.setParameter("numero", numero);
		
		@SuppressWarnings("unchecked")
		List<IdentificadorRegistradoPre> result = q.getResultList();
		
		if(result.size() > 0)
			return result.get(0);
		
		return null;
	}
	
	/**
	 * Responsável por recuperar o identificador de acordo com o tipo e o número
	 * 
	 * @param tipo
	 * @param numero
	 * @return
	 */
	public IdentificadorRegistradoPre findByPessoa(long idPessoa){
		
		String hql = "SELECT ir " +
				"FROM IdentificadorRegistradoPre ir " +    
				"WHERE ir.pessoa.id = :idPessoa  " +
				"order by ir.tipo.id asc ";
		
		Query q = getEntityManager().createQuery(hql);

		q.setParameter("idPessoa", idPessoa);
		
		@SuppressWarnings("unchecked")
		List<IdentificadorRegistradoPre> result = q.getResultList();
		
		if(result.size() > 0)
			return result.get(0);
		
		return null;
	}
	
}