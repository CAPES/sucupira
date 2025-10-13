
package br.gov.capes.scpb.webservice;

import javax.xml.bind.annotation.XmlEnum;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for tipoDespesa.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * <p>
 * <pre>
 * &lt;simpleType name="tipoDespesa">
 *   &lt;restriction base="{http://www.w3.org/2001/XMLSchema}string">
 *     &lt;enumeration value="INVALIDO"/>
 *     &lt;enumeration value="AUXPE"/>
 *     &lt;enumeration value="BOLSA_EXTERIOR"/>
 *     &lt;enumeration value="BPI"/>
 *     &lt;enumeration value="SOLICITACAO_CARTAO_BENEFICIO"/>
 *     &lt;enumeration value="PAGAMENTO_CARTAO_BENEFICIO"/>
 *     &lt;enumeration value="BLOQUEIO_CARTAO_BENEFICIO"/>
 *     &lt;enumeration value="PAGAMENTO_AAE"/>
 *     &lt;enumeration value="PAGAMENTO_BOLSA_EXTERIOR_CONTA_PAIS"/>
 *     &lt;enumeration value="SOLICITACAO_CARTAO_BOLSA_EXTERIOR"/>
 *     &lt;enumeration value="CARGA_CARTAO_BOLSA_EXTERIOR"/>
 *     &lt;enumeration value="ALTERACAO_CARTAO_BENEFICIO"/>
 *     &lt;enumeration value="SOLICITACAO_CARTAO_PESQUISADOR"/>
 *     &lt;enumeration value="PAGAMENTO_BOLSA_EXTERIOR_EM_REAIS"/>
 *     &lt;enumeration value="CANCELAMENTO_CARTAO_BOLSA_EXTERIOR"/>
 *     &lt;enumeration value="ALTERACAO_PROCESSO_CARTAO_EXTERIOR"/>
 *     &lt;enumeration value="BAIXAR_AUXPE"/>
 *     &lt;enumeration value="EMPENHO_CARTAO_PESQUISADOR"/>
 *     &lt;enumeration value="PAGAMENTO_CARTAO_PESQUISADOR"/>
 *     &lt;enumeration value="PAGAMENTO_PENSAO_ALIMENTICIA"/>
 *     &lt;enumeration value="OBP"/>
 *     &lt;enumeration value="ANULACAO_EMPENHO_CARTAO_PESQUISADOR"/>
 *     &lt;enumeration value="PAGAMENTO_INVOICE"/>
 *   &lt;/restriction>
 * &lt;/simpleType>
 * </pre>
 * 
 */
@XmlType(name = "tipoDespesa", namespace = "http://soap.servico.financeiro.capes.gov.br/")
@XmlEnum
public enum TipoDespesa {

    INVALIDO,
    AUXPE,
    BOLSA_EXTERIOR,
    BPI,
    SOLICITACAO_CARTAO_BENEFICIO,
    PAGAMENTO_CARTAO_BENEFICIO,
    BLOQUEIO_CARTAO_BENEFICIO,
    PAGAMENTO_AAE,
    PAGAMENTO_BOLSA_EXTERIOR_CONTA_PAIS,
    SOLICITACAO_CARTAO_BOLSA_EXTERIOR,
    CARGA_CARTAO_BOLSA_EXTERIOR,
    ALTERACAO_CARTAO_BENEFICIO,
    SOLICITACAO_CARTAO_PESQUISADOR,
    PAGAMENTO_BOLSA_EXTERIOR_EM_REAIS,
    CANCELAMENTO_CARTAO_BOLSA_EXTERIOR,
    ALTERACAO_PROCESSO_CARTAO_EXTERIOR,
    BAIXAR_AUXPE,
    EMPENHO_CARTAO_PESQUISADOR,
    PAGAMENTO_CARTAO_PESQUISADOR,
    PAGAMENTO_PENSAO_ALIMENTICIA,
    OBP,
    ANULACAO_EMPENHO_CARTAO_PESQUISADOR,
    PAGAMENTO_INVOICE;

    public String value() {
        return name();
    }

    public static TipoDespesa fromValue(String v) {
        return valueOf(v);
    }

}
