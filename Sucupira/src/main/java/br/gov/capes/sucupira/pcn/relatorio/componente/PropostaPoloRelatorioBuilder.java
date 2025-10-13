package br.gov.capes.sucupira.pcn.relatorio.componente;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.sucupira.pcn.dominio.PropostaPolo;

/**
 * Entidade responsável pela criação da estrutura de relatório referente a polos
 */
public class PropostaPoloRelatorioBuilder extends AbstractComponentSucupiraReport {
	
	private List<PropostaPolo> conteudo;
	
	public PropostaPoloRelatorioBuilder(List<PropostaPolo> conteudo) {
		this.conteudo = conteudo;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		addTabela("POLOS EAD", new String[]{"Nome do Polo", "Endereço", "Mantenedor", "Responsável", "E-mail", "Telefone"}, getDadosPreenchimentoPolo());
		addQuebraPagina(); 
	}

	private List<Object[]> getDadosPreenchimentoPolo() {
		List<Object[]> dados = new ArrayList<Object[]>();
		for(PropostaPolo polo : conteudo){
			String nomePolo = polo.getNomePolo();
			String endereco = polo.getEnderecoCompleto();
			String nomeMantenedor = polo.getMantenedor() != null ? polo.getMantenedor().getNmPessoa() : polo.getNomeMantenedor();
			String nomeResponsavel = polo.getNomeResponsavelPolo() == null ? "" : polo.getNomeResponsavelPolo();
			String emailResponsavel = polo.getEmailMantenedor() == null ? "" : polo.getEmailMantenedor();
			String telefoneResponsavel = polo.getTelefoneMantenedor() == null ? "" : polo.getTelefoneMantenedor();
			dados.add(new Object[]{nomePolo, endereco, nomeMantenedor, nomeResponsavel, emailResponsavel, telefoneResponsavel});
		}
		
		return dados;
	}

}
