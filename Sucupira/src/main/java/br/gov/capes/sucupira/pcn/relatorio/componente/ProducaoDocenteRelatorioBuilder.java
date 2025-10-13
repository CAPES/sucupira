package br.gov.capes.sucupira.pcn.relatorio.componente;

import java.io.FileNotFoundException;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.inject.Inject;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfAction;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.ServiceException;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.report.pdf.SucupiraITextStyle;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.VeiculoPublicacaoAdapter;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocente;
import br.gov.capes.sucupira.pcn.dominio.PropostaItemValorProducao;
import br.gov.capes.sucupira.pcn.dominio.PropostaProducao;
import br.gov.capes.sucupira.webservice.lattes.ServiceCurriculoLattes;

/**
 * Entidade responsável pela criação da estrutura de relatório referente a Produção
 * Intelectual de Docentes
 * 
 * @author Taeko Elias
 *
 */
public class ProducaoDocenteRelatorioBuilder extends AbstractComponentSucupiraReport {

	@Inject
	private ServiceCurriculoLattes serviceLattes;
	
	private Map<PropostaDocente, Map<SubtipoProducao, List<PropostaProducao>>> mapaProducoes;
	
	/**Lista os coautores da producao*/
	private Map<Long,List<String>> autoresProducao;
	
	private Map<Long, VeiculoPublicacaoAdapter> mapaVeiculos;
	
	private Map<Long, Map<String,String>> descricaoProducao;
	/**
	 * Construtor parametrizado
	 * 
	 * @param mapaProducoes
	 */
	public ProducaoDocenteRelatorioBuilder(Map<PropostaDocente, Map<SubtipoProducao, List<PropostaProducao>>> mapaProducoes, 
			Map<Long,List<String>> autoresProducao, Map<Long, VeiculoPublicacaoAdapter> mapaVeiculos, Map<Long, Map<String,String>> descricaoProducao) {
		this.mapaProducoes = mapaProducoes;
		this.autoresProducao=autoresProducao;
		this.mapaVeiculos = mapaVeiculos;
		this.descricaoProducao = descricaoProducao;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		addSubTopicoSecao("Corpo Docente - Identificação Nominal da Produção Recente");
		
		for (Entry<PropostaDocente,Map<SubtipoProducao,List<PropostaProducao>>> propDoc : mapaProducoes.entrySet()){
			try {
				addTituloDocente(propDoc.getKey());
			} catch (ServiceException e) {
				e.printStackTrace();
			}
			
			for (Entry<SubtipoProducao,List<PropostaProducao>> subTipo : propDoc.getValue().entrySet()){
				
				addTituloProducao(subTipo.getKey().getNome(), subTipo.getKey().getTipo().getNome());
				
				for (PropostaProducao prod :  subTipo.getValue()){
					String nmProd = StringUtil.unescapeHTML(StringUtil.stripHtmlTags(prod.getNome()));
					addTextoLabelConteudo(new String[]{"Título","Destaque*"}, new Object[]{nmProd,prod.isDestaque() ? "SIM" : "NÃO"});
					
					if(ValidatorUtil.isNotEmpty(prod.getItens())){
						PropostaItemValorProducao item = prod.getItens().get(0);
							
						if(ValidatorUtil.isNotEmpty(item)){
							prod.setVeiculo(mapaVeiculos.get(item.getId()));
							
							if(prod.getVeiculo() != null){
								addTextoLabelConteudo(new String[]{"ISSN - Título","Qualis"}, 
										new Object[]{prod.getVeiculo().getIdentificadorTitulo(),prod.getVeiculo().getClassificacao().getEstrato().getSigla()});
							}
						}
					}
					
					int anoProducao = CalendarUtil.getAno(prod.getData());
					addTextoLabelConteudo(new String[]{"Autor","Ano da Publicação"}, new Object[]{propDoc.getKey().getPessoa().getNome(), anoProducao});
					
					if(ValidatorUtil.isEmpty(autoresProducao.get(prod.getId())))
						addTextoLabelConteudo("Coautor(es)", "-");
					else{
						String coautor = "";
						for(String autor : autoresProducao.get(prod.getId())){
							if(!StringUtil.toAsciiAndUpperCase(autor.trim()).equals(StringUtil.toAsciiAndUpperCase(propDoc.getKey().getPessoa().getNome().trim()))){
								if (coautor.equals(""))
									coautor = autor;
								else
									coautor += ", "+autor;
							}
						}
						addTextoLabelConteudo("Coautor(es)", coautor);
					}
					
					if (ValidatorUtil.isNotEmpty(descricaoProducao)){
						if (descricaoProducao.containsKey(prod.getId())){
							prod.setCampoValores(descricaoProducao.get(prod.getId()));
							addTextoLabelConteudo("Complemento", prod.getReferencia());
						} else {
							addTextoLabelConteudo("Complemento", "-");
						}
					}
					
					addQuebraLinha();
					addLinhaTracejada();
				}
				addQuebraLinha();
				addTexto("*Informação não solicitada para propostas enviadas a partir de 2017.");
			}
			
		}
		
	}

	/**
	 * Método responsável pelo autocomplete de ISSN
	 * 
	 * @return
	 * @throws DAOException
	 */
	public long getIdAutoCompleteISSN() throws DAOException {
		return ParametroHelper.getInstance().getParametroLong(ParametrosGerais.ID_LISTA_ISSN);
	}

	/**
	 * Método responsável em recuperar o Currículo Lattes
	 * 
	 * @param docente
	 * @return
	 * @throws ServiceException 
	 */
	private String getURLCurriculoLattes(PropostaDocente docente) throws ServiceException {
		String urlBase = "http://lattes.cnpq.br/";
		
		String urlLattes = null;
		
		if (ValidatorUtil.isNotEmpty(docente.getPessoa().getIdentificador()))
			urlLattes = urlBase + docente.getPessoa().getIdentificador().getNumero();
    	
		return urlLattes;
	}
	
	private void addTituloDocente(PropostaDocente docente) throws DocumentException, ServiceException{
		PdfPCell nome = new PdfPCell(new Phrase(docente.getPessoa().getNome(), SucupiraITextStyle.fonteValue));
		nome.setBorder(0);
		nome.setVerticalAlignment(Element.ALIGN_MIDDLE);
		nome.setHorizontalAlignment(Element.ALIGN_LEFT);
		nome.setPaddingBottom(5);
		nome.setBackgroundColor(SucupiraITextStyle.corIndiceTabela);

		String urlLattes = getURLCurriculoLattes(docente);
		Chunk linkLattes = null;

		if (ValidatorUtil.isNotEmpty(urlLattes)) {
			linkLattes = new Chunk("Currículo Lattes", SucupiraITextStyle.fonteValue);
			linkLattes.setAction(new PdfAction(urlLattes));
		} else
			linkLattes = new Chunk("Não possui Currículo Lattes", SucupiraITextStyle.fonteValue);

		PdfPCell lattes = new PdfPCell(new Phrase(linkLattes));
		lattes.setBorder(0);
		lattes.setVerticalAlignment(Element.ALIGN_MIDDLE);
		lattes.setHorizontalAlignment(Element.ALIGN_CENTER);
		lattes.setPaddingBottom(5);
		lattes.setBackgroundColor(SucupiraITextStyle.corIndiceTabela);
		
		PdfPCell categoria = new PdfPCell(new Phrase(docente.getCategoria().getDenominacao(), SucupiraITextStyle.fonteValue));
		categoria.setBorder(0);
		categoria.setVerticalAlignment(Element.ALIGN_MIDDLE);
		categoria.setHorizontalAlignment(Element.ALIGN_RIGHT);
		categoria.setPaddingBottom(5);
		categoria.setBackgroundColor(SucupiraITextStyle.corIndiceTabela);
		
		PdfPTable linha = new PdfPTable(3);
		linha.setWidthPercentage(100);
		linha.setSpacingAfter(0);
		linha.setSpacingBefore(0);
		linha.addCell(nome);
		linha.addCell(lattes);
		linha.addCell(categoria);

		document.add(linha);
	}
	
	private void addTituloProducao(String natureza, String tipo) throws DocumentException{
		Phrase label = new Phrase("Naturaza: ", SucupiraITextStyle.fonteLabel);
		Phrase value = new Phrase(natureza, SucupiraITextStyle.fonteValue);
		
		Paragraph linha = new Paragraph();
		linha.add(label);
		linha.add(value);
		
		PdfPCell celula = new PdfPCell();
		celula.setBorder(0);
		celula.setBorderWidthBottom(1);
		celula.setBorderWidthTop(1);
		celula.setPaddingBottom(5);
		celula.setBackgroundColor(BaseColor.LIGHT_GRAY);
		celula.setHorizontalAlignment(Element.ALIGN_LEFT);
		celula.setVerticalAlignment(Element.ALIGN_CENTER);
		celula.setPhrase(linha);
		
		Phrase labelTipo = new Phrase("Tipo: ", SucupiraITextStyle.fonteLabel);
		Phrase valueTipo = new Phrase(tipo, SucupiraITextStyle.fonteValue);
		
		Paragraph linhaTipo = new Paragraph();
		linhaTipo.add(labelTipo);
		linhaTipo.add(valueTipo);
		
		PdfPCell celulaTipo = new PdfPCell();
		celulaTipo.setBorder(0);
		celulaTipo.setBorderWidthBottom(1);
		celulaTipo.setBorderWidthTop(1);
		celulaTipo.setPaddingBottom(5);
		celulaTipo.setBackgroundColor(BaseColor.LIGHT_GRAY);
		celulaTipo.setHorizontalAlignment(Element.ALIGN_LEFT);
		celulaTipo.setVerticalAlignment(Element.ALIGN_CENTER);
		celulaTipo.setPhrase(linhaTipo);
		
		PdfPTable tabela = new PdfPTable(2);
		tabela.setWidthPercentage(100);
		tabela.setSpacingAfter(0);
		tabela.setSpacingBefore(0);
		
		tabela.addCell(celula);
		tabela.addCell(celulaTipo);
		
		document.add(tabela);
	}
	
}