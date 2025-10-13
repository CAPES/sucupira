package br.gov.capes.sucupira.coletaonline.relatorios.util;

import java.io.FileNotFoundException;
import java.util.Date;
import java.util.List;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.util.SucupiraUtil;

/**
 * Dados necessários para geração de um relatório contendo projeto de pesquisa
 * 
 * @author Jusabe Samuel
 *
 */
public class ProjetoPesquisaRelatorioDto extends AbstractComponentSucupiraReport {

	/** Identicador da entidade */
	public long id;
	
	/** Indica o nome do projeto */
	public String nome;
	
	/** Indica a descrição sobre o projeto */
	public String descricao;
	
	/** Indica a data de início do projeto */
	public Date dataInicio;
	
	/** Indica a data da situação do projeto */
	public Date dataSituacao;
	
	/** Indica a natureza do projeto */
	public String natureza;
	
	/** Indica a situação do projeto */
	public String situacao;
	
	/** Representa os dados necessários para a criação de relatório de linha de pesquisa */
	public LinhaPesquisaRelatorioDto linhaPesquisa;
	
	/** Representa uma lista de dados necessários para a criação de relatório de membros de
	 * projeto */
	public List<MembroRelatorioDto> membros;
	
	/** Representa uma lista de dados necessários para a criação de relatório de financiadores */
	public List<FinanciadorRelatorioDto> financiadores;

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
		
		if(obj instanceof ProjetoPesquisaRelatorioDto){
			if(this.id != 0)
				return ((ProjetoPesquisaRelatorioDto)obj).id == this.id;
		}
		return false;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		
		addTituloTopico("Projeto de Pesquisa: "+nome);
		addTextoLabelConteudo("Linha de Pesquisa", linhaPesquisa.nome);
		addTextoLabelConteudo("Área de Concentração", linhaPesquisa.area.nome);
		addTextoLabelConteudo("Data de Inicio", dataInicio);
		addTextoLabelConteudo("Natureza do Projeto", natureza);
		addTextoLabelConteudo(new String[]{"Situação do Projeto", "Data da Situação"},  new Object[]{situacao, dataSituacao});
		addTextoLabelConteudo("Descrição", descricao);
		
		addQuebraLinha();
		addTabela(	"Membros", 
					new String[]{"Nome", "Categoria", "Período"}, 
					SucupiraUtil.getLinhasConteudo(new String[]{"nome", "categoria", "periodo"}, membros));
		
		addQuebraLinha();
		addTabela(	"Financiadores", 
					new String[]{"Nome - (Programa Fomento)", "Natureza do Financiamento", "Período"}, 
					SucupiraUtil.getLinhasConteudo(new String[]{"nomeAndProgramaFometno", "naturezaFinanciamento", "periodo"}, financiadores));
		
		addQuebraLinha();
		
	}
}
