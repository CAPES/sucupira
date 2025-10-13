package br.gov.capes.sucupira.qualis.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.qualis.dominio.ClientelaQualis;
import br.gov.capes.sucupira.qualis.dominio.ComissaoClientelaQualis;

/**
 * Responsável realizar as consultas que diz respeito aos consultores envolvidos em clientelas qualis.
 *
 * @author Thalisson Muriel
 *
 */
public class ComissaoClientelaQualisDao extends GenericDao{
	
	/**
	 * Recupera a comissão de consultores de uma determinada clientela qualis.
	 * 
	 * @param idContextoAvaliacao
	 * @return
	 */
	public List<ComissaoClientelaQualis> findByClientela(long idClientela){
		String hql = "SELECT DISTINCT consultor.id, consultor.acessoClientela, consultor.relacionamento.id, sub.id, sub.pessoa.id, consultor.clientela.idEventoSAE " +
				"FROM ComissaoClientelaQualis consultor " +
				"  JOIN consultor.relacionamento rel " +
				"  JOIN rel.subPapel sub " +
				"WHERE consultor.clientela.id = :idClientela ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idClientela", idClientela);
		
		List<ComissaoClientelaQualis> comissao = new ArrayList<ComissaoClientelaQualis>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj : lista){
			int i = 0;
			
			ComissaoClientelaQualis consultor = new ComissaoClientelaQualis();
			consultor.setId(parseLong(obj[i++]));
			consultor.setAcessoClientela(parseBoolean(obj[i++]));
			consultor.setRelacionamento(new RelacionamentoPessoa(parseLong(obj[i++])));
			consultor.getRelacionamento().inicializarDados();
			consultor.getRelacionamento().getSubPapel().setId(parseLong(obj[i++]));
			consultor.getRelacionamento().getSubPapel().setPessoa(new PessoaFisica(parseLong(obj[i++])));
			consultor.setClientela(new ClientelaQualis());
			consultor.getClientela().setIdEventoSAE(parseLong(obj[i++]));
			comissao.add(consultor);
		}
		
		return comissao;
	}
	
	/**
	 * Responsável por recuperar os relacionamento dos consultores.
	 * 
	 * @param comissao
	 * @return
	 */
	public List<RelacionamentoPessoa> findRelacionamentosByComissao(List<ComissaoClientelaQualis> comissao) {
		List<RelacionamentoPessoa> lista = new ArrayList<RelacionamentoPessoa>();
		
		for(ComissaoClientelaQualis consultor : comissao)
			lista.add(consultor.getRelacionamento());
		
		String hql = "SELECT rp " +
				"FROM RelacionamentoPessoa rp " +
				"WHERE " + SQLUtil.gerarStringInPersistDB("rp.id", lista);
		
		Query q = getEntityManager().createQuery(hql);
		
		@SuppressWarnings("unchecked")
		List<RelacionamentoPessoa> relacionamentos = q.getResultList();
		
		return relacionamentos;
	}
	
	/**
	 * Recupera a comissão de consultores de acordo com o evento e área de avaliação.
	 * 
	 * @param idEvento
	 * @param idArea
	 * @return
	 */
	public ArrayList<ComissaoClientelaQualis> findByEventoArea(long idEvento, long idArea, PaginacaoListagem paginacao){
		String select = "SELECT consultor.id_comissao_clientela_qualis, rel.id_relacionamento, " +
				"pessoa.id_pessoa AS idPessoa, pessoa.nm_pessoa AS nomePessoa, " +
				"pessoaIes.id_pessoa AS idIes, pessoaIes.nm_pessoa AS nomeIes, " +
				"ies.sg_instituicao_ensino, consultor.in_acesso " ;
		
		String from = "FROM ppg_qualis.comissao_clientela_qualis consultor " +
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
				"AND consultor.in_clientela = :true " +
				"ORDER BY pessoa.nm_pessoa ASC";
		
		Query q = getEntityManager().createNativeQuery(select + from);
		q.setParameter("idEvento", idEvento);
		q.setParameter("idArea", idArea);
		q.setParameter("true", Boolean.TRUE);
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(distinct consultor.id_comissao_clientela_qualis) " + from);
			count.setParameter("idEvento", idEvento);
			count.setParameter("idArea", idArea);
			count.setParameter("true", Boolean.TRUE);
			
			paginacao.setTotalRegistros(((BigDecimal)count.getSingleResult()).intValue());
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());			
		}
		
		ArrayList<ComissaoClientelaQualis> comissao = new ArrayList<ComissaoClientelaQualis>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj : lista){
			int i = 0;
			
			ComissaoClientelaQualis consultor = new ComissaoClientelaQualis();
			consultor.inicializaDados();
			consultor.getRelacionamento().inicializarDados();
			consultor.getRelacionamento().getSubPapel().setPessoa(new PessoaFisica());
			consultor.getRelacionamento().getSuperPapel().setPessoa(new InstituicaoEnsino());
			
			consultor.setId(((BigDecimal) obj[i++]).longValue());
			consultor.getRelacionamento().setId(((BigDecimal) obj[i++]).longValue());
			consultor.getRelacionamento().getSubPapel().getPessoa().setId(((BigDecimal) obj[i++]).longValue());
			consultor.getRelacionamento().getSubPapel().getPessoa().setNmPessoa((String) obj[i++]);
			consultor.getRelacionamento().getSuperPapel().getPessoa().setId(((BigDecimal) obj[i++]).longValue());
			consultor.getRelacionamento().getSuperPapel().getPessoa().setNmPessoa((String) obj[i++]);
			((InstituicaoEnsino)consultor.getRelacionamento().getSuperPapel().getPessoa()).setSgInstituicaoEnsino((String) obj[i++]);
			consultor.setAcesso(parseBoolean(obj[i++]));
			
			comissao.add(consultor);
		}
		
		return comissao;
	}
	
	/**
	 * Recupera a comissão de consultores de acordo com os eventos e áreas de avaliação informados.
	 * 
	 * @param idsEvento
	 * @param idsArea
	 * @return
	 */
	public List<ComissaoClientelaQualis> findByEventosAreas(Collection<Long> idsEvento, Collection<Long> idsArea){
		String sql = "SELECT consultor.id_comissao_clientela_qualis " +
				"FROM ppg_qualis.comissao_clientela_qualis consultor " +
				"JOIN ppg_qualis.clientela_qualis clientela " +
				"	ON consultor.id_clientela_qualis = clientela.id_clientela_qualis " +
				"WHERE " + SQLUtil.gerarStringIn("clientela.id_evento_classificacao", idsEvento) +
				"AND " + SQLUtil.gerarStringIn("clientela.id_area_avaliacao", idsArea);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		List<ComissaoClientelaQualis> comissao = new ArrayList<ComissaoClientelaQualis>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for(Object obj : lista){
			ComissaoClientelaQualis consultor = new ComissaoClientelaQualis();
			
			consultor.setId(((BigDecimal) obj).longValue());
			
			comissao.add(consultor);
		}
		
		return comissao;
	}
	
	/**
	 * Verifica se o consultor possui acesso aos veículos de publicação.
	 * 
	 * @param idPessoa
	 * @return
	 */
	public boolean possuiAcessoVeiculoPublicacao(long idPessoa){
		String sql = "SELECT consultor.id_comissao_clientela_qualis " +
				"FROM ppg_qualis.comissao_clientela_qualis consultor " +
				"JOIN ppg_qualis.clientela_qualis clientela " +
				"	ON consultor.id_clientela_qualis = clientela.id_clientela_qualis " +
				"JOIN corporativo.relacionamento_pessoa relPessoa " +
				"	ON consultor.id_relacionamento = relPessoa.id_relacionamento " +
				"JOIN corporativo.papel_pessoa papel " +
				"	ON relPessoa.id_sub_papel = papel.id_papel_pessoa " +
				"JOIN corporativo.pessoa pessoa " +
				"	ON papel.id_pessoa = pessoa.id_pessoa " +
				"WHERE consultor.in_acesso = :possuiAcesso " +
				"AND pessoa.id_pessoa = :idPessoa " +
				"AND (clientela.dh_inicio_clientela >= :dataAtual OR :dataAtual <= clientela.dh_fim_clientela)";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("possuiAcesso", Boolean.TRUE);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("dataAtual", new Date(), TemporalType.DATE);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		return ValidatorUtil.isNotEmpty(lista);
	}
	
	/**
	 * Recupera as área de avaliação que o consultor possui acesso aos veículos de publicação.
	 * 
	 * @param idRelacionamento
	 * @return
	 */
	public List<AreaAvaliacao> findAreasPossuiAcessoVeiculoPublicacao(long idRelacionamento){
		String sql = "SELECT DISTINCT area.id_area_avaliacao, area.nm_area_avaliacao " +
				"FROM ppg_qualis.comissao_clientela_qualis consultor " +
				"JOIN ppg_qualis.clientela_qualis clientela " +
				"	ON consultor.id_clientela_qualis = clientela.id_clientela_qualis " +
				"JOIN corporativo.area_avaliacao area " +
				"	ON clientela.id_area_avaliacao = area.id_area_avaliacao " +
				"WHERE consultor.in_acesso = :possuiAcesso " +
				"AND consultor.id_relacionamento = :idRelacionamento " +
				"AND (clientela.dh_inicio_clientela >= :dataAtual OR :dataAtual <= clientela.dh_fim_clientela)";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("possuiAcesso", Boolean.TRUE);
		q.setParameter("idRelacionamento", idRelacionamento);
		q.setParameter("dataAtual", new Date(), TemporalType.DATE);
		
		List<AreaAvaliacao> areas = new ArrayList<AreaAvaliacao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj : lista){
			AreaAvaliacao area = new AreaAvaliacao();
			int i = 0;
			
			area.setId(((BigDecimal) obj[i++]).longValue());
			area.setNome((String)obj[i++]);
			
			areas.add(area);
		}
		
		return areas;
	}
	
	/**
	 * Recupera um consultor de acordo com um evento e área.
	 * 
	 * @param idPessoa
	 * @param idEvento
	 * @param idArea
	 * @return
	 */
	public ComissaoClientelaQualis findByEventoArea(long idPessoa, long idEvento, long idArea){
		String sql = "SELECT consultor.id_comissao_clientela_qualis, rel.id_relacionamento, " +
				"pessoa.id_pessoa AS idPessoa, pessoa.nm_pessoa AS nomePessoa " +
				"FROM ppg_qualis.comissao_clientela_qualis consultor " +
				"JOIN ppg_qualis.clientela_qualis clientela " +
				"	ON consultor.id_clientela_qualis = clientela.id_clientela_qualis " +
				"JOIN corporativo.relacionamento_pessoa rel " +
				"	ON rel.id_relacionamento = consultor.id_relacionamento " +
				"JOIN corporativo.papel_pessoa subPapel " +
				"	ON subPapel.id_papel_pessoa = rel.id_sub_papel " +
				"JOIN corporativo.pessoa pessoa " +
				"	ON pessoa.id_pessoa = subPapel.id_pessoa " +
				"WHERE pessoa.id_pessoa = :idPessoa " +
				"AND clientela.id_evento_classificacao = :idEvento " +
				"AND clientela.id_area_avaliacao = :idArea " +
				"ORDER BY pessoa.nm_pessoa ASC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idEvento", idEvento);
		q.setParameter("idArea", idArea);
		
		try {
			Object[] obj = (Object[]) q.getSingleResult();
			
			int i = 0;
			
			ComissaoClientelaQualis consultor = new ComissaoClientelaQualis();
			consultor.inicializaDados();
			consultor.getRelacionamento().inicializarDados();
			consultor.getRelacionamento().getSubPapel().setPessoa(new PessoaFisica());
			
			consultor.setId(((BigDecimal) obj[i++]).longValue());
			consultor.getRelacionamento().setId(((BigDecimal) obj[i++]).longValue());
			consultor.getRelacionamento().getSubPapel().getPessoa().setId(((BigDecimal) obj[i++]).longValue());
			consultor.getRelacionamento().getSubPapel().getPessoa().setNmPessoa((String) obj[i++]);

			return consultor;
		} catch (NoResultException e) {
			return null;
		}
	}
	
}