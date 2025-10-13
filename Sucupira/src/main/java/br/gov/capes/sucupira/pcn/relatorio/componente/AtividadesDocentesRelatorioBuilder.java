package br.gov.capes.sucupira.pcn.relatorio.componente;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.report.pdf.CabecalhoTabela;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocente;

/**
 * Entidade responsávle pela criação do relatório de atividades de Docentes
 * 
 * @author Taeko Elias
 *
 */
public class AtividadesDocentesRelatorioBuilder extends AbstractComponentSucupiraReport {

	private List<PropostaDocente> conteudo;
	
	/** Representa a quantidade de participações do Docente */
	private Map<Long, Map<Boolean, Long>> qntParticipacaoDocente;
	
	/** Representa a quantidade de Disciplinas referente ao Docente */
	private Map<Long, Long> qntDisciplinasDocente;
	
	/**
	 * Construtor parametrizado
	 * 
	 * @param conteudo
	 * @param qntParticipacaoDocente
	 * @param qntDisciplinasDocente
	 */
	public AtividadesDocentesRelatorioBuilder(List<PropostaDocente> conteudo, Map<Long, Map<Boolean, Long>> qntParticipacaoDocente, Map<Long, Long> qntDisciplinasDocente) {
		this.conteudo = conteudo;
		this.qntParticipacaoDocente = qntParticipacaoDocente;
		this.qntDisciplinasDocente = qntDisciplinasDocente;
	}


	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		
		addSubTopicoSecao("Corpo Docente - Atividades de Formação (Orientação, disciplinas, projetos)");
		
		List<Object[]> content = getPreenchimentoTabela();
		
		addTabela(indicesTabela(), ValidatorUtil.isEmpty(content) ? new ArrayList<Object[]>(): content, getTamanhoColunas());
		addLegenda(getRodapeAtividades(), 1);
		
		addQuebraPagina();
	}
	
	private CabecalhoTabela[] indicesTabela(){
		CabecalhoTabela[] indices = new CabecalhoTabela[5];
		indices[0] = new CabecalhoTabela("Nome");
		indices[1] = new CabecalhoTabela("Categoria");
		indices[2] = new CabecalhoTabela("Orientações Concluídas");
		indices[3] = new CabecalhoTabela("Disciplinas");
		indices[4] = new CabecalhoTabela("Participação em Projetos de Pesquisa");
		
		indices[2].setFilhos(new CabecalhoTabela[2]);
		indices[2].getFilhos()[0] = new CabecalhoTabela("Graduação");
		indices[2].getFilhos()[0].setFilhos(new CabecalhoTabela[2]);
		indices[2].getFilhos()[0].getFilhos()[0] = new CabecalhoTabela("IC");
		indices[2].getFilhos()[0].getFilhos()[1] = new CabecalhoTabela("TCC");
		indices[2].getFilhos()[1] = new CabecalhoTabela("Pós-Graduação");
		indices[2].getFilhos()[1].setFilhos(new CabecalhoTabela[5]);
		indices[2].getFilhos()[1].getFilhos()[0] = new CabecalhoTabela("ESP");
		indices[2].getFilhos()[1].getFilhos()[1] = new CabecalhoTabela("MP");
		indices[2].getFilhos()[1].getFilhos()[2] = new CabecalhoTabela("ME");
		indices[2].getFilhos()[1].getFilhos()[3] = new CabecalhoTabela("DO");
		indices[2].getFilhos()[1].getFilhos()[4] = new CabecalhoTabela("DR");
		
		indices[4].setFilhos(new CabecalhoTabela[2]);
		indices[4].getFilhos()[0] = new CabecalhoTabela("Total em Andamento*");
		indices[4].getFilhos()[1] = new CabecalhoTabela("Na Proposta**");
		indices[4].getFilhos()[1].setFilhos(new CabecalhoTabela[3]);
		indices[4].getFilhos()[1].getFilhos()[0] = new CabecalhoTabela("Total");
		indices[4].getFilhos()[1].getFilhos()[1] = new CabecalhoTabela("Responsável");
		indices[4].getFilhos()[1].getFilhos()[2] = new CabecalhoTabela("Membro");
		
		return indices;
	}
	
	private int[] getTamanhoColunas(){
		int[] tamanhos = new int[14];
		tamanhos[0] = 20;
		tamanhos[2] = 4;
		tamanhos[3] = 4;
		tamanhos[4] = 4;
		tamanhos[5] = 4;
		tamanhos[6] = 4;
		tamanhos[7] = 4;
		tamanhos[8] = 4;
		tamanhos[10] = 5;
		tamanhos[11] = 10;
		tamanhos[12] = 7;
		
		return tamanhos;
	}
	
	private List<Object[]> getPreenchimentoTabela(){
		List<Object[]> dados  = new ArrayList<Object[]>();
		
		for (PropostaDocente doc : conteudo){
			Map<Boolean,Long> proj = qntParticipacaoDocente.get(doc.getId());

			Long respProj = 0L;
			Long partProj = 0L;
			if (proj != null){
				respProj = proj.get(Boolean.TRUE);
				partProj = proj.get(Boolean.FALSE);
			}
			
			dados.add(new Object[]{doc.getPessoa().getNome(),
								   doc.getCategoria().getDenominacao(),
								   doc.getQtdOrientandoIniciacao(),
								   doc.getQtdOrientandoProjetoFinal(),
								   doc.getQtdOrientandoEspecializacao(),
								   doc.getQtdOrientandoMestradoProf(),
								   doc.getQtdOrientandoMestrado(),
								   doc.getQtdOrientandoDoutorado(),
								   doc.getQtdOrientandoDoutoradoProf(),
								   qntDisciplinasDocente.get(doc.getId()),
								   doc.getQtdParticipacaoProjeto(),
								   respProj+partProj,
								   respProj,
								   partProj});
		}
		return dados;
	}
	
	/**
	 * Método responsável pela construção do rodapé do relatório de atividades do Docente
	 * 
	 * @return
	 */
	public String[] getRodapeAtividades(){
		return new String[]{"IC: Iniciação Científica",
							"TCC: Trabalho de Conclusão de Curso",
							"ESP: Especialização",
							"MP: Mestrado Profissional", "DR: Doutorado Profissional",
							"ME: Mestrado Acadêmico","DO: Doutorado Acadêmico",
							" *Quantitativo declarado no preenchimento da proposta relativo a todos os projetos em andamento que o(a) docente participa, independente se em proposta de programa/curso novo ou ativo no SNPG.",
							"**Quantitativo consolidado com base em todos os projetos que o(a) docente foi citado(a) como membro  na proposta."};
	}
	
}
