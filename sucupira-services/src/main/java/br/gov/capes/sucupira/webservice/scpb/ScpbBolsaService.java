package br.gov.capes.sucupira.webservice.scpb;

import java.io.IOException;
import java.io.Serializable;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import java.util.List;

import javax.inject.Named;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import javax.xml.bind.Unmarshaller;
import javax.xml.namespace.QName;
import javax.xml.soap.Detail;
import javax.xml.soap.MessageFactory;
import javax.xml.soap.SOAPBody;
import javax.xml.soap.SOAPConnection;
import javax.xml.soap.SOAPConnectionFactory;
import javax.xml.soap.SOAPConstants;
import javax.xml.soap.SOAPEnvelope;
import javax.xml.soap.SOAPException;
import javax.xml.soap.SOAPFault;
import javax.xml.soap.SOAPMessage;
import javax.xml.soap.SOAPPart;
import javax.xml.ws.Dispatch;
import javax.xml.ws.Service;
import javax.xml.ws.soap.SOAPBinding;

import org.apache.commons.lang.RandomStringUtils;
import org.apache.cxf.Bus;
import org.apache.cxf.BusFactory;
import org.apache.cxf.transport.http.HTTPConduit;
import org.apache.cxf.transport.http.HTTPConduitConfigurer;
import org.apache.cxf.transports.http.configuration.HTTPClientPolicy;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.scpb.webservice.BuscadorException;
import br.gov.capes.scpb.webservice.BuscadorException_Exception;
import br.gov.capes.scpb.webservice.CancelarBolsaDiscente;
import br.gov.capes.scpb.webservice.CancelarBolsaDiscenteResponse;
import br.gov.capes.scpb.webservice.DadosBolsa;
import br.gov.capes.scpb.webservice.DadosPagamento;
import br.gov.capes.scpb.webservice.DiscenteNaoCadastradoException;
import br.gov.capes.scpb.webservice.DiscenteNaoCadastradoException_Exception;
import br.gov.capes.scpb.webservice.DiscenteNaoPosGraduandoException;
import br.gov.capes.scpb.webservice.DiscenteNaoPosGraduandoException_Exception;
import br.gov.capes.scpb.webservice.GetBolsasByIdentificadorRegistrado;
import br.gov.capes.scpb.webservice.GetBolsasByIdentificadorRegistradoEmLote;
import br.gov.capes.scpb.webservice.GetBolsasByIdentificadorRegistradoEmLoteResponse;
import br.gov.capes.scpb.webservice.GetBolsasByIdentificadorRegistradoResponse;
import br.gov.capes.scpb.webservice.GetHistoricoPagamentosByIdentificadorRegistrado;
import br.gov.capes.scpb.webservice.GetHistoricoPagamentosByIdentificadorRegistradoEmLote;
import br.gov.capes.scpb.webservice.GetHistoricoPagamentosByIdentificadorRegistradoEmLoteResponse;
import br.gov.capes.scpb.webservice.GetHistoricoPagamentosByIdentificadorRegistradoResponse;
import br.gov.capes.scpb.webservice.IsSacFechado;
import br.gov.capes.scpb.webservice.IsSacFechadoResponse;
import br.gov.capes.scpb.webservice.ListaDeDadosDeBolsa;
import br.gov.capes.scpb.webservice.ListaDeDadosDePagamentos;
import br.gov.capes.scpb.webservice.ParamBuscador;
import br.gov.capes.scpb.webservice.ParamCancelamentoBolsaDiscente;
import br.gov.capes.scpb.webservice.ParametroInvalidoException;
import br.gov.capes.scpb.webservice.ParametroInvalidoException_Exception;
import br.gov.capes.scpb.webservice.ParametroObrigatorioNaoInformadoException;
import br.gov.capes.scpb.webservice.ParametroObrigatorioNaoInformadoException_Exception;
import br.gov.capes.scpb.webservice.SacFechadoException;
import br.gov.capes.scpb.webservice.SacFechadoException_Exception;
import br.gov.capes.scpb.webservice.ScbaException;
import br.gov.capes.scpb.webservice.ScbaException_Exception;

@Named
public class ScpbBolsaService implements Serializable{
	
	private static final QName SERVICE_NAME = new QName("http://webservice.scpb.capes.gov.br/","BolsasServiceService");
	private static final QName PORT_NAME = new QName("http://webservice.scpb.capes.gov.br/","BolsasService");
	
	/**
     * SOAP 1.1 namespace. 
     */ 
    public static final String SOAP11_URI = "http://schemas.xmlsoap.org/soap/envelope/"; 
 
    /**
     * SOAP 1.1 Server Fault Qname. 
     */ 
    public static final QName SOAP11_SERVER_FAULT_TYPE = new QName(SOAP11_URI, "Server"); 
	
	private String url;
	
	private Bus bus;
	
	/** Timeout das requisições ao serviço de bolsa, em milissegundos */
	private long SOAP_CLIENT_TIMEOUT = 5 * 60 * 1000;
	
	public ScpbBolsaService() {
		this(ParametroHelper.getInstance().getParametro(ParametrosGerais.SCPB_SERVICE_WSDL));
	}
	
	public ScpbBolsaService(String url) {
		this.url = url;
		setSOAPTimeout();
	}
	
	private void setSOAPTimeout() {
		this.bus = BusFactory.getDefaultBus();
		
		final HTTPClientPolicy policy = new HTTPClientPolicy();
		policy.setReceiveTimeout(SOAP_CLIENT_TIMEOUT);
		this.bus.setExtension(new HTTPConduitConfigurer() {
		  public void configure(String name, String address, HTTPConduit conduit) {
		    conduit.setClient(policy);
		  }
		}, HTTPConduitConfigurer.class);
	}
	
	private SOAPMessage callSOAPService(SOAPMessage request, URL endpoint) throws MalformedURLException, SOAPException {
		BusFactory.setThreadDefaultBus(bus);
		SOAPConnection connection = createConnection();
		SOAPMessage soapResponse = connection.call(request, endpoint);
		BusFactory.setThreadDefaultBus(null);
		return soapResponse;
	}
	
	private Dispatch<SOAPMessage> getDispatch(){
		
		Service service = Service.create(SERVICE_NAME);
		service.addPort(PORT_NAME, SOAPBinding.SOAP11HTTP_BINDING, url);		
		return service.createDispatch(PORT_NAME, SOAPMessage.class, Service.Mode.MESSAGE);
	}
	
	private Dispatch<SOAPMessage> getDispatchTimeout(){
		
		Service service = Service.create(SERVICE_NAME);
		service.addPort(PORT_NAME, SOAPBinding.SOAP11HTTP_BINDING, url);		
		Dispatch<SOAPMessage> dispatch = service.createDispatch(PORT_NAME, SOAPMessage.class, Service.Mode.MESSAGE);
		dispatch.getRequestContext().put("javax.xml.ws.client.receiveTimeout", 0);
		
		return dispatch;
	}
	
	private SOAPConnection createConnection(){
		try {
			SOAPConnectionFactory soapConnectionFactory = SOAPConnectionFactory.newInstance();
			return soapConnectionFactory.createConnection();
		} catch (UnsupportedOperationException e) {
			throw new ConfiguracaoAmbienteException("Ocorreu um erro ao tentar estabelecer comunicação com serviço de bolsas.", e.getCause());
		} catch (SOAPException e) {
			throw new ConfiguracaoAmbienteException("Ocorreu um erro ao tentar estabelecer comunicação com serviço de bolsas.", e.getCause());
		}
	}

	private URL getUrl() throws MalformedURLException{
		URL endpoint = new URL(new URL(url),
				          "",
				          new URLStreamHandler() {
				            @Override
				            protected URLConnection openConnection(URL url) throws IOException {
				              URL target = new URL(url.toString());
				              URLConnection connection = target.openConnection();
				              // Obs: setReadTimeout não funciona. Utilizando HTTPClientPolicy no lugar.
				              connection.setReadTimeout(0); // infinito 
				              return(connection);
				            }
				          });
		
		return endpoint;
	}
	
	private SOAPMessage createRequest() {
		try {
			return MessageFactory.newInstance(SOAPConstants.SOAP_1_1_PROTOCOL).createMessage();
		} catch (SOAPException e) {
			throw new ConfiguracaoAmbienteException("Ocorreu um erro ao tentar estabelecer comunicação com serviço de bolsas.", e.getCause());
		}
	}
	
	private SOAPBody getBodyRequest(SOAPMessage request){
		try {
			SOAPPart part = request.getSOAPPart();
			SOAPEnvelope env = part.getEnvelope();
			return env.getBody();
		} catch (SOAPException e) {
			throw new ConfiguracaoAmbienteException("Ocorreu um erro ao tentar estabelecer comunicação com serviço de bolsas.", e.getCause());
		}
	}
	
	private <T> void marshal(SOAPMessage request, T obj){
		
		try {
			JAXBContext context = JAXBContext.newInstance(obj.getClass());
			Marshaller marsheller = context.createMarshaller();
			marsheller.marshal(obj, getBodyRequest(request));
			
			request.saveChanges();
		} catch (JAXBException | SOAPException e) {
			throw new ConfiguracaoAmbienteException("Ocorreu um erro ao transcrever os dados da plataforma para o formato aceito no serviço de bolsas.", e.getCause());
		}
		
	}
	
	private <T> T unmarshal(SOAPMessage response, Class<T> clazz){
		
		try {
			JAXBContext contextResponse = JAXBContext.newInstance(clazz);
			Unmarshaller unmarsheller = contextResponse.createUnmarshaller();
			return (T) unmarsheller.unmarshal(response.getSOAPBody().getFirstChild());
		} catch (JAXBException | SOAPException e) {
			throw new ConfiguracaoAmbienteException("Ocorreu um erro ao interpretar dos dados recebidos do serviço de bolsas.", e.getCause());
		}
	}
	
	private void verificaELancaExcecaoServicoBolsa(SOAPMessage response) throws NegocioException {

		try {
			if (isRetornoErro(response)) {
				SOAPFault fault = response.getSOAPPart().getEnvelope().getBody().getFault();
				if (fault.getDetail() != null){
					
					Exception e = null;
					Detail detail = fault.getDetail();
					
					if (detail.getFirstChild().getLocalName().equals(DiscenteNaoCadastradoException.class.getSimpleName()))
						e = new DiscenteNaoCadastradoException_Exception(fault.getFaultString(),new DiscenteNaoCadastradoException());
					else if (detail.getFirstChild().getLocalName().equals(DiscenteNaoCadastradoException.class.getSimpleName()))
						e = new DiscenteNaoPosGraduandoException_Exception(fault.getFaultString(),new DiscenteNaoPosGraduandoException());
					else if (detail.getFirstChild().getLocalName().equals(ParametroInvalidoException.class.getSimpleName()))
						e = new ParametroInvalidoException_Exception(fault.getFaultString(),new ParametroInvalidoException());
					else if (detail.getFirstChild().getLocalName().equals(SacFechadoException.class.getSimpleName()))
						e = new SacFechadoException_Exception(fault.getFaultString(),new SacFechadoException());
					else if (detail.getFirstChild().getLocalName().equals(ScbaException.class.getSimpleName()))
						e = new ScbaException_Exception(fault.getFaultString(),new ScbaException());
					else if (detail.getFirstChild().getLocalName().equals(BuscadorException.class.getSimpleName()))
						e = new BuscadorException_Exception(fault.getFaultString(),new BuscadorException());
					else if (detail.getFirstChild().getLocalName().equals(ParametroObrigatorioNaoInformadoException.class.getSimpleName()))
						e = new ParametroObrigatorioNaoInformadoException_Exception(fault.getFaultString(),new ParametroObrigatorioNaoInformadoException());
					
					throw new NegocioException(fault.getFaultString(), e);
				}
				throw new NegocioException("Erro ao recuperar dados do serviço de bolsas.");
			} else {
				return;
			}
		} catch (SOAPException e) {
			e.printStackTrace();
			throw new NegocioException("Erro ao recuperar dados do serviço de bolsas.");
		}
	}
	
	private boolean isRetornoErro(SOAPMessage response) throws SOAPException{
		return response.getSOAPPart().getEnvelope().getBody().hasFault();
	}
	
	public boolean isSacFechado(Long idDiscente) throws NegocioException{
		
		SOAPMessage request = createRequest();
		
		IsSacFechado param = new IsSacFechado();
		param.setArg0(idDiscente);
		
		marshal(request, param);

		try {
			SOAPMessage response = callSOAPService(request, getUrl());

			
			verificaELancaExcecaoServicoBolsa(response);
			
			IsSacFechadoResponse responseParam = unmarshal(response, IsSacFechadoResponse.class);
			
			return responseParam.isReturn();
		} catch (MalformedURLException | SOAPException e) {
			throw new NegocioException("Erro ao acessar o serviço de bolsas.",e);
		}
		
	}
	
	public void cancelarBolsaDiscente(ParamCancelamentoBolsaDiscente params) throws NegocioException{
		
		SOAPMessage request = createRequest();
		
		CancelarBolsaDiscente cancela = new CancelarBolsaDiscente();
		cancela.setArg0(params);
		
		marshal(request, cancela);

		try{
			SOAPMessage response = callSOAPService(request, getUrl());

			
			verificaELancaExcecaoServicoBolsa(response);
			
			CancelarBolsaDiscenteResponse responseParam = unmarshal(response, CancelarBolsaDiscenteResponse.class);
		} catch (MalformedURLException | SOAPException e) {
			throw new NegocioException("Erro ao acessar o serviço de bolsas.",e);
		}
	}
	
	public DadosBolsa getBolsasByIdentificadorRegistrado(String identificador) throws NegocioException{
		
		SOAPMessage request = createRequest();
		
		GetBolsasByIdentificadorRegistrado req = new GetBolsasByIdentificadorRegistrado();
		req.setArg0(identificador);
		
		marshal(request, req);

		try{
			SOAPMessage response = callSOAPService(request, getUrl());
			
			verificaELancaExcecaoServicoBolsa(response);

			GetBolsasByIdentificadorRegistradoResponse responseParam = unmarshal(response, GetBolsasByIdentificadorRegistradoResponse.class);
			return responseParam.getReturn();
		} catch (MalformedURLException | SOAPException e) {
			throw new NegocioException("Erro ao acessar o serviço de bolsas.",e);
		}
	}

	public ListaDeDadosDeBolsa getBolsasByIdentificadorRegistrado(List<String> identificadores) throws NegocioException{
		
		SOAPMessage request = createRequest();
		
		GetBolsasByIdentificadorRegistradoEmLote obj = new GetBolsasByIdentificadorRegistradoEmLote();
		obj.setParamBuscador(new ParamBuscador());
		
		String chave = RandomStringUtils.randomAlphanumeric(5);
		obj.getParamBuscador().setSistema("sucupira"+"_"+chave);
		obj.getParamBuscador().setChave(chave);
		obj.getParamBuscador().getIdentificadores().addAll(identificadores);
		
		marshal(request, obj);
		try {
			SOAPMessage response = callSOAPService(request, getUrl());
			
			verificaELancaExcecaoServicoBolsa(response);
			
			GetBolsasByIdentificadorRegistradoEmLoteResponse responseParam = unmarshal(response, GetBolsasByIdentificadorRegistradoEmLoteResponse.class);
			return responseParam.getReturn();
		} catch (MalformedURLException | SOAPException e) {
			throw new NegocioException("Erro ao acessar o serviço de bolsas.",e);
		}
		
	}
	
	public DadosPagamento getHistoricoPagamentosByIdentificadorRegistrado(String identificador) throws NegocioException{
		
		SOAPMessage request = createRequest();
		GetHistoricoPagamentosByIdentificadorRegistrado req = new GetHistoricoPagamentosByIdentificadorRegistrado();
		req.setArg0(identificador);
		
		marshal(request, req);
		
		try{
			SOAPMessage response = callSOAPService(request, getUrl());
			
			verificaELancaExcecaoServicoBolsa(response);
			
			GetHistoricoPagamentosByIdentificadorRegistradoResponse responseParam = unmarshal(response, GetHistoricoPagamentosByIdentificadorRegistradoResponse.class);
			
			return responseParam.getReturn();
		} catch (MalformedURLException | SOAPException e) {
			throw new NegocioException("Erro ao acessar o serviço de bolsas.",e);
		}
	}
	
	public ListaDeDadosDePagamentos getHistoricoPagamentosByIdentificadorRegistrado(List<String> identificadores) throws NegocioException{
		
		SOAPMessage request = createRequest();
		
		GetHistoricoPagamentosByIdentificadorRegistradoEmLote obj = new GetHistoricoPagamentosByIdentificadorRegistradoEmLote();
		obj.setParamBuscador(new ParamBuscador());
		
		String chave = RandomStringUtils.randomAlphanumeric(5);
		obj.getParamBuscador().setSistema("sucupira"+"_"+chave);
		obj.getParamBuscador().setChave(chave);
		obj.getParamBuscador().getIdentificadores().addAll(identificadores);
		
		marshal(request, obj);
		try {
			SOAPMessage response = callSOAPService(request, getUrl());
			
			verificaELancaExcecaoServicoBolsa(response);
			
			GetHistoricoPagamentosByIdentificadorRegistradoEmLoteResponse responseParam = unmarshal(response, GetHistoricoPagamentosByIdentificadorRegistradoEmLoteResponse.class);
			
			return responseParam.getReturn();
		} catch (MalformedURLException | SOAPException e) {
			throw new NegocioException("Erro ao acessar o serviço de bolsas.",e);
		}
	}
}
