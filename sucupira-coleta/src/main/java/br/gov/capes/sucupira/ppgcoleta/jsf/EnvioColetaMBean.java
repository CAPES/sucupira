package br.gov.capes.sucupira.ppgcoleta.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.arq.util.XlsUtil;
import br.gov.capes.corporativo.dao.PapelPessoaDao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.gestaoppg.dao.ClientelaDetalhePeriodoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddProgramaDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.ETipoSituacaoAddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.FilaProcessamento;
import br.gov.capes.sucupira.ppgcoleta.negocio.ProcessadorEnvioColeta;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaUtil;

@Named
@SessionScoped
public class EnvioColetaMBean extends ProgramaIesMBean<AddPrograma>{
	
	private final String HOMOLOGACAO_ENVIO_COLETA = "/coleta_online/envioColeta/homologacaoEnvioColeta";
	
	private final String LISTAGEM = "/coleta_online/envioColeta/listaEnvioColeta";
	
	private final String TRANSACAO_LISTAR_VISUALIZAR = "gestaoppg_homologacoes_listarVisualizarDadosColeta";
	
	private final String TRANSACAO_HOMOLOGAR = "gestaoppg.homologacoes.homologarDadosColeta";
	
	@Inject
	private AddProgramaDao addProgramaDao; 
	
	@Inject
	private PapelPessoaDao papelPessoaDao;

	/** Responsável pelas validações de regra de negócio de envio do coleta */
	@EJB
	private ProcessadorEnvioColeta processador;
	
	/** Representa a validações de informações de senha e CPF */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/** Indica se a consulta é pela instituição */
	private boolean checkIes, checkPrograma, checkPeriodo, checkSituacao, checkClientela, checkSituacaoProcessamento;
	
	/** Indica se a consulta é pelo calendário */
	private boolean checkSomenteUltimaVersao;
	
	/** Indica que a operação é de homologação */
	private boolean operacaoHomologarOuNegar;
	
	private boolean isProgramaAtivo;
	
	/** Indica os programas que tiveram seus dados enviados pelo coordenador */
	private List<AddPrograma> listaEnvioColeta;
	
	private InstituicaoEnsino instituicaoEnsino;
	
	private Programa programa;
	
	private long idCalendario, idSituacao;
	
	/** Indica o período inicial utilizado na consulta */
	private Date dataInicial, dataFinal;
	
	/** Variáveis passadas para consulta */
	private long idIesConsulta, idProgramaConsulta, idSituacaoConsulta, idClientelaConsulta, idSituacaoProcessamentoConsulta;
	private Date periodoInicialConsulta, periodoFinalConsulta;
	
	/** Indica o tipo de Relatório que será gerado (HTML, PDF, XLS)*/
	private String tipoExibicaoRelatorio;
	
	/** Justificativa informada pelo usuário para mudança de situação do envio */
	private String justificativaMudancaSituacao;
	
	private List<Long> idsCalendarios;
	private List<Long> idsClientelas;
	private List<SelectItem> clientelas;
	private long idClientela, idSituacaoProcessamento;

	
	/**
	 * Limpa os dados da consulta de envios
	 */
	private void resetDadosListagem(){
		checkIes = false;
		checkPrograma = false;
		checkPeriodo = false;
		checkSituacao = false;
		checkSomenteUltimaVersao = false;
		checkSituacaoProcessamento = false;
		checkClientela = false;
		
		tipoExibicaoRelatorio = "html";
		
		instituicaoEnsino = new InstituicaoEnsino();
		programa = new Programa();
		dataInicial = null;
		dataFinal = null;
		
		idSituacao = 0;
		idCalendario = 0;
		idSituacaoProcessamento = 0;
		
		listaEnvioColeta = new ArrayList<AddPrograma>();
		idsCalendarios = new ArrayList<>(); 
		idsClientelas = new ArrayList<>();
		clientelas = new ArrayList<>();
		
		setPaginacao(new PaginacaoListagem(1));
	}
	
	/**
	 * Responsável por redirecionar para a consulta dos programas que já enviaram os
	 * dados do coleta
	 * 
	 * @return
	 */
	public String entrarListagemEnvioColeta() {
		return entrarListagemEnvioColeta(getParameterBoolean("operacaoHomologarOuNegar"));
	}

	/**
	 * Responsável por redirecionar para a consulta dos programas que já enviaram os
	 * dados do coleta
	 * @param operacaoHomologarOuNegar
	 * @return
	 */
	private String entrarListagemEnvioColeta(boolean operacaoHomologarOuNegar) {
		checkTransacao(TRANSACAO_HOMOLOGAR, TRANSACAO_LISTAR_VISUALIZAR);
		
		this.operacaoHomologarOuNegar = operacaoHomologarOuNegar;
		
		resetDadosListagem();
		
		carregarDadosUsuarioLogado();
		
		return redirect(LISTAGEM);
	}
	
	/**
	 * Carrega as informações tanto para a listagem, quanto para a homologação
	 */
	private void carregarDadosUsuarioLogado(){
		
		if(operacaoHomologarOuNegar){
			if(isProReitor()){
				checkSomenteUltimaVersao = true;
				checkSituacao = true;
				idSituacao = ETipoSituacaoAddPrograma.ENVIADA.getId();
			}
		}
		
		if(isProReitor()){
			checkIes = true;
			instituicaoEnsino = getUsuarioLogado().getIes();
		}
		
	}
	
	/**
	 * Valida os filtros de busca para a consulta
	 * 
	 * @return
	 */
	private boolean validateConsulta(){
		
		if(isProReitor())
			idsCalendarios.add(idCalendario);
		
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequiredFiltroBusca(idsCalendarios, "Calendário", lista);
		
		if(checkIes){
			ValidatorUtil.validateRequiredFiltroBusca(instituicaoEnsino, "Instituição de Ensino", lista);
		}
		
		if(checkPrograma){
			ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", lista);
		}
			
		if(checkPeriodo){
			ValidatorUtil.validaDatasNoPeriodoInformado(dataInicial, dataFinal, "Período", lista);
			ValidatorUtil.validaOrdemTemporalDatas(dataInicial, dataFinal, true, "Período", lista);
		}
		
		if(checkSituacao){
			ValidatorUtil.validateRequiredFiltroBusca(idSituacao, "Situação", lista);
		}
		
		if(checkClientela){
			ValidatorUtil.validateRequiredFiltroBusca(idsClientelas, "Clientela", lista);
		}
		
		if(checkSituacaoProcessamento){
			ValidatorUtil.validateRequiredFiltroBusca(idSituacaoProcessamento, "Situação processamento", lista);
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por realizar a consulta
	 * 
	 * @return
	 * @throws IOException 
	 */
	public String consultar() throws IOException{
		if(!checkClientela){
			this.idsClientelas = null;
		}
		if(!validateConsulta()){
			return null;
		}
		
		setVariaveisConsulta();
		
		if(tipoExibicaoRelatorio.equals("xls")){
			return gerarXLSEnvioColeta();
		}

		setPaginacao(new PaginacaoListagem(1));
		carregarDadosListagem();
		
		if(listaEnvioColeta.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		}
		
		return redirect(LISTAGEM);
	}

	/**
	 * Preenche as variáveis da consulta
	 */
	private void setVariaveisConsulta() {
		
		idIesConsulta = 0;
		idProgramaConsulta = 0;
		idSituacaoConsulta = 0;
		periodoInicialConsulta = null;
		periodoFinalConsulta = null;
		
		if(checkIes){
			idIesConsulta = instituicaoEnsino.getId();
		}
		
		if(checkPrograma){
			idProgramaConsulta = programa.getId();
		}
		
		if(checkPeriodo){
			periodoInicialConsulta = dataInicial;
			periodoFinalConsulta = dataFinal;
		}
		
		if(checkSituacao){
			idSituacaoConsulta = idSituacao;
		}
		
		if(checkSituacaoProcessamento){
			idSituacaoProcessamentoConsulta = idSituacaoProcessamento;
		}

	}
	
	@Override
	public void carregarDadosListagem(){
		
		listaEnvioColeta = addProgramaDao.findGeral(isProReitor(), 
													idIesConsulta, 
													idProgramaConsulta, 
													idsCalendarios, 
													idSituacaoConsulta, 
													periodoInicialConsulta, periodoFinalConsulta,
													checkSomenteUltimaVersao,
													idSituacaoProcessamentoConsulta,
													idsClientelas,
													getPaginacao(),
													false);
		
	}
	
	/**
	 * Método responsável por realizar a consulta para Excel
	 * 
	 * @return
	 * @throws IOException 
	 */
	public String gerarXLSEnvioColeta() throws IOException{
		
		listaEnvioColeta = addProgramaDao.findGeral(isProReitor(), 
													idIesConsulta, 
													idProgramaConsulta, 
													idsCalendarios, 
													idSituacaoConsulta, 
													periodoInicialConsulta, periodoFinalConsulta,
													checkSomenteUltimaVersao,
													idSituacaoProcessamentoConsulta,
													idsClientelas,
													null,
													true);
		
		if(listaEnvioColeta.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[] {"Código PPG", "Nome PPG", "Instituição", "Sigla da Instituição", "Área de avaliação", "Calendário", "Clientela", "Data do Envio", "Hora do Envio",
								 "Data da homologação", "Hora da homologação", "Situação", "Número/ano do processamento", "Situação do processamento", "Data do processamento",
								 "Hora do processamento"});
		
		for(AddPrograma addPrograma : listaEnvioColeta){
			int i = 0;
			
			String[] linhaXLS = new String[16];
			
			linhaXLS[i++] = addPrograma.getCodigoPrograma();
			linhaXLS[i++] = addPrograma.getNomePrograma();
			linhaXLS[i++] = addPrograma.getAddProgramaIesPrincipal().getNomeIes();
			linhaXLS[i++] = addPrograma.getAddProgramaIesPrincipal().getSiglaIes();
			linhaXLS[i++] = addPrograma.getNomeAreaAvaliacao();
			linhaXLS[i++] = addPrograma.getCalendario().getDenominacao();
			linhaXLS[i++] = addPrograma.getClientelaDetalhePeriodo().getDenominacao();
			linhaXLS[i++] = StringUtil.formataData(addPrograma.getDataFoto());
			linhaXLS[i++] = StringUtil.formataHora(addPrograma.getDataFoto());
			linhaXLS[i++] = addPrograma.getSituacaoAtual().isHomologada() ? StringUtil.formataData(addPrograma.getSituacaoAtual().getDataSituacao()) : "";  
			linhaXLS[i++] = addPrograma.getSituacaoAtual().isHomologada() ? StringUtil.formataHora(addPrograma.getSituacaoAtual().getDataSituacao()) : "";
			linhaXLS[i++] = addPrograma.getSituacaoAtual().getNomeSituacao();
			linhaXLS[i++] = addPrograma.getFila().getNumero() + "/" + addPrograma.getFila().getAno();
			linhaXLS[i++] = FilaProcessamento.getDsSituacao(addPrograma.getFila().getSituacao());
			linhaXLS[i++] = StringUtil.formataData(addPrograma.getFila().getDhUltimaAlteracao());
			linhaXLS[i++] = StringUtil.formataHora(addPrograma.getFila().getDhUltimaAlteracao());
			
			linhas.add(linhaXLS);
		}
		
		SucupiraTempFile temFile = XlsUtil.gerarXLSFile(linhas);
		realizarDownloadArquivo(temFile, "xlsx", "relatório_lista_envio");
		
		return null;
	}
	
	/**
	 * Redireciona para a página do homologação dos dados do coleta.
	 * Carregando os dados do MBean para o Pró-Reitor
	 * @param addPrograma
	 * @return
	 */
	public String iniciarHomologacaoPortalProReitor(AddPrograma addPrograma) {
		entrarListagemEnvioColeta(true);
		idCalendario = addPrograma.getCalendario().getId();
		return iniciarHomologacao(addPrograma);
	}
	
	/**
	 * Redireciona para a página do homologação dos dados do coleta
	 * @param situacao
	 * @return
	 */
	public String iniciarHomologacao(AddPrograma addPrograma) {
		checkTransacao(TRANSACAO_HOMOLOGAR);
		
		iniciarOperacao();
		
		obj = addPrograma;
		justificativaMudancaSituacao = "";
		
		return redirect(HOMOLOGACAO_ENVIO_COLETA);
	}
	
	/**
	 * Verifica se é permitido homologar um envio do coleta
	 * 
	 * @param h
	 * @return
	 */
	public boolean isPermiteHomologar(AddPrograma addPrograma){
		
		if(isProReitor()){
			if(!SegurancaUtil.isAutorizado(TRANSACAO_HOMOLOGAR, getUsuarioLogado()) || !addPrograma.getSituacaoAtual().isEnviada()){
				return false;
			}
			
			Date dataFimHomologacao = addPrograma.getClientelaDetalhePeriodo().getDataFinalHomologacao();
			
			if(dataFimHomologacao == null){
				return true;
			}
			
			Date dataAtual = new Date();
			
			return dataFimHomologacao.after(dataAtual) || dataFimHomologacao.equals(dataAtual);
		}
		
		return false;
	}
	
	/**
	 * Verifica se é permitido negar um envio do coleta
	 * @param addPrograma
	 * @return
	 */
	public boolean isPermiteNegar(AddPrograma addPrograma){
		if(isCapes()){
			return 	SegurancaUtil.isAutorizado(TRANSACAO_HOMOLOGAR, getUsuarioLogado()) && 
					!addPrograma.getSituacaoAtual().isNegada();
		}
		return false;
	}
	
	/**
	 * Verifica se é permitido retornar um envio do coleta
	 * 
	 * @param h
	 * @return
	 */
	public boolean isPermiteRetornar(AddPrograma addPrograma){
		
		if(isProReitor()){
			
			if(!addPrograma.getSituacaoAtual().isEnviada()){
				return false;
			}
			
			Date dataAtual = new Date();
			
			return 	addPrograma.getClientelaDetalhePeriodo().getDataFinalHomologacao().after(dataAtual); 
		}
		
		return false;
	}
	
	/**
	 * Responsável por verificar os dados de seleção
	 * 
	 * @return
	 */
	private boolean validateHomologarNegarSelecionados(List<AddPrograma> listaEnvioColeta){
		checkTransacao(TRANSACAO_HOMOLOGAR);
		
		ListaMensagens lista = new ListaMensagens();
		
		confirm.validate(lista);
		
		if(getEnviosSelecionados().isEmpty()){
			lista.addErro("É necessário selecionar pelo menos um programa.");
		}
		
		validatePermissaoUsuario(lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por homologar um grupo de envios
	 * 
	 * @return
	 * @throws DAOException
	 * @throws SQLException 
	 * @throws IOException 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public String negarSelecionados() throws DAOException, ConfiguracaoAmbienteException, IOException, SQLException{
		
		if(!validateHomologarNegarSelecionados(listaEnvioColeta)){
			return null;
		}

		PapelPessoa papel = papelPessoaDao.findProjetadoByPessoaTipoPapel(getUsuarioLogado().getPessoaFisica().getId(), getIdTipoPapel());
		
		List<AddPrograma> selecionados = getEnviosSelecionados();
		
		processador.atualizarSituacao(selecionados, ETipoSituacaoAddPrograma.NEGADA, "Sua solicitação de envio de dados foi negada pela CAPES.", papel);
		
		addMensagemInformacao("Os dados do coleta foram negados com sucesso.");

		finalizarOperacao();

		return redirect(consultar());
	}

	/**
	 * Retorna os ids dos envios selecionados
	 * @return
	 */
	private List<AddPrograma> getEnviosSelecionados() {
		List<AddPrograma> selecionados = new ArrayList<>();
		for(AddPrograma addPrograma : listaEnvioColeta){
			if(addPrograma.isSelecionado() && !addPrograma.getSituacaoAtual().isNegada()){
				selecionados.add(addPrograma);
			}
		}
		return selecionados;
	}
	
	/**
	 * Responsável por retornar os dados do envio do coleta
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws IOException 
	 */
	public String retornar() throws DAOException, IOException{
		if(!validateOperacaoMudancaSituacao())
			return null;
		
		return finalizarOperacao(obj, ETipoSituacaoAddPrograma.RETORNADA, justificativaMudancaSituacao);
	}
	
	/**
	 * Responsável por retornar os dados do envio do coleta
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws IOException 
	 */
	public String negar() throws DAOException, IOException{
		if(!validateOperacaoMudancaSituacao()){
			return null;
		}
		
		return finalizarOperacao(obj, ETipoSituacaoAddPrograma.NEGADA, justificativaMudancaSituacao);
	}
	
	/**
	 * Valida os dados das ações de homologar, negar e retornar
	 * 
	 * @return
	 */
	private boolean validateOperacaoMudancaSituacao(){
		
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(justificativaMudancaSituacao, "Paracer", lista);
		
		confirm.validate(lista);
		
		validatePermissaoUsuario(lista);
		
		addMensagens(lista);

		return lista.isEmpty();
	}
	
	/**
	 * Responsável por homologar os dados do envio do coleta
	 * 
	 * @return
	 * @throws DAOException
	 * @throws IOException 
	 */
	public String homologar() throws DAOException, IOException{
		checkTransacao(TRANSACAO_HOMOLOGAR);
		
		if(!validateOperacaoMudancaSituacao()){
			return null;
		}
		
		return finalizarOperacao(obj, ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR, justificativaMudancaSituacao);
	}
	
	/**
	 * Responsável por realizar de fato a operação de homologação: homologar, negar ou retornar
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws IOException 
	 */
	private String finalizarOperacao(AddPrograma addPrograma, ETipoSituacaoAddPrograma tipoSituacao, String observacao) throws DAOException, IOException{
		
		PapelPessoa papel = papelPessoaDao.findProjetadoByPessoaTipoPapel(getUsuarioLogado().getPessoaFisica().getId(), getIdTipoPapel());
		processador.atualizarSituacao(addPrograma, tipoSituacao, observacao, papel);
		
		if(addPrograma.getSituacaoAtual().isHomologada()){
			addMensagemInformacao("Os dados do coleta foram homologados com sucesso.");
		}else if(addPrograma.getSituacaoAtual().isRetornada()){
			addMensagemInformacao("Os dados do coleta foram retornados com sucesso.");
		}else if(addPrograma.getSituacaoAtual().isNegada()){
			addMensagemInformacao("Os dados do coleta foram negados com sucesso.");
		}
		
		finalizarOperacao();		

		return redirect(consultar());
	}
	
	/**
	 * Valida se o usuário possui permissão para realizar a operação
	 * @param lista
	 */
	private void validatePermissaoUsuario(ListaMensagens lista) {
		PapelPessoa papel = papelPessoaDao.findProjetadoByPessoaTipoPapel(getUsuarioLogado().getPessoaFisica().getId(), getIdTipoPapel());
		if(ValidatorUtil.isEmpty(papel)){
			lista.addErro(MensagensArquitetura.PERMISSAO_NEGADA);
		}
	}
	
	/**
	 * Retorna o papel necessário para executor a operação
	 * 
	 * @return
	 */
	public long getIdTipoPapel(){
		if(isProReitor()){
			return TipoPapelPessoa.TIPO_PAPEL_PRO_REITOR;
		}else if(isCapes()){
			return TipoPapelPessoa.TIPO_PAPEL_GESTOR_DAV;
		}
		return 0;
	}
	
	/**
	 * Limpa o programa da consulta
	 * 
	 * @param a
	 */
	public void limparPrograma(AjaxBehaviorEvent a){
		programa = new Programa();
	}
	
	/**
	 * Seleciona a instituição de ensino
	 * @param a
	 */
	public void selecionarInstituicaoEnsino(AjaxBehaviorEvent a){
		checkIes = true;
		limparPrograma(null);
	}
	
	/**
	 * Seleciona o programa
	 * @param a
	 */
	public void selecionarPrograma(AjaxBehaviorEvent a){
		checkPrograma = true;
	}
	
	/**
	 * Retorna os programas da instituição de ensino em questão
	 * @return
	 */
	public List<SelectItem> getProgramas() {
	    if (isProReitor()) {
	        if (getProgramaAtual() == null) {
	            setIsProgramaAtivo(true);
	            return toSelectItens(getDao(ProgramaDao.class).findByIES(instituicaoEnsino.getId()), "id", "descricao");
	        } else {
	            SituacaoPrograma situacao = getProgramaAtual().getSituacaoPrograma();
	            if (situacao != null && situacao.getTipoSituacao() != null) {
	                long idTipoSituacaoPrograma = situacao.getTipoSituacao().getId();
	                if (idTipoSituacaoPrograma == TipoSituacao.DESATIVADO) {
	                    setIsProgramaAtivo(false);
	                    return toSelectItensReitor(getDao(ProgramaDao.class).findByInstituicaoEnsinoDesativados(instituicaoEnsino.getId()), "id", "descricao");
	                }
	            }
	            setIsProgramaAtivo(true);
	            return toSelectItens(getDao(ProgramaDao.class).findByIES(instituicaoEnsino.getId()), "id", "descricao");
	        }
	    }

	    if (isCapes() && ValidatorUtil.isNotEmpty(instituicaoEnsino)) {
	        return toSelectItens(getDao(ProgramaDao.class).findByIES(instituicaoEnsino.getId()), "id", "descricao");
	    }

	    return new ArrayList<SelectItem>();
	}
	
	/**
	 * Recupera todas as situaçães do envio
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getSituacoesEnvioColeta() throws Exception {
		return toSelectItens(ETipoSituacaoAddPrograma.valuesAsList(), "id", "nome");
	}
	
	/**
	 * Responsável por verificar se a pendência foi homologada
	 * 
	 * @return
	 */
	public long getSituacaoHomologada(){
		return ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId();
	}
	
	/**
	 * Responsável por verificar se a pendência teve situação negada de envio
	 * 
	 * @return
	 */
	public long getSituacaoNegada(){
		return ETipoSituacaoAddPrograma.NEGADA.getId();
	}
	
	/**
	 * Verifica se o usuário logado é pró-reitor
	 * 
	 * @return
	 */
	public boolean isProReitor(){
		return getUsuarioLogado().isUsuarioInGrupo(Grupo.PRO_REITOR) && isModuloProReitor();
	}
	
	/**
	 * Verifica se o usuário logado é Gestor Capes
	 * 
	 * @return
	 */
	public boolean isCapes(){
		return getUsuarioLogado().isUsuarioInGrupo(Grupo.GESTOR_DAV_CGAA, Grupo.GESTOR_DAV_CGI, Grupo.GESTOR_DAV_CGPA,
				Grupo.TECNICO_DAV_CGI, Grupo.TECNICO_DAV_CGPA) && isModuloColetaOnline();
	}
	
	/**
	 * Retorna a descrição da operação
	 */
	public String getDescricaoOperacao(){
		StringBuilder builder = new StringBuilder();
		if(operacaoHomologarOuNegar){
			if(isProReitor()){
				builder.append("Homologação");
			}else{
				builder.append("Negação");
			}
		}else{
			builder.append("Listagem");
		}
		builder.append(" do Envio dos Dados do Coleta");
		return builder.toString();
	}
	
	public void atualizarClientelaListagem(AjaxBehaviorEvent a) {		
		
		if(isProReitor()) {
			idsCalendarios.clear();
			idsCalendarios.add(idCalendario);
		}
		
		if(!idsCalendarios.isEmpty()) {
			clientelas = toSelectItens(getDao(ClientelaDetalhePeriodoDao.class).findClientelasByCalendario(idsCalendarios), "id", "denominacao");
		} else
			clientelas = toSelectItens(new ArrayList<Programa>(), "id", "denominacao");
	}
	
	public static List<SelectItem> getSituacoesProcessamento() {
		List<SelectItem> si = new ArrayList<SelectItem>();
		si.add(new SelectItem(1, "Não processado"));
		si.add(new SelectItem(2, "Em processamento"));
		si.add(new SelectItem(3, "Processamento concluído"));
		si.add(new SelectItem(4, "Erro processamento"));
		
		return si;
	}
	
	public boolean isCheckIes() {
		return checkIes;
	}
	public void setCheckIes(boolean checkIes) {
		this.checkIes = checkIes;
	}
	public boolean isCheckPrograma() {
		return checkPrograma;
	}
	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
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
	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}
	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}
	public long getIdCalendario() {
		return idCalendario;
	}
	public void setIdCalendario(long idCalendario) {
		this.idCalendario = idCalendario;
	}
	public long getIdSituacao() {
		return idSituacao;
	}
	public void setIdSituacao(long idSituacao) {
		this.idSituacao = idSituacao;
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
	public long getIdIesConsulta() {
		return idIesConsulta;
	}
	public void setIdIesConsulta(long idIesConsulta) {
		this.idIesConsulta = idIesConsulta;
	}
	public List<AddPrograma> getListaEnvioColeta() {
		return listaEnvioColeta;
	}
	public void setListaEnvioColeta(List<AddPrograma> listaEnvioColeta) {
		this.listaEnvioColeta = listaEnvioColeta;
	}
	public Programa getPrograma() {
		return programa;
	}
	public void setPrograma(Programa programa) {
		this.programa = programa;
	}
	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}
	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

	public String getJustificativaMudancaSituacao() {
		return justificativaMudancaSituacao;
	}

	public void setJustificativaMudancaSituacao(String justificativaMudancaSituacao) {
		this.justificativaMudancaSituacao = justificativaMudancaSituacao;
	}

	public boolean isCheckSomenteUltimaVersao() {
		return checkSomenteUltimaVersao;
	}

	public void setCheckSomenteUltimaVersao(boolean checkSomenteUltimaVersao) {
		this.checkSomenteUltimaVersao = checkSomenteUltimaVersao;
	}

	public boolean isOperacaoHomologarOuNegar() {
		return operacaoHomologarOuNegar;
	}

	public void setOperacaoHomologarOuNegar(boolean operacaoHomologarOuNegar) {
		this.operacaoHomologarOuNegar = operacaoHomologarOuNegar;
	}

	public List<Long> getCalendarioIds() {
		return idsCalendarios;
	}

	public void setCalendarioIds(List<Long> calendarioIds) {
		this.idsCalendarios = calendarioIds;
	}

	public boolean isCheckClientela() {
		return checkClientela;
	}

	public void setCheckClientela(boolean checkClientela) {

		this.checkClientela = checkClientela;
	}

	public List<SelectItem> getClientelas() {
		return clientelas;
	}

	public void setClientelas(List<SelectItem> clientelas) {
		this.clientelas = clientelas;
	}

	public long getIdClientela() {
		return idClientela;
	}

	public void setIdClientela(long idClientela) {
		this.idClientela = idClientela;
	}

	public boolean isCheckSituacaoProcessamento() {
		return checkSituacaoProcessamento;
	}

	public void setCheckSituacaoProcessamento(boolean checkSituacaoProcessamento) {
		this.checkSituacaoProcessamento = checkSituacaoProcessamento;
	}

	public long getIdSituacaoProcessamento() {
		return idSituacaoProcessamento;
	}

	public void setIdSituacaoProcessamento(long idSituacaoProcessamento) {
		this.idSituacaoProcessamento = idSituacaoProcessamento;
	}

	public List<Long> getClientelaIds() {
		return idsClientelas;
	}

	public void setClientelaIds(List<Long> clientelaIds) {
		this.idsClientelas = clientelaIds;
	}

	public List<Long> getIdsCalendarios() {
		return idsCalendarios;
	}

	public void setIdsCalendarios(List<Long> idsCalendarios) {
		this.idsCalendarios = idsCalendarios;
	}

	public List<Long> getIdsClientelas() {
		return idsClientelas;
	}

	public void setIdsClientelas(List<Long> idsClientelas) {
		this.idsClientelas = idsClientelas;
	}
	private void setIsProgramaAtivo(boolean isAtivo) {
	isProgramaAtivo = isAtivo;
	}
	
	public boolean isProgramaAtivo() {
		return isProgramaAtivo;
	}
}
