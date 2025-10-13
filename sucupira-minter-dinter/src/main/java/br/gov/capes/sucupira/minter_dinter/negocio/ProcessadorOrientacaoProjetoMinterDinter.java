package br.gov.capes.sucupira.minter_dinter.negocio;

import java.util.Date;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador usado nas operações da orientação do projeto minter/dinter
 * @author Rafael Amorim
 *
 */
@Stateless
public class ProcessadorOrientacaoProjetoMinterDinter extends ProcessadorSucupira {

	public void cadastrar(PropostaMinterDinter projeto) throws DAOException{
		
		if (getUsuarioLogado() != null)
			projeto.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		else
			projeto.setDsUsuarioUltimaAlteracao(getUsuarioPublico().getLogin());
		projeto.setDhUltimaAlteracao(new Date());
		
		String[] campos = {"orientacao", "dh_ultima_alteracao", "ds_usuario_ultima_alteracao"};
		Object[] valores = {projeto.getOrientacao(), new Date(), projeto.getDsUsuarioUltimaAlteracao()};
		
		getGenericDao().updateFields(PropostaMinterDinter.class, projeto.getId(), campos, valores);
		
	}
	
}
