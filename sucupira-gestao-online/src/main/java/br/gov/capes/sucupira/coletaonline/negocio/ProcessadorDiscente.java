package br.gov.capes.sucupira.coletaonline.negocio;


import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import javax.ejb.Stateless;
import javax.inject.Inject;

import org.cadastrodocumentos.execoes.ServicoDocumentosException;
import org.hibernate.exception.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.services.ServicoDocumento;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.PeriodoUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.cadastropessoas.exceptions.FalhaDeValidacao;
import br.gov.capes.cadastropessoas.exceptions.FalhaDominio;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.PapelPessoaDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dao.PessoaFisicaDao;
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.helper.CachePessoasHelper;
import br.gov.capes.sucupira.coletaonline.dao.AutorProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.BancaExaminadoraDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteBolsaDeclaratoriaDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteCadastroDocumentoDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteIesDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteSituacaoCursoDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteTurmaDao;
import br.gov.capes.sucupira.coletaonline.dao.MembroProjetoDao;
import br.gov.capes.sucupira.coletaonline.dao.OrientacaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocVinculoDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoOrientadorDao;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteAfastamento;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteCadastroDocumento;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteIes;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacaoCurso;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacaoDocumento;
import br.gov.capes.sucupira.coletaonline.dominio.MembroProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoOrientador;
import br.gov.capes.sucupira.coletaonline.integracaodiscentelegado.ServicoDiscenteLegado;
import br.gov.capes.sucupira.coletaonline.validador.DiscenteValidador;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaMinterDinterDao;
import br.gov.capes.sucupira.gestaoppg.dao.SituacaoCursoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ArquivoDto;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.helper.BolsaServiceHelper;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dao.MigracaoProgramaDao;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.StatusMigracaoNotificacao;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.helper.MigracaoProgramaHelper;

@Stateless
public class ProcessadorDiscente extends ProcessadorPessoa {

	private final Logger log = LoggerFactory.getLogger(getClass());
	
	/** Responsável pelas consultas referentes ao Discente */
	@Inject
	private DiscenteDao dao;
	
	@Inject
	private CursoDao cursoDao;
	
	@Inject
	private ProgramaInstituicaoEnsinoDao programaInstituicaoEnsinoDao;
	
	@Inject
	private RelacionamentoPessoaDao relPessoaDao;
	
	@Inject
	private PapelPessoaDao papelDao;
	
	@Inject
	private DiscenteIesDao discenteIesDao;
	
	@Inject
	private AutorProducaoDao autorProducaoDao;
	
	/** Realiza a sincronização do Discente no Sucupira ao Discente legado */
	@Inject
	private ServicoDiscenteLegado servicoDiscenteLegado;
	
	@Inject
	private DiscenteSituacaoCursoDao discenteSituacaoDao;
	
	@Inject
	private TrabalhoConclusaoOrientadorDao trabalhoConclusaoOrientadorDao;

	protected ParametroHelper parametroHelper;
	
	@Inject
	private EnvioArquivoService service;
	
	@Inject
	private ServicoDocumento servicoDocumento;
	
	@Inject
	private DiscenteCadastroDocumentoDao discenteCadastroDocumentoDao;
	
	@Inject
	private DiscenteValidador discenteValidador;
	
	@Inject
	private CorreioEletronicoDao correioDao;
	
	
	public ProcessadorDiscente() {
		super();
	}
	
	public ProcessadorDiscente(DiscenteValidador discenteValidador,
								ProgramaDao programaDao,
								DiscenteDao dao2,
								CursoDao cursoDao2,
								DiscenteBolsaDeclaratoriaDao discenteBolsaDeclaratoriaDao2,
								PosDocVinculoDao posDocVinculoDao2,
								CorreioEletronicoDao correioEletronicoDao,
								TrabalhoConclusaoOrientadorDao trabalhoConclusaoOrientadorDao2,
								TrabalhoConclusaoDao trabalhoConclusaoDao2,
								ParticipanteExternoDao participanteDao2,
								DocenteDao docenteDao2,
								DocenteTurmaDao docenteTurmaDao2,
								BancaExaminadoraDao bancaExaminadoraDao2,
								MembroProjetoDao membroProjetoDao2,
								AutorProducaoDao autorProducaoDao2, 
								PapelPessoaDao papelDao2,
								ProgramaInstituicaoEnsinoDao programaInstituicaoEnsinoDao,
								ServicoDiscenteLegado servicoDiscenteLegado2,
								BolsaServiceHelper bolsaServiceHelper2,
								AutorProducaoDao daoAutorProducao, 
								IdentificadorRegistradoDao identificadorRegistradoDao2, 
								MigracaoProgramaDao migracaoDao, 
								MigracaoProgramaHelper migracaoProgramaHelper2,
								SituacaoCursoDao situacaoCursoDao2, 
								PessoaFisicaDao pessoaDao, 
								DiscenteSituacaoCursoDao discenteSituacaoDao2,
								DiscenteIesDao discenteIesDao2,
								ProgramaMinterDinterDao minterDinterDao2,
								ParametroHelper parametroHelper2) {
		
		super();
		this.discenteValidador = discenteValidador;
		this.dao = dao2;
		this.cursoDao = cursoDao2;
		this.correioDao = correioEletronicoDao;
		this.trabalhoConclusaoOrientadorDao = trabalhoConclusaoOrientadorDao2;
		this.autorProducaoDao = autorProducaoDao2;
		this.papelDao = papelDao2;
		this.programaInstituicaoEnsinoDao = programaInstituicaoEnsinoDao;
		this.servicoDiscenteLegado = servicoDiscenteLegado2;
		this.discenteSituacaoDao = discenteSituacaoDao2;
		this.discenteIesDao = discenteIesDao2;
		this.parametroHelper = parametroHelper2;
		
	}
	

	public void cadastra(Discente discente, Date dataMatricula, ProgramaMinterDinter minterDinter, List<Orientacao> orientacoes, 
			List<NomeAbnt> abreviaturas, List<NomeAbnt> abreviaturasRemovidas, 
			IdentificadorRegistrado orcid, List<DiscenteAfastamento> afastamentos) throws NegocioException, DAOException{
		
		
		discenteValidador.validaCadastro(discente, dataMatricula, minterDinter, orientacoes, afastamentos);
		
		obterPessoa(discente);
		salvarAbreviaturas(discente.getPessoaFisica(), abreviaturas, abreviaturasRemovidas);
		
		obterRelacionamento(discente);
		
		DiscenteIes associacaoIesDiscenteAtual = discente.getAssociacaoIesDiscenteAtual();
		
		discente.setSituacaoAtual(null);
		discente.setAssociacaoIesDiscenteAtual(null);
		discente.setDataCadastro(new Date());
		
		if(isNotEmpty(minterDinter))
			discente.setMinterDinter(minterDinter);
		else
			discente.setMinterDinter(null);
		
		if(discente.getGrauAcademico().isGraduacao())
			discente.setCurso(null);
		
		save(discente);

		
		DiscenteSituacaoCurso situacaoAtual = new DiscenteSituacaoCurso();
		situacaoAtual.setDataCadastro(new Date());
		situacaoAtual.setData(dataMatricula);
		situacaoAtual.setDiscente(discente);
		situacaoAtual.setDiscenteSituacao(new DiscenteSituacao(DiscenteSituacao.MATRICULADO));
		save(situacaoAtual);
		
		associacaoIesDiscenteAtual.setProgramaInstituicaoEnsino(programaInstituicaoEnsinoDao.findProjetadoByIesPrograma(associacaoIesDiscenteAtual.getInstituicaoEnsino().getId(), 
				discente.getPrograma().getId()));
		associacaoIesDiscenteAtual.setDiscente(discente);
		associacaoIesDiscenteAtual.setDhInicio(dataMatricula);
		associacaoIesDiscenteAtual.setDhFim(null);
		save(associacaoIesDiscenteAtual);
		
		discente.setSituacaoAtual(situacaoAtual);
		discente.setAssociacaoIesDiscenteAtual(associacaoIesDiscenteAtual);
		update(discente);
		
		if (isNotEmpty(orientacoes)){
			discente.setOrientadores(orientacoes);
			associaDiscenteOrientador(discente,discente.getAssociacaoIesDiscenteAtual().getProgramaInstituicaoEnsino());
		}
		sincronizaDiscenteLegado(discente);
        addDiscenteCachePessoas(discente);
        
        cadastrarORCId(discente.getPessoaFisica(), orcid);
        
        save(afastamentos);
	}
		
	public void cadastrarDocumentos(List<br.gov.capes.sucupira.gestaoppg.dominio.ArquivoDto> arquivos, Long idDiscente) throws DAOException, NegocioException, ServicoDocumentosException {
		validateCadastroAnexoDocumento(arquivos, idDiscente);

		for (br.gov.capes.sucupira.gestaoppg.dominio.ArquivoDto sd : arquivos) {
			if (ValidatorUtil.isEmpty(sd)) {
				long idDocumento = 0L;
				DiscenteCadastroDocumento discenteCadastroDocumento = new DiscenteCadastroDocumento();
				if(sd.getId() == 0) {
					idDocumento = service.inserirArquivo(sd.getArquivo(),
							sd.getIdPessoa(),
							sd.getNomePessoa(),
							sd.getIdTipoDoc());
				}else {
					idDocumento = sd.getIdDocumento();
					discenteCadastroDocumento.setId(sd.getId());
				}
				discenteCadastroDocumento.setIdDiscente(idDiscente);
				discenteCadastroDocumento.setIdDocumento(idDocumento);
				discenteCadastroDocumento.setArquivo(sd.getArquivo());
				discenteCadastroDocumento.setDhUltimaAlteracao(new Date());
				discenteCadastroDocumento.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getNome());
				save(discenteCadastroDocumento);
			}
		}
	}	
	
	public void servicoExcluirArquivo(long id, DiscenteCadastroDocumento discenteCadastroDocumento) throws ServicoDocumentosException, DAOException {
		servicoDocumento.removeArquivo(id);
		remove(discenteCadastroDocumento);
	}

	public DiscenteCadastroDocumento getDocumentoDiscente(long idDocumento) {
		return discenteCadastroDocumentoDao.findAllByIdDocumento(idDocumento);
	}
	
	public void validateCadastroAnexoDocumento(List<ArquivoDto> anexos, Long idDiscente) throws ServicoDocumentosException, NegocioException {
		if (ValidatorUtil.isEmpty(anexos)){
			throw new NegocioException("É necessário indicar um arquivo a ser anexado.");
		}

		if (anexos.size() > 1) {
			throw new NegocioException("Não é possivel anexar mais de um arquivo.");
		}

		if (possuiArquivoDuplicado(anexos, idDiscente, TipoDocumento.JUSTIFICATIVA_DESLIGAMENTO_ABANDONO_MESTRADO_DOUTORADO)) {
			throw new NegocioException("Este arquivo já foi anexado anteriormente");
		}

		for (ArquivoDto anexo : anexos) {
			if (anexo.getArquivo() != null && anexo.getArquivo().getNome() != null && anexo.getArquivo().getNome().toLowerCase().contains(".exe".toLowerCase())) {
				throw new NegocioException("Extensão de arquivo inválido.");
			}
		}
	}

	public boolean possuiArquivoDuplicado(List<ArquivoDto> anexos, Long idDiscente, long idTipoDocumento) throws ServicoDocumentosException {

		List<DiscenteCadastroDocumento> lista = discenteCadastroDocumentoDao.findAllByIdDiscenteAndIdTipoDocumento(idDiscente, idTipoDocumento);
		for (DiscenteCadastroDocumento discenteCadastroDocumento : lista) {
			Arquivo arquivo = this.recuperarInfoArquivo(discenteCadastroDocumento.getIdDocumento());
			for (ArquivoDto novoAnexo : anexos) {
				return (novoAnexo.getId() == 0 || !Objects.equals(novoAnexo.getId(), arquivo.getId())) && arquivo.getNome().equals(novoAnexo.getArquivo().getNome());
			}
		}
		return false;
	}
	
	public List<DiscenteCadastroDocumento> getListaDiscenteCadastroDocumentoByIdDiscenteAndIdTipoDocumento(long idDiscente, long idTipoDocumento){
		return discenteCadastroDocumentoDao.findAllByIdDiscenteAndIdTipoDocumento(idDiscente, idTipoDocumento);
	}
	
	public Arquivo recuperarInfoArquivo(long idDocumento) throws ServicoDocumentosException {
		Arquivo arquivo = null;
		try {
			Map<String, Object> inputFile = service.infoArquivo(idDocumento); 
			arquivo = new Arquivo(inputFile);
			
		} catch (Exception e) {
			// TODO: handle exception
		}

		return arquivo;
	}
	
	private void cadastrarORCId(PessoaFisica pessoaFisica, IdentificadorRegistrado orcid) throws DAOException {
    	if (orcid != null && orcid.getId() == 0 && ValidatorUtil.isNotEmpty(orcid.getNumeroIdentificadorRegistrado())) {
    		orcid.setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.ORCID));
    		orcid.setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));
    		orcid.setPessoa(pessoaFisica);
    		orcid.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getPessoaFisica().getDsIdentificadorRegistrado());
    		servicoPessoa.cadastrarIdentificadorRegistrado(orcid, getUsuarioLogado());
    	}
	}


	private void addDiscenteCachePessoas(Discente discente) {
        if(ValidatorUtil.isNotEmpty(discente.getPessoa())&& ValidatorUtil.isNotEmpty(discente.getPrograma())) {
            if(ValidatorUtil.isEmpty(discente.getPessoa().getNmPessoa())) {
                discente.getPessoa().setNmPessoa(getDao(PessoaDao.class).findNomeById(discente.getPessoa().getId()));
            }
            CachePessoasHelper.addPessoaCache(discente.getPessoa(),discente.getPrograma().getId(),CachePessoasHelper.CACHE_DISCENTES_PROGRAMA);
        }
    }
	
	public void sincronizaDiscenteLegado(Discente discente) throws DAOException, NegocioException {
		sincronizaDiscenteLegado(discente, true);
	}
	
	/**
	 * Responsável por sincronizar o {@link Discente} do Sucupira com o {@link Discente} legado
	 * 
	 * @param discente
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public void sincronizaDiscenteLegado(Discente discente, boolean cancelarBolsa) throws DAOException, NegocioException {
		
		getGenericDao().detach(discente);

		Discente discenteToSincronize = getDao(DiscenteDao.class).findByDiscente(discente.getId());
		discenteToSincronize.setSituacaoAtual(getDao(DiscenteSituacaoCursoDao.class).findAtualByDiscente(discente.getId()));
		discenteToSincronize.setDataMatricula(getDao(DiscenteSituacaoCursoDao.class).findDataMatriculaDiscente(discente.getId()));
		discenteToSincronize.setAssociacaoIesDiscenteAtual(getDao(DiscenteIesDao.class).findAtualByDiscente(discente.getId()));

		/* Sincroniza o discenteSucupira com o discenteLegado */
		servicoDiscenteLegado.sincronizar(discenteToSincronize, cancelarBolsa);
	}
	
	/**
	 * Método responsável por obter uma pessoa para o {@link Discente}
	 * 
	 * Bem como um correio eletrônico.
	 * @param discente
	 * @throws NegocioException 
	 */
	private void obterPessoa(Discente discente) throws DAOException, NegocioException {
		PessoaFisica pessoaAux = (PessoaFisica) discente.getPessoa();
		
		//tratamento para pessoas que possuem somente ORCID
		if((pessoaAux.getTipoIdentificador().getDsTipoIdentificador().equals("ORCID"))||
				(pessoaAux.getTipoIdentificador().getDsTipoIdentificador().equals("Pessoa Física Estrangeira"))) {
			pessoaAux.setTipoIdentificador(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.PESSOA_FISICA_ESTRANGEIRA));
            pessoaAux.setPaisExpedidor(new Pais(251L));
		}else {
			pessoaAux.setIdentificadorRegistrado(discente.getIdentificador());
			pessoaAux.setDsIdentificadorRegistrado(discente.getIdentificador().getNumeroIdentificadorRegistrado());
			if(!ValidatorUtil.isEmpty(discente.getIdentificador().getPaisExpedidor())){
			pessoaAux.setPaisExpedidor(dao.findByPrimaryKey(discente.getIdentificador().getPaisExpedidor()));
			}else {
				pessoaAux.setPaisExpedidor(discente.getPessoa().getPaisExpedidor());
				pessoaAux.setTipoIdentificador(discente.getIdentificador().getTipoIdentificadorRegistrado());

			}
		}
			
		if (pessoaAux.getIdentificadoresRegistrados() != null) {
			for (IdentificadorRegistrado ir : pessoaAux.getIdentificadoresRegistrados()) {
				//se a pessoa tiver cpf, o mesmo será preferencial
				if(TipoIdentificadorRegistrado.CPF == ir.getTipoIdentificadorRegistrado().getId()) {
					pessoaAux.setDsIdentificadorRegistrado(ir.getTipoIdentificadorRegistrado().getDsTipoIdentificador());
					pessoaAux.getIdentificadorRegistrado().setTipoIdentificadorRegistrado(ir.getTipoIdentificadorRegistrado());
					pessoaAux.getIdentificadorRegistrado().setNumeroIdentificadorRegistrado(ir.getNumeroIdentificadorRegistrado());
					pessoaAux.setPaisExpedidor(ir.getPaisExpedidor());
				}
			}}
					
		pessoaAux.setNmPessoa(pessoaAux.getNmPessoa());
		pessoaAux.setTpPessoa('F');
		
		
		Pais nacionalidade = dao.findByPrimaryKey(discente.getPessoa().getPais());
		pessoaAux.setPais(nacionalidade);
		pessoaAux.setNacionalidade(nacionalidade);

        if (discente.getIdentificador() == null) {
            discente.setIdentificador(new IdentificadorRegistrado());
        }
		discente.getIdentificador().setPaisExpedidor(discente.getPessoa().getPaisExpedidor());
		discente.getIdentificador().setDhUltimaAlteracao(new Date());
		discente.getIdentificador().setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
					
		
		if(pessoaAux.getIdentificadoresRegistrados() == null){
			discente.getPessoa().setIdentificadoresRegistrados(new ArrayList<IdentificadorRegistrado>());
			pessoaAux.getIdentificadoresRegistrados().add(discente.getIdentificador());
		}
		
		if(ValidatorUtil.isEmpty(discente.getPessoa().getIdentificadoresRegistrados())) {
			pessoaAux.setIdentificadoresRegistrados(null);
		}		
		if(ValidatorUtil.isEmpty(discente.getPessoa().getEnderecosFisicos())) {
			pessoaAux.setEnderecosFisicos(null);
		}		
		if(ValidatorUtil.isEmpty(discente.getPessoa().getTelefones())) {
			pessoaAux.setTelefones(null);
		}		
		if(ValidatorUtil.isEmpty(discente.getPessoa().getEnderecosURL())) {
			pessoaAux.setEnderecosURL(null);
		}
		
		/* Seta o email na pessoa. */
		pessoaAux.setCorreioEletronico(discente.getCorreioDiscente());
		
		atualizarEmails(pessoaAux, pessoaAux.getCorreioEletronico());
		
		atualizarEndereco(pessoaAux.getEnderecosFisicos(), discente.getPrograma());
		
		/*Cadastra a pessoa*/
		try {
			servicoPessoa.cadastrarPessoaFisica(pessoaAux, getUsuarioLogado().getLogin());
		} 
		catch (NegocioException e) {
			log.error("Erro servicoPessoa.cadastrarPessoaFisica", e.getCause());
			throw new NegocioException(e.getListaMensagens());
		}
		catch (Exception e){
			log.error("Erro servicoPessoa.cadastrarPessoaFisica", e.getCause());
			if (e instanceof FalhaDeValidacao) {
				ListaMensagemNegocio errors = extractCadastroPessoasError(e);
				errors.addErro("Alguns dados da pessoa estão inconsistentes.");
				NegocioException ne = new NegocioException(e);
				ne.getListaMensagens().addAll(errors);
				throw ne;
			}
			else if (e instanceof FalhaDominio) {
				ListaMensagemNegocio errors = extractCadastroPessoasError(e);
				errors.addErro("Não é possível realizar o cadastro da pessoa com os dados informados.");
				NegocioException ne = new NegocioException(e);
				ne.getListaMensagens().addAll(errors);
				throw ne;
			}
			
			throw new NegocioException("Erro ao cadastrar pessoa.",e.getCause());
		}
		
		discente.setPessoaFisica(pessoaAux);
	}
	
	/**
	 * Responsável por obter um relacionamento para o {@link Discente}
	 * 
	 * @param discente
	 * @throws DAOException 
	 */
	private void obterRelacionamento(Discente discente) {

		RelacionamentoPessoa relPessoa = null;
		
		if(ValidatorUtil.isEmpty(discente.getRelacionamentoPessoa()) 
				|| getDao(DiscenteDao.class).findIdIesByDiscente(discente.getId()) != discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId() ) {
			
			/* Recupera o papel da Instituição de Ensino. */
			PapelPessoa papelIes = obterPapelPessoa(discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino(), TipoPapelPessoa.TIPO_PAPEL_IES);
			
			/* Recupera o papel do discente, se já existir. Caso não exista, cria o papel. */
			PapelPessoa papelDiscente = obterPapelPessoa(discente.getPessoa(), TipoPapelPessoa.TIPO_PAPEL_DISCENTE);
			
			/* Verifica se já existe um RelacionamentoPessoa */
			relPessoa = relPessoaDao.findRelacionamentoPessoaBySubPapelSuperPapel(
							discente.getPessoa().getId(), papelDiscente.getTipoPapel().getId(), 
							discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId(), 
							papelIes.getTipoPapel().getId(),0);

			if(relPessoa == null){
				relPessoa = new RelacionamentoPessoa();
				relPessoa.setSuperPapel(papelIes);
				relPessoa.setSubPapel(papelDiscente);
				relPessoa.setTipoRelacionamento(new TipoRelacionamentoPessoa(TipoRelacionamentoPessoa.TIPO_DISCENCIA));
				relPessoa.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
			}
			
		} else {
			relPessoa = getGenericDao().findByPrimaryKey(discente.getRelacionamentoPessoa());			
		}		
		
		/* Seta o RelacionamentoPessoa do Discente. */
		servicoPessoa.ativarRelacionamento(relPessoa);	
		
		discente.setRelacionamentoPessoa(relPessoa);
	}
	
	/**
	 * Responsável por obter um papel pessoa baseado na pessoa e o tipo do papel
	 * 
	 * @param pessoa
	 * @param idTipoPapelPessoa
	 * @return
	 * @throws DAOException
	 */
	private PapelPessoa obterPapelPessoa(Pessoa pessoa, long idTipoPapelPessoa) {
		
		PapelPessoa papel = papelDao.findProjetadoByPessoaTipoPapel(pessoa.getId(), idTipoPapelPessoa);
		if(isEmpty(papel)){
			papel = new PapelPessoa();
			papel.setPessoa(pessoa);
			papel.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
			
			papel.setTipoPapel(new TipoPapelPessoa(idTipoPapelPessoa));
			papel.setNrVersao(1);

			servicoPessoa.cadastrarPapel(papel);
		}
		
		return papel;
	}
	
	/**
	 * Método alterar discente.
	 * @param discente
	 * @param dataSituacao
	 * @param tpSituacao
	 * @param associacaoDiscenteIes
	 * @param minterDinter
	 * @param orientacoes
	 * @param orientacoesRemovidas
	 * @param correioEletronico 
	 * @param identificadorRegistrado 
	 * @param identificadorRegistrado 
	 * @param afastamentosRemovidos 
	 * @param afastamentos 
	 * @param anexos 
	 * @throws NegocioException
	 * @throws DAOException 
	 */
	public void altera(Discente discente, final Date dataSituacao, DiscenteSituacaoCurso situacaoCurso, ProgramaMinterDinter minterDinter,
					   List<Orientacao> orientacoes, List<Orientacao> orientacoesRemovidas, List<NomeAbnt> abreviaturas, 
					   List<NomeAbnt> abreviaturasRemovidas, IdentificadorRegistrado orcid, IdentificadorRegistrado identificadorRegistrado,
					   CorreioEletronico correioEletronico, List<DiscenteAfastamento> afastamentos, 
					   List<DiscenteAfastamento> afastamentosRemovidos, List<ArquivoDto> anexos) throws NegocioException, DAOException{
		

		Discente d = dao.findByDiscente(discente.getId());
		discente.setPrograma(d.getPrograma());
		discente.setIdentificador(identificadorRegistrado);
		discente.getPessoaFisica().setNomesAbreviados(abreviaturas);
		discente.setCorreioDiscente(correioEletronico);
		discente.getPessoa().setEmails(correioDao.findAllCorreioEletronicoByPessoa(d.getPessoa().getId()));

		if(situacaoCurso.getDiscenteSituacao().isMudancaSemDefesa() || situacaoCurso.getDiscenteSituacao().isAbandonado() || situacaoCurso.getDiscenteSituacao().isDesligado()) {
			if(ValidatorUtil.isNotEmpty(orientacoes)) {
				for ( Orientacao orientacao : orientacoes ) {
					if(ValidatorUtil.isEmpty(orientacao.getFim()))
						orientacao.setFim(dataSituacao);
				}
			}
		}

		discenteValidador.validaAlteracao(discente, anexos, situacaoCurso, orientacoes, dataSituacao, minterDinter, orientacoesRemovidas, afastamentos);
		
		discente.setGrauAcademico(d.getGrauAcademico());
		
		obterPessoa(discente);
		obterRelacionamento(discente);
		getGenericDao().clearSession();
		salvarAbreviaturas(discente.getPessoaFisica(), abreviaturas, abreviaturasRemovidas);
		
		discente.setDiscenteSituacoesCurso(null);
		
		DiscenteSituacaoCurso sitAtualBD = discenteSituacaoDao.findAtualByDiscente(discente.getId());
		
		if(sitAtualBD.getDiscenteSituacao().equals(situacaoCurso.getDiscenteSituacao())){
			sitAtualBD.setData(dataSituacao);
			update(sitAtualBD);

			if(situacaoCurso.getDiscenteSituacao().isMatriculado()&& 
			   discenteSituacaoDao.qtSituacoesByDiscente(discente.getId()) == 1 && 
			   discenteIesDao.qtAssociacoesByDiscente(discente.getId()) == 1){
					dao.updateField(DiscenteIes.class, discente.getAssociacaoIesDiscenteAtual().getId(), "dhInicio", dataSituacao);
			}
		}else{
			DiscenteSituacaoCurso situacaoAtual = new DiscenteSituacaoCurso();
			situacaoAtual.setDataCadastro(new Date());
			situacaoAtual.setData(dataSituacao);
			situacaoAtual.setDiscente(discente);
			situacaoAtual.setDiscenteSituacao(situacaoCurso.getDiscenteSituacao());
			save(situacaoAtual);
			
			dao.updateField(Discente.class, discente.getId(), "situacaoAtual.id", situacaoAtual.getId());
			discente.setSituacaoAtual(situacaoAtual);
			
		}
		
		if(isNotEmpty(minterDinter))
			discente.setMinterDinter(minterDinter);
		else
			discente.setMinterDinter(null);

		update(discente);
		
		if (isNotEmpty(orientacoes) || isNotEmpty(orientacoesRemovidas)){
			discente.setOrientadores(orientacoes);
			discente.setOrientadoresRemovidos(orientacoesRemovidas);
			associaDiscenteOrientador(discente,discente.getAssociacaoIesDiscenteAtual().getProgramaInstituicaoEnsino());
			atualizaOrientadorTrabalhoConclusao(discente, orientacoes);
		}

		if(!sitAtualBD.getDiscenteSituacao().equals(situacaoCurso.getDiscenteSituacao())&& situacaoCurso.getDiscenteSituacao().isMudancaSemDefesa() 
				&& (discente.getGrauAcademico().isMestradoAcademicoOrProfissional())){
			Date dataMatriculaMestrado = discenteSituacaoDao.findDataMatriculaDiscente(discente.getId());
			cadastrarDiscenteDoutorado(discente, dataMatriculaMestrado);
		}
		
		if(situacaoCurso.getDiscenteSituacao().isSaida()) {
			fecharParticipacoesProjetoPesquisa(discente, dataSituacao); 			
		}
		
		sincronizaDiscenteLegado(discente);
		
		cadastrarORCId(discente.getPessoaFisica(), orcid);
		
		save(afastamentos);
		
		if(ValidatorUtil.isNotEmpty(afastamentosRemovidos))
			remove(afastamentosRemovidos);
	}

	


	public void cadastrarDiscenteDoutorado(Discente discente, Date dataMatricula) throws NegocioException, DAOException{
		Discente discenteDoutorado = new Discente();
		discenteDoutorado.inicializarVariaveis();
		discenteDoutorado.getAssociacaoIesDiscenteAtual().setRelacionamento(discente.getRelacionamentoPessoa());
		discenteDoutorado.getAssociacaoIesDiscenteAtual().setInstituicaoEnsino(discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino());
		discenteDoutorado.setPrograma(discente.getPrograma());
		discenteDoutorado.setGrauAcademico(new GrauAcademico(discente.getGrauAcademico().isMestradoAcademico()?GrauAcademico.DOUTORADO:GrauAcademico.DOUTORADO_PROFISSIONAL));
		discenteDoutorado.setCurso(cursoDao.findByProgramaGrauAcademico(discente.getPrograma().getId(),
				discente.getGrauAcademico().isMestradoAcademico() ? GrauAcademico.DOUTORADO : GrauAcademico.DOUTORADO_PROFISSIONAL));
		cadastraDiscenteDoutorado(discenteDoutorado, dataMatricula, null, null, null, null);
	}

	private void cadastraDiscenteDoutorado(Discente discente, Date dataMatricula, ProgramaMinterDinter minterDinter, List<Orientacao> orientacoes, List<NomeAbnt> abreviaturas, List<NomeAbnt> abreviaturasRemovidas) throws NegocioException, DAOException{

		discenteValidador.validaCadastro(discente, dataMatricula, minterDinter, orientacoes, new ArrayList<DiscenteAfastamento>());
		
		salvarAbreviaturas(discente.getPessoaFisica(), abreviaturas, abreviaturasRemovidas);
		DiscenteIes associacaoIesDiscenteAtual = discente.getAssociacaoIesDiscenteAtual();
		
		discente.setSituacaoAtual(null);
		discente.setAssociacaoIesDiscenteAtual(null);
		discente.setDataCadastro(new Date());
		
		if(isNotEmpty(minterDinter))
			discente.setMinterDinter(minterDinter);
		else
			discente.setMinterDinter(null);
		
		save(discente);

		
		DiscenteSituacaoCurso situacaoAtual = new DiscenteSituacaoCurso();
		situacaoAtual.setDataCadastro(new Date());
		situacaoAtual.setData(dataMatricula);
		situacaoAtual.setDiscente(discente);
		situacaoAtual.setDiscenteSituacao(new DiscenteSituacao(DiscenteSituacao.MATRICULADO));
		save(situacaoAtual);
		
		associacaoIesDiscenteAtual.setProgramaInstituicaoEnsino(programaInstituicaoEnsinoDao.findProjetadoByIesPrograma(associacaoIesDiscenteAtual.getInstituicaoEnsino().getId(), 
				discente.getPrograma().getId()));
		associacaoIesDiscenteAtual.setDiscente(discente);
		associacaoIesDiscenteAtual.setDhInicio(dataMatricula);
		associacaoIesDiscenteAtual.setDhFim(null);
		save(associacaoIesDiscenteAtual);
		
		discente.setSituacaoAtual(situacaoAtual);
		discente.setAssociacaoIesDiscenteAtual(associacaoIesDiscenteAtual);
		update(discente);
		
		if (isNotEmpty(orientacoes)){
			discente.setOrientadores(orientacoes);
			associaDiscenteOrientador(discente,discente.getAssociacaoIesDiscenteAtual().getProgramaInstituicaoEnsino());
		}
		sincronizaDiscenteLegado(discente);
        addDiscenteCachePessoas(discente);
	}
	
	private void associaDiscenteOrientador(Discente discente, ProgramaInstituicaoEnsino programaIes) throws DAOException, NegocioException{
		
		if(discente.getOrientadoresRemovidos() != null){
			for(Orientacao or : discente.getOrientadoresRemovidos()){
				if(or.getId()>0){
					or.setDiscente(discente);
					remove(or);
				}
			}
		}
		
		if(discente.getOrientadores() != null){
			for(Orientacao or: discente.getOrientadores()) {	
				or.setDiscente(discente);
				or.setRelacionamentoDiscente(discente.getRelacionamentoPessoa());
				
				save(or);
			}
		}
	}	
	
	private void atualizaOrientadorTrabalhoConclusao(Discente discente, List<Orientacao> orientacoes) throws DAOException, NegocioException{
		
		TrabalhoConclusaoOrientador orientadorTcc = trabalhoConclusaoOrientadorDao.findByDiscente(discente.getId());
		
		if(!isEmpty(orientadorTcc) && !isEmpty(orientacoes)){
			if(orientacoes.size() == 1 && orientacoes.get(0).getRelacionamentoOrientador().getId() == orientadorTcc.getRelacionamentoOrientador().getId())
				return;
			
			//Recuperando a orientaçao com o período mais recente
			Orientacao orientacaoPeriodoMaisRecente = null;
			for(Orientacao or: orientacoes){
				if(	or.isInPrincipal()
						&& (!or.getInicio().after(orientadorTcc.getTrabalhoConclusao().getProducao().getDataProducao()))
						&& (orientacaoPeriodoMaisRecente == null || or.getInicio().after(orientacaoPeriodoMaisRecente.getInicio()))){
					orientacaoPeriodoMaisRecente = or;
				}
			}
			
			if(isNotEmpty(orientacaoPeriodoMaisRecente)){
				dao.updateField(TrabalhoConclusaoOrientador.class, orientadorTcc.getId(), "orientacao.id", orientacaoPeriodoMaisRecente.getId());
			}
		}
	}
	
	public void salvarDoutorado(Discente discente) throws DAOException, NegocioException{
		Curso curso = cursoDao.findAtivoByGrauAcademicoPrograma(GrauAcademico.DOUTORADO, discente.getPrograma().getId());
		
		if(curso != null){			
			/** Verifico se já existe um discente de doutorado para a pessoa em questão */
			Discente dDoutorado = getDao(DiscenteDao.class).findByRelPessoaProgramaGrauAcademico(null, discente.getPessoa().getId(), discente.getPrograma().getId(), GrauAcademico.DOUTORADO);

			if(dDoutorado != null) {	
				if(dDoutorado.getDataExclusao() != null){
					persistirDiscenteDoutorado(discente, dDoutorado, curso);
				}
			}else{
				
				dDoutorado = new Discente();
				persistirDiscenteDoutorado(discente, dDoutorado, curso);
			}
			
			sincronizaDiscenteLegado(dDoutorado);
		}

	}
	
	private void persistirDiscenteDoutorado(Discente dMestrado, Discente dDoutorado, Curso curso) throws DAOException, NegocioException{
		dDoutorado.setDataCadastro(new Date());
		dDoutorado.setDataExclusao(null);
		
		dDoutorado.setPrograma(dMestrado.getPrograma());
		dDoutorado.getAssociacaoIesDiscenteAtual().setInstituicaoEnsino(dMestrado.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino());
		dDoutorado.getAssociacaoIesDiscenteAtual().setProgramaInstituicaoEnsino(dMestrado.getAssociacaoIesDiscenteAtual().getProgramaInstituicaoEnsino());
		dDoutorado.setRelacionamentoPessoa(dMestrado.getRelacionamentoPessoa());
		
		dDoutorado.setGrauAcademico(new GrauAcademico(GrauAcademico.DOUTORADO));
		
		dDoutorado.setCurso(curso);
		dDoutorado.setMinterDinter(dMestrado.getMinterDinter());
		
		save(dDoutorado);
		
		/** Salvando a situação do discente como matriculado */
		DiscenteSituacaoCurso discenteSituacaoCurso = new DiscenteSituacaoCurso();
		
		if(dMestrado.getSituacaoAtual() != null && 
			(dMestrado.getSituacaoAtual().getDiscenteSituacao().isMudancaSemDefesa() 
				|| dMestrado.getSituacaoAtual().getDiscenteSituacao().isMudancaComDefesa()))
			discenteSituacaoCurso.setData(dMestrado.getDataMatricula());
		else
			discenteSituacaoCurso.setData(new Date());
		
		discenteSituacaoCurso.setDataCadastro(new Date());
		discenteSituacaoCurso.setDiscente(dDoutorado);
		discenteSituacaoCurso.setDiscenteSituacao(new DiscenteSituacao(DiscenteSituacao.MATRICULADO));

		save(discenteSituacaoCurso);
		
		dDoutorado.setSituacao(discenteSituacaoCurso.getDiscenteSituacao());
		dDoutorado.setSituacaoAtual(discenteSituacaoCurso);
		update(dDoutorado);
	}
	
	public void removerDiscente(Discente discente) throws DAOException, NegocioException {
		
		discenteValidador.validateRemocao(discente);
		
		long idRelacionamento = discente.getRelacionamentoPessoa().getId();
		boolean existeOutro = dao.existeOutroDiscente(0, idRelacionamento, 0, false);
		
		discente.setSituacaoAtual(null);
		discente.setDataExclusao(new Date());
		update(discente);
		
		/** Remoção das orientações do discente */
		List<Orientacao> orientacoes = getDao(DiscenteDao.class).findOrientadores(discente.getId());
		for(Orientacao o : orientacoes)
			remove(o);
		
		/* Removendo as situações do discente */
		List<DiscenteSituacaoCurso> situacoes = getDao(DiscenteSituacaoCursoDao.class).findAllProjetadoByDiscente(discente.getId());
		for(DiscenteSituacaoCurso dsc : situacoes)
			remove(dsc);

		dao.updateField(Discente.class, discente.getId(), "associacaoIesDiscenteAtual.id", null);
		
		List<DiscenteIes> ies = getDao(DiscenteIesDao.class).findAllByDiscente(discente.getId());
		for(DiscenteIes dIes: ies)
			remove(dIes);
		
//		servicoDiscenteLegado.desativarDiscenteLegado(discente);

		try {
			remove(discente);
		} catch (DAOException de) {
			if (de.getCause() instanceof ConstraintViolationException || de.getCause().getCause() instanceof ConstraintViolationException)
				throw new NegocioException("O discente selecionado não pode ser removido, pois possui associação com outros registros e/ou aplicações da CAPES, tais como: Editais e Processos no SISUAB.");
			else
				throw de;
		}

		/* O serviço deve ser a ultima coisa a ser chamada */
		if(!existeOutro)
			servicoPessoa.desativarRelacionamento(idRelacionamento, getUsuarioLogado().getLogin());

	}
	
	public void adicionarAssociacaoDiscenteIes(Discente discente, InstituicaoEnsino ies, Date dataInicioDiscenteIes) throws NegocioException, DAOException{
		
		discenteValidador.validaAdicaoAssociacaoDiscenteIes(discente, ies, dataInicioDiscenteIes);
		
		discente = getGenericDao().findByPrimaryKey(discente);
		
		Date dataSaida = CalendarUtil.incrementarDias(dataInicioDiscenteIes, -1);
		DiscenteIes dIes = discenteIesDao.findAtualByDiscente(discente.getId());
		dIes.setDhFim(dataSaida);
		update(dIes);

		DiscenteIes novaAssociacao = new DiscenteIes();
		novaAssociacao.setDhInicio(dataInicioDiscenteIes);
		novaAssociacao.setDhFim(null);
		
		novaAssociacao.setDiscente(dIes.getDiscente());
		novaAssociacao.setProgramaInstituicaoEnsino(programaInstituicaoEnsinoDao.findAtivoByProgramaInstituicaoEnsino(ies.getId(), dIes.getDiscente().getPrograma().getId()));
		novaAssociacao.setInstituicaoEnsino(ies);
		
		Pessoa p = discente.getPessoa();
		discente.setAssociacaoIesDiscenteAtual(novaAssociacao);
		discente.setPessoa(p);
		obterRelacionamento(discente);
		
		saveOrUpdate(novaAssociacao);
		dao.updateField(Discente.class, discente.getId(), "associacaoIesDiscenteAtual.id", novaAssociacao.getId());
		
		atualizarReferenciasProducoes(dIes.getRelacionamento().getId(), discente.getPrograma().getId(), novaAssociacao.getRelacionamento().getId(), dataInicioDiscenteIes);
		
		//Situação de entrada, dentro da transação.
		sincronizaDiscenteLegado(discente);
		//Realiza a sincronia usando a chamada do serviço por último.
		sincronizarDiscenteLegadoMudancaIes(discente, dIes);
	}
	
	private void atualizarReferenciasProducoes(long idRelacionamentoPessoaAntigo, long idPrograma, long idRelacionamentoPessoaNovo, Date dataInicioDiscenteIes) throws DAOException{
		List<AutorProducao> autorias = autorProducaoDao.findByRelacionamentoProgramaParaMigracao(idRelacionamentoPessoaAntigo, idPrograma, dataInicioDiscenteIes);
		for(AutorProducao ap: autorias){
			dao.updateField(AutorProducao.class, ap.getId(), "relacionamento.id", idRelacionamentoPessoaNovo);
		}
	}
	
	private void sincronizarDiscenteLegadoMudancaIes(Discente discente, DiscenteIes associacaoIes) throws DAOException, NegocioException {
		
		getGenericDao().detach(discente);
		
		Discente discenteToSincronize = getDao(DiscenteDao.class).findByDiscente(discente.getId());
		discenteToSincronize.setSituacaoAtual(getDao(DiscenteSituacaoCursoDao.class).findAtualByDiscente(discente.getId()));
		discenteToSincronize.setDataMatricula(getDao(DiscenteSituacaoCursoDao.class).findDataMatriculaDiscente(discente.getId()));
		discenteToSincronize.setAssociacaoIesDiscenteAtual(associacaoIes);
		
		/* Sincroniza o discenteSucupira com o discenteLegado */
		servicoDiscenteLegado.sincronizarMudancaIes(discenteToSincronize);
	}
	
	/**
	 * Método que atualiza o status
	 * 
	 * @param discente
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void saveStatusTitulado(Discente discente, Date dataProducao) throws DAOException, NegocioException {

		DiscenteSituacaoCurso situacaoAtual = getDao(DiscenteSituacaoCursoDao.class).findAtualByDiscente(discente.getId());
		if(situacaoAtual == null)
			throw new NegocioException("Não foi possível localizar a situação atual do discente");

		DiscenteSituacao situacao = discente.getSituacaoAtual().getDiscenteSituacao();
		
		/* Caso não seja situação referentes a titulação, é cadastrado uma nova situação */
		if(!situacaoAtual.getDiscenteSituacao().isTitulado() && !situacaoAtual.getDiscenteSituacao().isMudancaComDefesa()){
			DiscenteSituacaoCurso discenteSituacaoCurso = new DiscenteSituacaoCurso();
			
			discenteSituacaoCurso.setDiscente(discente);
			discenteSituacaoCurso.setData(dataProducao);
			discenteSituacaoCurso.setDataCadastro(new Date());
			discenteSituacaoCurso.setDiscenteSituacao(situacao);
			save(discenteSituacaoCurso);
			
			discente.setSituacaoAtual(discenteSituacaoCurso);
			discente.setDiscenteSituacoesCurso(null);
			update(discente);
			
		/* Caso seja situação referente a titulação, é apenas atualizado a situação */
		}else{

			situacaoAtual.setDiscenteSituacao(situacao);
			situacaoAtual.setData(dataProducao);
			
			update(situacaoAtual);
		}
		
		sincronizaDiscenteLegado(discente);
	}
	
	
	/**
	 * Fecha todas as orientações em aberto
	 * 
	 * @param orientadores
	 * @throws DAOException
	 */
	public void fecharOrientacoes(List<Orientacao> orientadores, Date dataAltSituacao) throws DAOException {
		for(Orientacao o : orientadores){
			if(o.getFim() == null || o.getFim().after(dataAltSituacao)){
				o.setFim(dataAltSituacao);
				update(o);
			}
		}
	}

	/**
	 * Atualiza a lista de abreviaturas do {@link Discente}
	 * @param pessoaFisica
	 * @param abreviaturas
	 * @param abreviaturasRemovidas
	 * @throws DAOException
	 */
	public void salvarAbreviaturas(PessoaFisica pessoaFisica, List<NomeAbnt> abreviaturas, List<NomeAbnt> abreviaturasRemovidas) throws DAOException {

		if (abreviaturasRemovidas != null) {
			for (NomeAbnt n : abreviaturasRemovidas) {
				if (n.getId() != 0)
					remove(n);
			}
		}

		if (abreviaturas != null) {
			for (NomeAbnt n : abreviaturas) {
				n.setPessoaFisica(pessoaFisica);
				n.setInPrincipal(n.isNomeAbntPrincipal() ? 'S' : 'N');
				save(n);
			}
		}
	}
	
	private void desviculaDiscenteMigrado(Discente discente, Date dataDesligamento) throws DAOException, NegocioException{
		discente.getAssociacaoIesDiscenteAtual().setDhFim(dataDesligamento);
		update(discente.getAssociacaoIesDiscenteAtual());
		
		DiscenteSituacaoCurso situacaoAtual = new DiscenteSituacaoCurso();
		situacaoAtual.setDataCadastro(new Date());
		situacaoAtual.setData(dataDesligamento);
		situacaoAtual.setDiscente(discente);
		situacaoAtual.setDiscenteSituacao(new DiscenteSituacao(DiscenteSituacao.DESLIGADO));
		save(situacaoAtual);
		
		dao.updateField(Discente.class, discente.getId(), "situacaoAtual.id", situacaoAtual.getId());
		discente.setSituacaoAtual(situacaoAtual);
		
		servicoDiscenteLegado.sincronizarMigracao(discente, false);
	}
	
	public Map<Discente,Discente> migraDiscente(List<Discente> discentes, Map<Curso,Curso> cursoDePara, Map<ProgramaInstituicaoEnsino, 
			ProgramaInstituicaoEnsino> programaIesDePara, Map<RelacionamentoPessoa, RelacionamentoPessoa> relacionamentoDePara, 
			Map<Orientacao,Orientacao> orientacaoDePara, Programa programaOrigem, Programa programaDestino, Date dataReferencia,
			StatusMigracaoNotificacao status) throws NegocioException{
		
		if (ValidatorUtil.isEmpty(discentes))
			throw new NegocioException("Não foram informados discentes para migração");
		
		List<Discente> discentesBD = getGenericDao().findByField(Discente.class, "programa.id", programaOrigem.getId());
		List<Long> idsDiscente = new ArrayList<>();
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		for (Discente discente : discentes){
			if (!discentesBD.contains(discente))
				erros.addErro("O discente "+discente.getPessoa().getNmPessoa().toUpperCase()+" não pertence ao programa "+programaOrigem.getDescricao()+".");
			else
				idsDiscente.add(discente.getId());
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
		Map<Discente,Discente> discenteDePara = new HashMap<>();
		
		Map<Discente,List<Orientacao>> orientadores = getDao(OrientacaoDao.class).findByDiscentes(idsDiscente);
		
		if (relacionamentoDePara == null)
			relacionamentoDePara = new HashMap<>();
		
		if (orientacaoDePara == null)
			orientacaoDePara = new HashMap<>();
		
		for (Discente discente : discentesBD){
			
			try {
				if (discentes.contains(discente)){
					Discente novoDiscente = CloneUtil.clone(discente);
					novoDiscente.setId(0);
					novoDiscente.setPrograma(programaDestino);
					novoDiscente.setSituacaoAtual(null);
					novoDiscente.setDataCadastro(new Date());
					novoDiscente.setMinterDinter(null);
					novoDiscente.setHistoricoSituacao(null);
					novoDiscente.setOrientadores(null);
					novoDiscente.setAssociacoesDiscente(null);
					novoDiscente.setDiscenteSituacoesCurso(null);
					novoDiscente.setAssociacaoIesDiscenteAtual(null);
					
					if (!discente.getGrauAcademico().isGraduacao()){
						novoDiscente.setCurso(cursoDePara.get(discente.getCurso()));
						novoDiscente.setGrauAcademico(novoDiscente.getCurso().getGrauAcademico());
					} else
						novoDiscente.setCurso(null);
					
					save(novoDiscente);
					
					ProgramaInstituicaoEnsino novoProgramaIes = programaIesDePara.get(discente.getAssociacaoIesDiscenteAtual().getProgramaInstituicaoEnsino());
					DiscenteIes associacaoIesDiscenteAtual = CloneUtil.clone(discente.getAssociacaoIesDiscenteAtual());
					associacaoIesDiscenteAtual.setId(0);
					associacaoIesDiscenteAtual.setDiscente(null);
					associacaoIesDiscenteAtual.setRelacionamento(new RelacionamentoPessoa());
					associacaoIesDiscenteAtual.getRelacionamento().setSubPapel(new PapelPessoa());
					associacaoIesDiscenteAtual.getRelacionamento().getSubPapel().setPessoa(CloneUtil.clone(discente.getAssociacaoIesDiscenteAtual().getRelacionamento().getPessoaFisica()));
					associacaoIesDiscenteAtual.setInstituicaoEnsino(novoProgramaIes.getInstituicaoEnsino());
					associacaoIesDiscenteAtual.setProgramaInstituicaoEnsino(novoProgramaIes);
					associacaoIesDiscenteAtual.setIdDiscenteLegado(null);
					
					novoDiscente.setAssociacaoIesDiscenteAtual(associacaoIesDiscenteAtual);
					
					obterRelacionamento(novoDiscente);
					
					associacaoIesDiscenteAtual.setDiscente(novoDiscente);
					
					save(associacaoIesDiscenteAtual);
					
					for (DiscenteSituacaoCurso situacao : discente.getDiscenteSituacoesCurso()){
						DiscenteSituacaoCurso novaSituacao = CloneUtil.cloneCloneable(situacao);
						novaSituacao.setId(0);
						novaSituacao.setDiscente(novoDiscente);
						
						save(novaSituacao);
						
						if (situacao.equals(discente.getSituacaoAtual()))
							novoDiscente.setSituacaoAtual(novaSituacao);
					}
					
					update(novoDiscente);
					
					if (orientadores.containsKey(discente)){
						for (Orientacao orientador : orientadores.get(discente)){
							if (relacionamentoDePara.containsKey(orientador.getRelacionamentoOrientador())){
								Orientacao novoOrientador = CloneUtil.clone(orientador);
								novoOrientador.setId(0);
								novoOrientador.setDiscente(novoDiscente);
								novoOrientador.setRelacionamentoDiscente(novoDiscente.getRelacionamentoPessoa());
								novoOrientador.setRelacionamentoOrientador(relacionamentoDePara.get(orientador.getRelacionamentoOrientador()));
								
								save(novoOrientador);
								
								orientacaoDePara.put(orientador, novoOrientador);
							}
						}
					}
					
					sincronizaDiscenteLegado(discente, false);
					sincronizaDiscenteLegado(novoDiscente, false);
					
					if (discente.getSituacaoAtual().getDiscenteSituacao().isMatriculado())
						desviculaDiscenteMigrado(discente, dataReferencia);
					
					relacionamentoDePara.put(discente.getRelacionamentoPessoa(), novoDiscente.getRelacionamentoPessoa());
					discenteDePara.put(discente, novoDiscente);
					
					if (status != null)
						status.notificaValorStatusMigracao(Discente.class, discente.getId(), novoDiscente.getId());
				}
			} catch (Exception e) {
				NegocioException ex = new NegocioException("Ocorreu um erro ao salvar o discente "+discente.getNomeGrauAcademico()+" migrados.", e);
				if (e instanceof NegocioException)
					ex.getListaMensagens().addAll((((NegocioException) e).getListaMensagens()));
				
				throw ex;
			}
		}
		
		return discenteDePara;
		
	}
	
	public Map<Discente,Discente> fundiDiscente(List<Discente> discentes, Map<Curso,Curso> cursoDePara, Map<ProgramaInstituicaoEnsino, 
			ProgramaInstituicaoEnsino> programaIesDePara, Map<RelacionamentoPessoa, RelacionamentoPessoa> relacionamentoDePara, 
			Map<Orientacao,Orientacao> orientacaoDePara, Programa programaOrigem, Programa programaDestino, Date dataReferencia,
			StatusMigracaoNotificacao status) throws NegocioException{
		
		if (ValidatorUtil.isEmpty(discentes))
			throw new NegocioException("Não foram informados discentes para migração");
		
		List<Discente> discentesBD = getGenericDao().findByField(Discente.class, "programa.id", programaOrigem.getId());
		List<Long> idsDiscente = new ArrayList<>();
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		for (Discente discente : discentes){
			if (!discentesBD.contains(discente))
				erros.addErro("O discente "+discente.getPessoa().getNmPessoa().toUpperCase()+" não pertence ao programa "+programaOrigem.getDescricao()+".");
			else
				idsDiscente.add(discente.getId());
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
		Map<Discente,Discente> discenteDePara = new HashMap<>();
		
		if (relacionamentoDePara == null)
			relacionamentoDePara = new HashMap<>();
		
		if (orientacaoDePara == null)
			orientacaoDePara = new HashMap<>();
		
		Map<Discente,List<Orientacao>> orientadores = getDao(OrientacaoDao.class).findByDiscentes(idsDiscente);
		
		List<Discente> discentesDestino = getDao(DiscenteDao.class).consultaConferencia(programaDestino.getId(), 0, CalendarUtil.getAno(dataReferencia));
		
		for (Discente discente : discentesBD){
			
			try {
				if (discentes.contains(discente)){
					
					for (Discente discenteDestino : discentesDestino){
						GrauAcademico grauDestino = MigracaoProgramaHelper.EQUIVALENCIA_GRAU_ACADEMICO.get(discenteDestino.getGrauAcademico());
						if (discente.getPessoaFisica().equals(discenteDestino.getPessoaFisica()) && (discente.getGrauAcademico().equals(discenteDestino.getGrauAcademico()) || 
								discente.getGrauAcademico().equals(grauDestino))){
							relacionamentoDePara.put(discente.getRelacionamentoPessoa(), discenteDestino.getRelacionamentoPessoa());
							discenteDePara.put(discente, discenteDestino);
							
							if (status != null)
								status.notificaValorStatusMigracao(Discente.class, discente.getId(), discenteDestino.getId());
							
							if (orientadores.containsKey(discente)){
								for (Orientacao orientador : orientadores.get(discente)){
								
									for (Orientacao orientadorDestino : discenteDestino.getOrientadores()){
										if (orientador.getPessoaOrientador().equals(orientadorDestino.getPessoaOrientador())){
											orientacaoDePara.put(orientador, orientadorDestino);
											break;
										}
									}
								}
							}
							break;
						}
					}
					
					if (!discenteDePara.containsKey(discente)){
						
						Discente novoDiscente = CloneUtil.clone(discente);
						novoDiscente.setId(0);
						novoDiscente.setPrograma(programaDestino);
						novoDiscente.setSituacaoAtual(null);
						novoDiscente.setDataCadastro(new Date());
						novoDiscente.setMinterDinter(null);
						novoDiscente.setHistoricoSituacao(null);
						novoDiscente.setOrientadores(null);
						novoDiscente.setAssociacoesDiscente(null);
						novoDiscente.setDiscenteSituacoesCurso(null);
						novoDiscente.setAssociacaoIesDiscenteAtual(null);
						
						if (!discente.getGrauAcademico().isGraduacao()){
							novoDiscente.setCurso(cursoDePara.get(discente.getCurso()));
							novoDiscente.setGrauAcademico(novoDiscente.getCurso().getGrauAcademico());
						} else
							novoDiscente.setCurso(null);
						
						save(novoDiscente);
						
						ProgramaInstituicaoEnsino novoProgramaIes = programaIesDePara.get(discente.getAssociacaoIesDiscenteAtual().getProgramaInstituicaoEnsino());
						DiscenteIes associacaoIesDiscenteAtual = CloneUtil.clone(discente.getAssociacaoIesDiscenteAtual());
						associacaoIesDiscenteAtual.setId(0);
						associacaoIesDiscenteAtual.setDiscente(null);
						associacaoIesDiscenteAtual.setRelacionamento(new RelacionamentoPessoa());
						associacaoIesDiscenteAtual.getRelacionamento().setSubPapel(new PapelPessoa());
						associacaoIesDiscenteAtual.getRelacionamento().getSubPapel().setPessoa(CloneUtil.clone(discente.getAssociacaoIesDiscenteAtual().getRelacionamento().getPessoaFisica()));
						associacaoIesDiscenteAtual.setInstituicaoEnsino(novoProgramaIes.getInstituicaoEnsino());
						associacaoIesDiscenteAtual.setProgramaInstituicaoEnsino(novoProgramaIes);
						associacaoIesDiscenteAtual.setIdDiscenteLegado(null);
						
						novoDiscente.setAssociacaoIesDiscenteAtual(associacaoIesDiscenteAtual);
						
						obterRelacionamento(novoDiscente);
						
						associacaoIesDiscenteAtual.setDiscente(novoDiscente);
						
						save(associacaoIesDiscenteAtual);
						
						for (DiscenteSituacaoCurso situacao : discente.getDiscenteSituacoesCurso()){
							
							if (situacao.getDiscenteSituacao().isMatriculado() || dataReferencia.before(situacao.getData())){
								
								DiscenteSituacaoCurso novaSituacao = CloneUtil.cloneCloneable(situacao);
								novaSituacao.setId(0);
								novaSituacao.setDiscente(novoDiscente);
								
								save(novaSituacao);
								
								if (situacao.equals(discente.getSituacaoAtual()))
									novoDiscente.setSituacaoAtual(novaSituacao);
							}
						}
						
						update(novoDiscente);
						
						if (orientadores.containsKey(discente)){
							for (Orientacao orientador : orientadores.get(discente)){
								if (relacionamentoDePara.containsKey(orientador.getRelacionamentoOrientador())){
									Orientacao novoOrientador = CloneUtil.clone(orientador);
									novoOrientador.setId(0);
									novoOrientador.setDiscente(novoDiscente);
									novoOrientador.setRelacionamentoDiscente(novoDiscente.getRelacionamentoPessoa());
									novoOrientador.setRelacionamentoOrientador(relacionamentoDePara.get(orientador.getRelacionamentoOrientador()));
									
									save(novoOrientador);
									
									orientacaoDePara.put(orientador, novoOrientador);
								}
							}
						}
						
						sincronizaDiscenteLegado(discente, false);
						sincronizaDiscenteLegado(novoDiscente, false);
						
						if (discente.getSituacaoAtual().getDiscenteSituacao().isMatriculado())
							desviculaDiscenteMigrado(discente, dataReferencia);
						
						relacionamentoDePara.put(discente.getRelacionamentoPessoa(), novoDiscente.getRelacionamentoPessoa());
						discenteDePara.put(discente, novoDiscente);

						if (status != null)
							status.notificaValorStatusMigracao(Discente.class, discente.getId(), novoDiscente.getId());
					}
					
				}
			} catch (Exception e) {
				NegocioException ex = new NegocioException("Ocorreu um erro ao salvar a fusão do discente "+discente.getNomeGrauAcademico()+".", e);
				if (e instanceof NegocioException)
					ex.getListaMensagens().addAll((((NegocioException) e).getListaMensagens()));
				
				throw ex;
			}
		}
		
		return discenteDePara;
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
					dao.updateField(MembroProjeto.class, mp.getId(), "dataFim", dtFimVinculo);					
				}
			}
		}
	}
	
	public void validarVigenciaDeOrientador(RelacionamentoPessoa relacionamentoOrientador, Programa programa, Date inicio, Date fim) throws NegocioException {
	
		if (relacionamentoOrientador.getTipoRelacionamento().getId() == TipoRelacionamentoPessoa.TIPO_PARTICIPANTE_EXTERNO
				&& !getDao(ParticipanteExternoDao.class).isParticipanteExternoVigenteNaData(programa.getId(), relacionamentoOrientador.getId(), inicio, fim)) {
			throw new NegocioException("O participante externo não está ativo para o período informado.");
		} else if (relacionamentoOrientador.getTipoRelacionamento().getId() == TipoRelacionamentoPessoa.TIPO_DOCENCIA){
			
			List<Pair<Date, Date>> datasCategoriasDocente = getDao(DocenteDao.class).findDatasCategoriasDocente(programa.getId(), relacionamentoOrientador.getPessoa().getNmPessoa());
            List<Pair<Date, Date>> datasValidacao = PeriodoUtil.getPeriodoContinuo(datasCategoriasDocente);
			
			List<Boolean> temPeriodo = new ArrayList<>();
				
				for(Pair<Date, Date> par : datasValidacao) {
					if (!par.getFirst().after(inicio) && (
							(fim == null && par.getSecond() == null)
							|| par.getSecond() == null 
							|| ( fim != null && !fim.after(par.getSecond()))
							)) {
						temPeriodo.add(true);					
					} else {
						temPeriodo.add(false);
					}
				}
				
				if (!temPeriodo.contains(true))
					throw new NegocioException("O docente não está ativo para o período informado.");
				
		} else if (relacionamentoOrientador.getTipoRelacionamento().getId() == TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_PESQUISA_POS_DOC
				&& !getDao(PosDocDao.class).isPosDocVigenteNaData(programa.getId(), relacionamentoOrientador.getId(), inicio, fim)) {
			throw new NegocioException("O pós-doc não está ativo para o período informado.");
		}
	}
	
	public void removerSituacaoDiscente(Discente discente) throws DAOException, NegocioException {
		
//		List<Long> situacoesARemover = new ArrayList<Long>();

//		if(ValidatorUtil.isNotEmpty(discente.getAssociacaoIesDiscenteAtual().getIdDiscenteLegado())) {
//			List<DiscenteSituacaoLegado> situacoesLegado = discenteLegadoDao.findSituacoesByDiscente(discente.getAssociacaoIesDiscenteAtual().getIdDiscenteLegado());
//			
//			if(ValidatorUtil.isNotEmpty(situacoesLegado)) {
//				for(DiscenteSituacaoLegado sl : situacoesLegado) {
//					for(DiscenteSituacaoCurso sc: discente.getHistoricoSituacoesRemovidas()) {
//						SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy HH:mm");
//						String dtLegado = fmt.format(sl.getDataSituacao());
//						String dtDiscenteCdastro = fmt.format(sc.getDataCadastro());
//						String dtDiscenteSituacao = fmt.format(sc.getData());
//						
//						if(dtLegado.equals(dtDiscenteCdastro) || dtLegado.equals(dtDiscenteSituacao)) {
//							if(sc.getDiscenteSituacao().getId() == DiscenteSituacao.MATRICULADO && sl.getSituacao().equals('A')) {
//								situacoesARemover.add(sl.getId());
//							}else if(sc.getDiscenteSituacao().getId() == DiscenteSituacao.ABANDONADO && sl.getSituacao().equals('X') ) {
//								situacoesARemover.add(sl.getId());
//							}else if(sc.getDiscenteSituacao().getId() == DiscenteSituacao.DESLIGADO && sl.getSituacao().equals('C') ) {
//								situacoesARemover.add(sl.getId());
//							}
//						}
//					}
//				}
//			}
//		}
		
		cadastrarDocumentos(discente);
		
		dao.updateField(Discente.class, discente.getId(), "situacaoAtual.id", discente.getSituacaoAtual().getId());
		dao.remove(discente.getHistoricoSituacoesRemovidas());
		
//		if(ValidatorUtil.isNotEmpty(situacoesARemover))
//			servicoDiscenteLegado.removerSituacoes(situacoesARemover);
	}

	private void cadastrarDocumentos(Discente discente) throws NegocioException, DAOException {
		
		validarCadastro(discente.getArquivos());
		cadastrarNovosDocumentos(discente, discente.getArquivos());
	}
	
	private void validarCadastro(List<DiscenteSituacaoDocumento> list) throws NegocioException {
		
		if (list == null)
			throw new NegocioException("Dados de documento da solicitação não informados.");
		
		for (DiscenteSituacaoDocumento sd : list) {
			if (sd != null && ValidatorUtil.isEmpty(sd.getTipo()))
				throw new NegocioException("Arquivo a ser anexado não possui tipo de documento informado.");
		}
	}
	
	private void cadastrarNovosDocumentos(Discente discente, List<DiscenteSituacaoDocumento> list) throws DAOException {
		
		for (DiscenteSituacaoDocumento sd : list) {
			if (sd != null && ValidatorUtil.isEmpty(sd)) {
				long idDocumento = service.inserirArquivo(sd.getArquivo(),
						discente.getId(),
						discente.getPessoa().getNmPessoa(), sd.getTipo());
				sd.setIdDocumento(idDocumento);
				save(sd);
			}
		}
	}
	
	public ServicoDocumento getServicoDocumento() {
		return servicoDocumento;
	}

	public void setServicoDocumento(ServicoDocumento servicoDocumento) {
		this.servicoDocumento = servicoDocumento;
	}	
	
	public ListaMensagens validaOrientador(Orientacao orientador, Discente obj, int indiceOrientador, List<Orientacao> orientadores,
			Date dataMatricula, Programa programa, ListaMensagens lista) throws NegocioException {
		return discenteValidador.validaOrientador(orientador, obj, indiceOrientador, orientadores, dataMatricula, programa, lista);
	}
	
	public ListaMensagens validaRemocaoOrientador(Orientacao orientador, Discente obj) throws NegocioException {
		return discenteValidador.validaRemocaoOrientador(orientador, obj);
	}
	
	public ListaMensagens validaAfastamento(DiscenteAfastamento afastamento, List<DiscenteAfastamento> afastamentos,
			Date data, boolean isAlteracaoAfastamento, int indexAfastamento) throws NegocioException {
		return discenteValidador.validaAfastamento(afastamento, afastamentos, data, isAlteracaoAfastamento, indexAfastamento);
	}
}
