package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;
import javax.servlet.ServletContext;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.comum.ppg_online.adapter.mbean.IEnquenteColetaMBean;
import br.gov.capes.sucupira.coletaonline.dao.EnqueteColetaDao;
import br.gov.capes.sucupira.coletaonline.dominio.EnqueteCalendarioPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.EnqueteColeta;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorEnqueteColeta;
import br.gov.capes.sucupira.gestaoppg.dominio.ClientelaDetalhePeriodo;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.seguranca.jsf.PortaisMBean;

/**
 * Bean responsável por controlar as ações sobre a enquete da coleta online.
 * 
 * @author taeko
 *
 */

@Named
@SessionScoped
public class EnqueteColetaMBean extends SucupiraMBean<EnqueteColeta> implements IEnquenteColetaMBean{
	
	public static final String FORM_ENQUETE = "/portais/coord_programa/enquete/formEnquete";
	
	public static final String FORM_AGRADECIMENTO = "/portais/coord_programa/enquete/formAgradecimento";
	
	public static final String CONTATOS = "/public/lancamento/contato.jsf";
	
	private ClientelaDetalhePeriodo clientelaAtual;
	
	private List<EnqueteCalendarioPrograma> enquentesPendentes;
	
	private EnqueteCalendarioPrograma enquete;
	
	private boolean exibirAgradecimento;
	
	private long[] idsClientelasDetalhePeriodo;
	
	private String textoCalendario;
	
	/** Dao contendo as consulta da enquete do coleta online */
	@Inject
	private EnqueteColetaDao dao;
	
	/** Processador que contem as regras de négocio e realiza as operações sobre a enquete */
	@EJB
	private ProcessadorEnqueteColeta processador;
	
	public EnqueteColetaMBean() {
		clientelaAtual = new ClientelaDetalhePeriodo();
		enquentesPendentes = new ArrayList<EnqueteCalendarioPrograma>();
		enquete = new EnqueteCalendarioPrograma();
		exibirAgradecimento = false;
		idsClientelasDetalhePeriodo = new long[]{};
		textoCalendario = "";
	}
	
	/**
	 * Verifica se a enquete deve ser exibida para o coordenador de programa, 
	 * levando em conta o parametro de sistema e se já foi respondido anteriormente
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public boolean exibirEnqueteCoordenador() throws DAOException{
		
		if (isUsuarioLogadoComo())
			return false;
		
		boolean isEnqueteHabilitada = ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.HABILITADA_ENQUETE_COLETA);
		if (!isEnqueteHabilitada)
			return false;
		
		idsClientelasDetalhePeriodo = ParametroHelper.getInstance().getParametroLongArray(ParametrosGerais.CLIENTELA_ENQUETE_COLETA);
		if (idsClientelasDetalhePeriodo.length == 0)
			return false;

		//verificação de parametro de sistema que informa se a enquete esta ativa
		return dao.existeEnqueteNaoPreenchidaByClientelaDetalhePeriodoCoordenador(idsClientelasDetalhePeriodo, getUsuarioLogado().getId());
	}
	
	/**
	 * Responsável por exibir o tela de agradecimento em caso do coordenador já ter enviado a coleta online
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException
	 */
	private String iniciarAgradecimentoCoordenador() throws DAOException, NegocioException{
		
		List<EnqueteCalendarioPrograma> pendentes = montarListaEnquetes(true);
		
		List<EnqueteColeta> enquetesEnvio = new ArrayList<EnqueteColeta>();
		textoCalendario = "";
		for (EnqueteCalendarioPrograma ecp : pendentes){
			enquetesEnvio.addAll(ecp.getEnquetes());

			if(!textoCalendario.equals(""))
				textoCalendario += ", "+ecp.getClientela().getCalendario().getDenominacao();
			else
				textoCalendario = ecp.getClientela().getCalendario().getDenominacao();

		}
		
		processador.cadastrar(enquetesEnvio);
		
		return FORM_AGRADECIMENTO;
	}
	
	public String iniciarEnquete() throws ConfiguracaoAmbienteException, DAOException, NegocioException{
		
		Long qntProgramas = dao.qntClientelaProgramaByClientelaDetalhePeriodoCoordenador(idsClientelasDetalhePeriodo, getUsuarioLogado().getId());
		Long qntColetados = dao.qntEnvioColetaByClientelaDetalhePeriodoCoordenador(idsClientelasDetalhePeriodo, getUsuarioLogado().getId());
		
		if (qntProgramas > qntColetados)
			enquentesPendentes = montarListaEnquetes(false);
		
		if(qntProgramas == qntColetados || qntColetados > 1) 
			exibirAgradecimento = true;
		
		return continuarEnquete();
	}

	private String continuarEnquete() throws ConfiguracaoAmbienteException, DAOException, NegocioException{
		
		if (enquentesPendentes.size() > 0) {
			enquete = enquentesPendentes.remove(0);
			clientelaAtual = enquete.getClientela();
			return FORM_ENQUETE;
		}
		
		if (exibirAgradecimento)
			return iniciarAgradecimentoCoordenador();
		
		return getMBean(PortaisMBean.class).entrarPortalCoordenador();
	}
	
	public List<EnqueteCalendarioPrograma> montarListaEnquetes(boolean enviados) {
		Map<ClientelaDetalhePeriodo, List<Programa>> dadosEnquete = dao.findProgramasByClientelaDetalhePeriodoCoordenador(idsClientelasDetalhePeriodo, getUsuarioLogado().getId(),enviados);
		
		List<EnqueteCalendarioPrograma> pendentes = new ArrayList<EnqueteCalendarioPrograma>();
		
		for(Entry<ClientelaDetalhePeriodo, List<Programa>> entry : dadosEnquete.entrySet()){

			EnqueteCalendarioPrograma ecp = new EnqueteCalendarioPrograma();
			ecp.setClientela(entry.getKey());
			ecp.setEnviouColeta(enviados);
			for (Programa p : entry.getValue()){
				EnqueteColeta enquete = new EnqueteColeta();
				enquete.setClientelaDetalhe(entry.getKey());
				enquete.setPrograma(p);
				if (enviados)
					enquete.setResposta(EnqueteColeta.RESPOSTA_OK);
				ecp.getEnquetes().add(enquete);
			}
			
			pendentes.add(ecp);
		}
		return pendentes;
	}

	public String cadastrar() throws ConfiguracaoAmbienteException, Exception{
		
		iniciarOperacao();
		
		processador.cadastrar(enquete.getEnquetes());
		addMensagemInformacao("Enquete respondida com sucesso. Obrigado pela colaboração.");
		
		finalizarOperacao();
		
		return continuarEnquete();
	}

	public String continuar() throws ConfiguracaoAmbienteException, DAOException, NegocioException{
		exibirAgradecimento = false;
		return continuarEnquete();
	}
	
	public String getTextoEnquete() {
		return String.format(EnqueteColeta.PERGUNTA_ENQUETE, clientelaAtual.getCalendario().getDenominacao().toUpperCase());
	}

	public String getTextoAgradecimento(){
		ServletContext ctx = (ServletContext) getFacesContext().getCurrentInstance().getExternalContext().getContext();
		
		return String.format(EnqueteColeta.TEXTO_AGRADECIMENTO, textoCalendario, ctx.getContextPath()+CONTATOS);
	}
	
	public List<SelectItem> getAlternativas() {
		List<SelectItem> itens = new ArrayList<SelectItem>();
		
		for (String item : EnqueteColeta.ALTERNATIVAS)
			itens.add(new SelectItem(item,item));
		
		return itens;
	}

	public ClientelaDetalhePeriodo getClientelaAtual() {
		return clientelaAtual;
	}

	public void setClientelaAtual(ClientelaDetalhePeriodo clientelaAtual) {
		this.clientelaAtual = clientelaAtual;
	}

	public List<EnqueteCalendarioPrograma> getEnquentesPendentes() {
		return enquentesPendentes;
	}

	public void setEnquentesPendentes(
			List<EnqueteCalendarioPrograma> enquentesPendentes) {
		this.enquentesPendentes = enquentesPendentes;
	}

	public EnqueteCalendarioPrograma getEnquete() {
		return enquete;
	}

	public void setEnquete(EnqueteCalendarioPrograma enquete) {
		this.enquete = enquete;
	}

	public boolean isExibirAgradecimento() {
		return exibirAgradecimento;
	}

	public void setExibirAgradecimento(boolean exibirAgradecimento) {
		this.exibirAgradecimento = exibirAgradecimento;
	}

}
