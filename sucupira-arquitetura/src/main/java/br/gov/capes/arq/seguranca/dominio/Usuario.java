package br.gov.capes.arq.seguranca.dominio;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.enterprise.context.SessionScoped;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlTransient;
import javax.xml.bind.annotation.XmlType;

import br.gov.capes.arq.util.ValidatorUtil;

/**
 * <p>Java class for Usuario complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="Usuario">
 *   &lt;complexContent>
 *     &lt;extension base="{http://segurancasicapes.hom.capes.gov.br/seguranca}baseDTO">
 *       &lt;sequence>
 *         &lt;element name="casosUso" minOccurs="0">
 *           &lt;complexType>
 *             &lt;complexContent>
 *               &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *                 &lt;sequence>
 *                   &lt;element name="casoUso" type="{http://dto.webservice.seguranca.capes.gov.br}CasoUso" maxOccurs="unbounded" minOccurs="0"/>
 *                 &lt;/sequence>
 *               &lt;/restriction>
 *             &lt;/complexContent>
 *           &lt;/complexType>
 *         &lt;/element>
 *         &lt;element name="email" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         &lt;element name="filtros" minOccurs="0">
 *           &lt;complexType>
 *             &lt;complexContent>
 *               &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *                 &lt;sequence>
 *                   &lt;element name="filtro" type="{http://dto.webservice.seguranca.capes.gov.br}Filtro" maxOccurs="unbounded" minOccurs="0"/>
 *                 &lt;/sequence>
 *               &lt;/restriction>
 *             &lt;/complexContent>
 *           &lt;/complexType>
 *         &lt;/element>
 *         &lt;element name="grupos" minOccurs="0">
 *           &lt;complexType>
 *             &lt;complexContent>
 *               &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *                 &lt;sequence>
 *                   &lt;element name="grupo" type="{http://dto.webservice.seguranca.capes.gov.br}Grupo" maxOccurs="unbounded" minOccurs="0"/>
 *                 &lt;/sequence>
 *               &lt;/restriction>
 *             &lt;/complexContent>
 *           &lt;/complexType>
 *         &lt;/element>
 *         &lt;element name="id" type="{http://www.w3.org/2001/XMLSchema}long" minOccurs="0"/>
 *         &lt;element name="login" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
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
@XmlType(name = "Usuario", propOrder = {
    "casosUso",
    "email",
    "filtros",
    "grupos",
    "id",
    "login",
    "nome"
})
@SessionScoped
public class Usuario extends Base{
	
	private Usuario.CasosUso casosUso;
	
    private String email;
    
    private Usuario.Filtros filtros;
    
    private Usuario.Grupos grupos;
    
    private Long id;
    
    private String login;
    
    private String nome;
    
    /** Transient que representa as transações */
    @XmlTransient
    private Map<String,Transacao> transacoes;
    
    /** Transient que representa o registro entrada */
    @XmlTransient
    private RegistroEntrada registroEntrada;
    
    /** Transient que representa o usuário logado */
    @XmlTransient
    private Usuario usuarioLogado;
    
    /** Transient que indica se é o acesso público */
    @XmlTransient
    private boolean acessoPublico;
    
    public void organizarTransacoes(){
    	if(transacoes == null)
    		transacoes = new HashMap<String,Transacao>();
    	
    	for(CasoUso caso : casosUso.getCasoUso()){
    		if(caso.getAplicacao().getId() == Aplicacao.SUCUPIRA){
    			for(Transacao trans : caso.getTransacoes().getTransacao()){
    				transacoes.put(trans.getDescricao(), trans);
    			}
    		}
    	}
    }
    
    public Transacao getTransacao(String idTransacao){
    	return transacoes.get(idTransacao);
    }
    
    public boolean isUsuario(){
    	return (transacoes != null && !transacoes.isEmpty());
    }
    
    /**
     * Verifica se o usuário faz parte do grupo
     * 
     * @param idGrupo
     * @return
     */
    public boolean isUsuarioInGrupo(long idGrupo){
    	Grupo g = new Grupo();
    	g.setId(idGrupo);
    	
    	if(!ValidatorUtil.isEmpty(grupos) && !ValidatorUtil.isEmpty(grupos.getGrupo()))
    		if(grupos.getGrupo().contains(g))
    			return true;
    	
    	return false;
    }
    
    public boolean isUsuarioInGrupo(long... idsGrupo){
    	for(long idGrupo : idsGrupo)
    		if(isUsuarioInGrupo(idGrupo))
    			return true;
    	
    	return false;
    }
    
    /**
     * Verifica se o usuário é gerente 
     * 
     * @return
     */
    public boolean isUsuarioGerenteDti(){
    	return isUsuarioInGrupo(Grupo.GERENTE_DTI);
    }
    
    /**
     * Verifica se o usuário é DAV. 
     * 
     * @return
     */
    public boolean isUsuarioDav(){
    	return isUsuarioInGrupo(Grupo.getGrupoDAV());
    }
    
    public void addGrupo(Grupo grupo){
    	getGrupos().getGrupo().add(grupo);
    	
    	if(transacoes == null)
    		transacoes = new HashMap<String,Transacao>();
    	
    	for(Autorizacao aut : grupo.getAutorizacoes().getAutorizacao()){
    		Transacao t = aut.getTransacao();
    		
    		if(t.getCasoUso().getAplicacao().getId() == Aplicacao.SUCUPIRA)
    			transacoes.put(t.getDescricao(),t);
    	}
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
     *         &lt;element name="casoUso" type="{http://dto.webservice.seguranca.capes.gov.br}CasoUso" maxOccurs="unbounded" minOccurs="0"/>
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
        "casoUso"
    })
    public static class CasosUso implements Serializable{

        protected List<CasoUso> casoUso;

        /**
         * Gets the value of the casoUso property.
         * 
         * <p>
         * This accessor method returns a reference to the live list,
         * not a snapshot. Therefore any modification you make to the
         * returned list will be present inside the JAXB object.
         * This is why there is not a <CODE>set</CODE> method for the casoUso property.
         * 
         * <p>
         * For example, to add a new item, do as follows:
         * <pre>
         *    getCasoUso().add(newItem);
         * </pre>
         * 
         * 
         * <p>
         * Objects of the following type(s) are allowed in the list
         * {@link CasoUso }
         * 
         * 
         */
        public List<CasoUso> getCasoUso() {
            if (casoUso == null) {
                casoUso = new ArrayList<CasoUso>();
            }
            return this.casoUso;
        }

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
     *         &lt;element name="filtro" type="{http://dto.webservice.seguranca.capes.gov.br}Filtro" maxOccurs="unbounded" minOccurs="0"/>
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
        "filtro"
    })
    public static class Filtros implements Serializable{

        protected List<Filtro> filtro;

        /**
         * Gets the value of the filtro property.
         * 
         * <p>
         * This accessor method returns a reference to the live list,
         * not a snapshot. Therefore any modification you make to the
         * returned list will be present inside the JAXB object.
         * This is why there is not a <CODE>set</CODE> method for the filtro property.
         * 
         * <p>
         * For example, to add a new item, do as follows:
         * <pre>
         *    getFiltro().add(newItem);
         * </pre>
         * 
         * 
         * <p>
         * Objects of the following type(s) are allowed in the list
         * {@link Filtro }
         * 
         * 
         */
        public List<Filtro> getFiltro() {
            if (filtro == null) {
                filtro = new ArrayList<Filtro>();
            }
            return this.filtro;
        }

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
     *         &lt;element name="grupo" type="{http://dto.webservice.seguranca.capes.gov.br}Grupo" maxOccurs="unbounded" minOccurs="0"/>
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
        "grupo"
    })
    public static class Grupos implements Serializable{

        protected List<Grupo> grupo;

        /**
         * Gets the value of the grupo property.
         * 
         * <p>
         * This accessor method returns a reference to the live list,
         * not a snapshot. Therefore any modification you make to the
         * returned list will be present inside the JAXB object.
         * This is why there is not a <CODE>set</CODE> method for the grupo property.
         * 
         * <p>
         * For example, to add a new item, do as follows:
         * <pre>
         *    getGrupo().add(newItem);
         * </pre>
         * 
         * 
         * <p>
         * Objects of the following type(s) are allowed in the list
         * {@link Grupo }
         * 
         * 
         */
        public List<Grupo> getGrupo() {
            if (grupo == null) {
                grupo = new ArrayList<Grupo>();
            }
            return this.grupo;
        }

    }

	public RegistroEntrada getRegistroEntrada() {
		return registroEntrada;
	}

	public void setRegistroEntrada(RegistroEntrada registroEntrada) {
		this.registroEntrada = registroEntrada;
	}
	
	public boolean isAcessoPublico(){
		return acessoPublico;
	}
	
	public void setAcessoPublico(boolean acessoPublico) {
		this.acessoPublico = acessoPublico;
	}
	
	/**
     * Gets the value of the casosUso property.
     * 
     * @return
     *     possible object is
     *     {@link Usuario.CasosUso }
     *     
     */
    public Usuario.CasosUso getCasosUso() {
        return casosUso;
    }

    /**
     * Sets the value of the casosUso property.
     * 
     * @param value
     *     allowed object is
     *     {@link Usuario.CasosUso }
     *     
     */
    public void setCasosUso(Usuario.CasosUso value) {
        this.casosUso = value;
    }

    /**
     * Gets the value of the email property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the value of the email property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setEmail(String value) {
        this.email = value;
    }

    /**
     * Gets the value of the filtros property.
     * 
     * @return
     *     possible object is
     *     {@link Usuario.Filtros }
     *     
     */
    public Usuario.Filtros getFiltros() {
        return filtros;
    }

    /**
     * Sets the value of the filtros property.
     * 
     * @param value
     *     allowed object is
     *     {@link Usuario.Filtros }
     *     
     */
    public void setFiltros(Usuario.Filtros value) {
        this.filtros = value;
    }

    /**
     * Gets the value of the grupos property.
     * 
     * @return
     *     possible object is
     *     {@link Usuario.Grupos }
     *     
     */
    public Usuario.Grupos getGrupos() {
        return grupos;
    }

    /**
     * Sets the value of the grupos property.
     * 
     * @param value
     *     allowed object is
     *     {@link Usuario.Grupos }
     *     
     */
    public void setGrupos(Usuario.Grupos value) {
        this.grupos = value;
    }

    public Map<String, Transacao> getTransacoes() {
		return transacoes;
	}

	public void setTransacoes(Map<String, Transacao> transacoes) {
		this.transacoes = transacoes;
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
     * Gets the value of the login property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getLogin() {
        return login;
    }

    /**
     * Sets the value of the login property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setLogin(String value) {
        this.login = value;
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

	public Usuario getUsuarioLogado() {
		return usuarioLogado;
	}

	public void setUsuarioLogado(Usuario usuarioLogado) {
		this.usuarioLogado = usuarioLogado;
	}

}