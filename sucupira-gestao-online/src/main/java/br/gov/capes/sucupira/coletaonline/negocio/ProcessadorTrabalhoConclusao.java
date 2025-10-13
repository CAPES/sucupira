package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.inject.Inject;

import org.hibernate.exception.ConstraintViolationException;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.cadastropessoas.exceptions.FalhaDeValidacao;
import br.gov.capes.cadastropessoas.exceptions.FalhaDominio;
import br.gov.capes.cadastropessoas.exceptions.MensagemErro;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.TituloPessoaFisicaDao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.corporativo.service.ServicoPessoa;
import br.gov.capes.discentelegado.dominio.DiscenteLegado;
import br.gov.capes.sucupira.coletaonline.dao.AtividadeAtuacaoDao;
import br.gov.capes.sucupira.coletaonline.dao.AutorProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.BancaExaminadoraDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteSituacaoCursoDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteSituacaoDao;
import br.gov.capes.sucupira.coletaonline.dao.EgressoDao;
import br.gov.capes.sucupira.coletaonline.dao.MembroProjetoDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoFinanciadorDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoOrientadorDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.AtividadeAtuacao;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.BancaExaminadora;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteIes;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacaoCurso;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.MembroProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoFinanciador;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoOrientador;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoProducao;
import br.gov.capes.sucupira.coletaonline.integracaodiscentelegado.ServicoDiscenteLegado;
import br.gov.capes.sucupira.coletaonline.validador.TrabalhoConclusaoValidador;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.StatusMigracaoNotificacao;

/**
 * Responsável por realizar as validações das regras de negócio que envolve trabalho de conlusão
 * 
 * @author Thiago Adelino
 *
 */

@Stateless
public class ProcessadorTrabalhoConclusao extends ProcessadorEntidadeRelacionamento{

	@Inject
	private TrabalhoConclusaoDao trabalhoConclusaoDao;
	
	/** Realiza a manipulação de arquivos */
	@Inject
	private EnvioArquivoService service;
	
	/** Realiza as validações de regra referente a Discente */
	@Inject
	private ProcessadorDiscente processadorDiscente;

    @Inject
    private ProcessadorEgresso processadorEgresso;
	
	/** Realiza a sincronia o Discente no sucupira com o Discente no legado*/
	@Inject
	private ServicoDiscenteLegado servicoDiscenteLegado;
	
	/** Representa o serviço pessoa */
	@Inject
	private ServicoPessoa servicoPessoa;
	
	@EJB
	private ProcessadorProducao processadorProducao;
	
	@Inject
	private DiscenteSituacaoCursoDao discenteSituacaoDao;
	
	@Inject
	private TrabalhoConclusaoValidador validador;
	
	
	/**
	 * Responsável por cadastrar ou alterar um {@link TrabalhoConclusao}
	 * @param trabalho
	 * @param discenteAutor
	 * @param orientador
	 * @throws DAOException
	 * @throws NegocioException
	 * @throws ArqException
	 */
	public void cadastrarTrabalhoConclusao(TrabalhoConclusao trabalho, Discente discenteAutor, TrabalhoConclusaoOrientador orientador) throws DAOException, NegocioException, ArqException{
		
		boolean alteracao = trabalho.getId() > 0;
		
		TrabalhoConclusao trabalhoExistenteNaBase = null;
		
		if(alteracao){
			trabalhoExistenteNaBase = getGenericDao().findByPrimaryKey(TrabalhoConclusao.class, trabalho.getId());
			if  (trabalhoExistenteNaBase != null) {
				getGenericDao().detach(trabalhoExistenteNaBase);
				getGenericDao().detach(trabalhoExistenteNaBase.getProducao());				
			} else {
				alteracao = false;
			}
		}
		
		doPreSave(trabalho);
		
		anexarArquivo(trabalho);
		
		validate(trabalho, discenteAutor, orientador);
		
		discenteAutor.getSituacaoAtual().setData(trabalho.getProducao().getDataProducao());

		saveProducao(trabalho.getProducao(), discenteAutor);

		saveTrabalhoConclusao(trabalho, alteracao);
		
		saveAtividadeAtuacao(trabalho);

		saveFinanciadores(trabalho);
		
		saveOrientador(trabalho, orientador);
		
		saveBancaExaminadora(trabalho, orientador);
		
		
		if(discenteAutor.getGrauAcademico().isMestradoProfissional()){
			saveProducoesAssociadas(trabalho);
		}
		
		processadorDiscente.fecharOrientacoes(getDao(DiscenteDao.class).findOrientadores(discenteAutor.getId()), trabalho.getProducao().getDataProducao());
		
		if(discenteAutor.getSituacaoAtual().getDiscenteSituacao().isMudancaComDefesa()){
			if(discenteAutor.getGrauAcademico().isMestradoAcademicoOrProfissional()){
				Discente dDoutorado = getDao(DiscenteDao.class).findByRelPessoaProgramaGrauAcademico(null, discenteAutor.getPessoa().getId(), discenteAutor.getPrograma().getId(), 
						discenteAutor.getGrauAcademico().isMestradoAcademico() ? GrauAcademico.DOUTORADO : GrauAcademico.DOUTORADO_PROFISSIONAL);
				if(dDoutorado == null)
					processadorDiscente.cadastrarDiscenteDoutorado(discenteAutor, discenteAutor.getDataMatricula());
			}
		}

        if(discenteAutor.getSituacaoAtual().getDiscenteSituacao().isMudancaComDefesa() || discenteAutor.getSituacaoAtual().getDiscenteSituacao().isTitulado()) {
            processadorEgresso.cadastrarEgresso(discenteAutor,trabalho);
        }
		
		try{
			if(alteracao)
				salvarTitulo(discenteAutor, trabalho.getProducao().getDataProducao(), trabalhoExistenteNaBase);
			else
				salvarTitulo(discenteAutor, trabalho.getProducao().getDataProducao(), trabalho);
		}catch(Exception e){
			e.printStackTrace();
		}
		processadorDiscente.saveStatusTitulado(discenteAutor, trabalho.getProducao().getDataProducao());
		
		fecharParticipacoesProjetoPesquisa(discenteAutor, trabalho.getProducao().getDataProducao());
		
	}
	
	/**
	 * Método que salva ou atualiza a titulação do discente.
	 * @param discenteAutor
	 * @param dataTitulacao
	 */
	private void salvarTitulo(Discente discenteAutor, Date dataTitulacao, TrabalhoConclusao trabalhoConclusao){
		
		
		TituloPessoaFisica titulo = getDao(TituloPessoaFisicaDao.class).findTituloByPessoaPeriodoAreaProgramaIesGrau(
				discenteAutor.getPessoa().getId(), 
				CalendarUtil.getAno(getDao(DiscenteSituacaoCursoDao.class).findDataMatriculaDiscente(discenteAutor.getId())), 
				CalendarUtil.getAno(trabalhoConclusao.getProducao().getDataProducao()), 
				trabalhoConclusao.getPrograma().getAreaConhecimento().getId(), 
				trabalhoConclusao.getPrograma().getId(), 
				trabalhoConclusao.getProducao().getInstituicaoEnsino().getId(), 
				discenteAutor.getCurso().getGrauAcademico().getId());
		
		if(!ValidatorUtil.isEmpty(titulo)){
			if(!titulo.getDataFimTitulo().equals(CalendarUtil.setHoraMinutos(dataTitulacao, "23:59"))){
				TituloPessoaFisica tituloTrabalho = titulo;
				tituloTrabalho.setDataFimTitulo(CalendarUtil.setHoraMinutos(dataTitulacao, "23:59"));
				tituloTrabalho.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
				tituloTrabalho.setDhUltimaAlteracao(new Date());
				servicoPessoa.atulizarTitulo(tituloTrabalho);
			}
			return;
		}
		
		TituloPessoaFisica tituloASalvar = buscaMontaTitulo(discenteAutor, dataTitulacao);
		servicoPessoa.cadastrarTitulo(tituloASalvar);
	}
	
	/**
	 * Método que realiza a exclusão do título.
	 * @param discenteAutor
	 * @param dataTitulacao
	 */
	private void excluirTitulo(Discente discenteAutor, Date dataTitulacao){
		Date dataMatricula = getDao(DiscenteSituacaoCursoDao.class).findDataMatriculaDiscente(discenteAutor.getId());
		TituloPessoaFisica titulo = getDao(TituloPessoaFisicaDao.class).findTituloByPessoaPeriodoAreaProgramaIesGrau(
																				discenteAutor.getPessoa().getId(), 
																				CalendarUtil.getAno(dataMatricula), 
																				CalendarUtil.getAno(dataTitulacao), 
																				discenteAutor.getPrograma().getAreaConhecimento().getId(), 
																				discenteAutor.getPrograma().getId(), 
																				discenteAutor.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId(), 
																				discenteAutor.getCurso().getGrauAcademico().getId()
																		);
		if(isNotEmpty(titulo)){
			servicoPessoa.removerTitulo(titulo);
		}
	}
	
	/**
	 * Método que busca e monta o título com base no discente e na data da titulação do mesmo.
	 * @param discenteAutor
	 * @param dataTitulacao
	 * @return
	 */
	private TituloPessoaFisica buscaMontaTitulo(Discente discenteAutor, Date dataTitulacao){
        //discenteAutor.setDataMatricula(getDao(DiscenteSituacaoCursoDao.class).findDataMatriculaDiscente(discenteAutor.getId()));
		Date dataMatricula = getDao(DiscenteSituacaoCursoDao.class).findDataMatriculaDiscente(discenteAutor.getId());
		TituloPessoaFisica titulo = getDao(TituloPessoaFisicaDao.class).findTituloByPessoaPeriodoAreaProgramaIesGrau(
				discenteAutor.getPessoa().getId(), 
				CalendarUtil.getAno(dataMatricula),
				CalendarUtil.getAno(dataTitulacao), 
				discenteAutor.getPrograma().getAreaConhecimento().getId(), 
				discenteAutor.getPrograma().getId(), 
				discenteAutor.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId(), 
				discenteAutor.getCurso().getGrauAcademico().getId());
		
		if(isEmpty(titulo)){
			titulo = new TituloPessoaFisica();
			titulo.setPessoaFisica(new PessoaFisica(discenteAutor.getPessoa().getId()));
			titulo.setDataInicioTitulo(CalendarUtil.setHoraMinutos(dataMatricula));
			titulo.setDataFimTitulo(CalendarUtil.setHoraMinutos(dataTitulacao, "23:59"));
			titulo.setAreaConhecimento(new AreaConhecimento(discenteAutor.getPrograma().getAreaConhecimento().getId()));
			titulo.setIdProgramaSnpg(discenteAutor.getPrograma().getId());
			titulo.setInstituicaoEnsino(new InstituicaoEnsino(discenteAutor.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId()));
			titulo.setGrauAcademico(new GrauAcademico(discenteAutor.getCurso().getGrauAcademico().getId()));
			titulo.setDhUltimaAlteracao(new Date());
			titulo.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		}
		return titulo;
	}
	
	/**
	 * Realiza as operações antes de salvar o trabalho de conclusão
	 * @param trabalho
	 */
	private void doPreSave(TrabalhoConclusao trabalho) {
		
		if(isEmpty(trabalho.getAtividadeAtuacao().getTipoExpectativaAtuacao())){
			trabalho.getAtividadeAtuacao().setTipoExpectativaAtuacao(null);
		}
		
		if(isEmpty(trabalho.getAtividadeAtuacao().getTipoEntidadeAtuacao())){
			trabalho.getAtividadeAtuacao().setTipoEntidadeAtuacao(null);
		}
		
		if(isEmpty(trabalho.getAtividadeAtuacao().getTpVinculo())){
			trabalho.getAtividadeAtuacao().setTpVinculo(null);
		}

		if(trabalho.getProducao().getId() == 0){
			trabalho.getProducao().setDataCadastro(new Date());
			trabalho.getProducao().setDataExclusao(null);
		}
		
		setNullContextoVazio(trabalho.getProducao());
		
		if(isEmpty(trabalho.getIdioma())){
			trabalho.setIdioma(null);
		}
		
		if(isEmpty(trabalho.getQtPagina())){
			trabalho.setQtPagina(null);
		}
		
		trabalho.setDhUltimaAlteracao(new Date());
		trabalho.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		trabalho.setTipoProducao(new TipoProducao(TipoProducao.TRABALHO_CONCLUSAO));
		trabalho.getProducao().setTipo(new TipoProducao(TipoProducao.TRABALHO_CONCLUSAO));
		
		if(!trabalho.getProducao().isConsistente()){
			trabalho.preencherDadosFaltantes();
		}
	}

	/**
	 * Coloca para null o contexto que estiver vazio
	 * @param producao
	 */
	private void setNullContextoVazio(Producao producao) {
		if(isEmpty(producao.getAreaConcentracao()))
			producao.setAreaConcentracao(null);
		if(isEmpty(producao.getLinhaPesquisa()))
			producao.setLinhaPesquisa(null);
		if(isEmpty(producao.getProjeto()))
			producao.setProjeto(null);
	}

	/** Responsável por associar as produções ao trabalho de conclusão
	 * 
	 * @param trabalho
	 * @throws DAOException 
	 */
	private void saveProducoesAssociadas(TrabalhoConclusao trabalho) throws DAOException,ArqException{

		if(isNotEmpty(trabalho.getProducoesRemovidas())){
			for(TrabalhoConclusaoProducao trab : trabalho.getProducoesRemovidas()){
				if(trab.getId() > 0)
					remove(trab);
			}
			trabalho.setProducoesRemovidas(new ArrayList<TrabalhoConclusaoProducao>());
		}
		
		GenericDao genericDao = getGenericDao();
		for(TrabalhoConclusaoProducao trab : trabalho.getProducoesAssociadas()){
			if(trab.getId() == 0){
				trab.setTrabalhoConclusao(trabalho);
				save(trab);
				genericDao.updateField(Producao.class,trab.getProducao().getId(),"trabalhoVinculado",true);
			}
		}
	}
	
	
	/**
	 * Responsável por persistir um arquivo no banco de dados
	 * 
	 * @param trabalho
	 * @throws DAOException 
	 */
	private void anexarArquivo(TrabalhoConclusao trabalho) throws DAOException,ArqException{
		Arquivo arquivo = trabalho.getArquivo();
		
		if(trabalho.getIdArquivo() == null)
			trabalho.setIdArquivo(new Long(0));
		
		if(arquivo == null && trabalho.getIdArquivo() > 0){
			trabalho.setIdArquivo(null);
			return;
		}else if(arquivo != null && arquivo.getId() <= 0){
			PessoaFisica pessoa = getUsuarioLogado().getPessoaFisica();
			long idArquivo = service.inserirArquivo(arquivo, pessoa.getId(), pessoa.getNmPessoa(), TipoDocumento.DOCUMENTOS_TRABALHO_CONCLUSAO);
			trabalho.setIdArquivo(idArquivo);
		}
		
		if(trabalho.getIdArquivo() <= 0){
			trabalho.setIdArquivo(null);
		}
	}

	


	
	/**
	 * Método que salva o {@link TrabalhoConclusao} e a atividade de atuação (Vínculo Empregatício)
	 * 
	 * @param trabalho
	 * @param alteracao
	 * @throws DAOException 
	 */
	private void saveTrabalhoConclusao(TrabalhoConclusao trabalho, boolean alteracao) throws DAOException {
		
		if(alteracao)
			update(trabalho);
		else{
			trabalho.setId(trabalho.getProducao().getId());
			getGenericDao().persist(trabalho);
		}
		
	}

	/**
	 * Sava a atividade de atuação vinculada ao trabalho de conclusão
	 * @param trabalho
	 * @throws DAOException
	 */
	private void saveAtividadeAtuacao(TrabalhoConclusao trabalho) throws DAOException {
		
		if(
			trabalho.getAtividadeAtuacao() != null 
			&& (
					isNotEmpty(trabalho.getAtividadeAtuacao().getTipoExpectativaAtuacao()) 
				|| 	isNotEmpty(trabalho.getAtividadeAtuacao().getTipoEntidadeAtuacao())
				|| 	isNotEmpty(trabalho.getAtividadeAtuacao().getTpVinculo())
			)
		){
			
			trabalho.getAtividadeAtuacao().setTrabalhoConclusao(trabalho);
			save(trabalho.getAtividadeAtuacao());
			
		}else{
			Collection<AtividadeAtuacao> atuacoes = getDao(AtividadeAtuacaoDao.class).findProjetadoByTrabalhoConclusao(trabalho.getId());
			for(AtividadeAtuacao atividade : atuacoes){
				remove(atividade);
			}
		}
		
	}
	
	
	/**
	 * Cadastra um {@link TrabalhoConclusaoOrientador} para o Discente
	 * 
	 * @param trabalho
	 * @param trabConclusaoOrientador
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	private void saveOrientador(TrabalhoConclusao trabalho, TrabalhoConclusaoOrientador trabConclusaoOrientador) throws DAOException, NegocioException{
		boolean saveTCO = false;

		TrabalhoConclusaoOrientador orientadorAtual = getDao(TrabalhoConclusaoOrientadorDao.class).findByTrabalhoConclusao(trabalho.getId());
		if(!isEmpty(orientadorAtual)){
			if(orientadorAtual.getOrientacao().getRelacionamentoOrientador().getId() != trabConclusaoOrientador.getOrientacao().getRelacionamentoOrientador().getId()){
				remove(orientadorAtual);
				saveTCO = true;
			}
		}else
			saveTCO = true;
		
		Orientacao ori = trabConclusaoOrientador.getOrientacao();
		if(isEmpty(ori.getFim()) || ori.getFim().getTime() != trabalho.getProducao().getDataProducao().getTime()){
			ori.setFim(trabalho.getProducao().getDataProducao());
			if(!CalendarUtil.isOrdemTemporal(ori.getInicio(), ori.getFim(), true))
				ori.setInicio(ori.getFim());
		}
		
		update(trabConclusaoOrientador.getOrientacao());

		if(saveTCO){
			trabConclusaoOrientador.setId(0);
			trabConclusaoOrientador.setInPrincipal(Boolean.TRUE);
			trabConclusaoOrientador.setTrabalhoConclusao(trabalho);
			
			save(trabConclusaoOrientador);
		}
		
		getGenericDao().detach(trabConclusaoOrientador.getOrientacao());
		
		validateConsistencia(trabalho, trabConclusaoOrientador.getOrientacao().getDiscente());
		
		trabalho.setOrientador(trabConclusaoOrientador);
	}
	
	/**
	 * Método que cadastra os {@link BancaExaminadora}, inclusive o orientador
	 * 
	 * @param trabalho
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	private void saveBancaExaminadora(TrabalhoConclusao trabalho, TrabalhoConclusaoOrientador orientador) throws DAOException, NegocioException {
		
		if (ValidatorUtil.isNotEmpty(orientador)) {
			BancaExaminadora orientadorBanca = null;
			for (BancaExaminadora b : trabalho.getMembrosBancaExaminadora()) {
				if (orientador.getRelacionamentoOrientador().getId() == b.getRelacionamentoPessoa().getId()) {
					orientadorBanca = b;
					break;
				}
			}
			if (trabalho.isOrienPrincipalPartBanca() && orientadorBanca == null) {
				BancaExaminadora membroOrientador = new BancaExaminadora();

				if (orientador.getRelacionamentoOrientador().getTipoRelacionamento() == null)
					orientador.getOrientacao().setRelacionamentoOrientador(getGenericDao().findByPrimaryKey(orientador.getRelacionamentoOrientador()));
				
				membroOrientador.setRelacionamentoPessoa(orientador.getRelacionamentoOrientador());
				
				String[] campos = {"relacionamentoPessoa.id", "programa.id"};
				Object[] valores = {orientador.getRelacionamentoOrientador().getId(), trabalho.getPrograma().getId()};

				if (orientador.getRelacionamentoOrientador().isDiscente())
					membroOrientador.setDiscente(getGenericDao().findByExactField(DiscenteIes.class, "relacionamento.id", orientador.getRelacionamentoOrientador().getId()).getDiscente());
				
				else if (orientador.getRelacionamentoOrientador().isDocente())
					membroOrientador.setDocente(getGenericDao().findByFields(Docente.class, campos, valores).get(0));
				
				else if (orientador.getRelacionamentoOrientador().isParticipanteExterno())
					membroOrientador.setPartExterno(getGenericDao().findByExactField(ParticipanteProgramaIes.class, "relacionamentoPessoa.id", orientador.getRelacionamentoOrientador().getId()));

				else if (orientador.getRelacionamentoOrientador().isPosDoc())
					membroOrientador.setPosDoc(getGenericDao().findByFields(PosDoc.class, campos, valores).get(0));
				
				trabalho.getMembrosBancaExaminadora().add(membroOrientador);
			} else if (!trabalho.isOrienPrincipalPartBanca() && orientadorBanca != null) {
				if (trabalho.getMembrosBancaExaminadoraRemovidos() == null)
					trabalho.setMembrosBancaExaminadoraRemovidos(new ArrayList<BancaExaminadora>());
				trabalho.getMembrosBancaExaminadoraRemovidos().add(orientadorBanca);
				for(BancaExaminadora b : trabalho.getMembrosBancaExaminadora()){
					if (b.getId() == orientadorBanca.getId()) {
						trabalho.getMembrosBancaExaminadora().remove(b);
						break;
					}

				}
			}
				
		}
		
		if(isNotEmpty(trabalho.getMembrosBancaExaminadoraRemovidos())){
			for(BancaExaminadora b : trabalho.getMembrosBancaExaminadoraRemovidos()){
				if(b.getId() > 0)
					remove(b);
			}
			trabalho.setMembrosBancaExaminadoraRemovidos(new ArrayList<BancaExaminadora>());
		}
		
		Map<RelacionamentoPessoa, BancaExaminadora> mapaMembros = getDao(BancaExaminadoraDao.class).findMapRelacionamentoByTrabalhoConclusao(trabalho.getId());
		
		for(BancaExaminadora b: trabalho.getMembrosBancaExaminadora()){

			if(isEmpty(b.getDiscente()))
				b.setDiscente(null);
			if(isEmpty(b.getDocente()))
				b.setDocente(null);
			if(isEmpty(b.getPartExterno()))
				b.setPartExterno(null);

			if(b.getId() == 0){
				b.setTrabalhoConclusao(trabalho);
				b.setPrograma(trabalho.getPrograma());
				
				//Se já existe, então aproveita o ID. Foi feito isso
				//porque algum ninja conseguiu burlar a validação caindo no erro da UK_BANCA_EXAMINADORA_1
				//Ex: Acessando o mesmo trabalho com dois navegadores abertos
				if(mapaMembros.containsKey(b.getRelacionamentoPessoa())){
					b.setId(mapaMembros.get(b.getRelacionamentoPessoa()).getId());
				}else{
					save(b);
					mapaMembros.put(b.getRelacionamentoPessoa(), b);
				}
			}
		}
	}

	/**
	 * Método responsável por cadastrar {@link TrabalhoConclusaoFinanciador}
	 * 
	 * @param trabalho
	 * @throws DAOException
	 */
	private void saveFinanciadores(TrabalhoConclusao trabalho) throws DAOException {
		
		if(isNotEmpty(trabalho.getFinanciadoresRemovidos())){
			for(TrabalhoConclusaoFinanciador f: trabalho.getFinanciadoresRemovidos())
				if(f.getId() > 0)
					remove(f);
			trabalho.setFinanciadoresRemovidos(new ArrayList<TrabalhoConclusaoFinanciador>());
		}

		if(!isEmpty(trabalho.getFinanciadores())){
			for(TrabalhoConclusaoFinanciador f: trabalho.getFinanciadores()){
				f.setTrabalhoConclusao(trabalho);
				if(f.getId() == 0)
					save(f);
			}
		}
	}
	
	/**
	 * Método que salva a produção correspondente ao trabalho de conclusão
	 * @param producao
	 * @param discenteAutor
	 * @throws NegocioException
	 * @throws DAOException
	 */
	private void saveProducao(Producao producao, Discente discenteAutor) throws NegocioException, DAOException{
		
		discenteAutor = getDao(DiscenteDao.class).findByDiscente(discenteAutor.getId());
		
		if(discenteAutor.getGrauAcademico().isDoutorado())
			producao.setSubtipo(new SubtipoProducao(SubtipoProducao.TESE));
		else if(discenteAutor.getGrauAcademico().isMestradoAcademico())
			producao.setSubtipo(new SubtipoProducao(SubtipoProducao.DISSERTACAO));
		
		setNullContextoVazio(producao);
		
		save(producao);
	
		saveAutorProducao(producao, discenteAutor);
	}

	/**
	 * Salva o discente como autor da produção
	 * @param producao
	 * @param discenteAutor
	 * @throws DAOException
	 */
	private void saveAutorProducao(Producao producao, Discente discenteAutor) throws DAOException {
		List<AutorProducao> autores = getDao(AutorProducaoDao.class).findByProducao(producao.getId());
		
		if(isEmpty(autores)){
			AutorProducao autorProducao = new AutorProducao();
			autorProducao.setRelacionamento(discenteAutor.getRelacionamentoPessoa());
			autorProducao.setProducao(producao);
			autorProducao.setNumeroOrdem(1);
			save(autorProducao);
		}else{
			AutorProducao autorProducao = autores.get(0);
			if(autorProducao.getRelacionamento().getId() != discenteAutor.getRelacionamentoPessoa().getId()){
				remove(autorProducao);
				
				AutorProducao autor = new AutorProducao();
				autor.setRelacionamento(discenteAutor.getRelacionamentoPessoa());
				autor.setProducao(producao);
				autor.setNumeroOrdem(1);
				
				save(autor);
			}
		}
	}
	
	/**
	 * Responsável por validar as regras do {@link TrabalhoConclusao}
	 * 
	 * @param trabalho
	 * @param discenteAutor
	 * @throws DAOException
	 * @throws NegocioException
	 */
	private void validate(TrabalhoConclusao trabalho, Discente discenteAutor, TrabalhoConclusaoOrientador orientador) throws DAOException, NegocioException {
		validador.validaCadastro(trabalho, discenteAutor, orientador);
	}

	/**
	 * Valida os campos as regras de negócio do discente
	 * @param trabalho
	 * @param discenteAutor
	 * @param lista
	 * @throws DAOException
	 * @throws NegocioException
	 */
	private void validateDiscente(TrabalhoConclusao trabalho, Discente discenteAutor, TrabalhoConclusaoOrientador orientador, ListaMensagemNegocio lista) throws DAOException, NegocioException {
		if(isEmpty(discenteAutor)){
			lista.addErro("O trabalho de conclusão não está associado a um discente.");
			return;
		}
		
		if(!discenteAutor.getGrauAcademico().isMestradoOrDoutorado())
			lista.addErro("O Discente não é aluno de Mestrado ou Doutorado.");
		
		TrabalhoConclusaoOrientador trabOri = getDao(TrabalhoConclusaoOrientadorDao.class).findByDiscente(discenteAutor.getId());
		if(trabOri != null && trabOri.getTrabalhoConclusao().getId() != trabalho.getId())
			lista.addErro("O discente já possui trabalho de conclusão para o programa.");
		
		if(ValidatorUtil.isEmpty(orientador.getOrientacao())) 
			lista.addErro("O discente selecionado não possui um orientador principal vigente cadastrado. Por favor, verifique o período de orientação.");
		
		for (Orientacao o : discenteAutor.getOrientadores()) {
			if (o.getInicio().after(trabalho.getProducao().getDataProducao()))
				lista.addErro("O Discente não pode possuir orientação com início após a data de defesa.");
		}
		
		if(trabalho.getId() == 0){
			
			DiscenteSituacaoCurso dscAtualBanco = getDao(DiscenteSituacaoCursoDao.class).findAtualByDiscente(discenteAutor.getId());
			
			if(dscAtualBanco.isSaida() && !dscAtualBanco.getDiscenteSituacao().isMudancaSemDefesa())
				lista.addErro("O discente encontra-se inativo no programa.");
			
			/*
			  Caso em que seja registrada a situação "mudança de nível sem defesa", em que o programa poderá, 
			  dentro de um prazo de 3 meses do registro da situação e consequentemente da matricula no 
			  doutorado, corrigir a situação do aluno para titulado no mestrado cadastrando o trabalho de conclusão.
			 */				
			if( 
				discenteAutor.getGrauAcademico().isMestradoAcademico() && //É aluno de metrado
				discenteAutor.getSituacaoAtual().getDiscenteSituacao().isTitulado() && //Esta indo para TITULADO
				dscAtualBanco.getDiscenteSituacao().isMudancaSemDefesa() && //Atualmente esta com situacao Mudanca sem Defesa
				CalendarUtil.calculoDias(dscAtualBanco.getData(), trabalho.getProducao().getDataProducao()) > 90 //Não passou mais de 3 meses
			) {
				lista.addErro("Para discentes com situação atual mudança de nível sem defesa, o prazo máximo para titulação é de 90 dias, a contar de "+StringUtil.formataData(dscAtualBanco.getData())+ "." );
			}
		}

		discenteAutor.setDiscenteLegado(new DiscenteLegado());
		
		discenteAutor.setIdentificador(getDao(IdentificadorRegistradoDao.class).findProjetadoByTipoPessoa(TipoIdentificadorRegistrado.CPF, discenteAutor.getPessoa().getId()));
		
		if(servicoDiscenteLegado.isSacFechado(discenteAutor))
			lista.addErro("Não é possível cadastrar o trabalho de conclusão do discente bolsista, pois o SAC (Sistema de "
					+ "Acompanhamento de Concessões) encontra-se fechado.");
	}
	
	/**
	 * Verifica a consistência entre o tipo da produção e o nível do Discente
	 * 
	 * @param trabalho
	 * @param discente
	 * @return
	 * @throws NegocioException 
	 */
	private void validateConsistencia(TrabalhoConclusao trabalho, Discente discente) throws NegocioException {
		
		if(trabalho.getProducao().getSubtipo().isTese() && !discente.getGrauAcademico().isDoutoradoAcademicoOrProfissional())
			throw new NegocioException("O nível do discente não é compatível com o tipo do trabalho de conclusão.");
			
		if(	trabalho.getProducao().getSubtipo().isDissertacao() 
			&& !(discente.getGrauAcademico().isMestradoProfissional() || discente.getGrauAcademico().isMestradoAcademico()))
			throw new NegocioException("O nível do discente não é compatível com o tipo do trabalho de conclusão.");
		
		if(getDao(TrabalhoConclusaoOrientadorDao.class).findByTrabalhoConclusao(trabalho.getId()) == null)
			throw new NegocioException("O trabalho de conclusão não possui uma orientação.");
		
	}

	/**
	 * Valida os dados referentes a orientação do {@link TrabalhoConclusao}
	 * 
	 * @param discenteAutor
	 * @param trabalho
	 * @param orientador
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void validateOrientacao(Discente discenteAutor, TrabalhoConclusao trabalho, TrabalhoConclusaoOrientador orientador) throws DAOException, NegocioException{
		DiscenteSituacaoCurso dscMatricula = getDao(DiscenteSituacaoCursoDao.class).findSituacaoMatricula(discenteAutor.getId());
		
		discenteAutor.setSituacao(getDao(DiscenteSituacaoDao.class).findProjetadoById(discenteAutor.getSituacaoAtual().getDiscenteSituacao().getId()));
		
		discenteAutor.setDataAlteracaoSituacao(trabalho.getProducao().getDataProducao());
		
		OrientacaoHelper.atualizaIndexColecaoOrientadores(discenteAutor.getOrientadores());
		
		orientador.getOrientacao().setIndexColecao(discenteAutor.getOrientadores().indexOf(orientador.getOrientacao()));
		
		ListaMensagens lista = OrientacaoHelper.validateOrientador(orientador.getOrientacao(), discenteAutor, dscMatricula, getGenericDao());
		
		if(!lista.isEmpty())
			throw new NegocioException(new ListaMensagemNegocio(lista));
	}

	
	/**
	 * Responsável por remover um {@link TrabalhoConclusao}
	 * @author césar.awawdeh Redmine 51091 - Regra para cadastro de um novo registro de discente para um mesmo nível e PPG
	 * obs :  Criar regra para não ser possível excluir o registro do TCC caso já exista um novo registro na situação matriculado e titulado.
	 * 		   cesar.awawdeh Redmine 52036 - Regra excluir TCC, nova versão.
	 * 14/06/23 - Ajuste na lógica para recuperar o id do discente mais recente, a partir da liberação do segundo registro do discente.
	 * @param producaoRemover
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void removerTrabalhoConclusao(Producao producaoRemover) throws DAOException, NegocioException{
		
		Egresso egresso = getDao(EgressoDao.class).findByTrabalhoConclusao(producaoRemover.getId());
		if (egresso != null) {
			processadorEgresso.remover(egresso);
		}

		boolean isMatriculado = false;
		
		TrabalhoConclusaoOrientador trabConOrientador = getDao(TrabalhoConclusaoOrientadorDao.class).findByTrabalhoConclusaoRelacionamento(producaoRemover.getId(), 0);
		
		DiscenteSituacaoCurso discenteAtual = discenteSituacaoDao.findMaxSituacaoAtualByPessoaPrograma(trabConOrientador.getOrientacao().getDiscente().getAssociacaoIesDiscenteAtual().getRelacionamento().getSubPapel().getPessoa().getId(), trabConOrientador.getOrientacao().getDiscente().getPrograma().getId());
		
		if(discenteAtual.getDiscente() != null && discenteAtual.getDiscente().getId() > 0) {
			DiscenteSituacaoCurso situacaoAtual = discenteSituacaoDao.findAtualByDiscente(discenteAtual.getDiscente().getId());
			
			if(situacaoAtual.getDiscenteSituacao().getId()== DiscenteSituacao.MATRICULADO ) {
				isMatriculado = true;
			}
			if(isMatriculado) {
				throw new NegocioException("Não é possível excluir o trabalho de conclusão desejado pois o discente já possui um nova matrícula no programa no nível "+discenteAtual.getDiscenteSituacao().getDescricao());
			}
		}
		if(trabConOrientador != null) {
			Discente discenteAutor = trabConOrientador.getOrientacao().getDiscente();
			
			servicoDiscenteLegado.checkSacFechado(discenteAutor);
			
			removeStatusTituladoDiscenteAutor(discenteAutor);
			
			trabConOrientador.getOrientacao().setFim(null);
			genericDao.update(trabConOrientador.getOrientacao());
		}
						
		
		Collection<TrabalhoConclusaoOrientador> trabalhos = getDao(TrabalhoConclusaoOrientadorDao.class).findByidRelacionamentoOrientadorPrograma(0, 0, 0, producaoRemover.getId());
		for(TrabalhoConclusaoOrientador t : trabalhos ) {
			remove(t);
		}
		Collection<AtividadeAtuacao> atividadesAtuacao = getDao(AtividadeAtuacaoDao.class).findProjetadoByTrabalhoConclusao(producaoRemover.getId());
		for(AtividadeAtuacao a : atividadesAtuacao ) {
			remove(a);
		}
		List<BancaExaminadora> bancaExaminadora = getDao(BancaExaminadoraDao.class).findByTrabalhoConclusao(producaoRemover.getId());
		for(BancaExaminadora banca : bancaExaminadora ) {
			remove(banca);
		}		
		List<TrabalhoConclusaoFinanciador> trabalhosFinanciador = getDao(TrabalhoConclusaoFinanciadorDao.class).findByTrabalhoConclusao(producaoRemover.getId());
		for(TrabalhoConclusaoFinanciador tf : trabalhosFinanciador ) {
			remove(tf);
		}		
		List<AutorProducao> autores = getDao(AutorProducaoDao.class).findByProducao(producaoRemover.getId());
		for(AutorProducao a : autores ) {
			remove(a);
		}
		List<TrabalhoConclusaoProducao> producoesAssociadas = getDao(TrabalhoConclusaoProducaoDao.class).findByTrabalhoConclusao(producaoRemover.getId());
		for(TrabalhoConclusaoProducao p : producoesAssociadas ) {
			remove(p);
		}		
		
		TrabalhoConclusao trab = new TrabalhoConclusao();
		trab.setId(producaoRemover.getId());	
		try {
			remove(trab);
			remove(producaoRemover);
			excluirTitulo(trabConOrientador.getOrientacao().getDiscente(), producaoRemover.getDataProducao());
		} catch (DAOException de) {
			if (de.getCause() instanceof ConstraintViolationException || de.getCause().getCause() instanceof ConstraintViolationException)
				throw new NegocioException("O trabalho de conclusão selecionado não pode ser removido, " +
						"pois possui associação com outros registros e/ou aplicações da CAPES, tais como: " +
						"Prêmio CAPES de Tese, Prêmio Capes-Interfarma de Inovação e Prêmio Vale-Capes de Ciência e Sustentabilidade.");
			else{
				throw de;
			}
		}catch(FalhaDeValidacao e){
			ListaMensagens mensagens = new ListaMensagens();
			for(MensagemErro msg : e.getMensagensErro()){
				mensagens.addErro(msg.getMensagem());
			}
			throw new NegocioException(mensagens);
		}
		catch(FalhaDominio e){
			throw new NegocioException(e.getMessage());
		}
	}

	/**
	 * Método que retorna a penúltima situação do Discente e cadastra como atual
	 * Retornando a situação antes de Titulado
	 * 
	 * @param discente
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	private void removeStatusTituladoDiscenteAutor(Discente discente) throws DAOException, NegocioException {
			
		DiscenteSituacaoCurso situacaoAtual = discente.getSituacaoAtual();
		
		DiscenteSituacaoCurso situacaoAnterior = null;
		List<DiscenteSituacaoCurso> situacoes = getDao(DiscenteSituacaoCursoDao.class).findAllProjetadoByDiscente(discente.getId());
		if(isNotEmpty(situacoes) && situacoes.size() > 1)
			situacaoAnterior = situacoes.get(1);
		
		if(situacaoAnterior == null)
			throw new NegocioException("Não foi possível encontrar uma situação para o discente.");

		discente.setSituacaoAtual(situacaoAnterior);
		update(discente);
		
		remove(situacaoAtual);
		
		processadorDiscente.sincronizaDiscenteLegado(discente);
	}

	/**
	 * Metodo responsável por salvar as alterações feitas nas referências dos {@link TrabalhoConclusao}
	 * 
	 * @param trabalhosConclusao
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void alterarReferenciaTrabalho(List<TrabalhoConclusao> trabalhosConclusao) throws NegocioException, DAOException{
		for (TrabalhoConclusao trabalhoConclusao : trabalhosConclusao) {
			if(!ValidatorUtil.isEmpty(trabalhoConclusao.getProducao().getNovoProjetoPesquisa())){
				ProjetoPesquisa projetoPesquisa = getGenericDao().findByPrimaryKey(trabalhoConclusao.getProducao().getNovoProjetoPesquisa());
			
				trabalhoConclusao.setProducao(getGenericDao().findByPrimaryKey(trabalhoConclusao.getProducao()));
				
				trabalhoConclusao.getProducao().setProjeto(projetoPesquisa);
				trabalhoConclusao.getProducao().setLinhaPesquisa(projetoPesquisa.getLinhaPesquisa());
				trabalhoConclusao.getProducao().setAreaConcentracao(projetoPesquisa.getLinhaPesquisa().getAreaConcentracaoPrograma());
				
				update(trabalhoConclusao.getProducao());
			}
		}
	}
	
	
	/**
	 * Método responsável em cadastrar um {@link TrabalhoConclusao}, para operações com WebService
	 * 
	 * @param trabalho
	 * @param discenteAutor
	 * @param usuarioLogado
	 * @param orientador
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void cadastrarTrabalhoConclusaoWebService(TrabalhoConclusao trabalho, Discente discenteAutor, TrabalhoConclusaoOrientador orientador, CalendarioEvento calendario) throws Exception, NegocioException{

		if(getDao(TrabalhoConclusaoOrientadorDao.class).findByDiscente(discenteAutor.getId()) != null)
			throw new NegocioException("O discente já possui trabalho de conclusão para o programa.");
		
		boolean alteracao = trabalho.getId() > 0;
		
		atualizarStatusDiscenteWebService(discenteAutor);
		saveProducao(trabalho.getProducao(), discenteAutor);
		saveTrabalhoConclusao(trabalho, alteracao);
		saveFinanciadores(trabalho);
		saveOrientador(trabalho, orientador);
		saveBancaExaminadora(trabalho, orientador);
		
		if( discenteAutor.getGrauAcademico().isMestradoAcademico() && 
				(discenteAutor.getSituacaoAtual().getDiscenteSituacao().isInAssociadoMatricula() 
						&& discenteAutor.getSituacaoAtual().getDiscenteSituacao().getCodigoValor().equals(DiscenteSituacao.COD_SAIDA)))
			processadorDiscente.salvarDoutorado(discenteAutor);
	}
	
	/**
	 * Método responsável em alterar um {@link TrabalhoConclusao}, para operações com WebService
	 * 
	 * @param trabalho
	 * @param discenteAutor
	 * @param usuarioLogado
	 * @throws Exception 
	 */
	public void alterarTrabalhoConclusaoWebService(TrabalhoConclusao trabalho, Discente discenteAutor, TrabalhoConclusaoOrientador orientador, CalendarioEvento calendario) throws Exception{
		boolean alteracao = trabalho.getId() > 0;
		
		saveProducao(trabalho.getProducao(), discenteAutor);
		
		saveTrabalhoConclusao(trabalho, alteracao);
		
		saveFinanciadores(trabalho);
		
		saveOrientador(trabalho, orientador);
		
		saveBancaExaminadora(trabalho, orientador);
		
		if( discenteAutor.getGrauAcademico().isMestradoAcademico() && 
				(discenteAutor.getSituacaoAtual().getDiscenteSituacao().isInAssociadoMatricula() 
						&& discenteAutor.getSituacaoAtual().getDiscenteSituacao().getCodigoValor().equals(DiscenteSituacao.COD_SAIDA)))
			processadorDiscente.salvarDoutorado(discenteAutor);
	}
	
	/**
	 * Método responsável em atualizar o status do Discente para operações com WebService
	 * 
	 * Método que atualiza o status
	 * @param discente
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	private void atualizarStatusDiscenteWebService(Discente discente) throws Exception {
		
		Discente discenteDoutorado = getDao(DiscenteDao.class).findByRelPessoaProgramaGrauAcademico(null, discente.getPessoa().getId(), discente.getPrograma().getId(), GrauAcademico.DOUTORADO);
		DiscenteSituacao situacao = getGenericDao().findByPrimaryKey(DiscenteSituacao.class, discente.getSituacaoAtual().getDiscenteSituacao().getId());
		//Se a situação atual do discente de mestrado for de saída.
		if(!situacao.isSaida() || (situacao.isSaida()&&!situacao.isInPossuiTrabalhoAssociado())){
			
			DiscenteSituacao situacaoSaidaTrabalhoAssociado = new DiscenteSituacao();
			List<DiscenteSituacao> situacoesSaida = getDao(DiscenteSituacaoDao.class).findByGrauTipoSituacaoCodigo(GrauAcademico.MESTRADO_ACADEMICO, true, DiscenteSituacao.CHAR_TITULADO, DiscenteSituacao.COD_SAIDA);

			if(!ValidatorUtil.isEmpty(situacoesSaida))
				situacaoSaidaTrabalhoAssociado = situacoesSaida.get(0);
			
			if(situacaoSaidaTrabalhoAssociado == null)
				throw new Exception("Situação do Discente não encontrada.");
			
			if(!ValidatorUtil.isEmpty(discenteDoutorado) && (!discente.getGrauAcademico().isDoutorado())){
				
				if(situacao.getCodigoValor().equals("-")){
					DiscenteSituacaoCurso situacaoAtual = getDao(DiscenteSituacaoCursoDao.class).findAtualByDiscente(discente.getId());
					//Se existir, atualiza a situação atual do discente de mestrado para Titulado com Mudança de nível.
					
					situacaoAtual.setDiscenteSituacao(situacaoSaidaTrabalhoAssociado);
					update(situacaoAtual);
					discente.setSituacaoAtual(situacaoAtual);
					update(discente);
					
				}else{
					
					DiscenteSituacaoCurso discenteSituacaoCurso = new DiscenteSituacaoCurso();
					discenteSituacaoCurso.setData(new Date());
					discenteSituacaoCurso.setDiscente(discente);
					discenteSituacaoCurso.setDiscenteSituacao(situacaoSaidaTrabalhoAssociado);
					discenteSituacaoCurso.setDataCadastro(new Date());
					save(discenteSituacaoCurso);
					
					discente.setSituacaoAtual(discenteSituacaoCurso);
					update(discente);
				}
			}else{
				DiscenteSituacaoCurso discenteSituacaoCurso = new DiscenteSituacaoCurso();
				discenteSituacaoCurso.setData(new Date());
				discenteSituacaoCurso.setDiscente(discente);
				discenteSituacaoCurso.setDiscenteSituacao(situacaoSaidaTrabalhoAssociado);
				discenteSituacaoCurso.setDataCadastro(new Date());
				save(discenteSituacaoCurso);
				
				discente.setSituacaoAtual(discenteSituacaoCurso);
				update(discente);
			}
		}
	}
	
	/**
	 * Método usado para cadastrar um documento associado ao {@link TrabalhoConclusao} de curso
	 * 
	 * @param trabalhoConclusao
	 * @throws DAOException
	 * @throws ArqException
	 */
	public void cadastrarDocumentoAnexo(TrabalhoConclusao trabalhoConclusao) throws DAOException, ArqException{
		anexarArquivo(trabalhoConclusao);
		
		if(trabalhoConclusao.getIdArquivo() == null || trabalhoConclusao.getIdArquivo() == 0)
			throw new NegocioException("Não é possível concluir essa operação sem anexar o documento do trabalho de conclusão.");
			
		getGenericDao().updateField(TrabalhoConclusao.class, trabalhoConclusao.getId(), "idArquivo", trabalhoConclusao.getIdArquivo());
	}
	
	public Map<TrabalhoConclusao,TrabalhoConclusao> migraTrabalhoConclusao(List<TrabalhoConclusao> trabalhos,  
			Map<RelacionamentoPessoa, RelacionamentoPessoa> relacionamentoDePara, Map<Docente,Docente> docenteDePara, 
			Map<Discente,Discente> discenteDePara, Map<ParticipanteProgramaIes, ParticipanteProgramaIes> participanteDePara,
			Map<ProjetoPesquisa,ProjetoPesquisa> projetoPesquisaDePara, Map<AreaConcentracaoPrograma,AreaConcentracaoPrograma> areaDePara,
			Map<LinhaPesquisa,LinhaPesquisa> linhaDePara, Map<ProgramaFinanciador, ProgramaFinanciador> financiadorDePara ,
			Map<Orientacao, Orientacao> orientacaoDePara, InstituicaoEnsino iesOrigem, InstituicaoEnsino iesDestino, 
			Programa programaOrigem, Programa programaDestino, StatusMigracaoNotificacao status) throws NegocioException{
		
		if (ValidatorUtil.isEmpty(trabalhos))
			throw new NegocioException("Não foram informados trabalhos de conclusão para migração.");
		
		List<TrabalhoConclusao> trabalhosBD = getGenericDao().findByField(TrabalhoConclusao.class, "programa.id", programaOrigem.getId());
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		for (TrabalhoConclusao trabalho : trabalhos){
			
			if (!trabalhosBD.contains(trabalho))
				erros.addErro("O trabalho de conclusão "+trabalho.getProducao().getNome().toUpperCase()+" não pertence ao programa "+programaOrigem.getDescricao()+".");
			
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
		List<Producao> producoes = getGenericDao().findByField(Producao.class, "id", SucupiraUtil.getIdsObjetos(trabalhos));
		List<TrabalhoConclusaoOrientador> orientadores = getGenericDao().findByField(TrabalhoConclusaoOrientador.class, "trabalhoConclusao.id", SucupiraUtil.getIdsObjetos(trabalhos));
		
		Map<TrabalhoConclusao, Producao> mapaProducao = new HashMap<TrabalhoConclusao, Producao>();
		Map<TrabalhoConclusao, TrabalhoConclusaoOrientador> mapaOrientacao = new HashMap<TrabalhoConclusao, TrabalhoConclusaoOrientador>();
		for (Producao p : producoes){
			TrabalhoConclusao tcc = new TrabalhoConclusao(p.getId());
			mapaProducao.put(tcc, p);
			
			for (TrabalhoConclusaoOrientador orientacao : orientadores){
				if (orientacao.getTrabalhoConclusao().equals(tcc))
					mapaOrientacao.put(tcc, orientacao);
			}
		}
		
		Map<TrabalhoConclusao,TrabalhoConclusao> trabalhoDePara = new HashMap<>();
		for (TrabalhoConclusao trabalho : trabalhosBD){
			try {
				
				if (trabalhos.contains(trabalho)){
					
					Producao producao = mapaProducao.get(trabalho);
					Producao novaProducao = CloneUtil.clone(producao);
					novaProducao.setId(0);
					novaProducao.setPrograma(programaDestino);
					novaProducao.setAutores(null);
					novaProducao.setValores(null);
					
					if (ValidatorUtil.isNotEmpty(producao.getProjeto()))
						novaProducao.setProjeto(projetoPesquisaDePara.get(producao.getProjeto()));
					
					if (ValidatorUtil.isNotEmpty(producao.getAreaConcentracao()))
						novaProducao.setAreaConcentracao(areaDePara.get(producao.getAreaConcentracao()));
					
					if (ValidatorUtil.isNotEmpty(producao.getLinhaPesquisa()))
						novaProducao.setLinhaPesquisa(linhaDePara.get(producao.getLinhaPesquisa()));
					
					if (producao.getInstituicaoEnsino().equals(iesOrigem))
						novaProducao.setInstituicaoEnsino(iesDestino);
					
					TrabalhoConclusaoOrientador orientador = mapaOrientacao.get(trabalho);
					TrabalhoConclusaoOrientador novoOrientador = CloneUtil.clone(orientador);
					novoOrientador.setId(0);
					novoOrientador.setTrabalhoConclusao(null);
					novoOrientador.setRelacionamentoPessoa(relacionamentoDePara.get(orientador.getRelacionamentoPessoa()));
					novoOrientador.setOrientacao(orientacaoDePara.get(orientador.getOrientacao()));
					
					saveProducao(novaProducao, novoOrientador.getOrientacao().getDiscente());
					
					TrabalhoConclusao novoTrabalho = CloneUtil.clone(trabalho);
					novoTrabalho.setId(0);
					novoTrabalho.setPrograma(programaDestino);
					novoTrabalho.setProducao(novaProducao);
					novoTrabalho.setProducoesAssociadas(null);
					novoTrabalho.setMembrosBancaExaminadora(new ArrayList<BancaExaminadora>());
					novoTrabalho.setFinanciadores(new ArrayList<TrabalhoConclusaoFinanciador>());
					
					if (ValidatorUtil.isNotEmpty(trabalho.getAtividadeAtuacao())){
						AtividadeAtuacao novaAtividade = CloneUtil.clone(trabalho.getAtividadeAtuacao());
						novaAtividade.setId(0);
						novoTrabalho.setAtividadeAtuacao(novaAtividade);
					} else
						novoTrabalho.setAtividadeAtuacao(new AtividadeAtuacao());
						
					doPreSave(novoTrabalho);
					
					saveTrabalhoConclusao(novoTrabalho, false);
					
					saveAtividadeAtuacao(novoTrabalho);

					if (ValidatorUtil.isNotEmpty(trabalho.getFinanciadores())){
						for (TrabalhoConclusaoFinanciador financiador : trabalho.getFinanciadores()){
							
							if (financiadorDePara.containsKey(financiador.getProgramaFinanciador())){
								TrabalhoConclusaoFinanciador novoFinanciador = CloneUtil.clone(financiador);
								novoFinanciador.setId(0);
								novoFinanciador.setTrabalhoConclusao(null);
								novoFinanciador.setProgramaFinanciador(financiadorDePara.get(financiador.getProgramaFinanciador()));
								
								novoTrabalho.getFinanciadores().add(novoFinanciador);
							}
						}
					}
					saveFinanciadores(novoTrabalho);
					
					saveOrientador(novoTrabalho, novoOrientador);
					
					if (ValidatorUtil.isNotEmpty(trabalho.getMembrosBancaExaminadora())){
						for (BancaExaminadora membro : trabalho.getMembrosBancaExaminadora()){
							
							if (relacionamentoDePara.containsKey(membro.getRelacionamentoPessoa())){
								BancaExaminadora novoMembro = CloneUtil.cloneCloneable(membro);
								novoMembro.setId(0);
								novoMembro.setTrabalhoConclusao(null);
								novoMembro.setRelacionamentoPessoa(relacionamentoDePara.get(membro.getRelacionamentoPessoa()));
								novoMembro.setDocente(null);
								novoMembro.setDiscente(null);
								novoMembro.setPartExterno(null);
								
								if (ValidatorUtil.isNotEmpty(membro.getDocente()))
									novoMembro.setDocente(docenteDePara.get(membro.getDocente()));
								else if (ValidatorUtil.isNotEmpty(membro.getDiscente()))
									novoMembro.setDiscente(discenteDePara.get(membro.getDiscente()));
								else if (ValidatorUtil.isNotEmpty(membro.getPartExterno()))
									novoMembro.setPartExterno(participanteDePara.get(membro.getPartExterno()));
								
								novoTrabalho.getMembrosBancaExaminadora().add(novoMembro);
							}
						}
					}
					saveBancaExaminadora(novoTrabalho, orientador);
					
					trabalhoDePara.put(trabalho, novoTrabalho);
					
					if (status != null)
						status.notificaValorStatusMigracao(TrabalhoConclusao.class, trabalho.getId(), novoTrabalho.getId());
				}
			} catch (Exception e) {
				NegocioException ex = new NegocioException("Ocorreu um erro ao salvar o trabalho de conclusão "+trabalho.getProducao().getNome()+" migrado.", e);
				if (e instanceof NegocioException)
					ex.setListaMensagens(((NegocioException) e).getListaMensagens());
				
				throw ex;
			}
		}
		return trabalhoDePara;
		
	}
	
	public Map<TrabalhoConclusao,TrabalhoConclusao> fundiTrabalhoConclusao(List<TrabalhoConclusao> trabalhos, Map<RelacionamentoPessoa, RelacionamentoPessoa> relacionamentoDePara, 
			Map<Docente,Docente> docenteDePara,Map<Discente,Discente> discenteDePara, Map<ParticipanteProgramaIes, ParticipanteProgramaIes> participanteDePara,
			Map<ProjetoPesquisa,ProjetoPesquisa> projetoPesquisaDePara, Map<AreaConcentracaoPrograma,AreaConcentracaoPrograma> areaDePara,
			Map<LinhaPesquisa,LinhaPesquisa> linhaDePara, Map<ProgramaFinanciador, ProgramaFinanciador> financiadorDePara ,
			Map<Orientacao, Orientacao> orientacaoDePara, InstituicaoEnsino iesOrigem, InstituicaoEnsino iesDestino, 
			Programa programaOrigem, Programa programaDestino, Date dataReferencia, StatusMigracaoNotificacao status) throws NegocioException{
		
		if (ValidatorUtil.isEmpty(trabalhos))
			throw new NegocioException("Não foram informados trabalhos de conclusão para migração.");
		
		List<TrabalhoConclusao> trabalhosBD = getGenericDao().findByField(TrabalhoConclusao.class, "programa.id", programaOrigem.getId());
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		for (TrabalhoConclusao trabalho : trabalhos){
			
			if (!trabalhosBD.contains(trabalho))
				erros.addErro("O trabalho de conclusão "+trabalho.getProducao().getNome().toUpperCase()+" não pertence ao programa "+programaOrigem.getDescricao()+".");
			
			if (trabalho.getProducao().getDataProducao().before(dataReferencia))
				erros.addErro("O trabalho de conclusão "+trabalho.getProducao().getNome().toUpperCase()+" é anterior a data de referência da fusão ("
						+CalendarUtil.formatDate(dataReferencia)+").");
			
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
		List<Producao> producoes = getGenericDao().findByField(Producao.class, "id", SucupiraUtil.getIdsObjetos(trabalhos));
		List<TrabalhoConclusaoOrientador> orientadores = getGenericDao().findByField(TrabalhoConclusaoOrientador.class, "trabalhoConclusao.id", SucupiraUtil.getIdsObjetos(trabalhos));
		
		Map<TrabalhoConclusao, Producao> mapaProducao = new HashMap<TrabalhoConclusao, Producao>();
		Map<TrabalhoConclusao, TrabalhoConclusaoOrientador> mapaOrientacao = new HashMap<TrabalhoConclusao, TrabalhoConclusaoOrientador>();
		for (Producao p : producoes){
			TrabalhoConclusao tcc = new TrabalhoConclusao(p.getId());
			mapaProducao.put(tcc, p);
			
			for (TrabalhoConclusaoOrientador orientacao : orientadores){
				if (orientacao.getTrabalhoConclusao().equals(tcc))
					mapaOrientacao.put(tcc, orientacao);
			}
		}
		
		Map<TrabalhoConclusao,TrabalhoConclusao> trabalhoDePara = new HashMap<>();
		for (TrabalhoConclusao trabalho : trabalhosBD){
			try {
				
				if (trabalhos.contains(trabalho)){
					Producao producao = mapaProducao.get(trabalho);
					Producao novaProducao = CloneUtil.clone(producao);
					novaProducao.setId(0);
					novaProducao.setPrograma(programaDestino);
					novaProducao.setAutores(null);
					novaProducao.setValores(null);
					
					if (ValidatorUtil.isNotEmpty(producao.getProjeto()))
						novaProducao.setProjeto(projetoPesquisaDePara.get(producao.getProjeto()));
					
					if (ValidatorUtil.isNotEmpty(producao.getAreaConcentracao()))
						novaProducao.setAreaConcentracao(areaDePara.get(producao.getAreaConcentracao()));
					
					if (ValidatorUtil.isNotEmpty(producao.getLinhaPesquisa()))
						novaProducao.setLinhaPesquisa(linhaDePara.get(producao.getLinhaPesquisa()));
					
					if (producao.getInstituicaoEnsino().equals(iesOrigem))
						novaProducao.setInstituicaoEnsino(iesDestino);
					
					TrabalhoConclusaoOrientador orientador = mapaOrientacao.get(trabalho);
					TrabalhoConclusaoOrientador novoOrientador = CloneUtil.clone(orientador);
					novoOrientador.setId(0);
					novoOrientador.setTrabalhoConclusao(null);
					novoOrientador.setRelacionamentoPessoa(relacionamentoDePara.get(orientador.getRelacionamentoPessoa()));
					novoOrientador.setOrientacao(orientacaoDePara.get(orientador.getOrientacao()));
					
					saveProducao(novaProducao, novoOrientador.getOrientacao().getDiscente());
					
					TrabalhoConclusao novoTrabalho = CloneUtil.clone(trabalho);
					novoTrabalho.setId(0);
					novoTrabalho.setPrograma(programaDestino);
					novoTrabalho.setProducao(novaProducao);
					novoTrabalho.setProducoesAssociadas(null);
					novoTrabalho.setMembrosBancaExaminadora(new ArrayList<BancaExaminadora>());
					novoTrabalho.setFinanciadores(new ArrayList<TrabalhoConclusaoFinanciador>());
					
					if (ValidatorUtil.isNotEmpty(trabalho.getAtividadeAtuacao())){
						AtividadeAtuacao novaAtividade = CloneUtil.clone(trabalho.getAtividadeAtuacao());
						novaAtividade.setId(0);
						novoTrabalho.setAtividadeAtuacao(novaAtividade);
					} else
						novoTrabalho.setAtividadeAtuacao(new AtividadeAtuacao());
						
					doPreSave(novoTrabalho);
					
					saveTrabalhoConclusao(novoTrabalho, false);
					
					saveAtividadeAtuacao(novoTrabalho);

					if (ValidatorUtil.isNotEmpty(trabalho.getFinanciadores())){
						for (TrabalhoConclusaoFinanciador financiador : trabalho.getFinanciadores()){
							
							if (financiadorDePara.containsKey(financiador.getProgramaFinanciador())){
								TrabalhoConclusaoFinanciador novoFinanciador = CloneUtil.clone(financiador);
								novoFinanciador.setId(0);
								novoFinanciador.setTrabalhoConclusao(null);
								novoFinanciador.setProgramaFinanciador(financiadorDePara.get(financiador.getProgramaFinanciador()));
								
								novoTrabalho.getFinanciadores().add(novoFinanciador);
							}
						}
					}
					saveFinanciadores(novoTrabalho);
					
					saveOrientador(novoTrabalho, novoOrientador);
					
					if (ValidatorUtil.isNotEmpty(trabalho.getMembrosBancaExaminadora())){
						for (BancaExaminadora membro : trabalho.getMembrosBancaExaminadora()){
							
							if (relacionamentoDePara.containsKey(membro.getRelacionamentoPessoa())){
								BancaExaminadora novoMembro = CloneUtil.cloneCloneable(membro);
								novoMembro.setId(0);
								novoMembro.setTrabalhoConclusao(null);
								novoMembro.setRelacionamentoPessoa(relacionamentoDePara.get(membro.getRelacionamentoPessoa()));
								novoMembro.setDocente(null);
								novoMembro.setDiscente(null);
								novoMembro.setPartExterno(null);
								
								if (ValidatorUtil.isNotEmpty(membro.getDocente()))
									novoMembro.setDocente(docenteDePara.get(membro.getDocente()));
								else if (ValidatorUtil.isNotEmpty(membro.getDiscente()))
									novoMembro.setDiscente(discenteDePara.get(membro.getDiscente()));
								else if (ValidatorUtil.isNotEmpty(membro.getPartExterno()))
									novoMembro.setPartExterno(participanteDePara.get(membro.getPartExterno()));
								
								novoTrabalho.getMembrosBancaExaminadora().add(novoMembro);
							}
						}
					}
					saveBancaExaminadora(novoTrabalho, orientador);
					
					trabalhoDePara.put(trabalho, novoTrabalho);
					if (status != null)
						status.notificaValorStatusMigracao(TrabalhoConclusao.class, trabalho.getId(), novoTrabalho.getId());
				}
			} catch (Exception e) {
				NegocioException ex = new NegocioException("Ocorreu um erro ao salvar a fusão do trabalho de conclusão "+trabalho.getProducao().getNome()+".", e);
				if (e instanceof NegocioException)
					ex.setListaMensagens(((NegocioException) e).getListaMensagens());
				
				throw ex;
			}
		}
		return trabalhoDePara;
		
	}
	
	/**
	 * Finzaliza a participação em projetos de pesquisa passando a data de fim de vinculo
	 * @param discente
	 * @param dtFimVinculo
	 * @throws DAOException
	 */
	private void fecharParticipacoesProjetoPesquisa(Discente discente, Date dtFimVinculo) throws DAOException {
		List<MembroProjeto> membros= getDao(MembroProjetoDao.class).findByProgramaDiscente(discente.getId(), discente.getPrograma().getId());
		
		if(isNotEmpty(membros)){
			for(MembroProjeto mp : membros) {
				if(mp.getDataFim() == null && (!dtFimVinculo.before(mp.getDataInicio()))) {
					mp.setDataFim(dtFimVinculo);
					trabalhoConclusaoDao.updateField(MembroProjeto.class, mp.getId(), "dataFim", dtFimVinculo);
				}
			}
		}
	}
	
	public boolean validaDadosGerais(TrabalhoConclusao tcc, Discente discenteAutor, String abreviatura, boolean isModalidadeProfissional) throws DAOException, NegocioException {
		return validador.validaDadosGerais(tcc, discenteAutor, abreviatura, isModalidadeProfissional);
	}
	
	public void validaDetalhamento(TrabalhoConclusao tcc) throws DAOException, NegocioException {
		validador.validaDetalhamento(tcc);
	}
	
	public ListaMensagens validaBancaExaminadora(TrabalhoConclusao tcc, Discente discenteAutor, TrabalhoConclusaoOrientador orientador, 
			Orientacao orientacaoAux, boolean isAlterarOrientador) throws DAOException, NegocioException {
		return validador.validaBancaExaminadora(tcc, discenteAutor, orientador, orientacaoAux, isAlterarOrientador);
	}
	
	public void validaDocumentosEJustificativa(TrabalhoConclusao tcc) throws DAOException, NegocioException {
		validador.validaDocumentosEJustificativa(tcc);
	}
	
	public ListaMensagens validaAddMembro(BancaExaminadora membroBancaExaminadora, Discente discenteAutor, TrabalhoConclusaoOrientador orientador, 
			TrabalhoConclusao obj, ListaMensagens lista) throws DAOException, NegocioException {
		return validador.validaAddMembro(membroBancaExaminadora, discenteAutor, orientador, obj, lista);
	}
	
	public ListaMensagens validaAddFinanciador(TrabalhoConclusao obj, TrabalhoConclusaoFinanciador trabalhoConclusaoFinanciador, ListaMensagens listaMensagem) throws DAOException, NegocioException {
		return validador.validaAddFinanciador(obj, trabalhoConclusaoFinanciador, listaMensagem);
	}
	
}
