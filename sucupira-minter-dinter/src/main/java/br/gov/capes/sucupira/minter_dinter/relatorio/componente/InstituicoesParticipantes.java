package br.gov.capes.sucupira.minter_dinter.relatorio.componente;

import java.io.FileNotFoundException;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;

public class InstituicoesParticipantes extends AbstractComponentSucupiraReport {

	private PropostaMinterDinter projeto;
	
	public InstituicoesParticipantes(PropostaMinterDinter projeto) {
		this.projeto = projeto;
	}
	
	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		
		addTituloSecao("INSTITUIÇÕES PARTICIPANTES");
		addSubTopicoSecao("Instituição Promotora");
		addTexto(projeto.getIesPromotora().getNomeSigla());
		addSubTopicoSecao("Instituição Receptora");
		if (ValidatorUtil.isNotEmpty(projeto.getIesReceptora()))
			addTexto(projeto.getIesReceptora().getNomeSigla());
		else
			addTextoItalico("Dado não Informado.");
		
		addQuebraPagina();

	}

}
