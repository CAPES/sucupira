package br.gov.capes.sucupira.coletaonline.jsf;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;
import javax.servlet.http.HttpSession;

import org.richfaces.event.DropEvent;

import br.gov.capes.arq.componente.dominio.OrdemItemListagem;
import br.gov.capes.arq.componente.jsf.ControladorOrdemItensListagem;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.FormularioDinamicoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dao.FormularioMetadadoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dominio.DetalheMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.ItemFormularioDinamico;
import br.gov.capes.sucupira.coletaonline.dominio.MetadadosPrograma;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorFormularioDinamicoPrograma;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorFormularioMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorFormularioMetadadoProgramaCopy;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioEventoDao;
import br.gov.capes.sucupira.gestaoppg.dao.EventoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.gestaoppg.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

/**
 * Responsável por realizar as operações que envolvem os formulários de Metadados do Programa
 * 
 * @author Jusabe Samuel
 *
 */
@Named
@SessionScoped
public class FormularioMetadadoProgramaMBean extends SucupiraMBean<FormularioMetadadoPrograma> {
	
	private static final long TODAS_MODALIDADES = -1;
	
	/** Transação usada nas operações do bean. */
	private static final String TRANSACAO_GERENCIAR = "gestaoppg_formularioDinamico_gerenciar";
	private static final String TRANSACAO_LISTAR_VISUALIZAR = "gestaoppg_formularioDinamico_ListarVisualizar";

	/** Páginas */
	public final static String INDEX = "/gestao_planejamento/index";
	public final static String LISTAGEM = "/gestao_planejamento/formularioMetadadoPrograma/listaFormularioMetadadoPrograma";
	public final static String VIEW_FORMULARIO = "/gestao_planejamento/formularioMetadadoPrograma/viewFormularioMetadadoPrograma";
	public final static String VIEW_METADADO = "/gestao_planejamento/formularioMetadadoPrograma/viewMetadadoPrograma";
	
	public final static String FORM_DADOS_GERAIS = "/gestao_planejamento/formularioMetadadoPrograma/forms/formDadosGerais";
	public final static String FORM_ITEM_QUESITO = "/gestao_planejamento/formularioMetadadoPrograma/forms/formItensQuesitos";
	public final static String FORM_RESUMO = "/gestao_planejamento/formularioMetadadoPrograma/forms/formResumo";
	
	private final static Integer ABA_DADOS_GERAIS = 1;
	private final static Integer ABA_ITEM_QUESITO = 2;
	private final static Integer ABA_RESUMO = 3;
	private final static Integer ABA_LISTAGEM = 4;
	
	/** Responsável por realizar as operações de persistência referente aos Metadados do programa */
	@EJB
	private ProcessadorFormularioMetadadoPrograma processador;
	
	@EJB
	private ProcessadorFormularioDinamicoPrograma processadorDinamico;
	
	/** Responsável por realizar as operações de persistência referente aos Metadados do programa */
	@EJB
	private ProcessadorFormularioMetadadoProgramaCopy processadorCopy;

	@Inject
	private ControladorPaginacaoListagem controladorPaginacao;
	
	@Inject
	private ControladorOrdemItensListagem<MetadadosPrograma> controladorOrdemMetadados;
		
	@Inject
	private ControladorOrdemItensListagem<DetalheMetadadoPrograma> controladorOrdemDetalhe;
	
	/** Representa o Metadado do programa */
	private MetadadosPrograma metadadoPrograma;
	
	/** Representa o detalhe de Metadado do programa */
	private DetalheMetadadoPrograma detalheMetadadoPrograma;
	
	/** Representa uma lista de metadados */
	private List<FormularioMetadadoPrograma> formularios;
	
	private FormularioMetadadoPrograma formularioCopia;
	
	private List<MetadadosPrograma> metadados;
	
	private MetadadosPrograma metadado;
	
	/** Variável usada na visualização do metadado */
	private MetadadosPrograma metadadoProgramaView;
	
	private FormularioMetadadoPrograma formularioOrigem;
	
	private ItemFormularioDinamico item;
	
	private ItemFormularioDinamico itemFormularioCondicional;
	
	/** Ano destino para cópia do formulário */
	private int anoDestino;
	
	/** Indica as abas numericamente e seus respectivos destinos */
	private Map<Integer, String> mapAbas;
	
	/** Indica quais abas já estão habilitadas para inserção de dados */
	private Map<Integer, Boolean> abasHabilitadas;
	
	private List<Evento> listaEventos;
	
	private List<ProgramaModalidade> listaModalidades;
	
	private boolean checkEvento,checkAnoBase,checkModalidade,checkEmRede,checkFormacao;
	
	private int anoBaseConsulta;
	
	private long idEventoConsulta;
	
	private long idModalidadeConsulta;
	
	private long idPeriodoAvaliacao;
	
	private boolean emRedeConsulta;
	
	private boolean formacaoConsulta;
	
	private int idTipoForm;
	
	private boolean tipoFormBasico=true;
	
	private int tipoVigencia=0;
	
	/** idPeriodoAvaliacaoCalendario, nomeQuadrienal, Lista com data inicio e data fim **/
	private Map<Long,Integer> datasQuadrienal;
	
	/**
	 * Construtor padrão
	 */
	public FormularioMetadadoProgramaMBean(){
		init();
	}
	
	public void reordenaMetadados(DropEvent e){
		Integer origem = (Integer) e.getDragValue();
		Integer destino = (Integer) e.getDropValue();
		
		if (origem > destino){
			Integer novaOrdemOrigem = origem;
			while (novaOrdemOrigem > destino){
				controladorOrdemMetadados.moveParaCima(novaOrdemOrigem);
				controladorOrdemMetadados.getObjeto(novaOrdemOrigem).setNrOrdemApresentacao(novaOrdemOrigem);
				novaOrdemOrigem--;
			}
		} else if (origem < destino){
			Integer novaOrdemOrigem = origem;
			while (novaOrdemOrigem < destino){
				controladorOrdemMetadados.moveParaBaixo(novaOrdemOrigem);
				controladorOrdemMetadados.getObjeto(novaOrdemOrigem).setNrOrdemApresentacao(novaOrdemOrigem);
				novaOrdemOrigem++;
			}
		}
	}
	
	public void reordenaDetalhes(DropEvent e){
		Integer origem = (Integer) e.getDragValue();
		Integer destino = (Integer) e.getDropValue();
		
		if (origem > destino){
			Integer novaOrdemOrigem = origem;
			while (novaOrdemOrigem > destino){
				controladorOrdemDetalhe.moveParaCima(novaOrdemOrigem);
				controladorOrdemDetalhe.getObjeto(novaOrdemOrigem).setNrOrdemApresentacao(novaOrdemOrigem);
				novaOrdemOrigem--;
			}
		} else if (origem < destino){
			Integer novaOrdemOrigem = origem;
			while (novaOrdemOrigem < destino){
				controladorOrdemDetalhe.moveParaBaixo(novaOrdemOrigem);
				controladorOrdemDetalhe.getObjeto(novaOrdemOrigem).setNrOrdemApresentacao(novaOrdemOrigem);
				novaOrdemOrigem++;
			}
		}
	}
	
	private void init() {
		obj = new FormularioMetadadoPrograma();
		
		mapAbas = new HashMap<Integer, String>();
		mapAbas.put(ABA_DADOS_GERAIS, FORM_DADOS_GERAIS);
		mapAbas.put(ABA_ITEM_QUESITO, FORM_ITEM_QUESITO);
		mapAbas.put(ABA_RESUMO, FORM_RESUMO);
		mapAbas.put(ABA_LISTAGEM, LISTAGEM);
		
		listaEventos = getDao(EventoDao.class).findAllAtivos(true, Evento.getEventosFormulario());
		listaModalidades = getGenericDao().findAll(ProgramaModalidade.class);
		datasQuadrienal = getDao(CalendarioEventoDao.class).findPeriodosAvaliacaoVigentes();

		checkEvento = checkAnoBase = checkModalidade = checkEmRede = checkFormacao = emRedeConsulta = formacaoConsulta = false;
		idEventoConsulta = 0;
		idModalidadeConsulta = 0;
		anoBaseConsulta = 0;
		idTipoForm = 1;
		tipoVigencia=0;
		idPeriodoAvaliacao=0;
	}
	
	@PostConstruct
	private void inicializador(){
		controladorPaginacao.iniciarConversacao();
	}
	
	public String entrarListagemFormulario() throws Exception{
		checkTransacao(TRANSACAO_LISTAR_VISUALIZAR);
		resetListagem();
		return consultar();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void resetListagem() {
		formularios = new ArrayList<FormularioMetadadoPrograma>();
	}
	
	private boolean validaConsulta(){
		erros = new ListaMensagens();
		
		if(checkEvento)
			ValidatorUtil.validateRequired(idEventoConsulta, "Evento", erros);
		
		if(checkModalidade)
			ValidatorUtil.validateRequired(idModalidadeConsulta, "Modalidade", erros);
		
		if(checkAnoBase)
			ValidatorUtil.validateRequired(anoBaseConsulta, "Ano Base", erros);
		
		if (erros.isEmpty())
			return true;
		else {
			addMensagens(erros);
			return false;
		}
	}
	
	/**
	 * Método de consulta formulários
	 * @return
	 * @throws Exception
	 */
	public String consultar() throws Exception {
		checkTransacao(TRANSACAO_LISTAR_VISUALIZAR);
		
		if (!validaConsulta())
			return null;
		
		anoDestino = CalendarUtil.getAnoAtual();
		formularioOrigem = null;
		
		controladorPaginacao.setPaginacao(new PaginacaoListagem(1));
		carregarDadosListagem();
		
		if(ValidatorUtil.isEmpty(formularios))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(LISTAGEM);
	}
	
	public void carregarDadosListagem() throws Exception {
		formularios = getDao(FormularioMetadadoProgramaDao.class).findGeral(checkAnoBase ? anoBaseConsulta : 0, checkEvento ? idEventoConsulta : 0, 
				checkModalidade, (idModalidadeConsulta != TODAS_MODALIDADES) ? idModalidadeConsulta : null, checkEmRede, emRedeConsulta, 
				checkFormacao, formacaoConsulta, controladorPaginacao.getPaginacao());
	}
	
	/**
	 * Resposável por redirecionar para a próxima aba
	 * 
	 * @return
	 * @throws Exception 
	 * @throws ParseException 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public String proximaAba(int nrAbaAtual) throws Exception {
		String retorno = null;
		
		carregaObjetoOrdemListagem();
		
		if(nrAbaAtual==1) {
			carregaPeriodo();
			getMBean(FormularioMetadadoAvancadoMBean.class).init();
		}
		
		if(validateAba(nrAbaAtual)){
			HttpSession session = getCurrentSession();
			session.setAttribute("nr_aba_atual", nrAbaAtual);
			
			abasHabilitadas.put(nrAbaAtual, true);
			
			metadadoPrograma = new MetadadosPrograma();
			detalheMetadadoPrograma = new DetalheMetadadoPrograma();
			
			verificaCarregaDadosUnicoMetadado();
			
			if(cadastrar(nrAbaAtual))
				retorno = mapAbas.get(nrAbaAtual+1);
		}
		
		return retorno;
	}

	private void carregaObjetoOrdemListagem() {
		obj.setMetadados(new ArrayList<MetadadosPrograma>());
		for(OrdemItemListagem<MetadadosPrograma> item : controladorOrdemMetadados.getItens()){
			if (!obj.isShowItens()){
				item.getObjeto().setDetalhesMetadadoPrograma(new ArrayList<DetalheMetadadoPrograma>());
				for (OrdemItemListagem<DetalheMetadadoPrograma> detalhe : controladorOrdemDetalhe.getItens()){
					detalhe.getObjeto().setNrOrdemApresentacao(detalhe.getNrOrdem());
					item.getObjeto().getDetalhesMetadadoPrograma().add(detalhe.getObjeto());
				}
			}
			item.getObjeto().setNrOrdemApresentacao(item.getNrOrdem());
			obj.getMetadados().add(item.getObjeto());
		}
	}

	private void verificaCarregaDadosUnicoMetadado() {
		if(!obj.isShowItens()){
			if(obj.getMetadados().isEmpty()){
				metadadoPrograma.setNmItemPropostaPrograma("Quesito Genérico");
				metadadoPrograma.setNrOrdemApresentacao(1);
				metadadoPrograma.setDetalhesMetadadoPrograma(new ArrayList<DetalheMetadadoPrograma>());
				obj.getMetadados().add(metadadoPrograma);
			}
			
			metadadoPrograma = obj.getMetadados().get(0);
			carregaOrdemListagemDetalhe();
		}
	}

	private void carregaOrdemListagemDetalhe() {
		controladorOrdemDetalhe.reseta();
		if (ValidatorUtil.isNotEmpty(metadadoPrograma.getDetalhesMetadadoPrograma())){
			
			Collections.sort(metadadoPrograma.getDetalhesMetadadoPrograma(), new Comparator<DetalheMetadadoPrograma>() {

				@Override
				public int compare(DetalheMetadadoPrograma o1, DetalheMetadadoPrograma o2) {
					if (o1.getNrOrdemApresentacao() > o2.getNrOrdemApresentacao())
						return 1;
					else if (o1.getNrOrdemApresentacao() < o2.getNrOrdemApresentacao())
						return -1;
					else
						return 0;
				}
			});
			
			for (DetalheMetadadoPrograma d : metadadoPrograma.getDetalhesMetadadoPrograma())
				controladorOrdemDetalhe.adicionaItem(d);
		}
	}
	
	/**
	 * Responsável por mudar de aba
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String mudarAba(int nrAbaAtual, int nrProxAba) throws DAOException{
		
		String retorno = null;
	
		if(abasHabilitadas.get(nrProxAba) && validateAba(nrAbaAtual))
			retorno = mapAbas.get(nrProxAba);
		
		return retorno;
	}
	
	/**
	 * Valida os dados da aba atual
	 * @param numeroAba
	 * @return
	 */
	private boolean validateAba(int numeroAba) {
		
		boolean valid = true; 
		
		if(numeroAba == ABA_DADOS_GERAIS) {
			valid = validateDadosGerais();
			HttpSession session = getCurrentSession();
			session.setAttribute("form_metadados", obj);
			session.setAttribute("nr_aba_atual", ABA_DADOS_GERAIS);
		}
		else if(numeroAba == ABA_ITEM_QUESITO)
			valid = validateItensQuesitos();
		
		return valid;
	}
	
	/**
	 * Valida os campos da aba Dados Gerais
	 * @return
	 */
	private boolean validateDadosGerais() {
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getNome(), "Nome", lista);
		ValidatorUtil.validateRequired(obj.getEvento(), "Evento", lista);
		
		if(tipoVigencia == 1)
			ValidatorUtil.validateRequired(obj.getAnoBase(), "Ano Base", lista);
		else if(obj.getEvento().isColetaInformacao())
			ValidatorUtil.validateRequired(idPeriodoAvaliacao, "Período", lista);
		
		if(ValidatorUtil.isNotEmpty(obj.getEvento()) && obj.getEvento().isColetaInformacao())
			ValidatorUtil.validateRequired(obj.getModalidade(), "Modalidade", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Valida os campos da aba Dados Gerais
	 * @return
	 */
	private boolean validateItensQuesitos() {
		ListaMensagens lista = new ListaMensagens();
		
		if(ValidatorUtil.validateRequiredData(obj.getMetadados(), lista, "É necessário que haja pelo menos um quesito adicionado ao formulário.")){
			for(MetadadosPrograma m : obj.getMetadados()){
				ValidatorUtil.validateRequired(m.getDetalhesMetadadoPrograma(), lista, "É necessário que o quesito "+m.getNmItemPropostaPrograma()+" tenha pelo menos um item associado.");
			}
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Ponto de entrada para começar o cadastro do formulário
	 * 
	 * @return
	 */
	public String preCadastrarFormulario() {
		checkTransacao(TRANSACAO_GERENCIAR);
		init();
		iniciarOperacao();
		getMBean(FormularioMetadadoAvancadoMBean.class).reset();
		getMBean(FormularioMetadadoAvancadoMBean.class).setTipoFormAvancado(true);
		obj.init();
		obj.setModalidade(new ProgramaModalidade());
		
		metadadoPrograma = new MetadadosPrograma();
		detalheMetadadoPrograma = new DetalheMetadadoPrograma();
		
		controladorOrdemMetadados.reseta();
		controladorOrdemDetalhe.reseta();
		
		int i = 0;
		abasHabilitadas = new HashMap<Integer, Boolean>();
		while(i < mapAbas.size())
			abasHabilitadas.put(++i, i==1);
		
		return redirect(mapAbas.get(ABA_DADOS_GERAIS));
	}
	
	/**
	 * Adiciona um Item do formulário
	 * @param e
	 */
	public String adicionarMetadado() {
		checkTransacao(TRANSACAO_GERENCIAR);
		
		if(validateMetadado()){
			metadadoPrograma.setSelecionado(true);

			metadadoPrograma.setDetalhesMetadadoPrograma(new ArrayList<DetalheMetadadoPrograma>());
			for (OrdemItemListagem<DetalheMetadadoPrograma> item : controladorOrdemDetalhe.getItens()){
				item.getObjeto().setNrOrdemApresentacao(item.getNrOrdem());
				metadadoPrograma.getDetalhesMetadadoPrograma().add(item.getObjeto());
			}
			
			if(metadadoPrograma.getNrOrdemApresentacao() == 0){
				obj.getMetadados().add(metadadoPrograma);
				controladorOrdemMetadados.adicionaItem(metadadoPrograma);
			} else {
				controladorOrdemMetadados.substituiItem(new Long(metadadoPrograma.getNrOrdemApresentacao()).intValue(), metadadoPrograma);
			}
			
			metadadoPrograma = new MetadadosPrograma();
			detalheMetadadoPrograma = new DetalheMetadadoPrograma();
			metadadoPrograma.setDetalhesMetadadoPrograma(new ArrayList<DetalheMetadadoPrograma>());
			
			controladorOrdemDetalhe.reseta();
		}
		
		return mapAbas.get(2);
	}
	
	public String cancelaMetadado(){
		metadadoPrograma = new MetadadosPrograma();
		
		detalheMetadadoPrograma = new DetalheMetadadoPrograma();
		controladorOrdemDetalhe.reseta();
		
		return null;
	}
	
	/**
	 * Carrega os dados do item para que seja alterado
	 */
	public void preAlterarMetadado(){
		checkTransacao(TRANSACAO_GERENCIAR);
		int nrOrdem = getParameterInt("nr_ordem_quesito");
		metadadoPrograma = CloneUtil.cloneCloneable(controladorOrdemMetadados.getObjeto(nrOrdem));
		metadadoPrograma.setNrOrdemApresentacao(nrOrdem);
		
		carregaOrdemListagemDetalhe();
		
	}
	
	/**
	 * Valida o item a ser adicionado
	 * @param e
	 * @return
	 */
	private boolean validateMetadado() {
		
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(metadadoPrograma.getNmItemPropostaPrograma(), "Quesito", lista);
		if(ValidatorUtil.isEmpty(metadadoPrograma.getDetalhesMetadadoPrograma()))
			lista.addErro("É necessário que haja pelo menos um item associado ao quesito.");
		
		addMensagens(lista);
		
		return lista.isEmpty();
		
	}

	/**
	 * Adiciona um quesito na lista
	 * 
	 * @return
	 */
	public void adicionarDetalhe(AjaxBehaviorEvent e) {
		checkTransacao(TRANSACAO_GERENCIAR);
		
		if(metadadoPrograma.getDetalhesMetadadoPrograma() == null)
			metadadoPrograma.setDetalhesMetadadoPrograma(new ArrayList<DetalheMetadadoPrograma>());
		
		if(obj.getEvento().isColetaInformacao()){
			detalheMetadadoPrograma.setTipoDado("A");
		}else{
			if(!detalheMetadadoPrograma.isPossuiInforAdicional()){
				detalheMetadadoPrograma.setTipoDado("A");
				detalheMetadadoPrograma.setQtCaracteres(10000);
				detalheMetadadoPrograma.setDescricao(null);
			}
		}
		
		if(validateDetalhe(e)){
			detalheMetadadoPrograma.setSelecionado(true);
			
			if(detalheMetadadoPrograma.getNrOrdemApresentacao() == 0){
				metadadoPrograma.getDetalhesMetadadoPrograma().add(detalheMetadadoPrograma);
				controladorOrdemDetalhe.adicionaItem(detalheMetadadoPrograma);
			} else {
				controladorOrdemDetalhe.substituiItem(new Long(detalheMetadadoPrograma.getNrOrdemApresentacao()).intValue(), detalheMetadadoPrograma);
			}
			
			detalheMetadadoPrograma = new DetalheMetadadoPrograma();
		}
	}
	
	public void cancelaDetalhe(AjaxBehaviorEvent e){
		detalheMetadadoPrograma = new DetalheMetadadoPrograma();
	}
	
	/**
	 * Valida o quesito antes de adicionar na lista ou alterar
	 * 
	 * @param e
	 * @return
	 */
	private boolean validateDetalhe(AjaxBehaviorEvent e) {
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(detalheMetadadoPrograma.getNmDetalheMetadadoPrograma(), "Item", lista);
		ValidatorUtil.validateRequired(detalheMetadadoPrograma.getQtCaracteres(), "Quantidade de caracteres", lista);
		ValidatorUtil.validateRequired(detalheMetadadoPrograma.getTipoDado(), "Tipo do Dado", lista);
		ValidatorUtil.validateMaxCaracteres(detalheMetadadoPrograma.getNmDetalheMetadadoPrograma(), 1000, "Item", lista);
		
		if(detalheMetadadoPrograma.isPossuiInforAdicional())
			ValidatorUtil.validateRequired(detalheMetadadoPrograma.getDescricao(), "Descrição do Item da Informação Adicional", lista);
		
		for(DetalheMetadadoPrograma d : metadadoPrograma.getDetalhesMetadadoPrograma()) {
			if(d.getNmDetalheMetadadoPrograma().trim().equals(detalheMetadadoPrograma.getNmDetalheMetadadoPrograma().trim()) && d.getNrOrdemApresentacao() != detalheMetadadoPrograma.getNrOrdemApresentacao()) {
				lista.addErro("Já existe um item cadastrado com o nome informado.");
				break;
			}
		}
		
		if(!lista.isEmpty())
			addMensagensAjax(lista, e.getComponent().getClientId());
		
		return lista.isEmpty();
	}
	
	/**
	 * Carrega os dados do quesito para serem alterados
	 */
	public void preAlterarDetalhe() {
		checkTransacao(TRANSACAO_GERENCIAR);
		int nr_ordem = getParameterInt("nr_ordem_item");
		detalheMetadadoPrograma = CloneUtil.cloneCloneable(controladorOrdemDetalhe.getObjeto(nr_ordem));
		detalheMetadadoPrograma.setNrOrdemApresentacao(nr_ordem);
		detalheMetadadoPrograma.setPossuiInforAdicional(controladorOrdemDetalhe.getObjeto(nr_ordem).isPossuiInforAdicional());

	}
	
	/**
	 * Remove um quesito previamente adicionado da lista
	 * 
	 * @return
	 */
	public void removerDetalhe(AjaxBehaviorEvent e) {
		checkTransacao(TRANSACAO_GERENCIAR);
		
		int nrOrdem = getParameterInt("nr_ordem_item");
		
		if(ValidatorUtil.isEmpty(metadadoPrograma.getDetalhesRemovidos()))
			metadadoPrograma.setDetalhesRemovidos(new ArrayList<DetalheMetadadoPrograma>());

		DetalheMetadadoPrograma removido = controladorOrdemDetalhe.getObjeto(nrOrdem);
		if(removido.getId() > 0)
			metadadoPrograma.getDetalhesRemovidos().add(removido);
		
		detalheMetadadoPrograma = new DetalheMetadadoPrograma();
		
		controladorOrdemDetalhe.removeItem(nrOrdem);
	}
	
	/**
	 * Remove um quesito previamente adicionado da lista
	 * 
	 * @return
	 */
	public String removerMetadado() {
		checkTransacao(TRANSACAO_GERENCIAR);
		
		int nrOrdem = getParameterInt("nr_ordem_quesito");
		
		if(ValidatorUtil.isEmpty(obj.getMetadadosRemovidos()))
			obj.setMetadadosRemovidos(new ArrayList<MetadadosPrograma>());

		MetadadosPrograma removido = controladorOrdemMetadados.getObjeto(nrOrdem);
		if(removido.getId() > 0)
			obj.getMetadadosRemovidos().add(removido);
		
		metadadoPrograma = new MetadadosPrograma();
		metadadoPrograma.setDetalhesMetadadoPrograma(new ArrayList<DetalheMetadadoPrograma>());
		detalheMetadadoPrograma = new DetalheMetadadoPrograma();
		
		controladorOrdemMetadados.removeItem(nrOrdem);
		
		return mapAbas.get(2);
	}

	/**
	 * Processa o cadastro do Metadado do Programa
	 * 
	 * @return
	 * @throws Exception 
	 */
	public boolean cadastrar(int nrAbaAtual) throws Exception{
		checkTransacao(TRANSACAO_GERENCIAR);
		
		boolean sucesso = false;
		
		if (ValidatorUtil.isEmpty(obj.getModalidade()))
			obj.setModalidade(null);
		
		if(!tipoFormBasico) 
			obj.setAvancado(true);
		
		if (ValidatorUtil.isNotEmpty(obj.getPeriodoAvaliacao())) {
			obj.setIdPeriodoAvaliacao(obj.getPeriodoAvaliacao().getId());
			obj.setQuadrienal(true);
		}
		
		if (nrAbaAtual == ABA_DADOS_GERAIS) {
			processador.cadastrar(obj);
		}else {
			processador.saveMetadados(obj);	
		}
		HttpSession session = getCurrentSession();
		session.setAttribute("form_metadados", obj);
		session.setAttribute("nr_aba_atual", 1);
		
		getMBean(FormularioMetadadoAvancadoMBean.class).init();
		
		if (ValidatorUtil.isEmpty(obj.getModalidade()))
			obj.setModalidade(null);
		
		if (ValidatorUtil.isEmpty(obj.getModalidade()))
			obj.setModalidade(new ProgramaModalidade());
		
		addMensagemInformacao("%s salvo com sucesso.", "Formulário da Proposta de Programa");
		
		if(ultimaAba(nrAbaAtual)){
			finalizarOperacao();
			consultar();
		}
		sucesso = true;
		
		return sucesso;
	}

	public List<SelectItem> getComboPeriodo(){
		return toSelectItens(getDao(CalendarioEventoDao.class).findPeriodosAvaliacao(), "id", "label");		
	}
	
	private void carregaPeriodo() {
		if(tipoVigencia==2) {
			obj.setQuadrienal(true);
			if(idPeriodoAvaliacao!=0) {				
				obj.setAnoBase(datasQuadrienal.get(idPeriodoAvaliacao));
				PeriodoAvaliacao periodoAvaliacao = new PeriodoAvaliacao();
				periodoAvaliacao.setId(idPeriodoAvaliacao);
				obj.setPeriodoAvaliacao(periodoAvaliacao);
			}
		}
	}
	
	/**
	 * Prepara o bean para a visualização de um Metadado do Programa
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public void visualizarFormulario() throws DAOException {
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);

		long idFormulario = getParameterLong("id_formulario");
		objView = getDao(FormularioMetadadoProgramaDao.class).findProjetadoById(idFormulario);

		if(objView.isAvancado()) {
			for(MetadadosPrograma m : objView.getMetadados()) {
				m.setItens(getDao(FormularioDinamicoProgramaDao.class).findItens(m.getId()));
			}
		}
	}
	
	/**
	 * Responsável por visualizar os dados do item
	 */
	public void visualizarItem(){
		int nrOrdem = getParameterInt("nr_ordem_quesito");
		if(nrOrdem > 0){
			metadadoProgramaView = controladorOrdemMetadados.getObjeto(nrOrdem);
		}
	}
	
	/**
	 * Prepara o bean para a alteração de um Metadado do Programa
	 * 
	 * @return
	 */
	public String preAlterarFormulario() throws Exception{
		checkTransacao(TRANSACAO_GERENCIAR);
		
		long idFormulario = getParameterLong("id_formulario");
		init();
		iniciarOperacao();
		getMBean(FormularioMetadadoAvancadoMBean.class).reset();
		obj = getDao(FormularioMetadadoProgramaDao.class).findProjetadoById(idFormulario);
		
		if(!obj.isQuadrienal()) {
			FormularioMetadadoPrograma target = (FormularioMetadadoPrograma) getDao(FormularioMetadadoProgramaDao.class).findByPrimaryKey(FormularioMetadadoPrograma.class, idFormulario);
			obj.setQuadrienal(target.isQuadrienal());
			obj.setIdPeriodoAvaliacao(target.getIdPeriodoAvaliacao());			
		}
		
		if(obj.getMetadados() == null)
			obj.setMetadados(new ArrayList<MetadadosPrograma>());
		
		if(obj.isQuadrienal()) {
			tipoVigencia=2;
			idPeriodoAvaliacao=obj.getIdPeriodoAvaliacao();
		}
		else
			tipoVigencia=1;
		
		if(obj.isAvancado())
			getMBean(FormularioMetadadoAvancadoMBean.class).setTipoFormAvancado(true);
		
		metadadoPrograma = new MetadadosPrograma();
		metadadoPrograma.setDetalhesMetadadoPrograma(new ArrayList<DetalheMetadadoPrograma>());
		detalheMetadadoPrograma = new DetalheMetadadoPrograma();
		
		controladorOrdemMetadados.reseta();
		controladorOrdemDetalhe.reseta();
		
		verificaCarregaDadosUnicoMetadado();
		
		carregaOrigemListagemMetadado();
		
		for (MetadadosPrograma metadado : obj.getMetadados()) {
			List<ItemFormularioDinamico> itens =  getDao(FormularioMetadadoProgramaDao.class).findItens(metadado.getId());
			if(!ValidatorUtil.isEmpty(itens)) {
				tipoFormBasico=false;
				metadado.setItens(itens);
			}			
		}
		
		HttpSession session = getCurrentSession();
		session.setAttribute("form_metadados", obj);
		session.setAttribute("nr_aba_atual", 1);
		
		getMBean(FormularioMetadadoAvancadoMBean.class).init();
	
		int i = 0;
		abasHabilitadas = new HashMap<Integer, Boolean>();
		while(i < mapAbas.size())
			abasHabilitadas.put(++i, true);
		
		return mapAbas.get(1);
	}

	private void carregaOrigemListagemMetadado() {
		controladorOrdemMetadados.reseta();
		if (ValidatorUtil.isNotEmpty(obj.getMetadados())){
			
			Collections.sort(obj.getMetadados(), new Comparator<MetadadosPrograma>() {
				
				@Override
				public int compare(MetadadosPrograma o1, MetadadosPrograma o2) {
					if (o1.getNrOrdemApresentacao() > o2.getNrOrdemApresentacao())
						return 1;
					else if (o1.getNrOrdemApresentacao() < o2.getNrOrdemApresentacao())
						return -1;
					else
						return 0;
				}
			});
			
			for (MetadadosPrograma m : obj.getMetadados())
				controladorOrdemMetadados.adicionaItem(m);
		}
	}
	
	/**
	 * Remove o Metadado do Programa escolhido
	 * 
	 * @return
	 * @throws Exception
	 */
	public String removerFormulario() throws Exception {
		checkTransacao(TRANSACAO_GERENCIAR);
		
		long idFormulario = getParameterLong("id_formulario");
		FormularioMetadadoPrograma f = getGenericDao().findByPrimaryKey(FormularioMetadadoPrograma.class, idFormulario);
		
		if(f != null)
			processador.remover(f);
		
		addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Formulário da Proposta de Programa");
		
		return redirect(consultar());
	}
	
	/**
	 * Seleciona o formuário para ser copiado
	 * @param f
	 * @return
	 */
	public String preCopiarFormulario(FormularioMetadadoPrograma f){
		formularioOrigem = f;
		anoDestino = CalendarUtil.getAnoAtual();
		return null;
	}
	
	/**
	 * Copia o formulário
	 * @return
	 * @throws Exception 
	 */
	public String copiarFormulario() throws Exception{
		
		ListaMensagens erros = new ListaMensagens();
		ValidatorUtil.validateRequired(anoDestino, "Ano destino", erros);
		ValidatorUtil.validateRequired(formularioOrigem, "Formulário", erros);
		
		if(erros.isEmpty()){
			processadorCopy.copiarFormulario(formularioOrigem, anoDestino, getUsuarioLogado());
			addMensagemInformacao("A cópia do formulário pode levar alguns minutos. Em breve será enviado um email informando que o processo foi finalizado.");
		}else{
			addMensagens(erros);
		}
		
		return redirect(LISTAGEM);
	}
	
	public boolean abaHabilitada(int aba) {
		return abasHabilitadas.get(aba);
	}
	
	/**
	 * Verifica se está na ultima aba do cadastro
	 * @return
	 */
	public boolean ultimaAba(int nrAba){
		return (mapAbas.size() - nrAba) == 1;
	}
	
	/**
	 * Atualiza as informações do ano e do combo
	 * @param e
	 */
	public void onChangeComboEvento(AjaxBehaviorEvent e){
		obj.setAnoBase(0);
		obj.setEmRede(false);
		obj.setProgramaFormacao(false);
		obj.setModalidade(new ProgramaModalidade());
		
		if(obj.getEvento().getId() > 0){
			
			if (listaEventos.contains(obj.getEvento()))
				obj.setEvento(CloneUtil.clone(listaEventos.get(listaEventos.indexOf(obj.getEvento()))));
			
			if(!obj.getEvento().isColetaInformacao())
				obj.setAnoBase(FormularioMetadadoPrograma.TODOS_ANOS);
		}
	}
	
	/**
	 * Método acionado quando o combo de modalidade é alterado
	 * @param e
	 */
	public void onChangeComboModalidade(ValueChangeEvent e){
		
		long idModalidade = (long) e.getNewValue();
		obj.setProgramaFormacao(false);
		
		if (idModalidade == 0)
			obj.setModalidade(new ProgramaModalidade());
		else
			obj.setModalidade(listaModalidades.get(listaModalidades.indexOf(new ProgramaModalidade(idModalidade))));
	}
	
	/**
	 * Verifica se o combo de ano está habilitado
	 * @return
	 */
	public boolean isHabilitadoCamposEvento(){
		return obj.getEvento().isColetaInformacao();
	}
	
	/**
	 * Verifica se o check de 'Programa em forma associativa' está habilitado e a modalidade do programa é PROFISSIONAL
	 * @return
	 */
	public boolean isHabilitadoCamposFormacao(){
		return obj.getEvento().isColetaInformacao() && ValidatorUtil.isNotEmpty(obj.getModalidade()) && obj.getModalidade().isProfissional() && obj.isEmRede();
	}
	
	/**
	 * Responsável em recuperar os tipos de dados
	 * 
	 * @return
	 */
	public List<SelectItem> getTiposDados(){
		List<SelectItem> tipos = new ArrayList<SelectItem>();
		
		tipos.add(new SelectItem("A", "Alfanumérico"));
		if(!obj.getEvento().isColetaInformacao())
			tipos.add(new SelectItem("N", "Numérico"));
		
		return tipos;
	}
	
	/**
	 * Retorna todos os anos possíveis em um combo
	 * @return
	 */
	public List<SelectItem> getAnos(){
		List<SelectItem> lista = new ArrayList<SelectItem>();
		
		if(obj.getEvento().getId() > 0){
		
			if(obj.getEvento().isColetaInformacao()){
				ComboBoxMBean comboBox = new ComboBoxMBean();
				lista.addAll(comboBox.getAnosColeta());
			}else
				lista.add(new SelectItem(-1, "Todos"));
		}
		
		return lista;
	}
	
	/**
	 * Retorna todos os anos possíveis em um combo
	 * @return
	 * @throws Exception 
	 */
	public List<SelectItem> getModalidadesConsulta() throws Exception{
		List<SelectItem> lista = new ArrayList<SelectItem>();
		ComboBoxMBean comboBox = new ComboBoxMBean();
		lista.addAll(comboBox.getModalidadesPrograma());
		lista.add(new SelectItem(TODAS_MODALIDADES, "TODAS AS MODALIDADES"));
		
		return lista;
	}
	
	/**
	 * Retorna todos os anos possíveis em um combo
	 * @return
	 */
	public List<SelectItem> getAnosConsulta(){
		List<SelectItem> lista = new ArrayList<SelectItem>();
		ComboBoxMBean comboBox = new ComboBoxMBean();
		lista.addAll(comboBox.getAnosColeta());
		lista.add(new SelectItem(FormularioMetadadoPrograma.TODOS_ANOS, "TODOS OS ANOS"));
		
		return lista;
	}
	
	/**
	 * Método responsável por cancelar uma operação
	 * 
	 * @return
	 */
	@Override
	public String cancelar(){

		String retorno = null;
		
		finalizarOperacao();

		if(isAlterar())
			retorno = LISTAGEM;
		else if(getModuloObjAtual() != null)
			retorno = getModuloObjAtual().getPagina();

		return redirect(retorno);
	}
	
	public int getTodosAnos(){
		return FormularioMetadadoPrograma.TODOS_ANOS;
	}
	
	public boolean isPermiteCopiar(FormularioMetadadoPrograma form){
		return form.getEvento().isColetaInformacao() && !form.isAvancado();
	}
	
	public boolean isAutorizadoGerenciar(){
		return BeanUtil.getBean(SegurancaMBean.class).isAutorizado(TRANSACAO_GERENCIAR);
	}
	
	public DetalheMetadadoPrograma getDetalheMetadadoPrograma() {
		return detalheMetadadoPrograma;
	}

	public void setDetalheMetadadoPrograma(DetalheMetadadoPrograma detalheMetadadoPrograma) {
		this.detalheMetadadoPrograma = detalheMetadadoPrograma;
	}

	public MetadadosPrograma getMetadadoPrograma() {
		return metadadoPrograma;
	}

	public void setMetadadoPrograma(MetadadosPrograma metadadoPrograma) {
		this.metadadoPrograma = metadadoPrograma;
	}

	public List<FormularioMetadadoPrograma> getFormularios() {
		return formularios;
	}

	public void setFormularios(List<FormularioMetadadoPrograma> formularios) {
		this.formularios = formularios;
	}

	public Map<Integer, String> getMapAbas() {
		return mapAbas;
	}

	public void setMapAbas(Map<Integer, String> mapAbas) {
		this.mapAbas = mapAbas;
	}

	public Map<Integer, Boolean> getAbasHabilitadas() {
		return abasHabilitadas;
	}

	public void setAbasHabilitadas(Map<Integer, Boolean> abasHabilitadas) {
		this.abasHabilitadas = abasHabilitadas;
	}

	public MetadadosPrograma getMetadadoProgramaView() {
		return metadadoProgramaView;
	}

	public void setMetadadoProgramaView(MetadadosPrograma metadadoProgramaView) {
		this.metadadoProgramaView = metadadoProgramaView;
	}

	public int getAnoDestino() {
		return anoDestino;
	}

	public void setAnoDestino(int anoDestino) {
		this.anoDestino = anoDestino;
	}

	public FormularioMetadadoPrograma getFormularioOrigem() {
		return formularioOrigem;
	}

	public void setFormularioOrigem(FormularioMetadadoPrograma formularioOrigem) {
		this.formularioOrigem = formularioOrigem;
	}

	public ControladorPaginacaoListagem getControladorPaginacao() {
		return controladorPaginacao;
	}

	public void setControladorPaginacao(ControladorPaginacaoListagem controladorPaginacao) {
		this.controladorPaginacao = controladorPaginacao;
	}

	public boolean isCheckEvento() {
		return checkEvento;
	}

	public void setCheckEvento(boolean checkEvento) {
		this.checkEvento = checkEvento;
	}

	public boolean isCheckAnoBase() {
		return checkAnoBase;
	}

	public void setCheckAnoBase(boolean checkAnoBase) {
		this.checkAnoBase = checkAnoBase;
	}

	public boolean isCheckModalidade() {
		return checkModalidade;
	}

	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}

	public int getAnoBaseConsulta() {
		return anoBaseConsulta;
	}

	public void setAnoBaseConsulta(int anoBaseConsulta) {
		this.anoBaseConsulta = anoBaseConsulta;
	}

	public long getIdEventoConsulta() {
		return idEventoConsulta;
	}

	public void setIdEventoConsulta(long idEventoConsulta) {
		this.idEventoConsulta = idEventoConsulta;
	}

	public long getIdModalidadeConsulta() {
		return idModalidadeConsulta;
	}

	public void setIdModalidadeConsulta(long idModalidadeConsulta) {
		this.idModalidadeConsulta = idModalidadeConsulta;
	}

	public boolean isCheckEmRede() {
		return checkEmRede;
	}

	public void setCheckEmRede(boolean checkEmRede) {
		this.checkEmRede = checkEmRede;
	}

	public boolean isCheckFormacao() {
		return checkFormacao;
	}

	public void setCheckFormacao(boolean checkFormacao) {
		this.checkFormacao = checkFormacao;
	}

	public boolean isEmRedeConsulta() {
		return emRedeConsulta;
	}

	public void setEmRedeConsulta(boolean emRedeConsulta) {
		this.emRedeConsulta = emRedeConsulta;
	}

	public boolean isFormacaoConsulta() {
		return formacaoConsulta;
	}

	public void setFormacaoConsulta(boolean formacaoConsulta) {
		this.formacaoConsulta = formacaoConsulta;
	}
	
	public ControladorOrdemItensListagem<MetadadosPrograma> getControladorOrdemMetadados() {
		return controladorOrdemMetadados;
	}
	
	public ControladorOrdemItensListagem<DetalheMetadadoPrograma> getControladorOrdemDetalhe() {
		return controladorOrdemDetalhe;
	}

	public int getRadioTipoForm() {
		return idTipoForm;
	}

	public void setRadioTipoForm(int idTipoForm) {
		this.idTipoForm = idTipoForm;
	}

	public int getIdTipoForm() {
		return idTipoForm;
	}

	public void setIdTipoForm(int idTipoForm) {
		this.idTipoForm = idTipoForm;
	}

	public boolean isTipoFormBasico() {
		return tipoFormBasico;
	}

	public void setTipoFormBasico(boolean tipoFormBasico) {
		this.tipoFormBasico = tipoFormBasico;
	}

	public int getTipoVigencia() {
		return tipoVigencia;
	}

	public void setTipoVigencia(int tipoVigencia) {
		this.tipoVigencia = tipoVigencia;
	}

	public Map<Long, Integer> getDatasQuadrienal() {
		return datasQuadrienal;
	}

	public void setDatasQuadrienal(Map<Long, Integer> datasQuadrienal) {
		this.datasQuadrienal = datasQuadrienal;
	}

	public long getIdPeriodoAvaliacao() {
		return idPeriodoAvaliacao;
	}

	public void setIdPeriodoAvaliacao(long idPeriodoAvaliacao) {
		this.idPeriodoAvaliacao = idPeriodoAvaliacao;
	}

	public ItemFormularioDinamico getItem() {
		return item;
	}

	public void setItem(ItemFormularioDinamico item) {
		this.item = item;
	}

	public ItemFormularioDinamico getItemFormularioCondicional() {
		return itemFormularioCondicional;
	}

	public void setItemFormularioCondicional(ItemFormularioDinamico itemFormularioCondicional) {
		this.itemFormularioCondicional = itemFormularioCondicional;
	}

	public List<MetadadosPrograma> getMetadados() {
		return metadados;
	}

	public void setMetadados(List<MetadadosPrograma> metadados) {
		this.metadados = metadados;
	}

	public FormularioMetadadoPrograma getFormularioCopia() {
		return formularioCopia;
	}

	public void setFormularioCopia(FormularioMetadadoPrograma formularioCopia) {
		this.formularioCopia = formularioCopia;
	}

	public MetadadosPrograma getMetadado() {
		return metadado;
	}

	public void setMetadado(MetadadosPrograma metadado) {
		this.metadado = metadado;
	}
}
