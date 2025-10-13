package br.gov.capes.cadastropessoas.servicos.receita;

import java.io.ByteArrayInputStream;
import java.io.UnsupportedEncodingException;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Unmarshaller;
import javax.xml.transform.Source;
import javax.xml.transform.stream.StreamSource;

/**
 * Responsável pela conversão de dados de pessoa física
 * 
 * @author Caio César
 *
 */
public class PessoaFisicaXmlParser {

    private Unmarshaller unmarshaller;
    
    public PessoaFisicaXmlParser() throws JAXBException {
        JAXBContext jc = JAXBContext.newInstance(RespostaPessoaFisica.class);
        unmarshaller = jc.createUnmarshaller();
    }
    
    public RespostaPessoaFisica parse(String xml) throws JAXBException, UnsupportedEncodingException {
    	xml = xml.replace("<nu_ano_obito_rf></nu_ano_obito_rf>","<nu_ano_obito_rf>0</nu_ano_obito_rf>");
        Source source = new StreamSource(new ByteArrayInputStream(xml.getBytes("UTF-8")));
        RespostaPessoaFisica resposta = (RespostaPessoaFisica) unmarshaller.unmarshal(source, RespostaPessoaFisica.class).getValue();
        return resposta;
    }
}