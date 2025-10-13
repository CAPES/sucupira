package br.gov.capes.sucupira.minter_dinter.jsf;

import java.sql.SQLException;

import javax.inject.Inject;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.sucupira.minter_dinter.dao.ConsultaAddColetaDao;
import br.gov.capes.sucupira.minter_dinter.dao.ConsultaBaseOnlineDao;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * 
 * Abstract responsável pelo cadastro do projeto minter/dinter
 * @author Rafael Amorim
 *
 */
public abstract class AbstractCadastroProjetoMinterDinterMBean<T> extends SucupiraMBean<T> {

	/** Responsável pela consulta geral de projetos minter/dinter */
	@Inject
	protected ManutencaoCadastroProjetoMinterDinterMBean projetoMBean;
	
	@Inject
	protected ConsultaAddColetaDao addColetaDao;
	
	@Inject
	protected ConsultaBaseOnlineDao baseOnlineDao;
	
	/** Indica o projeto minter/dinter manipulado pelos casos de uso do fluxo de cadastro */
	protected PropostaMinterDinter projeto;
	
	/** Indica que o MBean já foi chamado pela primeira vez */
	private boolean ativo = false;
	
	/** Indica as mensagens de erro */
	protected ListaMensagens erros;
	
	/** Representa o título de um projeto */
	protected String titulo;

	protected boolean disabled = false;
	
	/**
	 * Indica o título da proposta que será exibido na página
	 * 
	 * @return
	 */
	public abstract String getTitulo();
	
	/**
	 * Responsável por inicializar os dados necessários e redirecionar para a 
	 * próxima página do fluxo
	 * 
	 * @return
	 * @throws ArqException
	 * @throws SQLException 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public abstract String iniciar() throws ArqException, ConfiguracaoAmbienteException;
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 * @throws ArqException
	 * @throws SQLException 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public abstract ListaMensagens validate() throws ArqException, ConfiguracaoAmbienteException;
	
	public abstract String cadastrar() throws ArqException;
	
	/**
	 * Responsável por salvar os dados do caso de uso
	 * 
	 * @return
	 * @throws ArqException
	 * @throws SQLException 
	 */
	public String salvar() throws ArqException{
		String sucesso = cadastrar();
		
		if(sucesso != null)
			addMensagemInformacao("Os dados da " + getTitulo() + " foram cadastrados com sucesso.");
		
		return sucesso;
	}
	
	/**
	 * Responsável por avançar para o próximo passo do fluxo do caso de uso de 
	 * cadastro da proposta
	 * 
	 * @return
	 * @throws ArqException 
	 * @throws SQLException 
	 */
	public String proximo() throws ArqException{
		return redirect(projetoMBean.proximo(projetoMBean.getAba()));
	}
	
	/**
	 * Responsável por voltar ao passo anterior do fluxo do caso de uso de 
	 * cadastro da proposta
	 * 
	 * @return
	 * @throws ArqException 
	 * @throws SQLException 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public String voltar() throws ArqException, ConfiguracaoAmbienteException{
		return redirect(projetoMBean.voltar(projetoMBean.getAba()));
	}
	
	public PropostaMinterDinter getProjeto() {
		return projeto;
	}

	public void setProjeto(PropostaMinterDinter projeto) {
		this.projeto = projeto;
	}

	@Override
	public String cancelar(){
		super.cancelar();
		return redirect("");
	}
	
	public boolean isAtivo() {
		return ativo;
	}

	public void setAtivo(boolean ativo) {
		this.ativo = ativo;
	}

	public ListaMensagens getErros() {
		return erros;
	}

	public void setErros(ListaMensagens erros) {
		this.erros = erros;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public boolean isDisabled() {
		return disabled;
	}

	public void setDisabled(boolean disabled) {
		this.disabled = disabled;
	}
	
}
