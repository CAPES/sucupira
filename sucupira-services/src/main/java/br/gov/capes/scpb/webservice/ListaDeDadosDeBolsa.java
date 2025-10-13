
package br.gov.capes.scpb.webservice;

import java.util.ArrayList;
import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for listaDeDadosDeBolsa complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="listaDeDadosDeBolsa">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="dadosBolsa" type="{http://webservice.scpb.capes.gov.br/}dadosBolsa" maxOccurs="unbounded" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "listaDeDadosDeBolsa", propOrder = {
    "dadosBolsa"
})
public class ListaDeDadosDeBolsa {

    @XmlElement(nillable = true)
    protected List<DadosBolsa> dadosBolsa;

    /**
     * Gets the value of the dadosBolsa property.
     * 
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the dadosBolsa property.
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getDadosBolsa().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link DadosBolsa }
     * 
     * 
     */
    public List<DadosBolsa> getDadosBolsa() {
        if (dadosBolsa == null) {
            dadosBolsa = new ArrayList<DadosBolsa>();
        }
        return this.dadosBolsa;
    }

}
