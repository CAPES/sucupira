package br.gov.capes.corporativo_pre.dao;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo_pre.dominio.PessoaFisicaPre;
import br.gov.capes.corporativo_pre.dominio.TituloPessoaFisicaPre;

/**
 * Responsável por realizar as consultas que diz respeito à pessoa
 * 
 * @author Thalisson Muriel
 *
 */
public class PessoaFisicaPreDao extends GenericDao{

	/**
	 * Recupera uma pessoa através do número e tipo de documento informado
	 * 
	 * @param idTipo
	 * @param numero
	 * @return
	 */
	public PessoaFisicaPre findPessoaFisicaByIdentificador(long idTipo, String numero) {
		String hql = "SELECT pf " +
				"FROM IdentificadorRegistradoPre ir, PessoaFisicaPre pf " +
				"JOIN ir.pessoa p " +
				"WHERE pf.id = p.id " +
				"AND ir.numero = :numero " +
				"AND ir.tipo.id = :idTipo";

		Query q = getEntityManager().createQuery(hql);
		q.setParameter("numero", numero);
		q.setParameter("idTipo", idTipo);
		q.setMaxResults(1);

		@SuppressWarnings("unchecked")
		List<PessoaFisicaPre> p = q.getResultList();

		if(!ValidatorUtil.isEmpty(p))
			return p.get(0);
		else
			return null;
	}
	
	/**
	 * Responsável por recuperar o ID da pessoa através do número e tipo de documento informado
	 * 
	 * @param idTipo
	 * @param numero
	 * @return
	 */
	public long findIdPessoa(long idTipo, String numero) {
		try {
			String hql = "SELECT DISTINCT(pf.id) " +
					"FROM IdentificadorRegistradoPre ir, PessoaFisicaPre pf " +
					"JOIN ir.pessoa p " +
					"WHERE pf.id = p.id " +
					"AND ir.numero = :numero " +
					"AND ir.tipo.id = :idTipo";

			Query q = getEntityManager().createQuery(hql);
			q.setParameter("numero", numero);
			q.setParameter("idTipo", idTipo);

			Long idPessoa = (Long)q.getSingleResult();
			
			return idPessoa;
		} catch (NoResultException e) {
			return 0;
		}
	}
	
	/**
	 * Responsável por recuperar o título dos docentes e participantes externos
	 * 
	 * @param idsPessoa
	 * @return
	 */
	public Map<Long, TituloPessoaFisicaPre> findTituloMaisRecenteByPessoa(Collection<Long> idsPessoa){
		String sql = "SELECT titulo.id_titulo_pessoa, titulo.id_pessoa_fisica, titulo.dt_inicio_titulo, " +
				"titulo.dt_fim_titulo, grau.id_grau_academico, nivel.nm_grau_academico, area.id_area_conhecimento, " +
				"area.cd_area_conhecimento, area.nm_area_conhecimento, " +
				"ies.id_instituicao_ensino, pessoaIes.nm_pessoa, " +
				"ies.sg_instituicao_ensino, paisIes.id_pais AS idPaisIes, paisIes.nm_pais AS nomePaisIes " +
				"FROM corporativo_pre.titulo_pessoa titulo " +
				"JOIN corporativo.grau_academico grau " +
				"	ON titulo.id_grau_academico = grau.id_grau_academico " +
				"LEFT JOIN corporativo.area_conhecimento area " +
				"	ON titulo.id_area_conhecimento = area.id_area_conhecimento " +
				"JOIN corporativo.instituicao_ensino ies " +
				"	ON titulo.id_instituicao_ensino = ies.id_instituicao_ensino " +
				"JOIN corporativo.pessoa pessoaIes " +
				"	ON ies.id_instituicao_ensino = pessoaIes.id_pessoa " +
				"JOIN corporativo.pais paisIes " +
				"	ON pessoaIes.id_pais = paisIes.id_pais " +
				"WHERE " + SQLUtil.gerarStringIn("titulo.id_pessoa_fisica", idsPessoa) +
				"AND titulo.dt_fim_titulo IS NOT NULL " +
				"ORDER BY titulo.dh_ultima_alteracao DESC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<Long, TituloPessoaFisicaPre> mapa = new HashMap<Long, TituloPessoaFisicaPre>();
		
		for (int i = 0; i < lista.size(); i++) {
			TituloPessoaFisicaPre titulo = new TituloPessoaFisicaPre();
			titulo.setPessoaFisica(new PessoaFisicaPre());
			titulo.setGrauAcademico(new GrauAcademico());
			titulo.setAreaConhecimento(new AreaConhecimento());
			titulo.setInstituicaoEnsino(new InstituicaoEnsino());
			titulo.getInstituicaoEnsino().setPais(new Pais());
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			titulo.setId(((BigDecimal)obj[j++]).longValue());
			titulo.getPessoaFisica().setId(((BigDecimal)obj[j++]).longValue());
			titulo.setDataInicioTitulo((Date)obj[j++]);
			titulo.setDataFimTitulo((Date)obj[j++]);
			titulo.getGrauAcademico().setId(parseLong(obj[i++]));
			titulo.getGrauAcademico().setNome(parseString(obj[i++]));
			
			Object idArea = obj[j++];
			titulo.getAreaConhecimento().setId(idArea != null ? ((BigDecimal)idArea).longValue() : 0);
			
			Object cdArea = obj[j++];
			titulo.getAreaConhecimento().setCodigo(cdArea != null ? (String)cdArea : "");
			
			Object nmArea = obj[j++];
			titulo.getAreaConhecimento().setNome(nmArea != null ? (String)nmArea : "");
			
			Object idIes = obj[j++];
			titulo.getInstituicaoEnsino().setId(idIes != null ? ((BigDecimal)idIes).longValue() : 0);
			
			Object nmIes = obj[j++];
			titulo.getInstituicaoEnsino().setNmPessoa(nmIes != null ? (String)nmIes : "");
			
			Object siglaIes = obj[j++];
			titulo.getInstituicaoEnsino().setSgInstituicaoEnsino(siglaIes != null ? (String)siglaIes : "");
			
			Object idPaisIes = obj[j++];
			titulo.getInstituicaoEnsino().getPais().setId(idPaisIes != null ? ((BigDecimal)idPaisIes).longValue() : 0);
			
			Object nmPaisIes = obj[j++];
			titulo.getInstituicaoEnsino().getPais().setNmPais(nmPaisIes != null ? (String)nmPaisIes : "");
			
			if(!mapa.containsKey(titulo.getPessoaFisica().getId()))
				mapa.put(titulo.getPessoaFisica().getId(), titulo);
		}

		return mapa;
	}
	
	/**
	 * Responsável por recuperar o email das pessoas
	 * 
	 * @param idsPessoa
	 * @return
	 */
	public Map<Long, String> findEmailsByPessoa(Collection<Long> idsPessoa){
		try {
			String sql = "SELECT email.id_pessoa, COALESCE(email.ds_correio_eletronico, '') " +
					"FROM corporativo_pre.correio_eletronico email " +
					"WHERE email.in_principal_finalidade = 'S' AND " +
					SQLUtil.gerarStringIn("email.id_pessoa", idsPessoa) +
					"ORDER BY email.dh_ultima_alteracao DESC";
			
			Query q = getEntityManager().createNativeQuery(sql);
			
			@SuppressWarnings("unchecked")
			List<Object> lista = q.getResultList();
			
			Map<Long, String> mapa = new HashMap<Long, String>();
			
			for (int i = 0; i < lista.size(); i++) {
				Object[] obj = (Object[]) lista.get(i);
				int j = 0;
				
				long idPessoa = ((BigDecimal)obj[j++]).longValue();
				String email = (String)obj[j++];
				
				if(!mapa.containsKey(idPessoa))
					mapa.put(idPessoa, email);
			}

			return mapa;
		} catch (NoResultException e) {
			throw null;
		}
	}
	
}