package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.CoordenadorProgramaLocalDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dominio.CoordenadorProgramaLocal;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorCoordenadorLocal;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * MBean responsável por fazer o cadastro/alteração dos coordenadores locais
 * 
 * @author Igor Linnik
 *
 */
@Named
@SessionScoped
public class CoordenadorLocalMBean extends ColetaOnlineMBean<CoordenadorProgramaLocal> {
	
	
	public final static String CADASTRAR = 	"/coleta_online/coordenadorLocal/form";
	public final static String LISTAGEM = 	"/coleta_online/coordenadorLocal/list";
	public final static String VIEW = 		"/coleta_online/coordenadorLocal/view";
	
	private static final String TRANSACAO = "portais.coordPrograma.cadastrarCoordenadorLocal";
	
	/** Responsável por realizar as validações das regras de negócio referentes ao 
	 * coordenador local */
	@EJB
	private ProcessadorCoordenadorLocal processadorCoordenadorLocal;
	
	/** Responsável pelas consultas referentes ao Coordenador de Programa */
	@Inject
	private CoordenadorProgramaLocalDao coordenadorProgramaLocalDao;
	
	/** Representa uma lista de coordenadores de programa */
	private List<CoordenadorProgramaLocal> coordenacoes;
	
	private boolean checkInstituicao;
	
	/** Identificador do programa de Insituição de Ensino */
	private Long  idProgIes;
	
	
	/**
	 * Constutor padrão
	 */
	public CoordenadorLocalMBean(){
		obj = new CoordenadorProgramaLocal();
	}

	/**
	 * Inicializa os objetos
	 */
	private void init() {
		obj = new CoordenadorProgramaLocal();
		obj.setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino());	
		obj.setRelacionamentoPessoa(new RelacionamentoPessoa());
		coordenacoes = new ArrayList<CoordenadorProgramaLocal>();
		
		
		idProgIes = null;
		checkInstituicao = false;
		
	}
	
	/**
	 * Responsável pela visualização dos dados do coordenador de programa
	 * 
	 * @throws DAOException
	 */
	public void visualizar() throws DAOException{
		obj = new CoordenadorProgramaLocal();
		obj.setId(getParameterLong("idCoordenador"));
		obj = getGenericDao().findByPrimaryKey(obj);		
	}

	@Override
	public String preAlterar() throws Exception {
		
		iniciarOperacao();
		
		obj = new CoordenadorProgramaLocal();
		obj.setId(getParameterLong("idCoordenador"));
		obj = getGenericDao().findByPrimaryKey(obj);
		
		return CADASTRAR;
	}
	
	/**
	 * Valida os campos de cadastro
	 * 
	 * @return
	 */
	private boolean validate() {
		
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getProgramaInstituicaoEnsino(), "Instituição de Ensino", lista);
		ValidatorUtil.validateRequired(obj.getRelacionamentoPessoa(), "Docente", lista);		
		ValidatorUtil.validateRequired(obj.getDataInicio(), "Início da Vigência", lista);
		ValidatorUtil.validateRequired(obj.getDataFim(), "Fim da Vigência", lista);
		ValidatorUtil.validaOrdemTemporalDatas(obj.getDataInicio(), obj.getDataFim(), true, "Início da Vigência e Fim da Vigência", lista);
		
		if( ! lista.isEmpty()) {
			addMensagens(lista);
			return false;
		}
		
		return true;
	}
	
	/**
	 * Método responsável por redirecionar para a página de cadastro
	 * 
	 * @return
	 */
	public String preCadastrar() {
		init();
		
		iniciarOperacao();
		
		if(ValidatorUtil.isEmpty(getDao(ProgramaInstituicaoEnsinoDao.class).findInstituicoesRedeCoordenadorLocal(getProgramaAtual().getId()))) {
			addMensagemErro("Este programa não é um programa em rede.");
			return null;
		}
		
		return CADASTRAR;
	}
	
	/**
	 * Método responsável pelo cadastro de Coordenador Local
	 * 
	 * @return
	 * @throws Exception
	 */
	public String cadastrar() throws Exception {		
		checkTransacao(TRANSACAO);
		
		if( ! validate()) {
			return CADASTRAR;
		}
		
		processadorCoordenadorLocal.cadastrar(obj);
		
		finalizarOperacao();
		
		addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Coordenador");
		
		return redirect(consultar());
	}
	
	/**
	 * Método responsável pela alteração dos dados de Coordenador
	 * 
	 * @return
	 * @throws Exception
	 */
	
	public String alterar() throws Exception {
		checkTransacao(TRANSACAO);
		
		if( ! validate()) {
			return CADASTRAR;
		}
		
		processadorCoordenadorLocal.alterar(obj);
		
		finalizarOperacao();
		
		
		addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Coordenador");
		
		return redirect(consultar());
	}
	
	/**
	 * Método responsável pela remoção dos dados de Coordenador
	 * 
	 * @return
	 * @throws Exception
	 */
	public String remover() throws Exception {
		checkTransacao(TRANSACAO);
		
		if( ! validate()) {
			return LISTAGEM;
		}
		
		processadorCoordenadorLocal.remove(obj);
		
		addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Coordenador");
		
		return consultar();
	}
	
	/**
	 * Método responsável pela listagem
	 * 
	 * @return
	 * @throws Exception
	 */
	public String listar() throws Exception {
		checkTransacao(TRANSACAO);
		init();
		coordenacoes = coordenadorProgramaLocalDao.getlAllCoordenacoesLocaisByPrograma(getProgramaAtual().getId());		
		return LISTAGEM;
	}
	
	/**
	 * Método responsável pela consulta referente ao Coordenador Local
	 * 
	 * @return
	 */
	public String consultar() {
		checkTransacao(TRANSACAO);
		
		ListaMensagens lista = new ListaMensagens();
		
		Long idProgramaIesConsulta = null;
		
		if(checkInstituicao) {
			ValidatorUtil.validateRequired(this.idProgIes, "Instituição de Ensino", lista);
			idProgramaIesConsulta = this.idProgIes;
		}
		
		if( ! lista.isEmpty()) {
			addMensagens(lista);
			return LISTAGEM;
		}		
		
		coordenacoes = coordenadorProgramaLocalDao.consultar(idProgramaIesConsulta);
		
		return LISTAGEM;
	}
	
	/**
	 * Recupera as Instituições em rede
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getInstituicoesRede() throws Exception {
		List<SelectItem> itens = new ArrayList<SelectItem>();
		itens.add(new SelectItem(0,"-- SELECIONE --"));		

		itens.addAll(toSelectItens(getDao(ProgramaInstituicaoEnsinoDao.class).findInstituicoesRedeCoordenadorLocal(getProgramaAtual().getId()), "id", "instituicaoEnsino.codigoNome"));
		
		return itens; 
	}
	
	/**
	 * Método responsável por recuperar os Docentes em rede
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getDocentesRede() throws Exception{
		if(obj.getProgramaInstituicaoEnsino() != null && obj.getProgramaInstituicaoEnsino().getId() != 0)
			return toSelectItens(getDao(DocenteDao.class).findByPessoaProgramaAno(null, 0, 0, null, getProgramaIesAtual().getId(),0, false), "pessoa.id", "pessoa.nomeCpf");
		else
			return new ArrayList<SelectItem>();
	}

	public List<CoordenadorProgramaLocal> getCoordenacoes() {
		return coordenacoes;
	}

	public void setCoordenacoes(List<CoordenadorProgramaLocal> coordenacoes) {
		this.coordenacoes = coordenacoes;
	}

	public boolean isCheckInstituicao() {
		return checkInstituicao;
	}

	public void setCheckInstituicao(boolean checkInstituicao) {
		this.checkInstituicao = checkInstituicao;
	}

	public Long getIdProgIes() {
		return idProgIes;
	}

	public void setIdProgIes(Long idProgIes) {
		this.idProgIes = idProgIes;
	}
		

}
