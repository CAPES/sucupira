package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.util.ProgramaUtil;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dao.PapelPessoaDao;
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.sucupira.coletaonline.dao.AutorProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.BancaExaminadoraDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteTurmaDao;
import br.gov.capes.sucupira.coletaonline.dao.MembroProjetoDao;
import br.gov.capes.sucupira.coletaonline.dao.OrientacaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocVinculoDao;
import br.gov.capes.sucupira.coletaonline.dao.TipoParticipacaoParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.MembroProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacaoParticipanteExterno;
import br.gov.capes.sucupira.coletaonline.validador.ParticipanteProgramaIesValidador;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.StatusMigracaoNotificacao;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.helper.MigracaoProgramaHelper;

/**
 * Responsável por realizar as validações das regras de negócio que envolve o 
 * participante externo
 * 
 * @author Thiago Adelino
 *
 */
@Stateless
public class ProcessadorParticipanteExterno extends ProcessadorPessoa{

	/** Responsável pelas consultas referente a Papel Pessoa */
	@Inject
	private PapelPessoaDao daoPapelPessoa;

	/** Responsável pelas consultas referente ao participante externo */
	@Inject
	private ParticipanteExternoDao daoParticipante;

	/** Responsável pelas consultas referente ao relacionamento pessoa */
	@Inject
	private RelacionamentoPessoaDao daoRelPessoa;

	/** Responsável pelas consultas referente ao Autor de Produção */
	@Inject
	private AutorProducaoDao daoAutorProducao;
	
	@Inject
	private ProgramaDao programaDao;
	
	@Inject
	private DocenteDao docenteDao;
	
	@Inject
	private DiscenteDao discenteDao;

	@Inject
	private PosDocVinculoDao posDocVinculoDao;

	@Inject
	private ParticipanteProgramaIesValidador validador;
	
	@PersistenceContext
	private EntityManager entityManager;
	
	public void cadastro(ParticipanteProgramaIes participante) throws NegocioException, DAOException {
		
		boolean isAlterar = participante.getId() > 0;
		boolean semVinculoAberto = isSemVinculoAberto(participante.getTiposParticipacao());
		
		validador.valida(participante);		
		
		if(isAlterar){
			atualizarEmails(participante.getPessoaFisica(), participante.getPessoaFisica().getCorreioEletronico());
			servicoPessoa.cadastrarPessoaFisica(participante.getPessoaFisica(), getUsuarioLogado().getLogin());
		} else {
			obterPessoa(participante.getPessoaFisica(), participante.getPessoaFisica().getCorreioEletronico(),
						participante.getPessoaFisica().getIdentificadorRegistrado());
		}
		
		salvarAbreviaturas(participante.getPessoaFisica(), participante.getPessoaFisica().getNomesAbreviados());
		
//		obterTitulo(participante.getPessoaFisica(), participante.getPessoaFisica().getTituloPessoaFisica());

		obterRelacionamento(participante, participante.getPessoaFisica(), participante.getInstituicaoEnsino());	

		obterParticipanteProgramaIes(participante);

		saveTiposParticipacao(participante);
		
		if (semVinculoAberto) {
			fecharParticipacoesProjetoPesquisaOrientacaoAlteracao(participante);
			validador.validaVinculos(participante, null);
		}
    	
	}
	
	
	
	public void remocao(ParticipanteProgramaIes partProgIes) throws DAOException, NegocioException{

		validador.validaRemocao(partProgIes);

		List<TipoParticipacaoParticipanteExterno> participacoes = getDao(TipoParticipacaoParticipanteExternoDao.class).findProjetadoByParticipanteProgIes(partProgIes.getId());
		for(TipoParticipacaoParticipanteExterno p : participacoes)
			remove(p);

		remove(partProgIes);
	}
	
	public void desvinculacao(ParticipanteProgramaIes participante, Date dataDesvinculacao) throws DAOException, NegocioException {
		
		validador.validaDataDesvinculacao(participante, dataDesvinculacao);
		validador.validaVinculos(participante, dataDesvinculacao);
		fecharTiposParticipacao(participante, dataDesvinculacao);
		
		for(TipoParticipacaoParticipanteExterno p : participante.getTiposParticipacao()) {
			fecharParticipacoesProjetoPesquisa(participante, p.getDataInicio(), dataDesvinculacao);
		};
	}
	
	private void fecharParticipacoesProjetoPesquisa(ParticipanteProgramaIes participante, Date dtInicioVinculo, Date dtFimVinculo) throws DAOException, NegocioException {
		
		List<MembroProjeto> projetos= getDao(MembroProjetoDao.class).findByProgramaParticipanteExterno(participante.getId(), participante.getPrograma().getId());
		List<Orientacao> orientacoes = getDao(OrientacaoDao.class).findOrientacaoByCategoriaPrograma(0, participante.getId(), 0, participante.getPrograma().getId(), dtFimVinculo);
		
		if (isNotEmpty(projetos)) {
			for (MembroProjeto membro : projetos) {
				if (membro.getDataFim() == null && (!dtFimVinculo.before(membro.getDataInicio()))) {
					membro.setDataFim(dtFimVinculo);
					daoParticipante.updateField(MembroProjeto.class, membro.getId(), "dataFim", dtFimVinculo);
				}
			}
		}
		
		if (isNotEmpty(orientacoes)) {
			for (Orientacao orientacao : orientacoes) {
				if (orientacao.getFim() == null && (!dtFimVinculo.before(orientacao.getInicio()))) {
					orientacao.setFim(dtFimVinculo);
					daoParticipante.updateField(Orientacao.class, orientacao.getId(), "fim", dtFimVinculo);
				}
			}
		}
	}
	
	private void fecharParticipacoesProjetoPesquisaOrientacaoAlteracao(ParticipanteProgramaIes participante) throws NegocioException, DAOException {
		
		List<MembroProjeto> projetos = getDao(MembroProjetoDao.class).findByProgramaParticipanteExterno(participante.getId(), participante.getPrograma().getId());
		List<Orientacao> orientacoes = getDao(OrientacaoDao.class).findOrientacaoByCategoriaPrograma(0, participante.getId(), 0, participante.getPrograma().getId(), null);

		if (ValidatorUtil.isNotEmpty(projetos)) {
			for (MembroProjeto membro : projetos) {
				//boolean fechar = false;
				for(TipoParticipacaoParticipanteExterno participacao: participante.getTiposParticipacao()) {					
					if (membro.getDataFim() == null && (participacao.getDataFim() != null && !participacao.getDataFim().before(membro.getDataInicio())) && !participacao.getDataInicio().after(membro.getDataInicio())) {
						membro.setDataFim(participacao.getDataFim());						
						daoParticipante.updateField(MembroProjeto.class, membro.getId(), "dataFim", participacao.getDataFim());
						break;
					}
				}
			}
		}
		
		if (ValidatorUtil.isNotEmpty(orientacoes)) {
			for (Orientacao orientacao : orientacoes) {
				//boolean fechar = false;
				for(TipoParticipacaoParticipanteExterno participacao: participante.getTiposParticipacao()) {				
					if (orientacao.getFim() == null && (participacao.getDataFim() != null && !participacao.getDataFim().before(orientacao.getInicio())) && !participacao.getDataInicio().after(orientacao.getInicio())) {
						orientacao.setFim(participacao.getDataFim());						
						daoParticipante.updateField(Orientacao.class, orientacao.getId(), "fim", participacao.getDataFim());
						break;
					}
				}
			}
		}
	}
	
	public void vinculacao(ParticipanteProgramaIes participante, Date dataVinculacao, TipoParticipacao tipoParticipacao) throws NegocioException, DAOException {
		
		TipoParticipacaoParticipanteExterno novoTipo = new TipoParticipacaoParticipanteExterno();
		novoTipo.setParticipanteProgramaIes(participante);
		novoTipo.setDataInicio(dataVinculacao);
		novoTipo.setDataFim(null);
		novoTipo.setTipoParticipacao(tipoParticipacao);
		
		validador.validaVinculacao(participante, novoTipo);
		
		save(novoTipo);
	}
	
	/**
	 * Método responsável por validar os campos de cadastro do {@link ParticipanteProgramaIes}
	 * 
	 * @param programaIes
	 * @param idPessoa
	 * @param documento
	 * @param calendarioVigente
	 * @throws NegocioException
	 * @throws DAOException
	 */
	private void validaCadastroParticipanteExterno(ParticipanteProgramaIes participanteProgIes, long idPessoa) throws NegocioException, DAOException{

		List<ParticipanteProgramaIes> partBanco = daoParticipante.findByParticipantePrograma(idPessoa, participanteProgIes.getProgramaInstituicaoEnsino().getPrograma().getId(), participanteProgIes.getId());
		
		boolean emAssociacao = programaDao.isProgramaEmAssociacao(participanteProgIes.getProgramaInstituicaoEnsino().getPrograma().getId());
		
		// Mesma categoria
		if(ValidatorUtil.isNotEmpty(partBanco)){
			ListaMensagemNegocio lista = new ListaMensagemNegocio();
			
			for (ParticipanteProgramaIes p : partBanco) {
				Long anoDesativacao = p.anoDesativacao();
				// está ativo na mesma categoria
				if (ValidatorUtil.isEmpty(anoDesativacao))
					lista.addErro("Não é possível cadastrar o participante externo, pois ele já possui associação com o programa na IES \'" + p.getInstituicaoEnsino().getNomeSigla() +"\'.");
				// está inativo
				else {
					if (emAssociacao)
						lista.addErro("Não é possível cadastrar o participante externo no programa, pois essa pessoa já possui um cadastro ativo/finalizado na IES \'" + p.getInstituicaoEnsino().getNomeSigla() + "\' " +
							"como participante externo no ano " + anoDesativacao + ".");
					else
						lista.addErro("Não é possível cadastrar o participante externo no programa, pois essa pessoa já possui um cadastro finalizado como participante externo no ano de " + anoDesativacao + ", no programa.");
				}
			}
			throw new NegocioException(lista);
		}
		
		// Categoria diferente
		if (idPessoa != 0) {
			if(isPeriodoConcomitanteDocente(idPessoa, participanteProgIes)) {
				if (emAssociacao)
					throw new NegocioException("Não é possível realizar o cadastro, pois essa pessoa já está cadastrada na IES \'" + participanteProgIes.getInstituicaoEnsino().getNomeSigla() + "\' como docente no programa.");
				else
					throw new NegocioException("Não é possível realizar o cadastro, pois essa pessoa já está cadastrada como docente no programa.");
			}
			
			if (!emAssociacao) {
				Discente d = discenteDao.findSituacaoAtualDiscenteByIdPessoaIdProgramaIdDiscente(idPessoa, participanteProgIes.getProgramaInstituicaoEnsino().getPrograma().getId(), 0,null);
				if (ValidatorUtil.isNotEmpty(d)) {
					if (d.getSituacaoAtual().isEntrada())
						throw new NegocioException("Não é possível realizar o cadastro, pois essa pessoa já está cadastrada como discente no programa.");
				}
			}

			List<Pair<Date, Date>> datasPosDocPrograma = posDocVinculoDao.findByProgramaPessoa(idPessoa, participanteProgIes.getProgramaInstituicaoEnsino().getPrograma().getId());
			for(TipoParticipacaoParticipanteExterno tppe : participanteProgIes.getTiposParticipacao()) {
				List<Pair<Date, Date>> datas = new ArrayList<>();
				datas.addAll(datasPosDocPrograma);
				datas.add(new Pair<>(tppe.getDataInicio(), tppe.getDataFim()));

				if (CalendarUtil.isConcomitante(datas))
					throw new NegocioException("Não é possível realizar o cadastro, pois essa pessoa já está cadastrada como Pós-Doc no programa.");
			}
		}
	}

	/**
	 * Método que realiza a verificação se existe algum cadastro já existente de Docente no mesmo programa em que o Participante Externo está sendo cadastrado.
	 * Se houver bloqueia o cadastro.
	 * @param idPessoaFisica
	 * @param idPrograma
	 */
	private boolean isPeriodoConcomitanteDocente(long idPessoaFisica, ParticipanteProgramaIes participante) {
		
		List<Pair<Date, Date>> datasNoPrograma = docenteDao.findDatasNoPrograma(0, idPessoaFisica, participante.getPrograma().getId());

		for(TipoParticipacaoParticipanteExterno tppe: participante.getTiposParticipacao()){
			List<Pair<Date, Date>> datas = new ArrayList<Pair<Date, Date>>();
			datas.addAll(datasNoPrograma);
			datas.add(new Pair<Date, Date>(tppe.getDataInicio(), tppe.getDataFim()));
			if (CalendarUtil.isConcomitante(datas))
				return true;
		}
		return false;
	}

	/**
	 * Método que realiza o cadastro de um participante Externo
	 * 
	 * @param titulo
	 * @param pessoaFisica
	 * @param iesorigem 
	 * @param paisOrigem 
	 * @param iesOrigemExterior 
	 * @param participanteExterno
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public void cadastrarParticipanteExterno(TituloPessoaFisica titulo, 
			PessoaFisica pessoaFisica, 
			IdentificadorRegistrado identificador, 
			ParticipanteProgramaIes participanteProgramaIes,
			CorreioEletronico correioEletronico,
			List<NomeAbnt> abreviaturas,
			List<NomeAbnt> abreviaturasRemovidas,
			List<TipoParticipacaoParticipanteExterno> tiposParticipacaoRemovidos) throws DAOException, NegocioException{


		validaCadastroParticipanteExterno(participanteProgramaIes, pessoaFisica.getId());

		validatePeriodoAtividadeParticipanteProgramaIES(participanteProgramaIes);
		
		validatePeriodoAtividadeParticipanteInicioPrograma(participanteProgramaIes);
		
		if(participanteProgramaIes.getId() > 0){
			atualizarEmails(pessoaFisica, correioEletronico);
			atualizarEndereco(pessoaFisica.getEnderecosFisicos(), participanteProgramaIes.getPrograma());
			servicoPessoa.cadastrarPessoaFisica(pessoaFisica, getUsuarioLogado().getLogin());
		}else
			obterPessoa(pessoaFisica,correioEletronico,identificador);

		obterTitulo(pessoaFisica, titulo);

		obterRelacionamento(participanteProgramaIes, pessoaFisica, participanteProgramaIes.getInstituicaoEnsino());	

		obterParticipanteProgramaIes(participanteProgramaIes);

		saveTiposParticipacao(participanteProgramaIes);

		salvarAbreviaturas(pessoaFisica, abreviaturas);
	}

	/**
	 * Método que valida a obrigatoriedade da data de inicio do vínculo do participante externo ser igual ou posterior a data de inclusão da instituição de ensino no programa.
	 * @param participante
	 * @throws NegocioException
	 */
	private void validatePeriodoAtividadeParticipanteProgramaIES(ParticipanteProgramaIes participante) throws NegocioException{
		ProgramaInstituicaoEnsino pies = getGenericDao().findByPrimaryKey(participante.getProgramaInstituicaoEnsino());
		
		boolean emAssociacao = ProgramaUtil.isProgramaEmAssociacao(pies.getPrograma());
		
		if (emAssociacao){
			if(participante.getTiposParticipacao() != null){
				for(TipoParticipacaoParticipanteExterno tppe :participante.getTiposParticipacao()){
					if(CalendarUtil.descartarHoras(tppe.getDataInicio()).before(CalendarUtil.descartarHoras(pies.getPeriodoAtual().getDataInclusao())))
						throw new NegocioException("Para que seja possível cadastrar o participante externo é necessário que sua data de vínculo com o programa seja maior ou igual a " +
								"data da associação da instituição de ensino com o programa (" + StringUtil.formataData(pies.getPeriodoAtual().getDataInclusao(), "dd/MM/yyyy") + ").");
				}
			}
		}
	}
	
	/**
	 * Verifica se o participante possui período de atividade igual ou maior que o início do programa.
	 */
	private void validatePeriodoAtividadeParticipanteInicioPrograma(ParticipanteProgramaIes participante) throws NegocioException{
		Date dataInicioPrograma = getDao(ProgramaDao.class).findDataInicioFuncionamento(participante.getPrograma().getId());
		
			if(participante.getTiposParticipacao() != null){
				for(TipoParticipacaoParticipanteExterno tppe :participante.getTiposParticipacao()){
					if(CalendarUtil.descartarHoras(tppe.getDataInicio()).before(CalendarUtil.descartarHoras(dataInicioPrograma)))
						throw new NegocioException("Para que seja possível cadastrar o participante externo é necessário que sua data de vínculo com o programa seja maior ou igual a " +
								"data de início do programa (" + StringUtil.formataData(dataInicioPrograma, "dd/MM/yyyy") + ").");
				}
			}
	}
	
	/**
	 * Responsável por obter um {@link ParticipanteProgramaIes}
	 * 
	 * @param participante
	 * @throws NegocioException
	 * @throws DAOException
	 */
	private void obterParticipanteProgramaIes(ParticipanteProgramaIes participante) throws NegocioException  {
		InstituicaoEnsino origem = participante.getInstituicaoEnsinoOrigem();
		participante.setInstituicaoEnsinoOrigem((isEmpty(origem) || isEmpty(origem.getNmPessoa())) ? null : origem);
		participante.setPrograma(participante.getProgramaInstituicaoEnsino().getPrograma());
		try {
			saveOrUpdateMerge(participante);
		} catch (Exception e) {
			throw new NegocioException("Ocorreu um erro ao criar/atualizar o participante.");
		}
	}

	/**
	 * Responsável por salvar a titulação de {@link PessoaFisica}
	 * 
	 * @param pessoaFisica
	 * @param titulo
	 */
	private void obterTitulo(PessoaFisica pessoaFisica, TituloPessoaFisica titulo) {
		titulo.setPessoaFisica(pessoaFisica);
		titulo.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		servicoPessoa.cadastrarTitulo(titulo);
	}

	/**
	 * Método responsável por recuperar uma {@link PessoaFisica}
	 * 
	 * @param pessoaFisica
	 * @param correioEletronico
	 * @param identificador
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	@SuppressWarnings("unused")
	private void obterPessoa(PessoaFisica pessoaFisica,	CorreioEletronico correioEletronico, IdentificadorRegistrado identificador) throws NegocioException {
		//quando a pessoa nao tem nenhum tipo de documento registrado
		if(identificador == null ){
			identificador = new IdentificadorRegistrado();
			pessoaFisica.setTipoIdentificador(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.IDENTIFICADOR_CAPES));
			identificador.setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.IDENTIFICADOR_CAPES));
			identificador.getTipoIdentificadorRegistrado().setDsTipoIdentificador("Identificador Capes");
			identificador.setNumeroIdentificadorRegistrado(null);
			pessoaFisica.getPaisExpedidor().setId(251);
			identificador.setPaisExpedidor(new Pais());
			identificador.getPaisExpedidor().setId(251);
			//quando tem só o orcid
		}else if((identificador != null)&&(identificador.getTipoIdentificadorRegistrado().getDsTipoIdentificador().equals("ORCID"))||
				(identificador.getTipoIdentificadorRegistrado().getDsTipoIdentificador().equals("Pessoa Física Estrangeira"))) {
			pessoaFisica.setTipoIdentificador(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.PESSOA_FISICA_ESTRANGEIRA));
			pessoaFisica.getPaisExpedidor().setId(251);
			identificador.setPaisExpedidor(new Pais());
			identificador.getPaisExpedidor().setId(251);
			//quando possui documento registrado
		}else {
			pessoaFisica.setDsIdentificadorRegistrado(identificador.getNumeroIdentificadorRegistrado());	
			pessoaFisica.setPais(pessoaFisica.getPais()); 
			pessoaFisica.setTipoIdentificador(identificador.getTipoIdentificadorRegistrado());
			identificador.setPaisExpedidor(pessoaFisica.getPaisExpedidor());
			identificador.setDhUltimaAlteracao(new Date());
			identificador.setDsUsuarioUltimaAlteracao(pessoaFisica.getDsUsuarioUltimaAlteracao());
			
		}
		pessoaFisica.setIdentificadorRegistrado(identificador);
		//Inserindo dados na pessoa
		pessoaFisica.setTpPessoa('F');		
		
		pessoaFisica.setNacionalidade(pessoaFisica.getPais());
		if(pessoaFisica.getIdentificadoresRegistrados() == null){
			pessoaFisica.setIdentificadoresRegistrados(new ArrayList<IdentificadorRegistrado>());
		}

		if(!pessoaFisica.getIdentificadoresRegistrados().contains(identificador))
			pessoaFisica.getIdentificadoresRegistrados().add(identificador);

			
		atualizarEmails(pessoaFisica, correioEletronico);

		servicoPessoa.cadastrarPessoaFisica(pessoaFisica, getUsuarioLogado().getLogin());
	}

	/**
	 * Responsável por atualizar os {@link TipoParticipacaoParticipanteExterno} do 
	 * {@link ParticipanteProgramaIes}
	 * 
	 * @param participante
	 * @param tiposParticipacaoRemovidos
	 * @throws DAOException
	 */
	private void saveTiposParticipacao(ParticipanteProgramaIes participante) throws NegocioException{

		List<TipoParticipacaoParticipanteExterno> tiposParticipacaoRemovidos = new ArrayList<>();
		List<TipoParticipacaoParticipanteExterno> allParticipacao = getDao(TipoParticipacaoParticipanteExternoDao.class).findByParticipanteProgIes(participante.getId());
		
		if (ValidatorUtil.isNotEmpty(allParticipacao)) {
			for (TipoParticipacaoParticipanteExterno tipo : allParticipacao) {
				getGenericDao().detach(tipo);
				boolean existe = false;
				for(TipoParticipacaoParticipanteExterno tppe :participante.getTiposParticipacao()){
					if (tipo.getId() == tppe.getId())
						existe = true;
				}
				
				if (!existe)
					tiposParticipacaoRemovidos.add(tipo);
			}
		}
		
		try {
			if(!tiposParticipacaoRemovidos.isEmpty())
				remove(tiposParticipacaoRemovidos);
	
			if(participante.getTiposParticipacao() != null){
				for(TipoParticipacaoParticipanteExterno tppe :participante.getTiposParticipacao()){
					tppe.setParticipanteProgramaIes(participante);
					save(tppe);
				}
			}
		} catch (Exception e) {
			throw new NegocioException("Ocorreu um erro ao cadastrar/atualizar as participações.");
		}
	}

	/**
	 * Responsável por remover o {@link ParticipanteProgramaIes}
	 * 
	 * @param partProgIes
	 * @param programa
	 * @param usuario
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void removerParticipanteExterno(ParticipanteProgramaIes partProgIes, Programa programa) throws DAOException, NegocioException{

		validateRemocaoParticipanteExterno(partProgIes, programa);

		List<TipoParticipacaoParticipanteExterno> participacoes = getDao(TipoParticipacaoParticipanteExternoDao.class).findProjetadoByParticipanteProgIes(partProgIes.getId());
		for(TipoParticipacaoParticipanteExterno p : participacoes)
			remove(p);

		remove(partProgIes);
	}

	/**
	 * Valida a remoção de um participante externo
	 * @param partProgIes
	 * @param programa
	 * @throws DAOException
	 * @throws NegocioException
	 */
	private void validateRemocaoParticipanteExterno(ParticipanteProgramaIes partProgIes, Programa programa) throws DAOException, NegocioException {
		ListaMensagemNegocio erros = new ListaMensagemNegocio();

		if(ValidatorUtil.isNotEmpty(daoAutorProducao.findByRelacionamentoPrograma(partProgIes.getRelacionamentoPessoa().getId(), partProgIes.getPrograma().getId()))) 			
			erros.addErro("O participante externo não pôde ser removido, pois possui referência com alguma produção intelectual no ano atual ou em outros anos.");			

		if(getDao(BancaExaminadoraDao.class).findQtdParticipacaoByCategoriaPrograma(0, 0, partProgIes.getId(), 0, 0) > 0)
			erros.addErro("O participante externo não pôde ser removido, pois possui referência(s) com banca(s) de trabalho de conclusão no ano atual ou em outros anos.");			

		if(getDao(MembroProjetoDao.class).findQtdParticipacaoByCategoriaPrograma(0, 0, partProgIes.getId(), 0, 0) > 0)
			erros.addErro("O participante externo não pôde ser removido, pois possui referência(s) com projeto(s) de pesquisa no ano atual ou em outros anos.");			

		if(getDao(DocenteTurmaDao.class).findQtdParticipacaoByCategoriaPrograma(0, partProgIes.getId(), 0, 0, 0) > 0)
			erros.addErro("O participante externo não pôde ser removido, pois possui referência(s) com turma(s) no programa no ano atual ou em outros anos.");			

		if( ! erros.isEmpty()) 
			throw new NegocioException(erros);
	}


	/**
	 * Responsável por obter um {@link RelacionamentoPessoa} para o Docente
	 * 
	 * @param pessoaParticipante
	 * @param pessoaIes
	 * @return
	 * @throws DAOException
	 */
	private void obterRelacionamento(ParticipanteProgramaIes participanteProgramaIes, Pessoa pessoaParticipante, InstituicaoEnsino ies) {

		PapelPessoa subP = obterPapelPessoa(pessoaParticipante.getId(), TipoPapelPessoa.TIPO_PAPEL_PARTICIPANTE_EXTERNO, getUsuarioLogado().getLogin());
		PapelPessoa superP = obterPapelPessoa(ies.getId(), TipoPapelPessoa.TIPO_PAPEL_IES, getUsuarioLogado().getLogin());

		RelacionamentoPessoa relPessoaDocente = daoRelPessoa.findRelacionamentoPessoaBySubPapelSuperPapel(pessoaParticipante.getId(), subP.getTipoPapel().getId(), ies.getId(), superP.getTipoPapel().getId(),0);
		if(isEmpty(relPessoaDocente)){
			relPessoaDocente = new RelacionamentoPessoa();
			relPessoaDocente.setSubPapel(subP);
			relPessoaDocente.setSuperPapel(superP);
			relPessoaDocente.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
			TipoRelacionamentoPessoa trp = new TipoRelacionamentoPessoa();
			trp.setId(TipoRelacionamentoPessoa.TIPO_PARTICIPANTE_EXTERNO);
			relPessoaDocente.setTipoRelacionamento(trp);
		}

		servicoPessoa.ativarRelacionamento(relPessoaDocente);

		participanteProgramaIes.setRelacionamentoPessoa(relPessoaDocente);;
	}

	/**
	 * Método que retorna o {@link PapelPessoa} caso exista, ou cria caso não exista, 
	 * com base nos parâmetros
	 * 
	 * @param idPessoa
	 * @param idTipoPapelPessoa
	 * @param usuarioAlteracao
	 * @return
	 * @throws DAOException
	 */
	private PapelPessoa obterPapelPessoa(long idPessoa, long idTipoPapelPessoa, String usuarioAlteracao) {
		PapelPessoa papel = daoPapelPessoa.findProjetadoByPessoaTipoPapel(idPessoa, idTipoPapelPessoa);
		if(isEmpty(papel)){
			papel = new PapelPessoa();

			Pessoa p = new PessoaFisica();
			p.setId(idPessoa);
			papel.setPessoa(p);
			papel.setDhUltimaAlteracao(new Date());
			papel.setDsUsuarioUltimaAlteracao(usuarioAlteracao);
			TipoPapelPessoa tpp = new TipoPapelPessoa();
			tpp.setId(idTipoPapelPessoa);

			papel.setTipoPapel(tpp);
			papel.setNrVersao(1);
			servicoPessoa.cadastrarPapel(papel);
		}
		return papel;
	}

	/**
	 * Método que salva as abreviaturas de nomes de {@link PessoaFisica}
	 * 
	 * @param pessoaFisica
	 * @param abreviaturas
	 * @param abreviaturasRemovidas
	 * @throws DAOException
	 */
	private void salvarAbreviaturas(PessoaFisica pessoaFisica, 
			List<NomeAbnt> abreviaturas) throws NegocioException{

		List<NomeAbnt> allAbreviaturas = getDao(NomeAbntDao.class).findAllByPessoaFisica(pessoaFisica.getId());
		List<NomeAbnt> abreviaturasRemovidas = new ArrayList<NomeAbnt>();
		
		if(ValidatorUtil.isNotEmpty(allAbreviaturas)){
			for(NomeAbnt n: allAbreviaturas){
				getGenericDao().detach(n);
				boolean existe = false;
				for (NomeAbnt abreviatura : abreviaturas) {
					if(n.getId() == abreviatura.getId())
						existe = true;
				}
				
				if (!existe)
					abreviaturasRemovidas.add(n);
			}
		}

		try {
			if (!abreviaturasRemovidas.isEmpty())
				remove(abreviaturasRemovidas);
				
			if(abreviaturas != null){
				for(NomeAbnt n: abreviaturas){
					n.setPessoaFisica(pessoaFisica);
					n.setInPrincipal(n.isNomeAbntPrincipal() ? 'S' : 'N');
					save(n);
				}
			}
		} catch (Exception e) {
			throw new NegocioException("Ocorreu um erro ao atualizar as abreviaturas.");
		}
	}

	/**
	 * Responsável por alterar o vinculo do {@link ParticipanteProgramaIes}
	 * 
	 * @param participante
	 * @param dtFimVinculo 
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public void atualizarVinculo(ParticipanteProgramaIes participante, Date dtFimVinculo) throws DAOException, NegocioException {
		
		//Se é NULL, então é vinculação
		if(dtFimVinculo == null){
			
			TipoParticipacaoParticipanteExterno ultimoTipo = getDao(TipoParticipacaoParticipanteExternoDao.class).findUltimoByParticipanteExterno(participante.getId());
			if(isNotEmpty(ultimoTipo)){
				ultimoTipo.setDataFim(dtFimVinculo);
				update(ultimoTipo);
			}
			
			ParticipanteProgramaIes ppp = CloneUtil.clone(participante);
			ppp.setTiposParticipacao(getDao(TipoParticipacaoParticipanteExternoDao.class).findByParticipanteProgIes(participante.getId()));

			if(isPeriodoConcomitanteDocente(ppp.getPessoa().getId(), ppp)) {
				boolean emAssociacao = programaDao.isProgramaEmAssociacao(participante.getProgramaInstituicaoEnsino().getPrograma().getId());
				if (emAssociacao)
					throw new NegocioException("Não é possível realizar o cadastro, pois essa pessoa já está cadastrada na IES \'" + participante.getInstituicaoEnsino().getNomeSigla() + "\' como docente no programa.");
				else
					throw new NegocioException("Não é possível realizar o cadastro, pois essa pessoa já está cadastrada como docente no programa.");
			}

			List<Pair<Date, Date>> datasPosDocPrograma = posDocVinculoDao.findByProgramaPessoa(ppp.getPessoa().getId(), ppp.getProgramaInstituicaoEnsino().getPrograma().getId());
			for(TipoParticipacaoParticipanteExterno tppe : ppp.getTiposParticipacao()) {
				List<Pair<Date, Date>> datas = new ArrayList<>();
				datas.addAll(datasPosDocPrograma);
				datas.add(new Pair<>(tppe.getDataInicio(), tppe.getDataFim()));

				if (CalendarUtil.isConcomitante(datas))
					throw new NegocioException("Não é possível realizar o cadastro, pois essa pessoa já está cadastrada como Pós-Doc no programa.");
			}
			
		}else{
			//Se é não é null então é desvinculação
			validateDesvinculacaoParticipanteExterno(participante, dtFimVinculo);
			fecharTiposParticipacao(participante, dtFimVinculo);
		}
		
	}
	
	/**
	 * Método utilizado APENAS pela DAV para atualizar os vínculos de um participante sem validações
	 * @param participante
	 * @throws DAOException
	 */
	public void atualizarVinculosSemValidacao(ParticipanteProgramaIes participante) throws DAOException {
		
		List<TipoParticipacaoParticipanteExterno> participacoesBanco = getDao(TipoParticipacaoParticipanteExternoDao.class).findProjetadoByParticipanteProgIes(participante.getId());
		List<TipoParticipacaoParticipanteExterno> listaRemovidos = new ArrayList<>();
		
		for (TipoParticipacaoParticipanteExterno participacaoBanco : participacoesBanco) {
    		boolean remover = true;
    		for (TipoParticipacaoParticipanteExterno participacao : participante.getTiposParticipacao()) {
    			if (participacaoBanco.getId() == participacao.getId())
    				remover = false;
    		}
    		
    		if (remover)
    			listaRemovidos.add(participacaoBanco);
    	}
    	
    	for (TipoParticipacaoParticipanteExterno participacao : participante.getTiposParticipacao()) {
    		if (participacao.getId() <= 0)
    			participacao.setParticipanteProgramaIes(participante);
    	}
    	
    	daoParticipante.clearSession();
		
    	if (ValidatorUtil.isNotEmpty(listaRemovidos))
    		remove(listaRemovidos);
    	
    	if (ValidatorUtil.isNotEmpty(participante.getTiposParticipacao()))
    		save(participante.getTiposParticipacao());
	}

	/**
	 * Valida a desvinculação de um participante externo
	 * @param partProgIes
	 * @param programa
	 * @throws DAOException
	 * @throws NegocioException
	 */
	private void validateDesvinculacaoParticipanteExterno(ParticipanteProgramaIes partProgIes, Date dataDesvinculo) throws DAOException, NegocioException {
		ListaMensagemNegocio erros = new ListaMensagemNegocio();

		if(daoAutorProducao.existeAutorAlgumaProducao(partProgIes.getRelacionamentoPessoa().getPessoa().getId(), partProgIes.getPrograma().getId(),dataDesvinculo)) 			
			erros.addErro("O participante externo não pôde ser desvinculado na data informada, pois ele possui referência(s) em alguma produção intelectual com data posterior à informada.");			

		if(getDao(BancaExaminadoraDao.class).findQtdParticipacaoByCategoriaProgramaDataVerificacao(0, 0, partProgIes.getId(), 0, dataDesvinculo) > 0)
			erros.addErro("O participante externo não pôde ser desvinculado na data informada, pois ele possui referência(s) em banca(s) de trabalho de conclusão com data posterior à informada.");			

//		if(getDao(MembroProjetoDao.class).findQtdParticipacaoByCategoriaPrograma(0, 0, partProgIes.getId(), 0, 0, dataDesvinculo) > 0)
//			erros.addErro("O participante externo não pôde ser desvinculado na data informada, pois ele possui referência(s) em projeto(s) de pesquisa com data posterior à informada.");			

		if(getDao(DocenteTurmaDao.class).findQtdParticipacaoByCategoriaPrograma(0, partProgIes.getId(), 0, 0, 0, CalendarUtil.getAno(dataDesvinculo), false) > 0) 
			erros.addErro("O participante externo não pôde ser desvinculado na data informada, pois ele possui referência(s) em turma(s) com data posterior à informada.");			

//		if(getDao(OrientacaoDao.class).findQntOrientacaoByCategoriaPrograma(0, partProgIes.getId(),0, partProgIes.getPrograma().getId(), dataDesvinculo) > 0)
//			erros.addErro("O participante externo não pôde ser desvinculado, pois ele possui referência(s) em coorientação(ões) com data posterior à informada.");		
		
		if( ! erros.isEmpty()) 
			throw new NegocioException(erros);
	}
	
	/**
	 * Fecha os tipos de participação do participante externo
	 * @param participante
	 * @param dtFimVinculo
	 * @throws DAOException
	 */
	private void fecharTiposParticipacao(ParticipanteProgramaIes participante, Date dtFimVinculo) throws DAOException {
		List<TipoParticipacaoParticipanteExterno> tipos = getDao(TipoParticipacaoParticipanteExternoDao.class).findByParticipanteProgIes(participante.getId());
		if(isNotEmpty(tipos)){
			for(TipoParticipacaoParticipanteExterno tpp : tipos){
				
				if(isEmpty(tpp.getDataFim()) || !CalendarUtil.isOrdemTemporal(tpp.getDataFim(), dtFimVinculo, true)){
					tpp.setDataFim(dtFimVinculo);
					if(!CalendarUtil.isOrdemTemporal(tpp.getDataInicio(), tpp.getDataFim(), true))
						tpp.setDataInicio(tpp.getDataFim());
					update(tpp);
				}
				
			}
		}
	}
	
	private boolean isSemVinculoAberto(List<TipoParticipacaoParticipanteExterno> participacoes) {
		
		for(TipoParticipacaoParticipanteExterno participacao : participacoes) {
    		if(participacao.getDataFim() == null)
    			return false;
    	}
		
		return true;
	}
	
	public Map<ParticipanteProgramaIes, ParticipanteProgramaIes> migraParticipanteExterno(List<ParticipanteProgramaIes> participantes, 
			Map<ProgramaInstituicaoEnsino, ProgramaInstituicaoEnsino> programaIesDePara, Map<RelacionamentoPessoa, RelacionamentoPessoa> relacionamentoDePara, 
			Programa programaOrigem, Programa programaDestino, Date dataReferencia, StatusMigracaoNotificacao status) throws NegocioException{
		
		if (ValidatorUtil.isEmpty(participantes))
			throw new NegocioException("Não foram informados participantes externos para migração.");
		
		List<ParticipanteProgramaIes> participantesBD = getGenericDao().findByField(ParticipanteProgramaIes.class, "programa.id", programaOrigem.getId());
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		for (ParticipanteProgramaIes participante : participantes){
			if (!participantesBD.contains(participante))
				erros.addErro("O participante externo "+participante.getPessoa().getNmPessoa().toUpperCase()+" não pertence ao programa "+programaOrigem.getDescricao()+".");
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
		if (relacionamentoDePara == null)
			relacionamentoDePara = new HashMap<>();
		
		Map<ParticipanteProgramaIes, ParticipanteProgramaIes> participanteDePara = new HashMap<>();
		
		for (ParticipanteProgramaIes participante : participantesBD){
			
			try {
				if (participantes.contains(participante)){
					ParticipanteProgramaIes novoParticipante = CloneUtil.clone(participante);
					novoParticipante.setId(0);
					novoParticipante.setPrograma(programaDestino);
					novoParticipante.setProgramaInstituicaoEnsino(programaIesDePara.get(participante.getProgramaInstituicaoEnsino()));
					novoParticipante.setTiposParticipacao(new ArrayList<TipoParticipacaoParticipanteExterno>());
					
					for (TipoParticipacaoParticipanteExterno tpParticipacao : participante.getTiposParticipacao()){
						TipoParticipacaoParticipanteExterno novoTpParticipacao = CloneUtil.clone(tpParticipacao);
						novoTpParticipacao.setId(0);
						novoTpParticipacao.setParticipanteProgramaIes(null);
						
						novoParticipante.getTiposParticipacao().add(novoTpParticipacao);
					}
					
					obterRelacionamento(novoParticipante, participante.getPessoa(), programaIesDePara.get(participante.getProgramaInstituicaoEnsino()).getInstituicaoEnsino());
					
					obterParticipanteProgramaIes(novoParticipante);
					
					saveTiposParticipacao(novoParticipante);
					
					fecharTiposParticipacao(participante, dataReferencia);
					
					relacionamentoDePara.put(participante.getRelacionamentoPessoa(),novoParticipante.getRelacionamentoPessoa());
					participanteDePara.put(participante, novoParticipante);
					
					if (status != null)
						status.notificaValorStatusMigracao(ParticipanteProgramaIes.class, participante.getId(), novoParticipante.getId());
				}
			} catch (Exception e) {
				NegocioException ex = new NegocioException("Ocorreu um erro ao salvar o participante externo "+participante.getPessoaFisica().getNmPessoa()+" migrados.", e);
				if (e instanceof NegocioException)
					ex.getListaMensagens().addAll((((NegocioException) e).getListaMensagens()));
				
				throw ex;
			}
		}
		
		return participanteDePara;
			
	}
	
	public Map<ParticipanteProgramaIes, ParticipanteProgramaIes> fundiParticipanteExterno(List<ParticipanteProgramaIes> participantes, 
			Map<ProgramaInstituicaoEnsino, ProgramaInstituicaoEnsino> programaIesDePara, Map<RelacionamentoPessoa, RelacionamentoPessoa> relacionamentoDePara, 
			Programa programaOrigem, Programa programaDestino, Date dataReferencia, StatusMigracaoNotificacao status) throws NegocioException{
		
		if (ValidatorUtil.isEmpty(participantes))
			throw new NegocioException("Não foram informados participantes externos para migração.");
		
		List<ParticipanteProgramaIes> participantesBD = getGenericDao().findByField(ParticipanteProgramaIes.class, "programa.id", programaOrigem.getId());
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		for (ParticipanteProgramaIes participante : participantes){
			if (!participantesBD.contains(participante))
				erros.addErro("O participante externo "+participante.getPessoa().getNmPessoa().toUpperCase()+" não pertence ao programa "+programaOrigem.getDescricao()+".");
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
		if (relacionamentoDePara == null)
			relacionamentoDePara = new HashMap<>();
		
		Map<ParticipanteProgramaIes, ParticipanteProgramaIes> participanteDePara = new HashMap<>();
		
		List<ParticipanteProgramaIes> participantesDestino = getDao(ParticipanteExternoDao.class).findGeral(null, null, programaDestino.getId(), null, 0, null, null);
		
		for (ParticipanteProgramaIes participante : participantesBD){
			
			try {
				if (participantes.contains(participante)){
					
					for (ParticipanteProgramaIes participanteDestino : participantesDestino){
						if (participante.getRelacionamentoPessoa().equals(participanteDestino.getRelacionamentoPessoa())){
							relacionamentoDePara.put(participante.getRelacionamentoPessoa(), participanteDestino.getRelacionamentoPessoa());
							participanteDePara.put(participante, participanteDestino);
							
							if (status != null)
								status.notificaValorStatusMigracao(ParticipanteProgramaIes.class, participante.getId(), participanteDestino.getId());
							
							break;
						}
					}
					
					if (!participanteDePara.containsKey(participante)){
						ParticipanteProgramaIes novoParticipante = CloneUtil.clone(participante);
						novoParticipante.setId(0);
						novoParticipante.setPrograma(programaDestino);
						novoParticipante.setProgramaInstituicaoEnsino(programaIesDePara.get(participante.getProgramaInstituicaoEnsino()));
						novoParticipante.setTiposParticipacao(new ArrayList<TipoParticipacaoParticipanteExterno>());
						
						for (TipoParticipacaoParticipanteExterno tpParticipacao : participante.getTiposParticipacao()){
							if (MigracaoProgramaHelper.isDataReferenciaNoPeriodo(dataReferencia, tpParticipacao.getDataInicio(), tpParticipacao.getDataFim())){
								TipoParticipacaoParticipanteExterno novoTpParticipacao = CloneUtil.clone(tpParticipacao);
								novoTpParticipacao.setId(0);
								novoTpParticipacao.setParticipanteProgramaIes(null);
								
								novoParticipante.getTiposParticipacao().add(novoTpParticipacao);
							}
						}
						
						obterRelacionamento(novoParticipante, participante.getPessoa(), programaIesDePara.get(participante.getProgramaInstituicaoEnsino()).getInstituicaoEnsino());
						
						obterParticipanteProgramaIes(novoParticipante);
						
						saveTiposParticipacao(novoParticipante);
						
						fecharTiposParticipacao(participante, dataReferencia);
						
						relacionamentoDePara.put(participante.getRelacionamentoPessoa(),novoParticipante.getRelacionamentoPessoa());
						participanteDePara.put(participante, novoParticipante);
						
						if (status != null)
							status.notificaValorStatusMigracao(ParticipanteProgramaIes.class, participante.getId(), novoParticipante.getId());
					}
				}
			} catch (Exception e) {
				NegocioException ex = new NegocioException("Ocorreu um erro ao salvar a fusão do participante externo "+participante.getPessoaFisica().getNmPessoa().toUpperCase()+".", e);
				if (e instanceof NegocioException)
					ex.getListaMensagens().addAll((((NegocioException) e).getListaMensagens()));
				
				throw ex;
			}
		}
		
		return participanteDePara;
			
	}
	
}