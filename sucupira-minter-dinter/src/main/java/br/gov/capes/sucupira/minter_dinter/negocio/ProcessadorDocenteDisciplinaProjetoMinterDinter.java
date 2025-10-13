package br.gov.capes.sucupira.minter_dinter.negocio;

import java.util.List;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.sucupira.minter_dinter.dao.DocenteDisciplinaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.DocenteDisciplinaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador usado nas operações das relações entre docentes e disciplina do projeto minter/dinter
 * @author Rafael Amorim
 *
 */
@Stateless
public class ProcessadorDocenteDisciplinaProjetoMinterDinter extends ProcessadorSucupira {

	public void cadastrar(PropostaMinterDinter projeto,List<DocenteDisciplinaMinterDinter> docentesDisciplinas) throws DAOException {
		List<DocenteDisciplinaMinterDinter> docentesDisciplinasBanco = getDao(DocenteDisciplinaMinterDinterDao.class).findByProjeto(projeto.getId());
		
		for (DocenteDisciplinaMinterDinter docDisc : docentesDisciplinas){
			boolean existe = false;
			for (DocenteDisciplinaMinterDinter docDiscBanco : docentesDisciplinasBanco){
				if (docDiscBanco.getDisciplina().equals(docDisc.getDisciplina()) 
						&& docDiscBanco.getDocente().equals(docDisc.getDocente())){
					existe = true;
					break;
				}
			}
			
			if (!existe){
				save(docDisc);
			}
		}
		
		for (DocenteDisciplinaMinterDinter docDiscBanco : docentesDisciplinasBanco){
			boolean existe = false;
			for (DocenteDisciplinaMinterDinter docDisc : docentesDisciplinas){
				if (docDiscBanco.getDisciplina().equals(docDisc.getDisciplina()) 
						&& docDiscBanco.getDocente().equals(docDisc.getDocente())){
					existe = true;
					break;
				}
			}
			
			if (!existe){
				remove(docDiscBanco);
			}
		}
	}
	
}
