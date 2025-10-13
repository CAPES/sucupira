package br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.HashSet;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.factory_negocio.facade.FacadeFabricaNegocio;
import br.gov.capes.comum.ppg_pcn.adapter.negocio.IProcessadorConcluirProposta;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.sucupira.coletaonline.dao.AreaConcentracaoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dao.DisciplinaDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteRelacionamentoCategoriaDao;
import br.gov.capes.sucupira.coletaonline.dao.LinhaPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteRelacionamentoCategoria;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaIesPeriodo;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoAlteracaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.negocio.ProgramaHelper;

/**
 * Responsável por realizar as validações das regras de negócio do processo de solicitação de 
 * início de funcionamento de um curso
 * 
 * @author Bernardo Souza
 *
 */
@Stateless
public class ProcessadorInicioFuncionamentoCurso extends ProcessadorSolicitacao<SolicitacaoCoordenador> {

	/** Responsável pelas consultas referentes ao coordenador */
	@Inject
	private PessoaDao pessoaDao;
	
	@Inject
	private ProgramaDao programaDao;
	
	@Inject
	private ProgramaInstituicaoEnsinoDao programaIesDao;
	
	/**
	 * Responsável por solicitar o funcionamento de curso pelo coordenador
	 */
	@Override
	public void solicitar(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException,ArqException {
		validate(solicitacao, true);
		
		solicitacao.setTipo(getGenericDao().findByPrimaryKey(TipoSolicitacao.class, TipoSolicitacao.INICIO_FUNCIONAMENTO_CURSO));
		solicitacao.setNumero(processadorSequencial.gerarProximoNumeroSequencial(solicitacao.getTipo()));
		solicitacao.setAno(CalendarUtil.getAnoAtual());
		solicitacao.setDataSolicitacao(new Date());
		solicitacao.setObservacao(solicitacao.getDescricao());
		
		dao.save(solicitacao);
		anexarDocumentos(solicitacao);
		
		for(SolicitacaoAlteracaoCurso s : solicitacao.getSolicitacaoAlteracaoCurso()){
			s.setSolicitacao(solicitacao);
			dao.save(s);
		}
		
		if(solicitacao.getRelacionamento().getSubPapel().getTipoPapel().isCoordenadorPrograma()) {
			alterarStatus(solicitacao, StatusSolicitacao.ENVIADA);
		} else {
			alterarStatus(solicitacao, StatusSolicitacao.AUTORIZADA);
		}
		
	}

	/**
	 * Responsável por reenviar uma solicitação de funcionamento de curso através do
	 * coordenador de programa
	 */
	@Override
	public void reEnviar(SolicitacaoCoordenador solicitacao) throws ArqException {
		validate(solicitacao, false);
		
		solicitacao.setTipo(getGenericDao().findByPrimaryKey(TipoSolicitacao.class, TipoSolicitacao.INICIO_FUNCIONAMENTO_CURSO));		
		solicitacao.setAno(CalendarUtil.getAnoAtual());
		solicitacao.setDataSolicitacao(new Date());
		solicitacao.setObservacao(solicitacao.getDescricao());
		
		dao.save(solicitacao);
		anexarDocumentos(solicitacao);
		
		for(SolicitacaoAlteracaoCurso s : solicitacao.getSolicitacaoAlteracaoCurso()){
			s.setSolicitacao(solicitacao);
			dao.save(s);
		}
		
		if(solicitacao.getRelacionamento().getSubPapel().getTipoPapel().isCoordenadorPrograma()) {
			alterarStatus(solicitacao, StatusSolicitacao.ENVIADA);
		} else {
			alterarStatus(solicitacao, StatusSolicitacao.AUTORIZADA);
		}
	}

	/**
	 * Método responsável por autorizar o funcionamento de curso
	 */
	@Override
	public void autorizar(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException {
		alterarStatus(solicitacao, StatusSolicitacao.AUTORIZADA);
		if(ValidatorUtil.isNotEmpty(getUsuarioLogado().getLogin()))
			getGenericDao().updateField(SolicitacaoCoordenador.class, solicitacao.getId(), "dsUsuarioUltimaAlteracao", getUsuarioLogado().getLogin());
		notificarUsuario(solicitacao);
	}

	/**
	 * Responsável por retornar a solicitação de funcionamento de curso
	 */
	@Override
	public void retornar(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException {
		alterarStatus(solicitacao, StatusSolicitacao.RETORNADA);
		if(ValidatorUtil.isNotEmpty(getUsuarioLogado().getLogin()))
			getGenericDao().updateField(SolicitacaoCoordenador.class, solicitacao.getId(), "dsUsuarioUltimaAlteracao", getUsuarioLogado().getLogin());
		notificarUsuario(solicitacao);
	}

	/**
	 * Responsável por recursar a solicitação de funcionamento de curso
	 */
	@Override
	public void recusar(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException {
		alterarStatus(solicitacao, StatusSolicitacao.RECUSADA);
		if(ValidatorUtil.isNotEmpty(getUsuarioLogado().getLogin()))
			getGenericDao().updateField(SolicitacaoCoordenador.class, solicitacao.getId(), "dsUsuarioUltimaAlteracao", getUsuarioLogado().getLogin());
		notificarUsuario(solicitacao);
	}

	/**
	 * Responsável por homologar a solicitação de funcionamento de curso
	 * @throws Exception 
	 */
	@Override
	public void homologar(SolicitacaoCoordenador solicitacao) throws Exception {
		
		Date dataAtual = CalendarUtil.descartarHoras(new Date());
		List<SolicitacaoAlteracaoCurso> listaParaSerExecutado = new ArrayList<>();
		
		for(SolicitacaoAlteracaoCurso solAltCurso : solicitacao.getSolicitacaoAlteracaoCurso()){
			//Se a nova data é anterior ou igual a hoje, então executa logo a solicitação.
			//Caso contrário ficará a cargo do scheduler fazer o serviço
			if(CalendarUtil.descartarHoras(solAltCurso.getNovaDataFuncionamento()).getTime() <= dataAtual.getTime()){
				listaParaSerExecutado.add(solAltCurso);
			}
		}
		
		if(!listaParaSerExecutado.isEmpty()){
			executarSolicitacao(listaParaSerExecutado);
		}

		if(ValidatorUtil.isNotEmpty(solicitacao.getPrograma().getCoordenadorPrograma()) 
				&& solicitacao.getPrograma().getSituacaoPrograma().getTipoSituacao().isEmProjeto() ){
			Date dataInicio = null;
			for(Curso cursos : solicitacao.getCursos())
				if(dataInicio == null)
					dataInicio = cursos.getNovaDataInicioFuncionamento();
				else if(dataInicio.before(cursos.getNovaDataInicioFuncionamento()))
					dataInicio = cursos.getNovaDataInicioFuncionamento();
			if(ValidatorUtil.isNotEmpty(dataInicio)){
				CoordenadorPrograma coordenador = solicitacao.getPrograma().getCoordenadorPrograma();
				getGenericDao().updateField(CoordenadorPrograma.class, coordenador.getId(), "inicioVigencia", dataInicio);
			}
		}
		
		alterarStatus(solicitacao, StatusSolicitacao.HOMOLOGADA);
		if(ValidatorUtil.isNotEmpty(getUsuarioLogado().getLogin()))
			getGenericDao().updateField(SolicitacaoCoordenador.class, solicitacao.getId(), "dsUsuarioUltimaAlteracao", getUsuarioLogado().getLogin());
		
		notificarUsuario(solicitacao);
	}
	
	public void executarSolicitacao(Collection<SolicitacaoAlteracaoCurso> solicitacoes) throws Exception{
		executarSolicitacao(solicitacoes, new ArrayList<>(Arrays.asList(new SolicitacaoAlteracaoCurso())));
	}
	
	public void executarSolicitacao(Collection<SolicitacaoAlteracaoCurso> solicitacoes, List<SolicitacaoAlteracaoCurso> solicitacaoAtual) throws Exception{
		
		HashSet<Programa> programasAfetados = new HashSet<>();
		
		List<Long> idCursos = new ArrayList<>();
		for(SolicitacaoAlteracaoCurso solAltCurso : solicitacoes) {
			idCursos.add(solAltCurso.getCurso().getId());
		}
		
		List<Curso> cursos = getDao(CursoDao.class).findById(idCursos);
		
		for(SolicitacaoAlteracaoCurso solAltCurso : solicitacoes) {

			solicitacaoAtual.set(0, solAltCurso);
			
			//Se já está em funcionamento, somente uma solicitação de mudança de data de início pode alterar a data.
			if( solAltCurso.getSolicitacao().getTipo().isInicioFuncionamentoCurso() 
					&& solAltCurso.getCurso().getSituacaoCurso().getTipoSituacao().isEmFuncionamento() ) {
				saveDataExecucaoSolicitacao(solAltCurso);
				continue;
			}
			
			Curso curso = solAltCurso.getCurso();
			
			atualizarCurso(solAltCurso.getNovaDataFuncionamento(), curso);
			
			saveDataExecucaoSolicitacao(solAltCurso);
			
			programasAfetados.add(curso.getPrograma());
			
			if(cursos.contains(curso))
				if(ValidatorUtil.isNotEmpty(cursos.get(cursos.indexOf(curso)).getIdProposta()))
					getProcessadorConcluirProposta().finalizaConclusaoProposta(solAltCurso);
			
		}
		
		if(!programasAfetados.isEmpty()){
			atualizarProgramas(programasAfetados);
		}
	}
	
	private IProcessadorConcluirProposta getProcessadorConcluirProposta(){
		return FacadeFabricaNegocio.getFabricaPcn().getProcessadorConcluirProposta();
	}

	/**
	 * Atualiza a situação do curso e a data de início do mesmo
	 * @param novaDataInicioFuncionamento
	 * @param curso
	 * @throws DAOException
	 */
	private void atualizarCurso(Date novaDataInicioFuncionamento, Curso curso) throws DAOException {
		Curso cursoDB = dao.findByPrimaryKey(curso);
		if(cursoDB.getSituacaoCurso().getTipoSituacao().getId() != TipoSituacao.EM_FUNCIONAMENTO){
			SituacaoCurso sit = new SituacaoCurso();
			sit.setCurso(cursoDB);
			sit.setTipoSituacao(new TipoSituacao(TipoSituacao.EM_FUNCIONAMENTO));
			sit.setDataCadastro(novaDataInicioFuncionamento);
			sit.setDataAlteracaoSituacao(new Date());
			save(sit);
			
			cursoDB.setSituacaoCurso(sit);
		}
		
		cursoDB.setInicioFuncionamento(novaDataInicioFuncionamento);
		
		save(cursoDB);
	}

	/**
	 * Atualiza os dados do programa a partir dos dos cursos que iniciaram
	 * @param programasAfetados
	 * @throws DAOException
	 */
	private void atualizarProgramas(Collection<Programa> programasAfetados) throws DAOException {
		for(Programa programa : programasAfetados){
			
			Programa programaDB = getGenericDao().findByPrimaryKey(programa);
			
			TipoSituacao sitacaoProgramaDeAcordoComCursos = ProgramaHelper.situacaoProgramaDeAcordoComSituacaoDosCursos(programaDB);
			
			if(programa.getSituacaoPrograma().getTipoSituacao().getId() != sitacaoProgramaDeAcordoComCursos.getId()) {			
				
				SituacaoPrograma situacaoPrograma = new SituacaoPrograma();
				situacaoPrograma.setPrograma(programaDB);
				situacaoPrograma.setDataAlteracaoSituacao(new Date());		
				situacaoPrograma.setDataCadastro(new Date());
				situacaoPrograma.setTipoSituacao(sitacaoProgramaDeAcordoComCursos);
				save(situacaoPrograma);
				
				programaDB.setSituacaoPrograma(situacaoPrograma);
				
				update(programaDB);
			}
			
			verificaEAlteraDhInicioLinhaArea(programaDB);
			verificaEAlteraDhInicioProgramaIes(programaDB);
			verificaEAlteraDhCategoriaDocente(programaDB);
			verificaEAlterarDhInicioDisciplinas(programaDB, 0);
		}
	}
	
	/**
	 * Método que atualiza as datas de início das disciplinas caso a data de início do programa tenha sido alterada para uma data posterior a data de início da disciplina atual.
	 * @param programa
	 * @throws DAOException 
	 */
	public void verificaEAlterarDhInicioDisciplinas(Programa programa, long idCurso) throws DAOException {
		Date dataInicioPrograma = programaDao.findDataInicioFuncionamento(programa.getId());
		
		List<Disciplina> disciplinas = getDao(DisciplinaDao.class).findDisciplinaByProgramaIes(null,programa.getId(),null,null,idCurso,null);
		for(Disciplina disciplina: disciplinas) {
			if(disciplina.getDataInclusao().before(dataInicioPrograma))
				getGenericDao().updateField(Disciplina.class, disciplina.getId(), "dataInclusao", dataInicioPrograma);
		}
	}

	public void verificaEAlteraDhInicioLinhaArea(Programa programa) throws DAOException {
		Date dataInicioPrograma = programaDao.findDataInicioFuncionamento(programa.getId());
		
		List<LinhaPesquisa> linhas = getDao(LinhaPesquisaDao.class).findByPrograma(programa.getId());
		for(LinhaPesquisa linha : linhas){
			if(linha.getDhInicio().before(dataInicioPrograma))
				getGenericDao().updateField(LinhaPesquisa.class, linha.getId(), "dhInicio", dataInicioPrograma);
		}
		
		List<AreaConcentracaoPrograma> areas = getDao(AreaConcentracaoProgramaDao.class).findByPrograma(programa.getId());
		for(AreaConcentracaoPrograma area : areas){
			if(area.getDataInclusao().before(dataInicioPrograma))
				getGenericDao().updateField(AreaConcentracaoPrograma.class, area.getId(), "dataInclusao", dataInicioPrograma);
		}
	}
	
	public void verificaEAlteraDhInicioProgramaIes(Programa programa) throws DAOException {
		Date dataInicioPrograma = programaDao.findDataInicioFuncionamento(programa.getId());
		
		List<ProgramaInstituicaoEnsino> listaProgIes = programaIesDao.findProgramaIesComEnderecoFisicoByPrograma(programa.getId());
		for (ProgramaInstituicaoEnsino progIes : listaProgIes) {
			if(progIes.getPeriodoAtual().getDataInclusao().before(dataInicioPrograma))
				getGenericDao().updateField(ProgramaIesPeriodo.class, progIes.getPeriodoAtual().getId(), "dataInclusao", dataInicioPrograma);
		}
	}
	
	public void verificaEAlteraDhCategoriaDocente(Programa programa) throws DAOException {
		Date dataInicioPrograma = programaDao.findDataInicioFuncionamento(programa.getId());
		
		List<DocenteRelacionamentoCategoria> listaDocente = getDao(DocenteRelacionamentoCategoriaDao.class).buscaDocentesComProgramaInstituicao(CalendarUtil.getAno(programa.getDataCadastro()), programa.getId(), null, 0, 0, null);
		for (DocenteRelacionamentoCategoria docente : listaDocente) {
			if(docente.getDtInicio().before(dataInicioPrograma))
				getGenericDao().updateField(DocenteRelacionamentoCategoria.class, docente.getId(), "dt_inicio", dataInicioPrograma);
		}
	}

	/**
	 * Responsável por enviar um email de notificação ao coordenador de programa
	 */
	@Override
	protected void notificarUsuario(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException {
		String conteudo = 
				"Caro Solicitante,<br><br>" +
						"Sua solicitação de início de funcionamento de curso, com os seguintes dados:<br><br>" +
						"Instituição de Ensino: <b>" + solicitacao.getIes().getNmPessoa() + "</b><br>" +
						"Programa: <b>" + solicitacao.getPrograma().getDescricao() + "</b><br>" +
						"Cursos: <b>" + solicitacao.getDescricaoCursos() + "</b><br>" +
						"Data da Solicitação: <b>" + StringUtil.formataData(solicitacao.getDataSolicitacao()) + "</b><br>" +
						"Justificativa: <b>" + solicitacao.getDescricao() + "</b><br><br>" +
						"foi analisada por <b>" + pessoaDao.findNomeByIdentificador(solicitacao.getUsuarioUltimaAlteracao()) + 
						"</b>, no dia <b>" + StringUtil.formataData(new Date()) + "</b>, na qual " +
						"apresenta a situação atual de <b>" + solicitacao.getStatus().getDescricao() + "</b>.";
		
		
		CorreioEletronico ce = getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(solicitacao.getRelacionamento().getSubPapel().getPessoa().getId());
		String contato = ce.getDsCorreioEletronico();
		
		enviarEmail(contato, "Solicitação de Início de Funcionamento de Curso", conteudo);
	}

	/**
	 * Responsável por validar as regras de negócio que envolve a solicitação
	 * 
	 * @param solicitacao
	 * @param cadastro
	 * @throws NegocioException
	 * @throws DAOException 
	 */
	private void validate(SolicitacaoCoordenador solicitacao, boolean cadastro) throws NegocioException, DAOException{
		if(ValidatorUtil.isEmpty(solicitacao.getSolicitacaoAlteracaoCurso()))
			throw new NegocioException("É necessário informar no mínimo um curso para a solicitação.");
		
		if(cadastro) {
			for (Curso c : solicitacao.getPrograma().getCursos()) {
				if(c.isSelecionado() && dao.existeSolicitacaoInicioFuncionamento(c.getId()))
					throw new NegocioException("Não é possível solicitar registro de funcionamento de início do curso: " + c.getNome() +
							". Este curso possui uma solicitação pendente.");
			}
		}
	}
	
}
	