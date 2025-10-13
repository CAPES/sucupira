package br.gov.capes.sucupira.avaliacao.negocio;


import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.report.pdf.SucupiraPdfReportIText;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.relatorio.ComprovanteReciboBuilder;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class ProcessadorGeracaoReciboComprovante extends ProcessadorSucupira {

	public SucupiraTempFile gerar(FichaAvaliacaoPrograma ficha) throws Exception {
		
		SucupiraPdfReportIText relatorio = new SucupiraPdfReportIText("Comprovante de homologação");
		
		ComprovanteReciboBuilder builder = new ComprovanteReciboBuilder(ficha);
		relatorio.addSubRelatorio(builder);
		
		return relatorio.finish();
	}

	
}
