package br.gov.capes.sucupira.gestaoppg.migracaoPrograma.jsf;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.TreeMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import javax.enterprise.context.ConversationScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.DadosMigradosDto;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.MigracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor.ExecutorCarregamento;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor.ExecutorCarregamentoAreaConcentracao;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor.ExecutorCarregamentoConceito;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor.ExecutorCarregamentoDiscente;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor.ExecutorCarregamentoDisciplina;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor.ExecutorCarregamentoDocente;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor.ExecutorCarregamentoFinanciador;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor.ExecutorCarregamentoFormulario;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor.ExecutorCarregamentoLinhaPesquisa;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor.ExecutorCarregamentoParticipante;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor.ExecutorCarregamentoProducao;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor.ExecutorCarregamentoProducaoRelevante;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor.ExecutorCarregamentoProjetoPesquisa;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor.ExecutorCarregamentoTrabalhoConclusao;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor.ExecutorCarregamentoTurma;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.helper.MigracaoProgramaHelper;
import br.gov.capes.sucupirabase.jsf.componente.AbstractNavigationTabButtons;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;
import br.gov.capes.sucupirabase.jsf.componente.Tab;
import br.gov.capes.sucupirabase.jsf.componente.TabButtonMBean;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

@Named
@ConversationScoped
public class ControladorMigracaoProgramaMBean extends AbstractNavigationTabButtons<MigracaoPrograma>{
	
	private static final String TRANSACAO = "gerenteDTI_migracaoProgramas_gerenciar";
	
	@Inject
	private ExecutorMigracaoDadosPrograma executor;
	
	@Inject
	private ConfirmacaoCpfSenha confirmacao;
	
	@Inject
	private SegurancaMBean segurancao;
	
	private TabButtonMBean mbean;
	
	public String inicia() throws Exception{
		
		checkTransacao(TRANSACAO);
		
		iniciarConversacao();
		
		obj = new MigracaoPrograma();
		obj.iniciaDadosGerais();
		obj.iniciaListagem();
		
		mapaAbas = new TreeMap<Integer,Tab>();
		
		mapaAbas.put(1, new Tab("Identificação", true, MigracaoProgramaMBean.class));
		mapaAbas.put(2, new Tab("Dados da Migração", true, DadosMigracaoProgramaMBean.class));
		mapaAbas.put(3, new Tab("Resumo", true, ResumoMigracaoProgramaMBean.class));
		
		return mudarAba(1, 1);
	}
	
	public String iniciaAlteracao() throws Exception{
		
		checkTransacao(TRANSACAO);
		
		Long idMigracao = getParameterLong("migracao");
		getGenericDao().checkExitencia(MigracaoPrograma.class, idMigracao);
		
		obj = getGenericDao().findByPrimaryKey(MigracaoPrograma.class, idMigracao);
		obj.iniciaListagem();
		
		ExecutorService executorService = Executors.newCachedThreadPool();
		DadosMigradosDto dados = MigracaoProgramaHelper.StringToDadosMigracaoDto(obj.getDetalheMigracao());
		
		List<Class<? extends ExecutorCarregamento>> carregamentos = Arrays.asList(
				ExecutorCarregamentoAreaConcentracao.class, 
				ExecutorCarregamentoLinhaPesquisa.class,
				ExecutorCarregamentoFinanciador.class,
				ExecutorCarregamentoFormulario.class,
				ExecutorCarregamentoDisciplina.class,
				ExecutorCarregamentoTurma.class,
				ExecutorCarregamentoProjetoPesquisa.class,
				ExecutorCarregamentoDiscente.class,
				ExecutorCarregamentoDocente.class,
				ExecutorCarregamentoParticipante.class,
				ExecutorCarregamentoProducao.class,
				ExecutorCarregamentoProducaoRelevante.class,
				ExecutorCarregamentoTrabalhoConclusao.class,
				ExecutorCarregamentoConceito.class);
		
		List<Future<Boolean>> resultados = new ArrayList<>();
		for (Class<? extends ExecutorCarregamento> clazz : carregamentos){
			ExecutorCarregamento executor = BeanUtil.getBean(clazz);
			executor.setMigracao(obj);
			executor.setDados(dados);
			
			resultados.add(executorService.submit(executor));
		}

		executorService.shutdown();
		
		for (Future<Boolean> task : resultados) 
			task.get();
		
		mapaAbas = new TreeMap<Integer,Tab>();
		
		mapaAbas.put(1, new Tab("Identificação", true, MigracaoProgramaMBean.class));
		mapaAbas.put(2, new Tab("Dados da Migração", true, DadosMigracaoProgramaMBean.class));
		mapaAbas.put(3, new Tab("Resumo", true, ResumoMigracaoProgramaMBean.class));
		
		iniciarConversacao();
		return mudarAba(1, 1);
	}
	
	@Override
	public String mudarAba(int abaOrigem, int abaDestino) throws Exception {
		
		if (!mapaAbas.containsKey(abaDestino)) 
			return null;
		
		if (mbean != null){
			if (!mbean.valida())
				return null;
			mbean.carregaObj();
		}
		
		if (mapaAbas.containsKey(abaOrigem))
			mapaAbas.get(abaOrigem).setHabilitada(true);
		
		mapaAbas.get(abaDestino).setHabilitada(false);	
		
		mbean = BeanUtil.getBean(mapaAbas.get(abaDestino).getClassMBean());
		return mbean.iniciaAba();
	}
	
	@Override
	public String salvar(int abaAtual) throws ArqException {
		return null;
	}

	@Override
	public String finalizar() throws ArqException {
		checkTransacao(TRANSACAO);
		
		erros = new ListaMensagens();
		confirmacao.validate(erros);
		
		if (!erros.isEmpty()){
			addMensagens(erros);
			return null;
		}
		
		String codigo = null;
		try {
			codigo = executor.iniciaMigracao(obj);
		} catch (Exception e) {
			throw new NegocioException(e);
		}
		String link = getCurrentRequest().getLocalName()+getCurrentRequest().getContextPath()+VerificacaoMigracaoDadosProgramaMBean.FORM+"?codigo="+codigo;
		addMensagemInformacao("Processo de migração do programa iniciado. Acesse o link "+link+" e confira o progresso da migração.");
		finalizarConversacao();
		
		return redirect(VerificacaoMigracaoDadosProgramaMBean.FORM)+"&codigo="+codigo;
	}
	
	public void resetDadosGerais(){
		obj.iniciaDadosGerais();
	}
	
	public void resetListas(){
		obj.iniciaListagem();
	}
	
	public boolean isAutorizado(){
		return segurancao.isAutorizado(TRANSACAO);
	}
}