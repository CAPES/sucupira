package br.gov.capes.sucupira.pcn.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.sql.Date;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.commons.validator.routines.ISBNValidator;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CollectionUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.factory_dao.facade.FacadeFabricaDao;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.VeiculoPublicacaoAdapter;
import br.gov.capes.sucupira.avaliacao.dominio.ConfiguracaoAvaliacao;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametroAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametrosGeraisAvaliacao;
import br.gov.capes.sucupira.coletaonline.componente.ComponenteFormulario;
import br.gov.capes.sucupira.coletaonline.dao.FormularioProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.SubtipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ItemFormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItemFormulario;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.SolicitacaoCadastroVeiculo;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.lattes.jsf.LeitorCurriculoLattes;
import br.gov.capes.sucupira.pcn.dao.PropostaDocenteDao;
import br.gov.capes.sucupira.pcn.dao.PropostaProducaoDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocente;
import br.gov.capes.sucupira.pcn.dominio.PropostaItemValorProducao;
import br.gov.capes.sucupira.pcn.dominio.PropostaProducao;
import br.gov.capes.sucupira.pcn.dominio.PropostaProducaoAutor;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorPropostaProducao;

/**
 * MBean responsável pelas consultas gerais referentes as propostas de produções intelectuais
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class PropostaProducoesMBean extends AbstractPropostaMBean{
	
	private static final long serialVersionUID = -8497582706335240495L;

	private final static String PROPOSTA_PRODUCOES = "/public/proposta/propostaProducoes";
	
	private final static String SOLICITAR_VEICULO = "/public/proposta/formSolicitacaoVeiculo";
	
	private final static String IMPORTAR_LATTES = "/public/proposta/importarLattes";
	
	
	private final static String PRODUCOES_SELECIONADAS = "/public/proposta/producoesselecionadas";
	
	/** Responsável pelas validações de regra referente a proposta de produção intelectual */
	@EJB
	private ProcessadorPropostaProducao processador;
	
	/** Responsável pelos dados de formulário */
	@Inject
	private ComponenteFormulario compFormulario;
	
	/** Responsável pelo leitor de currículo lattes */
	@Inject
	private LeitorCurriculoLattes leitorCurriculo;
	
	/** Indica o docente a ser associado à produção intelectual */
	private PropostaProducao producao;
	
	/** Indica o formulário da produção */
	private FormularioProducao formulario;
	
	/** Indica as produções importadas do lattes de um docente */
	private List<Producao> producoesLattes;
	
	
	/** Indica as produções selecionadas da importação */
	private Map<Long, Producao> producoesLattesSelecionadas;
	
	/** Indica se é uma operação de alteração de uma produção associada à proposta */
	private boolean alterarProducao;
	
	/** Indica todas as produções associadas à proposta */ 
	private List<PropostaProducao> producoes;
	
	/** Representa o ano de produção intelectual relacionada ao lattes */
	private Integer anoProducaoLattes;
	
	/** Representa a proposta de curso relacionada a Docente  */
	private PropostaDocente docente;
	
	/** Representa a solicitação do cadastro de veículo */
	private SolicitacaoCadastroVeiculo solVeiculo;
	
	/** Lista com as solicitações de veículos da proposta */
	private List<SolicitacaoCadastroVeiculo> solicitacoesVeiculos;
	
	/**Representa se todas as produções estão selecionadas*/
	private boolean selecionadaAllproducoes;
	
	private boolean selecionadaTodasProducoes;
	
	/**Respresenta se irá ilustrar os autores das producoes*/
	private boolean ilustrarAutores;
	
	/**Lista os autores da proposta produção*/
	private List<PropostaProducaoAutor> autoresPropostaProducao;
	
	/**Autor a ser cadastrado*/
	private PropostaProducaoAutor autorCadastrar;
	
	/**Lista os autores da proposta produção selecionados serem removidos */
	private List<PropostaProducaoAutor> autoresPropostaRemovidos;
	
	private Map<PropostaProducao, Boolean> mapaSelecionados;
	
	private Integer anoProducao;
	
	/**
	 * Construtor padrão
	 */
	public PropostaProducoesMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		
		producao = new PropostaProducao();
		producao.inicializaDados();
		producoesLattes = new ArrayList<Producao>();
		producoesLattesSelecionadas = new HashMap<Long, Producao>();
		producoes = new ArrayList<PropostaProducao>();
		anoProducaoLattes = CalendarUtil.getAnoAtual();
		inicializaFormulario();
		solicitacoesVeiculos = new ArrayList<SolicitacaoCadastroVeiculo>();
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(IMPORTAR_LATTES);
		selecionadaAllproducoes=false;
		selecionadaTodasProducoes = false;
		ilustrarAutores=false;
		autoresPropostaProducao =  new ArrayList<PropostaProducaoAutor>();
		autoresPropostaRemovidos = new ArrayList<PropostaProducaoAutor>();
		autorCadastrar = new PropostaProducaoAutor();
		mapaSelecionados = new HashMap<PropostaProducao, Boolean>();
		anoProducao	= null;
	}

	@Override
	public String iniciar() throws ArqException{
		if(!isAtivo()){
			setAtivo(true);
			
			reset();
		}
		
		docente = new PropostaDocente();
		docente.inicializaDados();
		
		producao = new PropostaProducao();
		producao.inicializaDados();
		
		formulario = new FormularioProducao();
		autoresPropostaProducao =  new ArrayList<PropostaProducaoAutor>();
		autoresPropostaRemovidos = new ArrayList<PropostaProducaoAutor>();
		autorCadastrar = new PropostaProducaoAutor();
		proposta.setProducoes(new ArrayList<PropostaProducao>());
		carregarDocentes();
		alterarProducao = false;
		anoProducao = null;
		producoes = getGenericDao().findByField(PropostaProducao.class, "docente.propostaPrograma.id", proposta.getId());
		
		return redirect(PROPOSTA_PRODUCOES);
	}
	
	/**
	 * Método que realiza a chamada a consulta de docentes
	 */
	private void carregarDocentes(){
		proposta.setDocentes(getDao(PropostaDocenteDao.class).findDocentesByPropostaPrograma(proposta.getId()));
	}
	
	/**Valida os dados das produções importadas pelo Lattes
	 * 
	 * @return boolean
	 * @param producaoLattes
	 * @throws Exception
	 * */
	private boolean validaProducaoLattes(Producao producaoLattes) throws Exception{
		int anoProducao = CalendarUtil.getAno(proposta.getCalendario().getDataInicial()) - anoProducaoLattes;
		if((proposta.getModalidade().isAcademica() && anoProducao > PropostaProducao.ANO_LIMITE_ACADEMICO) && anoProducaoLattes != ParametroHelper.getInstance().getParametroInt(ParametrosGerais.ANO_PERMITIDO_APCN_LATTES))
			return false;
		else if((proposta.getModalidade().isProfissional() && anoProducao > PropostaProducao.ANO_LIMITE_PROFISSIONAL) && anoProducaoLattes != ParametroHelper.getInstance().getParametroInt(ParametrosGerais.ANO_PERMITIDO_APCN_LATTES))
			return false;
			
		return true;
	}

	
	
	/**
	 * Valida os dados obrigatórios da produção
	 * 
	 * @return
	 * @throws Exception 
	 */
	private boolean validaProducao() throws Exception{
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(docente, "Docente", erros);
		ValidatorUtil.validateRequired(producao.getData(), "Data da Produção", erros);
		ValidatorUtil.validateRequired(producao.getNome(), "Nome", erros);
		ValidatorUtil.validateMaxCaracteres(producao.getNome(), 2000, "Nome", erros);
		ValidatorUtil.validateRequired(producao.getTipo(), "Tipo de Produção", erros);
		ValidatorUtil.validateRequired(producao.getSubtipo(), "Subtipo de Produção", erros);
		
		if(!ValidatorUtil.isEmpty(producao.getData()))
			ValidatorUtil.validaDataMaiorDataAtual(producao.getData(), "Data da Produção", erros);
		
		compFormulario.validate(formulario, erros, -1);
		
		if(!ValidatorUtil.isEmpty(producao.getData()) && !producao.isDestaque()){
			int anoProducao = CalendarUtil.getAno(proposta.getCalendario().getDataInicial()) - CalendarUtil.getAno(producao.getData());
						
			if((proposta.getModalidade().isAcademica() && anoProducao > PropostaProducao.ANO_LIMITE_ACADEMICO) 
					&& CalendarUtil.getAno(producao.getData()) <= ParametroHelper.getInstance().getParametroInt(ParametrosGerais.ANO_PERMITIDO_APCN_LATTES))
				erros.addErro("Não é possível inserir uma produção intelectual para anos anteriores a " + ParametroHelper.getInstance().getParametroInt(ParametrosGerais.ANO_PERMITIDO_APCN_LATTES));
			else if((proposta.getModalidade().isProfissional() && anoProducao > PropostaProducao.ANO_LIMITE_PROFISSIONAL) 
					&& CalendarUtil.getAno(producao.getData()) <= ParametroHelper.getInstance().getParametroInt(ParametrosGerais.ANO_PERMITIDO_APCN_LATTES))
				erros.addErro("Não é possível inserir uma produção intelectual para anos anteriores a " + ParametroHelper.getInstance().getParametroInt(ParametrosGerais.ANO_PERMITIDO_APCN_LATTES));
		}
		
		int limiteDestaques = 0;
		for(PropostaProducao p : proposta.getProducoes()){
			
			if (!p.equals(producao)){
				if(p.isDestaque())
					limiteDestaques++;
			} else if (producao.isDestaque())
				limiteDestaques++;
		}
		
		if (!proposta.getProducoes().contains(producao) && producao.isDestaque())
			limiteDestaques++;
		
		if(limiteDestaques > PropostaProducao.PRODUCOES_LIMITE_DESTAQUE)
			erros.addErro("Não é possível inserir mais de " + PropostaProducao.PRODUCOES_LIMITE_DESTAQUE + " produções de destaque.");
		
		ConfiguracaoAvaliacao parametroMaxProducoes = ParametroAvaliacaoHelper.getInstance().getObjetoParametro(ParametrosGeraisAvaliacao.NR_MAX_PRODUCOES_ASSOCIADAS_DOCENTE_APCN);
		if (!alterarProducao && Integer.valueOf(parametroMaxProducoes.getValor()) > 0 && parametroMaxProducoes.isAtivo() && ValidatorUtil.isNotEmpty(producoes)) {
			int qtdProducoesAssociadasDocente = 0;
			Long idDocenteProducao = docente.getId();
			for (PropostaProducao p : producoes) {
				if (p.getDocente().getId() == idDocenteProducao) {
					qtdProducoesAssociadasDocente += 1;
					if (qtdProducoesAssociadasDocente >= Integer.valueOf(parametroMaxProducoes.getValor())) {
						erros.addErro("Só é possível cadastrar no máximo " + Integer.valueOf(parametroMaxProducoes.getValor()) + " produções intelectuais por docente.");
						break;
					}
				}
			}
		}
		
		if(!erros.isEmpty())
			return false;
		
		return true;
	}
	
	/**
	 * Responsável por adicionar uma produção à proposta
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String adicionarProducao() throws Exception{
		compFormulario.preencherValorListaItem(formulario);
		
		inserirDataProducao(producao);
		
		if(!validaProducao() && !erros.isEmpty()){
			addMensagens(erros);
			return null;
		}
		
		producao.setDocente(docente);
		producao.setTipo(getGenericDao().findByPrimaryKey(producao.getTipo()));
		producao.setSubtipo(getGenericDao().findByPrimaryKey(producao.getSubtipo()));

		for(ItemFormularioProducao i : formulario.getItens()){
			PropostaItemValorProducao item = new PropostaItemValorProducao();
			
			if(alterarProducao)
				item = producao.getItensMap().get(i.getId());
			
			if(item == null)
				item = new PropostaItemValorProducao();
			
			item.setItemFormulario(i);
			
			if(i.getTipoDado().isAutocomplete() || i.getTipoDado().isCombo()){
				item.setValor(String.valueOf(i.getValor()));
				item.setIdValorClasse(i.getIdValor());
			}
			else if(i.getTipoDado().isData()){
				if(i.getValorData() != null)
					item.setValor(CalendarUtil.format(i.getValorData(), "dd/MM/yyyy"));
				else if(i.getValor() != null)
					item.setValor(i.getValor());
				else
					item.setValor("");
			}
			else
				item.setValor(i.getValor());
			
			item.setListaValorItem(i.getListaValor());
			item.setListaValorItemFormulario(null);
			
			if(!alterarProducao)
				producao.getItens().add(item);
		}
		
		for(PropostaProducaoAutor autor : autoresPropostaRemovidos)
			processador.removeAutorProposta(autor);
		
		autoresPropostaRemovidos = new ArrayList<PropostaProducaoAutor>();
		processador.cadastrarProducao(producao);
		for(PropostaProducaoAutor autor : autoresPropostaProducao){
			autor.setPropostaProducao(producao);
			processador.cadastrarPropostaProducaoAutor(autor);
		}
		processador.cadastrarPropostaProducaoAutores(autoresPropostaProducao);
		if(alterarProducao)
			addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Produção");
		else
			addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Produção");
		
		selecionaDocente(null);
		alterarProducao = false;
		carregarDocentes();
		reset();
		
		carregarDadosListagem();
		
		return redirect(PROPOSTA_PRODUCOES);
	}

	private void inserirDataProducao(PropostaProducao producao) throws ParseException {
		String data = "01/01/" + anoProducao;
		
		DateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");
		Date date = new java.sql.Date( ((java.util.Date)formatter.parse(data)).getTime());
		producao.setData(date);
	}
	
	/**
	 * Responsável por atualizar uma produção já adicionada
	 * 
	 * @param p
	 * @throws Exception 
	 */
	public void atualizarProducao(PropostaProducao p) throws Exception{
		alterarProducao = true;
		reset();
		
		p.setDocente(docente);
		autoresPropostaProducao = new ArrayList<PropostaProducaoAutor>();
		autoresPropostaRemovidos = new ArrayList<PropostaProducaoAutor>();
		producao = p;
		anoProducao = CalendarUtil.getAno(p.getData());
		
		formulario = getDao(FormularioProducaoDao.class).findByTipoSubTipoAreaEAno(producao.getTipo().getId(), producao.getSubtipo().getId(), 0, CalendarUtil.getAnoAtual());
		formulario.setItens(getDao(FormularioProducaoDao.class).findItens(formulario.getId()));
		
	
		if(!ValidatorUtil.isEmpty(producao) && ValidatorUtil.isEmpty(producao.getItens())){
			producao.setItens(getGenericDao().findByField(PropostaItemValorProducao.class, "producao.id", producao.getId()));
			autoresPropostaProducao=(getGenericDao().findByField(PropostaProducaoAutor.class, "propostaProducao.id", producao.getId()));
			
		}
		
		Map<Long, PropostaItemValorProducao> itensProposta = null;
				
		if(producao.getId() > 0)		
			itensProposta = getDao(PropostaProducaoDao.class).findItens(producao.getId());
		else{
			itensProposta = new HashMap<Long, PropostaItemValorProducao>();
					
			for(PropostaItemValorProducao i : producao.getItens())
				itensProposta.put(i.getItemFormulario().getId(), i);
				
		}
		
		for(ItemFormularioProducao item : formulario.getItens()){
			
			PropostaItemValorProducao propostaItem = itensProposta.get(item.getId());
			
			
			if(propostaItem == null){
				addMensagemErro("Ocorreu um erro no preenchimento nos itens da proposta.");
				return;
			}
				
			
			if((item.getTipoDado().isAutocomplete() || item.getTipoDado().isCombo())) {						
				
				if(! ValidatorUtil.isEmpty(propostaItem.getIdValorClasse()) && item.getListaValor().getId() != getIdAutoCompleteISSN()) {
				
					item.setValor(String.valueOf(propostaItem.getValor()));
					item.setIdValor(propostaItem.getIdValorClasse());
				
				}else if(ValidatorUtil.isNotEmpty(String.valueOf(propostaItem.getValor()))){
					
					item.setValor(String.valueOf(propostaItem.getValor()));
				
					if(item.getListaValor().getId() == getIdAutoCompleteISSN()){
						
						if(propostaItem.getIdValorClasse() > 0){
							String tituloIssn = FacadeFabricaDao.getFabricaQualis().getVeiculoPublicacaoDao().findTituloById(propostaItem.getIdValorClasse());
							if(ValidatorUtil.isNotEmpty(tituloIssn)){
								item.setIdValor(propostaItem.getIdValorClasse());
								item.setValor(tituloIssn);
							}else{
								item.setIdValor(0);
								item.setValor("");
							}
						}
						
					}
					
				}
				
			}
			else if(item.getTipoDado().isData()){
				String data = propostaItem.getValor();
				if(data != null){
					item.setValorData(CalendarUtil.criarData(data));
					item.setValor(data);
				} else
					item.setValor("");
			}
			else{
				if(propostaItem.getValor() == null || (propostaItem.getValor() != null && propostaItem.getValor().equals("null")))
					item.setValor("");
				else
					item.setValor(propostaItem.getValor());
			}
				
		}
		carregarDadosListagem();
	}
	/**
	 * Responsável por remover um autor de uma produção
	 * @param p
	 * @throws DAOExcecption
	 * */
	public String removerAutor(PropostaProducaoAutor autor) throws DAOException{
		
		autoresPropostaRemovidos.add(autor);
		autoresPropostaProducao.remove(autor);
		return redirect(PROPOSTA_PRODUCOES);
	}
	
	/**
	 * Responsável por remover uma produção já adicionada
	 * 
	 * @param p
	 * @throws DAOException 
	 */
	public String removerProducao(PropostaProducao p) throws DAOException{
		processador.removeProducao(p);
		addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Produção");
		alterarProducao = false;
		
		PropostaDocente docente = producao.getDocente();
		
		reset();
		
		producao.setDocente(docente);
		carregarDocentes();
		carregarDadosListagem();
		
		return redirect(PROPOSTA_PRODUCOES);
	}
	
	public String removerProducoes() throws DAOException, NegocioException {
		List<PropostaProducao> listaProducoes = getProducoesSelecionadas();
		
		if (!validaProducoes(listaProducoes))
			return null;
		
		processador.removerProducoes(listaProducoes);
		addMensagemInformacao("Produções foram removidas com sucesso.");
		alterarProducao = false;
		
		PropostaDocente docente = producao.getDocente();
		
		reset();
		
		producao.setDocente(docente);
		carregarDocentes();
		carregarDadosListagem();
		
		return redirect(PROPOSTA_PRODUCOES);
	}
	
	public boolean validaProducoes(List<PropostaProducao> producoesSelecionadas) throws NegocioException {
		erros = new ListaMensagens();
		
		if (producoesSelecionadas.isEmpty())
			erros.addErro("Nenhum registro foi selecionado. É obrigatório selecionar ao menos um item para prosseguir.");
		
		if (!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		
		return true;
	}
	
	/**
	 * Responsável por cancelar a atualização de uma produção já adicionada
	 */
	public void cancelarAtualizarProducao() throws DAOException{
		alterarProducao = false;
		reset();
	}
	
	public void visualizarTodasProducoes() throws DAOException{
		producoes = getGenericDao().findByField(PropostaProducao.class, "docente.propostaPrograma.id", proposta.getId());
	}
	
	
	/**
	 * Responsável por validar o ano de referência para produções Lattes
	 * @throws DAOException 
	 * 
	 * */
	
	public boolean validateAnoProducaoLattes() throws DAOException{
		int anoProducao = CalendarUtil.getAno(proposta.getCalendario().getDataInicial()) - anoProducaoLattes;
		if(anoProducao > PropostaProducao.ANO_LIMITE_ACADEMICO
				|| anoProducaoLattes < ParametroHelper.getInstance().getParametroInt(ParametrosGerais.ANO_PERMITIDO_APCN_LATTES))
				return false;
		return true;
	}
	
	
	/**
	 * Responsável por realizar a importação do currículo lattes do docente
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String consultar(){
		try{
			carregarCurriculoLattes();
			selecionadaAllproducoes = false;
			return IMPORTAR_LATTES;
		}catch(Exception e){
			addMensagemAviso(e.getMessage());
		}
		return PROPOSTA_PRODUCOES;
	}
	
	/**
	 * Responsável por realizar a busca do currículo lattes do docente 
	 * 
	 * */
	public void carregarCurriculoLattes()throws Exception {
		setPaginacao(new PaginacaoListagem(1));
		
		if(isExisteDocente()){
            if(!validateAnoProducaoLattes()){
            	addMensagemErro("Não é possível inserir uma produção intelectual para anos anteriores a " + ParametroHelper.getInstance().getParametroInt(ParametrosGerais.ANO_PERMITIDO_APCN_LATTES));
            	return;
            }
            
			if(ValidatorUtil.isEmpty(docente.getPessoa()))
				docente = getDao(PropostaDocenteDao.class).carregaInformacoesDocente(docente.getId());
			
			producoesLattes = leitorCurriculo.getProducoes(docente.getPessoa().getIdentificador(), anoProducaoLattes);
			
			if(ValidatorUtil.isEmpty(producoesLattes))
				addMensagemErro("Não há produções no lattes para o ano de " + anoProducaoLattes + ".");
			
			producoesLattesSelecionadas = new HashMap<Long, Producao>();
			for(Producao p : producoesLattes){
				if(validaProducaoLattes(p)){
					for(AutorProducao autor : p.getAutores())
						autor.setSelecionado(true);
					producoesLattesSelecionadas.put(p.getIdProducaoLattes(), p);
				}
			}
		}
		
		if(getPaginacao() == null)
			setPaginacao(new PaginacaoListagem(1));
	}
	
	/**
	 * Responsável por listar somente as produções selecionadas
	 * */
	 
	public String listarProducoesSelecionadas(){
		int qtdProducoesSelecionadas=0;
		
		if(!ValidatorUtil.isEmpty(proposta.getProducoes()) && proposta.getProducoes().size()==5){
			addMensagemErro("Permitido importar somente até cinco produções selecionadas.");
            return null;
		}
		
		if(!getProducoesLattesSelecionadas().isEmpty()) {		
			for (Producao producao : getProducoesLattesSelecionadas().values()) {
				if(producao.isSelecionada()) {
					qtdProducoesSelecionadas++;
				}
			}
		}

		if(qtdProducoesSelecionadas > 5 || (proposta.getProducoes().size()+qtdProducoesSelecionadas) >5) {
            addMensagemErro("Permitido importar somente até cinco produções selecionadas.");
            return null;
        }			
		
		return PRODUCOES_SELECIONADAS;
	}
	
	
	
	/**
	 * Responsável por realizar a importação do currículo lattes do docente
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String importarLattes(){
		anoProducaoLattes = CalendarUtil.getAnoAtual();
		producoesLattes = new ArrayList<Producao>();
		producoesLattesSelecionadas = new HashMap<Long, Producao>();
		return IMPORTAR_LATTES;
	}
	
	/**
	 * método responsável por voltar a proposta produções
	 * 
	 * */
	
	public String voltarProducoes(){
		return PROPOSTA_PRODUCOES;
	}
	
	
	/**
	 * Responsável por adicionar o cooautor a uma produção
	 * 
	 * @throws Exception
	 **/
	public void adicionarAutorProducao() throws Exception{
		
		if(ValidatorUtil.isEmpty(autorCadastrar.getNmAutor())){
			addMensagemErro("É necessário informar pelo menos o nome do coautor.");
		}else{
			autorCadastrar.setPropostaProducao(producao);
			autoresPropostaProducao.add(autorCadastrar);
			autorCadastrar= new PropostaProducaoAutor();
		}
	}
	
	/**
	 * Responsável por adicionar as produções selecionadas da importação do lattes
	 * 
	 * @throws Exception 
	 */
	public String adicionarProducoesImportadas() throws Exception{
		
		List<PropostaProducao> producoesLattesAdicionadas = new ArrayList<PropostaProducao>();
		List<PropostaProducaoAutor> autoresPropostaProducaoAutor = new ArrayList<PropostaProducaoAutor>();
		
		for(Producao producao : producoesLattesSelecionadas.values()){
			if(producao.isSelecionada()){
				PropostaProducao p = new PropostaProducao();
				p.inicializaDados();
				
				p.setDocente(this.docente);
				p.setNome(producao.getNome());
				p.setTipo(producao.getTipo());
				p.setSubtipo(producao.getSubtipo());
				p.setData(producao.getDataProducao());
				
				for(ItemFormularioProducao i : producao.getFormulario().getItens()){
					PropostaItemValorProducao item = new PropostaItemValorProducao();

					item.setItemFormulario(i);
					item.parseToProposta(i);
					
					item.setListaValorItem(i.getListaValor());
					item.setListaValorItemFormulario(null);
					
					p.getItens().add(item);
				}
				
				for(AutorProducao autor : producao.getAutores()){
					if(autor.isSelecionado()){
						PropostaProducaoAutor autorProposta = new PropostaProducaoAutor();
						autorProposta.setPropostaProducao(p);
						autorProposta.setNmAutor(autor.getNome());
						autorProposta.setNmAbnt(autor.getNomeAbntAutor());
						autoresPropostaProducaoAutor.add(autorProposta);
					}
				}
					
				
				
				producoesLattesAdicionadas.add(p);
			}
		}
		formulario = new FormularioProducao();
		producoesLattesSelecionadas = new HashMap<Long, Producao>();
		
		processador.cadastrarProducoes(producoesLattesAdicionadas);
		processador.cadastrarPropostaProducaoAutores(autoresPropostaProducaoAutor);
		carregarDadosListagem();
		return redirect(PROPOSTA_PRODUCOES);
	}
	
	/**
	 * responsável por selecionar todas as produções
	 * 
	 * */
	public void selecionaAllProducoes(){
		if(selecionadaAllproducoes){
			for(Producao producao : producoesLattesSelecionadas.values()){
				producao.setSelecionada(true);
				for(AutorProducao autor : producao.getAutores())
					autor.setSelecionado(true);
				}
		}else{
			for(Producao producao : producoesLattesSelecionadas.values()){
				producao.setSelecionada(false);
				for(AutorProducao autor : producao.getAutores())
					autor.setSelecionado(false);
			}

		}
	}
	
	public void selecionaTodasProducoes(){
		if(selecionadaTodasProducoes)
			for(Entry<PropostaProducao, Boolean> e : mapaSelecionados.entrySet())
				e.setValue(true);
		else
			for(Entry<PropostaProducao, Boolean> e : mapaSelecionados.entrySet())
				e.setValue(false);
	}
	
	/**
	 * Responsável por selecionar uma produção importada
	 * 
	 * @param p
	 */
	public void selecionaProducao(Producao p){
		p.setSelecionada(!p.isSelecionada());
	}
	
	@Override
	public ListaMensagens validate() throws ArqException{
		erros = new ListaMensagens();
		
		Map<PropostaDocente, List<PropostaProducao>> mapaProducoesProposta = getDao(PropostaProducaoDao.class).findProjetadoProducoesByProposta(proposta.getId());
		
		//Solução temporária para liberação de versão.
		List<PropostaProducao> producoes = new ArrayList<>();
		for (List<PropostaProducao> listProducoes : mapaProducoesProposta.values()) {
			producoes.addAll(listProducoes);
		}
		//18/01/22 - Redmine 39661 - Comentado para resolver problema pontual da versão.Será preciso ajustar o metodo para implementar o Comparable para evitar erro de CastException.
		//List<PropostaProducao> producoes = CollectionUtil.getAllInOne(mapaProducoesProposta.values());
		
		if (ValidatorUtil.isNotEmpty(mapaProducoesProposta) && !producoes.isEmpty()){
			
			Map<Long,List<PropostaItemValorProducao>> itensPropostas = 
					getDao(PropostaProducaoDao.class).findValoresItensByidsProducoes(producoes);
			
			ConfiguracaoAvaliacao parametroMaxProducoes = ParametroAvaliacaoHelper.getInstance().getObjetoParametro(ParametrosGeraisAvaliacao.NR_MAX_PRODUCOES_ASSOCIADAS_DOCENTE_APCN);
			for (Entry<PropostaDocente, List<PropostaProducao>> quantitativosDocente  : mapaProducoesProposta.entrySet()) {
				if (quantitativosDocente.getValue().isEmpty()){
					erros.addErro(quantitativosDocente.getKey().getPessoa().getNome() + ": É necessário informar pelo menos uma produção intelectual.");
				} else {
					if ((Integer.valueOf(parametroMaxProducoes.getValor()) > 0 && parametroMaxProducoes.isAtivo()) 
							&& quantitativosDocente.getValue().size() > Integer.valueOf(parametroMaxProducoes.getValor())){
							erros.addErro("Só é possível cadastrar no máximo " + Integer.valueOf(parametroMaxProducoes.getValor()) + " produções intelectuais para o docente " + quantitativosDocente.getKey().getPessoa().getNome() + "." );
					}
					
					for (PropostaProducao producao : quantitativosDocente.getValue()){
						
						producao.setDocente(quantitativosDocente.getKey());
						producao.setItens(itensPropostas.get(producao.getId()));
						try {
							validateItemFormulario(producao, erros);
						} catch (ParseException e) {
							e.printStackTrace();
							return null;
						}
					}
				}
				
			}

		} else {
			erros.addErro("É necessário informar pelo menos uma produção intelectual aos docentes.");
		}
		return erros;
	}
	
	private void validateItemFormulario(PropostaProducao producao, ListaMensagens lista) throws ParseException{
		ListaMensagens erroProducao = new ListaMensagens();
		for (PropostaItemValorProducao i : producao.getItens()){
			validaRegrasItensFormulario(erroProducao, i);
		}
		if (!erroProducao.isEmpty())
			lista.addErro("A produção '"+producao.getNome().toUpperCase()+"' do docente "+producao.getDocente().getPessoa().getNome().toUpperCase()+" apresenta inconsistência(s).");
	}
	
	private void validaRegrasItensFormulario(ListaMensagens lista, PropostaItemValorProducao i) throws ParseException {
		if(i.getItemFormulario().getTipoDado().isCombo() || i.getItemFormulario().getTipoDado().isAutocomplete()){
			boolean valorEmpty = isEmpty(i.getValor()) && !isEmpty(i.getIdValorClasse());
			boolean idValorClasseEmpty = !isEmpty(i.getValor()) && isEmpty(i.getIdValorClasse());
			if(valorEmpty || idValorClasseEmpty){
				if(i.getItemFormulario().isObrigatorio())
					lista.addErro(i.getItemFormulario().getLabel()+": Campo com informação inconsistente. Por favor, inserir novamente a informação.");
			}
		} else if(i.getItemFormulario().getTipoDado().isData()) {
			if( ! isEmpty(i.getValor())) {
				long out = new SimpleDateFormat("dd/MM/yyyy").parse(i.getValor()).getTime();
				Date valor = new Date(out);
				String dataInvertida = String.valueOf(valor);
				String[] s = dataInvertida.split("-");
				String data = s[2]+"/"+s[1]+"/"+s[0];
				//Só aceita gravar o texto da data no formato que o sistema utiliza.
				ValidatorUtil.validateFormatoData(data, i.getItemFormulario().getLabel(), lista);
			}								
		} else if(i.getItemFormulario().getTipoDado().isString() 
				|| ( i.getItemFormulario().getTipoDado().isAutocomplete() && i.getItemFormulario().getListaValor() != null)) {
			if( ! isEmpty(i.getValor())) {
				ValidatorUtil.validateMaxCaracteres(i.getValor(), (int)i.getItemFormulario().getQtCaracter(), i.getItemFormulario().getLabel(), lista);			
			}
		} else if(i.getItemFormulario().getTipoDado().isInteiro() &&  !isEmpty(i.getValor()) ) {
			ValidatorUtil.validateNumeroInteiro(i.getValor(), i.getItemFormulario().getLabel(), lista);				
		} else if(i.getItemFormulario().getTipoDado().isBoolean() && !isEmpty(i.getValor())) {				
			if( ! ValidatorUtil.validateBoolean(i.getValor()) ) {
				lista.addErro(i.getItemFormulario().getLabel()+": Formato Inválido ");
			}
		}
		
		//Valida o número ISBN
		if(i.getItemFormulario().getCampoLattes()!=null && i.getItemFormulario().getCampoLattes().equals("ISBN")){
			if (ValidatorUtil.isNotEmpty(i.getValor())){
				ISBNValidator isbnVal = new ISBNValidator();
				String isbn = i.getValor().replaceAll("-", "");
				
				if(!isbnVal.isValid(isbn))
					lista.addErro(i.getItemFormulario().getLabel()+": Formato Inválido.");
			}
		}
		
		//Valida obrigatoriedades
		if(i.getItemFormulario().isObrigatorio()){
			if(i.getItemFormulario().getTipoDado().isCombo() 
					|| (i.getItemFormulario().getTipoDado().isAutocomplete() && i.getItemFormulario().getListaValor() != null)) {					
				ValidatorUtil.validateRequired(i.getIdValorClasse(), i.getItemFormulario().getLabel(), lista);					
			} else	if(i.getItemFormulario().getTipoDado().isData()){
				ValidatorUtil.validateRequired(i.getValor(), i.getItemFormulario().getLabel(), lista);					
			} else {
				if(ValidatorUtil.isEmpty(i.getItemFormulario().getIdItemCondicional())){
					ValidatorUtil.validateRequired(i.getValor(), i.getItemFormulario().getLabel(), lista);
				}else {
					if(i.getItemFormulario().getValorItemCondicional().equals(String.valueOf(getValorCondicional(i.getItemFormulario().getIdItemCondicional(), formulario)))){
						ValidatorUtil.validateRequired(i.getValor(), i.getItemFormulario().getLabel(), lista);
					}
				}
			}
		}		
	}
	private long getValorCondicional(Long idItem, FormularioProducao formulario) {
		long valor=0;
		for (ItemFormularioProducao item : formulario.getItens()) {
			if(item.getId() == idItem.longValue()) {
				valor = item.getIdValor();
				break;
			}
		}
		return valor;
	}
	
	@Override
	public String cadastrar() throws ArqException{
		try {
			if(producao.getId() > 0 && !validaProducao() && !erros.isEmpty())
				return redirect(PROPOSTA_PRODUCOES);
			
			processador.cadastrar(proposta);
			carregarDocentes();
			return redirect(PROPOSTA_PRODUCOES);
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}
	
	/**
	 * Responsável por visualizar uma produção intelectual associada à proposta
	 * 
	 * @throws DAOException 
	 */
	public void visualizar(PropostaProducao propostaProducao) throws DAOException{
		producao = propostaProducao;
		anoProducao = CalendarUtil.getAno(producao.getData());
		
		producao.setItens(getDao(PropostaProducaoDao.class).findValoresItens(producao.getId()));
		formulario = getGenericDao().findByPrimaryKey(CollectionUtil.toList(producao.getItens()).get(0).getItemFormulario().getFormulario());
		formulario.setItens(getDao(FormularioProducaoDao.class).findItens(formulario.getId()));
		
		autoresPropostaProducao=new ArrayList<PropostaProducaoAutor>();
		autoresPropostaProducao=(getGenericDao().findByField(PropostaProducaoAutor.class, "propostaProducao.id", producao.getId()));
		
		VeiculoPublicacaoAdapter veiculo = FacadeFabricaDao.getFabricaQualis().getVeiculoPublicacaoDao().
					findIdentificadorVeiculoByPropostaProducao(producao.getId(), getIdAutoCompleteISSN());
		
		int i = 0;
		for(ItemFormularioProducao item : formulario.getItens()){
			
			for (PropostaItemValorProducao valor : producao.getItens()) {
				
				if (valor.getItemFormulario().equals(item)) {
					if(item.getTipoDado().isAutocomplete() || item.getTipoDado().isCombo()){
						if(ValidatorUtil.isEmpty(valor.getValor()) || valor.getValor().equals("null"))
							valor.setValor("");
						
						if (valor.getListaValorItem().getId() == getIdAutoCompleteISSN() && ValidatorUtil.isNotEmpty(veiculo))
							item.setValor(veiculo.getIdentificadorTitulo());
						else
							item.setValor(String.valueOf(valor.getValor()));
						
						item.setIdValor(valor.getIdValorClasse());
						
						for(ListaValorItemFormulario valorItem : valor.getListaValorItem().getListaValoresItemFormulario()){
							if(valorItem.getId() == item.getIdValor()){
								item.setValor(valorItem.getValor());
								break;
							}
						}
					}
					else if(item.getTipoDado().isData()){
						String data = valor.getValor();
						if(data != null){
							item.setValorData(CalendarUtil.criarData(data));
							item.setValor(data);
						} else
							item.setValor("");
					}
					else
						item.setValor(valor.getValor());
					
					break;
				}
				
			}
			
		}
	}
	
	
	/**
	 * Método responsável por caregar os dados da listagem
	 */
	public void carregarDadosListagem(){
		if(!ValidatorUtil.isEmpty(docente)){
			proposta.setProducoes(getDao(PropostaProducaoDao.class).findProducoesByDocente(docente.getId(), getPaginacao()));
		}else{
			reset();
			proposta.setProducoes(new ArrayList<PropostaProducao>());
		}
		
		producoes = getGenericDao().findByField(PropostaProducao.class, "docente.propostaPrograma.id", proposta.getId());
	}
	
	/**
	 * Responsável por carregar os dados do docente selecionado
	 * 
	 * @param a
	 * @throws DAOException 
	 */
	public void selecionaDocente(AjaxBehaviorEvent e) throws DAOException{
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(PROPOSTA_PRODUCOES);

		inicializaFormulario();
		
		producoesLattes = new ArrayList<Producao>();
		autoresPropostaProducao = new ArrayList<PropostaProducaoAutor>();
		
		
		if(alterarProducao){
			PropostaDocente docente = producao.getDocente();
			reset();
			producao.setDocente(docente);
		}
		
		mapaSelecionados = new HashMap<PropostaProducao, Boolean>();
		carregarDadosListagem();
		
		docente = getDao(PropostaDocenteDao.class).carregaInformacoesDocente(docente.getId());

		alterarProducao = false;
	}
	
	/**
	 * Inicializa o formulário ao selecionar um tipo
	 * 
	 * @param e
	 */
	public void selecionaTipo(AjaxBehaviorEvent e){
		producao.setSubtipo(new SubtipoProducao());
		inicializaFormulario();
	}
	
	/**
	 * Recupera o formulário de acordo com o tipo e subtipo
	 * 
	 * @param e
	 * @throws DAOException 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public void selecionaSubtipo(AjaxBehaviorEvent e) throws ConfiguracaoAmbienteException, DAOException{
		if(!ValidatorUtil.isEmpty(producao.getTipo()) && !ValidatorUtil.isEmpty(producao.getSubtipo())){
			formulario = getDao(FormularioProducaoDao.class).findByTipoSubTipoAreaEAno(producao.getTipo().getId(), producao.getSubtipo().getId(), 0L, anoProducao);
			formulario.setItens(getDao(FormularioProducaoDao.class).findItens(formulario.getId()));
			for(ItemFormularioProducao item : formulario.getItens()){
				item.setValor(new String());
			}
				
		}
		else
			inicializaFormulario();
	}
	public void selecionaAnoNome(AjaxBehaviorEvent e) throws ConfiguracaoAmbienteException, DAOException{
		if(ValidatorUtil.isEmpty(anoProducao) || anoProducao==0 || ValidatorUtil.isEmpty(producao.getNome()) || "".equals(producao.getNome())){
			producao.setTipo(new TipoProducao());
			producao.setSubtipo(new SubtipoProducao());
			inicializaFormulario();
		}
	}
	
	public void selecionaDestaque(ValueChangeEvent v){
		Boolean destaque = (Boolean) v.getNewValue();
		
		if (ValidatorUtil.isNotEmpty(destaque))
			producao.setDestaque(destaque);
	}
	
	/**
	 * Inicializa o formulário e seus dados
	 */
	public void inicializaFormulario(){
		formulario = new FormularioProducao();
		formulario.setItens(new ArrayList<ItemFormularioProducao>());
	}
	
	/**
	 * Inicializa a solicitação de um veículo
	 * @return
	 */
	public String iniciarSolicitacaoVeiculo(){
		solVeiculo = new SolicitacaoCadastroVeiculo();
		return SOLICITAR_VEICULO;
	}
	
	/**
	 * Verifica se existe algum formulário carregado
	 * 
	 * @return
	 */
	public boolean isExisteFormulario(){
		return !ValidatorUtil.isEmpty(formulario);
	}
	
	/**
	 * Verifica se existe algum docente selecionado
	 * 
	 * @return
	 */
	public boolean isExisteDocente(){
		return !ValidatorUtil.isEmpty(docente);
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
	 * Responsável por recuperar todos os subtipos de produção intelectual de acordo com o tipo
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getSubtiposProducao() throws Exception{
		return toSelectItens(getDao(SubtipoProducaoDao.class).findByTipoProducaoFormulario(producao.getTipo().getId()), "id", "nome");
	}
	
	/**
	 * Responsável por retornar um combo com os últimos 5 anos
	 * 
	 * @return
	 */
	public List<SelectItem> getUltimosCincoAnos(){
		List<SelectItem> ultimosAnos = new ArrayList<SelectItem>();
		
		anoProducaoLattes = CalendarUtil.getAnoAtual();
		
		int limiteAno = anoProducaoLattes;
		
		if(proposta.getModalidade().isAcademica())
			limiteAno = PropostaProducao.ANO_LIMITE_ACADEMICO;
		else if(proposta.getModalidade().isProfissional())
			limiteAno = PropostaProducao.ANO_LIMITE_PROFISSIONAL;
		
		for(int i = 0; i <= limiteAno; i++){
			Integer ano = anoProducaoLattes-i;
			ultimosAnos.add(new SelectItem(ano, ano.toString()));
		}
		
		return ultimosAnos;
	}
	
	/**
	 * Responsável por recuperar as produções intelectuais do Lattes de acordo com o 
	 * ano selecionado
	 * 
	 * @param e
	 * @throws Exception 
	 */
	public void selecionaAno() throws Exception{
		if(isExisteDocente()){
			anoProducaoLattes = getParameterInt("form:formModal:anoLattesHidden");
			
			producoesLattes = leitorCurriculo.getProducoes(docente.getPessoa().getIdentificador(), anoProducaoLattes);
			
			if(ValidatorUtil.isEmpty(producoesLattes))
				addMensagemErro("Não há produções no lattes para o ano de " + anoProducaoLattes + ".");
			
			producoesLattesSelecionadas = new HashMap<Long, Producao>();
			for(Producao p : producoesLattes)
				producoesLattesSelecionadas.put(p.getIdProducaoLattes(), p);
		}
	}
	
	/**
	 * Carrega todas as solicitação de cadastro de veículos da proposta
	 */
	public void carregarSolicitacoesVeiculos(){
		
		solicitacoesVeiculos = getDao(PropostaProducaoDao.class).findSolicitacoesCadastroVeiculoByProposta(proposta.getId());
		
	}
	
	@Override
	public String getTitulo(){
		return "Produção Bibliográfica, Técnica e Artística";
	}
	
	public String getDescricaoBotaoAdd() {
		if(alterarProducao)
			return "Atualizar Produção";
		else
			return "Inserir Produção";
	}

	public boolean isRegraMaxProducaoAtiva() throws DAOException{
		if(ValidatorUtil.isEmpty(ParametroAvaliacaoHelper.getInstance().
				getObjetoParametro(ParametrosGeraisAvaliacao.NR_MAX_PRODUCOES_ASSOCIADAS_DOCENTE_APCN)))
				return true;
		return false;
	}
	
	public List<PropostaProducao> getProducoesSelecionadas() {
		List<PropostaProducao> listaProducoes = new ArrayList<PropostaProducao>();
		for (Entry<PropostaProducao, Boolean> par : mapaSelecionados.entrySet()) {
			if (par.getValue())
				listaProducoes.add(par.getKey());
		}
		return listaProducoes;
	}
	
	public boolean isMostrarItemCondicional(ItemFormularioProducao item) {
		
		if(ValidatorUtil.isEmpty(item.getIdItemCondicional()) || ValidatorUtil.isEmpty(item.getValorItemCondicional()))
			return true;
		
		if(ValidatorUtil.isNotEmpty(item.getIdItemCondicional())) {
			for(ItemFormularioProducao i : formulario.getItens()) {
				if(item.getIdItemCondicional() == i.getId()) {
					try {
						Long valor = Long.parseLong(item.getValorItemCondicional());
						if(valor == i.getIdValor()) {
							return true;
						}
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
	
	public boolean isOrigemItemCondicional(ItemFormularioProducao item) {
		for(ItemFormularioProducao i : formulario.getItens()) {
			if(!ValidatorUtil.isEmpty(i.getIdItemCondicional()) || !ValidatorUtil.isEmpty(i.getValorItemCondicional())) {
				if(i.getIdItemCondicional().longValue()== item.getId()) {
					return true;
				}
			}
		}
		return false;
	}
	
	public PropostaProducao getProducao() {
		return producao;
	}

	public void setProducao(PropostaProducao producao) {
		this.producao = producao;
	}

	public boolean isAlterarProducao() {
		return alterarProducao;
	}

	public void setAlterarProducao(boolean alterarProducao) {
		this.alterarProducao = alterarProducao;
	}

	public FormularioProducao getFormulario() {
		return formulario;
	}

	public void setFormulario(FormularioProducao formulario) {
		this.formulario = formulario;
	}

	public List<Producao> getProducoesLattes() {
		return producoesLattes;
	}

	public void setProducoesLattes(List<Producao> producoesLattes) {
		this.producoesLattes = producoesLattes;
	}

	public List<PropostaProducao> getProducoes() {
		return producoes;
	}

	public void setProducoes(List<PropostaProducao> producoes) {
		this.producoes = producoes;
	}

	public Integer getAnoProducaoLattes() {
		return anoProducaoLattes;
	}

	public void setAnoProducaoLattes(Integer anoProducaoLattes) {
		this.anoProducaoLattes = anoProducaoLattes;
	}

	public PropostaDocente getDocente() {
		return docente;
	}

	public void setDocente(PropostaDocente docente) {
		this.docente = docente;
	}
	
	public long getIdAutoCompleteISSN() throws DAOException {
		return ParametroHelper.getInstance().getParametroLong(ParametrosGerais.ID_LISTA_ISSN);
	}

	public SolicitacaoCadastroVeiculo getSolVeiculo() {
		return solVeiculo;
	}

	public void setSolVeiculo(SolicitacaoCadastroVeiculo solVeiculo) {
		this.solVeiculo = solVeiculo;
	}

	public List<SolicitacaoCadastroVeiculo> getSolicitacoesVeiculos() {
		return solicitacoesVeiculos;
	}

	public void setSolicitacoesVeiculos(
			List<SolicitacaoCadastroVeiculo> solicitacoesVeiculos) {
		this.solicitacoesVeiculos = solicitacoesVeiculos;
	}

	public Map<Long, Producao> getProducoesLattesSelecionadas() {
		return producoesLattesSelecionadas;
	}
	public void setProducoesLattesSelecionadas(
			Map<Long, Producao> producoesLattesSelecionadas) {
		this.producoesLattesSelecionadas = producoesLattesSelecionadas;
	}

	public boolean isSelecionadaAllproducoes() {
		return selecionadaAllproducoes;
	}

	public void setSelecionadaAllproducoes(boolean selecionadaAllproducoes) {
		this.selecionadaAllproducoes = selecionadaAllproducoes;
	}

	public boolean isIlustrarAutores() {
		return ilustrarAutores;
	}

	public void setIlustrarAutores(boolean ilustrarAutores) {
		this.ilustrarAutores = ilustrarAutores;
	}

	public List<PropostaProducaoAutor> getAutoresPropostaProducao() {
		return autoresPropostaProducao;
	}

	public void setAutoresPropostaProducao(
			List<PropostaProducaoAutor> autoresPropostaProducao) {
		this.autoresPropostaProducao = autoresPropostaProducao;
	}

	public PropostaProducaoAutor getAutorCadastrar() {
		return autorCadastrar;
	}

	public void setAutorCadastrar(PropostaProducaoAutor autorCadastrar) {
		this.autorCadastrar = autorCadastrar;
	}

	public Map<PropostaProducao, Boolean> getMapaSelecionados() {
		return mapaSelecionados;
	}

	public void setMapaSelecionados(Map<PropostaProducao, Boolean> mapaSelecionados) {
		this.mapaSelecionados = mapaSelecionados;
	}

	public boolean isSelecionadaTodasProducoes() {
		return selecionadaTodasProducoes;
	}

	public void setSelecionadaTodasProducoes(boolean selecionadaTodasProducoes) {
		this.selecionadaTodasProducoes = selecionadaTodasProducoes;
	}

	public Integer getAnoProducao() {
		return anoProducao;
	}

	public void setAnoProducao(Integer anoProducao) {
		this.anoProducao = anoProducao;
	}

	public boolean isExibeTipoSubTipo() {
		if(anoProducao !=null && anoProducao!=0) {
			if(!"".equals(producao.getNome())){
				return true;
			}	
		}
		return false;
	}
	
}
