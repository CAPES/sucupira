
package br.gov.capes.scpb.webservice;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlSchemaType;
import javax.xml.bind.annotation.XmlType;
import javax.xml.datatype.XMLGregorianCalendar;


/**
 * <p>Java class for pagamentoSac complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="pagamentoSac">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="codigoMoedaBancoCentral" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="codigoPPG" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="dadosBancarios" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="dataPagamento" type="{http://www.w3.org/2001/XMLSchema}dateTime" minOccurs="0"/>
 *         &lt;element name="dataReferencia" type="{http://www.w3.org/2001/XMLSchema}dateTime" minOccurs="0"/>
 *         &lt;element name="idBolsa" type="{http://www.w3.org/2001/XMLSchema}long" minOccurs="0"/>
 *         &lt;element name="idHistoricoPagamento" type="{http://www.w3.org/2001/XMLSchema}long" minOccurs="0"/>
 *         &lt;element name="idModalidadeBolsa" type="{http://www.w3.org/2001/XMLSchema}long" minOccurs="0"/>
 *         &lt;element name="idProgramaCapes" type="{http://www.w3.org/2001/XMLSchema}long" minOccurs="0"/>
 *         &lt;element name="modalidadeBolsa" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nomePPG" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="observacaoDeEstorno" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="siglaIESEstudo" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="siglaProgramaCapes" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="simboloMoeda" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="statusPagamento" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="tipoLancamento" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="tipoPagamento" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="tipoValor" type="{http://www.w3.org/2001/XMLSchema}float" minOccurs="0"/>
 *         &lt;element name="valor" type="{http://www.w3.org/2001/XMLSchema}float" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "pagamentoSac", propOrder = {
    "codigoMoedaBancoCentral",
    "codigoPPG",
    "dadosBancarios",
    "dataPagamento",
    "dataReferencia",
    "idBolsa",
    "idHistoricoPagamento",
    "idModalidadeBolsa",
    "idProgramaCapes",
    "modalidadeBolsa",
    "nomePPG",
    "observacaoDeEstorno",
    "siglaIESEstudo",
    "siglaProgramaCapes",
    "simboloMoeda",
    "statusPagamento",
    "tipoLancamento",
    "tipoPagamento",
    "tipoValor",
    "valor"
})
public class PagamentoSac {

    protected String codigoMoedaBancoCentral;
    protected String codigoPPG;
    protected String dadosBancarios;
    @XmlSchemaType(name = "dateTime")
    protected XMLGregorianCalendar dataPagamento;
    @XmlSchemaType(name = "dateTime")
    protected XMLGregorianCalendar dataReferencia;
    protected Long idBolsa;
    protected Long idHistoricoPagamento;
    protected Long idModalidadeBolsa;
    protected Long idProgramaCapes;
    protected String modalidadeBolsa;
    protected String nomePPG;
    protected String observacaoDeEstorno;
    protected String siglaIESEstudo;
    protected String siglaProgramaCapes;
    protected String simboloMoeda;
    protected String statusPagamento;
    protected String tipoLancamento;
    protected String tipoPagamento;
    protected Float tipoValor;
    protected Float valor;

    /**
     * Gets the value of the codigoMoedaBancoCentral property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCodigoMoedaBancoCentral() {
        return codigoMoedaBancoCentral;
    }

    /**
     * Sets the value of the codigoMoedaBancoCentral property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCodigoMoedaBancoCentral(String value) {
        this.codigoMoedaBancoCentral = value;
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
     * Gets the value of the dadosBancarios property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDadosBancarios() {
        return dadosBancarios;
    }

    /**
     * Sets the value of the dadosBancarios property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDadosBancarios(String value) {
        this.dadosBancarios = value;
    }

    /**
     * Gets the value of the dataPagamento property.
     * 
     * @return
     *     possible object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public XMLGregorianCalendar getDataPagamento() {
        return dataPagamento;
    }

    /**
     * Sets the value of the dataPagamento property.
     * 
     * @param value
     *     allowed object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public void setDataPagamento(XMLGregorianCalendar value) {
        this.dataPagamento = value;
    }

    /**
     * Gets the value of the dataReferencia property.
     * 
     * @return
     *     possible object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public XMLGregorianCalendar getDataReferencia() {
        return dataReferencia;
    }

    /**
     * Sets the value of the dataReferencia property.
     * 
     * @param value
     *     allowed object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public void setDataReferencia(XMLGregorianCalendar value) {
        this.dataReferencia = value;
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
     * Gets the value of the idHistoricoPagamento property.
     * 
     * @return
     *     possible object is
     *     {@link Long }
     *     
     */
    public Long getIdHistoricoPagamento() {
        return idHistoricoPagamento;
    }

    /**
     * Sets the value of the idHistoricoPagamento property.
     * 
     * @param value
     *     allowed object is
     *     {@link Long }
     *     
     */
    public void setIdHistoricoPagamento(Long value) {
        this.idHistoricoPagamento = value;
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
     * Gets the value of the observacaoDeEstorno property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getObservacaoDeEstorno() {
        return observacaoDeEstorno;
    }

    /**
     * Sets the value of the observacaoDeEstorno property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setObservacaoDeEstorno(String value) {
        this.observacaoDeEstorno = value;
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
     * Gets the value of the simboloMoeda property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getSimboloMoeda() {
        return simboloMoeda;
    }

    /**
     * Sets the value of the simboloMoeda property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setSimboloMoeda(String value) {
        this.simboloMoeda = value;
    }

    /**
     * Gets the value of the statusPagamento property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getStatusPagamento() {
        return statusPagamento;
    }

    /**
     * Sets the value of the statusPagamento property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setStatusPagamento(String value) {
        this.statusPagamento = value;
    }

    /**
     * Gets the value of the tipoLancamento property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getTipoLancamento() {
        return tipoLancamento;
    }

    /**
     * Sets the value of the tipoLancamento property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setTipoLancamento(String value) {
        this.tipoLancamento = value;
    }

    /**
     * Gets the value of the tipoPagamento property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getTipoPagamento() {
        return tipoPagamento;
    }

    /**
     * Sets the value of the tipoPagamento property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setTipoPagamento(String value) {
        this.tipoPagamento = value;
    }

    /**
     * Gets the value of the tipoValor property.
     * 
     * @return
     *     possible object is
     *     {@link Float }
     *     
     */
    public Float getTipoValor() {
        return tipoValor;
    }

    /**
     * Sets the value of the tipoValor property.
     * 
     * @param value
     *     allowed object is
     *     {@link Float }
     *     
     */
    public void setTipoValor(Float value) {
        this.tipoValor = value;
    }

    /**
     * Gets the value of the valor property.
     * 
     * @return
     *     possible object is
     *     {@link Float }
     *     
     */
    public Float getValor() {
        return valor;
    }

    /**
     * Sets the value of the valor property.
     * 
     * @param value
     *     allowed object is
     *     {@link Float }
     *     
     */
    public void setValor(Float value) {
        this.valor = value;
    }

}
