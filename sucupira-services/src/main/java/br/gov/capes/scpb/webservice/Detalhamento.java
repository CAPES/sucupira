
package br.gov.capes.scpb.webservice;

import java.util.ArrayList;
import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for detalhamento complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="detalhamento">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="listaModalidades" type="{http://www.w3.org/2001/XMLSchema}long" maxOccurs="unbounded" minOccurs="0"/>
 *         &lt;element name="qtdPagamentosAReceberCnpq" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="qtdPagamentosAReceberSacPais" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="qtdPagamentosAReceberExteriorLegado" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="qtdPagamentosAReceberSgb" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="qtdPagamentosAReceberScba" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="qtdPagamentosAReceberCnpqMesmoPeriodoBolsaAlteracao" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="qtdPagamentosAReceberSacPaisMesmoPeriodoBolsaAlteracao" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="qtdPagamentosAReceberExteriorLegadoMesmoPeriodoBolsaAlteracao" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="qtdPagamentosAReceberSgbMesmoPeriodoBolsaAlteracao" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="qtdPagamentosAReceberScbaMesmoPeriodoBolsaAlteracao" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="qtdPeriodoPassadoNoParam" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="RESUMO" type="{http://webservice.scpb.capes.gov.br/}resumo" minOccurs="0"/>
 *         &lt;element name="PROCESSAMENTO_BOLSA_PARALELA" type="{http://webservice.scpb.capes.gov.br/}novaBolsaParalela" minOccurs="0"/>
 *         &lt;element name="BOLSA_ATIVA_PARALELA" type="{http://webservice.scpb.capes.gov.br/}periodoBolsaDTO" minOccurs="0"/>
 *         &lt;element name="bolsasAtivasCAPES" type="{http://webservice.scpb.capes.gov.br/}bolsasAtivasCAPES" minOccurs="0"/>
 *         &lt;element name="bolsaAtivaDeMaiorVigencia" type="{http://webservice.scpb.capes.gov.br/}periodoBolsaDTO" minOccurs="0"/>
 *         &lt;element name="bolsaAtivaContidaNaBolsaDeMaiorVigencia" type="{http://webservice.scpb.capes.gov.br/}periodoBolsaDTO" minOccurs="0"/>
 *         &lt;element name="qtdPagamentosUnicosBolsaContida" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="qtdPagamentosComInterceccaoNaBolsaAtiva" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="pagamentosComInterceccaoNaBolsaAtiva" type="{http://webservice.scpb.capes.gov.br/}pagamentosComInterceccaoNaBolsaAtiva" minOccurs="0"/>
 *         &lt;element name="pagamentosEfetuados" type="{http://soap.servico.financeiro.capes.gov.br/}pagamentoEfetuado" maxOccurs="unbounded" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "detalhamento", propOrder = {
    "listaModalidades",
    "qtdPagamentosAReceberCnpq",
    "qtdPagamentosAReceberSacPais",
    "qtdPagamentosAReceberExteriorLegado",
    "qtdPagamentosAReceberSgb",
    "qtdPagamentosAReceberScba",
    "qtdPagamentosAReceberCnpqMesmoPeriodoBolsaAlteracao",
    "qtdPagamentosAReceberSacPaisMesmoPeriodoBolsaAlteracao",
    "qtdPagamentosAReceberExteriorLegadoMesmoPeriodoBolsaAlteracao",
    "qtdPagamentosAReceberSgbMesmoPeriodoBolsaAlteracao",
    "qtdPagamentosAReceberScbaMesmoPeriodoBolsaAlteracao",
    "qtdPeriodoPassadoNoParam",
    "resumo",
    "processamentobolsaparalela",
    "bolsaativaparalela",
    "bolsasAtivasCAPES",
    "bolsaAtivaDeMaiorVigencia",
    "bolsaAtivaContidaNaBolsaDeMaiorVigencia",
    "qtdPagamentosUnicosBolsaContida",
    "qtdPagamentosComInterceccaoNaBolsaAtiva",
    "pagamentosComInterceccaoNaBolsaAtiva",
    "pagamentosEfetuados"
})
public class Detalhamento {

    @XmlElement(nillable = true)
    protected List<Long> listaModalidades;
    protected Integer qtdPagamentosAReceberCnpq;
    protected Integer qtdPagamentosAReceberSacPais;
    protected Integer qtdPagamentosAReceberExteriorLegado;
    protected Integer qtdPagamentosAReceberSgb;
    protected Integer qtdPagamentosAReceberScba;
    protected Integer qtdPagamentosAReceberCnpqMesmoPeriodoBolsaAlteracao;
    protected Integer qtdPagamentosAReceberSacPaisMesmoPeriodoBolsaAlteracao;
    protected Integer qtdPagamentosAReceberExteriorLegadoMesmoPeriodoBolsaAlteracao;
    protected Integer qtdPagamentosAReceberSgbMesmoPeriodoBolsaAlteracao;
    protected Integer qtdPagamentosAReceberScbaMesmoPeriodoBolsaAlteracao;
    protected String qtdPeriodoPassadoNoParam;
    @XmlElement(name = "RESUMO")
    protected Resumo resumo;
    @XmlElement(name = "PROCESSAMENTO_BOLSA_PARALELA")
    protected NovaBolsaParalela processamentobolsaparalela;
    @XmlElement(name = "BOLSA_ATIVA_PARALELA")
    protected PeriodoBolsaDTO bolsaativaparalela;
    protected BolsasAtivasCAPES bolsasAtivasCAPES;
    protected PeriodoBolsaDTO bolsaAtivaDeMaiorVigencia;
    protected PeriodoBolsaDTO bolsaAtivaContidaNaBolsaDeMaiorVigencia;
    protected Integer qtdPagamentosUnicosBolsaContida;
    protected Integer qtdPagamentosComInterceccaoNaBolsaAtiva;
    protected PagamentosComInterceccaoNaBolsaAtiva pagamentosComInterceccaoNaBolsaAtiva;
    @XmlElement(nillable = true)
    protected List<PagamentoEfetuado> pagamentosEfetuados;

    /**
     * Gets the value of the listaModalidades property.
     * 
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the listaModalidades property.
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getListaModalidades().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link Long }
     * 
     * 
     */
    public List<Long> getListaModalidades() {
        if (listaModalidades == null) {
            listaModalidades = new ArrayList<Long>();
        }
        return this.listaModalidades;
    }

    /**
     * Gets the value of the qtdPagamentosAReceberCnpq property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getQtdPagamentosAReceberCnpq() {
        return qtdPagamentosAReceberCnpq;
    }

    /**
     * Sets the value of the qtdPagamentosAReceberCnpq property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setQtdPagamentosAReceberCnpq(Integer value) {
        this.qtdPagamentosAReceberCnpq = value;
    }

    /**
     * Gets the value of the qtdPagamentosAReceberSacPais property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getQtdPagamentosAReceberSacPais() {
        return qtdPagamentosAReceberSacPais;
    }

    /**
     * Sets the value of the qtdPagamentosAReceberSacPais property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setQtdPagamentosAReceberSacPais(Integer value) {
        this.qtdPagamentosAReceberSacPais = value;
    }

    /**
     * Gets the value of the qtdPagamentosAReceberExteriorLegado property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getQtdPagamentosAReceberExteriorLegado() {
        return qtdPagamentosAReceberExteriorLegado;
    }

    /**
     * Sets the value of the qtdPagamentosAReceberExteriorLegado property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setQtdPagamentosAReceberExteriorLegado(Integer value) {
        this.qtdPagamentosAReceberExteriorLegado = value;
    }

    /**
     * Gets the value of the qtdPagamentosAReceberSgb property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getQtdPagamentosAReceberSgb() {
        return qtdPagamentosAReceberSgb;
    }

    /**
     * Sets the value of the qtdPagamentosAReceberSgb property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setQtdPagamentosAReceberSgb(Integer value) {
        this.qtdPagamentosAReceberSgb = value;
    }

    /**
     * Gets the value of the qtdPagamentosAReceberScba property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getQtdPagamentosAReceberScba() {
        return qtdPagamentosAReceberScba;
    }

    /**
     * Sets the value of the qtdPagamentosAReceberScba property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setQtdPagamentosAReceberScba(Integer value) {
        this.qtdPagamentosAReceberScba = value;
    }

    /**
     * Gets the value of the qtdPagamentosAReceberCnpqMesmoPeriodoBolsaAlteracao property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getQtdPagamentosAReceberCnpqMesmoPeriodoBolsaAlteracao() {
        return qtdPagamentosAReceberCnpqMesmoPeriodoBolsaAlteracao;
    }

    /**
     * Sets the value of the qtdPagamentosAReceberCnpqMesmoPeriodoBolsaAlteracao property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setQtdPagamentosAReceberCnpqMesmoPeriodoBolsaAlteracao(Integer value) {
        this.qtdPagamentosAReceberCnpqMesmoPeriodoBolsaAlteracao = value;
    }

    /**
     * Gets the value of the qtdPagamentosAReceberSacPaisMesmoPeriodoBolsaAlteracao property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getQtdPagamentosAReceberSacPaisMesmoPeriodoBolsaAlteracao() {
        return qtdPagamentosAReceberSacPaisMesmoPeriodoBolsaAlteracao;
    }

    /**
     * Sets the value of the qtdPagamentosAReceberSacPaisMesmoPeriodoBolsaAlteracao property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setQtdPagamentosAReceberSacPaisMesmoPeriodoBolsaAlteracao(Integer value) {
        this.qtdPagamentosAReceberSacPaisMesmoPeriodoBolsaAlteracao = value;
    }

    /**
     * Gets the value of the qtdPagamentosAReceberExteriorLegadoMesmoPeriodoBolsaAlteracao property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getQtdPagamentosAReceberExteriorLegadoMesmoPeriodoBolsaAlteracao() {
        return qtdPagamentosAReceberExteriorLegadoMesmoPeriodoBolsaAlteracao;
    }

    /**
     * Sets the value of the qtdPagamentosAReceberExteriorLegadoMesmoPeriodoBolsaAlteracao property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setQtdPagamentosAReceberExteriorLegadoMesmoPeriodoBolsaAlteracao(Integer value) {
        this.qtdPagamentosAReceberExteriorLegadoMesmoPeriodoBolsaAlteracao = value;
    }

    /**
     * Gets the value of the qtdPagamentosAReceberSgbMesmoPeriodoBolsaAlteracao property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getQtdPagamentosAReceberSgbMesmoPeriodoBolsaAlteracao() {
        return qtdPagamentosAReceberSgbMesmoPeriodoBolsaAlteracao;
    }

    /**
     * Sets the value of the qtdPagamentosAReceberSgbMesmoPeriodoBolsaAlteracao property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setQtdPagamentosAReceberSgbMesmoPeriodoBolsaAlteracao(Integer value) {
        this.qtdPagamentosAReceberSgbMesmoPeriodoBolsaAlteracao = value;
    }

    /**
     * Gets the value of the qtdPagamentosAReceberScbaMesmoPeriodoBolsaAlteracao property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getQtdPagamentosAReceberScbaMesmoPeriodoBolsaAlteracao() {
        return qtdPagamentosAReceberScbaMesmoPeriodoBolsaAlteracao;
    }

    /**
     * Sets the value of the qtdPagamentosAReceberScbaMesmoPeriodoBolsaAlteracao property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setQtdPagamentosAReceberScbaMesmoPeriodoBolsaAlteracao(Integer value) {
        this.qtdPagamentosAReceberScbaMesmoPeriodoBolsaAlteracao = value;
    }

    /**
     * Gets the value of the qtdPeriodoPassadoNoParam property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getQtdPeriodoPassadoNoParam() {
        return qtdPeriodoPassadoNoParam;
    }

    /**
     * Sets the value of the qtdPeriodoPassadoNoParam property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setQtdPeriodoPassadoNoParam(String value) {
        this.qtdPeriodoPassadoNoParam = value;
    }

    /**
     * Gets the value of the resumo property.
     * 
     * @return
     *     possible object is
     *     {@link Resumo }
     *     
     */
    public Resumo getRESUMO() {
        return resumo;
    }

    /**
     * Sets the value of the resumo property.
     * 
     * @param value
     *     allowed object is
     *     {@link Resumo }
     *     
     */
    public void setRESUMO(Resumo value) {
        this.resumo = value;
    }

    /**
     * Gets the value of the processamentobolsaparalela property.
     * 
     * @return
     *     possible object is
     *     {@link NovaBolsaParalela }
     *     
     */
    public NovaBolsaParalela getPROCESSAMENTOBOLSAPARALELA() {
        return processamentobolsaparalela;
    }

    /**
     * Sets the value of the processamentobolsaparalela property.
     * 
     * @param value
     *     allowed object is
     *     {@link NovaBolsaParalela }
     *     
     */
    public void setPROCESSAMENTOBOLSAPARALELA(NovaBolsaParalela value) {
        this.processamentobolsaparalela = value;
    }

    /**
     * Gets the value of the bolsaativaparalela property.
     * 
     * @return
     *     possible object is
     *     {@link PeriodoBolsaDTO }
     *     
     */
    public PeriodoBolsaDTO getBOLSAATIVAPARALELA() {
        return bolsaativaparalela;
    }

    /**
     * Sets the value of the bolsaativaparalela property.
     * 
     * @param value
     *     allowed object is
     *     {@link PeriodoBolsaDTO }
     *     
     */
    public void setBOLSAATIVAPARALELA(PeriodoBolsaDTO value) {
        this.bolsaativaparalela = value;
    }

    /**
     * Gets the value of the bolsasAtivasCAPES property.
     * 
     * @return
     *     possible object is
     *     {@link BolsasAtivasCAPES }
     *     
     */
    public BolsasAtivasCAPES getBolsasAtivasCAPES() {
        return bolsasAtivasCAPES;
    }

    /**
     * Sets the value of the bolsasAtivasCAPES property.
     * 
     * @param value
     *     allowed object is
     *     {@link BolsasAtivasCAPES }
     *     
     */
    public void setBolsasAtivasCAPES(BolsasAtivasCAPES value) {
        this.bolsasAtivasCAPES = value;
    }

    /**
     * Gets the value of the bolsaAtivaDeMaiorVigencia property.
     * 
     * @return
     *     possible object is
     *     {@link PeriodoBolsaDTO }
     *     
     */
    public PeriodoBolsaDTO getBolsaAtivaDeMaiorVigencia() {
        return bolsaAtivaDeMaiorVigencia;
    }

    /**
     * Sets the value of the bolsaAtivaDeMaiorVigencia property.
     * 
     * @param value
     *     allowed object is
     *     {@link PeriodoBolsaDTO }
     *     
     */
    public void setBolsaAtivaDeMaiorVigencia(PeriodoBolsaDTO value) {
        this.bolsaAtivaDeMaiorVigencia = value;
    }

    /**
     * Gets the value of the bolsaAtivaContidaNaBolsaDeMaiorVigencia property.
     * 
     * @return
     *     possible object is
     *     {@link PeriodoBolsaDTO }
     *     
     */
    public PeriodoBolsaDTO getBolsaAtivaContidaNaBolsaDeMaiorVigencia() {
        return bolsaAtivaContidaNaBolsaDeMaiorVigencia;
    }

    /**
     * Sets the value of the bolsaAtivaContidaNaBolsaDeMaiorVigencia property.
     * 
     * @param value
     *     allowed object is
     *     {@link PeriodoBolsaDTO }
     *     
     */
    public void setBolsaAtivaContidaNaBolsaDeMaiorVigencia(PeriodoBolsaDTO value) {
        this.bolsaAtivaContidaNaBolsaDeMaiorVigencia = value;
    }

    /**
     * Gets the value of the qtdPagamentosUnicosBolsaContida property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getQtdPagamentosUnicosBolsaContida() {
        return qtdPagamentosUnicosBolsaContida;
    }

    /**
     * Sets the value of the qtdPagamentosUnicosBolsaContida property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setQtdPagamentosUnicosBolsaContida(Integer value) {
        this.qtdPagamentosUnicosBolsaContida = value;
    }

    /**
     * Gets the value of the qtdPagamentosComInterceccaoNaBolsaAtiva property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getQtdPagamentosComInterceccaoNaBolsaAtiva() {
        return qtdPagamentosComInterceccaoNaBolsaAtiva;
    }

    /**
     * Sets the value of the qtdPagamentosComInterceccaoNaBolsaAtiva property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setQtdPagamentosComInterceccaoNaBolsaAtiva(Integer value) {
        this.qtdPagamentosComInterceccaoNaBolsaAtiva = value;
    }

    /**
     * Gets the value of the pagamentosComInterceccaoNaBolsaAtiva property.
     * 
     * @return
     *     possible object is
     *     {@link PagamentosComInterceccaoNaBolsaAtiva }
     *     
     */
    public PagamentosComInterceccaoNaBolsaAtiva getPagamentosComInterceccaoNaBolsaAtiva() {
        return pagamentosComInterceccaoNaBolsaAtiva;
    }

    /**
     * Sets the value of the pagamentosComInterceccaoNaBolsaAtiva property.
     * 
     * @param value
     *     allowed object is
     *     {@link PagamentosComInterceccaoNaBolsaAtiva }
     *     
     */
    public void setPagamentosComInterceccaoNaBolsaAtiva(PagamentosComInterceccaoNaBolsaAtiva value) {
        this.pagamentosComInterceccaoNaBolsaAtiva = value;
    }

    /**
     * Gets the value of the pagamentosEfetuados property.
     * 
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the pagamentosEfetuados property.
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getPagamentosEfetuados().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link PagamentoEfetuado }
     * 
     * 
     */
    public List<PagamentoEfetuado> getPagamentosEfetuados() {
        if (pagamentosEfetuados == null) {
            pagamentosEfetuados = new ArrayList<PagamentoEfetuado>();
        }
        return this.pagamentosEfetuados;
    }

}
