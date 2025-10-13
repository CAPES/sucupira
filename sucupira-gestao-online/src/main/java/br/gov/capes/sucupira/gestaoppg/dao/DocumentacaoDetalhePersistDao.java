package br.gov.capes.sucupira.gestaoppg.dao;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.arq.exceptions.DAOException;

public class DocumentacaoDetalhePersistDao extends GenericDao {

	@Override
	public void save(PersistDB obj) throws DAOException {
		setaInfoUsuario(obj);
		getSession().saveOrUpdate(obj);
	}
	
	@Override
	public void update(PersistDB obj) throws DAOException {
		setaInfoUsuario(obj);
		getSession().merge(obj);
	}
	
	public void finalizarProcesso(){
		getSession().flush();
		getSession().clear();
	}
	
	public void clear(){
		getSession().clear();
	}
}
