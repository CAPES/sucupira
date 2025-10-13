
package br.gov.capes.scpb.webservice;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for getHistoricoPagamentosByIdentificadorRegistradoEmLoteResponse complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="getHistoricoPagamentosByIdentificadorRegistradoEmLoteResponse">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="return" type="{http://webservice.scpb.capes.gov.br/}listaDeDadosDePagamentos" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "getHistoricoPagamentosByIdentificadorRegistradoEmLoteResponse", propOrder = {
    "_return"
})
public class GetHistoricoPagamentosByIdentificadorRegistradoEmLoteResponse {

    @XmlElement(name = "return")
    protected ListaDeDadosDePagamentos _return;

    /**
     * Gets the value of the return property.
     * 
     * @return
     *     possible object is
     *     {@link ListaDeDadosDePagamentos }
     *     
     */
    public ListaDeDadosDePagamentos getReturn() {
        return _return;
    }

    /**
     * Sets the value of the return property.
     * 
     * @param value
     *     allowed object is
     *     {@link ListaDeDadosDePagamentos }
     *     
     */
    public void setReturn(ListaDeDadosDePagamentos value) {
        this._return = value;
    }

}
