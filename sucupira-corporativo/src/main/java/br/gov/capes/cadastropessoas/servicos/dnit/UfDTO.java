package br.gov.capes.cadastropessoas.servicos.dnit;

/**
 * Entidade que associa os dados da UF
 * 
 * @author Marconde
 *
 */

public class UfDTO {
	
	private int id;
    private String nome;
    private String sigla;
    private String codigoIBGE;
    
    private RegiaoDTO regiao;		
    private PaisDTO pais;    
    
    private Double latitude;
    private Double longitude;
    private long codigoGeoname;
    
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getNome() {
		return nome;
	}
	public void setNome(String nome) {
		this.nome = nome;
	}
	public String getSigla() {
		return sigla;
	}
	public void setSigla(String sigla) {
		this.sigla = sigla;
	}
	public String getCodigoIBGE() {
		return codigoIBGE;
	}
	public void setCodigoIBGE(String codigoIBGE) {
		this.codigoIBGE = codigoIBGE;
	}
	public RegiaoDTO getRegiao() {
		return regiao;
	}
	public void setRegiao(RegiaoDTO regiao) {
		this.regiao = regiao;
	}
	public PaisDTO getPais() {
		return pais;
	}
	public void setPais(PaisDTO pais) {
		this.pais = pais;
	}
	public Double getLatitude() {
		return latitude;
	}
	public void setLatitude(Double latitude) {
		this.latitude = latitude;
	}
	public Double getLongitude() {
		return longitude;
	}
	public void setLongitude(Double longitude) {
		this.longitude = longitude;
	}
	public long getCodigoGeoname() {
		return codigoGeoname;
	}
	public void setCodigoGeoname(long codigoGeoname) {
		this.codigoGeoname = codigoGeoname;
	}
		
}
