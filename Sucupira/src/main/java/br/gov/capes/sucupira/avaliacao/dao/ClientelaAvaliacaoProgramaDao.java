package br.gov.capes.sucupira.avaliacao.dao;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.arq.exceptions.DAOException;

public class ClientelaAvaliacaoProgramaDao extends GenericDao {

	private int contadorOperacoes = 0;
	private final int MAX_REGISTROS_BATCH = 100;
	
	@Override
	public void save(PersistDB obj) throws DAOException {
		setaInfoUsuario(obj);
		getSession().persist(obj);
	}
	
	@Override
	public void update(PersistDB obj) throws DAOException {
		setaInfoUsuario(obj);
		getSession().merge(obj);
	}
	
	@Override
	public <T> void updateField(Class<T> classe, long id, String campo,Object valor) throws DAOException {
		super.updateField(classe, id, campo, valor);
	}
	
	@Override
	public void remove(PersistDB obj) throws DAOException {
		super.remove(obj);
	}
	
	private void verificaDescarregaDados(){
		if(contadorOperacoes > 0 && contadorOperacoes % MAX_REGISTROS_BATCH == 0){
			getSession().flush();
			getSession().clear();
		}
		
		contadorOperacoes++;
	}
	
	public void finalizarProcesso(){
		getSession().flush();
		getSession().clear();
	}
	
	public void clear(){
		getSession().clear();
	}
}
