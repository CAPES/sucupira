package br.gov.capes.sucupira.minter_dinter.relatorio.componente;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.minter_dinter.dominio.DocenteMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.QuantitativoDocenteMinterDinter;

public class QuantitativoCorpoDocente extends AbstractComponentSucupiraReport {

	private List<DocenteMinterDinter> docentes;
	
	public QuantitativoCorpoDocente( List<DocenteMinterDinter> docentes) {
		super();
		this.docentes = docentes;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		addSubTopicoSecao("QUANTITATIVOS DO CORPO DOCENTE");
		if (ValidatorUtil.isNotEmpty(docentes)){
			for (DocenteMinterDinter docente : docentes){
				addSubTituloTopico(docente.getDenominacao());
				if (ValidatorUtil.isNotEmpty(docente.getQuantitativos())) {
					for (QuantitativoDocenteMinterDinter quantitativo : docente.getQuantitativos())
						addTabela(null, new int[]{1,2,2,2}, getQuantitativo(quantitativo) );
				} else {
					addTextoItalico("Dados não informados.");
				}
				addQuebraLinha();
				addLinha();
			}
		} else 
			addTextoItalico("Dados não informados.");
		addQuebraPagina();
	}

	private List<Pair<Object, Object>> getQuantitativo(QuantitativoDocenteMinterDinter quantitativo) {
		List<Pair<Object, Object>> lista = new ArrayList<Pair<Object, Object>>();
		
		lista.add(new Pair<Object, Object>("Ano", quantitativo.getAnoBase())); 
		lista.add(new Pair<Object, Object>("Mestrado Acadêmico", quantitativo.getQtMestradoAcademico()));
		lista.add(new Pair<Object, Object>("Monografia em Grad.", quantitativo.getQtMonografiaGraduacao()));
		lista.add(new Pair<Object, Object>("Mestrado Profissional", quantitativo.getQtMestradoProfissional()));
		lista.add(new Pair<Object, Object>("Iniciação Científica", quantitativo.getQtIniciacaoCientifica()));
		lista.add(new Pair<Object, Object>("Doutorado", quantitativo.getQtDoutorado()));
		lista.add(new Pair<Object, Object>("Tutoria", quantitativo.getQtTutoria()));
		
		return lista;
	}
	
}
