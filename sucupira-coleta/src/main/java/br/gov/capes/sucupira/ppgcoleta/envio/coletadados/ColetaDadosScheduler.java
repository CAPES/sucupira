package br.gov.capes.sucupira.ppgcoleta.envio.coletadados;

import java.util.HashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.ejb.EJB;
import javax.ejb.Lock;
import javax.ejb.LockType;
import javax.ejb.Schedule;
import javax.ejb.Singleton;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;

import org.hibernate.exception.LockAcquisitionException;
import org.jboss.weld.context.bound.BoundSessionContext;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.ErrorUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.comum.ppg_gestao.util.ProgramaUtil;
import br.gov.capes.sucupira.ppgcoleta.dao.GerenciadorFilaProcessamentoDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.FilaProcessamento;
import br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor.ExecutorColetaDados;
import br.gov.capes.sucupira.ppgcoleta.envio.coletadados.util.DadosPersistenciaEnvioColeta;
import br.gov.capes.sucupira.ppgcoleta.envio.comum.ParametrosExecutorEnvioColeta;
import br.gov.capes.sucupira.ppgcoleta.negocio.ProcessadorEnvioColeta;
import br.gov.capes.sucupira.ppgcoleta.negocio.ProcessadorFilaProcessamento;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por verificar periodicamente se existe programas na fila de processamento
 * para o envio do coleta
 * 
 * @author Jusabe Samuel
 */
@Singleton
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class ColetaDadosScheduler extends ProcessadorSucupira {

	@EJB
	private ProcessadorEnvioColeta processadorEnvioColeta;
	
	@EJB
	private ProcessadorFilaProcessamento processadorFila;

	@Inject
	private GerenciadorFilaProcessamentoDao gerenciadorFilaProcessamentoDao;
	
	@Inject
	private ExecutorColetaDados executorColetaDados;
	
	@Inject
	private BoundSessionContext sessionContext;
	
	private AtomicBoolean busy = new AtomicBoolean(false);
	
	@Schedule(hour="*", minute = "*", persistent=false)
	@Lock(LockType.READ)
	public void processarEnvioColeta() throws Exception {
		
		if (!busy.compareAndSet(false, true)) {
            return;
        }
		
		try {
			sessionContext.associate(new HashMap<String, Object>());
			sessionContext.activate();
			
			/* Verifica se o envio está habilitado */
			if(ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.HABILITA_ENVIO_COLETA) ){

				//Da uma dormidinha só pra tentar evitar que todos tentem pegar a fila ao mesmo tempo
				Thread.sleep((long)Math.random()*10);
				
				//Recupera um novo elemento da fila de processamento
				FilaProcessamento fila = gerenciadorFilaProcessamentoDao.recuperarProximoFila();
				
				try{
					
					if(fila != null){
						
						boolean emAssociacao = ProgramaUtil.isProgramaEmAssociacao(fila.getPrograma());
						fila.getPrograma().setRede(emAssociacao);
						
						DadosPersistenciaEnvioColeta dados = new DadosPersistenciaEnvioColeta();
	
						ParametrosExecutorEnvioColeta params = new ParametrosExecutorEnvioColeta(fila);
						
						executorColetaDados.coletar(params, dados);
						
						AddPrograma addPrograma = processadorEnvioColeta.cadastrar(params, dados);
						
						enviarEmailSucesso(fila, addPrograma);
						
					}
					
				}catch(Exception e){
					
					if(fila != null){
						handleErro(fila, e);
					}
					
					throw e;
				}

			}
			
		}finally {
            busy.set(false);
            sessionContext.invalidate();
            sessionContext.deactivate();
        }
	}

	/**
	 * Lida com o erro que aconteceu durante o envio
	 * @param fila
	 * @param info
	 * @param e
	 * @throws Exception
	 * @throws DAOException
	 */
	private void handleErro(FilaProcessamento filaProcessamento, Exception e) throws Exception, DAOException {
		if(e.getCause() instanceof LockAcquisitionException){
			processadorFila.atualizarSituacao(filaProcessamento, FilaProcessamento.NAO_PROCESSADO);
		}else{
			processadorFila.atualizarSituacao(filaProcessamento, FilaProcessamento.ERRO_PROCESSAMENTO);
			
			enviarEmailErro(filaProcessamento, e);
			
			eviarEmailErroCoordenador(filaProcessamento);
		}
		
	}

	/**
	 * Envia um e-mail ao coordenador informando que houve erro no processamento de dados.
	 * @param filaProcessamento
	 * @param addPrograma
	 */
	private void eviarEmailErroCoordenador(FilaProcessamento filaProcessamento) {
		String conteudo = "Caro Coordenador de Programa,<br><br>" +
				"Ocorreu um problema em sua solicitação de envio dos dados do coleta, com as seguintes informações abaixo. "
				+ "Por favor, envie novamente os dados e caso o problema persista entre em contato com a CAPES para maiores esclarecimentos:<br><br>" +

				"Número/Ano: <b>" + filaProcessamento.getNumeroAno() + "</b><br>" +
				"Programa: <b>" + filaProcessamento.getPrograma().getDescricao() + "</b><br>" +
				"Calendário: <b>" + filaProcessamento.getClientelaPrograma().getCalendario().getDenominacao() + "</b><br>";

		enviarEmail(filaProcessamento.getEmailCoordenador(), "Solicitação de Envio dos Dados do Coleta", conteudo);
		
	}

	/**
	 * Envia o email de erro informando o que aconteceu
	 * @param filaProcessamento
	 * @param e
	 */
	private void enviarEmailErro(FilaProcessamento filaProcessamento, Exception e) {
		String email = ParametroHelper.getInstance().getParametro(ParametrosGerais.EMAIL_ERRO);
		if(isNotEmpty(email)){
			String assunto = "[ERRO] Solicitação de Envio dos Dados do Coleta";
			String msg = 	ErrorUtil.traceHtmlException(e, null, null) +
							" Coordenador:"+filaProcessamento.getLoginCoordenador() +
							" Calendário: "+filaProcessamento.getClientelaPrograma().getCalendario().getId() +
							" Programa: "+filaProcessamento.getClientelaPrograma().getPrograma().getId() +
							" Número/Ano: "+filaProcessamento.getNumeroAno();
			enviarEmail(email, assunto,  msg);
		}
	}
	
	/**
	 * 
	 * @param fila
	 * @param addPrograma
	 */
	private void enviarEmailSucesso(FilaProcessamento fila, AddPrograma addPrograma) {
		String conteudo = "Caro Coordenador de Programa,<br><br>" +
				"Sua solicitação de envio dos dados do coleta, com as seguintes informações, foi enviada com sucesso:<br><br>" +

				"Número/Ano: <b>" + fila.getNumeroAno() + "</b><br>" +
				"Instituição de Ensino: <b>" + addPrograma.getAddProgramaIesPrincipal().getNomeIes() + "</b><br>" +
				"Programa: <b>" + addPrograma.getNomeCodigoPrograma() + "</b><br>" +
				"Data do envio: <b>" + StringUtil.formataData(addPrograma.getDataFoto()) + "</b><br>" +
				"Situação: <b>" + addPrograma.getSituacaoAtual().getNomeSituacao() + "</b>.";

		enviarEmail(fila.getEmailCoordenador(), "Solicitação de Envio dos Dados do Coleta", conteudo);
	}

}
