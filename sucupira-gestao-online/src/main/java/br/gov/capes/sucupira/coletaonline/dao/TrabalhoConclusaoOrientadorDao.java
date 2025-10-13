package br.gov.capes.sucupira.coletaonline.dao;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoOrientador;

/**
 * DAO responsável pelas consultas referentes ao trabalho de conclusão com o orientador
 * 
 * @author Thiago Adelino
 *
 */
public class TrabalhoConclusaoOrientadorDao extends GenericDao {
	

	/**
	 * Retorna uma relação de {@link TrabalhoConclusaoOrientador} associado à um relacionamento e 
	 * um trabalho de conclusão
	 * 
	 * @param idTrabalhoConclusao
	 * @param idRelacionamentoPessoa
	 * @return
	 */
	public TrabalhoConclusaoOrientador findByTrabalhoConclusaoRelacionamento(long idTrabalhoConclusao, long idRelacionamentoPessoa){
		
		String hql = " SELECT tco " +
					 " FROM TrabalhoConclusaoOrientador tco " +
					 " WHERE tco.trabalhoConclusao.id = :idTrabalhoConclusao ";
		if(!isEmpty(idRelacionamentoPessoa)){
			hql+= " AND tco.relacionamentoPessoa.id = :idRelacionamentoPessoa ";
		}
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idTrabalhoConclusao", idTrabalhoConclusao);
		
		if(!isEmpty(idRelacionamentoPessoa)){
			q.setParameter("idRelacionamentoPessoa", idRelacionamentoPessoa);
		}
		
		@SuppressWarnings("unchecked")
		List<TrabalhoConclusaoOrientador> resultados = q.getResultList(); 
		
		if(!isEmpty(resultados))
			return resultados.get(0);
		else
			return null;
	}
	
	/**
	 * Retorna o nome do orientador baseado no {@link TrabalhoConclusaoOrientador}
	 * 
	 * @param idTrabalhoConclusao
	 * @return
	 */
	public TrabalhoConclusaoOrientador findByTrabalhoConclusao(long idTrabalhoConclusao){
		
		String hql = 	" SELECT tco.id, tco.trabalhoConclusao.id, tco.relacionamentoPessoa.id, " +
						" orientacao.id, orientacao.relacionamentoOrientador.id, pessoa.nmPessoa," +
						" discente.id, discente.grauAcademico.id " +
						" FROM TrabalhoConclusaoOrientador tco " +
						" JOIN tco.orientacao orientacao " +
						" JOIN orientacao.discente discente " +
						" JOIN orientacao.relacionamentoOrientador relacionamentoOrientador " +
						" JOIN relacionamentoOrientador.subPapel subPapel " +
						" JOIN subPapel.pessoa pessoa " +
						" JOIN tco.trabalhoConclusao trabalhoConclusao " +
						" WHERE trabalhoConclusao.id = :idTrabalhoConclusao ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idTrabalhoConclusao", idTrabalhoConclusao);
		q.setMaxResults(1);

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			TrabalhoConclusaoOrientador tco = new TrabalhoConclusaoOrientador();
			tco.setOrientacao(new Orientacao());
			tco.setTrabalhoConclusao(new TrabalhoConclusao());
			tco.getOrientacao().getRelacionamentoOrientador().setSubPapel(new PapelPessoa());
			tco.getOrientacao().getRelacionamentoOrientador().getSubPapel().setPessoa(new PessoaFisica());
			
			tco.setId((Long)obj[i++]);
			tco.getTrabalhoConclusao().setId((Long)obj[i++]);
			tco.setRelacionamentoPessoa(new RelacionamentoPessoa((Long)obj[i++]));

			tco.getOrientacao().setId((Long)obj[i++]);
			tco.getOrientacao().getRelacionamentoOrientador().setId((Long)obj[i++]);;
			
			tco.getOrientacao().getPessoaOrientador().setNmPessoa((String)obj[i++]);
			
			tco.getOrientacao().setDiscente(new Discente((Long)obj[i++]));
			tco.getOrientacao().getDiscente().setGrauAcademico(new GrauAcademico());
			tco.getOrientacao().getDiscente().getGrauAcademico().setId((Long)obj[i++]);
			
			return tco;
		}
		
		return null;
	}
	
	
	/**
	 * Retorna os {@link TrabalhoConclusaoOrientador} baseado no relacionamento pessoa do autor
	 * 
	 * @param idRelacionamento
	 * @return
	 */
	public TrabalhoConclusaoOrientador findByDiscente(long idDiscente){
		
		String hql = 	" SELECT DISTINCT tco.id, trabalhoConclusao.id, producao.nome, producao.dataProducao, " +
						" subtipo.nome, orientacao.id, orientacao.inPrincipal, discente.id, relAutor.id, relOrientador.id " +
						
						" FROM TrabalhoConclusaoOrientador tco " +
						" JOIN tco.trabalhoConclusao trabalhoConclusao " +
						" JOIN trabalhoConclusao.producao producao " +
						" JOIN producao.subtipo subtipo " +
						" JOIN tco.orientacao orientacao " +
						" JOIN orientacao.discente discente " +
						" JOIN orientacao.relacionamentoOrientador relOrientador " +
						" JOIN tco.relacionamentoPessoa relAutor " +
						" WHERE discente.id = :idDiscente " +
						" AND producao.dataExclusao IS NULL ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idDiscente", idDiscente);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			TrabalhoConclusaoOrientador t = new TrabalhoConclusaoOrientador();
			t.setTrabalhoConclusao(new TrabalhoConclusao());
			t.getTrabalhoConclusao().setProducao(new Producao());
			t.setOrientacao(new Orientacao());
			t.getOrientacao().setDiscente(new Discente());
			t.getOrientacao().getDiscente().setRelacionamentoPessoa(new RelacionamentoPessoa());
			
			t.setId((Long)obj[i++]);
			t.getTrabalhoConclusao().setId((Long)obj[i++]);
			t.getTrabalhoConclusao().getProducao().setNome((String)obj[i++]);
			t.getTrabalhoConclusao().getProducao().setDataProducao((Date)obj[i++]);
			t.getTrabalhoConclusao().getProducao().getSubtipo().setNome((String)obj[i++]);
			t.getOrientacao().setId((Long)obj[i++]);
			t.getOrientacao().setInPrincipal((Boolean)obj[i++]);
			t.getOrientacao().getDiscente().setId((Long)obj[i++]);
			t.getOrientacao().setRelacionamentoDiscente(new RelacionamentoPessoa(parseLong(obj[i++])));
			t.getOrientacao().setRelacionamentoOrientador(new RelacionamentoPessoa(parseLong(obj[i++])));
			
			return t;
		}
		
		return null;
	}
	
	/**
	 * retorna as Orientações de trabalho de conclusão, baseado no relacionamento e no programa
	 * @param idRelacionamento
	 * @param idPrograma
	 * @return
	 */
	public List<TrabalhoConclusaoOrientador> findByRelacionamentoPrograma(long idRelacionamento, long idPrograma){
		
		String hql = 	" SELECT DISTINCT tco.id, tco.inPrincipal, " +
						" tco.trabalhoConclusao.id, tco.relacionamentoPessoa.id, " +
						" tco.orientacao.id " +
						
						" FROM TrabalhoConclusaoOrientador tco " +
						" JOIN tco.trabalhoConclusao trabalhoConclusao " +
						" JOIN trabalhoConclusao.producao producao " +
						
						" WHERE producao.programa.id = :idPrograma " +
						" AND tco.relacionamentoPessoa.id = :idRelacionamento ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idRelacionamento", idRelacionamento);
		q.setParameter("idPrograma", idPrograma);
		
		List<TrabalhoConclusaoOrientador> orientacoes = new ArrayList<TrabalhoConclusaoOrientador>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			TrabalhoConclusaoOrientador tco = new TrabalhoConclusaoOrientador();
			tco.setId((Long)obj[i++]);
			tco.setInPrincipal((Boolean)obj[i++]);
			tco.setTrabalhoConclusao(new TrabalhoConclusao());
			tco.getTrabalhoConclusao().setId((Long)obj[i++]);
			tco.setRelacionamentoPessoa(new RelacionamentoPessoa((Long)obj[i++]));
			tco.setOrientacao(new Orientacao((Long)obj[i++]));
			
			orientacoes.add(tco);
		}
		
		return orientacoes;
	}
	
	/**
	 * Retorna os {@link TrabalhoConclusaoOrientador} baseado no relacionamento pessoa do 
	 * autor e no programa
	 * 
	 * @param idRelacionamento
	 * @return
	 */
	public List<TrabalhoConclusaoOrientador> findByidRelacionamentoOrientadorPrograma(long idRelacionamentoOrientador, long idPrograma, int ano, long idTrabalho){
		
		String hql = 	" SELECT DISTINCT tco.id, trabalhoConclusao.id, producao.nome, producao.dataProducao, " +
						" subtipo.nome, orientacao.id, pessoaDiscente.nmPessoa " +
						
						" FROM TrabalhoConclusaoOrientador tco " +
						" JOIN tco.trabalhoConclusao trabalhoConclusao " +
						" JOIN trabalhoConclusao.producao producao " +
						" JOIN producao.subtipo subtipo " +
						" JOIN tco.orientacao orientacao " +
						" JOIN orientacao.discente discente " +
						" JOIN discente.associacaoIesDiscenteAtual.relacionamento relDiscente " +
						" JOIN relDiscente.subPapel papelDiscente " +
						" JOIN papelDiscente.pessoa pessoaDiscente " +
						" JOIN orientacao.relacionamentoOrientador relOrientador " +
						" JOIN producao.programa prog " +
						" WHERE producao.dataExclusao IS NULL " +
						"  ";
		
		if (idTrabalho > 0) {
			hql +=	" AND trabalhoConclusao.id = :idTrabalho ";
		}
		
		if (idRelacionamentoOrientador > 0) {
			hql +=	" AND relOrientador.id = :idRelacionamentoOrientador ";
		}
		
		if (ano > 0) {
			hql +=	" AND EXTRACT(YEAR FROM producao.dataProducao) = :ano  ";
		}
		
		if (idPrograma > 0) {
			hql += " AND prog.id = :idPrograma";
		}
		
		Query q = getEntityManager().createQuery(hql);
		
		if (idTrabalho > 0) {
			q.setParameter("idTrabalho", idTrabalho);
		}
		
		if(idRelacionamentoOrientador > 0)	{	
			q.setParameter("idRelacionamentoOrientador", idRelacionamentoOrientador);
		}
		if (ano > 0) {
			q.setParameter("ano", ano);
		}
		if (idPrograma > 0) {
			q.setParameter("idPrograma", idPrograma);			
		}
		
		List<TrabalhoConclusaoOrientador> resultado = new ArrayList<TrabalhoConclusaoOrientador>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			TrabalhoConclusaoOrientador t = new TrabalhoConclusaoOrientador();
			t.setTrabalhoConclusao(new TrabalhoConclusao());
			t.getTrabalhoConclusao().setProducao(new Producao());
			t.setOrientacao(new Orientacao());
			t.getOrientacao().setDiscente(new Discente());
//			t.getOrientacao().getDiscente().setRelacionamentoPessoa(new RelacionamentoPessoa());
			
			t.setId((Long)obj[i++]);
			t.getTrabalhoConclusao().setId((Long)obj[i++]);
			t.getTrabalhoConclusao().getProducao().setNome((String)obj[i++]);
			t.getTrabalhoConclusao().getProducao().setDataProducao((Date)obj[i++]);
			t.getTrabalhoConclusao().getProducao().getSubtipo().setNome((String)obj[i++]);
			t.getOrientacao().setId((Long)obj[i++]);
			t.getOrientacao().getDiscente().setPessoa(new PessoaFisica());
			t.getOrientacao().getDiscente().getPessoa().setNmPessoa((String) obj[i++]);
			
			resultado.add(t);
		}
		
		return resultado;
	}
}
