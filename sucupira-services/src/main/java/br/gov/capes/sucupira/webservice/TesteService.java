package br.gov.capes.sucupira.webservice;

import br.gov.capes.cadastropessoas.ServicoCadastroPessoas;
import br.gov.capes.cadastropessoas.modelo.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;

/**
 * 
 * @author Caio César
 *
 */
public class TesteService {

	/**
	 * @param args
	 */
	public static void main(String[] args) {
		PessoaFisica pessoa = new PessoaFisica();
		pessoa.dtoToDominio((br.gov.capes.cadastropessoas.modelo.PessoaFisica) carregarPessoaFisica("08920424438"));
		

	}

	/**
	 * Método no qual carrega os dados de uma pessoa física
	 * 
	 * @param cpf
	 * @return
	 */
	public static Pessoa carregarPessoaFisica(String cpf){
		ServicoCadastroPessoas servico;
		String pontoEntrada = "http://localhost:8080/cadastropessoas-service/rest";
		System.out.println(pontoEntrada);
		servico = new ServicoCadastroPessoas(pontoEntrada);
		Pessoa p = servico.recuperarPessoaFisicaConsultandoReceita(cpf);
		return p;
	}
}
