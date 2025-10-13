
package br.gov.capes.scpb.webservice;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlSchemaType;
import javax.xml.bind.annotation.XmlSeeAlso;
import javax.xml.bind.annotation.XmlType;
import javax.xml.datatype.XMLGregorianCalendar;


/**
 * <p>Java class for abstractBolsaSac complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="abstractBolsaSac">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="dataSituacao" type="{http://www.w3.org/2001/XMLSchema}dateTime" minOccurs="0"/>
 *         &lt;element name="dataUltAlteracao" type="{http://www.w3.org/2001/XMLSchema}dateTime" minOccurs="0"/>
 *         &lt;element name="descricaoSituacao" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="fimBolsa" type="{http://www.w3.org/2001/XMLSchema}dateTime" minOccurs="0"/>
 *         &lt;element name="idAgenciaFomento" type="{http://www.w3.org/2001/XMLSchema}long" minOccurs="0"/>
 *         &lt;element name="idBolsa" type="{http://www.w3.org/2001/XMLSchema}long" minOccurs="0"/>
 *         &lt;element name="idDiscente" type="{http://www.w3.org/2001/XMLSchema}long" minOccurs="0"/>
 *         &lt;element name="idIESEstudo" type="{http://www.w3.org/2001/XMLSchema}long" minOccurs="0"/>
 *         &lt;element name="idModalidadeBolsa" type="{http://www.w3.org/2001/XMLSchema}long" minOccurs="0"/>
 *         &lt;element name="inicioBolsa" type="{http://www.w3.org/2001/XMLSchema}dateTime" minOccurs="0"/>
 *         &lt;element name="modalidadeBolsa" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nomeAgenciaFomento" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nomeIESEstudo" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="siglaIESEstudo" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="situacao" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="tempoUtilizadoMeses" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="usuarioUltAlteracao" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "abstractBolsaSac", propOrder = {
    "dataSituacao",

    "descricaoSituacao",
    "fimBolsa",
    "idAgenciaFomento",
    "idBolsa",
    "idDiscente",
    "idIESEstudo",
    "idModalidadeBolsa",
    "inicioBolsa",
    "modalidadeBolsa",
    "nomeAgenciaFomento",
    "nomeIESEstudo",
    "siglaIESEstudo",
    "situacao",
    "tempoUtilizadoMeses",
    "usuarioUltAlteracao"
})
@XmlSeeAlso({
    BolsaExteriorLegado.class,
    BolsaSac.class,
    BolsaDeclaratoria.class
})
public abstract class AbstractBolsaSac {

    @XmlSchemaType(name = "dateTime")
    protected XMLGregorianCalendar dataSituacao;

    protected String descricaoSituacao;
    @XmlSchemaType(name = "dateTime")
    protected XMLGregorianCalendar fimBolsa;
    protected Long idAgenciaFomento;
    protected Long idBolsa;
    protected Long idDiscente;
    protected Long idIESEstudo;
    protected Long idModalidadeBolsa;
    @XmlSchemaType(name = "dateTime")
    protected XMLGregorianCalendar inicioBolsa;
    protected String modalidadeBolsa;
    protected String nomeAgenciaFomento;
    protected String nomeIESEstudo;
    protected String siglaIESEstudo;
    protected String situacao;
    protected Integer tempoUtilizadoMeses;
    protected String usuarioUltAlteracao;

    /**
     * Gets the value of the dataSituacao property.
     * 
     * @return
     *     possible object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public XMLGregorianCalendar getDataSituacao() {
        return dataSituacao;
    }

    /**
     * Sets the value of the dataSituacao property.
     * 
     * @param value
     *     allowed object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public void setDataSituacao(XMLGregorianCalendar value) {
        this.dataSituacao = value;
    }



    /**
     * Gets the value of the descricaoSituacao property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDescricaoSituacao() {
        return descricaoSituacao;
    }

    /**
     * Sets the value of the descricaoSituacao property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDescricaoSituacao(String value) {
        this.descricaoSituacao = value;
    }

    /**
     * Gets the value of the fimBolsa property.
     * 
     * @return
     *     possible object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public XMLGregorianCalendar getFimBolsa() {
        return fimBolsa;
    }

    /**
     * Sets the value of the fimBolsa property.
     * 
     * @param value
     *     allowed object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public void setFimBolsa(XMLGregorianCalendar value) {
        this.fimBolsa = value;
    }

    /**
     * Gets the value of the idAgenciaFomento property.
     * 
     * @return
     *     possible object is
     *     {@link Long }
     *     
     */
    public Long getIdAgenciaFomento() {
        return idAgenciaFomento;
    }

    /**
     * Sets the value of the idAgenciaFomento property.
     * 
     * @param value
     *     allowed object is
     *     {@link Long }
     *     
     */
    public void setIdAgenciaFomento(Long value) {
        this.idAgenciaFomento = value;
    }

    /**
     * Gets the value of the idBolsa property.
     * 
     * @return
     *     possible object is
     *     {@link Long }
     *     
     */
    public Long getIdBolsa() {
        return idBolsa;
    }

    /**
     * Sets the value of the idBolsa property.
     * 
     * @param value
     *     allowed object is
     *     {@link Long }
     *     
     */
    public void setIdBolsa(Long value) {
        this.idBolsa = value;
    }

    /**
     * Gets the value of the idDiscente property.
     * 
     * @return
     *     possible object is
     *     {@link Long }
     *     
     */
    public Long getIdDiscente() {
        return idDiscente;
    }

    /**
     * Sets the value of the idDiscente property.
     * 
     * @param value
     *     allowed object is
     *     {@link Long }
     *     
     */
    public void setIdDiscente(Long value) {
        this.idDiscente = value;
    }

    /**
     * Gets the value of the idIESEstudo property.
     * 
     * @return
     *     possible object is
     *     {@link Long }
     *     
     */
    public Long getIdIESEstudo() {
        return idIESEstudo;
    }

    /**
     * Sets the value of the idIESEstudo property.
     * 
     * @param value
     *     allowed object is
     *     {@link Long }
     *     
     */
    public void setIdIESEstudo(Long value) {
        this.idIESEstudo = value;
    }

    /**
     * Gets the value of the idModalidadeBolsa property.
     * 
     * @return
     *     possible object is
     *     {@link Long }
     *     
     */
    public Long getIdModalidadeBolsa() {
        return idModalidadeBolsa;
    }

    /**
     * Sets the value of the idModalidadeBolsa property.
     * 
     * @param value
     *     allowed object is
     *     {@link Long }
     *     
     */
    public void setIdModalidadeBolsa(Long value) {
        this.idModalidadeBolsa = value;
    }

    /**
     * Gets the value of the inicioBolsa property.
     * 
     * @return
     *     possible object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public XMLGregorianCalendar getInicioBolsa() {
        return inicioBolsa;
    }

    /**
     * Sets the value of the inicioBolsa property.
     * 
     * @param value
     *     allowed object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public void setInicioBolsa(XMLGregorianCalendar value) {
        this.inicioBolsa = value;
    }

    /**
     * Gets the value of the modalidadeBolsa property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getModalidadeBolsa() {
        return modalidadeBolsa;
    }

    /**
     * Sets the value of the modalidadeBolsa property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setModalidadeBolsa(String value) {
        this.modalidadeBolsa = value;
    }

    /**
     * Gets the value of the nomeAgenciaFomento property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNomeAgenciaFomento() {
        return nomeAgenciaFomento;
    }

    /**
     * Sets the value of the nomeAgenciaFomento property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNomeAgenciaFomento(String value) {
        this.nomeAgenciaFomento = value;
    }

    /**
     * Gets the value of the nomeIESEstudo property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNomeIESEstudo() {
        return nomeIESEstudo;
    }

    /**
     * Sets the value of the nomeIESEstudo property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNomeIESEstudo(String value) {
        this.nomeIESEstudo = value;
    }

    /**
     * Gets the value of the siglaIESEstudo property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getSiglaIESEstudo() {
        return siglaIESEstudo;
    }

    /**
     * Sets the value of the siglaIESEstudo property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setSiglaIESEstudo(String value) {
        this.siglaIESEstudo = value;
    }

    /**
     * Gets the value of the situacao property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getSituacao() {
        return situacao;
    }

    /**
     * Sets the value of the situacao property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setSituacao(String value) {
        this.situacao = value;
    }

    /**
     * Gets the value of the tempoUtilizadoMeses property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getTempoUtilizadoMeses() {
        return tempoUtilizadoMeses;
    }

    /**
     * Sets the value of the tempoUtilizadoMeses property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setTempoUtilizadoMeses(Integer value) {
        this.tempoUtilizadoMeses = value;
    }

    /**
     * Gets the value of the usuarioUltAlteracao property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getUsuarioUltAlteracao() {
        return usuarioUltAlteracao;
    }

    /**
     * Sets the value of the usuarioUltAlteracao property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setUsuarioUltAlteracao(String value) {
        this.usuarioUltAlteracao = value;
    }

}
