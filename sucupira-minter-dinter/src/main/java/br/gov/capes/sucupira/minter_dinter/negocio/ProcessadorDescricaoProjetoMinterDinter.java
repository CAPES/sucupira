package br.gov.capes.sucupira.minter_dinter.negocio;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador usado nas operações das informações da descrição do projeto minter/dinter
 * @author Rafael Amorim
 *
 */
@Stateless
public class ProcessadorDescricaoProjetoMinterDinter extends ProcessadorSucupira {
	
	public void cadastrar(PropostaMinterDinter projeto) throws DAOException{

		String[] campos = {"tx_justificativa", "tx_relevancia", "tx_impacto_projeto", "tx_oferta"};
		Object[] valores = {projeto.getJustificativaProjeto(), projeto.getRelevancia(), projeto.getImpacto(), projeto.getOferta()};
		
		getGenericDao().updateFields(PropostaMinterDinter.class, projeto.getId(), campos, valores);
		
	}

}
