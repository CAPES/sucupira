package br.gov.capes.sucupira.pcn.relatorio.componente;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;

/**
 * Representa a criação de relatório referente as características de curso
 * 
 * @author Taeko Elias
 *
 */
public class CaracteristicasCursoRelatorioBuilder extends AbstractComponentSucupiraReport {
	
	private PropostaCurso conteudo;
	
	/**
	 * Construtor parametrizado
	 * 
	 * @param conteudo
	 * @param disciplinas
	 */
	public CaracteristicasCursoRelatorioBuilder(PropostaCurso conteudo) {
		this.conteudo = conteudo;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		
		addTabela("CARACTERIZAÇÃO DO CURSO DE "+conteudo.getGrauAcademico().getDenominacao().toUpperCase()+" - "+conteudo.getNomeCurso(), 
				new int[]{1,1,1,1,1}, getPreenchimentoComponente());
		
		addQuebraLinha();
		
		String objetivo = StringUtil.unescapeHTML(StringUtil.stripHtmlTags(conteudo.getObjetivo()));
		addSubTopicoSecao("Objetivo do curso/perfil do egresso a ser formado");
		addTexto(objetivo);
		
		String descricao = StringUtil.unescapeHTML(StringUtil.stripHtmlTags(conteudo.getOfertaCurso()));
		addSubTopicoSecao("Descrição sintética do esquema de oferta de curso");
		addTexto(descricao);
		
		addSubTopicoSecao("Área(s) de Concentração do Curso");
		addListaTexto(conteudo.getAreas().toArray());
		
		addQuebraPagina();
	}
	
	private List<Pair<Object,Object>> getPreenchimentoComponente(){
		List<Pair<Object,Object>> dados = new ArrayList<Pair<Object,Object>>();
		
		dados.add(new Pair<Object, Object>("Créditos Disciplinas", conteudo.getCreditoDisciplina()));
		dados.add(new Pair<Object, Object>("Créditos Tese/Disseração", conteudo.getCreditoConclusao()));
		dados.add(new Pair<Object, Object>("Créditos Outros", conteudo.getCreditoOutraAtividade()));
		dados.add(new Pair<Object, Object>("Vagas por Seleção", conteudo.getVagasSelecao()));
		dados.add(new Pair<Object, Object>("Equivalência hora/aula", conteudo.getQtdEquivalencia()));
		
		return dados;
	}

}
