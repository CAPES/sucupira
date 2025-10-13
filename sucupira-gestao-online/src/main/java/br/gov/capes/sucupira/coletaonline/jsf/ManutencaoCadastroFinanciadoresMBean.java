package br.gov.capes.sucupira.coletaonline.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CNAEDao;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.EnderecoURLDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.PaisDao;
import br.gov.capes.corporativo.dao.PessoaFisicaDao;
import br.gov.capes.corporativo.dao.PessoaJuridicaDao;
import br.gov.capes.corporativo.dao.ProgramaCapesDao;
import br.gov.capes.corporativo.dominio.CNAEClasse;
import br.gov.capes.corporativo.dominio.CNAESubClasse;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.EnderecoURL;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.NaturezaJuridica;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.ProgramaCapes;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoNaturezaJuridica;
import br.gov.capes.corporativo.dominio.TipoStatusJuridico;
import br.gov.capes.corporativo.dominio.Uf;
import br.gov.capes.corporativo.service.ServicoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.FinanciadorDao;
import br.gov.capes.sucupira.coletaonline.dao.TipoAgenciaFomentoDao;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorCadastroFinanciadores;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaFomentoExternoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Financiador;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaFomentoExterno;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoAgenciaFomento;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Managed-bean que controla as operações com Financiadores
 * 
 * @author Thiago Adelino
 *
 */
@Named
@SessionScoped
public class ManutencaoCadastroFinanciadoresMBean extends SucupiraMBean<Financiador>{

	private static final long serialVersionUID = 7334044707079612119L;

	private static final String TRANSACAO_GERENCIAR = "coletaOnline.financiador.gerenciar";
	
	private static final String TRANSACAO_LISTAR_VISUALIZAR = "coletaOnline_financiador_listarVisualizar";
	
	/** String que representa a tela de cadastro de financiadores */
	private static final String CADASTRO = "/coleta_online/manutencaoFinanciadores/formFinanciadores";
	
	/** String que representa a tela de cadastro de financiadores */
	private static final String LISTAGEM = "/coleta_online/manutencaoFinanciadores/listaFinanciadores";
	
	/** String que representa a tela de cadastro de financiadores */
	private static final String VISUALIZAR_PESSOA_FISICA = "/coleta_online/manutencaoFinanciadores/viewFinanciadorPessoaFisica";
	
	private static final Integer PESSOA_FISICA = 1;
	private static final Integer PESSOA_JURIDICA = 2;
	
	/** Boolean que indica se o financiador que está sendo cadastrado é estrangeiro */
	private boolean financiadorEstrangeiro;
	
	/** Pessoa Jurídica */
	private PessoaJuridica pessoaJuridica;
	
	/** Representa pessoa física */
	private PessoaFisica pessoaFisica;
	
	/** Site que é informado no cadastro. */
	private EnderecoURL enderecoUrl;
	
	/** Email associado ao financiador */
	private CorreioEletronico correioEletronico;
	
	/** Representa o tipo de natureza jurídica da pessoa jurídica */
	private TipoNaturezaJuridica tipoNaturezaJuridica;
	
	/** Representa as informações de documento */
	private IdentificadorRegistrado identificadorRegistrado;
	
	/** Coleção de financiadores. */
	private Collection<Financiador> financiadoresConsultados;
	
	/** Financiador que é visualizado detalhadamente. */
	private Financiador financiadorVisualizado;
	private PessoaJuridica pessoaJuridicaVisualizado;
	private PessoaFisica pessoaFisicaVisualizada;
	private EnderecoURL enderecoUrlVisualizado;
	
	/** Representa o tipo de agência de fomento responsável pelo financiador */
	private TipoAgenciaFomento tipoAgenciaFinanciamento;
	
	/** Atributos utilizados nos filtros da consulta */
	private boolean filtroSomenteFinanciadoresNacionais;
	private boolean filtroSituacaoAtivo;
	private Boolean situacaoAtivo;
	private boolean filtroNaturezaJuridica;
	private boolean filtroTipoNaturezaJuridica;
	private NaturezaJuridica naturezaJuridicaFiltro;
	private boolean filtroClasseCNAE;
	private CNAEClasse classeCNAEFiltro;
	private boolean filtroSubClasseCNAE;
	private CNAESubClasse subClasseCNAEFiltro;
	private boolean filtroFinanciador;
	private String nomeFinanciador;
	private boolean filtroStatusJuridico;
	private Character statusJuridico;
	
	private String filtroSituacao;
	
	/** Responsável pelas infrmações de dados */
	private boolean alteracao;
	private boolean disableDados;
	private boolean disableCnaeSub;
	
	/** Representa uma lista de programas de fomento */
	private List<ProgramaFomentoExterno> programas;
	
	/** Representa uma lista de programas CAPES */
	private List<ProgramaCapes> programasCapes;
	
	/** Responsável pelas operações de persistências em relação ao cadastro de Financiador */
	@EJB
	private ProcessadorCadastroFinanciadores processadorCadastroFinanciadores;
	
	/** Responsável pelas consultas referentes ao tipo de agência de Fomento */
	@Inject
	private TipoAgenciaFomentoDao tipoAgenciaFomentoDao;
	
	/** Responsável pela gerência de pessoas  */
	@Inject
	private ServicoPessoa servicoPessoa;
	
	
	/** Responsável pelos tipos de Documentos requeridos */
	private TipoIdentificadorRegistrado tipoDocumento;
	
	/** Indica se a solicitação é para Financiador Pessoa Juridica ou Física */
	private boolean solicitacaoPessoaJuridica;
	
	private Integer tpPessoa;
	private boolean filtroTpFinanciador;
	private boolean pessoaFisicaSelecionada;
	private boolean pessoaJuridicaSelecionada;
	
	
	/**
	 * Método que realiza a inicialização dos dados para a consulta de Financiadores
	 */
	private void limparDadosConsulta(){
		filtroSomenteFinanciadoresNacionais = false;

		filtroNaturezaJuridica = false;
		naturezaJuridicaFiltro = new NaturezaJuridica();
		
		filtroSubClasseCNAE = false;
		subClasseCNAEFiltro = new CNAESubClasse();

		filtroTipoNaturezaJuridica = false;
		tipoNaturezaJuridica = new TipoNaturezaJuridica();
		
		filtroClasseCNAE = false;
		classeCNAEFiltro = new CNAEClasse();
		
		filtroFinanciador = false;
		nomeFinanciador = "";
		
		filtroSituacaoAtivo = false;
		situacaoAtivo = null;
		
		filtroStatusJuridico = false;
		statusJuridico = ' ';
		
		filtroTpFinanciador = false;
		tpPessoa = 0;
		
		financiadoresConsultados = new ArrayList<Financiador>();
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
	}
	
	/**
	 * Método que realiza a inicialização dos dados
	 */
	public void reset(){
		obj = new Financiador();

		limparDadosPreenchimento();
		
		TipoIdentificadorRegistrado tir = new TipoIdentificadorRegistrado();
		tir.setId(TipoIdentificadorRegistrado.CNPJ);

		identificadorRegistrado = new IdentificadorRegistrado();
		identificadorRegistrado.setTipoIdentificadorRegistrado(tir);
		
		Pais p = new Pais();
		p.setId(Pais.PAIS_BRASIL);
		pessoaJuridica.setPais(p);
		
		tipoDocumento = new TipoIdentificadorRegistrado();
		filtroTpFinanciador = false;
		tpPessoa = 0;
	}
	
	/**
	 * Método responsável pela limpeza dos dados para ser usado no preenchimento do cadastro
	 */
	private void limparDadosPreenchimento(){
		pessoaJuridica = new PessoaJuridica();
		pessoaJuridica.setCnaeClasse(new CNAEClasse());
		pessoaJuridica.setCnaeSubClasse(new CNAESubClasse());
		pessoaJuridica.setNaturezaJuridica(new NaturezaJuridica());
		tipoNaturezaJuridica = new TipoNaturezaJuridica();
		enderecoUrl = new EnderecoURL();
		tipoAgenciaFinanciamento = new TipoAgenciaFomento();
		identificadorRegistrado = new IdentificadorRegistrado();
		
		enderecoUrl.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		enderecoUrl.setDhUltimaAlteracao(new Date());
		Pais p = new Pais();
		p.setId(Pais.PAIS_BRASIL);
		
		identificadorRegistrado.setPaisExpedidor(p);
		
		solicitacaoPessoaJuridica = true;
	}
	
	/**
	 * Responsável pela inicialização dos dados de Pessoa Física
	 */
	private void initPessoaFisica(){
		if(tipoDocumento.getId() == TipoIdentificadorRegistrado.CPF){
			disableDados = true;
		}else{
			disableDados = false;
		}
		pessoaFisica = new PessoaFisica();
		
		Pais p = new Pais();
		p.setId(Pais.PAIS_BRASIL);
		pessoaFisica.setPais(p);
		identificadorRegistrado.setPaisExpedidor(p);
		
		tipoNaturezaJuridica = new TipoNaturezaJuridica();
		enderecoUrl = new EnderecoURL();
		correioEletronico = new CorreioEletronico();
		
		solicitacaoPessoaJuridica = false;
	}
	
	/**
	 * Responsável pela inicialização dos dados de Pessoa Jurídica
	 */
	private void initPessoaJuridica(){
		identificadorRegistrado.setNumeroIdentificadorRegistrado("") ;
		if(tipoDocumento.getId() == TipoIdentificadorRegistrado.CNPJ){
			disableDados = true;
			disableCnaeSub = true;
		}else{
			disableDados = false;
		}
		pessoaJuridica = new PessoaJuridica();
		
		Pais p = new Pais();
		p.setId(Pais.PAIS_BRASIL);
		pessoaJuridica.setPais(p);
		identificadorRegistrado.setPaisExpedidor(p);
		
		if(isEmpty(pessoaJuridica.getCnaeClasse()))
			pessoaJuridica.setCnaeClasse(new CNAEClasse());
		
		if(isEmpty(pessoaJuridica.getCnaeSubClasse()))
			pessoaJuridica.setCnaeSubClasse(new CNAESubClasse());
		
		if(isEmpty(pessoaJuridica.getNaturezaJuridica())){
			pessoaJuridica.setNaturezaJuridica(new NaturezaJuridica());
		}else{
			tipoNaturezaJuridica = pessoaJuridica.getNaturezaJuridica().getTipoNaturezaJuridica();
		}
		
		tipoNaturezaJuridica = new TipoNaturezaJuridica();
		enderecoUrl = new EnderecoURL();
		correioEletronico = new CorreioEletronico();
		
		solicitacaoPessoaJuridica = true;
	}
	
	/** 
	 * Método que direciona para a tela de cadastro de financiadores
	 */
	public String entrarCadastroFinanciadores(){
		checkTransacao(TRANSACAO_GERENCIAR);
		iniciarOperacao();
		financiadorEstrangeiro = false;
		alteracao = false;
		reset();
		return CADASTRO;
	}
	
	/**
	 * Responsável pela atualização dos dados tipo de pessoa informado via ajax
	 * 
	 * @param e
	 */
	public void atualizarTipoPessoa(AjaxBehaviorEvent e){
		if(e.getComponent().getClientId().contains("financiadorEstrangeiro")){
			if(financiadorEstrangeiro){
				TipoIdentificadorRegistrado tir = new TipoIdentificadorRegistrado();
				tir.setId(TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL);
				identificadorRegistrado.setTipoIdentificadorRegistrado(tir);
				tipoDocumento = tir;
			}else{
			
				TipoIdentificadorRegistrado tir = new TipoIdentificadorRegistrado();
				tir.setId(TipoIdentificadorRegistrado.CNPJ);
				identificadorRegistrado = new IdentificadorRegistrado();
				identificadorRegistrado.setTipoIdentificadorRegistrado(tir);
				tipoDocumento = new TipoIdentificadorRegistrado();
				
			}
		}
		
		if(tipoDocumento.getId() == TipoIdentificadorRegistrado.CPF || 
				tipoDocumento.getId() == TipoIdentificadorRegistrado.PASSAPORTE){
			initPessoaFisica();
		} else {
			initPessoaJuridica();
		}
	}
	
	/** 
	 * 	Método que carrega os dados de pessoa jurídica ao informar o CNPJ ou Numero de 
	 * Identificação Governamental 
	 */
	public void atualizarDadosPessoaJuridica(AjaxBehaviorEvent e){
		
		Pessoa pessoa = null;
		
		if(identificadorRegistrado.getNumeroIdentificadorRegistrado() != null){
			pessoa = getDao(PessoaJuridicaDao.class).findPessoaJuridicaByIdentificador(
															identificadorRegistrado.getTipoIdentificadorRegistrado().getId(), 
															identificadorRegistrado.getNumeroIdentificadorRegistrado());
		}
		
		if(!isEmpty(pessoa)){
			pessoa = servicoPessoa.recuperarPessoaServico(pessoa.getId());
			
			pessoaJuridica = (PessoaJuridica) pessoa;
			
			List<EnderecoURL> enderecos = getDao(EnderecoURLDao.class).findAllEnderecosByPessoa(pessoaJuridica.getId());
			if(!ValidatorUtil.isEmpty(enderecos)){
				enderecoUrl = enderecos.get(0);
			}
			
			if(isEmpty(pessoaJuridica.getPais())){
				Pais p = new Pais();
				p.setId(Pais.PAIS_BRASIL);
				pessoaJuridica.setPais(p);	
			}
			if(isEmpty(pessoaJuridica.getCnaeClasse()))
				pessoaJuridica.setCnaeClasse(new CNAEClasse());
			
			if(isEmpty(pessoaJuridica.getCnaeSubClasse()))
				pessoaJuridica.setCnaeSubClasse(new CNAESubClasse());
			
			if(isEmpty(pessoaJuridica.getNaturezaJuridica())){
				pessoaJuridica.setNaturezaJuridica(new NaturezaJuridica());
			}else{
				tipoNaturezaJuridica = pessoaJuridica.getNaturezaJuridica().getTipoNaturezaJuridica();
			}
			
			
			
		} 
		//Caregando dados da receita
		disableCnaeSub = false;
		if(identificadorRegistrado.getTipoIdentificadorRegistrado().isCNPJ()){
			disableDados = true;
			disableCnaeSub = true;
			if(identificadorRegistrado.getNumeroIdentificadorRegistrado() != null && !identificadorRegistrado.getNumeroIdentificadorRegistrado().isEmpty()){
				try {
					disableDados = servicoPessoa.carregarPessoaJuridica(identificadorRegistrado.getNumeroIdentificadorRegistrado(), pessoaJuridica, getUsuarioLogado().getLogin());
					pessoa = pessoaJuridica;
					tipoNaturezaJuridica = pessoaJuridica.getNaturezaJuridica().getTipoNaturezaJuridica();
					if(tipoNaturezaJuridica == null) {
						tipoNaturezaJuridica = new TipoNaturezaJuridica();
					}					
					if(pessoaJuridica.getCnaeSubClasse().getId() <= 0){
						disableCnaeSub = false;
					}
				
					if(!disableDados){
						tipoNaturezaJuridica = new TipoNaturezaJuridica();
					}
				} catch (Exception ex) {
					addMensagemErroAjax("CNPJ informado é inválido e/ou não consta na base de dados da receita Federal", e.getComponent().getClientId());
					ex.printStackTrace();
				}
			}
		}else{
			disableDados = false;
		}
		
	}
	
	/**
	 * Método responsável pela atualização dos dados de Pessoa Física via ajax
	 * 
	 * @param e
	 */
	public void atualizarDadosPessoaFisica(AjaxBehaviorEvent e){
		if(financiadorEstrangeiro){
			TipoIdentificadorRegistrado tir = new TipoIdentificadorRegistrado();
			tir.setId(TipoIdentificadorRegistrado.PASSAPORTE);
			identificadorRegistrado.setTipoIdentificadorRegistrado(tir);
		}else{
			TipoIdentificadorRegistrado tir = new TipoIdentificadorRegistrado();
			tir.setId(TipoIdentificadorRegistrado.CPF);
			identificadorRegistrado.setTipoIdentificadorRegistrado(tir);
		}
		
		PessoaFisica pf = getDao(PessoaFisicaDao.class).findPessoaFisicaByIdentificador(
															identificadorRegistrado.getTipoIdentificadorRegistrado().getId(), 
															identificadorRegistrado.getNumeroIdentificadorRegistrado());
		
		
		if(!isEmpty(pf)){
			pessoaFisica = (PessoaFisica) servicoPessoa.recuperarPessoaServico(pf.getId());
			
			if(pessoaFisica.getEnderecosFisicos() != null){
				pessoaFisica.getEnderecosFisicos().iterator();
			}
			if(pessoaFisica.getTelefones() != null){
				pessoaFisica.getTelefones().iterator();
			}
			
			if(isEmpty(pessoaFisica.getPais())){
				Pais p = new Pais();
				p.setId(Pais.PAIS_BRASIL);
				pessoaFisica.setPais(p);	
			}
			
			if(!isEmpty(pessoaFisica.getEmails())){
				for (CorreioEletronico email : pessoaFisica.getEmails()) {
					if(email.isEmailPrincipal()){
						correioEletronico.setDsCorreioEletronico(email.getDsCorreioEletronico());
						break;
					}
				}
			}
		} else {
			initPessoaFisica();
			
			if(financiadorEstrangeiro) {
				pessoaFisica.setPais(new Pais());
			} else {
				Pais pais = new Pais();
				pais.setId(Pais.PAIS_BRASIL);
				pessoaFisica.setPais(pais);
			}
		}
		
		//Caregando dados da receita
		if(identificadorRegistrado.getTipoIdentificadorRegistrado().isCPF()){
			disableDados = true;
			if(identificadorRegistrado.getNumeroIdentificadorRegistrado() != null && !identificadorRegistrado.getNumeroIdentificadorRegistrado().isEmpty()){
				try {
					disableDados = servicoPessoa.carregarPessoaFisica(identificadorRegistrado.getNumeroIdentificadorRegistrado(), pessoaFisica, getUsuarioLogado().getLogin());
					if(pessoaFisica.getEmails() != null && !pessoaFisica.getEmails().isEmpty()){
						correioEletronico = ((List<CorreioEletronico>) pessoaFisica.getEmails()).get(0);
					}
				} catch (Exception ex) {
					addMensagemErroAjax("CPF informado é inválido e/ou não consta na base de dados da receita Federal", e.getComponent().getClientId());
					ex.printStackTrace();
				}
			}
		}else{
			disableDados = false;
		}
		
	}
	
	/**
	 * Valida campos de informações de Pessoa Jurídica para o cadastro
	 * 
	 * @return
	 */
	public boolean validarCamposPessoaJuridica(){
		ListaMensagens lista = new ListaMensagens();

		ValidatorUtil.validateRequired(identificadorRegistrado.getNumeroIdentificadorRegistrado(), "Número do Documento", lista);
		if(!financiadorEstrangeiro)
			ValidatorUtil.validateCNPJ(identificadorRegistrado.getNumeroIdentificadorRegistrado(), lista);
		ValidatorUtil.validateRequired(pessoaJuridica.getNmPessoa(), "Nome", lista);
		ValidatorUtil.validateRequired(pessoaJuridica.getCsStatusJuridico(), "Status Jurídico", lista);
		ValidatorUtil.validateRequired(pessoaJuridica.getPais(), "País", lista);
		ValidatorUtil.validateRequired(enderecoUrl.getDsUrl(), "Site", lista);
		ValidatorUtil.validateUrl(enderecoUrl.getDsUrl(), lista);
		
		if(pessoaJuridica!= null && pessoaJuridica.getId() == 0) {
			if(!pessoaJuridica.getPais().isPaisBrasil()){
				ValidatorUtil.validateRequired(pessoaJuridica.getCnaeClasse(), "Classe CNAE", lista);
				ValidatorUtil.validateRequired(pessoaJuridica.getCnaeSubClasse(), "Subclasse CNAE", lista);
			}
			
			ValidatorUtil.validateRequired(tipoNaturezaJuridica, "Tipo de Natureza Jurídica", lista);
			ValidatorUtil.validateRequired(pessoaJuridica.getNaturezaJuridica(), "Natureza Jurídica", lista);
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Valida as informações dos campos de Pessoa Física para o cadastro
	 * 
	 * @return
	 */
	public boolean validarCamposPessoaFisica(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(identificadorRegistrado.getNumeroIdentificadorRegistrado(), "Número do Documento", lista);
		if(!financiadorEstrangeiro)
			ValidatorUtil.validateCPF(identificadorRegistrado.getNumeroIdentificadorRegistrado(), lista);
		ValidatorUtil.validateRequired(pessoaFisica.getNmPessoa(), "Nome", lista);
		
		ValidatorUtil.validateRequired(pessoaFisica.getDtNascimento(), "Data de Nascimento", lista);
		if(pessoaFisica.getDtNascimento() != null){
			if(pessoaFisica.getDtNascimento().after(new Date()))
				lista.addErro("Data de Nascimento: Informe uma data inferior ou igual a data atual.");
		}
		
		ValidatorUtil.validateRequired(pessoaFisica.getTpGenero(), "Sexo", lista);
		ValidatorUtil.validateRequired(pessoaFisica.getPais(), "País", lista);
		ValidatorUtil.validateRequired(correioEletronico.getDsCorreioEletronico(), "Email", lista);
		ValidatorUtil.validateEmail(correioEletronico.getDsCorreioEletronico(), lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	public boolean validate(){
		if(solicitacaoPessoaJuridica)
			return validarCamposPessoaJuridica();
		else
			return validarCamposPessoaFisica();
	}
	
	/**
	 * Método que realiza o cadastro do Financiador
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String cadastrarFinanciador() throws DAOException {
		checkTransacao(TRANSACAO_GERENCIAR);

		if(!validate())
			return null;
		
		if(isExisteMensagens())
			return CADASTRO;
		
		//É setado um valor padrão.
		TipoAgenciaFomento tipoAg = new TipoAgenciaFomento();
		tipoAg.setId(TipoAgenciaFomento.ORGAO_FEDERAL);
		tipoAg = getGenericDao().findByPrimaryKey(tipoAg);
		obj.setTipoAgenciaFomento(tipoAg);
		tipoAgenciaFinanciamento = tipoAg;
		
		try{
			if(solicitacaoPessoaJuridica){
				return cadastrarFinanciadorPessoaJuridica();
			} else {
				return cadastrarFinanciadorPessoaFisica();
			}
		}catch(NegocioException e){
			addMensagemErro(e.getMessage());
		}
		return null;
	}

	/**
	 * Método realiza o cadastro de Financiador quando a pessoa passada é Pessoa Jurídica
	 * 
	 * @return
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public String cadastrarFinanciadorPessoaJuridica() throws NegocioException, DAOException{
		obj.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		enderecoUrl.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		
		if(obj.getId() == 0){
			obj.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
			pessoaJuridica.getNaturezaJuridica().setTipoNaturezaJuridica(tipoNaturezaJuridica);
			
			processadorCadastroFinanciadores.cadastrarFinanciadorPessoaJuridica(obj, pessoaJuridica, enderecoUrl, identificadorRegistrado, 
																				getTipoAgenciaFinanciamento().getId(), tipoDocumento.getId());			
			addMensagemInformacao("Financiador cadastrado com sucesso.");
			finalizarOperacao();
			return cancelar();
		}else{
			processadorCadastroFinanciadores.alterarFinanciadorPessoaJuridica(obj, pessoaJuridica, enderecoUrl);
			addMensagemInformacao("Financiador alterado com sucesso.");
			finalizarOperacao();
			return entrarListagemFinanciadorSemReset();
		}
	}

	/**
	 * Método realiza o cadastro de Financiador quando a pessoa passada é Pessoa Física
	 * 
	 * @return
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public String cadastrarFinanciadorPessoaFisica() throws NegocioException, DAOException{
		if(obj.getId() == 0){
			obj.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
			processadorCadastroFinanciadores.cadastrarFinanciadorPessoaFisica(obj, pessoaFisica, correioEletronico, identificadorRegistrado, 
																				getTipoAgenciaFinanciamento().getId(), tipoDocumento.getId());
			
			addMensagemInformacao("Financiador cadastrado com sucesso.");
			finalizarOperacao();
			return cancelar();
		}else{
			processadorCadastroFinanciadores.alterarFinanciadorPessoaFisica(obj, pessoaFisica, correioEletronico);
			addMensagemInformacao("Financiador alterado com sucesso.");
			finalizarOperacao();
			return entrarListagemFinanciadorSemReset();
		}
	}
	
	/**
	 * Método responsável pela alteração de dados no cadastro
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String alterar() throws DAOException{
		checkTransacao(TRANSACAO_GERENCIAR);
		Long idFinanciador = getParameterLong("id_financiador");
		
		Financiador f = getGenericDao().findByPrimaryKey(Financiador.class, idFinanciador);
		
 		carregarDadosAlteracao(f);
		
		alteracao = true;
		iniciarOperacao();
		return CADASTRO;	
	}
	
	/**
	 * Método que carrega os dados para o procedimento de alteração do registro
	 * 
	 * @param financiador
	 * @throws DAOException
	 */
	private void carregarDadosAlteracao(Financiador financiador) throws DAOException{
		obj = financiador;
		
		Pessoa pessoa = getGenericDao().findByPrimaryKey(Pessoa.class, financiador.getPapelPessoa().getPessoa().getId());
		
		pessoaFisica = null;
		pessoaJuridica = null;
		
		if(pessoa.isPessoaFisica())
			pessoaFisica = (PessoaFisica) pessoa;
		else
			pessoaJuridica = (PessoaJuridica) pessoa;
		
		setTipoAgenciaFinanciamento(obj.getTipoAgenciaFomento());
		if(pessoaFisica != null){
			pessoaFisica.getEmails().iterator();
			pessoaFisica.getIdentificadoresRegistrados().iterator();
			pessoaFisica.getEnderecosFisicos().iterator();
			pessoaFisica.getEnderecosURL().iterator();
			if(pessoaFisica.getTelefones() != null)
				pessoaFisica.getTelefones().iterator();
		}
		if(pessoaJuridica != null){
			if(pessoaJuridica.getEmails() != null)
				pessoaJuridica.getEmails().iterator();
			pessoaJuridica.getEnderecosURL().iterator();
			pessoaJuridica.getIdentificadoresRegistrados().iterator();
			pessoaJuridica.getEnderecosFisicos().iterator();
			if(pessoaJuridica.getTelefones() != null)
				pessoaJuridica.getTelefones().iterator();
		}
			
		if(pessoaJuridica!=null){
			if(isEmpty(pessoaJuridica.getCnaeClasse()))
				pessoaJuridica.setCnaeClasse(new CNAEClasse());
			if(isEmpty(pessoaJuridica.getCnaeSubClasse()))
				pessoaJuridica.setCnaeSubClasse(new CNAESubClasse());
			if(isEmpty(pessoaJuridica.getNaturezaJuridica()))
				pessoaJuridica.setNaturezaJuridica(new NaturezaJuridica());
			
			if(isEmpty(pessoaJuridica.getNaturezaJuridica()))
				tipoNaturezaJuridica = new TipoNaturezaJuridica();
			else
				tipoNaturezaJuridica = pessoaJuridica.getNaturezaJuridica().getTipoNaturezaJuridica();
			
			identificadorRegistrado = new IdentificadorRegistrado();
			if(!isEmpty(pessoaJuridica.getPais())){
				if(pessoaJuridica.getPais().isPaisBrasil()){
					identificadorRegistrado = getDao(IdentificadorRegistradoDao.class).findByPessoaTipoIdentificador(pessoaJuridica.getId(), TipoIdentificadorRegistrado.CNPJ);
					financiadorEstrangeiro = false;
					tipoDocumento.setId(TipoIdentificadorRegistrado.CNPJ);
				}else{
					identificadorRegistrado = getDao(IdentificadorRegistradoDao.class).findByPessoaTipoIdentificador(pessoaJuridica.getId(), TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL);
					financiadorEstrangeiro = true;
					tipoDocumento.setId(TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL);
				}
			}

			enderecoUrl = getDao(EnderecoURLDao.class).findEnderecoPrincipalByPessoa(pessoaJuridica.getId(), TipoFinalidadeEndereco.COMERCIAL);
			if(enderecoUrl == null)
				enderecoUrl = new EnderecoURL();
			solicitacaoPessoaJuridica = true;
			
			
			pessoaJuridica.getIdentificadoresRegistrados().iterator();
			pessoaJuridica.getEnderecosFisicos().iterator();
		}
		else{
			identificadorRegistrado = new IdentificadorRegistrado();
			correioEletronico = getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(pessoaFisica.getId());
			if(correioEletronico == null)
				correioEletronico = new CorreioEletronico();
			if(pessoaFisica.getPais().isPaisBrasil()){
				identificadorRegistrado = getDao(IdentificadorRegistradoDao.class).findByPessoaTipoIdentificador(pessoaFisica.getId(), TipoIdentificadorRegistrado.CPF);
				financiadorEstrangeiro = false;
				tipoDocumento.setId(TipoIdentificadorRegistrado.CPF);
			}else{
				identificadorRegistrado = getDao(IdentificadorRegistradoDao.class).findByPessoaTipoIdentificador(pessoaFisica.getId(), TipoIdentificadorRegistrado.PASSAPORTE);
				financiadorEstrangeiro = true;
				tipoDocumento.setId(TipoIdentificadorRegistrado.PASSAPORTE);
			}
			solicitacaoPessoaJuridica = false;
			
			
		}
		
		getGenericDao().clearSession();
	}
	
	/**
	 * Método que direciona para a listagem de financiadores
	 * 
	 * @return
	 */
	public String entrarListagemFinanciador(){
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		limparDadosConsulta();
		tipoDocumento = new TipoIdentificadorRegistrado();
		return redirect(LISTAGEM);
	}
	
	/**
	 * Método que direciona para a listagem de financiadores sem limpar os filtros de busca
	 * 
	 * @return
	 */
	public String entrarListagemFinanciadorSemReset(){
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		return LISTAGEM;
	}
	
	/**
	 * Método que realiza a consulta
	 * 
	 * @return
	 */
	public String realizarConsulta(){
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		
		setPaginacao(new PaginacaoListagem(1));
		
		validarCamposConsulta();
		
		if(isExisteMensagensErro())
			return LISTAGEM;
		
		carregarDadosListagem();
		
		if(isEmpty(financiadoresConsultados))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return LISTAGEM;
	}
	
	/**
	 *  Método que carrega os dados para popular a listagem
	 */
	@Override
	public void carregarDadosListagem(){
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		
		if(filtroSituacaoAtivo) {
			if(filtroSituacao.equals("true")){
				situacaoAtivo=true;
			}else{
				situacaoAtivo=false;
			}
		}
		
		financiadoresConsultados = getDao(FinanciadorDao.class).filter(filtroSomenteFinanciadoresNacionais,  
																		situacaoAtivo,  
																		tipoNaturezaJuridica.getId(), 
																		naturezaJuridicaFiltro.getId(),
																		classeCNAEFiltro.getId(), 
																		subClasseCNAEFiltro.getId(),
																		nomeFinanciador, statusJuridico, getPaginacao(),pessoaFisicaSelecionada,pessoaJuridicaSelecionada);
		
		
	}
	
	/**
	 * Método que realiza o cancelamento da operação em execução
	 */
	public String cancelar(){
		if(alteracao)
			return realizarConsulta();
		
		return "/coleta_online/index";
	}
	
	/**
	 * Método que realiza a validação dos campos de filtro na Consulta
	 * 
	 * @return
	 */
	private void validarCamposConsulta(){
		
		if(!filtroFinanciador){
			nomeFinanciador = "";
		}else{
			if(isEmpty(nomeFinanciador))
				addMensagemErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Financiador");
		}


		if(!filtroTipoNaturezaJuridica){
			tipoNaturezaJuridica = new TipoNaturezaJuridica();
		}else{
			if(isEmpty(tipoNaturezaJuridica ))
				addMensagemErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Tipo de Natureza Jurídica");
		}

		if(!filtroNaturezaJuridica){
			naturezaJuridicaFiltro = new NaturezaJuridica();
		}else{
			if(isEmpty(naturezaJuridicaFiltro))
				addMensagemErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Natureza Jurídica");
		}
		
		if(!filtroClasseCNAE){
			classeCNAEFiltro = new CNAEClasse();
		}else{
			if(isEmpty(classeCNAEFiltro))
				addMensagemErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Classe CNAE");
		}
		
		if(!filtroSubClasseCNAE){
			subClasseCNAEFiltro = new CNAESubClasse();
		}else{
			if(isEmpty(subClasseCNAEFiltro ))
				addMensagemErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Subclasse CNAE");
		}

		if(!filtroSituacaoAtivo){
			situacaoAtivo = null;
		}else{
			if(isEmpty(filtroSituacao.toString().trim()))
				addMensagemErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Situação");
		}
		
		if(!filtroStatusJuridico){
			statusJuridico = ' ';
		}else{
			if(isEmpty(statusJuridico.toString().trim()))
				addMensagemErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Status Jurídico");
		}
		
		if(!filtroTpFinanciador){
			pessoaFisicaSelecionada = false;
			pessoaJuridicaSelecionada = false;
		}
		else{
			if(tpPessoa != PESSOA_FISICA && tpPessoa!= PESSOA_JURIDICA){
				addMensagemErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Tipo de Financiador");
			}
			else{
				if(tpPessoa == PESSOA_FISICA){
					pessoaFisicaSelecionada = true;
					pessoaJuridicaSelecionada = false;
				}
				else{
					pessoaJuridicaSelecionada = true;
					pessoaFisicaSelecionada = false;
				}
			}
		}
	}
	
	/**
	 * Método que realiza a ativação e desativação de um registro de financiador
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String ativarDesativar() throws DAOException{
		checkTransacao(TRANSACAO_GERENCIAR);
		
		Long idFinanciador = getParameterLong("id_financiador");
		
		Financiador f = getGenericDao().findByPrimaryKey(Financiador.class, idFinanciador);
		if(!isEmpty(f))
			processadorCadastroFinanciadores.ativarDesativarFinanciador(f);
		
		f = getGenericDao().findByPrimaryKey(f);
		
		if(f.getDhFim() == null)
			addMensagemInformacao(MensagensArquitetura.ATIVADO_COM_SUCESSO, "Financiador");
		else
			addMensagemInformacao(MensagensArquitetura.DESATIVADO_COM_SUCESSO, "Financiador");
		
		return realizarConsulta();
	}
	
	/**
	 * Método que carrega os dados para a visualização
	 * 
	 * @throws DAOException
	 */
	public void visualizar() throws DAOException{
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		
		Long idFinanciador = getParameterLong("id_financiador");
		
		financiadorVisualizado = getGenericDao().findByPrimaryKey(Financiador.class, idFinanciador);
		setTipoAgenciaFinanciamento(financiadorVisualizado.getTipoAgenciaFomento());

		programas = new ArrayList<ProgramaFomentoExterno>(); 
		
		
		programas = getDao(ProgramaFomentoExternoDao.class).findProgramaFomentoExternoByPessoaFinanciador(financiadorVisualizado.getPapelPessoa().getPessoa().getId());
		
		programasCapes = getDao(ProgramaCapesDao.class).findProgramaCapesByPessoa(financiadorVisualizado.getPapelPessoa().getPessoa().getId());
		
		pessoaJuridicaVisualizado = getGenericDao().findByPrimaryKey(PessoaJuridica.class, financiadorVisualizado.getPapelPessoa().getPessoa().getId());
		if(pessoaJuridicaVisualizado != null){
			enderecoUrlVisualizado = getDao(EnderecoURLDao.class).findEnderecoPrincipalByPessoa(pessoaJuridicaVisualizado.getId(), TipoFinalidadeEndereco.COMERCIAL);
			if(pessoaJuridicaVisualizado.getPais().isPaisBrasil()){
				pessoaJuridicaVisualizado.setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class).findByPessoaTipoIdentificador(pessoaJuridicaVisualizado.getId(), TipoIdentificadorRegistrado.CNPJ));
				pessoaJuridicaVisualizado.getIdentificadorRegistrado().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado());
				pessoaJuridicaVisualizado.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().setDsTipoIdentificador(TipoIdentificadorRegistrado.getDescricao(TipoIdentificadorRegistrado.CNPJ));
			}else{
				pessoaJuridicaVisualizado.setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class).findByPessoaTipoIdentificador(pessoaJuridicaVisualizado.getId(), TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL));
				pessoaJuridicaVisualizado.getIdentificadorRegistrado().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado());
				pessoaJuridicaVisualizado.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().setDsTipoIdentificador(TipoIdentificadorRegistrado.getDescricao(TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL));
			}
		}
		else{
			pessoaFisicaVisualizada = getGenericDao().findByPrimaryKey(PessoaFisica.class, financiadorVisualizado.getPapelPessoa().getPessoa().getId());
			
			CorreioEletronico email = getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(pessoaFisicaVisualizada.getId());
			if(email != null)
				pessoaFisicaVisualizada.setEmail(email.getDsCorreioEletronico());
			else
				pessoaFisicaVisualizada.setEmail("");

			if(pessoaFisicaVisualizada.getPais().isPaisBrasil()){
				pessoaFisicaVisualizada.setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class).findByPessoaTipoIdentificador(pessoaFisicaVisualizada.getId(), TipoIdentificadorRegistrado.CPF));
			}
			else{
				pessoaFisicaVisualizada.setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class).findByPessoaTipoIdentificador(pessoaFisicaVisualizada.getId(), TipoIdentificadorRegistrado.PASSAPORTE));
			}
		}
	}
	
	/**
	 * Método que recupera todo os países referente ao financiador para retorna-los em um combobox
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAllComboPais() throws DAOException, Exception{
		if(financiadorEstrangeiro)
			return toSelectItens(getDao(PaisDao.class).findByIds(false, new long[] {Pais.PAIS_BRASIL}), "id", "nmPais");
		else{
			SelectItem item = new SelectItem(Pais.PAIS_BRASIL, "Brasil");
			ArrayList<SelectItem> combo = new ArrayList<SelectItem>();
			combo.add(item);
			return combo; 
		}
	}
	
	/**
	 * Método que recupera os estados associados ao financiador para retorna-los em um combobox
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAllComboUf() throws DAOException, Exception{
		return toSelectItens(getGenericDao().findAll(Uf.class), "id", "nmUf");
	}

	/**
	 * Método responsável por recuperar todas as naturezas jurídicas referentes a Pessoa Jurídica para 
	 * retorna-los em um combobox
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAllComboNaturezaJuridica() throws DAOException, Exception{
		if(!isEmpty(tipoNaturezaJuridica)){
			
			List<NaturezaJuridica> lista = getGenericDao().findByField(NaturezaJuridica.class, "tipoNaturezaJuridica.id", tipoNaturezaJuridica.getId());
			Collections.sort(lista, new Comparator<NaturezaJuridica>() {
				
				public int compare(NaturezaJuridica obj1, NaturezaJuridica obj2) {					
					return (obj1.getNmNaturezaJuridica().compareTo(obj2.getNmNaturezaJuridica()));
				}
			});
			
			return toSelectItens(lista, "id", "nmNaturezaJuridica");
		}
		return null;
	}

	/**
	 * Método responsável por recuperar todos os tipos de natureza jurídicas referentes a Pessoa 
	 * Jurídica para retorna-los em um combobox 
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAllComboTipoNaturezaJuridica() throws DAOException, Exception{
		List<TipoNaturezaJuridica> lista = getGenericDao().findAll(TipoNaturezaJuridica.class);
		Collections.sort(lista, new Comparator<TipoNaturezaJuridica>() {
			
			public int compare(TipoNaturezaJuridica obj1, TipoNaturezaJuridica obj2) {					
				return (obj1.getNmTipoNaturezaJuridica().compareTo(obj2.getNmTipoNaturezaJuridica()));
			}
		});
		
		return toSelectItens(lista, "id", "nmTipoNaturezaJuridica");
	}
	
	/**
	 * Método responsável por recuperar todas as sub classes CNAE referentes ao financiador para
	 * retorna-los em um combobox
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAllCNAESubClasse() throws DAOException, Exception{
		List<CNAESubClasse> lista = null;
		
		if(pessoaJuridica != null && !isEmpty(pessoaJuridica.getCnaeClasse()))
			lista = getGenericDao().findByField(CNAESubClasse.class, "cnaeClasse.id", pessoaJuridica.getCnaeClasse().getId());
		if(classeCNAEFiltro != null && !isEmpty(classeCNAEFiltro))
			lista = getGenericDao().findByField(CNAESubClasse.class, "cnaeClasse.id", classeCNAEFiltro.getId());
		
		if(lista != null){
			Collections.sort(lista, new Comparator<CNAESubClasse>() {
				
				public int compare(CNAESubClasse obj1, CNAESubClasse obj2) {					
					return (obj1.getNmSubClasseCNAE().compareTo(obj2.getNmSubClasseCNAE()));
				}
			});
			
			return toSelectItens(lista, "id", "nmSubClasseCNAE");
		}
		
		return null;
	}

	/**
	 * Método responsável por recuperar todas as classes CNAE referentes ao financiador para
	 * retorna-los em um combobox 
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAllCNAEClasse() throws DAOException, Exception{
		List<CNAEClasse> lista = getDao(CNAEDao.class).findAllProjetado();
		Collections.sort(lista, new Comparator<CNAEClasse>() {
			
			public int compare(CNAEClasse obj1, CNAEClasse obj2) {					
				return (obj1.getNmClasseCNAE().compareTo(obj2.getNmClasseCNAE()));
			}
		});
		
		return toSelectItens(lista, "id", "nmClasseCNAE");
	}
	
	/**
	 * Recupera todo os tipos de status jurídico referentes a pessoa jurídica para retorna-los em um 
	 * combobox
	 * 
	 * @return
	 */
	public Collection<SelectItem> getAllComboTipoStatusJuridico(){
		Collection<SelectItem> itens = new ArrayList<SelectItem>();
		
		for(TipoStatusJuridico tsj: TipoStatusJuridico.tiposExibicao()){
			SelectItem se = new SelectItem(tsj.getId(), tsj.getDenominacao());
			itens.add(se);
		}
		
		return itens;
	}
	
	/**
	 * Recupera todos os tipos de agência de fomento referentes a o financiamento para retorna-los
	 * em um combobox
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAllComboTipoAgenciaFinanciamento() throws DAOException, Exception{
		return toSelectItens( tipoAgenciaFomentoDao.findAllAtivos() , "id", "nomeTipoAgenciaFomento");				
	}
	
	/**
	 * Retorna a coleção de tipos de agência de financiamento ativos estrangeira
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAllComboTipoAgenciaFinanciamentoEstrangeiro() throws DAOException, Exception{
		return toSelectItens( tipoAgenciaFomentoDao.findAllEstrangeirosAtivos() , "id", "nomeTipoAgenciaFomento");				
	}
	
	/**
	 * Retorna a coleção de tipos de agência de financiamento ativos e não estrangeira
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAllComboTipoAgenciaFinanciamentoNacional() throws DAOException, Exception{
		return toSelectItens( tipoAgenciaFomentoDao.findAllNacionaisAtivos() , "id", "nomeTipoAgenciaFomento");	
	}
	
	/**
	 * Recupera os Financiadores ativos que não são estrangeiros para retorna-los em um combobox
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getComboFinanciadorNacional() throws DAOException, Exception{
		List<SelectItem> itens  = new ArrayList<SelectItem>();
		
		itens.add(new SelectItem(TipoIdentificadorRegistrado.CNPJ,"CNPJ"));
		itens.add(new SelectItem(TipoIdentificadorRegistrado.CPF,"CPF"));
		
		return itens;
	}

	/**
	 * Recupera os Financiadores ativos que são estrangeiros para retorna-los em um combobox
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getComboFinanciadorEstrangeiro() throws DAOException, Exception{
		List<SelectItem> itens  = new ArrayList<SelectItem>();
		
		itens.add(new SelectItem(TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL,"Número de Identificação Governamental"));
		itens.add(new SelectItem(TipoIdentificadorRegistrado.PASSAPORTE,"Passaporte"));
		
		return itens;
	}
	
	/**
	 * Recupera os tipos de pessoa selecionadas associadas ao Financiador para retorna-las 
	 * em um combo
	 * 
	 * @return
	 */
	public List<SelectItem> getComboTpPessoa(){
		List<SelectItem> itens = new ArrayList<SelectItem>();
	
		itens.add(new SelectItem(0, "--SELECIONE--"));
		itens.add(new SelectItem(PESSOA_FISICA, "Pessoa Física"));
		itens.add(new SelectItem(PESSOA_JURIDICA, "Pessoa Jurídica"));
		
		return itens;
	}
	
	public boolean isFinanciadorEstrangeiro() {
		return financiadorEstrangeiro;
	}

	public void setFinanciadorEstrangeiro(boolean financiadorEstrangeiro) {
		this.financiadorEstrangeiro = financiadorEstrangeiro;
	}

	public PessoaJuridica getPessoaJuridica() {
		return pessoaJuridica;
	}

	public void setPessoaJuridica(PessoaJuridica pessoaJuridica) {
		this.pessoaJuridica = pessoaJuridica;
	}

	public EnderecoURL getEnderecoUrl() {
		return enderecoUrl;
	}

	public void setEnderecoUrl(EnderecoURL enderecoUrl) {
		this.enderecoUrl = enderecoUrl;
	}

	public IdentificadorRegistrado getIdentificadorRegistrado() {
		return identificadorRegistrado;
	}

	public void setIdentificadorRegistrado(IdentificadorRegistrado identificadorRegistrado) {
		this.identificadorRegistrado = identificadorRegistrado;
	}

	public TipoNaturezaJuridica getTipoNaturezaJuridica() {
		return tipoNaturezaJuridica;
	}

	public void setTipoNaturezaJuridica(TipoNaturezaJuridica tipoNaturezaJuridica) {
		this.tipoNaturezaJuridica = tipoNaturezaJuridica;
	}

	public boolean isFiltroSomenteFinanciadoresNacionais() {
		return filtroSomenteFinanciadoresNacionais;
	}

	public void setFiltroSomenteFinanciadoresNacionais(
			boolean filtroSomenteFinanciadoresNacionais) {
		this.filtroSomenteFinanciadoresNacionais = filtroSomenteFinanciadoresNacionais;
	}

	public boolean isFiltroSituacaoAtivo() {
		return filtroSituacaoAtivo;
	}

	public void setFiltroSituacaoAtivo(boolean filtroSituacaoAtivo) {
		this.filtroSituacaoAtivo = filtroSituacaoAtivo;
	}

	public NaturezaJuridica getNaturezaJuridicaFiltro() {
		return naturezaJuridicaFiltro;
	}

	public void setNaturezaJuridicaFiltro(NaturezaJuridica naturezaJuridicaFiltro) {
		this.naturezaJuridicaFiltro = naturezaJuridicaFiltro;
	}

	public boolean isFiltroNaturezaJuridica() {
		return filtroNaturezaJuridica;
	}

	public void setFiltroNaturezaJuridica(boolean filtroNaturezaJuridica) {
		this.filtroNaturezaJuridica = filtroNaturezaJuridica;
	}

	public boolean isFiltroClasseCNAE() {
		return filtroClasseCNAE;
	}

	public void setFiltroClasseCNAE(boolean filtroClasseCNAE) {
		this.filtroClasseCNAE = filtroClasseCNAE;
	}

	public CNAEClasse getClasseCNAEFiltro() {
		return classeCNAEFiltro;
	}

	public void setClasseCNAEFiltro(CNAEClasse classeCNAEFiltro) {
		this.classeCNAEFiltro = classeCNAEFiltro;
	}

	public Collection<Financiador> getFinanciadoresConsultados() {
		return financiadoresConsultados;
	}

	public void setFinanciadoresConsultados(Collection<Financiador> financiadoresConsultados) {
		this.financiadoresConsultados = financiadoresConsultados;
	}

	public Boolean getSituacaoAtivo() {
		return situacaoAtivo;
	}

	public void setSituacaoAtivo(Boolean situacaoAtivo) {
		this.situacaoAtivo = situacaoAtivo;
	}

	public boolean isAlteracao() {
		return alteracao;
	}

	public boolean isDesabilitaCamposPessoaJuridica() {
	    return (isAlteracao() || isDisableDados())  && !isUsuarioDAV();
    }


	public void setAlteracao(boolean alteracao) {
		this.alteracao = alteracao;
	}

	public Financiador getFinanciadorVisualizado() {
		return financiadorVisualizado;
	}

	public void setFinanciadorVisualizado(Financiador financiadorVisualizado) {
		this.financiadorVisualizado = financiadorVisualizado;
	}

	public PessoaJuridica getPessoaJuridicaVisualizado() {
		return pessoaJuridicaVisualizado;
	}

	public void setPessoaJuridicaVisualizado(PessoaJuridica pessoaJuridicaVisualizado) {
		this.pessoaJuridicaVisualizado = pessoaJuridicaVisualizado;
	}

	public PessoaFisica getPessoaFisicaVisualizada() {
		return pessoaFisicaVisualizada;
	}

	public void setPessoaFisicaVisualizada(PessoaFisica pessoaFisicaVisualizada) {
		this.pessoaFisicaVisualizada = pessoaFisicaVisualizada;
	}

	public boolean isFiltroFinanciador() {
		return filtroFinanciador;
	}

	public void setFiltroFinanciador(boolean filtroFinanciador) {
		this.filtroFinanciador = filtroFinanciador;
	}

	public String getNomeFinanciador() {
		return nomeFinanciador;
	}

	public void setNomeFinanciador(String nomeFinanciador) {
		this.nomeFinanciador = nomeFinanciador;
	}

	public EnderecoURL getEnderecoUrlVisualizado() {
		return enderecoUrlVisualizado;
	}

	public void setEnderecoUrlVisualizado(EnderecoURL enderecoUrlVisualizado) {
		this.enderecoUrlVisualizado = enderecoUrlVisualizado;
	}

	public boolean isFiltroTipoNaturezaJuridica() {
		return filtroTipoNaturezaJuridica;
	}

	public void setFiltroTipoNaturezaJuridica(boolean filtroTipoNaturezaJuridica) {
		this.filtroTipoNaturezaJuridica = filtroTipoNaturezaJuridica;
	}

	public CNAESubClasse getSubClasseCNAEFiltro() {
		return subClasseCNAEFiltro;
	}

	public void setSubClasseCNAEFiltro(CNAESubClasse subClasseCNAEFiltro) {
		this.subClasseCNAEFiltro = subClasseCNAEFiltro;
	}

	public boolean isFiltroSubClasseCNAE() {
		return filtroSubClasseCNAE;
	}

	public void setFiltroSubClasseCNAE(boolean filtroSubClasseCNAE) {
		this.filtroSubClasseCNAE = filtroSubClasseCNAE;
	}

	public Character getStatusJuridico() {
		return statusJuridico;
	}

	public void setStatusJuridico(Character statusJuridico) {
		this.statusJuridico = statusJuridico;
	}

	public boolean isFiltroStatusJuridico() {
		return filtroStatusJuridico;
	}

	public void setFiltroStatusJuridico(boolean filtroStatusJuridico) {
		this.filtroStatusJuridico = filtroStatusJuridico;
	}

	public TipoAgenciaFomento getTipoAgenciaFinanciamento() {
		return tipoAgenciaFinanciamento;
	}

	public void setTipoAgenciaFinanciamento(
			TipoAgenciaFomento tipoAgenciaFinanciamento) {
		this.tipoAgenciaFinanciamento = tipoAgenciaFinanciamento;
	}

	public TipoIdentificadorRegistrado getTipoDocumento() {
		return tipoDocumento;
	}

	public void setTipoDocumento(TipoIdentificadorRegistrado tipoDocumento) {
		this.tipoDocumento = tipoDocumento;
	}

	public PessoaFisica getPessoaFisica() {
		return pessoaFisica;
	}

	public void setPessoaFisica(PessoaFisica pessoaFisica) {
		this.pessoaFisica = pessoaFisica;
	}

	public CorreioEletronico getCorreioEletronico() {
		return correioEletronico;
	}

	public void setCorreioEletronico(CorreioEletronico correioEletronico) {
		this.correioEletronico = correioEletronico;
	}

	public boolean isSolicitacaoPessoaJuridica() {
		return solicitacaoPessoaJuridica;
	}

	public void setSolicitacaoPessoaJuridica(boolean solicitacaoPessoaJuridica) {
		this.solicitacaoPessoaJuridica = solicitacaoPessoaJuridica;
	}
	
	public Integer getTpPessoa() {
		return tpPessoa;
	}

	public void setTpPessoa(Integer tpPessoa) {
		this.tpPessoa = tpPessoa;
	}

	public boolean isFiltroTpFinanciador() {
		return filtroTpFinanciador;
	}

	public void setFiltroTpFinanciador(boolean filtroTpFinanciador) {
		this.filtroTpFinanciador = filtroTpFinanciador;
	}

	public boolean isDisableDados() {
		return disableDados;
	}

	public void setDisableDados(boolean disableDados) {
		this.disableDados = disableDados;
	}

	public boolean isDisableCnaeSub() {
		return disableCnaeSub;
	}

	public void setDisableCnaeSub(boolean disableCnaeSub) {
		this.disableCnaeSub = disableCnaeSub;
	}

	public List<ProgramaFomentoExterno> getProgramas() {
		return programas;
	}

	public void setProgramas(List<ProgramaFomentoExterno> programas) {
		this.programas = programas;
	}

	public List<ProgramaCapes> getProgramasCapes() {
		return programasCapes;
	}

	public void setProgramasCapes(List<ProgramaCapes> programasCapes) {
		this.programasCapes = programasCapes;
	}

	public String getFiltroSituacao() {
		return filtroSituacao;
	}

	public void setFiltroSituacao(String filtroSituacao) {
		this.filtroSituacao = filtroSituacao;
	}
	
	

}