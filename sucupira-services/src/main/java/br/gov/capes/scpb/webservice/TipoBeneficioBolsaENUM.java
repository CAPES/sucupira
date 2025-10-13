
package br.gov.capes.scpb.webservice;

import javax.xml.bind.annotation.XmlEnum;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for tipoBeneficioBolsaENUM.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * <p>
 * <pre>
 * &lt;simpleType name="tipoBeneficioBolsaENUM">
 *   &lt;restriction base="{http://www.w3.org/2001/XMLSchema}string">
 *     &lt;enumeration value="BOLSA_PAIS"/>
 *     &lt;enumeration value="BOLSA_EXTERIOR"/>
 *   &lt;/restriction>
 * &lt;/simpleType>
 * </pre>
 * 
 */
@XmlType(name = "tipoBeneficioBolsaENUM")
@XmlEnum
public enum TipoBeneficioBolsaENUM {

    BOLSA_PAIS,
    BOLSA_EXTERIOR;

    public String value() {
        return name();
    }

    public static TipoBeneficioBolsaENUM fromValue(String v) {
        return valueOf(v);
    }

}
