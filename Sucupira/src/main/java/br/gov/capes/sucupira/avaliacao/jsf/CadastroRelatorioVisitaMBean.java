package br.gov.capes.sucupira.avaliacao.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.avaliacao.dao.DiligenciaPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.SubDiligenciaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.Diligencia;
import br.gov.capes.sucupira.avaliacao.dominio.DiligenciaDocumento;
import br.gov.capes.sucupira.avaliacao.dominio.DiligenciaProposta;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.SubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorDiligenciaDocumento;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorDiligenciaVisita;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocumento;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

/**
 * Bean responsável por centralizar as ações referentes ao Cadastro de Relatório de Visita
 * 
 * @author Taeko Elias
 *
 */
@Named
@SessionScoped
public class CadastroRelatorioVisitaMBean extends AbstractDiligenciaMBean implements ConsultadorDiligencia{

	private static final String FORM = "/avaliacao/diligencia/formCadastroRelatorioVisita";
	
	private static final String FORM_ANALISE = "/avaliacao/diligencia/formAnaliseRelatorioVisita";
	
	private static final String LISTA = "/avaliacao/diligencia/consultaCadastroRelatorioVisita";
	
	private static final String TRANSACAO = "cursosNovos_RelatorioVisita_cadastrar";
	
	private static final String TRANSACAO_ANALISE = "cursosNovos_relatorioVisita_analisar";
	
	/** Responsável pelas operações de regra de negócio de documento */
	@EJB
	private ProcessadorDiligenciaDocumento processadorDocumento;
	
	/** Responsável pelas operações de regra */
	@EJB
	private ProcessadorDiligenciaVisita processadorDiligenciaVisita;
	
	/** Realiza as validações de dados de CPF e Senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/** Responsável pelas consultas de diligência */
	@Inject
	private ConsultadorDiligenciaMBean consultador;
	
	/** Responsável pelas operações de arquivo */
	@Inject
	private ArquivoMBean arquivos;
	
	/** Indica o número de relatório */
	private long numero;
	
	/** Indica o ano do cadastro */
	private long ano;
	
	/** Indica a Instituição de ensino */
	private InstituicaoEnsino ies;
	
	/** Indica o tipo de Subdiligência */
	private TipoSubDiligencia tipo;
	
	/** Indica o status da Diligência */
	private long statusDiligencia;
	
	/** Indica a data inicial do Relatótio */
	private Date dataInicial;
	
	/** Indica a data final do Relatório */
	private Date dataFinal;
	
	/** Indica se a consulta é por ano */
	private boolean checkNumeroAno;
	
	/** Indica se a consulta é por Instituição de Ensino */
	private boolean checkIes;
	
	/** Indica se a consulta é por tipo */
	private boolean checkTipo;
	
	/** Indica se a consulta é por status */
	private boolean checkStatus;
	
	/** Indica se a consulta é por período */
	private boolean checkPeriodo;
	
	private boolean bloquearTipo;
	
	/** Indica um map de Diligências */
	private Map<InstituicaoEnsino, List<AbstractDiligencia>> mapaDiligencias;
	
	/** Indica a listagem de Instituições de Ensino */
	private List<InstituicaoEnsino> listaInstituicao;
	
	/** Indica as situações */
	private List<Long> situacoes;
	
	/** Indica o tipo de sub diligência */
	private long tipoSubDiligencia;
	
	/** Indica a sub diligência */
	private SubDiligencia subDiligencia;
	
	/** Indica a relatório de visita */
	private UploadedFile relatorioVisita;
	
	/** Indica o documento para anexo */
	private Arquivo documento;

	private boolean anexarNovoRelatorio;
	
	/** Indica o anexo de um documento */
	private UploadedFile anexoDocumento;
	
	/** Indica uma lista de documentos */
	private List<Arquivo> documentos;
	
	/**
	 * Construtor padrão
	 */
	public CadastroRelatorioVisitaMBean() {
		reset();
	}
	
	/** 
	 * Responsável pela a inicialização dos objetos
	 */
	public void reset(){
		
		numero = 0;
		ano = 0;
		ies = new InstituicaoEnsino();
		tipo = new TipoSubDiligencia();
		statusDiligencia = 0;
		dataInicial = null;
		dataFinal = null;
		tipoSubDiligencia = 0;
		
		checkNumeroAno = false;
		checkIes = false;
		checkTipo = false;
		checkStatus = false;
		checkPeriodo = false;
		
		bloquearTipo = false;
		
		subDiligencia = new SubDiligencia();
		
		mapaDiligencias = new HashMap<InstituicaoEnsino, List<AbstractDiligencia>>();
		listaInstituicao = new ArrayList<InstituicaoEnsino>();
		situacoes = new ArrayList<Long>();
		
		anexarNovoRelatorio = false;
		
		documento = null;
		relatorioVisita = null;
		documentos = new ArrayList<Arquivo>();
	}
	
	/**
	 * Método responsável por selecionar uma Diligência
	 * 
	 * @param abstractDiligencia
	 * @return
	 * @throws Exception
	 */
	public String selecionarDiligencia(AbstractDiligencia abstractDiligencia)
			throws Exception {
		checkTransacao(TRANSACAO);
		obj = abstractDiligencia;
		recuperarInformacoes();
		
		if(obj.getSubDiligencias() != null && !obj.getSubDiligencias().isEmpty()){
			
			for (SubDiligencia sub : obj.getSubDiligencias()){
				
				if (sub.getTipoSubDiligencia().isSubDiligenciaVisita()){
					subDiligencia = sub;
					if (subDiligencia.getDocumentos() != null && !subDiligencia.getDocumentos().isEmpty()){
						for (DiligenciaDocumento dilDoc : subDiligencia.getDocumentos()){
							if (dilDoc.isRelatorioVisita())
								documento = arquivos.getArquivo(dilDoc.getIdDocumento());
							else
								documentos.add(arquivos.getArquivo(dilDoc.getIdDocumento()));
						}
					}
				}

			}
		}
		
		return redirect(FORM);
	}
	
	/**
	 * Método responsável por iniciar a consulta 
	 * 
	 * @return
	 * @throws Exception
	 */
	public String iniciarConsulta() throws Exception {
		reset();
		bloquearTipo = true;
		checkTipo = true;
		setTipoSubDiligencia(TipoSubDiligencia.VISITA);
		situacoes.add(TipoSituacaoSubDiligencia.AGUARDANDO_RELATORIO_CONSULTOR);
		return consultar();
	}
	
	public long getQtdCadastroRelatorioVisita() {
		reset();
		bloquearTipo = true;
		checkTipo = true;
		try {
			setTipoSubDiligencia(TipoSubDiligencia.VISITA);
			situacoes.add(TipoSituacaoSubDiligencia.AGUARDANDO_RELATORIO_CONSULTOR);
			carregarDadosListagem();
			return listaInstituicao.size();
		} catch (DAOException e) {
			return 0;
		} catch (Exception e) {
			return 0;
		}
	}
	
	/**
	 * Método responsável por realizar a consulta
	 * 
	 * @return
	 * @throws Exception
	 */
	public String consultar() throws Exception{
		
		ListaMensagens lista = new ListaMensagens();
		
		if(checkNumeroAno) {
			if(ValidatorUtil.isEmpty(numero))
				ValidatorUtil.validateRequiredFiltroBusca(numero, "Número/Ano", lista);
			else if(ValidatorUtil.isEmpty(ano))
				ValidatorUtil.validateRequiredFiltroBusca(ano, "Número/Ano", lista);		
		} else {
			numero = 0;
			ano = 0;
		}

		if(checkIes)
			ValidatorUtil.validateRequiredFiltroBusca(ies, "Instituição de Ensino", lista);
		else
			ies = new InstituicaoEnsino();
		
		if(checkStatus)
			ValidatorUtil.validateRequiredFiltroBusca(statusDiligencia, "Status da Diligência", lista);
		else
			statusDiligencia = 0;
		
		if(checkPeriodo){
			if(dataInicial == null && dataFinal == null)
				lista.addErro( "Período: Campo selecionado deve ser de preenchimento obrigatório.");
			else if(dataFinal != null && dataInicial != null){
				ValidatorUtil.validaOrdemTemporalDatas(dataInicial, dataFinal, true, "Data Final", lista);
			} else {
				ValidatorUtil.validateCampoDate(dataInicial, "Período Inicial", lista);
				ValidatorUtil.validateCampoDate(dataFinal, "Período Final", lista);
			}
		} else {
			dataInicial = null;
			dataFinal = null;
		}
		
		if(!lista.isEmpty()){
			addMensagens(lista);
			return null;			
		}
		
		carregarDadosListagem();
		
		if (mapaDiligencias.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(LISTA);
	}

	@Override
	public void carregarDadosListagem() throws Exception {
		
		List<Long> idsArea = new ArrayList<Long>();
		List<Long> idEventosSAE = null;
		
		if (getModuloAtual() == Modulo.PORTAL_CONSULTOR){
			idEventosSAE = getUsuarioLogado().getConsultor().getEventosSAE();
			if (ValidatorUtil.isNotEmpty(getUsuarioLogado().getConsultor().getAreasAvaliacao())){
				for (AreaAvaliacao area : getUsuarioLogado().getConsultor().getAreasAvaliacao()){
					idsArea.add(area.getId());
				}
			}
		
		}

		mapaDiligencias = getDao(DiligenciaPropostaDao.class).findGeralPendenciaRelatorio(numero, ano, ies.getId(), tipo.getId(), statusDiligencia, dataInicial, dataFinal, idsArea, idEventosSAE);
		
		listaInstituicao = new ArrayList<InstituicaoEnsino>();
		listaInstituicao.addAll(mapaDiligencias.keySet());
	}
	

	@Override
	public void setDiligencia(AbstractDiligencia abstractDiligencia)
			throws Exception {

		obj = abstractDiligencia;
		recuperarInformacoes();
		
		if(obj.getSubDiligencias() != null && !obj.getSubDiligencias().isEmpty()){
			
			for (SubDiligencia sub : obj.getSubDiligencias()){
				
				if (sub.getTipoSubDiligencia().isSubDiligenciaVisita()){
					subDiligencia = sub;
				}

			}
		}
		
	}

	@Override
	public String iniciarOperacaoDiligencia() throws Exception {

		checkTransacao(TRANSACAO_ANALISE);
		
		consultador.reset();
		consultador.setBloquearTipo(true);
		consultador.setTipoSubDiligencia(TipoSubDiligencia.VISITA);
		consultador.setOperacao(true);
		consultador.setTextoOperacao("Analisar");
		consultador.setConsultador(this);
		
		situacoes.add(TipoSituacaoSubDiligencia.PENDENTE_ANALISE_CAPES_RELATORIO);
		
		consultador.setExibirAreaCombo(false);
		consultador.setBloquearArea(false);
		consultador.setCheckArea(false);
		consultador.setSituacoes(situacoes);
		
		return consultador.consultar();
	}

	@Override
	public String finalizarOperacaoDiligencia() throws Exception {
		if (ValidatorUtil.isEmpty(subDiligencia) ){
			addMensagemErro("Não foi possível recuperar as informações da diligência selecionada.");
			return null;
		}
		
		return redirect(FORM_ANALISE);
	}
	
	/**
	 * Método reponsável por validar o preechimento de campos
	 * 
	 * @return
	 */
	public boolean validar(){
		ListaMensagens lista = new ListaMensagens();
		
		confirm.validate(lista);
		
		ValidatorUtil.validateRequired(obj.getDiligencia().getJustificativa(), "Observação", lista);
		
		if (ValidatorUtil.isEmpty(documento))
			lista.addErro("É necessário anexar o relatório de visita para prosseguir o cadastro.");
		
		if (lista.isEmpty())
			return true;
		else {
			addMensagens(lista);
			return false;
		}
		
	}
	
	/**
	 * Método responsável por realizar o cadastro
	 * 
	 * @return
	 * @throws Exception
	 */
	public String cadastrar() throws Exception{
		checkTransacao(TRANSACAO);
		if(!validar())
			return null;
		
		subDiligencia.setDiligencia(obj.getDiligencia());
		if (isExistemDocumentos())
			subDiligencia.setDocumentosAdicionados(documentos);
		
		processadorDiligenciaVisita.cadastrarRelatorioVisita(subDiligencia, obj, documento, getModuloAtual());
		
		addMensagemInformacao("Relatório de Visita Cadastrado com Sucesso.");
		
		return iniciarConsulta();
	}
	
	/**
	 * Método responsável por validar os dados de análise
	 * 
	 * @return
	 */
	private boolean validarAnalise(){
		ListaMensagens lista = new ListaMensagens();
		
		confirm.validate(lista);
		
		if (anexarNovoRelatorio) {
			ValidatorUtil.validateRequired(obj.getDiligencia().getJustificativa(), "Observação", lista);
			
			if (ValidatorUtil.isEmpty(documento))
				lista.addErro("É necessário anexar o relatório de visita para prosseguir o cadastro.");
		} 
		
		if (lista.isEmpty())
			return true;
		else {
			addMensagens(lista);
			return false;
		}
		
	}
	
	/**
	 * Método responsável pela análise de relatório
	 * 
	 * @return
	 * @throws Exception
	 */
	public String analisar() throws Exception{
		checkTransacao(TRANSACAO_ANALISE);
		if (!validarAnalise())
			return null;
		
		if (anexarNovoRelatorio){

			subDiligencia.setDiligencia(obj.getDiligencia());
			
			processadorDiligenciaVisita.analisarRelatorioVisita(subDiligencia, obj, documento, getModuloAtual());
			
			addMensagemInformacao("Relatório de Visita Analisado com Sucesso.");
			
		} else {
			
			if (isExisteRelatorioVisita())
				documento = null;
			
			obj.getDiligencia().setJustificativa("O relatório de visita foi analisado pela CAPES.");
			subDiligencia.setDiligencia(obj.getDiligencia());
			
			processadorDiligenciaVisita.analisarRelatorioVisita(subDiligencia, obj, documento, getModuloAtual());
			
			addMensagemInformacao("Relatório de Visita Analisado com Sucesso.");
		}
		
		
		return iniciarOperacaoDiligencia();
	}
	
	/**
	 * Método responsável por recuperar informações referentes ao cadastro do relatório
	 * 
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 * @throws IOException
	 * @throws SQLException
	 */
	private void recuperarInformacoes() throws DAOException, ConfiguracaoAmbienteException, IOException, SQLException{
		Long idDiligencia = obj.getDiligencia().getId();
		obj.setDiligencia(getGenericDao().findByPrimaryKey(Diligencia.class, idDiligencia));
		obj.setSubDiligencias(getDao(SubDiligenciaDao.class).findSubDiligenciaByDiligenciaTipoSubDiligencia(idDiligencia, null, situacoes));
		
		for (SubDiligencia sub : obj.getSubDiligencias()){
			sub.setDocumentos(getGenericDao().findByField(DiligenciaDocumento.class, "subDiligencia.id", sub.getId()));
			sub.setHistorico(getGenericDao().findByField(SituacaoSubDiligencia.class, "subDiligencia.id", sub.getId(),"dataCadastro","DESC"));
		}
		
		if (obj.isDiligenciaProposta()){
			
			Long idProposta = ((DiligenciaProposta) obj).getProposta().getId();
			((DiligenciaProposta) obj).setProposta(getDao(PropostaProgramaDao.class).findProjetadoByPrimaryKey(idProposta));
			((DiligenciaProposta) obj).getProposta().setDocumentos(getGenericDao().findByField(PropostaDocumento.class, "proposta.id", idProposta));
		}
		
	}
	
	/**
	 * Método responsável pelo anexo de documento do relatório visita
	 * 
	 * @return
	 * @throws Exception
	 * @throws ArqException
	 */
	public String anexarRelatorioVisita() throws Exception, ArqException{
		
		if(!isExisteRelatorioVisita())
			documento = anexarArquivo(relatorioVisita,false);
		else
			addMensagemErro("Já existe um relatório de visita anexado.");
		
		return null;
	}
	
	/**
	 * Método responsável por remover o documento relatório visita
	 * 
	 * @param arquivo
	 * @throws Exception
	 */
	public void removerRelatorioVisita(Arquivo arquivo) throws Exception{
		if(arquivo != null && !arquivo.isEmpty()){
			documento = null;
		}
	}
	
	/**
	 * Método responsável pelo anexo de um documento
	 * 
	 * @return
	 * @throws Exception
	 * @throws ArqException
	 */
	public String anexarDocumento() throws Exception, ArqException{
		Arquivo documentoAdicional = anexarArquivo(anexoDocumento,true);
		
		if(!(documentoAdicional != null && !documentoAdicional.getNome().isEmpty()))
			addMensagemAviso("O arquivo informado não é válido.");
		 else
			documentos.add(documentoAdicional);
		
		return null;
	}
	
	/**
	 * Método responsável pela remoção de um documento em anexo
	 * 
	 * @param arquivo
	 * @throws Exception
	 */
	public void removerDocumento(Arquivo arquivo) throws Exception{
		if(arquivo != null && !arquivo.isEmpty()){
			for (int i=0 ; i < documentos.size() ; i++){
				if (arquivo.getNome().equals(documentos.get(i).getNome())){
					documentos.remove(i);
					break;
				}
			}
		}
	}
	
	/**
	 * Método responsável pela exibição de mensagens referentes anexo de arquivos
	 * 
	 * @param anexo
	 * @return
	 * @throws Exception
	 */
	private Arquivo anexarArquivo(UploadedFile anexo, boolean opcional) throws Exception{
		if(anexo == null){
			addMensagemErro("É necessário informar um arquivo para enviar.");
			return null;
		}
		
		if(!opcional && !validaExtensao(anexo)){
			addMensagemErro("Não é possível anexar este documento.  São aceitos apenas arquivos em formato PDF.");
			return null;
		}
		
		if(anexo.getSize() > 5242880){
			addMensagemErro("Não é possível enviar um arquivo cujo tamanho seja superior a 5MB.");
			return null;
		}
		
		return new Arquivo(anexo);
	}
	
	/**
	 * Responsável por validar quais tipos de arquivos é possível anexar.
	 * 
	 * @param anexo
	 * @return
	 */
	public boolean validaExtensao(UploadedFile anexo){
		List<String> extensoes = new ArrayList<String>();
		
		extensoes.add("pdf");
		
		for(String extensao : extensoes)
			if(anexo.getName().toLowerCase().endsWith(extensao))
				return true;
		
		return false;
	}
	
	/**
	 * Retorna o tipos de Diligência
	 * 
	 * @return
	 * @throws DAOException
	 */
	public Collection<SelectItem> getTiposDiligencia() throws DAOException{

		return toSelectItens(getGenericDao().findAll(TipoSubDiligencia.class), "id", "nome");
	}
	
	/**
	 * Lista os status de Diligência
	 * 
	 * @return
	 */
	public Collection<SelectItem> getListaStatusDiligencia(){
		List<SelectItem> selectItens = new ArrayList<SelectItem>();
		selectItens.add(new SelectItem(1, "Em Processo de Diligência"));
		selectItens.add(new SelectItem(2, "Diligência Finalizada"));
		
		return selectItens;
	}
	
	/**
	 * Retorna o tipo de Subdiligência
	 * 
	 * @param tipoSubDiligencia
	 * @throws DAOException
	 */
	public void setTipoSubDiligencia(long tipoSubDiligencia) throws DAOException {
		this.tipoSubDiligencia = tipoSubDiligencia;
		if (bloquearTipo){
			
			tipo = getGenericDao().findByPrimaryKey(TipoSubDiligencia.class, tipoSubDiligencia);
		}
	}
	
	/**
	 * Verifica se existe relatório de visita
	 * 
	 * @return
	 */
	public boolean isExisteRelatorioVisita(){
		return documento != null && !documento.getNome().isEmpty();
	}
	
	public boolean isExistemDocumentos(){
		return documentos != null && !documentos.isEmpty();
	}
	
	public SubDiligencia getSubDiligencia() {
		return subDiligencia;
	}

	public void setSubDiligencia(SubDiligencia subDiligencia) {
		this.subDiligencia = subDiligencia;
	}

	public UploadedFile getRelatorioVisita() {
		return relatorioVisita;
	}

	public void setRelatorioVisita(UploadedFile relatorioVisita) {
		this.relatorioVisita = relatorioVisita;
	}

	public long getNumero() {
		return numero;
	}

	public void setNumero(long numero) {
		this.numero = numero;
	}

	public long getAno() {
		return ano;
	}

	public void setAno(long ano) {
		this.ano = ano;
	}

	public InstituicaoEnsino getIes() {
		return ies;
	}

	public void setIes(InstituicaoEnsino ies) {
		this.ies = ies;
	}

	public TipoSubDiligencia getTipo() {
		return tipo;
	}

	public void setTipo(TipoSubDiligencia tipo) {
		this.tipo = tipo;
	}

	public long getStatusDiligencia() {
		return statusDiligencia;
	}

	public void setStatusDiligencia(long statusDiligencia) {
		this.statusDiligencia = statusDiligencia;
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

	public boolean isCheckNumeroAno() {
		return checkNumeroAno;
	}

	public void setCheckNumeroAno(boolean checkNumeroAno) {
		this.checkNumeroAno = checkNumeroAno;
	}

	public boolean isCheckIes() {
		return checkIes;
	}

	public void setCheckIes(boolean checkIes) {
		this.checkIes = checkIes;
	}

	public boolean isCheckTipo() {
		return checkTipo;
	}

	public void setCheckTipo(boolean checkTipo) {
		this.checkTipo = checkTipo;
	}

	public boolean isCheckStatus() {
		return checkStatus;
	}

	public void setCheckStatus(boolean checkStatus) {
		this.checkStatus = checkStatus;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public boolean isBloquearTipo() {
		return bloquearTipo;
	}

	public void setBloquearTipo(boolean bloquearTipo) {
		this.bloquearTipo = bloquearTipo;
	}

	public Map<InstituicaoEnsino, List<AbstractDiligencia>> getMapaDiligencias() {
		return mapaDiligencias;
	}

	public void setMapaDiligencias(
			Map<InstituicaoEnsino, List<AbstractDiligencia>> mapaDiligencias) {
		this.mapaDiligencias = mapaDiligencias;
	}

	public List<InstituicaoEnsino> getListaInstituicao() {
		return listaInstituicao;
	}

	public void setListaInstituicao(List<InstituicaoEnsino> listaInstituicao) {
		this.listaInstituicao = listaInstituicao;
	}

	public long getTipoSubDiligencia() {
		return tipoSubDiligencia;
	}

	public Arquivo getDocumento() {
		return documento;
	}

	public void setDocumento(Arquivo documento) {
		this.documento = documento;
	}
	
	public boolean isAutorizado(){
		return getMBean(SegurancaMBean.class).isAutorizado(TRANSACAO);
	}

	public boolean isAnexarNovoRelatorio() {
		return anexarNovoRelatorio;
	}

	public void setAnexarNovoRelatorio(boolean anexarNovoRelatorio) {
		this.anexarNovoRelatorio = anexarNovoRelatorio;
	}

	public UploadedFile getAnexoDocumento() {
		return anexoDocumento;
	}

	public void setAnexoDocumento(UploadedFile anexoDocumento) {
		this.anexoDocumento = anexoDocumento;
	}

	public List<Arquivo> getDocumentos() {
		return documentos;
	}

	public void setDocumentos(List<Arquivo> documentos) {
		this.documentos = documentos;
	}
	
}