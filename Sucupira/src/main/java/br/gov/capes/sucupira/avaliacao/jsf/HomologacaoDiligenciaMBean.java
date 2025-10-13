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
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.avaliacao.dao.DiligenciaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.DiligenciaDocumento;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.SubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorDiligenciaVisita;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorSubDiligencia;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

/**
 * Bean responsável por centralizar as ações referente à homologação de Diligências
 * 
 * @author Taeko Elias
 *
 */
@Named
@SessionScoped
public class HomologacaoDiligenciaMBean extends AbstractDiligenciaMBean implements ConsultadorDiligencia{

	private static final String FORM_PRO_REITOR = "/avaliacao/diligencia/formHomologacaoProReitor";
	
	private static final String TRANSACAO = "cursosNovos_homologarDiligencia_gerenciar";
	
	/** Representa o consultador de diligência */
	@Inject
	private ConsultadorDiligenciaMBean consultador;
	
	/** Representa a validação de dados de CPF e Senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/** Realiza as validações de regra de negócio referente a sub diligência */
	@EJB
	private ProcessadorSubDiligencia processadorSubDiligencia;
	
	/** Realiza as validações de regra de negócio referente a sub diligência de visita */
	@EJB
	private ProcessadorDiligenciaVisita processadorDiligenciaVisita;
	
	/** Indica a situação da Diligência */
	private List<Long> situacoes;
	
	/** Indica uma sub diligência */
	private SubDiligencia subDiligencia;
	
	/** Indica o tipo de uma sub diligência */
	private long tipoSubDiligencia;
	
	/**
	 * Construtor padrão
	 */
	public HomologacaoDiligenciaMBean() {
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		situacoes = new ArrayList<Long>();
		subDiligencia = null;
		tipoSubDiligencia = 0;
	}
	

	@Override
	public String iniciarOperacaoDiligencia() throws Exception {
		
		if(getModuloAtual() == Modulo.PORTAL_PRO_REITOR)
			return listarHomologarProReitor();
		
		return null;
	}

	@Override
	public String finalizarOperacaoDiligencia() throws Exception {
		checkTransacao(TRANSACAO);
		setTiposDiligencia();
		return redirect(FORM_PRO_REITOR);
	}
	
	@Override
	public String iniciarConsulta() throws Exception{
		reset();
		
		consultador.reset();
		consultador.setSituacoes(getSituacoesConsultaPorModulo());
		consultador.setOperacao(false);
		consultador.setExibirComboIes(true);
		consultador.setExibirAreaCombo(false);
		
		boolean variasIes = getUsuarioLogado().getProReitor().getInstituicoes().size() > 1;
		
		consultador.setDisabledIes(!variasIes);
		consultador.setCheckIes(!variasIes);
		consultador.setIes(variasIes ? new InstituicaoEnsino() : getUsuarioLogado().getProReitor().getInstituicoes().get(0));
		consultador.setListaIes(getUsuarioLogado().getProReitor().getInstituicoes());
		
		consultador.setExibeAreaAvaliacaoSubmissao(true);
		
		return consultador.consultar();
	}
	
	@Override
	public void setDiligencia(AbstractDiligencia abstractDiligencia) throws DAOException, ConfiguracaoAmbienteException, IOException, SQLException {
		obj = abstractDiligencia;
		if(obj.getSubDiligencias() != null && !obj.getSubDiligencias().isEmpty()){
			
			for (SubDiligencia sub : obj.getSubDiligencias()){
				
				sub.setDocumentos(getGenericDao().findByField(DiligenciaDocumento.class, "subDiligencia.id", sub.getId()));
				sub.setHistorico(getGenericDao().findByField(SituacaoSubDiligencia.class, "subDiligencia.id", sub.getId(), "dataCadastro","DESC" ));

			}
		}
	}

	/**
	 * Responsável por listar os tipos de sub diligência
	 */
	private void setTiposDiligencia() {
		List<SelectItem> itens = new ArrayList<SelectItem>();
		if (ValidatorUtil.isNotEmpty(obj.getSubDiligencias())){
			
			for (SubDiligencia sub : obj.getSubDiligencias())
				itens.add(new SelectItem(sub.getId(), sub.getTipoSubDiligencia().getNome()));
			
		}
		setListaTiposSudDiligencia(itens);
	}
	
	/**
	 * Método responsável por verificar se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	private boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getDiligencia().getJustificativa(), "Observação", lista);
		ValidatorUtil.validateMaxCaracteres(obj.getDiligencia().getJustificativa(), 4000, "Observação", lista);
		
		confirm.validate(lista);
		
		if (lista.isEmpty())
			return true;
		else {
			addMensagens(lista);
			return false;
		}
		
	}
	
	/**
	 * Método responsável por chancelar uma Diligência
	 * 
	 * @return
	 * @throws Exception
	 */
	public String homologarDiligencia() throws Exception{
		checkTransacao(TRANSACAO);
		if (!validate())
			return null;
		
		iniciarOperacao();
		
		subDiligencia.setDiligencia(obj.getDiligencia());
		
		if (subDiligencia.getTipoSubDiligencia().isSubDiligenciaVisita())
			processadorDiligenciaVisita.homologarSubDiligenciaVisita(subDiligencia, obj, getModuloAtual());
		else
			processadorSubDiligencia.atualizarSituacaoSubDiligencia(subDiligencia, obj, TipoSituacaoSubDiligencia.PENDENTE_HOMOLOGACAO_COORD_AREA,getModuloAtual());
		
		finalizarOperacao();
		
		addMensagemInformacao("Resposta à diligência homologada com sucesso.");
		
		obj.getDiligencia().setJustificativa(null);
		
		removerTipoDiligencia(tipoSubDiligencia);
		tipoSubDiligencia = 0;
		subDiligencia = null;
		if (getTiposSubDiligencia().isEmpty()){
			return iniciarOperacaoDiligencia();
		}
		
		return FORM_PRO_REITOR;
	}
	
	/**
	 * Método responsável por retornar uma resposta referente à diligência
	 * 
	 * @return
	 * @throws Exception
	 */
	public String retornarDiligencia() throws Exception{
		checkTransacao(TRANSACAO);
		if (!validate())
			return null;
		
		iniciarOperacao();
		
		subDiligencia.setDiligencia(obj.getDiligencia());
		processadorSubDiligencia.atualizarSituacaoSubDiligencia(subDiligencia, obj, TipoSituacaoSubDiligencia.RETORNADO_PRO_REITOR,getModuloAtual());
		
		finalizarOperacao();
		
		addMensagemInformacao("Resposta à diligência retornada com sucesso.");
		
		obj.getDiligencia().setJustificativa(null);
		
		removerTipoDiligencia(tipoSubDiligencia);
		tipoSubDiligencia = 0;
		subDiligencia = null;
		if (getTiposSubDiligencia().isEmpty()){
			return iniciarOperacaoDiligencia();
		}
		
		return FORM_PRO_REITOR;
	}
	
	/**
	 * Método responsável por homologar um Pró Reitor
	 * 
	 * @return
	 * @throws Exception
	 */
	private String listarHomologarProReitor() throws Exception{
		
		reset();
		consultador.reset();
		consultador.setSituacoes(getSituacoesListagemPorModulo());
		consultador.setOperacao(true);
		consultador.setTextoOperacao("Selecionar");
		consultador.setConsultador(this);
		consultador.setExibirComboIes(true);
		
		boolean variasIes = getUsuarioLogado().getProReitor().getInstituicoes().size() > 1;
		
		consultador.setDisabledIes(!variasIes);
		consultador.setCheckIes(!variasIes);
		consultador.setIes(variasIes ? new InstituicaoEnsino() : getUsuarioLogado().getProReitor().getInstituicoes().get(0));
		consultador.setListaIes(getUsuarioLogado().getProReitor().getInstituicoes());
		
		consultador.setExibeAreaAvaliacaoSubmissao(true);
		
		return consultador.consultar();
	}
	
	/**
	 * Método responsável por selecionar uma sub diligência
	 * 
	 * @param e
	 * @throws ArqException
	 */
	public void selecionarSubDiligencia(ValueChangeEvent e) throws ArqException{
		
		long idSub = (long) e.getNewValue();
		
		if (idSub !=0) {
			for (SubDiligencia sub : obj.getSubDiligencias()){
				if (sub.getId() == idSub){
					subDiligencia = sub;
					break;
				}
			}
		} else {
			subDiligencia = null;
		}
		
	}
	
	/**
	 * Responsável por retornar o número de homologações
	 * 
	 * @return
	 */
	public Long getQntHomologacoes(){
		return getDao(DiligenciaDao.class).qntDiligenciasPendenteHomologacaoProReitor(SucupiraUtil.getIdsObjetos(getUsuarioLogado().getProReitor().getInstituicoes()));
	}
	
	/**
	 * Método responsável por listar as situações das homologações
	 * 
	 * @return
	 */
	private List<Long> getSituacoesListagemPorModulo(){
		situacoes = new ArrayList<Long>();
		
		if (getModuloAtual() == Modulo.PORTAL_PRO_REITOR){
			situacoes.add(TipoSituacaoSubDiligencia.PENDENTE_HOMOLOGACAO_PROREITOR);
		}
		
		return situacoes;
	}
	
	/**
	 * Método responsável por retornar a situação da homologação
	 * 
	 * @return
	 */
	private List<Long> getSituacoesConsultaPorModulo(){
		situacoes = new ArrayList<Long>();
		
		if (getModuloAtual() == Modulo.PORTAL_PRO_REITOR){
			situacoes.add(TipoSituacaoSubDiligencia.RETORNADO_PRO_REITOR);
			situacoes.add(TipoSituacaoSubDiligencia.PENDENTE_HOMOLOGACAO_PROREITOR);
			situacoes.add(TipoSituacaoSubDiligencia.PENDENTE_HOMOLOGACAO_COORD_AREA);
			situacoes.add(TipoSituacaoSubDiligencia.ENVIADA);
			situacoes.add(TipoSituacaoSubDiligencia.SOLICITACAO_APROVADO_CAPES);
			situacoes.add(TipoSituacaoSubDiligencia.AGUARDANDO_DEFINICAO_DATA_VISITA);
			situacoes.add(TipoSituacaoSubDiligencia.DESACORDO_DATA_VISITA);
		}
		
		return situacoes;
	}

	public SubDiligencia getSubDiligencia() {
		return subDiligencia;
	}

	public void setSubDiligencia(SubDiligencia subDiligencia) {
		this.subDiligencia = subDiligencia;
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
	
}