package br.gov.capes.sucupira.qualis.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupira.qualis.dominio.AcessoProducao;
import br.gov.capes.sucupira.qualis.dominio.ClassificacaoProducao;
import br.gov.capes.sucupira.qualis.dominio.ComissaoClientelaQualis;
import br.gov.capes.sucupira.qualis.dominio.ConsultorSubtipoProducao;
import br.gov.capes.sucupira.qualis.dominio.Estrato;
import br.gov.capes.sucupira.qualis.dominio.FaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.SituacaoClassificacaoProducao;
import br.gov.capes.sucupira.qualis.dominio.SituacaoFaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.TipoSituacaoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.TipoSituacaoFaseEventoArea;
/**
 * 
 * @author Alysson Lima
 *
 */
public class ProducaoIntelectualQualisDao extends QualisDao{

	/**
	 * Responsável por recuperar todas as produções.
	 * 
	 * @param idEvento
	 * @param idArea
	 * @param titulo
	 * @param idEstrato
	 * @param idClassificacao
	 * @param paginacao
	 * @return
	 */
	public List<ClassificacaoProducao> findConsultaGeralProducoes(long idEvento, long idArea, Integer anoProducao, String titulo, String estrato, long idClassificacao,  PaginacaoListagem paginacao){
		boolean whereAno = ValidatorUtil.isNotEmpty(anoProducao);
		boolean whereTitulo = ValidatorUtil.isNotEmpty(titulo);
		boolean whereEstrato = ValidatorUtil.isNotEmpty(estrato);
		boolean whereTipo = ValidatorUtil.isNotEmpty(idClassificacao);
		
		StringBuilder select = new StringBuilder(
			" SELECT distinct(classificacao.ID_CLASSIFICACAO_PRODUCAO), producao.NM_PRODUCAO, area.NM_AREA_AVALIACAO, " +
			" coalesce(estrato.SG_ESTRATO, '-') as estrato, tipoSituacao.NM_TP_SIT_FASE_EVENTO_AREA "
		);
		
		StringBuilder from = new StringBuilder(			
			" FROM PPG_QUALIS.CLASSIFICACAO_PRODUCAO classificacao " +
			" INNER JOIN PPG_COLETA.ADD_PRODUCAO_INTELECTUAL producao ON producao.ID_ADD_PRODUCAO_INTELECTUAL = classificacao.ID_ADD_PRODUCAO_INTELECTUAL " +
			" INNER JOIN PPG_QUALIS.FASE_EVENTO_AREA fase ON fase.ID_FASE_EVENTO_AREA = classificacao.ID_EVENTO_AREA_AVALIACAO " +
			" INNER JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = fase.ID_AREA_AVALIACAO " +
			" INNER JOIN PPG_QUALIS.SITUACAO_FASE_EVENTO_AREA situacao ON situacao.ID_SITUACAO_FASE_EVENTO_AREA = fase.ID_SITUACAO_FASE_EVENTO_AREA " +
			" INNER JOIN PPG_QUALIS.TIPO_SITUACAO_FASE_EVENTO_AREA tipoSituacao ON tipoSituacao.ID_TP_SIT_FASE_EVENTO_AREA = situacao.ID_TP_SIT_FASE_EVENTO_AREA " +
			"JOIN ppg_qualis.acesso_producao_intelectual acesso " +
			"	ON fase.id_fase_evento_area = acesso.id_fase_evento_area " +
			"		AND producao.id_add_producao_intelectual = acesso.id_add_producao_intelectual " +
			" LEFT JOIN PPG_QUALIS.ESTRATO estrato ON estrato.ID_ESTRATO = classificacao.ID_ESTRATO " +
			" WHERE fase.ID_EVENTO_CLASSIFICACAO = :idEvento " +
			" AND area.ID_AREA_AVALIACAO = :idArea " +
			"AND acesso.in_acesso_coordenador = :acessoCoordenador "			
		);
		
		if(whereAno)
			from.append(" AND EXTRACT(YEAR FROM producao.DT_PRODUCAO) LIKE :ano ");
		
		if(whereTitulo)
			from.append(" AND UPPER(producao.NM_PRODUCAO) LIKE :titulo ");
		
		if(whereEstrato)
			from.append(" AND UPPER(estrato.SG_ESTRATO) LIKE :estrato ");
		
		if(whereTipo)
			from.append(" AND tipoSituacao.ID_TP_SIT_FASE_EVENTO_AREA = :idTipoSituacao ");
		
		
		from.append(" ORDER BY producao.NM_PRODUCAO ASC ");
		
		Query q = getEntityManager().createNativeQuery(select.toString() + from.toString());
		q.setParameter("idEvento", idEvento);
		q.setParameter("idArea", idArea);
		q.setParameter("acessoCoordenador", Boolean.TRUE);
		
		if(whereAno)
			q.setParameter("ano", anoProducao);
		
		if(whereTitulo)
			q.setParameter("titulo", "%"+titulo.toUpperCase()+"%");
		
		if(whereEstrato)
			q.setParameter("estrato", "%"+estrato.toUpperCase()+"%");
		
		if(whereTipo)
			q.setParameter("idTipoSituacao", idClassificacao);
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery(" SELECT Count(distinct classificacao.ID_CLASSIFICACAO_PRODUCAO) " + from.toString());
			count.setParameter("idEvento", idEvento);
			count.setParameter("idArea", idArea);
			count.setParameter("acessoCoordenador", Boolean.TRUE);
			
			if(whereAno)
				count.setParameter("ano", anoProducao);
			
			if(whereTitulo)
				count.setParameter("titulo", "%"+titulo.toUpperCase()+"%");
			
			if(whereEstrato)
				count.setParameter("estrato", "%"+estrato.toUpperCase()+"%");
			
			if(whereTipo)
				count.setParameter("idTipoSituacao", idClassificacao);
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> resultado = q.getResultList();
		
		List<ClassificacaoProducao> classificacoes = new ArrayList<ClassificacaoProducao>();
		
		for(Object[] obj : resultado){
			int i = 0;
			
			ClassificacaoProducao c = new ClassificacaoProducao();
			c.setProducao(new AddProducao());
			c.setFaseEvento(new FaseEventoArea());
			c.getFaseEvento().setArea(new AreaAvaliacao());
			c.setEstrato(new Estrato());
			c.setSituacao(new SituacaoClassificacaoProducao());
			c.getSituacao().setTipo(new TipoSituacaoClassificacao());
			c.getFaseEvento().setSituacao(new SituacaoFaseEventoArea());
			c.getFaseEvento().getSituacao().setTipo(new TipoSituacaoFaseEventoArea());
			
			c.setId(parseLong(parseLong(obj[i++])));
			c.getProducao().setNome(parseString(obj[i++]));
			c.getFaseEvento().getArea().setNome(parseString(obj[i++]));
			c.getEstrato().setSigla(parseString(obj[i++]));
			c.getFaseEvento().getSituacao().getTipo().setNome(parseString(obj[i++]));
			
			classificacoes.add(c);			
		}		
		
		return classificacoes;
	}
	
	/**
	 * Responsável por recuperar os acessos com permissão para o coordenador de área liberar acesso à comissão.
	 * 
	 * @param idArea
	 * @param idEvento
	 * @param titulo
	 * @param idSubtipo
	 * @param paginacao
	 * @return
	 */
	public List<AcessoProducao> findComPermissaoAcesso(long idArea, long idEvento, String titulo, long idSubtipo, Integer ano, PaginacaoListagem paginacao){
		boolean whereTitulo = ValidatorUtil.isNotEmpty(titulo);
		boolean whereIdSubtipo = ValidatorUtil.isNotEmpty(idSubtipo);
		boolean whereAno = (ano != null && ano > 0);
		
		StringBuilder select = new StringBuilder(
			" SELECT /*+PARALLEL(optimizer_index_caching,20)*/ acesso.ID_ACESSO_PRODUCAO_INTELECTUAL, producao.ID_ADD_PRODUCAO_INTELECTUAL, producao.NM_PRODUCAO, " +
			" producao.ID_TIPO_PRODUCAO, producao.NM_TIPO_PRODUCAO, producao.ID_SUBTIPO_PRODUCAO , producao.NM_SUBTIPO_PRODUCAO "
		);
		
		StringBuilder from = new StringBuilder(
			" FROM PPG_QUALIS.ACESSO_PRODUCAO_INTELECTUAL acesso " +
			" INNER JOIN PPG_COLETA.ADD_PRODUCAO_INTELECTUAL producao " +
			"		ON producao.ID_ADD_PRODUCAO_INTELECTUAL = acesso.ID_ADD_PRODUCAO_INTELECTUAL " +
			" INNER JOIN PPG_QUALIS.FASE_EVENTO_AREA fase " +
			"		ON fase.ID_FASE_EVENTO_AREA = acesso.ID_FASE_EVENTO_AREA " +
			" INNER JOIN PPG_QUALIS.EVENTO_CLASSIFICACAO evento " +
			"		ON evento.ID_EVENTO_CLASSIFICACAO = fase.ID_EVENTO_CLASSIFICACAO " + 
			" INNER JOIN PPG_ONLINE.TP_SUBTP_PRODUCAO subtipo " +
			"		ON subtipo.ID_TP_SUBTP_PRODUCAO = producao.ID_SUBTIPO_PRODUCAO " +
			" WHERE acesso.IN_ACESSO_COORDENADOR = :acessoCoordenador " +
			" AND evento.ID_EVENTO_CLASSIFICACAO = :idEvento " +
			" AND fase.ID_AREA_AVALIACAO = :idArea " +
			" AND evento.id_tp_producao = :idTipo "
		);
		
		if(whereTitulo)
			from.append(" AND UPPER(producao.NM_PRODUCAO) LIKE :titulo ");
		
		if(whereIdSubtipo)
			from.append(" AND producao.ID_SUBTIPO_PRODUCAO = :idSubtipo ");
		
		if(whereAno)
			from.append(" AND extract(year from producao.dt_producao) = :ano ");
		
		from.append(" ORDER BY producao.NM_SUBTIPO_PRODUCAO, producao.NM_PRODUCAO ");
		
		Query q = getEntityManager().createNativeQuery(select.toString() + from.toString());
		q.setParameter("acessoCoordenador", Boolean.TRUE);
		q.setParameter("idEvento", idEvento);
		q.setParameter("idArea", idArea);
		q.setParameter("idTipo", TipoProducao.ARTISTICA);
		
		if(whereTitulo)
			q.setParameter("titulo", "%"+titulo.toUpperCase()+"%");
		
		if(whereIdSubtipo)
			q.setParameter("idSubtipo", idSubtipo);
		
		if(whereAno)
			q.setParameter("ano", ano.intValue());
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT /*+PARALLEL(optimizer_index_caching,20)*/ COUNT(acesso.ID_ACESSO_PRODUCAO_INTELECTUAL) " + from.toString());
			count.setParameter("acessoCoordenador", Boolean.TRUE);
			count.setParameter("idEvento", idEvento);
			count.setParameter("idArea", idArea);
			count.setParameter("idTipo", TipoProducao.ARTISTICA);
						
			if(whereTitulo)
				count.setParameter("titulo", "%"+titulo.toUpperCase()+"%");
			
			if(whereIdSubtipo)
				count.setParameter("idSubtipo", idSubtipo);
			
			if(whereAno)
				count.setParameter("ano", ano.intValue());
			
			paginacao.setTotalRegistros(((BigDecimal)count.getSingleResult()).intValue());
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		List<AcessoProducao> acessos = new ArrayList<AcessoProducao>();
		
		for(Object[] obj  :lista){
			int i = 0;
			AcessoProducao acesso = new AcessoProducao();
			acesso.setProducao(new AddProducao());
			
			acesso.setId(parseLong(obj[i++]));
			acesso.getProducao().setId(parseLong(obj[i++]));
			acesso.getProducao().setNome(parseString(obj[i++]));
			acesso.getProducao().setIdTipoProducao(parseLong(obj[i++]));
			acesso.getProducao().setTipoProducao(parseString(obj[i++]));
			acesso.getProducao().setIdSubtipoProducao(parseLong(obj[i++]));
			acesso.getProducao().setSubtipoProducao(parseString(obj[i++]));
						
			acessos.add(acesso);						
		}
		
		return acessos;
	}
	
	/**
	 * Responsável por recuperar as associações existentes entre consultor e subtipo no caso de uso de liberar acesso à comissão. 
	 * 
	 * @param idEvento
	 * @param idArea
	 * @param subtipos
	 * @return
	 */
	public Map<SubtipoProducao, List<ConsultorSubtipoProducao>> buscarComissao(long idEvento, long idArea , List<Long> subtipos){
				
		StringBuilder sql = new StringBuilder(
			" SELECT conSubtipo.ID_CONSULTOR_SUBTIPO_PRODUCAO, " +
			" subtipo.ID_TP_SUBTP_PRODUCAO, subtipo.NM_TP_SUBTP_PRODUCAO, " +
			" consultor.id_comissao_clientela_qualis, rel.id_relacionamento, " +
			" pessoa.id_pessoa AS idPessoa, pessoa.nm_pessoa AS nomePessoa, " +
			" pessoaIes.id_pessoa AS idIes, pessoaIes.nm_pessoa AS nomeIes, " +
			" ies.sg_instituicao_ensino, consultor.in_acesso " +
									
			" FROM ppg_qualis.comissao_clientela_qualis consultor " +
			" JOIN ppg_qualis.clientela_qualis clientela " +
			" 		ON consultor.id_clientela_qualis = clientela.id_clientela_qualis " +
			" JOIN corporativo.relacionamento_pessoa rel " +
			"		ON rel.id_relacionamento = consultor.id_relacionamento " +
			" JOIN corporativo.papel_pessoa subPapel " +
			"		ON subPapel.id_papel_pessoa = rel.id_sub_papel " +
			" JOIN corporativo.pessoa pessoa " +
			"		ON pessoa.id_pessoa = subPapel.id_pessoa " +
			" JOIN corporativo.papel_pessoa superPapel " +
			"		ON superPapel.id_papel_pessoa = rel.id_super_papel " +
			" JOIN corporativo.pessoa pessoaIes " +
			"		ON pessoaIes.id_pessoa = superPapel.id_pessoa " +
			" JOIN corporativo.instituicao_ensino ies " +
			"		ON ies.id_instituicao_ensino = pessoaIes.id_pessoa " +
			" JOIN PPG_QUALIS.CONSULTOR_SUBTIPO_PRODUCAO conSubtipo " +
			"		ON conSubtipo.ID_COMISSAO_CLIENTELA_QUALIS = consultor.ID_COMISSAO_CLIENTELA_QUALIS " +
			" JOIN PPG_ONLINE.TP_SUBTP_PRODUCAO subtipo " +
			"		ON subtipo.ID_TP_SUBTP_PRODUCAO = conSubtipo.ID_TP_SUBTP_PRODUCAO " +
		
			" WHERE clientela.id_evento_classificacao = :idEvento " +
			" AND clientela.id_area_avaliacao = :idArea " +
			" AND " + SQLUtil.gerarStringIn(" subtipo.ID_TP_SUBTP_PRODUCAO ", subtipos) +
			" ORDER BY pessoa.nm_pessoa ASC"
		);
		
		Query q = getEntityManager().createNativeQuery(sql.toString());
		q.setParameter("idEvento", idEvento);
		q.setParameter("idArea", idArea);
		
		Map<SubtipoProducao, List<ConsultorSubtipoProducao>> associacoes = new HashMap<SubtipoProducao, List<ConsultorSubtipoProducao>>();
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj : lista){
			int i = 0;
			ConsultorSubtipoProducao consultorSubtipo = new ConsultorSubtipoProducao();
			SubtipoProducao subtipo = new SubtipoProducao();
			ComissaoClientelaQualis consultor = new ComissaoClientelaQualis();
			consultor.inicializaDados();
			consultor.getRelacionamento().inicializarDados();
			consultor.getRelacionamento().getSubPapel().setPessoa(new PessoaFisica());
			consultor.getRelacionamento().getSuperPapel().setPessoa(new InstituicaoEnsino());
			
			consultorSubtipo.setId(((BigDecimal) obj[i++]).longValue());
			
			subtipo.setId(((BigDecimal) obj[i++]).longValue());
			subtipo.setNome((String) obj[i++]);
			
			consultor.setId(((BigDecimal) obj[i++]).longValue());
			consultor.getRelacionamento().setId(((BigDecimal) obj[i++]).longValue());
			consultor.getRelacionamento().getSubPapel().getPessoa().setId(((BigDecimal) obj[i++]).longValue());
			consultor.getRelacionamento().getSubPapel().getPessoa().setNmPessoa((String) obj[i++]);
			consultor.getRelacionamento().getSuperPapel().getPessoa().setId(((BigDecimal) obj[i++]).longValue());
			consultor.getRelacionamento().getSuperPapel().getPessoa().setNmPessoa((String) obj[i++]);
			((InstituicaoEnsino)consultor.getRelacionamento().getSuperPapel().getPessoa()).setSgInstituicaoEnsino((String) obj[i++]);
			consultor.setAcesso(Boolean.parseBoolean(((BigDecimal) obj[i++]).toString()));
			
			consultorSubtipo.setConsultor(consultor);
			consultorSubtipo.setSubtipoProducao(subtipo);
						
			if(associacoes.containsKey(subtipo)){
				associacoes.get(subtipo).add(consultorSubtipo);
			} else {
				List<ConsultorSubtipoProducao> cc = new ArrayList<ConsultorSubtipoProducao>();
				cc.add(consultorSubtipo);
				associacoes.put(subtipo, cc);				
			}			
		}		
		
		
		return associacoes;
	}
	
	public List<Estrato> findAllSiglaEstrato(){
		StringBuilder hql = new StringBuilder(
			" SELECT estrato " +
			" FROM Estrato estrato " +
			" WHERE estrato.subtipo.id = :subtipo " +
			" ORDER BY estrato.sigla "
		);
		
		Query q = getEntityManager().createQuery(hql.toString());
		q.setParameter("subtipo", SubtipoProducao.ARTES_CENICAS);
		
		@SuppressWarnings("unchecked")		
		List<Estrato> estratos = q.getResultList();
		
		return estratos;	
	}
	
	
}
