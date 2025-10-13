
package br.gov.capes.scpb.webservice;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for bolsaDeclaratoria complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="bolsaDeclaratoria">
 *   &lt;complexContent>
 *     &lt;extension base="{http://webservice.scpb.capes.gov.br/}abstractBolsaSac">
 *       &lt;sequence>
 *       &lt;/sequence>
 *     &lt;/extension>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "bolsaDeclaratoria", propOrder = {
        "tipoDocumentoAgenciaFomento",
        "documentoAgenciaFomento"
})
public class BolsaDeclaratoria
    extends AbstractBolsaSac
{

    protected String tipoDocumentoAgenciaFomento;
    protected String documentoAgenciaFomento;

    public String getTipoDocumentoAgenciaFomento() { return tipoDocumentoAgenciaFomento; }

    public void setTipoDocumentoAgenciaFomento(String tipoDocumentoAgenciaFomento) {   this.tipoDocumentoAgenciaFomento = tipoDocumentoAgenciaFomento; }

    public String getDocumentoAgenciaFomento() {  return documentoAgenciaFomento;  }

    public void setDocumentoAgenciaFomento(String documentoAgenciaFomento) {   this.documentoAgenciaFomento = documentoAgenciaFomento;  }

}
