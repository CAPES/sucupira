package br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util;

import java.util.LinkedList;
import java.util.List;

import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Responsável por armazenar os logs de pendências na verificação dos dados do programa.
 * 
 * @author Thalisson Muriel
 *
 */
public class VerificacaoPendenciaLogger {
	
	private int cont = 0;
	
	private String contexto;
	
	private boolean logSomenteErro;
	
	/**
	 * Logs das pendências
	 */
	private LinkedList<String> logs;
	
	/**
	 * Construtor padrão
	 */
	public VerificacaoPendenciaLogger(String contexto, boolean logSomenteErro){
		logs = new LinkedList<String>();
		this.contexto = contexto;
		this.logSomenteErro = logSomenteErro;
	}
	
	/**
	 * Responsável registrar um log de denominação da pendência
	 * 
	 * @param log
	 * @param possuiLink
	 */
	
	public synchronized void logDenominacaoPendencia(Pendencia pendencia){
		if(ValidatorUtil.isNotEmpty(pendencia.getDenominacao())){
			logDenominacao(pendencia.getDenominacao(), pendencia.getIdObj(), pendencia.getClassObj());
		}
	}
	
	public synchronized void logPendencia(Pendencia pendencia){
		
		if(logSomenteErro){
			if(pendencia.existeMensagemErro()){
				logDenominacaoPendencia(pendencia);
				for(MensagemPendencia msg : pendencia.getMensagens()){
					logMensagemPendencia(msg);
				}
			}
		}else{
			logDenominacaoPendencia(pendencia);
			for(MensagemPendencia msg : pendencia.getMensagens()){
				logMensagemPendencia(msg);
			}
		}

	}
	
	/**
	 * Responsável registrar um log da pendência
	 * 
	 * @param log
	 */
	public synchronized void logMensagemPendencia(MensagemPendencia log){
		if(!logSomenteErro || (logSomenteErro && log.isErro())){
			logs.addLast(newLinha(log.getTipo(), log.getMensagem(), false));
		}
	}
	
	/**
	 * Responsável registrar um log indicando que não possui pendência
	 */
	public synchronized void logSemPendencia(){
		if(logs.isEmpty()){
			logs.addLast(newLinha(ETipoMensagemPendencia.NENHUM, "<b><i>Não existem pendências.</i></b>", false));
		}
	}
	
	/**
	 * Retorna a lista de todas as pendências existentes
	 * 
	 * @return
	 */
	public synchronized List<String> getLogs(){
		return logs;
	}

	/**
	 * Limpa a lista de log de pendências
	 */
	public synchronized void clear(){
		logs.clear();
	}
	
	/**
	 * Informa que a verificação dos dados está em andamento
	 */
	public void logProcessando(){
		logs.removeFirst();
		
		logs.addFirst(
				"<tr>" +
				"<td colspan=\"2\" style=\"color: #FF0000; text-align: center;\">" +
				"<span id=\"form:load\">" +
				"<img src=\""+contexto+"/images/ajax-loader.gif\" style=\"margin-right: 4px;\">" +
				"<b>Verificando os dados do programa...</b>" +
				"</span>" +
				"</td>" +
				"</tr>"
		);
	}
	
	/**
	 * Informa que a verificação dos dados foi finalizada
	 */
	public void logProcessamentoFinalizado(){
		logs.removeFirst();
		
		logs.addFirst(
				"<tr>" +
				"<td colspan=\"2\" style=\"color: #FF0000; text-align: center;\">" +
				"<b>Verificação dos dados do programa concluída com sucesso.<br/>Foram detectados os seguintes erros/pendências que devem ser ajustados antes do envio dos dados do Programa.</b>" +
				"</td>" +
				"</tr>"
		);
	}
	
	/**
	 * Informa que houve erro na verificação dos dados
	 */
	public void logErroProcessamento(){
		logs.addLast(
				"<tr>"+
				"<td colspan=\"2\" style=\"color: #FF0000; text-align: center;\">"+
				"<b>Houve um erro durante a verificação dos dados do programa. Por favor, contate a CAPES para maiores informações.</b>" +
				"</td>" +
				"</tr>"
		);
	}
	
	/**
	 * Loga a denominação da pendência
	 * @param denominacao
	 * @param idObj
	 * @param classObj
	 */
	private synchronized void logDenominacao(String denominacao, Long idObj, Class<?> classObj){
		
		StringBuilder builder = new StringBuilder();
		
		builder.append("<tr>");
		
		if(ValidatorUtil.isNotEmpty(idObj)){
			builder.append("<td>");
		}else{
			builder.append("<td colspan=\"2\">");
		}
		
		builder.append("<b>"+denominacao+"</b>");
		builder.append("</td>");
		
		if(ValidatorUtil.isNotEmpty(idObj)){
			builder.append("<td width=\"1%\">");
			builder.append("<a id=\"form:link"+(cont++)+"\"");
			builder.append(" onclick=\"mojarra.jsfcljs(document.getElementById('form'),");
			builder.append("{'form:link':'form:link','form:idObj':'"+idObj+"','form:classObj':'"+classObj.getName()+"'},'_blank');");
			builder.append("return false\" href=\"#\">");
			builder.append("<img title=\"Corrigir Pendência\" alt=\"Corrigir Pendência\" src=\""+contexto+"/images/selecionar.png\">");
			builder.append("</a>");
			builder.append("</td>");
		}
		
		builder.append("</tr>");
		
		logs.addLast(builder.toString());
	}
	
	/**
	 * Responsável criar uma linha em uma tabela html
	 * 
	 * @param log
	 * @param isCategoria
	 * @return
	 */
	private synchronized String newLinha(ETipoMensagemPendencia tipo, String log, boolean isCategoria){
		
		StringBuilder builder = new StringBuilder();

		builder.append((isCategoria ? "<tr class=\"titulo\">" : "<tr>"));
		
		if(tipo==ETipoMensagemPendencia.NENHUM){
			builder.append("<td colspan=\"2\">");
			builder.append(log);
			builder.append("</td>");
		}else{
			builder.append("<td colspan=\"2\">");
			builder.append("<img title=\""+tipo.getDescricao()+"\"");
			builder.append(" alt=\""+tipo.getDescricao()+"\""); 
			builder.append(" src=\""+contexto +(tipo == ETipoMensagemPendencia.ERRO ? "/images/ico-erro.png" : "/images/ico-aviso.png")+"\">");
			builder.append(" &nbsp;");
			builder.append(log);
			builder.append("</td>");
		}
		
		builder.append("</tr>");
		
		return builder.toString();
	}
}