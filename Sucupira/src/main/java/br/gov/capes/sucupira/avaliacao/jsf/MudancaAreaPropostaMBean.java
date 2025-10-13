package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CollectionUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dao.MudancaAreaPropostaDao;
import br.gov.capes.sucupira.avaliacao.dominio.MudancaAreaProposta;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoMudancaAreaProposta;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorMudancaAreaProposta;
import br.gov.capes.sucupira.pcn.dao.PropostaInstituicaoEnsinoDao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por realizar as operações que envolve as solicitações de mudança de 
 * área da proposta de novos cursos
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class MudancaAreaPropostaMBean extends SucupiraMBean<MudancaAreaProposta>{
	
	private final static String FORM = "/cursos_novos/mudancaArea/formSolicitacaoMudancaArea";
	
	private final static String LISTAGEM = "/cursos_novos/mudancaArea/listaSolicitacoesMudancaArea";
	
	private final static long ACEITAR_SOLICITACAO_CONSULTOR = 1;
	
	private final static long HOMOLOGAR_MUDANCA_AREA = 2;
	
	/** Responsável pelas validações de regra de negócio de mudança de área */
	@EJB
	private ProcessadorMudancaAreaProposta processador;
	
	/** Indica uma operação */
	private Long operacao;
	
	/** Indica se a consulta é pelo número/ano da proposta */
	private boolean checkNumeroAno;

	/** Indica se a consulta é pelo programa */
	private boolean checkPrograma;

	/** Indica se a consulta é pela área de avaliação de origem associado à proposta */
	private boolean checkAreaOrigem;
	
	/** Indica se a consulta é pela área de avaliação de destino associado à proposta */
	private boolean checkAreaDestino;
	
	/** Indica a desabilitação de área de origem da consulta */
	private boolean disabledAreaOrigem;
	
	/** Indica a desabilitação de área de destino da consulta */
	private boolean disabledAreaDestino;
	
	/** Armazena o número da proposta utilizado na consulta */
	private Long numero;

	/** Armazena o ano da proposta utilizado na consulta */
	private Long ano;
	
	/** Armazena o programa utilizado na consulta */
	private String programa;

	/** Armazena a área de avaliação de origem utilizada na consulta */
	private AreaAvaliacao areaOrigem;
	
	/** Armazena a área de avaliação de destino utilizada na consulta */
	private AreaAvaliacao areaDestino;
	
	/** Indica às solicitações de mudança de área recuperadas na consulta */
	private List<MudancaAreaProposta> solicitacoes;
	
	/**
	 * Construtor padrão
	 */
	public MudancaAreaPropostaMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		operacao = null;
		
		checkNumeroAno = false;
		checkPrograma = false;
		checkAreaOrigem = false;
		checkAreaDestino = false;
		disabledAreaOrigem = false;
		disabledAreaDestino = false;
		
		numero = null;
		ano = null;		
		programa = new String();
		areaOrigem = new AreaAvaliacao();
		areaDestino = new AreaAvaliacao();
		
		obj = new MudancaAreaProposta();
		
		solicitacoes = new ArrayList<MudancaAreaProposta>();
	}
	
	/**
	 * Responsável por aceitar solicitação de mudança de área referente ao consultador
	 * 
	 * @return
	 */
	public String aceitarSolicitacaoConsultor(){
		reset();
		operacao = ACEITAR_SOLICITACAO_CONSULTOR;
		
		if(!getUsuarioLogado().getCoordenadorArea().isCoordenaVariasAreas()){
			checkAreaOrigem = true;
			disabledAreaOrigem = true;
			
			areaOrigem = getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao();
		}
		
		return consultar();
	}
	
	/**
	 * Responsável pela homologação de mudança de área
	 * 
	 * @return
	 */
	public String homologarMudancaArea(){
		reset();
		operacao = HOMOLOGAR_MUDANCA_AREA;
		
		if(!getUsuarioLogado().getCoordenadorArea().isCoordenaVariasAreas()){
			checkAreaDestino = true;
			disabledAreaDestino = true;
			
			areaDestino = getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao();
		}
		
		return consultar();
	}
	
	/**
	 * Método responsável pela consulta de mudança de área
	 * 
	 * @return
	 */
	public String consultar(){
		ListaMensagens lista = carregaListagem();
		if(!lista.isEmpty()){
			addMensagens(lista);
			return LISTAGEM;
		}
		
		if(solicitacoes.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(LISTAGEM);
	}
	
	public ListaMensagens carregaListagem() {
		Long numSol = null;
		Long anoSol = null;
		String nomePrograma = null;
		List<Long> idsAreaOrigem = new ArrayList<Long>();
		List<Long> idsAreaDestino = new ArrayList<Long>();
		
		ListaMensagens lista = new ListaMensagens();
		
		if(checkNumeroAno) {
			if(ValidatorUtil.isEmpty(numero))
				ValidatorUtil.validateRequiredFiltroBusca(numero, "Número/Ano", lista);
			else if(ValidatorUtil.isEmpty(ano))
				ValidatorUtil.validateRequiredFiltroBusca(ano, "Número/Ano", lista);
			numSol = numero;
			anoSol = ano;
		}

		if(checkPrograma){
			ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", lista);
			nomePrograma = programa;
		}

		if(checkAreaOrigem){
			ValidatorUtil.validateRequiredFiltroBusca(areaOrigem.getId(), "Área de Origem", lista);
			idsAreaOrigem.add(areaOrigem.getId());
		}else if(!checkAreaOrigem && isAceitarSolicitacaoConsultor()){
			idsAreaOrigem.addAll(CollectionUtil.getIds(getUsuarioLogado().getCoordenadorArea().getAreas()));
		}
		
		if(checkAreaDestino){
			ValidatorUtil.validateRequiredFiltroBusca(areaDestino.getId(), "Área de Destino", lista);
			idsAreaDestino.add(areaDestino.getId());
		}else if(!checkAreaDestino && isHomologarMudancaArea()){
			idsAreaDestino.addAll(CollectionUtil.getIds(getUsuarioLogado().getCoordenadorArea().getAreas()));
		}
		
		solicitacoes = getDao(MudancaAreaPropostaDao.class).findGeral(numSol, anoSol, nomePrograma, idsAreaOrigem, idsAreaDestino, getSituacao());
		
		return lista;
	}
	
	public long getQtdSolicitacoesMudancaArea() throws Exception{
		try {
			reset();
			operacao = HOMOLOGAR_MUDANCA_AREA;
			
			if(!getUsuarioLogado().getCoordenadorArea().isCoordenaVariasAreas()){
				checkAreaDestino = true;
				disabledAreaDestino = true;
				
				areaDestino = getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao();
			}
			
			carregaListagem();
			return solicitacoes.size();
		}catch(Exception e) {
			List<Long> idsAreaOrigem = new ArrayList<Long>();
			if(!getUsuarioLogado().getCoordenadorArea().isCoordenaVariasAreas()){
				idsAreaOrigem.add(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId());
			}else {
				idsAreaOrigem.addAll(CollectionUtil.getIds(getUsuarioLogado().getCoordenadorArea().getAreas()));
			}
			return getDao(MudancaAreaPropostaDao.class).findQtdGeral(idsAreaOrigem, getSituacao());			
		}
	}
	
	public long getQtdAceitarSolicitacoesMudancaArea() throws Exception{
		try {
			reset();
			operacao = ACEITAR_SOLICITACAO_CONSULTOR;
			
			if(!getUsuarioLogado().getCoordenadorArea().isCoordenaVariasAreas()){
				checkAreaOrigem = true;
				disabledAreaOrigem = true;
				
				areaOrigem = getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao();
			}
			carregaListagem();
			return solicitacoes.size();
		}catch(Exception e) {
			List<Long> idsAreaOrigem = new ArrayList<Long>();
			if(!getUsuarioLogado().getCoordenadorArea().isCoordenaVariasAreas()){
				idsAreaOrigem.add(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId());
			}else {
				idsAreaOrigem.addAll(CollectionUtil.getIds(getUsuarioLogado().getCoordenadorArea().getAreas()));
			}
			return getDao(MudancaAreaPropostaDao.class).findQtdGeral(idsAreaOrigem, getSituacao());			
		}
	}
	
	
	/**
	 * Responsável por redirencionar para a página de homologação
	 * 
	 * @param solicitacao
	 * @return
	 */
	public String preHomologar(MudancaAreaProposta solicitacao){
		obj = solicitacao;
		obj.getProposta().setIntituicaoEnsino(getDao(PropostaInstituicaoEnsinoDao.class).findPrincipalByProposta(obj.getProposta().getId()));
		
		if(isAceitarSolicitacaoConsultor())
			obj.getProposta().setJustificativa(obj.getProposta().getSituacao().getDescricao());
		
		return redirect(FORM);
	}
	
	/**
	 * Responsável por aceitar a mudança de área pelo coordenador da área de origem 
	 * sugerido por um consultor
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public String aceitar() throws DAOException, NegocioException{
		processador.aceitar(obj);
		addMensagemInformacao("A solicitação de mudança de área foi homologada com sucesso.");
		return consultar();
	}
	
	/**
	 * Responsável por recusar a mudança de área pelo coordenador da área de origem 
	 * sugerido por um consultor
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public String recusarAceitar() throws DAOException, NegocioException{
		processador.recusarCoordenadorAreaOrigem(obj);
		addMensagemInformacao("A solicitação de mudança de área foi recusada com sucesso.");
		return consultar();
	}
	
	/**
	 * Responsável por homologar a mudança de área da proposta
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public String homologar() throws DAOException, NegocioException{
		processador.homologar(obj);
		return consultar();
	}
	
	/**
	 * Responsável por recusar a mudança de área da proposta
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public String recusar() throws DAOException, NegocioException{
		processador.recusar(obj);
		return consultar();
	}
	
	/**
	 * Responsável por recuperar o cooredenador de área
	 * 
	 * @return
	 */
	public AreaAvaliacao getAreaAvaliacaoCoordenador(){
		return getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao();
	}
	
	/**
	 * Responsável por retornar a situação de proposta de mudança de área
	 * 
	 * @return
	 */
	public long getSituacao(){
		if(isAceitarSolicitacaoConsultor())
			return SituacaoMudancaAreaProposta.SOLICITADA_PELO_CONSULTOR;
		else if(isHomologarMudancaArea())
			return SituacaoMudancaAreaProposta.SOLICITADA_PELO_COORDENADOR;
		else 
			return 0;
	}
	
	/**
	 * Responsável por retornar as áreas de avaliação de origem
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasAvaliacaoOrigem() throws Exception {
		if(getUsuarioLogado().getCoordenadorArea().isCoordenaVariasAreas() && isAceitarSolicitacaoConsultor())
			return toSelectItens(getUsuarioLogado().getCoordenadorArea().getAreas(), "id", "nome");
		else
			return toSelectItens(getDao(AreaAvaliacaoDao.class).findAllAtivos(), "id", "nome");
	}
	
	/**
	 * Responsável por retornar as áreas de avaliação de destino
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasAvaliacaoDestino() throws Exception {
		if(getUsuarioLogado().getCoordenadorArea().isCoordenaVariasAreas() && isHomologarMudancaArea())
			return toSelectItens(getUsuarioLogado().getCoordenadorArea().getAreas(), "id", "nome");
		else
			return toSelectItens(getDao(AreaAvaliacaoDao.class).findAllAtivos(), "id", "nome");
	}
	
	/**
	 * Responsável por aceitar a solicitação de mudança de área pelo consultador
	 * 
	 * @return
	 */
	public boolean isAceitarSolicitacaoConsultor(){
		return operacao != null && operacao == ACEITAR_SOLICITACAO_CONSULTOR;
	}
	
	/**
	 * Responsável pela homologação de mudança de área
	 * 
	 * @return
	 */
	public boolean isHomologarMudancaArea(){
		return operacao != null && operacao == HOMOLOGAR_MUDANCA_AREA;
	}

	public List<MudancaAreaProposta> getSolicitacoes() {
		return solicitacoes;
	}

	public void setSolicitacoes(List<MudancaAreaProposta> solicitacoes) {
		this.solicitacoes = solicitacoes;
	}

	public boolean isCheckNumeroAno() {
		return checkNumeroAno;
	}

	public void setCheckNumeroAno(boolean checkNumeroAno) {
		this.checkNumeroAno = checkNumeroAno;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public boolean isCheckAreaOrigem() {
		return checkAreaOrigem;
	}

	public void setCheckAreaOrigem(boolean checkAreaOrigem) {
		this.checkAreaOrigem = checkAreaOrigem;
	}

	public boolean isCheckAreaDestino() {
		return checkAreaDestino;
	}

	public void setCheckAreaDestino(boolean checkAreaDestino) {
		this.checkAreaDestino = checkAreaDestino;
	}

	public Long getNumero() {
		return numero;
	}

	public void setNumero(Long numero) {
		this.numero = numero;
	}

	public Long getAno() {
		return ano;
	}

	public void setAno(Long ano) {
		this.ano = ano;
	}

	public String getPrograma() {
		return programa;
	}

	public void setPrograma(String programa) {
		this.programa = programa;
	}

	public AreaAvaliacao getAreaOrigem() {
		return areaOrigem;
	}

	public void setAreaOrigem(AreaAvaliacao areaOrigem) {
		this.areaOrigem = areaOrigem;
	}

	public AreaAvaliacao getAreaDestino() {
		return areaDestino;
	}

	public void setAreaDestino(AreaAvaliacao areaDestino) {
		this.areaDestino = areaDestino;
	}

	public boolean isDisabledAreaOrigem() {
		return disabledAreaOrigem;
	}

	public void setDisabledAreaOrigem(boolean disabledAreaOrigem) {
		this.disabledAreaOrigem = disabledAreaOrigem;
	}

	public boolean isDisabledAreaDestino() {
		return disabledAreaDestino;
	}

	public void setDisabledAreaDestino(boolean disabledAreaDestino) {
		this.disabledAreaDestino = disabledAreaDestino;
	}

}