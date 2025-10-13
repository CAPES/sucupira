
package br.gov.capes.sucupira.webservice.lattes.curriculo;

import java.util.ArrayList;
import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Classe Java de parametroDTOImpl complex type.
 * 
 * <p>O seguinte fragmento do esquema especifica o conteúdo esperado contido dentro desta classe.
 * 
 * <pre>
 * &lt;complexType name="parametroDTOImpl">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="anoInicio" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="anoTermino" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="idCNPq" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="listaIdModuloItem" type="{http://www.w3.org/2001/XMLSchema}string" maxOccurs="unbounded" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "parametroDTOImpl", propOrder = {
    "anoInicio",
    "anoTermino",
    "idCNPq",
    "listaIdModuloItem"
})
public class ParametroDTOImpl {

    protected String anoInicio;
    protected String anoTermino;
    protected String idCNPq;
    @XmlElement(nillable = true)
    protected List<String> listaIdModuloItem;

    /**
     * Obtém o valor da propriedade anoInicio.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getAnoInicio() {
        return anoInicio;
    }

    /**
     * Define o valor da propriedade anoInicio.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setAnoInicio(String value) {
        this.anoInicio = value;
    }

    /**
     * Obtém o valor da propriedade anoTermino.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getAnoTermino() {
        return anoTermino;
    }

    /**
     * Define o valor da propriedade anoTermino.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setAnoTermino(String value) {
        this.anoTermino = value;
    }

    /**
     * Obtém o valor da propriedade idCNPq.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getIdCNPq() {
        return idCNPq;
    }

    /**
     * Define o valor da propriedade idCNPq.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setIdCNPq(String value) {
        this.idCNPq = value;
    }

    /**
     * Gets the value of the listaIdModuloItem property.
     * 
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the listaIdModuloItem property.
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getListaIdModuloItem().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link String }
     * 
     * 
     */
    public List<String> getListaIdModuloItem() {
        if (listaIdModuloItem == null) {
            listaIdModuloItem = new ArrayList<String>();
        }
        return this.listaIdModuloItem;
    }

}
