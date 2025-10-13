package br.gov.capes.sucupira.avaliacao.relatorio;

import java.io.FileNotFoundException;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.ReconsideracaoDocumento;

public class ComprovanteReciboBuilder extends AbstractComponentSucupiraReport {
	
	private FichaAvaliacaoPrograma fichaPrograma;

	public ComprovanteReciboBuilder(FichaAvaliacaoPrograma fichaPrograma) {
		super();
		this.fichaPrograma = fichaPrograma;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		
		setDocument(report);
		
		addTituloSecao("Comprovante de Homologação");
		
		addTexto("Esse comprovante é referente a homologação de um pedido de reconsideração da " + fichaPrograma.getAvaliacaoPrograma().getPeriodoAvaliacao().getNmPeriodoAvaliacao() + ".\n" +
				"Programa: " + fichaPrograma.getPrograma().getDescricao() + "\n" +
				"Data e Hora: " + CalendarUtil.format(fichaPrograma.getAvaliacaoPrograma().getSituacao().getDataCadastro(), "dd/MM/yyyy HH:mm:ss") + "\n" +
				"Pró-reitor: " + fichaPrograma.getAvaliacaoPrograma().getSituacao().getPessoaFisica().getNmPessoa() + "\n" +
				"Parecer: " + fichaPrograma.getPreenchimentoFicha().getReconsideracao().getParecerProReitor() + "\n" +
				"Arquivos anexados: \n");

		
		if(ValidatorUtil.isNotEmpty(fichaPrograma.getPreenchimentoFicha().getReconsideracao().getDocumentos())) {
			for(ReconsideracaoDocumento obj : fichaPrograma.getPreenchimentoFicha().getReconsideracao().getDocumentos())
				addTexto(obj.getArquivo().getNome() + "\n");
		} else {
			addTextoItalico("Não existem arquivos anexados.");
		}
		
	}

}
