package br.gov.capes.sucupira.gestaoppg.solicitacoes.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.ejb.EJB;
import javax.ejb.EJBException;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.cadastropessoas.exceptions.FalhaDeValidacao;
import br.gov.capes.cadastropessoas.exceptions.FalhaDominio;
import br.gov.capes.corporativo.dao.CNAEDao;
import br.gov.capes.corporativo.dao.PaisDao;
import br.gov.capes.corporativo.dominio.CNAEClasse;
import br.gov.capes.corporativo.dominio.CNAESubClasse;
import br.gov.capes.corporativo.dominio.NaturezaJuridica;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoNaturezaJuridica;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoStatusJuridico;
import br.gov.capes.corporativo.service.ServicoPessoa;
import br.gov.capes.corporativo_pre.dao.CorreioEletronicoPreDao;
import br.gov.capes.corporativo_pre.dominio.EnderecoUrlPre;
import br.gov.capes.corporativo_pre.dominio.PessoaFisicaPre;
import br.gov.capes.corporativo_pre.dominio.PessoaJuridicaPre;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.InteressadoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.SolAgenciaFomentoPF;
import br.gov.capes.sucupira.gestaoppg.dominio.SolAgenciaFomentoPJ;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoFinanciador;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoFinanciadorDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio.ProcessadorSolicitacaoFinanciador;
import br.gov.capes.sucupira.gestaoppg.util.HomologarSolicitacaoFinanciadorUtil;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

/**
 * Responsável por realizar a homologação de uma solicitação de cadastro de financiador.
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class HomologarFinanciadorMBean extends SucupiraMBean<SolicitacaoFinanciador> implements ConsultadorSolicitacaoCoordenador{
	
	private static final long serialVersionUID = 3890537020713258540L;

	private final static String TRANSACAO = "gestaoppg.homologacoes.financiador";
	private final static String TRANSACAO_PRO_REITOR = "portais.proReitor.homologarFinanciador";
	private final static String TRANSACAO_LISTAGEM = "gestaoppg_homologacoes_financiador_listar";
	
	private final static String HOMOLOGACAO = "/portais/ies/financiador/formHomologar";
	private final static String VISUALIZACAO = "/portais/ies/financiador/viewSolicitacaoFinanciador";
	
	private final static String COMPROVANTE = "/portais/ies/financiador/comprovanteHomologacao";
	
	private final static int OPERACAO_HOMOLOGAR = 1;
	
	private final static int OPERACAO_RECUSAR = 2;
	
	private final static int OPERACAO_RETORNAR = 3;
	
	/** Valida as informações de CPF/Senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/** Responsável pelas consultas referente as solicitações de cadastro do Financiador */
	@Inject
	private SolicitacaoFinanciadorDao dao;
	
	/** Responsável pelas consultas referentes ao programa de pós-graduação */
	@Inject
	private ProgramaDao programaDao;
	
	/** Responsável pela gerência de pessoas */
	@Inject
	private ServicoPessoa servicoPessoa;
	
	/** Realiza as validações de regra de negócio referentes as solicitações de cadastro do 
	 * Financiador */
	@EJB
	private ProcessadorSolicitacaoFinanciador processador;
	
	/** Responsável pela consulta geral de solicitações referente ao Financiador */
	@Inject
	private ConsultadorSolicitacaoMBean consultador;
	
	// Dados de pessoa física e jurídica recuperados da receita
	private PessoaFisica pessoaFisicaReceita;
	private PessoaJuridica pessoaJuridicaReceita;
	
	// Dados de pessoa física e jurídica solicitados pelo coordenador
	private SolAgenciaFomentoPF dadosPessoaFisicaSolicitacao;
	private SolAgenciaFomentoPJ dadosPessoaJuridicaSolicitacao;
	
	private TipoNaturezaJuridica tipoNaturezaJuridica;
		
	private boolean semClasse;
	
	private boolean visualizar;
	

	/**
	 * Construtor padrão
	 */
	public HomologarFinanciadorMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		obj = new SolicitacaoFinanciador();
		
		pessoaFisicaReceita = new PessoaFisica();
		pessoaJuridicaReceita = new PessoaJuridica();
		dadosPessoaFisicaSolicitacao = new SolAgenciaFomentoPF();
		dadosPessoaJuridicaSolicitacao = new SolAgenciaFomentoPJ();
		tipoNaturezaJuridica = new TipoNaturezaJuridica();
		
		semClasse = false;
	}
	
	/**
	 * Retorna a quantidade de solicitações pendentes de homomologação pela CAPES
	 * 
	 * @return
	 */
	public long getHomologacoesCapes(){
		return getDao(SolicitacaoCoordenadorDao.class).qtdSolicitacoesPendentesHomologacaoCapes(TipoSolicitacao.CADASTRO_FINANCIADOR);
	}
	
	/**
	 * Retorna a quantidade de solicitações pendentes de homologação pelo Pró-reitor
	 */
	public long getHomologacoesProReitor(){
		return getDao(SolicitacaoCoordenadorDao.class).qtdSolicitacoesPendentesHomologacaoProReitor(TipoSolicitacao.CADASTRO_FINANCIADOR, getUsuarioLogado().getProReitor().getInstituicoes());
	}
	
	@Override
	public String iniciarConsulta() throws Exception {
		checkTransacao(TRANSACAO, TRANSACAO_PRO_REITOR, TRANSACAO_LISTAGEM);
		
		reset();
		
		consultador.reset();
		consultador.setConsultador(this);
		
		consultador.verificaHomologacao();
		
		if(consultador.isHomologacao()){
			consultador.setRenderedSituacao(false);
			consultador.setCheckSituacao(true);
		}
		
		if(isModuloProReitor()){
			consultador.setRenderedIes(true);

			if(getUsuarioLogado().getProReitor().getInstituicoes().size() == 1){
				consultador.setIes(getUsuarioLogado().getIes());
				consultador.setCheckIes(true);
				consultador.setDisabledIes(true);
			} else {
				consultador.setInstituicoesEnsino(getUsuarioLogado().getProReitor().getInstituicoes());
				consultador.setCheckIes(false);
				consultador.setDisabledIes(false);
			}
			
			try{			
				consultador.setProgramas( toSelectItens(programaDao.findByIES(getUsuarioLogado().getIes().getId())      , "id", "descricao") );
			} catch(Exception e) {
				throw new DAOException(e);
			}			
			if(consultador.isHomologacao())
				consultador.setSituacao(StatusSolicitacao.ENVIADA);
		}else if(isModuloGestaoPPG()){
			if(consultador.isHomologacao())
				consultador.setSituacao(StatusSolicitacao.AUTORIZADA);
		}
		
		consultador.setCheckTipo(true);
		consultador.setTipo(TipoSolicitacao.CADASTRO_FINANCIADOR);
		consultador.setDisabledTipo(true);
		
		if(consultador.isHomologacao())
			return consultador.consultar();
		else
			return consultador.redirectConsulta();
	}

	@Override
	public void setSolicitacaoSelecionada(SolicitacaoCoordenador solicitacao) {
		obj = new SolicitacaoFinanciador();
		obj.setSolicitacao(solicitacao);
	}

	@Override
	public String finalizarConsulta() throws ArqException {
		checkTransacao(TRANSACAO, TRANSACAO_PRO_REITOR, TRANSACAO_LISTAGEM);
		
		if (isApenasVisualizar())
			return visualizacao();
		
		iniciarOperacao();
		
		SolicitacaoCoordenador solCoord = obj.getSolicitacao();
		
		obj = dao.findByExactField(SolicitacaoFinanciador.class, "solicitacao.id", solCoord.getId());
		
		dadosPessoaFisicaSolicitacao = dao.findByPrimaryKey(SolAgenciaFomentoPF.class, obj.getId());
		dadosPessoaJuridicaSolicitacao = dao.findByPrimaryKey(SolAgenciaFomentoPJ.class, obj.getId());
		
		if (dadosPessoaFisicaSolicitacao == null && dadosPessoaJuridicaSolicitacao == null) {
			addMensagemErro("Não foi possível acessar a solicitação selecionada, pois há dados associados à pessoa do financiador que não foram informados.");
			return null;
		}
		
		pessoaJuridicaReceita = new PessoaJuridica();
		pessoaFisicaReceita = new PessoaFisica();
		
		try {
			if (dadosPessoaJuridicaSolicitacao != null) {
				servicoPessoa.carregarPessoaJuridica(dadosPessoaJuridicaSolicitacao.getDsIdentificadorRegistrado(), pessoaJuridicaReceita, getUsuarioLogado().getLogin());
			} else if (dadosPessoaFisicaSolicitacao != null) {
				servicoPessoa.carregarPessoaFisica(dadosPessoaFisicaSolicitacao.getDsIdentificadorRegistrado(), pessoaFisicaReceita, getUsuarioLogado().getLogin());
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		if (dadosPessoaJuridicaSolicitacao != null) {
			obj.setDadosPessoaJuridica(HomologarSolicitacaoFinanciadorUtil.compararDadosPessoaJuridica(dadosPessoaJuridicaSolicitacao, pessoaJuridicaReceita, dao.findByPrimaryKey(SolAgenciaFomentoPJ.class, obj.getId())));
			copiarTipoNatureza(tipoNaturezaJuridica, obj.getDadosPessoaJuridica().getNaturezaJuridica().getTipoNaturezaJuridica());
		}else if (dadosPessoaFisicaSolicitacao != null) {
			obj.setDadosPessoaFisica(HomologarSolicitacaoFinanciadorUtil.compararDadosPessoaFisica(dadosPessoaFisicaSolicitacao, pessoaFisicaReceita, dao.findByPrimaryKey(SolAgenciaFomentoPF.class, obj.getId())));
		}
		
		if (solCoord.getDescricao() == null && obj.getSolicitacao().getDescricao() != null)
			solCoord.setDescricao(obj.getSolicitacao().getDescricao());

		obj.setStatus(solCoord.getStatus());
		obj.setSolicitacao(solCoord);		
				
		obj.setProgramasInteressados(dao.findInteressados(solCoord.getId(), TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA));
		obj.setInstituicoesInteressadas(dao.findInteressados(solCoord.getId(), TipoPapelPessoa.TIPO_PAPEL_PRO_REITOR));
		obj.setInteressados(new ArrayList<InteressadoSolicitacao>());
		obj.getInteressados().addAll(obj.getProgramasInteressados());
		obj.getInteressados().addAll(obj.getInstituicoesInteressadas());		
		
		obj.getSolicitacao().setHistoricoSolicitacao(dao.findHistoricoSolicitacao(obj.getSolicitacao().getId()));
		obj.setUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		
		
		obj.setTipoPessoaJuridica(isTipoPessoaJuridica());
		
		if(obj.getSolicitacao().getRelacionamento().getSubPapel().getTipoPapel().isCoordenadorPrograma()) {
			obj.getPrograma().setCoordenadorPrograma(
					getDao(CoordenadorProgramaDao.class).findCoordenadorVigenteByProgramaIes(
							obj.getPrograma().getId(), obj.getIes().getId()));
		}
		
		if(isTipoPessoaJuridica()){
			
			if( obj.getDadosPessoaJuridica().getNaturezaJuridica() == null ) {
				obj.getDadosPessoaJuridica().setNaturezaJuridica(new NaturezaJuridica());
			} 
			
			if(obj.getDadosPessoaJuridica().getNaturezaJuridica().getTipoNaturezaJuridica() == null) {
				obj.getDadosPessoaJuridica().getNaturezaJuridica().setTipoNaturezaJuridica(new TipoNaturezaJuridica());
			}
			
			
			if(obj.getDadosPessoaJuridica().getCnaeClasse() == null){
				obj.getDadosPessoaJuridica().setCnaeClasse(new CNAEClasse());
				obj.getDadosPessoaJuridica().setCnaeSubClasse(new CNAESubClasse());
				semClasse = true;
			}
		}
		
		return redirect(HOMOLOGACAO);
	}
		
	/**
	 * Responsável em realizar a homologação do cadastro de financiador
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String homologar() throws Exception{
		try {
			checkTransacao(TRANSACAO, TRANSACAO_PRO_REITOR);
			
			if(!validate())
				return null;
			
			obj.setTipoPessoaJuridica(isTipoPessoaJuridica());
			obj.getSolicitacao().setRelacionamento(getGenericDao().findByPrimaryKey(obj.getSolicitacao().getRelacionamento()));
			
			if(isTipoPessoaJuridica()) {
				if( ! ValidatorUtil.isEmpty(obj.getDadosPessoaJuridica().getCnaeClasse())) {
					obj.getDadosPessoaJuridica().setCnaeClasse(getGenericDao().findByPrimaryKey(obj.getDadosPessoaJuridica().getCnaeClasse()));
				}
				
				if( ! ValidatorUtil.isEmpty(obj.getDadosPessoaJuridica().getCnaeSubClasse())) {
					obj.getDadosPessoaJuridica().setCnaeSubClasse(getGenericDao().findByPrimaryKey(obj.getDadosPessoaJuridica().getCnaeSubClasse()));
				}
				
				obj.getDadosPessoaJuridica().getNaturezaJuridica().setTipoNaturezaJuridica(getGenericDao().findByPrimaryKey(obj.getDadosPessoaJuridica().getNaturezaJuridica().getTipoNaturezaJuridica()));
				obj.getDadosPessoaJuridica().setNaturezaJuridica(getGenericDao().findByPrimaryKey(obj.getDadosPessoaJuridica().getNaturezaJuridica()));
			}
			
			if(getUsuarioLogado().isUsuarioInGrupo(Grupo.PRO_REITOR) && isModuloProReitor()){
				processador.autorizar(obj);
				addMensagemInformacao("A solicitação de cadastro do financiador foi autorizada e enviada com sucesso.");
			}
			else{
				if(!validateHomologacao())
					return null;
				
				processador.homologar(obj);
				addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Financiador");
			}
			
			finalizarOperacao();
			
			return gerarComprovante();
		} 
		catch (EJBException e) {
			throw new NegocioException(((EJBException) e).getCausedByException().getMessage().replace('[', ' ').replace(']', ' ').replaceAll("mensagem=", " "));
		}
		
		catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
		catch (Exception e){
			String msg = null;
			if (e instanceof FalhaDominio)
				msg = "Não é possível realizar o cadastro do financiador com os dados informados.";
			else if (e instanceof FalhaDeValidacao)
				msg = "Alguns dados da pessoa estão inconsistentes.";
			else
				msg = "Erro ao cadastrar financiador.";
			
			e.printStackTrace();
			throw new NegocioException(msg,e.getCause());
		}
		
	}
	
	/**
	 * Responsável por retornar uma solicitação de cadastro do financiador
	 * 
	 * @return
	 * @throws NegocioException 
	 */
	public String retornar() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO, TRANSACAO_PRO_REITOR);
		
		if(!validate())
			return null;

		obj.getSolicitacao().setRelacionamento(getGenericDao().findByPrimaryKey(obj.getSolicitacao().getRelacionamento()));
		
		if(isTipoPessoaJuridica()) {
			obj.getDadosPessoaJuridica().setNaturezaJuridica(getGenericDao().findByPrimaryKey(obj.getDadosPessoaJuridica().getNaturezaJuridica()));
			obj.getDadosPessoaJuridica().setPais(getGenericDao().findByPrimaryKey(Pais.class, obj.getDadosPessoaJuridica().getPais().getId()));
		}
		
		processador.retornar(obj);
		
		if(isTipoPessoaJuridica()) {
			if( ! ValidatorUtil.isEmpty(obj.getDadosPessoaJuridica().getCnaeClasse())) {
				obj.getDadosPessoaJuridica().setCnaeClasse(getGenericDao().findByPrimaryKey(obj.getDadosPessoaJuridica().getCnaeClasse()));
			}
			
			if( ! ValidatorUtil.isEmpty(obj.getDadosPessoaJuridica().getCnaeSubClasse())) {
				obj.getDadosPessoaJuridica().setCnaeSubClasse(getGenericDao().findByPrimaryKey(obj.getDadosPessoaJuridica().getCnaeSubClasse()));
			}
		}

		addMensagemInformacao("A solicitação de cadastro do financiador foi retornada com sucesso.");

		finalizarOperacao();

		return gerarComprovante();
	}
	
	/**
	 * Responsável por recusar uma solicitação de cadastro do financiador
	 * 
	 * @return
	 */
	public String recusar() throws NegocioException, DAOException{
		checkTransacao(TRANSACAO, TRANSACAO_PRO_REITOR);
		
		if(!validate())
			return null;

		obj.getSolicitacao().setRelacionamento(getGenericDao().findByPrimaryKey(obj.getSolicitacao().getRelacionamento()));
		
		if(isTipoPessoaJuridica()) {
			obj.getDadosPessoaJuridica().setNaturezaJuridica(getGenericDao().findByPrimaryKey(obj.getDadosPessoaJuridica().getNaturezaJuridica()));
		}
		
		processador.recusar(obj);
		
		if(isTipoPessoaJuridica()) {
			if( ! ValidatorUtil.isEmpty(obj.getDadosPessoaJuridica().getCnaeClasse())) {
				obj.getDadosPessoaJuridica().setCnaeClasse(getGenericDao().findByPrimaryKey(obj.getDadosPessoaJuridica().getCnaeClasse()));
			}
			
			if( ! ValidatorUtil.isEmpty(obj.getDadosPessoaJuridica().getCnaeSubClasse())) {
				obj.getDadosPessoaJuridica().setCnaeSubClasse(getGenericDao().findByPrimaryKey(obj.getDadosPessoaJuridica().getCnaeSubClasse()));
			}
		}

		addMensagemInformacao("A solicitação de cadastro do financiador foi recusada com sucesso.");

		finalizarOperacao();

		return gerarComprovante();
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		if(!isModuloGestaoPPG()) {
			ValidatorUtil.validateRequired(obj.getSolicitacao().getObservacao(), "Descrição", lista);
			
			if (isTipoPessoaJuridica()) {
				ValidatorUtil.validateRequired(obj.getDadosPessoaJuridica().getNaturezaJuridica(), "Natureza Jurídica", lista);
				ValidatorUtil.validateRequired(obj.getDadosPessoaJuridica().getNaturezaJuridica().getTipoNaturezaJuridica(), "Natureza Jurídica", lista);
			}
		}
		
		if(!ValidatorUtil.isEmpty(obj.getSolicitacao().getObservacao()))
			ValidatorUtil.validateMaxCaracteres(obj.getSolicitacao().getObservacao(), 4000, "Descrição", lista);
		
		confirm.validate(lista);
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		else 
			return false;
	}
	
	/**
	 * Responsável por verificar se a homologação pode ser efetuada
	 * 
	 * @return
	 */
	public boolean validateHomologacao(){
		ListaMensagens lista = new ListaMensagens();
		
		if (obj.isTipoPessoaJuridica()) {
		
			validatePessoaJuridica();
			
			if (obj.getDadosPessoaJuridica().isEstrangeiro()){
				ValidatorUtil.validateRequired(obj.getDadosPessoaJuridica().getCnaeClasse(), "Classe CNAE", lista);		
				ValidatorUtil.validateRequired(obj.getDadosPessoaJuridica().getCnaeSubClasse(), "Subclasse CNAE", lista);
			}
		} else {
			validatePessoaFisica();
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	public boolean validatePessoaJuridica(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getDadosPessoaJuridica().getDsIdentificadorRegistrado(), getDocumento(), lista);
		ValidatorUtil.validateRequired(obj.getDadosPessoaJuridica().getNomePessoa(), "Financiador", lista);
		ValidatorUtil.validateRequired(obj.getDadosPessoaJuridica().getStatusJuridico(), "Status Jurídico", lista);
		ValidatorUtil.validateRequired(obj.getDadosPessoaJuridica().getPais(), "País", lista);
		ValidatorUtil.validateRequired(obj.getDadosPessoaJuridica().getDsEnderecoEletronico(), "Endereço Eletrônico", lista);
		ValidatorUtil.validateRequired(obj.getDescricao(), "Justificativa", lista);
		ValidatorUtil.validateRequired(obj.getDadosPessoaJuridica().getNaturezaJuridica(), "Natureza Jurídica", lista);
		
		ValidatorUtil.validateUrl(obj.getDadosPessoaJuridica().getDsEnderecoEletronico(), lista);
		if (!isEstrangeiro())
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
		
		if (!isEstrangeiro())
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
	 * Responsável por gerar o comprovante da homologação
	 * 
	 * @return
	 */
	private String gerarComprovante(){
		return redirect(COMPROVANTE);
	}
	
	/**
	 * Responsável por gerar o comprovante de homologação
	 * 
	 * @return
	 */
	public boolean isApenasVisualizar(){
		if(!consultador.isHomologacao())
			return true;
		if(isModuloCoordenadorPrograma() && getUsuarioLogado().isUsuarioInGrupo(Grupo.COORDENADOR_PROGRAMA) && obj.getSolicitacao().getStatus().isRetornada())
			return false;
		if(isModuloProReitor() && getUsuarioLogado().isUsuarioInGrupo(Grupo.PRO_REITOR) && obj.getSolicitacao().getStatus().isEnviado())
			return false;
		if(getUsuarioLogado().isUsuarioInGrupo(Grupo.getGrupoDAV()) && obj.getSolicitacao().getStatus().isAutorizado())
			return false;
		else
			return true;
	}
	
	/**
	 * Retorna o nome do tipo de documento utilizado
	 * 
	 * @return
	 */
	public String getDocumento(){
		if(isTipoPessoaJuridica()){
			if(dadosPessoaJuridicaSolicitacao.isEstrangeiro())
				return TipoIdentificadorRegistrado.getDescricao(TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL);
			else
				return TipoIdentificadorRegistrado.getDescricao(TipoIdentificadorRegistrado.CNPJ);
		} else {
			if(dadosPessoaFisicaSolicitacao.isEstrangeiro())
				return TipoIdentificadorRegistrado.getDescricao(TipoIdentificadorRegistrado.PASSAPORTE);
			else
				return TipoIdentificadorRegistrado.getDescricao(TipoIdentificadorRegistrado.CPF);
		}
	}
	
	/**
	 * Verifica se a solicitação é para pessoa juridica
	 * 
	 * @return
	 */
	public boolean isTipoPessoaJuridica(){

		return obj.getDadosPessoaJuridica() != null;
		
	}
	
	public boolean isEstrangeiro() {
		
		return  (isTipoPessoaJuridica() && dadosPessoaJuridicaSolicitacao.isEstrangeiro()) ||
				!isTipoPessoaJuridica() && dadosPessoaFisicaSolicitacao.isEstrangeiro();
		
	}
	
	/**
	 * Verifica se faz parte da Capes
	 * 
	 * @return
	 */
	public boolean isCapes(){
		return getUsuarioLogado().isUsuarioInGrupo(Grupo.getGrupoDAV());
	}
	
	/**
	 * Recupera todos as situações das solicitações de alteração
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getSituacoes() throws Exception {
		return toSelectItens(StatusSolicitacao.getSituacoes(), "status", "descricao");
	}
	
	/**
	 * Recupera todas as classes CNAE
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getClassesCNAE() throws DAOException, Exception{
		return toSelectItens(getDao(CNAEDao.class).findAllProjetado(), "id", "nmClasseCNAE");
	}
	
	/**
	 * Recupera todas as subclasses de uma classe CNAE
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getSubClassesCNAE() throws DAOException, Exception{		
		if(!isEmpty(obj.getDadosPessoaJuridica().getCnaeClasse()))
			return toSelectItens(getGenericDao().findByField(CNAESubClasse.class, "cnaeClasse.id", obj.getDadosPessoaJuridica().getCnaeClasse().getId()), "id", "nmSubClasseCNAE");
		
		return toSelectItens(new ArrayList<SelectItem>(), "id", "nmSubClasseCNAE");
	}
	
	/**
	 * Recupera todos os tipos de natureza jurídica
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getTiposNaturezaJuridica() throws DAOException, Exception{
		return toSelectItens(getGenericDao().findAll(TipoNaturezaJuridica.class), "id", "nmTipoNaturezaJuridica");
	}
	
	/**
	 * Recupera todas as naturezas jurídicas de um determinado tipo de natureza
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getNaturezasJuridica() throws DAOException, Exception{
		if(!isEmpty(obj.getDadosPessoaJuridica()) && !isEmpty(obj.getDadosPessoaJuridica().getNaturezaJuridica()) && !isEmpty(obj.getDadosPessoaJuridica().getNaturezaJuridica().getTipoNaturezaJuridica()))
			return toSelectItens(getGenericDao().findByField(NaturezaJuridica.class, 
				"tipoNaturezaJuridica.id", obj.getDadosPessoaJuridica().getNaturezaJuridica().getTipoNaturezaJuridica().getId()), "id", "nmNaturezaJuridica");
		
		return toSelectItens(new ArrayList<SelectItem>(), "id", "nmNaturezaJuridica");
	}
	
	/**
	 * Retorna a descrição do link localizado abaixo do comprovante de homologação
	 * 
	 * @return
	 */
	public String getDescricaoLink() {
		if(getUsuarioLogado().isUsuarioInGrupo(Grupo.PRO_REITOR))
			return "Portal da Instituição de Ensino";
		else if(getUsuarioLogado().isUsuarioInGrupo(Grupo.getGrupoDAV()))
			return "Gestão de Programas";
		else
			return "";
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
		if(obj.getDadosPessoaJuridica() != null && obj.getDadosPessoaJuridica().getNaturezaJuridica() !=null && !isEmpty(obj.getDadosPessoaJuridica().getNaturezaJuridica().getTipoNaturezaJuridica()))
			return toSelectItens(getGenericDao().findByField(NaturezaJuridica.class, "tipoNaturezaJuridica.id", obj.getDadosPessoaJuridica().getNaturezaJuridica().getTipoNaturezaJuridica().getId()), "id", "nmNaturezaJuridica");
		return null;
	}
	
	/**
	 * Retorna a operação de homologar
	 * 
	 * @return
	 */
	public int getOperacaoHomologar(){
		return OPERACAO_HOMOLOGAR;
	}
	
	/**
	 * Retorna a operação de recusar
	 * 
	 * @return
	 */
	public int getOperacaoRecusar(){
		return OPERACAO_RECUSAR;
	}
	
	/**
	 * Retorna a operação de retornar
	 * 
	 * @return
	 */
	public int getOperacaoRetornar(){
		return OPERACAO_RETORNAR;
	}

	public boolean isSemClasse() {
		return semClasse;
	}

	public void setSemClasse(boolean semClasse) {
		this.semClasse = semClasse;
	}

	@Override
	public String visualizacao() throws ArqException {
		
		SolicitacaoCoordenador solCoord = obj.getSolicitacao();
		
		obj = dao.findByExactField(SolicitacaoFinanciador.class, "solicitacao.id", solCoord.getId());
		
		obj.setDadosPessoaFisica(dao.findByPrimaryKey(SolAgenciaFomentoPF.class, obj.getId()));
		obj.setDadosPessoaJuridica(dao.findByPrimaryKey(SolAgenciaFomentoPJ.class, obj.getId()));
		
		if (obj.getDadosPessoaFisica() == null && obj.getDadosPessoaJuridica() == null && obj.getPapelPessoa() != null) {
			obj.setPapelPessoa(dao.findByPrimaryKey(obj.getPapelPessoa()));
			
			if (obj.getPapelPessoa().getPessoa().getTipoIdentificador().isCPF() || obj.getPapelPessoa().getPessoa().getTipoIdentificador().isPassaporte()) {
				
				((PessoaFisicaPre)obj.getPapelPessoa().getPessoa()).setCorreioEletronico(getDao(CorreioEletronicoPreDao.class).findCorreioEletronicoByPessoa(obj.getPapelPessoa().getPessoa().getId()));
				obj.setDadosPessoaFisica(new SolAgenciaFomentoPF());
				obj.getDadosPessoaFisica().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(obj.getPapelPessoa().getPessoa().getTipoIdentificador().getId()));
				obj.getDadosPessoaFisica().setDsIdentificadorRegistrado(obj.getPapelPessoa().getPessoa().getDsIdentificadorRegistrado());
				obj.getDadosPessoaFisica().setNomePessoa(obj.getPapelPessoa().getPessoa().getNome());
				obj.getDadosPessoaFisica().setDataNascimento(((PessoaFisicaPre) obj.getPapelPessoa().getPessoa()).getDtNascimento());
				obj.getDadosPessoaFisica().setGenero(((PessoaFisicaPre) obj.getPapelPessoa().getPessoa()).getGenero());
				obj.getDadosPessoaFisica().setPais(obj.getPapelPessoa().getPessoa().getPais());
				obj.getDadosPessoaFisica().setEmail(((PessoaFisicaPre) obj.getPapelPessoa().getPessoa()).getCorreioEletronico().getDsCorreioEletronico());
				
			} else {
				
				List<EnderecoUrlPre> urls = dao.findByField(EnderecoUrlPre.class, "pessoa.id", obj.getPapelPessoa().getPessoa().getId(), "ativo", "desc");
				((PessoaJuridicaPre)obj.getPapelPessoa().getPessoa()).setEnderecoUrl(ValidatorUtil.isNotEmpty(urls) ? urls.get(0) : null);
				
				obj.setDadosPessoaJuridica(new SolAgenciaFomentoPJ());
				obj.getDadosPessoaJuridica().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(obj.getPapelPessoa().getPessoa().getTipoIdentificador().getId()));
				obj.getDadosPessoaJuridica().setDsIdentificadorRegistrado(obj.getPapelPessoa().getPessoa().getDsIdentificadorRegistrado());
				obj.getDadosPessoaJuridica().setNomePessoa(obj.getPapelPessoa().getPessoa().getNome());
				obj.getDadosPessoaJuridica().setNomeFantasia(((PessoaJuridicaPre)obj.getPapelPessoa().getPessoa()).getNomeFantasia());
				obj.getDadosPessoaJuridica().setStatusJuridico(((PessoaJuridicaPre)obj.getPapelPessoa().getPessoa()).getStatusJuridico());
				obj.getDadosPessoaJuridica().setNaturezaJuridica(((PessoaJuridicaPre)obj.getPapelPessoa().getPessoa()).getNaturezaJuridica());
				obj.getDadosPessoaJuridica().setPais(obj.getPapelPessoa().getPessoa().getPais());
				obj.getDadosPessoaJuridica().setDsEnderecoEletronico(((PessoaJuridicaPre)obj.getPapelPessoa().getPessoa()).getEnderecoUrl().getUrl());
				
			}
		}
				
		if (solCoord.getDescricao() == null && obj.getSolicitacao().getDescricao() != null)
			solCoord.setDescricao(obj.getSolicitacao().getDescricao());

		obj.setStatus(solCoord.getStatus());
		obj.setSolicitacao(solCoord);	
		
		obj.setProgramasInteressados(dao.findInteressados(obj.getSolicitacao().getId(), TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA));
		obj.setInstituicoesInteressadas(dao.findInteressados(obj.getSolicitacao().getId(), TipoPapelPessoa.TIPO_PAPEL_PRO_REITOR));
		obj.setInteressados(new ArrayList<InteressadoSolicitacao>());
		obj.getInteressados().addAll(obj.getProgramasInteressados());
		obj.getInteressados().addAll(obj.getInstituicoesInteressadas());		
		
		obj.getSolicitacao().setHistoricoSolicitacao(dao.findHistoricoSolicitacao(obj.getSolicitacao().getId()));
		obj.setUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());		
		
		obj.setTipoPessoaJuridica(isTipoPessoaJuridica());
		
		if(obj.getSolicitacao().getRelacionamento().getSubPapel().getTipoPapel().isCoordenadorPrograma() && obj.getPrograma() != null && obj.getIes() != null) {
			obj.getPrograma().setCoordenadorPrograma(
					getDao(CoordenadorProgramaDao.class).findCoordenadorVigenteByProgramaIes(
							obj.getPrograma().getId(), obj.getIes().getId()));
		}
		
		if(isTipoPessoaJuridica()){
			
			if( obj.getDadosPessoaJuridica().getNaturezaJuridica() == null ) {
				obj.getDadosPessoaJuridica().setNaturezaJuridica(new NaturezaJuridica());
			} 
			
			if(obj.getDadosPessoaJuridica().getNaturezaJuridica().getTipoNaturezaJuridica() == null) {
				obj.getDadosPessoaJuridica().getNaturezaJuridica().setTipoNaturezaJuridica(new TipoNaturezaJuridica());
			}
			
			
			if(obj.getDadosPessoaJuridica().getCnaeClasse() == null){
				obj.getDadosPessoaJuridica().setCnaeClasse(new CNAEClasse());
				obj.getDadosPessoaJuridica().setCnaeSubClasse(new CNAESubClasse());
				semClasse = true;
			}
			
		}
		
		return VISUALIZACAO;
	}

	public PessoaFisica getPessoaFisicaReceita() {
		return pessoaFisicaReceita;
	}

	public void setPessoaFisicaReceita(PessoaFisica pessoaFisicaReceita) {
		this.pessoaFisicaReceita = pessoaFisicaReceita;
	}

	public PessoaJuridica getPessoaJuridicaReceita() {
		return pessoaJuridicaReceita;
	}

	public void setPessoaJuridicaReceita(PessoaJuridica pessoaJuridicaReceita) {
		this.pessoaJuridicaReceita = pessoaJuridicaReceita;
	}

	public SolAgenciaFomentoPF getDadosPessoaFisicaSolicitacao() {
		return dadosPessoaFisicaSolicitacao;
	}

	public void setDadosPessoaFisicaSolicitacao(SolAgenciaFomentoPF dadosPessoaFisicaSolicitacao) {
		this.dadosPessoaFisicaSolicitacao = dadosPessoaFisicaSolicitacao;
	}

	public SolAgenciaFomentoPJ getDadosPessoaJuridicaSolicitacao() {
		return dadosPessoaJuridicaSolicitacao;
	}

	public void setDadosPessoaJuridicaSolicitacao(SolAgenciaFomentoPJ dadosPessoaJuridicaSolicitacao) {
		this.dadosPessoaJuridicaSolicitacao = dadosPessoaJuridicaSolicitacao;
	}
	
	public Collection<SelectItem> getStatusJuridico() throws Exception{
		return toSelectItens(TipoStatusJuridico.tiposExibicao(), "id", "denominacao");
	}
	
	public Collection<SelectItem> getPaises() throws DAOException, Exception{
		if(isEstrangeiro()){
			List<Pais> paises = getDao(PaisDao.class).findAllOrdenadoNome();
			paises.remove(getGenericDao().findByPrimaryKey(Pais.class, Pais.PAIS_BRASIL));
			return toSelectItens(paises, "id", "nmPais");
		}
		
		else{
			List<Pais> paises = new ArrayList<Pais>();
			
			if(isTipoPessoaJuridica()){
				obj.getDadosPessoaJuridica().setPais(getGenericDao().findByPrimaryKey(Pais.class, Pais.PAIS_BRASIL));
				paises.add(obj.getDadosPessoaJuridica().getPais());
			} else {
				obj.getDadosPessoaFisica().setPais(getGenericDao().findByPrimaryKey(Pais.class, Pais.PAIS_BRASIL));
				paises.add(obj.getDadosPessoaFisica().getPais());
			}
			
			return toSelectItens(paises, "id", "nmPais");
		}
	}
	
	public void selecionaNome(boolean valorSolicitacao, boolean juridica) {
		if (juridica ) {
			obj.getDadosPessoaJuridica().setNomePessoa(valorSolicitacao ? dadosPessoaJuridicaSolicitacao.getNomePessoa() : pessoaJuridicaReceita.getNmPessoa());
		} else {
			obj.getDadosPessoaFisica().setNomePessoa(valorSolicitacao ? dadosPessoaFisicaSolicitacao.getNomePessoa() : pessoaFisicaReceita.getNmPessoa());
		}
	}
	
	public void selecionaPais(boolean valorSolicitacao, boolean juridica) throws Exception {
		
		if (valorSolicitacao) {
			if (juridica) {
				dadosPessoaJuridicaSolicitacao = dao.findByPrimaryKey(SolAgenciaFomentoPJ.class, obj.getId());
			} else {
				dadosPessoaFisicaSolicitacao = dao.findByPrimaryKey(SolAgenciaFomentoPF.class, obj.getId());
			}
		} else {
			if (juridica) {
				if (dadosPessoaJuridicaSolicitacao != null)
					servicoPessoa.carregarPessoaJuridica(dadosPessoaJuridicaSolicitacao.getDsIdentificadorRegistrado(), pessoaJuridicaReceita, getUsuarioLogado().getLogin());
				else
					servicoPessoa.carregarPessoaFisica(dadosPessoaFisicaSolicitacao.getDsIdentificadorRegistrado(), pessoaFisicaReceita, getUsuarioLogado().getLogin());
			}
		}
		
		if (juridica )
			obj.getDadosPessoaJuridica().setPais(valorSolicitacao ? dadosPessoaJuridicaSolicitacao.getPais() : pessoaJuridicaReceita.getPais());
		else
			obj.getDadosPessoaFisica().setPais(valorSolicitacao ? dadosPessoaFisicaSolicitacao.getPais() : pessoaFisicaReceita.getPais());
		
	}
	
	public void selecionaSite(boolean valorSolicitacao) {
		obj.getDadosPessoaJuridica().setDsEnderecoEletronico(valorSolicitacao ? dadosPessoaJuridicaSolicitacao.getDsEnderecoEletronico() : pessoaJuridicaReceita.getEnderecoUrl().getDsUrl());
	}
	
	public void selecionaNomeFantasia(boolean valorSolicitacao) {
		obj.getDadosPessoaJuridica().setNomeFantasia(valorSolicitacao ? dadosPessoaJuridicaSolicitacao.getNomeFantasia() : pessoaJuridicaReceita.getNmFantasiaPessoaJuridica());
	}
	
	public void selecionaStatusJuridico(boolean valorSolicitacao) {
		obj.getDadosPessoaJuridica().setStatusJuridico(valorSolicitacao ? dadosPessoaJuridicaSolicitacao.getStatusJuridico() : pessoaJuridicaReceita.getCsStatusJuridico());
	}
	
	public void selecionaNaturezaJuridica(boolean valorSolicitacao) throws Exception {
		if (valorSolicitacao)
			dadosPessoaJuridicaSolicitacao = dao.findByPrimaryKey(SolAgenciaFomentoPJ.class, obj.getId());
		else {
			if (dadosPessoaJuridicaSolicitacao != null)
				servicoPessoa.carregarPessoaJuridica(dadosPessoaJuridicaSolicitacao.getDsIdentificadorRegistrado(), pessoaJuridicaReceita, getUsuarioLogado().getLogin());
		}
		
		obj.getDadosPessoaJuridica().setNaturezaJuridica(valorSolicitacao ? dadosPessoaJuridicaSolicitacao.getNaturezaJuridica() : pessoaJuridicaReceita.getNaturezaJuridica());
		copiarTipoNatureza(tipoNaturezaJuridica, obj.getDadosPessoaJuridica().getNaturezaJuridica().getTipoNaturezaJuridica());
	}
	
	public void selecionaNascimento(boolean valorSolicitacao) {
		obj.getDadosPessoaFisica().setDataNascimento(valorSolicitacao ? dadosPessoaFisicaSolicitacao.getDataNascimento() : pessoaFisicaReceita.getDtNascimento());
	}
	
	public void selecionaGenero(boolean valorSolicitacao) {
		obj.getDadosPessoaFisica().setGenero(valorSolicitacao ? dadosPessoaFisicaSolicitacao.getGenero() : pessoaFisicaReceita.getTpGenero());
	}
	
	public void selecionaEmail(boolean valorSolicitacao) {
		obj.getDadosPessoaFisica().setEmail(valorSolicitacao ? dadosPessoaFisicaSolicitacao.getEmail() : pessoaFisicaReceita.getCorreioEletronico().getDsCorreioEletronico());
	}
	
	
	public void copiarTipoNatureza(TipoNaturezaJuridica tipoNoCombo, TipoNaturezaJuridica tipoNoObj) {
		if (tipoNoCombo == null)
			tipoNoCombo = new TipoNaturezaJuridica();
		
		tipoNoCombo.setId(tipoNoObj == null ? 0l : tipoNoObj.getId());
		tipoNoCombo.setNmTipoNaturezaJuridica(tipoNoObj == null ? "" : tipoNoObj.getNmTipoNaturezaJuridica());
	}
	
}
