package br.gov.capes.sucupira.publico.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ContentNotFoundException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteTurma;
import br.gov.capes.sucupira.coletaonline.dominio.Turma;
import br.gov.capes.sucupira.coletaonline.jsf.TurmaHelper;

/**
 * MBean responsável por cuidar da consulta pública das turmas de um programa
 * 
 * @author Jusabe Samuel
 *
 */
@Named
@ViewScoped
public class TurmaPublicaMBean extends BaseConsultaPublicaMBean<Turma> {

	/** Página com os filtros e o relatório */
	private final static String LISTA = "/public/consultas/coleta/turma/listaTurma";
//	private final static String VIEW = "/public/consultas/coleta/turma/viewTurma";
	
	@Inject
	protected FiltroConsultaColetaMBean filtroConsulta;
	
	/** Representa o resultado da consulta */
	private List<Turma> turmas;
	
	/** Representa a turma selecionada */
	private Turma turma;
	
	/** Filtros utilizados na consulta */
	private boolean checkTurma;
	private String nomeTurma;
	
	/** Usado na consulta da turma */
	private String nomeConsulta;

	/**
	 * Construtor padrão
	 */
	public TurmaPublicaMBean() throws Exception{
		reset();
	}
	
	public void reset() throws Exception{
  		
		resetCamposBase();
		
		checkTurma = false;
		
		nomeTurma = "";
		turmas = new ArrayList<Turma>();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTA);
	}
	
	public boolean validate() throws DAOException {
		ListaMensagens lista = new ListaMensagens();
		
		validateCamposBase(lista);
		
		if(checkTurma)
			ValidatorUtil.validateRequiredFiltroBusca(nomeTurma, "Turma", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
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
	
	public void consultar() throws Exception {

		turmas = new ArrayList<Turma>();
		
		if(!validate())
			return;
		
		nomeConsulta = null;
		if(checkTurma)
			nomeConsulta = nomeTurma;

		setPaginacao(new PaginacaoListagem(1));
		
		carregarDadosListagem();		
		
		if(turmas.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
	}
	
	/**
	 * Método responsável por carregar os dados da listagem
	 */
	public void carregarDadosListagem() throws Exception{

		turmas = TurmaHelper.findGeral(	true, true, 
										0, 
										ano, 
										nomeConsulta, 
										0, 
										null, 
										getPrograma().getId(), 
										getInstituicaoEnsino().getId(), 
										0,
										0,
										0,
										0,
										getPaginacao());
	}

	public List<Turma> getTurmas() {
		return turmas;
	}

	public void setTurmas(List<Turma> turmas) {
		this.turmas = turmas;
	}

	public Turma getTurma() {
		return turma;
	}

	public void setTurma(Turma turma) {
		this.turma = turma;
	}

	public String visualizar() throws DAOException, ContentNotFoundException {
		long idTurma = getParameterLong("idTurma");
		int ano = getParameterInt("ano");
		getGenericDao().checkExitencia(Turma.class, idTurma);
		
		turma = getGenericDao().findByPrimaryKey(Turma.class, idTurma);
		turma.getTurmaDisciplinaCurso();
		turma.setDocentesTurma(getGenericDao().findByField(DocenteTurma.class, "turma.id", turma.getId(), "relacionamento.subPapel.pessoa.nmPessoa", "asc"));
		
		return null;
	}

	@Override
	public String cancelar(){
		finalizarOperacao();
		return INDEX;
	}

	public boolean isCheckTurma() {
		return checkTurma;
	}
	public void setCheckTurma(boolean checkTurma) {
		this.checkTurma = checkTurma;
	}
	
	public int getAno() {
		return ano;
	}

	public void setAno(int ano) {
		this.ano = ano;
	}

	public String getNomeTurma() {
		return nomeTurma;
	}
	public void setNomeTurma(String nomeTurma) {
		this.nomeTurma = nomeTurma;
	}
}
