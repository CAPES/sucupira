package br.gov.capes.sucupira.coletaonline.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoFinanciador;


/**
 * DAO responsável por realizar consultas no que diz respeito ao trabalho de conclusão financiador
 * 
 * @author Thiago Adelino
 *
 */
public class TrabalhoConclusaoFinanciadorDao extends GenericDao {

	
	/**
	 * Responsável por retornar uma coleção de {@link TrabalhoConclusaoFinanciador} associada ao 
	 * trabalho de conclusão
	 * 
	 * @param idTrabalhoConclusao
	 * @return
	 */
	public List<TrabalhoConclusaoFinanciador> findFinanciadoresByTrabalhoConclusao(long idTrabalhoConclusao){
		
		
		
		String hql = " SELECT tcf, ir FROM TrabalhoConclusaoFinanciador tcf, IdentificadorRegistrado ir " +
					 " JOIN tcf.programaFinanciador progFinanciador " +
					 " JOIN progFinanciador.financiador f " +
					 " WHERE tcf.trabalhoConclusao.id = :idTrabalhoConclusao " +
					 //" AND (f.dhFim is null or trunc(f.dhFim) >= trunc(sysdate) ) " +
					 " AND ir.pessoa.id = f.papelPessoa.pessoa.id " +
					 " AND ir.tipoIdentificadorRegistrado.id IN " + 
					 SQLUtil.gerarStringIn(TipoIdentificadorRegistrado.CNPJ, 
											  TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL,
											  TipoIdentificadorRegistrado.CPF,
											  TipoIdentificadorRegistrado.PASSAPORTE);
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idTrabalhoConclusao", idTrabalhoConclusao);
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		List<TrabalhoConclusaoFinanciador> financiadores = new ArrayList<TrabalhoConclusaoFinanciador>();
 		
		for(Object[] obj: result){
			
			int i = 0;
			
			TrabalhoConclusaoFinanciador tcf = (TrabalhoConclusaoFinanciador) obj[i++];
			IdentificadorRegistrado ir = (IdentificadorRegistrado) obj[i++];
			tcf.getProgramaFinanciador().getFinanciador().getPapelPessoa().getPessoa().setIdentificadorRegistrado(ir);
			
			financiadores.add(tcf);
			
		}
		
		return financiadores;
	}
	
	/**
	 * Responsável por retornar uma coleção de {@link TrabalhoConclusaoFinanciador} associada ao 
	 * {@link TrabalhoConclusao}
	 * 
	 * @param idTrabalhoConclusao
	 * @return
	 */
	public HashMap<Long, List<TrabalhoConclusaoFinanciador>> findByTrabalhosConclusao(List<TrabalhoConclusao> trabalhos){
		
		String hql = 	" SELECT trabalhoConclusao.id, " +
						" ir.numeroIdentificadorRegistrado, ir.tipoIdentificadorRegistrado.id, " +
						" tcf.qtMeses, pessoaFinanciador.nmPessoa " +
						
						" FROM TrabalhoConclusaoFinanciador tcf, IdentificadorRegistrado ir " +
						" JOIN tcf.trabalhoConclusao trabalhoConclusao " +
						" JOIN tcf.programaFinanciador progFinanciador " +
						" JOIN progFinanciador.financiador f " +
						" JOIN f.papelPessoa papelPessoa " +
						" JOIN papelPessoa.pessoa pessoaFinanciador " +
						
						" WHERE " + SQLUtil.gerarStringInPersistDB("trabalhoConclusao.id", trabalhos) +
						" AND ir.pessoa.id = pessoaFinanciador.id " +
						" AND ir.tipoIdentificadorRegistrado.id IN ("+TipoIdentificadorRegistrado.CNPJ+","+TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL+") ";
		
		Query q = getEntityManager().createQuery(hql);
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		HashMap<Long, List<TrabalhoConclusaoFinanciador>> mapa = new HashMap<Long, List<TrabalhoConclusaoFinanciador>>();
 		
		for(Object[] obj: result){
			
			int i = 0;
			
			TrabalhoConclusaoFinanciador tcf = new TrabalhoConclusaoFinanciador();
			tcf.setTrabalhoConclusao(new TrabalhoConclusao());
			tcf.setProgramaFinanciador(new ProgramaFinanciador());
			tcf.getProgramaFinanciador().getFinanciador().getPessoa().setIdentificadorRegistrado(new IdentificadorRegistrado());
			tcf.getProgramaFinanciador().getFinanciador().getPessoa().getIdentificadorRegistrado().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado());

			tcf.getTrabalhoConclusao().setId((Long)obj[i++]);
			tcf.getProgramaFinanciador().getFinanciador().getPessoa().getIdentificadorRegistrado().setNumeroIdentificadorRegistrado((String)obj[i++]);
			tcf.getProgramaFinanciador().getFinanciador().getPessoa().getIdentificadorRegistrado().getTipoIdentificadorRegistrado().setId((Long)obj[i++]);
			tcf.setQtMeses((Long)obj[i++]);
			tcf.getProgramaFinanciador().getFinanciador().getPessoa().setNmPessoa((String)obj[i++]);
			
			if(!mapa.containsKey(tcf.getTrabalhoConclusao().getId()))
				mapa.put(tcf.getTrabalhoConclusao().getId(), new ArrayList<TrabalhoConclusaoFinanciador>());

			mapa.get(tcf.getTrabalhoConclusao().getId()).add(tcf);
		}
		
		return mapa;
	}
	
	

	public List<TrabalhoConclusaoFinanciador> findByTrabalhoConclusao(Long idTrabalho){
		
		String hql = 	" SELECT tcf.id " +						
						" FROM TrabalhoConclusaoFinanciador tcf " +
						" JOIN tcf.trabalhoConclusao trabalhoConclusao " +						
						" WHERE trabalhoConclusao.id = :idTrabalho ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idTrabalho", idTrabalho);

		List<TrabalhoConclusaoFinanciador> trabalhosFinanciados = new ArrayList<TrabalhoConclusaoFinanciador>();
		
		@SuppressWarnings("unchecked")
		List<Long> lista = q.getResultList();
		
		for(Long obj : lista){						
			TrabalhoConclusaoFinanciador tcf = new TrabalhoConclusaoFinanciador();						
			tcf.setId(obj);
			trabalhosFinanciados.add(tcf);
		}
		
		return trabalhosFinanciados;
	}
	
	 
}
