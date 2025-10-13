package br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor;

import java.util.HashMap;

import javax.inject.Inject;

import org.jboss.weld.context.bound.BoundRequestContext;

import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.arq.email.MailBody;
import br.gov.capes.arq.email.ServiceEmail;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.ErrorUtil;
import br.gov.capes.sucupira.ppgcoleta.envio.comum.AbstractExecutorColeta;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ECategoriaVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ParametrosExecutorVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.Pendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ResultadoVerificacaoPendenciaObserver;

/**
 * Classe abstrata para agrupar as operações comuns entre os executores de verificação de pendência
 * @author Jusabe Samuel
 */
public abstract class AbstractExecutorVerificacaoPendencia extends AbstractExecutorColeta implements IExecutorVerificacaoPendencia {

	@Inject
	protected BoundRequestContext context;
	
	@Inject
	protected ServiceEmail serviceEmail;
	
	/** Categoria ao qual o verificador irá executar a verificação */
	protected ECategoriaVerificacaoPendencia categoria;
	
	/** Observer utilizado para computar o resultado da verificação */
	protected ResultadoVerificacaoPendenciaObserver observer;
	
	/**
	 * Responsável por ser um template method
	 * chamado pelo executor para começar a verificação de pendência
	 */
	@Override
	public void run() {
		
		Thread.currentThread().setName("Thread Verificadora - "+categoria.getNome());
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		
		try{

			context.associate(map);
			context.activate();
			
			executarVerificacao();
			
		}catch(Exception e){
		
			registrarException(e);
			enviarEmailErro(e);
			
		}finally{
		
			try{
				
				finalizarVerificacao();
				context.invalidate();
				context.deactivate();
				
			}finally{
				
				context.dissociate(map);
				
			}
		
		}
	}
	
	/**
	 * Retorna o ID da instituição de ensino, caso a instituicaoEnsino não seja principal
	 * @return
	 */
	public long getIdInstituicaoEnsinoRede(){
		long idIes = 0;
		
		ParametrosExecutorVerificacaoPendencia parametrosVerificacao = (ParametrosExecutorVerificacaoPendencia)parametros;
		if(!parametrosVerificacao.getProgramaIes().getPrincipal())
			idIes = parametrosVerificacao.getProgramaIes().getInstituicaoEnsino().getId();
		
		return idIes;
	}
	
	/**
	 * Cria uma pendencia sem denominacao 
	 * @return
	 */
	public Pendencia criarPendencia(){
		return criarPendencia("");
	}
	/**
	 * Cria uma pendência com sua denominacao
	 * @param denominacao
	 * @return
	 */
	public Pendencia criarPendencia(String denominacao){
		return criarPendencia(denominacao, null);
	}
	
	/**
	 * Cria uma pendência com uma denominação e um objeto para correção
	 * @param denominacao
	 * @param obj
	 * @return
	 */
	public Pendencia criarPendencia(String denominacao, PersistDB obj){
		return criarPendencia(denominacao, null, obj);
	}
	
	public Pendencia criarPendencia(String denominacao, String siglaIes, PersistDB obj){
		if(isEmpty(siglaIes)){
			return new Pendencia(denominacao, categoria, obj);
		}else{
			return new Pendencia(String.format("<i>(%s)</i> - %s", siglaIes, denominacao), categoria, obj);
		}
	}
	
	/**
	 * Cria e adiciona uma pendencia sem denominação ao observer do tipo Erro
	 * @param msg
	 */
	public void addPendenciaErro(String msg){
		Pendencia pendencia = criarPendencia();
		pendencia.addMensagemErro(msg);
		observer.addPendencia(pendencia);
	}
	
	/**
	 * Cria e adiciona uma pendencia sem denominação ao observer do tipo Aviso
	 * @param msg
	 */
	public void addPendenciaAviso(String msg){
		Pendencia pendencia = criarPendencia();
		pendencia.addMensagemAviso(msg);
		observer.addPendencia(pendencia);
	}
	
	/**
	 * Adicioina uma nova pendencia ao observer
	 * @param pendencia
	 */
	public void addPendencia(Pendencia pendencia){
		if(pendencia.existeMensagem()){
			observer.addPendencia(pendencia);
		}
	}
	
	/**
	 * Registra alguma exceção que tenha acontecido
	 * @param e
	 */
	public void registrarException(Exception e){
		e.printStackTrace();
		observer.registrarException(categoria, e);
	}
	
	/**
	 * Finaliza o processo de finalização
	 */
	public void finalizarVerificacao(){
		observer.finalizarVerificacao(categoria);
	}
	
	/**
	 * Envia o email de erro da verificação de pendência
	 * @param usuario
	 * @param exception
	 * @throws DAOException
	 */
	public void enviarEmailErro(Exception exception) {
		String email = ParametroHelper.getInstance().getParametro(ParametrosGerais.EMAIL_ERRO);
		if(isEmpty(email) || isEmpty(exception)) 
			return;
		
		MailBody mailBody = new MailBody();
		
		mailBody.setEmail(email);
		mailBody.setAssunto("[ERRO-SUCUPIRA-VERICACAO-PENDÊNCIA] - ("+categoria.getNome()+") - "+parametros.getPrograma().getDescricao()+")");
		mailBody.setMensagem(ErrorUtil.traceException(exception, null, null));
		
		serviceEmail.send(mailBody);
	}
}
