package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Test;

import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteTurma;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.Turma;
import br.gov.capes.sucupira.coletaonline.dominio.TurmaDisciplinaCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.RegimeLetivo;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDisciplinaTurmaDocente;
import junit.framework.AssertionFailedError;

/**
 * Executa os testes unitários sobre a executor de coleta de dados de turma
 * @author Jusabe Samuel
 *
 */
public class ExecutorColetaDadosTurmaTest {

	private ExecutorColetaDadosTurma executor;
	
	@Before
	public void init(){
		executor = new ExecutorColetaDadosTurma();
	}
	
	@Test
	public void coletarTurma_Turma_CorrectMappingToAddDisciplinaTurmaDocente(){
		
		Turma turma = buildTurma();
		for(TurmaDisciplinaCurso tdc : turma.getTurmaDisciplinaCurso()){
			
			AddDisciplinaTurmaDocente addTurma = executor.coletarTurma(turma, tdc);
			assertDadosTurma(turma, tdc, addTurma);
			
		}
		
	}

	private void assertDadosTurma(Turma turma, TurmaDisciplinaCurso tdc, AddDisciplinaTurmaDocente addTurma) {
		assertEquals((Long)turma.getId(), addTurma.getIdTurma());
		assertEquals(turma.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getId(), addTurma.getAddProgramaIes().getIdIes());
		assertEquals(turma.getNome(), addTurma.getNomeTurma());
		assertEquals(turma.getRegimeLetivo().getTipoRegimeLetivo().getId(), addTurma.getIdTipoRegimeLetivo());
		assertEquals(turma.getRegimeLetivo().getCodigoRegimeLetivo(), addTurma.getCodigoRegimeLetivo());
		assertEquals(turma.getAno(), addTurma.getAnoBaseCalendario());
		assertEquals(turma.getMinterDinter().getId(), addTurma.getIdMinterDinter());
		assertEquals(tdc.getDisciplinaCurso().getId(), addTurma.getIdDisciplinaCurso());
	}

	@Test
	public void coletarDocentesTurma_ListaDocenteTurma_CorrectMappingToAddDisciplinaTurmaDocente(){
		
		Turma turma = buildTurma();
		List<DocenteTurma> listaDocenteTurma = buildListaDocenteTurma();
		
		for(TurmaDisciplinaCurso tdc : turma.getTurmaDisciplinaCurso()){
			AddDisciplinaTurmaDocente addTurma = executor.coletarTurma(turma, tdc);
			List<AddDisciplinaTurmaDocente> listaAddDocenteTurma = executor.coletarDocentesTurma(listaDocenteTurma, addTurma);

			for(int i=0; i<listaDocenteTurma.size(); i++){
				
				AddDisciplinaTurmaDocente addDocenteTurma = listaAddDocenteTurma.get(i);
				DocenteTurma dt = listaDocenteTurma.get(i);
				
				assertDadosTurma(turma, tdc, addDocenteTurma);
				
				assertEquals((Long)dt.getId(), addDocenteTurma.getIdDocenteTurma());
				assertEquals(dt.getCargaHoraria(), addDocenteTurma.getQtdCargaHoraria());
				assertEquals(dt.isInResponsavel(), addDocenteTurma.isResponsavelTurma());
				
				if(dt.getRelacionamento().isDocente()){
					assertEquals(dt.getDocente().getId(), addDocenteTurma.getIdDocente());
					assertEquals(0, addDocenteTurma.getIdDiscente());
					assertEquals(0, addDocenteTurma.getIdParticipante());
				}else if (dt.getRelacionamento().isDiscente()){
					assertEquals(dt.getDiscente().getId(), addDocenteTurma.getIdDiscente());
					assertEquals(0, addDocenteTurma.getIdDocente());
					assertEquals(0, addDocenteTurma.getIdParticipante());
				}else if(dt.getRelacionamento().isParticipanteExterno()){
					assertEquals(dt.getPartExterno().getId(), addDocenteTurma.getIdParticipante());
					assertEquals(0, addDocenteTurma.getIdDiscente());
					assertEquals(0, addDocenteTurma.getIdDocente());
				}else if(dt.getRelacionamento().isEgresso()){
                }
				else{
					throw new AssertionFailedError("Não foi inserido um docente, discente ou participante");
				}
			}
		}
	}
	
	/**
	 * Cria uma lista de {@link DocenteTurma} com dados aleatórios
	 * @return
	 */
	private List<DocenteTurma> buildListaDocenteTurma() {
		List<DocenteTurma> lista = new ArrayList<>();
		
		for(long idTipoRelacionamento : new long[]{TipoRelacionamentoPessoa.TIPO_DISCENCIA, TipoRelacionamentoPessoa.TIPO_DOCENCIA, TipoRelacionamentoPessoa.TIPO_PARTICIPANTE_EXTERNO}){
			
			DocenteTurma dt = new DocenteTurma();
			dt.setId(idTipoRelacionamento+11);
			dt.setCargaHoraria(idTipoRelacionamento+1);
			dt.setInResponsavel(true);
			
			dt.setRelacionamento(new RelacionamentoPessoa());
			dt.getRelacionamento().setTipoRelacionamento(new TipoRelacionamentoPessoa(idTipoRelacionamento));
			
			if(dt.getRelacionamento().isDocente()){
				dt.setDocente(new Docente(idTipoRelacionamento+2));
			}else if (dt.getRelacionamento().isDiscente()){
				dt.setDiscente(new Discente(idTipoRelacionamento+3));
			}else if(dt.getRelacionamento().isParticipanteExterno()){
				dt.setPartExterno(new ParticipanteProgramaIes(idTipoRelacionamento+4));
			}
			
		}
		return lista;
	}

	/**
	 * Cria uma {@link Turma} com dados aleatórios
	 * @return
	 */
	private Turma buildTurma() {
		Turma turma = new Turma();
		turma.setId(44);
		turma.setNome("nome turma");
		
		turma.setRegimeLetivo(new RegimeLetivo());
		turma.getRegimeLetivo().getTipoRegimeLetivo().setId(42);
		turma.getRegimeLetivo().setCodigoRegimeLetivo(378);
		turma.setAno(CalendarUtil.getAnoAtual());
		
		turma.setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino(993));
		turma.getProgramaInstituicaoEnsino().setInstituicaoEnsino(new InstituicaoEnsino(88));
		
		turma.setMinterDinter(new ProgramaMinterDinter());
		turma.getMinterDinter().setId(842);
		
		turma.setTurmaDisciplinaCurso(new ArrayList<TurmaDisciplinaCurso>());
		for(long idTdc : new long[]{1, 3}){
			TurmaDisciplinaCurso tdc = new TurmaDisciplinaCurso();
			tdc.setId(idTdc);
			turma.getTurmaDisciplinaCurso().add(tdc);
		}
		
		return turma;
	}
	
}
