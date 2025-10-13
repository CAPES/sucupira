package br.gov.capes.sucupira.ppgcoleta.jsf;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.annotation.PostConstruct;
import javax.faces.event.ActionEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.ppgcoleta.dao.FilaProcessamentoDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddProgramaDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddProgramaSituacaoDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaSituacao;
import br.gov.capes.sucupira.ppgcoleta.dominio.ETipoSituacaoAddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.FilaProcessamento;
import br.gov.capes.sucupira.ppgcoleta.dominio.PainelAcompanhamentoDto;
import br.gov.capes.sucupirabase.jsf.PortalColetaOnlineMBean;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por gerenciar a tela do caso de uso para acompanhamento dos envios de dados.
 * Disponível para perfis: Coordenador de Programa, Pró-reitor e Gestor DAV
 * 
 * @author taeko
 *
 */
@Named
@ViewScoped
public class PainelAcompanhamentoEnvioColetaMBean extends SucupiraMBean {

	private static final String PAINEL_ACOMPANHAMENTO = "/coleta_online/envioColeta/painelAcompanhamentoEnvioColeta";
	
	/** Identificador do calendário selecionado para consulta */
	private long idCalendario;
	
	/** Identificador do programa selecionado para consulta */
	private long idPrograma;
	
	/** Identificador da instituição de ensino selecionada para consulta */
	private long idIes;
	
	/** Mapa com as situações do envio agrupadas pelo envio*/
	private Map<AddPrograma, Map<ETipoSituacaoAddPrograma,AddProgramaSituacao>> mapaHistoricos;
	
	/** Lista de entidades utilizadas para montar o painel */
	private List<PainelAcompanhamentoDto> entidades;

	@PostConstruct
	private void reset(){
		idCalendario = 0;
		idIes = 0;
		idPrograma = 0;
	}
	
	/**
	 * Inicia o caso de uso para usuário perfil coordenador de programa e pró-reitor
	 * @return
	 */
	public String entraPainelAcompanhamento(){
		checkTransacao("coletaOnline_acompanhamentoEnvio_gerenciar");
		return redirect(PAINEL_ACOMPANHAMENTO);
	}
	
	/**
	 * Inicia o caso de uso para usuário perfil gestor DAV
	 * @return
	 */
	public String entraPainelAcompanhamentoDav(){
		checkTransacao("coletaOnline_acompanhamentoEnvioDAV_gerenciar");
		return redirect(PAINEL_ACOMPANHAMENTO);
	}
	
	/**
	 * Responsável por realizar a consulta que popula o quadro
	 * @param e
	 */
	public void carregaPainel(ActionEvent e){
		entidades = new ArrayList<PainelAcompanhamentoDto>();
		
		if(!validaConsulta(e))
			return;
		
		List<AddPrograma> envios = getDao(AddProgramaDao.class).findGeral(false, idIes, idPrograma, Arrays.asList(idCalendario), 0, null, null, false, 0l, null, null, false);
		List<FilaProcessamento> filas = getDao(FilaProcessamentoDao.class).findGeral(idIes, idPrograma, 0, idCalendario,0, 0, 0,false, null);
		
		if (envios.isEmpty() && filas.isEmpty()){
			addMensagemAvisoAjax(MensagensArquitetura.BUSCA_SEM_RESULTADOS, e.getComponent().getClientId());
			return;
		}
		
		criaMapaHistorico(envios);
		carregaDadosPainel(envios, filas);
	}

	/**
	 * Responsável por validar o preenchimento obrigatório dos campos da consulta
	 * @param e
	 * @return
	 */
	private boolean validaConsulta(ActionEvent e) {
		erros = new ListaMensagens();
		ValidatorUtil.validateRequiredFiltroBusca(idCalendario, "Calendário", erros);
		if (isAcessoProReitor() || isAcessoDav())
			ValidatorUtil.validateRequiredFiltroBusca(idIes, "Instituição de Ensino", erros);
		ValidatorUtil.validateRequiredFiltroBusca(idPrograma, "Programa", erros);
		
		if (!erros.isEmpty()){
			addMensagensAjax(erros, e.getComponent().getClientId());
			return false;
		}
		
		return true;
	}

	/**
	 * Responsável por montar a listagem com os dados do painel
	 * @param envios
	 * @param filas
	 */
	private void carregaDadosPainel(List<AddPrograma> envios, List<FilaProcessamento> filas) {
		entidades = new ArrayList<PainelAcompanhamentoDto>();
		
		for (AddPrograma envio : envios){
			PainelAcompanhamentoDto entidade = new PainelAcompanhamentoDto();
			entidade.setDataEnvio(envio.getDataFoto());
			entidade.setEnvio(true);
			entidade.setIdEnvio(envio.getId());
			entidade.setNomeCodigoPrograma(envio.getNomeCodigoPrograma());
			entidade.setIdSituacaoFila(FilaProcessamento.PROCESSAMENTO_CONCLUIDO);
			entidade.setSituacaoFila(FilaProcessamento.getDsSituacao(FilaProcessamento.PROCESSAMENTO_CONCLUIDO));
			entidade.setNomeClientela(envio.getClientelaDetalhePeriodo().getDenominacao());
			entidades.add(entidade);
		}
		
		for (FilaProcessamento fila : filas){
			if (!fila.isSituacaoConcluido()){
				PainelAcompanhamentoDto entidade = new PainelAcompanhamentoDto();
				entidade.setDataEnvio(fila.getDhUltimaAlteracao());
				entidade.setEnvio(false);
				entidade.setNomeCodigoPrograma(fila.getPrograma().getDescricao());
				entidade.setIdSituacaoFila(fila.getSituacao());
				if (!fila.isSituacaoErro() || isAcessoDav())
					entidade.setSituacaoFila(fila.getDsSituacao());
				else
					entidade.setSituacaoFila(FilaProcessamento.getDsSituacao(FilaProcessamento.NAO_PROCESSADO));
				entidade.setNomeClientela(fila.getClientelaPrograma().getClientela().getDenominacao());
				entidades.add(entidade);
			}
		}
		
		Collections.sort(entidades);
	}

	/**
	 * Responsável por criar o mapa de situações do envio
	 * @param envios
	 */
	private void criaMapaHistorico(List<AddPrograma> envios) {
		if (ValidatorUtil.isEmpty(envios))
			return;
			
		Map<AddPrograma, List<AddProgramaSituacao>> historicos = getDao(AddProgramaSituacaoDao.class).findByAddPrograma(SucupiraUtil.getIdsObjetos(envios));
		mapaHistoricos = new HashMap<AddPrograma, Map<ETipoSituacaoAddPrograma,AddProgramaSituacao>>();
		for (Entry<AddPrograma, List<AddProgramaSituacao>> pares : historicos.entrySet()){
			mapaHistoricos.put(pares.getKey(), new HashMap<ETipoSituacaoAddPrograma, AddProgramaSituacao>());
			for (AddProgramaSituacao situacao : pares.getValue())
				mapaHistoricos.get(pares.getKey()).put(ETipoSituacaoAddPrograma.getById(situacao.getTipoSituacao()), situacao);
		}
	}
	
	/**
	 * Verifica se o acesso é pelo perfil pró-reitor
	 * @return
	 */
	public boolean isAcessoProReitor(){
		return getModuloObjAtual().isPortalProReitor();
	}
	
	/**
	 * Verifica se o acesso é pelo perfil do coordenador
	 * @return
	 */
	public boolean isAcessoCoordenador(){
		return getModuloObjAtual().isPortalCoordenadorPpg();
	}
	
	/**
	 * Verifica se o acesso é pelo perfil de gestor DAV
	 * @return
	 */
	public boolean isAcessoDav(){
		return !isAcessoCoordenador() && !isAcessoProReitor();
	}
	
	/**
	 * Responsável por montar a combo de programas na consulta de acordo com o perfil e, em alguns casos, a instituição de ensino
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public Collection<SelectItem> getProgramas() throws ConfiguracaoAmbienteException, Exception{
		
		List<SelectItem> programas = new ArrayList<SelectItem>();
		
		if(isAcessoProReitor()) {
			if (idIes == 0 && !getUsuarioLogado().getProReitor().getInstituicoes().isEmpty())
				programas = toSelectItens(getDao(ProgramaDao.class).findByInstituicaoEnsino(getUsuarioLogado().getProReitor().getInstituicoes().get(0).getId()),"id","descricao");
			else
				programas = toSelectItens(getDao(ProgramaDao.class).findByInstituicaoEnsino(idIes),"id","descricao");
		} else if(isAcessoCoordenador())
			programas = BeanUtil.getBean(PortalColetaOnlineMBean.class).getProgramas();
		else 
			programas = toSelectItens(getDao(ProgramaDao.class).findByIES(idIes, null, false),"id","descricao");			
		
		if (programas.isEmpty() || programas.size() > 1)
			programas.add(0, new SelectItem(0, "-- SELECIONE --"));
		
		return programas;
	}
	
	/**
	 * Verifica se existe a situação RETORNADA no histórico do envio passado como parâmetro
	 * @param idEnvio
	 * @return
	 */
	public boolean existeSituacaoRetornada(long idEnvio){
		if (idEnvio > 0)
			return mapaHistoricos.get(new AddPrograma(idEnvio)).containsKey(ETipoSituacaoAddPrograma.RETORNADA);
		
		return false;
	}
	
	/**
	 * Verifica se existe a situação NEGADA no histórico do envio passado como parâmetro
	 * @param idEnvio
	 * @return
	 */
	public boolean existeSituacaoNegada(long idEnvio){
		if (idEnvio > 0)
			return mapaHistoricos.get(new AddPrograma(idEnvio)).containsKey(ETipoSituacaoAddPrograma.NEGADA);
		
		return false;
	}
	
	/**
	 * Verifica se existe a situação ENVIADA no histórico do envio passado como parâmetro
	 * @param idEnvio
	 * @return
	 */
	public boolean existeSituacaoEnviada(long idEnvio){
		if (idEnvio > 0)
			return mapaHistoricos.get(new AddPrograma(idEnvio)).containsKey(ETipoSituacaoAddPrograma.ENVIADA);
		
		return false;
	}
	
	/**
	 * Verifica se existe a situação HOMOLOGADA PELA PRÓ-REITORIA no histórico do envio passado como parâmetro
	 * @param idEnvio
	 * @return
	 */
	public boolean existeSituacaoHomologada(long idEnvio){
		if (idEnvio > 0)
			return mapaHistoricos.get(new AddPrograma(idEnvio)).containsKey(ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR);
		
		return false;
	}
	
	public Date getDataSituacaoHomologada(long idEnvio){
		
		if (existeSituacaoHomologada(idEnvio)) {
			Map<ETipoSituacaoAddPrograma,AddProgramaSituacao> situacoes = mapaHistoricos.get(new AddPrograma(idEnvio));
			AddProgramaSituacao situacao = situacoes.get(ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR);
			return situacao.getDataSituacao();
		}
		
		return null;
	}
	
	public boolean isMostrarDataHomologacao() {
		return isAcessoCoordenador() || isAcessoDav() || isAcessoProReitor();
	}
	
	public long getIdCalendario() {
		return idCalendario;
	}

	public void setIdCalendario(long idCalendario) {
		this.idCalendario = idCalendario;
	}

	public long getIdPrograma() {
		return idPrograma;
	}

	public void setIdPrograma(long idPrograma) {
		this.idPrograma = idPrograma;
	}

	public long getIdIes() {
		return idIes;
	}

	public void setIdIes(long idIes) {
		this.idIes = idIes;
	}

	public List<PainelAcompanhamentoDto> getEntidades() {
		return entidades;
	}

	public void setEntidades(List<PainelAcompanhamentoDto> entidades) {
		this.entidades = entidades;
	}
	
}
