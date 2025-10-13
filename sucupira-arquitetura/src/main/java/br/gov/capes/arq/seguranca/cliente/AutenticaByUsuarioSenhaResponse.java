package br.gov.capes.arq.seguranca.cliente;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;

import br.gov.capes.arq.seguranca.dominio.Usuario;

/**
 * <p>Java class for autenticaByUsuarioSenhaResponse complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="autenticaByUsuarioSenhaResponse">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="usuario" type="{http://dto.webservice.seguranca.capes.gov.br}Usuario" minOccurs="0"/>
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
@XmlType(name = "autenticaByUsuarioSenhaResponse", propOrder = {
    "usuario"
})
public class AutenticaByUsuarioSenhaResponse {

    private Usuario usuario;

    /**
     * Gets the value of the usuario property.
     * 
     * @return
     *     
     */
    public Usuario getUsuario() {
        return usuario;
    }

    /**
     * Sets the value of the usuario property.
     * 
     * @param value
     *     
     */
    public void setUsuario(Usuario value) {
        this.usuario = value;
    }

}
