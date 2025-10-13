package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaConhecimentoDao;
import br.gov.capes.sucupira.coletaonline.dao.AreaConcentracaoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dao.AutorProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.LinhaPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoRelevanteDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.SubtipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProducaoRelevante;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorProducaoRelevante;

/**
 * Responsável por realizar as operações que envolve as produções relevantes
 * 
 * @author Jusabe Samuel
 *
 */
@Named
@SessionScoped
public class ProducaoRelevanteMBean extends ColetaOnlineMBean<ProducaoRelevante>{
	
	/**
	 * Páginas e transação
	 */
	private final static String TRANSACAO = "coletaOnline.producoesRelevantes.gerenciar";
	private final static String CADASTRO = "/coleta_online/producaoRelevante/formProducaoRelevante";
	
	/** Processador das Produções Relevantes */
	@Inject
	private ProcessadorProducaoRelevante processador;
	
	/** Indica as produções relevantes no programa */
	private HashMap<Long, List<ProducaoRelevante>> mapProdRelevantes;
	
	private Map<Long, Map<Long, List<Producao>>> mapProducoes;
	
	/** Indica as produções encontradas na consulta */
	private List<Producao> producoes;
	
	/** Indica o formulário da produção intelectual */
	private FormularioProducao formulario;
	
	/** Utilizado para auxiliar na consulta */
	private Producao producao;
	
	/** Indica o autor da produção utilizado na consulta */
	private String nomeAutorProducao;
	
	/** Indica a área de concentração utilizada na consulta */
	private AreaConcentracaoPrograma area;
	
	/** Indica o ano utilizado na consulta */
	private Integer ano;
	
	/** Indica se a consulta é pelo título da produção */
	private boolean checkTitulo;
	
	/** Indica se a consulta é pelo autor da produção */
	private boolean checkAutor;
	
	/** Indica se a consulta é pela área de concentracao da produção */
	private boolean checkArea;
	
	/** Indica se a consulta é pela linha de pesquisa da produção */
	private boolean checkLinha;
	
	/** Indica se a consulta é pelo projeto de pesquisa da produção */
	private boolean checkProjeto;
	
	/** Indica se a consulta é pelo tipo da produção */
	private boolean checkTipo;
	
	/** Indica se a consulta é pelo subtipo da produção */
	private boolean checkSubtipo;
	
	/** Indica se a consulta é pelo ano de publicação da produção */
	private boolean checkAno;
	
	/**Campos para o filtro da listagem*/
	private String filtroTitulo;
	private String filtroNomeAutor;
	private Long filtroIdArea;
	private Long filtroIdLinha;
	private Long filtroIdProjeto;
	private Long filtroIdTipo;
	private Long filtroIdSubtipo ;
	private Integer filtroAno;
	
	private boolean checkAllProducoes;
	
	/** Indica uma consulta realizada */
	private boolean consultaRealizada;
	
	/**
	 * Construtor padrão
	 */
	public ProducaoRelevanteMBean(){
		obj = new ProducaoRelevante();
		resetConsulta();
	}
	
	/**
	 * Inicializa os objetos da consulta
	 */
	private void resetConsulta(){
		producao = new Producao();
		nomeAutorProducao = null;
		area = new AreaConcentracaoPrograma();
		ano = CalendarUtil.getAnoAtual();
		
		checkAno = false;
		checkArea = false;
		checkAutor = false;
		checkLinha = false;
		checkProjeto = false;
		checkSubtipo = false;
		checkTipo = false;
		checkTitulo = false;
		consultaRealizada = false;
		producoes = new ArrayList<Producao>();
		
		setPaginacao(new PaginacaoListagem(1));
		getPaginacao().setQuantidadeRegistrosPagina(20);
		setPaginaListagem(CADASTRO);
	}
	
	/**
	 * Responsável por redirecionar para a página de listagem
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String entrarRelevanciaProducao() throws DAOException{
		checkTransacao(TRANSACAO);
		
		resetConsulta();
		
		preencherMapaProducoesRelevantes();
		
		consultar();
		
		return redirect(CADASTRO);
	}
	
	@Override
	public String preAlterar() throws Exception {
		return entrarRelevanciaProducao();
	}
	
	/**
	 * Inseri as produções selecionadas no grupo das produções relevantes
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public String inserirProducoes() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO);
		
		preencherMapaProducoesRelevantes();
		
		boolean existeProducao = false;
		boolean producaoSelecionada = false;
		for(Producao p : producoes){
			if(p.isSelecionada()){
				producaoSelecionada = true;
				int qtdProducoesNoAno = 0;
				for(ProducaoRelevante prodRel: mapProdRelevantes.get(p.getTipo().getId())){
					if(CalendarUtil.getAno(prodRel.getProducao().getDataProducao()).equals(CalendarUtil.getAno(p.getDataProducao()))){
						qtdProducoesNoAno++;
					}
				}
				
				if(qtdProducoesNoAno < ProducaoRelevante.MAX_PRODUCOES){
				
					existeProducao = false;
					for(ProducaoRelevante pr : mapProdRelevantes.get(p.getTipo().getId())){
						if(p.getId() == pr.getProducao().getId()){
							existeProducao = true;
							break;
						}
					}
					
					if(!existeProducao){
						ProducaoRelevante producaoRelevante = new ProducaoRelevante();
						producaoRelevante.setProducao(p);
						producaoRelevante.setPrograma(getProgramaAtual());
						producaoRelevante.setNrOrdem(mapProdRelevantes.get(p.getTipo().getId()).size()+1);
						processador.cadastrar(producaoRelevante, qtdProducoesNoAno);
						
						mapProdRelevantes.get(p.getTipo().getId()).add(producaoRelevante);
						
						addMensagemInformacao("A indicação da produção "+ p.getNome()  +", como mais relevante, foi realizada com sucesso.");
					}
				}
				else{
					addMensagemErro("A produção " + p.getNome() + " referente ao ano de " + CalendarUtil.getAno(p.getDataProducao()) + ", não poderá ser inserida como relevante " +
							"pois o título " + p.getTipo().getNome() + " já possue " + ProducaoRelevante.MAX_PRODUCOES + " produções releventes inseridas para o ano citado.");
				}
			}
		}
		
		if(!producaoSelecionada)
			addMensagemErro("É necessária a seleção de pelo menos um registro.");
		
		return consultar();
	}

	/**
	 * Preenche o mapa com as produções relevantes do programa
	 * @throws DAOException
	 */
	private void preencherMapaProducoesRelevantes() throws DAOException {
		mapProdRelevantes = getDao(ProducaoRelevanteDao.class).findByPrograma(getProgramaAtual().getId(),getIdIesCoordenacao());
	}
	
	/**
	 * Responsável por mover uma produção já adicionado para cima
	 * 
	 * @throws DAOException 
	 */
	public void moverCima() throws DAOException{
		checkTransacao(TRANSACAO);
		int nrOrdem = getParameterInt("nrOrdem");
		long idTipo = getParameterLong("idTipo");
		
		if(nrOrdem > 1 && idTipo>0){
			int index = nrOrdem -1;
			int indexBefore = nrOrdem - 2;
			mapProdRelevantes.get(idTipo).get(index).setNrOrdem(nrOrdem-1);
			mapProdRelevantes.get(idTipo).get(indexBefore).setNrOrdem(nrOrdem);
			
			processador.alterar(mapProdRelevantes.get(idTipo).get(index), mapProdRelevantes.get(idTipo).get(indexBefore));
			ordenarByNrOrdem(mapProdRelevantes.get(idTipo));
		}
	}
	
	/**
	 * Responsável por mover uma produção já adicionado para baixo
	 * 
	 * @throws DAOException 
	 */
	public void moverBaixo() throws DAOException{
		checkTransacao(TRANSACAO);
		int nrOrdem = getParameterInt("nrOrdem");
		long idTipo = getParameterLong("idTipo");
		
		if(nrOrdem < mapProdRelevantes.get(idTipo).size() && idTipo>0){
			int index = nrOrdem -1;
			int indexAhead = nrOrdem;
			mapProdRelevantes.get(idTipo).get(index).setNrOrdem(nrOrdem+1);
			mapProdRelevantes.get(idTipo).get(indexAhead).setNrOrdem(nrOrdem);
			
			processador.alterar(mapProdRelevantes.get(idTipo).get(index), mapProdRelevantes.get(idTipo).get(indexAhead));
			ordenarByNrOrdem(mapProdRelevantes.get(idTipo));
		}
	}
	
	/**
	 * Ordena a lista das produções relevantes pelo número de ordem
	 * 
	 * @param producoesRelevantes
	 */
	private void ordenarByNrOrdem(List<ProducaoRelevante> producoesRelevantes){
		Collections.sort(producoesRelevantes, new Comparator<ProducaoRelevante>() {

			@Override
			public int compare(ProducaoRelevante a1, ProducaoRelevante a2) {
				if(a1.getNrOrdem() > a2.getNrOrdem())
					return +1;
				else if(a1.getNrOrdem() < a2.getNrOrdem())
					return -1;
				
				return 0; 
			}
		});
	}
	
	/**
	 * Seleciona ou desmarca todas as produções para importação
	 */
	public void marcarDesmarcarTodas(){
		if(producoes != null && !producoes.isEmpty()){
			for(Producao p : producoes){
				if(!p.isExisteIgual())
					p.setSelecionada(checkAllProducoes);
			}
		}
	}
	
	/**
	 * Responsável por realizar a consulta das produções intelectuais
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String consultar() throws DAOException{
		checkTransacao(TRANSACAO);
		
		filtroTitulo = null;
		filtroNomeAutor = null;
		filtroIdArea = null;
		filtroIdLinha = null;
		filtroIdProjeto = null;
		filtroIdTipo = null;
		filtroIdSubtipo = null;
		filtroAno = null;
		
		ListaMensagens lista = new ListaMensagens();
		
		if(checkAno){
			if(this.ano > 0)
				filtroAno = this.ano;
			else
				lista.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Ano de Publicação");
		}
		
		if(checkTitulo){
			ValidatorUtil.validateRequiredFiltroBusca(producao.getNome(), "Título", lista);
			filtroTitulo = producao.getNome();
		}
		
		if(checkAutor){
			ValidatorUtil.validateRequiredFiltroBusca(nomeAutorProducao, "Autor", lista);
			filtroNomeAutor = nomeAutorProducao;
		}
		
		if(checkTipo){
			ValidatorUtil.validateRequiredFiltroBusca(producao.getTipo(), "Tipo de Produção", lista);
			filtroIdTipo = producao.getTipo().getId();
		}
		
		if(checkSubtipo){
			ValidatorUtil.validateRequiredFiltroBusca(producao.getSubtipo(), "Subtipo de Produção", lista);
			filtroIdSubtipo = producao.getSubtipo().getId();
		}
			
		if(checkArea){
			ValidatorUtil.validateRequiredFiltroBusca(area, "Área de Concentração", lista);
			filtroIdArea = area.getId();
		}
		
		if(checkLinha){
			ValidatorUtil.validateRequiredFiltroBusca(producao.getLinhaPesquisa(), "Linha de Pesquisa", lista);
			filtroIdLinha = producao.getLinhaPesquisa().getId();
		}
		
		if(checkProjeto){
			ValidatorUtil.validateRequiredFiltroBusca(producao.getProjeto(), "Projeto de Pesquisa", lista);
			filtroIdProjeto = producao.getProjeto().getId();
		}
		
		addMensagens(lista);
		
		if(!lista.isEmpty())
			return null;
		
		setPaginacao(new PaginacaoListagem(1));
		carregarDadosListagem();
		
		if(producoes.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return CADASTRO;
	}
	
	/**
	 * Responsável por carregar os dados da listagem
	 * 
	 * @throws DAOException 
	 */
	@Override
	public void carregarDadosListagem() throws DAOException{
		
		
		Long idIes = getIdIesCoordenacao();
		
		producoes = getDao(ProducaoDao.class).consultaProducao(filtroTitulo, getProgramaAtual().getId(), idIes, filtroNomeAutor, filtroIdArea, 
				filtroIdLinha, filtroIdProjeto, filtroIdTipo, filtroIdSubtipo, filtroAno, null, getPaginacao(), null);
		
		boolean relevante = false;
		for(Producao p : producoes){
			relevante = false;
			for(ProducaoRelevante pr : mapProdRelevantes.get(p.getTipo().getId())){
				if(pr.getProducao().getId() == p.getId()){
					relevante = true;
					break;
				}
			}
			
			p.setExisteIgual(relevante);
		}
		
		
		Map<Long, List<AutorProducao>> mapaAutores = getDao(AutorProducaoDao.class).findByProducoes(producoes);		
		if( ! ValidatorUtil.isEmpty(mapaAutores) && ! ValidatorUtil.isEmpty(producoes)) {
			for(Producao p : producoes) {
				if(mapaAutores.containsKey(p.getId())) {
					p.setAutorPrincipal(mapaAutores.get(p.getId()).get(0));
					for(AutorProducao a : mapaAutores.get(p.getId())) {
						if(a.getNumeroOrdem() < p.getAutorPrincipal().getNumeroOrdem()) {
							p.setAutorPrincipal(a);
						}
					}
				}
			}
		}
		
		
		mapProducoes =  new LinkedHashMap<Long, Map<Long, List<Producao>>>();
		
		
		for(Producao p : producoes){
			
			if( ! mapProducoes.containsKey(  p.getTipo().getId()) ) {
				mapProducoes.put(p.getTipo().getId(), new LinkedHashMap<Long, List<Producao>>());
			}
			
			if(!mapProducoes.get(p.getTipo().getId()).containsKey(p.getSubtipo().getId()))
				mapProducoes.get(p.getTipo().getId()).put(p.getSubtipo().getId(), new ArrayList<Producao>());
			
			if(!mapProducoes.get(p.getTipo().getId()).get(p.getSubtipo().getId()).contains(p))
				mapProducoes.get(p.getTipo().getId()).get(p.getSubtipo().getId()).add(p);
		}
	}

	/**
	 * Retorna dizendo se o map das produções relevantes está ou não vazio
	 * 
	 * @return
	 */
	public boolean isMapProdRelevantesVazio() {
		for(Long idTipoProducao : mapProdRelevantes.keySet()){
			if(!mapProdRelevantes.get(idTipoProducao).isEmpty())
				return false;
		}
		return true;
	}

	/**
	 * Responsável por remover uma produção intelectual
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public synchronized String remover() throws DAOException{
		checkTransacao(TRANSACAO);
		
		long idProducao = getParameterLong("id_producao_relevante");

		ProducaoRelevante producaoToDelete = getGenericDao().findByPrimaryKey(ProducaoRelevante.class, idProducao);
		if(producaoToDelete != null){
			processador.remover(producaoToDelete);
		}
		
		addMensagemInformacao("Produção foi desvinculada com sucesso.");
		
		preencherMapaProducoesRelevantes();
		
		return consultar();
	}
	
	/**
	 * Responsável por recuperar todos os tipos de produção intelectual
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getTiposProducao() throws Exception{
		return toSelectItens(getDao(TipoProducaoDao.class).findAtivosFormulariosParaCadastroDeProdIntelectual(), "id", "nome");
	}
	
	/**
	 * Responsável por recuperar todos os tipos de produção intelectual
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getTiposProducaoConsulta() throws Exception{
		List<TipoProducao> tipos = getDao(TipoProducaoDao.class).findAtivosProjetado();
		for(TipoProducao t : tipos){
			if(t.getId() == TipoProducao.TRABALHO_CONCLUSAO){
				tipos.remove(t);
				break;
			}
		}
		return toSelectItens(tipos, "id", "nome");
	}
	
	/**
	 * Recupera todos os subtipos de produção intelectual de acordo com o tipo, utilizado na consulta
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getSubtiposProducaoConsulta() throws Exception{
		if(ValidatorUtil.isEmpty(producao.getTipo()))
			return toSelectItens(getDao(SubtipoProducaoDao.class).findAllProjetado(), "id", "nome");
		
		return toSelectItens(getDao(SubtipoProducaoDao.class).findProjetadoByTipoProducao(producao.getTipo().getId()), "id", "nome");
	}
	
	/**
	 * Recupera todos os projetos de pesquisa
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getProjetosPesquisaConsulta() throws Exception{
		if(checkLinha && producao.getLinhaPesquisa().getId() > 0){
			List<ProjetoPesquisa> projetos = getDao(ProjetoPesquisaDao.class).findByLinhaArea(0, producao.getLinhaPesquisa().getId(), 0, getProgramaAtual().getId());
			return toSelectItens(projetos, "id", "nome");
		}
		
		return toSelectItens(getDao(ProjetoPesquisaDao.class).findByPrograma(getProgramaAtual().getId(), 0), "id", "nome");	
	}
	
	
	/**
	 * Responsável por recuperar todas as áreas de concentração do programa
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasConcentracao() throws Exception{
		Collection<AreaConcentracaoPrograma> areas = getDao(AreaConcentracaoProgramaDao.class).findByPrograma(getProgramaAtual().getId());
		
		return toSelectItens(new ArrayList<AreaConcentracaoPrograma>(areas), "id", "nome");
	}
	
	/**
	 * Responsável por recuperar todas as linhas de pesquisa de uam determinada área de concentração
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getLinhasPesquisaCombo() throws Exception{
		if(checkArea && !ValidatorUtil.isEmpty(area))
			return toSelectItens(getDao(LinhaPesquisaDao.class).findByAreaConcentracao(area.getId()), "id", "nome");

		return toSelectItens(getDao(LinhaPesquisaDao.class).findByPrograma(getProgramaAtual().getId()), "id", "nome");
	}
	
	
	/**
	 * Autocomplete das áreas de conhecimento
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> autocompleteAreasConhecimento(String codigoNome) throws Exception{
		return toSelectItens(getDao(AreaConhecimentoDao.class).findByNomeCodigoTipo(codigoNome, null, true), "id", "nome");
	}
	
	/**
	 * Autocomplete das áreas de conhecimento
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> autocompleteAutor(String nomeCpf) throws Exception{
		return getDao(AutocompleteMBean.class).pessoasByPrograma(nomeCpf, getProgramaAtual().getId());
	}
	
	public boolean isExisteFormulario(){
		return !ValidatorUtil.isEmpty(formulario);
	}
	
	public List<Producao> getProducoes() {
		return producoes;
	}

	public void setProducoes(List<Producao> producoes) {
		this.producoes = producoes;
	}

	public FormularioProducao getFormulario() {
		return formulario;
	}

	public void setFormulario(FormularioProducao formulario) {
		this.formulario = formulario;
	}

	public Producao getProducao() {
		return producao;
	}

	public void setProducao(Producao producao) {
		this.producao = producao;
	}

	public String getNomeAutorProducao() {
		return nomeAutorProducao;
	}

	public void setNomeAutorProducao(String nomeAutorProducao) {
		this.nomeAutorProducao = nomeAutorProducao;
	}

	public AreaConcentracaoPrograma getArea() {
		return area;
	}

	public void setArea(AreaConcentracaoPrograma area) {
		this.area = area;
	}

	public Integer getAno() {
		return ano;
	}

	public void setAno(Integer ano) {
		this.ano = ano;
	}

	public boolean isCheckTitulo() {
		return checkTitulo;
	}

	public void setCheckTitulo(boolean checkTitulo) {
		this.checkTitulo = checkTitulo;
	}

	public boolean isCheckAutor() {
		return checkAutor;
	}

	public void setCheckAutor(boolean checkAutor) {
		this.checkAutor = checkAutor;
	}

	public boolean isCheckArea() {
		return checkArea;
	}

	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
	}

	public boolean isCheckLinha() {
		return checkLinha;
	}

	public void setCheckLinha(boolean checkLinha) {
		this.checkLinha = checkLinha;
	}

	public boolean isCheckProjeto() {
		return checkProjeto;
	}

	public void setCheckProjeto(boolean checkProjeto) {
		this.checkProjeto = checkProjeto;
	}

	public boolean isCheckTipo() {
		return checkTipo;
	}

	public void setCheckTipo(boolean checkTipo) {
		this.checkTipo = checkTipo;
	}

	public boolean isCheckSubtipo() {
		return checkSubtipo;
	}

	public void setCheckSubtipo(boolean checkSubtipo) {
		this.checkSubtipo = checkSubtipo;
	}

	public boolean isCheckAno() {
		return checkAno;
	}

	public void setCheckAno(boolean checkAno) {
		this.checkAno = checkAno;
	}

	public boolean isCheckAllProducoes() {
		return checkAllProducoes;
	}

	public void setCheckAllProducoes(boolean checkAllProducoes) {
		this.checkAllProducoes = checkAllProducoes;
	}

	public HashMap<Long, List<ProducaoRelevante>> getMapProdRelevantes() {
		return mapProdRelevantes;
	}

	public void setMapProdRelevantes(
			HashMap<Long, List<ProducaoRelevante>> mapProdRelevantes) {
		this.mapProdRelevantes = mapProdRelevantes;
	}
	
	/**
	 * Método responsável por verificar se a consulta foi realizada
	 * 
	 * @return
	 */
	public boolean isConsultaRealizada() {
		if(!consultaRealizada){
			consultaRealizada = true;
			return false;
		}
		return consultaRealizada;
	}

	public void setConsultaRealizada(boolean itemAcessado) {
		this.consultaRealizada = itemAcessado;
	}

	public Map<Long, Map<Long, List<Producao>>> getMapProducoes() {
		return mapProducoes;
	}

	public void setMapProducoes(Map<Long, Map<Long, List<Producao>>> mapProducoes) {
		this.mapProducoes = mapProducoes;
	}
	
	/**
	 * Método responsável por selecionar a área de concentração
	 * 
	 * @param e
	 * @throws DAOException
	 */
	public void selecionaAreaConcentracaoBusca(AjaxBehaviorEvent e) throws DAOException {
		producao.setLinhaPesquisa(new LinhaPesquisa());
		producao.setProjeto(new ProjetoPesquisa());
	}
	
	/**
	 * Seleciona uma linha de pesquisa
	 * 
	 * @param e
	 * @throws DAOException
	 */
	public void selecionaLinhaPesquisaConsulta(AjaxBehaviorEvent e)
			throws DAOException {
		if (ValidatorUtil.isEmpty(producao.getLinhaPesquisa()))
			producao.setLinhaPesquisa(new LinhaPesquisa());
		producao.setProjeto(new ProjetoPesquisa());
	}
	
}
