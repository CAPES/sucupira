package br.gov.capes.sucupira.pcn.relatorio.componente;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.pcn.dominio.AssociacaoCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;
import br.gov.capes.sucupira.pcn.dominio.TipoHistoricoCurso;

/**
 * Entidade responsável pela criação da estrutura de relatório referente ao curso
 * 
 * @author Taeko Elias
 *
 */
public class CursoRelatorioBuilder extends AbstractComponentSucupiraReport {

	private PropostaCurso conteudo;

	/**
	 * Construtor parametrizado
	 * 
	 * @param conteudo
	 * @param disciplinas
	 */
	public CursoRelatorioBuilder(PropostaCurso conteudo) {
		this.conteudo = conteudo;
	}


	@Override
	public void montaEstruturaComponenteRelatorio(Document report) throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);

		addTabela("CURSO DE "+conteudo.getGrauAcademico().getDenominacao(), 
				new String[]{"Nome","Grau Acadêmico","Situação", "Histórico do Curso na CAPES*"}, 
				getDadosPreenchimento());
		
		if(conteudo.getTipoHistorico() == TipoHistoricoCurso.REAPRESENTACAO_PROPOSTA || conteudo.getTipoHistorico() == TipoHistoricoCurso.NOVA_PROPOSTA) {
			
			addQuebraLinha();
			
			addTabela("*IDENTIFICAÇÃO DE PROGRAMA(S) EXISTENTES(S) A QUE O CURSO ESTÁ VINCULADO", 
					new String[]{"Código", "Nota", "Nome do Programa", "Grau Acadêmico", "Situação", "Início do Funcionamento"}, 
					getDadosPreenchimentoProgramasExistentes());
			
		}
		
		if (conteudo.getTipoHistorico() == TipoHistoricoCurso.DESMEMBRAMENTO_CURSO
				|| conteudo.getTipoHistorico() == TipoHistoricoCurso.FUSAO_CURSO){
			
			addQuebraLinha();
			
			addTabela("*IDENTIFICAÇÃO DE PROGRAMA(S) EXISTENTE(S) PARA DESMEMBRAMENTO(S)/FUSÃO(ÕES)", 
					new String[]{"Código","Nome do Programa", "Grau Acadêmico", "Situação","Início do Funcionamento"}, 
					getDadosPreenchimentoDesmenbramentoFusao());
		}
		
		addQuebraPagina();
	}


	private List<Object[]> getDadosPreenchimento() {
		String nome = ValidatorUtil.isNotEmpty(conteudo.getNomeCurso()) ? conteudo.getNomeCurso() : "-";
		String grau = ValidatorUtil.isNotEmpty(conteudo.getGrauAcademico()) ? conteudo.getGrauAcademico().getDenominacao() : "-";
		String situacao = conteudo.getDenominacaoSituacao();
		String historico = new TipoHistoricoCurso(conteudo.getTipoHistorico()).getDescricao();
		
		List<Object[]> dados = new ArrayList<Object[]>();
		dados.add(new Object[]{nome,grau,situacao,historico});
		return dados;
	}
	
	/**
	 * Método responsável pelo preechimento de dados dos cursos em Desmembramento/Fusão
	 * 
	 * @return
	 */
	private List<Object[]> getDadosPreenchimentoProgramasExistentes() {
		List<Object[]> ds = new ArrayList<Object[]>();
		
		if(conteudo.getPropostaPrograma().getPrograma().getCursos() != null) {
			for(Curso curso : conteudo.getPropostaPrograma().getPrograma().getCursos()){
	
				String codigo = ValidatorUtil.isNotEmpty(conteudo.getPropostaPrograma().getPrograma().getCodigo()) ? conteudo.getPropostaPrograma().getPrograma().getCodigo(): "-";
				String nome = ValidatorUtil.isNotEmpty(curso.getNome()) ? curso.getNome() : "-";
				String grau = ValidatorUtil.isNotEmpty(curso.getGrauAcademico().getDenominacao()) ? curso.getGrauAcademico().getDenominacao() : "-";
				String nota = curso.getCursoConceito().getCsConceito();
				String situacao = "-";
	
				if (curso.getSituacaoCurso().getTipoSituacao().getId() == TipoSituacao.PROJETO)
					situacao = "Em Projeto";
				else if (curso.getSituacaoCurso().getTipoSituacao().getId() == TipoSituacao.EM_FUNCIONAMENTO)
					situacao = "Em Funcionamento";
				else if (curso.getSituacaoCurso().getTipoSituacao().getId() == TipoSituacao.CADASTRO_EM_ANDAMENTO)
					situacao = "Cadastro em Andamento";
				else if (curso.getSituacaoCurso().getTipoSituacao().getId() == TipoSituacao.DESATIVADO)
					situacao = "Desativado";
				else if (curso.getSituacaoCurso().getTipoSituacao().getId() == TipoSituacao.EM_DESATIVACAO)
					situacao = "Em Desativação";
	
				String data = "-";
	
				if (curso.getInicioFuncionamento() != null)
					data = StringUtil.formataData(curso.getInicioFuncionamento());
				
				ds.add(new Object[]{codigo,nota, nome, grau, situacao,data});
	
			}
		} else {
			String codigo = "-";
			String nome = "-";
			String grau = "-";
			String nota = "-";
			String situacao = "-";
			String data = "-";
			
			ds.add(new Object[]{codigo,nota, nome, grau, situacao,data});
		}

		return ds;
	}

	/**
	 * Método responsável pelo preechimento de dados dos cursos em Desmembramento/Fusão
	 * 
	 * @return
	 */
	private List<Object[]> getDadosPreenchimentoDesmenbramentoFusao() {
		List<Object[]> ds = new ArrayList<Object[]>();

		for (AssociacaoCurso assCurso : conteudo.getAssociacoesCurso()){

			Programa programa = assCurso.getCurso().getPrograma();

			String codigo = ValidatorUtil.isNotEmpty(programa.getCodigo()) ? programa.getCodigo() : "-";
			String nome = ValidatorUtil.isNotEmpty(programa.getNome()) ? programa.getNome() : "-";
			String grau = ValidatorUtil.isNotEmpty(assCurso.getCurso().getGrauAcademico().getDenominacao()) ? assCurso.getCurso().getGrauAcademico().getDenominacao() : "-";
			String situacao = "-";

			if (programa.getSituacaoPrograma().getTipoSituacao().getId() == TipoSituacao.PROJETO)
				situacao = "Em Projeto";
			else if (programa.getSituacaoPrograma().getTipoSituacao().getId() == TipoSituacao.EM_FUNCIONAMENTO)
				situacao = "Em Funcionamento";
			else if (programa.getSituacaoPrograma().getTipoSituacao().getId() == TipoSituacao.CADASTRO_EM_ANDAMENTO)
				situacao = "Cadastro em Andamento";
			else if (programa.getSituacaoPrograma().getTipoSituacao().getId() == TipoSituacao.DESATIVADO)
				situacao = "Desativado";
			else if (programa.getSituacaoPrograma().getTipoSituacao().getId() == TipoSituacao.EM_DESATIVACAO)
				situacao = "Em Desativação";
			else
				situacao = "-";

			String data = "-";

			if (programa.getDataInicioFuncionamento() != null)
				data = StringUtil.formataData(programa.getDataInicioFuncionamento());

			ds.add(new Object[]{codigo, nome, grau, situacao, data});

		}

		return ds;
	}

}
