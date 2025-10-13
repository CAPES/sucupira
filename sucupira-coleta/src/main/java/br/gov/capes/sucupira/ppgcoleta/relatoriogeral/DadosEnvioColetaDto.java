package br.gov.capes.sucupira.ppgcoleta.relatoriogeral;

import java.io.FileNotFoundException;
import java.util.Date;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.util.CalendarUtil;

/**
 * Dados comum do envio do coleta
 * @author Jusabe Samuel
 */
public class DadosEnvioColetaDto extends AbstractComponentSucupiraReport {

	public String dsCalendarioEnvio;
	
	public int anoCalendario;
	
	public Date dataEnvio;
	
	public DadosEnvioColetaDto(String dsCalendarioEnvio, int anoCalendario, Date dataEnvio){
		this.dsCalendarioEnvio = dsCalendarioEnvio;
		this.anoCalendario = anoCalendario;
		this.dataEnvio = dataEnvio;
	}
	
	@Override
	public void montaEstruturaComponenteRelatorio(Document report) throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		
		addTextoLabelConteudo("Calendário", dsCalendarioEnvio);
		addTextoLabelConteudo("Ano do Calendário", anoCalendario);
		addTextoLabelConteudo("Data-Hora do Envio", CalendarUtil.format(dataEnvio, "dd/MM/yyyy - HH:mm"));
		
		addQuebraLinha();
	}

}
