package br.gov.capes.sucupira.curso.negocio;

import static org.mockito.Mockito.when;

import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.teste.AbstractSucupiraTeste;
import br.gov.capes.arq.teste.NegocioExceptionMatcher;
import br.gov.capes.sucupira.curso.dao.CursoConceitoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.curso.dominio.EOrigemConceito;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

public class ProcessadorCursoConceitoTest extends AbstractSucupiraTeste{
	
	@InjectMocks
	private ProcessadorCursoConceito processadorCursoConceito;
	
	@Mock
	private CursoConceitoDao cursoConceitoDao;
	
	@Override
	public void inicializaProcessador() {
	}

	@Override
	public void inicializaDao() {
	}
	
	private Curso getCurso() {
		Curso c = new Curso();
		c.setId(1L);
		c.setPrograma(new Programa(1L));
		
		return c;
	}
	
	@Test
	public final void cadastro_AnoMenorQueZero_exception() throws DAOException, NegocioException {
		exception.expect(NegocioExceptionMatcher.hasCode("Ano base informado deve ser diferente de zero."));
		
		Curso c = getCurso();
		int anoBase = 0;
		String csConceito = "1";
		
		when(cursoConceitoDao.existeCursoConceitoByCursoProgramaAno(c.getId(), c.getPrograma().getId(), anoBase, EOrigemConceito.AVALIACAO.getDescricao())).thenReturn(false);
		processadorCursoConceito.cadastrarConceito(c, csConceito, EOrigemConceito.AVALIACAO, anoBase);
	}
	
	@Test
	public final void cadastro_SemProgramaInformado_exception() throws DAOException, NegocioException {
		exception.expect(NegocioExceptionMatcher.hasCode("É necessário informar o programa cujo curso pertence."));
		
		Curso c = new Curso(1);
		int anoBase = 2017;
		String csConceito = "1";
		
		processadorCursoConceito.cadastrarConceito(c, csConceito, EOrigemConceito.AVALIACAO, anoBase);
	}
	
	@Test
	public final void cadastro_SemCursoInformado_exception() throws DAOException, NegocioException {
		exception.expect(NegocioExceptionMatcher.hasCode("É necessário informar o curso que receberá o conceito."));
		
		Curso c = new Curso();
		int anoBase = 2017;
		String csConceito = "1";
		
		processadorCursoConceito.cadastrarConceito(c, csConceito, EOrigemConceito.AVALIACAO, anoBase);
	}
	
	@Test
	public final void cadastro_ConceitoCursoForaDoIntervalo_exception() throws DAOException, NegocioException {
		exception.expect(NegocioExceptionMatcher.hasCode("O conceito apresentado está fora do intervalo aceitável."));
		
		Curso c = getCurso();
		int anoBase = 2017;
		String csConceito = "B";
		
		when(cursoConceitoDao.existeCursoConceitoByCursoProgramaAno(c.getId(), c.getPrograma().getId(), anoBase, EOrigemConceito.AVALIACAO.getDescricao())).thenReturn(false);
		processadorCursoConceito.cadastrarConceito(c, csConceito, EOrigemConceito.AVALIACAO, anoBase);
	}
	
	@Test
	public final void cadastro_ConceitoCursoJaInformado_exception() throws DAOException, NegocioException {
		exception.expect(NegocioExceptionMatcher.hasCode("Já existe um conceito cadastrado para o mesmo curso, programa, origem e ano base."));
		
		Curso c = getCurso();
		int anoBase = 2017;
		String csConceito = "1";
		
		when(cursoConceitoDao.existeCursoConceitoByCursoProgramaAno(c.getId(), c.getPrograma().getId(), anoBase, EOrigemConceito.AVALIACAO.getDescricao())).thenReturn(true);
		processadorCursoConceito.cadastrarConceito(c, csConceito, EOrigemConceito.AVALIACAO, anoBase);
	}
}
