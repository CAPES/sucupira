package br.gov.capes.corporativo.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.Telefone;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;

/**
 * Dao responsável por realizar as consultas referentes ao Telefone
 * 
 * @author Thiago Adelino
 *
 */
public class TelefoneDao extends GenericDao{
	
	/**
	 * Recupera o último {@link Telefone} cadastrado da pessoa
	 * @param idPessoa
	 * @return
	 */
	public Telefone findUltimoTelefoneByPessoa(long idPessoa){
		return privateFindUltimoByParams(idPessoa, 0, null, null);
	}
	
	/**
	 * Recupera o último {@link Telefone} cadastrado da pessoa com a finalidade específica
	 * @param idPessoa
	 * @param idTipoFinalidade
	 * @return
	 */
	public Telefone findUltimoTelefoneByPessoa(long idPessoa, long idTipoFinalidade){
		return privateFindUltimoByParams(idPessoa, idTipoFinalidade, null, null);
	}
	
	/**
	 * Recupera o último {@link Telefone} cadastrado da pessoa com a finalidade e tipo fisíco específico
	 * @param idPessoa
	 * @param idTipoFinalidade
	 * @param tipoFisico
	 * @return
	 */
	public Telefone findUltimoTelefoneByPessoa(long idPessoa, long idTipoFinalidade, Character tipoFisico){
		return privateFindUltimoByParams(idPessoa, idTipoFinalidade, null, tipoFisico);
	}
	
	/**
	 * Método que realiza a busca por telefone usando todos os parâmetros
	 */
	public Telefone findTelefoneByPessoaFinalidadeTipoFisico(long idPessoa, long idTipoFinalidade, Character principalFinalidade, Character tipoFisico){
		return privateFindUltimoByParams(idPessoa, idTipoFinalidade, principalFinalidade, tipoFisico);
	}
	
	/**
	 * Retorna apenas um {@link Telefone} com base nos parametros passados
	 * @param idPessoa
	 * @param idTipoFinalidade
	 * @param principalFinalidade
	 * @param csTipoFisico
	 * @return
	 */
	private Telefone privateFindUltimoByParams(long idPessoa, long idTipoFinalidade, Character principalFinalidade, Character csTipoFisico){
		String hql = 	" SELECT telefone " +
						" FROM Telefone telefone " +
						" WHERE pessoa.id = :idPessoa ";
		
		if(idTipoFinalidade > 0){
			hql += " AND telefone.tipoFinalidadeEndereco.id = :idTipoFinalidade ";
		}
		if(principalFinalidade != null){
			hql += " AND telefone.inPrincipalFinalidade = :principalFinalidade ";
		}
		if(csTipoFisico != null){
			hql += " AND telefone.csTipoFisico = :csTipoFisico ";
		}
		
		hql += " ORDER BY telefone.dhUltimaAlteracao DESC ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setMaxResults(1);
		q.setParameter("idPessoa", idPessoa);
		if(idTipoFinalidade > 0){
			q.setParameter("idTipoFinalidade", idTipoFinalidade);
		}
		if(principalFinalidade != null){
			q.setParameter("principalFinalidade", principalFinalidade);
		}
		if(csTipoFisico != null){
			q.setParameter("csTipoFisico", csTipoFisico);
		}
		
		@SuppressWarnings("unchecked")
		List<Telefone> resultList = q.getResultList();
		if(!resultList.isEmpty()){
			return resultList.get(0);
		}
		
		return null;
	}
	
	/**
	 * Recupera o {@link Telefone} cadastrado da pessoa
	 * 
	 * @param idPessoa
	 * @return
	 */
	public Collection<Telefone> findTelefonesByPessoa(long idPessoa){
		String hql = "FROM Telefone WHERE pessoa.id = :idPessoa";
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		@SuppressWarnings("unchecked")
		Collection<Telefone> tels = q.getResultList();
		return tels; 
	}

	/**
	 * Recupera os {@link Telefone} dos tipos contato e principais cadastrados da pessoa
	 * 
	 * @param idPessoa
	 * @param idTipoFinalidade
	 * @return
	 */
	public Collection<Telefone> findTelefonesTipoContatoEPrincipalByPessoa(long idPessoa, long idTipoFinalidade){
		String hql = " SELECT telefone.pessoa.id, telefone.cdArea, telefone.nrTelefone " +
					 " FROM Telefone telefone WHERE telefone.pessoa.id = :idPessoa" +
                     " AND ID_FINALIDADE_ENDERECO   = :idTipoFinalidade " +	                 
				     " AND IN_PRINCIPAL_FINALIDADE  = 'S' ";
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idTipoFinalidade", idTipoFinalidade);		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		Collection<Telefone> telefones = new ArrayList<Telefone>();
		
		for(Object[] obj : result){
			int i = 0;
			Telefone t = new Telefone();
			
			Long idPess = (Long)obj[i++];
			t.setPessoa(new PessoaFisica(idPess));
			
			Object cdArea = obj[i++];
			
			if(cdArea!=null)
				t.setCdArea(((String)cdArea).trim());
			
			t.setNrTelefone((String)obj[i++]);

			telefones.add(t);
		}
		return telefones; 
	}	
	
	/**
	 * Retorna um map com o {@link Telefone} das pessoas
	 * 
	 * @param idsPessoa
	 * @return
	 */
	public Map<Long, String> findMapaTelefonesByPessoa(Collection<Long> idsPessoa, long idTipoFinalidade){
		String hql = "SELECT telefone.pessoa.id, telefone.cdArea, telefone.nrTelefone " +
				"FROM Telefone telefone " +
				"WHERE "+ SQLUtil.gerarStringIn("telefone.pessoa.id", idsPessoa) +
				" AND telefone.tipoFinalidadeEndereco.id = :idTipoFinalidade " + 
				" AND telefone.inPrincipalFinalidade = :principal " +
				" AND telefone.csTipoFisico = :csTipoFisico " +
				"ORDER BY telefone.dhUltimaAlteracao ASC";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("principal", 'S');
		q.setParameter("csTipoFisico", 'F');
		q.setParameter("idTipoFinalidade", idTipoFinalidade);
		
		Map<Long, String> mapa = new HashMap<Long, String>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		for(Object[] obj: result){
			int i = 0;
			
			Long idPessoa = (Long)obj[i++];
			
			Telefone t = new Telefone();
			t.setCdArea((String)obj[i++]);
			t.setNrTelefone((String)obj[i++]);
			
			mapa.put(idPessoa, t.getDescricao());
			
		}
			
		return mapa;
	}
	
	/**
	 * Responsável por recuperar o {@link Telefone} das pessoa jurídicas
	 * 
	 * @param idsPessoa
	 * @return
	 */
	public Map<Long, Telefone> findTelefonesByPessoaJuridicas(Collection<Long> idsPessoa, boolean apenasFax, long... finalidades){
		try {
			String sql = "SELECT telefone.id_telefone, telefone.cd_area, telefone.nr_telefone, " +
					" telefone.ds_ramal, telefone.id_pessoa " +
					" FROM corporativo.telefone telefone " +
					" WHERE telefone.in_principal_finalidade = 'S' " +
					" AND " + SQLUtil.gerarStringIn("telefone.id_pessoa", idsPessoa);
			
			if (ValidatorUtil.isNotEmpty(finalidades))
				sql += " AND " + SQLUtil.gerarStringIn("telefone.id_finalidade_endereco", finalidades);
			
			if(apenasFax)
				sql += " AND telefone.cs_tipo_fisico = :tipoFisico ";
			
			sql += "ORDER BY telefone.dh_ultima_alteracao DESC";
			
			Query q = getEntityManager().createNativeQuery(sql);
			
			if(apenasFax){
				q.setParameter("tipoFisico", new Character('X'));
			}
			
			@SuppressWarnings("unchecked")
			List<Object> lista = q.getResultList();
			
			Map<Long, Telefone> mapa = new HashMap<Long, Telefone>();
			
			for(int i = 0; i < lista.size(); i++){
				Object[] obj = (Object[]) lista.get(i);
				int j = 0;
				
				Telefone telefone = new Telefone();
				telefone.setPessoa(new PessoaJuridica());
				
				telefone.setId(((BigDecimal)obj[j++]).longValue());
				telefone.setCdArea((String)obj[j++]);
				telefone.setNrTelefone((String)obj[j++]);
				telefone.setDsRamal((String)obj[j++]);
				telefone.getPessoa().setId(((BigDecimal)obj[j++]).longValue());
				
				if(!mapa.containsKey(telefone.getPessoa().getId()))
					mapa.put(telefone.getPessoa().getId(), telefone);
			}

			return mapa;
		} catch (NoResultException e) {
			throw null;
		}
	}
	
	public Telefone findReferenciaPrograma(long idPessoa, String cdArea, String nrTelefone, String dsRamal, char csTipoFisico) {
		
		String sql = 	" SELECT telefone.id_telefone, telefone.cd_area, telefone.nr_telefone, " +
						" telefone.ds_ramal, telefone.cs_tipo_fisico, telefone.id_pessoa " +
						
						" FROM corporativo.telefone telefone " +
						
						" WHERE telefone.id_pessoa = :idPessoa " +
						" AND telefone.id_finalidade_endereco = :idFinalidade " +
						" AND TRIM(UPPER(telefone.cd_area)) = UPPER(:cdArea) " +
						" AND TRIM(UPPER(telefone.nr_telefone)) = UPPER(:nrTelefone) " +
						" AND TRIM(UPPER(telefone.cs_tipo_fisico)) = UPPER(:csTipoFisico) " +
						" AND TRIM(UPPER(telefone.cd_pais)) = UPPER(:cdPais) ";
		
		if(isNotEmpty(dsRamal)){
			sql += " AND TRIM(UPPER(telefone.ds_ramal)) = UPPER(:dsRamal) "; 
		}else{
			sql += " AND TRIM(UPPER(telefone.ds_ramal)) IS NULL ";
		}
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idFinalidade", TipoFinalidadeEndereco.REFERENCIA_PROGRAMA);
		q.setParameter("cdArea", cdArea.trim());
		q.setParameter("nrTelefone", nrTelefone.trim());
		q.setParameter("csTipoFisico", csTipoFisico);
		q.setParameter("cdPais", Telefone.CD_PAIS_BRASIL);
		
		if(isNotEmpty(dsRamal)){
			q.setParameter("dsRamal", dsRamal.trim());
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			Telefone telefone = new Telefone();
			
			telefone.setId(parseLong(obj[i++]));
			telefone.setCdArea(parseString(obj[i++]));
			telefone.setNrTelefone(parseString(obj[i++]));
			telefone.setDsRamal(parseString(obj[i++]));
			telefone.setCsTipoFisico(parseCharacter(obj[i++]));
			telefone.setPessoa(new InstituicaoEnsino(parseLong(obj[i++])));
			
			return telefone;
		}

		return null;
	}
	
}