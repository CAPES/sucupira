package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.ArrayList;
import java.util.Collection;

import javax.annotation.Resource;
import javax.ejb.Asynchronous;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.ejb.TransactionManagement;
import javax.ejb.TransactionManagementType;
import javax.inject.Inject;
import javax.transaction.NotSupportedException;
import javax.transaction.SystemException;

import org.jboss.weld.context.bound.BoundSessionContext;

import br.gov.capes.arq.email.MailBody;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioMetadadoPrograma;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;

@Stateless
@TransactionManagement(TransactionManagementType.BEAN)
public class ProcessadorFormularioMetadadoProgramaCopy extends ProcessadorFormularioMetadadoPrograma{

	@Resource
    private SessionContext sessionContext;

	@Inject
    private BoundSessionContext boundSessionContext;
	
	/**
	 * Responsável por copiar um formulário em outro
	 * @param formularioOrigem
	 * @param anoDestino
	 * @throws NegocioException
	 * @throws DAOException
	 * @throws SystemException 
	 * @throws NotSupportedException 
	 */
	@Asynchronous
	@TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
	public void copiarFormulario(FormularioMetadadoPrograma formularioOrigem, int anoDestino, UsuarioSucupira usuarioLogado) throws NegocioException, DAOException {
		
		boundSessionContext.associate(sessionContext.getContextData());
		boundSessionContext.activate();
		
		Collection<String> mensagensErro = new ArrayList<String>();
		getInfoUsuario().newUsuario(usuarioLogado);
		boolean sucesso = false;
		
		formularioOrigem = formDao.findProjetadoById(formularioOrigem.getId());
		
		try{
			
			FormularioMetadadoPrograma formToValidate = new FormularioMetadadoPrograma();
			formToValidate.setEvento(formularioOrigem.getEvento());
			formToValidate.setNome(formularioOrigem.getNome());
			formToValidate.setAnoBase(anoDestino);
			formToValidate.setModalidade(formularioOrigem.getModalidade());
			formToValidate.setEmRede(formularioOrigem.isEmRede());
			formToValidate.setProgramaFormacao(formularioOrigem.isProgramaFormacao());
			formToValidate.setMetadados(formularioOrigem.getMetadados());
			formToValidate.setAvancado(formularioOrigem.isAvancado());

			validateMetadado(formToValidate);
			
			formDao.copiarFormulario(formularioOrigem, anoDestino, usuarioLogado);
			sucesso = true;
			
		}catch (NegocioException ne){
			mensagensErro = ne.getListaMensagens().getMensagens();
		}catch (Exception e) {
			e.printStackTrace();
		}
		
		boundSessionContext.deactivate();
		
		notificarUsuario(usuarioLogado.getPessoaFisica().getId(), buildMensagemEmail(formularioOrigem, anoDestino, sucesso, mensagensErro));
	}	
	
	/**
	 * 
	 * @param sucesso
	 * @param mensagensErro
	 * @return
	 */
	private String buildMensagemEmail(FormularioMetadadoPrograma formularioOrigem, int anoDestino, boolean sucesso, Collection<String> mensagensErro) {
		String mensagemEmail = 	"Caro solicitante,<br><br>" +
								"Sua solicitação de cópia do formulário '"+ formularioOrigem.getNome() + "'" +
								" para o ano de destino "+anoDestino;
		
		if(sucesso){
			mensagemEmail += " foi concluída com sucesso.";
		}else{
			if(isNotEmpty(mensagensErro)){
				mensagemEmail += 	" resultou no(s) seguinte(s) erro(s) de validação:<br><br>";
				for(String msgErro : mensagensErro)
						mensagemEmail += msgErro + "<br>";
			}else{
				mensagemEmail += 	" resultou em um erro.<br><br>" +
									"Por gentileza, executar uma nova solicitação de cópia de formulário.";
			}
		}
		
		return mensagemEmail;
	}

	/**
	 * Notifica o usuário se a solicitação foi atendida com sucesso ou não.
	 * @param formularioOrigem
	 * @param anoDestino
	 * @param idPessoaLogada
	 * @param sucesso
	 * @throws DAOException
	 */
	public void notificarUsuario(long idPessoaLogada, String mensagem) throws DAOException{
		try {
			CorreioEletronico ce = getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(idPessoaLogada);
			String contato = ce.getDsCorreioEletronico();
			
			MailBody mailBody = new MailBody();
			mailBody.setEmail(contato);
			mailBody.setAssunto("Solicitação de cópia de formulário");    
			mailBody.setMensagem(mensagem);
			serviceEmail.send(mailBody);
		} catch (Exception e) {
			System.out.println("Erro ao tentar enviar email de confirmação de cópia de formulário.");
		}
	}
	
}
