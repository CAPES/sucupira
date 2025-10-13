package br.gov.capes.cadastropessoas.servicos.dnit;

/**
 * Entidade que associa os dados da Região
 * 
 * @author Marconde
 *
 */
public class RegiaoDTO {
	
	private int id;
    private String nome;
    private String sigla;
    private int codigoIBGE;
    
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
	public int getCodigoIBGE() {
		return codigoIBGE;
	}
	public void setCodigoIBGE(int codigoIBGE) {
		this.codigoIBGE = codigoIBGE;
	}
    
}
