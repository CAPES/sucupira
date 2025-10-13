package br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor;

import java.util.List;

import javax.inject.Inject;

import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteTurma;
import br.gov.capes.sucupira.coletaonline.dominio.Turma;
import br.gov.capes.sucupira.coletaonline.jsf.ColetaHelper;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaTipoRegimeLetivoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaTipoRegimeLetivo;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.TurmaColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ECategoriaVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ParametrosExecutorVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.Pendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ResultadoVerificacaoPendenciaObserver;

/**
 * Verificador de pendências para a categoria Turma
 * @author Jusabe Samuel
 */
public class ExecutorVerificacaoPendenciaTurma extends AbstractExecutorVerificacaoPendencia {

	@Inject
	private ColetaHelper coletaHelper;
	
	@Inject 
	private TurmaColetaDao turmaColetaDao;
	
	@Inject
	private ProgramaTipoRegimeLetivoDao programaTipoRegimeLetivoDao;
	
	@Override
	public void setParametros(ParametrosExecutorVerificacaoPendencia parametros, ResultadoVerificacaoPendenciaObserver observer) {
		this.categoria = ECategoriaVerificacaoPendencia.TURMA;
		this.parametros = parametros;
		this.observer = observer;
	}

	@Override
	public void executarVerificacao() {
		
		List<Turma> turmas = turmaColetaDao.findByPrograma(getIdPrograma(), getAnoBaseCalendario());
		
		if(isEmpty(turmas)){
			if (getIdTpSituacaoPrograma() == TipoSituacao.EM_DESATIVACAO || getIdTpSituacaoPrograma() == TipoSituacao.DESATIVADO)
				addPendenciaAviso("O programa não possui turma associada.");
			else if(getIdTpSituacaoPrograma() != TipoSituacao.SUSPENSAO_TEMPORARIA) {

				addPendenciaErro("O programa deve possuir ao menos uma turma associada.");
			}
		}else{
			
			ProgramaTipoRegimeLetivo programaTipoRegimeLetivo = programaTipoRegimeLetivoDao.findByProgramaAno(getIdPrograma(), getAnoBaseCalendario());
			
			for(Turma turma : turmas){
				
				Pendencia pendencia = criarPendencia((isEmpty(turma.getNome()) ? "Turma: < SEM NOME >" : turma.getNome().toUpperCase()), turma);

				validateDadosObrigatorios(turma, pendencia);
							
				validateDisciplina(turma, pendencia);
				
				validateRegimeLetivo(turma, programaTipoRegimeLetivo, pendencia);
				
				validateTurmaDisciplinaCurso(turma, pendencia);
				
				validateTurmaMinterDinter(turma, pendencia);
				
				validateDocentesTurma(turma, pendencia);
				
				addPendencia(pendencia);
			}
			
		}
		
	}
	
	/**
	 * Método que valida se a turma está associada a um minterdinter ativo.
	 * @param turma
	 * @param pendencia
	 */
	private void validateTurmaMinterDinter(Turma turma, Pendencia pendencia){
		if(ValidatorUtil.isNotEmpty(turma.getMinterDinter())){
			if(turma.getMinterDinter().getFim() != null && turma.getAno() > CalendarUtil.getAno(turma.getMinterDinter().getFim()))
				pendencia.addMensagemErro("O Programa Minter/Dinter associado está fora do período de vigência da turma.");
		}
	}

	/**
	 * Valida o regime letivo do turma junto ao programa
	 * @param turma
	 * @param programaTipoRegimeLetivo 
	 * @param pendencia
	 */
	private void validateRegimeLetivo(Turma turma, ProgramaTipoRegimeLetivo programaTipoRegimeLetivo, Pendencia pendencia) {
		if(isEmpty(programaTipoRegimeLetivo) || !turma.getRegimeLetivo().getTipoRegimeLetivo().equals(programaTipoRegimeLetivo.getTipoRegimeLetivo())){
			pendencia.addMensagemErro("O período letivo associado à turma é diferente do apresentado no programa para o ano base "+getAnoBaseCalendario()+".");
		}
	}

	/**
	 * Valida as disciplinas curso associadas a turma
	 * @param turma
	 * @param pendencia
	 */
	private void validateTurmaDisciplinaCurso(Turma turma, Pendencia pendencia) {
		if(isEmpty(turma.getTurmaDisciplinaCurso())){
			pendencia.addMensagemErro("É necessário que a turma possua pelo menos um curso associado.");
		}else{
			
			/* Verifica se a carga horária da turma é igual a carga horária da disciplina. */
			if(turma.getCargaHorariaDocentes() != turma.getTurmaDisciplinaCurso().get(0).getDisciplinaCurso().getCargaHoraria())
				pendencia.addMensagemErro("A carga horária da turma não corresponde ao valor definido para a Equivalência Hora-Aula/Crédito do curso selecionado");
			
			if(	turma.getTurmaDisciplinaCurso().get(0).getCurso().getEquivalenciaCreditoCargaHoraria() != 
				turma.getTurmaDisciplinaCurso().get(turma.getTurmaDisciplinaCurso().size()-1).getCurso().getEquivalenciaCreditoCargaHoraria())
				pendencia.addMensagemErro("Não é permitido associar cursos a turma com carga horária da disciplina diferente.");
		}
	}

	/**
	 * Valida os docentes da turma
	 * @param turma
	 * @param pendencia
	 */
	private void validateDocentesTurma(Turma turma, Pendencia pendencia) {
		boolean existeResponsavel = false;
		
		if(isNotEmpty(turma.getDocentesTurma())){
			for(DocenteTurma docenteTurma : turma.getDocentesTurma()){
				
				if(!coletaHelper.isExistePessoaAno(docenteTurma.getIPessoaCategoriaMembro(), getAnoBaseCalendario())){
					pendencia.addMensagemErro("O "+TipoRelacionamentoPessoa.getTipoDescricao(docenteTurma.getRelacionamento().getTipoRelacionamento().getId()).toLowerCase() +
											" " +docenteTurma.getRelacionamento().getPessoa().getNmPessoa() + " associado a turma" +
											" encontra-se inativo ou não pertence ao programa" +
											(docenteTurma.getRelacionamento().isParticipanteExterno() ? " ou não possui tipos de participação": "") + 
											" no período coletado de "+getAnoBaseCalendario()+".");
				}
				
				if(docenteTurma.isInResponsavel()){
					existeResponsavel = true;
				}
			}
		}
		
		if(!existeResponsavel){
			pendencia.addMensagemErro("A turma não possui um docente responsável.");
		}
	}

	/**
	 * Valida a disciplina presente na turma
	 * @param turma
	 * @param pendencia
	 */
	private void validateDisciplina(Turma turma, Pendencia pendencia) {
		
		int anoCalendario = getAnoBaseCalendario();
		int anoInicioDisciplina = CalendarUtil.getAno(turma.getDisciplina().getDataInclusao());
		int anoFimDisciplina = isNotEmpty(turma.getDisciplina().getDataExclusao()) ? CalendarUtil.getAno(turma.getDisciplina().getDataExclusao()) : 0;
		
		if(anoInicioDisciplina > anoCalendario || (anoFimDisciplina > 0 && anoFimDisciplina < anoCalendario)){
			pendencia.addMensagemErro("A disciplina " + turma.getDisciplina().getNome() + " associada não é vigente no período coletado de " + getAnoBaseCalendario() + ".");
		}
	}

	/**
	 * Valida os dados obrigatórios da turma
	 * @param turma
	 * @param pendencia
	 */
	private void validateDadosObrigatorios(Turma turma, Pendencia pendencia) {
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(turma.getAno(), "período", lista);
		ValidatorUtil.validateRequired(turma.getRegimeLetivo(), "Regime Letivo", lista);
		ValidatorUtil.validateRequired(turma.getDisciplina(), "Disciplina", lista);
		ValidatorUtil.validateRequired(turma.getDocentesTurma(), "Docentes", lista);
		
		if(!lista.isEmpty())
			pendencia.addMensagemErro("Há dados obrigatórios que não foram informados.");
	}

}
