package br.gov.capes.cadastropessoas.servicos.receita;
import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElementWrapper;
import javax.xml.bind.annotation.XmlRootElement;

/**
 * Entidade que representa a situação de resposta de pessoa Jurídica a receita federal
 * 
 * @author Caio César
 *
 */
@XmlRootElement(name="RESPOSTA")
@XmlAccessorType(XmlAccessType.FIELD)
public class RespostaPessoaJuridica {

	/** Representa os contatos referente a pessoa jurídica */
	@XmlElementWrapper(name = "CONTATOS")
    @XmlElement(name="CONTATO")
    private List<Contatos> contatos;
    
	/** Representa os dados de pessoa jurídica associados a receita federal */
    @XmlElement(name="PESSOA")
    private PessoaJuridicaReceita pessoa;

    public List<Contatos> getContatos() {
		return contatos;
	}

	public void setContatos(List<Contatos> contatos) {
		this.contatos = contatos;
	}

	public PessoaJuridicaReceita getPessoa() {
        return pessoa;
    }

    public void setPessoa(PessoaJuridicaReceita pessoa) {
        this.pessoa = pessoa;
    }
}