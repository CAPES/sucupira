package br.gov.capes.sucupira.gestaoppg.geradorCodigo;

import java.util.List;

import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * Entidade responsável pela nova forma de geração de códigos de programa e curso
 * 
 * @author Mário Melo
 *
 */
class NovaFormaGeracaoCodigo extends AbstractEstrategiaGeracaoCodigo {

	@Override
	public String gerarCodigoPrograma(InstituicaoEnsino instituicaoEnsino) {

		Integer anoAtual = CalendarUtil.getAnoAtual();
		String mesAtual = (CalendarUtil.getMesAtual() + 1) + "";

		if (mesAtual.length() < 2) {
			mesAtual = "0" + mesAtual;
		}

		String nextSeq = getNextNumeroProgramaAno();

		Integer codAscii = (int) 'P';
		String letra = "P";

		String numeroSemDigitoVerificador = anoAtual + mesAtual + nextSeq + codAscii;

		int i = 12;
		int j = 0;
		int soma = 0;

		while (i != 1) {
			soma += (Integer.valueOf(Character.toString(numeroSemDigitoVerificador.charAt(j)))) * i;
			i--;
			j++;
		}

		Integer digitoVerificador = 11 - (soma % 11);

		if (digitoVerificador >= 10) {
			digitoVerificador = 0;
		}

		String codigo = anoAtual + mesAtual + nextSeq + letra + digitoVerificador;

		return codigo;
	}

	/**
	 * 
	 * @return
	 */
	private String getNextNumeroProgramaAno() {
		String nextSeq = "";
		
		Long numSeq = BeanUtil.getBean(ProgramaDao.class).getNextNumeroProgramaAno();
		
		if (numSeq >= 1 && numSeq <= 9) {
			nextSeq = "00" + numSeq;
		} else if (numSeq >= 10 && numSeq <= 99) {
			nextSeq = "0" + numSeq;
		}
		
		return nextSeq;
	}

	public String gerarCodigoCurso(Programa programa, GrauAcademico grauCurso) {

		Integer anoAtual = CalendarUtil.getAnoAtual();
		String mesAtual = (CalendarUtil.getMesAtual() + 1) + "";

		if (mesAtual.length() < 2) {
			mesAtual = "0" + mesAtual;
		}

		String letra = String.valueOf(getLetraGrauCursoChar(grauCurso));
		
		List<Curso> cursos = BeanUtil.getBean(CursoDao.class).findCursosByProgramaGrauAcademico(programa.getId(), grauCurso.getId());
		int nrCurso = cursos.size() + 1;
		
		return anoAtual + mesAtual + programa.getCodigo().substring(6, 9) + letra + nrCurso;
	}

}
