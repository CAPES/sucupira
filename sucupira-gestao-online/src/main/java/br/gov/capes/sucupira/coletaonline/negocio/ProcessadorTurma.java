package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.DisciplinaCursoDao;
import br.gov.capes.sucupira.coletaonline.dao.DisciplinaDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteTurmaDao;
import br.gov.capes.sucupira.coletaonline.dao.TurmaDisciplinaCursoDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteTurma;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.Turma;
import br.gov.capes.sucupira.coletaonline.dominio.TurmaDisciplinaCurso;
import br.gov.capes.sucupira.coletaonline.validador.TurmaValidador;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.StatusMigracaoNotificacao;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.helper.MigracaoProgramaHelper;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve Turma
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorTurma extends ProcessadorSucupira{
	
	@Inject
	private TurmaValidador validador;

	/**
	 *  Método que realiza o cadastro ou alteração da {@link Turma}
	 * 
	 * @param turma
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void cadastrar(Turma turma) throws NegocioException, DAOException{
		
		validate(turma);
		
		if(ValidatorUtil.isEmpty(turma.getMinterDinter()))
			turma.setMinterDinter(null);
		
		if(turma.getId() == 0){
			turma.setDataCadastro(new Date());
			turma.setDataExclusao(null);
		}
		
		/* Se mudou a disciplina da turma, remove todas as referências antigas da turma*/
		if(turma.getId() > 0) {			
			Disciplina disciplina = getDao(DisciplinaDao.class).findByTurma(turma.getId());			
			if(disciplina != null &&  disciplina.getId() != turma.getDisciplina().getId())
				removeTurmaDisciplinaCurso(turma);
		}
		
		save(turma);
		
		saveTurmaDisciplinaCurso(turma);
		
		saveDocenteTurma(turma);
	}
	
	/**
	 * Método responsável por validar as operações referentes a {@link Turma} no banco
	 * 
	 * @param t
	 * @throws NegocioException
	 */
	private void validaRestricoesBanco(Turma t) throws NegocioException {
		
		List<Disciplina> disciplinas = getDao(DisciplinaDao.class).findDisciplinaByProgramaIes(null, t.getPrograma().getId(), null, t.getDisciplina().getId(), null, null);
		if( ValidatorUtil.isEmpty(disciplinas) ) {
			throw new NegocioException("Não foi encontrada esta disciplina no programa, por favor reinicie os procedimentos.");
		}
		
	}
	
	/**
	 * Atualiza os docentes da {@link Turma}
	 * 
	 * @param turma
	 * @throws DAOException
	 */
	private void saveDocenteTurma(Turma turma) throws DAOException {
		if(turma.getDocentesTurmaRemovidos() != null){
			for(DocenteTurma dt : turma.getDocentesTurmaRemovidos()){
				if(dt.getId() != 0) {
					remove(dt);
				}
			}
		}
		
		for(DocenteTurma dt : turma.getDocentesTurma()){
			dt.setTurma(turma);
			save(dt);
		}
	}

	/**
	 * Remove todas as referencias de {@link TurmaDisciplinaCurso}
	 * 
	 * @param turma
	 * @throws DAOException
	 */
	private void removeTurmaDisciplinaCurso(Turma turma) throws DAOException {
		List<TurmaDisciplinaCurso> listaTDC = getDao(TurmaDisciplinaCursoDao.class).findByTurma(turma.getId());
		for(TurmaDisciplinaCurso tdc : listaTDC){
			remove(tdc);
		}
	}

	/**
	 * Salva as referencias da {@link Turma} com os cursos
	 * 
	 * @param turma
	 * @throws DAOException
	 */
	private void saveTurmaDisciplinaCurso(Turma turma) throws DAOException {
		List<TurmaDisciplinaCurso> listaTDC = getDao(TurmaDisciplinaCursoDao.class).findByTurma(turma.getId());
		
		for(Curso c : turma.getCursos()){
			boolean existe = false;
			for(TurmaDisciplinaCurso tdc : listaTDC){
				if(c.getId() == tdc.getDisciplinaCurso().getCurso().getId()){
					existe = true;
					listaTDC.remove(tdc);
					break;
				}
			}
			
			if(!existe){
				TurmaDisciplinaCurso insert = new TurmaDisciplinaCurso();
				
				insert.setTurma(turma);
				insert.setDisciplina(turma.getDisciplina());
				insert.setProgramaInstituicaoEnsino(turma.getProgramaInstituicaoEnsino());
				insert.setDisciplinaCurso(getDao(DisciplinaCursoDao.class).findByDisciplinaCurso(turma.getDisciplina().getId(), c.getId()));
				
				save(insert);
			}
		}
		
		for(TurmaDisciplinaCurso tdc : listaTDC){
			remove(tdc);
		}
	}

	/**
	 * Responsável por remover uma {@link Turma}
	 * 
	 * @return
	 * @throws NegocioException
	 * @throws DAOException 
	 */
	public void remover(Turma turma) throws DAOException {
		
		List<DocenteTurma> docentes = getDao(DocenteTurmaDao.class).findByTurma(turma.getId());
		for(DocenteTurma dt : docentes)
			remove(dt);
		
		List<TurmaDisciplinaCurso> disciplinas = getDao(TurmaDisciplinaCursoDao.class).findByTurma(turma.getId());
		for(TurmaDisciplinaCurso tdc : disciplinas)
			remove(tdc);
		
		remove(turma);
	}
	
	/**
	 * Responsável por realizar a validação de uma {@link Turma}
	 * 
	 * @param turma
	 * @throws NegocioException
	 */
	private void validate(Turma turma) throws NegocioException{
		validador.validaCadastro(turma);
	}
	
	public Map<Turma,Turma> migraTurma(List<Turma> turmas, Map<ProgramaInstituicaoEnsino, ProgramaInstituicaoEnsino> programaIesDePara, 
			Map<Disciplina,Disciplina> disciplinaDePara, Map<Curso,Curso> cursoDePara, Map<RelacionamentoPessoa, RelacionamentoPessoa> relacionamentoDePara,
			Map<Docente,Docente> docenteDePara, Map<Discente,Discente> discenteDePara, Map<ParticipanteProgramaIes, ParticipanteProgramaIes> participanteDePara, 
			Programa programaOrigem, Programa programaDestino, StatusMigracaoNotificacao status) throws NegocioException{
		
		if (ValidatorUtil.isEmpty(turmas))
			throw new NegocioException("Não foram informadas turmas para migração.");
		
		List<Turma> turmasBD = getGenericDao().findByField(Turma.class, "programa.id", programaOrigem.getId());
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		for (Turma turma : turmas){
			if (!turmasBD.contains(turma))
				erros.addErro("A turma "+turma.getDescricao()+" não pertence ao programa "+programaOrigem.getDescricao()+".");
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
			
		Map<Turma,Turma> turmaDePara = new HashMap<Turma, Turma>();
		for (Turma turma : turmasBD){
			
			try {
				if (turmas.contains(turma)){
					Turma novaTurma = CloneUtil.clone(turma);
					novaTurma.setId(0);
					novaTurma.setPrograma(programaDestino);
					novaTurma.setProgramaInstituicaoEnsino(programaIesDePara.get(turma.getProgramaInstituicaoEnsino()));
					novaTurma.setDisciplina(disciplinaDePara.get(turma.getDisciplina()));
					novaTurma.setMinterDinter(null);
					novaTurma.setCursos(new ArrayList<Curso>());
					novaTurma.setDocentesTurma(new ArrayList<DocenteTurma>());
					novaTurma.setTurmaDisciplinaCurso(null);
					novaTurma.setNome(ValidatorUtil.isNotEmpty(turma.getNome()) ? turma.getNome() : "");
					
					if (ValidatorUtil.isNotEmpty(turma.getTurmaDisciplinaCurso())){
						for (TurmaDisciplinaCurso turmaDisciplina : turma.getTurmaDisciplinaCurso()){
							novaTurma.getCursos().add(cursoDePara.get(turmaDisciplina.getCurso()));
						}
					}
					
					for (DocenteTurma docenteTurma : turma.getDocentesTurma()){
						if (relacionamentoDePara.containsKey(docenteTurma.getRelacionamento())){
							DocenteTurma novoDocenteTurma = CloneUtil.clone(docenteTurma);
							novoDocenteTurma.setId(0);
							novoDocenteTurma.setRelacionamento(relacionamentoDePara.get(docenteTurma.getRelacionamento()));
							
							if (ValidatorUtil.isNotEmpty(docenteTurma.getDocente()))
								novoDocenteTurma.setDocente(docenteDePara.get(docenteTurma.getDocente()));
							else if (ValidatorUtil.isNotEmpty(docenteTurma.getDiscente()))
								novoDocenteTurma.setDiscente(discenteDePara.get(docenteTurma.getDiscente()));
							else if (ValidatorUtil.isNotEmpty(docenteTurma.getPartExterno()))
								novoDocenteTurma.setPartExterno(participanteDePara.get(docenteTurma.getPartExterno()));
		
							novaTurma.getDocentesTurma().add(novoDocenteTurma);
						}
					}
					
					cadastrar(novaTurma);
					turmaDePara.put(turma, novaTurma);
					
					if (status != null)
						status.notificaValorStatusMigracao(Turma.class,turma.getId(), novaTurma.getId());
				}
			} catch (Exception e) {
				NegocioException ex = new NegocioException("Ocorreu um erro ao salvar a turma "+turma.getDescricao().toUpperCase()+" migrada.", e.getCause());
				if (e instanceof NegocioException)
					ex.getListaMensagens().addAll((((NegocioException) e).getListaMensagens()));
				
				throw ex;
			}
		}
		
		return turmaDePara;
	}
	
	public Map<Turma,Turma> fundiTurma(List<Turma> turmas, Map<ProgramaInstituicaoEnsino, ProgramaInstituicaoEnsino> programaIesDePara, 
			Map<Disciplina,Disciplina> disciplinaDePara, Map<Curso,Curso> cursoDePara, Map<RelacionamentoPessoa, RelacionamentoPessoa> relacionamentoDePara,
			Map<Docente,Docente> docenteDePara, Map<Discente,Discente> discenteDePara, Map<ParticipanteProgramaIes, ParticipanteProgramaIes> participanteDePara, 
			Programa programaOrigem, Programa programaDestino, Date dataReferencia, StatusMigracaoNotificacao status) throws NegocioException{
		
		if (ValidatorUtil.isEmpty(turmas))
			throw new NegocioException("Não foram informadas turmas para migração.");
		
		List<Turma> turmasBD = getGenericDao().findByField(Turma.class, "programa.id", programaOrigem.getId());
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		for (Turma turma : turmas){
			if (!turmasBD.contains(turma))
				erros.addErro("A turma "+turma.getDescricao()+" não pertence ao programa "+programaOrigem.getDescricao()+".");
			
			if (!MigracaoProgramaHelper.isDataReferenciaNoPeriodo(dataReferencia, turma.getDataCadastro(), turma.getDataExclusao())){
				erros.addErro("O período da turma "+turma.getDescricao().toUpperCase()+" está fora da data de referência da fusão ("
						+CalendarUtil.formatDate(dataReferencia)+").");
			}
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
			
		Map<Turma,Turma> turmaDePara = new HashMap<Turma, Turma>();
		for (Turma turma : turmasBD){
			
			try {
				if (turmas.contains(turma)){
					Turma novaTurma = CloneUtil.clone(turma);
					novaTurma.setId(0);
					novaTurma.setPrograma(programaDestino);
					novaTurma.setProgramaInstituicaoEnsino(programaIesDePara.get(turma.getProgramaInstituicaoEnsino()));
					novaTurma.setDisciplina(disciplinaDePara.get(turma.getDisciplina()));
					novaTurma.setMinterDinter(null);
					novaTurma.setCursos(new ArrayList<Curso>());
					novaTurma.setDocentesTurma(new ArrayList<DocenteTurma>());
					novaTurma.setTurmaDisciplinaCurso(null);
					novaTurma.setNome(ValidatorUtil.isNotEmpty(turma.getNome()) ? turma.getNome() : "");
					novaTurma.setDataCadastro(dataReferencia);
					
					if (ValidatorUtil.isNotEmpty(turma.getTurmaDisciplinaCurso())){
						for (TurmaDisciplinaCurso turmaDisciplina : turma.getTurmaDisciplinaCurso()){
							novaTurma.getCursos().add(cursoDePara.get(turmaDisciplina.getCurso()));
						}
					}
					
					for (DocenteTurma docenteTurma : turma.getDocentesTurma()){
						
						if (relacionamentoDePara.containsKey(docenteTurma.getRelacionamento())){
							DocenteTurma novoDocenteTurma = CloneUtil.clone(docenteTurma);
							novoDocenteTurma.setId(0);
							novoDocenteTurma.setRelacionamento(relacionamentoDePara.get(docenteTurma.getRelacionamento()));
							
							if (ValidatorUtil.isNotEmpty(docenteTurma.getDocente()))
								novoDocenteTurma.setDocente(docenteDePara.get(docenteTurma.getDocente()));
							else if (ValidatorUtil.isNotEmpty(docenteTurma.getDiscente()))
								novoDocenteTurma.setDiscente(discenteDePara.get(docenteTurma.getDiscente()));
							else if (ValidatorUtil.isNotEmpty(docenteTurma.getPartExterno()))
								novoDocenteTurma.setPartExterno(participanteDePara.get(docenteTurma.getPartExterno()));
		
							novaTurma.getDocentesTurma().add(novoDocenteTurma);
						}
					}
					
					cadastrar(novaTurma);
					turmaDePara.put(turma, novaTurma);
					
					if (status != null)
						status.notificaValorStatusMigracao(Turma.class,turma.getId(), novaTurma.getId());
				}
			} catch (Exception e) {
				NegocioException ex = new NegocioException("Ocorreu um erro ao salvar a fusão da turma "+turma.getDescricao().toUpperCase()+".", e);
				if (e instanceof NegocioException)
					ex.getListaMensagens().addAll((((NegocioException) e).getListaMensagens()));
				throw ex;
			}
		}
		
		return turmaDePara;
	}
	
	public void validaDadosObrigatorios(Turma obj, List<Curso> cursosSelecionados) throws NegocioException {
		validador.validaDadosObrigatorios(obj, cursosSelecionados);
	}
	
	public ListaMensagemNegocio validaAddDocente(DocenteTurma docenteTurma, Turma obj, long idPrograma) {
		return validador.validaAddDocente(docenteTurma, obj, idPrograma);
	}
	
	public void validaRegimeLetivo(long idPrograma) throws NegocioException {
		validador.validaRegimeLetivo(idPrograma);
	}
}