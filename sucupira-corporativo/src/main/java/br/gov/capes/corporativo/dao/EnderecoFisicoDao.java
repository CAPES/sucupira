package br.gov.capes.corporativo.dao;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Named;
import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.EnderecoFisico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Municipio;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.Regiao;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.Uf;

/**
 * Classe Dao que centraliza as consultas referente ao Endereco Fisico 
 *
 * @author Mário Melo
 *
 */
@Named
public class EnderecoFisicoDao extends GenericDao {
	
	/**
	 * Método que retorna {@link EnderecoFisico} com base no id da pessoa
	 * 
	 * @param idPessoa
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public List<EnderecoFisico> findEnderecoFisicoByPessoa(long idPessoa) {
		  StringBuilder hql = new StringBuilder( 
		    " select e from EnderecoFisico e " +
		    " inner join  e.pessoa p " +    
		    " where p.id = :idPessoa ");

		  Query q = getEntityManager().createQuery(hql.toString());   
		  q.setParameter("idPessoa", idPessoa);
		  
		  return q.getResultList();
	 }	
	
	/**
	 * Método que retorna um {@link EnderecoFisico} com base no id pessoa e no tipo finalidade 
	 * da mesma
	 * 
	 * @param idPessoa
	 * @param idTipoFinalidade
	 * @return
	 */
	public EnderecoFisico findEnderecoFisicoByPessoaTipoFinalidade(long idPessoa, long idTipoFinalidade) {
		try{
			StringBuilder hql = new StringBuilder( 
		    " select e from EnderecoFisico e " +
		    " inner join  e.pessoa p " +    
		    " where p.id = :idPessoa " +
		    " and e.tipoFinalidadeEndereco.id = :idTipoFinalidade ");

		  Query q = getEntityManager().createQuery(hql.toString());   
		  q.setParameter("idPessoa", idPessoa);
		  q.setParameter("idTipoFinalidade", idTipoFinalidade);
		  q.setMaxResults(1);
		  return (EnderecoFisico) q.getSingleResult();
		}catch(NoResultException nre){
			return null;
		}
	 }	
	
	/**
	 * Recupera o {@link EnderecoFisico} principal de uma pessoa/instituição
	 * 
	 * @param idPessoa
	 * @return
	 */
	public EnderecoFisico findEnderecoFisicoPrincipalByPessoa(long idPessoa){
		return findEnderecoFisicoPrincipalByPessoa(idPessoa, null);
	}
	
	/**
	 * Recupera o {@link EnderecoFisico} principal de uma pessoa/instituição
	 * 
	 * @param idPessoa
	 * @return
	 */
	public EnderecoFisico findEnderecoFisicoPrincipalByPessoa(long idPessoa, Long idTipoFinalidadeEndereco){
		try {
			String hql = "SELECT e " +
					"FROM EnderecoFisico e " +
					"WHERE e.pessoa.id = :idPessoa " +
					"AND e.inPrincipalFinalidade = :principal ";
			if(!ValidatorUtil.isEmpty(idTipoFinalidadeEndereco)){
				hql+=" AND e.tipoFinalidadeEndereco.id = :idTipoFinalidadeEndereco ";
			}
			hql+=" ORDER BY e.dhUltimaAlteracao DESC";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idPessoa", idPessoa);
			q.setParameter("principal", 'S');
			
			if(!ValidatorUtil.isEmpty(idTipoFinalidadeEndereco))
				q.setParameter("idTipoFinalidadeEndereco", idTipoFinalidadeEndereco);
			
			q.setMaxResults(1);
			
			EnderecoFisico endereco = (EnderecoFisico)q.getSingleResult();
			
			return endereco;
		} catch (NoResultException e) {
			return null;
		}
	}
	
	
	/**
	 * Recupera o {@link EnderecoFisico} principal de uma pessoa/instituição e agrupa em um mapa
	 * 
	 * @param idPessoa
	 * @return
	 */
	public Map<Long, EnderecoFisico> findMapEnderecoFisicoPrincipalByPessoaIES(List<Long> idIes, long... tiposFinalidade){
		
			String hql = "SELECT e.pessoa.id, e " +
					" FROM EnderecoFisico e " +
					" WHERE " + SQLUtil.gerarStringIn("e.pessoa.id",idIes) ;
			
			if (tiposFinalidade.length > 0)
				hql += " AND " +SQLUtil.gerarStringIn("tipoFinalidadeEndereco.id", tiposFinalidade);
					
			hql += " AND e.inPrincipalFinalidade = :principal " +
					" ORDER BY e.dhUltimaAlteracao DESC";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("principal", 'S');

			Map<Long, EnderecoFisico> mapa = new HashMap<Long, EnderecoFisico>();
			
			List<Object[]> result = q.getResultList();
			
			for(Object[] obj: result){
				int i = 0;
				mapa.put((Long)obj[i++], (EnderecoFisico)obj[i++]);
			}
			
			return mapa;
	}
	
	/**
	 * Recupera o {@link EnderecoFisico} principal de uma pessoa/instituição e agrupa em um mapa
	 * @param idIes
	 * @return
	 */
	public Map<Long, EnderecoFisico> findMapEnderecoFisicoPrincipalByPessoaIESProjetado(List<Long> idIes){
		return findPrincipalByPessoaProjetado(idIes, 0);
	}
	
	/**
	 * Recupera o {@link EnderecoFisico} principal de uma pessoa/instituição com finalidade e agrupa em um mapa
	 * @param idIes
	 * @param idTipoFinalidadeEndereco
	 * @return
	 */
	public Map<Long, EnderecoFisico> findPrincipalByPessoaProjetado(List<Long> idIes, long idTipoFinalidadeEndereco){

			String sql = " select "+
					        " ef.id_pessoa, "+
					        " ef.id_endereco_fisico, " +
					        " ef.nr_cep, " +
					        " ef.ds_logradouro, " +
					        " ef.ds_numero_endereco, " +
					        " ef.ds_complemento, " +
					        " ef.nm_bairro, "+
					        " municipio.id_municipio, "+
					        " municipio.nm_municipio, "+
					        " uf.id_uf, "+
					        " uf.nm_uf, "+
					        " uf.sg_uf, "+
					        " regiao.id_regiao, "+ 
					        " regiao.nm_regiao, "+
					        " ef.id_pais "+
					      " from corporativo.endereco_fisico ef "+
					      " left join corporativo.municipio municipio on municipio.id_municipio = ef.id_municipio "+
					      " left join corporativo.uf uf on uf.id_uf = municipio.id_uf "+
					      " left join corporativo.regiao regiao on regiao.id_regiao = uf.id_regiao "+
					      
					      " WHERE ef.in_principal_finalidade = 'S' " + 
					      " AND " + SQLUtil.gerarStringIn("ef.id_pessoa", idIes);
					      
			if(idTipoFinalidadeEndereco > 0){
				sql += " AND ef.id_finalidade_endereco = :idTipoFinalidadeEndereco ";
			}
			
			sql += " ORDER BY ef.dh_ultima_alteracao DESC ";
			
			Query q = getEntityManager().createNativeQuery(sql);
			if(idTipoFinalidadeEndereco > 0){
				q.setParameter("idTipoFinalidadeEndereco", idTipoFinalidadeEndereco);
			}
			
			Map<Long, EnderecoFisico> mapa = new HashMap<Long, EnderecoFisico>();
			
			@SuppressWarnings("unchecked")
			List<Object[]> result = q.getResultList();
			for(Object[] obj: result){
				int i = 0;
				Long idPessoa = ((BigDecimal)obj[i++]).longValue();
				
				EnderecoFisico ef = new EnderecoFisico();
				ef.setId(((BigDecimal)obj[i++]).longValue());
				ef.setNrCep((String)obj[i++]);
				ef.setDsLogradouro((String)obj[i++]);
				ef.setDsNumeroEndereco((String)obj[i++]);
				ef.setDsComplemento((String)obj[i++]);
				ef.setNmBairro((String)obj[i++]);
				ef.setMunicipio(new Municipio());
				ef.getMunicipio().setId(((BigDecimal)obj[i++]).longValue());
				ef.getMunicipio().setNmMunicipio((String)obj[i++]);
				ef.getMunicipio().setUf(new Uf());
				ef.getMunicipio().getUf().setId(((BigDecimal)obj[i++]).longValue());
				ef.getMunicipio().getUf().setNmUf((String)obj[i++]);
				ef.getMunicipio().getUf().setSgUf((String)obj[i++]);
				ef.getMunicipio().getUf().setRegiao(new Regiao());
				ef.getMunicipio().getUf().getRegiao().setId(((BigDecimal)obj[i++]).longValue());
				ef.getMunicipio().getUf().getRegiao().setNmRegiao((String)obj[i++]);
				ef.setPais(new Pais(((BigDecimal)obj[i++]).longValue()));
				mapa.put(idPessoa, ef);
			}
			
			return mapa;
	}
	
	/**
	 * Responsável por recuperar o {@link EnderecoFisico} pelo id do programa
	 * 
	 * @param idsPessoa
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public List<String> findCEPByPrograma(long idPrograma){
		
		String sql = "SELECT " +
						" endereco.NR_CEP " +
					 " FROM PPG_GESTAO.PROGRAMA_PPG ppg " +
					 " INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pies ON ppg.ID_PROGRAMA = pies.ID_PROGRAMA " +
					 " INNER JOIN CORPORATIVO.ENDERECO_FISICO endereco ON pies.ID_INSTITUICAO_ENSINO = endereco.ID_PESSOA " +
					 " INNER JOIN PPG_GESTAO.PROGRAMA_IES_PERIODO periodo ON periodo.ID_PROGRAMA_IES_PERIODO = pies.ID_PROGRAMA_IES_PERIODO " +
					 " WHERE " +
					 	" endereco.NR_CEP IS NOT NULL " +
						" AND periodo.DH_FIM IS NULL " +
						" AND ppg.ID_PROGRAMA =:idPrograma " +
						" AND endereco.IN_PRINCIPAL_FINALIDADE = 'S' " +
					 " ORDER BY " +
					 " pies.IN_IES_PRINCIPAL ASC";

		Query q = getEntityManager().createNativeQuery(sql);

		q.setParameter("idPrograma", idPrograma);
		
		return q.getResultList();
	}

	public EnderecoFisico findEnderecoByEndereco(String dsLogradouro, String dsNumeroEndereco, String dsComplemento, String nmBairro, long idMunicipio, long idPessoa) {
		 
		String sql =  " SELECT ef.id_endereco_fisico, " +
		        " 	ef.ds_logradouro, ef.ds_numero_endereco, " +
		        " 	ef.ds_complemento, ef.nm_bairro, ef.nr_cep, " +
		        " 	ef.id_municipio, ef.id_pais " +
				" FROM corporativo.endereco_fisico ef ";
		
		if(isNotEmpty(dsLogradouro))
			sql += " WHERE TRIM(UPPER(ef.ds_logradouro)) = UPPER(:dsLogradouro) ";
		
		if (idPessoa > 0)
			sql += " AND ef.id_pessoa = :idPessoa ";
		
		if(idMunicipio > 0)
			sql += " AND ef.id_municipio = :idMunicipio ";
		
		if(isNotEmpty(nmBairro))
			sql += " AND TRIM(UPPER(ef.nm_bairro)) = UPPER(:nmBairro) ";
		
		if(isNotEmpty(dsNumeroEndereco))
			sql += " AND TRIM(UPPER(ef.ds_numero_endereco)) = UPPER(:dsNumeroEndereco) ";
		
		if(isNotEmpty(dsComplemento))
			sql += " AND "+SQLUtil.removerQuebraLinha("TRIM(UPPER(ef.ds_complemento))")+" = UPPER(:dsComplemento) ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("dsLogradouro", dsLogradouro.trim());
		if (idPessoa > 0)
			q.setParameter("idPessoa", idPessoa);
		if(idMunicipio > 0){
			q.setParameter("idMunicipio", idMunicipio);
		}
		if(isNotEmpty(nmBairro)){
			q.setParameter("nmBairro", nmBairro.trim());
		}
		if(isNotEmpty(dsNumeroEndereco)){
			q.setParameter("dsNumeroEndereco", dsNumeroEndereco.trim());
		}

		if(isNotEmpty(dsComplemento)){
			q.setParameter("dsComplemento", StringUtil.removeQuebraLinha(dsComplemento.trim()));
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			EnderecoFisico ef = new EnderecoFisico();
			ef.setId(parseLong(obj[i++]));
			ef.setDsLogradouro(parseString(obj[i++]));
			ef.setDsNumeroEndereco(parseString(obj[i++]));
			ef.setDsComplemento(parseString(obj[i++]));
			ef.setNmBairro(parseString(obj[i++]));
			ef.setNrCep(parseString(obj[i++]));
			
			ef.setMunicipio(new Municipio(parseLong(obj[i++])));
			ef.setPais(new Pais(parseLong(obj[i++])));

			return ef;
		}

		return null;
		
	}
		
	/**
	 * Retorna o {@link EnderecoFisico} do tipo ReferenciaPrograma com os dados passados
	 * @param idPessoa
	 * @param dsLogradouro
	 * @param dsComplemento
	 * @param nmBairro
	 * @param nrCep
	 * @param idMunicipio
	 * @return
	 */
	public EnderecoFisico findReferenciaPrograma(long idPessoa, String dsLogradouro, String dsNumeroEndereco, String dsComplemento, String nmBairro, String nrCep, long idMunicipio) {
		
		String sql =  " SELECT ef.id_endereco_fisico, " +
				        " ef.ds_logradouro, ef.ds_numero_endereco, " +
				        " ef.ds_complemento, ef.nm_bairro, ef.nr_cep, ef.nm_cidade_exterior, " +
				        " ef.in_principal_finalidade, " +
				        " ef.id_pessoa, "+
				        " ef.id_finalidade_endereco, "+
				        " ef.id_municipio, ef.id_pais " +
				      " FROM corporativo.endereco_fisico ef "+
				      
				      " WHERE ef.id_pessoa = :idPessoa " +
				      " AND ef.id_finalidade_endereco = :idTipoFinalidade " +
				      " AND TRIM(UPPER(ef.ds_logradouro)) = UPPER(:dsLogradouro) ";
		
		if(idMunicipio > 0){
			sql += " AND ef.id_municipio = :idMunicipio ";
		}else{
			sql += " AND ef.id_municipio IS NULL ";
		}
		
		if(isNotEmpty(nmBairro)){
			sql += " AND TRIM(UPPER(ef.nm_bairro)) = UPPER(:nmBairro) ";
		}else{
			sql += " AND TRIM(ef.nm_bairro) IS NULL ";
		}
		
		if(isNotEmpty(dsNumeroEndereco)){
			sql += " AND TRIM(UPPER(ef.ds_numero_endereco)) = UPPER(:dsNumeroEndereco) ";
		}else{
			sql += " AND TRIM(ef.ds_numero_endereco) IS NULL ";
		}
		
		if(isNotEmpty(nrCep)){
			sql += " AND (TRIM(UPPER(ef.nr_cep)) = UPPER(:nrCep) OR TRIM(UPPER(ef.nr_cep)) = UPPER(:nrCepSemFormato))";
		}else{
			sql += " AND TRIM(ef.nr_cep) IS NULL ";
		}
		
		if(isNotEmpty(dsComplemento)){
			sql += " AND "+SQLUtil.removerQuebraLinha("TRIM(UPPER(ef.ds_complemento))")+" = UPPER(:dsComplemento) ";
		}else{
			sql += " AND TRIM(ef.ds_complemento) IS NULL ";
		}
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idTipoFinalidade", TipoFinalidadeEndereco.REFERENCIA_PROGRAMA);
		q.setParameter("dsLogradouro", dsLogradouro.trim());
		if(idMunicipio > 0){
			q.setParameter("idMunicipio", idMunicipio);
		}
		if(isNotEmpty(nmBairro)){
			q.setParameter("nmBairro", nmBairro.trim());
		}
		if(isNotEmpty(dsNumeroEndereco)){
			q.setParameter("dsNumeroEndereco", dsNumeroEndereco.trim());
		}
		if(isNotEmpty(nrCep)){
			q.setParameter("nrCep", nrCep.trim());
			q.setParameter("nrCepSemFormato", nrCep.replaceAll("([.-])+", "").trim());
		}
		if(isNotEmpty(dsComplemento)){
			q.setParameter("dsComplemento", StringUtil.removeQuebraLinha(dsComplemento.trim()));
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			EnderecoFisico ef = new EnderecoFisico();
			ef.setId(parseLong(obj[i++]));
			ef.setDsLogradouro(parseString(obj[i++]));
			ef.setDsNumeroEndereco(parseString(obj[i++]));
			ef.setDsComplemento(parseString(obj[i++]));
			ef.setNmBairro(parseString(obj[i++]));
			ef.setNrCep(parseString(obj[i++]));
			ef.setNmCidadeExterior(parseString(obj[i++]));
			ef.setInPrincipalFinalidade(parseCharacter(obj[i++]));
			
			ef.setPessoa(new InstituicaoEnsino(parseLong(obj[i++])));
			ef.setTipoFinalidadeEndereco(new TipoFinalidadeEndereco(parseLong(obj[i++])));
			ef.setMunicipio(new Municipio(parseLong(obj[i++])));
			ef.setPais(new Pais(parseLong(obj[i++])));

			return ef;
		}

		return null;
	}
	
}
