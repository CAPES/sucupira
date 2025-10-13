package br.gov.capes.cadastropessoas.servicos.receita;

import java.io.ByteArrayInputStream;
import java.io.UnsupportedEncodingException;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Unmarshaller;
import javax.xml.transform.Source;
import javax.xml.transform.stream.StreamSource;

/**
 * Entidade responsável pelas operações de conversão de dados referente a pessoa Jurídica
 * 
 * @author Caio César
 *
 */
public class PessoaJuridicaXmlParser {

    private Unmarshaller unmarshaller;
    
    public PessoaJuridicaXmlParser() throws JAXBException {
        JAXBContext jc = JAXBContext.newInstance(RespostaPessoaJuridica.class);
        unmarshaller = jc.createUnmarshaller();
    }
    
    public RespostaPessoaJuridica parse(String xml) throws JAXBException, UnsupportedEncodingException {
        Source source = new StreamSource(new ByteArrayInputStream(xml.getBytes("UTF-8")));
        RespostaPessoaJuridica resposta = (RespostaPessoaJuridica) unmarshaller.unmarshal(source, RespostaPessoaJuridica.class).getValue();
        
        return resposta;
    }
    
}