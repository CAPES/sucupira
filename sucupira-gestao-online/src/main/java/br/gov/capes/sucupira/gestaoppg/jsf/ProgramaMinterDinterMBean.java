package br.gov.capes.sucupira.gestaoppg.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.event.ActionEvent;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.ListDataModel;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterInstituicao;
import org.apache.myfaces.custom.fileupload.UploadedFile;
import org.cadastrodocumentos.execoes.ServicoDocumentosException;
import org.omnifaces.cdi.ViewScoped;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.dominio.EntidadeArquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.interfaces.ComponenteFileUploadListener;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.MunicipioDao;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dao.UFDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Municipio;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.jsf.ComponenteCadastroPessoaMBean;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaMinterDinterDao;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterCoordenadorPromotor;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterCoordenadorReceptor;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterDetalhamento;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterDocumento;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterInstituicao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorProgramaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.validador.ProgramaMinterDinterValidador;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por realizar as operações de manutenção de programas Minter/Dinter
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@ViewScoped
public class ProgramaMinterDinterMBean extends SucupiraMBean<ProgramaMinterDinter> implements ComponenteFileUploadListener {
	
	public final static String TRANSACAO_GERENCIAR = "gestaoppg.minterDinter.gerenciar";
	
	public final static String TRANSACAO_LISTAR_VISUALIZAR = "gestaoppg_minterDinter_listarVisualizar";
	
	public final static String INDEX = "/gestaoppg/index";
	
	public final static String CADASTRAR = "/gestaoppg/minter_dinter/formMinterDinter";
	
	public final static String LISTAGEM = "/gestaoppg/minter_dinter/listaMinterDinter";
	
	public final static String VISUALIZAR = "/gestaoppg/minter_dinter/viewMinterDinter";
	
	/** Realiza as validações das regras de negócios */
	@EJB
	private ProcessadorProgramaMinterDinter processador;
	
	/** Responsável por realizar as consultas de programas interistitucionais */
	@Inject
	private ProgramaMinterDinterDao dao;
	
	@Inject
	private ComponenteCadastroPessoaMBean componenteCadastroPessoa;
	
	@Inject
	private ProgramaMinterDinterValidador validador;
	
	/** Indica se a consulta é pelo nome do programa */
	private boolean checkPrograma;
	
	/**	Indica se a consulta é pela área de avaliação */
	private boolean checkAreaAvaliacao;
	
	/** Indica se a consulta é pela Intituição Mantenedora */
	private boolean checkIesMantenedora;
	
	/** Indica se a consulta é pela Intituição Receptora */
	private boolean checkIesReceptora;
	
	/** Indica se a consulta é pelo tipo do programa */
	private boolean checkTipo;
	
	/** Indica se a consulta é pelo período de vigência */
	private boolean checkPeriodo;
	
	/** Indica o nome do programa informado na consulta */
	private String nomePrograma;
	
	private InstituicaoEnsino iesPromotora;
	
	private PessoaJuridica iesReceptora;
	
	/**	Utilizado para auxiliar na consulta */
	private AreaAvaliacao areaAvaliacao;

	private TipoMinterDinter tipo;
	
	private Date inicio;
	
	private Date fim;
	
	/** Indica os programas encontrados na consulta */
	private List<ProgramaMinterDinter> programas;
	
	/** Indica o arquivo anexado */
	private UploadedFile uploaded;
	
	/** Repsonsável pelas operações referente a arquivo */
	@Inject
	private ArquivoMBean arquivoMBean;
	
	private boolean exibirTipoRelatorio;
	
	private String tipoExibicao;
	
	private long idTipoConsulta;
	private String nomeConsulta;
	private long idAreaAvaliacaoConsulta;
	private long idIesMantenedoraConsulta;
	private long idIesReceptoraConsulta;
	private Date inicioConsulta;
	private Date fimConsulta;

	private PessoaJuridica instReceptora;

	private MinterDinterInstituicao minterDinterInstituicao;
	
	private MinterDinterCoordenadorPromotor coordenadorPromotor;
	
	private MinterDinterCoordenadorReceptor coordenadorReceptor;
	
	private MinterDinterDetalhamento detalhamento;
	
	@PostConstruct
	public void init() throws NegocioException {
		reset();
		
		if (isExisteParametro("operacao")) {
			String operacao = getParameter("operacao");
			if (operacao.equalsIgnoreCase("alteracao") && isExisteParametro("id_programa_minter_dinter")) {
				preAlterar();
			} else if (operacao.equalsIgnoreCase("visualizacao") && isExisteParametro("id_programa_minter_dinter")) {
				visualizar();
			}
		}
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		obj = new ProgramaMinterDinter();
		
		minterDinterInstituicao = null;
		coordenadorPromotor = new MinterDinterCoordenadorPromotor();
		coordenadorReceptor = new MinterDinterCoordenadorReceptor();
		detalhamento = new MinterDinterDetalhamento();
		uploaded = null;
		
		tipo = new TipoMinterDinter();
		nomePrograma = null;
		iesReceptora = new PessoaJuridica();
		iesPromotora = new InstituicaoEnsino();
		areaAvaliacao = new AreaAvaliacao();
		inicio = fim = null;
		
		programas = new ArrayList<ProgramaMinterDinter>();
		model = new ListDataModel<ProgramaMinterDinter>(programas);
		
		checkTipo = false;
		checkPrograma = false;
		checkAreaAvaliacao = false;
		checkIesMantenedora = false;
		checkIesReceptora = false;
		checkPeriodo = false;
		nomePrograma = "";
		
		exibirTipoRelatorio = true;
		tipoExibicao = "html";

		instReceptora = new PessoaJuridica();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
		
		componenteCadastroPessoa.init();
		componenteCadastroPessoa.setRenderizaEmail(true);
		componenteCadastroPessoa.setRenderizaAbreviatura(true);
		componenteCadastroPessoa.setRenderizalabelIdentificador(true);
		componenteCadastroPessoa.setRenderizalabelNumero(true);
		
	}
	
	public void atualizarValoresPessoa(AjaxBehaviorEvent e) throws DAOException {
		coordenadorReceptor = new MinterDinterCoordenadorReceptor();
		
		componenteCadastroPessoa.atualizarValoresPessoa(e);
		
		if (ValidatorUtil.isNotEmpty(componenteCadastroPessoa.getPessoaFisica())) {
			componenteCadastroPessoa.setAbreviaturas(getDao(NomeAbntDao.class).findProjetadoByPessoaFisica(componenteCadastroPessoa.getPessoaFisica().getId()));
			componenteCadastroPessoa.setDisableDados(true);
		} else {
			componenteCadastroPessoa.setAbreviaturas(new ArrayList<NomeAbnt>());
			
			if(componenteCadastroPessoa.getPessoaFisica().getPais() == null) {
				componenteCadastroPessoa.getPessoaFisica().setPais(new Pais());
			}

			if(componenteCadastroPessoa.getIdentificadorRegistrado().getPaisExpedidor() == null) {
				componenteCadastroPessoa.getIdentificadorRegistrado().setPaisExpedidor(new Pais());
			}
			
			componenteCadastroPessoa.setDisableDados(false);
		}
	}
	
	public void iniciaAddIesReceptora(ActionEvent e) {
		minterDinterInstituicao = new MinterDinterInstituicao();
		coordenadorReceptor = new MinterDinterCoordenadorReceptor();
		componenteCadastroPessoa.init();
	}
	
	public void iniciaAlteracaoIesReceptora(ActionEvent e) {
		long idIesReceptora = getParameterLong("id_ies_receptora");
		
		for (MinterDinterInstituicao iesR : obj.getInstituicoes()) {
			if (iesR.getInstituicao().getId() == idIesReceptora) {
				minterDinterInstituicao = CloneUtil.clone(iesR);
				break;
			}
		}
		
		componenteCadastroPessoa.init();
		
		if (minterDinterInstituicao.getCoordenadorAtual() != null) {
			coordenadorReceptor = CloneUtil.cloneCloneable(minterDinterInstituicao.getCoordenadorAtual());
			
			componenteCadastroPessoa.setPessoaFisica(coordenadorReceptor.getCoordenador());
			
			componenteCadastroPessoa.setIdentificadorRegistrado(new IdentificadorRegistrado());
			componenteCadastroPessoa.getIdentificadorRegistrado().setTipoIdentificadorRegistrado(
					new TipoIdentificadorRegistrado(coordenadorReceptor.getCoordenador().getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId()));
			componenteCadastroPessoa.getIdentificadorRegistrado().setNumeroIdentificadorRegistrado(
					coordenadorReceptor.getCoordenador().getIdentificadorRegistrado().getNumeroIdentificadorRegistrado());
			componenteCadastroPessoa.getIdentificadorRegistrado().setPaisExpedidor(
					new Pais(coordenadorReceptor.getCoordenador().getIdentificadorRegistrado().getPaisExpedidor().getId()));
			
			componenteCadastroPessoa.setCorreioEletronico(CloneUtil.clone(coordenadorReceptor.getCoordenador().getCorreioEletronico()));
			componenteCadastroPessoa.setAbreviaturas(coordenadorReceptor.getCoordenador().getNomesAbreviados());
			
			if (ValidatorUtil.isNotEmpty(coordenadorReceptor.getCoordenador()))
				componenteCadastroPessoa.setDisableDados(true);
		}
	}
	
	public void alteraIesReceptora(ActionEvent e) {
		
		coordenadorReceptor.setCoordenador(componenteCadastroPessoa.getPessoaFisica());
		coordenadorReceptor.getCoordenador().setIdentificadorRegistrado(componenteCadastroPessoa.getIdentificadorRegistrado());
		coordenadorReceptor.getCoordenador().setCorreioEletronico(componenteCadastroPessoa.getCorreioEletronico());
		coordenadorReceptor.getCoordenador().setNomesAbreviados(componenteCadastroPessoa.getAbreviaturas());
		
		ListaMensagens errosReceptora = validador.validaInstituicaoReceptora(minterDinterInstituicao, coordenadorReceptor);
		if (!errosReceptora.isEmpty()){
			addMensagens(errosReceptora);
			return;
		}
		
		boolean isIesNova = true;
		for (MinterDinterInstituicao iesR : obj.getInstituicoes()) {
			if (iesR.getInstituicao().getId() == minterDinterInstituicao.getInstituicao().getId()) {
				iesR.setCoordenadorAtual(CloneUtil.clone(coordenadorReceptor));
				isIesNova = false;
				break;
			}
		}
		
		if (isIesNova) {
			minterDinterInstituicao.setCoordenadorAtual(coordenadorReceptor);
			obj.getInstituicoes().add(minterDinterInstituicao);
		}
		
		finalizaOperacaoIesReceptora(null);
	}
	
	public void finalizaOperacaoIesReceptora(ActionEvent e) {
		coordenadorReceptor = new MinterDinterCoordenadorReceptor();
		minterDinterInstituicao = null;
		componenteCadastroPessoa.init();
	}
	
	public void selecionarCoordenador(AjaxBehaviorEvent e) throws DAOException, ConfiguracaoAmbienteException{
		
		carregarDadosCoordenadorPromotor(coordenadorPromotor);
	}
	
	private void carregarDadosCoordenadorPromotor(MinterDinterCoordenadorPromotor coordenadorPromotor){
		coordenadorPromotor.setCoordenador((getDao(PessoaDao.class).findPessoaFisicabyId(coordenadorPromotor.getCoordenador().getId())));
		coordenadorPromotor.getCoordenador().setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class)
				.findByPessoaTipoIdentificador(coordenadorPromotor.getCoordenador().getId(), TipoIdentificadorRegistrado.CPF));
		coordenadorPromotor.getCoordenador().setCorreioEletronico(new CorreioEletronico());
		coordenadorPromotor.getCoordenador().getCorreioEletronico().setDsCorreioEletronico(getDao(CorreioEletronicoDao.class)
				.findEmailPrincipal(coordenadorPromotor.getCoordenador().getId()));
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 * @throws ServicoDocumentosException 
	 * @throws SQLException 
	 * @throws DAOException 
	 * @throws IOException 
	 */
	private boolean validate() throws DAOException, SQLException, ServicoDocumentosException, IOException {	
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getCodigoProposta(), "Número da Projeto", lista);
		ValidatorUtil.validateMaxCaracteres(obj.getCodigoProposta(), 15, "Número da Projeto", lista);
		
		ValidatorUtil.validateCampoDate(obj.getInicio(), "Início da Vigência", lista);
		
		if (ValidatorUtil.isNotEmpty(obj.getFim())) {
			ValidatorUtil.validateCampoDate(obj.getFim(), "Fim da Vigência", lista);
		}
		
		if (ValidatorUtil.isNotEmpty(obj.getInicio()) && ValidatorUtil.isNotEmpty(obj.getFim())
				&& ValidatorUtil.validaDate(obj.getInicio()) && ValidatorUtil.validaDate(obj.getFim())
				&& obj.getFim().before(obj.getInicio())) {
			lista.addErro(MensagensArquitetura.DATA_INICIAL_MENOR_FINAL, "Fim da Vigência");
		}

		lista.addAll(validador.validaDadosDocumentos(obj));
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		else 
			return false;
	}
	
	/**
	 * Responsável por realizar a consulta dos programas minter/dinter
	 * 
	 * @return
	 * @throws IOException 
	 */
	public String consultar() throws IOException{
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		
		idTipoConsulta = 0;
		nomeConsulta = null;
		idAreaAvaliacaoConsulta = 0;
		idIesMantenedoraConsulta = 0;
		idIesReceptoraConsulta = 0;
		inicioConsulta = null;
		fimConsulta = null;
		
		ListaMensagens lista = new ListaMensagens();
		
		if(checkTipo){
			ValidatorUtil.validateRequiredFiltroBusca(tipo, "Tipo do Programa", lista);
			idTipoConsulta = tipo.getId();
		}
		
		if(checkPrograma){
			ValidatorUtil.validateRequiredFiltroBusca(nomePrograma, "Programa", lista);
			nomeConsulta = nomePrograma;
		}

		if (checkAreaAvaliacao){
			ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", lista);
			idAreaAvaliacaoConsulta = areaAvaliacao.getId();
		}
			
		if(checkIesMantenedora){
			ValidatorUtil.validateRequiredFiltroBusca(iesPromotora, "Instituição Promotora", lista);
			idIesMantenedoraConsulta = iesPromotora.getId();
		}
		
		if(checkIesReceptora){
			ValidatorUtil.validateRequiredFiltroBusca(iesReceptora, "Instituição Receptora", lista);
			idIesReceptoraConsulta = iesReceptora.getId();
		}
		
		if(checkPeriodo){
			ValidatorUtil.validaDatasNoPeriodoInformado(inicio, fim, "Período de Vigência", lista);
			ValidatorUtil.validaOrdemTemporalDatas(inicio, fim, true, "Período de Vigência", lista);
			inicioConsulta = inicio;
			fimConsulta = fim;
		}
		
		addMensagens(lista);
		
		if(!lista.isEmpty())
			return null;
		
		if (exibirTipoRelatorio && tipoExibicao.equalsIgnoreCase("xls"))
			return gerarXls();
		
		carregarDadosListagem();

		if(programas.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return null;
	}
	
	@Override
	public void carregarDadosListagem() {
		programas = dao.findGeral(false,null,idTipoConsulta, nomeConsulta, 0, idAreaAvaliacaoConsulta, idIesMantenedoraConsulta, idIesReceptoraConsulta,
				inicioConsulta, fimConsulta, 0, getPaginacao());
	}	
	
	private String gerarXls() throws IOException {
		
		programas = dao.findGeralComHistoricoSituacaoSolicitacoes(idTipoConsulta, nomeConsulta, idAreaAvaliacaoConsulta, idIesMantenedoraConsulta, 
				idIesReceptoraConsulta, inicioConsulta, fimConsulta, 0, null);
		
		if(programas.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		List<Long> idsProgramas = SucupiraUtil.getIdsObjetos(programas, "programaIes.programa.id");
		
		Map<Programa ,List<Curso>> mapaProgramaCurso = getDao(CursoDao.class).findCursoComConceitoByPrograma(idsProgramas);

		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[]{"Programa","Código Programa","Área de Avaliação","Instituição de Ensino Promotora", "UF Ies Promotora",
				"Instituição de Ensino Receptora","UF Ies Receptora",  "Tipo","Data Solicitação", "Data Homologação DAV", "Início de Vigência", "Fim de Vigência", "Mestrado Acadêmico", "Doutorado", "Mestrado Profissional", "Doutorado Profissional"});
		
		for (ProgramaMinterDinter minterDinter : programas){
			
			Programa prog = ((ProgramaMinterDinter) minterDinter).getPrograma();
			
			String conceitoMestrado = "-";
			String conceitoProfissional = "-";
			String conceitoDoutorado = "-";
			String conceitoDoutoradoProfissional = "-";
			
			for (Curso c : mapaProgramaCurso.get(prog)){
				if (c.getGrauAcademico().isMestradoAcademico())
					conceitoMestrado = c.getCsConceito();
				else if (c.getGrauAcademico().isDoutorado())
					conceitoDoutorado = c.getCsConceito();
				else if (c.getGrauAcademico().isMestradoProfissional())
					conceitoProfissional = c.getCsConceito();
				else if (c.getGrauAcademico().isDoutoradoProfissional())
					conceitoDoutoradoProfissional = c.getCsConceito();
			}
			
			for (MinterDinterInstituicao mdIes : minterDinter.getInstituicoes()) {
				linhas.add(new String[]{minterDinter.getPrograma().getNome(),
										minterDinter.getPrograma().getCodigo(),
										minterDinter.getPrograma().getAreaConhecimento().getAreaAvaliacao().getNome(),
										minterDinter.getProgramaIes().getInstituicaoEnsino().getNomeSigla(),
										minterDinter.getUfIesPromotora(),
										mdIes.getInstituicao().getNmPessoa(),
										minterDinter.getUfIesReceptora(),
										minterDinter.getTipoPrograma().getDescricao(),
										ValidatorUtil.isNotEmpty(minterDinter.getSolicitacaoCoordenador().getDataSolicitacao()) ? CalendarUtil.formatDate(minterDinter.getSolicitacaoCoordenador().getDataSolicitacao()) : "-",
			                            ValidatorUtil.isNotEmpty(minterDinter.getSolicitacaoCoordenador().getDataHomologacaoDAV()) ? CalendarUtil.formatDate(minterDinter.getSolicitacaoCoordenador().getDataHomologacaoDAV()) : "-",
										ValidatorUtil.isNotEmpty(minterDinter.getInicio()) ? CalendarUtil.formatDate(minterDinter.getInicio()) : "-",
										ValidatorUtil.isNotEmpty(minterDinter.getFim()) ? CalendarUtil.formatDate(minterDinter.getFim()) : "-",
										conceitoMestrado,
										conceitoDoutorado,
										conceitoProfissional,
										conceitoDoutoradoProfissional});
			}
		}
		
		return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
		
	}

	/**
	 * Responsável por visualizar os dados de um programa minter/dinter
	 * 
	 * @return
	 * @throws NegocioException 
	 */
	
	private void visualizar() throws NegocioException{
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		long idPrograma = getParameterLong("id_programa_minter_dinter");
		getGenericDao().checkExitencia(ProgramaMinterDinter.class, idPrograma);
		
		objView = getGenericDao().findByPrimaryKey(ProgramaMinterDinter.class, idPrograma);
		
		carregaDadosProjeto(objView);
		if (ValidatorUtil.isNotEmpty(objView.getCoordenadorAtual())) 
			carregarDadosCoordenadorPromotor(objView.getCoordenadorAtual());
		obj.setInstituicoes(getGenericDao().findByField(MinterDinterInstituicao.class, "ID_MINTER_DINTER", obj.getId()));
	}
	
	/**
	 * Responsável por recuperar os dados do programa que será alterado
	 * 
	 * @return
	 * @throws NegocioException 
	 */
	private void preAlterar() throws NegocioException {
		checkTransacao(TRANSACAO_GERENCIAR);
		iniciarOperacao();
		
		long idProgramaMinterDinter = getParameterLong("id_programa_minter_dinter");
		getGenericDao().checkExitencia(ProgramaMinterDinter.class, idProgramaMinterDinter);
		obj = getGenericDao().findByPrimaryKey(ProgramaMinterDinter.class, idProgramaMinterDinter);
		
		carregaDadosProjeto(obj);
		
		coordenadorPromotor = CloneUtil.clone(obj.getCoordenadorAtual());
		if (ValidatorUtil.isNotEmpty(coordenadorPromotor)) 
			carregarDadosCoordenadorPromotor(coordenadorPromotor);
		else
			coordenadorPromotor = new MinterDinterCoordenadorPromotor();
	}

	private void carregaDadosProjeto(ProgramaMinterDinter projeto) throws NegocioException {
		if (ValidatorUtil.isEmpty(projeto.getDetalhamento())) {
			projeto.setDetalhamento(new MinterDinterDetalhamento());
			projeto.getDetalhamento().setMinterDinter(projeto);
			projeto.getDetalhamento().setMunicipio(new Municipio());
		}
		
		Map<MinterDinterInstituicao, MinterDinterCoordenadorReceptor> mapaCoordReceptor = new HashMap<MinterDinterInstituicao, MinterDinterCoordenadorReceptor>();
		
		for (MinterDinterInstituicao iesR : projeto.getInstituicoes()) {
			if (ValidatorUtil.isNotEmpty(iesR.getCoordenadoresReceptor())) {
				for (MinterDinterCoordenadorReceptor coordR : iesR.getCoordenadoresReceptor()) {
					if (ValidatorUtil.isEmpty(coordR.getFim())) {
						
						coordR.getCoordenador().setCorreioEletronico(new CorreioEletronico());
						coordR.getCoordenador().setNomesAbreviados(new ArrayList<NomeAbnt>());
						coordR.getCoordenador().setIdentificadorRegistrado(new IdentificadorRegistrado());
						
						mapaCoordReceptor.put(iesR, coordR);
						iesR.setCoordenadorAtual(coordR);
						break;
						
					}
				}
			}
		}
		
		if (ValidatorUtil.isNotEmpty(mapaCoordReceptor)) {
			
			List<Long> idsPessoa = SucupiraUtil.getIdsObjetos(mapaCoordReceptor.values(), "coordenador.id");
			
			Map<Pessoa,CorreioEletronico> correios = getDao(CorreioEletronicoDao.class).findPrincipalByPessoa(idsPessoa);
			Map<Long,List<NomeAbnt>> abreviaturas = getDao(NomeAbntDao.class).findAbreviaturasByPessoas(idsPessoa);
			Map<Long,IdentificadorRegistrado> identificadores = getDao(IdentificadorRegistradoDao.class).findIdentificadorByPessoaTipoDocumento(idsPessoa, TipoIdentificadorRegistrado.CPF, TipoIdentificadorRegistrado.PASSAPORTE);
			
			for (MinterDinterInstituicao iesR : projeto.getInstituicoes()) {
				
				if (correios.containsKey(iesR.getCoordenadorAtual().getCoordenador()))
					iesR.getCoordenadorAtual().getCoordenador().setCorreioEletronico(correios.get(iesR.getCoordenadorAtual().getCoordenador()));
				
				if (abreviaturas.containsKey(iesR.getCoordenadorAtual().getCoordenador().getId())) {
					List<NomeAbnt> abreviaturaPrincipal = abreviaturas.get(iesR.getCoordenadorAtual().getCoordenador().getId());
					for (NomeAbnt abreviaturaP : abreviaturaPrincipal)
						abreviaturaP.setNomeAbntPrincipal(true);
					
					iesR.getCoordenadorAtual().getCoordenador().setNomesAbreviados(abreviaturaPrincipal);
				}
				
				if (identificadores.containsKey(iesR.getCoordenadorAtual().getCoordenador().getId()))
					iesR.getCoordenadorAtual().getCoordenador().setIdentificadorRegistrado(identificadores.get(iesR.getCoordenadorAtual().getCoordenador().getId()));
			}
		}
		
		if (ValidatorUtil.isNotEmpty(projeto.getCoordenadoresPromotor())) {
			for (MinterDinterCoordenadorPromotor coordP : projeto.getCoordenadoresPromotor()){
				if (ValidatorUtil.isEmpty(coordP.getFim())) {
					projeto.setCoordenadorAtual(coordP);
					break;
				}
			}
		}
		
		try {
			if (ValidatorUtil.isNotEmpty(projeto.getDocumentos())) {
				for (MinterDinterDocumento doc : projeto.getDocumentos()) {
					doc.setArquivo(arquivoMBean.getArquivo(doc.getIdDocumento()));
				}
			}
		} catch (ServicoDocumentosException e) {
			throw new NegocioException("Ocorreu um erro ao carregar os documentos anexados ao projeto.", e.getCause());
		}
	}
	
	/**
	 * Responsável por alterar os dados de um programa minter/dinter.
	 * 
	 * @return
	 * @throws IOException 
	 * @throws ServicoDocumentosException 
	 * @throws SQLException 
	 * @throws ArqException 
	 */
	public String alterar() throws SQLException, ServicoDocumentosException, IOException, ArqException{
		try{
			checkTransacao(TRANSACAO_GERENCIAR);
			
			if(!validate())
				return null;
			
			processador.cadastroPorGestorDav(obj);
			
			finalizarOperacao();
			
			addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Registro de Programa");
			
			consultar();
			
			return redirect(LISTAGEM);
		} catch (NegocioException e){
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Remove um programa minter dinter
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws IOException 
	 * @throws NegocioException 
	 */
	public String remover() throws DAOException, IOException, NegocioException{
		checkTransacao(TRANSACAO_GERENCIAR);
		
		long idProgramaMinterDinter = getParameterLong("id_programa_minter_dinter");
		getGenericDao().checkExitencia(ProgramaMinterDinter.class, idProgramaMinterDinter);
		
		ProgramaMinterDinter pMinterDinter = getGenericDao().findByPrimaryKey(ProgramaMinterDinter.class, idProgramaMinterDinter);
		
		processador.remover(pMinterDinter);
		addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Programa Minter/Dinter");
		return consultar();
	}
	

	/**
	 * Realiza o download do arquivo anexado
	 * @return
	 * @throws Exception
	 */
	public void realizarDownloadDocumento(long idDocumento) throws Exception{
		if (idDocumento > 0)
			arquivoMBean.recuperaArquivo(idDocumento);		
	}
	
	@Override
	public void adicionaAnexo() {
		
		ListaMensagens lista = validador.validaInsercaoDocumento(uploaded, obj.getDocumentos());
		
		if (!lista.isEmpty()) {
			addMensagens(lista);
			return;
		}
		
		try {
			Arquivo arquivo = new Arquivo(uploaded);
			MinterDinterDocumento documento = new MinterDinterDocumento();
			documento.setArquivo(arquivo);
			obj.getDocumentos().add(documento);
			uploaded = null;
		} catch (IOException e) {
			e.printStackTrace();
		}
		
	}

	@Override
	public void removeAnexo(EntidadeArquivo e) {
		for (int i=0; i < obj.getDocumentos().size(); i++) {
			if (obj.getDocumentos().get(i).getArquivo().getNome().equalsIgnoreCase(e.getArquivo().getNome())) {
				obj.getDocumentos().remove(i);
				addMensagemInformacao("Arquivo removido com sucesso!");
				return;
			}
		}
		addMensagemErro("Não foi possível remover o arquivo. Tente novamente.");
	}

	@Override
	public List<? extends EntidadeArquivo> getAnexos() {
		return obj.getDocumentos();
	}

	@Override
	public UploadedFile getUploadedFile() {
		return uploaded;
	}

	@Override
	public void setUploadedFile(UploadedFile uploaded) {
		this.uploaded = uploaded;
	}
	
	public void carregaDadosLocalPrevisto(AjaxBehaviorEvent e) {
		if (ValidatorUtil.isNotEmpty(obj.getDetalhamento().getMunicipio())) {
			obj.getDetalhamento().getMunicipio().setUf(getDao(UFDao.class).findByMunicipio(obj.getDetalhamento().getMunicipio().getId()));
		}
	}
	
	/**
	 * Recupera todos os tipos de programas interinstitucionais
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getTipos() throws Exception {
		return toSelectItens(getGenericDao().findAll(TipoMinterDinter.class), "id", "denominacao");
	}
	
	/**
	 * Autocomplete com os docentes que podem ser coordenador do projeto Minter Dinter
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> autoCompleteDocentes(String cpfNome) throws Exception{
		return toSelectItens(getDao(DocenteDao.class).findAutoCompleteDocentePermanentePrograma(cpfNome, obj.getPrograma().getId()), 
				"relacionamentoPessoa.subPapel.pessoa.id", "relacionamentoPessoa.subPapel.pessoa.nomeCpf");
	}

	public List<SelectItem> locaisPrevistos(String nome) {
		return toSelectItens(getDao(MunicipioDao.class).findMunicipioUfNomeByNome(nome), "id", "descricaoEstado");
	}
	
	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public boolean isCheckIesMantenedora() {
		return checkIesMantenedora;
	}

	public void setCheckIesMantenedora(boolean checkIesMantenedora) {
		this.checkIesMantenedora = checkIesMantenedora;
	}

	public boolean isCheckIesReceptora() {
		return checkIesReceptora;
	}

	public void setCheckIesReceptora(boolean checkIesReceptora) {
		this.checkIesReceptora = checkIesReceptora;
	}

	public boolean isCheckTipo() {
		return checkTipo;
	}

	public void setCheckTipo(boolean checkTipo) {
		this.checkTipo = checkTipo;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}
	
	public boolean isCheckAreaAvaliacao() {
		return checkAreaAvaliacao;
	}
	
	public void setCheckAreaAvaliacao(boolean checkAreaAvaliacao) {
		this.checkAreaAvaliacao = checkAreaAvaliacao;
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}
	
	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}
	
	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public List<ProgramaMinterDinter> getProgramas() {
		return programas;
	}

	public void setProgramas(List<ProgramaMinterDinter> programas) {
		this.programas = programas;
	}

	public ArquivoMBean getArquivoMBean() {
		return arquivoMBean;
	}

	public void setArquivoMBean(ArquivoMBean arquivoMBean) {
		this.arquivoMBean = arquivoMBean;
	}

	public boolean isExibirTipoRelatorio() {
		return exibirTipoRelatorio;
	}

	public void setExibirTipoRelatorio(boolean exibirTipoRelatorio) {
		this.exibirTipoRelatorio = exibirTipoRelatorio;
	}

	public String getTipoExibicao() {
		return tipoExibicao;
	}

	public void setTipoExibicao(String tipoExibicao) {
		this.tipoExibicao = tipoExibicao;
	}

	public Date getInicio() {
		return inicio;
	}

	public void setInicio(Date inicio) {
		this.inicio = inicio;
	}

	public Date getFim() {
		return fim;
	}

	public void setFim(Date fim) {
		this.fim = fim;
	}

	public PessoaJuridica getIesReceptora() {
		return iesReceptora;
	}

	public void setIesReceptora(PessoaJuridica iesReceptora) {
		this.iesReceptora = iesReceptora;
	}

	public MinterDinterInstituicao getMinterDinterInstituicao() {
		return minterDinterInstituicao;
	}

	public void setMinterDinterInstituicao(MinterDinterInstituicao minterDinterInstituicao) {
		this.minterDinterInstituicao = minterDinterInstituicao;
	}

	public MinterDinterCoordenadorPromotor getCoordenadorPromotor() {
		return coordenadorPromotor;
	}

	public void setCoordenadorPromotor(MinterDinterCoordenadorPromotor coordenadorPromotor) {
		this.coordenadorPromotor = coordenadorPromotor;
	}

	public MinterDinterCoordenadorReceptor getCoordenadorReceptor() {
		return coordenadorReceptor;
	}

	public void setCoordenadorReceptor(MinterDinterCoordenadorReceptor coordenadorReceptor) {
		this.coordenadorReceptor = coordenadorReceptor;
	}

	public MinterDinterDetalhamento getDetalhamento() {
		return detalhamento;
	}

	public void setDetalhamento(MinterDinterDetalhamento detalhamento) {
		this.detalhamento = detalhamento;
	}

	public TipoMinterDinter getTipo() {
		return tipo;
	}

	public void setTipo(TipoMinterDinter tipo) {
		this.tipo = tipo;
	}

	public InstituicaoEnsino getIesPromotora() {
		return iesPromotora;
	}

	public void setIesPromotora(InstituicaoEnsino iesPromotora) {
		this.iesPromotora = iesPromotora;
	}
	
	public ComponenteCadastroPessoaMBean getComponenteCadastroPessoa() {
		return componenteCadastroPessoa;
	}
	
	public void setComponenteCadastroPessoa(ComponenteCadastroPessoaMBean componenteCadastroPessoa) {
		this.componenteCadastroPessoa = componenteCadastroPessoa;
	}
	public boolean isMostrarCampoObsDav() {
		return getUsuarioLogado().isUsuarioDav();
	}
}