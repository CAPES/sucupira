package br.gov.capes.sucupira.coletaonline.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;

import javax.ejb.EJB;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;

import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.coletaonline.dao.AreaConcentracaoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dao.AtividadeAtuacaoDao;
import br.gov.capes.sucupira.coletaonline.dao.BancaExaminadoraDao;
import br.gov.capes.sucupira.coletaonline.dao.LinhaPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoFinanciadorDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoOrientadorDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorTrabalhoConclusao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;

/**
 * MBean responsável por cuidar da listagem dos trabalhos de conclusão
 * @author Jusabe Samuel
 *
 */
public class TrabalhoConclusaoMBean extends ColetaOnlineMBean<TrabalhoConclusao> {

	protected static final String LISTAGEM = "/coleta_online/manutencaoTrabalhoConclusao/listaTrabalhoConclusao";
	protected static final String VIEW = "/coleta_online/manutencaoTrabalhoConclusao/viewTrabalho";
	protected static final String LISTAGEM_CONSULTA_GERAL = "/coleta_online/manutencaoTrabalhoConclusao/listaConsultaGeralTrabalhoConclusao";
	
	/** Representa as operações referentes ao Arquivo */
	@Inject
	protected ArquivoMBean arquivoMBean;
	
	/** Realiza as validações de regra no que diz respeito ao trabalho de conclusão */
	@EJB
	protected ProcessadorTrabalhoConclusao processador;

	/** Booleans que representam os checkboxs da listagem */
	private boolean filtroTitulo;
	private boolean filtroSubtipo;
	private boolean filtroLinhaPesquisa;
	private boolean filtroProjetoPequisa;
	private boolean filtroPeriodoDefesa;
	private boolean filtroAreaConcentracao;
	private boolean filtroOrientador;
	private boolean filtroAutor;
	private boolean filtroInstituicao;
	private boolean filtroConsistente;
	
	/** Variáveis para o filtro da consulta */
	private String titulo;
	private String nmAutor;
	private Orientacao orientacaoFiltro;
	private SubtipoProducao subtipoProducao;
	private LinhaPesquisa linhaPesquisa;
	private ProjetoPesquisa projetoPesquisa;
	private AreaConcentracaoPrograma areaConcentracao;
	private Date dataInicio;
	private Date dataFim;
	private long idIes;
	
	/** Variáveis usadas para a consulta */
	private String tituloConsulta;
	private String autorConsulta;
	private long idRelOrientadorConsulta;
	private long idSubTipoConsulta;
	private long idLinhaPesquisaConsulta;
	private long idProjetoPesquisaConsulta;
	private long idAreaConcentracaoConsulta;
	private Date dataInicioConsulta;
	private Date dataFimConsulta;
	private long idIesConsulta;
	private boolean programaAtivo;
	/** Representa um trabalho de conclusão já visuzalizado */
	private TrabalhoConclusao objVisualizado;
	
	/** Representa a abreviatura do nome de um autor já visualizado */
	private String abreviaturaAutorVisualizado;
	
	/** Combo das IES para listagem */
	private List<SelectItem> comboIes;
	
	/** HashMap responsável pelos trabalhos de conclusão */
	private LinkedHashMap<Long, List<TrabalhoConclusao>> mapTrabalhos;
	
	/**
	 * Construtor do MBean
	 */
	public TrabalhoConclusaoMBean(){
		obj = new TrabalhoConclusao();
	}
	
	public String preAlterar() throws Exception {
		return null;
	}
	
	/**
	 * Responsável por redirecionar para a página de listagem
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException 
	 * @throws ConfiguracaoAmbienteException 
	 * @throws ParseException 
	 */
	public String entrarListagem() throws DAOException, ConfiguracaoAmbienteException, NegocioException, ParseException {
		checkTransacao("coletaOnline.trabalhoConclusao.gerenciar");
		
		resetListagem();
		
		Long idIesCombo = getIdIesCoordenacao();		
		
		comboIes = toSelectItens(getDao(ProgramaInstituicaoEnsinoDao.class).findProjetadoByPrograma(getProgramaAtual().getId(),idIesCombo, null), "id", "nmPessoa");		
		
		Boolean permiteCoordenadorLocalVisualizarDadosOutrasIes = ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.PERMITE_COORD_LOCAL_VISUALIZAR_DADOS_OUTRAS_IES);				
		if(getProgramaIesAtual()!=null && getProgramaIesAtual().getPrincipal() !=null && ! getProgramaIesAtual().getPrincipal() && ! permiteCoordenadorLocalVisualizarDadosOutrasIes) {
			filtroInstituicao = true;			
			idIes = getIdIesCoordenacao();
		}
		
		return redirect(consultar());
	}
	
	/**
	 * Responsável por limpar os dados da listagem 
	 */
	private void resetListagem() {

		abreviaturaAutorVisualizado = "";
		filtroTitulo = false;
		filtroSubtipo = false;
		filtroLinhaPesquisa = false;
		filtroProjetoPequisa = false;
		filtroPeriodoDefesa = false;
		filtroAreaConcentracao = false;
		filtroAutor = false;
		filtroOrientador = false;
		filtroInstituicao = false;
		filtroConsistente = false;
		
		idIes = 0;
		titulo = "";
		nmAutor = "";
		orientacaoFiltro = new Orientacao();
		orientacaoFiltro.getRelacionamentoOrientador().setSubPapel(new PapelPessoa());
		orientacaoFiltro.getRelacionamentoOrientador().getSubPapel().setPessoa(new PessoaFisica());
		subtipoProducao = new SubtipoProducao();
		linhaPesquisa = new LinhaPesquisa();
		projetoPesquisa = new ProjetoPesquisa();
		areaConcentracao = new AreaConcentracaoPrograma();
		dataInicio = null;
		dataFim = null;
		
		mapTrabalhos = new LinkedHashMap<Long, List<TrabalhoConclusao>>();

		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
	}
	
	/**
	 * Valida os campos de filtro de consulta
	 * 
	 * @return
	 * @throws NegocioException
	 * @throws ParseException
	 */
	private boolean validarConsulta() throws NegocioException, ParseException {
		
		ListaMensagens lista = new ListaMensagens();

		if (filtroTitulo) 
			ValidatorUtil.validateRequiredFiltroBusca(titulo, "Título", lista);
		
		if (filtroAutor) 
			ValidatorUtil.validateRequiredFiltroBusca(nmAutor, "Autor", lista);
		
		if (filtroOrientador) 
			ValidatorUtil.validateRequiredFiltroBusca(orientacaoFiltro.getRelacionamentoOrientador(), "Orientador", lista);

		if (filtroInstituicao) 
			ValidatorUtil.validateRequiredFiltroBusca(idIes, "Instiuição de Ensino", lista);
		
		if (filtroSubtipo) 
			ValidatorUtil.validateRequiredFiltroBusca(subtipoProducao, "Tipo de Trabalho de Conclusão", lista);

		if (filtroLinhaPesquisa) 
			ValidatorUtil.validateRequiredFiltroBusca(linhaPesquisa, "Linha de Pesquisa", lista);

		if (filtroProjetoPequisa) 
			ValidatorUtil.validateRequiredFiltroBusca(projetoPesquisa, "Projeto de Pesquisa", lista);

		if (filtroAreaConcentracao) 
			ValidatorUtil.validateRequiredFiltroBusca(areaConcentracao, "Área de Concentração", lista);
		
		if(filtroPeriodoDefesa){
			ValidatorUtil.validateRequiredFiltroBusca(dataInicio, "Data Inicial", lista);
			ValidatorUtil.validateRequiredFiltroBusca(dataFim, "Data Final", lista);
			
			SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
			sdf.setLenient(false);
			Date inicio = sdf.parse("02/01/1900");
			
			if(dataInicio != null && dataInicio.before(inicio))
				lista.addErro(MensagensArquitetura.DATA_OBRIGATORIA_INVALIDA, "Data Inicial");
			if(dataFim != null && dataFim.before(inicio))
				lista.addErro(MensagensArquitetura.DATA_OBRIGATORIA_INVALIDA, "Data Final");
			
			if(dataInicio != null && dataFim != null && dataInicio.getTime() >= dataFim.getTime())
				lista.addErro(MensagensArquitetura.DATA_INICIAL_MENOR_FINAL, "Período de Defesa");
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável pela realização da consulta
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws ConfiguracaoAmbienteException 
	 * @throws NegocioException 
	 * @throws ParseException 
	 */
	public String consultar() throws ConfiguracaoAmbienteException, DAOException, NegocioException, ParseException {
		
		checkTransacao("coletaOnline.trabalhoConclusao.gerenciar");
		
		if(!validarConsulta())
			return null;
		
		tituloConsulta = null;
		autorConsulta = null;
		idRelOrientadorConsulta = 0;
		idSubTipoConsulta = 0;
		idLinhaPesquisaConsulta = 0;
		idProjetoPesquisaConsulta = 0;
		idAreaConcentracaoConsulta = 0;
		dataInicioConsulta = null;
		dataFimConsulta = null;
		idIesConsulta = 0;
		
		if (filtroTitulo) 
			tituloConsulta = titulo;
		
		if (filtroAutor)
			autorConsulta = nmAutor;
		
		if (filtroOrientador) 
			idRelOrientadorConsulta = orientacaoFiltro.getRelacionamentoOrientador().getId();
		
		if(filtroInstituicao)
			idIesConsulta = idIes;

		if (filtroSubtipo)
			idSubTipoConsulta = subtipoProducao.getId();

		if (filtroLinhaPesquisa) 
			idLinhaPesquisaConsulta = linhaPesquisa.getId();

		if (filtroProjetoPequisa) 
			idProjetoPesquisaConsulta = projetoPesquisa.getId();

		if (filtroAreaConcentracao) 
			idAreaConcentracaoConsulta = areaConcentracao.getId();
		
		if(filtroPeriodoDefesa){
			dataInicioConsulta = dataInicio;
			dataFimConsulta = dataFim;
		}
		
		setPaginacao(new PaginacaoListagem(1));
		setIsProgramaAtivo();
		carregarDadosListagem();

		if (mapTrabalhos.isEmpty())				
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return LISTAGEM;
	}
	
	/**
	 * Método responsável por carregar os dados da listagem 
	 */
	public void carregarDadosListagem() throws ConfiguracaoAmbienteException, DAOException {
		checkTransacao("coletaOnline.trabalhoConclusao.gerenciar");
		
		if(getPaginacao() == null) {
			setPaginacao(new PaginacaoListagem(1));
		}
		
		mapTrabalhos = new LinkedHashMap<Long, List<TrabalhoConclusao>>();
		
		List<TrabalhoConclusao> colecaoTrabalhosConclusao = getDao(TrabalhoConclusaoDao.class).findTrabalhoConclusaoOtimizado(	tituloConsulta,
																																idSubTipoConsulta,
																																idLinhaPesquisaConsulta, idProjetoPesquisaConsulta,
																																getProgramaAtual().getId(),
																																idIesConsulta,
																																idAreaConcentracaoConsulta,
																																idRelOrientadorConsulta,
																																dataInicioConsulta, dataFimConsulta, 
																																filtroConsistente,
																																getPaginacao(), 
																																autorConsulta);
	
		for(TrabalhoConclusao d : colecaoTrabalhosConclusao){
			if(!mapTrabalhos.containsKey(d.getProducao().getInstituicaoEnsino().getId()))
				mapTrabalhos.put(d.getProducao().getInstituicaoEnsino().getId(), new ArrayList<TrabalhoConclusao>());
			
			mapTrabalhos.get(d.getProducao().getInstituicaoEnsino().getId()).add(d);
		}
	}
	
	/**
	 * Responsável por visualizar os dados de um trabalho de conclusão.
	 * 
	 * @return
	 * @throws Exception 
	 */
	public void visualizar() throws Exception{
		Long id = getParameterLong("id_trabalho_conclusao");

		objVisualizado = getGenericDao().findByPrimaryKey(TrabalhoConclusao.class, id);
		
		if(objVisualizado.getIdArquivo() != null && objVisualizado.getIdArquivo() != 0) {
			objVisualizado.setArquivo(arquivoMBean.getArquivo(objVisualizado.getIdArquivo()));
		}
		
		objVisualizado.setAtividadeAtuacao(getDao(AtividadeAtuacaoDao.class).findByTrabalhoConclusao(id));
		objVisualizado.setMembrosBancaExaminadora(getDao(BancaExaminadoraDao.class).findByTrabalhoConclusao(id));
		objVisualizado.setFinanciadores(getDao(TrabalhoConclusaoFinanciadorDao.class).findFinanciadoresByTrabalhoConclusao(id));
		objVisualizado.setOrientador(getDao(TrabalhoConclusaoOrientadorDao.class).findByTrabalhoConclusao(id));
		objVisualizado.setProducoesAssociadas(getDao(TrabalhoConclusaoProducaoDao.class).findByTrabalhoConclusao(objVisualizado.getId()));

		List<AutorProducao> autores = getDao(ProducaoDao.class).findAutores(objVisualizado.getProducao().getId());

		if (!isEmpty(autores)) {
			objVisualizado.setAutorSelecionado(autores.get(0));

			if (!ValidatorUtil.isEmpty(objVisualizado.getAutorSelecionado())) {
				NomeAbnt nomeAbnt = getDao(NomeAbntDao.class).findNomeAbntByPessoaFisica(objVisualizado.getAutorSelecionado().getPessoa().getId());

				if (!ValidatorUtil.isEmpty(nomeAbnt)) {
					abreviaturaAutorVisualizado = nomeAbnt.getNmAbreviadoAbnt();
				}
			}
		}
	}
	
	/**
	 * Método responsável por remover um trabalho de conclusão
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException 
	 * @throws ConfiguracaoAmbienteException 
	 * @throws ParseException 
	 */
	public String excluirTrabalho() throws DAOException, ConfiguracaoAmbienteException, NegocioException, ParseException {
		checkTransacao("coletaOnline.trabalhoConclusao.gerenciar");
		
		try{
			Long idTrabalho = getParameterLong("id_trabalho");
	
			Producao trabalho = getGenericDao().findByPrimaryKey(Producao.class, idTrabalho);
			
			if(trabalho != null){
				processador.removerTrabalhoConclusao(trabalho);
			}
	
			addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Trabalho de Conclusão");
	
			return consultar();
		}catch(NegocioException e){
			addMensagemErro(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Verifica se o programa é em rede
	 */
	public boolean isProgramaEmRede(){
		return (comboIes!= null && comboIes.size() > 1);
	}
	
	/**
	 * Responsável por voltar para a página de listagem
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws ConfiguracaoAmbienteException 
	 * @throws NegocioException 
	 * @throws ParseException 
	 */
	public String voltarListagem() throws ConfiguracaoAmbienteException, DAOException, NegocioException, ParseException{		
		finalizarOperacao();
		return redirect(consultar());
	}
	
	/**
	 * Responsável por selecionar a área de concentração na listagem
	 * @param e
	 * @throws DAOException
	 */
	public void selecionaAreaConcentracao(AjaxBehaviorEvent e) throws DAOException {
		linhaPesquisa = new LinhaPesquisa();
		projetoPesquisa = new ProjetoPesquisa();
	}
	
	/**
	 * Responsável por selecionar um linha de pesquisa na listagem
	 * 
	 * @param e
	 * @throws DAOException
	 */
	public void selecionaLinhaPesquisa(AjaxBehaviorEvent e) throws DAOException {
		if (ValidatorUtil.isEmpty(linhaPesquisa))
			linhaPesquisa = new LinhaPesquisa();
		projetoPesquisa = new ProjetoPesquisa();
	}
	
	/**
	 * Responsável por recuperar todas as áreas de concentração do programa para listagem
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasConcentracao() throws DAOException {		
		return toSelectItens(getDao(AreaConcentracaoProgramaDao.class).findByPrograma(getProgramaAtual().getId()),	"id","nome");
	}
	
	/**
	 * Responsável por recuperar todas as linhas de pesquisa
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getLinhasPesquisa() throws Exception {
		if(filtroAreaConcentracao && !ValidatorUtil.isEmpty(areaConcentracao))
			return toSelectItens(getDao(LinhaPesquisaDao.class).findByAreaConcentracao(areaConcentracao.getId()), "id", "nome");

		return toSelectItens(getDao(LinhaPesquisaDao.class).findByPrograma(getProgramaAtual().getId()), "id", "nome");
	}
	
	/**
	 * Responsável por preencher o combo de projeto de pesquisa na listagem
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getProjetosPesquisa() throws Exception {
		if(filtroLinhaPesquisa){
			List<ProjetoPesquisa> projetos = getDao(ProjetoPesquisaDao.class).findByLinhaArea(getAnoAtual(), linhaPesquisa.getId(), 0, getProgramaAtual().getId());
			return toSelectItens(projetos,"id", "nome");
		}
		
		return toSelectItens(getDao(ProjetoPesquisaDao.class).findByPrograma(getProgramaAtual().getId(), 0),"id", "nome");
	}

	public String getDescricaoProducaoInconsistente(){
		return 	"Linhas em vermelho indicam que o trabalho de conclusão está inconsistente. " +
				"Para remover a inconsistência, é necessário navegar por todas as abas do cadastro preenchendo os dados faltantes e concluir na última aba.";
	}
	
	public boolean isFiltroTitulo() {
		return filtroTitulo;
	}

	public void setFiltroTitulo(boolean filtroTitulo) {
		this.filtroTitulo = filtroTitulo;
	}

	public boolean isFiltroSubtipo() {
		return filtroSubtipo;
	}

	public void setFiltroSubtipo(boolean filtroSubtipo) {
		this.filtroSubtipo = filtroSubtipo;
	}

	public boolean isFiltroLinhaPesquisa() {
		return filtroLinhaPesquisa;
	}

	public void setFiltroLinhaPesquisa(boolean filtroLinhaPesquisa) {
		this.filtroLinhaPesquisa = filtroLinhaPesquisa;
	}

	public boolean isFiltroProjetoPequisa() {
		return filtroProjetoPequisa;
	}

	public void setFiltroProjetoPequisa(boolean filtroProjetoPequisa) {
		this.filtroProjetoPequisa = filtroProjetoPequisa;
	}

	public boolean isFiltroPeriodoDefesa() {
		return filtroPeriodoDefesa;
	}

	public void setFiltroPeriodoDefesa(boolean filtroPeriodoDefesa) {
		this.filtroPeriodoDefesa = filtroPeriodoDefesa;
	}

	public boolean isFiltroAreaConcentracao() {
		return filtroAreaConcentracao;
	}

	public void setFiltroAreaConcentracao(boolean filtroAreaConcentracao) {
		this.filtroAreaConcentracao = filtroAreaConcentracao;
	}

	public boolean isFiltroOrientador() {
		return filtroOrientador;
	}

	public void setFiltroOrientador(boolean filtroOrientador) {
		this.filtroOrientador = filtroOrientador;
	}

	public boolean isFiltroAutor() {
		return filtroAutor;
	}

	public void setFiltroAutor(boolean filtroAutor) {
		this.filtroAutor = filtroAutor;
	}

	public boolean isFiltroInstituicao() {
		return filtroInstituicao;
	}

	public void setFiltroInstituicao(boolean filtroInstituicao) {
		this.filtroInstituicao = filtroInstituicao;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getNmAutor() {
		return nmAutor;
	}

	public void setNmAutor(String nmAutor) {
		this.nmAutor = nmAutor;
	}

	public Orientacao getOrientacaoFiltro() {
		return orientacaoFiltro;
	}

	public void setOrientacaoFiltro(Orientacao orientacaoFiltro) {
		this.orientacaoFiltro = orientacaoFiltro;
	}

	public SubtipoProducao getSubtipoProducao() {
		return subtipoProducao;
	}

	public void setSubtipoProducao(SubtipoProducao subtipoProducao) {
		this.subtipoProducao = subtipoProducao;
	}

	public LinhaPesquisa getLinhaPesquisa() {
		return linhaPesquisa;
	}

	public void setLinhaPesquisa(LinhaPesquisa linhaPesquisa) {
		this.linhaPesquisa = linhaPesquisa;
	}

	public ProjetoPesquisa getProjetoPesquisa() {
		return projetoPesquisa;
	}

	public void setProjetoPesquisa(ProjetoPesquisa projetoPesquisa) {
		this.projetoPesquisa = projetoPesquisa;
	}

	public AreaConcentracaoPrograma getAreaConcentracao() {
		return areaConcentracao;
	}

	public void setAreaConcentracao(AreaConcentracaoPrograma areaConcentracao) {
		this.areaConcentracao = areaConcentracao;
	}

	public Date getDataInicio() {
		return dataInicio;
	}

	public void setDataInicio(Date dataInicio) {
		this.dataInicio = dataInicio;
	}

	public Date getDataFim() {
		return dataFim;
	}

	public void setDataFim(Date dataFim) {
		this.dataFim = dataFim;
	}

	public long getIdIes() {
		return idIes;
	}

	public void setIdIes(long idIes) {
		this.idIes = idIes;
	}

	public TrabalhoConclusao getObjVisualizado() {
		return objVisualizado;
	}

	public void setObjVisualizado(TrabalhoConclusao objVisualizado) {
		this.objVisualizado = objVisualizado;
	}

	public String getAbreviaturaAutorVisualizado() {
		return abreviaturaAutorVisualizado;
	}

	public void setAbreviaturaAutorVisualizado(String abreviaturaAutorVisualizado) {
		this.abreviaturaAutorVisualizado = abreviaturaAutorVisualizado;
	}

	public List<SelectItem> getComboIes() {
		return comboIes;
	}

	public void setComboIes(List<SelectItem> comboIes) {
		this.comboIes = comboIes;
	}

	public LinkedHashMap<Long, List<TrabalhoConclusao>> getMapTrabalhos() {
		return mapTrabalhos;
	}

	public void setMapTrabalhos(
			LinkedHashMap<Long, List<TrabalhoConclusao>> mapTrabalhos) {
		this.mapTrabalhos = mapTrabalhos;
	}

	public boolean isFiltroConsistente() {
		return filtroConsistente;
	}

	public void setFiltroConsistente(boolean filtroConsistente) {
		this.filtroConsistente = filtroConsistente;
	}
	private void setIsProgramaAtivo() {
		this.programaAtivo = getProgramaAtual().getSituacaoPrograma().getTipoSituacao().getId() != TipoSituacao.DESATIVADO;
	}
	
	public boolean isProgramaAtivo() {
		return programaAtivo;
	}
}
