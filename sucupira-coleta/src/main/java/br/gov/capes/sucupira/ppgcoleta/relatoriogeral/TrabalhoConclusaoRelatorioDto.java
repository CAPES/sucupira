package br.gov.capes.sucupira.ppgcoleta.relatoriogeral;

import java.io.FileNotFoundException;
import java.util.Date;
import java.util.List;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Dados necessários para geração de um relatório contendo trabalho de conclusão
 * 
 * @author Jusabe Samuel
 *
 */
public class TrabalhoConclusaoRelatorioDto extends AbstractComponentSucupiraReport {

	/** Identificador da entidade */
	public long id;
	
	/** Indica o nome do trabalho */
	public String nome;
	
	/** Indica o tipo do trabalho de conclusão */
	public String tipo;
	
	/** Indica o autor do trabalho de conclusão */
	public String autor;
	
	/** Indica a abreviatura de nome do autor */
	public String abreviatura;
	
	/** Indica a data de defesa de trabalho de conclusão */
	public Date dataDefesa;
	
	/** Indica o resumo sobre o trabalho de conclusão */
	public String resumo;
	
	/** Indica as palavras chaves referente ao trabalho de conclusão */
	public String palavrasChave;
	
	public String abstractTrabalho;
	
	public String keywords;
	
	/** Indica o volume do trabalho */
	public String volume;
	
	/** Indica as páginas referente ao trabalho de conclusão */
	public long paginas;
	
	/** Indica o idoma do trabalho de conclusão */
	public String idioma;
	
	/** Indica a biblioteca depositada referente ao trabalho de conclusão */
	public String bibliotecaDepositada;
	
	/** Indica a área de conhecimento referente ao trabalho de conclusão */
	public String area;

	/** Indica a linha de pesquisa do trabalho de conclusão */
	public String linha;
	
	/** Indica o projeto de pesquisa de trabalho de pesqiusa */
	public String projeto;
	
	/** Indica o orientador de trabalho de conclusão */
	public String orientador;
	
	/** Indica o tipo de vínculo */
	public String tipoVinculo;
	
	/** Indica a atividade de atuação do autor de trabalho de conclusão */
	public String atividadeAtuacao;
	
	/** Indica a expectativa de atuação do autor de trabalho de conclusão */
	public String expectativaAtuacao;
	
	/** Indica o tipo de entidade */
	public String tipoEntidade;
	
	public boolean trabalhoMesmaArea;
	
	/** Indica a participação do orientador principal na banca */
	public boolean orienPrincipalPartBanca;
	
	/** Representa os dados necessários para geração de relatório de membros de banca */
	public List<MembroRelatorioDto> banca;
	
	/** Representa os dados necessários para geração de relatório de financiador */
	public List<FinanciadorRelatorioDto> financiadores;
	
	/** Representa as produções associadas ao trabalho de conclusão */
	public List<ProducaoRelatorioDto> producoesAssociadas;
	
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
		
		if(obj instanceof TrabalhoConclusaoRelatorioDto){
			if(this.id != 0)
				return ((TrabalhoConclusaoRelatorioDto)obj).id == this.id;
		}
		return false;
	}

	public long getId() {
		return id;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		
		addTituloTopico("Trabalho de Conclusão");
		addTextoLabelConteudo("Título", nome);
		addTextoLabelConteudo("Autor", autor);
		addTextoLabelConteudo("Abreviatura", abreviatura);
		addTextoLabelConteudo(new String[]{"Tipo do Trabalho", "Data da Defesa"}, new Object[]{tipo, dataDefesa});
		addTextoLabelConteudo("Resumo", resumo);
		addTextoLabelConteudo("Palavras-Chave", palavrasChave);
		addTextoLabelConteudo("Abstract", abstractTrabalho);
		addTextoLabelConteudo("Keywords", keywords);
		addTextoLabelConteudo(	new String[]{"Volume", "Páginas"}, 
								new Object[]{volume, paginas});
		
		addTextoLabelConteudo("Idioma", idioma);
		addTextoLabelConteudo("Biblioteca Depositada", bibliotecaDepositada);
		
		addQuebraLinha();
		addSubTitulo("Contexto");
		addTextoLabelConteudo("Área de Concentração", area);
		addTextoLabelConteudo("Linha de Pesquisa", linha);
		addTextoLabelConteudo("Projeto de Pesquisa", projeto);

		addQuebraLinha();
		addSubTitulo("Banca Examinadora");
		addTextoLabelConteudo("Orientador", orientador);
		addTextoLabelConteudo("O orientador principal compôs a banca do discente?", orienPrincipalPartBanca ? "Sim" : "Não");
		
		addQuebraLinha();
		addTabela(	"Banca Examinadora", 
					new String[]{"Nome", "Categoria"}, 
					SucupiraUtil.getLinhasConteudo(new String[]{"nome", "categoria"},  banca));
		
		if(ValidatorUtil.isNotEmpty(financiadores)){
			addQuebraLinha();
			addSubTitulo("Financiadores");
			addTabela( "Financiadores",
						new String[]{"Tipo Documento", "Número do Documento", "Financiador", "Número de Meses"},
						SucupiraUtil.getLinhasConteudo(new String[]{"tipoDocumento", "numeroDocumento", "nome", "qtdMeses"}, financiadores));
		}

		if(ValidatorUtil.isNotEmpty(producoesAssociadas)){
			addQuebraLinha();
			addSubTitulo("Produções Associadas");
			addTabela(	"Produções Associadas", 
						new String[]{"Nome", "Tipo da Produção", "Subtipo da Produção"}, 
						SucupiraUtil.getLinhasConteudo(new String[]{"nome", "tipo", "subTipo"},  producoesAssociadas));
		}
		
		addQuebraLinha();
		addSubTitulo("Vínculo");
		addTextoLabelConteudo("Tipo de Vínculo Empregatício", tipoVinculo);
		addTextoLabelConteudo("Tipo de Instituição", tipoEntidade);
		addTextoLabelConteudo("Expectativa de Atuação", expectativaAtuacao);
		addTextoLabelConteudo("Mesma Área de Atuação", trabalhoMesmaArea);
		
		addQuebraLinha();
		
	}
}
