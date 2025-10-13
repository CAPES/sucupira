package br.gov.capes.sucupira.gestaoppg.geradorCodigo;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * Classe de teste para a antiga forma de geração de código de curso e programa
 * @author Jusabe Samuel
 */
public class AntigaFormaGeracaoCodigoTest {

	private IEstrategiaGeracaoCodigo gerador;

	public AntigaFormaGeracaoCodigoTest(){
		gerador = FabricaEstrategiaGeracaoCodigo.createEstrategiaGeracao(EEstrategiaGeracaoCodigo.ANTIGA);
	}
	
	@Test(expected=IllegalArgumentException.class)
	public void gerarCodigoCurso_ProgramaVazio_ExceptionThown(){
		gerador.gerarCodigoCurso(null, new GrauAcademico(GrauAcademico.MESTRADO_ACADEMICO));
	}
	
	@Test(expected=IllegalArgumentException.class)
	public void gerarCodigoCurso_CodigoProgramaVazio_ExceptionThown(){
		Programa p = new Programa(174);
		gerador.gerarCodigoCurso(p, new GrauAcademico(GrauAcademico.MESTRADO_ACADEMICO));
	}
	
	@Test(expected=IllegalArgumentException.class)
	public void gerarCodigoCurso_GrauAcademicoVazio_ExceptionThown(){
		Programa p = new Programa(174);
		p.setCodigoSNPG("10001018002P1");
		gerador.gerarCodigoCurso(p, new GrauAcademico());
	}
	
	@Test(expected=IllegalArgumentException.class)
	public void gerarCodigoCurso_GrauAcademicoInvalido_ExceptionThown(){
		Programa p = new Programa(174);
		p.setCodigoSNPG("10001018002P1");
		gerador.gerarCodigoCurso(p, new GrauAcademico(GrauAcademico.BACHARELADO));
	}
	
	@Test
	public void gerarCodigoCurso_GrauMestradoAcademico_CodigoCursoMestradoAcademico(){
		
		Programa p = new Programa(174);
		
		p.setCodigoSNPG("10001018002P1");
		String codigoGerado = gerador.gerarCodigoCurso(p, new GrauAcademico(GrauAcademico.MESTRADO_ACADEMICO));
		assertEquals("10001018002M1", codigoGerado);
		
		p.setCodigoSNPG("10001018005P0");
		codigoGerado = gerador.gerarCodigoCurso(p, new GrauAcademico(GrauAcademico.MESTRADO_ACADEMICO));
		assertEquals("10001018005M0", codigoGerado);
		
		p.setCodigoSNPG("33121010001P4");
		codigoGerado = gerador.gerarCodigoCurso(p, new GrauAcademico(GrauAcademico.MESTRADO_ACADEMICO));
		assertEquals("33121010001M4", codigoGerado);
	}
	
	@Test
	public void gerarCodigoCurso_GrauMestradoProfissional_CodigoCursoMestradoProfissional(){
		
		Programa p = new Programa(174);
		
		p.setCodigoSNPG("10001018013P3");
		String codigoGerado = gerador.gerarCodigoCurso(p, new GrauAcademico(GrauAcademico.MESTRADO_PROFISSIONAL));
		assertEquals("10001018013F6", codigoGerado);
		
		p.setCodigoSNPG("31034012001P9");
		codigoGerado = gerador.gerarCodigoCurso(p, new GrauAcademico(GrauAcademico.MESTRADO_PROFISSIONAL));
		assertEquals("31034012001F1", codigoGerado);
		
		p.setCodigoSNPG("33052018006P7");
		codigoGerado = gerador.gerarCodigoCurso(p, new GrauAcademico(GrauAcademico.MESTRADO_PROFISSIONAL));
		assertEquals("33052018006F0", codigoGerado);
	}
	
	@Test
	public void gerarCodigoCurso_GrauDoutorado_CodigoCursoDoutorado(){
		
		Programa p = new Programa(174);
		
		p.setCodigoSNPG("10001018004P4");
		String codigoGerado = gerador.gerarCodigoCurso(p, new GrauAcademico(GrauAcademico.DOUTORADO));
		assertEquals("10001018004D5", codigoGerado);
		
		p.setCodigoSNPG("12001015007P9");
		codigoGerado = gerador.gerarCodigoCurso(p, new GrauAcademico(GrauAcademico.DOUTORADO));
		assertEquals("12001015007D0", codigoGerado);
		
		p.setCodigoSNPG("50001019003P0");
		codigoGerado = gerador.gerarCodigoCurso(p, new GrauAcademico(GrauAcademico.DOUTORADO));
		assertEquals("50001019003D1", codigoGerado);
	}
	
}
