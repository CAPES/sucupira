package br.gov.capes.sucupira.gestaoppg.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.ListDataModel;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.saclegado.dao.SicaBolsaDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.jsf.AutocompleteMBean;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsinoTelefone;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.SicaBolsaPessoa;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorCoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;
import br.gov.capes.sucupirabase.jsf.PortalColetaOnlineMBean;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;

/**
 * Responsável por realizar as operações que envolvem os coordenadores de programas
 * 
 * @author Igor Linnik
 * @author Thalisson Muriel
 * @author Jusabe Samuel
 *	
 */
@Named("coordenadorProgramaMBean")
@SessionScoped
public class CoordenadorProgramaMBean extends SucupiraMBean<CoordenadorPrograma> {
	
	/** Páginas referentes ao coordenador de programa */
	public final static String CADASTRAR = "/gestaoppg/coordenadorPrograma/formCoordenadorPrograma";
	public final static String LISTAGEM = "/gestaoppg/coordenadorPrograma/listaCoordenadorPrograma";
	public final static String VIEW = "/gestaoppg/coordenadorPrograma/viewCoordenadorPrograma";
	
	/** Indica o processador de coordenador de programa */
	@EJB
	private ProcessadorCoordenadorPrograma processador;
	
	/** Indica as consultas em relação ao coordenador de programa */
	@Inject
	private CoordenadorProgramaDao coordenadorProgramaDao;
	
	/** Indica os coordenadores encontrados na consulta. */
	private List<CoordenadorPrograma> coordenadores;
	
	/** Marcadores para os filtros da consulta. */
	private boolean checkInstituicao, checkPrograma, checkModalidade;

	private boolean checkCoordenador, checkPeriodo;
	private boolean checkMostrarNaoVigentes;
	
	/** Variáveis usadas como filtros para listagem dos coordenadores */
	private InstituicaoEnsino iesConsulta;
	private List<SelectItem> programas;
	private Programa programaConsulta;
	private String nomeCoordenador;
	private Date dataInicial, dataFinal;
	
	/**
	 * Atributo que é populado caso a consulta seja realizada apenas pelo filtro de programa, 
	 * e o mesmo seja em rede
	 */
	private ProgramaInstituicaoEnsino piesPrincipalConsulta;
	
	/** Variáveis passadas para a consulta no DAO */
	private Long idIesConsulta;
	private Long idProgramaConsulta;
	private String nomeConsulta;
	private Date dataInicialConsulta;
	private Date dataFinalConsulta;
	
	private Long modalidade;
	
	/** Variáveis usadas no cadastro de um coordenador */
	private InstituicaoEnsino instituicaoEnsino;
	private List<SelectItem> programasCadastro;
	private CoordenadorPrograma coordenadorAtual;
	private CoordenadorPrograma coordenadorAtualTerminandoHoje;
	private boolean usuarioProReitor;	
	private Long idModalidade;
	private ProgramaInstituicaoEnsinoTelefone faxProgramaIes;
	private LinkedHashMap<Long, List<CoordenadorPrograma>> mapCoordenadores;
	
	/** Map que agrupa os coordenadores pelo programa */
	private HashMap<Long, List<CoordenadorPrograma>> mapCoordenadoresByPrograma;
	
	/** Mapa indica se o programa deve ser exibido na tela, ou se ja tem 
	 * alguma coordenação exibida para este programa */
	private HashMap<Long, Boolean> mapMostrarPrograma;
	
	/** Variável criada para poder validar a data fim com formato inválido */
	private String dataFim;
	
	private List<HashMap<String, Object>> dadosInstituicoesVisualizar;
	
	/**
	 * Reseta os dados referentes ao cadastro do coordenador
	 */
	private void resetDadosCadastro(){
		obj = new CoordenadorPrograma();
		obj.getRelacionamento().setSuperPapel(new PapelPessoa());
		obj.getRelacionamento().getSuperPapel().setPessoa(new InstituicaoEnsino());
		obj.setPrograma(new Programa());
		obj.setProgramaIes(new ProgramaInstituicaoEnsino());
		obj.setSicaBolsaPessoa(new SicaBolsaPessoa());
		obj.getSicaBolsaPessoa().inicializaDados();
		
		instituicaoEnsino = new InstituicaoEnsino();
		programasCadastro = new ArrayList<SelectItem>();
		
		coordenadorAtual = null;
		coordenadorAtualTerminandoHoje = null;
		faxProgramaIes = new ProgramaInstituicaoEnsinoTelefone();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void resetDadosConsulta() {
		coordenadores = new ArrayList<CoordenadorPrograma>();
		
		model = new ListDataModel<CoordenadorPrograma>(coordenadores);
		
		checkInstituicao = false;
		checkPrograma = false;
		checkCoordenador = false;
		checkPeriodo = false;
		checkMostrarNaoVigentes = false;
		checkModalidade = false;
		
		idModalidade = null;
		iesConsulta = new InstituicaoEnsino();
		programaConsulta = new Programa();
		nomeCoordenador = null;
		dataInicial = null;
		dataFinal = null;
		modalidade = null;
		
		usuarioProReitor = false;
		
		programas = new ArrayList<SelectItem>();
		dadosInstituicoesVisualizar = new ArrayList<HashMap<String, Object>>();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
	}
	
	/**
	 * Responsável por iniciar o cadastro de um coordenador de programa.
	 * 
	 * @return
	 * @throws Exception 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public String preCadastrar() throws ConfiguracaoAmbienteException, Exception {
		checkTransacao("gestaoppg.coordPrograma.gerenciar", "portais.proReitor.coordPrograma.gerenciar");

		iniciarOperacao();
		resetDadosCadastro();
		
		usuarioProReitor = getUsuarioLogado().isUsuarioInGrupo(Grupo.PRO_REITOR) && getModuloObjAtual().isPortalProReitor();
		if(usuarioProReitor){
			instituicaoEnsino = getUsuarioLogado().getIes();
			obj.getRelacionamento().getSuperPapel().setPessoa(instituicaoEnsino);
			programasCadastro = toSelectItens(getDao(ProgramaDao.class).findByIES(obj.getPessoaIes().getId(), Boolean.TRUE, true), "id", "descricao");
		}

		return redirect(CADASTRAR);
	}

	/**
	 * Verifica se existe um coordenador vigente
	 * 
	 * @param e
	 * @throws Exception
	 */
	public void checkCoordenadorVigente(AjaxBehaviorEvent e) throws Exception{
		
		if( ! ValidatorUtil.isEmpty(obj.getProgramaIes()) ) {
			obj.setProgramaIes(getGenericDao().findByPrimaryKey(obj.getProgramaIes()));
			instituicaoEnsino = obj.getProgramaIes().getInstituicaoEnsino();
			obj.setPrograma(obj.getProgramaIes().getPrograma());
			coordenadorAtual = coordenadorProgramaDao.findCoordenadorVigenteByProgramaIes(obj.getProgramaIes().getPrograma().getId(), obj.getProgramaIes().getInstituicaoEnsino().getId());
		}		
		
		//Se a vigencia do coordenador atual termina hoje
		if (coordenadorAtual != null && coordenadorAtual.getFimVigencia() != null && coordenadorAtual.getFimVigencia().before(new Date())){			
			//Só para fins de visualizar que existe um coordenador com vigencia terminando hoje
			coordenadorAtualTerminandoHoje = coordenadorAtual;
			//Consideramos inexistente o coordenador atual para que seja possível cadastrar um coordenador novo
			coordenadorAtual = null;
		}			
		else 
			coordenadorAtualTerminandoHoje = null;
		
		obj.getRelacionamento().getSubPapel().getPessoa().setNmPessoa("");
		obj.getRelacionamento().getSubPapel().getPessoa().setId(0);
	}
	
	/**
	 * Método utilizado por retorna a listagem de Programa associados a IES selecionada
	 * 
	 * @return
	 * @throws Exception
	 */
	public void atualizarProgramasCadastro(AjaxBehaviorEvent a) throws Exception {
		if(instituicaoEnsino != null && instituicaoEnsino.getId() > 0)
			programasCadastro = toSelectItens(getDao(ProgramaDao.class).findByIES(instituicaoEnsino.getId()), "id", "descricao");
		else
			programasCadastro = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
	}
	
	/**
	 * Método utilizado por retorna a listagem de Programa associados a IES selecionada
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws Exception
	 */
	public void atualizarProgramasListagem(AjaxBehaviorEvent a) throws ConfiguracaoAmbienteException, Exception{
		checkInstituicao = true;
		if(iesConsulta != null && iesConsulta.getId() > 0)
			programas = toSelectItens(getDao(ProgramaDao.class).findByIES(iesConsulta.getId()), "id", "descricao");
		else
			programas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
	}
	
	/**
	 * Limpa o programa da consulta
	 * 
	 * @param a
	 */
	public void limparProgramaConsulta(AjaxBehaviorEvent a){
		programaConsulta = new Programa();
	}
	
	/**
	 * Responsável por cadastrar ou alterar um coordenador de programa
	 * 
	 * @return
	 * @throws Exception
	 */
	public String cadastrar() throws Exception{
		checkTransacao("gestaoppg.coordPrograma.gerenciar", "portais.proReitor.coordPrograma.gerenciar");
		
		try {
			

			InstituicaoEnsino ies = null;
			
			if(getModuloAtual() == Modulo.PORTAL_PRO_REITOR) {
				if(obj.getId() == 0) {				
					ies = getUsuarioLogado().getIes();
				} else {
					ies = (InstituicaoEnsino)obj.getRelacionamento().getSuperPapel().getPessoa();
				}
			} else {
				ProgramaInstituicaoEnsino progIes = getGenericDao().findByPrimaryKey(obj.getProgramaIes());	
				if(!ValidatorUtil.isEmpty(progIes))
					ies = progIes.getInstituicaoEnsino();
			}
			
			if(!validate(ies))
				return null;			

			if(!isAlterar()){
				
				
				obj.setRelacionamento(getGenericDao().findByPrimaryKey(obj.getRelacionamento()));
				
				processador.cadastrar(obj,ies);
				
				addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Coordenador de Programa");
				
				finalizarOperacao();
				
				return cancelar();
			}else{
				
				processador.alterar(obj,ies);
				
				addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Coordenador de Programa");
				
				finalizarOperacao();

				return redirect(consultar());
			}
			
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável pelo autocomplete de Programa de pós-graduação
	 * 
	 * @param codigoNome
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> autocompleteProgramas(String codigoNome) throws Exception {		
		return getMBean(AutocompleteMBean.class).programas(codigoNome);
	}
	
	/**
	 * Método responsável pelo autocomplete do Programa em relação as Instituição
	 * de Ensino
	 * 
	 * @param codigoNome
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> autocompleteProgramasIes(String codigoNome) throws Exception {			
		return getMBean(AutocompleteMBean.class).programas(codigoNome, instituicaoEnsino.getId());				
	}
	
	public List<SelectItem> getInstituicoesProg() throws Exception {
		List<SelectItem> itens = new ArrayList<SelectItem>();
		itens.add(new SelectItem(0,"-- SELECIONE --"));		
		
		if( ValidatorUtil.isEmpty(obj.getPrograma()) || obj.getPrograma().getId() == 0 ) {
			return itens;
		}
		
		List<ProgramaInstituicaoEnsino> progsIes = getDao(ProgramaInstituicaoEnsinoDao.class).findInstituicoesPrograma(obj.getPrograma().getId());
		for(ProgramaInstituicaoEnsino pIes : progsIes) {
			if( ! pIes.getPrincipal()) {
				SelectItem item = new SelectItem(pIes.getId(), pIes.getInstituicaoEnsino().getCodigoNome() + " ( REDE )");
				itens.add(item);
			} else {
				SelectItem item = new SelectItem(pIes.getId(), pIes.getInstituicaoEnsino().getCodigoNome());
				itens.add(item);
			}
		}
			
		return itens;
		 
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	private boolean validate(InstituicaoEnsino ies) throws DAOException {	
		ListaMensagens lista = new ListaMensagens();
		
		
		ValidatorUtil.validateRequired(instituicaoEnsino, "Instituição de Ensino", lista);
		ValidatorUtil.validateRequired(obj.getPrograma(), "Programa", lista);
		ValidatorUtil.validateRequired(obj.getRelacionamento(), "Coordenador", lista);
		ValidatorUtil.validateRequired(obj.getInicioVigencia(), "Início da Vigência", lista);
		
		if(obj.getInicioVigencia() != null && obj.getFimVigencia() != null)
			ValidatorUtil.validaOrdemTemporalDatas(CalendarUtil.descartarHoras(obj.getInicioVigencia()), CalendarUtil.descartarHoras(obj.getFimVigencia()), true, "Período de Vigência", lista);

		ValidatorUtil.validateMaxCaracteres(obj.getObservacoes(), 500, "Descrição", lista);		
		
		if(ValidatorUtil.isNotEmpty(obj.getPrograma()) && ValidatorUtil.isNotEmpty(ies) && obj.getInicioVigencia() != null) {			
			List<CoordenadorPrograma> coordenadores = coordenadorProgramaDao.findGeral(ies.getId(), obj.getPrograma().getId(), 
					null, null, null,
					false, null, null);
			
			Date dataAtual = CalendarUtil.descartarHoras(new Date());		
			for(CoordenadorPrograma c : coordenadores) {
				if(c.getInicioVigencia()!= null && c.getFimVigencia()!= null) {
					Date inicio = CalendarUtil.descartarHoras(c.getInicioVigencia());
					Date fim = CalendarUtil.descartarHoras(c.getFimVigencia());						
					if(obj.getId() != c.getId()) {					
						if(obj.getFimVigencia() != null && CalendarUtil.isContidoPeriodo(dataAtual, inicio, fim)  && 
								CalendarUtil.isContidoPeriodo(obj.getFimVigencia(), inicio, fim)) {
							lista.addErro("A data fim de vigência não pode ser inserida, pois existe um coordenador ativo com data conflitante.");
							break;
						} else if(obj.getFimVigencia() == null && CalendarUtil.isContidoPeriodo(dataAtual, inicio, fim)) {
							lista.addErro("É necessário inserir a data fim de vigência caso o coordenador não seja o vigente.");
							break;
						}				
					}				
				} else if(obj.getId() != c.getId() && obj.getFimVigencia()!= null &&
						CalendarUtil.descartarHoras(obj.getFimVigencia()).after(CalendarUtil.descartarHoras(c.getInicioVigencia())) ) {
					lista.addErro("Esta data fim de vigência não pode ser inserida, pois existe um coordenador ativo com data conflitante.");
					break;
				}					
			}
		}
		
		
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por redirecionar para a página de listagem.
	 * 
	 * @return
	 * @throws Exception 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public String listar() throws ConfiguracaoAmbienteException, Exception{
		checkTransacao("gestaoppg.coordPrograma.gerenciar", "portais.proReitor.coordPrograma.gerenciar", "gestaoppg_coordPrograma_listarVisualizar");
		resetDadosConsulta();
		
		usuarioProReitor = getUsuarioLogado().isUsuarioInGrupo(Grupo.PRO_REITOR) && getModuloObjAtual().isPortalProReitor();
		if(usuarioProReitor){
			checkInstituicao = true;
			
			iesConsulta = getUsuarioLogado().getIes();
			if(ValidatorUtil.isEmpty(iesConsulta))
				iesConsulta = new InstituicaoEnsino();
			
			atualizarProgramasListagem(null);
		} else if(isUsuarioCoordenadorPrograma()) {
			checkPrograma = true;
			
			programas = BeanUtil.getBean(PortalColetaOnlineMBean.class).getProgramas();
		}
		
		return redirect(LISTAGEM);
	}
	
	/**
	 * Valida os filtros da consulta
	 * 
	 * @return
	 */
	private boolean validateConsulta(){
		ListaMensagens lista = new ListaMensagens();
		
		if(checkInstituicao)
			ValidatorUtil.validateRequiredFiltroBusca(iesConsulta, "Instituição de Ensino", lista);
		
		if(checkPrograma)
			ValidatorUtil.validateRequiredFiltroBusca(programaConsulta, "Programa", lista);
		
		if(checkCoordenador)
			ValidatorUtil.validateRequiredFiltroBusca(nomeCoordenador, "Coordenador", lista);
		
		if(checkPeriodo){
			ValidatorUtil.validaDatasNoPeriodoInformado(dataInicial, dataFinal, "Período de Vigência", lista);
			ValidatorUtil.validaOrdemTemporalDatas(dataInicial, dataFinal, true, "Período de Vigência", lista);
		}
		
		if(checkModalidade)
			ValidatorUtil.validateRequiredFiltroBusca(modalidade, "Modalidade", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por realizar a consulta dos coordenadores de programa
	 * 
	 * @return
	 */
	public String consultar(){
		checkTransacao("gestaoppg.coordPrograma.gerenciar", "portais.proReitor.coordPrograma.gerenciar", "gestaoppg_coordPrograma_listarVisualizar");
		
		if(!validateConsulta())
			return null;
		
		idIesConsulta = null;
		idProgramaConsulta = null;
		nomeConsulta = null;
		dataInicialConsulta = null;
		dataFinalConsulta = null;
		
		if(checkInstituicao)
			idIesConsulta = iesConsulta.getId();
		
		if(checkPrograma)
			idProgramaConsulta = programaConsulta.getId();
		
		if(checkCoordenador)
			nomeConsulta = nomeCoordenador;
		
		if(checkPeriodo){
			dataInicialConsulta = dataInicial;
			dataFinalConsulta = dataFinal;
		}
		
		if( checkModalidade ) 
			idModalidade = this.modalidade;			
		
		
		if(getPaginacao() == null) {
			setPaginacao(new PaginacaoListagem(1));
		} else {
			getPaginacao().setPaginaAtual(1);
		}
		
		carregarDadosListagem();
		
		if(ValidatorUtil.isEmpty(coordenadores)) {
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		}

		return LISTAGEM;
	}
	
	/**
	 * Método responsável pelos dados da listagem
	 */
	public void carregarDadosListagem(){
		
		// Se for pela dav, so mostrar os nao vigentes se for marcado o check
		boolean mostrarNaoVigentes = (checkMostrarNaoVigentes || usuarioProReitor || isUsuarioCoordenadorPrograma());
		
		coordenadores = coordenadorProgramaDao.findGeral(idIesConsulta, idProgramaConsulta, nomeConsulta, dataInicialConsulta, dataFinalConsulta,
				mostrarNaoVigentes, idModalidade, getPaginacao());
		model = new ListDataModel<CoordenadorPrograma>(coordenadores);
		
		piesPrincipalConsulta = null;
		
		if(ValidatorUtil.isEmpty(idIesConsulta)&&!ValidatorUtil.isEmpty(idProgramaConsulta)){
			if(getDao(ProgramaDao.class).isProgramaEmAssociacao(idProgramaConsulta))
				piesPrincipalConsulta = getDao(ProgramaInstituicaoEnsinoDao.class).findPrincipalProjetadoByPrograma(idProgramaConsulta);
		}
		
		if(!coordenadores.isEmpty()){
			mapCoordenadores = new LinkedHashMap<Long, List<CoordenadorPrograma>>();
			mapCoordenadoresByPrograma = new HashMap<Long, List<CoordenadorPrograma>>();
			mapMostrarPrograma = new HashMap<Long, Boolean>();
			
			for(CoordenadorPrograma c : coordenadores){
				if(!mapCoordenadores.containsKey(c.getPessoaIes().getId()))
					mapCoordenadores.put(c.getPessoaIes().getId(), new ArrayList<CoordenadorPrograma>());
				
				mapCoordenadores.get(c.getPessoaIes().getId()).add(c);
			}
			
			for (CoordenadorPrograma c : coordenadores){
				if(!mapCoordenadoresByPrograma.containsKey(c.getPrograma().getId())){
					mapCoordenadoresByPrograma.put(c.getPrograma().getId(), new ArrayList<CoordenadorPrograma>());
					c.getPrograma().setCoordenacoes(new ArrayList<CoordenadorPrograma>());
					for (CoordenadorPrograma cp : coordenadores){
						if (c.getPrograma().getId() == cp.getPrograma().getId()){
							c.getPrograma().getCoordenacoes().add(cp);
						}
					}
					mapMostrarPrograma.put(c.getId(), true);
				} else {
					mapMostrarPrograma.put(c.getId(), false);
				}
				mapCoordenadoresByPrograma.get(c.getPrograma().getId()).add(c);
			}
			
			
		}
	}
	
	/**
	 * Responsável por visualizar os dados de um coordenador de programa
	 * 
	 * @return
	 */
	public void visualizar() throws Exception{
		checkTransacao("gestaoppg.coordPrograma.gerenciar", "portais.proReitor.coordPrograma.gerenciar", "gestaoppg_coordPrograma_listarVisualizar");
		dadosInstituicoesVisualizar = new ArrayList<HashMap<String, Object>>();
		long idCoordenadorPrograma = getParameterLong("idCoordenadorPrograma");
		obj = getDao(CoordenadorProgramaDao.class).findByPrimaryKey(idCoordenadorPrograma);
		if(obj != null){
			obj.getRelacionamento().getSubPapel().setPessoa(getGenericDao().findByPrimaryKey(PessoaFisica.class, obj.getRelacionamento().getSubPapel().getPessoa().getId()));
			
			obj.setSicaBolsaPessoa(new SicaBolsaPessoa());
			obj.getSicaBolsaPessoa().inicializaDados();
			obj.getSicaBolsaPessoa().setPessoa((PessoaFisica) obj.getRelacionamento().getSubPapel().getPessoa());
			obj.getSicaBolsaPessoa().setSicaBolsa(getDao(SicaBolsaDao.class).findByDocumento(obj.getRelacionamento().getPessoa().getCPFouPassaporte().getNumeroIdentificadorRegistrado()));
			
			CorreioEletronico email = getDao(CorreioEletronicoDao.class)
					.findProjetadoByPessoaFinalidade(obj.getRelacionamento().getSubPapel().getPessoa().getId(), TipoFinalidadeEndereco.CONTATO);
			obj.getRelacionamento().getSubPapel().getPessoa().setCorreioEletronico(email);		
			
			dadosInstituicoesVisualizar = getDao(ProgramaInstituicaoEnsinoDao.class).findProgramasInstituicaoEnsinoByPrograma(obj.getPrograma().getId());
			
		}else{
			addMensagemErro("O coordenador selecionado não existe.");
		}
	}
	
	/**
	 * Responsável por recuperar os dados do coordenador que será alterado
	 * 
	 * @return
	 */
	public String preAlterar() throws Exception{
		checkTransacao("gestaoppg.coordPrograma.gerenciar", "portais.proReitor.coordPrograma.gerenciar");
		long idCoordenador = getParameterLong("id_coordenador");
		iniciarOperacao();
		resetDadosCadastro();
		
		obj = getDao(CoordenadorProgramaDao.class).findByPrimaryKey(idCoordenador);
		
		obj.setProgramaIes(getDao(ProgramaInstituicaoEnsinoDao.class).findAtivoByProgramaInstituicaoEnsino(obj.getPessoaIes().getId(), obj.getPrograma().getId()));
		
		if(ValidatorUtil.isEmpty(obj.getProgramaIes())){
			addMensagemErro("Não possível achar um programa instituição de ensino para o coordenador.");
			return null;
		}
			
		instituicaoEnsino = obj.getProgramaIes().getInstituicaoEnsino();
		
		return CADASTRAR;
	}
	
	/**
	 * Responsável por voltar para a página de listagem
	 * 
	 * @return
	 */
	public String voltarListagem(){
		obj = new CoordenadorPrograma();
		coordenadorAtual = new CoordenadorPrograma();
		return LISTAGEM;
	}
	
	public boolean validateRemocao() throws DAOException, NegocioException{
		boolean validar =true;
		if(getDao(SolicitacaoCoordenadorDao.class).existeSolicitacaoGeralCoodernador(obj.getId())){
			addMensagemErro("Não é possível excluir o coordenador, pois há solicitações associadas ao programa. " +
							"Para associar um novo coordenador é necessário encerrar o período de vigência do atual. " +
							"Caso realmente deseje excluir a informação, favor entrar em contato com a CAPES.");
			validar = false;
		}
		if(getDao(CoordenadorProgramaDao.class).existeProcessamentoGeralCoodernador(obj.getId())){
			addMensagemErro("Não é possível remover o coordenador, pois existem registros de envio de coleta de dados associados a ele. Deve ser incluída uma data fim de vínculo a ele para cadastro de outro registro");
			validar = false;
		}
		return validar;
	}
	
	/**
	 * Método responsável pela remoção de um Coordenador de Programa
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public String removerCoordenadorPrograma() throws DAOException, NegocioException{
		checkTransacao("gestaoppg.coordPrograma.gerenciar", "portais.proReitor.coordPrograma.gerenciar");
		
		long idCoordenador = getParameterLong("id_coordenador");
		iniciarOperacao();
		resetDadosCadastro();
		
		
		obj = getDao(CoordenadorProgramaDao.class).findByPrimaryKey(idCoordenador);
		
		if(!validateRemocao())
			return consultar();
		processador.remove(obj);
		
		addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Coordenador de Programa");
		finalizarOperacao();
		
		return consultar();
	}
	
	/**
	 * Autocomplete dos docentes de acordo com o nome/cpf e programa
	 * 
	 * @param cpfNome
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> autoCompleteDocetes(String cpfNome) throws Exception{
		if( ! ValidatorUtil.isEmpty(obj.getPrograma()))
			return toSelectItens(getDao(DocenteDao.class).findByPessoaProgramaAno(cpfNome, obj.getPrograma().getId(), 0, null, 0, 0, false), "relacionamentoPessoa.id", "pessoa.nomeCpf");
		else
			return new ArrayList<SelectItem>();
	}

	/**
	 * Verifica se o programa tem mais de uma IES associada
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public boolean isMaisDeUmaIes() throws ConfiguracaoAmbienteException, DAOException{
		return (coordenadores.size() > 1);
	}
	
	/**
	 * Retorna o tipo de modalidade acadêmica
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getModalidadeAcademica() throws Exception {
		Collection<SelectItem> itens = new ArrayList<SelectItem>();
		itens.add(new SelectItem(0, "-- SELECIONE --"));
		itens.add(new SelectItem(ProgramaModalidade.ACADEMICO, "ACADÊMICO"));
		itens.add(new SelectItem(ProgramaModalidade.PROFISSIONAL, "PROFISSIONAL"));
		return itens;
		
	}	
	
	public boolean isUsuarioCoordenadorPrograma(){
		return getUsuarioLogado().isUsuarioInGrupo(Grupo.COORDENADOR_PROGRAMA) && getModuloObjAtual().isPortalCoordenadorPpg();
	}	
	
	/**
	 * Responsável por verificar se é permitido alterar o fim da 
	 * vigência do coordenador de programa
	 * 
	 * @return
	 */
	public boolean isPermiteAlterarDataFim(){
		return true;
	}	

	public List<CoordenadorPrograma> getCoordenadores() {
		return coordenadores;
	}

	public void setCoordenadores(List<CoordenadorPrograma> coordenadores) {
		this.coordenadores = coordenadores;
	}

	public boolean isCheckInstituicao() {
		return checkInstituicao;
	}

	public void setCheckInstituicao(boolean checkInstituicao) {
		this.checkInstituicao = checkInstituicao;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public boolean isCheckCoordenador() {
		return checkCoordenador;
	}

	public void setCheckCoordenador(boolean checkCoordenador) {
		this.checkCoordenador = checkCoordenador;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public boolean isUsuarioProReitor() {
		return usuarioProReitor;
	}

	public void setUsuarioProReitor(boolean usuarioProReitor) {
		this.usuarioProReitor = usuarioProReitor;
	}

	public List<SelectItem> getProgramas() {
		return programas;
	}

	public void setProgramas(List<SelectItem> programas) {
		this.programas = programas;
	}

	public Programa getProgramaConsulta() {
		return programaConsulta;
	}

	public void setProgramaConsulta(Programa programaConsulta) {
		this.programaConsulta = programaConsulta;
	}

	public String getNomeCoordenador() {
		return nomeCoordenador;
	}

	public void setNomeCoordenador(String nomeCoordenador) {
		this.nomeCoordenador = nomeCoordenador;
	}

	public Date getDataInicial() {
		return dataInicial;
	}

	public void setDataInicial(Date dataInicial) {
		this.dataInicial = dataInicial;
	}

	public Date getDataFinal() {
		return dataFinal;
	}

	public void setDataFinal(Date dataFinal) {
		this.dataFinal = dataFinal;
	}

	public List<SelectItem> getProgramasCadastro() {
		return programasCadastro;
	}

	public void setProgramasCadastro(List<SelectItem> programasCadastro) {
		this.programasCadastro = programasCadastro;
	}

	public ProgramaInstituicaoEnsinoTelefone getFaxProgramaIes() {
		return faxProgramaIes;
	}

	public void setFaxProgramaIes(ProgramaInstituicaoEnsinoTelefone faxProgramaIes) {
		this.faxProgramaIes = faxProgramaIes;
	}

	public InstituicaoEnsino getIesConsulta() {
		return iesConsulta;
	}

	public void setIesConsulta(InstituicaoEnsino iesConsulta) {
		this.iesConsulta = iesConsulta;
	}

	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public CoordenadorPrograma getCoordenadorAtual() {
		return coordenadorAtual;
	}

	public void setCoordenadorAtual(CoordenadorPrograma coordenadorAtual) {
		this.coordenadorAtual = coordenadorAtual;
	}

	public LinkedHashMap<Long, List<CoordenadorPrograma>> getMapCoordenadores() {
		return mapCoordenadores;
	}

	public void setMapCoordenadores(
			LinkedHashMap<Long, List<CoordenadorPrograma>> mapCoordenadores) {
		this.mapCoordenadores = mapCoordenadores;
	}

	public CoordenadorPrograma getCoordenadorAtualTerminandoHoje() {
		return coordenadorAtualTerminandoHoje;
	}

	public void setCoordenadorAtualTerminandoHoje(
			CoordenadorPrograma coordenadorAtualTerminandoHoje) {
		this.coordenadorAtualTerminandoHoje = coordenadorAtualTerminandoHoje;
	}

	public String getDataFim() {
		return dataFim;
	}

	public void setDataFim(String dataFim) {
		this.dataFim = dataFim;
	}
	
	public boolean isCheckMostrarNaoVigentes() {
		return checkMostrarNaoVigentes;
	}

	public void setCheckMostrarNaoVigentes(boolean checkMostrarNaoVigentes) {
		this.checkMostrarNaoVigentes = checkMostrarNaoVigentes;
	}

	public HashMap<Long, List<CoordenadorPrograma>> getMapCoordenadoresByPrograma() {
		return mapCoordenadoresByPrograma;
	}

	public void setMapCoordenadoresByPrograma(
			HashMap<Long, List<CoordenadorPrograma>> mapCoordenadoresByPrograma) {
		this.mapCoordenadoresByPrograma = mapCoordenadoresByPrograma;
	}

	public HashMap<Long, Boolean> getMapMostrarPrograma() {
		return mapMostrarPrograma;
	}

	public void setMapMostrarPrograma(HashMap<Long, Boolean> mapMostrarPrograma) {
		this.mapMostrarPrograma = mapMostrarPrograma;
	}
	
	public boolean isCheckModalidade() {
		return checkModalidade;
	}

	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}

	public Long getModalidade() {
		return modalidade;
	}

	public void setModalidade(Long modalidade) {
		this.modalidade = modalidade;
	}

	public List<HashMap<String, Object>> getDadosInstituicoesVisualizar() {
		return dadosInstituicoesVisualizar;
	}

	public void setDadosInstituicoesVisualizar(
			List<HashMap<String, Object>> dadosInstituicoesVisualizar) {
		this.dadosInstituicoesVisualizar = dadosInstituicoesVisualizar;
	}

	public ProgramaInstituicaoEnsino getPiesPrincipalConsulta() {
		return piesPrincipalConsulta;
	}

	public void setPiesPrincipalConsulta(ProgramaInstituicaoEnsino piesPrincipalConsulta) {
		this.piesPrincipalConsulta = piesPrincipalConsulta;
	}

}
