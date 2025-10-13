package br.gov.capes.sucupira.ppgcoleta.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.Future;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.report.ParametrosRelatorio;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.dominio.ConteudoMetadado;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProducaoRelevante;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.Turma;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioColetaDadosDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.gestaoppg.dominio.Financiador;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.ETipoSituacaoAddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.EntidadeRelatorio;
import br.gov.capes.sucupira.ppgcoleta.relatoriogeral.xls.ProcessadorRelatorioEnvioColetaXLSBuilder;
import br.gov.capes.sucupirabase.jsf.PortalPublicoMBean;

/**
 * MBean responsável por gerar o relatório do envio do coleta no portal público
 *  
 * @author Jusabe Samuel
 */
@Named
@ViewScoped
public class RelatorioDadosBrutosEnvioColetaMBean extends ProgramaIesMBean<AddPrograma> {
	
	@EJB
	private ProcessadorRelatorioEnvioColetaXLSBuilder relatorioBuilder;
	
	/** Checks de filtro da pesquisa */
	private boolean checkInstituicao, checkPrograma, checkAreaAvaliacao, checkAreaConhecimento;
	
	/** Área de avaliação a ser adicionada */
	private long idAreaAvaliacao;
	
	/** Identificador da Área de conhecimento */
	private long idAreaConhecimento;
	
	/** Nome da área de conhecimento */
	private String nomeAreaConhecimento;
	
	/** Nome do programa a ser consultado */
	private String nomePrograma;
	
	/** Instituição usado no autoComplete de IES */
	private InstituicaoEnsino instituicaoEnsino;
	
	/** Programa usado no autocomplete de programa */
	private Programa programa;
	
	/** Calendário a ser consultado */
	private CalendarioEvento calendario;
	
	/** Lista de Instituição de Ensino */
	private List<InstituicaoEnsino> listaInstituicaoEnsino;
	
	/** Lista de Instituição de Ensino */
	private List<Programa> listaPrograma;
	
	/** Lista de áreas de avaliação. */
	private List<AreaAvaliacao> listaAreaAvaliacao;
	
	/** Lista de áreas de conhecimento */
	private List<AreaConhecimento> listaAreaConhecimento;
	
	/** Usados na geração do pdf ou xls */
	private Future<SucupiraTempFile> result;
	private SucupiraTempFile arquivo;
	
	/** Indica a finalização do relatório e se houve algum erro */
	private boolean geracaoRelatorioFinalizada, erroGeracaoRelatorio;
	
	/** Lista com subrelatórios que podem ser criados */
	private boolean marcarTodos;
	private List<EntidadeRelatorio> listaEntidadeRelatorio;
	
	/**
	 * Limpa todos os dados do MBean
	 * @throws Exception
	 */
	@PostConstruct
	private void reset(){
		calendario = new CalendarioEvento();
		programa = new Programa();
		instituicaoEnsino = new InstituicaoEnsino();
		
		idAreaAvaliacao = 0;
		idAreaConhecimento = 0;
		nomeAreaConhecimento = null;
		listaPrograma = new ArrayList<Programa>();
		listaInstituicaoEnsino = new ArrayList<InstituicaoEnsino>();
		listaAreaAvaliacao = new ArrayList<AreaAvaliacao>();
		listaAreaConhecimento = new ArrayList<AreaConhecimento>();
		
		marcarTodos = false;
		geracaoRelatorioFinalizada = true;
		
		listaEntidadeRelatorio = new ArrayList<EntidadeRelatorio>();
		listaEntidadeRelatorio.add(new EntidadeRelatorio(false, "Programa", Programa.class));
		listaEntidadeRelatorio.add(new EntidadeRelatorio(false, "Proposta", ConteudoMetadado.class));
		listaEntidadeRelatorio.add(new EntidadeRelatorio(false, "Linha de Pesquisa", LinhaPesquisa.class));
		listaEntidadeRelatorio.add(new EntidadeRelatorio(false, "Projeto de Pesquisa", ProjetoPesquisa.class));
		listaEntidadeRelatorio.add(new EntidadeRelatorio(false, "Disciplina", Disciplina.class));
		listaEntidadeRelatorio.add(new EntidadeRelatorio(false, "Turma", Turma.class));
		listaEntidadeRelatorio.add(new EntidadeRelatorio(false, "Docente", Docente.class));
		listaEntidadeRelatorio.add(new EntidadeRelatorio(false, "Discente", Discente.class));
		listaEntidadeRelatorio.add(new EntidadeRelatorio(false, "Participante Externo", ParticipanteProgramaIes.class));
		listaEntidadeRelatorio.add(new EntidadeRelatorio(false, "Financiador", Financiador.class));
		listaEntidadeRelatorio.add(new EntidadeRelatorio(false, "Trabalho de Conclusão", TrabalhoConclusao.class));
		listaEntidadeRelatorio.add(new EntidadeRelatorio(false, "Produção Intelectual", Producao.class));
		listaEntidadeRelatorio.add(new EntidadeRelatorio(false, "Produção Relevante", ProducaoRelevante.class));
		listaEntidadeRelatorio.add(new EntidadeRelatorio(false, "Pós-Doc", PosDoc.class));
		listaEntidadeRelatorio.add(new EntidadeRelatorio(false, "Minter Dinter", ProgramaMinterDinter.class));
	}
	
	/**
	 * Reseta o arquivo caso o mesmo exista e coloca para NULL a referência
	 */
	private void resetArquivo() {
		if(arquivo != null){
			if(arquivo.exists()){
				arquivo.delete();
			}
		}
		arquivo = null;
	}

	/**
	 * Valida os parametros passados para geração do relatório
	 * @return
	 */
	public boolean validate() {
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequiredFiltroBusca(calendario, "Calendário", lista);
		
		if(!isModuloCoordenadorProgramaOrProReitor()){
			if(checkInstituicao && listaInstituicaoEnsino.isEmpty()){
				lista.addErro("Instituição Ensino Superior: O campo selecionado será habilitado para consulta ao clicar no botão adicionar.");
			}
			if(checkPrograma  && listaPrograma.isEmpty()){
				lista.addErro("Programa: O campo selecionado será habilitado para consulta ao clicar no botão adicionar.");
			}
			if(checkAreaAvaliacao && listaAreaAvaliacao.isEmpty()){
				lista.addErro("Área de Avaliação: O campo selecionado será habilitado para consulta ao clicar no botão adicionar.");
			}
			if(checkAreaConhecimento && listaAreaConhecimento.isEmpty()){
				lista.addErro("Área Básica: O campo selecionado será habilitado para consulta ao clicar no botão adicionar.");
			}
			if(!checkInstituicao && !checkPrograma && !checkAreaAvaliacao && !checkAreaConhecimento){
				lista.addErro("É necessário selecionar e preencher o filtro de Instituição de Ensino, Programa, Área de Avaliação ou Área Básica.");
			}
		}
		
		if(getEntidadesSelecionadas().isEmpty())
			lista.addErro("É necessário selecionar pelo menos um relatório.");
		
		if(!geracaoRelatorioFinalizada){
			lista.addErro("Existe outro relatório sendo gerado, por favor aguarde alguns minutos e tente novamente.");
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}

	/**
	 * Responsável por gerar o relatório
	 * @return
	 * @throws Exception
	 */
	public String gerarRelatorio() throws Exception {

		if(!validate())
			return null;
		
		ParametrosRelatorio parametros = new ParametrosRelatorio(calendario.getId(), 
																getIdsInstituicaoEnsinoConsulta(),
																getIdsProgramaConsulta(),
																getIdsAreaAvaliacaoConsulta(),
																getIdsAreaConhecimentoConsulta(),
																ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
		
		result = relatorioBuilder.gerarRelatorio(parametros, getEntidadesSelecionadas());
		geracaoRelatorioFinalizada = false;
		erroGeracaoRelatorio = false;

		resetArquivo();
		
		return null;
	}
	
	/**
	 * Retorna os IDs das áreas de conhecimento selecionadas
	 */
	private long[] getIdsAreaConhecimentoConsulta() {
		long[] ids = null;
		if(!isModuloCoordenadorProgramaOrProReitor()){
			if(checkAreaConhecimento){
				ids = SucupiraUtil.getIds(listaAreaConhecimento);
			}
		}
		return ids;
	}

	/**
	 * Retorna os IDs das áreas de avaliação selecionadas
	 * @return
	 */
	private long[] getIdsAreaAvaliacaoConsulta(){
		long[] ids = null;
		if(!isModuloCoordenadorProgramaOrProReitor()){
			if(checkAreaAvaliacao){
				ids = SucupiraUtil.getIds(listaAreaAvaliacao);
			}
		}
		return ids;
	}
	
	/**
	 * Retorna os IDs dos programas selecionados
	 * @return
	 */
	private long[] getIdsProgramaConsulta() {
		long[] ids = null;
		if(isModuloCoordenadorProgramaOrProReitor()){
			ids = new long[]{getProgramaAtual().getId()};
		}else{
			if(checkPrograma){
				ids = SucupiraUtil.getIds(listaPrograma);
			}
		}
		return ids;
	}

	/**
	 * Retorna os IDs das instituições de ensino selenadas
	 * @return
	 */
	private long[] getIdsInstituicaoEnsinoConsulta(){
		long[] ids = null;
		if(!isModuloCoordenadorProgramaOrProReitor()){
			if(checkInstituicao){
				ids = SucupiraUtil.getIds(listaInstituicaoEnsino);
			}
		}
		return ids;
	}
	
	/**
	 * Verifica se o relatório ja está pronto
	 * 
	 * @return
	 * @throws Exception
	 */
	public boolean isRelatorioPronto() throws Exception{
		
		if(result.isDone()){
			
			geracaoRelatorioFinalizada = true;
			
			try {
				arquivo = result.get();
			} catch (Exception e) {
				erroGeracaoRelatorio = true;
				throw e;
			}
			
		}
		
		return geracaoRelatorioFinalizada;
	}
	
	/**
	 * Realiza o download para o usuário
	 * 
	 * @return
	 * @throws Exception
	 */
	public String realizarDownload() throws Exception{
		realizarDownloadArquivo(arquivo, "xlsx", "relatorio_dados_enviados_coleta_publico");
		return null;
	}
	
	/**
	 * Retorna quais foram as entidades selecionadas
	 * @return
	 */
	private List<EntidadeRelatorio> getEntidadesSelecionadas() {
		List<EntidadeRelatorio> selecionados = new ArrayList<EntidadeRelatorio>();
		for(EntidadeRelatorio er : listaEntidadeRelatorio){
			if(er.isSelecionado())
				selecionados.add(er);
		}
		return selecionados;
	}

	/**
	 * Adiciona uma IES a lista de IES selecionadas
	 * @param e
	 */
	public void addInstituicaoEnsino(AjaxBehaviorEvent e){
		if(ValidatorUtil.isNotEmpty(instituicaoEnsino)){
			checkInstituicao = true;
			if(!listaInstituicaoEnsino.contains(instituicaoEnsino)){
				listaInstituicaoEnsino.add(instituicaoEnsino);
			}
			instituicaoEnsino = new InstituicaoEnsino();
		}
	}
	
	/**
	 * Remove uma IES da lista de IES selecionadas
	 * @param ies
	 */
	public void removerInstituicaoEnsino(InstituicaoEnsino ies){
		listaInstituicaoEnsino.remove(ies);
	}
	/**
	 * Adiciona uma IES a lista de IES selecionadas
	 * @param e
	 */
	public void addAreaConhecimento(AjaxBehaviorEvent e){
		if(ValidatorUtil.isNotEmpty(idAreaConhecimento)){
			checkAreaConhecimento = true;
			if(!listaAreaConhecimento.contains(new AreaConhecimento(idAreaConhecimento))){
				listaAreaConhecimento.add(getGenericDao().findByPrimaryKey(AreaConhecimento.class, idAreaConhecimento));
			}
			idAreaConhecimento = 0;
			nomeAreaConhecimento = null;
		}
	}
	
	/**
	 * Remove uma IES da lista de IES selecionadas
	 * @param ies
	 */
	public void removerAreaConhecimento(AreaConhecimento areaC){
		listaAreaConhecimento.remove(areaC);
	}
	
	/**
	 * Adicionar um programa a lista de programas selecionados
	 * @param e
	 */
	public void addPrograma(AjaxBehaviorEvent e){
		if(ValidatorUtil.isNotEmpty(programa)){
			checkPrograma = true;
			if(!listaPrograma.contains(programa)){
				listaPrograma.add(programa);
			}
			programa = new Programa();
		}
	}
	
	/**
	 * Remove um programa da lista de programas selecionados
	 * @param prog
	 */
	public void removerPrograma(Programa prog){
		listaPrograma.remove(prog);
	}
	/**
	 * Adicionar uma área de avaliação a lista de áreas de avaliação selecionadas
	 * @param e
	 */
	public void addAreaAvaliacao(AjaxBehaviorEvent e){
		if(ValidatorUtil.isNotEmpty(idAreaAvaliacao)){
			checkAreaAvaliacao = true;
			if(!listaAreaAvaliacao.contains(new AreaAvaliacao(idAreaAvaliacao))){
				listaAreaAvaliacao.add(
						getGenericDao().findByPrimaryKey(AreaAvaliacao.class, idAreaAvaliacao)
						);
			}
			idAreaAvaliacao = 0;
		}
	}
	
	/**
	 * Remove uma área de avaliação da lista de áreas de avaliação selecionadas
	 * @param areaA
	 */
	public void removerAreaAvaliacao(AreaAvaliacao areaA){
		listaAreaAvaliacao.remove(areaA);
	}
	
	/**
	 * Responsável por marcar ou desmarcar todos os subrelatorios
	 */
	public void marcarTodosRelatorios() {
		for(EntidadeRelatorio p : listaEntidadeRelatorio)
			p.setSelecionado(marcarTodos);
	}
	
	/**
	 * Autocomplete dos programas
	 * 
	 * @param codigoNome
	 * @param idIes
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> autocompleteProgramas(String nomeCodigo) throws Exception{
		
		List<Programa> programas = null;
		
		if(ValidatorUtil.isNotEmpty(listaInstituicaoEnsino)){
			programas = getDao(ProgramaDao.class).findByNomeCodigoInstituicaoEnsino(nomeCodigo, SucupiraUtil.getIdsObjetos(listaInstituicaoEnsino));
		}else{
			programas = getDao(ProgramaDao.class).findCodigoNome(nomeCodigo, true);
		}

		return toSelectItens(programas, "id", "descricao");
	}
	
	public Collection<SelectItem> preencherComboCalendario() throws Exception{
		return toSelectItens(getDao(CalendarioColetaDadosDao.class).findGeralAPartir2013(), "id", "denominacao");
	}
	
	/**
	 * Retorna se deve ser mostrado a geração do relatório ou não.
	 * @return
	 */
	public boolean isMostrarGeracaoRelatorio(){
		return result != null;
	}
	
	@Override
	public String cancelar(){
		return redirect(PortalPublicoMBean.INDEX);
	}
	
	public boolean isMarcarTodos() {
		return marcarTodos;
	}

	public void setMarcarTodos(boolean marcarTodos) {
		this.marcarTodos = marcarTodos;
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}

	public long getIdAreaAvaliacao() {
		return idAreaAvaliacao;
	}

	public void setIdAreaAvaliacao(long idAreaAvaliacao) {
		this.idAreaAvaliacao = idAreaAvaliacao;
	}

	public boolean isCheckInstituicao() {
		return checkInstituicao;
	}

	public void setCheckInstituicao(boolean checkInstituicao) {
		this.checkInstituicao = checkInstituicao;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public boolean isCheckAreaAvaliacao() {
		return checkAreaAvaliacao;
	}

	public void setCheckAreaAvaliacao(boolean checkAreaAvaliacao) {
		this.checkAreaAvaliacao = checkAreaAvaliacao;
	}

	public List<InstituicaoEnsino> getListaInstituicaoEnsino() {
		return listaInstituicaoEnsino;
	}

	public void setListaInstituicaoEnsino(
			List<InstituicaoEnsino> listaInstituicaoEnsino) {
		this.listaInstituicaoEnsino = listaInstituicaoEnsino;
	}

	public List<Programa> getListaPrograma() {
		return listaPrograma;
	}

	public void setListaPrograma(List<Programa> listaPrograma) {
		this.listaPrograma = listaPrograma;
	}

	public Future<SucupiraTempFile> getResult() {
		return result;
	}

	public void setResult(Future<SucupiraTempFile> result) {
		this.result = result;
	}

	public SucupiraTempFile getArquivo() {
		return arquivo;
	}

	public void setArquivo(SucupiraTempFile arquivo) {
		this.arquivo = arquivo;
	}

	public List<EntidadeRelatorio> getListaEntidadeRelatorio() {
		return listaEntidadeRelatorio;
	}

	public void setListaEntidadeRelatorio(
			List<EntidadeRelatorio> listaEntidadeRelatorio) {
		this.listaEntidadeRelatorio = listaEntidadeRelatorio;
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

	public CalendarioEvento getCalendario() {
		return calendario;
	}

	public void setCalendario(CalendarioEvento calendario) {
		this.calendario = calendario;
	}

	public boolean isErroGeracaoRelatorio() {
		return erroGeracaoRelatorio;
	}

	public void setErroGeracaoRelatorio(boolean erroGeracaoRelatorio) {
		this.erroGeracaoRelatorio = erroGeracaoRelatorio;
	}

	public boolean isGeracaoRelatorioFinalizada() {
		return geracaoRelatorioFinalizada;
	}

	public void setGeracaoRelatorioFinalizada(boolean geracaoRelatorioFinalizada) {
		this.geracaoRelatorioFinalizada = geracaoRelatorioFinalizada;
	}

	public List<AreaAvaliacao> getListaAreaAvaliacao() {
		return listaAreaAvaliacao;
	}

	public void setListaAreaAvaliacao(List<AreaAvaliacao> listaAreaAvaliacao) {
		this.listaAreaAvaliacao = listaAreaAvaliacao;
	}

	public List<AreaConhecimento> getListaAreaConhecimento() {
		return listaAreaConhecimento;
	}

	public void setListaAreaConhecimento(List<AreaConhecimento> listaAreaConhecimento) {
		this.listaAreaConhecimento = listaAreaConhecimento;
	}

	public long getIdAreaConhecimento() {
		return idAreaConhecimento;
	}

	public void setIdAreaConhecimento(long idAreaConhecimento) {
		this.idAreaConhecimento = idAreaConhecimento;
	}

	public boolean isCheckAreaConhecimento() {
		return checkAreaConhecimento;
	}

	public void setCheckAreaConhecimento(boolean checkAreaConhecimento) {
		this.checkAreaConhecimento = checkAreaConhecimento;
	}

	public String getNomeAreaConhecimento() {
		return nomeAreaConhecimento;
	}

	public void setNomeAreaConhecimento(String nomeAreaConhecimento) {
		this.nomeAreaConhecimento = nomeAreaConhecimento;
	}

}
