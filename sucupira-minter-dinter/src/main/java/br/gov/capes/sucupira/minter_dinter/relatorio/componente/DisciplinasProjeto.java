package br.gov.capes.sucupira.minter_dinter.relatorio.componente;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.minter_dinter.dominio.DisciplinaAreaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.DisciplinaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.DocenteDisciplinaMinterDinter;

public class DisciplinasProjeto extends AbstractComponentSucupiraReport {

	private List<DisciplinaMinterDinter> disciplinas;
	
	public DisciplinasProjeto(List<DisciplinaMinterDinter> disciplinas) {
		super();
		this.disciplinas = disciplinas;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		
		addTituloSecao("DISCIPLINAS");
		
		if (ValidatorUtil.isNotEmpty(disciplinas)) {
			
			for (DisciplinaMinterDinter disciplina : disciplinas) {
				
				addTextoLabelConteudo("Nome", disciplina.getNome());
				addTextoLabelConteudo("Obrigatória?", disciplina.isObrigatoria() ? "Sim" : "Não");
				addTextoLabelConteudo(new String[]{"Local de Oferta","Créditos"}, 
						new Object[]{disciplina.isLocalPromotora() ? "IES Promotora" : "IES Receptora",disciplina.getCreditos()});
				addTextoLabelConteudo("Ementa", disciplina.getEmenta());
				addTextoLabelConteudo("Bibliografia", disciplina.getBibliografia());
				
				addQuebraLinha();
				List<Object[]> areas = new ArrayList<Object[]>();
				if (ValidatorUtil.isNotEmpty(disciplina.getDisciplinaAreas())){
					for (DisciplinaAreaMinterDinter da : disciplina.getDisciplinaAreas()){
						areas.add(new Object[]{da.getAreaConcentracao().getNome()});
					}
				}
				addTabela("Área(s) de Concentração", new String[]{"Nome"}, areas);
				
				addQuebraLinha();
				List<Object[]> docentes = new ArrayList<Object[]>();
				if (ValidatorUtil.isNotEmpty(disciplina.getDisciplinaDocente())){
					for (DocenteDisciplinaMinterDinter dd : disciplina.getDisciplinaDocente()){
						docentes.add(new Object[]{dd.getDocente().getDenominacao()});
					}
				}
				addTabela("Docente(s) Vínculado(s)", new String[]{"Nome (Associação com a instituição)"}, docentes);
				
				addQuebraLinha();
				addLinha();
			}
		} else 
			addTextoItalico("Dados não informados.");

		addQuebraPagina();
		
	}

}
