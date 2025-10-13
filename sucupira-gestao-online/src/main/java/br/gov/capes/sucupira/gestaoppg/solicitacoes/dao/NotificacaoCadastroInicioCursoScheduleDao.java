package br.gov.capes.sucupira.gestaoppg.solicitacoes.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;

/**
 * Dao para consultas relativas ao timer de notificação do cadastro
 * de início de curso
 * 
 * @author Bernardo Souza
 *
 */
public class NotificacaoCadastroInicioCursoScheduleDao extends GenericDao {

	/**
	 * Procura os cursos prováveis de notificação e monta uma lista de notificação a ser 
	 * analisada pelo timer
	 * 
	 * @return
	 */
	public List<Map<String, Object>> findCursosProvaveisNotificacao() {
		String sql = 	"SELECT DISTINCT det.id_curso, email.ds_correio_eletronico, port.dt_publicacao " +
							"FROM corporativo.relacionamento_programa_ies coord " +
							  "INNER JOIN corporativo.relacionamento_pessoa relCoord ON (relCoord.id_relacionamento = coord.id_relacionamento) " +
							  "INNER JOIN corporativo.papel_pessoa papelCoord ON (papelCoord.id_papel_pessoa = relCoord.id_sub_papel) " + 
							  "INNER JOIN corporativo.pessoa pesCoord ON (pesCoord.id_pessoa = papelCoord.id_pessoa) " +
							  "INNER JOIN corporativo.correio_eletronico email ON (email.id_pessoa = pesCoord.id_pessoa) " +
							  
								" INNER JOIN corporativo.papel_pessoa super_papel ON " +
								"	(super_papel.id_papel_pessoa = relCoord.id_super_papel) " +
								
								" INNER JOIN ppg_gestao.programa_instituicao_ensino progIes ON " +
								"	(coord.id_programa_snpg = progIes.id_programa AND super_papel.id_pessoa = progIes.ID_INSTITUICAO_ENSINO) " +
							  
							  " JOIN ppg_gestao.programa_ppg prog ON (prog.id_programa = progIes.id_programa) " +
							  " JOIN ppg_gestao.detalhe_portaria det ON (det.id_curso IN (SELECT id_curso FROM curso.curso_ppg WHERE id_programa = prog.id_programa AND DT_FUNCIONAMENTO_PREVISTA is null)) " +
							  " JOIN ppg_gestao.portaria port ON (" +
							  "		port.id_portaria = det.id_portaria " +
							  "		AND port.id_assunto_normativo = ( " +
							  "			SELECT ds_parametro_sistema " +
							  "			FROM parametro.parametro_sistema " +
							  "			WHERE nm_parametro_sistema = :parametroTipo " +
							  "		)" +
							  " ) " + 
							"WHERE email.in_principal_finalidade = 'S' " + 
							"ORDER BY det.id_curso ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("parametroTipo", ParametrosGerais.ID_ASSUNTO_NORMATIVO_INICIO_CURSO);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
		
		for (Object[] linha : lista) {
			Map<String, Object> map = new HashMap<String, Object>();
			
			int pos = 0;
			
			map.put("id_curso", linha[pos++]);
			map.put("email", linha[pos++]);
			map.put("data_portaria", linha[pos++]);
			
			result.add(map);
		}
		
		return result;
	}
}
