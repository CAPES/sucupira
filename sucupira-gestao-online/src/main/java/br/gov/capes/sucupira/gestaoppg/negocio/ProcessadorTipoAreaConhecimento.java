package br.gov.capes.sucupira.gestaoppg.negocio;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.corporativo.dominio.TipoAreaConhecimento;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador que realiza as operações de persistência relativas ao tipo de área de conhecimento
 * 
 * @author Jusabe Samuel
 *
 */
@Stateless
public class ProcessadorTipoAreaConhecimento extends ProcessadorSucupira{
	
	public void salvarTipoAreaConhecimento (TipoAreaConhecimento tipo) throws DAOException{
		save(tipo);
	}
	
	public void alterarTipoAreaConhecimento (TipoAreaConhecimento tipo) throws DAOException{
		update(tipo);
	}
	
	public void removerTipoAreaConhecimento (TipoAreaConhecimento tipo) throws DAOException{
		remove(tipo);
	}
}
