
package br.gov.capes.scpb.webservice;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlSchemaType;
import javax.xml.bind.annotation.XmlType;
import javax.xml.datatype.XMLGregorianCalendar;


/**
 * <p>Java class for bolsaScba complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="bolsaScba">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="canadiaRoutingNumber" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="codigoAba" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="codigoIban" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="codigoSwift" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="codigodAgenciaBrasil" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="contaCorrenteDVBrasil" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="dadosCartao" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="edital" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="idDiscente" type="{http://www.w3.org/2001/XMLSchema}long" minOccurs="0"/>
 *         &lt;element name="idProgramaCapes" type="{http://www.w3.org/2001/XMLSchema}long" minOccurs="0"/>
 *         &lt;element name="iesEstudo" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="inicioBolsa" type="{http://www.w3.org/2001/XMLSchema}dateTime" minOccurs="0"/>
 *         &lt;element name="modalidade" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nomeBancoBrasil" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nomeBancoExterior" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nomeCoordenadorProjeto" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nomeCurso" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nomePPG" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nomeProgramaCapes" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nroBancoExterior" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nroContaCorrenteBrasil" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nroContaExterior" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="numeroAgenciaExterior" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="numeroProcesso" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="programaCapes" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="projeto" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="situacao" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="terminoBolsa" type="{http://www.w3.org/2001/XMLSchema}dateTime" minOccurs="0"/>
 *         &lt;element name="tipoBeneficio" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="tipoSituacaoCartao" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "bolsasScba", propOrder = {
    "canadiaRoutingNumber",
    "codigoAba",
    "codigoIban",
    "codigoSwift",
    "codigodAgenciaBrasil",
    "contaCorrenteDVBrasil",
    "dadosCartao",
    "edital",
    "idDiscente",
    "idProgramaCapes",
    "iesEstudo",
    "inicioBolsa",
    "modalidade",
    "nomeBancoBrasil",
    "nomeBancoExterior",
    "nomeCoordenadorProjeto",
    "nomeCurso",
    "nomePPG",
    "nomeProgramaCapes",
    "nroBancoExterior",
    "nroContaCorrenteBrasil",
    "nroContaExterior",
    "numeroAgenciaExterior",
    "numeroProcesso",
    "programaCapes",
    "projeto",
    "situacao",
    "terminoBolsa",
    "tipoBeneficio",
    "tipoSituacaoCartao",

    "idAgenciaFomento",
    "nomeAgenciaFomento",
    "documentoAgenciaFomento",
    "tipoDocumentoAgenciaFomento"


})
public class BolsaScba {

    protected String canadiaRoutingNumber;
    protected String codigoAba;
    protected String codigoIban;
    protected String codigoSwift;
    protected String codigodAgenciaBrasil;
    protected String contaCorrenteDVBrasil;
    protected String dadosCartao;
    protected String edital;
    protected Long idDiscente;
    protected Long idProgramaCapes;
    protected String iesEstudo;
    @XmlSchemaType(name = "dateTime")
    protected XMLGregorianCalendar inicioBolsa;
    protected String modalidade;
    protected String nomeBancoBrasil;
    protected String nomeBancoExterior;
    protected String nomeCoordenadorProjeto;
    protected String nomeCurso;
    protected String nomePPG;
    protected String nomeProgramaCapes;
    protected String nroBancoExterior;
    protected String nroContaCorrenteBrasil;
    protected String nroContaExterior;
    protected String numeroAgenciaExterior;
    protected String numeroProcesso;
    protected String programaCapes;
    protected String projeto;
    protected String situacao;
    @XmlSchemaType(name = "dateTime")
    protected XMLGregorianCalendar terminoBolsa;
    protected String tipoBeneficio;
    protected String tipoSituacaoCartao;

    protected Long idAgenciaFomento;
    protected String nomeAgenciaFomento;
    protected String documentoAgenciaFomento;
    protected String tipoDocumentoAgenciaFomento;


    /**
     * Gets the value of the canadiaRoutingNumber property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCanadiaRoutingNumber() {
        return canadiaRoutingNumber;
    }

    /**
     * Sets the value of the canadiaRoutingNumber property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCanadiaRoutingNumber(String value) {
        this.canadiaRoutingNumber = value;
    }

    /**
     * Gets the value of the codigoAba property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCodigoAba() {
        return codigoAba;
    }

    /**
     * Sets the value of the codigoAba property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCodigoAba(String value) {
        this.codigoAba = value;
    }

    /**
     * Gets the value of the codigoIban property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCodigoIban() {
        return codigoIban;
    }

    /**
     * Sets the value of the codigoIban property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCodigoIban(String value) {
        this.codigoIban = value;
    }

    /**
     * Gets the value of the codigoSwift property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCodigoSwift() {
        return codigoSwift;
    }

    /**
     * Sets the value of the codigoSwift property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCodigoSwift(String value) {
        this.codigoSwift = value;
    }

    /**
     * Gets the value of the codigodAgenciaBrasil property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCodigodAgenciaBrasil() {
        return codigodAgenciaBrasil;
    }

    /**
     * Sets the value of the codigodAgenciaBrasil property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCodigodAgenciaBrasil(String value) {
        this.codigodAgenciaBrasil = value;
    }

    /**
     * Gets the value of the contaCorrenteDVBrasil property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getContaCorrenteDVBrasil() {
        return contaCorrenteDVBrasil;
    }

    /**
     * Sets the value of the contaCorrenteDVBrasil property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setContaCorrenteDVBrasil(String value) {
        this.contaCorrenteDVBrasil = value;
    }

    /**
     * Gets the value of the dadosCartao property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDadosCartao() {
        return dadosCartao;
    }

    /**
     * Sets the value of the dadosCartao property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDadosCartao(String value) {
        this.dadosCartao = value;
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
     * Gets the value of the nomeBancoBrasil property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNomeBancoBrasil() {
        return nomeBancoBrasil;
    }

    /**
     * Sets the value of the nomeBancoBrasil property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNomeBancoBrasil(String value) {
        this.nomeBancoBrasil = value;
    }

    /**
     * Gets the value of the nomeBancoExterior property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNomeBancoExterior() {
        return nomeBancoExterior;
    }

    /**
     * Sets the value of the nomeBancoExterior property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNomeBancoExterior(String value) {
        this.nomeBancoExterior = value;
    }

    /**
     * Gets the value of the nomeCoordenadorProjeto property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNomeCoordenadorProjeto() {
        return nomeCoordenadorProjeto;
    }

    /**
     * Sets the value of the nomeCoordenadorProjeto property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNomeCoordenadorProjeto(String value) {
        this.nomeCoordenadorProjeto = value;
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
     * Gets the value of the nroBancoExterior property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNroBancoExterior() {
        return nroBancoExterior;
    }

    /**
     * Sets the value of the nroBancoExterior property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNroBancoExterior(String value) {
        this.nroBancoExterior = value;
    }

    /**
     * Gets the value of the nroContaCorrenteBrasil property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNroContaCorrenteBrasil() {
        return nroContaCorrenteBrasil;
    }

    /**
     * Sets the value of the nroContaCorrenteBrasil property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNroContaCorrenteBrasil(String value) {
        this.nroContaCorrenteBrasil = value;
    }

    /**
     * Gets the value of the nroContaExterior property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNroContaExterior() {
        return nroContaExterior;
    }

    /**
     * Sets the value of the nroContaExterior property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNroContaExterior(String value) {
        this.nroContaExterior = value;
    }

    /**
     * Gets the value of the numeroAgenciaExterior property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNumeroAgenciaExterior() {
        return numeroAgenciaExterior;
    }

    /**
     * Sets the value of the numeroAgenciaExterior property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNumeroAgenciaExterior(String value) {
        this.numeroAgenciaExterior = value;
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
     * Gets the value of the projeto property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getProjeto() {
        return projeto;
    }

    /**
     * Sets the value of the projeto property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setProjeto(String value) {
        this.projeto = value;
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
     * Gets the value of the terminoBolsa property.
     * 
     * @return
     *     possible object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public XMLGregorianCalendar getTerminoBolsa() {
        return terminoBolsa;
    }

    /**
     * Sets the value of the terminoBolsa property.
     * 
     * @param value
     *     allowed object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public void setTerminoBolsa(XMLGregorianCalendar value) {
        this.terminoBolsa = value;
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
     * Gets the value of the tipoSituacaoCartao property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getTipoSituacaoCartao() {
        return tipoSituacaoCartao;
    }

    /**
     * Sets the value of the tipoSituacaoCartao property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setTipoSituacaoCartao(String value) {
        this.tipoSituacaoCartao = value;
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

    public String getDocumentoAgenciaFomento() {
        return documentoAgenciaFomento;
    }

    public void setDocumentoAgenciaFomento(String documentoAgenciaFomento) {
        this.documentoAgenciaFomento = documentoAgenciaFomento;
    }

    public String getTipoDocumentoAgenciaFomento() {
        return tipoDocumentoAgenciaFomento;
    }

    public void setTipoDocumentoAgenciaFomento(String tipoDocumentoAgenciaFomento) {
        this.tipoDocumentoAgenciaFomento = tipoDocumentoAgenciaFomento;
    }
}
