package br.gov.capes.sucupira.coletaonline.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteAfastamento;
import br.gov.capes.sucupira.coletaonline.dominio.MotivoAfastamento;

public class DiscenteAfastamentoDao extends GenericDao {

	private static final long serialVersionUID = -8869396684179323600L;
	
	public List<DiscenteAfastamento> findAfastamentosByDiscente(long idDicente) {
		String sql = "SELECT afastamento.ID_DISCENTE_AFASTAMENTO, " +
						" afastamento.ID_DISCENTE, " +
						" afastamento.DT_INICIO_AFASTAMENTO, " +
						" afastamento.DT_FIM_AFASTAMENTO, " + 
						" afastamento.ID_MOTIVO_AFASTAMENTO, " +
						" motivo.NM_MOTIVO_AFASTAMENTO " +
						" FROM ppg_online.discente_afastamento afastamento " +
						" JOIN ppg_online.motivo_afastamento motivo ON motivo.id_motivo_afastamento = afastamento.id_motivo_afastamento " +
						" WHERE afastamento.id_discente = :idDicente " +
						" ORDER BY afastamento.DT_INICIO_AFASTAMENTO";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idDicente", idDicente);
		
		List<Object[]> result = q.getResultList();
		List<DiscenteAfastamento> afastamentos = new ArrayList<>();
		
		for(Object[] obj : result) {
			int i =0;
			DiscenteAfastamento afastamento = new DiscenteAfastamento();
			afastamento.setId(parseLong(obj[i++]));
			afastamento.setDiscente(new Discente(parseLong(obj[i++])));
			afastamento.setDtInicioAfastamento(parseDate(obj[i++]));
			afastamento.setDtFimAfastamento(parseDate(obj[i++]));
			afastamento.setMotivoAfastamento(new MotivoAfastamento());
			afastamento.getMotivoAfastamento().setId(parseLong(obj[i++]));
			afastamento.getMotivoAfastamento().setDenominacao(parseString(obj[i++]));
			
			afastamentos.add(afastamento);
		}
		
		return afastamentos;
	}

	
}
