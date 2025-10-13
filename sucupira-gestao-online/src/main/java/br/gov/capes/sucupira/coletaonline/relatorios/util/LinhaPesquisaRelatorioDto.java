package br.gov.capes.sucupira.coletaonline.relatorios.util;

import java.io.FileNotFoundException;
import java.util.Date;
import java.util.List;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;

/**
 * Dados necessários para geração de um relatório contendo linha de pesquisa
 * 
 * @author Jusabe Samuel
 *
 */
public class LinhaPesquisaRelatorioDto extends AbstractComponentSucupiraReport {

	/** Identificador da entidade */
	public long id;
	
	/** Indica o nome da linha de pesquisa */
	public String nome;
	
	/** Indica a descrição sobre a linha de pesquisa */
	public String descricao;

	/** Representa os dados necessáios para a gereação de relatório de área de concentração */
	public AreaConcentracaoRelatorioDto area;
	
	/** Data de início da linha de pesquisa */
	public Date dataInicio;
	
	/** Data de fim da linha de pesquisa */
	public Date dataFim;
	
	/** Representa uma lista com os dados necessários para a geração de relatório de projeto
	 * de pesquisa */
	public List<ProjetoPesquisaRelatorioDto> listaProjeto;
	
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
		
		if(obj instanceof LinhaPesquisaRelatorioDto){
			if(this.id != 0)
				return ((LinhaPesquisaRelatorioDto)obj).id == this.id;
		}
		return false;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		
		addTituloTopico("Linha de Pesquisa: "+nome);
		addTextoLabelConteudo("Descrição", descricao);
		addTextoLabelConteudo("Área de Concentração", area.nome);
		addTextoLabelConteudo(new String[]{"Data de Início", "Data de Fim"},  new Object[]{dataInicio, dataFim});
		
		addQuebraLinha();
		
	}
}
