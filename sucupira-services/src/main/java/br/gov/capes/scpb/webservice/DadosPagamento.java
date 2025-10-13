
package br.gov.capes.scpb.webservice;

import java.util.ArrayList;
import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for dadosPagamento complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="dadosPagamento">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="identificadorDeReferencia" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="pagamentosCnpq" type="{http://webservice.scpb.capes.gov.br/}pagamentoCnpq" maxOccurs="unbounded" minOccurs="0"/>
 *         &lt;element name="pagamentosSac" type="{http://webservice.scpb.capes.gov.br/}pagamentoSac" maxOccurs="unbounded" minOccurs="0"/>
 *         &lt;element name="pagamentosSacExterior" type="{http://webservice.scpb.capes.gov.br/}pagamentoSacExterior" maxOccurs="unbounded" minOccurs="0"/>
 *         &lt;element name="pagamentosSacLegado" type="{http://webservice.scpb.capes.gov.br/}pagamentoSacLegado" maxOccurs="unbounded" minOccurs="0"/>
 *         &lt;element name="pagamentosScba" type="{http://webservice.scpb.capes.gov.br/}pagamentoScba" maxOccurs="unbounded" minOccurs="0"/>
 *         &lt;element name="pagamentosSgbCapes" type="{http://webservice.scpb.capes.gov.br/}pagamentoSgb" maxOccurs="unbounded" minOccurs="0"/>
 *         &lt;element name="pagamentosSgbFnde" type="{http://webservice.scpb.capes.gov.br/}pagamentoSgb" maxOccurs="unbounded" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "dadosPagamento", propOrder = {
    "identificadorDeReferencia",
    "pagamentosCnpq",
    "pagamentosSac",
    "pagamentosSacExterior",
    "pagamentosSacLegado",
    "pagamentosScba",
    "pagamentosSgbCapes",
    "pagamentosSgbFnde"
})
public class DadosPagamento {

    protected String identificadorDeReferencia;
    @XmlElement(nillable = true)
    protected List<PagamentoCnpq> pagamentosCnpq;
    @XmlElement(nillable = true)
    protected List<PagamentoSac> pagamentosSac;
    @XmlElement(nillable = true)
    protected List<PagamentoSacExterior> pagamentosSacExterior;
    @XmlElement(nillable = true)
    protected List<PagamentoSacLegado> pagamentosSacLegado;
    @XmlElement(nillable = true)
    protected List<PagamentoScba> pagamentosScba;
    @XmlElement(nillable = true)
    protected List<PagamentoSgb> pagamentosSgbCapes;
    @XmlElement(nillable = true)
    protected List<PagamentoSgb> pagamentosSgbFnde;

    /**
     * Gets the value of the identificadorDeReferencia property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getIdentificadorDeReferencia() {
        return identificadorDeReferencia;
    }

    /**
     * Sets the value of the identificadorDeReferencia property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setIdentificadorDeReferencia(String value) {
        this.identificadorDeReferencia = value;
    }

    /**
     * Gets the value of the pagamentosCnpq property.
     * 
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the pagamentosCnpq property.
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getPagamentosCnpq().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link PagamentoCnpq }
     * 
     * 
     */
    public List<PagamentoCnpq> getPagamentosCnpq() {
        if (pagamentosCnpq == null) {
            pagamentosCnpq = new ArrayList<PagamentoCnpq>();
        }
        return this.pagamentosCnpq;
    }

    /**
     * Gets the value of the pagamentosSac property.
     * 
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the pagamentosSac property.
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getPagamentosSac().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link PagamentoSac }
     * 
     * 
     */
    public List<PagamentoSac> getPagamentosSac() {
        if (pagamentosSac == null) {
            pagamentosSac = new ArrayList<PagamentoSac>();
        }
        return this.pagamentosSac;
    }

    /**
     * Gets the value of the pagamentosSacExterior property.
     * 
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the pagamentosSacExterior property.
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getPagamentosSacExterior().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link PagamentoSacExterior }
     * 
     * 
     */
    public List<PagamentoSacExterior> getPagamentosSacExterior() {
        if (pagamentosSacExterior == null) {
            pagamentosSacExterior = new ArrayList<PagamentoSacExterior>();
        }
        return this.pagamentosSacExterior;
    }

    /**
     * Gets the value of the pagamentosSacLegado property.
     * 
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the pagamentosSacLegado property.
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getPagamentosSacLegado().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link PagamentoSacLegado }
     * 
     * 
     */
    public List<PagamentoSacLegado> getPagamentosSacLegado() {
        if (pagamentosSacLegado == null) {
            pagamentosSacLegado = new ArrayList<PagamentoSacLegado>();
        }
        return this.pagamentosSacLegado;
    }

    /**
     * Gets the value of the pagamentosScba property.
     * 
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the pagamentosScba property.
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getPagamentosScba().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link PagamentoScba }
     * 
     * 
     */
    public List<PagamentoScba> getPagamentosScba() {
        if (pagamentosScba == null) {
            pagamentosScba = new ArrayList<PagamentoScba>();
        }
        return this.pagamentosScba;
    }

    /**
     * Gets the value of the pagamentosSgbCapes property.
     * 
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the pagamentosSgbCapes property.
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getPagamentosSgbCapes().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link PagamentoSgb }
     * 
     * 
     */
    public List<PagamentoSgb> getPagamentosSgbCapes() {
        if (pagamentosSgbCapes == null) {
            pagamentosSgbCapes = new ArrayList<PagamentoSgb>();
        }
        return this.pagamentosSgbCapes;
    }

    /**
     * Gets the value of the pagamentosSgbFnde property.
     * 
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the pagamentosSgbFnde property.
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getPagamentosSgbFnde().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link PagamentoSgb }
     * 
     * 
     */
    public List<PagamentoSgb> getPagamentosSgbFnde() {
        if (pagamentosSgbFnde == null) {
            pagamentosSgbFnde = new ArrayList<PagamentoSgb>();
        }
        return this.pagamentosSgbFnde;
    }

}
