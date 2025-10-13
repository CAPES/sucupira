
package br.gov.capes.scpb.webservice;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for novaBolsaParalela complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="novaBolsaParalela">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="periodoDois" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="periodoTres" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="periodoUm" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="qtdCalculadaRecebidaPorParametro" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "novaBolsaParalela", propOrder = {
    "periodoDois",
    "periodoTres",
    "periodoUm",
    "qtdCalculadaRecebidaPorParametro"
})
public class NovaBolsaParalela {

    protected Integer periodoDois;
    protected Integer periodoTres;
    protected Integer periodoUm;
    protected Integer qtdCalculadaRecebidaPorParametro;

    /**
     * Gets the value of the periodoDois property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getPeriodoDois() {
        return periodoDois;
    }

    /**
     * Sets the value of the periodoDois property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setPeriodoDois(Integer value) {
        this.periodoDois = value;
    }

    /**
     * Gets the value of the periodoTres property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getPeriodoTres() {
        return periodoTres;
    }

    /**
     * Sets the value of the periodoTres property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setPeriodoTres(Integer value) {
        this.periodoTres = value;
    }

    /**
     * Gets the value of the periodoUm property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getPeriodoUm() {
        return periodoUm;
    }

    /**
     * Sets the value of the periodoUm property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setPeriodoUm(Integer value) {
        this.periodoUm = value;
    }

    /**
     * Gets the value of the qtdCalculadaRecebidaPorParametro property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getQtdCalculadaRecebidaPorParametro() {
        return qtdCalculadaRecebidaPorParametro;
    }

    /**
     * Sets the value of the qtdCalculadaRecebidaPorParametro property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setQtdCalculadaRecebidaPorParametro(Integer value) {
        this.qtdCalculadaRecebidaPorParametro = value;
    }

}
