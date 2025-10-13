package br.gov.capes.sucupira.pcn.relatorio.componente;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.sucupira.pcn.dominio.PropostaLinhaPesquisa;

/**
 * Entidade responsável pela criação da estrutura de relatório referente a Linha de
 * Pesquisa
 * 
 * @author Taeko Elias
 *
 */
public class LinhaPesquisaRelatorioBuilder extends AbstractComponentSucupiraReport {
	
	List<PropostaLinhaPesquisa> conteudo;
	
	/**
	 * Construtor parametrizado
	 * 
	 * @param conteudo
	 */
	public LinhaPesquisaRelatorioBuilder(List<PropostaLinhaPesquisa> conteudo) {
		this.conteudo = conteudo;
	}

	public List<Object[]> getDadosPreenchimentoRelatorio() {
		
		List<Object[]> ds = new ArrayList<Object[]>();
		
		for(PropostaLinhaPesquisa linha : conteudo){
			
			String nome = StringUtil.unescapeHTML(StringUtil.stripHtmlTags(linha.getNome()));
			String descricao = StringUtil.unescapeHTML(StringUtil.stripHtmlTags(linha.getDescricao()));
			String area = StringUtil.unescapeHTML(StringUtil.stripHtmlTags(linha.getAreaConcentracao().getNome()));
			
			ds.add(new Object[]{nome,descricao,area});
			
		}
		
		return ds;
		
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		
		setDocument(report);
		
		addSubTopicoSecao("Linha(s) de Pesquisa");
		addTabela(new String[]{"Nome","Descrição","Áreas de Concentração Vinculadas"}, getDadosPreenchimentoRelatorio(), true);
		
	}

}
