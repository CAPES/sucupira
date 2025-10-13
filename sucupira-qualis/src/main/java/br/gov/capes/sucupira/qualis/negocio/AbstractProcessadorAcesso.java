package br.gov.capes.sucupira.qualis.negocio;

import java.util.Calendar;

import javax.annotation.Resource;
import javax.ejb.SessionContext;
import javax.inject.Inject;
import javax.transaction.HeuristicMixedException;
import javax.transaction.HeuristicRollbackException;
import javax.transaction.NotSupportedException;
import javax.transaction.RollbackException;
import javax.transaction.SystemException;
import javax.transaction.UserTransaction;

import org.jboss.weld.context.bound.BoundSessionContext;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.qualis.dao.FaseEventoAreaDao;
import br.gov.capes.sucupira.qualis.dao.SituacaoFaseEventoAreaDao;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.FaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.MovimentoAcesso;
import br.gov.capes.sucupira.qualis.dominio.TipoSituacaoFaseEventoArea;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * 
 * @author Thalisson Muriel
 *
 */
public abstract class AbstractProcessadorAcesso extends ProcessadorSucupira{
	
	@Resource
	private UserTransaction userTransaction;
	
	@Resource
    private SessionContext sessionContext;
	
	@Inject
    private BoundSessionContext boundSessionContext;
	
	@Inject
	private ProcessadorFaseEventoArea processadorFaseEventoArea;
	
	/**
	 * Responsável por realizar a validação de dados obrigatórios e regras de negócio.
	 * 
	 * @param evento
	 * @return
	 * @throws NegocioException 
	 */
	public void validate(MovimentoAcesso movimento) throws NegocioException{
		if(getDao(FaseEventoAreaDao.class).isLiberandoAcesso(movimento.getArea().getId(), movimento.getEvento().getId()))
			throw new NegocioException("Não é possível liberar o acesso ao coordenador devido existir uma liberação em andamento para este evento e área de avaliação.");
		
		if(!getDao(FaseEventoAreaDao.class).isPermiteAlterarFaseEventoArea(movimento.getArea().getId(), movimento.getEvento().getId()))
			throw new NegocioException("Não é possível liberar o acesso ao coordenador em razão de alguns veículos deste evento e área de avaliação já terem sido homologados.");
	}
	
	protected void atualizaSituacaoAguardandoLiberacaoCoordenador(FaseEventoArea faseEventoArea) throws SystemException, NotSupportedException, DAOException, SecurityException, IllegalStateException, RollbackException, HeuristicMixedException, HeuristicRollbackException{
		processadorFaseEventoArea.atualizaSituacaoAguardandoLiberacaoCoordenador(faseEventoArea);
	}
	
	protected void atualizaSituacaoLiberandoAcesso(AreaAvaliacao area, EventoClassificacao evento, UsuarioSucupira usuario) throws SystemException, NotSupportedException, DAOException, SecurityException, IllegalStateException, RollbackException, HeuristicMixedException, HeuristicRollbackException{
		activateSessionContext(usuario);
		
		beginTransaction();
		
		processadorFaseEventoArea.atualizaSituacaoLiberandoAcesso(area, evento);
		
		commitTransaction();
		
		deactivateSessionContext();
	}
	
	protected void atualizaSituacaoAnterior(AreaAvaliacao area, EventoClassificacao evento, UsuarioSucupira usuario) throws SystemException, NotSupportedException, DAOException, SecurityException, IllegalStateException, RollbackException, HeuristicMixedException, HeuristicRollbackException{
		activateSessionContext(usuario);
		
		beginTransaction();
		
		TipoSituacaoFaseEventoArea situacaoAnterior = getDao(SituacaoFaseEventoAreaDao.class).findSituacaoAnteriorASituacaoAtual(evento.getId(), area.getId());
		
		processadorFaseEventoArea.atualizaSituacaoErroLiberacaoCoordenador(area, evento);
		processadorFaseEventoArea.atualizarSituacao(area, evento, situacaoAnterior.getId());
		
		commitTransaction();
		
		deactivateSessionContext();
	}
	
	protected void enviarMensagemSucesso(FaseEventoArea faseEventoArea, UsuarioSucupira usuario) throws DAOException{
		String conteudo = "Prezado(a) Gestor(a) DAV,<br><br> " +
				"foi permitido o acesso ao coordenador da área de avaliação <b>" + faseEventoArea.getArea().getNome().toUpperCase() + 
				"</b> para o evento <b>" + faseEventoArea.getEvento().getNome().toUpperCase() + "</b>.";
		
		enviarEmail(getDao(CorreioEletronicoDao.class).findEmailPrincipal(usuario.getId()), "Liberação de Acesso Coordenador de Área", conteudo);
	}
	
	protected void enviarMensagemErro(FaseEventoArea faseEventoArea, UsuarioSucupira usuario, Exception e) throws DAOException{
		String conteudo = "Prezado(a) Gestor(a) DAV,<br><br> " +
				"ocorreu um problema durante a liberação de acesso ao coordenador de área para o " +
				"evento de classificação <b>" + faseEventoArea.getEvento().getNome().toUpperCase() + "</b> e " +
				"área de avaliação <b>" + faseEventoArea.getArea().getNome().toUpperCase() + "</b> às " +
				StringUtil.formataHora(Calendar.getInstance().getTime());
		
		conteudo += "<br><br>==================================================================<br><br>" +
				"<p><b>Erro Ocorrido</b></p>";
		
		conteudo += e.toString()+"<br>";
		
		for(StackTraceElement ste : e.getStackTrace())
			conteudo += ste.toString()+"<br>";
		
		enviarEmail(getDao(CorreioEletronicoDao.class).findEmailPrincipal(usuario.getId()), "Liberação de Acesso Coordenador de Área", conteudo);
		
		e.printStackTrace();
	}
	
	/**
	 * Ativa o contexto de sessão e seta o usuário logado na sessão
	 * @param usuario
	 */
	protected void activateSessionContext(UsuarioSucupira usuario) {
		boundSessionContext.associate(sessionContext.getContextData());
		boundSessionContext.activate();
		getInfoUsuario().newUsuario(usuario);
	}
	
	/**
	 * Desativa o contexto de sessão
	 */
	protected void deactivateSessionContext() {
		boundSessionContext.deactivate();
	}
	
	/**
	 * 
	 * @throws SystemException 
	 * @throws NotSupportedException 
	 */
	protected void beginTransaction() throws SystemException, NotSupportedException {
		userTransaction.setTransactionTimeout(2*60*60);
		userTransaction.begin();
	}
	
	
	/**
	 * 
	 * @throws SystemException 
	 * @throws HeuristicRollbackException 
	 * @throws HeuristicMixedException 
	 * @throws RollbackException 
	 * @throws IllegalStateException 
	 * @throws SecurityException 
	 */
	protected void commitTransaction() throws SecurityException, IllegalStateException, RollbackException, HeuristicMixedException, HeuristicRollbackException, SystemException {
		userTransaction.commit();
	}
	
	/**
	 * 
	 * @throws IllegalStateException
	 * @throws SecurityException
	 * @throws SystemException
	 */
	protected void rollback() throws IllegalStateException, SecurityException, SystemException {
		userTransaction.rollback();
	}
	
}