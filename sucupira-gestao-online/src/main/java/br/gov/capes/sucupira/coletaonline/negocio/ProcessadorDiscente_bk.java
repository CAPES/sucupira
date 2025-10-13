package br.gov.capes.sucupira.coletaonline.negocio;
//package br.gov.capes.sucupira.coletaonline.negocio;
//
//import java.text.ParseException;
//import java.util.ArrayList;
//import java.util.Date;
//import java.util.List;
//
//import javax.ejb.Stateless;
//import javax.inject.Inject;
//
//import br.gov.capes.arq.exceptions.DAOException;
//import br.gov.capes.arq.exceptions.NegocioException;
//import br.gov.capes.arq.helper.Pair;
//import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
//import br.gov.capes.arq.util.CalendarUtil;
//import br.gov.capes.arq.util.StringUtil;
//import br.gov.capes.arq.util.ValidatorUtil;
//import br.gov.capes.comum.ppg_gestao.util.ProgramaUtil;
//import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
//import br.gov.capes.corporativo.dao.PapelPessoaDao;
//import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
//import br.gov.capes.corporativo.dominio.GrauAcademico;
//import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
//import br.gov.capes.corporativo.dominio.NomeAbnt;
//import br.gov.capes.corporativo.dominio.Pais;
//import br.gov.capes.corporativo.dominio.PapelPessoa;
//import br.gov.capes.corporativo.dominio.Pessoa;
//import br.gov.capes.corporativo.dominio.PessoaFisica;
//import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
//import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
//import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
//import br.gov.capes.discentelegado.dao.DiscenteLegadoDao;
//import br.gov.capes.sucupira.coletaonline.dao.AutorProducaoDao;
//import br.gov.capes.sucupira.coletaonline.dao.BancaExaminadoraDao;
//import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
//import br.gov.capes.sucupira.coletaonline.dao.DiscenteSituacaoCursoDao;
//import br.gov.capes.sucupira.coletaonline.dao.DiscenteSituacaoDao;
//import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
//import br.gov.capes.sucupira.coletaonline.dao.DocenteTurmaDao;
//import br.gov.capes.sucupira.coletaonline.dao.MembroProjetoDao;
//import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
//import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoDao;
//import br.gov.capes.sucupira.coletaonline.dominio.Discente;
//import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
//import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacaoCurso;
//import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
//import br.gov.capes.sucupira.coletaonline.integracaodiscentelegado.ServicoDiscenteLegado;
//import br.gov.capes.sucupira.curso.dao.CursoDao;
//import br.gov.capes.sucupira.curso.dominio.Curso;
//import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
//import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
//import br.gov.capes.sucupira.gestaoppg.dao.SituacaoCursoDao;
//import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
//
///**
// * Responsável por realizar as validações das regras de negócio que 
// * envolve a manutenção de Discentes
// * 
// * @author Jusabe Samuel
// *
// */
////@Stateless
//public class ProcessadorDiscente extends ProcessadorPessoa{
//	
//	/** Realiza a sincronização do Discente no Sucupira ao Discente legado */
//	@Inject
//	private ServicoDiscenteLegado servicoDiscenteLegado;
//	
//	/** Responsável pelas consultas referentes ao Discente */
//	@Inject
//	private DiscenteDao dao;
//	
//	/** Responsável pelas consultas referentes ao Papel Pessoa */
//	@Inject
//	private PapelPessoaDao papelDao;
//	
//	/** Responsável pelas consultas referentes ao relacionamento Pessoa */
//	@Inject
//	private RelacionamentoPessoaDao relPessoaDao;
//	
//	@Inject
//	private ParticipanteExternoDao participanteDao;
//	
//	@Inject
//	private DocenteDao docenteDao;
//	
//	@Inject
//	private ProgramaDao programaDao;
//	
//	/**
//	 * Responsável por cadastrar um {@link Discente}
//	 * 
//	 * @param discente
//	 * @throws NegocioException 
//	 * @throws DAOException 
//	 * @throws ParseException 
//	 */
//	public void cadastrarAlterar(	Discente discente, List<NomeAbnt> abreviaturas, List<NomeAbnt> abreviaturasRemovidas, 
//									ProgramaInstituicaoEnsino programaIes,
//									boolean isAlterar) throws NegocioException, DAOException{
//
//		validate(discente, isAlterar, false);
//		
//		validatePeriodoAtividadeDiscenteProgramaIES(discente, programaIes);
//		
//		/* Salva/Atualiza os dados do discente. */
//		salvaAtualizaDiscenteReceita(discente);
//		
//		/* Salva o relacionamento entre o Discente e seu Orientador. */
//		associaDiscenteOrientador(discente, programaIes);
//		
//		/* Associa o Discente com curso e situação */
//		guardaHistoricoSitucaoCurso(discente, discente.getSituacao(), discente.getDataAlteracaoSituacao());
//		
//		/* Atualiza as abreviaturas do discente. */
//		salvarAbreviaturas(discente.getPessoaFisica(), abreviaturas, abreviaturasRemovidas);
//
//		/* Sincroniza o discenteSucupira com o discenteLegado */
//		sincronizaDiscenteLegado(discente);
//	}
//	
//	/**
//	 * Responsável por sincronizar o {@link Discente} do Sucupira com o {@link Discente} legado
//	 * 
//	 * @param discente
//	 * @throws DAOException 
//	 * @throws NegocioException 
//	 */
//	public void sincronizaDiscenteLegado(Discente discente) throws DAOException, NegocioException {
//		
//		getGenericDao().detach(discente);
//		
//		Discente discenteToSincronize = getDao(DiscenteDao.class).findByDiscente(discente.getId());
//		discenteToSincronize.setSituacaoAtual(getDao(DiscenteSituacaoCursoDao.class).findAtualByDiscente(discente.getId()));
//		discenteToSincronize.setDataMatricula(getDao(DiscenteSituacaoCursoDao.class).findDataMatriculaDiscente(discente.getId()));
//		
//		/* Sincroniza o discenteSucupira com o discenteLegado */
//		servicoDiscenteLegado.sincronizar(discenteToSincronize);
//	}
//	
//	/**
//	 * Responsável por salvar um {@link Discente} de doutorado. Somente se o programa possuir cursos de doutorado,
//	 * o discente seja de mestrado acadêmico e a situação seja de mundaça de nível
//	 * 
//	 * @param discente
//	 * @throws DAOException
//	 * @throws NegocioException 
//	 */
//	public void salvarDiscenteDoutorado(Discente discente) throws DAOException, NegocioException {
//		
//		//Verifico se existe um curso de doutorado ativo
//		Curso curso = getDao(CursoDao.class).findAtivoByGrauAcademicoPrograma(GrauAcademico.DOUTORADO, discente.getPrograma().getId());
//		
//		if(curso != null){			
//			/** Verifico se já existe um discente de doutorado para a pessoa em questão */
//			Discente dDoutorado = getDao(DiscenteDao.class).findByRelPessoaProgramaGrauAcademico(discente.getRelacionamentoPessoa().getId(), discente.getPrograma().getId(), GrauAcademico.DOUTORADO);
//
//			if(dDoutorado != null) {	
//				if(dDoutorado.getDataExclusao() != null){
//					persistirDiscenteDoutorado(discente, dDoutorado, curso);
//				}
//			}else{
//				dDoutorado = new Discente();
//				persistirDiscenteDoutorado(discente, dDoutorado, curso);
//			}
//			
//			sincronizaDiscenteLegado(dDoutorado);
//		}
//	}
//	
//	/**
//	 * Persiste o {@link Discente} de doutorado na base
//	 * 
//	 * @param dMestrado
//	 * @param dDoutorado
//	 * @param curso
//	 * @throws DAOException
//	 * @throws NegocioException
//	 */
//	private void persistirDiscenteDoutorado(Discente dMestrado, Discente dDoutorado, Curso curso) throws DAOException, NegocioException{
//		dDoutorado.setDataCadastro(new Date());
//		dDoutorado.setDataExclusao(null);
//		
//		dDoutorado.setPrograma(dMestrado.getPrograma());
//		dDoutorado.getAssociacaoIesDiscenteAtual().setInstituicaoEnsino(dMestrado.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino());
//		dDoutorado.getAssociacaoIesDiscenteAtual().setProgramaInstituicaoEnsino(dMestrado.getAssociacaoIesDiscenteAtual().getProgramaInstituicaoEnsino());
//		dDoutorado.setRelacionamentoPessoa(dMestrado.getRelacionamentoPessoa());
//		
//		dDoutorado.setGrauAcademico(new GrauAcademico(GrauAcademico.DOUTORADO));
//		
//		dDoutorado.setCurso(curso);
//		dDoutorado.setMinterDinter(dMestrado.getMinterDinter());
//		
//		save(dDoutorado);
//		
//		/** Salvando a situação do discente como matriculado */
//		DiscenteSituacaoCurso discenteSituacaoCurso = new DiscenteSituacaoCurso();
//		
//		if(dMestrado.getSituacaoAtual() != null && 
//			(dMestrado.getSituacaoAtual().getDiscenteSituacao().isMudancaSemDefesa() 
//				|| dMestrado.getSituacaoAtual().getDiscenteSituacao().isMudancaComDefesa()))
//			discenteSituacaoCurso.setData(dMestrado.getDataMatricula());
//		else
//			discenteSituacaoCurso.setData(new Date());
//		
//		discenteSituacaoCurso.setDataCadastro(new Date());
//		discenteSituacaoCurso.setDiscente(dDoutorado);
//		discenteSituacaoCurso.setDiscenteSituacao(new DiscenteSituacao(DiscenteSituacao.MATRICULADO));
//
//		save(discenteSituacaoCurso);
//		
//		dDoutorado.setSituacao(discenteSituacaoCurso.getDiscenteSituacao());
//		dDoutorado.setSituacaoAtual(discenteSituacaoCurso);
//		update(dDoutorado);
//	}
//	
//	/**
//	 * Responsável por persistir os dados pessoais do {@link Discente}
//	 * 
//	 * @param discente
//	 * @throws DAOException 
//	 * @throws NegocioException 
//	 */
//	private void salvaAtualizaDiscenteReceita(Discente discente) throws DAOException, NegocioException{
//
//		obterPessoa(discente);
//		
//		obterRelacionamento(discente);
//		
//		obterDiscente(discente);
//	}
//	
//	/**
//	 * Método responsável por obter uma pessoa para o {@link Discente}
//	 * 
//	 * Bem como um correio eletrônico.
//	 * @param discente
//	 * @throws DAOException
//	 * @throws NegocioException 
//	 */
//	private void obterPessoa(Discente discente) throws DAOException, NegocioException {
//		PessoaFisica pessoaAux = (PessoaFisica) discente.getPessoa();
//		
//		pessoaAux.setNmPessoa(pessoaAux.getNmPessoa().toUpperCase());
//		pessoaAux.setTpPessoa('F');
//		pessoaAux.setIdentificadorRegistrado(discente.getIdentificador());
//		pessoaAux.setDsIdentificadorRegistrado(discente.getIdentificador().getNumeroIdentificadorRegistrado());
//		pessoaAux.setPaisExpedidor(getGenericDao().findByPrimaryKey(discente.getPessoa().getPaisExpedidor()));
//		
//		Pais nacionalidade = getGenericDao().findByPrimaryKey(discente.getPessoa().getPais());		
//		pessoaAux.setPais(nacionalidade);
//		pessoaAux.setNacionalidade(nacionalidade);
//		
//		discente.getIdentificador().setPaisExpedidor(discente.getPessoa().getPaisExpedidor());
//		discente.getIdentificador().setDhUltimaAlteracao(new Date());
//		discente.getIdentificador().setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
//					
//		pessoaAux.setTipoIdentificador(discente.getIdentificador().getTipoIdentificadorRegistrado());
//
//		if(pessoaAux.getIdentificadoresRegistrados() == null){
//			discente.getPessoa().setIdentificadoresRegistrados(new ArrayList<IdentificadorRegistrado>());
//			pessoaAux.getIdentificadoresRegistrados().add(discente.getIdentificador());
//		}
//		
//		if(ValidatorUtil.isEmpty(discente.getPessoa().getIdentificadoresRegistrados())) {
//			pessoaAux.setIdentificadoresRegistrados(null);
//		}		
//		if(ValidatorUtil.isEmpty(discente.getPessoa().getEnderecosFisicos())) {
//			pessoaAux.setEnderecosFisicos(null);
//		}		
//		if(ValidatorUtil.isEmpty(discente.getPessoa().getTelefones())) {
//			pessoaAux.setTelefones(null);
//		}		
//		if(ValidatorUtil.isEmpty(discente.getPessoa().getEnderecosURL())) {
//			pessoaAux.setEnderecosURL(null);
//		}
//		
//		/* Seta o email na pessoa. */
//		pessoaAux.setCorreioEletronico(discente.getCorreioDiscente());
//		
//		atualizarEmails(pessoaAux, pessoaAux.getCorreioEletronico());
//		
//		atualizarEndereco(pessoaAux.getEnderecosFisicos(), discente.getPrograma());
//		
//		/*Cadastra a pessoa*/
//		servicoPessoa.cadastrarPessoaFisica(pessoaAux, getUsuarioLogado().getLogin());
//		
//		discente.setPessoaFisica(pessoaAux);
//	}
//
//	/**
//	 * Responsável por obter o {@link Discente}, caso ele já exista na base
//	 * 
//	 * @param discente
//	 * @throws NegocioException
//	 * @throws DAOException 
//	 */
//	private void obterDiscente(Discente discente) throws NegocioException, DAOException {
//		
//		/* Se o novo nível é graduação, então deve ser removido as orientações */
//		if(discente.getGrauAcademico().isGraduacao()){
//			discente.setCurso(null);
//			removerOrientacoes(discente);
//		}
//		
//		discente.getAssociacaoIesDiscenteAtual().setProgramaInstituicaoEnsino(
//				getDao(ProgramaInstituicaoEnsinoDao.class).findProjetadoByIesPrograma(discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId(), 
//						discente.getPrograma().getId()));
//		
//		/* A situação atual será atualizada no método guardaHistoricoSitucaoCurso */
//		discente.setSituacaoAtual(null);
//		
//		if(isEmpty(discente.getDataCadastro()))
//			discente.setDataCadastro(new Date());
//		
//		if(isEmpty(discente.getMinterDinter()))
//			discente.setMinterDinter(null);
//		
//		discente.setDiscenteSituacoesCurso(null);
//		
//		save(discente);
//	}
//	
//	/**
//	 * Responsável por remover todas as orientações de um {@link Discente}
//	 * 
//	 * @param discente
//	 * @throws DAOException
//	 */
//	private void removerOrientacoes(Discente discente) throws DAOException{
//		discente.setOrientadores(null);
//		discente.setOrientadoresRemovidos(null);
//		
//		if(discente.getId() > 0){
//			List<Orientacao> orientacoes = getDao(DiscenteDao.class).findOrientadores(discente.getId());
//			for(Orientacao or : orientacoes)
//				remove(or);
//		}
//	}
//
//	/**
//	 * Responsável por obter um relacionamento para o {@link Discente}
//	 * 
//	 * @param discente
//	 * @throws DAOException 
//	 */
//	private void obterRelacionamento(Discente discente) throws DAOException {
//
//		RelacionamentoPessoa relPessoa = null;
//		
//		if(ValidatorUtil.isEmpty(discente.getRelacionamentoPessoa()) 
//				|| getDao(DiscenteDao.class).findIdIesByDiscente(discente.getId()) != discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId() ) {
//			
//			/* Recupera o papel da Instituição de Ensino. */
//			PapelPessoa papelIes = obterPapelPessoa(discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino(), TipoPapelPessoa.TIPO_PAPEL_IES);
//			
//			/* Recupera o papel do discente, se já existir. Caso não exista, cria o papel. */
//			PapelPessoa papelDiscente = obterPapelPessoa(discente.getPessoa(), TipoPapelPessoa.TIPO_PAPEL_DISCENTE);
//			
//			/* Verifica se já existe um RelacionamentoPessoa */
//			relPessoa = relPessoaDao.findRelacionamentoPessoaBySubPapelSuperPapel(
//							discente.getPessoa().getId(), papelDiscente.getTipoPapel().getId(), 
//							discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId(), 
//							papelIes.getTipoPapel().getId(),0);
//
//			if(relPessoa == null){
//				relPessoa = new RelacionamentoPessoa();
//				relPessoa.setSuperPapel(papelIes);
//				relPessoa.setSubPapel(papelDiscente);
//				relPessoa.setTipoRelacionamento(new TipoRelacionamentoPessoa(TipoRelacionamentoPessoa.TIPO_DISCENCIA));
//				relPessoa.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
//			}
//			
//		} else {
//			relPessoa = getGenericDao().findByPrimaryKey(discente.getRelacionamentoPessoa());			
//		}		
//		
//		/* Seta o RelacionamentoPessoa do Discente. */
//		servicoPessoa.ativarRelacionamento(relPessoa);	
//		
//		/* Isso é necessário caso o relacionamento do discente mudou */
//		if(discente.getId() > 0)
//			atualizarReferenciasPrograma(discente.getRelacionamentoPessoa().getId(), relPessoa.getId(), discente.getPrograma().getId(), discente.getId(), 0, 0);
//		
//		discente.setRelacionamentoPessoa(relPessoa);
//	}
//
//	/**
//	 * Responsável por guardar o histórico da situação do {@link Discente} no curso
//	 * 
//	 * @param discente
//	 * @param novaSituacao
//	 * @param dataAltSituacao
//	 * @throws DAOException 
//	 * @throws NegocioException 
//	 */
//	private void guardaHistoricoSitucaoCurso(Discente discente, DiscenteSituacao novaSituacao, Date dataAltSituacao) throws DAOException, NegocioException{
//		
//		DiscenteSituacaoCurso situacaoAtual = getDao(DiscenteSituacaoCursoDao.class).findAtualByDiscente(discente.getId());
//		
//		/** Não possui situação, ou seja, está se matriculando */
//		if(situacaoAtual == null){
//			salvaNovoRegistroSituacao(discente, novaSituacao, dataAltSituacao);
//
//		}else{
//			/** Verifico se a situação do discente mudou */
//			if( (situacaoAtual.getDiscenteSituacao().getId() != novaSituacao.getId())){
//				salvaNovoRegistroSituacao(discente, novaSituacao, dataAltSituacao);
//				
//			}else{
//				
//				/** Caso a situação não tenha mudado, apenas atualizo o registro */
//				situacaoAtual.setData(dataAltSituacao);
//				update(situacaoAtual);
//
//				discente.setSituacaoAtual(situacaoAtual);		
//				update(discente);
//			}
//		}
//		
//		if(getDao(TrabalhoConclusaoDao.class).findProjetadoByDiscente(discente.getId()) != null)
//			atualizarDataMatricula(discente);
//		
//		if(discente.getSituacaoAtual().getDiscenteSituacao().isMudancaSemDefesa())
//			salvarDiscenteDoutorado(discente);
//		
//		if(!discente.getGrauAcademico().isGraduacao() && discente.getSituacao().isSaida() && !discente.getSituacao().isMudancaSemDefesa())
//			fecharOrientacoes(discente.getOrientadores(), dataAltSituacao);
//	}
//	
//	/**
//	 * Fecha todas as orientações em aberto
//	 * 
//	 * @param orientadores
//	 * @throws DAOException
//	 */
//	public void fecharOrientacoes(List<Orientacao> orientadores, Date dataAltSituacao) throws DAOException {
//		for(Orientacao o : orientadores){
//			if(o.getFim() == null || o.getFim().after(dataAltSituacao)){
//				o.setFim(dataAltSituacao);
//				update(o);
//			}
//		}
//	}
//	
//	/**
//	 * Responsável por atualizar a data de matricula do {@link Discente}
//	 * 
//	 * @param discente
//	 * @throws DAOException 
//	 */
//	private void atualizarDataMatricula(Discente discente) throws DAOException {
//
//		DiscenteSituacaoCurso sitMatricula = getDao(DiscenteSituacaoCursoDao.class).findSituacaoMatricula(discente.getId());
//		
//		if(!discente.getDataMatricula().equals(sitMatricula.getData())){
//			sitMatricula.setData(discente.getDataMatricula());
//			update(sitMatricula);
//	
//			sitMatricula.setDiscente(discente);
//			servicoDiscenteLegado.atualizarDataMatricula(sitMatricula);
//		}
//	}
//
//	/**
//	 * Salva um novo registro de situação para o {@link Discente}
//	 * @param discente
//	 * @param calendarioVigente
//	 * @param novaSituacao
//	 * @param ultimaAlteracao
//	 * @throws DAOException
//	 */
//	private void salvaNovoRegistroSituacao(Discente discente, DiscenteSituacao novaSituacao, Date ultimaAlteracao) throws DAOException{
//		DiscenteSituacaoCurso discenteSituacaoCurso = new DiscenteSituacaoCurso();
//		discenteSituacaoCurso.setData(ultimaAlteracao);
//		discenteSituacaoCurso.setDiscente(discente);
//		discenteSituacaoCurso.setDiscenteSituacao(novaSituacao);
//		discenteSituacaoCurso.setDataCadastro(new Date());
//		save(discenteSituacaoCurso);		
//		
//		discente.setSituacao(discenteSituacaoCurso.getDiscenteSituacao());
//		discente.setSituacaoAtual(discenteSituacaoCurso);
//		update(discente);
//	}
//	
//	/**
//	 * Associa o {@link Discente} ao seu orientador
//	 * 
//	 * @param discente
//	 * @param discenteProgramaIes
//	 * @throws DAOException 
//	 * @throws NegocioException 
//	 */
//	private void associaDiscenteOrientador(Discente discente, ProgramaInstituicaoEnsino programaIes) throws DAOException, NegocioException{
//		
//		if(discente.getOrientadoresRemovidos() != null){
//			for(Orientacao or : discente.getOrientadoresRemovidos()){
//				or.setDiscente(discente);
//				remove(or);
//			}
//		}
//		
//		if(discente.getOrientadores() != null){
//			for(Orientacao or: discente.getOrientadores()) {	
//				or.setDiscente(discente);
//				or.setRelacionamentoDiscente(discente.getRelacionamentoPessoa());
//				
//				save(or);
//			}
//		}
//	}	
//	
//	/**
//	 * Responsável por obter um papel pessoa baseado na pessoa e o tipo do papel
//	 * 
//	 * @param pessoa
//	 * @param idTipoPapelPessoa
//	 * @return
//	 * @throws DAOException
//	 */
//	private PapelPessoa obterPapelPessoa(Pessoa pessoa, long idTipoPapelPessoa) throws DAOException{
//		
//		PapelPessoa papel = papelDao.findProjetadoByPessoaTipoPapel(pessoa.getId(), idTipoPapelPessoa);
//		if(isEmpty(papel)){
//			papel = new PapelPessoa();
//			papel.setPessoa(pessoa);
//			papel.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
//			
//			papel.setTipoPapel(new TipoPapelPessoa(idTipoPapelPessoa));
//			papel.setNrVersao(1);
//
//			servicoPessoa.cadastrarPapel(papel);
//		}
//		
//		return papel;
//	}
//	
//	/**
//	 * Responsável por validar o cadastro/alteração do {@link Discente}
//	 * 
//	 * @param discente
//	 * @param isAlterar
//	 * @param isWebService
//	 * @throws NegocioException
//	 * @throws DAOException
//	 */
//	private void validate(Discente discente, boolean isAlterar, boolean isWebService) throws NegocioException, DAOException{
//		
//		boolean emAssociacao = programaDao.isProgramaEmAssociacao(discente.getPrograma().getId());
//		
//		validateCadastroPessoaDiscente(discente, emAssociacao);
//		
//		for (Curso curso : getDao(CursoDao.class).findByPrograma(discente.getPrograma().getId())) {
//			if(curso.isEmDesativacao() && curso.getGrauAcademico().getId() == discente.getGrauAcademico().getId() && !isAlterar){
//				throw new NegocioException("Não é possível inserir discentes para este nível, pois o curso está em desativação.");
//			}
//			if(curso.isEmProjeto() && curso.getGrauAcademico().getId() == discente.getGrauAcademico().getId() && !isAlterar){
//				throw new NegocioException("Não é possível inserir discentes para este nível, pois o curso está em projeto.");
//			}
//		}
//		
//		if(discente.getPessoa().getId() > 0){
//			Discente dBanco = dao.findSituacaoAtualDiscenteByIdPessoaIdProgramaIdDiscente(discente.getPessoa().getId(), discente.getPrograma().getId(), discente.getId());
//			
//			if (ValidatorUtil.isNotEmpty(dBanco)) {
//				if (dBanco.getSituacaoAtual().isEntrada()) {
//					throw new NegocioException("Não é possível cadastrar o discente, pois ele já possui associação com o programa na IES \'" + discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getNomeSigla() +"\'.");
//				} else {
//					if (emAssociacao)
//						throw new NegocioException("Não é possível cadastrar o discente no programa, pois essa pessoa já possui um cadastro ativo/finalizado na IES \'" + discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getNomeSigla() +"\' " +
//							"como discente no ano " + CalendarUtil.getAno(dBanco.getSituacaoAtual().getData()) + ".");
//					else
//						throw new NegocioException("Não é possível cadastrar o discente no programa, pois essa pessoa já possui um cadastro finalizado como discente no ano " + CalendarUtil.getAno(dBanco.getSituacaoAtual().getData()) + ", no programa.");
//				}
//			}
//		}
//		
//		List<Curso> cursosDiscente = getDao(CursoDao.class).findByPrograma(discente.getPrograma().getId());
//		
//		for (Curso curso : cursosDiscente) {
//			if(curso.getGrauAcademico().equals(discente.getGrauAcademico()))
//				if(discente.getDataMatricula().before(curso.getInicioFuncionamento()))
//					throw new NegocioException("Não é possível cadastrar o discente com uma data de matrícula menor que a data de início do curso. "
//							+ "A data deve ser igual ou posterior a data de início do curso.");
//		}
//		
//		if(discente.getId() > 0){
//			Discente discenteBanco = getDao(DiscenteDao.class).findByDiscente(discente.getId());
//			if(discenteBanco.getGrauAcademico().getId() != discente.getGrauAcademico().getId()){
//				
//				if(!isEmpty(discente.getAssociacaoIesDiscenteAtual().getIdDiscenteLegado()) && !isEmpty(discente.getDiscenteLegado().getBolsas()))
//					throw new NegocioException("Não é possível alterar o nível do discente, pois o mesmo possui bolsa(s).");
//				
//				if(getDao(TrabalhoConclusaoDao.class).findProjetadoByDiscente(discente.getId()) != null)
//					throw new NegocioException("Não é possível alterar o nível do discente, pois ele possui um trabalho de conlusão associado.");
//			
//				if(!isEmpty(discente.getAssociacaoIesDiscenteAtual().getIdDiscenteLegado()))
//					servicoDiscenteLegado.checkSacFechado(discente);
//			}
//			
//			/* Se mudou a IES */
//			if(getDao(DiscenteDao.class).findIdIesByDiscente(discente.getId()) != discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId())
//				validateRemocaoOrMudancaIes(discenteBanco, true);
//		}
//		
//		if(!isWebService)
//			validateSituacao(discente);
//
//		discente.setDataMatricula(CalendarUtil.descartarHoras(discente.getDataMatricula()));
//
//		if(!discente.getGrauAcademico().isGraduacao()){
//			for(Orientacao or : discente.getOrientadores()){
//				or.setInicio((CalendarUtil.descartarHoras(or.getInicio())));
//				if(!CalendarUtil.isOrdemTemporal(discente.getDataMatricula(), or.getInicio(), true))
//					throw new NegocioException("O início da orientação deve ser maior ou igual à data de matrícula: "+StringUtil.formataData(discente.getDataMatricula())+" .");
//				
//				if(isWebService && discente.getDataAlteracaoSituacao() != null){
//					if(or.getInicio().after(discente.getDataAlteracaoSituacao()))
//						throw new NegocioException("O início da orientação deve ser menor ou igual à data da situação: "+StringUtil.formataData(discente.getDataAlteracaoSituacao())+" .");	
//					
//				}
//				
//				if(!isWebService && (discente.getSituacao().isSaida() && !CalendarUtil.isOrdemTemporal(or.getInicio(), discente.getDataAlteracaoSituacao(), true))){
//					throw new NegocioException("O início da orientação deve ser menor ou igual à data da situação: "+StringUtil.formataData(discente.getDataAlteracaoSituacao())+" .");
//				}
//			}
//			
//			if(getDao(SituacaoCursoDao.class).findAtualByCurso(discente.getCurso().getId()).getTipoSituacao().isDesativado())
//				throw new NegocioException("Não é possível cadastrar ou alterar o discente, pois o curso está desativado.");
//						
//			for(Orientacao o : discente.getOrientadores()) {
//				if(discente.getPessoa().getId() == o.getPessoaOrientador().getId()) {
//					throw new NegocioException("O discente não pode ter como orientador a si próprio.");
//				}
//			}
//		}
//	}
//	
//	/**
//	 * Método que valida a obrigatoriedade da data de matrícula do discente ser igual ou posterior a data de inclusão da instituição de ensino no programa.
//	 * @param discente
//	 * @param programaIes
//	 * @throws NegocioException
//	 */
//	private void validatePeriodoAtividadeDiscenteProgramaIES(Discente discente, ProgramaInstituicaoEnsino programaIes) throws NegocioException{
//		ProgramaInstituicaoEnsino pies = getGenericDao().findByPrimaryKey(programaIes);
//
//		boolean emAssociacao = ProgramaUtil.isProgramaEmAssociacao(pies.getPrograma());
//		
//		if (emAssociacao){
//			if(CalendarUtil.descartarHoras(discente.getDataMatricula()).before(CalendarUtil.descartarHoras(pies.getPeriodoAtual().getDataInclusao())))
//				throw new NegocioException("Para que seja possível cadastrar o discente é necessário que sua data de vínculo com o programa seja maior ou igual a " +
//						"data da associação da instituição de ensino com o programa (" + StringUtil.formataData(pies.getPeriodoAtual().getDataInclusao(), "dd/MM/yyyy") + ").");
//		}
//	}
//	
//	
//	private void validateCadastroPessoaDiscente(Discente discente, boolean emAssociacao) throws NegocioException{
//		
//		if(getDao(IdentificadorRegistradoDao.class).existeIdentificador(discente.getPessoa().getId(), discente.getIdentificador().getTipoIdentificadorRegistrado().getId(), 
//				discente.getIdentificador().getNumeroIdentificadorRegistrado(), discente.getPessoa().getPaisExpedidor() != null ? discente.getPessoa().getPaisExpedidor().getId() : Pais.PAIS_BRASIL))
//				throw new NegocioException("Já existe um " + discente.getIdentificador().getTipoIdentificadorRegistrado().getDsTipoIdentificador() + 
//						" de número " + discente.getIdentificador().getNumeroIdentificadorRegistrado() + 
//						" para o país " + discente.getPessoa().getPaisExpedidor() != null ? discente.getPessoa().getPaisExpedidor().getNmPais() : "Brasil");
//		
//		if (!emAssociacao && discente.getSituacao().isEntrada()) {
//			if (isPeriodoConcomitanteParticipanteExterno(discente))
//				throw new NegocioException("Não é possível realizar o cadastro, pois essa pessoa já está cadastrada como participante externo no programa.");
//			
//			if(isPeriodoConcomitanteDocente(discente))
//				throw new NegocioException("Não é possível realizar o cadastro, pois essa pessoa já está cadastrada como docente no programa.");
//		}
//	}
//	
//	/**
//	 * Valida o {@link Discente} com relação a sua situação no programa
//	 * 
//	 * @param discente
//	 * @throws NegocioException
//	 * @throws DAOException 
//	 */
//	public void validateSituacao(Discente discente) throws NegocioException, DAOException{
//		List<DiscenteSituacaoCurso> listaDsc = getDao(DiscenteSituacaoCursoDao.class).findAtualByPessoaGrauPrograma(discente.getPessoa().getId(), false, discente.getGrauAcademico().getId(), discente.getPrograma().getId());
//
//		for(DiscenteSituacaoCurso dsc : listaDsc){
//			if(discente.getId() != dsc.getDiscente().getId()){
//				
//				if(discente.getId() == 0 && !dsc.isSaida())
//					throw new NegocioException("Essa pessoa ainda está ativa no programa como discente em outro nível.");
//				
//				if(discente.getGrauAcademico().isDoutorado() && !dsc.getDiscenteSituacao().isMudancaSemDefesa() && dsc.getData().after(discente.getDataAlteracaoSituacao()))
//					throw new NegocioException(	"A data da situação deve ser maior que última data registrada para a situação no nível anterior. "+
//												"Caso o nível anterior não esteja listado para o ano corrente, " +
//												"por favor, verifique em outros anos.");
//			}
//		}
//		
//		/* Verifico se já existe uma situação para o discente */
//		if(!isEmpty(discente.getSituacaoAtual())){
//
//			if(discente.getSituacao().isSaida() && discente.getDataMatricula().after(discente.getDataAlteracaoSituacao())){
//				String msgData = StringUtil.formataData(discente.getDataMatricula());
//				throw new NegocioException("Data da Situação: Deve ser maior que a data da matrícula do discente: "+msgData+".");
//			}
//		}
//	}
//	
//	/**
//	 * Atualiza a lista de abreviaturas do {@link Discente}
//	 * @param pessoaFisica
//	 * @param abreviaturas
//	 * @param abreviaturasRemovidas
//	 * @throws DAOException
//	 */
//	public void salvarAbreviaturas(PessoaFisica pessoaFisica, List<NomeAbnt> abreviaturas, List<NomeAbnt> abreviaturasRemovidas) throws DAOException {
//
//		if (abreviaturasRemovidas != null) {
//			for (NomeAbnt n : abreviaturasRemovidas) {
//				if (n.getId() != 0)
//					remove(n);
//			}
//		}
//
//		if (abreviaturas != null) {
//			for (NomeAbnt n : abreviaturas) {
//				n.setPessoaFisica(pessoaFisica);
//				n.setInPrincipal(n.isNomeAbntPrincipal() ? 'S' : 'N');
//				save(n);
//			}
//		}
//	}
//	
//	/**
//	 * Realiza o processamento de remoção do {@link Discente}
//	 * 
//	 * @param discente
//	 * @param usuarioLogado
//	 * @throws DAOException 
//	 * @throws NegocioException 
//	 */
//	public void removerDiscente(Discente discente) throws DAOException, NegocioException {
//		
//		validateRemocaoOrMudancaIes(discente, false);
//		
//		long idRelacionamento = discente.getRelacionamentoPessoa().getId();
//		boolean existeOutro = dao.existeOutroDiscente(0, idRelacionamento, 0, false);
//		
//		discente.setSituacaoAtual(null);
//		discente.setDataExclusao(new Date());
//		update(discente);
//		
//		/** Remoção das orientações do discente */
//		List<Orientacao> orientacoes = getDao(DiscenteDao.class).findOrientadores(discente.getId());
//		for(Orientacao o : orientacoes)
//			remove(o);
//		
//		/* Removendo as situações do discente */
//		List<DiscenteSituacaoCurso> situacoes = getDao(DiscenteSituacaoCursoDao.class).findAllProjetadoByDiscente(discente.getId());
//		for(DiscenteSituacaoCurso dsc : situacoes)
//			remove(dsc);
//		
//		servicoDiscenteLegado.desativarDiscenteLegado(discente);
//		
//		remove(discente);
//
//		/* O serviço deve ser a ultima coisa a ser chamada */
//		if(!existeOutro)
//			servicoPessoa.desativarRelacionamento(idRelacionamento, getUsuarioLogado().getLogin());
//
//	}
//	
//	/**
//	 * Valida as regras de negócios para remoção de um {@link Discente}
//	 * 
//	 * @param discente
//	 * @throws DAOException
//	 * @throws NegocioException
//	 */
//	private void validateRemocaoOrMudancaIes(Discente discente, boolean  isMudancaIes) throws DAOException, NegocioException {
//		
//		String msnErro = isMudancaIes ? "Não é possível alterar a Instituição de Ensino do discente" : "O discente não pôde ser removido";
//		
//		ListaMensagemNegocio lista = new ListaMensagemNegocio();
//
//		if(servicoDiscenteLegado.isSacFechado(discente))
//			lista.addErro(msnErro + ", pois o SAC (Sistema de Acompanhamento de Concessões) encontra-se fechado.");
//		
//		if(!isEmpty(discente.getAssociacaoIesDiscenteAtual().getIdDiscenteLegado())){
//			if(	!getDao(DiscenteLegadoDao.class).findBolsasDiscenteLegadoSituacao(discente.getAssociacaoIesDiscenteAtual().getIdDiscenteLegado(), true, null).isEmpty() || 
//				!getDao(DiscenteLegadoDao.class).findBolsasDeclaratorias(discente.getAssociacaoIesDiscenteAtual().getIdDiscenteLegado(), true, null).isEmpty())
//				lista.addErro(msnErro+", pois possui bolsa(s) associada(s).");
//		}
//		
//		boolean existeOutro = dao.existeOutroDiscente(0, discente.getRelacionamentoPessoa().getId(), discente.getPrograma().getId(), false);
//		
//		if(!existeOutro && getDao(AutorProducaoDao.class).existeAutorAlgumaProducao(discente.getRelacionamentoPessoa().getPessoa().getId(), discente.getPrograma().getId()))
//			lista.addErro(msnErro+", pois possui referência com alguma produção intelectual no ano atual ou em outros anos.");
//		
//		if(getDao(MembroProjetoDao.class).findQtdParticipacaoByCategoriaPrograma(discente.getId(), 0, 0) > 0)
//			lista.addErro(msnErro+", pois possui referência(s) com projeto(s) de pesquisa no ano atual ou em outros anos.");
//
//		if(getDao(BancaExaminadoraDao.class).findQtdParticipacaoByCategoriaPrograma(discente.getId(), 0, 0) > 0)
//			lista.addErro(msnErro+", pois possui referência(s) com banca(s) de trabalho de conclusão no ano atual ou em outros anos.");
//		
//		if(getDao(DocenteTurmaDao.class).findQtdParticipacaoByCategoriaPrograma(discente.getId(), 0, 0) > 0)
//			lista.addErro(msnErro+", pois possui referência(s) com turma(s) no programa no ano atual ou em outros anos.");
//		
//		if(getDao(TrabalhoConclusaoDao.class).possuiTrabalho(discente.getId()))
//			lista.addErro(msnErro+", pois está associado a algum trabalho de conclusão no ano atual ou em outros anos.");
//		
//		if(!lista.isEmpty())
//			throw new NegocioException(lista);
//	}
//	
//	/**
//	 * Método que cadastra os {@link Discente} recebidos através da sincronizacao de 
//	 * dados do webservice
//	 * 
//	 * @param discente
//	 * @param abreviaturas
//	 * @param programaIes
//	 * @throws NegocioException
//	 * @throws DAOException
//	 * @throws ParseException 
//	 */
//	public void cadastrarDiscenteWebService(Discente discente, List<NomeAbnt> abreviaturas, ProgramaInstituicaoEnsino programaIes, List<NomeAbnt> abreviaturasRemovidas) throws NegocioException, DAOException, ParseException{
//		Character saida = '-';  
//		Character entrada = '+';
//
//		discente.setPrograma(programaIes.getPrograma());
//		
//		validate(discente, (discente.getId() > 0), true);
//		
//		/* Salva/Atualiza os dados do discente. */
//		salvaAtualizaDiscenteReceita(discente);
//		/* Salva o relacionamento entre o Discente e seu Orientador. */
//		associaDiscenteOrientador(discente, programaIes);
//		
//		validateSituacao(discente);
//
//		DiscenteSituacaoCurso situacaoAtual = getDao(DiscenteSituacaoCursoDao.class).findAtualByDiscente(discente.getId());
//		//Se a situação for nula, cadastra uma situação de matrícula e uma de saída se houver.
//		if(situacaoAtual == null ){
//		
//			List<DiscenteSituacao> situacoes = getDao(DiscenteSituacaoDao.class).findByGrauTipoSituacaoCodigo(discente.getGrauAcademico().getId(), true, DiscenteSituacao.CHAR_MATRICULADO, entrada);
//			
//			DiscenteSituacao situacaoEntrada = situacoes.get(0);
//			discente.setSituacao(situacaoEntrada);
//			/* Associa o Discente com curso e situação */
//			guardaHistoricoSitucaoCurso(discente, situacaoEntrada, discente.getDataMatricula());
//			
//			//BUSCAR STATUS DESLIGAMENTO
//			if(!isEmpty(discente.getDataAlteracaoSituacao())){
//				DiscenteSituacao situacaoSaida = getDao(DiscenteSituacaoDao.class).findByCodigoValorAtivo(saida);
//				discente.setSituacao(situacaoSaida);
//				guardaHistoricoSitucaoCurso(discente, situacaoSaida, discente.getDataAlteracaoSituacao());
//			}
//			
//		}else{
//			//Se a situação não for nula e for de entrada, atualiza a data de matrícula e cadastra a saída se houver.
//			if(situacaoAtual.isEntrada()){
//				situacaoAtual.setData(discente.getDataMatricula());
//				update(situacaoAtual);
//				discente.setSituacaoAtual(situacaoAtual);
//				update(discente);
//				if(!isEmpty(discente.getDataAlteracaoSituacao())){
//					
//					DiscenteSituacao situacaoSaida = getDao(DiscenteSituacaoDao.class).findByCodigoValorAtivo(saida);
//					discente.setSituacao(situacaoSaida);
//					guardaHistoricoSitucaoCurso(discente, situacaoSaida, discente.getDataAlteracaoSituacao());
//				}
//				
//			//Caso a situação seja de saída, se a data de saída informada for nula, cadastra uma nova situação de matrícula.
//			}else {
//				//Se ambas as datas (matrícula e saída) forem informadas, atualiza a situação de matrícula e a situação atual.
//				if(discente.getDataMatricula()!= null && discente.getDataAlteracaoSituacao()!=null){
//					
//					situacaoAtual.setData(discente.getDataAlteracaoSituacao());
//					update(situacaoAtual);
//					
//					DiscenteSituacaoCurso situacaoMatricula = getDao(DiscenteSituacaoCursoDao.class).findSituacaoMatricula(discente.getId());
//					if(situacaoMatricula != null){
//						situacaoMatricula.setData(discente.getDataMatricula());
//						update(situacaoMatricula);
//					}
//				}else if(discente.getDataAlteracaoSituacao() == null){
//					List<DiscenteSituacao> situacoes = getDao(DiscenteSituacaoDao.class).findByGrauTipoSituacaoCodigo(discente.getGrauAcademico().getId(), true, DiscenteSituacao.CHAR_MATRICULADO, entrada);
//					
//					DiscenteSituacao situacaoEntrada = situacoes.get(0);
//					discente.setSituacao(situacaoEntrada);
//					
//					/* Associa o Discente com curso e situação */
//					guardaHistoricoSitucaoCurso(discente, situacaoEntrada, discente.getDataMatricula());
//				}
//			}
//		}
//		/* Atualiza as abreviaturas do discente. */
//		salvarAbreviaturas((PessoaFisica)discente.getPessoa(), abreviaturas, abreviaturasRemovidas);
//	}
//	
//	/**
//	 * Método que realiza a verificação se existe algum cadastro já existente de Participante Externo no mesmo programa em que o Docente está sendo cadastrado.
//	 * Se houver bloqueia o cadastro.
//	 * @param idPessoa
//	 * @param idPrograma
//	 */
//	private boolean isPeriodoConcomitanteParticipanteExterno(Discente discente) {
//		
//		List<Pair<Date, Date>> datasNoPrograma = participanteDao.findDatasNoPrograma(0, discente.getPessoa().getId(), discente.getPrograma().getId());
//		
//		Date dataAtual = new Date();
//		for (Pair<Date, Date> pares : datasNoPrograma){
//			if (CalendarUtil.isConcomitante(pares.getFirst(),(pares.getSecond() != null ? pares.getSecond() : dataAtual), discente.getDataAlteracaoSituacao(), dataAtual))
//				return true;
//		}
//
//		return false;
//	}
//	
//	/**
//	 * Método que realiza a verificação se existe algum cadastro já existente de Docente no mesmo programa em que o Participante Externo está sendo cadastrado.
//	 * Se houver bloqueia o cadastro.
//	 * @param idPessoa
//	 * @param idPrograma
//	 */
//	private boolean isPeriodoConcomitanteDocente(Discente discente) {
//		
//		List<Pair<Date, Date>> datasNoPrograma = docenteDao.findDatasNoPrograma(0, discente.getPessoa().getId(), discente.getPrograma().getId());
//		
//		Date dataAtual = new Date();
//		for (Pair<Date, Date> pares : datasNoPrograma) {
//			if (CalendarUtil.isConcomitante(pares.getFirst(),(pares.getSecond() != null ? pares.getSecond() : dataAtual), discente.getDataAlteracaoSituacao(), dataAtual))
//				return true;
//		}
//		
//		return false;
//	}
//}