package br.gov.capes.sucupira.classificacao_producao.jsf;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.model.SelectItem;
import javax.faces.model.SelectItemGroup;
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
import br.gov.capes.arq.negocio.IProcessador;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.classificacao_producao.dao.EventoIndicacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dao.IndicacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dao.TipoEventoIndicacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.TipoEventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dto.EventoIndicacaoDestaqueDto;
import br.gov.capes.sucupira.coletaonline.dao.SubtipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaUtil;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;

@SucupiraScoped
public class ListagemEventoIndicacaoDestaqueMBean implements IBaseMBean<EventoIndicacaoDestaqueDto> {

	private static final String TRANSACAO = "sucupira_manterEventoDestaque_gerenciar";
	
	private static final String LISTAGEM = "/classificacao_producao/evento_destaque/listEventoIndicacaoDestaque.xhtml";
	
	@Inject
	private InfoUsuarioBean infoUsuario;
	
	@Inject
	private EventoIndicacaoDestaqueDao dao;
	
	@Inject
	private IndicacaoDestaqueDao daoIndicacao;
	
	@Inject
	private TipoEventoIndicacaoDestaqueDao tipoEventoDao;
	
	@Inject
	private TipoProducaoDao tipoProducaoDao;
	
	@Inject
	private SubtipoProducaoDao subtipoProducaoDao;
	
	@Inject
	private ControladorPaginacaoListagem controladorPaginacao;
	
	@EJB(beanName="ProcessadorEventoIndicacaoDestaque")
	private IProcessador<EventoIndicacaoDestaqueDto> processador;
	
	private boolean checkTipoProducao;
	
	private boolean checkSubtipoProducao;
	
	private boolean checkTipoEvento;
	
	private boolean checkNomeEvento;
	
	private boolean checkAnoEvento;
	
	private long tipoProducaoId;
	
	private long subtipoProducaoId;
	
	private long tipoEventoId;
	
	private String nomeEvento;
	
	private Integer anoEvento;
	
	private List<TipoEventoIndicacaoDestaque> tiposEvento;
	
	private Map<TipoProducao,List<SubtipoProducao>> mapTipoSubtipoProducao;
	
	private List<EventoIndicacaoDestaque> eventos;
	
	private Map<Long,Long> countIndicacao;
	
	@PostConstruct
	public void init() throws NegocioException {
		
		SegurancaUtil.checkTransaction(TRANSACAO, infoUsuario.getUsuario());
		
		controladorPaginacao.setPaginacao(new PaginacaoListagem(0));
		
		countIndicacao = new HashMap<Long, Long>();
		
		// Carrega os tipos de evento para serem utilizados nos combos
		this.tiposEvento = tipoEventoDao.findAllAtivo();
		
		// Carrega os tipos e subtipos de produção para uso nos combos
		populaMapaTipoSubtipo();
	}

	private void populaMapaTipoSubtipo() {
		List<SubtipoProducao> allSubtipos = subtipoProducaoDao.findAll();
		mapTipoSubtipoProducao = new HashMap<TipoProducao, List<SubtipoProducao>>();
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
	
	public String consulta(){
		controladorPaginacao.setPaginacao(new PaginacaoListagem(1));
		
		ListaMensagens erros = new ListaMensagens();
		
		if (checkTipoEvento)
			ValidatorUtil.validateRequiredFiltroBusca(tipoEventoId, "Tipo do Evento", erros);
		
		if (checkNomeEvento)
			ValidatorUtil.validateRequiredFiltroBusca(nomeEvento, "Nome do Evento", erros);
		
		if (checkTipoProducao)
			ValidatorUtil.validateRequiredFiltroBusca(tipoProducaoId, "Tipo de Produção", erros);
		
		if (checkSubtipoProducao)
			ValidatorUtil.validateRequiredFiltroBusca(subtipoProducaoId, "Subtipo de Produção", erros);
		
		if (checkAnoEvento)
			ValidatorUtil.validateRequiredFiltroBusca(anoEvento, "Ano do Evento", erros);
		
		if (!erros.isEmpty()) {
			ListaMensagemUtil.addMensagens(erros);
			return null;
		}
		
		carregaDados();
		
		if (eventos.isEmpty()) {
			ListaMensagemUtil.addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		return null;
	}
	
	public void carregaDados() {
		eventos = dao.findGeral(checkNomeEvento ? nomeEvento : null, 
				checkTipoEvento ? tipoEventoId : 0, checkTipoProducao ? tipoProducaoId : 0, 
						checkSubtipoProducao ? subtipoProducaoId : 0, checkAnoEvento ? anoEvento : 0, 
								controladorPaginacao.getPaginacao());
		
		countIndicacao = daoIndicacao.countIndicacaoPorEvento(checkNomeEvento ? nomeEvento : null, 
				checkTipoEvento ? tipoEventoId : 0, checkTipoProducao ? tipoProducaoId : 0, 
						checkSubtipoProducao ? subtipoProducaoId : 0, checkAnoEvento ? anoEvento : 0);
	}

	public String remove(long id) throws NegocioException {
		EventoIndicacaoDestaqueDto dto = new EventoIndicacaoDestaqueDto();
		dto.setId(id);
		processador.remove(dto);
		
		ListaMensagemUtil.addMensagemSucesso(String.format(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Evento de Indicação de Destaque"));
		carregaDados();
		return null;
	}
	
	public boolean permiteRemover(Long eventoId) {
		
		if (ValidatorUtil.isNotEmpty(countIndicacao)) {
			if (countIndicacao.containsKey(eventoId)) {
				return countIndicacao.get(eventoId).equals(0l);
			}
		}
		
		return true;
	}
	
	public List<SelectItem> getTiposProducao(){
		
		List<TipoProducao> allTipos = new ArrayList<TipoProducao>();
		if (mapTipoSubtipoProducao.isEmpty()) {
			allTipos.addAll(mapTipoSubtipoProducao.keySet());
		} else {
			allTipos = tipoProducaoDao.findAtivos();
		}
		
		Collections.sort(allTipos,new Comparator<TipoProducao>() {
			
			@Override
			public int compare(TipoProducao o1, TipoProducao o2) {
				return o1.getNome().compareToIgnoreCase(o2.getNome());
			}
		});

		return ComboBoxUtil.toSelectItens(allTipos, "id", "nome");
	}

	public List<SelectItem> getSubtiposProducao(){
		
		if (mapTipoSubtipoProducao.isEmpty()) {
			populaMapaTipoSubtipo();
		}
		
		List<SelectItem> comboSubtipo = new ArrayList<SelectItem>();
		for (Entry<TipoProducao,List<SubtipoProducao>> pares : mapTipoSubtipoProducao.entrySet()) {
			if (!checkTipoProducao || (checkTipoProducao && tipoProducaoId == pares.getKey().getId())) {				
				SelectItemGroup group = new SelectItemGroup(pares.getKey().getNome());
				List<SelectItem> select = ComboBoxUtil.toSelectItens(pares.getValue(), "id", "nome");
				group.setSelectItems(select.toArray(new SelectItem[select.size()]));
				comboSubtipo.add(group);
			}
		}
		
		return comboSubtipo;
	}
	
	public List<SelectItem> getTiposEvento(){
		if (tiposEvento.isEmpty()) {
			this.tiposEvento = tipoEventoDao.findAllAtivo();
			return ComboBoxUtil.toSelectItens(tiposEvento, "id", "nome");
		}
		return ComboBoxUtil.toSelectItens(tiposEvento, "id", "nome");
	}

	public ControladorPaginacaoListagem getControladorPaginacao() {
		return controladorPaginacao;
	}

	public void setControladorPaginacao(ControladorPaginacaoListagem controladorPaginacao) {
		this.controladorPaginacao = controladorPaginacao;
	}

	public boolean isCheckTipoProducao() {
		return checkTipoProducao;
	}

	public void setCheckTipoProducao(boolean checkTipoProducao) {
		this.checkTipoProducao = checkTipoProducao;
	}

	public boolean isCheckSubtipoProducao() {
		return checkSubtipoProducao;
	}

	public void setCheckSubtipoProducao(boolean checkSubtipoProducao) {
		this.checkSubtipoProducao = checkSubtipoProducao;
	}

	public boolean isCheckTipoEvento() {
		return checkTipoEvento;
	}

	public void setCheckTipoEvento(boolean checkTipoEvento) {
		this.checkTipoEvento = checkTipoEvento;
	}

	public boolean isCheckNomeEvento() {
		return checkNomeEvento;
	}

	public void setCheckNomeEvento(boolean checkNomeEvento) {
		this.checkNomeEvento = checkNomeEvento;
	}

	public boolean isCheckAnoEvento() {
		return checkAnoEvento;
	}

	public void setCheckAnoEvento(boolean checkAnoEvento) {
		this.checkAnoEvento = checkAnoEvento;
	}

	public long getTipoProducaoId() {
		return tipoProducaoId;
	}

	public void setTipoProducaoId(long tipoProducaoId) {
		this.tipoProducaoId = tipoProducaoId;
	}

	public long getSubtipoProducaoId() {
		return subtipoProducaoId;
	}

	public void setSubtipoProducaoId(long subtipoProducaoId) {
		this.subtipoProducaoId = subtipoProducaoId;
	}

	public long getTipoEventoId() {
		return tipoEventoId;
	}

	public void setTipoEventoId(long tipoEventoId) {
		this.tipoEventoId = tipoEventoId;
	}

	public String getNomeEvento() {
		return nomeEvento;
	}

	public void setNomeEvento(String nomeEvento) {
		this.nomeEvento = nomeEvento;
	}

	public Integer getAnoEvento() {
		return anoEvento;
	}

	public void setAnoEvento(Integer anoEvento) {
		this.anoEvento = anoEvento;
	}

	public List<EventoIndicacaoDestaque> getEventos() {
		return eventos;
	}

	public void setEventos(List<EventoIndicacaoDestaque> eventos) {
		this.eventos = eventos;
	}
	
}
