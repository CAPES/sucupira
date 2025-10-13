
package br.gov.capes.scpb.webservice;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for bolsaExteriorLegado complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="bolsaExteriorLegado">
 *   &lt;complexContent>
 *     &lt;extension base="{http://webservice.scpb.capes.gov.br/}abstractBolsaSac">
 *       &lt;sequence>
 *         &lt;element name="codigoIESEstudo" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="codigoPais" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="codigoPrograma" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="grupoPagamento" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nomePais" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nomePrograma" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="nomeProgramaCapes" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="processo" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="programaCapes" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="tipoBeneficio" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/extension>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "bolsaExteriorLegado", propOrder = {
    "codigoIESEstudo",
    "codigoPais",
    "codigoPrograma",
    "grupoPagamento",
    "nomePais",
    "nomePrograma",
    "nomeProgramaCapes",
    "processo",
    "programaCapes",
    "tipoBeneficio"
})
public class BolsaExteriorLegado
    extends AbstractBolsaSac
{

    protected String codigoIESEstudo;
    protected String codigoPais;
    protected String codigoPrograma;
    protected String grupoPagamento;
    protected String nomePais;
    protected String nomePrograma;
    protected String nomeProgramaCapes;
    protected String processo;
    protected String programaCapes;
    protected String tipoBeneficio;

    /**
     * Gets the value of the codigoIESEstudo property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCodigoIESEstudo() {
        return codigoIESEstudo;
    }

    /**
     * Sets the value of the codigoIESEstudo property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCodigoIESEstudo(String value) {
        this.codigoIESEstudo = value;
    }

    /**
     * Gets the value of the codigoPais property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCodigoPais() {
        return codigoPais;
    }

    /**
     * Sets the value of the codigoPais property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCodigoPais(String value) {
        this.codigoPais = value;
    }

    /**
     * Gets the value of the codigoPrograma property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCodigoPrograma() {
        return codigoPrograma;
    }

    /**
     * Sets the value of the codigoPrograma property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCodigoPrograma(String value) {
        this.codigoPrograma = value;
    }

    /**
     * Gets the value of the grupoPagamento property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getGrupoPagamento() {
        return grupoPagamento;
    }

    /**
     * Sets the value of the grupoPagamento property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setGrupoPagamento(String value) {
        this.grupoPagamento = value;
    }

    /**
     * Gets the value of the nomePais property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNomePais() {
        return nomePais;
    }

    /**
     * Sets the value of the nomePais property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNomePais(String value) {
        this.nomePais = value;
    }

    /**
     * Gets the value of the nomePrograma property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNomePrograma() {
        return nomePrograma;
    }

    /**
     * Sets the value of the nomePrograma property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNomePrograma(String value) {
        this.nomePrograma = value;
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
     * Gets the value of the processo property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getProcesso() {
        return processo;
    }

    /**
     * Sets the value of the processo property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setProcesso(String value) {
        this.processo = value;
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

}
