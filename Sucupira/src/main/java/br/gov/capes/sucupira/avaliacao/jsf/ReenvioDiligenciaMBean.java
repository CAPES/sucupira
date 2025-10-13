package br.gov.capes.sucupira.avaliacao.jsf;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dao.DiligenciaPropostaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.DiligenciaProposta;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.SubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorSubDiligencia;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

/**
 * MBean que centraliza as ações referentes ao reenvio de Diligência
 * 
 * @author Taeko Elias
 *
 */
@Named
@SessionScoped
public class ReenvioDiligenciaMBean extends AbstractDiligenciaMBean implements
		ConsultadorDiligencia {

	private static final long serialVersionUID = -1580532539056595544L;

	private final static String FORM_REENVIO = "/avaliacao/diligencia/formReenvioVisita";
	
	private final static String LISTAGEM_REENVIO = "/avaliacao/diligencia/consultaReenvio";
	
	private final static String TRANSACAO = "cursosNovos_solicitarDiligencia_gerenciar";
	
	/** Responsável pelas validações de regra de negócio referente a sub diligência */
	@EJB
	private ProcessadorSubDiligencia processadorSubDiligencia;
	
	/** Responsável pelas operações de consulta referente ao consultador de diligência */
	@Inject
	private ConsultadorDiligenciaMBean consultadorDiligencia;
	
	/** Responsável pela validação de dados de CPF e senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/** Indica uma sub diligência */
	private SubDiligencia subDiligencia;
	
	/** Indica o tipo de uma sub diligência */
	private long tipoSubDiligencia;
	
	private List<AbstractDiligencia> listaDiligencia;
	
	/**
	 * Construtor padrão
	 */
	public ReenvioDiligenciaMBean() {
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset() {
		subDiligencia = null;
		tipoSubDiligencia = 0;
		obj = new DiligenciaProposta();
		listaDiligencia = new ArrayList<AbstractDiligencia>();
	}
	
	/**
	 * Responsável por inicializar as operações de reenvio de diligência
	 * 
	 * @return
	 * @throws Exception
	 */
	public String iniciarReenviar() throws Exception{
		reset();
		return iniciarOperacaoDiligencia();
	}
	
	@Override
	public void setDiligencia(AbstractDiligencia abstractDiligencia)
			throws Exception {
		obj = abstractDiligencia;
		if(obj.getSubDiligencias() != null && !obj.getSubDiligencias().isEmpty()){
			
			for (SubDiligencia sub : obj.getSubDiligencias()){
				
				if (sub.getTipoSubDiligencia().isSubDiligenciaVisita()){
					sub.setHistorico(getGenericDao().findByField(SituacaoSubDiligencia.class, "subDiligencia.id", sub.getId()));
					subDiligencia = sub;
				}

			}
		}
	}

	@Override
	public String iniciarConsulta() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String iniciarOperacaoDiligencia() throws Exception {
				
		consultadorDiligencia.reset();
		consultadorDiligencia.setTextoOperacao("Reenviar");
		consultadorDiligencia.setOperacao(true);
		consultadorDiligencia.getSituacoes().add(TipoSituacaoSubDiligencia.SOLICITACAO_RETORNADO_CAPES);
		consultadorDiligencia.getSituacoes().add(TipoSituacaoSubDiligencia.SOLICITACAO_RETORNADO_COORD_AREA);
		consultadorDiligencia.setConsultador(this);
		
		if (getModuloAtual() == Modulo.PORTAL_CONSULTOR){
			if(!getUsuarioLogado().getConsultor().getAreasAvaliacao().isEmpty()){
				consultadorDiligencia.setListaAreaAvaliacao(getUsuarioLogado().getConsultor().getAreasAvaliacao());
			} else {
				consultadorDiligencia.getListaAreaAvaliacao().add(new AreaAvaliacao());
			}
			consultadorDiligencia.setExibirAreaCombo(true);
		}
		
		return redirect(LISTAGEM_REENVIO);
	}

	@Override
	public String finalizarOperacaoDiligencia() throws Exception {
		checkTransacao(TRANSACAO);
		setTiposDiligencia();
		return redirect(FORM_REENVIO);
	}
	
	public String consultar() throws ConfiguracaoAmbienteException, SQLException{
		
		if (!consultadorDiligencia.validateFiltros())
			return null;
		
		listaDiligencia = getDao(DiligenciaPropostaDao.class).findDiligenciasReenvioByConsultor(consultadorDiligencia.getNumConsulta(),
				consultadorDiligencia.getAnoConsulta(),consultadorDiligencia.getNumPropostaConsulta(),consultadorDiligencia.getAnoPropostaConsulta(),
				consultadorDiligencia.getIesConsulta(),consultadorDiligencia.getTipoConsulta(),consultadorDiligencia.getStatusConsulta(),
				consultadorDiligencia.getDataInicialConsulta(),consultadorDiligencia.getDataFinalConsulta(),consultadorDiligencia.popularListaArea(),
				consultadorDiligencia.getTipoEtapaConsulta(), consultadorDiligencia.getSubtipoEtapaConsulta(), getUsuarioLogado().getPessoaFisica().getId());
		
		if (listaDiligencia.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		return LISTAGEM_REENVIO;
	}
	
	/**
	 * Valida o reenvio de justificativa
	 * 
	 * @return
	 */
	private boolean validarReenvio(){
		
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getDiligencia().getJustificativa(), "Justificativa", lista);
		
		confirm.validate(lista);
		
		if (lista.isEmpty())
			return true;
		else {
			addMensagens(lista);
			return false;
		}
		
	}
	
	/**
	 * Método que reenvia uma solicitação de visitação
	 * 
	 * @return
	 * @throws Exception
	 */
	public String reenviarSolicitacao() throws Exception{
		checkTransacao(TRANSACAO);
		if (!validarReenvio())
			return null;
		
		subDiligencia.setDiligencia(obj.getDiligencia());
		
		processadorSubDiligencia.atualizarSituacaoSubDiligencia(subDiligencia, obj, TipoSituacaoSubDiligencia.PENDENTE_ANALISE_COORD_AREA, getModuloAtual());
		
		addMensagemInformacao("Solicitação Reenviada com Sucesso!");
		
		obj.getDiligencia().setJustificativa(null);
		
		removerTipoDiligencia(tipoSubDiligencia);
		tipoSubDiligencia = 0;
		
		if (getTiposSubDiligencia().isEmpty()){
			return iniciarOperacaoDiligencia();
		}
		
		return FORM_REENVIO;
		
	}
	
	/**
	 * Método responsável por selecionar uma sub diligência
	 * 
	 * @param e
	 * @throws ArqException
	 */
	public void selecionarSubDiligencia(ValueChangeEvent e) throws ArqException{
		
		long idSub = (long) e.getNewValue();
		
		if (idSub !=0) {
			for (SubDiligencia sub : obj.getSubDiligencias()){
				if (sub.getId() == idSub){
					subDiligencia = sub;
					for (SituacaoSubDiligencia sit : subDiligencia.getHistorico()){
						if (sit.getTipo().isPendenteAnalise()){
							obj.getDiligencia().setJustificativa(sit.getDescricao());
							break;
						}
							
					}
					
					break;
				}
			}
		} else {
			subDiligencia = null;
			obj.getDiligencia().setJustificativa(null);
		}
		
	}
	
	/**
	 * Lista os tipos de sub diligência
	 */
	private void setTiposDiligencia() {
		List<SelectItem> itens = new ArrayList<SelectItem>();
		if (ValidatorUtil.isNotEmpty(obj.getSubDiligencias())){
			
			for (SubDiligencia sub : obj.getSubDiligencias())
				itens.add(new SelectItem(sub.getId(), sub.getTipoSubDiligencia().getNome()));
			
		}
		setListaTiposSudDiligencia(itens);
	}
	
	/**
	 * Método responsável pelo aguardo de reenvio de diligência
	 * 
	 * @return
	 */
	public long qntAguardandoReenvio(){
		consultadorDiligencia.reset();
		consultadorDiligencia.setTextoOperacao("Reenviar");
		consultadorDiligencia.setOperacao(true);
		consultadorDiligencia.getSituacoes().add(TipoSituacaoSubDiligencia.SOLICITACAO_RETORNADO_CAPES);
		consultadorDiligencia.getSituacoes().add(TipoSituacaoSubDiligencia.SOLICITACAO_RETORNADO_COORD_AREA);
		consultadorDiligencia.setConsultador(this);
		
		if (getModuloAtual() == Modulo.PORTAL_CONSULTOR){
			if(!getUsuarioLogado().getConsultor().getAreasAvaliacao().isEmpty()){
				consultadorDiligencia.setListaAreaAvaliacao(getUsuarioLogado().getConsultor().getAreasAvaliacao());
			} else {
				consultadorDiligencia.getListaAreaAvaliacao().add(new AreaAvaliacao());
			}
			consultadorDiligencia.setExibirAreaCombo(true);
		}
		if (!consultadorDiligencia.validateFiltros())
			return 0;
		
		try {
			listaDiligencia = getDao(DiligenciaPropostaDao.class).findDiligenciasReenvioByConsultor(consultadorDiligencia.getNumConsulta(),
					consultadorDiligencia.getAnoConsulta(),consultadorDiligencia.getNumPropostaConsulta(),consultadorDiligencia.getAnoPropostaConsulta(),
					consultadorDiligencia.getIesConsulta(),consultadorDiligencia.getTipoConsulta(),consultadorDiligencia.getStatusConsulta(),
					consultadorDiligencia.getDataInicialConsulta(),consultadorDiligencia.getDataFinalConsulta(),consultadorDiligencia.popularListaArea(),
					consultadorDiligencia.getTipoEtapaConsulta(), consultadorDiligencia.getSubtipoEtapaConsulta(), getUsuarioLogado().getPessoaFisica().getId());
			return listaDiligencia.size();
		} catch (ConfiguracaoAmbienteException e) {
			return 0;
		} catch (SQLException e) {
			return 0;
		}
	}

	public SubDiligencia getSubDiligencia() {
		return subDiligencia;
	}

	public void setSubDiligencia(SubDiligencia subDiligencia) {
		this.subDiligencia = subDiligencia;
	}
	
	public boolean isAutorizado(){
		return getMBean(SegurancaMBean.class).isAutorizado(TRANSACAO);
	}

	public long getTipoSubDiligencia() {
		return tipoSubDiligencia;
	}

	public void setTipoSubDiligencia(long tipoSubDiligencia) {
		this.tipoSubDiligencia = tipoSubDiligencia;
	}

	public List<AbstractDiligencia> getListaDiligencia() {
		return listaDiligencia;
	}

	public void setListaDiligencia(List<AbstractDiligencia> listaDiligencia) {
		this.listaDiligencia = listaDiligencia;
	}
	
}
