package br.gov.capes.sucupira.coletaonline.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ConversationScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.hibernate.Hibernate;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.EnderecoFisicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.EPortadorNecessidadesEspeciais;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.sucupira.coletaonline.dao.MembroProjetoDao;
import br.gov.capes.sucupira.coletaonline.dao.OrientacaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TipoParticipacaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.MembroProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacaoParticipanteExterno;
import br.gov.capes.sucupira.coletaonline.validador.ParticipanteProgramaIesValidador;
import br.gov.capes.sucupira.gestaoppg.jsf.ArvoreAreaConhecimento;

@Named
@ConversationScoped
public class ParticipanteProgramaIesMBean extends AbstractCadastroPessoaMBean<ParticipanteProgramaIes> implements Serializable,ComponenteCadastroPessoa {

	private static final long serialVersionUID = 1196134504541692034L;

	private static final String FORMULARIO = "/coleta_online/participanteExterno/formParticipanteProgramaIes";
	
	@Inject
	private MembroProjetoDao membroProjetoDao;

	@Inject
	private OrientacaoDao orientacaoDao;
	
	@Inject
	private ComponenteCadastroPessoaMBean componenteCadastroPessoas;
	
	@Inject
	private ArvoreAreaConhecimento arvoreAreaAvaliacao;
	
	@Inject
	private ParticipanteProgramaIesValidador validador;
	
	private MantenedorParticipanteProgramaIes mantenedor;
	
	private boolean cadastroSemIdentificador;
	
	private boolean cadastroParticipanteExternoSemNumero;
	
	private boolean vinculadoIes;
	
	private InstituicaoEnsino iesVinculo;
	
	private TipoParticipacaoParticipanteExterno participacao;

	private int posicaoParticipacao;
	
	private String anoTitulo;
	
	private boolean disabledTipoParticipacao;
	
	private boolean renderCadastroSemIdentificador;
	
	private boolean mostrarBtnLimpar = false;
	
	private boolean exibirDtNascimento;
	
	private boolean exibirBuscaPorEmail;
	
	private boolean exibeCheckBuscas = true;
	
	
	/** Endereço da pessoa Docente */
	private CorreioEletronico correioEletronico;
	
	/** Participante externo utilizado no cadastro */
	private ParticipanteProgramaIes participante;
	
	/** Título de Pessoa Física */
	private TituloPessoaFisica tituloPessoaFisica;
	
	private boolean mostraOrcid = true;
	
		
	private void reset() throws DAOException {
		obj = new ParticipanteProgramaIes();
		obj.setProgramaInstituicaoEnsino(getProgramaIesAtual());
		obj.setTiposParticipacao(new ArrayList<TipoParticipacaoParticipanteExterno>());
		
		anoTitulo = null;
		
		renderCadastroSemIdentificador = true;
		exibirDtNascimento = true;
		exibirBuscaPorEmail = false;
		
		participacao = new TipoParticipacaoParticipanteExterno();
		participacao.setTipoParticipacao(new TipoParticipacao());
				
		cadastroSemIdentificador = false;
		cadastroParticipanteExternoSemNumero = false;
		componenteCadastroPessoas.init();
		componenteCadastroPessoas.setRenderizaEmail(true);
		componenteCadastroPessoas.setRenderizaAbreviatura(true);
		componenteCadastroPessoas.setRenderizaProdutividadePesquisa(true);
		componenteCadastroPessoas.setRenderizalabelIdentificador(true);
		componenteCadastroPessoas.setRenderizalabelNumero(true);
		componenteCadastroPessoas.setDisabledPaisExpedidor(true);
		componenteCadastroPessoas.setTiposIdentificador(new ArrayList<TipoIdentificadorRegistrado>());
		componenteCadastroPessoas.getTiposIdentificador().add(getGenericDao().findByPrimaryKey(TipoIdentificadorRegistrado.class, TipoIdentificadorRegistrado.CPF));
		componenteCadastroPessoas.setRenderizaPaisDocumento(true);
		
		
		iesVinculo = new InstituicaoEnsino();
		
		arvoreAreaAvaliacao.reset();
		
		posicaoParticipacao = -1;
	}
	
	@PostConstruct
	private void init() throws Exception {
		
		
		limparDados();
		
		correioEletronico = new CorreioEletronico();
		tituloPessoaFisica = new TituloPessoaFisica();
	    exibirBuscaPorEmail = false;
	    exibirDtNascimento = true;
		renderCadastroSemIdentificador = false;
		cadastroParticipanteExternoSemNumero = false;
		componenteCadastroPessoas.setDisabledTipoIdentificador(false);
    	componenteCadastroPessoas.setDisabledIdentificador(false);
		componenteCadastroPessoas.setRenderizaBuscaPorEmail(false);
		componenteCadastroPessoas.setRenderizalabelIdentificador(true);
		componenteCadastroPessoas.setRenderizalabelNumero(true);
		componenteCadastroPessoas.setRenderizaAbreviatura(true);
		componenteCadastroPessoas.setRenderizaEmail(true);
		componenteCadastroPessoas.setRenderizaPaisDocumento(true);
		componenteCadastroPessoas.setRenderizaProdutividadePesquisa(true);
		componenteCadastroPessoas.setAlterarPessoa(false);
		componenteCadastroPessoas.setDisableDados(false);
		componenteCadastroPessoas.setTiposIdentificador(new ArrayList<TipoIdentificadorRegistrado>());
		componenteCadastroPessoas.getTiposIdentificador().add(
				getGenericDao().findByPrimaryKey(TipoIdentificadorRegistrado.class, TipoIdentificadorRegistrado.CPF));
			
		
	}

	
	public String iniciaCadastro(MantenedorParticipanteProgramaIes mantenedor) throws DAOException {
		alterarPessoa = false;
		reset();
		this.mantenedor = mantenedor;
		
		return FORMULARIO;
	}
	
	public String iniciaAlteracao(MantenedorParticipanteProgramaIes mantenedor,ParticipanteProgramaIes participante) throws DAOException {
		reset();
		exibeCheckBuscas = false;
		renderCadastroSemIdentificador = false;
		alterarPessoa = true;
		
		obj = getGenericDao().findByPrimaryKey(participante);
		Hibernate.initialize(obj.getTiposParticipacao());
		componenteCadastroPessoas.setPessoaFisica(getGenericDao().findByPrimaryKey(PessoaFisica.class, obj.getPessoa().getId()));
		componenteCadastroPessoas.setCorreioEletronico(getDao(CorreioEletronicoDao.class).findProjetadoByPessoa(obj.getPessoa().getId()));
		componenteCadastroPessoas.setIdentificadorRegistrado(componenteCadastroPessoas.getPessoaFisica().getCPFouPassaporte());
		componenteCadastroPessoas.atualizarValoresPessoa(null);
		componenteCadastroPessoas.setAlterarPessoa(true);
		componenteCadastroPessoas.setTiposIdentificador(new ArrayList<TipoIdentificadorRegistrado>());
		componenteCadastroPessoas.getTiposIdentificador().add(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.CPF));
		componenteCadastroPessoas.getTiposIdentificador().add(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.PASSAPORTE));
		componenteCadastroPessoas.getTiposIdentificador().add(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.IDENTIFICADOR_CAPES));
		componenteCadastroPessoas.getTiposIdentificador().add(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.ORCID));
		componenteCadastroPessoas.getPessoaFisica().setEnderecosFisicos(getDao(EnderecoFisicoDao.class).findEnderecoFisicoByPessoa(obj.getPessoa().getId()));
		
		for(TipoIdentificadorRegistrado t: componenteCadastroPessoas.getTiposIdentificador()) {
			if(t.getId() == TipoIdentificadorRegistrado.CPF)
				t.setDsTipoIdentificador("CPF");
			if(t.getId() == TipoIdentificadorRegistrado.PASSAPORTE)
				t.setDsTipoIdentificador("PASSAPORTE");
			if(t.getId() == TipoIdentificadorRegistrado.IDENTIFICADOR_CAPES)
				t.setDsTipoIdentificador("IDENTIFICADOR CAPES");
			if(t.getId() == TipoIdentificadorRegistrado.ORCID)
				t.setDsTipoIdentificador("ORCID");
		}
		
		if (ValidatorUtil.isNotEmpty(obj.getInstituicaoEnsinoOrigem())) {
			iesVinculo = CloneUtil.clone(obj.getInstituicaoEnsinoOrigem());
			vinculadoIes = true;
		}
		
		if(componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isIdentificadorCapes())
			exibirDtNascimento = false;

		
		this.mantenedor = mantenedor;
		
		return FORMULARIO;
	}
	
	public String finaliza() throws NegocioException, DAOException {
		
		obj.setInstituicaoEnsinoOrigem(iesVinculo);
		obj.setRelacionamentoPessoa(new RelacionamentoPessoa());
		obj.getRelacionamentoPessoa().inicializarDados();
		obj.getRelacionamentoPessoa().getSubPapel().setPessoa(componenteCadastroPessoas.getPessoaFisica());
		obj.getPessoaFisica().setCorreioEletronico(componenteCadastroPessoas.getCorreioEletronico());
		obj.getPessoaFisica().setNomesAbreviados(componenteCadastroPessoas.getAbreviaturas());
		
		if (cadastroParticipanteExternoSemNumero==true) {
			obj.getPessoaFisica().setIdentificadorRegistrado(null);
			obj.getPessoaFisica().setNmPessoa(componenteCadastroPessoas.getPessoaFisica().getNmPessoa().toUpperCase());
			obj.getPessoaFisica().setDtNascimento(CalendarUtil.criarData("01/01/1990"));
			obj.getPessoaFisica().setDsIdentificadorRegistrado("Identificador Capes");
			obj.getPessoaFisica().setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
			obj.getPessoaFisica().setPaisExpedidor(new Pais(Pais.NAO_INFORMADO));
			obj.getPessoaFisica().getPaisExpedidor().setId(251);
			obj.getPessoaFisica().setTipoIdentificador(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.IDENTIFICADOR_CAPES));
			
			
			
		} else {
			obj.getPessoaFisica().setIdentificadorRegistrado(componenteCadastroPessoas.getIdentificadorRegistrado());
			obj.getPessoaFisica().setDsIdentificadorRegistrado(componenteCadastroPessoas.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado());
		}
		//Variavel criada para ao carregar o obj pessoa no obterPessoa, ele poder ser identificador como participante estrangeiro.
		if(cadastroParticipanteExternoSemNumero) {
			obj.getRelacionamentoPessoa().getPessoaFisica().setParticipanteEstrangeiroSemOrcId(true);
		}
		
		

		if (componenteCadastroPessoas.getOrcid().getId() == 0 && ValidatorUtil.isNotEmpty(componenteCadastroPessoas.getOrcid().getNumeroIdentificadorRegistrado())) {
			boolean possuiORCid = false;
			for (IdentificadorRegistrado ir : obj.getPessoa().getIdentificadoresRegistrados()) {
				if (ir.getTipoIdentificadorRegistrado() != null && TipoIdentificadorRegistrado.ORCID == ir.getTipoIdentificadorRegistrado().getId()) {
					possuiORCid = true;
					ir.setNumeroIdentificadorRegistrado(componenteCadastroPessoas.getOrcid().getNumeroIdentificadorRegistrado());
				}
			}
			if (!possuiORCid) {
				componenteCadastroPessoas.getOrcid().setPessoa(obj.getPessoaFisica());
				componenteCadastroPessoas.getOrcid().setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));
				componenteCadastroPessoas.getOrcid().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.ORCID));
				obj.getPessoaFisica().getIdentificadoresRegistrados().add(componenteCadastroPessoas.getOrcid());
			}
		}
		if(!ValidatorUtil.isEmpty(componenteCadastroPessoas.getIdentificadorRegistrado().getPaisExpedidor())){
			obj.getPessoaFisica().setPaisExpedidor(componenteCadastroPessoas.getIdentificadorRegistrado().getPaisExpedidor());
		} else if(cadastroSemIdentificador) {
			obj.getPessoaFisica().setPaisExpedidor(new Pais(Pais.NAO_INFORMADO));
		}
		
		obj.getPessoaFisica().setEnderecosFisicos(componenteCadastroPessoas.getPessoaFisica().getEnderecosFisicos());
	
		//validador.valida(obj);
		
		return mantenedor.finaliza(obj);
	}
	
	public String getAlertaReferenciaAlteracao() throws DAOException, NegocioException {
    	
		if(ValidatorUtil.isNotEmpty(obj)) {

			List<Orientacao> orientacoes = orientacaoDao.findByRelacionamentoPrograma(obj.getRelacionamentoPessoa().getId(), 0, obj.getPrograma().getId());
			List<MembroProjeto> projetos = membroProjetoDao.findByCategoriaPrograma(0, 0, obj.getId(), 0, 0);

			boolean temProjetos = validatePeriodoConcomitanteProjeto(projetos);
			boolean temOrientacoes = validatePeriodoConcomitanteOrientacao(orientacoes);
			
			if (temProjetos && temOrientacoes)
				return "ATENÇÃO! Ao concluir essa operação, o(s) vinculo(s) do participante externo em projetos(s) de pesquisa e (co)orientação(ões) será(ão) finalizado(s). Deseja realmente continuar?";

			if (temProjetos)
				return "ATENÇÃO! Ao concluir essa operação, o(s) vinculo(s) do participante externo em projetos(s) de pesquisa será(ão) finalizado(s). Deseja realmente continuar?";
			
			if (temOrientacoes)
				return "ATENÇÃO! Ao concluir essa operação, o(s) vinculo(s) do participante externo em (co)orientação(ões) será(ão) finalizado(s). Deseja realmente continuar?";
    		
	    }
		return null;
	}
	
	public boolean isMostrarReferenciaAlteracao() throws DAOException, NegocioException {
		
		for (TipoParticipacaoParticipanteExterno participacoes : obj.getTiposParticipacao()) {
			if(participacoes.getDataFim() == null && participacoes.getId() > 0)
	    		return false;
			
			Date dataAtual= new Date();
	    	
	    	if(participacoes.getDataFim() != null && participacoes.getDataFim().after(dataAtual))
	    		return false;
		}
		
		if (ValidatorUtil.isNotEmpty(obj)) {
			
			List<Orientacao> orientacoes = orientacaoDao.findByRelacionamentoPrograma(obj.getRelacionamentoPessoa().getId(), 0, obj.getPrograma().getId());
			List<MembroProjeto> projetos = membroProjetoDao.findByCategoriaPrograma(0, 0, obj.getId(), 0, 0);

			return validatePeriodoConcomitanteProjeto(projetos) || validatePeriodoConcomitanteOrientacao(orientacoes);

		}
		return false;
	}

	public boolean validatePeriodoConcomitanteProjeto(List<MembroProjeto> projetos) throws NegocioException {
		
		ListaMensagens lista = new ListaMensagens();
		
		for (MembroProjeto m : projetos) {
			for (TipoParticipacaoParticipanteExterno participacoes : obj.getTiposParticipacao()) {
				if (ValidatorUtil.validaOrdemTemporalDatas(m.getDataInicio(), participacoes.getDataFim(), false, "Data fim", lista))
					return true;
			}
		}
		return false;
		
	}

	public boolean validatePeriodoConcomitanteOrientacao(List<Orientacao> orientacoes) throws NegocioException {

		ListaMensagens lista = new ListaMensagens();
		
		for (Orientacao orientacao : orientacoes) {
			for (TipoParticipacaoParticipanteExterno participacoes : obj.getTiposParticipacao()) {
				if (ValidatorUtil.validaOrdemTemporalDatas(orientacao.getInicio(), participacoes.getDataFim(), false, "Data fim", lista))
					return true;
			}
		}
		return false;
	}
	
	public String cancela() throws NegocioException {
		if(mantenedor == null) {
			addMensagemErro("Ocorreu um erro ao tentar realizar esta operação! Por favor, tente novamente.");
			return cancelar();
		}
				
		return mantenedor.cancela();
	}
	
	public void atualizaComponenteCadastroPessoas() {
		componenteCadastroPessoas.init();
        componenteCadastroPessoas.setRenderizalabelIdentificador(true);
        componenteCadastroPessoas.setRenderizalabelNumero(true);
        componenteCadastroPessoas.getTiposIdentificador().clear();

        TipoIdentificadorRegistrado tipoIdentificador = getGenericDao().findByPrimaryKey(TipoIdentificadorRegistrado.class, TipoIdentificadorRegistrado.CPF);
        componenteCadastroPessoas.getTiposIdentificador().add(tipoIdentificador);
		
		if (cadastroSemIdentificador && !cadastroParticipanteExternoSemNumero) {
			exibirDtNascimento = false;
			componenteCadastroPessoas.getIdentificadorRegistrado().setPaisExpedidor(new Pais());
			
			tipoIdentificador = getGenericDao().findByPrimaryKey(TipoIdentificadorRegistrado.class, TipoIdentificadorRegistrado.ORCID);

            if (tipoIdentificador != null) {
                componenteCadastroPessoas.getIdentificadorRegistrado().setTipoIdentificadorRegistrado(tipoIdentificador);
            }
			
            componenteCadastroPessoas.getTiposIdentificador().clear();
            componenteCadastroPessoas.getTiposIdentificador().add(tipoIdentificador);
            
			componenteCadastroPessoas.setRenderizalabelIdentificador(true);
			componenteCadastroPessoas.setRenderizalabelNumero(true);
			componenteCadastroPessoas.setRenderizaDivIdentificadorRegistrado(true);
			componenteCadastroPessoas.setRenderizaPaisDocumento(false);
			componenteCadastroPessoas.setRenderizaPNE(true);
		}
		//Fluxo para tratar quando o usuário e estrangeiro mas não tem o número do orcid.
		else if (cadastroSemIdentificador && cadastroParticipanteExternoSemNumero) {
			exibirDtNascimento = false;
			componenteCadastroPessoas.getIdentificadorRegistrado().setPaisExpedidor(new Pais());
			
			tipoIdentificador = getGenericDao().findByPrimaryKey(TipoIdentificadorRegistrado.class, TipoIdentificadorRegistrado.IDENTIFICADOR_CAPES);

            if (tipoIdentificador != null) {
                componenteCadastroPessoas.getIdentificadorRegistrado().setTipoIdentificadorRegistrado(tipoIdentificador);
            }
			
            componenteCadastroPessoas.getTiposIdentificador().clear();
            componenteCadastroPessoas.getTiposIdentificador().add(tipoIdentificador);
            
			componenteCadastroPessoas.setRenderizalabelIdentificador(false);
			componenteCadastroPessoas.setRenderizalabelNumero(false);
			componenteCadastroPessoas.setRenderizaDivIdentificadorRegistrado(false);
			
			componenteCadastroPessoas.setRenderizaBuscaPorEmail(false);
			componenteCadastroPessoas.setRenderizaPaisDocumento(false);
			componenteCadastroPessoas.setRenderizaPNE(true);
		}
		
		else {
			componenteCadastroPessoas.setRenderizaPaisDocumento(true);
			componenteCadastroPessoas.getTiposIdentificador().clear();
			componenteCadastroPessoas.getTiposIdentificador().add(getGenericDao().findByPrimaryKey(TipoIdentificadorRegistrado.class, TipoIdentificadorRegistrado.CPF));
			
			exibirDtNascimento = true;
			componenteCadastroPessoas.setRenderizaBuscaPorEmail(false);
			cadastroSemIdentificador = false;
			exibirBuscaPorEmail = true;
		}
		
		if(exibirBuscaPorEmail) {
			componenteCadastroPessoas.setRenderizaBuscaPorEmail(true);
			componenteCadastroPessoas.setRenderizaEmail(false);
		} 
		

	}
	
	@Override
	public void atualizarValoresPessoa(AjaxBehaviorEvent e) throws DAOException {
		List<IdentificadorRegistrado> identificadores = new ArrayList<>();
		String msgErro = "";

		if (ValidatorUtil.isNotEmpty(
				componenteCadastroPessoas.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado())) {
			identificadores.addAll(getDao(IdentificadorRegistradoDao.class).findAllIdentificadores(
					componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId(),
					componenteCadastroPessoas.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado()));
		}

		PessoaFisica p;

		if (!isEmpty(identificadores)) {
			componenteCadastroPessoas.setIdentificadorRegistrado(identificadores.get(0));
			p = (PessoaFisica) servicoPessoa.recuperarPessoaServico(componenteCadastroPessoas.getIdentificadorRegistrado().getPessoa().getId());
			p.setPaisExpedidor(componenteCadastroPessoas.getIdentificadorRegistrado().getPaisExpedidor());
			p.setDsIdentificadorRegistrado(componenteCadastroPessoas.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado());
			p.setTipoIdentificador(componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado());

			if(e == null) {
				componenteCadastroPessoas.setDisabledTipoIdentificador(true);
				componenteCadastroPessoas.setDisabledIdentificador(true);
				
				if(componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isPassaporte())
					componenteCadastroPessoas.getTiposIdentificador().add(getGenericDao().findByPrimaryKey(TipoIdentificadorRegistrado.class, TipoIdentificadorRegistrado.PASSAPORTE));
				else if(componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isIdentificadorCapes())
					componenteCadastroPessoas.getTiposIdentificador().add(getGenericDao().findByPrimaryKey(TipoIdentificadorRegistrado.class, TipoIdentificadorRegistrado.IDENTIFICADOR_CAPES));
			}
			

		} else {
			p = getDao(PessoaDao.class).findPessoaByIdentificadorRegistrado(
					componenteCadastroPessoas.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado(),
					componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId());
		}

		if (!isEmpty(p)) {

			CorreioEletronico correio = getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(p.getId());
			p.setEmails(getDao(CorreioEletronicoDao.class).findAllCorreioEletronicoByPessoa(p.getId()));

			p.getPais();
			p.getPaisExpedidor();

			if (correio != null)
				componenteCadastroPessoas.setCorreioEletronico(CloneUtil.clone(correio));
			else
				componenteCadastroPessoas.setCorreioEletronico(new CorreioEletronico());

			componenteCadastroPessoas.setPortadorNecessidadesEspeciais(
					EPortadorNecessidadesEspeciais.valueOf(p.getNecessidadeEspecial()));
			componenteCadastroPessoas.setAbreviaturas(getDao(NomeAbntDao.class).findAllByPessoaFisica(p.getId()));
			componenteCadastroPessoas.setPessoaFisica(p);
			componenteCadastroPessoas.getPessoaFisica();
			componenteCadastroPessoas.setDisableDados(true);
			
			IdentificadorRegistrado orcid = getDao(IdentificadorRegistradoDao.class).findByPessoaTipoIdentificador(p.getId(), TipoIdentificadorRegistrado.ORCID);
			if (ValidatorUtil.isNotEmpty(orcid)) {
				componenteCadastroPessoas.setOrcid(orcid);
			} else {
				componenteCadastroPessoas.setOrcid(null);
			}
		} else {

			componenteCadastroPessoas.resetPessoa();

			try {
				if (componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isCPF()) {
					msgErro = "CPF informado é inválido e/ou não consta na base de dados da Receita Federal.";
					componenteCadastroPessoas.setDisableDados(true);

					componenteCadastroPessoas.getPessoaFisica().setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));

					if (!isEmpty(componenteCadastroPessoas.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado()))
						servicoPessoa.carregarPessoaFisica(componenteCadastroPessoas.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado(),
								componenteCadastroPessoas.getPessoaFisica(), getUsuarioLogado().getLogin());

				} else if (componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isORCID()) {
					msgErro = "Não foi possível encontrar o ORCID na base da CAPES. Por favor, entre em contato com o participante para a realizar o procedimento de autorização de uso do ORCID";
					componenteCadastroPessoas.setDisableDados(true);
					
					if(!isEmpty(componenteCadastroPessoas.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado()))
							servicoPessoa.carregarPessoaFisicaPorIdentificadorTipo(
									componenteCadastroPessoas.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado(),
										new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.ORCID),
											componenteCadastroPessoas.getPessoaFisica());						
						
				} else {

					componenteCadastroPessoas.setDisableDados(false);
					componenteCadastroPessoas.getPessoaFisica().setPaisExpedidor(new Pais());
				}

			} catch (Exception e1) {
				// Caso não encontre o cpf/orcid, significa que a pessoa não existe
				addMensagemErro(msgErro);
				
				e1.printStackTrace();
				return;
			}
		}

		if (!ValidatorUtil.isEmpty(p)) {
			PessoaHelper.preencherColecoesPessoa(p);
		}

		for (NomeAbnt n : componenteCadastroPessoas.getAbreviaturas())
			n.setNomeAbntPrincipal(n.getInPrincipal().equals('S'));

		if (componenteCadastroPessoas.getPessoaFisica().getPais() == null) {
			componenteCadastroPessoas.getPessoaFisica().setPais(new Pais());
		}

		if (componenteCadastroPessoas.getIdentificadorRegistrado().getPaisExpedidor() == null) {
			componenteCadastroPessoas.getIdentificadorRegistrado().setPaisExpedidor(new Pais());
		}

		componenteCadastroPessoas.atualizaAbreviatura();
		
		if(componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isCPF())
			componenteCadastroPessoas.setRenderizaPaisDocumento(true);
		else
			componenteCadastroPessoas.setRenderizaPaisDocumento(false);

	}
	
	public void atualizaComponenteCadastroPessoasEmail() {
		limparDados();
		mostraOrcid = true;
		exibirDtNascimento = true;
		if (!cadastroSemIdentificador && !exibirBuscaPorEmail &&!cadastroParticipanteExternoSemNumero) {
			try {
				init();
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		} else {
			componenteCadastroPessoas.setDisabledTipoIdentificador(true);
			componenteCadastroPessoas.setDisabledIdentificador(true);

			if (exibirBuscaPorEmail) {
				cadastroSemIdentificador = false;
				cadastroParticipanteExternoSemNumero = false;
				exibirBuscaPorEmail = true;
			}
           
			componenteCadastroPessoas.setRenderizalabelIdentificador(false);
			componenteCadastroPessoas.setRenderizalabelNumero(false);
			componenteCadastroPessoas.setRenderizaBuscaPorEmail(true);
			componenteCadastroPessoas.setRenderizalabelIdentificador(true);
			componenteCadastroPessoas.setRenderizalabelNumero(true);
			componenteCadastroPessoas.getTiposIdentificador().clear();
			componenteCadastroPessoas.setDisabledPaisExpedidor(true);
			TipoIdentificadorRegistrado tipoIdentificador = getGenericDao()
					.findByPrimaryKey(TipoIdentificadorRegistrado.class, TipoIdentificadorRegistrado.CPF);
			componenteCadastroPessoas.getTiposIdentificador().add(tipoIdentificador);

			componenteCadastroPessoas.setRenderizaEmail(true);
		}
	}

	public void atualizaComponenteCadastroPessoasOrcid() {
		limparDados();
		mostraOrcid = true;
		exibirDtNascimento = true;
		if (!cadastroSemIdentificador && !exibirBuscaPorEmail &&!cadastroParticipanteExternoSemNumero) {
			try {
				init();
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		} else {
			componenteCadastroPessoas.setDisabledTipoIdentificador(false);
			componenteCadastroPessoas.setDisabledIdentificador(false);
			if (cadastroSemIdentificador) {
				exibirBuscaPorEmail = false;
				cadastroParticipanteExternoSemNumero = false;
				cadastroSemIdentificador = true;
			}

			componenteCadastroPessoas.setRenderizalabelIdentificador(true);
			componenteCadastroPessoas.setRenderizalabelNumero(true);
			componenteCadastroPessoas.getTiposIdentificador().clear();
			componenteCadastroPessoas.setDisabledPaisExpedidor(true);
			

			TipoIdentificadorRegistrado tipoIdentificador = getGenericDao()
					.findByPrimaryKey(TipoIdentificadorRegistrado.class, TipoIdentificadorRegistrado.CPF);
			componenteCadastroPessoas.getTiposIdentificador().add(tipoIdentificador);

			if (cadastroSemIdentificador) {
				componenteCadastroPessoas.getIdentificadorRegistrado().setPaisExpedidor(new Pais());

				tipoIdentificador = getGenericDao().findByPrimaryKey(TipoIdentificadorRegistrado.class,
						TipoIdentificadorRegistrado.ORCID);

				if (tipoIdentificador != null) {
					componenteCadastroPessoas.getIdentificadorRegistrado()
							.setTipoIdentificadorRegistrado(tipoIdentificador);
				}

				componenteCadastroPessoas.getTiposIdentificador().clear();
				componenteCadastroPessoas.getTiposIdentificador().add(tipoIdentificador);

				componenteCadastroPessoas.setRenderizalabelIdentificador(true);
				componenteCadastroPessoas.setRenderizalabelNumero(true);
				componenteCadastroPessoas.setRenderizaDivIdentificadorRegistrado(true);
				componenteCadastroPessoas.setRenderizaPaisDocumento(false);
			} else {
				componenteCadastroPessoas.setRenderizaPaisDocumento(true);
				componenteCadastroPessoas.setRenderizaBuscaPorEmail(false);
			}

			componenteCadastroPessoas.setRenderizaBuscaPorEmail(false);
			componenteCadastroPessoas.setRenderizaEmail(true);
		}

	}
	
	public void atualizaComponenteCadastroPessoasSemCpfOrcid() {
		mostraOrcid = false;
		exibirDtNascimento = false;
		limparDados();
	
		if (!cadastroSemIdentificador && !exibirBuscaPorEmail &&!cadastroParticipanteExternoSemNumero) {
			try {
				init();
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		} else {
			if (cadastroParticipanteExternoSemNumero) {
				cadastroSemIdentificador = false;
				exibirBuscaPorEmail = false;
				cadastroParticipanteExternoSemNumero = true;
			}
			   
				componenteCadastroPessoas.setRenderizaBuscaPorEmail(false);
				componenteCadastroPessoas.setRenderizalabelIdentificador(false);
				componenteCadastroPessoas.setRenderizalabelNumero(false);
				componenteCadastroPessoas.setRenderizaAbreviatura(true);
				componenteCadastroPessoas.setRenderizaEmail(true);
				componenteCadastroPessoas.setRenderizaPaisDocumento(false);
				componenteCadastroPessoas.setRenderizaProdutividadePesquisa(false);
				componenteCadastroPessoas.setAlterarPessoa(false);
				componenteCadastroPessoas.setDisableDados(false);
						

		}

	}
	
	/**
	 * Método responsável pela limpeza dos dados
	 */
	public void limparDados(){
		
		disableDados = true;
		componenteCadastroPessoas.setPessoaFisica(new PessoaFisica());
		componenteCadastroPessoas.getPessoaFisica().setPais(new Pais(Pais.PAIS_BRASIL));
		componenteCadastroPessoas.getPessoaFisica().setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));
	
		componenteCadastroPessoas.setCorreioEletronico(new CorreioEletronico());
		componenteCadastroPessoas.setIdentificadorRegistrado(new IdentificadorRegistrado());
		componenteCadastroPessoas.setOrcid(new IdentificadorRegistrado());

		TipoIdentificadorRegistrado tir = new TipoIdentificadorRegistrado();
		tir.setId(TipoIdentificadorRegistrado.CPF);
		componenteCadastroPessoas.getIdentificadorRegistrado().setTipoIdentificadorRegistrado(tir);
		componenteCadastroPessoas.getIdentificadorRegistrado().setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));

	
		ArrayList<NomeAbnt> abreviaturas = new ArrayList<NomeAbnt>();
        componenteCadastroPessoas.setAbreviaturas(abreviaturas);
				
	}
	
	
		
	
	
	
	public void atualizarValoresPessoaPorEmail(AjaxBehaviorEvent e) throws DAOException {
		
		if (ValidatorUtil.isEmpty(componenteCadastroPessoas.getCorreioEletronico().getDsCorreioEletronico()))
			return;

		List<CorreioEletronico> emails = getDao(CorreioEletronicoDao.class)
				.findEmailByDescricao(componenteCadastroPessoas.getCorreioEletronico().getDsCorreioEletronico().trim());

		if (ValidatorUtil.isEmpty(emails)) {
			componenteCadastroPessoas.resetPessoa();
			addMensagemErro("Não foi possível encontrar o email na base de dados da Capes.");
		} else {
			correioEletronico = new CorreioEletronico();
			correioEletronico = emails.get(0);
			PessoaFisica p = (PessoaFisica) servicoPessoa.recuperarPessoaServico(emails.get(0).getPessoa().getId());
			
		componenteCadastroPessoas.setPessoaFisica(getGenericDao().findByPrimaryKey(PessoaFisica.class, p.getId()));
		componenteCadastroPessoas.setCorreioEletronico(getDao(CorreioEletronicoDao.class).findProjetadoByPessoa(p.getId()));
		componenteCadastroPessoas.setIdentificadorRegistrado(componenteCadastroPessoas.getPessoaFisica().getCPFouPassaporte());
		componenteCadastroPessoas.atualizarValoresPessoa(null);
		componenteCadastroPessoas.setAlterarPessoa(true);
		componenteCadastroPessoas.setTiposIdentificador(new ArrayList<TipoIdentificadorRegistrado>());
		componenteCadastroPessoas.getTiposIdentificador().add(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.CPF));
		componenteCadastroPessoas.getTiposIdentificador().add(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.PASSAPORTE));
		componenteCadastroPessoas.getTiposIdentificador().add(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.IDENTIFICADOR_CAPES));
		componenteCadastroPessoas.getTiposIdentificador().add(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.ORCID));
		componenteCadastroPessoas.getPessoaFisica().setEnderecosFisicos(getDao(EnderecoFisicoDao.class).findEnderecoFisicoByPessoa(p.getId()));
		
		for(TipoIdentificadorRegistrado t: componenteCadastroPessoas.getTiposIdentificador()) {
			if(t.getId() == TipoIdentificadorRegistrado.CPF)
				t.setDsTipoIdentificador("CPF");
			if(t.getId() == TipoIdentificadorRegistrado.PASSAPORTE)
				t.setDsTipoIdentificador("PASSAPORTE");
			if(t.getId() == TipoIdentificadorRegistrado.IDENTIFICADOR_CAPES)
				t.setDsTipoIdentificador("IDENTIFICADOR CAPES");
			if(t.getId() == TipoIdentificadorRegistrado.ORCID)
				t.setDsTipoIdentificador("ORCID");
		}
		
		if (ValidatorUtil.isNotEmpty(obj.getInstituicaoEnsinoOrigem())) {
			iesVinculo = CloneUtil.clone(obj.getInstituicaoEnsinoOrigem());
			vinculadoIes = true;
		}
		
		if(componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isIdentificadorCapes())
			exibirDtNascimento = true;
		}
		
	}

	public void atualizaInstituicaoOrigem() {
		if (vinculadoIes) {
			if (ValidatorUtil.isNotEmpty(obj.getInstituicaoEnsinoOrigem()))
				iesVinculo = CloneUtil.clone(obj.getInstituicaoEnsinoOrigem());
			else
				iesVinculo = new InstituicaoEnsino();
		} else {
			iesVinculo = null;
		}
	}
	
	public void adicionaParticipacao(AjaxBehaviorEvent e) {
		
		if (disabledTipoParticipacao) {
			addMensagemErroAjax("A adição/alteração de participações está desativada para evitar inconsistências.", e.getComponent().getClientId());
			return;
		}
		
		ListaMensagens erros = validador.validaTipoParticipacao(participacao);
		
		List<TipoParticipacaoParticipanteExterno> participacoes = new ArrayList<>(obj.getTiposParticipacao());
		
		if (posicaoParticipacao >= 0)
			participacoes.set(posicaoParticipacao, participacao);
		else
			participacoes.add(participacao);
		
		erros.addAll(validador.validaConcomitanciaTipoParticipacao(participacoes));
		if (!erros.isEmpty()) {
			addMensagensAjax(erros, e.getComponent().getClientId());
			return;
		} else {
			participacao.setTipoParticipacao(getGenericDao().findByPrimaryKey(participacao.getTipoParticipacao()));
			if (posicaoParticipacao >= 0) {
				obj.getTiposParticipacao().set(posicaoParticipacao, participacao);
			} else {
				obj.getTiposParticipacao().add(participacao);
			}
			cancelaParticipacao(null);
		}
	}
	
	public void alteraParticipacao(TipoParticipacaoParticipanteExterno participacao) {
		if (participacao == null)
			return;
		
		mostrarBtnLimpar = true;
		
		for (int i = 0 ; i < obj.getTiposParticipacao().size() ; i++) {
			TipoParticipacaoParticipanteExterno tpp = obj.getTiposParticipacao().get(i);
			if (tpp.getTipoParticipacao().equals(participacao.getTipoParticipacao())
					&& tpp.getDataInicio().equals(participacao.getDataInicio())
					&& (
							(tpp.getDataFim() != null && participacao.getDataFim() != null
								&& tpp.getDataFim().equals(participacao.getDataFim()))
							|| (tpp.getDataFim() == null && participacao.getDataFim() == null)
						)){
				this.participacao = CloneUtil.clone(tpp);
				posicaoParticipacao = i;
				break;
			}
		}
		
		if (posicaoParticipacao < 0 || this.participacao == null) {
			cancelaParticipacao(null);
			return;
		}
	}
	
	public void limpar() {		
		participacao = new TipoParticipacaoParticipanteExterno();
		participacao.setTipoParticipacao(new TipoParticipacao());
		mostrarBtnLimpar = false;
	}
	
	public void removeParticipacao(TipoParticipacaoParticipanteExterno participacao) {
		for (int i = 0 ; i < obj.getTiposParticipacao().size() ; i++) {
			TipoParticipacaoParticipanteExterno tpp = obj.getTiposParticipacao().get(i);
			if (tpp.getTipoParticipacao().equals(participacao.getTipoParticipacao())
					&& tpp.getDataInicio().equals(participacao.getDataInicio())
					&& ((tpp.getDataFim() != null && participacao.getDataFim() != null
								&& tpp.getDataFim().equals(participacao.getDataFim()))
							|| (tpp.getDataFim() == null && participacao.getDataFim() == null))){
				obj.getTiposParticipacao().remove(i);
				cancelaParticipacao(null);
				return;
			}
		}
	}
	
	public void cancelaParticipacao(AjaxBehaviorEvent e) {
		participacao = new TipoParticipacaoParticipanteExterno();
		participacao.setTipoParticipacao(new TipoParticipacao());
		posicaoParticipacao = -1;
	}
	
	
	@Override
	public String preAlterar() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	public Collection<SelectItem> getAllTiposParticipacao() throws Exception {
		List<SelectItem> lista = toSelectItens(getDao(TipoParticipacaoDao.class).findProjetadoAllAtivos(), "id", "nome");
		for (SelectItem item : lista) {
			if (item.getLabel().equals("PÓS-DOC"))
				lista.remove(item);
		}
		return lista;	
	}
	
	public ComponenteCadastroPessoaMBean getComponenteCadastroPessoas() {
		return componenteCadastroPessoas;
	}

	public void setComponenteCadastroPessoas(ComponenteCadastroPessoaMBean componenteCadastroPessoas) {
		this.componenteCadastroPessoas = componenteCadastroPessoas;
	}

	public boolean isCadastroSemIdentificador() {
		return cadastroSemIdentificador;
	}

	public void setCadastroSemIdentificador(boolean cadastroSemIdentificador) {
		this.cadastroSemIdentificador = cadastroSemIdentificador;
	}

	public boolean isVinculadoIes() {
		return vinculadoIes;
	}

	public void setVinculadoIes(boolean vinculadoIes) {
		this.vinculadoIes = vinculadoIes;
	}

	public InstituicaoEnsino getIesVinculo() {
		return iesVinculo;
	}

	public void setIesVinculo(InstituicaoEnsino iesVinculo) {
		this.iesVinculo = iesVinculo;
	}

	public TipoParticipacaoParticipanteExterno getParticipacao() {
		return participacao;
	}

	public void setParticipacao(TipoParticipacaoParticipanteExterno participacao) {
		this.participacao = participacao;
	}
	
	/**
	 * Retorna a descrição da operação do caso de uso: Cadastrar ou Listar/Alterar.
	 * 
	 * @return
	 */
	public String getDescricaoOperacao() {
		if (alterarPessoa)
			return "Alterar";
		else
			return "Cadastrar";
	}


	public String getAnoTitulo() {
		return anoTitulo;
	}

	public void setAnoTitulo(String anoTitulo) {
		this.anoTitulo = anoTitulo;
	}

	public boolean isDisabledTipoParticipacao() {
		return disabledTipoParticipacao;
	}

	public void setDisabledTipoParticipacao(boolean disabledTipoParticipacao) {
		this.disabledTipoParticipacao = disabledTipoParticipacao;
	}

	public boolean isRenderCadastroSemIdentificador() {
		return renderCadastroSemIdentificador;
	}

	public void setRenderCadastroSemIdentificador(boolean renderCadastroSemIdentificador) {
		this.renderCadastroSemIdentificador = renderCadastroSemIdentificador;
	}

	public ArvoreAreaConhecimento getArvoreAreaAvaliacao() {
		return arvoreAreaAvaliacao;
	}

	public boolean isMostrarBtnLimpar() {
		return mostrarBtnLimpar;
	}

	public void setMostrarBtnLimpar(boolean mostrarBtnLimpar) {
		this.mostrarBtnLimpar = mostrarBtnLimpar;
	}

	public boolean isExibirDtNascimento() {
		return exibirDtNascimento;
	}

	public void setExibirDtNascimento(boolean exibirDtNascimento) {
		this.exibirDtNascimento = exibirDtNascimento;
	}

	public boolean isExibirBuscaPorEmail() {
		return exibirBuscaPorEmail;
	}

	public void setExibirBuscaPorEmail(boolean exibirBuscaPorEmail) {
		this.exibirBuscaPorEmail = exibirBuscaPorEmail;
	}

	public boolean isCadastroParticipanteExternoSemNumero() {
		return cadastroParticipanteExternoSemNumero;
	}

	public void setCadastroParticipanteExternoSemNumero(boolean cadastroParticipanteExternoSemNumero) {
		this.cadastroParticipanteExternoSemNumero = cadastroParticipanteExternoSemNumero;
	}

	public boolean isExibeCheckBuscas() {
		return exibeCheckBuscas;
	}

	public void setExibeCheckBuscas(boolean exibeCheckBuscas) {
		this.exibeCheckBuscas = exibeCheckBuscas;
	}

	public ParticipanteProgramaIes getParticipante() {
		return participante;
	}

	public void setParticipante(ParticipanteProgramaIes participante) {
		this.participante = participante;
	}

	public CorreioEletronico getCorreioEletronico() {
		return correioEletronico;
	}

	public void setCorreioEletronico(CorreioEletronico correioEletronico) {
		this.correioEletronico = correioEletronico;
	}

	public TituloPessoaFisica getTituloPessoaFisica() {
		return tituloPessoaFisica;
	}

	public void setTituloPessoaFisica(TituloPessoaFisica tituloPessoaFisica) {
		this.tituloPessoaFisica = tituloPessoaFisica;
	}

	public boolean isMostraOrcid() {
		return mostraOrcid;
	}

	public void setMostraOrcid(boolean mostraOrcid) {
		this.mostraOrcid = mostraOrcid;
	}

	
	

}
