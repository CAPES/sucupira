package br.gov.capes.sucupira.coletaonline.relatorios.util;

import java.io.FileNotFoundException;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Armazena os dados gerais de um relatório
 * 
 * @author Jusabe Samuel
 *
 */
public class DadosGeraisRelatorioDTO extends AbstractComponentSucupiraReport {

	public long idPrograma;
	
	public String nomePrograma;
	
	public String codigoPrograma;
	
	public long idIes;
	
	public String nomeIes;
	
	public String siglaIes;
	
	public int ano;
	
	/**
	 * Monta a descrição do programa
	 * @return
	 */
	public String getDescricaoPrograma(){
		String retorno = "";
		
		if(ValidatorUtil.isNotEmpty(nomePrograma))
			retorno += nomePrograma;
		if(ValidatorUtil.isNotEmpty(codigoPrograma))
			retorno += " ("+codigoPrograma+")";
		
		return retorno;
	}
	
	/**
	 * Monta a descrição da instituição de ensino
	 * @return
	 */
	public String getDescricaoIes(){
		String retorno = "";
		
		if(ValidatorUtil.isNotEmpty(nomeIes))
			retorno += nomeIes;
		if(ValidatorUtil.isNotEmpty(siglaIes))
			retorno += " ("+siglaIes+")";
		
		return retorno;
	}
	
	public long getIdPrograma() {
		return idPrograma;
	}

	public void setIdPrograma(long idPrograma) {
		this.idPrograma = idPrograma;
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}

	public String getCodigoPrograma() {
		return codigoPrograma;
	}

	public void setCodigoPrograma(String codigoPrograma) {
		this.codigoPrograma = codigoPrograma;
	}

	public long getIdIes() {
		return idIes;
	}

	public void setIdIes(long idIes) {
		this.idIes = idIes;
	}

	public String getNomeIes() {
		return nomeIes;
	}

	public void setNomeIes(String nomeIes) {
		this.nomeIes = nomeIes;
	}

	public String getSiglaIes() {
		return siglaIes;
	}

	public void setSiglaIes(String siglaIes) {
		this.siglaIes = siglaIes;
	}

	public int getAno() {
		return ano;
	}

	public void setAno(int ano) {
		this.ano = ano;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report) throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		
		addTituloSubRelatorio("Dados Gerais");
		addTextoLabelConteudo("Instituição de Ensino", getDescricaoIes());
		addTextoLabelConteudo("Programa", getDescricaoPrograma());
		
		if(ano > 0)
			addTextoLabelConteudo("Ano de Referência", ano);
		
		addQuebraLinha();
		
	}

}
