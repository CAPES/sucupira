package br.gov.capes.corporativo.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;

/**
 * Classe que centraliza as consultas relativas a RelacionamentoPessoa
 * 
 * @author Thiago Adelino
 *
 */
public class RelacionamentoPessoaDao extends GenericDao{
	
	/**
	 * Retorna o {@link RelacionamentoPessoa} baseado no seu id
	 * 
	 * @param idRelacionamento
	 * @return
	 */
	public RelacionamentoPessoa findByRelacinamentoPessoa(long idRelacionamento) {
		
		String hql = 	" SELECT rp.id, rp.subPapel.id, rp.superPapel.id, rp.tipoRelacionamento.id, rp.nrVersao "
						+ " FROM RelacionamentoPessoa rp "
						+ " WHERE rp.id = :idRelacionamento ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idRelacionamento", idRelacionamento);

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj: lista){
			
			int i = 0;
			
			RelacionamentoPessoa rp = new RelacionamentoPessoa((Long)obj[i++]);
			rp.setSubPapel(new PapelPessoa((Long)obj[i++]));
			rp.setSuperPapel(new PapelPessoa((Long)obj[i++]));
			rp.setTipoRelacionamento(new TipoRelacionamentoPessoa((Long)obj[i++]));
			rp.setNrVersao((Integer)obj[i++]);
			
			return rp;
		}
		
		return null;
	}
	
	/**
	 * Responsável por retornar um {@link RelacionamentoPessoa} associado ao sub papel e super papel
	 * 
 	 * @param idPessoa
	 * @param idTipoSubPapel
	 * @param idInstituicao
	 * @param idTipoSuperPapel
	 * @return
	 */
	public RelacionamentoPessoa findBySubSuperTipoRelacinamento(long idSuperPapel, long idSubPapel, long idTipoRelacionamento) {
		String hql = " SELECT rp.id, tipoRelacionamento.dsTipoRelacionamento, " +
					 " subPapel.pessoa.id, " +
					 " rp.dsUsuarioUltimaAlteracao " +
					 " FROM RelacionamentoPessoa rp " +
					 " JOIN rp.subPapel subPapel " +
					 " JOIN rp.tipoRelacionamento tipoRelacionamento " +
					 " WHERE rp.superPapel.id = :idSuperPapel " +
					 "  AND rp.subPapel.id = :idSubPapel " +
					 "  AND rp.tipoRelacionamento.id = :idTipoRelacionamento ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idSuperPapel", idSuperPapel);
		q.setParameter("idSubPapel", idSubPapel);
		q.setParameter("idTipoRelacionamento", idTipoRelacionamento);
		q.setMaxResults(1);
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		for(Object[]obj : result){
			int i = 0;
			RelacionamentoPessoa rp = new RelacionamentoPessoa((Long)obj[i++]);
			
			rp.setTipoRelacionamento(new TipoRelacionamentoPessoa(idTipoRelacionamento));
			rp.getTipoRelacionamento().setDsTipoRelacionamento((String)obj[i++]);
			
			rp.setSuperPapel(new PapelPessoa());
			rp.getSuperPapel().setId(idSuperPapel);
			
			rp.setSubPapel(new PapelPessoa());
			rp.getSubPapel().setPessoa(new PessoaFisica());
			rp.getSubPapel().setId(idSubPapel);
			rp.getSubPapel().getPessoa().setId((Long)obj[i++]);
			
			
			rp.setDsUsuarioUltimaAlteracao((String)obj[i++]);
			
			return rp;
		}
		
		return null;
	}
	
	/**
	 * Responsável por retornar um {@link RelacionamentoPessoa} associado ao sub papel 
	 * e super papel
	 * 
 	 * @param idPessoa
	 * @param idTipoSubPapel
	 * @param idInstituicao
	 * @param idTipoSuperPapel
	 * @return
	 */
	public RelacionamentoPessoa findRelacionamentoPessoaBySubPapelSuperPapel(long idPessoa, long idTipoSubPapel, long idInstituicao, long idTipoSuperPapel, long idTipoRelacionamento) {
		
		boolean whereTipoRelacionamento = idTipoRelacionamento > 0;
		
		String hql = " SELECT rp.id, tipoRelacionamento.id, tipoRelacionamento.dsTipoRelacionamento, " +
					 " rp.superPapel.id, rp.subPapel.id, sub.pessoa.id, " +
					 " rp.dsUsuarioUltimaAlteracao " +
					 " FROM RelacionamentoPessoa rp " +
					 "  JOIN rp.subPapel sub " +
					 "  JOIN rp.superPapel sup " +
					 "  JOIN rp.tipoRelacionamento tipoRelacionamento " +
					 " WHERE sub.pessoa.id = :idPessoa " +
					 "  AND sub.tipoPapel.id = :idTipoSubPapel " +
					 "  AND sup.pessoa.id = :idInstituicao " +
					 "  AND sup.tipoPapel.id = :idTipoSuperPapel ";
		
		if(whereTipoRelacionamento) {
			hql += " AND tipoRelacionamento.id = :idTipoRelacionamento  ";
		}		
		
		Query q = getEntityManager().createQuery(hql);
		
		if(whereTipoRelacionamento) {
			q.setParameter("idTipoRelacionamento", idTipoRelacionamento);
		}
		
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idTipoSubPapel", idTipoSubPapel);
		q.setParameter("idInstituicao", idInstituicao);
		q.setParameter("idTipoSuperPapel", idTipoSuperPapel);
		q.setMaxResults(1);
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		for(Object[]obj : result){
			int i = 0;
			RelacionamentoPessoa rp = new RelacionamentoPessoa((Long)obj[i++]);
			
			rp.setTipoRelacionamento(new TipoRelacionamentoPessoa((Long)obj[i++]));
			rp.getTipoRelacionamento().setDsTipoRelacionamento((String)obj[i++]);
			
			rp.setSuperPapel(new PapelPessoa());
			rp.getSuperPapel().setId((Long)obj[i++]);
			
			rp.setSubPapel(new PapelPessoa());
			rp.getSubPapel().setPessoa(new PessoaFisica());
			rp.getSubPapel().setId((Long)obj[i++]);
			rp.getSubPapel().getPessoa().setId((Long)obj[i++]);
			
			
			rp.setDsUsuarioUltimaAlteracao((String)obj[i++]);
			
			return rp;
		}
		
		return null;
	}
	
	/**
	 * Responsável por retornar um {@link RelacionamentoPessoa} associado ao SubPapel, 
	 * super papel e tipo de relacionamento
	 * 
	 * @param idSubPapel
	 * @param idSuperPapel
	 * @param idTipoRelacionamento
	 * @return
	 */
	public RelacionamentoPessoa findBySubPapelSuperPapelTipoRelacinamento(long idSubPapel, long idSuperPapel, long idTipoRelacionamento) {
		String hql = " SELECT rp " +
					 " FROM RelacionamentoPessoa rp " +
					 "  JOIN rp.subPapel sub " +
					 "  JOIN rp.superPapel sup " +
					 "  JOIN rp.tipoRelacionamento tipo " +
					 " WHERE sub.id = :idSubPapel " +
					 "  AND sup.id = :idSuperPapel " +
					 "  AND tipo.id = :idTipoRelacionamento ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idSubPapel", idSubPapel);
		q.setParameter("idSuperPapel", idSuperPapel);
		q.setParameter("idTipoRelacionamento", idTipoRelacionamento);
		
		@SuppressWarnings("unchecked")
		List<RelacionamentoPessoa> resultados = q.getResultList();
		
		if(!ValidatorUtil.isEmpty(resultados))
			return resultados.get(0);
		
		return null;
	}
	
	/**
	 * Retorna os {@link RelacionamentoPessoa} pessoa baseado na pessoa
	 * 
	 * @param idPessoa
	 * @return
	 */
	public RelacionamentoPessoa findPrimeiroRelByPessoa(long idPessoa) {
		String hql = " SELECT rp.id, rp.tipoRelacionamento.id " +
					 " FROM RelacionamentoPessoa rp " +
					 " JOIN rp.subPapel subPapel " +
					 " WHERE subPapel.pessoa.id = :idPessoa ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			RelacionamentoPessoa r = new RelacionamentoPessoa();
			r.setId((Long)obj[i++]);
			r.setTipoRelacionamento(new TipoRelacionamentoPessoa((Long)obj[i++]));
			
			return r;
		}
		
		return null;
	}
	
	public Map<Long, List<RelacionamentoPessoa>> findRelacionamentosByPessoas(List<Long> idsPessoas){
	
		String hql = " SELECT subPapel.pessoa.id, rp.id, rp.tipoRelacionamento.id " +
					 " FROM RelacionamentoPessoa rp " +
					 " JOIN rp.subPapel subPapel " +
					 " WHERE " + SQLUtil.gerarStringIn("subPapel.pessoa.id", idsPessoas);
		
		Query q = getEntityManager().createQuery(hql);
		
		Map<Long, List<RelacionamentoPessoa>> mapa = new HashMap<Long, List<RelacionamentoPessoa>>();
		
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			Long idPessoa = (Long)obj[i++];
			RelacionamentoPessoa r = new RelacionamentoPessoa();
			r.setId((Long)obj[i++]);
			r.setTipoRelacionamento(new TipoRelacionamentoPessoa((Long)obj[i++]));
			
			if (!mapa.containsKey(idPessoa))
				mapa.put(idPessoa, new ArrayList<RelacionamentoPessoa>());
			
			mapa.get(idPessoa).add(r);
			
		}
		
		return mapa;
	}
	
	/**
	 * Retorna os {@link RelacionamentoPessoa} pessoa baseado na pessoa
	 * 
	 * @param idPessoa
	 * @return
	 */
	public RelacionamentoPessoa findRelacionamentoByPessoaTipoSubPapel(long idPessoa, long tipoSubPapel, long tipoRelacionamento) {
		String hql = " SELECT rp.id, rp.tipoRelacionamento.id " +
					 " FROM RelacionamentoOcorrencia ro" +
					 " JOIN ro.relacionamento rp " +
					 " JOIN rp.subPapel subPapel " +
					 " WHERE subPapel.pessoa.id = :idPessoa " +
					 " AND subPapel.tipoPapel.id = :tipoSubPapel " +
					 " AND ro.dtFimRelacionamento IS NULL ";
		
		if (tipoRelacionamento > 0)
			hql += " AND rp.tipoRelacionamento.id = :tipoRel ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("tipoSubPapel", tipoSubPapel);
		
		if (tipoRelacionamento > 0)
			q.setParameter("tipoRel", tipoRelacionamento);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			RelacionamentoPessoa r = new RelacionamentoPessoa();
			r.setId((Long)obj[i++]);
			r.setTipoRelacionamento(new TipoRelacionamentoPessoa((Long)obj[i++]));
			
			return r;
		}
		
		return null;
	}

	public RelacionamentoPessoa findMaisRecenteByPessoaTipoSubPapelTipoSuperPapelTipoRelacionamento(
			long idPessoa, long tpSubPapel, long tpSuperPapel, long tpRelacionamento) {

		try {
			String sql = "SELECT rel.ID_RELACIONAMENTO, " +
					"			 subPapel.ID_PAPEL_PESSOA, " +
					"			 pessoa.ID_PESSOA AS IDPESSOA, " +
					"			 pessoa.NM_PESSOA AS NMPESSOA, " +
					"			 pIes.ID_PESSOA AS IDIES, " +
					"			 pIes.NM_PESSOA AS NMIES, " +
					"			 ies.SG_INSTITUICAO_ENSINO " +
					"	  FROM CORPORATIVO.RELACIONAMENTO_OCORRENCIA relO" + 
					"     JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON rel.ID_RELACIONAMENTO = relO.ID_RELACIONAMENTO" + 
					"     JOIN CORPORATIVO.PAPEL_PESSOA subPapel ON rel.ID_SUB_PAPEL = subPapel.ID_PAPEL_PESSOA" + 
					"     JOIN CORPORATIVO.PAPEL_PESSOA superPapel ON rel.ID_SUPER_PAPEL = superPapel.ID_PAPEL_PESSOA" + 
					"     JOIN CORPORATIVO.PESSOA pessoa ON subPapel.ID_PESSOA = pessoa.ID_PESSOA" + 
					"     JOIN CORPORATIVO.PESSOA pIes ON pIes.ID_PESSOA = superPapel.id_pessoa" + 
					"     LEFT JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON superPapel.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO" +
					"	  WHERE relO.DT_FIM_RELACIONAMENTO IS NULL " +
					"		AND rel.ID_TIPO_RELACIONAMENTO = :tpRel " +
					"		AND subPapel.ID_TIPO_PAPEL = :tpSubPapel " +
					"		AND superPapel.ID_TIPO_PAPEL = :tpSuperPapel " +
					"		AND pessoa.ID_PESSOA = :idPessoa " +
					"	  ORDER BY rel.ID_RELACIONAMENTO DESC";
			
			Query q = getEntityManager().createNativeQuery(sql);
			
			q.setParameter("tpRel", tpRelacionamento);
			q.setParameter("tpSubPapel", tpSubPapel);
			q.setParameter("tpSuperPapel", tpSuperPapel);
			q.setParameter("idPessoa", idPessoa);
			
			q.setMaxResults(1);
			
			Object[] obj = (Object[]) q.getSingleResult();
			
			int i = 0;
			
			RelacionamentoPessoa rp = new RelacionamentoPessoa();
			rp.setSubPapel(new PapelPessoa());
			rp.getSubPapel().setPessoa(new PessoaFisica());
			rp.setSuperPapel(new PapelPessoa());
			rp.getSuperPapel().setPessoa(new InstituicaoEnsino());
			
			rp.setId(((BigDecimal) obj[i++]).longValue());
			rp.getSubPapel().setId(((BigDecimal) obj[i++]).longValue());
			rp.getSubPapel().getPessoa().setId(((BigDecimal) obj[i++]).longValue());
			rp.getSubPapel().getPessoa().setNmPessoa((String) obj[i++]);
			rp.getSuperPapel().getPessoa().setId(((BigDecimal) obj[i++]).longValue());
			rp.getSuperPapel().getPessoa().setNmPessoa((String) obj[i++]);
			
			if(obj[i] != null)
				((InstituicaoEnsino) rp.getSuperPapel().getPessoa()).setSgInstituicaoEnsino((String) obj[i]);
			
			return rp;
		} catch (NoResultException nre) {
			return null;
		}
	}
	
	public List<RelacionamentoPessoa> findMaisRecenteByPessoasTipoSubPapelTipoSuperPapelTipoRelacionamento(
			List<Long> idPessoa, long tpSubPapel, long tpSuperPapel, long tpRelacionamento) {

		String sql = "SELECT rel.ID_RELACIONAMENTO, " +
				"			 subPapel.ID_PAPEL_PESSOA, " +
				"			 pessoa.ID_PESSOA AS IDPESSOA, " +
				"			 pessoa.NM_PESSOA AS NMPESSOA, " +
				"       	 ir.ID_IDENTIFICADOR_REGISTRADO, " +
				"			 ir.DS_IDENTIFICADOR_REGISTRADO," +
				"			 tir.ID_TIPO_IDENTIFICADOR," +
				"			 tir.DS_TIPO_IDENTIFICADOR," +
				"			 pRef.ID_PESSOA AS IDIES, " +
				"			 pRef.NM_PESSOA AS NMIES " +
				"	  FROM CORPORATIVO.RELACIONAMENTO_OCORRENCIA relO " +
				"		JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON rel.ID_RELACIONAMENTO = relO.ID_RELACIONAMENTO " +
				"		JOIN CORPORATIVO.PAPEL_PESSOA subPapel ON rel.ID_SUB_PAPEL = subPapel.ID_PAPEL_PESSOA " +
				"		JOIN CORPORATIVO.PAPEL_PESSOA superPapel ON rel.ID_SUPER_PAPEL = superPapel.ID_PAPEL_PESSOA " +
				"		JOIN CORPORATIVO.PESSOA pessoa ON subPapel.ID_PESSOA = pessoa.ID_PESSOA " +
				"		JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO ir ON ir.ID_PESSOA = pessoa.ID_PESSOA AND ir.ID_TIPO_IDENTIFICADOR IN (:cpf) " +
				"		JOIN CORPORATIVO.TIPO_IDENTIFICADOR_REGISTRADO tir ON tir.ID_TIPO_IDENTIFICADOR = ir.ID_TIPO_IDENTIFICADOR " +
				"		JOIN CORPORATIVO.PESSOA pRef ON pRef.ID_PESSOA = superPapel.ID_PESSOA " +
				"	  WHERE relO.DT_FIM_RELACIONAMENTO IS NULL " +
				"		AND rel.ID_TIPO_RELACIONAMENTO = :tpRel " +
				"		AND subPapel.ID_TIPO_PAPEL = :tpSubPapel " +
				"		AND superPapel.ID_TIPO_PAPEL = :tpSuperPapel " +
				"		AND " + SQLUtil.gerarStringIn("pessoa.ID_PESSOA", idPessoa)+
				"	  ORDER BY pessoa.NM_PESSOA ASC, relO.DT_INICIO_RELACIONAMENTO DESC, tir.ID_TIPO_IDENTIFICADOR ASC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("tpRel", tpRelacionamento);
		q.setParameter("tpSubPapel", tpSubPapel);
		q.setParameter("tpSuperPapel", tpSuperPapel);
		q.setParameter("cpf", TipoIdentificadorRegistrado.CPF);
		
		@SuppressWarnings("unchecked")
		List<Object[]> objetos = q.getResultList();
		
		List<RelacionamentoPessoa> resultado = new ArrayList<RelacionamentoPessoa>();
		List<PapelPessoa> subPapeis = new ArrayList<PapelPessoa>();
		for (Object[] obj : objetos){
			int i = 0;
			
			RelacionamentoPessoa rp = new RelacionamentoPessoa();
			rp.setSubPapel(new PapelPessoa());
			rp.getSubPapel().setPessoa(new PessoaFisica());
			rp.getSubPapel().getPessoa().setIdentificadorRegistrado(new IdentificadorRegistrado());
			rp.getSubPapel().getPessoa().getIdentificadorRegistrado().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado());
			rp.setSuperPapel(new PapelPessoa());
			rp.getSuperPapel().setPessoa(new PessoaJuridica());
			
			rp.setId(parseLong( obj[i++]));
			rp.getSubPapel().setId(parseLong( obj[i++]));
			rp.getSubPapel().getPessoa().setId(parseLong( obj[i++]));
			rp.getSubPapel().getPessoa().setNmPessoa(parseString( obj[i++]));
			rp.getSubPapel().getPessoa().getIdentificadorRegistrado().setId(parseLong( obj[i++]));
			rp.getSubPapel().getPessoa().getIdentificadorRegistrado().setNumeroIdentificadorRegistrado(parseString( obj[i++]));
			rp.getSubPapel().getPessoa().getIdentificadorRegistrado().getTipoIdentificadorRegistrado().setId(parseLong( obj[i++]));
			rp.getSubPapel().getPessoa().getIdentificadorRegistrado().getTipoIdentificadorRegistrado().setDsTipoIdentificador(parseString( obj[i++]));
			rp.getSuperPapel().getPessoa().setId(parseLong( obj[i++]));
			rp.getSuperPapel().getPessoa().setNmPessoa(parseString( obj[i++]));
			
			if (!subPapeis.contains(rp.getSubPapel())){
				resultado.add(rp);
				subPapeis.add(rp.getSubPapel());
			}
			
		}
			
		return resultado;
	}
	
}