package br.gov.capes.cadastropessoas.servicos.dnit;

/**
 * Entidade que representa o Endereço Físico
 * 
 * @author Marconde
 *
 */

public class Dnit {
		
	private int id;    	
	private String finalidadeEndereco;        
	private String logradouro;       
	private String complemento;        
	private String numero;       
	private String bairro;       
	private String cep;	  	
 	
    private MunicipioDTO municipio;
    private PaisDTO pais;   
	
    private String cidadeExterior;    
    private String usuarioUltimaAlteracao;
    private String dataUltimaAlteracao;       
    private String finalidadePrincipal;

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getFinalidadeEndereco() {
		return finalidadeEndereco;
	}

	public void setFinalidadeEndereco(String finalidadeEndereco) {
		this.finalidadeEndereco = finalidadeEndereco;
	}

	public String getLogradouro() {
		return logradouro;
	}

	public void setLogradouro(String logradouro) {
		this.logradouro = logradouro;
	}

	public String getComplemento() {
		return complemento;
	}

	public void setComplemento(String complemento) {
		this.complemento = complemento;
	}

	public String getNumero() {
		return numero;
	}

	public void setNumero(String numero) {
		this.numero = numero;
	}

	public String getBairro() {
		return bairro;
	}

	public void setBairro(String bairro) {
		this.bairro = bairro;
	}

	public String getCep() {
		return cep;
	}

	public void setCep(String cep) {
		this.cep = cep;
	}

	public MunicipioDTO getMunicipio() {
		return municipio;
	}

	public void setMunicipio(MunicipioDTO municipio) {
		this.municipio = municipio;
	}

	public PaisDTO getPais() {
		return pais;
	}

	public void setPais(PaisDTO pais) {
		this.pais = pais;
	}

	public String getCidadeExterior() {
		return cidadeExterior;
	}

	public void setCidadeExterior(String cidadeExterior) {
		this.cidadeExterior = cidadeExterior;
	}

	public String getUsuarioUltimaAlteracao() {
		return usuarioUltimaAlteracao;
	}

	public void setUsuarioUltimaAlteracao(String usuarioUltimaAlteracao) {
		this.usuarioUltimaAlteracao = usuarioUltimaAlteracao;
	}

	public String getDataUltimaAlteracao() {
		return dataUltimaAlteracao;
	}

	public void setDataUltimaAlteracao(String dataUltimaAlteracao) {
		this.dataUltimaAlteracao = dataUltimaAlteracao;
	}

	public String getFinalidadePrincipal() {
		return finalidadePrincipal;
	}

	public void setFinalidadePrincipal(String finalidadePrincipal) {
		this.finalidadePrincipal = finalidadePrincipal;
	}
		
	/**
	 * Método que associa o endereço ao endereço físico
	 * 
	 * @param endereco
	 */
	public void enderecoToEnderecoFisico(br.gov.capes.corporativo.dominio.EnderecoFisico endereco) {
		
    	endereco.setDsLogradouro(this.getLogradouro() + " " + this.logradouro);
    	endereco.setDsNumeroEndereco(this.getNumero());
    	endereco.setDsComplemento(this.complemento);
    	endereco.setNmBairro(this.getBairro());    	
    	
    	endereco.getMunicipio().setNmMunicipio(this.getMunicipio().getNome());    	
    	endereco.getMunicipio().setCdMunicipioIbge(""+this.getMunicipio().getCodigoIBGE());    	
    	
    	endereco.getMunicipio().getUf().setNmUf(this.getMunicipio().getUf().getNome());
    	endereco.getMunicipio().getUf().setSgUf(this.getMunicipio().getUf().getSigla());
    	endereco.getMunicipio().getUf().setCdUfIbge(this.getMunicipio().getUf().getCodigoIBGE());    	
    	endereco.getMunicipio().getUf().setId(this.getMunicipio().getUf().getId());
    	endereco.getMunicipio().getUf().setNmUf(this.getMunicipio().getUf().getNome());
    	endereco.getMunicipio().getUf().setSgUf(this.getMunicipio().getUf().getSigla());
    	
    	endereco.getMunicipio().setLatitute(this.getMunicipio().getLatitude());
    	endereco.getMunicipio().setLongitude(this.getMunicipio().getLongitude());    
    
    	if(this.cep == null || this.cep.trim().isEmpty())
    		endereco.setNrCep("00000-000");
    	else
    		endereco.setNrCep(this.cep);
    	
    	endereco.setDsLogradouro(this.getLogradouro());
	}

 
}
