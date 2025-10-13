package br.gov.capes.sucupira.minter_dinter.negocio;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador usado nas operações do cronograma do projeto minter/dinter
 * @author Rafael Amorim
 *
 */
@Stateless
public class ProcessadorCronogramaProjetoMinterDinter extends ProcessadorSucupira {
	
	public void cadastrar(PropostaMinterDinter projeto) throws DAOException{
		
		getGenericDao().updateField(PropostaMinterDinter.class, projeto.getId(), "cronograma", projeto.getCronograma());
		
	}

}
