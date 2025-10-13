package br.gov.capes.arq.helper;


/**
 * Estrutura de que representa um par de elementos
 * 
 * @author Jusabe Samuel
 *
 * @param <F>
 * @param <S>
 */
public class Pair<F, S> {
    private F first; 
    private S second; 

    public Pair(F first, S second) {
        this.first = first;
        this.second = second;
    }

    public void setFirst(F first) {
        this.first = first;
    }

    public void setSecond(S second) {
        this.second = second;
    }

    public F getFirst() {
        return first;
    }

    public S getSecond() {
        return second;
    }
    
    @Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof Pair){
			Pair<?, ?> pair = (Pair<?, ?>) obj;
		    return (this.first == null && pair.getFirst() == null || this.first.equals(pair.getFirst())) 
		    		&& (this.second == null && pair.getSecond() == null || this.second.equals(pair.getSecond()));
		}
		
		return false;
	}
    
    @Override
	public String toString() {
		return String.format("first: %s, second: %s", this.first != null ? this.first.toString() : null, this.second != null ? this.second.toString() : null);
	}
}
