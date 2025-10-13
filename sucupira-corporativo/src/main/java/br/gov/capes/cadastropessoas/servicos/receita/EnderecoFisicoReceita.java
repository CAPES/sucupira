package br.gov.capes.cadastropessoas.servicos.receita;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

import br.gov.capes.corporativo.dominio.Municipio;
import br.gov.capes.corporativo.dominio.Uf;

/**
 * Entidade que representa o Endereço Físico
 * 
 * @author Caio César
 *
 */
@XmlAccessorType(XmlAccessType.FIELD)
public class EnderecoFisicoReceita {
	
	/** Indica o Bairro de um endereço */
    @XmlElement(name = "no_bairro")
    private String bairro;
    
    /** Indica o CEP de um endereço */
    @XmlElement(name = "nu_cep")
    private String cep;
    
    /** Indica a localidade de um endereço */
    @XmlElement(name = "co_municipio")
    private String localidade;
    
    /** Indica o tipo de Logradouro de um endereço */
    @XmlElement(name = "tipo_logradouro")
    private String tipoLogradouro;
    
    /** Indica o Logradouro */
    @XmlElement(name = "no_logradouro")
    private String logradouro;
    
    /** Indica o complomento do Logradouro */
    @XmlElement(name = "no_complemento_logradouro")
    private String complemento;
    
    /** Indica a Unidade Federativa (Estado) */
    @XmlElement(name = "sg_uf")
    private String uf;
    
    /** Indica o código do Logradouro */
    @XmlElement(name = "co_logradouro")
    private int codigoLogradouro;
    
    /** Indica a abreviatura do Logradouro */
    @XmlElement(name = "no_logradouro_abrev")
    private String abreviaturaLogradouro;
    
    /** Indica o código IBGE */
    @XmlElement(name = "co_ibge")
    private String codIbge;
    
    /** Indica o tipo do endereço */
    @XmlElement(name = "co_tipo_endereco_pessoa")
    private Short tipoEndereco;
    
    /** Código IBGE */
    @XmlElement(name = "co_cidade")
    private String codigoIbge;
    
    /** Indica um erro */
    @XmlElement(name = "ERRO")
    private String erro;
    
    /** Indica um Bairro do endereço */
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

    public String getLocalidade() {
        return localidade;
    }

    public void setLocalidade(String localidade) {
        this.localidade = localidade;
    }

    public String getTipoLogradouro() {
        return tipoLogradouro;
    }

    public void setTipoLogradouro(String tipoLogradouro) {
        this.tipoLogradouro = tipoLogradouro;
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
    
    public String getUf() {
        return uf;
    }

    public void setUf(String uf) {
        this.uf = uf;
    }

    public Short getTipoEndereco() {
        return tipoEndereco;
    }

    public void setTipoEndereco(Short tipoEndereco) {
        this.tipoEndereco = tipoEndereco;
    }

    public String getCodigoIbge() {
        return codigoIbge;
    }

    public void setCodigoIbge(String codigoIbge) {
        this.codigoIbge = codigoIbge;
    }

    public String getErro() {
        return erro;
    }

    public void setErro(String erro) {
        this.erro = erro;
    }
 
    public int getCodigoLogradouro() {
		return codigoLogradouro;
	}

	public void setCodigoLogradouro(int codigoLogradouro) {
		this.codigoLogradouro = codigoLogradouro;
	}

	public String getAbreviaturaLogradouro() {
		return abreviaturaLogradouro;
	}

	public void setAbreviaturaLogradouro(String abreviaturaLogradouro) {
		this.abreviaturaLogradouro = abreviaturaLogradouro;
	}

	public String getCodIbge() {
		return codIbge;
	}

	public void setCodIbge(String codIbge) {
		this.codIbge = codIbge;
	}
	
	/**
	 * Método que associa o endereço ao endereço físico
	 * 
	 * @param endereco
	 */
	public void enderecoToEnderecoFisico(br.gov.capes.corporativo.dominio.EnderecoFisico endereco){
    	endereco.setDsLogradouro(this.getTipoLogradouro() + " " + this.logradouro);
    	endereco.setNmBairro(this.getBairro());
    	endereco.setDsComplemento(this.complemento);
    	endereco.setMunicipio(new Municipio());
    	if(this.cep == null || this.cep.trim().isEmpty())
    		endereco.setNrCep("00000-000");
    	else
    		endereco.setNrCep(this.cep);
    	
    	endereco.getMunicipio().setNmMunicipio(this.localidade);
    	endereco.getMunicipio().setCdMunicipioIbge(this.codigoIbge);
    	endereco.getMunicipio().setUf(new Uf());
    	endereco.getMunicipio().getUf().setNmUf(this.uf);
	}
    
}