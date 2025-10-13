package br.gov.capes.cadastropessoas.servicos.dnit;

/**
 * Entidade que associa os dados do Pais
 * 
 * @author Marconde
 *
 */
public class PaisDTO {
	
	private int id;	
    private String nome;	
    private String siglaPais;	
    private int codigoSIAFI;	
    private String codigoISO;	
    private String complementoPais;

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

	public String getSiglaPais() {
		return siglaPais;
	}

	public void setSiglaPais(String siglaPais) {
		this.siglaPais = siglaPais;
	}

	public int getCodigoSIAFI() {
		return codigoSIAFI;
	}

	public void setCodigoSIAFI(int codigoSIAFI) {
		this.codigoSIAFI = codigoSIAFI;
	}

	public String getCodigoISO() {
		return codigoISO;
	}

	public void setCodigoISO(String codigoISO) {
		this.codigoISO = codigoISO;
	}

	public String getComplementoPais() {
		return complementoPais;
	}

	public void setComplementoPais(String complementoPais) {
		this.complementoPais = complementoPais;
	}

}
