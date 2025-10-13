package br.gov.capes.sucupira.gestaoppg.solicitacoes.schedule;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.ejb.Schedule;
import javax.ejb.Singleton;

import br.gov.capes.arq.email.MailBody;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.helper.InicioFuncionamentoCursoHelper;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.NotificacaoCadastroInicioCursoScheduleDao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Bean para fazer a rotina diária de verificação de cursos que precisam de notificação de aviso
 * a respeito do prazo de solicitação de cadastro do seu início
 * 
 * @author Bernardo Souza
 *
 */
@Singleton
public class NotificacaoCadastroInicioCursoScheduler extends ProcessadorSucupira {
	
	/** Indica com quantos dias será enviada a notificação aos coordenadores. */
	private static Collection<Integer> notificar;
	
	static {
		notificar = new ArrayList<Integer>();
		
		notificar.add(1);
		notificar.add(7);
		notificar.add(15);
		notificar.add(30);
	}
	
	/**
	 * Método programado para rodar diariamente às 2h para notificar, se necessário,
	 * os coordenadores que ainda nao registraram o início de funcionamento de seus cursos
	 * de acordo com os dias definidos para notificação (1, 7, 15 e 30)
	 * 
	 * @throws DAOException
	 */
	@Schedule(hour="2", persistent=false)
	public void checarNotificacoesProgramas() throws DAOException {
		List<Map<String, Object>> lista = getDao(NotificacaoCadastroInicioCursoScheduleDao.class).findCursosProvaveisNotificacao();
		
		for (Map<String, Object> map : lista) {
			Date dataPortaria = (Date) map.get("data_portaria");
			if(ValidatorUtil.isNotEmpty(dataPortaria)){
				int diasRestantesCadastro = InicioFuncionamentoCursoHelper.getDiasRestantesCadastro(dataPortaria);
				
				String email = (String) map.get("email");
				
				if(notificar.contains(diasRestantesCadastro)) {
					notificar(email, diasRestantesCadastro);
				}
			}
		}
	}

	/**
	 * Envia o email para o endereço passado informando os dias que faltam para o prazo expirar, 
	 * de acordo com o parâmetro passado
	 * 
	 * @param email
	 * @param diasRestantesCadastro
	 * @throws DAOException 
	 */
	private void notificar(String email, int diasRestantesCadastro) throws DAOException {
		String conteudo = 
				"Caro Coordenador de Programa,<br><br>" +
						"O prazo para realizar a solicitação de início de funcionamento de curso expira ";
		
		if(diasRestantesCadastro > 1)
			conteudo += "em <b>" + diasRestantesCadastro + " dias</b>.<br />";
		else
			conteudo += "<b>hoje</b>.<br />";
						
		conteudo += "Para realizar esse procedimento, acesse o Portal de Coordenador de Programa na Plataforma Sucupira e selecione a opção apresentada em Solicitações > Registro de Funcionamento de Curso > Cadastrar.<br /><br />" +
					"<b>Após o término desse prazo, só será possível registrar o início de funcionamento dos cursos após liberação de uma nova portaria</b>.<br /><br />";
		
		MailBody mailBody = new MailBody();
		
		mailBody.setEmail(email);
		mailBody.setAssunto("Prazo para Solicitação de Início de Funcionamento de Curso");
		mailBody.setMensagem(conteudo);
		
		serviceEmail.send(mailBody);
	}
}
