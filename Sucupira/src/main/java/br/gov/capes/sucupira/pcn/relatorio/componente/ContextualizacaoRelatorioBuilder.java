package br.gov.capes.sucupira.pcn.relatorio.componente;

import java.io.FileNotFoundException;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.pcn.dominio.PropostaContextualizacao;

/**
 * Entidade responsável na criação de relatório de contextualização de proposta
 * 
 * @author Rafael Amorim
 *
 */
public class ContextualizacaoRelatorioBuilder extends AbstractComponentSucupiraReport {

	private PropostaContextualizacao conteudo;

	public ContextualizacaoRelatorioBuilder(PropostaContextualizacao conteudo) {
		super();
		this.conteudo = conteudo;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		
		if(ValidatorUtil.isNotEmpty(conteudo)){
		
			addTituloSecao("CONTEXTUALIZAÇÃO DA PROPOSTA");
			
			addSubTopicoSecao("Missão");
			addTexto(StringUtil.unescapeHTML(StringUtil.stripHtmlTags(conteudo.getMissao())));
			
			addQuebraLinha();
			addSubTopicoSecao("Visão");
			addTexto(StringUtil.unescapeHTML(StringUtil.stripHtmlTags(conteudo.getVisao())));
			
			addQuebraLinha();
			addSubTopicoSecao("Valor Gerado");
			addTexto(StringUtil.unescapeHTML(StringUtil.stripHtmlTags(conteudo.getValorGerado())));
			
			addQuebraLinha();
			addSubTopicoSecao("Objetivos");
			addTexto(StringUtil.unescapeHTML(StringUtil.stripHtmlTags(conteudo.getObjetivos())));
			
			addQuebraLinha();
			addSubTopicoSecao("Iniciativas e Metas");
			addTexto(StringUtil.unescapeHTML(StringUtil.stripHtmlTags(conteudo.getIniciativasMetas())));
			
			addQuebraLinha();
			addSubTopicoSecao("Análise de Ambiente (Oportunidades e Ameaças)");
			addTexto(StringUtil.unescapeHTML(StringUtil.stripHtmlTags(conteudo.getAnaliseAmbiente())));
			
			addQuebraLinha();
			addSubTopicoSecao("Análise de Riscos");
			addTexto(StringUtil.unescapeHTML(StringUtil.stripHtmlTags(conteudo.getAnaliseRisco())));
			
			addQuebraLinha();
			addSubTopicoSecao("Política de Autoavaliação");
			addTexto(StringUtil.unescapeHTML(StringUtil.stripHtmlTags(conteudo.getPoliticaAutoavaliacao())));
			
			
			addQuebraPagina();
		}
	}
	
}
