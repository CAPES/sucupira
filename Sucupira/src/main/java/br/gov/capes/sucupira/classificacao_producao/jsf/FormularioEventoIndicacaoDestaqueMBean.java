package br.gov.capes.sucupira.classificacao_producao.jsf;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.context.FacesContext;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;

import br.gov.capes.arq.componente.util.ComboBoxUtil;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.IBaseMBean;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.mensagem.ListaMensagemUtil;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.negocio.IProcessador;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CollectionUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.classificacao_producao.dao.EventoIndicacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dao.TipoEventoIndicacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.TipoEventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dto.EventoIndicacaoAnoDto;
import br.gov.capes.sucupira.classificacao_producao.dto.EventoIndicacaoDestaqueDto;
import br.gov.capes.sucupira.coletaonline.dao.SubtipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaUtil;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;

@SucupiraScoped
public class FormularioEventoIndicacaoDestaqueMBean extends SucupiraMBean implements IBaseMBean<EventoIndicacaoDestaqueDto> {

	private static final String TRANSACAO = "sucupira_manterEventoDestaque_gerenciar";
	
	private static final String FORM = "/classificacao_producao/evento_destaque/formEventoIndicacaoDestaque.xhtml";
	
	private static final String LIST = "/classificacao_producao/evento_destaque/listEventoIndicacaoDestaque.xhtml";
	
	@Inject
	private InfoUsuarioBean infoUsuario;
	
	@Inject
	private EventoIndicacaoDestaqueDao dao;
	
	@Inject
	private TipoEventoIndicacaoDestaqueDao tipoEventoDao;
	
	@Inject
	private SubtipoProducaoDao subtipoProducaoDao;
	
	@Inject
	private PeriodoAvaliacaoDao periodoDao;
	
	@EJB(beanName="ProcessadorEventoIndicacaoDestaque")
	private IProcessador<EventoIndicacaoDestaqueDto> processador;
	
	private EventoIndicacaoDestaqueDto eventoIndicacaoDestaqueDto;
	
	private List<TipoEventoIndicacaoDestaque> tiposEvento;
	
	private List<PeriodoAvaliacao> periodos;
	
	private Map<TipoProducao,List<SubtipoProducao>> mapTipoSubtipoProducao;
	
	private Map<Long,Boolean> subtiposSelecionados;
	
	private Map<Long,Boolean> tipoSelecionados;
	
	private boolean associadoAvaliacaoPrograma;
	
	private Integer anoBase;
	
	private Map<Integer,String> anoBasePeriodo;
	
	private Map<Integer,List<Integer>> anosBasePeriodo;
	
	private List<Integer> anosSelecionados;
	
	@PostConstruct
	public void init() throws NegocioException {
		
		SegurancaUtil.checkTransaction(TRANSACAO, infoUsuario.getUsuario());
		
		associadoAvaliacaoPrograma = false;
		tipoSelecionados = new HashMap<Long, Boolean>();
		subtiposSelecionados = new HashMap<Long, Boolean>();
		anoBasePeriodo = new HashMap<Integer, String>();
		anosBasePeriodo = new HashMap<Integer, List<Integer>>();
		
		HttpServletRequest request = (HttpServletRequest) FacesContext.getCurrentInstance()
				.getExternalContext().getRequest();

		String eventoId = request.getParameter("evento");
		
		anosSelecionados = new ArrayList<>();
		
		if (ValidatorUtil.isNotEmpty(eventoId)) {
			EventoIndicacaoDestaque evento = dao.findByPrimaryKey(EventoIndicacaoDestaque.class, new Long(eventoId));
			if (ValidatorUtil.isNotEmpty(evento)) {
				this.eventoIndicacaoDestaqueDto = new EventoIndicacaoDestaqueDto();
				this.eventoIndicacaoDestaqueDto.dominioToDto(evento);
				
				associadoAvaliacaoPrograma = ValidatorUtil.isNotEmpty(this.eventoIndicacaoDestaqueDto.getPeriodoAvaliacaoId());
				
				for (Long subtipoId : this.eventoIndicacaoDestaqueDto.getSubtiposProducao()) {
					subtiposSelecionados.put(subtipoId, true);
				}
				
				for (EventoIndicacaoAnoDto ano : this.eventoIndicacaoDestaqueDto.getAnosBase()) {
					if (ValidatorUtil.isNotEmpty(ano.getPeriodo())) {
						if (!anoBasePeriodo.containsKey(ano.getPeriodo())) {
							anoBasePeriodo.put(ano.getPeriodo(), null);
						}
						if (!anosBasePeriodo.containsKey(ano.getPeriodo())) {
							anosBasePeriodo.put(ano.getPeriodo(), new ArrayList<Integer>());
						}
						
						anosBasePeriodo.get(ano.getPeriodo()).add(ano.getAnoBase());
					} else {
						anosSelecionados.add(ano.getAnoBase());
					}
				}
			}				
		} else {			
			eventoIndicacaoDestaqueDto = new EventoIndicacaoDestaqueDto();
			eventoIndicacaoDestaqueDto.setSubtiposProducao(new ArrayList<Long>());
			eventoIndicacaoDestaqueDto.setAnosBase(new ArrayList<EventoIndicacaoAnoDto>());
		}
		
		
		this.periodos = periodoDao.findPeriodoByTipoAvalTipoEtapaSubEtapa(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS, 0, 0);
		
		// Carrega os tipos de evento para serem utilizados nos combos
		this.tiposEvento = tipoEventoDao.findAllAtivo();
		
		// Carrega os tipos e subtipos de produção para uso nos combos
		populaMapaTipoSubtipo();
	}
	
	private void criaAnosSelecionados() {
		eventoIndicacaoDestaqueDto.setAnosBase(new ArrayList<EventoIndicacaoAnoDto>());
		for (Object ano : anosSelecionados) {
			eventoIndicacaoDestaqueDto.getAnosBase().add(new EventoIndicacaoAnoDto(Integer.parseInt(ano.toString()), null));
		}
	}

	public String cadastra() throws NegocioException {
		SegurancaUtil.checkTransaction(TRANSACAO, infoUsuario.getUsuario());
		
		eventoIndicacaoDestaqueDto.setSubtiposProducao(new ArrayList<Long>());
		for (Entry<Long, Boolean> pares : subtiposSelecionados.entrySet()) {
			if (pares.getValue())
				eventoIndicacaoDestaqueDto.getSubtiposProducao().add(pares.getKey());
		}
		
		if (isExibeAnosBasePeriodo()) {
			eventoIndicacaoDestaqueDto.setAnosBase(new ArrayList<EventoIndicacaoAnoDto>());
			for (Entry<Integer,List<Integer>> periodo : anosBasePeriodo.entrySet()) {
				for (Integer anoBase : periodo.getValue()) {					
					eventoIndicacaoDestaqueDto.getAnosBase().add(new EventoIndicacaoAnoDto(anoBase,periodo.getKey()));
				}
			}
		} else if(!isAssociadoAvaliacaoPrograma()){
			criaAnosSelecionados();
		}
		
		if (isCadastro()) {
			processador.cadastro(eventoIndicacaoDestaqueDto);
			ListaMensagemUtil.addMensagemSucesso(String.format(MensagensArquitetura.ADICIONADO_COM_SUCESSO,"Evento de Indicação de Destaque"));
		} else {
			processador.altera(eventoIndicacaoDestaqueDto);
			ListaMensagemUtil.addMensagemSucesso(String.format(MensagensArquitetura.ALTERADO_COM_SUCESSO,"Evento de Indicação de Destaque"));
		}
		
		return LIST;
	}

	public boolean isCadastro() {
		return eventoIndicacaoDestaqueDto.getId() == 0;
	}
	
	public String cancela() {
		return LIST;
	}
	
	private void populaMapaTipoSubtipo() {
		List<SubtipoProducao> allSubtipos = subtipoProducaoDao.findAll();
		mapTipoSubtipoProducao = new TreeMap<TipoProducao, List<SubtipoProducao>>();
		for (SubtipoProducao subtipo : allSubtipos) {
			if (subtipo.isAtivo() && ValidatorUtil.isEmpty(subtipo.getTipo().getDataFim())) {				
				if (mapTipoSubtipoProducao.containsKey(subtipo.getTipo())) {
					mapTipoSubtipoProducao.get(subtipo.getTipo()).add(subtipo);
				} else {
					mapTipoSubtipoProducao.put((TipoProducao) subtipo.getTipo(), new ArrayList<SubtipoProducao>()); 
					mapTipoSubtipoProducao.get(subtipo.getTipo()).add(subtipo);
				}
			}
		}
	}

	public Map<TipoProducao,List<SubtipoProducao>> getConjuntoSubtipos(){
		
		Map<TipoProducao,List<SubtipoProducao>> retorno = new TreeMap<TipoProducao, List<SubtipoProducao>>();
		if (eventoIndicacaoDestaqueDto.getTipoEventoDestaqueId() == TipoEventoIndicacaoDestaque.INDICACAO_CICLO_AVALIATIVO
				|| eventoIndicacaoDestaqueDto.getTipoEventoDestaqueId() == TipoEventoIndicacaoDestaque.INDICACAO_DOCENTE) {
			
			if (mapTipoSubtipoProducao.isEmpty()) {
				populaMapaTipoSubtipo();
			}
			retorno = mapTipoSubtipoProducao;
		} else if (eventoIndicacaoDestaqueDto.getTipoEventoDestaqueId() == TipoEventoIndicacaoDestaque.INDICACAO_TCC_PRODUCAO) {
			
			for (Entry<TipoProducao,List<SubtipoProducao>> pares : mapTipoSubtipoProducao.entrySet()) {
				if (pares.getKey().isTrabalhoConclusao()) {
					retorno.put(pares.getKey(), pares.getValue());
					break;
				}
			}		
			if (mapTipoSubtipoProducao.isEmpty()) {
				populaMapaTipoSubtipo();
			}
			retorno.putAll(mapTipoSubtipoProducao);
		}
		
		return retorno;
	}
	
	public void alteraTipoEvento() {
		for (Entry<Long, Boolean> pares : tipoSelecionados.entrySet()) {
			pares.setValue(false);
		}
		
		for (Entry<Long, Boolean> pares : subtiposSelecionados.entrySet()) {
			pares.setValue(false);
		}
	}
	
	public List<SelectItem> getTiposEvento(){
		if (ValidatorUtil.isEmpty(tiposEvento)) {
			tiposEvento = tipoEventoDao.findAllAtivo();
		}
		return ComboBoxUtil.toSelectItens(tiposEvento, "id", "nome");
	}
	
	public String getLabelPeriodo() {
		if (eventoIndicacaoDestaqueDto.getTipoEventoDestaqueId() == TipoEventoIndicacaoDestaque.INDICACAO_DOCENTE)
			return "Período para indicação das produções de destaque dos docentes:";
		else if (eventoIndicacaoDestaqueDto.getTipoEventoDestaqueId() == TipoEventoIndicacaoDestaque.INDICACAO_CICLO_AVALIATIVO)
			return "Período para indicação das produções de destaque do ciclo avaliativo:";
		else if (eventoIndicacaoDestaqueDto.getTipoEventoDestaqueId() == TipoEventoIndicacaoDestaque.INDICACAO_TCC_PRODUCAO)
			return "Período para indicação dos trabalhos de conclusão de destaque:";
		else if (eventoIndicacaoDestaqueDto.getTipoEventoDestaqueId() == TipoEventoIndicacaoDestaque.INDICACAO_EGRESSO)
			return "Período para indicação dos egressos de destaque:";
		
		return "Período para indicação de destaque:";
	}

	public void selecionaTodos(Long idTipo) {
		
		boolean check = tipoSelecionados.get(idTipo);
		List<SubtipoProducao> subtipos = mapTipoSubtipoProducao.get(new TipoProducao(idTipo));
		if (subtipos != null) {			
			for (SubtipoProducao subtipo : subtipos) {
				subtiposSelecionados.put(subtipo.getId(), check);
			}
		}
	}
	
	public List<SelectItem> getPeriodosAvaliacao(){
		if (ValidatorUtil.isEmpty(periodos)) {
			periodos = periodoDao.findPeriodoByTipoAvalTipoEtapaSubEtapa(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS, 0, 0);
		}
		return ComboBoxUtil.toSelectItens(periodos, "id", "nmPeriodoAvaliacao");
	}
	
	public void alternaAssociacaoAvaliacaoPrograma(ValueChangeEvent e) {
		if (e.getNewValue() != null) {
			Boolean value = (Boolean) e.getNewValue();
			
			eventoIndicacaoDestaqueDto.setPeriodoAvaliacaoId(null);
			if (value) {
				eventoIndicacaoDestaqueDto.setAnosBase(new ArrayList<EventoIndicacaoAnoDto>());
				anosBasePeriodo = new TreeMap<Integer, List<Integer>>();
			}
		}
	}
	
	public void populaAnosBase(AjaxBehaviorEvent e) {
		eventoIndicacaoDestaqueDto.setAnosBase(new ArrayList<EventoIndicacaoAnoDto>());
		anosBasePeriodo = new HashMap<Integer, List<Integer>>();
		if (eventoIndicacaoDestaqueDto.getPeriodoAvaliacaoId() != 0) {
			
			List<CalendarioEvento> calendarios = periodoDao.findCalendarios(eventoIndicacaoDestaqueDto.getPeriodoAvaliacaoId());
			for (CalendarioEvento calendario : calendarios) {
				if (isExibeAnosBasePeriodo()) {
					if (!anosBasePeriodo.containsKey(1)) {
						anoBasePeriodo = new HashMap<Integer, String>();
						anoBasePeriodo.put(1, null);
						anosBasePeriodo.put(1, new ArrayList<Integer>());
					}
					anosBasePeriodo.get(1).add(calendario.getAnoBase());
				} else {					
					eventoIndicacaoDestaqueDto.getAnosBase().add(new EventoIndicacaoAnoDto(calendario.getAnoBase(),null));
				}
			}
		}
	}
	
	public void adicionaAnoBase() {
		if (ValidatorUtil.isEmpty(this.anoBase)) {
			ListaMensagemUtil.addMensagemErro(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, "Ano-Base"));
			return;
		}
		
		Date data = CalendarUtil.criarData(1, 1, this.anoBase);
		if (!ValidatorUtil.validateCampoDate(data, "", null)) {
			ListaMensagemUtil.addMensagemErro(String.format("%s: Formato de ano inválido.", "Ano-Base"));
			return;
		}
		
		EventoIndicacaoAnoDto eventoAno = new EventoIndicacaoAnoDto(this.anoBase, null);
		
		if (eventoIndicacaoDestaqueDto.getAnosBase().contains(eventoAno)) {
			ListaMensagemUtil.addMensagemErro(String.format("%s: O ano-base informado já foi adicionado anteriormente.", "Ano-Base"));
			return;
		}
		
		eventoIndicacaoDestaqueDto.getAnosBase().add(eventoAno);
		this.anoBase = null;
	}
	
	public void removeAnoBase(int anoBase) {
		if (eventoIndicacaoDestaqueDto.getAnosBase().isEmpty()) {
			ListaMensagemUtil.addMensagemErro(String.format("%s: Não existem anos-base.", "Ano-Base"));
			return;
		}
		
		EventoIndicacaoAnoDto anoBaseRemocao = new EventoIndicacaoAnoDto(anoBase, null);
		if (!eventoIndicacaoDestaqueDto.getAnosBase().contains(anoBaseRemocao)) {
			ListaMensagemUtil.addMensagemErro(String.format("%s: O ano-base selecionado não foi encontrado.", "Ano-Base"));
			return;
		}
		
		if (eventoIndicacaoDestaqueDto.getAnosBase().remove(anoBaseRemocao)) {
			ListaMensagemUtil.addMensagemSucesso(String.format(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Ano-Base"));
			return;
		}
	}
	
	public boolean isExibeAnosBasePeriodo() {
		return eventoIndicacaoDestaqueDto.getTipoEventoDestaqueId() == TipoEventoIndicacaoDestaque.INDICACAO_EGRESSO;
	}
	
	public void adicionaPeriodo() {
		int tam = anoBasePeriodo.size() + 1;
		anoBasePeriodo.put(tam, null);
		anosBasePeriodo.put(tam, new ArrayList<Integer>());
	}
	
	public void removePeriodo(int periodo) {
		
		Map<Integer,String> temp = new HashMap<Integer, String>(anoBasePeriodo);
		temp.remove(periodo);
		anoBasePeriodo.clear();
		
		int i = 1;
		for (Entry<Integer,String> par : temp.entrySet()) {			
			anoBasePeriodo.put(i++, par.getValue());
		}
		
		Map<Integer,List<Integer>> tempPeriodo = new HashMap<Integer, List<Integer>>(anosBasePeriodo);
		tempPeriodo.remove(periodo);
		anosBasePeriodo.clear();
		
		i = 1;
		for (Entry<Integer,List<Integer>> par : tempPeriodo.entrySet()) {			
			anosBasePeriodo.put(i++, par.getValue());
		}
	}
	
	public void adicionaAnoBasePeriodo(int periodo) {
		Integer anoBase = new Integer(anoBasePeriodo.get(periodo));
		if (ValidatorUtil.isEmpty(anoBase)) {
			ListaMensagemUtil.addMensagemErro("anoPeriodo",String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, "Ano-Base"));
			return;
		}
		
		Date data = CalendarUtil.criarData(1, 1, anoBase);
		if (!ValidatorUtil.validateCampoDate(data, "", null)) {
			ListaMensagemUtil.addMensagemErro("anoPeriodo",String.format("%s: Formato de ano inválido.", "Ano-Base"));
			return;
		}
		
		List<Integer> anos =CollectionUtil.getAllInOne(anosBasePeriodo.values());
		
		if (anos.contains(anoBase)) {
			ListaMensagemUtil.addMensagemErro("anoPeriodo",String.format("%s: O ano-base informado já foi adicionado anteriormente.", "Ano-Base"));
			return;
		}
		
		anosBasePeriodo.get(periodo).add(anoBase);
		anoBasePeriodo.put(periodo,null);
	}
	
	public void removeAnoBasePeriodo(int periodo, int anoBase) {
		if (!anosBasePeriodo.containsKey(periodo)) {
			ListaMensagemUtil.addMensagemErro("anoPeriodo",String.format("%s: O período informado não foi encontrado.", "Ano-Base"));
			return;
		}
		
		if (!anosBasePeriodo.get(periodo).contains(anoBase)) {
			ListaMensagemUtil.addMensagemErro("anoPeriodo",String.format("%s: O ano-base selecionado não foi encontrado.", "Ano-Base"));
			return;
		}
		
		if (anosBasePeriodo.get(periodo).remove(new Integer(anoBase))) {
			ListaMensagemUtil.addMensagemSucesso("anoPeriodo",String.format(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Ano-Base"));
			return;
		}
	}
	
	public EventoIndicacaoDestaqueDto getObj() {
		return eventoIndicacaoDestaqueDto;
	}

	public void setObj(EventoIndicacaoDestaqueDto obj) {
		this.eventoIndicacaoDestaqueDto = obj;
	}

	public Map<Long, Boolean> getSubtiposSelecionados() {
		return subtiposSelecionados;
	}

	public void setSubtiposSelecionados(Map<Long, Boolean> subtiposSelecionados) {
		this.subtiposSelecionados = subtiposSelecionados;
	}

	public Map<Long, Boolean> getTipoSelecionados() {
		return tipoSelecionados;
	}

	public void setTipoSelecionados(Map<Long, Boolean> tipoSelecionados) {
		this.tipoSelecionados = tipoSelecionados;
	}

	public boolean isAssociadoAvaliacaoPrograma() {
		return associadoAvaliacaoPrograma;
	}

	public void setAssociadoAvaliacaoPrograma(boolean associadoAvaliacaoPrograma) {
		this.associadoAvaliacaoPrograma = associadoAvaliacaoPrograma;
	}

	public Integer getAnoBase() {
		return anoBase;
	}

	public void setAnoBase(Integer anoBase) {
		this.anoBase = anoBase;
	}

	public Map<Integer, String> getAnoBasePeriodo() {
		return anoBasePeriodo;
	}

	public void setAnoBasePeriodo(Map<Integer, String> anoBasePeriodo) {
		this.anoBasePeriodo = anoBasePeriodo;
	}

	public Map<Integer, List<Integer>> getAnosBasePeriodo() {
		return anosBasePeriodo;
	}

	public void setAnosBasePeriodo(Map<Integer, List<Integer>> anosBasePeriodo) {
		this.anosBasePeriodo = anosBasePeriodo;
	}
	
	public List<SelectItem> getAnosCombo() {
		List<Integer> anos = new ArrayList<>();
		
		for (int i = CalendarUtil.getAnoAtual(); i >= 2013; i--) {
			anos.add(i);
		}
				
		return toSelectItens(anos);
	}

	public List<Integer> getAnosSelecionados() {
		return anosSelecionados;
	}

	public void setAnosSelecionados(List<Integer> anosSelecionados) {
		this.anosSelecionados = anosSelecionados;
	}
	
}
