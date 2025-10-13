package br.gov.capes.sucupira.pcn.jsf;

import java.util.ArrayList;
import java.util.List;

import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * MRepresenta uma pendência no contexto da solicitação da proposta de programa
 * 
 * @author Thalisson Muriel
 *
 */
public class PendenciaProposta {
	
	/** Indica a aba na listagem */
	private Aba aba;
	
	/** Representa uma lista de mensagens */
	private List<String> mensagens;
	
	
	public PendenciaProposta(Aba aba){
		this.aba = aba;
		mensagens = new ArrayList<String>();
	}
	
	/**
	 * Método responsável por adicionar as pendências
	 * 
	 * @param pendencias
	 */
	public void addPendencias(ListaMensagens pendencias){
		List<String> lista = pendencias.toListString();
		
		for(String m : lista){
			if(m.contains("<b>"))
				mensagens.add(m);
			else
				mensagens.add("- " + m);
		}
	}
	
	/**
	 * Método responsável em indicar se existe pendência
	 * 
	 * @return
	 */
	public boolean isExistePendencia(){
		if(!ValidatorUtil.isEmpty(mensagens))
			return true;
		else
			return false;
	}

	public String getDenominacao(){
		return aba.getDescricao();
	}

	public List<String> getMensagens() {
		return mensagens;
	}

	public void setMensagens(List<String> mensagens) {
		this.mensagens = mensagens;
	}

	public Aba getAba() {
		return aba;
	}

}
