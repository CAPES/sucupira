package br.gov.capes.sucupira.qualis.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.qualis.dominio.ComissaoClientelaQualis;
import br.gov.capes.sucupira.qualis.dominio.ConsultorSubtipoProducao;

/**
 * Responsável realizar as consultas que diz respeito aos consultores envolvidos em clientelas qualis.
 *
 * @author Alysson Rodrigues
 *
 */
public class ConsultorSubtipoProducaoDao extends GenericDao{
	
	/**
	 * Recupera a comissão de consultores e os subtipos avaliados de acordo com o evento e área de avaliação.
	 * 
	 * @param idEvento
	 * @param idArea
	 * @return
	 */
	public List<ConsultorSubtipoProducao> findByEventoArea(long idEvento, long idArea, PaginacaoListagem paginacao){
		String select = "SELECT  pessoa.id_pessoa AS idPessoa, consultorSubtipo.id_consultor_subtipo_producao, subtipo.ID_TP_SUBTP_PRODUCAO, subtipo.NM_TP_SUBTP_PRODUCAO as subtipo, consultor.id_comissao_clientela_qualis, rel.id_relacionamento, " +
				" pessoa.nm_pessoa AS nomePessoa, " +
				"pessoaIes.id_pessoa AS idIes, pessoaIes.nm_pessoa AS nomeIes, " +
				"ies.sg_instituicao_ensino, consultor.in_acesso " ;
		
		String from = " FROM ppg_qualis.consultor_subtipo_producao consultorSubtipo " +
				" JOIN ppg_online.TP_SUBTP_PRODUCAO subtipo " +
				"   ON consultorSubtipo.id_tp_subtp_producao = subtipo.ID_TP_SUBTP_PRODUCAO " +
				" JOIN ppg_qualis.comissao_clientela_qualis consultor " +
				"   ON consultorSubtipo.id_comissao_clientela_qualis = consultor.id_comissao_clientela_qualis " +
				"JOIN ppg_qualis.clientela_qualis clientela " +
				"	ON consultor.id_clientela_qualis = clientela.id_clientela_qualis " +
				"JOIN corporativo.relacionamento_pessoa rel " +
				"	ON rel.id_relacionamento = consultor.id_relacionamento " +
				"JOIN corporativo.papel_pessoa subPapel " +
				"	ON subPapel.id_papel_pessoa = rel.id_sub_papel " +
				"JOIN corporativo.pessoa pessoa " +
				"	ON pessoa.id_pessoa = subPapel.id_pessoa " +
				"JOIN corporativo.papel_pessoa superPapel " +
				"	ON superPapel.id_papel_pessoa = rel.id_super_papel " +
				"JOIN corporativo.pessoa pessoaIes " +
				"	ON pessoaIes.id_pessoa = superPapel.id_pessoa " +
				"JOIN corporativo.instituicao_ensino ies " +
				"	ON ies.id_instituicao_ensino = pessoaIes.id_pessoa " +
				"WHERE clientela.id_evento_classificacao = :idEvento " +
				"AND clientela.id_area_avaliacao = :idArea " +
				"ORDER BY pessoa.nm_pessoa, subtipo.NM_TP_SUBTP_PRODUCAO ASC";
		
		Query q = getEntityManager().createNativeQuery(select + from);
		q.setParameter("idEvento", idEvento);
		q.setParameter("idArea", idArea);
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(distinct pessoa.idPessoa) " + from);
			count.setParameter("idEvento", idEvento);
			count.setParameter("idArea", idArea);
			
			paginacao.setTotalRegistros(((BigDecimal)count.getSingleResult()).intValue());
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());			
		}
		
		List<ConsultorSubtipoProducao> consultoresSubtipo = new ArrayList<ConsultorSubtipoProducao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		long pessoa = 0;
		
		String subtipo = "";
		
		for(Object[] obj : lista){
			int i = 0;
			
			ConsultorSubtipoProducao consultorSubtipo = new ConsultorSubtipoProducao();
			consultorSubtipo.inicializaDados();
			consultorSubtipo.getConsultor().inicializaDados();
			consultorSubtipo.getConsultor().getRelacionamento().inicializarDados();
			consultorSubtipo.getConsultor().getRelacionamento().getSubPapel().setPessoa(new PessoaFisica());
			consultorSubtipo.getConsultor().getRelacionamento().getSuperPapel().setPessoa(new InstituicaoEnsino());
			
			consultorSubtipo.getConsultor().getRelacionamento().getSubPapel().getPessoa().setId(((BigDecimal) obj[i++]).longValue());
			
			if(pessoa == consultorSubtipo.getConsultor().getRelacionamento().getSubPapel().getPessoa().getId()){
				
				consultorSubtipo.setId(((BigDecimal) obj[i++]).longValue());
				consultorSubtipo.getSubtipoProducao().setId(((BigDecimal) obj[i++]).longValue());
				consultorSubtipo.getSubtipoProducao().setNome(((String) obj[i++]));
				consultorSubtipo.getConsultor().setId(((BigDecimal) obj[i++]).longValue());
				consultorSubtipo.getConsultor().getRelacionamento().setId(((BigDecimal) obj[i++]).longValue());
				consultorSubtipo.getConsultor().getRelacionamento().getSubPapel().getPessoa().setNmPessoa((String) obj[i++]);
				consultorSubtipo.getConsultor().getRelacionamento().getSuperPapel().getPessoa().setId(((BigDecimal) obj[i++]).longValue());
				consultorSubtipo.getConsultor().getRelacionamento().getSuperPapel().getPessoa().setNmPessoa((String) obj[i++]);
				((InstituicaoEnsino)consultorSubtipo.getConsultor().getRelacionamento().getSuperPapel().getPessoa()).setSgInstituicaoEnsino((String) obj[i++]);
				consultorSubtipo.getConsultor().setAcesso(Boolean.parseBoolean(((BigDecimal) obj[i++]).toString()));

				consultorSubtipo.setSubtipo(subtipo + ", " + consultorSubtipo.getSubtipoProducao().getNome());
				
				subtipo = consultorSubtipo.getSubtipo();
				
			}else{
				
				consultorSubtipo.setId(((BigDecimal) obj[i++]).longValue());
				consultorSubtipo.getSubtipoProducao().setId(((BigDecimal) obj[i++]).longValue());
				consultorSubtipo.getSubtipoProducao().setNome(((String) obj[i++]));
				consultorSubtipo.getConsultor().setId(((BigDecimal) obj[i++]).longValue());
				consultorSubtipo.getConsultor().getRelacionamento().setId(((BigDecimal) obj[i++]).longValue());
				consultorSubtipo.getConsultor().getRelacionamento().getSubPapel().getPessoa().setNmPessoa((String) obj[i++]);
				consultorSubtipo.getConsultor().getRelacionamento().getSuperPapel().getPessoa().setId(((BigDecimal) obj[i++]).longValue());
				consultorSubtipo.getConsultor().getRelacionamento().getSuperPapel().getPessoa().setNmPessoa((String) obj[i++]);
				((InstituicaoEnsino)consultorSubtipo.getConsultor().getRelacionamento().getSuperPapel().getPessoa()).setSgInstituicaoEnsino((String) obj[i++]);
				consultorSubtipo.getConsultor().setAcesso(Boolean.parseBoolean(((BigDecimal) obj[i++]).toString()));
				
				consultorSubtipo.setSubtipo(consultorSubtipo.getSubtipoProducao().getNome());
				
				subtipo = consultorSubtipo.getSubtipo();
				
				consultoresSubtipo.add(consultorSubtipo);
			}
			
			pessoa = consultorSubtipo.getConsultor().getRelacionamento().getSubPapel().getPessoa().getId();
			
			for (ConsultorSubtipoProducao con : consultoresSubtipo){
				if (con.getConsultor().getRelacionamento().getSubPapel().getPessoa().getId() == consultorSubtipo.getConsultor().getRelacionamento().getSubPapel().getPessoa().getId()){
					consultoresSubtipo.set(consultoresSubtipo.indexOf(con), consultorSubtipo);
				}
			}
			
		}
		
		return consultoresSubtipo;
	}
	
	/**
	 * 
	 * @param idClientela
	 * @return
	 */
	public List<ConsultorSubtipoProducao> findIdsByClientela(long idClientela){
		String sql = "SELECT DISTINCT consultorSubtipo.id_consultor_subtipo_producao " +
				"FROM ppg_qualis.clientela_qualis clientela " +
				"JOIN ppg_qualis.comissao_clientela_qualis consultor " +
				"	ON clientela.id_clientela_qualis = consultor.id_clientela_qualis " +
				"JOIN ppg_qualis.consultor_subtipo_producao consultorSubtipo " +
				"	ON consultor.id_comissao_clientela_qualis = consultorSubtipo.id_comissao_clientela_qualis " +
				"WHERE consultor.id_clientela_qualis = :idClientela";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idClientela", idClientela);
		
		List<ConsultorSubtipoProducao> consultoresSubtipoProducao = new ArrayList<ConsultorSubtipoProducao>();
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		for(Object obj : lista){
			ConsultorSubtipoProducao c = new ConsultorSubtipoProducao();
			
			c.setId(parseLong(obj));
			
			consultoresSubtipoProducao.add(c);
		}
		
		return consultoresSubtipoProducao;
	}
	
	/**
	 * 
	 * @param idClientela
	 * @return
	 */
	public List<ConsultorSubtipoProducao> findByClientela(long idClientela){
		String sql = "SELECT DISTINCT consultorSubtipo.id_consultor_subtipo_producao, consultorSubtipo.id_comissao_clientela_qualis " +
				"FROM ppg_qualis.clientela_qualis clientela " +
				"JOIN ppg_qualis.comissao_clientela_qualis consultor " +
				"	ON clientela.id_clientela_qualis = consultor.id_clientela_qualis " +
				"JOIN ppg_qualis.consultor_subtipo_producao consultorSubtipo " +
				"	ON consultor.id_comissao_clientela_qualis = consultorSubtipo.id_comissao_clientela_qualis " +
				"WHERE consultor.id_clientela_qualis = :idClientela";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idClientela", idClientela);
		
		List<ConsultorSubtipoProducao> consultoresSubtipoProducao = new ArrayList<ConsultorSubtipoProducao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj : lista){
			int i = 0;
			
			ConsultorSubtipoProducao c = new ConsultorSubtipoProducao();
			
			c.setId(parseLong(obj[i++]));
			c.setConsultor(new ComissaoClientelaQualis());
			c.getConsultor().setId(parseLong(obj[i++]));
			
			consultoresSubtipoProducao.add(c);
		}
		
		return consultoresSubtipoProducao;
	}
}