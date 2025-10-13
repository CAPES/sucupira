package br.gov.capes.sucupira.pcn.relatorio.componente;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocenteProjeto;
import br.gov.capes.sucupira.pcn.dominio.PropostaProjetoPesquisa;

/**
 * Entidade responsável pela criação da estrutura de relatório referente ao
 * Projeto de Pesquisa
 * 
 * @author Taeko Elias
 *
 */
public class ProjetoPesquisaRelatorioBuilder extends AbstractComponentSucupiraReport {
	
	private List<PropostaProjetoPesquisa> conteudo;
	
	/**
	 * Construtor parametrizado
	 * 
	 * @param conteudo
	 */
	public ProjetoPesquisaRelatorioBuilder(List<PropostaProjetoPesquisa> conteudo) {
		this.conteudo = conteudo;
	}


	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		
		addSubTopicoSecao("Corpo Docente - Projetos de Pesquisa");
		
		for (PropostaProjetoPesquisa projeto : conteudo){
			addLinha();
			
			addTextoLabelConteudo("Projeto de Pesquisa", projeto.getNome());
			addTextoLabelConteudo(new String[]{"Data de Início","Financiador"}, new Object[]{projeto.getInicio(),projeto.getDescricaoFinanciador()});
			addTextoLabelConteudo("Linha de Pesquisa", projeto.getPropostaLinha().getNome());
			addTextoLabelConteudo("Descrição", projeto.getDescricao());
			
			addQuebraLinha();
			
			montaMembrosProjeto(projeto);
			
			addQuebraLinha();
		}
		
		addQuebraPagina();
	}


	private void montaMembrosProjeto(PropostaProjetoPesquisa projeto) throws DocumentException {
		List<Object[]> membros = new ArrayList<Object[]>();
		
		for (PropostaDocenteProjeto docente : projeto.getDocentes())
			membros.add(new Object[]{docente.getPropostaDocente().getPessoa().getNome(),docente.getPropostaDocente().getCategoria().getDenominacao(),docente.isResponsavel()?"SIM":"NÃO"});
		
		addTabela("Docente(s) na Equipe do Projeto de Pesquisa", new String[]{"Nome","Categoria","Responsável?"}, membros);
	}

}
