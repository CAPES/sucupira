package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.ArrayList;
import java.util.Collection;

import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.EnderecoFisicoDao;
import br.gov.capes.corporativo.dao.EnderecoURLDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.TelefoneDao;
import br.gov.capes.corporativo.dominio.EnderecoURL;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.Telefone;
/**
 * Helper referentes a pessoa
 *  
 * @author igorlinnik
 *
 */
public class PessoaHelper {
	
	/**
	 * Preencher as coleções devido o serviço pessoa: evitar tentativa de deletes
	 * 
	 * @param pessoa
	 */
	public static void preencherColecoesPessoa(Pessoa pessoa) {		
		
		Collection<Telefone> telefones = BeanUtil.getBean(TelefoneDao.class).findTelefonesByPessoa(pessoa.getId());
		Collection<br.gov.capes.corporativo.dominio.EnderecoFisico> enderecos = BeanUtil.getBean(EnderecoFisicoDao.class).findEnderecoFisicoByPessoa(pessoa.getId());
		Collection<EnderecoURL> urls = BeanUtil.getBean(EnderecoURLDao.class).findAllEnderecosByPessoa(pessoa.getId());
		Collection<IdentificadorRegistrado> identificadores = BeanUtil.getBean(IdentificadorRegistradoDao.class).findAllIdentificadores(pessoa.getId());		
		
		
		if(ValidatorUtil.isEmpty(pessoa.getIdentificadoresRegistrados())) {
			pessoa.setIdentificadoresRegistrados(new ArrayList<IdentificadorRegistrado>());
		}
		
		if(ValidatorUtil.isEmpty(pessoa.getTelefones())) {
			pessoa.setTelefones(new ArrayList<Telefone>());
		}
		
		if(ValidatorUtil.isEmpty(pessoa.getEnderecosFisicos())) {
			pessoa.setEnderecosFisicos(new ArrayList<br.gov.capes.corporativo.dominio.EnderecoFisico>());
		}
		
		if(ValidatorUtil.isEmpty(pessoa.getEnderecosURL())) {
			pessoa.setEnderecosURL(new ArrayList<EnderecoURL>());
		}
		
		
		
		for(Telefone tel : telefones) {
			if(!pessoa.getTelefones().contains(tel)) {
				pessoa.getTelefones().add(tel);
			}
		}
		
		
		for(IdentificadorRegistrado i : identificadores) {
			if(!pessoa.getIdentificadoresRegistrados().contains(i)) {
				pessoa.getIdentificadoresRegistrados().add(i);
			}
		}	
		
		for(br.gov.capes.corporativo.dominio.EnderecoFisico end : enderecos) {
			if(!pessoa.getEnderecosFisicos().contains(end)) {
				pessoa.getEnderecosFisicos().add(end);
			}
		}
		
		for(EnderecoURL end : urls) {
			if(! pessoa.getEnderecosURL().contains(end)) {
				pessoa.getEnderecosURL().add(end);
			}
		}
		
		
		if(ValidatorUtil.isEmpty(pessoa.getIdentificadoresRegistrados())) {
			pessoa.setIdentificadoresRegistrados(null);
		}
		
		if(ValidatorUtil.isEmpty(pessoa.getTelefones())) {
			pessoa.setTelefones(null);
		}
		
		if(ValidatorUtil.isEmpty(pessoa.getEnderecosFisicos())) {
			pessoa.setEnderecosFisicos(null);
		}
		
		if(ValidatorUtil.isEmpty(pessoa.getEnderecosURL())) {
			pessoa.setEnderecosURL(null);
		}
		
	}
	

}
