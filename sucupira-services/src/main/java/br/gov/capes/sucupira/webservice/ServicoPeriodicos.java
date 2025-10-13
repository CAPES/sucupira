package br.gov.capes.sucupira.webservice;

import java.io.IOException;
import java.io.InputStream;
import java.net.CookieHandler;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.RequestScoped;
import javax.inject.Named;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.Unmarshaller;

import org.apache.commons.io.IOUtils;

import br.gov.capes.arq.jsf.AbstractMBean;
import br.gov.capes.sucupira.webservice.qualis.dominio.ListaTargets;
import br.gov.capes.sucupira.webservice.qualis.dominio.Target;

/**
 * Usa os servicos para periódicos
 * 
 * @author Rafael Amorim, Thalisson Muriel
 *
 */
@Named
@RequestScoped
public class ServicoPeriodicos extends AbstractMBean{
	
	private final static String SERVICE = "@SERVICE";
	
	private final static String IDENTIFICADOR = "@IDENTIFICADOR";
	
	private final static String URL_SERVICE = "http://www.periodicos.capes.gov.br/mobile/PortalApi?serviceName=" + SERVICE + "&query=" + IDENTIFICADOR + "&freeAccess=0";
	
	/**
	 * Retorna a URL do serviço que deseja-se utilizar.
	 * 
	 * @param service
	 * @param identificador
	 * @return
	 */
	private String getUrlServico(String service, String identificador){
		String urlService = URL_SERVICE;
		
		urlService = urlService.replace(SERVICE, service);
		urlService = urlService.replace(IDENTIFICADOR, identificador);
		
		return urlService;
	}
	
	/**
	 * Retorna o conteúdo da página xml do serviço.
	 * 
	 * @param service
	 * @param identificador
	 * @return
	 * @throws IOException
	 */
	private InputStream getConteudoXML(String service, String identificador) throws IOException{
		CookieHandler.setDefault(new CookieManager(null, CookiePolicy.ACCEPT_ALL));
		
		URL url = new URL(getUrlServico(service, identificador));
		
		HttpURLConnection connection = (HttpURLConnection)url.openConnection();
		
		return connection.getInputStream();
	}
	
	/**
	 * Busca o título principal do veículo de acordo com seu identificador.
	 * 
	 * @param identificador
	 * @return
	 * @throws Exception
	 */
	public String buscarTitulo(String identificador) throws Exception{
		/** Aqui começa a extração dos dados do xml */
		String titulo = "";
		String xml = IOUtils.toString(getConteudoXML("findAllObjectTitlesByIdentifier", identificador),"ISO-8859-1");
		if (xml.indexOf("<value>") > 0 && xml.indexOf("</value>") > 0){
			int inicio = xml.indexOf("<value>") + 7;
			int fim = xml.indexOf("</value>");
			titulo = xml.substring(inicio, fim);
		}
		
		return titulo;
	}
	
	/**
	 * Busca os títulos alternativos de um veículo de acordo com seu identificador.
	 * 
	 * @param identificador
	 * @return
	 * @throws IOException
	 */
	public List<String> buscarTitulosAlternativos(String identificador) throws IOException{
		/** Aqui começa a extração dos dados do xml */
		String titulo = "";
		List<String> titulos = new ArrayList<String>();
		String xml = IOUtils.toString(getConteudoXML("findAllObjectTitlesByIdentifier", identificador),"ISO-8859-1");
		
		int i = 0;
		if (xml.indexOf("<value>") > 0){
			i = xml.indexOf("</value>");
			while (i > 0){
				i = xml.indexOf("<value>", i);
				if (xml.indexOf("<value>", i) > 0 && i > 0){
					int inicio = xml.indexOf("<value>", i) + 7;
					int fim = xml.indexOf("</value>", i);
					titulo = xml.substring(inicio, fim);
					titulo = titulo.replaceAll("amp;", "");
					if (titulo != null && !titulo.equals(""));
						titulos.add(titulo);
					i++;
				}
			}
		}
		
		return titulos;
	}
	
	/**
	 * Recupera os targets de acordo com o identificador do veículo.
	 * 
	 * @param identificador
	 * @return
	 * @throws Exception
	 */
	public List<Target> buscaTargetsByIdentificador(String identificador) throws Exception{
		JAXBContext jc = JAXBContext.newInstance("br.gov.capes.sucupira.webservice.qualis.dominio");
		Unmarshaller u = jc.createUnmarshaller();
		
		ListaTargets root = (ListaTargets)u.unmarshal(getConteudoXML("findDocumentTargetsByIssn", identificador));
		
		if(root == null)
			return new ArrayList<Target>();
		
		return root.getTargets();
	}
	
}