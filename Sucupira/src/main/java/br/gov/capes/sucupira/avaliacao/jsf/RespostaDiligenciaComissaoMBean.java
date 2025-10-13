package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.DiligenciaProposta;
import br.gov.capes.sucupira.avaliacao.dominio.SubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorDiligencia;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorSubDiligencia;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

/**
 * MBean responsável pelas ações de resposta de Diligência da comissão de propostas
 * 
 * @author Taeko Elias
 *
 */
@Named
@SessionScoped
public class RespostaDiligenciaComissaoMBean extends AbstractDiligenciaMBean
		implements ConsultadorDiligencia {
	
	private static final long serialVersionUID = -7191719884749396156L;

	private static final String FORM = "/avaliacao/diligencia/formRespostaComissao";
	
	private static final String TRANSACAO = "cursosNovos_responderDiligenciaComissao_gerenciar";
	
	/** Responsável pelas operações de consulta referentes ao consultador de diligência */
	@Inject
	private ConsultadorDiligenciaMBean consultador;

	@Inject
	private ConsultadorDiligenciaMBean consultadorDiligencia;
	
	/** Responsável pelas validações de dados de CPF e senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/** Responsável pelas validações de regra de negócio referente a sub diligência */
	@EJB
	private ProcessadorSubDiligencia processadorSubDiligencia;
	
	@EJB
	private ProcessadorDiligencia processadorDiligencia;
	
	/** Indica uma sub diligência */
	private SubDiligencia subDiligencia;
	
	/** Indica o tipo de uma sub diligência */
	private long tipoSubDiligencia;
	
	private SubDiligencia subDiligenciaExtra;
	
	private boolean adicionarDiligencia;
	
	/**
	 * Construtor padrão
	 */
	public RespostaDiligenciaComissaoMBean() {
		reset();
	}
	
	/**
	 * Responsável por inicializar os dados
	 */
	private void reset(){
		obj = new DiligenciaProposta();
		subDiligencia = null;
		subDiligenciaExtra = new SubDiligencia();
		tipoSubDiligencia = 0;
		adicionarDiligencia = false;
		setTiposDiligenciaProposta();
	}
	
	@Override
	public void setDiligencia(AbstractDiligencia abstractDiligencia)
			throws Exception {
		obj = abstractDiligencia;
		for (SubDiligencia sub : obj.getSubDiligencias()){
			
			if (sub.getTipoSubDiligencia().isSubDiligenciaComissao()){
				subDiligencia = sub;
				break;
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
		checkTransacao(TRANSACAO);
		reset();
		consultador.setOperacao(true);
		consultador.setTextoOperacao("Selecionar");
		consultador.setConsultador(this);
		consultador.getSituacoes().add(TipoSituacaoSubDiligencia.ENVIADA);
		consultador.setBloquearTipo(true);
		consultador.setCheckTipo(true);
		consultador.setTipoSubDiligencia(TipoSubDiligencia.COMISSAO);
		consultador.setExibirAreaCombo(true);
		consultador.setListaAreaAvaliacao(getUsuarioLogado().getCoordenadorArea().getAreas());

		if (getUsuarioLogado().getCoordenadorArea().getAreas().size() == 1){
			consultador.setAreaAvaliacao(getUsuarioLogado().getCoordenadorArea().getAreas().get(0));
			consultador.setCheckArea(true);
			consultador.setBloquearArea(true);
		}
		
		return consultador.consultar();
	}
	
	public long getQtdRespostaDiligenciaCoordArea() throws Exception{
		checkTransacao(TRANSACAO);
		reset();
		consultadorDiligencia.setOperacao(true);
		consultadorDiligencia.setTextoOperacao("Selecionar");
		consultadorDiligencia.setConsultador(this);
		consultadorDiligencia.getSituacoes().add(TipoSituacaoSubDiligencia.ENVIADA);
		consultadorDiligencia.setBloquearTipo(true);
		consultadorDiligencia.setCheckTipo(true);
		consultadorDiligencia.setTipoSubDiligencia(TipoSubDiligencia.COMISSAO);
		consultadorDiligencia.setExibirAreaCombo(true);
		consultadorDiligencia.setListaAreaAvaliacao(getUsuarioLogado().getCoordenadorArea().getAreas());

		if (getUsuarioLogado().getCoordenadorArea().getAreas().size() == 1){
			consultadorDiligencia.setAreaAvaliacao(getUsuarioLogado().getCoordenadorArea().getAreas().get(0));
			consultadorDiligencia.setCheckArea(true);
			consultadorDiligencia.setBloquearArea(true);
		}
		return consultadorDiligencia.getQtdRespostaDiligenciaCoordArea();
	}

	@Override
	public String finalizarOperacaoDiligencia() throws Exception {
		checkTransacao(TRANSACAO);
		return redirect(FORM);
	}

	/**
	 * Método responsável por verificar se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	private boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getDiligencia().getJustificativa(), "Resposta", lista);
		
		if (adicionarDiligencia){
			ValidatorUtil.validateRequired(subDiligenciaExtra.getJustificativa(), "Justificativa", lista);
			ValidatorUtil.validateRequired(tipoSubDiligencia, "Tipo de Diligência", lista);
		}
		
		confirm.validate(lista);
		
		if (lista.isEmpty())
			return true;
		else {
			addMensagens(lista);
			return false;
		}
		
	}
	
	/**
	 * Responsável em realizar a responsta de diligência
	 * 
	 * @return
	 * @throws Exception
	 */
	public String responder() throws Exception{
		checkTransacao(TRANSACAO);
		iniciarOperacao();
		
		if (!validate())
			return null;
		
		subDiligencia.setDiligencia(obj.getDiligencia());
		
		processadorSubDiligencia.responderSubDiligenciaComissao(subDiligencia, obj, getModuloAtual());
		
		finalizarOperacao();
		
		addMensagemInformacao("Diligência Respondida com Sucesso!");
		
		return iniciarOperacaoDiligencia();
	}
	
	/**
	 * Responsável em realizar a responsta a comissão com pedido de diligencia
	 * 
	 * @return
	 * @throws Exception
	 */
	public String responderComDiligencia() throws Exception{
		checkTransacao(TRANSACAO);
		iniciarOperacao();
		
		if (!validate())
			return null;
		
		if (!adicionarDiligencia)
			throw new NegocioException("A resposta com diligência só pode ser requisitada se a opção 'Adicionar diligência na resposta à comissão' estiver marcada.");
		
		subDiligencia.setDiligencia(obj.getDiligencia());
		
		subDiligenciaExtra.setDiligencia(obj.getDiligencia());
		subDiligenciaExtra.setTipoSubDiligencia(getGenericDao().findByPrimaryKey(TipoSubDiligencia.class,tipoSubDiligencia));
		
		processadorDiligencia.responderComissaoComDiligencia(obj, subDiligencia, subDiligenciaExtra);
		
		finalizarOperacao();
		
		addMensagemInformacao("Diligência Respondida com Sucesso!");
		
		return iniciarOperacaoDiligencia();
	}
	
	/**
	 * Retorna as propostas de tipos de Diligência
	 */
	private void setTiposDiligenciaProposta() {
		List<SelectItem> itens = new ArrayList<SelectItem>();
		itens.add(new SelectItem(TipoSubDiligencia.VISITA, "Diligência de Visita"));
		itens.add(new SelectItem(TipoSubDiligencia.DOCUMENTAL, "Diligência Documental"));
		
		setListaTiposSudDiligencia(itens);
	}
	
	public boolean isExibeAdicionarDiligencias() {
		return getObj().getDiligencia().getTipoEtapa().isHomologacaoCTC() 
				 && getObj().getDiligencia().getSubtipoEtapa().isAnalise();
	}
	
	public SubDiligencia getSubDiligencia() {
		return subDiligencia;
	}

	public void setSubDiligencia(SubDiligencia subDiligencia) {
		this.subDiligencia = subDiligencia;
	}

	public long getTipoSubDiligencia() {
		return tipoSubDiligencia;
	}

	public void setTipoSubDiligencia(long tipoSubDiligencia) {
		this.tipoSubDiligencia = tipoSubDiligencia;
	}

	public SubDiligencia getSubDiligenciaExtra() {
		return subDiligenciaExtra;
	}

	public void setSubDiligenciaExtra(SubDiligencia subDiligenciaExtra) {
		this.subDiligenciaExtra = subDiligenciaExtra;
	}

	public boolean isAdicionarDiligencia() {
		return adicionarDiligencia;
	}

	public void setAdicionarDiligencia(boolean adicionarDiligencia) {
		this.adicionarDiligencia = adicionarDiligencia;
	}
	
	public Long getTipoAvaliacao() {
		return obj.isDiligenciaProposta() ? TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS : 0L;
	}

}
