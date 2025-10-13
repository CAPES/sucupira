package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.email.ServiceEmail;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dao.AvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoMinterDinterDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.ReconsideracaoDao;
import br.gov.capes.sucupira.avaliacao.dao.SituacaoAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.AvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.jsf.recursoInstanciaSuperior.ConsultadorRecursoInstanciaSuperiorMBean;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorPublicarResultado;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaSituacaoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaSituacaoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupira.pcn.dao.PropostaSituacaoDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaSituacao;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.jsf.ConsultadorPropostaMBean;

/**
 * MBean responsável por publicar os resultados da proposta
 * 
 * @author Jusabe Samuel
 *
 */
@Named
@SessionScoped
public class PublicarResultadoMBean extends AbstractPreenchimentoFichaMBean implements ConsultadorPreenchimentoFicha{

	protected final static String LISTAGEM_AREA = "/avaliacao/resultado/listaAreaAvaliacao";
	
	protected final static String RESUMO = "/avaliacao/resultado/resumo";
	
	private final static String RESULTADO_PROGRAMA = "/portais/coord_programa/resultado/listaResultados";
	
	private final static String TRANS_CURSOS_NOVOS = "sucupira_cursosnovos_publicarResultados";
	
	private final static String TRANS_MINTER_DINTER = "minterdinter_publicar_resultados";
	
	private final static String TRANS_RECONS_APCN = "cursosNovos_resultadoReconsideracao_publicar";
	
	private final static String TRANS_RECONS_MD = "minterDinter_resultadoReconsideracao_publicar";
	
	private final static String TRANS_PROGRAMA = "avaliacaoPrograma_publicarResultado_gerenciar";
	
	private final static String TRANS_RECONS_PROG = "avaliacaoPrograma_publicarReconsideracao_gerenciar";

	@EJB
	private ProcessadorAvaliacaoHelper helper;
	
	/** Responsável pelas operações de consulta referente ao consultador de ficha de avaliação */
	@Inject 
	private ConsultadorFichaAvaliacaoMBean consultador;
	
	/** Responsável pelas consultas de ficha de avaliação */
	@Inject
	private FichaAvaliacaoDao fichaDao;
	
	/** Processador que publica os resultados */
	@Inject
	private ProcessadorPublicarResultado processador;
	
	/** Responsável pelas ações de consulta referente ao consultador de proposta */
	@Inject
	private ConsultadorPropostaMBean consultadorProposta;
	
	/** Responsável pelas ações de consulta referente ao consultador de reconsideração */
	@Inject
	private ConsultadorReconsideracaoMBean consultadorReconsideracao;
	
	@Inject
	private ConsultadorRecursoInstanciaSuperiorMBean consultadorRecurso;

	/** Responsável pelo envio de emails */
	@EJB
	protected ServiceEmail serviceEmail;


	
	/** Indica as áreas de avaliação encontradas na consulta */
	private List<AreaAvaliacao> areas;
	
	/** Indica as fichas de avaliação referentes a consulta */
	private List<AbstractFichaAvaliacao> fichasAvaliacao;
	
	/** Indica a data de publicação de resultado */
	private Date dataPublicacao;
	
	/** Identificador do programa */
	private Long idPrograma;
	
	/** Identificador de usuário público */
	private Long idUsuarioPublico;
	
	/** Indica as fichas de avaliação referentes a consulta */
	private List<AbstractFichaAvaliacao> fichasReconsideracao;
	
	/** Indica se é uma ficha de reconsideração */
	private boolean reconsideracao;
	
	/** Representa uma lista de fichas selecionadas */
	private List<AbstractFichaAvaliacao> fichasSelecionadas;

	/**
	 * Construtor padrão
	 */
	public PublicarResultadoMBean() {
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	public void reset(){
		
		areas = new ArrayList<>();
		fichasAvaliacao = new ArrayList<>();
		idPrograma = null;
		fichasReconsideracao = new ArrayList<AbstractFichaAvaliacao>();
		reconsideracao = false;
		
		fichasSelecionadas = new ArrayList<AbstractFichaAvaliacao>();
	}
	
	@Override
	public String selecionar(AbstractFichaAvaliacao abstractFicha) throws ConfiguracaoAmbienteException, Exception {
		return null;
	}
	
	public String iniciaCursosNovos(){
		reset();
		obj = new FichaAvaliacaoProposta();
		verificarTransacao();
		
		areas = getDao(FichaAvaliacaoPropostaDao.class).findAreaAvaliacaoVinculadasPropostaNaoPublicada();
		
		return redirect(LISTAGEM_AREA);
	}
	
	public String iniciaMinterDinter(){
		reset();
		obj = new FichaAvaliacaoMinterDinter();
		verificarTransacao();
		
		areas = getDao(FichaAvaliacaoMinterDinterDao.class).findAreaAvaliacaoVinculadasProjetoNaoPublicada();
		
		return redirect(LISTAGEM_AREA);
	}
	
	public String iniciaProgramas(){
		reset();
		obj = new FichaAvaliacaoPrograma();
		verificarTransacao();
		areas = getDao(FichaAvaliacaoProgramaDao.class).findAreaAvaliacaoVinculadasProgramaNaoPublicada();
		if(ValidatorUtil.isNotEmpty(areas)){
			AreaAvaliacao area = new AreaAvaliacao();
			area.setNome("TODAS AS ÁREAS DE AVALIAÇÃO");
			areas.add(0,area);
		}
		
		return redirect(LISTAGEM_AREA);
	}
	
	public String iniciaProgramasReconsideracao(){
		reset();
		obj = new FichaAvaliacaoPrograma();
		verificarTransacao();
		
		reconsideracao = true;
		areas = getDao(ReconsideracaoDao.class).findAreaAvaliacaoVinculadasProgramaReconsideracao();

		if(ValidatorUtil.isNotEmpty(areas)){
			AreaAvaliacao area = new AreaAvaliacao();
			area.setNome("TODAS AS ÁREAS DE AVALIAÇÃO");
			areas.add(0,area);
		}		
		
		return redirect(LISTAGEM_AREA);
	}
	
	/**
	 * Responsável pela listagem de Áreas das proposta APCN em Reconsideração pendentes de publicação do resultado
	 * 
	 * @param minterDinter
	 * @return
	 */
	public String iniciaCursosNovosReconsideracao(){
		reset();
		obj = new FichaAvaliacaoProposta();
		verificarTransacao();
		
		reconsideracao = true;
		areas = getDao(ReconsideracaoDao.class).findAreaAvaliacaoVinculadasPropostaNaoPublicada(false);
		
		return redirect(LISTAGEM_AREA);
	}
	
	/**
	 * Responsável pela listagem de Áreas das proposta Minter/dinter em Reconsideração pendentes de publicação do resultado
	 * 
	 * @param minterDinter
	 * @return
	 */
	public String iniciaMinterDinterReconsideracao(){
		reset();
		obj = new FichaAvaliacaoMinterDinter();
		verificarTransacao();
		
		reconsideracao = true;
		areas = getDao(ReconsideracaoDao.class).findAreaAvaliacaoVinculadasPropostaNaoPublicada(true);
		
		return redirect(LISTAGEM_AREA);
	}
	
	/**
	 * Responsável por selecionar uma área de avaliação para dar diponibilidade às 
	 * propostas pro coordenador
	 * 
	 * @param area
	 * @return
	 * @throws Exception 
	 */
	public String selecionarArea(AreaAvaliacao area) throws Exception{
		
		verificarTransacao();
		
		dataPublicacao = new Date();
		AreaAvaliacao areaSelecionada = null;
		
		if(area.getId() > 0) {
			areaSelecionada = getGenericDao().findByPrimaryKey(area);			
		}
		
		if (!reconsideracao) {
			
			consultador.setConsultador(this);
			consultador.reset();
			
			consultador.setDescricao("Publicar Resultado");
			
			if(area.getId() > 0) {			
				consultador.setCheckArea(true);			
				consultador.setAreaAvaliacao(areaSelecionada);
				consultador.setDisabledArea(true);
				consultador.setDisableCheckArea(true);
			}else {
				consultador.setCheckArea(false);			
				consultador.setDisabledArea(false);
				consultador.setDisableCheckArea(false);
			}
		
			consultador.setCheckTipo(true);
			consultador.setDisabledTipo(true);
			
			consultador.setPublicarResultado(true);
			consultador.setBloqueioSelecionar(true);
			consultador.setExibirSituacao(true);
			consultador.setCheckPeriodoClientela(false);
			 
			consultador.setPublicados(false);
			
			if(isAvaliacaoMinterDinter()){
				consultador.setObj(new FichaAvaliacaoMinterDinter());
				consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER));
				consultador.setSituacao(TipoSituacaoProposta.ANALISADA_AREA_AVALIACAO);
				consultador.setSituacoesAvaliacao(Arrays.asList(new SelectItem(TipoSituacaoProposta.ANALISADA_AREA_AVALIACAO, TipoSituacaoProposta.ANALISADA_AREA_AVALIACAO_DESC)));
			}else if (isAvaliacaoCursosNovos()){
				consultador.setObj(new FichaAvaliacaoProposta());
				consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS));
				consultador.setSituacao(TipoSituacaoProposta.ANALISADA_CTC);
				consultador.setSituacoesAvaliacao(Arrays.asList(new SelectItem(TipoSituacaoProposta.ANALISADA_CTC, TipoSituacaoProposta.ANALISADA_CTC_DESC)));
			}else if (isAvaliacaoPrograma()) {
				consultador.setExibirSituacao(false);
				consultador.setObj(new FichaAvaliacaoPrograma());
				consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS));
				consultador.setBloquearSituacaoFicha(true);
				consultador.setCheckSituacaoFicha(true);
				consultador.setConsiderarSituacaoProposta(true);
				consultador.setSituacao(TipoSituacaoAvaliacaoPrograma.HOMOLOGADO_PELO_CTC);
				consultador.setSituacaoFicha(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.HOMOLOGADA_CTC));
			}
			
			return redirect(consultador.consultar());
		} else {
			
			consultadorReconsideracao.reset();
			consultadorReconsideracao.setBloqueioSelecionar(true);
			consultadorReconsideracao.setDisabledTipo(true);
			consultadorReconsideracao.setCheckTipo(true);
			consultadorReconsideracao.setCheckSituacao(true);
			consultadorReconsideracao.setExibirSituacao(true);
			consultadorReconsideracao.setDisableSituacao(true);
			consultadorReconsideracao.setExibirSituacaoFicha(true);
			consultadorReconsideracao.setExibirPeriodoEtapa(false);
			consultadorReconsideracao.setConsiderarValidadeClientela(false);
			consultadorReconsideracao.setPublicarResultado(true);
			consultadorReconsideracao.setExibirCheckListagem(true);
			
			consultadorReconsideracao.setDescricao("Publicar Resultado da Reconsideração");

			if(area.getId() > 0) {				
				consultadorReconsideracao.setAreaAvaliacao(areaSelecionada);
				consultadorReconsideracao.setDisabledArea(true);
				consultadorReconsideracao.setCheckArea(true);
			}else {
				consultadorReconsideracao.setDisabledArea(false);
				consultadorReconsideracao.setCheckArea(false);
			}
			
			if(isAvaliacaoMinterDinter()){
				consultadorReconsideracao.setObj(new FichaAvaliacaoMinterDinter());
				consultadorReconsideracao.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER));
				consultadorReconsideracao.setSituacao(TipoSituacaoProjeto.RECONSIDERACAO_ANALISADA_AREA);
				consultadorReconsideracao.getListaSituacoes().add(TipoSituacaoProjeto.RECONSIDERACAO_ANALISADA_AREA);
				
				List<SelectItem> situacoes = new ArrayList<SelectItem>();
				situacoes.add(new SelectItem(TipoSituacaoProjeto.RECONSIDERACAO_ANALISADA_AREA, TipoSituacaoProjeto.RECONSIDERACAO_ANALISADA_AREA_DESC));
				consultadorReconsideracao.setComboSituacaoAvaliacao(situacoes);
			}else if (isAvaliacaoCursosNovos()){
				consultadorReconsideracao.setObj(new FichaAvaliacaoProposta());
				consultadorReconsideracao.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS));
				consultadorReconsideracao.setSituacaoFicha(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.HOMOLOGADA_CTC, 
						TipoSituacaoFichaPreenchida.HOMOLOGADA_CTC_DESC));
				consultadorReconsideracao.setSituacao(TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_CTC);
				consultadorReconsideracao.getListaSituacoes().add(TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_CTC);
				
				List<SelectItem> situacoes = new ArrayList<SelectItem>();
				situacoes.add(new SelectItem(TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_CTC, TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_CTC_DESC));
				consultadorReconsideracao.setComboSituacaoAvaliacao(situacoes);
			} else {
				consultadorReconsideracao.setObj(new FichaAvaliacaoPrograma());
				consultadorReconsideracao.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS));
				consultadorReconsideracao.setSituacaoFicha(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.HOMOLOGADA_CTC, 
						TipoSituacaoFichaPreenchida.HOMOLOGADA_CTC_DESC));
				consultadorReconsideracao.setSituacao(TipoSituacaoAvaliacaoPrograma.HOMOLOGADO_PELO_CTC_RECONSIDERACAO);
				consultadorReconsideracao.getListaSituacoes().add(TipoSituacaoAvaliacaoPrograma.HOMOLOGADO_PELO_CTC_RECONSIDERACAO);
				
				consultadorReconsideracao.getListaSituacoesFicha().add(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.HOMOLOGADA_CTC, 
						TipoSituacaoFichaPreenchida.HOMOLOGADA_CTC_DESC));
				
				List<SelectItem> situacoes = new ArrayList<SelectItem>();
				situacoes.add(new SelectItem(TipoSituacaoAvaliacaoPrograma.HOMOLOGADO_PELO_CTC_RECONSIDERACAO, TipoSituacaoAvaliacaoPrograma.HOMOLOGADO_PELO_CTC_RECONSIDERACAO_DESC));
				consultadorReconsideracao.setComboSituacaoAvaliacao(situacoes);
			}
			
			return consultadorReconsideracao.consultar();
			
		}
	}
	
	/**
	 * Cadastra a disponibilidade da proposta
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public String cadastrar() throws DAOException, NegocioException{
		verificarTransacao();
		
		if(!validate())
			return null;
		
		if (reconsideracao)
			processador.cadastrarReconsideracao(fichasSelecionadas, dataPublicacao);
		else
			processador.cadastrar(fichasSelecionadas, dataPublicacao);

		addMensagemInformacao("Publicação realizada com sucesso.");
		
		return cancelar();
	}
	
	/**
	 * Verifica se alguma ficha foi selecionada para ficar dispoível
	 * 
	 * @return
	 */
	public boolean isPossuiDisponivel(){
		
		if(fichasAvaliacao != null && !fichasAvaliacao.isEmpty()){
			for(AbstractFichaAvaliacao af : fichasAvaliacao){
				if(af.getPreenchimentoFicha().isSelecionado())
					return true;
			}
		}
		
		return false;
	}
	
	/**
	 * Volta para a tela das áreas de avaliação
	 * 
	 * @return
	 */
	public String voltarAreas(){
		return LISTAGEM_AREA;
	}
	
	/**
	 * Volta para a tela das fichas
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String voltarFichas() throws Exception{
		if (!reconsideracao)
			return LISTAGEM;
		else
			return consultadorReconsideracao.consultar();
	}
	
	/**
	 * Avança para a tela de resumo
	 * 
	 * @return
	 */
	public String avancarResumo(){
		
		if(!validate())
			return null;
		
		fichasSelecionadas = new ArrayList<AbstractFichaAvaliacao>();
		
		if (!reconsideracao){
			for(AbstractFichaAvaliacao af : consultador.getFichasAvaliacao()){
				if(af.getPreenchimentoFicha().isSelecionado()){
					fichasSelecionadas.add(af);
				}
			}
		} else
			fichasSelecionadas = consultadorReconsideracao.getAllFichasSelecionadas();
		
		return redirect(RESUMO);
	}
	
	/**
	 * Valida a data da publicação do resultado
	 * 
	 * @return
	 */
	private boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		ValidatorUtil.validateRequiredData(dataPublicacao, "Data da Publicação", lista);
		ValidatorUtil.validaDataAnteriorDataAtual(dataPublicacao, "Data da Publicação", lista);
		
		boolean existe = false;
		
		if (!reconsideracao){
			for(AbstractFichaAvaliacao af : consultador.getFichasAvaliacao()){
				if(af.getPreenchimentoFicha().isSelecionado()){
					existe = true;
					break;
				}
			}
		
		} else 
			existe = !consultadorReconsideracao.getAllFichasSelecionadas().isEmpty();
		
		if(!existe)
			lista.addErro("É necessário selecionar pelo menos uma ficha.");
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável pelo preenchimento dos resultados de ficha na lista
	 * 
	 * @param ficha
	 * @return
	 * @throws Exception
	 */
	public String preencherListaResultado(AbstractFichaAvaliacao ficha) throws Exception{
		
		if(ficha instanceof FichaAvaliacaoProposta)
			return preencherListaResultadoByCoordenador();
		else if(ficha instanceof FichaAvaliacaoMinterDinter)
			return preencherListaResultadoByMinterDinterCoordenador();
		
		return null;
	}
	
	/**
	 * Responsável pelo preenchimento dos resultados de ficha pelo coordenador
	 * 
	 * @return
	 * @throws Exception
	 */
	public String preencherListaResultadoByCoordenador() throws Exception{

		obj = new FichaAvaliacaoProposta();
		
		if(ValidatorUtil.isNotEmpty( getUsuarioPublico())){
			idUsuarioPublico = getUsuarioPublico().getId();
			
			if(ValidatorUtil.isNotEmpty( getUsuarioPublico().getPrograma()))
				idPrograma = getUsuarioPublico().getPrograma().getId();
			else idPrograma = null;
		}
		else idUsuarioPublico = null;
		
		carregarDadosListagem();
		return null;
	}
	
	/**
	 * Responsável pelo preenchimento dos resultados de ficha pelo coordenador de Minter/Dinter
	 * 
	 * @return
	 * @throws Exception
	 */
	public String preencherListaResultadoByMinterDinterCoordenador() throws Exception{

		if(getModuloObjAtual().isPortalCoordenadorPpg()){
			idPrograma = new Long (getUsuarioLogado().getPrograma().getId());
			idUsuarioPublico = null;
		}
		else idPrograma = null;
		
		obj = new FichaAvaliacaoMinterDinter();
		
		carregarDadosListagem();
		return RESULTADO_MINTER_DINTER;
		
	}

	/**
	 * Responsável pelo preenchimento dos resultados da avaliação de programas
	 * 
	 * @return
	 * @throws Exception
	 */
	public String listaResultadoAvaliacaoProgramaCoordenador() throws Exception{

		if(getModuloObjAtual().isPortalCoordenadorPpg()){
			idPrograma = new Long (getUsuarioLogado().getPrograma().getId());
			idUsuarioPublico = null;
		}
		else idPrograma = null;
		
		obj = new FichaAvaliacaoPrograma();
		
		carregarDadosListagem();
		return redirect(RESULTADO_PROGRAMA);
		
	}
	
	@Override
	public void carregarDadosListagem() throws Exception {

		fichasAvaliacao = new ArrayList<AbstractFichaAvaliacao>();
		consultadorRecurso.reset();
		List<Long> situacoes = null;
		if(isAvaliacaoMinterDinter()){
			fichasAvaliacao = fichaDao.findFichasAvaliacaoMinterDinterResultadoPublicado(idPrograma,situacoes, getPaginacao());
			fichasReconsideracao = getDao(ReconsideracaoDao.class).findFichaReconsideracaoPublicadaByCoordenadorTipoAvaliacao(getUsuarioLogado().getId(), TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER);
		}else if(isAvaliacaoCursosNovos()) {
			fichasAvaliacao = fichaDao.findFichasAvaliacaoResultadoPublicado(idPrograma, idUsuarioPublico , situacoes,getPaginacao());
			fichasReconsideracao = getDao(ReconsideracaoDao.class).findFichaReconsideracaoPublicadaByCoordenadorTipoAvaliacao(idUsuarioPublico, TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS);
		}else if(isAvaliacaoPrograma()) {
			List<Long> idsProgramas = new ArrayList<Long>();
			if (getUsuarioLogado().coordenador() || getUsuarioLogado().getSecretario() != null)
				idsProgramas.addAll(SucupiraUtil.getIdsObjetos(getUsuarioLogado().getProgramasIes(),"programa.id"));
			
			if (!idsProgramas.isEmpty()){
				fichasAvaliacao = getDao(FichaAvaliacaoProgramaDao.class).findResultadoPublicadoCoordenador(null, idsProgramas, false, null);
				fichasReconsideracao = getDao(FichaAvaliacaoProgramaDao.class).findResultadoPublicadoCoordenador(null, idsProgramas, true, null);
			}
		}
		
		fichasAvaliacao.removeAll(fichasReconsideracao);
	}

	/**
	 * Preenche os dados da ficha para exibição
	 */
	public String visualizar(AbstractFichaAvaliacao abstractFicha, boolean _minterDinter) throws ConfiguracaoAmbienteException, Exception{
		
		consultador.setResultadoMinterDinter(_minterDinter);
		
		if(_minterDinter){
			consultador.reset();
			consultador.setResultadoMinterDinter(true);
			return consultador.visualizar(abstractFicha);
		}
		
		//consultador.visualizar(abstractFicha);
		if (abstractFicha.isAvaliacaoCursosNovos())
			return consultadorProposta.visualizar(((FichaAvaliacaoProposta) abstractFicha).getProposta(), true);
		
		return null;
	}
	
	/**
	 * Método que verifica se permite reconsideração em relação a ficha de avaliação
	 * 
	 * @param ficha
	 * @return
	 * @throws DAOException 
	 */
	public boolean permiteReconsideracao(AbstractFichaAvaliacao ficha) throws DAOException{
		
		if (helper.isPeriodoReconsideracao(ficha) && getUsuarioLogado().getSecretario()==null){
		
			if(ficha.isAvaliacaoPrograma()){
					EtapaAvaliacao etapa = getDao(FichaAvaliacaoDao.class).findEtapaByFichaAvaliacaoPreenchida(ficha.getPreenchimentoFicha().getId());
					AvaliacaoPrograma avaliacao = getDao(AvaliacaoProgramaDao.class).findByProgramaPeriodo(((FichaAvaliacaoPrograma)ficha).getPrograma().getId(), etapa.getPeriodoAvaliacao().getId());
					SituacaoAvaliacaoPrograma sitAval = getDao(SituacaoAvaliacaoProgramaDao.class).findAtualByAvaliacaoPrograma(avaliacao.getId());
					
					return (sitAval.getTipo().isResultadoPublicadoAnalise() || sitAval.getTipo().isRetornadaProReitoria());
			} else if (ficha.isAvaliacaoCursosNovos()) {
				PropostaSituacao situacaoAtual = getDao(PropostaSituacaoDao.class).findSituacaoAtualPropostaPrograma(((FichaAvaliacaoProposta) ficha).getProposta().getId());
				return (situacaoAtual.getTipo().isResultadoPublicadoAnalise() || situacaoAtual.getTipo().isRetornadaReconsideracaoProReitoria());
			} else if (ficha.isAvaliacaoMinterDinter()) {
				PropostaSituacaoMinterDinter situacaoAtual = getDao(PropostaSituacaoMinterDinterDao.class).findSituacaoAtualProjetoMinterDinter(((FichaAvaliacaoMinterDinter) ficha).getProposta().getId());
				return situacaoAtual.getTipo().isResultadoPublicado();
			}
		}
		
		return false;
	}
	
	/**
	 * Volta para o index do publico
	 * 
	 * @return
	 */
	public String voltarIndexPublico(){
		return redirect(INDEX_PUBLICO);
	}
	
	/**
	 * Retorna o label da listagem de áreas de avaliação
	 * 
	 * @return
	 */
	public String getLabelListaArea(){
		return "Áreas de Avaliação com Propostas Associadas";
	}
	
	/**
	 * Verifica a transação do caso de uso
	 * 
	 * @param minterDinter
	 */
	private void verificarTransacao(){
		if (reconsideracao){
			if(isAvaliacaoMinterDinter())
				checkTransacao(TRANS_RECONS_MD);
			else if (isAvaliacaoCursosNovos())
				checkTransacao(TRANS_RECONS_APCN);
			else
				checkTransacao(TRANS_RECONS_PROG);
		} else {
			if(isAvaliacaoMinterDinter())
				checkTransacao(TRANS_MINTER_DINTER);
			else if (isAvaliacaoCursosNovos())
				checkTransacao(TRANS_CURSOS_NOVOS);
			else
				checkTransacao(TRANS_PROGRAMA);
		}
	}
	
	public List<AreaAvaliacao> getAreas() {
		return areas;
	}

	public void setAreas(List<AreaAvaliacao> areas) {
		this.areas = areas;
	}

	public Date getDataPublicacao() {
		return dataPublicacao;
	}

	public void setDataPublicacao(Date dataPublicacao) {
		this.dataPublicacao = dataPublicacao;
	}

	public List<AbstractFichaAvaliacao> getFichasAvaliacao() {
		return fichasAvaliacao;
	}

	public void setFichasAvaliacao(List<AbstractFichaAvaliacao> fichasAvaliacao) {
		this.fichasAvaliacao = fichasAvaliacao;
	}

	public List<AbstractFichaAvaliacao> getFichasReconsideracao() {
		return fichasReconsideracao;
	}

	public void setFichasReconsideracao(
			List<AbstractFichaAvaliacao> fichasReconsideracao) {
		this.fichasReconsideracao = fichasReconsideracao;
	}

	public List<AbstractFichaAvaliacao> getFichasSelecionadas() {
		return fichasSelecionadas;
	}

	public void setFichasSelecionadas(
			List<AbstractFichaAvaliacao> fichasSelecionadas) {
		this.fichasSelecionadas = fichasSelecionadas;
	}

	public boolean isReconsideracao() {
		return reconsideracao;
	}

	public void setReconsideracao(boolean reconsideracao) {
		this.reconsideracao = reconsideracao;
	}
	
	
}
