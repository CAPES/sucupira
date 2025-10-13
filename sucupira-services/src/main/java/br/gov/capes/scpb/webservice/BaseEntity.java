
package br.gov.capes.scpb.webservice;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlSchemaType;
import javax.xml.bind.annotation.XmlSeeAlso;
import javax.xml.bind.annotation.XmlType;
import javax.xml.datatype.XMLGregorianCalendar;


/**
 * <p>Java class for baseEntity complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="baseEntity">
 *   &lt;complexContent>
 *     &lt;extension base="{http://soap.servico.financeiro.capes.gov.br/}simpleBaseEntity">
 *       &lt;sequence>
 *         &lt;element name="dataUltimaAlteracao" type="{http://www.w3.org/2001/XMLSchema}dateTime" minOccurs="0"/>
 *         &lt;element name="usuarioUltimaAlteracao" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/extension>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "baseEntity", namespace = "http://soap.servico.financeiro.capes.gov.br/", propOrder = {
    "dataUltimaAlteracao",
    "usuarioUltimaAlteracao"
})
@XmlSeeAlso({
    ProgramaCapes.class,
    PagamentoEfetuado.class
})
public abstract class BaseEntity
    extends SimpleBaseEntity
{

    @XmlSchemaType(name = "dateTime")
    protected XMLGregorianCalendar dataUltimaAlteracao;
    protected String usuarioUltimaAlteracao;

    /**
     * Gets the value of the dataUltimaAlteracao property.
     * 
     * @return
     *     possible object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public XMLGregorianCalendar getDataUltimaAlteracao() {
        return dataUltimaAlteracao;
    }

    /**
     * Sets the value of the dataUltimaAlteracao property.
     * 
     * @param value
     *     allowed object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public void setDataUltimaAlteracao(XMLGregorianCalendar value) {
        this.dataUltimaAlteracao = value;
    }

    /**
     * Gets the value of the usuarioUltimaAlteracao property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getUsuarioUltimaAlteracao() {
        return usuarioUltimaAlteracao;
    }

    /**
     * Sets the value of the usuarioUltimaAlteracao property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setUsuarioUltimaAlteracao(String value) {
        this.usuarioUltimaAlteracao = value;
    }

}
