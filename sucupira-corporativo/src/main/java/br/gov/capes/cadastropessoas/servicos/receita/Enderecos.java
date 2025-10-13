package br.gov.capes.cadastropessoas.servicos.receita;

import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

/**
 * Entidade que representa uma lista de endereços
 * 
 * @author Caio César
 *
 */
@XmlAccessorType(XmlAccessType.FIELD)
public class Enderecos {
	
	/** Indica uma lista de endereços */
    @XmlElement(name="ENDERECO")
    private List<Endereco> all;

    public List<Endereco> getAll() {
        return all;
    }

    public void setAll(List<Endereco> enderecos) {
        this.all = enderecos;
    }
}