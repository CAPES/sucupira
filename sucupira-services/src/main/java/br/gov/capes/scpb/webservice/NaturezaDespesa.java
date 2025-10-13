
package br.gov.capes.scpb.webservice;

import javax.xml.bind.annotation.XmlEnum;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for naturezaDespesa.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * <p>
 * <pre>
 * &lt;simpleType name="naturezaDespesa">
 *   &lt;restriction base="{http://www.w3.org/2001/XMLSchema}string">
 *     &lt;enumeration value="ND_33901801"/>
 *     &lt;enumeration value="ND_33901802"/>
 *     &lt;enumeration value="ND_33901804"/>
 *     &lt;enumeration value="ND_33902001"/>
 *     &lt;enumeration value="ND_44902001"/>
 *     &lt;enumeration value="ND_33904803"/>
 *     &lt;enumeration value="ND_33909218"/>
 *     &lt;enumeration value="ND_33902000"/>
 *   &lt;/restriction>
 * &lt;/simpleType>
 * </pre>
 * 
 */
@XmlType(name = "naturezaDespesa", namespace = "http://soap.servico.financeiro.capes.gov.br/")
@XmlEnum
public enum NaturezaDespesa {

    ND_33901801,
    ND_33901802,
    ND_33901804,
    ND_33902001,
    ND_44902001,
    ND_33904803,
    ND_33909218,
    ND_33902000;

    public String value() {
        return name();
    }

    public static NaturezaDespesa fromValue(String v) {
        return valueOf(v);
    }

}
