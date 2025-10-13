package br.gov.capes.sucupira.avaliacao.negocio;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Future;

import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.seguranca.helper.AutorizacaoHelper;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.avaliacao.analise_ficha.negocio.ProcessadorSolicitacaoAnaliseFicha;
import br.gov.capes.sucupira.avaliacao.dao.AvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.ContextoRelacionamentoDao;
import br.gov.capes.sucupira.avaliacao.dao.DiligenciaDao;
import br.gov.capes.sucupira.avaliacao.dao.DocumentoAvaliacaoAreaDao;
import br.gov.capes.sucupira.avaliacao.dao.EntidadeAvaliativaMinterDinterDao;
import br.gov.capes.sucupira.avaliacao.dao.EntidadeAvaliativaProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.EntidadeAvaliativaPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPreenchidaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.AvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.ContextoRelacionamento;
import br.gov.capes.sucupira.avaliacao.dominio.Diligencia;
import br.gov.capes.sucupira.avaliacao.dominio.DocumentoAvaliacaoArea;
import br.gov.capes.sucupira.avaliacao.dominio.EntidadeAvaliativa;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreencMetadado;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.FichaPreencItemQuesito;
import br.gov.capes.sucupira.avaliacao.dominio.FichaPreenchidaQualidade;
import br.gov.capes.sucupira.avaliacao.dominio.FichaPreenchidaQuesito;
import br.gov.capes.sucupira.avaliacao.dominio.ItemGrupoConceito;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametroAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametrosGeraisAvaliacao;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorPropostaMinterDinter;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorPropostaPrograma;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
public class ProcessadorPreenchimentoFichaReconsideracao extends ProcessadorSucupira {

	private static final Logger log = LoggerFactory.getLogger(ProcessadorPreenchimentoFicha.class);
	
	@EJB
	private ProcessadorPreenchimentoFicha processadorFicha;
	
	/** Responsável pelas validações de regra de negócio de clientela */
	@EJB
	private ProcessadorContextoAvaliacao processadorClientela;
	
	/** Responsável pelas validações de regra de negócio de clientela Minter/Dinter */
	@EJB
	private ProcessadorClientelaMinterDinter processadorClientelaMinterDinter;
	
	/** Responsável pelas validações de regra de negócio referente a proposta de programa */
	@EJB
	private ProcessadorPropostaPrograma processadorProposta;
	
	/** Responsável pelas validações de regra de negócio referente a proposta de Minter/Dinter */
	@EJB
	private ProcessadorPropostaMinterDinter processadorMinterDinter;
	
	/** Responsável pelas validações de regra de negócio referente a avaliação de programa */
	@EJB
	private ProcessadorSituacaoAvaliacaoPrograma processadorAvaliacaoPrograma;
	
	/** Responsável pelas validações de regra de negócio referente da clientela de avaliação de programa */
	@EJB
	private ProcessadorClientelaAvaliacaoPrograma processadorClientelaAvaliacaoPrograma;
	
	@EJB
	private ProcessadorSolicitacaoAnaliseFicha processadorSolicitacaoAnaliseFicha;
	
	@Inject
	private EnvioArquivoService envioArquivoService;
	
	@Inject
	private AutorizacaoHelper authHelper;
	
	/**
	 * Método responsável por salvar um conceito de comissão
	 * 
	 * @param q
	 * @throws DAOException
	 */
	public void salvarConceitoReconsideracao(FichaPreenchidaQuesito q) throws DAOException{
		if(ValidatorUtil.isNotEmpty(q.getConceitoReconsideracao())){
			getGenericDao().detach(q.getConceitoReconsideracao());
			getGenericDao().updateField(FichaPreenchidaQuesito.class, q.getId(), "conceitoReconsideracao.id", q.getConceitoReconsideracao().getId());
			q.setConceitoReconsideracao(getGenericDao().findByPrimaryKey(ItemGrupoConceito.class, q.getConceitoReconsideracao().getId()));
			getGenericDao().detach(q.getConceitoReconsideracao());
			getGenericDao().clearSession();
		}
	}
	
	/**
	 * Método responsável por salvar um conceito de comissão
	 * 
	 * @param q
	 * @throws DAOException
	 */
	public void salvarConceitoReconsideracaoSetNull(FichaPreenchidaQuesito q) throws DAOException{
		getGenericDao().detach(q.getConceitoReconsideracao());
		getGenericDao().updateField(FichaPreenchidaQuesito.class, q.getId(), "conceitoReconsideracao", null);
		q.setConceitoReconsideracao(null);
		getGenericDao().detach(q.getConceitoReconsideracao());
		getGenericDao().clearSession();			
	}
	/**
	 * Responsável por finalizar o preenchimento de uma ficha de avaliação e liberá-la para 
	 * que outro consultor possa preencher
	 * 
	 * @param abstractFicha
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void liberarPreenchimentoFicha(AbstractFichaAvaliacao abstractFicha, boolean exibeMsgValidacao) throws NegocioException, DAOException{
		if(isPreenchimentoConsistente(abstractFicha,exibeMsgValidacao))
			atualizarSituacaoPreenchimento(abstractFicha, TipoSituacaoFichaPreenchida.DISPONIVEL_CONSISTENTE);
		else
			atualizarSituacaoPreenchimento(abstractFicha, TipoSituacaoFichaPreenchida.DISPONIVEL_INCONSISTENTE);
		
	}
	
	private void solicitaAnalise(AbstractFichaAvaliacao abstractFicha, long tipoSituacao) {
		try {			
			if (processadorSolicitacaoAnaliseFicha.isPermiteAnaliseAutomatica(tipoSituacao)) {
				AbstractFichaAvaliacao fichaAnalise = null;
				if (abstractFicha.isAvaliacaoPrograma()) {
					fichaAnalise = new FichaAvaliacaoPrograma();
				} else if (abstractFicha.isAvaliacaoCursosNovos()) {
					fichaAnalise = new FichaAvaliacaoProposta();
				} else if (abstractFicha.isAvaliacaoMinterDinter()) {
					fichaAnalise = new FichaAvaliacaoMinterDinter();
				}
				
				if (fichaAnalise != null) {				
					fichaAnalise.setId(abstractFicha.getId());
					fichaAnalise.setPreenchimentoFicha(new FichaAvaliacaoPreenchida());
					fichaAnalise.getPreenchimentoFicha().setId(abstractFicha.getPreenchimentoFicha().getId());
					
					String accessToken = authHelper.getAccessToken(getInfoUsuario().getUsuarioMBean().getCurrentSession());
					Future<Boolean> executado = processadorSolicitacaoAnaliseFicha.solicitarAnaliseFichaComIaAutomatica(fichaAnalise, null, getUsuarioLogado(), accessToken);
					executado.isDone();
				}
			}
		} catch (Exception e) {
			log.error("Erro ao solicitar analise da ficha", e.getCause());
		}
	}
	
	/**
	 * Responsável por indicar se o preenchimento da ficha de avaliação é consistente ou 
	 * inconsistente
	 * 
	 * @param abstractFicha
	 * @return
	 * @throws NegocioException
	 */
	private boolean isPreenchimentoConsistente(AbstractFichaAvaliacao abstractFicha, boolean exibeMsgValidacao) throws NegocioException{
		ListaMensagens lista = new ListaMensagens();
		
		if (abstractFicha.isAvaliacaoPrograma()){
			ValidatorUtil.validateRequired(abstractFicha.getPreenchimentoFicha().getReconsideracao().getNotaMestrado(), "Nota", lista);
			ValidatorUtil.validateRequired(abstractFicha.getPreenchimentoFicha().getReconsideracao().getConceitoQualidade(), "Conceito da Comissão na Qualidade dos Dados", lista);
			ValidatorUtil.validateRequired(abstractFicha.getPreenchimentoFicha().getReconsideracao().getQualidadeDados(), "Apreciação da Qualidade dos Dados", lista);
			
			if(!abstractFicha.isPossuiDoutorado() && abstractFicha.getPreenchimentoFicha().getReconsideracao().getNotaMestrado() > 5)
				lista.addErro("Para Programas que não possuem Doutorado a nota máxima permitida é 5.");
			
			if (abstractFicha.getPreenchimentoFicha().getReconsideracao().isProgramaElegivel() 
					&& abstractFicha.getPreenchimentoFicha().getReconsideracao().getNotaMestrado() <= 5)
				lista.addErro("A nota atribuida na avaliação deve ser 6 ou 7.");
			
			if (((FichaAvaliacaoPrograma) abstractFicha).isDesmembramentoCursoReconsideracao()){
				
				Map<Long,Long> mapaGrauCurso = ((FichaAvaliacaoPrograma) abstractFicha).getPrograma().mapCursosGrauId();
				
				if(abstractFicha.getPrograma().getModalidade().isAcademica() && 
						!mapaGrauCurso.containsKey(GrauAcademico.MESTRADO_ACADEMICO) && !mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO)) {
					
					lista.addErro("Apenas programas que possuem curso de mestrado e doutorado podem sofrer descredenciamento de curso.");
				} else if(abstractFicha.getPrograma().getModalidade().isProfissional() &&
						!mapaGrauCurso.containsKey(GrauAcademico.MESTRADO_PROFISSIONAL) && !mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO_PROFISSIONAL)) {
					
					lista.addErro("Apenas programas que possuem curso de mestrado e doutorado podem sofrer descredenciamento de curso.");
				}
				
				if (abstractFicha.getPreenchimentoFicha().getReconsideracao().getNotaMestrado() != 3)
					lista.addErro("Não é possível registrar descredenciamento de curso para nota diferente de 3.");
			}
			
			for(FichaPreenchidaQualidade q : abstractFicha.getPreenchimentoFicha().getPreenchimentoQualidade()){
				if (!q.getQuesitoFicha().isExcelencia())
					ValidatorUtil.validateRequired(q.getConceitoReconsideracao(), "Conceito da Comissão na Qualidade dos Dados - "+q.getQuesitoFicha().getNome(), lista);
			}
		}
		
		ValidatorUtil.validateRequired(abstractFicha.getPreenchimentoFicha().getReconsideracao().getJustificativa(), "Justificativa Reconsideração", lista);
		
		for(FichaPreenchidaQuesito q : abstractFicha.getPreenchimentoFicha().getPreenchimentoQuesitos()){
			if (!q.getQuesitoFicha().isExcelencia()){
				ValidatorUtil.validateRequired(q.getApreciacaoReconsideracao(), "Apreciação Reconsideração", lista);
				ValidatorUtil.validateRequired(q.getConceitoReconsideracao(), "Conceito da Comissão", lista);
				
				for(FichaPreencItemQuesito i : q.getPreenchimentoItens())
					ValidatorUtil.validateRequired(i.getAvaliacaoReconsideracao(), "Avaliação Reconsideração", lista);
			}
		}
		
		if (abstractFicha.getPreenchimentoFicha().getReconsideracao().isProgramaElegivel()){
			
			if(ValidatorUtil.isNotEmpty(abstractFicha.getPreenchimentoFicha().getPreenchimentoQuesitosExcelencia())){

				for(FichaPreenchidaQuesito q : abstractFicha.getPreenchimentoFicha().getPreenchimentoQuesitosExcelencia()){
					ValidatorUtil.validateRequired(q.getApreciacaoReconsideracao(), "Apreciação do Quesito de Excelência - "+q.getQuesito().getQuesito().getNome(), lista);
					ValidatorUtil.validateRequired(q.getConceitoReconsideracao(), "Conceito da Comissão do Quesito de Excelência - "+q.getQuesito().getQuesito().getNome(), lista);
					
					for(FichaPreencItemQuesito i : q.getPreenchimentoItens())
						ValidatorUtil.validateRequired(i.getAvaliacaoReconsideracao(), "Avaliação do Item do Quesito de Excelência - "+i.getItemQuesito().getItemQuesito().getNome(), lista);
				}
			} else {
				lista.addErro("Não foi realizado o preenchimento dos quesitos de excelência da ficha de reconsideração.");
			}
		}
		
		if(!lista.isEmpty() && exibeMsgValidacao)
			throw new NegocioException(lista);
		
		return lista.isEmpty();
	}
	
	public synchronized void verificaPermissaoPreenchimento(AbstractFichaAvaliacao abstractFicha, boolean acessoCoordArea, boolean isCTC) throws DAOException, NegocioException {
		EntidadeAvaliativa entidade = null;
		
		if (isCTC)
			entidade = recuperaEntidadeValidaCTC(abstractFicha);
		else
			entidade = recuperaEntidadeValida(abstractFicha);
		
		SituacaoFichaPreenchida situacaoAtual = getDao(FichaAvaliacaoPreenchidaDao.class).findSituacaoAtual(abstractFicha.getPreenchimentoFicha().getId());
		
		if(ValidatorUtil.isNotEmpty(situacaoAtual)) {
			
			ContextoRelacionamento consultor = getDao(ContextoRelacionamentoDao.class)
					.findByPessoaContextoAvaliacao(getUsuarioLogado().getId(),entidade.getContextoAvaliacao().getId());
			
			if (ValidatorUtil.isEmpty(consultor))
				throw new NegocioException("O usuário logado não é membro da comissão de reconsideração do programa.");
			
			if(isCTC) {
				FichaAvaliacaoPreenchida ficha = getGenericDao().findByPrimaryKey(FichaAvaliacaoPreenchida.class, abstractFicha.getPreenchimentoFicha().getId());
				
				if(ficha.isInUsoFichaCtc() && !ficha.getDsUsuarioUltimaAlteracao().equals(getUsuarioLogado().getLogin())) {
					PessoaFisica pessoa = getDao(PessoaDao.class).findPessoaByIdentificadorRegistrado(ficha.getDsUsuarioUltimaAlteracao(), TipoIdentificadorRegistrado.CPF);
					throw new NegocioException("Não é possível editar. A ficha está em uso pelo conselheiro(a) " + pessoa.getNmPessoa() + ".");
				}
			}
				
			
			if (situacaoAtual.getTipo().isSolicitadaReconsideracao() || situacaoAtual.getTipo().isDisponivel()) {
				atualizarSituacaoPreenchimento(abstractFicha, TipoSituacaoFichaPreenchida.EM_USO);
			} else {
				
				if(situacaoAtual.getTipo().isEmUso() && !situacaoAtual.getConsultor().equals(consultor.getRelacionamento()) 
						&& (ValidatorUtil.isEmpty(situacaoAtual.getIp()) || !situacaoAtual.getIp().endsWith("LUPA)"))) {
					
					situacaoAtual.setConsultor(getGenericDao().findByPrimaryKey(situacaoAtual.getConsultor()));
					
					throw new NegocioException("Não é possível selecionar esta ficha pois o consultor(a) " + 
							situacaoAtual.getConsultor().getPessoa().getNmPessoa() + " está utilizando-a.");
				} else if(ValidatorUtil.isNotEmpty(situacaoAtual.getIp()) && situacaoAtual.getIp().endsWith("LUPA)")
						&& situacaoAtual.getTipo().isEmUso()) {
					abstractFicha.getPreenchimentoFicha().setHistorico(getDao(FichaAvaliacaoPreenchidaDao.class).findHistorico(abstractFicha.getPreenchimentoFicha().getId()));
					boolean isMesmoConsultor = false;
					
					Iterator<SituacaoFichaPreenchida> it = abstractFicha.getPreenchimentoFicha().getHistorico().iterator();
					while(it.hasNext()) {
						SituacaoFichaPreenchida situacao = it.next(); 
						if(ValidatorUtil.isNotEmpty(situacao.getIp()) && !situacao.getIp().endsWith("LUPA)") || (ValidatorUtil.isEmpty(situacao.getIp()))) {
							if(!situacao.getConsultor().equals(consultor)) {
								isMesmoConsultor = false;
							}
							isMesmoConsultor = true;
							break;
						}
					}
					
					if(!isMesmoConsultor) {
						situacaoAtual.setConsultor(getGenericDao().findByPrimaryKey(situacaoAtual.getConsultor()));
						throw new NegocioException("Não é possível selecionar esta ficha pois o consultor(a) " + 
								situacaoAtual.getConsultor().getPessoa().getNmPessoa() + " está utilizando-a.");
					}
						
				}else if (situacaoAtual.getTipo().isChanceladaAvaliacao() && !isCTC) {
					throw new NegocioException("O preenchimento da ficha já foi chancelado pelo coordenador(a) de área.");
				} else {
					genericDao.clearSession();
					update(situacaoAtual);
					abstractFicha.getPreenchimentoFicha().setSituacao(situacaoAtual);
					return;
				}
			}
			
		} else {
			throw new NegocioException("Não foi possível recuperar a situação atual da ficha de avaliação.");
		}
		
	}

	public boolean isPreenchimentoEmUsoUsuarioLogado(AbstractFichaAvaliacao abstractFicha) throws NegocioException{
		SituacaoFichaPreenchida situacaoAtual = getDao(FichaAvaliacaoPreenchidaDao.class).findSituacaoAtual(abstractFicha.getPreenchimentoFicha().getId());
		EntidadeAvaliativa entidade = recuperaEntidadeValida(abstractFicha);
		ContextoRelacionamento consultor = getDao(ContextoRelacionamentoDao.class)
				.findByPessoaContextoAvaliacao(getUsuarioLogado().getId(),entidade.getContextoAvaliacao().getId());
		
		if (ValidatorUtil.isNotEmpty(consultor)){
		
			if (situacaoAtual.getTipo().isEmUso() && situacaoAtual.getConsultor().equals(consultor.getRelacionamento()))
				return true;
		}
		
		return false;
	}
	
	private EntidadeAvaliativa recuperaEntidadeValida(AbstractFichaAvaliacao abstractFicha) throws NegocioException {
		EntidadeAvaliativa entidade = null;
		if (abstractFicha.isAvaliacaoCursosNovos())
			entidade = getDao(EntidadeAvaliativaPropostaDao.class)
					.findUltimaReconsideracao(((FichaAvaliacaoProposta) abstractFicha).getProposta().getId(), true);
		else if (abstractFicha.isAvaliacaoMinterDinter())
			entidade = getDao(EntidadeAvaliativaMinterDinterDao.class)
				.findUltimaReconsideracao(((FichaAvaliacaoMinterDinter) abstractFicha).getProposta().getId(), true);
		else if (abstractFicha.isAvaliacaoPrograma()){
			FichaAvaliacao ficha = getGenericDao().findByPrimaryKey(abstractFicha.getFicha());
			entidade = getDao(EntidadeAvaliativaProgramaDao.class)
				.findUltimaReconsideracao(((FichaAvaliacaoPrograma) abstractFicha).getPrograma().getId(), 
						ficha.getEtapa().getPeriodoAvaliacao().getId(), true);
		}
		
		if (ValidatorUtil.isNotEmpty(entidade)){
			if (entidade.getContextoAvaliacao().getDataFinal().before(new Date()))
				throw new NegocioException("O prazo para reconsideração expirou.");
		} else 
			throw new NegocioException("A avaliação não se encontra disponível para reconsideração da comissão.");
		return entidade;
	}
	
	private EntidadeAvaliativa recuperaEntidadeValidaCTC(AbstractFichaAvaliacao abstractFicha) throws NegocioException {
		EntidadeAvaliativa entidade = null;
		if (abstractFicha.isAvaliacaoCursosNovos())
			entidade = getDao(EntidadeAvaliativaPropostaDao.class)
					.findUltimaCTCReconsideracao(((FichaAvaliacaoProposta) abstractFicha).getProposta().getId(), true);
		else if (abstractFicha.isAvaliacaoPrograma()){
			FichaAvaliacao ficha = getGenericDao().findByPrimaryKey(abstractFicha.getFicha());
			entidade = getDao(EntidadeAvaliativaProgramaDao.class)
				.findUltimaCTCReconsideracao(((FichaAvaliacaoPrograma) abstractFicha).getPrograma().getId(), 
						ficha.getEtapa().getPeriodoAvaliacao().getId(), true);
		} else if(abstractFicha.isAvaliacaoMinterDinter())
			entidade = getDao(EntidadeAvaliativaMinterDinterDao.class)
				.findUltimaHomologacaoReconsideracao(((FichaAvaliacaoMinterDinter) abstractFicha).getProposta().getId(), true);
		
		if (ValidatorUtil.isNotEmpty(entidade)){
			if (entidade.getContextoAvaliacao().getDataFinal().before(new Date()))
				throw new NegocioException("O prazo para reconsideração expirou.");
		} else 
			throw new NegocioException("A avaliação não se encontra disponível para reconsideração da comissão.");
		return entidade;
	}
	
	/**
	 * Responsável por atualizar a situação do preenchimento da ficha de avaliação
	 * 
	 * @param preenchimento
	 * @param tipoSituacao
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void atualizarSituacaoPreenchimento(AbstractFichaAvaliacao abstractFicha, long tipoSituacao) throws DAOException, NegocioException{
		SituacaoFichaPreenchida situacao = new SituacaoFichaPreenchida();
		situacao.setPreenchimentoFicha(abstractFicha.getPreenchimentoFicha());
		situacao.setTipo(getGenericDao().findByPrimaryKey(TipoSituacaoFichaPreenchida.class, tipoSituacao));
		situacao.setDataSituacao(new Date());
		situacao.setIp(getUsuarioLogado().getRegistroEntrada().getIp());
		
		long idPessoa = (getUsuarioLogado() == null ? getUsuarioPublico().getId() : getUsuarioLogado().getId());
		RelacionamentoPessoa relConsultor = getDao(ContextoRelacionamentoDao.class).findConsultorReconsideracao(idPessoa);
		
		if(relConsultor == null) {
			relConsultor = getDao(RelacionamentoPessoaDao.class).findRelacionamentoByPessoaTipoSubPapel(idPessoa, TipoPapelPessoa.CONSULTOR, TipoRelacionamentoPessoa.CONSULTORIA);
			if (ValidatorUtil.isEmpty(relConsultor))
				relConsultor = getDao(FichaAvaliacaoPreenchidaDao.class).findSituacaoAtual(abstractFicha.getPreenchimentoFicha().getId()).getConsultor();
		}
		
		situacao.setConsultor(relConsultor);
		
		getGenericDao().detach(situacao.getPreenchimentoFicha());
		
		getGenericDao().clearSession();
		
		save(situacao);
		abstractFicha.getPreenchimentoFicha().setSituacao(situacao);
		getGenericDao().updateField(FichaAvaliacaoPreenchida.class, abstractFicha.getPreenchimentoFicha().getId(), "situacao.id", situacao.getId());
		
		solicitaAnalise(abstractFicha, tipoSituacao);
	}
	
	public Long getSituacaoAnteriorAtualFicha(Long idFichaPreenchida) {
		return getDao(FichaAvaliacaoPreenchidaDao.class).getSituacaoAnteriorAtualFicha(idFichaPreenchida);
	}
	
	public void validaDataHomologacao(AbstractFichaAvaliacao abstractFicha) throws NegocioException {

		if (abstractFicha instanceof FichaAvaliacaoProposta) {
			Date dataHomologacao = ((FichaAvaliacaoProposta) abstractFicha).getDataHomologacaoReconsideracao();

			if (CalendarUtil.isPosteriorDataAtual(dataHomologacao)
					|| CalendarUtil.isAnteriorDataAtual(dataHomologacao)) {
				throw new NegocioException("Data de homologação diferente da data atual.");
			}
		}
	}

	public void salvar(AbstractFichaAvaliacao obj) throws DAOException, NegocioException {
		getGenericDao().clearSession();
		
		setTransientesNull(obj);
		
		salvaNotaFinal(obj);
		
		FichaAvaliacaoPreenchida preenchimento = obj.getPreenchimentoFicha();
		
		salvaQuesitoItens(preenchimento);
		
		salvaQuesitoExcelencia(preenchimento);
		
		salvaQualidadeDados(preenchimento);
		
		salvaComplemento(preenchimento);
		
		validaDataHomologacao(obj);
		
		if(preenchimento.getSituacao().getTipo().isDisponivel())
			processadorFicha.atualizarSituacaoPreenchimento(obj, TipoSituacaoFichaPreenchida.EM_USO);
		else{
			preenchimento.getSituacao().setDhUltimaAlteracao(new Date());
			update(preenchimento.getSituacao());
		}
		
	}

	public void setarSelecioneQuesitos(FichaAvaliacaoPreenchida preenchimento) {
		//Rotina implementada para atender o selecione no formQuesitos.
		//Cuidado, muito cuidado ao mexer.
		for(FichaPreenchidaQuesito q : preenchimento.getPreenchimentoQuesitos()){
			if (q.getConceitoReconsideracao()==null) {
				ItemGrupoConceito item = new ItemGrupoConceito(0);
				q.setConceitoReconsideracao(item);
			}
			for(FichaPreencItemQuesito i : q.getPreenchimentoItens()){
				if (i.getAvaliacaoReconsideracao()==null) {
					ItemGrupoConceito item = new ItemGrupoConceito(0);
					i.setAvaliacaoReconsideracao(item);
				}
			}
		}
	}
	private void salvaComplemento(FichaAvaliacaoPreenchida preenchimento) throws DAOException {
		if(ValidatorUtil.isNotEmpty(preenchimento.getConteudoMetadados())){
			for(FichaAvaliacaoPreencMetadado f : preenchimento.getConteudoMetadados()){
				if (f.getDetalhe().isInHabilitaConteudo()) {
					if (ValidatorUtil.isEmpty(f.getDetalhe().getDescricao())) {
						f.setConteudo(f.getDetalhe().isInRespostaSim() ? "Sim" : "Não");
					} else {
						if (!f.getDetalhe().isInRespostaSim()) {
							f.setConteudo(null);
						}
					}
				}
				
				f.setPreenchimentoFicha(preenchimento);
				update(f);
			}
		}
	}

	private void salvaQualidadeDados(FichaAvaliacaoPreenchida preenchimento) throws DAOException {
		if(isNotEmpty(preenchimento.getPreenchimentoQualidade())){
			for(FichaPreenchidaQualidade fpq : preenchimento.getPreenchimentoQualidade()){
				update(fpq);
			}
		}
	}

	private void salvaQuesitoExcelencia(FichaAvaliacaoPreenchida preenchimento) throws DAOException {
		if (preenchimento.getReconsideracao().isProgramaElegivel()){
			
			if(ValidatorUtil.isNotEmpty(preenchimento.getPreenchimentoQuesitosExcelencia())){
				for(FichaPreenchidaQuesito qe : preenchimento.getPreenchimentoQuesitosExcelencia()){
					qe.setPreenchimentoFicha(preenchimento);
					qe.setFichaAvaliacao(preenchimento.getFichaAvaliacao());
					qe.setFichaAreaAvaliacao(preenchimento.getFichaAreaAvaliacao());
					
					if(ValidatorUtil.isEmpty(qe.getConceitoComissao()))
						qe.setConceitoComissao(null);
					
					if(ValidatorUtil.isEmpty(qe.getConceitoReconsideracao()))
						qe.setConceitoReconsideracao(null);
					
					saveOrUpdate(qe);
					
					for(FichaPreencItemQuesito i : qe.getPreenchimentoItens()){
						i.setPreenchimentoQuesito(qe);
						i.setFichaAreaAvaliacao(qe.getFichaAreaAvaliacao());
						i.setQuesitoFicha(qe.getQuesitoFicha());
						saveOrUpdate(i);
					}
					
				}
			}
		} else {
			
			if (!preenchimento.isProgramaElegivel()){
				if(ValidatorUtil.isNotEmpty(preenchimento.getPreenchimentoQuesitosExcelencia())){
					for(FichaPreenchidaQuesito qe : preenchimento.getPreenchimentoQuesitosExcelencia()){
						for(FichaPreencItemQuesito i : qe.getPreenchimentoItens())
							remove(i);
						remove(qe);
					}
				}
			}
			
		}
	}

	private void salvaQuesitoItens(FichaAvaliacaoPreenchida preenchimento) throws DAOException {
		for(FichaPreenchidaQuesito q : preenchimento.getPreenchimentoQuesitos()){
			q.setPreenchimentoFicha(preenchimento);
			q.setFichaAvaliacao(preenchimento.getFichaAvaliacao());
			q.setFichaAreaAvaliacao(preenchimento.getFichaAreaAvaliacao());
			
			if (q.getConceitoReconsideracao()!=null && q.getConceitoReconsideracao().getId()==0) {
				q.setConceitoReconsideracao(null);
			}
			
			update(q);
			
			for(FichaPreencItemQuesito i : q.getPreenchimentoItens()){
				i.setPreenchimentoQuesito(q);
				i.setFichaAreaAvaliacao(q.getFichaAreaAvaliacao());
				i.setQuesitoFicha(q.getQuesitoFicha());
				
				if(i.getAvaliacaoReconsideracao()!=null && i.getAvaliacaoReconsideracao().getId()==0) {
					i.setAvaliacaoReconsideracao(null);
				}
				
				update(i);
				
			}
			
		}
	}

	private void salvaNotaFinal(AbstractFichaAvaliacao ficha) throws DAOException {
		update(ficha.getPreenchimentoFicha().getReconsideracao());
		
		if (ficha.isAvaliacaoPrograma()){
			
			Map<Long,Long> mapaGrauCurso = ((FichaAvaliacaoPrograma) ficha).getPrograma().mapCursosGrauId();
			if(ficha.getPrograma().getModalidade().isAcademica() && (ficha.getPreenchimentoFicha().getReconsideracao().getNotaMestrado() != 3
					|| !mapaGrauCurso.containsKey(GrauAcademico.MESTRADO_ACADEMICO) || !mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO))) {
				
				getGenericDao().updateField(FichaAvaliacaoPrograma.class, ficha.getId(), "desmembramentoCursoReconsideracao", false);
			} else if(ficha.getPrograma().getModalidade().isProfissional() && (ficha.getPreenchimentoFicha().getReconsideracao().getNotaMestrado() != 3
					|| !mapaGrauCurso.containsKey(GrauAcademico.MESTRADO_PROFISSIONAL) || !mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO_PROFISSIONAL))) {
				
				getGenericDao().updateField(FichaAvaliacaoPrograma.class, ficha.getId(), "desmembramentoCursoReconsideracao", false);
			} else if ((mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO_PROFISSIONAL) || 
				    mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO)) && 
				   (ficha.getPreenchimentoFicha().getReconsideracao().getNotaMestrado() == 3)){
				getGenericDao().updateField(FichaAvaliacaoPrograma.class, ficha.getId(), "desmembramentoCursoReconsideracao", true);
				getGenericDao().updateField(FichaAvaliacaoPrograma.class, ficha.getId(), "desmembramentoCursoReconsideracaoCtc", true);
			}else if ((mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO_PROFISSIONAL) || 
				    mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO)) && 
				   (ficha.getPreenchimentoFicha().getReconsideracao().getNotaMestrado() != 3)){
				getGenericDao().updateField(FichaAvaliacaoPrograma.class, ficha.getId(), "desmembramentoCursoReconsideracao", false);
				getGenericDao().updateField(FichaAvaliacaoPrograma.class, ficha.getId(), "desmembramentoCursoReconsideracaoCtc", false);
			} else {
				getGenericDao().updateField(FichaAvaliacaoPrograma.class, ficha.getId(), "desmembramentoCursoReconsideracao", 
						((FichaAvaliacaoPrograma) ficha).isDesmembramentoCursoReconsideracao());
			}
		}
	}
	
	public void salvaAbaQuesito(FichaAvaliacaoPreenchida preenchimento) throws DAOException{
		setTransienteNullQuesito(preenchimento);
		salvaQuesitoItens(preenchimento);
	}
	
	public void salvaAbaQuesitoExcelencia(FichaAvaliacaoPreenchida preenchimento) throws DAOException{
		setTransienteNullQuesitoExcelencia(preenchimento);
		salvaQuesitoExcelencia(preenchimento);
	}
	
	public void salvaAbaNotaFinal(AbstractFichaAvaliacao ficha) throws DAOException{
		setTransienteNullNotaFinal(ficha.getPreenchimentoFicha());
		salvaNotaFinal(ficha);
	}
	
	public void salvaAbaQualidadeDados(FichaAvaliacaoPreenchida preenchimento) throws DAOException{
		setTransienteNullQualidadeDados(preenchimento);
		setTransienteNullNotaFinal(preenchimento);
		
		update(preenchimento.getReconsideracao());
		salvaQualidadeDados(preenchimento);
	}
	
	public void salvaAbaComplemento(FichaAvaliacaoPreenchida preenchimento) throws DAOException{
		salvaComplemento(preenchimento);
	}
	
	public void salvarCTC(AbstractFichaAvaliacao abstractFicha) throws NegocioException, DAOException{
		verificaPermissaoPreenchimento(abstractFicha, false,true);
		
		if (abstractFicha.isAvaliacaoPrograma()){
			
			Map<Long,Long> mapaGrauCurso = ((FichaAvaliacaoPrograma) abstractFicha).getPrograma().mapCursosGrauId();
			if(abstractFicha.getPrograma().getModalidade().isAcademica() && (abstractFicha.getPreenchimentoFicha().getReconsideracao().getNotaMestradoCtc() != 3 
					|| !(mapaGrauCurso.containsKey(GrauAcademico.MESTRADO_ACADEMICO) || mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO)))){
				
				((FichaAvaliacaoPrograma) abstractFicha).setDesmembramentoCursoReconsideracaoCtc(false);
			} else if(abstractFicha.getPrograma().getModalidade().isProfissional() && (abstractFicha.getPreenchimentoFicha().getReconsideracao().getNotaMestradoCtc() != 3 
					|| !(mapaGrauCurso.containsKey(GrauAcademico.MESTRADO_PROFISSIONAL) || mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO_PROFISSIONAL)))){
				
				((FichaAvaliacaoPrograma) abstractFicha).setDesmembramentoCursoReconsideracaoCtc(false);
			}
		}
		
		
		saveOrUpdate(abstractFicha);
		setTransientesNull(abstractFicha);
		getGenericDao().clearSession();
		saveOrUpdate(abstractFicha.getPreenchimentoFicha().getReconsideracao());
		
		abstractFicha.getPreenchimentoFicha().getSituacao().setDhUltimaAlteracao(new Date());
		getGenericDao().clearSession();
		update(abstractFicha.getPreenchimentoFicha().getSituacao());
		getGenericDao().clearSession();
		update(abstractFicha.getPreenchimentoFicha());
	}
	

	public void homologarCTC(AbstractFichaAvaliacao abstractFicha) throws DAOException, NegocioException {
		
		if (abstractFicha.isAvaliacaoPrograma()){
			
			if (!abstractFicha.isPossuiDoutorado() && abstractFicha.getPreenchimentoFicha().getReconsideracao().getNotaMestradoCtc() > 5)
				throw new NegocioException("Para Programas que não possuem Doutorado a nota máxima permitida é 5.");
			
			Map<Long,Long> mapaGrauCurso = ((FichaAvaliacaoPrograma) abstractFicha).getPrograma().mapCursosGrauId();
			if(abstractFicha.getPrograma().getModalidade().isAcademica() && (abstractFicha.getPreenchimentoFicha().getReconsideracao().getNotaMestradoCtc() != 3 
					|| !(mapaGrauCurso.containsKey(GrauAcademico.MESTRADO_ACADEMICO) || mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO)))){
				
				((FichaAvaliacaoPrograma) abstractFicha).setDesmembramentoCursoReconsideracaoCtc(false);
			} else if(abstractFicha.getPrograma().getModalidade().isProfissional() && (abstractFicha.getPreenchimentoFicha().getReconsideracao().getNotaMestradoCtc() != 3 
					|| !(mapaGrauCurso.containsKey(GrauAcademico.MESTRADO_PROFISSIONAL) || mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO_PROFISSIONAL)))){
				
				((FichaAvaliacaoPrograma) abstractFicha).setDesmembramentoCursoReconsideracaoCtc(false);
			}
		}
		
		saveOrUpdate(abstractFicha);
		
		setTransientesNull(abstractFicha);
		saveOrUpdate(abstractFicha.getPreenchimentoFicha().getReconsideracao());
		
		validaDataHomologacao(abstractFicha);
		
		atualizarSituacaoPreenchimento(abstractFicha, TipoSituacaoFichaPreenchida.HOMOLOGADA_CTC);
		
		if(abstractFicha instanceof FichaAvaliacaoProposta){
			atualizarSituacaoProposta(abstractFicha, TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_CTC);
		}else if(abstractFicha instanceof FichaAvaliacaoPrograma){
			atualizarSituacaoProposta(abstractFicha, TipoSituacaoAvaliacaoPrograma.HOMOLOGADO_PELO_CTC_RECONSIDERACAO);
		}else if(abstractFicha instanceof FichaAvaliacaoMinterDinter){
			atualizarSituacaoProposta(abstractFicha, TipoSituacaoProjeto.RECONSIDERACAO_ANALISADA_CTC);
			abstractFicha.getPreenchimentoFicha().setInUsoFichaCtc(false);
			atualizarUsoCtc(abstractFicha);
			inativarPropostaClientela(abstractFicha, TipoEtapa.HOMOLOGACAO_RECONSIDERACAO);
		}
		
		if(!(abstractFicha instanceof FichaAvaliacaoMinterDinter))
			inativarPropostaClientela(abstractFicha, TipoEtapa.HOMOLOGACAO_CTC);
	}
	
	/**
	 * Responsável por setar pra null as váriaveis transientes para que seja possível 
	 * cadastrar/alterar
	 * 
	 * @param abstractFicha
	 */
	private void setTransientesNull(AbstractFichaAvaliacao abstractFicha){
		FichaAvaliacaoPreenchida preenchimento = abstractFicha.getPreenchimentoFicha();
		
		setTransienteNullNotaFinal(preenchimento);
		
		setTransienteNullQuesito(preenchimento);
		
		setTransienteNullQuesitoExcelencia(preenchimento);
		
		setTransienteNullQualidadeDados(preenchimento);
	}

	private void setTransienteNullQualidadeDados(FichaAvaliacaoPreenchida preenchimento) {
		if(isNotEmpty(preenchimento.getPreenchimentoQualidade())){
			for(FichaPreenchidaQualidade fpq : preenchimento.getPreenchimentoQualidade()){
				
				if(isEmpty(fpq.getConceitoComissao())){
					fpq.setConceitoComissao(null);
				}
				
				if(isEmpty(fpq.getConceitoReconsideracao())){
					fpq.setConceitoReconsideracao(null);
				}
			}
		}
	}

	private void setTransienteNullQuesitoExcelencia(FichaAvaliacaoPreenchida preenchimento) {
		for(FichaPreenchidaQuesito quesitos : preenchimento.getPreenchimentoQuesitosExcelencia()){
			
			if(ValidatorUtil.isEmpty(quesitos.getConceitoComissao()))
				quesitos.setConceitoComissao(null);
			
			if(ValidatorUtil.isEmpty(quesitos.getConceitoReconsideracao()))
				quesitos.setConceitoReconsideracao(null);
			
			for(FichaPreencItemQuesito i : quesitos.getPreenchimentoItens()){
				
				if(ValidatorUtil.isEmpty(i.getAvaliacao()))
					i.setAvaliacao(null);
				
				if(ValidatorUtil.isEmpty(i.getAvaliacaoReconsideracao()))
					i.setAvaliacaoReconsideracao(null);
			}
		}
	}

	private void setTransienteNullQuesito(FichaAvaliacaoPreenchida preenchimento) {
		Long situacaoAnterior = getSituacaoAnteriorAtualFicha(preenchimento.getId());
		for(FichaPreenchidaQuesito quesitos : preenchimento.getPreenchimentoQuesitos()){
			if (situacaoAnterior.equals(TipoSituacaoFichaPreenchida.SOLICITADA_RECONSIDERACAO) &&
				(ValidatorUtil.isEmpty(quesitos.getConceitoReconsideracao()) || quesitos.getConceitoReconsideracao().getId()==0)) {
				ItemGrupoConceito item = new ItemGrupoConceito(0);
				quesitos.setConceitoReconsideracao(item);
			}else if(ValidatorUtil.isEmpty(quesitos.getConceitoReconsideracao())) {
				quesitos.setConceitoReconsideracao(null);
			}
			
			for(FichaPreencItemQuesito i : quesitos.getPreenchimentoItens()) {
				if (situacaoAnterior.equals(TipoSituacaoFichaPreenchida.SOLICITADA_RECONSIDERACAO) &&
						(ValidatorUtil.isEmpty(i.getAvaliacaoReconsideracao()) || i.getAvaliacaoReconsideracao().getId()==0)) {
					ItemGrupoConceito item = new ItemGrupoConceito(0);
					i.setAvaliacaoReconsideracao(item);
				}else if(ValidatorUtil.isEmpty(i.getAvaliacaoReconsideracao())) {
					i.setAvaliacaoReconsideracao(null);
				}
			}
		}
	}

	private void setTransienteNullNotaFinal(FichaAvaliacaoPreenchida preenchimento) {
		if(ValidatorUtil.isEmpty(preenchimento.getReconsideracao().getConceitoFinalMestrado()))
			preenchimento.getReconsideracao().setConceitoFinalMestrado(null);
		
		if(ValidatorUtil.isEmpty(preenchimento.getReconsideracao().getConceitoFinalDoutorado()))
			preenchimento.getReconsideracao().setConceitoFinalDoutorado(null);
		
		if(ValidatorUtil.isEmpty(preenchimento.getReconsideracao().getConceitoQualidade()))
			preenchimento.getReconsideracao().setConceitoQualidade(null);
	}

	public void chancelarPreenchimento(AbstractFichaAvaliacao obj,boolean exibeMsgValidacao) throws NegocioException, DAOException {
		SituacaoFichaPreenchida situacaoAtual = getDao(FichaAvaliacaoPreenchidaDao.class).findSituacaoAtual(obj.getPreenchimentoFicha().getId());
		
		if (situacaoAtual.getTipo().isEmUso()) {
			situacaoAtual.setConsultor(getGenericDao().findByPrimaryKey(situacaoAtual.getConsultor()));
			
			throw new NegocioException("Não é possível chancelar esta ficha pois o consultor(a) " + 
					situacaoAtual.getConsultor().getPessoa().getNmPessoa() + " está utilizando-a.");
		}
		
		if(!isPreenchimentoConsistente(obj,exibeMsgValidacao))
			throw new NegocioException("A Ficha de Avaliação está inconsistente.");
		
		atualizarSituacaoPreenchimento(obj, TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO);
		if(obj.isAvaliacaoPrograma()){
			AvaliacaoPrograma avaliacaoPrograma = getDao(AvaliacaoProgramaDao.class).findByProgramaPeriodo(((FichaAvaliacaoPrograma) obj).getPrograma().getId(), 
					obj.getFicha().getEtapa().getPeriodoAvaliacao().getId());
			
			if (ValidatorUtil.isNotEmpty(avaliacaoPrograma.getSituacao()) && avaliacaoPrograma.getSituacao().getTipo().isPendenteAnaliseMeritoReconsideracao())
				atualizarSituacaoProposta(obj, TipoSituacaoAvaliacaoPrograma.ANALISADO_PELA_AREA_AVALIACAO_RECONSIDERACAO);
			else
				throw new NegocioException("A avaliação do programa não apresenta a situação apropriada para ser homologada pela área de avaliação.");
			
		}else{
			atualizarSituacaoProposta(obj, TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_AREA);
		}
		inativarPropostaClientela(obj, TipoEtapa.RECONSIDERACAO);
	}
	
	/**
	 * Responsável por chancelar as fichas de avaliação pelo coordenador de área
	 * 
	 * @param fichasAvaliacao
	 * @throws NegocioException
	 * @throws DAOException 
	 */
	public void chancelarPreenchimento(List<AbstractFichaAvaliacao> fichasAvaliacao, boolean exibeMsgValidacao) throws NegocioException, DAOException{
		List<Long> idsPreenc = SucupiraUtil.getIdsObjetos(fichasAvaliacao, "preenchimentoFicha.id");
		
		Map<Long,FichaAvaliacaoPreenchida> preenchimentos = getDao(FichaAvaliacaoPreenchidaDao.class).findByIds(idsPreenc);
		Map<Long,SituacaoFichaPreenchida> situacoes = getDao(FichaAvaliacaoPreenchidaDao.class).findSituacaoAtualByPreenchimento(idsPreenc);
		Map<FichaAvaliacaoPreenchida, EtapaAvaliacao> etapas = getDao(FichaAvaliacaoDao.class).findEtapaByFichaAvaliacaoPreenchida(idsPreenc);
		Map<FichaAvaliacaoPreenchida,AvaliacaoPrograma> avaliacaoPrograma = null;
		if (fichasAvaliacao.get(0).isAvaliacaoPrograma())
			avaliacaoPrograma = getDao(AvaliacaoProgramaDao.class).findByPreenchimentoFicha(idsPreenc);
		
		for(AbstractFichaAvaliacao abstractFicha : fichasAvaliacao){
			abstractFicha.setPreenchimentoFicha(preenchimentos.get(abstractFicha.getPreenchimentoFicha().getId()));
			
			abstractFicha.getPreenchimentoFicha().setPreenchimentoQuesitosExcelencia(new ArrayList<FichaPreenchidaQuesito>());
			for (int i = 0; i < abstractFicha.getPreenchimentoFicha().getPreenchimentoQuesitos().size(); i++) {
				if (abstractFicha.getPreenchimentoFicha().getPreenchimentoQuesitos().get(i).getQuesitoFicha().isExcelencia())
					abstractFicha.getPreenchimentoFicha().getPreenchimentoQuesitosExcelencia().add(abstractFicha.getPreenchimentoFicha().getPreenchimentoQuesitos().remove(i));
			}
			
			if(!situacoes.containsKey(abstractFicha.getPreenchimentoFicha().getId()))
				throw new NegocioException("Não foi possível encontrar as informações necessárias para homologação de algumas das fichas selecionadas.");
			
			if(!isPreenchimentoConsistente(abstractFicha,exibeMsgValidacao))
				throw new NegocioException("Existem fichas de avaliação que não se encontram em situação adequada para homologação.");
			
			atualizarSituacaoPreenchimento(abstractFicha, TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO);
			if (!abstractFicha.isAvaliacaoPrograma()){
				atualizarSituacaoProposta(abstractFicha, TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_AREA);
			} else {
				abstractFicha.getFicha().setEtapa(etapas.get(abstractFicha.getPreenchimentoFicha()));
				
				AvaliacaoPrograma avalPrograma = avaliacaoPrograma.get(abstractFicha.getPreenchimentoFicha());
				if (ValidatorUtil.isNotEmpty(avalPrograma.getSituacao()) && avalPrograma.getSituacao().getTipo().isPendenteAnaliseMeritoReconsideracao())
					processadorAvaliacaoPrograma.atualizarSituacao(avaliacaoPrograma.get(abstractFicha.getPreenchimentoFicha()), 
							new TipoSituacaoAvaliacaoPrograma(TipoSituacaoAvaliacaoPrograma.ANALISADO_PELA_AREA_AVALIACAO_RECONSIDERACAO), "");
				else
					throw new NegocioException("A avaliação do programa '"+((FichaAvaliacaoPrograma) abstractFicha).getPrograma().getDescricao()+"' não apresenta a situação apropriada para ser homologada pela área de avaliação.");
			}
			inativarPropostaClientela(abstractFicha, TipoEtapa.RECONSIDERACAO);
		}
	}
	
	/**
	 * Responsável por chancelar a ficha de reconsideração de programa pelo coordenador de área, 
	 * em casos onde esse é o ultimo programa avaliado. Faz-se necessário o anexo do relatório de avaliação da área
	 * 
	 * @param fichasAvaliacao
	 * @throws NegocioException
	 * @throws DAOException 
	 */
	public void chancelarAvaliacaoPrograma(AbstractFichaAvaliacao ficha, Arquivo relatorio, boolean exibeMsgValidacao) throws NegocioException, DAOException{
		
		EtapaAvaliacao etapa = getDao(FichaAvaliacaoDao.class).findEtapaByFichaAvaliacaoPreenchida(ficha.getPreenchimentoFicha().getId());
		FichaAreaAvaliacao fichaArea = getDao(FichaAvaliacaoPreenchidaDao.class).findFichaAreaAvaliacaoByFichaAvaliacaoPreenchida(ficha.getPreenchimentoFicha().getId());
		
		List<AbstractFichaAvaliacao> fichas = new ArrayList<AbstractFichaAvaliacao>();
		fichas.add(ficha);
		
		validaNecessidadeRelatorio(etapa.getPeriodoAvaliacao(), fichaArea.getArea(), fichas);		
		inseriRelatorioAvaliacao(etapa.getPeriodoAvaliacao(), new TipoEtapa(TipoEtapa.RECONSIDERACAO), fichaArea.getArea(), relatorio);
		chancelarPreenchimento(ficha,exibeMsgValidacao);
	}

	/**
	 * Responsável por chancelar as fichas de avaliação de programa pelo coordenador de área, 
	 * em casos onde esses são os ultimos programas avaliados. Faz-se necessário o anexo do relatório de avaliação da área
	 * 
	 * @param fichasAvaliacao
	 * @throws NegocioException
	 * @throws DAOException 
	 */
	public void chancelarAvaliacaoPrograma(List<AbstractFichaAvaliacao> fichasAvaliacao, Arquivo relatorio,boolean exibeMsgValidacao) throws NegocioException, DAOException{
		
		List<Long> idsPreenc = SucupiraUtil.getIdsObjetos(fichasAvaliacao,"preenchimentoFicha.id");
			
		Map<FichaAvaliacaoPreenchida, EtapaAvaliacao> etapas = getDao(FichaAvaliacaoDao.class).findEtapaByFichaAvaliacaoPreenchida(idsPreenc);
		Map<FichaAvaliacaoPreenchida, FichaAreaAvaliacao> fichasArea = getDao(FichaAvaliacaoPreenchidaDao.class).findFichaAreaAvaliacaoByFichaAvaliacaoPreenchida(idsPreenc);
		
		PeriodoAvaliacao periodo = etapas.values().iterator().next().getPeriodoAvaliacao();
		AreaAvaliacao area = fichasArea.values().iterator().next().getArea();
		for (EtapaAvaliacao etapa : etapas.values()){
			if (!etapa.getPeriodoAvaliacao().equals(periodo))
				throw new NegocioException("A homologação da avaliação de programas só pode ser feita para fichas de mesmo período de avaliação.");
		}
		
		for (FichaAreaAvaliacao fichaArea : fichasArea.values()){
			if (!area.equals(fichaArea.getArea()))
				throw new NegocioException("A homologação da avaliação de programas só pode ser feita para fichas de mesma área.");
		}
		
		for (AbstractFichaAvaliacao ficha : fichasAvaliacao) {
			ficha.getPrograma().setCursos(getDao(CursoDao.class).findByPrograma(ficha.getPrograma().getId()));
			if (ValidatorUtil.isNotEmpty(ficha.getPrograma().getCursos())) {
				for (Curso c : ficha.getPrograma().getCursos()) {
					if (c.getGrauAcademico().isDoutorado())
						ficha.setPossuiDoutorado(true);
					if (c.getGrauAcademico().isMestradoAcademicoOrProfissional())
						ficha.setPossuiMestrado(true);
				}
			}
		}
		
		validaNecessidadeRelatorio(periodo, area, fichasAvaliacao);
		inseriRelatorioAvaliacao(periodo, new TipoEtapa(TipoEtapa.RECONSIDERACAO), area, relatorio);
		chancelarPreenchimento(fichasAvaliacao,exibeMsgValidacao);
	}
	
	/**
	 * Realiza a validação e inserção do relatório de avaliação da área
	 * 
	 * @param periodoAvaliacao
	 * @param areaAvaliacao
	 * @param relatorio
	 * @throws DAOException
	 * @throws NegocioException
	 */
	private void inseriRelatorioAvaliacao(PeriodoAvaliacao periodoAvaliacao, TipoEtapa tpEtapa, AreaAvaliacao areaAvaliacao, Arquivo relatorio) throws DAOException, NegocioException {
		
		DocumentoAvaliacaoArea documento = getDao(DocumentoAvaliacaoAreaDao.class).findByPeriodoAreaAvaliacao(periodoAvaliacao.getId(), 
				areaAvaliacao.getId(), tpEtapa.getId());
		
		if (ValidatorUtil.isEmpty(documento)){
			long idArquivo = envioArquivoService.inserirArquivo(relatorio, getUsuarioLogado().getId(), getUsuarioLogado().getLogin(), TipoDocumento.RELATORIO_AVALIACAO_AREA);
			
			if (idArquivo == 0)
				throw new NegocioException("Ocorreu um erro ao anexar o arquivo informado.");
			
			DocumentoAvaliacaoArea docRelatorio = new DocumentoAvaliacaoArea();
			docRelatorio.setPeriodo(periodoAvaliacao);
			docRelatorio.setAreaAvaliacao(areaAvaliacao);
			docRelatorio.setIdDocumento(idArquivo);
			docRelatorio.setTipoEtapa(tpEtapa);
			
			save(docRelatorio);
			
		} else if (relatorio.getId() != documento.getIdDocumento()){
			long idArquivo = envioArquivoService.inserirArquivo(relatorio, getUsuarioLogado().getId(), getUsuarioLogado().getLogin(), TipoDocumento.RELATORIO_AVALIACAO_AREA);
			
			if (idArquivo == 0)
				throw new NegocioException("Ocorreu um erro ao anexar o arquivo informado.");
			
			getGenericDao().updateField(DocumentoAvaliacaoArea.class, documento.getId(), "idDocumento", idArquivo);
		}
	}

	/**
	 * Valida se há necessidade da inserção de relatório da avaliação de área
	 * 
	 * @param periodoAvaliacao
	 * @param areaAvaliacao
	 * @param fichas
	 * @throws NegocioException
	 */
	private void validaNecessidadeRelatorio(PeriodoAvaliacao periodoAvaliacao, AreaAvaliacao areaAvaliacao, List<AbstractFichaAvaliacao> fichas) throws NegocioException {
			
		List<Long> idsPrograma = new ArrayList<Long>();
		for (AbstractFichaAvaliacao ficha : fichas){
			if (!ficha.isAvaliacaoPrograma())
				throw new NegocioException("A ficha selecionada não é de avaliação de programas.");
			idsPrograma.add(((FichaAvaliacaoPrograma) ficha).getPrograma().getId());
		}
		
		boolean existePendencia = getDao(FichaAvaliacaoProgramaDao.class).existePendenteChancelaCoordenadorAreaReconsideracao(periodoAvaliacao.getId(), 
				areaAvaliacao.getId(), idsPrograma);
		
		if (existePendencia)
			throw new NegocioException("Ainda existem programas pendentes de homologação. O relatório só poderá ser anexado ao fim da avaliação.");
		
	}
	
	/**
	 * Responsável por atualizar a situação de uma proposta
	 * 
	 * @param abstractFicha
	 * @throws NegocioException 
	 * @throws DAOException 
	 */
	private void atualizarSituacaoProposta(AbstractFichaAvaliacao abstractFicha, long tipoSituacao) throws DAOException, NegocioException{
		if(abstractFicha instanceof FichaAvaliacaoProposta)
			processadorProposta.atualizarSituacao( ((FichaAvaliacaoProposta) abstractFicha).getProposta(), tipoSituacao);
		else if(abstractFicha instanceof FichaAvaliacaoMinterDinter)
			processadorMinterDinter.atualizarSituacao(((FichaAvaliacaoMinterDinter)abstractFicha).getProposta(), tipoSituacao);
		else if(abstractFicha instanceof FichaAvaliacaoPrograma){
			FichaAvaliacaoPrograma ficha = (FichaAvaliacaoPrograma)abstractFicha;
			processadorAvaliacaoPrograma.atualizarSituacao(ficha.getAvaliacaoPrograma(), new TipoSituacaoAvaliacaoPrograma(tipoSituacao), null);
		}
	}
	
	/**
	 * Responsável por remover uma proposta de uma clientela
	 * 
	 * @param abstractFicha
	 * @param tipoEtapa
	 * @throws DAOException
	 */
	public void inativarPropostaClientela(AbstractFichaAvaliacao abstractFicha, long tipoEtapa) throws DAOException{
		if(abstractFicha instanceof FichaAvaliacaoProposta)
			processadorClientela.inativarPropostaClientela(((FichaAvaliacaoProposta)abstractFicha).getProposta(), tipoEtapa);
		else if(abstractFicha instanceof FichaAvaliacaoMinterDinter)
			processadorClientelaMinterDinter.inativarPropostaClientela(((FichaAvaliacaoMinterDinter)abstractFicha).getProposta(), tipoEtapa);
		else if(abstractFicha instanceof FichaAvaliacaoPrograma){
			FichaAvaliacaoPrograma ficha = (FichaAvaliacaoPrograma)abstractFicha;
			processadorClientelaAvaliacaoPrograma.inativarProgramaClientela(ficha.getPrograma(), abstractFicha.getFicha().getEtapa().getPeriodoAvaliacao().getId(), tipoEtapa);
		}
	}
	
	public void notificarUsuario(AbstractFichaAvaliacao ficha, boolean isHomologacao) throws IOException {
		
		String email = getUsuarioLogado().getEmail();
		String texto = isHomologacao ? "homologada com sucesso." : "salva com sucesso.";
		String desmembramentoCurso = "";
		String desmembramentoCursoReconsideracao = "";
		
		boolean isExibiDesmembramentoCursoCTCPreenchimento = ficha.getPreenchimentoFicha().getNotaCtc() == 3 
				&& (((FichaAvaliacaoPrograma) ficha).getPrograma().mapCursosGrauId().containsKey(GrauAcademico.MESTRADO_ACADEMICO)
						&& ((FichaAvaliacaoPrograma) ficha).getPrograma().mapCursosGrauId().containsKey(GrauAcademico.DOUTORADO));
		
		boolean isExibiDesmembramentoCursoReconsideracaoCTCPreenchimento = ficha.getPreenchimentoFicha().getReconsideracao().getNotaMestradoCtc() == 3 
				&& (((FichaAvaliacaoPrograma) ficha).getPrograma().mapCursosGrauId().containsKey(GrauAcademico.MESTRADO_ACADEMICO)
						&& ((FichaAvaliacaoPrograma) ficha).getPrograma().mapCursosGrauId().containsKey(GrauAcademico.DOUTORADO));
		
		if(isExibiDesmembramentoCursoCTCPreenchimento)
			desmembramentoCurso = ((FichaAvaliacaoPrograma) ficha).isDesmembramentoCursoCtc()? "Sim" : "Não";
		
		if(isExibiDesmembramentoCursoReconsideracaoCTCPreenchimento)
			desmembramentoCursoReconsideracao = ((FichaAvaliacaoPrograma) ficha).isDesmembramentoCursoReconsideracaoCtc()? "Sim" : "Não";

		boolean primeiroParecerPreenchido = ficha.getPreenchimentoFicha().getParecerPrimeiroRelator().getNotaMestrado() > 0 ||
				ficha.getPreenchimentoFicha().getParecerPrimeiroRelator().getTexto() != null &&
						!Objects.equals(ficha.getPreenchimentoFicha().getParecerPrimeiroRelator().getTexto(), "");

		boolean segundoParecerPreenchido = ficha.getPreenchimentoFicha().getParecerSegundoRelator().getNotaMestrado() > 0 ||
				ficha.getPreenchimentoFicha().getParecerSegundoRelator().getTexto() != null &&
						!Objects.equals(ficha.getPreenchimentoFicha().getParecerSegundoRelator().getTexto(), "");

		boolean primeiroParecerReconsideracaoPreenchido = ficha.getPreenchimentoFicha().getReconsideracao().getParecerPrimeiroRelator().getNotaMestrado() > 0 ||
				ficha.getPreenchimentoFicha().getReconsideracao().getParecerPrimeiroRelator().getTexto() != null &&
						!Objects.equals(ficha.getPreenchimentoFicha().getReconsideracao().getParecerPrimeiroRelator().getTexto(), "");

		boolean segundoParecerReconsideracaoPreenchido = ficha.getPreenchimentoFicha().getReconsideracao().getParecerSegundoRelator().getNotaMestrado() > 0 ||
				ficha.getPreenchimentoFicha().getReconsideracao().getParecerSegundoRelator().getTexto() != null &&
						!Objects.equals(ficha.getPreenchimentoFicha().getReconsideracao().getParecerSegundoRelator().getTexto(), "");
		
		String conteudo = "Prezado(a) Relator(a),<br><br>" +
				"A ficha de avaliação de programa com os seguintes dados foi " + texto +
				"<br><br>" +
				"Instituição de Ensino: <b>" + ficha.getInstituicaoEnsino() + "</b><br>" +
				"Programa: <b>" + ficha.getNomePrograma() + "</b><br>" +
				"Modalidade: <b>" + ficha.getModalidade() + "</b><br>" +
				"Área de Avaliação: <b>" + ficha.getAreaAvaliacao() + "</b><br>" +
				"Área Básica: <b>" + ficha.getPrograma().getAreaConhecimento().getNome() + "</b><br>" +
				"Período de Avaliação: <b>" + ficha.getFicha().getEtapa().getPeriodoAvaliacao().getNmPeriodoAvaliacao() + "</b><br>" +
				"<br>" +
				"<b>Avaliação: </b><br>";

		if (Objects.equals(getUsuarioLogado().getPessoaFisica().getId(),
				ficha.getPreenchimentoFicha().getParecerPrimeiroRelator().getPessoa()) && primeiroParecerPreenchido) {
			conteudo += "Parecer do Primeiro Relator: <br>" +
					"Nota: <b>" + ficha.getPreenchimentoFicha().getParecerPrimeiroRelator().getNotaMestrado() + "</b><br>" +
					"Justificativa: <b>" + ficha.getPreenchimentoFicha().getParecerPrimeiroRelator().getTexto() + "</b><br>" +
					"<br>";
		}

		if (Objects.equals(getUsuarioLogado().getPessoaFisica().getId(),
				ficha.getPreenchimentoFicha().getParecerSegundoRelator().getPessoa()) && segundoParecerPreenchido) {
			conteudo += "Parecer do Segundo Relator: <br>" +
					"Nota: <b>" + ficha.getPreenchimentoFicha().getParecerSegundoRelator().getNotaMestrado() + "</b><br>" +
					"Justificativa: <b>" + ficha.getPreenchimentoFicha().getParecerSegundoRelator().getTexto() + "</b><br>" +
					"<br>";
		}

		if (isHomologacao && Objects.equals(getUsuarioLogado().getPessoaFisica().getId(),
				ficha.getPreenchimentoFicha().getPessoaRelator().getId())) {
			conteudo += "Parecer Final: <br>" +
					"Nota: <b>" + ficha.getPreenchimentoFicha().getNotaCtc() + "</b><br>" +
					"Justificativa: <b>" + ficha.getPreenchimentoFicha().getJustificativaCtc() + "</b><br>" +
					"<br>";
		}
		
		if(isExibiDesmembramentoCursoCTCPreenchimento)
			conteudo += "Descredenciar curso de doutorado? <b> " + desmembramentoCurso + "</b><br>";

		conteudo +=
		"<br>" +
		"<b>Reconsideração: </b><br>";

		if (Objects.equals(getUsuarioLogado().getPessoaFisica().getId(),
				ficha.getPreenchimentoFicha().getReconsideracao().getParecerPrimeiroRelator().getPessoa())
				&& primeiroParecerReconsideracaoPreenchido) {
			conteudo += "Parecer do Primeiro Relator: <br>" +
					"Nota: <b>" + ficha.getPreenchimentoFicha().getReconsideracao().getParecerPrimeiroRelator().getNotaMestrado() + "</b><br>" +
					"Justificativa: <b>" + ficha.getPreenchimentoFicha().getReconsideracao().getParecerPrimeiroRelator().getTexto() + "</b><br>" +
					"<br>" ;
		}

		if (Objects.equals(getUsuarioLogado().getPessoaFisica().getId(),
				ficha.getPreenchimentoFicha().getReconsideracao().getParecerSegundoRelator().getPessoa())
				&& segundoParecerReconsideracaoPreenchido) {
			conteudo += "Parecer do Segundo Relator: <br>" +
					"Nota: <b>" + ficha.getPreenchimentoFicha().getReconsideracao().getParecerSegundoRelator().getNotaMestrado() + "</b><br>" +
					"Justificativa: <b>" + ficha.getPreenchimentoFicha().getReconsideracao().getParecerSegundoRelator().getTexto() + "</b><br>" +
					"<br>" ;
		}

		if (isHomologacao) {
			conteudo += "Parecer Final: <br>" +
					"Nota: <b>" + ficha.getPreenchimentoFicha().getReconsideracao().getNotaMestradoCtc() + "</b><br>" +
					"Justificativa: <b>" + ficha.getPreenchimentoFicha().getReconsideracao().getJustificativaCtc() + "</b><br>";
		}

		if(isExibiDesmembramentoCursoReconsideracaoCTCPreenchimento)
			conteudo += "<br> Descredenciar curso de doutorado? <b>" + desmembramentoCursoReconsideracao;


				
		enviarEmail(email, "Avaliação de Programas", conteudo);
	}

	public void validarDiligenciaEmAndamento(AbstractFichaAvaliacao abstractFicha) throws NegocioException {
		Diligencia diligencia = getDao(DiligenciaDao.class).findDiligenciaAtualFichaAvaliacaoProposta(abstractFicha.getId());
		if(abstractFicha instanceof FichaAvaliacaoProposta && diligencia != null && diligencia.getStatusDiligencia() == Diligencia.EM_PROCESSO_DILIGENCIA) {
			throw new NegocioException("Não é possível homologar a ficha pois a Proposta possui diligência em andamento");
		}
	}
	
	public void atualizarUsoCtc(AbstractFichaAvaliacao abstractFicha) throws DAOException {
		getGenericDao().updateField(FichaAvaliacaoPreenchida.class, abstractFicha.getPreenchimentoFicha().getId(), "inUsoFichaCtc", abstractFicha.getPreenchimentoFicha().isInUsoFichaCtc());
		getGenericDao().updateField(FichaAvaliacaoPreenchida.class, abstractFicha.getPreenchimentoFicha().getId(), "dsUsuarioUltimaAlteracao", getUsuarioLogado().getLogin());
		
	}


}
