package br.gov.capes.sucupira.ppgcoleta.relatoriogeral;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.util.SucupiraUtil;

/**
 * Dados necessários para geração de um relatório contendo turma
 * 
 * @author Jusabe Samuel
 *
 */
public class TurmaRelatorioDto extends AbstractComponentSucupiraReport {

	/** Identificador da entidade */
	public long id;
	
	/** Indica o nome de turma */
	public String nome;
	
	/** Indica o período da turma */
	public int periodo;
	
	/** Indica o ano de período da turma */
	public long ano;
	
	/** Representa os dados necessário para a criação de relatório de Disciplina */
	public DisciplinaRelatorioDto disciplina;
	
	/** Representa uma lista de dados necessários para a criação de relatório de curso */
	public List<CursoRelatorioDto> cursos;
	
	/** Representa os dados necessários para a criação de relatório de membros de projeto */
	public List<MembroRelatorioDto> membros;

	public String getPeriodoAno(){
		return periodo + "/" + ano;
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
		
		if(obj instanceof TurmaRelatorioDto){
			if(this.id != 0)
				return ((TurmaRelatorioDto)obj).id == this.id;
		}
		return false;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report) throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		
		addTituloTopico("Turma: "+getPeriodoAno()+" - "+(nome != null ? nome : "<Não informado>"));
		addTextoLabelConteudo("Disciplina", disciplina.getDsNomeCodigo());
		addTextoLabelConteudo("Créditos", disciplina.creditos);

		addQuebraLinha();
		addTabela("Curso(s)", new String[]{"Nome", "Nível", "Carga Horária"},  SucupiraUtil.getLinhasConteudo(new String[]{"nome", "nivel", "cargaHoraria"}, cursos));

		addQuebraLinha();
		
		List<Object[]> listaMembros = new ArrayList<Object[]>();
		for (MembroRelatorioDto membro : membros){
			listaMembros.add(new Object[]{membro.nomeDescricao(), membro.categoria, membro.ies.nome, membro.cargaHoraria});
		}
		
		addTabela(	"Docentes", 
				new String[]{"Nome", "Categoria", "Instituição de Ensino", "Carga Horária"}, 
				listaMembros);

		addQuebraLinha();
		
	}
}
