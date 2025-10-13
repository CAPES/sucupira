package br.gov.capes.sucupira.pcn.relatorio.componente;

import java.io.FileNotFoundException;
import java.util.List;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;

/**
 * Entidade responsável pela criação do relatório de proposta de quantitativos
 * 
 * @author Taeko Elias
 *
 */
public class QuantitativosPropostaRelatorioBuilder extends AbstractComponentSucupiraReport {

	private List<Pair<Object, Object>> conteudo;
	
	/**
	 * Constutor parametrizado
	 * 
	 * @param conteudo
	 * @param areas
	 * @param linhas
	 */
	public QuantitativosPropostaRelatorioBuilder(List<Pair<Object, Object>> conteudo) {
		this.conteudo = conteudo;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		
		addTabela("ÁREA(S) DE CONCENTRAÇÃO, LINHA(S) DE PESQUISA, PROJETO(S) DE PESQUISA DA PROPOSTA, DOCENTE(S)", new int[]{1,1,1,1,1,1},conteudo);
		
	}

}
