package br.gov.capes.sucupira.coletaonline.dto;

public class ColetaDiscenteBolsaAnoIes {

	Long idAddDiscente;
	Long idDiscente;
    String nmPessoa;
    String numeroIdentificador;
    Long tipoIdentificador;
    Long idPessoa;
    
	public Long getIdAddDiscente() {
		return idAddDiscente;
	}
	public void setIdAddDiscente(Long idAddDiscente) {
		this.idAddDiscente = idAddDiscente;
	}
	public Long getIdDiscente() {
		return idDiscente;
	}
	public void setIdDiscente(Long idDiscente) {
		this.idDiscente = idDiscente;
	}
	public String getNmPessoa() {
		return nmPessoa;
	}
	public void setNmPessoa(String nmPessoa) {
		this.nmPessoa = nmPessoa;
	}
	public String getNumeroIdentificador() {
		return numeroIdentificador;
	}
	public void setNumeroIdentificador(String numeroIdentificador) {
		this.numeroIdentificador = numeroIdentificador;
	}
	public Long getTipoIdentificador() {
		return tipoIdentificador;
	}
	public void setTipoIdentificador(Long tipoIdentificador) {
		this.tipoIdentificador = tipoIdentificador;
	}
	public Long getIdPessoa() {
		return idPessoa;
	}
	public void setIdPessoa(Long idPessoa) {
		this.idPessoa = idPessoa;
	}
    
}
