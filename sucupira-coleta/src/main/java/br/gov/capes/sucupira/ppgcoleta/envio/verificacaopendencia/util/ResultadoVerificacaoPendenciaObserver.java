package br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Agregador de pendências para ser um observer
 *  
 * @author Jusabe Samuel
 */
public class ResultadoVerificacaoPendenciaObserver {

	/**
	 * Estrutura que armazena as categorias e seus resultados
	 */
	private Map<ECategoriaVerificacaoPendencia, ResultadoVerificacaoPendencia> mapaCategoriaPendencia;
	
	/** 
	 * Contexto da aplicação 
	 */
	private String contexto;
	
	private boolean observeSomenteErro;
	
	private boolean executouVerificacaoParcial;
	
	/**
	 * Construtor responsável por inicializar as variáveis
	 * @param contexto
	 * @param observeSomenteErro
	 * @param categorias
	 */
	public ResultadoVerificacaoPendenciaObserver(String contexto, boolean observeSomenteErro, ECategoriaVerificacaoPendencia[] categorias){
		this.contexto = contexto;
		this.observeSomenteErro = observeSomenteErro;
		this.executouVerificacaoParcial = false;
		
		mapaCategoriaPendencia = new ConcurrentHashMap<ECategoriaVerificacaoPendencia, ResultadoVerificacaoPendencia>();
		for(ECategoriaVerificacaoPendencia categoria : categorias){
			createNewResultadoVerificacaoPendencia(categoria);
		}
	}

	/**
	 * Cria um novo resultado de verificação de pendencia para uma categoria
	 * @param categoria
	 */
	public void createNewResultadoVerificacaoPendencia(ECategoriaVerificacaoPendencia categoria){
		mapaCategoriaPendencia.put(categoria, new ResultadoVerificacaoPendencia(categoria, contexto, observeSomenteErro));
	}
	
	/**
	 * Adiciona uma nova pendência ao observer
	 * @param pendencia
	 */
	public void addPendencia(Pendencia pendencia){
		ResultadoVerificacaoPendencia resultado = getResultadoVerificacao(pendencia.getCategoria());
		resultado.addPendencia(pendencia);
	}
	
	/**
	 * Retorna o resultado da verificação de pendencia da categoria
	 * @param categoria
	 * @return
	 */
	public ResultadoVerificacaoPendencia getResultadoVerificacao(ECategoriaVerificacaoPendencia categoria){
		return mapaCategoriaPendencia.get(categoria);
	}
	
	/**
	 * Verifica se existe alguma mensagem de erro
	 * @return
	 */
	public boolean existeMensagemErro(){
		for(ResultadoVerificacaoPendencia resultado : mapaCategoriaPendencia.values()){
			if(resultado.existeMensagemErro()){
				return true;
			}
		}
		return false;
	}
	
	/**
	 * Verifica se o processamento de todas as categorias finalizou
	 * @return
	 */
	public boolean isProcessamentoFinalizado(){
		
		for(ResultadoVerificacaoPendencia categoria : mapaCategoriaPendencia.values()){
			if(!categoria.isFinalizado()){
				return false;
			}
		}
		
		return true;
	}

	/**
	 * Verifica se o processamento de uma determinada categoria já finalizou
	 * @param categoria
	 * @return
	 */
	public boolean isProcessamentoFinalizado(ECategoriaVerificacaoPendencia categoria) {
		ResultadoVerificacaoPendencia resultado = getResultadoVerificacao(categoria);
		return resultado != null && resultado.isFinalizado();
	}
	
	/**
	 * Verifica se ocorreu algum erro na verificação
	 * @param categoria
	 * @return
	 */
	public boolean isOcorreuErro(){
		
		for(ResultadoVerificacaoPendencia categoria : mapaCategoriaPendencia.values()){
			if(categoria.isOcorreuErro()){
				return true;
			}
		}
		
		return false;
	}
	
	/**
	 * Verifica se ocorreu algum erro na verificação da categoria
	 * @param categoria
	 * @return
	 */
	public boolean isOcorreuErro(ECategoriaVerificacaoPendencia categoria){
		ResultadoVerificacaoPendencia resultado = getResultadoVerificacao(categoria);
		return resultado != null && resultado.isOcorreuErro();
	}

	/**
	 * Registra uma exceção no observer
	 * @param categoria
	 * @param e
	 */
	public void registrarException(ECategoriaVerificacaoPendencia categoria, Exception e) {
		ResultadoVerificacaoPendencia resultado = getResultadoVerificacao(categoria);
		resultado.registrarException(e);
	}

	/**
	 * Responsável por finalizar o processamento de uma categoria
	 * @param categoria
	 */
	public void finalizarVerificacao(ECategoriaVerificacaoPendencia categoria) {
		ResultadoVerificacaoPendencia resultado = getResultadoVerificacao(categoria);
		resultado.finalizarVerificacao();
	}

	public boolean isExecutouVerificacaoParcial() {
		return executouVerificacaoParcial;
	}

	public void setExecutouVerificacaoParcial(boolean executouVerificacaoParcial) {
		this.executouVerificacaoParcial = executouVerificacaoParcial;
	}
}
