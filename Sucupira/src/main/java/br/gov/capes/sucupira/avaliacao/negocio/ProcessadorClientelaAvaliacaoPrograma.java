package br.gov.capes.sucupira.avaliacao.negocio;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sae.dao.ConsultasSAEDao;
import br.gov.capes.sae.dominio.ModalidadeSAE;
import br.gov.capes.sucupira.avaliacao.dao.AcessoAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.AvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.ClientelaAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.ContextoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.ContextoRelacionamentoDao;
import br.gov.capes.sucupira.avaliacao.dao.EntidadeAvaliativaProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAreaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.SituacaoAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AcessoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.AvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.ContextoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.ContextoRelacionamento;
import br.gov.capes.sucupira.avaliacao.dominio.EntidadeAvaliativaPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.helper.AgendaClientelaHelper;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
public class ProcessadorClientelaAvaliacaoPrograma extends ProcessadorSucupira {

	/** Responsável pelas consultas referente ao contexto de avaliação */
	@Inject
	private ContextoAvaliacaoDao contextoAvaliacaoDao;
	
	@Inject
	private ClientelaAvaliacaoProgramaDao clientelaDao;
	
	@Inject
	private EntidadeAvaliativaProgramaDao entidadeDao;
	
	@Inject
	private FichaAreaAvaliacaoDao fichaAreaDao;
	
	@Inject
	private FichaAvaliacaoProgramaDao fichaProgramaDao;
	
	@EJB
	private ProcessadorSituacaoAvaliacaoPrograma processadorSituacaoAvaliacao;
	
	@EJB
	private ProcessadorAvaliacaoPrograma processadorAvaliacao;
	
	public void cadastrar(ContextoAvaliacao clientela, List<Programa> programas, List<RelacionamentoPessoa> comissao) throws NegocioException{
		validarContexto(clientela);
		validarProgramas(clientela,programas);
		validarComissao(clientela,comissao);
		
		Map<ProgramaModalidade, FichaAreaAvaliacao> fichasArea = null;
		Map<Programa, FichaAvaliacaoPrograma> fichasPrograma = null;
		if (clientela.getEtapaAvaliacao().getTipoEtapa().isAvaliacao()){
			fichasArea = fichaAreaDao.findByAreaEtapa(clientela.getAreaAvaliacao().getId(), clientela.getEtapaAvaliacao().getId());
			fichasPrograma = fichaProgramaDao.findByEtapaPrograma(clientela.getEtapaAvaliacao().getId(), SucupiraUtil.getIdsObjetos(programas));
			
			for (Programa ppg : programas){
				if (!fichasPrograma.containsKey(ppg)){
				
					if (!fichasArea.containsKey(ppg.getModalidade()))
						throw new NegocioException(
								String.format("Não existe uma ficha com pesos chancelados disponível para programas na área de avaliação %s, modalidade %s e etapa %s.",
										clientela.getAreaAvaliacao().getNome(),
										ppg.getModalidade().getNome(),
										clientela.getEtapaAvaliacao().getNmEtapaAvaliacao())
							);
				}
			}
		}
		
		try {
			
			if (clientela.getId() == 0)
				clientelaDao.save(clientela);
			else
				clientelaDao.update(clientela);
			
			cadastrarConsultores(clientela, comissao);
			cadastrarProgramas(clientela, programas);
			
			if (clientela.getEtapaAvaliacao().getTipoEtapa().isAvaliacao()){
				RelacionamentoPessoa rel = getDao(RelacionamentoPessoaDao.class).findPrimeiroRelByPessoa(getUsuarioLogado().getId());
				for (Programa ppg : programas){
					if (!fichasPrograma.containsKey(ppg)){
						FichaAreaAvaliacao fichaArea = fichasArea.get(ppg.getModalidade());
						
						FichaAvaliacaoPreenchida preenchimento = new FichaAvaliacaoPreenchida();
						preenchimento.setFichaAreaAvaliacao(fichaArea);
						preenchimento.setFichaAvaliacao(fichaArea.getFicha());
						if(preenchimento.getAprovadaAposDiligenciaB()== null) {
							preenchimento.setAprovadaAposDiligenciaB(2);
						}if(preenchimento.getAprovadaDoutoradoAposDiligenciaB()==null) {
							preenchimento.setAprovadaDoutoradoAposDiligenciaB(2);
						}if(preenchimento.getAprovadaDoutoradoB()==null) {
							preenchimento.setAprovadaDoutoradoB(0);
						}if(preenchimento.getAprovadaB()==null) {
							preenchimento.setAprovadaB(0);	
						}
						clientelaDao.save(preenchimento);
						
						SituacaoFichaPreenchida situacao = new SituacaoFichaPreenchida();
						situacao.setPreenchimentoFicha(preenchimento);
						situacao.setTipo(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.NAO_PREENCHIDA));
						situacao.setDataSituacao(new Date());
						situacao.setConsultor(rel);
						
						clientelaDao.save(situacao);
						
						preenchimento.setSituacao(situacao);
						clientelaDao.update(preenchimento);
						
						FichaAvaliacaoPrograma fichaPrograma = new FichaAvaliacaoPrograma();
						fichaPrograma.setPreenchimentoFicha(preenchimento);
						fichaPrograma.setPrograma(ppg);
						
						clientelaDao.save(fichaPrograma);
					}
				}
			}
			
			clientelaDao.finalizarProcesso();
			
		} catch (Exception e) {
			clientelaDao.clear();
			throw new NegocioException(e);
		}
	}
	
	public void remover(ContextoAvaliacao contexto) throws Exception{
		validarRemocaoProgramas(contexto,new ArrayList<Programa>());
		
		List<Programa> programasRemovidos = new ArrayList<Programa>();
		List<EntidadeAvaliativaPrograma> entidades = entidadeDao.findByContextoAvaliacao(contexto.getId());
		for (EntidadeAvaliativaPrograma entidade : entidades){
			programasRemovidos.add(entidade.getPrograma());
			clientelaDao.remove(entidade);
		}
		if (!programasRemovidos.isEmpty()){
			Map<Programa,AvaliacaoPrograma> mapaAvalPrograma =  getDao(AvaliacaoProgramaDao.class).findByProgramasPeriodo(SucupiraUtil.getIdsObjetos(programasRemovidos), 
					contexto.getPeriodoAvaliacao().getId());
			processadorSituacaoAvaliacao.removerSituacaoAtual(new ArrayList<AvaliacaoPrograma>(mapaAvalPrograma.values()));
		}
		
		List<ContextoRelacionamento> comissao = getDao(ContextoRelacionamentoDao.class).findByContextoAvaliacao(contexto.getId());
		for (ContextoRelacionamento consultor : comissao){
			clientelaDao.remove(consultor);
		}
		
		AcessoAvaliacaoPrograma acesso = getDao(AcessoAvaliacaoProgramaDao.class).findByContextoAvaliacao(contexto.getId());
		if (acesso != null)
			clientelaDao.remove(acesso);
			
		clientelaDao.remove(contexto);
	}
	
	/**
	 * Método responsável pelo cadastro de consultores no contexto de avaliação
	 * 
	 * @param contexto
	 * @throws DAOException 
	 */
	public void cadastrarConsultores(ContextoAvaliacao contexto, List<RelacionamentoPessoa> consultores) throws DAOException{
		List<ContextoRelacionamento> listaAtual = getDao(ContextoRelacionamentoDao.class).findByContextoAvaliacao(contexto.getId());
		
		for(RelacionamentoPessoa rel : consultores){
			boolean existe = false;
			
			for(ContextoRelacionamento contRel : listaAtual){
				if(contRel.getRelacionamento().getId() == rel.getId()){
					if (rel.isSelecionado()) {
						if (contRel.isRelatorCtc() != rel.isRelator()) {
							clientelaDao.updateField(ContextoRelacionamento.class, contRel.getId(), "IN_RELATOR_CTC", rel.isRelator());
						}
						existe = true;
						break;
					}
				}
			}
			
			if(!existe && rel.isSelecionado()){
				ContextoRelacionamento cr = new ContextoRelacionamento();
				cr.setContextoAvaliacao(contexto);
				cr.setRelacionamento(rel);
				cr.setRelatorCtc(rel.isRelator());
				clientelaDao.save(cr);
			}
		}
		
		for(ContextoRelacionamento contRel : listaAtual){
			boolean existe = false;
			for(RelacionamentoPessoa rel : consultores){
				
				if(contRel.getRelacionamento().getId() == rel.getId()){
					if (rel.isSelecionado()) {
						existe = true;
						break;
					}
				}
			}
			
			if(!existe){
				clientelaDao.remove(contRel);
			}
		}
	}
	
	private void cadastrarProgramas(ContextoAvaliacao contexto, List<Programa> programas) throws Exception {
		List<EntidadeAvaliativaPrograma> entidades = entidadeDao.findByContextoAvaliacao(contexto.getId());
		
		List<Programa> programasAdicionados = new ArrayList<Programa>();
		
		for (Programa programa : programas){
			boolean existe = false;
			for (EntidadeAvaliativaPrograma entidade : entidades){
				if (programa.equals(entidade.getPrograma())){
					existe = true;
					break;
				}
			}
			
			if (!existe){
				EntidadeAvaliativaPrograma entidade = new EntidadeAvaliativaPrograma();
				entidade.setContextoAvaliacao(contexto);
				entidade.setPrograma(programa);
				entidade.setAtivo(true);
				clientelaDao.save(entidade);
				programasAdicionados.add(programa);
			}
			
		}
			
		if (!programasAdicionados.isEmpty())
			atualizarSituacaoPrograma(contexto,programasAdicionados);
		
		List<Programa> programasRemovidos = new ArrayList<Programa>();
		for (EntidadeAvaliativaPrograma entidade : entidades){
			boolean existe = false;
			for (Programa programa : programas){
				if (programa.equals(entidade.getPrograma())){
					existe = true;
					break;
				}
			}
			
			if (!existe){
				programasRemovidos.add(entidade.getPrograma());
				clientelaDao.remove(entidade);
			}
		}
		if (!programasRemovidos.isEmpty()){
			Map<Programa,AvaliacaoPrograma> mapaAvalPrograma =  getDao(AvaliacaoProgramaDao.class).findByProgramasPeriodo(SucupiraUtil.getIdsObjetos(programasRemovidos), 
					contexto.getPeriodoAvaliacao().getId());
			processadorSituacaoAvaliacao.removerSituacaoAtual(new ArrayList<AvaliacaoPrograma>(mapaAvalPrograma.values()));
		}
	}

	private void atualizarSituacaoPrograma(ContextoAvaliacao contexto,List<Programa> programas) throws Exception {
		TipoSituacaoAvaliacaoPrograma tipoSituacao = null;
		
		if (contexto.getEtapaAvaliacao().getTipoEtapa().isAvaliacao())
			tipoSituacao = new TipoSituacaoAvaliacaoPrograma(TipoSituacaoAvaliacaoPrograma.PENDENTE_ANALISE_MERITO);
		else if (contexto.getEtapaAvaliacao().getTipoEtapa().isHomologacaoCTC() && contexto.getEtapaAvaliacao().getSubtipoEtapa().isAnalise())
			tipoSituacao = new TipoSituacaoAvaliacaoPrograma(TipoSituacaoAvaliacaoPrograma.PENDENTE_HOMOLOGACAO_CTC);
		else if (contexto.getEtapaAvaliacao().getTipoEtapa().isHomologacaoCTC() && contexto.getEtapaAvaliacao().getSubtipoEtapa().isReconsideracao())
			tipoSituacao = new TipoSituacaoAvaliacaoPrograma(TipoSituacaoAvaliacaoPrograma.PENDENTE_HOMOLOGACAO_CTC_RECONSIDERACAO);
		else if (contexto.getEtapaAvaliacao().getTipoEtapa().isReconsideracao())
			tipoSituacao = new TipoSituacaoAvaliacaoPrograma(TipoSituacaoAvaliacaoPrograma.PENDENTE_ANALISE_MERITO_RECONSIDERACAO);
		
		Map<Programa, AvaliacaoPrograma> avalPrograma = getDao(AvaliacaoProgramaDao.class)
				.findByProgramasPeriodo(SucupiraUtil.getIdsObjetos(programas), 
						contexto.getEtapaAvaliacao().getPeriodoAvaliacao().getId());
		
		List<Programa> avaliacoesAdicionados = new ArrayList<Programa>();
		for (Programa programa : programas)
			if (!avalPrograma.containsKey(programa))
				avaliacoesAdicionados.add(programa);
		
		if (!avaliacoesAdicionados.isEmpty()){
			avalPrograma.putAll(processadorAvaliacao.cadastrar(avaliacoesAdicionados, contexto.getEtapaAvaliacao().getPeriodoAvaliacao()));
		}
		processadorSituacaoAvaliacao.atualizarSituacao(new ArrayList<AvaliacaoPrograma>(avalPrograma.values()), tipoSituacao, getTextoJustificativaClientela(contexto));
	}
	
	/**
	 * Método responsável em retornar uma mensagem de justificativa de inclusão de uma proposta
	 * em uma clientela
	 * 
	 * @param tipoEtapa
	 * @return
	 * @throws NegocioException
	 */
	private String getTextoJustificativaClientela(ContextoAvaliacao contexto) throws NegocioException{
		String just =  "Inclusão em Clientela de %s.";
		
		if (contexto.getEtapaAvaliacao().getTipoEtapa().isAvaliacao())
			return String.format(just, "Avaliação");
		else if (contexto.getEtapaAvaliacao().getTipoEtapa().isTriagem())
			return String.format(just, "Triagem");
		else if (contexto.getEtapaAvaliacao().getTipoEtapa().isHomologacaoCTC() && contexto.getEtapaAvaliacao().getSubtipoEtapa().isAnalise())
			return String.format(just, "Homologação da Avaliação");
		else if (contexto.getEtapaAvaliacao().getTipoEtapa().isHomologacaoCTC() && contexto.getEtapaAvaliacao().getSubtipoEtapa().isReconsideracao())
			return String.format(just, "Homologação da Reconsideração");
		else if (contexto.getEtapaAvaliacao().getTipoEtapa().isReconsideracao())
			return String.format(just, "Reconsideração da Avaliação");
		
		return null;
	}
	
	/**
	 * Responsável por inativar uma entidade avaliativa de um programa
	 * 
	 * @param entidade
	 * @throws DAOException 
	 */
	private void inativarEntidadeAvaliativaPrograma(EntidadeAvaliativaPrograma entidade) throws DAOException{
		if(ValidatorUtil.isNotEmpty(entidade))
			getGenericDao().updateField(EntidadeAvaliativaPrograma.class, entidade.getId(), "ativo", false);
	}
	
	/**
	 * Responsável por ativar uma entidade avaliativa de um programa
	 * 
	 * @param entidade
	 * @throws DAOException 
	 */
	private void ativarEntidadeAvaliativaPrograma(EntidadeAvaliativaPrograma entidade) throws DAOException{
		if(ValidatorUtil.isNotEmpty(entidade))
			getGenericDao().updateField(EntidadeAvaliativaPrograma.class, entidade.getId(), "ativo", true);
	}
	
	/**
	 * Responsável por inativar um programa associado a uma clientela
	 * 
	 * @param proposta
	 * @param tipoEtapa
	 * @throws DAOException
	 */
	public void inativarProgramaClientela(Programa programa, long periodo, long tipoEtapa) throws DAOException{
		if(ValidatorUtil.isNotEmpty(programa)){
			EntidadeAvaliativaPrograma entidade = getDao(EntidadeAvaliativaProgramaDao.class).findUltimaByProgramaPeriodoTipoESubTipoEtapa(programa.getId(), periodo, tipoEtapa, 0, true);
			inativarEntidadeAvaliativaPrograma(entidade);
		}
	}
	
	/**
	 * Responsável por ativar um programa associada a uma clientela
	 * 
	 * @param proposta
	 * @param tipoEtapa
	 * @throws DAOException
	 */
	public void ativarProgramaUltimaClientela(Programa programa, long periodo, long tipoEtapa) throws DAOException{
		if(ValidatorUtil.isNotEmpty(programa)){
			EntidadeAvaliativaPrograma entidade = getDao(EntidadeAvaliativaProgramaDao.class).findUltimaByProgramaPeriodoTipoESubTipoEtapa(programa.getId(), periodo, tipoEtapa, 0, false);
			ativarEntidadeAvaliativaPrograma(entidade);
		}
	}
	
	/**
	 * Responsável por remover o programa da ultima clientela do tipo de etapa informado de uma clientela
	 * 
	 * @param proposta
	 * @param tipoEtapa
	 * @throws DAOException
	 */
	public void removerProgramaUltimaClientela(Programa programa, long periodo, Long tipoEtapa) throws DAOException{
		if(ValidatorUtil.isNotEmpty(programa)){
			EntidadeAvaliativaPrograma entidade = getDao(EntidadeAvaliativaProgramaDao.class).findUltimaByProgramaPeriodoTipoESubTipoEtapa(programa.getId(), periodo, tipoEtapa, 0, false);
			if (ValidatorUtil.isNotEmpty(entidade))
				remove(entidade);
		}
	}
	
	public void removerProgramaUltimaClientela(Map<AvaliacaoPrograma, Long> mapTpEtapa) throws DAOException {
		for(AvaliacaoPrograma av : mapTpEtapa.keySet()) {
			removerProgramaUltimaClientela(av.getPrograma(), av.getPeriodoAvaliacao().getId(), mapTpEtapa.get(av));
		}
		
	}
	
	private void validarContexto(ContextoAvaliacao contexto) throws NegocioException {
		ListaMensagens erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(contexto.getPeriodoAvaliacao(), "Período de Avaliação", erros);
		ValidatorUtil.validateRequired(contexto.getEtapaAvaliacao(), "Etapa de Avaliação", erros);
		ValidatorUtil.validateRequired(contexto.getAreaAvaliacao(), "Área de Avaliação", erros);
		ValidatorUtil.validateCampoDate(contexto.getDataInicial(), "Data Inicial", erros);
		ValidatorUtil.validateCampoDate(contexto.getDataFinal(), "Data Final", erros);
		ValidatorUtil.validaOrdemTemporalDatas(contexto.getDataInicial(), contexto.getDataFinal(), true, "Período", erros);
		
		if (contextoAvaliacaoDao.existeClientela(contexto.getId(), contexto.getEtapaAvaliacao().getId(), 
				contexto.getEtapaAvaliacao().getTipoEtapa().getId(), contexto.getAreaAvaliacao().getId(), 
				ValidatorUtil.isNotEmpty(contexto.getModalidade()) ? contexto.getModalidade().getId() : null))
			erros.addErro("Já existe uma clientela agendada nesse período com a mesma etapa, área e modalidade informados.");
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
	}

	private void validarProgramas(ContextoAvaliacao contexto, List<Programa> programas) throws NegocioException {
		ListaMensagens erros = new ListaMensagens();
		
		if (!programas.isEmpty()){
			validarRemocaoProgramas(contexto, programas);
			
			validarInclusaoProgramas(contexto, programas);
			
		} else {
			erros.addErro("É necessário associar ao menos um programas a clientela.");
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
	}

	private void validarInclusaoProgramas(ContextoAvaliacao contexto,List<Programa> programas) throws NegocioException {
		ListaMensagens erros = new ListaMensagens();

		Map<Programa, EntidadeAvaliativaPrograma> entidades = entidadeDao.findByContextoAvaliacaoProgramas(contexto.getId(), SucupiraUtil.getIdsObjetos(programas));
		
		Map<Programa, AvaliacaoPrograma> avalPrograma = getDao(AvaliacaoProgramaDao.class).findByProgramasPeriodo(SucupiraUtil.getIdsObjetos(programas), 
				contexto.getPeriodoAvaliacao().getId());
		
		Map<AvaliacaoPrograma, SituacaoAvaliacaoPrograma> situacaoAtual = new HashMap<AvaliacaoPrograma, SituacaoAvaliacaoPrograma>();
		if (!avalPrograma.isEmpty())
			situacaoAtual = getDao(SituacaoAvaliacaoProgramaDao.class)
					.findAtualByAvaliacaoPrograma(new ArrayList<AvaliacaoPrograma>(avalPrograma.values()));

		
		ModalidadeSAE modalidade = contexto.getModalidadeSAE();
		if (modalidade == null) {
			List<ModalidadeSAE> modalidades = new ArrayList<>();
			try {
				modalidades = getDao(ConsultasSAEDao.class).findTipoComissaoByEventoModalidadeSAE(contexto.getIdEventoSAE(), 
						SucupiraUtil.getIdsObjetos(AgendaClientelaHelper.getTipoComissaoClientelaAPCNByTipoEtapa(contexto.getEtapaAvaliacao().getTipoEtapa()),"id"));
			} catch (DAOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			if (!modalidades.isEmpty())
				modalidade = modalidades.get(0);
			else
				throw new NegocioException("Não foi possível recuperar as informações referentes ao tipo de comissão da clientela.");
		}
		
		for (Programa programa : programas){
			
			if (!entidades.containsKey(programa)){
				
				if (contexto.getEtapaAvaliacao().getTipoEtapa().isAvaliacao()){
					
					if (avalPrograma.containsKey(programa) && !situacaoAtual.get(avalPrograma.get(programa)).getTipo().isEstornadaAvaliacaoArea())
						erros.addErro("O programa '"+programa.getDescricao()+"' já participa ou participou de uma clientela de avaliação.");
					
					
				} else if (contexto.getEtapaAvaliacao().getTipoEtapa().isReconsideracao()){
					
					if (!situacaoAtual.get(avalPrograma.get(programa)).getTipo().isHomologadaProReitoria() && !situacaoAtual.get(avalPrograma.get(programa)).getTipo().isEstornadaAvaliacaoAreaReconsideracao())
						erros.addErro("O programa '"+programa.getDescricao()+"' não apresenta a situação adequada para ser inserida em uma clientela de reconsideração.");
				
				} else if (contexto.getEtapaAvaliacao().getTipoEtapa().isHomologacaoCTC()) {
					
					if(contexto.getEtapaAvaliacao().getSubtipoEtapa().isAnalise()){
						if (!situacaoAtual.get(avalPrograma.get(programa)).getTipo().isAnalisadaAreaAvaliacao() && !situacaoAtual.get(avalPrograma.get(programa)).getTipo().isEstornadaHomologacaoCtc()){
							erros.addErro("O programa '"+programa.getDescricao()+"' não apresenta a situação adequada para ser inserida em uma clientela de homologação da avaliação.");
						}
					}else if(contexto.getEtapaAvaliacao().getSubtipoEtapa().isReconsideracao()){
						if (!situacaoAtual.get(avalPrograma.get(programa)).getTipo().isAnalisadoPelaAreaReconsideracao() && !situacaoAtual.get(avalPrograma.get(programa)).getTipo().isEstornadaHomologacaoCTCReconsideracao()){
							erros.addErro("O programa '"+programa.getDescricao()+"' não apresenta a situação adequada para ser inserida em uma clientela de homologação da reconsideração.");
						}
					}
				
				}
			}
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
	}

	private void validarRemocaoProgramas(ContextoAvaliacao contexto, List<Programa> programas) throws NegocioException {
		ListaMensagens erros = new ListaMensagens();
		
		List<EntidadeAvaliativaPrograma> entidades = entidadeDao.findByContextoAvaliacao(contexto.getId());
		
		if (!entidades.isEmpty()) {
			
			Map<Programa, AvaliacaoPrograma> avalPrograma = getDao(AvaliacaoProgramaDao.class).findByProgramasPeriodo(SucupiraUtil.getIdsObjetos(entidades,"programa.id"), 
					contexto.getPeriodoAvaliacao().getId());
			
			Map<AvaliacaoPrograma, SituacaoAvaliacaoPrograma> situacaoAtual = getDao(SituacaoAvaliacaoProgramaDao.class)
					.findAtualByAvaliacaoPrograma(new ArrayList<AvaliacaoPrograma>(avalPrograma.values()));
			
			for (EntidadeAvaliativaPrograma entidade : entidades){
				boolean existe = false;
				for (Programa programa : programas){
					if (programa.equals(entidade.getPrograma())){
						existe = true;
						break;
					}
				}
				
				if (!existe){
					AvaliacaoPrograma ap = avalPrograma.get(entidade.getPrograma());
					
					if (contexto.getEtapaAvaliacao().getTipoEtapa().isAvaliacao() 
							&& !situacaoAtual.get(ap).getTipo().isPendenteAnaliseMerito()){
						
						erros.addErro("O programa '"+entidade.getPrograma().getDescricao()
								+"' não pode ser removida, pois apresenta uma situação diferente de '"+TipoSituacaoAvaliacaoPrograma.PENDENTE_ANALISE_MERITO_DESC+"'.");
					
					} else if (contexto.getEtapaAvaliacao().getTipoEtapa().isReconsideracao() 
							&& !situacaoAtual.get(ap).getTipo().isPendenteAnaliseMeritoReconsideracao()){
						
						erros.addErro("O programa '"+entidade.getPrograma().getDescricao()
								+"' não pode ser removida, pois apresenta uma situação diferente de '"+TipoSituacaoAvaliacaoPrograma.PENDENTE_ANALISE_MERITO_RECONSIDERACAO_DESC+"'.");
					
					} else if (contexto.getEtapaAvaliacao().getTipoEtapa().isHomologacaoCTC()){ 
						if(contexto.getEtapaAvaliacao().getSubtipoEtapa().isAnalise()){
							if(!situacaoAtual.get(ap).getTipo().isPendenteHomologacaoCTC()){
								erros.addErro("O programa '"+entidade.getPrograma().getDescricao()
										+"' não pode ser removida, pois apresenta uma situação diferente de '"+TipoSituacaoAvaliacaoPrograma.PENDENTE_HOMOLOGACAO_CTC_DESC+"'.");
							}
						}else if(contexto.getEtapaAvaliacao().getSubtipoEtapa().isReconsideracao()){
							if(!situacaoAtual.get(ap).getTipo().isPendenteHomologacaoCTCReconsideracao()){
								erros.addErro("O programa '"+entidade.getPrograma().getDescricao()
										+"' não pode ser removida, pois apresenta uma situação diferente de '"+TipoSituacaoAvaliacaoPrograma.PENDENTE_HOMOLOGACAO_CTC_RECONSIDERACAO_DESC+"'.");
							}
						}
					} 
				}
			}
		
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
	}
	
	private void validarComissao(ContextoAvaliacao contexto, List<RelacionamentoPessoa> comissao) throws NegocioException {
		ListaMensagens erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(contexto.getModalidadeSAE().getId(), "Tipo da Comissão", erros);
		ValidatorUtil.validateRequired(contexto.getIdEventoSAE(), "Evento Associado", erros);
		
		if (comissao.isEmpty()){
			erros.addErro("Não existem Consultores relacionadas aos dados informados.");
		}else{
			boolean existe = false;
			for(RelacionamentoPessoa rel : comissao){
				if(rel.isSelecionado()){
					existe=true;
					break;
				}	
			}
			
			if(!existe)
				erros.addErro("É necessário selecionar pelo menos um consultor.");
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
	}
	
}
