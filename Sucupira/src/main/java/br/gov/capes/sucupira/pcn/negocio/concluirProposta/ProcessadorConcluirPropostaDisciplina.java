package br.gov.capes.sucupira.pcn.negocio.concluirProposta;

import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.sucupira.coletaonline.dao.DisciplinaDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.coletaonline.dominio.DisciplinaAreaConcentracao;
import br.gov.capes.sucupira.coletaonline.dominio.DisciplinaCurso;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dao.PropostaDisciplinaDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaAreaConcDisciplina;
import br.gov.capes.sucupira.pcn.dominio.PropostaAreaConcentracao;
import br.gov.capes.sucupira.pcn.dominio.PropostaDisciplina;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.exception.concluirproposta.ConcluirPropostaDisciplinaException;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Cuida da conclusão da proposta programa, salvando os dados das disciplinas do ONLINE
 * @author Jusabe Samuel
 */
@Stateless
public class ProcessadorConcluirPropostaDisciplina extends ProcessadorSucupira{
	
	@Inject
	private DisciplinaDao disciplinaDao;

	/**
	 * Cadastra todas as disciplinas da proposta do programa
	 * @param propostaPrograma
	 * @param programa
	 * @param mapaAreas
	 * @throws ConcluirPropostaDisciplinaException
	 */
	public void cadastrarDisciplinas(PropostaPrograma propostaPrograma, Programa programa, Map<PropostaAreaConcentracao, AreaConcentracaoPrograma> mapaPropostaAreaConcentracao) throws ConcluirPropostaDisciplinaException {
		
		PropostaDisciplina propDiscipinaAtual = null;

		try {
			
			List<PropostaDisciplina> listaPropostaDisciplina = getDao(PropostaDisciplinaDao.class).findByProposta(propostaPrograma.getId());
			
			//Se não tem disciplina então não faz nada
			if(isEmpty(listaPropostaDisciplina)){
				return;
			}
			
			ProgramaInstituicaoEnsino programaIesPrincipal = getDao(ProgramaInstituicaoEnsinoDao.class).findPrincipalProjetadoByPrograma(programa.getId());
			
			Map<GrauAcademico, Curso> mapaGrauCurso = getDao(CursoDao.class).findMapaGrauCursoByPrograma(programa.getId());
			
			if(programa.getSituacaoPrograma().getTipoSituacao().isEmProjeto()) {
				for(PropostaDisciplina propostaDisciplina : listaPropostaDisciplina){
					
					propDiscipinaAtual = propostaDisciplina;
					
					Curso curso = mapaGrauCurso.get(propostaDisciplina.getPropostaCurso().getGrauAcademico());
					if(isNotEmpty(curso)){
						Disciplina disciplinaDB = disciplinaDao.findBySiglaNumeroPrograma(programa.getNome().substring(0, 2), propostaDisciplina.getId()+"", programa.getId());
						if(ValidatorUtil.isEmpty(disciplinaDB)){
							Disciplina disciplina = saveDisciplina(programa, propostaDisciplina, programaIesPrincipal);
							saveDisciplinaCurso(propostaDisciplina, disciplina, curso);
							saveDisciplinaAreaConcentracao(programa, propostaDisciplina, disciplina, mapaPropostaAreaConcentracao);
						}
					}
					
				}
			}
		} catch (Exception e) {
			
			if(propDiscipinaAtual == null){
				throw new ConcluirPropostaDisciplinaException(propostaPrograma, e);
			}else{
				throw new ConcluirPropostaDisciplinaException(propDiscipinaAtual, e);
			}
			
		}
		
	}

	/**
	 * Salva a disciplina da proposta
	 * @param programa
	 * @param propostaDisciplina
	 * @param programaIesPrincipal 
	 * @return
	 * @throws DAOException
	 */
	private Disciplina saveDisciplina(Programa programa, PropostaDisciplina propostaDisciplina, ProgramaInstituicaoEnsino programaIesPrincipal) throws DAOException {
		Disciplina disciplina = new Disciplina();

		disciplina.setBibliografia(propostaDisciplina.getBibliografia());
		disciplina.setCreditos((int) propostaDisciplina.getCreditos());
		disciplina.setEmenta(propostaDisciplina.getEmenta());
		disciplina.setNumero(propostaDisciplina.getId()+"");
		disciplina.setSigla(programa.getNome().substring(0, 2));
		disciplina.setNome(propostaDisciplina.getNome());
		disciplina.setDataInclusao(new Date());
		disciplina.setPrograma(programa);
		disciplina.setProgramaInstituicao(programaIesPrincipal);

		save(disciplina);
		
		return disciplina;
	}

	/**
	 * Salva a associação da disciplina com a área de concentração
	 * @param programa
	 * @param mapaAreas
	 * @param propostaDisciplina
	 * @param disciplina
	 * @throws DAOException
	 */
	private void saveDisciplinaAreaConcentracao(Programa programa, PropostaDisciplina propostaDisciplina, Disciplina disciplina, Map<PropostaAreaConcentracao, AreaConcentracaoPrograma> mapaPropostaAreaConcentracao) throws DAOException {
		
		//Se não tem, então faz nada
		if(isEmpty(propostaDisciplina.getAreasDisciplina())){
			return;
		}
		
		for(PropostaAreaConcDisciplina propostaAreaConcetracaoDisciplina : propostaDisciplina.getAreasDisciplina()){
			DisciplinaAreaConcentracao disArea = new DisciplinaAreaConcentracao();
			disArea.setAreaConcentracaoPrograma(mapaPropostaAreaConcentracao.get(propostaAreaConcetracaoDisciplina.getAreaConcCurso().getPropostaArea()));
			disArea.setDisciplina(disciplina);
			disArea.setPrograma(programa);
			save(disArea);
		}
	}

	/**
	 * Salva a associação da disciplina com o curso
	 * @param cursosMapa
	 * @param propostaDisciplina
	 * @param disciplina
	 * @throws DAOException
	 */
	private void saveDisciplinaCurso(PropostaDisciplina propostaDisciplina, Disciplina disciplina, Curso curso) throws DAOException {
		
		DisciplinaCurso dc = new DisciplinaCurso();
		
		dc.setCurso(curso);
		dc.setDataInclusao(new Date());
		dc.setDisciplina(disciplina);
		dc.setPrograma(disciplina.getPrograma());
		dc.setProgramaInstituicao(disciplina.getProgramaInstituicao());
		
		save(dc);
	}
	
}
