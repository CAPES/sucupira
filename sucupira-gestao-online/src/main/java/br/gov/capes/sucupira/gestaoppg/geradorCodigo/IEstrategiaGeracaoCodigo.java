package br.gov.capes.sucupira.gestaoppg.geradorCodigo;

import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * Interface que assina os métodos necessários para geração de um código de programa ou curso
 *  
 * @author Jusabe Samuel
 */
public interface IEstrategiaGeracaoCodigo {	
	
	public static final int TAMANHO_CODIGO_SNPG = 13;
	
	public String gerarCodigoPrograma(InstituicaoEnsino instituicaoEnsino);
	
	public String gerarCodigoCurso(Programa programa, GrauAcademico grauCurso);
	
}