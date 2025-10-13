package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.AreaConcentracaoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dao.LinhaPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoLinhaPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoLinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;

/**
 * MBean responsável por ligar com a listagem de {@link ProjetoPesquisa} 
 * @author Jusabe Samuel
 */
public class ListagemProjetoPesquisaMBean extends ProgramaIesMBean<ProjetoPesquisa> {

	public final static String LISTAGEM = "/coleta_online/projetoPesquisa/listaProjetoPesquisa";
	
	//////////DAOs usados nas consultas/////////////
		@Inject
		private ProjetoPesquisaDao projetoPesquisaDao;
		
		@Inject 
		private ProjetoLinhaPesquisaDao projetoLinhaPesquisaDao;
	
	//////////Variáveis usadas no filtro da tela da listagem /////////////
		private boolean checkProjeto;
		private boolean checkLinha;
		private boolean checkArea;
		private boolean checkAno;



		private boolean checkPeriodo;
		private boolean checkNatureza, checkSituacao;
		private boolean checkMembro, checkResponsavel;
		
		private String nomeProjeto, nomeMembro, nomeMembroResponsavel;
		private long idLinha, idAreaConcentracao, idNatureza, idSituacao;
		
		private int ano;
		private Date dataInicial, dataFinal;
		
	//////////Variáveis usadas na consulta do DAO para listar os projetos /////////////
		private String nomeProjetoConsulta, nomeMembroConsulta, nomeMembroResponsavelConsulta;
		private long idLinhaConsulta, idAreaConcentracaoConsulta, idNaturezaConsulta, idSituacaoConsulta;
		private int anoConsulta;
		private Date dataInicialConsulta, dataFinalConsulta;
		
	/** Resultado da consulta de projetos */
	private List<ProjetoPesquisa> projetos;



	/**
	 * Reset nos filtros usados na tela para a consulta dos projetos
	 */
	public void resetFiltros(){
		checkProjeto = checkLinha = checkArea = checkPeriodo = false;
		checkNatureza = checkSituacao = checkMembro = checkResponsavel = false;
		nomeProjeto = nomeMembro = nomeMembroResponsavel = "";
		idLinha = idAreaConcentracao = idNatureza = idSituacao = 0;
		checkAno = true;
		ano = CalendarUtil.getAnoAtual();
		dataInicial = dataFinal = null;
	}
	
	/**
	 * Ponto de entrada para a listagem de projetos de pesquisa
	 * @return
	 * @throws DAOException 
	 */
	public String entrarListagem() throws DAOException{
		checkTransacao(ProjetoPesquisaMBean.TRANSACAO);
		resetFiltros();
		return consultar();
	}
	
	/**
	 * Valida os dados dos filtros da consulta
	 * @param lista
	 */
	private boolean validateConsulta() {
		ListaMensagens lista = new ListaMensagens();
		if(!checkAno){
			setAno(0);
		}
		if(checkPeriodo){
			ValidatorUtil.validaOrdemTemporalDatas(dataInicial, dataFinal, true, "Período", lista );
			ValidatorUtil.validateRequiredFiltroBusca(dataInicial, "Período", lista);
			ValidatorUtil.validateRequiredFiltroBusca(dataFinal, "Período", lista);
		} else if (checkAno)
			ValidatorUtil.validateRequiredFiltroBusca(ano, "Ano", lista);
		
		if(checkProjeto){
			ValidatorUtil.validateRequiredFiltroBusca(nomeProjeto, "Projeto de Pesquisa", lista);
			ValidatorUtil.validateMaxCaracteres(nomeProjeto, 255, "Projeto de Pesquisa", lista);
		}
		if(checkLinha){
			ValidatorUtil.validateRequiredFiltroBusca(idLinha, "Linha de Pesquisa", lista);
		}
		if(checkArea){
			ValidatorUtil.validateRequiredFiltroBusca(idAreaConcentracao, "Área de Concentração", lista);
		}
		if(checkNatureza){
			ValidatorUtil.validateRequiredFiltroBusca(idNatureza, "Natureza do Projeto", lista);
		}
		if(checkSituacao){
			ValidatorUtil.validateRequiredFiltroBusca(idSituacao, "Situação", lista);
		}
		if(checkMembro){
			ValidatorUtil.validateRequiredFiltroBusca(nomeMembro, "Membro do Projeto de Pesquisa", lista);
		}
		if(checkResponsavel){
			ValidatorUtil.validateRequiredFiltroBusca(nomeMembroResponsavel, "Responsável pelo Projeto de Pesquisa", lista);
		}
		
		addMensagens(lista);

		return lista.isEmpty();
	}
	
	/**
	 * Ponto de entrada para a consulta de projetos de pesquisa
	 * @return
	 * @throws DAOException
	 */
	public String consultar() throws DAOException {
		checkTransacao(ProjetoPesquisaMBean.TRANSACAO);
		
		if(!validateConsulta()){
			return null;
		}

		setParametrosConsultaCarregarListagem();
		
		carregarDadosListagem();

		if(projetos.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		}

		return redirect(LISTAGEM);
	}
	
	/**
	 * Seta os parametros a serem passados para a consulta de projetos
	 */
	private void setParametrosConsultaCarregarListagem() {
		nomeProjetoConsulta = nomeMembroConsulta = nomeMembroResponsavelConsulta = null;
		idLinhaConsulta = idAreaConcentracaoConsulta = idNaturezaConsulta = idSituacaoConsulta = anoConsulta = 0;
		
		if(checkProjeto){
			nomeProjetoConsulta = nomeProjeto;
		}
		if(checkLinha){
			idLinhaConsulta = idLinha;
		}
		if(checkArea){
			idAreaConcentracaoConsulta = idAreaConcentracao;
		}
		if(checkNatureza){
			idNaturezaConsulta = idNatureza;
		}
		if(checkSituacao){
			idSituacaoConsulta = idSituacao;
		}
		if(checkMembro){
			nomeMembroConsulta = nomeMembro;
		}
		if(checkResponsavel){
			nomeMembroResponsavelConsulta = nomeMembroResponsavel;
		}
		if(checkPeriodo){
			dataInicialConsulta = dataInicial;
			dataFinalConsulta = dataFinal;
			anoConsulta = 0;
		} else if(checkAno)
			anoConsulta = ano;
			

		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
	}

	@Override
	public void carregarDadosListagem() throws DAOException{		
		projetos = projetoPesquisaDao.findGeral(anoConsulta, 
												nomeProjetoConsulta, 
												idLinhaConsulta, 
												idAreaConcentracaoConsulta, 
												idNaturezaConsulta, 
												idSituacaoConsulta, 
												getProgramaAtual().getId(), 
												0,
												0,
												nomeMembroConsulta, 
												nomeMembroResponsavelConsulta, 
												getPaginacao(),
												null,
												checkPeriodo ? dataInicial : null,
												checkPeriodo ? dataFinal : null);
		
		if(!projetos.isEmpty()){
			HashMap<ProjetoPesquisa, ProjetoLinhaPesquisa> mapa = projetoLinhaPesquisaDao.findByProjetoPesquisaAno(SucupiraUtil.getIdsObjetos(projetos), ano);
			for(ProjetoPesquisa projeto : projetos){
				ProjetoLinhaPesquisa projetoLinhaPesquisa = mapa.get(projeto);
				if(projetoLinhaPesquisa != null){
					projeto.setLinhaPesquisa(projetoLinhaPesquisa.getLinhaPesquisa());
				}
			}
		}
	}
	
	public void selecionaAreaConcentracaoBusca(AjaxBehaviorEvent e) throws DAOException {
		idLinha = 0;		
	}
	
	/**
	 * Retorna o combo de áreas de concentração com base no programa
	 * @return
	 */
	public Collection<SelectItem> getComboAreaConcentracao() {
		return toSelectItens(getDao(AreaConcentracaoProgramaDao.class).findByPrograma(getProgramaAtual().getId()), "id", "nome");
	}
	
	/**
	 * Retorna o combo de linha de pesquisa com base no programa e área de concentração
	 * @return
	 */
	public Collection<SelectItem> getComboLinhaPesquisa() {
		if(checkArea && idAreaConcentracao > 0){
			return toSelectItens(getDao(LinhaPesquisaDao.class).findByAreaConcentracao(idAreaConcentracao), "id", "nome");
		}
		return toSelectItens(getDao(LinhaPesquisaDao.class).findByPrograma(getProgramaAtual().getId()), "id", "nome");
	}

	public boolean isCheckProjeto() {
		return checkProjeto;
	}

	public void setCheckProjeto(boolean checkProjeto) {
		this.checkProjeto = checkProjeto;
	}

	public boolean isCheckLinha() {
		return checkLinha;
	}

	public void setCheckLinha(boolean checkLinha) {
		this.checkLinha = checkLinha;
	}

	public boolean isCheckArea() {
		return checkArea;
	}

	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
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

	public boolean isCheckMembro() {
		return checkMembro;
	}

	public void setCheckMembro(boolean checkMembro) {
		this.checkMembro = checkMembro;
	}

	public boolean isCheckResponsavel() {
		return checkResponsavel;
	}

	public void setCheckResponsavel(boolean checkResponsavel) {
		this.checkResponsavel = checkResponsavel;
	}

	public int getAno() {
		return ano;
	}

	public void setAno(int ano) {
		this.ano = ano;
	}

	public String getNomeProjeto() {
		return nomeProjeto;
	}

	public void setNomeProjeto(String nomeProjeto) {
		this.nomeProjeto = nomeProjeto;
	}

	public String getNomeMembro() {
		return nomeMembro;
	}

	public void setNomeMembro(String nomeMembro) {
		this.nomeMembro = nomeMembro;
	}

	public String getNomeMembroResponsavel() {
		return nomeMembroResponsavel;
	}

	public void setNomeMembroResponsavel(String nomeMembroResponsavel) {
		this.nomeMembroResponsavel = nomeMembroResponsavel;
	}

	public long getIdLinha() {
		return idLinha;
	}

	public void setIdLinha(long idLinha) {
		this.idLinha = idLinha;
	}

	public long getIdAreaConcentracao() {
		return idAreaConcentracao;
	}

	public void setIdAreaConcentracao(long idAreaConcentracao) {
		this.idAreaConcentracao = idAreaConcentracao;
	}

	public long getIdNatureza() {
		return idNatureza;
	}

	public void setIdNatureza(long idNatureza) {
		this.idNatureza = idNatureza;
	}

	public long getIdSituacao() {
		return idSituacao;
	}

	public void setIdSituacao(long idSituacao) {
		this.idSituacao = idSituacao;
	}

	public List<ProjetoPesquisa> getProjetos() {
		return projetos;
	}

	public void setProjetos(List<ProjetoPesquisa> projetos) {
		this.projetos = projetos;
	}

	public boolean isCheckAno() {
		return checkAno;
	}

	public void setCheckAno(boolean checkAno) {
		this.checkPeriodo = !checkAno;
		this.checkAno = checkAno;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkAno = !checkPeriodo;
		this.checkPeriodo = checkPeriodo;
	}

	public Date getDataInicial() { return dataInicial; 	}

	public void setDataInicial(Date dataInicial) {
		this.dataInicial = dataInicial;
	}

	public Date getDataFinal() {
		return dataFinal;
	}

	public void setDataFinal(Date dataFinal) {
		this.dataFinal = dataFinal;
	}

	public Date getDataInicialConsulta() {
		return dataInicialConsulta;
	}

	public void setDataInicialConsulta(Date dataInicialConsulta) {
		this.dataInicialConsulta = dataInicialConsulta;
	}

	public Date getDataFinalConsulta() {
		return dataFinalConsulta;
	}

	public void setDataFinalConsulta(Date dataFinalConsulta) {
		this.dataFinalConsulta = dataFinalConsulta;
	}
}
