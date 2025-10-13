package br.gov.capes.sucupira.avaliacao_producao;

import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.avaliacao_producao.dao.AvaliacaoProducaoIntelectualDao;
import br.gov.capes.sucupira.avaliacao_producao.dto.AvaliacaoDestaqueDto;
import br.gov.capes.sucupira.classificacao_producao.dao.EventoIndicacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@SessionScoped
public class VisualizacaoAvaliacaoDestaquesProducoesMBean extends SucupiraMBean<AvaliacaoDestaqueDto>  {

	private static final long serialVersionUID = -8236442198082032939L;
	
	private static final String LISTAGEM = "/visualizacaoAvaliacaoProducao/visualizacaoAvaliacaoDestaques";
	
	private boolean checkPrograma;
	private Programa programa;
	private long idEvento;
	private EventoIndicacaoDestaque evento;
	
	private boolean existeClientelaParaUsuario;
	
	private List<AreaAvaliacao> areas;
	private List<AvaliacaoDestaqueDto> producoes;
	
	@Inject
	private AvaliacaoProducaoIntelectualDao dao; 
	
	@Inject
	private EventoIndicacaoDestaqueDao eventoDao;
	
	private void reset() {
		checkPrograma = false;
		programa = new Programa();
		evento = new EventoIndicacaoDestaque();
		existeClientelaParaUsuario = false;
		areas = new ArrayList<>();
		producoes = new ArrayList<>();
		idEvento = 0l;
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
		getPaginacao().setQuantidadeRegistrosPagina(100);
	}
	
	public void init() {
		reset();
		
		Long idPessoa = getUsuarioLogado().getPessoaFisica().getId();
		
		areas = dao.getAreasUsuarioLogado(idPessoa);
		existeClientelaParaUsuario = !areas.isEmpty();
	}
	
	public String entrarListagem() throws Exception {
		init();
		
		if(!existeClientelaParaUsuario) {
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return "";
		}
		
		return redirect(LISTAGEM);
	}
	
	public String consultar() throws Exception { 
		getPaginacao().setPaginaAtual(1);
		
		if(!validateConsulta())
			return "";
			
		carregarDadosListagem();
		
		if(producoes.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(LISTAGEM);
	}

	private boolean validateConsulta() {
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		if(checkPrograma && programa.getId() == 0) {
			erros.addErro(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, "Programa"));
		}
		
		if(idEvento == 0)
			erros.addErro(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, "Evento de indicação"));
		
		if(!erros.isEmpty())		
			addMensagemErro(erros);
		
		return erros.isEmpty();
	}
	
	@Override
	public void carregarDadosListagem() throws Exception {
		
		evento = getGenericDao().findByPrimaryKey(EventoIndicacaoDestaque.class, idEvento);
		
		if (evento.getTipoEvento().isEventoIndicacaoEgresso()) {
            producoes = dao.consultarDestaquesEgresso(SucupiraUtil.getIdsObjetos(areas), checkPrograma ? programa.getId() : 0l, idEvento, getPaginacao());
        } else {
        	producoes = dao.consultarDestaquesProducoes(SucupiraUtil.getIdsObjetos(areas), checkPrograma ? programa.getId() : 0l, idEvento, getPaginacao());
        }
	}
	
	public List<SelectItem> getEventos() {
		return toSelectItens(eventoDao.findGeral(null, 0l, 0l, 0l, 0, null), "id", "nome");
	}
	
	public boolean isEventoEgresso() {
		return evento != null ? evento.getTipoEvento().isEventoIndicacaoEgresso() : false;
	}
	
	public boolean isEventoDocente() {
		return evento != null ? evento.getTipoEvento().isEventoIndicacaoDocente() : false;
	}
	
	public boolean isEventoCicloAvaliativo() {
		return evento != null ? evento.getTipoEvento().isEventoIndicacaoCicloAvaliativo() : false;
	}
	
	public boolean isEventoTcc() {
		return evento != null ? evento.getTipoEvento().isEventoIndicacaoTrabalhoConclusao() : false;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public boolean isExisteClientelaParaUsuario() {
		return existeClientelaParaUsuario;
	}

	public void setExisteClientelaParaUsuario(boolean existeClientelaParaUsuario) {
		this.existeClientelaParaUsuario = existeClientelaParaUsuario;
	}

	public List<AreaAvaliacao> getAreas() {
		return areas;
	}

	public void setAreas(List<AreaAvaliacao> areas) {
		this.areas = areas;
	}

	public long getIdEvento() {
		return idEvento;
	}

	public void setIdEvento(long idEvento) {
		this.idEvento = idEvento;
	}

	public List<AvaliacaoDestaqueDto> getProducoes() {
		return producoes;
	}

	public void setProducoes(List<AvaliacaoDestaqueDto> producoes) {
		this.producoes = producoes;
	}



}
