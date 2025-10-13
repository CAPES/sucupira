
package br.gov.capes.scpb.webservice;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for bolsaSacLegado complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="bolsaSacLegado">
 *   &lt;complexContent>
 *     &lt;extension base="{http://webservice.scpb.capes.gov.br/}bolsaSac">
 *       &lt;sequence>
 *         &lt;element name="codigoIESEstudo" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="processo" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="programaCapes" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/extension>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "bolsasSacLegado", propOrder = {
    "codigoIESEstudo",
    "processo",
    "programaCapes"
})
public class BolsaSacLegado
    extends BolsaSac
{

    protected String codigoIESEstudo;
    protected String processo;
    protected String programaCapes;

    /**
     * Gets the value of the codigoIESEstudo property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCodigoIESEstudo() {
        return codigoIESEstudo;
    }

    /**
     * Sets the value of the codigoIESEstudo property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCodigoIESEstudo(String value) {
        this.codigoIESEstudo = value;
    }

    /**
     * Gets the value of the processo property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getProcesso() {
        return processo;
    }

    /**
     * Sets the value of the processo property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setProcesso(String value) {
        this.processo = value;
    }

    /**
     * Gets the value of the programaCapes property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getProgramaCapes() {
        return programaCapes;
    }

    /**
     * Sets the value of the programaCapes property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setProgramaCapes(String value) {
        this.programaCapes = value;
    }

}
