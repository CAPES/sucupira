package br.gov.capes.sucupira.gestaoppg.solicitacoes.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CNAEDao;
import br.gov.capes.corporativo.dao.PaisDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.NaturezaJuridica;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoNaturezaJuridica;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoStatusJuridico;
import br.gov.capes.corporativo.service.ServicoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.TipoAgenciaFomentoDao;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioEventoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.SolAgenciaFomentoPF;
import br.gov.capes.sucupira.gestaoppg.dominio.SolAgenciaFomentoPJ;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoAlteracaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoFinanciador;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoAgenciaFomento;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoFinanciadorDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio.ProcessadorSolicitacaoFinanciador;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

/**
 * Responsável por realizar a solicitação do cadastro de um financiador.
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class SolicitarFinanciadorMBean extends SucupiraMBean<SolicitacaoFinanciador> implements ConsultadorSolicitacaoCoordenador{
	
	private static final long serialVersionUID = 97040959634164247L;

	private final static String TRANSACAO = "portais.coordPrograma.solicitarFinanciador";
	
	private final static String TRANSACAO_PRO_REITOR = "portais.proReitor.solicitarFinanciador";
	
	private final static String INDEX = "/portais/coord_programa/index";
	
	private final static String SOLICITACAO = "/portais/coord_programa/financiador/formSolicitacao";
	
	private final static String COMPROVANTE = "/portais/coord_programa/financiador/comprovanteSolicitacao";
	
	
	/** Representa a validação de dados de CPF/Senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/** Responsável pelas consultas de solicitação feita pelo financiador */
	@Inject
	private SolicitacaoFinanciadorDao dao;
	
	/** Responsável pelas consultas referentes ao tipo de agência de fomento */
	@Inject
	private TipoAgenciaFomentoDao tipoAgenciaFomentoDao;
	
	/** Responsável pela gerência de pessoas */
	@Inject
	private ServicoPessoa servicoPessoa;
	
	/** Responsável pelas validações de regras de negócio de solicitação feita pelo financiador */
	@EJB
	private ProcessadorSolicitacaoFinanciador processador;
	
	/** Responsável pelas consultas gerais de solicitação feita pelo coordenador */
	@Inject
	private ConsultadorSolicitacaoMBean consultador;
	
	/** Indica se é um financiador estrangeiro */
	private boolean financiadorEstrangeiro;
	
	/** Indica se a solicitação é para Financiador Pessoa Juridica ou Física */
	private boolean solicitacaoPessoaJuridica;
	
	/** Desabilita a Cnae */
	private boolean disableCnaeSub;
	
	/** Desabilita os dados */
	private boolean disableDados;
	
	/** Indica se é um financiador Pessoa Física ou Pessoa Jurídica */
	private TipoIdentificadorRegistrado tipoDocumento;
	
	/** Indica o tipo da natureza jurídica */
	private TipoNaturezaJuridica tipoNaturezaJuridica;
	
	/**
	 * Construtor padrão
	 */
	public SolicitarFinanciadorMBean(){
		reset();
		resetPessoaJuridica();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		disableDados = true;
		disableCnaeSub = true;
		financiadorEstrangeiro = false;
		tipoNaturezaJuridica = new TipoNaturezaJuridica();
		tipoDocumento = new TipoIdentificadorRegistrado();
	}
	
	/**
	 * Busca os dados da pessoa na Receita usando o CPF
	 * 
	 * @param e
	 */
	public void atulizarPessoaPorCPF(AjaxBehaviorEvent e){
		PessoaFisica pessoaFisica = new PessoaFisica();
		if(!this.isFinanciadorEstrangeiro()){
			disableDados = true;
			try {
				disableDados = servicoPessoa.carregarPessoaFisica(obj.getDadosPessoaFisica().getDsIdentificadorRegistrado().replace(".", "").replace("-", ""), pessoaFisica, getUsuarioLogado().getLogin());
				if(disableDados){
					obj.getDadosPessoaFisica().setNomePessoa(pessoaFisica.getNmPessoa());
					obj.getDadosPessoaFisica().setDataNascimento(pessoaFisica.getDtNascimento());
					obj.getDadosPessoaFisica().setGenero(pessoaFisica.getTpGenero());
				}
				if(pessoaFisica.getEmails() != null && !pessoaFisica.getEmails().isEmpty()){
					String email = ((List<CorreioEletronico>)pessoaFisica.getEmails()).get(0).getDsCorreioEletronico();
					obj.getDadosPessoaFisica().setEmail(email);
				}
				
				
			} catch (Exception e1) {
				addMensagemErroAjax("CPF não encontrado na base da Receita", e.getComponent().getClientId());
				e1.printStackTrace();
			}
		}
	}
	
	/**
	 * Busca os dados da pessoa na Receita usando o CPF
	 * 
	 * @param e
	 */
	public void atulizarPessoaPorCNPJ(AjaxBehaviorEvent e){
		PessoaJuridica pessoaJuridica = new PessoaJuridica();
		if(!this.isFinanciadorEstrangeiro()){
			disableCnaeSub = true;
			disableDados = true;
			try {
				disableDados = true;
				
				if(obj.getDadosPessoaJuridica().getDsIdentificadorRegistrado() != null && !obj.getDadosPessoaJuridica().getDsIdentificadorRegistrado().trim().isEmpty()){
					servicoPessoa.carregarPessoaJuridica(obj.getDadosPessoaJuridica().getDsIdentificadorRegistrado().replace("/", "").replace(".","").replace("-", ""), pessoaJuridica, getUsuarioLogado().getLogin());
					obj.getDadosPessoaJuridica().setNomePessoa(pessoaJuridica.getNmPessoa());
					obj.getDadosPessoaJuridica().setNomeFantasia(pessoaJuridica.getNmFantasiaPessoaJuridica());
//					obj.getPessoaJuridica().setCnaeClasse(pessoaJuridica.getCnaeClasse());
//					obj.getPessoaJuridica().setCnaeSubClasse(pessoaJuridica.getCnaeSubClasse());
					
					if( pessoaJuridica.getNaturezaJuridica() == null ) {
						obj.getDadosPessoaJuridica().setNaturezaJuridica(new NaturezaJuridica());
					} else {
						obj.getDadosPessoaJuridica().setNaturezaJuridica(pessoaJuridica.getNaturezaJuridica());
					}
					
					
					if(pessoaJuridica.getNaturezaJuridica() == null) {
						tipoNaturezaJuridica = new TipoNaturezaJuridica();
					} else {
						tipoNaturezaJuridica = pessoaJuridica.getNaturezaJuridica().getTipoNaturezaJuridica();
					}
						
//					if(pessoaJuridica.getCnaeSubClasse() != null && pessoaJuridica.getCnaeSubClasse().getId() <= 0){
//						disableCnaeSub = false;
//					}
				}
				
			} catch (Exception e1) {
				addMensagemErroAjax("CNPJ não encontrado na base da Receita", e.getComponent().getClientId());
				//e1.printStackTrace();
			}
		}
	}
	
	/**
	 * Inicializa os objetos para solicitação de Financiador do tipo Pessoa Juridica
	 */
	public void resetPessoaJuridica(){
		obj = new SolicitacaoFinanciador();
		obj.iniciarPessoaJuridica();
		if(tipoDocumento.getId() == TipoIdentificadorRegistrado.CNPJ){
			obj.getDadosPessoaJuridica().getPais().setId(Pais.PAIS_BRASIL);
			disableDados = true;
		}else{
			obj.getDadosPessoaJuridica().setPais(new Pais());
			disableDados = false;
		}
		solicitacaoPessoaJuridica = true;
	}
	
	/**
	 * Inicializa os objetos para solicitação de Financiador do tipo Pessoa Fisica
	 */
	public void resetPessoaFisica(){
		obj = new SolicitacaoFinanciador();
		obj.iniciarPessoaFisica();
		
		if(tipoDocumento.getId() == TipoIdentificadorRegistrado.CPF){
			obj.getDadosPessoaFisica().getPais().setId(Pais.PAIS_BRASIL);
			disableDados = true;
		}else{
			obj.getDadosPessoaFisica().setPais(new Pais());
			disableDados = false;
		}
		solicitacaoPessoaJuridica = false;
	}
	
	/**
	 * Responsável por inicializar a solicitação do cadastro de um financiador
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String iniciarSolicitacao() throws DAOException{
		checkTransacao(TRANSACAO, TRANSACAO_PRO_REITOR);
	
		for (SolicitacaoCoordenador sol : getDao(SolicitacaoCoordenadorDao.class).findDesativacao()) {
			System.out.println("numero: " + sol.getNumero());
			for (SolicitacaoAlteracaoCurso solcurso : sol.getSolicitacaoAlteracaoCurso()) {
				System.out.println(solcurso.getCurso().getPrograma().getCursos());
			}
		}
		
		if (!getDao(CalendarioEventoDao.class).existeCalendarioAtivoSolicitacoes(Evento.CADASTRO_FINANCIADORES)){
			addMensagemErro("Não existe um calendário ativo para a solicitação de financiadores.");
			return null;
		}
		iniciarOperacao();
		reset();
		
		tipoDocumento.setId(TipoIdentificadorRegistrado.CPF);
		resetPessoaFisica();
		
		consultador.reset();
			
		return redirect(SOLICITACAO);
	}
	
	/**
	 * Responsável por inicializar a solicitação do cadastro de um financiador
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String iniciarSolicitacaoJuridica() throws DAOException{
		checkTransacao(TRANSACAO, TRANSACAO_PRO_REITOR);
	
		for (SolicitacaoCoordenador sol : getDao(SolicitacaoCoordenadorDao.class).findDesativacao()) {
			System.out.println("numero: " + sol.getNumero());
			for (SolicitacaoAlteracaoCurso solcurso : sol.getSolicitacaoAlteracaoCurso()) {
				System.out.println(solcurso.getCurso().getPrograma().getCursos());
			}
		}
		
		if (!getDao(CalendarioEventoDao.class).existeCalendarioAtivoSolicitacoes(Evento.CADASTRO_FINANCIADORES)){
			addMensagemErro("Não existe um calendário ativo para a solicitação de financiadores.");
			return null;
		}
		iniciarOperacao();
		reset();
		
		tipoDocumento.setId(TipoIdentificadorRegistrado.CNPJ);
		
		resetPessoaJuridica();
		consultador.reset();
			
		return redirect(SOLICITACAO);
	}
	/**
	 * Recupera todos os Status Jurídicos
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getStatusJuridico() throws Exception{
		return toSelectItens(TipoStatusJuridico.tiposExibicao(), "id", "denominacao");
	}
	
	/**
	 * Recupera todos os países
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getPaises() throws DAOException, Exception{
		if(financiadorEstrangeiro){
			List<Pais> paises = getDao(PaisDao.class).findAllOrdenadoNome();
			paises.remove(getGenericDao().findByPrimaryKey(Pais.class, Pais.PAIS_BRASIL));
			return toSelectItens(paises, "id", "nmPais");
		}
		
		else{
			List<Pais> paises = new ArrayList<Pais>();
			
			if(solicitacaoPessoaJuridica){
				obj.getDadosPessoaJuridica().setPais(getGenericDao().findByPrimaryKey(Pais.class, Pais.PAIS_BRASIL));
				paises.add(obj.getDadosPessoaJuridica().getPais());
			} else {
				obj.getDadosPessoaFisica().setPais(getGenericDao().findByPrimaryKey(Pais.class, Pais.PAIS_BRASIL));
				paises.add(obj.getDadosPessoaFisica().getPais());
			}
			
			return toSelectItens(paises, "id", "nmPais");
		}
	}
	
	/**
	 * Retorna os Tipos de Documentos para Financiador Nacional
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getComboFinanciadorNacional() throws DAOException, Exception{
		List<SelectItem> itens  = new ArrayList<SelectItem>();
		
		if(solicitacaoPessoaJuridica)
			itens.add(new SelectItem(TipoIdentificadorRegistrado.CNPJ,"CNPJ"));
		else
			itens.add(new SelectItem(TipoIdentificadorRegistrado.CPF,"CPF"));
		
		return itens;
	}
	
	/**
	 * Retorna os Tipos de Documentos para Financiador Estrangeiro
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getComboFinanciadorEstrangeiro() throws DAOException, Exception{
		List<SelectItem> itens  = new ArrayList<SelectItem>();
		
		if(solicitacaoPessoaJuridica)
			itens.add(new SelectItem(TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL,"NÚMERO DE IDENTIFICAÇÃO GOVERNAMENTAL"));
		else
			itens.add(new SelectItem(TipoIdentificadorRegistrado.PASSAPORTE,"PASSAPORTE"));
		
		
		
		return itens;
	}
	
	/**
	 * Retorna a coleção de tipos de agência de financiamento ativos
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAllComboTipoAgenciaFinanciamento() throws DAOException, Exception{
		return toSelectItens( tipoAgenciaFomentoDao.findAllAtivos() , "id", "nomeTipoAgenciaFomento");	
	}
	
	/**
	 * Retorna a coleção de tipos de agência de financiamento ativose não estrangeira
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAllComboTipoAgenciaFinanciamentoNacional() throws DAOException, Exception{
		return toSelectItens( tipoAgenciaFomentoDao.findAllNacionaisAtivos() , "id", "nomeTipoAgenciaFomento");	
	}
	
	/**
	 * Retorna a coleção de tipos de agência de financiamento ativos e estrangeiros
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAllComboTipoAgenciaFinanciamentoEstrangeiro() throws DAOException, Exception{
		return toSelectItens( tipoAgenciaFomentoDao.findAllEstrangeirosAtivos() , "id", "nomeTipoAgenciaFomento");				
	}
	
	/**
	 * Responsável por solicitar o cadastro do financiador
	 * 
	 * @return
	 * @throws NegocioException 
	 * @throws DAOException 
	 */
	public String cadastrar() throws NegocioException, DAOException{
		try {
			checkTransacao(TRANSACAO, TRANSACAO_PRO_REITOR);
			obj.setFinanciadorEstrangeiro(financiadorEstrangeiro);

			//É setado um valor padrão.
			TipoAgenciaFomento tipoAg = new TipoAgenciaFomento();
			tipoAg.setId(TipoAgenciaFomento.ORGAO_FEDERAL);
			obj.setTipoAgenciaFomento(getGenericDao().findByPrimaryKey(tipoAg));
			
			if(solicitacaoPessoaJuridica){
				
				obj.getDadosPessoaJuridica().setDsIdentificadorRegistrado(obj.getDadosPessoaJuridica().getDsIdentificadorRegistrado().replace(".", "").replace("/", "").replace("-", ""));
				
				if(obj.isFinanciadorEstrangeiro()){
					obj.getDadosPessoaJuridica().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL));
				}else{					
					obj.getDadosPessoaJuridica().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.CNPJ));
				}				
				
				if(!validatePessoaJuridica())
					return null;
				
			} else {
				
				obj.getDadosPessoaFisica().setDsIdentificadorRegistrado(obj.getDadosPessoaFisica().getDsIdentificadorRegistrado().replace(".", "").replace("-", ""));
				
				if(obj.isFinanciadorEstrangeiro()){
					obj.getDadosPessoaFisica().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.PASSAPORTE));
				}else{
					obj.getDadosPessoaFisica().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.CPF));
				}
				
				if(!validatePessoaFisica())
					return null;
				
			}
			
			obj.setFinanciadorEstrangeiro(isFinanciadorEstrangeiro());
			
			if(isModuloCoordenadorPrograma()) {
				obj.getSolicitacao().setRelacionamento(getGenericDao().findByPrimaryKey(getUsuarioLogado().getRelacionamento()));
				obj.getSolicitacao().setProgramaInstituicaoEnsino((ProgramaInstituicaoEnsino) getUsuarioLogado().getProgramaIes());
			} else if(isModuloProReitor()) {
				RelacionamentoPessoa relPessoa = new RelacionamentoPessoa();
				relPessoa.setId(getUsuarioLogado().getProReitor().getId());
				obj.getSolicitacao().setRelacionamento(getGenericDao().findByPrimaryKey(relPessoa));
				obj.getSolicitacao().setProgramaInstituicaoEnsino(null);
			}
			
			obj.setUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
			
			processador.solicitar(obj);
			
			if(obj.getInteressados() != null && !obj.getInteressados().isEmpty())
				addMensagemInformacao("Já existe uma solicitação de cadastro para o financiador informado, " +
						"porém sua solicitação foi enviada e será contabilizada pela CAPES.");
			else
				addMensagemInformacao("A solicitação de cadastro de financiador foi enviada com sucesso.");

			finalizarOperacao();

			return gerarComprovante();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}catch(Exception e){
			if(e.getMessage() != null){
				if( e.getMessage().contains("CPF")){
					addMensagemErro("CPF Inválido");
				}else if(e.getMessage().contains("CNPJ")){
					addMensagemErro("CNPJ Inválido");
				} else {
					throw e;
				}
			}else{
				throw e;
			}
			
		}
		return null;
	}
	
	/**
	 * Verifica se os campos obrigatórios para Pessoa Juridica foram preenchidos
	 * 
	 * @return
	 */
	public boolean validatePessoaJuridica(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getDadosPessoaJuridica().getDsIdentificadorRegistrado(), getDocumento(), lista);
		ValidatorUtil.validateRequired(obj.getDadosPessoaJuridica().getNomePessoa(), "Financiador", lista);
		ValidatorUtil.validateRequired(obj.getDadosPessoaJuridica().getStatusJuridico(), "Status Jurídico", lista);
		ValidatorUtil.validateRequired(obj.getDadosPessoaJuridica().getPais(), "País", lista);
		ValidatorUtil.validateRequired(obj.getDadosPessoaJuridica().getDsEnderecoEletronico(), "Endereço Eletrônico", lista);
		ValidatorUtil.validateRequired(obj.getDescricao(), "Justificativa", lista);
		ValidatorUtil.validateRequired(getTipoNaturezaJuridica().getId(), "Tipo Natureza Jurídica", lista);
		ValidatorUtil.validateRequired(obj.getDadosPessoaJuridica().getNaturezaJuridica().getId(), "Natureza Jurídica", lista);
		
		ValidatorUtil.validateUrl(obj.getDadosPessoaJuridica().getDsEnderecoEletronico(), lista);
		if (!financiadorEstrangeiro)
			ValidatorUtil.validateCNPJ(obj.getDadosPessoaJuridica().getDsIdentificadorRegistrado(), lista);

		ValidatorUtil.validateMaxCaracteres(obj.getDadosPessoaJuridica().getNomePessoa(), 255, "Financiador", lista);
		ValidatorUtil.validateMaxCaracteres(obj.getDadosPessoaJuridica().getDsEnderecoEletronico(), 100, "Endereço Eletrônico", lista);
		ValidatorUtil.validateMaxCaracteres(obj.getDescricao(), 4000, "Justificativa", lista);
		
		confirm.validate(lista);
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		
		return false;
	}
	
	/**
	 * Verifica se os campos obrigatórios para Pessoa Fisica foram preenchidos
	 *  
	 * @return
	 */
	public boolean validatePessoaFisica(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getDadosPessoaFisica().getDsIdentificadorRegistrado(), getDocumento(), lista);
		ValidatorUtil.validateRequired(obj.getDadosPessoaFisica().getNomePessoa(), "Financiador", lista);
		ValidatorUtil.validateCampoDate(obj.getDadosPessoaFisica().getDataNascimento(), "Data de Nascimento", lista);
		ValidatorUtil.validaDataMaiorDataAtual(obj.getDadosPessoaFisica().getDataNascimento(), "Data de Nascimento", lista);
		
		
		ValidatorUtil.validateRequired(obj.getDadosPessoaFisica().getGenero(), "Sexo", lista);
		ValidatorUtil.validateRequired(obj.getDadosPessoaFisica().getEmail(), "E-mail", lista);
		ValidatorUtil.validateRequired(obj.getDadosPessoaFisica().getPais(), "País", lista);
		
		ValidatorUtil.validateRequired(obj.getDescricao(), "Justificativa", lista);
		
		ValidatorUtil.validateEmail(obj.getDadosPessoaFisica().getEmail(), lista);
		
		if (!financiadorEstrangeiro)
			ValidatorUtil.validateCPF(obj.getDadosPessoaFisica().getDsIdentificadorRegistrado(), lista);
		
		ValidatorUtil.validateMaxCaracteres(obj.getDadosPessoaFisica().getNomePessoa(), 255, "Financiador", lista);
		ValidatorUtil.validateMaxCaracteres(obj.getDescricao(), 4000, "Justificativa", lista);
		
		confirm.validate(lista);
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		
		return false;
	}
	
	/**
	 * Responsável por gerar o comprovante da solicitação
	 * 
	 * @return
	 * @throws DAOException 
	 */
	private String gerarComprovante() throws DAOException{
		if(isModuloCoordenadorPrograma()) {
			obj.getSolicitacao().setIes(getUsuarioLogado().getProgramaIes().getInstituicaoEnsino());
			obj.getSolicitacao().setPrograma((Programa) getUsuarioLogado().getPrograma());
		} else if(isModuloProReitor()) {
			obj.getSolicitacao().setIes(getUsuarioLogado().getProReitor().getIesAtual());
		}
		
		
		
		obj.getTipoAgenciaFomento().setNomeTipoAgenciaFomento(getGenericDao().findByPrimaryKey(obj.getTipoAgenciaFomento()).getNomeTipoAgenciaFomento());
		
		if (solicitacaoPessoaJuridica) {
			obj.getDadosPessoaJuridica().setPais(getGenericDao().findByPrimaryKey(Pais.class, obj.getDadosPessoaJuridica().getPais().getId()));
			
			if(!ValidatorUtil.isEmpty(obj.getDadosPessoaJuridica().getNaturezaJuridica())) {
				obj.getDadosPessoaJuridica().setNaturezaJuridica(getGenericDao().findByPrimaryKey(NaturezaJuridica.class, obj.getDadosPessoaJuridica().getNaturezaJuridica().getId()));
			}
			
		
		}else{
			obj.getDadosPessoaFisica().setPais(getGenericDao().findByPrimaryKey(Pais.class, obj.getDadosPessoaFisica().getPais().getId()));
		}
		
		return redirect(COMPROVANTE);
	}
	
	@Override
	public String iniciarConsulta() throws ArqException {
		checkTransacao(TRANSACAO, TRANSACAO_PRO_REITOR);
		
		reset();
		resetPessoaFisica();
		
		consultador.reset();
		consultador.setConsultador(this);
		
		consultador.setRenderedIes(false);
		consultador.setCheckIes(true);
		
				
		if(isModuloCoordenadorPrograma()) { 
			consultador.setIes(getUsuarioLogado().getProgramaIes().getInstituicaoEnsino());
		} else if(isModuloProReitor()) {
			consultador.setIes(getUsuarioLogado().getProReitor().getIesAtual());
			consultador.setCheckIes(true);
		}
		
		
		consultador.setRenderedPrograma(false);
		consultador.setCheckPrograma(true);
		
		if(isModuloCoordenadorPrograma()) {
			consultador.setPrograma((Programa) getUsuarioLogado().getPrograma());
		} else if(isModuloProReitor()) {
			consultador.setCheckPrograma(false);
		}
		
		consultador.setCheckTipo(true);
		consultador.setTipo(TipoSolicitacao.CADASTRO_FINANCIADOR);
		consultador.setDisabledTipo(true);
		consultador.setTipoFinanciador(Pessoa.TIPO_FISICA);
		
		return consultador.redirectConsulta();
	}
	
	/**
	 * Método responsável por iniciar a consulta referente a pessoa jurídica
	 * 
	 * @return
	 * @throws ArqException
	 */
	public String iniciarConsultaJuridica() throws ArqException {
		checkTransacao(TRANSACAO, TRANSACAO_PRO_REITOR);
		
		reset();
		resetPessoaJuridica();
		
		consultador.reset();
		consultador.setConsultador(this);
		
		consultador.setRenderedIes(false);
		consultador.setCheckIes(true);
		
		if(isModuloCoordenadorPrograma()) { 
			consultador.setIes(getUsuarioLogado().getProgramaIes().getInstituicaoEnsino());
		} else if(isModuloProReitor()) {
			consultador.setIes(getUsuarioLogado().getProReitor().getIesAtual());
			consultador.setCheckIes(true);
		}
		
		consultador.setRenderedPrograma(false);
		consultador.setCheckPrograma(true);
		
		if(isModuloCoordenadorPrograma()) {
			consultador.setPrograma((Programa) getUsuarioLogado().getPrograma());
		} else if(isModuloProReitor()) {
			consultador.setCheckPrograma(false);
		}
		
		consultador.setCheckTipo(true);
		consultador.setTipo(TipoSolicitacao.CADASTRO_FINANCIADOR);
		consultador.setDisabledTipo(true);
		consultador.setTipoFinanciador(Pessoa.TIPO_JURIDICA);
		
		return consultador.redirectConsulta();
	}

	@Override
	public void setSolicitacaoSelecionada(SolicitacaoCoordenador solicitacao) {
		obj = new SolicitacaoFinanciador();
		obj.setSolicitacao(solicitacao);
	}

	@Override
	public String finalizarConsulta() throws ArqException {
		checkTransacao(TRANSACAO, TRANSACAO_PRO_REITOR);
		
		iniciarOperacao();
		
		SolicitacaoCoordenador solCoord = obj.getSolicitacao();
		
		obj = dao.findByExactField(SolicitacaoFinanciador.class, "solicitacao.id", solCoord.getId());
		
		obj.setDadosPessoaFisica(dao.findByPrimaryKey(SolAgenciaFomentoPF.class, obj.getId()));
		obj.setDadosPessoaJuridica(dao.findByPrimaryKey(SolAgenciaFomentoPJ.class, obj.getId()));
		
		obj.setSolicitacao(solCoord);
		
		obj.setStatus(solCoord.getStatus());
		
		if(isTipoPessoaJuridica()) {
			consultaPessoaJuridica();
		} else {
			consultaPessoaFisica();
		}
		
		obj.setInteressados(dao.findInteressados(obj.getSolicitacao().getId(),TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA));
		obj.getSolicitacao().setHistoricoSolicitacao(dao.findHistoricoSolicitacao(obj.getSolicitacao().getId()));
		obj.setUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
			
		return redirect(SOLICITACAO);
	}
	
	/**
	 * Método responsável pela consulta referente a pessoa jurídica
	 * 
	 * @throws DAOException
	 */
	private void consultaPessoaJuridica() throws DAOException{
		
		solicitacaoPessoaJuridica = true;
		
		obj.setDadosPessoaJuridica(getGenericDao().findByPrimaryKey(SolAgenciaFomentoPJ.class, obj.getId()));
		
		setFinanciadorEstrangeiro(obj.getDadosPessoaJuridica().getTipoIdentificadorRegistrado().getId() == TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL);
				
		if(obj.getDadosPessoaJuridica().getNaturezaJuridica() != null){
			tipoNaturezaJuridica = obj.getDadosPessoaJuridica().getNaturezaJuridica().getTipoNaturezaJuridica();
		} else {
			obj.getDadosPessoaJuridica().setNaturezaJuridica(new NaturezaJuridica());
			obj.getDadosPessoaJuridica().getNaturezaJuridica().setTipoNaturezaJuridica(new TipoNaturezaJuridica());
			tipoNaturezaJuridica = new TipoNaturezaJuridica();
		}
	}
	
	/**
	 * Método responsável pela consulta referente a pessoa física
	 * 
	 * @throws DAOException
	 */
	private void consultaPessoaFisica() throws DAOException{

		solicitacaoPessoaJuridica = false;
		
		obj.setDadosPessoaFisica(getGenericDao().findByPrimaryKey(SolAgenciaFomentoPF.class, obj.getId()));
		
		obj.setFinanciadorEstrangeiro(obj.getDadosPessoaFisica().getTipoIdentificadorRegistrado().getId() == TipoIdentificadorRegistrado.PASSAPORTE);
		financiadorEstrangeiro = obj.isFinanciadorEstrangeiro();
				
	}
	
	/**
	 * Responsável por cancelar a operação de solicitação de cadastro
	 */
	public String cancelar(){
		reset();
		finalizarOperacao();
		return INDEX;
	}
	
	/**
	 * Responsável por reenviar uma solicitação de cadastro de financiador
	 * 
	 * @return
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public String reEnviar() throws NegocioException, DAOException{
		try {
			checkTransacao(TRANSACAO, TRANSACAO_PRO_REITOR);

			if(solicitacaoPessoaJuridica){
				if(!validatePessoaJuridica())
					return null;
			} else {
				if(!validatePessoaFisica())
					return null;
			}
			
			if(isModuloCoordenadorPrograma()) {
				obj.getSolicitacao().setRelacionamento(getUsuarioLogado().getRelacionamento());
				obj.getSolicitacao().setProgramaInstituicaoEnsino((ProgramaInstituicaoEnsino) getUsuarioLogado().getProgramaIes());
			} else if(isModuloProReitor()) {
				obj.getSolicitacao().setRelacionamento((RelacionamentoPessoa) getUsuarioLogado().getProReitor());
				obj.getSolicitacao().setProgramaInstituicaoEnsino(null);
			}
			
			obj.setUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
			obj.setTipoPessoaJuridica(solicitacaoPessoaJuridica);
			processador.reEnviar(obj);
			
			addMensagemInformacao("A solicitação de cadastro de financiador foi enviada com sucesso.");

			finalizarOperacao();

			return gerarComprovante();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Indica quando é possível enviar uma solicitação de cadastro de financiador
	 * 
	 * @return
	 */
	public boolean isPermiteEnviar(){
		if(consultador.isView())
			return false;
		else if(isAlterar() && obj.getSolicitacao().isBotaoRetornado()){
			return true;
		}
		else if(!isAlterar() && obj.getSolicitacao().getStatus() == null)
			return true;
		else
			return false;
	}
	
	/**
	 * Inicializa os campos do formulario de acordo com o tipo de financiador selecionado
	 * 
	 * @param e
	 */
	public void atualizarTipoPessoa(AjaxBehaviorEvent e){
		if(tipoDocumento.getId() == TipoIdentificadorRegistrado.CPF || tipoDocumento.getId() == TipoIdentificadorRegistrado.PASSAPORTE){
			resetPessoaFisica();
		} else {
			resetPessoaJuridica();
		}
	}
	
	/**
	 * Reiniciar os campos do formulario para solicitação para financiador do tipo Pessoa Juridica
	 * 
	 * @param e
	 */
	public void limparTipoPessoa(AjaxBehaviorEvent e){
		if(solicitacaoPessoaJuridica){
			if (financiadorEstrangeiro)
				tipoDocumento.setId(TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL);
			else
				tipoDocumento.setId(TipoIdentificadorRegistrado.CNPJ);
			resetPessoaJuridica();
		}else{
			
			if(financiadorEstrangeiro)
				tipoDocumento.setId(TipoIdentificadorRegistrado.PASSAPORTE);
			else
				tipoDocumento.setId(TipoIdentificadorRegistrado.CPF);
			resetPessoaFisica();
		}
	}
	
	/**
	 * Retorna o nome do tipo de documento utilizado
	 * 
	 * @return
	 */
	public String getDocumento(){
		if(isTipoPessoaJuridica())
			return obj.getDadosPessoaJuridica().getTipoIdentificadorRegistrado().getDescricao();
		else
			return obj.getDadosPessoaFisica().getTipoIdentificadorRegistrado().getDescricao();
	}
	
	/**
	 * Verifica se a solicitação é para pessoa juridica
	 * 
	 * @return
	 */
	public boolean isTipoPessoaJuridica(){
		
		return obj.getDadosPessoaJuridica() != null;
	}

	/**
	 * Verifica se é financiador estrangeiro
	 * 
	 * @return
	 */
	public boolean isFinanciadorEstrangeiro() {
		return financiadorEstrangeiro;
	}

	public void setFinanciadorEstrangeiro(boolean financiadorEstrangeiro) {
		this.financiadorEstrangeiro = financiadorEstrangeiro;
	}

	public TipoNaturezaJuridica getTipoNaturezaJuridica() {
		return tipoNaturezaJuridica;
	}

	public void setTipoNaturezaJuridica(TipoNaturezaJuridica tipoNaturezaJuridica) {
		this.tipoNaturezaJuridica = tipoNaturezaJuridica;
	}

	public boolean isSolicitacaoPessoaJuridica() {
		return solicitacaoPessoaJuridica;
	}

	public void setSolicitacaoPessoaJuridica(boolean solicitacaoPessoaJuridica) {
		this.solicitacaoPessoaJuridica = solicitacaoPessoaJuridica;
	}

	public TipoIdentificadorRegistrado getTipoDocumento() {
		return tipoDocumento;
	}

	public void setTipoDocumento(TipoIdentificadorRegistrado tipoDocumento) {
		this.tipoDocumento = tipoDocumento;
	}

	/**
	 * Retorna todas as classes CNAE
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAllCNAEClasse() throws DAOException, Exception{
		return toSelectItens(getDao(CNAEDao.class).findAllProjetado(), "id", "nmClasseCNAE");
	}
	
	/**
	 * Recupera todos os tipos de Natureza Jurídica para retornar no combo
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAllComboTipoNaturezaJuridica() throws DAOException, Exception{
		return toSelectItens(getGenericDao().findAll(TipoNaturezaJuridica.class), "id", "nmTipoNaturezaJuridica");
	}
	
	/**
	 * Recupera todas as Naturezas Jurídicas para retornar no combo
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAllComboNaturezaJuridica() throws DAOException, Exception{
		if(!isEmpty(tipoNaturezaJuridica))
			return toSelectItens(getGenericDao().findByField(NaturezaJuridica.class, "tipoNaturezaJuridica.id", tipoNaturezaJuridica.getId()), "id", "nmNaturezaJuridica");
		return null;
	}
	
	
	public boolean isDisableCnaeSub() {
		return disableCnaeSub;
	}

	public void setDisableCnaeSub(boolean disableCnaeSub) {
		this.disableCnaeSub = disableCnaeSub;
	}

	public boolean isDisableDados() {
		return disableDados;
	}

	public void setDisableDados(boolean disableDados) {
		this.disableDados = disableDados;
	}

	@Override
	public String visualizacao() throws ArqException {
		// TODO Auto-generated method stub
		return null;
	}
	
}
