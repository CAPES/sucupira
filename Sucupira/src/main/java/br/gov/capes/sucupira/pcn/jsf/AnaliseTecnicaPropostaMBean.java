package br.gov.capes.sucupira.pcn.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.negocio.CalendarioPropostaHelper;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorPropostaPrograma;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

/**
 * MBean responsável em manipular as operações de proposta de Análise Técnica
 * 
 * @author Taeko Elias
 *
 */
@Named
@SessionScoped
public class AnaliseTecnicaPropostaMBean extends ProgramaIesMBean<PropostaPrograma> implements ConsultadorProposta {

	private final static String ANALISE = "/cursos_novos/proposta/formAnaliseTecnica";

	private final static String CONSULTAR = "/cursos_novos/proposta/consultaAnaliseTecnica";
	
	private final static String TRANSACAO = "gestaoCursosNovos_configuracoes_analiseTecnica";
	
	/** Indica o arquivo anexado */
	private UploadedFile anexo;
	
	/** Responsável por realizar as as validações de regra de negócio de proposta de 
	 * programas */
	@EJB
	private ProcessadorPropostaPrograma processador;
	
	/** Resposável por fazer a validação de CPF e senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/** Responsável por realizar uma consulta geral das propostas de cursos novos  */
	@Inject
	private ConsultadorPropostaMBean consultador;
	
	/** Repsonsável pelas operações referente a arquivo */
	@Inject
	private ArquivoMBean arquivoMBean;
	
	@Inject
	private PropostaProgramaDao dao;
	
	/** Variaveis da consulta */

	private Long numSol = null;
	private Long anoSol = null;
	private List<InstituicaoEnsino> listaIes = new ArrayList<InstituicaoEnsino>();
	private String nomePrograma = null;
	private Long idModalidade = null;
	private Long idCalendario = null;
	private List<Long> idSituacao = null;
	private Long idAreaAvaliacao = null;
	private Date periodoInicial = null;
	private Date periodoFinal = null;
	
	private boolean mostraEstorno;
	
	/**
	 * Construtor padrão
	 */
	public AnaliseTecnicaPropostaMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		obj = new PropostaPrograma();
		
		numSol = null;
		anoSol = null;
		listaIes = new ArrayList<InstituicaoEnsino>();
		nomePrograma = null;
		idModalidade = null;
		idCalendario = null;
		idSituacao = new ArrayList<Long>();
		idAreaAvaliacao = null;
		periodoInicial = null;
		periodoFinal = null;
		
		mostraEstorno = false;
		
		setPaginacao(new PaginacaoListagem(1));
	}
	
	/**
	 * Responsável por iniciar a análise técnica
	 * 
	 * @param proposta
	 * @return
	 * @throws Exception
	 */
	public String preAnalisar(PropostaPrograma proposta) throws Exception{
		checkTransacao(TRANSACAO);
		
		reset();
		iniciarOperacao();
		
		obj = proposta;
		consultador.recuperarDadosProposta(obj);
		
		return redirect(ANALISE);
	}
	
	/**
	 * Método responsável pela análise técnica 
	 * 
	 * @return
	 * @throws Exception
	 */
	public String listarAnalisar() throws Exception {
		checkTransacao(TRANSACAO);
		
		consultador.reset();
		
		consultador.setConsultador(this);
		consultador.setAnalisar(true);

		consultador.setExibirAvaliacao(false);
		consultador.getTiposSituacoes().add(new TipoSituacaoProposta(TipoSituacaoProposta.HOMOLOGADA_PRO_REITOR, 
																	 TipoSituacaoProposta.HOMOLOGADA_PRO_REITOR_DESC));
		consultador.getTiposSituacoes().add(new TipoSituacaoProposta(TipoSituacaoProposta.PRAZO_RESPOSTA_DILIGENCIA_TECNICA_EXPIRADO, 
																	 TipoSituacaoProposta.PRAZO_RESPOSTA_DILIGENCIA_TECNICA_EXPIRADO_DESC));
		consultador.setRelatorio(true);
		consultador.setExibirColunaEmDiligencia(true);
		
		return consultador.consultar();
	}

	@Override
	public String iniciarConsulta() throws ArqException {
		checkTransacao(TRANSACAO);
		
		consultador.reset();
		consultador.setExibirAvaliacao(false);
		consultador.setRelatorio(true);
		consultador.setConsultador(this);
		consultador.setExibirColunaEmDiligencia(true);
		consultador.setExibirTipoRelatorio(true);
		
		List<TipoSituacaoProposta> tipos = new ArrayList<TipoSituacaoProposta>();
		tipos.add(getGenericDao().findByPrimaryKey(TipoSituacaoProposta.class, TipoSituacaoProposta.VALIDADO_TECNICAMENTE));
		tipos.add(getGenericDao().findByPrimaryKey(TipoSituacaoProposta.class, TipoSituacaoProposta.VALIDADO_TECNICAMENTE_PENDENCIAS));
		tipos.add(getGenericDao().findByPrimaryKey(TipoSituacaoProposta.class, TipoSituacaoProposta.EM_DILIGENCIA_TECNICA));
		
		consultador.setTiposSituacoes(tipos);
		
		return redirect(CONSULTAR);
	}

	@Override
	public String finalizarConsulta() throws ArqException {
		checkTransacao(TRANSACAO);
		iniciarOperacao();
		return redirect(ANALISE);
	}
	
	@Override
	public void recuperarDadosProposta() throws DAOException{
		consultador.recuperarDadosProposta(obj);
	}
	
	public String consultarPropostas() throws Exception{

		erros = new ListaMensagens();
		numSol = null;
		anoSol = null;
		listaIes = new ArrayList<InstituicaoEnsino>();
		nomePrograma = null;
		idModalidade = null;
		idCalendario = null;
		idSituacao = new ArrayList<Long>();
		idAreaAvaliacao = null;
		periodoInicial = null;
		periodoFinal = null;
		
		setPaginacao(new PaginacaoListagem(1));
		
		if(consultador.isCheckNumeroAno()) {
			if(ValidatorUtil.isEmpty(consultador.getNumero()) && ValidatorUtil.isEmpty(consultador.getAno())){
				ValidatorUtil.validateRequiredFiltroBusca(consultador.getNumero(), "Número", erros);
				ValidatorUtil.validateRequiredFiltroBusca(consultador.getAno(), "Ano", erros);
			}
			if(ValidatorUtil.isNotEmpty(consultador.getNumero()))
				numSol = consultador.getNumero();
			
			if(ValidatorUtil.isNotEmpty(consultador.getAno()))
				anoSol = consultador.getAno().longValue();
		}

		if(consultador.isCheckIes()){
			ValidatorUtil.validateRequiredFiltroBusca(consultador.getIes(), "Instituição de Ensino", erros);
			listaIes.add(consultador.getIes());
		}else
			listaIes.addAll(consultador.getInstituicoesEnsino());

		if(consultador.isCheckPrograma()){
			ValidatorUtil.validateRequiredFiltroBusca(consultador.getPrograma(), "Programa", erros);
			nomePrograma = consultador.getPrograma();
		}

		if(consultador.isCheckModalidade()){
			ValidatorUtil.validateRequiredFiltroBusca(consultador.getModalidade(), "Modalidade", erros);
			idModalidade = consultador.getModalidade().getId();
		}

		if(consultador.isCheckCalendario()){
			ValidatorUtil.validateRequiredFiltroBusca(consultador.getCalendario(), "Calendário", erros);
			idCalendario = consultador.getCalendario().getId();
		}

		if(consultador.isCheckSituacao()){
			ValidatorUtil.validateRequiredFiltroBusca(consultador.getSituacao(), "Situação", erros);
			idSituacao = new ArrayList<Long>();
			idSituacao.add(consultador.getSituacao().getId());
		} else if (consultador.getTiposSituacoes() != null && !consultador.getTiposSituacoes().isEmpty())
			idSituacao = SucupiraUtil.getIdsObjetos(consultador.getTiposSituacoes());

		if(consultador.isCheckAreaAvaliacao()){
			ValidatorUtil.validateRequiredFiltroBusca(consultador.getAreaAvaliacao(), "Área de Avaliação", erros);
			idAreaAvaliacao = consultador.getAreaAvaliacao().getId();
		}
		
		if(consultador.isCheckPeriodo()){
			
			if (ValidatorUtil.isEmpty(consultador.getDataInicial()) && ValidatorUtil.isEmpty(consultador.getDataFinal()))
				erros.addErro(MensagensArquitetura.DATA_OBRIGATORIA_INVALIDA, "Período da Solicitação");
			else {
				periodoInicial = consultador.getDataInicial();
				periodoFinal = consultador.getDataFinal();
				ValidatorUtil.validaDatasNoPeriodoInformado(consultador.getDataInicial(), consultador.getDataFinal(), "Período da Solicitação", erros);
				ValidatorUtil.validaOrdemTemporalDatas(consultador.getDataInicial(), consultador.getDataFinal(), true, "Período da Solicitação", erros);
			}
		}

		if(!erros.isEmpty()){
			addMensagens(erros);
			return null;
		}
		
		
		if(consultador.getTipoExibicaoRelatorio().equals("xls")){
			return gerarXLS();
		}
		
		carregarDadosListagem();
		
		if (consultador.getMapaPropostas().isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return CONSULTAR;
	}
	
	@Override
	public void carregarDadosListagem() throws Exception {
		
		consultador.setMapaPropostas(dao.findPropostaAnaliseTecnica(numSol, anoSol, listaIes, nomePrograma, idModalidade, idCalendario, idSituacao, idAreaAvaliacao, periodoInicial, periodoFinal, getPaginacao()));
		if (!consultador.getMapaPropostas().isEmpty())
			consultador.setListaInstituicao(new ArrayList<InstituicaoEnsino>(consultador.getMapaPropostas().keySet()));
	}
	
	private String gerarXLS() throws DAOException, IOException{
		
		Map<InstituicaoEnsino, List<PropostaPrograma>> mapaRelatorio = dao.findPropostaAnaliseTecnica(numSol, anoSol, listaIes, nomePrograma, idModalidade, idCalendario, idSituacao, idAreaAvaliacao, periodoInicial, periodoFinal, null);
		
		if (mapaRelatorio.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		List<String[]> linhas = new ArrayList<String[]>();
		linhas.add(new String[]{"Número","Ano","Programa","Instituição de Ensino", "Sigla","Coordenador", "Área de Avaliação",  "Modalidade",  "Situação Atual", "Passou por Diligência Técnica?"});

		for (Entry<InstituicaoEnsino, List<PropostaPrograma>> entry : mapaRelatorio.entrySet()){
			
			for (PropostaPrograma p : entry.getValue()){
			
			linhas.add(new String[]{Long.toString(p.getNumero()),
									Long.toString(p.getAno()),
									p.getDescricaoPrograma(),
									entry.getKey().getNmPessoa(),
									entry.getKey().getSgInstituicaoEnsino(),
									p.getPessoa().getNmPessoa(),
									p.getAreaAvaliacao().getNome(),
									p.getModalidade().getNome(),
									p.getSituacao().getTipo().getNome(),
									consultador.propostaEmDiligenciaTecnica(p)});
			}
		}
		
		return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos.
	 * 
	 * @param justificar : Campo justificativa é obrigatório?
	 * @return
	 * @throws Exception 
	 */
	public boolean validate(boolean justificar) throws Exception{
		ListaMensagens lista = new ListaMensagens();
		
		if (justificar){
		
			ValidatorUtil.validateRequired(obj.getJustificativa(), "Justificativa", lista);
			
		}
		
		if(!ValidatorUtil.isEmpty(obj.getJustificativa())){
			
			ValidatorUtil.validateMaxCaracteres(obj.getJustificativa(), 4000, "Justificativa", lista);	
			
		} else if (ValidatorUtil.isEmpty(obj.getJustificativa()) && !justificar){
			
			obj.setJustificativa(" ");
			
		}
		
		if(anexo != null && !mostraEstorno){
			if(anexo.getSize() > 5242880)		
				lista.addErro("Não é possível anexar um arquivo cujo tamaho seja superior a 5MB");
			
			Arquivo arquivo = new Arquivo(anexo);
			if(!arquivoMBean.existeExtensaoArquivo(arquivo))
				lista.addErro("Não é possível anexar um arquivo com extensão ." + arquivo.getExtensao());
		}	
		
		confirm.validate(lista);
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		else 
			return false;
	}
	
	/**
	 * Responsável por realizar a análise técnica da proposta do novo curso
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String validar() throws Exception{
		
		if (!validate(false))
			return null;
		
		if(anexo != null)
			obj.setArquivoAnalise(new Arquivo(anexo));
		
		processador.atualizarSituacao(obj, TipoSituacaoProposta.VALIDADO_TECNICAMENTE);
		
		addMensagemInformacao("A proposta foi validada com sucesso.");
		
		finalizarOperacao();
		
		return cancelar();
	}
	
	/**
	 * Responsável por realizar a análise técnica quando a pendencias sobre a 
	 * proposta do novo curso
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String validarPendencias() throws Exception{
		
		if (!validate(true))
			return null;
		
		if(anexo != null)
			obj.setArquivoAnalise(new Arquivo(anexo));
		
		processador.atualizarSituacao(obj, TipoSituacaoProposta.VALIDADO_TECNICAMENTE_PENDENCIAS);
		
		addMensagemInformacao("A proposta foi validada com pendências.");
		
		finalizarOperacao();
		
		return cancelar();
	}
	
	/**
	 * Responsável por realizar o retorno da proposta quando esta não é aprovada na 
	 * análise técnica
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String criarDiligencia() throws Exception{

		if (!validate(true))
			return null;
		
		if(anexo != null)
			obj.setArquivoAnalise(new Arquivo(anexo));
		
		processador.atualizarSituacao(obj, TipoSituacaoProposta.EM_DILIGENCIA_TECNICA);
		
		addMensagemInformacao("A diligência técnica foi criada com sucesso.");
		
		finalizarOperacao();
		
		return cancelar();
	}
	
	/**
	 * Responsável por realizar a recusa da proposta na análise técnica
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String recusar() throws Exception{

		if (!validate(true))
			return null;
		
		if(anexo != null)
			obj.setArquivoAnalise(new Arquivo(anexo));
		
		processador.atualizarSituacao(obj, TipoSituacaoProposta.RECUSADA_CAPES);
		
		addMensagemInformacao("A proposta foi recusada com sucesso.");
		
		finalizarOperacao();
		
		return cancelar();
	}
	
	/**
	 * Método responsável por realizar o estorno da proposta durante a fase de análise técnica para que o proponente possa
	 * complementar as informações da proposta.
	 * 
	 * @return
	 * @throws Exception
	 */
	public String estornar() throws Exception {
		String msg = "Não é possível estornar a proposta, pois o calendário associado não se encontra vigente.";
		
		obj.setCalendario(getGenericDao().findByPrimaryKey(obj.getCalendario())); 

		ListaMensagemNegocio erros = CalendarioPropostaHelper.validaPeriodoCalendarioSubmissaoProposta(obj, msg);
		if(erros != null && !erros.isEmpty()){
			addMensagemErro(erros);
			return null;
		}
		
		if (!validate(true))
			return null;
		
		processador.atualizarSituacao(obj, TipoSituacaoProposta.ESTORNADA_ANALISE_TECNICA);
		
		addMensagemInformacao("A proposta foi estornada para o proponente com sucesso.");
		
		finalizarOperacao();
		
		return cancelar();
	}
	
	/**
	 * Responsável por retornar a quantidade de propostas disponíveis para análise técnica
	 * 
	 * @return
	 */
	public long getHomologadosProReitor(){
		long homProReitor = getDao(PropostaProgramaDao.class).qtdSolicitacoesPropostaCursosNovos(Boolean.TRUE, null, TipoSituacaoProposta.HOMOLOGADA_PRO_REITOR);
		long prazoExpirado = getDao(PropostaProgramaDao.class).qtdSolicitacoesPropostaCursosNovos(Boolean.TRUE, null, TipoSituacaoProposta.PRAZO_RESPOSTA_DILIGENCIA_TECNICA_EXPIRADO);
		return homProReitor + prazoExpirado;
	}

	public UploadedFile getAnexo() {
		return anexo;
	}

	public void setAnexo(UploadedFile anexo) {
		this.anexo = anexo;
	}
	
	public int getQteTotalPropostas(){
		return getPaginacao().getTotalRegistros();
	}

	public boolean isMostraEstorno() {
		return mostraEstorno;
	}

	public void setMostraEstorno(boolean mostraEstorno) {
		this.mostraEstorno = mostraEstorno;
	}
}
