package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.RequestScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.AreaConcentracaoProgramaCursoDao;
import br.gov.capes.sucupira.coletaonline.dao.DisciplinaAreaConcentracaoDao;
import br.gov.capes.sucupira.coletaonline.dao.DisciplinaDao;
import br.gov.capes.sucupira.coletaonline.dao.LinhaPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.coletaonline.dominio.DisciplinaAreaConcentracao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * MBean primordialmente usada para visualização da {@link AreaConcentracaoPrograma} 
 * @author Jusabe Samuel
 */
@Named
@RequestScoped
public class AreaConcentracaoProgramaMBean extends SucupiraMBean<AreaConcentracaoPrograma> {

	/**
	 * Método para carregar os dados da visualização da {@link AreaConcentracaoPrograma}
	 * @throws DAOException 
	 */
	public void visualizar() throws DAOException {
		
		long idAreaConcentracao = getParameterLong("id_area_concentracao");
		getGenericDao().checkExitencia(AreaConcentracaoPrograma.class, idAreaConcentracao);
		
		objView = new AreaConcentracaoPrograma();
		
		if(idAreaConcentracao > 0) {
			
			objView = getGenericDao().findByPrimaryKey(AreaConcentracaoPrograma.class, idAreaConcentracao);
			objView.setLinhas(getDao(LinhaPesquisaDao.class).findByAreaConcentracao(idAreaConcentracao));
			objView.setProjetos(getDao(ProjetoPesquisaDao.class).findByLinhaArea(0, 0, idAreaConcentracao, 0));;
			objView.setProducoes(getDao(ProducaoDao.class).findByAreaConcentracao(idAreaConcentracao, 0));
			objView.setAreaCursos(getDao(AreaConcentracaoProgramaCursoDao.class).findByCursoArea(0, idAreaConcentracao));
			objView.setDisciplinasArea(getDao(DisciplinaAreaConcentracaoDao.class).findProjetadoByDisciplinaArea(0, idAreaConcentracao));
			
			if(ValidatorUtil.isNotEmpty(objView.getDisciplinasArea())){
				List<Disciplina> disciplinas = new ArrayList<Disciplina>();
				for(DisciplinaAreaConcentracao da : objView.getDisciplinasArea()){
					disciplinas.add(da.getDisciplina());
				}
				getDao(DisciplinaDao.class).preencherColecoesDisciplina(disciplinas);
			}
		}
		
	}
	
}
