package br.gov.capes.sucupira.gestaoppg.solicitacoes.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.converter.CnpjConverter;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.EnderecoURLDao;
import br.gov.capes.corporativo.dao.PessoaFisicaDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.EnderecoURL;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.sucupira.coletaonline.dao.SolicitacaoProgramaFomentoExternoDao;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorSolicitacaoProgramaFomentoExterno;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaFomentoExternoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Financiador;
import br.gov.capes.sucupira.gestaoppg.dominio.InteressadoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaFomentoExterno;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoProgramaFomentoExterno;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.HistoricoSolicitacaoDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.InteressadoSolicitacaoDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;

/**
 * Responsável por realizar a homologação do programa formento externo
 * 
 * @author Mário Melo
 *
 */
@Named
@SessionScoped
public class HomologarProgFomentoExternoMBean extends SucupiraMBean<SolicitacaoProgramaFomentoExterno> implements ConsultadorSolicitacaoCoordenador{

	private final static String HOMOLOGACAO = "/portais/ies/programaFomento/formHomologar";
	
	private final static String COMPROVANTE = "/portais/ies/programaFomento/comprovanteHomologacao";
	
	private final static int OPERACAO_HOMOLOGAR = 1;
	
	private final static int OPERACAO_RECUSAR = 2;
	
	private final static int OPERACAO_RETORNAR = 3;
	
	/** Responsável pela validação de informações de CPF/Senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/** Responsável pelas consultas de solicitação de programa de fomento externo */
	@Inject
	private SolicitacaoProgramaFomentoExternoDao dao;
	
	/** Responsável pelas consultas gerais de solicitação do coordenador */
	@Inject
	private ConsultadorSolicitacaoMBean consultador;
	
	/** Realiza as validações de regra de negócio da solicitação de programa de fomento externo */
	@Inject
	private ProcessadorSolicitacaoProgramaFomentoExterno processador;
	
	/** Representa um financiador selecionado */
	private Financiador financiadorSelecionado;
	
	/** Representa a pessoa jurídica */
	private PessoaJuridica pessoaJuridicaVisualizado;
	
	/** Endereço eletrônico associado ao financiador */
	private EnderecoURL siteFinanciador;
	
	/** Representa a pessoa física */
	private PessoaFisica pessoaFisicaVisualizado;
	
	/** Representa o programa de fomento externo associado ao financiador */
	private List<ProgramaFomentoExterno> progFomByFinanciador;
	
	/**
	 * Indica qual é a operação selecionada: homologar, recusar ou retornar
	 */
	
	public HomologarProgFomentoExternoMBean(){
		init();
	}
	
	private void init(){
		obj = new SolicitacaoProgramaFomentoExterno();
		
		financiadorSelecionado = new Financiador();
		financiadorSelecionado.setPapelPessoa(new PapelPessoa());
		financiadorSelecionado.getPapelPessoa().setPessoa(new PessoaJuridica());
		
	}
	
	@Override
	public String iniciarConsulta() throws Exception {
		checkTransacao("portais.proReitor.homologarFomentoExterno", 
				"gestaoppg.homologacoes.homologarProgramaFomentoExterno",
				"gestaoppg_homologacoes_homologarProgramaFomentoExterno_listar");
		
		init();
		
		consultador.reset();
		consultador.setConsultador(this);
		
		consultador.verificaHomologacao();
		
		if(consultador.isHomologacao()){
			consultador.setRenderedSituacao(false);
			consultador.setCheckSituacao(true);
		}
		
		if(getUsuarioLogado().isUsuarioInGrupo(Grupo.PRO_REITOR) && getModuloAtual() == Modulo.PORTAL_PRO_REITOR ){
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
			
			if(consultador.isHomologacao())
				consultador.setSituacao(StatusSolicitacao.AUTORIZADA);
		}else if(getUsuarioLogado().isUsuarioInGrupo(Grupo.getGrupoDAV())){
			if(consultador.isHomologacao())
				consultador.setSituacao(StatusSolicitacao.AUTORIZADA);
		}
		
		consultador.setCheckTipo(true);
		consultador.setTipo(TipoSolicitacao.CADASTRO_PROGRAMA_FOMENTO_EXTERNO);
		consultador.setDisabledTipo(true);
		
		if(consultador.isHomologacao())
			return consultador.consultar();
		else
			return consultador.redirectConsulta();
	}

	@Override
	public void setSolicitacaoSelecionada(SolicitacaoCoordenador solicitacao) {
		obj = new SolicitacaoProgramaFomentoExterno();
		obj.setSolicitacao(solicitacao);
	}

	@Override
	public String finalizarConsulta() throws ArqException {
		checkTransacao("portais.proReitor.homologarFomentoExterno", 
				"gestaoppg.homologacoes.homologarProgramaFomentoExterno",
				"gestaoppg_homologacoes_homologarProgramaFomentoExterno_listar");
		
		iniciarOperacao();
		
		SolicitacaoCoordenador solCoord = obj.getSolicitacao();
		obj = dao.findSolicProgFomentoByiDSolicitacao(obj.getSolicitacao().getId());
		
		obj.setSolicitacao(solCoord);		
		
		obj.getSolicitacao().setHistoricoSolicitacao(getDao(HistoricoSolicitacaoDao.class).findHistorico(obj.getSolicitacao().getId()));		
		
		obj.setProgramasInteressados(getDao(InteressadoSolicitacaoDao.class).findInteressados(obj.getSolicitacao().getId(),TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA));
		obj.setInstituicoesInteressadas(getDao(InteressadoSolicitacaoDao.class).findInteressados(obj.getSolicitacao().getId(),TipoPapelPessoa.TIPO_PAPEL_PRO_REITOR));
		obj.setInteressados(new ArrayList<InteressadoSolicitacao>());
		obj.getInteressados().addAll(obj.getProgramasInteressados());
		obj.getInteressados().addAll(obj.getInstituicoesInteressadas());		
		
		if(isModuloCoordenadorPrograma()) {
			obj.getSolicitacao().setPrograma(getGenericDao().findByPrimaryKey(Programa.class, obj.getSolicitacao().getPrograma().getId()));		
			obj.getSolicitacao().getPrograma().setCoordenadorPrograma(
					getDao(CoordenadorProgramaDao.class).findCoordenadorVigenteByProgramaIes(
							obj.getSolicitacao().getPrograma().getId(), obj.getSolicitacao().getIes().getId()));
		}
		
		
		obj.getSolicitacao().setUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		
		financiadorSelecionado = obj.getFinanciador();
		
		progFomByFinanciador = getDao(ProgramaFomentoExternoDao.class).findProgramaFomentoExternoByPessoaFinanciador(obj.getFinanciador().getPessoa().getId());
		
		if(financiadorSelecionado.getPapelPessoa().getPessoa() instanceof PessoaJuridica){
			pessoaJuridicaVisualizado = getGenericDao().findByPrimaryKey(PessoaJuridica.class, financiadorSelecionado.getPapelPessoa().getPessoa().getId());
			financiadorSelecionado.setPessoaFisicaSelecionada(false);
		}else{
			pessoaFisicaVisualizado = getGenericDao().findByPrimaryKey(PessoaFisica.class, financiadorSelecionado.getPapelPessoa().getPessoa().getId());
			financiadorSelecionado.setPessoaFisicaSelecionada(true);
			CorreioEletronico email = getDao(PessoaFisicaDao.class).findEmailPessoaFisica(pessoaFisicaVisualizado.getId());
			pessoaFisicaVisualizado.setCorreioEletronico(email);
		}
		preencherIdentificadorRegistrado();
		
		siteFinanciador = getDao(EnderecoURLDao.class).findEnderecoPrincipalByPessoa(financiadorSelecionado.getPessoa().getId());
		
		return redirect(HOMOLOGACAO);
	}
	
	/**
	 * Método responsável pelo preenchimento de dados de documento relacionado ao financiador 
	 * selecionado
	 */
	public void preencherIdentificadorRegistrado(){
		List<IdentificadorRegistrado> listaIdentificadores = (List<IdentificadorRegistrado>) financiadorSelecionado.getPapelPessoa().getPessoa().getIdentificadoresRegistrados();
		
		if(financiadorSelecionado.getPessoa().getPais().isPaisBrasil()){
			for(IdentificadorRegistrado i : listaIdentificadores){
				if(i.getTipoIdentificadorRegistrado().getId() == TipoIdentificadorRegistrado.CNPJ){
					financiadorSelecionado.getPessoa().setIdentificadorRegistrado(i);
					break;
				}
			}
		}else{
			for(IdentificadorRegistrado i : listaIdentificadores){
				if(i.getTipoIdentificadorRegistrado().getId() == TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL){
					financiadorSelecionado.getPessoa().setIdentificadorRegistrado(i);
					break;
				}
			}
		}
	}
	
	
	/**
	 * Exibe o número de documento do financiador selecionado
	 * 
	 * @return
	 */
	public String mostrarNumeroIdentificadorRegistrado(){
		String retorno = "";
		IdentificadorRegistrado identificadorRegistrado = null;
		
		if(financiadorSelecionado.getPapelPessoa().getPessoa().getIdentificadoresRegistrados() != null && !financiadorSelecionado.getPapelPessoa().getPessoa().getIdentificadoresRegistrados().isEmpty()){
			List<IdentificadorRegistrado> listaIdentificadores = (List<IdentificadorRegistrado>) financiadorSelecionado.getPapelPessoa().getPessoa().getIdentificadoresRegistrados();
			
			if(financiadorSelecionado.getPessoa().getPais().isPaisBrasil()){
				long tpIdentificador = 0;
				if(financiadorSelecionado.getPapelPessoa().getPessoa() instanceof PessoaJuridica)
					tpIdentificador = TipoIdentificadorRegistrado.CNPJ;
				else 
					tpIdentificador = TipoIdentificadorRegistrado.CPF;
				
				for(IdentificadorRegistrado i : listaIdentificadores){
					if(i.getTipoIdentificadorRegistrado().getId() == tpIdentificador){
						identificadorRegistrado = i;
						break;
					}
				}
			}else{
				for(IdentificadorRegistrado i : listaIdentificadores){
					if(i.getTipoIdentificadorRegistrado().getId() == TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL){
						identificadorRegistrado = i;
						break;
					}
				}
			}
			retorno = identificadorRegistrado.getNumeroIdentificadorRegistrado();
		}
		
		
		if(identificadorRegistrado.getTipoIdentificadorRegistrado().getId() == TipoIdentificadorRegistrado.CNPJ){
			CnpjConverter cnpj = new CnpjConverter();
			
			retorno = cnpj.getAsString(null, null, retorno);
		}
		
		return retorno;
	}
	
	/**
	 * Método responsável em realizar a homologação de cadastro do programa de fomento
	 * 
	 * @return
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public String homologar() throws NegocioException, DAOException{
		checkTransacao("portais.proReitor.homologarFomentoExterno", 
				"gestaoppg.homologacoes.homologarProgramaFomentoExterno");
		
		try {
			if(!validate())
				return null;
			
			obj.getSolicitacao().setUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
			
			if(getUsuarioLogado().isUsuarioInGrupo(Grupo.PRO_REITOR)){
				processador.autorizar(obj);
				addMensagemInformacao("A solicitação de cadastro de programa de fomento externo foi autorizada e enviada com sucesso.");
			}
			else{
				processador.homologar(obj);
				addMensagemInformacao("A solicitação de cadastro de programa de fomento foi homologada com sucesso.");
			}
			
			finalizarOperacao();
			
			return gerarComprovante();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Método responsável em retornar a solicitação de cadastro de programa de fomento
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String retornar() throws DAOException{
		checkTransacao("portais.proReitor.homologarFomentoExterno", 
				"gestaoppg.homologacoes.homologarProgramaFomentoExterno");
		
		if(!validate())
			return null;

		try {
			processador.retornar(obj);
		} catch (NegocioException e) {
			throw new DAOException(e);
		}

		addMensagemInformacao("Solicitação de cadastro de programa de fomento externo foi retornada com sucesso.");

		finalizarOperacao();

		return gerarComprovante();
	}
	
	/**
	 * Método responsável pela recusa de solicitação de cadastro de programa de fomento
	 * 
	 * @return
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public String recusar() throws NegocioException, DAOException{
		checkTransacao("portais.proReitor.homologarFomentoExterno", 
				"gestaoppg.homologacoes.homologarProgramaFomentoExterno");
		
		if(!validate())
			return null;

		processador.recusar(obj);

		addMensagemInformacao("Solicitação de cadastro de programa de fomento externo foi recusada com sucesso.");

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

		if(!isModuloGestaoPPG())
			ValidatorUtil.validateRequired(obj.getSolicitacao().getObservacao(), "Descrição", lista);
		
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
	 * Responsável por gerar o comprovante da homologação
	 * 
	 * @return
	 */
	private String gerarComprovante(){
		checkTransacao("portais.proReitor.homologarFomentoExterno", 
				"gestaoppg.homologacoes.homologarProgramaFomentoExterno");
		
		return redirect(COMPROVANTE);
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
	 * Responsável por verificar se faz parte da Capes
	 * 
	 * @return
	 */
	public boolean isCapes(){
		return getUsuarioLogado().isUsuarioInGrupo(Grupo.getGrupoDAV());
	}

	public Financiador getFinanciadorSelecionado() {
		return financiadorSelecionado;
	}

	public void setFinanciadorSelecionado(Financiador financiadorSelecionado) {
		this.financiadorSelecionado = financiadorSelecionado;
	}
	
	/**
	 * Retorna a quantidade de solicitações de cadastro Programa Fomento Externo pendentes de 
	 * homomologação pela CAPES
	 * 
	 * @return
	 */
	public long getHomologacoesCapesCadastroProgFomento() {
		return getDao(SolicitacaoCoordenadorDao.class).qtdSolicitacoesPendentesHomologacaoCapes(TipoSolicitacao.CADASTRO_PROGRAMA_FOMENTO_EXTERNO);
	}
	
	/**
	 * Retorna a quantidade de solicitações de cadastro Programa Fomento Externo pendentes de 
	 * homomologação pelo pró-reitor
	 * 
	 * @return
	 */
	public long getHomologacoesProReitorCadastroProgFomento() {
		return getDao(SolicitacaoCoordenadorDao.class).qtdSolicitacoesPendentesHomologacaoProReitor(TipoSolicitacao.CADASTRO_PROGRAMA_FOMENTO_EXTERNO, getUsuarioLogado().getProReitor().getInstituicoes());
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

	public PessoaJuridica getPessoaJuridicaVisualizado() {
		return pessoaJuridicaVisualizado;
	}

	public void setPessoaJuridicaVisualizado(
			PessoaJuridica pessoaJuridicaVisualizado) {
		this.pessoaJuridicaVisualizado = pessoaJuridicaVisualizado;
	}

	public EnderecoURL getSiteFinanciador() {
		return siteFinanciador;
	}

	public void setSiteFinanciador(EnderecoURL siteFinanciador) {
		this.siteFinanciador = siteFinanciador;
	}

	public PessoaFisica getPessoaFisicaVisualizado() {
		return pessoaFisicaVisualizado;
	}

	public void setPessoaFisicaVisualizado(PessoaFisica pessoaFisicaVisualizado) {
		this.pessoaFisicaVisualizado = pessoaFisicaVisualizado;
	}
	
	/**
	 * Retorna o endereço eletrônico referente ao financiador
	 * 
	 * @return
	 */
	public String getEnderecoEletronico() {
		EnderecoURL enderecoUrlVisualizado = getDao(EnderecoURLDao.class).findEnderecoByPessoa(financiadorSelecionado.getPapelPessoa().getPessoa().getId());
		if( ! ValidatorUtil.isEmpty(  enderecoUrlVisualizado)) {
			return enderecoUrlVisualizado.getDsUrl();
		}
		return ""; 
	}

	public List<ProgramaFomentoExterno> getProgFomByFinanciador() {
		return progFomByFinanciador;
	}

	public void setProgFomByFinanciador(
			List<ProgramaFomentoExterno> progFomByFinanciador) {
		this.progFomByFinanciador = progFomByFinanciador;
	}

	@Override
	public String visualizacao() throws ArqException {
		// TODO Auto-generated method stub
		return null;
	}
	
	
	
}
