
package br.gov.capes.scpb.webservice;

import java.util.ArrayList;
import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for bolsasAtivasCAPES complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="bolsasAtivasCAPES">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="bolsasAtivasCnpq" type="{http://webservice.scpb.capes.gov.br/}periodoBolsaDTO" maxOccurs="unbounded" minOccurs="0"/>
 *         &lt;element name="bolsasAtivasSacPais" type="{http://webservice.scpb.capes.gov.br/}periodoBolsaDTO" maxOccurs="unbounded" minOccurs="0"/>
 *         &lt;element name="bolsasAtivasExteriorLegado" type="{http://webservice.scpb.capes.gov.br/}periodoBolsaDTO" maxOccurs="unbounded" minOccurs="0"/>
 *         &lt;element name="bolsasAtivasSgb" type="{http://webservice.scpb.capes.gov.br/}periodoBolsaDTO" maxOccurs="unbounded" minOccurs="0"/>
 *         &lt;element name="bolsasAtivasScba" type="{http://webservice.scpb.capes.gov.br/}periodoBolsaDTO" maxOccurs="unbounded" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "bolsasAtivasCAPES", propOrder = {
    "bolsasAtivasCnpq",
    "bolsasAtivasSacPais",
    "bolsasAtivasExteriorLegado",
    "bolsasAtivasSgb",
    "bolsasAtivasScba"
})
public class BolsasAtivasCAPES {

    @XmlElement(nillable = true)
    protected List<PeriodoBolsaDTO> bolsasAtivasCnpq;
    @XmlElement(nillable = true)
    protected List<PeriodoBolsaDTO> bolsasAtivasSacPais;
    @XmlElement(nillable = true)
    protected List<PeriodoBolsaDTO> bolsasAtivasExteriorLegado;
    @XmlElement(nillable = true)
    protected List<PeriodoBolsaDTO> bolsasAtivasSgb;
    @XmlElement(nillable = true)
    protected List<PeriodoBolsaDTO> bolsasAtivasScba;

    /**
     * Gets the value of the bolsasAtivasCnpq property.
     * 
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the bolsasAtivasCnpq property.
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getBolsasAtivasCnpq().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link PeriodoBolsaDTO }
     * 
     * 
     */
    public List<PeriodoBolsaDTO> getBolsasAtivasCnpq() {
        if (bolsasAtivasCnpq == null) {
            bolsasAtivasCnpq = new ArrayList<PeriodoBolsaDTO>();
        }
        return this.bolsasAtivasCnpq;
    }

    /**
     * Gets the value of the bolsasAtivasSacPais property.
     * 
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the bolsasAtivasSacPais property.
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getBolsasAtivasSacPais().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link PeriodoBolsaDTO }
     * 
     * 
     */
    public List<PeriodoBolsaDTO> getBolsasAtivasSacPais() {
        if (bolsasAtivasSacPais == null) {
            bolsasAtivasSacPais = new ArrayList<PeriodoBolsaDTO>();
        }
        return this.bolsasAtivasSacPais;
    }

    /**
     * Gets the value of the bolsasAtivasExteriorLegado property.
     * 
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the bolsasAtivasExteriorLegado property.
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getBolsasAtivasExteriorLegado().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link PeriodoBolsaDTO }
     * 
     * 
     */
    public List<PeriodoBolsaDTO> getBolsasAtivasExteriorLegado() {
        if (bolsasAtivasExteriorLegado == null) {
            bolsasAtivasExteriorLegado = new ArrayList<PeriodoBolsaDTO>();
        }
        return this.bolsasAtivasExteriorLegado;
    }

    /**
     * Gets the value of the bolsasAtivasSgb property.
     * 
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the bolsasAtivasSgb property.
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getBolsasAtivasSgb().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link PeriodoBolsaDTO }
     * 
     * 
     */
    public List<PeriodoBolsaDTO> getBolsasAtivasSgb() {
        if (bolsasAtivasSgb == null) {
            bolsasAtivasSgb = new ArrayList<PeriodoBolsaDTO>();
        }
        return this.bolsasAtivasSgb;
    }

    /**
     * Gets the value of the bolsasAtivasScba property.
     * 
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the bolsasAtivasScba property.
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getBolsasAtivasScba().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link PeriodoBolsaDTO }
     * 
     * 
     */
    public List<PeriodoBolsaDTO> getBolsasAtivasScba() {
        if (bolsasAtivasScba == null) {
            bolsasAtivasScba = new ArrayList<PeriodoBolsaDTO>();
        }
        return this.bolsasAtivasScba;
    }

}
