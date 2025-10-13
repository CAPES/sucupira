package br.gov.capes.sucupira.ppgcoleta.relatoriogeral;

import java.io.FileNotFoundException;
import java.util.Date;
import java.util.List;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.util.SucupiraUtil;

/**
 * Dados necessários para geração de um relatório contendo cursos
 * 
 * @author Jusabe Samuel
 *
 */
public class CursoRelatorioDto extends AbstractComponentSucupiraReport {

	/** Identificador da entidade */
	public long id;
	
	/** Indica o nome do curso */
	public String nome;
	
	/** Indica o código de curso */
	public String codigo;
	
	/** Indica o nível de acadêmico  */
	public String nivel;
	
	/** Indica a quantidade de créditos de Disciplina */
	public long creditoDisciplina;
	
	/** Indica a quantidade de créditos relacionado ao trabalho de conclusão */
	public long creditoTrabalhoConclusao;
	
	/** Indica a quantidade de créditos relacionado ao outros tipos de produção */
	public long creditoOutros;
	
	/** Indica a quantidade de créditos relacionado com a carga horária da Disciplina */
	public long creditoCargaHoraria;
	
	/** Indica a data de início do curso */
	public Date dataInicio;
	
	/** Indica a situação do curso */
	public String situacao;
	
	/** Indica a data de situação do curso */
	public Date dataSituacao;	
	
	/** Indica a data de recomendação do curso */
	public Date dataRecomendacao;
	
	/** Indica a data da situação do curso */
	public Date dataSituacaoCurso;
	
	/** Representa os dados necessários para a geração de relatório referente a área de 
	 * concentração */
	public List<AreaConcentracaoRelatorioDto> listaAreaConcentracao;
	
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
		
		if(obj instanceof CursoRelatorioDto){
			if(this.id != 0)
				return ((CursoRelatorioDto)obj).id == this.id;
		}
		return false;
	}
	
	public String getCargaHoraria(){
		return (creditoCargaHoraria * creditoDisciplina) + "";
	}

	public long getId() {
		return id;
	}

	public String getNome() {
		return nome;
	}

	public String getCodigo() {
		return codigo;
	}

	public String getNivel() {
		return nivel;
	}

	public long getCreditoDisciplina() {
		return creditoDisciplina;
	}

	public long getCreditoTrabalhoConclusao() {
		return creditoTrabalhoConclusao;
	}

	public long getCreditoOutros() {
		return creditoOutros;
	}

	public long getCreditoCargaHoraria() {
		return creditoCargaHoraria;
	}

	public Date getDataInicio() {
		return dataInicio;
	}

	public String getSituacao() {
		return situacao;
	}

	public Date getDataSituacaoCurso() {
		return dataSituacaoCurso;
	}

	public List<AreaConcentracaoRelatorioDto> getListaAreaConcentracao() {
		return listaAreaConcentracao;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report) throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		
		addTituloTopico("Curso: "+nome);
		addTextoLabelConteudo("Nivel", nivel);
		addTextoLabelConteudo("Data de Início", dataInicio);
		addTextoLabelConteudo("Data de Recomendação", dataRecomendacao);
		addTextoLabelConteudo("Situação", situacao);
		addTextoLabelConteudo("Data da Situação", dataSituacaoCurso);
		addTextoLabelConteudo("Créditos em Disciplinas para Titulação", creditoDisciplina);
		addTextoLabelConteudo("Créditos em Trabalhos de Conclusão para Titulação", creditoTrabalhoConclusao);
		addTextoLabelConteudo("Outros Créditos para Titulação", creditoOutros);
		addTextoLabelConteudo("Equivalência Hora-Aula/Crédito", creditoCargaHoraria);
		
		addQuebraLinha();
		
		addTabela(	"Áreas de Concentração do Curso", 
					new String[]{"Nome"}, 
					SucupiraUtil.getLinhasConteudo(new String[]{"nome"}, listaAreaConcentracao));

		addQuebraLinha();
		
	}

}
