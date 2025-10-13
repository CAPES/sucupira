package br.gov.capes.sucupira.coletaonline.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.ejb.EJBException;
import javax.enterprise.context.ConversationScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.DataModel;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.commons.validator.routines.EmailValidator;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.exceptions.ServiceException;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.PeriodoUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dao.PapelPessoaDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dao.TituloPessoaFisicaDao;
import br.gov.capes.corporativo.dao.VinculoEmpregoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacaoConhecimento;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.CargaHorariaVinculo;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.EPortadorNecessidadesEspeciais;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoRegimeTrabalho;
import br.gov.capes.corporativo.dominio.TipoVinculo;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.corporativo.dominio.VinculoEmprego;
import br.gov.capes.saclegado.dao.SicaBolsaDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteRelacionamentoCategoriaDao;
import br.gov.capes.sucupira.coletaonline.dao.MembroProjetoDao;
import br.gov.capes.sucupira.coletaonline.dao.OrientacaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.AssociacaoDocenteMinterDinter;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteRelacionamentoCategoria;
import br.gov.capes.sucupira.coletaonline.dominio.MembroProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorCadastroDocente;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaMinterDinterDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterInstituicao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.SicaBolsaPessoa;
import br.gov.capes.sucupira.gestaoppg.jsf.ArvoreAreaConhecimento;

/**
 * Managed-bean responsável por controlar o fluxo do cadastro de Docente
 * 
 * @author Thiago Adelino
 *
 */
@Named
@ConversationScoped
public class CadastroDocenteMBean extends AbstractCadastroPessoaMBean<Docente> implements ComponenteCadastroPessoa {

	private static final long serialVersionUID = 2964163828523797919L;

	private static final String CADASTRO_DOCENTE = "/coleta_online/manutencaoDocente/formDocente";

	/** Docente utilizado no cadastro */
	private Docente docente;

	/** Endereço da pessoa Docente */
	private CorreioEletronico correioEletronico;

	private List<SelectItem> comboMinterDinter;
	private AssociacaoDocenteMinterDinter docenteMinterDinter;

	/** Título de Pessoa Física */
	private TituloPessoaFisica tituloPessoaFisica;

	/** Título de Pessoa Física vindo do Banco de Dados */
	private TituloPessoaFisica tituloPessoaFisicaBase;

	/** Atributo auxiliar que indica se o docente é titulado na ies do programa */
	private boolean docenteTituladoIesDoPrograma;

	/** Registro de Categoria Docente Programa que será registrado */
	private DocenteRelacionamentoCategoria docenteRelCategoria;

	private List<DocenteRelacionamentoCategoria> docenteRelacionamentoCategoria;
	/** Boolean que indica se a operação atual é de Alteração do Docente */
	private boolean alterarPessoa;

	/** Boolean que indica se os dados da pessoa devem ser desativados */
	private boolean disableDados;

	/**
	 * Armazena o ano da titulação, este ano será convertido para uma data antes de
	 * ser armazenado como data da titulação
	 */
	private int anoTitulacao;

	/** Representa uma lista de nomes abreviados */
	private List<NomeAbnt> abreviaturas;

	/** Representa uma lista de nomes abreviados que serão removidos do cadastro */
	private List<NomeAbnt> abreviaturasRemovidas;

	private List<ProgramaInstituicaoEnsino> programasIes;

	private List<DocenteRelacionamentoCategoria> docentesRelOutrosProgramas;

	private List<DocenteRelacionamentoCategoria> docentesRelProgramas;

	private Map<Long, List<MinterDinterInstituicao>> minterDinterInstituicaoMap;

	private ProgramaInstituicaoEnsino pies;

	private boolean renderCadastroSemIdentificador;

	private boolean exibirBuscaPorEmail;

	private boolean exibeCheckBuscas = false;

	/** Representa o nome abreviado */
	private NomeAbnt abreviatura;

	/** Representa a árvore de área de conhecimento */
	@Inject
	private ArvoreAreaConhecimento arvore;

	/** Representa o fluxo de cadastro referente ao Docente */
	@Inject
	private AtuacaoAcademicaDocenteMBean atuacaoAcademicaDocenteMBean;

	/** Representa o controle de operações referentes ao Docente em afastamento */
	@Inject
	private DocenteAfastamentoMBean docenteAfastamentoMBean;

	/** Representa pela listagem em relação ao Docente */
	@Inject
	private ManutencaoDocenteMBean manutencaoDocenteMBean;

	/** Representa o vínculo de emprego do Docente */
	private VinculoEmprego vinculoDocente;

	/**
	 * Representa o controle de consultas no que diz respeito aos programas de
	 * pós-graduação
	 */
	@Inject
	private ProgramaDao programaDao;

	/** Representa o controle de consultas no que diz respeito aos documentos */
	@Inject
	private IdentificadorRegistradoDao identificadorRegistradoDao;

	/** Representa o controle de consultas de pessoa */
	@Inject
	private PessoaDao pessoaDao;

	/** Representa o controle de consultas referentes ao correio eletrônico */
	@Inject
	private CorreioEletronicoDao correioEletronicoDao;

	/**
	 * Representa o controle de consultas referentes ao vínculo de emprego do
	 * Docente
	 */
	@Inject
	private VinculoEmpregoDao vinculoDocenteDao;

	/** Representa o controle de consultas referentes ao título de pessoa física */
	@Inject
	private TituloPessoaFisicaDao tituloPessoaFisicaDao;

	/** Representa o controle de consultas referentes ao papel pessoa */
	@Inject
	private PapelPessoaDao papelPessoaDao;

	/** Representa o controle de consultas referentes ao Docente */
	@Inject
	private DocenteDao docenteDao;

	@Inject
	private MembroProjetoDao membroProjetoDao;

	@Inject
	private OrientacaoDao orientacaoDao;

	/** Representa uma lista de área de conhecimento ligada a área de avaliação */
	private DataModel<AreaAvaliacaoConhecimento> modelAreaConhecimento;

	/** Representa o país onde o Docente se titulou */
	private Pais paisTitulacao;

	/** Representa a ação de cadastro do Docente */
	@EJB
	private ProcessadorCadastroDocente processadorDocente;

	private boolean habilitaComboIesEmRede;

	private List<SelectItem> tiposDocumentos;

	private boolean cadastroSemIdentificador = false;

	@Inject
	private ComponenteCadastroPessoaMBean componenteCadastroPessoas;

	private boolean cadastro;

	@Inject
	private NomeAbntDao nomeAbntDao;

	private Boolean titulacaoCapes;

	public String preCadastrar() throws Exception {

		alterarPessoa = false;
		exibeCheckBuscas = true;
		iniciarConversacao();
		componenteCadastroPessoas.init();
		resetaForm();
		init();
		return redirect(CADASTRO_DOCENTE);
	}

	private void resetaForm() throws DAOException {
		obj = new Docente();

		arvore.reset();
		renderCadastroSemIdentificador = false;
		componenteCadastroPessoas.setMostraMsgTemCpfOrcid(false);
		correioEletronico = new CorreioEletronico();
		// checkIesOrigem = false;
		// titulacaoCapes = null;
		tituloPessoaFisica = new TituloPessoaFisica();
		tituloPessoaFisica.inicializarObjs();
		anoTitulacao = 0;
		paisTitulacao = new Pais();
		// obj.setVinculos(new ArrayList<PosDocVinculo>());
		// vinculo = new PosDocVinculo();
		// vinculosRemovidos = new ArrayList<PosDocVinculo>();
		componenteCadastroPessoas.setOrcid(null);

	}

	@PostConstruct
	private void init() throws Exception {

		limparDados();
		docente = new Docente();
		correioEletronico = new CorreioEletronico();
		tituloPessoaFisica = new TituloPessoaFisica();
		docenteRelCategoria = new DocenteRelacionamentoCategoria();
		vinculoDocente = new VinculoEmprego();
		docenteRelacionamentoCategoria = new ArrayList<DocenteRelacionamentoCategoria>();
		docente.setCategorias(new ArrayList<DocenteRelacionamentoCategoria>());
		exibirBuscaPorEmail = false;
		renderCadastroSemIdentificador = false;
		componenteCadastroPessoas.setMostraMsgTemCpfOrcid(false);
		componenteCadastroPessoas.setDisabledTipoIdentificador(false);
		componenteCadastroPessoas.setDisabledIdentificador(false);
		componenteCadastroPessoas.setRenderizaBuscaPorEmail(false);
		componenteCadastroPessoas.setRenderizalabelIdentificador(true);
		componenteCadastroPessoas.setRenderizalabelNumero(true);
		componenteCadastroPessoas.setRenderizaAbreviatura(true);
		componenteCadastroPessoas.setRenderizaEmail(true);
		componenteCadastroPessoas.setRenderizaPaisDocumento(true);
		componenteCadastroPessoas.setRenderizaProdutividadePesquisa(true);
		componenteCadastroPessoas.setAlterarPessoa(false);
		componenteCadastroPessoas.setDisableDados(false);
		componenteCadastroPessoas.setTiposIdentificador(new ArrayList<TipoIdentificadorRegistrado>());
		componenteCadastroPessoas.getTiposIdentificador().add(
				getGenericDao().findByPrimaryKey(TipoIdentificadorRegistrado.class, TipoIdentificadorRegistrado.CPF));

	}

	@Override
	public void atualizarValoresPessoa(AjaxBehaviorEvent e) throws DAOException {

		 List<IdentificadorRegistrado> identificadores = new ArrayList<>();
	        String msgErro = "";

	        if (ValidatorUtil.isNotEmpty(
	                componenteCadastroPessoas.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado())) {
	            identificadores.addAll(getDao(IdentificadorRegistradoDao.class).findAllIdentificadores(
	                    componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId(),
	                    componenteCadastroPessoas.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado()));
	        }

	        PessoaFisica p;

	        if (!isEmpty(identificadores)) {
	            componenteCadastroPessoas.setIdentificadorRegistrado(identificadores.get(0));
	            p = (PessoaFisica) servicoPessoa.recuperarPessoaServico(componenteCadastroPessoas.getIdentificadorRegistrado().getPessoa().getId());
	            p.setPaisExpedidor(componenteCadastroPessoas.getIdentificadorRegistrado().getPaisExpedidor());
	            p.setDsIdentificadorRegistrado(componenteCadastroPessoas.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado());
	            p.setTipoIdentificador(componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado());

	            if (e == null) {
	                componenteCadastroPessoas.setDisabledTipoIdentificador(true);
	                componenteCadastroPessoas.setDisabledIdentificador(true);

	                if (componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isORCID())
	                    componenteCadastroPessoas.getTiposIdentificador().add(getGenericDao().findByPrimaryKey(TipoIdentificadorRegistrado.class, TipoIdentificadorRegistrado.ORCID));
	                else if (componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isIdentificadorCapes())
	                    componenteCadastroPessoas.getTiposIdentificador().add(getGenericDao().findByPrimaryKey(TipoIdentificadorRegistrado.class, TipoIdentificadorRegistrado.IDENTIFICADOR_CAPES));
	            }


	        } else {
	            p = getDao(PessoaDao.class).findPessoaByIdentificadorRegistrado(
	                    componenteCadastroPessoas.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado(),
	                    componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId());
	        }

	        if (!isEmpty(p)) {

	            CorreioEletronico correio = getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(p.getId());
	            p.setEmails(getDao(CorreioEletronicoDao.class).findAllCorreioEletronicoByPessoa(p.getId()));

	            p.getPais();
	            p.getPaisExpedidor();

	            if (correio != null)
	                componenteCadastroPessoas.setCorreioEletronico(CloneUtil.clone(correio));
	            else
	                componenteCadastroPessoas.setCorreioEletronico(new CorreioEletronico());

	            componenteCadastroPessoas.setPortadorNecessidadesEspeciais(
	                    EPortadorNecessidadesEspeciais.valueOf(p.getNecessidadeEspecial()));
	            componenteCadastroPessoas.setAbreviaturas(getDao(NomeAbntDao.class).findAllByPessoaFisica(p.getId()));
	            componenteCadastroPessoas.setPessoaFisica(p);
	            componenteCadastroPessoas.getPessoaFisica();
	            componenteCadastroPessoas.setDisableDados(true);

	            IdentificadorRegistrado orcid = getDao(IdentificadorRegistradoDao.class).findByPessoaTipoIdentificador(p.getId(), TipoIdentificadorRegistrado.ORCID);
	            if (ValidatorUtil.isNotEmpty(orcid)) {
	                componenteCadastroPessoas.setOrcid(orcid);
	            } else {
	                componenteCadastroPessoas.setOrcid(null);
	            }
	        } else {

	            componenteCadastroPessoas.resetPessoa();

	            try {
	                if (componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isCPF()) {
	                    msgErro = "CPF informado é inválido e/ou não consta na base de dados da Receita Federal.";
	                    componenteCadastroPessoas.setDisableDados(true);

	                    componenteCadastroPessoas.getPessoaFisica().setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));

	                    if (!isEmpty(componenteCadastroPessoas.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado()))
	                        servicoPessoa.carregarPessoaFisica(componenteCadastroPessoas.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado(),
	                                componenteCadastroPessoas.getPessoaFisica(), getUsuarioLogado().getLogin());

	                } else if (componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isORCID()) {
	                    msgErro = "Não foi possível encontrar o ORCID na base da CAPES. Por favor, entre em contato com o docente para a realizar o procedimento de autorização de uso do ORCID";
	                    componenteCadastroPessoas.setDisableDados(true);

	                    if (!isEmpty(componenteCadastroPessoas.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado()))
	                        servicoPessoa.carregarPessoaFisicaPorIdentificadorTipo(
	                                componenteCadastroPessoas.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado(),
	                                new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.ORCID),
	                                componenteCadastroPessoas.getPessoaFisica());

	                } else {

	                    componenteCadastroPessoas.setDisableDados(false);
	                    componenteCadastroPessoas.getPessoaFisica().setPaisExpedidor(new Pais());
	                }

	            } catch (Exception e1) {
	                // Caso não encontre o cpf/orcid, significa que a pessoa não existe
	                addMensagemErro(msgErro);

	                e1.printStackTrace();
	                return;
	            }
	        }

	        if (!ValidatorUtil.isEmpty(p)) {
	            PessoaHelper.preencherColecoesPessoa(p);
	        }

	        for (NomeAbnt n : componenteCadastroPessoas.getAbreviaturas())
	            n.setNomeAbntPrincipal(n.getInPrincipal().equals('S'));

	        if (componenteCadastroPessoas.getPessoaFisica().getPais() == null) {
	            componenteCadastroPessoas.getPessoaFisica().setPais(new Pais());
	        }

	        if (componenteCadastroPessoas.getIdentificadorRegistrado().getPaisExpedidor() == null) {
	            componenteCadastroPessoas.getIdentificadorRegistrado().setPaisExpedidor(new Pais());
	        }

	        componenteCadastroPessoas.atualizaAbreviatura();

	        if (componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isCPF())
	            componenteCadastroPessoas.setRenderizaPaisDocumento(true);
	        else
	            componenteCadastroPessoas.setRenderizaPaisDocumento(false);
	        
	        
	        buscaTitulacoes(p);
		
	}
		
	

	private void buscaTitulacoes(PessoaFisica p) {

		tituloPessoaFisica = tituloPessoaFisicaDao.findTituloMaisRecenteSucupiraByPessoa(p.getId());
		if (ValidatorUtil.isNotEmpty(tituloPessoaFisica)) {
			anoTitulacao = CalendarUtil.getAno(tituloPessoaFisica.getDataFimTitulo());
			if (ValidatorUtil.isEmpty(tituloPessoaFisica)) {
				tituloPessoaFisica = new TituloPessoaFisica();
			} else {
				if (tituloPessoaFisica.getAreaConhecimento() != null) {
					arvore.setAreaSelecionada(tituloPessoaFisica.getAreaConhecimento());
				}
			}

			tituloPessoaFisica.getGrauAcademico().setId(tituloPessoaFisica.getGrauAcademico().getId());

			if (ValidatorUtil.isEmpty(tituloPessoaFisica.getGrauAcademico())) {
				tituloPessoaFisica.setGrauAcademico(new GrauAcademico());
			}

			if (ValidatorUtil.isEmpty(tituloPessoaFisica.getInstituicaoEnsino())) {
				tituloPessoaFisica.setInstituicaoEnsino(new InstituicaoEnsino());
				tituloPessoaFisica.getInstituicaoEnsino().setPais(new Pais(Pais.PAIS_BRASIL));
			}

			if (ValidatorUtil.isNotEmpty(tituloPessoaFisica.getDataFimTitulo())) {
				anoTitulacao = CalendarUtil.getAno(tituloPessoaFisica.getDataFimTitulo());
			}
		} else {

			arvore.setAreaSelecionada(new AreaConhecimento());
			tituloPessoaFisica = new TituloPessoaFisica();
			tituloPessoaFisica.setGrauAcademico(new GrauAcademico());
			tituloPessoaFisica.setInstituicaoEnsino(new InstituicaoEnsino());
			tituloPessoaFisica.getInstituicaoEnsino().setPais(new Pais(Pais.PAIS_BRASIL));
			anoTitulacao = 0;
			vinculoDocente = new VinculoEmprego();

		}

	}

	/**
	 * Método que limpa os dados que serão utilizados no cadastro
	 */
	public void limparDados() {
		disableDados = true;
		docente = new Docente();
		carregaComboMinterDinter();
		docente.setAssociacaoDocenteMinterDinters(new ArrayList<AssociacaoDocenteMinterDinter>());
		docenteMinterDinter = new AssociacaoDocenteMinterDinter();
		docenteMinterDinter.setProgramaMinterDinter(new ProgramaMinterDinter());
		componenteCadastroPessoas.setPessoaFisica(new PessoaFisica());
		componenteCadastroPessoas.getPessoaFisica().setPais(new Pais(Pais.PAIS_BRASIL));
		componenteCadastroPessoas.getPessoaFisica().setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));
		tiposDocumentos = new ArrayList<>();

		componenteCadastroPessoas.setCorreioEletronico(new CorreioEletronico());
		componenteCadastroPessoas.setIdentificadorRegistrado(new IdentificadorRegistrado());
		docentesRelOutrosProgramas = new ArrayList<DocenteRelacionamentoCategoria>();
		componenteCadastroPessoas.setOrcid(new IdentificadorRegistrado());

		TipoIdentificadorRegistrado tir = new TipoIdentificadorRegistrado();
		tir.setId(TipoIdentificadorRegistrado.CPF);
		componenteCadastroPessoas.getIdentificadorRegistrado().setTipoIdentificadorRegistrado(tir);
		componenteCadastroPessoas.getIdentificadorRegistrado().setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));

		tituloPessoaFisica = new TituloPessoaFisica();
		tituloPessoaFisica.setAreaConhecimento(new AreaConhecimento());
		tituloPessoaFisica.setInstituicaoEnsino(new InstituicaoEnsino());

		tituloPessoaFisica.getInstituicaoEnsino().setPais(new Pais(Pais.PAIS_BRASIL));
		tituloPessoaFisica.setGrauAcademico(new GrauAcademico());
		tituloPessoaFisica.setPessoaFisica(new PessoaFisica());
		anoTitulacao = 0;

		paisTitulacao = new Pais();

		docenteTituladoIesDoPrograma = false;

		vinculoDocente = new VinculoEmprego();
		docenteRelCategoria = new DocenteRelacionamentoCategoria();
		docenteRelCategoria.setCategoriaDocente(new CategoriaDocente());
		docente.setCategorias(new ArrayList<DocenteRelacionamentoCategoria>());
		docente.setCategoriasRemovidas(new ArrayList<DocenteRelacionamentoCategoria>());
		abreviatura = new NomeAbnt();
		abreviaturas = new ArrayList<NomeAbnt>();
		componenteCadastroPessoas.setAbreviaturas(abreviaturas);
		componenteCadastroPessoas.setAbreviatura(new NomeAbnt());
		setSicaBolsaPessoa(new SicaBolsaPessoa());
		getSicaBolsaPessoa().inicializaDados();
		componenteCadastroPessoas.setMostraMsgTemCpfOrcid(false);

	}

	/**
	 * Método responsável por limpar os dados utilizados no cadastro
	 */
	private void limparAbreviaturas() {
		abreviatura = new NomeAbnt();
		abreviaturas = new ArrayList<NomeAbnt>();
		abreviaturasRemovidas = new ArrayList<NomeAbnt>();
	}

	/**
	 * Método que realiza a entrada no caso de uso de cadastro de Docente.
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String entrarCadastroDocente() throws DAOException {
		checkTransacao("coletaOnline.docentes.gerenciar");
		/*
		 * Verificar se o calendárioEvento está aberto. Caso não esteja, liberar
		 * exception e não permitir entre no caso de uso.
		 */
		iniciarOperacao();
		limparDados();
		arvore.reset();
		alterarPessoa = false;
		habilitaComboIesEmRede = true;
		programasIes = getDao(ProgramaInstituicaoEnsinoDao.class).findByPrograma(getProgramaAtual().getId(), null,
				true);
		pies = getGenericDao().findByPrimaryKey(getProgramaIesAtual());
		return CADASTRO_DOCENTE;
	}

	public boolean isMostrarTabelaCargaHorariaOutrosProg() {
		return !ValidatorUtil.isEmpty(docentesRelOutrosProgramas);
	}

	/**
	 * Método que busca o vínculo de docencia, entre a pessoa selecionada e a
	 * instituicao do programa Caso exista um vinculo, retorna o atual
	 * 
	 * @throws DAOException
	 */
	private void buscaDadosVinculoDocente(PessoaFisica p) throws DAOException {
		checkTransacao("coletaOnline.docentes.gerenciar");

		Docente docBD = docenteDao.findApenasUm(p.getId(), 0, getProgramaIesAtual().getId());

		if (!isEmpty(docBD)) {
			vinculoDocente = vinculoDocenteDao.findByRelPessoaPrograma(docBD.getRelacionamentoPessoa().getId(),
					getProgramaAtual().getId());
		}

		if (isEmpty(vinculoDocente)) {
			vinculoDocente = new VinculoEmprego();
		}

	}

	public boolean soContemNumeros(String texto) {
		if (texto == null)
			return false;
		for (char letra : texto.toCharArray())
			if (letra < '0' || letra > '9')
				return false;
		return true;

	}

	/**
	 * Método que realiza a validação dos campos para o cadastro do docente
	 * 
	 * @throws ConfiguracaoAmbienteException
	 * @throws DAOException
	 */
	private boolean validate() throws DAOException, ConfiguracaoAmbienteException {
		erros = new ListaMensagens();

		if (getProgramaIesAtual() == null)
			erros.addErro("Os campos Instituição de Ensino e Programa é de preenchimento obrigatório.");
		else {
			ValidatorUtil.validateRequired(getProgramaIesAtual().getInstituicaoEnsino(), "Instituição de Ensino",
					erros);
			ValidatorUtil.validateRequired(getProgramaIesAtual().getPrograma(), "Programa", erros);
		}

		if (isProgramaEmRede() && isCoordenadorIesPrincipal()) {
			ValidatorUtil.validateRequired(pies, "Instituição de Ensino", erros);
		}

		if (docente != null && ValidatorUtil.isNotEmpty(docente.getProgramaInstituicaoEnsino())
				&& ValidatorUtil.isNotEmpty(docente.getProgramaInstituicaoEnsino().getInstituicaoEnsino())
				&& ValidatorUtil.isNotEmpty(docente.getProgramaInstituicaoEnsino().getPrograma())
				&& ValidatorUtil.isNotEmpty(docente.getPessoa()) && ValidatorUtil.isNotEmpty(pies)
				&& ValidatorUtil.isNotEmpty(pies.getInstituicaoEnsino()) && docente.getProgramaInstituicaoEnsino()
						.getInstituicaoEnsino().getId() != pies.getInstituicaoEnsino().getId()) {

			CoordenadorPrograma coordenadorPrograma = getDao(CoordenadorProgramaDao.class)
					.findCoordenadorProgramaVigenteByProgramaIes(
							docente.getProgramaInstituicaoEnsino().getPrograma().getId(), 0,
							docente.getPessoa().getId());

			if (coordenadorPrograma != null) {
				if (coordenadorPrograma.getRelacionamento().getSuperPapel().getPessoa().getId() != pies
						.getInstituicaoEnsino().getId()) {
					erros.addErro(
							"A instituição de ensino do docente não pode ser alterada, pois o mesmo é atualmente coordenador do programa para uma instituição diferente da informada.");
				}
			}

		}

		if (componenteCadastroPessoas.getIdentificadorRegistrado() == null)
			componenteCadastroPessoas.setIdentificadorRegistrado(new IdentificadorRegistrado());

		ValidatorUtil.validateRequired(
				componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado(),
				"Tipo de Documento", erros);
		ValidatorUtil.validateRequired(
				componenteCadastroPessoas.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado(),
				"Número do Documento", erros);

		if (!isEmpty(componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado())
				&& componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado()
						.getId() == TipoIdentificadorRegistrado.CPF
				&& !soContemNumeros(
						componenteCadastroPessoas.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado()))
			erros.addErro("Número do Documento: O valor informado é inválido.");

		if (componenteCadastroPessoas.getPessoaFisica() == null)
			setPessoaFisica(new PessoaFisica());

		ValidatorUtil.validateRequired(componenteCadastroPessoas.getPessoaFisica().getNmPessoa(), "Nome", erros);
		ValidatorUtil.validateRequired(componenteCadastroPessoas.getPessoaFisica().getDtNascimento(),
				"Data de Nascimento", erros);
		ValidatorUtil.validateRequired(componenteCadastroPessoas.getPessoaFisica().getPais(), "Nacionalidade", erros);
		ValidatorUtil.validateRequired(componenteCadastroPessoas.getPessoaFisica().getPaisExpedidor(),
				"País do Documento", erros);
		ValidatorUtil.validateRequired(componenteCadastroPessoas.getPessoaFisica().getTpGenero(), "Sexo", erros);

		if (componenteCadastroPessoas.getPessoaFisica() != null
				&& componenteCadastroPessoas.getPessoaFisica().getPais() != null
				&& componenteCadastroPessoas.getIdentificadorRegistrado() != null
				&& componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado() != null) {

//			if(	getPessoaFisica().getPais().getId() == Pais.PAIS_BRASIL &&
//					!getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isCPF()) {
//				erros.addErro("Para docente com nacionalidade brasileira é obrigatório informar o CPF.");
//			}
		}

		if (!isEmpty(componenteCadastroPessoas.getPessoaFisica().getDtNascimento())
				&& CalendarUtil.getIdade(componenteCadastroPessoas.getPessoaFisica().getDtNascimento()) < 18)
			erros.addErro("A data de nascimento deve ser no mínimo dezoito anos anterior à data atual.");

		if (correioEletronico == null)
			correioEletronico = new CorreioEletronico();

        boolean emailPreenchido	 =	ValidatorUtil.validateRequired(componenteCadastroPessoas.getCorreioEletronico().getDsCorreioEletronico(),
				"E-mail", erros);
        if(emailPreenchido) {
		if (!isEmpty(componenteCadastroPessoas.getCorreioEletronico()))
			ValidatorUtil.validateEmail(componenteCadastroPessoas.getCorreioEletronico().getDsCorreioEletronico(),
					erros);
        }
		ValidatorUtil.validateRequired(componenteCadastroPessoas.getAbreviaturas(), "Abreviatura", erros);

		if (!componenteCadastroPessoas.getAbreviaturas().isEmpty()) {
			boolean existePrincipal = false;

			for (NomeAbnt n : componenteCadastroPessoas.getAbreviaturas()) {
				if (n.isNomeAbntPrincipal()) {
					existePrincipal = true;
					break;
				}
			}

			if (!existePrincipal)
				erros.addErro("É necessário indicar uma abreviatura como principal.");
		}

		if (tituloPessoaFisica == null)
			tituloPessoaFisica = new TituloPessoaFisica();

		ValidatorUtil.validateRequired(tituloPessoaFisica.getGrauAcademico(), "Nível", erros);

		if (ValidatorUtil.validateRequired(anoTitulacao, "Ano da Titulação", erros)) {
			if (Integer.toString(anoTitulacao).length() != 4) {
				erros.addErro("Ano da Titulação: Não é um valor válido.");
			} else if (anoTitulacao > CalendarUtil.getAnoAtual()) {
				erros.addErro("Ano da Titulação: Deve ser menor ou igual ao ano atual.");
			} else {
				tituloPessoaFisica.setDataFimTitulo(CalendarUtil.criarData(31, 12, anoTitulacao));
			}
		}

		if (!isEmpty(tituloPessoaFisica.getDataFimTitulo())
				&& !isEmpty(componenteCadastroPessoas.getPessoaFisica().getDtNascimento()) && tituloPessoaFisica
						.getDataFimTitulo().before(componenteCadastroPessoas.getPessoaFisica().getDtNascimento()))
			erros.addErro("Data de Início da Titulação não pode ser menor que a data de nascimento.");

		AreaConhecimento area = arvore.getAreaSelecionada();
		ValidatorUtil.validateRequired(area, "Área de Conhecimento", erros);
		if (!isEmpty(area))
			tituloPessoaFisica.setAreaConhecimento(area);

		ValidatorUtil.validateRequired(tituloPessoaFisica.getInstituicaoEnsino(), "Instituição", erros);

		if (tituloPessoaFisica.getGrauAcademico().getId() == GrauAcademico.DOUTORADO_PROFISSIONAL
				&& tituloPessoaFisica.getInstituicaoEnsino().getPais().isPaisBrasil() && anoTitulacao < 2019)
			erros.addErro(
					"Verifique a titulação do docente, o doutorado profissional foi regulamentado pela CAPES em 2019.");

		if (vinculoDocente.getTipoVinculo() == null || vinculoDocente.getTipoVinculo() == '0') {
			erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Tipo de Vínculo com a Instituição");
		}

		if (vinculoDocente.getTipoRegimeTrabalho() == null || vinculoDocente.getTipoRegimeTrabalho() == '0') {
			erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Regime de Trabalho");
		}

		ValidatorUtil.validateRequired(vinculoDocente.getDataInicio(), "Início do Vínculo", erros);
		ValidatorUtil.validateRequired(docente.getCategorias(), "Categoria do Docente no Programa", erros);

		int totalDocenteComDataFimNaoSetada = 0;
		if (ValidatorUtil.isNotEmpty(docente.getCategorias())) {

			Date dataInicioPrograma = programaDao.findDataInicioFuncionamento(getProgramaAtual().getId());
			String dataInicioFormatada = null;

			for (DocenteRelacionamentoCategoria drc1 : docente.getCategorias()) {

				if (dataInicioPrograma != null) {
					if (dataInicioFormatada == null
							&& !CalendarUtil.isOrdemTemporal(dataInicioPrograma, drc1.getDtInicio(), true)) {
						dataInicioFormatada = StringUtil.formataData(dataInicioPrograma);
						erros.addErro("O docente possui categorias com vigências anterior a data de início do programa "
								+ dataInicioFormatada + ". "
								+ "Todas as suas vigências devem ser igual ou posterior a data de início do programa.");
					}
				}

				if (drc1.getDtFim() == null) {
					totalDocenteComDataFimNaoSetada++;
				}

				if (drc1.getCargaHorariaSemanal() == null || drc1.getCargaHorariaSemanal() <= 0) {
					erros.addErro("Todas as Categorias precisam ter Carga Horária Semanal maior que zero.");
				}
				ValidatorUtil.validateRequired(drc1.getCategoriaDocente(), "Categoria", erros);
				ValidatorUtil.validateRequired(drc1.getDtInicio(), "Data Início da Categoria", erros);
				ValidatorUtil.validaDataMaiorDataAtual(drc1.getDtInicio(), "Data Início da Categoria", erros);
				ValidatorUtil.validaDataMaiorDataAtual(drc1.getDtFim(), "Data Fim da Categoria", erros);
				ValidatorUtil.validaOrdemTemporalDatas(drc1.getDtInicio(), drc1.getDtFim(), true,
						"Período da Categoria", erros);

				if (!erros.isEmpty()) {
					break;
				}

				for (DocenteRelacionamentoCategoria drc2 : docente.getCategorias()) {
					if (drc1 != drc2 && ValidatorUtil.existeConcomitancia(drc1.getDtInicio(), drc1.getDtFim(),
							drc2.getDtInicio(), drc2.getDtFim())) {
						erros.addErro("Não é possível existir concomitância de datas entre as categorias do docente.");
						break;
					}
				}
			}
		}

		if (docente.getId() == 0 && totalDocenteComDataFimNaoSetada != 1 && erros.isEmpty()) {
			erros.addErro("O docente deve possuir uma, e apenas uma, categoria sem data fim preenchida.");
		}

		if (!isEmpty(vinculoDocente.getDataInicio())
				&& !ValidatorUtil.isEmpty(componenteCadastroPessoas.getPessoaFisica().getDtNascimento())
				&& vinculoDocente.getDataInicio().before(componenteCadastroPessoas.getPessoaFisica().getDtNascimento()))
			erros.addErro("Data de Início da Vigência não pode ser menor que a data de nascimento.");

		if (componenteCadastroPessoas.getPessoaFisica() != null
				&& componenteCadastroPessoas.getPessoaFisica().getId() > 0) {
			for (CorreioEletronico ce : componenteCadastroPessoas.getPessoaFisica().getEmails()) {
				if (ValidatorUtil.isNotEmpty(ce.getDsCorreioEletronico()) && getCorreioEletronico() != null
						&& ValidatorUtil
								.isNotEmpty(componenteCadastroPessoas.getCorreioEletronico().getDsCorreioEletronico())
						&& !EmailValidator.getInstance().isValid(ce.getDsCorreioEletronico())
						&& !ce.getDsCorreioEletronico()
								.equals(componenteCadastroPessoas.getCorreioEletronico().getDsCorreioEletronico())) {
					erros.addErro("Está associado a esta pessoa um endereço de email inválido: "
							+ ce.getDsCorreioEletronico() + ". Entre em contato com a administração do sistema.");
				}
			}
		}

		processadorDocente.ordernarCategoriasDocente(docente);

		if (ValidatorUtil.isNotEmpty(pies) && ValidatorUtil.isNotEmpty(docente.getCategorias())) {
			if (docente.getCategorias().get(0).getDtInicio().before(pies.getPeriodoAtual().getDataInclusao()))
				erros.addErro(
						"O docente possui categoria(s) com vigência(s) anterior a data de início da instituição de ensino no programa "
								+ CalendarUtil.format(pies.getPeriodoAtual().getDataInclusao(), "dd/MM/yyyy") + ".");
		}

		addMensagens(erros);

		if (erros.isEmpty())
			return true;
		else
			return false;
	}

	/**
	 * Método que realiza o cadastro do docente
	 * 
	 * @return
	 * @throws Exception
	 * @throws ConfiguracaoAmbienteException
	 */
	public String cadastrarDocente() throws NegocioException, DAOException, Exception {
		checkTransacao("coletaOnline.docentes.gerenciar");

		componenteCadastroPessoas.getPessoaFisica()
				.setNacionalidade(componenteCadastroPessoas.getPessoaFisica().getPais());
		setaDataInicioVinculo();

		if (ValidatorUtil.isNotEmpty(pies)) {
			pies = getGenericDao().findByPrimaryKey(pies);
		}

		try {
			
			ProgramaInstituicaoEnsino pIesCadastro = null;

			if (!isProgramaEmRede() || !getProgramaIesAtual().getPrincipal()) {
				pIesCadastro = getProgramaIesAtual();
			} else if (isCoordenadorIesPrincipal()) {
				pIesCadastro = getGenericDao().findByPrimaryKey(pies);
			}

			docente = processaDocente(docente.getCategorias(), docente.getCategoriasRemovidas());

			TituloPessoaFisica titulo = getDao(TituloPessoaFisicaDao.class)
					.findTituloMaisRecenteSucupiraByPessoa(componenteCadastroPessoas.getPessoaFisica().getId());

			tituloPessoaFisicaBase = CloneUtil.clone(titulo);
			processadorDocente.cadastraDocente(tituloPessoaFisicaBase, docente, pIesCadastro,
					obterPessoaFisica(), vinculoDocente, docenteRelacionamentoCategoria,
					tituloPessoaFisica, componenteCadastroPessoas.getAbreviaturas(), getOrcid());

			processadorDocente.asynchInsertIdentLattesSeNaoExistir(componenteCadastroPessoas.getPessoaFisica().getId(),
					getUsuarioLogado());

			finalizarOperacao();
			addMensagemInformacao(
					"Docente cadastrado com sucesso. ATENÇÃO: Caso o docente tenha sido cadastrado com ORCID "
							+ "e na base de dados conste seu registro de CPF, este último será considerado no cadastro.");
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		} catch (Exception e) {
			throw e;
		}

		atuacaoAcademicaDocenteMBean.setDocente(docente);

		return redirect(atuacaoAcademicaDocenteMBean.entrarCadastroQuantitativoDocente());

	}

	private PessoaFisica obterPessoaFisica() {
		PessoaFisica pFisica = new PessoaFisica();
		pFisica = componenteCadastroPessoas.getPessoaFisica();
		pFisica.setIdentificadorRegistrado(componenteCadastroPessoas.getIdentificadorRegistrado());
		pFisica.setNecessidadeEspecial(componenteCadastroPessoas.getPortadorNecessidadesEspeciais().getOpcao());
		pFisica.setCorreioEletronico(new CorreioEletronico());
		pFisica.setCorreioEletronico(componenteCadastroPessoas.getCorreioEletronico());
		pFisica.setNomesAbreviados(componenteCadastroPessoas.getAbreviaturas());
		pFisica.setNomesAbreviadosRemovidos(componenteCadastroPessoas.getAbreviaturasRemovidas());
		pFisica.setCorreioEletronico(componenteCadastroPessoas.getCorreioEletronico());
		
		if (!ValidatorUtil.isEmpty(componenteCadastroPessoas.getPessoaFisica().getPais())) {
			pFisica.setPaisExpedidor(componenteCadastroPessoas.getPessoaFisica().getPais());
			pFisica.setPais(componenteCadastroPessoas.getPessoaFisica().getPais());
		} else {
			pFisica.setPaisExpedidor(getPessoaFisica().getIdentificadorRegistrado().getPaisExpedidor());
			pFisica.setPais(getPessoaFisica().getIdentificadorRegistrado().getPaisExpedidor());
		}
		return pFisica;
	}

	/**
	 * Método que seta os objetos necessários para o processamento de um docente,
	 * para em seguida ser enviado ao processador
	 * 
	 * @param categorias
	 * @param categoriasRemovidas
	 * @return
	 * @throws DAOException
	 */
	private Docente processaDocente(List<DocenteRelacionamentoCategoria> categorias,
			List<DocenteRelacionamentoCategoria> categoriasRemovidas) throws DAOException {

		componenteCadastroPessoas.getPessoaFisica().setTpPessoa('F');
		if (componenteCadastroPessoas.getPessoaFisica().getIdentificadoresRegistrados() == null)
			componenteCadastroPessoas.getPessoaFisica()
					.setIdentificadoresRegistrados(new ArrayList<IdentificadorRegistrado>());

		// Testa se a pessoa Possui o mesmo identificador na lista
		boolean possuiIdentificador = false;
		for (IdentificadorRegistrado ident : componenteCadastroPessoas.getPessoaFisica()
				.getIdentificadoresRegistrados()) {
			if (ident.getNumeroIdentificadorRegistrado().equalsIgnoreCase(componenteCadastroPessoas.getPessoaFisica()
					.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado())) {
				possuiIdentificador = true;
				break;
			}
		}
		// Caso nao possua um idual adiciona na lista
		if (!possuiIdentificador)
			componenteCadastroPessoas.getPessoaFisica().getIdentificadoresRegistrados()
					.add(componenteCadastroPessoas.getPessoaFisica().getIdentificadorRegistrado());

		componenteCadastroPessoas.getPessoaFisica().setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());

		componenteCadastroPessoas.getPessoaFisica().setDsIdentificadorRegistrado(
				componenteCadastroPessoas.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado());
		componenteCadastroPessoas.getPessoaFisica()
				.setIdentificadorRegistrado(componenteCadastroPessoas.getIdentificadorRegistrado());
		componenteCadastroPessoas.getPessoaFisica().setTipoIdentificador(
				componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado());
		componenteCadastroPessoas.getPessoaFisica()
				.setPaisExpedidor(componenteCadastroPessoas.getIdentificadorRegistrado().getPaisExpedidor());

		correioEletronico.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		correioEletronico.setDhUltimaAlteracao(new Date());

		// Apenas cria a finalidade endereco para o
		if (correioEletronico.getId() == 0)
			correioEletronico.setFinalidadeEndereco(new TipoFinalidadeEndereco(TipoFinalidadeEndereco.CONTATO));

		correioEletronico.setInPrincipalFinalidade('N');

		Docente docenteAuxiliar = new Docente();
		docenteAuxiliar.setPapelPessoa(new PapelPessoa());
		docenteAuxiliar.getPapelPessoa().setPessoa(componenteCadastroPessoas.getPessoaFisica());
		docenteAuxiliar.setCategorias(categorias);
		docenteAuxiliar.setCategoriasRemovidas(categoriasRemovidas);

		if (ValidatorUtil.isNotEmpty(docente.getAssociacaoDocenteMinterDinters()))
			docenteAuxiliar.setAssociacaoDocenteMinterDinters(docente.getAssociacaoDocenteMinterDinters());

		tituloPessoaFisica.setPessoaFisica(componenteCadastroPessoas.getPessoaFisica());

		return docenteAuxiliar;
	}

	public boolean isDesabilitarAlteracaoPaisDocumento() {
		return componenteCadastroPessoas.getIdentificadorRegistrado() != null
				&& componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado() != null
				&& (componenteCadastroPessoas.getIdentificadorRegistrado().getId() != 0 || componenteCadastroPessoas
						.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isCPF());
	}

	public boolean isDesabilitarAlteracaoDadosOutrasIes(Docente docente) throws DAOException {
		return getProgramaIesAtual() != null && getProgramaIesAtual().getPrincipal() != null
				&& !getProgramaIesAtual().getPrincipal() && // É coordenador local
				getProgramaIesAtual().getId() != docente.getProgramaInstituicaoEnsino().getId() && // Alterando docente
																									// que não é da Ies
																									// do Coordenador
				!isPermiteCoordLocalAlterarDocentesOutrasIes();
	}

	public boolean isProgramaEmRede() {
		return programasIes != null && programasIes.size() > 1;
	}

	public boolean isCoordenadorIesPrincipal() {
		return getProgramaIesAtual() != null && getProgramaIesAtual().getPrincipal() != null
				&& getProgramaIesAtual().getPrincipal();
	}

	public List<SelectItem> getInstituicoesEnsinoRede() {
		List<SelectItem> itens = new ArrayList<SelectItem>();

		if (alterarPessoa) {
			ProgramaInstituicaoEnsino pies = getGenericDao()
					.findByPrimaryKey(docente.getAssociacaoIesDocenteAtual().getProgramaInstituicaoEnsino());

			SelectItem item = new SelectItem();
			item.setLabel(pies.getInstituicaoEnsino().getNmPessoa() + " ("
					+ pies.getInstituicaoEnsino().getSgInstituicaoEnsino() + ")");
			item.setValue(pies.getId());

			itens.add(item);

			return itens;
		}

		programasIes = getDao(ProgramaInstituicaoEnsinoDao.class).findByPrograma(getProgramaAtual().getId(), null,
				true);

		if (!ValidatorUtil.isEmpty(programasIes)) {
			for (ProgramaInstituicaoEnsino pies : programasIes) {
				SelectItem item = new SelectItem();
				item.setLabel(pies.getInstituicaoEnsino().getNmPessoa() + " ("
						+ pies.getInstituicaoEnsino().getSgInstituicaoEnsino() + ")");

				if (pies.getPrincipal()) {
					item.setLabel(item.getLabel() + " (IES PRINCIPAL)");
				}

				item.setValue(pies.getId());
				itens.add(item);
			}
		}

		return itens;
	}

	public boolean isPermiteInserirCHSemanal() {
		/*
		 * return vinculoDocente!= null && vinculoDocente.getTipoRegimeTrabalho()!=
		 * null;
		 */
		return true;
	}

	/**
	 * Método que direciona para a alteração do docente
	 * 
	 * @param idCategoriaDocenteProgramaIES
	 * @return
	 * @throws Exception
	 */
	public String entrarAlterarDocente(Long idDocente) throws Exception {

		checkTransacao("coletaOnline.docentes.gerenciar");

		iniciarOperacao();
		exibeCheckBuscas = false;
		alterarPessoa = true;
		componenteCadastroPessoas.setDisabledSexo(true);
		componenteCadastroPessoas.setAlterarPessoa(true);
		componenteCadastroPessoas.setDisabledDataNascimento(true);

		carregaComboMinterDinter();
		docenteMinterDinter = new AssociacaoDocenteMinterDinter();
		docenteMinterDinter.setProgramaMinterDinter(new ProgramaMinterDinter());
		docentesRelOutrosProgramas = new ArrayList<DocenteRelacionamentoCategoria>();

		habilitaComboIesEmRede = false;
		limparAbreviaturas();
		docenteRelCategoria = new DocenteRelacionamentoCategoria();
		docenteRelCategoria.setCategoriaDocente(new CategoriaDocente());

		arvore.reset();
		Docente docente = new Docente();
		docente = getGenericDao().findByPrimaryKey(Docente.class, idDocente);

		carregaDadosAlteracao(docente);
		docente.setCategoriasRemovidas(new ArrayList<DocenteRelacionamentoCategoria>());
		programasIes = getDao(ProgramaInstituicaoEnsinoDao.class).findByPrograma(getProgramaAtual().getId(), null,
				true);
		atualizarIndexMinterDinter();

		return redirect(CADASTRO_DOCENTE);

	}

	/**
	 * Método que direciona para a alteração do docente
	 * 
	 * @return
	 * @throws Exception
	 */
	public String preAlterar() throws Exception {

		checkTransacao("coletaOnline.docentes.gerenciar");

		iniciarOperacao();
		exibeCheckBuscas = false;
		alterarPessoa = true;
		componenteCadastroPessoas.setDisabledSexo(true);
		componenteCadastroPessoas.setAlterarPessoa(true);
		componenteCadastroPessoas.setDisabledDataNascimento(true);

		carregaComboMinterDinter();
		docenteMinterDinter = new AssociacaoDocenteMinterDinter();
		docenteMinterDinter.setProgramaMinterDinter(new ProgramaMinterDinter());
		docentesRelOutrosProgramas = new ArrayList<DocenteRelacionamentoCategoria>();

		habilitaComboIesEmRede = false;
		limparAbreviaturas();
		docenteRelCategoria = new DocenteRelacionamentoCategoria();
		docenteRelCategoria.setCategoriaDocente(new CategoriaDocente());

		arvore.reset();

		Docente docente = recuperaDocente();

		if (docente == null) {
			addMensagemErro("O docente não encontra-se mais na base de dados.");
			return cancelar();
		}

		carregaDadosAlteracao(docente);
		docente.setCategoriasRemovidas(new ArrayList<DocenteRelacionamentoCategoria>());
		programasIes = getDao(ProgramaInstituicaoEnsinoDao.class).findByPrograma(getProgramaAtual().getId(), null,
				true);
		atualizarIndexMinterDinter();

		return redirect(CADASTRO_DOCENTE);
	}

	/**
	 * Atualiza o index da coleção das associacoes com minter dinter
	 */
	public void atualizarIndexMinterDinter() {
		if (docente.getAssociacaoDocenteMinterDinters() != null) {
			int index = 0;
			for (AssociacaoDocenteMinterDinter associacao : docente.getAssociacaoDocenteMinterDinters())
				associacao.setIndex(index++);
		}
	}

	/**
	 * Recupera os dados do docente
	 * 
	 * @return
	 * @throws Exception
	 */
	public Docente recuperaDocente() throws Exception {
		Docente docente = new Docente();

		if (isAlteracaoColeta()) {
			getMBean(ManutencaoDocenteMBean.class).entrarListagem();
			setAlteracaoColeta(false);
			docente = getDao(DocenteDao.class).findByPrimaryKey(Docente.class, getIdObj());
		} else {
			setAlteracaoColeta(false);
			Long idDocente = getParameterLong("id_docente");
			docente = getGenericDao().findByPrimaryKey(Docente.class, idDocente);
		}

		return docente;
	}

	/**
	 * Método que realiza o carregamento dos dados necessários para a realização da
	 * alteração
	 * 
	 * @param docenteParaAlterar
	 * @throws DAOException
	 */
	public void carregaDadosAlteracao(Docente docenteParaAlterar) throws DAOException {

		Docente docenteAlteracao = getGenericDao().findByPrimaryKey(docenteParaAlterar);

		docenteAlteracao.setCategorias(getGenericDao().findByField(DocenteRelacionamentoCategoria.class, "docente.id",
				docenteAlteracao.getId()));
		ordenarCategorias(docenteAlteracao.getCategorias());

		pies = docenteAlteracao.getProgramaInstituicaoEnsino();

		PessoaFisica pessoaF = (PessoaFisica) servicoPessoa
				.recuperarPessoaServico(docenteAlteracao.getSubPapel().getPessoa().getId());

		componenteCadastroPessoas.setPessoaFisica(pessoaF);

		CorreioEletronico email = correioEletronicoDao.findProjetadoByPessoa(pessoaF.getId());
		if (ValidatorUtil.isEmpty(email))
			email = new CorreioEletronico();
		componenteCadastroPessoas.setCorreioEletronico(email);
		IdentificadorRegistrado identificador = pessoaF.getCPFouPassaporte();
		if ((identificador.getTipoIdentificadorRegistrado().getDsTipoIdentificador().equals("CPF"))) {
			componenteCadastroPessoas.getTiposIdentificador().add(getGenericDao()
					.findByPrimaryKey(TipoIdentificadorRegistrado.class, TipoIdentificadorRegistrado.CPF));
		} else if ((identificador.getTipoIdentificadorRegistrado().getDsTipoIdentificador().equals("ORCID"))) {
			componenteCadastroPessoas.getTiposIdentificador().add(getGenericDao()
					.findByPrimaryKey(TipoIdentificadorRegistrado.class, TipoIdentificadorRegistrado.ORCID));
		} else if ((identificador.getTipoIdentificadorRegistrado().getDsTipoIdentificador().equals("Passaporte"))) {
			componenteCadastroPessoas.getTiposIdentificador().add(getGenericDao()
					.findByPrimaryKey(TipoIdentificadorRegistrado.class, TipoIdentificadorRegistrado.PASSAPORTE));
		} else {
			componenteCadastroPessoas.getTiposIdentificador().add(getGenericDao().findByPrimaryKey(
					TipoIdentificadorRegistrado.class, TipoIdentificadorRegistrado.IDENTIFICADOR_CAPES));
		}

		componenteCadastroPessoas.setIdentificadorRegistrado(identificador);
		TituloPessoaFisica titulo = getDao(TituloPessoaFisicaDao.class).findTituloMaisRecenteSucupiraByPessoa(pessoaF.getId());

		VinculoEmprego vinculo = vinculoDocenteDao.findByRelPessoaPrograma(
				docenteAlteracao.getRelacionamentoPessoa().getId(), getProgramaAtual().getId());

		docente = docenteAlteracao;

		// Carrega informações sobre os programas minter dinter associados ao docente
		docente.setAssociacaoDocenteMinterDinters(getGenericDao().findByField(AssociacaoDocenteMinterDinter.class,
				"docente.id", docenteAlteracao.getId()));
		for (AssociacaoDocenteMinterDinter associacao : docente.getAssociacaoDocenteMinterDinters())
			associacao.getProgramaMinterDinter()
					.setInstituicoes(minterDinterInstituicaoMap.get(associacao.getProgramaMinterDinter().getId()));

		setPessoaFisica(pessoaF);
		correioEletronico = email;
		setIdentificadorRegistrado(identificador);
		tituloPessoaFisica = CloneUtil.clone(titulo);
		tituloPessoaFisicaBase = CloneUtil.clone(titulo);

		setSicaBolsaPessoa(new SicaBolsaPessoa());
		getSicaBolsaPessoa().inicializaDados();
		getSicaBolsaPessoa().setPessoa(getPessoaFisica());
		getSicaBolsaPessoa().setSicaBolsa(
				getDao(SicaBolsaDao.class).findByDocumento(identificador.getNumeroIdentificadorRegistrado()));

		if (getSicaBolsaPessoa() == null) {
			setSicaBolsaPessoa(new SicaBolsaPessoa());
			getSicaBolsaPessoa().inicializaDados();
		}

		// Caso o docente tenha identificador passaporte na PESSOA mas não tenha em
		// corporativo.identificador_registrado
		if ((getIdentificadorRegistrado() == null || getIdentificadorRegistrado().getId() == 0)
				&& ValidatorUtil.isNotEmpty(getPessoaFisica())
				&& ValidatorUtil.isNotEmpty(getPessoaFisica().getDsIdentificadorRegistrado())
				&& ValidatorUtil.isNotEmpty(getPessoaFisica().getTipoIdentificador())
				&& ValidatorUtil.isNotEmpty(getPessoaFisica().getPaisExpedidor())
				&& getPessoaFisica().getTipoIdentificador().getId() == TipoIdentificadorRegistrado.PASSAPORTE) {

			br.gov.capes.corporativo.dominio.IdentificadorRegistrado identificadorNovo = new br.gov.capes.corporativo.dominio.IdentificadorRegistrado();
			identificadorNovo.setDsUsuarioUltimaAlteracao("SUCUPIRA");
			identificadorNovo.setDataExpedicao(null);
			identificadorNovo.setDhUltimaAlteracao(new Date());
			identificadorNovo.setFimValidade(null);
			identificadorNovo.setInicioValidade(null);
			identificadorNovo.setNomeOrgaoExpedidor(null);
			identificadorNovo.setNrVersao(1);
			identificadorNovo.setNumeroIdentificadorRegistrado(getPessoaFisica().getDsIdentificadorRegistrado());
			identificadorNovo.setPaisExpedidor(getPessoaFisica().getPaisExpedidor());
			identificadorNovo.setPessoa(getPessoaFisica());
			identificadorNovo.setTipoIdentificadorRegistrado(getPessoaFisica().getTipoIdentificador());
			identificadorNovo.setUfOrgaoExpediror(null);
			setIdentificadorRegistrado(identificadorNovo);

		}

		/* - Devido o cache do hibernate - */
		if (getPessoaFisica().getPais() != null) {
			getPessoaFisica().setPais(CloneUtil.clone(getPessoaFisica().getPais()));
		}
		/* - Devido o cache do hibernate - */
		if (getPessoaFisica().getPaisExpedidor() != null) {
			getPessoaFisica().setPaisExpedidor(CloneUtil.clone(getPessoaFisica().getPaisExpedidor()));
		} else if (getIdentificadorRegistrado() != null
				&& getIdentificadorRegistrado().getTipoIdentificadorRegistrado() != null
				&& getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isCPF()) {
			getPessoaFisica().setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));
		}

		if (getPessoaFisica() != null) {
			if (ValidatorUtil.isNotEmpty(getPessoaFisica().getEmails()))
				getPessoaFisica().getEmails().iterator();
			if (ValidatorUtil.isNotEmpty(getPessoaFisica().getIdentificadoresRegistrados()))
				getPessoaFisica().getIdentificadoresRegistrados().iterator();
			if (ValidatorUtil.isNotEmpty(getPessoaFisica().getEnderecosFisicos()))
				getPessoaFisica().getEnderecosFisicos().iterator();
			if (ValidatorUtil.isNotEmpty(getPessoaFisica().getEnderecosURL()))
				getPessoaFisica().getEnderecosURL().iterator();
			if (ValidatorUtil.isNotEmpty(getPessoaFisica().getTelefones()))
				getPessoaFisica().getTelefones().iterator();

			getPessoaFisica().setIdentificadorRegistrado(identificador);
		}

		if (!ValidatorUtil.isEmpty(tituloPessoaFisica)) {
			if (ValidatorUtil.isEmpty(tituloPessoaFisica.getAreaConhecimento()))
				arvore.setAreaSelecionada(new AreaConhecimento());
			else
				arvore.setAreaSelecionada(tituloPessoaFisica.getAreaConhecimento());

			if (ValidatorUtil.isEmpty(tituloPessoaFisica.getInstituicaoEnsino()))
				tituloPessoaFisica.setInstituicaoEnsino(new InstituicaoEnsino());

			if (ValidatorUtil.isEmpty(tituloPessoaFisica.getInstituicaoEnsino().getPais())) {
				tituloPessoaFisica.getInstituicaoEnsino().setPais(new Pais(Pais.PAIS_BRASIL));
				paisTitulacao = new Pais(Pais.PAIS_BRASIL);
			} else
				paisTitulacao = tituloPessoaFisica.getInstituicaoEnsino().getPais();

			if (ValidatorUtil.isNotEmpty(tituloPessoaFisica.getDataFimTitulo()))
				anoTitulacao = CalendarUtil.getAno(tituloPessoaFisica.getDataFimTitulo());

		} else {
			tituloPessoaFisica = new TituloPessoaFisica();
			tituloPessoaFisica.setGrauAcademico(new GrauAcademico());
			tituloPessoaFisica.setInstituicaoEnsino(new InstituicaoEnsino());
			tituloPessoaFisica.getInstituicaoEnsino().setPais(new Pais());
			tituloPessoaFisica.setPessoaFisica(pessoaF);
			paisTitulacao = new Pais();
		}

		vinculoDocenteDao.clearSession();

		vinculoDocente = vinculo;
		if (isEmpty(vinculoDocente))
			vinculoDocente = new VinculoEmprego();
		componenteCadastroPessoas.setAbreviaturas(nomeAbntDao.findAllByPessoaFisica(pessoaF.getId()));
		for (NomeAbnt n : componenteCadastroPessoas.getAbreviaturas()) {
			n.setNomeAbntPrincipal(n.getInPrincipal().equals('S'));

			if (componenteCadastroPessoas.getPessoaFisica().getPais() == null) {
				componenteCadastroPessoas.getPessoaFisica().setPais(new Pais());
			}
			if (componenteCadastroPessoas.getIdentificadorRegistrado().getPaisExpedidor() == null) {
				componenteCadastroPessoas.getIdentificadorRegistrado().setPaisExpedidor(new Pais());
			}

			componenteCadastroPessoas.atualizaAbreviatura();
		}

		if (!ValidatorUtil.isEmpty(tituloPessoaFisica)
				&& ValidatorUtil.isEmpty(tituloPessoaFisica.getInstituicaoEnsino())) {
			tituloPessoaFisica.setInstituicaoEnsino(new InstituicaoEnsino());

			Pais pais = new Pais();
			pais.setId(Pais.PAIS_BRASIL);
			tituloPessoaFisica.getInstituicaoEnsino().setPais(pais);
			paisTitulacao = new Pais(Pais.PAIS_BRASIL);
		}

		setOrcid(null);
		if (!ValidatorUtil.isEmpty(getPessoaFisica())) {
			docentesRelOutrosProgramas = getDao(DocenteRelacionamentoCategoriaDao.class)
					.buscaDocentesComProgramaInstituicaoVigentes(getPessoaFisica().getId(), getProgramaAtual().getId());

			IdentificadorRegistrado orcid = getDao(IdentificadorRegistradoDao.class)
					.findByPessoaTipoIdentificador(getPessoaFisica().getId(), TipoIdentificadorRegistrado.ORCID);
			if (ValidatorUtil.isNotEmpty(orcid)) {
				setOrcid(orcid);
			}
		}

	}

	/**
	 * Método responsável por limpar os dados da Intituição de Ensino do cadastro
	 * 
	 * @param e
	 */
	public void limparIesTitulo(AjaxBehaviorEvent e) {
		Pais paisIes = tituloPessoaFisica.getInstituicaoEnsino().getPais();

		tituloPessoaFisica.setInstituicaoEnsino(new InstituicaoEnsino());
		if (paisIes == null)
			tituloPessoaFisica.getInstituicaoEnsino().setPais(new Pais());
		else
			tituloPessoaFisica.getInstituicaoEnsino().setPais(paisIes);
	}

	public void atualizarIesTitulo(AjaxBehaviorEvent e) throws DAOException {
		tituloPessoaFisica.setInstituicaoEnsino(getGenericDao().findByPrimaryKey(InstituicaoEnsino.class,
				tituloPessoaFisica.getInstituicaoEnsino().getId()));

		if (ValidatorUtil.isEmpty(tituloPessoaFisica.getInstituicaoEnsino())) {
			tituloPessoaFisica.setInstituicaoEnsino(new InstituicaoEnsino());
			Pais pais = new Pais();
			pais.setId(Pais.PAIS_BRASIL);
			tituloPessoaFisica.getInstituicaoEnsino().setPais(pais);
		}
	}

	/**
	 * Método que realiza a alteração do docente
	 * 
	 * @return
	 * @throws NegocioException
	 * @throws ServiceException
	 * @throws Exception
	 * @throws ConfiguracaoAmbienteException
	 * 
	 *                                       19/08/21 - Inclusão do try/catch para
	 *                                       encapsular as mensagens de erros no
	 *                                       acionamento do serviço.
	 */
	public String alterarDocente() throws DAOException, NegocioException, ServiceException {
		checkTransacao("coletaOnline.docentes.gerenciar");

		componenteCadastroPessoas.getPessoaFisica().setNacionalidade(getPessoaFisica().getPais());
		setaDataInicioVinculo();
		
		if (ValidatorUtil.isNotEmpty(pies)) {
			pies = getGenericDao().findByPrimaryKey(pies);
		}

		try {

			processadorDocente.alteraDocente(tituloPessoaFisicaBase, pies, correioEletronico, docente,
					componenteCadastroPessoas.getPessoaFisica(), tituloPessoaFisica, vinculoDocente,
					docenteRelacionamentoCategoria, componenteCadastroPessoas.getAbreviaturas(),
                    componenteCadastroPessoas.getAbreviaturasRemovidas(), getOrcid());
		} catch (EJBException e) {
			throw new NegocioException(((EJBException) e).getCausedByException().getMessage().replace('[', ' ')
					.replace(']', ' ').replaceAll("mensagem=", " "));
		} catch (NegocioException e) {
			throw new NegocioException(e.getListaMensagens());
		} catch (Exception e) {
			throw new NegocioException(
					"Ocorreu um erro ao tentar cadastrar o docente.Por favor, verifique e tente novamente");
		}

		processadorDocente.asynchInsertIdentLattesSeNaoExistir(componenteCadastroPessoas.getPessoaFisica().getId(),
				getUsuarioLogado());

		addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Docente");

		docenteAfastamentoMBean.setDocente(docente);
		docenteAfastamentoMBean.setDocenteRelCategoria(docenteRelCategoria);
		atuacaoAcademicaDocenteMBean.setDocente(docente);
		atuacaoAcademicaDocenteMBean.setDocenteRelCategoria(docenteRelCategoria);

		finalizarOperacao();

		return atuacaoAcademicaDocenteMBean.entrarCadastroQuantitativoDocente();

	}

	public String getAlertaReferenciaAlteracao() throws DAOException, NegocioException {

		if (ValidatorUtil.isNotEmpty(docente)) {

			List<Orientacao> orientacoes = orientacaoDao.findByRelacionamentoPrograma(
					docente.getRelacionamentoPessoa().getId(), 0, docente.getPrograma().getId());
			List<MembroProjeto> projetos = membroProjetoDao.findByCategoriaPrograma(0, docente.getId(), 0, 0, 0);

			boolean temProjetos = validatePeriodoConcomitanteProjeto(projetos);
			;
			boolean temOrientacoes = validatePeriodoConcomitanteOrientacao(orientacoes);

			if (temOrientacoes && temProjetos)
				return "ATENÇÃO! Ao concluir essa operação, o(s) vinculo(s) do docente em projetos(s) de pesquisa e (co)orientação(ões) será(ão) finalizado(s). Deseja realmente continuar?";

			if (temProjetos)
				return "ATENÇÃO! Ao concluir essa operação, o(s) vinculo(s) do docente em projetos(s) de pesquisa será(ão) finalizado(s). Deseja realmente continuar?";

			if (temOrientacoes)
				return "ATENÇÃO! Ao concluir essa operação, o(s) vinculo(s) do docente em (co)orientação(ões) será(ão) finalizado(s). Deseja realmente continuar?";

		}
		return null;
	}

	public boolean isMostrarReferenciaAlteracao() throws DAOException, NegocioException {

		for (DocenteRelacionamentoCategoria vinculo : docente.getCategorias()) {
			if (vinculo.getDtFim() == null && vinculo.getId() > 0)
				return false;

			Date dataAtual = new Date();

			if (vinculo.getDtFim() != null && vinculo.getDtFim().after(dataAtual))
				return false;
		}

		if (ValidatorUtil.isNotEmpty(docente)) {

			List<Orientacao> orientacoes = orientacaoDao.findByRelacionamentoPrograma(
					docente.getRelacionamentoPessoa().getId(), 0, docente.getPrograma().getId());
			List<MembroProjeto> projetos = membroProjetoDao.findByCategoriaPrograma(0, docente.getId(), 0, 0, 0);

			return validatePeriodoConcomitanteProjeto(projetos) || validatePeriodoConcomitanteOrientacao(orientacoes);

		}
		return false;
	}

	public boolean validatePeriodoConcomitanteProjeto(List<MembroProjeto> projetos) throws NegocioException {

		List<Pair<Date, Date>> datas = new ArrayList<>();

		for (DocenteRelacionamentoCategoria vinculo : docente.getCategorias()) {
			datas.add(new Pair<Date, Date>(vinculo.getDtInicio(), vinculo.getDtFim()));
		}

		List<Pair<Date, Date>> datasValidacao = PeriodoUtil.getPeriodoContinuo(datas);

		for (MembroProjeto m : projetos) {
			for (Pair<Date, Date> vinculo : datasValidacao) {
				if (vinculo.getSecond() != null && !vinculo.getSecond().before(m.getDataInicio())
						&& !vinculo.getFirst().after(m.getDataInicio()) && m.getDataFim() == null)
					return true;
			}
		}
		return false;

	}

	public boolean validatePeriodoConcomitanteOrientacao(List<Orientacao> orientacoes) throws NegocioException {

		List<Pair<Date, Date>> datas = new ArrayList<>();

		for (DocenteRelacionamentoCategoria vinculo : docente.getCategorias()) {
			datas.add(new Pair<Date, Date>(vinculo.getDtInicio(), vinculo.getDtFim()));
		}

		List<Pair<Date, Date>> datasValidacao = PeriodoUtil.getPeriodoContinuo(datas);

		for (Orientacao orientacao : orientacoes) {
			for (Pair<Date, Date> vinculo : datasValidacao) {
				if (vinculo.getSecond() != null && !vinculo.getSecond().before(orientacao.getInicio())
						&& !vinculo.getFirst().after(orientacao.getInicio()) && orientacao.getFim() == null)
					return true;
			}
		}
		return false;
	}

	/**
	 * Método que direciona para o cadastro do QuantitativoDocente (Atuação
	 * Acadêmica)
	 * 
	 * @return
	 * @throws Exception
	 * @throws ConfiguracaoAmbienteException
	 */
	public String entrarCadastroQuantitativoDocente() throws ConfiguracaoAmbienteException, Exception {
		checkTransacao("coletaOnline.docentes.gerenciar");

		atuacaoAcademicaDocenteMBean.setDocente(docente);
		atuacaoAcademicaDocenteMBean.setDocenteRelCategoria(docenteRelCategoria);
		return (atuacaoAcademicaDocenteMBean.entrarCadastroQuantitativoDocente());
	}

	/**
	 * Método que direciona para o Cadastro do afastamento do docente
	 * 
	 * @return
	 */
	public String entrarPassoCadastroAfastamento() throws Exception {
		checkTransacao("coletaOnline.docentes.gerenciar");

		docenteAfastamentoMBean.setDocente(docente);
		docenteAfastamentoMBean.setDocenteRelCategoria(docenteRelCategoria);
		return getDocenteAfastamentoMBean().entrarCadastroDocenteAfastamento();
	}

	/**
	 * Método responsável por adicionar a abreviatura do Docente
	 * 
	 * @param e
	 */
	public void adicionarAbreviatura(AjaxBehaviorEvent e) {

		if (!validateAbreviatura(e))
			return;

		abreviatura.setNomeAbntPrincipal(abreviaturas.isEmpty());

		abreviaturas.add(abreviatura);

		abreviatura = new NomeAbnt();
	}

	public void adicionarCategoria() throws DAOException, NegocioException {

		docenteRelCategoria.setCategoriaDocente(new CategoriaDocente());
		docenteRelCategoria.getCategoriaDocente().setId(docenteRelCategoria.getId());
        docenteRelCategoria.getCategoriaDocente().setDataInicio(docenteRelCategoria.getDtInicio());
        docenteRelCategoria.getCategoriaDocente().setDataFim(docenteRelCategoria.getDtFim());
        docenteRelCategoria.getCategoriaDocente().setQtdCargaHorariaSemanal(docenteRelCategoria.getCargaHorariaSemanal());
        docenteRelCategoria.getCategoriaDocente().setDhUltimaAlteracao(new Date());
        docenteRelCategoria.getCategoriaDocente().setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		
        processadorDocente.validaCadastroCategoria(docenteRelCategoria, docente);
		
		docenteRelCategoria.setCategoriaDocente(getGenericDao().findByPrimaryKey(docenteRelCategoria.getCategoriaDocente()));
		docenteRelCategoria.setId(0);
		docente.getCategorias().add(docenteRelCategoria);
		docenteRelacionamentoCategoria.add(docenteRelCategoria);
		docenteRelCategoria = new DocenteRelacionamentoCategoria();
		docenteRelCategoria.setCategoriaDocente(new CategoriaDocente());
		
		ordenarCategorias(docente.getCategorias());

	}

	public void removerCategoria(DocenteRelacionamentoCategoria drcRemover) {
		List<DocenteRelacionamentoCategoria> categoriasRestantes = new ArrayList<DocenteRelacionamentoCategoria>();
		for (DocenteRelacionamentoCategoria drc : docente.getCategorias()) {
			if (drc != drcRemover) {
				categoriasRestantes.add(drc);
			} else if (drcRemover.getId() != 0) {
				if (ValidatorUtil.isEmpty(docente.getCategoriasRemovidas())) {
					docente.setCategoriasRemovidas(new ArrayList<DocenteRelacionamentoCategoria>());
				}
				docente.getCategoriasRemovidas().add(drc);
			}
		}
		docente.setCategorias(categoriasRestantes);
		ordenarCategorias(docente.getCategorias());
	}

	private void ordenarCategorias(List<DocenteRelacionamentoCategoria> categorias) {
		Collections.sort(categorias, new Comparator<Object>() {
			public int compare(Object obj1, Object obj2) {
				DocenteRelacionamentoCategoria drc1 = (DocenteRelacionamentoCategoria) obj1;
				DocenteRelacionamentoCategoria drc2 = (DocenteRelacionamentoCategoria) obj2;
				return (drc2.getDtInicio().compareTo(drc1.getDtInicio()));
			}
		});
	}

	private void setaDataInicioVinculo() {
		if (ValidatorUtil.isNotEmpty(docente.getCategorias()) && vinculoDocente != null) {

			Date maisAntiga = null;
			for (DocenteRelacionamentoCategoria drc : docente.getCategorias()) {
				if (ValidatorUtil.isNotEmpty(drc.getDtInicio())) {
					if (ValidatorUtil.isEmpty(maisAntiga) || maisAntiga.after(drc.getDtInicio()))
						maisAntiga = drc.getDtInicio();
				}
			}

			if (maisAntiga != null)
				vinculoDocente.setDataInicio(maisAntiga);
		}
	}


	/**
	 * Valida se possível o nome do Docente de forma abreviada
	 * 
	 * @param e
	 * @return
	 */
	private boolean validateAbreviatura(AjaxBehaviorEvent e) {

		ListaMensagens lista = new ListaMensagens();

		ValidatorUtil.validateRequired(abreviatura.getNmAbreviadoAbnt(), "Abreviatura", lista);
		ValidatorUtil.validateMaxCaracteres(abreviatura.getNmAbreviadoAbnt(), 255, "Abreviatura", lista);

		if (lista.isEmpty()) {

			abreviatura.setNmAbreviadoAbnt(abreviatura.getNmAbreviadoAbnt().trim());

			for (NomeAbnt n : abreviaturas) {
				if (n.getNmAbreviadoAbnt().trim().toLowerCase()
						.equals(abreviatura.getNmAbreviadoAbnt().toLowerCase())) {
					lista.addErro(MensagensArquitetura.CAMPO_JA_INFORMADO, "Abreviatura");
					break;
				}
			}
		}

		if (!lista.isEmpty()) {
			addMensagensAjax(lista, e.getComponent().getClientId());
			return false;
		}

		return true;
	}

	/**
	 * Método que todos os timpos de vínculo do Docente, utilizadas para popular o
	 * combobox
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getAllComboTipoVinculo() throws Exception {

		Collection<SelectItem> itens = new ArrayList<SelectItem>();

		for (TipoVinculo tv : TipoVinculo.tiposExibicao()) {
			SelectItem item = new SelectItem();
			item.setLabel(tv.getDenominacao());
			item.setValue(tv.getId());
			itens.add(item);
		}

		return itens;
	}

	/**
	 * Método que retorna uma coleção de todos os tipos de regime de trabalho,
	 * utilizadas para popular o combobox
	 * 
	 * @return
	 */
	public Collection<SelectItem> getAllComboTipoRegimeTrabalho() {
		Collection<SelectItem> itens = new ArrayList<SelectItem>();

		for (TipoRegimeTrabalho tr : TipoRegimeTrabalho.tiposExibicao()) {
			SelectItem item = new SelectItem();
			item.setLabel(tr.getDenominacao());
			item.setValue(tr.getId());
			itens.add(item);
		}

		return itens;
	}

	/**
	 * Retorna a descrição da operação do caso de uso: Cadastrar ou Listar/Alterar.
	 * 
	 * @return
	 */
	public String getDescricaoOperacao() {
		if (alterarPessoa)
			return "Alterar";
		else
			return "Cadastrar";
	}

	/**
	 * Combo dos países para instituição de titulação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getAllComboPais() throws Exception {
		List<Pais> lista = getGenericDao().findAll(Pais.class, "nmPais", "asc");
		Collections.sort(lista);
		return toSelectItens(lista, "id", "nmPais");
	}

	/**
	 * Método que retorna uma coleção de carga horaria, utilizadas para popular o
	 * combobox
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getAllComboCargaHoraria() throws Exception {
		return toSelectItens(CargaHorariaVinculo.getCargasExibicao(), "id", "denominacao");
	}

	/**
	 * Método responsável pela atualização da abreviatura do Docente
	 */
	public void atualizaAbreviatura() {
		if (abreviaturas.isEmpty() && !isEmpty(getPessoaFisica().getNmPessoa())) {
			abreviatura.setNmAbreviadoAbnt(StringUtil.geraAbreviaturaNome(getPessoaFisica().getNmPessoa()));
		}
	}

	private void carregaComboMinterDinter() {
		minterDinterInstituicaoMap = new HashMap<Long, List<MinterDinterInstituicao>>();
		comboMinterDinter = new ArrayList<SelectItem>();
		List<ProgramaMinterDinter> programasMinterDinter = getDao(ProgramaMinterDinterDao.class)
				.findPropostasByProgramaIesSemVigencia(getProgramaIesAtual().getId());
		if (ValidatorUtil.isNotEmpty(programasMinterDinter)) {
			if (ValidatorUtil.isNotEmpty(programasMinterDinter)) {
				for (ProgramaMinterDinter p : programasMinterDinter) {
					minterDinterInstituicaoMap.put(p.getId(), p.getInstituicoes());
				}
			}
			comboMinterDinter = toSelectItens(programasMinterDinter, "id", "descricao");
		}
	}

	public void setComboMinterDinter(List<SelectItem> comboMinterDinter) {
		this.comboMinterDinter = comboMinterDinter;
	}

	public AssociacaoDocenteMinterDinter getDocenteMinterDinter() {
		return docenteMinterDinter;
	}

	public void setDocenteMinterDinter(AssociacaoDocenteMinterDinter docenteMinterDinter) {
		this.docenteMinterDinter = docenteMinterDinter;
	}

	private boolean validateMinterDinter() {

		ListaMensagens lista = new ListaMensagens();

		ValidatorUtil.validateRequired(docenteMinterDinter.getProgramaMinterDinter().getId(), "Projeto Minter/Dinter",
				lista);
		ValidatorUtil.validateRequired(docenteMinterDinter.getDataInicio(), "Data Início", lista);
		ValidatorUtil.validaDataMaiorDataAtual(docenteMinterDinter.getDataInicio(), "Data Início", lista);
		ValidatorUtil.validaDataMaiorDataAtual(docenteMinterDinter.getDataFim(), "Data Fim", lista);
		ValidatorUtil.validaOrdemTemporalDatas(docenteMinterDinter.getDataInicio(), docenteMinterDinter.getDataFim(),
				true, "Período", lista);

		if(ValidatorUtil.isEmpty(docente.getAssociacaoDocenteMinterDinters())) {
			docente.setAssociacaoDocenteMinterDinters(new ArrayList<AssociacaoDocenteMinterDinter>()); 
		}
		
		for (AssociacaoDocenteMinterDinter associacao : docente.getAssociacaoDocenteMinterDinters()) {
			if (associacao.getIndex() != docenteMinterDinter.getIndex()) {
				if (associacao.getProgramaMinterDinter().getId() == docenteMinterDinter.getProgramaMinterDinter()
						.getId()) {
					if (ValidatorUtil.existeConcomitancia(associacao.getDataInicio(), associacao.getDataFim(),
							docenteMinterDinter.getDataInicio(), docenteMinterDinter.getDataFim())) {
						lista.addErro(
								"O período informado é concomitante com outro período do docente no mesmo projeto");
					}
				}
			}
		}		
		
		docenteMinterDinter.setProgramaMinterDinter(
				getGenericDao().findByPrimaryKey(docenteMinterDinter.getProgramaMinterDinter()));

		if (ValidatorUtil.isNotEmpty(docenteMinterDinter.getProgramaMinterDinter())) {
			if(ValidatorUtil.isNotEmpty(docenteMinterDinter.getProgramaMinterDinter().getInicio()) && ValidatorUtil.isNotEmpty(docenteMinterDinter.getProgramaMinterDinter().getFim())) {
				if (docenteMinterDinter.getDataInicio().before(docenteMinterDinter.getProgramaMinterDinter().getInicio())
						|| (docenteMinterDinter.getDataFim() != null
								&& docenteMinterDinter.getProgramaMinterDinter().getFim() != null && docenteMinterDinter
										.getDataFim().after(docenteMinterDinter.getProgramaMinterDinter().getFim()))) {
					lista.addErro(
							"Não é possível inserir uma data fora do intervalo de início e fim do programa minter/dinter selecionado.");
				}
			}else {
				lista.addErro(
						"Para que o PCI entre em funcionamento, por gentileza, utilize o menu SOLICITAÇÕES para informar a data de inicio e data fim do Projeto.");				
			}
		}

		if (docenteMinterDinter.getProgramaMinterDinter() == null)
			docenteMinterDinter.setProgramaMinterDinter(new ProgramaMinterDinter());

		if (!lista.isEmpty())
			addMensagens(lista);

		return lista.isEmpty();

	}

	public void adicionarMinterDinter() throws NegocioException {

		processadorDocente.validaMinterDinter(docenteMinterDinter, docente);

		docenteMinterDinter
				.setProgramaMinterDinter(programaDao.findByPrimaryKey(docenteMinterDinter.getProgramaMinterDinter()));
		docenteMinterDinter.getProgramaMinterDinter()
				.setInstituicoes(minterDinterInstituicaoMap.get(docenteMinterDinter.getProgramaMinterDinter().getId()));
		docenteMinterDinter.setDocente(new Docente(docente.getId()));

		if (docenteMinterDinter.getIndex() == -1) {
			docente.getAssociacaoDocenteMinterDinters().add(docenteMinterDinter);
		} else {
			docente.getAssociacaoDocenteMinterDinters().remove(docenteMinterDinter.getIndex());
			docente.getAssociacaoDocenteMinterDinters().add(docenteMinterDinter.getIndex(), docenteMinterDinter);
		}

		atualizarIndexMinterDinter();
		docenteMinterDinter = new AssociacaoDocenteMinterDinter();
		docenteMinterDinter.setProgramaMinterDinter(new ProgramaMinterDinter());
	}

	public void preAlterarMinterDinter(int index) {
		if (docente.getAssociacaoDocenteMinterDinters().get(index) == null) {
			docenteMinterDinter = new AssociacaoDocenteMinterDinter();
		} else {
			docenteMinterDinter = docente.getAssociacaoDocenteMinterDinters().get(index);
		}
	}

	public List<SelectItem> getComboTipoDocumento() {

		List<SelectItem> itens = new ArrayList<SelectItem>();

		itens.add(new SelectItem(TipoIdentificadorRegistrado.CPF, "CPF"));
		itens.add(new SelectItem(TipoIdentificadorRegistrado.ORCID, "ORCID"));

		if (ValidatorUtil.isNotEmpty(tiposDocumentos))
			itens.addAll(tiposDocumentos);

		return itens;
	}

	public void atualizarValoresPessoaPorEmail(AjaxBehaviorEvent e) throws DAOException {
		componenteCadastroPessoas.setMostraMsgTemCpfOrcid(false);
		if (ValidatorUtil.isEmpty(componenteCadastroPessoas.getCorreioEletronico().getDsCorreioEletronico()))
			return;

		List<CorreioEletronico> emails = getDao(CorreioEletronicoDao.class)
				.findEmailByDescricao(componenteCadastroPessoas.getCorreioEletronico().getDsCorreioEletronico().trim());

		if (ValidatorUtil.isNotEmpty(emails)) {
			correioEletronico = new CorreioEletronico();
			correioEletronico = emails.get(0);
			PessoaFisica p = (PessoaFisica) servicoPessoa.recuperarPessoaServico(emails.get(0).getPessoa().getId());
			if ((p.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getDsTipoIdentificador())
					.equals("ORCID")) {
				componenteCadastroPessoas.setTiposIdentificador(new ArrayList<TipoIdentificadorRegistrado>());
				componenteCadastroPessoas.getTiposIdentificador().add(getGenericDao()
						.findByPrimaryKey(TipoIdentificadorRegistrado.class, TipoIdentificadorRegistrado.ORCID));
			} else if((p.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getDsTipoIdentificador())
					.equals("CPF")) {
				componenteCadastroPessoas.setTiposIdentificador(new ArrayList<TipoIdentificadorRegistrado>());
				componenteCadastroPessoas.getTiposIdentificador().add(getGenericDao()
						.findByPrimaryKey(TipoIdentificadorRegistrado.class, TipoIdentificadorRegistrado.CPF));
			}else if((p.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getDsTipoIdentificador())
					.equals("Identificador CAPES")){
				componenteCadastroPessoas.setTiposIdentificador(new ArrayList<TipoIdentificadorRegistrado>());
				componenteCadastroPessoas.getTiposIdentificador().add(getGenericDao()
						.findByPrimaryKey(TipoIdentificadorRegistrado.class, TipoIdentificadorRegistrado.IDENTIFICADOR_CAPES));
				componenteCadastroPessoas.setMostraMsgTemCpfOrcid(!componenteCadastroPessoas.temCpfOrcId(emails.get(0).getPessoa().getId()));	
			}else {
				componenteCadastroPessoas.getTiposIdentificador().add(getGenericDao()
						.findByPrimaryKey(TipoIdentificadorRegistrado.class, TipoIdentificadorRegistrado.PASSAPORTE));
				componenteCadastroPessoas.setMostraMsgTemCpfOrcid(!componenteCadastroPessoas.temCpfOrcId(emails.get(0).getPessoa().getId()));
			}
			componenteCadastroPessoas.setIdentificadorRegistrado(p.getIdentificadorRegistrado());
			componenteCadastroPessoas.setAbreviaturas(nomeAbntDao.findAllByPessoaFisica(p.getId()));
			componenteCadastroPessoas.setPessoaFisica(p);
			componenteCadastroPessoas.setDisableDados(true);
			componenteCadastroPessoas.setPortadorNecessidadesEspeciais(
					EPortadorNecessidadesEspeciais.valueOf(p.getNecessidadeEspecial()));
			IdentificadorRegistrado orcid = identificadorRegistradoDao.findByPessoaTipoIdentificador(p.getId(),
					TipoIdentificadorRegistrado.ORCID);
			if (ValidatorUtil.isNotEmpty(orcid)) {
				componenteCadastroPessoas.setOrcid(orcid);
			} else {
				componenteCadastroPessoas.setOrcid(null);
			}
			buscaTitulacoes(p);
			buscaDadosVinculoDocente(p);
			componenteCadastroPessoas.atualizaAbreviatura();
		} else {
			componenteCadastroPessoas.resetPessoa();
			addMensagemErro("Não foi possível encontrar o email na base de dados da Capes.");
		}
	}
	
	public void atualizaComponenteCadastroPessoasOrcid() {

		limparDados();
		if (!cadastroSemIdentificador && !exibirBuscaPorEmail) {
			try {
				init();
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		} else {
			componenteCadastroPessoas.setDisabledTipoIdentificador(false);
			componenteCadastroPessoas.setDisabledIdentificador(false);
			tituloPessoaFisica = new TituloPessoaFisica();
			arvore.setAreaSelecionada(new AreaConhecimento());
			tituloPessoaFisica.setGrauAcademico(new GrauAcademico());
			tituloPessoaFisica.setInstituicaoEnsino(new InstituicaoEnsino());
			anoTitulacao = 0;
			vinculoDocente = new VinculoEmprego();

			if (cadastroSemIdentificador) {
				exibirBuscaPorEmail = false;
			}

			// componenteCadastroPessoas.init();
			componenteCadastroPessoas.setRenderizalabelIdentificador(true);
			componenteCadastroPessoas.setRenderizalabelNumero(true);
			componenteCadastroPessoas.getTiposIdentificador().clear();

			TipoIdentificadorRegistrado tipoIdentificador = getGenericDao()
					.findByPrimaryKey(TipoIdentificadorRegistrado.class, TipoIdentificadorRegistrado.CPF);
			componenteCadastroPessoas.getTiposIdentificador().add(tipoIdentificador);

			if (cadastroSemIdentificador) {
				componenteCadastroPessoas.getIdentificadorRegistrado().setPaisExpedidor(new Pais());

				tipoIdentificador = getGenericDao().findByPrimaryKey(TipoIdentificadorRegistrado.class,
						TipoIdentificadorRegistrado.ORCID);

				if (tipoIdentificador != null) {
					componenteCadastroPessoas.getIdentificadorRegistrado()
							.setTipoIdentificadorRegistrado(tipoIdentificador);
				}

				componenteCadastroPessoas.getTiposIdentificador().clear();
				componenteCadastroPessoas.getTiposIdentificador().add(tipoIdentificador);

				componenteCadastroPessoas.setRenderizalabelIdentificador(true);
				componenteCadastroPessoas.setRenderizalabelNumero(true);
				componenteCadastroPessoas.setRenderizaDivIdentificadorRegistrado(true);
				componenteCadastroPessoas.setRenderizaPaisDocumento(false);
				// componenteCadastroPessoas.setRenderizaPNE(true);
			} else {
				componenteCadastroPessoas.setRenderizaPaisDocumento(true);
				componenteCadastroPessoas.setRenderizaBuscaPorEmail(false);
			}

			componenteCadastroPessoas.setRenderizaBuscaPorEmail(false);
			componenteCadastroPessoas.setRenderizaEmail(true);
		}

	}

	public void atualizaComponenteCadastroPessoasEmail() {
		limparDados();
		if (!cadastroSemIdentificador && !exibirBuscaPorEmail) {
			try {
				init();
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		} else {
			componenteCadastroPessoas.setDisabledTipoIdentificador(true);
			componenteCadastroPessoas.setDisabledIdentificador(true);
			tituloPessoaFisica = new TituloPessoaFisica();
			arvore.setAreaSelecionada(new AreaConhecimento());
			tituloPessoaFisica.setGrauAcademico(new GrauAcademico());
			tituloPessoaFisica.setInstituicaoEnsino(new InstituicaoEnsino());
			anoTitulacao = 0;
			vinculoDocente = new VinculoEmprego();

			if (exibirBuscaPorEmail) {
				cadastroSemIdentificador = false;
			}

			componenteCadastroPessoas.setRenderizalabelIdentificador(false);
			componenteCadastroPessoas.setRenderizalabelNumero(false);
			componenteCadastroPessoas.setRenderizaBuscaPorEmail(true);
			componenteCadastroPessoas.setRenderizalabelIdentificador(true);
			componenteCadastroPessoas.setRenderizalabelNumero(true);
			componenteCadastroPessoas.getTiposIdentificador().clear();

			TipoIdentificadorRegistrado tipoIdentificador = getGenericDao()
					.findByPrimaryKey(TipoIdentificadorRegistrado.class, TipoIdentificadorRegistrado.CPF);
			componenteCadastroPessoas.getTiposIdentificador().add(tipoIdentificador);

			componenteCadastroPessoas.setRenderizaEmail(true);
		}
	}

	public void removerMinterDinter(AssociacaoDocenteMinterDinter obj) {
		docente.getAssociacaoDocenteMinterDinters().remove(obj);
	}

	public boolean mostrarTabelaMinterDinterAdicionados() {
		return ValidatorUtil.isNotEmpty(docente.getAssociacaoDocenteMinterDinters());
	}

	public boolean isRenderCadastroSemIdentificador() {
		return renderCadastroSemIdentificador;
	}

	public void setRenderCadastroSemIdentificador(boolean renderCadastroSemIdentificador) {
		this.renderCadastroSemIdentificador = renderCadastroSemIdentificador;
	}

	public boolean isCadastroSemIdentificador() {
		return cadastroSemIdentificador;
	}

	public void setCadastroSemIdentificador(boolean cadastroSemIdentificador) {
		this.cadastroSemIdentificador = cadastroSemIdentificador;
	}

	public ComponenteCadastroPessoaMBean getComponenteCadastroPessoas() {
		return componenteCadastroPessoas;
	}

	public void setComponenteCadastroPessoas(ComponenteCadastroPessoaMBean componenteCadastroPessoas) {
		this.componenteCadastroPessoas = componenteCadastroPessoas;
	}

	public boolean isExibirBuscaPorEmail() {
		return exibirBuscaPorEmail;
	}

	public void setExibirBuscaPorEmail(boolean exibirBuscaPorEmail) {
		this.exibirBuscaPorEmail = exibirBuscaPorEmail;
	}

	public boolean isCadastro() {
		return cadastro;
	}

	public void setCadastro(boolean cadastro) {
		this.cadastro = cadastro;
	}

	public Boolean getTitulacaoCapes() {
		return titulacaoCapes;
	}

	public void setTitulacaoCapes(Boolean titulacaoCapes) {
		this.titulacaoCapes = titulacaoCapes;
	}

	public List<DocenteRelacionamentoCategoria> getDocentesRelProgramas() {
		return docentesRelProgramas;
	}

	public void setDocentesRelProgramas(List<DocenteRelacionamentoCategoria> docentesRelProgramas) {
		this.docentesRelProgramas = docentesRelProgramas;
	}

	/**
	 * Método responsável pro retornar todas as áreas de conhecimento do Docente,
	 * utilizadas para popular o combobox
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getAllComboAreaConhecimento() throws Exception {
		return toSelectItens(getGenericDao().findAll(AreaConhecimento.class), "id", "nome");
	}

	/**
	 * Método responsável pro retornar todas as áreas de conhecimento do Docente
	 * 
	 * @return
	 * @throws DAOException
	 */
	public Collection<AreaConhecimento> getAllAreaConhecimento() throws DAOException {
		return getGenericDao().findAll(AreaConhecimento.class);
	}

	public Docente getDocente() {
		return docente;
	}

	public void setDocente(Docente docente) {
		this.docente = docente;
	}

	public CorreioEletronico getCorreioEletronico() {
		return correioEletronico;
	}

	public void setCorreioEletronico(CorreioEletronico correioEletronico) {
		this.correioEletronico = correioEletronico;
	}

	public ProgramaDao getProgramaDao() {
		return programaDao;
	}

	public void setProgramaDao(ProgramaDao programaDao) {
		this.programaDao = programaDao;
	}

	public IdentificadorRegistradoDao getIdentificadorRegistradoDao() {
		return identificadorRegistradoDao;
	}

	public void setIdentificadorRegistradoDao(IdentificadorRegistradoDao identificadorRegistradoDao) {
		this.identificadorRegistradoDao = identificadorRegistradoDao;
	}

	public PessoaDao getPessoaDao() {
		return pessoaDao;
	}

	public void setPessoaDao(PessoaDao pessoaDao) {
		this.pessoaDao = pessoaDao;
	}

	public CorreioEletronicoDao getCorreioEletronicoDao() {
		return correioEletronicoDao;
	}

	public void setCorreioEletronicoDao(CorreioEletronicoDao correioEletronicoDao) {
		this.correioEletronicoDao = correioEletronicoDao;
	}

	public TituloPessoaFisica getTituloPessoaFisica() {
		return tituloPessoaFisica;
	}

	public void setTituloPessoaFisica(TituloPessoaFisica tituloPessoaFisica) {
		this.tituloPessoaFisica = tituloPessoaFisica;
	}

	public boolean isDocenteTituladoIesDoPrograma() {
		return docenteTituladoIesDoPrograma;
	}

	public void setDocenteTituladoIesDoPrograma(boolean docenteTituladoIesDoPrograma) {
		this.docenteTituladoIesDoPrograma = docenteTituladoIesDoPrograma;
	}

	public VinculoEmprego getVinculoDocente() {
		return vinculoDocente;
	}

	public void setVinculoDocente(VinculoEmprego vinculoDocente) {
		this.vinculoDocente = vinculoDocente;
	}

	public ProcessadorCadastroDocente getProcessadorDocente() {
		return processadorDocente;
	}

	public void setProcessadorDocente(ProcessadorCadastroDocente processadorDocente) {
		this.processadorDocente = processadorDocente;
	}

	public AtuacaoAcademicaDocenteMBean getAtuacaoAcademicaDocenteMBean() {
		return atuacaoAcademicaDocenteMBean;
	}

	public void setAtuacaoAcademicaDocenteMBean(AtuacaoAcademicaDocenteMBean atuacaoAcademicaDocenteMBean) {
		this.atuacaoAcademicaDocenteMBean = atuacaoAcademicaDocenteMBean;
	}

	public DataModel<AreaAvaliacaoConhecimento> getModelAreaConhecimento() {
		return modelAreaConhecimento;
	}

	public void setModelAreaConhecimento(DataModel<AreaAvaliacaoConhecimento> modelAreaConhecimento) {
		this.modelAreaConhecimento = modelAreaConhecimento;
	}

	public ArvoreAreaConhecimento getArvore() {
		return arvore;
	}

	public void setArvore(ArvoreAreaConhecimento arvore) {
		this.arvore = arvore;
	}

	public TituloPessoaFisicaDao getTituloPessoaFisicaDao() {
		return tituloPessoaFisicaDao;
	}

	public void setTituloPessoaFisicaDao(TituloPessoaFisicaDao tituloPessoaFisicaDao) {
		this.tituloPessoaFisicaDao = tituloPessoaFisicaDao;
	}

	public VinculoEmpregoDao getVinculoDocenteDao() {
		return vinculoDocenteDao;
	}

	public void setVinculoDocenteDao(VinculoEmpregoDao vinculoDocenteDao) {
		this.vinculoDocenteDao = vinculoDocenteDao;
	}

	public DocenteAfastamentoMBean getDocenteAfastamentoMBean() {
		return docenteAfastamentoMBean;
	}

	public void setDocenteAfastamentoMBean(DocenteAfastamentoMBean docenteAfastamentoMBean) {
		this.docenteAfastamentoMBean = docenteAfastamentoMBean;
	}

	public boolean isAlterarPessoa() {
		return alterarPessoa;
	}

	public void setAlterarPessoa(boolean alterarPessoa) {
		this.alterarPessoa = alterarPessoa;
	}

	public boolean isHabilitaComboIesEmRede() {
		return habilitaComboIesEmRede;
	}

	public void setHabilitaComboIesEmRede(boolean habilitaComboIesEmRede) {
		this.habilitaComboIesEmRede = habilitaComboIesEmRede;
	}

	public PapelPessoaDao getPapelPessoaDao() {
		return papelPessoaDao;
	}

	public void setPapelPessoaDao(PapelPessoaDao papelPessoaDao) {
		this.papelPessoaDao = papelPessoaDao;
	}

	public ManutencaoDocenteMBean getManutencaoDocenteMBean() {
		return manutencaoDocenteMBean;
	}

	public void setManutencaoDocenteMBean(ManutencaoDocenteMBean manutencaoDocenteMBean) {
		this.manutencaoDocenteMBean = manutencaoDocenteMBean;
	}

	public DocenteRelacionamentoCategoria getDocenteRelCategoria() {
		return docenteRelCategoria;
	}

	public void setDocenteRelCategoria(DocenteRelacionamentoCategoria docenteRelCategoria) {
		this.docenteRelCategoria = docenteRelCategoria;
	}

	public List<NomeAbnt> getAbreviaturas() {
		return abreviaturas;
	}

	public void setAbreviaturas(List<NomeAbnt> abreviaturas) {
		this.abreviaturas = abreviaturas;
	}

	public NomeAbnt getAbreviatura() {
		return abreviatura;
	}

	public void setAbreviatura(NomeAbnt abreviatura) {
		this.abreviatura = abreviatura;
	}

	public boolean isDisableDados() {
		return disableDados;
	}

	public void setDisableDados(boolean disableDados) {
		this.disableDados = disableDados;
	}

	public Pais getPaisTitulacao() {
		return paisTitulacao;
	}

	public void setPaisTitulacao(Pais paisTitulacao) {
		this.paisTitulacao = paisTitulacao;
	}

	public int getAnoTitulacao() {
		return anoTitulacao;
	}

	public void setAnoTitulacao(int anoTitulacao) {
		this.anoTitulacao = anoTitulacao;
	}

	public List<ProgramaInstituicaoEnsino> getProgramasIes() {
		return programasIes;
	}

	public void setProgramasIes(List<ProgramaInstituicaoEnsino> programasIes) {
		this.programasIes = programasIes;
	}

	public ProgramaInstituicaoEnsino getPies() {
		return pies;
	}

	public void setPies(ProgramaInstituicaoEnsino pies) {
		this.pies = pies;
	}

	public List<DocenteRelacionamentoCategoria> getDocentesRelOutrosProgramas() {
		return docentesRelOutrosProgramas;
	}

	public void setDocentesRelOutrosProgramas(List<DocenteRelacionamentoCategoria> docentesRelOutrosProgramas) {
		this.docentesRelOutrosProgramas = docentesRelOutrosProgramas;
	}

	public List<SelectItem> getComboMinterDinter() {
		return comboMinterDinter;
	}

	public boolean isExibeCheckBuscas() {
		return exibeCheckBuscas;
	}

	public void setExibeCheckBuscas(boolean exibeCheckBuscas) {
		this.exibeCheckBuscas = exibeCheckBuscas;
	}

}