package br.gov.capes.sucupira.minter_dinter.relatorio.componente;

import java.io.FileNotFoundException;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;

public class IdentificacaoProjeto extends AbstractComponentSucupiraReport {

	private PropostaMinterDinter projeto;
	
	public IdentificacaoProjeto(PropostaMinterDinter projeto) {
		this.projeto = projeto;
	}
	
	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		
		addTituloSecao("IDENTIFICAÇÃO DO PROJETO");
		
		String conceito = "-";
		String labelConceito = "Conceito do Curso";
		
		if (projeto.getTipo().isTipoMestrado())
			labelConceito = "Conceito do Curso de Mestrado no Programa Promotor";
		else if (projeto.getTipo().isTipoDoutorado())
			labelConceito = "Conceito do Curso de Doutorado no Programa Promotor";
		
		for (Curso c : projeto.getPrograma().getCursos())
			if (projeto.getTipo().isMestrado() && (c.getGrauAcademico().isMestradoAcademico() || c.getGrauAcademico().isMestradoProfissional()))
				conceito = c.getCsConceito();
			else if (projeto.getTipo().isDoutorado() && c.getGrauAcademico().isDoutorado())
				conceito = c.getCsConceito();
		
		addTextoLabelConteudo(labelConceito, conceito);
		addTextoLabelConteudo("Data de Recomendação", projeto.getDataRecomendacaoCurso() != null ? projeto.getDataRecomendacaoCurso() : " - ");
		addTextoLabelConteudo("Ano de Início do Programa", ValidatorUtil.isNotEmpty(projeto.getAnoInicioFuncionamento()) ? projeto.getAnoInicioFuncionamento() : "-");
		addTextoLabelConteudo("Número Total de Vagas Previstas", projeto.getQtVagasPrevistas());
		addTextoLabelConteudo("Número total de vagas previstas para membros da própria instituição receptora", projeto.getQtvagasDocentesPrevistas());
		if (!projeto.isInternacional()){
			addTextoLabelConteudo("O programa já submeteu Projeto(s) Minter/Dinter?", ValidatorUtil.isNotEmpty(projeto.getProjetosAntigosPromotor()) ? "SIM" : "NÃO");
			addTextoLabelConteudo("A Instituição Receptora já foi atendida por Projeto(s) Minter/Dinter?", ValidatorUtil.isNotEmpty(projeto.getProjetosAntigosReceptora()) ? "SIM" : "NÃO");
		}
		//02/12/24 - Novos campos https://redmine.capes.gov.br/issues/66148
		if(ValidatorUtil.isNotEmpty(projeto.getProjetosAntigosPromotor())) {
			addTextoLabelConteudo("O projeto foi aprovado ?", ValidatorUtil.isNotEmpty(projeto.getProjetosAntigosPromotor()) ? "SIM" : "NÃO");	
			addTextoLabelConteudo("Descrição da execução do projeto (número de discentes titulados; número de teses e dissertações defendidas e autoavaliação sobre as atividades e objetivos alcançados com o projeto)", projeto.getDescricaoExecucao());
		}
		
		
		addQuebraLinha();
		addLinha();
		addQuebraPagina();
		
	}

}
