
package br.gov.capes.scpb.webservice;

import java.math.BigDecimal;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlSchemaType;
import javax.xml.bind.annotation.XmlType;
import javax.xml.datatype.XMLGregorianCalendar;


/**
 * <p>Java class for pagamentoEfetuado complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="pagamentoEfetuado">
 *   &lt;complexContent>
 *     &lt;extension base="{http://soap.servico.financeiro.capes.gov.br/}baseEntity">
 *       &lt;sequence>
 *         &lt;element name="anoPagamentoReferencia" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="dataCriacao" type="{http://www.w3.org/2001/XMLSchema}dateTime" minOccurs="0"/>
 *         &lt;element name="idCredorSistemaSolicitante" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="identificadorCredor" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="mesPagamentoReferencia" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="modalidadeBolsa" type="{http://soap.servico.financeiro.capes.gov.br/}modalidadeBolsa" minOccurs="0"/>
 *         &lt;element name="modalidadePagamento" type="{http://soap.servico.financeiro.capes.gov.br/}modalidadePagamento" minOccurs="0"/>
 *         &lt;element name="moeda" type="{http://soap.servico.financeiro.capes.gov.br/}moeda" minOccurs="0"/>
 *         &lt;element name="naturezaDespesa" type="{http://soap.servico.financeiro.capes.gov.br/}naturezaDespesa" minOccurs="0"/>
 *         &lt;element name="numeroLote" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="numeroParcela" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="numeroProcesso" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="numeroSLRFormatado" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="programaCapes" type="{http://soap.servico.financeiro.capes.gov.br/}programaCapes" minOccurs="0"/>
 *         &lt;element name="siglaSistema" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="tipoDespesa" type="{http://soap.servico.financeiro.capes.gov.br/}tipoDespesa" minOccurs="0"/>
 *         &lt;element name="tipoPagamentoEfetuado" type="{http://soap.servico.financeiro.capes.gov.br/}tipoPagamentoEfetuado" minOccurs="0"/>
 *         &lt;element name="valorPagamento" type="{http://www.w3.org/2001/XMLSchema}decimal" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/extension>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "pagamentoEfetuado", namespace = "http://soap.servico.financeiro.capes.gov.br/", propOrder = {
    "anoPagamentoReferencia",
    "dataCriacao",
    "idCredorSistemaSolicitante",
    "identificadorCredor",
    "mesPagamentoReferencia",
    "modalidadeBolsa",
    "modalidadePagamento",
    "moeda",
    "naturezaDespesa",
    "numeroLote",
    "numeroParcela",
    "numeroProcesso",
    "numeroSLRFormatado",
    "programaCapes",
    "siglaSistema",
    "tipoDespesa",
    "tipoPagamentoEfetuado",
    "valorPagamento"
})
public class PagamentoEfetuado
    extends BaseEntity
{

    protected Integer anoPagamentoReferencia;
    @XmlSchemaType(name = "dateTime")
    protected XMLGregorianCalendar dataCriacao;
    protected String idCredorSistemaSolicitante;
    protected String identificadorCredor;
    protected Integer mesPagamentoReferencia;
    protected ModalidadeBolsa modalidadeBolsa;
    protected ModalidadePagamento modalidadePagamento;
    protected Moeda moeda;
    protected NaturezaDespesa naturezaDespesa;
    protected String numeroLote;
    protected Integer numeroParcela;
    protected String numeroProcesso;
    protected String numeroSLRFormatado;
    protected ProgramaCapes programaCapes;
    protected String siglaSistema;
    protected TipoDespesa tipoDespesa;
    protected TipoPagamentoEfetuado tipoPagamentoEfetuado;
    protected BigDecimal valorPagamento;

    /**
     * Gets the value of the anoPagamentoReferencia property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getAnoPagamentoReferencia() {
        return anoPagamentoReferencia;
    }

    /**
     * Sets the value of the anoPagamentoReferencia property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setAnoPagamentoReferencia(Integer value) {
        this.anoPagamentoReferencia = value;
    }

    /**
     * Gets the value of the dataCriacao property.
     * 
     * @return
     *     possible object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public XMLGregorianCalendar getDataCriacao() {
        return dataCriacao;
    }

    /**
     * Sets the value of the dataCriacao property.
     * 
     * @param value
     *     allowed object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public void setDataCriacao(XMLGregorianCalendar value) {
        this.dataCriacao = value;
    }

    /**
     * Gets the value of the idCredorSistemaSolicitante property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getIdCredorSistemaSolicitante() {
        return idCredorSistemaSolicitante;
    }

    /**
     * Sets the value of the idCredorSistemaSolicitante property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setIdCredorSistemaSolicitante(String value) {
        this.idCredorSistemaSolicitante = value;
    }

    /**
     * Gets the value of the identificadorCredor property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getIdentificadorCredor() {
        return identificadorCredor;
    }

    /**
     * Sets the value of the identificadorCredor property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setIdentificadorCredor(String value) {
        this.identificadorCredor = value;
    }

    /**
     * Gets the value of the mesPagamentoReferencia property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getMesPagamentoReferencia() {
        return mesPagamentoReferencia;
    }

    /**
     * Sets the value of the mesPagamentoReferencia property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setMesPagamentoReferencia(Integer value) {
        this.mesPagamentoReferencia = value;
    }

    /**
     * Gets the value of the modalidadeBolsa property.
     * 
     * @return
     *     possible object is
     *     {@link ModalidadeBolsa }
     *     
     */
    public ModalidadeBolsa getModalidadeBolsa() {
        return modalidadeBolsa;
    }

    /**
     * Sets the value of the modalidadeBolsa property.
     * 
     * @param value
     *     allowed object is
     *     {@link ModalidadeBolsa }
     *     
     */
    public void setModalidadeBolsa(ModalidadeBolsa value) {
        this.modalidadeBolsa = value;
    }

    /**
     * Gets the value of the modalidadePagamento property.
     * 
     * @return
     *     possible object is
     *     {@link ModalidadePagamento }
     *     
     */
    public ModalidadePagamento getModalidadePagamento() {
        return modalidadePagamento;
    }

    /**
     * Sets the value of the modalidadePagamento property.
     * 
     * @param value
     *     allowed object is
     *     {@link ModalidadePagamento }
     *     
     */
    public void setModalidadePagamento(ModalidadePagamento value) {
        this.modalidadePagamento = value;
    }

    /**
     * Gets the value of the moeda property.
     * 
     * @return
     *     possible object is
     *     {@link Moeda }
     *     
     */
    public Moeda getMoeda() {
        return moeda;
    }

    /**
     * Sets the value of the moeda property.
     * 
     * @param value
     *     allowed object is
     *     {@link Moeda }
     *     
     */
    public void setMoeda(Moeda value) {
        this.moeda = value;
    }

    /**
     * Gets the value of the naturezaDespesa property.
     * 
     * @return
     *     possible object is
     *     {@link NaturezaDespesa }
     *     
     */
    public NaturezaDespesa getNaturezaDespesa() {
        return naturezaDespesa;
    }

    /**
     * Sets the value of the naturezaDespesa property.
     * 
     * @param value
     *     allowed object is
     *     {@link NaturezaDespesa }
     *     
     */
    public void setNaturezaDespesa(NaturezaDespesa value) {
        this.naturezaDespesa = value;
    }

    /**
     * Gets the value of the numeroLote property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNumeroLote() {
        return numeroLote;
    }

    /**
     * Sets the value of the numeroLote property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNumeroLote(String value) {
        this.numeroLote = value;
    }

    /**
     * Gets the value of the numeroParcela property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getNumeroParcela() {
        return numeroParcela;
    }

    /**
     * Sets the value of the numeroParcela property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setNumeroParcela(Integer value) {
        this.numeroParcela = value;
    }

    /**
     * Gets the value of the numeroProcesso property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNumeroProcesso() {
        return numeroProcesso;
    }

    /**
     * Sets the value of the numeroProcesso property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNumeroProcesso(String value) {
        this.numeroProcesso = value;
    }

    /**
     * Gets the value of the numeroSLRFormatado property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNumeroSLRFormatado() {
        return numeroSLRFormatado;
    }

    /**
     * Sets the value of the numeroSLRFormatado property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNumeroSLRFormatado(String value) {
        this.numeroSLRFormatado = value;
    }

    /**
     * Gets the value of the programaCapes property.
     * 
     * @return
     *     possible object is
     *     {@link ProgramaCapes }
     *     
     */
    public ProgramaCapes getProgramaCapes() {
        return programaCapes;
    }

    /**
     * Sets the value of the programaCapes property.
     * 
     * @param value
     *     allowed object is
     *     {@link ProgramaCapes }
     *     
     */
    public void setProgramaCapes(ProgramaCapes value) {
        this.programaCapes = value;
    }

    /**
     * Gets the value of the siglaSistema property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getSiglaSistema() {
        return siglaSistema;
    }

    /**
     * Sets the value of the siglaSistema property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setSiglaSistema(String value) {
        this.siglaSistema = value;
    }

    /**
     * Gets the value of the tipoDespesa property.
     * 
     * @return
     *     possible object is
     *     {@link TipoDespesa }
     *     
     */
    public TipoDespesa getTipoDespesa() {
        return tipoDespesa;
    }

    /**
     * Sets the value of the tipoDespesa property.
     * 
     * @param value
     *     allowed object is
     *     {@link TipoDespesa }
     *     
     */
    public void setTipoDespesa(TipoDespesa value) {
        this.tipoDespesa = value;
    }

    /**
     * Gets the value of the tipoPagamentoEfetuado property.
     * 
     * @return
     *     possible object is
     *     {@link TipoPagamentoEfetuado }
     *     
     */
    public TipoPagamentoEfetuado getTipoPagamentoEfetuado() {
        return tipoPagamentoEfetuado;
    }

    /**
     * Sets the value of the tipoPagamentoEfetuado property.
     * 
     * @param value
     *     allowed object is
     *     {@link TipoPagamentoEfetuado }
     *     
     */
    public void setTipoPagamentoEfetuado(TipoPagamentoEfetuado value) {
        this.tipoPagamentoEfetuado = value;
    }

    /**
     * Gets the value of the valorPagamento property.
     * 
     * @return
     *     possible object is
     *     {@link BigDecimal }
     *     
     */
    public BigDecimal getValorPagamento() {
        return valorPagamento;
    }

    /**
     * Sets the value of the valorPagamento property.
     * 
     * @param value
     *     allowed object is
     *     {@link BigDecimal }
     *     
     */
    public void setValorPagamento(BigDecimal value) {
        this.valorPagamento = value;
    }

}
