package br.gov.capes.sucupira.ppgcoleta.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddProgramaDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaIes;
import br.gov.capes.sucupira.ppgcoleta.dominio.ETipoSituacaoAddPrograma;

/**
 * Responsável por realizar as validaçães dos dados informados no coleta.
 * 
 * @author Jusabe Samuel
 *
 */
@Named
@SessionScoped
public class AcompanhamentoEnvioColetaMBean extends ProgramaIesMBean<AddProgramaIes>{
	
	public final static String TRANSACAO_HOMOLOGAR = "gestaoppg.homologacoes.homologarDadosColeta";
	
	public final static String TRANSACAO_LISTAR_VISUALIZAR = "gestaoppg_homologacoes_listarVisualizarDadosColeta";
	
	public final static String LISTA_ENVIO_COLETA = "/coleta_online/envioColeta/listaEnvioColeta";
	
	public final static String HOMOLOGACAO_ENVIO_COLETA = "/coleta_online/envioColeta/homologacaoEnvioColeta";
	
	public final static String LISTAGEM = "/coleta_online/envioColeta/acompanhamentoEnvioColeta";
	
	public final static String DADOS_FOTO_ENVIO_COLETA = "/coleta_online/envioColeta/dadosFotoEnvioColeta";
	
	@Inject
	private AddProgramaDao addProgramaDao;
	
	/** Indica se a consulta é pelo calendário */
	private boolean checkCalendario;
	
	/** ID do calendário para consulta */
	private long idCalendarioEvento, idCalendarioEventoConsulta;
	
	/** Lista de envios do coleta */
	private Collection<AddPrograma> listaAddPrograma;
	
	/** Lista de envios pendentes de homologação na aba do coleta */
	private List<AddPrograma> dadosPendentesHomologacaoAbaColeta;
	
	/**
	 * Limpa os dados para o reset da listagem de acompanhamento
	 */
	private void reset(){
		checkCalendario = false;
		idCalendarioEvento = 0;
		
		listaAddPrograma = new ArrayList<>();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
	}
	
	/**
	 * Redireciona para a página de acompanhamento do envio do coleta pelo coordenador
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String entrarAcompanhamentoEnvioColeta() throws DAOException{
		checkTransacao(TRANSACAO_LISTAR_VISUALIZAR);
		
		reset();
		
		return redirect(consultar());
	}
	
	/**
	 * Valida os filtros da consulta de acompanhamento de envio coleta
	 * @return
	 */
	private boolean validateConsultar(){
		ListaMensagens lista = new ListaMensagens();
		
		if(checkCalendario){
			ValidatorUtil.validateRequiredFiltroBusca(idCalendarioEvento, "Calendário", lista);
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por realizar a consulta de acompanhamento do envio pelo coordenador.
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String consultar() throws DAOException{
		checkTransacao(TRANSACAO_LISTAR_VISUALIZAR);
		
		if(!validateConsultar()){
			return null;
		}
		
		setVariaveisConsultar();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
		
		carregarDadosListagem();
		
		if(listaAddPrograma.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		}
		
		return redirect(LISTAGEM);
	}

	/**
	 * Preenche as variáveis usadas na consulta
	 */
	private void setVariaveisConsultar() {
		idCalendarioEventoConsulta = 0;
		if(checkCalendario){
			idCalendarioEventoConsulta = idCalendarioEvento;
		}
	}
	
	@Override
	public void carregarDadosListagem() {
		listaAddPrograma = addProgramaDao.findUltimoEnvio(false, 0, getProgramaAtual().getId(), idCalendarioEventoConsulta, 0, null, null, getPaginacao());
	}
	
	/**
	 * Preenche os a listagem dos dados pendentes de homologação na aba do coleta
	 */
	public void preencherDadosPendentesHomologacaoAbaColeta() {

		dadosPendentesHomologacaoAbaColeta = addProgramaDao.findUltimoEnvio(true, 
																			getIesAtual().getId(), 
																			0, 
																			0, 
																			ETipoSituacaoAddPrograma.ENVIADA.getId(), 
																			null, 
																			null,
																			null);
		
	}
	
	public boolean isCheckCalendario() {
		return checkCalendario;
	}

	public void setCheckCalendario(boolean checkCalendario) {
		this.checkCalendario = checkCalendario;
	}

	public long getIdCalendarioEvento() {
		return idCalendarioEvento;
	}

	public void setIdCalendarioEvento(long idCalendarioEvento) {
		this.idCalendarioEvento = idCalendarioEvento;
	}

	public List<AddPrograma> getDadosPendentesHomologacaoAbaColeta() {
		return dadosPendentesHomologacaoAbaColeta;
	}

	public void setDadosPendentesHomologacaoAbaColeta(
			List<AddPrograma> dadosPendentesHomologacaoAbaColeta) {
		this.dadosPendentesHomologacaoAbaColeta = dadosPendentesHomologacaoAbaColeta;
	}

	public Collection<AddPrograma> getListaAddPrograma() {
		return listaAddPrograma;
	}

	public void setListaAddPrograma(Collection<AddPrograma> listaAddPrograma) {
		this.listaAddPrograma = listaAddPrograma;
	}

}
