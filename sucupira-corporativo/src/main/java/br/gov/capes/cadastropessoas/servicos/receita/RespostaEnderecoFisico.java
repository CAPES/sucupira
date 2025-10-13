package br.gov.capes.cadastropessoas.servicos.receita;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

/**
 * Entidade responsável pela situação de resposta de Endereço Físico a receita federal
 * 
 * @author Caio César
 *
 */
@XmlRootElement(name="RESPOSTA")
@XmlAccessorType(XmlAccessType.FIELD)
public class RespostaEnderecoFisico {

    @XmlElement(name="NODELIST")
    private EnderecoFisicoReceita endereco;

	public EnderecoFisicoReceita getEndereco() {
		return endereco;
	}

	public void setEndereco(EnderecoFisicoReceita endereco) {
		this.endereco = endereco;
	}
    
    
   
}