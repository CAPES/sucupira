package br.gov.capes.sucupira.pcn.jsf;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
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
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.pcn.dao.AdmissibilidadePropostaDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.StatusAdmissibilidade;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorPropostaPrograma;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

@Named
@SessionScoped
public class AdmissibilidadePropostaMBean extends SucupiraMBean {

	private static final Logger LOGGER = LoggerFactory.getLogger(AdmissibilidadePropostaMBean.class);
	
	private static final String TRANSACAO = "cursosNovos_admissibilidadePropostas_gerenciar";
	
	private static final String LISTAGEM = "/portais/coord_area/cursos_novos/admissibilidade/listaAdmissibilidade";
	
	private static final String FORM_ADMISSAO = "/portais/coord_area/cursos_novos/admissibilidade/formAdmissibilidade";
	
	@EJB
	private ProcessadorPropostaPrograma processador;
	
	@Inject
	private AdmissibilidadePropostaDao dao;
	
	@Inject
	private ControladorConsultaPropostaMBean controlador;
	
	@Inject
	private ControladorPaginacaoListagem componentePaginacao;
	
	@Inject
	private ConfirmacaoCpfSenha confirmacao;
	
	private List<PropostaPrograma> listaProposta;
	
	private List<PropostaPrograma> listaPropostaSelecionada;
	
	private Map<PropostaPrograma,Boolean> selecionados;
	
	private String justificativa;
	
	private void reset(){
		listaProposta = new ArrayList<PropostaPrograma>();
		listaPropostaSelecionada = new ArrayList<PropostaPrograma>();
		selecionados = new HashMap<PropostaPrograma, Boolean>();
		justificativa = "";
		
		controlador.reset();
		componentePaginacao.setPaginacao(new PaginacaoListagem(1));
	}
	
	public String inicia(){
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
		
		controlador.setSituacaoCombo(new ArrayList<TipoSituacaoProposta>());
		controlador.getSituacaoCombo().add(TipoSituacaoProposta.novaValidadaTecnicamente());
		controlador.getSituacaoCombo().add(TipoSituacaoProposta.novaValidadaTecnicamentePendencia());
		
		if (!getUsuarioLogado().getCoordenadorArea().getAreas().isEmpty()){
			if (getUsuarioLogado().getCoordenadorArea().getAreas().size() > 1){
				controlador.setAreasCombo(getUsuarioLogado().getCoordenadorArea().getAreas());
			} else {
				controlador.setAreaAvaliacao(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao());
				controlador.setDisableArea(true);
				controlador.setDisableCheckArea(true);
				controlador.setCheckArea(true);
			}
		}
		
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
		listaProposta = dao.findDisponivelAdmissibilidadeByAreaAvaliacao(controlador.getNumPropostaConsulta(),controlador.getAnoPropostaConsulta(),
				controlador.getIdIesConsulta(),controlador.getNomeProgramaConsulta(),controlador.getIdModalidadeConsulta(), controlador.getIdSituacaoConsulta(),
				controlador.getIdAreaConsulta(),componentePaginacao.getPaginacao());
	}
	
	public long getQtdDisponivelAdmissibilidade() {
		controlador.resetFiltroConsulta();
		if (!controlador.validaFiltros())
			return 0;
		
		try {
			carregarDadosListagem();
			return listaProposta.size();
		} catch (Exception e) {
			return 0;
		}
	}
	
	public String iniciaAnalise(){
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
		
		return redirect(FORM_ADMISSAO);
	}
	
	/**
	 * @return
	 */
	private boolean valida(boolean validaJustificativa) {
		erros = new ListaMensagens();
		if (listaPropostaSelecionada.isEmpty())
			erros.addErro("É necessário selecionar, ao menos, uma proposta para realizar o processo de admissibilidade.");
		
		if (validaJustificativa && ValidatorUtil.isEmpty(justificativa))
			erros.addErro("O campo de justificativa não foi preenchido.");
		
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
	
	public String admitir() throws NegocioException, DAOException{
		checkTransacao(TRANSACAO);
		
		if (!valida(false))
			return null;
		
		processador.admitirProposta(listaPropostaSelecionada, justificativa, StatusAdmissibilidade.ATENDE);
		
		addMensagemInformacao("Proposta(s) atendida(s) com sucesso.");
		controlador.finalizarConversacao();
		finalizarConversacao();
		return inicia();
	}
	
	public String recusar() throws NegocioException, DAOException{
		checkTransacao(TRANSACAO);
		
		if (!valida(true))
			return null;
		
		processador.admitirProposta(listaPropostaSelecionada, justificativa, StatusAdmissibilidade.NAO_ATENDE);
		
		addMensagemInformacao("Proposta(s) não atendida(s) com sucesso.");
		controlador.finalizarConversacao();
		finalizarConversacao();
		return inicia();
	}
	
	public String cancelarOperacao(){
		listaPropostaSelecionada.clear();
		justificativa = "";
		return redirect(LISTAGEM);
	}
	
	public boolean isAutorizado(){
		return BeanUtil.getBean(SegurancaMBean.class).isAutorizado(TRANSACAO);
	}
	
	public ControladorConsultaPropostaMBean getControlador() {
		return controlador;
	}

	public List<PropostaPrograma> getListaProposta() {
		return listaProposta;
	}

	public ControladorPaginacaoListagem getComponentePaginacao() {
		return componentePaginacao;
	}

	public Map<PropostaPrograma, Boolean> getSelecionados() {
		return selecionados;
	}

	public void setSelecionados(Map<PropostaPrograma, Boolean> selecionados) {
		this.selecionados = selecionados;
	}

	public List<PropostaPrograma> getListaPropostaSelecionada() {
		return listaPropostaSelecionada;
	}

	public String getJustificativa() {
		return justificativa;
	}

	public void setJustificativa(String justificativa) {
		this.justificativa = justificativa;
	}
	
}
