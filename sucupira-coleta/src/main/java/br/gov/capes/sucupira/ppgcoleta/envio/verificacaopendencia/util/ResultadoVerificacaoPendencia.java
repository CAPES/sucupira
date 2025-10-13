package br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util;

import java.util.ArrayList;
import java.util.List;

import br.gov.capes.arq.util.ValidatorUtil;

public class ResultadoVerificacaoPendencia {

	private ECategoriaVerificacaoPendencia categoria;
	
	private Exception exception;
	
	private boolean finalizado;
	
	private boolean logSomenteErro;
	
	private List<Pendencia> pendencias;
	
	private VerificacaoPendenciaLogger logger;
	
	public ResultadoVerificacaoPendencia(ECategoriaVerificacaoPendencia categoria, String contexto, boolean logSomenteErro){
		this.categoria = categoria;
		this.logSomenteErro = logSomenteErro;
		this.exception = null;
		this.finalizado = false;
		this.pendencias = new ArrayList<Pendencia>();
		this.logger = new VerificacaoPendenciaLogger(contexto, logSomenteErro);
	}
	
	/**
	 * Adiciona uma nova pendência a lista de pendências 
	 * @param pendencia
	 */
	public void addPendencia(Pendencia pendencia){
		pendencias.add(pendencia);
		logger.logPendencia(pendencia);
	}
	
	/**
	 * Registra alguma exceção que tenha ocorrido
	 * @param e
	 */
	public void registrarException(Exception e){
		this.exception = e;
		finalizado = true;
		logger.logErroProcessamento();
	}
	
	/**
	 * Finaliza a verificação de pendência
	 */
	public void finalizarVerificacao() {
		finalizado = true;
		
		if(!isOcorreuErro()){
			if(pendencias.isEmpty() || (logSomenteErro && !existeMensagemErro())){
				logger.logSemPendencia();
			}
		}
		
	}
	
	/**
	 * Verifica se aconteceu algum erro, vendo se houve alguma exceção lançada
	 * @return
	 */
	public boolean isOcorreuErro(){
		return exception != null;
	}
	
	/**
	 * Verifica se existe alguma mensagem de erro
	 * @return
	 */
	public boolean existeMensagemErro(){
		if(ValidatorUtil.isEmpty(pendencias)){
			return false;
		}
		
		for(Pendencia pendencia : pendencias){
			if(pendencia.existeMensagemErro()){
				return true;
			}
		}
		
		return false;
	}

	public List<Pendencia> getPendencias() {
		return pendencias;
	}

	public void setPendencias(List<Pendencia> pendencias) {
		this.pendencias = pendencias;
	}

	public ECategoriaVerificacaoPendencia getCategoria() {
		return categoria;
	}

	public void setCategoria(ECategoriaVerificacaoPendencia categoria) {
		this.categoria = categoria;
	}

	public Exception getException() {
		return exception;
	}

	public boolean isFinalizado() {
		return finalizado || isOcorreuErro();
	}
	
	public VerificacaoPendenciaLogger getLogger(){
		return logger;
	}
	
}
