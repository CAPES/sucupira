package br.gov.capes.sucupira.avaliacao.jsf.recurso;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.inject.Inject;
import javax.inject.Named;

import org.omnifaces.cdi.ViewScoped;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dao.RecursoAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.RecursoAvaliacaoPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.RecursoDao;
import br.gov.capes.sucupira.avaliacao.dominio.Recurso;
import br.gov.capes.sucupira.avaliacao.dominio.RecursoAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.StatusRecurso;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.mensagem.MensagemNegocioRecurso;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorRecurso;
import br.gov.capes.sucupira.pcn.dao.PropostaCursoDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ControladorListagemAreaAvaliacao;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

@Named
@ViewScoped
public class PublicarRecursoMBean extends SucupiraMBean implements ControladorListagemAreaAvaliacao{

	private static final String TRANSACAO = "gestaoRecurso_recursos_publicar";
	
	private static final String FORM = "/gestao_recursos/resultados/consultaRecursos";
	
	@EJB
	private ProcessadorRecurso processador;
	
	@Inject
	private RecursoDao recursoDao;
	
	@Inject
	private RecursoAvaliacaoProgramaDao recursoProgramaDao;
	
	@Inject
	private RecursoAvaliacaoPropostaDao recursoPropostaDao;
	
	@Inject
	private ConsultadorRecursoMBean controlador;
	
	@Inject
	private ControladorPaginacaoListagem controladorPaginacao;
	
	private Date dataPublicacao;
	
	private AreaAvaliacao area;
	
	private List<Recurso> listaRecursos;
	
	private List<Recurso> recursosSelecionados;
	
	@PostConstruct
	private void reset(){
		area = null;
		listaRecursos = null;
		recursosSelecionados = null;
		
		controladorPaginacao.setPaginacao(new PaginacaoListagem(1));
		controladorPaginacao.iniciarConversacao();
	}
	
	public PublicarRecursoMBean() {
		
	}

	public String inicia(){
		checkTransacao(TRANSACAO);
		iniciarConversacao();
		return FORM;
	}
	
	public String consulta() throws Exception{
		
		controlador.resetFiltoConsulta();
		listaRecursos = null;
		controladorPaginacao.setPaginacao(new PaginacaoListagem(1));
		
		if (!controlador.validate())
			return null;
		
		carregarDadosListagem();
		
		if (listaRecursos.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return null;
	}
	
	@Override
	public void carregarDadosListagem() throws Exception {
		if (controlador.getIdTipoConsulta() == TipoAvaliacao.AVALIACAO_DE_PROGRAMAS)
			listaRecursos = recursoProgramaDao.findGeral(controlador.getNumConsulta(), controlador.getAnoConsulta(), controlador.getStatusConsulta(), 
					controlador.getProcessoSeiConsulta(), controlador.getIdIesConsulta(), controlador.getIdProgramaConsulta(), controlador.getProgramaConsulta(), 
					controlador.getIdAreaConsulta(), controlador.getIdModalidadeConsulta(), controlador.getNotaConsulta(), controlador.isRecursoAlteracaoNotaConsulta(), 
					controladorPaginacao.getPaginacao());
		else if (controlador.getIdTipoConsulta() == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS){
			listaRecursos = recursoPropostaDao.findGeral(controlador.getNumConsulta(), controlador.getAnoConsulta(), controlador.getStatusConsulta(), 
					controlador.getProcessoSeiConsulta(), controlador.getIdIesConsulta(), controlador.getIdProgramaConsulta(), controlador.getProgramaConsulta(), 
					controlador.getIdAreaConsulta(), controlador.getIdModalidadeConsulta(), controlador.getNotaConsulta(), controlador.isRecursoAlteracaoNotaConsulta(), 0,
					controladorPaginacao.getPaginacao());
			
			if (!listaRecursos.isEmpty()){
				List<Long> ids = new ArrayList<>();
				for(Recurso r : listaRecursos){
					ids.add(((RecursoAvaliacaoProposta) r).getFichaProposta().getProposta().getId());
				}
				
				Map<Long, List<PropostaCurso>> mapaPropCurso = getDao(PropostaCursoDao.class).findPropostaCursoByProposta(ids);
				for(Recurso r : listaRecursos){
					for (PropostaCurso pc : mapaPropCurso.get(((RecursoAvaliacaoProposta) r).getFichaProposta().getProposta().getId())){
						if (pc.getGrauAcademico().isMestradoAcademicoOrProfissional())
							((RecursoAvaliacaoProposta) r).getFichaProposta().setPossuiMestrado(true);
						else if (pc.getGrauAcademico().isDoutoradoAcademicoOrProfissional())
							((RecursoAvaliacaoProposta) r).getFichaProposta().setPossuiDoutorado(true);
					}
				}
			}
		} else {
			listaRecursos = null;
		}
	}
	
	@Override
	public String selecionaAreaAvaliacao(AreaAvaliacao a) {
		area = CloneUtil.clone(a);
		
		controlador.init();
		controlador.setDisableCheckAreaAvaliacao(true);
		controlador.setCheckAreaAvaliacao(true);
		controlador.setDisableAreaAvaliacao(true);
		controlador.setAreaAvaliacao(area);
		controlador.setDisableCheckStatusRecurso(true);
		controlador.setCheckStatusRecurso(true);
		controlador.setDisableStatusRecurso(true);
		controlador.setStatusRecurso(StatusRecurso.CONSISTENTE);
		
		controlador.iniciarConversacao();
		return null;
	}

	@Override
	public List<AreaAvaliacao> getAreasAvaliacao() {
		return recursoDao.findAreaAvaliacaoRecursos();
	}

	public String avancarPublicacao(){
		
		if (!valida())
			return null;
		
		return null;
	}

	private boolean valida() {
		erros = new ListaMensagens();
		
		recursosSelecionados = controlador.getRecursosSelecionados();
		if (ValidatorUtil.isEmpty(recursosSelecionados))
			erros.addErro(MensagemNegocioRecurso.MSG026.getMsg());
		
		ValidatorUtil.validateCampoDate(dataPublicacao, "Data de Publicação", erros);
		
		if (!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		
		return true;
	}
	
	public String voltarListaAreas(){
		
		listaRecursos = null;
		recursosSelecionados = null;
		dataPublicacao = null;
		area = null;
		
		controlador.finalizarConversacao();
		controlador.init();
		
		return null;
	}
	
	public String voltarListagem(){
		
		recursosSelecionados = null;
		
		return null;
	}
	
	public String publicar() throws NegocioException{
		checkTransacao(TRANSACAO);
		
		if (!valida())
			return null;
		
		processador.publicar(recursosSelecionados, dataPublicacao);
		addMensagemInformacao(MensagemNegocioRecurso.MSG025.getMsg());
		
		controlador.finalizarConversacao();
		controladorPaginacao.finalizarConversacao();
		finalizarConversacao();
		return cancelar();
	}
	
	public boolean isAutorizado(){
		return getMBean(SegurancaMBean.class).isAutorizado(TRANSACAO);
	}
	
	public List<Recurso> getRecursosSelecionados() {
		return recursosSelecionados;
	}

	public void setRecursosSelecionados(List<Recurso> recursosSelecionados) {
		this.recursosSelecionados = recursosSelecionados;
	}

	public Date getDataPublicacao() {
		return dataPublicacao;
	}

	public void setDataPublicacao(Date dataPublicacao) {
		this.dataPublicacao = dataPublicacao;
	}

	public AreaAvaliacao getArea() {
		return area;
	}

	public void setArea(AreaAvaliacao area) {
		this.area = area;
	}

	public ConsultadorRecursoMBean getControlador() {
		return controlador;
	}

	public ControladorPaginacaoListagem getControladorPaginacao() {
		return controladorPaginacao;
	}

	public List<Recurso> getListaRecursos() {
		return listaRecursos;
	}

	public void setListaRecursos(List<Recurso> listaRecursos) {
		this.listaRecursos = listaRecursos;
	}

}
