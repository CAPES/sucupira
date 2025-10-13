package br.gov.capes.sucupira.webservice.lattes.curriculo;

import java.util.Date;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import br.gov.capes.arq.util.CalendarUtil;

/**
 * 
 * @author Thalisson Muriel
 *
 */
public class CvLattesHandler extends DefaultHandler{
	
	private Date dataAtualizacao = null;
	
	@Override
	public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException{
		if(qName.equalsIgnoreCase("CURRICULO-VITAE")){
			String data = attributes.getValue("DATA-ATUALIZACAO");
			dataAtualizacao = CalendarUtil.criarData(data);
		}
	}
	
	public Date getDataAtualizacao() {
		return dataAtualizacao;
	}
	
}