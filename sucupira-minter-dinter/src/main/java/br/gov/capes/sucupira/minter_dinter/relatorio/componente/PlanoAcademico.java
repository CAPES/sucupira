package br.gov.capes.sucupira.minter_dinter.relatorio.componente;

import java.io.FileNotFoundException;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;

public class PlanoAcademico extends AbstractComponentSucupiraReport {

	private PropostaMinterDinter projeto;

	public PlanoAcademico(PropostaMinterDinter projeto) {
		super();
		this.projeto = projeto;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		
		addTituloSecao("PLANO ACADÊMICO DO PROJETO");
		
		addSubTopicoSecao("Objetivos e Metas");
		addTexto(projeto.getObjetivos(), 5);
		addQuebraLinha();
		
		addSubTopicoSecao("Critérios e Sistemática de Seleção dos Alunos");
		addTexto(projeto.getCriteriosSelecao(), 5);
		addQuebraLinha();
		
		addSubTopicoSecao("Planejamento do estágio dos discentes junto ao programa promotor em conformidade com o seu regulamento");
		addTexto(projeto.getPlanejamentoEstagio(), 5);
		addQuebraLinha();
		
		if (!projeto.isInternacional()){
			addSubTopicoSecao("Ações voltadas para a minimização dos riscos de endogenia na formação de mestres ou doutores");
			addTexto(projeto.getAcoesMinimizacaoEndogenia(), 5);
			addQuebraLinha();
		}
		
		addSubTopicoSecao("Haverá o uso de recursos tecnológicos de educação à distância?");
		addTexto(projeto.isUsoTecnologia() ? "Sim" : "Não", 5);
		if (projeto.isUsoTecnologia()){
			addQuebraLinha();
			addTextoNegrito("Descrição de como se aplica o uso desta tecnologia no Projeto");
			addTexto(projeto.getDsUsoTecnologia(),5);
		}
		addQuebraLinha();
		
		addQuebraPagina();

	}

}
