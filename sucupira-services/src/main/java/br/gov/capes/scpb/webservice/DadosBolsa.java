
package br.gov.capes.scpb.webservice;

import java.util.ArrayList;
import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElements;
import javax.xml.bind.annotation.XmlType;

import br.gov.capes.arq.util.ValidatorUtil;


/**
 * <p>Java class for dadosBolsa complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="dadosBolsa">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="identificadorDeReferencia" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;choice maxOccurs="unbounded" minOccurs="0">
 *           &lt;element ref="{http://webservice.scpb.capes.gov.br/}bolsaSac"/>
 *           &lt;element name="bolsaSacProjeto" type="{http://webservice.scpb.capes.gov.br/}bolsaSacProjeto"/>
 *           &lt;element name="bolsaSacLegado" type="{http://webservice.scpb.capes.gov.br/}bolsaSacLegado"/>
 *         &lt;/choice>
 *         &lt;element name="bolsasDeclaratorias" type="{http://webservice.scpb.capes.gov.br/}bolsaDeclaratoria" maxOccurs="unbounded" minOccurs="0"/>
 *         &lt;element name="bolsasSacLegado" type="{http://webservice.scpb.capes.gov.br/}bolsaSacLegado" maxOccurs="unbounded" minOccurs="0"/>
 *         &lt;element name="bolsasExteriorLegado" type="{http://webservice.scpb.capes.gov.br/}bolsaExteriorLegado" maxOccurs="unbounded" minOccurs="0"/>
 *         &lt;element name="bolsasSgbCapes" type="{http://webservice.scpb.capes.gov.br/}bolsaSgbCapes" maxOccurs="unbounded" minOccurs="0"/>
 *         &lt;element name="bolsasSgbFnde" type="{http://webservice.scpb.capes.gov.br/}bolsaSgbFnde" maxOccurs="unbounded" minOccurs="0"/>
 *         &lt;element name="bolsasScba" type="{http://webservice.scpb.capes.gov.br/}bolsaScba" maxOccurs="unbounded" minOccurs="0"/>
 *         &lt;element name="bolsasCnpq" type="{http://webservice.scpb.capes.gov.br/}bolsaCnpq" maxOccurs="unbounded" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "dadosBolsa", propOrder = {
    "identificadorDeReferencia",
    "bolsaSac",
    "bolsaSacProjeto",
    "bolsaSacOrBolsaSacProjetoOrBolsaSacLegado",
    "bolsasDeclaratorias",
    "bolsasSacLegado",
    "bolsasExteriorLegado",
    "bolsasSgbCapes",
    "bolsasSgbFnde",
    "bolsasScba",
    "bolsasCnpq"
})
public class DadosBolsa {

    protected String identificadorDeReferencia;
    @XmlElements({
        @XmlElement(name = "bolsaSac", type = BolsaSac.class),
        @XmlElement(name = "bolsaSacProjeto", type = BolsaSacProjeto.class),
        @XmlElement(name = "bolsaSacLegado", type = BolsaSacLegado.class)
    })
    protected List<BolsaSac> bolsaSac;
    @XmlElement(nillable = true)
    protected List<BolsaSacProjeto> bolsaSacProjeto;
    @XmlElement(nillable = true)
    protected List<BolsaSac> bolsaSacOrBolsaSacProjetoOrBolsaSacLegado;
    @XmlElement(nillable = true)
    protected List<BolsaDeclaratoria> bolsasDeclaratorias;
    @XmlElement(nillable = true)
    protected List<BolsaSacLegado> bolsasSacLegado;
    @XmlElement(nillable = true)
    protected List<BolsaExteriorLegado> bolsasExteriorLegado;
    @XmlElement(nillable = true)
    protected List<BolsaSgbCapes> bolsasSgbCapes;
    @XmlElement(nillable = true)
    protected List<BolsaSgbFnde> bolsasSgbFnde;
    @XmlElement(nillable = true)
    protected List<BolsaScba> bolsasScba;
    @XmlElement(nillable = true)
    protected List<BolsaCnpq> bolsasCnpq;

    /**
     * Gets the value of the identificadorDeReferencia property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getIdentificadorDeReferencia() {
        return identificadorDeReferencia;
    }

    /**
     * Sets the value of the identificadorDeReferencia property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setIdentificadorDeReferencia(String value) {
        this.identificadorDeReferencia = value;
    }

    /**
     * Gets the value of the bolsaSacOrBolsaSacProjetoOrBolsaSacLegado property.
     * 
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the bolsaSacOrBolsaSacProjetoOrBolsaSacLegado property.
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getBolsaSacOrBolsaSacProjetoOrBolsaSacLegado().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link BolsaSac }
     * {@link BolsaSacProjeto }
     * {@link BolsaSacLegado }
     * 
     * 
     */
    public List<BolsaSac> getBolsaSacOrBolsaSacProjetoOrBolsaSacLegado() {
        if( ! ValidatorUtil.isEmpty(this.bolsaSacOrBolsaSacProjetoOrBolsaSacLegado)) {
            return this.bolsaSacOrBolsaSacProjetoOrBolsaSacLegado;
        } else {
            bolsaSacOrBolsaSacProjetoOrBolsaSacLegado = new ArrayList<BolsaSac>();
            if(ValidatorUtil.isNotEmpty(getBolsaSac())) {
                bolsaSacOrBolsaSacProjetoOrBolsaSacLegado.addAll(getBolsaSac());
            }
            if(ValidatorUtil.isNotEmpty(getBolsasSacLegado())) {
                for(BolsaSacLegado b : getBolsasSacLegado()) {
                    bolsaSacOrBolsaSacProjetoOrBolsaSacLegado.add(b);
                }
            }
            if(ValidatorUtil.isNotEmpty(getBolsaSacProjeto())) {
                for(BolsaSacProjeto b : getBolsaSacProjeto()) {
                    bolsaSacOrBolsaSacProjetoOrBolsaSacLegado.add(b);
                }
            }
            return bolsaSacOrBolsaSacProjetoOrBolsaSacLegado;
        }
    }

    /**
     * Gets the value of the bolsasDeclaratorias property.
     * 
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the bolsasDeclaratorias property.
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getBolsasDeclaratorias().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link BolsaDeclaratoria }
     * 
     * 
     */
    public List<BolsaDeclaratoria> getBolsasDeclaratorias() {
        if (bolsasDeclaratorias == null) {
            bolsasDeclaratorias = new ArrayList<BolsaDeclaratoria>();
        }
        return this.bolsasDeclaratorias;
    }

    /**
     * Gets the value of the bolsasSacLegado property.
     * 
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the bolsasSacLegado property.
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getBolsasSacLegado().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link BolsaSacLegado }
     * 
     * 
     */
    public List<BolsaSacLegado> getBolsasSacLegado() {
        if (bolsasSacLegado == null) {
            bolsasSacLegado = new ArrayList<BolsaSacLegado>();
        }
        return this.bolsasSacLegado;
    }

    public List<BolsaSacProjeto> getBolsaSacProjeto() {
        if (bolsaSacProjeto == null) {
            bolsaSacProjeto = new ArrayList<BolsaSacProjeto>();
        }
        return this.bolsaSacProjeto;
    }

    /**
     * Gets the value of the bolsasExteriorLegado property.
     * 
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the bolsasExteriorLegado property.
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getBolsasExteriorLegado().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link BolsaExteriorLegado }
     * 
     * 
     */
    public List<BolsaExteriorLegado> getBolsasExteriorLegado() {
        if (bolsasExteriorLegado == null) {
            bolsasExteriorLegado = new ArrayList<BolsaExteriorLegado>();
        }
        return this.bolsasExteriorLegado;
    }

    /**
     * Gets the value of the bolsasSgbCapes property.
     * 
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the bolsasSgbCapes property.
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getBolsasSgbCapes().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link BolsaSgbCapes }
     * 
     * 
     */
    public List<BolsaSgbCapes> getBolsasSgbCapes() {
        if (bolsasSgbCapes == null) {
            bolsasSgbCapes = new ArrayList<BolsaSgbCapes>();
        }
        return this.bolsasSgbCapes;
    }

    /**
     * Gets the value of the bolsasSgbFnde property.
     * 
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the bolsasSgbFnde property.
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getBolsasSgbFnde().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link BolsaSgbFnde }
     * 
     * 
     */
    public List<BolsaSgbFnde> getBolsasSgbFnde() {
        if (bolsasSgbFnde == null) {
            bolsasSgbFnde = new ArrayList<BolsaSgbFnde>();
        }
        return this.bolsasSgbFnde;
    }

    /**
     * Gets the value of the bolsasScba property.
     * 
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the bolsasScba property.
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getBolsasScba().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link BolsaScba }
     * 
     * 
     */
    public List<BolsaScba> getBolsasScba() {
        if (bolsasScba == null) {
            bolsasScba = new ArrayList<BolsaScba>();
        }
        return this.bolsasScba;
    }

    /**
     * Gets the value of the bolsasCnpq property.
     * 
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the bolsasCnpq property.
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getBolsasCnpq().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link BolsaCnpq }
     * 
     * 
     */
    public List<BolsaCnpq> getBolsasCnpq() {
        if (bolsasCnpq == null) {
            bolsasCnpq = new ArrayList<BolsaCnpq>();
        }
        return this.bolsasCnpq;
    }


    public List<BolsaSac> getBolsaSac() {
        if (bolsaSac == null) {
            bolsaSac = new ArrayList<BolsaSac>();
        }
        return bolsaSac;
    }


}
