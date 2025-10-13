package br.gov.capes.sucupira.indicadores.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.enterprise.context.SessionScoped;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CollectionUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sae.dao.ConsultasSAEDao;
import br.gov.capes.sae.dominio.EventoSAE;
import br.gov.capes.sae.dominio.ModalidadeSAE;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.indicadores.dao.AcessoGlosaDao;
import br.gov.capes.sucupira.indicadores.dao.EventoGlosaDao;
import br.gov.capes.sucupira.indicadores.dao.FaseEventoGlosaAreaDao;
import br.gov.capes.sucupira.indicadores.dominio.AcessoGlosa;
import br.gov.capes.sucupira.indicadores.dominio.EventoGlosa;
import br.gov.capes.sucupira.indicadores.dominio.FaseEventoGlosaArea;
import br.gov.capes.sucupira.indicadores.dominio.TipoSituacaoFaseEventoGlosaArea;
import br.gov.capes.sucupira.indicadores.negocio.ProcessadorAcessoGlosa;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * 
 * @author Alysson Lima
 *
 */
@Named
@SessionScoped
public class AcessoGlosaMBean extends SucupiraMBean<AcessoGlosa> {

	private static final String TRANSACAO = "indicadores_glosarProducoes_gerenciar";
	
	private static final String INDEX = "/portais/coord_area/index";
	
	private static final String LIBERAR_ACESSO = "/indicadores/acesso_glosa/liberarAcesso";
	
	private static final String FORM_CONSULTORES = "/indicadores/acesso_glosa/formConsultoresGlosa";
	
	private static final String RESUMO = "/indicadores/acesso_glosa/resumoAcessoGlosa";
	
	@Inject
	private ProcessadorAcessoGlosa processador;	
	
	private boolean checkInstituicao;
	
	private InstituicaoEnsino ies;
	
	private List<InstituicaoEnsino> iesConsulta;
	
	/** Evento de glosa usado na consulta */	
	private EventoGlosa evento;
	
	/** Evento do SAE usado na consulta */
	private EventoSAE eventoSAE;
	
	private FaseEventoGlosaArea fase;
	
	/** Armazena em uma lista os eventos SAE. */
	private List<EventoSAE> listaEventosSAE;
			
	/** Armazena os consultores. */
	private Map<RelacionamentoPessoa, Boolean> checkedConsultores;
	
	/** Armazena os Programas. */
	private Map<Programa, Boolean> checkedProgramas;
	
	private Map<RelacionamentoPessoa, List<Programa>> associacoes;
	
	private Map<RelacionamentoPessoa, List<Programa>> associacoesRemovidas;
			
	private List<Long> idConsultores;
	
	private List<Long> idProgramas;
		
	public void reset(){
		
		checkInstituicao = false;
		ies = new InstituicaoEnsino();
		evento = new EventoGlosa();
		eventoSAE = new EventoSAE();
		fase = new FaseEventoGlosaArea();
		listaEventosSAE = new ArrayList<EventoSAE>();
		checkedConsultores = new HashMap<RelacionamentoPessoa, Boolean>();
		checkedProgramas = new HashMap<Programa, Boolean>();
		associacoes = new HashMap<RelacionamentoPessoa, List<Programa>>();
		associacoesRemovidas = new HashMap<RelacionamentoPessoa, List<Programa>>();		
		idConsultores = new ArrayList<Long>();
		idProgramas = new ArrayList<Long>();
		iesConsulta = new ArrayList<InstituicaoEnsino>();
	}
	
	
	public void resetAssociar() throws DAOException{
		checkedConsultores = new HashMap<RelacionamentoPessoa, Boolean>();
		checkedProgramas = new HashMap<Programa, Boolean>();
				
		listarConsultoresEvento();
	}
	
	public String iniciar() throws DAOException, ConfiguracaoAmbienteException{
		reset();
		
		listaEventosSAE = getDao(ConsultasSAEDao.class).findEvetosSAEByAreaAvaliacaoTipoComissao(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId(),
				ModalidadeSAE.QUALIS, false);
		
		return redirect(LIBERAR_ACESSO);
	}
	
	
	public String avancarConsultores() throws DAOException, ConfiguracaoAmbienteException{
		if(!validateDadoGerais())
			return null;
				
		evento = getDao(EventoGlosaDao.class).findByPrimaryKey(EventoGlosa.class, evento.getId());
		eventoSAE = getDao(ConsultasSAEDao.class).findEventoSAEByEventoSAE(eventoSAE.getId());
		fase = getDao(FaseEventoGlosaAreaDao.class).findByAreaEvento(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId(), evento.getId());
		
		preencherAssociacoesExistentes();
				
		
		return redirect(FORM_CONSULTORES);
	}
	
	public void preencherAssociacoesExistentes(){
		List<AcessoGlosa> acessosConsultores = getDao(AcessoGlosaDao.class).findByFase(fase);
		associacoes = new HashMap<RelacionamentoPessoa, List<Programa>>();
				
		for(AcessoGlosa a: acessosConsultores){
			if(!associacoes.containsKey(a.getConsultor())){
				associacoes.put(a.getConsultor(), new ArrayList<Programa>());
				idConsultores.add(a.getConsultor().getId());
			}
			
			associacoes.get(a.getConsultor()).add(a.getPrograma());			
			idProgramas.add(a.getPrograma().getId());	
			
		}
		
	}
		
	public String avancarResumo(){
				
		return redirect(RESUMO);
	}
	
	public String cadastrarAcesso() throws NegocioException, DAOException{
		
		processador.liberarAcessoConsultor(fase, associacoes, associacoesRemovidas);
				
		addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Acessos");
		
		return redirect(INDEX);
	}
		
	public String voltarDadosGerais(){
		return redirect(LIBERAR_ACESSO);
	}
	
	public String voltarConsultores(){
		return redirect(FORM_CONSULTORES);
	}
	
	/**
	 * Responsável por selecionar o Evento SAE associado a clientela.
	 * 
	 * @param e
	 * @throws DAOException 
	 */
	public void selecionaEventoSAE(ValueChangeEvent e) throws DAOException{
		Long idEvento = (Long)e.getNewValue();
		if(idEvento != null){
			eventoSAE.setId(idEvento);
			
			listarConsultoresEvento();
		}else
			checkedConsultores = new HashMap<RelacionamentoPessoa, Boolean>();
	}
	
	public boolean validateDadoGerais(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(evento.getId(), "Evento de Glosa", lista);
		ValidatorUtil.validateRequired(eventoSAE.getId(), "Evento SAE", lista);
						
		if(!lista.isEmpty())
			addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por listar os consultores associados a um evento do sae.
	 * 
	 * @throws DAOException
	 */
	public void listarConsultoresEvento() throws DAOException{
		
		if(eventoSAE.getId() != 0){
			checkedConsultores = new HashMap<RelacionamentoPessoa, Boolean>();
							
			
			List<PessoaFisica> consultoresSae = getDao(ConsultasSAEDao.class).findConsultoresByIdEvento(eventoSAE.getId());
			List<RelacionamentoPessoa> listaConsultoresSae = null;
			
			if (ValidatorUtil.isNotEmpty(consultoresSae))
				listaConsultoresSae = getDao(RelacionamentoPessoaDao.class).findMaisRecenteByPessoasTipoSubPapelTipoSuperPapelTipoRelacionamento(SucupiraUtil.getIdsObjetos(consultoresSae),TipoPapelPessoa.CONSULTOR,TipoPapelPessoa.REFERENCIA_CONSULTOR,TipoRelacionamentoPessoa.CONSULTORIA);
			
			for(RelacionamentoPessoa r : listaConsultoresSae){
				checkedConsultores.put(r, false);
			}
			
			
		}else
			checkedConsultores = new HashMap<RelacionamentoPessoa, Boolean>();
	
		buscaProgramas();		
	}
	
	
	public void buscaProgramas(){
		
		erros = new ListaMensagens();
		long idIes = 0l;
		
		if(checkInstituicao){
			ValidatorUtil.validateRequiredFiltroBusca(ies.getId(), "Instituição de Ensino", erros);
			idIes = ies.getId();
		}
		
		if(!erros.isEmpty()){
			addMensagens(erros);
		}
				
		List<Programa> prog = getDao(ProgramaDao.class).findGeral(0, "", idIes, 0, getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId(), 0, 0, null);
		
		checkedProgramas = new HashMap<Programa, Boolean>();
		for(Programa p: prog){
			checkedProgramas.put(p, false);
		}
		
	}
	
	
	public String atualizarProgramasListagem() throws ConfiguracaoAmbienteException, Exception{
		
		buscaProgramas();
		
		return redirect(FORM_CONSULTORES);
	}
	
	public String associarConsultores() throws DAOException{
		if(!validateAssociar()){
			return null;			
		}
		
		List<Programa> programasSelecionados = new ArrayList<Programa>();
		for(Programa p: checkedProgramas.keySet()){
			if(checkedProgramas.get(p)){
				programasSelecionados.add(p);
				
				if(!idProgramas.contains(p.getId()))
					idProgramas.add(p.getId());
			}
		}
		
		for(RelacionamentoPessoa r : checkedConsultores.keySet()){
			if(checkedConsultores.get(r)){
				if(!associacoes.containsKey(r)){
					associacoes.put(r, programasSelecionados);
				} else {
					for(Programa p: associacoes.get(r)){
						if(!associacoes.get(r).contains(p))
							associacoes.get(r).add(p);
					}
				}
			}
		}
				
		resetAssociar();
		
		return FORM_CONSULTORES;
	}
	
	public String desassociarConsultores(RelacionamentoPessoa r){
		associacoesRemovidas.put(r, associacoes.get(r));
		associacoes.remove(r);
		
		for(Programa p: associacoesRemovidas.get(r)){
			if(!associacoes.containsValue(p))
				idProgramas.remove(p.getId());
		}
				
		return FORM_CONSULTORES;
	}
	
	public void removerPrograma(RelacionamentoPessoa r, Programa p){
		if(associacoesRemovidas.containsKey(r)){
			if(!associacoesRemovidas.get(r).contains(p))
				associacoesRemovidas.get(r).add(p);
		} else {
			associacoesRemovidas.put(r, new ArrayList<Programa>());
			associacoesRemovidas.get(r).add(p);
		}
		
		associacoes.get(r).remove(p);
		
		if(associacoes.get(r).isEmpty())
			associacoes.remove(r);
		
		if(!associacoes.containsValue(p))
			idProgramas.remove(p.getId());		
	}	
	
	public boolean validateAssociar(){
		boolean validate = true;
		
		if(!checkedConsultores.containsValue(true)){
			addMensagemAviso("É necessário selecionar pelo menos um consultor.");
			validate = false;
		}
		
		if(!checkedProgramas.containsValue(true)){
			addMensagemAviso("É necessário selecionar pelo menos um programa.");
			validate = false;
		}	
		
		return validate;
	}
	
	/**
	 * Método que verifica se uma pessoa listada na comissão é coordenador de área ou adjunto 
	 * e retorna o texto para preenchimento na listagem
	 * @param idPessoa
	 * @return
	 */
	public String isCoordenadorArea(long idPessoa){
		AreaAvaliacao area = getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao();
		
		if(ValidatorUtil.isNotEmpty(area.getCoordenador()) && idPessoa == area.getCoordenador().getId())
			return " (Coordenador de Área)";
		else if(ValidatorUtil.isNotEmpty(area.getAdjunto()) && idPessoa == area.getAdjunto().getId())
			return " (Coordenador Adjunto)";
		else if(ValidatorUtil.isNotEmpty(area.getAdjuntoProfissional()) && idPessoa == area.getAdjuntoProfissional().getId())					
			return " (Coordenador Adj. Profissional)";			
		
		return "";
	}
	
	/**
	 * Recupera todos os consultores associados ao evento.
	 * 
	 * @return
	 */
	public List<RelacionamentoPessoa> getConsultores(){
		if(ValidatorUtil.isNotEmpty(checkedConsultores))
			return CollectionUtil.toList(checkedConsultores.keySet());
		return new ArrayList<RelacionamentoPessoa>();
	}
	
	/**
	 * Responsável por recuperar todos os eventos de glosa de acordo com a área de avaliação do coordenador.
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getEventos() throws Exception {
		List<Long> idArea = new ArrayList<Long>();
		idArea.add(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId());
		
		List<Long> idTipoSitFase = new ArrayList<Long>();
		idTipoSitFase.add(TipoSituacaoFaseEventoGlosaArea.LIBERADO_COORDENADOR);
		
		return toSelectItens(getDao(EventoGlosaDao.class).findGeral(null, null, null, null, true, idArea, idTipoSitFase), "id", "nome");
	}
		
	/**
	 * Responsável por recuperar todos os Eventos registrados no SAE para o tipo de comissão
	 * 
	 * @return
	 * @throws DAOException
	 */
	public Collection<SelectItem> getEventosSAE() throws DAOException{
		return toSelectItens(listaEventosSAE, "id", "nmEvento");
	}
	
	public boolean isConsultorAdicionado(RelacionamentoPessoa r){
		return idConsultores.contains(r.getId());
	}
	
	public boolean isProgramaAdicionado(Programa p){
		return idProgramas.contains(p.getId());
	}
	
	public EventoGlosa getEvento() {
		return evento;
	}

	public void setEvento(EventoGlosa evento) {
		this.evento = evento;
	}

	public EventoSAE getEventoSAE() {
		return eventoSAE;
	}

	public void setEventoSAE(EventoSAE eventoSAE) {
		this.eventoSAE = eventoSAE;
	}

	public List<EventoSAE> getListaEventosSAE() {
		return listaEventosSAE;
	}

	public void setListaEventosSAE(List<EventoSAE> listaEventosSAE) {
		this.listaEventosSAE = listaEventosSAE;
	}
	
	public Map<RelacionamentoPessoa, Boolean> getCheckedConsultores() {
		return checkedConsultores;
	}

	public void setCheckedConsultores(Map<RelacionamentoPessoa, Boolean> checkedConsultores) {
		this.checkedConsultores = checkedConsultores;
	}

	public Map<Programa, Boolean> getCheckedProgramas() {
		return checkedProgramas;
	}

	public void setCheckedProgramas(Map<Programa, Boolean> checkedProgramas) {
		this.checkedProgramas = checkedProgramas;
	}

	public boolean isCheckInstituicao() {
		return checkInstituicao;
	}

	public void setCheckInstituicao(boolean checkInstituicao) {
		this.checkInstituicao = checkInstituicao;
	}

	public InstituicaoEnsino getIes() {
		return ies;
	}

	public void setIes(InstituicaoEnsino ies) {
		this.ies = ies;
	}

	public List<InstituicaoEnsino> getIesConsulta() {
		return iesConsulta;
	}

	public void setIesConsulta(List<InstituicaoEnsino> iesConsulta) {
		this.iesConsulta = iesConsulta;
	}

	public FaseEventoGlosaArea getFase() {
		return fase;
	}

	public void setFase(FaseEventoGlosaArea fase) {
		this.fase = fase;
	}

	public void setAssociacoes(Map<RelacionamentoPessoa, List<Programa>> associacoes) {
		this.associacoes = associacoes;
	}


	public Map<RelacionamentoPessoa, List<Programa>> getAssociacoesRemovidas() {
		return associacoesRemovidas;
	}


	public void setAssociacoesRemovidas(Map<RelacionamentoPessoa, List<Programa>> associacoesRemovidas) {
		this.associacoesRemovidas = associacoesRemovidas;
	}


	public Map<RelacionamentoPessoa, List<Programa>> getAssociacoes() {
		return associacoes;
	}
		
}
