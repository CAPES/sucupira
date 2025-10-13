package br.gov.capes.sucupira.pcn.jsf;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.ValueChangeEvent;
import javax.inject.Inject;
import javax.inject.Named;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.sucupira.gestaoppg.jsf.ArvoreAreaConhecimento;
import br.gov.capes.sucupira.pcn.dao.EnquadramentoDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorEnquadramento;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;
import br.gov.capes.sucupirabase.jsf.componente.ControladorListagemAreaAvaliacao;

@Named
@SessionScoped
public class EnquadramentoPropostaMBean extends SucupiraMBean implements ControladorListagemAreaAvaliacao {

	private final Logger LOGGER = LoggerFactory.getLogger(EnquadramentoPropostaMBean.class);
	
	private static final String TRANSACAO = "cursosNovos_realizarEnquadramento_gerenciar";
	
	private static final String LISTAGEM = "/cursos_novos/enquadramento/listaProposta";
	
	private static final String FORM_ENQUADRAMENTO = "/cursos_novos/enquadramento/formEnquadramento";
	
	@Inject
	private ControladorConsultaPropostaMBean controlador;
	
	@Inject
	private ControladorPaginacaoListagem componentePaginacao;
	
	@Inject
	private ConfirmacaoCpfSenha confirmacao;
	
	@Inject
	private ArvoreAreaConhecimento arvore;
	
	@Inject
	private EnquadramentoDao dao;
	
	@EJB
	private ProcessadorEnquadramento processador;
	
	private List<PropostaPrograma> listaProposta;
	
	private List<PropostaPrograma> listaPropostaSelecionada;
	
	private Map<PropostaPrograma,Boolean> selecionados;
	
	private String justificativa;
	
	private AreaAvaliacao area;
	
	private boolean alterarArea;
	
	private AreaConhecimento areaAlteracao;

	private boolean checkAll;
	
	private void reset() throws DAOException{
		listaProposta = new ArrayList<PropostaPrograma>();
		listaPropostaSelecionada = new ArrayList<PropostaPrograma>();
		selecionados = new HashMap<PropostaPrograma, Boolean>();
		justificativa = "";
		area = null;
		areaAlteracao = new AreaConhecimento();
		alterarArea = false;
		
		arvore.reset();
		controlador.reset();
		componentePaginacao.setPaginacao(new PaginacaoListagem(1));
		checkAll = false;
	}
	
	public String inicia() throws DAOException{
		checkTransacao(TRANSACAO);
		
		reset();
		
		configurarComponenteConsulta();
		iniciarConversacao();
		
		return redirect(LISTAGEM);
	}

	private void configurarComponenteConsulta(){
		controlador.reset();
		controlador.setExibeArea(true);
		controlador.setExibeIes(true);
		controlador.setExibeModalidade(true);
		controlador.setExibeNumeroAno(true);
		controlador.setExibePrograma(true);
		controlador.setExibeSituacao(true);
		controlador.setDisableArea(true);
		controlador.setDisableCheckArea(true);
		controlador.setCheckArea(true);
		
		controlador.setSituacaoCombo(new ArrayList<TipoSituacaoProposta>());
		controlador.getSituacaoCombo().add(TipoSituacaoProposta.novaValidadaTecnicamente());
		controlador.getSituacaoCombo().add(TipoSituacaoProposta.novaValidadaTecnicamentePendencia());
		controlador.getSituacaoCombo().add(TipoSituacaoProposta.novaHomologadaProReitor());
		
		controlador.iniciarConversacao();
	}
	
	public String consulta() throws Exception{
		controlador.resetFiltroConsulta();
		if (!controlador.validaFiltros())
			return null;
		
		componentePaginacao.setPaginacao(new PaginacaoListagem(1));
		carregarDadosListagem();
		
		if (listaProposta.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		return LISTAGEM;
	}
	
	@Override
	public void carregarDadosListagem() throws Exception {

			listaProposta = dao.findPropostaEnquadramento(controlador.getNumeroProposta(),controlador.getAnoPropostaConsulta(),
					controlador.getIdIesConsulta(),controlador.getNomeProgramaConsulta(),controlador.getIdModalidadeConsulta(), controlador.getIdSituacaoConsulta(),
					controlador.getIdAreaConsulta(),componentePaginacao.getPaginacao());

			if(this.checkAll){

				listaPropostaSelecionada = dao.findPropostaEnquadramento(controlador.getNumeroProposta(),controlador.getAnoPropostaConsulta(),
						controlador.getIdIesConsulta(),controlador.getNomeProgramaConsulta(),controlador.getIdModalidadeConsulta(), controlador.getIdSituacaoConsulta(),
						controlador.getIdAreaConsulta(), null);

				for (PropostaPrograma proposta : listaPropostaSelecionada ) {

					selecionados.put(proposta, true);
				}

			}
			else {
				selecionados.clear();
				listaPropostaSelecionada.clear();
			}
	}
	
	public String iniciaAnalise() throws DAOException{
		checkTransacao(TRANSACAO);
		
		listaPropostaSelecionada = new ArrayList<>();
		for (Entry<PropostaPrograma,Boolean> pares : selecionados.entrySet()){
			if (pares.getValue()){
				listaPropostaSelecionada.add(pares.getKey());
			}
		}
		
		if (listaPropostaSelecionada.isEmpty()){
			addMensagemErro("Nenhuma proposta foi selecionada.");
			return null;
		}
		
		arvore.reset();
		arvore.setAreaSelecionada(areaAlteracao);
		arvore.setAreaAutocomplete(areaAlteracao);
		arvore.setObj(areaAlteracao);
		
		return redirect(FORM_ENQUADRAMENTO);
	}
	
	/**
	 * @return
	 */
	private boolean valida() {
		erros = new ListaMensagens();
		if (listaPropostaSelecionada.isEmpty())
			erros.addErro("É necessário selecionar, ao menos, uma proposta para realizar o processo de enquadramento.");
		
		if (alterarArea){
			if(ValidatorUtil.validateRequired(areaAlteracao, erros, "Nova área de Avaliação não informada.")){
				if (areaAlteracao.getAreaAvaliacao().getId() >= AreaAvaliacao.ID_MAXIMO_AREA_CONHECIMENTO){
					erros.addErro("Área de avaliação não permitida para enquadramento.");
				}
			}
		}
		
		try {
			confirmacao.validate(getUsuarioLogado().getPessoaFisica(), erros);
		} catch (NegocioException e) {
			LOGGER.error("Erro ao veficar usuário logado.", e);
		}
		
		if (!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		
		return true;
	}
	
	public String enquadrar() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO);
		
		if (!valida())
			return null;
		
		processador.enquadrar(listaPropostaSelecionada, justificativa, ValidatorUtil.isNotEmpty(areaAlteracao) ? areaAlteracao : null);
		
		addMensagemInformacao("Proposta(s) enquadrada(s) com sucesso.");
		controlador.finalizarConversacao();
		finalizarConversacao();
		return inicia();
	}
	
	public void alteracaoArea(ValueChangeEvent e) throws DAOException{
		
		if (!((boolean) e.getNewValue())){
			areaAlteracao = new AreaConhecimento();
		}
		arvore.reset();
		arvore.setAreaSelecionada(areaAlteracao);
		arvore.setAreaAutocomplete(areaAlteracao);
		arvore.setObj(areaAlteracao);
	}
	
	public void buscarAreaAvaliacao(){
		areaAlteracao = getGenericDao().findByPrimaryKey(
				arvore.getAreaSelecionada());
	}
	
	public String cancelarOperacao(){
		return super.cancelar();
	}
	
	@Override
	public String cancelar() {
		try {
			return inicia();
		} catch (DAOException e) {
			LOGGER.error("Ocorreu um erro ao inicializar a árvore de áreas de conhecimento.",e);
			addMensagemErro("Ocorreu um erro ao inicializar a árvore de áreas de conhecimento.");
		}
		return super.cancelar();
	}
	
	@Override
	public String selecionaAreaAvaliacao(AreaAvaliacao a) {
		area = CloneUtil.clone(a);
		if (a.getId() != 0){
			controlador.setAreaAvaliacao(area);
		} else {
			controlador.setDisableArea(false);
			controlador.setDisableCheckArea(false);
			controlador.setCheckArea(false);
		}
		return null;
	}

	@Override
	public List<AreaAvaliacao> getAreasAvaliacao() {
		List<AreaAvaliacao> areas = dao.findAreaAvaliacaoVinculadaProposta();
		areas.add(new AreaAvaliacao(0,"TODAS AS ÁREAS DE AVALIAÇÃO"));
		return areas;
	}

	public ControladorConsultaPropostaMBean getControlador() {
		return controlador;
	}

	public void setControlador(ControladorConsultaPropostaMBean controlador) {
		this.controlador = controlador;
	}

	public ControladorPaginacaoListagem getComponentePaginacao() {
		return componentePaginacao;
	}

	public void setComponentePaginacao(ControladorPaginacaoListagem componentePaginacao) {
		this.componentePaginacao = componentePaginacao;
	}

	public List<PropostaPrograma> getListaProposta() {
		return listaProposta;
	}

	public void setListaProposta(List<PropostaPrograma> listaProposta) {
		this.listaProposta = listaProposta;
	}

	public List<PropostaPrograma> getListaPropostaSelecionada() {
		return listaPropostaSelecionada;
	}

	public void setListaPropostaSelecionada(List<PropostaPrograma> listaPropostaSelecionada) {
		this.listaPropostaSelecionada = listaPropostaSelecionada;
	}

	public Map<PropostaPrograma, Boolean> getSelecionados() {
		return selecionados;
	}

	public void setSelecionados(Map<PropostaPrograma, Boolean> selecionados) {
		this.selecionados = selecionados;
	}

	public String getJustificativa() {
		return justificativa;
	}

	public void setJustificativa(String justificativa) {
		this.justificativa = justificativa;
	}

	public AreaAvaliacao getArea() {
		return area;
	}

	public void setArea(AreaAvaliacao area) {
		this.area = area;
	}

	public boolean isAlterarArea() {
		return alterarArea;
	}

	public void setAlterarArea(boolean alterarArea) {
		this.alterarArea = alterarArea;
	}

	public AreaConhecimento getAreaAlteracao() {
		return areaAlteracao;
	}

	public void setAreaAlteracao(AreaConhecimento areaAlteracao) {
		this.areaAlteracao = areaAlteracao;
	}

	public boolean isCheckAll() {
		return checkAll;
	}

	public void setCheckAll(boolean checkAll) {
		this.checkAll = checkAll;
	}


}
