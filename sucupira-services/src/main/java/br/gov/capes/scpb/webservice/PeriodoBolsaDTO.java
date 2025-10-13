
package br.gov.capes.scpb.webservice;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for periodoBolsaDTO complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="periodoBolsaDTO">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="anoInicio" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="anoTermino" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="anoUltimoPagamento" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="bolsaAlteracao" type="{http://www.w3.org/2001/XMLSchema}boolean"/>
 *         &lt;element name="idProcesso" type="{http://www.w3.org/2001/XMLSchema}long" minOccurs="0"/>
 *         &lt;element name="listaDeMesesAReceberNaMesmaVigenciaDoProcessoStr" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="listaDeMesesRecebidosMesmaVigenciaProcessoStr" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="mesInicio" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="mesTermino" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="mesUltimoPagamento" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="qtdPagamentosReceber" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="qtdPagamentosReceberCalculoAnalitico" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="qtdPagamentosReceberMesmoPeriodoBolsaAlteracao" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="qtdPeriodoTotal" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="siglaSistema" type="{http://webservice.scpb.capes.gov.br/}siglaSistemaENUM" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "periodoBolsaDTO", propOrder = {
    "anoInicio",
    "anoTermino",
    "anoUltimoPagamento",
    "bolsaAlteracao",
    "idProcesso",
    "listaDeMesesAReceberNaMesmaVigenciaDoProcessoStr",
    "listaDeMesesRecebidosMesmaVigenciaProcessoStr",
    "mesInicio",
    "mesTermino",
    "mesUltimoPagamento",
    "qtdPagamentosReceber",
    "qtdPagamentosReceberCalculoAnalitico",
    "qtdPagamentosReceberMesmoPeriodoBolsaAlteracao",
    "qtdPeriodoTotal",
    "siglaSistema"
})
public class PeriodoBolsaDTO {

    protected Integer anoInicio;
    protected Integer anoTermino;
    protected Integer anoUltimoPagamento;
    protected boolean bolsaAlteracao;
    protected Long idProcesso;
    protected String listaDeMesesAReceberNaMesmaVigenciaDoProcessoStr;
    protected String listaDeMesesRecebidosMesmaVigenciaProcessoStr;
    protected Integer mesInicio;
    protected Integer mesTermino;
    protected Integer mesUltimoPagamento;
    protected Integer qtdPagamentosReceber;
    protected Integer qtdPagamentosReceberCalculoAnalitico;
    protected Integer qtdPagamentosReceberMesmoPeriodoBolsaAlteracao;
    protected Integer qtdPeriodoTotal;
    protected SiglaSistemaENUM siglaSistema;

    /**
     * Gets the value of the anoInicio property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getAnoInicio() {
        return anoInicio;
    }

    /**
     * Sets the value of the anoInicio property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setAnoInicio(Integer value) {
        this.anoInicio = value;
    }

    /**
     * Gets the value of the anoTermino property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getAnoTermino() {
        return anoTermino;
    }

    /**
     * Sets the value of the anoTermino property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setAnoTermino(Integer value) {
        this.anoTermino = value;
    }

    /**
     * Gets the value of the anoUltimoPagamento property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getAnoUltimoPagamento() {
        return anoUltimoPagamento;
    }

    /**
     * Sets the value of the anoUltimoPagamento property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setAnoUltimoPagamento(Integer value) {
        this.anoUltimoPagamento = value;
    }

    /**
     * Gets the value of the bolsaAlteracao property.
     * 
     */
    public boolean isBolsaAlteracao() {
        return bolsaAlteracao;
    }

    /**
     * Sets the value of the bolsaAlteracao property.
     * 
     */
    public void setBolsaAlteracao(boolean value) {
        this.bolsaAlteracao = value;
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
     * Gets the value of the listaDeMesesAReceberNaMesmaVigenciaDoProcessoStr property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getListaDeMesesAReceberNaMesmaVigenciaDoProcessoStr() {
        return listaDeMesesAReceberNaMesmaVigenciaDoProcessoStr;
    }

    /**
     * Sets the value of the listaDeMesesAReceberNaMesmaVigenciaDoProcessoStr property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setListaDeMesesAReceberNaMesmaVigenciaDoProcessoStr(String value) {
        this.listaDeMesesAReceberNaMesmaVigenciaDoProcessoStr = value;
    }

    /**
     * Gets the value of the listaDeMesesRecebidosMesmaVigenciaProcessoStr property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getListaDeMesesRecebidosMesmaVigenciaProcessoStr() {
        return listaDeMesesRecebidosMesmaVigenciaProcessoStr;
    }

    /**
     * Sets the value of the listaDeMesesRecebidosMesmaVigenciaProcessoStr property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setListaDeMesesRecebidosMesmaVigenciaProcessoStr(String value) {
        this.listaDeMesesRecebidosMesmaVigenciaProcessoStr = value;
    }

    /**
     * Gets the value of the mesInicio property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getMesInicio() {
        return mesInicio;
    }

    /**
     * Sets the value of the mesInicio property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setMesInicio(Integer value) {
        this.mesInicio = value;
    }

    /**
     * Gets the value of the mesTermino property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getMesTermino() {
        return mesTermino;
    }

    /**
     * Sets the value of the mesTermino property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setMesTermino(Integer value) {
        this.mesTermino = value;
    }

    /**
     * Gets the value of the mesUltimoPagamento property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getMesUltimoPagamento() {
        return mesUltimoPagamento;
    }

    /**
     * Sets the value of the mesUltimoPagamento property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setMesUltimoPagamento(Integer value) {
        this.mesUltimoPagamento = value;
    }

    /**
     * Gets the value of the qtdPagamentosReceber property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getQtdPagamentosReceber() {
        return qtdPagamentosReceber;
    }

    /**
     * Sets the value of the qtdPagamentosReceber property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setQtdPagamentosReceber(Integer value) {
        this.qtdPagamentosReceber = value;
    }

    /**
     * Gets the value of the qtdPagamentosReceberCalculoAnalitico property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getQtdPagamentosReceberCalculoAnalitico() {
        return qtdPagamentosReceberCalculoAnalitico;
    }

    /**
     * Sets the value of the qtdPagamentosReceberCalculoAnalitico property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setQtdPagamentosReceberCalculoAnalitico(Integer value) {
        this.qtdPagamentosReceberCalculoAnalitico = value;
    }

    /**
     * Gets the value of the qtdPagamentosReceberMesmoPeriodoBolsaAlteracao property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getQtdPagamentosReceberMesmoPeriodoBolsaAlteracao() {
        return qtdPagamentosReceberMesmoPeriodoBolsaAlteracao;
    }

    /**
     * Sets the value of the qtdPagamentosReceberMesmoPeriodoBolsaAlteracao property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setQtdPagamentosReceberMesmoPeriodoBolsaAlteracao(Integer value) {
        this.qtdPagamentosReceberMesmoPeriodoBolsaAlteracao = value;
    }

    /**
     * Gets the value of the qtdPeriodoTotal property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getQtdPeriodoTotal() {
        return qtdPeriodoTotal;
    }

    /**
     * Sets the value of the qtdPeriodoTotal property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setQtdPeriodoTotal(Integer value) {
        this.qtdPeriodoTotal = value;
    }

    /**
     * Gets the value of the siglaSistema property.
     * 
     * @return
     *     possible object is
     *     {@link SiglaSistemaENUM }
     *     
     */
    public SiglaSistemaENUM getSiglaSistema() {
        return siglaSistema;
    }

    /**
     * Sets the value of the siglaSistema property.
     * 
     * @param value
     *     allowed object is
     *     {@link SiglaSistemaENUM }
     *     
     */
    public void setSiglaSistema(SiglaSistemaENUM value) {
        this.siglaSistema = value;
    }

}
