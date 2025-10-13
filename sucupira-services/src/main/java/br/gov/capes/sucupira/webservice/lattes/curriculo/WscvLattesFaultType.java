
package br.gov.capes.sucupira.webservice.lattes.curriculo;

import javax.xml.bind.annotation.XmlEnum;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Classe Java de wscvLattesFaultType.
 * 
 * <p>O seguinte fragmento do esquema especifica o conteúdo esperado contido dentro desta classe.
 * <p>
 * <pre>
 * &lt;simpleType name="wscvLattesFaultType">
 *   &lt;restriction base="{http://www.w3.org/2001/XMLSchema}string">
 *     &lt;enumeration value="ERRO"/>
 *     &lt;enumeration value="INFO"/>
 *   &lt;/restriction>
 * &lt;/simpleType>
 * </pre>
 * 
 */
@XmlType(name = "wscvLattesFaultType")
@XmlEnum
public enum WscvLattesFaultType {

    ERRO,
    INFO;

    public String value() {
        return name();
    }

    public static WscvLattesFaultType fromValue(String v) {
        return valueOf(v);
    }

}
