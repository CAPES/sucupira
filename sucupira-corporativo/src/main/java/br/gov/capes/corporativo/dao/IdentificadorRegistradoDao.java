package br.gov.capes.corporativo.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;

/**
 * Classe Dao que centraliza as consultas referentes a Identificador Registrado
 * 
 * @author Thiago Adelino
 *
 */
public class IdentificadorRegistradoDao extends GenericDao{
	
	/**
	 * Retorna apenas um {@link IdentificadorRegistrado} baseado na pessoa, desde que seja CPF ou Passaporte
	 * @param idPessoa
	 * @return
	 */
	public IdentificadorRegistrado findCPFouPassaporteByPessoa(long idPessoa) {
		return privateFindUnicoByParams(idPessoa, new long[]{TipoIdentificadorRegistrado.CPF, TipoIdentificadorRegistrado.PASSAPORTE}, null);
	 }
	
	/**
	 * Retorna apenas um {@link IdentificadorRegistrado} baseado na pessoa e nos tipos de identificador
	 * @param idPessoa
	 * @param tiposIdentificador
	 * @return
	 */
	public IdentificadorRegistrado findByPessoaTipoIdentificador(long idPessoa, long... tiposIdentificador) {
		return privateFindUnicoByParams(idPessoa, tiposIdentificador, null);
	 }
	
	/**
	 * Retorna apenas um {@link IdentificadorRegistrado} baseado no tipo e no número
	 * @param tipo
	 * @param numero
	 * @return
	 */
	public IdentificadorRegistrado findByTipoNumero(long tipo, String numero){
		return privateFindUnicoByParams(0, new long[]{tipo}, numero);
	}
	
	/**
	 * Retorna apenas um {@link IdentificadorRegistrado} baseado na pessoa
	 * @param idPessoa
	 * @return
	 */
	public IdentificadorRegistrado findByPessoa(long idPessoa) {
		return privateFindUnicoByParams(idPessoa, null, null);
	}
	
	/**
	 * Retorna apenas um {@link IdentificadorRegistrado} baseado nos parametros passados
	 * @param idPessoa
	 * @param tiposIdentificador
	 * @param numeroIdentificador
	 * @return
	 */
	private IdentificadorRegistrado privateFindUnicoByParams(long idPessoa, long[] tiposIdentificador, String numeroIdentificador) {
		IdentificadorRegistrado ident = null;
		
		List<IdentificadorRegistrado> listaIdent = privateFindAllByParams(1, idPessoa, tiposIdentificador, numeroIdentificador);
		if(!listaIdent.isEmpty()){
			ident = listaIdent.get(0);
		}
		
		return ident;
	}
	
	/**
	 * Retorna todos os {@link IdentificadorRegistrado} de uma pessoa
	 * @param idPessoa
	 * @return
	 */
	public List<IdentificadorRegistrado> findAllIdentificadores(long idPessoa){
		return privateFindAllByParams(0, idPessoa, null, null);
	}
	
	/**
	 * Retorna todos os {@link IdentificadorRegistrado} baseados no número e no tipo do identificador
	 * @param idTipoIdentificador
	 * @param numero
	 * @return
	 */
	public List<IdentificadorRegistrado> findAllIdentificadores(long idTipoIdentificador, String numero) {
		return privateFindAllByParams(0, 0, new long[] {idTipoIdentificador}, numero);
	}
	
	/**
	 * Busca todos os  baseados nos parametros passados
	 * @param maxResult
	 * @param idPessoa
	 * @param tiposIdentificador
	 * @param numeroIdentificador
	 * @return
	 */
	private List<IdentificadorRegistrado> privateFindAllByParams(int maxResult, long idPessoa, long[] tiposIdentificador, String numeroIdentificador) {
		StringBuilder builder = 	new StringBuilder(
						" select i " +						
						" from IdentificadorRegistrado i " +
						" WHERE 1=1 "
		);
		
		if(idPessoa > 0){
			builder.append(" AND i.pessoa.id = :idPessoa ");
		}
		if(isNotEmpty(tiposIdentificador)){
			builder.append(" AND ");
			builder.append(SQLUtil.gerarStringIn("i.tipoIdentificadorRegistrado.id", tiposIdentificador));
		}
		if(isNotEmpty(numeroIdentificador)){
			builder.append(" AND UPPER(i.numeroIdentificadorRegistrado) = UPPER(:numeroIdentificador) ");
		}
		
		builder.append(" ORDER BY i.tipoIdentificadorRegistrado.id ASC ");

		Query q = getEntityManager().createQuery(builder.toString());
		
		if(maxResult > 0){
			q.setMaxResults(1);
		}
		if(idPessoa > 0){
			q.setParameter("idPessoa", idPessoa);
		}
		if(isNotEmpty(numeroIdentificador)){
			q.setParameter("numeroIdentificador", numeroIdentificador.trim());
		}
		
		@SuppressWarnings("unchecked")
		List<IdentificadorRegistrado> result = q.getResultList();
		
		return result;
	}

	/**
	 * Retorna o {@link IdentificadorRegistrado} de forma projetada baseado no tipo e na pessoa
	 * 
	 * @param tipo
	 * @param idPessoa
	 * @return
	 */
	public IdentificadorRegistrado findProjetadoByTipoPessoa(long idTipo, long idPessoa) {
		String hql = 	" select i.id, i.numeroIdentificadorRegistrado, " +
						" i.tipoIdentificadorRegistrado.id, i.pessoa.id " +
						" from IdentificadorRegistrado i " +    
						" where i.tipoIdentificadorRegistrado.id = :idTipo " +
						" and i.pessoa.id = :idPessoa ";

		Query q = getEntityManager().createQuery(hql.toString());   
		q.setParameter("idTipo", idTipo);
		q.setParameter("idPessoa", idPessoa);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj : lista){
			int i = 0;
			
			IdentificadorRegistrado ident = new IdentificadorRegistrado();
			
			ident.setId((Long)obj[i++]);
			ident.setNumeroIdentificadorRegistrado((String)obj[i++]);
			ident.setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado((Long)obj[i++]));
			
			if(ident.getTipoIdentificadorRegistrado().isCNPJ())
				ident.setPessoa(new PessoaJuridica());
			else
				ident.setPessoa(new PessoaFisica());
			
			ident.getPessoa().setId((Long)obj[i++]);
			
			return ident;
		}
		
		return null;
	}
	
	
	
	/**
	 * Retorna o {@link IdentificadorRegistrado} de forma projetada baseado na pessoa
	 * 
	 * @param tipo
	 * @param idPessoa
	 * @return
	 */
	public List<IdentificadorRegistrado> findProjetadoByPessoa(long idPessoa) {
		
		String sql = " SELECT DISTINCT ir.ID_IDENTIFICADOR_REGISTRADO, ir.ds_identificador_registrado, " +
					 " tir.id_tipo_identificador, tir.ds_tipo_identificador " + 
					 " FROM corporativo.identificador_registrado ir " +
					 " JOIN corporativo.tipo_identificador_registrado tir ON tir.id_tipo_identificador = ir.id_tipo_identificador " +
					 " WHERE ir.id_pessoa = :idPessoa ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPessoa", idPessoa);
		
		List<IdentificadorRegistrado> identificadores = new ArrayList<IdentificadorRegistrado>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			IdentificadorRegistrado ident = new IdentificadorRegistrado();
			
			ident.setId(parseLong(obj[i++]));
			ident.setNumeroIdentificadorRegistrado(parseString(obj[i++]));
			ident.setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(parseLong(obj[i++])));
			ident.getTipoIdentificadorRegistrado().setDsTipoIdentificador(parseString(obj[i++]));
			
			identificadores.add(ident);
		}
		
		return identificadores;
	}
	
	/**
	 * Retorna um mapa de {@link IdentificadorRegistrado} baseado ids das pessoas
	 * 
	 * @param idsPessoas
	 * @return
	 */
	public Map<Long, List<IdentificadorRegistrado>> findIdentRegisByPessoa(Collection<Pessoa> idsPessoas){
		String sql = "SELECT " +
						" ir.id_pessoa, " +
						" tir.id_tipo_identificador, tir.ds_tipo_identificador, " +
						" ir.ID_IDENTIFICADOR_REGISTRADO, ir.ds_identificador_registrado" +
						
						" FROM corporativo.identificador_registrado ir " +
						" INNER JOIN corporativo.tipo_identificador_registrado tir ON tir.id_tipo_identificador = ir.id_tipo_identificador " +
						
						" WHERE " + SQLUtil.gerarStringInPersistDB("ir.id_pessoa",idsPessoas);
		
		Query q = getEntityManager().createNativeQuery(sql);
		List<Object[]>resultados = q.getResultList();
		
		Map<Long, List<IdentificadorRegistrado>> mapa = new HashMap<Long, List<IdentificadorRegistrado>>();
		for(Object[] obj: resultados){
			int i = 0;
			
			List<IdentificadorRegistrado> identificadores = new ArrayList<IdentificadorRegistrado>();
			
			Long idPessoa = ((BigDecimal)obj[i++]).longValue();
			if(!ValidatorUtil.isEmpty(mapa.get(idPessoa))){
				identificadores = mapa.get(idPessoa);
			}

			TipoIdentificadorRegistrado tir = new TipoIdentificadorRegistrado();
			tir.setId(((BigDecimal)obj[i++]).longValue());
			tir.setDsTipoIdentificador((String)obj[i++]);
			
			IdentificadorRegistrado ir = new IdentificadorRegistrado();
			ir.setId(((BigDecimal)obj[i++]).longValue());
			ir.setNumeroIdentificadorRegistrado((String)obj[i++]);
			
			ir.setTipoIdentificadorRegistrado(tir);
			
			identificadores.add(ir);
			
			mapa.put(idPessoa, identificadores);
		}
		
		return mapa;
	}
	
	/**
	 * Método que retorna um mapa com o {@link IdentificadorRegistrado} de uma pessoa,
	 * com base em seu id e os tipos de identificadores
	 * 
	 * @param idsPessoas
	 * @param idsTipoIdentificador
	 * @return
	 */
	public Map<Long, IdentificadorRegistrado> findIdentificadorByPessoaTipoDocumento(Collection<Long> idsPessoas, long... idsTipoIdentificador){
		
		String sql = "SELECT "+ 
						" ir.id_pessoa, "+ 
						" tir.id_tipo_identificador, tir.ds_tipo_identificador, "+ 
						" ir.id_identificador_registrado, ir.ds_identificador_registrado," +
						" ir.id_pais_expedidor, pais.nm_pais "+
						" FROM corporativo.identificador_registrado ir  "+
						" INNER JOIN corporativo.tipo_identificador_registrado tir ON tir.id_tipo_identificador = ir.id_tipo_identificador" +
                        " INNER JOIN corporativo.pais pais on pais.id_pais = ir.id_pais_expedidor " +

						" WHERE "+ SQLUtil.gerarStringIn("ir.id_pessoa", idsPessoas) +
						" AND ir.id_tipo_identificador IN "+ SQLUtil.gerarStringIn(idsTipoIdentificador) +
						" AND ir.id_identificador_registrado = ( " +
						"	SELECT   MAX(identif.id_identificador_registrado) AS maior_identificador_registrado " +
						" 	FROM corporativo.identificador_registrado identif  " +
						"	WHERE identif.id_pessoa = ir.id_pessoa " +
						"	AND identif.id_tipo_identificador IN "+ SQLUtil.gerarStringIn(idsTipoIdentificador) +
						" ) ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		HashMap<Long, IdentificadorRegistrado> mapa = new HashMap<Long, IdentificadorRegistrado>();

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj: lista){
			int i = 0;

			Long idPessoa = ((BigDecimal)obj[i++]).longValue();

			TipoIdentificadorRegistrado tir = new TipoIdentificadorRegistrado();
			tir.setId(((BigDecimal)obj[i++]).longValue());
			tir.setDsTipoIdentificador((String)obj[i++]);
			
			IdentificadorRegistrado ir = new IdentificadorRegistrado();
			ir.setId(((BigDecimal)obj[i++]).longValue());
			ir.setNumeroIdentificadorRegistrado((String)obj[i++]);
			ir.setPaisExpedidor(new Pais(parseLong(obj[i++])));
			ir.getPaisExpedidor().setNmPais(parseString(obj[i++]));
			ir.setTipoIdentificadorRegistrado(tir);
			
			mapa.put(idPessoa, ir);
		}
		
		return mapa;
	}
	
	/**
	 * Verifica se já existe um {@link IdentificadorRegistrado} já cadastrado
	 * 
	 * @param idPessoa
	 * @param idTipo
	 * @param numero
	 * @param idPais
	 * @return
	 */
	public boolean existeIdentificador(long idPessoa, long idTipo, String numero, long idPais) {
		String hql = "SELECT COUNT(identificador.id) " +
				"FROM IdentificadorRegistrado identificador " +    
				"WHERE identificador.tipoIdentificadorRegistrado.id = :idTipo " +
				"AND identificador.numeroIdentificadorRegistrado = :numero " +
				"AND identificador.paisExpedidor.id = :idPais ";
		
		if(idPessoa > 0)
			hql += "AND identificador.pessoa.id != :idPessoa ";
		
		Query q = getEntityManager().createQuery(hql.toString());
		q.setParameter("idTipo", idTipo);
		q.setParameter("numero", numero);
		q.setParameter("idPais", idPais);
		
		if(idPessoa > 0)
			q.setParameter("idPessoa", idPessoa);

		Long identiticadores = (Long)q.getSingleResult();
		
		if(identiticadores > 0)
			return true;
		else
			return false;
	}
	
}