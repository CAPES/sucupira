
package br.gov.capes.arq.seguranca.dominio;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;



/**
 * <p>Java class for Grupo complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="Grupo">
 *   &lt;complexContent>
 *     &lt;extension base="{http://segurancasicapes.hom.capes.gov.br/seguranca}baseDTO">
 *       &lt;sequence>
 *         &lt;element name="autorizacoes" minOccurs="0">
 *           &lt;complexType>
 *             &lt;complexContent>
 *               &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *                 &lt;sequence>
 *                   &lt;element name="autorizacao" type="{http://dto.webservice.seguranca.capes.gov.br}Autorizacao" maxOccurs="unbounded" minOccurs="0"/>
 *                 &lt;/sequence>
 *               &lt;/restriction>
 *             &lt;/complexContent>
 *           &lt;/complexType>
 *         &lt;/element>
 *         &lt;element name="id" type="{http://www.w3.org/2001/XMLSchema}long" minOccurs="0"/>
 *         &lt;element name="nome" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *       &lt;/sequence>
 *     &lt;/extension>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "Grupo", propOrder = {
    "autorizacoes",
    "id",
    "nome"
})
public class Grupo extends Base{
	
	/**
	 * Pró-Reitoria
	 */
	public static final long PRO_REITOR = 404;
	
	/*
	 * Coordenadores
	 */
	public static final long COORDENADOR_PROGRAMA = 322;
	public static final long COORDENADOR_PARTICIPANTE_PROGRAMA = 348;
	public static final long COORDENADOR_AREA_AVALIACAO = 401;
	public static final long COORDENADOR_AGENCIA_FOMENTO = 600;
	public static final long COORDENADOR_AREA_AVALIACAO_LEGADO = 372; 
	public static final long COORDENADOR_ADJUNTO = 719;// Grupo inserido para contemplar os coordenadores de área legados que não usam o id definido na implantação do Sucupira.
	
	/**
	 * Gestores
	 */
	public static final long GESTOR_DAV_CGI = 402;
	public static final long GESTOR_DAV_CGAA = 405;
	public static final long GESTOR_DAV_CGPA = 398;
	public static final long GESTOR_CAPES = 419; //Grupo de PRESIDENCIA E DIRETORES definido no segurança
	
	/**
	 * Técnicos
	 */
	public static final long TECNICO_DAV_CGI = 399;
	public static final long TECNICO_DAV_CAA = 403;
	public static final long TECNICO_DAV_CGPA = 400;
	
	/**
	 * Consultores
	 */
	public static final long CONSULTOR_AREA = 13;
	public static final long CONSULTOR_CTC = 4;

	/**
	 * Outros perfis
	 */
	public static final long DIRETOR_AVALIACAO = 407;
	public static final long ADMINISTRADOR = 406;
	public static final long GERENTE_DTI = 464;
	public static final long CAU = 357;
	public static final long[] SECETARIO_PPG= new long[] {1668, 2809, 2111, 1117, 1952};

	
	private Grupo.Autorizacoes autorizacoes;
	private Long id;
	private String nome;
    
    public static long[] getGrupoDAV(){
    	return new long[]{GESTOR_DAV_CGI, TECNICO_DAV_CGI, TECNICO_DAV_CAA, TECNICO_DAV_CGPA,
    			GESTOR_DAV_CGAA, GESTOR_DAV_CGPA, DIRETOR_AVALIACAO, ADMINISTRADOR, GERENTE_DTI};
    }
    
    public static long[] getGestoresDAV(){
    	return new long[]{GESTOR_DAV_CGI, GESTOR_DAV_CGAA, GESTOR_DAV_CGPA};
    }
    
    public static long[] getTecnicosDAV(){
    	return new long[]{TECNICO_DAV_CGI, TECNICO_DAV_CAA, TECNICO_DAV_CGPA};
    }

    /**
     * Gets the value of the autorizacoes property.
     * 
     * @return
     *     possible object is
     *     {@link Grupo.Autorizacoes }
     *     
     */
    public Grupo.Autorizacoes getAutorizacoes() {
        return autorizacoes;
    }

    /**
     * Sets the value of the autorizacoes property.
     * 
     * @param value
     *     allowed object is
     *     {@link Grupo.Autorizacoes }
     *     
     */
    public void setAutorizacoes(Grupo.Autorizacoes value) {
        this.autorizacoes = value;
    }

    /**
     * Gets the value of the id property.
     * 
     * @return
     *     possible object is
     *     {@link Long }
     *     
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the value of the id property.
     * 
     * @param value
     *     allowed object is
     *     {@link Long }
     *     
     */
    public void setId(Long value) {
        this.id = value;
    }

    /**
     * Gets the value of the nome property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNome() {
        return nome;
    }

    /**
     * Sets the value of the nome property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNome(String value) {
        this.nome = value;
    }


    /**
     * <p>Java class for anonymous complex type.
     * 
     * <p>The following schema fragment specifies the expected content contained within this class.
     * 
     * <pre>
     * &lt;complexType>
     *   &lt;complexContent>
     *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
     *       &lt;sequence>
     *         &lt;element name="autorizacao" type="{http://dto.webservice.seguranca.capes.gov.br}Autorizacao" maxOccurs="unbounded" minOccurs="0"/>
     *       &lt;/sequence>
     *     &lt;/restriction>
     *   &lt;/complexContent>
     * &lt;/complexType>
     * </pre>
     * 
     * 
     */
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
        "autorizacao"
    })
    public static class Autorizacoes implements Serializable{

        protected List<Autorizacao> autorizacao;

        /**
         * Gets the value of the autorizacao property.
         * 
         * <p>
         * This accessor method returns a reference to the live list,
         * not a snapshot. Therefore any modification you make to the
         * returned list will be present inside the JAXB object.
         * This is why there is not a <CODE>set</CODE> method for the autorizacao property.
         * 
         * <p>
         * For example, to add a new item, do as follows:
         * <pre>
         *    getAutorizacao().add(newItem);
         * </pre>
         * 
         * 
         * <p>
         * Objects of the following type(s) are allowed in the list
         * {@link Autorizacao }
         * 
         * 
         */
        public List<Autorizacao> getAutorizacao() {
            if (autorizacao == null) {
                autorizacao = new ArrayList<Autorizacao>();
            }
            return this.autorizacao;
        }

    }


	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Grupo other = (Grupo) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

}
