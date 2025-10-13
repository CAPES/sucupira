package br.gov.capes.sucupira.gestaoppg.jsf;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.adapter.negocio.IProcessadorPortaria;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.DetalhePortariaDao;
import br.gov.capes.sucupira.gestaoppg.dao.PortariaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Portaria;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Classe responsável pela atribuição de portarias aos Programas e Cursos
 * 
 * @author Jusabe Samuel
 *
 */
@Named
@SessionScoped
public class PortariaMBean extends SucupiraMBean<Portaria>{

	private final static String LISTAGEM = "/gestaoppg/atribuirAssuntoPortaria/listaPortaria";
	private final static String TRANSACAO = "gestaoppg.portariasMec.gerenciar";
	
	/** Vai realizar as operações de persistência referentes a Portaria */
	@EJB
	private IProcessadorPortaria processador;
	
	/** Repsonsável pelas operações referente a arquivo */
	@Inject
	private ArquivoMBean arquivoMBean;
	
	/** Checks usados nos filtros da listagem das portarias */
	private boolean checkNrPortaria;
	private boolean checkInstituicao;
	private boolean checkPrograma;
	private boolean checkCurso;
	private boolean checkAssuntoNormativo;
	private boolean checkTipoAssuntoNormativo;
	private boolean checkPeriodo;
	
	/** Variáveis usadas nos filtros das portarias */
	private String nrPortaria;
	private InstituicaoEnsino instituicaoEnsino;
	private Programa programa;
	private String nomeCurso;
	private long idAssuntoNormativo, idTipoAssuntoNormativo;
	private Date dtInicio;
	private Date dtFim;
	
	/** Variáveis usadas na consulta das portarias */
	private String nrPortariaConsulta;
	private long idIesConsulta;
	private long idProgramaConsulta;
	private String nomeCursoConsulta;
	private long idAssuntoNormativoConsulta, idTipoAssuntoNormativoConsulta;
	private Date dtInicioConsulta;
	private Date dtFimConsulta;
	private List<SelectItem> programas;
	
	/** Lista de retorno da consulta das portarias */
	private List<Portaria> portarias;
	
	/** Lista de retorno da consulta de cursos no cadastro */
	private List<Curso> cursosCadastro;
	
	public PortariaMBean(){
		obj = new Portaria();
	}

	/**
	 * Ponto de entrada para o caso de uso de portarias
	 * @return
	 * @throws DAOException
	 */
	public String entrarListagemPortaria() throws DAOException{
		checkTransacao(TRANSACAO);		

		resetDadosListagem();
		
		return redirect(consultar());
	}
	
	/**
	 * Reseta os dados da listagem da portaria
	 */
	private void resetDadosListagem() {
		checkNrPortaria = 
		checkInstituicao = 
		checkPrograma = 
		checkCurso = 
		checkAssuntoNormativo = 
		checkTipoAssuntoNormativo = 
		checkPeriodo = false;
		
		nrPortaria = "";
		instituicaoEnsino = new InstituicaoEnsino();
		programa = new Programa();
		nomeCurso = "";
		idAssuntoNormativo = idTipoAssuntoNormativo = 0;
		dtInicio = dtFim = null;
		
		portarias = new ArrayList<Portaria>();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
	}
	
	/**
	 * Responsável por validar os filtros da consulta
	 * @return
	 */
	private boolean validateConsulta(boolean showMessagens) {
		ListaMensagens lista = new ListaMensagens();
		
		if(checkNrPortaria)
			ValidatorUtil.validateRequiredFiltroBusca(nrPortaria, "Número do Ato Normativo", lista);
		if(checkInstituicao)
			ValidatorUtil.validateRequiredFiltroBusca(instituicaoEnsino, "Instituição de Ensino", lista);
		if(checkPrograma)
			ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", lista);
		if(checkCurso)
			ValidatorUtil.validateRequiredFiltroBusca(nomeCurso, "Curso", lista);
		if(checkAssuntoNormativo)
			ValidatorUtil.validateRequiredFiltroBusca(idAssuntoNormativo, "Assunto Normativo", lista);
		if(checkTipoAssuntoNormativo)
			ValidatorUtil.validateRequiredFiltroBusca(idTipoAssuntoNormativo, "Tipo de Ato Normativo", lista);
		if(checkPeriodo){
			ValidatorUtil.validaDatasNoPeriodoInformado(dtInicio, dtFim, "Período de Vigência", lista);
			ValidatorUtil.validaOrdemTemporalDatas(dtInicio, dtFim, true, "Período de Vigência", lista);
		}
		
		if(showMessagens)
			addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por consultar as portarias
	 * @return
	 * @throws DAOException 
	 */
	public String consultar() throws DAOException {
		checkTransacao(TRANSACAO);
		
		if(!validateConsulta(true))
			return null;
		
		updateVariaveisConsulta();
		
		setPaginacao(new PaginacaoListagem(1));
		
		carregarDadosListagem();
		
		if(portarias.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return LISTAGEM;
	}
	
	/**
	 * Atualiza as variáveis do filtro de consulta da portarias
	 */
	private void updateVariaveisConsulta() {
		nrPortariaConsulta = "";
		idIesConsulta = 0;
		idProgramaConsulta = 0;
		nomeCursoConsulta = "";
		idAssuntoNormativoConsulta = idTipoAssuntoNormativoConsulta = 0;
		dtInicioConsulta = dtFimConsulta = null;
		
		if(checkNrPortaria)
			nrPortariaConsulta = nrPortaria;
		if(checkInstituicao)
			idIesConsulta = instituicaoEnsino.getId();
		if(checkPrograma)
			idProgramaConsulta = programa.getId();
		if(checkCurso)
			nomeCursoConsulta = nomeCurso;
		if(checkAssuntoNormativo)
			idAssuntoNormativoConsulta = idAssuntoNormativo;
		if(checkTipoAssuntoNormativo)
			idTipoAssuntoNormativoConsulta = idTipoAssuntoNormativo;
		if(checkPeriodo){
			dtInicioConsulta = dtInicio;
			dtFimConsulta = dtFim;
		}
	}

	/**
	 * Método que carrega os dados da listagem na paginação
	 * 
	 * @throws DAOException 
	 */
	@Override
	public void carregarDadosListagem() throws DAOException{
		portarias = getDao(PortariaDao.class).findGeral(nrPortariaConsulta,
														idIesConsulta, 
														null,
														idProgramaConsulta, 
														nomeCursoConsulta, 
														idAssuntoNormativoConsulta,
														idTipoAssuntoNormativoConsulta,
														dtInicioConsulta, dtFimConsulta, 
														0,
														getPaginacao());

	}
	
	/**
	 * Realiza o download do arquivo anexado
	 * @return
	 * @throws Exception
	 */
	public void realizarDownloadDocumento() throws Exception{
		if (obj.getIdDocumento() > 0)
			arquivoMBean.recuperaArquivo(obj.getIdDocumento());		
	}
	
	/**
	 * Responsável por carregar os dados para a visualização da portaria
	 * @throws DAOException
	 * @throws ServicoDocumentosException 
	 */
	public void visualizar() throws DAOException, ServicoDocumentosException{
		checkTransacao("gestaoppg_portariasMec_listarVisualizar");
		
		long idPortaria = getParameterLong("id_portaria");
		
		obj = getGenericDao().findByPrimaryKey(Portaria.class, idPortaria);
		obj.setDetalhes(getDao(DetalhePortariaDao.class).findPortariaPeriodoExclusao(obj.getId()));
		
		if(!ValidatorUtil.isEmpty(obj.getIdDocumento()))
			obj.setArquivo(arquivoMBean.getArquivo(obj.getIdDocumento()));
	}
	
	/**
	 * Responsável por remover um detalhe de portaria
	 * @throws DAOException 
	 */
	public String remover() throws DAOException{
		checkTransacao(TRANSACAO);
		
		long idPortaria = getParameterLong("id_portaria");
		
		Portaria portaria = getGenericDao().findByPrimaryKey(Portaria.class, idPortaria);
		
		if(portaria != null)
			processador.remover(portaria);
		
		addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Ato Normativo");
		
		if(!validateConsulta(false))
			resetDadosListagem();
		
		return consultar();
	}
	
	/**
	 * Método utilizado por retorna a listagem de Programa associados a IES selecionada
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws Exception
	 */
	public void atualizarProgramas(AjaxBehaviorEvent a) throws ConfiguracaoAmbienteException, Exception{
		checkInstituicao = true;
		if(instituicaoEnsino != null && instituicaoEnsino.getId() != 0)
			programas = toSelectItens(getDao(ProgramaDao.class).findByIES(instituicaoEnsino.getId(), null, false), "id", "descricao");
		else
			programas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
	}
	
	/**
	 * 
	 * @return
	 */
	public String voltarListagem(){
		if(portarias == null)
			resetDadosListagem();
		return LISTAGEM;
	}
	
	public String getListagem(){
		return LISTAGEM;
	}
	
	public String getNrPortaria() {
		return nrPortaria;
	}

	public void setNrPortaria(String nrPortaria) {
		this.nrPortaria = nrPortaria;
	}

	public Date getDtInicio() {
		return dtInicio;
	}

	public void setDtInicio(Date dtInicio) {
		this.dtInicio = dtInicio;
	}

	public Date getDtFim() {
		return dtFim;
	}

	public void setDtFim(Date dtFim) {
		this.dtFim = dtFim;
	}

	public boolean isCheckNrPortaria() {
		return checkNrPortaria;
	}

	public void setCheckNrPortaria(boolean checkNrPortaria) {
		this.checkNrPortaria = checkNrPortaria;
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

	public boolean isCheckCurso() {
		return checkCurso;
	}

	public void setCheckCurso(boolean checkCurso) {
		this.checkCurso = checkCurso;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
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

	public String getNomeCurso() {
		return nomeCurso;
	}

	public void setNomeCurso(String nomeCurso) {
		this.nomeCurso = nomeCurso;
	}

	public List<SelectItem> getProgramas() {
		return programas;
	}

	public void setProgramas(List<SelectItem> programas) {
		this.programas = programas;
	}

	public List<Curso> getCursosCadastro() {
		return cursosCadastro;
	}

	public void setCursosCadastro(List<Curso> cursosCadastro) {
		this.cursosCadastro = cursosCadastro;
	}

	public List<Portaria> getPortarias() {
		return portarias;
	}

	public void setPortarias(List<Portaria> portarias) {
		this.portarias = portarias;
	}

	public boolean isCheckAssuntoNormativo() {
		return checkAssuntoNormativo;
	}

	public void setCheckAssuntoNormativo(boolean checkAssuntoNormativo) {
		this.checkAssuntoNormativo = checkAssuntoNormativo;
	}

	public boolean isCheckTipoAssuntoNormativo() {
		return checkTipoAssuntoNormativo;
	}

	public void setCheckTipoAssuntoNormativo(boolean checkTipoAssuntoNormativo) {
		this.checkTipoAssuntoNormativo = checkTipoAssuntoNormativo;
	}

	public long getIdAssuntoNormativo() {
		return idAssuntoNormativo;
	}

	public void setIdAssuntoNormativo(long idAssuntoNormativo) {
		this.idAssuntoNormativo = idAssuntoNormativo;
	}

	public long getIdTipoAssuntoNormativo() {
		return idTipoAssuntoNormativo;
	}

	public void setIdTipoAssuntoNormativo(long idTipoAssuntoNormativo) {
		this.idTipoAssuntoNormativo = idTipoAssuntoNormativo;
	}

}