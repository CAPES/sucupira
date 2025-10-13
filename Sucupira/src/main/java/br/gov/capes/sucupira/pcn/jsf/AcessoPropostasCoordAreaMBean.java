package br.gov.capes.sucupira.pcn.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CollectionUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dao.CoordenacaoAreaDao;
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sae.dao.ConsultasSAEDao;
import br.gov.capes.sae.dominio.EventoSAE;
import br.gov.capes.sucupira.avaliacao.dao.EtapaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoComissaoHelper;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.pcn.dao.AcessoPropostasCoordAreaDao;
import br.gov.capes.sucupira.pcn.dao.PropostaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.pcn.dominio.AcessoPropostasCoordArea;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorAcessoPropostasCoordArea;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

/**
 * Responsável por dar permissão de visualização às propostas de novos cursos ao 
 * coordenador de área
 *
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class AcessoPropostasCoordAreaMBean extends SucupiraMBean<PropostaPrograma> implements ConsultadorProposta{
	
	private static final String TRANSACAO = "cursosNovos_acessoPropostasCoordArea_gerenciar";
	
	private final static String CONSULTA_AREAS = "/cursos_novos/permissaoCoordArea/consultaAreasAvaliacao";
	
	private final static String CONSULTA_PROPOSTAS = "/cursos_novos/permissaoCoordArea/consultaPropostasArea";
	
	private final static String CONSULTA_EVENTO_SAE = "/cursos_novos/permissaoCoordArea/consultaEventosSAE";
	
	private final static String FORM = "/cursos_novos/permissaoCoordArea/formPermissaoCoordArea";
	
	/** Realiza as validações de regra de negócio referentes ao acesso de proposta pelo
	 * coordenador de área */
	@EJB
	private ProcessadorAcessoPropostasCoordArea processador;
	
	/** Responsável pelas consulta geral referente ao coordenador */
	@Inject
	private ConsultadorPropostaMBean consultador;
	
	/** Indica se a consulta é pela área de avaliação */
	private boolean checkAreaAvaliacao;
	
	/** Armazena a área de avaliação utilizada na consulta */
	private AreaAvaliacao areaAvaliacao;
	
	private TipoEtapa tipoEtapa;
	
	/** Indica as áreas de avaliação encontradas na consulta */
	private List<AreaAvaliacao> areas;
	
	/** Indica a área de avaliação que foi selecionada para permitir o acesso */
	private AreaAvaliacao areaSelecionada;
	
	/** Indica a data inicial de acesso do coordenador de área */
	private Date dataInicial;
	
	/** Indica a data final de acesso do coordenador de área */
	private Date dataFinal;
	
	/** Indica o nome do coordenador de área de avaliação da área selecionada */
	private String nomeCoordenadorArea;
	
	/** Responsável por armazenar as propostas que foram marcadas no procedimento de cadastro da clientela*/
	private Map<PropostaPrograma, Boolean> checkedPropostas;
	
	/** Indica as propostas de uma área de avaliação */
	private Map<InstituicaoEnsino, List<PropostaPrograma>> propostas;
	
	/** Indica as propostas de uma área de avaliação */
	private List<PropostaPrograma> propostasPermitidas;
	
	/** Indica que todas as propostas devem ser marcadas, caso seja true */
	private boolean marcarTodas;
	
	/** Indica que todas as propostas permitidas devem ser marcadas, caso seja true */
	private boolean marcarTodasPermitidas;
	
	/** Indica qual tipo de acesso será manipulado: coordenador ou comissão */
	private long tipoAcesso;
	
	private String titulo;
	
	private long tipoComissao;
	
	private EventoSAE eventoSAE;
	
	private List<EventoSAE> listaEventoSAE;
	
	private List<RelacionamentoPessoa> listaConsultores;
	
	private long[] etapasDisponiveis;
	
	/**
	 * Construtor padrão
	 */
	public AcessoPropostasCoordAreaMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		obj = new PropostaPrograma();
		
		checkAreaAvaliacao = false;
		areaAvaliacao = new AreaAvaliacao();
		tipoEtapa = new TipoEtapa();
		areas = new ArrayList<AreaAvaliacao>();
				
		dataInicial = null;
		dataFinal = null;
		nomeCoordenadorArea = null;
		
		marcarTodas = false;
		marcarTodasPermitidas = false;
		checkedPropostas = new HashMap<PropostaPrograma, Boolean>();
		
		propostasPermitidas = new ArrayList<PropostaPrograma>();
		
		tipoComissao = 0;
		eventoSAE = new EventoSAE();
		listaEventoSAE = new ArrayList<EventoSAE>();
		listaConsultores = new ArrayList<RelacionamentoPessoa>();
	}
	
	/**
	 * Responsável por iniciar o caso de uso de permissão do coordenador de área
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String iniciarAcessoCoordenador() throws DAOException{
		reset();
		titulo = "Manutenção do Acesso às Propostas para Coordenador de Área";
		tipoAcesso = AcessoPropostasCoordArea.ACESSO_COORDENADOR_AREA;
		etapasDisponiveis = new long[]{TipoEtapa.AVALIACAO,TipoEtapa.TRIAGEM, TipoEtapa.RECONSIDERACAO};
		List<TipoEtapa> listaEtapas = getDao(EtapaAvaliacaoDao.class).findVigentesByTipoEtapa(etapasDisponiveis, TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS);
		if (ValidatorUtil.isNotEmpty(listaEtapas))
			tipoEtapa.setId(listaEtapas.get(0).getId());
		return consultarAreas();
	}
	
	/**
	 * Responsável por iniciar o caso de uso de permissão da comissão
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String iniciarAcessoComissao() throws DAOException{
		reset();
		titulo = "Manutenção do Acesso às Propostas para a Comissão";
		tipoAcesso = AcessoPropostasCoordArea.ACESSO_COMISSAO;
		etapasDisponiveis = new long[]{TipoEtapa.AVALIACAO,TipoEtapa.TRIAGEM, TipoEtapa.RECONSIDERACAO};
		List<TipoEtapa> listaEtapas = getDao(EtapaAvaliacaoDao.class).findVigentesByTipoEtapa(etapasDisponiveis, TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS);
		if (ValidatorUtil.isNotEmpty(listaEtapas))
			tipoEtapa.setId(listaEtapas.get(0).getId());
		return consultarAreas();
	}
	
	/**
	 * Responsável por inicializar todos os filtros da consulta
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 * 
	 * @throws Exception 
	 */
	private void inicializarFiltrosConsulta() throws DAOException{
		consultador.reset();
		
		consultador.setConsultador(this);
		consultador.setUtilizarAddSituacao(true);
		consultador.setPaginarConsulta(false);
		
		if(isCoordenadorArea()){
			consultador.setPaginarConsulta(true);
			if(!getUsuarioLogado().getCoordenadorArea().isCoordenaVariasAreas()){
				consultador.setCheckAreaAvaliacao(true);
				consultador.setDisabledArea(true);
			}
			if(getUsuarioLogado().getCoordenadorArea().isCoordenaVariasAreas()){
				consultador.setAreas(getUsuarioLogado().getCoordenadorArea().getAreas());
				setAreas(CollectionUtil.toList(getUsuarioLogado().getCoordenadorArea().getAreas()));
			}else{
				consultador.setAreaAvaliacao(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao());
			}
		}
		else if(isConsultorArea()){
			consultador.setAreas(getUsuarioLogado().getConsultor().getAreasAvaliacao());
			setAreas(CollectionUtil.toList(getUsuarioLogado().getConsultor().getAreasAvaliacao()));
			if(consultador.getAreas().size() == 1){
				consultador.setCheckAreaAvaliacao(true);
				consultador.setDisabledArea(true);
				consultador.setAreaAvaliacao(consultador.getAreas().iterator().next());
			}
			if(isAcessoComissao()){
				consultador.setSomentePropostaComAcessoPermitido(true);
				consultador.setIdTipoEtapaAcesso(tipoEtapa.getId());
				consultador.setIdTipoAcesso(tipoAcesso);
				consultador.setPaginarConsulta(true);
				
				List<EventoSAE> eventosSae = getDao(ConsultasSAEDao.class).findEventosByPessoa(getUsuarioLogado().getId(), true);
				if(ValidatorUtil.isNotEmpty(eventosSae)){
					consultador.setIdsEventosAcesso(SucupiraUtil.getIdsObjetos(eventosSae, "id"));
				}
			}
		}
		else{
			consultador.setAreaAvaliacao(areaSelecionada);
			consultador.setIdsEventosAcesso(Arrays.asList(eventoSAE.getId()));
			consultador.setCheckAreaAvaliacao(true);
			consultador.setDisabledArea(true);
			consultador.setTiposSituacoes(buildListaTipoSituacaoProposta(tipoEtapa));
			consultador.setPaginarConsulta(false);
		}
		
	}

	/**
	 * Controi o a lista de TipoSituacaoProposta de acordo com o TipoEtapa
	 * @param tipoEtapa
	 * @return
	 */
	private List<TipoSituacaoProposta> buildListaTipoSituacaoProposta(TipoEtapa tipoEtapa) {
		List<TipoSituacaoProposta> tipos = new ArrayList<TipoSituacaoProposta>();
		if(tipoEtapa.getId() == TipoEtapa.AVALIACAO){
			tipos.add(new TipoSituacaoProposta(TipoSituacaoProposta.ENVIADA,TipoSituacaoProposta.ENVIADA_DESC));
			tipos.add(new TipoSituacaoProposta(TipoSituacaoProposta.HOMOLOGADA_PRO_REITOR,TipoSituacaoProposta.HOMOLOGADA_PRO_REITOR_DESC));
			tipos.add(new TipoSituacaoProposta(TipoSituacaoProposta.VALIDADO_TECNICAMENTE,TipoSituacaoProposta.VALIDADO_TECNICAMENTE_DESC));
			tipos.add(new TipoSituacaoProposta(TipoSituacaoProposta.VALIDADO_TECNICAMENTE_PENDENCIAS,TipoSituacaoProposta.VALIDADO_TECNICAMENTE_PENDENCIAS_DESC));
			tipos.add(new TipoSituacaoProposta(TipoSituacaoProposta.EM_ANALISE_MERITO, TipoSituacaoProposta.EM_ANALISE_MERITO_DESC));
			tipos.add(new TipoSituacaoProposta(TipoSituacaoProposta.PENDENTE_ENQUADRAMENTO_AREA, TipoSituacaoProposta.PENDENTE_ENQUADRAMENTO_AREA_DESC));
			tipos.add(new TipoSituacaoProposta(TipoSituacaoProposta.ENQUADRAMENTO_REALIZADO, TipoSituacaoProposta.ENQUADRAMENTO_REALIZADO_DESC));
			tipos.add(new TipoSituacaoProposta(TipoSituacaoProposta.PENDENTE_ANALISE_MERITO_APOS_DILIGENCIA, TipoSituacaoProposta.PENDENTE_ANALISE_MERITO_APOS_DILIGENCIA_DESC));
			tipos.add(new TipoSituacaoProposta(TipoSituacaoProposta.ANALISADA_MUDANCA_AREA_AVALIACAO, TipoSituacaoProposta.ANALISADA_MUDANCA_AREA_AVALIACAO_DESC));
			tipos.add(new TipoSituacaoProposta(TipoSituacaoProposta.PENDENTE_ANALISE_MERITO, TipoSituacaoProposta.PENDENTE_ANALISE_MERITO_DESC));

		}else if(tipoEtapa.getId() == TipoEtapa.TRIAGEM){ 
			tipos.add(new TipoSituacaoProposta(TipoSituacaoProposta.VALIDADO_TECNICAMENTE, TipoSituacaoProposta.VALIDADO_TECNICAMENTE_DESC));
			tipos.add(new TipoSituacaoProposta(TipoSituacaoProposta.VALIDADO_TECNICAMENTE_PENDENCIAS, TipoSituacaoProposta.VALIDADO_TECNICAMENTE_PENDENCIAS_DESC));
			tipos.add(new TipoSituacaoProposta(TipoSituacaoProposta.PENDENTE_ENQUADRAMENTO_AREA, TipoSituacaoProposta.PENDENTE_ENQUADRAMENTO_AREA_DESC));
			tipos.add(new TipoSituacaoProposta(TipoSituacaoProposta.ENQUADRAMENTO_REALIZADO, TipoSituacaoProposta.ENQUADRAMENTO_REALIZADO_DESC));
		} else if (tipoEtapa.isReconsideracao()) {
			tipos.add(new TipoSituacaoProposta(TipoSituacaoProposta.ANALISADA_RECONSIDERACAO_PRO_REITORIA, TipoSituacaoProposta.ANALISADA_RECONSIDERACAO_PRO_REITORIA_DESC));
			tipos.add(new TipoSituacaoProposta(TipoSituacaoProposta.PENDENTE_AVALIACAO_RECONSIDERACAO, TipoSituacaoProposta.PENDENTE_AVALIACAO_RECONSIDERACAO_DESC));
			tipos.add(new TipoSituacaoProposta(TipoSituacaoProposta.ANALISADA_COORDENACAO_AREA_REAVALIACAO_RECONSIDERACAO, TipoSituacaoProposta.ANALISADA_COORDENACAO_AREA_REAVALIACAO_RECONSIDERACAO_DESC));
		}
		return tipos;
	}
	
	public String consultaPropostasPorEvento() throws DAOException, SQLException{
		inicializarFiltrosConsulta();
		//consultador.setSomentePropostaComAcessoPermitido(true);
		//consultador.setIdsEventosAcesso(Arrays.asList(eventoSAE.getId()));
		
		try {
			consultador.consultar();
		} catch (ConfiguracaoAmbienteException | IOException e) {
			e.printStackTrace();
		}
		
		List<Long> idArea = new ArrayList<Long>();
		idArea.add(areaSelecionada.getId());
		propostasPermitidas = getDao(AcessoPropostasCoordAreaDao.class).findPropostasPermitidas(idArea, tipoEtapa.getId(), tipoAcesso, Arrays.asList(eventoSAE.getId()));
		
		Map<PropostaPrograma, PropostaInstituicaoEnsino> mapaIes = new HashMap<PropostaPrograma, PropostaInstituicaoEnsino>();
		if (!ValidatorUtil.isEmpty(propostasPermitidas))
			 mapaIes = getDao(PropostaInstituicaoEnsinoDao.class).findPrincipalByPropostas(SucupiraUtil.getIdsObjetos(propostasPermitidas));
		
		List<PropostaPrograma> propostas = new ArrayList<PropostaPrograma>();
		int qntPropostas = 0;
		for(List<PropostaPrograma> lista : consultador.getMapaPropostas().values()){
			
			for (PropostaPrograma p : propostasPermitidas){
				if (ValidatorUtil.isEmpty(p.getIntituicaoEnsino()) && mapaIes.containsKey(p))
					p.setIntituicaoEnsino(mapaIes.get(p));
					
				if (lista.contains(p))
					lista.remove(p);
			}
			
			qntPropostas += lista.size();
			propostas.addAll(lista);
		}
		consultador.setQteTotalPropostas(qntPropostas);
		if (qntPropostas == 0)
			consultador.setMapaPropostas(new HashMap<InstituicaoEnsino, List<PropostaPrograma>>());
		
		propostas.addAll(propostasPermitidas);

		inicializaCheckedPropostas(propostas);
		
		if(!propostasPermitidas.isEmpty()){
			
			for(PropostaPrograma prop : propostas){
				if(propostasPermitidas.contains(prop))
					checkedPropostas.put(prop, true);
			}
		}
		
		return redirect(CONSULTA_PROPOSTAS);
	}
	
	@Override
	public String iniciarConsulta() throws DAOException, SQLException {
		inicializarFiltrosConsulta();
		
		try {
			consultador.consultar();
		} catch (ConfiguracaoAmbienteException | IOException e) {
			e.printStackTrace();
		}
		
		return redirect(CONSULTA_PROPOSTAS);
	}
	
	@Override
	public void recuperarDadosProposta() throws DAOException {
		
	}

	@Override
	public String finalizarConsulta() throws ArqException {
		return null;
	}
	
	/**
	 * Responsável por consultar as áreas de avaliação
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String consultarAreas() throws DAOException{
		checkTransacao(TRANSACAO);
		
		Long idAreaAvaliacao = null;
		
		erros = new ListaMensagens();
		
		if(checkAreaAvaliacao){
			ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", erros);
			idAreaAvaliacao = areaAvaliacao.getId();
		}
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return null;
		}
		
		if(ValidatorUtil.isNotEmpty(tipoEtapa.getId()))
			areas = getDao(AreaAvaliacaoDao.class).findVinculadasProposta(idAreaAvaliacao, false, getSituacoesPropostaAcesso());
			
		if(ValidatorUtil.isEmpty(areas))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(CONSULTA_AREAS);
	}
	
	/**
	 * Responsável por selecionar uma área de avaliação para dar permissão às propostas 
	 * pro coordenador
	 * 
	 * @param area
	 * @return
	 * @throws Exception 
	 */
	public String selecionarArea(AreaAvaliacao area) throws Exception{
		if(!validate())
			return null;
		
		areaSelecionada = getGenericDao().findByPrimaryKey(area);
		tipoEtapa = getGenericDao().findByPrimaryKey(tipoEtapa);
		
		iniciarConsulta();
		
		if(consultador.getMapaPropostas().isEmpty())
			return consultarAreas();
		
		nomeCoordenadorArea = getDao(CoordenacaoAreaDao.class).findNomeByArea(areaSelecionada.getId());
		
		List<Long> idArea = new ArrayList<Long>();
		idArea.add(areaSelecionada.getId());
		
		List<Long> eventos = new ArrayList<Long>();
		if (isAcessoComissao())
			eventos = SucupiraUtil.getIdsObjetos(getDao(ConsultasSAEDao.class).findEventosByPessoa(getUsuarioLogado().getId(), true),"id");
		
		propostasPermitidas = getDao(AcessoPropostasCoordAreaDao.class).findPropostasPermitidas(idArea, tipoEtapa.getId(), tipoAcesso, eventos);

		Map<PropostaPrograma, PropostaInstituicaoEnsino> mapaIes = new HashMap<PropostaPrograma, PropostaInstituicaoEnsino>();
		if (!ValidatorUtil.isEmpty(propostasPermitidas))
			 mapaIes = getDao(PropostaInstituicaoEnsinoDao.class).findPrincipalByPropostas(SucupiraUtil.getIdsObjetos(propostasPermitidas));
		
		List<PropostaPrograma> propostas = new ArrayList<PropostaPrograma>();
		int qntPropostas = 0;
		for(List<PropostaPrograma> lista : consultador.getMapaPropostas().values()){
			
			for (PropostaPrograma p : propostasPermitidas){
				if (ValidatorUtil.isEmpty(p.getIntituicaoEnsino()) && mapaIes.containsKey(p))
					p.setIntituicaoEnsino(mapaIes.get(p));
					
				if (lista.contains(p))
					lista.remove(p);
			}
			
			qntPropostas += lista.size();
			propostas.addAll(lista);
		}
		consultador.setQteTotalPropostas(qntPropostas);
		if (qntPropostas == 0)
			consultador.setMapaPropostas(new HashMap<InstituicaoEnsino, List<PropostaPrograma>>());
		
		propostas.addAll(propostasPermitidas);

		inicializaCheckedPropostas(propostas);
		
		if(propostasPermitidas.isEmpty()){
			marcarTodasPermitidas = true;
			for(PropostaPrograma prop : propostas)
				checkedPropostas.put(prop, true);
		}else{
			
			for(PropostaPrograma prop : propostas){
				if(propostasPermitidas.contains(prop))
					checkedPropostas.put(prop, true);
			}
		}
		
		if(isAcessoCoordenadorArea())
			return redirect(CONSULTA_PROPOSTAS);
		
		return redirect(CONSULTA_EVENTO_SAE);
	}

	/**
	 * Inicia a consulta de propostas
	 * 
	 * @param propostas
	 */
	private void inicializaCheckedPropostas(List<PropostaPrograma> propostas){
		checkedPropostas = new HashMap<PropostaPrograma, Boolean>();
		for(PropostaPrograma prop : propostas)
			checkedPropostas.put(prop, false);
	}
	
	/**
	 * Retorna para a consulta de propostas
	 * 
	 * @return
	 */
	public String voltarPropostas(){
		return redirect(CONSULTA_PROPOSTAS);
	}
	
	public String isCoordenadorArea(long idPessoa){

		if (ValidatorUtil.isNotEmpty(areaSelecionada.getAdjunto()) && areaSelecionada.getAdjunto().getId() == idPessoa)
			return " (Coordenador Adjunto de Programas Acadêmicos)";
		if (ValidatorUtil.isNotEmpty(areaSelecionada.getCoordenador()) && areaSelecionada.getCoordenador().getId() == idPessoa)
			return " (Coordenador de Área)";
		if (ValidatorUtil.isNotEmpty(areaSelecionada.getAdjuntoProfissional()) && areaSelecionada.getAdjuntoProfissional().getId() == idPessoa)
			return " (Coordenador Adjunto de Programas Profissionais)";
		
		return null;
		
	}
	
	/**
	 * Responsável por marcar as propostas que terão permissão de visualização
	 * 
	 * @param e
	 */
	public void marcarPropostas(ValueChangeEvent e){
		marcarTodas = (boolean) e.getNewValue();
		if (marcarTodas){
			for(List<PropostaPrograma> props : consultador.getMapaPropostas().values()){
				for(PropostaPrograma prop : props){
					checkedPropostas.put(prop, Boolean.TRUE);
				}
			}
		} else {
			for(List<PropostaPrograma> props : consultador.getMapaPropostas().values()){
				for(PropostaPrograma prop : props){
					checkedPropostas.put(prop, Boolean.FALSE);
				}
			}
		}	
	}
	
	
	/**
	 * Responsável por marcar as propostas que terão permissão de visualização
	 * 
	 * @param e
	 */
	public void marcarPropostasPermitidas(ValueChangeEvent e){
		marcarTodasPermitidas = (boolean) e.getNewValue();
		if (marcarTodasPermitidas){
			for(PropostaPrograma prop : propostasPermitidas){
				checkedPropostas.put(prop, Boolean.TRUE);
			}
		} else {

			for(PropostaPrograma prop : propostasPermitidas){
				checkedPropostas.put(prop, Boolean.FALSE);
			}

		}	
	}
	
	public void selecionaTipoComissao(ValueChangeEvent e) throws DAOException, ConfiguracaoAmbienteException{
		tipoComissao = (Long) e.getNewValue();
		eventoSAE = new EventoSAE();
		listaConsultores = new ArrayList<RelacionamentoPessoa>();
		if (tipoComissao != 0){
			listaEventoSAE = getDao(ConsultasSAEDao.class).findEvetosSAEByAreaAvaliacaoTipoComissao(areaSelecionada.getId(), tipoComissao, false);
		} else {
			listaEventoSAE = new ArrayList<EventoSAE>();
		}
	}
	
	public void selecionaEventoSAE(ValueChangeEvent e) throws DAOException, ConfiguracaoAmbienteException{
		long idEventoSAE = (Long) e.getNewValue();
		listaConsultores = new ArrayList<RelacionamentoPessoa>();
		if (idEventoSAE != 0){
			eventoSAE.setId(idEventoSAE);
			eventoSAE.setNmEvento(getDao(ConsultasSAEDao.class).findNomeEventoByEventoSAE(idEventoSAE));
			
			List<PessoaFisica> consultoresSae = getDao(ConsultasSAEDao.class).findConsultoresByIdEvento(idEventoSAE);
			
			if (ValidatorUtil.isNotEmpty(consultoresSae))
				listaConsultores = getDao(RelacionamentoPessoaDao.class).findMaisRecenteByPessoasTipoSubPapelTipoSuperPapelTipoRelacionamento(SucupiraUtil.getIdsObjetos(consultoresSae),TipoPapelPessoa.CONSULTOR,TipoPapelPessoa.REFERENCIA_CONSULTOR,TipoRelacionamentoPessoa.CONSULTORIA);
			
			
		} else {
			eventoSAE = new EventoSAE();
		}
	}
	
	private boolean validarEvento(){
		
		erros = new ListaMensagens();
		
		if (!isAcessoCoordenadorArea())
			ValidatorUtil.validateRequired(eventoSAE, "Evento Associado", erros);
		
		if (!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		
		return true;
	}
	
	/**
	 * Responsável por inicializar o cadastro de proposta
	 * 
	 * @return
	 */
	public String preCadastrar(){
		checkTransacao(TRANSACAO);
		
		if(!validarEvento())
			return null;
		
		iniciarOperacao();
		
		propostas = new HashMap<InstituicaoEnsino, List<PropostaPrograma>>();
		
		for(PropostaPrograma p : checkedPropostas.keySet()){
			if(checkedPropostas.get(p)){
				if(!propostas.containsKey(p.getIntituicaoEnsino().getInstituicao()))
					propostas.put(p.getIntituicaoEnsino().getInstituicao(), new ArrayList<PropostaPrograma>());
				if(!propostas.get(p.getIntituicaoEnsino().getInstituicao()).contains(p))
					propostas.get(p.getIntituicaoEnsino().getInstituicao()).add(p);
				
			}
		}
		
		return redirect(FORM);
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	public boolean validate(){
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(tipoEtapa, "Etapa de Avaliação", erros);
		ValidatorUtil.validateCampoDate(dataInicial, "Período Inicial do Acesso", erros);
		
		if(dataInicial != null && dataInicial.equals(CalendarUtil.criarData("01/01/1900")))
			dataInicial = null;
		
		if(dataInicial != null && dataFinal != null){
			ValidatorUtil.validaDatasNoPeriodoInformado(dataInicial, dataFinal, "Período do Acesso", erros);
			ValidatorUtil.validaOrdemTemporalDatas(dataInicial, dataFinal, false, "Período do Acesso", erros);
		}
		
		if(!erros.isEmpty())
			addMensagens(erros);
		
		return erros.isEmpty();
	}
	
	/**
	 * Responsável por dar permissão de visualização às propostas ao coordenador de área
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String cadastrar() throws DAOException{
		checkTransacao(TRANSACAO);
		
		if (isAcessoCoordenadorArea())
			eventoSAE = null;
		
		processador.cadastrar(dataInicial, dataFinal, areaSelecionada, tipoEtapa, tipoAcesso, checkedPropostas, eventoSAE);
		
		addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Permissão");
		
		finalizarOperacao();
		
		if (tipoAcesso == AcessoPropostasCoordArea.ACESSO_COMISSAO)
			return iniciarAcessoComissao();
		else if (tipoAcesso == AcessoPropostasCoordArea.ACESSO_COORDENADOR_AREA)
			return iniciarAcessoCoordenador();
		
		addMensagemAviso("Não foi possível identificar o tipo de acesso selecionado. Por favor, execute o procedimento novamente.");
		return cancelar();
	}
	
	/**
	 * Responsável por redirecionar para a página de consulta das propostas do 
	 * coordenador de área
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String iniciarConsultaPropostasAvaliacaoCoordArea() throws Exception{
		reset();
		tipoAcesso = AcessoPropostasCoordArea.ACESSO_COORDENADOR_AREA;
		tipoEtapa.setId(TipoEtapa.AVALIACAO);
		inicializarFiltrosConsulta();
		consultarPropostas();
		return redirect(CONSULTA_PROPOSTAS);
	}
	
	public String iniciarConsultaPropostasReconsideracaoCoordArea() throws Exception{
		reset();
		tipoAcesso = AcessoPropostasCoordArea.ACESSO_COORDENADOR_AREA;
		tipoEtapa.setId(TipoEtapa.RECONSIDERACAO);
		inicializarFiltrosConsulta();
		consultarPropostas();
		return redirect(CONSULTA_PROPOSTAS);
	}
	
	/**
	 * Responsável por inicializar a consulta de propostas de triagem pelo coordenador
	 * de área 
	 * 
	 * @return
	 * @throws Exception
	 */
	public String iniciarConsultaPropostasTriagemCoordArea() throws Exception{
		reset();
		tipoAcesso = AcessoPropostasCoordArea.ACESSO_COORDENADOR_AREA;
		tipoEtapa.setId(TipoEtapa.TRIAGEM);
		inicializarFiltrosConsulta();
		consultarPropostas();
		return redirect(CONSULTA_PROPOSTAS);
	}
	
	/**
	 * Responsável por redirecionar para a página de consulta das propostas do 
	 * consultor
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String iniciarConsultaPropostasComissao() throws Exception{
		reset();
		tipoAcesso = AcessoPropostasCoordArea.ACESSO_COMISSAO;
		tipoEtapa.setId(TipoEtapa.AVALIACAO);
		inicializarFiltrosConsulta();
		consultarPropostas();
		return redirect(CONSULTA_PROPOSTAS);
	}
	
	public String iniciarConsultaPropostasTriagemComissao() throws Exception{
		reset();
		tipoAcesso = AcessoPropostasCoordArea.ACESSO_COMISSAO;
		tipoEtapa.setId(TipoEtapa.TRIAGEM);
		inicializarFiltrosConsulta();
		consultarPropostas();
		return redirect(CONSULTA_PROPOSTAS);
	}
	
	public String iniciarConsultaPropostasReconsideracaoComissao() throws Exception{
		reset();
		tipoAcesso = AcessoPropostasCoordArea.ACESSO_COMISSAO;
		tipoEtapa.setId(TipoEtapa.RECONSIDERACAO);
		inicializarFiltrosConsulta();
		consultarPropostas();
		return redirect(CONSULTA_PROPOSTAS);
	}
	
	/**
	 * Responsável por realizar a consulta das propostas do coordenador de área
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String consultarPropostas() throws Exception{
		
		consultador.consultar();
		
		if(ValidatorUtil.isNotEmpty(consultador.getMapaPropostas())){
		
			if(!isCoordenadorAreaOuConsultorArea()){
				int qntPropostas = 0;
				for(List<PropostaPrograma> lista : consultador.getMapaPropostas().values()){
					for (PropostaPrograma p : propostasPermitidas){
						if (lista.contains(p)){
							lista.remove(p);
						}
					}
					qntPropostas += lista.size();
				}
				if (qntPropostas == 0){
					consultador.setMapaPropostas(new HashMap<InstituicaoEnsino, List<PropostaPrograma>>());
				}
				consultador.setQteTotalPropostas(qntPropostas);
			}
			
		}
		
		return redirect(CONSULTA_PROPOSTAS);
	}
	
	public String consultarEventosSAE(){
		
		eventoSAE = new EventoSAE();
		listaEventoSAE = new ArrayList<EventoSAE>();
		listaConsultores = new ArrayList<RelacionamentoPessoa>();
		
		return redirect(CONSULTA_EVENTO_SAE);
	}
	
	
	public String ConsultarPropostas(){
		eventoSAE = new EventoSAE();
		listaEventoSAE = new ArrayList<EventoSAE>();
		listaConsultores = new ArrayList<RelacionamentoPessoa>();
		
		return redirect(CONSULTA_PROPOSTAS);
	}
	
	public void listarAreas(ValueChangeEvent e){
		Long etapa = (Long) e.getNewValue();
		if(ValidatorUtil.isNotEmpty(etapa) && ValidatorUtil.isNotEmpty(tipoEtapa))
			tipoEtapa.setId(etapa);
		
		areas = getDao(AreaAvaliacaoDao.class).findVinculadasProposta(null, false, getSituacoesPropostaAcesso());
		
		if(ValidatorUtil.isEmpty(areas))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);	
	}
	
	/**
	 * Retorna as situações de proposta de acesso
	 * 
	 * @return
	 */
	public List<Long> getSituacoesPropostaAcesso(){
		List<Long> tipos = new ArrayList<Long>();
		
		if(tipoEtapa.getId() == TipoEtapa.AVALIACAO){
			tipos.add(TipoSituacaoProposta.ENVIADA);
			tipos.add(TipoSituacaoProposta.HOMOLOGADA_PRO_REITOR);
			tipos.add(TipoSituacaoProposta.VALIDADO_TECNICAMENTE);
			tipos.add(TipoSituacaoProposta.VALIDADO_TECNICAMENTE_PENDENCIAS);
			tipos.add(TipoSituacaoProposta.EM_ANALISE_MERITO);
			tipos.add(TipoSituacaoProposta.PENDENTE_ENQUADRAMENTO_AREA);
			tipos.add(TipoSituacaoProposta.ENQUADRAMENTO_REALIZADO);
			tipos.add(TipoSituacaoProposta.PENDENTE_ANALISE_MERITO_APOS_DILIGENCIA);
			tipos.add(TipoSituacaoProposta.ANALISADA_MUDANCA_AREA_AVALIACAO);
		}else if(tipoEtapa.getId() == TipoEtapa.TRIAGEM){ 
			tipos.add(TipoSituacaoProposta.VALIDADO_TECNICAMENTE);
			tipos.add(TipoSituacaoProposta.VALIDADO_TECNICAMENTE_PENDENCIAS);
			tipos.add(TipoSituacaoProposta.PENDENTE_ENQUADRAMENTO_AREA);
			tipos.add(TipoSituacaoProposta.ENQUADRAMENTO_REALIZADO);
		} else if (tipoEtapa.isReconsideracao()) {
			tipos.add(TipoSituacaoProposta.ANALISADA_RECONSIDERACAO_PRO_REITORIA);
			tipos.add(TipoSituacaoProposta.PENDENTE_AVALIACAO_RECONSIDERACAO);
			tipos.add(TipoSituacaoProposta.ANALISADA_COORDENACAO_AREA_REAVALIACAO_RECONSIDERACAO);
		}
		
		return tipos;
	}
	
	/**
	 * Recupera todas as áreas de avaliação ativas
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasAvaliacao() throws Exception {
		return toSelectItens(getDao(AreaAvaliacaoDao.class).findAllAtivos(), "id", "nome");
	}
	
	/**
	 * Recupera as Etapas de Avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getEtapas() throws Exception {
		return toSelectItens(getDao(EtapaAvaliacaoDao.class).findVigentesByTipoEtapa(etapasDisponiveis, TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS), "id", "nmTipoEtapa");
	}
	
	public Collection<SelectItem> getEventosSAE() throws Exception {
		return toSelectItens(listaEventoSAE, "id", "nmEvento");
	}
	
	public Collection<SelectItem> getTiposComissao() throws Exception {
		return toSelectItens(getDao(ConsultasSAEDao.class).findModalidadeSAEByMoodalidadesSAE(TipoComissaoHelper.getTipoComissaoSAE(tipoEtapa.getId())), "id", "nmModalidade");
	}
	
	
	
	/**
	 * Responsável em recuperar a descrição de proposta
	 * 
	 * @return
	 */
	public String getDescricao(){
		if(isCoordenadorArea() || isConsultorArea())
			if(tipoEtapa.getId() == TipoEtapa.AVALIACAO)
				return "Avaliação";
			if(tipoEtapa.getId() == TipoEtapa.TRIAGEM)
				return "Triagem";
			if(tipoEtapa.getId() == TipoEtapa.RECONSIDERACAO)
				return "Reconsideração";
		else
			return titulo;
	}
	
	public boolean isAcessoCoordenadorArea(){
		return tipoAcesso == AcessoPropostasCoordArea.ACESSO_COORDENADOR_AREA;
	}
	
	public boolean isAcessoComissao(){
		return tipoAcesso == AcessoPropostasCoordArea.ACESSO_COMISSAO;
	}
	
	public boolean isAutorizado(){
		return getMBean(SegurancaMBean.class).isAutorizado(TRANSACAO);
	}
	
	public boolean isCoordenadorArea(){
		return getUsuarioLogado().coordenadorArea() && getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA;
	}
	
	public boolean isConsultorArea(){
		return getUsuarioLogado().consultor() && getModuloAtual() == Modulo.PORTAL_CONSULTOR;
	}
	
	public boolean isCoordenadorAreaOuConsultorArea(){
		return isCoordenadorArea() || isConsultorArea();
	}

	public Map<PropostaPrograma, Boolean> getCheckedPropostas() {
		return checkedPropostas;
	}

	public void setCheckedPropostas(Map<PropostaPrograma, Boolean> checkedPropostas) {
		this.checkedPropostas = checkedPropostas;
	}

	public boolean isMarcarTodas() {
		return marcarTodas;
	}

	public void setMarcarTodas(boolean marcarTodas) {
		this.marcarTodas = marcarTodas;
	}

	public boolean isCheckAreaAvaliacao() {
		return checkAreaAvaliacao;
	}

	public void setCheckAreaAvaliacao(boolean checkAreaAvaliacao) {
		this.checkAreaAvaliacao = checkAreaAvaliacao;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public TipoEtapa getTipoEtapa() {
		return tipoEtapa;
	}

	public void setTipoEtapa(TipoEtapa tipoEtapa) {
		this.tipoEtapa = tipoEtapa;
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

	public String getNomeCoordenadorArea() {
		return nomeCoordenadorArea;
	}

	public void setNomeCoordenadorArea(String nomeCoordenadorArea) {
		this.nomeCoordenadorArea = nomeCoordenadorArea;
	}

	public List<AreaAvaliacao> getAreas() {
		return areas;
	}

	public void setAreas(List<AreaAvaliacao> areas) {
		this.areas = areas;
	}

	public Map<InstituicaoEnsino, List<PropostaPrograma>> getPropostas() {
		return propostas;
	}

	public void setPropostas(
			Map<InstituicaoEnsino, List<PropostaPrograma>> propostas) {
		this.propostas = propostas;
	}

	public AreaAvaliacao getAreaSelecionada() {
		return areaSelecionada;
	}

	public void setAreaSelecionada(AreaAvaliacao areaSelecionada) {
		this.areaSelecionada = areaSelecionada;
	}

	public long getTipoAcesso() {
		return tipoAcesso;
	}

	public void setTipoAcesso(long tipoAcesso) {
		this.tipoAcesso = tipoAcesso;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public List<PropostaPrograma> getPropostasPermitidas() {
		return propostasPermitidas;
	}

	public void setPropostasPermitidas(List<PropostaPrograma> propostasPermitidas) {
		this.propostasPermitidas = propostasPermitidas;
	}

	public long getTipoComissao() {
		return tipoComissao;
	}

	public void setTipoComissao(long tipoComissao) {
		this.tipoComissao = tipoComissao;
	}

	public EventoSAE getEventoSAE() {
		return eventoSAE;
	}

	public void setEventoSAE(EventoSAE eventoSAE) {
		this.eventoSAE = eventoSAE;
	}

	public List<RelacionamentoPessoa> getListaConsultores() {
		return listaConsultores;
	}

	public void setListaConsultores(List<RelacionamentoPessoa> listaConsultores) {
		this.listaConsultores = listaConsultores;
	}

	public List<EventoSAE> getListaEventoSAE() {
		return listaEventoSAE;
	}

	public void setListaEventoSAE(List<EventoSAE> listaEventoSAE) {
		this.listaEventoSAE = listaEventoSAE;
	}

	public boolean isMarcarTodasPermitidas() {
		return marcarTodasPermitidas;
	}

	public void setMarcarTodasPermitidas(boolean marcarTodasPermitidas) {
		this.marcarTodasPermitidas = marcarTodasPermitidas;
	}
	
	
	

}
