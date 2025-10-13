package br.gov.capes.sucupira.gestaoppg.solicitacoes.schedule;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;

import javax.ejb.Schedule;
import javax.ejb.Singleton;
import javax.ejb.Startup;

import br.gov.capes.arq.email.MailBody;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;


/**
 * Bean para fazer a rotina diária de verificação de cursos e programas que desvem ser desativados
 * e para notificar os coordenadores da desativação
 * 
 * @author Caio Cesar
 *
 */
@Startup
@Singleton
public class NotificarDesativacaoCursoScheduler extends ProcessadorSucupira {

	/**
	 * Método programado para rodar diariamente às 0h e 10m para notificar os coordenadores
	 * caso um curso deva ser desativado
	 * 
	 * @throws DAOException
	 */
	@Schedule(dayOfMonth = "1,15", persistent=false)
	public void notificarCoordenador(){
		try{
			
			if(verificarPermissaoProcessamentoServidor(ParametroHelper.getInstance().getParametro(ParametrosGerais.SERVIDOR_ENVIO_EMAIL_NOTIFICACAO_CURSO)))
				consultarCursosEmDesativacao();
			
		}catch(Exception e){
			e.printStackTrace();
		}
	}

	/**
	 * Método que verifica se a instância atual de servidores tem permissão para enviar o e-mail de notificação de curso desativado.
	 * @param listaIp
	 * @return
	 * @throws Exception
	 */
	private boolean verificarPermissaoProcessamentoServidor(String listaIp) throws Exception{
		
		if(listaIp.contains(InetAddress.getLocalHost().getHostAddress()))  // often returns "127.0.0.1"
			return true;
		
	    Enumeration<NetworkInterface> n = NetworkInterface.getNetworkInterfaces();
	    for (; n.hasMoreElements();)
	    {
	        NetworkInterface e = n.nextElement();

	        Enumeration<InetAddress> a = e.getInetAddresses();
	        for (; a.hasMoreElements();)
	        {
	            InetAddress addr = a.nextElement();
	            if(listaIp.contains(addr.getHostAddress()))  // often returns "127.0.0.1"
	    			return true;
	        }
	    }
	    
	    return false;
	}
	
	/**
	 * Método que realiza a consulta por cursos em desativação, existindo faz a chamada ao método de envio de e-mail.
	 */
	public void consultarCursosEmDesativacao(){

		try {
			List<Curso> cursosEmDesativacao = getDao(CursoDao.class).findCursosByTipoSituacao(TipoSituacao.EM_DESATIVACAO);
			
			if(ValidatorUtil.isEmpty(cursosEmDesativacao))
				return;
			
			Map<Long, Long> mapaDiscentesAtivos = getDao(DiscenteDao.class).findDiscenteAtivoByCursos(CalendarUtil.getAnoAtual(), SucupiraUtil.getIdsObjetos(cursosEmDesativacao));
			
			for(Curso c: cursosEmDesativacao){
				if(isEmpty(mapaDiscentesAtivos.get(c.getId())))
					notificar(c);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	/**
	 * Método responsável pelo envio de email ao coordenador em caso de desativação do curso
	 * 
	 * @param curso
	 * @throws DAOException 
	 */
	private void notificar(Curso curso) throws DAOException{
		MailBody mailBody = new MailBody();
		mailBody.setAssunto(StringUtil.convertUtf8ToIso88591("Desativação de Curso"));    
		
		String corpo = "Prezado(a) gestor(a)," + 
				" informamos que o curso " + curso.getDescricao() + ", pertencente ao programa "+curso.getPrograma().getDescricao()+"," +
				" não possui mais discentes ativos e deve ser desativado.\n" +
				"Para proceder com a desativação do curso acesse:\n" +
				" Plataforma Sucupira >> Gestão de Programas >> Manutenção de Programas >> Listar/Alterar";
		
		System.out.println(corpo+"\n\n");
		
		String email = ParametroHelper.getInstance().getParametro(ParametrosGerais.EMAIL_NOTIFICACAO_CURSO_EM_DESATIVACAO);
		
		mailBody.setEmail(email);
		mailBody.setMensagem(corpo);
		
		serviceEmail.send(mailBody);
		
	}
	
	
}
