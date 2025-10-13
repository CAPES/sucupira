package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.Diligencia;
import br.gov.capes.sucupira.avaliacao.dominio.SubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorDiligenciaDocumental;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

/**
 * MBean que centraliza as operações da Chancela de Diligencia
 * 
 * @author Taeko Elias
 *
 */
@Named
@SessionScoped
public class ChancelarDiligenciaMBean extends AbstractDiligenciaMBean implements
		ConsultadorDiligencia {

	private static final String FORM = "/avaliacao/diligencia/formChancelaDiligencia";
	
	private static final String TRANSACAO = "gestaoCursosNovos_chancelaDiligencia_gerenciar";

	/** Responsável pelas operações de regra de negócio referente a diligência */
	@EJB
	private ProcessadorDiligenciaDocumental processadorDocumental;
	
	/** Responsável pelo consultador de Diligência */
	@Inject
	private ConsultadorDiligenciaMBean consultador;
	
	/** Responsável por validas os dados de CPF e Senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/** Indica o tipo de sub diligência */
	private long tipoSubDiligencia;
	
	private SubDiligencia subDiligencia;
	
	/**
	 * Construtor padrão
	 */
	public ChancelarDiligenciaMBean() {
		reset();
	}
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void reset(){
		tipoSubDiligencia = 0;
		subDiligencia = null;
	}
	
	@Override
	public void setDiligencia(AbstractDiligencia abstractDiligencia)
			throws Exception {
		obj = abstractDiligencia;
		setTiposDiligencia();
	}

	@Override
	public String iniciarConsulta() throws Exception {
		List<Long> situacoes = new ArrayList<Long>();
		situacoes.add(TipoSituacaoSubDiligencia.HOMOLOGADO_COORD_AREA);
		
		List<AreaAvaliacao> area = new ArrayList<AreaAvaliacao>();
		area.add(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao());
		
		reset();
		consultador.reset();
		consultador.setOperacao(false);
		consultador.setListaAreaAvaliacao(area);
		consultador.setExibirAreaCombo(true);
		consultador.setAreaAvaliacao(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao());
		consultador.setBloquearArea(true);
		consultador.setCheckArea(true);
		
		return consultador.consultar();
	}

	@Override
	public String iniciarOperacaoDiligencia() throws Exception {
		reset();
		
		List<Long> situacoes = new ArrayList<Long>();
		situacoes.add(TipoSituacaoSubDiligencia.PENDENTE_HOMOLOGACAO_COORD_AREA);
		
		consultador.reset();
		consultador.setOperacao(true);
		consultador.setTextoOperacao("Chancelar");
		consultador.setConsultador(this);
		consultador.setExibirAreaCombo(true);
		consultador.setTipoSubDiligencia(TipoSubDiligencia.DOCUMENTAL);
		consultador.setStatusDiligencia(Diligencia.EM_PROCESSO_DILIGENCIA);
		consultador.setCheckStatus(true);
		consultador.setDisabledStatus(true);
		consultador.setSituacoes(situacoes);
		if (getUsuarioLogado().getCoordenadorArea().isCoordenaVariasAreas()) {
			consultador.setListaAreaAvaliacao(getUsuarioLogado().getCoordenadorArea().getAreas());
		} else{
			consultador.getListaAreaAvaliacao().add(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao());
			consultador.setAreaAvaliacao(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao());
			consultador.setBloquearArea(true);
			consultador.setCheckArea(true);
		}
		
		return consultador.consultar();
	}
	
	public long getQtdChancelaDiligenciaCoordArea() throws Exception{
		reset();
		
		List<Long> situacoes = new ArrayList<Long>();
		situacoes.add(TipoSituacaoSubDiligencia.PENDENTE_HOMOLOGACAO_COORD_AREA);
		
		consultador.reset();
		consultador.setOperacao(true);
		consultador.setTextoOperacao("Chancelar");
		consultador.setConsultador(this);
		consultador.setExibirAreaCombo(true);
		consultador.setTipoSubDiligencia(TipoSubDiligencia.DOCUMENTAL);
		consultador.setStatusDiligencia(Diligencia.EM_PROCESSO_DILIGENCIA);
		consultador.setCheckStatus(true);
		consultador.setDisabledStatus(true);
		consultador.setSituacoes(situacoes);
		if (getUsuarioLogado().getCoordenadorArea().isCoordenaVariasAreas()) {
			consultador.setListaAreaAvaliacao(getUsuarioLogado().getCoordenadorArea().getAreas());
		} else{
			consultador.getListaAreaAvaliacao().add(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao());
			consultador.setAreaAvaliacao(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao());
			consultador.setBloquearArea(true);
			consultador.setCheckArea(true);
		}

		return consultador.getQtdChancelaDiligenciaCoordArea();
	}
	
	@Override
	public String finalizarOperacaoDiligencia() throws Exception {
		checkTransacao(TRANSACAO);

		return redirect(FORM);
	}
	
	/**
	 * Valida os campos 
	 * 
	 * @return
	 */
	public boolean validar() {
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getDiligencia().getJustificativa(), "Parecer", lista);
		
		confirm.validate(lista);
		
		if (lista.isEmpty()){
			return true;
		} else {
			addMensagens(lista);
			return false;
		}
		
	}
	
	/**
	 * Método responsável por chancelar uma Diligência
	 * 
	 * @return
	 * @throws Exception
	 */
	public String chancelarDiligencia() throws Exception{
		checkTransacao(TRANSACAO);
		if (!validar())
			return null;
		
		iniciarOperacao();
		
		subDiligencia.setDiligencia(obj.getDiligencia());
		processadorDocumental.chancelar(subDiligencia,obj,getModuloAtual());
		
		addMensagemInformacao("Diligência Chancelada com Sucesso.");
		
		finalizarOperacao();
		
		return iniciarOperacaoDiligencia();
	}
	
	/**
	 * Método responsável por retornar uma diligência
	 * 
	 * @return
	 * @throws Exception
	 */
	public String retornarDiligencia() throws Exception{
		
		checkTransacao(TRANSACAO);
		if (!validar())
			return null;
		
		iniciarOperacao();
		
		subDiligencia.setDiligencia(obj.getDiligencia());
		processadorDocumental.retornar(subDiligencia,obj,getModuloAtual());
		
		addMensagemInformacao("Diligência Retornada com Sucesso.");
		
		finalizarOperacao();
		
		return iniciarOperacaoDiligencia();
	}
	
	/**
	 * Retorna em uma lista os tipos de Diligência
	 */
	private void setTiposDiligencia() {
		List<SelectItem> itens = new ArrayList<SelectItem>();
		if (ValidatorUtil.isNotEmpty(obj.getSubDiligencias())){
			
			for (SubDiligencia sub : obj.getSubDiligencias()){
				if (sub.getSituacaoSubDiligencia().getTipo().isPendenteHomologacaoCoordenador())
					itens.add(new SelectItem(sub.getId(), sub.getTipoSubDiligencia().getNome()));
			}
			
		}
		setListaTiposSudDiligencia(itens);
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
					break;
				}
			}
		} else {
			subDiligencia = null;
		}
		
	}
	
	public long getTipoSubDiligencia() {
		return tipoSubDiligencia;
	}

	public void setTipoSubDiligencia(long tipoSubDiligencia) {
		this.tipoSubDiligencia = tipoSubDiligencia;
	}
	
	public boolean isAutorizado(){
		return getMBean(SegurancaMBean.class).isAutorizado(TRANSACAO);
	}

	public SubDiligencia getSubDiligencia() {
		return subDiligencia;
	}

	public void setSubDiligencia(SubDiligencia subDiligencia) {
		this.subDiligencia = subDiligencia;
	}
	
}