package br.gov.capes.cadastropessoas.servicos.receita;

import java.io.Serializable;
import java.net.URL;

import javax.inject.Inject;
import javax.xml.namespace.QName;
import javax.xml.soap.MessageFactory;
import javax.xml.soap.SOAPBody;
import javax.xml.soap.SOAPConstants;
import javax.xml.soap.SOAPElement;
import javax.xml.soap.SOAPEnvelope;
import javax.xml.soap.SOAPMessage;
import javax.xml.soap.SOAPPart;
import javax.xml.ws.Dispatch;
import javax.xml.ws.Service;
import javax.xml.ws.soap.SOAPBinding;

import org.w3c.dom.Node;

/**
 * A classe tem por finalidade realizar consultas de pessoas e enderecos no
 * servico da receita
 * 
 * @author Caio César
 * 
 */
public class ServicoConsultaReceita implements Serializable {

	/** Responsável pelas operações de conversão de pessoa jurídica */
	@Inject
	private PessoaJuridicaXmlParser parserPessoaJuridica;
	
	/** Responsável pelas operações de conversão de pessoa física */
	@Inject
	private PessoaFisicaXmlParser parserPessoaFisica;
	
	/** Responsável pelas operações de conversão de Endereço Físico */
	@Inject
	private EnderecoXmlParser parserEndereco;

	/**
	 * Método responsável pela consulta de dados de pessoa física na receita
	 * 
	 * @param cpf
	 * @return
	 * @throws Exception
	 */
	public RespostaPessoaFisica consultaPessoaFisica(String cpf)
			throws Exception {
		RespostaPessoaFisica resposta = null;

		// Caso o parametro esteja setado para nao buscar na receita retorna uma
		// exeção
		QName serviceName = new QName("urn:PessoaFisicaServices",
				"PessoaFisicaServices");
		QName portName = new QName("urn:PessoaFisicaServices",
				"PessoaFisicaServicesPort");

		String wsdl = "http://ws.mec.gov.br/PessoaFisica/wsdl";
		String endpoint = "http://ws.mec.gov.br/PessoaFisica/entrance";

		Service service = Service.create(new URL(wsdl), serviceName);
		service.addPort(portName, SOAPBinding.SOAP11HTTP_BINDING, endpoint);
		Dispatch<SOAPMessage> dispatch = service.createDispatch(portName,
				SOAPMessage.class, Service.Mode.MESSAGE);

		MessageFactory mf = MessageFactory
				.newInstance(SOAPConstants.SOAP_1_1_PROTOCOL);

		SOAPMessage request = mf.createMessage();
		SOAPPart part = request.getSOAPPart();

		SOAPEnvelope env = part.getEnvelope();
		SOAPBody body = env.getBody();

		SOAPElement operation = body
				.addChildElement("solicitarDadosPessoaFisicaPorCpf");
		SOAPElement value = operation.addChildElement("cpf");
		value.addTextNode(cpf);
		request.saveChanges();

		SOAPMessage response = dispatch.invoke(request);

		// a resposta vem partida portanto temos de fazer a junÃ§Ã£o
		StringBuffer buffer = new StringBuffer();
		Node node = response.getSOAPBody().getChildNodes().item(0)
				.getFirstChild().getFirstChild();
		buffer.append(node.getNodeValue());
		node = node.getNextSibling();

		while (node != null) {
			buffer.append(node.getNodeValue());
			node = node.getNextSibling();
		}

		resposta = parserPessoaFisica.parse(buffer.toString());
		if (resposta == null) {
			throw new Exception(
					"Erro durante a requisicao do web service ou durante o parser do XML de resposta (Objeto resposta esta nulo).");
		}

		if (resposta.getPessoa().getErro() != null) {
			throw new Exception(String.format(
					"Erro ao recuperar dados da pessoa no MEC/RF: %1s",
					resposta.getPessoa().getErro()));
		}

		return resposta;

	}
	
	/**
	 * Responsável pela consulta de dados de pessoa jurídica na receita
	 * 
	 * @param cnpj
	 * @return
	 * @throws Exception
	 */
	public RespostaPessoaJuridica consultaPessoaJuridica(String cnpj)
			throws Exception {
		RespostaPessoaJuridica resposta = null;
		// Caso o parametro esteja setado para nao buscar na receita retorna uma
		// exeção
		QName serviceName = new QName("urn:PessoaJuridicaServices",
				"PessoaJuridicaServices");
		QName portName = new QName("urn:PessoaJuridicaServices",
				"PessoaJuridicaServicesPort");

		String wsdl = "http://ws.mec.gov.br/PessoaJuridica/wsdl";
		String endpoint = "http://ws.mec.gov.br/PessoaJuridica/entrance";

		Service service = Service.create(new URL(wsdl), serviceName);
		service.addPort(portName, SOAPBinding.SOAP11HTTP_BINDING, endpoint);
		Dispatch<SOAPMessage> dispatch = service.createDispatch(portName,
				SOAPMessage.class, Service.Mode.MESSAGE);

		MessageFactory mf = MessageFactory
				.newInstance(SOAPConstants.SOAP_1_1_PROTOCOL);

		SOAPMessage request = mf.createMessage();
		SOAPPart part = request.getSOAPPart();

		SOAPEnvelope env = part.getEnvelope();
		SOAPBody body = env.getBody();

		SOAPElement operation = body
				.addChildElement("solicitarDadosPessoaJuridicaPorCnpj");
		SOAPElement value = operation.addChildElement("cnpj");
		value.addTextNode(cnpj);
		request.saveChanges();

		SOAPMessage response = dispatch.invoke(request);

		// a resposta vem partida portanto temos de fazer a junção
		StringBuffer buffer = new StringBuffer();
		Node node = response.getSOAPBody().getChildNodes().item(0)
				.getFirstChild().getFirstChild();
		buffer.append(node.getNodeValue());
		node = node.getNextSibling();

		while (node != null) {
			buffer.append(node.getNodeValue());
			node = node.getNextSibling();
		}

		resposta = parserPessoaJuridica.parse(buffer.toString());
		if (resposta == null) {
			throw new Exception(
					"Erro durante a requisicao do web service ou durante o parser do XML de resposta (Objeto resposta esta nulo).");
		}

		System.out.println(buffer.toString());

		if (resposta.getPessoa().getErro() != null) {
			throw new Exception(String.format(
					"Erro ao recuperar dados da pessoa no MEC/RF: %1s",
					resposta.getPessoa().getErro()));
		}

		return resposta;

	}
	
	/**
	 * Responsável pela consulta de dados de endereço na receita
	 * 
	 * @param cep
	 * @return
	 * @throws Exception
	 */
	public EnderecoFisicoReceita consultaEndereco(String cep) throws Exception {
		EnderecoFisicoReceita resposta = null;

		QName serviceName = new QName("urn:DneServices", "DneServices");
		QName portName = new QName("urn:DneServices", "DneServicesPort");

		String wsdl = "http://ws.mec.gov.br/Dne/wsdl";
		String endpoint = "http://ws.mec.gov.br/Dne/entrance";

		Service service = Service.create(new URL(wsdl), serviceName);
		service.addPort(portName, SOAPBinding.SOAP11HTTP_BINDING, endpoint);
		Dispatch<SOAPMessage> dispatch = service.createDispatch(portName,
				SOAPMessage.class, Service.Mode.MESSAGE);

		MessageFactory mf = MessageFactory
				.newInstance(SOAPConstants.SOAP_1_1_PROTOCOL);

		SOAPMessage request = mf.createMessage();
		SOAPPart part = request.getSOAPPart();

		SOAPEnvelope env = part.getEnvelope();
		SOAPBody body = env.getBody();

		SOAPElement operation = body.addChildElement("lerDNE");
		SOAPElement value = operation.addChildElement("cep");
		value.addTextNode(cep);
		request.saveChanges();

		SOAPMessage response = dispatch.invoke(request);

		// a resposta vem partida portanto temos de fazer a junÃ§Ã£o
		StringBuffer buffer = new StringBuffer();
		Node node = response.getSOAPBody().getChildNodes().item(0)
				.getFirstChild().getFirstChild();
		buffer.append(node.getNodeValue());
		node = node.getNextSibling();

		while (node != null) {
			buffer.append(node.getNodeValue());
			node = node.getNextSibling();
		}

		resposta = parserEndereco.parse(buffer.toString());
		if (resposta == null) {
			throw new Exception(
					"Erro durante a requisicao do web service ou durante o parser do XML de resposta (Objeto resposta esta nulo).");
		}

		return resposta;

	}

}