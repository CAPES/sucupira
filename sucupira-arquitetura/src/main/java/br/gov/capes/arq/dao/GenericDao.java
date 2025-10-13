package br.gov.capes.arq.dao;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Clob;
import java.sql.SQLException;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.Query;

import org.hibernate.Session;

import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.arq.dominio.PersistDBColeta;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ContentNotFoundException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.UsuarioMBean;
import br.gov.capes.arq.negocio.AcessoPermitido;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Classe responsável por concentrar todos comportamentos comuns as entidades que farão 
 * acesso aos dados
 * 
 * @author Mário Melo
 *
 */
@Named("genericDao")
public class GenericDao implements Serializable{
	
	private static final long serialVersionUID = 1L;
	
	/** Responsável por realizar as ações de persistência */
	@Inject
	private EntityManager entityManager;
	
	/** Responsável pelas as ações de operação de usuário */
	@Inject
	private UsuarioMBean infoUsuario;
	
	/**
	 * Retorno todos os dados de uma determinada classe
	 * 
	 * @param classe
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public <T extends PersistDB> List<T> getAll(Class<T> classe) {
		return getEntityManager().createQuery("from "+classe.getSimpleName()).getResultList();
	}
	
	/**
	 * Retorno todos elementos ativos de uma determinada entidade
	 * 
	 * @param classe
	 * @return
	 */	
	@SuppressWarnings("unchecked")
	public <T extends PersistDB> List<T> getAllAtivos(Class<T> classe) {
		return getEntityManager().createQuery("from "+classe.getSimpleName()+" where ativo = 1").getResultList();
	}
	
	/**
	 * Retorno todos os dados de uma determinada classe
	 * 
	 * @param classe
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public <T extends PersistDB> List<T> getAll(String entidade) {
		return getEntityManager().createQuery("from "+entidade).getResultList();
	}
	
	/**
	 * Método que seta as informações referentes ao login do usuário que alterou
	 * o registro, e também a data da alteração/cadastro
	 * 
	 * @param obj
	 */
	protected void setaInfoUsuario(PersistDB obj){
		if(infoUsuario.getUsuario() != null && (obj instanceof PersistDBLog || obj instanceof PersistDBColeta)){
				((PersistDBLog)obj).setDsUsuarioUltimaAlteracao(infoUsuario.getUsuario().getLogin());
				((PersistDBLog)obj).setDhUltimaAlteracao(new Date());
		
		}else if(obj instanceof PersistDBLog){
			((PersistDBLog)obj).setDsUsuarioUltimaAlteracao("webserviceUser");
			((PersistDBLog)obj).setDhUltimaAlteracao(new Date());
		
		}else if(obj instanceof PersistDBColeta){
			((PersistDBLog)obj).setDsUsuarioUltimaAlteracao("SUCUPIRA_ENVIO");
			((PersistDBLog)obj).setDhUltimaAlteracao(new Date());
		}
	}
	
	/**
	 * Método que salva uma entidade
	 * 
	 * @param obj
	 */
	@TransactionAttribute(TransactionAttributeType.MANDATORY)
	@AcessoPermitido
	public void save(PersistDB obj) throws DAOException{
		if(obj.getId() == 0){
			persist(obj);
		}else{
			update(obj);
		}
	}
	
	/**
	 * Método que salva uma entidade
	 * 
	 * @param obj
	 */
	@TransactionAttribute(TransactionAttributeType.MANDATORY)
	@AcessoPermitido
	public void saveOrUpdate(PersistDB obj) throws DAOException{
		if(obj.getId() == 0){
			persist(obj);
		}else{
			updateMerge(obj);
		}
	}
	
	/**
	 * Responsável por cadastrar/atualizar uma lista de objetos em lote.
	 * 
	 * @param lista
	 * @throws DAOException 
	 */
	@TransactionAttribute(TransactionAttributeType.MANDATORY)
	@AcessoPermitido
	public <T extends PersistDB> void save(Collection<T> lista) throws DAOException{
		try{
			for(T obj : lista){
				if(obj != null){
					setaInfoUsuario(obj);
					
					if(obj.getId() == 0)
						getSession().save(obj);
					else
						getSession().update(obj);
				}
			}
			
			getSession().flush();
		} catch(Exception e){
			throw new DAOException(e);
		}
	}
	
	@TransactionAttribute(TransactionAttributeType.MANDATORY)
	@AcessoPermitido
	public void persist(PersistDB obj) throws DAOException{
		setaInfoUsuario(obj);
		persistir(obj);
	}
	
	@TransactionAttribute(TransactionAttributeType.MANDATORY)
	@AcessoPermitido
	public void persist(PersistDBLog obj,String usuario,Date dataAlteracao) throws DAOException{
		obj.setDsUsuarioUltimaAlteracao(usuario);
		obj.setDhUltimaAlteracao(dataAlteracao);
		persistir(obj);
	}
	
	private void persistir(PersistDB obj) throws DAOException{
		try{
			getSession().save(obj);
			getSession().flush();
		}catch(Exception e){
			throw new DAOException(e);
		}
	}
	
	/**
	 * Método responsável por remover uma entidade
	 * 
	 * @param obj
	 */
	@TransactionAttribute(TransactionAttributeType.MANDATORY)
	@AcessoPermitido
	public void remove(PersistDB obj) throws DAOException{
		try{
			if(obj.getId() == 0)
				throw new ArqException("Não é possível realizar a remoção do registro, pois o mesmo possuí id = 0 ");
			remove(obj, obj.getId());
		}catch(Exception e){
			e.printStackTrace();
			throw new DAOException(e);
		}
	}
	
	/**
	 * Método responsável por remover uma entidade
	 * 
	 * @param obj
	 */
	@TransactionAttribute(TransactionAttributeType.MANDATORY)
	@AcessoPermitido
	public <T extends PersistDB> void remove(Collection<T> listaObj) throws DAOException{
		try{
			PersistDB obj = listaObj.iterator().next();
			org.hibernate.Query q = getSession().createQuery( " DELETE  " + obj.getClass().getSimpleName() +  " WHERE " + SQLUtil.gerarStringInPersistDB("id", listaObj));
			q.executeUpdate();
		}catch(Exception e){
			throw new DAOException(e);
		}
	}
	
	/**
	 * Método que atualiza dados de uma entidade
	 * 
	 * @param obj
	 */
	@AcessoPermitido
	@TransactionAttribute(TransactionAttributeType.MANDATORY)
	public void update(PersistDB obj) throws DAOException{
		setaInfoUsuario(obj);
		try{
			
			if(obj.getId() == 0)
				throw new ArqException("Não é possível realizar a atualização do registro, pois o mesmo possuí id = 0 ");
			getSession().update(obj);
			getSession().flush();
		}catch(Exception e){
			throw new DAOException(e);
		}
	}
	
	/**
	 * Método que atualiza dados de uma entidade matando a instancia de um objeto caso exista duas instancias
	 * 
	 * @param obj
	 */
	@AcessoPermitido
	@TransactionAttribute(TransactionAttributeType.MANDATORY)
	public void updateMerge(PersistDB obj) throws DAOException{
		setaInfoUsuario(obj);
		try{
			
			if(obj.getId() == 0)
				throw new ArqException("Não é possível realizar a atualização do registro, pois o mesmo possuí id = 0 ");
			getSession().merge(obj);
			getSession().flush();
		}catch(Exception e){
			throw new DAOException(e);
		}
	}
	
	/**
	 * Método que atualiza um campo de uma entidade
	 * 
	 * @param obj
	 */
	@AcessoPermitido
	@TransactionAttribute(TransactionAttributeType.MANDATORY)
	public <T> void updateField(Class<T> classe, long id, String campo, Object valor) throws DAOException{
		
		try{
			org.hibernate.Query q = getSession().createQuery("UPDATE "+classe.getSimpleName()+" SET "+ campo +" = :campo WHERE id = :id ");		
			q.setParameter("campo", valor);
			q.setParameter("id", id);
			
			q.executeUpdate();
			
		}catch(Exception e){
			throw new DAOException(e);
		}
	}
	
	@AcessoPermitido
	@TransactionAttribute(TransactionAttributeType.MANDATORY)
	public <T> void updateField(Class<T> classe, Collection<Long> ids, String campo, Object valor) throws DAOException{
		try{
			String s = new String();
			
			if(!isEmpty(ids))
				s += "UPDATE " + classe.getSimpleName() + " SET " + campo + " = :campo WHERE " + SQLUtil.gerarStringIn("id", ids);
			
			org.hibernate.Query q = getSession().createQuery(s);
			q.setParameter("campo", valor);
			
			q.executeUpdate();
		}catch(Exception e){
			throw new DAOException(e);
		}
	}
	
	/**
	 * Método que realiza o update em um ou mais campos de uma entidade
	 * 
	 * @param classe
	 * @param id
	 * @param campos
	 * @param valores
	 * @throws DAOException
	 */
	@AcessoPermitido
	@TransactionAttribute(TransactionAttributeType.MANDATORY)
	public <T> void updateFields(Class<T> classe, long id, String[] campos, Object[] valores) throws DAOException{
		
		try{
			String query = "UPDATE "+classe.getSimpleName()+" SET ";

			for ( int i = 0; i < campos.length; i++ ) {
				query += " " + campos[i] + " = :campo" + i + " " ;
				if(i<(campos.length - 1))
					query+=" , ";
			}
			
			query += " WHERE id = :id ";
			
			org.hibernate.Query q = getSession().createQuery(query);
			
			for ( int i = 0; i < valores.length; i++ ) {
				q.setParameter("campo"+i, valores[i]);
			}
			
			q.setParameter("id", id);
			q.executeUpdate();
			
		}catch(Exception e){
			throw new DAOException(e);
		}
	}
	
	/**
	 * Método que realiza o update em um ou mais campos de uma entidade
	 * 
	 * @param classe
	 * @param camposSet
	 * @param valoresSet
	 * @param camposWhere
	 * @param valoresWhere
	 * @throws DAOException
	 */
	@AcessoPermitido
	@TransactionAttribute(TransactionAttributeType.MANDATORY)
	public <T> void updateFields(Class<T> classe, String[] camposSet, Object[] valoresSet, String[] camposWhere, Object[] valoresWhere) throws DAOException{
		
		try{
			String query = "UPDATE " + classe.getSimpleName() + " SET ";

			for(int i = 0; i < camposSet.length; i++){
				query += " " + camposSet[i] + " = :campoSet" + i + " ";
				
				if(i<(camposSet.length - 1))
					query+=" , ";
			}
			
			if(ValidatorUtil.isNotEmpty(camposWhere) && ValidatorUtil.isNotEmpty(valoresWhere)){
				query += " WHERE ";
				
				for(int i = 0; i < camposWhere.length; i++){
					query += " " + camposWhere[i] + " = :campoWhere" + i + " ";
					
					if(i<(camposWhere.length - 1))
						query+=" AND ";
				}
			}
			
			org.hibernate.Query q = getSession().createQuery(query);
			
			for(int i = 0; i < valoresSet.length; i++)
				q.setParameter("campoSet"+i, valoresSet[i]);
			
			if(ValidatorUtil.isNotEmpty(camposWhere) && ValidatorUtil.isNotEmpty(valoresWhere))
				for(int i = 0; i < valoresWhere.length; i++)
					q.setParameter("campoWhere"+i, valoresWhere[i]);
			
			q.executeUpdate();
		}catch(Exception e){
			throw new DAOException(e);
		}
	}

	/**
	 * Método que realiza o count em uma entidade com base no campo/valor passado como parâmetro
	 * 
	 * @param classe
	 * @param field
	 * @param value
	 * @return
	 */
	public <T> Long countByField(Class<T> classe, String field, Object value){
		try{
			return (Long) getEntityManager().createQuery("select count(a.id) from "+classe.getSimpleName()+ " a " + 
				" where a."+field+"= :campo").
				setParameter("campo", value).getSingleResult();
		
		}catch(NoResultException nre){
			return null;
		}
	}
	
	/**
	 * Método que realiza o count em uma entidade com base no campo/valor passado como parâmetro
	 * 
	 * @param classe
	 * @param campos
	 * @param valores
	 * @return
	 * @throws DAOException
	 */
	public <T> Long countByFields(Class<T> classe, String[] campos, Object[] valores) throws DAOException{
		
		try{
			String query = "select count(a.id) from "+classe.getSimpleName()+" a where ";

			for ( int i = 0; i < campos.length; i++ ) {
				query += " a." + campos[i] + " = :campo" + i + " " ;
				if(i<(campos.length - 1))
					query+=" and ";
			}
			
			Query q = getEntityManager().createQuery(query);
			
			for ( int i = 0; i < valores.length; i++ ) {
				q.setParameter("campo"+i, valores[i]);
			}
			
			return (Long) q.getSingleResult();
			
		}catch(NoResultException nre){
			return null;
		}catch(Exception e){
			throw new DAOException(e);
		}
	}
	
	
	@SuppressWarnings("unchecked")
	public <T> List<T> findAll(Class<T> classe, String orderBy, String ascDesc){
		return getEntityManager().createQuery(" from "+classe.getSimpleName()+" where 1=1 order by "+orderBy+" "+ascDesc).getResultList();
	}
	
	@SuppressWarnings("unchecked")
	public <T> List<T> findAllNotSit(Class<T> classe, String orderBy, String ascDesc){
		return getEntityManager().createQuery(" from "+classe.getSimpleName()+" where 1=1 and ID_PROP_TP_SITUACAO NOT IN (8,12,13) order by "+orderBy+" "+ascDesc).getResultList();
	}
	
	@SuppressWarnings("unchecked")
	public <T> List<T> findAll(Class<T> classe){
		return getEntityManager().createQuery(" from "+classe.getSimpleName()).getResultList();
	}
	
	@SuppressWarnings("unchecked")
	public <T extends PersistDB> T findByExactField(Class<T> classe, String field, String value) {
		
		List<T> lista = getEntityManager().createQuery(" from "+classe.getSimpleName()+ 
				" where "+field+"= :campo").
				setParameter("campo", value).getResultList();
		
		if(lista.isEmpty())
			return null;
		
		return lista.iterator().next();
	}
	
	/**
	 * Responsável por remover uma entidade
	 * 
	 * @param obj
	 */
	@AcessoPermitido
	@TransactionAttribute(TransactionAttributeType.MANDATORY)
	public void remove(PersistDB obj, long id) throws DAOException{
		try{
			if(id  <= 0)
				throw new ArqException("Não é possível realizar a remoção do registro, pois o mesmo possuí id = 0 ");
			org.hibernate.Query q = getSession().createQuery(" DELETE  " + obj.getClass().getSimpleName() +  " WHERE id = :id");
			q.setParameter("id", id);
			q.executeUpdate();	
		}catch(Exception e){
			throw new DAOException(e);
		}
	}
	
	/**
	 * Responsável por remover uma entidade
	 * 
	 * @param classe
	 * @param field
	 * @param valor
	 * @throws DAOException
	 */
	@AcessoPermitido
	@TransactionAttribute(TransactionAttributeType.MANDATORY)
	public <T, V> void remove(Class<T> classe, String field, V valor) throws DAOException{
		try{
			org.hibernate.Query q = getSession().createQuery("DELETE " + classe.getSimpleName() +  " WHERE " + field + " = :valor");
			q.setParameter("valor", valor);
			q.executeUpdate();	
		}catch(Exception e){
			throw new DAOException(e);
		}
	}
	
	/**
	 * Realiza um delete na tabela informada cujo atributo esteja entre os valores informados.
	 * 
	 * Exemplo de saída: DELETE classe WHERE field IN (valores);
	 * 
	 * @param classe
	 * @param field
	 * @param valores
	 * @throws DAOException
	 */
	@AcessoPermitido
	@TransactionAttribute(TransactionAttributeType.MANDATORY)
	public <T> void remove(Class<T> classe, String field, List<Long> valores) throws DAOException {
		try {
			org.hibernate.Query q = getSession().createQuery("DELETE " + classe.getSimpleName() +  " WHERE " + SQLUtil.gerarStringIn(field, valores));
			q.executeUpdate();
		} catch (Exception e) {
			throw new DAOException(e);
		}
	}
	
	/**
	 * Responsável por remover uma entidade
	 * 
	 * @param classe
	 * @param campos
	 * @param valores
	 * @throws DAOException
	 */
	@AcessoPermitido
	@TransactionAttribute(TransactionAttributeType.MANDATORY)
	public <T> void remove(Class<T> classe, String[] campos, Object[] valores) throws DAOException{
		try{
			String query = "DELETE " + classe.getSimpleName() + " WHERE ";

			for(int i = 0; i < campos.length; i++){
				query += " " + campos[i] + " = :campo" + i + " ";
				
				if(i<(campos.length - 1))
					query+=" AND ";
			}
			
			org.hibernate.Query q = getSession().createQuery(query);
			
			for(int i = 0; i < valores.length; i++)
				q.setParameter("campo"+i, valores[i]);
			
			q.executeUpdate();
		}catch(Exception e){
			throw new DAOException(e);
		}
	}
	
	/**
	 * Atualiza o objeto na sessão do hibernate
	 * 
	 * @param obj
	 */
	public void refresh(PersistDB obj){
		getEntityManager().refresh(obj);
	}
	
	@SuppressWarnings("unchecked")
	public <T extends PersistDB> T findByExactField(Class<T> classe, String field, Long value){
		
		List<T> lista = getEntityManager().createQuery(" from "+classe.getSimpleName()+ 
				" where "+field+"= :campo").
				setParameter("campo", value).getResultList();
		
		if(lista.isEmpty())
			return null;
		
		return lista.iterator().next();
	}
	
	@SuppressWarnings("unchecked")
	public <T extends PersistDB> List<T> findByField(Class<T> classe, String field, Long value) {
		return getEntityManager().createQuery(" from "+classe.getSimpleName()+ 
				" where "+field+"= :campo").
				setParameter("campo", value).getResultList();
	}
	
	@SuppressWarnings("unchecked")
	public <T extends PersistDB> List<T> findByField(Class<T> classe, String field, List<Long> value) {
		return getEntityManager().createQuery(" from "+classe.getSimpleName()+ 
				" where "+SQLUtil.gerarStringIn(field, value)).getResultList();
	}
	
	@SuppressWarnings("unchecked")
	public <T extends PersistDB> List<T> findByField(Class<T> classe, String field, String value) {
		return getEntityManager().createQuery(" from "+classe.getSimpleName()+ 
				" where "+field+"= :campo").
				setParameter("campo", value).getResultList();
	}
	
	/**
	 * Método que realiza uma consulta em uma entidade com base em um ou mais
	 * campo/valor passados como parâmetro
	 * 
	 * @param classe
	 * @param campos
	 * @param valores
	 * @return
	 * @throws DAOException
	 */
	@SuppressWarnings("unchecked")
	public <T extends PersistDB> List<T> findByFields(Class<T> classe, String[] campos, Object[] valores){
		
		String query = " from "+classe.getSimpleName()+" where ";

		for ( int i = 0; i < campos.length; i++ ) {
			query += " " + campos[i] + " = :campo" + i + " " ;
			if(i<(campos.length - 1))
				query+=" and ";
		}
		
		Query q = getEntityManager().createQuery(query);
		
		for ( int i = 0; i < valores.length; i++ ) {
			q.setParameter("campo"+i, valores[i]);
		}
		
		return q.getResultList();
			
	}
	
	@SuppressWarnings("unchecked")
	public <T extends PersistDB> List<T> findByField(Class<T> classe, String field, String value,String orderBy, String ascDesc) {
		return getEntityManager().createQuery(" from "+classe.getSimpleName()+ 
				" where "+field+"=:campo order by "+orderBy+" "+ascDesc).
				setParameter(1, value).getResultList();
	}
	
	@SuppressWarnings("unchecked")
	public <T extends PersistDB> List<T> findByField(Class<T> classe, String field, long value, String orderBy, String ascDesc) {
		return getEntityManager().createQuery(" from " + classe.getSimpleName() + 
				" where " + field + " = :campo order by " + orderBy + " " + ascDesc).
				setParameter("campo", value).getResultList();
	}
	
	@SuppressWarnings("unchecked")
	public <T extends PersistDB> List<T> findByField(Class<T> classe, String field, boolean value, String orderBy, String ascDesc) {
		return getEntityManager().createQuery(" from " + classe.getSimpleName() + 
				" where " + field + " = :campo order by " + orderBy + " " + ascDesc).
				setParameter("campo", value).getResultList();
	}
	
	@SuppressWarnings("unchecked")
	public <T extends PersistDB> T findUniqueByField(Class<T> classe, String field, String value) {
		return (T) getEntityManager().createQuery(" from "+classe.getSimpleName()+ 
				" where "+field+"=:campo").
				setParameter("campo", value).getSingleResult();
	}
	
	@SuppressWarnings("unchecked")
	public <T extends PersistDB> T findUniqueByField(Class<T> classe, String field, Long value) {
		try{
			return (T) getEntityManager().createQuery(" from "+classe.getSimpleName()+ 
					" where "+field+"=:campo").
					setParameter("campo", value).getSingleResult();
		}catch(NoResultException e){
			return null;
		}
		
	}
	
	@SuppressWarnings("unchecked")
	public <T extends PersistDB> T findByPrimaryKey(T obj) {
		return (T)findByPrimaryKey(obj.getClass(), obj.getId());
	}
	
	@SuppressWarnings("unchecked")
	public <T extends PersistDB> T findByPrimaryKey(Class<T> classe, long id) {
		return (T)getSession().get(classe, id);
	}
	
	/**
	 * Verifica a existencia de uma entidade pelo o seu ID
	 */
	public <T extends PersistDB> void checkExitencia(Class<T> classe, long id) throws ContentNotFoundException{
		try{
			Query q = getEntityManager().createQuery(" SELECT id FROM " + classe.getSimpleName() + " WHERE id = :id ");
			q.setParameter("id", id);
			
			Object retorno = q.getSingleResult();
			if(retorno == null)
				throw new ContentNotFoundException("Tentativa de busca pelo ID "+id+" na entidade "+classe.getSimpleName()+". Content not found!!!");
			
		}catch(NoResultException e){
			throw new ContentNotFoundException("Tentativa de busca pelo ID "+id+" na entidade "+classe.getSimpleName()+". Content not found!!!");
		}
	}
	
	public boolean isBancoDisponivel(){
		try {
			getEntityManager().createNativeQuery("SELECT 1 FROM DUAL").getSingleResult();
			return true;
		} catch (Exception e){
			e.printStackTrace();
			return false;
		}
	}
	
	@AcessoPermitido
	public long getNextSeq(String schema, String seq) {
		if(!existSeq(schema,seq)){
			createSeq(schema,seq);
		}
		
		Query q = getEntityManager().createNativeQuery("select "+schema+"."+seq+".nextval from dual");
				
		return ((BigDecimal)q.getSingleResult()).longValue();
	}
	
	private void createSeq(String schema, String seq) {
		
		org.hibernate.Query q = getSession().createSQLQuery("CREATE SEQUENCE "+schema+"."+seq +" "+
				"START WITH     1 " +
				"INCREMENT BY   1  " +
				"NOCACHE " +
				"NOCYCLE");
		
		q.executeUpdate();
	}

	private boolean existSeq(String schema, String seq) {
		try{
			Query q = getEntityManager().createNativeQuery("SELECT sequence_name as sequence_exists FROM all_sequences " +
					"WHERE sequence_owner = ? AND sequence_name = ?");
			q.setParameter(1,schema.toUpperCase());
			q.setParameter(2,seq.toUpperCase());
			
			q.getSingleResult();
			
			return true;
		}catch(NoResultException e){
			return false;
		}
	}
	
	public void clearSession(){
		getEntityManager().clear();
	}
	
	public void detach(PersistDB obj){
		if (obj != null) {
			getEntityManager().detach(obj);
		}
	}
	
	protected EntityManager getEntityManager() {
		return entityManager;
	}
	
	protected Session getSession(){
		return (Session)entityManager.getDelegate();
	}
	
	public UsuarioMBean getInfoUsuario() {
		return infoUsuario;
	}

	public static boolean isEmpty(Object obj){
		return ValidatorUtil.isEmpty(obj);
	}
	
	public static boolean isNotEmpty(Object obj){
		return !ValidatorUtil.isEmpty(obj);
	}
	
	public String parseString(Object obj){
		if(obj == null)
			return null;
		
		if(obj instanceof String){
			return (String)obj;
		}else if(obj instanceof Character){
			return ((Character)obj).toString();
		}else if(obj instanceof Clob){
			Clob clob = (Clob) obj;
			try {
				return clob.getSubString(1, new Long(clob.length()).intValue() );
			} catch (SQLException e) {
				return null;
			}
		}
		
		return obj.toString();
	}
	
	public Character parseCharacter(Object obj){
		if(obj == null){
			return null;
		}
		
		if(obj instanceof String){
			return ((String)obj).charAt(0);
		}else if(obj instanceof Character){
			return (Character)obj;
		}
		
		return new Character(' ');
	}
	
	public Long parseLong(Object obj){
		if(obj != null){
			if(obj instanceof BigDecimal)
				return ((BigDecimal)obj).longValue();
			else
				return (Long)obj;
		}
		
		return new Long(0);
	}
	
	public Short parseShort(Object obj){
		if(obj != null){
			if(obj instanceof BigDecimal)
				return ((BigDecimal)obj).shortValue();
			else
				return (Short)obj;
		}
		
		return (short)0;
	}
	
	public Double parseDouble(Object obj){
		if(obj != null){
			if(obj instanceof BigDecimal)
				return ((BigDecimal)obj).doubleValue();
			else
				return (Double)obj;
		}
		
		return new Double(0);
	}
	
	public Integer parseInteger(Object obj){
		if(obj != null){
			if(obj instanceof BigDecimal)
				return ((BigDecimal)obj).intValue();
			else if(obj instanceof Long)
				return ((Long)obj).intValue();
			else
				return (Integer)obj;
		}
		
		return new Integer(0);
	}
	
	public Date parseDate(Object obj){
		return obj != null ? ((Date)obj) : null;
	}
	
	public Boolean parseBoolean(Object obj){
		if(obj != null){
			if(obj instanceof Number)
				return obj.toString().equals("1") ? true : false;
			else
				return (Boolean)obj;
		}
		
		return false;
	}
	
	public Session getSessionPublic() {
	    return entityManager.unwrap(Session.class);
	}
	
}