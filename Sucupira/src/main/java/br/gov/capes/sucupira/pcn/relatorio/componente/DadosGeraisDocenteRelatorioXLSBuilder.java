package br.gov.capes.sucupira.pcn.relatorio.componente;

import java.util.Calendar;
import java.util.List;
import java.util.Map;

import br.gov.capes.arq.report.ParametrosRelatorio;
import br.gov.capes.arq.report.pdf.CabecalhoTabela;
import br.gov.capes.arq.report.xls.AbstractXlsReportBuilder;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo_pre.dominio.NomeAbntPre;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocente;

/**
 * Responsável pela criação da estrutura do relatório referente aos dados gerais de 
 * Docente
 * 
 * @author Taeko Elias
 *
 */
public class DadosGeraisDocenteRelatorioXLSBuilder extends AbstractXlsReportBuilder<PropostaDocente>{

	/** Representa as colunas no relatório */
	private List<PropostaDocente> conteudo;
	
	/** Representa a participação de Docentes */
	private Map<Long, Map<Boolean, Long>> qntParticipacaoDocente; 
	
	/** Representa as Disciplinas associadas aos Docentes */
	private Map<Long, Long> qntDisciplinasDocente;
	
	/**
	 * Construtor parametrizado 
	 * 
	 * @param conteudo
	 * @param qntParticipacaoDocente
	 * @param qntDisciplinasDocente
	 */
	public DadosGeraisDocenteRelatorioXLSBuilder(List<PropostaDocente> conteudo, Map<Long, Map<Boolean, Long>> qntParticipacaoDocente,
			Map<Long, Long> qntDisciplinasDocente) {
		
		this.conteudo = conteudo;
		this.qntDisciplinasDocente = qntDisciplinasDocente;
		this.qntParticipacaoDocente = qntParticipacaoDocente;
	}

	@Override
	public void buildHeader() {
		addCustomHeader(indicesTabela());
		
	}

	private CabecalhoTabela[] indicesTabela(){
		CabecalhoTabela[] indices = new CabecalhoTabela[6];
		
		indices[0] = new CabecalhoTabela("Dados Pessoais",
				new CabecalhoTabela[]{
					new CabecalhoTabela("Nome"), 
					new CabecalhoTabela("E-mail"), 
					new CabecalhoTabela("Abreviatura(s)")});

		indices[1] = new CabecalhoTabela("Vínculo",
				new CabecalhoTabela[]{
					new CabecalhoTabela("Categoria"), 
					new CabecalhoTabela("Horas de Dedicação Semanal",
						new CabecalhoTabela[]{
							new CabecalhoTabela("Instituição"),
							new CabecalhoTabela("Programa")
						}), 
					new CabecalhoTabela("Instituição"),
					new CabecalhoTabela("Data de início do Vínculo com a IES")});
		
		indices[2] = new CabecalhoTabela("Titulação",
				new CabecalhoTabela[]{
					new CabecalhoTabela("Nível"),
					new CabecalhoTabela("Ano"),
					new CabecalhoTabela("País"),
					new CabecalhoTabela("Instituição")});
		
		
		indices[3] = new CabecalhoTabela("Orientações Concluídas",
				new CabecalhoTabela[]{
					new CabecalhoTabela("Graduação", 
							new CabecalhoTabela[]{
								new CabecalhoTabela("IC"),
								new CabecalhoTabela("TCC")}),
					new CabecalhoTabela("Pós-Graduação", 
							new CabecalhoTabela[]{
								new CabecalhoTabela("ESP"),
								new CabecalhoTabela("MP"),
								new CabecalhoTabela("ME"),
								new CabecalhoTabela("DO"),
								new CabecalhoTabela("DR")})});

		indices[4] = new CabecalhoTabela("Disciplinas");
		
		indices[5] = new CabecalhoTabela("Participação em Projetos de Pesquisa",
				new CabecalhoTabela[]{
					new CabecalhoTabela("Total em Andamento*"),
					new CabecalhoTabela("Na Proposta**",
							new CabecalhoTabela[]{
								new CabecalhoTabela("Total"),
								new CabecalhoTabela("Responsável"),
								new CabecalhoTabela("Membro")
					})
		});

		return indices;
	}
	
	@Override
	public void buildBody(ParametrosRelatorio parametros) {
		buildRows(conteudo);
		addRodapeAtividades();
	}

	@Override
	public void buildRow(PropostaDocente obj) {
		
		String nome = obj.getPessoa().getNome();
		String email = obj.getPessoa().getCorreioEletronico().getDsCorreioEletronico();
		String abreviatura = "-";
		
		for (NomeAbntPre abrev : obj.getPessoa().getNomesAbreviados()){
			if(abreviatura.equals("-"))
				abreviatura = abrev.getNmAbreviadoAbnt();
			else
				abreviatura += "; "+abrev.getNmAbreviadoAbnt();
		}
		
		String categoria = obj.getCategoria().getDenominacao();
		Long iesHoras = obj.getHorasDedicacaoIes();
		Long programaHoras = obj.getHorasDedicacaoPrograma();
		String iesVinculo = obj.getPessoaJuridica().getNmPessoa();
		String grau = obj.getPessoa().getTituloPessoaFisica().getGrauAcademico().getDenominacao();
		
		Calendar cal = Calendar.getInstance();
		cal.setTime(obj.getPessoa().getTituloPessoaFisica().getDataFimTitulo());
		
		String data = String.valueOf(cal.get(Calendar.YEAR));
		String pais = ValidatorUtil.isNotEmpty(obj.getPessoa().getTituloPessoaFisica().getInstituicaoEnsino().getPais()) ? obj.getPessoa().getTituloPessoaFisica().getInstituicaoEnsino().getPais().getNmPais() : "-";
		String iesTitulacao = obj.getPessoa().getTituloPessoaFisica().getInstituicaoEnsino().getNmPessoa();
		
		Map<Boolean,Long> proj = qntParticipacaoDocente.get(obj.getId());

		Long respProj = 0L;
		Long partProj = 0L;
		if (proj != null){
			respProj = proj.get(Boolean.TRUE);
			partProj = proj.get(Boolean.FALSE);
		}
		
		addRow(new Object[]{nome,email,abreviatura,categoria,iesHoras,programaHoras,iesVinculo,obj.getDtInicioVinculoIes(),grau,data,pais,iesTitulacao,obj.getQtdOrientandoIniciacao(),
				obj.getQtdOrientandoProjetoFinal(), obj.getQtdOrientandoEspecializacao(),obj.getQtdOrientandoMestradoProf(),obj.getQtdOrientandoMestrado(),
				obj.getQtdOrientandoDoutorado(), obj.getQtdOrientandoDoutoradoProf(), qntDisciplinasDocente.get(obj.getId()), obj.getQtdParticipacaoProjeto(), 
				respProj+partProj,respProj,partProj});		
	}

	/**
	 * Método responsável na criação do rodapé do formulário
	 * 
	 * @return
	 */
	private void addRodapeAtividades(){

		addRow("");
		addRow("IC: Iniciação Científica");
		addRow("TCC: Trabalho de Conclusão de Curso");
		addRow("ESP: Especialização");
		addRow("MP: Mestrado Profissional");
		addRow("ME: Mestrado");
		addRow("DO: Doutorado");
		addRow("DR: Doutorado Profissional");
		addRow(" *Quantitativo declarado no preenchimento da proposta relativo a todos os projetos em andamento que o(a) docente participa, independente se em proposta de programa/curso novo ou ativo no SNPG.");
		addRow("**Quantitativo consolidado com base em todos os projetos que o(a) docente foi citado(a) como membro  na proposta.");
	}
}
