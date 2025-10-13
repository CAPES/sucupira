package br.gov.capes.sucupira.minter_dinter.relatorio.componente;

import java.io.FileNotFoundException;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;

public class CronogramaProjeto extends AbstractComponentSucupiraReport {

	private PropostaMinterDinter projeto;
	
	public CronogramaProjeto(PropostaMinterDinter projeto) {
		super();
		this.projeto = projeto;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		
		addTituloSecao("CRONOGRAMA");
		addSubTopicoSecao("Estabelecer os prazos de todas as etapas do projeto");
		addTexto(projeto.getCronograma(),5);
		addQuebraPagina();

	}

}
