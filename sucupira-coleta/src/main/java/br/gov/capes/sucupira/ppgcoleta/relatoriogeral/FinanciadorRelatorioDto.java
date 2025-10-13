package br.gov.capes.sucupira.ppgcoleta.relatoriogeral;

import java.io.FileNotFoundException;
import java.util.Date;
import java.util.List;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;

/**
 * Dados necessários para geração de um relatório contendo financiador
 * 
 * @author Jusabe Samuel
 *
 */
public class FinanciadorRelatorioDto extends PessoaRelatorioDto{

	/** Identificador da entidade */
	public long id;
	
	/** Indica a situação do financiador */
	public String situacao;
	
	/** Indica a natureza de financiamento */
	public String naturezaFinanciamento;
	
	/** Indica o nome do programa de fomento */
	public String nomeProgramaFomento;
	
	public Date dataInicio;
	
	public Date dataFim;
	
	/** Representa os programas de fomento */
	public List<ProgramaFomentoRelatorioDto> programasFomento;
	
	public String tipoDocumento;
	
	public String numeroDocumento;
	
	public String nome;
	
	public long qtdMeses;
	
	/**
	 * Retorna a data de período do financiador
	 * 
	 * @return
	 */
	public String getPeriodo(){
		String retorno = "";
		
		if(dataInicio != null)
			retorno += StringUtil.formataData(dataInicio) + " a ";
		if(dataFim != null)
			retorno += StringUtil.formataData(dataFim);
		
		return retorno;
	}
	
	/**
	 * Retorna o nome do programa de fomento
	 * 
	 * @return
	 */
	public String getNomeAndProgramaFometno() {
		return nome + "- (" + (nomeProgramaFomento != null ? nomeProgramaFomento : "") + ")";
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof FinanciadorRelatorioDto){
			if(this.id != 0)
				return ((FinanciadorRelatorioDto)obj).id == this.id;
		}
		return false;
	}

	public String getNaturezaFinanciamento() {
		return naturezaFinanciamento;
	}

	public String getNomeProgramaFomento() {
		return nomeProgramaFomento;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		
		addTituloTopico("Financiador: "+nome);
		addTextoLabelConteudo(	new String[]{"Tipo do Documento", "Número do Documento"},  
								new Object[]{tipoDocumento, TipoIdentificadorRegistrado.formatarDocumento(numeroDocumento, idTipoDocumento)});
		
		addTextoLabelConteudo("País", nacionalidade);

		if(idTipoDocumento == TipoIdentificadorRegistrado.CNPJ || idTipoDocumento == TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL){
			addTextoLabelConteudo("Status Jurídico", statusJuridico);
			addTextoLabelConteudo("Classe CNAE", classeCnae);
			addTextoLabelConteudo("SubClasse CNAE", subClasseCnae);
			addTextoLabelConteudo("Tipo de Natureza Jurídica", tipoNaturezaJuridica);
			addTextoLabelConteudo("Natureza Jurídica", naturezaJuridica);
		}else{
			addTextoLabelConteudo("Sexo", getDsSexo());
			addTextoLabelConteudo("E-mail", email);
		}
		
		addQuebraLinha();
		addTabela("Programas de Fomento", new String[]{"Nome"}, SucupiraUtil.getLinhasConteudo(new String[]{"nomeSigla"}, programasFomento));
		addQuebraLinha();
		
	}

	public String getTipoDocumento() {
		return tipoDocumento;
	}

	public void setTipoDocumento(String tipoDocumento) {
		this.tipoDocumento = tipoDocumento;
	}

	public String getNumeroDocumento() {
		return numeroDocumento;
	}

	public void setNumeroDocumento(String numeroDocumento) {
		this.numeroDocumento = numeroDocumento;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public long getQtdMeses() {
		return qtdMeses;
	}

	public void setQtdMeses(long qtdMeses) {
		this.qtdMeses = qtdMeses;
	}
}
