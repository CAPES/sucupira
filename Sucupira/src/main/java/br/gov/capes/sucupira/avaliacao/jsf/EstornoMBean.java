package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.SessionScoped;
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
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorEstorno;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaUtil;

/**
 * MBean responsável por publicar os resultados da proposta
 * 
 * @author Jusabe Samuel
 *
 */
@Named
@SessionScoped
public class EstornoMBean extends AbstractPreenchimentoFichaMBean implements ConsultadorPreenchimentoFicha{

	private final static String TRANS_CURSOS_NOVOS = "cursosNovos_ficha_estornar_chancela";
	
	private final static String TRANS_MINTER_DINTER = "minterDinter_ficha_estornar_chancela";
	
	private final static String TRANS_PROGRAMA = "avaliacaoPrograma_estornarFicha_gerenciar";
	
	private final static String FORM_ESTORNO = "/avaliacao/estorno/formEstornoAvalicao";
	
	/** Responsável pelas validações de regra de negócio dos resultados de proposta */
	@Inject
	private ProcessadorEstorno processador;
	
	/** Responsável pelas operações de consulta referentes ao consultador de ficha */
	@Inject
	private ConsultadorFichaAvaliacaoMBean consultador;
	
	/** Indica a justificativa referente a proposta */
	private String justificativa;
	
	private void reset (){
		consultador.reset();
		justificativa = "";
	}

	public String iniciaListagemAPCN() throws Exception{
		checkTransacao(TRANS_CURSOS_NOVOS);
		
		reset();
		inicializarConsultadorAvaliacao();
		consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS));
		consultador.setObj(new FichaAvaliacaoProposta());
		consultador.getSituacoesAvaliacaoConsulta().add(TipoSituacaoProposta.ANALISADA_AREA_AVALIACAO);
		consultador.getSituacoesAvaliacaoConsulta().add(TipoSituacaoProposta.ANALISADA_CTC);
		consultador.getSituacoesAvaliacao().addAll(getComboSituacoesAPCN());
		
		return redirect(consultador.consultar());
	}
	
	public String iniciaListagemMinterDinter() throws Exception{
		checkTransacao(TRANS_MINTER_DINTER);
		
		reset();
		inicializarConsultadorAvaliacao();
		consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER));
		consultador.setObj(new FichaAvaliacaoMinterDinter());
		consultador.getSituacoesAvaliacaoConsulta().add(TipoSituacaoProposta.ANALISADA_AREA_AVALIACAO);
		consultador.getSituacoesAvaliacao().addAll(getComboSituacoesMinterDinter());
		
		return redirect(consultador.consultar());
	}
	
	public String iniciaListagemPrograma() throws Exception{
		checkTransacao(TRANS_PROGRAMA);
		
		reset();
		inicializarConsultadorAvaliacao();
		consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS));
		consultador.setObj(new FichaAvaliacaoPrograma());
		consultador.getSituacoesAvaliacaoConsulta().add(TipoSituacaoAvaliacaoPrograma.ANALISADO_PELA_AREA_AVALIACAO);
		consultador.getSituacoesAvaliacaoConsulta().add(TipoSituacaoAvaliacaoPrograma.HOMOLOGADO_PELO_CTC);
		consultador.getSituacoesAvaliacao().addAll(getComboSituacoesPrograma());
		
		return redirect(consultador.consultar());
	}
	
	public String iniciaListagemReconsideracaoPrograma() throws NegocioException, DAOException {
		checkTransacao(TRANS_PROGRAMA);
		
		reset();
		inicializarConsultadorAvaliacao();
		consultador.setReconsideracao(true);
		consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS));
		consultador.setObj(new FichaAvaliacaoPrograma());
		consultador.getSituacoesAvaliacaoConsulta().add(TipoSituacaoAvaliacaoPrograma.ANALISADO_PELA_AREA_AVALIACAO_RECONSIDERACAO);
		consultador.getSituacoesAvaliacaoConsulta().add(TipoSituacaoAvaliacaoPrograma.HOMOLOGADO_PELO_CTC_RECONSIDERACAO);
		consultador.getSituacoesAvaliacao().addAll(getComboSituacoesPrograma());
		
		return redirect(consultador.consultar());
	}
	
	private void inicializarConsultadorAvaliacao(){
		consultador.reset();
		consultador.setConsultador(this);
		consultador.setDescricao("Consultar Ficha de Avaliação");
		consultador.setCheckTipo(true);
		consultador.setDisabledTipo(true);
		consultador.setExibirSituacao(true);
		consultador.setEstorno(true);
	}
	
	@Override
	public String selecionar(AbstractFichaAvaliacao abstractFicha) throws ConfiguracaoAmbienteException, Exception {
		verificarTransacao(abstractFicha);
		justificativa = "";
		setObj(abstractFicha);
		return redirect(FORM_ESTORNO);
	}

	public String retornarListagem() throws Exception{
		return redirect(consultador.consultar()); 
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
	
	/**
	 * Responsável por estornar a ficha a proposta
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public String estornar() throws DAOException, NegocioException{
		verificarTransacao(obj);
		
		if(!validate())
			return null;

		processador.estornar(obj, justificativa);
		
		addMensagemInformacao("Estorno realizado com sucesso.");
		
		return cancelar();
	}
	
	public String estornarVarias() throws DAOException, NegocioException{
		
		if(ValidatorUtil.isNotEmpty(consultador.getFichasAvaliacao())) {
			verificarTransacao(consultador.getFichasAvaliacao().get(0));
		}
		
		if(!validate())
			return null;
		
		if(!validateSelecao())
			return null;
		
		List<AbstractFichaAvaliacao> fichasAvaliacao = new ArrayList<>();
		
		for(AbstractFichaAvaliacao f: consultador.getFichasAvaliacao()) {
			if(f.getPreenchimentoFicha().isSelecionado())
				fichasAvaliacao.add(f);
		}

		processador.estornarVarias(fichasAvaliacao, justificativa);
		
		addMensagemInformacao("Estorno realizado com sucesso.");
		
		return cancelar();
	}

	private boolean validateSelecao() {
		
		ListaMensagens lista = new ListaMensagens();
		boolean existeFichaSelecionada = false;
		
		for(AbstractFichaAvaliacao f : consultador.getFichasAvaliacao()) {
			if(f.getPreenchimentoFicha().isSelecionado())
				existeFichaSelecionada = true;
		}
		
		if(!existeFichaSelecionada)
			lista.addErro("É necessário selecionar pelo menos 1 ficha para o estorno.");
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}

	/**
	 * Retorna o combo das situações da proposta
	 * 
	 * @return
	 */
	private List<SelectItem> getComboSituacoesAPCN() {
		List<SelectItem> lista = new ArrayList<SelectItem>();
		lista.add(new SelectItem(0, "-- SELECIONE --"));
		lista.add(new SelectItem(TipoSituacaoProposta.ANALISADA_AREA_AVALIACAO, TipoSituacaoProposta.ANALISADA_AREA_AVALIACAO_DESC));
		lista.add(new SelectItem(TipoSituacaoProposta.ANALISADA_CTC, TipoSituacaoProposta.ANALISADA_CTC_DESC));
		return lista;
	}
	
	/**
	 * Retorna o combo das situações do projeto
	 * 
	 * @return
	 */
	private List<SelectItem> getComboSituacoesMinterDinter() {
		List<SelectItem> lista = new ArrayList<SelectItem>();
		lista.add(new SelectItem(0, "-- SELECIONE --"));
		lista.add(new SelectItem(TipoSituacaoProjeto.ANALISADA_AREA_AVALIACAO, TipoSituacaoProjeto.ANALISADA_AREA_AVALIACAO_DESC));
		return lista;
	}
	
	/**
	 * Retorna o combo das situações da proposta
	 * 
	 * @return
	 */
	private List<SelectItem> getComboSituacoesPrograma() {
		List<SelectItem> lista = new ArrayList<SelectItem>();
		lista.add(new SelectItem(0, "-- SELECIONE --"));
		if (consultador.isReconsideracao()){
			lista.add(new SelectItem(TipoSituacaoAvaliacaoPrograma.ANALISADO_PELA_AREA_AVALIACAO_RECONSIDERACAO, TipoSituacaoAvaliacaoPrograma.ANALISADO_PELA_AREA_AVALIACAO_RECONSIDERACAO_DESC));
			lista.add(new SelectItem(TipoSituacaoAvaliacaoPrograma.HOMOLOGADO_PELO_CTC_RECONSIDERACAO, TipoSituacaoAvaliacaoPrograma.HOMOLOGADO_PELO_CTC_RECONSIDERACAO_DESC));
		} else {
			lista.add(new SelectItem(TipoSituacaoAvaliacaoPrograma.ANALISADO_PELA_AREA_AVALIACAO, TipoSituacaoAvaliacaoPrograma.ANALISADO_PELA_AREA_AVALIACAO_DESC));
			lista.add(new SelectItem(TipoSituacaoAvaliacaoPrograma.HOMOLOGADO_PELO_CTC, TipoSituacaoAvaliacaoPrograma.HOMOLOGADO_PELO_CTC_DESC));
		}
		return lista;
	}
	
	/**
	 * Verifica a transação do caso de uso
	 * 
	 * @param minterDinter
	 */
	private void verificarTransacao(AbstractFichaAvaliacao ficha){
		if(ficha.isAvaliacaoMinterDinter())
			checkTransacao(TRANS_MINTER_DINTER);
		else if (ficha.isAvaliacaoCursosNovos())
			checkTransacao(TRANS_CURSOS_NOVOS);
		else if (ficha.isAvaliacaoPrograma())
			checkTransacao(TRANS_PROGRAMA);
		else
			SegurancaUtil.throwPermissaoNegada();
	}

	public String getJustificativa() {
		return justificativa;
	}

	public void setJustificativa(String justificativa) {
		this.justificativa = justificativa;
	}
}