package br.gov.capes.sucupira.publico.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map.Entry;

import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.sucupira.avaliacao.dao.ContextoRelacionamentoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.DocumentoAvaliacaoArea;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.jsf.AbstractPreenchimentoFichaMBean;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.curso.dominio.CursoConceito;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;

@Named
@ViewScoped
public class ConsultaPublicaFichaAvaliacaoMBean extends AbstractPreenchimentoFichaMBean {
	public final static String INDEX = "/public/index";
	private static final String LISTAGEM = "/public/consultas/avaliacao/consultaFichaAvaliacao.xhtml";
	
	private boolean checkInstituicao;
	private boolean checkPrograma;
	private boolean checkAreaAvaliacao;
	private boolean checkModalidade;
	
	private PeriodoAvaliacao periodo;
	private InstituicaoEnsino instituicaoEnsino;
	private Programa programa;
	private List<Programa> listaProgramas;
	private AreaAvaliacao areaAvaliacao;
	private ProgramaModalidade modalidade;
	
	private TipoAvaliacao tipo;
	
	private long idPeriodoConsulta;
	private long idIesConsulta;
	private List<Long> listaIdProgramasConsulta;
	private long idAreaConsulta;
	private long idModalidadeConsulta;
	
	private List<AbstractFichaAvaliacao> fichas;
	
	private DocumentoAvaliacaoArea relatorioArea;
	private DocumentoAvaliacaoArea relatorioAreaReconsideracao;
	private FichaAvaliacaoProposta informacoesFichaProposta;
	
	public ConsultaPublicaFichaAvaliacaoMBean() {
		reset();
	}
	
	public void reset() {
		checkInstituicao = false;
		checkPrograma = false;
		checkAreaAvaliacao = false;
		checkModalidade = false;
		
		periodo = new PeriodoAvaliacao();
		instituicaoEnsino = new InstituicaoEnsino();
		programa = new Programa();
		listaProgramas = new ArrayList<Programa>();
		areaAvaliacao = new AreaAvaliacao();
		modalidade = new ProgramaModalidade();
		
		tipo = new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
		
		resetFiltrosConsulta();
		getPaginacao().setPaginaAtual(1);
		
		fichas = new ArrayList<AbstractFichaAvaliacao>();
		
		relatorioArea = new DocumentoAvaliacaoArea();
		relatorioAreaReconsideracao = new DocumentoAvaliacaoArea();
		informacoesFichaProposta = new FichaAvaliacaoProposta();
	}
	
	public void resetFiltrosConsulta() {
		idPeriodoConsulta = 0;
		idIesConsulta = 0;
		listaIdProgramasConsulta = new ArrayList<Long>();
		idAreaConsulta = 0;
		idModalidadeConsulta = 0;
	}
	
	public boolean validaFiltros() {
		resetFiltrosConsulta();
		ListaMensagens erros = new ListaMensagens();
		
		if (ValidatorUtil.validateRequiredFiltroBusca(periodo, "Período da Avaliação", erros))
			idPeriodoConsulta = periodo.getId();
		
		if (checkInstituicao) {
			if (ValidatorUtil.validateRequiredFiltroBusca(instituicaoEnsino, "Instituição de Ensino", erros))
				idIesConsulta = instituicaoEnsino.getId();
		}
		
		if (checkPrograma) {
			if (ValidatorUtil.validateRequiredFiltroBusca(listaProgramas, "Programa", erros))
				listaIdProgramasConsulta.addAll(SucupiraUtil.getIdsObjetos(listaProgramas));
		}
		
		if (checkAreaAvaliacao) {
			if (ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", erros))
				idAreaConsulta = areaAvaliacao.getId();
		}
		
		if (checkModalidade) {
			if (ValidatorUtil.validateRequiredFiltroBusca(modalidade, "Modalidade", erros))
				idModalidadeConsulta = modalidade.getId();
		}
		
		if (!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		
		return true;
	}
	
	public String consultar() throws Exception {
		
		fichas = new ArrayList<AbstractFichaAvaliacao>();
		
		if(!validaFiltros())
			return null;
		
		carregarDadosListagem();
		
		if (fichas.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		return LISTAGEM;
	}
	
	@Override
	public void carregarDadosListagem() {
		fichas = getDao(FichaAvaliacaoProgramaDao.class).findFichasPortalPublico(idPeriodoConsulta, idIesConsulta, listaIdProgramasConsulta, idAreaConsulta, 
					idModalidadeConsulta, getPaginacao());
	}
	
	public void gerarXLS() throws IOException {
		
		fichas = new ArrayList<AbstractFichaAvaliacao>();
		
		if(!validaFiltros())
			return;
		
		fichas = getDao(FichaAvaliacaoProgramaDao.class).findFichasPortalPublico(idPeriodoConsulta, idIesConsulta, listaIdProgramasConsulta, idAreaConsulta, 
				idModalidadeConsulta, null);
		
		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[] {"Código do Programa", "Programa", "Instituição de Ensino", "Sigla da IES", "Modalidade", "Área de Avaliação", "Nota da Avaliação"});
		
		for (AbstractFichaAvaliacao f : fichas) {
			linhas.add(new String[] {f.getPrograma().getCodigo(), f.getPrograma().getNome(), f.getPrograma().getIesPrincipal().getNmPessoa(), 
				f.getPrograma().getIesPrincipal().getSgInstituicaoEnsino(), f.getPrograma().getModalidade().getSiglaModalidade(f.getPrograma().getModalidade().getId()), 
				f.getPrograma().getAreaConhecimento().getAreaAvaliacao().getNome(), 
				ValidatorUtil.isNotEmpty(f.getPreenchimentoFicha().getReconsideracao().getDataDisponivel()) ? String.valueOf(f.getPreenchimentoFicha().getReconsideracao().getNotaMestradoCtc()) 
						: ValidatorUtil.isNotEmpty(f.getPreenchimentoFicha().getDataDisponivel()) ? String.valueOf(f.getPreenchimentoFicha().getNotaCtc()) 
						: "-"
			});
		}
		
		SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
	}
	
	public String cancelarConsulta(){
		finalizarOperacao();
		return INDEX;
	}
	
	public void visualizar() throws ConfiguracaoAmbienteException, DAOException, ServicoDocumentosException, IOException {
		Long idFicha = getParameterLong("idFicha");
		
		getGenericDao().checkExitencia(FichaAvaliacaoPrograma.class, idFicha);
		AbstractFichaAvaliacao abstractFicha = getGenericDao().findByPrimaryKey(FichaAvaliacaoPrograma.class, idFicha);
		
		super.carregaDadosFichaAreaAvaliacao(abstractFicha);
		super.carregarDadosComplementares(true);
		
		obj.getPreenchimentoFicha().setComissaoAvaliacao(getDao(ContextoRelacionamentoDao.class).findConsultoresAvaliacaoPrograma(obj.getPreenchimentoFicha().getId()));
		
		if(isExisteReconsideracao())
			obj.getPreenchimentoFicha().getReconsideracao().setComissaoReconsideracao(getDao(ContextoRelacionamentoDao.class).findConsultoresReconsideracaoPrograma(obj.getPreenchimentoFicha().getId()));

	}
	
	/**
	 * Método responsável por retornar o topo de coordenador
	 * 
	 * @param consultor
	 * @return
	 */
	private void verificaTituloArea (Pessoa consultor, int i){
		String nmConsultor = obj.getPreenchimentoFicha().getComissaoAvaliacao().get(i).getRelacionamento().getSubPapel().getPessoa().getNmPessoa();
		
		if (ValidatorUtil.isNotEmpty(obj.getFichaArea().getArea().getCoordenador()) && obj.getFichaArea().getArea().getCoordenador().equals(consultor))
			obj.getPreenchimentoFicha().getComissaoAvaliacao().get(i).getRelacionamento().getSubPapel().getPessoa().setNmPessoa(nmConsultor += " (Coordenador de Área)");
		else if (ValidatorUtil.isNotEmpty(obj.getFichaArea().getArea().getAdjunto()) && obj.getFichaArea().getArea().getAdjunto().equals(consultor))
			obj.getPreenchimentoFicha().getComissaoAvaliacao().get(i).getRelacionamento().getSubPapel().getPessoa().setNmPessoa(nmConsultor += " (Coordenador Adjunto de Programas Acadêmicos)");
		else if (ValidatorUtil.isNotEmpty(obj.getFichaArea().getArea().getAdjuntoProfissional()) && obj.getFichaArea().getArea().getAdjuntoProfissional().equals(consultor))
			obj.getPreenchimentoFicha().getComissaoAvaliacao().get(i).getRelacionamento().getSubPapel().getPessoa().setNmPessoa(nmConsultor += " (Coordenador Adjunto de Programas Profissionais)");
	}
	
	/**
	 * Método responsável por retornar o topo de coordenador
	 * 
	 * @param consultor
	 * @return
	 */
	private void verificaTituloAreaReconsideracao (Pessoa consultor, int i){
		String nmConsultor = obj.getPreenchimentoFicha().getReconsideracao().getComissaoReconsideracao().get(i).getRelacionamento().getSubPapel().getPessoa().getNmPessoa();
		
		if (ValidatorUtil.isNotEmpty(obj.getFichaArea().getArea().getCoordenador()) && obj.getFichaArea().getArea().getCoordenador().equals(consultor))
			obj.getPreenchimentoFicha().getReconsideracao().getComissaoReconsideracao().get(i).getRelacionamento().getSubPapel().getPessoa().setNmPessoa(nmConsultor += " (Coordenador de Área)");
		else if (ValidatorUtil.isNotEmpty(obj.getFichaArea().getArea().getAdjunto()) && obj.getFichaArea().getArea().getAdjunto().equals(consultor))
			obj.getPreenchimentoFicha().getReconsideracao().getComissaoReconsideracao().get(i).getRelacionamento().getSubPapel().getPessoa().setNmPessoa(nmConsultor += " (Coordenador Adjunto de Programas Acadêmicos)");
		else if (ValidatorUtil.isNotEmpty(obj.getFichaArea().getArea().getAdjuntoProfissional()) && obj.getFichaArea().getArea().getAdjuntoProfissional().equals(consultor))
			obj.getPreenchimentoFicha().getReconsideracao().getComissaoReconsideracao().get(i).getRelacionamento().getSubPapel().getPessoa().setNmPessoa(nmConsultor += " (Coordenador Adjunto de Programas Profissionais)");
	}
	
	/**
	 * Adicionar um programa a lista de programas selecionados
	 * @param e
	 */
	public void adicionaPrograma(AjaxBehaviorEvent e){
		if(ValidatorUtil.isNotEmpty(programa)){
			checkPrograma = true;
			if (!listaProgramas.contains(programa))
				listaProgramas.add(programa);
			programa = new Programa();
		}
	}
	
	/**
	 * Remove um programa da lista de programas selecionados
	 * @param prog
	 */
	public void removerPrograma(Programa prog){
		listaProgramas.remove(prog);
	}
	
	/**
	 * Autocomplete dos programas
	 * 
	 * @param codigoNome
	 * @param idIes
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> autocompleteProgramas(String nomeCodigo) throws Exception{
		if (ValidatorUtil.isNotEmpty(instituicaoEnsino))
			return toSelectItens(getDao(ProgramaDao.class).findByCodigoNomeIES(nomeCodigo, instituicaoEnsino.getId()),"id","descricao");
		else
			return toSelectItens(getDao(ProgramaDao.class).findCodigoNome(nomeCodigo, true), "id", "descricao");
	}

	/**
	 * Responsável por recuperar todos os períodos de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getPeriodosAvaliacao() throws Exception {
		
		long[] ids = ParametroHelper.getInstance().getParametroLongArray(ParametrosGerais.PERIODOS_AVALIACAO_QUADRIENAL);
		
		if(ValidatorUtil.isNotEmpty(ids))
			return toSelectItens(getDao(PeriodoAvaliacaoDao.class)
					.findPeriodoByIdsETipoAvalTipoEtapaSubEtapa(getTipo().getId(), 0, SubtipoEtapa.ANALISE, ids), "id", "nmPeriodoAvaliacao");
		else
			return toSelectItens(getDao(PeriodoAvaliacaoDao.class).findPeriodoByTipoAvalTipoEtapaSubEtapa(getTipo().getId(), 0, SubtipoEtapa.ANALISE), "id", "nmPeriodoAvaliacao");
		
	}
	
	/**
	 * Retorna os anos que os cursos do programa avaliado receberam conceitos
	 * obs.: utilizar apenas quando na avaliação de programa
	 * 
	 * @return
	 */
	public List<Integer> getAnosCursoConceito(){
		List<Integer> anos = new ArrayList<Integer>();
		if(isAvaliacaoPrograma() && ValidatorUtil.isNotEmpty(getFichaPrograma().getPrograma().getCursos())){
			for (Curso c : getFichaPrograma().getPrograma().getCursos())
				if (ValidatorUtil.isNotEmpty(c.getAnoConceito())){
					for (Entry<Integer,CursoConceito> par : c.getAnoConceito().entrySet())
						if (!anos.contains(par.getKey()))
							anos.add(par.getKey());
				}
		}
		Collections.sort(anos);
		return anos;
	}
	
	public boolean isExisteReconsideracao(){
		if (ValidatorUtil.isNotEmpty(obj.getPreenchimentoFicha().getReconsideracao()))
			if (ValidatorUtil.isNotEmpty(obj.getPreenchimentoFicha().getReconsideracao().getDataDisponivel()))
				return true;
		return false;
	}
	
	/**
	 * Retorna os valores possíveis para conceito do programa
	 * 
	 * @return
	 */
	public List<SelectItem> getComboCursoConceito() {
		return CursoConceito.getAllComboCursoConceito();
	}

	public boolean isCheckInstituicao() {
		return checkInstituicao;
	}

	public void setCheckInstituicao(boolean checkInstituicao) {
		this.checkInstituicao = checkInstituicao;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public boolean isCheckAreaAvaliacao() {
		return checkAreaAvaliacao;
	}

	public void setCheckAreaAvaliacao(boolean checkAreaAvaliacao) {
		this.checkAreaAvaliacao = checkAreaAvaliacao;
	}

	public boolean isCheckModalidade() {
		return checkModalidade;
	}

	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}

	public PeriodoAvaliacao getPeriodo() {
		return periodo;
	}

	public void setPeriodo(PeriodoAvaliacao periodo) {
		this.periodo = periodo;
	}

	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public List<Programa> getListaProgramas() {
		return listaProgramas;
	}

	public void setListaProgramas(List<Programa> listaProgramas) {
		this.listaProgramas = listaProgramas;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public ProgramaModalidade getModalidade() {
		return modalidade;
	}

	public void setModalidade(ProgramaModalidade modalidade) {
		this.modalidade = modalidade;
	}
	
	public TipoAvaliacao getTipo() {
		return tipo;
	}

	public void setTipo(TipoAvaliacao tipo) {
		this.tipo = tipo;
	}

	public long getIdPeriodoConsulta() {
		return idPeriodoConsulta;
	}

	public void setIdPeriodoConsulta(long idPeriodoConsulta) {
		this.idPeriodoConsulta = idPeriodoConsulta;
	}

	public long getIdIesConsulta() {
		return idIesConsulta;
	}

	public void setIdIesConsulta(long idIesConsulta) {
		this.idIesConsulta = idIesConsulta;
	}

	public List<Long> getListaIdProgramasConsulta() {
		return listaIdProgramasConsulta;
	}

	public void setListaIdProgramasConsulta(List<Long> listaIdProgramasConsulta) {
		this.listaIdProgramasConsulta = listaIdProgramasConsulta;
	}

	public long getIdAreaConsulta() {
		return idAreaConsulta;
	}

	public void setIdAreaConsulta(long idAreaConsulta) {
		this.idAreaConsulta = idAreaConsulta;
	}

	public long getIdModalidadeConsulta() {
		return idModalidadeConsulta;
	}

	public void setIdModalidadeConsulta(long idModalidadeConsulta) {
		this.idModalidadeConsulta = idModalidadeConsulta;
	}

	public List<AbstractFichaAvaliacao> getFichas() {
		return fichas;
	}

	public void setFichas(List<AbstractFichaAvaliacao> fichas) {
		this.fichas = fichas;
	}

	public DocumentoAvaliacaoArea getRelatorioArea() {
		return relatorioArea;
	}

	public void setRelatorioArea(DocumentoAvaliacaoArea relatorioArea) {
		this.relatorioArea = relatorioArea;
	}

	public DocumentoAvaliacaoArea getRelatorioAreaReconsideracao() {
		return relatorioAreaReconsideracao;
	}

	public void setRelatorioAreaReconsideracao(DocumentoAvaliacaoArea relatorioAreaReconsideracao) {
		this.relatorioAreaReconsideracao = relatorioAreaReconsideracao;
	}

	public FichaAvaliacaoProposta getInformacoesFichaProposta() {
		return informacoesFichaProposta;
	}

	public void setInformacoesFichaProposta(FichaAvaliacaoProposta informacoesFichaProposta) {
		this.informacoesFichaProposta = informacoesFichaProposta;
	}
}