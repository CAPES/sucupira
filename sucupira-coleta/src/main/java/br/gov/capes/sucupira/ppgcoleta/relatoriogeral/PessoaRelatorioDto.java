package br.gov.capes.sucupira.ppgcoleta.relatoriogeral;

import java.util.Date;

import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;


/**
 * Dados necessários para geração de um relatório contendo pessoa
 * 
 * @author Jusabe Samuel
 *
 */
public abstract class PessoaRelatorioDto extends AbstractComponentSucupiraReport {

	/** Identificador da entidade */
	public long idPessoa;
	
	/** Indica o nome da pessoa */
	public String nome;
	
	/** Indica a nacionalidade */
	public String nacionalidade;
	
	/** Indica o email da pessoa */
	public String email;
	
	/** Indica um endereço eletrônico relacionado a pessoa */
	public String url;
	
	/** Identidicador do tipo de documento */
	public long idTipoDocumento;
	
	/** Indica o tipo de documento relacionado a pessoa */
	public String tipoDocumento;
	
	/** Indica o número de documento */
	public String numeroDocumento;
	
	/** Indica o país relacionado ao documento da pessoa */
	public String paisDocumento;
	
	/** Indica o número do ORCid */
	public String numeroORCid;
	
	/** Início Pessoa Fisica */
	
		/** Indica a abreviatura do nome da pessoa */
		public String abreviatura;
		
		/** Indica o gênero da pessoa */
		public String sexo;
		
		/** Indica a data de nascimento da pessoa */
		public Date dataNascimento;
		
		/** Indica o nível de titulação da pessoa */
		public String nivelTitulacao;
		
		/** Indica a data da titulação da pessoa */
		public Date dataTitulacao;
		
		/** Indica o título da área de conhecimento */
		public String areaConhecimentoTitulo;
		
		/** Indica o país onde foi realizada a titulação */
		public String paisIesTitulo;
		
		/** Indica o nome da Instituição de Ensino onde foi realizada a titulação */
		public String nomeIesTitulo;
		
		/** Indica a sigla do nome da Instituição de Ensino onde foi realizada a titulação */
		public String siglaIesTitulo;
	/** Fim Pessoa jurídica */
		
	/** Início Pessoa jurídica */
		
		/** Indica o status jurídico da pessoa */
		public String statusJuridico;
		
		/** Indica a classe CNAE */
		public String classeCnae;
		
		/** Indica a sub classe CNAE */
		public String subClasseCnae;
		
		/** Indica o tipo de natureza jurídica da pessoa */
		public String tipoNaturezaJuridica;
		
		/** Indica a natureza jurídica */
		public String naturezaJuridica;
	/** Fim Pessoa jurídica */

	/**
	 * Recupera o nome da pessoa
	 * 	
	 * @return
	 */
	public String getNome() {
		return nome;
	}
	
	/**
	 * Recupera o gênero da pessoa
	 * 
	 * @return
	 */
	public String getDsSexo(){
		if(sexo != null){
			if(sexo.trim().equals("M"))
				return "Masculino";
			else if(sexo.trim().equals("F"))
				return "Feminino";
		}
		
		return "Não Informado";
	}
	
}
