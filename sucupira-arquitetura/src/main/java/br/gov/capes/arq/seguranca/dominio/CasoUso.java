
package br.gov.capes.arq.seguranca.dominio;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for CasoUso complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="CasoUso">
 *   &lt;complexContent>
 *     &lt;extension base="{http://segurancasicapes.hom.capes.gov.br/seguranca}baseDTO">
 *       &lt;sequence>
 *         &lt;element name="aplicacao" type="{http://dto.webservice.seguranca.capes.gov.br}Aplicacao" minOccurs="0"/>
 *         &lt;element name="codigoCasoUso" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="id" type="{http://www.w3.org/2001/XMLSchema}long" minOccurs="0"/>
 *         &lt;element name="nome" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="transacoes" minOccurs="0">
 *           &lt;complexType>
 *             &lt;complexContent>
 *               &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *                 &lt;sequence>
 *                   &lt;element name="transacao" type="{http://dto.webservice.seguranca.capes.gov.br}Transacao" maxOccurs="unbounded" minOccurs="0"/>
 *                 &lt;/sequence>
 *               &lt;/restriction>
 *             &lt;/complexContent>
 *           &lt;/complexType>
 *         &lt;/element>
 *       &lt;/sequence>
 *     &lt;/extension>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "CasoUso", propOrder = {
    "aplicacao",
    "codigoCasoUso",
    "id",
    "nome",
    "transacoes"
})
public class CasoUso
    extends Base
{

	private Aplicacao aplicacao;
	private String codigoCasoUso;
	private Long id;
	private String nome;
	private CasoUso.Transacoes transacoes;

    /**
     * Gets the value of the aplicacao property.
     * 
     * @return
     *     possible object is
     *     {@link Aplicacao }
     *     
     */
    public Aplicacao getAplicacao() {
        return aplicacao;
    }

    /**
     * Sets the value of the aplicacao property.
     * 
     * @param value
     *     allowed object is
     *     {@link Aplicacao }
     *     
     */
    public void setAplicacao(Aplicacao value) {
        this.aplicacao = value;
    }

    /**
     * Gets the value of the codigoCasoUso property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCodigoCasoUso() {
        return codigoCasoUso;
    }

    /**
     * Sets the value of the codigoCasoUso property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCodigoCasoUso(String value) {
        this.codigoCasoUso = value;
    }

    /**
     * Gets the value of the id property.
     * 
     * @return
     *     possible object is
     *     {@link Long }
     *     
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the value of the id property.
     * 
     * @param value
     *     allowed object is
     *     {@link Long }
     *     
     */
    public void setId(Long value) {
        this.id = value;
    }

    /**
     * Gets the value of the nome property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNome() {
        return nome;
    }

    /**
     * Sets the value of the nome property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNome(String value) {
        this.nome = value;
    }

    /**
     * Gets the value of the transacoes property.
     * 
     * @return
     *     possible object is
     *     {@link CasoUso.Transacoes }
     *     
     */
    public CasoUso.Transacoes getTransacoes() {
        return transacoes;
    }

    /**
     * Sets the value of the transacoes property.
     * 
     * @param value
     *     allowed object is
     *     {@link CasoUso.Transacoes }
     *     
     */
    public void setTransacoes(CasoUso.Transacoes value) {
        this.transacoes = value;
    }


    /**
     * <p>Java class for anonymous complex type.
     * 
     * <p>The following schema fragment specifies the expected content contained within this class.
     * 
     * <pre>
     * &lt;complexType>
     *   &lt;complexContent>
     *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
     *       &lt;sequence>
     *         &lt;element name="transacao" type="{http://dto.webservice.seguranca.capes.gov.br}Transacao" maxOccurs="unbounded" minOccurs="0"/>
     *       &lt;/sequence>
     *     &lt;/restriction>
     *   &lt;/complexContent>
     * &lt;/complexType>
     * </pre>
     * 
     * 
     */
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
        "transacao"
    })
    public static class Transacoes implements Serializable{

        protected List<Transacao> transacao;

        /**
         * Gets the value of the transacao property.
         * 
         * <p>
         * This accessor method returns a reference to the live list,
         * not a snapshot. Therefore any modification you make to the
         * returned list will be present inside the JAXB object.
         * This is why there is not a <CODE>set</CODE> method for the transacao property.
         * 
         * <p>
         * For example, to add a new item, do as follows:
         * <pre>
         *    getTransacao().add(newItem);
         * </pre>
         * 
         * 
         * <p>
         * Objects of the following type(s) are allowed in the list
         * {@link Transacao }
         * 
         * 
         */
        public List<Transacao> getTransacao() {
            if (transacao == null) {
                transacao = new ArrayList<Transacao>();
            }
            return this.transacao;
        }

    }

}
