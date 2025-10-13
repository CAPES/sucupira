package br.gov.capes.sucupira.pcn.dto;

import java.io.Serializable;

public class PoloSisuabDTO implements Serializable {

	private static final long serialVersionUID = 3151730220068679248L;

	private long idPolo;
	
	private String uf;

	private long idMunicipio;
	
	private String nomeMunicipio;
	
	private String nomeBairro;

	private long idTipoPolo;

	private String descricaoTipoPolo;
	
	private String nomePolo;
	
	private long idPessoaMantenedora;
	
	private String nomePessoaMantenedora;
	
	private String latitude;
	
	private String longitude;

	public long getIdPolo() {
		return idPolo;
	}

	public void setIdPolo(long idPolo) {
		this.idPolo = idPolo;
	}

	public String getUf() {
		return uf;
	}

	public void setUf(String uf) {
		this.uf = uf;
	}

	public long getIdMunicipio() {
		return idMunicipio;
	}

	public void setIdMunicipio(long idMunicipio) {
		this.idMunicipio = idMunicipio;
	}

	public String getNomeMunicipio() {
		return nomeMunicipio;
	}

	public void setNomeMunicipio(String nomeMunicipio) {
		this.nomeMunicipio = nomeMunicipio;
	}

	public String getNomeBairro() {
		return nomeBairro;
	}

	public void setNomeBairro(String nomeBairro) {
		this.nomeBairro = nomeBairro;
	}

	public long getIdTipoPolo() {
		return idTipoPolo;
	}

	public void setIdTipoPolo(long idTipoPolo) {
		this.idTipoPolo = idTipoPolo;
	}

	public String getDescricaoTipoPolo() {
		return descricaoTipoPolo;
	}

	public void setDescricaoTipoPolo(String tipoPolo) {
		this.descricaoTipoPolo = tipoPolo;
	}

	public String getNomePolo() {
		return nomePolo;
	}

	public void setNomePolo(String nomePolo) {
		this.nomePolo = nomePolo;
	}

	public long getIdPessoaMantenedora() {
		return idPessoaMantenedora;
	}

	public void setIdPessoaMantenedora(long idPessoaMantenedora) {
		this.idPessoaMantenedora = idPessoaMantenedora;
	}

	public String getNomePessoaMantenedora() {
		return nomePessoaMantenedora;
	}

	public void setNomePessoaMantenedora(String nomePessoaMantenedora) {
		this.nomePessoaMantenedora = nomePessoaMantenedora;
	}

	public String getLatitude() {
		return latitude;
	}

	public void setLatitude(String latitude) {
		this.latitude = latitude;
	}

	public String getLongitude() {
		return longitude;
	}

	public void setLongitude(String longitude) {
		this.longitude = longitude;
	}
	
}
