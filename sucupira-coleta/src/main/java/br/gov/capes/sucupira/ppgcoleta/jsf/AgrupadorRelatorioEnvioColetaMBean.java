package br.gov.capes.sucupira.ppgcoleta.jsf;

import java.util.ArrayList;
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
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.report.ParametrosRelatorio;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.dominio.ConteudoMetadado;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProducaoRelevante;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.Turma;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.gestaoppg.dominio.Financiador;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.ppgcoleta.dao.RelatorioGeralEnvioColetaDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.EntidadeRelatorio;
import br.gov.capes.sucupira.ppgcoleta.relatoriogeral.ProcessadorRelatorioGeralEnvioColeta;
import br.gov.capes.sucupira.ppgcoleta.relatoriogeral.ProgramaRelatorioDto;
import br.gov.capes.sucupira.ppgcoleta.relatoriogeral.xls.ProcessadorRelatorioEnvioColetaXLSBuilder;

/**
 * Responsável por agrupar e gerar os relatórios de envio do coleta
 * 
 * @author Jusabe Samuel
 */
@Named
@ViewScoped
public class AgrupadorRelatorioEnvioColetaMBean extends ProgramaIesMBean<Programa>{

	@EJB
	ProcessadorRelatorioGeralEnvioColeta geradorRelatorioPdf;
	
	@EJB
	private ProcessadorRelatorioEnvioColetaXLSBuilder geradorRelatorioXlsx;
	
	/** Usados na geração do pdf ou xls */
	private Future<SucupiraTempFile> result;
	private SucupiraTempFile arquivo;
	
	/** Indica a finalização do relatório e se houve algum erro */
	private boolean geracaoRelatorioFinalizada, erroGeracaoRelatorio;
	
	/** Lista com subrelatórios que podem ser criados */
	private boolean marcarTodos;
	private List<EntidadeRelatorio> listaEntidadeRelatorio;
	
	/** Variáveis usadas na geração do relatório */
	private CalendarioEvento calendario;
	private String formatoRelatorio;
	private InstituicaoEnsino instituicaoEnsino;
	private Programa programa;
	
	/** Lista de Programas de uma IES*/
	private List<SelectItem> programas;
	
	@PostConstruct
	private void reset(){
		
		programa = new Programa();
		instituicaoEnsino = new InstituicaoEnsino();
		
		formatoRelatorio = "pdf";
		geracaoRelatorioFinalizada = true;
		calendario = new CalendarioEvento();
		
		listaEntidadeRelatorio = new ArrayList<EntidadeRelatorio>();
		listaEntidadeRelatorio.add(new EntidadeRelatorio(false, "Programa", Programa.class));
		listaEntidadeRelatorio.add(new EntidadeRelatorio(false, "Proposta", ConteudoMetadado.class));
		listaEntidadeRelatorio.add(new EntidadeRelatorio(false, "Financiadores", Financiador.class));
		listaEntidadeRelatorio.add(new EntidadeRelatorio(false, "Linhas de Pesquisa", LinhaPesquisa.class));
		listaEntidadeRelatorio.add(new EntidadeRelatorio(false, "Projetos de Pesquisa", ProjetoPesquisa.class));
		listaEntidadeRelatorio.add(new EntidadeRelatorio(false, "Disciplinas", Disciplina.class));
		listaEntidadeRelatorio.add(new EntidadeRelatorio(false, "Turmas", Turma.class));
		listaEntidadeRelatorio.add(new EntidadeRelatorio(false, "Docentes", Docente.class));
		listaEntidadeRelatorio.add(new EntidadeRelatorio(false, "Discentes", Discente.class));
		listaEntidadeRelatorio.add(new EntidadeRelatorio(false, "Participantes Externos", ParticipanteProgramaIes.class));
		listaEntidadeRelatorio.add(new EntidadeRelatorio(false, "Trabalhos de Conclusão", TrabalhoConclusao.class));
		listaEntidadeRelatorio.add(new EntidadeRelatorio(false, "Produção Intelectual", Producao.class));
		listaEntidadeRelatorio.add(new EntidadeRelatorio(false, "Produções Mais Relevantes", ProducaoRelevante.class));
		listaEntidadeRelatorio.add(new EntidadeRelatorio(false, "Pós-Doc", PosDoc.class));
		listaEntidadeRelatorio.add(new EntidadeRelatorio(false, "Projeto de Cooperação entre Instituições", ProgramaMinterDinter.class));
        listaEntidadeRelatorio.add(new EntidadeRelatorio(false, "Egresso", Egresso.class));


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
	 * Valida os campos de filtro
	 * 
	 * @return
	 */
	private boolean validate(){
		ListaMensagens lista = new ListaMensagens();

		ValidatorUtil.validateRequiredFiltroBusca(calendario, "Calendário", lista);
		
		if(getUsuarioLogado().isUsuarioDav()){
			ValidatorUtil.validateRequired(instituicaoEnsino, "Instituição de Ensino", lista);
			ValidatorUtil.validateRequired(programa, "Programa", lista);		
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
	public String gerarRelatorio() throws Exception{
		
		if(!validate()){
			return null;
		}
		
		if(!getUsuarioLogado().isUsuarioDav())
			programa = getProgramaAtual();
		
		if(formatoRelatorio.equalsIgnoreCase("pdf")){
			
			ProgramaRelatorioDto programaRelDto = getDao(RelatorioGeralEnvioColetaDao.class).findProgramaByProgramaCalendario(calendario.getId(), programa.getId());
			if(programaRelDto == null || programaRelDto.id == 0){
				addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
				return null;
			}
			result = geradorRelatorioPdf.gerarRelatorio(programaRelDto, getEntidadesSelecionadas());
			
		}else if(formatoRelatorio.equalsIgnoreCase("xlsx")){

            ProgramaRelatorioDto programaRelDto = getDao(RelatorioGeralEnvioColetaDao.class).findProgramaByProgramaCalendario(calendario.getId(), programa.getId());
            
            if(programaRelDto == null || programaRelDto.id == 0){
				addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
				return null;
			}
            
			ParametrosRelatorio parametros = new ParametrosRelatorio(calendario.getId(), null, new long[]{programa.getId()}, null, new long[]{}, 0);
			parametros.idAddPrograma = programaRelDto.idAddPrograma;
			result = geradorRelatorioXlsx.gerarRelatorio(parametros, getEntidadesSelecionadas());
			
		}
		
		geracaoRelatorioFinalizada = false;
		erroGeracaoRelatorio = false;
		
		resetArquivo();
		
		return null;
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
		realizarDownloadArquivo(arquivo, formatoRelatorio, "relatorio_dados_enviados_coleta");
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
	 * Método utilizado por retorna a listagem de Programa associados a IES selecionada
	 * 
	 * @return
	 * @throws Exception
	 */
	public void atualizarProgramas(AjaxBehaviorEvent a) throws Exception {
		
		if(instituicaoEnsino != null && instituicaoEnsino.getId() != 0)
			setProgramas(toSelectItens(getDao(ProgramaDao.class).findByIES(instituicaoEnsino.getId(), null, false), "id", "descricao"));
		else
			setProgramas(toSelectItens(new ArrayList<Programa>(), "id", "descricao"));
	}
	
	/**
	 * Responsável por marcar ou desmarcar todos os subrelatorios
	 */
	public void marcarTodosRelatorios() {
		for(EntidadeRelatorio p : listaEntidadeRelatorio)
			p.setSelecionado(marcarTodos);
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
		return super.cancelar();
	}

	public boolean isGeracaoRelatorioFinalizada() {
		return geracaoRelatorioFinalizada;
	}

	public void setGeracaoRelatorioFinalizada(boolean geracaoRelatorioFinalizada) {
		this.geracaoRelatorioFinalizada = geracaoRelatorioFinalizada;
	}

	public boolean isErroGeracaoRelatorio() {
		return erroGeracaoRelatorio;
	}

	public void setErroGeracaoRelatorio(boolean erroGeracaoRelatorio) {
		this.erroGeracaoRelatorio = erroGeracaoRelatorio;
	}

	public boolean isMarcarTodos() {
		return marcarTodos;
	}

	public void setMarcarTodos(boolean marcarTodos) {
		this.marcarTodos = marcarTodos;
	}

	public List<EntidadeRelatorio> getListaEntidadeRelatorio() {
		return listaEntidadeRelatorio;
	}

	public void setListaEntidadeRelatorio(List<EntidadeRelatorio> listaEntidadeRelatorio) {
		this.listaEntidadeRelatorio = listaEntidadeRelatorio;
	}

	public CalendarioEvento getCalendario() {
		return calendario;
	}

	public void setCalendario(CalendarioEvento calendario) {
		this.calendario = calendario;
	}

	public String getFormatoRelatorio() {
		return formatoRelatorio;
	}

	public void setFormatoRelatorio(String formatoRelatorio) {
		this.formatoRelatorio = formatoRelatorio;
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

	public List<SelectItem> getProgramas() {
		return programas;
	}

	public void setProgramas(List<SelectItem> programas) {
		this.programas = programas;
	}
	
}
