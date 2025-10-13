package br.gov.capes.sucupira.minter_dinter.relatorio.componente;

import java.io.FileNotFoundException;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;

public class DescricaoProjeto extends AbstractComponentSucupiraReport {

	private PropostaMinterDinter projeto;
	
	public DescricaoProjeto(PropostaMinterDinter projeto) {
		this.projeto = projeto;
	}
	
	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);

		addTituloSecao("DESCRIÇÃO");
		addSubTopicoSecao("Justificativa");
		addTexto(projeto.getJustificativaProjeto(),5);
		addQuebraLinha();
		
		addSubTopicoSecao("Relevância");
		addTexto(projeto.getRelevancia(),5);
		addQuebraLinha();
		
		if (!projeto.isInternacional()){
			addSubTopicoSecao("Impacto do Projeto");
			addTexto(projeto.getImpacto(),5);
		} else {
			addSubTopicoSecao("Impacto geopolítico para a pós-graduação brasileira");
			addTexto(projeto.getImpacto(),5);
		}
		
		addSubTopicoSecao("Oferta de Pós Graduação Stricto Sensu na Região e Mesorregião");
		addTexto(projeto.getOferta(),5);
		addQuebraLinha();
		
		
		addQuebraPagina();
	}

}
