package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dao.DiligenciaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.SubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorDiligencia;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorSubDiligencia;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

/**
 * Bean responsável pela a análise de Solicitação de Visita
 * 
 * @author Taeko Elias
 *
 */
@Named
@SessionScoped
public class AnaliseSolicitacaoVisitaMBean extends AbstractDiligenciaMBean implements ConsultadorDiligencia {

	private static final String FORM = "/avaliacao/diligencia/formAnaliseVisita";
	
	private static final String TRANSACAO = "gestaoCursosNovos_analisarSolicitacaoVisitas_gerenciar";
	
	/** Representa o consultador referente as diligências */
	@Inject
	private ConsultadorDiligenciaMBean consultador;
	
	/** Responsável pelas validações de dados de CPF e Senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/** Reponsável por realizar as validações de regra de negócio referente a sub diligência */
	@EJB
	private ProcessadorSubDiligencia processadorSubDiligencia;
	
	/** Responsável por realizar as validações de regra de negócio referente a Dilifência */
	@EJB
	private ProcessadorDiligencia processadorDiligencia;
	
	/** Indica uma Subdiligência */
	private SubDiligencia subDiligencia;
	
	/**
	 * Construtor padrão
	 */
	public AnaliseSolicitacaoVisitaMBean() {
		reset();
	}
	
	public void reset(){
		subDiligencia = null;
	}

	@Override
	public void setDiligencia(AbstractDiligencia abstractDiligencia)
			throws Exception {
		obj = abstractDiligencia;
		for (SubDiligencia sub : obj.getSubDiligencias()){
			
			if (sub.getTipoSubDiligencia().isSubDiligenciaVisita()){
				subDiligencia = sub;
				break;
			}
			
		}
		
	}

	@Override
	public String iniciarConsulta() throws Exception {
		consultador.reset();
		consultador.setOperacao(false);
		consultador.setConsultador(this);
		consultador.setBloquearTipo(true);
		consultador.setTipoSubDiligencia(TipoSubDiligencia.VISITA);
		
		return consultador.consultar();
	}

	@Override
	public String iniciarOperacaoDiligencia() throws Exception {
		List<Long> situacoes = new ArrayList<Long>();
		situacoes.add(TipoSituacaoSubDiligencia.PENDENTE_ANALISE_CAPES);
		
		consultador.reset();
		consultador.setOperacao(true);
		consultador.setTextoOperacao("Analisar");
		consultador.setConsultador(this);
		consultador.setBloquearTipo(true);
		consultador.setTipoSubDiligencia(TipoSubDiligencia.VISITA);
		consultador.setSituacoes(situacoes);	
		
		return consultador.consultar();
	}

	@Override
	public String finalizarOperacaoDiligencia() throws Exception {
		iniciarOperacao();
		return redirect(FORM);
	}
	
	/**
	 * Responsável por verificar se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	private boolean validar(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getDiligencia().getJustificativa(), "Parecer", lista);
		
		confirm.validate(lista);
		
		if (lista.isEmpty())
			return true;
		else {
			addMensagens(lista);
			return false;
		}
	}
	
	/**
	 * Método aprovação de solicitação de visita
	 * 
	 * @return
	 * @throws Exception
	 */
	public String aprovar() throws Exception{
		checkTransacao(TRANSACAO);
		if (!validar())
			return null;
		
		subDiligencia.setDiligencia(obj.getDiligencia());
		
		processadorSubDiligencia.atualizarSituacaoSubDiligencia(subDiligencia, obj, TipoSituacaoSubDiligencia.SOLICITACAO_APROVADO_CAPES, getModuloAtual());
		
		addMensagemInformacao("Solicitação de Visita Aprovada com Sucesso!");
		
		return iniciarOperacaoDiligencia();
	}
	
	/**
	 * Método responsável pelo retorno da solicitação de visita ao consultor
	 * 
	 * @return
	 * @throws Exception
	 */
	public String retornar() throws Exception{
		checkTransacao(TRANSACAO);
		if (!validar())
			return null;
		
		subDiligencia.setDiligencia(obj.getDiligencia());
		
		processadorSubDiligencia.atualizarSituacaoSubDiligencia(subDiligencia, obj, TipoSituacaoSubDiligencia.SOLICITACAO_RETORNADO_CAPES, getModuloAtual());
		
		addMensagemInformacao("Solicitação de Visita Retornada ao Consultor com Sucesso!");
		
		return iniciarOperacaoDiligencia();
	}
	
	/**
	 * Método responsável pela a recusa de uma solicitação de visita
	 * 
	 * @return
	 * @throws Exception
	 */
	public String recusar() throws Exception{
		checkTransacao(TRANSACAO);
		if (!validar())
			return null;
		
		subDiligencia.setDiligencia(obj.getDiligencia());
		
		processadorSubDiligencia.atualizarSituacaoSubDiligencia(subDiligencia, obj, TipoSituacaoSubDiligencia.SOLICITACAO_RECUSADO_CAPES, getModuloAtual());
		
		addMensagemInformacao("Solicitação de Visita Recusada com Sucesso!");
		
		return iniciarOperacaoDiligencia();
	}
	
	public long qntDiligenciasPendenteAnalise(){
		return getDao(DiligenciaDao.class).qntDiligenciasPendenteAnalise();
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

}
