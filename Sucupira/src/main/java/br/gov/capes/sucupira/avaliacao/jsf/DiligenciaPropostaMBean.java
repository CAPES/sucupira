package br.gov.capes.sucupira.avaliacao.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.application.NavigationHandler;
import javax.faces.context.FacesContext;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dao.DiligenciaDao;
import br.gov.capes.sucupira.avaliacao.dao.DiligenciaPropostaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.Diligencia;
import br.gov.capes.sucupira.avaliacao.dominio.DiligenciaProposta;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.SubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorDiligencia;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorSubDiligencia;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.jsf.ConsultadorPropostaMBean;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

/**
 * Responsável por realizar as operações que diz respeito à diligência de uma forma geral
 *
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class DiligenciaPropostaMBean extends AbstractDiligenciaMBean implements ConsultadorPreenchimentoFicha{

	private static final long serialVersionUID = 1460275480415079345L;

	private final static String FORM = "/avaliacao/diligencia/formCadastroDiligencia";

	private final static String CONSULTA = "/avaliacao/diligencia/consultaDiligencia";
	
	private final static String TRANSACAO = "cursosNovos_solicitarDiligencia_gerenciar";
	
	/** Responsável por realizar as validações de regra referente a Diligência */
	@EJB
	private ProcessadorDiligencia processadorDiligencia;
	
	/** Responsável por realizar as validações de regra referente a sub Diligência */
	@EJB
	private ProcessadorSubDiligencia processadorSubDiligencia;
	
	/** Responsável pelas operações de consulta em relação ao consultador de propostas */
	@Inject
	private ConsultadorPropostaMBean consultador;
	
	/** Responsável pelas operações de consulta em relação ao consultador de ficha */
	@Inject
	private ConsultadorFichaAvaliacaoMBean consultadorFicha;
	
	/** Indica o tipo de sub diligência */
	private long tipoSubDiligencia;
	
	/** Indica uma justificativa */
	private String justificativa;
	
	/** Indica a diligência de visita */
	private SubDiligencia diligenciaVisita;
	
	/** Indica uma diligência referente a documento */
	private SubDiligencia diligenciaDocumental;
	
	/** Indica uma diligência de comissão */
	private SubDiligencia diligenciaComissao;
	
	/** Indica uma proposta de programa */
	private PropostaPrograma proposta;
	
	/** Indica se é possível a alteração de uma Diligência */
	private boolean alterarDiligencia;
	
	/** Indica um tipo de etapa */
	private Long tipoEtapa;
	
	/** Indica um subtipo de etapa */
	private Long subtipoEtapa;
	
	/**
	 * Consturtor padrão
	 */
	public DiligenciaPropostaMBean(){
		reset();
	}
	
	/**
	 * Método responsável por incializar os objetos
	 */
	public void reset(){
		
		obj = new DiligenciaProposta();
		tipoEtapa = TipoEtapa.AVALIACAO;
		subtipoEtapa = SubtipoEtapa.ANALISE;
		tipoSubDiligencia = 0;
		justificativa = null;
		
		alterarDiligencia = false;
		
		diligenciaVisita = null;
		diligenciaDocumental = null;
		diligenciaComissao = null;
		
		proposta = new PropostaPrograma();
		
		getDiligenciaProposta();
	}
	
	/**
	 * Método responsável pela inicialização de Cadastro
	 * 
	 * @return
	 */
	public String iniciarCadastro(){
		checkTransacao(TRANSACAO);
		//fazendo redirect de um mBean para outro
		FacesContext context = FacesContext.getCurrentInstance();
		NavigationHandler navigationHandler = context.getApplication().getNavigationHandler();
		navigationHandler.handleNavigation(context, null, "/avaliacao/diligencia/formCadastroDiligencia.xhtml");
		return null;
	}
	
	/**
	 * Método responsável por inicializar a solicitação da consulta
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String iniciarSolicitacao() throws Exception{
		
		consultadorFicha.setConsultador(this);
		consultadorFicha.reset();
		consultadorFicha.setObj(new FichaAvaliacaoProposta());
		consultadorFicha.setDescricao("Solicitação de Diligência para Cursos Novos");
		consultadorFicha.setBloqueioSelecionar(false);
		consultadorFicha.setDiligencia(true);
		consultadorFicha.iniciarSituacaoFicha();
		consultadorFicha.setExibirSituacao(true);
		consultadorFicha.setSituacao(TipoSituacaoProposta.PENDENTE_ANALISE_MERITO);
		consultadorFicha.setTrazerNaoPreenchidas(false);
		
		SelectItem pendencia = new SelectItem();
		pendencia.setValue(TipoSituacaoProposta.PENDENTE_ANALISE_MERITO);
		pendencia.setLabel("Pendente Avaliação");
		SelectItem emDiligencia = new SelectItem();
		emDiligencia.setValue(TipoSituacaoProposta.EM_DILIGENCIA);
		emDiligencia.setLabel("Em Diligência");
		
		consultadorFicha.getSituacoesAvaliacao().add(pendencia);
		consultadorFicha.getSituacoesAvaliacao().add(emDiligencia);
		
		return consultadorFicha.consultar();
	}
	
	@Override
	public String selecionar(AbstractFichaAvaliacao abstractFicha)
			throws ConfiguracaoAmbienteException, Exception {
		reset();
		return selecionarFichaAvaliacao(abstractFicha, true);
	}
	
	/**
	 * Método responsável por inicializar os dados de Diligência
	 * 
	 * @param ficha
	 * @param tipoEtapa
	 * @param analise 
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws ArqException
	 * @throws IOException
	 * @throws SQLException
	 */
	public String iniciarDiligencia(AbstractFichaAvaliacao ficha, Long tipoEtapa, Long subtipoEtapa) throws ConfiguracaoAmbienteException, ArqException, IOException, SQLException{
		reset();
		this.tipoEtapa = tipoEtapa;
		this.subtipoEtapa = subtipoEtapa;
		return selecionarFichaAvaliacao(ficha, false);
	}
	
	/**
	 * Método responsável por inicializar os dados da listagem de Diligência
	 * 
	 * @param ficha
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws ArqException
	 * @throws IOException
	 * @throws SQLException
	 */
	public String iniciarDiligenciaListagem(AbstractFichaAvaliacao ficha) throws ConfiguracaoAmbienteException, ArqException, IOException, SQLException{
		reset();
		return selecionarFichaAvaliacao(ficha, true);
	}
	
	/**
	 * Método responsável por selecionar uma ficha de avaliação
	 * 
	 * @param ficha
	 * @param isListagemFichas
	 * @return
	 * @throws ArqException
	 * @throws ConfiguracaoAmbienteException
	 * @throws IOException
	 * @throws SQLException
	 */
	private String selecionarFichaAvaliacao(AbstractFichaAvaliacao ficha, boolean isListagemFichas) throws ArqException, ConfiguracaoAmbienteException, IOException, SQLException{
		
		setTiposDiligenciaProposta(tipoEtapa, subtipoEtapa);
		if (ficha.isAvaliacaoCursosNovos()){
			
			if (ValidatorUtil.isNotEmpty(ficha.getPreenchimentoFicha())){
				
				if (!isListagemFichas)
					addMensagemAviso("Você foi redirecionado para a tela de solicitação de diligência, pois foi marcada a opção 'Necessita de Diligência' durante o preenchimento da ficha.");
				
				consultador.reset();
				consultador.visualizar(((FichaAvaliacaoProposta) ficha).getProposta());
				proposta = consultador.getObj();
				
				if (ValidatorUtil.isEmpty(proposta)){
					throw new NegocioException("Não foi possível resgatar as informações da proposta associada a ficha de avaliação.");
				}
				
				obj.getDiligencia().getTipoEtapa().setId(tipoEtapa);
				obj.getDiligencia().getSubtipoEtapa().setId(subtipoEtapa);
				obj.getDiligencia().setFichaAvalPreenchida(ficha.getPreenchimentoFicha());
				List<AbstractDiligencia> diligProp = getDao(DiligenciaPropostaDao.class).findDiligenciaPropostaByFichaPreencStatusTipoEtapa(
						ficha.getPreenchimentoFicha().getId(), Diligencia.EM_PROCESSO_DILIGENCIA, tipoEtapa, subtipoEtapa, null);
				
				if (ValidatorUtil.isNotEmpty(diligProp)){
					
					for (AbstractDiligencia dilP : diligProp){
					
						for (SubDiligencia sub : dilP.getSubDiligencias()) {
							if (!sub.getSituacaoSubDiligencia().getTipo().isRecusada() || !sub.getSituacaoSubDiligencia().getTipo().isHomologadoCoordenadorArea())
								removerTipoDiligencia(sub.getTipoSubDiligencia().getId());
						}
						
					}
					if (getTiposSubDiligencia().isEmpty()){
						throw new NegocioException("Todas os tipos de diligência possíveis já foram solicitados.");
					}
				}
				
				return iniciarCadastro();
			} else {
				throw new NegocioException("Não foi possível recuperar as informações do preenchimento da ficha.");
			}
			
		}
		return null;
	}
	
	/**
	 * Método responsável pela adição de uma sub diligência
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String adicionarSubDiligencia() throws DAOException{
		
		if (validarSubDiligencia()){
			
			if (tipoSubDiligencia == TipoSubDiligencia.VISITA && diligenciaVisita == null){
				
				diligenciaVisita = new SubDiligencia();
				diligenciaVisita.setTipoSubDiligencia(getGenericDao().findByPrimaryKey(TipoSubDiligencia.class, tipoSubDiligencia));
				diligenciaVisita.setSituacaoSubDiligencia(new SituacaoSubDiligencia());
				
				diligenciaVisita.getSituacaoSubDiligencia().setDescricao(justificativa);
			} else if (tipoSubDiligencia == TipoSubDiligencia.DOCUMENTAL && diligenciaDocumental == null){
				
				diligenciaDocumental = new SubDiligencia();
				diligenciaDocumental.setTipoSubDiligencia(getGenericDao().findByPrimaryKey(TipoSubDiligencia.class, tipoSubDiligencia));
				diligenciaDocumental.setSituacaoSubDiligencia(new SituacaoSubDiligencia());
				
				diligenciaDocumental.getSituacaoSubDiligencia().setDescricao(justificativa);
			} else if (tipoSubDiligencia == TipoSubDiligencia.COMISSAO && diligenciaComissao == null){
				
				diligenciaComissao = new SubDiligencia();
				diligenciaComissao.setTipoSubDiligencia(getGenericDao().findByPrimaryKey(TipoSubDiligencia.class, tipoSubDiligencia));
				diligenciaComissao.setSituacaoSubDiligencia(new SituacaoSubDiligencia());
				
				diligenciaComissao.getSituacaoSubDiligencia().setDescricao(justificativa);
			}
			
			removerTipoDiligencia(tipoSubDiligencia);
			tipoSubDiligencia = 0;
			justificativa = null;
		
		}
		
		return FORM;
	}
	
	/** 
	 * Método responsável pela remoção de uma sub diligência
	 * 
	 * @param subDiligencia
	 * @throws DAOException
	 */
	public void removerSubDiligencia(SubDiligencia subDiligencia) throws DAOException{
		
		long tipo = 0;
		
		if (subDiligencia != null){
			if (subDiligencia.getTipoSubDiligencia().isSubDiligenciaDocumental()){
				diligenciaDocumental = null;
				tipo = TipoSubDiligencia.DOCUMENTAL;
			}else if (subDiligencia.getTipoSubDiligencia().isSubDiligenciaVisita()){
				diligenciaVisita = null;
				tipo = TipoSubDiligencia.VISITA;
			}else if (subDiligencia.getTipoSubDiligencia().isSubDiligenciaComissao()){
				diligenciaComissao = null;
				tipo = TipoSubDiligencia.COMISSAO;
			}
			restaurarTipoDiligencia(tipo);
		}
		
	}
	
	/**
	 * Responsável em informar se exite uma diligência disponível
	 */
	public boolean existeDiligenciaDisponivel(){
		return (diligenciaDocumental == null || diligenciaVisita == null || (tipoEtapa == TipoEtapa.HOMOLOGACAO_CTC && diligenciaComissao == null));
	}
	
	/**
	 * Método responsável em validar os dados de sub diligência
	 * 
	 * @return
	 */
	private boolean validarSubDiligencia(){
		
		ListaMensagens erros = new ListaMensagens();
					
		ValidatorUtil.validateRequired(tipoSubDiligencia,"Tipo de Diligência",erros);
		ValidatorUtil.validateRequired(justificativa,"Justificativa",erros);
		
		addMensagens(erros);

		if (erros.isEmpty())
			return true;
		else
			return false;
		
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	private boolean validar(){
		
		ListaMensagens erros = new ListaMensagens();
		
		if (ValidatorUtil.isEmpty(proposta)){
			erros.addErro("Erro ao resgatar a proposta associada a ficha selecionada.");
		}
		
		if (ValidatorUtil.isEmpty(obj.getDiligencia().getTipoEtapa())){
			erros.addErro("É necessário ter uma etapa de avaliação para a diligência.");
		}
		
		if (diligenciaDocumental == null && diligenciaVisita == null && diligenciaComissao == null)
			erros.addErro("É necessário adicionar um tipo de diligência para prosseguir a solicitação.");
		
		
		addMensagens(erros);

		if (erros.isEmpty())
			return true;
		else
			return false;
			
	}
	
	/**
	 * Método que abre uma solicitação de Diligência
	 * 
	 * @return
	 * @throws NegocioException
	 * @throws DAOException
	 * @throws IOException
	 * @throws SQLException
	 */
	public String solicitar() throws NegocioException, DAOException, IOException, SQLException{
		checkTransacao(TRANSACAO);
		iniciarOperacao();
		
		if (!validar())
			return null;
		
		((DiligenciaProposta) obj).setProposta(proposta);
		
		List<SubDiligencia> listaSubDiligencias = new ArrayList<SubDiligencia>();
		
		if (diligenciaDocumental != null)
			listaSubDiligencias.add(diligenciaDocumental);
		
		if (diligenciaVisita != null)
			listaSubDiligencias.add(diligenciaVisita);
		
		if (!listaSubDiligencias.isEmpty()){
			obj.setSubDiligencias(listaSubDiligencias);
			processadorDiligencia.cadastrarDiligencia(obj, TipoEtapa.AVALIACAO == tipoEtapa);
		}
		
		if (diligenciaComissao != null && TipoEtapa.HOMOLOGACAO_CTC == tipoEtapa){
			obj.setId(0);
			obj.getDiligencia().setId(0);
			listaSubDiligencias = new ArrayList<SubDiligencia>();
			listaSubDiligencias.add(diligenciaComissao);
			obj.setSubDiligencias(listaSubDiligencias);
			processadorDiligencia.cadastrarDiligencia(obj, TipoEtapa.AVALIACAO == tipoEtapa);
		}
		
		finalizarOperacao();
		
		addMensagemInformacao("Diligência Cadastrada com Sucesso!");
		
		return cancelar();
	}
	
	/**
	 * Método responsável em solicitar uma nova sub diligência
	 * 
	 * @return
	 * @throws NegocioException
	 * @throws DAOException
	 * @throws IOException
	 * @throws SQLException
	 */
	public String solicitarNovaSubDiligencia() throws NegocioException, DAOException, IOException, SQLException{
		
		if (diligenciaDocumental.getId() == 0){
			diligenciaDocumental.setDiligencia(obj.getDiligencia());
			processadorSubDiligencia.cadastrarSubDiligencia(diligenciaDocumental, obj);
		}
		if (diligenciaVisita.getId() == 0){
			diligenciaVisita.setDiligencia(obj.getDiligencia());
			processadorSubDiligencia.cadastrarSubDiligencia(diligenciaVisita, obj);
		}
		if (diligenciaComissao.getId() == 0){
			diligenciaComissao.setDiligencia(obj.getDiligencia());
			processadorSubDiligencia.cadastrarSubDiligencia(diligenciaComissao, obj);
		}
		finalizarOperacao();
		
		addMensagemInformacao("Diligência Alterada com Sucesso!");
		
		return cancelar();		
	}
	
	/**
	 * Responsável em redirecionar para o portal da DAV
	 * 
	 * @return
	 */
	public boolean isPortalDAV() {
		return getModuloAtual() == Modulo.GESTAO_CURSOS_NOVOS;
	}
	
	/**
	 * Retorna as propostas de tipos de Diligência
	 * @param subtipoEtapa2 
	 */
	private void setTiposDiligenciaProposta(Long tipoEtapa, Long subtipoEtapa) {
		List<SelectItem> itens = new ArrayList<SelectItem>();
		
		if (subtipoEtapa != null && (SubtipoEtapa.ANALISE == subtipoEtapa || SubtipoEtapa.RECONSIDERACAO == subtipoEtapa)) {
			itens.add(new SelectItem(TipoSubDiligencia.VISITA, "Diligência de Visita"));
			itens.add(new SelectItem(TipoSubDiligencia.DOCUMENTAL, "Diligência Documental"));
		} 
		
		if (tipoEtapa != null && tipoEtapa == TipoEtapa.HOMOLOGACAO_CTC)
			itens.add(new SelectItem(TipoSubDiligencia.COMISSAO, "Diligência a Comissão"));
		
		
		setListaTiposSudDiligencia(itens);
	}

	public long qntAguardandoReenvio(){
		
		return getDao(DiligenciaDao.class).qntPendenteRetorno(getUsuarioLogado().getPessoaFisica().getId());
	}
	
	public long getTipoSubDiligencia() {
		return tipoSubDiligencia;
	}

	public void setTipoSubDiligencia(long tipoSubDiligencia) {
		this.tipoSubDiligencia = tipoSubDiligencia;
	}

	public String getJustificativa() {
		return justificativa;
	}

	public void setJustificativa(String justificativa) {
		this.justificativa = justificativa;
	}

	public SubDiligencia getDiligenciaVisita() {
		return diligenciaVisita;
	}

	public void setDiligenciaVisita(SubDiligencia diligenciaVisita) {
		this.diligenciaVisita = diligenciaVisita;
	}

	public SubDiligencia getDiligenciaDocumental() {
		return diligenciaDocumental;
	}

	public void setDiligenciaDocumental(SubDiligencia diligenciaDocumental) {
		this.diligenciaDocumental = diligenciaDocumental;
	}

	public SubDiligencia getDiligenciaComissao() {
		return diligenciaComissao;
	}
	
	public void setDiligenciaComissao(SubDiligencia diligenciaComissao) {
		this.diligenciaComissao = diligenciaComissao;
	}
	
	public boolean isAlterarDiligencia() {
		return alterarDiligencia;
	}

	public void setAlterarDiligencia(boolean alterarDiligencia) {
		this.alterarDiligencia = alterarDiligencia;
	}
	
	public boolean isAutorizado(){
		return getMBean(SegurancaMBean.class).isAutorizado(TRANSACAO);
	}
	public Long getTipoEtapa() {
		return tipoEtapa;
	}
	public void setTipoEtapa(Long tipoEtapa) {
		this.tipoEtapa = tipoEtapa;
	}
	
}
