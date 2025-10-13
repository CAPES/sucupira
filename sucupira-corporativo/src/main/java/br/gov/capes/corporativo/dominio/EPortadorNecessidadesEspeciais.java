package br.gov.capes.corporativo.dominio;

/**
 * Enum que indica as opções possíveis de necessidades especiais para as pessoas físicas. 
 */
public enum EPortadorNecessidadesEspeciais {

	NAO_INFORMADO(null, "--SELECIONE--"), 
	SIM(Boolean.TRUE, "Sim"), 
	NAO(Boolean.FALSE, "Não");
	
	private final Boolean opcao;
	
	private final String descricao;
	
	private EPortadorNecessidadesEspeciais(Boolean opcao, String descricao){
		this.opcao = opcao;
		this.descricao = descricao;
	}

	public static EPortadorNecessidadesEspeciais valueOf(Boolean opcao){
		if(opcao == null)
			return NAO_INFORMADO;
		if(opcao)
			return SIM;
		else
			return NAO; 
	}
	
	public Boolean getOpcao(){
		return opcao;
	}
	
	public String getDescricao() {
		return descricao;
	}
	
}
