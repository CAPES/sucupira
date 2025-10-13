package br.gov.capes.corporativo.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.EPrincipalFinalidade;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;

/**
 * Classe que centraliza as consultas referentes a Correio Eletronico
 * 
 * @author Thiago Adelino
 *
 */
public class CorreioEletronicoDao extends GenericDao{

	/**
	 * Verifica se já existe e-mail cadastrado na CAPES para outra pessoa
	 * 
	 * 
	 * @param idPessoa
	 * @param email
	 * @return Integer
	 */
	public List<CorreioEletronico> findEmailNaCapes(long idPessoa, String email){
		
		String sql = 	"SELECT correio.ID_CORREIO_ELETRONICO ,pessoa.ID_PESSOA, pessoa.tp_pessoa " + 
						"  FROM CORPORATIVO.CORREIO_ELETRONICO correio " +
						"  JOIN CORPORATIVO.PESSOA pessoa ON pessoa.ID_PESSOA = correio.ID_PESSOA " +
						" WHERE correio.ID_PESSOA <> :idPessoa " + 
						" AND correio.DT_DESATIVACAO IS NULL " + 
						" AND (correio.DS_CORREIO_ELETRONICO = :email"
						+ " OR correio.DS_CORREIO_ELETRONICO = :emailUpper)";
		
		Query q = getEntityManager().createNativeQuery(sql);

		q.setParameter("idPessoa", idPessoa);
		q.setParameter("email", email);
		q.setParameter("emailUpper", email.toUpperCase());
		
		List<CorreioEletronico> correios = new ArrayList<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		for(Object[] obj : result){
			int i =0;
			CorreioEletronico c = new CorreioEletronico();
			c.setId(parseLong(obj[i++]));
			c.setPessoa(new PessoaFisica(parseLong(obj[i++])));
			c.setTpPessoa(parseCharacter(obj[i++]));
			correios.add(c);
		}
		
		return correios;
		
	}	
	
	public List<CorreioEletronico> findEmailByDescricao(String email) {
		
		String sql = 	" SELECT correio.ID_CORREIO_ELETRONICO, " +
				 		" correio.ds_correio_eletronico, " +
			 			" pessoa.ID_PESSOA" + 
						" FROM CORPORATIVO.CORREIO_ELETRONICO correio " +
						" JOIN CORPORATIVO.PESSOA pessoa ON pessoa.ID_PESSOA = correio.ID_PESSOA " +
						" WHERE UPPER(correio.DS_CORREIO_ELETRONICO) = :emailUpper " +
						" AND pessoa.tp_pessoa = '" + Pessoa.TIPO_FISICA + "'" +
						" AND correio.DT_DESATIVACAO IS NULL " ;
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("emailUpper", email.toUpperCase());
		
		List<CorreioEletronico> correios = new ArrayList<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		for(Object[] obj : result){
			int i =0;
			CorreioEletronico c = new CorreioEletronico();
			c.setId(parseLong(obj[i++]));
			c.setDsCorreioEletronico(parseString(obj[i++]));
			c.setPessoa(new PessoaFisica(parseLong(obj[i++])));
			correios.add(c);
		}
		
		return correios;
		
	}	
	
	/**
	 * Método que retorna apenas um registro de {@link CorreioEletronico}, 
	 * com base na pessoa passada como parâmetro
	 * 
	 * @param idPessoa
	 * @return
	 */
	public CorreioEletronico findCorreioEletronicoByPessoa(long idPessoa){
		
		String hql = " SELECT ce FROM CorreioEletronico ce " +
					 " WHERE ce.pessoa.id = :idPessoa " +
					 " AND ce.finalidadeEndereco.id = :tipoFinalidade " +
					 " ORDER BY ce.inPrincipalFinalidade DESC ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setMaxResults(1);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("tipoFinalidade", TipoFinalidadeEndereco.CONTATO);
		
		@SuppressWarnings("unchecked")
		List<CorreioEletronico> resultado = q.getResultList();
		
		if(!ValidatorUtil.isEmpty(resultado)){
			CorreioEletronico email = resultado.get(0);
			return email;
		}
		
		return null;
	}
	
	/**
	 * Método que retorna apenas um registro de {@link CorreioEletronico}, com base na 
	 * pessoa passada como parâmetro e na descricao do email
	 * 
	 * @param idPessoa
	 * @param descricao
	 * @return
	 */
	public CorreioEletronico findCorreioEletronicoByPessoaDs(long idPessoa, String descricao){
		
		String hql = " SELECT ce FROM CorreioEletronico ce " +
					 " WHERE ce.pessoa.id = :idPessoa " +
					 " AND ce.dsCorreioEletronico = :dsCorreio " +
					 " AND ce.dtdesativacao IS NULL " +
					 " ORDER BY ce.dhUltimaAlteracao DESC";
		
		Query q = getEntityManager().createQuery(hql);
		q.setMaxResults(1);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("dsCorreio", descricao);

		@SuppressWarnings("unchecked")
		List<CorreioEletronico> resultado = q.getResultList();
		
		if(!ValidatorUtil.isEmpty(resultado))
			return resultado.get(0);
		
		return null;
	}
	
	/**
	 * Lista os registros de {@link CorreioEletronico}, com base no id da pessoa passada 
	 * como parâmetro
	 * 
	 * @param idPessoa
	 * @return
	 */
	public List<CorreioEletronico> findAllCorreioEletronicoByPessoa(long idPessoa){
		String hql = "SELECT ce " +
				"FROM CorreioEletronico ce " +
				"WHERE ce.pessoa.id = :idPessoa " +
				"ORDER BY ce.dhUltimaAlteracao DESC";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		
		@SuppressWarnings("unchecked")
		List<CorreioEletronico> resultado = q.getResultList();
		
		if(!ValidatorUtil.isEmpty(resultado))
			return resultado;
		
		return null;
	}
	
	/**
	 * Lista os registros de {@link CorreioEletronico}, com base no id da pessoa tipo de 
	 * finalidade e o email
	 * 
	 * @param idPessoa
	 * @param tipoFinalidade
	 * @param email
	 * @return
	 */
	public List<CorreioEletronico> findAllCorreioEletronicoByPessoaTipoContato(long idPessoa, long tipoFinalidade, String email){
		
		String hql = " SELECT ce FROM CorreioEletronico ce " +
					 " WHERE ce.pessoa.id = :idPessoa " +
					 " AND ce.dtdesativacao IS NULL " ;
		
		if(tipoFinalidade > 0 )
			hql +=" AND ce.finalidadeEndereco.id = :tipoFinalidade ";
		
		if(!ValidatorUtil.isEmpty(email)){
			hql += " AND upper(ce.dsCorreioEletronico) = :email";
		}
					
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("idPessoa", idPessoa);
		
		if(tipoFinalidade > 0 )
			q.setParameter("tipoFinalidade", tipoFinalidade);
		
		if(!ValidatorUtil.isEmpty(email))
			q.setParameter("email", email.trim().toUpperCase());
		
		@SuppressWarnings("unchecked")
		List<CorreioEletronico> resultList = q.getResultList();
		
		return resultList;
	}
	
	/**
	 * Responsável por recuperar o {@link CorreioEletronico} principal de uma pessoa
	 * 
	 * @param idPessoa
	 * @return
	 */
	public String findEmailPrincipal(long idPessoa){
		Map<Long, String> mapa = emailPrincipalContato(Arrays.asList(idPessoa));
		if(mapa.containsKey(idPessoa)){
			return mapa.get(idPessoa);
		}
		return "";
	}
	
	/**
	 * Responsável por verificar se existe {@link CorreioEletronico} como principal 
	 * das pessoas e/ou instituições informados
	 * 
	 * @param idsProgramaIes
	 * @return
	 * @throws DAOException
	 */
	public Map<Long, String> emailPrincipalContato(Collection<Long> idsPessoa, long... tiposFinalidades) {
		
		String hql = " SELECT ce.pessoa.id, ce.dsCorreioEletronico " +
					 
					 " FROM CorreioEletronico ce " +
					 
					 " WHERE ce.inPrincipalFinalidade = :principal " +
					 " AND " + SQLUtil.gerarStringIn("ce.pessoa.id",idsPessoa);
		
		if(isNotEmpty(tiposFinalidades)){
			hql += " AND " + SQLUtil.gerarStringIn("ce.finalidadeEndereco.id", tiposFinalidades);
		}
		
		hql += " ORDER BY ce.dhUltimaAlteracao DESC ";
	
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("principal", EPrincipalFinalidade.SIM.getCodigo());
		
		Map<Long, String> mapa = new HashMap<Long, String>();
		
		@SuppressWarnings("unchecked")
		List <Object[]> result = q.getResultList();
		for(Object[] obj: result){
			if(!mapa.containsKey((Long)obj[0])){
				mapa.put((Long)obj[0], (String)obj[1]);
			}
		}
		
		return mapa;
	}
	
	/**
	 * Responsável por recuperar o {@link CorreioEletronico} de uma pessoa de forma projetada
	 * tendo do id da pessoa como parâmetro
	 * 
	 * @param idPessoa
	 * @return
	 */
	public CorreioEletronico findProjetadoByPessoa(long idPessoa){
		return findGeralProjetado(idPessoa, TipoFinalidadeEndereco.CONTATO, null, null);
	}
	
	/**
	 * Retorna o {@link CorreioEletronico} principal de uma pessoa com a finalidade informada
	 * @param idPessoa
	 * @param idTipoFinalidade
	 * @return
	 */
	public CorreioEletronico findReferenciaPrograma(long idPessoa, String dsCorreioEletronico){
		return findGeralProjetado(idPessoa, TipoFinalidadeEndereco.REFERENCIA_PROGRAMA, null, dsCorreioEletronico);
	}
	
	/**
	 * Responsável por recuperar o {@link CorreioEletronico} de uma pessoa de forma projetada
	 * @param idPessoa
	 * @param idTipoFinalidadeEndereco
	 * @return
	 */
	public CorreioEletronico findProjetadoByPessoa(long idPessoa, long idTipoFinalidadeEndereco){
		return findGeralProjetado(idPessoa, idTipoFinalidadeEndereco, null, null);
	}
	
	/**
	 * 
	 * @param idPessoa
	 * @param idTipoFinalidadeEndereco
	 * @param inPrincipalFinalidade
	 * @param dsCorreioEletronico
	 * @return
	 */
	public CorreioEletronico findGeralProjetado(long idPessoa, long idTipoFinalidadeEndereco, Boolean inPrincipalFinalidade, String dsCorreioEletronico){
		String sql = 	" SELECT email.id_correio_eletronico, email.ds_correio_eletronico, " +
						" email.id_pessoa, email.id_finalidade_endereco, email.in_principal_finalidade, " +
						" email.ds_usuario_ultima_alteracao, email.dh_ultima_alteracao " +
						
						" FROM corporativo.correio_eletronico email " +
						" WHERE email.id_pessoa = :idPessoa ";
		
		if(idTipoFinalidadeEndereco > 0){
			sql+=" AND email.id_finalidade_endereco = :idfinalidade ";
		}
		if(inPrincipalFinalidade != null){
			sql += " AND email.in_principal_finalidade = :inPrincipalFinalidade ";
		}
		if(isNotEmpty(dsCorreioEletronico)){
			sql += " AND UPPER(email.ds_correio_eletronico) = UPPER(:dsCorreioEletronico) ";
		}
		
		sql+=" ORDER BY email.in_principal_finalidade DESC, email.dh_ultima_alteracao DESC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setMaxResults(1);
		
		q.setParameter("idPessoa", idPessoa);
		
		if(idTipoFinalidadeEndereco > 0){
			q.setParameter("idfinalidade", idTipoFinalidadeEndereco);
		}
		if(inPrincipalFinalidade != null){
			q.setParameter("inPrincipalFinalidade", inPrincipalFinalidade ? "S" : "N");
		}
		if(isNotEmpty(dsCorreioEletronico)){
			q.setParameter("dsCorreioEletronico", dsCorreioEletronico.trim());
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			CorreioEletronico email = new CorreioEletronico();
			email.setFinalidadeEndereco(new TipoFinalidadeEndereco());
			email.setPessoa(new PessoaFisica());
			
			email.setId(((BigDecimal)obj[i++]).longValue());
			email.setDsCorreioEletronico(((String)obj[i++]).trim().toUpperCase());
			email.getPessoa().setId(((BigDecimal)obj[i++]).longValue());
			email.getFinalidadeEndereco().setId(((BigDecimal)obj[i++]).longValue());
			email.setInPrincipalFinalidade((Character)obj[i++]);
			email.setDsUsuarioUltimaAlteracao((String)obj[i++]);
			email.setDhUltimaAlteracao((Date)obj[i++]);
			
			return email;
		}
		
		return null;
	}
	
	/**
	 * Responsável por recuperar o {@link CorreioEletronico} de uma pessoa
	 * pela finalidade
	 * 
	 * @param idPessoa
	 * @return
	 */
	public CorreioEletronico findProjetadoByPessoaFinalidade(long idPessoa, Long idTipoFinalidadeEndereco){
		return findGeralProjetado(idPessoa, idTipoFinalidadeEndereco, true, null);
	}
	
	/**
	 * Retorna um map com os {@link CorreioEletronico} das pessoas
	 * 
	 * @param idsPessoa
	 * @return
	 */
	public Map<Long, String> findByPessoa(Collection<Long> idsPessoa){
		try {
			String sql = "SELECT email.id_pessoa, COALESCE(email.ds_correio_eletronico, ''), email.in_principal_finalidade " +
					"FROM corporativo.correio_eletronico email " +
					"WHERE   " + SQLUtil.gerarStringIn("email.id_pessoa",idsPessoa) +
					"ORDER BY email.in_principal_finalidade, email.dh_ultima_alteracao ASC";
			
			Query q = getEntityManager().createNativeQuery(sql);
			
			@SuppressWarnings("unchecked")
			List<Object> lista = q.getResultList();
			
			Map<Long, String> mapa = new HashMap<Long, String>();
			
			for (int i = 0; i < lista.size(); i++) {
				
				Object[] obj = (Object[]) lista.get(i);
				int j = 0;				
				
				long idPessoa = ((BigDecimal)obj[j++]).longValue();
				String email = (String)obj[j++];
				Character emailPrincipal = (Character)obj[j++];
				
				if(!mapa.containsKey(idPessoa)) {
					mapa.put(idPessoa, email);
				} else {
					if(emailPrincipal != null && emailPrincipal.equals('S')) {
						mapa.put(idPessoa, email);
					}
				}
			}

			return mapa;
		} catch (NoResultException e) {
			return null;
		}
	}

	/**
	 * Responsável por verificar se existe {@link CorreioEletronico} como principal 
	 * das pessoas e/ou instituições informados
	 * 
	 * @param idsProgramaIes
	 * @return
	 * @throws DAOException
	 */
	public Map<Pessoa, CorreioEletronico> findPrincipalByPessoa(Collection<Long> idsPessoa) {
		
		String hql = " SELECT ce " +
					 
					 " FROM CorreioEletronico ce " +
					 
					 " WHERE ce.inPrincipalFinalidade = :principal " +
					 " AND " + SQLUtil.gerarStringIn("ce.pessoa.id",idsPessoa);
		
		hql += " ORDER BY ce.dhUltimaAlteracao DESC ";
	
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("principal", EPrincipalFinalidade.SIM.getCodigo());
		
		Map<Pessoa, CorreioEletronico> mapa = new HashMap<Pessoa, CorreioEletronico>();
		
		@SuppressWarnings("unchecked")
		List <CorreioEletronico> result = q.getResultList();
		for(CorreioEletronico obj: result){
			mapa.put(obj.getPessoa(), obj);
		}
		
		return mapa;
	}
	
}
