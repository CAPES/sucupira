package br.gov.capes.sucupira.gestaoppg.negocio;

import java.util.ArrayList;
import java.util.List;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.TipoSituacaoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;

/**
 * 
 * @author Igor Linnik
 *
 */
public class ProgramaHelper {	
	
	public static TipoSituacao situacaoProgramaDeAcordoComSituacaoDosCursos(Programa programa) throws DAOException {
		CursoDao cursoDao = BeanUtil.getBean(CursoDao.class);
		
		List<Curso> cursos = cursoDao.findByPrograma(programa.getId());
		
		return situacaoProgramaDeAcordoComSituacaoDosCursos(programa, cursos, false);
	}

	public static TipoSituacao situacaoProgramaDeAcordoComSituacaoDosCursos(Programa programa, List<Curso> cursos, boolean verificarOutrosCursosBanco) throws DAOException {		
		
		if(ValidatorUtil.isEmpty(cursos))
			return null;
		
		CursoDao cursoDao = BeanUtil.getBean(CursoDao.class);	
				
		
		if(verificarOutrosCursosBanco) {
			//Pega os cursos do banco e seta suas situações atuais
			List<Curso> cursosBanco = cursoDao.findByPrograma(programa.getId());
			//Verifica se no parâmetro 'cursos' esta presente todos os cursos necessários ao calculo da situação do programa
			//Caso algum curso não esteja, este será adicionado; 
			List<Curso> cursosNaoPresentes = new ArrayList<Curso>();		
			for(Curso cursoBanco : cursosBanco) {			
				boolean cursoDoBancoJaPresente = false;			
				for(Curso cursoParametro : cursos ) {				
					if( cursoBanco.getId() == cursoParametro.getId()) {					
						cursoDoBancoJaPresente = true;
					}				
				}			
				if( ! cursoDoBancoJaPresente) {
					cursosNaoPresentes.add(cursoBanco);
				}
			}
			cursos.addAll(cursosNaoPresentes);
		}
		
		TipoSituacaoDao tipoSituacaoDao =  BeanUtil.getBean(TipoSituacaoDao.class);
		for(Curso curso : cursos) {			
			if(curso.getSituacaoCurso().getTipoSituacao().getPeso() == null) {
				curso.getSituacaoCurso().getTipoSituacao().setPeso(tipoSituacaoDao.getPesoByTipo(curso.getSituacaoCurso().getTipoSituacao().getId()));
			}
		}
		
		
		TipoSituacao tipoSituacao = cursos.get(0).getSituacaoCurso().getTipoSituacao();
		
		//Percorre todos os cursos e pega a situação de maior peso., pois esta será a situação correta do programa.
		for(Curso curso : cursos) {			
			if(curso.getSituacaoCurso().getTipoSituacao().getPeso()  > tipoSituacao.getPeso()) {
				tipoSituacao = curso.getSituacaoCurso().getTipoSituacao();
			}
		}
		
		return tipoSituacao;		
				
	}
	
}
