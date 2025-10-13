package br.gov.capes.sucupira.avaliacao.analise_ficha.jsf;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.AbstractMBean;
import br.gov.capes.arq.seguranca.helper.AutorizacaoHelper;
import br.gov.capes.sucupira.avaliacao.analise_ficha.negocio.ProcessadorSolicitacaoAnaliseFicha;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;

@Named
@SessionScoped
public class ProcessamentoLoteAnaliseFichaMBean extends AbstractMBean {

	@EJB
	private ProcessadorSolicitacaoAnaliseFicha processador;
	
	@Inject
	private InfoUsuarioBean usuarioMBean;
	
	@Inject
	private AutorizacaoHelper autoricacaoHelper;
	
	private Map<Long, Future<Boolean>> processamento;
	
	@PostConstruct
	public void init() {
		this.processamento = new HashMap<>();
	}
	
	public void iniciaProcessamento(List<AbstractFichaAvaliacao> fichas, Map<String, Object> parametrizacao) throws NegocioException {
		
		if (isProcessando()) {
			throw new NegocioException("Existe um processamento em andamento. Aguarde a sua conclusão e solicite novamente.");
		}

		if (fichas == null || fichas.isEmpty()) {
			throw new NegocioException("Não foram informadas fichas para análise em lote.");
		}
		
		final String token = autoricacaoHelper.getAccessToken(getCurrentSession());
		final UsuarioSucupira usuarioLogado = usuarioMBean.getUsuario();
		processamento = new HashMap<>();
		ExecutorService executor = Executors.newFixedThreadPool(5);
		for (final AbstractFichaAvaliacao ficha : fichas) {
			processamento.put(ficha.getId(), executor.submit(new SolicitacaoLoteExecutor(processador, usuarioLogado, token, ficha, parametrizacao), false));
		}
		
		executor.shutdown();
		addMensagemInformacao("Processamento da análise em lote iniciado.");
	}
	
	public boolean isFichaProcessada(AbstractFichaAvaliacao ficha) {
		
		if (processamento == null || processamento.isEmpty())
			return false;

		Future<Boolean> future = processamento.get(ficha.getId());
		if (future != null) {
			return future.isDone() && !future.isCancelled();
		}
		
		return false;
	}
	
	public boolean isProcessando() {
		
		if (processamento == null || processamento.isEmpty())
			return false;

		for (Future<Boolean> entry : processamento.values()) {
			if (entry != null && !entry.isDone()) {
				return true;
			}
		}
		
		return false;
	}
	
	public long getTotalProcessamento() {
		if (processamento == null)
			return 0;

		return processamento.size();
	}
	
	public long getTotalProcessado() {
		if (processamento == null)
			return 0;

		long total = 0;
		for (Future<Boolean> entry : processamento.values()) {
			if (entry != null && entry.isDone()) {
				total++;
			}
		}
		
		return total;
	}
	
	public long getTotalError() {
		if (processamento == null)
			return 0;

		long total = 0;
		for (Future<Boolean> entry : processamento.values()) {
			if (entry != null && entry.isDone() && entry.isCancelled()) {
				total++;
			}
		}
		
		return total;
	}
	
	static class SolicitacaoLoteExecutor implements Runnable {

		private ProcessadorSolicitacaoAnaliseFicha processador;
		
		private UsuarioSucupira usuario;
		
		private String token;
		
		private AbstractFichaAvaliacao ficha;
		
		private Map<String,Object> parametrizacao;
		
		public SolicitacaoLoteExecutor(ProcessadorSolicitacaoAnaliseFicha processador, UsuarioSucupira usuario,
				String token, AbstractFichaAvaliacao ficha, Map<String, Object> parametrizacao) {
			super();
			this.processador = processador;
			this.usuario = usuario;
			this.token = token;
			this.ficha = ficha;
			this.parametrizacao = parametrizacao;
		}

		@Override
		public void run() {
			try {
				processador.solicitarAnaliseFichaComIaDav(ficha, parametrizacao, usuario, token).get();
			} catch (InterruptedException | ExecutionException e) {
				throw new RuntimeException(e);
			}
		}
		
	}
}
