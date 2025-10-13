package br.gov.capes.cadastropessoas.servicos.receita;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

import br.gov.capes.corporativo.dominio.EnderecoFisico;

/**
 * Entidade que representa o Endereço de uma pessoa
 * 
 * @author Caio César
 *
 */
@XmlAccessorType(XmlAccessType.FIELD)
public class Endereco {
	
	/** Indica o Bairro de um endereço */
    @XmlElement(name = "ds_bairro")
    private String bairro;
    
    /** Indica um CEP de um endereço */
    @XmlElement(name = "nu_cep")
    private String cep;
    
    /** Indica a localidade de um endereço */
    @XmlElement(name = "ds_localidade")
    private String localidade;
    
    /** Indica o tipo do Logradouro de um endereço */
    @XmlElement(name = "ds_tipo_logradouro")
    private String tipoLogradouro;
    
    /** Indica o Logradouro de um endereço */
    @XmlElement(name = "ds_logradouro")
    private String logradouro;
    
    /** Complemtento do Logradouro do endereço */
    @XmlElement(name = "ds_logradouro_comp")
    private String complemento;
    
    /** Número do endereço */
    @XmlElement(name = "ds_numero")
    private String numero;
    
    /** Ponto de Referência para o endereço */
    @XmlElement(name = "ds_ponto_referencia")
    private String pontoReferencia;
    
    /** Unidade Federativa (Estado) */
    @XmlElement(name = "sg_uf")
    private String uf;
    
    /** Tipo do endereço */
    @XmlElement(name = "co_tipo_endereco_pessoa")
    private Short tipoEndereco;
    
    /** Código IBGE */
    @XmlElement(name = "co_cidade")
    private String codigoIbge;
    
    /** Representa um erro */
    @XmlElement(name = "ERRO")
    private String erro;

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

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getPontoReferencia() {
        return pontoReferencia;
    }

    public void setPontoReferencia(String pontoReferencia) {
        this.pontoReferencia = pontoReferencia;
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
    
    public void enderecoToEnderecoFisico(EnderecoFisico endereco){
    	endereco.setDsLogradouro(this.logradouro);
    	endereco.setNmBairro(this.getBairro());
    	endereco.setDsComplemento(this.complemento);
    }
    
}