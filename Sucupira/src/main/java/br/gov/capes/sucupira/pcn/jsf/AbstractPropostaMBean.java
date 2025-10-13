package br.gov.capes.sucupira.pcn.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.faces.model.SelectItem;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupirabase.jsf.PortalPublicoMBean;

/**
 * Classe abstrata responsável pela consulta geral de propostas
 * 
 * @author Thalisson Muriel
 *
 */
public abstract class AbstractPropostaMBean extends PortalPublicoMBean<PropostaPrograma>{
	
	public final static String MINHAS_PROPOSTAS = "/public/proposta/index_solicitacoes";
	
	/** Responsável pela consulta geral de propostas */
	protected PropostaMBean propostaMBean;
	
	/** Indica a proposta manipulada pelos casos de uso do fluxo de cadastro */
	protected PropostaPrograma proposta;
	
	/** Indica que o MBean já foi chamado pela primeira vez */
	private boolean ativo = false;
	
	/** Indica as mensagens de erro */
	protected ListaMensagens erros;
	
	/** Representa o título de uma proposta */
	protected String titulo;
	
	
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
	 */
	public abstract String iniciar() throws ArqException;
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 * @throws ArqException
	 */
	public abstract ListaMensagens validate() throws ArqException;
	
	public abstract String cadastrar() throws ArqException;
	
	/**
	 * Responsável por salvar os dados do caso de uso
	 * 
	 * @return
	 * @throws ArqException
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
	 */
	public String proximo() throws ArqException{
		return redirect(propostaMBean.proximo(propostaMBean.getAba()));
	}
	
	/**
	 * Responsável por voltar ao passo anterior do fluxo do caso de uso de 
	 * cadastro da proposta
	 * 
	 * @return
	 * @throws ArqException 
	 */
	public String voltar() throws ArqException{
		return redirect(propostaMBean.voltar(propostaMBean.getAba()));
	}
	
	public boolean isNovoCurso(){
		return ValidatorUtil.isNotEmpty(proposta.getPrograma());
	}
	
	/**
	 * Responsável por recuperar os docentes vinculados à proposta
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getDocentes() throws Exception{
		if(proposta != null && !ValidatorUtil.isEmpty(proposta.getDocentes()))
			return toSelectItens(proposta.getDocentes(), "id", "pessoa.nomeCpf");
		else
			return toSelectItens(new ArrayList<SelectItem>(), "id", "pessoa.nomeCpf");
	}
	
	@Override
	public String cancelar(){
		super.cancelar();
		return redirect(MINHAS_PROPOSTAS);
	}

	public PropostaPrograma getProposta() {
		return proposta;
	}

	public void setProposta(PropostaPrograma proposta) {
		this.proposta = proposta;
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

	public PropostaMBean getPropostaMBean() {
		return propostaMBean;
	}

	public void setPropostaMBean(PropostaMBean propostaMBean) {
		this.propostaMBean = propostaMBean;
	}
	
}