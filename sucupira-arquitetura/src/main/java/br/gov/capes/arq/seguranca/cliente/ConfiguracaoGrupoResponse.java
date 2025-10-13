
package br.gov.capes.arq.seguranca.cliente;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;

import br.gov.capes.arq.seguranca.dominio.Grupo;


/**
 * <p>Java class for configuracaoGrupoResponse complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="configuracaoGrupoResponse">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="grupo" type="{http://dto.webservice.seguranca.capes.gov.br}Grupo" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * @author Mário Melo
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "configuracaoGrupoResponse", propOrder = {
    "grupo"
})
public class ConfiguracaoGrupoResponse {

    private Grupo grupo;

    /**
     * Gets the value of the grupo property.
     * 
     * @return
     *     possible object is
     *     {@link Grupo }
     *     
     */
    public Grupo getGrupo() {
        return grupo;
    }

    /**
     * Sets the value of the grupo property.
     * 
     * @param value
     *     allowed object is
     *     {@link Grupo }
     *     
     */
    public void setGrupo(Grupo value) {
        this.grupo = value;
    }

}
