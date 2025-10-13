
package br.gov.capes.scpb.webservice;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlSchemaType;
import javax.xml.bind.annotation.XmlType;
import javax.xml.datatype.XMLGregorianCalendar;


/**
 * <p>Java class for pagamentoSgb complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="pagamentoSgb">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="coVinculacao" type="{http://www.w3.org/2001/XMLSchema}long" minOccurs="0"/>
 *         &lt;element name="codigoAutorizacaoPagamento" type="{http://www.w3.org/2001/XMLSchema}long" minOccurs="0"/>
 *         &lt;element name="dadosBancarios" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="dataPagamento" type="{http://www.w3.org/2001/XMLSchema}dateTime" minOccurs="0"/>
 *         &lt;element name="dataReferencia" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="idProgramaCapes" type="{http://www.w3.org/2001/XMLSchema}long" minOccurs="0"/>
 *         &lt;element name="iesEstudo" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="modalidade" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nomeCurso" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="programaCapes" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="situacao" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="statusPagamento" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="tipoCurso" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="tipoOrigem" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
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
@XmlType(name = "pagamentoSgb", propOrder = {
    "coVinculacao",
    "codigoAutorizacaoPagamento",
    "dadosBancarios",
    "dataPagamento",
    "dataReferencia",
    "idProgramaCapes",
    "iesEstudo",
    "modalidade",
    "nomeCurso",
    "programaCapes",
    "situacao",
    "statusPagamento",
    "tipoCurso",
    "tipoOrigem",
    "valor"
})
public class PagamentoSgb {

    protected Long coVinculacao;
    protected Long codigoAutorizacaoPagamento;
    protected String dadosBancarios;
    @XmlSchemaType(name = "dateTime")
    protected XMLGregorianCalendar dataPagamento;
    protected String dataReferencia;
    protected Long idProgramaCapes;
    protected String iesEstudo;
    protected String modalidade;
    protected String nomeCurso;
    protected String programaCapes;
    protected String situacao;
    protected String statusPagamento;
    protected String tipoCurso;
    protected String tipoOrigem;
    protected Float valor;

    /**
     * Gets the value of the coVinculacao property.
     * 
     * @return
     *     possible object is
     *     {@link Long }
     *     
     */
    public Long getCoVinculacao() {
        return coVinculacao;
    }

    /**
     * Sets the value of the coVinculacao property.
     * 
     * @param value
     *     allowed object is
     *     {@link Long }
     *     
     */
    public void setCoVinculacao(Long value) {
        this.coVinculacao = value;
    }

    /**
     * Gets the value of the codigoAutorizacaoPagamento property.
     * 
     * @return
     *     possible object is
     *     {@link Long }
     *     
     */
    public Long getCodigoAutorizacaoPagamento() {
        return codigoAutorizacaoPagamento;
    }

    /**
     * Sets the value of the codigoAutorizacaoPagamento property.
     * 
     * @param value
     *     allowed object is
     *     {@link Long }
     *     
     */
    public void setCodigoAutorizacaoPagamento(Long value) {
        this.codigoAutorizacaoPagamento = value;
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
     *     {@link String }
     *     
     */
    public String getDataReferencia() {
        return dataReferencia;
    }

    /**
     * Sets the value of the dataReferencia property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDataReferencia(String value) {
        this.dataReferencia = value;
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
     * Gets the value of the iesEstudo property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getIesEstudo() {
        return iesEstudo;
    }

    /**
     * Sets the value of the iesEstudo property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setIesEstudo(String value) {
        this.iesEstudo = value;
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
     * Gets the value of the tipoOrigem property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getTipoOrigem() {
        return tipoOrigem;
    }

    /**
     * Sets the value of the tipoOrigem property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setTipoOrigem(String value) {
        this.tipoOrigem = value;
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
