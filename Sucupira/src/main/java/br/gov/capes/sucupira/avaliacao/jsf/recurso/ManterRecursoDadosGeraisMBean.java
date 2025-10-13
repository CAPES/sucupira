package br.gov.capes.sucupira.avaliacao.jsf.recurso;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.event.ActionEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.omnifaces.cdi.ViewScoped;

import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.TipoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.Recurso;
import br.gov.capes.sucupira.avaliacao.dominio.RecursoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.RecursoAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.mensagem.MensagemNegocioRecurso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.TabButtonMBean;

@Named
@ViewScoped
public class ManterRecursoDadosGeraisMBean extends SucupiraMBean<Recurso> implements TabButtonMBean, Serializable {

	private static final String FORM = "/gestao_recursos/manutencaoRecurso/dadosGerais";
	
	@EJB
	private TipoAvaliacaoDao tipoAvaliacaoDao;
	
	@Inject
	private FichaAvaliacaoProgramaDao fichaProgramaDao;
	
	@Inject 
	private ControladorPaginacaoListagem controladorPaginacao;
	
	@Inject
	private ControladorManterRecursoMBean controlador;
	
	private String processoSei;
	
	private Date dataRecurso;
	
	private TipoAvaliacao tipo;
	
	private PeriodoAvaliacao periodo;
	
	private Long numProposta;
	
	private Integer anoProposta;
	
	private InstituicaoEnsino instituicaoEnsino;
	
	private Programa programa;
	
	private long idAreaAvaliacao;
	
	private long idModalidade;
	
	private boolean checkInstituicaoEnsino;
	
	private boolean checkPrograma;
	
	private boolean checkAreaAvaliacao;
	
	private boolean checkModalidade;
	
	private long idIesConsulta;
	
	private long idProgramaConsulta;
	
	private String nmProgramaConsulta;
	
	private long idAreaConsulta;
	
	private long idModalidadeConsulta;
	
	private List<AbstractFichaAvaliacao> listaProgramas;
	
	private AbstractFichaAvaliacao fichaSelecionada;
	
	public ManterRecursoDadosGeraisMBean() {
	}

	@PostConstruct
	private void init(){
		obj = controlador.getObj();
		if (obj != null){
			processoSei = obj.getNumeroProcessoSei();
			dataRecurso = obj.getDataRecurso();
			tipo = CloneUtil.clone(obj.getTipoAvaliacao());
			periodo = CloneUtil.clone(obj.getPeriodoAvaliacao());
			fichaSelecionada = CloneUtil.clone(obj.getFichaAvaliacao());
		} else {
			processoSei = "";
			dataRecurso = null;
			tipo = new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
			periodo = new PeriodoAvaliacao();
			
			fichaSelecionada = null;
		}
		
		checkAreaAvaliacao = checkInstituicaoEnsino = checkModalidade = checkPrograma = false;
		
		instituicaoEnsino = new InstituicaoEnsino();
		programa = new Programa();
		idAreaAvaliacao = 0;
		idModalidade = 0;
		listaProgramas = new ArrayList<>();
		
		numProposta = null;
		anoProposta = null;
		
		controladorPaginacao.iniciarConversacao();
	}
	
	@Override
	public boolean valida() {
		erros = new ListaMensagens();
		
		if (ValidatorUtil.validateRequired(processoSei, "Número Processo SEI", erros)){
			if (processoSei.length() != 17)
				erros.addErro("%s : O campo deve possuir 17 caracteres.", "Número Processo SEI");
			try {
				long numToLong = Long.valueOf(processoSei);
			} catch (NumberFormatException e) {
				erros.addErro(MensagensArquitetura.NUMERO_FORMATO_INVALIDO, "Número Processo SEI", processoSei);
			}
		}
		ValidatorUtil.validateCampoDate(dataRecurso, "Data do Recurso", erros);
		ValidatorUtil.validateRequiredData(dataRecurso,"Data do Recurso",erros);
		ValidatorUtil.validateRequired(tipo, "Tipo do Recurso", erros);
		ValidatorUtil.validateRequired(periodo, "Período de Avaliação", erros);
		
		if (tipo.isPrograma() && ValidatorUtil.isEmpty(fichaSelecionada))
			erros.addErro(MensagemNegocioRecurso.MSG007.getMsg());
		
		if (tipo.isCursosNovos() && ValidatorUtil.isEmpty(fichaSelecionada))
			erros.addErro(MensagemNegocioRecurso.MSG021.getMsg());
		
		/*if (erros.isEmpty())
			return true;*/
		
		addMensagens(erros);
		return erros.isEmpty();
	}

	@Override
	public String iniciaAba() {	
		return redirect(FORM);
	}
	
	@Override
	public void carregaObj() {
		
		if (obj != null){
			if (!obj.getTipoAvaliacao().equals(tipo)){
				obj = verificaRepopulaRecurso(obj);
			} 
		} else {
			if (tipo.isPrograma()){
				obj = new RecursoAvaliacaoPrograma();
			} else {
				obj = new RecursoAvaliacaoProposta();
			}
		}
		
		obj.setNumeroProcessoSei(processoSei);
		obj.setDataRecurso(dataRecurso);
		obj.setTipoAvaliacao(tipo);
		obj.setPeriodoAvaliacao(periodo);
		
		if (obj instanceof RecursoAvaliacaoPrograma){
			((RecursoAvaliacaoPrograma) obj).setFichaPrograma((FichaAvaliacaoPrograma) fichaSelecionada);
		} else if (obj instanceof RecursoAvaliacaoProposta ) {
			((RecursoAvaliacaoProposta) obj).setFichaProposta((FichaAvaliacaoProposta) fichaSelecionada);
			
		}
		
		controlador.setObj(obj);
	}

	private Recurso verificaRepopulaRecurso(Recurso obj) {
		if (tipo.isPrograma()){
			obj = new RecursoAvaliacaoPrograma(obj);
			((RecursoAvaliacaoPrograma) obj).setFichaPrograma((FichaAvaliacaoPrograma) fichaSelecionada);
		} else {
			obj = new RecursoAvaliacaoProposta(obj);
			((RecursoAvaliacaoProposta) obj).setFichaProposta((FichaAvaliacaoProposta) fichaSelecionada);
		}
		return obj;
	}
	
	public void selecionaFicha(AbstractFichaAvaliacao ficha){
		fichaSelecionada = ficha;
		limpaFiltrosConsultaPrograma();
	}
	
	public void removeFichaSelecionada(){
		fichaSelecionada = null;
		limpaFiltrosConsultaPrograma();
		
		numProposta = null;
		anoProposta = null;
	}
	
	public void reiniciaDadosTipo(){
		periodo = new PeriodoAvaliacao();
		removeFichaSelecionada();
	}
	
	public boolean isExibeConsultaProgramas(){
		return tipo.isPrograma() && ValidatorUtil.isNotEmpty(periodo);
	}
	
	public boolean isExibeComboPrograma(){
		return isExibeConsultaProgramas() && (checkInstituicaoEnsino && ValidatorUtil.isNotEmpty(instituicaoEnsino));
	}
	
	public void consultaProgramas(ActionEvent e) throws Exception{
		
		if (!validaConsultaProgramas(e))
			return;
		
		controladorPaginacao.setPaginacao(new PaginacaoListagem(1));
		carregarDadosListagem();
		
		if (listaProgramas.isEmpty())
			addMensagemAvisoAjax(MensagensArquitetura.BUSCA_SEM_RESULTADOS_2, e.getComponent().getClientId());
	}

	private boolean validaConsultaProgramas(ActionEvent e) {
		limpaFiltrosConsultaPrograma();
		
		erros = new ListaMensagens();
		
		if (checkInstituicaoEnsino && ValidatorUtil.validateRequiredFiltroBusca(instituicaoEnsino, "Instituição de Ensino", erros))
			idIesConsulta = instituicaoEnsino.getId();
		
		if (checkPrograma) {
			if (ValidatorUtil.isEmpty(programa.getId()) && ValidatorUtil.isEmpty(programa.getNome()))
				erros.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA,"Programa");
			
			if(ValidatorUtil.isNotEmpty(programa.getId()))
				idProgramaConsulta = programa.getId();
			else if (ValidatorUtil.isNotEmpty(programa.getNome()))
				nmProgramaConsulta = programa.getNome();
		}
		
		if (checkAreaAvaliacao && ValidatorUtil.validateRequiredFiltroBusca(idAreaAvaliacao, "Área de Avaliação", erros))
			idAreaConsulta = idAreaAvaliacao;
		
		if (checkModalidade && ValidatorUtil.validateRequiredFiltroBusca(idModalidade, "Modalidade", erros))
			idModalidadeConsulta = idModalidade;
		
		if (erros.isEmpty())
			return true;
		
		addMensagensAjax(erros, e.getComponent().getClientId());
		return false;
	}

	private void limpaFiltrosConsultaPrograma() {
		listaProgramas = new ArrayList<>();
		idIesConsulta = idProgramaConsulta = idAreaConsulta = idModalidadeConsulta = 0;
		nmProgramaConsulta = null;
	}
	
	@Override
	public void carregarDadosListagem() throws Exception {
		listaProgramas = fichaProgramaDao.findDisponivelRecurso(periodo.getId(),idIesConsulta,nmProgramaConsulta,idProgramaConsulta,idAreaConsulta,idModalidadeConsulta, controladorPaginacao.getPaginacao());
	}
	
	public void consultaProposta(ActionEvent e){
		if (!validaConsultaProposta(e))
			return;
		
		fichaSelecionada = getDao(FichaAvaliacaoPropostaDao.class).findDisponivelRecurso(periodo.getId(),numProposta, anoProposta);
		
		if (fichaSelecionada == null){
			addMensagemAvisoAjax(MensagemNegocioRecurso.MSG020.getMsg(), e.getComponent().getClientId());
		}
	}

	private boolean validaConsultaProposta(ActionEvent e) {
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(numProposta, "Número da Proposta", erros);
		ValidatorUtil.validateRequired(anoProposta, "Ano da Proposta", erros);
		
		if (erros.isEmpty())
			return true;
		
		addMensagensAjax(erros, e.getComponent().getClientId());
		return false;
	}
	
	public List<SelectItem> getProgramasPorIes(){
		if (ValidatorUtil.isNotEmpty(instituicaoEnsino))
			return toSelectItens(getDao(ProgramaDao.class).findByIES(instituicaoEnsino.getId(), true, true), "id", "descricao");
		
		return null;
	}
	
	public List<SelectItem> getTiposRecurso(){
		return toSelectItens(tipoAvaliacaoDao.findByIds(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS,TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS), "id", "nmTipoAvaliacao");
	}
	
	public List<SelectItem> getPeriodosPorTipo(){
		List<PeriodoAvaliacao> periodos = new ArrayList<>();
		if (ValidatorUtil.isNotEmpty(tipo))
			periodos = getDao(PeriodoAvaliacaoDao.class).findPeriodoAvaliacao(tipo.getId(), 0, 0);
		
		return toSelectItens(periodos, "id", "nmPeriodoAvaliacao");
	}

	public String getProcessoSei() {
		return processoSei;
	}

	public void setProcessoSei(String processoSei) {
		this.processoSei = processoSei;
	}

	public Date getDataRecurso() {
		return dataRecurso;
	}

	public void setDataRecurso(Date dataRecurso) {
		this.dataRecurso = dataRecurso;
	}

	public TipoAvaliacao getTipo() {
		return tipo;
	}

	public void setTipo(TipoAvaliacao tipo) {
		this.tipo = tipo;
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

	public long getIdAreaAvaliacao() {
		return idAreaAvaliacao;
	}

	public void setIdAreaAvaliacao(long idAreaAvaliacao) {
		this.idAreaAvaliacao = idAreaAvaliacao;
	}

	public long getIdModalidade() {
		return idModalidade;
	}

	public void setIdModalidade(long idModalidade) {
		this.idModalidade = idModalidade;
	}

	public boolean isCheckInstituicaoEnsino() {
		return checkInstituicaoEnsino;
	}

	public void setCheckInstituicaoEnsino(boolean checkInstituicaoEnsino) {
		this.checkInstituicaoEnsino = checkInstituicaoEnsino;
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

	public Long getNumProposta() {
		return numProposta;
	}

	public void setNumProposta(Long numProposta) {
		this.numProposta = numProposta;
	}

	public Integer getAnoProposta() {
		return anoProposta;
	}

	public void setAnoProposta(Integer anoProposta) {
		this.anoProposta = anoProposta;
	}

	public List<AbstractFichaAvaliacao> getListaProgramas() {
		return listaProgramas;
	}

	public void setListaProgramas(List<AbstractFichaAvaliacao> listaProgramas) {
		this.listaProgramas = listaProgramas;
	}

	public ControladorPaginacaoListagem getControladorPaginacao() {
		return controladorPaginacao;
	}

	public void setControladorPaginacao(ControladorPaginacaoListagem controladorPaginacao) {
		this.controladorPaginacao = controladorPaginacao;
	}

	public AbstractFichaAvaliacao getFichaSelecionada() {
		return fichaSelecionada;
	}

	public void setFichaSelecionada(AbstractFichaAvaliacao fichaSelecionada) {
		this.fichaSelecionada = fichaSelecionada;
	}
	
}
