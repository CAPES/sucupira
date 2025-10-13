package br.gov.capes.arq.jsf;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.GregorianCalendar;
import java.util.List;

import javax.faces.model.DataModel;
import javax.faces.model.SelectItem;

import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ReflectionUtil;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Este MBean possuí o comportamento comum a todos os controladores do sistema.  
 * Implementa o padrão Layer Supertype 
 * 
 * @author Mário Melo
 *
 * @param <T>
 */
public abstract class AbstractCadastroMBean<T> extends AbstractMBean{
	
	private static final long serialVersionUID = 1L;
	
	protected T obj;
	
	protected T objView;
	
	protected DataModel<T> model;
	
	protected ListaMensagens erros;
	
	public T getObj() {
		return obj;
	}

	public void setObj(T obj) {
		this.obj = obj;
	}

	public DataModel<T> getModel() {
		return model;
	}

	public void setModel(DataModel<T> model) {
		this.model = model;
	}
	
	/**
	 * Retorna um combo com projeção dos dados
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getAllCombo() throws Exception {
		
		List<?> retorno = getGenericDao().findAll(getObj().getClass(), getLabelCombo(), "asc");

		ArrayList<SelectItem> combo = new ArrayList<SelectItem>();
		for (Object name : retorno) {
			combo.add(new SelectItem(ReflectionUtil.getProperty(name, getIdCombo()), (String) ReflectionUtil.getProperty(name, getLabelCombo())));
		}
		return combo;

	}
	
	/**
	 * Retorna um combo com projeção dos dados
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getAllCombo(Class<? extends PersistDB> classe , String value, String label){
		
		Collection<?> retorno = getGenericDao().findAll(classe, label, "asc");

		ArrayList<SelectItem> combo = new ArrayList<SelectItem>();
		for (Object name : retorno) {
			combo.add(new SelectItem(ReflectionUtil.getProperty(name,value), (String) ReflectionUtil.getProperty(name, label)));
		}
		return combo;

	}
	
	public List<? extends PersistDB> getAll(Class<? extends PersistDB> classe) throws DAOException{
		
		List<? extends PersistDB> findAll = getGenericDao().findAll(classe,"id","asc");
		
		if(ValidatorUtil.isNotEmpty(findAll))
			return findAll;
		else return new ArrayList<PersistDB>();
		
	}
	
	/**
	 * Verifica se é uma operação de alteração.
	 * 
	 * @return
	 */
	public boolean isAlterar(){
		
		PersistDB objPersit = (PersistDB) obj;
		
		if(objPersit == null || objPersit.getId() <= 0)
			return false;
		else
			return true;
	}
	
	/**
	 * Retorna a descrição da operação do caso de uso: Cadastrar ou Listar/Alterar.
	 * 
	 * @return
	 */
	public String getDescricaoOperacao(){
		if(isAlterar())
			return"Alterar";
		else
			return "Cadastrar";
	}
	
	protected Integer getAnoAtual(){
		Calendar cal = GregorianCalendar.getInstance();  
		return cal.get(Calendar.YEAR);		
	}
	
	public ListaMensagens getErros() {
		return erros;
	}

	public void setErros(ListaMensagens erros) {
		this.erros = erros;
	}

	public T getObjView() {
		return objView;
	}

	public void setObjView(T objView) {
		this.objView = objView;
	}

}