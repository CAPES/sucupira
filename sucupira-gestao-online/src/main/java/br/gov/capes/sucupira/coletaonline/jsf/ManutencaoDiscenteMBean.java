package br.gov.capes.sucupira.coletaonline.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.enterprise.context.ConversationScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;
import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;

import com.steadystate.css.parser.ParseException;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.dominio.EntidadeArquivo;
import br.gov.capes.arq.componente.util.ComboBoxUtil;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.jsf.componente.interfaces.ComponenteFileUploadListener;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.util.ProgramaUtil;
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
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.corporativo.service.ServicoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteAfastamentoDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteCadastroDocumentoDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteSituacaoCursoDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteSituacaoDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.EgressoDao;
import br.gov.capes.sucupira.coletaonline.dao.MotivoAfastamentoDao;
import br.gov.capes.sucupira.coletaonline.dao.OrientacaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoOrientadorDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteAfastamento;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteCadastroDocumento;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacaoCurso;
import br.gov.capes.sucupira.coletaonline.dominio.MotivoAfastamento;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoOrientador;
import br.gov.capes.sucupira.coletaonline.integracaodiscentelegado.ServicoDiscenteLegado;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorDiscente;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaMinterDinterDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ArquivoDto;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

/**
 * Managed-bean responsável por gerenciar as operações de discente.
 *
 * @author thiagoad
 */
@Named
@ConversationScoped
public class ManutencaoDiscenteMBean extends AbstractCadastroPessoaMBean<Discente> implements Serializable, ComponenteCadastroPessoa, ComponenteFileUploadListener {

    private static final long serialVersionUID = -1944017263721651987L;

    /**
     * Formulário de cadastro/alteração de discente
     */
    private static final String FORM = "/coleta_online/discente/formManutencaoDiscente";
    /**
     * Tela de listagem de discente
     */
    private static final String LISTAGEM = "/coleta_online/discente/listagemManutencaoDiscente";
    /**
     * Transações usadas pelo caso de uso
     */
    private static final String TRANSACAO = "coletaOnline.discentes.gerenciar";
    private static final String TRANSACAO_TRANSFERENCIA = "coletaOnline_discente_transferir";

    /**
     * Componente cadastro de pessoas.
     */
    @Inject
    private ComponenteCadastroPessoaMBean componenteCadastroPessoas;
    /**
     * Componente de paginação.
     */
    @Inject
    private ControladorPaginacaoListagem componentePaginacao;
    /**
     * Serviço de pessoas
     */
    @Inject
    protected ServicoPessoa servicoPessoa;
    /**
     * Serviço de discente legado
     */
    @Inject
    private ServicoDiscenteLegado servicoDiscenteLegado;

    /**
     * Dao de discente
     */
    @Inject
    DiscenteDao discenteDao;

    @Inject
    ProgramaInstituicaoEnsinoDao programaInstituicaoEnsinoDao;

    @Inject
    TrabalhoConclusaoOrientadorDao trabalhoConclusaoOrientadorDao;
    /**
     * Processador de cadastro/alteração/remoção de discente
     */
    @EJB
    private ProcessadorDiscente processador;
	
    /**
     * Objetos usados na tela de cadastro.
     */
    private List<SelectItem> comboMinterDinter;
    private List<SelectItem> comboIes;
    private List<SelectItem> comboSituacao;
    private List<SelectItem> comboSituacaoCadastro;
    private Map<GrauAcademico, Curso> mapaGrauCurso;
    private ProgramaMinterDinter minterDinter;
    private List<Orientacao> orientadores;
    private List<Orientacao> orientadoresRemovidos;
    private Orientacao orientador;
    private int indiceOrientador;
    private Date dataMatricula;
    private InstituicaoEnsino instituicao;
    private DiscenteSituacaoCurso situacaoAtual;
    private DiscenteAfastamento afastamento;
    private List<DiscenteAfastamento> afastamentos;
    private boolean naoMostrarDocumentos;
    private List<DiscenteAfastamento> afastamentosRemovidos;
    private int indexAfastamento;
    private boolean isAlteracaoAfastamento;
    private boolean desligarAbandonar=false;

    /**
     * Identifica se o programa é em rede
     */
    private boolean programaEmRede;

    /**
     * Checks utilizados na tela de consulta.
     */
    private boolean checkInstituicao;
    private boolean checkNomeDiscente;
    private boolean checkNivel;
    private boolean checkSituacao;
    private boolean checkMinterDinter;

    /**
     * Objetos utilizados na tela de consulta
     */
    private int ano;
    private InstituicaoEnsino ies;
    private String nomeDiscente;
    private GrauAcademico nivel;
    private DiscenteSituacao situacao;
    private ProgramaMinterDinter programaMinterDinter;
    private long iesConsulta;
    private String nmDiscenteConsulta;
    private long nivelConsulta;
    private long situacaoConsulta;
    private long minterDinterConsulta;
    private Boolean autorizadoTransferencia;
    private TrabalhoConclusaoOrientador trabalhoOrientadorView;

    /**
     * Projetos de pesquisa associados ao Discente.
     */
    private List<ProjetoPesquisa> projetosPesquisa;

    /**
     * Produções intelecruais associadas ao Discente.
     */
    private List<Producao> producoes;
    private List<NomeAbnt> abreviaturas;
    private List<NomeAbnt> abreviaturasRemovidas;
    private LinkedHashMap<Long, List<Discente>> mapDiscentes;

    private boolean sacFechado;
    private boolean permiteAlterarDataSituacao;

    /**
     * Variáveis utilizadas nos filtros de períodos.
     */
    private boolean checkDataMatricula;
    private Date dataInicioMatricula;
    private Date dataFimMatricula;

    private boolean existeSemelhante;
    private boolean buscarSemelhante;
    private boolean renderCadastroSemIdentificador;
    private String msgAlertaSemelhante;
    /*    private boolean cadastroSemIdentificador;*/
    private boolean exibirBuscaPorEmail;

    /**
     * Boolean que indica se os dados da pessoa devem ser desativados
     */
    private CorreioEletronico correioEletronico;
    
    @Inject
    private TituloPessoaFisica tituloPessoaFisica;

    private String email;

    private boolean cadastroSemIdentificador = false;
    
    private boolean exibeCheckBuscas = true;
    
    private boolean desabilitaAlteracoes = false;

    /**
     * Atributos para inserir arquivos
     */
    private UploadedFile uploadedFile;
    private boolean possuiAlteracaoListaDocumentos;
    private List<br.gov.capes.sucupira.gestaoppg.dominio.ArquivoDto> anexos;
    private String ids;
    private List<DiscenteCadastroDocumento> listaDocumentos;
    
    /**
     * Construtor padrão do discente
     */
    public ManutencaoDiscenteMBean() {
        obj = new Discente();
        anexos = new ArrayList<>();
        listaDocumentos = new ArrayList<DiscenteCadastroDocumento>();
    }

    /**
     * Método que inicializa os objetos necessários.
     *
     * @throws Exception
     */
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
		componenteCadastroPessoas.setRenderizaRacaCor(true);
		componenteCadastroPessoas.setRenderizaPNE(true);

		componentePaginacao.setPaginacao(new PaginacaoListagem(1));

		tituloPessoaFisica = new TituloPessoaFisica();
		tituloPessoaFisica.setAreaConhecimento(new AreaConhecimento());
		tituloPessoaFisica.setInstituicaoEnsino(new InstituicaoEnsino());

		tituloPessoaFisica.getInstituicaoEnsino().setPais(new Pais(Pais.PAIS_BRASIL));
		tituloPessoaFisica.setGrauAcademico(new GrauAcademico());
		tituloPessoaFisica.setPessoaFisica(new PessoaFisica());
		possuiAlteracaoListaDocumentos = false;
		anexos = new ArrayList<>();
		iniciaListagem();
	}

    /**
     * Carregamento dos dados caso seja um cadastro ou alteração
     */
    public void inicia(long idDiscente) {

        componenteCadastroPessoas.setOrcid(null);
        desligarAbandonar=false;
        if (idDiscente > 0) {
            renderCadastroSemIdentificador = false;
            correioEletronico = new CorreioEletronico();
            obj = getGenericDao().findByPrimaryKey(Discente.class, idDiscente);

            DiscenteSituacaoCurso situacaoMatriculado = getDao(DiscenteSituacaoCursoDao.class).findSituacaoMatricula(obj.getId());
            getGenericDao().detach(situacaoMatriculado);
            getGenericDao().detach(obj.getSituacaoAtual());
            dataMatricula = situacaoMatriculado.getData();
            instituicao = obj.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino();
            minterDinter = CloneUtil.clone(obj.getMinterDinter());
            situacaoAtual = CloneUtil.cloneCloneable(obj.getSituacaoAtual());
            orientadores = discenteDao.findOrientadores(obj.getId());
            orientadoresRemovidos = new ArrayList<>();
            afastamento = new DiscenteAfastamento();
            afastamento.setMotivoAfastamento(new MotivoAfastamento());
            afastamentosRemovidos = new ArrayList<>();
            afastamentos = getDao(DiscenteAfastamentoDao.class).findAfastamentosByDiscente(obj.getId());

            PessoaHelper.preencherColecoesPessoa(obj.getPessoa());

            obj.getPessoa().setIdentificadoresRegistrados(getDao(IdentificadorRegistradoDao.class).findAllIdentificadores(obj.getPessoa().getId()));
            obj.setIdentificador(obj.getPessoa().getCPFouPassaporte());
            obj.getPessoaFisica().setCorreioEletronico(getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(obj.getPessoa().getId()));
            obj.getPessoaFisica().setNomesAbreviados(getDao(NomeAbntDao.class).findAllByPessoaFisica(obj.getPessoa().getId()));

            for (NomeAbnt n : obj.getPessoaFisica().getNomesAbreviados())
                n.setNomeAbntPrincipal(n.getInPrincipal().equals('S'));

            componenteCadastroPessoas.setPessoaFisica(obj.getPessoaFisica());
            componenteCadastroPessoas.setIdentificadorRegistrado(obj.getIdentificador());
            componenteCadastroPessoas.setAbreviaturas(obj.getPessoaFisica().getNomesAbreviados());
            componenteCadastroPessoas.setPortadorNecessidadesEspeciais(EPortadorNecessidadesEspeciais.valueOf(obj.getPessoaFisica().getNecessidadeEspecial()));

            if (obj.getCorreioDiscente() == null)
                obj.setCorreioDiscente(new CorreioEletronico());

            componenteCadastroPessoas.setCorreioEletronico(obj.getCorreioDiscente());

            componenteCadastroPessoas.setAlterarPessoa(true);
            componenteCadastroPessoas.setDisabledDataNascimento(true);
            componenteCadastroPessoas.setDisabledSexo(true);


            Pais paisExpedidor = new Pais();
            paisExpedidor.setId(componenteCadastroPessoas.getIdentificadorRegistrado().getPaisExpedidor().getId());
            paisExpedidor.setNmPais(componenteCadastroPessoas.getIdentificadorRegistrado().getPaisExpedidor().getNmPais());
            Pais nacionalidade = new Pais();
            nacionalidade.setId(componenteCadastroPessoas.getPessoaFisica().getPais().getId());
            nacionalidade.setNmPais(componenteCadastroPessoas.getPessoaFisica().getPais().getNmPais());
            componenteCadastroPessoas.getIdentificadorRegistrado().setPaisExpedidor(paisExpedidor);
            componenteCadastroPessoas.getPessoaFisica().setPais(nacionalidade);

            IdentificadorRegistrado orcid = getDao(IdentificadorRegistradoDao.class).findByPessoaTipoIdentificador(obj.getPessoa().getId(), TipoIdentificadorRegistrado.ORCID);
            if (ValidatorUtil.isNotEmpty(orcid)) {
                componenteCadastroPessoas.setOrcid(orcid);
            }
            
            if (!obj.getGrauAcademico().isGraduacao()) {
            	if (situacaoAtual.getDiscenteSituacao().isDesligado() || situacaoAtual.getDiscenteSituacao().isAbandonado()) {
            		desligarAbandonar=true;
            	}
            }
            carregarDadosListagemDiscenteCadastroDocumento();
        } else {
            obj = new Discente();
            obj.inicializarVariaveis();
            dataMatricula = null;
            minterDinter = new ProgramaMinterDinter();
            instituicao = getProgramaIesAtual().getInstituicaoEnsino();
            situacaoAtual = new DiscenteSituacaoCurso();
            situacaoAtual.setDiscenteSituacao(new DiscenteSituacao());
            orientador = null;
            orientadores = new ArrayList<>();
            orientadoresRemovidos = new ArrayList<>();
            afastamento = new DiscenteAfastamento();
            afastamento.setMotivoAfastamento(new MotivoAfastamento());
            afastamentos = new ArrayList<>();
            afastamentosRemovidos = new ArrayList<>();
            listaDocumentos = new ArrayList<>();

        }

        mapaGrauCurso = new HashMap<GrauAcademico, Curso>();
        List<Curso> listaCursos = getDao(CursoDao.class).findAtivosByPrograma(getProgramaAtual().getId(), false);
        for (Curso c : listaCursos) {
            mapaGrauCurso.put(c.getGrauAcademico(), c);
        }

        preencherCombosCadastro();

        if (ValidatorUtil.isEmpty(minterDinter))
            minterDinter = new ProgramaMinterDinter();

    }

    /**
     * Método que realiza a inicialização dos dados, realiza a consulta geral e direciona para a tela de listagem de discente.
     *
     * @return
     * @throws Exception
     */
    public String iniciaListagem() throws Exception {

        autorizadoTransferencia = BeanUtil.getBean(SegurancaMBean.class).isAutorizado(TRANSACAO_TRANSFERENCIA);

        programaEmRede = ProgramaUtil.isProgramaEmAssociacao(getProgramaAtual());
        ano = getAnoAtual();

        List<InstituicaoEnsino> listaIes = getDao(ProgramaInstituicaoEnsinoDao.class).findProjetadoByPrograma(getProgramaAtual().getId(), null, null);
        comboIes = toSelectItens(listaIes, "id", "nmPessoa");
        comboSituacao = toSelectItens(getDao(DiscenteSituacaoDao.class).getAllSituacoesDiscenteAtivas(), "id", "denominacao");
        comboMinterDinter = toSelectItens(getDao(ProgramaMinterDinterDao.class).findPropostasByProgramaIesSemVigencia(getProgramaIesAtual().getId()), "id", "descricao");

        if (listaIes.size() == 1) {
            checkInstituicao = true;
            ies = listaIes.iterator().next();
        } else {
            if (!isIesPrincipal())
                checkInstituicao = true;
            ies = getProgramaIesAtual().getInstituicaoEnsino();
        }

        nivel = new GrauAcademico();
        situacao = new DiscenteSituacao();
        programaMinterDinter = new ProgramaMinterDinter();

        iniciarConversacao();

        consultar();

        return LISTAGEM;
    }

    /**
     * Método que direciona para a tela de cadastro de discente.
     *
     * @return
     */
    public String preCadastrar() {
    	exibeCheckBuscas = true;
    	alterarPessoa = false;
        iniciarConversacao();

        if (!isSuspensaoTempraria()) {

            componenteCadastroPessoas.init();
            inicia(0);

            return redirect(FORM);
        } else {
            addMensagemErro("O Programa está suspenso temporariamente, portanto não é permitido o cadastro de Discentes.");
            return LISTAGEM;
        }
    }

    private boolean isSuspensaoTempraria() {

        return programaInstituicaoEnsinoDao.existeSuspensaoTemporaria(ies.getId(), getUsuarioLogado().getPrograma().getId());
    }

    /**
     * Método que realiza a alteração do registro de discente através da gerência de referencias.
     *
     * @return
     * @throws Exception
     */
    public String preAlterarPorGerenciarReferencias() throws Exception {
        return preAlterar();
    }

    /**
     * Método que realiza a alteração do registro.
     */
    @Override
    public String preAlterar() throws Exception {
    	alterarPessoa = true;
    	exibeCheckBuscas = false;
        long idDiscente = 0;
        desligarAbandonar=false;
        if (isExisteParametro("id_discente"))
            idDiscente = getParameterLong("id_discente");
        else if (isAlteracaoColeta()) {
            idDiscente = getIdObj();
            setAlteracaoColeta(false);
        }

        iniciarConversacao();

        inicia(idDiscente);

        try {
            sacFechado = servicoDiscenteLegado.isSacFechado(obj);
            permiteAlterarDataSituacao = sacFechado || situacaoAtual.getDiscenteSituacao().getId() == DiscenteSituacao.TITULADO || situacaoAtual.getDiscenteSituacao().getId() == DiscenteSituacao.MUDANCA_COM_DEFESA;
        } catch (NegocioException e) {
            addMensagemErro("Erro ao recuperar dados de bolsa.");
            return LISTAGEM;
        }

        if (!obj.getGrauAcademico().isGraduacao())
            if (obj.getCurso().isDesativado()) {
                addMensagemErro("Não é possível alterar o discente, pois o curso está desativado.");
                return null;
            }
        return FORM;
    }

    /**
     * Método que realiza o cadastro/alteração de discente.
     *
     * @return
     * @throws NegocioException
     * @throws DAOException
     * @throws Exception
     */
    public String cadastrar() throws NegocioException, DAOException, Exception {
        checkTransacao(TRANSACAO);

        for (DiscenteAfastamento d : afastamentos)
            d.setDiscente(obj);

        if (obj.getId() > 0) {
            getGenericDao().detach(situacaoAtual);

            if (obj.getGrauAcademico().isGraduacao())
                obj.setCurso(null);

            obj.getPessoaFisica().setNecessidadeEspecial(componenteCadastroPessoas.getPortadorNecessidadesEspeciais().getOpcao());

            processador.altera(obj, situacaoAtual.getData(),
                    situacaoAtual,
                    minterDinter,
                    orientadores,
                    orientadoresRemovidos,
                    componenteCadastroPessoas.getAbreviaturas(),
                    componenteCadastroPessoas.getAbreviaturasRemovidas(),
                    componenteCadastroPessoas.getOrcid(),
                    componenteCadastroPessoas.getIdentificadorRegistrado(),
                    componenteCadastroPessoas.getCorreioEletronico(),
                    afastamentos,
                    afastamentosRemovidos,
                    anexos);    
            
        	processarDocumentoDiscente();
        	
            addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Discente");
            carregarDadosListagem();
            finalizarConversacao();
            return LISTAGEM;
        } else {

            PessoaFisica pessoa = componenteCadastroPessoas.getPessoaFisica();
            pessoa.setIdentificadorRegistrado(componenteCadastroPessoas.getIdentificadorRegistrado());
            pessoa.setNecessidadeEspecial(componenteCadastroPessoas.getPortadorNecessidadesEspeciais().getOpcao());
            pessoa.setCorreioEletronico(componenteCadastroPessoas.getCorreioEletronico());
            pessoa.setNomesAbreviados(componenteCadastroPessoas.getAbreviaturas());
            pessoa.setNomesAbreviadosRemovidos(componenteCadastroPessoas.getAbreviaturasRemovidas());
           
            if (!ValidatorUtil.isEmpty(componenteCadastroPessoas.getPessoaFisica().getPais())) {
                pessoa.setPaisExpedidor(componenteCadastroPessoas.getPessoaFisica().getPais());
                pessoa.setPais(componenteCadastroPessoas.getPessoaFisica().getPais());
            } else {
                pessoa.setPaisExpedidor(getPessoaFisica().getIdentificadorRegistrado().getPaisExpedidor());
                pessoa.setPais(getPessoaFisica().getIdentificadorRegistrado().getPaisExpedidor());
            }

            obj.setPessoaFisica(pessoa);


            obj.setPrograma(getProgramaAtual());
            obj.getAssociacaoIesDiscenteAtual().setInstituicaoEnsino(instituicao);
            obj.setSituacaoAtual(situacaoAtual);

            dataMatricula = situacaoAtual.getData();

            if (obj.getGrauAcademico().isGraduacao())
                obj.setCurso(null);

            processador.cadastra(obj, dataMatricula, minterDinter, orientadores,
                    componenteCadastroPessoas.getAbreviaturas(),
                    componenteCadastroPessoas.getAbreviaturasRemovidas(),
                    componenteCadastroPessoas.getOrcid(),
                    afastamentos);
            
        	processarDocumentoDiscente();
        	
            addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Discente");
            carregarDadosListagem();
            finalizarConversacao();
            return LISTAGEM;
        }
    }

	private void processarDocumentoDiscente() throws DAOException, NegocioException, ServicoDocumentosException {
		if (!obj.getGrauAcademico().isGraduacao() && 
				(situacaoAtual.getDiscenteSituacao().isAbandonado() || situacaoAtual.getDiscenteSituacao().isDesligado()) &&
				 anexos.size()>0) {
			processador.cadastrarDocumentos(anexos, obj.getId());
		}else {
			removeDocumentosDiscente();
		}
	}

    private void removeDocumentosDiscente() throws DAOException, ServicoDocumentosException {
    	List<DiscenteCadastroDocumento> listaDocumentos = processador.getListaDiscenteCadastroDocumentoByIdDiscenteAndIdTipoDocumento(obj.getId(), TipoDocumento.JUSTIFICATIVA_DESLIGAMENTO_ABANDONO_MESTRADO_DOUTORADO);
    	
    	for (DiscenteCadastroDocumento doc : listaDocumentos) {
    		processador.servicoExcluirArquivo(doc.getIdDocumento(), doc);
    	}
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


    /**
     * Método que realiza a consulta de discente.
     *
     * @throws Exception
     */
    public void consultar() throws Exception {
        autorizadoTransferencia = BeanUtil.getBean(SegurancaMBean.class).isAutorizado(TRANSACAO_TRANSFERENCIA);

        componentePaginacao.setPaginacao(new PaginacaoListagem(1));
        nmDiscenteConsulta = null;
        iesConsulta = nivelConsulta = situacaoConsulta = minterDinterConsulta = 0;

        if (!validaConsulta())
            return;

        if (checkNomeDiscente)
            nmDiscenteConsulta = nomeDiscente;

        if (checkInstituicao)
            iesConsulta = ies.getId();

        if (checkNivel)
            nivelConsulta = nivel.getId();

        if (checkSituacao)
            situacaoConsulta = situacao.getId();

        if (checkMinterDinter)
            minterDinterConsulta = programaMinterDinter.getId();

        carregarDadosListagem();

        if (mapDiscentes.isEmpty())
            addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);

    }

    private boolean validaConsulta() {

        ListaMensagemNegocio lista = new ListaMensagemNegocio();
        if (!checkDataMatricula && ano <= 0)
            lista.addErro("Para realizar a consulta deve ser utilizado o filtro por ano ou o filtro por data de matrícula.");

        if (checkNomeDiscente && ValidatorUtil.isEmpty(nomeDiscente))
            lista.addErro("Nome do discente: campo selecionado deve ser de preenchimento obrigatório");

        if (checkNivel && ValidatorUtil.isEmpty(nivel.getId()))
            lista.addErro("Nível: campo selecionado deve ser de preenchimento obrigatório");

        if (checkSituacao && ValidatorUtil.isEmpty(situacao.getId()))
            lista.addErro("Situação: campo selecionado deve ser de preenchimento obrigatório");

        if (checkDataMatricula) {
            if (ValidatorUtil.isEmpty(dataInicioMatricula) && ValidatorUtil.isEmpty(dataFimMatricula))
                lista.addErro("Data de Matrícula: campo selecionado deve ser de preenchimento obrigatório");

            if (ValidatorUtil.isNotEmpty(dataInicioMatricula) && ValidatorUtil.isNotEmpty(dataFimMatricula)) {
                if (!ValidatorUtil.validaOrdemTemporalDatas(dataInicioMatricula, dataFimMatricula, true, "Data de Matrícula", null))
                    lista.addErro("Data de Matrícula: Data final deve ser igual ou posterior à data inicial.");
            }
        }

        addMensagemErro(lista);

        return lista.isEmpty();
    }


    @Override
    public void carregarDadosListagem() throws Exception {
        mapDiscentes = new LinkedHashMap<Long, List<Discente>>();
    	List<Discente> discentes = discenteDao.findGeral(iesConsulta,
                getProgramaAtual().getId(),
                nmDiscenteConsulta,
                nivelConsulta,
                null,
                situacaoConsulta,
                minterDinterConsulta,
                ano, null,
                checkDataMatricula ? dataInicioMatricula : null,
                checkDataMatricula ? dataFimMatricula : null,
                componentePaginacao.getPaginacao());

        for (Discente d : discentes) {
            if (!mapDiscentes.containsKey(d.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId()))
                mapDiscentes.put(d.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId(), new ArrayList<Discente>());

            mapDiscentes.get(d.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId()).add(d);
        }

        if (!discentes.isEmpty())
            getDao(OrientacaoDao.class).fillOrientadorPrincipalByDiscentes(discentes, ano);
    }
    
    public void carregarDadosListagemDiscenteCadastroDocumento() {
    	listaDocumentos = getDao(DiscenteCadastroDocumentoDao.class).findAllByIdDiscenteAndIdTipoDocumento(obj.getId(), TipoDocumento.JUSTIFICATIVA_DESLIGAMENTO_ABANDONO_MESTRADO_DOUTORADO);
    	
    	for(DiscenteCadastroDocumento doc : listaDocumentos) {
    		br.gov.capes.sucupira.gestaoppg.dominio.ArquivoDto anexo = new br.gov.capes.sucupira.gestaoppg.dominio.ArquivoDto();
    		anexo.setArquivo(doc.getArquivo());
    		anexo.setId(doc.getId());
    		anexo.setIdPessoa(doc.getIdDiscente());
    		anexo.setIdTipoDoc(TipoDocumento.JUSTIFICATIVA_DESLIGAMENTO_ABANDONO_MESTRADO_DOUTORADO);
    		anexo.setNomePessoa(doc.getDsUsuarioUltimaAlteracao());
    		anexos.add(anexo);
    	}
    }


    public List<SelectItem> getComboTipoDocumento() {
        List<SelectItem> itens = new ArrayList<SelectItem>();
        if (!naoMostrarDocumentos) {
            itens.add(new SelectItem(TipoIdentificadorRegistrado.CPF, "CPF"));
        } else {
            itens.add(new SelectItem(TipoIdentificadorRegistrado.ORCID, "ORCID"));
        }
        return itens;
    }

    /**
     * Responsável por carregar os dados da pessoa ao digitar o CPF
     *
     * @throws ConfiguracaoAmbienteException
     * @throws DAOException
     * @throws ArqException
     */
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
                    msgErro = "Não foi possível encontrar o ORCID na base da CAPES. Por favor, entre em contato com o discente para a realizar o procedimento de autorização de uso do ORCID";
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

    }

    public void buscarDiscenteSemelhante(AjaxBehaviorEvent e) throws DAOException, ConfiguracaoAmbienteException {

        if (ValidatorUtil.isEmpty(componenteCadastroPessoas.getPessoaFisica().getNmPessoa()))
            return;

        boolean isIesPrincipal = getProgramaIesAtual().getPrincipal();
        List<Long> idsPessoa = null;

        idsPessoa = discenteDao.findIdsDiscentesSemelhantes(componenteCadastroPessoas.getPessoaFisica().getNmPessoa(),
                isIesPrincipal ? 0L : getProgramaIesAtual().getInstituicaoEnsino().getId(), getProgramaAtual().getId(),
                componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isCPF() ? true : false);

        if (ValidatorUtil.isEmpty(idsPessoa)) {
            componenteCadastroPessoas.atualizaAbreviatura();
            return;
        }

        Discente semelhante = discenteDao.findDiscenteSemelhanteByNomeEPrograma(getProgramaAtual().getId(),
                isIesPrincipal ? 0L : getProgramaIesAtual().getInstituicaoEnsino().getId(), idsPessoa.get(0),
                componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isCPF() ? true : false);

        if (ValidatorUtil.isNotEmpty(semelhante)) {
            existeSemelhante = true;
            componenteCadastroPessoas.atualizaAbreviatura();

            msgAlertaSemelhante = "Prezado(a) coordenador(a), entre os discentes cadastrados no programa, identificamos o registro do(a) discente " +
                    semelhante.getAssociacaoIesDiscenteAtual().getRelacionamento().getSubPapel().getPessoa().getNmPessoa() +
                    ", documento " + semelhante.getAssociacaoIesDiscenteAtual().getRelacionamento().getSubPapel().getPessoa().getIdentificadorRegistrado().getNumeroIdentificadorRegistrado() +
                    " (" + semelhante.getAssociacaoIesDiscenteAtual().getRelacionamento().getSubPapel().getPessoa().getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getDescricao() + ") " +
                    ", data de nascimento " + CalendarUtil.formatDate(semelhante.getAssociacaoIesDiscenteAtual().getRelacionamento().getSubPapel().getPessoaFisica().getDtNascimento()) +
                    ". Caso se trate do mesma pessoa, recomendamos a priorização do registro vinculado ao CPF. O(A) senhor(a) deseja prosseguir com esse cadastro?";

        }
    }

    /**
     * Método que preenche os combos para o cadastro do Discente
     *
     * @throws DAOException
     * @throws ConfiguracaoAmbienteException
     * @throws Exception
     */
    private void preencherCombosCadastro() {
        Long idIes = getIdIesCoordenacao();
        comboIes = toSelectItens(getDao(ProgramaInstituicaoEnsinoDao.class).findProjetadoByPrograma(getProgramaAtual().getId(), idIes, null), "id", "nmPessoa");

        if (isAlterar())
            comboMinterDinter = toSelectItens(getDao(ProgramaMinterDinterDao.class).findPropostasByProgramaIesSemVigencia(getProgramaIesAtual().getId()), "id", "descricao");
        else
            comboMinterDinter = toSelectItens(getDao(ProgramaMinterDinterDao.class).findPropostasByProgramaIes(getProgramaIesAtual().getId()), "id", "descricao");
        preencherComboSituacaoCadastro();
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

    /**
     * Método responsável por preencher o combo das situações para o cadastro do Discente
     *
     * @throws ConfiguracaoAmbienteException
     * @throws Exception
     */
    private void preencherComboSituacaoCadastro() {
        List<DiscenteSituacao> situacoes = new ArrayList<DiscenteSituacao>();

        if (!isEmpty(obj.getGrauAcademico())) {

            if (!isAlterar()) {
                situacoes = getDao(DiscenteSituacaoDao.class).findByGrauTipoSituacaoCodigo(obj.getGrauAcademico().getId(),
                        true,
                        DiscenteSituacao.CHAR_MATRICULADO,
                        DiscenteSituacao.COD_ENTRADA);

            } else if (obj.getGrauAcademico().isGraduacao()) {
                situacoes = getDao(DiscenteSituacaoDao.class).getPossiveisGraduacao();

            } else {
                situacoes = getDao(DiscenteSituacaoDao.class).findByGrauTipoSituacaoCodigo(obj.getGrauAcademico().getId(),
                        situacaoAtual.getDiscenteSituacao().isInPossuiTrabalhoAssociado(),
                        DiscenteSituacao.CHAR_TITULADO,
                        null);
            }

            /*
             * Trecho de código responsável por remover as situações que possuem status de saída e que estão
             * associadas à matrícula para programas que não tem curso de doutorado.
             */
            Curso cDoutorado = null;
            GrauAcademico grauDoutorado = new GrauAcademico(GrauAcademico.DOUTORADO);
            GrauAcademico grauDoutoradoProf = new GrauAcademico(GrauAcademico.DOUTORADO_PROFISSIONAL);

            if (mapaGrauCurso.containsKey(grauDoutorado))
                cDoutorado = mapaGrauCurso.get(grauDoutorado);
            else if (mapaGrauCurso.containsKey(grauDoutoradoProf))
                cDoutorado = mapaGrauCurso.get(grauDoutoradoProf);

            if (cDoutorado == null) {
                for (int i = 0; i < situacoes.size(); i++) {
                    if (situacoes.get(i).isSaida() && situacoes.get(i).isInAssociadoMatricula()) {
                        situacoes.remove(i);
                        i--;
                    }
                }
            }
        }

        comboSituacaoCadastro = toSelectItens(situacoes, "id", "denominacao");
    }

    /**
     * Responsável por carregar o curso e a situação de um determinado nível
     *
     * @param e
     * @throws Exception
     */
    public void carregaCursoAndSituacao(AjaxBehaviorEvent e) throws Exception {

        obj.setCurso(new Curso());

        if (!isEmpty(obj.getGrauAcademico()) && !obj.getGrauAcademico().isGraduacao())
            if (mapaGrauCurso.containsKey(obj.getGrauAcademico()))
                obj.setCurso(mapaGrauCurso.get(obj.getGrauAcademico()));

        if (!isEmpty(obj.getGrauAcademico()) && obj.getGrauAcademico().isGraduacao()) {
            orientadores = new ArrayList<Orientacao>();
        }

        preencherComboSituacaoCadastro();
    }

    public void atualizaSituacao(AjaxBehaviorEvent e) {

        if (isAlterar()) {
            if (!obj.getSituacaoAtual().getDiscenteSituacao().equals(situacaoAtual.getDiscenteSituacao())) {
                long idSituacao = situacaoAtual.getDiscenteSituacao().getId();

                Character codigoValor = getDao(DiscenteSituacaoDao.class).findProjetadoById(idSituacao).getCodigoValor();

                situacaoAtual = new DiscenteSituacaoCurso();

                situacaoAtual.setDiscenteSituacao(new DiscenteSituacao(idSituacao));
                situacaoAtual.getDiscenteSituacao().setCodigoValor(codigoValor);

                if (obj.getSituacaoAtual().getDiscenteSituacao().isMudancaSemDefesa() && situacaoAtual.getDiscenteSituacao().isMatriculado()) {
                    situacaoAtual.setData(dataMatricula);
                }
                if (!obj.getGrauAcademico().isGraduacao()) {
	                if(situacaoAtual.getDiscenteSituacao().isMatriculado()) {
	                	desligarAbandonar=false;
	                }else {
		                desligarAbandonar=true;
	                }
                }
            } else {
                situacaoAtual = CloneUtil.cloneCloneable(obj.getSituacaoAtual());
            }
        }
        if (!obj.getGrauAcademico().isGraduacao()) {
	        if(situacaoAtual.getDiscenteSituacao().isMatriculado()) {
	        	desligarAbandonar=false;
	        }else {
	            desligarAbandonar=true;
	        }
        }

    }

    public void exibeFormularioOrientador() {
        indiceOrientador = -1;
        resetOrientador();
    }

    private void resetOrientador() {
        orientador = new Orientacao();
        orientador.getRelacionamentoOrientador().inicializarDados();
        orientador.getRelacionamentoOrientador().getSubPapel().setPessoa(new PessoaFisica());
        orientador.getRelacionamentoOrientador().setTipoRelacionamento(new TipoRelacionamentoPessoa(TipoRelacionamentoPessoa.TIPO_DOCENCIA));
    }

    public List<SelectItem> autocompleteDocente(String cpfNome) {
        return toSelectItens(getDao(DocenteDao.class).findByPessoaProgramaRelacionamentos(cpfNome,
                getProgramaAtual().getId(),
                null), "relacionamentoPessoa.id", "pessoa.nmPessoa");
    }


    public List<SelectItem> autoCompleteOrientador(String cpfNome) throws ConfiguracaoAmbienteException {


        if (orientador.isDocente()) {

            return toSelectItens(getDao(DocenteDao.class)
                            .findByPessoaProgramaRelacionamentos(cpfNome,
                                    getProgramaAtual().getId(),
                                    null),
                    "relacionamentoPessoa.id",
                    "pessoa.nmPessoa");

        } else if (orientador.isParticipanteExterno()) {

            return toSelectItens(getDao(ParticipanteExternoDao.class)
                            .findByNomeCpfProgramaAno(cpfNome,
                                    getProgramaAtual().getId(),
                                    0, null,
                                    0, false),
                    "relacionamentoPessoa.id",
                    "pessoa.nmPessoa");

        } else if (orientador.isPosDoc()) {

            return toSelectItens(getDao(PosDocDao.class)
                            .findGeral(ano, null, null, null,
                                    getProgramaAtual().getId(),
                                    cpfNome,
                                    null,
                                    null),
                    "relacionamentoPessoa.id",
                    "pessoa.nmPessoa");

        } else if (orientador.isEgresso()) {

            return toSelectItens(getDao(EgressoDao.class)
                            .findGeral(ano, cpfNome, null, null, getProgramaAtual().getId(),
                                    null, false, null, null, false),
                    "relacionamentoPessoa.id",
                    "descricaoEgressoNivel");

        }
        return null;
    }


    public List<SelectItem> getComboCategoriaOrientador() throws Exception {
        List<SelectItem> itens = new ArrayList<SelectItem>();

        itens.add(new SelectItem(TipoRelacionamentoPessoa.TIPO_DOCENCIA, "Docente"));
        itens.add(new SelectItem(TipoRelacionamentoPessoa.TIPO_PARTICIPANTE_EXTERNO, "Participante Externo"));
        itens.add(new SelectItem(TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_PESQUISA_POS_DOC, "Pós-Doc"));
        itens.add(new SelectItem(TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_EGRESSO, "Egresso"));
        return itens;
    }

    /**
     * Seleciona o tipo de orientador
     *
     * @param e
     */
    public void selecionaTipoOrientador(AjaxBehaviorEvent e) {
        long idTipo = orientador.getRelacionamentoOrientador().getTipoRelacionamento().getId();

        resetOrientador();
        orientador.getRelacionamentoOrientador().getTipoRelacionamento().setId(idTipo);

    }

    /**
     * Valida os dados do orientador via ajax
     *
     * @return
     * @throws NegocioException 
     * @throws DAOException
     * @throws java.text.ParseException
     * @throws ParseException
     */
    public boolean validateOrientador(AjaxBehaviorEvent e) throws NegocioException {
    	
    	ListaMensagens lista = new ListaMensagens();

    	processador.validaOrientador(orientador, obj, indiceOrientador, orientadores, getDataMatricula(), getProgramaAtual(), lista);
    	
    	if (!lista.isEmpty()) {
	      addMensagensAjax(lista, e.getComponent().getClientId());
    	}

    	return lista.isEmpty();

    }

    public void adicionarOrientador(AjaxBehaviorEvent e) throws NegocioException {

        if (!validateOrientador(e))
            return;
    	
    	if (indiceOrientador > -1)
            orientadores.set(indiceOrientador, orientador);
        else
            orientadores.add(orientador);

        indiceOrientador = recuperaIndiceOrientacao(null);
        orientador = null;
    }

    public void cancelarOrientador() {
        indiceOrientador = recuperaIndiceOrientacao(null);
        orientador = null;
    }

    public void alterarOrientador(Orientacao orientacao) {
        orientador = CloneUtil.cloneCloneable(orientacao);
        indiceOrientador = recuperaIndiceOrientacao(orientacao);
    }

    public void removerOrientador(Orientacao orientacao) throws NegocioException {
        indiceOrientador = recuperaIndiceOrientacao(orientacao);
        if (indiceOrientador > -1) {
            if (!validarRemocaoOrientador(orientadores.get(indiceOrientador)))
                return;
            orientadores.remove(indiceOrientador);
            orientadoresRemovidos.add(orientacao);
        }
    }

    /**
     * Método que verifica se é permitido remover o orientador do discente.
     * Caso o orientador esteja associado a um trabalho de conclusão, é bloqueado.
     * @throws NegocioException 
     */
    private boolean validarRemocaoOrientador(Orientacao orientacao) throws NegocioException {
        
        if (obj.getId() == 0)
            return true;

        ListaMensagens lista = processador.validaRemocaoOrientador(orientacao, obj);

        return lista.isEmpty();
    }


    public String remover() throws Exception {

        try {
            long idDiscente = getParameterLong("id_discente");

            Discente discente = getGenericDao().findByPrimaryKey(Discente.class, idDiscente);

            if (ValidatorUtil.isEmpty(discente)) {
                addMensagemErro("O discente selecionado não pode ser removido, pois o mesmo não existe.");
                return null;
            }

            processador.removerDiscente(discente);

            addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Discente");
            return iniciaListagem();

        } catch (NegocioException e) {
            addMensagemErro(e.getListaMensagens());
            return null;
        }
    }

    private int recuperaIndiceOrientacao(Orientacao orientador) {
        int index = -1;
        if (orientador != null) {
            for (int i = 0; i < orientadores.size(); i++) {
                Orientacao o = orientadores.get(i);
                if (o.getRelacionamentoOrientador().equals(orientador.getRelacionamentoOrientador())
                        && o.getInicio() == orientador.getInicio()
                        && o.getFim() == orientador.getFim()
                        && o.isInPrincipal() == orientador.isInPrincipal()) {
                    index = i;
                    break;
                }
            }
        }
        return index;
    }

    public boolean isDesabilitarAlteracaoDadosOutrasIes(Discente d) throws DAOException {
        return getProgramaIesAtual() != null && getProgramaIesAtual().getPrincipal() != null && !getProgramaIesAtual().getPrincipal() && //É coordenador local
                getProgramaIesAtual().getInstituicaoEnsino().getId() != d.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId() && //Alterando docente que não é da Ies do Coordenador
                !isPermiteCoordLocalAlterarDiscentesOutrasIes();
    }

    public boolean isSacFechado() throws NegocioException {
        return sacFechado;
    }


    public boolean isPermiteAlterarDataSituacao() throws NegocioException {
        return permiteAlterarDataSituacao;
    }

    public boolean isProgramaEmRede() {
        return programaEmRede;
    }

    public boolean isIesPrincipal() {
        if (getProgramaIesAtual().getPrincipal() != null)
            return getProgramaIesAtual().getPrincipal();
        return false;
    }

    public List<SelectItem> getMotivosAfastamento() throws Exception {
        return ComboBoxUtil.toSelectItens(Arrays.asList(getDao(MotivoAfastamentoDao.class)
                .findByPrimaryKey(MotivoAfastamento.class, MotivoAfastamento.LICENCA_MATERNIDADE_PATERNIDADE)), "id", "denominacao");
    }

    public void adicionarAfastamento(AjaxBehaviorEvent e) throws NegocioException {
        
        ListaMensagens lista = processador.validaAfastamento(afastamento, afastamentos, isAlterar() ? getDataMatricula() : situacaoAtual.getData(), isAlteracaoAfastamento, indexAfastamento);

        if (!lista.isEmpty())
            addMensagensAjax(lista, e.getComponent().getClientId());
        
        if (!isAlteracaoAfastamento) {
            afastamento.getMotivoAfastamento().setDenominacao(MotivoAfastamento.getDsById(afastamento.getMotivoAfastamento().getId()));
            afastamentos.add(afastamento);
        }

        isAlteracaoAfastamento = false;
        afastamento = new DiscenteAfastamento();
        afastamento.setMotivoAfastamento(new MotivoAfastamento());
    }

    public void removerAfastamento(DiscenteAfastamento afastamento, int index) {
        afastamentos.remove(index);

        if (afastamento.getId() > 0)
            afastamentosRemovidos.add(afastamento);
    }

    public void preAlterarAfastamento(DiscenteAfastamento afastamento, int index) {
        this.afastamento = afastamento;
        this.indexAfastamento = index;
        isAlteracaoAfastamento = true;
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
			componenteCadastroPessoas.setRenderizaRacaCor(true);
			componenteCadastroPessoas.setRenderizaPNE(true);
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
			componenteCadastroPessoas.setRenderizaRacaCor(true);
			componenteCadastroPessoas.setRenderizaPNE(true);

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

	
		ArrayList<NomeAbnt> abreviaturas = new ArrayList<NomeAbnt>();
        componenteCadastroPessoas.setAbreviaturas(abreviaturas);
        componenteCadastroPessoas.setAbreviatura(new NomeAbnt());
        componenteCadastroPessoas.setMostraMsgTemCpfOrcid(false);
        
			
	}

   /* public void mudarTipoPessoa(AjaxBehaviorEvent e) throws DAOException {

        setPessoaFisica(new PessoaFisica());
        getPessoaFisica().setPais(new Pais());
        getPessoaFisica().setPaisExpedidor(new Pais());

        setSicaBolsaPessoa(new SicaBolsaPessoa());
        getSicaBolsaPessoa().inicializaDados();

        setCorreioEletronico(new CorreioEletronico());
        tituloPessoaFisica = new TituloPessoaFisica();
        tituloPessoaFisica.inicializarObjs();
        tituloPessoaFisica.getInstituicaoEnsino().setPais(new Pais());


        if (naoMostrarDocumentos) {
            componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().setId(TipoIdentificadorRegistrado.ORCID);
            componenteCadastroPessoas.setIdentificadorRegistrado(componenteCadastroPessoas.getIdentificadorRegistrado());
            getPessoaFisica().setPaisExpedidor(getPessoaFisica().getPais());
        } else {

            getPessoaFisica().setPais(new Pais(Pais.PAIS_BRASIL));
            getPessoaFisica().setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));
            tituloPessoaFisica.getInstituicaoEnsino().setPais(new Pais(Pais.PAIS_BRASIL));

            setIdentificadorRegistrado(new IdentificadorRegistrado());
            getIdentificadorRegistrado().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.CPF));
        }
    }*/

	public void adicionaAnexo() {
		
		if (uploadedFile == null){
			addMensagemErro("Arquivo obrigatório.");
			return;
		} else if(!uploadedFile.getName().contains("pdf") && !uploadedFile.getName().contains("PDF") ) {
			addMensagemErro("Extensão de arquivo inválido.");
			return;
		}else if(uploadedFile.getSize()>5000000) {
			addMensagemErro("Tamanho do arquivo superior a 5 MB.");
			return;
		}
		
		try {
			Arquivo arquivo = new Arquivo(uploadedFile);
			
			ArquivoDto anexo = new ArquivoDto();
			anexo.setIdTipoDoc(TipoDocumento.JUSTIFICATIVA_DESLIGAMENTO_ABANDONO_MESTRADO_DOUTORADO);
			anexo.setArquivo(arquivo);
			anexo.setIdPessoa(getUsuarioLogado().getId());
			anexo.setNomePessoa(getUsuarioLogado().getNome());
			anexos.add(anexo);
			
			uploadedFile = null;
			
			possuiAlteracaoListaDocumentos = true;
			
		} catch (IOException e) {
			addMensagemErro("Ocorreu um erro ao anexar o arquivo informado.");
			e.printStackTrace();
		}

		
	}

	public void listarDiscenteCadastroDocumento() throws Exception {
		listaDocumentos = getDao(DiscenteCadastroDocumentoDao.class).findAllByIdDiscenteAndIdTipoDocumento(obj.getId(), TipoDocumento.JUSTIFICATIVA_DESLIGAMENTO_ABANDONO_MESTRADO_DOUTORADO);
	}
	
    public ComponenteCadastroPessoaMBean getComponenteCadastroPessoas() {
        return componenteCadastroPessoas;
    }

    public void setComponenteCadastroPessoas(ComponenteCadastroPessoaMBean componenteCadastroPessoas) {
        this.componenteCadastroPessoas = componenteCadastroPessoas;
    }

    public List<SelectItem> getComboMinterDinter() {
        return comboMinterDinter;
    }

    public void setComboMinterDinter(List<SelectItem> comboMinterDinter) {
        this.comboMinterDinter = comboMinterDinter;
    }

    public List<SelectItem> getComboIes() {
        return comboIes;
    }

    public void setComboIes(List<SelectItem> comboIes) {
        this.comboIes = comboIes;
    }

    public boolean isMostrarTodosPaisesNacionalidade() {
        return !naoMostrarDocumentos;
    }

    public List<SelectItem> getComboSituacaoCadastro() {
        return comboSituacaoCadastro;
    }

    public void setComboSituacaoCadastro(List<SelectItem> comboSituacaoCadastro) {
        this.comboSituacaoCadastro = comboSituacaoCadastro;
    }

    public List<SelectItem> getComboSituacao() {
        return comboSituacao;
    }

    public void setComboSituacao(List<SelectItem> comboSituacao) {
        this.comboSituacao = comboSituacao;
    }

    public ProgramaMinterDinter getMinterDinter() {
        return minterDinter;
    }

    public void setMinterDinter(ProgramaMinterDinter minterDinter) {
        this.minterDinter = minterDinter;
    }

    public Date getDataMatricula() {
        return dataMatricula;
    }

    public void setDataMatricula(Date dataMatricula) {
        this.dataMatricula = dataMatricula;
    }

    public Orientacao getOrientador() {
        return orientador;
    }

    public void setOrientador(Orientacao orientador) {
        this.orientador = orientador;
    }

    public List<Orientacao> getOrientadores() {
        return orientadores;
    }

    public void setOrientadores(List<Orientacao> orientadores) {
        this.orientadores = orientadores;
    }

    public boolean isNaoMostrarDocumentos() {
        return naoMostrarDocumentos;
    }

    public void setNaoMostrarDocumentos(boolean estrangeiro) {
        this.naoMostrarDocumentos = estrangeiro;
    }

    public int getIndiceOrientador() {
        return indiceOrientador;
    }

    public void setIndiceOrientador(int indiceOrientador) {
        this.indiceOrientador = indiceOrientador;
    }

    public InstituicaoEnsino getInstituicao() {
        return instituicao;
    }

    public void setInstituicao(InstituicaoEnsino instituicao) {
        this.instituicao = instituicao;
    }

    public ControladorPaginacaoListagem getComponentePaginacao() {
        return componentePaginacao;
    }

    public void setComponentePaginacao(ControladorPaginacaoListagem componentePaginacao) {
        this.componentePaginacao = componentePaginacao;
    }

    public int getAno() {
        return ano;
    }

    public void setAno(int ano) {
        this.ano = ano;
    }

    public LinkedHashMap<Long, List<Discente>> getMapDiscentes() throws Exception {
        return mapDiscentes;
    }

    public boolean isCheckInstituicao() {
        return checkInstituicao;
    }

    public void setCheckInstituicao(boolean checkInstituicao) {
        this.checkInstituicao = checkInstituicao;
    }

    public boolean isCheckNomeDiscente() {
        return checkNomeDiscente;
    }

    public void setCheckNomeDiscente(boolean checkNomeDiscente) {
        this.checkNomeDiscente = checkNomeDiscente;
    }

    public boolean isCheckNivel() {
        return checkNivel;
    }

    public void setCheckNivel(boolean checkNivel) {
        this.checkNivel = checkNivel;
    }

    public boolean isCheckSituacao() {
        return checkSituacao;
    }

    public void setCheckSituacao(boolean checkSituacao) {
        this.checkSituacao = checkSituacao;
    }

    public InstituicaoEnsino getIes() {
        return ies;
    }

    public void setIes(InstituicaoEnsino ies) {
        this.ies = ies;
    }

    public String getNomeDiscente() {
        return nomeDiscente;
    }

    public void setNomeDiscente(String nomeDiscente) {
        this.nomeDiscente = nomeDiscente;
    }

    public GrauAcademico getNivel() {
        return nivel;
    }

    public void setNivel(GrauAcademico nivel) {
        this.nivel = nivel;
    }

    public DiscenteSituacao getSituacao() {
        return situacao;
    }

    public void setSituacao(DiscenteSituacao situacao) {
        this.situacao = situacao;
    }

    public boolean isCheckMinterDinter() {
        return checkMinterDinter;
    }

    public void setCheckMinterDinter(boolean checkMinterDinter) {
        this.checkMinterDinter = checkMinterDinter;
    }

    public ProgramaMinterDinter getProgramaMinterDinter() {
        return programaMinterDinter;
    }

    public void setProgramaMinterDinter(ProgramaMinterDinter programaMinterDinter) {
        this.programaMinterDinter = programaMinterDinter;
    }

    public DiscenteSituacaoCurso getSituacaoAtual() {
        return situacaoAtual;
    }

    public void setSituacaoAtual(DiscenteSituacaoCurso situacaoAtual) {
        this.situacaoAtual = situacaoAtual;
    }

    public TrabalhoConclusaoOrientador getTrabalhoOrientadorView() {
        return trabalhoOrientadorView;
    }

    public void setTrabalhoOrientadorView(TrabalhoConclusaoOrientador trabalhoOrientadorView) {
        this.trabalhoOrientadorView = trabalhoOrientadorView;
    }

    public TituloPessoaFisica getTituloPessoaFisica() {
        return tituloPessoaFisica;
    }

    public void setTituloPessoaFisica(TituloPessoaFisica tituloPessoaFisica) {
        this.tituloPessoaFisica = tituloPessoaFisica;
    }

    public List<ProjetoPesquisa> getProjetosPesquisa() {
        return projetosPesquisa;
    }

    public void setProjetosPesquisa(List<ProjetoPesquisa> projetosPesquisa) {
        this.projetosPesquisa = projetosPesquisa;
    }

    public List<Producao> getProducoes() {
        return producoes;
    }

    public void setProducoes(List<Producao> producoes) {
        this.producoes = producoes;
    }

    public List<NomeAbnt> getAbreviaturas() {
        return abreviaturas;
    }

    public void setAbreviaturas(List<NomeAbnt> abreviaturas) {
        this.abreviaturas = abreviaturas;
    }

    public List<NomeAbnt> getAbreviaturasRemovidas() {
        return abreviaturasRemovidas;
    }

    public void setAbreviaturasRemovidas(List<NomeAbnt> abreviaturasRemovidas) {
        this.abreviaturasRemovidas = abreviaturasRemovidas;
    }

    public List<Orientacao> getOrientadoresRemovidos() {
        return orientadoresRemovidos;
    }

    public void setOrientadoresRemovidos(List<Orientacao> orientadoresRemovidos) {
        this.orientadoresRemovidos = orientadoresRemovidos;
    }

    public Boolean getAutorizadoTransferencia() {
        if (autorizadoTransferencia == null)
            autorizadoTransferencia = BeanUtil.getBean(SegurancaMBean.class).isAutorizado(TRANSACAO_TRANSFERENCIA);
        return autorizadoTransferencia;
    }

    public void setAutorizadoTransferencia(Boolean autorizadoTransferencia) {
        this.autorizadoTransferencia = autorizadoTransferencia;
    }


    public boolean isDesabilitaCadastroDiscente() {
        List<Curso> cursos = getDao(CursoDao.class).findGeralProjetado(getProgramaAtual().getId());
        boolean isCursosDesativados = false;

        if (ValidatorUtil.isNotEmpty(cursos)) {
            for (Curso c : cursos) {
            	if (getProgramaIesAtual().getPrograma().getSituacaoPrograma().getTipoSituacao().getId() == TipoSituacao.DESATIVADO){
            		return true;
        		}
                if (c.getSituacaoCurso().getTipoSituacao().isEmFuncionamento())
                    return false;

                if (c.getSituacaoCurso().getTipoSituacao().isEmDesativacao())
                    isCursosDesativados = false;
            }
        }
    	

        return isCursosDesativados;
    }

    public boolean isCheckDataMatricula() {
        return checkDataMatricula;
    }

    public void setCheckDataMatricula(boolean checkDataMatricula) {
        this.checkDataMatricula = checkDataMatricula;
    }

    public Date getDataInicioMatricula() {
        return dataInicioMatricula;
    }

    public void setDataInicioMatricula(Date dataInicioMatricula) {
        this.dataInicioMatricula = dataInicioMatricula;
    }

    public Date getDataFimMatricula() {
        return dataFimMatricula;
    }

    public void setDataFimMatricula(Date dataFimMatricula) {
        this.dataFimMatricula = dataFimMatricula;
    }

    public boolean isExisteSemelhante() {
        return existeSemelhante;
    }

    public void setExisteSemelhante(boolean existeSemelhante) {
        this.existeSemelhante = existeSemelhante;
    }

    public String getMsgAlertaSemelhante() {
        return msgAlertaSemelhante;
    }

    public void setMsgAlertaSemelhante(String msgAlertaSemelhante) {
        this.msgAlertaSemelhante = msgAlertaSemelhante;
    }

    public boolean isBuscarSemelhante() {
        return buscarSemelhante;
    }

    public void setBuscarSemelhante(boolean buscarSemelhante) {
        this.buscarSemelhante = buscarSemelhante;
    }

    public DiscenteAfastamento getAfastamento() {
        return afastamento;
    }

    public void setAfastamento(DiscenteAfastamento afastamento) {
        this.afastamento = afastamento;
    }

    public List<DiscenteAfastamento> getAfastamentos() {
        return afastamentos;
    }

    public void setAfastamentos(List<DiscenteAfastamento> afastamentos) {
        this.afastamentos = afastamentos;
    }

    public boolean isRenderCadastroSemIdentificador() {
        return renderCadastroSemIdentificador;
    }

    public void setRenderCadastroSemIdentificador(boolean renderCadastroSemIdentificador) {
        this.renderCadastroSemIdentificador = renderCadastroSemIdentificador;
    }

    public List<DiscenteAfastamento> getAfastamentosRemovidos() {
        return afastamentosRemovidos;
    }

    public void setAfastamentosRemovidos(List<DiscenteAfastamento> afastamentosRemovidos) {
        this.afastamentosRemovidos = afastamentosRemovidos;
    }

    public boolean isCadastroSemIdentificador() {
        return cadastroSemIdentificador;
    }

    public void setCadastroSemIdentificador(boolean cadastroSemIdentificador) {
        this.cadastroSemIdentificador = cadastroSemIdentificador;
    }

    public boolean isExibirBuscaPorEmail() {
        return exibirBuscaPorEmail;
    }

    public void setExibirBuscaPorEmail(boolean exibirBuscaPorEmail) {
        this.exibirBuscaPorEmail = exibirBuscaPorEmail;
    }

    public CorreioEletronico getCorreioEletronico() {
        return correioEletronico;
    }

    public void setCorreioEletronico(CorreioEletronico correioEletronico) {
        this.correioEletronico = correioEletronico;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

	public boolean isExibeCheckBuscas() {
		return exibeCheckBuscas;
	}

	public void setExibeCheckBuscas(boolean exibeCheckBuscas) {
		this.exibeCheckBuscas = exibeCheckBuscas;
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

	public boolean isDesligarAbandonar() {
		return desligarAbandonar;
	}
	
	public UploadedFile getUploadedFile() {
		return uploadedFile;
	}

	public void setUploadedFile(UploadedFile uploadedFile) {
		this.uploadedFile = uploadedFile;
	}
	
	public boolean isPossuiAlteracaoListaDocumentos() {
		return possuiAlteracaoListaDocumentos;
	}

	public void setPossuiAlteracaoListaDocumentos(boolean possuiAlteracaoListaDocumentos) {
		this.possuiAlteracaoListaDocumentos = possuiAlteracaoListaDocumentos;
	}
	
	public List<ArquivoDto> getAnexos() {
		return anexos;
	}

	public void setAnexos(List<ArquivoDto> anexos) {
		this.anexos = anexos;
	}

	public String getIds() {
		return ids;
	}

	public void setIds(String ids) {
		this.ids = ids;
	}

	public List<DiscenteCadastroDocumento> getListaDocumentos() {
		return listaDocumentos;
	}

	public void setListaDocumentos(List<DiscenteCadastroDocumento> listaDocumentos) {
		this.listaDocumentos = listaDocumentos;
	}

	@Override
	public void removeAnexo(EntidadeArquivo a) {
		possuiAlteracaoListaDocumentos = true;
		if (a.getArquivo().getId() != 0) {
			anexos.remove(a);
//			try {
//				DiscenteCadastroDocumento doc = processador.getDocumentoDiscente(a.getArquivo().getId());
//				processador.servicoExcluirArquivo(a.getArquivo().getId(), doc);
//				
//			} catch (Exception e) {
//				// TODO: handle exception
//			}
			
			
			return;
		}
		
		for (int i = 0; i < anexos.size(); i++) {
			if(anexos.get(i).getArquivo().getNome().equalsIgnoreCase(a.getArquivo().getNome())){
				anexos.remove(i);
				break;
			}
		}
		
	}
	
	
	public boolean isPerfilProReitor() {
		if (getUsuarioLogado().proReitor()) {
	    	return desabilitaAlteracoes = isDesabilitaCadastroDiscente();
	    }else {
	    	return desabilitaAlteracoes = false;
	    }
	}
	

	public boolean isDesabilitaAlteracoes() {
		return desabilitaAlteracoes;
	}

	public void setDesabilitaAlteracoes(boolean desabilitaAlteracoes) {
		this.desabilitaAlteracoes = desabilitaAlteracoes;
	}
	
}
