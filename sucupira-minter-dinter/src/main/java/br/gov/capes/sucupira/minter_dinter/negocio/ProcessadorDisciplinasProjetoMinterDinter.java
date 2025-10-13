package br.gov.capes.sucupira.minter_dinter.negocio;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.minter_dinter.dao.AreaConcentracaoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.DisciplinaAreaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.DisciplinaMinterDinterCursoDao;
import br.gov.capes.sucupira.minter_dinter.dao.DisciplinaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.AreaConcentracaoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.DisciplinaAreaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.DisciplinaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.DisciplinaMinterDinterCurso;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador usado nas operações das disciplinas do projeto minter/dinter
 * @author Rafael Amorim
 *
 */
@Stateless
public class ProcessadorDisciplinasProjetoMinterDinter extends ProcessadorSucupira {
	
	@Inject
	private DisciplinaMinterDinterDao dao;
	
	/** Lista com as áreas de concentração do Projeto Minter Dinter */
	private List<AreaConcentracaoMinterDinter> areasConcentracaoMinterDinter;
	
	public void cadastrar(PropostaMinterDinter projeto, List<DisciplinaMinterDinter> disciplinas) throws DAOException{
		
		List<DisciplinaMinterDinter> disciplinasBanco = dao.findByProjeto(projeto.getId(), false);
		
		List<DisciplinaMinterDinter> disciplinasInseridas = new ArrayList<DisciplinaMinterDinter>();
		List<DisciplinaMinterDinter> disciplinasAlteradas = new ArrayList<DisciplinaMinterDinter>();
		List<DisciplinaMinterDinter> disciplinasRemovidas = new ArrayList<DisciplinaMinterDinter>();
		
		for(DisciplinaMinterDinter disciplina : disciplinas ){
			disciplina.setProposta(projeto);
			boolean existeDisciplina = false;
			for (DisciplinaMinterDinter disciplinaBanco : disciplinasBanco){
				if (disciplina.getIdDisciplina() == disciplinaBanco.getIdDisciplina()){
					if (disciplina.isSelecionado())
						disciplinasAlteradas.add(disciplina);
					else if (disciplina.getId() != 0)
						disciplinasRemovidas.add(disciplina);
					existeDisciplina = true;
					break;
				}
			}
			if (!existeDisciplina && disciplina.isSelecionado()){
				disciplinasInseridas.add(disciplina);
			}
		}
		
		inserirDisciplinas(disciplinasInseridas, projeto);
		atualizarDisciplinas(disciplinasAlteradas);
		removerDisciplinas(disciplinasRemovidas);
	}

	private void inserirDisciplinas (List<DisciplinaMinterDinter> disciplinas, PropostaMinterDinter projeto) throws DAOException{
		
		boolean existeIdDuplicado = false;
		
		// Áreas de concentração já vinculadas ao projeto Minter/Dinter
	    areasConcentracaoMinterDinter = getDao(AreaConcentracaoMinterDinterDao.class).findByProjeto(projeto.getId());
		
		for (DisciplinaMinterDinter disciplina : disciplinas) {
			save(disciplina);
			for (DisciplinaAreaMinterDinter da : disciplina.getDisciplinaAreas()){
			//verifica se a área vinculada já existe na tabela de área do minter e dinter para nao gerar duplicidade
				for (AreaConcentracaoMinterDinter areaMD : areasConcentracaoMinterDinter){
					if(areaMD.getIdAreaConcentracao() == da.getAreaConcentracao().getIdAreaConcentracao()) {
						existeIdDuplicado = true;
						break;
						
					}
				}
				if(existeIdDuplicado == false) {
					AreaConcentracaoMinterDinter ac = da.getAreaConcentracao();
					save(ac);
					da.setDisciplina(disciplina);
					save(da);	
				}
					
				
			}
			for (DisciplinaMinterDinterCurso dc : disciplina.getDisciplinaCurso()){
				dc.setDisciplinaMinterDinter(disciplina);
				save(dc);
			}
		}
	}
	
	private void removerDisciplinas (List<DisciplinaMinterDinter> disciplinas) throws DAOException{
		if (ValidatorUtil.isNotEmpty(disciplinas)) {
			
			Map<Long, List<DisciplinaAreaMinterDinter>> disciplinasArea = getDao(DisciplinaAreaMinterDinterDao.class)
					.findByDisciplinas(SucupiraUtil.getIdsObjetos(disciplinas));
			Map<Long, List<DisciplinaMinterDinterCurso>> disciplinasCurso = getDao(DisciplinaMinterDinterCursoDao.class)
					.findByDisciplinas(SucupiraUtil.getIdsObjetos(disciplinas));
			
			for (DisciplinaMinterDinter disciplinaRemovida : disciplinas){
				if (disciplinasArea.containsKey(disciplinaRemovida.getId()))
					for (DisciplinaAreaMinterDinter da : disciplinasArea.get(disciplinaRemovida.getId()))
						remove(da);
				
				if (disciplinasCurso.containsKey(disciplinaRemovida.getId()))
					for (DisciplinaMinterDinterCurso dc : disciplinasCurso.get(disciplinaRemovida.getId()))
						remove(dc);
				
				remove(disciplinaRemovida);
			}
		}
	}
	
	private void atualizarDisciplinas (List<DisciplinaMinterDinter> disciplinas) throws DAOException {
		
		if (ValidatorUtil.isNotEmpty(disciplinas)){
		
			Map<Long, List<DisciplinaAreaMinterDinter>> disciplinasArea = getDao(DisciplinaAreaMinterDinterDao.class)
					.findByDisciplinas(SucupiraUtil.getIdsObjetos(disciplinas));
			Map<Long, List<DisciplinaMinterDinterCurso>> disciplinasCurso = getDao(DisciplinaMinterDinterCursoDao.class)
					.findByDisciplinas(SucupiraUtil.getIdsObjetos(disciplinas));
			
			for (DisciplinaMinterDinter d : disciplinas){
				update(d);
				// Adiciona as novas associações
				for (DisciplinaAreaMinterDinter da : d.getDisciplinaAreas()){
					boolean existeDA = false;
					if (disciplinasArea.containsKey(d.getId())){
						for (DisciplinaAreaMinterDinter daBanco : disciplinasArea.get(d.getId())) {
							if (da.getAreaConcentracao().equals(daBanco.getAreaConcentracao())) {
								existeDA = true;
								break;
							}
						}
					}
					if (!existeDA){
						da.setDisciplina(d);
						save(da);
					}
				}
				
				for (DisciplinaMinterDinterCurso dc : d.getDisciplinaCurso()){
					boolean existeDC = false;
					if (disciplinasCurso.containsKey(d.getId())){
						for (DisciplinaMinterDinterCurso dcBanco : disciplinasCurso.get(d.getId())) {
							if (dc.getIdCurso() == dcBanco.getIdCurso()) {
								existeDC = true;
								break;
							}
						}
					}
					if (!existeDC){
						dc.setDisciplinaMinterDinter(d);
						save(dc);
					}
				}
				
				// Remove as associações desfeitas
				if (disciplinasArea.containsKey(d.getId())){
					for (DisciplinaAreaMinterDinter daBanco : disciplinasArea.get(d.getId())){
						boolean existeDA = false;
						for (DisciplinaAreaMinterDinter da : d.getDisciplinaAreas()) {
							if (da.getAreaConcentracao().equals(daBanco.getAreaConcentracao())) {
								existeDA = true;
								break;
							}
						}
						if (!existeDA){
							remove(daBanco);
						}
					}
				}
				if (disciplinasCurso.containsKey(d.getId())){
					for (DisciplinaMinterDinterCurso dcBanco : disciplinasCurso.get(d.getId())){
						boolean existeDC = false;
						for (DisciplinaMinterDinterCurso dc : d.getDisciplinaCurso()) {
							if (dc.getIdCurso() == dcBanco.getIdCurso()) {
								existeDC = true;
								break;
							}
						}
						if (!existeDC){
							remove(dcBanco);
						}
					}
				}
			}
		}
	}
	
}
