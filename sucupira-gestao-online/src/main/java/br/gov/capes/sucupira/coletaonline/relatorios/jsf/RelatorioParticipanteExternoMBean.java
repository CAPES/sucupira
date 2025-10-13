package br.gov.capes.sucupira.coletaonline.relatorios.jsf;

import java.util.Collection;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TipoParticipacaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorRelatorioParticipanteProducao;

/**
 * MBean responsável pela geração do relatório de Participantes Externos
 * 
 * @author Mário Melo
 *
 */
@Named
@ViewScoped
public class RelatorioParticipanteExternoMBean extends ProgramaIesMBean<Producao>{
	
	private static final String FORM_CONSULTA = "/coleta_online/relProducoesParticipantes/formRelProducoesParticipantes";
	
	@Inject
	private ProducaoDao producaoDao;
	
	/** Responsável pelas validações de regra referente ao relatório de ficha */
	@EJB
	private ProcessadorRelatorioParticipanteProducao geradorRelatorio;
	
	/** Identificador do tipo de participação do participante externo */
	private long idTipoParticipacao;
	
	/** Variável que representa o ano de referência na busca */
	private int ano;
	
	/** Responsável pelo arquivo em envio */ 
	private SucupiraTempFile arquivo;
	
	private Future<SucupiraTempFile> result;
	
	/** Indica se houve algum erro na geração do relatório */
	private boolean erro;
	
	/** Indica se deve ser mostrar o panel de geração de relatório */
	private boolean mostrarGeracaoRelatorio;
			
	@PostConstruct
	private void limparDados() {
		ano = CalendarUtil.getAnoAtual();
		idTipoParticipacao = 0;
		result = null;
		erro = false;
		mostrarGeracaoRelatorio = false;
	}
	
	/**
	 * Ponto de entrada para o relatório de produções do participante externo
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public String entrarRelatorio() throws DAOException, ConfiguracaoAmbienteException{
		iniciarOperacao();
		return  redirect(FORM_CONSULTA);
	}
	
	/**
	 * Verfica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();

		if(result != null){
			lista.addErro("Existe outro relatório sendo gerado, por favor aguarde alguns minutos e tente novamente.");
		}else{
			ValidatorUtil.validateRequired(ano, "Ano", lista);
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Método responsável por gerar o relatório de participante externo
	 * @return
	 * @throws Exception
	 */
	public String gerarRelatorio() throws Exception {
			
		if (validate()){
			
			long qtdProducoes = producaoDao.findTotalProducoesParticipantesExternos(getIesAtual().getId(), getProgramaAtual().getId(), ano, idTipoParticipacao);

			if (qtdProducoes == 0) {

				addMensagemErro(MensagensArquitetura.BUSCA_SEM_RESULTADOS);

			} else {

				arquivo = null;
				erro = false;
				mostrarGeracaoRelatorio = true;

				result = geradorRelatorio.gerar(getIesAtual().getId(), getProgramaAtual().getId(), ano, idTipoParticipacao);

			}
			
		}
			
		return null;
	}
	
	/**
	 * Realiza o download do arquivo gerado pelo relatório
	 * @return
	 * @throws Exception
	 */
	public String realizarDownload() throws Exception{
		realizarDownloadArquivo(arquivo, "pdf", "producoes_participante_externo");
		return null;
	}
	
	public Collection<SelectItem> getAllTiposParticipacaoCombo() throws ConfiguracaoAmbienteException, Exception{	
		return toSelectItens(getDao(TipoParticipacaoDao.class).findProjetadoAllAtivos(), "id", "nome");
	}

	public long getIdTipoParticipacao() {
		return idTipoParticipacao;
	}

	public void setIdTipoParticipacao(long idTipoParticipacao) {
		this.idTipoParticipacao = idTipoParticipacao;
	}

	public int getAno() {
		return ano;
	}

	public void setAno(int ano) {
		this.ano = ano;
	}

	public SucupiraTempFile getArquivo() {
		return arquivo;
	}

	public void setArquivo(SucupiraTempFile arquivo) {
		this.arquivo = arquivo;
	}

	/**
	 * Verifica se o relatório ja está pronto
	 * 
	 * @return
	 * @throws Exception
	 */
	public boolean isRelatorioPronto() throws Exception{
		if(arquivo != null )
			return true;
					
		if(result != null && result.isDone()){
			
			try {
				arquivo =  result.get();
			} catch (CancellationException | InterruptedException | ExecutionException e) {
				erro = true;
				result = null;
				throw new Exception(e);
			}
			
			erro = false;
			result = null;
			return true;
		}else{
			return false;
		}
	}

	public boolean isErro() {
		return erro;
	}

	public void setErro(boolean erro) {
		this.erro = erro;
	}

	public boolean isMostrarGeracaoRelatorio() {
		return mostrarGeracaoRelatorio;
	}

	public void setMostrarGeracaoRelatorio(boolean mostrarGeracaoRelatorio) {
		this.mostrarGeracaoRelatorio = mostrarGeracaoRelatorio;
	}
	
}
