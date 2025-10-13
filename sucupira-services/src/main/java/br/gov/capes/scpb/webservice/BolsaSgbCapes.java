
package br.gov.capes.scpb.webservice;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlSchemaType;
import javax.xml.bind.annotation.XmlSeeAlso;
import javax.xml.bind.annotation.XmlType;
import javax.xml.datatype.XMLGregorianCalendar;


/**
 * <p>Java class for bolsaSgbCapes complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="bolsaSgbCapes">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="dataFimVigencia" type="{http://www.w3.org/2001/XMLSchema}dateTime" minOccurs="0"/>
 *         &lt;element name="dataInicioVigencia" type="{http://www.w3.org/2001/XMLSchema}dateTime" minOccurs="0"/>
 *         &lt;element name="descricaoSituacao" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="dvAgencia" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="dvContaCorrente" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="idProgramaCapes" type="{http://www.w3.org/2001/XMLSchema}long" minOccurs="0"/>
 *         &lt;element name="modalidade" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nomeBanco" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nomeCurso" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nomeIESEstudo" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nomeProgramaCapes" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nroAgencia" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nroContaCorrente" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="programaCapes" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="siglaIESEstudo" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="situacao" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="tipoBeneficio" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="tipoCurso" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="vinculacaoBolsista" type="{http://www.w3.org/2001/XMLSchema}long" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "bolsasSgbCapes", propOrder = {
    "dataFimVigencia",
    "dataInicioVigencia",
    "descricaoSituacao",
    "dvAgencia",
    "dvContaCorrente",
    "idProgramaCapes",
    "modalidade",
    "nomeBanco",
    "nomeCurso",
    "nomeIESEstudo",
    "nomeProgramaCapes",
    "nroAgencia",
    "nroContaCorrente",
    "programaCapes",
    "siglaIESEstudo",
    "situacao",
    "tipoBeneficio",
    "tipoCurso",
    "vinculacaoBolsista",

    "idAgenciaFomento",
    "nomeAgenciaFomento",
    "tipoDocumentoAgenciaFomento",
    "documentoAgenciaFomento"
})
@XmlSeeAlso({
    BolsaSgbFnde.class
})
public class BolsaSgbCapes {

    @XmlSchemaType(name = "dateTime")
    protected XMLGregorianCalendar dataFimVigencia;
    @XmlSchemaType(name = "dateTime")
    protected XMLGregorianCalendar dataInicioVigencia;
    protected String descricaoSituacao;
    protected String dvAgencia;
    protected String dvContaCorrente;
    protected Long idProgramaCapes;
    protected String modalidade;
    protected String nomeBanco;
    protected String nomeCurso;
    protected String nomeIESEstudo;
    protected String nomeProgramaCapes;
    protected String nroAgencia;
    protected String nroContaCorrente;
    protected String programaCapes;
    protected String siglaIESEstudo;
    protected String situacao;
    protected String tipoBeneficio;
    protected String tipoCurso;
    protected Long vinculacaoBolsista;

    protected Long idAgenciaFomento;
    protected String nomeAgenciaFomento;
    protected String tipoDocumentoAgenciaFomento;
    protected String documentoAgenciaFomento;

    /**
     * Gets the value of the dataFimVigencia property.
     * 
     * @return
     *     possible object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public XMLGregorianCalendar getDataFimVigencia() {
        return dataFimVigencia;
    }

    /**
     * Sets the value of the dataFimVigencia property.
     * 
     * @param value
     *     allowed object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public void setDataFimVigencia(XMLGregorianCalendar value) {
        this.dataFimVigencia = value;
    }

    /**
     * Gets the value of the dataInicioVigencia property.
     * 
     * @return
     *     possible object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public XMLGregorianCalendar getDataInicioVigencia() {
        return dataInicioVigencia;
    }

    /**
     * Sets the value of the dataInicioVigencia property.
     * 
     * @param value
     *     allowed object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public void setDataInicioVigencia(XMLGregorianCalendar value) {
        this.dataInicioVigencia = value;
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
     * Gets the value of the dvAgencia property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDvAgencia() {
        return dvAgencia;
    }

    /**
     * Sets the value of the dvAgencia property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDvAgencia(String value) {
        this.dvAgencia = value;
    }

    /**
     * Gets the value of the dvContaCorrente property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDvContaCorrente() {
        return dvContaCorrente;
    }

    /**
     * Sets the value of the dvContaCorrente property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDvContaCorrente(String value) {
        this.dvContaCorrente = value;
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
     * Gets the value of the nomeCurso property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNomeCurso() {
        return nomeCurso;
    }

    /**
     * Sets the value of the nomeCurso property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNomeCurso(String value) {
        this.nomeCurso = value;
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
     * Gets the value of the nroAgencia property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNroAgencia() {
        return nroAgencia;
    }

    /**
     * Sets the value of the nroAgencia property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNroAgencia(String value) {
        this.nroAgencia = value;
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

    /**
     * Gets the value of the tipoCurso property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getTipoCurso() {
        return tipoCurso;
    }

    /**
     * Sets the value of the tipoCurso property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setTipoCurso(String value) {
        this.tipoCurso = value;
    }

    /**
     * Gets the value of the vinculacaoBolsista property.
     * 
     * @return
     *     possible object is
     *     {@link Long }
     *     
     */
    public Long getVinculacaoBolsista() {
        return vinculacaoBolsista;
    }

    /**
     * Sets the value of the vinculacaoBolsista property.
     * 
     * @param value
     *     allowed object is
     *     {@link Long }
     *     
     */
    public void setVinculacaoBolsista(Long value) {
        this.vinculacaoBolsista = value;
    }

    public Long getIdAgenciaFomento() {
        return idAgenciaFomento;
    }

    public void setIdAgenciaFomento(Long idAgenciaFomento) {
        this.idAgenciaFomento = idAgenciaFomento;
    }

    public String getNomeAgenciaFomento() {
        return nomeAgenciaFomento;
    }

    public void setNomeAgenciaFomento(String nomeAgenciaFomento) {
        this.nomeAgenciaFomento = nomeAgenciaFomento;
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
