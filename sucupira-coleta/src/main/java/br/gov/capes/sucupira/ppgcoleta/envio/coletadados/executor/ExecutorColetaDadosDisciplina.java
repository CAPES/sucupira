package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.coletaonline.dominio.DisciplinaAreaConcentracao;
import br.gov.capes.sucupira.coletaonline.dominio.DisciplinaCurso;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDisciplina;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDisciplinaContexto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaIes;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.DisciplinaColetaDao;

/**
 * Executor responsável por extrair as informações das Disciplinas para enviar o coleta
 * 
 * @author Jusabe Samuel
 *
 */
public class ExecutorColetaDadosDisciplina extends AbstractExecutorColetaDados {

	@Inject
	private DisciplinaColetaDao disciplinaColetaDao;
	
	@Override
	public void executarColetaDados() throws SQLException {
		
		List<Disciplina> disciplinas = disciplinaColetaDao.findByPrograma(getIdPrograma(), getAnoBaseCalendario());
		
		for(Disciplina disciplina : disciplinas){
			for(DisciplinaCurso disciplinaCurso : disciplina.getDisciplinasCurso()){
				
				AddDisciplina addDisciplina = coletarDisciplina(disciplina, disciplinaCurso);
				List<AddDisciplinaContexto> listaAddDisciplinaContexto = coletarDisciplinaAreaConcentracao(addDisciplina, disciplina.getDisciplinaAreaConcentracao());
				
				getDadosEnvioColeta().getListaAddDisciplina().add(addDisciplina);
				getDadosEnvioColeta().getListaAddDisciplinaContexto().addAll(listaAddDisciplinaContexto);
				
			}
		}
		
	}

	/**
	 * Coleta os dados da Area de Concentracao da disciplina
	 * @param addDisciplina
	 * @param listaDisciplinaAreaConcentracao
	 * @return
	 */
	public List<AddDisciplinaContexto> coletarDisciplinaAreaConcentracao(AddDisciplina addDisciplina, List<DisciplinaAreaConcentracao> listaDisciplinaAreaConcentracao) {
		List<AddDisciplinaContexto> listaAddDisciplinaContexto = new ArrayList<>();
		
		if(ValidatorUtil.isNotEmpty(listaDisciplinaAreaConcentracao)){
			for(DisciplinaAreaConcentracao areaDisciplina: listaDisciplinaAreaConcentracao){
				AddDisciplinaContexto addDisciplinaContexto = new AddDisciplinaContexto();
				addDisciplinaContexto.setAddDisciplina(addDisciplina);
				addDisciplinaContexto.setIdDisciplinaCurso(addDisciplina.getIdDisciplinaCurso());
				addDisciplinaContexto.setIdAreaConcentracao(areaDisciplina.getAreaConcentracaoPrograma().getId());
				listaAddDisciplinaContexto.add(addDisciplinaContexto);
			}
		}
		
		return listaAddDisciplinaContexto;
	}

	/**
	 * Coleta os dados da disciplina
	 * @param disciplina
	 * @param disciplinaCurso
	 * @return
	 */
	public AddDisciplina coletarDisciplina(Disciplina disciplina, DisciplinaCurso disciplinaCurso) {
		AddDisciplina addDisciplina = new AddDisciplina();
		addDisciplina.setAddProgramaIes(new AddProgramaIes());
		addDisciplina.getAddProgramaIes().setIdIes(disciplina.getProgramaInstituicao().getInstituicaoEnsino().getId());
		addDisciplina.setIdDisciplina(disciplina.getId());
		addDisciplina.setNomeDisciplina(disciplina.getNome());
		addDisciplina.setSiglaDisciplina(disciplina.getSigla().trim());
		addDisciplina.setNumeroDisciplina(disciplina.getNumero().trim());
		addDisciplina.setQtdCreditos(disciplina.getCreditos());				
		addDisciplina.setBibliografia(disciplina.getBibliografia());
		addDisciplina.setEmenta(disciplina.getEmenta());
		addDisciplina.setIdCurso(disciplinaCurso.getCurso().getId());
		addDisciplina.setIdDisciplinaCurso(disciplinaCurso.getId());
		addDisciplina.setObrigatoria(disciplina.isObrigatoria());
		addDisciplina.setDataInicio(disciplina.getDataInclusao());
		addDisciplina.setDataFim(disciplina.getDataExclusao());
		return addDisciplina;
	}

}
