
package br.gov.capes.scpb.webservice;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for cancelarBolsaDiscente complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="cancelarBolsaDiscente">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="arg0" type="{http://webservice.scpb.capes.gov.br/}paramCancelamentoBolsaDiscente" minOccurs="0"/>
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
@XmlType(name = "cancelarBolsaDiscente", propOrder = {
    "arg0"
})
public class CancelarBolsaDiscente {

    protected ParamCancelamentoBolsaDiscente arg0;

    /**
     * Gets the value of the arg0 property.
     * 
     * @return
     *     possible object is
     *     {@link ParamCancelamentoBolsaDiscente }
     *     
     */
    public ParamCancelamentoBolsaDiscente getArg0() {
        return arg0;
    }

    /**
     * Sets the value of the arg0 property.
     * 
     * @param value
     *     allowed object is
     *     {@link ParamCancelamentoBolsaDiscente }
     *     
     */
    public void setArg0(ParamCancelamentoBolsaDiscente value) {
        this.arg0 = value;
    }

}
