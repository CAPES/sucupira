package br.gov.capes.sucupira.coletaonline.negocio;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.util.ProgramaUtil;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.PapelPessoaDao;
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteIesDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteSituacaoCursoDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteCadastroDocumento;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteIes;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacaoCurso;
import br.gov.capes.sucupira.coletaonline.integracaodiscentelegado.ServicoDiscenteLegado;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dao.SituacaoCursoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * Responsável por realizar as validações das regras de negócio que envolve a manutenção de discentes.
 * 
 * @author Jusabe Samuel
 *
 */
@Stateless
public class ProcessadorDiscenteDav  extends ProcessadorPessoa{

	/** Responsável por sincronizar o discente no Sucupira com o discente no legado */
	@Inject
	private ServicoDiscenteLegado servicoDiscenteLegado;
	
	/** Responsável pelas consultas referentes ao Discente */
	@Inject
	private DiscenteDao dao;
	
	/** Responsável pelas consultas referentes ao Papel Pessoa */
	@Inject
	private PapelPessoaDao papelDao;
	
	/** Responsável pelas consultas referentes ao relacionamento pessoa */
	@Inject
	private RelacionamentoPessoaDao relPessoaDao;
	
	@Inject
	private ProgramaDao programaDao;
	
	@Inject
	private ParticipanteExternoDao participanteDao;
	
	@Inject
	private DocenteDao docenteDao;
	
	@Inject
	private EnvioArquivoService arquivoService;
	
	/**
	 * Responsável por cadastrar um {@link Discente}
	 * 
	 * @param discente
	 * @throws NegocioException 
	 * @throws DAOException 
	 * @throws ParseException 
	 */
	public void cadastrar(Discente discente) throws NegocioException, DAOException{

		validate(discente);
		DiscenteSituacao matriculado = discente.getSituacao();
		/* Valida se a data de matrícula do discente é compatível com o período do programa instituição de ensino. */
		validatePeriodoAtividadeDiscenteProgramaIES(discente, discente.getPrograma(), discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino());
		
		/* Salva/Atualiza os dados do discente. */
		salvaAtualizaDiscenteReceita(discente);
		
		/* Associa o Discente com curso e situação */
		salvaNovoRegistroSituacao(discente, matriculado, discente.getDataMatricula());
		
		/* Sincroniza o discenteSucupira com o discenteLegado */
		sincronizaDiscenteLegado(discente);
		
		if(ValidatorUtil.isNotEmpty(discente.getArquivosDeCadastroPelaDav()))
			cadastrarArquivos(discente);
	}

	/**
	 * Método que valida a obrigatoriedade da data de matrícula do discente ser igual ou posterior a data de inclusão da instituição de ensino no programa.
	 * @param discente
	 * @param programaIes
	 * @throws NegocioException
	 */
	private void validatePeriodoAtividadeDiscenteProgramaIES(Discente discente, Programa programa, InstituicaoEnsino ies) throws NegocioException{
		ProgramaInstituicaoEnsino pies = getDao(ProgramaInstituicaoEnsinoDao.class).findByProgramaIntituicaoEnsino(ies.getId(), programa.getId());

		boolean emAssociacao = ProgramaUtil.isProgramaEmAssociacao(pies.getPrograma());
		
		if (emAssociacao){
			if(CalendarUtil.descartarHoras(discente.getDataMatricula()).before(CalendarUtil.descartarHoras(pies.getPeriodoAtual().getDataInclusao())))
				throw new NegocioException("Para que seja possível cadastrar o discente é necessário que sua data de vínculo com o programa seja maior ou igual a " +
						"data da associação da instituição de ensino com o programa (" + StringUtil.formataData(pies.getPeriodoAtual().getDataInclusao(), "dd/MM/yyyy") + ").");
		}
	}
	
	/**
	 * Responsável por sincronizar o {@link Discente} do Sucupira com o 
	 * {@link Discente} legado
	 * 
	 * @param discente
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public void sincronizaDiscenteLegado(Discente discente) throws DAOException, NegocioException {
		
		getGenericDao().detach(discente);
		
		Discente discenteToSincronize = getDao(DiscenteDao.class).findByDiscente(discente.getId());
		discenteToSincronize.setSituacaoAtual(getDao(DiscenteSituacaoCursoDao.class).findAtualByDiscente(discente.getId()));
		discenteToSincronize.setDataMatricula(getDao(DiscenteSituacaoCursoDao.class).findDataMatriculaDiscente(discente.getId()));
		discenteToSincronize.setAssociacaoIesDiscenteAtual(getDao(DiscenteIesDao.class).findAtualByDiscente(discente.getId()));
		
		/* Sincroniza o discenteSucupira com o discenteLegado */
		servicoDiscenteLegado.sincronizar(discenteToSincronize, true);
	}
	

	/**
	 * Responsável por persistir os dados pessoais do {@link Discente}
	 * 
	 * @param discente
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	private void salvaAtualizaDiscenteReceita(Discente discente) throws DAOException, NegocioException{

		obterPessoa(discente);
		
		obterRelacionamento(discente);
		
		obterDiscente(discente);
	}
	
	/**
	 * Método responsável por obter uma {@link Pessoa} para o {@link Discente}
	 * Bem como um correio eletrônico
	 * 
	 * @param discente
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	private void obterPessoa(Discente discente) throws DAOException, NegocioException {
		PessoaFisica pessoaAux = (PessoaFisica) discente.getPessoa();
		
		if(getDao(IdentificadorRegistradoDao.class).existeIdentificador(discente.getPessoa().getId(), discente.getIdentificador().getTipoIdentificadorRegistrado().getId(), 
			discente.getIdentificador().getNumeroIdentificadorRegistrado(), discente.getPessoa().getPaisExpedidor() != null ? discente.getPessoa().getPaisExpedidor().getId() : Pais.PAIS_BRASIL))
			throw new NegocioException("Já existe um " + discente.getIdentificador().getTipoIdentificadorRegistrado().getDsTipoIdentificador() + 
					" de número " + discente.getIdentificador().getNumeroIdentificadorRegistrado() + 
					" para o país " + discente.getPessoa().getPaisExpedidor() != null ? discente.getPessoa().getPaisExpedidor().getNmPais() : "Brasil");
		
		pessoaAux.setNmPessoa(pessoaAux.getNmPessoa().toUpperCase());
		pessoaAux.setTpPessoa('F');
		pessoaAux.setIdentificadorRegistrado(discente.getIdentificador());
		pessoaAux.setDsIdentificadorRegistrado(discente.getIdentificador().getNumeroIdentificadorRegistrado());
		pessoaAux.setPaisExpedidor(getGenericDao().findByPrimaryKey(discente.getPessoa().getPaisExpedidor()));
		
		Pais nacionalidade = getGenericDao().findByPrimaryKey(discente.getPessoa().getPais());		
		pessoaAux.setPais(nacionalidade);
		pessoaAux.setNacionalidade(nacionalidade);
		
		discente.getIdentificador().setPaisExpedidor(discente.getPessoa().getPaisExpedidor());
		discente.getIdentificador().setDhUltimaAlteracao(new Date());
		discente.getIdentificador().setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
					
		pessoaAux.setTipoIdentificador(discente.getIdentificador().getTipoIdentificadorRegistrado());

		if(pessoaAux.getIdentificadoresRegistrados() == null){
			discente.getPessoa().setIdentificadoresRegistrados(new ArrayList<IdentificadorRegistrado>());
			pessoaAux.getIdentificadoresRegistrados().add(discente.getIdentificador());
		}
		
		if(pessoaAux.getEmails() == null)
			pessoaAux.setEmails(new ArrayList<CorreioEletronico>());
		
		atualizarEndereco(pessoaAux.getEnderecosFisicos(), discente.getPrograma());
		
		/*Cadastra a pessoa*/
		servicoPessoa.cadastrarPessoaFisica(pessoaAux, getUsuarioLogado().getLogin());
		
		discente.setPessoaFisica(pessoaAux);
	}

	/**
	 * Responsável por obter o {@link Discente}, caso ele já exista na base
	 * 
	 * @param discente
	 * @throws NegocioException
	 * @throws DAOException 
	 */
	private void obterDiscente(Discente discente) throws NegocioException, DAOException {
		
		/* Se o novo nível é graduação, então deve ser removido as orientações */
		if(discente.getGrauAcademico().isGraduacao())
			discente.setCurso(null);
		
		discente.getAssociacaoIesDiscenteAtual().setProgramaInstituicaoEnsino(
				getDao(ProgramaInstituicaoEnsinoDao.class).findProjetadoByIesPrograma(discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId(), 
						discente.getPrograma().getId()));
		
		DiscenteIes associacaoIesDiscenteAtual = discente.getAssociacaoIesDiscenteAtual();
		discente.setAssociacaoIesDiscenteAtual(null);
		
		/* A situação atual será atualizada no método guardaHistoricoSitucaoCurso */
		discente.setSituacaoAtual(null);
		
		if(isEmpty(discente.getDataCadastro()))
			discente.setDataCadastro(new Date());
		
		if(isEmpty(discente.getMinterDinter()))
			discente.setMinterDinter(null);
		
		discente.setDiscenteSituacoesCurso(null);
		
		save(discente);
		
		associacaoIesDiscenteAtual.setProgramaInstituicaoEnsino(getDao(ProgramaInstituicaoEnsinoDao.class).findProjetadoByIesPrograma(associacaoIesDiscenteAtual.getInstituicaoEnsino().getId(), 
				discente.getPrograma().getId()));
		associacaoIesDiscenteAtual.setDiscente(discente);
		associacaoIesDiscenteAtual.setDhInicio(discente.getDataMatricula());
		associacaoIesDiscenteAtual.setDhFim(null);
		save(associacaoIesDiscenteAtual);
		
		discente.setAssociacaoIesDiscenteAtual(associacaoIesDiscenteAtual);
		update(discente);
		getGenericDao().detach(associacaoIesDiscenteAtual);
	}
	
	/**
	 * Responsável por obter um relacionamento para o {@link Discente}
	 * 
	 * @param discente
	 * @throws DAOException 
	 */
	private void obterRelacionamento(Discente discente) throws DAOException {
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
	 * Salva um novo registro de situação para o {@link Discente}
	 * 
	 * @param discente
	 * @param calendarioVigente
	 * @param novaSituacao
	 * @param ultimaAlteracao
	 * @throws DAOException
	 */
	private void salvaNovoRegistroSituacao(Discente discente, DiscenteSituacao novaSituacao, Date ultimaAlteracao) throws DAOException{
		DiscenteSituacaoCurso discenteSituacaoCurso = new DiscenteSituacaoCurso();
		discenteSituacaoCurso.setData(ultimaAlteracao);
		discenteSituacaoCurso.setDiscente(discente);
		discenteSituacaoCurso.setDiscenteSituacao(novaSituacao);
		discenteSituacaoCurso.setDataCadastro(new Date());
		save(discenteSituacaoCurso);		
		
		discente.setSituacao(discenteSituacaoCurso.getDiscenteSituacao());
		discente.setSituacaoAtual(discenteSituacaoCurso);
		update(discente);
	}
	

	/**
	 * Responsável por obter um {@link PapelPessoa} baseado na pessoa e o tipo do papel
	 * 
	 * @param pessoa
	 * @param idTipoPapelPessoa
	 * @return
	 * @throws DAOException
	 */
	private PapelPessoa obterPapelPessoa(Pessoa pessoa, long idTipoPapelPessoa) throws DAOException{
		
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
	 * Responsável por validar o cadastro/alteração do {@link Discente}
	 * 
	 * @param discente
	 * @param isAlterar
	 * @param isWebService
	 * @throws NegocioException
	 * @throws DAOException
	 */
	private void validate(Discente discente) throws NegocioException, DAOException{
		
		boolean emAssociacao = programaDao.isProgramaEmAssociacao(discente.getPrograma().getId());
		
		for (Curso curso : getDao(CursoDao.class).findByPrograma(discente.getPrograma().getId())) {
			if(curso.isEmDesativacao() && curso.getGrauAcademico().getId() == discente.getGrauAcademico().getId()){
				throw new NegocioException("Não é possível inserir discentes para este nível, pois o curso está em desativação.");
			}
		}
		
		if(discente.getPessoa().getId() > 0){
			Discente dBanco = dao.findSituacaoAtualDiscenteByIdPessoaIdProgramaIdDiscente(discente.getPessoa().getId(), discente.getPrograma().getId(), discente.getId(),discente.getGrauAcademico().getId());
			
			if (ValidatorUtil.isNotEmpty(dBanco)) {
				if (dBanco.getSituacaoAtual().isEntrada()) {
					throw new NegocioException("Não é possível cadastrar o discente, pois ele já possui associação com o programa na IES \'" + discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getNomeSigla() +"\'.");
				} else {
					if (emAssociacao)
						throw new NegocioException("Não é possível cadastrar o discente no programa, pois essa pessoa já possui um cadastro ativo/finalizado na IES \'" + discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getNomeSigla() +"\' " +
							"como discente no ano " + CalendarUtil.getAno(dBanco.getSituacaoAtual().getData()) + ".");
					else
						throw new NegocioException("Não é possível cadastrar o discente no programa, pois essa pessoa já possui um cadastro finalizado como discente no ano " + CalendarUtil.getAno(dBanco.getSituacaoAtual().getData()) + ", no programa.");
				}
			}
		}
		
		if(!discente.getGrauAcademico().isGraduacao()){
			if(getDao(SituacaoCursoDao.class).findAtualByCurso(discente.getCurso().getId()).getTipoSituacao().isDesativado())
				throw new NegocioException("Não é possível cadastrar ou alterar o discente, pois o curso está desativado.");
		}
		
		if (!emAssociacao && discente.getSituacao().isMatriculado() && discente.getPessoa().getId() > 0) {
			if (isPeriodoConcomitanteParticipanteExterno(discente))
				throw new NegocioException("Não é possível realizar o cadastro, pois essa pessoa já está cadastrada como participante externo no programa.");
			
			if(isPeriodoConcomitanteDocente(discente))
				throw new NegocioException("Não é possível realizar o cadastro, pois essa pessoa já está cadastrada como docente no programa.");
		}
		if(!isEmpty(discente.getPessoaFisica().getIdentificadoresRegistrados())) {			
			for (IdentificadorRegistrado ir : discente.getPessoaFisica().getIdentificadoresRegistrados()) {
				if (TipoIdentificadorRegistrado.ORCID == ir.getTipoIdentificadorRegistrado().getId() && ir.getId() == 0 
						&& ValidatorUtil.isNotEmpty(ir.getNumeroIdentificadorRegistrado()) 
						&& !ValidatorUtil.isORCIdValido(ir.getNumeroIdentificadorRegistrado())) {
					throw new NegocioException("O campo ORCid é inválido.");
				}
			}
		}
	}
	
	/**
	 * Método que realiza a verificação se existe algum cadastro já existente de Participante Externo no mesmo programa em que o Docente está sendo cadastrado.
	 * Se houver bloqueia o cadastro.
	 * @param idPessoa
	 * @param idPrograma
	 */
	private boolean isPeriodoConcomitanteParticipanteExterno(Discente discente) {
		
		List<Pair<Date, Date>> datasNoPrograma = participanteDao.findDatasNoPrograma(0, discente.getPessoa().getId(), discente.getPrograma().getId());
		
		Date dataAtual = new Date();
		for (Pair<Date, Date> pares : datasNoPrograma){
			if (CalendarUtil.isConcomitante(pares.getFirst(),(pares.getSecond() != null ? pares.getSecond() : dataAtual), discente.getDataMatricula(), dataAtual))
				return true;
		}

		return false;
	}
	
	/**
	 * Método que realiza a verificação se existe algum cadastro já existente de Docente no mesmo programa em que o Participante Externo está sendo cadastrado.
	 * Se houver bloqueia o cadastro.
	 * @param idPessoa
	 * @param idPrograma
	 */
	private boolean isPeriodoConcomitanteDocente(Discente discente) {
		
		List<Pair<Date, Date>> datasNoPrograma = docenteDao.findDatasNoPrograma(0, discente.getPessoa().getId(), discente.getPrograma().getId());
		
		Date dataAtual = new Date();
		for (Pair<Date, Date> pares : datasNoPrograma) {
			if (CalendarUtil.isConcomitante(pares.getFirst(),(pares.getSecond() != null ? pares.getSecond() : dataAtual), discente.getDataMatricula(), dataAtual))
				return true;
		}
		
		return false;
	}
	
	private void cadastrarArquivos(Discente discente) throws DAOException {
		
		for(DiscenteCadastroDocumento dcd : discente.getArquivosDeCadastroPelaDav()) {
			if(ValidatorUtil.isNotEmpty(dcd.getArquivo())) {
				long idDocumento = arquivoService.inserirArquivo(dcd.getArquivo(),	discente.getId(), discente.getPessoa().getNmPessoa() != null ? discente.getPessoa().getNmPessoa() : getUsuarioLogado().getNome(), dcd.getArquivo().getTipo());
				
				dcd.setIdDiscente(discente.getId());
				dcd.setIdDocumento(idDocumento);
				save(dcd);
			}
		}
	}
}
