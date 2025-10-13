package br.gov.capes.sucupira.gestaoppg.negocio;

import java.util.Date;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador que realiza as operações de persistência relativas ao evento
 * 
 * @author Jusabe Samuel
 *
 */
@Stateless
public class ProcessadorEvento extends ProcessadorSucupira {
	
	public void salvarEvento(Evento ev) throws DAOException{
		save(ev);
	}

	public void alterarEvento(Evento ev) throws DAOException{
		update(ev);
	}

	public void removerEvento(Evento ev) throws DAOException{
		ev.setDataFim(new Date());
		
		update(ev);
	}
}
