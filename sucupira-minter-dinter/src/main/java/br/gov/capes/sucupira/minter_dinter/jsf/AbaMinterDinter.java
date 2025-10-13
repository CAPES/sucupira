package br.gov.capes.sucupira.minter_dinter.jsf;

/**
 * Representa uma aba no cadastro de um projeto Minter/Dinter
 * @author Rafael Amorim
 *
 */
public class AbaMinterDinter {
	
	/** Representa a ordem das abas */
	private long ordem;
	
	/** Representa o título na aba */
	private String titulo;
	
	
	private AbstractCadastroProjetoMinterDinterMBean mbean;

	public AbaMinterDinter(AbstractCadastroProjetoMinterDinterMBean mbean){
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


	public AbstractCadastroProjetoMinterDinterMBean getMbean() {
		return mbean;
	}


	public void setMbean(AbstractCadastroProjetoMinterDinterMBean mbean) {
		this.mbean = mbean;
	}
	
	

}
