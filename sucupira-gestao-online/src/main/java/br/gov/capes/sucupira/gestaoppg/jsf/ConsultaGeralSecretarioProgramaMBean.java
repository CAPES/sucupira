package br.gov.capes.sucupira.gestaoppg.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.ListDataModel;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.ControladorLimiteConsulta;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaAdapter;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.service.ServicoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.jsf.AutocompleteMBean;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProReitorDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dao.SecretarioProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsinoTelefone;
import br.gov.capes.sucupira.gestaoppg.dominio.SecretarioPrograma;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorSecretarioPrograma;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named("consultaGeralSecretarioProgramaMBean")
@SessionScoped
public class ConsultaGeralSecretarioProgramaMBean extends SucupiraMBean<SecretarioPrograma> {
	
	/** Páginas referentes ao gestor DAV */
	public final static String LISTAGEM_GERAL_COORDENADORES_PROGRAMAS = "/gestaoppg/secretarioPrograma/listaGeralSecretariosDeProgramas";
	
	/** Indica o processador de coordenador de programa */
	@EJB
	private ProcessadorSecretarioPrograma processador; 
	
	/** Indica as consultas em relação ao coordenador de programa */
	@Inject
	private SecretarioProgramaDao secretarioProgramaDao;
	
	@Inject
	private ServicoPessoa servicoPessoa;
	
	/** Indica os secretarios encontrados na consulta. */
	private List<SecretarioPrograma> secretarios;
	
	/** Marcadores para os filtros da consulta. */
	private boolean checkInstituicao, checkPrograma, checkModalidade = false;

	private boolean checkPeriodo, checkNumeroSecretario, checkNomeSecretario;
	
	private boolean programaEmRede;
	
	private List<ProgramaInstituicaoEnsino> programasIes;
	
	/** Variáveis usadas como filtros para listagem dos secretarios */
	private InstituicaoEnsino iesConsulta;
	private List<SelectItem> programas;
	private List<SelectItem> comboIes;
	private ProgramaAdapter programaConsulta;
	private String nomeSecretario;
	private String numeroDocumento;
	public String getNumeroDocumento() {
		return numeroDocumento;
	}

	public void setNumeroDocumento(String numeroDocumento) {
		this.numeroDocumento = numeroDocumento;
	}

	private Date dataInicial, dataFinal;
	
	/**
	 * Atributo que é populado caso a consulta seja realizada apenas pelo filtro de programa, 
	 * e o mesmo seja em rede'
	 */
	private ProgramaInstituicaoEnsino piesPrincipalConsulta;
	
	/** Variáveis passadas para a consulta no DAO */
	private Long idIesConsulta;
	private Long idProgramaConsulta;
	private String nomeConsulta;
	private Date dataInicialConsulta;
	private Date dataFinalConsulta;
	
	private Long modalidade;
	
	/** Variáveis usadas no cadastro de um coordenador */
	private InstituicaoEnsino instituicaoEnsino;
	
	/** Representa o programa de pós-graduação */
	private Programa programa;
	
	private List<SelectItem> programasCadastro;
	private SecretarioPrograma coordenadorAtual;
	private SecretarioPrograma coordenadorAtualTerminandoHoje;
	private boolean usuarioProReitor;	
	private Long idModalidade;
	private ProgramaInstituicaoEnsinoTelefone faxProgramaIes;
	private LinkedHashMap<Long, List<SecretarioPrograma>> mapSecretarios;
	
	/** Map que agrupa os secretarios pelo programa */
	private HashMap<Long, List<SecretarioPrograma>> mapSecretariosByPrograma;
	
	/** Mapa indica se o programa deve ser exibido na tela, ou se ja tem 
	 * alguma coordenação exibida para este programa */
	private HashMap<Long, Boolean> mapMostrarPrograma;
	
	/** Variável criada para poder validar a data fim com formato inválido */
	private String dataFim;
	
	private List<HashMap<String, Object>> dadosInstituicoesVisualizar;
	
	private IdentificadorRegistrado identificadorRegistradoSecretario;
	
	private CorreioEletronico correioEletronicoSecretario;
	
	private String emailCarregado;
	
	private boolean disableDados;
	
	/** Representa o tipo de reletário a ser exibido (XLS HTML) */
	private boolean exibirTipoRelatorio;
	private String tipoExibicaoRelatorio;
	
	
	
	/**
	 * Inicializa os objetos
	 */
	private void resetDadosConsulta() {
		
		checkInstituicao = false;
		checkPrograma = false;
		checkNomeSecretario = false;
		checkPeriodo = false;
		instituicaoEnsino = new InstituicaoEnsino();
		programaConsulta = getUsuarioLogado().getPrograma();
		nomeSecretario = null;
		dataInicial = null;
		dataFinal = null;
		comboIes =  new ArrayList<SelectItem>();
		programas = new ArrayList<SelectItem>();
		dadosInstituicoesVisualizar = new ArrayList<HashMap<String, Object>>();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM_GERAL_COORDENADORES_PROGRAMAS);
	}
	

		
	/**
	 * Método utilizado por retorna a listagem de Programa associados a IES selecionada
	 * 
	 * @return
	 * @throws Exception
	 */
	public void atualizarProgramasCadastro(AjaxBehaviorEvent a) throws Exception {
		if(instituicaoEnsino != null && instituicaoEnsino.getId() > 0)
			programasCadastro = toSelectItens(getDao(ProgramaDao.class).findByIES(instituicaoEnsino.getId()), "id", "descricao");
		else
			programasCadastro = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
	}
	
	/**
	 * Método utilizado por retorna a listagem de Programa associados a IES selecionada
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws Exception
	 */
	public void atualizarProgramasListagem(AjaxBehaviorEvent a) throws ConfiguracaoAmbienteException, Exception{
		checkInstituicao = true;
		if(iesConsulta != null && iesConsulta.getId() > 0)
			programas = toSelectItens(getDao(ProgramaDao.class).findByIES(iesConsulta.getId()), "id", "descricao");
		else
			programas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
	}
	
	/**
	 * Limpa o programa da consulta
	 * 
	 * @param a
	 */
	public void limparProgramaConsulta(AjaxBehaviorEvent a){
		programaConsulta = new Programa();
	}
	
	
	/**
	 * Responsável pelo autocomplete de Programa de pós-graduação
	 * 
	 * @param codigoNome
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> autocompleteProgramas(String codigoNome) throws Exception {		
		return getMBean(AutocompleteMBean.class).programas(codigoNome);
	}
	
	/**
	 * Método responsável pelo autocomplete do Programa em relação as Instituição
	 * de Ensino
	 * 
	 * @param codigoNome
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> autocompleteProgramasIes(String codigoNome) throws Exception {			
		return getMBean(AutocompleteMBean.class).programas(codigoNome, instituicaoEnsino.getId());				
	}
	
	public List<SelectItem> getInstituicoesProg() throws Exception {
		List<SelectItem> itens = new ArrayList<SelectItem>();
		itens.add(new SelectItem(0,"-- SELECIONE --"));		
		
		if( ValidatorUtil.isEmpty(obj.getPrograma()) || obj.getPrograma().getId() == 0 ) {
			return itens;
		}
		
		List<ProgramaInstituicaoEnsino> progsIes = getDao(ProgramaInstituicaoEnsinoDao.class).findInstituicoesPrograma(obj.getPrograma().getId());
		for(ProgramaInstituicaoEnsino pIes : progsIes) {
			if( ! pIes.getPrincipal()) {
				SelectItem item = new SelectItem(pIes.getId(), pIes.getInstituicaoEnsino().getCodigoNome() + " ( REDE )");
				itens.add(item);
			} else {
				SelectItem item = new SelectItem(pIes.getId(), pIes.getInstituicaoEnsino().getCodigoNome());
				itens.add(item);
			}
		}
			
		return itens;
		 
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	private boolean validate() throws DAOException {	
		ListaMensagens lista = new ListaMensagens();
		ValidatorUtil.validateRequired(obj.getProgramaIes().getInstituicaoEnsino(), "Instituição de Ensino", lista);
		
		ValidatorUtil.validateRequired(obj.getPrograma(), "Programa", lista);
		
		Pessoa secretario = obj.getRelacionamento().getSubPapel().getPessoaFisica();
		if(ValidatorUtil.isEmpty(secretario))
			secretario = obj.getRelacionamento().getSubPapel().getPessoa();
		
		ValidatorUtil.validateRequired(secretario.getNmPessoa(), "Nome do Secretário", lista);
		
		ValidatorUtil.validateRequired(this.getNumeroDocumento(), "Número de Documento", lista);
		
		if(ValidatorUtil.validateRequired(obj.getInicioVigencia(), "Início da Vigência", lista)) {
			ValidatorUtil.validateCampoDate(obj.getInicioVigencia(), "Início da Vigência", lista);
		}
		if(obj.getFimVigencia() != null) {
			if(ValidatorUtil.validateCampoDate(obj.getFimVigencia(), "Fim da Vigência", lista))
				ValidatorUtil.validaOrdemTemporalDatas(CalendarUtil.descartarHoras(obj.getInicioVigencia()), CalendarUtil.descartarHoras(obj.getFimVigencia()), true, "Período de Vigência", lista);
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	
	
	private List<SelectItem> montaIes(List<ProgramaInstituicaoEnsino> programasIes) {
		List<SelectItem> itens  = new ArrayList<SelectItem>();
		
		
		for(ProgramaInstituicaoEnsino pies : programasIes) {
			SelectItem item = new SelectItem();
			if(isIesPrincipal()) {
				item.setLabel(pies.getInstituicaoEnsino().getNmPessoa() + " ("+pies.getInstituicaoEnsino().getSgInstituicaoEnsino() + ")");
				item.setValue(pies.getInstituicaoEnsino().getId());
				itens.add(item);
			}else if(getUsuarioLogado().getCoordenador().getProgramaIes().getId()==pies.getId()){
				item.setLabel(pies.getInstituicaoEnsino().getNmPessoa() + " ("+pies.getInstituicaoEnsino().getSgInstituicaoEnsino() + ")");
				item.setValue(pies.getInstituicaoEnsino().getId());
				itens.add(item);
			}
		}
		return itens;
	}
	public boolean isIesPrincipal(){
        return getUsuarioLogado().getCoordenador().getProgramaIes().getPrincipal();
    }
	private List<SelectItem> montaProgramas(List<ProgramaInstituicaoEnsino> programasIes) {
		List<SelectItem> itens  = new ArrayList<SelectItem>();
		List<Long> ids = new ArrayList<Long>();
		for(ProgramaInstituicaoEnsino pies : programasIes) {
			SelectItem item = new SelectItem();
			item.setLabel(pies.getPrograma().getDescricao());
			item.setValue(pies.getPrograma().getId());
			if(!ids.contains(pies.getPrograma().getId()))
				itens.add(item);
			
			ids.add(pies.getPrograma().getId());
		}
		return itens;
	}
	
	/**
	 * Método utilizado por retorna a listagem de Programa associados a IES selecionada
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws Exception
	 */
	public void atualizarProgramas(AjaxBehaviorEvent a) throws ConfiguracaoAmbienteException, Exception{
		checkInstituicao = true;
		if(instituicaoEnsino != null && instituicaoEnsino.getId() != 0)
			programas = toSelectItens(getDao(ProgramaDao.class).findByIES(instituicaoEnsino.getId(), null, false), "id", "descricao");
		else
			programas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
	}
	/**
	 * Valida os filtros da consulta
	 * 
	 * @return
	 */
	private boolean validateConsulta(){
		ListaMensagens lista = new ListaMensagens();
		
		if(checkInstituicao)
			ValidatorUtil.validateRequiredFiltroBusca(instituicaoEnsino, "Instituição de Ensino", lista);
		
		if(checkPrograma)
			ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", lista);
		
		if(checkNomeSecretario)
			if(nomeSecretario.isEmpty())
			ValidatorUtil.validateRequiredFiltroBusca(nomeSecretario, "Nome", lista);
		
		if(checkNumeroSecretario)
			if(numeroDocumento.isEmpty())
			ValidatorUtil.validateRequiredFiltroBusca(numeroDocumento, "Número do Documento", lista);
		
		if(checkPeriodo) {
			ValidatorUtil.validateRequired(dataInicial, "Início da Vigência", lista);
			if(dataFinal != null) {
					ValidatorUtil.validaOrdemTemporalDatas(CalendarUtil.descartarHoras(dataInicial), CalendarUtil.descartarHoras(dataFinal), true, "Período de Vigência", lista);
			}
		}
		
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por realizar a consulta dos secretarios de programa
	 * 
	 * @return
	 * @throws IOException 
	 */
	public String consultar() throws IOException{
		//checkTransacao("gestaoppg.coordPrograma.gerenciar", "portais.proReitor.coordPrograma.gerenciar", "gestaoppg_coordPrograma_listarVisualizar");
		
		if(!validateConsulta())
			return null;
	
		if(checkInstituicao) {
			idIesConsulta = instituicaoEnsino.getId();
		}
		if(checkPrograma)
			idProgramaConsulta = programa.getId();
		
		nomeConsulta = null;
		dataInicialConsulta = null;
		dataFinalConsulta = null;
		
		if(checkNomeSecretario)
			nomeConsulta = nomeSecretario;
		
		if(checkNumeroSecretario)
			nomeConsulta = numeroDocumento;
		
		if(checkPeriodo){
			dataInicialConsulta = dataInicial;
			dataFinalConsulta = dataFinal;
		}
			
		
		
		if(getPaginacao() == null) {
			setPaginacao(new PaginacaoListagem(1));
		} else {
			getPaginacao().setPaginaAtual(1);
		}
		
		carregarDadosListagem();
		
		if(getTipoExibicaoRelatorio().equals("xls"))
			return gerarXLS();
		
		if(ValidatorUtil.isEmpty(secretarios)) {
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		}

		return LISTAGEM_GERAL_COORDENADORES_PROGRAMAS;
	}
	
	/**
	 * Método responsável pelos dados da listagem
	 */
	public void carregarDadosListagem(){
				
		resetDadosConsulta();
		
		secretarios = secretarioProgramaDao.findGeral(idIesConsulta, idProgramaConsulta, nomeConsulta, dataInicialConsulta, dataFinalConsulta, getPaginacao());
		model = new ListDataModel<SecretarioPrograma>(secretarios);
		
		piesPrincipalConsulta = null;
		
		if(ValidatorUtil.isEmpty(idIesConsulta)&&!ValidatorUtil.isEmpty(idProgramaConsulta)){
			if(getDao(ProgramaDao.class).isProgramaEmAssociacao(idProgramaConsulta))
				piesPrincipalConsulta = getDao(ProgramaInstituicaoEnsinoDao.class).findPrincipalProjetadoByPrograma(idProgramaConsulta);
		}
		
		if(!secretarios.isEmpty()){
			mapSecretarios = new LinkedHashMap<Long, List<SecretarioPrograma>>();
			mapSecretariosByPrograma = new HashMap<Long, List<SecretarioPrograma>>();
			mapMostrarPrograma = new HashMap<Long, Boolean>();
			
			for(SecretarioPrograma c : secretarios){
				if(!mapSecretarios.containsKey(c.getPessoaIes().getId()))
					mapSecretarios.put(c.getPessoaIes().getId(), new ArrayList<SecretarioPrograma>());
				
				mapSecretarios.get(c.getPessoaIes().getId()).add(c);
			}
			
			for (SecretarioPrograma c : secretarios){
				if(!mapSecretariosByPrograma.containsKey(c.getPrograma().getId())){
					mapSecretariosByPrograma.put(c.getPrograma().getId(), new ArrayList<SecretarioPrograma>());
					/*c.getPrograma().setCoordenacoes(new ArrayList<SecretarioPrograma>());
					for (SecretarioPrograma cp : secretarios){
						if (c.getPrograma().getId() == cp.getPrograma().getId()){
							c.getPrograma().getCoordenacoes().add(cp);
						}
					}*/
					mapMostrarPrograma.put(c.getId(), true);
				} else {
					mapMostrarPrograma.put(c.getId(), false);
				}
				mapSecretariosByPrograma.get(c.getPrograma().getId()).add(c);
			}
			
			
			
		}
		
	}
	
	/**
	 * Responsável por visualizar os dados de um coordenador de programa
	 * 
	 * @return
	 */
	public void visualizar() throws Exception{
		//checkTransacao("gestaoppg.coordPrograma.gerenciar", "portais.proReitor.coordPrograma.gerenciar", "gestaoppg_coordPrograma_listarVisualizar");
		dadosInstituicoesVisualizar = new ArrayList<HashMap<String, Object>>();
		long idSecretarioPrograma = getParameterLong("idSecretarioPrograma");
		obj = getDao(SecretarioProgramaDao.class).findByPrimaryKey(idSecretarioPrograma);
		if(obj != null){
			obj.getRelacionamento().getSubPapel().setPessoa(getGenericDao().findByPrimaryKey(PessoaFisica.class, obj.getRelacionamento().getSubPapel().getPessoa().getId()));
			
			CorreioEletronico email = getDao(CorreioEletronicoDao.class)
					.findProjetadoByPessoaFinalidade(obj.getRelacionamento().getSubPapel().getPessoa().getId(), TipoFinalidadeEndereco.CONTATO);
			obj.getRelacionamento().getSubPapel().getPessoa().setCorreioEletronico(email);		
			
			dadosInstituicoesVisualizar = getDao(ProgramaInstituicaoEnsinoDao.class).findProgramasInstituicaoEnsinoByPrograma(obj.getPrograma().getId());
			if(programaEmRede) {
				List<HashMap<String, Object>> dados =  new ArrayList<HashMap<String, Object>>();
				for (HashMap<String, Object> hashMap : dadosInstituicoesVisualizar) {
					if((Long)hashMap.get("idIes")==obj.getRelacionamento().getSuperPapel().getPessoa().getId()) {
						dados.add(hashMap);
						break;						
					}
				}
				dadosInstituicoesVisualizar = dados;
			}
		}else{
			addMensagemErro("O coordenador selecionado não existe.");
		}
	}
	
	
	public void atualizarValoresPessoaCPF(AjaxBehaviorEvent e ) throws DAOException {
		
		if(identificadorRegistradoSecretario.getNumeroIdentificadorRegistrado() != null && !identificadorRegistradoSecretario.getNumeroIdentificadorRegistrado().equals("")){
			atualizarCPFSecretario(e);
		}else {
			obj.getRelacionamento().setSubPapel(new PapelPessoa());
		}
	}
	
	
	
	public void atualizarCPFSecretario(AjaxBehaviorEvent e) throws DAOException {
		
		PessoaFisica secretario = getDao(PessoaDao.class).findPessoaByIdentificadorRegistrado(
				identificadorRegistradoSecretario.getNumeroIdentificadorRegistrado(), 
				identificadorRegistradoSecretario.getTipoIdentificadorRegistrado().getId());
		
		if(isEmpty(secretario)){
			secretario = new br.gov.capes.corporativo.dominio.PessoaFisica();
	
			Pais pais = getGenericDao().findByPrimaryKey(Pais.class, Pais.PAIS_BRASIL);	
			secretario.setPais(pais);
			
		}else{
			
			if(secretario.getEnderecosFisicos() != null){
				secretario.getEnderecosFisicos().iterator();
			}
			if(secretario.getTelefones() != null){
				secretario.getTelefones().iterator();
			}
			
		}
		if(ValidatorUtil.isEmpty(obj.getRelacionamento())) {
			RelacionamentoPessoa relacionamento = new RelacionamentoPessoa();
			relacionamento.inicializarDados();	
			obj.setRelacionamento(relacionamento);
		}
		
		//Se for CPF faz a busca na receita
		if(identificadorRegistradoSecretario.getTipoIdentificadorRegistrado().isCPF()){
			//Se for CPF blokeia a edicao dos dados
			disableDados = true;
			//Se os CPF nao for vazio busca na receita
			if(identificadorRegistradoSecretario.getNumeroIdentificadorRegistrado() != null && !identificadorRegistradoSecretario.getNumeroIdentificadorRegistrado().isEmpty()){
				try {
					disableDados = servicoPessoa.carregarPessoaFisica(identificadorRegistradoSecretario.getNumeroIdentificadorRegistrado(), secretario, getUsuarioLogado().getLogin());
					
				} catch (Exception e1) {
					addMensagemErroAjax("CPF informado é inválido e/ou não consta na base de dados da receita Federal", e.getComponent().getClientId());
	
					e1.printStackTrace();
				}
			}
			CoordenadorPrograma  coordenador = getDao(CoordenadorProgramaDao.class).findCoordenadorProgramaVigenteByPessoa(secretario.getId());
			
			RelacionamentoPessoa proReitor = getDao(ProReitorDao.class).findByPessoa(secretario.getId());
			
			if(!ValidatorUtil.isEmpty(coordenador))
				addMensagemErroAjax("Não é possível cadastrar coordenador de programa como Apoio ao Preenchimento.", e.getComponent().getClientId());
			
			if(!ValidatorUtil.isEmpty(proReitor))
				addMensagemErroAjax("Não é possível cadastrar pró-reitor como Apoio ao Preenchimento.", e.getComponent().getClientId());
		}else{
			//Caso seja Passaporte desblokeia os dados
			secretario.setPais(new Pais());
			disableDados = false;
		}
		correioEletronicoSecretario = getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(secretario.getId());
		
		if(ValidatorUtil.isEmpty(correioEletronicoSecretario ))
			correioEletronicoSecretario = new CorreioEletronico();	
		
		emailCarregado = correioEletronicoSecretario.getDsCorreioEletronico();
		
		
		obj.getRelacionamento().getSubPapel().setPessoa(getGenericDao().findByPrimaryKey(PessoaFisica.class, secretario.getId()));
		obj.getRelacionamento().getSubPapel().setPessoaFisica(secretario);
		obj.getRelacionamento().getSubPapel().getPessoaFisica().setCorreioEletronico(correioEletronicoSecretario);

	}
	
	/**
	 * Responsável por voltar para a página de listagem
	 * 
	 * @return
	 */
	public String voltarListagem(){
		obj = new SecretarioPrograma();
		coordenadorAtual = new SecretarioPrograma();
		return LISTAGEM_GERAL_COORDENADORES_PROGRAMAS;
	}
	
	/**
	 * Responsável por gerar o relatório em xls
	 * 
	 * @return
	 * @throws IOException
	 */
	private String gerarXLS() throws IOException {
		
		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[]{"Nome IES", "Nome Programa", "Código Programa", "Nome Apoio ao Preenchimento", "Email", "Início de vigência","Fim de vigência"});
		
		int i =0;
		for(List<SecretarioPrograma> resultConsulta: mapSecretariosByPrograma.values()) {
			for (SecretarioPrograma secretario : resultConsulta) {
				String dataInicioVigencia = secretario.getInicioVigencia() != null ? CalendarUtil.formatDate(secretario.getInicioVigencia()) : "";
				String dataFimVigencia = secretario.getFimVigencia() != null ? CalendarUtil.formatDate(secretario.getFimVigencia()) : "";
				linhas.add(new String[]{
						secretario.getRelacionamento().getSuperPapel().getPessoa().getNmPessoa(),
						secretario.getPrograma().getNome(),
						secretario.getPrograma().getCodigo(),
						secretario.getRelacionamento().getPessoaFisica().getNmPessoa(),
						secretario.getRelacionamento().getSubPapel().getPessoa().getCorreioEletronico().getDsCorreioEletronico(),
						dataInicioVigencia,
						dataFimVigencia
						
				});
				
			}
			
			i++;
		}
		
		
		if(getTipoExibicaoRelatorio().equals(tipoExibicaoRelatorio))
		   return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
		
		return null;
	}
	
	
	/**
	 * Autocomplete dos docentes de acordo com o nome/cpf e programa
	 * 
	 * @param cpfNome
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> autoCompleteDocetes(String cpfNome) throws Exception{
		if( ! ValidatorUtil.isEmpty(obj.getPrograma()))
			return toSelectItens(getDao(DocenteDao.class).findByPessoaProgramaAno(cpfNome, obj.getPrograma().getId(), 0, null, 0, 0, false), "relacionamentoPessoa.id", "pessoa.nomeCpf");
		else
			return new ArrayList<SelectItem>();
	}

	/**
	 * Verifica se o programa tem mais de uma IES associada
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public boolean isMaisDeUmaIes() throws ConfiguracaoAmbienteException, DAOException{
		return (secretarios.size() > 1);
	}
	
	
	public boolean isUsuarioSecretarioPrograma(){
		return getUsuarioLogado().isUsuarioInGrupo(Grupo.SECETARIO_PPG) && getModuloObjAtual().isPortalCoordenadorPpg();
	}	
	
	public boolean isMantemSecretarioAtivo(){
		return processador.mantemSecretarioAtivado();
	}	
	
	private void reset(){

		instituicaoEnsino = new InstituicaoEnsino();
		dataInicial = null;
		dataFinal = null;

		checkInstituicao= false;
		checkPeriodo= false;
		checkPrograma= false;
		exibirTipoRelatorio = true;
		tipoExibicaoRelatorio = "html";

		programas = new ArrayList<SelectItem>();
		
		setLimitacaoConsulta(new ControladorLimiteConsulta());
	}
	
	public String entrarListagem() {
				
		instituicaoEnsino = new InstituicaoEnsino();
		programa		= new Programa();
		nomeSecretario = new String();
		secretarios = null;
		this.exibirTipoRelatorio = true;
		this.checkNumeroSecretario = false;
		this.idIesConsulta = null;
		this.idProgramaConsulta = null;
		this.tipoExibicaoRelatorio = "html";
		
		return redirect(LISTAGEM_GERAL_COORDENADORES_PROGRAMAS);
	}
	
	/**
	 * Responsável por verificar se é permitido alterar o fim da 
	 * vigência do coordenador de programa
	 * 
	 * @return
	 */
	public boolean isPermiteAlterarDataFim(){
		return true;
	}	

	public List<SecretarioPrograma> getCoordenadores() {
		return secretarios;
	}

	public void setCoordenadores(List<SecretarioPrograma> secretarios) {
		this.secretarios = secretarios;
	}

	public boolean isCheckInstituicao() {
		return checkInstituicao;
	}

	public void setCheckInstituicao(boolean checkInstituicao) {
		this.checkInstituicao = checkInstituicao;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public boolean isUsuarioProReitor() {
		return usuarioProReitor;
	}

	public void setUsuarioProReitor(boolean usuarioProReitor) {
		this.usuarioProReitor = usuarioProReitor;
	}

	public List<SelectItem> getProgramas() {
		return programas;
	}

	public void setProgramas(List<SelectItem> programas) {
		this.programas = programas;
	}

	public ProgramaAdapter getProgramaConsulta() {
		return programaConsulta;
	}

	public void setProgramaConsulta(ProgramaAdapter programaConsulta) {
		this.programaConsulta = programaConsulta;
	}

	public String getNomeSecretario() {
		return nomeSecretario;
	}

	public void setNomeSecretario(String nomeSecretario) {
		this.nomeSecretario = nomeSecretario;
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

	public List<SelectItem> getProgramasCadastro() {
		return programasCadastro;
	}

	public void setProgramasCadastro(List<SelectItem> programasCadastro) {
		this.programasCadastro = programasCadastro;
	}

	public ProgramaInstituicaoEnsinoTelefone getFaxProgramaIes() {
		return faxProgramaIes;
	}

	public void setFaxProgramaIes(ProgramaInstituicaoEnsinoTelefone faxProgramaIes) {
		this.faxProgramaIes = faxProgramaIes;
	}

	public InstituicaoEnsino getIesConsulta() {
		return iesConsulta;
	}

	public void setIesConsulta(InstituicaoEnsino iesConsulta) {
		this.iesConsulta = iesConsulta;
	}

	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public SecretarioPrograma getCoordenadorAtual() {
		return coordenadorAtual;
	}

	public void setCoordenadorAtual(SecretarioPrograma coordenadorAtual) {
		this.coordenadorAtual = coordenadorAtual;
	}

	public LinkedHashMap<Long, List<SecretarioPrograma>> getMapSecretarios() {
		return mapSecretarios;
	}

	public void setMapSecretarios(
			LinkedHashMap<Long, List<SecretarioPrograma>> mapSecretarios) {
		this.mapSecretarios = mapSecretarios;
	}

	public SecretarioPrograma getCoordenadorAtualTerminandoHoje() {
		return coordenadorAtualTerminandoHoje;
	}

	public void setCoordenadorAtualTerminandoHoje(
			SecretarioPrograma coordenadorAtualTerminandoHoje) {
		this.coordenadorAtualTerminandoHoje = coordenadorAtualTerminandoHoje;
	}

	public String getDataFim() {
		return dataFim;
	}

	public void setDataFim(String dataFim) {
		this.dataFim = dataFim;
	}
	
	public HashMap<Long, List<SecretarioPrograma>> getMapSecretariosByPrograma() {
		return mapSecretariosByPrograma;
	}

	public void setMapSecretariosByPrograma(
			HashMap<Long, List<SecretarioPrograma>> mapSecretariosByPrograma) {
		this.mapSecretariosByPrograma = mapSecretariosByPrograma;
	}

	public HashMap<Long, Boolean> getMapMostrarPrograma() {
		return mapMostrarPrograma;
	}

	public void setMapMostrarPrograma(HashMap<Long, Boolean> mapMostrarPrograma) {
		this.mapMostrarPrograma = mapMostrarPrograma;
	}
	
	public boolean isCheckModalidade() {
		return checkModalidade;
	}

	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}

	public Long getModalidade() {
		return modalidade;
	}

	public void setModalidade(Long modalidade) {
		this.modalidade = modalidade;
	}

	public List<HashMap<String, Object>> getDadosInstituicoesVisualizar() {
		return dadosInstituicoesVisualizar;
	}

	public void setDadosInstituicoesVisualizar(
			List<HashMap<String, Object>> dadosInstituicoesVisualizar) {
		this.dadosInstituicoesVisualizar = dadosInstituicoesVisualizar;
	}

	public ProgramaInstituicaoEnsino getPiesPrincipalConsulta() {
		return piesPrincipalConsulta;
	}

	public void setPiesPrincipalConsulta(ProgramaInstituicaoEnsino piesPrincipalConsulta) {
		this.piesPrincipalConsulta = piesPrincipalConsulta;
	}

	public List<SecretarioPrograma> getSecretarios() {
		return secretarios;
	}

	public void setSecretarios(List<SecretarioPrograma> secretarios) {
		this.secretarios = secretarios;
	}

	public boolean isRenderizaAbreviatura() {
		return false;
	}
	
	public boolean isRenderizaEmail() {
		return true;
	}
	public boolean isAlterarPessoa() {
		return false;
	}
	
	public Long getCpfId(){
		return TipoIdentificadorRegistrado.CPF;
	}

	public IdentificadorRegistrado getIdentificadorRegistradoSecretario() {
		return identificadorRegistradoSecretario;
	}

	public void setIdentificadorRegistradoSecretario(IdentificadorRegistrado identificadorRegistradoSecretario) {
		this.identificadorRegistradoSecretario = identificadorRegistradoSecretario;
	}

	public CorreioEletronico getCorreioEletronicoSecretario() {
		return correioEletronicoSecretario;
	}

	public void setCorreioEletronicoSecretario(CorreioEletronico correioEletronicoSecretario) {
		this.correioEletronicoSecretario = correioEletronicoSecretario;
	}

	public boolean isDisableDados() {
		return disableDados;
	}

	public void setDisableDados(boolean disableDados) {
		this.disableDados = disableDados;
	}

	public boolean isProgramaEmRede() {
		return programaEmRede;
	}

	public void setProgramaEmRede(boolean programaEmRede) {
		this.programaEmRede = programaEmRede;
	}

	public List<SelectItem> getComboIes() {
		return comboIes;
	}

	public void setComboIes(List<SelectItem> comboIes) {
		this.comboIes = comboIes;
	}

	public List<ProgramaInstituicaoEnsino> getProgramasIes() {
		return programasIes;
	}

	public void setProgramasIes(List<ProgramaInstituicaoEnsino> programasIes) {
		this.programasIes = programasIes;
	}

	public boolean isCheckNumeroSecretario() {
		return checkNumeroSecretario;
	}

	public void setCheckNumeroSecretario(boolean checkNumeroSecretario) {
		this.checkNumeroSecretario = checkNumeroSecretario;
	}

	public boolean isExibirTipoRelatorio() {
		return exibirTipoRelatorio;
	}

	public void setExibirTipoRelatorio(boolean exibirTipoRelatorio) {
		this.exibirTipoRelatorio = exibirTipoRelatorio;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}
	public boolean isCheckNomeSecretario() {
		return checkNomeSecretario;
	}

	public void setCheckNomeSecretario(boolean checkNomeSecretario) {
		this.checkNomeSecretario = checkNomeSecretario;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	
	
}
