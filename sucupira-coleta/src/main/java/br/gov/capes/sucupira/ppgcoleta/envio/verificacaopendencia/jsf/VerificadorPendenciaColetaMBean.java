package br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.jsf;

import java.util.HashMap;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.enterprise.inject.Any;
import javax.enterprise.inject.Instance;
import javax.inject.Inject;

import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.jsf.ColetaOnlineMBean;
import br.gov.capes.sucupira.coletaonline.jsf.DiscenteDavMBean;
import br.gov.capes.sucupira.coletaonline.jsf.GerenciarReferenciasDiscenteMBean;
import br.gov.capes.sucupira.coletaonline.jsf.ManutencaoTrabalhoConclusaoMBean;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.coletaonline.jsf.TrabalhoConclusaoMBean;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioColetaDados;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor.ExecutorVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ECategoriaVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ParametrosExecutorVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ResultadoVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ResultadoVerificacaoPendenciaObserver;

/**
 * MBean responsável por gerenciar a verificação de pendências do coleta 
 * 
 * @author Jusabe Samuel
 */
public class VerificadorPendenciaColetaMBean extends ProgramaIesMBean<Programa> {

	private final String VERIFICACAO_PENDENCIA = "/ppg_coleta/verificacao_pendencia_envio/verificacaoPendencia";
	
	@Inject 
	@Any
	private Instance<ColetaOnlineMBean<? extends PersistDB>> mbeans;
	
	@EJB
	private ExecutorVerificacaoPendencia executorVerificacaoPendencia;
	
	private ResultadoVerificacaoPendenciaObserver observer;
	
	private long idCalendarioVerificacao;
	
	private Map<String, ColetaOnlineMBean<? extends PersistDB>> mapa;
	
	protected CalendarioColetaDados calendarioAtualColeta;
	
	protected boolean observeSomenteErro;
	
	/**
	 * Responsável por carregar o mapa dos MBens dos casos de uso do coleta.
	 */
	@PostConstruct
	public void postConstruct(){
		reset();
		mapa = new HashMap<String, ColetaOnlineMBean<? extends PersistDB>>();

		for(ColetaOnlineMBean<? extends PersistDB> mbColetaOnline : mbeans) {
			
			
			if(mbColetaOnline.getObj() != null){
				
				if(!(mbColetaOnline instanceof DiscenteDavMBean) && !(mbColetaOnline instanceof GerenciarReferenciasDiscenteMBean)){
					
					if (!(mbColetaOnline instanceof TrabalhoConclusaoMBean)){
					
						mapa.put(mbColetaOnline.getObj().getClass().getName(), mbColetaOnline);
					
					}else if (!mapa.containsKey(mbColetaOnline.getObj().getClass().getName())){
						
						ManutencaoTrabalhoConclusaoMBean trabalhoConclusao = BeanUtil.getBean(ManutencaoTrabalhoConclusaoMBean.class);
						mapa.put(trabalhoConclusao.getObj().getClass().getName(), trabalhoConclusao);
						
					}
					
				}
				
			}
			
			
			if(mbColetaOnline.getObj() != null && !(mbColetaOnline instanceof DiscenteDavMBean)){
				if (!(mbColetaOnline instanceof TrabalhoConclusaoMBean))
					mapa.put(mbColetaOnline.getObj().getClass().getName(), mbColetaOnline);
				else if (!mapa.containsKey(mbColetaOnline.getObj().getClass().getName())){
					ManutencaoTrabalhoConclusaoMBean trabalhoConclusao = BeanUtil.getBean(ManutencaoTrabalhoConclusaoMBean.class);
					mapa.put(trabalhoConclusao.getObj().getClass().getName(), trabalhoConclusao);
				}
			}
		}
	}
	
	/**
	 * Limpa os dados do MBean
	 */
	private void reset(){
		idCalendarioVerificacao = 0;
		observeSomenteErro = false;
		calendarioAtualColeta = new CalendarioColetaDados();
	}
	
	/**
	 * Ponto de entrada para a verificação de pendências
	 * @return
	 */
	public String entrarVerificacao() {
		reset();
		return redirect(VERIFICACAO_PENDENCIA);
	}
	
	/**
	 * Valida a solicitação para verificar o envio do coleta
	 * @return
	 */
	private boolean validateVerificarPendencia(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(idCalendarioVerificacao, "Calendário Referência para a Coleta", lista);
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por iniciar a verificação de pendências de um programa
	 */
	public void verificarPendencia() {

		if(!validateVerificarPendencia())
			return;
		
		calendarioAtualColeta = getGenericDao().findByPrimaryKey(CalendarioColetaDados.class, idCalendarioVerificacao);
		observer = new ResultadoVerificacaoPendenciaObserver(getCurrentRequest().getContextPath(), observeSomenteErro, ECategoriaVerificacaoPendencia.values());

		ParametrosExecutorVerificacaoPendencia parametros = new ParametrosExecutorVerificacaoPendencia(	getProgramaIesAtual(),
																										calendarioAtualColeta,
																										ECategoriaVerificacaoPendencia.values());
		
		parametros.getPrograma().setRede(getDao(ProgramaDao.class).isProgramaEmAssociacao(parametros.getPrograma().getId()));
		parametros.getPrograma().setDataInicioFuncionamento(getDao(ProgramaDao.class).findDataInicioFuncionamento(parametros.getPrograma().getId()));
		
		executorVerificacaoPendencia.start(parametros, observer);
	}
	
	/**
	 * Responsável por iniciar a verificação de pendências de um programa
	 * @throws DAOException 
	 */
	public void verificarPendencia(ECategoriaVerificacaoPendencia categoria) {
		if(!validateVerificarPendencia())
			return;
		
		observer.createNewResultadoVerificacaoPendencia(categoria);
		observer.setExecutouVerificacaoParcial(true);
		
		ParametrosExecutorVerificacaoPendencia parametros = new ParametrosExecutorVerificacaoPendencia(	getProgramaIesAtual(), 
																										calendarioAtualColeta, 
																										new ECategoriaVerificacaoPendencia[]{categoria});
		
		executorVerificacaoPendencia.start(parametros, observer);
	}
	
	/**
	 * Retorna os logs por categoria
	 * @param categoria
	 * @return
	 */
	public String getLog(ECategoriaVerificacaoPendencia categoria){
		ResultadoVerificacaoPendencia resultado = observer.getResultadoVerificacao(categoria);
		if(resultado != null){
			if(resultado.getLogger() != null){
				return StringUtil.join(resultado.getLogger().getLogs(), null);
			}
		}
		return "";
	}
	
	/**
	 * Responsável por selecionar alguma pendencia para corrigir seus dados
	 * 
	 * @return
	 * @throws Exception
	 */
	public String selecionar() throws Exception{
		String idObj = getParameter("form:idObj");
		String classObj = getParameter("form:classObj");
		return redirect(mapa.get(classObj).preAlterarColeta(Long.parseLong(idObj)));
	}
	
	/**
	 * Corresponde ao texto de informação para o coordenador na tela de pendênncias
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String getTextoDescritivo() throws DAOException{
		
		if(ValidatorUtil.isNotEmpty(calendarioAtualColeta)){
			return "Caro(a) Coordenador(a),<br/><br/>" + 
				"<p>As informações listadas abaixo refletem as inconsistências presentes nos dados informados de seu " +
				"programa de pós-graduação. Por favor, atente para as respectivas informações apresentadas e realize " +
				"os devidos ajustes para que seja possível realizar o envio da coleta de dados do ano de " + 
				calendarioAtualColeta.getAnoBase() + ".</p>";
		}
		
		return "";
	}

	/**
	 * Retorna o texto descritivo do processamento
	 * @return
	 * @throws DAOException
	 */
	public String getTextoProcessamento() throws DAOException{
		
		if(ValidatorUtil.isNotEmpty(observer)){
			if(observer.isProcessamentoFinalizado()){
				if(observer.isOcorreuErro()){
					return "<b>Ocorreu um ou mais erros durante a verificação de pendências.</b>";
				}else{
					return "<b>Verificação dos dados do programa concluída com sucesso.<br/>Foram detectados os seguintes erros/pendências que devem ser ajustados antes do envio dos dados do Programa.</b>";
				}
			}else{
				return "<b>Verificando os dados do programa...</b>";
			}
		}
		
		return "";
	}
	
	public ResultadoVerificacaoPendenciaObserver getObserver() {
		return observer;
	}

	public void setObserver(ResultadoVerificacaoPendenciaObserver observer) {
		this.observer = observer;
	}

	public long getIdCalendarioVerificacao() {
		return idCalendarioVerificacao;
	}

	public void setIdCalendarioVerificacao(long idCalendarioVerificacao) {
		this.idCalendarioVerificacao = idCalendarioVerificacao;
	}

	public ECategoriaVerificacaoPendencia[] getListaCategoriaVerificacao() {
		return ECategoriaVerificacaoPendencia.values();
	}

	public CalendarioColetaDados getCalendarioAtualColeta() {
		return calendarioAtualColeta;
	}

    public Integer getAnoBaseCalendario() {
        if(ValidatorUtil.isNotEmpty(calendarioAtualColeta)) {
            return calendarioAtualColeta.getAnoBase();
        }
        return getAnoAtual();
    }

	public void setCalendarioAtualColeta(CalendarioColetaDados calendarioAtualColeta) {
		this.calendarioAtualColeta = calendarioAtualColeta;
	}

	public boolean isObserveSomenteErro() {
		return observeSomenteErro;
	}

	public void setObserveSomenteErro(boolean observeSomenteErro) {
		this.observeSomenteErro = observeSomenteErro;
	}

}
