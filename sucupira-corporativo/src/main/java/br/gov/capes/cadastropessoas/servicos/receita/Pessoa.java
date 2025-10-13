package br.gov.capes.cadastropessoas.servicos.receita;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

/**
 * Entidade que associa os dados de Pessoa com os dados da Receita Federal
 * 
 * @author Caio César
 *
 */
@XmlAccessorType(XmlAccessType.FIELD)
public class Pessoa {
	
	/** Representa uma mensagem de erro */
    @XmlElement(name = "ERRO")
    private String erro;
    
    /** Associa a entidade Endereços com a Pessoa */
    @XmlElement(name = "ENDERECOS")
    private Enderecos enderecos;
    
    /** Associa a entidade Contatos com a Pessoa */
    @XmlElement(name = "CONTATOS")
    private Contatos contatos;

    public Contatos getContatos() {
        return contatos;
    }

    public void setContatos(Contatos contatos) {
        this.contatos = contatos;
    }

    public String getErro() {
        return erro;
    }

    public void setErro(String erro) {
        this.erro = erro;
    }

    public Enderecos getEnderecos() {
        return enderecos;
    }

    public void setEnderecos(Enderecos enderecos) {
        this.enderecos = enderecos;
    }
    
}