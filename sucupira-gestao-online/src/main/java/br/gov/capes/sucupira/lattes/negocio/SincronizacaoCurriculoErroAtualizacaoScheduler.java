package br.gov.capes.sucupira.lattes.negocio;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.ejb.EJB;
import javax.ejb.Lock;
import javax.ejb.LockType;
import javax.ejb.Schedule;
import javax.ejb.Singleton;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.Unmarshaller;

import org.jboss.weld.context.bound.BoundSessionContext;

import com.google.common.collect.Lists;

import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.lattes.dao.CurriculoErroAtualizacaoDao;
import br.gov.capes.sucupira.lattes.dominio.PessoaConsultaLattes;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorScheduler;

/**
 * 
 * @author Thalisson Muriel
 *
 */
@Singleton
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class SincronizacaoCurriculoErroAtualizacaoScheduler extends ProcessadorScheduler{
	
	@Inject
    private BoundSessionContext sessionContext;
	
	@EJB
	private ProcessadorSincronizacaoCurriculoLattes processadorCurriculoLattes;
	
	@Inject
	private CurriculoErroAtualizacaoDao dao;
	
	private AtomicBoolean busy = new AtomicBoolean(false);
	
	@Schedule(hour="05, 12, 16", minute="00", persistent=false)
	@Lock(LockType.READ)
	public void executar() throws Exception {
		if(!verificarPermissaoProcessamentoServidor(ParametroHelper.getInstance().getParametro(ParametrosGerais.SERVIDOR_ATUALIZACAO_LATTES)))
			return;
		if(!busy.compareAndSet(false, true))
            return;
		
		try {
			List<PessoaConsultaLattes> pessoas = dao.findPessoasByAllErros();
			if (ValidatorUtil.isNotEmpty(pessoas)) {

				String email = ParametroHelper.getInstance().getParametro(ParametrosGerais.EMAIL_ERRO);
			
				JAXBContext jc = JAXBContext.newInstance("br.gov.capes.sucupira.webservice.lattes.dominio");
				Unmarshaller unmarshaller = jc.createUnmarshaller();
						
				List<List<PessoaConsultaLattes>> partition = Lists.partition(pessoas, 500);
				
				List<ThreadSincronizacaoCurriculoLattes> threads = new ArrayList<ThreadSincronizacaoCurriculoLattes>();
				
				for(int i = 0; i < partition.size(); i++){
					PacoteAtualizacaoLattes pacote = new PacoteAtualizacaoLattes();
					pacote.setEmailErro(email);
					pacote.setUnmarshaller(unmarshaller);
					pacote.setUsuario(getUsuario());
					
					ThreadSincronizacaoCurriculoLattes thread = new ThreadSincronizacaoCurriculoLattes();
					thread.setProcessadorCurriculoLattes(processadorCurriculoLattes);
					thread.setSessionContext(sessionContext);
					thread.setPessoas(partition.get(i));
					thread.setPacote(pacote);
					
					threads.add(thread);
				}
				
				ExecutorService executorService = Executors.newCachedThreadPool();
				ExecutorCompletionService<String> completionService = new ExecutorCompletionService<>(executorService);
				
				for(ThreadSincronizacaoCurriculoLattes thread : threads)
					completionService.submit(thread);
				
		        for(int i = 0; i < threads.size(); i++){
		            try {
		            	System.out.println(completionService.take().get());
		            } catch (InterruptedException | ExecutionException e){
		                e.printStackTrace();
		            }
		        }
				
				executorService.shutdown();
			}
		} finally {
			busy.set(false);
		}
	}
	
	private UsuarioSucupira getUsuario(){
		UsuarioSucupira usuario = new UsuarioSucupira();
		usuario.setLogin("TIMER_CORRECAO_LATTES_WEBSUCUPIRA");
		return usuario;
	}
	
}