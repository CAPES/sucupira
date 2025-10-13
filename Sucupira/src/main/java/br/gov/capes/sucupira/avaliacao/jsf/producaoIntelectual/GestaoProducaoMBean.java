package br.gov.capes.sucupira.avaliacao.jsf.producaoIntelectual;

import javax.inject.Inject;
import javax.inject.Named;

import org.omnifaces.cdi.ViewScoped;

import com.itextpdf.text.pdf.PdfStructTreeController.returnType;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.seguranca.helper.AutorizacaoHelper;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupirabase.jsf.PortalColetaOnlineMBean;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@ViewScoped
public class GestaoProducaoMBean extends SucupiraMBean {
	
	private static final long serialVersionUID = -1484226967794641838L;

	private static final String COMPLEMENTO_URL = "/auth#access_token=%s&state=%s";
	
	@Inject
	private PortalColetaOnlineMBean portalColeta;
	
	@Inject
	private AutorizacaoHelper authHelper;
	
	public final static String GESTAO_PRODUCAO = "/classificacao-producao";
	public final static String COLETA_PRODUCAO = GESTAO_PRODUCAO+"/coleta-evento-classificacao";
	public final static String PRODUCOES_PARA_CLASSIFICACAO = "/portal-coordenador/programa/:id/producoes-relevantes";	
	public final static String PORTAL_COORDENADOR_AREA = "/portal-coordenador-area";
	public final static String PORTAL_CONSULTOR = "/portal-consultor";
	
	public final static String LISTAGEM_CLIENTELAS = PORTAL_COORDENADOR_AREA + "/clientela-avaliacao";
	public final static String DISTRIBUIR_PRODUCAO = PORTAL_COORDENADOR_AREA + "/distribuir-producao";
	public final static String REDISTRIBUIR_PRODUCAO_RECUSADA = PORTAL_COORDENADOR_AREA + "/distribuir-producao/redistribuir";
	public final static String REDISTRIBUIR_PRODUCAO = PORTAL_COORDENADOR_AREA + "/distribuir-producao/redistribuir-producao";
	public final static String CADASTRO_CLIENTELA = LISTAGEM_CLIENTELAS + "/cadastro";
	public final static String VALIDAR_FICHA_AVALIACAO = PORTAL_COORDENADOR_AREA + "/validar-ficha-avaliacao";
	public final static String LISTAGEM_UNIFICAR = PORTAL_COORDENADOR_AREA + "/unificar-producao";
	public final static String LISTAGEM_UNIFICAR_DISTRIBUIDA = PORTAL_COORDENADOR_AREA + "/unificar-producao-distribuida/unificar";
	public final static String LISTAGEM_DESUNIFICAR_DISTRIBUIDA = PORTAL_COORDENADOR_AREA + "/unificar-producao-distribuida/desunificar";
	public final static String PREENCHER_FICHA_AVALIACAO = PORTAL_COORDENADOR_AREA + "/preencher-ficha-avaliacao";
	public final static String HOMOLOGAR_FICHA_AVALIACAO = PORTAL_COORDENADOR_AREA + "/homologar-ficha-avaliacao";
	public final static String PREENCHER_FICHA_AVALIACAO_CONSULTOR = PORTAL_CONSULTOR + "/preencher-ficha-avaliacao";
	public final static String SOLICITAR_ESTORNO_FICHA = PORTAL_COORDENADOR_AREA + "/solicitar-estorno-ficha";
	public final static String ACOMPANHAR_FICHA_COORDENADOR_AREA = PORTAL_COORDENADOR_AREA + "/acompanhar-preenchimento-ficha";
	public final static String ACOMPANHAR_FICHA_CONSULTOR = PORTAL_CONSULTOR + "/acompanhar-preenchimento-ficha";
	
	public final static String RELATORIO_GERAL_CLASSIFICACAO_CONSULTOR = "portal-consultor/classificacao-producao/relatorio-geral-classificacao";
	public final static String RELATORIO_GERAL_CLASSIFICACAO_COORDENADOR_AREA = "portal-coordenador-area/classificacao-producao/relatorio-geral-classificacao";
	
	public final static String RELATORIO_FICHAS_AVALIACAO_CONSULTOR = "portal-consultor/classificacao-producao/relatorio-fichas-avaliacao";
	public final static String RELATORIO_FICHAS_AVALIACAO_COORDENADOR_AREA = "portal-coordenador-area/classificacao-producao/relatorio-fichas-avaliacao";
	
	private String getUrlRedirecionamento(String redirecionamento) throws NegocioException {
		String url = ParametroHelper.getInstance().getParametro(ParametrosGerais.URL_NOVO_PORTAL_SUCUPIRA);
		String token = authHelper.getAccessToken(getCurrentSession(false));
		url += COMPLEMENTO_URL;
		
		if (ValidatorUtil.isNotEmpty(getUsuarioLogado().getUsuarioLogado())) {
			url += "&logado_como=%s";
			return String.format(url,token,redirecionamento,getUsuarioLogado().getLogin());
		}
		return String.format(url,token,redirecionamento);
	}
	 
	public String getLinkGestaoProducao () throws NegocioException {
		return getUrlRedirecionamento(GESTAO_PRODUCAO);
	}
	
	public String getLinkColetaProducao () throws NegocioException {
		return getUrlRedirecionamento(COLETA_PRODUCAO);
	}
	
	public String getLinkProducoesParaClassificacao () throws NegocioException {
		long idPrograma = portalColeta.getProgramaIes().getPrograma().getId();

		return getUrlRedirecionamento(PRODUCOES_PARA_CLASSIFICACAO.replace(":id", Long.toString(idPrograma)));
	}
	
	public String getLinkListagemClientelas() throws NegocioException {
		return getUrlRedirecionamento(LISTAGEM_CLIENTELAS);
	}
	
	public String getLinkAcompanharFichasCoordenadorArea() throws NegocioException { 
		return getUrlRedirecionamento(ACOMPANHAR_FICHA_COORDENADOR_AREA);
	}
	
	public String getLinkAcompanharFichasConsultor() throws NegocioException {
		return getUrlRedirecionamento(ACOMPANHAR_FICHA_CONSULTOR);
	}
	
	public String getLinkRelatorioGeralClassificacaoConsultor() throws NegocioException {
		return getUrlRedirecionamento(RELATORIO_GERAL_CLASSIFICACAO_CONSULTOR);
	}
	
	public String getLinkRelatorioGeralClassificacaoCoordenadorArea() throws NegocioException {
		return getUrlRedirecionamento(RELATORIO_GERAL_CLASSIFICACAO_COORDENADOR_AREA);
	}
	
	public String getLinkCadastroClientela() throws NegocioException {
		return getUrlRedirecionamento(CADASTRO_CLIENTELA);
	}
	
	public String getLinkValidarFichasAvaliacao() throws NegocioException {
		return getUrlRedirecionamento(VALIDAR_FICHA_AVALIACAO);
	}
	
	public String getLinkPreencherFichaAvaliacao() throws NegocioException {
		return getUrlRedirecionamento(PREENCHER_FICHA_AVALIACAO);
	}
	
	public String getLinkHomologarFichaAvaliacao() throws NegocioException {
		return getUrlRedirecionamento(HOMOLOGAR_FICHA_AVALIACAO);
	}
	
	public String getLinkPreencherFichaAvaliacaoConsultor() throws NegocioException {
		return getUrlRedirecionamento(PREENCHER_FICHA_AVALIACAO_CONSULTOR);
	}
	
	public String getLinkDistribuirProducaoIntelectual() throws NegocioException {
		return getUrlRedirecionamento(DISTRIBUIR_PRODUCAO);
	}
	
	public String getLinkRedistribuirProducaoIntelectualRecusada() throws NegocioException {
		return getUrlRedirecionamento(REDISTRIBUIR_PRODUCAO_RECUSADA);
	}
	
	public String getLinkRedistribuirProducaoIntelectual() throws NegocioException {
		return getUrlRedirecionamento(REDISTRIBUIR_PRODUCAO);
	}
	
	public String getLinkListagemUnificarProducao() throws NegocioException {
		return getUrlRedirecionamento(LISTAGEM_UNIFICAR);
	}
	
	public String getLinkListagemUnificarProducaoDistribuida() throws NegocioException {
		return getUrlRedirecionamento(LISTAGEM_UNIFICAR_DISTRIBUIDA);
	}
	
	public String getLinkListagemDesunificarProducaoDistribuida() throws NegocioException {
		return getUrlRedirecionamento(LISTAGEM_DESUNIFICAR_DISTRIBUIDA);
	}
	
	public String getLinkSolicitarEstornoFicha() throws NegocioException {
		return getUrlRedirecionamento(SOLICITAR_ESTORNO_FICHA);
	}
	
	public String getLinkRelatorioFichasAvaliacaoConsultor() throws NegocioException {
		return getUrlRedirecionamento(RELATORIO_FICHAS_AVALIACAO_CONSULTOR);
	}
	
	public String getLinkRelatorioFichasAvaliacaoCoordenador() throws NegocioException {
		return getUrlRedirecionamento(RELATORIO_FICHAS_AVALIACAO_COORDENADOR_AREA);
	}
	
	public boolean isHabilitarLinkDistribuicaoProducao() {
		return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.HABILITAR_LINK_DISTRIBUICAO_PRODUCAO);
	}
	
	public boolean isClassificacaoProducaoIntelectualHabilitado() {
		return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.HABILITAR_RELATORIO_CLASSIFICACAO_PRODUCAO_INTELECTUAL);
	}

}
