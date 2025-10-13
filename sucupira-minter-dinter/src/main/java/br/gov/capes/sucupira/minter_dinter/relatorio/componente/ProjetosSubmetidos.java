package br.gov.capes.sucupira.minter_dinter.relatorio.componente;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterInstituicao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.ProjetoMinterDinterAntigo;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;

public class ProjetosSubmetidos extends AbstractComponentSucupiraReport {

	private List<PropostaMinterDinter> projetos;
	private List<ProgramaMinterDinter> programas;
	private List<ProjetoMinterDinterAntigo> projetosAntigos;
	
	public ProjetosSubmetidos(List<PropostaMinterDinter> projetos, List<ProgramaMinterDinter> programas, List<ProjetoMinterDinterAntigo> projetosAntigos) {
		this.projetos = projetos;
		this.programas = programas;
		this.projetosAntigos = projetosAntigos;
	}
	
	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);

		addTituloSecao("PROJETOS SUBMETIDOS PELO PROGRAMA PROMOTOR");
		for (PropostaMinterDinter p : projetos){
			
			addTextoLabelConteudo(new String[]{"Número/Ano","Instituição Receptora"},
					new Object[]{p.getNumeroAno(),p.getIesReceptora() != null ? p.getIesReceptora().getNmPessoa() : " - "});
			addTextoLabelConteudo(new String[]{"Aprovado","Nível"},
					new Object[]{p.isAprovado() ? "Sim" : "Não",p.getTipo().getDescricao()});
			addTextoLabelConteudo(new String[]{"Número Total de Vagas Ofertadas","Data de Submissão"},
					new Object[]{p.getQtVagasPrevistas(),p.getDataCadastro()});
			
			addQuebraLinha();
			addLinha();
		}
		
		for (ProgramaMinterDinter p : programas){
			
			String nmFinalIesRecep = "";
			if (p.getInstituicoes() != null) {
				List<String> nmIesRecep = new ArrayList<>();
				for (MinterDinterInstituicao iesRecep : p.getInstituicoes())
					nmIesRecep.add(iesRecep.getInstituicao().getNmPessoa());
					
				nmFinalIesRecep = StringUtil.geraStringUnicaSeparadaPorVirgula(nmIesRecep);
			}
			
			addTextoLabelConteudo(new String[]{"Número/Ano","Instituição Receptora"},
					new Object[]{p.getCodigoProposta(),p.getInstituicoes() != null ? nmFinalIesRecep : " - "});
			addTextoLabelConteudo(new String[]{"Aprovado","Nível"},
					new Object[]{" - ",p.getTipoPrograma().getDescricao()});
			addTextoLabelConteudo(new String[]{"Número Total de Vagas Ofertadas","Data de Submissão"},
					new Object[]{" - "," - "});
			
			addQuebraLinha();
			addLinha();
		}
		
		for (ProjetoMinterDinterAntigo p : projetosAntigos){
		
			addTextoLabelConteudo(new String[]{"Número/Ano","Instituição Receptora"},
					new Object[]{" - ",p.getIesReceptora() != null ? p.getIesReceptora().getNmPessoa() : " - "});
			addTextoLabelConteudo(new String[]{"Aprovado","Nível"},
					new Object[]{p.isProjetoAprovado() ? "Sim" : "Não",p.getTipo().getDescricao()});
			addTextoLabelConteudo(new String[]{"Número Total de Vagas Ofertadas","Data de Submissão"},
					new Object[]{p.getQtVagasOfertadas(), p.getDhSubmissao() != null ? p.getDhSubmissao() : " - "});
			addTextoLabelConteudo(new String[]{"Data de Início do Curso Ofertado","Data de Término do Curso Ofertado"},
					new Object[]{p.getDhInicioCurso() != null ? p.getDhInicioCurso() : " - ", p.getDhFimCurso() != null ? p.getDhFimCurso() : " - "});
			
			addQuebraLinha();
			addLinha();
			
		}
		
		addQuebraPagina();
	}

}
