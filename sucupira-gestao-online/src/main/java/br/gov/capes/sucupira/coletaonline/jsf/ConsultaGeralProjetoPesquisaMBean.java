package br.gov.capes.sucupira.coletaonline.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.ControladorLimiteConsulta;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.arq.util.XlsUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.dao.NaturezaProjetoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoLinhaPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.SituacaoProjetoDao;
import br.gov.capes.sucupira.coletaonline.dominio.NaturezaProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoLinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.SituacaoProjeto;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * MBean responsável por controlar a consulta geral do projeto de pesquisa
 * 
 * @author Jusabe Samuel
 */
@Named
@ViewScoped
public class ConsultaGeralProjetoPesquisaMBean extends SucupiraMBean<ProjetoPesquisa>{
	
	public final static String TRANSACAO = "coletaOnline.consultaGeral.projetoPesquisa";
	
	public final static String LISTAGEM = "/coleta_online/consultaGeralProjetoPesquisa/listaConsultaGeralProjetoPesquisa";
	
	public final static String RELATORIOXLS = "xls";

	@Inject
	private ProjetoPesquisaDao projetoPesquisaDao;
	
	/** Representa o ano do projeto */
	private int ano;
	
	/** Representa a Instituição de Ensino */
	private InstituicaoEnsino instituicaoEnsino;
	
	/** Representa o programa de pós-graduação */
	private Programa programa;
	
	/** Representa a natureza do projeto de pesquisa */
	private NaturezaProjeto naturezaProjeto;
	
	/** Representa a situação do projeto de pesquisa */
	private SituacaoProjeto situacaoProjeto;
	
	/** Indica o período utilizado na consulta */
	private Date dataInicial, dataFinal;
	
	/** Filtros utilizados na consulta */
	private boolean checkInstituicao, checkPeriodo, checkPrograma, checkNatureza, checkSituacao, checkProjetoPesquisa, checkMembro, checkResponsavel;
	
	private List<SelectItem> programas, naturezas, situacoes;
	
	/** HasMap com o resultado da consulta referente ao projeto de pesquisa */
	private LinkedHashMap<InstituicaoEnsino, LinkedHashMap<Programa, ArrayList<ProjetoPesquisa>>> resultadoConsulta;
	
	/** Indica o nome do projeto de pesquisa */
	private String nomeProjetoPesquisa;
	
	/** Indica o membro participante do projeto */
	private String membroProjeto;
	
	/** Indica o membro responsável pelo projeto */
	private String responsavelProjeto;
	
	/** boleando que habilita o tipo de exportação de relatório*/
	private boolean exibirTipoRelatorio;
	
	/** Representa o tipo de reletário a ser exibido (XLS HTML) */
	private String tipoExibicaoRelatorio;
	
	/**
	 * Inicializador dos objetos
	 */
	@PostConstruct
	private void reset(){
		
		ano = CalendarUtil.getAnoAtual();
		instituicaoEnsino = new InstituicaoEnsino();
		programa = new Programa();
		dataFinal = null;
		dataInicial = null;
		
		checkInstituicao= false;
		checkPeriodo= false;
		checkPrograma= false;
		checkNatureza = false;
		checkSituacao = false;
		checkProjetoPesquisa = false;
		checkMembro = false;
		checkResponsavel = false;
		
		nomeProjetoPesquisa = "";
		responsavelProjeto = "";
		
		exibirTipoRelatorio = true;
		tipoExibicaoRelatorio = "html";
		
		programas = new ArrayList<SelectItem>();
		naturezas = toSelectItens(getDao(NaturezaProjetoDao.class).findAllAtivosProjetado(), "id", "nome");
		situacoes = toSelectItens(getDao(SituacaoProjetoDao.class).findAllAtivosProjetado(), "id", "nome");
		
		naturezaProjeto = new NaturezaProjeto();
		situacaoProjeto = new SituacaoProjeto();
		
		resultadoConsulta = new LinkedHashMap<InstituicaoEnsino, LinkedHashMap<Programa, ArrayList<ProjetoPesquisa>>>();
		
		setLimitacaoConsulta(new ControladorLimiteConsulta());
	}
	
	/**
	 * Responsável por redirecionar para a página da consulta
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public String irParaConsultar() throws ConfiguracaoAmbienteException, Exception{
		checkTransacao(TRANSACAO);
		return redirect(LISTAGEM);
	}
	
	/**
	 * Método responsável pela realização da consulta dos projetos de pesquisa
	 * @return
	 * @throws IOException
	 * @throws DAOException 
	 */
	public String consultar() throws IOException, DAOException{
		checkTransacao(TRANSACAO);
		
		if(!valitate()){
			return null;
		}
		
		resultadoConsulta = projetoPesquisaDao.findListagemProjetosPesquisaMap(	ano, 
																				checkProjetoPesquisa ? nomeProjetoPesquisa : null, 
																				0, 
																				0, 
																				checkNatureza ? naturezaProjeto.getId() : 0, 
																				checkSituacao ? situacaoProjeto.getId() : 0, 
																				checkPrograma ? programa.getId() : 0, 
																				checkInstituicao ? instituicaoEnsino.getId() : 0,
																				0,
																				checkMembro ? membroProjeto : null, 
																				checkResponsavel ? responsavelProjeto : null, 
																				null, 
																				getLimitacaoConsulta(), dataInicial, dataFinal);
		
		if(resultadoConsulta.isEmpty()) {
			
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			
		} else{

			preencherLinhaPesquisa(resultadoConsulta, ano);
			
			if(getTipoExibicaoRelatorio().equals(RELATORIOXLS)){
				gerarXLS();
			}else{
				if (getLimitacaoConsulta().getQuantidadeTotalRegistro() > getLimitacaoConsulta().getLimiteMaximoConsulta()){
					addMensagemAviso(MensagensArquitetura.LIMITE_MAXIMO_CONSULTA, getLimitacaoConsulta().getLimiteMaximoConsulta());
				}
			}
			
		}
		
		return null;
	}

	/**
	 * Preenche as linhas de pesquisa dos projetos
	 * @param mapaConsulta
	 * @param ano
	 */
	private void preencherLinhaPesquisa(LinkedHashMap<InstituicaoEnsino, LinkedHashMap<Programa, ArrayList<ProjetoPesquisa>>> mapaConsulta, int ano) {
		Collection<ProjetoPesquisa> projetos = new ArrayList<>();
		for(InstituicaoEnsino ies : mapaConsulta.keySet()) {
			for(Programa programa : mapaConsulta.get(ies).keySet()){
				projetos.addAll(mapaConsulta.get(ies).get(programa));
			}
		}
		HashMap<ProjetoPesquisa, ProjetoLinhaPesquisa> mapaProjetoLinha = getDao(ProjetoLinhaPesquisaDao.class).findByProjetoPesquisaAno(SucupiraUtil.getIdsObjetos(projetos), ano);
		for(ProjetoPesquisa projeto : projetos){
			ProjetoLinhaPesquisa projetoLinhaPesquisa = mapaProjetoLinha.get(projeto);
			if(projetoLinhaPesquisa != null){
				projeto.setLinhaPesquisa(projetoLinhaPesquisa.getLinhaPesquisa());
			}
		}
	}

	/**
	 * Valida os campos dos dados referentes ao projeto de pesquisa
	 * 
	 * @return
	 */
	private boolean valitate() {
		checkTransacao(TRANSACAO);
		
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(ano, "Ano", lista);
				
		if(checkInstituicao)
			ValidatorUtil.validateRequiredFiltroBusca(instituicaoEnsino, "Instituição", lista);
		
		if(checkPrograma)
			ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", lista);
		
		if(checkMembro)
			ValidatorUtil.validateRequiredFiltroBusca(membroProjeto, "Membro do Projeto de Pesquisa", lista);
		
		if(checkResponsavel)
			ValidatorUtil.validateRequiredFiltroBusca(responsavelProjeto, "Responsável pelo Projeto de Pesquisa", lista);
		
		if(checkNatureza)
			ValidatorUtil.validateRequiredFiltroBusca(naturezaProjeto, "Natureza do Projeto", lista);
			
		if(checkSituacao)
			ValidatorUtil.validateRequiredFiltroBusca(situacaoProjeto, "Situação do Projeto", lista);
		
		if(checkPeriodo){
			ValidatorUtil.validaDatasNoPeriodoInformado(dataInicial, dataFinal, "Período", lista);
			if(!ValidatorUtil.isEmpty(dataFinal))
				ValidatorUtil.validaOrdemTemporalDatas(dataInicial, dataFinal, true, "Período", lista);
		}
		
		if(checkProjetoPesquisa)
			ValidatorUtil.validateRequiredFiltroBusca(nomeProjetoPesquisa, "Projeto de Pesquisa", lista);
		
		if(!checkInstituicao && 
				!checkPrograma && 
				!checkProjetoPesquisa && 
				!checkMembro && 
				!checkResponsavel && 
				!checkNatureza && 
				!checkSituacao && 
				!checkPeriodo)
			lista.addErro("Selecione pelo menos um dos campos de busca");
				
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Método utilizado por retorna a listagem de Programa associados a IES selecionada.
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws Exception
	 */
	public void atualizarProgramas(AjaxBehaviorEvent a) throws ConfiguracaoAmbienteException, Exception{
		checkInstituicao = true;
		if(instituicaoEnsino != null && instituicaoEnsino.getId() != 0)
			programas = toSelectItens(getDao(ProgramaDao.class).findByIES(instituicaoEnsino.getId(), null, false), "id", "descricao");
		else
			programas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
	}
	
	
	/**
	 * Responsável por gerar o relatório em xls    
	 * 
	 * @return
	 * @throws IOException
	 */
	private void gerarXLS() throws IOException {
		
		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[]{
				"Sigla da IES", "Nome da IES", 
				"Código do Programa", "Nome do Programa", 
				"Nome", "Linha de Pesquisa", "Área de Concentração", 
				"Natureza do Projeto", "Data de início", "Situação"
		});
		
		for(InstituicaoEnsino ies : resultadoConsulta.keySet()) {
			for(Programa programa : resultadoConsulta.get(ies).keySet()){
				for (ProjetoPesquisa proj : resultadoConsulta.get(ies).get(programa)){
					linhas.add(new String[]{
							ies.getSgInstituicaoEnsino(),
							ies.getNmPessoa(),
							programa.getCodigo(),
							programa.getNome(),
							proj.getNome(),
							proj.getNomeLinhaPesquisa(),
							proj.getNomeAreaConcentracao(),
							proj.getNatureza().getNome(),
							StringUtil.formataData(proj.getDataInicio()),
							proj.getSituacaoAno().getSituacao().getNome()
					});
				}
			}
		}
		
		SucupiraTempFile relatorio = XlsUtil.gerarXLSFile(linhas);
		realizarDownloadArquivo(relatorio, "xls", "relatorio_projeto_pesquisa");
	}

	/**
	 * Verifica se o programa é em rede
	 * 
	 * @return
	 */
	public boolean isProgramaRede(){
		return getDadosAcesso().isProgramaRede();
	}
	
	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public NaturezaProjeto getNaturezaProjeto() {
		return naturezaProjeto;
	}

	public void setNaturezaProjeto(NaturezaProjeto naturezaProjeto) {
		this.naturezaProjeto = naturezaProjeto;
	}

	public SituacaoProjeto getSituacaoProjeto() {
		return situacaoProjeto;
	}

	public void setSituacaoProjeto(SituacaoProjeto situacaoProjeto) {
		this.situacaoProjeto = situacaoProjeto;
	}

	public Date getDataInicial() {
		return dataInicial;
	}

	public void setDataInicial(Date dataInicial) {
		this.dataInicial = dataInicial;
	}

	public Date getDataFinal() {
		return dataFinal;
	}

	public void setDataFinal(Date dataFinal) {
		this.dataFinal = dataFinal;
	}

	public boolean isCheckInstituicao() {
		return checkInstituicao;
	}

	public void setCheckInstituicao(boolean checkInstituicao) {
		this.checkInstituicao = checkInstituicao;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public boolean isCheckNatureza() {
		return checkNatureza;
	}

	public void setCheckNatureza(boolean checkNatureza) {
		this.checkNatureza = checkNatureza;
	}

	public boolean isCheckSituacao() {
		return checkSituacao;
	}

	public void setCheckSituacao(boolean checkSituacao) {
		this.checkSituacao = checkSituacao;
	}

	public List<SelectItem> getProgramas() {
		return programas;
	}

	public void setProgramas(List<SelectItem> programas) {
		this.programas = programas;
	}

	public List<SelectItem> getNaturezas() {
		return naturezas;
	}

	public void setNaturezas(List<SelectItem> naturezas) {
		this.naturezas = naturezas;
	}

	public List<SelectItem> getSituacoes() {
		return situacoes;
	}

	public void setSituacoes(List<SelectItem> situacoes) {
		this.situacoes = situacoes;
	}

	public LinkedHashMap<InstituicaoEnsino, LinkedHashMap<Programa, ArrayList<ProjetoPesquisa>>> getResultadoConsulta() {
		return resultadoConsulta;
	}

	public void setResultadoConsulta(
			LinkedHashMap<InstituicaoEnsino, LinkedHashMap<Programa, ArrayList<ProjetoPesquisa>>> resultadoConsulta) {
		this.resultadoConsulta = resultadoConsulta;
	}

	public boolean isCheckProjetoPesquisa() {
		return checkProjetoPesquisa;
	}

	public void setCheckProjetoPesquisa(boolean checkProjetoPesquisa) {
		this.checkProjetoPesquisa = checkProjetoPesquisa;
	}

	public String getNomeProjetoPesquisa() {
		return nomeProjetoPesquisa;
	}

	public void setNomeProjetoPesquisa(String nomeProjetoPesquisa) {
		this.nomeProjetoPesquisa = nomeProjetoPesquisa;
	}

	public boolean isCheckMembro() {
		return checkMembro;
	}

	public void setCheckMembro(boolean checkMembro) {
		this.checkMembro = checkMembro;
	}

	public String getMembroProjeto() {
		return membroProjeto;
	}

	public void setMembroProjeto(String membroProjeto) {
		this.membroProjeto = membroProjeto;
	}

	public boolean isCheckResponsavel() {
		return checkResponsavel;
	}

	public void setCheckResponsavel(boolean checkResponsavel) {
		this.checkResponsavel = checkResponsavel;
	}

	public String getResponsavelProjeto() {
		return responsavelProjeto;
	}

	public void setResponsavelProjeto(String responsavelProjeto) {
		this.responsavelProjeto = responsavelProjeto;
	}

	public int getAno() {
		return ano;
	}

	public void setAno(int ano) {
		this.ano = ano;
	}

	public boolean isExibirTipoRelatorio() {
		return exibirTipoRelatorio;
	}

	public void setExibirTipoRelatorio(boolean exibirTipoRelatorio) {
		this.exibirTipoRelatorio = exibirTipoRelatorio;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}
	
	

}
