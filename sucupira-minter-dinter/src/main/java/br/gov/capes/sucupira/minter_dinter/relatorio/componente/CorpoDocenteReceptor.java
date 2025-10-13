package br.gov.capes.sucupira.minter_dinter.relatorio.componente;

import java.io.FileNotFoundException;
import java.util.List;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.minter_dinter.dominio.DocenteMinterDinter;

public class CorpoDocenteReceptor extends AbstractComponentSucupiraReport {

	private List<DocenteMinterDinter> docentes;
	
	public CorpoDocenteReceptor(List<DocenteMinterDinter> docentes) {
		super();
		this.docentes = docentes;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		
		addTituloSecao("CORPO DOCENTE RECEPTOR");
		
		if (ValidatorUtil.isNotEmpty(docentes)){
			addSubTopicoSecao("Corpo Docente - Dados Gerais");
			
			for (DocenteMinterDinter d : docentes){
				
				addTextoLabelConteudo(new String[]{"Tipo de Documento","Documento"},
						new Object[]{d.getPessoaFisica().getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getDescricao(),
									 d.getPessoaFisica().getIdentificadorRegistrado().getNumeroIdentificadorRegistradoFormatado()});
				addTextoLabelConteudo("Nome", d.getPessoaFisica().getNmPessoa());
				addTextoLabelConteudo(new String[]{"Sexo","Data de Nascimento"}, 
						new Object[]{d.getPessoaFisica().getDescricaoTpGenero(),d.getPessoaFisica().getDtNascimento() != null ? ((PessoaFisica)d.getPessoaFisica()).getDtNascimento() : " - "});
				addTextoLabelConteudo("Nacionalidade", ((PessoaFisica)d.getPessoaFisica()).getPais() != null ? ((PessoaFisica)d.getPessoaFisica()).getPais().getNmNacionalidade() : " - ");
				addTextoLabelConteudo(new String[]{"Horas de Dedicação Semanal na Instituição","Horas de Dedicação Semanal no Programa"},
						new Object[]{d.getQtHorasIes(),d.getQtHorasPrograma()});
				
				addQuebraLinha();
				addLinha();
			}
		} else
			addTextoItalico("Dados não informados.");
		
		addQuebraPagina();
	}
	
}
