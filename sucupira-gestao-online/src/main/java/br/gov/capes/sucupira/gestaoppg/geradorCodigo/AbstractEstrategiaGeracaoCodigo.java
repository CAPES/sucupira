package br.gov.capes.sucupira.gestaoppg.geradorCodigo;

import br.gov.capes.corporativo.dominio.GrauAcademico;

/**
 * Classe de apoio as estrategias de geração de código de programa e curso
 * Aqui é implementado os métodos em comun as estratégias. 
 *  
 * @author Jusabe Samuel
 */
abstract class AbstractEstrategiaGeracaoCodigo implements IEstrategiaGeracaoCodigo{

	protected char getLetraGrauCursoChar(GrauAcademico grauCurso) {
		return grauCurso.getIdentificadorLetra();
	}
	
}
