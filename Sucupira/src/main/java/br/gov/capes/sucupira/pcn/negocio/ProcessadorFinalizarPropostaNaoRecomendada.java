package br.gov.capes.sucupira.pcn.negocio;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;
import javax.ejb.Asynchronous;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.ejb.TransactionManagement;
import javax.ejb.TransactionManagementType;
import javax.inject.Inject;
import javax.transaction.UserTransaction;

import org.jboss.weld.context.bound.BoundSessionContext;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.sucupira.avaliacao.dao.RecursoAvaliacaoPropostaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.Reconsideracao;
import br.gov.capes.sucupira.avaliacao.dominio.RecursoAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorPreenchimentoFicha;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorPropostaMinterDinter;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.negocio.concluirProposta.ProcessadorConcluirProposta;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
@TransactionManagement(TransactionManagementType.BEAN)
public class ProcessadorFinalizarPropostaNaoRecomendada extends
		ProcessadorSucupira {

	@Inject
    private BoundSessionContext sessionContext;
	
	@Inject
	private ProcessadorPropostaPrograma processadorProposta;
	
	@Inject
	private ProcessadorConcluirProposta processadorConclusaoProposta;
	
	@Inject
	private ProcessadorPropostaMinterDinter processadorMinterDinter;
	
	@Inject
	private ProcessadorPreenchimentoFicha processadorPreenchimentoAvaliacao;
	
	@Inject
	private RecursoAvaliacaoPropostaDao recursoPropostaDao;
	
	@Resource
	private UserTransaction tx;
	
	private PropostaPrograma p;
	
	private PropostaMinterDinter pMD;
	
	@Asynchronous
	@TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
	public void finalizarPropostas (List<AbstractFichaAvaliacao> fichas, UsuarioSucupira usuario, boolean reconsideracao) throws Exception{
		sessionContext.associate(new HashMap<String, Object>());
		sessionContext.activate();
		
		getInfoUsuario().newUsuario(usuario);
		
		List<PropostaPrograma> propostasFinalizadas = new ArrayList<PropostaPrograma>();
		List<PropostaMinterDinter> propostasMDFinalizadas = new ArrayList<PropostaMinterDinter>();
		
		try {
			
			tx.begin();
			
			Map<Long, RecursoAvaliacaoProposta> recursos = recursoPropostaDao.findByFichasAvaliacaoProposta(SucupiraUtil.getIdsObjetos(fichas));
			
			for(AbstractFichaAvaliacao ficha : fichas){
				
				FichaAvaliacaoPreenchida preench = getGenericDao().findByPrimaryKey(ficha.getPreenchimentoFicha());
				ficha.setPreenchimentoFicha(preench);
				
				if (!reconsideracao){
					if (!validar(ficha))
						return;
				} else {
					if (!validarReconsideracao(ficha))
						return;
				} 
				
				if (ficha.isAvaliacaoCursosNovos()){
					
					RecursoAvaliacaoProposta recurso = recursos.get(ficha.getId());
					
					boolean concluiProposta = reconsideracao && 
											  ValidatorUtil.isNotEmpty(recurso) && 
											  recurso.isPublicado() && 
											  ((recurso.isAlteraNotaDoutorado() && recurso.getNotaDoutoradoRecurso() >=3 )||
											   (recurso.isAlteraNotaMestrado() && recurso.getNotaMestradoRecurso() >= 3 ) ); 
					
					if(!concluiProposta) {
						
						p = ((FichaAvaliacaoProposta) ficha).getProposta();
						
						processadorProposta.atualizarSituacao(p, TipoSituacaoProposta.PROPOSTA_NAO_RECOMENDADA);
						propostasFinalizadas.add(p);
					}else {
						/* Caso exista um recurso publicado, realiza a conclusão da proposta */
						processadorConclusaoProposta.processarConclusao(fichas, usuario, reconsideracao);
					}
				} else if (ficha.isAvaliacaoMinterDinter()){
					pMD = ((FichaAvaliacaoMinterDinter) ficha).getProposta();
					
					processadorMinterDinter.atualizarSituacao(pMD, TipoSituacaoProjeto.PROPOSTA_NAO_RECOMENDADA);
					propostasMDFinalizadas.add(pMD);
				}
				
			}
			
			tx.commit();
			
			String conteudo = "Prezado(a) Gestor(a) DAV,<br><br>";
			
			conteudo += "O processo de finalização das propostas foi concluído com sucesso! Segue abaixo a relação das propostas finalizadas: <br><br>";
			if (!propostasFinalizadas.isEmpty()) {
				for (PropostaPrograma p : propostasFinalizadas){
					conteudo += "<p>"+p.getNumeroAno()+"</p>";
					
				}
			} else if (!propostasMDFinalizadas.isEmpty()) {
				for (PropostaMinterDinter p : propostasMDFinalizadas){
					conteudo += "<p>"+p.getNumeroAno()+"</p>";
					
				}
			}
			conteudo += "<br><br>";
			conteudo += "As propostas não recomendadas finalizadas podem ser visualizadas na Consulta Geral de Propostas. Elas apresentam a situação 'Proposta Não Recomendada'.";
			
			enviarEmail(getDao(CorreioEletronicoDao.class).findEmailPrincipal(usuario.getId()), "Finalização de Propostas Não Recomendadas", conteudo);
		
			sessionContext.deactivate();
		} catch (Exception e) {
			
			tx.rollback();
			
			String conteudo = null;
			if (ValidatorUtil.isNotEmpty(p)){
				conteudo = "Prezado(a) Gestor(a) DAV,<br><br> " +
					"ocorreu um problema durante a finalização da proposta "+p.getNumeroAno()+" e o processamento foi cancelado. O setor responsável já foi notificado e tomará medidas para solucionar o problema.";
			}else{
				conteudo = "Prezado(a) Gestor(a) DAV,<br><br> " +
					"ocorreu um problema durante a finalização da proposta "+pMD.getNumeroAno()+" e o processamento foi cancelado. O setor responsável já foi notificado e tomará medidas para solucionar o problema.";
			}
			
			conteudo += "<br><br>==================================================================<br><br>" +
					"<p><b>Erro Ocorrido</b></p>";
			
			conteudo += e.toString()+"<br>";
			
			for (StackTraceElement ste : e.getStackTrace())
				conteudo += ste.toString()+"<br>";
			
			enviarEmail(getDao(CorreioEletronicoDao.class).findEmailPrincipal(usuario.getId()), "Finalização de Propostas Não Recomendadas", conteudo);
			
			e.printStackTrace();
			
			sessionContext.deactivate();
			
			throw new Exception(e);
			
		}
	}

	private boolean validar(AbstractFichaAvaliacao ficha) throws NegocioException, DAOException{
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		if (ficha.isAvaliacaoCursosNovos()){
			
			if (ficha.isPossuiMestrado() && ficha.getPreenchimentoFicha().getNotaCtc() >= 3 && ficha.getPreenchimentoFicha().isAprovadaCtc()){
				if (((FichaAvaliacaoProposta) ficha).getProposta().getModalidade().isAcademica())
					erros.addErro("A proposta "+ficha.getNumeroAno()+" obteve aprovação em seu curso de MESTRADO ACADÊMICO, ela não pode ser finalizada como NÃO recomendada.");
				else
					erros.addErro("A proposta "+ficha.getNumeroAno()+" obteve aprovação em seu curso de MESTRADO PROFISSIONAL, ela não pode ser finalizada como NÃO recomendada.");
			}
			if (ficha.isPossuiDoutorado() && ficha.getPreenchimentoFicha().getNotaDoutoradoCtc() >= 3 && ficha.getPreenchimentoFicha().isAprovadaDoutoradoCtc()){
				if (((FichaAvaliacaoProposta) ficha).getProposta().getModalidade().isAcademica())
					erros.addErro("A proposta "+ficha.getNumeroAno()+" obteve aprovação em seu curso de DOUTORADO ACADÊMICO, ela não pode ser finalizada como NÃO recomendada.");
				else
					erros.addErro("A proposta "+ficha.getNumeroAno()+" obteve aprovação em seu curso de DOUTORADO PROFISSIONAL, ela não pode ser finalizada como NÃO recomendada.");
			}
			
			RecursoAvaliacaoProposta recurso = recursoPropostaDao.findByPropostaPrograma(((FichaAvaliacaoProposta) ficha).getProposta().getId());
			if (ValidatorUtil.isNotEmpty(recurso) && !recurso.isPublicado())
				erros.addErro("Existe um recurso ("+recurso.getNumeroAno()+") na situação '"+recurso.getStatusRecurso().getTitulo()+"' criado para essa proposta.");
			
		} else if (ficha.isAvaliacaoMinterDinter()){
			
			if (((FichaAvaliacaoMinterDinter) ficha).getProposta().getTipo().isMestrado() && ValidatorUtil.isNotEmpty(ficha.getPreenchimentoFicha().getConceitoFinalComissao()) && ficha.getPreenchimentoFicha().isAprovada())
				if (((FichaAvaliacaoMinterDinter) ficha).getProposta().getPrograma().getModalidade().isAcademica())
					erros.addErro("A proposta Minter/Dinter "+ficha.getNumeroAno()+" obteve aprovação em seu curso de MESTRADO ACADÊMICO, ela não pode ser finalizada como NÃO recomendada.");
				else
					erros.addErro("A proposta Minter/Dinter "+ficha.getNumeroAno()+" obteve aprovação em seu curso de MESTRADO PROFISSIONAL, ela não pode ser finalizada como NÃO recomendada.");
			
			if (((FichaAvaliacaoMinterDinter) ficha).getProposta().getTipo().isDoutorado() && ValidatorUtil.isNotEmpty(ficha.getPreenchimentoFicha().getConceitoFinalDoutorado()) && ficha.getPreenchimentoFicha().isAprovadaDoutorado())
				erros.addErro("A proposta Minter/Dinter "+ficha.getNumeroAno()+" obteve aprovação em seu curso de DOUTORADO, ela não pode ser finalizada como NÃO recomendada.");
			
		} else {
			erros.addErro("Uma das propostas selecionadas não corresponde a um tipo válido de ficha possível de finalização.");
		}
			
		if (!erros.isEmpty()){
			String conteudo = 
					"Prezado(a) Gestor(a) DAV,<br><br>" +
					"Alguma proposta apresentou inconsistência durante o processo de finalização. Por isso, o processamento foi cancelado. " +
					"Logo abaixo, encontram-se os motivos para esse cancelamento.<br><br>";
			
			for (String e : erros.getMensagens())
				conteudo += "<p>"+e+"</p>";
			
			enviarEmail(getDao(CorreioEletronicoDao.class).findEmailPrincipal(getUsuarioLogado().getId()), "Finalização de Propostas Não Recomendadas", conteudo);
			
			return false;
		}
			
		return true;
		
	}
	
	private boolean validarReconsideracao(AbstractFichaAvaliacao ficha) throws NegocioException, DAOException{
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		Reconsideracao recon = getGenericDao().findByExactField(Reconsideracao.class, "preenchimentoFicha.id", ficha.getPreenchimentoFicha().getId());
		ficha.getPreenchimentoFicha().setReconsideracao(recon);
		
		if (ficha.isAvaliacaoCursosNovos()){
			
			if (ficha.isPossuiMestrado() && recon.getNotaMestradoCtc() >= 3 && recon.isAprovadaMestradoCtc()){
				if (((FichaAvaliacaoProposta) ficha).getProposta().getModalidade().isAcademica())
					erros.addErro("A proposta "+ficha.getNumeroAno()+" obteve aprovação na reconsideração em seu curso de MESTRADO ACADÊMICO, ela não pode ser finalizada como NÃO recomendada.");
				else
					erros.addErro("A proposta "+ficha.getNumeroAno()+" obteve aprovação na reconsideração em seu curso de MESTRADO PROFISSIONAL, ela não pode ser finalizada como NÃO recomendada.");
			}
			if (ficha.isPossuiDoutorado() && recon.getNotaDoutoradoCtc() >= 3 && recon.isAprovadaDoutoradoCtc()){
				if (((FichaAvaliacaoProposta) ficha).getProposta().getModalidade().isAcademica())
					erros.addErro("A proposta "+ficha.getNumeroAno()+" obteve aprovação na reconsideração em seu curso de DOUTORADO ACADÊMICO, ela não pode ser finalizada como NÃO recomendada.");
				else
					erros.addErro("A proposta "+ficha.getNumeroAno()+" obteve aprovação na reconsideração em seu curso de DOUTORADO PROFISSIONAL, ela não pode ser finalizada como NÃO recomendada.");
			}
			
			RecursoAvaliacaoProposta recurso = recursoPropostaDao.findByPropostaPrograma(((FichaAvaliacaoProposta) ficha).getProposta().getId());
			if (ValidatorUtil.isNotEmpty(recurso) && !recurso.isPublicado())
				erros.addErro("Existe um recurso ("+recurso.getNumeroAno()+") na situação '"+recurso.getStatusRecurso().getTitulo()+"' criado para essa proposta.");
			
			
		} else if (ficha.isAvaliacaoMinterDinter()){
			
			if (((FichaAvaliacaoMinterDinter) ficha).getProposta().getTipo().isMestrado() && ValidatorUtil.isNotEmpty(recon.getConceitoFinalMestrado()) && recon.isAprovadaMestrado())
				if (((FichaAvaliacaoMinterDinter) ficha).getProposta().getPrograma().getModalidade().isAcademica())
					erros.addErro("A proposta Minter/Dinter "+ficha.getNumeroAno()+" obteve aprovação em seu curso de MESTRADO ACADÊMICO, ela não pode ser finalizada como NÃO recomendada.");
				else
					erros.addErro("A proposta Minter/Dinter "+ficha.getNumeroAno()+" obteve aprovação em seu curso de MESTRADO PROFISSIONAL, ela não pode ser finalizada como NÃO recomendada.");
			
			if (((FichaAvaliacaoMinterDinter) ficha).getProposta().getTipo().isDoutorado() && ValidatorUtil.isNotEmpty(recon.getConceitoFinalDoutorado()) && recon.isAprovadaDoutorado())
				erros.addErro("A proposta Minter/Dinter "+ficha.getNumeroAno()+" obteve aprovação em seu curso de DOUTORADO, ela não pode ser finalizada como NÃO recomendada.");
			
		} else {
			erros.addErro("Uma das propostas selecionadas não corresponde a um tipo válido de ficha possível de finalização.");
		}
		
		if (!erros.isEmpty()){
			String conteudo = 
					"Prezado(a) Gestor(a) DAV,<br><br>" +
					"Alguma proposta de programa apresentou inconsistência durante o processo de finalização. Por isso, o processamento foi cancelado. " +
					"Logo abaixo, encontram-se os motivos para esse cancelamento.<br><br>";
			
			for (String e : erros.getMensagens())
				conteudo += "<p>"+e+"</p>";
			
			enviarEmail(getDao(CorreioEletronicoDao.class).findEmailPrincipal(getUsuarioLogado().getId()), "Finalização de Propostas Não Recomendadas", conteudo);
			
			return false;
		}
			
		return true;
		
	}
}
