package br.gov.capes.sucupira.gestaoppg.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dao.TipoAssuntoNormativoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.AssuntoNormativo;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoAssuntoNormativo;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorTipoAssuntoNormativo;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * MBean responsável por fazer a manutenção do tipo assunto normativo
 * @author Jusabe Samuel
 */
@Named
@SessionScoped
public class TipoAssuntoNormativoMBean extends SucupiraMBean<TipoAssuntoNormativo> {

	@Inject
	private TipoAssuntoNormativoDao tipoAssuntoNormativoDao;
	
	public final static String CADASTRAR = "/gestaoppg/tipoAssuntoNormativo/formTipoAssuntoNormativo";
	public final static String LISTAGEM = "/gestaoppg/tipoAssuntoNormativo/listaTipoAssuntoNormativo";
	public final static String VIEW = "/gestaoppg/tipoAssuntoNormativo/viewTipoAssuntoNormativo";
	
	private final static String TRANSACAO_GERENCIAR = "gestaoppg_tipoAtoNormativo_gerenciar";

	/** Processador da entidade ManutencaoAssuntoPortariaMBean*/
	@EJB
	private ProcessadorTipoAssuntoNormativo processador;

	// Variáveis para a consulta de tipos de assuntos normativo
		private boolean checkNomeTipoAssunto;
		private String nomeTipoAssunto;
		private List<TipoAssuntoNormativo> tiposAssuntoNormativo;

	private void resetDadosListagem() {
		checkNomeTipoAssunto = false;
		nomeTipoAssunto = null;
		tiposAssuntoNormativo = new ArrayList<>();
	}
	
	private void resetDadosCadastro() {
		obj = new TipoAssuntoNormativo();		
	}

	/**
	 * Método que realiza a listagem dos assuntos normativos
	 * @return
	 */
	public String listar() {
		checkTransacao(TRANSACAO_GERENCIAR);
		resetDadosListagem();
		return consultar();
	}

	/**
	 * Método responsável pelo início do cadastro de um assunto normativo
	 * @return
	 */
	public String preCadastrar() {
		checkTransacao(TRANSACAO_GERENCIAR);
		iniciarOperacao();
		resetDadosCadastro();
		return redirect(CADASTRAR);
	}
	
	/**
	 * Método responsável pelo início de alteração de um assunto normativo
	 * @return
	 */
	public String preAlterar() {
		checkTransacao(TRANSACAO_GERENCIAR);

		iniciarOperacao();

		long idTipoAssuntoNormativo = getParameterLong("id_tp_assunto_normativo");
		
		getGenericDao().checkExitencia(TipoAssuntoNormativo.class, idTipoAssuntoNormativo);
		
		obj = getGenericDao().findByPrimaryKey(TipoAssuntoNormativo.class, idTipoAssuntoNormativo);
		
		return redirect(CADASTRAR);
	}

	/**
	 * Método responsável pelo cadastro de Portaria
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public String cadastrar() throws DAOException, NegocioException {
		checkTransacao(TRANSACAO_GERENCIAR);

		if (!validateCadastrar()){
			return null;
		}
		
		boolean alterar = obj.getId() > 0;
		
		processador.salvarAlterar(obj);
		
		addMensagemInformacao(alterar ? MensagensArquitetura.ALTERADO_COM_SUCESSO : MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Tipo de Ato Normativo");
		
		finalizarOperacao();
	
		return listar();
	}

	/**
	 * Método responsável pela ativação e desativação de um assunto normativo
	 * @return
	 * @throws DAOException 
	 */
	public String ativarDesativar() throws DAOException {
		checkTransacao(TRANSACAO_GERENCIAR);

		long idAssuntoNormativo = getParameterLong("id_tp_assunto_normativo");
		getGenericDao().checkExitencia(TipoAssuntoNormativo.class, idAssuntoNormativo);
		
		obj = getGenericDao().findByPrimaryKey(TipoAssuntoNormativo.class, idAssuntoNormativo);

		processador.ativarDesativar(obj);

		addMensagemInformacao(obj.isInAtivo() ? MensagensArquitetura.ATIVADO_COM_SUCESSO : MensagensArquitetura.DESATIVADO_COM_SUCESSO, "Tipo de Ato Normativo");
		
		return listar();
	}

	/**
	 * Valida os campos do cadastro de um assunto normativo
	 * @return
	 */
	public boolean validateCadastrar() {
		ListaMensagens lista = new ListaMensagens();

		ValidatorUtil.validateRequired(obj.getNome(), "Nome", lista);
		ValidatorUtil.validateMaxCaracteres(obj.getDescricao(), 4000, "Descrição", lista);

		addMensagens(lista);

		return lista.isEmpty();
	}
	
	/**
	 * Valida os filtros da consulta de assuntos normativos
	 * @return
	 */
	private boolean validateConsulta() {
		ListaMensagens lista = new ListaMensagens();
		
		if (checkNomeTipoAssunto){
			ValidatorUtil.validateRequiredFiltroBusca(nomeTipoAssunto, "Nome", lista);
		}

		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Método responsável pelas consultas de Assunto Normativo
	 * @return
	 */
	public String consultar() {
		checkTransacao(TRANSACAO_GERENCIAR);

		if(!validateConsulta()){
			return null;
		}

		tiposAssuntoNormativo = getDao(TipoAssuntoNormativoDao.class).findGeral(
																	checkNomeTipoAssunto ? nomeTipoAssunto : null, 
																	false
																);

		if (tiposAssuntoNormativo.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		}

		return redirect(LISTAGEM);
	}

	/**
	 * Método responsável pela visualização de dados do assunto normativo
	 */
	public void visualizar(){
		checkTransacao(TRANSACAO_GERENCIAR);
		long idTipoAssuntoNormativo = getParameterLong("id_tp_assunto_normativo");
		getGenericDao().checkExitencia(TipoAssuntoNormativo.class, idTipoAssuntoNormativo);
		obj = getGenericDao().findByPrimaryKey(TipoAssuntoNormativo.class, idTipoAssuntoNormativo);
	}
	
	/**
	 * Remove o {@link AssuntoNormativo}
	 * @return
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public String remover() throws NegocioException, DAOException{
		checkTransacao(TRANSACAO_GERENCIAR);
		long idAssuntoNormativo = getParameterLong("id_tp_assunto_normativo");
		TipoAssuntoNormativo assunto = getGenericDao().findByPrimaryKey(TipoAssuntoNormativo.class, idAssuntoNormativo);
		if(assunto != null){
			processador.remover(assunto);
		}
		addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Tipo de Ato Normativo");
		return listar();
	}

	public boolean isAutorizadoCadastrarAlterar(){
		return isUsuarioAutorizado(TRANSACAO_GERENCIAR);
	}

	public boolean isCheckNomeTipoAssunto() {
		return checkNomeTipoAssunto;
	}

	public void setCheckNomeTipoAssunto(boolean checkNomeTipoAssunto) {
		this.checkNomeTipoAssunto = checkNomeTipoAssunto;
	}

	public String getNomeTipoAssunto() {
		return nomeTipoAssunto;
	}

	public void setNomeTipoAssunto(String nomeTipoAssunto) {
		this.nomeTipoAssunto = nomeTipoAssunto;
	}

	public List<TipoAssuntoNormativo> getTiposAssuntoNormativo() {
		return tiposAssuntoNormativo;
	}

	public void setTiposAssuntoNormativo(List<TipoAssuntoNormativo> tiposAssuntoNormativo) {
		this.tiposAssuntoNormativo = tiposAssuntoNormativo;
	}
	
}
