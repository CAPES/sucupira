package br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util;

import java.util.HashSet;

import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Representa uma pendência relacionado a uma categoria, com suas diversas mensagens
 * 
 * @author Jusabe Samuel
 */
public class Pendencia {

	private String denominacao;
	
	/** Categoria da pendência */
	private final ECategoriaVerificacaoPendencia categoria;
	
	/** Mensagens que a pendência possui */
	private HashSet<MensagemPendencia> mensagens;
	
	/** Indica o ID do dado/obj que foi gerado a pendência */
	private Long idObj;
	
	/** Indica a CLASSE do dado/obj que foi gerado a pendência */
	private Class<?> classObj;
	
	/**
	 * Construtor de uma pendência
	 * @param denominacao
	 * @param categoria
	 * @param obj
	 */
	public Pendencia(String denominacao, ECategoriaVerificacaoPendencia categoria, PersistDB obj){
		this.denominacao = denominacao;
		this.categoria = categoria;
		this.mensagens = new HashSet<MensagemPendencia>();
		if(ValidatorUtil.isNotEmpty(obj)){
			this.idObj = obj.getId();
			this.classObj = obj.getClass();
		}
	}
	
	/**
	 * Adiciona uma mensagem de erro
	 * @param mensagem
	 */
	public void addMensagemErro(String mensagem){
		mensagens.add(new MensagemPendencia(ETipoMensagemPendencia.ERRO, mensagem));
	}
	
	/**
	 * Adiciona uma mensagem de aviso a pendência
	 * @param mensagem
	 */
	public void addMensagemAviso(String mensagem){
		mensagens.add(new MensagemPendencia(ETipoMensagemPendencia.AVISO, mensagem));
	}
	
	/**
	 * Verifica se existe alguma mensagem de validação
	 * @return
	 */
	public boolean existeMensagem(){
		return ValidatorUtil.isNotEmpty(mensagens);
	}
	
	/**
	 * Verifica se existe alguma mensagem de erro
	 * @return
	 */
	public boolean existeMensagemErro(){
		for(MensagemPendencia m : mensagens){
			if(m.isErro()){
				return true;
			}
		}
		return false;
	}

	public ECategoriaVerificacaoPendencia getCategoria() {
		return categoria;
	}

	public Long getIdObj() {
		return idObj;
	}

	public void setIdObj(Long idObj) {
		this.idObj = idObj;
	}

	public Class<?> getClassObj() {
		return classObj;
	}

	public void setClassObj(Class<?> classObj) {
		this.classObj = classObj;
	}

	public HashSet<MensagemPendencia> getMensagens() {
		return mensagens;
	}

	public void setMensagens(HashSet<MensagemPendencia> mensagens) {
		this.mensagens = mensagens;
	}

	public String getDenominacao() {
		return denominacao;
	}

	public void setDenominacao(String denominacao) {
		this.denominacao = denominacao;
	}
}
