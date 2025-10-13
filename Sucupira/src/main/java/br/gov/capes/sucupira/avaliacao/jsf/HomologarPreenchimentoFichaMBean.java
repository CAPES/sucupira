package br.gov.capes.sucupira.avaliacao.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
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
import br.gov.capes.sucupira.avaliacao.dao.ContextoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.DiligenciaPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPreencMetadadoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPreenchidaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaPreenchidaQualidadeDao;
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
import br.gov.capes.sucupira.avaliacao.dominio.SubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.helper.ParecerCtcHelper;
import br.gov.capes.sucupira.avaliacao.helper.ParecerDto;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorPreenchimentoFicha;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametroAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametrosGeraisAvaliacao;
import br.gov.capes.sucupira.gestaoppg.jsf.ArvoreAreaConhecimento;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Responsável por chancelar o preenchimento das fichas de avaliação de uma área de avaliação.
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class HomologarPreenchimentoFichaMBean extends AbstractPreenchimentoFichaMBean implements ConsultadorPreenchimentoFicha{
	
	private static final long serialVersionUID = -4490871745278262878L;

	private static final String TRANSACAO = "cursosNovos_homologarFichaCTC_gerenciar";
	
	private final static String VISUALIZAR = "/avaliacao/homologacaoCtc/viewPreenchimentoFichaCtc";
	
	private static final int SEM_RESTRICOES = 1;
	
	private static final int MUDANCA_AREA = 2;
	
	private static final int DILIGENCIA = 3;

	private static final Logger LOG = LoggerFactory.getLogger(HomologarPreenchimentoFichaMBean.class);

	/** Responsável por realizar as validações de regra de negócio referente a ficha */
	@EJB
	private ProcessadorPreenchimentoFicha processador;
	
	/** Responsável pelas operações de consultador */
	@Inject
	private ConsultadorCtcMBean consultador;
	
	/** Responsável pelas operações de consulta referentes a diligência */
	@Inject
	private DiligenciaPropostaMBean diligenciaProposta;
	
	/** Indica a data de homologação da diligência */
	private Date dataHomologacao;
	
	/** Indica recomendação */
	private int recomendacao;
	
	/** Representa a área de conhecimento */
	private AreaConhecimento area;
	
	private ParecerDto primeiroParecer;
	
	private ParecerDto segundoParecer;
	
	private ParecerDto finalParecer;
	
	private ParecerDto primeiroParecerBase;
	
	private ParecerDto segundoParecerBase;
	
	/** Representa a árvore de conhecimento */
	@Inject
	private ArvoreAreaConhecimento arvore;
	
	private boolean interrompeSalvamentoAutomatico;
	
	/**
	 * Inicializa os objetos
	 */
	public void reset(){
		dataHomologacao = CalendarUtil.descartarHoras(new Date());
		recomendacao = 0;
		area = new AreaConhecimento();
		primeiroParecer = new ParecerDto(ParecerCtcHelper.ORDEM_PRIMEIRO_PARECER);
		primeiroParecer.setParecerFinal(false);
		segundoParecer = new ParecerDto(ParecerCtcHelper.ORDEM_SEGUNDO_PARECER);
		segundoParecer.setParecerFinal(false);
		finalParecer = new ParecerDto(ParecerCtcHelper.ORDEM_PARECER_FINAL);
		finalParecer.setParecerFinal(true);
		interrompeSalvamentoAutomatico = false;
	}
	
	/**
	 * Responsável por configurar os parâmetros e iniciar a consulta de Ficha de Avaliação de Cursos Novos
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String iniciarConsultaCursosNovos() throws Exception{
		consultador.reset();
		consultador.setConsultador(this);
		consultador.setObj(new FichaAvaliacaoProposta());
		consultador.setDescricaoListagem("Listagem de Ficha de Avaliação de Cursos Novos");
		consultador.setListagemCTC(true);
		consultador.setMostrarTodasAreas(true);
		
		return consultador.consultar();
	}

	/**
	 * Responsável por configurar os parâmetros e iniciar a consulta de Ficha de Avaliação de Programas 
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String iniciarConsultaAvaliacaoPrograma() throws Exception{
		consultador.reset();
		consultador.setConsultador(this);
		consultador.setObj(new FichaAvaliacaoPrograma());
		consultador.setDescricaoListagem("Listagem de Ficha de Avaliação de Programas");
		consultador.setListagemCTC(true);
		
		return consultador.consultar();
	}
	
	@Override
	public String selecionar(AbstractFichaAvaliacao abstractFicha) throws ConfiguracaoAmbienteException, Exception , NegocioException {
		if (abstractFicha.isAvaliacaoCursosNovos())
			checkTransacao(TRANSACAO);
		
		
		else
			checkTransacao("avaliacaoPrograma_fichaAvaliacaoCTC_homologar");
			
		reset();
		iniciarOperacao();
		
		carregaDadosFichaAreaAvaliacao(abstractFicha);

		try {
			
			//Redmine 53080 - Validação da nova regra para confirmar se já existe alguém utilizando a ficha.
			if(obj.getPreenchimentoFicha().isInUsoFichaCtc() && !obj.getPreenchimentoFicha().getDsUsuarioUltimaAlteracao().equals(getUsuarioLogado().getLogin())) {
				PessoaFisica pessoa = processador.recuperarConsultorUltimaAlteracao(obj.getPreenchimentoFicha().getDsUsuarioUltimaAlteracao());
				throw new NegocioException("Não é possível editar. A ficha está em uso pelo conselheiro(a) "+pessoa.getNmPessoa());
			}

			
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return consultador.consultar();
		}
		
		obj.getPreenchimentoFicha().setDiligenciasAvaliacao(getDao(DiligenciaPropostaDao.class).findDiligenciaPropostaByFichaPreencStatusTipoEtapa(obj.getPreenchimentoFicha().getId(), Diligencia.DILIGENCIA_RESPONDIDA_HOMOLOGADA, TipoEtapa.AVALIACAO, SubtipoEtapa.ANALISE, null));
		obj.getPreenchimentoFicha().setDiligenciasCTC(getDao(DiligenciaPropostaDao.class).findDiligenciaPropostaByFichaPreencStatusTipoEtapa(obj.getPreenchimentoFicha().getId(), Diligencia.DILIGENCIA_RESPONDIDA_HOMOLOGADA, TipoEtapa.HOMOLOGACAO_CTC, SubtipoEtapa.ANALISE, null));
		obj.getPreenchimentoFicha().setPreenchimentoQuesitos(getDao(FichaAvaliacaoPreenchidaDao.class).findQuesitos(abstractFicha.getPreenchimentoFicha().getId()));
		obj.getPreenchimentoFicha().setPreenchimentoQualidade(getDao(FichaPreenchidaQualidadeDao.class).findByPreenchimentoFicha(abstractFicha.getPreenchimentoFicha().getId()));
		obj.getPreenchimentoFicha().setPreenchimentoQuesitosExcelencia(getDao(FichaAvaliacaoPreenchidaDao.class).findQuesitosExcelencia(abstractFicha.getPreenchimentoFicha().getId()));
		obj.getPreenchimentoFicha().setConteudoMetadados(getDao(FichaAvaliacaoPreencMetadadoDao.class).findByFichaPreenchimento(abstractFicha.getPreenchimentoFicha().getId()));
		
		consultador.setDiligencia(ValidatorUtil.isNotEmpty(obj.getPreenchimentoFicha().getDiligenciasAvaliacao()));
		
		deserealizarParecerCtc();
		
		consultador.setObj(obj);
		consultador.setDefaultHomologacao();
		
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
		
		area = new AreaConhecimento();

		primeiroParecerBase = CloneUtil.clone(primeiroParecer);
		segundoParecerBase = CloneUtil.clone(segundoParecer);
		
		if (finalParecer.getNotaMestrado() == 0 && finalParecer.getNotaDoutorado() == 0)
			verificarPareceresIguais();
		
		
		return redirect(VISUALIZAR);
	}

	private void validaDataHomologacao() throws NegocioException {
		
		if (CalendarUtil.isPosteriorDataAtual(dataHomologacao) || CalendarUtil.isAnteriorDataAtual(dataHomologacao)) {
			throw new NegocioException("Data de homologação diferente da data atual.");
		}
	}

	/**
	 * Verifica e substitui o valor do parecer final pelo dos pareceres 1 e 2 em caso de igualdade
	 * 
	 * @param substituirSeZero
	 */
	private void verificarPareceresIguais() {
		if (primeiroParecer.getNotaMestrado() == segundoParecer.getNotaMestrado())
			finalParecer.setNotaMestrado(primeiroParecer.getNotaMestrado());
		if (primeiroParecer.getNotaDoutorado() == segundoParecer.getNotaDoutorado())
			finalParecer.setNotaDoutorado(primeiroParecer.getNotaDoutorado());
		
		atualizarComboSimNao(null);
	}

	private void deserealizarParecerCtc() throws IOException {
		if (ParecerCtcHelper.isConjuntoPareceres(obj.getPreenchimentoFicha().getJustificativaCtc())){
			List<ParecerDto> pareceres = ParecerCtcHelper.parseObjeto(obj.getPreenchimentoFicha().getJustificativaCtc());
			for (ParecerDto parecer : pareceres){
				if (parecer.getOrdem() == ParecerCtcHelper.ORDEM_PRIMEIRO_PARECER){
					obj.getPreenchimentoFicha().setParecerPrimeiroRelator(parecer);
					primeiroParecer = parecer;
				} else if (parecer.getOrdem() == ParecerCtcHelper.ORDEM_SEGUNDO_PARECER){
					obj.getPreenchimentoFicha().setParecerSegundoRelator(parecer);
					segundoParecer = parecer;
				} else if (parecer.getOrdem() == ParecerCtcHelper.ORDEM_PARECER_FINAL && parecer.isParecerFinal()){
					obj.getPreenchimentoFicha().setJustificativaCtc(parecer.getTexto());
					finalParecer = parecer;
				}
			}
			
		} else {
			
			finalParecer.setNotaMestrado(obj.getPreenchimentoFicha().getNotaCtc());
			obj.getPreenchimentoFicha().setAprovadaCtcB(0);
			finalParecer.setAprovacaoMestrado(obj.getPreenchimentoFicha().isAprovada());
			obj.getPreenchimentoFicha().setNotaDoutoradoCtc(0);
			finalParecer.setNotaDoutorado(obj.getPreenchimentoFicha().getNotaDoutoradoCtc());
			obj.getPreenchimentoFicha().setAprovadaDoutoradoCtcB(0);
			finalParecer.setAprovacaoDoutorado(obj.getPreenchimentoFicha().isAprovadaDoutorado());
			finalParecer.setTexto(obj.getPreenchimentoFicha().getJustificativaCtc());
			
			
			if (consultador.isDiligencia()) {
				obj.getPreenchimentoFicha().setParecerPrimeiroRelator(new ParecerDto(1,null,obj.getPreenchimentoFicha().isAprovadaAposDiligencia(),0,obj.getPreenchimentoFicha().isAprovadaDoutoradoAposDiligencia(),0,0,false));
				obj.getPreenchimentoFicha().setParecerSegundoRelator(new ParecerDto(2,null,obj.getPreenchimentoFicha().isAprovadaAposDiligencia(),0,obj.getPreenchimentoFicha().isAprovadaDoutoradoAposDiligencia(),0,0,false));
				primeiroParecer.setAprovacaoDoutorado(obj.getPreenchimentoFicha().isAprovadaDoutoradoAposDiligencia());
				primeiroParecer.setAprovacaoMestrado(obj.getPreenchimentoFicha().isAprovadaAposDiligencia());
				
				segundoParecer.setAprovacaoDoutorado(obj.getPreenchimentoFicha().isAprovadaDoutoradoAposDiligencia());
				segundoParecer.setAprovacaoMestrado(obj.getPreenchimentoFicha().isAprovadaAposDiligencia());
				
			}else {
				primeiroParecer.setAprovacaoDoutorado(obj.getPreenchimentoFicha().isAprovadaDoutorado());
				primeiroParecer.setAprovacaoMestrado(obj.getPreenchimentoFicha().isAprovada());
				
				segundoParecer.setAprovacaoDoutorado(obj.getPreenchimentoFicha().isAprovadaDoutorado());
				segundoParecer.setAprovacaoMestrado(obj.getPreenchimentoFicha().isAprovada());
				obj.getPreenchimentoFicha().setParecerPrimeiroRelator(new ParecerDto(1,null,obj.getPreenchimentoFicha().isAprovada(),0,obj.getPreenchimentoFicha().isAprovadaDoutorado(),0,0,false));
				obj.getPreenchimentoFicha().setParecerSegundoRelator(new ParecerDto(2,null,obj.getPreenchimentoFicha().isAprovada(),0,obj.getPreenchimentoFicha().isAprovadaDoutorado(),0,0,false));
			}
			
		}
	}
	
	/**
	 * Responsável por redirecionar para a página de listagem de avaliação de cursos novos
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String listarAvaliacaoCursosNovos() throws Exception{
		checkTransacao(TRANSACAO);
		
		obj = new FichaAvaliacaoProposta();
		
		consultador.setConsultador(this);
		consultador.reset();
		consultador.setObj(new FichaAvaliacaoProposta());
		consultador.setListagemCTC(false);
		consultador.setDescricaoListagem("Homologar Ficha de Avaliação de Cursos Novos");
		
		return consultador.consultar();
	}
	
	/**
	 * Responsável por redirecionar para a página de listagem de avaliação de programa
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String listarAvaliacaoPrograma() throws Exception{
		checkTransacao("avaliacaoPrograma_fichaAvaliacaoCTC_homologar");
		obj = new FichaAvaliacaoPrograma();
		
		consultador.setConsultador(this);
		consultador.reset();
		consultador.setObj(new FichaAvaliacaoPrograma());
		consultador.setListagemCTC(false);
		consultador.setDescricaoListagem("Homologar Ficha de Avaliação de Programas");
		
		return consultador.consultar();
	}
	
	/**
	 * Responsável por redirecionar para a página de listagem proposta Minter/Dinter
	 * 
	 * @return
	 */
	public String listarMinterDinter(){
		obj = new FichaAvaliacaoMinterDinter();
		return null;
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 * @throws DAOException 
	 */
	private boolean validate() throws DAOException{
		ListaMensagens lista = new ListaMensagens();
		
		if(isMudancaArea()){
			ValidatorUtil.validateRequired(area, "Área de conhecimento", lista);
		}else{
			if (!isAvaliacaoPrograma()){
				if (isHabilitaNotaCTC() || isAvaliacaoMinterDinter()) {
					if(obj.isPossuiMestrado()){
						ValidatorUtil.validateRequired(primeiroParecer.getNotaMestrado(), "Nota Parecer Um", lista);
						ValidatorUtil.validateRequired(segundoParecer.getNotaMestrado(), "Nota Parecer Dois", lista);
						ValidatorUtil.validateRequired(finalParecer.getNotaMestrado(), "Nota Parecer Final", lista);
					}
					if(obj.isPossuiDoutorado()){
						ValidatorUtil.validateRequired(primeiroParecer.getNotaDoutorado(), "Nota Parecer Um", lista);
						ValidatorUtil.validateRequired(segundoParecer.getNotaDoutorado(), "Nota Parecer Dois", lista);
						ValidatorUtil.validateRequired(finalParecer.getNotaDoutorado(), "Nota Parecer Final", lista);
					}
				} else if (!isHabilitaNotaCTC()) {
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
				
				ContextoAvaliacao clientela = getDao(ContextoAvaliacaoDao.class).findUltimaClientelaHomologacaoAtivaByPropostafase(getFichaProposta().getProposta().getId(), 
						SubtipoEtapa.ANALISE);
				
				if (ValidatorUtil.validateCampoDate(dataHomologacao, "Data da Homologação", lista)){
					if (clientela!=null && ValidatorUtil.isNotEmpty(clientela)){
						if (!CalendarUtil.isContidoPeriodo(dataHomologacao, clientela.getDataInicial(), clientela.getDataFinal()))
							lista.addErro("A data de homologação está fora do período da clientela de homologação da avaliação a qual a proposta faz parte ("
									+CalendarUtil.formatDate(clientela.getDataInicial())+" à "+CalendarUtil.formatDate(clientela.getDataFinal())+").");
					} else {
						lista.addErro("A proposta não está ativa em uma clientela de homologação.");
					}
				}
			} else {
				ValidatorUtil.validateRequired(primeiroParecer.getNotaMestrado(), "Nota Parecer Um", lista);
				ValidatorUtil.validateRequired(segundoParecer.getNotaMestrado(), "Nota Parecer Dois", lista);
				ValidatorUtil.validateRequired(finalParecer.getNotaMestrado(), "Nota Parecer Final", lista);
				
				ContextoAvaliacao clientela = getDao(ContextoAvaliacaoDao.class).findUltimaClientelaHomologacaoAtivaByProgramaPeriodo(getFichaPrograma().getPrograma().getId(), 
						obj.getFicha().getEtapa().getPeriodoAvaliacao().getId(), SubtipoEtapa.ANALISE);
				
				if (ValidatorUtil.validateCampoDate(dataHomologacao, "Data da Homologação", lista)){
					if (ValidatorUtil.isNotEmpty(clientela)){
						if (!CalendarUtil.isContidoPeriodo(dataHomologacao, clientela.getDataInicial(), clientela.getDataFinal()))
							lista.addErro("A data de homologação está fora do período da clientela de homologação da avaliação a qual o programa faz parte ("
									+CalendarUtil.formatDate(clientela.getDataInicial())+" à "+CalendarUtil.formatDate(clientela.getDataFinal())+").");
					} else {
						lista.addErro("O programa não está ativo em uma clientela de homologação.");
					}
				}
			}
			ValidatorUtil.validateRequired(primeiroParecer.getTexto(), "Justificativa Parecer Um", lista);
			ValidatorUtil.validateRequired(segundoParecer.getTexto(), "Justificativa Parecer Dois", lista);
			
		}
		ValidatorUtil.validateRequired(finalParecer.getTexto(), "Justificativa Parecer Final", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por salvar o parecer uma ficha de avaliação de uma área de avaliação
	 * 
	 * @return
	 * @throws SQLException 
	 * @throws IOException 
	 * @throws ArqException 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public String salvar(boolean isSalvamentoAutomatico, boolean isFichaEmUso) throws ConfiguracaoAmbienteException, ArqException, IOException, SQLException{
		
		try {
			checkTransacao(TRANSACAO);
			
			interrompeSalvamentoAutomatico = true;
			
			if (!primeiroParecer.equals(primeiroParecerBase)){
				primeiroParecer.setPessoa(getUsuarioLogado().getPessoaFisica().getId());
				primeiroParecerBase = CloneUtil.clone(primeiroParecer);
			}
			
			if (!segundoParecer.equals(segundoParecerBase)){
				segundoParecer.setPessoa(getUsuarioLogado().getPessoaFisica().getId());
				segundoParecerBase = CloneUtil.clone(segundoParecer);
			}
			
			if (obj.isAvaliacaoCursosNovos())
				verificarHabilitarNotaCTC();
			
			validaDataHomologacao();
			
			List<ParecerDto> pareceres = new ArrayList<ParecerDto>();
			pareceres.add(primeiroParecer);
			pareceres.add(segundoParecer);
			pareceres.add(finalParecer);
			
			obj.getPreenchimentoFicha().setNotaCtc(finalParecer.getNotaMestrado());
			obj.getPreenchimentoFicha().setNotaDoutoradoCtc(finalParecer.getNotaDoutorado());
			obj.getPreenchimentoFicha().setAprovadaCtc(finalParecer.isAprovacaoMestrado());
			obj.getPreenchimentoFicha().setAprovadaDoutoradoCtc(finalParecer.isAprovacaoDoutorado());
			obj.getPreenchimentoFicha().setJustificativaCtc(ParecerCtcHelper.parseTexto(pareceres));
			
			//faz o set da flag com a situação true, para atualizar o campo com o novo status de em uso.
			obj.getPreenchimentoFicha().setInUsoFichaCtc(isFichaEmUso);
			
			if (obj.isAvaliacaoCursosNovos())
				((FichaAvaliacaoProposta)obj).setDataHomologacao(dataHomologacao);
			else if (obj.isAvaliacaoPrograma())
				((FichaAvaliacaoPrograma)obj).setDataHomologacao(dataHomologacao);
			
			processador.salvarCTC(obj);
			deserealizarParecerCtc();
			consultador.setObj(obj);
			
			if(isAvaliacaoPrograma() && !isSalvamentoAutomatico)
				processador.notificarUsuario(obj, false);
			
			addMensagemInformacao("Ficha de Avaliação Salva com sucesso.");
			
			if(!isFichaEmUso) {
				return consultador.consultar();
			}
			
			return null;
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		} catch (Exception e) {
			LOG.error("Erro ao salvar Ficha Avaliação.", e.getMessage() );

		} finally {
			interrompeSalvamentoAutomatico = false;
		}
		return null;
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
		        if ("Sim".equals(subItem.getAvaliacao().getNome())) {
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
			checkTransacao(TRANSACAO);
			
			interrompeSalvamentoAutomatico = true;
			
			processador.validarDiligenciaEmAndamento(obj);
			
			if(isDiligencia())
				return verificarNecessidadeDiligencia();
			
			if(!validate())
				return null;
			
			if (!primeiroParecer.equals(primeiroParecerBase)){
				primeiroParecer.setPessoa(getUsuarioLogado().getPessoaFisica().getId());
				primeiroParecerBase = CloneUtil.clone(primeiroParecer);
			}
			
			if (!segundoParecer.equals(segundoParecerBase)){
				segundoParecer.setPessoa(getUsuarioLogado().getPessoaFisica().getId());
				segundoParecerBase = CloneUtil.clone(segundoParecer);
			}
			
			if (!isAvaliacaoPrograma())
				verificarHabilitarNotaCTC();

			validaDataHomologacao();
			
			List<ParecerDto> pareceres = new ArrayList<ParecerDto>();
			pareceres.add(primeiroParecer);
			pareceres.add(segundoParecer);
			pareceres.add(finalParecer);
			
			finalParecer.setPessoa(getUsuarioLogado().getPessoaFisica().getId());
			obj.getPreenchimentoFicha().setPessoaRelator(getUsuarioLogado().getPessoaFisica());
			
			obj.getPreenchimentoFicha().setJustificativaCtc(ParecerCtcHelper.parseTexto(pareceres));
			
			//07/07/23 - Atributo para indicar o uso da ficha pelo consultor. Atribui false para liberar a ficha.
			obj.getPreenchimentoFicha().setInUsoFichaCtc(false);
			
			if(!isMudancaArea()){
				
				if (!isAvaliacaoPrograma()){
					if(obj.isPossuiMestrado()){
						obj.getPreenchimentoFicha().setAprovadaCtc(finalParecer.isAprovacaoMestrado());
						obj.getPreenchimentoFicha().setNotaCtc(finalParecer.getNotaMestrado());
					}
					
					if(obj.isPossuiDoutorado()){
						obj.getPreenchimentoFicha().setAprovadaDoutoradoCtc(finalParecer.isAprovacaoDoutorado());
						obj.getPreenchimentoFicha().setNotaDoutoradoCtc(finalParecer.getNotaDoutorado());
					}
					
					((FichaAvaliacaoProposta)obj).setDataHomologacao(dataHomologacao);
				} else {
					obj.getPreenchimentoFicha().setAprovadaCtc(finalParecer.isAprovacaoMestrado());
					obj.getPreenchimentoFicha().setNotaCtc(finalParecer.getNotaMestrado());
					((FichaAvaliacaoPrograma)obj).setDataHomologacao(dataHomologacao);
				}
				processador.homologarCTC(obj);
			}else{
				getFichaProposta().getProposta().setJustificativa(finalParecer.getTexto());
				processador.solicitarMudancaAreaPropostaConsultor(obj, getFichaProposta().getProposta(), area, true);
			}
			
			if(isAvaliacaoPrograma()) {
				deserealizarParecerCtc();
				processador.notificarUsuario(obj, true);
			}
			
			addMensagemInformacao("Ficha de Avaliação homologada com sucesso.");
			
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
	 * 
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
							TipoEtapa.AVALIACAO,
							null);
			if (ValidatorUtil.isEmpty(diligencia))
				paginaSaida = diligenciaProposta.iniciarDiligencia(obj, TipoEtapa.HOMOLOGACAO_CTC, SubtipoEtapa.ANALISE);
			else {
				boolean existeComissao = false;
				boolean existeDocumental = false;
				boolean existeVisita = false;
				
				for (AbstractDiligencia dilProp : diligencia) {
					
					for ( SubDiligencia sub : dilProp.getSubDiligencias()){
						if (sub.getTipoSubDiligencia().isSubDiligenciaDocumental())
							existeDocumental = true;
						else if (sub.getTipoSubDiligencia().isSubDiligenciaVisita())
							existeVisita = true;
						else if (sub.getTipoSubDiligencia().isSubDiligenciaComissao())
							existeComissao = true;
					}
				}
				
				if (existeDocumental && existeVisita && existeComissao){
					addMensagemErro("Todas diligências possíveis já foram criadas para a ficha.");
				} else {
					paginaSaida = diligenciaProposta.iniciarDiligencia(obj, TipoEtapa.HOMOLOGACAO_CTC, SubtipoEtapa.ANALISE);
				}
			}
		}
		
		return paginaSaida;
	}
	
	/**
	 * Atualiza o combo do aprovado com base na nota
	 * 
	 * @param e
	 */
	public void atualizarComboSimNao(AjaxBehaviorEvent e){
		if (!isAvaliacaoPrograma()){
			if (consultador.isDiligencia()) {
				if(obj.isPossuiMestrado())
					finalParecer.setAprovacaoMestrado(obj.getPreenchimentoFicha().isAprovadaAposDiligencia());
				
				if(obj.isPossuiDoutorado())
					finalParecer.setAprovacaoDoutorado(obj.getPreenchimentoFicha().isAprovadaDoutoradoAposDiligencia());
				
			}else {
				if(obj.isPossuiMestrado())
					finalParecer.setAprovacaoMestrado(obj.getPreenchimentoFicha().isAprovada());
				
				if(obj.isPossuiDoutorado())
					finalParecer.setAprovacaoDoutorado(obj.getPreenchimentoFicha().isAprovadaDoutorado());				
			}
		} else {
			finalParecer.setAprovacaoMestrado(finalParecer.getNotaMestrado() > 2);
			if (getFichaPrograma().isDesmembramentoCursoCtc() && finalParecer.getNotaMestrado() != 3)
				getFichaPrograma().setDesmembramentoCursoCtc(false);
		}
	}
	
	/**
	 * Atualiza o combo do aprovado com base na nota
	 * 
	 * @param e
	 */
	public void atualizarComboSimNaoPrimeiroParecer(AjaxBehaviorEvent e){
		if (!isAvaliacaoPrograma()){
			if(obj.isPossuiMestrado())
				primeiroParecer.setAprovacaoMestrado(primeiroParecer.getNotaMestrado() > 2);
				
			if(obj.isPossuiDoutorado())
				primeiroParecer.setAprovacaoDoutorado(primeiroParecer.getNotaDoutorado() > 2);
		} else {
			primeiroParecer.setAprovacaoMestrado(primeiroParecer.getNotaMestrado() > 2);
		}
		verificarPareceresIguais();
	}
	
	/**
	 * Atualiza o combo do aprovado com base na nota
	 * 
	 * @param e
	 */
	public void atualizarComboSimNaoSegundoParecer(AjaxBehaviorEvent e){
		if (!isAvaliacaoPrograma()){
			if(obj.isPossuiMestrado())
				segundoParecer.setAprovacaoMestrado(segundoParecer.getNotaMestrado() > 2);
				
			if(obj.isPossuiDoutorado())
				segundoParecer.setAprovacaoDoutorado(segundoParecer.getNotaDoutorado() > 2);
		} else {
			segundoParecer.setAprovacaoMestrado(segundoParecer.getNotaMestrado() > 2);
		}
		verificarPareceresIguais();
	}
	
	public boolean isExibiDesmembramentoCursoCTCPreenchimento(){
		if (isAvaliacaoPrograma()){
			Map<Long,Long> mapaGrauCurso = getFichaPrograma().getPrograma().mapCursosGrauId();
			return (finalParecer.getNotaMestrado() == 3 
					&& (mapaGrauCurso.containsKey(GrauAcademico.MESTRADO_ACADEMICO) && mapaGrauCurso.containsKey(GrauAcademico.DOUTORADO)));
			
		}
		return false;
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
		List<SelectItem> recomendacoes = new ArrayList<>();
		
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
			return (Integer.valueOf(ParametroAvaliacaoHelper.getInstance().getObjetoParametro(ParametrosGeraisAvaliacao.SALVAMENTO_AUTOMATICO_FICHA_HOMOLOGACAO_CTC).getValor()))*1000;
		} catch (DAOException e) {
			LOG.error("Erro ao recuperar Intervalo Salvamento Automatico.", e);
			return 0;
		}
	}
	
	public boolean isSalvamentoAutomaticoaAtivado(){
		try {
			return ParametroAvaliacaoHelper.getInstance().getObjetoParametro(ParametrosGeraisAvaliacao.SALVAMENTO_AUTOMATICO_FICHA_HOMOLOGACAO_CTC).isAtivo();
		} catch (DAOException e) {
			LOG.error("Erro ao recuperar Intervalo Salvamento Automatico.", e);
			return false;
		}
	}
	
	public void salvamentoAutomatico(ActionEvent e){
		if (!isExecutaSalvamentoAutomatico())
			return;
		
		if (interrompeSalvamentoAutomatico)
			return;
		
		if(!consultador.isHomologar())
			return;
		
		try {
			
			this.salvar(true,true);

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

	public AreaConhecimento getArea() {
		return area;
	}

	public void setArea(AreaConhecimento area) {
		this.area = area;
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
	
}