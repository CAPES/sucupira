package br.gov.capes.sucupira.classificacao_producao.jsf;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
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
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaInstituicaoEnsinoAdapter;
import br.gov.capes.sucupira.classificacao_producao.dao.EventoIndicacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dao.IndicacaoDestaqueDocenteDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoAno;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoSubtipo;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueDocente;
import br.gov.capes.sucupira.classificacao_producao.dto.FiltroIndicacaoDestaqueDocenteDto;
import br.gov.capes.sucupira.classificacao_producao.dto.IndicacaoDestaqueDocenteDto;
import br.gov.capes.sucupira.classificacao_producao.dto.ProducaoListagemDto;
import br.gov.capes.sucupira.classificacao_producao.executor.AddContextoExecutor;
import br.gov.capes.sucupira.classificacao_producao.executor.AddContextoObserver;
import br.gov.capes.sucupira.classificacao_producao.negocio.ProcessadorIndicacaoDestaqueDocente;
import br.gov.capes.sucupira.coletaonline.dao.SubtipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.gestaoppg.dao.ClientelaDetalhePeriodoDao;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dao.MigracaoProgramaDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddAutorProducaoDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddContextoDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddDocenteDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddProducaoDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddAutorProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddContexto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocente;
import br.gov.capes.sucupirabase.jsf.PortalColetaOnlineMBean;
import br.gov.capes.sucupirabase.jsf.componente.TabButtonMBean;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaUtil;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;

@SucupiraScoped
public class FormularioIndicacaoDestaqueDocenteMBean
		implements TabButtonMBean, IBaseMBean<IndicacaoDestaqueDocenteDto> {

	private static final String TRANSACAO = "sucupira_indicacaoProducaoDocente_gerenciar";

	private static final String FORM = "/classificacao_producao/indicacao_producao_docente/formIndicacaoProducaoDocente.xhtml";		
	
	private static final String FORM_JUSTIFICATIVA = "/classificacao_producao/indicacao_producao_docente/formJustificativaIndicacaoProducaoDocente.xhtml";

	private ProgramaInstituicaoEnsinoAdapter programaIes;

	private EventoIndicacaoDestaque evento;

	private List<EventoIndicacaoAno> anos;

	private List<EventoIndicacaoSubtipo> subtipos;

	private List<TipoProducao> allTipo;
	
	private List<SubtipoProducao> allSubtipo;

	private List<AddDocente> allDocente;
	
	private List<Long> allDocenteIndicados;
	
	private List<ProducaoListagemDto> trabalhos;

	private List<IndicacaoDestaqueDocente> indicados;

	
	private boolean checkAnoBase;
	private List<Integer> anoBase;

	private boolean checkTitulo;
	private String titulo;
	
	private boolean checkDocente;
	private List<Long> docente;
	
	private boolean checkSubtipo;
	private List<Long> subtipo;

	private boolean checkTipoProducao;
	private List<Long> tipoProducao;
	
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
	private IndicacaoDestaqueDocenteDao dao;

	@Inject
	private EventoIndicacaoDestaqueDao daoEvento;

	@Inject
	private SubtipoProducaoDao daoSubtipo;
	
	@Inject
	private TipoProducaoDao daoTipo;

	@Inject
	private AddContextoDao daoAddContexto;
	
	@Inject
	private AddDocenteDao daoAddDocente;

	@Inject
	private AddAutorProducaoDao daoAddAutorProducao;
	
	@Inject
	private AddProducaoDao daoAddProducao;

	@Inject
	private IndicacaoDocenteMBean indicacaoMBean;

	@Inject
	private PortalColetaOnlineMBean portalColetaMBean;

	@Inject
	private ControladorPaginacaoListagem controladorPaginacao;

	@Inject
	private ControladorPaginacaoListagem controladorPaginacaoIndicados;
	
	@Inject
	private ClientelaDetalhePeriodoDao clientelaDao;

	@EJB
	private ProcessadorIndicacaoDestaqueDocente processador;

	private Long docenteDestaque;
	
	private String filtroAplicado;
	
	private FiltroIndicacaoDestaqueDocenteDto filtroIndicacaoDestaqueDocenteDto;

	private List<Long> programasOrigemMigracao;

	@Inject
	private MigracaoProgramaDao migracaoProgramaDao;
	
	@PostConstruct
	public void init() throws NegocioException {
		
		
		HttpServletRequest request = (HttpServletRequest) FacesContext.getCurrentInstance()
				.getExternalContext().getRequest();
		setFiltroAplicado(request.getParameter("filtroAplicado"));

		SegurancaUtil.checkTransaction(TRANSACAO, infoUsuario.getUsuario());

		programaIes = portalColetaMBean.getProgramaIes();
		if (ValidatorUtil.isEmpty(programaIes) || ValidatorUtil.isEmpty(programaIes.getPrograma())
				|| ValidatorUtil.isEmpty(programaIes.getInstituicaoEnsino())) {
			throw new NegocioException(
					"É necessário selecionar um Programa de Pós-Graduação para acessar a funcionalidade");
		}

		long eventoId = indicacaoMBean.getAbaAtual();


		allSubtipo = daoSubtipo.findAll();
		allTipo = daoTipo.findAtivos();
		observer = new AddContextoObserver();
		
		programasOrigemMigracao = migracaoProgramaDao.findProgramaOrigemByDestino(programaIes.getPrograma().getId());

		if (eventoId > 0) {
			evento = daoEvento.findByPrimaryKey(EventoIndicacaoDestaque.class, eventoId);
			anos = daoEvento.findEventoIndicacaoAnoByEventoIndicacaoId(eventoId);
			subtipos = daoEvento.findEventoIndicacaoSubtipoByEventoIndicacaoId(eventoId);

			List<Integer> anosBase = getAnosEvento();

			allDocente = daoAddDocente.findByProgramaInstituicaoAnoBase(programaIes.getPrograma().getId(),
					programaIes.getInstituicaoEnsino().getId(), anosBase, !programaIes.getPrincipal(), programasOrigemMigracao);
			
			allDocenteIndicados = dao.findDocentesComIndicacao(eventoId);

			controladorPaginacaoIndicados.setPaginacao(new PaginacaoListagem(1, 10));
			controladorPaginacao.setPaginacao(new PaginacaoListagem(1, 10));
			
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

	private List<Long> getSubtiposEventos() {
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

		if (checkDocente)
			ValidatorUtil.validateRequiredFiltroBusca(docente, "Docente", erros);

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
		
		if(this.filtroAplicado != null) setConfigConsulta();
		carregaDados();
		carregaDadosIndicados();

		if (trabalhos.isEmpty()) {
			ListaMensagemUtil.addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}

		return null;
	}

	public void selecionaDocente() {
		carregaDadosIndicados(docenteDestaque);
	}
	
	public void carregaDados() {

		if(StringUtils.isNotBlank(this.filtroAplicado)) {
			atualizaFiltrosRetorno();
		}
		List<Long> addProducaoExclusao = new ArrayList<Long>();
		
		for (IndicacaoDestaqueDocente indicado : indicados) {
			addProducaoExclusao.add(indicado.getAddProducao().getId());
		}
		
		List<Map<String, Object>> resultados = daoAddProducao.findProducaoByProgramaInstituicaoAnoBase(
			programaIes.getPrograma().getId(),
			programasOrigemMigracao,
			getProgramaIes().getPrincipal() ? 0 : programaIes.getInstituicaoEnsino().getId(), 
			checkAnoBase ? anoBase : getAnosEvento(),
			checkTitulo ? titulo : null,
			checkDocente ? docente : null,
			checkTipoProducao ? tipoProducao : getTipoProducao(), 
			checkSubtipo ? subtipo : getSubtiposEventos(), 
			checkArea ? areaConcentracao : 0,
			checkLinha ? linhaPesquisa : 0, 
			checkProjeto ? projetoPesquisa : 0,
			addProducaoExclusao,
			evento.getId(),
			controladorPaginacao.getPaginacao(),
			!getProgramaIes().getPrincipal()
		);
		
		trabalhos = new ArrayList<ProducaoListagemDto>();
			
		for(Map<String, Object> objeto: resultados) {
			ProducaoListagemDto p = new ProducaoListagemDto();
			
			p.setIdAddDocente(((BigDecimal)objeto.get("idAddDocente")).longValue());
			p.setIdAddProducao(((BigDecimal)objeto.get("idAddProducao")).longValue());
			p.setIdAddFotoPrograma(((BigDecimal)objeto.get("idAddFotoPrograma")).longValue());
			p.setNomeProducao((String)objeto.get("nomeProducao"));
			p.setIdSubtipoProducao(((BigDecimal)objeto.get("idSubtipoProducao")).longValue());
			p.setNomeSubtipoProducao((String)objeto.get("nomeSubtipoProducao"));
			p.setIdTipoProducao(((BigDecimal)objeto.get("idTipoProducao")).longValue());
			p.setNomeTipoProducao((String)objeto.get("nomeTipoProducao"));
			
			p.setDataProducao((Date)objeto.get("dataProducao"));
			
			p.setAno(CalendarUtil.getAno(p.getDataProducao()));
			
			p.setIdAddDocente(((BigDecimal)objeto.get("idAddDocente")).longValue());
			p.setNomeDocente((String)objeto.get("nomeDocente"));
			if(objeto.get("idAreaConcentracao")!=null)
				p.setIdAreaConcentracao(((BigDecimal)objeto.get("idAreaConcentracao")).longValue());
			if(objeto.get("idLinhaPesquisa")!=null)
				p.setIdLinhaPesquisa(((BigDecimal)objeto.get("idLinhaPesquisa")).longValue());
			if(objeto.get("idProjeto")!=null)
				p.setIdProjeto(((BigDecimal)objeto.get("idProjeto")).longValue());

			Long idPrograma = ((BigDecimal)objeto.get("idPrograma")).longValue();
			
			if(ValidatorUtil.isNotEmpty(programasOrigemMigracao)
					&& programasOrigemMigracao.contains(idPrograma))
				p.setIdProgramaOrigemMigracao(idPrograma);
			if(objeto.get("idDocumento") != null)
				p.setIdDocumento(((BigDecimal)objeto.get("idDocumento")).longValue());
			
			trabalhos.add(p);
		}
		
		
		if(ValidatorUtil.isNotEmpty(trabalhos)) {
			List<Long> idsAddProducao = new ArrayList<Long>();
			
			for(ProducaoListagemDto dt: trabalhos) {
				if(!idsAddProducao.contains(dt.getIdAddProducao()))
					idsAddProducao.add(dt.getIdAddProducao());
			}
			
			Map<Long, AddAutorProducao> autoresPrincipais = daoAddAutorProducao.findAutorPrincipalProducao(idsAddProducao);
			
			for(ProducaoListagemDto dt: trabalhos) {
				AddAutorProducao aut = autoresPrincipais.get(dt.getIdAddProducao());
				if(aut!=null)
					dt.setNomeAutor(aut.getNome());
			}
		}
		
		filtrosAplicados();
		
	}

	public void carregaDadosIndicados() {
		carregaDadosIndicados(0);
	}
	
	public void carregaDadosIndicados(long idDocente) {

		indicados = dao.findGeral(
				evento.getId(), 
				programaIes.getPrograma().getId(),
				programasOrigemMigracao,
				getProgramaIes().getPrincipal() ? 0 : programaIes.getInstituicaoEnsino().getId(), 
				0,
				null,
				idDocente == 0 ? null : Arrays.asList(idDocente),
				null,
				null,
				null,
				0,
				0,
				0,
				controladorPaginacaoIndicados.getPaginacao()
				);
		
		if(ValidatorUtil.isNotEmpty(indicados)) {
			
			List<Long> idsAddProducao = new ArrayList<Long>();
			
			for(IndicacaoDestaqueDocente dt: indicados) {
				if(dt.getAddProducao()!=null) {
					if(!idsAddProducao.contains(dt.getAddProducao().getId()))
						idsAddProducao.add(dt.getAddProducao().getId());
				}
			}
			
			Map<Long, AddAutorProducao> autoresPrincipais = daoAddAutorProducao.findAutorPrincipalProducao(idsAddProducao);
			
			for(IndicacaoDestaqueDocente dt: indicados) {
				if(dt.getAddProducao().getIdTipoProducao() == TipoProducao.TRABALHO_CONCLUSAO)
					dt.setTcc(true);
				
				if(dt.getAddProducao()!=null) {
					dt.getAddProducao().setAddAutorPrincipal(autoresPrincipais.get(dt.getAddProducao().getId()));
				}
			}
		}
	}

	public String removeIndicacao(long indicacaoId) throws NegocioException {
		IndicacaoDestaqueDocenteDto dto = new IndicacaoDestaqueDocenteDto();
		dto.setId(indicacaoId);
		processador.remove(dto);

		carregaDados();
		carregaDadosIndicados();

		ListaMensagemUtil.addMensagemSucesso(
				String.format(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Indicação de Destaque do Docente"));
		return null;
	}
	
	public String entrarFormJustificativa() {
		
		HttpServletRequest request = (HttpServletRequest) FacesContext.getCurrentInstance()
				.getExternalContext().getRequest();
		
		String idAddProducao = request.getParameter("producao");
				
		if (clientelaDao.isClientelaDeProducaoVigente(Long.parseLong(idAddProducao))){
			ListaMensagemUtil.addMensagemErro(String.format(MensagensArquitetura.INDICACAO_COLETA_ABERTO, "destacadas produções dos docentes"));
			return null;
		}
		
		return FORM_JUSTIFICATIVA;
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

	public List<SelectItem> getAnos() {
		List<Integer> anosCombo = new ArrayList<Integer>();

		if (ValidatorUtil.isNotEmpty(anos)) {
			for (EventoIndicacaoAno ano : anos) {
				anosCombo.add(ano.getAnoBase());
			}
		}

		return ComboBoxUtil.toSelectItens(anosCombo);
	}

	public List<SelectItem> getSubtipos() {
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
	
	public List<SelectItem> getDocentesComIndicacoes(){
		
		List<Docente> docentesCombo = new ArrayList<Docente>();
		if(ValidatorUtil.isNotEmpty(allDocente)) {
			for(AddDocente add: allDocente) {
				if (ValidatorUtil.isNotEmpty(add.getIdDocente())) {
					boolean possuiIndicacao = false;
					for (Long idDocente : allDocenteIndicados) {
						if (idDocente.longValue() == add.getIdDocente())
							possuiIndicacao = true;
					}
					Docente d = new Docente();
					d.setId(add.getIdDocente());
					d.setNome(add.getNome());
					if(possuiIndicacao && !docentesCombo.contains(d)) {
						docentesCombo.add(d);
					}
				}
			}
			
			Collections.sort(docentesCombo, new Comparator<Docente>() {

				@Override
				public int compare(Docente o1, Docente o2) {
					return o1.getNome().compareTo(o2.getNome());
				}
			});
		}
		
		return ComboBoxUtil.toSelectItens(docentesCombo, "id", "nome");
	}
	
	public List<SelectItem> getDocentes(){
		
		List<Docente> docentesCombo = new ArrayList<Docente>();
		if(ValidatorUtil.isNotEmpty(allDocente)) {
			for(AddDocente add: allDocente) {
				if (ValidatorUtil.isNotEmpty(add.getIdDocente())) {
					Docente d = new Docente();
					d.setId(add.getIdDocente());
					d.setNome(add.getNome());
					if(!docentesCombo.contains(d)) {
						docentesCombo.add(d);
					}
				}
			}
			
			Collections.sort(docentesCombo, new Comparator<Docente>() {

				@Override
				public int compare(Docente o1, Docente o2) {
					return o1.getNome().compareTo(o2.getNome());
				}
			});
		}
		
		return ComboBoxUtil.toSelectItens(docentesCombo, "id", "nome");
	}

	public List<SelectItem> getAreasConcentracao() {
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

	public List<SelectItem> getLinhasPesquisa() {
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

	public List<SelectItem> getProjetosPesquisa() {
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

			Collections.sort(projetosCombo, new Comparator<ProjetoPesquisa>() {

				@Override
				public int compare(ProjetoPesquisa o1, ProjetoPesquisa o2) {
					return o1.getNome().compareToIgnoreCase(o2.getNome());
				}
			});
		}

		return ComboBoxUtil.toSelectItens(projetosCombo, "id", "nome");
	}
	
	
	public ProgramaInstituicaoEnsinoAdapter getProgramaIes() {
		return programaIes;
	}
	
	public List<ProducaoListagemDto> getTrabalhos() {
		return trabalhos;
	}

	public void setTrabalhos(List<ProducaoListagemDto> trabalhos) {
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

	public List<IndicacaoDestaqueDocente> getIndicados() {
		return indicados;
	}

	public void setIndicados(List<IndicacaoDestaqueDocente> indicados) {
		this.indicados = indicados;
	}

	public ControladorPaginacaoListagem getControladorPaginacaoIndicados() {
		return controladorPaginacaoIndicados;
	}

	public void setControladorPaginacaoIndicados(ControladorPaginacaoListagem controladorPaginacaoIndicados) {
		this.controladorPaginacaoIndicados = controladorPaginacaoIndicados;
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

	public boolean isCheckDocente() {
		return checkDocente;
	}

	public void setCheckDocente(boolean checkDocente) {
		this.checkDocente = checkDocente;
	}

	public List<Long> getDocente() {
		return docente;
	}

	public void setDocente(List<Long> docente) {
		this.docente = docente;
	}

	public Long getDocenteDestaque() {
		return docenteDestaque;
	}

	public void setDocenteDestaque(Long docenteDestaque) {
		this.docenteDestaque = docenteDestaque;
	}
	
	public boolean isCargaContextoFinalizada() {
		return observer.isCargaContextoFinalizada();
	}

	public String getFiltroAplicado() {
		return filtroAplicado;
	}

	public void setFiltroAplicado(String filtroUsadoTemp) {
		
		if(this.filtroAplicado != null)
		   this.filtroAplicado = "";
		if(filtroUsadoTemp != null) {
			Gson gson = new Gson();
			this.filtroIndicacaoDestaqueDocenteDto = gson.fromJson(filtroUsadoTemp, FiltroIndicacaoDestaqueDocenteDto.class);
			this.filtroAplicado = filtroUsadoTemp;
		}
	}
	
	
	public String filtrosAplicados() {
		
		FiltroIndicacaoDestaqueDocenteDto filtro = new FiltroIndicacaoDestaqueDocenteDto();        
        Gson gson = new Gson();
	
		if(this.filtroAplicado != null)
			this.filtroAplicado = "";
		
		if (checkAnoBase) {
			filtro.setCheckAnoBase(checkAnoBase);
			filtro.setAnoBase(anoBase);
		}
		if (checkTitulo) {
			filtro.setTitulo(titulo);
			filtro.setCheckTitulo(checkTitulo);
		}		
		
		if (checkDocente) { 
			filtro.setCheckDocente(checkDocente);
			filtro.setDocente(docente);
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
		
		return this.filtroAplicado = gson.toJson(filtro);
	}
	
	private void atualizaFiltrosRetorno() {
		if(this.filtroIndicacaoDestaqueDocenteDto != null) {
			
			if (this.filtroIndicacaoDestaqueDocenteDto.isCheckAnoBase()) {
				setCheckAnoBase(this.filtroIndicacaoDestaqueDocenteDto.isCheckAnoBase());
				setAnoBase(this.filtroIndicacaoDestaqueDocenteDto.getAnoBase());
			}
			if (this.filtroIndicacaoDestaqueDocenteDto.isCheckTitulo()) {
				setCheckTitulo(this.filtroIndicacaoDestaqueDocenteDto.isCheckTitulo());
				setTitulo(this.filtroIndicacaoDestaqueDocenteDto.getTitulo());
			}		
			
			if (this.filtroIndicacaoDestaqueDocenteDto.isCheckDocente()) { 
				setCheckDocente(this.filtroIndicacaoDestaqueDocenteDto.isCheckDocente());
				setDocente(this.filtroIndicacaoDestaqueDocenteDto.getDocente());
			} 
			  		
			if (this.filtroIndicacaoDestaqueDocenteDto.isCheckTipoProducao()) {
				setCheckTipoProducao(this.filtroIndicacaoDestaqueDocenteDto.isCheckTipoProducao());
				setTipoProducao(this.filtroIndicacaoDestaqueDocenteDto.getTipoProducao());
			}
			if (this.filtroIndicacaoDestaqueDocenteDto.isCheckSubtipo()) {
				setCheckSubtipo(this.filtroIndicacaoDestaqueDocenteDto.isCheckSubtipo());
				setSubtipo(this.filtroIndicacaoDestaqueDocenteDto.getSubtipo());
			}
			if (this.filtroIndicacaoDestaqueDocenteDto.isCheckArea()) {
				setCheckArea(this.filtroIndicacaoDestaqueDocenteDto.isCheckArea());
				setAreaConcentracao(this.filtroIndicacaoDestaqueDocenteDto.getAreaConcentracao());
			}
			if (this.filtroIndicacaoDestaqueDocenteDto.isCheckLinha()) {
				setCheckLinha(this.filtroIndicacaoDestaqueDocenteDto.isCheckLinha());
				setLinhaPesquisa(this.filtroIndicacaoDestaqueDocenteDto.getLinhaPesquisa());
			}		
			if (this.filtroIndicacaoDestaqueDocenteDto.isCheckProjeto()) {
				setCheckProjeto(this.filtroIndicacaoDestaqueDocenteDto.isCheckProjeto());
				setProjetoPesquisa(this.filtroIndicacaoDestaqueDocenteDto.getProjetoPesquisa());
			}	
		}
	}
	
	private void setConfigConsulta() {
		String filtro = filtrosAplicados();
		setFiltroAplicado(filtro);
		atualizarValoresTela();
	}

	private void atualizarValoresTela() {

		if (!checkAnoBase) setAnoBase(new ArrayList<Integer>());
		if (!checkTitulo) setTitulo("");
		if (!checkDocente) setDocente(this.filtroIndicacaoDestaqueDocenteDto.getDocente());
		if (!checkTipoProducao) setTipoProducao(new ArrayList<Long>());
		if (!checkSubtipo) setSubtipo(new ArrayList<Long>());
		if (!checkArea) setAreaConcentracao(0L);
		if (!checkLinha) setLinhaPesquisa(0L);
		if (!checkProjeto) setProjetoPesquisa(0L);
	}

	public List<Long> getProgramasOrigemMigracao() {
		return programasOrigemMigracao;
	}

	public void setProgramasOrigemMigracao(List<Long> programasOrigemMigracao) {
		this.programasOrigemMigracao = programasOrigemMigracao;
	}

	public Boolean getProgramaaOrigemMigracao() {
		return getProgramasOrigemMigracao().size() > 0;
	}

}
