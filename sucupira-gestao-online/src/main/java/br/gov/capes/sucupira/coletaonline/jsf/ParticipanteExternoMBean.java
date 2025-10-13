package br.gov.capes.sucupira.coletaonline.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.commons.validator.routines.EmailValidator;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.ContentNotFoundException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.InstituicaoEnsinoDao;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dao.TituloPessoaFisicaDao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.saclegado.dao.SicaBolsaDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteTurmaDao;
import br.gov.capes.sucupira.coletaonline.dao.MembroProjetoDao;
import br.gov.capes.sucupira.coletaonline.dao.OrientacaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.TipoParticipacaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TipoParticipacaoParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteTurma;
import br.gov.capes.sucupira.coletaonline.dominio.MembroProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacaoParticipanteExterno;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorParticipanteExterno;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.SicaBolsaPessoa;
import br.gov.capes.sucupira.gestaoppg.jsf.ArvoreAreaConhecimento;
import br.gov.capes.sucupira.lattes.jsf.ImportacaoLattesMBean;

/**
 * 
 * Managedbean que controla o fluxo do participante externo
 * 
 * @author Jusabe Samuel
 *
 */
@Named
@SessionScoped
@Deprecated
public class ParticipanteExternoMBean extends AbstractCadastroPessoaMBean<ParticipanteProgramaIes> {

	private static final String CADASTRO = "/coleta_online/participanteExterno/formParticipanteExterno";
	private static final String LISTAGEM = "/coleta_online/participanteExterno/listaParticipanteExterno";
	public final static String FORM_VINCULO = "/coleta_online/participanteExterno/formVinculo";
	public final static String GERENCIAR_REFERENCIAS = "/coleta_online/participanteExterno/gerenciarReferencias";
	
	private static final String TRANSACAO = "coletaOnline.participanteExterno.gerenciar";
	
	/** Representa a titulaÃ§Ã£o de uma pessoa fÃ­sica */
	private TituloPessoaFisica tituloPessoaFisica;
	
	/** Representa a Ã¡rvore de Ã¡rea de conhecimento */
	@Inject
	private ArvoreAreaConhecimento arvore;
	
	/** Indica o ano atual */
	private int ano;
	
	/** Indica o programa de titulaÃ§Ã£o na InstituiÃ§Ã£o de Ensino */
	private boolean tituladoIesPrograma;
	
	/** Indica a exibiÃ§Ã£o de documentos */
	private boolean naoMostrarDocumentos;
	
	/** Indica o vÃ­nculo com uma IntituiÃ§Ã£o de Ensino */
	private boolean vinculadoIes;
	
	/** Indica o filtro de participante externo para a consulta */
	private boolean filtroParticipante;
	
	/** Indica o filtro de bolsa de produtividade para a consulta */
	private boolean filtroBolsaProdutividade;
	
	/** Indica o nome de participante externo */
	private String nomeParticipante, nomeParticipanteConsulta;
	
	/** Indica a bolsa de produtividade */
	private String bolsaProdutividade, bolsaProdutividadeConsulta;
	
	/**Boolean que indica se os dados da pessoa devem ser desativados*/
	private boolean disableDados;
	
	/** ColeÃ§Ã£o de participantes externos associados ao programa de InstituiÃ§Ã£o de Ensino */
	private Collection<ParticipanteProgramaIes> participantesPrograma;
	
	/** Indica a visualizaÃ§Ã£o da titulaÃ§Ã£o de pessoa fÃ­sica */
	private TituloPessoaFisica tituloPessoaFisicaVisualizado;

	/** Indica a visualizaÃ§Ã£o de correio eletrÃ´nico */
	private CorreioEletronico correioEletronicoVisualizado;
	
	/** Representa a seleÃ§Ã£o do tipo de um participante externo */
	private TipoParticipacaoParticipanteExterno tipoSelecionado;
	
	/** Representa uma lista de tipos de participante externo removidos */
	private List<TipoParticipacaoParticipanteExterno> tiposParticipacaoRemovidos;
	
	/** Representa uma lista de tipos de participaÃ§Ã£o para consulta */
	private List<TipoParticipacao> tiposParticiSelecConsulta;
	
	/** Representa um mapa dos tipos de participantes selecionados */
	private Map<String, Boolean> mapTiposSelecionados;
	
	/** Representa uma lista de tipos de participaÃ§Ã£o para a consulta */
	private List<TipoParticipacao> tiposConsulta;
	
	/** Representa uma lista de abreviaturas */
	private List<NomeAbnt> abreviaturas;
	
	/** Representa uma lista de abreviaturas removidas */
	private List<NomeAbnt> abreviaturasRemovidas;
	
	/** Projetos de pesquisa associados ao participante externo */
	private List<ProjetoPesquisa> projetosPesquisa;
	
	/** ProduÃ§Ãµes associadas ao participante externo */
	private List<Producao> producoes;
	
	/** Trabalhos de conclusÃ£o em que o paricipante possui associaÃ§Ã£o como membro de banca */
	private List<TrabalhoConclusao> trabalhosConclusao;
	
	/** OrientaÃ§Ãµes associadas ao participante externo */
	private List<Orientacao> orientacoes;
	
	/** Turmas associadas ao participante externo */
	private List<DocenteTurma> turmas;
	
	/** Representa um HashMap de turmas */
	private HashMap<Long, String> mapaTurmas;
	
	/** Indica a abreviatura do nome de um participante */
	private NomeAbnt abreviatura;
	
	/** HashMap que indica a quantidade de orientaÃ§Ã£o do nÃ­vel de programa */
	HashMap<Long, HashMap<Long, Integer>> qtOrientacaoNivelPrograma;
	
	/** Indica o ano visualizado */
	private int anoVisualizacao;
	
	/** Indica o ano da titulaÃ§Ã£o */
	private int anoTitulacao;
	
	/** Indica o cadastro pela produÃ§Ã£o */
	private boolean cadastroByProducao;
	
	/** Representa uma data de desvinculaÃ§Ã£o do participante externo */
	private Date dataDesvinculacao;
	
	/** Indica o as validaÃ§Ãµes de regra referentes a participantes externo */
	@EJB
	private ProcessadorParticipanteExterno processadorParticipanteExterno;
	
	/** VariÃ¡vel usada para o ano da pesquisa */
	private int anoReferencias;
	
	private Map<Long, List<Date>> datasMembro = new HashMap<Long, List<Date>>();
	
	/**
	 * Construtor padrÃ£o.
	 */
	public ParticipanteExternoMBean(){
		setRenderizaAbreviatura(true);
		setRenderizaEmail(true);
	}
	
	/**
	 * MÃ©todo para inicializaÃ§Ã£o das variÃ¡veis da classe
	 * 
	 * @throws DAOException 
	 * 
	 */
	private void reset() throws DAOException{
		Pais pais = new Pais();
		pais.setId(Pais.PAIS_BRASIL);
		
		tituloPessoaFisica = new TituloPessoaFisica();
		tituloPessoaFisica.inicializarObjs();
		tituloPessoaFisica.getInstituicaoEnsino().setPais(pais);
		
		vinculadoIes = false;
		
		obj = new ParticipanteProgramaIes();
		obj.setInstituicaoEnsinoOrigem(new InstituicaoEnsino());
		obj.setTiposParticipacao(new ArrayList<TipoParticipacaoParticipanteExterno>());
		
		anoTitulacao = 0;
		
		participantesPrograma = new ArrayList<ParticipanteProgramaIes>();
		tiposConsulta = new ArrayList<TipoParticipacao>();
		projetosPesquisa = new ArrayList<ProjetoPesquisa>();
		producoes = new ArrayList<Producao>();
		trabalhosConclusao = new ArrayList<TrabalhoConclusao>();
		turmas = new ArrayList<DocenteTurma>();
		
		disableDados = true;
		tituladoIesPrograma = false;
		arvore.reset();
		
		tipoSelecionado = new TipoParticipacaoParticipanteExterno();
		tiposParticipacaoRemovidos = new ArrayList<TipoParticipacaoParticipanteExterno>();
		
		limparAbreviaturas();
	}
	
	/**
	 * Limpa os dados referentes a listagem dos participantes externos
	 */
	private void resetDadosListagem(){
		ano = CalendarUtil.getAnoAtual();
		
		filtroParticipante = false;
		filtroBolsaProdutividade = false;
		
		nomeParticipante = "";
		nomeParticipanteConsulta = null;
		
		bolsaProdutividade = "";
		bolsaProdutividadeConsulta = null;
		
		popularTiposParticipacaoConsulta();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
	}
	
	/**
	 * MÃ©todo para limpeza do campo de abreviaturas do participante externo
	 */
	private void limparAbreviaturas() {
		abreviatura = new NomeAbnt();
		abreviaturas = new ArrayList<NomeAbnt>();
		abreviaturasRemovidas = new ArrayList<NomeAbnt>();
	}
	
	/**
	 * MÃ©todo que atualiza as informaÃ§Ãµes da instituiÃ§Ã£o da titulaÃ§Ã£o, caso o usuÃ¡rio 
	 * selecione que Ã© titulado na instituiÃ§Ã£o do programa
	 */
	public void atualizaTituladoIESPrograma(){
		checkTransacao(TRANSACAO);
		
		if(tituladoIesPrograma){
			tituloPessoaFisica.setInstituicaoEnsino(getProgramaIesAtual().getInstituicaoEnsino());
		}else{
			tituloPessoaFisica.setInstituicaoEnsino(new InstituicaoEnsino());
			
			Pais pais = new Pais();
			pais.setId(Pais.PAIS_BRASIL);
			tituloPessoaFisica.getInstituicaoEnsino().setPais(pais);
		}
	}
	
	/**
	 * MÃ©todo que realiza limpeza do campo de tÃ­tulo da InstituiÃ§Ã£o de Ensino referente ao
	 * Participante Externo
	 * 
	 * @param e
	 */
	public void limparIesTitulo(AjaxBehaviorEvent e){
		Pais paisIes = null;
		
		if( tituloPessoaFisica.getInstituicaoEnsino()!= null ){
			paisIes = tituloPessoaFisica.getInstituicaoEnsino().getPais();
		}
		
		tituloPessoaFisica.setInstituicaoEnsino(new InstituicaoEnsino());
		
		if(paisIes == null)
			tituloPessoaFisica.getInstituicaoEnsino().setPais(new Pais());
		else
			tituloPessoaFisica.getInstituicaoEnsino().setPais(paisIes);
		
	}
	
	/**
	 * MÃ©todo responsÃ¡vel pela limpeza de InstituiÃ§Ã£o de Ensino
	 * 
	 * @param e
	 */
	public void limparInstituicaoEnsino(AjaxBehaviorEvent e){			
		obj.setInstituicaoEnsinoOrigem(new InstituicaoEnsino());				
	}
	
	/**
	 * MÃ©todo responsÃ¡vel por atualizar o tÃ­tulo de InstituiÃ§Ã£o de Ensino
	 * 
	 * @param e
	 * @throws DAOException
	 */
	public void atualizarIesTitulo(AjaxBehaviorEvent e) throws DAOException{		
		tituloPessoaFisica.setInstituicaoEnsino(getDao(InstituicaoEnsinoDao.class).findByIdInstituicaoEnsino(tituloPessoaFisica.getInstituicaoEnsino().getId()));		
		if( ValidatorUtil.isEmpty(tituloPessoaFisica.getInstituicaoEnsino()) ) {
			tituloPessoaFisica.setInstituicaoEnsino(new InstituicaoEnsino());			
			Pais pais = new Pais();
			pais.setId(Pais.PAIS_BRASIL);
			tituloPessoaFisica.getInstituicaoEnsino().setPais(pais);
		}
		
	}
	
	/**
	 * MÃ©todo responsÃ¡vel por redirecionar para a pÃ¡gina de listagem referente ao participante
	 * externo
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String entrarListagemParticipanteExterno() throws DAOException{
		limparDados();
		
		resetDadosListagem();
		
		popularTiposParticipacaoConsulta();
		
		ano = CalendarUtil.getAnoAtual();
		
		realizarConsulta();
		
		return redirect(LISTAGEM);
	}

	/**
	 * ResponsÃ¡vel por popular os tipos de participaÃ§Ã£o para a consulta
	 */
	private void popularTiposParticipacaoConsulta() {
		tiposParticiSelecConsulta = getDao(TipoParticipacaoDao.class).findAllAtivos();

		for(TipoParticipacao tp : tiposParticiSelecConsulta){
			if(mapTiposSelecionados == null) {
				mapTiposSelecionados = new HashMap<String,Boolean>();
			}
			
			if( ! mapTiposSelecionados.containsKey(tp.getNome())) {
				mapTiposSelecionados.put(tp.getNome(), false);
			}	
		}
	}
	
	/**
	 * MÃ©todo responsÃ¡vel pela validaÃ§Ã£o dos campos da consulta
	 */
	public boolean validaCamposConsulta(){
		
		ListaMensagens lista = new ListaMensagens();
		
		if(filtroParticipante)
			ValidatorUtil.validateRequiredFiltroBusca(nomeParticipante, "Participante Externo", lista);
		if(filtroBolsaProdutividade)
			ValidatorUtil.validateRequiredFiltroBusca(bolsaProdutividade, "Bolsa de Produtividade e Pesquisa", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * MÃ©todo que realiza a consulta dos participantes externos
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws Exception 
	 */
	public String realizarConsulta() throws DAOException{

		if(!validaCamposConsulta())
			return null;
		
		setParametrosConsulta();
		
		getPaginacao().setPaginaAtual(1);
		carregarDadosListagem();
				
		if(isEmpty(participantesPrograma))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return LISTAGEM;
	}

	/**
	 * Seta as parametros da consulta(listagem)
	 */
	private void setParametrosConsulta() {
		nomeParticipanteConsulta = null;
		bolsaProdutividadeConsulta = null;
		tiposConsulta = new ArrayList<TipoParticipacao>();
		
		if(filtroParticipante)
			nomeParticipanteConsulta = nomeParticipante;
		if(filtroBolsaProdutividade)
			bolsaProdutividadeConsulta = bolsaProdutividade;
		
		if(tiposParticiSelecConsulta == null)
			tiposParticiSelecConsulta = new ArrayList<TipoParticipacao>();
		
		for(TipoParticipacao tp : tiposParticiSelecConsulta){
			if(tp.isMarcado())
				tiposConsulta.add(tp);
		}
	}
	
	/**
	 * MÃ©todo que carrega os dados da listagem na paginaÃ§Ã£o
	 * 
	 * @throws DAOException 
	 */
	@Override
	public void carregarDadosListagem() throws DAOException{	
		Long idIes = getIdIesCoordenacao();	
		participantesPrograma = getDao(ParticipanteExternoDao.class).findGeral(	nomeParticipanteConsulta, 
																				idIes, 
																				getProgramaAtual().getId(), 
																				tiposConsulta, 
																				ano,
																				bolsaProdutividadeConsulta,
																				getPaginacao());

	}
	
	
	/**
	 * MÃ©todo responsÃ¡vel por incializar os dados para cadastro
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String preCadastrar() throws DAOException{
		reset();
		limparDados();		
		naoMostrarDocumentos = false;
		cadastroByProducao = false;
		setAlterarPessoa(false);
		return CADASTRO;
	}
	
	
	/**
	 * MÃ©todo responsÃ¡vel por adicionar a abreviatura de nomes de participantes externos 
	 * 
	 * @param e
	 */
	public void adicionarAbreviatura(AjaxBehaviorEvent e){
		
		if(!validateAbreviatura(e))
			return;

		abreviatura.setNomeAbntPrincipal(abreviaturas.isEmpty());
		abreviaturas.add(abreviatura);
		
		abreviatura = new NomeAbnt();
	}
	
	/**
	 * MÃ©todo responsÃ¡vel por remover a abreviatura de nomes de participantes externos
	 * 
	 * @param e
	 */
	public void removerAbreviatura(AjaxBehaviorEvent e){
		String nomeAbreviatura = getParameter("nome_abreviatura");
		
		for(int i =0; i<abreviaturas.size(); i++){
			if(abreviaturas.get(i).getNmAbreviadoAbnt().toLowerCase().equals(nomeAbreviatura.toLowerCase())){
				abreviatura = abreviaturas.remove(i);
				break;
			}
		}
		
		if(ValidatorUtil.isEmpty(abreviaturasRemovidas))
			abreviaturasRemovidas = new ArrayList<NomeAbnt>();
		
		if(abreviatura.getId() != 0)
			abreviaturasRemovidas.add(abreviatura);
		
		abreviatura = new NomeAbnt();
	}
	
	/**
	 * ResponsÃ¡vel por validar os campos de abreviatura
	 * 
	 * @param e
	 * @return
	 */
	private boolean validateAbreviatura(AjaxBehaviorEvent e) {

		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(abreviatura.getNmAbreviadoAbnt(), "Abreviatura", lista);
		ValidatorUtil.validateMaxCaracteres(abreviatura.getNmAbreviadoAbnt(), 255, "Abreviatura", lista);
		
		if(lista.isEmpty()){
			
			abreviatura.setNmAbreviadoAbnt(abreviatura.getNmAbreviadoAbnt().trim());
			
			for(NomeAbnt n : abreviaturas){
				if(n.getNmAbreviadoAbnt().toLowerCase().equals(abreviatura.getNmAbreviadoAbnt().toLowerCase())){
					lista.addErro(MensagensArquitetura.CAMPO_JA_INFORMADO, "Abreviatura");
					break;
				}
			}
		}
		
		if(!lista.isEmpty()){
			addMensagensAjax(lista, e.getComponent().getClientId());
			return false;
		}
		
		return true;
	}
	
	@Override
	public void atualizarValoresPessoaCPF(AjaxBehaviorEvent e ) throws DAOException {
		
		super.atualizarValoresPessoaCPF(e);
		
		if(getPessoaFisica().getEmails() != null){
			getPessoaFisica().getEmails().iterator();
		}
		if(getPessoaFisica().getTelefones() != null){
			getPessoaFisica().getTelefones().iterator();
		}
		if(getPessoaFisica().getEnderecosFisicos() != null){
			getPessoaFisica().getEnderecosFisicos().iterator();
		}
		if(getPessoaFisica().getIdentificadoresRegistrados() != null){
			getPessoaFisica().getIdentificadoresRegistrados().isEmpty();
		}
		if(getPessoaFisica().getEnderecosURL() != null){
			getPessoaFisica().getEnderecosURL().isEmpty();
		}
		
		limparAbreviaturas();
		
		abreviaturas = getDao(NomeAbntDao.class).findAllByPessoaFisica(getPessoaFisica().getId());
		
		if(!ValidatorUtil.isEmpty(getPessoaFisica()))
			tituloPessoaFisica = getDao(TituloPessoaFisicaDao.class).findTituloMaisRecenteByPessoa(getPessoaFisica().getId());
		
		if(ValidatorUtil.isEmpty(tituloPessoaFisica)){
			tituloPessoaFisica = new TituloPessoaFisica();
			tituloPessoaFisica.inicializarObjs();
			tituloPessoaFisica.getInstituicaoEnsino().setPais(new Pais(Pais.PAIS_BRASIL));
		}else{
			
			anoTitulacao = CalendarUtil.getAno(tituloPessoaFisica.getDataFimTitulo());
			
			if(tituloPessoaFisica.getAreaConhecimento() != null){
				arvore.setAreaSelecionada(tituloPessoaFisica.getAreaConhecimento());
			}
		}
		
		/**
		 * MÃ©todo responsÃ¡vel por verificar se existe abreviatura
		 */
		boolean existeAbreviaturaPrincipal = false;
		for(NomeAbnt n : abreviaturas){
			if(!existeAbreviaturaPrincipal && n.getInPrincipal().equals('S')){
				n.setNomeAbntPrincipal(n.getInPrincipal().equals('S'));
				existeAbreviaturaPrincipal = true;
			}
			else{
				n.setNomeAbntPrincipal(false);
			}
		}
		
		if(getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isCPF()){			
			getIdentificadorRegistrado().setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));			
			disableDados = true;
			if(getIdentificadorRegistrado().getId() == 0 && getIdentificadorRegistrado().getNumeroIdentificadorRegistrado() != null && !getIdentificadorRegistrado().getNumeroIdentificadorRegistrado().isEmpty()){
				try {
					disableDados = servicoPessoa.carregarPessoaFisica(getIdentificadorRegistrado().getNumeroIdentificadorRegistrado(), getPessoaFisica(), getUsuarioLogado().getLogin());
					
					
				} catch (Exception e1) {
					addMensagemErroAjax("CPF inexistente na base da Receita Federal", e.getComponent().getClientId());
					e1.printStackTrace();
				}
			}
			
		}else{
			//getPessoaFisica().setPais(new Pais());
			disableDados = false;
		}
		
		if(ValidatorUtil.isEmpty(getPessoaFisica().getPaisExpedidor())) {
			
			if(!ValidatorUtil.isEmpty(getPessoaFisica().getPais())) {
				getPessoaFisica().setPaisExpedidor(CloneUtil.clone(getPessoaFisica().getPais()));
			} else {
				getPessoaFisica().setPais(new Pais(Pais.PAIS_BRASIL));
			}			
			
		}
		
		if(getIdentificadorRegistrado() != null && !isEmpty(getIdentificadorRegistrado().getNumeroIdentificadorRegistrado())){
			setSicaBolsaPessoa(new SicaBolsaPessoa());
			getSicaBolsaPessoa().inicializaDados();
			getSicaBolsaPessoa().setPessoa(getPessoaFisica());
			getSicaBolsaPessoa().setSicaBolsa(getDao(SicaBolsaDao.class).findByDocumento(getIdentificadorRegistrado().getNumeroIdentificadorRegistrado()));
		}
		
		if(getSicaBolsaPessoa() == null){
			setSicaBolsaPessoa(new SicaBolsaPessoa());
			getSicaBolsaPessoa().inicializaDados();
		}
		
		atualizaAbreviatura();
	}
	
	@Override
	public void atualizaAbreviatura(){
		if(abreviaturas.isEmpty()){
			if(ValidatorUtil.isEmpty(abreviatura))
				setAbreviatura(new NomeAbnt());
			
			if(!isEmpty(getPessoaFisica().getNmPessoa()))
				abreviatura.setNmAbreviadoAbnt(StringUtil.geraAbreviaturaNome(getPessoaFisica().getNmPessoa()));
		}else{
			abreviatura = new NomeAbnt();
			abreviatura.setNmAbreviadoAbnt("");
		}
	}
	
	/**
	 * MÃ©todo responsÃ¡vel por validar os campos de cadastro
	 * 
	 * @throws ParseException 
	 */
	public boolean validarCamposCadastro() throws ParseException {
		ListaMensagens lista = new ListaMensagens();
		
		
		if(!naoMostrarDocumentos && getPessoaFisica()!= null && 
				getPessoaFisica().getPais()!= null &&
						getIdentificadorRegistrado()!= null &&
								getIdentificadorRegistrado().getTipoIdentificadorRegistrado() != null) {
			
			if(	getPessoaFisica().getPais().getId() == Pais.PAIS_BRASIL &&
					!getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isCPF()) {
				lista.addErro("NÃ£o Ã© possÃ­vel cadastrar o participante com nacionalidade brasileira e tipo de documento passaporte.");
			}
			/*
			if(	getPessoaFisica().getPais().getId() != Pais.PAIS_BRASIL && getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isCPF()) {
				lista.addErro("NÃ£o Ã© possÃ­vel cadastrar o participante estrangeiro com tipo de documento CPF.");
			}
			*/
			
		}

		if(getIdentificadorRegistrado() == null)
			setIdentificadorRegistrado(new IdentificadorRegistrado());
		
		if(!naoMostrarDocumentos && isEmpty(getIdentificadorRegistrado().getTipoIdentificadorRegistrado()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Tipo de Documento");
		if(!naoMostrarDocumentos && isEmpty(getIdentificadorRegistrado().getNumeroIdentificadorRegistrado())){
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "NÃºmero do Documento");
		}else{
			if( !naoMostrarDocumentos && !isEmpty(getIdentificadorRegistrado().getTipoIdentificadorRegistrado())){
				if(getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId() == TipoIdentificadorRegistrado.CPF){
					ValidatorUtil.validateCPF(getIdentificadorRegistrado().getNumeroIdentificadorRegistrado(), lista);
				}
			}
		}
		
		if(getPessoaFisica() == null)
			setPessoaFisica(new PessoaFisica());
			
		if(isEmpty(getPessoaFisica().getNmPessoa()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Nome");
		if(isEmpty(getPessoaFisica().getDtNascimento()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Data de Nascimento");
		if(isEmpty(getPessoaFisica().getPais()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Nacionalidade");
		if(isEmpty(getPessoaFisica().getPaisExpedidor()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "PaÃ­s do Documento");
		if(isEmpty(getPessoaFisica().getTpGenero()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Sexo");
		
		if(abreviaturas.isEmpty())
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Abreviatura");
		else{
			boolean existePrincipal = false;
			for(NomeAbnt n: abreviaturas){
				if(n.isNomeAbntPrincipal()){
					existePrincipal = true;
					break;
				}
			}
			
			if(!existePrincipal)
				lista.addErro("Ã‰ necessÃ¡rio indicar uma abreviatura como principal.");
		}
		
		if(getPessoaFisica().getDtNascimento() != null){
			if(CalendarUtil.getIdade(getPessoaFisica().getDtNascimento()) < 18){
				lista.addErro("A data de nascimento deve ser no mÃ­nimo dezoito anos em relaÃ§Ã£o Ã  data atual.");
			}
		}
		
		if(getCorreioEletronico() == null)
			setCorreioEletronico(new CorreioEletronico());
		
		if(isEmpty(getCorreioEletronico().getDsCorreioEletronico()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "E-mail");
		else
			ValidatorUtil.validateEmail(getCorreioEletronico().getDsCorreioEletronico(), lista);
		
		if(obj.getTiposParticipacao() == null || obj.getTiposParticipacao().isEmpty())
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Tipo de ParticipaÃ§Ã£o");
		
		if(vinculadoIes)
			ValidatorUtil.validateRequired(obj.getInstituicaoEnsinoOrigem(), "InstituiÃ§Ã£o de Origem", lista);
		
		//Titulacao
		if(tituloPessoaFisica == null)
			tituloPessoaFisica = new TituloPessoaFisica();
		if(isEmpty(tituloPessoaFisica.getGrauAcademico()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "NÃ­vel");
		
		
		ValidatorUtil.validateRequired(anoTitulacao, "Ano da TitulaÃ§Ã£o", lista);

		if(anoTitulacao > CalendarUtil.getAnoAtual() && (!isEmpty(tituloPessoaFisica.getGrauAcademico()) && !tituloPessoaFisica.getGrauAcademico().isGraduacao()))
			lista.addErro("Ano da TitulaÃ§Ã£o: O ano inserido deve ser menor ou igual ao ano atual.");
		
		if((anoTitulacao+"").length() != 4)
			lista.addErro("Ano da TitulaÃ§Ã£o: Ano informado Ã© invalido.");
			
		if(getPessoaFisica()!=null && getPessoaFisica().getDtNascimento()!= null && anoTitulacao <= CalendarUtil.getAno(getPessoaFisica().getDtNascimento()))
			lista.addErro("Ano da TitulaÃ§Ã£o: A titulaÃ§Ã£o deve ser posterior Ã  data de nascimento.");
		
		AreaConhecimento area = arvore.getAreaSelecionada();
		
		if(area == null || area.toString().isEmpty() || area.getId() == 0) {
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Ã�rea de Conhecimento");
		} else {
			tituloPessoaFisica.setAreaConhecimento(area);
		}
		
		ValidatorUtil.validateRequired(tituloPessoaFisica.getInstituicaoEnsino(), "InstituiÃ§Ã£o", lista);
		
		if(!isEmpty(tituloPessoaFisica.getInstituicaoEnsino()))
			ValidatorUtil.validateRequired(tituloPessoaFisica.getInstituicaoEnsino().getPais(), "PaÃ­s da InstituiÃ§Ã£o", lista);
		
		if(getPessoaFisica()!= null && getPessoaFisica().getId() > 0){
			for(CorreioEletronico ce : getPessoaFisica().getEmails()) {
				if( ValidatorUtil.isNotEmpty(ce.getDsCorreioEletronico()) &&
						getCorreioEletronico() != null &&
						ValidatorUtil.isNotEmpty(getCorreioEletronico().getDsCorreioEletronico()) &&
						! EmailValidator.getInstance().isValid(ce.getDsCorreioEletronico()) && 
						! ce.getDsCorreioEletronico().equals(getCorreioEletronico().getDsCorreioEletronico())
				  ) {
					lista.addErro("EstÃ¡ associado a esta pessoa um endereÃ§o de email invÃ¡lido: " + ce.getDsCorreioEletronico()+". Entre em contato com a administraÃ§Ã£o do sistema.");
				}		
			}			
		}
		
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}

	/**
	 * MÃ©todo responsÃ¡vel por inicializar a alteraÃ§Ã£o
	 */
	public String preAlterar() throws Exception{
		checkTransacao(TRANSACAO);
		setAlterarPessoa(true);
		
		long idParticipante = getParameterLong("id_participante");

		if(isAlteracaoColeta()){
			entrarListagemParticipanteExterno();
			idParticipante = getIdObj();
			setAlteracaoColeta(false);
		}
		
		iniciarOperacao();
		
		obj = getGenericDao().findByPrimaryKey(ParticipanteProgramaIes.class, idParticipante);
		
		if(obj == null){
			addMensagemErro("O participante externo nÃ£o encontra-se mais na base de dados.");
			return cancelar();
		}
		
		resetTipoSelecionado();
		obj.setTiposParticipacao(getDao(TipoParticipacaoParticipanteExternoDao.class).findByParticipanteProgIes(obj.getId()));
		atualizarIndexTipoParticipacao();
		
		vinculadoIes = !isEmpty(obj.getInstituicaoEnsinoOrigem());
		
		//Isso aqui Ã© necessÃ¡rio pq as vezes a ies de origem Ã© a mesma do programa Ies
		//Ai o hibernate coloca no mesmo objeto.
		obj.setInstituicaoEnsinoOrigem(CloneUtil.clone(obj.getInstituicaoEnsinoOrigem()));
		
		if(isEmpty(obj.getInstituicaoEnsinoOrigem()))
			obj.setInstituicaoEnsinoOrigem(new InstituicaoEnsino());
		
		setPessoaFisica(getGenericDao().findByPrimaryKey(PessoaFisica.class, obj.getPessoa().getId()));
		
		//Retirando problema de lazy loading		
		getPessoaFisica().getEmails().iterator();
		getPessoaFisica().getIdentificadoresRegistrados().iterator();
		getPessoaFisica().getTelefones().iterator();
		getPessoaFisica().getEnderecosFisicos().iterator();
		getPessoaFisica().getEnderecosURL().iterator();
		
		
		setCorreioEletronico(getDao(CorreioEletronicoDao.class).findProjetadoByPessoa(obj.getPessoa().getId()));
		if(ValidatorUtil.isEmpty(getCorreioEletronico())){
			setCorreioEletronico(new CorreioEletronico());
			getCorreioEletronico().setPessoa(getPessoaFisica());
			getCorreioEletronico().setEmailPrincipal(true);
			getCorreioEletronico().setFinalidadeEndereco(new TipoFinalidadeEndereco(TipoFinalidadeEndereco.CONTATO));
		}
		
		setIdentificadorRegistrado(getPessoaFisica().getCPFouPassaporte());
		
		if( getPessoaFisica().getPaisExpedidor() == null || getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isCPF()) {
			getPessoaFisica().setPaisExpedidor(getGenericDao().findByPrimaryKey(Pais.class,Pais.PAIS_BRASIL));
		}
		
		if(getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isPassaporte()) {			
			setNaoMostrarDocumentos(true);
		} else {			
			setNaoMostrarDocumentos(false);
		}

		TituloPessoaFisica titulo = getDao(TituloPessoaFisicaDao.class).findTituloMaisRecenteByPessoa(obj.getPessoa().getId());
		
		anoTitulacao = 0;
		
		if(!isEmpty(titulo)){
			if(titulo.getDataFimTitulo() != null){
				SimpleDateFormat ano = new SimpleDateFormat("yyyy");  
				anoTitulacao = Integer.parseInt(ano.format(titulo.getDataFimTitulo()));  
			}
			
			tituloPessoaFisica = CloneUtil.clone(titulo);
		}else{
			
			tituloPessoaFisica = new TituloPessoaFisica();
			tituloPessoaFisica.inicializarObjs();
			tituloPessoaFisica.getInstituicaoEnsino().setPais(new Pais(Pais.PAIS_BRASIL));
			
		}
		
		arvore.reset();
		if(isEmpty(tituloPessoaFisica.getAreaConhecimento()))
			arvore.setAreaSelecionada(new AreaConhecimento());
		else
			arvore.setAreaSelecionada(tituloPessoaFisica.getAreaConhecimento());
		
		if(isEmpty(tituloPessoaFisica.getInstituicaoEnsino()))
			tituloPessoaFisica.setInstituicaoEnsino(new InstituicaoEnsino());
		
		if(isEmpty(tituloPessoaFisica.getInstituicaoEnsino().getPais()))
			tituloPessoaFisica.getInstituicaoEnsino().setPais(new Pais(Pais.PAIS_BRASIL));
		
		tituladoIesPrograma = (tituloPessoaFisica.getInstituicaoEnsino().getId() == getProgramaIesAtual().getInstituicaoEnsino().getId());
		
		tiposParticipacaoRemovidos = new ArrayList<TipoParticipacaoParticipanteExterno>();
		
		setSicaBolsaPessoa(new SicaBolsaPessoa());
		getSicaBolsaPessoa().setPessoa(obj.getPessoaFisica());
		getSicaBolsaPessoa().setSicaBolsa(getDao(SicaBolsaDao.class).findByDocumento(obj.getPessoa().getCPFouPassaporte().getNumeroIdentificadorRegistrado()));
		
		abreviaturas = getDao(NomeAbntDao.class).findAllByPessoaFisica(obj.getPessoa().getId());
		
		boolean existeAbreviaturaPrincipal = false;
		for(NomeAbnt n : abreviaturas){
			if(!existeAbreviaturaPrincipal && n.getInPrincipal().equals('S')){
				n.setNomeAbntPrincipal(n.getInPrincipal().equals('S'));
				existeAbreviaturaPrincipal = true;
			}
			else{
				n.setNomeAbntPrincipal(false);
			}
		}
		
		atualizaAbreviatura();
		
		return CADASTRO;
	}
	
	/**
	 * MÃ©todo responsÃ¡vel pela visualizaÃ§Ã£o dos dados referentes ao participante externo
	 * 
	 * @throws DAOException
	 */
	public void visualizar() throws DAOException{
		checkTransacao(TRANSACAO, "coletaOnline.consultaGeral.participanteExterno");
		
		long idParticipante = getParameterLong("id_participante");
		
		obj = getGenericDao().findByPrimaryKey(ParticipanteProgramaIes.class, idParticipante);
		
		if(isEmpty(obj)) {
			addMensagemAviso("VocÃª utilizou o botÃ£o voltar do navegador. Por favor, reinicie os procedimentos.");
			return;
		}
		
		obj.setTiposParticipacao(getDao(TipoParticipacaoParticipanteExternoDao.class).findProjetadoByParticipanteProgIes(obj.getId()));
		
		tituloPessoaFisicaVisualizado = getDao(TituloPessoaFisicaDao.class).findTituloMaisRecenteByPessoa(obj.getPessoa().getId());
		
		correioEletronicoVisualizado = getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(obj.getPessoa().getId());
		
		obj.setSicaBolsaPessoa(new SicaBolsaPessoa());
		obj.getSicaBolsaPessoa().setPessoa(obj.getPessoaFisica());
		obj.getSicaBolsaPessoa().setSicaBolsa(getDao(SicaBolsaDao.class).findByDocumento(obj.getPessoa().getCPFouPassaporte().getNumeroIdentificadorRegistrado()));
		
		abreviaturas = getDao(NomeAbntDao.class).findAllByPessoaFisica(obj.getPessoa().getId());
		
		boolean existeAbreviaturaPrincipal = false;
		for(NomeAbnt n : abreviaturas){
			if(!existeAbreviaturaPrincipal && n.getInPrincipal().equals('S')){
				n.setNomeAbntPrincipal(n.getInPrincipal().equals('S'));
				existeAbreviaturaPrincipal = true;
			}
			else{
				n.setNomeAbntPrincipal(false);
			}
		}
		
		anoVisualizacao = (ano>0 ? ano : CalendarUtil.getAnoAtual());
		
		projetosPesquisa = getDao(ProjetoPesquisaDao.class).findByCategoriaPrograma(anoVisualizacao, 0, 0, obj.getId(), 0,0);
		
		producoes = getDao(ProducaoDao.class).findQuantitativoProducaoByRelacionamento(0,	obj.getRelacionamentoPessoa().getId(), 
																						obj.getPrograma().getId(),
																						0);		
	
		trabalhosConclusao = getDao(TrabalhoConclusaoDao.class).findByMembroBanca(	obj.getRelacionamentoPessoa().getId(), 
																					obj.getPrograma().getId(),
																					0);
		
		
		qtOrientacaoNivelPrograma = getDao(OrientacaoDao.class).findOrientacoesParticipanteExternoAtivoByPrograma(	obj.getPrograma().getId(), 
																							true, 
																							obj.getPessoa().getId(), 
																							0, 
																							false);
		
	}
	
	/**
	 * Retorna a quantidade de orientaÃ§Ãµes de mestrado do participante externo
	 * 
	 * @return
	 */
	public int getQteOrientacoesMestradoAcademico(){
		
		long idPrograma = obj.getProgramaInstituicaoEnsino().getPrograma().getId();
		
		if(		qtOrientacaoNivelPrograma == null || 
				!qtOrientacaoNivelPrograma.containsKey(idPrograma) || 
				!qtOrientacaoNivelPrograma.get(idPrograma).containsKey(GrauAcademico.MESTRADO_ACADEMICO))
			return 0;
		
		return qtOrientacaoNivelPrograma.get(idPrograma).get(GrauAcademico.MESTRADO_ACADEMICO);
	}
	
	/**
	 * Retorna a quantidade de orientaÃ§Ãµes de mestrado profissional do participante externo
	 * 
	 * @return
	 */
	public int getQteOrientacoesMestradoProfissional(){
		
		long idPrograma = obj.getProgramaInstituicaoEnsino().getPrograma().getId();
		
		if(		qtOrientacaoNivelPrograma == null || 
				!qtOrientacaoNivelPrograma.containsKey(idPrograma) || 
				!qtOrientacaoNivelPrograma.get(idPrograma).containsKey(GrauAcademico.MESTRADO_PROFISSIONAL))
			return 0;
		
		return qtOrientacaoNivelPrograma.get(idPrograma).get(GrauAcademico.MESTRADO_PROFISSIONAL);
	}
	
	/**
	 * Retorna a quantidade de orientaÃ§Ãµes de doutorado do participante externo
	 * 
	 * @return
	 */
	public int getQteOrientacoesDoutorado(){
		
		long idPrograma = obj.getProgramaInstituicaoEnsino().getPrograma().getId();
		
		if(		qtOrientacaoNivelPrograma == null || 
				!qtOrientacaoNivelPrograma.containsKey(idPrograma) || 
				!qtOrientacaoNivelPrograma.get(idPrograma).containsKey(GrauAcademico.DOUTORADO))
			return 0;
		
		return qtOrientacaoNivelPrograma.get(idPrograma).get(GrauAcademico.DOUTORADO);
	}
	
	/**
	 * Retorna a quantidade de orientaÃ§Ãµes de doutorado profissional do participante externo
	 * 
	 * @return
	 */
	public int getQteOrientacoesDoutoradoProfissional(){
		
		long idPrograma = obj.getProgramaInstituicaoEnsino().getPrograma().getId();
		
		if(		qtOrientacaoNivelPrograma == null || 
				!qtOrientacaoNivelPrograma.containsKey(idPrograma) || 
				!qtOrientacaoNivelPrograma.get(idPrograma).containsKey(GrauAcademico.DOUTORADO_PROFISSIONAL))
			return 0;
		
		return qtOrientacaoNivelPrograma.get(idPrograma).get(GrauAcademico.DOUTORADO_PROFISSIONAL);
	}
	
	/**
	 * MÃ©todo responsÃ¡vel por remover um participante externo 
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public String removerParticipante() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO);
		
		long idParticipanteProgramaIes = getParameterLong("id_participante");			
		
		if(idParticipanteProgramaIes > 0){
			ParticipanteProgramaIes participanteProgIes = getGenericDao().findByPrimaryKey(ParticipanteProgramaIes.class, idParticipanteProgramaIes);
			if(participanteProgIes != null){
				processadorParticipanteExterno.removerParticipanteExterno(participanteProgIes, getProgramaAtual());
			}
		}
		
		addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Participante Externo");
		
		return realizarConsulta();
	}
	
	/**
	 * Valida a adiÃ§Ã£o de um tipo de participaÃ§Ã£o
	 * 
	 * @param e
	 * @return
	 */
	private boolean validateAddTipoParticipacao(AjaxBehaviorEvent e) {
		
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(tipoSelecionado.getTipoParticipacao(), "Tipo de ParticipaÃ§Ã£o", lista);
		ValidatorUtil.validateRequiredData(tipoSelecionado.getDataInicio(), "Data Inicial", lista);
		ValidatorUtil.validaDataMaiorDataAtual(tipoSelecionado.getDataInicio(), "Data Inicial", lista);
		
		if(tipoSelecionado.getDataInicio() != null && tipoSelecionado.getDataFim() != null)
			ValidatorUtil.validaOrdemTemporalDatas(tipoSelecionado.getDataInicio(), tipoSelecionado.getDataFim(), false, "PerÃ­odo de ParticipaÃ§Ã£o", lista);
		
		if(lista.isEmpty()){
			
			for(TipoParticipacaoParticipanteExterno tppe : obj.getTiposParticipacao()){
				
				if(tipoSelecionado.getTipoParticipacao().getId() == tppe.getTipoParticipacao().getId() && tppe.getIndex() != tipoSelecionado.getIndex()){
					
					Date dhFimSelecionado = tipoSelecionado.getDataFim() == null ? CalendarUtil.criarData(31, 12, CalendarUtil.getAnoAtual()) : tipoSelecionado.getDataFim();
					Date dhFimLista = tppe.getDataFim() == null ? CalendarUtil.criarData(31, 12, CalendarUtil.getAnoAtual()) : tppe.getDataFim();
					
					if(CalendarUtil.isConcomitante(tipoSelecionado.getDataInicio(), dhFimSelecionado, tppe.getDataInicio(), dhFimLista)){

						lista.addErro("NÃ£o pode haver perÃ­odo concomitante para um tipo de participaÃ§Ã£o jÃ¡ informado.");
						break;
					};
							
				}
			}
		}
		
		if(!lista.isEmpty())
			addMensagensAjax(lista, e.getComponent().getClientId());
		
		return lista.isEmpty();
	}
	
	/**
	 * ResponsÃ¡vel por adicionar um tipo de participaÃ§Ã£o ao participante
	 * 
	 * @param e
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public void adicionarTipoParticipacao(AjaxBehaviorEvent e) throws DAOException, ConfiguracaoAmbienteException{
		
		if(!validateAddTipoParticipacao(e))
			return;
		
		tipoSelecionado.setTipoParticipacao(getDao(TipoParticipacaoDao.class).findById(tipoSelecionado.getTipoParticipacao().getId()));
		
		if(tipoSelecionado.getIndex() == -1)
			obj.getTiposParticipacao().add(0, tipoSelecionado);
		else{
			obj.getTiposParticipacao().remove(tipoSelecionado.getIndex());
			obj.getTiposParticipacao().add(tipoSelecionado.getIndex(), tipoSelecionado);
		}
			
		resetTipoSelecionado();
		atualizarIndexTipoParticipacao();
	}

	/**
	 * ResponsÃ¡vel por carregar os dados do tipo da participaÃ§Ã£o para alteraÃ§Ã£o
	 * 
	 * @param index
	 */
	public void preAlterarTipoParticipacao(int index){		
		if( obj.getTiposParticipacao().get(index) == null) {
			tipoSelecionado = new TipoParticipacaoParticipanteExterno();
		} else {
			tipoSelecionado = CloneUtil.clone(obj.getTiposParticipacao().get(index));
			tipoSelecionado.setTipoParticipacao(CloneUtil.clone(tipoSelecionado.getTipoParticipacao()));
		}		
	}
	
	/**
	 * ResponsÃ¡vel por remover um tipo de participaÃ§Ã£o do participante
	 */
	public void removerTipoParticipacao(int index){
		
		TipoParticipacaoParticipanteExterno tpp = obj.getTiposParticipacao().remove(index);
		
		if(tpp.getId() > 0 && !tiposParticipacaoRemovidos.contains(tpp))
			tiposParticipacaoRemovidos.add(tpp);
		
		atualizarIndexTipoParticipacao();
		resetTipoSelecionado();
	}
	
	/**
	 * Atualiza o index da coleÃ§Ã£o dos tipos de participaÃ§Ã£o
	 */
	public void atualizarIndexTipoParticipacao(){
		if(obj.getTiposParticipacao() != null){
			
			int index = 0;
			for(TipoParticipacaoParticipanteExterno tpp : obj.getTiposParticipacao())
				tpp.setIndex(index++);
		}
	}
	
	/**
	 * Limpa os dados do tipo de participaÃ§Ã£o selecionado
	 */
	public void resetTipoSelecionado(){
		tipoSelecionado = new TipoParticipacaoParticipanteExterno();
	}
	
	public List<SelectItem> autocompleteIes(String codigoSiglaNome) throws Exception{
		Long idPais = null;
		
		if(tituloPessoaFisica!= null && 
				tituloPessoaFisica.getInstituicaoEnsino() != null && 
				tituloPessoaFisica.getInstituicaoEnsino().getPais() != null) {
			idPais = tituloPessoaFisica.getInstituicaoEnsino().getPais().getId();
		}
		
		return toSelectItens(getDao(InstituicaoEnsinoDao.class).findByCodigoSiglaNomePais(codigoSiglaNome.trim(),idPais), "id", "codigoNome");
	}
	
	/**
	 * ResponsÃ¡vel por cadastrar ou alterar um participante externo
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException
	 * @throws ParseException
	 */
	public String cadastrar() throws DAOException, NegocioException, ParseException{
		checkTransacao(TRANSACAO);
		
		if(!validarCamposCadastro())
			return null;
		
		DateFormat f = new SimpleDateFormat("dd/MM/yyyy");
		Date dataFimTitulo = f.parse("31/12/" + anoTitulacao);
		tituloPessoaFisica.setDataFimTitulo(dataFimTitulo);
		
		if(obj.getId() == 0)
			obj.setProgramaInstituicaoEnsino(getProgramaIesAtual());			
		
		tituloPessoaFisica.setInstituicaoEnsino(getGenericDao().findByPrimaryKey(tituloPessoaFisica.getInstituicaoEnsino()));
	
		boolean alteracaoAux = isAlterar();
		
		if(!vinculadoIes)
			obj.setInstituicaoEnsinoOrigem(null);
		
		if(naoMostrarDocumentos && !isAlterar()) {
			getPessoaFisica().setPaisExpedidor(getPessoaFisica().getPais());
			setIdentificadorRegistrado(null);
		}
		
		if( ! ValidatorUtil.isEmpty(getPessoaFisica().getPais())) {
			getPessoaFisica().setNacionalidade(getPessoaFisica().getPais());
		}
		
		processadorParticipanteExterno.cadastrarParticipanteExterno(getTituloPessoaFisica(), 
																	getPessoaFisica(), 
																	getIdentificadorRegistrado(), 
																	obj,
																	getCorreioEletronico(),
																	abreviaturas,
																	abreviaturasRemovidas,
																	tiposParticipacaoRemovidos);
		
		addMensagemInformacao(alteracaoAux ? MensagensArquitetura.ALTERADO_COM_SUCESSO : MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Participante Externo");
		
		/** Usado quando o cadastro do partipante Ã© feito a partir da importaÃ§Ã£o do curriculo lattes */
		if(cadastroByProducao)
			return associarAutor();
			
		finalizarOperacao();
		
		return realizarConsulta();
	}
	
	public String associarAutor() throws NumberFormatException, DAOException, ConfiguracaoAmbienteException{
		/** Usado quando o cadastro do partipante Ã© feito a partir da importaÃ§Ã£o do curriculo lattes */
		if(cadastroByProducao){
			cadastroByProducao = false;
			
			getMBean(ImportacaoLattesMBean.class).setInfoAutorByParticipanteExterno(getPessoaFisica(), obj.getRelacionamentoPessoa(), true, false);
			
			if(ValidatorUtil.isEmpty(getPessoaFisica())){
				addMensagemErro("Ocorreu um erro ao salvar dados do participante externo, por favor reinicie os procedimentos.");
				return getModuloObjAtual().getPagina();
			}
			
			return getMBean(ImportacaoLattesMBean.class).associarAutor(obj.getRelacionamentoPessoa(), getProgramaAtual().getId(), true);
		}
		
		return redirect(ImportacaoLattesMBean.FORM_IMPORTAR_PRODUCAO);
	}
	
	public boolean isMostrarTodosPaisesNacionalidade(){
		return !naoMostrarDocumentos;
	}
	
	public boolean isDesabilitarAlteracaoDadosOutrasIes(ParticipanteProgramaIes partProgIes) throws DAOException {		
		return  getProgramaIesAtual()!=null && getProgramaIesAtual().getPrincipal() !=null && 
				!getProgramaIesAtual().getPrincipal() && getProgramaIesAtual().getId() != partProgIes.getProgramaInstituicaoEnsino().getId() &&
				!isPermiteCoordLocalAlterarParticipantesOutrasIes();   		
	}
	
	
	/**
	 * Retorna para o caso de uso de importaÃ§Ã£o do curriculo lattes
	 * 
	 * @return
	 */
	public String cancelarByProducaoLattes(){
		cadastroByProducao = false;
		return redirect(ImportacaoLattesMBean.FORM_IMPORTAR_PRODUCAO);
	}
	
	/**
	 * Verifica se o programa Ã© em rede
	 * 
	 * @return
	 */
	public boolean isProgramaRede(){
		return getDao(ProgramaInstituicaoEnsinoDao.class).findProjetadoByPrograma(getProgramaAtual().getId(),null, null).size() > 1;
	}
	
	/**
	 * Carrega os dados do vinculo para desvinculaÃ§Ã£o do participante externo
	 * 
	 * @param idRelPessoa
	 * @throws DAOException 
	 * @throws ContentNotFoundException 
	 */
	public String preDesvincular() throws DAOException, ContentNotFoundException{
		checkTransacao(TRANSACAO);
		
		dataDesvinculacao = null;
		
		long idParticipante = getParameterLong("id_participante");
		
		getGenericDao().checkExitencia(ParticipanteProgramaIes.class, idParticipante);
		
		obj = getGenericDao().findByPrimaryKey(ParticipanteProgramaIes.class, idParticipante);
		
		obj.setTiposParticipacao(getDao(TipoParticipacaoParticipanteExternoDao.class).findProjetadoByParticipanteProgIes(idParticipante));
		
		obj.getRelacionamentoPessoa().setRelacionamentosOcorrencia(null);
		
		return FORM_VINCULO;
	}
	
	/**
	 * MÃ©todo responsÃ¡vel por desvincular o docente
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public String desvincular() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO);
		
		if(!validateDesvincular())
			return null;
		
		processadorParticipanteExterno.atualizarVinculo(obj, dataDesvinculacao);
		
		addMensagemInformacao("O participante externo foi desvinculado com sucesso.");
		
		return realizarConsulta();
	}
	
	/**
	 * Valida os dados da desvinculaÃ§Ã£o
	 * @return
	 */
	private boolean validateDesvincular(){
		ListaMensagens lista = new ListaMensagens();
		
		if(ValidatorUtil.validateRequiredData(dataDesvinculacao, "Fim de VÃ­nculo", lista)){
			ValidatorUtil.validaDataMaiorDataAtual(dataDesvinculacao, "Fim de VÃ­nculo", lista);
			
			if(ValidatorUtil.isEmpty(obj.getTiposParticipacao())){
				lista.addErro("Ã‰ preciso que haja pelo menos um tipo de participaÃ§Ã£o associado ao participante externo.");
			}else{
				
				for(TipoParticipacaoParticipanteExterno tpp : obj.getTiposParticipacao()){
					if(CalendarUtil.descartarHoras(tpp.getDataInicio()).after(dataDesvinculacao)){
						lista.addErro("Favor informar uma data de fim de vÃ­nculo que seja maior ou igual a todas as datas de inÃ­cio de tipo de participaÃ§Ã£o.");
						break;
					}
				}
				
			}
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * MÃ©todo responsÃ¡vel por desvincular o participante externo
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws NegocioException 
	 * @throws ContentNotFoundException 
	 */
	public String vincular() throws DAOException, NegocioException, ContentNotFoundException{
		checkTransacao(TRANSACAO);
		
		preDesvincular();
		
		processadorParticipanteExterno.atualizarVinculo(obj, null);
		
		addMensagemInformacao("O participante externo foi vinculado com sucesso.");
		
		return realizarConsulta();
	}
	
	/**
	 * ResponsÃ¡vel por inicializar a gerÃªncia de referÃªncias
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public String preGerenciarReferencias() throws DAOException, ConfiguracaoAmbienteException{
		long idParticipante = getParameterLong("id_participante");			
		
		obj = getGenericDao().findByPrimaryKey(ParticipanteProgramaIes.class, idParticipante);
		obj.getPessoa().setCorreioEletronico(getDao(CorreioEletronicoDao.class).findProjetadoByPessoa(obj.getPessoa().getId()));
		
		obj.setTiposParticipacao(getDao(TipoParticipacaoParticipanteExternoDao.class).findProjetadoByParticipanteProgIes(idParticipante));
		
		anoReferencias = getAnoAtual();
		
		datasMembro = new HashMap<Long, List<Date>>();
		
		atualizarReferencias();		
		
		return GERENCIAR_REFERENCIAS;
	}
	
	/**
	 * MÃ©todo responsÃ¡vel pela atualizaÃ§Ã£o de referÃªncias
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public String atualizarReferencias() throws DAOException, ConfiguracaoAmbienteException{
		
		if( ValidatorUtil.isEmpty(obj) ||  ValidatorUtil.isEmpty(obj.getRelacionamentoPessoa())
				|| ValidatorUtil.isEmpty(obj.getProgramaInstituicaoEnsino())
				|| ValidatorUtil.isEmpty(obj.getProgramaInstituicaoEnsino().getPrograma())
				) {
			addMensagemErro("Esta operaÃ§Ã£o jÃ¡ havia sido processada, por favor, reinicie os procedimentos.");
			return getModuloObjAtual().getPagina();
		}
		
		projetosPesquisa = getDao(ProjetoPesquisaDao.class).findByCategoriaPrograma(anoReferencias, 0, 0, obj.getId(), 0,0);
		
		List<MembroProjeto> vinculos = getDao(MembroProjetoDao.class).findByCategoriaPrograma(0, 0, obj.getId(), 0, 0);

		carregaDatasMembro(vinculos);
		
		trabalhosConclusao = getDao(TrabalhoConclusaoDao.class).findByMembroBanca(	obj.getRelacionamentoPessoa().getId(), 
																					obj.getProgramaInstituicaoEnsino().getPrograma().getId(),
																					anoReferencias);
		
		producoes = getDao(ProducaoDao.class).findQuantitativoProducaoByRelacionamento(0,	obj.getRelacionamentoPessoa().getId(), 
																						obj.getProgramaInstituicaoEnsino().getPrograma().getId(),
																						anoReferencias);
		
		
		orientacoes = getDao(OrientacaoDao.class).findByProgramaPessoaTipoRelacionamentoAno(obj.getProgramaInstituicaoEnsino().getPrograma().getId(),
																				obj.getPessoa().getId(),
																				TipoRelacionamentoPessoa.TIPO_PARTICIPANTE_EXTERNO,
																				anoReferencias);
		
		turmas = getDao(DocenteTurmaDao.class).findDocenteTurmaProjetadoByDocente(0, obj.getRelacionamentoPessoa().getId(), 
																					obj.getPrograma().getId(),
																					anoReferencias);
		
		// Se tiver turmas, verificar quais sao os seus cursos e entao o nivel de ensino da turma
		if (!ValidatorUtil.isEmpty(turmas)){
			HashSet<Long> idsTurma = new HashSet<Long>();
			for (DocenteTurma dt : turmas){
				idsTurma.add(dt.getTurma().getId());
			}
			mapaTurmas = getDao(DocenteTurmaDao.class).findGrauAcademicoTurma(idsTurma);
		}
		
		return null;
	}

	private void carregaDatasMembro(List<MembroProjeto> vinculos) {
		List<Date> periodo = null;
		for (MembroProjeto membroProjeto : vinculos) {
			periodo = new ArrayList<Date>();
			periodo.add(membroProjeto.getDataInicio());
			periodo.add(membroProjeto.getDataFim());
			datasMembro.put(membroProjeto.getProjeto().getId(), periodo);
		}
	}
	
	public Date getMembroDataInicio(Long idProjetoPesquisa) {
		if(!datasMembro.isEmpty())
			return datasMembro.get(idProjetoPesquisa).get(0);
		else
			return null;
	}
	
	public Date getMembroDataFim(Long idProjetoPesquisa) {
		if(!datasMembro.isEmpty())
			return datasMembro.get(idProjetoPesquisa).get(1);
		else
			return null;
	}
	
	/**
	 * MÃ©todo responsÃ¡vel por realizar a mudanÃ§a do tipo de pessoa
	 * 
	 * @param e
	 * @throws DAOException
	 */
	public void mudarTipoPessoa(AjaxBehaviorEvent e) throws DAOException{
		
		setPessoaFisica(new PessoaFisica());
		getPessoaFisica().setPais(new Pais());
		getPessoaFisica().setPaisExpedidor(new Pais());
		
		setSicaBolsaPessoa(new SicaBolsaPessoa());
		getSicaBolsaPessoa().inicializaDados();
		
		setCorreioEletronico(new CorreioEletronico());
		tituloPessoaFisica = new TituloPessoaFisica();
		tituloPessoaFisica.inicializarObjs();
		tituloPessoaFisica.getInstituicaoEnsino().setPais(new Pais());
		
		limparAbreviaturas();
		
		if(naoMostrarDocumentos){
			
			setIdentificadorRegistrado(null);
			getPessoaFisica().setPaisExpedidor(getPessoaFisica().getPais());
		}else{
			
			getPessoaFisica().setPais(new Pais(Pais.PAIS_BRASIL));
			getPessoaFisica().setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));
			tituloPessoaFisica.getInstituicaoEnsino().setPais(new Pais(Pais.PAIS_BRASIL));

			setIdentificadorRegistrado(new IdentificadorRegistrado());
			getIdentificadorRegistrado().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.CPF));
		}
	}
	
	/**
	 * ResponsÃ¡vel por voltar para a pÃ¡gina de listagem
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String voltarListagem() throws DAOException{
		finalizarOperacao();
		return redirect(realizarConsulta());
	}

	public Collection<SelectItem> getAllTiposParticipacao() throws Exception {
		List<SelectItem> lista = toSelectItens(getDao(TipoParticipacaoDao.class).findProjetadoAllAtivos(), "id", "nome");
		for (SelectItem item : lista) {
			if (item.getLabel().equals("PÓS-DOC"))
				lista.remove(item);
		}
		return lista;
	}
	
	public TituloPessoaFisica getTituloPessoaFisica() {
		return tituloPessoaFisica;
	}

	public void setTituloPessoaFisica(TituloPessoaFisica tituloPessoaFisica) {
		this.tituloPessoaFisica = tituloPessoaFisica;
	}

	public boolean isTituladoIesPrograma() {
		return tituladoIesPrograma;
	}

	public void setTituladoIesPrograma(boolean tituladoIesPrograma) {
		this.tituladoIesPrograma = tituladoIesPrograma;
	}

	public ProcessadorParticipanteExterno getProcessadorParticipanteExterno() {
		return processadorParticipanteExterno;
	}

	public void setProcessadorParticipanteExterno(
			ProcessadorParticipanteExterno processadorParticipanteExterno) {
		this.processadorParticipanteExterno = processadorParticipanteExterno;
	}

	public Collection<ParticipanteProgramaIes> getParticipantesPrograma() {
		return participantesPrograma;
	}

	public void setParticipantesPrograma(Collection<ParticipanteProgramaIes> participantesPrograma) {
		this.participantesPrograma = participantesPrograma;
	}

	public String getNomeParticipante() {
		return nomeParticipante;
	}

	public void setNomeParticipante(String nomeParticipante) {
		this.nomeParticipante = nomeParticipante;
	}

	public boolean isFiltroParticipante() {
		return filtroParticipante;
	}

	public void setFiltroParticipante(boolean filtroParticipante) {
		this.filtroParticipante = filtroParticipante;
	}

	public TituloPessoaFisica getTituloPessoaFisicaVisualizado() {
		return tituloPessoaFisicaVisualizado;
	}

	public void setTituloPessoaFisicaVisualizado(
			TituloPessoaFisica tituloPessoaFisicaVisualizado) {
		this.tituloPessoaFisicaVisualizado = tituloPessoaFisicaVisualizado;
	}

	public CorreioEletronico getCorreioEletronicoVisualizado() {
		return correioEletronicoVisualizado;
	}

	public void setCorreioEletronicoVisualizado(
			CorreioEletronico correioEletronicoVisualizado) {
		this.correioEletronicoVisualizado = correioEletronicoVisualizado;
	}

	public List<TipoParticipacaoParticipanteExterno> getTiposParticipacaoRemovidos() {
		return tiposParticipacaoRemovidos;
	}

	public void setTiposParticipacaoRemovidos(
			List<TipoParticipacaoParticipanteExterno> tiposParticipacaoRemovidos) {
		this.tiposParticipacaoRemovidos = tiposParticipacaoRemovidos;
	}

	public List<TipoParticipacao> getTiposParticiSelecConsulta() {
		if(isEmpty(tiposParticiSelecConsulta))
			popularTiposParticipacaoConsulta();
		
		return tiposParticiSelecConsulta;
	}

	public void setTiposParticiSelecConsulta(
			List<TipoParticipacao> tiposParticiSelecConsulta) {
		this.tiposParticiSelecConsulta = tiposParticiSelecConsulta;
	}

	public Map<String, Boolean> getMapTiposSelecionados() {
		return mapTiposSelecionados;
	}

	public void setMapTiposSelecionados(Map<String, Boolean> mapTiposSelecionados) {
		this.mapTiposSelecionados = mapTiposSelecionados;
	}

	public List<NomeAbnt> getAbreviaturas() {
		return abreviaturas;
	}

	public void setAbreviaturas(List<NomeAbnt> abreviaturas) {
		this.abreviaturas = abreviaturas;
	}

	public List<NomeAbnt> getAbreviaturasRemovidas() {
		return abreviaturasRemovidas;
	}

	public void setAbreviaturasRemovidas(List<NomeAbnt> abreviaturasRemovidas) {
		this.abreviaturasRemovidas = abreviaturasRemovidas;
	}

	public NomeAbnt getAbreviatura() {
		return abreviatura;
	}

	public void setAbreviatura(NomeAbnt abreviatura) {
		this.abreviatura = abreviatura;
	}

	public void setProjetosPesquisa(List<ProjetoPesquisa> projetosPesquisa) {
		this.projetosPesquisa = projetosPesquisa;
	}

	public List<ProjetoPesquisa> getProjetosPesquisa() {
		return projetosPesquisa;
	}

	public List<Producao> getProducoes() {
		return producoes;
	}

	public void setProducoes(List<Producao> producoes) {
		this.producoes = producoes;
	}

	public List<TrabalhoConclusao> getTrabalhosConclusao() {
		return trabalhosConclusao;
	}

	public void setTrabalhosConclusao(List<TrabalhoConclusao> trabalhosConclusao) {
		this.trabalhosConclusao = trabalhosConclusao;
	}

	public boolean isCadastroByProducao() {
		return cadastroByProducao;
	}

	public void setCadastroByProducao(boolean cadastroByProducao) {
		this.cadastroByProducao = cadastroByProducao;
	}

	public boolean isDisableDados() {
		return disableDados;
	}

	public void setDisableDados(boolean disableDados) {
		this.disableDados = disableDados;
	}

	public int getAno() {
		return ano;
	}

	public void setAno(int ano) {
		this.ano = ano;
	}

	public HashMap<Long, HashMap<Long, Integer>> getQtOrientacaoNivelPrograma() {
		return qtOrientacaoNivelPrograma;
	}

	public void setQtOrientacaoNivelPrograma(
			HashMap<Long, HashMap<Long, Integer>> qtOrientacaoNivelPrograma) {
		this.qtOrientacaoNivelPrograma = qtOrientacaoNivelPrograma;
	}

	public int getAnoVisualizacao() {
		return anoVisualizacao;
	}

	public void setAnoVisualizacao(int anoVisualizacao) {
		this.anoVisualizacao = anoVisualizacao;
	}

	public boolean isVinculadoIes() {
		return vinculadoIes;
	}

	public void setVinculadoIes(boolean vinculadoIes) {
		this.vinculadoIes = vinculadoIes;
	}

	public int getAnoReferencias() {
		return anoReferencias;
	}

	public void setAnoReferencias(int anoReferencias) {
		this.anoReferencias = anoReferencias;
	}

	public List<Orientacao> getOrientacoes() {
		return orientacoes;
	}

	public void setOrientacoes(List<Orientacao> orientacoes) {
		this.orientacoes = orientacoes;
	}

	public List<DocenteTurma> getTurmas() {
		return turmas;
	}

	public void setTurmas(List<DocenteTurma> turmas) {
		this.turmas = turmas;
	}

	public HashMap<Long, String> getMapaTurmas() {
		return mapaTurmas;
	}

	public void setMapaTurmas(HashMap<Long, String> mapaTurmas) {
		this.mapaTurmas = mapaTurmas;
	}

	public int getAnoTitulacao() {
		return anoTitulacao;
	}

	public void setAnoTitulacao(int anoTitulacao) {
		this.anoTitulacao = anoTitulacao;
	}

	public TipoParticipacaoParticipanteExterno getTipoSelecionado() {
		return tipoSelecionado;
	}

	public void setTipoSelecionado(
			TipoParticipacaoParticipanteExterno tipoSelecionado) {
		this.tipoSelecionado = tipoSelecionado;
	}

	public boolean isNaoMostrarDocumentos() {
		return naoMostrarDocumentos;
	}

	public void setNaoMostrarDocumentos(boolean estrangeiro) {
		this.naoMostrarDocumentos = estrangeiro;
	}

	public Date getDataDesvinculacao() {
		return dataDesvinculacao;
	}

	public void setDataDesvinculacao(Date dataDesvinculacao) {
		this.dataDesvinculacao = dataDesvinculacao;
	}

	public boolean isFiltroBolsaProdutividade() {
		return filtroBolsaProdutividade;
	}

	public void setFiltroBolsaProdutividade(boolean filtroBolsaProdutividade) {
		this.filtroBolsaProdutividade = filtroBolsaProdutividade;
	}

	public String getBolsaProdutividade() {
		return bolsaProdutividade;
	}

	public void setBolsaProdutividade(String bolsaProdutividade) {
		this.bolsaProdutividade = bolsaProdutividade;
	}
	
	public IdentificadorRegistrado getOrcid() {
		for (IdentificadorRegistrado ir : obj.getPessoa().getIdentificadoresRegistrados()) {
			if (TipoIdentificadorRegistrado.ORCID == ir.getTipoIdentificadorRegistrado().getId()) {
				return ir;
			}
		}
		return null;
	}
	
}