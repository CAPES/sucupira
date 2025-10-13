package br.gov.capes.sucupira.qualis.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.qualis.dao.ClassificacaoVeiculoDao;
import br.gov.capes.sucupira.qualis.dao.ComissaoClientelaQualisDao;
import br.gov.capes.sucupira.qualis.dao.FaseEventoAreaDao;
import br.gov.capes.sucupira.qualis.dominio.ClassificacaoVeiculo;
import br.gov.capes.sucupira.qualis.dominio.ComissaoClientelaQualis;
import br.gov.capes.sucupira.qualis.dominio.ConsultorSubtipoProducao;
import br.gov.capes.sucupira.qualis.dominio.DocumentoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.FaseEventoArea;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class VisualizaClassificacaoMBean extends SucupiraMBean<ClassificacaoVeiculo>{
	
	private final static String VIEW = "/gestao_qualis/visualizarClassificacao/viewClassificacaoVeiculos";
	
	private final static String VIEW_PRODUCAO = "/gestao_qualis/visualizarClassificacao/producao/viewClassificacaoProducoes";
	
	/** Responsável pelas operações de arquivo */
	@Inject
	private ArquivoMBean arquivoMBean;
	
	private VisualizaClassificacao visualizador;
	
	/** Indica o evento de classificação utilizado na consulta. */
	private EventoClassificacao evento;
	
	/** Indica a área de avaliação selecionar para o estorno da classificação dos veículos. */
	private AreaAvaliacao area;
	
	/** Indica o subtipo de produção selecionado para o estorno da classificação dos veículos. */
	private SubtipoProducao subtipoProducao;
	
	private List<SubtipoProducao> subtipos;
	
	/** Indica o Tipo de produção selecionada */
	private TipoProducao tipoProducao;
	
	private Collection<Long> situcoes;
	
	private List<ComissaoClientelaQualis> comissao;
	
	private List<ConsultorSubtipoProducao> consultoresProducao;
	
	private List<ClassificacaoVeiculo> classificacoes;
	
	private List<ConsultorSubtipoProducao> consultores;
	
	private Arquivo criteriosAvaliacao;
	
	/**
	 * Construtor padrão.
	 */
	public VisualizaClassificacaoMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos.
	 */
	public void reset(){
		evento = new EventoClassificacao();
		area = new AreaAvaliacao();
		subtipoProducao = new SubtipoProducao();
		
		comissao = new ArrayList<ComissaoClientelaQualis>();
		
		classificacoes = new ArrayList<ClassificacaoVeiculo>();
		
		criteriosAvaliacao = null;
		
		setPaginacao(new PaginacaoListagem(1));
		
		setConsultoresProducao(new ArrayList<ConsultorSubtipoProducao>());
	}
	
	/**
	 * Visualiza os dados da classificação do veículo.
	 * 
	 * @param a
	 * @return
	 * @throws Exception 
	 */
	public String visualizar() throws Exception{
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(subtipoProducao, "Tipo de Produção", erros);
		ValidatorUtil.validateRequired(evento, "Evento de Classificação", erros);
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return null;
		}
		
		subtipoProducao = getGenericDao().findByPrimaryKey(subtipoProducao);
		evento = getGenericDao().findByPrimaryKey(evento);
		area = getGenericDao().findByPrimaryKey(area);
		
		comissao = getDao(ComissaoClientelaQualisDao.class).findByEventoArea(evento.getId(), area.getId(), null);
		
		setPaginacao(new PaginacaoListagem(1));
		
		carregarDadosListagem();
		
		recuperaDocumentos();
		
		return redirect(VIEW);
	}
	
	@Override
	public void carregarDadosListagem() throws DAOException{
		if(ValidatorUtil.isNotEmpty(situcoes))
			classificacoes = getDao(ClassificacaoVeiculoDao.class).findGeral(null, null, null, null, area.getId(), evento.getId(), subtipoProducao.getId(), situcoes, false, new ArrayList<Long>(), getPaginacao());
	}
	
	public List<ConsultorSubtipoProducao> getConsultores() {
		return consultores;
	}

	public void setConsultores(List<ConsultorSubtipoProducao> consultores) {
		this.consultores = consultores;
	}

	public String voltar(){
		return visualizador.voltar();
	}
	
	private void recuperaDocumentos() throws DAOException {
		if(ValidatorUtil.isNotEmpty(area) && ValidatorUtil.isNotEmpty(evento)){
			FaseEventoArea faseEventoArea = getDao(FaseEventoAreaDao.class).findByAreaEvento(area.getId(), evento.getId());
			
			List<DocumentoClassificacao> documentos = getGenericDao().findByField(DocumentoClassificacao.class, "faseEventoArea.id", faseEventoArea.getId());
			
			for(DocumentoClassificacao d : documentos){
				Arquivo arquivo = null;
				
				try {
					arquivo = arquivoMBean.getArquivo(d.getIdDocumento());
				} catch (Exception e) {
					e.printStackTrace();
				}
				
				if(ValidatorUtil.isNotEmpty(arquivo) && arquivo.getTipo() == TipoDocumento.CRITERIOS_AVALIACAO_QUALIS){
					criteriosAvaliacao = arquivo;
					return;
				}
			}
		}
	}
	
	public boolean existeDocumento(){
		return criteriosAvaliacao != null;
	}

	public VisualizaClassificacao getVisualizador() {
		return visualizador;
	}

	public void setVisualizador(VisualizaClassificacao visualizador) {
		this.visualizador = visualizador;
	}

	public List<ComissaoClientelaQualis> getComissao() {
		return comissao;
	}

	public void setComissao(List<ComissaoClientelaQualis> comissao) {
		this.comissao = comissao;
	}

	public List<ClassificacaoVeiculo> getClassificacoes() {
		return classificacoes;
	}

	public void setClassificacoes(List<ClassificacaoVeiculo> classificacoes) {
		this.classificacoes = classificacoes;
	}	

	public Arquivo getCriteriosAvaliacao() {
		return criteriosAvaliacao;
	}

	public void setCriteriosAvaliacao(Arquivo criteriosAvaliacao) {
		this.criteriosAvaliacao = criteriosAvaliacao;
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

	public SubtipoProducao getSubtipoProducao() {
		return subtipoProducao;
	}

	public void setSubtipoProducao(SubtipoProducao subtipoProducao) {
		this.subtipoProducao = subtipoProducao;
	}

	public Collection<Long> getSitucoes() {
		return situcoes;
	}

	public void setSitucoes(Collection<Long> situcoes) {
		this.situcoes = situcoes;
	}

	public TipoProducao getTipoProducao() {
		return tipoProducao;
	}

	public void setTipoProducao(TipoProducao tipoProducao) {
		this.tipoProducao = tipoProducao;
	}

	public List<ConsultorSubtipoProducao> getConsultoresProducao() {
		return consultoresProducao;
	}

	public void setConsultoresProducao(List<ConsultorSubtipoProducao> consultoresProducao) {
		this.consultoresProducao = consultoresProducao;
	}

	public List<SubtipoProducao> getSubtipos() {
		return subtipos;
	}

	public void setSubtipos(List<SubtipoProducao> subtipos) {
		this.subtipos = subtipos;
	}

}