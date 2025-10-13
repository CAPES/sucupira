
package br.gov.capes.scpb.webservice;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlSchemaType;
import javax.xml.bind.annotation.XmlType;
import javax.xml.datatype.XMLGregorianCalendar;


/**
 * <p>Java class for paramTempoMaximoPermitido complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="paramTempoMaximoPermitido">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="idProgramaCapes" type="{http://www.w3.org/2001/XMLSchema}long"/>
 *         &lt;element name="idProcesso" type="{http://www.w3.org/2001/XMLSchema}long" minOccurs="0"/>
 *         &lt;element name="idModalidadeBolsa" type="{http://www.w3.org/2001/XMLSchema}long"/>
 *         &lt;element name="novaBolsa" type="{http://www.w3.org/2001/XMLSchema}boolean"/>
 *         &lt;element name="vinculadoProjeto" type="{http://www.w3.org/2001/XMLSchema}boolean"/>
 *         &lt;element name="dataInicioBolsa" type="{http://www.w3.org/2001/XMLSchema}dateTime"/>
 *         &lt;element name="dataTerminoBolsa" type="{http://www.w3.org/2001/XMLSchema}dateTime" minOccurs="0"/>
 *         &lt;element name="dataTerminoProjeto" type="{http://www.w3.org/2001/XMLSchema}dateTime" minOccurs="0"/>
 *         &lt;element name="qtdPagamentoMesmoProjetoModalidade" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="qtdPagamentosRecebidosProcesso" type="{http://www.w3.org/2001/XMLSchema}int"/>
 *         &lt;element name="qtdMesesLicencaProcesso" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="tempoMaximoModalidadeEdital" type="{http://www.w3.org/2001/XMLSchema}int"/>
 *         &lt;element name="tipoBeneficioBolsa" type="{http://webservice.scpb.capes.gov.br/}tipoBeneficioBolsaENUM"/>
 *         &lt;element name="tipoControleBolsa" type="{http://webservice.scpb.capes.gov.br/}tipoControleBolsaENUM"/>
 *         &lt;element name="qtdTempoDisponivel" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="identificadorRegistradoBeneficiario" type="{http://www.w3.org/2001/XMLSchema}string"/>
 *         &lt;element name="verificaPagamentosFinanceiro" type="{http://www.w3.org/2001/XMLSchema}boolean"/>
 *         &lt;element name="cpfUsuarioLogado" type="{http://www.w3.org/2001/XMLSchema}string"/>
 *         &lt;element name="siglaSistemaOrigem" type="{http://webservice.scpb.capes.gov.br/}siglaSistemaENUM"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "paramTempoMaximoPermitido", propOrder = {
    "idProgramaCapes",
    "idProcesso",
    "idModalidadeBolsa",
    "novaBolsa",
    "vinculadoProjeto",
    "dataInicioBolsa",
    "dataTerminoBolsa",
    "dataTerminoProjeto",
    "qtdPagamentoMesmoProjetoModalidade",
    "qtdPagamentosRecebidosProcesso",
    "qtdMesesLicencaProcesso",
    "tempoMaximoModalidadeEdital",
    "tipoBeneficioBolsa",
    "tipoControleBolsa",
    "qtdTempoDisponivel",
    "identificadorRegistradoBeneficiario",
    "verificaPagamentosFinanceiro",
    "cpfUsuarioLogado",
    "siglaSistemaOrigem"
})
public class ParamTempoMaximoPermitido {

    protected long idProgramaCapes;
    protected Long idProcesso;
    protected long idModalidadeBolsa;
    protected boolean novaBolsa;
    protected boolean vinculadoProjeto;
    @XmlElement(required = true)
    @XmlSchemaType(name = "dateTime")
    protected XMLGregorianCalendar dataInicioBolsa;
    @XmlSchemaType(name = "dateTime")
    protected XMLGregorianCalendar dataTerminoBolsa;
    @XmlSchemaType(name = "dateTime")
    protected XMLGregorianCalendar dataTerminoProjeto;
    protected Integer qtdPagamentoMesmoProjetoModalidade;
    protected int qtdPagamentosRecebidosProcesso;
    protected Integer qtdMesesLicencaProcesso;
    protected int tempoMaximoModalidadeEdital;
    @XmlElement(required = true)
    protected TipoBeneficioBolsaENUM tipoBeneficioBolsa;
    @XmlElement(required = true)
    protected TipoControleBolsaENUM tipoControleBolsa;
    protected Integer qtdTempoDisponivel;
    @XmlElement(required = true)
    protected String identificadorRegistradoBeneficiario;
    protected boolean verificaPagamentosFinanceiro;
    @XmlElement(required = true)
    protected String cpfUsuarioLogado;
    @XmlElement(required = true)
    protected SiglaSistemaENUM siglaSistemaOrigem;

    /**
     * Gets the value of the idProgramaCapes property.
     * 
     */
    public long getIdProgramaCapes() {
        return idProgramaCapes;
    }

    /**
     * Sets the value of the idProgramaCapes property.
     * 
     */
    public void setIdProgramaCapes(long value) {
        this.idProgramaCapes = value;
    }

    /**
     * Gets the value of the idProcesso property.
     * 
     * @return
     *     possible object is
     *     {@link Long }
     *     
     */
    public Long getIdProcesso() {
        return idProcesso;
    }

    /**
     * Sets the value of the idProcesso property.
     * 
     * @param value
     *     allowed object is
     *     {@link Long }
     *     
     */
    public void setIdProcesso(Long value) {
        this.idProcesso = value;
    }

    /**
     * Gets the value of the idModalidadeBolsa property.
     * 
     */
    public long getIdModalidadeBolsa() {
        return idModalidadeBolsa;
    }

    /**
     * Sets the value of the idModalidadeBolsa property.
     * 
     */
    public void setIdModalidadeBolsa(long value) {
        this.idModalidadeBolsa = value;
    }

    /**
     * Gets the value of the novaBolsa property.
     * 
     */
    public boolean isNovaBolsa() {
        return novaBolsa;
    }

    /**
     * Sets the value of the novaBolsa property.
     * 
     */
    public void setNovaBolsa(boolean value) {
        this.novaBolsa = value;
    }

    /**
     * Gets the value of the vinculadoProjeto property.
     * 
     */
    public boolean isVinculadoProjeto() {
        return vinculadoProjeto;
    }

    /**
     * Sets the value of the vinculadoProjeto property.
     * 
     */
    public void setVinculadoProjeto(boolean value) {
        this.vinculadoProjeto = value;
    }

    /**
     * Gets the value of the dataInicioBolsa property.
     * 
     * @return
     *     possible object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public XMLGregorianCalendar getDataInicioBolsa() {
        return dataInicioBolsa;
    }

    /**
     * Sets the value of the dataInicioBolsa property.
     * 
     * @param value
     *     allowed object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public void setDataInicioBolsa(XMLGregorianCalendar value) {
        this.dataInicioBolsa = value;
    }

    /**
     * Gets the value of the dataTerminoBolsa property.
     * 
     * @return
     *     possible object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public XMLGregorianCalendar getDataTerminoBolsa() {
        return dataTerminoBolsa;
    }

    /**
     * Sets the value of the dataTerminoBolsa property.
     * 
     * @param value
     *     allowed object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public void setDataTerminoBolsa(XMLGregorianCalendar value) {
        this.dataTerminoBolsa = value;
    }

    /**
     * Gets the value of the dataTerminoProjeto property.
     * 
     * @return
     *     possible object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public XMLGregorianCalendar getDataTerminoProjeto() {
        return dataTerminoProjeto;
    }

    /**
     * Sets the value of the dataTerminoProjeto property.
     * 
     * @param value
     *     allowed object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public void setDataTerminoProjeto(XMLGregorianCalendar value) {
        this.dataTerminoProjeto = value;
    }

    /**
     * Gets the value of the qtdPagamentoMesmoProjetoModalidade property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getQtdPagamentoMesmoProjetoModalidade() {
        return qtdPagamentoMesmoProjetoModalidade;
    }

    /**
     * Sets the value of the qtdPagamentoMesmoProjetoModalidade property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setQtdPagamentoMesmoProjetoModalidade(Integer value) {
        this.qtdPagamentoMesmoProjetoModalidade = value;
    }

    /**
     * Gets the value of the qtdPagamentosRecebidosProcesso property.
     * 
     */
    public int getQtdPagamentosRecebidosProcesso() {
        return qtdPagamentosRecebidosProcesso;
    }

    /**
     * Sets the value of the qtdPagamentosRecebidosProcesso property.
     * 
     */
    public void setQtdPagamentosRecebidosProcesso(int value) {
        this.qtdPagamentosRecebidosProcesso = value;
    }

    /**
     * Gets the value of the qtdMesesLicencaProcesso property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getQtdMesesLicencaProcesso() {
        return qtdMesesLicencaProcesso;
    }

    /**
     * Sets the value of the qtdMesesLicencaProcesso property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setQtdMesesLicencaProcesso(Integer value) {
        this.qtdMesesLicencaProcesso = value;
    }

    /**
     * Gets the value of the tempoMaximoModalidadeEdital property.
     * 
     */
    public int getTempoMaximoModalidadeEdital() {
        return tempoMaximoModalidadeEdital;
    }

    /**
     * Sets the value of the tempoMaximoModalidadeEdital property.
     * 
     */
    public void setTempoMaximoModalidadeEdital(int value) {
        this.tempoMaximoModalidadeEdital = value;
    }

    /**
     * Gets the value of the tipoBeneficioBolsa property.
     * 
     * @return
     *     possible object is
     *     {@link TipoBeneficioBolsaENUM }
     *     
     */
    public TipoBeneficioBolsaENUM getTipoBeneficioBolsa() {
        return tipoBeneficioBolsa;
    }

    /**
     * Sets the value of the tipoBeneficioBolsa property.
     * 
     * @param value
     *     allowed object is
     *     {@link TipoBeneficioBolsaENUM }
     *     
     */
    public void setTipoBeneficioBolsa(TipoBeneficioBolsaENUM value) {
        this.tipoBeneficioBolsa = value;
    }

    /**
     * Gets the value of the tipoControleBolsa property.
     * 
     * @return
     *     possible object is
     *     {@link TipoControleBolsaENUM }
     *     
     */
    public TipoControleBolsaENUM getTipoControleBolsa() {
        return tipoControleBolsa;
    }

    /**
     * Sets the value of the tipoControleBolsa property.
     * 
     * @param value
     *     allowed object is
     *     {@link TipoControleBolsaENUM }
     *     
     */
    public void setTipoControleBolsa(TipoControleBolsaENUM value) {
        this.tipoControleBolsa = value;
    }

    /**
     * Gets the value of the qtdTempoDisponivel property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getQtdTempoDisponivel() {
        return qtdTempoDisponivel;
    }

    /**
     * Sets the value of the qtdTempoDisponivel property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setQtdTempoDisponivel(Integer value) {
        this.qtdTempoDisponivel = value;
    }

    /**
     * Gets the value of the identificadorRegistradoBeneficiario property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getIdentificadorRegistradoBeneficiario() {
        return identificadorRegistradoBeneficiario;
    }

    /**
     * Sets the value of the identificadorRegistradoBeneficiario property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setIdentificadorRegistradoBeneficiario(String value) {
        this.identificadorRegistradoBeneficiario = value;
    }

    /**
     * Gets the value of the verificaPagamentosFinanceiro property.
     * 
     */
    public boolean isVerificaPagamentosFinanceiro() {
        return verificaPagamentosFinanceiro;
    }

    /**
     * Sets the value of the verificaPagamentosFinanceiro property.
     * 
     */
    public void setVerificaPagamentosFinanceiro(boolean value) {
        this.verificaPagamentosFinanceiro = value;
    }

    /**
     * Gets the value of the cpfUsuarioLogado property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCpfUsuarioLogado() {
        return cpfUsuarioLogado;
    }

    /**
     * Sets the value of the cpfUsuarioLogado property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCpfUsuarioLogado(String value) {
        this.cpfUsuarioLogado = value;
    }

    /**
     * Gets the value of the siglaSistemaOrigem property.
     * 
     * @return
     *     possible object is
     *     {@link SiglaSistemaENUM }
     *     
     */
    public SiglaSistemaENUM getSiglaSistemaOrigem() {
        return siglaSistemaOrigem;
    }

    /**
     * Sets the value of the siglaSistemaOrigem property.
     * 
     * @param value
     *     allowed object is
     *     {@link SiglaSistemaENUM }
     *     
     */
    public void setSiglaSistemaOrigem(SiglaSistemaENUM value) {
        this.siglaSistemaOrigem = value;
    }

}
