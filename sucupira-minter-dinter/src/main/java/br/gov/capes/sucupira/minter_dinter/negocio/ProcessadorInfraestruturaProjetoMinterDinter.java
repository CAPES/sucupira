package br.gov.capes.sucupira.minter_dinter.negocio;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.sucupira.minter_dinter.dominio.InfraestruturaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador usado nas operações da infraestrutura do projeto minter/dinter
 * @author Rafael Amorim
 *
 */
@Stateless
public class ProcessadorInfraestruturaProjetoMinterDinter extends ProcessadorSucupira {
	
	public void cadastrar(PropostaMinterDinter projeto, InfraestruturaMinterDinter obj) throws DAOException{
		
		save(obj);
		
		String[] campos = {"infraestrutura", "dh_ultima_alteracao", "ds_usuario_ultima_alteracao"};
		Object[] valores = {obj, obj.getDhUltimaAlteracao(), obj.getDsUsuarioUltimaAlteracao()};

		getGenericDao().updateFields(PropostaMinterDinter.class, projeto.getId(), campos, valores);
		
	}

}
