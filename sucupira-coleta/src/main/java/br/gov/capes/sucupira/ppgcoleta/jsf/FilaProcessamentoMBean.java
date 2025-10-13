package br.gov.capes.sucupira.ppgcoleta.jsf;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.arq.util.XlsUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.ppgcoleta.dao.FilaProcessamentoDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.FilaProcessamento;

/**
 * MBean responsável por executar operações relacionadas a fila e processamento do envio do coleta
 * 
 * @author Jusabe Samuel
 *
 */
@Named
@ViewScoped
public class FilaProcessamentoMBean extends ProgramaIesMBean<FilaProcessamento>{

	private final static String TRANSACAO = "coletaOnline_consultarFilaProcessamentoColeta";
	
	public final static String LISTAGEM = "/coleta_online/envioColeta/filaProcessamento/listaFilaProcessamento";
	
	/** Variáveis usadas nos filtros */
	private boolean checkInstituicao, checkPrograma, checkSituacao, checkNumeroAno , checkSomenteUltimaVersao , ischeckSomenteUltimaVersao;
	
	/** Indica a situação do processamento e o período */
	private int situacao, ano;
	
	/** Indica o calendário do evento */
	private long calendario;
	
	/** Indica o número do processamento */
	private long numero;
	
	/** Representa uma Instituição de Ensino */
	private InstituicaoEnsino instituicaoEnsino;
	
	/** Representa um programa de pós graduação */
	private Programa programa;
		
	/** Lista de programas associado a IES selecionada para a realização das consultas */
	private List<SelectItem> programas;
	
	/** Variáveis passadas para a consulta da fila */
	private long idInstituicaoConsulta, idProgramaConsulta, numeroConsulta , idClientelaConsulta ;
	private int anoConsulta, situacaoConsulta;
	
	/** Lista de filas de processamento */
	private List<FilaProcessamento> listaFila;
	
	
	private List<SelectItem> listClientela;
	
	private long idClientela;
	
	private boolean exibirTipoRelatorio;
	
	private String formatoRelatorio;
	
	private String tipoExibicaoRelatorio;
	
	private String listIDClientela = "";
	/**
	 * Inicializa as variáveis para o caso de uso
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 */
	@PostConstruct
	private void init() {
		
		checkInstituicao = false;
		checkPrograma = false;
		checkSituacao = false;
		checkNumeroAno = false;
		
		
		exibirTipoRelatorio = true;
		tipoExibicaoRelatorio = "html";
		
		instituicaoEnsino = new InstituicaoEnsino();
		programa = new Programa();
		programas = new ArrayList<SelectItem>();
		
		
		numero = 0;
		situacao = 0;
		calendario = 0;
		ano = CalendarUtil.getAnoAtual();
		
	}
	
	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

	/**
	 * Ponto de entrada para o caso de uso da fila de processamento
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String entrarFilaProcessamento() throws DAOException{
		checkTransacao(TRANSACAO);
		return redirect(LISTAGEM);
	}
	
	/**
	 * Valida os filtros da consulta
	 * 
	 * @return
	 */
	public boolean validateConsulta(){
		ListaMensagens lista = new ListaMensagens();
		
		if(checkNumeroAno){
			ValidatorUtil.validateRequired(numero, "Número", lista);
			ValidatorUtil.validateRequired(ano, "Ano", lista);
		}
		if(checkInstituicao)
			ValidatorUtil.validateRequired(instituicaoEnsino, "Instituição de Ensino", lista);
		if(checkPrograma)
			ValidatorUtil.validateRequired(programa, "Programa", lista);
		if(checkSituacao)
			ValidatorUtil.validateRequired(situacao, "Situação", lista);
		
		ValidatorUtil.validateRequired(calendario, "Calendário Evento", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Consulta a fila de processamento baseado nos filtros
	 * 
	 * @return
	 * @throws DAOException
	 * @throws IOException 
	 * @throws FileNotFoundException 
	 */
	public String consultar() throws DAOException, FileNotFoundException, IOException{
		checkTransacao(TRANSACAO);

		if(!validateConsulta())
			return null;
		
		setVariaveisParaConsulta();
		
		if(tipoExibicaoRelatorio.equalsIgnoreCase("XLS")) {
			
			return gerarXLSConsulta();
		}else {
		
		carregarDadosListagem();
		}
		

		if(listaFila.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		}
		
		return null;
	}

	/**
	 * Seta as variáveis que serão usadas na consulta
	 */
	private void setVariaveisParaConsulta() {
		idInstituicaoConsulta = 0;
		idProgramaConsulta = 0;
		situacaoConsulta = 0;
		anoConsulta = 0;
		numeroConsulta = 0;
		ischeckSomenteUltimaVersao = false;
		
		idClientelaConsulta = 0;
		
		if(checkNumeroAno){
			anoConsulta = ano;
			numeroConsulta = numero;
		}
		if(checkInstituicao && !checkPrograma){
			idInstituicaoConsulta = instituicaoEnsino.getId();
		}
		if(checkPrograma){
			idProgramaConsulta = programa.getId();
		}
		if(checkSituacao){
			situacaoConsulta = situacao;
		}
		
		if(idClientela > 0) {
			idClientelaConsulta = idClientela;
		}
		
		if(idClientela ==  -1 ) {
			idClientelaConsulta = idClientela;
			getComboClientela(calendario);
			preencherListaTodosIDClientela(listClientela);
		}
		
		
		
		if(checkSomenteUltimaVersao) {
			ischeckSomenteUltimaVersao = checkSomenteUltimaVersao;
		}
				
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
	}
	
	void preencherListaTodosIDClientela(List<SelectItem> lista){
		
		String idTotalClientela="";
		
		for (SelectItem selectItem : lista) {
			idTotalClientela +=" "+selectItem.getValue()+" ,";
		}
		listIDClientela = idTotalClientela.substring(0, idTotalClientela.length()-1);
		
		
	}
	
	@Override
	public void carregarDadosListagem() throws DAOException{
		listaFila = getDao(FilaProcessamentoDao.class).findGeral(	idInstituicaoConsulta, 
																	idProgramaConsulta, 
																	situacaoConsulta, 
																	calendario,
																	anoConsulta, 
																	numeroConsulta, 
																	idClientelaConsulta,
																	ischeckSomenteUltimaVersao,
																	getPaginacao());
	}
	
	/**
	 * Responsável por atualizar os programas para o processamento
	 * 
	 * @param a
	 * @throws Exception
	 */
	public void atualizarProgramas(AjaxBehaviorEvent a) throws Exception{
		checkInstituicao = true;
		
		if(instituicaoEnsino != null && instituicaoEnsino.getId() != 0)
			programas = toSelectItens(getDao(ProgramaDao.class).findByIES(instituicaoEnsino.getId(), null, false), "id", "descricao");
		else
			programas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
	}
	
	public void limparDadosPrograma(){
		programa = new Programa();
	}
	
	/**
	 * Retorna o combo das situações da fila de processamento
	 * 
	 * @return
	 */
	public List<SelectItem> getComboSituacao(){
		List<SelectItem> combo = new ArrayList<SelectItem>();
		
		combo.add(new SelectItem(FilaProcessamento.NAO_PROCESSADO, FilaProcessamento.getDsSituacao(FilaProcessamento.NAO_PROCESSADO)));
		combo.add(new SelectItem(FilaProcessamento.EM_PROCESSAMENTO, FilaProcessamento.getDsSituacao(FilaProcessamento.EM_PROCESSAMENTO)));
		combo.add(new SelectItem(FilaProcessamento.PROCESSAMENTO_CONCLUIDO, FilaProcessamento.getDsSituacao(FilaProcessamento.PROCESSAMENTO_CONCLUIDO)));
		combo.add(new SelectItem(FilaProcessamento.ERRO_PROCESSAMENTO, FilaProcessamento.getDsSituacao(FilaProcessamento.ERRO_PROCESSAMENTO)));
		
		return combo;
	}
	
	public void getComboClientela(long idCalendarioEvento){
		
		listClientela =  toSelectItens(getDao(FilaProcessamentoDao.class).listFiltroClientela(idCalendarioEvento),"id", "denominacao");
		
	}
	public void valueChangeMethod(ValueChangeEvent e){
        String i = e.getNewValue().toString();
        
		getComboClientela(Integer.parseInt(i));
        
        
    }
	
	public String gerarXLSConsulta() throws FileNotFoundException, IOException{
		
		listaFila = getDao(FilaProcessamentoDao.class).findGeralToXls(idInstituicaoConsulta, 
				idProgramaConsulta, 
				situacaoConsulta, 
				calendario,
				anoConsulta, 
				numeroConsulta, 
				idClientelaConsulta,
				ischeckSomenteUltimaVersao);
		
		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[] {"Número/Ano", "Calendário", "Clientela", "Instituição de Ensino", "Sigla da IES", "Código do PPG", "Nome do PPG", 
								"Situação do processamento", "Data do processamento", "Hora do processamento"});
		
		for(FilaProcessamento fila : listaFila){
			int i = 0;
			
			String[] linhaXLS = new String[10];
			
			linhaXLS[i++] = fila.getNumeroAno();
			linhaXLS[i++] = fila.getClientelaPrograma().getCalendario().getDenominacao();
			linhaXLS[i++] = fila.getClientelaPrograma().getClientela().getDenominacao();
			linhaXLS[i++] = fila.getPrograma().getIesPrincipal().getNmPessoa();
			linhaXLS[i++] = fila.getPrograma().getIesPrincipal().getSgInstituicaoEnsino();
			linhaXLS[i++] = fila.getPrograma().getCodigo();
			linhaXLS[i++] = fila.getPrograma().getNome();
			linhaXLS[i++] = fila.getDsSituacao();
			linhaXLS[i++] = StringUtil.formataData(fila.getDhUltimaAlteracao());
			linhaXLS[i++] = StringUtil.formataHora(fila.getDhUltimaAlteracao());
			
			linhas.add(linhaXLS);
		}
		SucupiraTempFile temFile = XlsUtil.gerarXLSFile(linhas);
		realizarDownloadArquivo(temFile, "xlsx", "relatório_fila_processamento");
		
		return null;
	}
	
	public boolean isCheckInstituicao() {
		return checkInstituicao;
	}

	public void setCheckInstituicao(boolean checkInstituicao) {
		this.checkInstituicao = checkInstituicao;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public boolean isCheckSituacao() {
		return checkSituacao;
	}

	public void setCheckSituacao(boolean checkSituacao) {
		this.checkSituacao = checkSituacao;
	}

	public boolean isCheckNumeroAno() {
		return checkNumeroAno;
	}

	public void setCheckNumeroAno(boolean checkNumeroAno) {
		this.checkNumeroAno = checkNumeroAno;
	}

	public int getSituacao() {
		return situacao;
	}

	public void setSituacao(int situacao) {
		this.situacao = situacao;
	}

	public long getNumero() {
		return numero;
	}

	public void setNumero(long numero) {
		this.numero = numero;
	}

	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public List<FilaProcessamento> getListaFila() {
		return listaFila;
	}

	public void setListaFila(List<FilaProcessamento> listaFila) {
		this.listaFila = listaFila;
	}

	public int getAno() {
		return ano;
	}

	public void setAno(int ano) {
		this.ano = ano;
	}

	public List<SelectItem> getProgramas() {
		return programas;
	}

	public void setProgramas(List<SelectItem> programas) {
		this.programas = programas;
	}

	public long getCalendario() {
		return calendario;
	}

	public void setCalendario(long calendario) {
		this.calendario = calendario;
	}

	public long getIdClientela() {
		return idClientela;
	}

	public void setIdClientela(long idClientela) {
		this.idClientela = idClientela;
	}

	public List<SelectItem> getListClientela() {
		return listClientela;
	}

	public void setListClientela(List<SelectItem> listClientela) {
		this.listClientela = listClientela;
	}

	public boolean isCheckSomenteUltimaVersao() {
		return checkSomenteUltimaVersao;
	}

	public void setCheckSomenteUltimaVersao(boolean checkSomenteUltimaVersao) {
		this.checkSomenteUltimaVersao = checkSomenteUltimaVersao;
	}

	public String getFormatoRelatorio() {
		return formatoRelatorio;
	}

	public void setFormatoRelatorio(String formatoRelatorio) {
		this.formatoRelatorio = formatoRelatorio;
	}
	
	
	public boolean isExibirTipoRelatorio() {
		return exibirTipoRelatorio;
	}
}
