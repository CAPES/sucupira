package br.gov.capes.sucupira.webservice.qualis.dominio;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "")
@XmlRootElement(name = "target")
public class Target {
	
	@XmlElement(name = "name")
	protected String name;
	
	@XmlElement(name = "publicName")
	protected String publicName;
	
	@XmlElement(name = "serviceId")
	protected String serviceId;
	
	@XmlElement(name = "serviceType")
	protected String serviceType;
	
	@XmlElement(name = "parser")
	protected String parser;
	
	@XmlElement(name = "parseParam")
	protected String parseParam;
	
	@XmlElement(name = "proxy")
	protected String proxy;
	
	@XmlElement(name = "crossref")
	protected String crossref;
	
	@XmlElement(name = "note")
	protected String note;
	
	@XmlElement(name = "authentication")
	protected String authentication;
	
	@XmlElement(name = "charSet")
	protected String charSet;
	
	@XmlElement(name = "displayer")
	protected String displayer;
	
	@XmlElement(name = "targetUrl")
	protected String targetUrl;
	
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getPublicName() {
		return publicName;
	}

	public void setPublicName(String publicName) {
		this.publicName = publicName;
	}

	public String getServiceId() {
		return serviceId;
	}

	public void setServiceId(String serviceId) {
		this.serviceId = serviceId;
	}

	public String getServiceType() {
		return serviceType;
	}

	public void setServiceType(String serviceType) {
		this.serviceType = serviceType;
	}

	public String getParser() {
		return parser;
	}

	public void setParser(String parser) {
		this.parser = parser;
	}

	public String getParseParam() {
		return parseParam;
	}

	public void setParseParam(String parseParam) {
		this.parseParam = parseParam;
	}

	public String getProxy() {
		return proxy;
	}

	public void setProxy(String proxy) {
		this.proxy = proxy;
	}

	public String getCrossref() {
		return crossref;
	}

	public void setCrossref(String crossref) {
		this.crossref = crossref;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public String getAuthentication() {
		return authentication;
	}

	public void setAuthentication(String authentication) {
		this.authentication = authentication;
	}

	public String getCharSet() {
		return charSet;
	}

	public void setCharSet(String charSet) {
		this.charSet = charSet;
	}

	public String getDisplayer() {
		return displayer;
	}

	public void setDisplayer(String displayer) {
		this.displayer = displayer;
	}

	public String getTargetUrl() {
		return targetUrl;
	}

	public void setTargetUrl(String targetUrl) {
		this.targetUrl = targetUrl;
	}
	
}