package br.gov.capes.sucupira.ppgcoleta.relatoriogeral;

import java.io.FileNotFoundException;
import java.util.Date;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;

/**
 * Dados necessários para geração de relatórios contendo a Instituição de Ensino
 * 
 * @author Jusabe Samuel
 *
 */
public class InstituicaoEnsinoRelatorioDto extends AbstractComponentSucupiraReport {

	/** Identificador da entidade */
	public long id;
	
	/** Indica o nome da Instituição de Ensino */
	public String nome;
	
	/** Indica a sigla de nome da Insituição de Ensino */
	public String sigla;
	
	/** Indica o código relacionado a Instituição de Ensino */
	public String codigo;
	
	/** Indica o CEP da Instituição de Ensino */
	public String cep;
	
	/** Indica o logradouro da Instituição de Ensino */
	public String logradouro;
	
	/** Indica o número da Instituição de Ensino */
	public String numero;
	
	/** Indica o complemento de endereço da Instituição de Ensino */
	public String complemento;
	
	/** Indica o bairro da Instituição de Ensino */
	public String bairro;
	
	/** Indica o município da Instituição de Ensino */
	public String municipio;
	
	/** Indica o código de área do fax da Instituição de Ensino */
	public String dddFax;
	
	/** Indica o número de fax da Instituição de Ensino */
	public String numeroFax;
	
	/** Indica o código de área de telefone da Instituição de Ensino */
	public String dddTelefone;
	
	/** Indica o número de telefone da Instituição de Ensino */
	public String numeroTelefone;
	
	/** Indica o ramal da Instituição de Ensino */
	public String ramal;
	
	/** Indica o endereço eletrônico referente a Instituição de Ensino */
	public String url;
	
	/** Indica o email referente a Instituição de Ensino */
	public String email;
	
	public Date dtInicioVigencia;
	
	public Date dtFimVigencia;
	
	/**
	 * Retorna o nome e a silga do nome da Instituição de Ensino 
	 * 
	 * @return
	 */
	public String getNomeSigla(){
		return nome.trim() + " (" + sigla + ")";
	}
	
	/**
	 * Retorna o número de Fax da Instituição de Ensino
	 * 
	 * @return
	 */
	public String getDsFax() {
		return "("+(dddFax != null ? dddFax : "")+") " + (numeroFax != null ? numeroFax : ""); 
	}
	
	/**
	 * Retorna o número de telefone da Instituição de Ensino
	 * 
	 * @return
	 */
	public String getDsTelefone() {
		return "("+dddTelefone+") " + numeroTelefone; 
	}

	public String getNome() {
		return nome;
	}

	public String getSigla() {
		return sigla;
	}

	public String getCodigo() {
		return codigo;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		
		addTituloTopico("Instituição de Ensino: "+ getNomeSigla());
		addTextoLabelConteudo(new String[]{"Data de Início", "Data de Fim"}, new Object[]{dtInicioVigencia, dtFimVigencia});
		addTextoLabelConteudo("CEP", cep);
		addTextoLabelConteudo("Logradouro", logradouro);
		addTextoLabelConteudo("Número", numero);
		
		addTextoLabelConteudo("Complemento", complemento);
		addTextoLabelConteudo("Bairro", bairro);
		addTextoLabelConteudo("Município", municipio);
		addTextoLabelConteudo("Fax", getDsFax());
		addTextoLabelConteudo(new String[]{"Telefone", "Ramal"}, new Object[]{getDsTelefone(), ramal});
		addTextoLabelConteudo("E-mail", email);
		addTextoLabelConteudo("URL", url);
		
		addQuebraLinha();
		
	}
	
	
}
