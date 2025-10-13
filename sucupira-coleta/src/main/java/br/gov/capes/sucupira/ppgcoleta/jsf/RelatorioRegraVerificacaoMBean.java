package br.gov.capes.sucupira.ppgcoleta.jsf;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;

import javax.enterprise.context.SessionScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.BaseException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.ppgcoleta.dao.RegraVerificacaoDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.RegraVerificacao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por realizar o relatório de regras de verificação
 * 
 * @author Jusabe Samuel
 *
 */
@Named
@SessionScoped
public class RelatorioRegraVerificacaoMBean extends SucupiraMBean<RegraVerificacao> {
	
	/** páginas */
	public final static String INDEX = "/gestao_planejamento/index";
	public final static String LISTAGEM = "/gestao_planejamento/relatorioRegraVerificacao/listaRegraVerificacao";
	public final static String RELATORIO = "/gestao_planejamento/relatorioRegraVerificacao/relatorio";
	
	/** Transação */
	private final static String TRANSACAO = "gestaoPlanejamento.regrasVerificacao.verificar";

	/** Lista de regras resultante da consulta */
	private List<RegraVerificacao> regras;
	
	/** Regras exibidas no relatorio */
	private List<RegraVerificacao> regrasRelatorio;
	
	private HashMap<Long, Boolean> mapRegraRetorno;
	
	/**
	 * Usados no filtro da busca das regras
	 */
	private boolean checkRegra, checkTipo, checkSituacao;
	private String nomeRegra;
	private Character tipoRegra;
	private int situacaoRegra;
	
	/** Lista as listas para a consulta */
	private void reset(){
		mapRegraRetorno =  new HashMap<Long, Boolean>();
		regras = new ArrayList<RegraVerificacao>();
		regrasRelatorio = new ArrayList<RegraVerificacao>();
		
		nomeRegra = "";
		tipoRegra = ' ';
		situacaoRegra = -1;
		
		checkRegra = false;
		checkTipo = false;
		checkSituacao = false;
	}
	
	/**
	 * Lista todas as regras
	 * 
	 * @return
	 */
	public String preGerarRelatorio(){
		checkTransacao(TRANSACAO);
		
		reset();
		
		return consultar();
	}
	
	/**
	 * Método responsável pela consulta 
	 * 
	 * @return
	 */
	public String consultar(){
		checkTransacao(TRANSACAO);
		
		nomeRegra = nomeRegra.trim();
		
		if(!validateConsulta())
			return "";
		
		String nomeConsulta = null;
		Character tipoConsulta = null;
		Boolean situacaoConsulta = null;
		
		if(checkRegra)
			nomeConsulta = nomeRegra;
		if(checkTipo)
			tipoConsulta = tipoRegra;
		if(checkSituacao)
			situacaoConsulta = (situacaoRegra == 1);
		
		regras = getDao(RegraVerificacaoDao.class).findByNomeSituacaoTipo(nomeConsulta, situacaoConsulta, tipoConsulta, null);
		
		if(regras.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		}
		
		//Verifica se a operação possui parâmetros e seta os valores default
		for(RegraVerificacao rv : regras){
			rv.setSelecionado(false);
			rv.setPossuiParametro(rv.getTxOperacao().contains("@"));
			
			if(rv.isPossuiParametro()){
				rv.setParametroValor(new HashMap<String, String>());
				String[] splitUp = rv.getTxOperacao().split("@");
				if(splitUp.length > 1){
					for(int i = 1; i<splitUp.length; i++){
						int indexVazio = splitUp[i].indexOf("'");
						rv.getParametroValor().put("@"+splitUp[i].substring(0, indexVazio), "");
					}
				}
			}
		}
		
		return LISTAGEM;
	}
	
	/**
	 * Usado para validar os filtros da consulta
	 * 
	 * @return
	 */
	private boolean validateConsulta() {
		ListaMensagens lista = new ListaMensagens();
		
		if(checkRegra)
			ValidatorUtil.validateRequiredFiltroBusca(nomeRegra, "Regra", lista);
		if(checkTipo){
			if(tipoRegra.equals('N'))
				lista.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Tipo");
		}
		if(checkSituacao){
			if(situacaoRegra == -1)
				lista.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Situação");
		}
		
		addMensagens(lista);
		return lista.isEmpty();
	}
	
	/**
	 * Método responsável pela geração de relatório
	 * 
	 * @return
	 */
	public String gerarRelatorio(){
		checkTransacao(TRANSACAO);
		
		regrasRelatorio = new ArrayList<RegraVerificacao>();
		ListaMensagens listaMensagens = new ListaMensagens();
		mapRegraRetorno = new HashMap<Long, Boolean>();
		Boolean retornoOperacao = false;
		
		boolean existeSelecionado = false;
		for(RegraVerificacao rv : regras){
			if(rv.isSelecionado()){
				existeSelecionado = true;
				
				boolean qtParametrosOk = true;
				if(rv.isPossuiParametro()){

					/** Verifica se todos os parâmetros foram preenchido */
					for(Entry<String, String> e : rv.getParametroValor().entrySet()){
						if(e.getValue().equals("")){
							qtParametrosOk =  false;
							retornoOperacao = false;
							listaMensagens.addErro(rv.getNome()+": Favor informe todos os parâmetros.");
							break;
						}
					}
				}
				
				if(qtParametrosOk){
					try{
						retornoOperacao = getDao(RegraVerificacaoDao.class).executeOperacaoRelatorio(rv.getTxOperacao(), rv.getParametroValor());
					}catch(BaseException e){
						retornoOperacao = null;
					}
					
					if(retornoOperacao == null){
						listaMensagens.addErro(rv.getNome()+": Erro ao executar operação.");
					}else{
						
						regrasRelatorio.add(rv);
						mapRegraRetorno.put(rv.getId(), retornoOperacao);
					}
				}
			}
		}
		
		if(!existeSelecionado)
			listaMensagens.addWarning("É necessário selecionar pelo menos uma regra.");
		
		addMensagens(listaMensagens);
		if(!listaMensagens.isEmpty())
			return "";
		
		return RELATORIO;
	}
	
	/**
	 * Retorna o texto explicativo do resultado do relatorio
	 * 
	 * @return
	 */
	public String getTextoExplicativo(){
		return "Caso a execução do script SQL contido na operação da regra retorne algum valor," +
				" ou seja, foram encontrados dados errôneos em algum dos programas que casam com o resultado esperado, será atribuído um retorno de Falha à regra." +
				" Caso contrário, será atribuído um retorno de Sucesso.";
	}
	
	public String voltarRelatorio(){
		return LISTAGEM;
	}
	
	public List<RegraVerificacao> getRegras() {
		return regras;
	}

	public void setRegras(List<RegraVerificacao> regras) {
		this.regras = regras;
	}

	public HashMap<Long, Boolean> getMapRegraRetorno() {
		return mapRegraRetorno;
	}

	public void setMapRegraRetorno(HashMap<Long, Boolean> mapRegraRetorno) {
		this.mapRegraRetorno = mapRegraRetorno;
	}

	public List<RegraVerificacao> getRegrasRelatorio() {
		return regrasRelatorio;
	}

	public void setRegrasRelatorio(List<RegraVerificacao> regrasRelatorio) {
		this.regrasRelatorio = regrasRelatorio;
	}

	public boolean isCheckRegra() {
		return checkRegra;
	}

	public void setCheckRegra(boolean checkRegra) {
		this.checkRegra = checkRegra;
	}

	public boolean isCheckTipo() {
		return checkTipo;
	}

	public void setCheckTipo(boolean checkTipo) {
		this.checkTipo = checkTipo;
	}

	public boolean isCheckSituacao() {
		return checkSituacao;
	}

	public void setCheckSituacao(boolean checkSituacao) {
		this.checkSituacao = checkSituacao;
	}

	public String getNomeRegra() {
		return nomeRegra;
	}

	public void setNomeRegra(String nomeRegra) {
		this.nomeRegra = nomeRegra;
	}

	public Character getTipoRegra() {
		return tipoRegra;
	}

	public void setTipoRegra(Character tipoRegra) {
		this.tipoRegra = tipoRegra;
	}

	public int getSituacaoRegra() {
		return situacaoRegra;
	}

	public void setSituacaoRegra(int situacaoRegra) {
		this.situacaoRegra = situacaoRegra;
	}
}
