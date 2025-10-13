package br.gov.capes.sucupira.publico.jsf;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dao.TipoParticipacaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacao;

/**
 * MBean responsável por cuidar da consulta pública dos participantes externos do programa
 * 
 * @author Jusabe Samuel
 *
 */
@Named
@ViewScoped
public class ParticipanteExternoPublicoMBean extends BaseConsultaPublicaMBean<ParticipanteProgramaIes> {

	/** Página com os filtros e o relatório */
	private final static String LISTA = "/public/consultas/coleta/participanteExterno/listaParticipanteExterno";
	private final static String VIEW = "/public/consultas/coleta/participanteExterno/viewParticipanteExterno";
	
	@Inject
	protected FiltroConsultaColetaMBean filtroConsulta;
	
	/** Usado nos filtros da página */
	private boolean checkNome;
	
	/** Representa o nome do participante */
	private String nome;
	
	/** Representa uma lista dos tipo de participação */
	private List<TipoParticipacao> tipos;
	
	/** Usadas na consulta de participante externo */
	private String nomeConsulta;
	
	/** Representa uma lista de participação utilizados na consulta */
	private List<TipoParticipacao> tiposConsulta;
	
	/** Indica os participantes encontrados na consulta */
	private List<ParticipanteProgramaIes> participantes;
	
	/** Participante que será visualizado */
	private HashMap<String, Object> participante;
	
	/**
	 * Construtor
	 */
	public ParticipanteExternoPublicoMBean() throws Exception{
		reset();
		preencherTiposParticipacao();
	}

	public void reset() throws Exception{
		resetCamposBase();
		
		checkNome = false; 
		
		nome = "";
		tipos = new ArrayList<TipoParticipacao>();
		
		participantes = new ArrayList<ParticipanteProgramaIes>();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTA);
	}
	
	/**
	 * Método responsável por recuperar os filtros inseridos na tela inicial do portal público através de sessão
	 * 
	 * @throws Exception
	 */
	@PostConstruct
	public void recuperaFiltro() throws Exception {
		primeiraConsulta = !getParameterBoolean("popup");
		
		if (primeiraConsulta) {
			ano = filtroConsulta.recuperaAno();
			instituicaoEnsino = filtroConsulta.recuperaIes();
			if (instituicaoEnsino.getId() > 0)
				atualizarProgramas(null);
			programa = filtroConsulta.recuperaPrograma();
			
			if(ValidatorUtil.isNotEmpty(ano) && ValidatorUtil.isNotEmpty(instituicaoEnsino) && ValidatorUtil.isNotEmpty(programa))
				consultar();
		}
	}

	public boolean validate() throws DAOException {
		ListaMensagens lista = new ListaMensagens();
		
		validateCamposBase(lista);
		
		if(checkNome)
			ValidatorUtil.validateRequiredFiltroBusca(nome, "Participante Externo", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}

	public void consultar() throws Exception {
		
		participantes = new ArrayList<ParticipanteProgramaIes>();
		
		if(!validate())
			return;
		
		participantes = new ArrayList<ParticipanteProgramaIes>();
		nomeConsulta = "";
		
		if(checkNome)
			nomeConsulta = nome;
		
		tiposConsulta = new ArrayList<TipoParticipacao>();
		for(TipoParticipacao tp : tipos){
			if(tp.isMarcado())
				tiposConsulta.add(tp);
		}
		
		setPaginacao(new PaginacaoListagem(1));
		carregarDadosListagem();
		
		if(participantes.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
	}
	
	/**
	 * Responsável por carregar os dados da listagem
	 */
	public void carregarDadosListagem() throws Exception{
		participantes = getDao(ParticipanteExternoDao.class).consultaPUBLICO(	nomeConsulta, 
																				instituicaoEnsino.getId(), 
																				programa.getId(), 
																				ano, 
																				tiposConsulta, 
																				getPaginacao());
	}

	public String visualizar() throws Exception {
		long idParticipante = getParameterLong("id_participante");
		getGenericDao().checkExitencia(ParticipanteProgramaIes.class, idParticipante);

		participante = getDao(ParticipanteExternoDao.class).findParticipantePUBLICO(idParticipante);
		return null;
	}

	/**
	 * Usado para preencher a lista de tipos de participação
	 */
	private void preencherTiposParticipacao() {
		tipos = getDao(TipoParticipacaoDao.class).findAllAtivos();
	}

	public boolean isCheckNome() {
		return checkNome;
	}

	public void setCheckNome(boolean checkNome) {
		this.checkNome = checkNome;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public List<TipoParticipacao> getTipos() {
		return tipos;
	}

	public void setTipos(List<TipoParticipacao> tipos) {
		this.tipos = tipos;
	}

	public List<ParticipanteProgramaIes> getParticipantes() {
		return participantes;
	}

	public void setParticipantes(List<ParticipanteProgramaIes> participantes) {
		this.participantes = participantes;
	}

	public HashMap<String, Object> getParticipante() {
		return participante;
	}

	public void setParticipante(HashMap<String, Object> participante) {
		this.participante = participante;
	}
	
}
