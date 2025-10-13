
package br.gov.capes.scpb.webservice;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for resumo complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="resumo">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="bancoDeDados" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="isBolsaAlteracaoDetectada" type="{http://www.w3.org/2001/XMLSchema}boolean" minOccurs="0"/>
 *         &lt;element name="tempoMaximoGrupo" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="tempoMaximoModalidade" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="NOVA_BOLSA_PARALELA" type="{http://www.w3.org/2001/XMLSchema}boolean" minOccurs="0"/>
 *         &lt;element name="qtdPagamentoOutro" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="qtdPagamentoMesmo" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="qtdPagamentoCNPq" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="somatorioMesesReceberBruto" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="somatorioMesesReceberMesmoPeriodoBolsaAlteracao" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="somatorioMesesReceberMenosMesmaVigencia" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="totalDePagamentosBruto" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="totalDePagamentosMaisMesesaReceberCalculado" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="maiorTempoDeDuracaoMaximaPossivel" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="qtdMesesDisponiveisCapes_MaiorTempoMenosTotalCalculado" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="qtdPagamentosRecebidosMesmaVigencia" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="qtdPagamentosRecebidosProcesso" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="qtdMesesLicencaProcesso" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="menorValorMesesCapesOuEdital" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="isBolsaAlteracaoContidaEmBolsaAtivaDeMaiorVigencia" type="{http://www.w3.org/2001/XMLSchema}boolean" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "resumo", propOrder = {
    "bancoDeDados",
    "isBolsaAlteracaoDetectada",
    "tempoMaximoGrupo",
    "tempoMaximoModalidade",
    "novabolsaparalela",
    "qtdPagamentoOutro",
    "qtdPagamentoMesmo",
    "qtdPagamentoCNPq",
    "somatorioMesesReceberBruto",
    "somatorioMesesReceberMesmoPeriodoBolsaAlteracao",
    "somatorioMesesReceberMenosMesmaVigencia",
    "totalDePagamentosBruto",
    "totalDePagamentosMaisMesesaReceberCalculado",
    "maiorTempoDeDuracaoMaximaPossivel",
    "qtdMesesDisponiveisCapesMaiorTempoMenosTotalCalculado",
    "qtdPagamentosRecebidosMesmaVigencia",
    "qtdPagamentosRecebidosProcesso",
    "qtdMesesLicencaProcesso",
    "menorValorMesesCapesOuEdital",
    "isBolsaAlteracaoContidaEmBolsaAtivaDeMaiorVigencia"
})
public class Resumo {

    protected String bancoDeDados;
    protected Boolean isBolsaAlteracaoDetectada;
    protected Integer tempoMaximoGrupo;
    protected Integer tempoMaximoModalidade;
    @XmlElement(name = "NOVA_BOLSA_PARALELA")
    protected Boolean novabolsaparalela;
    protected Integer qtdPagamentoOutro;
    protected Integer qtdPagamentoMesmo;
    protected Integer qtdPagamentoCNPq;
    protected Integer somatorioMesesReceberBruto;
    protected Integer somatorioMesesReceberMesmoPeriodoBolsaAlteracao;
    protected Integer somatorioMesesReceberMenosMesmaVigencia;
    protected Integer totalDePagamentosBruto;
    protected Integer totalDePagamentosMaisMesesaReceberCalculado;
    protected Integer maiorTempoDeDuracaoMaximaPossivel;
    @XmlElement(name = "qtdMesesDisponiveisCapes_MaiorTempoMenosTotalCalculado")
    protected Integer qtdMesesDisponiveisCapesMaiorTempoMenosTotalCalculado;
    protected Integer qtdPagamentosRecebidosMesmaVigencia;
    protected Integer qtdPagamentosRecebidosProcesso;
    protected Integer qtdMesesLicencaProcesso;
    protected Integer menorValorMesesCapesOuEdital;
    protected Boolean isBolsaAlteracaoContidaEmBolsaAtivaDeMaiorVigencia;

    /**
     * Gets the value of the bancoDeDados property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getBancoDeDados() {
        return bancoDeDados;
    }

    /**
     * Sets the value of the bancoDeDados property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setBancoDeDados(String value) {
        this.bancoDeDados = value;
    }

    /**
     * Gets the value of the isBolsaAlteracaoDetectada property.
     * 
     * @return
     *     possible object is
     *     {@link Boolean }
     *     
     */
    public Boolean isIsBolsaAlteracaoDetectada() {
        return isBolsaAlteracaoDetectada;
    }

    /**
     * Sets the value of the isBolsaAlteracaoDetectada property.
     * 
     * @param value
     *     allowed object is
     *     {@link Boolean }
     *     
     */
    public void setIsBolsaAlteracaoDetectada(Boolean value) {
        this.isBolsaAlteracaoDetectada = value;
    }

    /**
     * Gets the value of the tempoMaximoGrupo property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getTempoMaximoGrupo() {
        return tempoMaximoGrupo;
    }

    /**
     * Sets the value of the tempoMaximoGrupo property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setTempoMaximoGrupo(Integer value) {
        this.tempoMaximoGrupo = value;
    }

    /**
     * Gets the value of the tempoMaximoModalidade property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getTempoMaximoModalidade() {
        return tempoMaximoModalidade;
    }

    /**
     * Sets the value of the tempoMaximoModalidade property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setTempoMaximoModalidade(Integer value) {
        this.tempoMaximoModalidade = value;
    }

    /**
     * Gets the value of the novabolsaparalela property.
     * 
     * @return
     *     possible object is
     *     {@link Boolean }
     *     
     */
    public Boolean isNOVABOLSAPARALELA() {
        return novabolsaparalela;
    }

    /**
     * Sets the value of the novabolsaparalela property.
     * 
     * @param value
     *     allowed object is
     *     {@link Boolean }
     *     
     */
    public void setNOVABOLSAPARALELA(Boolean value) {
        this.novabolsaparalela = value;
    }

    /**
     * Gets the value of the qtdPagamentoOutro property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getQtdPagamentoOutro() {
        return qtdPagamentoOutro;
    }

    /**
     * Sets the value of the qtdPagamentoOutro property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setQtdPagamentoOutro(Integer value) {
        this.qtdPagamentoOutro = value;
    }

    /**
     * Gets the value of the qtdPagamentoMesmo property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getQtdPagamentoMesmo() {
        return qtdPagamentoMesmo;
    }

    /**
     * Sets the value of the qtdPagamentoMesmo property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setQtdPagamentoMesmo(Integer value) {
        this.qtdPagamentoMesmo = value;
    }

    /**
     * Gets the value of the qtdPagamentoCNPq property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getQtdPagamentoCNPq() {
        return qtdPagamentoCNPq;
    }

    /**
     * Sets the value of the qtdPagamentoCNPq property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setQtdPagamentoCNPq(Integer value) {
        this.qtdPagamentoCNPq = value;
    }

    /**
     * Gets the value of the somatorioMesesReceberBruto property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getSomatorioMesesReceberBruto() {
        return somatorioMesesReceberBruto;
    }

    /**
     * Sets the value of the somatorioMesesReceberBruto property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setSomatorioMesesReceberBruto(Integer value) {
        this.somatorioMesesReceberBruto = value;
    }

    /**
     * Gets the value of the somatorioMesesReceberMesmoPeriodoBolsaAlteracao property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getSomatorioMesesReceberMesmoPeriodoBolsaAlteracao() {
        return somatorioMesesReceberMesmoPeriodoBolsaAlteracao;
    }

    /**
     * Sets the value of the somatorioMesesReceberMesmoPeriodoBolsaAlteracao property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setSomatorioMesesReceberMesmoPeriodoBolsaAlteracao(Integer value) {
        this.somatorioMesesReceberMesmoPeriodoBolsaAlteracao = value;
    }

    /**
     * Gets the value of the somatorioMesesReceberMenosMesmaVigencia property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getSomatorioMesesReceberMenosMesmaVigencia() {
        return somatorioMesesReceberMenosMesmaVigencia;
    }

    /**
     * Sets the value of the somatorioMesesReceberMenosMesmaVigencia property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setSomatorioMesesReceberMenosMesmaVigencia(Integer value) {
        this.somatorioMesesReceberMenosMesmaVigencia = value;
    }

    /**
     * Gets the value of the totalDePagamentosBruto property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getTotalDePagamentosBruto() {
        return totalDePagamentosBruto;
    }

    /**
     * Sets the value of the totalDePagamentosBruto property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setTotalDePagamentosBruto(Integer value) {
        this.totalDePagamentosBruto = value;
    }

    /**
     * Gets the value of the totalDePagamentosMaisMesesaReceberCalculado property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getTotalDePagamentosMaisMesesaReceberCalculado() {
        return totalDePagamentosMaisMesesaReceberCalculado;
    }

    /**
     * Sets the value of the totalDePagamentosMaisMesesaReceberCalculado property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setTotalDePagamentosMaisMesesaReceberCalculado(Integer value) {
        this.totalDePagamentosMaisMesesaReceberCalculado = value;
    }

    /**
     * Gets the value of the maiorTempoDeDuracaoMaximaPossivel property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getMaiorTempoDeDuracaoMaximaPossivel() {
        return maiorTempoDeDuracaoMaximaPossivel;
    }

    /**
     * Sets the value of the maiorTempoDeDuracaoMaximaPossivel property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setMaiorTempoDeDuracaoMaximaPossivel(Integer value) {
        this.maiorTempoDeDuracaoMaximaPossivel = value;
    }

    /**
     * Gets the value of the qtdMesesDisponiveisCapesMaiorTempoMenosTotalCalculado property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getQtdMesesDisponiveisCapesMaiorTempoMenosTotalCalculado() {
        return qtdMesesDisponiveisCapesMaiorTempoMenosTotalCalculado;
    }

    /**
     * Sets the value of the qtdMesesDisponiveisCapesMaiorTempoMenosTotalCalculado property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setQtdMesesDisponiveisCapesMaiorTempoMenosTotalCalculado(Integer value) {
        this.qtdMesesDisponiveisCapesMaiorTempoMenosTotalCalculado = value;
    }

    /**
     * Gets the value of the qtdPagamentosRecebidosMesmaVigencia property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getQtdPagamentosRecebidosMesmaVigencia() {
        return qtdPagamentosRecebidosMesmaVigencia;
    }

    /**
     * Sets the value of the qtdPagamentosRecebidosMesmaVigencia property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setQtdPagamentosRecebidosMesmaVigencia(Integer value) {
        this.qtdPagamentosRecebidosMesmaVigencia = value;
    }

    /**
     * Gets the value of the qtdPagamentosRecebidosProcesso property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getQtdPagamentosRecebidosProcesso() {
        return qtdPagamentosRecebidosProcesso;
    }

    /**
     * Sets the value of the qtdPagamentosRecebidosProcesso property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setQtdPagamentosRecebidosProcesso(Integer value) {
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
     * Gets the value of the menorValorMesesCapesOuEdital property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getMenorValorMesesCapesOuEdital() {
        return menorValorMesesCapesOuEdital;
    }

    /**
     * Sets the value of the menorValorMesesCapesOuEdital property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setMenorValorMesesCapesOuEdital(Integer value) {
        this.menorValorMesesCapesOuEdital = value;
    }

    /**
     * Gets the value of the isBolsaAlteracaoContidaEmBolsaAtivaDeMaiorVigencia property.
     * 
     * @return
     *     possible object is
     *     {@link Boolean }
     *     
     */
    public Boolean isIsBolsaAlteracaoContidaEmBolsaAtivaDeMaiorVigencia() {
        return isBolsaAlteracaoContidaEmBolsaAtivaDeMaiorVigencia;
    }

    /**
     * Sets the value of the isBolsaAlteracaoContidaEmBolsaAtivaDeMaiorVigencia property.
     * 
     * @param value
     *     allowed object is
     *     {@link Boolean }
     *     
     */
    public void setIsBolsaAlteracaoContidaEmBolsaAtivaDeMaiorVigencia(Boolean value) {
        this.isBolsaAlteracaoContidaEmBolsaAtivaDeMaiorVigencia = value;
    }

}
