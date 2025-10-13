package br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor;

import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteIesDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteAfastamento;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dao.MigracaoProgramaDao;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.MigracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.helper.MigracaoProgramaHelper;
import br.gov.capes.sucupira.ppgcoleta.dao.DadosColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.comum.InformacoesContextoEnvioColeta;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.DiscenteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.DocenteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.OrientacaoColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.ParticipanteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.PosDocColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.ProgramaInstituicaoEnsinoColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ECategoriaVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.EnvioColetaHelper;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.NomeComparator;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ParametrosExecutorVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.Pendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ResultadoVerificacaoPendenciaObserver;

/**
 * Verificador de pendências para a categoria discente
 * @author Jusabe Samuel
 */
public class ExecutorVerificacaoPendenciaDiscente extends AbstractExecutorVerificacaoPendencia {
	
	@Inject
	private DadosColetaDao coletaDao;
	
	@Inject
	private DiscenteColetaDao discenteDao;
	
	@Inject
	private DocenteColetaDao docenteColetaDao;
	
	@Inject
	private ParticipanteColetaDao participanteColetaDao;

	@Inject
	private PosDocColetaDao posDocColetaDao;
	
	@Inject
	private OrientacaoColetaDao orientacaoColetaDao;
	
	@Inject
	private ProgramaInstituicaoEnsinoColetaDao programaInstituicaoEnsinoColetaDao;

	@Inject
	private DiscenteIesDao discenteIesDao;
	
	@Inject
	private MigracaoProgramaHelper helper;
	
	@Inject
	private MigracaoProgramaDao migracaoDao;
	
	@Override
	public void setParametros(ParametrosExecutorVerificacaoPendencia parametros, ResultadoVerificacaoPendenciaObserver observer) {
		this.categoria = ECategoriaVerificacaoPendencia.DISCENTE;
		this.parametros = parametros;
		this.observer = observer;
	}

	@Override
	public void executarVerificacao() {
		boolean nomesIguais = false;
		List<Discente> discentes = discenteDao.findGeral(getAnoBaseCalendario(), getIdPrograma(), getIdInstituicaoEnsinoRede());
		
		if(isEmpty(discentes)){
			
			addPendenciaErro("O programa deve possuir ao menos um discente associado no período coletado de "+getAnoBaseCalendario()+".");
			
		}else{
			
			HashSet<Long> idsDiscente = new HashSet<Long>();
			HashSet<Long> idsRelacionamento = new HashSet<Long>();
			HashSet<Long> idsPessoa = new HashSet<Long>();
			
			for(Discente discente : discentes){
				idsRelacionamento.add(discente.getRelacionamentoPessoa().getId());
				idsPessoa.add(discente.getPessoa().getId());
				idsDiscente.add(discente.getId());
			}
			
			// verifica se existem discentes duplicados 
			for (int i = 0; i < discentes.size(); i++) {
				Discente discenteAtual = discentes.get(i);
				Calendar calendar = Calendar.getInstance();
				calendar.setTime(discenteAtual.getDataCadastro());
				int anoDiscenteAtual = calendar.get(Calendar.YEAR);
				for (int j = i + 1; j < discentes.size(); j++) { // Comparando com os subsequentes
					Discente outroDiscente = discentes.get(j);
					Calendar calendario = Calendar.getInstance();
					calendario.setTime(outroDiscente.getDataCadastro());
					int anoOutroDiscente = calendario.get(Calendar.YEAR);

					nomesIguais = NomeComparator.compararNomes(
							discenteAtual.getRelacionamentoPessoa().getPessoaFisica().getNmPessoa(),
							outroDiscente.getRelacionamentoPessoa().getPessoaFisica().getNmPessoa());
					
					if (nomesIguais && discenteAtual.getDsIdentificadorRegistrado() != null 
						    && outroDiscente.getDsIdentificadorRegistrado() != null 
						    && discenteAtual.getDsIdentificadorRegistrado().equals(outroDiscente.getDsIdentificadorRegistrado()) 
						    && discenteAtual.getGrauAcademico().getId() == outroDiscente.getGrauAcademico().getId() 
						    && anoDiscenteAtual == anoOutroDiscente) {
						    
						    addPendenciaErro("O Discente " + discenteAtual.getRelacionamentoPessoa()
						        .getPessoaFisica().getNmPessoa() + " possui cadastro duplicado, favor corrigir.");
						}

				}
			}
			
			
			
			InformacoesContextoEnvioColeta info = preencherInformacoesContextoEnvioColeta(idsDiscente, idsRelacionamento, idsPessoa);

            List<Long> idsPessoaDiscentesDuplamenteAtivosPrograma = discenteDao.getIdsPessoaDiscentesDuplamenteAtivosPrograma(getIdPrograma());
			
			Map<ParticipanteProgramaIes, List<Pair<Date, Date>>> discentesParticipanteExterno = participanteColetaDao.findParticipacoes(idsPessoa, getIdPrograma(), getAnoBaseCalendario());
			Map<Pessoa, List<Pair<Date, Date>>> discentesDocente = docenteColetaDao.findDocentes(idsPessoa, getIdPrograma(), getAnoBaseCalendario());
			Map<Pessoa, List<Pair<Date, Date>>> discentesPosDoc = posDocColetaDao.findDatasPosDocsByPessoaProgramaAno(idsPessoa, getIdPrograma(), getAnoBaseCalendario());
			
			Map<Long, Boolean> niveisAtivosPrograma = discenteDao.findGrausByPrograma(getIdPrograma());
			
			// Se o programa foi migrado, preenche um mapa com as datas de início de curso dos programas de origem mais antigas para cada grau acadêmico
			List<MigracaoPrograma> migracoes = migracaoDao.findGeral(0l, 0l, 0l, 0l, getIdPrograma(), null, 0l, 0l, null);
			Map<Long, Date> mapaDatasMigracoes = new HashMap<>();
			if (ValidatorUtil.isNotEmpty(migracoes)) {
				for (MigracaoPrograma mig : migracoes) {
					for (Curso c : mig.getProgramaOrigem().getCursos()) {						
						if (!mapaDatasMigracoes.containsKey(c.getGrauAcademico().getId()) || c.getInicioFuncionamento().before(mapaDatasMigracoes.get(c.getGrauAcademico().getId())))
							mapaDatasMigracoes.put(c.getGrauAcademico().getId(), c.getInicioFuncionamento());
					}
				}
			}
			
			for(Discente discente : discentes){
				
				Pendencia pendencia = criarPendencia(discente.getNome().toUpperCase(), 
													isProgramaEmRede() ? discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getSgInstituicaoEnsino() : null,
													discente);
				
				validateDadosObrigatorios(info, discente, pendencia);
				
				validateGrauAcademico(niveisAtivosPrograma, discente, pendencia);
				
				validateDataMatriculaCurso(info, discente, pendencia, mapaDatasMigracoes);
				
				validateProgramaIes(info, discente, pendencia);
				
				validateDataMatriculaProgramaIes(info, discente, pendencia);
				
				validateAfastamentosDiscente((List<DiscenteAfastamento>) info.getAfastamentosDiscente().get(discente), pendencia);
				
				verificaDiscenteDocenteParticipante(discentesParticipanteExterno, discentesDocente, discentesPosDoc, discente, pendencia);
				
				validateOrientacoes(info, discente, pendencia);
				
				validateTrabalhoConclusao(info, discente, pendencia);

                validateDiscentesAtivosNiveisDiferentes(discente,idsPessoaDiscentesDuplamenteAtivosPrograma,pendencia);
				
				addPendencia(pendencia);
			}
			
		}
		
	}

    private void validateDiscentesAtivosNiveisDiferentes(Discente discente,List<Long> idsPessoaDiscentesDuplamenteAtivosPrograma, Pendencia pendencia){
        if(idsPessoaDiscentesDuplamenteAtivosPrograma.contains(discente.getPessoa().getId())){
            pendencia.addMensagemErro("O discente está ativo em dois níveis neste programa.");
        }
    }

	/**
	 * Método que valida se a data de matrícula cadastrada é posterior a data de início do curso.
	 * @param info
	 * @param discente
	 * @param pendencia
	 * @throws NegocioException 
	 */
    private void validateDataMatriculaCurso(InformacoesContextoEnvioColeta info, Discente discente, Pendencia pendencia, Map<Long, Date> mapaDatasMigracoes) {
		if(!discente.getGrauAcademico().isGraduacao()){
			
			if (ValidatorUtil.isNotEmpty(mapaDatasMigracoes) && ValidatorUtil.isNotEmpty(mapaDatasMigracoes.get(discente.getGrauAcademico().getId()))) {
				if (mapaDatasMigracoes.containsKey(discente.getGrauAcademico().getId()) && !mapaDatasMigracoes.get(discente.getGrauAcademico().getId()).after(discente.getDataMatricula()))
					return;					
			}
			
			discente.setPrograma(new Programa(getIdPrograma()));
			try {
				if(helper.isDiscenteResultadoMigracao(discente))
					return;
			} catch (NegocioException e) {
				pendencia.addMensagemErro("Ocorreu um erro ao verificar os dados de migração do programa.");
			}

			if(!CalendarUtil.isOrdemTemporal(discente.getCurso().getInicioFuncionamento(), discente.getDataMatricula(), true)){
				pendencia.addMensagemErro("A data da matrícula deve ser igual ou posterior à data de início do Curso.");
			}
		}
	}
	
	/**
	 * Valida o programa Instituição de ensino do discente
	 * @param info
	 * @param discente
	 * @param pendencia
	 */
	private void validateProgramaIes(InformacoesContextoEnvioColeta info, Discente discente, Pendencia pendencia) {
		if(!info.getListaProgramaIes().contains(discente.getAssociacaoIesDiscenteAtual().getProgramaInstituicaoEnsino())){
			pendencia.addMensagemErro("O discente está associado a uma instituição de ensino não vinculada ao programa para o ano coletado.");
		}
	}

	/**
	 * Valida se a data de mátricula do discente está compreendida entre o periodo do programa instituição de ensino ao qual ele participa
	 * @param info
	 * @param discente
	 * @param pendencia
	 */
	private void validateDataMatriculaProgramaIes(InformacoesContextoEnvioColeta info, Discente discente, Pendencia pendencia) {
		int qtAssociacoes = discenteIesDao.qtAssociacoesByDiscente(discente.getId());
		if(qtAssociacoes <= 1) {
			if(info.getListaProgramaIes().contains(discente.getAssociacaoIesDiscenteAtual().getProgramaInstituicaoEnsino())){
				if (isProgramaEmRede()){
					ProgramaInstituicaoEnsino pIes = info.getListaProgramaIes().get(info.getListaProgramaIes().indexOf(discente.getAssociacaoIesDiscenteAtual().getProgramaInstituicaoEnsino()));
					Date inicioPeriodo = pIes.getPeriodoAtual().getDataInclusao();
					Date fimPeriodo = pIes.getPeriodoAtual().getDataExclusao() != null ? pIes.getPeriodoAtual().getDataExclusao() : new Date();
					if (!CalendarUtil.isContidoPeriodoAno(discente.getDataMatricula(), inicioPeriodo, fimPeriodo)){
						pendencia.addMensagemErro("A data de matrícula do discente não deve ser anterior à data em que a IES passou a integrar o Programa ("+
								StringUtil.formataData(pIes.getPeriodoAtual().getDataInclusao()) +").");
					}
				}
			}
		}
	}
	
	/**
	 * Valida o grau acadêmico do discente
	 * @param niveisAtivosPrograma
	 * @param discente
	 * @param pendencia
	 */
	private void validateGrauAcademico(Map<Long, Boolean> niveisAtivosPrograma, Discente discente, Pendencia pendencia) {
		if(!discente.getGrauAcademico().isGraduacao()){
			if(!niveisAtivosPrograma.containsKey(discente.getGrauAcademico().getId())){
				pendencia.addMensagemErro("O discente possui um nível acadêmico inválido.");
			}
		}
	}

	/**
	 * Valida o trabalho de conclusão do discente, caso ele tenha
	 * @param trabalhosConclusaoDiscente
	 * @param discente
	 * @param pendencia
	 */
	private void validateTrabalhoConclusao(InformacoesContextoEnvioColeta info, Discente discente, Pendencia pendencia) {
		if(discente.getSituacaoAtual().getDiscenteSituacao().isInPossuiTrabalhoAssociado()){
			TrabalhoConclusao trabalhoConclusao = info.getTrabalhosConclusao().get(discente);
			if(trabalhoConclusao == null){
				pendencia.addMensagemErro("O discente não possui trabalho de conclusão e está relacionado a situação " +
										discente.getSituacaoAtual().getDiscenteSituacao().getDenominacao().toUpperCase() + 
										" que exige trabalho de conclusão associado.");
			}
		}
	}
	
	/**
	 * Valida se o afastamento do docente
	 * @param afastamento
	 * @param pendencia
	 */
	private void validateAfastamentosDiscente(List<DiscenteAfastamento> afastamentos, Pendencia pendencia) {
		if(isNotEmpty(afastamentos)){
			for (DiscenteAfastamento discenteAfastamento : afastamentos) {
				if(isEmpty(discenteAfastamento.getMotivoAfastamento()) || isNotEmpty(discenteAfastamento.getMotivoAfastamento().getDataFim())){
					pendencia.addMensagemErro("O motivo do afastamento associado ao docente é inválido.");
				}	
			}
			
		}
	}
	/**
	 * Valida os orientadores do discente
	 * @param info
	 * @param discente
	 * @param pendencias
	 */
	private void validateOrientacoes(InformacoesContextoEnvioColeta info, Discente discente, Pendencia pendencias) {
		if(discente.getGrauAcademico().isGraduacao()){
			
			if(info.getOrientacoes().containsKey(discente)){
				pendencias.addMensagemErro("Não é possível associar orientadores ao aluno de graduação.");
			}
			
		}else{
			
			List<Orientacao> orientacoes = info.getOrientacoes().get(discente);
			
			boolean possuiOrientadorPrincipal = false;
			
			if(isNotEmpty(orientacoes)){
				for(Orientacao orientador : orientacoes){	
					
					if(!orientador.getRelacionamentoOrientador().isEgresso() && !info.isEntidadeAtiva(orientador.getRelacionamentoOrientador(), getAnoBaseCalendario())){
						pendencias.addMensagemErro("O discente possui como "+ (orientador.isInPrincipal() ? "orientador" : "coorientador") + " o " +
												TipoRelacionamentoPessoa.getTipoDescricao(orientador.getRelacionamentoOrientador().getTipoRelacionamento().getId()).toLowerCase() + 
												" "+ orientador.getRelacionamentoOrientador().getPessoa().getNmPessoa() +
												" que se encontra inativo ou não pertence ao programa" +
												(orientador.getRelacionamentoOrientador().isParticipanteExterno() ? " ou não possui tipos de participação": "") + 
												" no período coletado de "+getAnoBaseCalendario()+".");
					}
					
					if(orientador.isInPrincipal() && !orientador.getRelacionamentoOrientador().isDocente() && !orientador.getRelacionamentoOrientador().isPosDoc()) {
						pendencias.addMensagemErro("O orientador " +
												orientador.getRelacionamentoOrientador().getPessoa().getNmPessoa() + 
												" não pode ser orientador principal, pois não é um docente ou pós-doc.");
					}
					
					if(orientador.isInPrincipal()){
						possuiOrientadorPrincipal = true;
					}
				}
			}
			
			if(!possuiOrientadorPrincipal && discente.getSituacaoAtual().getDiscenteSituacao().isInPossuiTrabalhoAssociado()){
				pendencias.addMensagemErro(	"O discente não possui um orientador principal, mas está relacionado a situação " + 
											discente.getSituacaoAtual().getDiscenteSituacao().getDenominacao().toUpperCase() + 
											" que exige uma orientação principal.");
			}
			
		}
	}

	/**
	 * Retorna todas as informações dos docentes
	 * @param idsPessoa 
	 * @param idsRelacionamento 
	 * @param idsDiscente
	 * @return
	 */
	
	private InformacoesContextoEnvioColeta preencherInformacoesContextoEnvioColeta(HashSet<Long> idsDiscente, HashSet<Long> idsRelacionamento, HashSet<Long> idsPessoa) {
		
		InformacoesContextoEnvioColeta info = new InformacoesContextoEnvioColeta();
		info.setIdentificadoresPessoa(coletaDao.findUltimoIdentificadorByPessoa(idsPessoa));
		info.setAbreviaturasPessoa(coletaDao.findAbreviaturasByPessoa(idsPessoa));
		info.setEmailsPessoa(coletaDao.findEmailsByPessoa(idsPessoa));
		info.setListaProgramaIes(programaInstituicaoEnsinoColetaDao.findGeralProjetado(getAnoBaseCalendario(),  getIdPrograma()));
		info.setAfastamentosDiscente(discenteDao.findAfastamentoAtual(idsDiscente, getAnoBaseCalendario()));
		info.setTrabalhosConclusao(discenteDao.findTrabalhosConclusaoByPrograma(idsDiscente, getIdPrograma()));
		info.setOrientacoes(orientacaoColetaDao.findGeral(idsDiscente, getAnoBaseCalendario()));
		
		if(isNotEmpty(info.getOrientacoes())){
			HashSet<Long> idsRelacionamentoOrientador = new HashSet<Long>();
			for(List<Orientacao> orientacoes : info.getOrientacoes().values()){
				for(Orientacao ori : orientacoes){
					idsRelacionamentoOrientador.add(ori.getRelacionamentoOrientador().getId());
				}
			}
			info.setDatasRelacionamentoPrograma(coletaDao.findDatasPrograma(idsRelacionamentoOrientador, getIdPrograma()));
		}
		
		return info;
	}

	/**
	 * Valida os dados obrigatórios do discente
	 * @param info
	 * @param discente
	 * @param pendencias
	 */
	private void validateDadosObrigatorios(InformacoesContextoEnvioColeta info, Discente discente, Pendencia pendencias) {
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(discente.getRelacionamentoPessoa().getPessoaFisica(), "Pessoa", lista);
		ValidatorUtil.validateRequired(discente.getRelacionamentoPessoa().getPessoaFisica().getNmPessoa(), "Nome", lista);
		ValidatorUtil.validateRequired(discente.getRelacionamentoPessoa().getPessoaFisica().getDtNascimento(), "Data Nascimento", lista);
		ValidatorUtil.validateRequired(discente.getRelacionamentoPessoa().getPessoaFisica().getDescricaoTpGenero(), "Sexo", lista);
		ValidatorUtil.validateRequired(discente.getRelacionamentoPessoa().getPessoaFisica().getPais(), "Nacionalidade", lista);
		
		if (discente.getRelacionamentoPessoa().getPessoaFisica().getRacaCor() == null && discente.getGrauAcademico().getId() != GrauAcademico.BACHARELADO)
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Raça/Cor");
		
		if (discente.getRelacionamentoPessoa().getPessoaFisica().getNecessidadeEspecial() == null)
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Portador de Deficiência");
			
		ValidatorUtil.validateRequired(discente.getGrauAcademico(), "Nível", lista);
		ValidatorUtil.validateRequired(discente.getSituacaoAtual(), "Situação", lista);
		ValidatorUtil.validateRequired(discente.getSituacaoAtual().getData(), "Data Alteração", lista);
		
		if(!discente.getGrauAcademico().isGraduacao())
			ValidatorUtil.validateRequired(discente.getCurso(), "Curso", lista);
		
		IdentificadorRegistrado identDiscente = info.getIdentificadoresPessoa().get(discente.getRelacionamentoPessoa().getPessoaFisica());
		ValidatorUtil.validateRequired(identDiscente, "CPF", lista);

		NomeAbnt nomeAbnt = info.getAbreviaturasPessoa().get(discente.getRelacionamentoPessoa().getPessoaFisica());
		ValidatorUtil.validateRequired(nomeAbnt, "Abreviatura", lista);
		
		String emailDiscente = info.getEmailsPessoa().get(discente.getRelacionamentoPessoa().getPessoaFisica());
		ValidatorUtil.validateRequired(emailDiscente, "E-mail", lista);
		
		if(!lista.isEmpty()){
			pendencias.addMensagemErro("Há dados obrigatórios que não foram informados.");
		}
	}
	
	/**
	 * Verifica se o discente também é um participante externo ou docente no mesmo programa, 
	 * e este discente possui um status de saída
	 * @param discentesParticipanteExterno
	 * @param discentesDocente
	 * @param discente
	 * @param pendencia
	 */
	private void verificaDiscenteDocenteParticipante(Map<ParticipanteProgramaIes, List<Pair<Date, Date>>> discentesParticipanteExterno, Map<Pessoa, List<Pair<Date, Date>>> discentesDocente,
													 Map<Pessoa, List<Pair<Date, Date>>> discentesPosDoc, Discente discente, Pendencia pendencia) {



	    verificaDiscenteParticipante(discentesParticipanteExterno,discente,pendencia);


		EnvioColetaHelper.verificaDiscenteDocenteParticipantePosDoc(discentesDocente,
															TipoRelacionamentoPessoa.TIPO_DOCENCIA, 
															discente.getPessoa(), 
															TipoRelacionamentoPessoa.TIPO_DISCENCIA,
															discente.getDataMatricula(), 
															discente.getSituacaoAtual().isSaida() ? discente.getSituacaoAtual().getData() : null,
															pendencia, 
															parametros.getCalendario());

		EnvioColetaHelper.verificaDiscenteDocenteParticipantePosDoc(discentesPosDoc,
															TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_PESQUISA_POS_DOC,
															discente.getPessoa(),
															TipoRelacionamentoPessoa.TIPO_DISCENCIA,
															discente.getDataMatricula(),
															discente.getSituacaoAtual().isSaida() ? discente.getSituacaoAtual().getData() : null,
															pendencia,
															parametros.getCalendario());
	}



    private void verificaDiscenteParticipante(Map<ParticipanteProgramaIes, List<Pair<Date, Date>>> discentesParticipanteExterno, Discente discente, Pendencia pendencia) {
	    for(ParticipanteProgramaIes ppies : discentesParticipanteExterno.keySet()) {
	        Pessoa pessoa = ppies.getRelacionamentoPessoa().getSubPapel().getPessoa();
	        if(pessoa.getId() != discente.getPessoa().getId()) {
	            continue;
            } else {
                Date inicioPessoa = discente.getDataMatricula();
                Date fimPessoa    = discente.getSituacaoAtual().isSaida() ? discente.getSituacaoAtual().getData() : null;
                for(Pair<Date, Date> pair : discentesParticipanteExterno.get(ppies)){
                    Date dtFim = pair.getSecond() != null ? pair.getSecond() : CalendarUtil.criarData(31, 12, parametros.getCalendario().getAnoBase());

                    if(EnvioColetaHelper.checkPeriodosConcomitantes(inicioPessoa, fimPessoa, pair.getFirst(), dtFim)){

                        Long idIesParticipacao = ppies.getInstituicaoEnsino().getId();
                        Long idIesDiscente = discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId();

                        if(idIesDiscente.longValue() == idIesParticipacao.longValue()) {
                            pendencia.addMensagemAviso("O discente possui associação de participante ativo no programa. "
                                    + "É importante salientar que este cadastro concomitante impactará diretamente os indicadores do programa na avaliação.");
                            break;
                        }


                    }
                }
            }
        }
    }
    
   
	
}
