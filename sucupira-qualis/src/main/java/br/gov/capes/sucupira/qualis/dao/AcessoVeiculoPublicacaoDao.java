package br.gov.capes.sucupira.qualis.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.qualis.dominio.AcessoVeiculoPublicacao;
import br.gov.capes.sucupira.qualis.dominio.ClassificacaoVeiculo;
import br.gov.capes.sucupira.qualis.dominio.Estrato;
import br.gov.capes.sucupira.qualis.dominio.IdentificadorVeiculo;
import br.gov.capes.sucupira.qualis.dominio.VeiculoPublicacao;

/**
 * Responsável realizar as consultas que diz respeito aos eventos de classificação.
 *
 * @author Thalisson Muriel
 *
 */
public class AcessoVeiculoPublicacaoDao extends QualisDao{
	
	/**
	 *  Responsável por recuperar as permissões de acesso aos veículos de publicação de acordo com o evento.
	 *  
	 * @param idEvento
	 * @return
	 */
	public List<AcessoVeiculoPublicacao> findByEvento(long idEvento, Long idArea){
		String sql = "SELECT /*+PARALLEL(optimizer_index_caching,20)*/ a.id_acesso_veiculo_publicacao, a.in_acesso_coordenador, a.in_acesso_comissao, " +
				"fase.id_fase_evento_area, area.id_area_avaliacao, area.nm_area_avaliacao, pessoa.id_pessoa, " +
				"pessoa.nm_pessoa, evento.id_evento_classificacao, evento.nm_evento_classificacao, " +
				"v.id_veiculo_publicacao, v.ds_titulo_padronizado, i.id_identificador_veiculo, i.cd_identificador_veiculo " +
				"FROM ppg_qualis.acesso_veiculo_publicacao a " +
				"JOIN ppg_qualis.fase_evento_area fase " +
				"	ON fase.id_fase_evento_area = a.id_evento_area_avaliacao " +
				"		AND fase.id_evento_classificacao = :idEvento " +
				"		AND fase.id_area_avaliacao = :idArea " +
				"JOIN ppg_qualis.evento_classificacao evento " +
				"	ON fase.id_evento_classificacao = evento.id_evento_classificacao " +
				"JOIN corporativo.area_avaliacao area " +
				"	ON fase.id_area_avaliacao = area.id_area_avaliacao " +
				"JOIN corporativo.pessoa pessoa " +
				"	ON area.id_pessoa_coordenador = pessoa.id_pessoa " +
				"JOIN ppg_qualis.veiculo_publicacao v " +
				"	ON a.id_veiculo_publicacao = v.id_veiculo_publicacao " +
				"LEFT JOIN ppg_qualis.identificador_veiculo i " +
				"	ON v.id_identificador_veiculo = i.id_identificador_veiculo " +
				"WHERE v.id_tp_subtp_producao = :idSubTipo ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idEvento", idEvento);
		q.setParameter("idArea", idArea);
		q.setParameter("idSubTipo", SubtipoProducao.ARTIGO_EM_PERIODICO);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<AcessoVeiculoPublicacao> acessos = new ArrayList<AcessoVeiculoPublicacao>();
		
		for(int i = 0; i < lista.size(); i++){
			AcessoVeiculoPublicacao a = new AcessoVeiculoPublicacao();
			a.inicializaDados();
			a.getEventoArea().inicializaDados();
			a.getEventoArea().getArea().setCoordenador(new PessoaFisica());
			a.setVeiculo(new VeiculoPublicacao());
			a.getVeiculo().setIdentificador(new IdentificadorVeiculo());
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			a.setId((Long)parseLong(obj[j++]));
			a.setAcessoCoordenador(parseBoolean(obj[j++]));
			a.setAcessoComissao(parseBoolean(obj[j++]));
			a.getEventoArea().setId(parseLong(obj[j++]));
			a.getEventoArea().getArea().setId(parseLong(obj[j++]));
			a.getEventoArea().getArea().setNome(parseString(obj[j++]));
			a.getEventoArea().getArea().getCoordenador().setId(parseLong(obj[j++]));
			a.getEventoArea().getArea().getCoordenador().setNmPessoa(parseString(obj[j++]));
			a.getEventoArea().getEvento().setId(parseLong(obj[j++]));
			a.getEventoArea().getEvento().setNome(parseString(obj[j++]));
			a.getVeiculo().setId(parseLong(obj[j++]));
			a.getVeiculo().setTitulo(parseString(obj[j++]));
			a.getVeiculo().getIdentificador().setId(parseLong(obj[j++]));
			a.getVeiculo().getIdentificador().setCodigo(parseString(obj[j++]));
			
			acessos.add(a);
		}
		
		return acessos;
	}
	
	public boolean existeAcessoCoordenador(long idFaseEventoArea){
		String sql = "SELECT COUNT(acesso.id_acesso_veiculo_publicacao) " +
				"FROM ppg_qualis.acesso_veiculo_publicacao acesso " +
				"JOIN ppg_qualis.fase_evento_area fase " +
				"	ON acesso.id_evento_area_avaliacao = fase.id_fase_evento_area " +
				"WHERE acesso.in_acesso_coordenador = :acessoCoordenador " +
				"AND fase.id_fase_evento_area = :idFaseEventoArea";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("acessoCoordenador", Boolean.TRUE);
		q.setParameter("idFaseEventoArea", idFaseEventoArea);
		
		Long qtdAcessos = parseLong(q.getSingleResult());
		
		return qtdAcessos > 0;
	}
	
	/**
	 * Verifica se existe algum acesso liberado no evento.
	 * 
	 * @param idEvento
	 * @return
	 */
	public boolean existeAcessoByEventolong(long idEvento){
		try {
			String hql = " SELECT COUNT(acesso.id) " +
						 " FROM AcessoVeiculoPublicacao acesso " +
						 " JOIN acesso.eventoArea fase " +
						 " JOIN fase.evento evento " +
						 " WHERE evento.id = :idEvento ";
						
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idEvento", idEvento);
			
			Long acessos = (Long)q.getSingleResult();
			
			return acessos > 0;
		} catch (NoResultException e) {
			return false;
		}
	}
	
	/**
	 * Recupera os veículos de acordo com a área de avaliação e evento de classificação.
	 * 
	 * @param idArea
	 * @param idEvento
	 * @return
	 */
	public List<VeiculoPublicacao> findComAcessoByFaseEventoArea(long idArea, long idEvento){
		String select = "SELECT v.id_veiculo_publicacao, v.ds_titulo_padronizado, " +
				"i.id_identificador_veiculo, i.cd_identificador_veiculo, " +
				"iL.id_identificador_veiculo AS idIssnL, iL.cd_identificador_veiculo AS issnL, " +
				"subtipoProducao.id_tp_subtp_producao, subtipoProducao.nm_tp_subtp_producao, " +
				"c.id_classificacao_veiculo, estrato.id_estrato, estrato.sg_estrato ";
		
		String sql = "FROM (" +
				"	SELECT acesso.id_veiculo_publicacao AS id_veiculo_publicacao " +
		        "	FROM ppg_qualis.acesso_veiculo_publicacao acesso " +
		        "	JOIN ppg_qualis.fase_evento_area fase " +
		        "		ON acesso.id_evento_area_avaliacao = fase.id_fase_evento_area " +
		        "	WHERE acesso.in_acesso_coordenador = :acessoCoordenador " +
		        "	AND fase.id_area_avaliacao = :idArea " +
		        "	AND fase.id_evento_classificacao = :idEvento " +
				") veiculos " +
				"JOIN ppg_qualis.veiculo_publicacao v " +
				"	ON veiculos.id_veiculo_publicacao = v.id_veiculo_publicacao " +
				"LEFT JOIN ppg_qualis.identificador_veiculo i " +
				"	ON v.id_identificador_veiculo = i.id_identificador_veiculo " +
				"LEFT JOIN ppg_qualis.identificador_veiculo iL " +
				"	ON v.id_identificador_veiculo_l = iL.id_identificador_veiculo " +
				"JOIN ppg_online.tp_subtp_producao subtipoProducao " +
				"	ON v.id_tp_subtp_producao = subtipoProducao.id_tp_subtp_producao " +
				"LEFT JOIN (" + getUltimasClassificacoes(idArea) + ") ultimasClassificacao " +
				"	ON veiculos.id_veiculo_publicacao = ultimasClassificacao.id_veiculo_publicacao " +
				"LEFT JOIN ppg_qualis.classificacao_veiculo c " +
				"	ON c.id_classificacao_veiculo = ultimasClassificacao.id_classificacao_veiculo " +
				"		AND veiculos.id_veiculo_publicacao = ultimasClassificacao.id_veiculo_publicacao " +
				"LEFT JOIN ppg_qualis.estrato estrato " +
				"	ON c.id_estrato = estrato.id_estrato " +
				"ORDER BY v.ds_titulo_padronizado";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		q.setParameter("acessoCoordenador", Boolean.TRUE);
		q.setParameter("idArea", idArea);
		q.setParameter("idEvento", idEvento);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<VeiculoPublicacao> veiculos = new ArrayList<VeiculoPublicacao>();
		
		for(int i = 0; i < lista.size(); i++){
			VeiculoPublicacao v = new VeiculoPublicacao();
			v.setIdentificador(new IdentificadorVeiculo());
			v.setIdentificadorL(new IdentificadorVeiculo());
			v.setSubtipoProducao(new SubtipoProducao());
			v.setUltimaClassificacao(new ClassificacaoVeiculo());
			v.getUltimaClassificacao().setEstrato(new Estrato());
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			v.setId((Long)parseLong(obj[j++]));
			v.setTitulo(parseString(obj[j++]));
			v.getIdentificador().setId(parseLong(obj[j++]));
			v.getIdentificador().setCodigo(parseString(obj[j++]));
			v.getIdentificadorL().setId(parseLong(obj[j++]));
			v.getIdentificadorL().setCodigo(parseString(obj[j++]));
			v.getSubtipoProducao().setId(parseLong(obj[j++]));
			v.getSubtipoProducao().setNome(parseString(obj[j++]));
			v.getUltimaClassificacao().setId(parseLong(obj[j++]));
			v.getUltimaClassificacao().getEstrato().setId(parseLong(obj[j++]));
			v.getUltimaClassificacao().getEstrato().setSigla(parseString(obj[j++]));
			
			veiculos.add(v);
		}
		
		return veiculos;
	}
	
}