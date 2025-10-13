package br.gov.capes.sucupira.minter_dinter.relatorio.componente;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.sucupira.minter_dinter.dominio.AreaConcentracaoMinterDinter;

public class AreaConcentracaoProjeto extends AbstractComponentSucupiraReport {

	private List<AreaConcentracaoMinterDinter> areas;
	
	public AreaConcentracaoProjeto(List<AreaConcentracaoMinterDinter> areas) {
		super();
		this.areas = areas;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);

		String[] colunas = new String[]{"area","dataInicio","dataFim"};		
		List<Object[]> ds = new ArrayList<Object[]>();
		for(AreaConcentracaoMinterDinter area : areas){
			
			String nmArea = "-";
			String dataInicio = "-";
			String dataFim = "-";

			nmArea = area.getNome();
			dataInicio = StringUtil.formataData(area.getDataInicio());
			if (area.getDataFim() != null)
				dataFim = StringUtil.formataData(area.getDataFim());
			
			ds.add(new Object[]{nmArea, dataInicio, dataFim});
			
		}
		addTabela("ÁREAS DE CONCENTRAÇÃO", colunas, ds);
		addQuebraPagina();
		
	}

}
