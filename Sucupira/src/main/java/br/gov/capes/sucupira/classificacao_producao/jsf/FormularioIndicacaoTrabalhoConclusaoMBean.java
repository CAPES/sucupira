package br.gov.capes.sucupira.classificacao_producao.jsf;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.context.FacesContext;
import javax.faces.model.SelectItem;
import javax.faces.model.SelectItemGroup;
import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang.StringUtils;

import com.google.gson.Gson;

import br.gov.capes.arq.componente.util.ComboBoxUtil;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.AbstractMBean;
import br.gov.capes.arq.jsf.IBaseMBean;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.mensagem.ListaMensagemUtil;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.negocio.IProcessador;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaInstituicaoEnsinoAdapter;
import br.gov.capes.sucupira.classificacao_producao.dao.EventoIndicacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dao.IndicacaoDestaqueTrabalhoConclusaoDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoAno;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoSubtipo;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueTrabalhoConclusao;
import br.gov.capes.sucupira.classificacao_producao.dto.FiltroIndicacaoTrabalhoConclusaoDto;
import br.gov.capes.sucupira.classificacao_producao.dto.IndicacaoDestaqueTrabalhoConclusaoDto;
import br.gov.capes.sucupira.classificacao_producao.negocio.IProcessadorIndicacaoOrdenacao;
import br.gov.capes.sucupira.coletaonline.dao.SubtipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.gestaoppg.dao.ClientelaDetalhePeriodoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dao.MigracaoProgramaDao;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.helper.MigracaoProgramaHelper;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddContextoDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddProducaoDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddContexto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupirabase.jsf.PortalColetaOnlineMBean;
import br.gov.capes.sucupirabase.jsf.componente.TabButtonMBean;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaUtil;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;

@SucupiraScoped
public class FormularioIndicacaoTrabalhoConclusaoMBean extends AbstractMBean implements TabButtonMBean, IBaseMBean<IndicacaoDestaqueTrabalhoConclusaoDto> {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private static final String TRANSACAO = "sucupira_indicarTrabalhoConclusaoRelevante_gerenciar";
	
	private static final String FORM = "/classificacao_producao/indicacao_trabalho_conclusao/formIndicacaoDestaqueTrabalhoConclusao.xhtml";
	
	private static final String FORM_JUSTIFICATIVA = "/classificacao_producao/indicacao_trabalho_conclusao/formJustificativaIndicacaoTrabalhoConclusao.xhtml";
	
	private ProgramaInstituicaoEnsinoAdapter programaIes;
	
	private EventoIndicacaoDestaque evento;
	
	private List<EventoIndicacaoAno> anos;
	
	private List<EventoIndicacaoSubtipo> subtipos;
	
	private List<TipoProducao> allTipo;
	
	private List<SubtipoProducao> allSubtipo;
	
	private List<AddContexto> allContexto;
	
	private List<AddProducao> trabalhos;
	
	private List<IndicacaoDestaqueTrabalhoConclusao> indicados;
	
	private boolean checkAnoBase;
	private List<Integer> anoBase;
	
	private boolean checkTitulo;
	private String titulo;
	
	private boolean checkAutor;
	private String autor;
	
	private boolean checkOrientador;
	private String orientador;
	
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
	
	private boolean checkPeriodo;
	private Date inicioPeriodo;
	private Date fimPeriodo;
	
	private boolean eventoTCC;
	
	private String filtroAplicado;
	private FiltroIndicacaoTrabalhoConclusaoDto filtroIndicacaoTrabalhoConclusaoDto;

	
	@Inject
	private InfoUsuarioBean infoUsuario;
	
	@Inject
	private IndicacaoDestaqueTrabalhoConclusaoDao dao;

	@Inject
	private EventoIndicacaoDestaqueDao daoEvento;
	
	@Inject
	private TipoProducaoDao daoTipo;
	
	@Inject
	private SubtipoProducaoDao daoSubtipo;
	
	@Inject
	private AddContextoDao daoAddContexto;
	
	@Inject
	private AddProducaoDao daoAddProducao;
	
	@Inject
	private IndicacaoTrabalhoConclusaoMBean indicacaoMBean;
	
	@Inject
	private PortalColetaOnlineMBean portalColetaMBean;
	
	@Inject
	private ControladorPaginacaoListagem controladorPaginacao;
	
	@Inject
	private ControladorPaginacaoListagem controladorPaginacaoIndicados;
	
	@Inject
	private ClientelaDetalhePeriodoDao clientelaDao;
	
	@EJB(beanName="ProcessadorIndicacaoDestaqueTrabalhoConclusao")
	private IProcessador<IndicacaoDestaqueTrabalhoConclusaoDto> processador;
	
	@EJB(beanName="ProcessadorIndicacaoDestaqueTrabalhoConclusao")
	private IProcessadorIndicacaoOrdenacao<IndicacaoDestaqueTrabalhoConclusaoDto> processadorOrdenacao;
	
	private List<Long> programasOrigemMigracao;
	
	private boolean programaDestinoMigracao;
	
	@PostConstruct
	public void init() throws NegocioException {
		
		HttpServletRequest request = (HttpServletRequest) FacesContext.getCurrentInstance()
				.getExternalContext().getRequest();


		SegurancaUtil.checkTransaction(TRANSACAO, infoUsuario.getUsuario());
		
		programaIes = portalColetaMBean.getProgramaIes();
		if (ValidatorUtil.isEmpty(programaIes)
				|| ValidatorUtil.isEmpty(programaIes.getPrograma())
				|| ValidatorUtil.isEmpty(programaIes.getInstituicaoEnsino())) {
			throw new NegocioException("É necessário selecionar um Programa de Pós-Graduação para acessar a funcionalidade");
		}
		
		setFiltroAplicado(request.getParameter("filtroAplicado"));

		long eventoId = indicacaoMBean.getAbaAtual();
		
		allSubtipo = daoSubtipo.findAll();
		allTipo = daoTipo.findAtivos();
		
		Programa ppg = getDao(ProgramaDao.class).findById(programaIes.getPrograma().getId());
		programaDestinoMigracao = MigracaoProgramaHelper.isDestinoMigracao(ppg);
		
		if (eventoId > 0) {
			evento = daoEvento.findByPrimaryKey(EventoIndicacaoDestaque.class, eventoId);
			anos = daoEvento.findEventoIndicacaoAnoByEventoIndicacaoId(eventoId);
			subtipos = daoEvento.findEventoIndicacaoSubtipoByEventoIndicacaoId(eventoId);
			
			if (ValidatorUtil.isNotEmpty(subtipos)) {
				eventoTCC = subtipos.get(0).getTipoProducao().isTrabalhoConclusao();
			}
			
			List<Integer> anosBase = getAnosEvento();
			
			allContexto = daoAddContexto.findByProgramaInstituicaoAnoBase(programaIes.getPrograma().getId(), 
					programaIes.getInstituicaoEnsino().getId(), anosBase);
			controladorPaginacaoIndicados.setPaginacao(new PaginacaoListagem(1));
			
			carregaDadosIndicados();
			
			if(StringUtils.isNotBlank(this.filtroAplicado))
				carregaDados();
			
		} else {
			evento = new EventoIndicacaoDestaque();
		}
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
		String producaoTCC = isEventoTCC() ? "Trabalho de Conclusão" : "Produção Intelectual";
		
		if (checkAnoBase)
			ValidatorUtil.validateRequiredFiltroBusca(anoBase, "Ano-base", erros);
		
		if (checkTitulo)
			ValidatorUtil.validateRequiredFiltroBusca(titulo, "Título", erros);
		
		if (checkAutor)
			ValidatorUtil.validateRequiredFiltroBusca(autor, "Autor", erros);
		
		if (checkOrientador)
			ValidatorUtil.validateRequiredFiltroBusca(orientador, "Orientador", erros);
		
		if (checkTipoProducao)
			ValidatorUtil.validateRequiredFiltroBusca(tipoProducao, "Tipo de " + producaoTCC, erros);
		
		if (checkSubtipo)
			ValidatorUtil.validateRequiredFiltroBusca(subtipo, "Subtipo de " + producaoTCC, erros);
		
		if (checkArea)
			ValidatorUtil.validateRequiredFiltroBusca(areaConcentracao, "Área de Concentração", erros);
		
		if (checkLinha)
			ValidatorUtil.validateRequiredFiltroBusca(linhaPesquisa, "Linha de Pesquisa", erros);
		
		if (checkProjeto)
			ValidatorUtil.validateRequiredFiltroBusca(projetoPesquisa, "Projeto de Pesquisa", erros);
		
		if (checkPeriodo) {
			if (ValidatorUtil.isEmpty(inicioPeriodo) && ValidatorUtil.isEmpty(fimPeriodo))
				erros.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Período da Defesa");
			else {
				ValidatorUtil.validaOrdemTemporalDatas(inicioPeriodo, fimPeriodo, false, "Período da Defesa", erros);
			}
		}
		
		if (!erros.isEmpty()) {
			ListaMensagemUtil.addMensagens(erros);
			return null;
		}
		
		carregaDados();
		
		if (trabalhos.isEmpty()) {
			ListaMensagemUtil.addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		return null;
	}
	
	public void carregaDados() {
		
		List<Long> addProducaoExclusao = new ArrayList<Long>();
		for (IndicacaoDestaqueTrabalhoConclusao indicado : indicados) {
			addProducaoExclusao.add(indicado.getAddProducao().getId());
		}
		if(StringUtils.isNotBlank(this.filtroAplicado)) {
			atualizaFiltrosRetorno();
		}
		trabalhos = daoAddProducao.findTrabalhoConclusaoProducaoByProgramaInstituicaoAnoBase(programaIes.getPrograma().getId(),  programasOrigemMigracao,
			programaIes.getInstituicaoEnsino().getId(), checkAnoBase ? anoBase : getAnosEvento(), 
			checkTitulo ? titulo : null, checkAutor ? autor : null, checkOrientador ? orientador : null, 
			eventoTCC, checkTipoProducao ? tipoProducao : null, checkSubtipo ? subtipo : getSubtiposEventos(), checkArea ? areaConcentracao : 0, 
			checkLinha ? linhaPesquisa : 0, checkProjeto ? projetoPesquisa : 0, checkPeriodo ? inicioPeriodo : null, 
			checkPeriodo ? fimPeriodo : null, addProducaoExclusao, programaIes.getPrincipal(), controladorPaginacao.getPaginacao());
		
		filtrosAplicados();
	}
	

	public void carregaDadosIndicados() {
		
		programasOrigemMigracao = getDao(MigracaoProgramaDao.class).findProgramaOrigemByDestino(programaIes.getPrograma().getId());
		
		indicados = dao.findGeral(
				evento.getId(),
				programaIes.getPrograma().getId(),
				programasOrigemMigracao,
				isIesPrincipal() ? 0 : programaIes.getInstituicaoEnsino().getId(),
				0,
				null,
				null,
				null,
				null,
				null,
				0,
				0,
				0,
				null,
				null,
				controladorPaginacaoIndicados.getPaginacao());
		
		Collections.sort(indicados);
	}
	
	public String removeIndicacao(long indicacaoId) throws NegocioException {
		IndicacaoDestaqueTrabalhoConclusaoDto dto = new IndicacaoDestaqueTrabalhoConclusaoDto();
		dto.setId(indicacaoId);
		processador.remove(dto);
		
		carregaDadosIndicados();
		
		ListaMensagemUtil.addMensagemSucesso(String.format(MensagensArquitetura.REMOVIDO_COM_SUCESSO,"Indicação de Trabalho de Conclusão"));
		return null;
	}
	
	public void moverParaCima(long indicacaoId) throws NegocioException {
		IndicacaoDestaqueTrabalhoConclusaoDto dto = new IndicacaoDestaqueTrabalhoConclusaoDto();
		dto.setId(indicacaoId);
		processadorOrdenacao.moveParaCima(dto);
		
		carregaDadosIndicados();
		
	}
	
	public void moverParaBaixo(long indicacaoId) throws NegocioException {
		IndicacaoDestaqueTrabalhoConclusaoDto dto = new IndicacaoDestaqueTrabalhoConclusaoDto();
		dto.setId(indicacaoId);
		processadorOrdenacao.moveParaBaixo(dto);
		
		carregaDadosIndicados();
		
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
		
		if (ValidatorUtil.isNotEmpty(allContexto)) {
			for (AddContexto area : allContexto) {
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
		
		if (ValidatorUtil.isNotEmpty(allContexto)) {
			for (AddContexto linha : allContexto) {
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
		
		if (ValidatorUtil.isNotEmpty(allContexto)) {
			for (AddContexto projeto : allContexto) {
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
			ListaMensagemUtil.addMensagemErro(String.format(MensagensArquitetura.INDICACAO_COLETA_ABERTO, "destacados(as) trabalhos de conclusão/produções intelectuais"));
			return null;
		}
		
		return FORM_JUSTIFICATIVA;
	}
	
	public List<AddProducao> getTrabalhos() {
		return trabalhos;
	}

	public void setTrabalhos(List<AddProducao> trabalhos) {
		this.trabalhos = trabalhos;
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

	public String getOrientador() {
		return orientador;
	}

	public void setOrientador(String orientador) {
		this.orientador = orientador;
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

	public Date getInicioPeriodo() {
		return inicioPeriodo;
	}

	public void setInicioPeriodo(Date inicioPeriodo) {
		this.inicioPeriodo = inicioPeriodo;
	}

	public Date getFimPeriodo() {
		return fimPeriodo;
	}

	public void setFimPeriodo(Date fimPeriodo) {
		this.fimPeriodo = fimPeriodo;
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

	public boolean isCheckOrientador() {
		return checkOrientador;
	}

	public void setCheckOrientador(boolean checkOrientador) {
		this.checkOrientador = checkOrientador;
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

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public List<IndicacaoDestaqueTrabalhoConclusao> getIndicados() {
		return indicados;
	}

	public void setIndicados(List<IndicacaoDestaqueTrabalhoConclusao> indicados) {
		this.indicados = indicados;
	}

	public ControladorPaginacaoListagem getControladorPaginacaoIndicados() {
		return controladorPaginacaoIndicados;
	}

	public void setControladorPaginacaoIndicados(ControladorPaginacaoListagem controladorPaginacaoIndicados) {
		this.controladorPaginacaoIndicados = controladorPaginacaoIndicados;
	}

	public boolean isEventoTCC() {
		return eventoTCC;
	}

	public void setEventoTCC(boolean eventoTCC) {
		this.eventoTCC = eventoTCC;
	}
	
	public boolean isIesPrincipal() {
		if (programaIes.getPrincipal() == null)
			return false;
		
		return programaIes.getPrincipal();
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
			this.filtroIndicacaoTrabalhoConclusaoDto = gson.fromJson(filtroUsadoTemp, FiltroIndicacaoTrabalhoConclusaoDto.class);
			this.filtroAplicado = filtroUsadoTemp;
		}
	}
	
	
	public void filtrosAplicados() {
		
		FiltroIndicacaoTrabalhoConclusaoDto filtro = new FiltroIndicacaoTrabalhoConclusaoDto();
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
		if(this.filtroIndicacaoTrabalhoConclusaoDto != null) {
			
			if (this.filtroIndicacaoTrabalhoConclusaoDto.isCheckAnoBase()) {
				setCheckAnoBase(this.filtroIndicacaoTrabalhoConclusaoDto.isCheckAnoBase());
				setAnoBase(this.filtroIndicacaoTrabalhoConclusaoDto.getAnoBase());
			}
			if (this.filtroIndicacaoTrabalhoConclusaoDto.isCheckTitulo()) {
				setCheckTitulo(this.filtroIndicacaoTrabalhoConclusaoDto.isCheckTitulo());
				setTitulo(this.filtroIndicacaoTrabalhoConclusaoDto.getTitulo());
			}		
			if (this.filtroIndicacaoTrabalhoConclusaoDto.isCheckAutor()) { 
				setCheckAutor(this.filtroIndicacaoTrabalhoConclusaoDto.isCheckAutor());
				setAutor(this.filtroIndicacaoTrabalhoConclusaoDto.getAutor());
			} 
			if (this.filtroIndicacaoTrabalhoConclusaoDto.isCheckTipoProducao()) {
				setCheckTipoProducao(this.filtroIndicacaoTrabalhoConclusaoDto.isCheckTipoProducao());
				setTipoProducao(this.filtroIndicacaoTrabalhoConclusaoDto.getTipoProducao());
			}
			if (this.filtroIndicacaoTrabalhoConclusaoDto.isCheckSubtipo()) {
				setCheckSubtipo(this.filtroIndicacaoTrabalhoConclusaoDto.isCheckSubtipo());
				setSubtipo(this.filtroIndicacaoTrabalhoConclusaoDto.getSubtipo());
			}
			if (this.filtroIndicacaoTrabalhoConclusaoDto.isCheckArea()) {
				setCheckArea(this.filtroIndicacaoTrabalhoConclusaoDto.isCheckArea());
				setAreaConcentracao(this.filtroIndicacaoTrabalhoConclusaoDto.getAreaConcentracao());
			}
			if (this.filtroIndicacaoTrabalhoConclusaoDto.isCheckLinha()) {
				setCheckLinha(this.filtroIndicacaoTrabalhoConclusaoDto.isCheckLinha());
				setLinhaPesquisa(this.filtroIndicacaoTrabalhoConclusaoDto.getLinhaPesquisa());
			}		
			if (this.filtroIndicacaoTrabalhoConclusaoDto.isCheckProjeto()) {
				setCheckProjeto(this.filtroIndicacaoTrabalhoConclusaoDto.isCheckProjeto());
				setProjetoPesquisa(this.filtroIndicacaoTrabalhoConclusaoDto.getProjetoPesquisa());
			}	
		}

		
	}

	public List<Long> getProgramasOrigem() {
		return programasOrigemMigracao;
	}

	public void setProgramasOrigem(List<Long> programasOrigem) {
		this.programasOrigemMigracao = programasOrigem;
	}

	public boolean isProgramaDestinoMigracao() {
		return programaDestinoMigracao;
	}

	public void setProgramaDestinoMigracao(boolean programaDestinoMigracao) {
		this.programaDestinoMigracao = programaDestinoMigracao;
	}

	
}
