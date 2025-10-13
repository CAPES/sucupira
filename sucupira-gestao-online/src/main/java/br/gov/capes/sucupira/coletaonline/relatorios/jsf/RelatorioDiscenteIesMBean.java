package br.gov.capes.sucupira.coletaonline.relatorios.jsf;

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
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteSituacaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Financiador;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupirabase.jsf.AbstractSucupiraMBean;

/**
 * MBean responsável por cuidar do relatório de Discentes
 * 
 * @author Jonathan Lima
 *
 */
@Named
@SessionScoped
public class RelatorioDiscenteIesMBean extends AbstractSucupiraMBean{
	
	/** Página com os filtros e o relatório */
	public final static String FORM = "/coleta_online/relatorios/relatorioDiscenteIes/formRelatorioDiscenteIes";
	public final static String RELATORIO = "/coleta_online/relatorios/relatorioDiscenteIes/relatorioDiscenteIes";
	
	/** Transação para o caso de uso */
	public final static String TRANSACAO =  "coletaOnline_relatorioSintetizadoDiscentes";
	
	/** Situações para a filtragem de programas **/
	private static final long[] SITUACOES_PROGRAMAS = new long[] {TipoSituacao.EM_FUNCIONAMENTO, TipoSituacao.EM_DESATIVACAO, TipoSituacao.DESATIVADO};
	
	/** Variáveis usadas na consulta */
	
	private String nomeDiscente;
	
	private long nivel, situacao;
	
	private InstituicaoEnsino instituicaoEnsino;
	
	private Programa programa;
	
	/** Filtros de auxílio na consulta */
	private boolean checkNome;
	private boolean checkSituacao;
	private boolean checkNivel;
	private boolean checkIes;
	private boolean checkPrograma;
	private boolean checkProgramasEmRede;
	private boolean checkMinterDinter;
	private boolean checkGenero;
	
	private char genero;
	
	/** Retorno da consulta para montagem do relatório */
	private List<Discente> lista;
	
	/** Indica o tipo de Relatório que será gerado (HTML, XLS)*/
	private String tipoExibicaoRelatorio;
	
	/** Variáveis passadas para o DAO fazer a consulta */
	private String nmDiscente;
	
	private long idNivel, idSituacao, idIes, idPrograma;
	
	/** Lista de Programas de uma IES*/
	private List<SelectItem> programas;
	
	/**
	 * Limpa os dados para o relatório ser gerado
	 * 
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	private void reset() throws DAOException, ConfiguracaoAmbienteException{
		
		lista = new ArrayList<Discente>();
		
		new Financiador();
		
		nomeDiscente = "";
		programa = new Programa();
		instituicaoEnsino = new InstituicaoEnsino();
		nivel = 0;
		situacao = 0;
		genero = ' ';
		
		checkIes = false;
		checkNivel = false;
		checkNome = false;
		checkPrograma = false;
		checkProgramasEmRede = false;
		checkSituacao = false;
		checkMinterDinter = false;
		checkGenero = false;
		
		setTipoExibicaoRelatorio("html");
	}
	
	/**
	 * Ponto de entrada para a geração do relatório
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public String preGerarRelatorio() throws DAOException, ConfiguracaoAmbienteException{
		
		checkTransacao(TRANSACAO);
		
		reset();
		
		return redirect(FORM);
	}
	
	/**
	 * Valida os campos de filtro
	 * 
	 * @return
	 */
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		if(checkIes)
			ValidatorUtil.validateRequiredFiltroBusca(instituicaoEnsino, "Instituição de Ensino", lista);
		
		if(checkPrograma)
			ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", lista);
		
		if(checkNome)
			ValidatorUtil.validateRequiredFiltroBusca(nomeDiscente, "Discente", lista);
		
		if(checkNivel)
			ValidatorUtil.validateRequiredFiltroBusca(nivel, "Nível", lista);
		
		if(checkSituacao)
			ValidatorUtil.validateRequiredFiltroBusca(situacao, "Situação", lista);
				
		if(checkGenero)
			ValidatorUtil.validateRequiredFiltroBusca(genero, "Gênero", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Método responsável pela consulta que irá ser usado no relatótio
	 * 
	 * @return
	 * @throws Exception
	 */
	public String consultar() throws Exception {
		
		checkTransacao(TRANSACAO);
				
		if(!validate()) 
			return null;
		
		DiscenteDao dao = getDao(DiscenteDao.class);
		
		nmDiscente = "";
		idNivel = 0;
		idIes = 0;
		idPrograma = 0;
		idSituacao = 0;
		char gen = ' ';
		if(checkIes)
			idIes = instituicaoEnsino.getId();
		
		if(checkPrograma)
			idPrograma = programa.getId();
		
		if(checkNivel)
			idNivel = nivel;
		
		if(checkSituacao)
			idSituacao = situacao;
		
		if(checkNome){
			nmDiscente = nomeDiscente;
		}
		if(checkGenero)
			gen = genero;
		
		if(checkIes || checkNivel || checkNome || checkPrograma || checkProgramasEmRede || checkSituacao || checkMinterDinter || checkGenero)
			lista = dao.findDiscenteByFilters(idIes, idPrograma, idNivel, idSituacao, nmDiscente, checkProgramasEmRede, checkMinterDinter, gen);
		else{
			addMensagemErro("É necessário selecionar ao menos um filtro para a geração do relatório devido ao grande volume de dados existentes.");
			return null;
		}
		
		if(lista.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		return RELATORIO;
	}
	
	/**
	 * Responsável por gerar o relatório
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String gerarRelatorio() throws Exception{
		
		if(!validate())
			return null;
		
		if(getTipoExibicaoRelatorio().equals("xls"))
			return gerarXLS();
		
		return consultar();
	}
	
	/**
	 * Gera o relatório em xls
	 * 
	 * @return
	 * @throws Exception
	 */
	private String gerarXLS() throws Exception, IOException {
		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[]{"Código PPG", "Programa", "Discente", "Gênero", "Nível", "Situação", "Instituição de Ensino", "Tipo de Instituição", "Número do Projeto Minter/Dinter", "Ano do Projeto Minter/Dinter"});
		
		consultar();
		
		if(lista.isEmpty()){
			return null;
		}
			
		for(Discente d : lista){
			
			String numero = " - ", ano = " - ";
			
			if (ValidatorUtil.isNotEmpty(d.getMinterDinter())){
				if (!d.getMinterDinter().getCodigoProposta().contains("/"))
					numero = d.getMinterDinter().getCodigoProposta();
				else {
					int i = d.getMinterDinter().getCodigoProposta().indexOf('/');
					numero = d.getMinterDinter().getCodigoProposta().substring(0, i-1);
					ano = d.getMinterDinter().getCodigoProposta().substring(i+1);
				}
			}
			
			String genero = "";
			if(d.getPessoaFisica().getTpGenero()=="X")
				genero = "-";
			else
				genero = d.getPessoaFisica().getTpGenero();
			
			linhas.add(new String[]{
					d.getPrograma().getCodigo(),
					d.getPrograma().getNome(),
					d.getPessoaFisica().getNmPessoa(),
					genero,
					d.getGrauAcademico().getDenominacao(),
					d.getSituacao().getDenominacao(),
					d.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getNmPessoa(),
					d.getAssociacaoIesDiscenteAtual().getProgramaInstituicaoEnsino().getPrincipal() ? "Principal" : "Associado",
					numero,
					ano  
			});
		}

		return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
	}
	
	/**
	 * Método utilizado por retorna a listagem de Programa associados a IES selecionada
	 * 
	 * @return
	 * @throws Exception
	 */
	public void atualizarProgramas(AjaxBehaviorEvent a) throws Exception {
		checkIes = true;
		
		if(instituicaoEnsino != null && instituicaoEnsino.getId() != 0)
			setProgramas(toSelectItens(getDao(ProgramaDao.class).findByIESESituacao(instituicaoEnsino.getId(), SITUACOES_PROGRAMAS), "id", "descricao"));
		else 
			setProgramas(toSelectItens(new ArrayList<Programa>(), "id", "descricao"));
	}
	
	/**
	 * Autocomplete de programas por situações.
	 * Se nenhuma situação informada, trará todos os resultados.
	 * 
	 * @param codigoNome
	 * @return
	 * @throws Exception 
	 */
	public List<SelectItem> autocompleteProgramas(String codigoNome) throws Exception{
		return toSelectItens(getDao(ProgramaDao.class).findCodigoNomeESituacoes(codigoNome, SITUACOES_PROGRAMAS), "id", "descricao");
	}
	
	/**
	 * Responsável por recuperar todas as situações do Discente
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getAllSituacaoDiscente() throws Exception{
		return toSelectItens(getDao(DiscenteSituacaoDao.class).getAllSituacoesDiscenteAtivas(), "id", "denominacao");
	}
	
	/**
	 * Getters e Setters
	 * 
	 */
	
	public String getNomeDiscente() {
		return nomeDiscente;
	}

	public void setNomeDiscente(String nomeDiscente) {
		this.nomeDiscente = nomeDiscente;
	}

	public long getNivel() {
		return nivel;
	}

	public void setNivel(long nivel) {
		this.nivel = nivel;
	}

	public long getSituacao() {
		return situacao;
	}

	public void setSituacao(long situacao) {
		this.situacao = situacao;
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

	public boolean isCheckNome() {
		return checkNome;
	}

	public void setCheckNome(boolean checkNome) {
		this.checkNome = checkNome;
	}

	public boolean isCheckSituacao() {
		return checkSituacao;
	}

	public void setCheckSituacao(boolean checkSituacao) {
		this.checkSituacao = checkSituacao;
	}

	public boolean isCheckNivel() {
		return checkNivel;
	}

	public void setCheckNivel(boolean checkNivel) {
		this.checkNivel = checkNivel;
	}

	public boolean isCheckIes() {
		return checkIes;
	}

	public void setCheckIes(boolean checkIes) {
		this.checkIes = checkIes;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public boolean isCheckProgramasEmRede() {
		return checkProgramasEmRede;
	}

	public void setCheckProgramasEmRede(boolean checkProgramasEmRede) {
		this.checkProgramasEmRede = checkProgramasEmRede;
	}

	public List<Discente> getLista() {
		return lista;
	}

	public void setLista(List<Discente> lista) {
		this.lista = lista;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

	public List<SelectItem> getProgramas() {
		return programas;
	}

	public void setProgramas(List<SelectItem> programas) {
		this.programas = programas;
	}

	public boolean isCheckMinterDinter() {
		return checkMinterDinter;
	}

	public void setCheckMinterDinter(boolean checkMinterDinter) {
		this.checkMinterDinter = checkMinterDinter;
	}

	public boolean isCheckGenero() {
		return checkGenero;
	}

	public void setCheckGenero(boolean checkGenero) {
		this.checkGenero = checkGenero;
	}

	public char getGenero() {
		return genero;
	}

	public void setGenero(char genero) {
		this.genero = genero;
	}
	
	
	
}
	