package br.gov.capes.sucupira.coletaonline.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.ControladorLimiteConsulta;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.dao.ConsultaGeralPropostaProgramaDao;
import br.gov.capes.sucupira.coletaonline.dao.ConteudoMetadadoDao;
import br.gov.capes.sucupira.coletaonline.dao.FormularioMetadadoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dominio.ConteudoMetadado;
import br.gov.capes.sucupira.coletaonline.dominio.DetalheMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.MetadadosPrograma;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * MBean responsável por realizar a consulta geral de Proposta Programa
 * 
 * @author Cristiano Gomes
 *
 */

@Named
@SessionScoped
public class ConsultaGeralPropostaProgramaMBean extends SucupiraMBean<FormularioMetadadoPrograma> {
	
	public final static String TRANSACAO = "coletaOnline.consultaGeral.propostaPrograma";
	public final static String LISTAGEM = "/coleta_online/consultaGeralPropostaPrograma/listaConsultaGeralPropostaPrograma";
	public final static String VIEW = "/coleta_online/consultaGeralPropostaPrograma/viewConsultaGeralPropostaPrograma";
	
	/** Responsável pela consulta de propostas de programa de pós-graduação */
	@Inject
	private ConsultaGeralPropostaProgramaDao dao;
	
	private boolean checkAno;
	private boolean checkIes;
	private boolean checkPrograma;
	
	/** Ano da consulta */
	private int ano;
	
	/** Representa um Instituição de Ensino */
	private InstituicaoEnsino ies;
	
	/** Representa o programa de pós-graduaçãp a se consultado */
	private Programa programa;
	
	/** Representa uma lista de programas de pós-graduação */
	private List<SelectItem> programas;
	
	/** Representa a sigla do nome da Instituição de Ensino */
	private String nomeSiglaIes;
	
	/** Representa o nome do programa de pós-graduação */
	private String nomePrograma;
	
	/** Representa um mapa com o resultado da consulta das propostas de programa de pós-graduação */
	private Map<InstituicaoEnsino, Map<FormularioMetadadoPrograma, List<Programa>>> mapaIesFormularioPrograma;
	
	/**
	 * Inicia os objetos do caso de uso
	 */
	private void reset(){
		checkAno = false;
		checkIes = false;
		checkPrograma = false;
		
		ano = CalendarUtil.getAnoAtual();
		
		ies = new InstituicaoEnsino();
		programa = new Programa();
		programas = new ArrayList<SelectItem>();

		nomeSiglaIes = null;
		nomePrograma = null;
		
		mapaIesFormularioPrograma = new LinkedHashMap<InstituicaoEnsino, Map<FormularioMetadadoPrograma,List<Programa>>>();
		
		setLimitacaoConsulta(new ControladorLimiteConsulta());
	}
	
	/**
	 * Método responsável por redirecionar para a página da consulta
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public String irParaConsulta() throws ConfiguracaoAmbienteException, Exception {
		checkTransacao(TRANSACAO);
		
		reset();
		
		return LISTAGEM;
	}
	
	/**
	 * Realiza a consulta das propostas de programa de pós-graduação de acordo com 
	 * os parâmetros informados
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 * @throws IOException
	 * @throws SQLException
	 */
	public String consultar() throws DAOException, ConfiguracaoAmbienteException, IOException, SQLException{
		checkTransacao(TRANSACAO);
		
		if(!validate())
			return null;
		
		int anoConsulta = 0;
		if(checkAno)
			anoConsulta = ano;
		
		long idIesConsulta = 0;
		if(checkIes)
			idIesConsulta = ies.getId();
		
		long idProgramaConsulta = 0;
		if(checkPrograma)
			idProgramaConsulta = programa.getId();
			
		mapaIesFormularioPrograma = dao.findGeral(anoConsulta, idIesConsulta, idProgramaConsulta, getLimitacaoConsulta());
		
		if(mapaIesFormularioPrograma.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		if (getLimitacaoConsulta().getQuantidadeTotalRegistro() > getLimitacaoConsulta().getLimiteMaximoConsulta())
			addMensagemAviso(MensagensArquitetura.LIMITE_MAXIMO_CONSULTA, getLimitacaoConsulta().getLimiteMaximoConsulta());
		
		return LISTAGEM;
	}
	
	/**
	 * Valida os campos da consulta
	 * 
	 * @return
	 */
	private boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		if(checkAno)
			ValidatorUtil.validateRequiredFiltroBusca(ano, "Ano", lista);
		
		if(checkIes)
			ValidatorUtil.validateRequiredFiltroBusca(ies, "Instituição de Ensino", lista);
		
		if(checkPrograma)
			ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", lista);
			
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Exibe os Metadados de um Programa
	 * 
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public void visualizar() throws DAOException, ConfiguracaoAmbienteException{
		checkTransacao(TRANSACAO);
		
		long idFormulario = getParameterLong("id_formulario");
		getGenericDao().checkExitencia(FormularioMetadadoPrograma.class, idFormulario);
		
		long idPrograma = getParameterLong("id_programa");
		getGenericDao().checkExitencia(Programa.class, idPrograma);
		
		nomeSiglaIes = getParameter("ds_ies");
		nomePrograma = getParameter("ds_programa");
		
		objView = getDao(FormularioMetadadoProgramaDao.class).findProjetadoById(idFormulario);

		List<DetalheMetadadoPrograma> detalhes = new ArrayList<DetalheMetadadoPrograma>(); 
		for(MetadadosPrograma m : objView.getMetadados())
			detalhes.addAll(m.getDetalhesMetadadoPrograma());
		
		HashMap<Long, List<ConteudoMetadado>> mapConteudo = getDao(ConteudoMetadadoDao.class).findByDetalhesProgramaMap(detalhes, idPrograma);
		for(MetadadosPrograma m : objView.getMetadados()){
			for(DetalheMetadadoPrograma d : m.getDetalhesMetadadoPrograma()){
				if(mapConteudo.containsKey(d.getId())){
					d.setConteudosMetadado(mapConteudo.get(d.getId()));
				}
			}
		}
	}
	
	/**
	 * Método utilizado por retorna a listagem de Programa associados a IES selecionada
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws Exception
	 */
	public void atualizarProgramas(AjaxBehaviorEvent a) throws ConfiguracaoAmbienteException, Exception {
		checkIes = true;
		
		if(ies != null && ies.getId() != 0)
			programas = toSelectItens(getDao(ProgramaDao.class).findByIES(ies.getId(), null, false), "id", "descricao");
		else
			programas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
	}

	public List<SelectItem> getComboProgramas() throws Exception{
		return programas;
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

	public InstituicaoEnsino getIes() {
		return ies;
	}

	public void setIes(InstituicaoEnsino ies) {
		this.ies = ies;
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

	public String getNomeSiglaIes() {
		return nomeSiglaIes;
	}

	public void setNomeSiglaIes(String nomeSiglaIes) {
		this.nomeSiglaIes = nomeSiglaIes;
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}

	public boolean isCheckAno() {
		return checkAno;
	}

	public void setCheckAno(boolean checkAno) {
		this.checkAno = checkAno;
	}

	public int getAno() {
		return ano;
	}

	public void setAno(int ano) {
		this.ano = ano;
	}

	public Map<InstituicaoEnsino, Map<FormularioMetadadoPrograma, List<Programa>>> getMapaIesFormularioPrograma() {
		return mapaIesFormularioPrograma;
	}

	public void setMapaIesFormularioPrograma(
			Map<InstituicaoEnsino, Map<FormularioMetadadoPrograma, List<Programa>>> mapaIesFormularioPrograma) {
		this.mapaIesFormularioPrograma = mapaIesFormularioPrograma;
	}

}
