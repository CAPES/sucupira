package br.gov.capes.sucupirabase.mensagem.jsf;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.event.ActionEvent;
import javax.faces.event.AjaxBehaviorEvent;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.ControladorLimiteConsulta;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.mensagem.ListaMensagemUtil;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dao.IProgramaDao;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaAdapter;
import br.gov.capes.corporativo.dao.InstituicaoEnsinoDao;
import br.gov.capes.corporativo.dao.TipoPapelPessoaDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.mensagem.dao.MensagemTipoPapelDao;
import br.gov.capes.sucupirabase.mensagem.dominio.Mensagem;
import br.gov.capes.sucupirabase.mensagem.dominio.MensagemTipoPapel;
import br.gov.capes.sucupirabase.mensagem.dominio.RestricaoMensagem;
import br.gov.capes.sucupirabase.mensagem.negocio.ProcessadorMensagem;
import br.gov.capes.sucupirabase.mensagem.negocio.ProcessadorMensagemTipoPapel;

@SucupiraScoped
public class MensagemTipoPapelMBean extends SucupiraMBean<MensagemTipoPapel> implements ControladorMensagemMBean {
	
	private static final String LISTAGEM = "/mensagem/listagemMensagemTipoPapel";
	
	@EJB
	ProcessadorMensagem processadorMensagem;
	
	@EJB
	ProcessadorMensagemTipoPapel processadorMensagemTP;
	
	@Inject
	MensagemTipoPapelDao mensagemTPDao;

	@Inject
	private ControladorPaginacaoListagem paginacaoMensagem;
	/* Filtros para o Form */
	private boolean checkTitulo;

	public boolean isCheckMsgVigente() {
		return checkMsgVigente;
	}

	public void setCheckMsgVigente(boolean checkMsgVigente) {
		this.checkMsgVigente = checkMsgVigente;
	}

	private boolean checkMsgVigente;
	private String titulo;
	
	/* Variáveis para o Form */
	private Mensagem mensagem;
	private String horaInicio, horaFim;
	private List<TipoPapelPessoa> listaTipoPapel;
	private Map<TipoPapelPessoa, Boolean> tiposPapeisSelecionados;
	
	/* Variáveis para a consulta */
	private String tituloConsulta;
	private List<Long> listaIdsTipoPapelConsulta;

	private List<Mensagem> listaMensagem;
	private List<Mensagem> listaMensagemInterna;
	
	private List<InstituicaoEnsino> instituicoesProReitor;
	private List<AreaAvaliacao> areasCoordenador;
	// Mapa com os IDs e os NOMEs dos programas
	private Map<Long, String> programasCoordenador;
	
	/* Variáveis usadas para adicionar restrições */
	private InstituicaoEnsino iesProReitorAdicionar;
	private AreaAvaliacao areaCoordenadorAdicionar;
	private Long idProgramaCoordenadorAdicionar;
	private String nomeProgramaCoordenadorAdicionar;
	
	/* Indica se será realizada a operação cadastrar ou alterar */
	private boolean operacaoCadastrar;
	
	private String addLinkEndereco;
	private String addLinkDescricao;
	
	private String listCodigoPpg;
	private String listaSiglasIes;

	private int itensPorPagina = 50;

	private int numeroDePaginas = 1;
	private ControladorLimiteConsulta controladorLimiteConsulta;
	@PostConstruct
	public void reset() {
		checkTitulo = false;
		checkMsgVigente = false;

		titulo = "";
		if (mensagem == null)
			mensagem = new Mensagem();
		horaInicio = null;
		horaFim = null;
		listaTipoPapel = new ArrayList<TipoPapelPessoa>();
		tiposPapeisSelecionados = new HashMap<TipoPapelPessoa, Boolean>();
		
		tituloConsulta = null;
		listaIdsTipoPapelConsulta = new ArrayList<Long>();
		
		listaMensagem = new ArrayList<Mensagem>();
		listaMensagemInterna = new ArrayList<Mensagem>();
				
		if (instituicoesProReitor == null)
			instituicoesProReitor = new ArrayList<>();
		if (areasCoordenador == null)
			areasCoordenador = new ArrayList<>();
		if (programasCoordenador == null)
			programasCoordenador = new HashMap<>();
		
		iesProReitorAdicionar = new InstituicaoEnsino();
		areaCoordenadorAdicionar = new AreaAvaliacao();
		idProgramaCoordenadorAdicionar = 0l;
		nomeProgramaCoordenadorAdicionar = "";
		
		operacaoCadastrar = false;
	}
	
	/**
	 * Prepara as variáveis para a consulta de Mensagens
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 */
	public void iniciarConsulta() throws DAOException, ConfiguracaoAmbienteException {
		reset();
		carregarDadosListagem();
	}
	
	/**
	 * Responsável por validar os filtros utilizados na consulta
	 * 
	 * @return
	 */
	public boolean validarConsulta(ActionEvent e) {
		ListaMensagens erros = new ListaMensagens();
		
		if (checkTitulo)
			ValidatorUtil.validateRequiredFiltroBusca(titulo, "Título da Mensagem", erros);
		
		if(!erros.isEmpty()) {
			addMensagensAjax(erros, e.getComponent().getClientId());
			return false;
		}
		
		return true;
	}
	
	/**
	 * Responsável por atribuir os valores que serão utilizados na consulta para as variáveis que serão utilizadas na mesma.
	 */
	private void atribuirValoresConsulta() {
		if (checkTitulo)
			tituloConsulta = titulo;
		
		listaIdsTipoPapelConsulta = new ArrayList<Long>();
		
		for (Map.Entry<TipoPapelPessoa, Boolean> entry : tiposPapeisSelecionados.entrySet()) {
			if (entry.getValue()) 
				listaIdsTipoPapelConsulta.add(entry.getKey().getId());
		}
	}
	
	/**
	 * Responsável por realizar a consulta de mensagens
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public void consultar(ActionEvent e) throws DAOException, ConfiguracaoAmbienteException {
		if(!validarConsulta(e))
			return;
		
		atribuirValoresConsulta();

		carregarDadosListagem();
		if(listaMensagem.isEmpty())
			addMensagemAvisoAjax(MensagensArquitetura.BUSCA_SEM_RESULTADOS, e.getComponent().getClientId());
	}
	
	/**
	 * Método que será utilizado para realizar a paginação dos resultados.
	 */
	@Override
	public void carregarDadosListagem() throws DAOException, ConfiguracaoAmbienteException {
		paginacaoMensagem.setPaginacao(new PaginacaoListagem(paginacaoMensagem.getPaginacao().getPaginaAtual(), itensPorPagina));
		listaMensagem = mensagemTPDao.findMensagensByTituloTipoPapel(tituloConsulta, listaIdsTipoPapelConsulta, null, null, paginacaoMensagem.getPaginacao(), checkMsgVigente);
		numeroDePaginas = (int) Math.ceil((double) this.paginacaoMensagem.getPaginacao().getTotalRegistros()/50);
	}
	public ControladorPaginacaoListagem getPaginacaoMensagem() {
		return paginacaoMensagem;
	}

	public ArrayList<Integer> getQuantidadeDePaginas(){
		ArrayList<Integer> paginas = new ArrayList<Integer>();
		numeroDePaginas = (int) Math.ceil((double) this.paginacaoMensagem.getPaginacao().getTotalRegistros()/50);
		for (int i = 1; i <= numeroDePaginas; i++) {
			paginas.add(i*50);
		}
		return paginas;
	}
	public void setPaginacaoMensagem(ControladorPaginacaoListagem paginacaoMensagem) {
		this.paginacaoMensagem = paginacaoMensagem;
	}
	public void iniciarVisualizacao() {
		long idMensagem = getParameterLong("idMensagem");
		
		getGenericDao().checkExitencia(Mensagem.class, idMensagem);
		mensagem = getGenericDao().findByPrimaryKey(Mensagem.class, idMensagem);
		
		carregarRestricoes(mensagem);
	}
	
	/**
	 * Prepara as variáveis e objetos para o cadastro de uma nova mensagem
	 * @return
	 */
	public void iniciarCadastro() {
//		reset();
		
		Long idMensagem = getParameterLong("idMensagem");
		
		if (ValidatorUtil.isNotEmpty(idMensagem)) {
			Mensagem m = getGenericDao().findByPrimaryKey(Mensagem.class, idMensagem);
			operacaoCadastrar = false;
			iniciarAlteracao(m);
			
			return;
		}
		
		operacaoCadastrar = true;
		mensagem.setListaMTP(new ArrayList<MensagemTipoPapel>());
	}
	
	/**
	 * Prepara as variáveis e objetos para a alteração de uma mensagem
	 * @param m
	 * @return
	 */
	public void iniciarAlteracao(Mensagem m) {
		mensagem = m;
		horaInicio = CalendarUtil.getHoraMinutos(m.getDhInicio());
		if (ValidatorUtil.isNotEmpty(m.getDhFim()))
			horaFim = CalendarUtil.getHoraMinutos(m.getDhFim());
		
		carregarRestricoes(m);
	}
	
	public void carregarRestricoes(Mensagem m) {
		List<RestricaoMensagem> restricoes = new ArrayList<>();
		
		for (MensagemTipoPapel mTP : m.getListaMTP()) {
			tiposPapeisSelecionados.put(mTP.getTipoPapel(), Boolean.TRUE);
			restricoes.addAll(getGenericDao().findByField(RestricaoMensagem.class, "mensagemTipoPapel.id", mTP.getId()));
			
			if (mTP.getTipoPapel().isCoordenadorPrograma())
				programasCoordenador.putAll(getDao(MensagemTipoPapelDao.class).findProgramasByMTP(mTP.getId()));
		}
		
		List<Long> idsIes = new ArrayList<>();
		List<Long> idsAreas = new ArrayList<>();
		
		for (RestricaoMensagem res : restricoes) {
			if (res.getIdIesProReitor() != null)
				idsIes.add(res.getIdIesProReitor());
			else if (res.getIdAreaCordenador() != null)
				idsAreas.add(res.getIdAreaCordenador());
		}
		
		if (ValidatorUtil.isNotEmpty(idsIes))
			instituicoesProReitor = getGenericDao().findByField(InstituicaoEnsino.class, "id", idsIes);
		if (ValidatorUtil.isNotEmpty(idsAreas))
			areasCoordenador = getGenericDao().findByField(AreaAvaliacao.class, "id", idsAreas);
	}
	
	/**
	 * Reponsável por validar se todos os campos obrigatórios foram preenchidos e a consistência dos dados utilizados nos mesmos.
	 * @return
	 */
	public boolean validarCadastro() {
		ListaMensagens erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(mensagem.getTitulo(), "Título", erros);
		ValidatorUtil.validateRequired(mensagem.getDescricao(), "Descrição", erros);
		
		ValidatorUtil.validateMaxCaracteres(mensagem.getTitulo(), 100, "Título", erros);
		ValidatorUtil.validateMaxCaracteres(mensagem.getDescricao(), 4000, "Descrição", erros);
		ValidatorUtil.validateCampoDate(mensagem.getDhInicio(), "Data Inicial", erros);
		ValidatorUtil.validateCampoHoraMinuto("Hora de Início", horaInicio, erros);
		
		if (ValidatorUtil.isNotEmpty(mensagem.getDhFim()) || ValidatorUtil.isNotEmpty(horaFim)) {
			ValidatorUtil.validateCampoDate(mensagem.getDhFim(), "Data Final", erros);
			ValidatorUtil.validateCampoHoraMinuto("Hora de Fim", horaFim, erros);
			ValidatorUtil.validaOrdemTemporalDatas(mensagem.getDhInicio(), mensagem.getDhFim(), true, "Período", erros);
		}
		
		if (!erros.isEmpty()) {
			addMensagens(erros);
			return false;
		}
		
		mensagem.setDhInicio(CalendarUtil.setHoraMinutos(mensagem.getDhInicio(), horaInicio));
		if (ValidatorUtil.isNotEmpty(mensagem.getDhFim()) && ValidatorUtil.isNotEmpty(horaFim))
			mensagem.setDhFim(CalendarUtil.setHoraMinutos(mensagem.getDhFim(), horaFim));
		
		return true;
	}
	
	/**
	 * Responsável por organizar corretamente as listas de novos papeis selecionados e removidos que serão utilizadas na alteração de uma mensagem.
	 */
	public void organizarListasCadastro() {
		for (Map.Entry<TipoPapelPessoa, Boolean> entry : tiposPapeisSelecionados.entrySet()) {
			boolean jaCadastrado = false;
			
			if (entry.getValue()) {
				for (MensagemTipoPapel mensagemTP : mensagem.getListaMTP()) {
					if (mensagemTP.getTipoPapel().equals(entry.getKey())) {
						jaCadastrado = true;
						break;
					}
				}
				
				MensagemTipoPapel mTP = new MensagemTipoPapel();
				mTP.setTipoPapel(entry.getKey());
				mTP.setMensagem(mensagem);
				
				if (!mensagem.getListaMTP().contains(mTP) && jaCadastrado == false)
					mensagem.getListaMTP().add(mTP);
			} else {
				for (MensagemTipoPapel mtp : mensagem.getListaMTP()) {
					if (mtp.getTipoPapel().getId() == entry.getKey().getId()) {
						mensagem.getListaMTP().remove(mtp);
						break;
					}
				}
			}
		}
		
	}
	
	private void adicionarRestricoes() {
		
		for (MensagemTipoPapel mtp : mensagem.getListaMTP()) {
			mtp.setRestricoes(new ArrayList<RestricaoMensagem>());
			
			if (mtp.getTipoPapel().isProReitor() && (ValidatorUtil.isNotEmpty(instituicoesProReitor) || ValidatorUtil.isNotEmpty(listaSiglasIes))) {
				if(ValidatorUtil.isNotEmpty(listaSiglasIes)) {
					String[] siglas = listaSiglasIes.split(";");
					
					for(int i =0; i < siglas.length; i++) {
						siglas[i] = siglas[i].toUpperCase().trim();
					}
					
					instituicoesProReitor.addAll(getDao(InstituicaoEnsinoDao.class).findBySiglaInstituicaoEnsino(Arrays.asList(siglas)));
				}
				
				for (InstituicaoEnsino ies : instituicoesProReitor) {
					RestricaoMensagem res = new RestricaoMensagem();
					res.setIdIesProReitor(ies.getId());
					mtp.getRestricoes().add(res);
				}				
			}
			
			if (mtp.getTipoPapel().isCoordenadorArea() && ValidatorUtil.isNotEmpty(areasCoordenador)) {
				for (AreaAvaliacao area : areasCoordenador) {
					RestricaoMensagem res = new RestricaoMensagem();
					res.setIdAreaCordenador(area.getId());
					mtp.getRestricoes().add(res);
				}
			}
			
			
			if (mtp.getTipoPapel().isCoordenadorPrograma() && (ValidatorUtil.isNotEmpty(programasCoordenador) || ValidatorUtil.isNotEmpty(listCodigoPpg))) {
				if(ValidatorUtil.isNotEmpty(listCodigoPpg)) {
					String[] codigos = listCodigoPpg.split(";");
					List<ProgramaAdapter> programas = BeanUtil.getBean(IProgramaDao.class).findByCodigo(Arrays.asList(codigos));
					
					for (ProgramaAdapter ppg : programas) {
						RestricaoMensagem res = new RestricaoMensagem();
						res.setIdProgramaCoordenador(ppg.getId());
						mtp.getRestricoes().add(res);
					}
				}
				
				for (Long idProg : programasCoordenador.keySet()) {
					RestricaoMensagem res = new RestricaoMensagem();
					res.setIdProgramaCoordenador(idProg);
					mtp.getRestricoes().add(res);
				}
			}
			
		}
		
	}
	
	/**
	 * Método responsável por chamar as validações e enviar ao processador as mensagens necessárias para o cadastro ou alteração de uma mensagem.
	 * @return
	 * @throws Exception
	 */
	public String cadastrar() throws Exception {
		if (!validarCadastro())
			return null;
		
		organizarListasCadastro();
		
		adicionarRestricoes();
		
		try {
			processadorMensagem.cadastrar(mensagem);
			processadorMensagemTP.cadastrar(mensagem.getListaMTP());
		} catch (Exception e) {
			throw new Exception(e);
		}
		
		if(operacaoCadastrar)
			addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Mensagem Interna");
		else
			addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Mensagem Interna");
			
		return redirect(LISTAGEM);
	}
	
	/**
	 * Método responsável por realizar a remoção de uma mensagem com os tipos papeis associados a mesma.
	 * @param m
	 * @return
	 * @throws Exception
	 */
	public void remover(Mensagem m) throws Exception {
		try {
			processadorMensagemTP.excluir(m.getListaMTP());
			processadorMensagem.excluir(m);
		} catch (Exception e) {
			throw new Exception(e);
		}
		
		addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Mensagem Interna");
		carregarDadosListagem();
	}
	
	public String cancelar() {
		return super.cancelar();
	}
	
	public String selecionaIesProReitorModal() throws DAOException {
		return null;
	}
	
	public String selecionaAreasCoordenadorModal() throws DAOException {
		return null;
	}
	
	public String selecionaProgramasCoordenadorModal() throws DAOException {
		return null;
	}
	
	public void adicionarIesProReitor(AjaxBehaviorEvent ev) {
		
		ListaMensagens listaErros = new ListaMensagens();
		
		if (ValidatorUtil.isEmpty(iesProReitorAdicionar))
			listaErros.addErro("Para adicionar uma Instituição de Ensino é necessário que ela seja selecionada.");
		else {
			for (InstituicaoEnsino ies : instituicoesProReitor) {
				if (ies.getId() == iesProReitorAdicionar.getId())
					listaErros.addErro("A Instituição de Ensino selecionada já foi adicionada à lista.");
			}
		}
		
		if (!listaErros.isEmpty()) {
			ListaMensagemUtil.addMensagens(ev.getComponent().getParent().getClientId(), listaErros);
			return;			
		}
				
		instituicoesProReitor.add(iesProReitorAdicionar);
		iesProReitorAdicionar = new InstituicaoEnsino();
	}
	
	public void adicionarLinkDescricao(AjaxBehaviorEvent ev) {
		ListaMensagens listaErros = new ListaMensagens();
		
		if (ValidatorUtil.isEmpty(addLinkEndereco))
			listaErros.addErro("O endereço do link é obrigatório");
		
		if (!listaErros.isEmpty()) {
			ListaMensagemUtil.addMensagens(ev.getComponent().getParent().getClientId(), listaErros);
			return;
		}
		
		String mensagemNova = mensagem.getDescricao().trim();
		mensagemNova += " <a target=\"blank\" href=\"" + (this.addLinkEndereco.startsWith("http://") || this.addLinkEndereco.startsWith("https://") ? "" : "http://") + this.addLinkEndereco + "\">";
		mensagemNova += (ValidatorUtil.isEmpty(addLinkDescricao) ? addLinkEndereco : addLinkDescricao);
		mensagemNova += "</a>";
		
		mensagem.setDescricao(mensagemNova);
		
		ListaMensagemUtil.addMensagemSucesso(ev.getComponent().getParent().getClientId(), "Link adicionado com sucesso!");
		
		this.addLinkEndereco = null;
		this.addLinkDescricao = null;
	}
	
	public void adicionarAreaCoordenador(AjaxBehaviorEvent ev) {
		
		ListaMensagens listaErros = new ListaMensagens();
		
		if (ValidatorUtil.isEmpty(areaCoordenadorAdicionar))
			listaErros.addErro("Para adicionar uma Área de Avaliação é necessário que ela seja selecionada.");
		else {
			for (AreaAvaliacao area : areasCoordenador) {
				if (area.getId() == areaCoordenadorAdicionar.getId())
					listaErros.addErro("A Área de Avaliação selecionada já foi adicionada à lista.");
			}
		}
		
		if (!listaErros.isEmpty()) {
			ListaMensagemUtil.addMensagens(ev.getComponent().getParent().getClientId(), listaErros);
			return;			
		}
				
		areasCoordenador.add(getGenericDao().findByPrimaryKey(areaCoordenadorAdicionar));
		areaCoordenadorAdicionar = new AreaAvaliacao();
	}
	
	public void adicionarProgramaCoordenador(AjaxBehaviorEvent ev) {
		
		ListaMensagens listaErros = new ListaMensagens();
		
		if (ValidatorUtil.isEmpty(idProgramaCoordenadorAdicionar) || ValidatorUtil.isEmpty(nomeProgramaCoordenadorAdicionar))
			listaErros.addErro("Para adicionar um Programa é necessário que ele seja selecionado.");
		else if (programasCoordenador.containsKey(idProgramaCoordenadorAdicionar))
			listaErros.addErro("O Programa selecionado já foi adicionado à lista.");
		
		if (!listaErros.isEmpty()) {
			ListaMensagemUtil.addMensagens(ev.getComponent().getParent().getClientId(), listaErros);
			return;			
		}
				
		programasCoordenador.put(idProgramaCoordenadorAdicionar, nomeProgramaCoordenadorAdicionar);
		idProgramaCoordenadorAdicionar = 0l;
		nomeProgramaCoordenadorAdicionar = "";
	}
	
	public void removerIesProReitor() {
		int index = getParameterInt("index");
		
		instituicoesProReitor.remove(index);
	}
	
	public void removerAllIesProReitor() {
		
		instituicoesProReitor = new ArrayList<>();
	}
	
	public void removerAreaCoordenador() {
		int index = getParameterInt("index");
		
		areasCoordenador.remove(index);
	}
	
	public void removerAllAreaCoordenador() {
		
		areasCoordenador = new ArrayList<>();
	}
	
	public void removerProgramaCoordenador() {
		Long id = getParameterLong("id");
		
		programasCoordenador.remove(id);
	}
	
	public void removerAllProgramasCoordenador() {
		
		programasCoordenador = new HashMap<>();
	}
	
	public boolean isPermiteRestricao(TipoPapelPessoa tpp) {
		return  tpp != null && (
					tpp.isCoordenadorArea() ||
					tpp.isCoordenadorPrograma() ||
					tpp.isProReitor());
	}
	
	/**
	 * Retorna a lista de tipos papeis que serão utilizadas no caso de uso.
	 * @return
	 * @throws DAOException
	 */
	public List<TipoPapelPessoa> getListaTipoPapel() throws DAOException {
		List<Long> listaIdsTipoPapel = new ArrayList<Long>();
		
		/* Como não existe Papel CTC, é utilizado o Tipo Papel Representante Área para referenciar o mesmo. */
		listaIdsTipoPapel.add(TipoPapelPessoa.REPRESENTANTE_AREA);
		listaIdsTipoPapel.add(TipoPapelPessoa.CONSULTOR);
		listaIdsTipoPapel.add(TipoPapelPessoa.TIPO_AGENCIA_FOMENTO);
		listaIdsTipoPapel.add(TipoPapelPessoa.TIPO_PAPEL_PRO_REITOR);
		listaIdsTipoPapel.add(TipoPapelPessoa.TIPO_PAPEL_GESTOR_CAPES);
		listaIdsTipoPapel.add(TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_AREA);
		listaIdsTipoPapel.add(TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA);
		
		listaTipoPapel = getDao(TipoPapelPessoaDao.class).findTiposPapeisById(listaIdsTipoPapel);
		
		return listaTipoPapel;
	}

	public String getDescricaoBotao() {
		if (ValidatorUtil.isEmpty(mensagem))
			return "Cadastrar";
		return "Alterar";
	}
	
	public boolean isCheckTitulo() {
		return checkTitulo;
	}

	public void setCheckTitulo(boolean checkTitulo) {
		this.checkTitulo = checkTitulo;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public Mensagem getMensagem() {
		return mensagem;
	}

	public void setMensagem(Mensagem mensagem) {
		this.mensagem = mensagem;
	}

	public String getHoraInicio() {
		return horaInicio;
	}

	public void setHoraInicio(String horaInicio) {
		this.horaInicio = horaInicio;
	}

	public String getHoraFim() {
		return horaFim;
	}

	public void setHoraFim(String horaFim) {
		this.horaFim = horaFim;
	}

	public Map<TipoPapelPessoa, Boolean> getTiposPapeisSelecionados() {
		return tiposPapeisSelecionados;
	}

	public void setTiposPapeisSelecionados(Map<TipoPapelPessoa, Boolean> tiposPapeisSelecionados) {
		this.tiposPapeisSelecionados = tiposPapeisSelecionados;
	}

	public String getTituloConsulta() {
		return tituloConsulta;
	}

	public void setTituloConsulta(String tituloConsulta) {
		this.tituloConsulta = tituloConsulta;
	}

	public List<Long> getListaIdsTipoPapelConsulta() {
		return listaIdsTipoPapelConsulta;
	}

	public void setListaIdsTipoPapelConsulta(List<Long> listaIdsTipoPapelConsulta) {
		this.listaIdsTipoPapelConsulta = listaIdsTipoPapelConsulta;
	}

	public List<Mensagem> getListaMensagem() {
		return listaMensagem;
	}

	public void setListaMensagem(List<Mensagem> listaMensagem) {
		this.listaMensagem = listaMensagem;
	}

	public List<Mensagem> getListaMensagemInterna() {
		return listaMensagemInterna;
	}

	public void setListaMensagemInterna(List<Mensagem> listaMensagemInterna) {
		this.listaMensagemInterna = listaMensagemInterna;
	}
	
	public boolean isOperacaoCadastrar() {
		if (ValidatorUtil.isEmpty(mensagem))
			operacaoCadastrar = true;
		return operacaoCadastrar;
	}

	public void setOperacaoCadastrar(boolean operacaoCadastrar) {
		this.operacaoCadastrar = operacaoCadastrar;
	}

	public void setListaTipoPapel(List<TipoPapelPessoa> listaTipoPapel) {
		this.listaTipoPapel = listaTipoPapel;
	}
	
	public Map<Long, String> getProgramasCoordenador() {
		return programasCoordenador;
	}

	public void setProgramasCoordenador(Map<Long, String> programasCoordenador) {
		this.programasCoordenador = programasCoordenador;
	}

	public Long getIdProgramaCoordenadorAdicionar() {
		return idProgramaCoordenadorAdicionar;
	}

	public void setIdProgramaCoordenadorAdicionar(Long idProgramaCoordenadorAdicionar) {
		this.idProgramaCoordenadorAdicionar = idProgramaCoordenadorAdicionar;
	}

	public String getNomeProgramaCoordenadorAdicionar() {
		return nomeProgramaCoordenadorAdicionar;
	}

	public void setNomeProgramaCoordenadorAdicionar(String nomeProgramaCoordenadorAdicionar) {
		this.nomeProgramaCoordenadorAdicionar = nomeProgramaCoordenadorAdicionar;
	}

	public List<InstituicaoEnsino> getInstituicoesProReitor() {
		return instituicoesProReitor;
	}

	public void setInstituicoesProReitor(List<InstituicaoEnsino> instituicoesProReitor) {
		this.instituicoesProReitor = instituicoesProReitor;
	}

	public List<AreaAvaliacao> getAreasCoordenador() {
		return areasCoordenador;
	}

	public void setAreasCoordenador(List<AreaAvaliacao> areasCoordenador) {
		this.areasCoordenador = areasCoordenador;
	}
	public InstituicaoEnsino getIesProReitorAdicionar() {
		return iesProReitorAdicionar;
	}

	public void setIesProReitorAdicionar(InstituicaoEnsino iesProReitorAdicionar) {
		this.iesProReitorAdicionar = iesProReitorAdicionar;
	}

	public AreaAvaliacao getAreaCoordenadorAdicionar() {
		return areaCoordenadorAdicionar;
	}

	public void setAreaCoordenadorAdicionar(AreaAvaliacao areaCoordenadorAdicionar) {
		this.areaCoordenadorAdicionar = areaCoordenadorAdicionar;
	}

	public String getAddLinkEndereco() {
		return addLinkEndereco;
	}

	public void setAddLinkEndereco(String addLinkEndereco) {
		this.addLinkEndereco = addLinkEndereco;
	}

	public String getAddLinkDescricao() {
		return addLinkDescricao;
	}

	public void setAddLinkDescricao(String addLinkDescricao) {
		this.addLinkDescricao = addLinkDescricao;
	}

	public String getListCodigoPpg() {
		return listCodigoPpg;
	}

	public void setListCodigoPpg(String listCodigoPpg) {
		this.listCodigoPpg = listCodigoPpg;
	}

	public String getListaSiglasIes() {
		return listaSiglasIes;
	}

	public void setListaSiglasIes(String listaSiglasIes) {
		this.listaSiglasIes = listaSiglasIes;
	}


	public int getItensPorPagina() {
		return itensPorPagina;
	}

	public void setItensPorPagina(int itensPorPagina) throws DAOException {
		this.itensPorPagina = itensPorPagina;
		carregarDadosListagem();
	}
}