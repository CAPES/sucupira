package br.gov.capes.sucupira.minter_dinter.negocio;

import java.util.List;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.sucupira.minter_dinter.dao.DisciplinaAreaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.DisciplinaAreaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador usado nas operações dos vínculos entre disciplinas e áreas de concentração
 * @author Rafael Amorim
 *
 */
@Stateless
public class ProcessadorDisciplinaAreaProjetoMinterDinter extends ProcessadorSucupira {

	public void cadastrar(PropostaMinterDinter projeto,List<DisciplinaAreaMinterDinter> vinculosDisciplina) throws DAOException {
		
		List<DisciplinaAreaMinterDinter> disciplinasAreasBanco = getDao(DisciplinaAreaMinterDinterDao.class).findByProjetoMinterDinter(projeto.getId());
		
		for (DisciplinaAreaMinterDinter discArea : vinculosDisciplina){
			boolean existe = false;
			for (DisciplinaAreaMinterDinter discAreaBanco : disciplinasAreasBanco){
				if (discAreaBanco.getDisciplina().equals(discArea.getDisciplina()) 
						&& discAreaBanco.getAreaConcentracao().equals(discArea.getAreaConcentracao())){
					existe = true;
					break;
				}
			}
			
			if (!existe){
				save(discArea);
			}
		}
		
		for (DisciplinaAreaMinterDinter discAreaBanco : disciplinasAreasBanco){
			boolean existe = false;
			for (DisciplinaAreaMinterDinter discArea : vinculosDisciplina){
				if (discAreaBanco.getDisciplina().equals(discArea.getDisciplina()) 
						&& discAreaBanco.getAreaConcentracao().equals(discArea.getAreaConcentracao())){
					existe = true;
					break;
				}
			}
			
			if (!existe){
				remove(discAreaBanco);
			}
		}
		
	}
	
}
