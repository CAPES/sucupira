package br.gov.capes.cadastropessoas.servicos.dnit;

/**
 * Entidade que associa os dados do Municipio
 * 
 * @author Marconde
 *
 */

public class MunicipioDTO {
	      
   private int id;               
   private String nome;             
   private String codigoIBGE;          
   private int codigoSIAFI;       
   private double latitude;          
   private double longitude;     
   
   private UfDTO uf;
   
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
	
	public String getCodigoIBGE() {
		return codigoIBGE;
	}
	
	public void setCodigoIBGE(String codigoIBGE) {
		this.codigoIBGE = codigoIBGE;
	}
	
	public int getCodigoSIAFI() {
		return codigoSIAFI;
	}
	
	public void setCodigoSIAFI(int codigoSIAFI) {
		this.codigoSIAFI = codigoSIAFI;
	}
	
	public double getLatitude() {
		return latitude;
	}
	
	public void setLatitude(double latitude) {
		this.latitude = latitude;
	}
	
	public double getLongitude() {
		return longitude;
	}
	
	public void setLongitude(double longitude) {
		this.longitude = longitude;
	}
	
	public long getCodigoGeoname() {
		return codigoGeoname;
	}
	
	public void setCodigoGeoname(long codigoGeoname) {
		this.codigoGeoname = codigoGeoname;
	}
	
	public UfDTO getUf() {
		return uf;
	}
	
	public void setUf(UfDTO uf) {
		this.uf = uf;
	}	

}