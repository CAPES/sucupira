package br.gov.capes.sucupira.coletaonline.relatorios.util;

import java.io.FileNotFoundException;
import java.util.List;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;

/**
 * Dados necessários para geração de um relatório contendo proposta do programa
 * 
 * @author Jusabe Samuel
 *
 */
public class PropostaProgramaRelatorioDto extends AbstractComponentSucupiraReport {
	
	/** Identificador da entidade */
	public long id;
	
	/** Indica o nome do proposta */
	public String nome;
	
	/** Indica o conteúdo de proposta */
	public String conteudo;
	
	/** Indica a ordem de proposta */
	public long ordem;

	/** Representa os dados necessários para criação de relatório de detalhe de programa */
	public List<PropostaProgramaRelatorioDto> listaDetalhe;
	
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
		
		if(obj instanceof PropostaProgramaRelatorioDto){
			if(this.id != 0)
				return ((PropostaProgramaRelatorioDto)obj).id == this.id;
		}
		return false;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		
		addTituloTopico(nome);
		
		if(listaDetalhe != null){
			for(PropostaProgramaRelatorioDto d : listaDetalhe){
				addSubTitulo(d.nome);
				addTexto(d.conteudo);
			}
		}
		
		addQuebraLinha();
		
	}
}
