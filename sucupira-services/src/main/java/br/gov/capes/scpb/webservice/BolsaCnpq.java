
package br.gov.capes.scpb.webservice;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for bolsaCnpq complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="bolsaCnpq">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="anoMesReferencia" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="fimBolsa" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="identificador" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="inicioBolsa" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="modalidade" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="tipoBolsa" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "bolsaCnpq", propOrder = {
    "anoMesReferencia",
    "fimBolsa",
    "identificador",
    "inicioBolsa",
    "modalidade",
    "tipoBolsa"
})
public class BolsaCnpq {

    protected String anoMesReferencia;
    protected String fimBolsa;
    protected Integer identificador;
    protected String inicioBolsa;
    protected String modalidade;
    protected String tipoBolsa;

    /**
     * Gets the value of the anoMesReferencia property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getAnoMesReferencia() {
        return anoMesReferencia;
    }

    /**
     * Sets the value of the anoMesReferencia property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setAnoMesReferencia(String value) {
        this.anoMesReferencia = value;
    }

    /**
     * Gets the value of the fimBolsa property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getFimBolsa() {
        return fimBolsa;
    }

    /**
     * Sets the value of the fimBolsa property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setFimBolsa(String value) {
        this.fimBolsa = value;
    }

    /**
     * Gets the value of the identificador property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getIdentificador() {
        return identificador;
    }

    /**
     * Sets the value of the identificador property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setIdentificador(Integer value) {
        this.identificador = value;
    }

    /**
     * Gets the value of the inicioBolsa property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getInicioBolsa() {
        return inicioBolsa;
    }

    /**
     * Sets the value of the inicioBolsa property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setInicioBolsa(String value) {
        this.inicioBolsa = value;
    }

    /**
     * Gets the value of the modalidade property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getModalidade() {
        return modalidade;
    }

    /**
     * Sets the value of the modalidade property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setModalidade(String value) {
        this.modalidade = value;
    }

    /**
     * Gets the value of the tipoBolsa property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getTipoBolsa() {
        return tipoBolsa;
    }

    /**
     * Sets the value of the tipoBolsa property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setTipoBolsa(String value) {
        this.tipoBolsa = value;
    }

}
