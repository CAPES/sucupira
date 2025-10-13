package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.junit.Assert;
import org.junit.Test;

import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.coletaonline.dominio.DisciplinaAreaConcentracao;
import br.gov.capes.sucupira.coletaonline.dominio.DisciplinaCurso;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDisciplina;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDisciplinaContexto;

/**
 * Responsável por realizar os testes sobre o executor de coleta de dados da {@link Disciplina}
 * @author Jusabe Samuel
 */
public class ExecutorColetaDadosDisciplinaTest {

	@Test
	public void coletarDisciplina_Disciplina_CorrectMappingToAddDisciplina(){
	
		Disciplina disciplina = buildDisciplina();
		disciplina.setDisciplinasCurso(buildListaDisciplinaCurso(disciplina));
		
		ExecutorColetaDadosDisciplina executor = new ExecutorColetaDadosDisciplina();
		
		for(DisciplinaCurso disciplinaCurso : disciplina.getDisciplinasCurso()){
			AddDisciplina addDisciplina = executor.coletarDisciplina(disciplina, disciplinaCurso);
			assertEquals(disciplina.getProgramaInstituicao().getInstituicaoEnsino().getId(), addDisciplina.getAddProgramaIes().getIdIes());
			assertEquals(disciplina.getId(), addDisciplina.getIdDisciplina());
			assertEquals(disciplina.getNome(), addDisciplina.getNomeDisciplina());
			assertEquals(disciplina.getSigla().trim(), addDisciplina.getSiglaDisciplina());
			assertEquals(disciplina.getNumero().trim(), addDisciplina.getNumeroDisciplina());
			assertEquals(disciplina.getCreditos(), addDisciplina.getQtdCreditos());				
			assertEquals(disciplina.getBibliografia(), addDisciplina.getBibliografia());
			assertEquals(disciplina.getEmenta(), addDisciplina.getEmenta());
			assertEquals(disciplina.isObrigatoria(), addDisciplina.isObrigatoria());
			assertEquals(disciplina.getDataInclusao(), addDisciplina.getDataInicio());
			assertEquals(disciplina.getDataExclusao(), addDisciplina.getDataFim());
			assertEquals(disciplinaCurso.getCurso().getId(), addDisciplina.getIdCurso());
			assertEquals(disciplinaCurso.getId(), addDisciplina.getIdDisciplinaCurso());
		}
		
	}
	
	@Test
	public void coletarDisciplinaAreaConcentracao_ListaDisciplinaAreaConcentracao_CorrectMappingToAddDisciplinaContexto(){

		AddDisciplina addDisciplina = new AddDisciplina();
		addDisciplina.setIdDisciplinaCurso(99);
		List<DisciplinaAreaConcentracao> listaDisciplinaAreaConcentracao = buildListaDisciplinaAreaConcentracao();
		
		ExecutorColetaDadosDisciplina executor = new ExecutorColetaDadosDisciplina();
		List<AddDisciplinaContexto> listaAddDisciplinaContexto = executor.coletarDisciplinaAreaConcentracao(addDisciplina, listaDisciplinaAreaConcentracao);
		
		for(int i=0; i<listaDisciplinaAreaConcentracao.size(); i++){
			
			DisciplinaAreaConcentracao disciplinaArea = listaDisciplinaAreaConcentracao.get(i);
			AddDisciplinaContexto addDisciplinaContexto = listaAddDisciplinaContexto.get(i);

			Assert.assertSame(addDisciplina, addDisciplinaContexto.getAddDisciplina());
			assertEquals(addDisciplina.getIdDisciplinaCurso(), addDisciplinaContexto.getIdDisciplinaCurso());
			assertEquals(disciplinaArea.getAreaConcentracaoPrograma().getId(), addDisciplinaContexto.getIdAreaConcentracao());
			
		}
		
	}

	/**
	 * Cria uma lista de {@link DisciplinaAreaConcentracao} com dados aleatórios
	 * @return
	 */
	private List<DisciplinaAreaConcentracao> buildListaDisciplinaAreaConcentracao() {
		List<DisciplinaAreaConcentracao> listaDisciplinaAreaConcentracao = new ArrayList<>();
		for(long idArea : new long[]{1,3}){
			DisciplinaAreaConcentracao disciplinaArea = new DisciplinaAreaConcentracao();
			disciplinaArea.setAreaConcentracaoPrograma(new AreaConcentracaoPrograma(idArea));
			listaDisciplinaAreaConcentracao.add(disciplinaArea);
		}
		return listaDisciplinaAreaConcentracao;
	}

	/**
	 * Cria uma disciplina com dados aletórios e cursos associados
	 * @return
	 */
	private Disciplina buildDisciplina() {
		Disciplina disciplina = new Disciplina();
		disciplina.setId(8);
		disciplina.setNome("disciplina_teste");
		disciplina.setSigla("sigla_espacao_final    ");
		disciplina.setNumero("numero_espaco_final    ");
		disciplina.setCreditos(8);
		disciplina.setBibliografia("qualquer_coisa");
		disciplina.setEmenta("minha ementa");
		disciplina.setObrigatoria(true);
		disciplina.setDataInclusao(new Date());
		disciplina.setDataExclusao(new Date());
		disciplina.setProgramaInstituicao(new ProgramaInstituicaoEnsino(4));
		disciplina.getProgramaInstituicao().setInstituicaoEnsino(new InstituicaoEnsino(9));
		return disciplina;
	}
	
	/**
	 * Cria uma lista de DisciplinaCurso com dados aleatórios
	 * @param disciplina
	 * @return
	 */
	private List<DisciplinaCurso> buildListaDisciplinaCurso(Disciplina disciplina){
		List<DisciplinaCurso> listaDisciplinaCurso = new ArrayList<>();
		for(GrauAcademico grau : GrauAcademico.getGrausPosGraduacao()){
			DisciplinaCurso disciplinaCurso = new DisciplinaCurso();
			disciplinaCurso.setId(grau.getId()+90);
			disciplinaCurso.setDisciplina(disciplina);
			disciplinaCurso.setCurso(new Curso(grau.getId()+1));
			listaDisciplinaCurso.add(disciplinaCurso);
		}
		return listaDisciplinaCurso;
	}
	
}
