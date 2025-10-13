package br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Date;
import java.util.HashSet;
import java.util.List;

import javax.inject.Inject;

import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.BancaExaminadora;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoFinanciador;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.ppgcoleta.dao.DadosColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.comum.InformacoesContextoEnvioColeta;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.BancaExaminadoraColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.DiscenteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.DocenteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.ParticipanteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.PosDocColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.TrabalhoConclusaoColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.TrabalhoConclusaoFinanciadorColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ECategoriaVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ParametrosExecutorVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.Pendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ResultadoVerificacaoPendenciaObserver;

/**
 * Verificador de pendências para a categoria Trabalho de Conclusão
 * @author Jusabe Samuel
 */
public class ExecutorVerificacaoPendenciaTrabalhoConclusao extends AbstractExecutorVerificacaoPendencia {

	@Inject
	private TrabalhoConclusaoColetaDao trabalhoConclusaoColetaDao;
	
	@Inject
	private DiscenteColetaDao discenteColetaDao;
	
	@Inject
	private DocenteColetaDao docenteColetaDao;
	
	@Inject
	private ParticipanteColetaDao participanteColetaDao;
	
	@Inject
	private BancaExaminadoraColetaDao bancaExaminadoraColetaDao;
	
	@Inject
	private TrabalhoConclusaoFinanciadorColetaDao trabalhoConclusaoFinanciadorColetaDao;
	
	@Inject
	private DadosColetaDao dadosColetaDao;
	
	@Inject
	private InformacoesContextoEnvioColeta info;

	@Inject
	private PosDocColetaDao posDocColetaDao;
	
	@Override
	public void setParametros(ParametrosExecutorVerificacaoPendencia parametros, ResultadoVerificacaoPendenciaObserver observer) {
		this.categoria = ECategoriaVerificacaoPendencia.TRABALHOCONCLUSAO;
		this.parametros = parametros;
		this.observer = observer;
	}

	@Override
	public void executarVerificacao() throws IOException, SQLException {
		
		List<TrabalhoConclusao> trabalhos = trabalhoConclusaoColetaDao.findByPrograma(getAnoBaseCalendario(), getIdPrograma(), getIdInstituicaoEnsinoRede());
		
		if(isNotEmpty(trabalhos)){
			
			preencherInformacoesContextoEnvioColeta(trabalhos);
			
			for(TrabalhoConclusao trabalho : trabalhos){
				
				Pendencia pendencia = criarPendencia(trabalho.getProducao().getNome().toUpperCase(), 
													isProgramaEmRede() ? trabalho.getProducao().getInstituicaoEnsino().getSgInstituicaoEnsino() : null,
													trabalho);
				
				validateDadosObrigatorios(trabalho, pendencia);
				
				validateSubtipoTrabalho(parametros.getPrograma(), trabalho, pendencia);
				
				validateAutorTrabalho(info, trabalho, pendencia);
				
				validateOrientadorTrabalho(info, trabalho, pendencia);
				
				validateContextoTrabalho(trabalho.getProducao(), pendencia);
				
				validateBancaExaminadora(info, trabalho, pendencia);			
				
				validateFinanciadoresTrabalho(parametros.getPrograma(), info.getFinanciadoresTrabalho().get(trabalho), pendencia);
				
				validateAtividadeFutura(info, trabalho, pendencia);
				
				addPendencia(pendencia);
			}
		
		}
	}

	/**
	 * Preenche os dados necessários para a validação
	 * @param trabalhos
	 * @return
	 */
	private InformacoesContextoEnvioColeta preencherInformacoesContextoEnvioColeta(List<TrabalhoConclusao> trabalhos) {
		
		List<Long> idsTrabalhoConclusao = SucupiraUtil.getIdsObjetos(trabalhos);
		
		info.setBancaExaminadora(bancaExaminadoraColetaDao.findGeral(idsTrabalhoConclusao, getIdPrograma()));
		info.setFinanciadoresTrabalho(trabalhoConclusaoFinanciadorColetaDao.findGeral(idsTrabalhoConclusao));
		
		HashSet<Long> idsParticipante = new HashSet<Long>();
		HashSet<Long> idsDocente = new HashSet<Long>();
		HashSet<Long> idsPosDoc = new HashSet<>();
		
		if(isNotEmpty(info.getBancaExaminadora())){
			for(HashSet<BancaExaminadora> listaBanca : info.getBancaExaminadora().values()){
				for(BancaExaminadora banca : listaBanca){
					if(isNotEmpty(banca.getDocente()))
						idsDocente.add(banca.getDocente().getId());
					else if(isNotEmpty(banca.getPartExterno()))
						idsParticipante.add(banca.getPartExterno().getId());
					else if (isNotEmpty(banca.getPosDoc()))
						idsPosDoc.add(banca.getPosDoc().getId());
				}
			}
		}
			
		HashSet<Long> idsPessoa = new HashSet<Long>();
		HashSet<Long> idsRelacionamento = new HashSet<Long>();
		
		for(TrabalhoConclusao trabalho : trabalhos){
			if(isNotEmpty(trabalho.getAutorSelecionado())){
				idsPessoa.add(trabalho.getAutorSelecionado().getRelacionamento().getPessoaFisica().getId());
			}
			if(isNotEmpty(trabalho.getOrientador())){
				idsRelacionamento.add(trabalho.getOrientador().getRelacionamentoOrientador().getId());
			}
		}
			
		if(isNotEmpty(idsRelacionamento)){
			info.setDatasRelacionamentoPrograma(dadosColetaDao.findDatasPrograma(idsRelacionamento, getIdPrograma()));
		}
		if(isNotEmpty(idsPessoa)){
			info.setDatasPessoaPrograma(discenteColetaDao.findDiscentes(idsPessoa, getIdPrograma(), getAnoBaseCalendario()));
		}
		if(isNotEmpty(idsDocente)){
			info.setDatasDocentePrograma(docenteColetaDao.findDatasPrograma(idsDocente));
		}
		if(isNotEmpty(idsParticipante)){
			info.setDatasParticipantePrograma(participanteColetaDao.findDatasPrograma(idsParticipante));
		}
		if (isNotEmpty(idsPosDoc))
			info.setDatasPosDocPrograma(posDocColetaDao.findDatasPosDoc(idsPosDoc));
		
		return info;
	}

	/**
	 * Valida o subtipo trabalho de conclusão
	 * @param info
	 * @param programa
	 * @param trabalho
	 * @param pendencias
	 */
	private void validateSubtipoTrabalho(Programa programa, TrabalhoConclusao trabalho, Pendencia pendencias) {
		if(!programa.getModalidade().isProfissional() && !trabalho.getProducao().getSubtipo().isTeseOuDissertacao()){
			pendencias.addMensagemErro("O Tipo de Trabalho de Conclusao " + trabalho.getProducao().getSubtipo().getNome() + " não é válido para a modalidade do programa.");
		}
	}

	/**
	 * Verifica se a atividade futura é válida
	 * @param info
	 * @param trabalho
	 * @param pendencias
	 */
	private void validateAtividadeFutura(InformacoesContextoEnvioColeta info, TrabalhoConclusao trabalho, Pendencia pendencias) {
		/* Verifica se o tipo de expectativa de atuação existe. */
		if(	isNotEmpty(trabalho.getAtividadeAtuacao()) && 
			isEmpty(trabalho.getAtividadeAtuacao().getTipoExpectativaAtuacao()) &&
			isEmpty(trabalho.getAtividadeAtuacao().getTpVinculo()) &&
			isEmpty(trabalho.getAtividadeAtuacao().getTipoEntidadeAtuacao())){
			pendencias.addMensagemErro("O tipo de expectativa de atuação associado ao discente é inválido.");
		}
	}

	/**
	 * Valida o autor do trabalho de conclusão
	 * @param info
	 * @param trabalho
	 * @param pendencias
	 */
	private void validateAutorTrabalho(InformacoesContextoEnvioColeta info, TrabalhoConclusao trabalho, Pendencia pendencias) {
		/* Verifica se o autor do trabalho de conclusão foi removido. */
		if(isNotEmpty(trabalho.getAutorSelecionado())){
			if(!info.isEntidadeAtiva(trabalho.getAutorSelecionado().getRelacionamento().getPessoaFisica(), trabalho.getProducao().getDataProducao()))
				pendencias.addMensagemErro("O autor " +
										TipoRelacionamentoPessoa.getTipoDescricao(trabalho.getAutorSelecionado().getRelacionamento().getTipoRelacionamento().getId()).toLowerCase() + 
										" "+ trabalho.getAutorSelecionado().getRelacionamento().getPessoa().getNmPessoa() +
										" encontra-se inativo ou não pertence ao programa no dia do trabalho de conclusão.");
		}
	}

	/**
	 * Valida o orientador do trabalho de conclusão
	 * @param info
	 * @param trabalho
	 * @param pendencias
	 */
	private void validateOrientadorTrabalho(InformacoesContextoEnvioColeta info, TrabalhoConclusao trabalho, Pendencia pendencias) {
		if(isEmpty(trabalho.getOrientador())){
			pendencias.addMensagemErro("O trabalho de conclusão deve possuir um orientador.");
		
		}else{
			
			if(!info.isEntidadeAtiva(trabalho.getOrientador().getOrientacao().getRelacionamentoOrientador(), trabalho.getProducao().getDataProducao())){
				pendencias.addMensagemErro("O orientador " +
										TipoRelacionamentoPessoa.getTipoDescricao(trabalho.getOrientador().getOrientacao().getRelacionamentoOrientador().getTipoRelacionamento().getId()).toLowerCase() + 
										" "+ trabalho.getOrientador().getOrientacao().getRelacionamentoOrientador().getPessoa().getNmPessoa() +
										" encontra-se inativo ou não pertence ao programa no dia do trabalho de conclusão.");
			}
		}
	}

	/**
	 * Valida os campos obrigatórios
	 * @param info
	 * @param trabalho
	 * @param pendencias
	 */
	private void validateDadosObrigatorios(TrabalhoConclusao trabalho, Pendencia pendencias) {
		
		if(!trabalho.isConsistente()){
			pendencias.addMensagemErro("O trabalho encontra-se inconsistente.");
		}else{
			
			ListaMensagens lista = new ListaMensagens();
			ValidatorUtil.validateRequired(trabalho.getProducao().getNome(), "Nome", lista);
			ValidatorUtil.validateRequired(trabalho.getProducao().getDataProducao(), "Data da Publicação", lista);
			ValidatorUtil.validateRequired(trabalho.getAutorSelecionado(), "Autor", lista);
			ValidatorUtil.validateRequired(trabalho.getTxResumo(), "Resumo", lista);
			ValidatorUtil.validateRequired(trabalho.getTxPalavraChave(), "Palavras-chave", lista);
			ValidatorUtil.validateRequired(trabalho.getIdArquivo(), "Documento", lista);
			ValidatorUtil.validateRequired(trabalho.getProducao().getSubtipo(), "Tipo de Trabalho de Conclusão", lista);
			
			if(!lista.isEmpty()){
				pendencias.addMensagemErro("Há dados obrigatórios que não foram informados.");
			}
		}
	}

	/**
	 * Valida os dados do contexto do trabalho
	 * @param producao
	 * @param pendencias
	 */
	private void validateContextoTrabalho(Producao producao, Pendencia pendencias) {
		if(isNotEmpty(producao.getAreaConcentracao()) && !CalendarUtil.isOrdemTemporal(producao.getAreaConcentracao().getDataInclusao(), producao.getDataProducao(), true)){
			pendencias.addMensagemErro(String.format(	"A área de concentração associada ao trabalho tem data de início %s posterior a data do trabalho de conclusão %s.", 
														StringUtil.formataData(producao.getAreaConcentracao().getDataInclusao()),
														StringUtil.formataData(producao.getDataProducao())));
		}
		if(isNotEmpty(producao.getLinhaPesquisa()) && !CalendarUtil.isOrdemTemporal(producao.getLinhaPesquisa().getDhInicio(), producao.getDataProducao(), true)){
			pendencias.addMensagemErro(String.format(	"A linha de pesquisa associada ao trabalho tem data de início %s posterior a data do trabalho de conclusão %s.", 
														StringUtil.formataData(producao.getLinhaPesquisa().getDhInicio()),
														StringUtil.formataData(producao.getDataProducao())));
		}
		if(isNotEmpty(producao.getProjeto()) && !CalendarUtil.isOrdemTemporal(producao.getProjeto().getDataInicio(), producao.getDataProducao(), true)){
			pendencias.addMensagemErro(String.format(	"O projeto de pesquisa associado ao trabalho tem data de início %s posterior a data do trabalho de conclusão %s.", 
														StringUtil.formataData(producao.getProjeto().getDataInicio()),
														StringUtil.formataData(producao.getDataProducao())));
		}
	}

	/**
	 * Vakuda a banca examinadora
	 * @param info
	 * @param trabalho
	 * @param pendencias
	 */
	private void validateBancaExaminadora(InformacoesContextoEnvioColeta info, TrabalhoConclusao trabalho, Pendencia pendencias) {
		if(isEmpty(info.getBancaExaminadora().get(trabalho))){
			pendencias.addMensagemErro("A banca examinadora deve ser composta por pelo menos um membro.");
		}else{
			for(BancaExaminadora banca : info.getBancaExaminadora().get(trabalho)){
				if(!info.isEntidadeAtiva(banca, trabalho.getProducao().getDataProducao())){
					pendencias.addMensagemErro("O "+TipoRelacionamentoPessoa.getTipoDescricao(banca.getRelacionamentoPessoa().getTipoRelacionamento().getId()).toLowerCase() +
							" " + banca.getRelacionamentoPessoa().getPessoa().getNmPessoa() + " membro da banca" +
							" encontra-se inativo ou não pertence ao programa" +
							(banca.getRelacionamentoPessoa().isParticipanteExterno() ? " ou não possui tipos de participação": "") + 
							" no dia do trabalho de conclusão.");
				}

				if(ValidatorUtil.isNotEmpty(banca.getEgresso())) {
				    Date dataTitulacaoEgresso = banca.getEgresso().getDataTitulacao();
                    if( (dataTitulacaoEgresso.getTime() >= trabalho.getProducao().getDataProducao().getTime()) ) {
                        pendencias.addMensagemErro("A data de titulação do egresso "+ banca.getRelacionamentoPessoa().getPessoa().getNmPessoa() + ", deve ser anterior à data de titulação do trabalho de conclusão de curso.");
                    }
                }
			}
		}
		
	}

	/**
	 * Valida o financiador do trabalho
	 * @param info
	 * @param programa
	 * @param trabalho
	 * @param pendencias
	 */
	private void validateFinanciadoresTrabalho(Programa programa, HashSet<TrabalhoConclusaoFinanciador> listaTrabalhoFinanciador, Pendencia pendencias) {
		/* Verifica os financiadores associados ao trabalho de conclusão. */
		if(!ValidatorUtil.isEmpty(listaTrabalhoFinanciador)){
			for(TrabalhoConclusaoFinanciador f : listaTrabalhoFinanciador){
				ProgramaFinanciador programaFinanciador = f.getProgramaFinanciador();					
				
				/* Verifica se o financiador foi removido. */
				if(programaFinanciador.getFinanciador().getDhFim() != null){
					pendencias.addMensagemErro(	"O financiador " +  
												programaFinanciador.getFinanciador().getPessoa().getNmPessoa().toUpperCase() + 
												" foi removido pela CAPES.");
				}
				
				/* Verifica se o financiador está associado ao programa. */
				if(isNotEmpty(programaFinanciador.getDtFim()) || programaFinanciador.getPrograma().getId() != programa.getId()){
					pendencias.addMensagemErro("O financiador " + programaFinanciador.getFinanciador().getPessoa().getNmPessoa().toUpperCase() +
											" com o programa fomento " + programaFinanciador.getNomeProgramaFomento() +
											" associado ao trabalho de conclusão não pertence ao programa. Caso o mesmo apareça em sua" +
											" listagem, remova a associação e a faça novamente.");
				}
				
				/* Verifica se o financiador possui um programa de fomento associado. */
				if(isEmpty(programaFinanciador.getProgramaCapes()) && isEmpty(programaFinanciador.getProgramaExterno())){
					pendencias.addMensagemErro("O financiador " + programaFinanciador.getFinanciador().getPessoa().getNmPessoa().toUpperCase() + 
											" vinculado ao trabalho de conclusão não possui um programa de fomento associado.");
				}
				
				if(isNotEmpty(programaFinanciador.getProgramaExterno()) && isNotEmpty(programaFinanciador.getProgramaExterno().getDataFim())){
					pendencias.addMensagemErro("O programa de fomento externo " + 
											programaFinanciador.getProgramaExterno().getNmProgramaExterno().toUpperCase() +
											" vinculado ao financiador " + programaFinanciador.getFinanciador().getPessoa().getNmPessoa().toUpperCase() + 
											" é inválido.");
				}
			}
		}
	}
	
}
