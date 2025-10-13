package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.jsf.recursoInstanciaSuperior.ConsultadorRecursoInstanciaSuperiorMBean;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;

/**
 * Bean responsável pelas ações referentes à Resultados Publicados
 * 
 * @author Taeko Elias
 *
 */
@Named
@SessionScoped
public class ResultadosPublicadosMBean extends AbstractPreenchimentoFichaMBean{

	private static final String TRANSACAO_MINTER_DINTER = "proReitor_FichasPublicadasMinterDinter_consultar";
	private static final String TRANSACAO_CURSOS_NOVOS = "proReitor_FichasPublicadasCursosNovos_consultar";
	private static final String TRANSACAO_AVALIACAO_PROGRAMA = "proReitor_FichasPublicadasProgramas_consultar";

	private static final String RESULTADO_AVALIACAO_PROGRAMA = "/portais/ies/avaliacao/resultadoAvaliacaoPrograma";
	
	/** Responsável pelas consultas de ficha de avaliação */
	@Inject
	private ConsultadorFichaAvaliacaoMBean consultadorFicha;
	
	/** Responsável pelas consultas de reconsideração */
	@Inject
	private ConsultadorReconsideracaoMBean consultadorReconsideracao;
	
	@Inject
	private ConsultadorAvaliacaoMBean consultadorAvaliacao;
	
	@Inject
	private ConsultadorRecursoInstanciaSuperiorMBean consultadorRecurso;
		
	private List<AbstractFichaAvaliacao> resultados;
	
	private List<InstituicaoEnsino> listaIes;
	
	private InstituicaoEnsino ies;
	
	private boolean disableIes;
	
	private boolean checkIes;
	
	private List<Long> iesConsulta;
	
	private void reset(){
		listaIes = new ArrayList<>();
		ies = new InstituicaoEnsino();
		disableIes = checkIes = false;
		resultados = new ArrayList<>();
		iesConsulta = new ArrayList<>();
	}
	
	/**
	 * Método responsável pelas consultas de cursos novos
	 * 
	 * @return
	 * @throws Exception
	 */
	public String consultarCursosNovos() throws Exception{
		checkTransacao(TRANSACAO_CURSOS_NOVOS);
		
		inicializarConsultador();
		
		consultadorFicha.setObj(new FichaAvaliacaoProposta());
		consultadorFicha.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS));
		consultadorFicha.setDescricao("Resultados Publicados Cursos Novos");
		consultadorFicha.setExibirSituacao(true);
		consultadorFicha.setConsiderarSituacaoProposta(true);
		consultadorFicha.setDisableSituacao(true);
		consultadorFicha.setSituacoesAvaliacao(new ArrayList<SelectItem>());
		consultadorFicha.getSituacoesAvaliacao().add(new SelectItem(TipoSituacaoProposta.RESULTADO_PUBLICADO_AVALIACAO, TipoSituacaoProposta.RESULTADO_PUBLICADO_AVALIACAO_DESC));
		consultadorFicha.setSituacoesAvaliacaoConsulta(new ArrayList<Long>());
		consultadorFicha.getSituacoesAvaliacaoConsulta().add(TipoSituacaoProposta.RESULTADO_PUBLICADO_AVALIACAO);

		consultadorFicha.setExibeFiltroAreaAvaliacaoSubmissao(true);
		consultadorFicha.setExibeResultadoAreaAvaliacao(true);
		consultadorFicha.setExibeResultadoAreaAvaliacaoSubmissao(true);
		
		return consultadorFicha.consultar();
	}
	
	/**
	 * Método responsável pelas consultas de Minter/Dinter
	 * 
	 * @return
	 * @throws Exception
	 */
	public String consultarMinterDinter() throws Exception{
		checkTransacao(TRANSACAO_MINTER_DINTER);
		
		inicializarConsultador();
		
		consultadorFicha.setDescricao("Resultados Publicados Minter/Dinter");
		consultadorFicha.setObj(new FichaAvaliacaoMinterDinter());
		consultadorFicha.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER));
		consultadorFicha.setExibirSituacao(true);
		consultadorFicha.setConsiderarSituacaoProposta(true);
		consultadorFicha.setDisableSituacao(true);
		consultadorFicha.setSituacoesAvaliacao(new ArrayList<SelectItem>());
		consultadorFicha.getSituacoesAvaliacao().add(new SelectItem(TipoSituacaoProjeto.RESULTADO_PUBLICADO_AVALIACAO, TipoSituacaoProjeto.RESULTADO_PUBLICADO_AVALIACAO_DESC));
		consultadorFicha.setSituacoesAvaliacaoConsulta(new ArrayList<Long>());
		consultadorFicha.getSituacoesAvaliacaoConsulta().add(TipoSituacaoProjeto.RESULTADO_PUBLICADO_AVALIACAO);

		
		return consultadorFicha.consultar();
	}
	
	public String consultarAvaliacaoPrograma() throws Exception {
		checkTransacao(TRANSACAO_AVALIACAO_PROGRAMA);
		
		reset();
		consultadorRecurso.reset();
		consultadorAvaliacao.reset();
		consultadorAvaliacao.setObj(new FichaAvaliacaoPrograma());
		consultadorAvaliacao.setExibeNumeroAno(false);
		consultadorAvaliacao.setExibeReconsideracao(false);
		consultadorAvaliacao.setExibeRelatorioLote(false);
		consultadorAvaliacao.setExibeSelecionaMultiplos(false);
		consultadorAvaliacao.setExibeSituacao(false);
		consultadorAvaliacao.setExibeIes(false);
		consultadorAvaliacao.setSomenteReconsideracao(false);
		
		consultadorAvaliacao.setCheckTipo(true);
		consultadorAvaliacao.setDisableTipoAvaliacao(true);
		consultadorAvaliacao.setDisableCheckTipoAvaliacao(true);
		consultadorAvaliacao.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS));
		
		if (getModuloObjAtual().isPortalProReitor()){
			boolean variasIes = getUsuarioLogado().getProReitor().getInstituicoes().size() > 1;
			
			checkIes = !variasIes;
			disableIes = !variasIes;
			ies = variasIes ? new InstituicaoEnsino() : getUsuarioLogado().getProReitor().getInstituicoes().get(0);
			listaIes = getUsuarioLogado().getProReitor().getInstituicoes();
		}
		
		consultadorAvaliacao.iniciarConversacao();
		return redirect(RESULTADO_AVALIACAO_PROGRAMA);
	}
	
	public String consultarResultados() throws Exception{
		iesConsulta = new ArrayList<>();
		
		boolean erroFiltrosConsultador = consultadorAvaliacao.validaFiltros();
		erros = new ListaMensagens();
		if (checkIes){
			if (ValidatorUtil.validateRequiredFiltroBusca(ies, "Instituição de Ensino Superior", erros))
				iesConsulta.add(ies.getId());
		} else {
			iesConsulta.addAll(SucupiraUtil.getIdsObjetos(listaIes));
		}
		
		if (!erros.isEmpty() || !erroFiltrosConsultador){
			addMensagens(erros);
			return null;
		}
		
		carregarDadosListagem();
		
		if (resultados.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		if (consultadorAvaliacao.isAvaliacaoPrograma())
			return RESULTADO_AVALIACAO_PROGRAMA;
			
		return null;
	}
	
	@Override
	public void carregarDadosListagem() throws Exception {
		if (consultadorAvaliacao.isAvaliacaoPrograma()){
			resultados = getDao(FichaAvaliacaoProgramaDao.class).findResultadoPublicado(iesConsulta, null, consultadorAvaliacao.getNomeProgramaConsulta(), 
					consultadorAvaliacao.getIdModalidadeConsulta(), consultadorAvaliacao.getIdPeriodoConsulta(), consultadorAvaliacao.getIdEtapaConsulta(),
					consultadorAvaliacao.getIdAreaConsulta(), consultadorAvaliacao.isSomenteReconsideracao(), consultadorAvaliacao.getComponentePaginacao().getPaginacao());
		}
	}
	
	public List<SelectItem> getInstituicoes(){
		return toSelectItens(listaIes, "id", "nomeSigla");
	}
	
	/**
	 * Inicializa a consulta
	 */
	private void inicializarConsultador(){
		consultadorFicha.reset();
		consultadorFicha.setCheckTipo(true);
		consultadorFicha.setDisabledTipo(true);
		consultadorFicha.setExibirIesCombo(true);
		consultadorFicha.setPublicados(true);
		consultadorFicha.setConsiderarPeriodo(false);
		consultadorFicha.setDesconsiderarSituacoesFicha(true);
		consultadorFicha.setSituacoesAvaliacaoConsulta(new ArrayList<Long>());
		consultadorFicha.setExibirSituacaoFicha(false);
		consultadorFicha.setBloqueioSelecionar(true);
		consultadorFicha.setConsiderarSituacaoProposta(false);
		consultadorFicha.setListarAvaliadas(true);
		
		boolean variasIes = getUsuarioLogado().getProReitor().getInstituicoes().size() > 1;
		
		consultadorFicha.setDisableIes(!variasIes);
		consultadorFicha.setCheckIes(!variasIes);
		consultadorFicha.setIes(variasIes ? new InstituicaoEnsino() : getUsuarioLogado().getProReitor().getInstituicoes().get(0));
		consultadorFicha.setListaIes(getUsuarioLogado().getProReitor().getInstituicoes());
	}
	
	/**
	 * Inicializa a consulta de reconsideração
	 */
	private void inicializarConsultadorReconsideracao(){
		consultadorReconsideracao.reset();
		consultadorReconsideracao.setBloqueioSelecionar(true);
		consultadorReconsideracao.setDisabledTipo(true);
		consultadorReconsideracao.setCheckTipo(true);
		consultadorReconsideracao.setExibirSituacao(false);
		consultadorReconsideracao.setExibirSituacaoFicha(false);
		consultadorReconsideracao.setExibirPeriodoEtapa(false);
		consultadorReconsideracao.setExibirTipo(false);
		consultadorReconsideracao.setApenasResultadosPublicados(true);
		
		if(!getUsuarioLogado().isUsuarioDav() && getUsuarioLogado().proReitor()){
			if(getUsuarioLogado().getProReitor().getInstituicoes().size() > 1){
				consultadorReconsideracao.setExibirIesCombo(true);
				consultadorReconsideracao.setIes(new InstituicaoEnsino());
				consultadorReconsideracao.setListaIes(getUsuarioLogado().getProReitor().getInstituicoes());
			}else{
				consultadorReconsideracao.setDisableIes(true);
				consultadorReconsideracao.setCheckIes(true);
				consultadorReconsideracao.setIes(getUsuarioLogado().getProReitor().getIesAtual());
			}
		}
	}
	
	/**
	 * Método responsável pela listagem de cursos novo em 
	 * propostas de reconsideração
	 * 
	 * @return
	 * @throws Exception
	 */
	public String listarResultadosReconsideracaoCursosNovos() throws Exception{
		checkTransacao(TRANSACAO_CURSOS_NOVOS);
		
		inicializarConsultadorReconsideracao();
		
		consultadorReconsideracao.setExibirSituacao(true);
		consultadorReconsideracao.setCheckSituacao(true);
		consultadorReconsideracao.setDisableSituacao(true);
		consultadorReconsideracao.setSituacao(TipoSituacaoProposta.RESULTADO_PUBLICADO_RECONSIDERACAO);
		consultadorReconsideracao.getListaSituacoes().add(TipoSituacaoProposta.RESULTADO_PUBLICADO_RECONSIDERACAO);
		
		List<SelectItem> situacoes = new ArrayList<SelectItem>();
		situacoes.add(new SelectItem(TipoSituacaoProposta.RESULTADO_PUBLICADO_RECONSIDERACAO, TipoSituacaoProposta.RESULTADO_PUBLICADO_RECONSIDERACAO_DESC));
		consultadorReconsideracao.setComboSituacaoAvaliacao(situacoes);
		
		consultadorReconsideracao.setDescricao("Resultados Publicados de Propostas em Reconsideração");
		
		consultadorReconsideracao.setObj(new FichaAvaliacaoProposta());
		consultadorReconsideracao.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS));
		
		consultadorReconsideracao.setExibeFiltroAreaAvaliacaoSubmissao(true);
		consultadorReconsideracao.setExibeResultadoAreaAvaliacao(true);
		consultadorReconsideracao.setExibeResultadoAreaAvaliacaoSubmissao(true);
		
		return consultadorReconsideracao.consultar();
	}
	
	/**
	 * Método responsável pela listagem de Minter/Dinter em projetos de 
	 * reconsideração
	 * 
	 * @return
	 * @throws Exception
	 */
	public String listarResultadosReconsideracaoMinterDinter() throws Exception{
		checkTransacao(TRANSACAO_MINTER_DINTER);
		
		inicializarConsultadorReconsideracao();
		
		consultadorReconsideracao.setExibirSituacao(true);
		consultadorReconsideracao.setCheckSituacao(true);
		consultadorReconsideracao.setDisableSituacao(true);
		consultadorReconsideracao.setSituacao(TipoSituacaoProjeto.RESULTADO_PUBLICADO_RECONSIDERACAO);
		consultadorReconsideracao.getListaSituacoes().add(TipoSituacaoProjeto.RESULTADO_PUBLICADO_RECONSIDERACAO);
		
		List<SelectItem> situacoes = new ArrayList<SelectItem>();
		situacoes.add(new SelectItem(TipoSituacaoProjeto.RESULTADO_PUBLICADO_RECONSIDERACAO, TipoSituacaoProjeto.RESULTADO_PUBLICADO_RECONSIDERACAO_DESC));
		consultadorReconsideracao.setComboSituacaoAvaliacao(situacoes);
		consultadorReconsideracao.setDescricao("Resultados Publicados de Projetos em Reconsideração");
		
		consultadorReconsideracao.setObj(new FichaAvaliacaoMinterDinter());
		consultadorReconsideracao.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER));
		
		return consultadorReconsideracao.consultar();
	}
	
	public String listarResultadosReconsideracaoAvaliacaoPrograma() throws Exception {
		checkTransacao(TRANSACAO_AVALIACAO_PROGRAMA);
		
		reset();
		
		consultadorAvaliacao.reset();
		consultadorAvaliacao.setObj(new FichaAvaliacaoPrograma());
		consultadorAvaliacao.setExibeNumeroAno(false);
		consultadorAvaliacao.setExibeReconsideracao(false);
		consultadorAvaliacao.setExibeRelatorioLote(false);
		consultadorAvaliacao.setExibeSelecionaMultiplos(false);
		consultadorAvaliacao.setExibeSituacao(false);
		consultadorAvaliacao.setExibeIes(false);
		consultadorAvaliacao.setSomenteReconsideracao(true);
		
		consultadorAvaliacao.setCheckTipo(true);
		consultadorAvaliacao.setDisableTipoAvaliacao(true);
		consultadorAvaliacao.setDisableCheckTipoAvaliacao(true);
		consultadorAvaliacao.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS));
		
		if (getModuloObjAtual().isPortalProReitor()){
			boolean variasIes = getUsuarioLogado().getProReitor().getInstituicoes().size() > 1;
			
			checkIes = !variasIes;
			disableIes = !variasIes;
			ies = variasIes ? new InstituicaoEnsino() : getUsuarioLogado().getProReitor().getInstituicoes().get(0);
			listaIes = getUsuarioLogado().getProReitor().getInstituicoes();
		}
		
		consultadorAvaliacao.iniciarConversacao();
		return redirect(RESULTADO_AVALIACAO_PROGRAMA);
	}

	public ConsultadorAvaliacaoMBean getConsultadorAvaliacao() {
		return consultadorAvaliacao;
	}

	public void setConsultadorAvaliacao(ConsultadorAvaliacaoMBean consultadorAvaliacao) {
		this.consultadorAvaliacao = consultadorAvaliacao;
	}

	public List<AbstractFichaAvaliacao> getResultados() {
		return resultados;
	}

	public void setResultados(List<AbstractFichaAvaliacao> resultados) {
		this.resultados = resultados;
	}

	public InstituicaoEnsino getIes() {
		return ies;
	}

	public void setIes(InstituicaoEnsino ies) {
		this.ies = ies;
	}

	public boolean isDisableIes() {
		return disableIes;
	}

	public void setDisableIes(boolean disableIes) {
		this.disableIes = disableIes;
	}

	public boolean isCheckIes() {
		return checkIes;
	}

	public void setCheckIes(boolean checkIes) {
		this.checkIes = checkIes;
	}
	
}