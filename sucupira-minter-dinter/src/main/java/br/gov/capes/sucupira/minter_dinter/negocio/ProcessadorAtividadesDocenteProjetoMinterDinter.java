package br.gov.capes.sucupira.minter_dinter.negocio;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.sucupira.minter_dinter.dominio.DocenteMinterDinter;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador usado nas operações das atividades dos docentes do projeto minter/dinter
 * @author Rafael Amorim
 *
 */
@Stateless
public class ProcessadorAtividadesDocenteProjetoMinterDinter extends ProcessadorSucupira {

	public void cadastrar(DocenteMinterDinter docente) throws DAOException{
		
		
		
	}
	
}
