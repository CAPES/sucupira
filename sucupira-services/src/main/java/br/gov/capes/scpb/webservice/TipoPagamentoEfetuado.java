
package br.gov.capes.scpb.webservice;

import javax.xml.bind.annotation.XmlEnum;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for tipoPagamentoEfetuado.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * <p>
 * <pre>
 * &lt;simpleType name="tipoPagamentoEfetuado">
 *   &lt;restriction base="{http://www.w3.org/2001/XMLSchema}string">
 *     &lt;enumeration value="PENDENTE"/>
 *     &lt;enumeration value="CANCELADO"/>
 *     &lt;enumeration value="DEVOLVIDO"/>
 *     &lt;enumeration value="ESTORNADO"/>
 *     &lt;enumeration value="DUPLICADO"/>
 *     &lt;enumeration value="EFETIVADO"/>
 *     &lt;enumeration value="PAGAMENTO_REPROCESSADO"/>
 *     &lt;enumeration value="PAGAMENTO_REPROCESSADO_CANCELADO"/>
 *   &lt;/restriction>
 * &lt;/simpleType>
 * </pre>
 * 
 */
@XmlType(name = "tipoPagamentoEfetuado", namespace = "http://soap.servico.financeiro.capes.gov.br/")
@XmlEnum
public enum TipoPagamentoEfetuado {

    PENDENTE,
    CANCELADO,
    DEVOLVIDO,
    ESTORNADO,
    DUPLICADO,
    EFETIVADO,
    PAGAMENTO_REPROCESSADO,
    PAGAMENTO_REPROCESSADO_CANCELADO;

    public String value() {
        return name();
    }

    public static TipoPagamentoEfetuado fromValue(String v) {
        return valueOf(v);
    }

}
