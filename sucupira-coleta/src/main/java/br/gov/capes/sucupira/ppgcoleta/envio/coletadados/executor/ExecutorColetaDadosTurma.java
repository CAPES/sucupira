package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteTurma;
import br.gov.capes.sucupira.coletaonline.dominio.Turma;
import br.gov.capes.sucupira.coletaonline.dominio.TurmaDisciplinaCurso;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDisciplinaTurmaDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaIes;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.TurmaColetaDao;

/**
 * Executor responsável por extrair as informações das turmas para enviar ao coleta
 * 
 * @author Jusabe Samuel
 *
 */
public class ExecutorColetaDadosTurma extends AbstractExecutorColetaDados {

	@Inject
	private TurmaColetaDao turmaColetaDao;
	
	@Override
	public void executarColetaDados(){
		
		List<Turma> turmas = turmaColetaDao.findByPrograma(getIdPrograma(), getAnoBaseCalendario());
		
		for(Turma turma : turmas){
			for(TurmaDisciplinaCurso tdc : turma.getTurmaDisciplinaCurso()){

				AddDisciplinaTurmaDocente addTurma = coletarTurma(turma, tdc);
				getDadosEnvioColeta().getListaAddDisciplinaTurmaDocente().add(addTurma);
				
				List<AddDisciplinaTurmaDocente> listaDocente = coletarDocentesTurma(turma.getDocentesTurma(), addTurma);
				getDadosEnvioColeta().getListaAddDisciplinaTurmaDocente().addAll(listaDocente);
				
			}
		}
		
	}

	/**
	 * Coleta os dados dos docentes da turma
	 * @param listaDocenteTurma
	 * @param addTurma
	 * @return
	 */
	public List<AddDisciplinaTurmaDocente> coletarDocentesTurma(List<DocenteTurma> listaDocenteTurma, AddDisciplinaTurmaDocente addTurma) {
		
		List<AddDisciplinaTurmaDocente> listaAddDocenteTurma = new ArrayList<>();
		
		for(DocenteTurma dt : listaDocenteTurma){
			
			AddDisciplinaTurmaDocente addTurmaDocente = CloneUtil.clone(addTurma);
			addTurmaDocente.setIdDocenteTurma(dt.getId());
			addTurmaDocente.setQtdCargaHoraria(dt.getCargaHoraria());
			addTurmaDocente.setResponsavelTurma(dt.isInResponsavel());
			
			if(dt.getRelacionamento().isDocente()){
				if(isNotEmpty(dt.getDocente())){
					addTurmaDocente.setIdDocente(dt.getDocente().getId());
				}
			}else if (dt.getRelacionamento().isDiscente()){
				if(isNotEmpty(dt.getDiscente())){
					addTurmaDocente.setIdDiscente(dt.getDiscente().getId());
				}
			}else if(dt.getRelacionamento().isParticipanteExterno()){
				if(isNotEmpty(dt.getPartExterno())){
					addTurmaDocente.setIdParticipante(dt.getPartExterno().getId());
				}
			} else if (dt.getRelacionamento().isPosDoc()) {
				if (isNotEmpty(dt.getPosDoc()))
					addTurmaDocente.setIdPosDoc(dt.getPosDoc().getId());
			} else if (dt.getRelacionamento().isEgresso()) {
                if (isNotEmpty(dt.getEgresso()))
                    addTurmaDocente.setIdEgresso(dt.getEgresso().getId());
            }
			
			//Adiciona apenas de alguma entidade foi vinculada
			if(isNotEmpty(addTurmaDocente.getIdDiscente()) || isNotEmpty(addTurmaDocente.getIdParticipante()) ||
                    isNotEmpty(addTurmaDocente.getIdDocente()) || isNotEmpty(addTurmaDocente.getIdPosDoc())
                    || isNotEmpty(addTurmaDocente.getIdEgresso())){
				listaAddDocenteTurma.add(addTurmaDocente);
			}
			
		}
		
		return listaAddDocenteTurma;
	}

	/**
	 * Coleta os dados da turma
	 * @param t
	 * @param tdc
	 * @return
	 */
	public AddDisciplinaTurmaDocente coletarTurma(Turma t, TurmaDisciplinaCurso tdc) {
		
		AddDisciplinaTurmaDocente addTurma = new AddDisciplinaTurmaDocente();
		addTurma.setAddProgramaIes(new AddProgramaIes());
		
		addTurma.getAddProgramaIes().setIdIes(t.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getId());
		addTurma.setNomeTurma(t.getNome());
		addTurma.setIdTurma(t.getId());
		addTurma.setIdTipoRegimeLetivo(t.getRegimeLetivo().getTipoRegimeLetivo().getId());
		addTurma.setCodigoRegimeLetivo(t.getRegimeLetivo().getCodigoRegimeLetivo());
		addTurma.setAnoBaseCalendario(t.getAno());
		addTurma.setIdMinterDinter(t.getMinterDinter().getId());
		addTurma.setIdDisciplinaCurso(tdc.getDisciplinaCurso().getId());
		
		return addTurma;
	}


}
