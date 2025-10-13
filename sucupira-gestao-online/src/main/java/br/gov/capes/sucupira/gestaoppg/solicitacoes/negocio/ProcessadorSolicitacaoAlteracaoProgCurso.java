package br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio;

import java.sql.SQLSyntaxErrorException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.email.MailBody;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoAlteracaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoAlteracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.HistoricoSolicitacaoDao;

/**
 * Responsável por realizar as validações das regras de negócio de alteração de programa/curso
 * 
 * @author Igor Linnik
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorSolicitacaoAlteracaoProgCurso extends ProcessadorSolicitacao<SolicitacaoCoordenador>{
	
	/** Responsável pelas consultas de referentes ao histórico de solicitações */
	@Inject
	private HistoricoSolicitacaoDao historicoDao;
	
	/** Responsável pelas consultas de coordenador */
	@Inject
	private PessoaDao pessoaDao;
	
	@Inject
	protected ProcessadorInicioFuncionamentoCurso processadorInicioCurso;
	
	/**
	 * Responsável por realizar a solicitação de Alteração do Programa/Curso
	 * 
	 * @param solicitacao
	 * @throws DAOException 
	 * @throws NegocioException 
	 * @throws SQLSyntaxErrorException 
	 */
	public void solicitar(SolicitacaoCoordenador solicitacao) throws DAOException, NegocioException{
		validate(solicitacao);
		
		solicitacao.setTipo(getGenericDao().findByPrimaryKey(solicitacao.getTipo()));
		solicitacao.setNumero(processadorSequencial.gerarProximoNumeroSequencial(solicitacao.getTipo()));
		solicitacao.setAno(CalendarUtil.getAnoAtual());
		solicitacao.setDataSolicitacao(new Date());
		solicitacao.setObservacao(solicitacao.getDescricao());
		
		dao.save(solicitacao);
		anexarDocumentos(solicitacao);
		
		if(solicitacao.getTipo().isMudancaNomePrograma())
			gerarSolicitacaoAlteracaoNomePrograma(solicitacao);
		else if(solicitacao.getTipo().isMudancaNomeCurso())
			gerarSolicitacaoAlteracaoNomeCurso(solicitacao);
		else if(solicitacao.getTipo().isMudancaDataCurso())
			gerarSolicitacaoAlteracaoDataCurso(solicitacao);
		
		if(solicitacao.getRelacionamento().getSubPapel().getTipoPapel().isCoordenadorPrograma()) {
			alterarStatus(solicitacao, StatusSolicitacao.ENVIADA);
		} else {
			alterarStatus(solicitacao, StatusSolicitacao.AUTORIZADA);
		}
	}
	
	/**
	 * Salva uma solicitação de Alteração do Nome do Programa
	 * 
	 * @param solicitacao
	 * @throws NegocioException
	 * @throws DAOException
	 */
	private void gerarSolicitacaoAlteracaoNomePrograma(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException {
		SolicitacaoAlteracaoPrograma solAltProg = new SolicitacaoAlteracaoPrograma();
		solAltProg.setNomeNovoPrograma(solicitacao.getPrograma().getNovoNome());
		solAltProg.setNomeAntigoPrograma(solicitacao.getPrograma().getNome());
		solAltProg.setNovaAreaConhecimento(null);
		solAltProg.setPrograma(solicitacao.getPrograma());
		solAltProg.setAreaAntiga(solicitacao.getPrograma().getAreaConhecimento());		
		solAltProg.setSolicitacao(solicitacao);
		dao.save(solAltProg);
	}
	
	/**
	 * Salva uma solicitação de Alteração do Nome do Curso
	 * 
	 * @param solicitacao
	 * @throws NegocioException
	 * @throws DAOException
	 */
	private void gerarSolicitacaoAlteracaoNomeCurso(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException {		
		for(Curso c : solicitacao.getPrograma().getCursos()){		
			if(c.isSelecionado()){
				SolicitacaoAlteracaoCurso solAltCurso = new SolicitacaoAlteracaoCurso();
				solAltCurso.setNomeNovoCurso(c.getNovoNome());
				solAltCurso.setNomeAntigoCurso(c.getNome());
				solAltCurso.setNovaDataFuncionamento(null);
				solAltCurso.setCurso(c);
				solAltCurso.setSolicitacao(solicitacao);
				dao.save(solAltCurso);
			}
		}
	}
	
	/**
	 * Salva uma solicitação de Alteração da Data de Ínicio do Curso
	 * 
	 * @param solicitacao
	 * @throws NegocioException
	 * @throws DAOException
	 */
	private void gerarSolicitacaoAlteracaoDataCurso(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException {		
		for(Curso c : solicitacao.getPrograma().getCursos()){
			if(c.isSelecionado()){
				SolicitacaoAlteracaoCurso solAltCurso = new SolicitacaoAlteracaoCurso();
				solAltCurso.setNomeNovoCurso(null);
				solAltCurso.setNovaDataFuncionamento(c.getNovaDataInicioFuncionamento());
				solAltCurso.setAntigaDataFuncionamento(c.getInicioFuncionamento());
				solAltCurso.setCurso(c);
				solAltCurso.setSolicitacao(solicitacao);
				dao.save(solAltCurso);
			}
		}
	}
	
	/**
	 * Responsável por reenviar a solicitação de Alteração do Programa/Curso
	 * 
	 * @param solicitacao
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public void reEnviar(SolicitacaoCoordenador solicitacao) throws DAOException, NegocioException{
		String justificativa = solicitacao.getDescricao();
		String usuario = solicitacao.getUsuarioUltimaAlteracao();
		
		solicitacao.setObservacao(solicitacao.getDescricao());
		
		if(solicitacao.getTipo().isMudancaNomePrograma())
			reEnviarSolicitacaoAlteracaoNomePrograma(solicitacao);
		else if(solicitacao.getTipo().isMudancaNomeCurso())
			reEnviarSolicitacaoAlteracaoNomeCurso(solicitacao);
		else if(solicitacao.getTipo().isMudancaDataCurso())
			reEnviarSolicitacaoAlteracaoDataCurso(solicitacao);
		
		solicitacao.setDescricao(justificativa);
		solicitacao.setUsuarioUltimaAlteracao(usuario);
		
		if(solicitacao.getRelacionamento().getSubPapel().getTipoPapel().isCoordenadorPrograma())
			alterarStatus(solicitacao, StatusSolicitacao.ENVIADA);
		else
			alterarStatus(solicitacao, StatusSolicitacao.AUTORIZADA);
		
		dao.update(solicitacao);
		anexarDocumentos(solicitacao);
	}
	
	/**
	 * Reenvia uma solicitação de Alteração do Nome do Programa
	 * 
	 * @param solicitacao
	 * @throws DAOException
	 */
	private void reEnviarSolicitacaoAlteracaoNomePrograma(SolicitacaoCoordenador solicitacao) throws DAOException {
		solicitacao.getSolicitacaoAlteracaoPrograma().setNomeNovoPrograma(solicitacao.getPrograma().getNovoNome());
		update(solicitacao.getSolicitacaoAlteracaoPrograma());
	}
	
	/**
	 * Reenvia uma solicitação de Alteração do Nome do Curso
	 * 
	 * @param solicitacao
	 * @throws DAOException
	 */
	private void reEnviarSolicitacaoAlteracaoNomeCurso(SolicitacaoCoordenador solicitacao) throws DAOException {
		for(SolicitacaoAlteracaoCurso solAltCurso : solicitacao.getSolicitacaoAlteracaoCurso()){
			for(Curso curso : solicitacao.getPrograma().getCursos()){
				if(curso.getId() == solAltCurso.getCurso().getId()){
					solAltCurso.setNomeNovoCurso(curso.getNovoNome());
					update(solAltCurso);
					break;
				}
			}
		}
	}
	
	/**
	 * Reenvia uma solicitação de Alteração da Data de Ínicio do Curso
	 * 
	 * @param solicitacao
	 * @throws DAOException
	 */
	private void reEnviarSolicitacaoAlteracaoDataCurso(SolicitacaoCoordenador solicitacao) throws DAOException {
		for(SolicitacaoAlteracaoCurso solAltCurso : solicitacao.getSolicitacaoAlteracaoCurso()){
			for(Curso curso : solicitacao.getPrograma().getCursos()){
				if(curso.getId() == solAltCurso.getCurso().getId()){
					solAltCurso.setNovaDataFuncionamento(curso.getNovaDataInicioFuncionamento());
					update(solAltCurso);
					break;
				}
			}
		}
	}
	
	/**
	 * Responsável por autorizar a solicitação de alteração do curso/programa
	 * 
	 * @param solicitacao
	 * @throws DAOException
	 */
	public void autorizar(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException{
		alterarStatus(solicitacao, StatusSolicitacao.AUTORIZADA);
		notificarUsuario(solicitacao);
	}
	
	/**
	 * Responsável por retornar a solicitação de alteração do curso/programa
	 * 
	 * @param solicitacao
	 * @throws DAOException
	 */
	public void retornar(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException{
		alterarStatus(solicitacao, StatusSolicitacao.RETORNADA);
		notificarUsuario(solicitacao);
	}
	
	
	/**
	 * Responsável por retornar a solicitação de alteração do curso/programa para o 
	 * coordenador de área de avaliação
	 * 
	 * @param solicitacao
	 * @throws DAOException
	 */
	public void retornarParaCoordenadorAreaAvaliacao(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException{
		alterarStatus(solicitacao, StatusSolicitacao.AGUARDANDO_HOMOLOGACAO_AREA_AVALIACAO);
		notificarUsuario(solicitacao);
	}
	
	/**
	 * Responsável por recusar a solicitação de alteração do curso/programa
	 * 
	 * @param solicitacao
	 * @throws DAOException
	 */
	public void recusar(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException{
		alterarStatus(solicitacao, StatusSolicitacao.RECUSADA);
		notificarUsuario(solicitacao);
	}
	
	/**
	 * Responsável por enviar a solicitação para análise do coordenador de área de avaliação
	 * 
	 * @param solicitacao
	 * @throws DAOException
	 */
	public void enviarParaAnaliseCoordenadorAreaAvaliacaoPrograma(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException{
		alterarStatus(solicitacao, StatusSolicitacao.AGUARDANDO_HOMOLOGACAO_AREA_AVALIACAO);
		notificarUsuario(solicitacao);
	}
	
	/**
	 * Responsável por enviar a solicitação para análise do coordenador de área de avaliação
	 * 
	 * @param solicitacao
	 * @throws DAOException
	 */
	public void enviarParaCapesHomologarMudancaNome(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException {
		alterarStatus(solicitacao, StatusSolicitacao.HOMOLOGADO_AREA_AVALIACAO);
		notificarUsuario(solicitacao);
	}
	
	/**
	 * Responsável realizar a homologação de alteração do curso/programa
	 * 
	 * @return
	 * @throws Exception 
	 */
	public void homologar(SolicitacaoCoordenador solicitacao) throws Exception{
		if(solicitacao.getTipo().isMudancaNomePrograma())
			homologarSolicitacaoAlteracaoNomePrograma(solicitacao);
		else if(solicitacao.getTipo().isMudancaNomeCurso())
			homologarSolicitacaoAlteracaoNomeCurso(solicitacao);
		else if(solicitacao.getTipo().isMudancaDataCurso())
			homologarSolicitacaoAlteracaoDataCurso(solicitacao);
		
		if (!solicitacao.getTipo().isMudancaDataCurso())
			anexarDocumentos(solicitacao);
		
		alterarStatus(solicitacao, StatusSolicitacao.HOMOLOGADA);
		notificarUsuario(solicitacao);
	}
	
	/**
	 * Homologa uma solicitação de Alteração do Nome do Programa
	 * 
	 * @param solicitacao
	 * @throws DAOException
	 */
	private void homologarSolicitacaoAlteracaoNomePrograma(SolicitacaoCoordenador solicitacao) throws DAOException {
		Programa programa = getGenericDao().findByPrimaryKey(solicitacao.getPrograma());
		programa.setNome(solicitacao.getSolicitacaoAlteracaoPrograma().getNomeNovoPrograma());
		update(programa);
	}
	
	/**
	 * Homologa uma solicitação de Alteração do Nome do Curso
	 * 
	 * @param solicitacao
	 * @throws DAOException
	 */
	private void homologarSolicitacaoAlteracaoNomeCurso(SolicitacaoCoordenador solicitacao) throws DAOException {
		for(SolicitacaoAlteracaoCurso solAltCurso : solicitacao.getSolicitacaoAlteracaoCurso()){
			Curso c = getGenericDao().findByPrimaryKey(solAltCurso.getCurso());
			c.setNome(solAltCurso.getNomeNovoCurso());
			update(c);
		}
	}
	
	/**
	 * Homologa uma solicitação de Alteração da Data de Ínicio do Curso
	 * 
	 * @param solicitacao
	 * @throws Exception 
	 */
	private void homologarSolicitacaoAlteracaoDataCurso(SolicitacaoCoordenador solicitacao) throws Exception {
		Date dataAtual = CalendarUtil.descartarHoras(new Date());
		List<SolicitacaoAlteracaoCurso> listaParaSerExecutado = new ArrayList<>();
		for(SolicitacaoAlteracaoCurso solAltCurso : solicitacao.getSolicitacaoAlteracaoCurso()){
			//Se a nova data é anterior ou igual a hoje, então executa logo a solicitação.
			//Caso contrário ficará a cargo do scheduler fazer o serviço
			if(CalendarUtil.descartarHoras(solAltCurso.getNovaDataFuncionamento()).getTime() <= dataAtual.getTime()){
				listaParaSerExecutado.add(solAltCurso);
			}
		}
		
		configuraInicioVigenciaCoordenador(solicitacao);
		
		if(!listaParaSerExecutado.isEmpty()){
			executarSolicitacaoAlteracaoDataCurso(listaParaSerExecutado);
		}
	}
	
	/**
	 * Configura a data de início do coordenador.
	 * @param solicitacao
	 * @param dataFuncionamento
	 * @throws DAOException
	 */
	private void configuraInicioVigenciaCoordenador(SolicitacaoCoordenador solicitacao) throws DAOException {

		/*Busca por datas dos cursos que não estão na solicitação.
		 * A data do início da vigência será a mais antiga entre
		 * as dadas dos cursos que não estão na solicitação e as datas dos cursos que estão na solicitação */
		Date dataCursoAtivo = null;
		List<Curso> cursosAtivos = getDao(CursoDao.class).findAtivosByPrograma(solicitacao.getPrograma().getId(), true);
		for(Curso c :cursosAtivos) {
			if(!solicitacao.getCursos().contains(c)) {
				if(dataCursoAtivo == null || dataCursoAtivo.after(c.getInicioFuncionamento()))
					dataCursoAtivo = c.getInicioFuncionamento();
			}
		}
		
		Date dataConsultaCoordenador = dataCursoAtivo;
		Date novaDataInicioFuncionamento = null;
		for(Curso c : solicitacao.getCursos()) {
			if(novaDataInicioFuncionamento == null || novaDataInicioFuncionamento.after(c.getNovaDataInicioFuncionamento()))
				novaDataInicioFuncionamento = c.getNovaDataInicioFuncionamento();
			if(c.getInicioFuncionamento() != null && (dataConsultaCoordenador == null || dataConsultaCoordenador.after(c.getInicioFuncionamento())))
				dataConsultaCoordenador = c.getInicioFuncionamento();
		}
		
		List<CoordenadorPrograma> coordenadorList = getDao(CoordenadorProgramaDao.class)
				.findCoordenadorByProgramaPeriodo(solicitacao.getPrograma().getId(), solicitacao.getIes().getId(), dataConsultaCoordenador, null, false);
		CoordenadorPrograma coordenador = coordenadorList.get(0);
		for(CoordenadorPrograma c : coordenadorList) {
			if(c.getInicioVigencia().after(coordenador.getInicioVigencia()))
				coordenador = c;
		}
		

		
		if(ValidatorUtil.isNotEmpty(novaDataInicioFuncionamento)){
			if(dataCursoAtivo != null) {
				if(dataCursoAtivo.before(coordenador.getInicioVigencia()))
					return;
				if(dataCursoAtivo.before(novaDataInicioFuncionamento))
					novaDataInicioFuncionamento = dataCursoAtivo;
			}
			
			getGenericDao().updateField(CoordenadorPrograma.class, coordenador.getId(), "inicioVigencia", novaDataInicioFuncionamento);
		}
	}
	
	/**
	 * Realiza a execução da operação da Solicitação de alteracao de data
	 * @param solicitacoes
	 * @throws Exception 
	 */
	public void executarSolicitacaoAlteracaoDataCurso(Collection<SolicitacaoAlteracaoCurso> solicitacoes) throws Exception{
		List<SolicitacaoAlteracaoCurso> cursosEmProjeto = new ArrayList<>();
		List<SolicitacaoAlteracaoCurso> cursosEmFuncionamento = new ArrayList<>();
		for(SolicitacaoAlteracaoCurso solAltCurso : solicitacoes){
			if(solAltCurso.getCurso().getSituacaoCurso().getTipoSituacao().isEmProjeto())
				cursosEmProjeto.add(solAltCurso);
			else
				cursosEmFuncionamento.add(solAltCurso);
		}
		
		//Para os cursos EM_PROJETO, realiza a mesma funcionalidade de ProcessadorInicioCurso,
		//criando o docentes, área de concentração, linhas e disciplinas.
		if(ValidatorUtil.isNotEmpty(cursosEmProjeto))
			processadorInicioCurso.executarSolicitacao(cursosEmProjeto);
		
		
		for(SolicitacaoAlteracaoCurso solAltCurso : cursosEmFuncionamento){			
			Curso c = getGenericDao().findByPrimaryKey(solAltCurso.getCurso());
			c.setInicioFuncionamento(solAltCurso.getNovaDataFuncionamento());
			SituacaoCurso sit = c.getSituacaoCurso();
			sit.setDataCadastro(solAltCurso.getNovaDataFuncionamento());
			sit.setDataAlteracaoSituacao(new Date());
			save(sit);			
			c.setSituacaoCurso(sit);
			
			solAltCurso.setCurso(c);
			save(solAltCurso.getCurso());
			saveDataExecucaoSolicitacao(solAltCurso);
			
			Programa programa = solAltCurso.getCurso().getPrograma();
			processadorInicioCurso.verificaEAlteraDhInicioLinhaArea(programa);
			processadorInicioCurso.verificaEAlteraDhInicioProgramaIes(programa);
			processadorInicioCurso.verificaEAlterarDhInicioDisciplinas(programa, solAltCurso.getCurso().getId());
			
		}
	}
	
	/**
	 * Responsável por validar as regras de negócio referentes a alteração de programa programa/curso
	 * 
	 * @param solicitacao
	 * @throws NegocioException
	 * @throws DAOException
	 */
	private void validate(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException{
		
		for(Curso c : solicitacao.getPrograma().getCursos()){
			if (!solicitacao.getTipo().isMudancaNomePrograma() && c.isSelecionado() && c.getSituacaoCurso().getTipoSituacao().getId() == TipoSituacao.EM_DESATIVACAO) {
				throw new NegocioException("Não é possível fazer solicitação de alteração de nome para este programa, " +
						", pois o curso "+c.getDescricao() +" está em processo de desativação.");
			}
		}
		
		
		if(solicitacao.getTipo().isMudancaNomePrograma() &&
			!historicoDao.isPermiteNovaSolicitarNovoNome(solicitacao.getPrograma().getId(),null)){
			throw new NegocioException("Não é possível fazer solicitação de alteração de nome para este programa, " +
				"pois o mesmo ainda possui uma solicitação de alteração de nome pendente.");
		}
		else if(solicitacao.getTipo().isMudancaNomeCurso()){
			for(Curso c : solicitacao.getPrograma().getCursos()){
				if(c.isSelecionado())
					if(!historicoDao.isPermiteSolicitarNomeCurso(c.getId()))
						throw new NegocioException("Não é possível solicitar alteração de nome para o curso: " + c.getDescricao() + 
							". Este curso possui uma solicitação de mudança de nome pendente.");
			}
		}
		else if(solicitacao.getTipo().isMudancaDataCurso()){
			for(Curso c : solicitacao.getPrograma().getCursos()){
				if(c.isSelecionado()){
					if(!historicoDao.isPermiteSolicitarDataCurso(c.getId()))
						throw new NegocioException("Não é possível solicitar alteração de data para o curso: " + c.getDescricao() + 
							". Este curso possui uma solicitação de mudança de data pendente.");

					if (c.getSituacaoCurso().getTipoSituacao().getId() != TipoSituacao.EM_FUNCIONAMENTO && c.getSituacaoCurso().getTipoSituacao().getId() != TipoSituacao.PROJETO)
						throw new NegocioException("Não é possível solicitar mudança de data de início do curso, pois não foi selecionado nenhum curso que estivesse em funcionamento ou em projeto no programa.");
				}
			}
		}		
	}
	
	/**
	 * Responsável por enviar um email de notificação ao Coordenador de Programa
	 * 
	 * @param solicitacao
	 * @throws DAOException 
	 */
	protected void notificarUsuario(SolicitacaoCoordenador solicitacao) throws DAOException{
		String conteudo = 
			"Caro solicitante,<br><br>" +
			"Sua solicitação de "+ solicitacao.getTipo().getDescricao().toLowerCase() + 
			", com os seguintes dados:<br><br>" +
			"Instituição de Ensino: <b>" + solicitacao.getIes().getNmPessoa() + "</b><br>" +
			"Programa: <b>" + solicitacao.getPrograma().getDescricao() + "</b><br>" +
			"Cursos: <b>" + solicitacao.getDescricaoCursos() + "</b><br>" +
			"Data da Solicitação: <b>" + StringUtil.formataData(solicitacao.getDataSolicitacao()) + "</b><br>" +
			"Justificativa: <b>" + solicitacao.getDescricao() + "</b><br><br>" +
			"foi analisada por <b>" + pessoaDao.findNomeByIdentificador(solicitacao.getUsuarioUltimaAlteracao()) + 
			"</b>, no dia <b>" + StringUtil.formataData(new Date()) + "</b>, na qual " +
			"apresenta a situação atual de <b>" + solicitacao.getStatus().getDescricao() + "</b>.";
		
		MailBody mailBody = new MailBody();
		
		CorreioEletronico ce = getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(solicitacao.getRelacionamento().getSubPapel().getPessoa().getId());
		String contato = ce.getDsCorreioEletronico();
		
		mailBody.setEmail(contato);
		mailBody.setAssunto("Solicitação de " + solicitacao.getTipo().getDescricao());    
		mailBody.setMensagem(conteudo);
		serviceEmail.send(mailBody);		
	}

}
