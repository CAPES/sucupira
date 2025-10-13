
package br.gov.capes.arq.seguranca.dominio;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlTransient;
import javax.xml.bind.annotation.XmlType;



/**
 * <p>Java class for Aplicacao complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="Aplicacao">
 *   &lt;complexContent>
 *     &lt;extension base="{http://segurancasicapes.hom.capes.gov.br/seguranca}baseDTO">
 *       &lt;sequence>
 *         &lt;element name="casosUso" minOccurs="0">
 *           &lt;complexType>
 *             &lt;complexContent>
 *               &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *                 &lt;sequence>
 *                   &lt;element name="casoUso" type="{http://dto.webservice.seguranca.capes.gov.br}CasoUso" maxOccurs="unbounded" minOccurs="0"/>
 *                 &lt;/sequence>
 *               &lt;/restriction>
 *             &lt;/complexContent>
 *           &lt;/complexType>
 *         &lt;/element>
 *         &lt;element name="estruturaFiltros" minOccurs="0">
 *           &lt;complexType>
 *             &lt;complexContent>
 *               &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *                 &lt;sequence>
 *                   &lt;element name="estruturaFiltro" type="{http://dto.webservice.seguranca.capes.gov.br}EstruturaFiltro" maxOccurs="unbounded" minOccurs="0"/>
 *                 &lt;/sequence>
 *               &lt;/restriction>
 *             &lt;/complexContent>
 *           &lt;/complexType>
 *         &lt;/element>
 *         &lt;element name="id" type="{http://www.w3.org/2001/XMLSchema}long" minOccurs="0"/>
 *         &lt;element name="nome" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/extension>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "Aplicacao", propOrder = {
    "casosUso",
    "estruturaFiltros",
    "id",
    "nome"
})
public class Aplicacao
    extends Base
{
	@XmlTransient
	public static final long SUCUPIRA = 476;
	
	@XmlTransient
	public static final long MEUS_DADOS = 1029;
	
	private Aplicacao.CasosUso casosUso;
	private Aplicacao.EstruturaFiltros estruturaFiltros;
    private Long id;
    private String nome;

    /**
     * Gets the value of the casosUso property.
     * 
     * @return
     *     possible object is
     *     {@link Aplicacao.CasosUso }
     *     
     */
    public Aplicacao.CasosUso getCasosUso() {
        return casosUso;
    }

    /**
     * Sets the value of the casosUso property.
     * 
     * @param value
     *     allowed object is
     *     {@link Aplicacao.CasosUso }
     *     
     */
    public void setCasosUso(Aplicacao.CasosUso value) {
        this.casosUso = value;
    }

    /**
     * Gets the value of the estruturaFiltros property.
     * 
     * @return
     *     possible object is
     *     {@link Aplicacao.EstruturaFiltros }
     *     
     */
    public Aplicacao.EstruturaFiltros getEstruturaFiltros() {
        return estruturaFiltros;
    }

    /**
     * Sets the value of the estruturaFiltros property.
     * 
     * @param value
     *     allowed object is
     *     {@link Aplicacao.EstruturaFiltros }
     *     
     */
    public void setEstruturaFiltros(Aplicacao.EstruturaFiltros value) {
        this.estruturaFiltros = value;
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
     * <p>Java class for anonymous complex type.
     * 
     * <p>The following schema fragment specifies the expected content contained within this class.
     * 
     * <pre>
     * &lt;complexType>
     *   &lt;complexContent>
     *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
     *       &lt;sequence>
     *         &lt;element name="casoUso" type="{http://dto.webservice.seguranca.capes.gov.br}CasoUso" maxOccurs="unbounded" minOccurs="0"/>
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
        "casoUso"
    })
    public static class CasosUso implements Serializable{

        protected List<CasoUso> casoUso;

        /**
         * Gets the value of the casoUso property.
         * 
         * <p>
         * This accessor method returns a reference to the live list,
         * not a snapshot. Therefore any modification you make to the
         * returned list will be present inside the JAXB object.
         * This is why there is not a <CODE>set</CODE> method for the casoUso property.
         * 
         * <p>
         * For example, to add a new item, do as follows:
         * <pre>
         *    getCasoUso().add(newItem);
         * </pre>
         * 
         * 
         * <p>
         * Objects of the following type(s) are allowed in the list
         * {@link CasoUso }
         * 
         * 
         */
        public List<CasoUso> getCasoUso() {
            if (casoUso == null) {
                casoUso = new ArrayList<CasoUso>();
            }
            return this.casoUso;
        }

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
     *         &lt;element name="estruturaFiltro" type="{http://dto.webservice.seguranca.capes.gov.br}EstruturaFiltro" maxOccurs="unbounded" minOccurs="0"/>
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
        "estruturaFiltro"
    })
    public static class EstruturaFiltros implements Serializable{

        protected List<EstruturaFiltro> estruturaFiltro;

        /**
         * Gets the value of the estruturaFiltro property.
         * 
         * <p>
         * This accessor method returns a reference to the live list,
         * not a snapshot. Therefore any modification you make to the
         * returned list will be present inside the JAXB object.
         * This is why there is not a <CODE>set</CODE> method for the estruturaFiltro property.
         * 
         * <p>
         * For example, to add a new item, do as follows:
         * <pre>
         *    getEstruturaFiltro().add(newItem);
         * </pre>
         * 
         * 
         * <p>
         * Objects of the following type(s) are allowed in the list
         * {@link EstruturaFiltro }
         * 
         * 
         */
        public List<EstruturaFiltro> getEstruturaFiltro() {
            if (estruturaFiltro == null) {
                estruturaFiltro = new ArrayList<EstruturaFiltro>();
            }
            return this.estruturaFiltro;
        }

    }

}
