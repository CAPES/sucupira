package br.gov.capes.sucupira.gestaoppg.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dao.TipoChamadoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoChamado;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorTipoChamado;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * 
 * Responsável por realizar as operações que envolve a manutenção dos Tipos de Chamados.
 * 
 * @author Cristiano Gomes
 *
 */
@Named
@SessionScoped
public class TipoChamadoMBean extends SucupiraMBean<TipoChamado> {

	private static final String TRANSACAO_GERENCIAR = "coletaOnline.tipoChamadaAtendimento.gerenciar";
	private static final String TRANSACAO_LISTAR_VISUALIZAR = "coletaOnline_tipoChamadaAtendimento_ListarVisualizar";
	
	private static final String CADASTRO = "/gestaoppg/tipoChamado/formTipoChamado";
	private final static String LISTAGEM = "/gestaoppg/tipoChamado/listaTipoChamado";
	
	/** Realiza as operações de persistência do tipo de chamado */
	@EJB
	private ProcessadorTipoChamado processadorTipoChamado;
	
	/** Indica o tipo de chamado para atendimento */
	private TipoChamado tipoChamado;
	
	/** Lista os tipos de chamados para atendimento */
	private List<TipoChamado> tiposChamado;
	
	private boolean operacaoCadastrar;

	public void reset(){
		obj = new TipoChamado();
		tiposChamado = new ArrayList<TipoChamado>();
		operacaoCadastrar = false;
	}
	
	/**
	 * Responsável pelo início de cadastro de tipo de chamado 
	 * 
	 * @return
	 */
	public String preCadastrar(){
		checkTransacao(TRANSACAO_GERENCIAR);
		
		reset();
		operacaoCadastrar = true;
		return CADASTRO;
	}
	
	/**
	 * Método responsável pelo início da alteração do tipo de chamado
	 * 
	 * @return
	 */
	public String preAlterar(Long idTipoChamado){
		checkTransacao(TRANSACAO_GERENCIAR);
		
		getGenericDao().checkExitencia(TipoChamado.class, idTipoChamado);
		obj = getGenericDao().findByPrimaryKey(TipoChamado.class, idTipoChamado);
		
		return CADASTRO;
	}
	
	/**
	 * Método responsável pelo cadastro de tipo de chamado
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public String salvar() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO_GERENCIAR);
		
		if(!validateCadastrar())
			return null;

		processadorTipoChamado.salvar(obj);
		
		if (operacaoCadastrar)
			addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Tipo de Chamado");
		else
			addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Tipo de Chamado");
		
		finalizarOperacao();
		
		return listar();
	}

	/**
	 * Método responsável pela remoção de um tipo de chamado
	 * 
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void remover(Long idTipoChamado) throws DAOException, NegocioException{
		checkTransacao(TRANSACAO_GERENCIAR);
		
		getGenericDao().checkExitencia(TipoChamado.class, idTipoChamado);
		obj = getGenericDao().findByPrimaryKey(TipoChamado.class, idTipoChamado);
		
		if(!validateRemover())
			listar();
		
		processadorTipoChamado.remover(obj);
		addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Tipo de Chamado");
		listar();
	}
	
	private boolean validateRemover() {
		ListaMensagens erros = new ListaMensagens();
		boolean emUso = getDao(TipoChamadoDao.class).existeReferencia(obj.getId());
		
		if(emUso){
			erros.addErro("Não é possível realizar a remoção, pois há referência(s) de Chamado(s) associado(s) a este Tipo de Chamado.");
			addMensagens(erros);
			return false;
		}
		
		return true;
	}
	
	/**
	 * Método responsável pela visualização do Tipo de Chamado de atendimento
	 * 
	 * @throws DAOException
	 */
	public void visualizar() throws DAOException{
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		
		long idTipoChamado = getParameterLong("idTipoChamado");
		
		getGenericDao().checkExitencia(TipoChamado.class, idTipoChamado);
		obj = getGenericDao().findByPrimaryKey(TipoChamado.class, idTipoChamado);
	}

	/**
	 * Responsável por validar os campos do tipo de chamado
	 * 
	 * @return
	 */
	private boolean validateCadastrar() {
		ListaMensagens erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getNome(), "Nome", erros);
		ValidatorUtil.validateMaxCaracteres(obj.getDescricao(), 4000, "Descrição", erros);
		
		addMensagens(erros);
		return erros.isEmpty();
	}
	
	/**
	 * Método responsável pela listagem dos tipos de chamado
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String listar() throws DAOException{
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		
		reset();
		tiposChamado = getGenericDao().findAll(TipoChamado.class);
		
		return LISTAGEM;
	}

	public String getDescricaoBotao() {
		if (operacaoCadastrar)
			return "Cadastrar";
		return "Alterar";
	}
	
	public TipoChamado getTipoChamado() {
		return tipoChamado;
	}

	public void setTipoChamado(TipoChamado tipoChamado) {
		this.tipoChamado = tipoChamado;
	}

	public List<TipoChamado> getTiposChamado() {
		return tiposChamado;
	}

	public void setTiposChamado(List<TipoChamado> tiposChamado) {
		this.tiposChamado = tiposChamado;
	}
}
