package br.gov.capes.cadastropessoas.servicos.receita;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

/**
 * Entidade que representa o contato de uma pessoa
 * 
 * @author Caio César
 *
 */
@XmlAccessorType(XmlAccessType.FIELD)
public class Contato {
    
    /** Indica o tipo de Contato */
    @XmlElement(name="co_tipo_contato_pessoa")
    private String tipoContato;
    
    /** Indica a Descrição do contato */
    @XmlElement(name="ds_contato_pessoa")
    private String descricao;
    
    /** Indica um erro */
    @XmlElement(name="ERRO")
    private String erro;

    public String getTipoContato() {
        return tipoContato;
    }

    public void setTipoContato(String tipoContato) {
        this.tipoContato = tipoContato;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getErro() {
        return erro;
    }

    public void setErro(String erro) {
        this.erro = erro;
    }
}