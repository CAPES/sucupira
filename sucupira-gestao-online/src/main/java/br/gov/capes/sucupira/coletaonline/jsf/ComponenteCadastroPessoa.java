package br.gov.capes.sucupira.coletaonline.jsf;

import javax.faces.event.AjaxBehaviorEvent;

import br.gov.capes.arq.exceptions.DAOException;

public interface ComponenteCadastroPessoa {

	public void atualizarValoresPessoa(AjaxBehaviorEvent e ) throws DAOException;
	
}
