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
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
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
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.avaliacao.analise_ficha.negocio.ProcessadorSolicitacaoAnaliseFicha;
import br.gov.capes.sucupira.avaliacao.dao.AvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.ContextoRelacionamentoDao;
import br.gov.capes.sucupira.avaliacao.dao.DiligenciaDao;
import br.gov.capes.sucupira.avaliacao.dao.DocumentoAvaliacaoAreaDao;
import br.gov.capes.sucupira.avaliacao.dao.EntidadeAvaliativaMinterDinterDao;
import br.gov.capes.sucupira.avaliacao.dao.EntidadeAvaliativaProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.EntidadeAvaliativaPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoMinterDinterDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPreenchidaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPropostaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractDiligencia;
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
import br.gov.capes.sucupira.avaliacao.dominio.Reconsideracao;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoMudancaAreaProposta;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametroAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametrosGeraisAvaliacao;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaSituacaoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaSituacaoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorPropostaMinterDinter;
import br.gov.capes.sucupira.pcn.dao.PropostaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.pcn.dao.PropostaSituacaoDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.PropostaSituacao;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorPropostaPrograma;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 *  Responsável por realizar as validações das regras de negócio que 
 *  envolve o preenchimento de uma ficha de avaliação
 *  
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorPreenchimentoFicha extends ProcessadorSucupira{
	
	private static final Logger log = LoggerFactory.getLogger(ProcessadorPreenchimentoFicha.class);
	
	/** Responsável pelas validações de regra de negócio referente a proposta de programa */
	@EJB
	private ProcessadorPropostaPrograma processadorProposta;
	
	/** Responsável pelas validações de regra de negócio referente a proposta de Minter/Dinter */
	@EJB
	private ProcessadorPropostaMinterDinter processadorMinterDinter;
	
	/** Responsável pelas validações de regra de negócio referente a avaliação de programa */
	@EJB
	private ProcessadorSituacaoAvaliacaoPrograma processadorAvaliacaoPrograma;
	
	/** Responsável pelas validações de regra de negócio de proposta de mudança de área */
	@EJB
	private ProcessadorMudancaAreaProposta processadorMudancaArea;
	
	/** Responsável pelas validações de regra de negócio de clientela */
	@EJB
	private ProcessadorContextoAvaliacao processadorClientela;
	
	/** Responsável pelas validações de regra de negócio de clientela Minter/Dinter */
	@EJB
	private ProcessadorClientelaMinterDinter processadorClientelaMinterDinter;
	
	/** Responsável pelas validações de regra de negócio de clientela de programas */
	@EJB
	private ProcessadorClientelaAvaliacaoPrograma processadorClientelaPrograma;
	
	@Inject
	private EnvioArquivoService envioArquivoService;
	
	@Inject
	private ProcessadorSolicitacaoAnaliseFicha processadorSolicitacaoAnaliseFicha;
	
	@Inject
	private AutorizacaoHelper authHelper;
	
	private long[] etapasReconsideracao = new long[]{TipoEtapa.RECONSIDERACAO};
	
	/**
	 * Responsável por salvar as informações de preenchimento de ficha de avaliação no banco
	 * de dados
	 * 
	 * @param abstractFicha
	 * @throws DAOException
	 */
	public void cadastrar(AbstractFichaAvaliacao abstractFicha) throws NegocioException, DAOException{
		
		getGenericDao().clearSession();
		
		setTransientesNull(abstractFicha);
		
		saveOrUpdate(abstractFicha.getPreenchimentoFicha());
		
		FichaAvaliacaoPreenchida preenchimento = abstractFicha.getPreenchimentoFicha();
		
		salvaQuesitosItens(preenchimento);
		
		if (abstractFicha.isAvaliacaoPrograma()){
			
			Map<Long,Long> mapaGrauCurso = ((FichaAvaliacaoPrograma) abstractFicha).getPrograma().mapCursosGrauId();
			if(abstractFicha.getPrograma().getModalidade().isAcademica() && (abstractFicha.getPreenchimentoFicha().getNota() != 3  
					|| !mapaGrauCurso.containsKey(GrauAcademico.MESTRADO_ACADEMICO) || !mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO))) {
				
				getGenericDao().updateField(FichaAvaliacaoPrograma.class, abstractFicha.getId(), "desmembramentoCurso", false);
			} else if(abstractFicha.getPrograma().getModalidade().isProfissional() && (abstractFicha.getPreenchimentoFicha().getNota() != 3 
					|| !mapaGrauCurso.containsKey(GrauAcademico.MESTRADO_PROFISSIONAL) || !mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO_PROFISSIONAL))) {
				
				getGenericDao().updateField(FichaAvaliacaoPrograma.class, abstractFicha.getId(), "desmembramentoCurso", false);
			} else if ((mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO_PROFISSIONAL) || 
				    mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO)) && 
				   (abstractFicha.getPreenchimentoFicha().getNota() == 3)){
				getGenericDao().updateField(FichaAvaliacaoPrograma.class, abstractFicha.getId(), "desmembramentoCurso", true);
				getGenericDao().updateField(FichaAvaliacaoPrograma.class, abstractFicha.getId(), "desmembramentoCursoCtc", true);
			}else if ((mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO_PROFISSIONAL) || 
				    mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO)) && 
				   (abstractFicha.getPreenchimentoFicha().getNota() != 3)){
				getGenericDao().updateField(FichaAvaliacaoPrograma.class, abstractFicha.getId(), "desmembramentoCurso", false);
				getGenericDao().updateField(FichaAvaliacaoPrograma.class, abstractFicha.getId(), "desmembramentoCursoCtc", false);
			}else {
				getGenericDao().updateField(FichaAvaliacaoPrograma.class, abstractFicha.getId(), "desmembramentoCurso", 
						((FichaAvaliacaoPrograma) abstractFicha).isDesmembramentoCurso());
			}
			
			salvaQualidadeDados(preenchimento);
		}
		
		salvaQuesitosItensExcelencia(preenchimento);
		
		salvaComplementos(preenchimento);
		
		abstractFicha.setId(recuperaIdAbstractFicha(abstractFicha));
		
		if(abstractFicha.getId() == 0){
			saveOrUpdate(abstractFicha);
			
			atualizarSituacaoPreenchimento(abstractFicha, TipoSituacaoFichaPreenchida.NAO_PREENCHIDA);
			atualizarSituacaoPreenchimento(abstractFicha, TipoSituacaoFichaPreenchida.EM_USO);
		} else {
			verificaPermissaoPreenchimento(abstractFicha);
		}
	}

	public void salvaAbaQuesitosItens(FichaAvaliacaoPreenchida preenchimento) throws DAOException{
		setTransientesQuesitos(preenchimento);
		salvaQuesitosItens(preenchimento);
	}
	
	public void salvaAbaQualidadeDados(FichaAvaliacaoPrograma fichaPrograma) throws DAOException{
		setTransientesQualidadeNull(fichaPrograma);
		setTransientesPreenchimentoNull(fichaPrograma.getPreenchimentoFicha());
		
		update(fichaPrograma.getPreenchimentoFicha());
		salvaQualidadeDados(fichaPrograma.getPreenchimentoFicha());
	}
	
	public void salvaAbaNotaFinal(FichaAvaliacaoPreenchida preenchimento) throws DAOException {
		setTransientesPreenchimentoNull(preenchimento);
		update(preenchimento);
	}
	
	public void salvaAbaQuesitoExcelencia(FichaAvaliacaoPreenchida preenchimento) throws DAOException{
		setTransientesExcelenciaNull(preenchimento);
		salvaQuesitosItensExcelencia(preenchimento);
	}
	
	public void salvaAbaComplemento(FichaAvaliacaoPreenchida preenchimento) throws DAOException {
		salvaComplementos(preenchimento);
	}
	
	private void salvaComplementos(FichaAvaliacaoPreenchida preenchimento) throws DAOException {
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
				saveOrUpdate(f);
			}
		}
	}

	private void salvaQuesitosItensExcelencia(FichaAvaliacaoPreenchida preenchimento) throws DAOException {
		if (preenchimento.isProgramaElegivel()){
			if(ValidatorUtil.isNotEmpty(preenchimento.getPreenchimentoQuesitosExcelencia())){
				for(FichaPreenchidaQuesito qe : preenchimento.getPreenchimentoQuesitosExcelencia()){
					qe.setPreenchimentoFicha(preenchimento);
					qe.setFichaAvaliacao(preenchimento.getFichaAvaliacao());
					qe.setFichaAreaAvaliacao(preenchimento.getFichaAreaAvaliacao());
					//tratamento para correçao de erro TransientPropertyValueException:
					if (qe.getConceitoComissaoAposDiligencia() != null && 
						    qe.getConceitoComissaoAposDiligencia().getId() == 0L) {
						    qe.setConceitoComissaoAposDiligencia(null); 
						}
	
					saveOrUpdate(qe);
					
					for(FichaPreencItemQuesito i : qe.getPreenchimentoItens()){
						i.setPreenchimentoQuesito(qe);
						i.setFichaAreaAvaliacao(qe.getFichaAreaAvaliacao());
						i.setQuesitoFicha(qe.getQuesitoFicha());
						//tratamento para correçao de erro TransientPropertyValueException:
						if(i.getAvaliacaoAposDiligencia()  != null && 
							 i.getAvaliacaoAposDiligencia().getId() == 0L) {
							 i.setAvaliacaoAposDiligencia(null);
						}
						saveOrUpdate(i);
					}
				}
			}
		} else {
			if(ValidatorUtil.isNotEmpty(preenchimento.getPreenchimentoQuesitosExcelencia())){
				for(FichaPreenchidaQuesito qe : preenchimento.getPreenchimentoQuesitosExcelencia()){
					
					if(ValidatorUtil.isEmpty(qe))
						continue;
					
					for(FichaPreencItemQuesito i : qe.getPreenchimentoItens())
						remove(i);
					remove(qe);
				}
			}
		}
	}

	private void salvaQualidadeDados(FichaAvaliacaoPreenchida preenchimento) throws DAOException {
		for(FichaPreenchidaQualidade q : preenchimento.getPreenchimentoQualidade()){
			q.setPreenchimentoFicha(preenchimento);
			q.setFichaAvaliacao(preenchimento.getFichaAvaliacao());
			q.setFichaAreaAvaliacao(preenchimento.getFichaAreaAvaliacao());
			
			saveOrUpdate(q);
		}
	}

	private void salvaQuesitosItens(FichaAvaliacaoPreenchida preenchimento) throws DAOException {
		
		List<FichaPreenchidaQuesito> quesitosBase = getDao(FichaAvaliacaoPreenchidaDao.class)
				.findFichaPreenchimentoQueridoConferenciaByFichaAvaliacaoPreenchida(preenchimento.getId(), false);
		
		novosQuesitos:
			for(FichaPreenchidaQuesito q : preenchimento.getPreenchimentoQuesitos()){
			
			q.setPreenchimentoFicha(preenchimento);
			q.setFichaAvaliacao(preenchimento.getFichaAvaliacao());
			q.setFichaAreaAvaliacao(preenchimento.getFichaAreaAvaliacao());
			
			if (q.getId() == 0){
				
				for (FichaPreenchidaQuesito qBase : quesitosBase){
					
					if (qBase.getFichaAreaAvaliacao().equals(q.getFichaAreaAvaliacao())
							&& qBase.getPreenchimentoFicha().equals(q.getPreenchimentoFicha())
							&& qBase.getQuesito().equals(q.getQuesito())
							&& qBase.getQuesitoFicha().equals(q.getQuesitoFicha()))
						continue novosQuesitos;
					
				}
			}
			
			saveOrUpdate(q);
			
			for(FichaPreencItemQuesito i : q.getPreenchimentoItens()){
				i.setPreenchimentoQuesito(q);
				i.setFichaAreaAvaliacao(q.getFichaAreaAvaliacao());
				i.setQuesitoFicha(q.getQuesitoFicha());
				saveOrUpdate(i);
			}
			
			if (!quesitosBase.contains(q))
				quesitosBase.add(q);
		}
	}

	/**
	 * Método responsável em recuperar a ficha
	 * 
	 * @param abstractFicha
	 * @return
	 */
	private long recuperaIdAbstractFicha(AbstractFichaAvaliacao abstractFicha){
		if(abstractFicha.isAvaliacaoCursosNovos())
			return getDao(FichaAvaliacaoPropostaDao.class).findIdByPreenchimento(abstractFicha);
		else if(abstractFicha.isAvaliacaoMinterDinter())
			return getDao(FichaAvaliacaoMinterDinterDao.class).findIdByPreenchimento(abstractFicha);
		else if(abstractFicha.isAvaliacaoPrograma())
			return getDao(FichaAvaliacaoProgramaDao.class).findIdByPreenchimento(abstractFicha);
		else
			return 0;
	}
	
	/**
	 * Método responsável por salvar um conceito de comissão
	 * 
	 * @param q
	 * @throws DAOException
	 */
	public void salvarConceito(FichaPreenchidaQuesito q) throws DAOException{
		if(ValidatorUtil.isNotEmpty(q.getConceitoComissao())){
			getGenericDao().detach(q.getConceitoComissao());
			getGenericDao().updateField(FichaPreenchidaQuesito.class, q.getId(), "conceitoComissao.id", q.getConceitoComissao().getId());
			q.setConceitoComissao(getGenericDao().findByPrimaryKey(ItemGrupoConceito.class, q.getConceitoComissao().getId()));
			getGenericDao().detach(q.getConceitoComissao());
			getGenericDao().clearSession();
		}
	}
	
	/**
	 * Responsável por solicitar mudança de área de uma proposta de novos cursos pelo 
	 * consultor
	 * 
	 * @param abstractFicha
	 * @param proposta
	 * @param areaDestino
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void solicitarMudancaAreaPropostaConsultor(AbstractFichaAvaliacao abstractFicha, PropostaPrograma proposta, AreaConhecimento areaDestino, boolean ctc) throws DAOException, NegocioException{
		if (ctc)
			processadorMudancaArea.solicitarMudancaAreaCTC(abstractFicha, proposta, areaDestino, SituacaoMudancaAreaProposta.SOLICITADA_PELO_CONSULTOR);
		else
			processadorMudancaArea.solicitarMudancaArea(abstractFicha, proposta, areaDestino, SituacaoMudancaAreaProposta.SOLICITADA_PELO_CONSULTOR);
	}
	
	/**
	 * Responsável por solicitar mudança de área de uma proposta de novos cursos pelo 
	 * coordenador de área
	 * 
	 * @param abstractFicha
	 * @param proposta
	 * @param areaDestino
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void solicitarMudancaAreaPropostaCoordenador(AbstractFichaAvaliacao abstractFicha, PropostaPrograma proposta, AreaConhecimento areaDestino) throws DAOException, NegocioException{
		processadorMudancaArea.solicitarMudancaArea(abstractFicha, proposta, areaDestino, SituacaoMudancaAreaProposta.SOLICITADA_PELO_COORDENADOR);
	}
	
	/**
	 * Responsável por setar pra null as váriaveis transientes para que seja possível 
	 * cadastrar/alterar
	 * 
	 * @param abstractFicha
	 */
	private void setTransientesNull(AbstractFichaAvaliacao abstractFicha){
		setTransientesPreenchimentoNull(abstractFicha.getPreenchimentoFicha());
		
		setTransientesExcelenciaNull(abstractFicha.getPreenchimentoFicha());
		
		setTransientesQuesitos(abstractFicha.getPreenchimentoFicha());
		
		setTransientesQualidadeNull(abstractFicha); 
		
	}
	
	private void setTransientesQualidadeNull(AbstractFichaAvaliacao abstractFicha) {
		if (abstractFicha.isAvaliacaoPrograma()){
			
			for(FichaPreenchidaQualidade quesitos : abstractFicha.getPreenchimentoFicha().getPreenchimentoQualidade()){
				if(ValidatorUtil.isEmpty(quesitos.getConceitoComissao()))
					quesitos.setConceitoComissao(null);
				
				if(ValidatorUtil.isEmpty(quesitos.getConceitoReconsideracao()))
					quesitos.setConceitoReconsideracao(null);
				
			}
		}
	}

	private void setTransientesQuesitos(FichaAvaliacaoPreenchida preenchimento) {
		for(FichaPreenchidaQuesito quesitos : preenchimento.getPreenchimentoQuesitos()){
			if(ValidatorUtil.isEmpty(quesitos.getConceitoComissao()))
				quesitos.setConceitoComissao(null);
			
			if(ValidatorUtil.isEmpty(quesitos.getConceitoReconsideracao()))
				quesitos.setConceitoReconsideracao(null);
			
			if(ValidatorUtil.isEmpty(quesitos.getConceitoComissaoAposDiligencia()))
				quesitos.setConceitoComissaoAposDiligencia(null);
			
			for(FichaPreencItemQuesito i : quesitos.getPreenchimentoItens()){
				
				if(ValidatorUtil.isEmpty(i.getAvaliacao()))
					i.setAvaliacao(null);
				
				if(ValidatorUtil.isEmpty(i.getAvaliacaoReconsideracao()))
					i.setAvaliacaoReconsideracao(null);
				
				if(ValidatorUtil.isEmpty(i.getAvaliacaoAposDiligencia()))
					i.setAvaliacaoAposDiligencia(null);
			}
		}
	}

	private void setTransientesExcelenciaNull(FichaAvaliacaoPreenchida prenchimento) {
		if(ValidatorUtil.isNotEmpty(prenchimento.getPreenchimentoQuesitosExcelencia())){
			for(FichaPreenchidaQuesito quesitos : prenchimento.getPreenchimentoQuesitosExcelencia()){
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
	}

	private void setTransientesPreenchimentoNull(FichaAvaliacaoPreenchida preenchimento) {
		if(ValidatorUtil.isEmpty(preenchimento.getConceitoFinalComissao()))
			preenchimento.setConceitoFinalComissao(null);
		
		if(ValidatorUtil.isEmpty(preenchimento.getConceitoFinalDoutorado()))
			preenchimento.setConceitoFinalDoutorado(null);

		if(ValidatorUtil.isEmpty(preenchimento.getSituacao()))
			preenchimento.setSituacao(null);
		
		if (ValidatorUtil.isEmpty(preenchimento.getConceitoQualidade()))
			preenchimento.setConceitoQualidade(null);
		
		if(ValidatorUtil.isEmpty(preenchimento.getReconsideracao()))
			preenchimento.setReconsideracao(null);

	}
	
	/**
	 * Responsável por inicializar as váriavéis transientes
	 * 
	 * @param abstractFicha
	 */
	@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
	public void inicializaTransientes(AbstractFichaAvaliacao abstractFicha){
		inicializarTransientesConceitoNota(abstractFicha.getPreenchimentoFicha());
		inicializarTransientesSituacao(abstractFicha.getPreenchimentoFicha());
		inicializarTransientesQuesitos(abstractFicha.getPreenchimentoFicha());
		if (abstractFicha.isAvaliacaoPrograma())
			inicializarTransientesQualidade(abstractFicha.getPreenchimentoFicha());
		else
			abstractFicha.getPreenchimentoFicha().setPreenchimentoQualidade(new ArrayList<FichaPreenchidaQualidade>());
		inicializarTransientesQuesitoExcelencia(abstractFicha.getPreenchimentoFicha());
		inicializarTransientesReconsideracao(abstractFicha.getPreenchimentoFicha());
		
	}
	
	public void inicializarTransientesReconsideracao(FichaAvaliacaoPreenchida preenchimento) {
		if(ValidatorUtil.isEmpty(preenchimento.getReconsideracao()))
			preenchimento.setReconsideracao(new Reconsideracao());
	}

	public void inicializarTransientesQuesitoExcelencia(FichaAvaliacaoPreenchida preenchimento) {
		if(ValidatorUtil.isNotEmpty(preenchimento.getPreenchimentoQuesitosExcelencia())){
			
			for(FichaPreenchidaQuesito quesitosExcelencia : preenchimento.getPreenchimentoQuesitosExcelencia()){
				if(ValidatorUtil.isEmpty(quesitosExcelencia.getConceitoComissao()))
					quesitosExcelencia.setConceitoComissao(new ItemGrupoConceito());
				
				for(FichaPreencItemQuesito i : quesitosExcelencia.getPreenchimentoItens()){
					if(ValidatorUtil.isEmpty(i.getAvaliacao()))
						i.setAvaliacao(new ItemGrupoConceito());
				}
			}
		}
	}

	public void inicializarTransientesQuesitos(FichaAvaliacaoPreenchida preenchimento) {
		
		for(FichaPreenchidaQuesito quesitos : preenchimento.getPreenchimentoQuesitos()){
			if(ValidatorUtil.isEmpty(quesitos.getConceitoComissao()))
				quesitos.setConceitoComissao(new ItemGrupoConceito());
			if(ValidatorUtil.isEmpty(quesitos.getConceitoComissaoAposDiligencia()))
				quesitos.setConceitoComissaoAposDiligencia(new ItemGrupoConceito());
			
			for(FichaPreencItemQuesito i : quesitos.getPreenchimentoItens()){
				if(ValidatorUtil.isEmpty(i.getAvaliacao()))
					i.setAvaliacao(new ItemGrupoConceito());
				if(ValidatorUtil.isEmpty(i.getAvaliacaoAposDiligencia()))
					i.setAvaliacaoAposDiligencia(new ItemGrupoConceito());
			}
		}
	}
	
	public void inicializarTransientesQualidade(FichaAvaliacaoPreenchida preenchimento) {
		
		if(ValidatorUtil.isEmpty(preenchimento.getConceitoQualidade()))
			preenchimento.setConceitoQualidade(new ItemGrupoConceito());
		
		for(FichaPreenchidaQualidade quesitos : preenchimento.getPreenchimentoQualidade()){
			if(ValidatorUtil.isEmpty(quesitos.getConceitoComissao()))
				quesitos.setConceitoComissao(new ItemGrupoConceito());
		}
	}

	public void inicializarTransientesConceitoNota(FichaAvaliacaoPreenchida preenchimento) {
		if(ValidatorUtil.isEmpty(preenchimento.getConceitoFinalComissao()))
			preenchimento.setConceitoFinalComissao(new ItemGrupoConceito());
		
		if(ValidatorUtil.isEmpty(preenchimento.getConceitoFinalDoutorado()))
			preenchimento.setConceitoFinalDoutorado(new ItemGrupoConceito());
	
	}
	
	public void inicializarTransientesSituacao(FichaAvaliacaoPreenchida preenchimento) {
		if(ValidatorUtil.isEmpty(preenchimento.getSituacao()))
			preenchimento.setSituacao(new SituacaoFichaPreenchida());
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
		UsuarioSucupira usuario = getUsuarioLogado() == null ? getUsuarioPublico() : getUsuarioLogado(); 
		situacao.setIp(usuario.getRegistroEntrada().getIp());
		
		long[] etapa = new long[1];
		long idPessoa = (usuario.getId());
		RelacionamentoPessoa relConsultor = null;
		if (ValidatorUtil.isNotEmpty(abstractFicha.getPreenchimentoFicha().getReconsideracao())){
			etapa= etapasReconsideracao;
			relConsultor = getDao(ContextoRelacionamentoDao.class).findConsultor(idPessoa, etapa);
		}else {
			relConsultor = getDao(ContextoRelacionamentoDao.class).findConsultor(idPessoa);
		}
		
		
		if(relConsultor == null){
			relConsultor = getDao(RelacionamentoPessoaDao.class).findPrimeiroRelByPessoa(idPessoa);
			if (ValidatorUtil.isEmpty(relConsultor)){
				relConsultor = getDao(FichaAvaliacaoPreenchidaDao.class).findSituacaoAtual(abstractFicha.getPreenchimentoFicha().getId()).getConsultor();
			}
		}
		
		situacao.setConsultor(relConsultor);
		
		getGenericDao().detach(situacao.getPreenchimentoFicha());
		
		save(situacao);
		abstractFicha.getPreenchimentoFicha().setSituacao(situacao);
		getGenericDao().updateField(FichaAvaliacaoPreenchida.class, abstractFicha.getPreenchimentoFicha().getId(), "situacao.id", situacao.getId());
		
		solicitaAnalise(abstractFicha, tipoSituacao);
	}
	
	public void atualizarSituacaoPreenchimento(Map<AbstractFichaAvaliacao, Long> mapTpSituacaoFicha) throws DAOException, NegocioException {
		for(AbstractFichaAvaliacao f : mapTpSituacaoFicha.keySet()) {
			atualizarSituacaoPreenchimento(f, mapTpSituacaoFicha.get(f));
		}
	}
	
	/**
	 * Responsável por finalizar o preenchimento de uma ficha de avaliação e liberá-la para 
	 * que outro consultor possa preencher
	 * 
	 * @param abstractFicha
	 * @throws Exception 
	 */
	public void liberarPreenchimentoFicha(AbstractFichaAvaliacao abstractFicha, boolean exibeMsgValidacao) throws Exception{
		if(isPreenchimentoConsistente(abstractFicha , exibeMsgValidacao)) {
			atualizarSituacaoPreenchimento(abstractFicha, TipoSituacaoFichaPreenchida.DISPONIVEL_CONSISTENTE);
		} else {			
			atualizarSituacaoPreenchimento(abstractFicha, TipoSituacaoFichaPreenchida.DISPONIVEL_INCONSISTENTE);
		}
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
	 * Responsável por liberar uma ficha de avaliação para que outro membro do CTC 
	 * possa acessá-la
	 * 
	 * @param abstractFicha
	 * @throws Exception 
	 */
	public void desbloquearFichaDoCTC(AbstractFichaAvaliacao abstractFicha, boolean exibeMsgValidacao) throws Exception{
		getGenericDao().updateField(FichaAvaliacaoPreenchida.class, abstractFicha.getPreenchimentoFicha().getId(), "inUsoFichaCtc", false);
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
			ValidatorUtil.validateRequired(abstractFicha.getPreenchimentoFicha().getNota(), "Nota", lista);
			ValidatorUtil.validateRequired(abstractFicha.getPreenchimentoFicha().getConceitoQualidade(), "Conceito da Comissão na Qualidade dos Dados", lista);
			ValidatorUtil.validateRequired(abstractFicha.getPreenchimentoFicha().getQualidadeDados(), "Apreciação da Qualidade dos Dados", lista);
			
			if(!abstractFicha.isPossuiDoutorado() && abstractFicha.getPreenchimentoFicha().getNota() > 5)
				lista.addErro("Para Programas que não possuem Doutorado a nota máxima permitida é 5.");
			
			if (abstractFicha.getPreenchimentoFicha().isProgramaElegivel() && abstractFicha.getPreenchimentoFicha().getNota() <= 5)
				lista.addErro("A nota atribuida na avaliação deve ser 6 ou 7.");
			
			
			if (((FichaAvaliacaoPrograma) abstractFicha).isDesmembramentoCurso()){
				
				Map<Long,Long> mapaGrauCurso = ((FichaAvaliacaoPrograma) abstractFicha).getPrograma().mapCursosGrauId();
				if(abstractFicha.getPrograma().getModalidade().isAcademica()) {
					if (!mapaGrauCurso.containsKey(GrauAcademico.MESTRADO_ACADEMICO) || !mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO))
						lista.addErro("Apenas programas que possuem curso de mestrado e doutorado podem sofrer descredenciamento de curso.");
				} else {
					if (!mapaGrauCurso.containsKey(GrauAcademico.MESTRADO_PROFISSIONAL) || !mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO_PROFISSIONAL))
						lista.addErro("Apenas programas que possuem curso de mestrado e doutorado podem sofrer descredenciamento de curso.");
				}
				
				
				if (abstractFicha.getPreenchimentoFicha().getNota() != 3)
					lista.addErro("Não é possível registrar descredenciamento de curso para nota diferente de 3.");
			}
			
			for(FichaPreenchidaQualidade q : abstractFicha.getPreenchimentoFicha().getPreenchimentoQualidade())
				ValidatorUtil.validateRequired(q.getConceitoComissao(), "Conceito da Comissão", lista);
			
		}
		
		ValidatorUtil.validateRequired(abstractFicha.getPreenchimentoFicha().getConceitoNota(), "Justificativa", lista);
		
		for(FichaPreenchidaQuesito q : abstractFicha.getPreenchimentoFicha().getPreenchimentoQuesitos()){
			ValidatorUtil.validateRequired(q.getApreciacao(), "Apreciação", lista);
			ValidatorUtil.validateRequired(q.getConceitoComissao(), "Conceito da Comissão", lista);
			
			for(FichaPreencItemQuesito i : q.getPreenchimentoItens())
				ValidatorUtil.validateRequired(i.getAvaliacao(), "Avaliação", lista);
		}
		
		if (abstractFicha.getPreenchimentoFicha().isProgramaElegivel()){
			
			if(ValidatorUtil.isNotEmpty(abstractFicha.getPreenchimentoFicha().getPreenchimentoQuesitosExcelencia())){

				for(FichaPreenchidaQuesito q : abstractFicha.getPreenchimentoFicha().getPreenchimentoQuesitosExcelencia()){
					ValidatorUtil.validateRequired(q.getApreciacao(), "Apreciação do Quesito de Excelência - "+q.getQuesito().getQuesito().getNome(), lista);
					ValidatorUtil.validateRequired(q.getConceitoComissao(), "Conceito da Comissão do Quesito de Excelência - "+q.getQuesito().getQuesito().getNome(), lista);
					
					for(FichaPreencItemQuesito i : q.getPreenchimentoItens())
						ValidatorUtil.validateRequired(i.getAvaliacao(), "Avaliação do Item do Quesito de Excelência - "+i.getItemQuesito().getItemQuesito().getNome(), lista);
				}
			} else {
				lista.addErro("Não foi realizado o preenchimento dos quesitos de excelência da ficha de avaliação.");
			}
		}
		
		if(!lista.isEmpty() && exibeMsgValidacao)
			throw new NegocioException(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por atualizar a situação de uma proposta
	 * 
	 * @param abstractFicha
	 * @throws NegocioException 
	 * @throws DAOException 
	 */
	private void atualizarSituacaoEntidade(AbstractFichaAvaliacao abstractFicha, long tipoSituacao, long tipoEtapa) throws DAOException, NegocioException{
		if(abstractFicha instanceof FichaAvaliacaoProposta){
			PropostaSituacao situacaoAtual = getDao(PropostaSituacaoDao.class).findSituacaoAtualPropostaPrograma(((FichaAvaliacaoProposta) abstractFicha).getProposta().getId());
			if (tipoEtapa == TipoEtapa.HOMOLOGACAO_CTC) {
				if (ValidatorUtil.isNotEmpty(situacaoAtual) && situacaoAtual.getTipo().isPendenteAnaliseCtc())
					processadorProposta.atualizarSituacao(getProposta(abstractFicha), tipoSituacao);
				else
					throw new NegocioException("A avaliação de proposta de curso novo não apresenta a situação apropriada para ser homologada pelo CTC.");
			} else if (tipoEtapa == TipoEtapa.AVALIACAO) {
				if (ValidatorUtil.isNotEmpty(situacaoAtual) && (situacaoAtual.getTipo().isPendenteAnaliseMerito() || situacaoAtual.getTipo().isPendenteAnaliseMeritoAposDiligencia()))
					processadorProposta.atualizarSituacao(getProposta(abstractFicha), tipoSituacao);
				else
					throw new NegocioException("A avaliação de proposta de curso novo não apresenta a situação apropriada para ser homologada pela área de avaliação.");
			}
		}else if(abstractFicha instanceof FichaAvaliacaoMinterDinter){
			PropostaSituacaoMinterDinter situacaoAtual = getDao(PropostaSituacaoMinterDinterDao.class).findSituacaoAtualProjetoMinterDinter(((FichaAvaliacaoMinterDinter) abstractFicha).getProposta().getId());
			if (ValidatorUtil.isNotEmpty(situacaoAtual) && situacaoAtual.getTipo().isPendenteAnaliseMerito())
				processadorMinterDinter.atualizarSituacao(((FichaAvaliacaoMinterDinter)abstractFicha).getProposta(), tipoSituacao);
			else
				throw new NegocioException("A avaliação de proposta de curso novo não apresenta a situação apropriada para ser homologada pela área de avaliação.");
		}
	}
	
	/**
	 * Responsável por recuperar uma proposta de programa
	 * 
	 * @param abstractFicha
	 * @return
	 * @throws DAOException
	 */
	private PropostaPrograma getProposta(AbstractFichaAvaliacao abstractFicha) throws DAOException{
		PropostaPrograma proposta = getGenericDao().findByPrimaryKey(((FichaAvaliacaoProposta)abstractFicha).getProposta());
		proposta.setIntituicaoEnsino(getDao(PropostaInstituicaoEnsinoDao.class).findPrincipalByProposta(proposta.getId()));
		return proposta;
	}
	
	/**
	 * Responsável por chancelar a ficha de avaliação pelo coordenador de área
	 * 
	 * @param abstractFicha
	 * @throws NegocioException 
	 * @throws DAOException 
	 * @throws Exception 
	 */
	public void chancelarCoordenadorArea(AbstractFichaAvaliacao abstractFicha, boolean exibeMsgValidacao) throws NegocioException, DAOException{
		
		if(!isPreenchimentoConsistente(abstractFicha,exibeMsgValidacao))
			throw new NegocioException("A Ficha de Avaliação está inconsistente.");
		
		if(ValidatorUtil.isNotEmpty(abstractFicha.getPreenchimentoFicha().getDiligenciasAvaliacao())) {
			for(AbstractDiligencia d : abstractFicha.getPreenchimentoFicha().getDiligenciasAvaliacao()) {
				if(d.getDiligencia().isEmProcessoDiligencia()) {
					throw new NegocioException("Não foi possível realizar a homologação da ficha de avaliação, pois ela possui uma ou mais diligências associadas não finalizadas.");
				}
			}
		}
		
		atualizarSituacaoPreenchimento(abstractFicha, TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO);
		if (!abstractFicha.isAvaliacaoPrograma()){
			atualizarSituacaoEntidade(abstractFicha, TipoSituacaoProposta.ANALISADA_AREA_AVALIACAO, TipoEtapa.AVALIACAO);
		} else {
			AvaliacaoPrograma avaliacaoPrograma = getDao(AvaliacaoProgramaDao.class).findByProgramaPeriodo(((FichaAvaliacaoPrograma) abstractFicha).getPrograma().getId(), 
					abstractFicha.getFicha().getEtapa().getPeriodoAvaliacao().getId());
			
			if (ValidatorUtil.isNotEmpty(avaliacaoPrograma.getSituacao()) && avaliacaoPrograma.getSituacao().getTipo().isPendenteAnaliseMerito())
				processadorAvaliacaoPrograma.atualizarSituacao(avaliacaoPrograma, new TipoSituacaoAvaliacaoPrograma(TipoSituacaoAvaliacaoPrograma.ANALISADO_PELA_AREA_AVALIACAO), "");
			else
				throw new NegocioException("A avaliação do programa não apresenta a situação apropriada para ser homologada pela área de avaliação.");
		}
		inativarEntidadeClientela(abstractFicha, TipoEtapa.AVALIACAO);
	}
	
	/**
	 * Responsável por chancelar as fichas de avaliação pelo coordenador de área
	 * 
	 * @param fichasAvaliacao
	 * @throws NegocioException
	 * @throws DAOException 
	 */
	public void chancelarCoordenadorArea(List<AbstractFichaAvaliacao> fichasAvaliacao) throws NegocioException, DAOException{
		List<Long> idsPreenc = new ArrayList<Long>();
		
		for(AbstractFichaAvaliacao abstractFicha : fichasAvaliacao)
			idsPreenc.add(abstractFicha.getPreenchimentoFicha().getId());
		
		Map<Long,SituacaoFichaPreenchida> situacoes = getDao(FichaAvaliacaoPreenchidaDao.class).findSituacaoAtualByPreenchimento(idsPreenc);
		
		Map<FichaAvaliacaoPreenchida, EtapaAvaliacao> etapas = getDao(FichaAvaliacaoDao.class).findEtapaByFichaAvaliacaoPreenchida(idsPreenc);
		Map<FichaAvaliacaoPreenchida,AvaliacaoPrograma> avaliacaoPrograma = null;
		if (fichasAvaliacao.get(0).isAvaliacaoPrograma())
			avaliacaoPrograma = getDao(AvaliacaoProgramaDao.class).findByPreenchimentoFicha(idsPreenc);
		
		for(AbstractFichaAvaliacao abstractFicha : fichasAvaliacao){
			if(!situacoes.containsKey(abstractFicha.getPreenchimentoFicha().getId()))
				throw new NegocioException("Não foi possível encontrar as informações necessárias para chancela de algumas das fichas selecionadas.");
			
			if(!situacoes.get(abstractFicha.getPreenchimentoFicha().getId()).getTipo().isDisponivelConsistente())
				throw new NegocioException("Existem fichas de avaliação que não se encontram em situação adequada para chancela.");
			
			atualizarSituacaoPreenchimento(abstractFicha, TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO);
			if (!abstractFicha.isAvaliacaoPrograma()){
				atualizarSituacaoEntidade(abstractFicha, TipoSituacaoProposta.ANALISADA_AREA_AVALIACAO, TipoEtapa.AVALIACAO);
			} else {
				abstractFicha.getFicha().setEtapa(etapas.get(abstractFicha.getPreenchimentoFicha()));
				
				AvaliacaoPrograma avalPrograma = avaliacaoPrograma.get(abstractFicha.getPreenchimentoFicha());
				if (ValidatorUtil.isNotEmpty(avalPrograma.getSituacao()) && avalPrograma.getSituacao().getTipo().isPendenteAnaliseMerito())
					processadorAvaliacaoPrograma.atualizarSituacao(avaliacaoPrograma.get(abstractFicha.getPreenchimentoFicha()), 
							new TipoSituacaoAvaliacaoPrograma(TipoSituacaoAvaliacaoPrograma.ANALISADO_PELA_AREA_AVALIACAO), "");
				else
					throw new NegocioException("A avaliação do programa '"+((FichaAvaliacaoPrograma) abstractFicha).getPrograma().getDescricao()+"' não apresenta a situação apropriada para ser homologada pela área de avaliação.");
			}
			inativarEntidadeClientela(abstractFicha, TipoEtapa.AVALIACAO);
		}
	}
	
	/**
	 * Responsável por chancelar a ficha de avaliação de programa pelo coordenador de área, 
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
		inseriRelatorioAvaliacao(etapa.getPeriodoAvaliacao(), etapa.getTipoEtapa(), fichaArea.getArea(), relatorio);
		chancelarCoordenadorArea(ficha,exibeMsgValidacao);
	}

	/**
	 * Responsável por chancelar as fichas de avaliação de programa pelo coordenador de área, 
	 * em casos onde esses são os ultimos programas avaliados. Faz-se necessário o anexo do relatório de avaliação da área
	 * 
	 * @param fichasAvaliacao
	 * @throws NegocioException
	 * @throws DAOException 
	 */
	public void chancelarAvaliacaoPrograma(List<AbstractFichaAvaliacao> fichasAvaliacao, Arquivo relatorio) throws NegocioException, DAOException{
		
		List<Long> idsPreenc = new ArrayList<Long>();
		for(AbstractFichaAvaliacao abstractFicha : fichasAvaliacao)
			idsPreenc.add(abstractFicha.getPreenchimentoFicha().getId());
			
		Map<FichaAvaliacaoPreenchida, EtapaAvaliacao> etapas = getDao(FichaAvaliacaoDao.class).findEtapaByFichaAvaliacaoPreenchida(idsPreenc);
		Map<FichaAvaliacaoPreenchida, FichaAreaAvaliacao> fichasArea = getDao(FichaAvaliacaoPreenchidaDao.class).findFichaAreaAvaliacaoByFichaAvaliacaoPreenchida(idsPreenc);
		
		PeriodoAvaliacao periodo = etapas.values().iterator().next().getPeriodoAvaliacao();
		TipoEtapa tpEtapa = etapas.values().iterator().next().getTipoEtapa();
		AreaAvaliacao area = fichasArea.values().iterator().next().getArea();
		for (EtapaAvaliacao etapa : etapas.values()){
			if (!etapa.getPeriodoAvaliacao().equals(periodo))
				throw new NegocioException("A homologação da avaliação de programas só pode ser feita para fichas de mesmo período de avaliação.");
			
			if (!tpEtapa.equals(etapa.getTipoEtapa()))
				throw new NegocioException("A homologação da avaliação de programas só pode ser feita para fichas na mesmo etapa da avaliação.");
		}
		for (FichaAreaAvaliacao fichaArea : fichasArea.values())
			if (!area.equals(fichaArea.getArea()))
				throw new NegocioException("A homologação da avaliação de programas só pode ser feita para fichas de mesma área.");
		
		validaNecessidadeRelatorio(periodo, area, fichasAvaliacao);
		inseriRelatorioAvaliacao(periodo, tpEtapa, area, relatorio);
		chancelarCoordenadorArea(fichasAvaliacao);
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
		
		boolean existePendencia = getDao(FichaAvaliacaoProgramaDao.class).existePendenteChancelaCoordenadorArea(periodoAvaliacao.getId(), 
				areaAvaliacao.getId(), idsPrograma);
		
		if (existePendencia)
			throw new NegocioException("Ainda existem programas pendentes de homologação. O relatório só poderá ser anexado ao fim da avaliação.");
		
	}
	
	/**
	 * Responsável por chancelar a ficha de avaliação pelo coordenador de área
	 * 
	 * @param abstractFicha
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void salvarCTC(AbstractFichaAvaliacao abstractFicha) throws NegocioException, DAOException{
		verificaPermissaoPreenchimentoCTC(abstractFicha);
		validaDataHomologacao(abstractFicha);
		
		if (abstractFicha.isAvaliacaoPrograma()){
			
			Map<Long,Long> mapaGrauCurso = ((FichaAvaliacaoPrograma) abstractFicha).getPrograma().mapCursosGrauId();
			if(abstractFicha.getPrograma().getModalidade().isAcademica() && (abstractFicha.getPreenchimentoFicha().getNotaCtc() != 3 
					|| !mapaGrauCurso.containsKey(GrauAcademico.MESTRADO_ACADEMICO) || !mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO))) {
				
				((FichaAvaliacaoPrograma) abstractFicha).setDesmembramentoCursoCtc(false);
			} else if(abstractFicha.getPrograma().getModalidade().isProfissional() && (abstractFicha.getPreenchimentoFicha().getNotaCtc() != 3 
					|| !mapaGrauCurso.containsKey(GrauAcademico.MESTRADO_PROFISSIONAL) || !mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO_PROFISSIONAL))) {
				
				((FichaAvaliacaoPrograma) abstractFicha).setDesmembramentoCursoCtc(false);
			}else if ((mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO_PROFISSIONAL) || mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO))&&
					abstractFicha.getPreenchimentoFicha().getNotaCtc() <= 3){
				((FichaAvaliacaoPrograma) abstractFicha).setDesmembramentoCursoCtc(true);
			}
			
		}
		
		saveOrUpdate(abstractFicha);

		setTransientesNull(abstractFicha);
		saveOrUpdate(abstractFicha.getPreenchimentoFicha());
	}
	
	
	public void validaDataHomologacao(AbstractFichaAvaliacao abstractFicha) throws NegocioException {
		
		if(abstractFicha instanceof FichaAvaliacaoProposta) {
			Date dataHomologacao = ((FichaAvaliacaoProposta)abstractFicha).getDataHomologacao();
			
			if (CalendarUtil.isPosteriorDataAtual(dataHomologacao) || CalendarUtil.isAnteriorDataAtual(dataHomologacao)) {
				throw new NegocioException("Data de homologação diferente da data atual.");
			}
		}
	}
	
	public void validarDiligenciaEmAndamento(AbstractFichaAvaliacao abstractFicha) throws NegocioException {
		Diligencia diligencia = getDao(DiligenciaDao.class).findDiligenciaAtualFichaAvaliacaoProposta(abstractFicha.getId());
		if(abstractFicha instanceof FichaAvaliacaoProposta && diligencia != null && diligencia.getStatusDiligencia() == Diligencia.EM_PROCESSO_DILIGENCIA) {
			throw new NegocioException("Não é possível homologar a ficha pois a Proposta possui diligência em andamento");
		}
	}	
	
	/**
	 * Responsável por chancelar a ficha de avaliação pelo coordenador de área
	 * 
	 * @param abstractFicha
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void homologarCTC(AbstractFichaAvaliacao abstractFicha) throws NegocioException, DAOException{
		if (abstractFicha.isAvaliacaoPrograma() && !abstractFicha.isPossuiDoutorado() && abstractFicha.getPreenchimentoFicha().getNotaCtc() > 5)
			throw new NegocioException("Para Programas que não possuem Doutorado a nota máxima permitida é 5.");
			
		salvarCTC(abstractFicha);
		validaDataHomologacao(abstractFicha);
		
		atualizarSituacaoPreenchimento(abstractFicha, TipoSituacaoFichaPreenchida.HOMOLOGADA_CTC);
		
		if(!abstractFicha.isAvaliacaoPrograma())
			atualizarSituacaoEntidade(abstractFicha, TipoSituacaoProposta.ANALISADA_CTC, TipoEtapa.HOMOLOGACAO_CTC);
		else {
			AvaliacaoPrograma avaliacaoPrograma = getDao(AvaliacaoProgramaDao.class).findByProgramaPeriodo(((FichaAvaliacaoPrograma) abstractFicha).getPrograma().getId(), 
					abstractFicha.getFicha().getEtapa().getPeriodoAvaliacao().getId());
			
			processadorAvaliacaoPrograma.atualizarSituacao(avaliacaoPrograma, new TipoSituacaoAvaliacaoPrograma(TipoSituacaoAvaliacaoPrograma.HOMOLOGADO_PELO_CTC), 
					abstractFicha.getPreenchimentoFicha().getJustificativaCtc());
		}
		
		inativarEntidadeClientela(abstractFicha, TipoEtapa.HOMOLOGACAO_CTC);
	}
	
	/**
	 * Método responsável por verificar a permissão de preenchimento de ficha
	 * 
	 * @param abstractFicha
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public synchronized void verificaPermissaoPreenchimento(AbstractFichaAvaliacao abstractFicha) throws DAOException, NegocioException{
		
		EntidadeAvaliativa entidade = recuperaEntidadeValida(abstractFicha);	
		
		SituacaoFichaPreenchida situacaoAtual = getDao(FichaAvaliacaoPreenchidaDao.class).findSituacaoAtual(abstractFicha.getPreenchimentoFicha().getId());
		
		if(ValidatorUtil.isNotEmpty(situacaoAtual) && (situacaoAtual.getTipo().isDisponivel() || situacaoAtual.getTipo().isNaoPreenchida())) {
			atualizarSituacaoPreenchimento(abstractFicha, TipoSituacaoFichaPreenchida.EM_USO);
			return;
		} else if(ValidatorUtil.isNotEmpty(situacaoAtual) && situacaoAtual.getTipo().isEmUso()) {
			
			ContextoRelacionamento consultor = getDao(ContextoRelacionamentoDao.class)
					.findByPessoaContextoAvaliacao(getUsuarioLogado().getId(),entidade.getContextoAvaliacao().getId());
			
			if (ValidatorUtil.isEmpty(consultor))
				throw new NegocioException("O usuário logado não é membro da comissão de avaliação do programa.");
			
			if(ValidatorUtil.isNotEmpty(situacaoAtual.getIp()) && situacaoAtual.getIp().endsWith("LUPA)")) {
				abstractFicha.getPreenchimentoFicha().setHistorico(getDao(FichaAvaliacaoPreenchidaDao.class).findHistorico(abstractFicha.getPreenchimentoFicha().getId()));
				boolean isMesmoConsultor = false;
				SituacaoFichaPreenchida situacaoAtualSemRegistroLupa = null;
				
				Iterator<SituacaoFichaPreenchida> it = abstractFicha.getPreenchimentoFicha().getHistorico().iterator();
				while(it.hasNext()) {
					SituacaoFichaPreenchida situacao = it.next(); 
					if(ValidatorUtil.isNotEmpty(situacao.getIp()) && !situacao.getIp().endsWith("LUPA)") || (ValidatorUtil.isEmpty(situacao.getIp()))) {
						situacaoAtualSemRegistroLupa = situacao;
						if(!situacao.getConsultor().equals(consultor.getRelacionamento())) {
							isMesmoConsultor = false;
							break;
						}
						isMesmoConsultor = true;
						break;
					}
				}
				
				if(!isMesmoConsultor && situacaoAtualSemRegistroLupa != null) {
					situacaoAtual.setConsultor(getGenericDao().findByPrimaryKey(situacaoAtualSemRegistroLupa.getConsultor()));
					throw new NegocioException("Não é possível selecionar esta ficha pois o consultor(a) " + 
							situacaoAtual.getConsultor().getPessoa().getNmPessoa() + " está utilizando-a.");
				}
					
			} else if(!situacaoAtual.getConsultor().equals(consultor.getRelacionamento())) {
				
				situacaoAtual.setConsultor(getGenericDao().findByPrimaryKey(situacaoAtual.getConsultor()));
				throw new NegocioException("Não é possível selecionar esta ficha pois o consultor(a) " + 
						situacaoAtual.getConsultor().getPessoa().getNmPessoa() + " está utilizando-a.");
			} else {
				genericDao.clearSession();
				update(situacaoAtual);
				abstractFicha.getPreenchimentoFicha().setSituacao(situacaoAtual);
				return;
			}
			
		} else if (ValidatorUtil.isNotEmpty(situacaoAtual) && situacaoAtual.getTipo().isChanceladaAvaliacao())
			throw new NegocioException("O preenchimento da ficha já foi chancelado pelo coordenador(a) de área.");
		
		if(ValidatorUtil.isNotEmpty(situacaoAtual)){
			abstractFicha.getPreenchimentoFicha().setSituacao(situacaoAtual);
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
		
		if (abstractFicha.isAvaliacaoCursosNovos()) {
			if(ValidatorUtil.isNotEmpty(abstractFicha.getPreenchimentoFicha().getReconsideracao())) 
				entidade = getDao(EntidadeAvaliativaPropostaDao.class)
					.findUltimaReconsideracao(((FichaAvaliacaoProposta) abstractFicha).getProposta().getId(), true);
			else
				entidade = getDao(EntidadeAvaliativaPropostaDao.class)
					.findUltimaAnalise(((FichaAvaliacaoProposta) abstractFicha).getProposta().getId(), true);
		}else if (abstractFicha.isAvaliacaoMinterDinter()) {
			if(ValidatorUtil.isNotEmpty(abstractFicha.getPreenchimentoFicha().getReconsideracao()))
				entidade = getDao(EntidadeAvaliativaMinterDinterDao.class)
					.findUltimaReconsideracao(((FichaAvaliacaoMinterDinter) abstractFicha).getProposta().getId(), true);
			else
				entidade = getDao(EntidadeAvaliativaMinterDinterDao.class)
					.findUltimaAnalise(((FichaAvaliacaoMinterDinter) abstractFicha).getProposta().getId(), true);
			
		} else if (abstractFicha.isAvaliacaoPrograma()){
			FichaAvaliacao ficha = getGenericDao().findByPrimaryKey(abstractFicha.getFicha());
			if(ValidatorUtil.isNotEmpty(abstractFicha.getPreenchimentoFicha().getReconsideracao())) {
				entidade = getDao(EntidadeAvaliativaProgramaDao.class)
					.findUltimaReconsideracao(((FichaAvaliacaoPrograma) abstractFicha).getPrograma().getId(), ficha.getEtapa().getPeriodoAvaliacao().getId(), true);	
			}else {
			entidade = getDao(EntidadeAvaliativaProgramaDao.class)
				.findUltimaAnalise(((FichaAvaliacaoPrograma) abstractFicha).getPrograma().getId(), ficha.getEtapa().getPeriodoAvaliacao().getId(), true);
			}
		}
		
		if (ValidatorUtil.isNotEmpty(entidade)){
			if (entidade.getContextoAvaliacao().getDataFinal().before(new Date()))
				throw new NegocioException("O prazo de avaliação da proposta expirou.");
		} else 
			throw new NegocioException("A proposta não se encontra disponível para avaliação da comissão.");
		return entidade;
	}
	
	public synchronized void verificaPermissaoPreenchimentoCTC(AbstractFichaAvaliacao abstractFicha) throws DAOException, NegocioException{
		setTransientesNull(abstractFicha);
		
		RelacionamentoPessoa consultor = getDao(ContextoRelacionamentoDao.class).findConsultor(getUsuarioLogado().getId());
		
		SituacaoFichaPreenchida situacaoAtual = getDao(FichaAvaliacaoPreenchidaDao.class).findSituacaoAtual(abstractFicha.getPreenchimentoFicha().getId());
		
		validarDiligenciaEmAndamento(abstractFicha);
		
		if(ValidatorUtil.isNotEmpty(situacaoAtual) && situacaoAtual.getTipo().isDisponivel())
			atualizarSituacaoPreenchimento(abstractFicha, TipoSituacaoFichaPreenchida.EM_USO);
		else if(ValidatorUtil.isNotEmpty(situacaoAtual) && situacaoAtual.getTipo().isEmUso() 
				&& !situacaoAtual.getConsultor().equals(consultor) && (ValidatorUtil.isEmpty(situacaoAtual.getIp()) || !situacaoAtual.getIp().endsWith("LUPA)"))) {
			situacaoAtual.setConsultor(getGenericDao().findByPrimaryKey(situacaoAtual.getConsultor()));
			
			throw new NegocioException("Não é possível selecionar esta ficha pois o consultor(a) " + 
					situacaoAtual.getConsultor().getPessoa().getNmPessoa() + " está utilizando-a.");
		}else if(ValidatorUtil.isNotEmpty(situacaoAtual.getIp()) && situacaoAtual.getIp().endsWith("LUPA)")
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
				
		} 
		
		if(ValidatorUtil.isNotEmpty(situacaoAtual)){
			abstractFicha.getPreenchimentoFicha().setSituacao(situacaoAtual);
		}
	}
	
	/**
	 * Responsável por remover uma proposta de uma clientela
	 * 
	 * @param abstractFicha
	 * @param tipoEtapa
	 * @throws DAOException
	 */
	public void inativarEntidadeClientela(AbstractFichaAvaliacao abstractFicha, long tipoEtapa) throws DAOException{
		if(abstractFicha instanceof FichaAvaliacaoProposta)
			processadorClientela.inativarPropostaClientela(((FichaAvaliacaoProposta)abstractFicha).getProposta(), tipoEtapa);
		else if(abstractFicha instanceof FichaAvaliacaoMinterDinter)
			processadorClientelaMinterDinter.inativarPropostaClientela(((FichaAvaliacaoMinterDinter)abstractFicha).getProposta(), tipoEtapa);
		else if(abstractFicha instanceof FichaAvaliacaoPrograma)
			processadorClientelaPrograma.inativarProgramaClientela(((FichaAvaliacaoPrograma)abstractFicha).getPrograma(), 
					abstractFicha.getFicha().getEtapa().getPeriodoAvaliacao().getId(), tipoEtapa);
	}
	
	public void registrarVisualizacaoLupa(AbstractFichaAvaliacao abstractFicha) throws DAOException {		
			SituacaoFichaPreenchida situacao = new SituacaoFichaPreenchida();
			situacao.setPreenchimentoFicha(abstractFicha.getPreenchimentoFicha());
			situacao.setTipo(getGenericDao().findByPrimaryKey(TipoSituacaoFichaPreenchida.class, abstractFicha.getPreenchimentoFicha().getSituacao().getTipo().getId()));
			situacao.setDataSituacao(new Date());
			situacao.setIp(getUsuarioLogado().getRegistroEntrada().getIp() + " (ACESSO VIA LUPA)");
			
			long idPessoa = (getUsuarioLogado() == null ? getUsuarioPublico().getId() : getUsuarioLogado().getId());
			RelacionamentoPessoa relConsultor = getDao(ContextoRelacionamentoDao.class).findConsultor(idPessoa);
			
			if(relConsultor == null){
				relConsultor = getDao(RelacionamentoPessoaDao.class).findPrimeiroRelByPessoa(idPessoa);
				if (ValidatorUtil.isEmpty(relConsultor)){
					relConsultor = getDao(FichaAvaliacaoPreenchidaDao.class).findSituacaoAtual(abstractFicha.getPreenchimentoFicha().getId()).getConsultor();
				}
			}
			
			situacao.setConsultor(relConsultor);
			
			getGenericDao().detach(situacao.getPreenchimentoFicha());
			getGenericDao().detach(situacao.getPreenchimentoFicha().getReconsideracao());
			
			save(situacao);
			abstractFicha.getPreenchimentoFicha().setSituacao(situacao);
			getGenericDao().updateField(FichaAvaliacaoPreenchida.class, abstractFicha.getPreenchimentoFicha().getId(), "situacao.id", situacao.getId());
	}
	
	public void notificarUsuario(AbstractFichaAvaliacao ficha, boolean isHomologacao) throws IOException {
		
		String email = getUsuarioLogado().getEmail();
		String texto = isHomologacao ? "homologada com sucesso." : "salva com sucesso.";
		String desmembramentoCurso = "";
		boolean isExibiDesmembramentoCursoCTCPreenchimento = ficha.getPreenchimentoFicha().getNotaCtc() == 3 
				&& (((FichaAvaliacaoPrograma) ficha).getPrograma().mapCursosGrauId().containsKey(GrauAcademico.MESTRADO_ACADEMICO)
						&& ((FichaAvaliacaoPrograma) ficha).getPrograma().mapCursosGrauId().containsKey(GrauAcademico.DOUTORADO));
		
		if(isExibiDesmembramentoCursoCTCPreenchimento)
			desmembramentoCurso = ((FichaAvaliacaoPrograma) ficha).isDesmembramentoCursoCtc()? "Sim" : "Não";

		boolean primeiroParecerPreenchido = ficha.getPreenchimentoFicha().getParecerPrimeiroRelator().getNotaMestrado() > 0 ||
				ficha.getPreenchimentoFicha().getParecerPrimeiroRelator().getTexto() != null &&
						!Objects.equals(ficha.getPreenchimentoFicha().getParecerPrimeiroRelator().getTexto(), "");

		boolean segundoParecerPreenchido = ficha.getPreenchimentoFicha().getParecerSegundoRelator().getNotaMestrado() > 0 ||
				ficha.getPreenchimentoFicha().getParecerSegundoRelator().getTexto() != null &&
						!Objects.equals(ficha.getPreenchimentoFicha().getParecerSegundoRelator().getTexto(), "");
		
		String conteudo = "Prezado(a) Relator(a),<br><br>" +
				"A ficha de avaliação de programa com os seguintes dados foi " + texto +
				"<br><br>" +
				"Instituição de Ensino: <b>" + ficha.getInstituicaoEnsino() + "</b><br>" +
				"Programa: <b>" + ficha.getNomePrograma() + "</b><br>" +
				"Modalidade: <b>" + ficha.getModalidade() + "</b><br>" +
				"Área de Avaliação: <b>" + ficha.getAreaAvaliacao() + "</b><br>" +
				"Área Básica: <b>" + ficha.getPrograma().getAreaConhecimento().getNome() + "</b><br>" +
				"Período de Avaliação: <b>" + ficha.getFicha().getEtapa().getPeriodoAvaliacao().getNmPeriodoAvaliacao() + "</b><br>" +
				"<br>";

		if (Objects.equals(getUsuarioLogado().getPessoaFisica().getId(),
				ficha.getPreenchimentoFicha().getParecerPrimeiroRelator().getPessoa()) &&
				primeiroParecerPreenchido) {
			conteudo += "Parecer do Primeiro Relator: <br>" +
					"Nota: <b>" + ficha.getPreenchimentoFicha().getParecerPrimeiroRelator().getNotaMestrado() + "</b><br>" +
					"Justificativa: <b>" + ficha.getPreenchimentoFicha().getParecerPrimeiroRelator().getTexto() + "</b><br>" +
					"<br>";
		}

		if (Objects.equals(getUsuarioLogado().getPessoaFisica().getId(),
				ficha.getPreenchimentoFicha().getParecerSegundoRelator().getPessoa()) &&
				segundoParecerPreenchido) {
			conteudo += "Parecer do Segundo Relator: <br>" +
					"Nota: <b>" + ficha.getPreenchimentoFicha().getParecerSegundoRelator().getNotaMestrado() + "</b><br>" +
					"Justificativa: <b>" + ficha.getPreenchimentoFicha().getParecerSegundoRelator().getTexto() + "</b><br>" +
					"<br>";
		}

		if (isHomologacao &&
				Objects.equals(getUsuarioLogado().getPessoaFisica().getId(),
						ficha.getPreenchimentoFicha().getPessoaRelator().getId())) {
			conteudo += "Parecer Final: <br>" +
					"Nota: <b>" + ficha.getPreenchimentoFicha().getNotaCtc() + "</b><br>" +
					"Justificativa: <b>" + ficha.getPreenchimentoFicha().getJustificativaCtc() + "</b><br>" +
					"<br>";
		}
		
		if(isExibiDesmembramentoCursoCTCPreenchimento)
			conteudo += "Descredenciar curso de doutorado? <b>" + desmembramentoCurso;

		enviarEmail(email, "Avaliação de Programas", conteudo);
	}
	
	public PessoaFisica recuperarConsultorUltimaAlteracao(String identificadorUsuarioUltimaAlteracao) throws Exception {
		PessoaFisica pessoaFisica = new PessoaFisica();
		
		pessoaFisica = getDao(PessoaDao.class).findPessoaByIdentificadorRegistrado(identificadorUsuarioUltimaAlteracao,1);
		
		return pessoaFisica;
	}

}