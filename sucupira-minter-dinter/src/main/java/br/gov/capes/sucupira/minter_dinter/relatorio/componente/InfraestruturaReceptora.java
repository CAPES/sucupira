package br.gov.capes.sucupira.minter_dinter.relatorio.componente;

import java.io.FileNotFoundException;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.minter_dinter.dominio.InfraestruturaMinterDinter;

public class InfraestruturaReceptora extends AbstractComponentSucupiraReport {

	private InfraestruturaMinterDinter infraestrutura;
	
	private boolean isInternacional;
	
	public InfraestruturaReceptora(InfraestruturaMinterDinter infraestrutura, boolean isProjetoInternacional) {
		super();
		this.infraestrutura = infraestrutura;
		this.isInternacional = isProjetoInternacional;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);

		addTituloSecao("INFRAESTRUTURA NA RECEPTORA");
		if (ValidatorUtil.isNotEmpty(infraestrutura)){
			
			addSubTopicoSecao("Laboratórios");
			addTexto(infraestrutura.getLaboratorios(), 5);
			
			addSubTopicoSecao("Biblioteca");
			addTexto(infraestrutura.getBiblioteca(), 5);
			
			if (!isInternacional){
				addSubTopicoSecao("A Instituição Receptora tem acesso ao Portal de Periódicos?");
				addTexto(infraestrutura.isIesReceptoraAcessoPeriodicos() ? "Sim" : "Não", 5);
			}
			
			addSubTopicoSecao("Outros");
			addTexto(infraestrutura.getOutros(), 5);
			
		} else {
			addTextoItalico("Dados não Informados.");
		}
		
		addQuebraPagina();
	}

}
