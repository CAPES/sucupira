package br.gov.capes.sucupira.pcn.relatorio.componente;

import java.io.FileNotFoundException;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.Municipio;
import br.gov.capes.sucupira.pcn.dominio.PropostaCaracterizacao;

/**
 * Entidade responsável na criação de relatório de caracterização de proposta
 * 
 * @author Taeko Elias
 *
 */
public class CaracterizacaoRelatorioBuilder extends AbstractComponentSucupiraReport {

	private PropostaCaracterizacao conteudo;
	
	private Municipio municipio;
	
	/**
	 * Construtor parametrizado
	 * 
	 * @param conteudo
	 */
	public CaracterizacaoRelatorioBuilder(PropostaCaracterizacao conteudo, Municipio municipioOfertado) {
		this.conteudo = conteudo;
		this.municipio = municipioOfertado;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		
		if(ValidatorUtil.isNotEmpty(conteudo)){
		
			addTituloSecao("CARACTERIZAÇÃO DA PROPOSTA");
			addSubTopicoSecao("Contextualização Institucional e Regional da Proposta");
			addTexto(StringUtil.unescapeHTML(StringUtil.stripHtmlTags(conteudo.getContextualizacao())));
			addQuebraLinha();
			addSubTopicoSecao("Histórico do Curso");
			addTexto(StringUtil.unescapeHTML(StringUtil.stripHtmlTags(conteudo.getHistoricoCurso())));
	
			addQuebraLinha();
			addSubTopicoSecao("Cooperação e Intercâmbio");
			addTexto(StringUtil.unescapeHTML(StringUtil.stripHtmlTags(conteudo.getCooperacaoIntercambio())));
			
			addQuebraLinha();
			addSubTopicoSecao("Município da Oferta da Proposta");
			addTexto(StringUtil.unescapeHTML(StringUtil.stripHtmlTags(ValidatorUtil.isNotEmpty(municipio.getDescricao()) ? municipio.getDescricao() : "")));
			
			addQuebraPagina();
		}
	}

}
