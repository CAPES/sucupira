package br.gov.capes.sucupira.lattes.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.context.FacesContext;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang.StringUtils;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.ControladorLimiteConsulta;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.seguranca.log.ProcessadorTempoOperacao;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.AutorProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.EgressoDao;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocDao;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.dominio.NaturezaAtuacao;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacaoParticipanteExterno;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoProducao;
import br.gov.capes.sucupira.coletaonline.jsf.MantenedorParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.jsf.ParticipanteProgramaIesMBean;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorParticipanteExterno;
import br.gov.capes.sucupira.gestaoppg.jsf.ArvoreAreaConhecimento;
import br.gov.capes.sucupira.lattes.dao.AssociacaoPessoaDao;
import br.gov.capes.sucupira.lattes.dao.AssociacaoProducaoDao;
import br.gov.capes.sucupira.lattes.dao.CurriculoDao;
import br.gov.capes.sucupira.lattes.dao.PessoaSemelhanteDao;
import br.gov.capes.sucupira.lattes.dao.PessoaSemelhanteDao_OLD;
import br.gov.capes.sucupira.lattes.dao.PessoasSemelhantesForaDao;
import br.gov.capes.sucupira.lattes.dao.PessoasSemelhantesForaDao_OLD;
import br.gov.capes.sucupira.lattes.dao.ProducaoLattesDao;
import br.gov.capes.sucupira.lattes.dao.ProducaoSemelhanteDao;
import br.gov.capes.sucupira.lattes.dominio.AssociacaoPessoa;
import br.gov.capes.sucupira.lattes.dominio.AssociacaoProducao;
import br.gov.capes.sucupira.lattes.dominio.AutorProducaoLattes;
import br.gov.capes.sucupira.lattes.dominio.CurriculoLattes;
import br.gov.capes.sucupira.lattes.dominio.HistoricoAssociacaoPessoa;
import br.gov.capes.sucupira.lattes.dominio.HistoricoProducaoView;
import br.gov.capes.sucupira.lattes.dominio.MovimentoImportacaoLattes;
import br.gov.capes.sucupira.lattes.dominio.PessoaForaPrograma;
import br.gov.capes.sucupira.lattes.dominio.ProducaoLattes;
import br.gov.capes.sucupira.lattes.dominio.RelacionamentoPessoaDto;
import br.gov.capes.sucupira.lattes.exception.LeituraCurriculoLattesException;
import br.gov.capes.sucupira.lattes.negocio.ProcessadorProducaoLattes;
import br.gov.capes.sucupira.lattes.util.LattesUtil;

@Named
@SessionScoped
public class ImportacaoLattesMBean extends ProgramaIesMBean<Docente> implements MantenedorParticipanteProgramaIes{
	
	private static final int CADASTRAR_APENAS_AUTOR_RESPONSAVEL = 1;

	private static final int CADASTRAR_TODOS_AUTORES = 2;
	
	private static final int CADASTRAR_PARCIALMENTE_AUTORES = 3;
	
	private static final String TRANSACAO = "portais.coordPrograma.importarCurriculoLattes";
	
	private final static String LISTAGEM_DOCENTE = "/lattes/listaDocentes";
	
	private final static String LISTA_PRODUCAO = "/lattes/listaImportarProducao";
	
	public final static String FORM_IMPORTAR_PRODUCAO = "/lattes/formImportarProducao";
	
	private static final String BUSCA_PESSOAS = "/lattes/formBuscaPessoa";
	
	private static final String SEM_CATEGORIA = "Sem categoria";
	
	
	@EJB
	private ProcessadorProducaoLattes processador;
	
	@EJB
	private ProcessadorParticipanteExterno processadorParticipante;
	
	@EJB
	private ProcessadorTempoOperacao processadorTempoOperacao;
	
	@Inject
	private LeitorCurriculoLattes leitor;
	
	@Inject
	private FormularioHelper formularioHelper;
	
	@Inject
	private ArvoreAreaConhecimento arvore;
	
	@Inject
	private MensagemImportacaoLattes mensagem;
	
	@Inject
	private IdentificadorAssociacaoAutores identificadorAssociacaoAutores;
	
	@Inject
	private ParticipanteProgramaIesMBean participanteMBean;
	
	private Integer ano;
	
	private CurriculoLattes curriculo;
	
	private ProducaoLattes producaoLattes;
	
	private List<ProducaoLattes> producoesLattes;
	
	private List<ProducaoLattes> producoesLattesPendentes;
	
	private List<ProducaoLattes> producoesLattesImportadas;
	
	private List<Producao> producoesSemelhantes;
	
	private List<AssociacaoProducao> producoesSemelhantesAssociadas;
	
	private List<AssociacaoProducao> producoesSemelhantesDesassociadas;
	
	//----------------------------
	
	private List<AssociacaoPessoa> autoresAssociados;
	
	private AutorProducaoLattes autorProdLattes;
	private List<AutorProducaoLattes> autoresProdLattes;
	
	private List<RelacionamentoPessoaDto> pessoasSemelhante;
	private HashMap<Long, List<RelacionamentoPessoaDto>> mapPessoasSemelhante;
	
	private HistoricoProducaoView historico;
	
	/** Usados para controlar a view do cadastro de autores. De Acordo com estes booleans 
	 * algumas opções somem e aparecem na view */
	private Boolean cadastroSemAssociacao;
	
	/**
	 * Usado para controlar a visualização de form que permite a busca de todas as pessoas 
	 * cadastradas no sistema
	 */
	private Boolean buscaTodosProgramas;
	
	/**********************************************************/
	/** Variáveis usadas na busca de pessoas fora do programa */
	/**********************************************************/
	private boolean checkInstituicao;
	
	private boolean checkPrograma;
	
	private boolean checkCategoria;
	
	private boolean buscarNomeExato;
	
	private boolean existeParticipanteDesvinculado;
	
	private InstituicaoEnsino instituicaoEnsino;
	
	private String nomeCpfFora;
	
	private String nomePrograma;
	
	private long idCategoriaPessoa;
	
	private List<PessoaForaPrograma> pessoasForaPrograma;
	
	/**********************************************************/
	
	private ControladorPaginacaoListagem controladorPaginacao1;
	
	private ControladorPaginacaoListagem controladorPaginacao2;
	
	private TrabalhoConclusao trabalhoVinculado;
	
	private int cadastroAutores;
	
	/**
	 * Construtor padrão.
	 */
	public ImportacaoLattesMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos.
	 */
	private void reset(){
		obj = new Docente();
		ano = null;
		curriculo = new CurriculoLattes();
		cadastroAutores = 0;
		
		producoesLattes = new ArrayList<ProducaoLattes>();
		resetProducoesLattes();
		
		resetProducoesSemelhantes();
		
		resetAutoresAssociados();
		
		resetConsultaPessoaFora();
		
		setLimitacaoConsulta(new ControladorLimiteConsulta());
	}
	
	private void resetProducoesLattes(){
		producoesLattesImportadas = new ArrayList<ProducaoLattes>();
		producoesLattesPendentes = new ArrayList<ProducaoLattes>(); 
	}
	
	private void resetProducoesSemelhantes(){
		producoesSemelhantes = new ArrayList<Producao>();
		producoesSemelhantesAssociadas = new ArrayList<AssociacaoProducao>();
		producoesSemelhantesDesassociadas = new ArrayList<AssociacaoProducao>();
	}
	
	private void resetAutoresAssociados(){
		autoresProdLattes = new ArrayList<AutorProducaoLattes>();
		autoresAssociados = new ArrayList<AssociacaoPessoa>();
	}
	
	private void resetConsultaPessoaFora(){
		checkInstituicao = false;
		checkPrograma = false;
		checkCategoria = false;
		
		idCategoriaPessoa = 0;
		nomeCpfFora = new String();
		nomePrograma = new String();
		instituicaoEnsino = new InstituicaoEnsino();
		buscarNomeExato = false;
		
		buscaTodosProgramas = false;
		cadastroSemAssociacao = false;
		
		pessoasForaPrograma = new ArrayList<PessoaForaPrograma>();
	}
	
	private void resetPaginacao(){
		controladorPaginacao1 = new ControladorPaginacaoListagem();
		controladorPaginacao1.setPaginacao(new PaginacaoListagem(1));
		
		controladorPaginacao2 = new ControladorPaginacaoListagem();
		controladorPaginacao2.setPaginacao(new PaginacaoListagem(1));
	}
	
	public String iniciar(Integer anoParaImportacao, Docente docenteSelecionado) throws Exception{
		reset();
		
		resetPaginacao();
		
		ano = anoParaImportacao;
		obj = docenteSelecionado;
		
		return redirect(preImportarLattes());
	}
	
	private String preImportarLattes() throws Exception{
		checkTransacao(TRANSACAO);
		
		getDadosDocentes();
		
		if(!validaPreImportacao())
			return redirect(LISTAGEM_DOCENTE);
		
		try {
			identificaProducoesLattes(obj.getPessoa().getIdentificadorRegistrado(), ano);
		} catch (LeituraCurriculoLattesException e) {
			addMensagemAviso(e.getMessage());
			return redirect(LISTAGEM_DOCENTE);
		} catch (Exception e) {
			throw new Exception(e);
		}
		
		if(ValidatorUtil.isEmpty(producoesLattes)){
			addMensagemAviso("Não há produções no lattes para o ano de " + ano + " do docente selecionado.");
			return redirect(LISTAGEM_DOCENTE);
		}
		
		inicializaPaginacao1();
		inicializaPaginacao2();
		
		return redirect(LISTA_PRODUCAO);
	}
	
	private void inicializaPaginacao1(){
		if(ValidatorUtil.isNotEmpty(producoesLattesPendentes)){
			controladorPaginacao1.setPaginacao(new PaginacaoListagem(1));
			controladorPaginacao1.setPaginaListagem(LISTAGEM_DOCENTE);
			controladorPaginacao1.getPaginacao().setPaginaAtual(1);
			controladorPaginacao1.getPaginacao().setTotalRegistros(producoesLattesPendentes.size());
		}
	}
	
	private void inicializaPaginacao2(){
		if(ValidatorUtil.isNotEmpty(producoesLattesImportadas)){
			controladorPaginacao2.setPaginacao(new PaginacaoListagem(1));
			controladorPaginacao2.setPaginaListagem(LISTAGEM_DOCENTE);
			controladorPaginacao2.getPaginacao().setPaginaAtual(1);
			controladorPaginacao2.getPaginacao().setTotalRegistros(producoesLattesImportadas.size());
		}
	}
	
	private void getDadosDocentes(){
		obj = getGenericDao().findByPrimaryKey(Docente.class, obj.getId());
		obj.getPessoa().setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class).findCPFouPassaporteByPessoa(obj.getPessoa().getId()));
		obj.getPessoa().setAbreviatura(getDao(NomeAbntDao.class).findProjetadoByPessoaFisica(obj.getPessoa().getId(), true));
		curriculo = getDao(CurriculoDao.class).findCurriculoProjetadoByPessoa(obj.getPessoa().getId());
	}
	
	private boolean validaPreImportacao(){
		if(ValidatorUtil.isEmpty(ano)){
			addMensagemErro("Não é possível realizar a importação sem informar o ano de referência para importação.");
			return false;
		}

		if(ValidatorUtil.isEmpty(obj.getPessoa().getIdentificadorRegistrado())){
			addMensagemErro("O docente selecionado não possui um identificador cadastrado.");
			return false;
		}
		
		if(ValidatorUtil.isEmpty(curriculo)){
			addMensagemErro("Este docente não possui o Currículo Lattes cadastrado na Plataforma Sucupira.");
			return false;
		}
		
		if(isEmpty(getDao(DocenteDao.class).findByPessoaProgramaAno(obj.getPessoa().getId(), getProgramaAtual().getId(), ano))){
			addMensagemErro("O docente selecionado não está vigente para o ano da importação selecionado, por favor verifique o cadastro do mesmo.");
			return false;
		}
		
		return true;
	}
	
	private void identificaProducoesLattes(IdentificadorRegistrado identificador, Integer ano) throws Exception {
		resetProducoesLattes();
		
		if(ValidatorUtil.isEmpty(producoesLattes))
			producoesLattes = leitor.getProducoesLattes(curriculo, ano, obj.getPrograma().getAreaConhecimento().getAreaAvaliacao().getId());
		
		List<ProducaoLattes> producoesLattesBanco = getDao(ProducaoLattesDao.class).findByCurriculoAnoPrograma(curriculo.getId(), ano, obj.getPrograma().getId());
		
		for(ProducaoLattes p : producoesLattesBanco){
			p.setFormulario(formularioHelper.getFormularioByTipoSubtipo(p.getTipo().getId(), p.getSubtipo().getId(), obj.getPrograma().getAreaConhecimento().getAreaAvaliacao().getId()));
			
			p.populaProducaoIntelectual();
			
			if(p.getGrandeColaboracao() == null || !p.getGrandeColaboracao())
				p.setCadastroTodosAutores(true);
			
			if(producoesLattes.contains(p)){
				ProducaoLattes pl = producoesLattes.get(producoesLattes.indexOf(p));
				pl.setId(p.getId());
				pl.setCurriculoProducaoLattes(p.getCurriculoProducaoLattes());
				pl.setGrandeColaboracao(p.getGrandeColaboracao());
				pl.setCadastroTodosAutores(p.getCadastroTodosAutores());
			}
			else
				producoesLattes.add(p);
		}
		
		identificaProducoesPendentesEImportadas();
	}
	
	private void identificaProducoesPendentesEImportadas(){
		if(ValidatorUtil.isNotEmpty(producoesLattes)){
			for(ProducaoLattes p : producoesLattes){
				if(p.getGrandeColaboracao() != null && !p.getGrandeColaboracao())
					p.setCadastroTodosAutores(true);
				
				if(p.isJaImportada())
					producoesLattesImportadas.add(p);
				else{
					ProducaoLattes producao = CloneUtil.clone(p);
					producao.getProducao().setSelecionada(false);
					producoesLattesPendentes.add(producao);
				}
			}
		}
	}
	
	/**
	 * Método responsável por verificar as produções intelectuais e setar se forem semelhantes
	 * 
	 * @throws DAOException
	 */
	private void identificarProducoesSemelhantes() throws DAOException {
		resetProducoesSemelhantes();
		
		producoesSemelhantes = getDao(ProducaoSemelhanteDao.class).findProducaoSemelhanteSemReferencia(producaoLattes.getProducao().getNome(), 
																							getProgramaAtual().getId(), 
																							null, 
																							producaoLattes.getTipo().getId(), 
																							producaoLattes.getSubtipo().getId(), 
																							getAno());
		
		// verifica as associações que existem no sistema
		List<AssociacaoProducao> associacoes = getDao(AssociacaoProducaoDao.class).findAssociacaoProducaoByNome(producaoLattes.getProducao().getNome(), getProgramaAtual().getId(), true, true);
		
		for(AssociacaoProducao a : associacoes){
			if(isProducaoSemelhante(producaoLattes.getProducao(), a)){
				if(!producoesSemelhantes.contains(a.getProducao()))
					producoesSemelhantes.add(a.getProducao());
			}
		}
		
		// Seleciona as produções que possuem associações ativas
		List<AssociacaoProducao> associacoesProducaoAtivas = getDao(AssociacaoProducaoDao.class).findAssociacaoProducao(producaoLattes.getAno(), 
				getProgramaAtual().getId(), producaoLattes.getTipo().getId(), producaoLattes.getSubtipo().getId(), producaoLattes.getProducao().getNome(), true);
		
		if(ValidatorUtil.isNotEmpty(associacoesProducaoAtivas)){
			for(AssociacaoProducao a : associacoesProducaoAtivas){
				producoesSemelhantesAssociadas.add(a);
				
				if(producoesSemelhantes.contains(a.getProducao()))
					producoesSemelhantes.remove(a.getProducao());
			}
		}
	}
	
	public void visualizarHistoricoProducao() throws Exception {
		Long idProducaoLattes = getParameterLong("idProducaoLattes");
		
		historico = new HistoricoProducaoView();
		historico.inicializa();
		
		Producao producao = null;
		for(ProducaoLattes p : producoesLattes)
			if(p.getProducao().getIdProducaoLattes() == idProducaoLattes)
				producao = p.getProducao();
		
		historico.setAssociacoes(getDao(AssociacaoProducaoDao.class).findAssociacaoProducao(producao.getAno(), 
									getProgramaAtual().getId(),
									producao.getTipo().getId(), 
									producao.getSubtipo().getId(), producao.getNome(), false));
		
		for(AutorProducao a : producao.getAutores()){
			if(a.getPessoa() != null) {
				historico.getNomes().add(a.getPessoa().getNmPessoa());
				if(ValidatorUtil.isNotEmpty(a.getPessoa().getAbreviatura()))
					historico.getAbreviaturas().add(a.getPessoa().getAbreviatura().getNmAbreviadoAbnt());
			}
			else if(ValidatorUtil.isNotEmpty(a.getNomeAutor())){
				historico.getNomes().add(a.getNomeAutor());
			}
		}
		
		historico.setAssociacoesPessoa(getDao(AssociacaoPessoaDao.class).findAssociacaoPessoa(getProgramaAtual().getId(), historico.getNomes(), historico.getAbreviaturas(), null));
		
		for(String nome : historico.getNomes()){
			List<HistoricoAssociacaoPessoa> aux = new ArrayList<>();
			for(AssociacaoPessoa a : historico.getAssociacoesPessoa()){
				if(nome.equals(a.getNomeAbreviatura())){
					for(HistoricoAssociacaoPessoa h : a.getHistorico()){
						if(!aux.contains(h))
							aux.add(h);
					}
				}
			}
			historico.getMapaAssociacoesAutores().put(nome, aux);
		}
		
		for(AssociacaoProducao a : historico.getAssociacoes())
			a.getHistorico().size();
		
		for(AssociacaoPessoa a : historico.getAssociacoesPessoa())
			a.getHistorico().size();
	}
	
	public RelacionamentoPessoaDto getRelacionamentoExistenteAutor(AutorProducao a) throws DAOException, ConfiguracaoAmbienteException{
		List<RelacionamentoPessoaDto> pessoasSemelhante = new ArrayList<RelacionamentoPessoaDto>();
		if (ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.CONSULTA_LATTES_OTIMIZADA)) {
				pessoasSemelhante = getDao(PessoaSemelhanteDao.class).findPessoasSemelhantes(
											ValidatorUtil.isEmpty(a.getPessoa().getNmPessoa()) ? "" : a.getPessoa().getNmPessoa(),
											a.getPessoa().getIdentificadorRegistrado() != null ? a.getPessoa().getIdentificadorRegistrado().getNumeroIdentificadorRegistrado() : null,
													a.getPessoa().getAbreviatura() != null ? a.getPessoa().getAbreviatura().getNmAbreviadoAbnt() : null,
															true,
															0,
															true, 
															getProgramaAtual().getId(),
															null, 
															getIesAtual().getId(),
															ano,
															getLimitacaoConsulta());
		} else {
			pessoasSemelhante = getDao(PessoaSemelhanteDao_OLD.class).findPessoasSemelhantes(
					ValidatorUtil.isEmpty(a.getPessoa().getNmPessoa()) ? "" : a.getPessoa().getNmPessoa(),
					a.getPessoa().getIdentificadorRegistrado() != null ? a.getPessoa().getIdentificadorRegistrado().getNumeroIdentificadorRegistrado() : null,
							a.getPessoa().getAbreviatura() != null ? a.getPessoa().getAbreviatura().getNmAbreviadoAbnt() : null,
									true,
									0,
									true, 
									getProgramaAtual().getId(),
									null, 
									getIesAtual().getId(),
									ano,
									getLimitacaoConsulta());
		}

		if(ValidatorUtil.isNotEmpty(pessoasSemelhante) && pessoasSemelhante.size() == 1)
			return pessoasSemelhante.get(0);
		
		return null;
	}
	
	public String preAlterarImportacao(ProducaoLattes producao) throws DAOException, NegocioException{
		checkTransacao(TRANSACAO);
		
		iniciarOperacao();
		
		producaoLattes = new ProducaoLattes();
		producaoLattes = producao;
		trabalhoVinculado = new TrabalhoConclusao();
		trabalhoVinculado.setProducao(new Producao());
		
		int qtdAutoresAssociados = 0;
		
		autoresAssociados = identificadorAssociacaoAutores.identificar(producaoLattes, obj, getProgramaAtual().getId(), getIesAtual().getId());
		
		identificarProducoesSemelhantes();
		
		for(ProducaoLattes p : producoesLattesPendentes)
			p.getProducao().setSelecionada(false);
		
		for(ProducaoLattes p : producoesLattesImportadas)
			p.getProducao().setSelecionada(false);
		
		producaoLattes.getProducao().setSelecionada(true);
		
		autoresProdLattes = new ArrayList<AutorProducaoLattes>();
		autorProdLattes = new AutorProducaoLattes();
		mapPessoasSemelhante = new HashMap<Long, List<RelacionamentoPessoaDto>>();

		for(AutorProducaoLattes a: producaoLattes.getAutoresLattes()){
			a.getAutor().setSelecionado(false);
			
			if(ValidatorUtil.isEmpty(a.getAutor().getPais()))
				a.getAutor().setPais(new Pais(Pais.PAIS_BRASIL));
			
			if(ValidatorUtil.isEmpty(a.getAutor().getAreaConhecimento()))
				a.getAutor().setAreaConhecimento(new AreaConhecimento());
			
			if(ValidatorUtil.isEmpty(a.getAutor().getNaturezaAtuacao()))
				a.getAutor().setNaturezaAtuacao(new NaturezaAtuacao());
			
			if(ValidatorUtil.isNotEmpty(a.getAutor().getRelacionamento())) {
				String categoria = getCategoria(a.getAutor().getRelacionamento(), producao.getAno());
				a.getPessoa().setCategoria(categoria);
			}
			
			if(a.isAssociado())
				qtdAutoresAssociados++;
			
			autoresProdLattes.add(a);
		}
		
		inserirDocenteSeNaoVeioNoXML();
		
		producaoLattes.getProducao().setTrabalhosRemovidos(new ArrayList<TrabalhoConclusaoProducao>());
		producaoLattes.getProducao().setTrabalhosAssociados(new ArrayList<TrabalhoConclusaoProducao>());

		if(autoresProdLattes.isEmpty()){
			addMensagemErro("Não é possivel realizar a importação, pois não foram encontrados autores para esta produção no Currículos Lattes.");
			return null;
		}
		
		setConfigCadastroAutores(qtdAutoresAssociados);
		
		return redirect(FORM_IMPORTAR_PRODUCAO);
	}

	private void setConfigCadastroAutores(int qtdAutoresAssociados) {
		if(producaoLattes.getAutoresLattes().size() == 1) 
			cadastroAutores = CADASTRAR_APENAS_AUTOR_RESPONSAVEL;
		else if(qtdAutoresAssociados == producaoLattes.getAutoresLattes().size())
			cadastroAutores = CADASTRAR_TODOS_AUTORES;
		else if(qtdAutoresAssociados > 1 && qtdAutoresAssociados != producaoLattes.getAutoresLattes().size())
			cadastroAutores = CADASTRAR_PARCIALMENTE_AUTORES;
		else
			cadastroAutores = CADASTRAR_APENAS_AUTOR_RESPONSAVEL;
	}
	
	/**
	 * Método responsável pela adição de Docente  
	 * 
	 * @throws DAOException
	 */
	private void inserirDocenteSeNaoVeioNoXML() throws DAOException {
		if(!producaoLattes.isJaImportada()){
			for(AutorProducaoLattes autorProdLattes : autoresProdLattes) {
				RelacionamentoPessoaDto dto = getRelacionamentoExistenteAutor(autorProdLattes.getAutor());
				RelacionamentoPessoa relPessoa = null;
				
				if(dto != null)
					relPessoa = dto.dtoToDominio();
				
				if(ValidatorUtil.isEmpty(relPessoa)){
					String nomeAutorProducao = LattesUtil.getNomeFormatado(autorProdLattes.getPessoa().getNmPessoa()).toUpperCase().trim();
					String nomeAutorLattes = LattesUtil.getNomeFormatado(obj.getPessoa().getNmPessoa()).toUpperCase().trim();
					
					if(nomeAutorProducao.equals(nomeAutorLattes)){
						AutorProducao autor = getDao(AutorProducaoDao.class).findByPessoa(curriculo.getIdPessoa());
						if(ValidatorUtil.isNotEmpty(autor))
							relPessoa = getGenericDao().findByPrimaryKey(autor.getRelacionamento());
					}
				}
				
				if(ValidatorUtil.isNotEmpty(relPessoa) && obj.getPessoa().getId() == relPessoa.getPessoa().getId()){
					String abreviaturaDocente = ValidatorUtil.isNotEmpty(obj.getPessoa().getAbreviatura()) ? obj.getPessoa().getAbreviatura().getNmAbreviadoAbnt() : "";
					abreviaturaDocente = abreviaturaDocente == null ? "" : StringUtil.toAscii(abreviaturaDocente).toUpperCase().trim();
					
					String abreviaturaLattes = null;
					if(relPessoa.getPessoa() != null && relPessoa.getPessoa().getAbreviatura() != null && relPessoa.getPessoa().getAbreviatura().getNmAbreviadoAbnt() != null)
						abreviaturaLattes = StringUtil.toAscii(relPessoa.getPessoa().getAbreviatura().getNmAbreviadoAbnt()).toUpperCase().trim();
					
					String nomeDocente = StringUtil.toAscii(obj.getPessoa().getNmPessoa()).toUpperCase().trim();
					String nomeDocenteLattes = null;
					if(relPessoa.getPessoa() != null && relPessoa.getPessoa().getNmPessoa() != null)
						nomeDocenteLattes = StringUtil.toAscii(relPessoa.getPessoa().getNmPessoa()).toUpperCase().trim();
					
					Long idPessoaLattes = ValidatorUtil.isNotEmpty(relPessoa.getPessoa()) ? relPessoa.getPessoaFisica().getId() : 0;
					Long idPessoaDocente = obj.getPessoa().getId();
					
					if(idPessoaLattes.equals(idPessoaDocente) || (abreviaturaLattes != null && abreviaturaDocente.equals(abreviaturaLattes)) || (nomeDocenteLattes != null && nomeDocente.equals(nomeDocenteLattes))){
						Docente d = getGenericDao().findByPrimaryKey(obj);
						
						autorProdLattes.getAutor().setRelacionamento(d.getRelacionamentoPessoa().clone());
						
						PessoaFisica pFisica = CloneUtil.clone(getGenericDao().findByPrimaryKey(PessoaFisica.class, d.getPessoa().getId()));
						autorProdLattes.setPessoa(pFisica);
						autorProdLattes.getAutor().setPessoaFisica(pFisica);
						autorProdLattes.getPessoa().setCategoria(getCategoria(d.getRelacionamentoPessoa(), producaoLattes.getAno()));
						
						IdentificadorRegistrado ident = CloneUtil.clone(obj.getPessoa().getIdentificadorRegistrado());
						autorProdLattes.getPessoa().setIdentificadorRegistrado(ident);
						autorProdLattes.getAutor().getPessoaFisica().setIdentificadorRegistrado(ident);
						
						autorProdLattes.getPessoa().setAbreviatura(getDao(NomeAbntDao.class).findProjetadoByPessoaFisica(d.getPessoa().getId(), true));
						
						autorProdLattes.setAssociado(true);
						autorProdLattes.setPessoaForaPrograma(false);
						autorProdLattes.setCriarSemRelacionamento(false);
						
						break;
					}
				}
			}
		}
	}
	
	public String associarProducoes() throws DAOException, NegocioException{
		boolean existeProducaoSelecionada = false;
		for(Producao p : producoesSemelhantes){
			if(p.isSelecionada()){
				existeProducaoSelecionada = true;
				break;
			}
		}
		
		if(!existeProducaoSelecionada){
			addMensagemErro("É necessário selecionar pelo menos uma produção semelhante para realizar uma associação.");
			return null;
		}
		
		List<Producao> index = new ArrayList<Producao>(producoesSemelhantes);
		for(Producao p : index){
			if(p.isSelecionada()){
				p.setSelecionada(false);
				
				AssociacaoProducao associacao = new AssociacaoProducao();
				associacao.setProducao(p);
				associacao.setTipoProducaoLattes(p.getTipo());
				associacao.setSubTipoProducaoLattes(p.getSubtipo());
				associacao.setTituloProducaoLattes(p.getNome());
				associacao.setAno(p.getAno());
				associacao.setDhCadastro(new Date());
				
				producoesSemelhantesAssociadas.add(associacao);
				producoesSemelhantes.remove(p);
			}
		}
		
		addMensagemInformacao("Produção(ões) semelhante(s) associada(s) com sucesso.");
		
		return redirect(FORM_IMPORTAR_PRODUCAO);
	}
	
	public String desassociarProducao(AssociacaoProducao associacao) throws DAOException, NegocioException{
		producoesSemelhantesAssociadas.remove(associacao);
		
		if(ValidatorUtil.isNotEmpty(associacao))
			producoesSemelhantesDesassociadas.add(associacao);
		
		if(!producoesSemelhantes.contains(associacao.getProducao()))
			producoesSemelhantes.add(associacao.getProducao());
		
		addMensagemInformacao("Produção desassociada com sucesso.");
		
		return redirect(FORM_IMPORTAR_PRODUCAO);
	}
	
	public String voltarParaProducoes() throws DAOException, NegocioException{
		return redirect(LISTA_PRODUCAO);
	}
	
	public String associarAutorPrograma(RelacionamentoPessoaDto rel) throws DAOException{
		RelacionamentoPessoa relPessoaFisica = rel.dtoToDominio();
		return associarAutor(relPessoaFisica, getProgramaAtual().getId(), false);
	}
	
	public String associarAutorForaPrograma(PessoaForaPrograma pessoaForaPrograma) throws DAOException{
		
		if (pessoaForaPrograma.getPrograma().getId() == getProgramaAtual().getId()) {
			return associarAutorPrograma(RelacionamentoPessoaDto.dominioToDto(pessoaForaPrograma.getRelacionamento()));
		} else {
			participanteMBean.iniciarConversacao();
			
			String saida = participanteMBean.iniciaCadastro(this);
			
			TipoParticipacaoParticipanteExterno participacao = new TipoParticipacaoParticipanteExterno();
			participacao.setTipoParticipacao(getGenericDao().findByPrimaryKey(TipoParticipacao.class, TipoParticipacao.COAUTOR));
			participacao.setDataInicio(producaoLattes.getProducao().getDataProducao());
			
			participanteMBean.setDisabledTipoParticipacao(true);
			participanteMBean.setRenderCadastroSemIdentificador(false);
			participanteMBean.getObj().setTiposParticipacao(new ArrayList<TipoParticipacaoParticipanteExterno>());
			participanteMBean.getObj().getTiposParticipacao().add(participacao);
			participanteMBean.getObj().setRelacionamentoPessoa(new RelacionamentoPessoa());
			participanteMBean.getObj().getRelacionamentoPessoa().setSubPapel(new PapelPessoa());
			participanteMBean.getObj().getRelacionamentoPessoa().getSubPapel().setPessoa(pessoaForaPrograma.getPessoa());
			
			participanteMBean.getComponenteCadastroPessoas().setIdentificadorRegistrado(pessoaForaPrograma.getIdentificador());
			
			participanteMBean.atualizarValoresPessoa(null);
			
			if (ValidatorUtil.isNotEmpty(pessoaForaPrograma.getIes())) {
				participanteMBean.setIesVinculo(CloneUtil.clone(pessoaForaPrograma.getIes()));
				participanteMBean.setVinculadoIes(true);
			}
			
//			TituloPessoaFisica titulo = getDao(TituloPessoaFisicaDao.class)
//					.findTituloMaisRecenteByPessoa(pessoaForaPrograma.getPessoa().getId());
//			
//			if (ValidatorUtil.isNotEmpty(titulo)) {
//				participanteMBean.setTituloPessoaFisica(titulo);
//				participanteMBean.getTituloPessoaFisica().setDataFimTitulo(CalendarUtil.descartarHoras(titulo.getDataFimTitulo()));
//				
//				participanteMBean.setTituladoIesPrograma((titulo.getInstituicaoEnsino().getId() == getProgramaIesAtual().getInstituicaoEnsino().getId()));
//				participanteMBean.getArvoreAreaAvaliacao().setAreaSelecionada(titulo.getAreaConhecimento() != null ? titulo.getAreaConhecimento() : new AreaConhecimento());
//				participanteMBean.setAnoTitulo(String.valueOf(CalendarUtil.getAno(titulo.getDataFimTitulo())));
//			}
			
			return saida;	
		}
				
	}
	
	public String vincularParticipante(PessoaForaPrograma pessoaForaPrograma) throws DAOException, NegocioException {
		
		ParticipanteProgramaIes part = getDao(ParticipanteExternoDao.class).findByPessoaPrograma(pessoaForaPrograma.getPessoa().getId(), getProgramaAtual().getId());
		
		if(ValidatorUtil.isEmpty(part) || pessoaForaPrograma.getPrograma().getId() != getProgramaAtual().getId()) {
			addMensagemErro("Não foi encontrado um participante para vinculação no programa.");
			return "";
		}
		
		TipoParticipacao tipoPart = getGenericDao().findByPrimaryKey(TipoParticipacao.class, TipoParticipacao.COAUTOR);
		processadorParticipante.vinculacao(part, CalendarUtil.criarData("01/01/" +ano ), tipoPart);
		
		return associarAutorPrograma(RelacionamentoPessoaDto.dominioToDto(pessoaForaPrograma.getRelacionamento()));
		
	}
	
	/**
	 * Associa um autor a uma pessoa física, (pessoa da base sucupira)
	 * 
	 * @param pessoaFisica
	 * @throws DAOException 
	 * @throws NumberFormatException 
	 */
	public String associarAutor(RelacionamentoPessoa relPessoaFisica, Long idPrograma, boolean pessoaFora) throws DAOException{
		AutorProducaoLattes autor = null;
		String nome = "", abreviatura = "";
		Long cnpq = null;
		
		if(pessoaFora)
			relPessoaFisica = getRelacionamentoParticipanteExternoPessoa(relPessoaFisica);
		
		String categoria = getCategoria(relPessoaFisica, null);
		
		for(AutorProducaoLattes a : autoresProdLattes){
			if(a.getAutor().getNumeroOrdemLattes() == autorProdLattes.getAutor().getNumeroOrdemLattes()){
				nome = a.getNome();
				
				abreviatura = a.getAbreviatura();
				
				if(ValidatorUtil.isNotEmpty(a.getCodigoLattes()))
					cnpq = Long.parseLong(a.getCodigoLattes());
				
				relPessoaFisica = getGenericDao().findByPrimaryKey(relPessoaFisica);
				
				a.setPessoa(relPessoaFisica.getPessoaFisica());
				a.getAutor().setRelacionamento(relPessoaFisica);
				a.getPessoa().setCategoria(categoria);
				a.setAssociado(true);
				a.setCriarSemRelacionamento(false);
				a.setPessoaForaPrograma(pessoaFora);
				autor = a;
				
				break;
			}
		}
		
		if(autor.getAutor() != null)
			processador.associarPessoa(autor.getPessoa().getId(), nome, abreviatura, cnpq, relPessoaFisica.getId(), idPrograma);
		
		AssociacaoPessoa a = new AssociacaoPessoa();
		
		if(autor != null && autor.getPessoa() != null && autor.getPessoa().getId() > 0)
			a = getDao(AssociacaoPessoaDao.class).findByIdDados(autor.getPessoa().getId(), nome, abreviatura, cnpq, obj.getPrograma().getId());
		
		if(a == null || a.getId() == 0){
			if(relPessoaFisica != null && relPessoaFisica.getPessoa() != null){
				a.setPessoa(relPessoaFisica.getPessoa());
				
				if(relPessoaFisica.getPessoa().getNmPessoa() == null || !relPessoaFisica.getPessoa().getNmPessoa().equals(nome)){
					autor.setPessoa((PessoaFisica) getGenericDao().findByPrimaryKey(relPessoaFisica.getPessoa()));
					autor.getPessoa().setNmPessoa(nome);
					autor.getPessoa().setAbreviatura(new NomeAbnt());
					autor.getPessoa().getAbreviatura().setNmAbreviadoAbnt(abreviatura);
					autor.getPessoa().setCategoria(categoria);
				}
			}
			
			if(ValidatorUtil.isNotEmpty(nome))
				a.setNomeAbreviatura(nome);
			else
				a.setNomeAbreviatura(abreviatura);
			
			if(cnpq != null)
				a.setNumCNPQ(cnpq);
			
			if(LattesUtil.isNomeCompleto(a.getNomeAbreviatura()))
				a.setTipoDicionario(AssociacaoPessoa.DICIONARIO_NOME);
			else
				a.setTipoDicionario(AssociacaoPessoa.DICIONARIO_ABREVIATURA);
		} else {
			autor.setPessoa((PessoaFisica) getGenericDao().findByPrimaryKey(a.getPessoa()));
			autor.getAutor().setPessoa(autor.getPessoa());
			autor.getPessoa().setCategoria(categoria);
			
			if(cnpq != null)
				autor.getPessoa().setNrCNPQLattes(cnpq.toString());
		}
		
		autoresAssociados.add(a);
		
		return redirect(FORM_IMPORTAR_PRODUCAO);
	}
	
	/**
	 * Método responsável por desassociar um autor de uma produção selecionada
	 * 
	 * @param id
	 * @return
	 * @throws DAOException 
	 */
	public String desassociarAutor(Long id) throws DAOException{
		Long idPessoa = (long) 0;
		String nome = "";
		String abreviatura = "";
		Long cnpq = null;
		
		AutorProducaoLattes autor = new AutorProducaoLattes();
		
		for(AutorProducaoLattes a : autoresProdLattes){
			if(a.getPessoa() != null){
				if(a.getNumeroOrdem() == id){
					
					if(a.getPessoa() != null && a.getPessoa().getId() > 0)
						idPessoa = a.getPessoa().getId();
					else if (a.getPessoa() != null)
						idPessoa = a.getPessoa().getId();
					
					if(LattesUtil.isNomeCompleto(a.getNome()))
						nome = a.getNome();
					else
						abreviatura = a.getNome();
					
					if(ValidatorUtil.isNotEmpty(a.getAbreviatura()))
						abreviatura = a.getAbreviatura();
					
					if(ValidatorUtil.isNotEmpty(a.getCodigoLattes()))
						cnpq = Long.parseLong(a.getCodigoLattes());
					
					autor = CloneUtil.clone(a);							
									
					a.setPessoa(new PessoaFisica());
					a.setAssociado(false);
					a.setCriarSemRelacionamento(false);
					
					break;
				}
			}
		}
		
		AssociacaoPessoa a = null;
		
		if(idPessoa != null && idPessoa != 0){
			a = getDao(AssociacaoPessoaDao.class).findByIdDados(idPessoa, nome, abreviatura, cnpq, obj.getPrograma().getId());
			if(a == null)
				a = getDao(AssociacaoPessoaDao.class).findByIdDados(idPessoa, nome, abreviatura, null, obj.getPrograma().getId());
		}
		
		if(idPessoa == 0){
			for(ProducaoLattes p : producoesLattesPendentes){
				for(AutorProducaoLattes ar: p.getAutoresLattes()){
					if ((ValidatorUtil.isNotEmpty(ar.getCodigoLattes()) && ValidatorUtil.isNotEmpty(autor.getCodigoLattes()) && Long.parseLong(ar.getCodigoLattes()) == Long.parseLong(autor.getCodigoLattes()))
						|| (LattesUtil.getNomeFormatado(ar.getNome()).equals(LattesUtil.getNomeFormatado(autor.getNome())))
						|| (LattesUtil.getAbreviaturaFormatada(ar.getAbreviatura()).equals(LattesUtil.getAbreviaturaFormatada(autor.getAbreviatura())))){
						
						ar.setAssociado(false);
						break;
					}
				}
			}
				
			for(AssociacaoPessoa ass : autoresAssociados){
				if (ass.getId() == 0){
					if ((ValidatorUtil.isNotEmpty(ass.getNumCNPQ()) && ValidatorUtil.isNotEmpty(autor.getCodigoLattes()) && ass.getNumCNPQ() == Long.parseLong(autor.getCodigoLattes()))
						|| (ass.getNomeAbreviatura().equals(LattesUtil.getNomeFormatado(autor.getNome())) && ass.getTipoDicionario() == AssociacaoPessoa.DICIONARIO_NOME)
						|| (ass.getNomeAbreviatura().equals(LattesUtil.getAbreviaturaFormatada(autor.getAbreviatura())) && ass.getTipoDicionario() == AssociacaoPessoa.DICIONARIO_ABREVIATURA)){
						
						autoresAssociados.remove(ass);
						break;
					}
				}
			}
		}
		
		if(a != null) {
			for (AssociacaoPessoa ass : autoresAssociados){
				if (a.getId() == ass.getId()){
					autoresAssociados.remove(ass);
					break;
				}
			}
			processador.removerAssociacaoPessoa(a);
		}
		
		return redirect(FORM_IMPORTAR_PRODUCAO);
	}
	
	private RelacionamentoPessoa getRelacionamentoParticipanteExternoPessoa(RelacionamentoPessoa relPessoaFisica) throws DAOException{
		return processador.saveParticipanteExterno(getProgramaIesAtual(), producaoLattes.getProducao().getDataProducao(), relPessoaFisica.getPessoa());
	}
	
	public void setInfoAutorByParticipanteExterno(PessoaFisica pessoa, RelacionamentoPessoa relacionamento, boolean associado, boolean criarSemRelacionamento){
		if(autorProdLattes != null){
			autorProdLattes.setPessoa(pessoa);
			autorProdLattes.getPessoa().setCategoria("Participante Externo");
			autorProdLattes.getAutor().setPessoaFisica(pessoa);
			autorProdLattes.getAutor().getPessoaFisica().setCategoria("Participante Externo");
			autorProdLattes.setAssociado(associado);
			autorProdLattes.setCriarSemRelacionamento(criarSemRelacionamento);
			autorProdLattes.getAutor().setRelacionamento(relacionamento);
			autorProdLattes.getAutor().getRelacionamento().setTipoRelacionamento(new TipoRelacionamentoPessoa(relacionamento.getTipoRelacionamento().getId()));
		}
	}
	
	
	/**
	 * Seleciona um autor e recupera as pessoas semelhantes a ela, vindas da base sucupira
	 * 
	 * @param autor
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 */
	public String selecionarAutor(AutorProducaoLattes autor) throws DAOException, ConfiguracaoAmbienteException{
		arvore.reset();
		
		resetConsultaPessoaFora();
		
		buscarNomeExato = true;
		
		ListaMensagens lista = new ListaMensagens();
		int totalAssociados = 0;
		for(AutorProducaoLattes a : autoresProdLattes){
			if(a.isAssociado())
				totalAssociados++;
		}
		
		if(totalAssociados > 0 && cadastroAutores == CADASTRAR_APENAS_AUTOR_RESPONSAVEL)
			lista.addErro("Com a opção selecionada só é possível inserir o autor principal.");
		
		if(!lista.isEmpty()) {
			addMensagens(lista);
			return null;
		}
		
		Date dataExecucao = new Date();
		long timestamp = 0l;
		long tempoEmSegundos = 0l;
		
		String url = getUrlAtual();
		
		for(AutorProducaoLattes a : autoresProdLattes){
			if(a.getAutor().getNumeroOrdemLattes() == autor.getAutor().getNumeroOrdemLattes()){
				autorProdLattes = a;
				if(!mapPessoasSemelhante.containsKey(a.getAutor().getNumeroOrdemLattes()) || mapPessoasSemelhante.get(a.getAutor().getNumeroOrdemLattes()).isEmpty()){
					if(ValidatorUtil.isNotEmpty(a.getPessoa())) {
						if (ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.CONSULTA_LATTES_OTIMIZADA)) {
							timestamp = System.currentTimeMillis();
							pessoasSemelhante = getDao(PessoaSemelhanteDao.class).findPessoasSemelhantes(
									a.getPessoa().getNmPessoa(),
									a.getPessoa().getIdentificadorRegistrado() != null ? a.getPessoa().getIdentificadorRegistrado().getNumeroIdentificadorRegistrado() : null,
									a.getPessoa().getAbreviatura() != null ? a.getPessoa().getAbreviatura().getNmAbreviadoAbnt() : null,
									buscarNomeExato,
									0,
									true, 
									getProgramaAtual().getId(),
									null, 
									getIesAtual().getId(),
									ano,
									getLimitacaoConsulta());
						} else {
							timestamp = System.currentTimeMillis();
							pessoasSemelhante = getDao(PessoaSemelhanteDao_OLD.class).findPessoasSemelhantes(
									a.getPessoa().getNmPessoa(),
									a.getPessoa().getIdentificadorRegistrado() != null ? a.getPessoa().getIdentificadorRegistrado().getNumeroIdentificadorRegistrado() : null,
									a.getPessoa().getAbreviatura() != null ? a.getPessoa().getAbreviatura().getNmAbreviadoAbnt() : null,
									buscarNomeExato,
									0,
									true, 
									getProgramaAtual().getId(),
									null, 
									getIesAtual().getId(),
									ano,
									getLimitacaoConsulta());
						}
					} else {
						if (ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.CONSULTA_LATTES_OTIMIZADA)) {
							timestamp = System.currentTimeMillis();
							pessoasSemelhante = getDao(PessoaSemelhanteDao.class).findPessoasSemelhantes(
									a.getNome(),
									a.getIdentificadorRegistrado(),
									a.getAbreviatura(),
									false,
									0,
									true, 
									getProgramaAtual().getId(),
									null, 
									getIesAtual().getId(),
									ano,
									getLimitacaoConsulta());
						} else {
							timestamp = System.currentTimeMillis();
							pessoasSemelhante = getDao(PessoaSemelhanteDao_OLD.class).findPessoasSemelhantes(
									a.getNome(),
									a.getIdentificadorRegistrado(),
									a.getAbreviatura(),
									false,
									0,
									true, 
									getProgramaAtual().getId(),
									null, 
									getIesAtual().getId(),
									ano,
									getLimitacaoConsulta());
						}
					}
					

					if(ParametroHelper.getInstance().getParametro(ParametrosGerais.HABILITAR_GRAVACAO_TEMPO_DE_CONSULTA_LATTES).equals("true")) {					
						tempoEmSegundos = (System.currentTimeMillis() - timestamp) / 1000;
						processadorTempoOperacao.registrarTempoOperacao(url, getUsuarioLogado().getPessoaFisica().getId(), tempoEmSegundos, dataExecucao);						
					}
					
					mapPessoasSemelhante.put(a.getAutor().getNumeroOrdemLattes(), pessoasSemelhante);
				}
			}
		}
		
		return iniciarConsultaPessoas();
	}
	/**
	 * Método usado para inicializar as variáveis para busca
	 */
	private String iniciarConsultaPessoas(){
		resetConsultaPessoaFora();
		
		if(ValidatorUtil.isEmpty(autorProdLattes.getAutor().getNaturezaAtuacao()))
			autorProdLattes.getAutor().setNaturezaAtuacao(new NaturezaAtuacao());
		
		return redirect(BUSCA_PESSOAS);
	}
	
	/**
	 * Valida os filtros da busca de pessoas fora do programa
	 * @return
	 */
	private boolean validateConsultaPessoas() {
		ListaMensagens lista = new ListaMensagens();
		
		if(idCategoriaPessoa <= 0)
			lista.addErro("Categoria: Campo de preenchimento obrigatório.");
		
		if(ValidatorUtil.isEmpty(nomeCpfFora))
			lista.addErro("Nome: Campo de preenchimento obrigatório.");
		else if(nomeCpfFora.length() < 3) 
			lista.addErro("Nome: É necessário inserir no mínimo 3 caracteres.");
		
		if(checkInstituicao)
			ValidatorUtil.validateRequiredFiltroBusca(instituicaoEnsino, "Instituição de Ensino", lista);
		
		if(checkPrograma)
			ValidatorUtil.validateRequiredFiltroBusca(nomePrograma, "Programa", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Método que busca as pessoas fora do programa, dado o nome ou cpf.
	 * 
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 */
	public String consultarPessoas() throws DAOException, ConfiguracaoAmbienteException {
		if(!validateConsultaPessoas())
			return null;

		long idIesConsulta = 0;
		String nomeProgramaConsulta = null;
		long idProgramaAtual = getProgramaAtual().getId();
		existeParticipanteDesvinculado = false;
		
		if(checkInstituicao)
			idIesConsulta = instituicaoEnsino.getId();
		
		if(checkPrograma)
			nomeProgramaConsulta = nomePrograma;
		
		List<Long> idsPessoa = null;
		
		Date dataExecucao = new Date();
		long timestamp = 0l;
		long tempoEmSegundos = 0l;
		
		final String url = getUrlAtual();
		
		String[] nomes = nomeCpfFora.split(" ");
		
		if(!buscarNomeExato &&  nomes!=null && nomes.length >= 1){
			timestamp = System.currentTimeMillis();
			
			if (ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.CONSULTA_LATTES_OTIMIZADA))
				idsPessoa = getDao(PessoasSemelhantesForaDao.class).getIdsPessoasSemelhantes(nomeCpfFora, nomeCpfFora, null, ano, idIesConsulta, idCategoriaPessoa, nomeProgramaConsulta, false, idCategoriaPessoa == TipoPapelPessoa.TIPO_PAPEL_PARTICIPANTE_EXTERNO ? idProgramaAtual : 0l);
			else
				idsPessoa = getDao(PessoasSemelhantesForaDao_OLD.class).getIdsPessoasSemelhantes(nomeCpfFora, nomeCpfFora, null, ano, idIesConsulta, idCategoriaPessoa, nomeProgramaConsulta, false);
		
			if(ValidatorUtil.isEmpty(idsPessoa)){

				if(ParametroHelper.getInstance().getParametro(ParametrosGerais.HABILITAR_GRAVACAO_TEMPO_DE_CONSULTA_LATTES).equals("true")) {					
					tempoEmSegundos = (System.currentTimeMillis() - timestamp) / 1000;
					processadorTempoOperacao.registrarTempoOperacao(url, getUsuarioLogado().getPessoaFisica().getId(), tempoEmSegundos, dataExecucao);
				}
				
				pessoasForaPrograma = new ArrayList<PessoaForaPrograma>();
				addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
				return null;
			}
		}
		
		if (ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.CONSULTA_LATTES_OTIMIZADA)) {
			if(timestamp == 0)
				timestamp = System.currentTimeMillis();
				
			pessoasForaPrograma = getDao(PessoasSemelhantesForaDao.class).findPessoasSemelhantes(
										nomeCpfFora, nomeCpfFora, nomeCpfFora, buscarNomeExato, idCategoriaPessoa, 
										nomeProgramaConsulta, idIesConsulta, ano, idsPessoa, idCategoriaPessoa == TipoPapelPessoa.TIPO_PAPEL_PARTICIPANTE_EXTERNO ? idProgramaAtual : 0l, getLimitacaoConsulta()
									);
		} else {
			if(timestamp == 0)
				timestamp = System.currentTimeMillis();
			
			pessoasForaPrograma = getDao(PessoasSemelhantesForaDao_OLD.class).findPessoasSemelhantes(
										nomeCpfFora, nomeCpfFora, nomeCpfFora, buscarNomeExato, idCategoriaPessoa, 
										nomeProgramaConsulta, idIesConsulta, ano, idsPessoa, idProgramaAtual, getLimitacaoConsulta()
									);
		}
			
		if(ParametroHelper.getInstance().getParametro(ParametrosGerais.HABILITAR_GRAVACAO_TEMPO_DE_CONSULTA_LATTES).equals("true")) {			
			tempoEmSegundos = (System.currentTimeMillis() - timestamp) / 1000;
			processadorTempoOperacao.registrarTempoOperacao(url, getUsuarioLogado().getPessoaFisica().getId(), tempoEmSegundos, dataExecucao);
		}
		
		if(ValidatorUtil.isEmpty(pessoasForaPrograma)){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		if(idCategoriaPessoa == TipoPapelPessoa.TIPO_PAPEL_PARTICIPANTE_EXTERNO)
			setConfigAutorParticipante(idProgramaAtual);
		
		if(getLimitacaoConsulta().getQuantidadeTotalRegistro() > getLimitacaoConsulta().getLimiteMaximoConsulta())
			addMensagemAviso("Por questão de desempenho, esta consulta limitou o número de registros retornados. " +
							 "Caso a busca não retorne o resultado desejado, favor inserir mais informações." );
		
		return BUSCA_PESSOAS;
	}

	private String getUrlAtual() {
		FacesContext fc = FacesContext.getCurrentInstance();
		HttpServletRequest request = (HttpServletRequest) fc.getExternalContext().getRequest();
		final String url = request .getRequestURI();
		return url;
	}

	private void setConfigAutorParticipante(long idProgramaAtual) {
		List<PessoaForaPrograma> participantesPpg = new ArrayList<>();
		List<PessoaForaPrograma> participantesForaPpg = new ArrayList<>();
		
		for(PessoaForaPrograma p : pessoasForaPrograma) {
			if(p.getPrograma().getId() == idProgramaAtual) {
				ParticipanteProgramaIes part = getDao(ParticipanteExternoDao.class).findByPessoaPrograma(p.getPessoa().getId(), getProgramaAtual().getId());
				for(TipoParticipacaoParticipanteExterno tpp : part.getTiposParticipacao()) {
					if(tpp.getDataFim() != null) {
						p.setExibirBtnVinculo(true);
						existeParticipanteDesvinculado = true;
						break;
					}
				}
				
				if(p.isExibirBtnVinculo())
					participantesPpg.add(p);
				else 
					participantesForaPpg.add(p);
			} else 
				participantesForaPpg.add(p);
		}
		
		if(existeParticipanteDesvinculado && !participantesPpg.isEmpty()) {
			pessoasForaPrograma.clear();
			pessoasForaPrograma.addAll(participantesPpg);
			pessoasForaPrograma.addAll(participantesForaPpg);
		}
	}
	
	/**
	 * Retorna as produções em que o autor participa
	 * 
	 * @return
	 */
	public List<ProducaoLattes> getProducoesAutorSelecionado(){
		List<ProducaoLattes> retorno = new ArrayList<ProducaoLattes>();
		
		if(autorProdLattes != null && ValidatorUtil.isNotEmpty(autorProdLattes.getCodigoLattes())){
			for(ProducaoLattes p : producoesLattesPendentes){
				for(AutorProducaoLattes a : p.getAutoresLattes()){
					if(ValidatorUtil.isNotEmpty(a.getCodigoLattes()) && a.getCodigoLattes().equals(autorProdLattes.getCodigoLattes())){
						retorno.add(p);
						break;
					}
				}
			}
		}
		
		return retorno;
	}
	
	/**
	 * Retorna as pessoas semelhantes ao autor selecionado
	 * 
	 * @return
	 */
	public List<RelacionamentoPessoaDto> getPessoasSemelhanteAutorSelecionado(){
		
		if(autorProdLattes != null && autorProdLattes.getAutor() != null){
			return mapPessoasSemelhante.get(autorProdLattes.getAutor().getNumeroOrdemLattes());
		}else {
			
			return new ArrayList<RelacionamentoPessoaDto>();
		}
		
	}
	
	public void verificaSelecionado() {
		HttpServletRequest req = (HttpServletRequest) getExternalContext().getRequest();
		String serverName = req.getServerName();
		String porta = req.getLocalPort()+"";
		String contexto = req.getContextPath();	
		String relayUrl = "";
		if(StringUtils.equalsIgnoreCase(serverName, "localhost")){
			relayUrl = (req.isSecure()?"https":"http")+"://"+serverName+":"+porta+contexto+"/lattes/listaDocentes.xhtml";
		}else{
			relayUrl = (req.isSecure()?"https":"http")+"://"+serverName+contexto+"/lattes/listaDocentes.xhtml";
		}
		if(autorProdLattes != null && autorProdLattes.getAutor() != null){
			
		}else {
			participanteMBean.finalizarConversacao();
			try {
				FacesContext.getCurrentInstance().getExternalContext().redirect(relayUrl);
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
	}
	
	
	public void respostaPerguntaGrandeRelevancia(AjaxBehaviorEvent e) throws DAOException{
		if(cadastroAutores == CADASTRAR_TODOS_AUTORES) {
			producaoLattes.setGrandeColaboracao(true);
			producaoLattes.setCadastroTodosAutores(true);
		} else if(cadastroAutores == CADASTRAR_PARCIALMENTE_AUTORES) {
			producaoLattes.setGrandeColaboracao(true);
			producaoLattes.setCadastroTodosAutores(false);
		} else if(cadastroAutores == CADASTRAR_APENAS_AUTOR_RESPONSAVEL) {
			producaoLattes.setGrandeColaboracao(false);
			producaoLattes.setCadastroTodosAutores(true);
		}
	}
	
	private void preConcluir() throws Exception{
		List<String> nomesSelecionadas = new ArrayList<String>();
		producaoLattes.getProducao().setImportacaoSubstituir(false);
		producaoLattes.getProducao().setImportadaLattes(true);
		if(producaoLattes.getProducao().isSelecionada())
			nomesSelecionadas.add(producaoLattes.getProducao().getNome());
		
		List<Long> idsPessoas = new ArrayList<Long>();
		Map<Long, Pessoa> mapaPessoasSalvas = new HashMap<Long, Pessoa>();
		
		for(AutorProducaoLattes autorLattes : producaoLattes.getAutoresLattes()){
			AutorProducao a = autorLattes.getAutor();
			
			if(autorLattes.getAbreviatura() != null && autorLattes.getAbreviatura().length() > 255)
				autorLattes.setAbreviatura(autorLattes.getAbreviatura().substring(0, 254));
			
			for(AssociacaoPessoa ass : autoresAssociados){
				if(ass.getPessoa() != null && a.getPessoa() != null){
					if ((ValidatorUtil.isNotEmpty(ass.getNumCNPQ()) && ValidatorUtil.isNotEmpty(a.getPessoa().getNrCNPQLattes()) && ass.getNumCNPQ() == Long.parseLong(a.getPessoa().getNrCNPQLattes()))
							|| (ass.getNomeAbreviatura().equals(LattesUtil.getNomeFormatado(a.getPessoa().getNmPessoa())) && ass.getTipoDicionario() == AssociacaoPessoa.DICIONARIO_NOME)
							|| (a.getPessoa().getAbreviatura() != null && ass.getNomeAbreviatura().equals(LattesUtil.getAbreviaturaFormatada(a.getPessoa().getAbreviatura().getNmAbreviadoAbnt())) && ass.getTipoDicionario() == AssociacaoPessoa.DICIONARIO_ABREVIATURA)){
						if (a.getRelacionamento().getSubPapel() == null)
							a.getRelacionamento().setSubPapel(new PapelPessoa());
						mapaPessoasSalvas.put(a.getNumeroOrdemLattes(), CloneUtil.clone(a.getPessoa()));
						ass.getPessoa().setAbreviatura(a.getPessoa().getAbreviatura());
						a.setPessoa(ass.getPessoa());
					}
				}
			}
			
			if(a.getRelacionamento() != null && a.getRelacionamento().getSubPapel() != null && ValidatorUtil.isNotEmpty(a.getPessoa()) && !idsPessoas.contains(a.getPessoa().getId()))
				idsPessoas.add(a.getPessoa().getId());
		}
		
	}
	
	public String importarProducao() throws Exception {
		try {
			checkTransacao(TRANSACAO);
			
			configTrabalhosVinculados();
			
			if(!validateImportacao())
				return null;
			
			preConcluir();
			respostaPerguntaGrandeRelevancia(null);
			
			MovimentoImportacaoLattes movimento = new MovimentoImportacaoLattes();
			movimento.setProducaoLattes(producaoLattes);
			movimento.setDocente(obj);
			movimento.setProgramaIes(getProgramaIesAtual());
			movimento.setProducoesSemelhantesAssociadas(producoesSemelhantesAssociadas);
			movimento.setProducoesSemelhantesDesassociadas(producoesSemelhantesDesassociadas);
			
			processador.cadastrarProducaoLattes(movimento);
			
			identificaProducoesLattesAposImportacao();
			
			resetPaginacao();
			
			preImportarLattes();
			
			finalizarOperacao();
			
			addMensagemInformacao("Produção importada com sucesso.");
			
			return redirect(LISTA_PRODUCAO);
		} catch (NegocioException e) {
			addMensagemErro(e.getListaMensagens());
			return null;
		}
	}

	private void configTrabalhosVinculados() {
		if(!producaoLattes.getProducao().isTrabalhoVinculado()) {
			if(ValidatorUtil.isNotEmpty(producaoLattes.getProducao().getTrabalhosAssociados()))
				producaoLattes.getProducao().getTrabalhosRemovidos().addAll(producaoLattes.getProducao().getTrabalhosAssociados());
				
			producaoLattes.getProducao().setTrabalhosAssociados(new ArrayList<TrabalhoConclusaoProducao>());
		}
	}
	
	private boolean validateImportacao(){
		ListaMensagens lista = new ListaMensagens();
		
		List<AutorProducaoLattes> listaAutoresAssociados = new ArrayList<AutorProducaoLattes>();			

		for(AutorProducaoLattes autor : producaoLattes.getAutoresLattes()){
			if(autor.isAssociado())
				listaAutoresAssociados.add(autor);
		}
		
		if(cadastroAutores == 0) {
			lista.addErro("É necessário selecionar uma opção para o cadastro dos autores.");
			return false;
		}
		
		if(cadastroAutores == CADASTRAR_APENAS_AUTOR_RESPONSAVEL && listaAutoresAssociados.size() > 1 ) {
			lista.addErro("O tipo de associação selecionado não está de acordo com o número de autores associados na produção.");
		} else if(cadastroAutores == CADASTRAR_TODOS_AUTORES && (listaAutoresAssociados.size() < producaoLattes.getAutoresLattes().size() 
				|| producaoLattes.getAutoresLattes().size() == 1)) {
			lista.addErro("O tipo de associação selecionado não está de acordo com o número de autores associados na produção.");
		} else if(cadastroAutores == CADASTRAR_PARCIALMENTE_AUTORES && (listaAutoresAssociados.size() == producaoLattes.getAutoresLattes().size()
				|| listaAutoresAssociados.size() == 1))
			lista.addErro("O tipo de associação selecionado não está de acordo com o número de autores associados na produção.");
		 
		if(producaoLattes.isPendenteAutor())
			lista.addErro("É necessário ajustar as pendências de autores da produção \"" + producaoLattes.getProducao().getNome() + "\".");
		
		HashSet<Long> idsRelAdicionados = new HashSet<Long>();
		
		if(lista.isEmpty()){
			//Indica se a lista de autores possui algum autor com categoria, pois não pode importar uma produção apenas com autores sem categoria
			boolean possuiAutorComCategoria = false;
			for(AutorProducaoLattes autorAssociado : listaAutoresAssociados){
				boolean semCategoria = true;
				if(ValidatorUtil.isNotEmpty(autorAssociado.getAutor().getRelacionamento()))
					semCategoria = !(autorAssociado.getAutor().getRelacionamento().isDiscente() 
							|| autorAssociado.getAutor().getRelacionamento().isDocente() 
							|| autorAssociado.getAutor().getRelacionamento().isParticipanteExterno() 
							|| autorAssociado.getAutor().getRelacionamento().isPosDoc()
							|| autorAssociado.getAutor().getRelacionamento().isEgresso());
				
				if (!semCategoria)
					possuiAutorComCategoria = true;
				
				if(ValidatorUtil.isNotEmpty(autorAssociado.getAutor().getRelacionamento()) && !idsRelAdicionados.add(autorAssociado.getAutor().getRelacionamento().getId()) && !semCategoria)
					lista.addErro("O autor " + autorAssociado.getPessoa().getNmPessoa() + " foi adicionado à produção mais de uma vez \"" + producaoLattes.getProducao().getNome() + "\".");
				
				if(lista.isEmpty() && !autorAssociado.isCriarSemRelacionamento() && ValidatorUtil.isNotEmpty(autorAssociado.getPessoa())){
					Pessoa pessoaLattes = autorAssociado.getPessoa();
					long idTipoRel = (!autorAssociado.isPessoaForaPrograma() && autorAssociado.getAutor().getRelacionamento() != null) ? autorAssociado.getAutor().getRelacionamento().getTipoRelacionamento().getId() : 0;
					
					if(idTipoRel == 0 || idTipoRel == TipoRelacionamentoPessoa.TIPO_DOCENCIA){
						
						List<Docente> docentes = getDao(DocenteDao.class).findByPessoaProgramaAno(pessoaLattes.getId(), getProgramaIesAtual().getPrograma().getId(), producaoLattes.getAno());
						if(	(autorAssociado.isPessoaForaPrograma() && ValidatorUtil.isNotEmpty(docentes)) || (!autorAssociado.isPessoaForaPrograma() && ValidatorUtil.isEmpty(docentes)))
							lista.addErro(gerarMsgErroValiacaoAutor(pessoaLattes.getNmPessoa(), "docente", autorAssociado.isPessoaForaPrograma()));
						
					} else if(idTipoRel == 0 || idTipoRel == TipoRelacionamentoPessoa.TIPO_DISCENCIA){
						
						List<Discente> discentes = getDao(DiscenteDao.class).findByPessoaProgramaAno(pessoaLattes.getId(), getProgramaIesAtual().getPrograma().getId(), producaoLattes.getAno());
						if(	(autorAssociado.isPessoaForaPrograma() && ValidatorUtil.isNotEmpty(discentes)) || (!autorAssociado.isPessoaForaPrograma() && ValidatorUtil.isEmpty(discentes)))
							lista.addErro(gerarMsgErroValiacaoAutor(pessoaLattes.getNmPessoa(), "discente", autorAssociado.isPessoaForaPrograma()));
						
					} else if(idTipoRel == 0 || idTipoRel == TipoRelacionamentoPessoa.TIPO_PARTICIPANTE_EXTERNO){
						
						ParticipanteProgramaIes participantes = getDao(ParticipanteExternoDao.class).findByPessoaProgramasAno(pessoaLattes.getId(), getProgramaIesAtual().getPrograma().getId(), producaoLattes.getAno());
						if(	(autorAssociado.isPessoaForaPrograma() && ValidatorUtil.isNotEmpty(participantes)) || (!autorAssociado.isPessoaForaPrograma() && ValidatorUtil.isEmpty(participantes)))
							lista.addErro(gerarMsgErroValiacaoAutor(pessoaLattes.getNmPessoa(), "participante externo", autorAssociado.isPessoaForaPrograma()));
					
					} else if(idTipoRel == 0 || idTipoRel == TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_PESQUISA_POS_DOC){
						
						List<PosDoc> posDocs = getDao(PosDocDao.class).findGeral(producaoLattes.getAno(), 0l, pessoaLattes.getId(), getProgramaIesAtual().getInstituicaoEnsino().getId(), getProgramaIesAtual().getPrograma().getId(), null, null, null);
						if(	(autorAssociado.isPessoaForaPrograma() && ValidatorUtil.isNotEmpty(posDocs)) || (!autorAssociado.isPessoaForaPrograma() && ValidatorUtil.isEmpty(posDocs)))
							lista.addErro(gerarMsgErroValiacaoAutor(pessoaLattes.getNmPessoa(), "pós-doc", autorAssociado.isPessoaForaPrograma()));
					} else if(idTipoRel == 0 || idTipoRel == TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_EGRESSO) {
						
						List<Egresso> egressos = getDao(EgressoDao.class).findGeral(0, null, pessoaLattes.getId(), null,  getProgramaIesAtual().getPrograma().getId(), getProgramaIesAtual().getInstituicaoEnsino().getId(), true, null, true, true);
						if(	(autorAssociado.isPessoaForaPrograma() && ValidatorUtil.isNotEmpty(egressos)) || (!autorAssociado.isPessoaForaPrograma() && ValidatorUtil.isEmpty(egressos)))
							lista.addErro(gerarMsgErroValiacaoAutor(pessoaLattes.getNmPessoa(), "egresso", autorAssociado.isPessoaForaPrograma()));
					}
				}
			}
			
			if (!possuiAutorComCategoria)
				lista.addErro("Associe pelo menos um autor que tenha vínculo com o Programa.");
		}	
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Direciona para o caso de uso de Participante Externo
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteExceptionim
	 */
	public String preCadastrarAutor() throws DAOException, ConfiguracaoAmbienteException{
		checkTransacao(TRANSACAO);

		participanteMBean.iniciarConversacao();
		String saida = participanteMBean.iniciaCadastro(this);

		TipoParticipacaoParticipanteExterno participacao = new TipoParticipacaoParticipanteExterno();
		participacao.setTipoParticipacao(getGenericDao().findByPrimaryKey(TipoParticipacao.class, TipoParticipacao.COAUTOR));
		participacao.setDataInicio(producaoLattes.getProducao().getDataProducao());
		
		participanteMBean.setDisabledTipoParticipacao(true);
		participanteMBean.getObj().setTiposParticipacao(new ArrayList<TipoParticipacaoParticipanteExterno>());
		participanteMBean.getObj().getTiposParticipacao().add(participacao);
		
		return saida;
	}
	
	/**
	 * Método no qual valida os campos de cadastro de uma produção sem relacionamento com Autor
	 * 
	 * @return
	 */
	private boolean validaCadastroSemRelacionamento() {		
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(autorProdLattes.getAutor().getPais(), "Nacionalidade", lista);
		ValidatorUtil.validateRequired(autorProdLattes.getAutor().getAreaConhecimento(), "Área de Atuação", lista);
		ValidatorUtil.validateRequired(autorProdLattes.getAutor().getNaturezaAtuacao(), "Natureza da Atuação", lista);
		
		if(!lista.isEmpty()){
			addMensagens(lista);
			return false;
		}		
		
		return true;
	}
	
	/**
	 * Método responsável pelo início do cadastro de um ator sem relação com uma produção intelectual
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public String preCadastrarAutorSemRelacionamento() throws DAOException, ConfiguracaoAmbienteException{
		checkTransacao(TRANSACAO);
		
		autorProdLattes.getAutor().getRelacionamento().setId(0);
		autorProdLattes.getAutor().getRelacionamento().setTipoRelacionamento(new TipoRelacionamentoPessoa());
		autorProdLattes.getAutor().setAreaConhecimento(arvore.getAreaSelecionada());
		autorProdLattes.getAutor().setPessoaFisica(new PessoaFisica());
		autorProdLattes.getAutor().getPessoaFisica().setCategoria(getCategoria(null, null));
		autorProdLattes.getAutor().getPessoa().setNmPessoa(autorProdLattes.getNome());
		autorProdLattes.getAutor().getPessoa().setAbreviatura(new NomeAbnt(autorProdLattes.getAbreviatura()));
		
		if(!validaCadastroSemRelacionamento())
			return null;
		
		autorProdLattes.setAssociado(true);
		autorProdLattes.setCriarSemRelacionamento(true);
		autorProdLattes.getPessoa().setCategoria(SEM_CATEGORIA);
		
		AssociacaoPessoa a = new AssociacaoPessoa();
		a.setPessoa(null);
		
		if(ValidatorUtil.isNotEmpty(autorProdLattes.getCodigoLattes()))
			a.setNumCNPQ(Long.parseLong(autorProdLattes.getCodigoLattes()));
		
		if(ValidatorUtil.isNotEmpty(autorProdLattes.getNome())){
			a.setNomeAbreviatura(autorProdLattes.getNome());
			if (LattesUtil.isNomeCompleto(autorProdLattes.getNome()))
				a.setTipoDicionario(AssociacaoPessoa.DICIONARIO_NOME);
			else
				a.setTipoDicionario(AssociacaoPessoa.DICIONARIO_ABREVIATURA);
		} else {
			a.setNomeAbreviatura(autorProdLattes.getAbreviatura());
			a.setTipoDicionario(AssociacaoPessoa.DICIONARIO_ABREVIATURA);
		}
		
		autoresAssociados.add(a);
		
		resetConsultaPessoaFora();
		
		return redirect(FORM_IMPORTAR_PRODUCAO);		
	}
	
	private void identificaProducoesLattesAposImportacao(){
		List<ProducaoLattes> producoesAux = new ArrayList<ProducaoLattes>();
		
		if(ValidatorUtil.isNotEmpty(producoesLattesPendentes)){
			for(ProducaoLattes p : producoesLattesPendentes){
				if(p.getProducao().isSelecionada()){
					p.getProducao().setImportada(true);
					p.getProducao().setSelecionada(false);
					producoesLattesImportadas.add(p);
				}else{
					p.getProducao().setSelecionada(false);
					producoesAux.add(p);
				}
			}
			
			producoesLattesPendentes.clear();
			producoesLattesPendentes.addAll(producoesAux);
		}
		
		if(ValidatorUtil.isNotEmpty(producoesLattesImportadas))
			for(ProducaoLattes p : producoesLattesImportadas)
				p.getProducao().setSelecionada(false);
	}
	
	/**
	 * Vai para página com a listagem dos docentes.
	 * @return
	 * @throws DAOException 
	 */
	public String voltar() throws DAOException{
		reset();
		return getMBean(LattesMBean.class).consultar();
	}
	
	public String voltarParaAutores(){
		return redirect(FORM_IMPORTAR_PRODUCAO);
	}
	
	public String getCategoria(RelacionamentoPessoa relacionamento, Integer ano){
		String categoria = SEM_CATEGORIA;
		
		if(relacionamento == null || relacionamento.getTipoRelacionamento() == null)
			return categoria;
		
		if(relacionamento.isDiscente()) {
			if(ValidatorUtil.isNotEmpty(relacionamento.getId()))
				categoria = "Discente (" + getDao(AutorProducaoDao.class).findCategoriaByIdRelacionamento(relacionamento.getId(), producaoLattes.getAno()) + ")";
			else				
				categoria = "Discente";
		}
		else if(relacionamento.isDocente()) {
			if(ValidatorUtil.isNotEmpty(relacionamento.getId())) {
				categoria = "Docente (" + getDao(DocenteDao.class).findCategoriaByIdRelacionamento(relacionamento.getId(), ano, getProgramaIesAtual().getId()) + ")";
			}
			else
				categoria = "Docente";
		}else if(relacionamento.isEgresso()) {
			if(ValidatorUtil.isNotEmpty(relacionamento.getId()))
				categoria = "Egresso (" + getDao(EgressoDao.class).findGrauEgressoByRelacionamento(relacionamento.getId()).toUpperCase() + ")";
			else
				categoria = "Egresso";
		}
		else if(relacionamento.isParticipanteExterno())
			categoria = "Participante Externo";
		else if(relacionamento.isPosDoc())
			categoria = "Pós-Doc";
		
		return categoria;
	}
	
	public boolean isExisteProducaoPendenteAssociacao() {
		return ValidatorUtil.isNotEmpty(producoesSemelhantes);
	}
	
	private boolean isProducaoSemelhante(Producao producao, AssociacaoProducao associacaoProducao){
		if(producao == null || associacaoProducao == null)
			return false;
		
		if(associacaoProducao.getTituloProducaoLattes() == null 
				|| associacaoProducao.getAno() == null 
				|| associacaoProducao.getTipoProducaoLattes() == null 
				|| associacaoProducao.getSubTipoProducaoLattes() == null)
			return false;
		
		return associacaoProducao.getTituloProducaoLattes().toUpperCase().trim().equals(producao.getNome().toUpperCase().trim()) 
				&& associacaoProducao.getAno() == producao.getAno() 
				&& associacaoProducao.getTipoProducaoLattes().equals(producao.getTipo()) 
				&& associacaoProducao.getSubTipoProducaoLattes().equals(producao.getSubtipo());
	}
	
	public String getDsTipoIdentificador(long idTipoIdentificador){
		return TipoIdentificadorRegistrado.getDescricao(idTipoIdentificador);
	}
	
	/**
	 * Responsável por lançar a mensagem de erro de pessoa inexistente
	 * @param nome
	 * @param tipo
	 * @param foraPrograma
	 * @throws NegocioException
	 */
	private String gerarMsgErroValiacaoAutor(String nome, String tipo, boolean foraPrograma) {
		String msg = "O autor(a) "+nome+" selecionado(a) ";
		if(foraPrograma)
			msg += "é um "+tipo+" pertencente ao programa, por favor escolha o vínculo correto.";
		else 
			msg += "não é um "+tipo+" cadastrado ou ativo no programa para o ano da importação.";
		return msg;
	}
	
	public String getTextoExplicativoProducao(){
		return mensagem.getTextoExplicativoProducao();
	}
	
	public String getTextoExplicativoAutores(){
		return mensagem.getTextoExplicativoAutores();
	}
	
	public String getTextoExplicativoAssociacaoProducao(){
		return mensagem.getTextoExplicativoAssociacaoProducao();
	}
	
	public String getTextoExplicativoBuscaPessoasFora(){
		return mensagem.getTextoExplicativoBuscaPessoasFora();
	}
	
	/**
	 * Recupera todas as naturezas de atuação da produção selecionada
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getAllNaturezaAtuacao() throws Exception {
		return toSelectItens(getGenericDao().findAll(NaturezaAtuacao.class), "id", "denominacao");
	}

	public List<ProducaoLattes> getProducoesLattesPendentes() {
		if(ValidatorUtil.isNotEmpty(producoesLattesPendentes)){
			int inicio = (controladorPaginacao1.getPaginacao().getPaginaAtual()*50)-50;
			int fim = (controladorPaginacao1.getPaginacao().getPaginaAtual()*50)-1;
			
			if(inicio < 0)
				inicio = 0;
			
			if(fim > producoesLattesPendentes.size())
				fim = producoesLattesPendentes.size();
			
			return producoesLattesPendentes.subList(inicio, fim);
		}else
			return new ArrayList<ProducaoLattes>();
	}
	
	public List<ProducaoLattes> getProducoesLattesImportadas() {
		if(ValidatorUtil.isNotEmpty(producoesLattesImportadas)){
			int inicio = (controladorPaginacao2.getPaginacao().getPaginaAtual()*50)-50;
			int fim = (controladorPaginacao2.getPaginacao().getPaginaAtual()*50)-1;
			
			if(inicio < 0)
				inicio = 0;
			
			if(fim > producoesLattesImportadas.size())
				fim = producoesLattesImportadas.size();
			
			return producoesLattesImportadas.subList(inicio, fim);
		}else
			return new ArrayList<ProducaoLattes>();
	}
	
	public HistoricoProducaoView getHistorico() {
		return historico;
	}

	public void setHistorico(HistoricoProducaoView historico) {
		this.historico = historico;
	}

	public ProducaoLattes getProducaoLattes() {
		return producaoLattes;
	}

	public void setProducaoLattes(ProducaoLattes producaoLattes) {
		this.producaoLattes = producaoLattes;
	}

	public List<AutorProducaoLattes> getAutoresProdLattes() {
		return autoresProdLattes;
	}

	public void setAutoresProdLattes(List<AutorProducaoLattes> autoresProdLattes) {
		this.autoresProdLattes = autoresProdLattes;
	}

	public AutorProducaoLattes getAutorProdLattes() {
		return autorProdLattes;
	}

	public void setAutorProdLattes(AutorProducaoLattes autorProdLattes) {
		this.autorProdLattes = autorProdLattes;
	}

	public Boolean getBuscaTodosProgramas() {
		return buscaTodosProgramas;
	}

	public void setBuscaTodosProgramas(Boolean buscaTodosProgramas) {
		this.buscaTodosProgramas = buscaTodosProgramas;
	}

	public boolean isCheckInstituicao() {
		return checkInstituicao;
	}

	public void setCheckInstituicao(boolean checkInstituicao) {
		this.checkInstituicao = checkInstituicao;
	}

	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}

	public boolean isBuscarNomeExato() {
		return buscarNomeExato;
	}

	public void setBuscarNomeExato(boolean buscarNomeExato) {
		this.buscarNomeExato = buscarNomeExato;
	}

	public String getNomeCpfFora() {
		return nomeCpfFora;
	}

	public void setNomeCpfFora(String nomeCpfFora) {
		this.nomeCpfFora = nomeCpfFora;
	}

	public boolean isCheckCategoria() {
		return checkCategoria;
	}

	public void setCheckCategoria(boolean checkCategoria) {
		this.checkCategoria = checkCategoria;
	}

	public long getIdCategoriaPessoa() {
		return idCategoriaPessoa;
	}

	public void setIdCategoriaPessoa(long idCategoriaPessoa) {
		this.idCategoriaPessoa = idCategoriaPessoa;
	}

	public List<PessoaForaPrograma> getPessoasForaPrograma() {
		return pessoasForaPrograma;
	}

	public void setPessoasForaPrograma(List<PessoaForaPrograma> pessoasForaPrograma) {
		this.pessoasForaPrograma = pessoasForaPrograma;
	}

	public Boolean getCadastroSemAssociacao() {
		return cadastroSemAssociacao;
	}

	public void setCadastroSemAssociacao(Boolean cadastroSemAssociacao) {
		this.cadastroSemAssociacao = cadastroSemAssociacao;
	}

	public CurriculoLattes getCurriculo() {
		return curriculo;
	}

	public void setCurriculo(CurriculoLattes curriculo) {
		this.curriculo = curriculo;
	}

	public Integer getAno() {
		return ano;
	}

	public void setAno(Integer ano) {
		this.ano = ano;
	}

	public List<AssociacaoProducao> getProducoesSemelhantesAssociadas() {
		return producoesSemelhantesAssociadas;
	}

	public void setProducoesSemelhantesAssociadas(List<AssociacaoProducao> producoesSemelhantesAssociadas) {
		this.producoesSemelhantesAssociadas = producoesSemelhantesAssociadas;
	}

	public List<Producao> getProducoesSemelhantes() {
		return producoesSemelhantes;
	}

	public void setProducoesSemelhantes(List<Producao> producoesSemelhantes) {
		this.producoesSemelhantes = producoesSemelhantes;
	}

	public ControladorPaginacaoListagem getControladorPaginacao1() {
		return controladorPaginacao1;
	}

	public ControladorPaginacaoListagem getControladorPaginacao2() {
		return controladorPaginacao2;
	}

	@Override
	public String finaliza(ParticipanteProgramaIes participante) throws NegocioException {
		
		for (AutorProducaoLattes autorLattes : autoresProdLattes) {
			if (autorLattes.getNumeroOrdem() == autorProdLattes.getNumeroOrdem()) {
				autorLattes.setPessoa(participante.getPessoaFisica());
				autorLattes.getPessoa().setCategoria("Participante Externo");
				autorLattes.getAutor().setPessoaFisica(participante.getPessoaFisica());
				autorLattes.getAutor().getPessoaFisica().setCategoria("Participante Externo");
				autorLattes.setAssociado(true);
				autorLattes.setCriarSemRelacionamento(false);
				autorLattes.getAutor().setRelacionamento(participante.getRelacionamentoPessoa());
				autorLattes.setPessoaForaPrograma(true);
				autorLattes.setParticipante(participante);
				
				AssociacaoPessoa a = new AssociacaoPessoa();
				a.setPessoa(participante.getPessoaFisica());
				if(ValidatorUtil.isNotEmpty(participante.getPessoaFisica().getNmPessoa()))
					a.setNomeAbreviatura(participante.getPessoaFisica().getNmPessoa());
				else {
					if (ValidatorUtil.isNotEmpty(participante.getPessoaFisica().getNomesAbreviados()))
						a.setNomeAbreviatura(participante.getPessoaFisica().getNomesAbreviados().get(0).getNmAbreviadoAbnt());
				}
				
				if(ValidatorUtil.isNotEmpty(autorLattes.getCodigoLattes()))
					a.setNumCNPQ(Long.parseLong(autorLattes.getCodigoLattes()));
				
				if(LattesUtil.isNomeCompleto(a.getNomeAbreviatura()))
					a.setTipoDicionario(AssociacaoPessoa.DICIONARIO_NOME);
				else
					a.setTipoDicionario(AssociacaoPessoa.DICIONARIO_ABREVIATURA);
				
				autoresAssociados.add(a);
			}
		}
		
		participanteMBean.finalizarConversacao();
		return voltarParaAutores();
	}
	
	public void addTrabalhoAssociado() {
		
		long idTrabalho = getParameterInt("id_trabalho");
		TrabalhoConclusao trabalhoConclusao = getGenericDao().findByPrimaryKey(TrabalhoConclusao.class, idTrabalho);
		
		if(ValidatorUtil.isNotEmpty(trabalhoConclusao)) {
			
			for(TrabalhoConclusaoProducao trab : producaoLattes.getProducao().getTrabalhosAssociados()){
				if(trab.getTrabalhoConclusao().getId() == trabalhoConclusao.getId()){
					addMensagemErro("O trabalho de conclusão já está associado à Produção.");
					return;
				}
			}
			
			TrabalhoConclusaoProducao trabProd = new TrabalhoConclusaoProducao();
			trabProd.setTrabalhoConclusao(trabalhoConclusao);
			trabProd.setProducao(producaoLattes.getProducao());
			trabProd.getTrabalhoConclusao().setAutorSelecionado(trabProd.getTrabalhoConclusao().getProducao().getAutores().get(0));
			
			producaoLattes.getProducao().getTrabalhosAssociados().add(trabProd);
			
			trabalhoVinculado = new TrabalhoConclusao();
			trabalhoVinculado.setProducao(new Producao());
		}
	}
	
	public void removerTrabalhoAssociado(AjaxBehaviorEvent e) {
		
		long idTrabalho = getParameterInt("id_trabalho");
		
		for(int i=0; i < producaoLattes.getProducao().getTrabalhosAssociados().size(); i++) {
			if(producaoLattes.getProducao().getTrabalhosAssociados().get(i).getTrabalhoConclusao().getId() == idTrabalho) {
				TrabalhoConclusaoProducao producao2 = producaoLattes.getProducao().getTrabalhosAssociados().remove(i);
				
				if(producao2.getId() > 0)
					producaoLattes.getProducao().getTrabalhosRemovidos().add(producao2);
					
				break;
			}
		}
	}

	@Override
	public String cancela() throws NegocioException {
		participanteMBean.finalizarConversacao();
		return BUSCA_PESSOAS;
	}

	public TrabalhoConclusao getTrabalhoVinculado() {
		return trabalhoVinculado;
	}

	public void setTrabalhoVinculado(TrabalhoConclusao trabalhoVinculado) {
		this.trabalhoVinculado = trabalhoVinculado;
	}

	public boolean isExisteParticipanteDesvinculado() {
		return existeParticipanteDesvinculado;
	}

	public void setExisteParticipanteDesvinculado(boolean existeParticipanteDesvinculado) {
		this.existeParticipanteDesvinculado = existeParticipanteDesvinculado;
	}

	public int getCadastroAutores() {
		return cadastroAutores;
	}

	public void setCadastroAutores(int cadastroAutores) {
		this.cadastroAutores = cadastroAutores;
	}
	
}