package br.gov.capes.sucupira.ppgcoleta.relatoriogeral;

import java.io.FileNotFoundException;
import java.util.Date;
import java.util.List;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Dados necessários para geração de um relatório contendo programa
 * 
 * @author Jusabe Samuel
 *
 */
public class ProgramaRelatorioDto extends AbstractComponentSucupiraReport {

	/** Identificador da entidade */
	public long id;
	
	/** Indica os principais dados de programa */
	public long idAddPrograma;
	
	/** Identificador de calendário */
	public long idCalendario;
	
	/** Indica o nome do programa */
	public String nome;
	
	/** Indica o nome do programa em inglês */
	public String nomeIngles;
	
	/** Indica o código do programa */
	public String codigo;
	
	/** Indica a área básica do programa */
	public String areaBasica;
	
	/** Indica a área de avaliação referente ao programa */
	public String areaAvaliacao;
	
	/** Indica o regime letivo */
	public String regimeLetivo;
	
	/** Indica a modalidade do programa */
	public String modalidade;
	
	/** Indica o calendário que foi realizado o envio */
	public String dsCalendarioEnvio;
	
	/** Indica ano do calendário do envio */
	public int anoCalendario;
	
	/** Indica a data que o envio foi enviado */
	public Date dataEnvio;
	
	/** Representa uma lista de dados necessários para a criação de relatório de área 
	 * de concentração */
	public List<AreaConcentracaoRelatorioDto> listaAreaConcentracao;
	
	/** Representa uma lista de dados necessários para a criação de relatório de Instituição 
	 * de Ensino */
	public List<InstituicaoEnsinoRelatorioDto> listaIes; 
	
	/** Representa uma lista de dados necessários para a criação de relatório de curso */
	public List<CursoRelatorioDto> listaCurso;
	
	/**
	 * Retorna a data de recomendação do programa
	 * @return
	 */
	public Date getDataRecomendacao(){
		Date recomendacao = null;
		if(ValidatorUtil.isNotEmpty(listaCurso)){
			for(CursoRelatorioDto c : listaCurso){
				if(c.dataRecomendacao != null && (recomendacao == null || recomendacao.getTime() > c.dataRecomendacao.getTime()))
					recomendacao = c.dataRecomendacao;
			}
		}
		return recomendacao;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report) throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);

		addTituloSubRelatorio("Programa");
		
		addTextoLabelConteudo("Calendário", dsCalendarioEnvio);
		addTextoLabelConteudo("Ano do Calendário", anoCalendario);
		addTextoLabelConteudo("Data - Hora do Envio", CalendarUtil.format(dataEnvio, "dd/MM/yyyy - HH:mm"));
		
		addQuebraLinha();
		addLinha();
		
		addTextoLabelConteudo("Nome", nome);
		addTextoLabelConteudo("Nome em Inglês", nomeIngles);
		addTextoLabelConteudo("Área Básica", areaBasica);
		addTextoLabelConteudo("Área de Avaliação", areaAvaliacao);
		addTextoLabelConteudo("Regime Letivo", regimeLetivo);
		addTextoLabelConteudo("Modalidade", modalidade);
		addTextoLabelConteudo("Data de Recomendação", getDataRecomendacao());
		
		addQuebraLinha();
		
		addTabela(	"Áreas de Concentração", 
					new String[]{"Nome", "Data de Início", "Data de Fim"}, 
					SucupiraUtil.getLinhasConteudo(new String[]{"nome", "dataInicio", "dataFim"}, listaAreaConcentracao));
		
		addQuebraLinha();
		
	}
	
}
