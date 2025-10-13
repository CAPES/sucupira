package br.gov.capes.sucupira.gestaoppg.dao;

import java.util.Collection;
import java.util.Date;

import javax.inject.Inject;
import javax.persistence.EntityManager;

import org.hibernate.Session;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.UsuarioMBean;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.ClientelaDetalhePeriodo;
import br.gov.capes.sucupira.gestaoppg.dominio.ClientelaPrograma;

/**
 * DAO customizado para salvar dados da clientela
 * @author Jusabe Samuel
 */
public class ClientelaDetalhePeriodoSaverDao {

	@Inject
	private EntityManager entityManager;
	
	@Inject
	private UsuarioMBean infoUsuario;
	
	/**
	 * Executa o procedimento de salvamento de uma clientela
	 * @param clientela
	 * @throws NegocioException
	 */
	public void saveClientelaDetalhePeriodo(ClientelaDetalhePeriodo clientela) throws NegocioException{
		
		save(clientela);
		
		saveListaClientelaPrograma(clientela, clientela.getClientelaPrograma());
		
	}
	
	/**
	 * Salva os programas presentes na clientela
	 * @param clientela
	 * @param listaClientelaPrograma
	 */
	private void saveListaClientelaPrograma(ClientelaDetalhePeriodo clientela, Collection<ClientelaPrograma> listaClientelaPrograma){
		
		removeClientelaProgramaNotInLista(clientela, listaClientelaPrograma);
		
		for(ClientelaPrograma clientelaPrograma : listaClientelaPrograma){
			if(clientelaPrograma.getId() == 0){
				clientelaPrograma.setClientela(clientela);
				clientelaPrograma.setCalendario(clientela.getCalendario());
				save(clientelaPrograma);
			}
		}
	}

	/**
	 * Remove as {@link ClientelaPrograma} que não estão presentes na lista atual
	 * @param clientela
	 * @param listaClientelaPrograma
	 */
	private void removeClientelaProgramaNotInLista(ClientelaDetalhePeriodo clientela, Collection<ClientelaPrograma> listaClientelaPrograma) {
		String hql = " DELETE FROM " + 
					 ClientelaPrograma.class.getSimpleName() +  
					 " WHERE " + "clientela.id" + " = :idClientela " +
					 " AND NOT " + SQLUtil.gerarStringInPersistDB("id", listaClientelaPrograma);
		
		org.hibernate.Query q = getSession().createQuery(hql);
		q.setParameter("idClientela", clientela.getId());
		
		q.executeUpdate();
	}

	private Session getSession(){
		return (Session)entityManager.getDelegate();
	}
	
	private void save(PersistDBLog obj)  {
		setaInfoUsuario(obj);
		if(obj.getId() == 0){
			getSession().save(obj);
		}else{
			getSession().update(obj);
		}
	}
	
	private void setaInfoUsuario(PersistDBLog obj) {
		obj.setDsUsuarioUltimaAlteracao(infoUsuario.getUsuario().getLogin());
		obj.setDhUltimaAlteracao(new Date());
	}
}
