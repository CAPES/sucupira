package br.gov.capes.cadastropessoas.servicos.receita;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

/**
 * Entidade que representa a situação de resposta de pessoa Física a receita federal
 * 
 * @author Caio César
 *
 */
@XmlRootElement(name="RESPOSTA")
@XmlAccessorType(XmlAccessType.FIELD)
public class RespostaPessoaFisica {
	
	/** Representa os contatos de pessoa física */
    @XmlElement(name="CONTATO")
    private Contatos contatos;
    
    /** Representa os dados de pessoa física associados a receita federal */
    @XmlElement(name="PESSOA")
    private PessoaFisicaReceita pessoa;

    public Contatos getContatos() {
        return contatos;
    }

    public void setContato(Contatos contatos) {
        this.contatos = contatos;
    }

    public PessoaFisicaReceita getPessoa() {
        return pessoa;
    }

    public void setPessoa(PessoaFisicaReceita pessoa) {
        this.pessoa = pessoa;
    }
}