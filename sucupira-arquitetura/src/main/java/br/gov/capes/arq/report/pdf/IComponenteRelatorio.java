package br.gov.capes.arq.report.pdf;

import java.io.FileNotFoundException;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;

/**
 * Classe responsável pelos componentes no auxílio na criação de relatório
 * 
 * @author Taeko Elias
 */
public interface IComponenteRelatorio {
	
	public void montaEstruturaComponenteRelatorio(Document report) throws DAOException, DocumentException, FileNotFoundException;

}
