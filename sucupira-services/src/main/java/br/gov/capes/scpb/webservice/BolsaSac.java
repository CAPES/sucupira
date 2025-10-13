
package br.gov.capes.scpb.webservice;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlSeeAlso;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for bolsaSac complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="bolsaSac">
 *   &lt;complexContent>
 *     &lt;extension base="{http://webservice.scpb.capes.gov.br/}abstractBolsaSac">
 *       &lt;sequence>
 *         &lt;element name="agenciaDV" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="codigoPPG" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="codigodAgencia" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="contaCorrenteDV" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="edital" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="idProgramaCapes" type="{http://www.w3.org/2001/XMLSchema}long" minOccurs="0"/>
 *         &lt;element name="nomeBanco" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nomePPG" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nomeProgramaCapes" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nroContaCorrente" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="siglaProgramaCapes" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="tipoBeneficio" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/extension>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "bolsaSac", propOrder = {
    "agenciaDV",
    "codigoPPG",
    "codigodAgencia",
    "contaCorrenteDV",
    "edital",
    "idProgramaCapes",
    "nomeBanco",
    "nomePPG",
    "nomeProgramaCapes",
    "nroContaCorrente",
    "siglaProgramaCapes",
    "tipoBeneficio",
    "tipoDocumentoAgenciaFomento",
    "documentoAgenciaFomento"
})
@XmlSeeAlso({
    BolsaSacLegado.class,
    BolsaSacProjeto.class
})
public class BolsaSac
    extends AbstractBolsaSac
{

    protected String agenciaDV;
    protected String codigoPPG;
    protected String codigodAgencia;
    protected String contaCorrenteDV;
    protected String edital;
    protected Long idProgramaCapes;
    protected String nomeBanco;
    protected String nomePPG;
    protected String nomeProgramaCapes;
    protected String nroContaCorrente;
    protected String siglaProgramaCapes;
    protected String tipoBeneficio;

    protected String tipoDocumentoAgenciaFomento;
    protected String documentoAgenciaFomento;




    /**
     * Gets the value of the agenciaDV property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getAgenciaDV() {
        return agenciaDV;
    }

    /**
     * Sets the value of the agenciaDV property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setAgenciaDV(String value) {
        this.agenciaDV = value;
    }

    /**
     * Gets the value of the codigoPPG property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCodigoPPG() {
        return codigoPPG;
    }

    /**
     * Sets the value of the codigoPPG property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCodigoPPG(String value) {
        this.codigoPPG = value;
    }

    /**
     * Gets the value of the codigodAgencia property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCodigodAgencia() {
        return codigodAgencia;
    }

    /**
     * Sets the value of the codigodAgencia property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCodigodAgencia(String value) {
        this.codigodAgencia = value;
    }

    /**
     * Gets the value of the contaCorrenteDV property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getContaCorrenteDV() {
        return contaCorrenteDV;
    }

    /**
     * Sets the value of the contaCorrenteDV property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setContaCorrenteDV(String value) {
        this.contaCorrenteDV = value;
    }

    /**
     * Gets the value of the edital property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getEdital() {
        return edital;
    }

    /**
     * Sets the value of the edital property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setEdital(String value) {
        this.edital = value;
    }

    /**
     * Gets the value of the idProgramaCapes property.
     * 
     * @return
     *     possible object is
     *     {@link Long }
     *     
     */
    public Long getIdProgramaCapes() {
        return idProgramaCapes;
    }

    /**
     * Sets the value of the idProgramaCapes property.
     * 
     * @param value
     *     allowed object is
     *     {@link Long }
     *     
     */
    public void setIdProgramaCapes(Long value) {
        this.idProgramaCapes = value;
    }

    /**
     * Gets the value of the nomeBanco property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNomeBanco() {
        return nomeBanco;
    }

    /**
     * Sets the value of the nomeBanco property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNomeBanco(String value) {
        this.nomeBanco = value;
    }

    /**
     * Gets the value of the nomePPG property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNomePPG() {
        return nomePPG;
    }

    /**
     * Sets the value of the nomePPG property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNomePPG(String value) {
        this.nomePPG = value;
    }

    /**
     * Gets the value of the nomeProgramaCapes property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNomeProgramaCapes() {
        return nomeProgramaCapes;
    }

    /**
     * Sets the value of the nomeProgramaCapes property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNomeProgramaCapes(String value) {
        this.nomeProgramaCapes = value;
    }

    /**
     * Gets the value of the nroContaCorrente property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNroContaCorrente() {
        return nroContaCorrente;
    }

    /**
     * Sets the value of the nroContaCorrente property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNroContaCorrente(String value) {
        this.nroContaCorrente = value;
    }

    /**
     * Gets the value of the siglaProgramaCapes property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getSiglaProgramaCapes() {
        return siglaProgramaCapes;
    }

    /**
     * Sets the value of the siglaProgramaCapes property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setSiglaProgramaCapes(String value) {
        this.siglaProgramaCapes = value;
    }

    /**
     * Gets the value of the tipoBeneficio property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getTipoBeneficio() {
        return tipoBeneficio;
    }

    /**
     * Sets the value of the tipoBeneficio property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setTipoBeneficio(String value) {
        this.tipoBeneficio = value;
    }

    public String getTipoDocumentoAgenciaFomento() {
        return tipoDocumentoAgenciaFomento;
    }

    public void setTipoDocumentoAgenciaFomento(String tipoDocumentoAgenciaFomento) {
        this.tipoDocumentoAgenciaFomento = tipoDocumentoAgenciaFomento;
    }

    public String getDocumentoAgenciaFomento() {
        return documentoAgenciaFomento;
    }

    public void setDocumentoAgenciaFomento(String documentoAgenciaFomento) {
        this.documentoAgenciaFomento = documentoAgenciaFomento;
    }
}
