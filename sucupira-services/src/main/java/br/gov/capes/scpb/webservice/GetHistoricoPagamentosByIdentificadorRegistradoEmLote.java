
package br.gov.capes.scpb.webservice;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for getHistoricoPagamentosByIdentificadorRegistradoEmLote complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="getHistoricoPagamentosByIdentificadorRegistradoEmLote">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="paramBuscador" type="{http://webservice.scpb.capes.gov.br/}paramBuscador"/>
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
@XmlType(name = "getHistoricoPagamentosByIdentificadorRegistradoEmLote", propOrder = {
    "paramBuscador"
})
public class GetHistoricoPagamentosByIdentificadorRegistradoEmLote {

    @XmlElement(required = true)
    protected ParamBuscador paramBuscador;

    /**
     * Gets the value of the paramBuscador property.
     * 
     * @return
     *     possible object is
     *     {@link ParamBuscador }
     *     
     */
    public ParamBuscador getParamBuscador() {
        return paramBuscador;
    }

    /**
     * Sets the value of the paramBuscador property.
     * 
     * @param value
     *     allowed object is
     *     {@link ParamBuscador }
     *     
     */
    public void setParamBuscador(ParamBuscador value) {
        this.paramBuscador = value;
    }

}
