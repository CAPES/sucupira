
package br.gov.capes.arq.seguranca.dominio;

import java.io.Serializable;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlSeeAlso;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for baseDTO complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="baseDTO">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "baseDTO", namespace = "http://segurancasicapes.hom.capes.gov.br/seguranca")
@XmlSeeAlso({
    Aplicacao.class,
    Usuario.class,
    EstruturaFiltro.class,
    Classe.class,
    Filtro.class,
    Transacao.class,
    Autorizacao.class,
    Grupo.class,
    CasoUso.class
})
public class Base implements Serializable{


}
