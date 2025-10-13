package br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;

import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacaoParticipanteExterno;
import br.gov.capes.sucupira.ppgcoleta.dao.DadosColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.comum.InformacoesContextoEnvioColeta;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.DiscenteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.DocenteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.ParticipanteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.PosDocColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ECategoriaVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.EnvioColetaHelper;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ParametrosExecutorVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.Pendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ResultadoVerificacaoPendenciaObserver;

/**
 * Verificador de pendências para a categoria participante externo
 * @author Jusabe Samuel
 */
public class ExecutorVerificacaoPendenciaParticipanteExterno extends AbstractExecutorVerificacaoPendencia {

	@Inject
	private ParticipanteColetaDao partExternoDao;
	
	@Inject
	private DocenteColetaDao docenteDao;
	
	@Inject
	private DiscenteColetaDao discenteDao;

	@Inject
	private PosDocColetaDao posDocColetaDao;
	
	@Inject
	private DadosColetaDao coletaDao;
	
	@Override
	public void setParametros(ParametrosExecutorVerificacaoPendencia parametros, ResultadoVerificacaoPendenciaObserver observer) {
		this.categoria = ECategoriaVerificacaoPendencia.PARTICIPANTEEXTERNO;
		this.parametros = parametros;
		this.observer = observer;
	}

	@Override
	public void executarVerificacao() {
		
		List<ParticipanteProgramaIes> participantes = partExternoDao.findGeral(getAnoBaseCalendario(), getIdPrograma(), getIdInstituicaoEnsinoRede());
		
		if(isNotEmpty(participantes)){
			
			Collection<Long> idsPessoa = new ArrayList<Long>();
			Collection<Long> idsRelacionamento = new ArrayList<Long>();
			Collection<Long> idsParticipantes = new ArrayList<Long>();
			
			for(ParticipanteProgramaIes part : participantes){
				idsRelacionamento.add(part.getRelacionamentoPessoa().getId());
				idsParticipantes.add(part.getId());
				idsPessoa.add(part.getPessoa().getId());
			}

			Map<Discente, List<Pair<Date, Date>>> participanteDiscente = discenteDao.findDiscentesParticipantes(idsPessoa, getIdPrograma(), getAnoBaseCalendario());
			Map<Pessoa, List<Pair<Date, Date>>> participanteDocente = docenteDao.findDocentes(idsPessoa, getIdPrograma(), getAnoBaseCalendario());
			Map<Pessoa, List<Pair<Date, Date>>> participantePosDoc = posDocColetaDao.findDatasPosDocsByPessoaProgramaAno(idsPessoa, getIdPrograma(), getAnoBaseCalendario());

			InformacoesContextoEnvioColeta info = preencherInformacoesParticipante(idsPessoa, idsRelacionamento, idsParticipantes);
			
			for(ParticipanteProgramaIes participante : participantes){
				
				String sgIes = isProgramaEmRede() ? participante.getInstituicaoEnsino().getSgInstituicaoEnsino() : null;
				Pendencia pendencia = criarPendencia(participante.getPessoa().getNmPessoa().toUpperCase(), sgIes, participante);
				
				validateDadosObrigatorios(info, participante, pendencia);
				
				validateTiposParticipacao(info.getTiposParticipacaoParticipante().get(participante), pendencia);
				verificaInicioPPG(info.getTiposParticipacaoParticipante().get(participante), pendencia);
				verificaDiscenteDocenteParticipantePosDoc(participanteDiscente,
													participanteDocente,
													participantePosDoc,
													participante, 
													info.getTiposParticipacaoParticipante().get(participante), 
													pendencia);
				
				verificaAtividadeExistenteAno(participante, pendencia, info);
				
				addPendencia(pendencia);
			}
			
		}
	}

	/**
	 * Verifica se o participante possui atividade igual ou posterior a data de início do programa.
	 */
	private void verificaInicioPPG(List<TipoParticipacaoParticipanteExterno> tiposParticipacao, Pendencia pendencia){
		if(tiposParticipacao != null){
			Date dataInicioPrograma = parametros.getPrograma().getDataInicioFuncionamento();
			for(TipoParticipacaoParticipanteExterno tppe :tiposParticipacao){
				if(CalendarUtil.descartarHoras(tppe.getDataInicio()).before(CalendarUtil.descartarHoras(dataInicioPrograma)))
					pendencia.addMensagemErro("Para que seja possível cadastrar o participante externo é necessário que sua data de vínculo com o programa seja maior ou igual a " +
							"data de início do programa (" + StringUtil.formataData(dataInicioPrograma, "dd/MM/yyyy") + ").");
			}
		}
	}
	
	
	
	/**
	 * Verifica se o participante externo possui atividade no ano base do coleta.
	 * @param participante
	 * @param pendencia
	 * @param info
	 */
	private void verificaAtividadeExistenteAno(ParticipanteProgramaIes participante, Pendencia pendencia, InformacoesContextoEnvioColeta info) {
		if (info.getTiposParticipacaoParticipante().containsKey(participante)) {
			if(!info.isPossuiAtividade(participante)){
				String msg = "O participante externo não possui atividade no programa durante o ano base do calendário";
				if(!info.isPosDoc(participante))
					msg += " e por isso não será coletado.";
				pendencia.addMensagemAviso(msg += ".");
			}
		}
	}

	/**
	 * Preenche as informações em comum dos participantes externos
	 * @param idsParticipantes 
	 * @param idsRelacionamento 
	 * @param idsPessoa 
	 * @param participantes
	 * @return
	 */
	private InformacoesContextoEnvioColeta preencherInformacoesParticipante(Collection<Long> idsPessoa, Collection<Long> idsRelacionamento, Collection<Long> idsParticipantes) {
		
		InformacoesContextoEnvioColeta info = new InformacoesContextoEnvioColeta();
		info.setIdentificadoresPessoa(coletaDao.findUltimoIdentificadorByPessoa(idsPessoa));
		info.setTitulosPessoa(coletaDao.findTituloMaisRecenteByPessoa(idsPessoa,getAnoBaseCalendario()));
		info.setAbreviaturasPessoa(coletaDao.findAbreviaturasByPessoa(idsPessoa));
		info.setEmailsPessoa(coletaDao.findEmailsByPessoa(idsPessoa));
		info.setTiposParticipacaoParticipante(partExternoDao.findTiposParticipacao(idsParticipantes, getAnoBaseCalendario()));
		info.setAtividadeParticipante(partExternoDao.findExistenciaParticipacao(idsParticipantes, getIdPrograma(), getAnoBaseCalendario()));
		
		return info;
	}

	/**
	 * Valida os tipos de participação do participante externo
	 * @param tiposParticipacao
	 * @param pendencia
	 */
	private void validateTiposParticipacao(List<TipoParticipacaoParticipanteExterno> tiposParticipacao, Pendencia pendencia) {
		
		if(isEmpty(tiposParticipacao)){
			pendencia.addMensagemErro("O participante externo não possui tipos de participação no período coletado de "+getAnoBaseCalendario()+".");
		}else{
			
			for(TipoParticipacaoParticipanteExterno tipo : tiposParticipacao){
				
				if(!ValidatorUtil.isEmpty(tipo.getTipoParticipacao().getDataFim())){
					pendencia.addMensagemErro("O tipo de participação"+tipo.getTipoParticipacao().getNome()+" associado ao participante externo é inválido.");
				}
				
				if(tipo.getDsUsuarioUltimaAlteracao().equals(TipoParticipacaoParticipanteExterno.DS_INSERT_OUTRO)){
					pendencia.addMensagemAviso("O registro do participante externo foi atualizado automaticamente com o tipo de participação \"Outro\" " +
												"e/ou com a data de inicio de vínculo \"01/01/2013\", tendo em vista que, em consequência do processo de migração, " +
												"essas informações encontravam-se vazias. " +
												"Caso haja necessidade de correção, acessar o respectivo registro.");
				}
			}
		}
	}

	/**
	 * Valida os campos obrigatórios do participante externo
	 * @param info
	 * @param participante
	 * @param pendencia
	 */
	private void validateDadosObrigatorios(InformacoesContextoEnvioColeta info, ParticipanteProgramaIes participante, Pendencia pendencia) {
		ListaMensagens lista = new ListaMensagens();
		
		IdentificadorRegistrado identParticipante = info.getIdentificadoresPessoa().get(participante.getRelacionamentoPessoa().getPessoaFisica());
		ValidatorUtil.validateRequired(identParticipante, "CPF", lista);

		ValidatorUtil.validateRequired(participante.getRelacionamentoPessoa().getPessoaFisica(), "Pessoa", lista);
		ValidatorUtil.validateRequired(participante.getRelacionamentoPessoa().getPessoaFisica().getNmPessoa(), "Nome", lista);
		ValidatorUtil.validateRequired(participante.getRelacionamentoPessoa().getPessoaFisica().getDtNascimento(), "Data Nascimento", lista);
		ValidatorUtil.validateRequired(participante.getRelacionamentoPessoa().getPessoaFisica().getDescricaoTpGenero(), "Sexo", lista);
		ValidatorUtil.validateRequired(participante.getRelacionamentoPessoa().getPessoaFisica().getPais(), "Nacionalidade", lista);
		
		String emailParticipante = info.getEmailsPessoa().get(participante.getRelacionamentoPessoa().getPessoaFisica());
		ValidatorUtil.validateRequired(emailParticipante, "E-mail", lista);
		
		NomeAbnt abreviatura = info.getAbreviaturasPessoa().get(participante.getRelacionamentoPessoa().getPessoaFisica());
		ValidatorUtil.validateRequired(abreviatura, "Abreviatura", lista);
		
//		TituloPessoaFisica tituloAtual = info.getTitulosPessoa().get(participante.getRelacionamentoPessoa().getPessoaFisica());
//		if(ValidatorUtil.validateRequired(tituloAtual, "Título", lista)){
//			ValidatorUtil.validateRequired(tituloAtual.getGrauAcademico(), "Nível", lista);
//			ValidatorUtil.validateRequired(tituloAtual.getDataFimTitulo(), "Data da Titulação", lista);
//			ValidatorUtil.validateRequired(tituloAtual.getAreaConhecimento(), "Área Conhecimento", lista);
//			
//			if(ValidatorUtil.validateRequired(tituloAtual.getInstituicaoEnsino(), "Instituição de Ensino", lista)){
//				ValidatorUtil.validateRequired(tituloAtual.getInstituicaoEnsino().getPais(), "País da Instituição de Ensino", lista);
//			}
//		}
		
		if(!lista.isEmpty()){
			pendencia.addMensagemErro("Há dados obrigatórios que não foram informados.");
		}
	}
	
	/**
	 * Verifica se o discente também é um participante externo, docente ou Pós-Doc no mesmo programa,
	 * e este discente possui um status de saída
	 * @param participanteDiscente
	 * @param participanteDocente
	 * @param pessoa
	 * @param tiposParticipacao
	 * @param pendencia
	 */
	private void verificaDiscenteDocenteParticipantePosDoc(Map<Discente, List<Pair<Date, Date>>> participanteDiscente, Map<Pessoa, List<Pair<Date, Date>>> participanteDocente, Map<Pessoa,
														List<Pair<Date, Date>>> participantePosDoc, ParticipanteProgramaIes participante, List<TipoParticipacaoParticipanteExterno> tiposParticipacao, Pendencia pendencia) {
		
		if(tiposParticipacao != null){
			
			for(TipoParticipacaoParticipanteExterno tppe : tiposParticipacao){
				
				EnvioColetaHelper.verificaDiscenteDocenteParticipantePosDoc(participanteDocente, TipoRelacionamentoPessoa.TIPO_DOCENCIA,
																participante.getPessoa(), TipoRelacionamentoPessoa.TIPO_PARTICIPANTE_EXTERNO, 
																tppe.getDataInicio(), tppe.getDataFim(), 
																pendencia, 
																parametros.getCalendario());
				
				/*EnvioColetaHelper.verificaDiscenteDocenteParticipantePosDoc(participanteDiscente, TipoRelacionamentoPessoa.TIPO_DISCENCIA,
																pessoa, TipoRelacionamentoPessoa.TIPO_PARTICIPANTE_EXTERNO, 
																tppe.getDataInicio(), tppe.getDataFim(),
																pendencia, 
																parametros.getCalendario());*/
				
				verificaDiscenteParticipante(participanteDiscente,tppe, participante,pendencia);

				EnvioColetaHelper.verificaDiscenteDocenteParticipantePosDoc(participantePosDoc, TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_PESQUISA_POS_DOC,
																participante.getPessoa(), TipoRelacionamentoPessoa.TIPO_PARTICIPANTE_EXTERNO,
																tppe.getDataInicio(), tppe.getDataFim(),
																pendencia,
																parametros.getCalendario());
			}
		}
	}
	
	
	private void verificaDiscenteParticipante(Map<Discente, List<Pair<Date, Date>>> participantsDiscente, TipoParticipacaoParticipanteExterno tipoPpe, ParticipanteProgramaIes participante , Pendencia pendencia) {
	    for(Discente discente : participantsDiscente.keySet()) {
	        Pessoa pessoa = discente.getRelacionamentoPessoa().getSubPapel().getPessoa();
	        if(pessoa.getId() != participante.getPessoa().getId()) {
	            continue;
            } else {
                Date dtFirst = tipoPpe.getDataInicio();
                Date dtFim = tipoPpe.getDataFim() != null ? tipoPpe.getDataFim() : CalendarUtil.criarData(31, 12, parametros.getCalendario().getAnoBase());
                
                for(Pair<Date, Date> pair : participantsDiscente.get(discente)){
                    Date inicioPessoa = pair.getFirst();
                    Date fimPessoa    = pair.getSecond();

                    if(EnvioColetaHelper.checkPeriodosConcomitantes(inicioPessoa, fimPessoa, dtFirst, dtFim)){
                    	Long idIesParticipacao  = participante.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getId();
                        Long idIesDiscente = discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId();

                        if(idIesDiscente.longValue() == idIesParticipacao.longValue()) {
                            pendencia.addMensagemAviso("O participante externo possui associação de discente ativo no programa. "
    								+ "É importante salientar que este cadastro concomitante impactará diretamente os indicadores do programa na avaliação.");
                            break;
                        }
                    }
                }
            }
        }
    }

}
