package br.gov.capes.sucupira.avaliacao.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.ActionEvent;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.avaliacao.dao.ContextoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.ContextoRelacionamentoDao;
import br.gov.capes.sucupira.avaliacao.dao.DiligenciaPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPreencMetadadoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPreenchidaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaPreenchidaQualidadeDao;
import br.gov.capes.sucupira.avaliacao.dao.ReconsideracaoDao;
import br.gov.capes.sucupira.avaliacao.dao.ReconsideracaoDocumentoDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.ContextoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.Diligencia;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreencMetadado;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.FichaPreencItemQuesito;
import br.gov.capes.sucupira.avaliacao.dominio.FichaPreenchidaQuesito;
import br.gov.capes.sucupira.avaliacao.dominio.Reconsideracao;
import br.gov.capes.sucupira.avaliacao.dominio.ReconsideracaoDocumento;
import br.gov.capes.sucupira.avaliacao.dominio.SubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.helper.ParecerCtcHelper;
import br.gov.capes.sucupira.avaliacao.helper.ParecerDto;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorPreenchimentoFicha;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorPreenchimentoFichaReconsideracao;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametroAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametrosGeraisAvaliacao;
import br.gov.capes.sucupira.gestaoppg.jsf.ArvoreAreaConhecimento;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;

/**
 * Bean responsável pelas ações de homologar preenchimento de reconsideração
 * 
 * @author Taeko Elias
 *
 */
@Named
@SessionScoped
public class HomologarPreenchimentoReconsideracaoMBean extends
		AbstractPreenchimentoFichaMBean implements ConsultadorReconsideracao {

	private static final long serialVersionUID = -6766978950298344405L;

	private static final int SEM_RESTRICOES = 1;
	
	private static final int MUDANCA_AREA = 2;
	
	private static final int DILIGENCIA = 3;
	
	private static final String FORM = "/avaliacao/reconsideracao/formReconsideracaoHomologacaoCTC";
	
	private static final String TRANSACAO_CURSOS_NOVOS = "cursosNovos_fichaReconsideracao_homologar";
	
	private static final String TRANSACAO_PROGRAMAS = "avaliacaoPrograma_fichaReconsideracaoCTC_homologar";
	
	private static final String TRANSACAO_PCI = "avaliacaoPci_fichaReconsideracaoCTC_homologar";
	
	/** Responsável pelas validações de regra de negócio referente preenchimento de ficha
	 * de reconsideração */
	@EJB
	private ProcessadorPreenchimentoFichaReconsideracao processador;
	
	/** Responsável pelas validações de regra de negócio de preenchimento de ficha */
	@EJB
	private ProcessadorPreenchimentoFicha processadorFicha;
	
	/** Responsávelo pelas consultas de projeto de reconsideração */
	@Inject
	private ConsultadorReconsideracaoMBean consultador;
	
	/** Responsável pelas ações de árvore de conhecimento */
	@Inject
	private ArvoreAreaConhecimento arvore;
	
	/** Responsável pelas operações referentes à diligência */
	@Inject
	private DiligenciaPropostaMBean diligenciaProposta;
	
	/** Representa a área de conhecimento */
	private AreaConhecimento area;
	
	/** Indica a data de homologação da diligência */
	private Date dataHomologacao;
	
	/** Indica recomendação */
	private int recomendacao;
	
	private ParecerDto primeiroParecer;
	
	private ParecerDto segundoParecer;
	
	private ParecerDto finalParecer;
	
	private ParecerDto primeiroParecerBase;
	
	private ParecerDto segundoParecerBase;
	
	private String parecerAvaliacao;
	
	private boolean interrompeSalvamentoAutomatico;
	/** variavel responsável por fazer o controle do fluxo de reconsideração e homologação da reconsideração */
	private int homologarReconsideracao;
	
	/**
	 * Construtor padrão
	 */
	public HomologarPreenchimentoReconsideracaoMBean() {
		reset();
	}
	
	private void reset(){
		obj = null;
		area = new AreaConhecimento();
		dataHomologacao = CalendarUtil.descartarHoras(new Date());
		primeiroParecer = new ParecerDto(ParecerCtcHelper.ORDEM_PRIMEIRO_PARECER);
		primeiroParecer.setParecerFinal(false);
		segundoParecer = new ParecerDto(ParecerCtcHelper.ORDEM_SEGUNDO_PARECER);
		segundoParecer.setParecerFinal(false);
		finalParecer = new ParecerDto(ParecerCtcHelper.ORDEM_PARECER_FINAL);
		finalParecer.setParecerFinal(true);
	}
	
	/**
	 * Responsável por configurar os parâmetros e iniciar a consulta de cursos novos
	 * @return
	 * @throws Exception 
	 */
	public String iniciarConsultaCursosNovos() throws Exception{
		return iniciarConsulta(new FichaAvaliacaoProposta());
	}
	
	/**
	 * Responsável por configurar os parâmetros e iniciar a consulta de avaliação de programas
	 * @return
	 * @throws Exception 
	 */
	public String iniciarConsultaAvaliacaoProgramas() throws Exception{
		return iniciarConsulta(new FichaAvaliacaoPrograma());
	}
	
	public String iniciarConsultaMinterDinter() throws Exception{
		return iniciarConsulta(new FichaAvaliacaoMinterDinter());
	}
	
	/**
	 * Responsável por configurar os parâmetros e iniciar a consulta
	 * 24/01/25 - Redmine 68552 - Variavel para fazer o controle do fluxo de chamada da consulta.
	 *	Usuário com perfil de consultor e relator, deve ser passado true, para usuário somente com perfil de consultor deve ser passado false.
	 * 
	 * @return
	 * @throws Exception 
	 */
	private String iniciarConsulta(AbstractFichaAvaliacao abstractFicha) throws Exception{
		reset();
		
		obj = abstractFicha;
		
		consultador.setObj(obj);
		consultador.reset();
		consultador.setConsultador(this);
		consultador.setDescricao("Fichas de Reconsideração da Avaliação");
		consultador.setBloqueioSelecionar(true);
		consultador.setConsiderarValidadeClientela(false);
		
		consultador.setDisabledTipo(true);
		consultador.setCheckTipo(true);
		
		consultador.setExibirSituacaoFicha(true);
		consultador.getListaSituacoesFicha().add(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO, TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO_DESC));
		consultador.getListaSituacoesFicha().add(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.HOMOLOGADA_CTC, TipoSituacaoFichaPreenchida.HOMOLOGADA_CTC_DESC));
		consultador.setExibirSituacao(true);
		
		List<SelectItem> situacoes = new ArrayList<SelectItem>();

		if(isAvaliacaoCursosNovos()){
			consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS));
			consultador.getListaSituacoes().add(TipoSituacaoProposta.PENDENTE_ANALISE_RECONSIDERACAO_CTC);
			consultador.getListaSituacoes().add(TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_CTC);
			situacoes.add(new SelectItem(TipoSituacaoProposta.PENDENTE_ANALISE_RECONSIDERACAO_CTC, TipoSituacaoProposta.PENDENTE_ANALISE_RECONSIDERACAO_CTC_DESC));
			situacoes.add(new SelectItem(TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_CTC, TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_CTC_DESC));
		} else if (isAvaliacaoPrograma()){
			consultador.setExibirPaginacao(true);
			consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS));
			consultador.getListaSituacoes().add(TipoSituacaoAvaliacaoPrograma.PENDENTE_HOMOLOGACAO_CTC_RECONSIDERACAO);
			consultador.getListaSituacoes().add(TipoSituacaoAvaliacaoPrograma.HOMOLOGADO_PELO_CTC_RECONSIDERACAO);
			situacoes.add(new SelectItem(TipoSituacaoAvaliacaoPrograma.PENDENTE_HOMOLOGACAO_CTC_RECONSIDERACAO, TipoSituacaoAvaliacaoPrograma.PENDENTE_HOMOLOGACAO_CTC_RECONSIDERACAO_DESC));
			situacoes.add(new SelectItem(TipoSituacaoAvaliacaoPrograma.HOMOLOGADO_PELO_CTC_RECONSIDERACAO, TipoSituacaoAvaliacaoPrograma.HOMOLOGADO_PELO_CTC_RECONSIDERACAO_DESC));
		} else if (isAvaliacaoMinterDinter()){
			consultador.setExibirPaginacao(true);
			consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER));
			//30/01/25 - Adicionando as situações das propostas que devem aparecer na listagem.
			consultador.getListaSituacoes().add(TipoSituacaoProjeto.PENDENTE_ANALISE_RECONSIDERACAO_CTC);
			consultador.getListaSituacoes().add(TipoSituacaoProjeto.RECONSIDERACAO_ANALISADA_CTC);
			consultador.getListaSituacoesFicha().clear();
			consultador.getListaSituacoesFicha().add(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO, TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO_DESC));
			//28/01/25 - Novo tipo
			consultador.getListaSituacoesFicha().add(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.HOMOLOGADA_CTC, TipoSituacaoFichaPreenchida.HOMOLOGADA_CTC_DESC));
			
			//28/01/25 - Variavel habilitarRelator, criada para fazer o controle da consulta, será passado false nesse contexto, para que a consulta considere todos os registros
			//do banco, e não apenas os dados de relator.
			consultador.setHabilitarRelator(false);	
			
			//28/01/25 - Controlar o registro de exibição no link de homologar e também o tipo da etapa, fluxo pode ser de reconsideração ou homologação da reconsideração.
			String fluxoHomogarReconsideracao = getParameter("homologarReconsideracao");
			if(ValidatorUtil.isNotEmpty(fluxoHomogarReconsideracao) && fluxoHomogarReconsideracao.equals("6")) {
				consultador.getEtapa().setId(TipoEtapa.HOMOLOGACAO_RECONSIDERACAO);
			}
			consultador.setHomologacaoCTC(isModuloCTC());
			
		} 

		consultador.setComboSituacaoAvaliacao(situacoes);

		return consultador.consultar();
	}
	
	/**
	 * Responsável por redirecionar para a página de listagem de avaliação de cursos novos
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String listarAvaliacaoCursosNovos() throws Exception{
		return listarAvaliacao(new FichaAvaliacaoProposta());
	}
	
	/**
	 * Responsável por redirecionar para a página de listagem de avaliação de cursos novos
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String listarAvaliacaoProgramas() throws Exception{
		return listarAvaliacao(new FichaAvaliacaoPrograma());
	}
	
	public String listarMinterDinter() throws Exception{
		return listarAvaliacao(new FichaAvaliacaoMinterDinter());
	}
	
	private String listarAvaliacao(AbstractFichaAvaliacao abstractFicha) throws Exception{
		reset();
		
		obj = abstractFicha;
		
		checarTransacao();
		
		setInfoConsultador();
		
		return consultador.consultar();
	}
	
	/**
	 * Preenche as informações no consultador das reconsiderações
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 */
	private void setInfoConsultador() throws DAOException, ConfiguracaoAmbienteException{
		consultador.reset();
		consultador.setHomologacaoCTC(true);
		consultador.setObj(obj);
		consultador.setConsultador(this);
		consultador.setDescricao("Fichas de Reconsideração da Avaliação");
		consultador.setBloqueioSelecionar(false);
		consultador.setConsiderarValidadeClientela(true);
		
		consultador.setDisabledTipo(true);
		consultador.setCheckTipo(true);
		
		consultador.setExibirSituacaoFicha(true);
		consultador.setDisableSituacaoFicha(true);
		consultador.setCheckSituacaoFicha(true);
		consultador.setSituacaoFicha(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO, TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO_DESC));
		consultador.getListaSituacoesFicha().add(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO, TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO_DESC));
		
		consultador.setExibirSituacao(true);
		consultador.setDisableSituacao(true);
		consultador.setCheckSituacao(true);
		
		//28/01/25 - Teste para controlar o registro de exibição no link de homologar.
		if(isRelatorHomologacaoReconsideracao()) {
			consultador.setHabilitarRelator(true);	
			consultador.getEtapa().setId(TipoEtapa.HOMOLOGACAO_RECONSIDERACAO);
		}


		List<SelectItem> situacoes = new ArrayList<SelectItem>();

		if(isAvaliacaoPrograma()){
			consultador.setExibirNumeroAno(false);
			consultador.setExibirPaginacao(true);
			consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS));
			consultador.setSituacao(TipoSituacaoAvaliacaoPrograma.PENDENTE_HOMOLOGACAO_CTC_RECONSIDERACAO);
			consultador.getListaSituacoes().add(TipoSituacaoAvaliacaoPrograma.PENDENTE_HOMOLOGACAO_CTC_RECONSIDERACAO);
			situacoes.add(new SelectItem(TipoSituacaoAvaliacaoPrograma.PENDENTE_HOMOLOGACAO_CTC_RECONSIDERACAO, TipoSituacaoAvaliacaoPrograma.PENDENTE_HOMOLOGACAO_CTC_RECONSIDERACAO_DESC));
		}else if(isAvaliacaoCursosNovos()){
			consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS));
			consultador.setSituacao(TipoSituacaoProposta.PENDENTE_ANALISE_RECONSIDERACAO_CTC);
			consultador.getListaSituacoes().add(TipoSituacaoProposta.PENDENTE_ANALISE_RECONSIDERACAO_CTC);
			situacoes.add(new SelectItem(TipoSituacaoProposta.PENDENTE_ANALISE_RECONSIDERACAO_CTC, TipoSituacaoProposta.PENDENTE_ANALISE_RECONSIDERACAO_CTC_DESC));
		} else if(isAvaliacaoMinterDinter()) {
			consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER));
			consultador.setSituacao(TipoSituacaoProjeto.PENDENTE_ANALISE_RECONSIDERACAO_CTC);
			consultador.getListaSituacoes().add(TipoSituacaoProjeto.PENDENTE_ANALISE_RECONSIDERACAO_CTC);
			situacoes.add(new SelectItem(TipoSituacaoProjeto.PENDENTE_ANALISE_RECONSIDERACAO_CTC, TipoSituacaoProjeto.PENDENTE_ANALISE_RECONSIDERACAO_CTC_DESC));
		}
		
		consultador.setComboSituacaoAvaliacao(situacoes);
	}

	@Override
	public String selecionar(Reconsideracao reconsideracao) throws ConfiguracaoAmbienteException, Exception {
		return null;
	}

	@Override
	public String selecionarFicha(AbstractFichaAvaliacao ficha) throws ConfiguracaoAmbienteException, Exception {

		reset();
		iniciarOperacao();
		
		carregaDadosFichaAreaAvaliacao(ficha);
		
		try {
			if(obj.getPreenchimentoFicha().isInUsoFichaCtc() && !obj.getPreenchimentoFicha().getDsUsuarioUltimaAlteracao().equals(getUsuarioLogado().getLogin())) {
				PessoaFisica pessoa = processadorFicha.recuperarConsultorUltimaAlteracao(obj.getPreenchimentoFicha().getDsUsuarioUltimaAlteracao());
				throw new NegocioException("Não é possível editar. A ficha está em uso pelo conselheiro(a) "+pessoa.getNmPessoa());
			}
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return consultador.consultar();
		}
		
		obj.getPreenchimentoFicha().setPreenchimentoQuesitos(getDao(FichaAvaliacaoPreenchidaDao.class).findQuesitos(obj.getPreenchimentoFicha().getId()));
		obj.getPreenchimentoFicha().setPreenchimentoQuesitosExcelencia(getDao(FichaAvaliacaoPreenchidaDao.class).findQuesitosExcelencia(obj.getPreenchimentoFicha().getId()));
		obj.getPreenchimentoFicha().setConteudoMetadados(getDao(FichaAvaliacaoPreencMetadadoDao.class).findByFichaPreenchimento(obj.getPreenchimentoFicha().getId()));
		obj.getPreenchimentoFicha().setHistorico(getDao(FichaAvaliacaoPreenchidaDao.class).findHistorico(obj.getPreenchimentoFicha().getId()));
		obj.getPreenchimentoFicha().getReconsideracao();
		if (obj.getPreenchimentoFicha().getId() != 0) {
			obj.getPreenchimentoFicha().setDiligenciasAvaliacao(getDao(DiligenciaPropostaDao.class).findDiligenciaPropostaByFichaPreencStatusTipoEtapa(obj.getPreenchimentoFicha().getId(), Diligencia.DILIGENCIA_RESPONDIDA_HOMOLOGADA, TipoEtapa.AVALIACAO, SubtipoEtapa.RECONSIDERACAO, null));
			obj.getPreenchimentoFicha().setDiligenciasCTC(getDao(DiligenciaPropostaDao.class).findDiligenciaPropostaByFichaPreencStatusTipoEtapa(obj.getPreenchimentoFicha().getId(), Diligencia.DILIGENCIA_RESPONDIDA_HOMOLOGADA, TipoEtapa.HOMOLOGACAO_CTC, SubtipoEtapa.RECONSIDERACAO, null));
		}
		
		obj.getPreenchimentoFicha().getReconsideracao().setDocumentos(
				getDao(ReconsideracaoDocumentoDao.class).findByField(ReconsideracaoDocumento.class, "reconsideracao.id", obj.getPreenchimentoFicha().getReconsideracao().getId()));
		
		for (FichaAvaliacaoPreencMetadado c : obj.getPreenchimentoFicha().getConteudoMetadados()) {
			if(c.getDetalhe().isInHabilitaConteudo()) {
				String conteudo = c.getConteudo();
				if (ValidatorUtil.isEmpty(c.getDetalhe().getDescricao())) {
					if (ValidatorUtil.isNotEmpty(conteudo)) {
						if ("Sim".equalsIgnoreCase(conteudo))
							c.getDetalhe().setInRespostaSim(true);
						else
							c.getDetalhe().setInRespostaSim(false);
					}
				} else {
					if (ValidatorUtil.isNotEmpty(conteudo)) {
						c.getDetalhe().setInRespostaSim(true);
					}
				}
			}
		}
		
		parecerAvaliacao = obj.getPreenchimentoFicha().getJustificativaCtc();
		desmontarParecerAvaliacao(parecerAvaliacao);
		desmontarParecerReconsideracao();
		
		consultador.setObj(obj);
		
		area = new AreaConhecimento();
		
		if (finalParecer.getNotaMestrado() == 0){
			if (obj.isPossuiMestrado() && obj.getPreenchimentoFicha().getReconsideracao().getNotaMestradoCtc() == 0 )
				finalParecer.setNotaMestrado(obj.getPreenchimentoFicha().getNotaCtc());
			else
				finalParecer.setNotaMestrado(obj.getPreenchimentoFicha().getReconsideracao().getNotaMestradoCtc());
		}
		
		if (finalParecer.getNotaDoutorado() == 0){
			if (obj.isPossuiDoutorado() && obj.getPreenchimentoFicha().getReconsideracao().getNotaDoutoradoCtc() == 0)
				finalParecer.setNotaDoutorado(obj.getPreenchimentoFicha().getNotaDoutoradoCtc());
			else
				finalParecer.setNotaDoutorado(obj.getPreenchimentoFicha().getReconsideracao().getNotaDoutoradoCtc());
		}
		
		if(isAvaliacaoCursosNovos()){
			obj.getPreenchimentoFicha().setPreenchimentoQualidade(null);
		}else if(isAvaliacaoPrograma()){
			obj.getPreenchimentoFicha().setPreenchimentoQualidade(getDao(FichaPreenchidaQualidadeDao.class).findByPreenchimentoFicha(obj.getPreenchimentoFicha().getId()));
		}else if(isAvaliacaoMinterDinter()){
			obj.getPreenchimentoFicha().setPreenchimentoQualidade(null);
		}
		
		atualizaAprovacao(null);
		atualizaAprovacaoPrimeiroParecer(null);
		atualizaAprovacaoSegundoParecer(null);
		
		if(isAvaliacaoMinterDinter()){
			if(obj.isPossuiMestrado())
				finalParecer.setAprovacaoMestrado(obj.getPreenchimentoFicha().getReconsideracao().isAprovadaMestradoCtc());
			else
				finalParecer.setAprovacaoDoutorado(obj.getPreenchimentoFicha().getReconsideracao().isAprovadaDoutoradoCtc());
		}
		
		primeiroParecerBase = CloneUtil.clone(primeiroParecer);
		segundoParecerBase = CloneUtil.clone(segundoParecer);
		
		return redirect(FORM);
	}

	private void desmontarParecerReconsideracao() throws IOException {
		if (ParecerCtcHelper.isConjuntoPareceres(obj.getPreenchimentoFicha().getReconsideracao().getJustificativaCtc())){
			List<ParecerDto> pareceres = ParecerCtcHelper.parseObjeto(obj.getPreenchimentoFicha().getReconsideracao().getJustificativaCtc());
			for (ParecerDto parecer : pareceres){
				if (parecer.getOrdem() == ParecerCtcHelper.ORDEM_PRIMEIRO_PARECER){
					obj.getPreenchimentoFicha().getReconsideracao().setParecerPrimeiroRelator(parecer);
					primeiroParecer = parecer;
				} else if (parecer.getOrdem() == ParecerCtcHelper.ORDEM_SEGUNDO_PARECER){
					obj.getPreenchimentoFicha().getReconsideracao().setParecerSegundoRelator(parecer);
					segundoParecer = parecer;
				} else if (parecer.getOrdem() == ParecerCtcHelper.ORDEM_PARECER_FINAL && parecer.isParecerFinal()){
					obj.getPreenchimentoFicha().getReconsideracao().setJustificativaCtc(parecer.getTexto());
					finalParecer = parecer;
				}
			}
			
		} else {
			
			finalParecer.setNotaMestrado(obj.getPreenchimentoFicha().getReconsideracao().getNotaMestradoCtc());
			finalParecer.setAprovacaoMestrado(obj.getPreenchimentoFicha().getReconsideracao().isAprovadaMestradoCtc());
			
			finalParecer.setNotaDoutorado(obj.getPreenchimentoFicha().getReconsideracao().getNotaDoutoradoCtc());
			finalParecer.setAprovacaoDoutorado(obj.getPreenchimentoFicha().getReconsideracao().isAprovadaDoutoradoCtc());
			
			finalParecer.setTexto(obj.getPreenchimentoFicha().getReconsideracao().getJustificativaCtc());
			finalParecer.setPessoa(getUsuarioLogado().getPessoaFisica().getId());
			
			obj.getPreenchimentoFicha().getReconsideracao().setParecerPrimeiroRelator(new ParecerDto(1,null,obj.getPreenchimentoFicha().getReconsideracao().isAprovadaMestrado(),0,obj.getPreenchimentoFicha().getReconsideracao().isAprovadaDoutorado(),0,0,false));
			obj.getPreenchimentoFicha().getReconsideracao().setParecerSegundoRelator(new ParecerDto(1,null,obj.getPreenchimentoFicha().getReconsideracao().isAprovadaMestrado(),0,obj.getPreenchimentoFicha().getReconsideracao().isAprovadaDoutorado(),0,0,false));
		}
	}

	private void desmontarParecerAvaliacao(String parecerAvaliacao) throws IOException {
		if (ParecerCtcHelper.isConjuntoPareceres(parecerAvaliacao)){
			List<ParecerDto> pareceres = ParecerCtcHelper.parseObjeto(parecerAvaliacao);
			for (ParecerDto parecer : pareceres){
				if (parecer.getOrdem() == ParecerCtcHelper.ORDEM_PRIMEIRO_PARECER){
					obj.getPreenchimentoFicha().setParecerPrimeiroRelator(parecer);
				} else if (parecer.getOrdem() == ParecerCtcHelper.ORDEM_SEGUNDO_PARECER){
					obj.getPreenchimentoFicha().setParecerSegundoRelator(parecer);
				} else if (parecer.getOrdem() == ParecerCtcHelper.ORDEM_PARECER_FINAL && parecer.isParecerFinal()){
					obj.getPreenchimentoFicha().setJustificativaCtc(parecer.getTexto());
				}
			}
			
		}
	}
	
	private void validaDataHomologacao() throws NegocioException {
		if (CalendarUtil.isPosteriorDataAtual(dataHomologacao) || CalendarUtil.isAnteriorDataAtual(dataHomologacao)) {
			throw new NegocioException("Data de homologação diferente da data atual.");
		}
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 * @throws DAOException 
	 */
	private boolean validate() throws DAOException{
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(finalParecer.getTexto(), "Justificativa Parecer Final", lista);
		
		if (!isAvaliacaoPrograma()){
			if (isMudancaArea()) {
				ValidatorUtil.validateRequired(area, "Área de conhecimento", lista);
			} else {
				if (isHabilitaNotaCTC() || !isAvaliacaoMinterDinter()) {
					if(obj.isPossuiMestrado()){
						ValidatorUtil.validateRequired(finalParecer.getNotaMestrado(), "Nota Final do Mestrado", lista);
						ValidatorUtil.validateRequired(primeiroParecer.getNotaMestrado(), "Nota Mestrado Primeiro Relator", lista);
						ValidatorUtil.validateRequired(segundoParecer.getNotaMestrado(), "Nota Mestrado Segundo Relator", lista);
					}
						
					if(obj.isPossuiDoutorado()){
						ValidatorUtil.validateRequired(finalParecer.getNotaDoutorado(), "Nota Final do Doutorado", lista);
						ValidatorUtil.validateRequired(primeiroParecer.getNotaDoutorado(), "Nota Doutorado Primeiro Relator", lista);
						ValidatorUtil.validateRequired(segundoParecer.getNotaDoutorado(), "Nota Doutorado Segundo Relator", lista);
					}
				} else if (!isHabilitaNotaCTC() && !isAvaliacaoMinterDinter()) {
					if(obj.isPossuiMestrado()){
						ValidatorUtil.validateRequired(primeiroParecer.isAprovacaoMestrado(), "Aprovação Parecer Um", lista);
						ValidatorUtil.validateRequired(segundoParecer.isAprovacaoMestrado(), "Aprovação Parecer Dois", lista);
						ValidatorUtil.validateRequired(finalParecer.isAprovacaoMestrado(), "Aprovação Parecer Final", lista);
					}
					if(obj.isPossuiDoutorado()){
						ValidatorUtil.validateRequired(primeiroParecer.isAprovacaoDoutorado(), "Aprovação Parecer Um", lista);
						ValidatorUtil.validateRequired(segundoParecer.isAprovacaoDoutorado(), "Aprovação Parecer Dois", lista);
						ValidatorUtil.validateRequired(finalParecer.isAprovacaoDoutorado(), "Aprovação Parecer Final", lista);
					}
				}
				
				if(!isAvaliacaoMinterDinter()) {
					ValidatorUtil.validateRequired(primeiroParecer.getTexto(), "Parecer Primeiro Relator", lista);
					ValidatorUtil.validateRequired(segundoParecer.getTexto(), "Parecer Segundo Relator", lista);
					
				}
							
				ContextoAvaliacao clientela = null;
				
				if(isAvaliacaoCursosNovos())
					clientela = getDao(ContextoAvaliacaoDao.class).findUltimaClientelaHomologacaoAtivaByPropostafase(getFichaProposta().getProposta().getId(), 
						SubtipoEtapa.RECONSIDERACAO);
				
				if(isAvaliacaoMinterDinter())
					clientela = getDao(ContextoAvaliacaoDao.class).findHomologacaoReconsideracaoByPropostaMinterDinter(getFichaMinterDinter().getProposta().getId());
					
				if (ValidatorUtil.validateCampoDate(dataHomologacao, "Data da Homologação", lista)){
					if (ValidatorUtil.isNotEmpty(clientela) && clientela != null){
						if (!CalendarUtil.isContidoPeriodo(dataHomologacao, clientela.getDataInicial(), clientela.getDataFinal()))
							lista.addErro("A data de homologação está fora do período da clientela de homologação da reconsideração a qual a proposta faz parte ("
									+CalendarUtil.formatDate(clientela.getDataInicial())+" à "+CalendarUtil.formatDate(clientela.getDataFinal())+").");
					} else {
						lista.addErro("A proposta não está ativa em uma clientela de homologação.");
					}
				}
			}
			
		} else {
			ValidatorUtil.validateRequired(primeiroParecer.getNotaMestrado(), "Nota Parecer Um", lista);
			ValidatorUtil.validateRequired(segundoParecer.getNotaMestrado(), "Nota Parecer Dois", lista);
			ValidatorUtil.validateRequired(finalParecer.getNotaMestrado(), "Nota Parecer Final", lista);
			
			ValidatorUtil.validateRequired(primeiroParecer.getTexto(), "Parecer Primeiro Relator", lista);
			ValidatorUtil.validateRequired(segundoParecer.getTexto(), "Parecer Segundo Relator", lista);
			
			ContextoAvaliacao clientela = getDao(ContextoAvaliacaoDao.class).findUltimaClientelaHomologacaoAtivaByProgramaPeriodo(getFichaPrograma().getPrograma().getId(), 
					obj.getFicha().getEtapa().getPeriodoAvaliacao().getId(), SubtipoEtapa.RECONSIDERACAO);
			
			if (ValidatorUtil.validateCampoDate(dataHomologacao, "Data da Homologação", lista)){
				if (ValidatorUtil.isNotEmpty(clientela)){
					if (!CalendarUtil.isContidoPeriodo(dataHomologacao, clientela.getDataInicial(), clientela.getDataFinal()))
						lista.addErro("A data de homologação está fora do período da clientela de homologação da reconsideração a qual o programa faz parte ("
								+CalendarUtil.formatDate(clientela.getDataInicial())+" à "+CalendarUtil.formatDate(clientela.getDataFinal())+").");
				} else {
					lista.addErro("O programa não está ativo em uma clientela de homologação.");
				}
			}
		}
		
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Método responsável por salvar dados de ficha de reconsideração
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws ArqException
	 * @throws IOException
	 * @throws SQLException
	 */
	public String salvar(boolean isSalvamentoAutomatico, boolean isFichaEmUso) throws ConfiguracaoAmbienteException, ArqException, IOException, SQLException{
		try {
			checarTransacao();
			
			interrompeSalvamentoAutomatico = true;
			
			if(!isAvaliacaoMinterDinter())
				atualizarUsuarioUltimaAlteracao();
			
			if(isAvaliacaoCursosNovos())
				verificarHabilitarNotaCTC();
			
			validaDataHomologacao();
			
			List<ParecerDto> pareceres = new ArrayList<ParecerDto>();
			pareceres.add(primeiroParecer);
			pareceres.add(segundoParecer);
			pareceres.add(finalParecer);
			
			obj.getPreenchimentoFicha().getReconsideracao().setJustificativaCtc(ParecerCtcHelper.parseTexto(pareceres));
			obj.getPreenchimentoFicha().getReconsideracao().setNotaMestradoCtc(finalParecer.getNotaMestrado());
			obj.getPreenchimentoFicha().getReconsideracao().setNotaDoutoradoCtc(finalParecer.getNotaDoutorado());
			obj.getPreenchimentoFicha().getReconsideracao().setAprovadaMestradoCtc(finalParecer.isAprovacaoMestrado());
			obj.getPreenchimentoFicha().getReconsideracao().setAprovadaDoutoradoCtc(finalParecer.isAprovacaoDoutorado());
			obj.getPreenchimentoFicha().setJustificativaCtc(parecerAvaliacao);
			
			obj.getPreenchimentoFicha().setInUsoFichaCtc(isFichaEmUso);
			
			if(isAvaliacaoCursosNovos()){
				((FichaAvaliacaoProposta)obj).setDataHomologacaoReconsideracao(dataHomologacao);
			}else if(isAvaliacaoPrograma()){
				((FichaAvaliacaoPrograma)obj).setDataHomologacaoReconsideracao(dataHomologacao);
			}
			
			processador.salvarCTC(obj);
			desmontarParecerAvaliacao(parecerAvaliacao);
			desmontarParecerReconsideracao();
			consultador.setObj(obj);
			
			if(isAvaliacaoPrograma() && !isSalvamentoAutomatico)
				processador.notificarUsuario(obj, false);
			
			addMensagemInformacao("Ficha de Reconsideração Salva com sucesso.");

			if(!isFichaEmUso) {
				return consultador.consultar();
			}
			
			return null;
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		} finally {
			interrompeSalvamentoAutomatico = false;
		}
	}

	private void verificarHabilitarNotaCTC() throws DAOException {
		if (!isHabilitaNotaCTC()) {
			if (obj.isPossuiMestrado()) {
				if (primeiroParecer.isAprovacaoMestrado())
					primeiroParecer.setNotaMestrado(FichaAvaliacaoPreenchida.APCN_NOTA_APROVAR);
				else
					primeiroParecer.setNotaMestrado(FichaAvaliacaoPreenchida.APCN_NOTA_NAO_APROVAR);
				
				if (segundoParecer.isAprovacaoMestrado())
					segundoParecer.setNotaMestrado(FichaAvaliacaoPreenchida.APCN_NOTA_APROVAR);
				else
					segundoParecer.setNotaMestrado(FichaAvaliacaoPreenchida.APCN_NOTA_NAO_APROVAR);
				
				if (finalParecer.isAprovacaoMestrado())
					finalParecer.setNotaMestrado(FichaAvaliacaoPreenchida.APCN_NOTA_APROVAR);
				else
					finalParecer.setNotaMestrado(FichaAvaliacaoPreenchida.APCN_NOTA_NAO_APROVAR);
			}
			
			if (obj.isPossuiDoutorado()) {
				if (primeiroParecer.isAprovacaoDoutorado())
					primeiroParecer.setNotaDoutorado(FichaAvaliacaoPreenchida.APCN_NOTA_APROVAR);
				else
					primeiroParecer.setNotaDoutorado(FichaAvaliacaoPreenchida.APCN_NOTA_NAO_APROVAR);
				
				if (segundoParecer.isAprovacaoDoutorado())
					segundoParecer.setNotaDoutorado(FichaAvaliacaoPreenchida.APCN_NOTA_APROVAR);
				else
					segundoParecer.setNotaDoutorado(FichaAvaliacaoPreenchida.APCN_NOTA_NAO_APROVAR);
				
				if (finalParecer.isAprovacaoDoutorado())
					finalParecer.setNotaDoutorado(FichaAvaliacaoPreenchida.APCN_NOTA_APROVAR);
				else
					finalParecer.setNotaDoutorado(FichaAvaliacaoPreenchida.APCN_NOTA_NAO_APROVAR);
			}
		}
	}

	private void atualizarUsuarioUltimaAlteracao() {
		if (!primeiroParecer.equals(primeiroParecerBase)){
			primeiroParecer.setPessoa(getUsuarioLogado().getPessoaFisica().getId());
			primeiroParecerBase = CloneUtil.clone(primeiroParecer);
		}
		
		if (!segundoParecer.equals(segundoParecerBase)){
			segundoParecer.setPessoa(getUsuarioLogado().getPessoaFisica().getId());
			segundoParecerBase = CloneUtil.clone(segundoParecer);
		}
	}
	
	
	/**
	 * Responsável por validar uma homologaçao
	 * @throws Exception 
	 * 
	 */
	public String validarHomologacao() throws Exception {
		
		boolean parecerFinal = false;
		int contFalse = 0;
		int contTrue = 0;
		     
		if (obj.isPossuiDoutorado()) {
		    parecerFinal = finalParecer.isAprovacaoDoutorado();
		} else {
		    parecerFinal = finalParecer.isAprovacaoMestrado();
		}
				
		List<FichaPreenchidaQuesito> lista = obj.getPreenchimentoFicha().getPreenchimentoQuesitos();
	
		for (FichaPreenchidaQuesito item : lista) {
		    List<FichaPreencItemQuesito> subLista = item.getPreenchimentoItens();
		    for (FichaPreencItemQuesito subItem : subLista) {
		        if ("Sim".equals(subItem.getAvaliacaoReconsideracao().getNome())) {
		            contTrue++;
		        } else {
		            contFalse++;
		        }
		    }
		}
		
		/*Trecho de código comentado devido a falta de entendimento do requisito. No primeiro momento é preciso isolar esse ponto para apenas avaliações de APCN. 
		Foi solicitada a reavaliação dessa regra que envove o redmine 54111.
		
            //se tiver alguma avaliacao marcada com sim ele entra aqui
		if (contTrue > 0) {
			 //se  tiver todas avaliacaos marcada com sim e o parecer final for nao aprovado
		    if (contFalse == 0 && !parecerFinal) {
		        addMensagemErro("Não foi possível homologar a ficha, pois há quesito(s) com conceito SIM e o parecer final foi marcado como Não Aprovado.");
		      //se  tiver alguma avaliacao marcada com nao e o parecer final for aprovado
		    } else if (contFalse > 0 && parecerFinal) {
		        addMensagemErro("Não foi possível homologar a ficha, pois há quesito(s) com conceito NÃO.");
		        //se nao atendeu tudo acima ele homologa
		    } else {
		        homologar();
		    }
		  //se tiver alguma avaliacao marcada com nao ele entra aqui
		} else if (contFalse > 0) {
			 //se tiver alguma avaliacao marcada com nao e o parecer final for aprovado 
		    if (parecerFinal) {
		        addMensagemErro("Não foi possível homologar a ficha, pois há quesito(s) com conceito NÃO.");
		    } else {
		    	 homologar();
		    }
		}
		*/
		
		return homologar();
	}
	
	
	
	
	
	
	/**
	 * Responsável por chancelar uma ficha de avaliação de uma área de avaliação
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String homologar() throws Exception{
	
		try {
			checarTransacao();
			
			interrompeSalvamentoAutomatico = true;
			
			if(isDiligencia())
				return verificarNecessidadeDiligencia();
			
			if(!validate())
				return null;
			
			obj.getPreenchimentoFicha().getReconsideracao().setJustificativaCtc(finalParecer.getTexto());
			
			processadorFicha.validarDiligenciaEmAndamento(obj);
			
			if(!isMudancaArea()){
				if(!isAvaliacaoMinterDinter())
					atualizarUsuarioUltimaAlteracao();
				
				if(isAvaliacaoCursosNovos())
					verificarHabilitarNotaCTC();
				
				validaDataHomologacao();
				
				List<ParecerDto> pareceres = new ArrayList<ParecerDto>();
				pareceres.add(primeiroParecer);
				pareceres.add(segundoParecer);
				pareceres.add(finalParecer);
				
				finalParecer.setPessoa(getUsuarioLogado().getPessoaFisica().getId());
				
				obj.getPreenchimentoFicha().getReconsideracao().setJustificativaCtc(ParecerCtcHelper.parseTexto(pareceres));
				obj.getPreenchimentoFicha().getReconsideracao().setNotaMestradoCtc(finalParecer.getNotaMestrado());
				obj.getPreenchimentoFicha().getReconsideracao().setNotaDoutoradoCtc(finalParecer.getNotaDoutorado());
				obj.getPreenchimentoFicha().getReconsideracao().setAprovadaMestradoCtc(finalParecer.isAprovacaoMestrado());
				obj.getPreenchimentoFicha().getReconsideracao().setAprovadaDoutoradoCtc(finalParecer.isAprovacaoDoutorado());
				obj.getPreenchimentoFicha().setJustificativaCtc(parecerAvaliacao);
				
				if(isAvaliacaoCursosNovos()){
					((FichaAvaliacaoProposta)obj).setDataHomologacaoReconsideracao(dataHomologacao);
				}else if(isAvaliacaoPrograma()){
					((FichaAvaliacaoPrograma)obj).setDataHomologacaoReconsideracao(dataHomologacao);
				}
				
				obj.getPreenchimentoFicha().setPessoaRelator(getUsuarioLogado().getPessoaFisica());
				processador.homologarCTC(obj);
			}else{
				getFichaProposta().getProposta().setJustificativa(finalParecer.getTexto());
				processadorFicha.solicitarMudancaAreaPropostaConsultor(obj, getFichaProposta().getProposta(), area, true);
			}
			
			if(isAvaliacaoPrograma()) {
				desmontarParecerAvaliacao(parecerAvaliacao);
				desmontarParecerReconsideracao();
				processador.notificarUsuario(obj, true);
			}
			
			addMensagemInformacao("Ficha de Reconsideração homologada com sucesso.");
			
			finalizarOperacao();
			
			return consultador.consultar();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		} finally {
			interrompeSalvamentoAutomatico = false;
		}
	}
	
	/**
	 * Verifica se é necessário criar diligência para a proposta e já redireciona o usuário 
	 * para o caso de uso de diligência
	 * 
	 * @return
	 * @throws ArqException
	 * @throws SQLException 
	 * @throws IOException 
	 * @throws ConfiguracaoAmbienteException 
	 */
	private String verificarNecessidadeDiligencia() throws ArqException, ConfiguracaoAmbienteException, IOException, SQLException{
		
		String paginaSaida = null;
				
		if (obj.isAvaliacaoCursosNovos()) {
			
			List<AbstractDiligencia> diligencia = getDao(DiligenciaPropostaDao.class).
					findDiligenciaPropostaByFichaPreencStatusTipoEtapa(
							getFichaProposta().getPreenchimentoFicha().getId(),
							Diligencia.EM_PROCESSO_DILIGENCIA,
							TipoEtapa.HOMOLOGACAO_CTC,
							SubtipoEtapa.RECONSIDERACAO,
							null);
			if (ValidatorUtil.isEmpty(diligencia))
				paginaSaida = diligenciaProposta.iniciarDiligencia(obj, TipoEtapa.HOMOLOGACAO_CTC, SubtipoEtapa.RECONSIDERACAO);
			else {
				boolean existeComissao = false;
				
				for (AbstractDiligencia dilProp : diligencia) {
					
					for ( SubDiligencia sub : dilProp.getSubDiligencias()){
						if (sub.getTipoSubDiligencia().isSubDiligenciaComissao())
							existeComissao = true;
					}
				}
				
				if (existeComissao){
					addMensagemErro("Todas diligências possíveis já foram criadas para a ficha.");
				} else {
					paginaSaida = diligenciaProposta.iniciarDiligencia(obj, TipoEtapa.HOMOLOGACAO_CTC, SubtipoEtapa.RECONSIDERACAO);
				}
			}
		}
		
		return paginaSaida;
	}
	
	public boolean isExibiDesmembramentoCursoReconsideracaoCTCPreenchimento(){
		if (isAvaliacaoPrograma()){
			Map<Long,Long> mapaGrauCurso = getFichaPrograma().getPrograma().mapCursosGrauId();
			return (finalParecer.getNotaMestrado() == 3 
					&& (mapaGrauCurso.containsKey(GrauAcademico.MESTRADO_ACADEMICO) && mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO)));
		}
		return false;
	}
	
	/**
	 * Atualiza o combo do aprovado com base na nota
	 * 
	 * @param e
	 */
	public void atualizaAprovacao(AjaxBehaviorEvent e){
		if (isAvaliacaoMinterDinter()){
			return;
		} else if (isAvaliacaoCursosNovos()){
			if(obj.isPossuiMestrado())
				finalParecer.setAprovacaoMestrado(finalParecer.getNotaMestrado() > 2);
				
			if(obj.isPossuiDoutorado())
				finalParecer.setAprovacaoDoutorado(finalParecer.getNotaDoutorado() > 2);
		} else {
			finalParecer.setAprovacaoMestrado(finalParecer.getNotaMestrado() > 2);
			if (getFichaPrograma().isDesmembramentoCursoReconsideracaoCtc() && finalParecer.getNotaMestrado() != 3)
				getFichaPrograma().setDesmembramentoCursoReconsideracaoCtc(false);
		}
	}
	
	/**
	 * Atualiza o combo do aprovado com base na nota
	 * 
	 * @param e
	 */
	public void atualizaAprovacaoPrimeiroParecer(AjaxBehaviorEvent e){
		if(obj.isPossuiMestrado())
			primeiroParecer.setAprovacaoMestrado(obj.getPreenchimentoFicha().getReconsideracao().getParecerPrimeiroRelator().isAprovacaoMestrado());
		//primeiroParecer.setAprovacaoMestrado(primeiroParecer.getNotaMestrado() > 2);
			
		if(obj.isPossuiDoutorado())
			primeiroParecer.setAprovacaoDoutorado(obj.getPreenchimentoFicha().getReconsideracao().getParecerPrimeiroRelator().isAprovacaoDoutorado());
//			primeiroParecer.setAprovacaoDoutorado(primeiroParecer.getNotaDoutorado() > 2);
	}
	
	/**
	 * Atualiza o combo do aprovado com base na nota
	 * 
	 * @param e
	 */
	public void atualizaAprovacaoSegundoParecer(AjaxBehaviorEvent e){
		if(obj.isPossuiMestrado())
			segundoParecer.setAprovacaoMestrado(obj.getPreenchimentoFicha().getReconsideracao().getParecerPrimeiroRelator().isAprovacaoMestrado());
		//segundoParecer.setAprovacaoMestrado(segundoParecer.getNotaMestrado() > 2);
			
		if(obj.isPossuiDoutorado())
			segundoParecer.setAprovacaoDoutorado(obj.getPreenchimentoFicha().getReconsideracao().getParecerPrimeiroRelator().isAprovacaoDoutorado());
//			segundoParecer.setAprovacaoDoutorado(segundoParecer.getNotaDoutorado() > 2);

	}
	
	private void checarTransacao(){
		if(isAvaliacaoCursosNovos()){
			checkTransacao(TRANSACAO_CURSOS_NOVOS);
		}else if(isAvaliacaoPrograma()){
			checkTransacao(TRANSACAO_PROGRAMAS);
		}else if(isAvaliacaoMinterDinter()){
			checkTransacao(TRANSACAO_PCI);
		}else{
			throw new UnsupportedOperationException("Não foi possível encontrar o tipo de avaliação.");
		}
	}
	
	/**
	 * Verifica se não existe restrições
	 * 
	 * @return
	 */
	public boolean isSemRestricoes(){
		return recomendacao == SEM_RESTRICOES;
	}
	
	/**
	 * Verifica se é mudança de área
	 * 
	 * @return
	 */
	public boolean isMudancaArea(){
		return recomendacao == MUDANCA_AREA;
	}
 
	/**
	 * Verifica se é Diligência
	 * 
	 * @return
	 */
	public boolean isDiligencia(){
		return recomendacao == DILIGENCIA;
	}
	
	public boolean isViewSalvar(){
		return isSemRestricoes() || recomendacao == 0;
	}
	
	/**
	 * Responsável por exibir as recomendações
	 * 
	 * @return
	 */
	public List<SelectItem> getRecomendacoes() {
		List<SelectItem> recomendacoes = new ArrayList<SelectItem>();
		
		recomendacoes.add(new SelectItem(SEM_RESTRICOES, "Sem Restrições"));
		recomendacoes.add(new SelectItem(MUDANCA_AREA, "Mudança de Área"));
		recomendacoes.add(new SelectItem(DILIGENCIA, "Solicitar Diligência"));
		
		return recomendacoes;
	}
	
	/**
	 * Responsável por recuperar as notas de avaliação.
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getNotasAvaliacao() throws Exception {
		List<SelectItem> notas = new ArrayList<SelectItem>();
		
		notas.add(new SelectItem(1, "1"));
		notas.add(new SelectItem(2, "2"));
		notas.add(new SelectItem(3, "3"));
		notas.add(new SelectItem(4, "4"));
		notas.add(new SelectItem(5, "5"));
		if (!isAvaliacaoPrograma()) {
			notas.add(new SelectItem(6, "6"));
			notas.add(new SelectItem(7, "7"));
		} else {
			if (obj.isPossuiDoutorado()) {
				notas.add(new SelectItem(6, "6"));
				notas.add(new SelectItem(7, "7"));	
			}
		}
		
		return notas;
	}
	
	@Override
	public boolean isExecutaSalvamentoAutomatico() {
		return isSalvamentoAutomaticoaAtivado() && (getIntervaloSalvamentoAutomatico() > 0);
	}
	
	@Override
	public int getIntervaloSalvamentoAutomatico() {
		try {
			return (Integer.valueOf(ParametroAvaliacaoHelper.getInstance().getObjetoParametro(ParametrosGeraisAvaliacao.SALVAMENTO_AUTOMATICO_FICHA_HOMOLOGACAO_RECONSIDERACAO_CTC).getValor()))*1000;
		} catch (DAOException e) {
			e.printStackTrace();
			return 0;
		}
	}
	
	public boolean isSalvamentoAutomaticoaAtivado(){
		try {
			return ParametroAvaliacaoHelper.getInstance().getObjetoParametro(ParametrosGeraisAvaliacao.SALVAMENTO_AUTOMATICO_FICHA_HOMOLOGACAO_RECONSIDERACAO_CTC).isAtivo();
		} catch (DAOException e) {
			e.printStackTrace();
			return false;
		}
	}
	
	public void salvamentoAutomatico(ActionEvent e){
		if (!isExecutaSalvamentoAutomatico())
			return;
		
		if (interrompeSalvamentoAutomatico)
			return;
		
		if(!consultador.isHomologacaoCTC())
			return;
		
		try {
			
			this.salvar(true, true);

			addMensagemInformacaoAjax("Dados salvos com sucesso.", e.getComponent().getClientId());
		} catch (Exception ex) {
			ex.printStackTrace();
			addMensagemErroAjax("Ocorreu um erro ao realizar o salvamento automático.", e.getComponent().getClientId());
		}
	}
	
	/**
	 * Responsável pela restrição referente a mudança de área
	 * 
	 * @param e
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public void selecionaRestricao(AjaxBehaviorEvent e) throws DAOException, ConfiguracaoAmbienteException{
		if(isMudancaArea()){
			area = new AreaConhecimento();
			arvore.reset();
		}
	}
	
	/**
	 * Responsável por selecionar a área de avaliação
	 * 
	 * @throws DAOException
	 */
	public void recuperaAreaAvaliacao() throws DAOException {
		area = getGenericDao().findByPrimaryKey(arvore.getAreaSelecionada());
	}

	public boolean isRelator(){
		return getUsuarioLogado().getConsultorCtc().isRelator();
	}
	
	public boolean isRelatorHomologacaoReconsideracao() throws DAOException, ConfiguracaoAmbienteException{
		//31/01/25 - Ajuste para garantir o correto id do consultor para habilitar o link de homologar.
		int etapaReconsideracao = (int) TipoEtapa.HOMOLOGACAO_RECONSIDERACAO;
		long[] etapa = new long[etapaReconsideracao];
		RelacionamentoPessoa  contexto = getDao(ContextoRelacionamentoDao.class).findConsultorCTCReconsideracao(getUsuarioLogado().getConsultorCtc().getPessoa().getId(),etapa);
		
		return (getDao(ReconsideracaoDao.class).isRelatorHomologacaoCtc(TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER, 
				contexto.getId(), Arrays.asList(TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO), 
				Arrays.asList(TipoSituacaoProjeto.PENDENTE_ANALISE_RECONSIDERACAO_CTC), true, true)) > 0;
	}
	
	/**
	 * Cancela a operação de cancelar homologação
	 * @return
	 * @throws Exception
	 */
	public String cancelarHomologacao() throws Exception{
		if(isAvaliacaoCursosNovos()){
			return listarAvaliacaoCursosNovos();
		}else if(isAvaliacaoPrograma()){
			return listarAvaliacaoProgramas();
		}else if(isAvaliacaoMinterDinter()){
			return listarMinterDinter();
		}
		
		throw new UnsupportedOperationException();
	}

	public AreaConhecimento getArea() {
		return area;
	}

	public void setArea(AreaConhecimento area) {
		this.area = area;
	}

	public Date getDataHomologacao() {
		return dataHomologacao;
	}

	public void setDataHomologacao(Date dataHomologacao) {
		this.dataHomologacao = dataHomologacao;
	}

	public int getRecomendacao() {
		return recomendacao;
	}

	public void setRecomendacao(int recomendacao) {
		this.recomendacao = recomendacao;
	}

	public ParecerDto getPrimeiroParecer() {
		return primeiroParecer;
	}

	public void setPrimeiroParecer(ParecerDto primeiroParecer) {
		this.primeiroParecer = primeiroParecer;
	}

	public ParecerDto getSegundoParecer() {
		return segundoParecer;
	}

	public void setSegundoParecer(ParecerDto segundoParecer) {
		this.segundoParecer = segundoParecer;
	}

	public ParecerDto getFinalParecer() {
		return finalParecer;
	}

	public void setFinalParecer(ParecerDto finalParecer) {
		this.finalParecer = finalParecer;
	}

	public int getHomologarReconsideracao() {
		return homologarReconsideracao;
	}

	public void setHomologarReconsideracao(int homologarReconsideracao) {
		this.homologarReconsideracao = homologarReconsideracao;
	}


	
}
