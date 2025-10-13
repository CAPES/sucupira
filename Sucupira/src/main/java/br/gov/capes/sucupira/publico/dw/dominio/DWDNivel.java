package br.gov.capes.sucupira.publico.dw.dominio;

public enum DWDNivel {

	MESTRADO("MESTRADO","MES"),DOUTORADO("DOUTORADO","DOU"),
    MESTRADO_DOUTORADO("MESTRADO/DOUTORADO","DM"),MESTRADO_PROFISSIONAL("MESTRADO PROFISSIONAL","MEP"),
    DOUTORADO_PROFISSIONAL("DOUTORADO PROFISSIONAL","DP"), MESTRADO_PROFISSIONAL_DOUTORADO_PROFISSIONAL("MESTRADO PROFISSIONAL/DOUTORADO PROFISSIONAL","MPDP");

	private String valor;
	private String codigo;
	
	private DWDNivel(String valor,String codigo) {
		this.valor = valor;
		this.codigo = codigo;
	}

	public String getValor() {
		return valor;
	}

	public void setValor(String valor) {
		this.valor = valor;
	}

	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}

	public static DWDNivel getNivelPorValor(String valor){
		
		for (DWDNivel n : DWDNivel.values())
			if (n.valor.equals(valor))
				return n;
		
		return null;
	}
	
	public static String recuperarCodigo(String valor){
		for (DWDNivel n : DWDNivel.values())
			if (n.valor.equals(valor))
				return n.codigo;
		
		return null;
	}
}
