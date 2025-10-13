package br.gov.capes.sucupirabase.jsf.componente;

/**
 * Objeto que representa uma aba utilizada na contrução de casos de uso 
 * com navegação por abas e botões.
 * 
 */

public class Tab {

	/** Indica se a aba está habilitada */
	private boolean habilitada;
	
	/** Indica o titulo da aba utililizada na construção da tela (título da aba)*/
	private String titulo;
	
	/** Indica o formulário contido na aba (página .xhtml)*/
	private String pagina;

	private TabButtonMBean mbean;
	
	private Class<? extends TabButtonMBean> classMBean;
	
	public Tab() {
		super();
	}

	public Tab(String titulo, boolean habilitada, String pagina) {
		super();
		this.titulo = titulo;
		this.habilitada = habilitada;
		this.pagina = pagina;
	}
	
	public Tab(String titulo, boolean habilitada, TabButtonMBean mbean) {
		super();
		this.titulo = titulo;
		this.habilitada = habilitada;
		this.mbean = mbean;
	}
	
	public Tab(String titulo, boolean habilitada, Class<? extends TabButtonMBean> clazz) {
		super();
		this.titulo = titulo;
		this.habilitada = habilitada;
		this.classMBean = clazz;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public boolean isHabilitada() {
		return habilitada;
	}

	public void setHabilitada(boolean habilitada) {
		this.habilitada = habilitada;
	}

	public String getPagina() {
		return pagina;
	}

	public void setPagina(String pagina) {
		this.pagina = pagina;
	}

	public TabButtonMBean getMbean() {
		return mbean;
	}

	public void setMbean(TabButtonMBean mbean) {
		this.mbean = mbean;
	}

	public Class<? extends TabButtonMBean> getClassMBean() {
		return classMBean;
	}

	public void setClassMBean(Class<? extends TabButtonMBean> classMBean) {
		this.classMBean = classMBean;
	}
	
}
