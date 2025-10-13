package br.gov.capes.sucupira.coletaonline.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.dao.DocenteAfastamentoDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteRelacionamentoCategoriaDao;
import br.gov.capes.sucupira.coletaonline.dao.MotivoAfastamentoDao;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteAfastamento;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteRelacionamentoCategoria;
import br.gov.capes.sucupira.coletaonline.dominio.MotivoAfastamento;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorAfastamentoDocente;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Managed-bean responsável por realizar o controle das operações durante o cadastro de um 
 * afastamento de Docente
 * 
 * @author Thiago Adelino
 *
 */
@Named
@SessionScoped
public class DocenteAfastamentoMBean extends SucupiraMBean<DocenteAfastamento>{

	public static final String CADASTRO_AFASTAMENTO = "/coleta_online/manutencaoDocente/formAfastamento";
	
	public final static String PAGINA_MODULO = "../index.xhtml";
	
	private final static String TRANSACAO = "coletaOnline.docentes.gerenciar";
	
	/** Representa o DOcente em afastamento */
	private Docente docente;
	
	/** Representa uma lista de relacionamento de Docente com categoria */
	private DocenteRelacionamentoCategoria docenteRelCategoria;
	
	private boolean exibirComboIes;
	
	/** Responsável por realizar o processamento de persistência de afastamento de Docente */
	@EJB
	private ProcessadorAfastamentoDocente processador;
	
	/** Responsável pelo cadastro de Docente */
	@Inject
	private CadastroDocenteMBean cadastroDocenteMBean;
	
	/** Responsável pela atuação acadêmcia o Docente */
	@Inject
	private AtuacaoAcademicaDocenteMBean atuacaoAcademicaDocenteMBean;
	
	/** Responsável pela devinculação de Docente */
	@Inject
	private ManutencaoDocenteMBean manutencaoDocenteMBean;
	
	/** Responsável pelas consultas de Docente em afastamento */
	@Inject
	private DocenteAfastamentoDao daoDocenteAfastamento;
	
	/** Representa uma lista de Docentes em afastamento */
	private List<DocenteAfastamento> afastamentosDocente;
	
	/** Representa uma lista com o motivo de afastamento de Docentes*/
	private List<SelectItem> comboMotivoAfastamento;
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		obj = new DocenteAfastamento();
		obj.setIesAfastamento(new InstituicaoEnsino());		
		obj.setMotivoAfastamento(new MotivoAfastamento());
		exibirComboIes = false;
	}
	
	/**
	 * Responsável por redirecionar para a página de afastamento de Docente
	 * 
	 * @return
	 * @throws Exception 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public String entrarCadastroDocenteAfastamento() throws ConfiguracaoAmbienteException, Exception {
		checkTransacao(TRANSACAO);
		
		reset();
		iniciarOperacao();
		
		docenteRelCategoria =  getDao(DocenteRelacionamentoCategoriaDao.class).findUltimoByDocente(docente.getId());
		
		comboMotivoAfastamento = toSelectItens(getDao(MotivoAfastamentoDao.class).findAllAtivosProjetado(), "id", "denominacao");
		
		afastamentosDocente = daoDocenteAfastamento.findProjetadoByDocente(docente.getId());
		
		return CADASTRO_AFASTAMENTO;
	}
	
	
	/**
	 * Responsável por cadastrar ou alterar um registro de afastamento para o Docente
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public void cadastrar(AjaxBehaviorEvent e) throws DAOException{
		checkTransacao(TRANSACAO);
		
		if(!validate(e))
			return;
		
		try{
			obj.setDocente(docente);
			
			if(isAlterar()){
				processador.cadastrarAlterar(obj, afastamentosDocente);
				addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Afastamento Docente");
			} else {
				processador.cadastrarAlterar(obj, afastamentosDocente);
				addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Afastamento Docente");
			}
			
		}catch(NegocioException ne){
			ListaMensagens msgsException = new ListaMensagens();
			msgsException.addAllErro(ne.getListaMensagens().getMensagens());
			
			addMensagensAjax(msgsException, e.getComponent().getClientId());
			return;
		}
		
		reset();
		
		finalizarOperacao();
	}
	
	/**
	 * Responsável por alterar a visibilidade do combo de Intituições de Ensino do componente 'Instituição de Ensino Superior do Afastamento'
	 * 
	 * @param e
	 */
	public void alterarVisualizacaoIes(AjaxBehaviorEvent e){
		exibirComboIes = obj.getMotivoAfastamento().isEstagioPosDoutoralOuSenior();
		if(exibirComboIes){
			if(ValidatorUtil.isEmpty(obj.getIesAfastamento()))
				obj.setIesAfastamento(new InstituicaoEnsino());
		}
			
	}
	
	/**
	 * Carrega os dados afastamento para alteração
	 * 
	 * @throws Exception
	 */
	public void preAlterarAfastamento(long idAfastamento) throws Exception{
		checkTransacao(TRANSACAO);
		
		iniciarOperacao();
		
		obj = new DocenteAfastamento();
		
		for(DocenteAfastamento da : afastamentosDocente){
			if(da.getId() == idAfastamento){
				obj = da.clone();
			}
		}
		
		alterarVisualizacaoIes(null);
	}
	
	/**
	 * Valida os campos do formulário
	 * 
	 * @return
	 */
	public boolean validate(AjaxBehaviorEvent e){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getMotivoAfastamento(), "Motivo Afastamento", lista);
		
		ValidatorUtil.validateRequired(obj.getDataInicioAfastamento(), "Data Inicio Afastamento", lista);
		
		if(!isEmpty(obj.getDataInicioAfastamento()) && !isEmpty(obj.getDataFimAfastamento()))
			ValidatorUtil.validaOrdemTemporalDatas(obj.getDataInicioAfastamento(), obj.getDataFimAfastamento(), true, "Período de Afastamento", lista);
		
		if(exibirComboIes)
			ValidatorUtil.validateRequired(obj.getIesAfastamento().getId(), "Instituição de Ensino Superior do Afastamento", lista);
		
		if(!lista.isEmpty())
			addMensagensAjax(lista, e.getComponent().getClientId());
		
		return lista.isEmpty();
	}
	
	
	/**
	 * Método responsável por inicializar a alteração de dados pessoais do Docente
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String entrarAlteracaoDadosPessoais() throws DAOException{
		checkTransacao(TRANSACAO);
		
		cadastroDocenteMBean.setDocente(docente);
		try {
			return cadastroDocenteMBean.entrarAlterarDocente(docente.getId());
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return null;
	}

	/**
	 * Métodor responsável por redirecionar para a página de cadastro de quantitativo de Docente
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public String entrarCadastroQuantitativoDocente() throws ConfiguracaoAmbienteException, Exception{
		checkTransacao(TRANSACAO);
		
		atuacaoAcademicaDocenteMBean.setDocente(getDocente());
		atuacaoAcademicaDocenteMBean.setDocenteRelCategoria(docenteRelCategoria);
		return atuacaoAcademicaDocenteMBean.entrarCadastroQuantitativoDocente();
		
	}
	
	/**
	 * Remove um afastamento do Docente
	 * 
	 * @throws Exception
	 */
	public void removerAfastamento(long idAfastamento) throws Exception{
		checkTransacao(TRANSACAO);
		
		for(DocenteAfastamento da : afastamentosDocente){
			if(da.getId() == idAfastamento){
				processador.remover(da);
				afastamentosDocente.remove(da);
				break;
			}
		}
		
		reset();
	}
	
	/**
	 * Conclui o cadastro do docente
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String concluirCadastro() throws DAOException{
		checkTransacao(TRANSACAO);
		
		finalizarOperacao();
		addMensagemInformacao("As informações do docente foram gravadas com sucesso.");
		manutencaoDocenteMBean.setCheckDocente(false);
		manutencaoDocenteMBean.setCheckCategoria(false);
		manutencaoDocenteMBean.setAno(getAnoAtual());
		return manutencaoDocenteMBean.realizarConsulta();
	}
	
	public Docente getDocente() {
		return docente;
	}

	public void setDocente(Docente docente) {
		this.docente = docente;
	}

	public List<DocenteAfastamento> getAfastamentosDocente() {
		return afastamentosDocente;
	}

	public void setAfastamentosDocente(List<DocenteAfastamento> afastamentosDocente) {
		this.afastamentosDocente = afastamentosDocente;
	}

	public DocenteRelacionamentoCategoria getDocenteRelCategoria() {
		return docenteRelCategoria;
	}

	public void setDocenteRelCategoria(
			DocenteRelacionamentoCategoria docenteRelCategoria) {
		this.docenteRelCategoria = docenteRelCategoria;
	}

	public List<SelectItem> getComboMotivoAfastamento() {
		return comboMotivoAfastamento;
	}

	public void setComboMotivoAfastamento(List<SelectItem> comboMotivoAfastamento) {
		this.comboMotivoAfastamento = comboMotivoAfastamento;
	}

	public boolean isExibirComboIes() {
		return exibirComboIes;
	}

	public void setExibirComboIes(boolean exibirComboIes) {
		this.exibirComboIes = exibirComboIes;
	}	
	
}
