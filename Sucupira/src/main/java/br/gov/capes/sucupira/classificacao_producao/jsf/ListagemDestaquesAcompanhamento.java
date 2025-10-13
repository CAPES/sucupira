package br.gov.capes.sucupira.classificacao_producao.jsf;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.sucupira.classificacao_producao.dao.AcompanhamentoIndicacaoDestaquesDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.TipoEventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dto.AcompanhamentoIndicacaoDestaquesDto;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@SessionScoped
public class ListagemDestaquesAcompanhamento extends SucupiraMBean<AcompanhamentoIndicacaoDestaquesDto> {

	private static final long serialVersionUID = 1L;
	
	private static final String LISTAGEM_DESTAQUES = "/classificacao_producao/acompanhar_indicacao_destaques/listagemDestaques.xhtml";
	private static final String TRANSACAO = "sucupira_acompanhamentoIndicacaoDestaques_consultar";
	
	@Inject
	private AcompanhamentoIndicacaoDestaquesDao acompanhamentoDao;
	
	private long tipoEventoId;
	private long eventoId;
	private long idAreaAvaliacao;
	private long idIes;
	private long idPrograma;
	
	private List<AcompanhamentoIndicacaoDestaquesDto> destaques;
	
	@PostConstruct
	public void init() {
		
		checkTransacao(TRANSACAO);
		
		tipoEventoId = 0;
		eventoId = 0;
		idAreaAvaliacao = 0;
		idIes = 0;
		idPrograma = 0;
		
		destaques = new ArrayList<>();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM_DESTAQUES);
	}
	
	public String listarDestaques() throws Exception {
		
		if(isExisteParametro("tipoEventoId"))
			tipoEventoId = getParameterLong("tipoEventoId");
		
		if(isExisteParametro("eventoId"))
			eventoId = getParameterLong("eventoId");
		
		if(isExisteParametro("idIes"))
			idIes = getParameterLong("idIes");
		
		if(isExisteParametro("idPrograma"))
			idPrograma = getParameterLong("idPrograma");
		
		if(isExisteParametro("idAreaAvaliacao"))
			idAreaAvaliacao = getParameterLong("idAreaAvaliacao");
			
		if(tipoEventoId == 0 || eventoId == 0)
			return "";
		
		getPaginacao().setPaginaAtual(1);		
		
		carregarDadosListagem();
		return redirect(LISTAGEM_DESTAQUES);
	}
	
	@Override
	public void carregarDadosListagem() throws Exception {
		
		if(tipoEventoId == TipoEventoIndicacaoDestaque.INDICACAO_EGRESSO)
			destaques = acompanhamentoDao.findDestaquesEgressoByAreaAvaliacao(Arrays.asList(idAreaAvaliacao), eventoId, idIes, idPrograma, getPaginacao());
		else
			destaques = acompanhamentoDao.findDestaquesProducaoByAreaAvaliacao(Arrays.asList(idAreaAvaliacao), eventoId, idIes, idPrograma, getPaginacao());
	}
	
	public String getTitulo() {
		if(tipoEventoId == TipoEventoIndicacaoDestaque.INDICACAO_EGRESSO)
			return "Egressos destacados";
		else return "Produção intelectual / trabalho de conclusão destacados";
	}
	
	public String getTituloColuna() {
		if(tipoEventoId == TipoEventoIndicacaoDestaque.INDICACAO_EGRESSO)
			return "Nome do egresso";
		else return "Nome da produção / trabalho conclusão";
	}
	
	public String getTipoEvento() {
		if(tipoEventoId == 0)
			return "";
		
		TipoEventoIndicacaoDestaque tipo = getGenericDao().findByPrimaryKey(TipoEventoIndicacaoDestaque.class, tipoEventoId);
		return tipo.getNome();
	}
	
	public String getNomeEvento() {
		if(eventoId == 0)
			return "";

		EventoIndicacaoDestaque evento = getGenericDao().findByPrimaryKey(EventoIndicacaoDestaque.class, eventoId);
		return evento.getNome();
	}
	
	public String getAreaAvaliacao() {
		
		if(destaques.isEmpty())
			return "";
		
		String area = destaques.get(0).getNomeAreaAvaliacao(); 
		return area.substring(0,1).toUpperCase().concat(area.substring(1).toLowerCase());
	}
	
	public boolean isTcc(long idTipoProducao) {
		return idTipoProducao == TipoProducao.TRABALHO_CONCLUSAO && tipoEventoId != TipoEventoIndicacaoDestaque.INDICACAO_EGRESSO;
	}
	
	public boolean isProducao(long idTipoProducao) {
		return idTipoProducao != TipoProducao.TRABALHO_CONCLUSAO && tipoEventoId != TipoEventoIndicacaoDestaque.INDICACAO_EGRESSO;
	}
	
	public boolean isDestaqueDocente() {
		return tipoEventoId == TipoEventoIndicacaoDestaque.INDICACAO_DOCENTE;
	}
	
	public boolean isDestaqueEgresso() {
		return tipoEventoId == TipoEventoIndicacaoDestaque.INDICACAO_EGRESSO;
	}

	public long getTipoEventoId() {
		return tipoEventoId;
	}

	public void setTipoEventoId(long tipoEventoId) {
		this.tipoEventoId = tipoEventoId;
	}

	public long getEventoId() {
		return eventoId;
	}

	public void setEventoId(long eventoId) {
		this.eventoId = eventoId;
	}

	public long getIdAreaAvaliacao() {
		return idAreaAvaliacao;
	}

	public void setIdAreaAvaliacao(long idAreaAvaliacao) {
		this.idAreaAvaliacao = idAreaAvaliacao;
	}

	public long getIdIes() {
		return idIes;
	}

	public void setIdIes(long idIes) {
		this.idIes = idIes;
	}

	public long getIdPrograma() {
		return idPrograma;
	}

	public void setIdPrograma(long idPrograma) {
		this.idPrograma = idPrograma;
	}

	public List<AcompanhamentoIndicacaoDestaquesDto> getDestaques() {
		return destaques;
	}

	public void setDestaques(List<AcompanhamentoIndicacaoDestaquesDto> destaques) {
		this.destaques = destaques;
	}

}
