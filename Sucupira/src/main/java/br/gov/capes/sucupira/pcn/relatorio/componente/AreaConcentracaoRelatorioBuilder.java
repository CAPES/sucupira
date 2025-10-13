package br.gov.capes.sucupira.pcn.relatorio.componente;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.sucupira.pcn.dominio.PropostaAreaConcentracao;

/**
 * Classe responsável pela criação do relatório referente a área de concentração
 * 
 * @author Taeko Elias
 *
 */
public class AreaConcentracaoRelatorioBuilder extends AbstractComponentSucupiraReport {
	
	private List<PropostaAreaConcentracao> conteudo;
	
	/**
	 * Construtor parametrizado
	 * 
	 * @param conteudo
	 */
	public AreaConcentracaoRelatorioBuilder(List<PropostaAreaConcentracao> conteudo) {
		this.conteudo = conteudo;
	}

	private List<Object[]> getDadosPreenchimentoRelatorio() {

		List<Object[]> ds = new ArrayList<Object[]>();
		
		for(PropostaAreaConcentracao area : conteudo){
			
			ds.add(new Object[]{area.getNome(),area.getDescricao()} );
		}
		
		return ds;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		
		addSubTopicoSecao("Área(s) de Concentração");
		addTabela(new String[]{"Nome","Descrição"}, getDadosPreenchimentoRelatorio(), true);
		
	}

}
