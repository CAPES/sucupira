package br.gov.capes.sucupira.minter_dinter.negocio;

import java.util.List;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.sucupira.minter_dinter.dao.ProjetoMinterDinterAntigoDao;
import br.gov.capes.sucupira.minter_dinter.dominio.ProjetoMinterDinterAntigo;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador usado nas operações dos dados institucionais no cadastro do projeto minter/dinter
 * @author Rafael Amorim
 *
 */
@Stateless
public class ProcessadorIdentificacaoProjetoMinterDinter extends ProcessadorSucupira {
	
	public void cadastrar(PropostaMinterDinter projeto) throws DAOException{
		
		getGenericDao().updateField(PropostaMinterDinter.class, projeto.getId(), "qtvagasDocentesPrevistas", projeto.getQtvagasDocentesPrevistas());
		getGenericDao().updateField(PropostaMinterDinter.class, projeto.getId(), "qtVagasPrevistas", projeto.getQtVagasPrevistas());
		
		atualizarProjetosSubmetidos(projeto);
		atualizarProjetosImplantados(projeto);
	}

	private void atualizarProjetosImplantados(PropostaMinterDinter projeto)
			throws DAOException {
		for (ProjetoMinterDinterAntigo receptora : projeto.getProjetosAntigosReceptora()){
			receptora.setProjeto(projeto);
			saveOrUpdate(receptora);
		}
		
		List<ProjetoMinterDinterAntigo> projetosReceptoraBase = getDao(ProjetoMinterDinterAntigoDao.class).findProjetosImplantadosByProjetoMinterDinter(projeto.getId());
		
		for (ProjetoMinterDinterAntigo receptoraBase : projetosReceptoraBase){
			boolean existe = false;
			for (ProjetoMinterDinterAntigo receptora : projeto.getProjetosAntigosReceptora()){
				if (receptora.equals(receptoraBase)){
					existe = true;
					break;
				}
			}
			
			if (!existe)
				remove(receptoraBase);
		}
	}

	private void atualizarProjetosSubmetidos(PropostaMinterDinter projeto)
			throws DAOException {
		for (ProjetoMinterDinterAntigo promotor : projeto.getProjetosAntigosPromotor()){
			promotor.setProjeto(projeto);
			saveOrUpdate(promotor);
		}
		
		List<ProjetoMinterDinterAntigo> projetosPromotorBase = getDao(ProjetoMinterDinterAntigoDao.class).findProjetosSubmetidosByProjetoMinterDinter(projeto.getId());
		
		for (ProjetoMinterDinterAntigo promotorBase : projetosPromotorBase){
			boolean existe = false;
			for (ProjetoMinterDinterAntigo promotor : projeto.getProjetosAntigosPromotor()){
				if (promotor.equals(promotorBase)){
					existe = true;
					break;
				}
			}
			
			if (!existe)
				remove(promotorBase);
		}
	}

}
