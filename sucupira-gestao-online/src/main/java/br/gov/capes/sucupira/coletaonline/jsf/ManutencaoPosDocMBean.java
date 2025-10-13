package br.gov.capes.sucupira.coletaonline.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dao.TituloPessoaFisicaDao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.EPortadorNecessidadesEspeciais;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteRelacionamentoCategoriaDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteTurmaDao;
import br.gov.capes.sucupira.coletaonline.dao.MembroProjetoDao;
import br.gov.capes.sucupira.coletaonline.dao.OrientacaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocVinculoDao;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.MembroProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipacoesPessoaPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.PosDocVinculo;
import br.gov.capes.sucupira.coletaonline.negocio.PosDocValidador;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorPosDoc;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.gestaoppg.jsf.ArvoreAreaConhecimento;

@SucupiraScoped
public class ManutencaoPosDocMBean extends AbstractCadastroPessoaMBean<PosDoc> implements ComponenteCadastroPessoa {

	private static final long serialVersionUID = 4175869920734863939L;

	private static final String FORM = "/coleta_online/posDoc/formManutencaoPosDoc";
    private static final String LISTAGEM = "/coleta_online/posDoc/listagemManutencaoPosDoc";
    private static final String FORM_VINCULO = "/coleta_online/posDoc/formVinculoPosDoc";

    @EJB
    private ProcessadorPosDoc processadorPosDoc;
    
    @Inject
    private PosDocValidador posDocValidador;
    
    @Inject
    private MembroProjetoDao membroProjetoDao;
    
    @Inject
    private OrientacaoDao orientacaoDao;

    @Inject
    private ComponenteCadastroPessoaMBean componenteCadastroPessoas;

    @Inject
    private ControladorPaginacaoListagem componentePaginacao;

    @Inject
    private ArvoreAreaConhecimento arvore;

    @Inject
    private TituloPessoaFisicaDao tituloPessoaFisicaDao;

    @Inject
    private IdentificadorRegistradoDao identificadorRegistradoDao;

    @Inject
    private PosDocDao posDocDao;
    
    @Inject
    private PosDocVinculoDao posDocVinculoDao;

    @Inject
    private PessoaDao pessoaDao;

    @Inject
    private CorreioEletronicoDao correioEletronicoDao;

    @Inject
    private NomeAbntDao nomeAbntDao;
    
    @Inject
    private DiscenteDao discenteDao;

    @Inject
    private DocenteDao docenteDao;

    @Inject
    private ParticipanteExternoDao participanteExternoDao;

    @Inject
    private DocenteRelacionamentoCategoriaDao docenteRelacionamentoCategoriaDao;
    
    @Inject
    private DocenteTurmaDao docenteTurmaDao;
    private boolean cadastro;
    private CorreioEletronico correioEletronico;
    private boolean checkNomePosDoc;
    
    private boolean checkPosDoc;

    private Integer ano;
    private String nomePosDoc;

    private Integer anoConsulta;
    private String nomePosDocConsulta;
    private long iesConsulta;

    private List<PosDoc> listaPosDoc;
    private Map<Long, List<PosDoc>> mapPosDoc;

    private boolean checkIesOrigem;

    private Boolean titulacaoCapes;
    private TituloPessoaFisica tituloPessoaFisica;
    private int anoTitulacao;
    private Pais paisTitulacao;
    private boolean disableTitulacao;

    private boolean exibirBuscaPorEmail;
    private boolean renderCadastroSemIdentificador;

	/** Indica se o programa está em rede */
	private boolean programaEmRede;

	/** Vinculo do pó-doc a ser cadastrada */
	private PosDocVinculo vinculo;
	
	private List<PosDocVinculo> vinculosRemovidos;
	
	private boolean vincular;
	private Date dataVinculo;
    private boolean cadastroSemIdentificador = false;
    private boolean exibeCheckBuscas = true;
    /** Representa o nome abreviado */
	private NomeAbnt abreviatura;
	
	private boolean isProgramaAtivo;
	
	/** Representa uma lista de nomes abreviados */
	private List<NomeAbnt> abreviaturas;
    
    @PostConstruct
    private void init() throws Exception {
        limparDados();
		correioEletronico = new CorreioEletronico();
		tituloPessoaFisica = new TituloPessoaFisica();
		exibirBuscaPorEmail = false;
		renderCadastroSemIdentificador = false;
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
		componenteCadastroPessoas.setRenderizaRacaCor(false);
		componenteCadastroPessoas.setRenderizaPNE(false);
        checkNomePosDoc = false;
        nomePosDoc = null;
        programaEmRede = false;

        cadastro = false;
        disableTitulacao = false;
        vinculo = new PosDocVinculo();
        obj = new PosDoc();
        obj.setVinculos(new ArrayList<PosDocVinculo>());
        vinculosRemovidos = new ArrayList<PosDocVinculo>();
        dataVinculo = null;
        
        vincular = false;

        iniciaListagem();
        
        Long idPosDocVinculo = getParameterLong("idPosDocVinculo");
        if (idPosDocVinculo > 0) 
        	preVinculo(idPosDocVinculo);
        
        if (isExisteParametro("idPosDoc"))
        	preAlterar();
        else
        	cadastro = true;

    }

    private String iniciaListagem() throws Exception {
        ano = getAnoAtual();
        consultar();

        return LISTAGEM;
    }

    private void consultar() throws Exception {
        validaConsulta();
        isProgramaAtivo();
        nomePosDocConsulta = null;
        
		if (checkNomePosDoc)
			nomePosDocConsulta = nomePosDoc;
                
        componentePaginacao.setPaginacao(new PaginacaoListagem(1));

        carregarDadosListagem();

        if (ValidatorUtil.isEmpty(mapPosDoc))
            addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
    }

    @Override
    public void carregarDadosListagem() throws Exception {
    	mapPosDoc = new LinkedHashMap<Long, List<PosDoc>>();
    	
		programaEmRede = getDao(ProgramaInstituicaoEnsinoDao.class).findProjetadoByPrograma(getProgramaAtual().getId(),null, null).size() > 1;
    	
    	Boolean permiteCoordenadorLocalVisualizarDadosOutrasIes = ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.PERMITE_COORD_LOCAL_VISUALIZAR_DADOS_OUTRAS_IES);
    	if( getProgramaIesAtual()!=null && getProgramaIesAtual().getPrincipal() !=null && ! getProgramaIesAtual().getPrincipal() && ! permiteCoordenadorLocalVisualizarDadosOutrasIes ) {
    		iesConsulta = getProgramaIesAtual().getInstituicaoEnsino().getId();
    	}
    	
        listaPosDoc = posDocDao.findGeral(anoConsulta, null, null, iesConsulta, getProgramaAtual().getId(), nomePosDocConsulta, null, componentePaginacao.getPaginacao()); 
        
        for(PosDoc p : listaPosDoc){
            if(!mapPosDoc.containsKey(p.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getId()))
                mapPosDoc.put(p.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getId(), new ArrayList<PosDoc>());

            mapPosDoc.get(p.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getId()).add(p);
        }
    }

    private void validaConsulta() {
        erros = new ListaMensagens();

        resetarFiltrosConsulta();

        if (ValidatorUtil.validateRequired(ano, "Ano", erros))
            anoConsulta = ano;
        
        if(checkNomePosDoc) {
        	ValidatorUtil.validateRequiredFiltroBusca(nomePosDoc, "Pós-Doc", erros);
        }	

        if (!erros.isEmpty())
            addMensagens(erros);

    }

    public String preCadastrar() throws DAOException {
    	exibeCheckBuscas = true;
    	alterarPessoa = false;
        iniciarConversacao();
        componenteCadastroPessoas.init();

        cadastro = true;

        resetaForm();

        return redirect(FORM);
    }

    private void resetaForm() throws DAOException {
        obj = new PosDoc();

        arvore.reset();
        renderCadastroSemIdentificador = false;
        correioEletronico = new CorreioEletronico();
        checkIesOrigem = false;
        titulacaoCapes = null;
        tituloPessoaFisica = new TituloPessoaFisica();
        tituloPessoaFisica.inicializarObjs();
        anoTitulacao = 0;
        paisTitulacao = new Pais();
        obj.setVinculos(new ArrayList<PosDocVinculo>());
        vinculo = new PosDocVinculo();
        vinculosRemovidos = new ArrayList<PosDocVinculo>();
        componenteCadastroPessoas.setOrcid(null);
        
    }

    private void resetarFiltrosConsulta() {
        anoConsulta = CalendarUtil.getAnoAtual();
        nomePosDocConsulta = null;
        iesConsulta = 0;
        programaEmRede = false;
    }

    public String cadastrar() throws Exception {
        if (!validaCadastro())
            return null;

        PessoaFisica pessoa = componenteCadastroPessoas.getPessoaFisica();
        pessoa.setIdentificadorRegistrado(componenteCadastroPessoas.getIdentificadorRegistrado());
        pessoa.setNecessidadeEspecial(componenteCadastroPessoas.getPortadorNecessidadesEspeciais().getOpcao());
        pessoa.setCorreioEletronico(componenteCadastroPessoas.getCorreioEletronico());
        pessoa.setNomesAbreviados(componenteCadastroPessoas.getAbreviaturas());
        pessoa.setNomesAbreviadosRemovidos(componenteCadastroPessoas.getAbreviaturasRemovidas());
        if (ValidatorUtil.isEmpty(pessoa.getPaisExpedidor()))
            pessoa.setPaisExpedidor(componenteCadastroPessoas.getIdentificadorRegistrado().getPaisExpedidor());

        
        if (titulacaoCapes) {
        	pessoa.setTituloPessoaFisica(tituloPessoaFisica);
        }else {
        	pessoa.setTituloPessoaFisica(null);
        }
        if (!checkIesOrigem)
            obj.setInstituicaoEnsinoOrigem(null);

        obj.getRelacionamentoPessoa().getSubPapel().setPessoa(pessoa);
        obj.setPrograma(getProgramaAtual());
        obj.setProgramaInstituicaoEnsino(getProgramaIesAtual());
        
        definirORCid();

        processadorPosDoc.cadastrar(obj);

        if (cadastro)
            addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Pós-Doc");
        else
            addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Pós-Doc");

        finalizarConversacao();

        consultar();

        return LISTAGEM;
    }

	private void definirORCid() {
		if (componenteCadastroPessoas.getOrcid().getId() == 0 && ValidatorUtil.isNotEmpty(componenteCadastroPessoas.getOrcid().getNumeroIdentificadorRegistrado())) {
			boolean possuiORCid = false;
			for (IdentificadorRegistrado ir : obj.getPessoa().getIdentificadoresRegistrados()) {
				if (ir.getTipoIdentificadorRegistrado() != null && TipoIdentificadorRegistrado.ORCID == ir.getTipoIdentificadorRegistrado().getId()) {
					possuiORCid = true;
					ir.setNumeroIdentificadorRegistrado(componenteCadastroPessoas.getOrcid().getNumeroIdentificadorRegistrado());
				}
			}
			if (!possuiORCid) {
				componenteCadastroPessoas.getOrcid().setPessoa(obj.getPessoaFisica());
				componenteCadastroPessoas.getOrcid().setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));
				componenteCadastroPessoas.getOrcid().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.ORCID));
				obj.getPessoaFisica().getIdentificadoresRegistrados().add(componenteCadastroPessoas.getOrcid());
			}
		}
	}

    private boolean validaCadastro() throws ParseException {
        erros = new ListaMensagens();

        ValidatorUtil.validateRequired(componenteCadastroPessoas.getAbreviaturas(), "Abreviatura", erros);
        if (!componenteCadastroPessoas.getAbreviaturas().isEmpty()) {
            boolean existePrincipal = false;

            for (NomeAbnt n: componenteCadastroPessoas.getAbreviaturas()) {
                if(n.isNomeAbntPrincipal()){
                    existePrincipal = true;
                    break;
                }
            }
            if (!existePrincipal)
                erros.addErro("É necessário indicar uma abreviatura como principal.");
        }
        
        if (ValidatorUtil.isEmpty(obj.getVinculos()))
        	erros.addErro("É necessário informar pelo menos um vínculo para o Pós-Doc");

        if (getPessoaFisica() != null && CalendarUtil.getIdade(getPessoaFisica().getDtNascimento()) < 18)
            erros.addErro("A data de nascimento deve ser no mínimo dezoito anos anterior à data atual.");

        if (checkIesOrigem)
            ValidatorUtil.validateRequired(obj.getInstituicaoEnsinoOrigem(), "Instituição de Origem", erros);

        if (ValidatorUtil.validateRequired(titulacaoCapes, "A última titulação ocorreu em um programa recomendado pela CAPES?", erros) && titulacaoCapes) {
            ValidatorUtil.validateRequired(tituloPessoaFisica.getGrauAcademico(), "Nível", erros);
            ValidatorUtil.validateRequired(anoTitulacao, "Ano da Titulação", erros);
            ValidatorUtil.validateRequired(tituloPessoaFisica.getInstituicaoEnsino(), "Ano da Titulação", erros);
            if (ValidatorUtil.validateRequired(arvore.getAreaSelecionada(), "Área de Conhecimento", erros))
                tituloPessoaFisica.setAreaConhecimento(arvore.getAreaSelecionada());

            if(anoTitulacao > CalendarUtil.getAnoAtual() && (!isEmpty(tituloPessoaFisica.getGrauAcademico()) && !tituloPessoaFisica.getGrauAcademico().isGraduacao()))
                erros.addErro("Ano da Titulação: O ano inserido deve ser menor ou igual ao ano atual.");
            if((anoTitulacao+"").length() != 4)
                erros.addErro("Ano da Titulação: Ano informado é invalido.");
            if(getPessoaFisica()!= null && getPessoaFisica().getDtNascimento()!= null && anoTitulacao <= CalendarUtil.getAno(getPessoaFisica().getDtNascimento()))
                erros.addErro("Ano da Titulação: A titulação deve ser posterior à data de nascimento.");

            DateFormat f = new SimpleDateFormat("dd/MM/yyyy");
            Date dataFimTitulo = f.parse("31/12/" + anoTitulacao);
            tituloPessoaFisica.setDataFimTitulo(dataFimTitulo);
        }
        
        String msg = isAlterar() ? "alterar" : "cadastrar";
        for(PosDocVinculo vinculo : obj.getVinculos())
        	if(vinculo.getDataInicio().before(getProgramaIesAtual().getPeriodoAtual().getDataInclusao()))
        		erros.addErro("Para que seja possível " + msg + " o pós-doc é necessário que sua data de vínculo com o programa seja maior ou igual à "
        				+ "data da associação da instituição de ensino com o programa " + CalendarUtil.format(getProgramaIesAtual().getPeriodoAtual().getDataInclusao(), "dd/MM/yyyy") + ".");
        

        addMensagens(erros);
        return erros.isEmpty();
    }

    public String remover() throws Exception {
    	long idPosDoc = getParameterLong("idPosDocRemover");
        getGenericDao().checkExitencia(PosDoc.class, idPosDoc);
        obj = getGenericDao().findByPrimaryKey(PosDoc.class, idPosDoc);
        obj.setVinculos(posDocVinculoDao.findVinculos(idPosDoc));
        obj.setVinculoAtual(posDocVinculoDao.findVinculoAtual(idPosDoc));
        
        processadorPosDoc.remover(obj);

        addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Pós-Doc");

        consultar();

        return LISTAGEM;
    }

    @Override
    public String preAlterar() throws Exception {
        long idPosDoc;
        alterarPessoa = true;
        exibeCheckBuscas = false;
        
        if (isAlteracaoColeta()) {
            init();
            componenteCadastroPessoas.setRenderizaRacaCor(false);
            setAlteracaoColeta(false);
            return FORM + "?idPosDoc="+getIdObj() + "&";
        } else
            idPosDoc = getParameterLong("idPosDoc");

        getGenericDao().checkExitencia(PosDoc.class, idPosDoc);

        iniciarConversacao();
        resetaForm();

        obj = getGenericDao().findByPrimaryKey(PosDoc.class, idPosDoc);
        obj.setVinculos(posDocVinculoDao.findVinculos(idPosDoc));
        atualizarIndexVinculos();

        PessoaHelper.preencherColecoesPessoa(obj.getPessoa());
        
        PessoaFisica pessoaF = (PessoaFisica) servicoPessoa.recuperarPessoaServico(obj.getPessoa().getId());

        obj.getPessoa().setIdentificadorRegistrado(obj.getPessoa().getCPFouPassaporte());
        obj.getPessoa().setIdentificadoresRegistrados(identificadorRegistradoDao.findAllIdentificadores(obj.getPessoa().getId()));
        obj.getPessoaFisica().setTituloPessoaFisica(tituloPessoaFisicaDao.findTituloMaisRecenteSucupiraByPessoa(obj.getPessoa().getId()));
        obj.getPessoaFisica().setCorreioEletronico(correioEletronicoDao.findCorreioEletronicoByPessoa(obj.getPessoa().getId()));

        componenteCadastroPessoas.setPortadorNecessidadesEspeciais(EPortadorNecessidadesEspeciais.valueOf(pessoaF.getNecessidadeEspecial()));
        componenteCadastroPessoas.setPessoaFisica(obj.getPessoaFisica());
        componenteCadastroPessoas.setIdentificadorRegistrado(obj.getPessoa().getCPFouPassaporte());
        componenteCadastroPessoas.setCorreioEletronico(obj.getPessoa().getCorreioEletronico());
        componenteCadastroPessoas.setDisabledSexo(true);
        componenteCadastroPessoas.setAlterarPessoa(true);
        componenteCadastroPessoas.setDisabledDataNascimento(true);
        
        if(ValidatorUtil.isEmpty(componenteCadastroPessoas.getPortadorNecessidadesEspeciais().getOpcao()))
        	componenteCadastroPessoas.setRenderizaPNE(true);

        componenteCadastroPessoas.setAbreviaturas(obj.getPessoaFisica().getNomesAbreviados());
        for(NomeAbnt n: componenteCadastroPessoas.getAbreviaturas())
            n.setNomeAbntPrincipal(n.getInPrincipal().equals('S'));

        if (ValidatorUtil.isNotEmpty(obj.getInstituicaoEnsinoOrigem()))
            checkIesOrigem = true;
        else
            obj.setInstituicaoEnsinoOrigem(new InstituicaoEnsino());

        if (ValidatorUtil.isNotEmpty(obj.getPessoaFisica().getTituloPessoaFisica())) {
        	disableTitulacao = true;
            titulacaoCapes = true;
            tituloPessoaFisica = CloneUtil.clone(obj.getPessoaFisica().getTituloPessoaFisica());
            anoTitulacao = CalendarUtil.getAno(obj.getPessoaFisica().getTituloPessoaFisica().getDataFimTitulo());
        } else {
        	titulacaoCapes = false;
            tituloPessoaFisica = new TituloPessoaFisica();
            tituloPessoaFisica.setGrauAcademico(new GrauAcademico());
            tituloPessoaFisica.setInstituicaoEnsino(new InstituicaoEnsino());
            tituloPessoaFisica.getInstituicaoEnsino().setPais(new Pais());
            tituloPessoaFisica.setPessoaFisica(obj.getPessoaFisica());
            paisTitulacao = new Pais();
        }
        
        IdentificadorRegistrado orcid = getDao(IdentificadorRegistradoDao.class).findByPessoaTipoIdentificador(obj.getPessoa().getId(), TipoIdentificadorRegistrado.ORCID);
		if (ValidatorUtil.isNotEmpty(orcid)) {
			componenteCadastroPessoas.setOrcid(orcid);
		}

        arvore.reset();
        if (ValidatorUtil.isEmpty(tituloPessoaFisica.getAreaConhecimento()))
            arvore.setAreaSelecionada(new AreaConhecimento());
        else
            arvore.setAreaSelecionada(tituloPessoaFisica.getAreaConhecimento());

        return redirect(FORM);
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
                    msgErro = "Não foi possível encontrar o ORCID na base da CAPES. Por favor, entre em contato com o Pós-Doc para a realizar o procedimento de autorização de uso do ORCID";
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

        tituloPessoaFisica = tituloPessoaFisicaDao.findTituloMaisRecenteSucupiraByPessoa(p.getId());

        if (ValidatorUtil.isEmpty(tituloPessoaFisica)) {
            tituloPessoaFisica = new TituloPessoaFisica();
            tituloPessoaFisica.inicializarObjs();
            tituloPessoaFisica.getInstituicaoEnsino().setPais(new Pais(Pais.PAIS_BRASIL));
        } else {
            titulacaoCapes = true;
            anoTitulacao = CalendarUtil.getAno(tituloPessoaFisica.getDataFimTitulo());
            if(tituloPessoaFisica.getAreaConhecimento() != null)
                arvore.setAreaSelecionada(tituloPessoaFisica.getAreaConhecimento());
        }

        PessoaHelper.preencherColecoesPessoa(p);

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
	
    }

    public void atualizarIesTitulo(AjaxBehaviorEvent e) {
        tituloPessoaFisica.setInstituicaoEnsino(getGenericDao().findByPrimaryKey(InstituicaoEnsino.class, tituloPessoaFisica.getInstituicaoEnsino().getId()));

        if(ValidatorUtil.isEmpty(tituloPessoaFisica.getInstituicaoEnsino())) {
            tituloPessoaFisica.setInstituicaoEnsino(new InstituicaoEnsino());
            Pais pais = new Pais();
            pais.setId(Pais.PAIS_BRASIL);
            tituloPessoaFisica.getInstituicaoEnsino().setPais(pais);
        }
    }

    public void limparIesTitulo(AjaxBehaviorEvent e){
        Pais paisIes = tituloPessoaFisica.getInstituicaoEnsino().getPais();

        tituloPessoaFisica.setInstituicaoEnsino(new InstituicaoEnsino());
        if(paisIes == null)
            tituloPessoaFisica.getInstituicaoEnsino().setPais(new Pais());
        else
            tituloPessoaFisica.getInstituicaoEnsino().setPais(paisIes);
    }

    public boolean isVinculado(PosDoc posDoc) {
        if (ValidatorUtil.isEmpty(posDoc.getVinculoAtual().getDataFim()))
            return true;
        return false;
    }

    public Collection<SelectItem> getAllComboPais() {
        List<Pais> lista = getGenericDao().findAll(Pais.class, "nmPais", "asc");
        Collections.sort(lista);
        return toSelectItens(lista, "id", "nmPais");
    }
    
    public String vincular() throws NegocioException, DAOException {
    	
    	if(!validateVincular())
			return null;
    	
    	obj.getVinculoAtual().setDataInicio(dataVinculo);
    	processadorPosDoc.vincular(obj);

        addMensagemInformacao("O Pós-Doc foi vinculado com sucesso.");
        return LISTAGEM;
    }
    
    public String desvincular() throws NegocioException, DAOException{
    	if (!validateDesvincular())
            return null;

    	obj.getVinculoAtual().setDataFim(dataVinculo);
        processadorPosDoc.desvincular(obj);
        
        if (docenteTurmaDao.findQtdParticipacaoByCategoriaPrograma(0, 0, 0, obj.getId(), 0, CalendarUtil.getAno(obj.getVinculoAtual().getDataFim()), true) > 0)
        	addMensagemAviso("ATENÇÃO! O Pós-Doc possui referência(s) em turma(s) no ano da data informada.");

        addMensagemInformacao("O Pós-Doc foi desvinculado com sucesso.");
        return LISTAGEM;
    }
    

    public boolean isMostrarReferencia() {
    	
    	if(dataVinculo == null)
    		return false;
    	
    	Date dataAtual= new Date();
    	
    	if(dataVinculo.after(dataAtual))
    		return false;
    	
    	if(validaDataParticipacoesProjetoPesquisaOrientacao())
			return true;

    	return false;
    }

	public String getAlertaReferencia(){
    	
    	if(ValidatorUtil.isNotEmpty(obj)) {
    		
    		boolean orientacoes = orientacaoDao.findQntOrientacaoByCategoriaPrograma(0, 0, obj.getId(), obj.getPrograma().getId(), obj.getVinculoAtual().getDataFim()) > 0;
    		boolean projetos = membroProjetoDao.findQtdParticipacaoByCategoriaPrograma(0, 0, 0, obj.getId(), 0, obj.getVinculoAtual().getDataFim()) > 0;
    		
    		if(orientacoes && projetos)
    			return "ATENÇÃO! Ao concluir essa operação, o(s) vinculo(s) do pós-doc em projetos(s) de pesquisa e (co)orientação(ões) será(ão) finalizado(s). Deseja realmente continuar?";
    		
			if(projetos)
				return "ATENÇÃO! Ao concluir essa operação, o(s) vinculo(s) do pós-doc em projetos(s) de pesquisa será(ão) finalizado(s). Deseja realmente continuar?";
			
			if (orientacoes)
				return "ATENÇÃO! Ao concluir essa operação, o(s) vinculo(s) do pós-doc em (co)orientação(ões) será(ão) finalizado(s). Deseja realmente continuar?";
	    }
		return null;
	}
	
	public boolean isMostrarReferenciaAlteracao() throws DAOException, NegocioException {
		
		for(PosDocVinculo vinculo : obj.getVinculos()) {
			if(vinculo.getDataFim() == null && vinculo.getId() > 0)
				return false;
		}
		
		if (ValidatorUtil.isNotEmpty(obj)) {

			List<Orientacao> orientacoes = orientacaoDao.findByRelacionamentoPrograma(obj.getRelacionamentoPessoa().getId(), 0, obj.getPrograma().getId());
			List<MembroProjeto> projetos = membroProjetoDao.findByCategoriaPrograma(0, 0, 0, obj.getId(), 0);
			
			return validatePeriodoConcomitanteProjeto(projetos) || validatePeriodoConcomitanteOrientacao(orientacoes);

		}
		return false;
	}
    public void atualizaComponenteCadastroPessoas() {
        componenteCadastroPessoas.init();
        componenteCadastroPessoas.setRenderizalabelIdentificador(true);
        componenteCadastroPessoas.setRenderizalabelNumero(true);
        componenteCadastroPessoas.getTiposIdentificador().clear();

        TipoIdentificadorRegistrado tipoIdentificador = getGenericDao().findByPrimaryKey(TipoIdentificadorRegistrado.class, TipoIdentificadorRegistrado.CPF);
        componenteCadastroPessoas.getTiposIdentificador().add(tipoIdentificador);

		if (cadastroSemIdentificador) {
			componenteCadastroPessoas.getIdentificadorRegistrado().setPaisExpedidor(new Pais());

			tipoIdentificador = getGenericDao().findByPrimaryKey(TipoIdentificadorRegistrado.class, TipoIdentificadorRegistrado.ORCID);

			if (tipoIdentificador != null) {
				componenteCadastroPessoas.getIdentificadorRegistrado().setTipoIdentificadorRegistrado(tipoIdentificador);
			}

			componenteCadastroPessoas.getTiposIdentificador().clear();
			componenteCadastroPessoas.getTiposIdentificador().add(tipoIdentificador);

			componenteCadastroPessoas.setRenderizalabelIdentificador(true);
			componenteCadastroPessoas.setRenderizalabelNumero(true);
			componenteCadastroPessoas.setRenderizaDivIdentificadorRegistrado(true);
			componenteCadastroPessoas.setRenderizaPaisDocumento(false);
			componenteCadastroPessoas.setRenderizaPNE(true);
		} else {
			componenteCadastroPessoas.setRenderizaPaisDocumento(true);
			componenteCadastroPessoas.setRenderizaBuscaPorEmail(false);
		}
        if (exibirBuscaPorEmail) {
            componenteCadastroPessoas.setRenderizaBuscaPorEmail(true);
            componenteCadastroPessoas.setRenderizaEmail(false);
        } else {
            componenteCadastroPessoas.setRenderizaBuscaPorEmail(false);
            componenteCadastroPessoas.setRenderizaEmail(true);
        }
    }
    public void atualizarValoresPessoaPorEmail(AjaxBehaviorEvent e) throws DAOException {
    	componenteCadastroPessoas.setMostraMsgTemCpfOrcid(false);
        if (ValidatorUtil.isEmpty(componenteCadastroPessoas.getCorreioEletronico().getDsCorreioEletronico()))
            return;

        List<CorreioEletronico> emails = getDao(CorreioEletronicoDao.class).findEmailByDescricao(componenteCadastroPessoas.getCorreioEletronico().getDsCorreioEletronico().trim());

        if (ValidatorUtil.isNotEmpty(emails)) {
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
                atualizarValoresPessoa(null);
          	
          } else {
        	  componenteCadastroPessoas.resetPessoa();
              addMensagemErro("Não foi possível encontrar o email na base de dados da Capes.");     
        }
    }
    public String getAlertaReferenciaAlteracao() throws DAOException, NegocioException{
    	
    	if(ValidatorUtil.isNotEmpty(obj)) {
    	    
    		List<Orientacao> orientacoes = orientacaoDao.findByRelacionamentoPrograma(obj.getRelacionamentoPessoa().getId(), 0, obj.getPrograma().getId());
    		List<MembroProjeto> projetos = membroProjetoDao.findByCategoriaPrograma(0, 0, 0, obj.getId(), 0);
    		
        	boolean temOrientacoes = validatePeriodoConcomitanteOrientacao(orientacoes);
    		boolean temProjetos = validatePeriodoConcomitanteProjeto(projetos);
    		
    		if (temOrientacoes && temProjetos)
    			return "ATENÇÃO! Ao concluir essa operação, o(s) vinculo(s) do pós-doc em projetos(s) de pesquisa e (co)orientação(ões) será(ão) finalizado(s). Deseja realmente continuar?";
    		
        	if (temProjetos)
				return "ATENÇÃO! Ao concluir essa operação, o(s) vinculo(s) do pós-doc em projetos(s) de pesquisa será(ão) finalizado(s). Deseja realmente continuar?";
			
			if (temOrientacoes)
				return "ATENÇÃO! Ao concluir essa operação, o(s) vinculo(s) do pós-doc em (co)orientação(ões) será(ão) finalizado(s). Deseja realmente continuar?";
    		
	    }
		return null;
	}
    
	 private boolean validaDataParticipacoesProjetoPesquisaOrientacao() {
	    	ListaMensagens lista = new ListaMensagens();
			
			List<MembroProjeto> membros= getDao(MembroProjetoDao.class).findByProgramaPosDoc(obj.getId(), obj.getPrograma().getId());
			List<Orientacao> orientacoes = getDao(OrientacaoDao.class).findOrientacaoByCategoriaPrograma(0, 0, obj.getId(), obj.getPrograma().getId(), dataVinculo);
			
			if(ValidatorUtil.isNotEmpty(membros)){
				for(MembroProjeto mp : membros) {
					if(ValidatorUtil.validaOrdemTemporalDatas(mp.getDataInicio(), dataVinculo, false, "Data Fim", lista))
						return true;
				}
			}
			
			if(ValidatorUtil.isNotEmpty(orientacoes)){
				for(Orientacao orientacao : orientacoes) {
					if(ValidatorUtil.validaOrdemTemporalDatas(orientacao.getInicio(), dataVinculo, false, "Data Fim", lista))
						return true;
				}
			}
			
			return !lista.isEmpty();
		}

	public boolean validatePeriodoConcomitanteProjeto(List<MembroProjeto> projetos) throws NegocioException {
		
		for (MembroProjeto m : projetos) {
			for (PosDocVinculo vinculo : obj.getVinculos()) {
				if (!vinculo.getDataInicio().after(m.getDataInicio()) && m.getDataFim() == null)
					return true;
			}
		}
		return false;
	}
	
	public boolean validatePeriodoConcomitanteOrientacao(List<Orientacao> orientacoes) throws NegocioException {
		
		for (Orientacao orientacao : orientacoes) {
			for (PosDocVinculo vinculo : obj.getVinculos()) {
				if (!vinculo.getDataInicio().after(orientacao.getInicio()) && orientacao.getFim() == null)
					return true;
			}
		}
		return false;
	}
    

    public boolean validateVincular() {
        erros = new ListaMensagens();
        
        ValidatorUtil.validateRequired(dataVinculo, "Data de Início", erros);
    	
    	if (dataVinculo != null){

    		if (dataVinculo.after(new Date()))
    			erros.addErro("Data de Início: Informe uma data menor ou igual à data atual.");	
    	
	    	for (PosDocVinculo vinc : obj.getVinculos()){

	    			if (vinc.getDataFim() == null){
	    				if (obj.getVinculoAtual().getDataInicio().after(vinc.getDataInicio()) || obj.getVinculoAtual().getDataFim() == null || obj.getVinculoAtual().getDataFim().after(vinc.getDataInicio())){
	    					erros.addErro("O Pós-Doc já possui um vínculo ativo neste programa. Não é possível adicionar um vínculo com data após este vínculo ativo.");
	    					break;
	    				}
	    			} else if (!dataVinculo.after(vinc.getDataFim()))
	    				erros.addErro("Não é possível vincular o Pós-Doc com uma data inferior a data de outro vínculo dele");

	    	}
    	}

        addMensagens(erros);
        return erros.isEmpty();
    }
    
    public boolean validateDesvincular() {
        erros = new ListaMensagens();
        
        ValidatorUtil.validaOrdemTemporalDatas(obj.getVinculoAtual().getDataInicio(), dataVinculo, true, "Fim do Vínculo", erros);
        
        if(ValidatorUtil.validateRequiredData(dataVinculo, "Fim de Vínculo", erros)){
            ValidatorUtil.validaDataMaiorDataAtual(dataVinculo, "Fim de Vínculo", erros);
        }

        addMensagens(erros);
        return erros.isEmpty();
    }
    
    public String preVinculo(Long idPosDoc){
    	posDocValidador.isAutorizadoOperacao();

        getGenericDao().checkExitencia(PosDoc.class, idPosDoc);
        obj = getGenericDao().findByPrimaryKey(PosDoc.class, idPosDoc);
        obj.setParticipacoesPessoaPrograma(new ParticipacoesPessoaPrograma(obj.getPessoa().getId(), obj.getPrograma().getId(), obj.getRelacionamentoPessoa()));
        obj.setMapaMestradoDoutoradoPeriodos(discenteDao.findByPessoaPrograma(obj.getPessoa().getId(), obj.getPrograma().getId()));
        obj.getParticipacoesPessoaPrograma().setDocente(docenteDao.findApenasUm(obj.getParticipacoesPessoaPrograma().getIdPessoa(), obj.getParticipacoesPessoaPrograma().getIdPrograma()));
        if (ValidatorUtil.isNotEmpty(obj.getParticipacoesPessoaPrograma().getDocente()))
            docenteRelacionamentoCategoriaDao.fillCategorias(new ArrayList<Docente>(){{add(obj.getParticipacoesPessoaPrograma().getDocente());}}, 0, true);
        obj.getParticipacoesPessoaPrograma().setPartExterno(participanteExternoDao.findByPessoaProgramasAno(obj.getParticipacoesPessoaPrograma().getIdPessoa(), obj.getParticipacoesPessoaPrograma().getIdPrograma(), 0));
        
        obj.setVinculos(posDocVinculoDao.findVinculos(idPosDoc));
        obj.setVinculoAtual(posDocVinculoDao.findVinculoAtual(idPosDoc));
        
        if (ValidatorUtil.isNotEmpty(obj.getVinculoAtual().getDataFim())) {
        	obj.setVinculoAtual(new PosDocVinculo());
        	vincular = true;
        } else
        	vincular = false;
        	
        return redirect(FORM_VINCULO);
    }
    
    public boolean isVincular() {
    	return vincular;
    }
    
    public String getDescricaoAcao() {
    	return isVincular() ? "Vincular" : "Desvincular";
    }
    
    private boolean validateAdicionarVinculo(AjaxBehaviorEvent e){
    	
    	ListaMensagens lista = new ListaMensagens();
    	
    	ValidatorUtil.validateRequired(vinculo.getDataInicio(), "Data de Início", lista);
    	
    	if (vinculo.getDataInicio() != null){

    		if(vinculo.getDataFim() != null){
    			ValidatorUtil.validaOrdemTemporalDatas(vinculo.getDataInicio(), vinculo.getDataFim(), false, "Período do Vínculo", lista);
    			
    			if (vinculo.getDataFim().after(new Date()))
    				lista.addErro("Data de Fim: Informe uma data menor ou igual à data atual.");	
    		}
    		
    		if (vinculo.getDataInicio().after(new Date()))
    			lista.addErro("Data de Início: Informe uma data menor ou igual à data atual.");	
    	
	    	for (PosDocVinculo vinc : obj.getVinculos()){
	    		if (vinc.getIndex() != vinculo.getIndex()){
		    		if (vinc.getDataFim() != null && vinculo.getDataFim() != null){
			    		if (CalendarUtil.isConcomitante(vinc.getDataInicio(), vinc.getDataFim(), vinculo.getDataInicio(), vinculo.getDataFim())){
		    				lista.addErro("Não pode haver concomitante para um vínculo já informado");
		    				break;
			    		}
		    		} else {
		    			if (vinc.getDataFim() == null){
		    				if (vinculo.getDataInicio().after(vinc.getDataInicio()) || vinculo.getDataFim() == null || vinculo.getDataFim().after(vinc.getDataInicio())){
		    					lista.addErro("O Pós-Doc já possui um vínculo ativo neste programa. Não é possível adicionar um vínculo com data após este vínculo ativo.");
		    					break;
		    				}
		    			} else {
		    				if (vinculo.getDataInicio().before(vinc.getDataFim())){
		    					lista.addErro("Não é possível adicionar o vínculo sem data de fim pois existe outro vínculo após a data de início informada.");
		    					break;
		    				}
		    			}
		    		}
	    		}
	    	}
    	}
    	
    	if(!lista.isEmpty())
			addMensagensAjax(lista, e.getComponent().getClientId());
    	
    	return lista.isEmpty();
    }
    
    /**
     * Adiciona um período em que a pessoa foi vinculada ao programa como pós-doc
     * @param e
     */
    public void adicionarVinculo(AjaxBehaviorEvent e){
    	
    	if(!validateAdicionarVinculo(e))
			return;
    	
    	if(vinculo.getIndex() == -1)
    		obj.getVinculos().add(0, vinculo);
		else{
			obj.getVinculos().remove(vinculo.getIndex());
			obj.getVinculos().add(vinculo.getIndex(), vinculo);
		}
    	
    	vinculo = new PosDocVinculo();
    	atualizarIndexVinculos();
    }
    
    /**
	 * Remove um período em que a pessoa foi vinculada ao programa como pós-doc
	 */
	public void removerVinculo(int index){
		
		PosDocVinculo vinc = obj.getVinculos().remove(index);
		
		if(vinc.getId() > 0 && !vinculosRemovidos.contains(vinc))
			vinculosRemovidos.add(vinc);
		
		atualizarIndexVinculos();
		vinculo = new PosDocVinculo();
	}
	
	/**
	 * Responsável por carregar os dados do vínculo para alteração
	 * 
	 * @param index
	 */
	public void preAlterarVinculo(int index){		
		if( obj.getVinculos().get(index) == null) {
			vinculo = new PosDocVinculo();
		} else {
			vinculo = CloneUtil.clone(obj.getVinculos().get(index));
		}		
	}
    
    /**
	 * Atualiza o index da coleção dos vínculos
	 */
	public void atualizarIndexVinculos(){
		if(obj.getVinculos() != null){
			
			int index = 0;
			for(PosDocVinculo vinc : obj.getVinculos())
				vinc.setIndex(index++);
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

				if (exibirBuscaPorEmail) {
					cadastroSemIdentificador = false;
					exibirBuscaPorEmail = true;
				}

				componenteCadastroPessoas.setRenderizalabelIdentificador(false);
				componenteCadastroPessoas.setRenderizalabelNumero(false);
				componenteCadastroPessoas.setRenderizaBuscaPorEmail(true);
				componenteCadastroPessoas.setRenderizalabelIdentificador(true);
				componenteCadastroPessoas.setRenderizalabelNumero(true);
				componenteCadastroPessoas.getTiposIdentificador().clear();
				componenteCadastroPessoas.setDisabledPaisExpedidor(true);
				componenteCadastroPessoas.setRenderizaRacaCor(false);
				componenteCadastroPessoas.setRenderizaPNE(false);
				TipoIdentificadorRegistrado tipoIdentificador = getGenericDao()
						.findByPrimaryKey(TipoIdentificadorRegistrado.class, TipoIdentificadorRegistrado.CPF);
				componenteCadastroPessoas.getTiposIdentificador().add(tipoIdentificador);

				componenteCadastroPessoas.setRenderizaEmail(true);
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
				if (cadastroSemIdentificador) {
					exibirBuscaPorEmail = false;
					cadastroSemIdentificador = true;
				}

				componenteCadastroPessoas.setRenderizalabelIdentificador(true);
				componenteCadastroPessoas.setRenderizalabelNumero(true);
				componenteCadastroPessoas.getTiposIdentificador().clear();
				componenteCadastroPessoas.setDisabledPaisExpedidor(true);
				componenteCadastroPessoas.setRenderizaRacaCor(false);
				componenteCadastroPessoas.setRenderizaPNE(false);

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
				} else {
					componenteCadastroPessoas.setRenderizaPaisDocumento(true);
					componenteCadastroPessoas.setRenderizaBuscaPorEmail(false);
				}

				componenteCadastroPessoas.setRenderizaBuscaPorEmail(false);
				componenteCadastroPessoas.setRenderizaEmail(true);
			}

		}
	 
	 /**
		 * Método responsável pela limpeza dos dados
		 */
		public void limparDados(){
			disableDados = true;
		
			componenteCadastroPessoas.setPessoaFisica(new PessoaFisica());
			componenteCadastroPessoas.getPessoaFisica().setPais(new Pais(Pais.PAIS_BRASIL));
			componenteCadastroPessoas.getPessoaFisica().setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));
			componenteCadastroPessoas.setCorreioEletronico(new CorreioEletronico());
			componenteCadastroPessoas.setIdentificadorRegistrado(new IdentificadorRegistrado());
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

			abreviatura = new NomeAbnt();
			abreviaturas = new ArrayList<NomeAbnt>();
	        componenteCadastroPessoas.setAbreviaturas(abreviaturas);
	        componenteCadastroPessoas.setMostraMsgTemCpfOrcid(false);
	        
				
		}
	       
    public void removerVinculo(){
    	
    }

    public boolean isCadastro() {
        return cadastro;
    }

    public void setCadastro(boolean cadastro) {
        this.cadastro = cadastro;
    }

    public ComponenteCadastroPessoaMBean getComponenteCadastroPessoas() {
        return componenteCadastroPessoas;
    }

    public void setComponenteCadastroPessoas(ComponenteCadastroPessoaMBean componenteCadastroPessoas) {
        this.componenteCadastroPessoas = componenteCadastroPessoas;
    }

    public ControladorPaginacaoListagem getComponentePaginacao() {
        return componentePaginacao;
    }

    public void setComponentePaginacao(ControladorPaginacaoListagem componentePaginacao) {
        this.componentePaginacao = componentePaginacao;
    }

    public boolean isCheckNomePosDoc() {
        return checkNomePosDoc;
    }

    public void setCheckNomePosDoc(boolean checkNomePosDoc) {
        this.checkNomePosDoc = checkNomePosDoc;
    }

    public Integer getAno() {
        return ano;
    }

    public void setAno(Integer ano) {
        this.ano = ano;
    }

    public String getNomePosDoc() {
        return nomePosDoc;
    }

    public void setNomePosDoc(String nomePosDoc) {
        this.nomePosDoc = nomePosDoc;
    }

    public Integer getAnoConsulta() {
        return anoConsulta;
    }

    public void setAnoConsulta(Integer anoConsulta) {
        this.anoConsulta = anoConsulta;
    }
    
    public List<PosDoc> getListaPosDoc() {
		return listaPosDoc;
	}

	public void setListaPosDoc(List<PosDoc> listaPosDoc) {
		this.listaPosDoc = listaPosDoc;
	}

	public Map<Long, List<PosDoc>> getMapPosDoc() {
		return mapPosDoc;
	}

	public void setMapPosDoc(Map<Long, List<PosDoc>> mapPosDoc) {
		this.mapPosDoc = mapPosDoc;
	}

	public boolean isCheckIesOrigem() {
        return checkIesOrigem;
    }

    public void setCheckIesOrigem(boolean checkIesOrigem) {
        this.checkIesOrigem = checkIesOrigem;
    }

    public Boolean getTitulacaoCapes() {
        return titulacaoCapes;
    }

    public void setTitulacaoCapes(Boolean titulacaoCapes) {
        this.titulacaoCapes = titulacaoCapes;
    }

    public TituloPessoaFisica getTituloPessoaFisica() {
        return tituloPessoaFisica;
    }

    public void setTituloPessoaFisica(TituloPessoaFisica tituloPessoaFisica) {
        this.tituloPessoaFisica = tituloPessoaFisica;
    }

    public int getAnoTitulacao() {
        return anoTitulacao;
    }

    public void setAnoTitulacao(int anoTitulacao) {
        this.anoTitulacao = anoTitulacao;
    }

    public Pais getPaisTitulacao() {
        return paisTitulacao;
    }

    public void setPaisTitulacao(Pais paisTitulacao) {
        this.paisTitulacao = paisTitulacao;
    }

	public boolean isDisableTitulacao() {
		return disableTitulacao;
	}

	public boolean isProgramaEmRede() {
		return programaEmRede;
	}

	public void setProgramaEmRede(boolean programaEmRede) {
		this.programaEmRede = programaEmRede;
	}

	public PosDocVinculo getVinculo() {
		return vinculo;
	}

	public void setVinculo(PosDocVinculo vinculo) {
		this.vinculo = vinculo;
	}

    public boolean isRenderCadastroSemIdentificador() {
        return renderCadastroSemIdentificador;
    }

    public void setRenderCadastroSemIdentificador(boolean renderCadastroSemIdentificador) {
        this.renderCadastroSemIdentificador = renderCadastroSemIdentificador;
    }
	public List<PosDocVinculo> getVinculosRemovidos() {
		return vinculosRemovidos;
	}

	public void setVinculosRemovidos(List<PosDocVinculo> vinculosRemovidos) {
		this.vinculosRemovidos = vinculosRemovidos;
	}

	public Date getDataVinculo() {
		return dataVinculo;
	}

	public void setDataVinculo(Date dataVinculo) {
		this.dataVinculo = dataVinculo;
	}

    public boolean isExibirBuscaPorEmail() {
        return exibirBuscaPorEmail;
    }

    public void setExibirBuscaPorEmail(boolean exibirBuscaPorEmail) {
        this.exibirBuscaPorEmail = exibirBuscaPorEmail;
    }

    public boolean isCadastroSemIdentificador() {
        return cadastroSemIdentificador;
    }

    public void setCadastroSemIdentificador(boolean cadastroSemIdentificador) {
        this.cadastroSemIdentificador = cadastroSemIdentificador;
    }

    public CorreioEletronico getCorreioEletronico() {
        return correioEletronico;
    }

    public void setCorreioEletronico(CorreioEletronico correioEletronico) {
        this.correioEletronico = correioEletronico;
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

	public boolean isExibeCheckBuscas() {
		return exibeCheckBuscas;
	}

	public void setExibeCheckBuscas(boolean exibeCheckBuscas) {
		this.exibeCheckBuscas = exibeCheckBuscas;
	}

	private void setIsProgramaAtivo() {
		this.isProgramaAtivo = getProgramaAtual().getSituacaoPrograma().getTipoSituacao().getId() != TipoSituacao.DESATIVADO;
	}
	
	public boolean isProgramaAtivo() {
		return isProgramaAtivo;
	}
}