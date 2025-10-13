package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.enterprise.context.ConversationScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.Reconsideracao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorEstorno;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaUtil;

/**
 * Responsável por controlar as interações com a tela do caso de uso de estorno da reconsideração
 * @author taeko
 *
 */
@Named
@ConversationScoped
public class EstornoReconsideracaoMBean extends AbstractPreenchimentoFichaMBean implements ConsultadorReconsideracao {

	private final static String TRANS_RECON_APCN = "cursosNovos_retornarChancelaFichaReconsideracao_gerenciar";
	
	private final static String TRANS_RECON_MINTER_DINTER = "minterDinter_estornarFichaReconsideracao_gerenciar";
	
	private final static String FORM_RECONSIDERACAO = "/avaliacao/reconsideracao/formRetornoFicha";
	
	/** Responsável pelas validações de regra de negócio dos resultados de proposta */
	@Inject
	private ProcessadorEstorno processador;
	
	/** Responsável pelas operações de consulta referentes ao consultador de ficha de reconsideração */
	@Inject
	private ConsultadorReconsideracaoMBean consultador;
	
	/** Indica a justificativa referente a proposta */
	private String justificativa;
	
	private void reset(){
		consultador.reset();
		justificativa = "";
	}
	
	public String iniciaListagemAPCN() throws DAOException, NegocioException{
		checkTransacao(TRANS_RECON_APCN);
		
		reset();
		inicializarConsultador();
		consultador.setObj(new FichaAvaliacaoProposta());
		consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS));
		consultador.setListaSituacoes(getListaSituacoesAPCN());
		consultador.setComboSituacaoAvaliacao(getComboSituacoesAPCN());
		
		iniciarConversacao();
		return redirect(consultador.consultar());
	}
	
	public String iniciaListagemMinterDinter() throws DAOException, NegocioException{
		checkTransacao(TRANS_RECON_MINTER_DINTER);
		
		reset();
		inicializarConsultador();
		consultador.setObj(new FichaAvaliacaoMinterDinter());
		consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER));
		consultador.setListaSituacoes(getListaSituacoesMinterDinter());
		consultador.setComboSituacaoAvaliacao(getComboSituacoesMinterDinter());
		
		iniciarConversacao();
		return redirect(consultador.consultar());
	}
	
	public String iniciaListagemCtcMinterDinter() throws DAOException, NegocioException{
		checkTransacao(TRANS_RECON_MINTER_DINTER);
		
		reset();
		inicializarConsultador();
		consultador.setObj(new FichaAvaliacaoMinterDinter());
		consultador.setExibirSituacaoFicha(true);
		consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER));
		consultador.setListaSituacoes(Arrays.asList(TipoSituacaoProjeto.RECONSIDERACAO_ANALISADA_CTC, TipoSituacaoProjeto.PENDENTE_ANALISE_RECONSIDERACAO_CTC));
		consultador.setListaSituacoesFicha(Arrays.asList(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.HOMOLOGADA_CTC, TipoSituacaoFichaPreenchida.HOMOLOGADA_CTC_DESC)));
		consultador.setComboSituacaoAvaliacao(Arrays.asList(new SelectItem(TipoSituacaoProjeto.RECONSIDERACAO_ANALISADA_CTC, TipoSituacaoProjeto.RECONSIDERACAO_ANALISADA_CTC_DESC)));
		consultador.setConsiderarValidadeClientela(true);
		consultador.setListagemCtcMinterDinter(true);
		
		iniciarConversacao();
		return redirect(consultador.consultar());
	}
	
	public String iniciaListagemPrograma() throws DAOException, NegocioException{
		checkTransacao();
		
		reset();
		consultador.setObj(new FichaAvaliacaoPrograma());
		consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS));
		
		iniciarConversacao();
		return redirect(consultador.consultar());
	}
	
	private void inicializarConsultador(){
		
		consultador.reset();
		consultador.setConsultador(this);
		consultador.setDescricao("Consultar Fichas de Reconsideração da Avaliação");
		consultador.setBloqueioSelecionar(false);
		consultador.setConsiderarValidadeClientela(false);
		consultador.setCheckTipo(true);
		consultador.setDisabledTipo(true);
		consultador.setExibirSituacao(true);
		
	}
	
	private List<SelectItem> getComboSituacoesAPCN(){
		List<SelectItem> combo = new ArrayList<SelectItem>();
		combo.add(new SelectItem(TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_AREA, TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_AREA_DESC));
		combo.add(new SelectItem(TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_CTC, TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_CTC_DESC));
		return combo;
	}
	
	private List<SelectItem> getComboSituacoesMinterDinter(){
		List<SelectItem> combo = new ArrayList<SelectItem>();
		combo.add(new SelectItem(TipoSituacaoProjeto.RECONSIDERACAO_ANALISADA_AREA, TipoSituacaoProjeto.RECONSIDERACAO_ANALISADA_AREA_DESC));
		return combo;
	}
	
	private List<Long> getListaSituacoesAPCN(){
		List<Long> combo = new ArrayList<Long>();
		combo.add(TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_AREA);
		combo.add(TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_CTC);
		return combo;
	}
	
	private List<Long> getListaSituacoesMinterDinter(){
		List<Long> combo = new ArrayList<Long>();
		combo.add(TipoSituacaoProjeto.RECONSIDERACAO_ANALISADA_AREA);
		return combo;
	}
	
	@Override
	public String selecionar(Reconsideracao reconsideracao)
			throws ConfiguracaoAmbienteException, Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String selecionarFicha(AbstractFichaAvaliacao ficha) throws ConfiguracaoAmbienteException, Exception {
		verificarTransacao(ficha);
		
		justificativa = "";
		setObj(ficha);
		consultador.visualizar(ficha);
		return redirect(FORM_RECONSIDERACAO);
	}

	/**
	 * Valida os campos do estorno
	 * 
	 * @return
	 */
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(justificativa, "Justificativa", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	public String estornar() throws Exception{
		verificarTransacao(obj);
		
		if(!validate())
			return null;

		processador.estornarReconsideracao(obj, justificativa);
		addMensagemInformacao("Estorno realizado com sucesso.");
		finalizarConversacao();
		
		return cancelar();
	}
	
	/**
	 * Verifica a transação do caso de uso
	 * 
	 * @param minterDinter
	 */
	private void verificarTransacao(AbstractFichaAvaliacao ficha){
		if(ficha.isAvaliacaoMinterDinter())
			checkTransacao(TRANS_RECON_MINTER_DINTER);
		else if (ficha.isAvaliacaoCursosNovos())
			checkTransacao(TRANS_RECON_APCN);
		else if (ficha.isAvaliacaoPrograma())
			checkTransacao();
		else
			SegurancaUtil.throwPermissaoNegada();
	}
	
	public String retornarListagem() throws Exception{
		
		iniciarConversacao();
		return redirect(consultador.consultar()); 
	}

	public String getJustificativa() {
		return justificativa;
	}

	public void setJustificativa(String justificativa) {
		this.justificativa = justificativa;
	}
	
}
