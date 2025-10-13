package br.gov.capes.sucupira.gestaoppg.geradorCodigo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * Entidade responsável pela forma antiga como é feita a geração de códigos
 * de {@link Programa} e {@link Curso}
 *  
 * @author Jusabe Samuel
 */
class AntigaFormaGeracaoCodigo extends AbstractEstrategiaGeracaoCodigo {

	/**
	 * Valida se os argumentos passados para a geração de código do programa é válido
	 * @param instituicaoEnsino
	 */
	private void validateArgumentosGeracaoCodigoPrograma(InstituicaoEnsino instituicaoEnsino){
		if(ValidatorUtil.isEmpty(instituicaoEnsino) || ValidatorUtil.isEmpty(instituicaoEnsino.getCdInstituicaoCapes())){
			throw new IllegalArgumentException("É necessário informa uma instituição de ensino com código instituição capes válido");
		}
	}
	
	public String gerarCodigoPrograma(InstituicaoEnsino instituicaoEnsino) {

		validateArgumentosGeracaoCodigoPrograma(instituicaoEnsino);
		
		List<Programa> programas = BeanUtil.getBean(ProgramaDao.class).findGeral(0, null, instituicaoEnsino.getId(), 0, 0, 0, 0, null);
		
		String codigoIes = instituicaoEnsino.getCdInstituicaoCapes();
		
		String nextSeq = "001";
		
		Integer codAscii = (int)'P';
		String letra = "P";		
		
		if(ValidatorUtil.isNotEmpty(programas)) {
		
			List<String> sequenceProgs = new ArrayList<String>();
			
			for(Programa p : programas) {
				if(p.getCodigo().length() == 13) {				
					sequenceProgs.add(p.getCodigo().substring(8, 11));
				}
			}		
			
			Collections.sort(sequenceProgs);
			
			Integer numProgramas = Integer.valueOf(sequenceProgs.get(sequenceProgs.size()-1));			
			
			if(numProgramas < 9 ) {
				nextSeq =  "00"+(++numProgramas);
			} else if(numProgramas < 99) {
				nextSeq =  "0"+(++numProgramas);
			} else {
				nextSeq =  ""+(++numProgramas);
			}
		}
		
		String numeroSemDigitoVerificador = codigoIes + nextSeq + codAscii;
		
		int i = 14;
		int j = 0;
		int soma = 0;
		
		while( i != 1 ) {
			soma += (Integer.valueOf(Character.toString(numeroSemDigitoVerificador.charAt(j))))*i ;			
			i--;
			j++;
		}
		
		Integer digitoVerificador = 11 - (soma % 11);
		
		if(digitoVerificador >= 10) {
			digitoVerificador = 0;
		}
		
		String codigo = codigoIes + nextSeq +  letra + digitoVerificador;	
		
		return codigo;		
	}
	
	/**
	 * Valida se os argumentos passados para a geração do código de curso são aceitáveis
	 * @param codigoPrograma
	 * @param grauCurso
	 */
	private void validateArgumentosGeracaoCodigoCurso(Programa programa, GrauAcademico grauCurso) {
		if(ValidatorUtil.isEmpty(programa) || ValidatorUtil.isEmpty(grauCurso)){
			throw new IllegalArgumentException("Código do programa e grau acadêmico do curso são obrigatórios para geração do código do curso.");
		}
		
		if(ValidatorUtil.isEmpty(programa.getCodigoSNPG()) || programa.getCodigoSNPG().length() != TAMANHO_CODIGO_SNPG){
			throw new IllegalArgumentException("Código do programa inválido para gerar o código do curso.");
		}
		
		if(!grauCurso.isDoutoradoAcademicoOrProfissional() && !grauCurso.isMestradoAcademicoOrProfissional()){
			throw new IllegalArgumentException("O grau acadêmico deve ser mestrado/doutorado acadêmico ou profissional para geração do código do curso.");
		}
	}
	
	/**
	 * Gera um código para um curso de acordo com código do programa e o grau acadêmico do curso
	 * 
	 * O código é gerado a partir da fórmula do módulo 11
	 * 
	 * @param codigoPrograma
	 * @param grauCurso
	 * @return
	 */
	public String gerarCodigoCurso(Programa programa, GrauAcademico grauCurso){
		
		validateArgumentosGeracaoCodigoCurso(programa, grauCurso);
		
		char letraNivelCurso = getLetraGrauCursoChar(grauCurso);

		String numerosCodigoPrograma = programa.getCodigoSNPG().substring(0, 11);
		
		String codigoCursoSemDigitoVerificador = numerosCodigoPrograma + ((int)letraNivelCurso);
		
		int soma = 0;
		for(int i = codigoCursoSemDigitoVerificador.length() - 1, j = 2; i >= 0; i--, j++){
			soma += j * Integer.valueOf(codigoCursoSemDigitoVerificador.substring(i, i+1));
		}
		
		Integer digitoVerificador = 11 - (soma % 11);
		if(digitoVerificador >= 10) {
			digitoVerificador = 0;
		}
		
		return numerosCodigoPrograma + letraNivelCurso + digitoVerificador;
	}

}
