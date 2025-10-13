package br.gov.capes.sucupira.avaliacao.jsf;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import br.gov.capes.arq.exceptions.ContentNotFoundException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.mensagem.ListaMensagemUtil;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dao.TokenAcessoFichaDao;
import br.gov.capes.sucupira.avaliacao.dominio.TokenAcessoFicha;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorTokenAcessoFicha;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaUtil;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;

@SucupiraScoped
public class TokenAcessoFichaMBean implements Serializable {

	private static final String LISTAGEM = "/avaliacao/acessoFicha/listagem";
	
	private static final String TRANSACAO = "avaliacaoProgramas_fichaAvaliacao_desbloquear";
	
	private List<TokenAcessoFicha> tokens;
	
	private String nomeOrCpf;
	
	private Boolean ativos;
	
	private Boolean utilizados;
	
	private boolean checkNome;
	
	private boolean checkAtivo;
	
	private boolean checkUtilizado;
	
	private String nomeConsulta;
	private Boolean ativoConsulta;
	private Boolean utilizadoConsulta;
	
	@Inject
	private InfoUsuarioBean infoUsuario;
	
	@Inject
	private ControladorPaginacaoListagem controladorPaginacaoListagem;
	
	@Inject
	private TokenAcessoFichaDao dao;
	
	@EJB
	private ProcessadorTokenAcessoFicha processador;
	
	@PostConstruct
	private void init() {
		SegurancaUtil.checkTransaction(TRANSACAO, infoUsuario.getUsuario());
		
		controladorPaginacaoListagem.setPaginacao(new PaginacaoListagem(1));
		tokens = dao.findGeral(null, null, null, controladorPaginacaoListagem.getPaginacao());
	}

	public String consulta() {
		controladorPaginacaoListagem.setPaginacao(new PaginacaoListagem(1));
		tokens = new ArrayList<TokenAcessoFicha>();
		ListaMensagens erros = new ListaMensagens();
		nomeConsulta = null;
		ativoConsulta = null;
		utilizadoConsulta = null;
		
		if (checkNome && ValidatorUtil.validateRequiredFiltroBusca(nomeOrCpf, "Nome de Usuário ou CPF", erros))
			nomeConsulta = nomeOrCpf;
		
		if (checkAtivo)
			ativoConsulta = ativos.booleanValue();
		
		if (checkUtilizado)
			utilizadoConsulta = utilizados.booleanValue();
		
		if (!erros.isEmpty()) {
			ListaMensagemUtil.addMensagens(erros);
			return null;
		}
		
		carregaDados();
		
		if (tokens.isEmpty())
			ListaMensagemUtil.addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			
		return null;
	}
	
	public String cancela() {
		ExternalContext ec = FacesContext.getCurrentInstance().getExternalContext();
		HttpSession session = ((HttpServletRequest) ec.getRequest()).getSession();
		Modulo moduloAtual = (Modulo) session.getAttribute("moduloAtual");

		if(moduloAtual != null){
			return moduloAtual.getPagina();
		}
		return null;
	}
	
	public void carregaDados() {
		tokens = dao.findGeral(nomeConsulta, ativoConsulta, utilizadoConsulta, controladorPaginacaoListagem.getPaginacao());
	}
	
	public String desativa(TokenAcessoFicha token) throws NegocioException {
		
		try {
			dao.checkExitencia(TokenAcessoFicha.class, token.getId());
		} catch (ContentNotFoundException e) {
			throw new NegocioException("Não foi possível identificar o token selecionado.");
		}
		
		TokenAcessoFicha tokenBase = dao.findByPrimaryKey(token);
		processador.inativarTokenAcesso(tokenBase.getPessoa());
		
		carregaDados();
		
		return null;
	}
	
	public List<TokenAcessoFicha> getTokens() {
		return tokens;
	}

	public void setTokens(List<TokenAcessoFicha> tokens) {
		this.tokens = tokens;
	}

	public String getNomeOrCpf() {
		return nomeOrCpf;
	}

	public void setNomeOrCpf(String nomeOrCpf) {
		this.nomeOrCpf = nomeOrCpf;
	}

	public Boolean getAtivos() {
		return ativos;
	}

	public void setAtivos(Boolean ativos) {
		this.ativos = ativos;
	}

	public Boolean getUtilizados() {
		return utilizados;
	}

	public void setUtilizados(Boolean utilizados) {
		this.utilizados = utilizados;
	}

	public boolean isCheckNome() {
		return checkNome;
	}

	public void setCheckNome(boolean checkNome) {
		this.checkNome = checkNome;
	}

	public boolean isCheckAtivo() {
		return checkAtivo;
	}

	public void setCheckAtivo(boolean checkAtivo) {
		this.checkAtivo = checkAtivo;
	}

	public boolean isCheckUtilizado() {
		return checkUtilizado;
	}

	public void setCheckUtilizado(boolean checkUtilizado) {
		this.checkUtilizado = checkUtilizado;
	}

	public ControladorPaginacaoListagem getListagem() {
		return controladorPaginacaoListagem;
	}

	public void setListagem(ControladorPaginacaoListagem listagem) {
		this.controladorPaginacaoListagem = listagem;
	}
	
}
