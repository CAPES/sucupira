
package br.gov.capes.scpb.webservice;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for pagamentoEfetuadoDTO complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="pagamentoEfetuadoDTO">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="modalidadeBolsa" type="{http://webservice.scpb.capes.gov.br/}modalidadeBolsaDTO" minOccurs="0"/>
 *         &lt;element name="programaCapes" type="{http://webservice.scpb.capes.gov.br/}programaCapesDTO" minOccurs="0"/>
 *         &lt;element name="quantidadeTotalPagamentos" type="{http://www.w3.org/2001/XMLSchema}int" minOccurs="0"/>
 *         &lt;element name="siglaSistema" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "pagamentoEfetuadoDTO", propOrder = {
    "modalidadeBolsa",
    "programaCapes",
    "quantidadeTotalPagamentos",
    "siglaSistema"
})
public class PagamentoEfetuadoDTO {

    protected ModalidadeBolsaDTO modalidadeBolsa;
    protected ProgramaCapesDTO programaCapes;
    protected Integer quantidadeTotalPagamentos;
    protected String siglaSistema;

    /**
     * Gets the value of the modalidadeBolsa property.
     * 
     * @return
     *     possible object is
     *     {@link ModalidadeBolsaDTO }
     *     
     */
    public ModalidadeBolsaDTO getModalidadeBolsa() {
        return modalidadeBolsa;
    }

    /**
     * Sets the value of the modalidadeBolsa property.
     * 
     * @param value
     *     allowed object is
     *     {@link ModalidadeBolsaDTO }
     *     
     */
    public void setModalidadeBolsa(ModalidadeBolsaDTO value) {
        this.modalidadeBolsa = value;
    }

    /**
     * Gets the value of the programaCapes property.
     * 
     * @return
     *     possible object is
     *     {@link ProgramaCapesDTO }
     *     
     */
    public ProgramaCapesDTO getProgramaCapes() {
        return programaCapes;
    }

    /**
     * Sets the value of the programaCapes property.
     * 
     * @param value
     *     allowed object is
     *     {@link ProgramaCapesDTO }
     *     
     */
    public void setProgramaCapes(ProgramaCapesDTO value) {
        this.programaCapes = value;
    }

    /**
     * Gets the value of the quantidadeTotalPagamentos property.
     * 
     * @return
     *     possible object is
     *     {@link Integer }
     *     
     */
    public Integer getQuantidadeTotalPagamentos() {
        return quantidadeTotalPagamentos;
    }

    /**
     * Sets the value of the quantidadeTotalPagamentos property.
     * 
     * @param value
     *     allowed object is
     *     {@link Integer }
     *     
     */
    public void setQuantidadeTotalPagamentos(Integer value) {
        this.quantidadeTotalPagamentos = value;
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

}
