package br.gov.capes.sucupira.avaliacao.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.ConversationScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.avaliacao.dao.EtapaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.helper.FichaAvaliacaoHelper;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.minter_dinter.dao.DiligenciaPciDao;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.DiligenciaPci;
import br.gov.capes.sucupira.minter_dinter.dominio.DocumentoDiligenciaDocumentalMinterDinterDTO;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorDiligenciaPci;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorPropostaMinterDinter;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Named
@ConversationScoped
public class DiligenciaDocumentalPciMBean extends SucupiraMBean<DiligenciaPci> {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	private static final String LISTAGEM = "/avaliacao/diligenciaPci/listagemDiligenciaPci";
	
	private static final String FORM = "/avaliacao/diligenciaPci/formSolicitacao";

	private static final Logger LOG = LoggerFactory.getLogger(DiligenciaDocumentalPciMBean.class);

	@Inject
	private FichaAvaliacaoDao fichaDao;
	
	@Inject
	private DiligenciaPciDao dao;
	
	@Inject
	protected FichaAvaliacaoHelper helper;
	
	@EJB
	private ProcessadorDiligenciaPci processador;
	
	@EJB
	private ProcessadorPropostaMinterDinter processadorProposta;
	
	private boolean checkNumeroProposta;
	private boolean checkPrograma;
	private boolean checkIesPromotora;
	private boolean checkIesReceptora;
	private boolean checkModalidade;
	private boolean checkArea;
	private boolean checkPeriodo;
	private boolean checkEtapa;
	private boolean disabledArea;
	
	private Long numeroProposta;
	private Integer anoProposta;
	private InstituicaoEnsino iesPromotora;
	private InstituicaoEnsino iesReceptora;
	private ProgramaModalidade modalidade;
	private Programa programa;
	private AreaAvaliacao areaAvaliacao;
	private PeriodoAvaliacao periodo;
	private EtapaAvaliacao etapa;
	
	private Long numeroPropostaConsulta;
	private Long iesPromotoraConsulta;
	private Long iesReceptoraConsulta;
	private Long idModalidadeConsulta;
	private Long idProgramaConsulta;
	private Long idAreaConsulta;
	private Long idPeriodoConsulta;
	private Long idEtapaConsulta;
	private int anoConsulta;
	
	private List<AbstractFichaAvaliacao> fichasAvaliacao;
	private FichaAvaliacaoMinterDinter fichaPci;
	private List<DiligenciaPci> diligencias;
	
	private boolean listagemCadastro;
	
	public String iniciarListagem(boolean isListagemCadastro) {
		
		iniciarConversacao();
		reset();
		
		this.listagemCadastro = isListagemCadastro;
		setPaginacao(new PaginacaoListagem(1));
		
		return redirect(LISTAGEM);
	}

	private void reset() {
		checkNumeroProposta = false;
		checkIesPromotora = false;
		checkIesReceptora = false;
		checkPrograma = false;
		checkModalidade = false;
		checkArea = true;
		checkPeriodo = false;
		checkEtapa = false;
		disabledArea = true;
		
		iesPromotora = new InstituicaoEnsino();
		iesReceptora = new InstituicaoEnsino();
		programa = new Programa();
		modalidade = new ProgramaModalidade();
		areaAvaliacao = getUsuarioLogado().getCoordenadorArea().getAreas().get(0);
		periodo = new PeriodoAvaliacao();
		etapa = new EtapaAvaliacao();
		numeroProposta = null;
		anoProposta = null;
		
		numeroPropostaConsulta = 0l;
		iesPromotoraConsulta = 0l;
		iesReceptoraConsulta = 0l;
		idModalidadeConsulta = 0l;
		idProgramaConsulta = 0l;
		idAreaConsulta = 0l;
		idPeriodoConsulta = 0l;
		idEtapaConsulta = 0l;
		anoConsulta = 0;
		
		fichasAvaliacao = new ArrayList();
		diligencias = new ArrayList();
	}
	
	public String consultar() {
		
		if(!validaConsulta())
			return null;
		
		carregarDadosListagem();
		
		if(fichasAvaliacao.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return LISTAGEM;
	}

	public void carregarDadosListagem() {
		fichasAvaliacao = fichaDao.findFichasMinterDinterDiligencia(checkIesPromotora ? Arrays.asList(iesPromotoraConsulta) : null, iesReceptoraConsulta, null, idModalidadeConsulta, 
				TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER, idPeriodoConsulta, idEtapaConsulta, false, false, 
				Arrays.asList(TipoSituacaoFichaPreenchida.EM_USO, 
						TipoSituacaoFichaPreenchida.DISPONIVEL_CONSISTENTE, 
						TipoSituacaoFichaPreenchida.DISPONIVEL_INCONSISTENTE,
						TipoSituacaoFichaPreenchida.NAO_PREENCHIDA),
				Arrays.asList(TipoSituacaoProjeto.PENDENTE_ANALISE_MERITO, 
						TipoSituacaoProjeto.EM_DILIGENCIA_DOCUMENTAL, 
						TipoSituacaoProjeto.DILIGENCIA_DOCUMENTAL_ENVIADA_PRO_REITORIA,
						TipoSituacaoProjeto.DILIGENCIA_DOCUMENTAL_HOMOLOGADA_PRO_REITORIA,
						TipoSituacaoProjeto.DILIGENCIA_DOCUMENTAL_RETORNADA,
						TipoSituacaoProjeto.PRAZO_RESPOSTA_DILIGENCIA_DOCUMENTAL_EXPIRADO),
				true, false,
				idAreaConsulta, numeroPropostaConsulta, anoConsulta, getPaginacao(), idProgramaConsulta, 0l, isListagemCadastro() ? false : true);
	}
	
	private boolean validaConsulta() {
		ListaMensagens lista = new ListaMensagens();
		
		if (checkNumeroProposta){
			ValidatorUtil.validateRequired(numeroProposta, "Número da Proposta", lista);
			ValidatorUtil.validateRequired(this.anoProposta, "Ano da Proposta", lista);
			numeroPropostaConsulta = numeroProposta;
			anoConsulta = anoProposta;
		}
				
		if(checkIesPromotora){
			ValidatorUtil.validateRequiredFiltroBusca(iesPromotora, "Instituição de Ensino", lista);
			iesPromotoraConsulta = iesPromotora.getId();
		}
		
		if(checkIesReceptora){
			ValidatorUtil.validateRequiredFiltroBusca(iesPromotora, "Instituição de Ensino", lista);
			iesReceptoraConsulta = iesReceptora.getId();
		}
		
		if(checkPrograma){
			ValidatorUtil.validateRequiredFiltroBusca(programa.getNome(), "Programa", lista);
			idProgramaConsulta = programa.getId();
		}
		
		if(checkModalidade){
			ValidatorUtil.validateRequiredFiltroBusca(modalidade, "Modalidade", lista);
			idModalidadeConsulta = modalidade.getId();
		}
		
		if(checkArea){
			ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", lista);
			idAreaConsulta = areaAvaliacao.getId();
		}
		
		if(checkPeriodo){
			ValidatorUtil.validateRequiredFiltroBusca(periodo, "Período da Avaliação", lista);
			idPeriodoConsulta = periodo.getId();
		}
		
		if(checkEtapa){
			ValidatorUtil.validateRequiredFiltroBusca(etapa, "Etapa da Avaliação", lista);
			idEtapaConsulta = etapa.getId();
		}
		
		if(!lista.isEmpty()){
			addMensagens(lista);
			return false;
		}
		
		return true;
	}
	
	public String selecionar(AbstractFichaAvaliacao ficha) throws IOException, ConfiguracaoAmbienteException, DAOException, ServicoDocumentosException {
		
		if(!validaCalendario(ficha))
			return null;
			
		setObj(new DiligenciaPci());
		
		fichaPci = (FichaAvaliacaoMinterDinter) helper.carregaDadosFichaAreaAvaliacao(ficha);
		fichaPci.getProposta().getPrograma().setCoordenadorPrograma(getDao(CoordenadorProgramaDao.class).findCoordenadorVigenteByProgramaIes(fichaPci.getProposta().getPrograma().getId(), 0));
		helper.carregarDadosComplementares(fichaPci.getPreenchimentoFicha(), false);
		
		diligencias = dao.findDiligenciasProjeto(fichaPci.getProposta().getId());
		
		return redirect(FORM);
	}
	
	public String criarDiligencia() throws IOException, ConfiguracaoAmbienteException, DAOException, ServicoDocumentosException {
		
		if(ValidatorUtil.isEmpty(getObj().getJustificativaSolicitacao()) || getObj().getJustificativaSolicitacao().isEmpty()) {
			addMensagemErro("Justificativa para solicitação da diligência: campo de preenchimento obrigatório.");
			return null;
		}
		
		fichaPci.getProposta().setJustificativa(getObj().getJustificativaSolicitacao());
		getObj().setProposta(fichaPci.getProposta());
		
		processador.criarDiligencia(getObj());
		processadorProposta.atualizarSituacao(fichaPci.getProposta(), TipoSituacaoProjeto.EM_DILIGENCIA_DOCUMENTAL);
		DocumentoDiligenciaDocumentalMinterDinterDTO documento = new DocumentoDiligenciaDocumentalMinterDinterDTO();
		try {
			processadorProposta.cadastraSituacaoDiligenciaDocumental(fichaPci.getProposta(), new TipoSituacaoProjeto(TipoSituacaoProjeto.DILIGENCIA_DOCUMENTAL_JUSTIFICATIVA_CRIACAO) , documento);
		} catch (Exception e) {

			LOG.error("Erro ao cadastrar Situação Diligência Documentl.", e.getMessage());
		}
		
		addMensagemInformacao("Diligência criada com sucesso");
		
		return iniciarListagem(true);
	}
	
	public String aceitarCancelarDiligencia(boolean isAceitarDiligencia) throws IOException, ConfiguracaoAmbienteException, DAOException, ServicoDocumentosException {
		
		if(isAceitarDiligencia) {
			fichaPci.getProposta().setJustificativa("Diligência foi aceita pelo coordenador de área.");
			addMensagemInformacao("Diligência aceita com sucesso.");
		} else {
			fichaPci.getProposta().setJustificativa("Diligência foi cancelada pelo coordenador de área.");
			addMensagemInformacao("Diligência cancelada com sucesso.");
		}
		
		processadorProposta.atualizarSituacao(fichaPci.getProposta(), TipoSituacaoProjeto.PENDENTE_ANALISE_MERITO);
		
		return iniciarListagem(true);
	}
	
	public boolean isExibirBotaoCriar() {
		return fichaPci.getProposta().getSituacao().getTipo().isPendenteAnaliseMerito()
				|| fichaPci.getProposta().getSituacao().getTipo().isDiligenciaDocumentalHomologadaProReitoria()
					|| fichaPci.getProposta().getSituacao().getTipo().isPrazoRespostaDiligenciaDocumentalExpirado();
	}
	
	public boolean isExibirBotaoAceitar() {
		return fichaPci.getProposta().getSituacao().getTipo().isDiligenciaDocumentalHomologadaProReitoria();
	}
	
	public boolean isExibirBotaoCancelar() {
		return fichaPci.getProposta().getSituacao().getTipo().isEmDiligenciaDocumental()
				|| fichaPci.getProposta().getSituacao().getTipo().isDiligenciaDocumentalEnviadaProReitoria()
					|| fichaPci.getProposta().getSituacao().getTipo().isPrazoRespostaDiligenciaDocumentalExpirado();
	}
	
	public Collection<SelectItem> getAreasAvaliacao() throws Exception {
		return toSelectItens(getUsuarioLogado().getCoordenadorArea().getAreas(), "id", "nome");
	}
	
	public Collection<SelectItem> getPeriodosAvaliacao() throws Exception {
		return toSelectItens(getDao(PeriodoAvaliacaoDao.class).findPeriodoByTipoAvalTipoEtapaSubEtapa(TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER, 0, SubtipoEtapa.ANALISE), "id", "nmPeriodoAvaliacao");
	}
	
	public Collection<SelectItem> getEtapasAvaliacao() throws Exception {
		return toSelectItens(getDao(EtapaAvaliacaoDao.class).findByTipoAvaliacaoSubtipoEtapa(TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER, SubtipoEtapa.ANALISE, 0), "id", "nmEtapaAvaliacao");
	}
	
	public Collection<SelectItem> getModalidades() throws Exception {
		return toSelectItens(getGenericDao().findAll(ProgramaModalidade.class, "nome", "ASC"), "id", "nome");
	}
	
	private boolean validaCalendario(AbstractFichaAvaliacao ficha) throws DAOException {
		
		boolean existeClientelaProposta = getDao(PropostaMinterDinterDao.class).findPropostaClientela(((FichaAvaliacaoMinterDinter) ficha).getProposta().getId());
		
		if(!existeClientelaProposta) {
			addMensagemErro("Não existe agenda ativa para avaliação do projeto.");
			return false;
		}
		
		return true;
	}

	public boolean isCheckNumeroProposta() {
		return checkNumeroProposta;
	}
	
	public void setCheckNumeroProposta(boolean checkNumeroProposta) {
		this.checkNumeroProposta = checkNumeroProposta;
	}
	
	public boolean isCheckPrograma() {
		return checkPrograma;
	}
	
	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}
	
	public boolean isCheckIesPromotora() {
		return checkIesPromotora;
	}
	
	public void setCheckIesPromotora(boolean checkIesPromotora) {
		this.checkIesPromotora = checkIesPromotora;
	}
	
	public boolean isCheckIesReceptora() {
		return checkIesReceptora;
	}
	
	public void setCheckIesReceptora(boolean checkIesReceptora) {
		this.checkIesReceptora = checkIesReceptora;
	}
	
	public boolean isCheckModalidade() {
		return checkModalidade;
	}
	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}
	
	public boolean isCheckArea() {
		return checkArea;
	}
	
	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
	}
	
	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}
	
	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}
	
	public boolean isCheckEtapa() {
		return checkEtapa;
	}
	
	public void setCheckEtapa(boolean checkEtapa) {
		this.checkEtapa = checkEtapa;
	}

	public Long getNumeroProposta() {
		return numeroProposta;
	}

	public void setNumeroProposta(Long numeroProposta) {
		this.numeroProposta = numeroProposta;
	}

	public Integer getAnoProposta() {
		return anoProposta;
	}

	public void setAnoProposta(Integer anoProposta) {
		this.anoProposta = anoProposta;
	}

	public InstituicaoEnsino getIesPromotora() {
		return iesPromotora;
	}

	public void setIesPromotora(InstituicaoEnsino iesPromotora) {
		this.iesPromotora = iesPromotora;
	}

	public InstituicaoEnsino getIesReceptora() {
		return iesReceptora;
	}

	public void setIesReceptora(InstituicaoEnsino iesReceptora) {
		this.iesReceptora = iesReceptora;
	}

	public ProgramaModalidade getModalidade() {
		return modalidade;
	}

	public void setModalidade(ProgramaModalidade modalidade) {
		this.modalidade = modalidade;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public PeriodoAvaliacao getPeriodo() {
		return periodo;
	}

	public void setPeriodo(PeriodoAvaliacao periodo) {
		this.periodo = periodo;
	}

	public EtapaAvaliacao getEtapa() {
		return etapa;
	}

	public void setEtapa(EtapaAvaliacao etapa) {
		this.etapa = etapa;
	}

	public List<AbstractFichaAvaliacao> getFichasAvaliacao() {
		return fichasAvaliacao;
	}

	public void setFichasAvaliacao(List<AbstractFichaAvaliacao> fichasAvaliacao) {
		this.fichasAvaliacao = fichasAvaliacao;
	}

	public boolean isDisabledArea() {
		return disabledArea;
	}

	public void setDisabledArea(boolean disabledArea) {
		this.disabledArea = disabledArea;
	}

	public FichaAvaliacaoMinterDinter getFichaPci() {
		return fichaPci;
	}

	public void setFichaPci(FichaAvaliacaoMinterDinter fichaPci) {
		this.fichaPci = fichaPci;
	}

	public List<DiligenciaPci> getDiligencias() {
		return diligencias;
	}

	public void setDiligencias(List<DiligenciaPci> diligencias) {
		this.diligencias = diligencias;
	}

	public boolean isListagemCadastro() {
		return listagemCadastro;
	}

	public void setListagemCadastro(boolean isListagemCadastro) {
		this.listagemCadastro = isListagemCadastro;
	}
	
	

}
