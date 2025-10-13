
package br.gov.capes.scpb.webservice;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for bolsaSacProjeto complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="bolsaSacProjeto">
 *   &lt;complexContent>
 *     &lt;extension base="{http://webservice.scpb.capes.gov.br/}bolsaSac">
 *       &lt;sequence>
 *         &lt;element name="codigoProjeto" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="projeto" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/extension>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "bolsaSacProjeto", propOrder = {
    "codigoProjeto",
    "projeto"
})
public class BolsaSacProjeto
    extends BolsaSac
{

    protected String codigoProjeto;
    protected String projeto;

    /**
     * Gets the value of the codigoProjeto property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCodigoProjeto() {
        return codigoProjeto;
    }

    /**
     * Sets the value of the codigoProjeto property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCodigoProjeto(String value) {
        this.codigoProjeto = value;
    }

    /**
     * Gets the value of the projeto property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getProjeto() {
        return projeto;
    }

    /**
     * Sets the value of the projeto property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setProjeto(String value) {
        this.projeto = value;
    }

}
