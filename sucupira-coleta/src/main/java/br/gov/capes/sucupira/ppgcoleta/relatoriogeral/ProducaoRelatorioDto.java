package br.gov.capes.sucupira.ppgcoleta.relatoriogeral;

import java.io.FileNotFoundException;
import java.util.Date;
import java.util.List;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.report.pdf.SucupiraITextStyle;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SucupiraUtil;

/**
 * Dados necessários para geração de um relatório contendo produção intelectual
 * 
 * @author Jusabe Samuel
 *
 */
public class ProducaoRelatorioDto extends AbstractComponentSucupiraReport {

	/** Identificador da entidade */
	public long id;
	
	/** Indica o nome da IES */
	public String nomeIes;
	
	/** Indica a sigla da IES */
	public String siglaIes;
	
	/** Indica o nome do prograna */
	public String nomePrograma;
	
	/** Indica o código do programa */
	public String codigoPrograma;
	
	/** Indica o nome da produção */
	public String nome;
	
	/** Indica o tipo de produção */
	public String tipo;
	
	/** Indica o sub tipo de produção */
	public String subTipo;
	
	/** Indica a área de conhecimento relacionado com a produção */
	public String area;
	
	/** Indica a linha de pesquisa */
	public String linhaPesquisa;
	
	/** Indica o projeto de pesquisa */
	public String projetoPesquisa;
	
	/** Verifica se possiu algum trabalho vinculado */
	public boolean possuiTrabalhoVinculado;
	
	/** Verifica se é uma produção relevante do programa */
	public boolean relevante;
	
	/** Indica o número de ordem */
	public long numeroOrdem;
	
	/** Indica a data de produção intelectual */
	public Date dataProducao;
	
	/** Representa os itens de produção */
	public List<ItemProducaoRelatorioDto> itens;
	
	/** Representa os autores de produção */
	public List<MembroRelatorioDto> autores;
	
	/** Indica se a produção foi marcada como glosada */
	public boolean glosa;
	
	public String getNomeSiglaIes(){
		return nomeIes + " (" + siglaIes + ")";
	}
	
	public String getNomeCodigoPrograma(){
		return nomePrograma + " (" + codigoPrograma + ")";
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getTipo() {
		return tipo;
	}

	public void setTipo(String tipo) {
		this.tipo = tipo;
	}

	public String getSubTipo() {
		return subTipo;
	}

	public void setSubTipo(String subTipo) {
		this.subTipo = subTipo;
	}

	public String getArea() {
		return area;
	}

	public void setArea(String area) {
		this.area = area;
	}

	public String getLinhaPesquisa() {
		return linhaPesquisa;
	}

	public void setLinhaPesquisa(String linhaPesquisa) {
		this.linhaPesquisa = linhaPesquisa;
	}

	public String getProjetoPesquisa() {
		return projetoPesquisa;
	}

	public void setProjetoPesquisa(String projetoPesquisa) {
		this.projetoPesquisa = projetoPesquisa;
	}

	public boolean isPossuiTrabalhoVinculado() {
		return possuiTrabalhoVinculado;
	}

	public void setPossuiTrabalhoVinculado(boolean possuiTrabalhoVinculado) {
		this.possuiTrabalhoVinculado = possuiTrabalhoVinculado;
	}

	public long getNumeroOrdem() {
		return numeroOrdem;
	}

	public void setNumeroOrdem(long numeroOrdem) {
		this.numeroOrdem = numeroOrdem;
	}

	public Date getDataProducao() {
		return dataProducao;
	}

	public void setDataProducao(Date dataProducao) {
		this.dataProducao = dataProducao;
	}

	public List<ItemProducaoRelatorioDto> getItens() {
		return itens;
	}

	public void setItens(List<ItemProducaoRelatorioDto> itens) {
		this.itens = itens;
	}

	public List<MembroRelatorioDto> getAutores() {
		return autores;
	}

	public void setAutores(List<MembroRelatorioDto> autores) {
		this.autores = autores;
	}
	
	public boolean isGlosa() {
		return glosa;
	}

	public void setGlosa(boolean glosa) {
		this.glosa = glosa;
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
		
		if(obj instanceof ProducaoRelatorioDto){
			if(this.id != 0)
				return ((ProducaoRelatorioDto)obj).id == this.id;
		}
		return false;
	}

	public boolean isRelevante() {
		return relevante;
	}

	public void setRelevante(boolean relevante) {
		this.relevante = relevante;
	}

	public String getNomeIes() {
		return nomeIes;
	}

	public void setNomeIes(String nomeIes) {
		this.nomeIes = nomeIes;
	}

	public String getSiglaIes() {
		return siglaIes;
	}

	public void setSiglaIes(String siglaIes) {
		this.siglaIes = siglaIes;
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}

	public String getCodigoPrograma() {
		return codigoPrograma;
	}

	public void setCodigoPrograma(String codigoPrograma) {
		this.codigoPrograma = codigoPrograma;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		
		if (glosa)
			addTituloGlosa(nome);
		else
			addTituloTopico("Produção: "+nome);
		
		addTextoLabelConteudo("Instituição de Ensino", getNomeSiglaIes());
		addTextoLabelConteudo("Programa", getNomeCodigoPrograma());
		addTextoLabelConteudo("Ano da Publicação", CalendarUtil.getAno(dataProducao));
		if(numeroOrdem > 0)
			addTextoLabelConteudo("Número de Ordem", numeroOrdem);
		addTextoLabelConteudo("A Produção é vinculada a Trabalho de Conclusão concluído", possuiTrabalhoVinculado);
		addTextoLabelConteudo("É um dos 5 trabalhos mais relevantes do seu programa", relevante);
		
		addQuebraLinha();
		addTabela(	"Autores", 
					new String[]{"Ordem", "Nome", "Categoria"}, 
					SucupiraUtil.getLinhasConteudo(new String[]{"numeroOrdem", "nome", "categoria"},  autores));
		
		addQuebraLinha();
		addSubTitulo("Detalhamento");
		addTextoLabelConteudo("Tipo", tipo);
		addTextoLabelConteudo("Subtipo", subTipo);
		
		for(ItemProducaoRelatorioDto i : itens)
			addTextoLabelConteudo(i.nome, i.valor);
		
		addQuebraLinha();
		addSubTitulo("Contexto");
		addTextoLabelConteudo("Área de Concentração", area);
		addTextoLabelConteudo("Linha de Pesquisa", linhaPesquisa);
		addTextoLabelConteudo("Projeto de Pesquisa", projetoPesquisa);
		
		addQuebraLinha();
	}
	
	private Chunk textoVermelho(String texto) {
		return new Chunk(texto, FontFactory.getFont(FontFactory.HELVETICA, 12, Font.BOLD, BaseColor.RED));
	}
	
	private void addTituloGlosa(String tituloGlosa) throws DocumentException {
		Paragraph texto = new Paragraph();
		texto.add(textoVermelho("PRODUÇÃO GLOSADA: "));
		texto.add(new Chunk(tituloGlosa, SucupiraITextStyle.fonteTituloTopico));
		
		PdfPCell titulo = new PdfPCell(texto);
		titulo.setBackgroundColor(BaseColor.LIGHT_GRAY);
		titulo.setBorder(0);
		titulo.setVerticalAlignment(Element.ALIGN_MIDDLE);
		titulo.setHorizontalAlignment(Element.ALIGN_LEFT);
		titulo.setPaddingBottom(5);
		
		PdfPTable linha = new PdfPTable(1);
		linha.setWidthPercentage(100);
		linha.setSpacingAfter(2);
		linha.setSpacingBefore(2);
		linha.addCell(titulo);
		
		document.add(linha);
	}
}
