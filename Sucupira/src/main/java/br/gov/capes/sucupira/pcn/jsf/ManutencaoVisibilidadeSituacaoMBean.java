package br.gov.capes.sucupira.pcn.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dao.EventoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.pcn.dao.CalendarioCursosNovosDao;
import br.gov.capes.sucupira.pcn.dominio.CalendarioCursosNovos;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.dominio.VisibilidadeTipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorVisibilidadeSituacao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

/**
 * Responsável por realizar a manutenção da visibilidade das situações das 
 * propostas de programa/curso
 * 
 * @author Alysson Lima
 *
 */

@Named
@SessionScoped
public class ManutencaoVisibilidadeSituacaoMBean extends SucupiraMBean {
	
	private static final String TRANSACAO = "cursosNovos_visibilidadeSitPropostas_gerenciar";
	
	private static final String LISTAGEM = "/cursos_novos/proposta/permissaoVisibilidade/manutencaoVisibilidade";
	
	/** Responsável pelo processamento de visualização de propostas */
	@EJB
	private ProcessadorVisibilidadeSituacao processador;
	
	private CalendarioCursosNovos calendarioEvento;
	
	private Evento evento;
	
	private List<VisibilidadeTipoSituacaoProposta> situacaoCalendario;
	
	private List<CalendarioCursosNovos> listaCalendarios;
	
	private List<Evento> listaEventos;
	
	public ManutencaoVisibilidadeSituacaoMBean() {
		inicializar();
	}
	
	/**
	 * Inicializa as variáveis
	 */
	public void inicializar(){
		evento = new Evento();
		calendarioEvento = new CalendarioCursosNovos();
		situacaoCalendario = new ArrayList<VisibilidadeTipoSituacaoProposta>();
		listaCalendarios = new ArrayList<CalendarioCursosNovos>();
		listaEventos = new ArrayList<Evento>();
	}
	
	/**
	 * Exibe os tipos de situação cadastrados e seu status de visibilidade
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String iniciar() throws DAOException{
		checkTransacao(TRANSACAO);
		
		inicializar();

		listaEventos.addAll(getDao(EventoDao.class).findEventosSubmissaoAPCN());
		
		return redirect(LISTAGEM);
	}
	
	public void eventoSelecionado(ValueChangeEvent e) throws DAOException{
		Long idEvento = (Long) e.getNewValue();
		
		if (ValidatorUtil.isNotEmpty(idEvento)){
			evento = getGenericDao().findByPrimaryKey(Evento.class, idEvento);
			listaCalendarios = getDao(CalendarioCursosNovosDao.class).findGeral(null,evento.getId(),null,null,null);
		} else {
			evento = new Evento();
			calendarioEvento = new CalendarioCursosNovos();
			situacaoCalendario = new ArrayList<VisibilidadeTipoSituacaoProposta>();
			listaCalendarios = new ArrayList<CalendarioCursosNovos>();
		}
	}
	
	public void calendarioEventoSelecionado(ValueChangeEvent e) throws DAOException{
		
		Long idCalendario = (Long) e.getNewValue();
		
		if (ValidatorUtil.isNotEmpty(idCalendario)){
			calendarioEvento = getGenericDao().findByPrimaryKey(CalendarioCursosNovos.class, idCalendario);
			situacaoCalendario = getGenericDao().findByField(VisibilidadeTipoSituacaoProposta.class, "calendario.id", idCalendario, "tipo.nome", "ASC");
			
			if (ValidatorUtil.isEmpty(situacaoCalendario)){
				List<TipoSituacaoProposta> situacoes = getGenericDao().findAll(TipoSituacaoProposta.class,"nome","ASC");
				
				situacaoCalendario = new ArrayList<VisibilidadeTipoSituacaoProposta>();
				for (TipoSituacaoProposta tipo : situacoes){
					VisibilidadeTipoSituacaoProposta visibi = new VisibilidadeTipoSituacaoProposta();
					visibi.setCalendario(calendarioEvento);
					visibi.setTipo(tipo);
					visibi.setVisivel(tipo.isVisivel());
					visibi.setDescricaoVisivel(tipo.isVisivel());
					
					situacaoCalendario.add(visibi);
				}
				
			} else {
				List<TipoSituacaoProposta> situacoes = getGenericDao().findAll(TipoSituacaoProposta.class,"nome","ASC");
				
				if (situacoes.size() != situacaoCalendario.size()){
					situacaoCalendario = processador.igualarSituacoes(calendarioEvento);
				}
			}
			
		} else {
			situacaoCalendario = new ArrayList<VisibilidadeTipoSituacaoProposta>();
			calendarioEvento = new CalendarioCursosNovos();
		}
	}
	
	/**
	 * Realiza a alteração da visibilidade da situação de proposta de programa
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public String alterar() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO);
		
		processador.alterar(situacaoCalendario);
		
		addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "A visibilidade das Situações de Proposta");
		
		return null;
	}
	
	public Collection<SelectItem> getCalendariosEvento(){
		return toSelectItens(listaCalendarios, "id", "denominacao");
	}
	
	public Collection<SelectItem> getEventos(){
		return toSelectItens(listaEventos, "id", "denominacao");
	}
	
	/**
	 * Verifica se o autor possui autorização para visualizar e alterar a visibilidade 
	 * das situações de proposta
	 * 
	 * @return
	 */
	public boolean isAutorizado(){
		return getMBean(SegurancaMBean.class).isAutorizado(TRANSACAO);
	}

	public CalendarioCursosNovos getCalendarioEvento() {
		return calendarioEvento;
	}

	public void setCalendarioEvento(CalendarioCursosNovos calendarioEvento) {
		this.calendarioEvento = calendarioEvento;
	}

	public List<VisibilidadeTipoSituacaoProposta> getSituacaoCalendario() {
		return situacaoCalendario;
	}

	public void setSituacaoCalendario(
			List<VisibilidadeTipoSituacaoProposta> situacaoCalendario) {
		this.situacaoCalendario = situacaoCalendario;
	}

	public List<CalendarioCursosNovos> getListaCalendarios() {
		return listaCalendarios;
	}

	public void setListaCalendarios(List<CalendarioCursosNovos> listaCalendarios) {
		this.listaCalendarios = listaCalendarios;
	}

	public Evento getEvento() {
		return evento;
	}

	public void setEvento(Evento evento) {
		this.evento = evento;
	}

}