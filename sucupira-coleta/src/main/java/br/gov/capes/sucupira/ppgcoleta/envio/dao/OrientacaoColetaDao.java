package br.gov.capes.sucupira.ppgcoleta.envio.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;

/**
 * Realiza consultas sobre {@link Orientacao} para a coleta de dados
 * @author Jusabe Samuel
 *
 */
public class OrientacaoColetaDao extends GenericDao{

	/**
	 * Busca todas as orientações de um discente
	 * @param idsDiscente
	 * @param ano
	 * @return
	 */
	public Map<Discente, List<Orientacao>> findGeral(Collection<Long> idsDiscente, int ano){
		String sql = 	" SELECT DISTINCT orientador.id_orientacao, orientador.id_rel_orientador, rel_orientador.id_tipo_relacionamento, " +
						" pessoa.nm_pessoa, " +
						" orientador.dt_inicio_orientacao, orientador.dt_fim_orientacao, " +
						" orientador.in_principal, orientador.id_discente " +
						
						" FROM ppg_online.orientacao orientador " +
						
						" JOIN ppg_online.discente discente ON orientador.id_discente = discente.id_discente " +
						
						//Relacionamento Orientador
						" JOIN corporativo.relacionamento_pessoa rel_orientador ON rel_orientador.id_relacionamento = orientador.id_rel_orientador " +
						" JOIN corporativo.papel_pessoa papel on papel.id_papel_pessoa = rel_orientador.id_sub_papel " +
						" JOIN corporativo.pessoa pessoa on pessoa.id_pessoa = papel.id_pessoa " +
						" LEFT JOIN corporativo.relacionamento_ocorrencia ocorrencia ON ocorrencia.id_relacionamento = rel_orientador.id_relacionamento " +
						
						" WHERE ocorrencia.dt_fim_relacionamento IS NULL " +
						" AND orientador.dh_exclusao is null " +
						" AND " + SQLUtil.gerarStringIn("orientador.id_discente",idsDiscente) +
						
						" AND ( " +
						"	EXTRACT(YEAR FROM orientador.dt_inicio_orientacao) <= :ano " +
						"	AND (orientador.dt_fim_orientacao IS NULL  " +
						"		 OR EXTRACT(YEAR FROM orientador.dt_fim_orientacao) >= :ano " +
						"	) " +
						" ) " +
				
						" ORDER BY orientador.dt_fim_orientacao DESC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ano", ano);
		
		Map<Discente, List<Orientacao>> mapa = new HashMap<Discente, List<Orientacao>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {
			int j = 0;

			Orientacao orientador = new Orientacao();
			orientador.getRelacionamentoOrientador().setSubPapel(new PapelPessoa());
			orientador.getRelacionamentoOrientador().getSubPapel().setPessoa(new PessoaFisica());
			orientador.setDiscente(new Discente());
			
			orientador.setId(((BigDecimal)obj[j++]).longValue());
			orientador.getRelacionamentoOrientador().setId(((BigDecimal)obj[j++]).longValue());
			orientador.getRelacionamentoOrientador().setTipoRelacionamento(new TipoRelacionamentoPessoa(((BigDecimal)obj[j++]).longValue()));
			orientador.getPessoaOrientador().setNmPessoa((String)obj[j++]);
			orientador.setInicio((Date)obj[j++]);
			orientador.setFim((Date)obj[j++]);
			orientador.setInPrincipal(((BigDecimal)obj[j++]).longValue() == 1);
			orientador.getDiscente().setId(((BigDecimal)obj[j++]).longValue());
			
			
			if(!mapa.containsKey(orientador.getDiscente()))
				mapa.put(orientador.getDiscente(), new ArrayList<Orientacao>());
			
			mapa.get(orientador.getDiscente()).add(orientador);
		}
		
		return mapa;
	}
	
}
