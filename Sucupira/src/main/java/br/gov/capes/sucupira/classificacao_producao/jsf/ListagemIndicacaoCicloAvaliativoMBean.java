package br.gov.capes.sucupira.classificacao_producao.jsf;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.faces.model.SelectItem;
import javax.inject.Inject;

import br.gov.capes.arq.componente.util.ComboBoxUtil;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.IBaseMBean;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.mensagem.ListaMensagemUtil;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaInstituicaoEnsinoAdapter;
import br.gov.capes.sucupira.classificacao_producao.dao.EventoIndicacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dao.IndicacaoDestaqueProducaoDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoAno;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoSubtipo;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueProducao;
import br.gov.capes.sucupira.classificacao_producao.dominio.TipoEventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dto.IndicacaoDestaqueProducaoDto;
import br.gov.capes.sucupira.coletaonline.dao.SubtipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dao.MigracaoProgramaDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddContextoDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddContexto;
import br.gov.capes.sucupirabase.jsf.PortalColetaOnlineMBean;
import br.gov.capes.sucupirabase.jsf.componente.TabButtonMBean;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaUtil;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;

@SucupiraScoped
public class ListagemIndicacaoCicloAvaliativoMBean implements TabButtonMBean, IBaseMBean<IndicacaoDestaqueProducaoDto> {

	private static final String TRANSACAO = "sucupira_indicacaoCicloAvaliativo_gerenciar";
	
	private static final String LIST = "/classificacao_producao/indicacao_ciclo_avaliativo/listIndicacaoDestaqueCicloAvaliativo.xhtml";
	
	private ProgramaInstituicaoEnsinoAdapter programaIes;
	
	private EventoIndicacaoDestaque evento;
	
	private List<EventoIndicacaoDestaque> eventos;
	
	private List<EventoIndicacaoAno> anos;
	
	private List<EventoIndicacaoSubtipo> subtipos;
	
	private List<SubtipoProducao> allSubtipo;
	
	private List<AddContexto> allContexto;
	
	private List<IndicacaoDestaqueProducao> indicados;
	
	private boolean checkAnoBase;
	private List<Integer> anoBase;
	
	private boolean checkTitulo;
	private String titulo;
	
	private boolean checkAutor;
	private String autor;
	
	private boolean checkTipo;
	private List<Long> tipo;
	
	private boolean checkSubtipo;
	private List<Long> subtipo;
	
	private boolean checkSubtipoTrabalho;
	private List<Long> subtipoTrabalho;
	
	private boolean checkArea;
	private Long areaConcentracao;
	
	private boolean checkLinha;
	private Long linhaPesquisa;
	
	private boolean checkProjeto;
	private Long projetoPesquisa;
	
	@Inject
	private InfoUsuarioBean infoUsuario;
	
	@Inject
	private IndicacaoDestaqueProducaoDao dao;
	
	@Inject
	private MigracaoProgramaDao migracaoProgramaDao;

	@Inject
	private EventoIndicacaoDestaqueDao daoEvento;
	
	@Inject
	private SubtipoProducaoDao daoSubtipo;
	
	@Inject
	private AddContextoDao daoAddContexto;
	
	@Inject
	private PortalColetaOnlineMBean portalColetaMBean;
	
	@Inject
	private ControladorPaginacaoListagem controladorPaginacaoIndicados;
	
	private List<Long> programasOrigemMigracao;
	
	@PostConstruct
	public void init() throws NegocioException {
		SegurancaUtil.checkTransaction(TRANSACAO, infoUsuario.getUsuario());
		
		programaIes = portalColetaMBean.getProgramaIes();
		if (ValidatorUtil.isEmpty(programaIes)
				|| ValidatorUtil.isEmpty(programaIes.getPrograma())
				|| ValidatorUtil.isEmpty(programaIes.getInstituicaoEnsino())) {
			throw new NegocioException("É necessário selecionar um Programa de Pós-Graduação para acessar a funcionalidade");
		}
		
		evento = new EventoIndicacaoDestaque();
		allSubtipo = daoSubtipo.findAll();
		eventos = daoEvento.findAnteriorByTipoEvento(TipoEventoIndicacaoDestaque.INDICACAO_CICLO_AVALIATIVO);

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
		controladorPaginacaoIndicados.setPaginacao(new PaginacaoListagem(1));
		
		ListaMensagens erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(evento, "Evento de Indicação de Destaques do Ciclo Avaliativo", erros);
		
		if (checkAnoBase)
			ValidatorUtil.validateRequiredFiltroBusca(anoBase, "Ano-base", erros);
		
		if (checkTitulo)
			ValidatorUtil.validateRequiredFiltroBusca(titulo, "Título", erros);
		
		if (checkAutor)
			ValidatorUtil.validateRequiredFiltroBusca(autor, "Autor", erros);
		
		if (checkSubtipo)
			ValidatorUtil.validateRequiredFiltroBusca(subtipo, "Subtipo de Produção", erros);
		
		if (checkSubtipoTrabalho)
			ValidatorUtil.validateRequiredFiltroBusca(subtipoTrabalho, "Tipo de Trabalho de Conclusão de Curso", erros);
		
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
		
		carregaDadosIndicados();
		
		if (indicados.isEmpty()) {
			ListaMensagemUtil.addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		return null;
	}
	
	public void carregaDadosIndicados() {
		
		List<Long> subtiposIds = new ArrayList<Long>();
		if (checkSubtipo || checkSubtipoTrabalho) {
			if (ValidatorUtil.isNotEmpty(subtipo)) {
				subtiposIds.addAll(subtipo);
			}
			if (ValidatorUtil.isNotEmpty(subtipoTrabalho)) {
				subtiposIds.addAll(subtipoTrabalho);
			}
		}
		
		programasOrigemMigracao = migracaoProgramaDao.findProgramaOrigemByDestino(programaIes.getPrograma().getId());	
		
		indicados = dao.findGeral(evento.getId(), programaIes.getPrograma().getId(), programasOrigemMigracao,
				programaIes.getInstituicaoEnsino().getId(), 0, checkAnoBase ? anoBase : getAnosEvento(),
				checkTipo ? tipo : null, (checkSubtipo || checkSubtipoTrabalho) ? subtiposIds : getSubtiposEventos(), checkTitulo ? titulo : null, 
				checkAutor ? autor : null, checkArea ? areaConcentracao : 0, checkLinha ? linhaPesquisa : 0, checkProjeto ? projetoPesquisa : 0, 
				controladorPaginacaoIndicados.getPaginacao());
		
		Collections.sort(indicados, new Comparator<IndicacaoDestaqueProducao>() {

			@Override
			public int compare(IndicacaoDestaqueProducao o1, IndicacaoDestaqueProducao o2) {
				return o1.getEventoIndicacao().getNome().compareTo(o2.getEventoIndicacao().getNome()) + o1.getNumeroOrdem().compareTo(o2.getNumeroOrdem());
			}
		});
	}
	
	public void selecionaEvento() {
		anos = new ArrayList<EventoIndicacaoAno>();
		subtipos = new ArrayList<EventoIndicacaoSubtipo>();
		allContexto = new ArrayList<AddContexto>();
		if (ValidatorUtil.isNotEmpty(evento)) {
			anos = daoEvento.findEventoIndicacaoAnoByEventoIndicacaoId(evento.getId());
			subtipos = daoEvento.findEventoIndicacaoSubtipoByEventoIndicacaoId(evento.getId());
			
			List<Integer> anosBase = getAnosEvento();
			
			allContexto = daoAddContexto.findByProgramaInstituicaoAnoBase(programaIes.getPrograma().getId(), 
					programaIes.getInstituicaoEnsino().getId(), anosBase);
		}
	}
	
	@Override
	public boolean valida() {
		return false;
	}

	@Override
	public String iniciaAba() {
		return LIST;
	}

	@Override
	public void carregaObj() {
		// Auto-generated interface method
	}

	public List<SelectItem> getEventos(){
		List<EventoIndicacaoDestaque> eventoCombo = new ArrayList<EventoIndicacaoDestaque>();
		
		if (ValidatorUtil.isNotEmpty(eventos)) {
			for (EventoIndicacaoDestaque ev : eventos) {
				if (!CalendarUtil.isContidoPeriodo(new Date(), ev.getInicioIndicacao(), ev.getFimIndicacao(), true)) {
					eventoCombo.add(ev);
				}
			}
		}
		
		return ComboBoxUtil.toSelectItens(eventoCombo, "id", "nome");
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
	
	public List<SelectItem> getTipos(){
		List<TipoProducao> tpCombo = new ArrayList<TipoProducao>();
		
		if (ValidatorUtil.isNotEmpty(subtipos)) {			
			for (EventoIndicacaoSubtipo eventoSubtp : subtipos) {
				for (SubtipoProducao subtp : allSubtipo) {
					if (subtp.getId() == eventoSubtp.getSubtipoProducao().getId()) {
						if (!tpCombo.contains((TipoProducao) subtp.getTipo()))
							tpCombo.add((TipoProducao) subtp.getTipo());
						
						break;
					}
				}
			}
			
			Collections.sort(tpCombo,new Comparator<TipoProducao>() {

				@Override
				public int compare(TipoProducao o1, TipoProducao o2) {
					return o1.getNome().compareToIgnoreCase(o2.getNome());
				}
			});
		}
		
		return ComboBoxUtil.toSelectItens(tpCombo, "id", "nome");
	}
	
	public List<SelectItem> getSubtiposTrabalho(){
		List<SubtipoProducao> subtpCombo = new ArrayList<SubtipoProducao>();
		
		if (ValidatorUtil.isNotEmpty(subtipos)) {			
			for (EventoIndicacaoSubtipo eventoSubtp : subtipos) {
				for (SubtipoProducao subtp : allSubtipo) {
					if (subtp.getId() == eventoSubtp.getSubtipoProducao().getId()) {
						if (subtp.getTipo().isTrabalhoConclusao()) 
							subtpCombo.add(subtp);
							
						break;
					}
				}
			}
			Collections.sort(subtpCombo,new Comparator<SubtipoProducao>() {

				@Override
				public int compare(SubtipoProducao o1, SubtipoProducao o2) {
					return o1.getNome().compareToIgnoreCase(o2.getNome());
				}
			});
		}
		
		return ComboBoxUtil.toSelectItens(subtpCombo, "id", "nome");
	}
	
	public List<SelectItem> getSubtipos(){
		List<SubtipoProducao> subtpCombo = new ArrayList<SubtipoProducao>();
		
		if (ValidatorUtil.isNotEmpty(subtipos)) {			
			for (EventoIndicacaoSubtipo eventoSubtp : subtipos) {
				for (SubtipoProducao subtp : allSubtipo) {
					if (subtp.getId() == eventoSubtp.getSubtipoProducao().getId() && !subtp.getTipo().isTrabalhoConclusao()) {
						
						if (!checkTipo || (checkTipo && tipo.contains(String.valueOf(subtp.getTipo().getId()))))
							subtpCombo.add(subtp);
						
						break;
					}
				}
			}
			Collections.sort(subtpCombo,new Comparator<SubtipoProducao>() {

				@Override
				public int compare(SubtipoProducao o1, SubtipoProducao o2) {
					return o1.getNome().compareToIgnoreCase(o2.getNome());
				}
			});
		}
		
		return ComboBoxUtil.toSelectItens(subtpCombo, "id", "nome");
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

	public boolean isCheckTipo() {
		return checkTipo;
	}

	public void setCheckTipo(boolean checkTipo) {
		this.checkTipo = checkTipo;
	}

	public List<Long> getTipo() {
		return tipo;
	}

	public void setTipo(List<Long> tipo) {
		this.tipo = tipo;
	}

	public boolean isCheckSubtipoTrabalho() {
		return checkSubtipoTrabalho;
	}

	public void setCheckSubtipoTrabalho(boolean checkSubtipoTrabalho) {
		this.checkSubtipoTrabalho = checkSubtipoTrabalho;
	}

	public List<Long> getSubtipoTrabalho() {
		return subtipoTrabalho;
	}

	public void setSubtipoTrabalho(List<Long> subtipoTrabalho) {
		this.subtipoTrabalho = subtipoTrabalho;
	}
	
}
