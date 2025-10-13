package br.gov.capes.sucupira.minter_dinter.relatorio.componente;

import java.io.FileNotFoundException;
import java.util.List;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.sucupira.minter_dinter.dominio.LinhaPesquisaMinterDinter;

public class LinhaPesquisaProjeto extends AbstractComponentSucupiraReport {

	private List<LinhaPesquisaMinterDinter> linhas;
	
	public LinhaPesquisaProjeto(List<LinhaPesquisaMinterDinter> linhas) {
		super();
		this.linhas = linhas;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		addTituloSecao("LINHAS DE PESQUISA");
		for (LinhaPesquisaMinterDinter lmd : linhas){
			
			addTextoLabelConteudo("Linha de Pesquisa", lmd.getNome());
			addTextoLabelConteudo("Área de Concentração", lmd.getAreaConcentracao().getNome());
			addTextoLabelConteudo(new String[]{"Data de Início","Data de Fim"}, 
					new Object[]{lmd.getDataInicio(),lmd.getDataFim() != null ? lmd.getDataFim() : " - "});
			addTextoLabelConteudo("Descrição", lmd.getDescricao());
			addQuebraLinha();
			addLinha();
			
		}
		addQuebraPagina();
	}

}
