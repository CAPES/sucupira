package br.gov.capes.sucupira.pcn.jsf;

/**
 * Representa uma aba do caso de uso de solicitação de proposta de programa/curso
 * 
 * @author Thalisson Muriel
 *
 */
public class Aba {
	
	/** Representa a ordem das abas */
	private long ordem;
	
	/** Representa o título na aba */
	private String titulo;
	
	private AbstractPropostaMBean mbean;
	
	/**
	 * Construtor
	 * 
	 * @param mbean
	 */
	public Aba(AbstractPropostaMBean mbean){
		this.mbean = mbean;
		titulo = mbean.getTitulo();
	}
	
	public String getDescricao(){
		return ordem+1 + ". " + titulo;
	}

	public long getOrdem() {
		return ordem;
	}

	public void setOrdem(long ordem) {
		this.ordem = ordem;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public AbstractPropostaMBean getMbean() {
		return mbean;
	}

	public void setMbean(AbstractPropostaMBean mbean) {
		this.mbean = mbean;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + ordem);
		return result;
	}
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof Aba)
			return ((Aba)obj).getOrdem() == this.getOrdem();
		
		return false;
	}

}
