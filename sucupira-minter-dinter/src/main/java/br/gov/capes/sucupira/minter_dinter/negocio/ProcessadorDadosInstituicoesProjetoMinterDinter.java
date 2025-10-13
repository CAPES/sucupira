package br.gov.capes.sucupira.minter_dinter.negocio;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.minter_dinter.dao.DadosInstituicoesProjetoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador usado nas operações dos dados institucionais no cadastro do projeto minter/dinter
 * @author Rafael Amorim
 *
 */
@Stateless
public class ProcessadorDadosInstituicoesProjetoMinterDinter extends ProcessadorSucupira {
	
	public void cadastrar(PropostaMinterDinter projeto, InstituicaoEnsino iesReceptora) throws DAOException{
		
		InstituicaoEnsino iesBanco = getDao(DadosInstituicoesProjetoMinterDinterDao.class).findInstituicaoReceptoraByProjeto(projeto.getId());
		
		if (!iesBanco.equals(iesReceptora)){
			if (ValidatorUtil.isNotEmpty(iesReceptora))
				getGenericDao().updateField(PropostaMinterDinter.class, projeto.getId(), "iesReceptora", iesReceptora);
			else
				getGenericDao().updateField(PropostaMinterDinter.class, projeto.getId(), "iesReceptora", null);
		}
	}

}
