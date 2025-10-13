package br.gov.capes.sucupira.avaliacao_producao;

import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.seguranca.helper.AutorizacaoHelper;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.avaliacao_producao.dao.AvaliacaoProducaoIntelectualDao;
import br.gov.capes.sucupira.avaliacao_producao.dto.AvaliacaoProducaoIntelectualDto;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@SessionScoped
public class VisualizacaoAvaliacaoProducaoIntelectualMBean extends SucupiraMBean<AvaliacaoProducaoIntelectualDto> {

	private static final long serialVersionUID = 8450694653477416134L;
	
	private static final String LISTAGEM = "/visualizacaoAvaliacaoProducao/visualizacaoAvaliacaoProducao";
	private static final String COMPLEMENTO_URL = "/auth#access_token=%s&state=%s";
		
	private boolean checkPrograma;
	private Programa programa;
	
	private boolean existeClientelaParaUsuario;
	
	private List<AvaliacaoProducaoIntelectualDto> producoes;
	private List<AreaAvaliacao> areas;
	
	@Inject
	private AvaliacaoProducaoIntelectualDao dao; 
	
	@Inject
	private AutorizacaoHelper authHelper;
	
	private void reset() {
		checkPrograma = false;
		programa = new Programa();
		existeClientelaParaUsuario = false;
		producoes = new ArrayList<>();
		areas = new ArrayList<>();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
		getPaginacao().setQuantidadeRegistrosPagina(100);
	}
	
	public void init() {
		reset();
		
		Long idPessoa = getUsuarioLogado().getPessoaFisica().getId();
		
		areas = dao.getAreasUsuarioLogado(idPessoa);
		existeClientelaParaUsuario = !areas.isEmpty();
	}
	
	public String entrarListagem() throws Exception {
		init();
		
		if(!existeClientelaParaUsuario) {
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return "";
		}
		carregarDadosListagem();
		
		return redirect(LISTAGEM);
	}
	
	public String consultar() throws Exception { 
		getPaginacao().setPaginaAtual(1);
		
		if(checkPrograma && programa.getId() == 0) {
			addMensagemErro(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, "Programa"));
			return "";
		}
		
		carregarDadosListagem();
		
		if(producoes.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(LISTAGEM);
	}
	
	@Override
	public void carregarDadosListagem() throws Exception {
		producoes = dao.consultarProducoes(SucupiraUtil.getIdsObjetos(areas), checkPrograma ? programa.getId() : 0l, getPaginacao());
	}
	
	public String getLinkVisualizacaoFicha(long idDist) throws NegocioException {
		return getUrlRedirecionamento("classificacao-producao/acompanhar-preenchimento-ficha/ficha/"+ idDist + "?popup=true");
	}
	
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
	
	public boolean habiliarLinkAcesso() {
		return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.HABILITAR_LINK_VISUALIZACAO_AVAL_PRODUCAO);
	}


	public Programa getPrograma() {
		return programa;
	}


	public void setPrograma(Programa programa) {
		this.programa = programa;
	}


	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}


	public boolean isExisteClientelaParaUsuario() {
		return existeClientelaParaUsuario;
	}

	public void setExisteClientelaParaUsuario(boolean existeClientelaParaUsuario) {
		this.existeClientelaParaUsuario = existeClientelaParaUsuario;
	}

	public List<AvaliacaoProducaoIntelectualDto> getProducoes() {
		return producoes;
	}

	public void setProducoes(List<AvaliacaoProducaoIntelectualDto> producoes) {
		this.producoes = producoes;
	}

}
