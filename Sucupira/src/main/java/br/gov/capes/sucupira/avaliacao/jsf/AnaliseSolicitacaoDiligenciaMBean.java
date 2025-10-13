package br.gov.capes.sucupira.avaliacao.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dao.SubDiligenciaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.DiligenciaDocumento;
import br.gov.capes.sucupira.avaliacao.dominio.DiligenciaProposta;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.SubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorContextoAvaliacao;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorDiligencia;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorSubDiligencia;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorPropostaPrograma;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

/**
 * Método responsável pela análise de solicitação de Diligência
 * 
 * @author Taeko Elias
 *
 */
@Named
@SessionScoped
public class AnaliseSolicitacaoDiligenciaMBean extends AbstractDiligenciaMBean
		implements ConsultadorDiligencia {

	private static final String FORM = "/avaliacao/diligencia/formAnaliseSolicitacaoDiligencia";
	
	private static final String TRANSACAO = "gestaoCursosNovos_analisarSolicitacaoDiligencia_gerenciar";
	
	/** Representa o consultador de diligência */
	@Inject
	private ConsultadorDiligenciaMBean consultador;
	
	/** Responsável pela validação de dados de CPF e Senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/** Responsável pelas validações de regra de negócio referente a sub diligência */
	@EJB
	private ProcessadorSubDiligencia processadorSubDiligencia;
	
	/** Responsável pelas validaçoes de regra de negócio referente a diligência */
	@EJB
	private ProcessadorDiligencia processadorDiligencia;
	
	/** Representa a sub diligência para análise */
	private SubDiligencia subDiligencia;
	
	/** Indica o tipo de sub diligência */
	private long tipoSubDiligencia;
	
	/** Indica o retorno de solicitação de diligência pelo coordenador */
	private boolean retornarCoordArea;
	
	/** Indica a justificativa sobre o retorno de solicitação de diligência */
	private String justificativaRetorno;
	
	/** Indica se a diligência está expirada */
	private boolean diligenciaExpirada;
	
	/** Indica a justificativa de diligência expirada */
	private String justificativaDiligenciaExpirada;
	
	/** Responsável por realizar as ações de regra de negócio referente a proposta de programa */
	@EJB
	private ProcessadorPropostaPrograma processadorPropostaPrograma;
	
	/** Responsável por realizar as ações de regra de negócio referente a clientela */
	@EJB
	private ProcessadorContextoAvaliacao processadorClientela;
	
	/**
	 * Construtor padrão
	 */
	public AnaliseSolicitacaoDiligenciaMBean() {
		reset();
	}
	
	/**
	 * Inicializa os dados
	 */
	private void reset(){
		subDiligencia = null;
		tipoSubDiligencia = 0;
		retornarCoordArea = false;
		
		diligenciaExpirada = false;
		justificativaDiligenciaExpirada = null;
	}
	
	@Override
	public void setDiligencia(AbstractDiligencia abstractDiligencia)
			throws Exception {
		checkTransacao(TRANSACAO);
		setObj(abstractDiligencia);
		if(obj.getSubDiligencias() != null && !obj.getSubDiligencias().isEmpty()){
			
			for (SubDiligencia sub : obj.getSubDiligencias()){
				
				sub.setDocumentos(getGenericDao().findByField(DiligenciaDocumento.class, "subDiligencia.id", sub.getId()));
				sub.setHistorico(getGenericDao().findByField(SituacaoSubDiligencia.class, "subDiligencia.id", sub.getId(), "dataCadastro","DESC" ));

			}
		}
	}

	@Override
	public String iniciarConsulta() throws Exception {
		
		reset();
		consultador.reset();
		consultador.setOperacao(false);
		consultador.setConsultador(this);
		inicializarConsultadorPorModulo();

		consultador.setSituacoes(new ArrayList<Long>());
		
		return consultador.consultar();
	}

	@Override
	public String iniciarOperacaoDiligencia() throws Exception {
		
		reset();
		consultador.reset();
		consultador.setOperacao(true);
		consultador.setTextoOperacao("Analisar");
		consultador.setConsultador(this);
		
		inicializarConsultadorPorModulo();
		
		return consultador.consultar() + "?isConsultar=" + getParameterBoolean("isConsultar");
	}
	
	public long getQtdAnalisaDiligenciaCoordArea() throws Exception{
		reset();
		consultador.reset();
		consultador.setOperacao(true);
		consultador.setTextoOperacao("Analisar");
		consultador.setConsultador(this);
		
		inicializarConsultadorPorModulo();
		
		
		return consultador.getQtdAnalisaDiligenciaCoordArea();
	}

	@Override
	public String finalizarOperacaoDiligencia() throws Exception {
		checkTransacao(TRANSACAO);
		iniciarOperacao();
		setTiposDiligencia();
		return redirect(FORM);
	}
	
	/**
	 * Responsável por inicializar os dados de consultador
	 */
	private void inicializarConsultadorPorModulo(){
		List<Long> situacoes = new ArrayList<Long>();
		List<AreaAvaliacao> area = new ArrayList<AreaAvaliacao>();
		
		if (getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA){
			area.add(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao());
			situacoes.add(TipoSituacaoSubDiligencia.PENDENTE_ANALISE_COORD_AREA);
			consultador.setListaAreaAvaliacao(area);
			consultador.setExibirAreaCombo(true);
			consultador.setAreaAvaliacao(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao());
			consultador.setBloquearArea(true);
			consultador.setCheckArea(true);
			consultador.setSituacoes(situacoes);
		} else if (getModuloAtual() == Modulo.GESTAO_CURSOS_NOVOS){
			situacoes.add(TipoSituacaoSubDiligencia.PENDENTE_ANALISE_CAPES);
			consultador.setExibirAreaCombo(false);
			consultador.setBloquearArea(false);
			consultador.setCheckArea(false);
			consultador.setSituacoes(situacoes);
		}
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	private boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		if (getAcessoCoordArea()){
			
			if (retornarCoordArea)
				ValidatorUtil.validateRequired(justificativaRetorno, "Parecer", lista);
			else
				ValidatorUtil.validateRequired(obj.getDiligencia().getJustificativa(), "Justificativa", lista);
		}else{
			ValidatorUtil.validateRequired(obj.getDiligencia().getJustificativa(), "Parecer", lista);
			ValidatorUtil.validateMaxCaracteres(obj.getDiligencia().getJustificativa(), 4000, "Parecer", lista);
		}
		
		
		confirm.validate(lista);
		
		if (lista.isEmpty())
			return true;
		else {
			addMensagens(lista);
			return false;
		}
		
	}
	
	/**
	 * Método responsável em aprovar a solicitação de diligência
	 * 
	 * @return
	 * @throws Exception
	 */
	public String aprovar() throws Exception{
		checkTransacao(TRANSACAO);
		
		if (!validate())
			return null;
		
		subDiligencia.setDiligencia(obj.getDiligencia());
		
		if(getAcessoGestorDAV()) {
			if (obj.isDiligenciaProposta()){
				if (!((DiligenciaProposta) obj).getProposta().getSituacao().getTipo().isEmDiligencia()) {
					((DiligenciaProposta) obj).getProposta().setJustificativa("Proposta Entrou em Diligência.");
					 processadorPropostaPrograma.atualizarSituacao(((DiligenciaProposta) obj).getProposta(), TipoSituacaoProposta.EM_DILIGENCIA);
//					 processadorClientela.inativarPropostaClientela(((DiligenciaProposta) obj).getProposta(), obj.getDiligencia().getTipoEtapa().getId()); 
				}
			}
		}
		
		if (getAcessoCoordArea())
			processadorSubDiligencia.atualizarSituacaoSubDiligencia(subDiligencia, obj, TipoSituacaoSubDiligencia.PENDENTE_ANALISE_CAPES, getModuloAtual());
		else {
			if (subDiligencia.getTipoSubDiligencia().isSubDiligenciaVisita())
				processadorSubDiligencia.atualizarSituacaoSubDiligencia(subDiligencia, obj, TipoSituacaoSubDiligencia.SOLICITACAO_APROVADO_CAPES, getModuloAtual());
			else {
				processadorSubDiligencia.atualizarSituacaoSubDiligencia(subDiligencia, obj, TipoSituacaoSubDiligencia.ENVIADA, getModuloAtual());
			}
		}
		
		addMensagemInformacao("Solicitação de Diligência Aprovada com Sucesso!");
		
		obj.getDiligencia().setJustificativa(null);
		
		removerTipoDiligencia(tipoSubDiligencia);
		tipoSubDiligencia = 0;
		subDiligencia = null;
		if (getTiposSubDiligencia().isEmpty()){
			return iniciarOperacaoDiligencia();
		}
		
		return FORM;
	}
	
	/**
	 * Método responsável em recusar a solicitação de diligência
	 * 
	 * @return
	 * @throws Exception
	 */
	public String recusar() throws Exception{
		checkTransacao(TRANSACAO);
		
		if (!validate())
			return null;
		
		subDiligencia.setDiligencia(obj.getDiligencia());
		
		if (getAcessoCoordArea())
			processadorSubDiligencia.atualizarSituacaoSubDiligencia(subDiligencia, obj, TipoSituacaoSubDiligencia.SOLICITACAO_RECUSADA_COORD_AREA, getModuloAtual());
		else {
			processadorSubDiligencia.atualizarSituacaoSubDiligencia(subDiligencia, obj, TipoSituacaoSubDiligencia.SOLICITACAO_RECUSADO_CAPES, getModuloAtual());
		}
		
		addMensagemInformacao("Solicitação de Diligência Recusada com Sucesso!");
		
		obj.getDiligencia().setJustificativa(null);
		
		removerTipoDiligencia(tipoSubDiligencia);
		tipoSubDiligencia = 0;
		subDiligencia = null;
		if (getTiposSubDiligencia().isEmpty()){
			return iniciarOperacaoDiligencia();
		}
		
		return FORM;
	}
	
	/**
	 * Método responsável em retornar ao coordenador de área a solicitação de diligência
	 * 
	 * @return
	 * @throws Exception
	 */
	public String retornar() throws Exception{
		checkTransacao(TRANSACAO);
		
		if (!validate())
			return null;
		
		subDiligencia.setDiligencia(obj.getDiligencia());
		
		if (getAcessoCoordArea()){
			if (retornarCoordArea){
				subDiligencia.setDiligencia(obj.getDiligencia());
				subDiligencia.getDiligencia().setJustificativa(justificativaRetorno);
				processadorSubDiligencia.atualizarSituacaoSubDiligencia(subDiligencia, obj, TipoSituacaoSubDiligencia.SOLICITACAO_RETORNADO_COORD_AREA, getModuloAtual());
			}
		}else {
			processadorSubDiligencia.atualizarSituacaoSubDiligencia(subDiligencia, obj, TipoSituacaoSubDiligencia.SOLICITACAO_RETORNADO_CAPES, getModuloAtual());
		}
		
		addMensagemInformacao("Solicitação de Diligência Retornada ao Consultor com Sucesso!");
		
		obj.getDiligencia().setJustificativa(null);
		
		removerTipoDiligencia(tipoSubDiligencia);
		tipoSubDiligencia = 0;
		subDiligencia = null;
		if (getTiposSubDiligencia().isEmpty()){
			return iniciarOperacaoDiligencia();
		}
		
		return FORM;
	}
	
	/**
	 * Método responsável por selecionar uma sub diligência
	 * 
	 * @param e
	 * @throws ArqException
	 * @throws SQLException 
	 * @throws IOException 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public void selecionarSubDiligencia(ValueChangeEvent e) throws ArqException, ConfiguracaoAmbienteException, IOException, SQLException{
		
		long idSub = (long) e.getNewValue();
		
		if (idSub !=0) {
			for (SubDiligencia sub : obj.getSubDiligencias()){
				if (sub.getId() == idSub){
					subDiligencia = sub;
					if (getAcessoCoordArea()){
						SituacaoSubDiligencia sitAnt = getDao(SubDiligenciaDao.class).findSituacaoAnteriorSubDiligencia(subDiligencia.getId());
						String just = null;
						
						if (ValidatorUtil.isNotEmpty(sitAnt) && sitAnt.getTipo().isPrazoRespostaExpirado()){
							diligenciaExpirada = true;
							justificativaDiligenciaExpirada = sub.getSituacaoSubDiligencia().getDescricao();
							just = getDao(SubDiligenciaDao.class).findJustificativaConsultorBySubDiligencia(subDiligencia.getId(), TipoSituacaoSubDiligencia.PENDENTE_ANALISE_CAPES);
						} else{
							diligenciaExpirada = false;
							justificativaDiligenciaExpirada = null;
							just = sub.getSituacaoSubDiligencia().getDescricao();
						}
						
						obj.getDiligencia().setJustificativa(just);
					}
					break;
				}
			}
		} else {
			subDiligencia = null;
			obj.getDiligencia().setJustificativa(null);
		}
		
	}
	
	/**
	 * Lista os tipos de sub diligência
	 */
	private void setTiposDiligencia() {
		List<SelectItem> itens = new ArrayList<SelectItem>();
		if (ValidatorUtil.isNotEmpty(obj.getSubDiligencias())){
			
			for (SubDiligencia sub : obj.getSubDiligencias())
				itens.add(new SelectItem(sub.getId(), sub.getTipoSubDiligencia().getNome()));
			
		}
		setListaTiposSudDiligencia(itens);
	}
	
	public void checkRetornarCoordArea(ValueChangeEvent e){
		
		retornarCoordArea = (boolean) e.getNewValue();
		
	}
	
	public SubDiligencia getSubDiligencia() {
		return subDiligencia;
	}

	public void setSubDiligencia(SubDiligencia subDiligencia) {
		this.subDiligencia = subDiligencia;
	}

	public boolean getAcessoCoordArea(){
		return getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA;
	}
	
	public boolean getAcessoGestorDAV(){
		return getModuloAtual() == Modulo.GESTAO_CURSOS_NOVOS;
	}

	public long getTipoSubDiligencia() {
		return tipoSubDiligencia;
	}

	public void setTipoSubDiligencia(long tipoSubDiligencia) {
		this.tipoSubDiligencia = tipoSubDiligencia;
	}
	
	public boolean isAutorizado(){
		return getMBean(SegurancaMBean.class).isAutorizado(TRANSACAO);
	}

	public boolean isRetornarCoordArea() {
		return retornarCoordArea;
	}

	public void setRetornarCoordArea(boolean retornarCoordArea) {
		this.retornarCoordArea = retornarCoordArea;
	}

	public String getJustificativaRetorno() {
		return justificativaRetorno;
	}

	public void setJustificativaRetorno(String justificativaRetorno) {
		this.justificativaRetorno = justificativaRetorno;
	}

	public boolean isDiligenciaExpirada() {
		return diligenciaExpirada;
	}

	public void setDiligenciaExpirada(boolean diligenciaExpirada) {
		this.diligenciaExpirada = diligenciaExpirada;
	}

	public String getJustificativaDiligenciaExpirada() {
		return justificativaDiligenciaExpirada;
	}

	public void setJustificativaDiligenciaExpirada(
			String justificativaDiligenciaExpirada) {
		this.justificativaDiligenciaExpirada = justificativaDiligenciaExpirada;
	}
	
}
