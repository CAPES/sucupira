package br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor;

import java.util.HashSet;
import java.util.List;

import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.Idioma;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoProgramaCurso;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaIdiomaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaTipoRegimeLetivoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaTipoRegimeLetivo;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.AreaConcentracaoProgramaColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.ProgramaColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ECategoriaVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ParametrosExecutorVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.Pendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ResultadoVerificacaoPendenciaObserver;

/**
 * Verificador de pendências para a categoria de programa
 * @author Jusabe Samuel
 */
public class ExecutorVerificacaoPendenciaPrograma extends AbstractExecutorVerificacaoPendencia {

	@Inject
	private ProgramaColetaDao programaColetaDao;
	
	@Inject
	private ProgramaTipoRegimeLetivoDao programaTipoRegimeLetivoDao;
	
	@Inject
	private ProgramaIdiomaDao programaIdiomaDao;
	
	@Inject
	private AreaConcentracaoProgramaColetaDao areaConcentracaoProgramaColetaDao;
	
	@Override
	public void setParametros(ParametrosExecutorVerificacaoPendencia parametros, ResultadoVerificacaoPendenciaObserver observer) {
		this.categoria = ECategoriaVerificacaoPendencia.PROGRAMA;
		this.parametros = parametros;
		this.observer = observer;
	}
	
	@Override
	public void executarVerificacao() {
		
		Pendencia pendencia = criarPendencia();
		
		validatePrograma(pendencia);

		validateCursos(pendencia);
		
		addPendencia(pendencia);
	}

	/**
	 * Valida os dados do programa
	 * @param info
	 * @param programa
	 * @param pendencia
	 * @throws DAOException
	 */
	private void validatePrograma(Pendencia pendencia) {
		
		Programa programa = parametros.getPrograma();
		
		validateTipoRegimeLetivo(pendencia, programa);
		
		String nomeProgramaIngles = programaIdiomaDao.findNomeByProgramaIdioma(programa.getId(), Idioma.IDIOMA_INGLES);
		if(isEmpty(nomeProgramaIngles))
			pendencia.addMensagemErro("É necessário informar o nome do programa em inglês.");
		
		/* Verifica se possui uma instituição principal. */
		if(!programaColetaDao.existeIesPrincipal(programa.getId()))
			pendencia.addMensagemErro("Para programas em rede, é necessário informar uma instituição de ensino como principal.");
	}

	/**
	 * Valida se o programa possui algum tipo de regime letivo e se o mesmo continua válido
	 * @param pendencia
	 * @param programa
	 */
	private void validateTipoRegimeLetivo(Pendencia pendencia, Programa programa) {
		ProgramaTipoRegimeLetivo programaTipoRegimeLetivo = programaTipoRegimeLetivoDao.findByProgramaAno(programa.getId(), getAnoBaseCalendario());
		if(isEmpty(programaTipoRegimeLetivo)){
			pendencia.addMensagemErro("O programa não possui regime letivo para o ano base "+getAnoBaseCalendario()+".");
		}else{
			if(isNotEmpty(programaTipoRegimeLetivo.getTipoRegimeLetivo().getDataFim())){
				pendencia.addMensagemErro("O regime letivo associado ao programa é inválido.");
			}
		}
	}
	
	/**
	 * Valida os dados contidos no curso
	 * @param info
	 * @param programa
	 * @param pendencia
	 */
	private void validateCursos(Pendencia pendencia) {
		
		List<Curso> cursos = programaColetaDao.findCursosByPrograma(getIdPrograma(), getAnoBaseCalendario());
		
		if(isEmpty(cursos)){
			
			pendencia.addMensagemErro("É necessário informar ao menos um curso associado ao programa.");
		
		}else{
			
			validateCamposObrigatoriosCurso(cursos, pendencia);
			validateGrauAcademicoCurso(cursos, pendencia);
			validateAreaConcentracaoCurso(parametros.getPrograma(), cursos, pendencia);
			
		}
	}

	/**
	 * Valida os níveis associados ao cursos do programa
	 * @param cursos
	 * @param pendencia
	 */
	private void validateGrauAcademicoCurso(List<Curso> cursos, Pendencia pendencia) {
		
		HashSet<GrauAcademico> grausCurso = new HashSet<GrauAcademico>();
		
		for(Curso curso : cursos){
			
			if(!grausCurso.add(curso.getGrauAcademico())){
				pendencia.addMensagemAviso(	"Existem cursos associados ao programa com o mesmo nível. Por favor, " +
											"entre em contato com a CAPES para regularização do cadastro destes cursos.");
			}
			
			if(!curso.getGrauAcademico().isMestradoOrDoutorado()){
				pendencia.addMensagemErro(	"O nível do curso " + curso.getDescricao().toUpperCase() +
											" deve ser mestrado(acadêmico ou profissional) ou doutorado(acadêmico ou profissional).");
			}
			
		}
		
		GrauAcademico grauMestradoAcademico = new GrauAcademico(GrauAcademico.MESTRADO_ACADEMICO);
		GrauAcademico grauMestradoProfissional = new GrauAcademico(GrauAcademico.MESTRADO_PROFISSIONAL);
		GrauAcademico grauDoutoradoAcademico = new GrauAcademico(GrauAcademico.DOUTORADO);
		GrauAcademico grauDoutoradoProfissional = new GrauAcademico(GrauAcademico.DOUTORADO_PROFISSIONAL);

		
		if(grausCurso.contains(grauMestradoProfissional) && grausCurso.contains(grauMestradoAcademico)){
			pendencia.addMensagemErro(	"Existem dois cursos de mestrado (acadêmico e profissional) informados. " +
										"Por favor, entre em contato com a CAPES para regularização do cadastro destes cursos.");
		}

		if (grausCurso.contains(grauDoutoradoAcademico) && grausCurso.contains(grauDoutoradoProfissional))
			pendencia.addMensagemErro(	"Existem dois cursos de doutorado (acadêmico e profissional) informados. " +
					"Por favor, entre em contato com a CAPES para regularização do cadastro destes cursos.");
	}

	/**
	 * Valida se as áreas de concentração presentes no curso
	 * @param cursos
	 * @param pendencia
	 */
	private void validateAreaConcentracaoCurso(Programa programa, List<Curso> cursos, Pendencia pendencia) {
		
		HashSet<AreaConcentracaoPrograma> areasPrograma = areaConcentracaoProgramaColetaDao.findAreasConcentracaoByPrograma(getIdPrograma(), getAnoBaseCalendario(), false);
		
		for (AreaConcentracaoPrograma areaPrograma : areasPrograma) {
			if(!CalendarUtil.isOrdemTemporal(programa.getDataInicioFuncionamento(), areaPrograma.getDataInclusao(), true))
				pendencia.addMensagemAviso("A data de início da área de concentração \'" + areaPrograma.getNome() + "\' deve ser maior ou igual a data de início do programa.");
		}
		
		for(Curso curso : cursos){
			
			/* Verifica se as áreas de concentração associadas ao curso ainda pertencem ao programa. */
			for(AreaConcentracaoProgramaCurso areaCurso : curso.getAreaConcentracaoProgramaCurso()){
				if(areasPrograma.contains(areaCurso.getAreaConcentracaoPrograma().getId())){
					pendencia.addMensagemAviso(	"A área de concentração " + areaCurso.getAreaConcentracaoPrograma().getNome().toUpperCase() +
												" associada ao curso " + curso.getDescricao().toUpperCase() + 
												" não pertence ao programa ou não está vigente para o ano da coleta.");
				}
			}
			
		}
	}

	/**
	 * Verifica os dados obrigatórios dos cursos.
	 * @param cursos
	 * @param pendencia
	 */
	private void validateCamposObrigatoriosCurso(List<Curso> cursos, Pendencia pendencia) {
		
		for(Curso curso : cursos){
			ListaMensagens lista = new ListaMensagens();

			ValidatorUtil.validateRequired(curso.getNome(), "Nome", lista);
			ValidatorUtil.validateRequired(curso.getGrauAcademico(), "Nível", lista);
			ValidatorUtil.validateRequired(curso.getSituacaoCurso(), "Situação", lista);
			
			if(	curso.getCreditosDisciplinas() == null || curso.getCreditosTrabConclusao() == null || 
				curso.getCreditosOutros() == null || curso.getEquivalenciaCreditoCargaHoraria() == null){
				lista.addErro("Campos de preenchimento obrigatório faltantes.");
			}
			
			if(!lista.isEmpty()){
				pendencia.addMensagemErro("Há dados obrigatórios do(s) curso(s) associado(s) ao programa que devem ser preenchidos.");
				break;
			}
		}
	}
}
