package br.gov.capes.sucupira.avaliacao.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.avaliacao.dao.DiligenciaPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPreenchidaDao;
import br.gov.capes.sucupira.avaliacao.dao.SubDiligenciaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.Diligencia;
import br.gov.capes.sucupira.avaliacao.dominio.DiligenciaDocumento;
import br.gov.capes.sucupira.avaliacao.dominio.DiligenciaProposta;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.SubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSubDiligencia;
import br.gov.capes.sucupira.gestaoppg.dao.ProReitorDao;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocumento;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * ManagedBean responsável pelas ações referentes as consultas de Diligência
 * 
 * @author Taeko Elias
 *
 */
@Named("consultadorDiligenciaMBean")
@SessionScoped
public class ConsultadorDiligenciaMBean extends	SucupiraMBean<AbstractDiligencia>{

	private static final long serialVersionUID = -4678088718545625075L;

	private static final String FORM = "/avaliacao/diligencia/consultaDiligencia";
	
	private static final String VIEW = "/avaliacao/diligencia/view/viewDiligencia";
	
	private static final String VIEW_PUBLICO = "/public/diligencia/viewDiligenciaPublico";

	private static final Logger LOG = LoggerFactory.getLogger(ConsultadorDiligenciaMBean.class);
	
	/** Indica o número da Diligência */
	private long numero;
	
	/** Indica o número da proposta */
	private long numeroProposta;
			
	/** Indica o ano da Diligência */
	private long ano;
	
	/** Indica o ano da proposta */
	private long anoProposta;
	
	/** Indica uma Instituição de Ensino */
	private InstituicaoEnsino ies;
	
	/** Indica o tipo de Sub diligência */
	private TipoSubDiligencia tipo;
	
	/** Indica o status da Diligência */
	private long statusDiligencia;
	
	/** Indica a data inicil da proposta de uma Diligência */
	private Date dataInicial;
	
	/** Indica a data final da proposta de uma Diligência */
	private Date dataFinal;
	
	/** Indica uma área de avaliação */
	private AreaAvaliacao areaAvaliacao;
	
	/** Indica o tipo de etapa */
	private TipoEtapa tipoEtapa;
	
	/** Indica o subtipo de etapa */
	private SubtipoEtapa subtipoEtapa;
	
	/** Indica o número da consulta */
	private long numConsulta;
	
	/** Indica o numero da proposta usado na consulta */
	private long numPropostaConsulta;
	
	/** Indica o ano da consulta */
	private long anoConsulta;
	
	/** Indica o ano da proposta usado na consulta */
	private long anoPropostaConsulta;
	
	/** Indica a Instituição de Ensino consultada */
	private List<Long> iesConsulta;
	
	/** Indica o tipo de consulta */
	private long tipoConsulta;
	
	/** Indica o status da consulta */
	private long statusConsulta;
	
	/** Indica a data inicial da consulta */
	private Date dataInicialConsulta;
	
	/** Indica a data final da consulta */
	private Date dataFinalConsulta;
	
	/** Indica a área da consulta */
	private long areaConsulta;
	
	/** Indica o tipo de etapa da consulta */
	private long tipoEtapaConsulta;
	
	/** Indica a fase da etapa da consulta */
	private long subtipoEtapaConsulta;
	
	/** Verifica o ano*/
	private boolean checkNumeroAno;
	
	/** Verifica o número da proposta APCN */
	private boolean checkNumeroAnoProposta;
		
	/** Verifica a Instituição de Ensino */
	private boolean checkIes;
	
	/** Verifica o tipo de Diligência */
	private boolean checkTipo;
	
	/** Verifica o status da Diligência */
	private boolean checkStatus;
	
	/** Verifica o período */
	private boolean checkPeriodo;
	
	/** Verifica a área de avaliação */
	private boolean checkArea;
	
	/** Verifica o tipo de etapa */
	private boolean checkTipoEtapa;
	
	/** Verifica a fase de etapa */
	private boolean checkSubtipoEtapa;
		
	/** Indica um map das Diligências */
	private Map<InstituicaoEnsino, List<AbstractDiligencia>> mapaDiligencias;
	
	/** Indica uma lista das Insituições de Ensino */
	private List<InstituicaoEnsino> listaInstituicao;
	
	/** Indica uma lista das situações da diligência */
	private List<Long> situacoes;
	
	/** Indica o tipo de Sub Diligência */
	private long tipoSubDiligencia;
	
	/** Indica o Consultador de Diligências */
	private ConsultadorDiligencia consultador;
	
	private boolean bloquearTipo;
	
	/** Indica um tipo de operação */
	private boolean operacao;
	
	/** Indica o texto de operação */
	private String textoOperacao;
	
	/** Indica as areas de avaliação */
	private List<AreaAvaliacao> areas;
	
	/** Indica a exibição das áreas de avaliação no combo box */
	private boolean exibirAreaCombo;

	/** Indica o bloqueio de área de avaliação na consulta */
	private boolean bloquearArea;
	
	/** Indica a listagem de áreas de avaliação */
	private List<AreaAvaliacao> listaAreaAvaliacao;
	
	/** Indica a exibição de Instituições de Ensino no combo box */
	private boolean exibirComboIes;
	
	/** Desbilita as Instituições de Ensino na consulta */
	private boolean disabledIes;
	
	/** Desabilita o tipo de etapa na consulta */
	private boolean disabledTipoEtapa;
	
	/** Desabilita a fase de etapa na consulta */
	private boolean disabledSubtipoEtapa;
	
	/** Indica a quantidade total de diligências na consulta */
	private int qteTotalDiligencias;
	
	/** Indica as Instituições de Ensino na listagem */
	private List<InstituicaoEnsino> listaIes;

	private boolean disabledStatus;

	/** Indica se a página foi solicitada em uma página em branco */
	private boolean blankPage;
	
	private boolean exibeAreaAvaliacaoSubmissao;
	
	private List<Long> idsAreaSubmissaoConsulta;
	
	private boolean isConsultar;
	
	/**
	 * Construtor padrão
	 */
	public ConsultadorDiligenciaMBean(){
		reset();
	}
	
	/** 
	 * Responsável por inicializar os objetos
	 */
	public void reset() {
		numero = 0;
		numeroProposta = 0;
		ano = 0;		
		anoProposta = 0;
		ies = new InstituicaoEnsino();
		tipo = new TipoSubDiligencia();
		statusDiligencia = 0;
		dataInicial = null;
		dataFinal = null;
		areaAvaliacao = new AreaAvaliacao();
		tipoSubDiligencia = 0;
		tipoEtapa = new TipoEtapa();
		subtipoEtapa = new SubtipoEtapa();
		
		numConsulta = 0;
		numPropostaConsulta = 0;
		anoConsulta = 0;
		anoPropostaConsulta = 0;
		iesConsulta = new ArrayList<Long>();
		tipoConsulta = 0;
		statusConsulta = 0;
		dataInicialConsulta = null;
		dataFinalConsulta = null;
		areaConsulta = 0;
		tipoEtapaConsulta = 0;
		subtipoEtapaConsulta = 0;
		qteTotalDiligencias = 0;
		
		checkNumeroAno = false;
		checkNumeroAnoProposta = false;
		checkIes = false;
		checkTipo = false;
		checkStatus = false;
		checkPeriodo = false;
		checkArea = false;
		checkTipoEtapa = false;
		checkSubtipoEtapa = false;
				
		operacao = false;
		textoOperacao = null;
		bloquearTipo = false;
		
		mapaDiligencias = new HashMap<InstituicaoEnsino, List<AbstractDiligencia>>();
		listaInstituicao = new ArrayList<InstituicaoEnsino>();
		situacoes = new ArrayList<Long>();
		areas = new ArrayList<AreaAvaliacao>();
		
		exibirAreaCombo = false;
		bloquearArea = false;
		listaAreaAvaliacao = new ArrayList<AreaAvaliacao>();

		exibirComboIes = false;
		listaIes = new ArrayList<InstituicaoEnsino>();

		disabledTipoEtapa = false;
		disabledSubtipoEtapa = false;
		disabledStatus = false;
		
		exibeAreaAvaliacaoSubmissao = false;
		idsAreaSubmissaoConsulta = new ArrayList<>();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(FORM);
	}
	
	/**
	 * Método responsável por iniciar a consulta de Diligências
	 * 
	 * @return
	 * @throws Exception
	 */
	public String iniciarConsulta() throws Exception{
		reset();
		
		isConsultar = getParameterBoolean("isConsultar");
		
		if (getModuloAtual() == Modulo.PORTAL_CONSULTOR){
			if (!getUsuarioLogado().getConsultor().getAreasAvaliacao().isEmpty()){
				listaAreaAvaliacao = getUsuarioLogado().getConsultor().getAreasAvaliacao();
			} else {
				listaAreaAvaliacao = new ArrayList<AreaAvaliacao>();
			}
			exibirAreaCombo = true;
		} else if (getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA){
			listaAreaAvaliacao.add(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao());
			bloquearArea = true;
			checkArea = true;
			exibirAreaCombo = true;
			areaAvaliacao = getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao();
			if(isConsultar) {
				tipoEtapa.setId(TipoEtapa.HOMOLOGACAO_CTC);
				disabledTipoEtapa = true;
				checkTipoEtapa = true;
			}
		} else if (getModuloAtual() == Modulo.PORTAL_CTC){
			listaAreaAvaliacao = getUsuarioLogado().getConsultorCtc().getAreasAvaliacao();
			exibirAreaCombo = true;
			checkTipoEtapa = true;
			checkSubtipoEtapa = true;
			disabledTipoEtapa = true;
			disabledSubtipoEtapa = true;
			tipoEtapa = getGenericDao().findByPrimaryKey(TipoEtapa.class, TipoEtapa.HOMOLOGACAO_CTC);
			subtipoEtapa = getGenericDao().findByPrimaryKey(SubtipoEtapa.class, SubtipoEtapa.RECONSIDERACAO);
		}
		
		Collections.sort(listaAreaAvaliacao);
		
		return consultar();
	}
	
	/**
	 * Método responsável por iniciar a consulta de Diligências
	 * 
	 * @return
	 * @throws Exception
	 */
	public String iniciarConsultaConsultor() throws Exception{
		reset();
		
		if (!getUsuarioLogado().getConsultor().getAreasAvaliacao().isEmpty()){
			listaAreaAvaliacao = getUsuarioLogado().getConsultor().getAreasAvaliacao();
		} else {
			listaAreaAvaliacao = new ArrayList<AreaAvaliacao>();
		}
		exibirAreaCombo = true;
		
		Collections.sort(listaAreaAvaliacao);
		
		situacoes.add(TipoSituacaoSubDiligencia.AGUARDANDO_DEFINICAO_DATA_VISITA);
		situacoes.add(TipoSituacaoSubDiligencia.AGUARDANDO_RELATORIO_CONSULTOR);
		situacoes.add(TipoSituacaoSubDiligencia.PENDENTE_HOMOLOGACAO_PROREITOR);
		situacoes.add(TipoSituacaoSubDiligencia.PENDENTE_HOMOLOGACAO_COORD_AREA);
		situacoes.add(TipoSituacaoSubDiligencia.RETORNADO_PRO_REITOR);
		
		return consultar();
	}
	
	/**
	 * Método por visualizar as informações referentes a Diligência
	 * 
	 * @param diligencia
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 * @throws IOException
	 * @throws SQLException
	 */
	public String visualizar(AbstractDiligencia diligencia) throws DAOException, ConfiguracaoAmbienteException, IOException, SQLException {
		
		blankPage = getParameterBoolean("blank_page");
		
		recuperarInformacoes(diligencia);
		
		obj = diligencia;
		return redirect(VIEW);
	}
	
	/**
	 * Método responsável por visualizar as Diligências
	 * 
	 * @param diligencia
	 * @param acessoPublico
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 * @throws IOException
	 * @throws SQLException
	 */
	public String visualizar(AbstractDiligencia diligencia,boolean acessoPublico) throws DAOException, ConfiguracaoAmbienteException, IOException, SQLException {
		blankPage = getParameterBoolean("blank_page");
		
		if (acessoPublico){
			recuperarInformacoesPublico(diligencia);
			
			obj = diligencia;
			return redirect(VIEW_PUBLICO);
		} else {
			return visualizar(diligencia);
		}
	}
	
	/**
	 * Método responsável pelas consultas das Diligências
	 * 
	 * @return
	 * @throws Exception
	 */
	public String consultar() throws Exception{
		
		isConsultar = getParameterBoolean("isConsultar");

		if(validateFiltros()) {
			getPaginacao().setPaginaAtual(1);
			carregarDadosListagem();
			
			qteTotalDiligencias = 0;
			if (mapaDiligencias.isEmpty())
				addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			else 
				qteTotalDiligencias = getPaginacao().getTotalRegistros();	
			
		}
		
		return redirect(FORM);
	}

	public boolean validateFiltros() {
		ListaMensagens lista = new ListaMensagens();
		numConsulta = 0;
		numPropostaConsulta = 0;
		anoConsulta = 0;
		anoPropostaConsulta = 0;
		iesConsulta = new ArrayList<Long>();
		tipoConsulta = 0;
		statusConsulta = 0;
		dataInicialConsulta = null;
		dataFinalConsulta = null;
		areaConsulta = 0;
		tipoEtapaConsulta = 0;
		subtipoEtapaConsulta = 0;
		idsAreaSubmissaoConsulta = new ArrayList<>();
		
		if(checkNumeroAno) {
			if(ValidatorUtil.isEmpty(numero))
				ValidatorUtil.validateRequiredFiltroBusca(numero, "Número/Ano", lista);
			else if(ValidatorUtil.isEmpty(ano))
				ValidatorUtil.validateRequiredFiltroBusca(ano, "Número/Ano", lista);
			else {
				numConsulta = numero;
				anoConsulta = ano;
			}
		}
		if(checkNumeroAnoProposta) {
			if(ValidatorUtil.isEmpty(numeroProposta))
				ValidatorUtil.validateRequiredFiltroBusca(numeroProposta, "Número/Ano da proposta", lista);
			else if(ValidatorUtil.isEmpty(anoProposta))
				ValidatorUtil.validateRequiredFiltroBusca(anoProposta, "Número/Ano da proposta", lista);
			else {
				numPropostaConsulta = numeroProposta;
				anoPropostaConsulta = anoProposta;
			}
		}
		
		if(checkIes){
			ValidatorUtil.validateRequiredFiltroBusca(ies, "Instituição de Ensino", lista);
			iesConsulta.add(ies.getId());
		} else {
			if (exibirComboIes)
				iesConsulta = SucupiraUtil.getIdsObjetos(listaIes);
			
		}
		
		
		if(checkTipo) {
			ValidatorUtil.validateRequiredFiltroBusca(tipo, "Tipo de Diligência", lista);
			tipoConsulta = tipo.getId();
		}
		
		
		if(checkStatus){
			ValidatorUtil.validateRequiredFiltroBusca(statusDiligencia, "Status da Diligência", lista);
			statusConsulta = statusDiligencia;
		}
		
		if(checkTipoEtapa){
			ValidatorUtil.validateRequiredFiltroBusca(tipoEtapa, "Tipo de Etapa", lista);
			tipoEtapaConsulta = tipoEtapa.getId();
		}
		
		if(checkSubtipoEtapa){
			ValidatorUtil.validateRequiredFiltroBusca(subtipoEtapa, "Fase da Etapa", lista);
			subtipoEtapaConsulta = subtipoEtapa.getId();
		}
		
		if(checkPeriodo){
			boolean inicialValido = ValidatorUtil.validaDate(dataInicial);
			dataInicial = inicialValido ? dataInicial : null;
			boolean finalValido = ValidatorUtil.validaDate(dataFinal);
			dataFinal = finalValido ? dataFinal : null;
			ValidatorUtil.validaOrdemTemporalDatas(dataInicial, dataFinal, false, "Período", lista);
			ValidatorUtil.validaDatasNoPeriodoInformado(dataInicial, dataFinal, "Período", lista);
			
			dataInicialConsulta = dataInicial;
			dataFinalConsulta = dataFinal;
		}
		
		if (checkArea){
			if (!exibirAreaCombo){
				ValidatorUtil.validateRequiredFiltroBusca(areas, exibeAreaAvaliacaoSubmissao ? "Área de Avaliação da Submissão" : "Área de Avaliação", lista);
			}else{
				ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, exibeAreaAvaliacaoSubmissao ? "Área de Avaliação da Submissão" : "Área de Avaliação", lista);
				areaConsulta = areaAvaliacao.getId();
			}	
		}
		
		if (!lista.isEmpty()){
			addMensagens(lista);
			return false;
		}
		
		return true;
	}

	public List<Long> popularListaArea(){
		List<Long> idsArea = new ArrayList<Long>();
		
		if (exibirAreaCombo){
			if(checkArea){
				idsArea.add(areaConsulta);
			} else {
				for (AreaAvaliacao a : listaAreaAvaliacao)
					idsArea.add(a.getId());
			}
			
		}
		
		if(ValidatorUtil.isNotEmpty(areas)){
			for(AreaAvaliacao a : areas){
				idsArea.add(a.getId());
			}
		}
		
		return idsArea;
	}
	
	@Override
	public void carregarDadosListagem() throws Exception {
		
		List<Long> eventosVisita = null;
		if (getModuloAtual() == Modulo.PORTAL_CONSULTOR)
			eventosVisita = getUsuarioLogado().getConsultor().getEventosSAE();
		
		List<Long> idsArea = new ArrayList<>();
		if (exibeAreaAvaliacaoSubmissao)
			idsAreaSubmissaoConsulta = popularListaArea();
		else
			idsArea = popularListaArea();
		
		mapaDiligencias = getDao(DiligenciaPropostaDao.class).findGeral(numConsulta, anoConsulta, numPropostaConsulta, anoPropostaConsulta, iesConsulta, tipoConsulta, 
				statusConsulta, dataInicialConsulta, dataFinalConsulta, idsArea, idsAreaSubmissaoConsulta, situacoes, null, tipoEtapaConsulta, subtipoEtapaConsulta, eventosVisita, getPaginacao());

		listaInstituicao = new ArrayList<InstituicaoEnsino>();
		listaInstituicao.addAll(mapaDiligencias.keySet());
	}
	
	public long getQtdRespostaDiligenciaCoordArea() {
		try {
			isConsultar = getParameterBoolean("isConsultar");

			if(validateFiltros()) {
				carregarDadosListagem();
			}
			return listaInstituicao.size();
		} catch (Exception e) {
			LOG.error("Erro ao consultar Diligências Coordenador Área: ", e);

		}
		List<Long> idsAreas = SucupiraUtil.getIdsObjetos(getUsuarioLogado().getCoordenadorArea().getAreas());
		situacoes.add(TipoSituacaoSubDiligencia.ENVIADA);
		return getDao(DiligenciaPropostaDao.class).findQtdDiligenciaCoordArea(idsAreas, situacoes, TipoSituacaoSubDiligencia.ENVIADA, TipoSubDiligencia.COMISSAO, null);
	}
	
	public long getQtdChancelaDiligenciaCoordArea() {
		try {
			consultar();
			return listaInstituicao.size();
		} catch (Exception e) {
			LOG.error("Erro ao consultar Diligências: ", e);
		}
		List<Long> idsAreas = SucupiraUtil.getIdsObjetos(getUsuarioLogado().getCoordenadorArea().getAreas());
		situacoes.add(TipoSituacaoSubDiligencia.PENDENTE_HOMOLOGACAO_COORD_AREA);
		return getDao(DiligenciaPropostaDao.class).findQtdDiligenciaCoordArea(idsAreas, situacoes, TipoSituacaoSubDiligencia.PENDENTE_HOMOLOGACAO_COORD_AREA, TipoSubDiligencia.DOCUMENTAL, null);
	}
	
	public long getQtdAnalisaDiligenciaCoordArea() {
		isConsultar = getParameterBoolean("isConsultar");

		if(validateFiltros()) {
			getPaginacao().setPaginaAtual(1);
			try {
				carregarDadosListagem();
			} catch (Exception e) {
				LOG.error("Erro ao consultar Diligências: ", e);
			}
			
			qteTotalDiligencias = 0;
			if (mapaDiligencias.isEmpty())
				addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			else 
				qteTotalDiligencias = getPaginacao().getTotalRegistros();	
			
		}
		return qteTotalDiligencias;
		
//		List<Long> idsAreas = SucupiraUtil.getIdsObjetos(getUsuarioLogado().getCoordenadorArea().getAreas());
//		situacoes.add(TipoSituacaoSubDiligencia.PENDENTE_ANALISE_COORD_AREA);
//		return getDao(DiligenciaPropostaDao.class).findQtdDiligenciaCoordArea(idsAreas, situacoes, TipoSituacaoSubDiligencia.PENDENTE_ANALISE_COORD_AREA, null, Diligencia.EM_PROCESSO_DILIGENCIA);
	}
	
	/**
	 * Método responsável por selecionar uma operação de consulta
	 * 
	 * @param abstractDiligencia
	 * @return
	 * @throws Exception
	 */
	public String selecionaOperacaoConsultador(AbstractDiligencia abstractDiligencia) throws Exception{
		
		recuperarInformacoes(abstractDiligencia);
		
		consultador.setDiligencia(abstractDiligencia);
		return consultador.finalizarOperacaoDiligencia();
	}
	
	/**
	 * Método responsável por recuperar informações referentes as propostas de diligências
	 * 
	 * @param abstractDiligencia
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 * @throws IOException
	 * @throws SQLException
	 */
	private void recuperarInformacoes(AbstractDiligencia abstractDiligencia) throws DAOException, ConfiguracaoAmbienteException, IOException, SQLException{
		Long idDiligencia = abstractDiligencia.getDiligencia().getId();
		abstractDiligencia.setDiligencia(getGenericDao().findByPrimaryKey(Diligencia.class, idDiligencia));
		abstractDiligencia.setSubDiligencias(getDao(SubDiligenciaDao.class).findSubDiligenciaByDiligenciaTipoSubDiligencia(idDiligencia, null, situacoes));
		
		for (SubDiligencia sub : abstractDiligencia.getSubDiligencias()){
			sub.setDocumentos(getGenericDao().findByField(DiligenciaDocumento.class, "subDiligencia.id", sub.getId()));
			sub.setHistorico(getGenericDao().findByField(SituacaoSubDiligencia.class, "subDiligencia.id", sub.getId(),"dataCadastro","DESC"));
			
			recuperarJustificativaSubDiligencia(sub);
		}
		
		if (abstractDiligencia.isDiligenciaProposta()){
			
			Long idProposta = ((DiligenciaProposta) abstractDiligencia).getProposta().getId();
			((DiligenciaProposta) abstractDiligencia).setProposta(getDao(PropostaProgramaDao.class).findProjetadoByPrimaryKey(idProposta));
			((DiligenciaProposta) abstractDiligencia).getProposta().setDocumentos(getGenericDao().findByField(PropostaDocumento.class, "proposta.id", idProposta));
			
			long idIes = ((DiligenciaProposta) abstractDiligencia).getProposta().getIntituicaoEnsino().getInstituicao().getId();
			((DiligenciaProposta) abstractDiligencia).getProposta().getIntituicaoEnsino().setProReitor(getDao(ProReitorDao.class).findByIes(idIes));
		}
		
	}
	
	/**
	 * Método responsável por recuperar informações referentes as propostas de diligências
	 * 
	 * @param abstractDiligencia
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 * @throws IOException
	 * @throws SQLException
	 */
	private void recuperarInformacoesPublico(AbstractDiligencia abstractDiligencia) throws DAOException, ConfiguracaoAmbienteException, IOException, SQLException{
		Long idDiligencia = abstractDiligencia.getDiligencia().getId();
		abstractDiligencia.setDiligencia(getGenericDao().findByPrimaryKey(Diligencia.class, idDiligencia));
		abstractDiligencia.setSubDiligencias(getDao(SubDiligenciaDao.class).findSubDiligenciaByDiligenciaTipoSubDiligencia(idDiligencia, null, situacoes));
		boolean resultadoPublicadoFicha = getDao(FichaAvaliacaoPreenchidaDao.class).existeDataPublicacao(abstractDiligencia.getDiligencia().getFichaAvalPreenchida().getId());
		
		Map<Long, List<SituacaoSubDiligencia>> historicos = getDao(SubDiligenciaDao.class).findHistoricoPublicoByDiligencia(idDiligencia);
		
		for (SubDiligencia sub : abstractDiligencia.getSubDiligencias()){
			List<DiligenciaDocumento> documentos = new ArrayList<DiligenciaDocumento>();
			
			if (resultadoPublicadoFicha == true)
				documentos = getGenericDao().findByField(DiligenciaDocumento.class, "subDiligencia.id", sub.getId());
			else
				documentos = getGenericDao().findByFields(DiligenciaDocumento.class, new String[]{ "subDiligencia.id", "relatorioVisita" }, new Object[]{ sub.getId(), false });
			
			sub.setDocumentos(documentos);
			if (historicos.containsKey(sub.getId()))
				sub.setHistorico(historicos.get(sub.getId()));
			
			recuperarJustificativaSubDiligencia(sub);
		}
		
		if (abstractDiligencia.isDiligenciaProposta()){
			
			Long idProposta = ((DiligenciaProposta) abstractDiligencia).getProposta().getId();
			((DiligenciaProposta) abstractDiligencia).setProposta(getDao(PropostaProgramaDao.class).findProjetadoByPrimaryKey(idProposta));
			((DiligenciaProposta) abstractDiligencia).getProposta().setDocumentos(getGenericDao().findByField(PropostaDocumento.class, "proposta.id", idProposta));
			
			long idIes = ((DiligenciaProposta) abstractDiligencia).getProposta().getIntituicaoEnsino().getInstituicao().getId();
			((DiligenciaProposta) abstractDiligencia).getProposta().getIntituicaoEnsino().setProReitor(getDao(ProReitorDao.class).findByIes(idIes));
		}
		
	}
	
	/**
	 * Método responsável por recuperar as justificativas referentes a sub diligência
	 * 
	 * @param sub
	 * @throws IOException
	 * @throws SQLException
	 */
	private void recuperarJustificativaSubDiligencia(SubDiligencia sub)
			throws IOException, SQLException {
		if (sub.getSituacaoSubDiligencia().getTipo().isDiligenciaAprovada())
			sub.setJustificativa(getDao(SubDiligenciaDao.class).findJustificativaConsultorBySubDiligencia(sub.getId(), TipoSituacaoSubDiligencia.PENDENTE_ANALISE_CAPES));
		else if(sub.getSituacaoSubDiligencia().getTipo().isSolicitacaoRecusadaCoordArea())
			sub.setJustificativa(getDao(SubDiligenciaDao.class).findJustificativaConsultorBySubDiligencia(sub.getId(), TipoSituacaoSubDiligencia.PENDENTE_ANALISE_COORD_AREA));
		else if(sub.getSituacaoSubDiligencia().getTipo().isSolicitacaoRecusadaCapes())
			sub.setJustificativa(getDao(SubDiligenciaDao.class).findJustificativaConsultorBySubDiligencia(sub.getId(), TipoSituacaoSubDiligencia.PENDENTE_ANALISE_CAPES));
		else
			sub.setJustificativa(getDao(SubDiligenciaDao.class).findJustificativaConsultorBySubDiligencia(sub.getId(), null));
	}
	
	/**
	 * Responsável por retornar os tipos de sub diligência
	 * 
	 * @return
	 * @throws DAOException
	 */
	public Collection<SelectItem> getTiposDiligencia() throws DAOException{

		return toSelectItens(getGenericDao().findAll(TipoSubDiligencia.class), "id", "nome");
	}
	
	/**
	 * Retorna o status das Diligências
	 * 
	 * @return
	 */
	public Collection<SelectItem> getListaStatusDiligencia(){
		List<SelectItem> selectItens = new ArrayList<SelectItem>();
		selectItens.add(new SelectItem(Diligencia.EM_PROCESSO_DILIGENCIA, Diligencia.EM_PROCESSO_DILIGENCIA_DESC));
		selectItens.add(new SelectItem(Diligencia.DILIGENCIA_RESPONDIDA_HOMOLOGADA, Diligencia.DILIGENCIA_RESPONDIDA_HOMOLOGADA_DESC));
		selectItens.add(new SelectItem(Diligencia.DILIGENCIA_RESPONDIDA_RECUSADA, Diligencia.DILIGENCIA_RESPONDIDA_RECUSADA_DESC));
		
		return selectItens;
	}
	
	/**
	 * Responsável por retornar as áreas de avaliação em um combo
	 * 
	 * @return
	 */
	public Collection<SelectItem> getAreasCombo(){
		return toSelectItens(listaAreaAvaliacao, "id", "nome");
	}
	
	/**
	 * Responsável por retornar os tipos de etapa
	 * 
	 * @return
	 * @throws DAOException
	 */
	public Collection<SelectItem> getTiposEtapa() throws DAOException{
		if(isConsultar)
			return toSelectItens(getGenericDao().findByField(TipoEtapa.class, "id", TipoEtapa.HOMOLOGACAO_CTC), "id", "nmTipoEtapa");
		else return toSelectItens(getGenericDao().findAll(TipoEtapa.class), "id", "nmTipoEtapa");
	}
	
	/**
	 * Responsável por retornar os tipos de etapa
	 * 
	 * @return
	 * @throws DAOException
	 */
	public Collection<SelectItem> getSubtiposEtapa() throws DAOException{
		return toSelectItens(getGenericDao().findAll(SubtipoEtapa.class), "id", "nmSubtipoEtapa");
	}
	
	/**
	 * Responsável por adicionar uma área de avaliação à lista de áreas consideradas 
	 * na consulta
	 * 
	 * @param e
	 */
	public void addAreaAvaliacao(AjaxBehaviorEvent e){
		if(ValidatorUtil.isEmpty(areaAvaliacao)){
			addMensagemErroAjax("Selecione uma área de avaliação.", e.getComponent().getClientId());
			return;
		}
		
		if(areas.contains(areaAvaliacao)){
			addMensagemErroAjax("Esta área de avaliação já foi adicionada.", e.getComponent().getClientId());
			return;
		}
			
		areas.add(areaAvaliacao);
		areaAvaliacao = new AreaAvaliacao();
		
		if(!checkArea)
			checkArea = true;
	}
	
	/**
	 * Responsável por remover uma área de avaliação da lista de áreas consideradas na consulta
	 */
	public void removerAreaAvaliacao(){
		AreaAvaliacao area = new AreaAvaliacao();
		area.setId(getParameterLong("id_area_avaliacao"));
		areas.remove(area);
		
		if(ValidatorUtil.isEmpty(areas))
			checkArea = false;
	}
	
	/**
	 * Responsável por verificar se o usuário pode visualizar a pessoa que realizou a operação sobre a diligência.
	 */
	public boolean isPermiteVisualizarUsuarioHistorico(){
		if(getModuloAtual() == Modulo.PORTAL_PRO_REITOR)
			return false;
		return true;
	}
	
	/**
	 * Decide se vai mostrar ou não o botão de voltar
	 * @return
	 */
	public boolean isBlankPage(){
		return blankPage;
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

	public void setCheckNumeroAno(boolean checkNumenoAno) {
		this.checkNumeroAno = checkNumenoAno;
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

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public boolean isCheckArea() {
		return checkArea;
	}

	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
	}

	public Map<InstituicaoEnsino, List<AbstractDiligencia>> getMapaDiligencias() {
		return mapaDiligencias;
	}

	public void setMapaDiligencias(Map<InstituicaoEnsino, List<AbstractDiligencia>> mapaDiligencias) {
		this.mapaDiligencias = mapaDiligencias;
	}

	public List<InstituicaoEnsino> getListaInstituicao() {
		return listaInstituicao;
	}

	public void setListaInstituicao(List<InstituicaoEnsino> listaInstituicao) {
		this.listaInstituicao = listaInstituicao;
	}

	public List<Long> getSituacoes() {
		return situacoes;
	}

	public void setSituacoes(List<Long> situacoes) {
		this.situacoes = situacoes;
	}

	public boolean isOperacao() {
		return operacao;
	}

	public void setOperacao(boolean operacao) {
		this.operacao = operacao;
	}

	public String getTextoOperacao() {
		return textoOperacao;
	}

	public void setTextoOperacao(String textoOperacao) {
		this.textoOperacao = textoOperacao;
	}

	public ConsultadorDiligencia getConsultador() {
		return consultador;
	}

	public void setConsultador(ConsultadorDiligencia consultador) {
		this.consultador = consultador;
	}

	public long getTipoSubDiligencia() {
		return tipoSubDiligencia;
	}
	
	/**
	 * Retorna os tipos de Sub Diligência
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

	public boolean isBloquearTipo() {
		return bloquearTipo;
	}

	public void setBloquearTipo(boolean bloquearTipo) {
		this.bloquearTipo = bloquearTipo;
		setCheckTipo(bloquearTipo);
	}
	
	public List<AreaAvaliacao> getAreas() {
		return areas;
	}
	
	public void setAreas(List<AreaAvaliacao> areas) {
		this.areas = areas;
	}
	
	public boolean isExibirAreaCombo() {
		return exibirAreaCombo;
	}
	
	public void setExibirAreaCombo(boolean exibirAreaCombo) {
		this.exibirAreaCombo = exibirAreaCombo;
	}
	
	public boolean isBloquearArea() {
		return bloquearArea;
	}
	
	public void setBloquearArea(boolean bloquearArea) {
		this.bloquearArea = bloquearArea;
	}
	
	public List<AreaAvaliacao> getListaAreaAvaliacao() {
		return listaAreaAvaliacao;
	}
	
	public void setListaAreaAvaliacao(List<AreaAvaliacao> listaAreaAvaliacao) {
		this.listaAreaAvaliacao = listaAreaAvaliacao;
	}
	
	/**
	 *Retorna o combo com as instituições disponíveis
	 *
	 * @return
	 */
	public List<SelectItem> getComboIes() {
		return toSelectItens(listaIes, "id", "nmPessoa");
	}
	
	public boolean isExibirComboIes() {
		return exibirComboIes;
	}
	
	public void setExibirComboIes(boolean exibirComboIes) {
		this.exibirComboIes = exibirComboIes;
	}
	
	public List<InstituicaoEnsino> getListaIes() {
		return listaIes;
	}
	
	public void setListaIes(List<InstituicaoEnsino> listaIes) {
		this.listaIes = listaIes;
	}
	
	public boolean isDisabledIes() {
		return disabledIes;
	}
	
	public void setDisabledIes(boolean disabledIes) {
		this.disabledIes = disabledIes;
	}
	
	public TipoEtapa getTipoEtapa() {
		return tipoEtapa;
	}
	
	public void setTipoEtapa(TipoEtapa tipoEtapa) {
		this.tipoEtapa = tipoEtapa;
	}
	
	public boolean isCheckTipoEtapa() {
		return checkTipoEtapa;
	}
	
	public void setCheckTipoEtapa(boolean checkTipoEtapa) {
		this.checkTipoEtapa = checkTipoEtapa;
	}
	
	public boolean isDisabledTipoEtapa() {
		return disabledTipoEtapa;
	}
	
	public void setDisabledTipoEtapa(boolean disabledTipoEtapa) {
		this.disabledTipoEtapa = disabledTipoEtapa;
	}
	
	public int getQteTotalDiligencias() {
		return qteTotalDiligencias;
	}
	public void setQteTotalDiligencias(int qteTotalDiligencias) {
		this.qteTotalDiligencias = qteTotalDiligencias;
	}
	public boolean isCheckNumeroAnoProposta() {
		return checkNumeroAnoProposta;
	}
	public void setCheckNumeroAnoProposta(boolean checkNumeroAnoProposta) {
		this.checkNumeroAnoProposta = checkNumeroAnoProposta;
	}
	public long getNumeroProposta() {
		return numeroProposta;
	}
	public void setNumeroProposta(long numeroProposta) {
		this.numeroProposta = numeroProposta;
	}
	public long getAnoProposta() {
		return anoProposta;
	}
	public void setAnoProposta(long anoProposta) {
		this.anoProposta = anoProposta;
	}
	public boolean isDisabledStatus() {
		return disabledStatus;
	}
	public void setDisabledStatus(boolean disabledStatus) {
		this.disabledStatus = disabledStatus;
	}

	public long getNumConsulta() {
		return numConsulta;
	}

	public long getNumPropostaConsulta() {
		return numPropostaConsulta;
	}

	public long getAnoConsulta() {
		return anoConsulta;
	}

	public long getAnoPropostaConsulta() {
		return anoPropostaConsulta;
	}

	public List<Long> getIesConsulta() {
		return iesConsulta;
	}

	public long getTipoConsulta() {
		return tipoConsulta;
	}

	public long getStatusConsulta() {
		return statusConsulta;
	}

	public Date getDataInicialConsulta() {
		return dataInicialConsulta;
	}

	public Date getDataFinalConsulta() {
		return dataFinalConsulta;
	}

	public long getAreaConsulta() {
		return areaConsulta;
	}

	public long getTipoEtapaConsulta() {
		return tipoEtapaConsulta;
	}

	public boolean isExibeAreaAvaliacaoSubmissao() {
		return exibeAreaAvaliacaoSubmissao;
	}

	public void setExibeAreaAvaliacaoSubmissao(boolean exibeAreaAvaliacaoSubmissao) {
		this.exibeAreaAvaliacaoSubmissao = exibeAreaAvaliacaoSubmissao;
	}

	public boolean isCheckSubtipoEtapa() {
		return checkSubtipoEtapa;
	}

	public void setCheckSubtipoEtapa(boolean checkSubtipoEtapa) {
		this.checkSubtipoEtapa = checkSubtipoEtapa;
	}

	public boolean isDisabledSubtipoEtapa() {
		return disabledSubtipoEtapa;
	}

	public void setDisabledSubtipoEtapa(boolean disabledSubtipoEtapa) {
		this.disabledSubtipoEtapa = disabledSubtipoEtapa;
	}

	public SubtipoEtapa getSubtipoEtapa() {
		return subtipoEtapa;
	}

	public void setSubtipoEtapa(SubtipoEtapa subtipoEtapa) {
		this.subtipoEtapa = subtipoEtapa;
	}

	public long getSubtipoEtapaConsulta() {
		return subtipoEtapaConsulta;
	}

	public void setSubtipoEtapaConsulta(long subtipoEtapaConsulta) {
		this.subtipoEtapaConsulta = subtipoEtapaConsulta;
	}
	
}
