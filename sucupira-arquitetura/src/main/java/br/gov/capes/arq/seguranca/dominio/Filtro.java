
package br.gov.capes.arq.seguranca.dominio;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;



/**
 * <p>Java class for Filtro complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="Filtro">
 *   &lt;complexContent>
 *     &lt;extension base="{http://segurancasicapes.hom.capes.gov.br/seguranca}baseDTO">
 *       &lt;sequence>
 *         &lt;element name="estruturaFiltro" type="{http://dto.webservice.seguranca.capes.gov.br}EstruturaFiltro" minOccurs="0"/>
 *         &lt;element name="id" type="{http://www.w3.org/2001/XMLSchema}long" minOccurs="0"/>
 *         &lt;element name="valor" type="{http://www.w3.org/2001/XMLSchema}long" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/extension>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "Filtro", propOrder = {
    "estruturaFiltro",
    "id",
    "valor"
})
public class Filtro
    extends Base
{

	private EstruturaFiltro estruturaFiltro;
	private Long id;
	private Long valor;

    /**
     * Gets the value of the estruturaFiltro property.
     * 
     * @return
     *     possible object is
     *     {@link EstruturaFiltro }
     *     
     */
    public EstruturaFiltro getEstruturaFiltro() {
        return estruturaFiltro;
    }

    /**
     * Sets the value of the estruturaFiltro property.
     * 
     * @param value
     *     allowed object is
     *     {@link EstruturaFiltro }
     *     
     */
    public void setEstruturaFiltro(EstruturaFiltro value) {
        this.estruturaFiltro = value;
    }

    /**
     * Gets the value of the id property.
     * 
     * @return
     *     possible object is
     *     {@link Long }
     *     
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the value of the id property.
     * 
     * @param value
     *     allowed object is
     *     {@link Long }
     *     
     */
    public void setId(Long value) {
        this.id = value;
    }

    /**
     * Gets the value of the valor property.
     * 
     * @return
     *     possible object is
     *     {@link Long }
     *     
     */
    public Long getValor() {
        return valor;
    }

    /**
     * Sets the value of the valor property.
     * 
     * @param value
     *     allowed object is
     *     {@link Long }
     *     
     */
    public void setValor(Long value) {
        this.valor = value;
    }

}
