package br.gov.capes.sucupirabase.mensagem.jsf;

import javax.faces.event.ActionEvent;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;

public interface ControladorMensagemMBean {
	
	public String cadastrar() throws Exception;
	public void consultar(ActionEvent e) throws DAOException, ConfiguracaoAmbienteException;
	public String cancelar();

}