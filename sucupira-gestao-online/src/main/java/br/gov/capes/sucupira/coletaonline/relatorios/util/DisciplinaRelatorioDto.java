package br.gov.capes.sucupira.coletaonline.relatorios.util;

import java.io.FileNotFoundException;
import java.util.Date;
import java.util.List;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.util.SucupiraUtil;

/**
 * Dados necessários para geração de um relatório contendo disciplina
 * 
 * @author Jusabe Samuel
 *
 */
public class DisciplinaRelatorioDto extends AbstractComponentSucupiraReport {

	/** Identificador da entidade */
	public long id;
	
	/** Indica o nome de Disciplina */
	public String nome;
	
	/** Indica a sigla de nome de Disciplina */
	public String sigla;
	
	/** Indica o número em relação de Disciplina */
	public String numero;
	
	/** Indica a quantidade de créditos referente a Disciplina */
	public long creditos;
	
	/** Indica a ementa referente a Disciplina */
	public String ementa;
	
	/** Indica a bibliografia referente a Disciplina */
	public String bibliografia;
	
	/** Indica a data inicial da disciplina */
	public Date dataInicio;
	
	/** Indica a data final da disciplina */
	public Date dataFim;
	
	public boolean obrigatoria;
	
	/** Representa os cursos associados a Disciplina */
	public List<CursoRelatorioDto> cursos;
	
	/** Áreas de concentração associadas à disciplina */
	public List<AreaConcentracaoRelatorioDto> areas;

	/**
	 * Retorna o nome e o código da Disciplina
	 * 
	 * @return
	 */
	public String getDsNomeCodigo() {
		return nome + "(" + sigla + numero + ")";
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof DisciplinaRelatorioDto){
			if(this.id != 0)
				return ((DisciplinaRelatorioDto)obj).id == this.id;
		}
		return false;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		
		addTituloTopico("Disciplina: "+nome);
		addTextoLabelConteudo(new String[]{"Sigla", "Número", "Créditos"}, new Object[]{sigla, numero, creditos});
		addTextoLabelConteudo(new String[]{"Data de Início", "Data de Fim"},  new Object[]{dataInicio, dataFim});
		addTextoLabelConteudo("Disciplina obrigatória", obrigatoria);
		addTextoLabelConteudo("Ementa", ementa);
		addTextoLabelConteudo("Bibliografia", bibliografia);
		
		addQuebraLinha();
		addTabela("Curso(s)", new String[]{"Nome", "Nível", "Carga Horária"}, SucupiraUtil.getLinhasConteudo(new String[]{"nome", "nivel", "cargaHoraria"}, cursos));
		
		addQuebraLinha();
		addTabela("Áreas de Concentração", new String[]{"Nome"}, SucupiraUtil.getLinhasConteudo(new String[]{"nome"}, areas));

		addQuebraLinha();
		
	}

}
