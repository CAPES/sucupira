package br.gov.capes.sucupira.pcn.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * MBean responsável pelas consultas gerais referentes ao quantitativo de propostas
 * 
 * @author Taeko Elias
 *
 */

@Named
@SessionScoped
public class ConsultadorQuantitativoPropostaMBean extends SucupiraMBean<PropostaPrograma> {

	private final static String TRANSACAO = "gestaoCursosNovos_relatorios_quantitativoPropostas";
	
	private final static String CONSULTA = "/cursos_novos/proposta/consultaQuantitativoPropostas";
	private final static String RELATORIO = "/cursos_novos/relatorios/propostaQuantitativo/relatorioQuantitativoPropostas";
	
	/** Responsável pela consulta de propostas de programa */
	@Inject
	private PropostaProgramaDao dao;
	
	/** Indica se a consulta é pelo número/ano da proposta */
	private boolean checkNumeroAno;

	/** Indica se a consulta é pela instituição de ensino */
	private boolean checkIes;

	/** Indica se a consulta é pelo programa */
	private boolean checkPrograma;

	/** Indica se a consulta é pelo coordenador da proposta */
	private boolean checkCoordenador;

	/** Indica se a consulta é pela área de avaliação associado à proposta */
	private boolean checkAreaAvaliacao;

	/** Indica se a consulta é pela situação da proposta */
	private boolean checkSituacao;

	/** Armazena o número da proposta utilizado na consulta */
	private Long numero;

	/** Armazena o ano da proposta utilizado na consulta */
	private Integer ano;

	/** Armazena a instituição de ensino utilizada na consulta */
	private InstituicaoEnsino ies;
	
	/** Armazena o programa utilizado na consulta */
	private String programa;

	/** Armazena a modalidade do programa utilizado na consulta */
	private String coordenador;

	/** Armazena a área de avaliação utilizada na consulta */
	private AreaAvaliacao areaAvaliacao;

	/** Armazena a situação da proposta utilizada na consulta */
	private TipoSituacaoProposta situacao;

	/** Indica se o campo de tipo de relatório será exibido na consulta */
	private boolean exibirTipoRelatorio;

	/** Indica o tipo de Relatório que será gerado (HTML, PDF, XLS) */
	private String tipoExibicaoRelatorio;

	/** Indica um mapa com as propostas de programa */
	private Map<InstituicaoEnsino, List<PropostaPrograma>> mapaPropostas;
	
	/** Indica um mapa de quantitativos utilizado na consulta */
	private Map<InstituicaoEnsino, Map<AreaAvaliacao, Map<TipoSituacaoProposta, Long>>> quantitativos;

	/** Indica o quantitativo total de propostas */
	private int qteTotalPropostas;
	
	/**
	 * Construtor padrão
	 */
	public ConsultadorQuantitativoPropostaMBean(){
		reset();
	}

	/**
	 * Inicializa os campos utilizados na consulta
	 * 
	 */
	public void reset(){
		obj = new PropostaPrograma();
		mapaPropostas = new HashMap<InstituicaoEnsino, List<PropostaPrograma>>();
		quantitativos = new LinkedHashMap<InstituicaoEnsino, Map<AreaAvaliacao, Map<TipoSituacaoProposta, Long>>>();

		checkNumeroAno = false;
		checkIes = false;
		checkPrograma = false;
		checkCoordenador = false;
		checkAreaAvaliacao = false;
		checkSituacao = false;

		numero = null;
		ano = null;

		ies = new InstituicaoEnsino();
		programa = new String();
		coordenador = new String();
		areaAvaliacao = new AreaAvaliacao();
		situacao = new TipoSituacaoProposta();

		exibirTipoRelatorio = true;
		tipoExibicaoRelatorio = "html";

		setPaginacao(new PaginacaoListagem(1));
	}


	/**
	 * Responsável por redirecionar para a página da consulta
	 * 
	 * @return
	 */
	public String iniciarConsulta(){
		checkTransacao(TRANSACAO);
		reset();
		return redirect(CONSULTA);
	}

	/**
	 * Responsável pela consulta de propostas
	 * 
	 * @return
	 * @throws IOException 
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 */
	public String consultar() throws IOException, DAOException, ConfiguracaoAmbienteException{
		
		Long numSol = null;
		Long anoSol = null;
		Long idIes = null;
		String nomePrograma = null;
		String coord = null;
		Long idSituacao = null;
		Long idAreaAvaliacao = null;

		ListaMensagens lista = new ListaMensagens();

		if(checkNumeroAno) {
			if(ValidatorUtil.isEmpty(numero))
				ValidatorUtil.validateRequiredFiltroBusca(numero, "Número/Ano", lista);
			else if(ValidatorUtil.isEmpty(ano))
				ValidatorUtil.validateRequiredFiltroBusca(ano, "Número/Ano", lista);
			numSol = numero;
			anoSol = ano.longValue();
		}

		if(checkIes){
			ValidatorUtil.validateRequiredFiltroBusca(ies, "Instituição de Ensino", lista);
			idIes = ies.getId();
		}
		
		if(checkPrograma){
			ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", lista);
			nomePrograma = programa;
		}

		if(checkCoordenador){
			ValidatorUtil.validateRequiredFiltroBusca(coordenador, "Coordenador do Programa", lista);
			coord = coordenador;
		}

		if(checkSituacao){
			ValidatorUtil.validateRequiredFiltroBusca(situacao, "Situação", lista);
			idSituacao = situacao.getId();				
		} 
		
		if(checkAreaAvaliacao){
			ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", lista);
			idAreaAvaliacao = areaAvaliacao.getId();
		}

		if(!lista.isEmpty()){
			addMensagens(lista);
			return CONSULTA;
		}
		
		quantitativos = dao.quantitativosProposta(numSol, anoSol, idIes, nomePrograma, coord, idSituacao, idAreaAvaliacao);

		qteTotalPropostas = 0;
		if(quantitativos.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		else{
			for(InstituicaoEnsino keyIes : quantitativos.keySet()){
				qteTotalPropostas += getQuantitativoIes(keyIes);
			}
		}
		if (qteTotalPropostas == 0){
			return null;
		} else if(tipoExibicaoRelatorio.equals("xls"))
			return gerarXLS();
		else
			return RELATORIO;
	}

	/**
	 * Reponsável em recuperar o quantitativo de Instituições de Ensino
	 * 
	 * @param idIes
	 * @return
	 */
	public Long getQuantitativoIes(InstituicaoEnsino idIes) {
		
		Long total = new Long(0L);
		
		Map<AreaAvaliacao, Map<TipoSituacaoProposta, Long>> areaQuant = quantitativos.get(idIes);
		
		for (AreaAvaliacao a : areaQuant.keySet()){
			
			Map<TipoSituacaoProposta, Long> tipos = areaQuant.get(a);
			
			for (Long totalTipo : tipos.values()){
				total += totalTipo;
			}
			
		}
		
		return total;
		
	}
	
	/**
	 * Método responsável em recuperar o quantitativo de áreas de avaliação
	 * 
	 * @param idIes
	 * @return
	 */
	public Map<AreaAvaliacao, Long> getQuantitativoArea (InstituicaoEnsino idIes){
		
		Map<AreaAvaliacao, Map<TipoSituacaoProposta, Long>> areaQuant = quantitativos.get(idIes);
		
		Map<AreaAvaliacao, Long> resultado = new LinkedHashMap<AreaAvaliacao, Long>();
		
		for (AreaAvaliacao a : areaQuant.keySet()){
			
			Map<TipoSituacaoProposta, Long> tipos = areaQuant.get(a);
			Long total = 0L;
			
			for (Long totalTipo : tipos.values()){
				total += totalTipo;
			}
			
			if(!resultado.containsKey(a))
				resultado.put(a, new Long(total));
			
		}
		
		return resultado;
		
	}
	
	public Map<TipoSituacaoProposta, Long> getQuantitativoTipo (InstituicaoEnsino idIes, AreaAvaliacao idArea){
		
		return quantitativos.get(idIes).get(idArea);
	}
	
	/**
	 * Método responsável pela geração do relatório em xls
	 * 
	 * @return
	 * @throws IOException
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	private String gerarXLS() throws IOException, DAOException, ConfiguracaoAmbienteException {
		List<String[]> linhas = new ArrayList<String[]>();
		// Linha de identificadores
		linhas.add(new String[]{"Instituição de Ensino", "Sigla", "Área de Avaliação", "TPA¹", "Situação", "NPS²"});
		
		for (InstituicaoEnsino ies : quantitativos.keySet()) {
			
			Map<AreaAvaliacao, Long> totalArea = new LinkedHashMap<AreaAvaliacao, Long>();
			Map<TipoSituacaoProposta, Long> totalTipo = new LinkedHashMap<TipoSituacaoProposta, Long>();
			
			totalArea = getQuantitativoArea(ies);
			
			for (AreaAvaliacao area : quantitativos.get(ies).keySet()) {
				
				totalTipo = getQuantitativoTipo(ies, area);
				
				for (TipoSituacaoProposta tipo : totalTipo.keySet()){

					linhas.add(new String[]{
							ValidatorUtil.isNotEmpty(ies.getNmPessoa()) ? ies.getNmPessoa() : "-",
							ValidatorUtil.isNotEmpty(ies.getSgInstituicaoEnsino()) ? ies.getSgInstituicaoEnsino() : "-",
							ValidatorUtil.isNotEmpty(area.getNome()) ? area.getNome().trim() : "-",
							ValidatorUtil.isNotEmpty(totalArea.get(area)) ? String.valueOf(totalArea.get(area)) : "-",
							ValidatorUtil.isNotEmpty(tipo.getNome()) ? tipo.getNome() : "-",
							ValidatorUtil.isNotEmpty(totalTipo.get(tipo)) ? String.valueOf(totalTipo.get(tipo)) : "-",
					});
					
				}	
			}
		}
		linhas.add(new String[]{});
		linhas.add(new String[]{"1. Total de Propostas da Área."});
		linhas.add(new String[]{"2. Número de Propostas na Situação."});

		return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
	}

	public boolean isCheckNumeroAno() {
		return checkNumeroAno;
	}

	public void setCheckNumeroAno(boolean checkNumeroAno) {
		this.checkNumeroAno = checkNumeroAno;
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

	public boolean isCheckCoordenador() {
		return checkCoordenador;
	}

	public void setCheckCoordenador(boolean checkCoordenador) {
		this.checkCoordenador = checkCoordenador;
	}

	public boolean isCheckAreaAvaliacao() {
		return checkAreaAvaliacao;
	}

	public void setCheckAreaAvaliacao(boolean checkAreaAvaliacao) {
		this.checkAreaAvaliacao = checkAreaAvaliacao;
	}

	public boolean isCheckSituacao() {
		return checkSituacao;
	}

	public void setCheckSituacao(boolean checkSituacao) {
		this.checkSituacao = checkSituacao;
	}

	public Long getNumero() {
		return numero;
	}

	public void setNumero(Long numero) {
		this.numero = numero;
	}

	public Integer getAno() {
		return ano;
	}

	public void setAno(Integer ano) {
		this.ano = ano;
	}

	public InstituicaoEnsino getIes() {
		return ies;
	}

	public void setIes(InstituicaoEnsino ies) {
		this.ies = ies;
	}

	public String getPrograma() {
		return programa;
	}

	public void setPrograma(String programa) {
		this.programa = programa;
	}

	public String getCoordenador() {
		return coordenador;
	}

	public void setCoordenador(String coordenador) {
		this.coordenador = coordenador;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public TipoSituacaoProposta getSituacao() {
		return situacao;
	}

	public void setSituacao(TipoSituacaoProposta situacao) {
		this.situacao = situacao;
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

	public Map<InstituicaoEnsino, List<PropostaPrograma>> getMapaPropostas() {
		return mapaPropostas;
	}

	public void setMapaPropostas(
			Map<InstituicaoEnsino, List<PropostaPrograma>> mapaPropostas) {
		this.mapaPropostas = mapaPropostas;
	}

	public int getQteTotalPropostas() {
		return qteTotalPropostas;
	}

	public void setQteTotalPropostas(int qteTotalPropostas) {
		this.qteTotalPropostas = qteTotalPropostas;
	}

	public Map<InstituicaoEnsino, Map<AreaAvaliacao, Map<TipoSituacaoProposta, Long>>> getQuantitativos() {
		return quantitativos;
	}

	public void setQuantitativos(
			Map<InstituicaoEnsino, Map<AreaAvaliacao, Map<TipoSituacaoProposta, Long>>> quantitativos) {
		this.quantitativos = quantitativos;
	}

}
