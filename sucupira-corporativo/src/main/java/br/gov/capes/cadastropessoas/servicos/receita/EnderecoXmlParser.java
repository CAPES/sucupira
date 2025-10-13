package br.gov.capes.cadastropessoas.servicos.receita;

import java.io.ByteArrayInputStream;
import java.io.UnsupportedEncodingException;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Unmarshaller;
import javax.xml.transform.Source;
import javax.xml.transform.stream.StreamSource;

/**
 * Entidade responsável pelas operações de conversão referentes a Endereço Físico
 * 
 * @author Caio César
 *
 */
public class EnderecoXmlParser {

    private Unmarshaller unmarshaller;
    
    public EnderecoXmlParser() throws JAXBException {
        JAXBContext jc = JAXBContext.newInstance(RespostaEnderecoFisico.class);
        unmarshaller = jc.createUnmarshaller();
    }
    
    public EnderecoFisicoReceita parse(String xml) throws JAXBException, UnsupportedEncodingException {
        Source source = new StreamSource(new ByteArrayInputStream(xml.getBytes("UTF-8")));
        RespostaEnderecoFisico resposta = (RespostaEnderecoFisico) unmarshaller.unmarshal(source, RespostaEnderecoFisico.class).getValue();
        return resposta.getEndereco();
    }
}