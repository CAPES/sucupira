package br.gov.capes.sucupira.minter_dinter.relatorio.componente;

import java.io.FileNotFoundException;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;

public class PlanejamentoProjeto extends AbstractComponentSucupiraReport {

	private PropostaMinterDinter projeto;
	
	public PlanejamentoProjeto(PropostaMinterDinter projeto) {
		super();
		this.projeto = projeto;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		
		addTituloSecao("PLANEJAMENTO BÁSICO");
		addSubTopicoSecao("Apresentação do Planejamento Básico de como serão efetuadas as atividades de orientação, " +
				"com descrição objetiva das relações entre orientador(a) e orientando(a)");
		addTexto(projeto.getOrientacao(),5);
		addQuebraPagina();

	}

}
