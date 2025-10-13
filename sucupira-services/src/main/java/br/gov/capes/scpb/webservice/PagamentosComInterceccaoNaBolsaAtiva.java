
package br.gov.capes.scpb.webservice;

import java.util.ArrayList;
import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for pagamentosComInterceccaoNaBolsaAtiva complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="pagamentosComInterceccaoNaBolsaAtiva">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="pagamentoComInterceccao" type="{http://soap.servico.financeiro.capes.gov.br/}pagamentoEfetuado" maxOccurs="unbounded" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "pagamentosComInterceccaoNaBolsaAtiva", propOrder = {
    "pagamentoComInterceccao"
})
public class PagamentosComInterceccaoNaBolsaAtiva {

    @XmlElement(nillable = true)
    protected List<PagamentoEfetuado> pagamentoComInterceccao;

    /**
     * Gets the value of the pagamentoComInterceccao property.
     * 
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the pagamentoComInterceccao property.
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getPagamentoComInterceccao().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link PagamentoEfetuado }
     * 
     * 
     */
    public List<PagamentoEfetuado> getPagamentoComInterceccao() {
        if (pagamentoComInterceccao == null) {
            pagamentoComInterceccao = new ArrayList<PagamentoEfetuado>();
        }
        return this.pagamentoComInterceccao;
    }

}
