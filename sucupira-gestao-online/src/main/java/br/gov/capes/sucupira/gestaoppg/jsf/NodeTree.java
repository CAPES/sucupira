package br.gov.capes.sucupira.gestaoppg.jsf;

import org.richfaces.model.TreeNodeImpl;

import br.gov.capes.corporativo.dominio.AreaConhecimento;

/**
 * A classe que representa a organização da árvore
 * 
 * @author Thalisson Muriel
 *
 * @param <T>
 */
public class NodeTree extends TreeNodeImpl{
	
	private AreaConhecimento data;
	
    private String tipo;
    
    public NodeTree(){
        super();
    }
    
    public NodeTree(String tipo){
        super();
        this.tipo = tipo;
    } 
    
	public AreaConhecimento getData(){
		return data;
	}
	
	public void setData(AreaConhecimento data){
		this.data = data;
	}
	
	public String getTipo() {
		return tipo;
	}

	public void setTipo(String tipo) {
		this.tipo = tipo;
	}

	@Override
    public String toString() {  
        return this.data.getCodigoNome();
    }

}
