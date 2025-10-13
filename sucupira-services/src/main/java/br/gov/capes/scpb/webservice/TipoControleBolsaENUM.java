
package br.gov.capes.scpb.webservice;

import javax.xml.bind.annotation.XmlEnum;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for tipoControleBolsaENUM.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * <p>
 * <pre>
 * &lt;simpleType name="tipoControleBolsaENUM">
 *   &lt;restriction base="{http://www.w3.org/2001/XMLSchema}string">
 *     &lt;enumeration value="COTA"/>
 *     &lt;enumeration value="PARCELA"/>
 *     &lt;enumeration value="COTA_EMPRESTIMO"/>
 *   &lt;/restriction>
 * &lt;/simpleType>
 * </pre>
 * 
 */
@XmlType(name = "tipoControleBolsaENUM")
@XmlEnum
public enum TipoControleBolsaENUM {

    COTA,
    PARCELA,
    COTA_EMPRESTIMO;

    public String value() {
        return name();
    }

    public static TipoControleBolsaENUM fromValue(String v) {
        return valueOf(v);
    }

}
