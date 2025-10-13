package br.gov.capes.sucupira.coletaonline.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.IdiomaDao;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.Idioma;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoVinculo;
import br.gov.capes.helper.CachePessoasHelper;
import br.gov.capes.sucupira.coletaonline.dao.AreaConcentracaoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dao.AtividadeAtuacaoDao;
import br.gov.capes.sucupira.coletaonline.dao.BancaExaminadoraDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteSituacaoCursoDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteSituacaoDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.EgressoDao;
import br.gov.capes.sucupira.coletaonline.dao.LinhaPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.OrientacaoDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocVinculoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProgramaFinanciadorDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.SubtipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TipoExpectativaAtuacaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoFinanciadorDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoOrientadorDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.AtividadeAtuacao;
import br.gov.capes.sucupira.coletaonline.dominio.BancaExaminadora;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacaoCurso;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.PosDocVinculo;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.TipoEntidadeAtuacao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoExpectativaAtuacao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoFinanciador;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoOrientador;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoProducao;
import br.gov.capes.sucupira.coletaonline.negocio.OrientacaoHelper;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;

/**
 * 
 * Managed-bean responsável por controlar o fluxo das operações de cadastro do trabalho de conclusão.
 * 
 * @author Jusabe Samuel
 * 
 */
@Named
@SessionScoped
public class ManutencaoTrabalhoConclusaoMBean extends TrabalhoConclusaoMBean {

	/**
	 * Strings que representam o caminho para as páginas de cadastro e listagem.
	 */
	private static final String DADOS_GERAIS = "/coleta_online/manutencaoTrabalhoConclusao/forms/formDadosGerais";
	private static final String DETALHAMENTO = "/coleta_online/manutencaoTrabalhoConclusao/forms/formDetalhamento";
	private static final String CONTEXTO = "/coleta_online/manutencaoTrabalhoConclusao/forms/formContexto";
	private static final String BANCA_EXAMINADORA = "/coleta_online/manutencaoTrabalhoConclusao/forms/formBancaExaminadora";
	private static final String DADOS_FINANCIADOR = "/coleta_online/manutencaoTrabalhoConclusao/forms/formFinanciador";
	private static final String DOCUMENTO = "/coleta_online/manutencaoTrabalhoConclusao/forms/formDocumento";
	private static final String DADOS_VINCULO = "/coleta_online/manutencaoTrabalhoConclusao/forms/formAtividadeFutura";
	private static final String PRODUCAO_INTELECTUAL = "/coleta_online/manutencaoTrabalhoConclusao/forms/formProducaoIntelectual";
	
	@Inject
	SolicitacaoCoordenadorDao solicitacaoCoordenadorDao;

    @Inject
    private EgressoDao egressoDao;

    @Inject 
    private ProjetoPesquisaDao projetoDao;
    
    @Inject
    private PosDocVinculoDao posDocVinculoDao;

	/** Responsável pelas informações referentes a Discente */
	private Discente discenteAutor, discenteDoutor;
	
	/** Representa a abreviatura do nome de um autor */
	private String abreviaturaAutor;
	
	/** Indica quais abas já estão habilitadas para inserção de dados */
	private Map<Integer, Boolean> abasHabilitadas;
	
	/** Indica as abas numericamente e seus respectivos destinos */
	private Map<Integer, String> mapAbas;
	
	/** Representa um trabalho de conclusão relacionado ao Financiador */
	private TrabalhoConclusaoFinanciador trabalhoConclusaoFinanciador;
	
	/** Representa a Banca Examinadora de trabalho de conclusão */
	private BancaExaminadora membroBancaExaminadora;
		
	/** Indicca a produção associada */
	private Producao producaoAssociada;
	
	/** Indica a aceitação de termos de um trabalho de conclusão */
	private boolean aceitacaoTermos;
	
	/** Indica a associação de trabalho a um Discente */
	private boolean somenteAssociadoDiscente;
	
	/** Representa o trabalho de conclusão relacionado ao orientador de curso */
	private TrabalhoConclusaoOrientador orientador;
	
	/** Usado para alterar o orientador do trabalho */
	private Orientacao orientacaoAux;
	private boolean alterarOrientacao;
	
	/** Representa uma lista de situações usada no combo */
	private List<SelectItem> comboSituacao;
	
	/** Indica o arquivo anexado */
	private UploadedFile anexo;

	/** Representa o formulário de produção */
	private FormularioProducao formulario;
	
	/**
	 * Construtor padrão.
	 */
	public ManutencaoTrabalhoConclusaoMBean(){
		obj = new TrabalhoConclusao();
	}

	/**
	 * Responsável por resetar os dados das abas
	 */
	private void resetAbas() {
		int i = 1;

		mapAbas = new HashMap<Integer, String>();
		mapAbas.put(i++, DADOS_GERAIS);
		mapAbas.put(i++, DETALHAMENTO);
		mapAbas.put(i++, CONTEXTO);
		mapAbas.put(i++, BANCA_EXAMINADORA);
		mapAbas.put(i++, DADOS_FINANCIADOR);
		mapAbas.put(i++, DOCUMENTO);
		mapAbas.put(i++, DADOS_VINCULO);
		if(isModalidadeProfissional())
			mapAbas.put(i++, PRODUCAO_INTELECTUAL);
		mapAbas.put(i++, LISTAGEM);
		
		abasHabilitadas = new HashMap<Integer, Boolean>();
		int numAbas = 0;
		while (numAbas < mapAbas.size())
			abasHabilitadas.put(++numAbas, (numAbas == 1 || (obj.getProducao().isConsistente()) ));
	}

	/**
	 * Método que realiza a inicialização dos dados para utilização no cadastro.
	 * 
	 * @throws DAOException
	 */
	private void resetCadastro() throws DAOException {
		//Trabalho de conclusão
		obj = new TrabalhoConclusao();
		obj.init();
		
		//Financiadores
		obj.setFinanciadores(new ArrayList<TrabalhoConclusaoFinanciador>());
		trabalhoConclusaoFinanciador = new TrabalhoConclusaoFinanciador();
		trabalhoConclusaoFinanciador.init();
		
		//Banca Examinadora
		obj.setMembrosBancaExaminadora(new ArrayList<BancaExaminadora>());
		membroBancaExaminadora = new BancaExaminadora();
		membroBancaExaminadora.init();
				
		//Atividade de atuação futura
		obj.setAtividadeAtuacao(new AtividadeAtuacao());
		obj.getAtividadeAtuacao().setTipoEntidadeAtuacao(new TipoEntidadeAtuacao());
		obj.getAtividadeAtuacao().setTipoExpectativaAtuacao(new TipoExpectativaAtuacao());
		
		//Discente
		abreviaturaAutor = "";
		somenteAssociadoDiscente = false;
		discenteDoutor = null;
		discenteAutor = new Discente();
		discenteAutor.init();
		
		//Orientação do trabalho
		orientador = new TrabalhoConclusaoOrientador();
		orientador.init();
		cancelarAlterarOrientador(null);

		//Produção associada ao trabalho
		obj.setProducoesAssociadas(new ArrayList<TrabalhoConclusaoProducao>());
		producaoAssociada =  new Producao();
	}

	/**
	 * Limpa os dados referentes ao membro da banca examinadora
	 * 
	 * @param e
	 */
	public void resetDadosMembroBanca(AjaxBehaviorEvent e){
		membroBancaExaminadora.getRelacionamentoPessoa().setId(0);
		membroBancaExaminadora.setIdPessoaCategoriaProgramaSelecionada(0);
		membroBancaExaminadora.getRelacionamentoPessoa().getSubPapel().setPessoa(new PessoaFisica());
	}
	
	/**
	 * Método responsável por carregar os dados da produção associada
	 * 
	 * @param e
	 * @throws Exception 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public void addProducaoAssociada(AjaxBehaviorEvent e) throws ConfiguracaoAmbienteException, Exception {
		
		long idProducao = getParameterLong("id_prod_add");
		Producao producao = getGenericDao().findByPrimaryKey(Producao.class, idProducao);
		
		if(ValidatorUtil.isNotEmpty(producao)){
			for(TrabalhoConclusaoProducao trab : obj.getProducoesAssociadas()){
				if(trab.getProducao().getId()==producao.getId()){
					addMensagemErro(" A produção já está associado ao trabalho de conclusão ");
					return;
				}
			}
			
			TrabalhoConclusaoProducao trabProd = new TrabalhoConclusaoProducao();
			trabProd.setTrabalhoConclusao(obj);
			trabProd.setProducao(producao);
			obj.getProducoesAssociadas().add(trabProd);
			
			producaoAssociada = new Producao();
		}
	}
	
	/**
	 * Prepara o MBean para iniciar um cadastro de trabalho de conclusão
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String preCadastrar() throws DAOException {
		checkTransacao("coletaOnline.trabalhoConclusao.gerenciar");
		iniciarOperacao();
		resetCadastro();
		resetAbas();
		return redirect(mapAbas.get(1));
	}

	/**
	 * Inicializa a alteração de trabalho de conclusão
	 * 
	 * @return
	 * @throws Exception 
	 * @throws ConfiguracaoAmbienteException 
	 */
	@Override
	public String preAlterar() throws Exception {
		checkTransacao("coletaOnline.trabalhoConclusao.gerenciar");
		iniciarOperacao();
		
		try{
			
			long idTrabalhoConclusao = getParameterLong("id_trabalho");

			if(isAlteracaoColeta()){
				idTrabalhoConclusao = getIdObj();
				entrarListagem();
				setAlteracaoColeta(false);
			}

			carregarDadosAlteracao(idTrabalhoConclusao);
			
			somenteAssociadoDiscente = false;
	
			resetAbas();
		
		}catch(NegocioException e){
			addMensagemErro(e.getListaMensagens());
			return null;
		}

		return mapAbas.get(1);
	}
	
	/**
	 * Método responsável pelo cadastro 
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws ArqException 
	 * @throws ParseException 
	 */
	public boolean cadastrar(int nrAbaAtual) throws ConfiguracaoAmbienteException, ArqException, ParseException {
		checkTransacao("coletaOnline.trabalhoConclusao.gerenciar");
		boolean sucesso = false;
		
		try {
			
			if(!isAlterar()){
				obj.getProducao().setPrograma(discenteAutor.getPrograma());
				obj.setPrograma(discenteAutor.getPrograma());
				obj.getProducao().setInstituicaoEnsino(discenteAutor.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino());
			}
			
			obj.getProducao().setConsistente(obj.isConsistente() || ultimaAba(nrAbaAtual));
			processador.cadastrarTrabalhoConclusao(obj, discenteAutor, orientador);

			switch (nrAbaAtual){
				case 1: addMensagemInformacao("%s salvos com sucesso.", "Dados Gerais do Trabalho de Conclusão"); break;
				case 2: addMensagemInformacao("%s salvo com sucesso.", "Detalhamento do Trabalho de Conclusão"); break;
				case 3: addMensagemInformacao("%s salvo com sucesso.", "Contexto do Trabalho de Conclusão"); break;
				case 4: addMensagemInformacao("%s salva com sucesso.", "Banca Examinadora do Trabalho de Conclusão"); break;
				case 5: addMensagemInformacao("%s salvo com sucesso.", "Financiador do Trabalho de Conclusão"); break;
				case 6: addMensagemInformacao("%s salvo com sucesso.", "Documento do Trabalho de Conclusão"); break;
				default: addMensagemInformacao("%s salvo com sucesso.", "Trabalho de Conclusão");
			}
			
			if(ultimaAba(nrAbaAtual)){
				finalizarOperacao();
				consultar();
			}
			
			sucesso = true;
			
		} catch (NegocioException ne) {
			if(ne.getListaMensagens() != null && !ne.getListaMensagens().isEmpty())
				addMensagens(ne.getListaMensagens());
			else
				addMensagemErro(ne.getMessage());
		}
		
		return sucesso;
	}

	/**
	 * Método responsável por carregar os dados de alteração de trabalho de conclusão
	 *
	 * @throws Exception 
	 */
	private void carregarDadosAlteracao(long idTrabalhoConclusao) throws Exception {
		
		obj = getGenericDao().findByPrimaryKey(TrabalhoConclusao.class, idTrabalhoConclusao);
		
		//Arquivo anexado ao trabalho de conclusão
		if(obj.getIdArquivo() != null && obj.getIdArquivo() != 0) 
			obj.setArquivo(arquivoMBean.getArquivo(obj.getIdArquivo()));
		
		aceitacaoTermos = obj.getIdArquivo() != null && obj.getIdArquivo() > 0;
		
		//Orientação do Trabalho de Conclusão
		orientador = getDao(TrabalhoConclusaoOrientadorDao.class).findByTrabalhoConclusaoRelacionamento(obj.getId(), 0);
		if(isEmpty(orientador)){
			throw new NegocioException("Não é possível alterar o trabalho de conclusão, pois o mesmo não possui uma orientação.");
		}
		orientacaoAux = CloneUtil.clone(orientador.getOrientacao());
		orientacaoAux.setRelacionamentoOrientador(orientacaoAux.getRelacionamentoOrientador().clone());
		
		//Discentes autor do trabalho
		discenteDoutor = null;
		discenteAutor = orientador.getOrientacao().getDiscente();
		discenteAutor.setDataMatricula(null);
		discenteAutor.setOrientadores(getDao(DiscenteDao.class).findOrientadores(discenteAutor.getId()));
		if(discenteAutor.getGrauAcademico().isMestradoAcademico())
			discenteDoutor = getDao(DiscenteDao.class).findByRelPessoaProgramaGrauAcademico(null, discenteAutor.getPessoa().getId(), discenteAutor.getPrograma().getId(), GrauAcademico.DOUTORADO);
		//Discente de nível doutorado
		if(discenteDoutor != null){
			discenteDoutor.setDataMatricula(getDao(DiscenteSituacaoCursoDao.class).findDataMatriculaDiscente(discenteDoutor.getId()));
			discenteAutor.setDataMatricula(discenteDoutor.getDataMatricula());
		}
		//Autor discente
		obj.setAutorSelecionado(getDao(TrabalhoConclusaoDao.class).findAutor(obj.getId()));
		
		// Carregando Abreviatura.
		NomeAbnt nomeAbnt = getDao(NomeAbntDao.class).findNomeAbntByPessoaFisica(discenteAutor.getPessoa().getId());
		if (!ValidatorUtil.isEmpty(nomeAbnt)) 
			abreviaturaAutor = nomeAbnt.getNmAbreviadoAbnt();
		
		//Atividade de atuação futura
		obj.setAtividadeAtuacao(getDao(AtividadeAtuacaoDao.class).findByTrabalhoConclusao(obj.getId()));
		
		//Banca examinadora
		obj.setOrientador(orientador);
		obj.setMembrosBancaExaminadora(getDao(BancaExaminadoraDao.class).findByTrabalhoConclusao(obj.getId()));
		membroBancaExaminadora = new BancaExaminadora();
		membroBancaExaminadora.init();
		
		//Financiadores
		obj.setFinanciadores(getDao(TrabalhoConclusaoFinanciadorDao.class).findFinanciadoresByTrabalhoConclusao(obj.getId()));
		trabalhoConclusaoFinanciador = new TrabalhoConclusaoFinanciador();
		trabalhoConclusaoFinanciador.init();
		
		//Produções associadas ao trabalho de conclusão
		producaoAssociada = new Producao();
		obj.setProducoesAssociadas(getDao(TrabalhoConclusaoProducaoDao.class).findByTrabalhoConclusao(obj.getId()));
		
		// Reset caso Atividade, Area, Linha ou Projeto estja null
		resetAtividadeAreaLinhaProjeto();
		
		//Preenche o combo de situações do discente
		preencherComboSituacao();
		
		obj.setProducoesRemovidas(new ArrayList<TrabalhoConclusaoProducao>());
	}
	
	/**
	 * Método responsável pelo autocomplete para selecionar o Discente autor de um 
	 * trabalho de conclusão
	 * 
	 * @param nome
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public List<SelectItem> autocompleteDiscenteAutor(String nome) throws ConfiguracaoAmbienteException, Exception {
        List<Long> pessoasSemelhantes = CachePessoasHelper.getPessoasSemelhantes(nome,getProgramaAtual().getId(),CachePessoasHelper.CACHE_DISCENTES_PROGRAMA);
		List<Discente> discentes = getDao(DiscenteDao.class).findGeral(getIdIesCoordenacao(), getProgramaAtual().getId(), nome, null, null, DiscenteSituacao.MATRICULADO, null, CalendarUtil.getAnoAtual(),pessoasSemelhantes, null, null, null);
		return toSelectItens(discentes, "id", "nomeGrauAcademico");
	}
	
	/**
	 * Autocomplete usado para buscar os membros de banca
	 * 
	 * @param nome
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public List<SelectItem> autocompleteBancaExaminadora(String nome) throws ConfiguracaoAmbienteException, Exception {

	    int ano = 0;
	    if(  ValidatorUtil.isNotEmpty(obj.getProducao().getDataProducao()) ) {
	        ano = CalendarUtil.getAno(obj.getProducao().getDataProducao());
        }

		List<SelectItem> itens = new ArrayList<SelectItem>();
		itens = getMBean(AutocompleteMBean.class).pessoasByCategoria(	nome, 
																		membroBancaExaminadora.getCategoria().getId(), 
																		ano,
																		obj.getProducao().getDataProducao(), 
																		getProgramaAtual().getId(), 
																		false);
		return itens;			
	}
	
	
	/**
	 * Método que gera o autocomplete para selecionar o orientador no filtro da consulta
	 * 
	 * @param cpfNome
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public List<SelectItem> autocompleteOrientador(String cpfNome) throws ConfiguracaoAmbienteException, Exception{
		return toSelectItens(getDao(DocenteDao.class).findByPessoaProgramaRelacionamentos(cpfNome, getProgramaAtual().getId(), null), "relacionamentoPessoa.id", "pessoa.nmPessoa");
	}

	/**
	 * Método que carrega as informações do Docente orientador principal
	 * 
	 * @param discente
	 */
	public void carregaInformacoesOrientador(Discente discente, Date dataTrabalho) {
		Orientacao orientacao = getDao(OrientacaoDao.class).findOrientadorPrincipalByDiscente(discente.getId(),dataTrabalho);
		
		if(!isEmpty(orientacao)) {
			getGenericDao().detach(orientacao.getDiscente());
			orientador.setRelacionamentoPessoa(orientacao.getRelacionamentoDiscente());
			orientador.setOrientacao(orientacao);
			orientacaoAux = CloneUtil.clone(orientador.getOrientacao());
			orientacaoAux.setRelacionamentoOrientador(CloneUtil.cloneCloneable(orientacaoAux.getRelacionamentoOrientador()));
		}else{
			orientador = new TrabalhoConclusaoOrientador();
			orientador.init();
			
			cancelarAlterarOrientador(null);
		}
	}
	
	/**
	 * Método responsável por retornar o Financiador de programa
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getFinanciadoresPrograma() throws Exception{
		return toSelectItens(getDao(ProgramaFinanciadorDao.class).findByPrograma(getProgramaAtual().getId()), "id", "descricaoFinanciadorProgramaFomento");
	}
	
	/**
	 * Método responsável por retornar todos os sub tipos de produção intelectual
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAllSubtipoProducao() throws ConfiguracaoAmbienteException, Exception {
		if (solicitacaoCoordenadorDao.existeSolicitacaoMudancaModalidadeHomologada(getProgramaAtual().getId()))
			return toSelectItens(getDao(SubtipoProducaoDao.class).findByTipoProducao(TipoProducao.TRABALHO_CONCLUSAO), "id", "nome");
		else
			return toSelectItens(getDao(SubtipoProducaoDao.class).findTipoProducaoByTipoModalidade(TipoProducao.TRABALHO_CONCLUSAO, isModalidadeProfissional()), "id", "nome");
	}

	/**
	 * Verifica se a modalidade do programa atual 
	 * é Profissional 
	 * 
	 * @return
	 */
	public boolean isModalidadeProfissional(){
		return getProgramaAtual().getModalidade().isProfissional();
	}
	
	/**
	 * Método responsável por validar os campos de dados da aba na listagem
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	private void validaDadosAba(int nrAba) throws DAOException, NegocioException {

		switch (nrAba) {
			case 1:
				validaDadosGerais();
				break;
			case 2:
				validaDetalhamento();
				break;
			case 4:
				validaBancaExaminadora(false);
				break;
			case 6:
				validaDocumentos();
				break;
			default:
				break;
		}

	}

	/**
	 * Valida os campo de dados gerais
	 * 
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	private void validaDadosGerais() throws DAOException, NegocioException {
		
		boolean isValid = processador.validaDadosGerais(obj, discenteAutor, abreviaturaAutor, isModalidadeProfissional());
		
		if(!isAlterar() && isValid)
			carregaInformacoesOrientador(discenteAutor, obj.getProducao().getDataProducao());
		
	}
	
	/**
	 * Método responsável pela validação dos campos de dados de detalhamento
	 * 
	 * @throws NegocioException 
	 * @throws DAOException 
	 */
	private void validaDetalhamento() throws DAOException, NegocioException {
		processador.validaDetalhamento(obj);
	}

	/**
	 * Valida os dados da aba de Banca Examinadora
	 * @param lista
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	private ListaMensagens validaBancaExaminadora(boolean isAlterarOrientador) throws DAOException, ConfiguracaoAmbienteException, NegocioException {
		return processador.validaBancaExaminadora(obj, discenteAutor, orientador, orientacaoAux, isAlterarOrientador);
	}

	/**
	 * Método responsável por carregar as abreviaturas de nome do autor
	 * 
	 * @param e
	 * @throws Exception 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public void carregarDadosDiscenteAutor(AjaxBehaviorEvent e) throws ConfiguracaoAmbienteException, Exception {
		Discente dis = getGenericDao().findByPrimaryKey(Discente.class, discenteAutor.getId());

		if (ValidatorUtil.isNotEmpty(dis)) {
			NomeAbnt nomeAbnt = getDao(NomeAbntDao.class).findNomeAbntByPessoaFisica(dis.getRelacionamentoPessoa().getSubPapel().getPessoa().getId());
			
			dis.setOrientadores(getDao(DiscenteDao.class).findOrientadores(dis.getId()));
			
			if (!ValidatorUtil.isEmpty(nomeAbnt)) {
				abreviaturaAutor = nomeAbnt.getNmAbreviadoAbnt();
			} else {
				abreviaturaAutor = "Não informado";
			}

			discenteAutor = CloneUtil.clone(dis);
			
			discenteDoutor = null;
			if(discenteAutor.getGrauAcademico().isMestradoAcademico()){
				discenteDoutor = getDao(DiscenteDao.class).findByRelPessoaProgramaGrauAcademico(null, discenteAutor.getPessoa().getId(), discenteAutor.getPrograma().getId(), GrauAcademico.DOUTORADO);
			}
			
			discenteAutor.setDataMatricula(null);
			if(discenteDoutor != null){
				discenteDoutor.setDataMatricula(getDao(DiscenteSituacaoCursoDao.class).findDataMatriculaDiscente(discenteDoutor.getId()));
				discenteAutor.setDataMatricula(discenteDoutor.getDataMatricula());
			}
			
		}
		
		preencherComboSituacao();
	}
	
	/**
	 * Método responsável pelo preenchimento do combo referente as informações de curso
	 * 
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	private void preencherComboSituacao() throws ConfiguracaoAmbienteException, Exception{
		if(!isEmpty(discenteAutor.getGrauAcademico())){
			List<DiscenteSituacao> situacoes = getDao(DiscenteSituacaoDao.class).findByGrauTipoSituacaoCodigo(discenteAutor.getGrauAcademico().getId(), true, DiscenteSituacao.CHAR_TITULADO, null);
			List<Curso> cursosAtivos = getDao(CursoDao.class).findAtivosByPrograma(getProgramaAtual().getId(), null);
			boolean cursoSemDoutorado = true;
			comboSituacao = toSelectItens(situacoes, "id", "denominacao") ;	
			for (Curso curso : cursosAtivos) {
				if(curso.getGrauAcademico().isDoutoradoAcademicoOrProfissional())
					cursoSemDoutorado = false;
			}
			
			if(cursoSemDoutorado){
				int index = 0;
				
				for (DiscenteSituacao dSit : situacoes) {
					if(dSit.isSaida() && dSit.isInAssociadoMatricula()){
						comboSituacao.remove(index);
					}
					index++;						
				}
			}
		}else
			comboSituacao = new ArrayList<SelectItem>();
	}

	/**
	 * Método responsável por remover uma produção a um 
	 * trabalho de conclusão  
	 *  
	 */
	public void removerProducaoAssociada(AjaxBehaviorEvent e) {
		
		long idProducao = getParameterLong("id_prod");

		for(int i =0; i < obj.getProducoesAssociadas().size(); i++){
			if(obj.getProducoesAssociadas().get(i).getProducao().getId() == idProducao){
				TrabalhoConclusaoProducao removido = obj.getProducoesAssociadas().remove(i);
				if(removido.getId() > 0)
					obj.getProducoesRemovidas().add(removido);
				break;
			}
		}
	}

	private void validaDocumentos() throws DAOException, NegocioException {
		processador.validaDocumentosEJustificativa(obj);
	}

	/**
	 * Resposável por redirecionar para a próxima aba
	 * 
	 * @return
	 * @throws ParseException 
	 * @throws ArqException 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public String proximaAba(int nrAbaAtual) throws ParseException, ConfiguracaoAmbienteException, ArqException{
		String retorno = null;
		
		validaDadosAba(nrAbaAtual);
			
		abasHabilitadas.put(nrAbaAtual, true);
		
		if(cadastrar(nrAbaAtual))
			retorno = mapAbas.get(nrAbaAtual+1);
		
		if(retorno != null){
			if(nrAbaAtual == 1 && !obj.isConsistente())
				obj.resetDadosObrigatorios();
			
			if(retorno.equalsIgnoreCase(BANCA_EXAMINADORA) && ValidatorUtil.isNotEmpty(discenteAutor))
				discenteAutor.setOrientadores(getDao(DiscenteDao.class).findOrientadores(discenteAutor.getId()));
		}
		
		resetAtividadeAreaLinhaProjeto();
		
		cancelarAlterarOrientador(null);
		
		
		return redirect(retorno);
	}
	
	/**
	 * Responsável por mudar de aba
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws ConfiguracaoAmbienteException 
	 * @throws NegocioException 
	 */
	public String mudarAba(int nrAbaAtual, int nrProxAba) throws DAOException, NegocioException, ConfiguracaoAmbienteException{
		
		String retorno = null;
	
		resetAtividadeAreaLinhaProjeto();
		
		validaDadosAba(nrAbaAtual);
		
		if(abasHabilitadas.get(nrProxAba)){
			if(nrProxAba == 2 && !obj.isConsistente())
				obj.resetDadosObrigatorios();
			retorno = mapAbas.get(nrProxAba);
			
			if(retorno.equalsIgnoreCase(BANCA_EXAMINADORA) && ValidatorUtil.isNotEmpty(discenteAutor))
				discenteAutor.setOrientadores(getDao(DiscenteDao.class).findOrientadores(discenteAutor.getId()));
		}
		
		return redirect(retorno);
	}

	public boolean abaHabilitada(int aba) {
		return abasHabilitadas.get(aba);
	}
	
	/**
	 * Verifica se Area, linha ou projeto de pesquisa é null e inicializa as variaveis
	 */
	private void resetAtividadeAreaLinhaProjeto() {
		if(ValidatorUtil.isEmpty(obj.getAtividadeAtuacao())) 
			obj.setAtividadeAtuacao(new AtividadeAtuacao());
		
		if(isEmpty(obj.getAtividadeAtuacao().getTpVinculo()))
			obj.getAtividadeAtuacao().setTpVinculo(new Long(0));
		
		if(isEmpty(obj.getAtividadeAtuacao().getTipoEntidadeAtuacao()))
			obj.getAtividadeAtuacao().setTipoEntidadeAtuacao(new TipoEntidadeAtuacao());
		
		if(isEmpty(obj.getAtividadeAtuacao().getTipoExpectativaAtuacao()))
			obj.getAtividadeAtuacao().setTipoExpectativaAtuacao(new TipoExpectativaAtuacao());
		
		if(isEmpty(obj.getProducao().getAreaConcentracao()))
			obj.getProducao().setAreaConcentracao(new AreaConcentracaoPrograma());
		
		if(isEmpty(obj.getProducao().getLinhaPesquisa()))
			obj.getProducao().setLinhaPesquisa(new LinhaPesquisa());
		
		if(isEmpty(obj.getProducao().getProjeto()))
			obj.getProducao().setProjeto(new ProjetoPesquisa());
		
		if (isEmpty(obj.getIdioma()))
			obj.setIdioma(new Idioma());
	}
	
	/**
	 * Responsável por carregar os dados para alteração da orientação
	 * 
	 * @param e
	 * @throws DAOException
	 */
	public void preAlterarOrientador(AjaxBehaviorEvent e) throws DAOException {
		alterarOrientacao = true;
		
		orientacaoAux = CloneUtil.clone(orientador.getOrientacao());
		orientacaoAux.setRelacionamentoOrientador(CloneUtil.cloneCloneable(orientacaoAux.getRelacionamentoOrientador()));
	}
	
	/**
	 * Responsável por alterar o orientador do trabalho
	 * 
	 * @param e
	 * @throws DAOException
	 * @throws NegocioException 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public void alterarOrientador(AjaxBehaviorEvent e) throws DAOException, ConfiguracaoAmbienteException, NegocioException {
		
		ListaMensagens lista = validaBancaExaminadora(true);
		
		if(!lista.isEmpty()){
			addMensagensAjax(lista, e.getComponent().getClientId());
			return;
		}
		
		orientador.setOrientacao(orientacaoAux);
		cancelarAlterarOrientador(null);
		
		int index = discenteAutor.getOrientadores().indexOf(orientador.getOrientacao());
		discenteAutor.getOrientadores().remove(index);
		discenteAutor.getOrientadores().add(index, orientador.getOrientacao());
		
	}
	
	/**
	 * Responsável por cancelar a alteração do orientador do trabalho
	 * 
	 * @param e
	 * @throws DAOException
	 */
	public void cancelarAlterarOrientador(AjaxBehaviorEvent e) {
		alterarOrientacao = false;
		orientacaoAux = null;
	}

	/**
	 * Método responsável por adicionar membros a uma banca examinadora via ajax
	 * 
	 * @param e
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void addMembroBanca(AjaxBehaviorEvent e) throws DAOException, NegocioException {
		
		membroBancaExaminadora.setPrograma(getProgramaAtual());
		PessoaCategoriaProgramaHelper.fillPessoaCategoriaPrograma(membroBancaExaminadora);
		
		if(validateAddMembroBanca(e)){
			obj.getMembrosBancaExaminadora().add(membroBancaExaminadora);
			membroBancaExaminadora = new BancaExaminadora();
			membroBancaExaminadora.init();
		}
	}
	
	/**
	 * Valida os dados do membro a ser inserido
	 * @param e
	 * @return
	 * @throws NegocioException 
	 * @throws DAOException 
	 */
	private boolean validateAddMembroBanca(AjaxBehaviorEvent e) throws DAOException, NegocioException {
		
		ListaMensagens lista = new ListaMensagens();

		processador.validaAddMembro(membroBancaExaminadora, discenteAutor, orientador, obj, lista);
		
		if(!lista.isEmpty())
			addMensagensAjax(lista, e.getComponent().getClientId());
		
		return lista.isEmpty();
	}

	/**
	 * Método responsável por remover membros de uma banca examinadora via ajax
	 * 
	 * @param e
	 */
	public void removerMembroBanca(AjaxBehaviorEvent e) {
		
		long idRelacionamento = getParameterLong("id_relacionamento");
	
		for (int i = 0; i < obj.getMembrosBancaExaminadora().size(); i++) {
			if(obj.getMembrosBancaExaminadora().get(i).getRelacionamentoPessoa().getId() == idRelacionamento){
				BancaExaminadora removido = obj.getMembrosBancaExaminadora().remove(i);

				if(removido.getId() > 0){
					if(obj.getMembrosBancaExaminadoraRemovidos() ==  null)
						obj.setMembrosBancaExaminadoraRemovidos(new ArrayList<BancaExaminadora>());
					obj.getMembrosBancaExaminadoraRemovidos().add(removido);
				}
				break;
			}
		}
	}
	
	/**
	 * Valida a adição de um financiador ao trabalho de conclusão
	 * @return
	 * @throws NegocioException 
	 * @throws DAOException 
	 */
	private boolean validateAddFinanciador(AjaxBehaviorEvent e) throws DAOException, NegocioException{

		ListaMensagens listaMensagem = new ListaMensagens();
		
		processador.validaAddFinanciador(obj, trabalhoConclusaoFinanciador, listaMensagem);
		
		if(!listaMensagem.isEmpty()){
			addMensagensAjax(listaMensagem, e.getComponent().getClientId());
		}
		
		return listaMensagem.isEmpty();
	}

	/**
	 * Responsável por adicionar um Financiador associado a um trabalho de conclusão
	 * 
	 * @param e
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void addFinanciador(AjaxBehaviorEvent e) throws DAOException, NegocioException {
		
		if(!validateAddFinanciador(e)){
			return;
		}
		
		TrabalhoConclusaoFinanciador financiador = new TrabalhoConclusaoFinanciador();
		financiador.setQtMeses(trabalhoConclusaoFinanciador.getQtMeses());
		financiador.setProgramaFinanciador(getGenericDao().findByPrimaryKey(ProgramaFinanciador.class,	trabalhoConclusaoFinanciador.getProgramaFinanciador().getId()));
		
		Pessoa p = financiador.getProgramaFinanciador().getFinanciador().getPapelPessoa().getPessoa();
		if(p.getPais() == null || p.getPais().isPaisBrasil()){
			p.setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class).findByPessoaTipoIdentificador(p.getId(), TipoIdentificadorRegistrado.CNPJ));
		}else{
			p.setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class).findByPessoaTipoIdentificador(p.getId(), TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL));
		}
		
		obj.getFinanciadores().add(financiador);
		
		trabalhoConclusaoFinanciador = new TrabalhoConclusaoFinanciador();
		trabalhoConclusaoFinanciador.init();
	}

	/**
	 * Responsável por remover um financiador
	 * 
	 * @param e
	 */
	public void removerFinanciador(AjaxBehaviorEvent e) {
		
		long idProgramaFinanciador = getParameterLong("id_programa_financiador");

		for(int i =0; i < obj.getFinanciadores().size(); i++){
			if(obj.getFinanciadores().get(i).getProgramaFinanciador().getId() == idProgramaFinanciador){
				TrabalhoConclusaoFinanciador removido = obj.getFinanciadores().remove(i);
				if(removido.getId() > 0){
					if(obj.getFinanciadoresRemovidos() == null)
						obj.setFinanciadoresRemovidos(new ArrayList<TrabalhoConclusaoFinanciador>());
					obj.getFinanciadoresRemovidos().add(removido);
				}
				break;
			}
		}
	}

	/**
	 * Seleciona uma area de concentração no combo
	 * @param e
	 * @throws DAOException
	 */
	public void selecionaAreaConcentracaoContexto(AjaxBehaviorEvent e) throws DAOException {
		obj.getProducao().setLinhaPesquisa(new LinhaPesquisa());
		obj.getProducao().setProjeto(new ProjetoPesquisa());
	}
	
	/**
	 * Associa a linha de pesquisa ao trabalho de conclusão
	 * 
	 * @param e
	 * @throws DAOException
	 */
	public void selecionaLinhaPesquisaContexto(AjaxBehaviorEvent e) throws DAOException {
		if (!ValidatorUtil.isEmpty(obj.getProducao().getLinhaPesquisa())) {
			obj.getProducao().setLinhaPesquisa(getGenericDao().findByPrimaryKey(obj.getProducao().getLinhaPesquisa()));			
		} else {			
			obj.getProducao().setLinhaPesquisa(new LinhaPesquisa());			
		}
		
		obj.getProducao().setProjeto(new ProjetoPesquisa());
	}

	/**
	 * Responsável por recuperar todos os projetos de pesquisa
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getProjetosPesquisaContexto() throws Exception {	
		
		List<ProjetoPesquisa> projetos = null;
		
		if(somenteAssociadoDiscente && discenteAutor.getRelacionamentoPessoa().getId() > 0){
			projetos = projetoDao.findByCategoriaPrograma(0, obj.getProducao().getLinhaPesquisa().getId(), discenteAutor.getId(),  0, 0,0,0);
		}else{
			if(obj.getProducao().getLinhaPesquisa().getId() > 0){
				projetos = getDao(ProjetoPesquisaDao.class).findByLinhaArea(0, obj.getProducao().getLinhaPesquisa().getId(), 0, getProgramaAtual().getId());
			}else{
				projetos = getDao(ProjetoPesquisaDao.class).findByProgramaCriadoAteDataAno(getProgramaAtual().getId(), obj.getProducao().getDataProducao(), 0);
			}
		}
		
		if(!projetos.contains(obj.getProducao().getProjeto()))
			obj.getProducao().setProjeto(new ProjetoPesquisa());
		
		return toSelectItens(projetos, "id","nome");
	}

	/**
	 * Método responsável por retornar todas as áreas de concentração
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasConcentracaoContexto() throws ConfiguracaoAmbienteException, Exception{
		return toSelectItens(getDao(AreaConcentracaoProgramaDao.class).findByProgramaCriadoAteDataAno(getProgramaAtual().getId(), obj.getProducao().getDataProducao(), 0), "id", "nome");
	}
	
	/**
	 * Responsável por recuperar todas as linhas de pesquisa
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getLinhasPesquisaContexto() throws Exception {
		
		if(isEmpty(obj.getProducao().getAreaConcentracao())) 
			obj.getProducao().setAreaConcentracao(new AreaConcentracaoPrograma());

		List<LinhaPesquisa> linhas = null;
		
		if(obj.getProducao().getAreaConcentracao().getId() > 0){
			linhas = getDao(LinhaPesquisaDao.class).findByAreaConcentracao(obj.getProducao().getAreaConcentracao().getId());
		}else{
			linhas = getDao(LinhaPesquisaDao.class).findByProgramaCriadoAteDataAno(getProgramaAtual().getId(), obj.getProducao().getDataProducao(), 0);
		}
		
		for(LinhaPesquisa l : linhas) {	
			
			if(CalendarUtil.isAnteriorDataAtual(l.getDhFim()) && !ValidatorUtil.isEmpty(l.getDhFim())){
				l.setNome(l.getNome()+" (INATIVO)");
			}else {
				l.setNome(l.getNome()+" (ATIVO)");
			}		
		}		
		
		return toSelectItens(linhas, "id", "nome");
	}

	/**
	 * Método responsável por recuperar todos os idiomas
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAllIdiomas() throws DAOException, Exception {
		return toSelectItens(getDao(IdiomaDao.class).findAllIdioma(), "id","nmIdioma");
	}

	/**
	 * Método responsável pela seleção de todos os tipos de vínculo e selecionar no combo
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getAllComboTipoVinculo() throws Exception {

		Collection<SelectItem> itens = new ArrayList<SelectItem>();

		for (TipoVinculo tv : TipoVinculo.tiposExibicao()) {
			SelectItem item = new SelectItem();
			item.setLabel(tv.getDenominacao());
			item.setValue(Long.parseLong(tv.getId() + ""));
			itens.add(item);
		}

		return itens;
	}

	/**
	 * Método responsável por retornar todos os tipos de entidade de atuação e selecionar no combo
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAllComboTipoEntidadeAtuacao() throws DAOException, Exception {
		return toSelectItens(getGenericDao().findAll(TipoEntidadeAtuacao.class), "id", "nmTipoEntidade");
	}

	/**
	 * Método responsável por retornar todos os tipos de expectativa de atuação e selecionar no combo
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAllComboTipoExpectativaAtuacao() throws DAOException, Exception {
		return toSelectItens(getDao(TipoExpectativaAtuacaoDao.class).findAllAtivos(), "id","nmExpectativaAtuacao");
	}
	
	/**
	 * Responsável por remover um arquivo anexado
	 */
	public void removerAnexo() {
		obj.setArquivo(null);
		obj.setIdArquivo(null);
	}
	
	/**
	 * Método responsável pelo autocomplete para selecionar uma Produção
	 * do Autor
	 * 
	 * @param nome
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public List<SelectItem> autocompleteProducaoAutor(String nome) throws ConfiguracaoAmbienteException, Exception {		
		return toSelectItens(getDao(ProducaoDao.class).findProducaoByAutor(nome,discenteAutor.getId(), getProgramaAtual().getId()), "id", "nome");
	}

	/**
	 * Método responsável por adicionar um arquivo a ser anexado
	 * 
	 * @return
	 * @throws Exception
	 */
	public String adicionarAnexo() throws Exception {
		
		if(!arquivoMBean.validateDocumento(anexo))
			return null;
		
		obj.setArquivo(new Arquivo(anexo));
		addMensagemInformacao("Documento anexado com sucesso.");
		
		return mapAbas.get(6);
	}
	
	/**
	 * Verifica se é permitido alterar a data de matricula do doutorado
	 * 
	 * @return
	 */
	public boolean isPermiteAlterarDataMatricula(){
		return (discenteDoutor == null);
	}
	
	public boolean isDesabilitarAlteracaoDadosOutrasIes(TrabalhoConclusao t) throws DAOException {		
		return  getProgramaIesAtual()!=null && getProgramaIesAtual().getPrincipal() !=null && !getProgramaIesAtual().getPrincipal() && //É coordenador local 
				getProgramaIesAtual().getInstituicaoEnsino().getId() != t.getProducao().getInstituicaoEnsino().getId() && //Alterando trabalho que não é da Ies do Coordenador
				!isPermiteCoordLocalAlterarTrabalhosOutrasIes();
	}
	
	/**
	 * Verifica se está na ultima aba do cadastro
	 * @return
	 */
	public boolean ultimaAba(int nrAba){
		return (mapAbas.size() - nrAba) == 1;
	}
	
	public FormularioProducao getFormulario() {
		return formulario;
	}

	public void setFormulario(FormularioProducao formulario) {
		this.formulario = formulario;
	}

	public String getAbreviaturaAutor() {
		return abreviaturaAutor;
	}

	public void setAbreviaturaAutor(String abreviaturaAutor) {
		this.abreviaturaAutor = abreviaturaAutor;
	}

	public Map<Integer, Boolean> getAbasHabilitadas() {
		return abasHabilitadas;
	}

	public void setAbasHabilitadas(Map<Integer, Boolean> abasHabilitadas) {
		this.abasHabilitadas = abasHabilitadas;
	}

	public BancaExaminadora getMembroBancaExaminadora() {
		return membroBancaExaminadora;
	}

	public void setMembroBancaExaminadora(
			BancaExaminadora membroBancaExaminadora) {
		this.membroBancaExaminadora = membroBancaExaminadora;
	}

	public TrabalhoConclusaoFinanciador getTrabalhoConclusaoFinanciador() {
		return trabalhoConclusaoFinanciador;
	}

	public void setTrabalhoConclusaoFinanciador(
			TrabalhoConclusaoFinanciador trabalhoConclusaoFinanciador) {
		this.trabalhoConclusaoFinanciador = trabalhoConclusaoFinanciador;
	}

	public Discente getDiscenteAutor() {
		return discenteAutor;
	}

	public void setDiscenteAutor(Discente discenteAutor) {
		this.discenteAutor = discenteAutor;
	}

	public TrabalhoConclusaoOrientador getOrientador() {
		return orientador;
	}

	public void setOrientador(TrabalhoConclusaoOrientador orientador) {
		this.orientador = orientador;
	}

	public boolean isAceitacaoTermos() {
		return aceitacaoTermos;
	}

	public void setAceitacaoTermos(boolean aceitacaoTermos) {
		this.aceitacaoTermos = aceitacaoTermos;
	}

	public UploadedFile getAnexo() {
		return anexo;
	}

	public void setAnexo(UploadedFile anexo) {
		this.anexo = anexo;
	}
	
	public boolean isAlterarOrientacao() {
		return alterarOrientacao;
	}

	public void setAlterarOrientacao(boolean alterarOrientacao) {
		this.alterarOrientacao = alterarOrientacao;
	}

	public Orientacao getOrientacaoAux() {
		return orientacaoAux;
	}

	public void setOrientacaoAux(Orientacao orientacaoAux) {
		this.orientacaoAux = orientacaoAux;
	}

	public boolean isSomenteAssociadoDiscente() {
		return somenteAssociadoDiscente;
	}

	public void setSomenteAssociadoDiscente(boolean somenteAssociadoDiscente) {
		this.somenteAssociadoDiscente = somenteAssociadoDiscente;
	}
	
	public List<SelectItem> getComboSituacao() {
		return comboSituacao;
	}

	public void setComboSituacao(List<SelectItem> comboSituacao) {
		this.comboSituacao = comboSituacao;
	}

	public Producao getProducaoAssociada() {
		return producaoAssociada;
	}

	public void setProducaoAssociada(Producao producaoAssociada) {
		this.producaoAssociada = producaoAssociada;
	}

}
