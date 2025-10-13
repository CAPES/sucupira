package br.gov.capes.sucupira.minter_dinter.jsf;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.minter_dinter.dao.DiligenciaPciDao;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaSituacaoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.DiligenciaPci;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaSituacaoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupira.minter_dinter.negocio.CalendarioProjetoMinterDinterHelper;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorDiligenciaPci;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorPropostaMinterDinter;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

/**
 * Entidade resposável pela homolagação de propostas Minter/Dinter
 * 
 * @author Breno Pessoa
 *
 */
@Named
@SessionScoped
public class HomologarPropostaMinterDinterMBean extends ProgramaIesMBean<PropostaMinterDinter> implements ConsultadorMinterDinter {

	private final static String HOMOLOGACAO = "/gestao_minter_dinter/proposta/formHomologar.xhtml";
	
	private final static String TRANSACAO = "proReitor_minterDinter_homologar";
	
	/** Responsável pelas validações de regra de negócio de proposta Minter/Dinter */
	@EJB
	private ProcessadorPropostaMinterDinter processador;
	
	@EJB
	private ProcessadorDiligenciaPci processadorDiligencia;
	
	/** Responsável pela validação de dados de CPF e senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/** Responsável pelas ações de consultador de proposta Minter/Dinter */
	@Inject
	private ConsultadorPropostaMinterDinterMBean consultador; 
	
	/** Responsável pelas consultas de proposta Minter/Dinter */
	@Inject
	private PropostaMinterDinterDao dao;
	
	/** Responsavel pelas verificações de vigencia de calendário para projetos minter/dinter*/
	@Inject
	private CalendarioProjetoMinterDinterHelper calendarioHelper;
	
	private boolean emDiligenciaTecnica;
	
	private List<DiligenciaPci> diligencias;
	private boolean emDiligenciaDocumental;
	
	/**
	 * Construtor Padrão
	 */
	public HomologarPropostaMinterDinterMBean() {
		reset();
	}

	private void reset(){
		obj = new PropostaMinterDinter();
		obj.inicializaDados();
		emDiligenciaTecnica = false;
	}
	
	/**
	 * Responsável por inicializar os dados da consulta
	 */
	@Override
	public String iniciarConsulta() throws Exception {
		checkTransacao(TRANSACAO);
		
		consultador.reset();
		consultador.setConsultador(this);
		consultador.setOperacao(true);
		consultador.setTextoOperacao("Homologar");
		consultador.setCheckSituacao(false);
		consultador.setDisabledSituacao(false);
		consultador.setExibirAvaliacao(false);
		consultador.setExibirColunaEmDiligencia(true);
		
		UsuarioSucupira usuarioLogado = getUsuarioLogado();
		
		if(usuarioLogado.isUsuarioInGrupo(Grupo.PRO_REITOR) && !usuarioLogado.isUsuarioInGrupo(Grupo.getGrupoDAV())){
		
			boolean variasIes = getUsuarioLogado().getProReitor().getInstituicoes().size() > 1;
			
			consultador.getObj().setIesPromotora(variasIes ? new InstituicaoEnsino() : usuarioLogado.getIes());
			consultador.setCheckIesPromotora(!variasIes);
			consultador.setExibirComboIesPromotora(variasIes);
			consultador.setDisabledIesPromotora(!variasIes);
			consultador.setInstituicoesEnsinoPromotora(getUsuarioLogado().getProReitor().getInstituicoes());
		}
		
		TipoSituacaoProjeto situacaoEnviadaProReitor = new TipoSituacaoProjeto(TipoSituacaoProjeto.ENVIADA,TipoSituacaoProjeto.ENVIADA_DESC);
		
		
//		consultador.setSituacao(situacaoEnviadaProReitor);
		
		consultador.setSituacoes(Arrays.asList(situacaoEnviadaProReitor, 
				new TipoSituacaoProjeto(TipoSituacaoProjeto.DILIGENCIA_DOCUMENTAL_ENVIADA_PRO_REITORIA, TipoSituacaoProjeto.DILIGENCIA_DOCUMENTAL_ENVIADA_PRO_REITORIA_DESC)));
		
		return consultador.iniciarConsulta(true,false,false);
	}
	
	/**
	 * Método responsável listagem de informações para a consulta
	 * 
	 * @return
	 * @throws Exception
	 */
	public String listar() throws Exception {
		checkTransacao(TRANSACAO);
		
		consultador.reset();
		consultador.setOperacao(false);
		consultador.setConsultador(this);
		consultador.setExibirColunaEmDiligencia(true);
		
		UsuarioSucupira usuarioLogado = getUsuarioLogado();
		
		if(usuarioLogado.proReitor() && isModuloProReitor()){

			boolean variasIes = usuarioLogado.getProReitor().getInstituicoes().size() > 1;
			
			consultador.getObj().setIesPromotora(variasIes ? new InstituicaoEnsino() : usuarioLogado.getProReitor().getIesAtual());
			consultador.setCheckIesPromotora(!variasIes);
			consultador.setExibirComboIesPromotora(variasIes);
			consultador.setDisabledIesPromotora(!variasIes);
			
			consultador.setExibirAvaliacao(false);
			consultador.setInstituicoesEnsinoPromotora(usuarioLogado.getProReitor().getInstituicoes());
		}
		
		return consultador.iniciarConsulta(false,false,false);
	}

	@Override
	public void recuperarDadosProposta() throws DAOException{
		
	}

	@Override
	public String finalizarConsulta() throws ArqException {
		checkTransacao(TRANSACAO);
		obj = consultador.getObj();
		
		emDiligenciaDocumental = false;
		diligencias = new ArrayList<>();
		
		if (!validaCalendario())
			return null;
		
		iniciarOperacao();
		consultador.setObjView(obj);
		
		if(obj.getSituacao().getTipo().isDiligenciaDocumentalEnviadaProReitoria()) {
			setEmDiligenciaDocumental(true);
			diligencias = getDao(DiligenciaPciDao.class).findDiligenciasProjeto(obj.getId());
		}
		
		return redirect(HOMOLOGACAO);
	}

	public List<DiligenciaPci> getDiligencias() {
		return diligencias;
	}

	public void setDiligencias(List<DiligenciaPci> diligencias) {
		this.diligencias = diligencias;
	}

	/**
	 * Método que realiza validação relativa ao calendário na proposta
	 * 
	 * @param proposta
	 * @return
	 * @throws DAOException 
	 */
	private boolean validaCalendario() throws DAOException{

		String msg = "Não é possível homologar a solicitação, pois o calendário para envio de " +
				"projeto minter/dinter encontra-se encerrado.";
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		if(obj.getSituacao().getTipo().isDiligenciaDocumentalEnviadaProReitoria()) {
			boolean existeClientelaProposta = getDao(PropostaMinterDinterDao.class).findPropostaClientela(obj.getId());
			
			if(!existeClientelaProposta)
				erros.addErro("Não existe agenda ativa para avaliação do projeto.");
		} else {
			erros = calendarioHelper.validaPeriodoCalendarioSubmissaoProjeto(obj, msg);
		}
		
		if(erros != null && !erros.isEmpty()){
			addMensagemErro(erros);
			return false;
		}
		
		return true;
	}
	
	/**
	 * Método responsável em verificar se os campos obrigatórios foram preenchidos
	 * 
	 * @param justificar
	 * @return
	 */
	public boolean validate(boolean justificar){
		ListaMensagens lista = new ListaMensagens();
		
		if (justificar){
		
			ValidatorUtil.validateRequired(obj.getJustificativa(), "Justificativa", lista);
			
		}
		
		if(!ValidatorUtil.isEmpty(obj.getJustificativa())){
			
			ValidatorUtil.validateMaxCaracteres(obj.getJustificativa(), 4000, "Justificativa", lista);
			
		} else if (ValidatorUtil.isEmpty(obj.getJustificativa()) && !justificar){
			
			obj.setJustificativa(" ");
			
		}
		
		confirm.validate(lista);
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		else 
			return false;
	}
	
	/**
	 * Método responsável em alterar o tipo de situação da proposta
	 * 
	 * @param tipoSituacao
	 * @throws Exception
	 */
	private void alterarSituacao(long tipoSituacao) throws Exception{

		processador.atualizarSituacao(obj,tipoSituacao);
		finalizarOperacao();
	}
	
	/**
	 * Método responsável em realizar a homologação de proposta
	 * 	
	 * @return
	 * @throws Exception
	 */
	public String homologar() throws Exception{

		if (!validaCalendario())
			return null;
		
		if (!validate(true))
			return null;
		
		if(isEmDiligenciaDocumental())
			alterarSituacao(TipoSituacaoProjeto.DILIGENCIA_DOCUMENTAL_HOMOLOGADA_PRO_REITORIA);
		else
			alterarSituacao(TipoSituacaoProjeto.HOMOLOGADA_PRO_REITOR);
		
		addMensagemInformacao("O projeto foi homologado com sucesso.");
		return cancelar();
			
	}
	
	/**
	 * Método responsável na recusa de homologação de proposta
	 * 
	 * @return
	 * @throws Exception
	 */
	public String recusar() throws Exception{

		if (!validate(true))
			return null;
		
		alterarSituacao(TipoSituacaoProjeto.RECUSADA_PRO_REITORIA);
		addMensagemInformacao("O projeto foi recusado com sucesso.");
		return cancelar();
			
	}
	
	/**
	 * Método responsável no retorno de proposta
	 * 
	 * @return
	 * @throws Exception
	 */
	public String retornar() throws Exception{

		if (!validate(true))
			return null;
		
		verificarProjetoEmDiligenciaTecnica();
		
		if(isEmDiligenciaTecnica())
			alterarSituacao(TipoSituacaoProjeto.EM_DILIGENCIA_TECNICA);
		else if(isEmDiligenciaDocumental()) {
			DiligenciaPci diligencia = getDao(DiligenciaPciDao.class).findUltimaDiligenciaProjeto(obj.getId());
			diligencia.setJustificativaRetorno(obj.getJustificativa());
			processadorDiligencia.retornarDiligencia(diligencia);
			
			alterarSituacao(TipoSituacaoProjeto.DILIGENCIA_DOCUMENTAL_RETORNADA);
		} else
			alterarSituacao(TipoSituacaoProjeto.RETORNADA_PRO_REITORIA);
		
		addMensagemInformacao("O projeto foi retornado com sucesso.");
		return cancelar();
			
	}
	
	/**
	 * Recupera as propostas enviados ao pró-reitor
	 * 
	 * @return
	 */
	public long getEnviadasProReitor(){
		
		if(getUsuarioLogado().isUsuarioInGrupo(Grupo.PRO_REITOR) && !getUsuarioLogado().isUsuarioInGrupo(Grupo.getGrupoDAV())){
			return dao.qtdPropostaIesBySituacao(Arrays.asList(getUsuarioLogado().getProReitor().getIesAtual()),TipoSituacaoProjeto.ENVIADA);
		}
		else return dao.qtdPropostaIesBySituacao(null,TipoSituacaoProjeto.ENVIADA);
	}
	
	public void verificarProjetoEmDiligenciaTecnica() throws DAOException{
		
		obj.setSituacaoAnterior(getDao(PropostaSituacaoMinterDinterDao.class).findSituacaoAnteriorByProposta(obj.getId()));
		
		if (obj.getSituacaoAnterior().getTipo().isEmDiligenciaTecnica())
			emDiligenciaTecnica = true;
		else{
			List<PropostaSituacaoMinterDinter> sitDiligencia = getGenericDao().findByFields(PropostaSituacaoMinterDinter.class, 
					new String[]{"proposta.id","tipo.id"}, new Object[]{obj.getId(),TipoSituacaoProjeto.EM_DILIGENCIA_TECNICA});
			
			if (ValidatorUtil.isNotEmpty(sitDiligencia))
				emDiligenciaTecnica = true;
			
		}
		
	}

	public boolean isEmDiligenciaTecnica() {
		return emDiligenciaTecnica;
	}

	public void setEmDiligenciaTecnica(boolean emDiligenciaTecnica) {
		this.emDiligenciaTecnica = emDiligenciaTecnica;
	}

	public boolean isEmDiligenciaDocumental() {
		return emDiligenciaDocumental;
	}

	public void setEmDiligenciaDocumental(boolean emDiligenciaDocumental) {
		this.emDiligenciaDocumental = emDiligenciaDocumental;
	}
	
}
