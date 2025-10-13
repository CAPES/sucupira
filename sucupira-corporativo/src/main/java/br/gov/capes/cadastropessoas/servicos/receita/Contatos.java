package br.gov.capes.cadastropessoas.servicos.receita;

import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

/**
 * Entidade que representa uma lista de contatos
 * 
 * @author Caio César
 *
 */
@XmlAccessorType(XmlAccessType.FIELD)
public class Contatos {
	
	/** Lista de contatos */
    @XmlElement(name="CONTATO")
    private List<Contato> all;

    public List<Contato> getAll() {
        return all;
    }

    public void setContato(List<Contato> contatos) {
        this.all = contatos;
    }
    
}