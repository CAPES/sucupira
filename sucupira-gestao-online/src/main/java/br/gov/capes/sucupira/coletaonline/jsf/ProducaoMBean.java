package br.gov.capes.sucupira.coletaonline.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.DataModel;
import javax.faces.model.ListDataModel;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CollectionUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaConhecimentoDao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.sucupira.coletaonline.componente.ComponenteFormulario;
import br.gov.capes.sucupira.coletaonline.dao.AreaConcentracaoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dao.AutorProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.EgressoDao;
import br.gov.capes.sucupira.coletaonline.dao.FormularioProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.LinhaPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoRelevanteDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.SubtipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteIes;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ItemFormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.NaturezaAtuacao;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProducaoRelevante;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ValorItemFormularioProducao;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorProducao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.gestaoppg.jsf.ArvoreAreaConhecimento;
import br.gov.capes.sucupira.lattes.dao.ProducaoSemelhanteDao;
import br.gov.capes.sucupira.lattes.negocio.ProcessadorAssociarProducao;
import br.gov.capes.sucupirabase.abstracoes.AbstractSeletor;

/**
 * Responsável por realizar as operações que envolve as produções intelectuais.
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class ProducaoMBean extends ColetaOnlineMBean<Producao>{
	
	private static final long serialVersionUID = 7352893146490891430L;

	public void setArvore(ArvoreAreaConhecimento arvore) {
		this.arvore = arvore;
	}

	public void setCompFormulario(ComponenteFormulario compFormulario) {
		this.compFormulario = compFormulario;
	}

	public void setPosDocDao(PosDocDao posDocDao) {
		this.posDocDao = posDocDao;
	}

	public void setEgressoDao(EgressoDao egressoDao) {
		this.egressoDao = egressoDao;
	}

	public void setProcessador(ProcessadorProducao processador) {
		this.processador = processador;
	}

	public void setProcessadorAssociarProducao(ProcessadorAssociarProducao processadorAssociarProducao) {
		this.processadorAssociarProducao = processadorAssociarProducao;
	}

	public void setDao(ProducaoDao dao) {
		this.dao = dao;
	}

	public void setMapAbas(Map<Integer, String> mapAbas) {
		this.mapAbas = mapAbas;
	}

	public void setCategoriasPossiveisMembroProjeto(List<SelectItem> categoriasPossiveisMembroProjeto) {
		this.categoriasPossiveisMembroProjeto = categoriasPossiveisMembroProjeto;
	}

	public void setFiltroTitulo(String filtroTitulo) {
		this.filtroTitulo = filtroTitulo;
	}

	public void setFiltroNomeAutor(String filtroNomeAutor) {
		this.filtroNomeAutor = filtroNomeAutor;
	}

	public void setFiltroIdInstituicaoEnsino(Long filtroIdInstituicaoEnsino) {
		this.filtroIdInstituicaoEnsino = filtroIdInstituicaoEnsino;
	}

	public void setFiltroIdArea(Long filtroIdArea) {
		this.filtroIdArea = filtroIdArea;
	}

	public void setFiltroIdLinha(Long filtroIdLinha) {
		this.filtroIdLinha = filtroIdLinha;
	}

	public void setFiltroIdProjeto(Long filtroIdProjeto) {
		this.filtroIdProjeto = filtroIdProjeto;
	}

	public void setFiltroIdTipo(Long filtroIdTipo) {
		this.filtroIdTipo = filtroIdTipo;
	}

	public void setFiltroIdSubtipo(Long filtroIdSubtipo) {
		this.filtroIdSubtipo = filtroIdSubtipo;
	}

	public void setFiltroAno(Integer filtroAno) {
		this.filtroAno = filtroAno;
	}

	public void setFiltroNomeDocente(String filtroNomeDocente) {
		this.filtroNomeDocente = filtroNomeDocente;
	}

	public void setSubTipos(List<SubtipoProducao> subTipos) {
		this.subTipos = subTipos;
	}

	

	public final static String TRANSACAO_GERENCIAR_PRODUCAO = "coletaOnline.producaoIntelectual.gerenciar";
	
	public final static String TRANSACAO_VISUALIZAR_PRODUCAO = "coletaOnline.producaoIntelectual.visualizar";
	
	public final static String DADOSGERAIS = "/coleta_online/producaoIntelectual/formProducao";
	
	public final static String DETALHAMENTO = "/coleta_online/producaoIntelectual/detalhamentoProducao";
	
	public final static String CONTEXTO = "/coleta_online/producaoIntelectual/contextoProducao";
	
	public final static String LISTAGEM = "/coleta_online/producaoIntelectual/listaProducao";
	
	/** Representa a árvore de conhecimento */
	@Inject
	private ArvoreAreaConhecimento arvore;
	
	/** Representa o componente de formulário */
	@Inject
	private ComponenteFormulario compFormulario;

	@Inject
	private PosDocDao posDocDao;

    @Inject
    private EgressoDao egressoDao;
	
	/** Realiza as validação de regra em relação a produções intelectuais */
	@EJB
	private ProcessadorProducao processador;
	
	/** Realiza as validação de regra em relação a produções intelectuais */
	@EJB
	private ProcessadorAssociarProducao processadorAssociarProducao;
	
	/** Realiza as consultas em relação a produções intelectuais */
	@Inject
	private ProducaoDao dao;
	
	/** Indica as produções encontradas na consulta */
	private List<Producao> producoes;
	
	/** Indica as produções semelhantes */
	private List<Producao> producoesSemelhantes;
	
	/** Indica o formulário da produção intelectual */
	private FormularioProducao formulario;
	
	/** Indica um autor que poderá ser associado a produção */
	private AutorProducao autor;
	
	/** Model dos autores associados a produção */
	private DataModel<AutorProducao> modelAutores;
	
	/** Indica o nome da aba atual */
	private int nrAbaAtual;
	
	/** Indica quais abas já estão habilitadas para inserção de dados */
	private Map<Integer, Boolean> abasHabilitadas;
	
	/** Indica as abas numericamente e seus respectivos destinos */
	private Map<Integer, String> mapAbas;
	
	/** Indica o cadastro sem associação */
	private Boolean cadastroSemAssociacao;
	
	/** Utilizado para auxiliar na consulta. */
	private Producao producao;
	
	/** Indica o autor da produção utilizado na consulta. */
	private String nomeAutorProducao;
	
	/** Indica o docente da produção utilizado na consulta. */
	private String nomeDocenteProducao;
	
	/** Indica a área de concentração utilizada na consulta. */
	private AreaConcentracaoPrograma area;
	
	/** Indica o ano utilizado na consulta. */
	private Integer ano;
	
	/** Checks dos filtros da consulta de produções */
	private boolean checkTitulo, checkAutor, checkArea, checkInstituicaoEnsino;
	private boolean checkLinha, checkProjeto, checkTipo, checkSubtipo;
	private boolean checkAno, checkInconsistente, checkDocente;
	
	/** Representa uma lista membros de projeto */
	private List<SelectItem> categoriasPossiveisMembroProjeto;
	
	/** HashMap com as produções intelectuais */
	private HashMap<Long, Map<Long, List<Producao>>> mapProducoes;
	
	/** Indica o arquivo anexado */
	private UploadedFile anexo;
	
	/** Representa o ano de publicação da produção intelectual */
	private int anoPublicacao;
	
	/** Indica um item que será utilizado no formulário */
	private ItemFormularioProducao item;
	
	/** Campos para o filtro da listagem */
	private String filtroTitulo;
	private String filtroNomeAutor;
	private Long filtroIdInstituicaoEnsino;
	private Long filtroIdArea;
	private Long filtroIdLinha;
	private Long filtroIdProjeto;
	private Long filtroIdTipo;
	private Long filtroIdSubtipo ;
	private Integer filtroAno;
	private String filtroNomeDocente;
	
	/** Representa uma lista */
	private List<SubtipoProducao> subTipos;
	
	private long idProducaoAlteracao;
	
	private TrabalhoConclusao trabalhoAssociado;
	
	private String nomeArquivo;
	
	private boolean isProgramaAtivo;
    
	
	
	@PostConstruct
	public void initMBean(){
		resetConsulta();
		reset();

		mapAbas = new HashMap<Integer, String>();
		mapAbas.put(1, DADOSGERAIS);
		mapAbas.put(2, DETALHAMENTO);
		mapAbas.put(3, CONTEXTO);
		mapAbas.put(4, LISTAGEM);
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		obj = new Producao();
		obj.setInstituicaoEnsino(new InstituicaoEnsino(getIesAtual().getId()));
		
		obj.setTrabalhoVinculado(false);
		obj.setTrabalhosAssociados(new ArrayList<TrabalhoConclusaoProducao>());
		obj.setTrabalhosRemovidos(new ArrayList<TrabalhoConclusaoProducao>());
		
		formulario = new FormularioProducao();
		autor = new AutorProducao();
		autor.setNaturezaAtuacao(new NaturezaAtuacao());
		autor.setPais(new Pais(Pais.PAIS_BRASIL));
		autor.setAreaConhecimento(new AreaConhecimento());
		nrAbaAtual = 1;
		
		modelAutores = new ListDataModel<AutorProducao>((List<AutorProducao>)obj.getAutores());

		abasHabilitadas = new HashMap<Integer, Boolean>();
		abasHabilitadas.put(1, true);
		int numAbas = 2;
		while(numAbas <= 4)
			abasHabilitadas.put(numAbas++, false);
		
		anoPublicacao = 0;
		trabalhoAssociado = new TrabalhoConclusao();
		trabalhoAssociado.setProducao(new Producao());
		
		subTipos = new ArrayList<SubtipoProducao>();
	}
	
	/**
	 * Inicializa os objetos da consulta
	 */
	private void resetConsulta(){
		producao = new Producao();
		nomeAutorProducao = null;
		nomeDocenteProducao = null;
		area = new AreaConcentracaoPrograma();
		ano = CalendarUtil.getAnoAtual();
		
		checkAno = false;
		checkArea = false;
		checkAutor = false;
		checkLinha = false;
		checkProjeto = false;
		checkSubtipo = false;
		checkTipo = false;
		checkTitulo = false;
		checkDocente = false;
		
		producao.setInstituicaoEnsino(new InstituicaoEnsino());
		
		checkInstituicaoEnsino = getProgramaAtual().isRede() && !getProgramaIesAtual().getPrincipal();
		if(checkInstituicaoEnsino){
			producao.getInstituicaoEnsino().setId(getIesAtual().getId());
		}
		
		producoes = new ArrayList<Producao>();
		producoesSemelhantes = new ArrayList<Producao>();
		mapProducoes = new LinkedHashMap<Long, Map<Long, List<Producao>>>();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
	}

	/**
	 * Responsável por redirecionar para a página de listagem
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public String entrarManutencaoProducao() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO_GERENCIAR_PRODUCAO);
		resetConsulta();
		consultar(false);
		return redirect(LISTAGEM);
	}
	
	/**
	 * Responsável por iniciar o cadastro de uma produção intelectual
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 */
	public String preCadastrar() throws DAOException, ConfiguracaoAmbienteException{
		checkTransacao(TRANSACAO_GERENCIAR_PRODUCAO);
		iniciarOperacao();
		reset();
		arvore.reset();
		anoPublicacao = CalendarUtil.getAnoAtual();
		return redirect(DADOSGERAIS);
	}
	
	/**
	 * Resposável por redirecionar para a próxima aba
	 * 
	 * @return
	 * @throws Exception 
	 * @throws ClassNotFoundException 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public String proximaAba() throws ConfiguracaoAmbienteException, ClassNotFoundException, Exception{
		
		if (idProducaoAlteracao > 0 && obj.getId() > 0 && idProducaoAlteracao != obj.getId()) {
			addMensagemErro("Não foi possível prosseguir com a alteração, pois foram abertas duas ou mais abas simultaneamente com produções diferentes.");
			return entrarManutencaoProducao();
		}
		
		String retorno = null;
		
		compFormulario.preencherValorListaItem(formulario);
		
		validaDadosAba(nrAbaAtual);
		
		abasHabilitadas.put(nrAbaAtual, true);
					
		if(nrAbaAtual > 1){
			if(cadastrar(nrAbaAtual == 3))
				retorno = mapAbas.get(nrAbaAtual+1);
		}else
			retorno = mapAbas.get(nrAbaAtual+1);
		
		inicializaAreaLinhaProjeto();
			
		return redirect(retorno);
	}
	
	/**
	 * Responsável por mudar de aba
	 * 
	 * @return
	 * @throws Exception 
	 * @throws ClassNotFoundException 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public String mudarAba(int nrAba) throws ConfiguracaoAmbienteException, ClassNotFoundException, Exception{
		if (idProducaoAlteracao > 0 && obj.getId() > 0 && idProducaoAlteracao != obj.getId()) {
			addMensagemErro("Não foi possível prosseguir com a alteração, pois foram abertas duas ou mais abas simultaneamente com produções diferentes.");
			return entrarManutencaoProducao();
		}
			
		String retorno = null;
	
		inicializaAreaLinhaProjeto();
		
		compFormulario.preencherValorListaItem(formulario);
		
		validaDadosAba(nrAbaAtual);
		
		if(abasHabilitadas.get(nrAba)){
			nrAbaAtual = nrAba;
			retorno = mapAbas.get(nrAbaAtual);
		}
		
		return redirect(retorno);
	}
	
	/**
	 * Autocomplete dos autores da produção
	 * 
	 * @param nome
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> autocompleteAutores(String nome) throws Exception{
		
		int anoConsulta = anoPublicacao > 0 ? anoPublicacao : CalendarUtil.getAnoAtual(); 
		
		if(ValidatorUtil.isEmpty(getProgramaAtual())) {
			return null;
		}
		
		long idIes = getProgramaAtual().isRede() ? 0 : getProgramaIesAtual().getPrincipal() ? 0 : obj.getInstituicaoEnsino().getId() ;
		
		if(autor.getCategoria().isDocente()) {
				return getMBean(AutocompleteColetaMBean.class).docentesByProgramaAno(nome, anoConsulta, null, idIes);			
		}else if(autor.getCategoria().isDiscente()) {			
				return getMBean(AutocompleteColetaMBean.class).discentesByProgramaAnoSituacao(nome, false, anoConsulta, null, idIes);
		} else if(autor.getCategoria().isParticipanteExterno()) {
			return getMBean(AutocompleteColetaMBean.class).participantesExternoByProgramaAno(nome, anoConsulta, null, idIes);
		} else if (autor.getCategoria().isPosDoc()) {
			return getMBean(AutocompleteColetaMBean.class).posDocsByProgramaAno(anoConsulta, nome, idIes);
		} else if (autor.getCategoria().isEgresso()) {
            return getMBean(AutocompleteColetaMBean.class).egressosByProgramaAno(0, nome, true, idIes);
        } else {
			
			List<SelectItem> itens = new ArrayList<SelectItem>();
			
			List<Discente> discentes = getDao(DiscenteDao.class).findByPessoaProgramaAnoIes(nome, getProgramaAtual().getId(), false, anoConsulta, null, idIes);
			List<Docente> docentes = getDao(DocenteDao.class).findByPessoaProgramaAno(nome, getProgramaAtual().getId(), anoConsulta, null, 0, idIes, false);
			List<ParticipanteProgramaIes> participantes = getDao(ParticipanteExternoDao.class).findByNomeCpfProgramaAno(nome, getProgramaAtual().getId(), anoConsulta, null, idIes, false);
			List<PosDoc> posDocs = posDocDao.findGeral(anoConsulta, null, null, idIes, getProgramaAtual().getId(), nome, null, null);
            List<Egresso> egressos = getDao(EgressoDao.class).findGeral(0, nome, null, null, getProgramaAtual().getId(), idIes, true, null, false, true);
			
			for(Docente d : docentes) {				
				SelectItem item = new SelectItem();
				item.setValue(d.getRelacionamentoPessoa().getId());
				item.setLabel(d.getPessoa().getNmPessoa() + " (DOCENTE)");
				itens.add(item);
			}					
			for(Discente d : discentes) {				
				SelectItem item = new SelectItem();
				item.setValue(d.getRelacionamentoPessoa().getId());
				item.setLabel(d.getPessoa().getNmPessoa() + " (DISCENTE - "+d.getGrauAcademico().getDenominacao()+")");
				itens.add(item);
			}				
			for(ParticipanteProgramaIes p : participantes) {
				SelectItem item = new SelectItem();
				item.setValue(p.getRelacionamentoPessoa().getId());
				item.setLabel(p.getPessoa().getNmPessoa() + " (PARTICIPANTE EXTERNO)");
				itens.add(item);
			}

			for (PosDoc posDoc : posDocs) {
				SelectItem item = new SelectItem();
				item.setValue(posDoc.getRelacionamentoPessoa().getId());
				item.setLabel(posDoc.getPessoa().getNmPessoa() + " (POS-DOC)");
				itens.add(item);
			}


            for (Egresso egresso : egressos) {
                SelectItem item = new SelectItem();
                item.setValue(egresso.getRelacionamentoPessoa().getId());
                item.setLabel(egresso.getPessoa().getNmPessoa() + " (Egresso)");
                itens.add(item);
            }

			
			return itens;
		}
	}
	
	/**
	 * Responsável por adicionar um autor da produção intelectual
	 * 
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public String addAutor() throws DAOException, NegocioException {
		
		processador.validaAddAutor(autor, obj, getProgramaAtual(), anoPublicacao, arvore);

		if(!autor.getCategoria().isSemCategoria()) {
			autor.setCategoria(getGenericDao().findByPrimaryKey(autor.getRelacionamento().getSubPapel().getTipoPapel()));

			autor.setNaturezaAtuacao(null);
			autor.setAreaConhecimento(null);
			autor.setPais(null);
			autor.setNomeAutor(null);
			autor.setNomeAbntAutor(null);
			
		} else {
			autor.setRelacionamento(null);
		}
		
		autor.setProducao(obj);
		autor.setNumeroOrdem(obj.getAutores().size()+1);
		
		obj.getAutores().add(autor);
		modelAutores.setWrappedData(obj.getAutores());
		
		autor = new AutorProducao();
		autor.setNaturezaAtuacao(new NaturezaAtuacao());
		autor.setAreaConhecimento(new AreaConhecimento());
		autor.setPais(new Pais(Pais.PAIS_BRASIL));
		autor.setNomeAutor("");
		autor.setNomeAbntAutor("");	
		
		return DADOSGERAIS;
	}


	/**
	 * Mostra formulário de cadastro sem categoria
	 * 
	 * @return
	 */
	public boolean isMostrarFormularioCadastroSemCategoria() {
		if(autor !=null){
			if(autor.getCategoria() !=null)
				return  autor.getCategoria().isSemCategoria();
		}
		return false;
	}
	
	public boolean isDesabilitarAlteracaoDadosOutrasIes(Producao prod) throws DAOException {		
		return  getProgramaIesAtual()!=null && getProgramaIesAtual().getPrincipal() !=null && !getProgramaIesAtual().getPrincipal() && //É coordenador local 
				getProgramaIesAtual().getInstituicaoEnsino().getId() != prod.getInstituicaoEnsino().getId() && //Alterando produção que não é da Ies do Coordenador
				!isPermiteCoordLocalAlterarProducoesOutrasIes();
	}
	
	/**
	 * Valida os campos de cadastro sem relacionamento
	 * 
	 * @return
	 */
	private boolean validaCadastroSemRelacionamento() {		
		
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(autor.getNome(), "Nome", lista);
		ValidatorUtil.validateRequired(autor.getNomeAbntAutor(), "Abreviatura", lista);
		ValidatorUtil.validateRequired(autor.getPais(), "Nacionalidade", lista);
		ValidatorUtil.validateRequired(autor.getAreaConhecimento(), "Área de Conhecimento", lista);
		ValidatorUtil.validateRequired(autor.getNaturezaAtuacao(), "Natureza da Atuação", lista);
		
		if(!lista.isEmpty()) {
			addMensagens(lista);
			return false;
		}		
		
		return true;
		
	}
	
	/**
	 * Responsável por remover um autor da produção intelectual
	 */
	public String removerAutor(){
		AutorProducao autor = modelAutores.getRowData();
		for(AutorProducao a : obj.getAutores()){
			if( ( ( !ValidatorUtil.isEmpty(a.getRelacionamento()) && !ValidatorUtil.isEmpty(autor.getRelacionamento()) ) && (a.getRelacionamento().getId() == autor.getRelacionamento().getId() ) ) 
				||
				( !ValidatorUtil.isEmpty(a.getNomeAutor()) && !ValidatorUtil.isEmpty(autor.getNomeAutor()) && (a.getNomeAutor().trim().equals(autor.getNomeAutor().trim()))  )
			  ) {
				
				if(ValidatorUtil.isEmpty(obj.getAutoresRemovidos()))
					obj.setAutoresRemovidos(new ArrayList<AutorProducao>());
				
				if(autor.getId() > 0) {
					obj.getAutoresRemovidos().add(a);					
					obj.getAutores().remove(a);					
				} else{				
					Long indexRemocao = a.getNumeroOrdem();
					((List<AutorProducao>) obj.getAutores()).remove(indexRemocao.intValue() - 1);
				}
				break;
			}
			
		}
		
		int index = 1;
		for(AutorProducao a : obj.getAutores()){
			a.setNumeroOrdem(index++);
		}
		
		atualizarOrdemAutores();
		
		return DADOSGERAIS;
	}
	
	/**
	 * Responsável por atualizar a ordem dos autores
	 */
	private void atualizarOrdemAutores(){
		Collections.sort((List<AutorProducao>)obj.getAutores(), new Comparator<AutorProducao>() {

			@Override
			public int compare(AutorProducao a1, AutorProducao a2) {
				if(a1.getNumeroOrdem() > a2.getNumeroOrdem())
					return +1;
				else if(a1.getNumeroOrdem() < a2.getNumeroOrdem())
					return -1;
				
				return 0; 
			}
		});
		
		modelAutores.setWrappedData(obj.getAutores());
	}	
	/**
	 * Responsável por mover um autor já adicionado para cima
	 */
	public void moverCima(){
		AutorProducao autor = modelAutores.getRowData();
		if(autor.getNumeroOrdem() > 1){
			
			Long indexAnterior = autor.getNumeroOrdem() - 2;
			((List<AutorProducao>) obj.getAutores()).get(indexAnterior.intValue()).setNumeroOrdem(autor.getNumeroOrdem());

			Long indexAtual = autor.getNumeroOrdem() - 1;
			((List<AutorProducao>) obj.getAutores()).get(indexAtual.intValue()).setNumeroOrdem(autor.getNumeroOrdem() - 1);
			
			atualizarOrdemAutores();
		}
	}
	
	/**
	 * Responsável por mover um autor já adicionado para baixo
	 */
	public void moverBaixo(){
		AutorProducao autor = modelAutores.getRowData();
		if(autor.getNumeroOrdem() < obj.getAutores().size()){
			
			Long proximoIndex = autor.getNumeroOrdem();
			((List<AutorProducao>) obj.getAutores()).get(proximoIndex.intValue()).setNumeroOrdem(autor.getNumeroOrdem());

			Long indexAtual = autor.getNumeroOrdem() - 1;
			((List<AutorProducao>) obj.getAutores()).get(indexAtual.intValue()).setNumeroOrdem(autor.getNumeroOrdem() + 1);
			
			atualizarOrdemAutores();
		}
	}
	
	/**
	 * Responsável por validar os dados especifícos de cada aba
	 * 
	 * @return
	 * @throws NegocioException 
	 */
	private void validaDadosAba(int nrAba) throws NegocioException {
		if(ValidatorUtil.isEmpty(obj.getProjeto()))
			obj.setProjeto(new ProjetoPesquisa());
		
		if(nrAba == 1) 
			validaDadosGerais();
		else if(nrAba == 2) {
			removerCondicionaisFalso();
			validaDetalhamento();
		}
		
		validaProgramaAtualVazio();
		
	}
	
	/**
	 * Remove os itens condicionais que não estão sendo utilizados
	 */
	private void removerCondicionaisFalso() {
		List<ItemFormularioProducao> itensIgnorados = new ArrayList<ItemFormularioProducao>();
		for (ItemFormularioProducao item : formulario.getItens()) {
			if (!isMostrarItemCondicional(item)) {
				itensIgnorados.add(item);
			}
		}
		if (ValidatorUtil.isNotEmpty(itensIgnorados))
			formulario.getItens().removeAll(itensIgnorados);
	}
	
	/**
	 * Verifica se os campos obrigatórios da aba de dados gerais foram preenchidos
	 * @author césar.awawdeh - 24/04/23 - Redmine 49602 - Alteração de produções com mais de 5 anos
	 * Descrição - Retirar regra de negócio referente a validação de produções.
	 * @throws NegocioException 
	 */
	private void validaDadosGerais() throws NegocioException{
		processador.validaDadosGerais(obj, anoPublicacao);
	}
	
	/**
	 * Verifica se os campos obrigatórios da aba de detalhamento foram preenchidos
	 * 
	 * @throws NegocioException 
	 */
	private void validaDetalhamento() throws NegocioException{
		processador.validaDetalhamento(obj, formulario);
	}
	
	/**
	 * Responsável por cadastrar uma produção intelectual
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws ParseException 
	 * @throws NegocioException 
	 */
	private boolean cadastrar(boolean ultimaAba) throws DAOException, ParseException, NegocioException{		
		
		boolean sucesso = false;
		
		List<Producao> producoesSelecionadas = new ArrayList<>();
		
		validate();
		
		if(!isExisteMensagensErro()){
			try {
				checkTransacao(TRANSACAO_GERENCIAR_PRODUCAO);
				removerCondicionaisFalso();
				
				obj.setDataProducao(CalendarUtil.criarData(1,1,anoPublicacao));
				obj.setConsistente(obj.isConsistente() || ultimaAba);
				
				if(obj.getId() == 0){
					obj.setPrograma(getProgramaAtual());
				}
				
				configTrabalhosViculados();
				
				processador.cadastrar(obj, formulario, true, false);
				
				//Produções semelhantes selecionadas
				for(Producao p : producoesSemelhantes){
					if(p.isSelecionada()){
						producoesSelecionadas.add(p);
					}
				}
				
				//Associação da produção cadastrada com as produções semelhantes que foram selecionadas.
				if(ValidatorUtil.isNotEmpty(producoesSelecionadas)){
					processadorAssociarProducao.associarProducoes(obj, producoesSelecionadas);
				}
				
				if(ultimaAba){
					addMensagemInformacao("%s foi concluído(a) com sucesso.", "Produção Intelectual");
					consultar(true);
				}else
					preencherFormulario();
				
				sucesso = true;
				idProducaoAlteracao = obj.getId();
			} catch (NegocioException e) {
				addMensagens(e.getListaMensagens());
			}
		}
		
		return sucesso;
	}

	private void configTrabalhosViculados() {
		if(!obj.isTrabalhoVinculado()) {
			if(ValidatorUtil.isNotEmpty(obj.getTrabalhosAssociados()))
				obj.getTrabalhosRemovidos().addAll(obj.getTrabalhosAssociados());
				
			obj.setTrabalhosAssociados(new ArrayList<TrabalhoConclusaoProducao>());
		}
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 * @throws NegocioException 
	 */
	private void validate() throws NegocioException {
		processador.validaCadastro(autor, obj, anoPublicacao, formulario);
	}
	
	/**
	 * Valida o preenchimento dos filtros da consulta de produções
	 * @return
	 * @throws NegocioException 
	 */
	public boolean validateConsultar() throws NegocioException{
		ListaMensagens lista = new ListaMensagens();
		
		if(checkAno && ano <= 0){
			ValidatorUtil.validateRequiredFiltroBusca(ano, "Ano de Publicação", lista);
		}
		if(checkInstituicaoEnsino){
			ValidatorUtil.validateRequiredFiltroBusca(producao.getInstituicaoEnsino(), "Instituição de Ensino", lista);
		}
		if(checkTitulo){
			ValidatorUtil.validateRequiredFiltroBusca(producao.getNome(), "Título", lista);
		}
		if(checkAutor){
			ValidatorUtil.validateRequiredFiltroBusca(nomeAutorProducao, "Autor", lista);
		}
		if(checkTipo){
			ValidatorUtil.validateRequiredFiltroBusca(producao.getTipo(), "Tipo de Produção", lista);
		}
		if(checkSubtipo){
			ValidatorUtil.validateRequiredFiltroBusca(producao.getSubtipo(), "Subtipo de Produção", lista);
		}
		if(checkLinha){
			ValidatorUtil.validateRequiredFiltroBusca(producao.getLinhaPesquisa(), "Linha de Pesquisa", lista);
		}
		if(checkProjeto){
			ValidatorUtil.validateRequiredFiltroBusca(producao.getProjeto(), "Projeto de Pesquisa", lista);
		}
		if(checkDocente){
			ValidatorUtil.validateRequiredFiltroBusca(nomeDocenteProducao, "Docente", lista);
		}
		if(checkArea){
			ValidatorUtil.validateRequiredFiltroBusca(area, "Área de Concentração", lista);
		}
		
		validaProgramaAtualVazio();
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	private void validaProgramaAtualVazio() throws NegocioException {
		processador.validaProgramaAtual(getProgramaAtual());
	}
	
	/**
	 * Responsável por realizar a consulta das produções intelectuais
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public String consultar(Boolean mantemPagina) throws DAOException, NegocioException{
		checkTransacao(TRANSACAO_GERENCIAR_PRODUCAO);

		if(!validateConsultar()){
			return null;
		}

		filtroIdInstituicaoEnsino = null;
		filtroTitulo = null;
		filtroNomeAutor = null;
		filtroIdArea = null;
		filtroIdLinha = null;
		filtroIdProjeto = null;
		filtroIdTipo = null;
		filtroIdSubtipo = null;
		filtroAno = null;
		filtroNomeDocente = null;
		
		if(checkAno){
			filtroAno = this.ano;
		}
		if(checkInstituicaoEnsino){
			filtroIdInstituicaoEnsino = producao.getInstituicaoEnsino().getId();
		}
		if(checkTitulo){
			filtroTitulo = producao.getNome();
		}
		if(checkAutor){
			filtroNomeAutor = nomeAutorProducao;
		}
		if(checkTipo){
			filtroIdTipo = producao.getTipo().getId();
		}
		if(checkSubtipo){
			filtroIdSubtipo = producao.getSubtipo().getId();
		}
		if(checkLinha){
			filtroIdLinha = producao.getLinhaPesquisa().getId();
		}
		if(checkProjeto){
			filtroIdProjeto = producao.getProjeto().getId();
		}
		if(checkDocente){
			filtroNomeDocente = nomeDocenteProducao;
		}
		if(checkArea){
			filtroIdArea = area.getId();
		}
		
		if(!mantemPagina)
			setPaginacao(new PaginacaoListagem(1));		
		
		carregarDadosListagem();
		
		if(producoes.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		}
		
		return LISTAGEM;
	}
	
	/**
	 * Responsável por carregar os dados da listagem
	 * 
	 * @throws DAOException 
	 */
	@Override
	public void carregarDadosListagem() throws DAOException{		
		
		mapProducoes =  new LinkedHashMap<Long, Map<Long, List<Producao>>>();
		
		producoes = dao.consultaProducao(	filtroTitulo, 
											getProgramaAtual().getId(), 
											filtroIdInstituicaoEnsino,
											filtroNomeAutor, 
											filtroIdArea, filtroIdLinha, filtroIdProjeto, 
											filtroIdTipo, filtroIdSubtipo, 
											filtroAno, 
											checkInconsistente ? !checkInconsistente : null, 
											getPaginacao(), filtroNomeDocente);
		
		setIsProgramaAtivo();
		if(ValidatorUtil.isNotEmpty(producoes)){
			
			marcarProducaoRelevante(producoes);
			
			fillAutorPrincipal(producoes);
			
			marcarProducaoComArquivoAnexado(producoes);
			
			mapProducoes =  toMap(producoes);
		}
	}

	private void marcarProducaoComArquivoAnexado(List<Producao> producoes) {
		
		for(Producao p : producoes) {
			
			List<BigDecimal> idItens = getDao(FormularioProducaoDao.class).getIdItemSeTipoUploadByIdProucao(p.getId());
			
			if(ValidatorUtil.isNotEmpty(idItens)) {
				
				List<String> valoresItens = getDao(FormularioProducaoDao.class).getValoresItensPreenchidos(p.getId(), idItens);
				valoresItens.remove(null);
				
				if(ValidatorUtil.isNotEmpty(valoresItens) && idItens.size() == valoresItens.size()) {
					p.setArquivoAnexado(true);
				}
			}
		}
	}
	
	/**
	 * Transforma a lista de produções em um Map
	 * @param producoesToMap
	 * @return
	 */
	private HashMap<Long, Map<Long, List<Producao>>> toMap(List<Producao> producoesToMap) {
		
		LinkedHashMap<Long, Map<Long, List<Producao>>> map = new LinkedHashMap<Long, Map<Long, List<Producao>>>();
		
		if(ValidatorUtil.isNotEmpty(producoesToMap)){
			map.put(TipoProducao.ARTISTICA,new LinkedHashMap<Long, List<Producao>>());
			map.put(TipoProducao.BIBLIOGRAFICA, new LinkedHashMap<Long, List<Producao>>());
			map.put(TipoProducao.TECNICA, new LinkedHashMap<Long, List<Producao>>());
			
			for(Producao p : producoesToMap){
				if(!map.get(p.getTipo().getId()).containsKey(p.getSubtipo().getId()))
					map.get(p.getTipo().getId()).put(p.getSubtipo().getId(), new ArrayList<Producao>());
				
				if(!map.get(p.getTipo().getId()).get(p.getSubtipo().getId()).contains(p))
					map.get(p.getTipo().getId()).get(p.getSubtipo().getId()).add(p);
			}
		}
		
		return map;
	}

	/**
	 * Preenche os autores principais de cada produção
	 * @param producoesToFill
	 */
	private void fillAutorPrincipal(List<Producao> producoesToFill) {
		if(ValidatorUtil.isNotEmpty(producoesToFill)){
			
			HashMap<Long, AutorProducao> mapaAutores = getDao(AutorProducaoDao.class).findPrincipalByProducoes(producoesToFill);
			for(Producao p : producoesToFill)
				p.setAutorPrincipal(mapaAutores.get(p.getId()));
		}
	}

	/**
	 * Marca as produções que são relevantes
	 * @param producoesToMark
	 */
	private void marcarProducaoRelevante(List<Producao> producoesToMark) {
		if(ValidatorUtil.isNotEmpty(producoesToMark)){
			
			HashMap<Long,ProducaoRelevante> map = getDao(ProducaoRelevanteDao.class).findByProducoesMap(producoesToMark);
			for(Producao p : producoesToMark)
				p.setExisteIgual(map.containsKey(p.getId()));
		}
	}

	/**
	 * Responsável por visualizar os dados de uma produção intelectual
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public void visualizar() throws Exception{
		checkTransacao(TRANSACAO_GERENCIAR_PRODUCAO, TRANSACAO_VISUALIZAR_PRODUCAO);
		
		long idProducao = getParameterLong("idProducao");
		objView = getGenericDao().findByPrimaryKey(Producao.class, idProducao);
		
		if(objView != null){
			objView.setValores(getValores(objView.getId()));
			objView.setFormulario(getGenericDao().findByPrimaryKey(CollectionUtil.toList(objView.getValores()).get(0).getItem().getFormulario()));			
			objView.setSelecionada(getDao(ProducaoRelevanteDao.class).isProducaoRelevante(objView.getId()));
			objView.setTrabalhosAssociados(new ArrayList<TrabalhoConclusaoProducao>());
			objView.setTrabalhosRemovidos(new ArrayList<TrabalhoConclusaoProducao>());
			
			preencherTrabalhosAssociados(idProducao, true);
			
			preecherAutores(true);
			
			for (ItemFormularioProducao item : objView.getFormulario().getItens()) {
				
				for (ValorItemFormularioProducao valor : objView.getValores()) {
					if (valor.getItem().equals(item)) {
						item.setValorItem(valor);
						break;
					}
				}
				
			}
		}
	}
	
	/**
	 * Responsável por recuperar uma produção intelectual que será alterada
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String preAlterar() throws Exception{
		checkTransacao(TRANSACAO_GERENCIAR_PRODUCAO);
		
		iniciarOperacao();
		reset();		
		
		long idProducao = getParameterLong("idProducao");
				
		if(isAlteracaoColeta()){
			idProducao = getIdObj();
			setAlteracaoColeta(false);
			resetConsulta();
			arvore.reset();
		}
		
		idProducaoAlteracao = idProducao;

		obj = getGenericDao().findByPrimaryKey(Producao.class, idProducao);			
		
		if(obj == null ){
			addMensagemErro("A produção selecionado não existe na base de dados, por favor selecione uma produção válida.");
			return cancelar();
		}
			 
		if(!subTipos.contains(obj.getSubtipo())) 
			subTipos.add( obj.getSubtipo() );
		
		anoPublicacao = Integer.parseInt(obj.getAnoProducao());
		
		inicializaAreaLinhaProjeto();
		
		preencherFormulario();
		
		preecherAutores(false);
		
		int numAbas = 1;
		while(numAbas <= 4)
			abasHabilitadas.put(numAbas++, true);
		
		if(getPaginacao() == null) {			
			setPaginacao(new PaginacaoListagem(1));
		}
		
		obj.setTrabalhosAssociados(new ArrayList<TrabalhoConclusaoProducao>());
		obj.setTrabalhosRemovidos(new ArrayList<TrabalhoConclusaoProducao>());
		preencherTrabalhosAssociados(idProducao, false);

		return DADOSGERAIS;
	}
	
	/**
	 * Verifica se Area, linha ou projeto de pesquisa é null e inicializa as variaveis
	 */
	private void inicializaAreaLinhaProjeto() {
		if(isEmpty(obj.getAreaConcentracao()))
			obj.setAreaConcentracao(new AreaConcentracaoPrograma());
		
		if(isEmpty(obj.getLinhaPesquisa()))
			obj.setLinhaPesquisa(new LinhaPesquisa());
		
		if(isEmpty(obj.getProjeto()))
			obj.setProjeto(new ProjetoPesquisa());
	}

	/**
	 * Responsável por preencher a coleção dos autores de produção
	 */
	private void preecherAutores(boolean view) {

		if(view){
			objView.setAutores(dao.findAutores(objView.getId()));
			
			int cont = 1;
			for(AutorProducao a : objView.getAutores())
				a.setNumeroOrdem(cont++);
		}else{
			obj.setAutores(dao.findAutores(obj.getId()));
			
			int cont = 1;
			for(AutorProducao a : obj.getAutores())
				a.setNumeroOrdem(cont++);
			
			modelAutores = new ListDataModel<AutorProducao>((List<AutorProducao>)obj.getAutores());
		}
		
	}

	/**
	 * Responsável por preencher os dados do formulário de produção
	 * 
	 * @throws ParseException
	 */
	private void preencherFormulario() throws ParseException {

		obj.setValores(dao.findValoresItens(obj.getId()));
		
		if(obj.getValores().isEmpty())
			return;
		
		Map<Long,ValorItemFormularioProducao> mapaItemFormularioValor = new HashMap<Long,ValorItemFormularioProducao>();
		
		for(ValorItemFormularioProducao valor : obj.getValores()) 
			mapaItemFormularioValor.put(valor.getItem().getId(), valor);
		
		formulario = CollectionUtil.toList(obj.getValores()).get(0).getItem().getFormulario();
		
		formulario.setItens(getDao(FormularioProducaoDao.class).findItens(formulario.getId()));
		
		List<ItemFormularioProducao> itens = CollectionUtil.toList(formulario.getItens());			
		
		for(ItemFormularioProducao item : itens) {
			if(mapaItemFormularioValor.containsKey(item.getId())) {
				if((item.getTipoDado().isAutocomplete() || item.getTipoDado().isCombo())) {						
					
					if(! ValidatorUtil.isEmpty(mapaItemFormularioValor.get(item.getId()).getIdValorClasse())) {
						item.setValor(mapaItemFormularioValor.get(item.getId()).getValor());
						item.setIdValor(mapaItemFormularioValor.get(item.getId()).getIdValorClasse());
					}
					else if(! ValidatorUtil.isEmpty(mapaItemFormularioValor.get(item.getId()).getValor())){
						item.setValor(mapaItemFormularioValor.get(item.getId()).getValor());
					}
					
				}
				else if(item.getTipoDado().isData()) {
					
					if(mapaItemFormularioValor.get(item.getId()).getValor() != null){							
						ListaMensagens lista = new ListaMensagens();
						ValidatorUtil.validateFormatoData(mapaItemFormularioValor.get(item.getId()).getValor(), item.getLabel(), lista);								
						if(!lista.isEmpty() || isEmpty(mapaItemFormularioValor.get(item.getId()).getValor())) {
							item.setValorData(null);
						} else {
							SimpleDateFormat formatadorNormal = new SimpleDateFormat ("dd/MM/yyyy");  
							item.setValorData((Date) formatadorNormal.parse(mapaItemFormularioValor.get(item.getId()).getValor()));
						}
						
					}else
						item.setValorData(null);
					
				} else {
					item.setValor(mapaItemFormularioValor.get(item.getId()).getValor());
				}
			} 		
		}
		
		formulario.setItens(itens);
	}
	
	/**
	 * Cancela a operação de CRUD em andamento
	 * @return
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public String cancelarOperacaoCRUD() throws DAOException, NegocioException{
		finalizarOperacao();
		return consultar(true);
	}
	
	/**
	 * Responsável por remover uma produção intelectual
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public String remover() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO_GERENCIAR_PRODUCAO);
		
		long idProducao = getParameterLong("id_producao");
		
		Producao producaoToRemove = getGenericDao().findByPrimaryKey(Producao.class, idProducao);
		
		processador.remover(producaoToRemove, false);
		
		addMensagemInformacao("Produção foi excluída com sucesso.");
		
		return consultar(false);
	}
	
	/**
	 * Verifica se o usuário possui permissão para alterar uma produção
	 */
	public boolean isPermiteAlterarProducao(Producao producao){
		return getProgramaIesAtual().getPrincipal() || producao.getInstituicaoEnsino().getId() == getIesAtual().getId();
	}
	
	/**
	 * Recupera os autores de uma produção intelectual
	 * 
	 * @return
	 * @throws DAOException
	 */
	public List<AutorProducao> getAutores() throws DAOException{
		return getDao(AutorProducaoDao.class).findByProducao(getParameterLong("idProducao"));
	}
	
	/**
	 * Recupera os valores de item de formulário vinculadas à produção intelectual
	 * 
	 * @return
	 * @throws DAOException
	 */
	public List<ValorItemFormularioProducao> getValores() throws DAOException{
		return getValores(getParameterLong("idProducao"));
	}
	
	private List<ValorItemFormularioProducao> getValores(long idProducao) throws DAOException{
		return dao.findValoresItens(idProducao);
	}
	
	/**
	 * Seleciona a produção
	 * 
	 * @param e
	 * @throws DAOException
	 */
	public void selecionaTipo(ValueChangeEvent e) throws DAOException{
		
		
		Long id = null;
		if(e.getNewValue() == null) {			
			return;
		} else {
			id = (Long)e.getNewValue();
		}
		
		formulario = new FormularioProducao();
		subTipos = getDao(SubtipoProducaoDao.class).findByTipoProducaoFormulario(id);
	}
	
	/**
	 * Limpa o nome do autor quando o combo de categoria é alterado
	 * 
	 * @param e
	 * @throws DAOException
	 */
	public void cleanAutorName(AjaxBehaviorEvent e) throws DAOException{
		autor.getRelacionamento().setId(0);
		autor.getRelacionamento().getSubPapel().setPessoa(new PessoaFisica());
		autor.setNaturezaAtuacao(new NaturezaAtuacao());
		autor.setPais(new Pais(Pais.PAIS_BRASIL));
		autor.setAreaConhecimento(new AreaConhecimento());
		autor.setNomeAutor("");
		autor.setNomeAbntAutor("");
		
	}
	
 
	
	/**
	 * Método responsável por selecionar um sub tipo de produção
	 * 
	 * @param e
	 * @throws DAOException
	 */
	public void selecionaSubtipo(ValueChangeEvent e) throws DAOException{
		
		Long id = null;
		if(e.getNewValue() == null) {			
			return;
		} else {
			id = (Long)e.getNewValue();
		}
		
		formulario = getDao(FormularioProducaoDao.class).findByTipoSubTipoAreaEAno(obj.getTipo().getId(), id, getProgramaAtual().getAreaConhecimento().getAreaAvaliacao().getId(), getAnoPublicacao());
		producoesSemelhantes = getDao(ProducaoSemelhanteDao.class).findProducaoSemelhanteSemReferencia(obj.getNome(), getProgramaAtual().getId(), obj.getInstituicaoEnsino().getId(), obj.getTipo().getId(), id, null);
		
		if(!ValidatorUtil.isEmpty(formulario))
			formulario.setItens(getDao(FormularioProducaoDao.class).findItens(formulario.getId()));
		else
			formulario = new FormularioProducao();
	}
	
	/**
	 * Responsável por recuperar todos os tipos de produção intelectual
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getTiposProducao() throws Exception{
		return toSelectItens(getDao(TipoProducaoDao.class).findAtivosFormulariosParaCadastroDeProdIntelectual(), "id", "nome");
	}
	
	/**
	 * Responsável por recuperar todos os tipos de produção envolvidos no Qualis.
	 * 
	 * @return
	 */
	public List<SelectItem> getTiposProducaoQualis(){
		return toSelectItens(getDao(TipoProducaoDao.class).findTiposQualis(), "id", "nome");
	}
	
	/**
	 * Responsável por recuperar todos os subtipos de produção intelectual de acordo com o tipo
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getSubtiposProducao() throws Exception{
		return toSelectItens(subTipos, "id", "nome");
	}
	
	/**
	 * Responsável por recuperar todos os tipos de produção intelectual.
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getTiposProducaoConsulta() throws Exception{
		return toSelectItens(getDao(TipoProducaoDao.class).findAtivosProjetado(), "id", "nome");
	}
	
	/**
	 * Recupera os tipos de produção vinculados a produção intelectual
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getTiposProducaoConsultaProdIntelectual() throws Exception{
		List<SelectItem> itens = new ArrayList<SelectItem>();
		SelectItem artistica = new SelectItem(TipoProducao.ARTISTICA,"ARTÍSTICA" );
		SelectItem bibliografica = new SelectItem(TipoProducao.BIBLIOGRAFICA,"BIBLIOGRÁFICA" );
		SelectItem tecnica = new SelectItem(TipoProducao.TECNICA,"TÉCNICA" );
		itens.add(artistica);
		itens.add(bibliografica);
		itens.add(tecnica);
		return itens;
	}
	
	/**
	 * Recupera todos os subtipos de produção intelectual de acordo com o tipo, utilizado na consulta
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getSubtiposProducaoConsulta() throws Exception{
		
		if(producao == null || producao.getTipo() == null) {
			return new ArrayList<SelectItem>();
		}	
		
		if(ValidatorUtil.isEmpty(producao.getTipo()))
			return toSelectItens(getDao(SubtipoProducaoDao.class).findAllProjetado(), "id", "nome");
		
		return toSelectItens(getDao(SubtipoProducaoDao.class).findProjetadoByTipoProducao(producao.getTipo().getId()), "id", "nome");
	}
	
	/**
	 * Recupera todos os projetos de pesquisa
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getProjetosPesquisaConsulta() throws Exception{
		if(checkLinha && producao.getLinhaPesquisa().getId() > 0){
			List<ProjetoPesquisa> projetos = getDao(ProjetoPesquisaDao.class).findProjetosByLinhaOrPrograma(0, producao.getLinhaPesquisa().getId(), getProgramaAtual().getId(), 0);
			return toSelectItens(projetos, "id", "nome");
		}
		if(getProgramaAtual().getId() > 0) {
			return toSelectItens(getDao(ProjetoPesquisaDao.class).findProjetosByLinhaOrPrograma(0, 0, getProgramaAtual().getId(), 0), "id", "nome");	
		}
		return null;
	}
	
	/**
	 * Responsável por recuperar o valor do item
	 * 
	 * @param item
	 * @param valor
	 * @return
	 * @throws Exception
	 */
	public String getValorAutocomplete(ValorItemFormularioProducao v) throws Exception {
		if( !ValidatorUtil.isEmpty(v.getItem()) && !ValidatorUtil.isEmpty(v.getItem().getListaValor()) &&  !ValidatorUtil.isEmpty(v.getItem().getListaValor().getClasse()) ) {
			return ((AbstractSeletor)getMBean(Class.forName(v.getItem().getListaValor().getClasse()))).getValor(String.valueOf(v.getIdValorClasse()));
		} else if (!ValidatorUtil.isEmpty(v.getValor()))
			return v.getValor();
		return "-";
	}
	
	/**
	 * Responsável por recuperar todas as categorias dos autores de uma produção intelectual
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getCategoriasMembrosProjeto() {
		if (ValidatorUtil.isEmpty(categoriasPossiveisMembroProjeto)) {
			SelectItem selecione = new SelectItem();
			selecione.setLabel("-- SELECIONE --");
			selecione.setValue(0);
			
			SelectItem docente = new SelectItem();
			docente.setLabel("Docente");
			docente.setValue(TipoPapelPessoa.TIPO_PAPEL_DOCENTE);
			
			SelectItem participante = new SelectItem();
			participante.setLabel("Participante Externo");
			participante.setValue(TipoPapelPessoa.TIPO_PAPEL_PARTICIPANTE_EXTERNO);
			
			SelectItem discente = new SelectItem();
			discente.setLabel("Discente");
			discente.setValue(TipoPapelPessoa.TIPO_PAPEL_DISCENTE);

			SelectItem posDoc = new SelectItem();
			posDoc.setLabel("Pós-Doc");
			posDoc.setValue(TipoPapelPessoa.TIPO_PAPEL_PESQUISADOR);

            SelectItem egresso = new SelectItem();
            egresso.setLabel("Egresso");
            egresso.setValue(TipoPapelPessoa.TIPO_PAPEL_EGRESSO);

			SelectItem todos = new SelectItem();
			todos.setLabel("TODOS");
			todos.setValue(TipoPapelPessoa.TODOS);
			
			SelectItem semCategoria = new SelectItem();
			semCategoria.setLabel("Sem Categoria");
			semCategoria.setValue(TipoPapelPessoa.SEM_CATEGORIA);

			categoriasPossiveisMembroProjeto = new ArrayList<>();
			categoriasPossiveisMembroProjeto.add(selecione);
			categoriasPossiveisMembroProjeto.add(discente);
			categoriasPossiveisMembroProjeto.add(docente);
			categoriasPossiveisMembroProjeto.add(participante);
			categoriasPossiveisMembroProjeto.add(posDoc);
            categoriasPossiveisMembroProjeto.add(egresso);
			categoriasPossiveisMembroProjeto.add(todos);
			categoriasPossiveisMembroProjeto.add(semCategoria);
		}

		return categoriasPossiveisMembroProjeto;
		
	}
	
	/**
	 * Inicializa o autor da produção intelectual a ser adicionado
	 * 
	 * @param e
	 */
	public void selecionaCategoria(AjaxBehaviorEvent e){
		autor = new AutorProducao();
	}
	
	/**
	 * Responsável por recuperar todas as áreas de concentração do programa
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasConcentracaoCombo() throws Exception{
		if(getProgramaAtual().getId() > 0)
			return toSelectItens(getDao(AreaConcentracaoProgramaDao.class).findByPrograma(getProgramaAtual().getId()), "id", "nome");
		return null;
	}	
	
	/**
	 * Responsável por recuperar todas as áreas de concentração do programa
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasConcentracaoCadastro() throws Exception{
		List<AreaConcentracaoPrograma> areas = getDao(AreaConcentracaoProgramaDao.class).findByProgramaCriadoAteDataAno(getProgramaAtual().getId(), null, obj.getAno());
	
		if(!isEmpty(obj.getAreaConcentracao()) && !areas.contains(obj.getAreaConcentracao()))
			areas.add(0, obj.getAreaConcentracao());
		
		return toSelectItens(areas, "id", "nome");
	}
	
	/**
	 * Responsável por recuperar todas as linhas de pesquisa de uam determinada área de concentração
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getLinhasPesquisaCombo() throws Exception{
		if(checkArea && !ValidatorUtil.isEmpty(area))
			return toSelectItens(getDao(LinhaPesquisaDao.class).findByAreaConcentracao(area.getId()), "id", "nome");
		if(getProgramaAtual().getId() > 0)
			return toSelectItens(getDao(LinhaPesquisaDao.class).findByPrograma(getProgramaAtual().getId()), "id", "nome");
		return null;
	}
	
	/**
	 * Responsável por recuperar todas as linhas de pesquisa de uam determinada área de concentração
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getLinhasPesquisaCadastro() throws Exception{
		
		if(isEmpty(obj.getAreaConcentracao()))
			obj.setAreaConcentracao(new AreaConcentracaoPrograma());
		
		List<LinhaPesquisa> linhas = null;
		
		if(obj.getAreaConcentracao().getId() > 0){
			linhas = getDao(LinhaPesquisaDao.class).findByAreaConcentracao(obj.getAreaConcentracao().getId());
		}else{
			linhas = getDao(LinhaPesquisaDao.class).findByProgramaCriadoAteDataAno(getProgramaAtual().getId(), null, obj.getAno());
		}
		
		if(!isEmpty(obj.getLinhaPesquisa()) && !linhas.contains(obj.getLinhaPesquisa()))
			linhas.add(0, obj.getLinhaPesquisa());
		
		for(LinhaPesquisa l : linhas) {	
			
			if(CalendarUtil.isAnteriorDataAtual(l.getDhFim()) && !ValidatorUtil.isEmpty(l.getDhFim())){
				l.setNome(l.getNome()+" (INATIVO)");
			}else {
				l.setNome(l.getNome()+" (ATIVO)");
			}		
		}	
				
		return toSelectItens(linhas != null ? linhas : new ArrayList<LinhaPesquisa>(), "id", "nome");
	}
	
	/**
	 * Seleciona a área de concentração e carrega as linhas de pesquisa relacionadas
	 * 
	 * @param e
	 * @throws DAOException 
	 */
	public void selecionaAreaConcentracao(AjaxBehaviorEvent e) throws DAOException{
		
		if(isEmpty(obj.getAreaConcentracao()))
			obj.setAreaConcentracao(new AreaConcentracaoPrograma());
		else
			obj.setAreaConcentracao(getGenericDao().findByPrimaryKey(obj.getAreaConcentracao()));
		
		obj.setLinhaPesquisa(new LinhaPesquisa());
		obj.setProjeto(new ProjetoPesquisa());
	}
	
	/**
	 * Recupera os dados da linha de pesquisa selecionada
	 * 
	 * @param e
	 * @throws DAOException 
	 */
	public void selecionaLinhaPesquisa(AjaxBehaviorEvent e) throws DAOException{
		
		if(isEmpty(obj.getLinhaPesquisa())){
			obj.setLinhaPesquisa(new LinhaPesquisa());
		}else
			obj.setLinhaPesquisa(getGenericDao().findByPrimaryKey(obj.getLinhaPesquisa()));

		obj.setProjeto(new ProjetoPesquisa());
	}
	
	/**
	 * Responsável por recuperar todos os projetos de pesquisa
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getProjetosPesquisaCadastro() throws Exception{
		if(isEmpty(obj.getLinhaPesquisa()))
			obj.setLinhaPesquisa(new LinhaPesquisa());
		
		List<ProjetoPesquisa> projetos = null;
				
		if(obj.getLinhaPesquisa().getId() > 0) {
			projetos = getDao(ProjetoPesquisaDao.class).findProjetosByLinhaOrPrograma(0, obj.getLinhaPesquisa().getId(), getProgramaAtual().getId(), 0);
		} else {
			projetos = getDao(ProjetoPesquisaDao.class).findProjetosByLinhaOrPrograma(obj.getAno(), 0, getProgramaAtual().getId(), 0);
		}
		
		if(!isEmpty(obj.getProjeto()) && !projetos.contains(obj.getProjeto()))
			projetos.add(0, obj.getProjeto());
		
		return toSelectItens(projetos != null ? projetos : new ArrayList<ProjetoPesquisa>(), "id", "nomeSituacaoProjeto");
	}
	
	/**
	 * Autocomplete das áreas de conhecimento
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> autocompleteAreasConhecimento(String codigoNome) throws Exception{
		return toSelectItens(getDao(AreaConhecimentoDao.class).findByNomeCodigoTipo(codigoNome, null, true), "id", "nome");
	}
	
	public String getDescricaoProducaoInconsistente(){
		return 	"Linhas em vermelho indicam que a produção intelectual está inconsistente. " +
				"Para remover a inconsistência, é necessário navegar por todas as abas do cadastro preenchendo os dados faltantes e concluir na última aba.";
	}
	
	public boolean isExisteFormulario(){
		return !ValidatorUtil.isEmpty(formulario);
	}
	
	public List<Producao> getProducoes() {
		return producoes;
	}

	public void setProducoes(List<Producao> producoes) {
		this.producoes = producoes;
	}
	
	public List<Producao> getProducoesSemelhantes() {
		return producoesSemelhantes;
	}

	public void setProducoesSemelhantes(List<Producao> producoesSemelhantes) {
		this.producoesSemelhantes = producoesSemelhantes;
	}

	public FormularioProducao getFormulario() {
		return formulario;
	}

	public void setFormulario(FormularioProducao formulario) {
		this.formulario = formulario;
	}

	public AutorProducao getAutor() {
		return autor;
	}

	public void setAutor(AutorProducao autor) {
		this.autor = autor;
	}

	public Map<Integer, Boolean> getAbasHabilitadas() {
		return abasHabilitadas;
	}

	public void setAbasHabilitadas(Map<Integer, Boolean> abasHabilitadas) {
		this.abasHabilitadas = abasHabilitadas;
	}
	
	public boolean abaHabilitada(int aba){
		return abasHabilitadas.get(aba);
	}

	public DataModel<AutorProducao> getModelAutores() {
		return modelAutores;
	}

	public void setModelAutores(DataModel<AutorProducao> modelAutores) {
		this.modelAutores = modelAutores;
	}

	public Producao getProducao() {
		return producao;
	}

	public void setProducao(Producao producao) {
		this.producao = producao;
	}

	public String getNomeAutorProducao() {
		return nomeAutorProducao;
	}

	public void setNomeAutorProducao(String nomeAutorProducao) {
		this.nomeAutorProducao = nomeAutorProducao;
	}

	public AreaConcentracaoPrograma getArea() {
		return area;
	}

	public void setArea(AreaConcentracaoPrograma area) {
		this.area = area;
	}

	public Integer getAno() {
		return ano;
	}

	public void setAno(Integer ano) {
		this.ano = ano;
	}

	public boolean isCheckTitulo() {
		return checkTitulo;
	}

	public void setCheckTitulo(boolean checkTitulo) {
		this.checkTitulo = checkTitulo;
	}

	public boolean isCheckAutor() {
		return checkAutor;
	}

	public void setCheckAutor(boolean checkAutor) {
		this.checkAutor = checkAutor;
	}

	public boolean isCheckArea() {
		return checkArea;
	}

	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
	}

	public boolean isCheckLinha() {
		return checkLinha;
	}

	public void setCheckLinha(boolean checkLinha) {
		this.checkLinha = checkLinha;
	}

	public boolean isCheckProjeto() {
		return checkProjeto;
	}

	public void setCheckProjeto(boolean checkProjeto) {
		this.checkProjeto = checkProjeto;
	}

	public boolean isCheckTipo() {
		return checkTipo;
	}

	public void setCheckTipo(boolean checkTipo) {
		this.checkTipo = checkTipo;
	}

	public boolean isCheckSubtipo() {
		return checkSubtipo;
	}

	public void setCheckSubtipo(boolean checkSubtipo) {
		this.checkSubtipo = checkSubtipo;
	}

	public boolean isCheckAno() {
		return checkAno;
	}

	public void setCheckAno(boolean checkAno) {
		this.checkAno = checkAno;
	}

	public boolean isCheckDocente() {
		return checkDocente;
	}

	public void setCheckDocente(boolean checkDocente) {
		this.checkDocente = checkDocente;
	}

	public String getNomeDocenteProducao() {
		return nomeDocenteProducao;
	}

	public void setNomeDocenteProducao(String nomeDocenteProducao) {
		this.nomeDocenteProducao = nomeDocenteProducao;
	}

	public Map<Long, Map<Long, List<Producao>>> getMapProducoes() {
		return mapProducoes;
	}

	public void setMapProducoes(HashMap<Long, Map<Long, List<Producao>>> mapProducoes) {
		this.mapProducoes = mapProducoes;
	}

	public int getAnoPublicacao() {
		return anoPublicacao;
	}

	public void setAnoPublicacao(int anoPublicacao) {
		this.anoPublicacao = anoPublicacao;
	}
	
	/**
	 * Método responsável por selecionar a área de concentração
	 * 
	 * @param e
	 * @throws DAOException
	 */
	public void selecionaAreaConcentracaoBusca(AjaxBehaviorEvent e) throws DAOException {
		producao.setLinhaPesquisa(new LinhaPesquisa());
		producao.setProjeto(new ProjetoPesquisa());
	}
	
	
	/**
	 * Método responsável por selecionar a linha de pesquisa
	 * 
	 * @param e
	 * @throws DAOException
	 */
	public void selecionaLinhaPesquisaConsulta(AjaxBehaviorEvent e)
			throws DAOException {
		if (ValidatorUtil.isEmpty(producao.getLinhaPesquisa()))
			producao.setLinhaPesquisa(new LinhaPesquisa());
		producao.setProjeto(new ProjetoPesquisa());
	}
	
	public Collection<SelectItem> getAllNaturezaAtuacao() throws Exception {
		return toSelectItens(getGenericDao().findAll(NaturezaAtuacao.class), "id", "denominacao");
	}

	public Boolean getCadastroSemAssociacao() {
		return cadastroSemAssociacao;
	}

	public void setCadastroSemAssociacao(Boolean cadastroSemAssociacao) {
		this.cadastroSemAssociacao = cadastroSemAssociacao;
	}

	public int getNrAbaAtual() {
		return nrAbaAtual;
	}

	public void setNrAbaAtual(int nrAbaAtual) {
		this.nrAbaAtual = nrAbaAtual;
	}

	public boolean isCheckInconsistente() {
		return checkInconsistente;
	}

	public void setCheckInconsistente(boolean checkInconsistente) {
		this.checkInconsistente = checkInconsistente;
	}

	public boolean isCheckInstituicaoEnsino() {
		return checkInstituicaoEnsino;
	}

	public void setCheckInstituicaoEnsino(boolean checkInstituicaoEnsino) {
		this.checkInstituicaoEnsino = checkInstituicaoEnsino;
	}

	public UploadedFile getAnexo() {
		return anexo;
	}

	public void setAnexo(UploadedFile anexo) {
		this.anexo = anexo;
	}
	
	public boolean isMostrarItemCondicional(ItemFormularioProducao item) {
		
		if (item == null)
			return false;			
		
		if(ValidatorUtil.isEmpty(item.getIdItemCondicional()) || ValidatorUtil.isEmpty(item.getValorItemCondicional()))
			return true;
		
		if(ValidatorUtil.isNotEmpty(item.getIdItemCondicional())) {
			for(ItemFormularioProducao i : formulario.getItens()) {
				if(item.getIdItemCondicional() == i.getId()) {
					try {
						Long valor = Long.parseLong(item.getValorItemCondicional());
						return valor == i.getIdValor();
					} catch (Exception e) {
						if(item.getValorItemCondicional().equals(i.getValor()))
							return true;						
						return false;
					}
				}
			}
		}
		
		return false;
	}
	
	public boolean isItemCondicional(ItemFormularioProducao item) {
		
		if (item == null)
			return false;			
		
		for(ItemFormularioProducao i : formulario.getItens()) {
			if(i.getIdItemCondicional() != null) {
				if (i.getIdItemCondicional().equals(new Long(item.getId()))) {
					return true;					
				}
			}
		}
		
		return false;
	}

	public long getIdProducaoAlteracao() {
		return idProducaoAlteracao;
	}

	public void setIdProducaoAlteracao(long idProducaoAlteracao) {
		this.idProducaoAlteracao = idProducaoAlteracao;
	}
	
	public List<SelectItem> autoCompleteTccByDiscente(String nome ) throws DAOException, ConfiguracaoAmbienteException {
		List<TrabalhoConclusao> trabalhos = getDao(TrabalhoConclusaoDao.class).findByNomeDiscente(nome, getProgramaAtual().getId());
		List<SelectItem> itens = new ArrayList<>();
		
		for(TrabalhoConclusao tcc : trabalhos) {
			SelectItem item = new SelectItem();
			item.setValue(tcc.getId());
			item.setLabel(tcc.getAutorSelecionado().getNomeAutor().toUpperCase() +" - " + tcc.getProducao().getNome());
			itens.add(item);
		}	
		
		return itens;
	}
	
	public void addTrabalhoAssociado() {
		
		long idTrabalho = getParameterInt("id_trabalho");
		TrabalhoConclusao trabalhoConclusao = getGenericDao().findByPrimaryKey(TrabalhoConclusao.class, idTrabalho);
		
		if(ValidatorUtil.isNotEmpty(trabalhoConclusao)) {
			
			for(TrabalhoConclusaoProducao trab : obj.getTrabalhosAssociados()){
				if(trab.getTrabalhoConclusao().getId() == trabalhoConclusao.getId()){
					addMensagemErro("O trabalho de conclusão já está associado à Produção.");
					return;
				}
			}
			
			if (anoPublicacao > 0) {
				if (trabalhoConclusao.getProducao().getAno() > anoPublicacao) {
					addMensagemErro("Não é possível associar um trabalho de conclusão de ano posterior ao ano da produção intelectual.");
					return;
				} else if (trabalhoConclusao.getProducao().getAno() < anoPublicacao) {
					
					boolean isTrabalhoColetado = getDao(TrabalhoConclusaoProducaoDao.class).isTrabalhoConclusaoColetado(idTrabalho);
					
					if(!isTrabalhoColetado) {
						Calendar anoProducao = Calendar.getInstance();
						anoProducao.setTime(trabalhoConclusao.getProducao().getDataProducao());
						addMensagemErro("Não é possível associar o trabalho de conclusão " + trabalhoConclusao.getProducao().getNome() +  " à produção, pois ele não fez parte da coleta do ano base " + anoProducao.get(Calendar.YEAR) + ".");
						return;
					}
					
				}
			}
			
			TrabalhoConclusaoProducao trabProd = new TrabalhoConclusaoProducao();
			trabProd.setTrabalhoConclusao(trabalhoConclusao);
			trabProd.setProducao(obj);
			trabProd.getTrabalhoConclusao().setAutorSelecionado(trabProd.getTrabalhoConclusao().getProducao().getAutores().get(0));
			trabProd.setProducaoProgramaAcademico(true);
			
			obj.getTrabalhosAssociados().add(trabProd);
			
			trabalhoAssociado = new TrabalhoConclusao();
			trabalhoAssociado.setProducao(new Producao());
		}
	}
		
	public void removerTrabalhoAssociado(AjaxBehaviorEvent e) {
		
		long idTrabalho = getParameterInt("id_trabalho");
		
		for(int i=0; i < obj.getTrabalhosAssociados().size(); i++) {
			if(obj.getTrabalhosAssociados().get(i).getTrabalhoConclusao().getId() == idTrabalho) {
				TrabalhoConclusaoProducao producao2 = obj.getTrabalhosAssociados().remove(i);
				if(producao2.getId() > 0)
					obj.getTrabalhosRemovidos().add(producao2);
					
				break;
			}
		}
	}
	
	private void preencherTrabalhosAssociados(long idProducao, boolean view) {
		List<TrabalhoConclusaoProducao> trabalhos = getDao(TrabalhoConclusaoProducaoDao.class).findTrabalhoConclusaoProducaoByProducao(idProducao);
		
		if(ValidatorUtil.isNotEmpty(trabalhos) && !view) {
			obj.getTrabalhosAssociados().addAll(trabalhos);
		}
		
		if(ValidatorUtil.isNotEmpty(trabalhos) && view) {
			objView.setTrabalhosAssociados(new ArrayList<TrabalhoConclusaoProducao>());
			objView.getTrabalhosAssociados().addAll(trabalhos);			
		}
	}
	
	public void visualizarArquivo() {
		checkTransacao(TRANSACAO_GERENCIAR_PRODUCAO, TRANSACAO_VISUALIZAR_PRODUCAO);
		
		long idProducao = getParameterLong("idProducao");
		long idItem = getParameterLong("idItem");
		
		String nomeArquivo = getParameter("nome");
		this.nomeArquivo = nomeArquivo;
		
		item = getGenericDao().findByPrimaryKey(ItemFormularioProducao.class, idItem);
		item.setValorItem(getDao(FormularioProducaoDao.class).getValorItem(idProducao, idItem));
		
	}
	
	public TrabalhoConclusao getTrabalhoAssociado() {
		return trabalhoAssociado;
	}

	public void setTrabalhoAssociado(TrabalhoConclusao trabalhoAssociado) {
		this.trabalhoAssociado = trabalhoAssociado;
	}
	
	public boolean isModalidadeAcademica(){
		return getProgramaAtual().getModalidade().isAcademica();
	}

	public ItemFormularioProducao getItem() {
		return item;
	}

	public void setItem(ItemFormularioProducao item) {
		this.item = item;
	}

	public String getNomeArquivo() {
		return nomeArquivo;
	}

	public void setNomeArquivo(String nomeArquivo) {
		this.nomeArquivo = nomeArquivo;
	}

	public static long getSerialversionuid() {
		return serialVersionUID;
	}

	public static String getTransacaoGerenciarProducao() {
		return TRANSACAO_GERENCIAR_PRODUCAO;
	}

	public static String getTransacaoVisualizarProducao() {
		return TRANSACAO_VISUALIZAR_PRODUCAO;
	}

	public static String getDadosgerais() {
		return DADOSGERAIS;
	}

	public static String getDetalhamento() {
		return DETALHAMENTO;
	}

	public static String getContexto() {
		return CONTEXTO;
	}

	public static String getListagem() {
		return LISTAGEM;
	}

	public ArvoreAreaConhecimento getArvore() {
		return arvore;
	}

	public ComponenteFormulario getCompFormulario() {
		return compFormulario;
	}

	public PosDocDao getPosDocDao() {
		return posDocDao;
	}

	public EgressoDao getEgressoDao() {
		return egressoDao;
	}

	public ProcessadorProducao getProcessador() {
		return processador;
	}

	public ProcessadorAssociarProducao getProcessadorAssociarProducao() {
		return processadorAssociarProducao;
	}

	public ProducaoDao getDao() {
		return dao;
	}

	public Map<Integer, String> getMapAbas() {
		return mapAbas;
	}

	public List<SelectItem> getCategoriasPossiveisMembroProjeto() {
		return categoriasPossiveisMembroProjeto;
	}

	public String getFiltroTitulo() {
		return filtroTitulo;
	}

	public String getFiltroNomeAutor() {
		return filtroNomeAutor;
	}

	public Long getFiltroIdInstituicaoEnsino() {
		return filtroIdInstituicaoEnsino;
	}

	public Long getFiltroIdArea() {
		return filtroIdArea;
	}

	public Long getFiltroIdLinha() {
		return filtroIdLinha;
	}

	public Long getFiltroIdProjeto() {
		return filtroIdProjeto;
	}

	public Long getFiltroIdTipo() {
		return filtroIdTipo;
	}

	public Long getFiltroIdSubtipo() {
		return filtroIdSubtipo;
	}

	public Integer getFiltroAno() {
		return filtroAno;
	}

	public String getFiltroNomeDocente() {
		return filtroNomeDocente;
	}

	public List<SubtipoProducao> getSubTipos() {
		return subTipos;
	}
	
	private void setIsProgramaAtivo() {
		this.isProgramaAtivo = getProgramaAtual().getSituacaoPrograma().getTipoSituacao().getId() != TipoSituacao.DESATIVADO;
	}
	
	public boolean isProgramaAtivo() {
		return isProgramaAtivo;
	}
	
	
}
