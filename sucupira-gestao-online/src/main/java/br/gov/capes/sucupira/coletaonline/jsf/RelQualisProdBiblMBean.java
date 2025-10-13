package br.gov.capes.sucupira.coletaonline.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.factory_dao.facade.FacadeFabricaDao;
import br.gov.capes.comum.factory_dominio.facade.FacadeFabricaDominio;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.EstratoAdapter;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoRelatorioDtoDao;
import br.gov.capes.sucupira.coletaonline.dao.RelatorioProducaoBibliograficaDtoDao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.relatorios.util.RelatorioProducaoBibliograficaDto;

@Named
@SessionScoped
public class RelQualisProdBiblMBean extends ProgramaIesMBean {
	
	private static final String FORM_CONSULTA = "/coleta_online/relatorios/relatorioQualisProdBibl/formRelatorioQualisProdBibl";
	private static final String RELATORIO = "/coleta_online/relatorios/relatorioQualisProdBibl/relatorioQualisProdBibl";
	private static final String TRANSACAO = "coletaOnline_relatorioProducaoQualis_visualizar";
	
	private boolean checkEstrato;
	
	private Long ano;
	private EstratoAdapter estratoForm;
	private List<EstratoAdapter> listaEstratos;
	
	private List<EstratoAdapter> comboEstratos;
	private List<RelatorioProducaoBibliograficaDto> producoes;
	
	private String nomeIes;
	private String nomePrograma;
	private String areaAvaliacao;
	
	/** Indica o tipo de Relatório que será gerado (HTML, PDF, XLS) */
	private String tipoExibicaoRelatorio;
	
	public String entrarFormRelatorio() {
		checkTransacao(TRANSACAO);
		reset();
		return redirect(FORM_CONSULTA);
	}
	
	private void reset() {
		checkEstrato = false;
		
		ano = getAnoAtual().longValue();
		estratoForm = new FacadeFabricaDominio().getFabricaQualis().newEstrato();
		listaEstratos = new ArrayList<EstratoAdapter>();
		
		comboEstratos = new ArrayList<EstratoAdapter>();
		producoes = new ArrayList<RelatorioProducaoBibliograficaDto>();
		
		nomeIes = "";
		nomePrograma = "";
		areaAvaliacao = "";
		
		tipoExibicaoRelatorio = "html";
	}
	
	public String gerarRelatorio() throws DAOException, ConfiguracaoAmbienteException, IOException {
		checkTransacao(TRANSACAO);
		
		if(!validate())
			return null;
		
		realizarConsulta();
		
		if(ValidatorUtil.isEmpty(producoes)) {
			addMensagemAviso("Não foi possível gerar o relatório com os dados informados.");
			return null;
		}
		
		areaAvaliacao = producoes.get(0).getAreaAvaliacao();
		
		if(tipoExibicaoRelatorio.equals("xls"))
			return gerarXLS();
		
		return redirect(RELATORIO);
	}
	
	private boolean validate() {
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequiredFiltroBusca(ano, "Ano", lista);
		
		if(checkEstrato)
			ValidatorUtil.validateRequired(listaEstratos, "Estrato", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	public void realizarConsulta() throws DAOException, ConfiguracaoAmbienteException {
		List<Long> idsEstratos = new ArrayList<Long>();
		for (EstratoAdapter est : listaEstratos) {
			idsEstratos.add(est.getId());
		}
		
		boolean apenasQuadrienio = getDao(ProducaoRelatorioDtoDao.class).anoPossuiEventoQualisQuadrienio(ano);
		producoes = getDao(RelatorioProducaoBibliograficaDtoDao.class).findProducoesByPrograma(ano, getUsuarioLogado().getPrograma().getId(), idsEstratos, apenasQuadrienio);
		
		nomeIes = getUsuarioLogado().getIes().getNomeSigla();
		nomePrograma = getUsuarioLogado().getPrograma().getNome();
	}
	
	private String gerarXLS() throws IOException {
		
		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[]{"Ano", "Instituição de Ensino", "Programa", "Área de Avaliação", "ISSN", "Título da Produção", "Título do Periódico",
				"Área de Concentração", "Linha de Pesquisa", "Projeto de Pesquisa", "Autor Principal", "Categoria do Autor", "Estrato" 
				});
		
		for (RelatorioProducaoBibliograficaDto p : producoes) {
			linhas.add(new String[] {String.valueOf(p.anoProducao), p.nomeIes, p.nomePrograma, p.areaAvaliacao, p.cdVeiculo, p.nomeProducao, p.tituloPadronizado, 
					p.areaConcentracao, p.linhaPesquisa, p.projeto, p.nomeAutor, p.tipoRelacionamento, p.siglaEstrato});
		}
		
		return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
	}

	/**
	 * Adiciona um estrato a lista do filtro
	 * 
	 */
	public void adicionarEstrato(AjaxBehaviorEvent e) {
		if(ValidatorUtil.isNotEmpty(estratoForm)){
			checkEstrato = true;
			estratoForm = getGenericDao().findByPrimaryKey(estratoForm);
			if(!listaEstratos.contains(estratoForm))
				listaEstratos.add(estratoForm);
			estratoForm = new FacadeFabricaDominio().getFabricaQualis().newEstrato();
		}
	}
	
	/**
	 * Remove um estrato da lista do filtro
	 * 
	 * @param valorEstrato
	 */
	public void removerEstrato(EstratoAdapter estrato) {
		listaEstratos.remove(estrato);
	}
	
	public List<SelectItem> getComboEstratos() {
		comboEstratos = FacadeFabricaDao.getFabricaQualis().getIEstratoDao().findBySubTipo(SubtipoProducao.ARTIGO_EM_PERIODICO);
		return toSelectItens(comboEstratos, "id", "sigla");
	}
	
	public void setComboEstratos(List<EstratoAdapter> comboEstratos) {
		this.comboEstratos = comboEstratos;
	}

	public List<RelatorioProducaoBibliograficaDto> getProducoes() {
		return producoes;
	}

	public void setProducoes(List<RelatorioProducaoBibliograficaDto> producoes) {
		this.producoes = producoes;
	}

	public boolean isCheckEstrato() {
		return checkEstrato;
	}

	public void setCheckEstrato(boolean checkEstrato) {
		this.checkEstrato = checkEstrato;
	}

	public Long getAno() {
		return ano;
	}

	public void setAno(Long ano) {
		this.ano = ano;
	}

	public EstratoAdapter getEstratoForm() {
		return estratoForm;
	}

	public void setEstratoForm(EstratoAdapter estratoForm) {
		this.estratoForm = estratoForm;
	}

	public List<EstratoAdapter> getListaEstratos() {
		return listaEstratos;
	}

	public void setListaEstratos(List<EstratoAdapter> estratos) {
		this.listaEstratos = estratos;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

	public String getNomeIes() {
		return nomeIes;
	}

	public void setNomeIes(String nomeIes) {
		this.nomeIes = nomeIes;
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}

	public String getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(String areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

}