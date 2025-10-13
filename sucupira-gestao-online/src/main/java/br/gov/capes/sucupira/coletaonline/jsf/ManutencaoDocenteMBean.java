package br.gov.capes.sucupira.coletaonline.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.ContentNotFoundException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.InstituicaoEnsinoDao;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dao.TituloPessoaFisicaDao;
import br.gov.capes.corporativo.dao.VinculoEmpregoDao;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.saclegado.dao.SicaBolsaDao;
import br.gov.capes.sucupira.coletaonline.dao.AutorProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.BancaExaminadoraDao;
import br.gov.capes.sucupira.coletaonline.dao.CategoriaDocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteAfastamentoDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteRelacionamentoCategoriaDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteTurmaDao;
import br.gov.capes.sucupira.coletaonline.dao.MembroProjetoDao;
import br.gov.capes.sucupira.coletaonline.dao.OrientacaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TurmaDao;
import br.gov.capes.sucupira.coletaonline.dominio.AssociacaoDocenteMinterDinter;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteRelacionamentoCategoria;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteTurma;
import br.gov.capes.sucupira.coletaonline.dominio.MembroProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.dto.ProgramaIesCategoriaDocente;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorCadastroDocente;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaMinterDinterDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.SicaBolsaPessoa;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;

/**
 * MBean responsável pela listagem dos docentes, bem como a desvinculação.
 * 
 * @author Jusabe Samuel
 *
 */
@Named
@SessionScoped
public class ManutencaoDocenteMBean extends ProgramaIesMBean<Docente>{
	
	private static final long serialVersionUID = 6706804937347036642L;

	public final static String LISTAGEM = "/coleta_online/manutencaoDocente/listaDocente";
	public final static String VISUALIZAR_DOCENTE = "/coleta_online/manutencaoDocente/viewDocente";
	public final static String FORM_VINCULO = "/coleta_online/manutencaoDocente/formVinculo";
	public final static String GERENCIAR_REFERENCIAS = "/coleta_online/manutencaoDocente/gerenciarReferencias";
	
	private final static String TRANSACAO = "coletaOnline.docentes.gerenciar";
	private final static String TRANSACAO_REFERENCIAS = "coletaOnline_docentes_gerenciarReferencias";
	
	/** Responsável pelas operações de persistência referentes ao cadastro de Docente */
	@EJB
	private ProcessadorCadastroDocente processadorDocente;

	@Inject
	private MembroProjetoDao membroProjetoDao;

	@Inject
	private OrientacaoDao orientacaoDao;
	
	/** Variáveis usadas nos filtros */
	private boolean checkDocente, checkCategoria, checkBolsaProdutividade, checkInstituicao, checkMinterDinter, checkPeriodo, checkAno;
	private String nomeDocente, bolsaProdutividade;
	private long idCategoria;
    private long iesConsulta;
	private List<SelectItem> comboMinterDinter;
    private List<SelectItem> comboIes;
	private List<SelectItem> comboCategoria;
    private InstituicaoEnsino ies;
	
	/** Variáveis usadas como parametro na consulta */
	private String nomeDocenteConsulta, bolsaProdutividadeConsulta;
	private long idCategoriaConsulta, minterDinterConsulta;
	private ProgramaMinterDinter programaMinterDinter;
	private int ano;
	
	/** Indica se o programa está em rede */
	private boolean programaEmRede;

    private LinkedHashMap<Long, List<Docente>> mapDocentes;
	
	/** Coleção dos docentes retornados da consulta */
	private List<Docente> docentes;
	
	/** Map para visualização da atuação do discente fora do programa */
	private Map<String, Map<String, Map<String, String>>> mapAtuacaoExterna;
	
	/** Representa uma lista de Instituições de Ensino em atuação */
	private List<InstituicaoEnsino> instituicoesEnsinoOutrasAtuacoes;
	
	/** Representa um mapa dos Discentes em atuação no programa */
	private Map<Long, List<Programa>> mapaAtuacaoDiscenteIes;
	
	/** Representa um mapa dos Participantes Externos em atuação no programa */
	private Map<Long, List<Programa>> mapaAtuacaoParticipanteExternoIes;
	
	/** Variável usada para o ano da pesquisa */
	private int anoReferencias;
		
	/** Variável usada para listar as turmas e seus respectivos níveis de ensino */
	private Map<Long, String> mapaTurmas;
	
	/** Indica se o caso de uso é a consulta geral do docente, pela DAV */
	private boolean consultaGeral;
	
	/** Data da desvinculação do docente */
	private Date dataVinculo;
	
	/** Categoria selecionada para a funcionalidade de vincular */
	private CategoriaDocente categoriaVincular;
	
	/** Indica se a ação é de vincular ou de desvincular */
	private boolean vincular;
	
	private Date dataInicial;
	private Date dataFinal;
	
	private boolean existeHistoricoTransferenciaDocente;
	private boolean isProgramaAtivo;
	/**
	 * Inicializa os dados da listagem dos Docentes
	 */
	public void resetDadosListagem(){
		
		programaEmRede = false;
		consultaGeral = true;
		
		checkDocente = false;
		checkCategoria = false;
		checkBolsaProdutividade = false;
        checkInstituicao = false;
        checkMinterDinter = false;
        ies = new InstituicaoEnsino();
		
		nomeDocente = "";
		bolsaProdutividade = "";
		idCategoria = 0;
		
		comboCategoria = new ArrayList<SelectItem>();
		comboMinterDinter = new ArrayList<SelectItem>();
		mapaTurmas = new HashMap<Long, String>();
		programaMinterDinter = new ProgramaMinterDinter();
		
		categoriaVincular = new CategoriaDocente();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
	}
	
	/**
	 * Ponto de entrada para a listagem dos docentes
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 * @author césar.awawdeh
	 * 19/04/22 - Redmine 41911 - Melhoria para não trazer marcado o combo da IES, quando o usuário logado for o coordenador principal de um programa em rede.
	 */
	public String entrarListagem() throws ConfiguracaoAmbienteException, Exception{
		checkTransacao(TRANSACAO);
		
		resetDadosListagem();
		consultaGeral = false;
		programaEmRede = getDao(ProgramaInstituicaoEnsinoDao.class).findProjetadoByPrograma(getProgramaAtual().getId(),null, null).size() > 1;
		
		ano = CalendarUtil.getAnoAtual();
        List<InstituicaoEnsino> listaIes = getDao(ProgramaInstituicaoEnsinoDao.class).findProjetadoByPrograma(getProgramaAtual().getId(), null, null);
        comboIes = toSelectItens(listaIes, "id", "nmPessoa");
		comboCategoria = toSelectItens(getDao(CategoriaDocenteDao.class).findAllAtivos(), "id", "denominacao");
		comboMinterDinter = toSelectItens(getDao(ProgramaMinterDinterDao.class).findPropostasByProgramaIesSemVigencia(getProgramaIesAtual().getId()), "id", "descricao");

        if (listaIes.size() == 1){
            checkInstituicao = true;
            ies = listaIes.iterator().next();
        } else {
            if(!isIesPrincipal()) {
                checkInstituicao = true;
            	ies = getProgramaIesAtual().getInstituicaoEnsino();
            }
        }
		
		return redirect(realizarConsulta());
	}
	
	/**
	 * Método responsável por validar os filtros para a consulta do docente
	 * 
	 * @return
	 */
	private boolean validateConsulta(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequiredFiltroBusca(ano, "Ano", lista);
		
		if(checkDocente)
			ValidatorUtil.validateRequiredFiltroBusca(nomeDocente, "Docente", lista);
		if(checkInstituicao)
			ValidatorUtil.validateRequiredFiltroBusca(ies.getId(), "Ies", lista);		
		if(checkCategoria)
			ValidatorUtil.validateRequiredFiltroBusca(idCategoria, "Categoria", lista);
		if(checkBolsaProdutividade)
			ValidatorUtil.validateRequiredFiltroBusca(bolsaProdutividade, "Bolsa de Produtividade e Pesquisa", lista);
		if(checkMinterDinter)
			ValidatorUtil.validateRequiredFiltroBusca(programaMinterDinter, "Projeto Minter/Dinter/Turma Fora de Sede - Instituição Receptora", lista);

		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por realizar a consulta dos docentes
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String realizarConsulta() throws DAOException{
		checkTransacao(TRANSACAO);
		
		if(!validateConsulta())
			return null;
		
		nomeDocenteConsulta = null;
		bolsaProdutividadeConsulta = null;
		idCategoriaConsulta = 0;
        iesConsulta = 0;
        minterDinterConsulta = 0;
        
        if (!checkInstituicao)        
        	ies.setId(0);
		
		if(checkDocente)
			nomeDocenteConsulta = nomeDocente;
		if(checkCategoria)
			idCategoriaConsulta = idCategoria;
		if(checkBolsaProdutividade)
			bolsaProdutividadeConsulta = bolsaProdutividade;

        if (checkInstituicao || ies.getId() > 0)
            iesConsulta = ies.getId();
        
		if (checkMinterDinter)
			minterDinterConsulta = programaMinterDinter.getId();
		
		getPaginacao().setPaginaAtual(1);
		setIsProgramaAtivo();
		carregarDadosListagem();

        if (mapDocentes.isEmpty())
            addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return LISTAGEM;
	}
	
	/**
	 * Método que carrega os dados da listagem na paginação
	 * 
	 * @throws DAOException 
	 */
	@Override
	public void carregarDadosListagem() throws DAOException{
        mapDocentes = new LinkedHashMap<Long, List<Docente>>();
		
		Boolean permiteCoordenadorLocalVisualizarDadosOutrasIes = ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.PERMITE_COORD_LOCAL_VISUALIZAR_DADOS_OUTRAS_IES);
		if( getProgramaIesAtual()!=null && getProgramaIesAtual().getPrincipal() !=null && ! getProgramaIesAtual().getPrincipal() && ! permiteCoordenadorLocalVisualizarDadosOutrasIes ) {
            iesConsulta = getProgramaIesAtual().getInstituicaoEnsino().getId();
		}
		Boolean programaEmRedeCoordenadorPrincipal = false;
		if(isIesPrincipal()) {
			programaEmRedeCoordenadorPrincipal = true;
		}
		
		
		docentes = getDao(DocenteDao.class).findGeral(ano, getProgramaAtual().getId(), nomeDocenteConsulta, idCategoriaConsulta > 0 ? Arrays.asList(idCategoriaConsulta) : null, iesConsulta, bolsaProdutividadeConsulta, minterDinterConsulta, getPaginacao(), programaEmRedeCoordenadorPrincipal);
		if(!docentes.isEmpty())
			getDao(DocenteRelacionamentoCategoriaDao.class).fillCategorias(docentes, ano, false);

        for(Docente d : docentes){
            if(!mapDocentes.containsKey(d.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getId()))
                mapDocentes.put(d.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getId(), new ArrayList<Docente>());

            mapDocentes.get(d.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getId()).add(d);
        }

	}

    public boolean isIesPrincipal(){
        if (getProgramaIesAtual().getPrincipal()!=null)
            return getProgramaIesAtual().getPrincipal();
        return false;
    }
	
	/**
	 * Responsável por voltar para a página de listagem dos Docentes
	 * 
	 * @return
	 */
	public String voltarListagem(){
		return redirect(LISTAGEM);
	}
	
	/**
	 * Carrega os dados do vinculo para desvinculação do Docente
	 * 
	 * @param idRelPessoa
	 * @throws DAOException 
	 * @throws ContentNotFoundException 
	 */
	public String preVinculo() throws DAOException, ContentNotFoundException{
		checkTransacao(TRANSACAO);
		
		long idDocente = getParameterLong("id_docente");
		
		getGenericDao().checkExitencia(Docente.class, idDocente);
		
		obj = getGenericDao().findByPrimaryKey(Docente.class, idDocente);
		
		obj.setCategorias(getDao(DocenteRelacionamentoCategoriaDao.class).findByDocenteAno(obj.getId(), 0, false));
		
		obj.setVinculoAtual(getDao(VinculoEmpregoDao.class).findByRelPessoaPrograma(obj.getRelacionamentoPessoa().getId(), 
																					obj.getProgramaInstituicaoEnsino().getPrograma().getId()));
		if(obj.getVinculoAtual() == null){
			addMensagemErro("O docente não possui vínculo. Favor contactar a CAPES.");
			return "";
		}
		
		vincular = !obj.isVinculado();
		
		dataVinculo = null;
		
		return FORM_VINCULO;
	}
	
	
	/**
	 * Método responsável por desvincular o docente
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public String desvincular() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO);		
		
		if(!validateDesvincular())
			return null;
		
		processadorDocente.atualizarVinculo(obj, null, dataVinculo, null);
		addMensagemInformacao("O docente foi desvinculado com sucesso.");
		
		if(getDao(DocenteTurmaDao.class).findQtdParticipacaoByCategoriaPrograma(0, 0, obj.getId(), 0, 0, CalendarUtil.getAno(dataVinculo), true) > 0) 
			addMensagemAviso("ATENÇÃO! O docente possui referência(s) em turma(s) no ano da data informada.");		
		
		resetDadosListagem();
		
		return realizarConsulta();
	}
	
	public boolean isMostrarReferencia() {

		Date dataAtual = new Date();
		
		if (dataVinculo == null)
			return false;

		if (dataVinculo.after(dataAtual))
			return false;

		if(validaDataParticipacoesProjetoPesquisaOrientacao())
			return true;

		return false;
	}
	
	public String getAlertaReferencia(){
		
    	if(ValidatorUtil.isNotEmpty(obj)) {
    		
    		long projetos = membroProjetoDao.findQtdParticipacaoByCategoriaPrograma(0, obj.getId(), 0, 0, 0, obj.getVinculoAtual().getDataFim());
    		long orientacoes = orientacaoDao.findQntOrientacaoByCategoriaPrograma(obj.getId(), 0, 0, obj.getPrograma().getId(), obj.getVinculoAtual().getDataFim());
    		
			if(orientacoes > 0 && projetos > 0)
				return "ATENÇÃO! Ao concluir essa operação, o(s) vinculo(s) do docente em projetos(s) de pesquisa e (co)orientação(ões) será(ão) finalizado(s). Deseja realmente continuar?";
			
			if ( orientacoes > 0)
				return "ATENÇÃO! Ao concluir essa operação, o(s) vinculo(s) do docente em (co)orientação(ões) será(ão) finalizado(s). Deseja realmente continuar?";
			
			if( projetos > 0 )
				return "ATENÇÃO! Ao concluir essa operação, o(s) vinculo(s) do docente em projetos(s) de pesquisa será(ão) finalizado(s). Deseja realmente continuar?";
	    }
		return null;
	}
	
	private boolean validaDataParticipacoesProjetoPesquisaOrientacao() {
		
		ListaMensagens lista = new ListaMensagens();
		
		List<MembroProjeto> membros= getDao(MembroProjetoDao.class).findByProgramaDocente(obj.getId(), obj.getPrograma().getId());
		List<Orientacao> orientacoes = getDao(OrientacaoDao.class).findOrientacaoByCategoriaPrograma(obj.getId(), 0, 0, obj.getPrograma().getId(), dataVinculo);
		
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
	
	
	
	/**
	 * Valida a desvinculação do docente
	 * @return
	 */
	private boolean validateDesvincular(){
		
		ListaMensagens lista = new ListaMensagens();		
		
		if(ValidatorUtil.validateRequired(dataVinculo, "Fim do Vínculo", lista)){
			ValidatorUtil.validaDataMaiorDataAtual(dataVinculo, "Fim do Vínculo", lista);
		
			if(isEmpty(obj.getCategorias())){
				
				lista.addErro("É preciso que haja pelo menos uma categoria associada ao docente.");
				
			}else{
				
				for(DocenteRelacionamentoCategoria drc : obj.getCategorias()){
					if(!CalendarUtil.isOrdemTemporal(drc.getDtInicio(), dataVinculo, true)){
						lista.addErro("Favor informar uma data de fim de vínculo que seja maior ou igual a todas as datas de início de categoria.");
						break;
					}
				}
				
			}
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Método responsável por desvincular o Docente
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws NegocioException 
	 * @throws ContentNotFoundException 
	 */
	public String vincular() throws DAOException, NegocioException, ContentNotFoundException{
		checkTransacao(TRANSACAO);
		
		if(!validateVincular())
			return null;
		
		obj.getVinculoAtual().setDataFim(null);
		
		
		processadorDocente.atualizarVinculo(obj, dataVinculo, null, categoriaVincular);
		
		addMensagemInformacao("O docente foi vinculado com sucesso.");
		
		resetDadosListagem();
		
		return realizarConsulta();
	}
	
	/**
	 * Valida a desvinculação do docente
	 * @return
	 */
	private boolean validateVincular(){
		
		ListaMensagens lista = new ListaMensagens();		
		
		ValidatorUtil.validateRequired(categoriaVincular, "Categoria", lista);
		
		if(ValidatorUtil.validateRequired(dataVinculo, "Início do Vínculo", lista)){
			ValidatorUtil.validaDataMaiorDataAtual(dataVinculo, "Início do Vínculo", lista);
		
			for(DocenteRelacionamentoCategoria drc : obj.getCategorias()){
				if(!CalendarUtil.isOrdemTemporal(drc.getDtFim(), dataVinculo, true)){
					lista.addErro("Favor informar uma data de início de vínculo que seja maior ou igual a todas as datas de início de categoria.");
					break;
				}
			}
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por remover um Docente
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public String removerDocente() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO);
		
		Long idDocente = getParameterLong("id_docente");
			
		Docente docente = getGenericDao().findByPrimaryKey(Docente.class, idDocente);
		
		if(docente != null){
			processadorDocente.removerDocente(docente);
		}
		
		addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Docente");		
		
		return realizarConsulta();
	}
	
	/**
	 * Método responsável por carregar os dados do Docente para visualização
	 * 
	 * @throws DAOException
	 * @throws ContentNotFoundException 
	 */
	public void visualizarDocente() throws DAOException, ContentNotFoundException{
		checkTransacao(TRANSACAO, "coletaOnline.docentes.visualizar");
		
		long idDocente = getParameterLong("id_docente");
		
		getGenericDao().checkExitencia(Docente.class, idDocente);
		
		obj = getGenericDao().findByPrimaryKey(Docente.class, idDocente);
		
		obj.setPessoaFisica(new PessoaFisica());
		
		obj.setCategorias(getGenericDao().findByField(DocenteRelacionamentoCategoria.class, "docente.id", obj.getId(), "dtInicio", "asc"));
		
		obj.setVinculoAtual(getDao(VinculoEmpregoDao.class).findByRelPessoaPrograma(obj.getRelacionamentoPessoa().getId(), obj.getProgramaInstituicaoEnsino().getPrograma().getId()));
		
		obj.getPessoa().setCorreioEletronico(getDao(CorreioEletronicoDao.class).findProjetadoByPessoa(obj.getPessoa().getId()));
		
		obj.getPessoa().setIdentificadoresRegistrados(getDao(IdentificadorRegistradoDao.class).findAllIdentificadores(obj.getPessoa().getId()));
		
		obj.getPessoaFisica().setTituloPessoaFisica(getDao(TituloPessoaFisicaDao.class).findProjetadoTituloMaisRecenteByPessoa(obj.getPessoa().getId()));
		
		obj.setAssociacaoDocenteMinterDinters(getGenericDao().findByField(AssociacaoDocenteMinterDinter.class, "docente.id", obj.getId()));
		
		obj.setSicaBolsaPessoa(new SicaBolsaPessoa());
		obj.getSicaBolsaPessoa().setPessoa(obj.getPessoaFisica());
		obj.getSicaBolsaPessoa().setSicaBolsa(getDao(SicaBolsaDao.class).findByDocumento(obj.getPessoa().getCPFouPassaporte().getNumeroIdentificadorRegistrado()));
		
		 List<NomeAbnt> abreviaturas = new ArrayList<NomeAbnt>();
		 abreviaturas = getDao(NomeAbntDao.class).findProjetadoByPessoaFisica(obj.getPessoa().getId());
		 
		 boolean existeAbreviaturaPrincipal = false;
		 for(NomeAbnt n : abreviaturas){
			if(!existeAbreviaturaPrincipal && n.getInPrincipal().equals('S')){
				n.setNomeAbntPrincipal(n.getInPrincipal().equals('S'));
				existeAbreviaturaPrincipal = true;
			}
			else{
				n.setNomeAbntPrincipal(false);
			}
		}
		
		obj.getPessoaFisica().setNomesAbreviados(abreviaturas);
		
		int anoAtual = ano;
		
		obj.setAfastamentos(getDao(DocenteAfastamentoDao.class).findProjetadoByDocente(obj.getId()));
		
		obj.setOrientacoes(getDao(OrientacaoDao.class).findByProgramaDocenteAno(obj.getProgramaInstituicaoEnsino().getPrograma().getId(),
																				obj.getId(),
																				anoAtual,true));
		
		obj.getOrientacoes().addAll(getDao(OrientacaoDao.class).findByProgramaDocenteAno(obj.getProgramaInstituicaoEnsino().getPrograma().getId(),
				obj.getId(),
				anoAtual,false));		
		
		obj.setDocentesTurma(getDao(DocenteTurmaDao.class).findDocenteTurmaProjetadoByDocente(0,	obj.getRelacionamentoPessoa().getId(), 
																								obj.getProgramaInstituicaoEnsino().getPrograma().getId(),
																								anoAtual));
		
		obj.setProjetos(getDao(ProjetoPesquisaDao.class).findByCategoriaPrograma(anoAtual, 0, obj.getId(), 0, 0,0));
		
		obj.setProducoes(getDao(ProducaoDao.class).findQuantitativoProducaoByRelacionamento(0,obj.getRelacionamentoPessoa().getId(), 
																							obj.getProgramaInstituicaoEnsino().getPrograma().getId(),
																							anoAtual));
		
		obj.setTrabalhosConclusao(getDao(TrabalhoConclusaoDao.class).findByMembroBanca(	obj.getRelacionamentoPessoa().getId(), 
																						obj.getProgramaInstituicaoEnsino().getPrograma().getId(),
																						anoAtual));
		
		obj.setQuantitativosDocente(QuantitativoHelper.getHistoricoQuantitativos(obj, obj.getProgramaInstituicaoEnsino().getPrograma(), null, 5));
		
		obj.getProgramaInstituicaoEnsino().getPrograma().setRede(getDao(ProgramaDao.class).isProgramaEmAssociacao(obj.getProgramaInstituicaoEnsino().getPrograma().getId()));
		
		this.existeHistoricoTransferenciaDocente = obj.getAssociacoesDocente().size()>1?true:false; 
		
		preencherOutrasAtuacoes(obj.getProgramaInstituicaoEnsino().getPrograma().getId(), anoAtual);
		
	}
	
	/**
	 * Responsável por preencher as atuações do Docente em outros programas
	 * 
	 * @param idPrograma
	 * @throws DAOException
	 */
	@SuppressWarnings("unchecked")
	private void preencherOutrasAtuacoes(long idPrograma, int anoAtual) throws DAOException{
		mapAtuacaoExterna = new HashMap <String, Map<String, Map<String, String>>>();

		Long idPessoa = obj.getPessoa().getId();
		if(anoAtual == 0)
			anoAtual = CalendarUtil.getAnoAtual();
		
		Map<Long, Integer> quantParticipacaoBancaExaminadora = getDao(BancaExaminadoraDao.class).findQuantidadeParticipacoesBanca(idPessoa, idPrograma, anoAtual);
		
		Map<Long, Integer> quantParticipacaoProjeto = new HashMap<Long, Integer>();
		quantParticipacaoProjeto = (getDao(ProjetoPesquisaDao.class).findQuantitativoProjetoDocenteEmOutrosProgramas(anoAtual, idPrograma, idPessoa, false));
		
		Map<Long, Integer> quantResponsavelProjeto = new HashMap<Long, Integer>();
		quantResponsavelProjeto = (getDao(ProjetoPesquisaDao.class).findQuantitativoProjetoDocenteEmOutrosProgramas(anoAtual, idPrograma, idPessoa, true));
		
		Map<Long, Integer> quantAutorProducao = getDao(AutorProducaoDao.class).findQuantitativoAutorProducaoPrograma(idPessoa, idPrograma, anoAtual);

		Map<Long, Integer> quantResponsavelTurma = getDao(TurmaDao.class).findQuantTurmaAtivasByDocente(idPessoa, idPrograma, anoAtual, true);
		
		Map<Long, Integer> quantParticipanteTurma =  getDao(TurmaDao.class).findQuantTurmaAtivasByDocente(idPessoa, idPrograma, anoAtual, false);

		HashMap<Long, HashMap<Long, Integer>> qtOrientacaoNivelPrograma = getDao(OrientacaoDao.class).findOrientacoesDocenteAtivoByPrograma(idPrograma, false, idPessoa, anoAtual, true);
		
		List<Long> idsPrograma = new ArrayList<Long>();
		
		preencherColecaoIdsPrograma(idsPrograma, 
									quantParticipacaoBancaExaminadora.keySet(), 
									quantParticipacaoProjeto.keySet(), 
									quantResponsavelProjeto.keySet(), 
									quantAutorProducao.keySet(), 
									quantResponsavelTurma.keySet(),
									quantParticipanteTurma.keySet(), 
									qtOrientacaoNivelPrograma.keySet());
		
		
		if(!idsPrograma.isEmpty()){

			HashMap<Integer, ProgramaIesCategoriaDocente> mapProgramaNomeIes = getDao(ProgramaInstituicaoEnsinoDao.class).findPrincipalByProgramas(idsPrograma, idPessoa);
			HashMap<Long, String> mapProgramaNome = getDao(ProgramaDao.class).findNomeByIds(idsPrograma);

			for (Long i : quantParticipacaoBancaExaminadora.keySet()) {
				for (Integer j : mapProgramaNomeIes.keySet()) {
					if(i.equals(mapProgramaNomeIes.get(j).getIdPrograma()))
						montarMapaOutrasAtuacoes(mapProgramaNomeIes.get(j), mapProgramaNome.get(i), "Participações em Banca Examinadora ", quantParticipacaoBancaExaminadora.get(i)+"");
				}
			}
						
			for (Long i : quantParticipacaoProjeto.keySet()) {
				for (Integer j : mapProgramaNomeIes.keySet()) {
					if(i.equals(mapProgramaNomeIes.get(j).getIdPrograma()))
						montarMapaOutrasAtuacoes(mapProgramaNomeIes.get(j), mapProgramaNome.get(i), "Participações em Projetos de Pesquisa ", quantParticipacaoProjeto.get(i)+"");
				}
			}
								
			for (Long i : quantResponsavelProjeto.keySet()) {
				for (Integer j : mapProgramaNomeIes.keySet()) {
					if(i.equals(mapProgramaNomeIes.get(j).getIdPrograma()))
						montarMapaOutrasAtuacoes(mapProgramaNomeIes.get(j), mapProgramaNome.get(i), "Responsável por Projetos de Pesquisa ", quantResponsavelProjeto.get(i)+"");
				}
			}
						
			for (Long i : quantAutorProducao.keySet()) {
				for (Integer j : mapProgramaNomeIes.keySet()) {
					if(i.equals(mapProgramaNomeIes.get(j).getIdPrograma()))
						montarMapaOutrasAtuacoes(mapProgramaNomeIes.get(j), mapProgramaNome.get(i), "Produções ", quantAutorProducao.get(i)+"");
				}
			}
		
			for (Long i : qtOrientacaoNivelPrograma.keySet()){
				if(qtOrientacaoNivelPrograma.get(i).containsKey(GrauAcademico.DOUTORADO))
					for (Integer j : mapProgramaNomeIes.keySet()) {
						if(i.equals(mapProgramaNomeIes.get(j).getIdPrograma()))
							montarMapaOutrasAtuacoes(mapProgramaNomeIes.get(j), mapProgramaNome.get(i), "Orientações de Doutorado ", qtOrientacaoNivelPrograma.get(i).get(GrauAcademico.DOUTORADO)+"");
					}
				if(qtOrientacaoNivelPrograma.get(i).containsKey(GrauAcademico.MESTRADO_ACADEMICO))
					for (Integer j : mapProgramaNomeIes.keySet()) {
						if(i.equals(mapProgramaNomeIes.get(j).getIdPrograma()))
							montarMapaOutrasAtuacoes(mapProgramaNomeIes.get(j), mapProgramaNome.get(i), "Orientações de Mestrado Acadêmico ", qtOrientacaoNivelPrograma.get(i).get(GrauAcademico.MESTRADO_ACADEMICO)+"");
					}
				if(qtOrientacaoNivelPrograma.get(i).containsKey(GrauAcademico.MESTRADO_PROFISSIONAL))
					for (Integer j : mapProgramaNomeIes.keySet()) {
						if(i.equals(mapProgramaNomeIes.get(j).getIdPrograma()))
							montarMapaOutrasAtuacoes(mapProgramaNomeIes.get(j), mapProgramaNome.get(i), "Orientações de Mestrado Profissional ", qtOrientacaoNivelPrograma.get(i).get(GrauAcademico.MESTRADO_PROFISSIONAL)+"");
					}
				}
						
				for (Long i : quantResponsavelTurma.keySet()) {
					for (Integer j : mapProgramaNomeIes.keySet()) {
						if(i.equals(mapProgramaNomeIes.get(j).getIdPrograma()))
							montarMapaOutrasAtuacoes(mapProgramaNomeIes.get(j), mapProgramaNome.get(i), "Responsável por Turmas ", quantResponsavelTurma.get(i)+"");
					}
				}
						
				for (Long i : quantParticipanteTurma.keySet()) {
					for (Integer j : mapProgramaNomeIes.keySet()) {
						if(i.equals(mapProgramaNomeIes.get(j).getIdPrograma()))
							montarMapaOutrasAtuacoes(mapProgramaNomeIes.get(j), mapProgramaNome.get(i), "Membro do corpo docente de Turmas ", quantParticipanteTurma.get(i)+"");
					}
				}
		}
		
		instituicoesEnsinoOutrasAtuacoes = new ArrayList<InstituicaoEnsino>();
		
		mapaAtuacaoDiscenteIes = getDao(DiscenteDao.class).findAtuacaoDiscenteByPrograma(idPessoa, anoAtual);
		mapaAtuacaoParticipanteExternoIes = getDao(ParticipanteExternoDao.class).findAtuacaoParticipanteExternoByPrograma(idPessoa, anoAtual);
		
		List<Long> idsInstituicoes = new ArrayList<Long>();
		
		if(!isEmpty(mapaAtuacaoDiscenteIes))
			idsInstituicoes.addAll(mapaAtuacaoDiscenteIes.keySet());
		
		if(!isEmpty(mapaAtuacaoParticipanteExternoIes))
			idsInstituicoes.addAll(mapaAtuacaoParticipanteExternoIes.keySet());

		if(!isEmpty(idsInstituicoes))
			instituicoesEnsinoOutrasAtuacoes = getDao(InstituicaoEnsinoDao.class).findInstituicoesEnsinoByIds(idsInstituicoes);
	}
	

	/**
	 * Monta o map das atuações fora do programa
	 * 
	 * @param descricaoIes
	 * @param descricaoPrograma
	 * @param nomeAtuacao
	 * @param valorAtuacao
	 */
	public void montarMapaOutrasAtuacoes (ProgramaIesCategoriaDocente programaIesCategoriaDocente, String descricaoPrograma, String nomeAtuacao, String valorAtuacao){
		String descricaoIes = programaIesCategoriaDocente.getNomeIes();
		if(!mapAtuacaoExterna.containsKey(descricaoIes))
			mapAtuacaoExterna.put(descricaoIes, new HashMap<String, Map<String, String>>());
		
		if(!mapAtuacaoExterna.get(descricaoIes).containsKey(descricaoPrograma))
			mapAtuacaoExterna.get(descricaoIes).put(descricaoPrograma, new HashMap<String, String>());
			
		
		mapAtuacaoExterna.get(descricaoIes).get(descricaoPrograma).put(nomeAtuacao, valorAtuacao +"-"+ programaIesCategoriaDocente.getCategoriaDocente());
	}
	
	/**
	 * Adiciona mais ids a coleção de programas
	 * 
	 * @param quantParticipacaoBancaExaminadora
	 * @param idsPrograma
	 */
	@SuppressWarnings("unchecked")
	private void preencherColecaoIdsPrograma(List<Long> idsPrograma, Collection<Long>... idsProgMapa) {
		for(Collection<Long> listaIdPrograma : idsProgMapa){
			idsPrograma.addAll(listaIdPrograma);
		}
	}
	
	/**
	 * Método responsável por carregar os dados para o gerenciamento de referências
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public String preGerenciarReferencias() throws DAOException, ConfiguracaoAmbienteException{
		long idDocente = getParameterLong("id_docente");
		
		obj = getGenericDao().findByPrimaryKey(Docente.class, idDocente);
		obj.getPessoa().setCorreioEletronico(getDao(CorreioEletronicoDao.class).findProjetadoByPessoa(obj.getPessoa().getId()));

		obj.setCategorias(getDao(DocenteRelacionamentoCategoriaDao.class).findByDocenteAno(idDocente, anoReferencias, false));
		if(!obj.getCategorias().isEmpty())
			obj.setCategoriaDocente(obj.getCategorias().get(0).getCategoriaDocente());

		checkPeriodo = false;
        checkAno = true;
		anoReferencias = CalendarUtil.getAnoAtual();
        limpaPeriodo();

		atualizarReferencias();
		
		return GERENCIAR_REFERENCIAS;
	}
	
	/**
	 * Método responsável pela a atualização de referências
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public String atualizarReferencias() throws DAOException, ConfiguracaoAmbienteException{
		checkTransacao(TRANSACAO_REFERENCIAS);
		
		if(checkPeriodo && !validaPeriodo())
			return "";
		
		if(checkAno) {
			obj.setDocentesTurma(getDao(DocenteTurmaDao.class).findDocenteTurmaProjetadoByDocente(0,	obj.getRelacionamentoPessoa().getId(), 
					obj.getProgramaInstituicaoEnsino().getPrograma().getId(),
									anoReferencias));
	
			obj.setProducoes(getDao(ProducaoDao.class).findQuantitativoProducaoByRelacionamento(0,obj.getRelacionamentoPessoa().getId(), 
					obj.getProgramaInstituicaoEnsino().getPrograma().getId(),
								anoReferencias));
		} else if(checkPeriodo) {
			obj.setDocentesTurma(getDao(DocenteTurmaDao.class).findDocenteTurmaProjetadoByDocentePeriodo(0,	obj.getRelacionamentoPessoa().getId(),
					obj.getProgramaInstituicaoEnsino().getPrograma().getId(), dataInicial, dataFinal));

			obj.setProducoes(getDao(ProducaoDao.class).findQuantitativoProducaoByRelacionamentoPeriodo(0,obj.getRelacionamentoPessoa().getId(),
					obj.getProgramaInstituicaoEnsino().getPrograma().getId(),
					 dataInicial, dataFinal));
		}
		
		obj.setProjetos(getDao(ProjetoPesquisaDao.class).findByCategoriaProgramaPeriodo(checkPeriodo ? dataInicial : null, checkPeriodo ? dataFinal : null,
				checkAno ? anoReferencias : 0, 0, obj.getId(), 0, 0, 0 ));
		
		obj.setTccs(getDao(TrabalhoConclusaoDao.class).findByParams(checkPeriodo ? dataInicial : null, checkPeriodo ? dataFinal : null,
				checkAno ? anoReferencias : 0, obj.getRelacionamentoPessoa().getId(), obj.getProgramaInstituicaoEnsino().getPrograma().getId()));
		
		obj.setOrientacoes(getDao(OrientacaoDao.class).findByProgramaDocentePeriodo(obj.getProgramaInstituicaoEnsino().getPrograma().getId(), obj.getId(),
				checkPeriodo ? dataInicial : null, checkPeriodo ? dataFinal : null, checkAno ? anoReferencias : 0));
		
		// Se tiver turmas, verificar quais sao os seus cursos e entao o nivel de ensino da turma
		if (!ValidatorUtil.isEmpty(obj.getDocentesTurma())){
			HashSet<Long> idsTurma = new HashSet<Long>();
			for (DocenteTurma dt : obj.getDocentesTurma()){
				idsTurma.add(dt.getTurma().getId());
			}
			mapaTurmas = getDao(DocenteTurmaDao.class).findGrauAcademicoTurma(idsTurma);
		}
		
		return null;
	}

	public String getQuantidade(String quantidade){
		String[] str =  quantidade.split("-");
		return str[0];

	}
	public String getCategoria(String categoria){
		String[] str =  categoria.split("-");
		return str[1];
	}

	public boolean isCheckDocente() {
		return checkDocente;
	}

	public void setCheckDocente(boolean checkDocente) {
		this.checkDocente = checkDocente;
	}

	public boolean isCheckCategoria() {
		return checkCategoria;
	}

	public void setCheckCategoria(boolean checkCategoria) {
		this.checkCategoria = checkCategoria;
	}

	public String getNomeDocente() {
		return nomeDocente;
	}

	public void setNomeDocente(String nomeDocente) {
		this.nomeDocente = nomeDocente;
	}

	public long getIdCategoria() {
		return idCategoria;
	}

	public void setIdCategoria(long idCategoria) {
		this.idCategoria = idCategoria;
	}

	public List<SelectItem> getComboCategoria() {
		return comboCategoria;
	}

	public void setComboCategoria(List<SelectItem> comboCategoria) {
		this.comboCategoria = comboCategoria;
	}
	
	public List<SelectItem> getComboMinterDinter() {
		return comboMinterDinter;
	}

	public void setComboMinterDinter(List<SelectItem> comboMinterDinter) {
		this.comboMinterDinter = comboMinterDinter;
	}

	public int getAno() {
		return ano;
	}

	public void setAno(int ano) {
		this.ano = ano;
	}

	public boolean isProgramaEmRede() {
		return programaEmRede;
	}

	public void setProgramaEmRede(boolean programaEmRede) {
		this.programaEmRede = programaEmRede;
	}

	public Map<String, Map<String, Map<String, String>>> getMapAtuacaoExterna() {
		return mapAtuacaoExterna;
	}

	public void setMapAtuacaoExterna(
			Map<String, Map<String, Map<String, String>>> mapAtuacaoExterna) {
		this.mapAtuacaoExterna = mapAtuacaoExterna;
	}
	public List<InstituicaoEnsino> getInstituicoesEnsinoOutrasAtuacoes() {
		return instituicoesEnsinoOutrasAtuacoes;
	}

	public void setInstituicoesEnsinoOutrasAtuacoes(
			List<InstituicaoEnsino> instituicoesEnsinoOutrasAtuacoes) {
		this.instituicoesEnsinoOutrasAtuacoes = instituicoesEnsinoOutrasAtuacoes;
	}

	public Map<Long, List<Programa>> getMapaAtuacaoDiscenteIes() {
		return mapaAtuacaoDiscenteIes;
	}

	public void setMapaAtuacaoDiscenteIes(
			Map<Long, List<Programa>> mapaAtuacaoDiscenteIes) {
		this.mapaAtuacaoDiscenteIes = mapaAtuacaoDiscenteIes;
	}

	public Map<Long, List<Programa>> getMapaAtuacaoParticipanteExternoIes() {
		return mapaAtuacaoParticipanteExternoIes;
	}

	public void setMapaAtuacaoParticipanteExternoIes(
			Map<Long, List<Programa>> mapaAtuacaoParticipanteExternoIes) {
		this.mapaAtuacaoParticipanteExternoIes = mapaAtuacaoParticipanteExternoIes;
	}

	public int getAnoReferencias() {
		return anoReferencias;
	}

	public void setAnoReferencias(int anoReferencias) {
		this.anoReferencias = anoReferencias;
	}

	public Map<Long, String> getMapaTurmas() {
		return mapaTurmas;
	}

	public void setMapaTurmas(Map<Long, String> mapaTurmas) {
		this.mapaTurmas = mapaTurmas;
	}

	public boolean isConsultaGeral() {
		return consultaGeral;
	}

	public void setConsultaGeral(boolean consultaGeral) {
		this.consultaGeral = consultaGeral;
	}

	public List<Docente> getDocentes() {
		return docentes;
	}

	public void setDocentes(List<Docente> docentes) {
		this.docentes = docentes;
	}

	public boolean isCheckBolsaProdutividade() {
		return checkBolsaProdutividade;
	}

	public void setCheckBolsaProdutividade(boolean checkBolsaProdutividade) {
		this.checkBolsaProdutividade = checkBolsaProdutividade;
	}

	public String getBolsaProdutividade() {
		return bolsaProdutividade;
	}

	public void setBolsaProdutividade(String bolsaProdutividade) {
		this.bolsaProdutividade = bolsaProdutividade;
	}

	public Date getDataVinculo() {
		return dataVinculo;
	}

	public void setDataVinculo(Date dataVinculo) {
		this.dataVinculo = dataVinculo;
	}

	public boolean isVincular() {
		return vincular;
	}

	public void setVincular(boolean vincular) {
		this.vincular = vincular;
	}

	public LinkedHashMap<Long, List<Docente>> getMapDocentes() {
        return mapDocentes;
    }

    public void setMapDocentes(LinkedHashMap<Long, List<Docente>> mapDocentes) {
        this.mapDocentes = mapDocentes;
    }
    
	public ProgramaMinterDinter getProgramaMinterDinter() {
		return programaMinterDinter;
	}

	public void setProgramaMinterDinter(ProgramaMinterDinter programaMinterDinter) {
		this.programaMinterDinter = programaMinterDinter;
	}
	
	public IdentificadorRegistrado getOrcid() {
		for (IdentificadorRegistrado ir : obj.getPessoa().getIdentificadoresRegistrados()) {
			if (TipoIdentificadorRegistrado.ORCID == ir.getTipoIdentificadorRegistrado().getId()) {
				return ir;
			}
		}
		return null;
	}

    public boolean isCheckInstituicao() {   return checkInstituicao; }

    public void setCheckInstituicao(boolean checkInstituicao) {     this.checkInstituicao = checkInstituicao;  }

    public InstituicaoEnsino getIes() {    return ies;  }

    public void setIes(InstituicaoEnsino ies) {      this.ies = ies;  }

    public List<SelectItem> getComboIes() {     return comboIes;  }

    public void setComboIes(List<SelectItem> comboIes) {      this.comboIes = comboIes;  }
    
	public boolean isCheckMinterDinter() { return checkMinterDinter; }

	public void setCheckMinterDinter(boolean checkMinterDinter) { this.checkMinterDinter = checkMinterDinter; }

	public CategoriaDocente getCategoriaVincular() {
		return categoriaVincular;
	}

	public void setCategoriaVincular(CategoriaDocente categoriaVincular) {
		this.categoriaVincular = categoriaVincular;
	}
	
	public Date getDataInicial() {
		return dataInicial;
	}

	public void setDataInicial(Date dataInicial) {
		this.dataInicial = dataInicial;
	}

	public Date getDataFinal() {
		return dataFinal;
	}

	public void setDataFinal(Date dataFinal) {
		this.dataFinal = dataFinal;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public boolean isCheckAno() {
		return checkAno;
	}

	public void setCheckAno(boolean checkAno) {
		this.checkAno = checkAno;
	}

	public void limpaPeriodo(){
		dataInicial = null;
		dataFinal = null;
	}

	private boolean validaPeriodo(){
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if(ValidatorUtil.isEmpty(dataInicial) || ValidatorUtil.isEmpty(dataFinal))
			lista.addErro("Data de inicio e fim de período: campo selecionado deve ser de preenchimento obrigatório");
		else if (!ValidatorUtil.validaOrdemTemporalDatas(dataInicial, dataFinal, true, "", null)) {
			lista.addErro(MensagensArquitetura.DATA_FINAL_POSTERIOR_INICIAL, "Data de inicio e fim de período");
		}
		
		addMensagemErro(lista);
			
		return lista.isEmpty();
	}

	public boolean isExisteHistoricoTransferenciaDocente() {
		return existeHistoricoTransferenciaDocente;
	}

	public void setExisteHistoricoTransferenciaDocente(boolean existeHistoricoTransferenciaDocente) {
		this.existeHistoricoTransferenciaDocente = existeHistoricoTransferenciaDocente;
	}
	private void setIsProgramaAtivo() {
		this.isProgramaAtivo = getProgramaAtual().getSituacaoPrograma().getTipoSituacao().getId() != TipoSituacao.DESATIVADO;
	}
	
	public boolean isProgramaAtivo() {
		return isProgramaAtivo;
	}

}
