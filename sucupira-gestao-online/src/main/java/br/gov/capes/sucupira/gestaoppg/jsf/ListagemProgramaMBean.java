package br.gov.capes.sucupira.gestaoppg.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import javax.faces.bean.ManagedProperty;
import javax.faces.event.AjaxBehaviorEvent;

import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.AutocompleteListener;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.jsf.InstituicaoEnsinoMBean;
import br.gov.capes.sucupira.coletaonline.jsf.ColetaOnlineMBean;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaUtil;

/**
 * MBean que cuida da lógica de listagens de programas
 *  
 * @author Jusabe Samuel
 */
public abstract class ListagemProgramaMBean<T> extends ColetaOnlineMBean<T> {

	protected final String LISTAGEM = "/gestaoppg/programas/listaPrograma";

	protected final String TRANSACAO_LISTAR_VISUALIZAR = "gestaoppg_programas_listarVisualizar";
	protected final String TRANSACAO_GERENCIAR_PROGRAMA = "gestaoppg.programas.gerenciar";
	
	////////////////// VARIÁVEIS USADAS NOS FILTROS DA LISTAGEM ////////////
		private boolean checkInstituicaoEnsino, checkPrograma, checkAreaConhecimento;
		private boolean checkAreaAvaliacao, checkConceitoCurso, checkSituacaoPrograma;
		private boolean checkModalidade, checkSomenteMinterDinter, checkSomenteProgramaEmRede, checkSomenteProgramaFormacao;
		private boolean checkIesAtiva  = false;
		
		private InstituicaoEnsino instituicaoEnsino;
		private AreaConhecimento areaConhecimento;
		private AreaAvaliacao areaAvaliacao;
		private String tipoExibicaoRelatorio, nomePrograma;
		private long idSituacaoPrograma, idModalidade;
		private String conceitoCurso;
		private Set<String> conceitosSelecionados;
	////////////////// FIM DOS FILTROS DA LISTAGEM /////////////////////////

	//////////////////VARIÁVEIS USADAS PARA A CONSULTA /////////////////////
		private long idInstituicaoEnsinoConsulta, idAreaConhecimentoConsulta;
		private long idAreaAvaliacaoConsulta, idSituacaoProgramaConsulta, idModalidadeConsulta;
		private String nomeProgramaConsulta;
		private Set<String> conceitosConsulta;
		private boolean programaFormacaoConsulta, minterDinterConsulta, programaEmRedeConsulta;
	////////////////// FIM DAS VARIÁVEIS USADAS PARA A CONSULTA ////////////
	
	private List<ProgramaInstituicaoEnsino> listaProgramaIes;
	
	
	@ManagedProperty("#{instituicaoEnsinoMBean}")
    private InstituicaoEnsinoMBean instituicaoEnsinoMBean;
	
    
    @ManagedProperty("#{autocompleteListener}")
    private AutocompleteListener autocompleteListener;
	
	/**
	 * Limpa os dados da listagem de programas
	 */
	private void resetDadosListagem(){
		checkPrograma = false;
		checkInstituicaoEnsino = false;
		checkAreaConhecimento = false;
		checkAreaAvaliacao = false;
		checkConceitoCurso = false;
		checkSituacaoPrograma = false;
		checkModalidade = false;
		checkSomenteMinterDinter = false;
		checkSomenteProgramaEmRede = false;
		checkSomenteProgramaFormacao = false;
		checkIesAtiva = false;
		
		instituicaoEnsino = new InstituicaoEnsino();
		areaConhecimento = new AreaConhecimento();
		areaAvaliacao = new AreaAvaliacao();
		conceitosSelecionados = new TreeSet<String>();
		conceitoCurso = "1";
		nomePrograma = null;
		idSituacaoPrograma = 0;
		idModalidade = 0;
		
		tipoExibicaoRelatorio = "html";
		
		listaProgramaIes = new ArrayList<ProgramaInstituicaoEnsino>();
		
		setPaginacao(new PaginacaoListagem(1));
	}
	
	public String entrarListagem() throws IOException{
		resetDadosListagem();
		return redirect(LISTAGEM);
	}
	
	/**
	 * Valida os filtros selecionados para a consulta de programas
	 * @return
	 */
	private boolean validateConsulta() {
		ListaMensagens lista = new ListaMensagens();

		if (checkInstituicaoEnsino){
			ValidatorUtil.validateRequiredFiltroBusca(instituicaoEnsino, "Instituição de Ensino Superior", lista);
		}
		if (checkPrograma){
			ValidatorUtil.validateRequiredFiltroBusca(nomePrograma, "Programa", lista);
		}
		if (checkAreaConhecimento){
			ValidatorUtil.validateRequiredFiltroBusca(areaConhecimento, "Área Básica", lista);
		}
		if (checkAreaAvaliacao){
			ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", lista);
		}
		if (checkConceitoCurso){
			ValidatorUtil.validateRequiredFiltroBusca(conceitosSelecionados, "Nota do Curso", lista);
		}
		if (checkSituacaoPrograma){
			ValidatorUtil.validateRequiredIdCampoBusca(idSituacaoPrograma, "Situação", lista);
		}
		if (checkModalidade){
			ValidatorUtil.validateRequiredIdCampoBusca(idModalidade, "Modalidade", lista);
		}
		
		addMensagens(lista);

		return lista.isEmpty();
	}
	
	/**
	 * Ponto de entrada para a consultar os programas
	 * @return
	 * @throws IOException
	 */
	public String consultar() throws IOException{
		checkTransacao(TRANSACAO_LISTAR_VISUALIZAR);
		
		if(!validateConsulta()){
			return null;
		}
		
		setVariaveisConsulta();
		
		setPaginacao(new PaginacaoListagem(1));
		
		carregarDadosListagem();
		
		if(ValidatorUtil.isEmpty(listaProgramaIes)){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		}else{
			if (tipoExibicaoRelatorio.equals("xls")){
				return gerarListagemXLS(listaProgramaIes);
			}
		}
		
		return redirect(LISTAGEM);
	}

	/**
	 * Preenche as variáveis passadas como parametro para a consulta de programas
	 */
	private void setVariaveisConsulta() {
		nomeProgramaConsulta = null;
		idInstituicaoEnsinoConsulta = 0;
		idAreaConhecimentoConsulta = 0;
		idAreaAvaliacaoConsulta = 0;
		conceitosConsulta = null;
		idSituacaoProgramaConsulta = 0;
		idModalidadeConsulta = 0;
		programaFormacaoConsulta = minterDinterConsulta = programaEmRedeConsulta = false;
		
		if(checkInstituicaoEnsino){
			idInstituicaoEnsinoConsulta = instituicaoEnsino.getId();
		}
		if(checkPrograma){
			nomeProgramaConsulta = nomePrograma;
		}
		if(checkAreaConhecimento){
			idAreaConhecimentoConsulta = areaConhecimento.getId();
		}
		if(checkAreaAvaliacao){
			idAreaAvaliacaoConsulta = areaAvaliacao.getId();
		}
		if(checkConceitoCurso){
			conceitosConsulta = conceitosSelecionados;
		}
		if(checkSituacaoPrograma){
			idSituacaoProgramaConsulta = idSituacaoPrograma;
		}
		if(checkModalidade){
			idModalidadeConsulta = idModalidade;
		}
		
		minterDinterConsulta = checkSomenteMinterDinter;
		programaEmRedeConsulta = checkSomenteProgramaEmRede;
		programaFormacaoConsulta = checkSomenteProgramaFormacao;
	}

	@Override
	public void carregarDadosListagem() {
		listaProgramaIes = getDao(ProgramaInstituicaoEnsinoDao.class).findGeral(
				nomeProgramaConsulta,
				idInstituicaoEnsinoConsulta,
				idAreaConhecimentoConsulta,
				idAreaAvaliacaoConsulta, 
				conceitosConsulta,
				idSituacaoProgramaConsulta,
				idModalidadeConsulta, 
				programaEmRedeConsulta, 
				minterDinterConsulta, 
				0, 
				0,
				programaFormacaoConsulta,
				programaFormacaoConsulta,
				getPaginacaoConsulta()
		);
		
		if(ValidatorUtil.isNotEmpty(listaProgramaIes)){
			List<Long> idsPrograma = SucupiraUtil.getIdsObjetos(listaProgramaIes, "programa.id");
			Map<Programa, List<Curso>> mapaProgramaCurso = getDao(CursoDao.class).findCursoComConceitoByProgramaOrderByDataFuncionamento(idsPrograma);
			for(ProgramaInstituicaoEnsino pies : listaProgramaIes){
				pies.getPrograma().setCursos(mapaProgramaCurso.get(pies.getPrograma()));
			}
		}
	}
	
	/**
	 * Responsável por gerar o xls da listagem de programas
	 * @param listaProgramaIes
	 * @return
	 * @throws IOException
	 */
	private String gerarListagemXLS(List<ProgramaInstituicaoEnsino> listaProgramaIes) throws IOException {
		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(
			new String[] { 	
				"Código", "Programa", "Instituição de Ensino", "Sigla IES", "Área de Avaliação",
				"Área Básica", "Situação", "Modalidade", 
				"ME", "DO", "MP", "DP"
			}
		);

		for (ProgramaInstituicaoEnsino pies : listaProgramaIes) {
			linhas.add(
				new String[] { 
					pies.getPrograma().getCodigo(), pies.getPrograma().getNome(),
					pies.getInstituicaoEnsino().getNmPessoa(), pies.getInstituicaoEnsino().getSgInstituicaoEnsino(),
					pies.getPrograma().getAreaConhecimento().getAreaAvaliacao().getNome(),
					pies.getPrograma().getAreaConhecimento().getNome(),
					pies.getPrograma().getSituacaoPrograma().getTipoSituacao().getDenominacao(),
					pies.getPrograma().getModalidade().getNome(),
					pies.getPrograma().getCsConceitoMestradoAcademico(),
					pies.getPrograma().getCsConceitoDoutorado(),
					pies.getPrograma().getCsConceitoMestradoProfissional(), 
					pies.getPrograma().getCsConceitoDoutoradoProfissional() 
				}
			);
		}

		return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
	}
	
	/**
	 * Retorna a paginação com base no tipo do relatório solicitado
	 * @return
	 */
	private PaginacaoListagem getPaginacaoConsulta(){
		if(tipoExibicaoRelatorio.equals("xls")){
			return null;
		}
		return getPaginacao();
	}
	
	/**
	 * Adiciona um conceito a lista dos selecionados
	 */
	public void adicionarConceito(AjaxBehaviorEvent e) {
		conceitosSelecionados.add(conceitoCurso);
		checkConceitoCurso = true;
		conceitoCurso = "1";
	}
	
	/**
	 * Remove um conceito da lista dos selecionados
	 * @param valorConceito
	 */
	public void removerConceito(String valorConceito) {
		conceitosSelecionados.remove(valorConceito);
	}
	
	/**
	 * Valida se o usuário tem permissão de alteração de programa
	 * @return
	 */
	public boolean isPermiteAlterarPrograma(){
		//Se não está no módulo de gestão ppg, então pode alterar o programa
		if(!isModuloGestaoPPG()){
			return false;
		}
		return SegurancaUtil.isAutorizado(TRANSACAO_GERENCIAR_PROGRAMA, getUsuarioLogado());
	}
	
 
	 public InstituicaoEnsinoMBean getInstituicaoEnsinoMBean() {
	        return instituicaoEnsinoMBean;
	    }

	    public void setInstituicaoEnsinoMBean(InstituicaoEnsinoMBean instituicaoEnsinoMBean) {
	        this.instituicaoEnsinoMBean = instituicaoEnsinoMBean;
	    }
	
	public boolean isCheckInstituicaoEnsino() {
		return checkInstituicaoEnsino;
	}

	public void setCheckInstituicaoEnsino(boolean checkInstituicaoEnsino) {
		this.checkInstituicaoEnsino = checkInstituicaoEnsino;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public boolean isCheckAreaConhecimento() {
		return checkAreaConhecimento;
	}

	public void setCheckAreaConhecimento(boolean checkAreaConhecimento) {
		this.checkAreaConhecimento = checkAreaConhecimento;
	}

	public boolean isCheckAreaAvaliacao() {
		return checkAreaAvaliacao;
	}

	public void setCheckAreaAvaliacao(boolean checkAreaAvaliacao) {
		this.checkAreaAvaliacao = checkAreaAvaliacao;
	}

	public boolean isCheckConceitoCurso() {
		return checkConceitoCurso;
	}

	public void setCheckConceitoCurso(boolean checkConceitoCurso) {
		this.checkConceitoCurso = checkConceitoCurso;
	}

	public boolean isCheckSituacaoPrograma() {
		return checkSituacaoPrograma;
	}

	public void setCheckSituacaoPrograma(boolean checkSituacaoPrograma) {
		this.checkSituacaoPrograma = checkSituacaoPrograma;
	}

	public boolean isCheckModalidade() {
		return checkModalidade;
	}

	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}

	public boolean isCheckSomenteMinterDinter() {
		return checkSomenteMinterDinter;
	}

	public void setCheckSomenteMinterDinter(boolean checkSomenteMinterDinter) {
		this.checkSomenteMinterDinter = checkSomenteMinterDinter;
	}

	public boolean isCheckSomenteProgramaEmRede() {
		return checkSomenteProgramaEmRede;
	}

	public void setCheckSomenteProgramaEmRede(boolean checkSomenteProgramaEmRede) {
		this.checkSomenteProgramaEmRede = checkSomenteProgramaEmRede;
	}

	public AreaConhecimento getAreaConhecimento() {
		return areaConhecimento;
	}

	public void setAreaConhecimento(AreaConhecimento areaConhecimento) {
		this.areaConhecimento = areaConhecimento;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public String getConceitoCurso() {
		return conceitoCurso;
	}

	public void setConceitoCurso(String conceitoCurso) {
		this.conceitoCurso = conceitoCurso;
	}

	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}

	public long getIdSituacaoPrograma() {
		return idSituacaoPrograma;
	}

	public void setIdSituacaoPrograma(long idSituacaoPrograma) {
		this.idSituacaoPrograma = idSituacaoPrograma;
	}

	public long getIdModalidade() {
		return idModalidade;
	}

	public void setIdModalidade(long idModalidade) {
		this.idModalidade = idModalidade;
	}

	public Set<String> getConceitosSelecionados() {
		return conceitosSelecionados;
	}

	public void setConceitosSelecionados(Set<String> conceitosSelecionados) {
		this.conceitosSelecionados = conceitosSelecionados;
	}

	public List<ProgramaInstituicaoEnsino> getListaProgramaIes() {
		return listaProgramaIes;
	}

	public void setListaProgramaIes(List<ProgramaInstituicaoEnsino> listaProgramaIes) {
		this.listaProgramaIes = listaProgramaIes;
	}

	public boolean isCheckSomenteProgramaFormacao() {
		return checkSomenteProgramaFormacao;
	}

	public void setCheckSomenteProgramaFormacao(boolean checkSomenteProgramaFormacao) {
		this.checkSomenteProgramaFormacao = checkSomenteProgramaFormacao;
	}

	public boolean isCheckIesAtiva() {
		return checkIesAtiva;
	}

	public void setCheckIesAtiva(boolean checkIesAtiva) {
		this.checkIesAtiva = checkIesAtiva;
	}
	
	public void setAutocompleteListener(AutocompleteListener autocompleteListener) {
	    this.autocompleteListener = autocompleteListener;
	}

}
