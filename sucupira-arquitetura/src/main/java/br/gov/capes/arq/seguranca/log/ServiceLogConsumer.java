package br.gov.capes.arq.seguranca.log;

import java.util.Date;
import java.util.LinkedList;
import java.util.Queue;

import br.gov.capes.arq.seguranca.dominio.ErroOperacao;
import br.gov.capes.arq.seguranca.dominio.RastreioOperacao;
import br.gov.capes.arq.seguranca.dominio.RegistroEntrada;
import br.gov.capes.arq.seguranca.dominio.Usuario;

/**
 * Classe consumidora dos logs pendentes. Os logs são gerados pelos diversos casos de usos 
 * e são enfileirados na fila recebida como parâmetro do LogConsumor.
 * 
 * Esta Thread é um Consumidor que no momento que há logs para consumir ela registra-o no local 
 * específico. 
 *
 * @author Mário Melo
 *
 */

public class ServiceLogConsumer extends Thread{
	
	/** Responsável pelas operações de persistência relativas aos logs */
	private ProcessadorLog processadorLog;
	
	/** Responsável pelo rastreio de operação */
	private Queue<RastreioOperacao> queue;

	
	public ServiceLogConsumer(ProcessadorLog processadorLog) {
		queue = new LinkedList<RastreioOperacao>();
		this.processadorLog = processadorLog;
	}

	public void run(){
		
		try{
			while (true) {
				RastreioOperacao log = null;
				synchronized (queue) {
					if (!queue.isEmpty()) {
						log = queue.poll();
					} else {
						queue.wait();
					}
				}
				if (log != null) {
					processadorLog.gravaLogOperacao(log);
				}
			}
		}catch(Exception e){
			e.printStackTrace();
		}
		

	}
	
	/**
	 * Faz o log de visualização a uma entidade
	 *  
	 * @param classe
	 * @param id
	 * @param registroEntrada
	 * @param sistema
	 */
	public void writeOperacaoLog(String parametros,long idRegistroEntrada, String url, String stackTraceErro, long tempoOperacao, Usuario u) {
		synchronized (queue) {
			
			RastreioOperacao log = gerarRastreioOperacao(parametros, url, stackTraceErro, tempoOperacao, u);
			
			queue.add(log);
			queue.notifyAll();
		}
	}
	
	/**
	 * Responsável por gerar o rastreio de operação
	 * 
	 * @param parametros
	 * @param url
	 * @param stackTraceErro
	 * @param tempoOperacao
	 * @param u
	 * @return
	 */
	public RastreioOperacao gerarRastreioOperacao(String parametros,String url, String stackTraceErro, long tempoOperacao, Usuario u){
		RastreioOperacao log = new RastreioOperacao();
		log.setDataOperacao(new Date());
		log.setParametro( (parametros == null || parametros.isEmpty()) ? "#" : parametros);
		log.setRegistroEntrada(new RegistroEntrada());
		log.getRegistroEntrada().setId(u.getRegistroEntrada().getId());
		log.setUrl(url);
		log.setTempoOperacao(tempoOperacao);
		
		String dsUsuarioUltimaAlteracao = u.getLogin();
		
		if(u.getUsuarioLogado() != null)
			dsUsuarioUltimaAlteracao = u.getUsuarioLogado().getLogin();
		
		log.setDsUsuarioUltimaAlteracao(dsUsuarioUltimaAlteracao);
		
		if(stackTraceErro != null && !stackTraceErro.equals("")){
			ErroOperacao erroOperacao = new ErroOperacao();
			erroOperacao.setStackTrace(stackTraceErro);
			erroOperacao.setDataHora(log.getDataOperacao());
			erroOperacao.setDhUltimaAlteracao(log.getDataOperacao());
			erroOperacao.setDsUsuarioUltimaAlteracao(dsUsuarioUltimaAlteracao);
			
			log.setErroOperacao(erroOperacao);
		}else
			log.setErroOperacao(null);
		
		return log;
	}
	
	/**
	 * Log as operações solicitadas pelos usuários na web
	 * 
	 * @param log
	 */
//	public void addOperacaoLog(RastreioOperacao log) {
//		synchronized (queue) {
//			queue.add(log);
//			queue.notifyAll();
//		}
//	}
}
