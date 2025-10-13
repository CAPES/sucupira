
package br.gov.capes.scpb.webservice;

import javax.xml.bind.annotation.XmlEnum;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for siglaSistemaENUM.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * <p>
 * <pre>
 * &lt;simpleType name="siglaSistemaENUM">
 *   &lt;restriction base="{http://www.w3.org/2001/XMLSchema}string">
 *     &lt;enumeration value="SCBA"/>
 *     &lt;enumeration value="SAC"/>
 *     &lt;enumeration value="SGB"/>
 *     &lt;enumeration value="EXTERIOR_LEGADO"/>
 *     &lt;enumeration value="CNPQ"/>
 *   &lt;/restriction>
 * &lt;/simpleType>
 * </pre>
 * 
 */
@XmlType(name = "siglaSistemaENUM")
@XmlEnum
public enum SiglaSistemaENUM {

    SCBA,
    SAC,
    SGB,
    EXTERIOR_LEGADO,
    CNPQ;

    public String value() {
        return name();
    }

    public static SiglaSistemaENUM fromValue(String v) {
        return valueOf(v);
    }

}
