package br.gov.capes.sucupira.coletaonline.relatorios.util;

import java.io.FileNotFoundException;
import java.util.Date;
import java.util.List;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;

/**
 * Dados necessários para geração de um relatório contendo discente
 * 
 * @author Jusabe Samuel
 *
 */
public class DiscenteRelatorioDto extends PessoaRelatorioDto{

	/** Identificador da entidade */
	public long id;
	
	/** Indica o nível de ensino */
	public String nivel;
	
	/** Indica o curso relacionado ao Discente */
	public String curso;
	
	/** Indica a data de matrícula do Discente */
	public Date dataMatricula;
	
	/** Identificador do tipo de situação */
	public long idTpSituacao;
	
	/** Indica a situação do Discente */
	public String situacao;
	
	/** Indica a data em relação a situação do Discente */
	public Date dataSituacao;
	
	/** Indica o título de trabalho de conclusão */
	public String nomeTrabalho;
	
	public Date dataDefesa;
	
	/** Verifica se possui autorização */
	public boolean possuiAutorizacao;
	
	/** Representa os orientadores em relação ao Discente */
	public List<MembroRelatorioDto> orientadores;
	
	/** Representa as bolsas em relação ao Discente */
	public List<AddBolsaDiscenteDto> bolsas;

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
		
		if(obj instanceof DiscenteRelatorioDto){
			if(this.id != 0)
				return ((DiscenteRelatorioDto)obj).id == this.id;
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
		
		addTituloTopico("Discente: "+nome);
		addTextoLabelConteudo("Abreviatura", abreviatura);
		addTextoLabelConteudo("Nacionalidade", nacionalidade);
		addTextoLabelConteudo(	new String[]{"Data de Nascimento", "Sexo"},  
								new Object[]{dataNascimento, getDsSexo()});
		
		addTextoLabelConteudo("E-mail", email);
		
		addTextoLabelConteudo(	new String[]{"Tipo de Documento", "Número do Documento"},  
								new Object[]{tipoDocumento, TipoIdentificadorRegistrado.formatarDocumento(numeroDocumento, idTipoDocumento)});
		
		addTextoLabelConteudo("País do Documento", paisDocumento);
		
		addQuebraLinha(2);
		addSubTitulo("Dados Instituicionais");
		
		addTextoLabelConteudo(	new String[]{"Nível", "Data de Matrícula"},  
								new Object[]{nivel, dataMatricula});
		
		addTextoLabelConteudo(	new String[]{"Situação", "Data da Situação"},  
								new Object[]{situacao, dataSituacao});
		
		addTextoLabelConteudo("Curso", curso);
		
		addTextoLabelConteudo("Possui autorização para complementação de bolsa", possuiAutorizacao);
		
		if(idTpSituacao == DiscenteSituacao.TITULADO || idTpSituacao == DiscenteSituacao.MUDANCA_COM_DEFESA){
			addTextoLabelConteudo("Trabalho de Conclusão", nomeTrabalho);
			addTextoLabelConteudo("Data da defesa", dataDefesa);
		}
		
		addQuebraLinha();
		addTabela(	"Orientações", 
					new String[]{"Nome", "Categoria", "Período", "Principal"}, 
					SucupiraUtil.getLinhasConteudo(new String[]{"nome", "categoria", "periodo", "principalResponsavel"}, orientadores));
		
		addQuebraLinha();
		addTabela(	"Bolsas", 
					new String[]{"Financiador", "Programa Fomento", "IES", "Situação", "Período"}, 
					SucupiraUtil.getLinhasConteudo(	new String[]{"nomeDocumentoFinanciador", "nomeSiglaProgramaCapes", "sgIes", "situacao", "periodo"}, 
													bolsas));
		
	}
}
