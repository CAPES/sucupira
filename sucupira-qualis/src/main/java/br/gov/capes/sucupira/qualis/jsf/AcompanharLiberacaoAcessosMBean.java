package br.gov.capes.sucupira.qualis.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.qualis.dao.EventoClassificacaoDao;
import br.gov.capes.sucupira.qualis.dao.FaseEventoAreaDao;
import br.gov.capes.sucupira.qualis.dominio.AcompanhamentoLiberacao;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.FaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.SituacaoFaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.TipoSituacaoFaseEventoArea;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class AcompanharLiberacaoAcessosMBean extends SucupiraMBean<FaseEventoArea>{
	
	private final static String TRANSACAO = "qualis_liberarAcessoCoordenadorArea_gerenciar";
	
	private final static String LISTAGEM = "/gestao_qualis/acessoCoordenador/acompanhar/listaAcompanhamento";
	
	/** Indica o tipo de produção utilizado na consulta. */
	private TipoProducao tipoProducao;
	
	/** Indica o evento de classificação utilizado na consulta. */
	private EventoClassificacao evento;
	
	/** Indica a área de avaliação utilizada na consulta. */
	private AreaAvaliacao area;
	
	/** Indica a área de avaliação utilizada na consulta. */
	private long situacao;
	
	/** Indica se a consulta é pela área de avaliação. */
	private boolean checkArea;
	
	/** Indica se a consulta é pela situação. */
	private boolean checkSituacao;
	
	private List<AcompanhamentoLiberacao> acompanhamento;
	
	/**
	 * Construtor padrão.
	 */
	public AcompanharLiberacaoAcessosMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos.
	 */
	private void reset(){
		checkArea = false;
		checkSituacao = false;
		
		tipoProducao = new TipoProducao();
		evento = new EventoClassificacao();
		area = new AreaAvaliacao();
		situacao = 0;
		
		acompanhamento = new ArrayList<AcompanhamentoLiberacao>();
	}
	
	/**
	 * Responsável por redirecionar para a alteração dos documentos.
	 * 
	 * @return
	 */
	public String iniciar(){
		checkTransacao(TRANSACAO);
		
		reset();
		
		return redirect(LISTAGEM);
	}
	
	/**
	 * Responsável por realizar a consulta dos documentos de classificação.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String consultar() throws DAOException{
		erros = new ListaMensagens();
		
		long idArea = 0;
		long idSituacao = 0;
		
		ValidatorUtil.validateRequired(tipoProducao, "Tipo de Produção", erros);
		ValidatorUtil.validateRequired(evento, "Evento de Classificação", erros);
		
		if(checkArea){
			ValidatorUtil.validateRequiredFiltroBusca(area, "Área de Avaliação", erros);
			idArea = area.getId();
		}
		
		if(checkSituacao){
			ValidatorUtil.validateRequiredFiltroBusca(situacao, "Situação", erros);
			idSituacao = situacao;
		}
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return LISTAGEM;
		}
		
		acompanhamento = findAcompanhamentoLiberacaoAcessoCoordenador(evento.getId(), idArea, tipoProducao.getId(), idSituacao);
		
		if(ValidatorUtil.isEmpty(acompanhamento))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(LISTAGEM);
	}
	
	/**
	 * Responsável por recuperar o acompanhamento das fases de acordo com o evento e área.
	 * 
	 * @param idEvento
	 * @param idArea
	 * @param idTipoProducao
	 * @return
	 */
	private List<AcompanhamentoLiberacao> findAcompanhamentoLiberacaoAcessoCoordenador(long idEvento, Long idArea, long idTipoProducao, long idSituacao){
		List<FaseEventoArea> fases = getDao(FaseEventoAreaDao.class).findFasesAllSituacoes(evento.getId(), idArea, tipoProducao.getId());
		
		acompanhamento = new ArrayList<AcompanhamentoLiberacao>();
		
		for(FaseEventoArea f : fases){
			AcompanhamentoLiberacao a = new AcompanhamentoLiberacao();
			a.setFase(f);
			a.setSituacao(f.getHistorico().get(0));
			
			if(f.getHistorico().size() > 1){
				SituacaoFaseEventoArea situacao = f.getHistorico().get(1);
				
				if(situacao.getTipo().isErroLiberacaoCoordenador())
					a.setSituacao(situacao);
			}
			
			if(idSituacao == 0 || isLiberado(idSituacao, a.getSituacao().getTipo().getId()) || isOutraSituacao(idSituacao, a.getSituacao().getTipo().getId()))
				acompanhamento.add(a);
		}
		
		return acompanhamento;
	}
	
	public boolean isLiberado(long idSituacaoConsulta, long idSituacao){
		return idSituacaoConsulta != 0
			&& idSituacaoConsulta != TipoSituacaoFaseEventoArea.LIBERANDO_ACESSO
			&& idSituacaoConsulta != TipoSituacaoFaseEventoArea.ERRO_LIBERACAO_COORDENADOR
			&& idSituacaoConsulta != TipoSituacaoFaseEventoArea.ABERTO
			&& idSituacao != TipoSituacaoFaseEventoArea.LIBERANDO_ACESSO
			&& idSituacao != TipoSituacaoFaseEventoArea.ERRO_LIBERACAO_COORDENADOR
			&& idSituacao != TipoSituacaoFaseEventoArea.ABERTO;
	}
	
	public boolean isOutraSituacao(long idSituacaoConsulta, long idSituacao){
		return idSituacaoConsulta != 0 && idSituacaoConsulta != TipoSituacaoFaseEventoArea.AGUARDANDO_LIBERACAO_COORDENADOR && idSituacaoConsulta == idSituacao;
	}
	
	/**
	 * Responsável por recuperar todos os eventos de classificação.
	 * 
	 * @return
	 */
	public Collection<SelectItem> getEventos(){
		if(ValidatorUtil.isNotEmpty(tipoProducao))
			return toSelectItens(getDao(EventoClassificacaoDao.class).findEventosClassificacaoAtivosByTipoProducao(tipoProducao.getId()), "id", "nome");
		else
			return toSelectItens(new ArrayList<EventoClassificacao>(), "id", "nome");
	}
	
	/**
	 * Responsável por recuperar todas as áreas de avaliação de um evento de classificação.
	 * 
	 * @return
	 */
	public Collection<SelectItem> getAreasAvaliacao(){
		if(ValidatorUtil.isNotEmpty(evento))
			return toSelectItens(getDao(FaseEventoAreaDao.class).findAreasByEvento(evento.getId()), "id", "nome");
		else
			return toSelectItens(new ArrayList<AreaAvaliacao>(), "id", "nome");
	}
	
	public Collection<SelectItem> getSituacoes(){
		TipoSituacaoFaseEventoArea t1 = new TipoSituacaoFaseEventoArea(TipoSituacaoFaseEventoArea.ABERTO);
		t1.setNome("ACESSO NÃO LIBERADO");
		
		TipoSituacaoFaseEventoArea t2 = new TipoSituacaoFaseEventoArea(TipoSituacaoFaseEventoArea.LIBERANDO_ACESSO);
		t2.setNome("EM PROCESSO DE LIBERAÇÃO");
		
		TipoSituacaoFaseEventoArea t3 = new TipoSituacaoFaseEventoArea(TipoSituacaoFaseEventoArea.ERRO_LIBERACAO_COORDENADOR);
		t3.setNome("ERRO NA LIBERAÇÃO");
		
		TipoSituacaoFaseEventoArea t4 = new TipoSituacaoFaseEventoArea(TipoSituacaoFaseEventoArea.AGUARDANDO_LIBERACAO_COORDENADOR);
		t4.setNome("LIBERADO PARA O COORDENADOR");
		
		List<TipoSituacaoFaseEventoArea> tipos = new ArrayList<TipoSituacaoFaseEventoArea>();
		tipos.add(t1);
		tipos.add(t2);
		tipos.add(t3);
		tipos.add(t4);
		
		return toSelectItens(tipos, "id", "nome");
	}

	public TipoProducao getTipoProducao() {
		return tipoProducao;
	}

	public void setTipoProducao(TipoProducao tipoProducao) {
		this.tipoProducao = tipoProducao;
	}

	public EventoClassificacao getEvento() {
		return evento;
	}

	public void setEvento(EventoClassificacao evento) {
		this.evento = evento;
	}

	public AreaAvaliacao getArea() {
		return area;
	}

	public void setArea(AreaAvaliacao area) {
		this.area = area;
	}

	public boolean isCheckArea() {
		return checkArea;
	}

	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
	}

	public List<AcompanhamentoLiberacao> getAcompanhamento() {
		return acompanhamento;
	}

	public void setAcompanhamento(List<AcompanhamentoLiberacao> acompanhamento) {
		this.acompanhamento = acompanhamento;
	}

	public long getSituacao() {
		return situacao;
	}

	public void setSituacao(long situacao) {
		this.situacao = situacao;
	}

	public boolean isCheckSituacao() {
		return checkSituacao;
	}

	public void setCheckSituacao(boolean checkSituacao) {
		this.checkSituacao = checkSituacao;
	}
	
}