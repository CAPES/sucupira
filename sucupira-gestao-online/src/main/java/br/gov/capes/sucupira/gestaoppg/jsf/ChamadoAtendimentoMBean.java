package br.gov.capes.sucupira.gestaoppg.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dao.ChamadoAtendimentoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ChamadoAtendimento;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusChamado;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoChamado;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorChamadoAtendimento;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * MBean responsável por controlar o fluxo do cadastro de um Chamado de Atendimento
 * 
 * @author Jusabe Samuel
 *
 */

@Named("chamadoAtendimentoMBean")
@SessionScoped
public class ChamadoAtendimentoMBean extends SucupiraMBean<ChamadoAtendimento> {

	/** XHTMLs do chamado de atendimento. */
	private static final String CADASTRO = "/gestaoppg/chamadoAtendimento/formChamadoAtendimento";
	private final static String LISTAGEM = "/gestaoppg/chamadoAtendimento/listaChamadoAtendimento";
	
	/** Lista dos chamados que o usuário realizou */
	private List<ChamadoAtendimento> chamados;
	
	private List<SelectItem> comboTipo;
	
	/** Variáveis usadas nos filtros da listagem (dentro do xhtml) */
	private boolean checkAssunto, checkTipo, checkPeriodo, checkSituacao;
	private String assunto;
	private Date dataInicial, dataFinal;
	private int idSituacao;
	private long idTipo;
	
	/** Variáveis usadas nos filtros da listagem (vai para o DAO)*/
	private String assuntoFitro;
	private Date dataInicialFitro, dataFinalFitro;
	private int idSituacaoFitro;
	private long idTipoFitro;
	
	/** Processador do chamado de atendimento */
	@EJB
	private ProcessadorChamadoAtendimento processador;
	
	/** Arquivo anexado no chamado */
	private Arquivo arquivo;
	private UploadedFile anexo;
	
	/**
	 * Inicialização das variáveis 
	 */
	public void init(){
		arquivo = null;
		anexo = null;
		obj = new ChamadoAtendimento();
		obj.setTipo(new TipoChamado());
	}
	
	/**
	 * Inicialização das variáveis dos filtros da listagem.
	 */
	private void reset() {
		checkAssunto = false;
		checkTipo = false; 
		checkPeriodo = false; 
		checkSituacao = false;
		
		assunto = "";
		dataInicial = null;
		dataFinal = null;
		idSituacao = 0;
		idTipo = 0;
		
		comboTipo = new ArrayList<SelectItem>();
		chamados = new ArrayList<ChamadoAtendimento>();
	}
	
	/**
	 * Inicio do caso de uso de cadastrar.
	 * @return
	 * @throws Exception 
	 * @throws DAOException 
	 */
	public String preCadastrar() throws DAOException, Exception{
		init();
		iniciarOperacao();
		gerarCabecalho();
		comboTipo = toSelectItens(getGenericDao().findAll(TipoChamado.class), "id", "nome");
		
		return CADASTRO;
	}
	
	/**
	 * Cadastra um chamado.
	 * @return
	 * @throws DAOException
	 * @throws IOException 
	 * @throws SQLException 
	 */
	public String cadastrar() throws ArqException, IOException, SQLException{
		obj.setAssunto(obj.getAssunto().trim());
		
		if(!validate())
			return null;
		
		try {
			if(!isAlterar()){
				processador.cadastrar(obj, getUsuarioLogado());
				addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Chamado");
				finalizarOperacao();
			}else{
				processador.alterar(obj, getUsuarioLogado());
				addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Chamado");
				finalizarOperacao();
				
				return consultar();
			}
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return "";
		}
		
		return consultar();
	}
	
	/**
	 * Valida os campos do cadastro
	 * 
	 * @return
	 */
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getAssunto(), "Assunto", lista);
		ValidatorUtil.validateRequired(obj.getMensagem(), "Mensagem", lista);
		ValidatorUtil.validateRequired(obj.getTipo(), "Tipo de Chamado", lista);
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		return false;
	}
	
	/**
	 * Responsável pela listagem inical dos chamados
	 * 
	 * @return
	 * @throws Exception 
	 * @throws DAOException 
	 */
	public String preListar() throws DAOException, Exception{
		reset();
		
		comboTipo = toSelectItens(getGenericDao().findAll(TipoChamado.class), "id", "nome");
		
		return redirect(consultar());
	}

	/**
	 * Método usado para consultar e preencher a lista dos chamados
	 * 
	 * @return
	 */
	private String consultar() {
		assuntoFitro = null;
		dataInicialFitro = null;
		dataFinalFitro = null;
		idSituacaoFitro = 0;
		idTipoFitro = 0;
		
		if(!validateConsulta())
			return "";
		
		if(checkAssunto)
			assuntoFitro = assunto;
		if(checkPeriodo){
			dataInicialFitro = dataInicial;
			dataFinalFitro = dataFinal;
		}
		if(checkSituacao)
			idSituacaoFitro = idSituacao;
		if(checkTipo)
			idTipoFitro = idTipo;
		
		carregarDadosListagem();
		
		if(chamados.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return LISTAGEM;
	}
	
	/**
	 * Responsável por anexar um arquivo
	 * 
	 * @throws IOException
	 */
	public String anexar() throws Exception{
		if(anexo == null){
			addMensagemErro("É necessário informar um arquivo para anexar.");
			return null;
		}
		
		if(anexo.getSize() > 5242880) {
			addMensagemErro("O arquivo que está tentando anexar ultrapassa o limite de 5 MegaBytes.");
			return null;
		}
		
		obj.setArquivo(new Arquivo(anexo));

		return CADASTRO;
	}
	
	/**
	 * Remove o anexo
	 * 
	 * @return
	 */
	public String removerAnexo(){
		obj.setArquivo(null);
		return CADASTRO;
	}
	
	/**
	 * Responsável por carregar os dados da listagem
	 * 
	 */
	@Override
	public void carregarDadosListagem(){
		chamados = getDao(ChamadoAtendimentoDao.class).
				consultaGeral(getUsuarioLogado().getPessoaFisica().getId(), null, assuntoFitro, idTipoFitro, dataInicialFitro, dataFinalFitro, idSituacaoFitro, null);
	}
	
	/**
	 * Valida os os filtros da consulta
	 * 
	 * @return
	 */
	private boolean validateConsulta() {
		ListaMensagens lista = new ListaMensagens();
		
		if(checkAssunto)
			ValidatorUtil.validateRequiredFiltroBusca(assunto, "Assunto", lista);
		if(checkTipo)
			ValidatorUtil.validateRequiredFiltroBusca(idTipo, "Tipo de Chamado", lista);
		if(checkPeriodo){
			if(dataInicial == null || dataFinal == null)
				lista.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Período do Envio");
			else{
				ValidatorUtil.validaOrdemTemporalDatas(dataInicial, dataFinal, true, "Período do Envio", lista);
			}
		}
		if(checkSituacao)
			ValidatorUtil.validateRequiredFiltroBusca(idSituacao, "Situação", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Chamado antes da alteração do chamado. Carrega os dados do chamado
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public String preAlterarChamado() throws ConfiguracaoAmbienteException, Exception{
		long idChamadoAtendimento = getParameterLong("idChamadoAtendimento");
		
		obj = getGenericDao().findByPrimaryKey(ChamadoAtendimento.class, idChamadoAtendimento);
		
		if(obj.getSituacaoAtual().getIdDocumento() != null && obj.getSituacaoAtual().getIdDocumento() > 0)
			obj.setArquivo(getMBean(ArquivoMBean.class).getArquivo(obj.getSituacaoAtual().getIdDocumento()));
		else
			obj.setArquivo(null);
		
		/** Localização do final do cabeçalho da descrição */
		int tamanhoCabecalho = obj.getSituacaoAtual().getDescricao().lastIndexOf("--------\r\n");
		
		obj.setCabecalho(obj.getSituacaoAtual().getDescricao().substring(0, tamanhoCabecalho + 10));
		obj.setMensagem(obj.getSituacaoAtual().getDescricao().substring(tamanhoCabecalho + 10));
		
		return CADASTRO;
	}
	
	/**
	 * Chamado para visualização do chamado de atendimento
	 * 
	 * @throws Exception 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public void visualizar() throws ConfiguracaoAmbienteException, Exception{
		long idChamadoAtendimento = getParameterLong("idChamadoAtendimento");
		Boolean fromResponder = getParameterBoolean("fromResponder");
		
		obj = getGenericDao().findByPrimaryKey(ChamadoAtendimento.class, idChamadoAtendimento);
		obj.setPrimeiraSituacao(getDao(ChamadoAtendimentoDao.class).findPrimeiraSituacao(obj.getId()));
		
		if(obj.getPrimeiraSituacao().getIdDocumento() != null && obj.getPrimeiraSituacao().getIdDocumento() > 0)
			obj.setArquivo(getMBean(ArquivoMBean.class).getArquivo(obj.getPrimeiraSituacao().getIdDocumento()));
		else
			obj.setArquivo(null);
		
		obj.getPrimeiraSituacao().setDescricao(obj.getPrimeiraSituacao().getDescricao().replace("\r\n", "<br/>"));
		
		if(fromResponder != null && fromResponder){
			if(obj.isAvisarLeitura() && obj.getDataLeitura() == null && obj.getSituacaoAtual().getSituacao() != StatusChamado.FINALIZADO){
				obj.setDataLeitura(new Date());
				processador.avisarLeitura(obj);
			}
		}
	}
	
	/**
	 * Remove o chamado de atendimento
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String removerChamado() throws DAOException{
		long idChamadoAtendimento = getParameterLong("idChamadoAtendimento");
		
		obj = getGenericDao().findByPrimaryKey(ChamadoAtendimento.class, idChamadoAtendimento);
		processador.cancelarChamado(obj, getUsuarioLogado().getPessoaFisica());
		addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Chamado");
		
		return consultar();
	}
	
	/**
	 * Retorna o combo com as situações possíveis
	 * 
	 * @return
	 */
	public List<SelectItem> getComboSituacao(){
		List<SelectItem> lista = new ArrayList<SelectItem>();
		SelectItem item = new SelectItem(StatusChamado.ABERTO, StatusChamado.getDescricao(StatusChamado.ABERTO));
		SelectItem item3 = new SelectItem(StatusChamado.FINALIZADO, StatusChamado.getDescricao(StatusChamado.FINALIZADO));
		lista.add(item);
		lista.add(item3);
		return lista;
	}
	
	/**
	 * Retorno da descrição da situação
	 * 
	 * @return
	 */
	public String getDescricaoSituacao(int idSituacao){
		return StatusChamado.getDescricao(idSituacao);
	}
	
	public String getTamanhoArquivo(){
		if(obj.getArquivo() != null){
			DecimalFormat df = new DecimalFormat("#.###");
			double tam = (obj.getArquivo().getTamanho()  / 1024.0)/1024.0;
			
			return df.format(tam);
		}
		return "";
	}
	
	/**
	 * Adicona à descrição as informações do usuário que realizou a solicitação
	 * 
	 */
	private void gerarCabecalho(){
		String cabecalho = "";
		if (getUsuarioLogado().isUsuarioInGrupo(Grupo.COORDENADOR_PROGRAMA) && (getUsuarioLogado().coordenador()
				&& ValidatorUtil.isNotEmpty(getUsuarioLogado().getCoordenador())))
			cabecalho = "Coordenador(a): <b>" + getUsuarioLogado().getCoordenador().getPessoa().getNmPessoa() + "</b>\r\n" +
				"Instituição de Ensino: <b>" + getUsuarioLogado().getCoordenador().getPessoaIes().getNmPessoa() + "</b>\r\n" +
				"Programa: <b>" + getUsuarioLogado().getPrograma().getDescricao() + "</b>\r\n";
		
		if (getUsuarioLogado().isUsuarioInGrupo(Grupo.PRO_REITOR) && (getUsuarioLogado().proReitor() 
				&& ValidatorUtil.isNotEmpty(getUsuarioLogado().getProReitor())))
			cabecalho = "Pró-reitor: <b>" + getUsuarioLogado().getPessoaFisica().getNmPessoa() + "</b>\r\n" +
				"Instituição de Ensino: <b>" + getUsuarioLogado().getIes().getNmPessoa() + "</b>\r\n";

		if (getUsuarioLogado().isUsuarioInGrupo(Grupo.COORDENADOR_AREA_AVALIACAO) || getUsuarioLogado().isUsuarioInGrupo(Grupo.COORDENADOR_AREA_AVALIACAO_LEGADO))
			cabecalho = "Coordenador(a) de Área: <b>" + getUsuarioLogado().getPessoaFisica().getNmPessoa() + "</b>\r\n" +
				"Área de avaliação: <b>" + getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getCodigoNome() + "</b>\r\n";

		if (getUsuarioLogado().isUsuarioInGrupo(Grupo.getGestoresDAV()))
			cabecalho += "Gestor DAV: <b>" + getUsuarioLogado().getPessoaFisica().getNmPessoa() + "</b>\r\n";
		
		if (getUsuarioLogado().isUsuarioInGrupo(Grupo.getTecnicosDAV()))
			cabecalho += "Técnico DAV: <b>" + getUsuarioLogado().getPessoaFisica().getNmPessoa() + "</b>\r\n";
		
		if(getUsuarioLogado().isUsuarioInGrupo(Grupo.DIRETOR_AVALIACAO))
			cabecalho += "Diretor de Avaliação: <b>" + getUsuarioLogado().getPessoaFisica().getNmPessoa() + "</b>\r\n";
		
		obj.setCabecalho(cabecalho + getLinhaSeparacao());
	}
	
	/**
	 * Metodo utilizado para a criação de uma linha de separação 
	 * entre o cabeçalho do chamado e a mensagem de descrição
	 * 
	 * @return
	 */
	private String getLinhaSeparacao(){
		String linha = "";
		for(int x = 0; x < 165; x++)
			linha += "-";
		return linha + "\r\n";
	}
	
	/**
	 * Retorna a quantidade de caracteres disponivel para o campo Mensagem
	 */
	public int getQtdCaracteresMensagem(){
		return 4000 - obj.getCabecalho().length();
	}
	
	public List<SelectItem> getComboTipo(){
		return comboTipo;
	}

	public List<ChamadoAtendimento> getChamados() {
		return chamados;
	}

	public void setChamados(List<ChamadoAtendimento> chamados) {
		this.chamados = chamados;
	}

	public boolean isCheckAssunto() {
		return checkAssunto;
	}

	public void setCheckAssunto(boolean checkAssunto) {
		this.checkAssunto = checkAssunto;
	}

	public boolean isCheckTipo() {
		return checkTipo;
	}

	public void setCheckTipo(boolean checkTipo) {
		this.checkTipo = checkTipo;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public boolean isCheckSituacao() {
		return checkSituacao;
	}

	public void setCheckSituacao(boolean checkSituacao) {
		this.checkSituacao = checkSituacao;
	}

	public String getAssunto() {
		return assunto;
	}

	public void setAssunto(String assunto) {
		this.assunto = assunto;
	}

	public Date getDataInicial() {
		return dataInicial;
	}

	public void setDataInicial(Date dataInicial) {
		this.dataInicial = dataInicial;
	}

	public Date getDataFinal() {
		return dataFinal;
	}

	public void setDataFinal(Date dataFinal) {
		this.dataFinal = dataFinal;
	}

	public int getIdSituacao() {
		return idSituacao;
	}

	public void setIdSituacao(int idSituacao) {
		this.idSituacao = idSituacao;
	}

	public long getIdTipo() {
		return idTipo;
	}

	public void setIdTipo(long idTipo) {
		this.idTipo = idTipo;
	}

	public UploadedFile getAnexo() {
		return anexo;
	}

	public void setAnexo(UploadedFile anexo) {
		this.anexo = anexo;
	}

	public Arquivo getArquivo() {
		return arquivo;
	}

	public void setArquivo(Arquivo arquivo) {
		this.arquivo = arquivo;
	}

}
