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
import br.gov.capes.sucupira.gestaoppg.dao.AssuntoNormativoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.AssuntoNormativo;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorAssuntoNormativo;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * MBean responsável por fazer a manutenção do assunto normativo
 * @author Jusabe Samuel
 */
@Named
@SessionScoped
public class AssuntoNormativoMBean extends SucupiraMBean<AssuntoNormativo> {
	
	public final static String CADASTRAR = "/gestaoppg/assuntoNormativo/formAssuntoNormativo";
	public final static String LISTAGEM = "/gestaoppg/assuntoNormativo/listaAssuntoNormativo";
	public final static String VIEW = "/gestaoppg/assuntoNormativo/viewAssuntoNormativo";
	
	private final static String TRANSACAO_GERENCIAR = "gestaoppg.assuntosPortariasMec.gerenciar";
	private final static String TRANSACAO_LISTAR_VISUALIZAR = "gestaoppg_assuntosPortariasMec_listarVisualizar";

	/** Processador da entidade ManutencaoAssuntoPortariaMBean*/
	@EJB
	private ProcessadorAssuntoNormativo processador;

	//Variáveis usadas na consulta de assuntos normativos
		private boolean checkNomeAssunto;
		private String nomeAssunto;
		private List<AssuntoNormativo> assuntosNormativos;

	private void resetDadosListagem() {
		checkNomeAssunto = false;
		nomeAssunto = null;
		assuntosNormativos = new ArrayList<>();
	}
	
	private void resetDadosCadastro() {
		obj = new AssuntoNormativo();		
	}

	/**
	 * Método que realiza a listagem dos assuntos normativos
	 * @return
	 */
	public String listar() {
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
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

		long idAssuntoNormativo = getParameterLong("id_assunto_normativo");
		
		getGenericDao().checkExitencia(AssuntoNormativo.class, idAssuntoNormativo);
		
		obj = getGenericDao().findByPrimaryKey(AssuntoNormativo.class, idAssuntoNormativo);
		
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
		
		addMensagemInformacao(alterar ? MensagensArquitetura.ALTERADO_COM_SUCESSO : MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Assunto de Portaria");
		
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

		long idAssuntoNormativo = getParameterLong("id_assunto_normativo");
		getGenericDao().checkExitencia(AssuntoNormativo.class, idAssuntoNormativo);
		
		obj = getGenericDao().findByPrimaryKey(AssuntoNormativo.class, idAssuntoNormativo);

		processador.ativarDesativar(obj);

		addMensagemInformacao(obj.isInAtivo() ? MensagensArquitetura.ATIVADO_COM_SUCESSO : MensagensArquitetura.DESATIVADO_COM_SUCESSO, "Assunto Normativo");
		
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
		
		if (checkNomeAssunto){
			ValidatorUtil.validateRequiredFiltroBusca(nomeAssunto, "Nome", lista);
		}

		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Método responsável pelas consultas de Assunto Normativo
	 * @return
	 */
	public String consultar() {
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);

		if(!validateConsulta()){
			return null;
		}

		assuntosNormativos = getDao(AssuntoNormativoDao.class).findGeral(
																	checkNomeAssunto ? nomeAssunto : null, 
																	false
																);

		if (assuntosNormativos.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		}

		return redirect(LISTAGEM);
	}

	/**
	 * Remove o {@link AssuntoNormativo}
	 * @return
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public String remover() throws NegocioException, DAOException{
		checkTransacao(TRANSACAO_GERENCIAR);
		long idAssuntoNormativo = getParameterLong("id_assunto_normativo");
		AssuntoNormativo assunto = getGenericDao().findByPrimaryKey(AssuntoNormativo.class, idAssuntoNormativo);
		if(assunto != null){
			processador.remover(assunto);
		}
		addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Assunto Normativo");
		return listar();
	}
	
	/**
	 * Método responsável pela visualização de dados do assunto normativo
	 */
	public void visualizar(){
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		long idAssuntoNormativo = getParameterLong("id_assunto_normativo");
		getGenericDao().checkExitencia(AssuntoNormativo.class, idAssuntoNormativo);
		obj = getGenericDao().findByPrimaryKey(AssuntoNormativo.class, idAssuntoNormativo);
	}

	public boolean isAutorizadoListar(){
		return isUsuarioAutorizado(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
	}
	
	public boolean isAutorizadoCadastrarAlterar(){
		return isUsuarioAutorizado(TRANSACAO_GERENCIAR);
	}
	
	public boolean isCheckNomeAssunto() {
		return checkNomeAssunto;
	}

	public void setCheckNomeAssunto(boolean checkNomeAssunto) {
		this.checkNomeAssunto = checkNomeAssunto;
	}

	public String getNomeAssunto() {
		return nomeAssunto;
	}

	public void setNomeAssunto(String nomeAssunto) {
		this.nomeAssunto = nomeAssunto;
	}

	public List<AssuntoNormativo> getAssuntosNormativos() {
		return assuntosNormativos;
	}

	public void setAssuntosNormativos(List<AssuntoNormativo> assuntosNormativos) {
		this.assuntosNormativos = assuntosNormativos;
	}

}