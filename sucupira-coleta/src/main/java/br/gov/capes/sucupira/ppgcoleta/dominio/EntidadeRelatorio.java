package br.gov.capes.sucupira.ppgcoleta.dominio;

import java.io.Serializable;
import java.util.List;

import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Entidade que representa marcadores de relatório
 * 
 * @author Jusabe Samuel
 *
 */
public class EntidadeRelatorio implements Serializable {

	private boolean selecionado;
	
	private String label;
	
	private Class<?> classe;
	
	public <T extends PersistDB> EntidadeRelatorio(boolean selecionado, String label, Class<T> classe){
		this.selecionado = selecionado;
		this.label = label;
		this.classe = classe;
	}
	
	public static <T extends PersistDB> boolean isContido(List<EntidadeRelatorio> entidades, Class<T> classeCheck) {
		boolean contido = false;
		if(ValidatorUtil.isNotEmpty(entidades)){
			for(EntidadeRelatorio e : entidades){
				if(e.getClasse().equals(classeCheck)){
					contido = true;
					break;
				}
			}
		}
		return contido;
	}

	public boolean isSelecionado() {
		return selecionado;
	}

	public void setSelecionado(boolean selecionado) {
		this.selecionado = selecionado;
	}

	public String getLabel() {
		return label;
	}

	public void setLabel(String label) {
		this.label = label;
	}

	public Class<?> getClasse() {
		return classe;
	}

	public <T extends PersistDB> void setClasse(Class<T> classe) {
		this.classe = classe;
	}

}
