package br.gov.capes.sucupira.classificacao_producao.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.context.FacesContext;
import javax.faces.model.SelectItem;
import javax.faces.model.SelectItemGroup;
import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang.StringUtils;
import org.richfaces.event.DropEvent;

import com.google.gson.Gson;

import br.gov.capes.arq.componente.util.ComboBoxUtil;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.IBaseMBean;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.mensagem.ListaMensagemUtil;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.negocio.IProcessador;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaInstituicaoEnsinoAdapter;
import br.gov.capes.sucupira.classificacao_producao.dao.EventoIndicacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dao.IndicacaoDestaqueProducaoDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoAno;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoSubtipo;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueProducao;
import br.gov.capes.sucupira.classificacao_producao.dto.FiltroIndicacaoCicloAvaliativoDto;
import br.gov.capes.sucupira.classificacao_producao.dto.IndicacaoDestaqueProducaoDto;
import br.gov.capes.sucupira.classificacao_producao.dto.ProducaoListagemDto;
import br.gov.capes.sucupira.classificacao_producao.executor.AddContextoExecutor;
import br.gov.capes.sucupira.classificacao_producao.executor.AddContextoObserver;
import br.gov.capes.sucupira.classificacao_producao.negocio.IProcessadorIndicacaoOrdenacao;
import br.gov.capes.sucupira.coletaonline.dao.SubtipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.gestaoppg.dao.ClientelaDetalhePeriodoDao;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dao.MigracaoProgramaDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddProducaoDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddContexto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupirabase.jsf.PortalColetaOnlineMBean;
import br.gov.capes.sucupirabase.jsf.componente.TabButtonMBean;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaUtil;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;

@SucupiraScoped
public class FormularioIndicacaoCicloAvaliativoMBean implements TabButtonMBean, IBaseMBean<IndicacaoDestaqueProducaoDto> {

	private static final String TRANSACAO = "sucupira_indicacaoCicloAvaliativo_gerenciar";
	
	private static final String FORM = "/classificacao_producao/indicacao_trabalho_conclusao/formIndicacaoDestaqueTrabalhoConclusao.xhtml";
	
	private static final String FORM_JUSTIFICATIVA = "/classificacao_producao/indicacao_ciclo_avaliativo/formJustificativaIndicacaoCicloAvaliativo.xhtml";
	
	private ProgramaInstituicaoEnsinoAdapter programaIes;
	
	private EventoIndicacaoDestaque evento;
	
	private List<EventoIndicacaoAno> anos;
	
	private List<EventoIndicacaoSubtipo> subtipos;
	
	private List<SubtipoProducao> allSubtipo;
	
	private List<TipoProducao> allTipo;
	
	private List<AddProducao> producoes;
	
	private List<IndicacaoDestaqueProducao> indicados;
	
	private boolean checkAnoBase;
	private List<Integer> anoBase;
	
	private boolean checkTitulo;
	private String titulo;
	
	private boolean checkAutor;
	private String autor;
	
	private boolean checkTipoProducao;
	private List<Long> tipoProducao;
	
	private boolean checkSubtipo;
	private List<Long> subtipo;
	
	private boolean checkArea;
	private Long areaConcentracao;
	
	private boolean checkLinha;
	private Long linhaPesquisa;
	
	private boolean checkProjeto;
	private Long projetoPesquisa;
	
	private AddContextoObserver observer;
	
	@Inject
	private InfoUsuarioBean infoUsuario;
	
	@Inject
	private IndicacaoDestaqueProducaoDao dao;

	@Inject
	private EventoIndicacaoDestaqueDao daoEvento;
	
	@Inject
	private TipoProducaoDao daoTipo;
	
	@Inject
	private SubtipoProducaoDao daoSubtipo;
	
	@Inject
	private AddProducaoDao daoAddProducao;
	
	@Inject
	private IndicacaoProducaoCicloAvaliativoMBean indicacaoMBean;
	
	@Inject
	private PortalColetaOnlineMBean portalColetaMBean;
	
	@Inject
	private ControladorPaginacaoListagem controladorPaginacao;
	
	@Inject
	private ControladorPaginacaoListagem controladorPaginacaoIndicados;
	
	@Inject
	private ClientelaDetalhePeriodoDao clientelaDao;
	
	@EJB(beanName="ProcessadorIndicacaoDestaqueProducao")
	private IProcessador<IndicacaoDestaqueProducaoDto> processador;
	
	@EJB(beanName="ProcessadorIndicacaoDestaqueProducao")
	private IProcessadorIndicacaoOrdenacao<IndicacaoDestaqueProducaoDto> processadorOrdenacao;
	
	private String filtroAplicado;
	private FiltroIndicacaoCicloAvaliativoDto filtroCicloAvaliativoDto;
	
	private List<Long> programasOrigemMigracao;

	@Inject
	private MigracaoProgramaDao migracaoProgramaDao;
	
	private List<ProducaoListagemDto> trabalhos;
	
	@PostConstruct
	public void init() throws NegocioException {

		SegurancaUtil.checkTransaction(TRANSACAO, infoUsuario.getUsuario());
		
		HttpServletRequest req = (HttpServletRequest) FacesContext.getCurrentInstance().getExternalContext().getRequest();
		
		setFiltroAplicado(req.getParameter("filtroAplicado"));

		programaIes = portalColetaMBean.getProgramaIes();
		if (ValidatorUtil.isEmpty(programaIes)
				|| ValidatorUtil.isEmpty(programaIes.getPrograma())
				|| ValidatorUtil.isEmpty(programaIes.getInstituicaoEnsino())) {
			ListaMensagemUtil.addMensagemErro("É necessário selecionar um Programa de Pós-Graduação para acessar a funcionalidade");
			try {
				FacesContext.getCurrentInstance().getExternalContext().redirect(req.getContextPath() + portalColetaMBean.getModuloObjAtual().getPagina() + ".jsf");
			} catch (IOException e) {
				throw new NegocioException("Ocorreu um erro no redirecionamento da página.");
			}
		}
		
		programasOrigemMigracao = migracaoProgramaDao.findProgramaOrigemByDestino(programaIes.getPrograma().getId());

		if (!programaIes.getPrincipal()) {
			try {
				ListaMensagemUtil.addMensagemErro("Somente o coordenador da IES principal poderá indicar as produções do ciclo avaliativo de destaque.");
				FacesContext.getCurrentInstance().getExternalContext().redirect(req.getContextPath() + portalColetaMBean.getModuloObjAtual().getPagina() + ".jsf");
			} catch (IOException e) {
				throw new NegocioException("Ocorreu um erro no redirecionamento da página.");
			}
		}
		
		long eventoId = indicacaoMBean.getAbaAtual();
		
		allSubtipo = daoSubtipo.findAll();
		allTipo = daoTipo.findAtivos();
		controladorPaginacaoIndicados.setPaginacao(new PaginacaoListagem(1));
		observer = new AddContextoObserver();
		if (eventoId > 0) {
			evento = daoEvento.findByPrimaryKey(EventoIndicacaoDestaque.class, eventoId);
			anos = daoEvento.findEventoIndicacaoAnoByEventoIndicacaoId(eventoId);
			subtipos = daoEvento.findEventoIndicacaoSubtipoByEventoIndicacaoId(eventoId);

			carregaAddContexto();

			carregaDadosIndicados();

			if(StringUtils.isNotBlank(this.filtroAplicado))
				carregaDados();

		} else {
			evento = new EventoIndicacaoDestaque();
		}
	}

	public void carregaAddContexto() {
		observer = new AddContextoObserver();
		
		AddContextoExecutor addExecutor = BeanUtil.getBean(AddContextoExecutor.class);
		addExecutor.setProgramaId(programaIes.getPrograma().getId());
		addExecutor.setIesId(programaIes.getInstituicaoEnsino().getId());
		addExecutor.setAnos(getAnosEvento());
		addExecutor.setObserver(observer);
		
		ExecutorService executorService = Executors.newCachedThreadPool();
		executorService.execute(addExecutor);
		executorService.shutdown();
	}

	private List<Integer> getAnosEvento() {
		List<Integer> anosBase = new ArrayList<Integer>();
		if (ValidatorUtil.isNotEmpty(anos)) {
			for (EventoIndicacaoAno ano : anos) {
				anosBase.add(ano.getAnoBase());
			}
		}
		return anosBase;
	}
	
	private List<Long> getSubtiposEventos(){
		List<Long> subtiposId = new ArrayList<Long>();
		if (ValidatorUtil.isNotEmpty(subtipos)) {
			for (EventoIndicacaoSubtipo subtpEvento : subtipos) {
				subtiposId.add(subtpEvento.getSubtipoProducao().getId());
			}
		}
		return subtiposId;
	}

	public String consulta() {
		controladorPaginacao.setPaginacao(new PaginacaoListagem(1));
		
		ListaMensagens erros = new ListaMensagens();
		
		if (checkAnoBase)
			ValidatorUtil.validateRequiredFiltroBusca(anoBase, "Ano-base", erros);
		
		if (checkTitulo)
			ValidatorUtil.validateRequiredFiltroBusca(titulo, "Título", erros);
		
		if (checkAutor)
			ValidatorUtil.validateRequiredFiltroBusca(autor, "Autor", erros);
		
		if (checkTipoProducao)
			ValidatorUtil.validateRequiredFiltroBusca(tipoProducao, "Tipo de Produção", erros);
		
		if (checkSubtipo)
			ValidatorUtil.validateRequiredFiltroBusca(subtipo, "Subtipo de Produção", erros);
		
		if (checkArea)
			ValidatorUtil.validateRequiredFiltroBusca(areaConcentracao, "Área de Concentração", erros);
		
		if (checkLinha)
			ValidatorUtil.validateRequiredFiltroBusca(linhaPesquisa, "Linha de Pesquisa", erros);
		
		if (checkProjeto)
			ValidatorUtil.validateRequiredFiltroBusca(projetoPesquisa, "Projeto de Pesquisa", erros);
		
		if (!erros.isEmpty()) {
			ListaMensagemUtil.addMensagens(erros);
			return null;
		}
		
		carregaDados();
		
		if (producoes.isEmpty()) {
			ListaMensagemUtil.addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		return null;
	}
	
	public void carregaDados() {
		
		List<Long> addProducaoExclusao = new ArrayList<Long>();
		for (IndicacaoDestaqueProducao indicado : indicados) {
			addProducaoExclusao.add(indicado.getAddProducao().getId());
		}

		if(StringUtils.isNotBlank(this.filtroAplicado)) {
			atualizaFiltrosRetorno();
		}
			
		producoes = daoAddProducao.findProducaoByProgramaInstituicaoAnoBase(
			programaIes.getPrograma().getId(), 
			programasOrigemMigracao,
			programaIes.getPrincipal() ? 0 : programaIes.getInstituicaoEnsino().getId(),  
			checkAnoBase ? anoBase : getAnosEvento(), 
			checkTitulo ? titulo : null, 
			checkAutor ? autor : null, 
			checkTipoProducao ? tipoProducao : getTipoProducao(), 
			checkSubtipo ? subtipo : getSubtiposEventos(), 
			checkArea ? areaConcentracao : 0, 
			checkLinha ? linhaPesquisa : 0, 
			checkProjeto ? projetoPesquisa : 0, 
			addProducaoExclusao, 
			controladorPaginacao.getPaginacao());
		
		filtrosAplicados();
	}
	
	public void carregaDadosIndicados() {
		
		indicados = dao.findGeral(evento.getId(), 
				programaIes.getPrograma().getId(), 
				programasOrigemMigracao,
				programaIes.getPrincipal() ? 0 : programaIes.getInstituicaoEnsino().getId(), 
				0, 
				null, null, null, null, null, 0, 0, 0, controladorPaginacaoIndicados.getPaginacao());
		
		Collections.sort(indicados);
		
	}
	
	public String removeIndicacao(long indicacaoId) throws NegocioException {
		IndicacaoDestaqueProducaoDto dto = new IndicacaoDestaqueProducaoDto();
		dto.setId(indicacaoId);
		dto.setProgramaIes(programaIes);
		processador.remove(dto);
		
		carregaDadosIndicados();
		
		ListaMensagemUtil.addMensagemSucesso(String.format(MensagensArquitetura.REMOVIDO_COM_SUCESSO,"Indicação de Produções do Ciclo Avaliativo"));
		return null;
	}
	
	public void moverParaCima(long indicacaoId) throws NegocioException {
		IndicacaoDestaqueProducaoDto dto = new IndicacaoDestaqueProducaoDto();
		dto.setId(indicacaoId);
		processadorOrdenacao.moveParaCima(dto);
		
		carregaDadosIndicados();
		
	}
	
	public void moverParaBaixo(long indicacaoId) throws NegocioException {
		IndicacaoDestaqueProducaoDto dto = new IndicacaoDestaqueProducaoDto();
		dto.setId(indicacaoId);
		processadorOrdenacao.moveParaBaixo(dto);
		
		carregaDadosIndicados();
		
	}
	
	public void reordenaIndicacoes(DropEvent e) throws NegocioException{
		Integer origem = (Integer) e.getDragValue();
		Integer destino = (Integer) e.getDropValue();
		
		IndicacaoDestaqueProducaoDto dto = null;
		for (IndicacaoDestaqueProducao indicacao : indicados) {
			if (indicacao.getNumeroOrdem().equals(origem)) {
				dto = new IndicacaoDestaqueProducaoDto();
				dto.setId(indicacao.getId());
				break;
			}
		}
		
		if (dto != null) {
			processadorOrdenacao.moveDePara(dto, destino);
			
			carregaDadosIndicados();
		}
		
	}
	
	@Override
	public boolean valida() {
		return false;
	}

	@Override
	public String iniciaAba() {
		return FORM;
	}

	@Override
	public void carregaObj() {
		// Auto-generated interface method
	}

	public List<SelectItem> getAnos(){
		List<Integer> anosCombo = new ArrayList<Integer>();
		
		if (ValidatorUtil.isNotEmpty(anos)) {
			for (EventoIndicacaoAno ano : anos) {
				anosCombo.add(ano.getAnoBase());
			}
		}
		
		return ComboBoxUtil.toSelectItens(anosCombo);
	}
	
	public List<SelectItem> getSubtipos(){
		
		Map<Long,SelectItemGroup> grupos  = new HashMap<Long,SelectItemGroup>();
		
		if (ValidatorUtil.isNotEmpty(subtipos)) {			
			for (EventoIndicacaoSubtipo eventoSubtp : subtipos) {
				for (SubtipoProducao subtp : allSubtipo) {
					if (subtp.getId() == eventoSubtp.getSubtipoProducao().getId()) {
						
						boolean tipoDoSubtipoSelecionado = ValidatorUtil.isEmpty(tipoProducao);
						if (!tipoDoSubtipoSelecionado) {
							for (Object t : tipoProducao) {
								if (Long.parseLong(t.toString()) == subtp.getTipo().getId())
									tipoDoSubtipoSelecionado = true;
							}
						}
						if (tipoDoSubtipoSelecionado) {
							
							if (!grupos.containsKey(subtp.getTipo().getId()))
								grupos.put(subtp.getTipo().getId(), new SelectItemGroup(subtp.getTipo().getNome()));
							
							List<SelectItem> itens = new ArrayList<SelectItem>();
							
							if (grupos.get(subtp.getTipo().getId()).getSelectItems() != null) {
								itens.addAll(Arrays.asList(grupos.get(subtp.getTipo().getId()).getSelectItems()));
							}
							
							itens.add(new SelectItem(subtp.getId(), subtp.getNome()));
							Collections.sort(itens,new Comparator<SelectItem>() {
								
								@Override
								public int compare(SelectItem o1, SelectItem o2) {
									return o1.getLabel().compareToIgnoreCase(o2.getLabel());
								}
							});
							grupos.get(subtp.getTipo().getId()).setSelectItems(itens.toArray(new SelectItem[itens.size()]));
							break;
						}
					}
				}
			}
		}
		
		List<SelectItem> select = new ArrayList<SelectItem>();
		for (Entry<Long,SelectItemGroup> pares : grupos.entrySet()) {
			select.add(pares.getValue());
		}
		return select;
	}
	
	public List<SelectItem> getTipos(){
		
		Map<Long, TipoProducao> mapCombo = new HashMap<>();
		
		if (ValidatorUtil.isNotEmpty(subtipos)) {
			for (EventoIndicacaoSubtipo eventoSubtp : subtipos) {
				for (TipoProducao tipo : allTipo) {
					if (tipo.getId() == eventoSubtp.getTipoProducao().getId() && !mapCombo.containsKey(tipo.getId())) {
						mapCombo.put(tipo.getId(), tipo);
					}
				}
			}
		}
		
		List<TipoProducao> tiposCombo = new ArrayList<>(mapCombo.values());
		
		Collections.sort(tiposCombo, new Comparator<TipoProducao>() {

			@Override
			public int compare(TipoProducao o1, TipoProducao o2) {
				return o1.getNome().compareToIgnoreCase(o2.getNome());
			}
		});
		
		return ComboBoxUtil.toSelectItens(tiposCombo, "id", "nome");
		
	}
	

	
	public List<SelectItem> getAreasConcentracao(){
		List<AreaConcentracaoPrograma> areasCombo = new ArrayList<AreaConcentracaoPrograma>();
		
		if (observer != null &&  ValidatorUtil.isNotEmpty(observer.getAllContexto())) {
			for (AddContexto area : observer.getAllContexto()) {
				if (ValidatorUtil.isNotEmpty(area.getIdAreaConcentracao())) {					
					AreaConcentracaoPrograma areaC = new AreaConcentracaoPrograma();
					areaC.setId(area.getIdAreaConcentracao());
					areaC.setNome(area.getNomeAreaConcentracao());
					if (!areasCombo.contains(areaC)) {
						areasCombo.add(areaC);
					}
				}
			}
			Collections.sort(areasCombo, new Comparator<AreaConcentracaoPrograma>() {

				@Override
				public int compare(AreaConcentracaoPrograma o1, AreaConcentracaoPrograma o2) {
					return o1.getNome().compareToIgnoreCase(o2.getNome());
				}
			});
		}
		
		return ComboBoxUtil.toSelectItens(areasCombo, "id", "nome");
	}
	
	public List<SelectItem> getLinhasPesquisa(){
		List<LinhaPesquisa> linhasCombo = new ArrayList<LinhaPesquisa>();
		
		if (observer != null &&  ValidatorUtil.isNotEmpty(observer.getAllContexto())) {
			for (AddContexto linha : observer.getAllContexto()) {
				if (ValidatorUtil.isNotEmpty(linha.getIdLinhaPesquisa())) {					
					LinhaPesquisa linhaP = new LinhaPesquisa();
					linhaP.setId(linha.getIdLinhaPesquisa());
					linhaP.setNome(linha.getNomeLinhaPesquisa());
					linhaP.setAreaConcentracaoPrograma(new AreaConcentracaoPrograma(linha.getIdAreaConcentracao()));
					
					if (!checkArea || (checkArea && this.areaConcentracao.equals(linha.getIdAreaConcentracao()))) {
						if (!linhasCombo.contains(linhaP)) {
							linhasCombo.add(linhaP);
						}
					}
				}
				
			}
			
			Collections.sort(linhasCombo, new Comparator<LinhaPesquisa>() {

				@Override
				public int compare(LinhaPesquisa o1, LinhaPesquisa o2) {
					return o1.getNome().compareToIgnoreCase(o2.getNome());
				}
			});
		}
		
		return ComboBoxUtil.toSelectItens(linhasCombo, "id", "nome");
	}
	
	public List<SelectItem> getProjetosPesquisa(){
		List<ProjetoPesquisa> projetosCombo = new ArrayList<ProjetoPesquisa>();
		
		if (observer != null &&  ValidatorUtil.isNotEmpty(observer.getAllContexto())) {
			for (AddContexto projeto : observer.getAllContexto()) {
				if (ValidatorUtil.isNotEmpty(projeto.getIdProjeto())) {
					ProjetoPesquisa projetoP = new ProjetoPesquisa();
					projetoP.setId(projeto.getIdProjeto());
					projetoP.setNome(projeto.getNomeProjeto());
					if (!projetosCombo.contains(projetoP)) {
						projetosCombo.add(projetoP);
					}
				}
			}
			
			Collections.sort(projetosCombo,new Comparator<ProjetoPesquisa>() {

				@Override
				public int compare(ProjetoPesquisa o1, ProjetoPesquisa o2) {
					return o1.getNome().compareToIgnoreCase(o2.getNome());
				}
			});
		}
		
		return ComboBoxUtil.toSelectItens(projetosCombo, "id", "nome");
	}
	
	public String entrarFormJustificativa() {
		
		HttpServletRequest request = (HttpServletRequest) FacesContext.getCurrentInstance()
				.getExternalContext().getRequest();
		
		String idAddProducao = request.getParameter("producao");
				
		if (clientelaDao.isClientelaDeProducaoVigente(Long.parseLong(idAddProducao))){
			ListaMensagemUtil.addMensagemErro(String.format(MensagensArquitetura.INDICACAO_COLETA_ABERTO, "destacadas produções do ciclo avaliativo"));
			return null;
		}
		
		return FORM_JUSTIFICATIVA;
	}
	
	public List<AddProducao> getProducoes() {
		return producoes;
	}

	public void setProducoes(List<AddProducao> producoes) {
		this.producoes = producoes;
	}

	public ControladorPaginacaoListagem getControladorPaginacao() {
		return controladorPaginacao;
	}

	public void setControladorPaginacao(ControladorPaginacaoListagem controladorPaginacao) {
		this.controladorPaginacao = controladorPaginacao;
	}

	public EventoIndicacaoDestaque getEvento() {
		return evento;
	}

	public void setEvento(EventoIndicacaoDestaque evento) {
		this.evento = evento;
	}

	public List<Integer> getAnoBase() {
		return anoBase;
	}

	public void setAnoBase(List<Integer> anoBase) {
		this.anoBase = anoBase;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getAutor() {
		return autor;
	}

	public void setAutor(String autor) {
		this.autor = autor;
	}

	public List<Long> getSubtipo() {
		return subtipo;
	}

	public void setSubtipo(List<Long> subtipo) {
		this.subtipo = subtipo;
	}

	public Long getAreaConcentracao() {
		return areaConcentracao;
	}

	public void setAreaConcentracao(Long areaConcentracao) {
		this.areaConcentracao = areaConcentracao;
	}

	public Long getLinhaPesquisa() {
		return linhaPesquisa;
	}

	public void setLinhaPesquisa(Long linhaPesquisa) {
		this.linhaPesquisa = linhaPesquisa;
	}

	public Long getProjetoPesquisa() {
		return projetoPesquisa;
	}

	public void setProjetoPesquisa(Long projetoPesquisa) {
		this.projetoPesquisa = projetoPesquisa;
	}

	public boolean isCheckAnoBase() {
		return checkAnoBase;
	}

	public void setCheckAnoBase(boolean checkAnoBase) {
		this.checkAnoBase = checkAnoBase;
	}

	public boolean isCheckTitulo() {
		return checkTitulo;
	}

	public void setCheckTitulo(boolean checkTitulo) {
		this.checkTitulo = checkTitulo;
	}

	public boolean isCheckAutor() {
		return checkAutor;
	}

	public void setCheckAutor(boolean checkAutor) {
		this.checkAutor = checkAutor;
	}

	public boolean isCheckSubtipo() {
		return checkSubtipo;
	}

	public void setCheckSubtipo(boolean checkSubtipo) {
		this.checkSubtipo = checkSubtipo;
	}

	public boolean isCheckArea() {
		return checkArea;
	}

	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
	}

	public boolean isCheckLinha() {
		return checkLinha;
	}

	public void setCheckLinha(boolean checkLinha) {
		this.checkLinha = checkLinha;
	}

	public boolean isCheckProjeto() {
		return checkProjeto;
	}

	public void setCheckProjeto(boolean checkProjeto) {
		this.checkProjeto = checkProjeto;
	}
	
	public List<IndicacaoDestaqueProducao> getIndicados() {
		return indicados;
	}

	public void setIndicados(List<IndicacaoDestaqueProducao> indicados) {
		this.indicados = indicados;
	}

	public ControladorPaginacaoListagem getControladorPaginacaoIndicados() {
		return controladorPaginacaoIndicados;
	}

	public void setControladorPaginacaoIndicados(ControladorPaginacaoListagem controladorPaginacaoIndicados) {
		this.controladorPaginacaoIndicados = controladorPaginacaoIndicados;
	}
	
	public boolean isIesPrincipal() {
		if (programaIes.getPrincipal() == null)
			return false;
		
		return programaIes.getPrincipal();
	}
	
	public boolean isCargaContextoFinalizada() {
		return observer.isCargaContextoFinalizada();
	}

	public boolean isCheckTipoProducao() {
		return checkTipoProducao;
	}

	public void setCheckTipoProducao(boolean checkTipoProducao) {
		this.checkTipoProducao = checkTipoProducao;
	}

	public List<Long> getTipoProducao() {
		return tipoProducao;
	}

	public void setTipoProducao(List<Long> tipoProducao) {
		this.tipoProducao = tipoProducao;
	}
	
	public String getFiltroAplicado() {
		return filtroAplicado;
	}

	public void setFiltroAplicado(String filtroUsadoTemp) {
		
		if(this.filtroAplicado != null)
		   this.filtroAplicado = "";
		if(filtroUsadoTemp != null) {
			Gson gson = new Gson();
			this.filtroCicloAvaliativoDto = gson.fromJson(filtroUsadoTemp, FiltroIndicacaoCicloAvaliativoDto.class);
			this.filtroAplicado = filtroUsadoTemp;
		}
	}
	
	
	public void filtrosAplicados() {
		
		FiltroIndicacaoCicloAvaliativoDto filtro = new FiltroIndicacaoCicloAvaliativoDto();        
        Gson gson = new Gson();
	
		if(this.filtroAplicado != null)
			this.filtroAplicado = "";
		
		if (checkAnoBase) {
			filtro.setCheckAnoBase(checkAnoBase);
			filtro.setAnoBase(anoBase);
		}
		if (checkTitulo) {
			filtro.setCheckTitulo(checkTitulo);
			filtro.setTitulo(titulo);
		}		
		if (checkAutor) { 
			filtro.setCheckAutor(checkAutor);
			filtro.setAutor(autor);
		} 
		if (checkTipoProducao) {
			filtro.setCheckTipoProducao(checkTipoProducao);
			filtro.setTipoProducao(tipoProducao);
		}
		if (checkSubtipo) {
			filtro.setCheckSubtipo(checkSubtipo);
			filtro.setSubtipo(subtipo);
		}
		if (checkArea) {
			filtro.setCheckArea(checkArea);
			filtro.setAreaConcentracao(areaConcentracao);
		}
		if (checkLinha) {
			filtro.setCheckLinha(checkLinha);
			filtro.setLinhaPesquisa(linhaPesquisa);
		}		
		if (checkProjeto) {
			filtro.setCheckProjeto(checkProjeto);
			filtro.setProjetoPesquisa(projetoPesquisa);
		}	
		
        filtroAplicado = gson.toJson(filtro);

        	

	}
	
	private void atualizaFiltrosRetorno() {
		
		if(this.filtroCicloAvaliativoDto != null) {
			
			if (this.filtroCicloAvaliativoDto.isCheckAnoBase()) {
				setCheckAnoBase(this.filtroCicloAvaliativoDto.isCheckAnoBase());
				setAnoBase(this.filtroCicloAvaliativoDto.getAnoBase());
			}
			if (this.filtroCicloAvaliativoDto.isCheckTitulo()) {
				setCheckTitulo(this.filtroCicloAvaliativoDto.isCheckTitulo());
				setTitulo(this.filtroCicloAvaliativoDto.getTitulo());
			}		
			if (this.filtroCicloAvaliativoDto.isCheckAutor()) { 
				setCheckAutor(this.filtroCicloAvaliativoDto.isCheckAutor());
				setAutor(this.filtroCicloAvaliativoDto.getAutor());
			} 
			if (this.filtroCicloAvaliativoDto.isCheckTipoProducao()) {
				setCheckTipoProducao(this.filtroCicloAvaliativoDto.isCheckTipoProducao());
				setTipoProducao(this.filtroCicloAvaliativoDto.getTipoProducao());
			}
			if (this.filtroCicloAvaliativoDto.isCheckSubtipo()) {
				setCheckSubtipo(this.filtroCicloAvaliativoDto.isCheckSubtipo());
				setSubtipo(this.filtroCicloAvaliativoDto.getSubtipo());
			}
			if (this.filtroCicloAvaliativoDto.isCheckArea()) {
				setCheckArea(this.filtroCicloAvaliativoDto.isCheckArea());
				setAreaConcentracao(this.filtroCicloAvaliativoDto.getAreaConcentracao());
			}
			if (this.filtroCicloAvaliativoDto.isCheckLinha()) {
				setCheckLinha(this.filtroCicloAvaliativoDto.isCheckLinha());
				setLinhaPesquisa(this.filtroCicloAvaliativoDto.getLinhaPesquisa());
			}		
			if (this.filtroCicloAvaliativoDto.isCheckProjeto()) {
				setCheckProjeto(this.filtroCicloAvaliativoDto.isCheckProjeto());
				setProjetoPesquisa(this.filtroCicloAvaliativoDto.getProjetoPesquisa());
			}	
		}
		

		/*
		 * //montaFiltros(this.filtroAplicado); List<Integer> anosBase; List<Long>
		 * tiposProducao; List<Long> subTipos;
		 * 
		 * 
		 * for (Iterator<Map.Entry<String, String>> entries =
		 * mapFiltros.entrySet().iterator(); entries.hasNext(); ) {
		 * 
		 * Map.Entry<String, String> entry = entries.next();
		 * 
		 * if(entry.getKey().equalsIgnoreCase("checkAnoBase") &&
		 * !entry.getValue().isEmpty())
		 * setCheckAnoBase(Boolean.parseBoolean(entry.getValue()));
		 * if(entry.getKey().equalsIgnoreCase("anoBase") && !entry.getValue().isEmpty())
		 * { anosBase = new ArrayList<Integer>();
		 * anosBase.add(Integer.parseInt(entry.getValue())); setAnoBase(anosBase); }
		 * 
		 * if (entry.getKey().equalsIgnoreCase("checkTitulo") &&
		 * !entry.getValue().isEmpty())
		 * setCheckTitulo(Boolean.parseBoolean(entry.getValue())); if
		 * (entry.getKey().equalsIgnoreCase("titulo") && !entry.getValue().isEmpty())
		 * setTitulo(entry.getValue());
		 * 
		 * 
		 * if (entry.getKey().equalsIgnoreCase("checkAutor") &&
		 * !entry.getValue().isEmpty())
		 * setCheckAutor(Boolean.parseBoolean(entry.getValue())); if
		 * (entry.getKey().equalsIgnoreCase("Autor") && !entry.getValue().isEmpty())
		 * setAutor(entry.getValue());
		 * 
		 * if (entry.getKey().equalsIgnoreCase("checkTipoProducao") &&
		 * !entry.getValue().isEmpty())
		 * setCheckTipoProducao(Boolean.parseBoolean(entry.getValue())); if
		 * (entry.getKey().equalsIgnoreCase("tipoProducao") &&
		 * !entry.getValue().isEmpty()) { tiposProducao = new ArrayList<>();
		 * tiposProducao.add(Long.parseLong(entry.getValue()));
		 * setTipoProducao(tiposProducao); }
		 * 
		 * if (entry.getKey().equalsIgnoreCase("checkSubTipo") &&
		 * !entry.getValue().isEmpty())
		 * setCheckSubtipo(Boolean.parseBoolean(entry.getValue())); if
		 * (entry.getKey().equalsIgnoreCase("subtipo") && !entry.getValue().isEmpty()) {
		 * subTipos = new ArrayList<Long>();
		 * subTipos.add(Long.parseLong(entry.getValue())); setSubtipo(subTipos); } if
		 * (entry.getKey().equalsIgnoreCase("checkArea") && !entry.getValue().isEmpty())
		 * setCheckArea(Boolean.parseBoolean(entry.getValue())); if
		 * (entry.getKey().equalsIgnoreCase("areaConcentracao") &&
		 * !entry.getValue().isEmpty())
		 * setAreaConcentracao(Long.parseLong(entry.getValue()));
		 * 
		 * if (entry.getKey().equalsIgnoreCase("checkLinha") &&
		 * !entry.getValue().isEmpty())
		 * setCheckLinha(Boolean.parseBoolean(entry.getValue())); if
		 * (entry.getKey().equalsIgnoreCase("linhaPesquisa") &&
		 * !entry.getValue().isEmpty())
		 * setLinhaPesquisa(Long.parseLong(entry.getValue()));
		 * 
		 * if (entry.getKey().equalsIgnoreCase("checkProjeto") &&
		 * !entry.getValue().isEmpty())
		 * setCheckProjeto(Boolean.parseBoolean(entry.getValue())); if
		 * (entry.getKey().equalsIgnoreCase("projetoPesquisa") &&
		 * !entry.getValue().isEmpty())
		 * setProjetoPesquisa(Long.parseLong(entry.getValue()));
		 * 
		 * }
		 */	
	}

	public List<ProducaoListagemDto> getTrabalhos() {
		return trabalhos;
	}

	public void setTrabalhos(List<ProducaoListagemDto> trabalhos) {
		this.trabalhos = trabalhos;
	}

	public List<Long> getProgramasOrigemMigracao() {
		return programasOrigemMigracao;
	}

	public void setProgramasOrigemMigracao(List<Long> programasOrigemMigracao) {
		this.programasOrigemMigracao = programasOrigemMigracao;
	}

	

}
