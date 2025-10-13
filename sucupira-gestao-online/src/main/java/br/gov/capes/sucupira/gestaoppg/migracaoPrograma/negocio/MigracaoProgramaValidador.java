package br.gov.capes.sucupira.gestaoppg.migracaoPrograma.negocio;

import java.io.Serializable;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.factory_dao.facade.FacadeFabricaDao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.BancaExaminadora;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.coletaonline.dominio.DisciplinaAreaConcentracao;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteTurma;
import br.gov.capes.sucupira.coletaonline.dominio.FinanciadorProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.MembroProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProducaoRelevante;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoLinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoFinanciador;
import br.gov.capes.sucupira.coletaonline.dominio.Turma;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaMinterDinterDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dao.MigracaoProgramaDao;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.MigracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.TipoMigracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.helper.MigracaoProgramaHelper;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;

@Named
public class MigracaoProgramaValidador implements Serializable{
	
	enum MensagemValidacaoDadosGerais {
		
		/** Existe(m) solicitação(ões) em andamento para o programa de origem. */
		MSG01("Existe(m) solicitação(ões) em andamento para o programa de origem."),
		/** Existe(m) proposta(s) de curso novo em andamento para o programa de origem. */
		MSG02("Existe(m) proposta(s) de curso novo em andamento para o programa de origem."),
		/** Existe(m) programa(s) minter/dinter em andamento para o programa de origem. */
		MSG03("Existe(m) programa(s) minter/dinter em andamento para o programa de origem."),
		/** O programa de origem e destino devem ser diferentes. */
		MSG04("O programa de origem e destino devem ser diferentes."),
		/** Para migração do tipo %s a instituição de destino deve ser diferenta da instituição de origem. */
		MSG05("Para migração do tipo %s a instituição de destino deve ser diferenta da instituição de origem.");
		
		private String mensagem;
		
		private MensagemValidacaoDadosGerais(String mensagem) {
			this.mensagem = mensagem;
		}
	}
	
	enum MensagemValidacaoDiscente {
		/** O trabalho de conclusão do(a) discente %s não foi selecionado. */
		MSG01("O trabalho de conclusão do(a) discente %s não foi selecionado.");
		
		private String mensagem;
		
		private MensagemValidacaoDiscente(String mensagem) {
			this.mensagem = mensagem;
		}
	}
	
	enum MensagemValidacaoLinhaPesquisa {
		/** A área de concentração associada a linha de pesquisa %s não foi selecionada. */
		MSG01("A área de concentração associada a linha de pesquisa %s não foi selecionada.");
		
		private String mensagem;
		
		private MensagemValidacaoLinhaPesquisa(String mensagem) {
			this.mensagem = mensagem;
		}
	}
	
	enum MensagemValidacaoDisciplina {
		/** A área de concentração %s associada a disciplina %s não foi selecionada. */
		MSG01("A área de concentração %s associada a disciplina %s não foi selecionada.");
		
		private String mensagem;
		
		private MensagemValidacaoDisciplina(String mensagem) {
			this.mensagem = mensagem;
		}
	}
	
	enum MensagemValidacaoProjetoPesquisa {
		/** A linha de pesquisa %s do projeto %s não foi selecionada. */
		MSG01("A linha de pesquisa %s do projeto %s não foi selecionada."),
		/** O membro responsável do projeto %s não foi selecionado. */
		MSG02("O membro %s do projeto %s não foi selecionado."),
		/** O financiador %s associado ao projeto de pesquisa %s não foi selecionado. */
		MSG03("O financiador %s associado ao projeto de pesquisa %s não foi selecionado.");
		
		private String mensagem;
		
		private MensagemValidacaoProjetoPesquisa(String mensagem) {
			this.mensagem = mensagem;
		}
	}
	
	enum MensagemValidacaoTurma {
		/** O docente responsável pela turma %s não foi selecionado. */
		MSG01("O docente %s da turma %s não foi selecionado."),
		/** A disciplina %s associada a turma %s não foi selecionada. */
		MSG02("A disciplina %s associada a turma %s não foi selecionada.");
		
		private String mensagem;
		
		private MensagemValidacaoTurma(String mensagem) {
			this.mensagem = mensagem;
		}
	}

	enum MensagemValidacaoProducao {
		/** O autor principal da produção %s não foi selecionado. */
		MSG01("O autor principal da produção %s não foi selecionado."),
		/** A produção %s está associada a área de concentração %s que não foi selecionada. */
		MSG02("A produção %s está associada a área de concentração %s que não foi selecionada."),
		/** A produção %s está associada a linha de pesquisa %s que não foi selecionada. */
		MSG03("A produção %s está associada a linha de pesquisa %s que não foi selecionada."),
		/** A produção %s está associada ao projeto de pesquisa %s que não foi selecionado. */
		MSG04("A produção %s está associada ao projeto de pesquisa %s que não foi selecionado.");
		
		private String mensagem;
		
		private MensagemValidacaoProducao(String mensagem) {
			this.mensagem = mensagem;
		}
	}
	
	enum MensagemValidacaoProducaoRelevante {
		/** O autor principal da produção %s não foi selecionado. */
		MSG01("O autor principal da produção %s não foi selecionado."),
		/** A produção %s está associada a área de concentração %s que não foi selecionada. */
		MSG02("A produção %s está associada a área de concentração %s que não foi selecionada."),
		/** A produção %s está associada a linha de pesquisa %s que não foi selecionada. */
		MSG03("A produção %s está associada a linha de pesquisa %s que não foi selecionada."),
		/** A produção %s está associada ao projeto de pesquisa %s que não foi selecionado. */
		MSG04("A produção %s está associada ao projeto de pesquisa %s que não foi selecionado.");
		
		private String mensagem;
		
		private MensagemValidacaoProducaoRelevante(String mensagem) {
			this.mensagem = mensagem;
		}
	}
	
	enum MensagemValidacaoTrabalhoConclusao {
		/** O trabalho de conclusão %s está associada a área de concentração %s que não foi selecionada. */
		MSG01("O trabalho de conclusão %s está associada a área de concentração %s que não foi selecionada."),
		/** O trabalho de conclusão %s está associada a linha de pesquisa %s que não foi selecionada. */
		MSG02("O trabalho de conclusão %s está associada a linha de pesquisa %s que não foi selecionada."),
		/** O trabalho de conclusão %s está associada ao projeto de pesquisa %s que não foi selecionado. */
		MSG03("O trabalho de conclusão %s está associada ao projeto de pesquisa %s que não foi selecionado."),
		/** O autor principal do trabalho de conclusão %s não foi selecionado. */
		MSG04("O autor principal do trabalho de conclusão %s não foi selecionado."),
		/** O orientador(a) %s do(a) discente %s não foi selecionado. */
		MSG05("O orientador(a) %s do(a) discente %s não foi selecionado."),
		/** O membro da banca %s do trabalho de conclusão %s não foi selecionado. */
		MSG06("O membro da banca %s do trabalho de conclusão %s não foi selecionado."),
		/** O financiador %s associado ao trabalho de conclusão %s não foi selecionado. */
		MSG07("O financiador %s associado ao trabalho de conclusão %s não foi selecionado.");
		
		private String mensagem;
		
		private MensagemValidacaoTrabalhoConclusao(String mensagem) {
			this.mensagem = mensagem;
		}
	}
	
	@Inject
	private SolicitacaoCoordenadorDao solicitacaoDao;
	
	@Inject
	private ProgramaMinterDinterDao minterDinterDao;
	
	@Inject
	private MigracaoProgramaDao dao;
	
	public void valida(MigracaoPrograma migracao) throws NegocioException{
		
		ListaMensagens erros = new ListaMensagens();
		
		erros.addAll(validaDadosGerais(migracao));
		
		erros.addAll(validaDiscente(migracao.getDiscentes(),migracao.getTrabalhosConclusao()));
		
		erros.addAll(validaLinhaPesquisa(migracao.getLinhasPesquisa(), migracao.getAreasConcentracao()));
		
		erros.addAll(validaDisciplina(migracao.getDisciplinas(), migracao.getAreasConcentracao()));
		
		List<RelacionamentoPessoa> relacionamentos = MigracaoProgramaHelper.getRelacionamentosSelecionados(migracao);
		
		erros.addAll(validaProjetoPesquisa(migracao.getProjetosPesquisa(), migracao.getLinhasPesquisa(), 
				migracao.getFinanciadores(), relacionamentos, migracao.getDiscentes()));
		
		erros.addAll(validaTurma(migracao.getTurmas(), migracao.getDisciplinas(), relacionamentos));
		
		erros.addAll(validaProducao(migracao.getProducoes(), migracao.getAreasConcentracao(), 
				migracao.getLinhasPesquisa(), migracao.getProjetosPesquisa(), relacionamentos));
		
		erros.addAll(validaProducaoRelevante(migracao.getProducoesRelevantes(), migracao.getAreasConcentracao(), 
				migracao.getLinhasPesquisa(), migracao.getProjetosPesquisa(), relacionamentos));
		
		erros.addAll(validaTrabalhoConclusao(migracao.getTrabalhosConclusao(), migracao.getAreasConcentracao(), 
				migracao.getLinhasPesquisa(), migracao.getProjetosPesquisa(), migracao.getFinanciadores(), relacionamentos));
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
	}

	/**
	 * @param migracao
	 * @param erros
	 */
	public ListaMensagens validaDadosGerais(MigracaoPrograma migracao) {
		
		ListaMensagens erros = new ListaMensagens();
		
		erros.addAll(validaInstituicaoEnsinoOrigem(migracao.getIesOrigem()));
		
		erros.addAll(validaProgramaOrigem(migracao.getProgramaOrigem()));
		
		erros.addAll(validaInstituicaoEnsinoDestino(migracao.getIesDestino()));
		
		erros.addAll(validaTipoMigracao(migracao.getTipo(),migracao.getIesOrigem(), 
				migracao.getIesDestino(), migracao.getProgramaOrigem(), 
				migracao.getProgramaDestino(), migracao.getCursoOrigem()));
		
		if (dao.existeMigracao(migracao.getId(), migracao.getIesOrigem().getId(), migracao.getProgramaOrigem().getId(), 
				migracao.getIesDestino().getId(),ValidatorUtil.isNotEmpty(migracao.getCursoOrigem()) ? migracao.getCursoOrigem().getId() : 0, 
				ValidatorUtil.isNotEmpty(migracao.getProgramaDestino()) ? migracao.getProgramaDestino().getId() : 0, migracao.getTipo())){
			erros.addErro("Uma migração com mesmos dados já foi realizada anteriormente.");
		}
		
		return erros;
	}

	/**
	 * @param migracao
	 * @param erros
	 */
	public ListaMensagens validaTipoMigracao(TipoMigracaoPrograma tipo, InstituicaoEnsino iesOrigem, 
			InstituicaoEnsino iesDestino, Programa programaOrigem, Programa programaDestino, Curso cursoOrigem) {
		
		ListaMensagens erros = new ListaMensagens();
		
		if (ValidatorUtil.validateRequired(tipo, "Tipo de Migração", erros)){
			if (tipo == TipoMigracaoPrograma.FUSAO){
				validaTipoMigracaoFusao(programaOrigem, programaDestino);
			} else if (tipo == TipoMigracaoPrograma.DESMEMBRAMENTO) {
				validaTipoMigracaoDesmembramento(cursoOrigem);
			} else if (tipo == TipoMigracaoPrograma.NOVO_PROGRAMA){
				validaTipoMigracaNovoPrograma(iesOrigem, iesDestino);
			}
		}
		return erros;
	}

	/**
	 * @param erros
	 */
	private ListaMensagens validaTipoMigracaNovoPrograma(InstituicaoEnsino iesOrigem, InstituicaoEnsino iesDestino) {
		ListaMensagens erros = new ListaMensagens();
		if (iesOrigem.equals(iesDestino)){
			erros.addErro(String.format(MensagemValidacaoDadosGerais.MSG05.mensagem, TipoMigracaoPrograma.NOVO_PROGRAMA.toString()));
		}
		return erros;
	}

	/**
	 * @param erros
	 */
	private ListaMensagens validaTipoMigracaoDesmembramento(Curso cursoOrigem) {
		ListaMensagens erros = new ListaMensagens();
		ValidatorUtil.validateRequired(cursoOrigem, "Curso (Origem)", erros);
		return erros;
	}

	/**
	 * @param erros
	 */
	private ListaMensagens validaTipoMigracaoFusao(Programa programaOrigem, Programa programaDestino) {
		ListaMensagens erros = new ListaMensagens();
		if (ValidatorUtil.validateRequired(programaDestino, "Programa (Destino)", erros)){
			
			if (programaDestino.equals(programaOrigem))
				erros.addErro(MensagemValidacaoDadosGerais.MSG04.mensagem);
		}
		return erros;
	}

	/**
	 * @param migracao
	 * @param erros
	 */
	public ListaMensagens validaInstituicaoEnsinoDestino(InstituicaoEnsino iesDestino) {
		ListaMensagens erros = new ListaMensagens();
		ValidatorUtil.validateRequired(iesDestino, "Instituição de Ensino Superior (Destino)", erros);
		return erros;
	}

	/**
	 * @param migracao
	 * @param erros
	 */
	public ListaMensagens validaProgramaOrigem(Programa programaOrigem) {
		ListaMensagens erros = new ListaMensagens();
		if (ValidatorUtil.validateRequired(programaOrigem, "Programa (Origem)", erros)){
			
			if (solicitacaoDao.existeSolicitacaoPendente(programaOrigem.getId()))
				erros.addErro(MensagemValidacaoDadosGerais.MSG01.mensagem);
			
			if (FacadeFabricaDao.getFabricaPcn().getPropostaProgramaDao().existePropostaProgramaEmTramitacaoByPrograma(programaOrigem.getId()))
				erros.addErro(MensagemValidacaoDadosGerais.MSG02.mensagem);
			
			if (minterDinterDao.existeProgramaMinterDinterVigenteByPrograma(programaOrigem.getId()))
				erros.addErro(MensagemValidacaoDadosGerais.MSG03.mensagem);
		}
		
		return erros;
	}

	/**
	 * @param migracao
	 * @param erros
	 */
	public ListaMensagens validaInstituicaoEnsinoOrigem(InstituicaoEnsino iesOrigem) {
		ListaMensagens erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(iesOrigem, "Instituição de Ensino Superior (Origem)", erros);
		
		return erros;
	}

	public ListaMensagens validaDiscente(List<Discente> discentes, List<TrabalhoConclusao> trabalhos) {
		ListaMensagens errosDiscente = new ListaMensagens();
		if (ValidatorUtil.isNotEmpty(discentes))
			for (Discente discente : discentes){
				if (discente.getSituacaoAtual().getDiscenteSituacao().isTitulado()){
					boolean trabalhoSelecionado = false;
					if (ValidatorUtil.isNotEmpty(trabalhos)){
						for (TrabalhoConclusao tcc : trabalhos){
							if (tcc.getOrientador().getRelacionamentoPessoa().equals(discente.getRelacionamentoPessoa())){
								trabalhoSelecionado = true;
								break;
							}
						}
					}
					if (!trabalhoSelecionado){
						errosDiscente.addErro(String.format(MensagemValidacaoDiscente.MSG01.mensagem, discente.getRelacionamentoPessoa().getPessoa().getNmPessoa().toUpperCase()));
					}
				}
			}
		
		return errosDiscente;
	}

	public ListaMensagens validaLinhaPesquisa(List<LinhaPesquisa> linhas, List<AreaConcentracaoPrograma> areas) {
		ListaMensagens errosLinhaPesquisa = new ListaMensagens();
		if (ValidatorUtil.isNotEmpty(linhas))
			for (LinhaPesquisa linha : linhas){
				if (ValidatorUtil.isEmpty(areas) || !areas.contains(linha.getAreaConcentracaoPrograma())){
					errosLinhaPesquisa.addErro(String.format(MensagemValidacaoLinhaPesquisa.MSG01.mensagem, linha.getNome().toUpperCase()));
				}
			}
		
		return errosLinhaPesquisa;
	}

	public ListaMensagens validaProjetoPesquisa(List<ProjetoPesquisa> projetos, List<LinhaPesquisa> linhas, List<ProgramaFinanciador> financiadores, 
			List<RelacionamentoPessoa> relacionamentos, List<Discente> discentes) {
		
		ListaMensagens errosProjeto = new ListaMensagens();
		if (ValidatorUtil.isNotEmpty(projetos))
			for (ProjetoPesquisa projeto : projetos){
				if (!projeto.isMigrado()) {
					for (ProjetoLinhaPesquisa projetoLinha : projeto.getHistoricoLinha())
						if (ValidatorUtil.isEmpty(linhas) || !linhas.contains(projetoLinha.getLinhaPesquisa()))
							errosProjeto.addErro(String.format(MensagemValidacaoProjetoPesquisa.MSG01.mensagem,projetoLinha.getLinhaPesquisa().getNome().toUpperCase(),
									projeto.getNome().toUpperCase()));
					
					if (ValidatorUtil.isNotEmpty(projeto.getMembros())){
						for (MembroProjeto membro : projeto.getMembros()){
							if (ValidatorUtil.isEmpty(relacionamentos) || !relacionamentos.contains(membro.getRelacionamento())) {
								errosProjeto.addErro(String.format(MensagemValidacaoProjetoPesquisa.MSG02.mensagem,membro.getPessoa().getNmPessoa().toUpperCase(),
										projeto.getNome().toUpperCase()));
								break;
							}
							
							// Se o membro for um discente, é necessário verificar também se o mesmo discente já foi migra, pois pode ser um discente diferente com o mesmo relacionamento (graus diferentes)
							if (ValidatorUtil.isNotEmpty(membro.getDiscente())) {
								boolean discenteMigrado = false;
								for (Discente d : discentes) {
									if (d.getId() == membro.getIdDiscente()) {
										discenteMigrado = true;
										break;
									}
								}
								if (!discenteMigrado)
									errosProjeto.addErro(String.format(MensagemValidacaoProjetoPesquisa.MSG02.mensagem,membro.getPessoa().getNmPessoa().toUpperCase(),
											projeto.getNome().toUpperCase()));
							}
						}
					}
					
					if (ValidatorUtil.isNotEmpty(projeto.getFinanciadores()))
						for (FinanciadorProjeto financiador : projeto.getFinanciadores()){
							if (ValidatorUtil.isEmpty(financiadores) || !financiadores.contains(financiador.getProgramaFinanciador()))
								errosProjeto.addErro(String.format(MensagemValidacaoProjetoPesquisa.MSG03.mensagem,
										financiador.getProgramaFinanciador().getDescricaoFinanciadorProgramaFomento().toUpperCase(),projeto.getNome().toUpperCase()));
						}
				}
					
			}
		
		return errosProjeto;
	}

	public ListaMensagens validaDisciplina(List<Disciplina> disciplinas, List<AreaConcentracaoPrograma> areas) {
		ListaMensagens errosDisciplina = new ListaMensagens();
		if (ValidatorUtil.isNotEmpty(disciplinas))
			for (Disciplina disciplina : disciplinas){
				for (DisciplinaAreaConcentracao area : disciplina.getDisciplinaAreaConcentracao()){
					if (ValidatorUtil.isEmpty(areas) || !areas.contains(area.getAreaConcentracaoPrograma()))
						errosDisciplina.addErro(String.format(MensagemValidacaoDisciplina.MSG01.mensagem,area.getAreaConcentracaoPrograma().getNome().toUpperCase(),
								disciplina.getNome().toUpperCase()));
				}
			}
		
		return errosDisciplina;
	}

	public ListaMensagens validaTurma(List<Turma> turmas, List<Disciplina> disciplinas, List<RelacionamentoPessoa> relacionamentos) {
		ListaMensagens errosTurma = new ListaMensagens();
		if (ValidatorUtil.isNotEmpty(turmas))
			for (Turma turma : turmas){
				
				if (ValidatorUtil.isNotEmpty(turma.getDocentesTurma())){
					for (DocenteTurma membro : turma.getDocentesTurma()){
						if (ValidatorUtil.isEmpty(relacionamentos) || !relacionamentos.contains(membro.getRelacionamento()))
							errosTurma.addErro(String.format(MensagemValidacaoTurma.MSG01.mensagem,membro.getPessoa().getNmPessoa().toUpperCase(),
									turma.getDescricao().toUpperCase()));
					}
				}
				
				if (ValidatorUtil.isEmpty(disciplinas) || !disciplinas.contains(turma.getDisciplina()))
					errosTurma.addErro(String.format(MensagemValidacaoTurma.MSG02.mensagem, turma.getDisciplina().getNome().toUpperCase(),
							turma.getPeriodoAno()+" - "+turma.getDisciplina().getNome().toUpperCase()));
				
			}
		
		return errosTurma;
	}

	public ListaMensagens validaProducao(List<Producao> producoes, List<AreaConcentracaoPrograma> areas, List<LinhaPesquisa> linhas, 
			List<ProjetoPesquisa> projetos, List<RelacionamentoPessoa> relacionamentos) {
		
		ListaMensagens errosProducao = new ListaMensagens();
		if (ValidatorUtil.isNotEmpty(producoes))
			for (Producao producao : producoes){
				if (!producao.isMigrado()) {
					if (ValidatorUtil.isNotEmpty(producao.getAutorPrincipal().getRelacionamento()) 
							&& (ValidatorUtil.isEmpty(relacionamentos) || !relacionamentos.contains(producao.getAutorPrincipal().getRelacionamento())))
						errosProducao.addErro(String.format(MensagemValidacaoProducao.MSG01.mensagem, producao.getNome().toUpperCase()));
					
					if (ValidatorUtil.isNotEmpty(producao.getAreaConcentracao()))
						if (ValidatorUtil.isEmpty(areas) || !areas.contains(producao.getAreaConcentracao()))
							errosProducao.addErro(String.format(MensagemValidacaoProducao.MSG02.mensagem, producao.getNome().toUpperCase(), 
									producao.getAreaConcentracao().getNome().toUpperCase()));
					
					if (ValidatorUtil.isNotEmpty(producao.getLinhaPesquisa()))
						if (ValidatorUtil.isEmpty(linhas) || !linhas.contains(producao.getLinhaPesquisa()))
							errosProducao.addErro(String.format(MensagemValidacaoProducao.MSG03.mensagem, producao.getNome().toUpperCase(), 
									producao.getLinhaPesquisa().getNome().toUpperCase()));
					
					if (ValidatorUtil.isNotEmpty(producao.getProjeto()))
						if (ValidatorUtil.isEmpty(projetos) || !projetos.contains(producao.getProjeto()))
							errosProducao.addErro(String.format(MensagemValidacaoProducao.MSG04.mensagem, producao.getNome().toUpperCase(), 
									producao.getProjeto().getNome().toUpperCase()));
				}
					
			}
		
		return errosProducao;
	}

	public ListaMensagens validaProducaoRelevante(List<ProducaoRelevante> relevantes, List<AreaConcentracaoPrograma> areas, List<LinhaPesquisa> linhas, 
			List<ProjetoPesquisa> projetos, List<RelacionamentoPessoa> relacionamentos) {
		
		ListaMensagens errosRelevantes = new ListaMensagens();
		if (ValidatorUtil.isNotEmpty(relevantes))
			for (ProducaoRelevante relevante : relevantes){
				if (ValidatorUtil.isEmpty(relacionamentos) || !relacionamentos.contains(relevante.getProducao().getAutorPrincipal().getRelacionamento()))
					errosRelevantes.addErro(String.format(MensagemValidacaoProducaoRelevante.MSG01.mensagem, relevante.getProducao().getNome().toUpperCase()));
				
				if (ValidatorUtil.isNotEmpty(relevante.getProducao().getAreaConcentracao()))
					if (ValidatorUtil.isEmpty(areas) || !areas.contains(relevante.getProducao().getAreaConcentracao()))
						errosRelevantes.addErro(String.format(MensagemValidacaoProducaoRelevante.MSG02.mensagem, relevante.getProducao().getNome().toUpperCase(), 
								relevante.getProducao().getAreaConcentracao().getNome().toUpperCase()));
				
				if (ValidatorUtil.isNotEmpty(relevante.getProducao().getLinhaPesquisa()))
					if (ValidatorUtil.isEmpty(linhas) || !linhas.contains(relevante.getProducao().getLinhaPesquisa()))
						errosRelevantes.addErro(String.format(MensagemValidacaoProducaoRelevante.MSG03.mensagem, relevante.getProducao().getNome().toUpperCase(), 
								relevante.getProducao().getLinhaPesquisa().getNome().toUpperCase()));
				
				if (ValidatorUtil.isNotEmpty(relevante.getProducao().getProjeto()))
					if (ValidatorUtil.isEmpty(projetos) || !projetos.contains(relevante.getProducao().getProjeto()))
						errosRelevantes.addErro(String.format(MensagemValidacaoProducaoRelevante.MSG04.mensagem, relevante.getProducao().getNome().toUpperCase(), 
								relevante.getProducao().getProjeto().getNome().toUpperCase()));
					
			}
		
		return errosRelevantes;
	}

	public ListaMensagens validaTrabalhoConclusao(List<TrabalhoConclusao> trabalhos, List<AreaConcentracaoPrograma> areas, List<LinhaPesquisa> linhas, 
			List<ProjetoPesquisa> projetos, List<ProgramaFinanciador> financiadores,List<RelacionamentoPessoa> relacionamentos) {
		ListaMensagens errosTrabalhoConclusao = new ListaMensagens();
		if (ValidatorUtil.isNotEmpty(trabalhos))
			for (TrabalhoConclusao trabalho : trabalhos){
				
				if (ValidatorUtil.isNotEmpty(trabalho.getProducao().getAreaConcentracao()))
					if (ValidatorUtil.isEmpty(areas) || !areas.contains(trabalho.getProducao().getAreaConcentracao()))
						errosTrabalhoConclusao.addErro(String.format(MensagemValidacaoTrabalhoConclusao.MSG01.mensagem, trabalho.getProducao().getNome().toUpperCase(), 
								trabalho.getProducao().getAreaConcentracao().getNome().toUpperCase()));
				
				if (ValidatorUtil.isNotEmpty(trabalho.getProducao().getLinhaPesquisa()))
					if (ValidatorUtil.isEmpty(linhas) || !linhas.contains(trabalho.getProducao().getLinhaPesquisa()))
						errosTrabalhoConclusao.addErro(String.format(MensagemValidacaoTrabalhoConclusao.MSG02.mensagem, trabalho.getProducao().getNome().toUpperCase(), 
								trabalho.getProducao().getLinhaPesquisa().getNome().toUpperCase()));
				
				if (ValidatorUtil.isNotEmpty(trabalho.getProducao().getProjeto()))
					if (ValidatorUtil.isEmpty(projetos) || !projetos.contains(trabalho.getProducao().getProjeto()))
						errosTrabalhoConclusao.addErro(String.format(MensagemValidacaoTrabalhoConclusao.MSG03.mensagem, trabalho.getProducao().getNome().toUpperCase(),
								trabalho.getProducao().getProjeto().getNome().toUpperCase()));
				
				if (ValidatorUtil.isEmpty(relacionamentos) || !relacionamentos.contains(trabalho.getOrientador().getRelacionamentoPessoa()))
					errosTrabalhoConclusao.addErro(String.format(MensagemValidacaoTrabalhoConclusao.MSG04.mensagem, trabalho.getProducao().getNome().toUpperCase()));
				
				if (ValidatorUtil.isEmpty(relacionamentos) || !relacionamentos.contains(trabalho.getOrientador().getOrientacao().getRelacionamentoOrientador()))
					errosTrabalhoConclusao.addErro(String.format(MensagemValidacaoTrabalhoConclusao.MSG05.mensagem, trabalho.getOrientador().getOrientacao().getNomeCategoriaOrientador(), 
							trabalho.getOrientador().getRelacionamentoPessoa().getPessoa().getNmPessoa().toUpperCase()));
				
				if (ValidatorUtil.isNotEmpty(trabalho.getMembrosBancaExaminadora())){
					for (BancaExaminadora banca : trabalho.getMembrosBancaExaminadora()){
						if (ValidatorUtil.isEmpty(relacionamentos) || !relacionamentos.contains(banca.getRelacionamentoPessoa()))
							errosTrabalhoConclusao.addErro(String.format(MensagemValidacaoTrabalhoConclusao.MSG06.mensagem, banca.getNomeTipoMembro(), 
									trabalho.getProducao().getNome().toUpperCase()));
					}
				}
				
				if (ValidatorUtil.isNotEmpty(trabalho.getFinanciadores())){
					for (TrabalhoConclusaoFinanciador financiador : trabalho.getFinanciadores()){
						if (ValidatorUtil.isEmpty(financiadores) || !financiadores.contains(financiador.getProgramaFinanciador()))
							errosTrabalhoConclusao.addErro(String.format(MensagemValidacaoTrabalhoConclusao.MSG07.mensagem, financiador.getProgramaFinanciador().getDescricaoFinanciadorProgramaFomento().toUpperCase(),
									trabalho.getProducao().getNome().toUpperCase()));
					}
				}
					
			}
		
		return errosTrabalhoConclusao;
	}
	
}