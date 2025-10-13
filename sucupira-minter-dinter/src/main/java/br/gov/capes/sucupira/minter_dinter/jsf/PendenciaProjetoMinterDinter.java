package br.gov.capes.sucupira.minter_dinter.jsf;

import java.util.ArrayList;
import java.util.List;

import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Representa uma pendencia no projeto Minter/Dinter
 * @author Rafael Amorim
 *
 */
public class PendenciaProjetoMinterDinter {

	/** Indica a aba na listagem */
	private AbaMinterDinter aba;
	
	/** Representa uma lista de mensagens */
	private List<String> mensagens;
	
	public PendenciaProjetoMinterDinter(AbaMinterDinter aba){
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
		return !ValidatorUtil.isEmpty(mensagens);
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

	public AbaMinterDinter getAba() {
		return aba;
	}
	
}
