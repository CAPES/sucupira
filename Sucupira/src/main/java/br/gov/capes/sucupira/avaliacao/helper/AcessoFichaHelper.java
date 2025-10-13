package br.gov.capes.sucupira.avaliacao.helper;

import javax.faces.context.FacesContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.joda.time.Interval;
import org.slf4j.Logger;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorTokenAcessoFicha;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametroAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametrosGeraisAvaliacao;

public class AcessoFichaHelper {

	public static final String ACESSO_FICHA_KEY = "acessoFicha";
	
	public static final String ACESSO_FICHA_URL = "/avaliacao/acessoFicha/verificacao.jsf";
	
	private Logger log;
	
	private HttpServletRequest request;
	
	private HttpSession session;
	
	public AcessoFichaHelper(HttpServletRequest request, Logger log) throws NegocioException {
		if (request == null)
			throw new NegocioException("Ocorreu um erro ao recuperar informações do pedido.");
		
		HttpSession session = request.getSession();
		if (session == null)
			throw new NegocioException("Ocorreu um erro ao recuperar informações do pedido.");
		
		this.request = request;
		this.session = session;
		this.log = log;
	}
	
	public void validaTokenERedireciona(boolean isReconsideracao) throws NegocioException {
		
		if (!isDuploFatorAcessoFichaHabilitada())
			return;
		
		String sessionId = session.getId();
		Object codigo = session.getAttribute(ACESSO_FICHA_KEY);
		
		if (ValidatorUtil.isEmpty(codigo)) {
			log.debug("SessionID: "+sessionId+" - Não possui codigo de acesso na sessão.");
//			redirectFormularioControleAcesso(request,isReconsideracao);
			return;
		}
		
		log.debug("SessionID: "+sessionId+" - Possui timestamp de acesso na sessão: "+codigo);
		
		int ttl = getParametroTempoMaximoDeSessao();
		
		log.debug("SessionID: "+sessionId+" - TTL do codigo de acesso: "+ttl);
		
		Long longAcesso = (Long) codigo;
		long duracaoSegundos = calculaTempoDeSessaoDecorridoEmSegundos(longAcesso);
		log.debug("SessionID: "+sessionId+" - Tempo decorrido em segundos: "+duracaoSegundos);
		
		if (duracaoSegundos >= ttl) {
			log.debug("SessionID: "+sessionId+" - Removendo codigo da sessão");
			session.removeAttribute(ACESSO_FICHA_KEY);
//			redirectFormularioControleAcesso(request,isReconsideracao);
		}
		
	}

	public long calculaTempoDeSessaoDecorridoEmSegundos(Long longAcesso) {
		Interval interval = new Interval(longAcesso, System.currentTimeMillis());
		long duracaoSegundos = interval.toDuration().getStandardSeconds();
		return duracaoSegundos;
	}

	public int getParametroTempoMaximoDeSessao() {
		int ttl = 0;
		try {
			ttl = ParametroAvaliacaoHelper.getInstance().getParametroInt(ParametrosGeraisAvaliacao.TTL_TOKEN_ACESSO_FICHA);
		} catch (DAOException e) {
			log.error("Erro ao recuperar parametro: "+ParametrosGeraisAvaliacao.TTL_TOKEN_ACESSO_FICHA, e);
			ttl = ProcessadorTokenAcessoFicha.VALIDADE_TOKEN_SEGUNDOS;
		}
		return ttl;
	}

	private void redirectFormularioControleAcesso(HttpServletRequest request, boolean isReconsideracao) throws NegocioException {
//		try {
//			getFacesContext().getExternalContext().redirect(request.getContextPath()+ACESSO_FICHA_URL+"?reconsideracao="+isReconsideracao);
//		} catch (IOException e) {
//			log.error("Erro ao redirecionar usuário para preenchimento de codigo de acesso.", e);
//			throw new NegocioException("Não foi possível redirecionar para o formulário de controle de acesso a ficha.");
//		}
	}

	public boolean isDuploFatorAcessoFichaHabilitada() {
		boolean verificacaoHabilitada = false;
		try {
			verificacaoHabilitada = ParametroAvaliacaoHelper.getInstance().getParametroBoolean(ParametrosGeraisAvaliacao.HABILITA_TOKEN_ACESSO_FICHA);
		} catch (DAOException e1) {
			log.error("Erro ao recuperar parametro: "+ParametrosGeraisAvaliacao.HABILITA_TOKEN_ACESSO_FICHA, e1);
		}
		return verificacaoHabilitada;
	}
	
	/**
	 * Get FacesContext
	 * 
	 * @return FacesContext
	 */
	private FacesContext getFacesContext() {
		return FacesContext.getCurrentInstance();
	}
}
