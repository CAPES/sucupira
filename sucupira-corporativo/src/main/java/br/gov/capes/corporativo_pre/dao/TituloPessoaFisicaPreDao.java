package br.gov.capes.corporativo_pre.dao;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo_pre.dominio.TituloPessoaFisicaPre;

/**
 * Responsável por realizar as consultas que diz respeito aos títulos das pessoas
 * 
 * @author Thalisson Muriel
 *
 */
public class TituloPessoaFisicaPreDao extends GenericDao{
	
	/**
	 * Responsável por trazer um mapa com a titulação mais recente da pessoa
	 * 
	 * @param idPessoa
	 * @return
	 */
	public Map<Long, TituloPessoaFisicaPre> findMapaTituloMaisRecenteByPessoa(List<Long> idsPessoa){
		String hql = "SELECT tpf FROM TituloPessoaFisicaPre tpf " +
				" JOIN tpf.pessoaFisica pf " +
				" JOIN tpf.grauAcademico grau " +
				" WHERE "+ SQLUtil.gerarStringIn("pf.id",idsPessoa) +
				" AND tpf.dataFimTitulo IS NOT NULL " +
				" ORDER BY grau.ordemHierarquia ASC";
		
		Query q = getEntityManager().createQuery(hql);

		@SuppressWarnings("unchecked")
		List<TituloPessoaFisicaPre> lista = q.getResultList();
		
		Map<Long, TituloPessoaFisicaPre> titulos = new HashMap<Long, TituloPessoaFisicaPre>();
		
		for(TituloPessoaFisicaPre t: lista){
			
			if(!titulos.containsKey(t.getPessoaFisica().getId()))
				titulos.put(t.getPessoaFisica().getId(), t);
	
		}
		return titulos;
	}
	
	/**
	 * Responsável por recuperar a titulação mais recente da pessoa
	 * 
	 * @param idPessoa
	 * @return
	 */
	public TituloPessoaFisicaPre findTituloMaisRecenteByPessoa(long idPessoa){
		String hql = "SELECT tpf FROM TituloPessoaFisicaPre tpf " +
				" JOIN tpf.pessoaFisica pf " +
				" JOIN tpf.grauAcademico grau " +
				"WHERE pf.id = :idPessoa " +
				"	AND tpf.dataFimTitulo IS NOT NULL " +
				" ORDER BY grau.ordemHierarquia ASC";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		
		@SuppressWarnings("unchecked")
		List<TituloPessoaFisicaPre> titulos = q.getResultList();
		
		if(!titulos.isEmpty()) {
			
			return titulos.get(0);
			
		}
		
		return null;
	}
	
	/**
	 * Responsável por recuperar a titulação da pessoa
	 * 
	 * @param idPessoa
	 * @param idGrau
	 * @return
	 */
	public long findIdTitulo(long idPessoa, long idGrau) {
		try {
			String sql = "SELECT titulo.id_titulo_pessoa " +
					"FROM corporativo_pre.titulo_pessoa titulo " +
					"WHERE titulo.id_pessoa_fisica = :idPessoa " +
					"AND titulo.id_grau_academico = :idGrau " +
					"ORDER BY titulo.dh_ultima_alteracao DESC ";
			
			Query q = getEntityManager().createNativeQuery(sql);   
			q.setParameter("idPessoa", idPessoa);
			q.setParameter("idGrau", idGrau);
			q.setMaxResults(1);
			
			Long idTitulo = ((BigDecimal)q.getSingleResult()).longValue();
			
			return idTitulo;
		} catch (NoResultException e) {
			return 0;
		}
	}
	
	/**
	 * Responsável por recuperar a titulação das pessoas, em caso de não existir na base 
	 * do pre é recuperado na base do corporativo
	 * 
	 * @return
	 */
	
	public Map<Long, TituloPessoaFisicaPre> findTituloPreByPessoaPre(List<Long> idPessoaPre){
		
		String sql = "SELECT DISTINCT tituloPre.ID_TITULO_PESSOA AS idTituloPre,"
				+ "					  tituloPre.DT_FIM_TITULO,"
				+ "					  pessoaPre.ID_PESSOA AS idPessoaPre,"
				+ "					  pessoaPre.NM_PESSOA AS nmPessoaPre,"
				+ "					  pessoaIesPre.ID_PESSOA AS idIesPre,"
				+ "					  pessoaIesPre.NM_PESSOA AS nmIesPre,"
				+ "					  iesPre.SG_INSTITUICAO_ENSINO,"
				+ "					  pais.ID_PAIS,"
				+ "					  pais.NM_PAIS,"
				+ "					  grauPre.ID_GRAU_ACADEMICO AS idGrauPre,"
				+ "					  grauPre.NM_GRAU_ACADEMICO AS nmGrauPre,"
				+ "					  areaConPre.ID_AREA_CONHECIMENTO AS idAreaConPre,"
				+ "					  areaConPre.NM_AREA_CONHECIMENTO AS nmAreaConPre,"
				+ "					  areaPre.ID_AREA_AVALIACAO AS idAreaPre,"
				+ "					  areaPre.NM_AREA_AVALIACAO AS nmAreaPre,"
				+ "					  titulo.ID_TITULO_PESSOA AS idTitulo,"
				+ "					  grau.ID_GRAU_ACADEMICO AS idGrau,"
				+ "					  grau.NM_GRAU_ACADEMICO AS nmGrau,"
				+ "					  areaCon.ID_AREA_CONHECIMENTO AS idAreaCon,"
				+ "					  areaCon.NM_AREA_CONHECIMENTO AS nmAreaCon,"
				+ "					  area.ID_AREA_AVALIACAO AS idArea,"
				+ "					  area.NM_AREA_AVALIACAO AS nmArea "
				+ "  FROM CORPORATIVO_PRE.TITULO_PESSOA tituloPre "
				+ "		JOIN CORPORATIVO_PRE.PESSOA pessoaPre ON pessoaPre.ID_PESSOA = tituloPre.ID_PESSOA_FISICA "
				+ "		JOIN CORPORATIVO.INSTITUICAO_ENSINO iesPre ON tituloPre.ID_INSTITUICAO_ENSINO = iesPre.ID_INSTITUICAO_ENSINO"
				+ "		JOIN CORPORATIVO.PESSOA pessoaIesPre ON pessoaIesPre.ID_PESSOA = iesPre.ID_INSTITUICAO_ENSINO "
				+ "		JOIN CORPORATIVO.PAIS pais ON pessoaIesPre.ID_PAIS = pais.ID_PAIS"
				+ "		JOIN CORPORATIVO.GRAU_ACADEMICO grauPre ON grauPre.ID_GRAU_ACADEMICO = tituloPre.ID_GRAU_ACADEMICO"
				+ "		LEFT JOIN CORPORATIVO.AREA_CONHECIMENTO areaConPre ON tituloPre.ID_AREA_CONHECIMENTO = areaConPre.ID_AREA_CONHECIMENTO "
				+ "		LEFT JOIN CORPORATIVO.AREA_AVALIACAO areaPre ON areaPre.ID_AREA_AVALIACAO = areaConPre.ID_AREA_AVALIACAO"
				+ "		LEFT JOIN CORPORATIVO_PRE.IDENTIFICADOR_REGISTRADO identificadorPre ON identificadorPre.ID_PESSOA = pessoaPre.ID_PESSOA"
				+ "		LEFT JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO identificador ON identificador.DS_IDENTIFICADOR_REGISTRADO = identificadorPre.DS_IDENTIFICADOR_REGISTRADO "
				+ "			AND identificador.ID_PAIS_EXPEDIDOR = identificadorPre.ID_PAIS_EXPEDIDOR "
				+ "			AND identificador.ID_TIPO_IDENTIFICADOR = identificadorPre.ID_TIPO_IDENTIFICADOR "
				+ "		LEFT JOIN CORPORATIVO.PESSOA pessoa ON pessoa.ID_PESSOA = identificador.ID_PESSOA "
				+ "		LEFT JOIN CORPORATIVO.TITULO_PESSOA titulo ON titulo.ID_PESSOA_FISICA = pessoa.ID_PESSOA "
				+ "		LEFT JOIN CORPORATIVO.GRAU_ACADEMICO grau ON grau.ID_GRAU_ACADEMICO = titulo.ID_GRAU_ACADEMICO "
				+ "		LEFT JOIN CORPORATIVO.AREA_CONHECIMENTO areaCon ON titulo.ID_AREA_CONHECIMENTO = areaCon.ID_AREA_CONHECIMENTO "
				+ "		LEFT JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = areaCon.ID_AREA_AVALIACAO"
				+ "	 WHERE tituloPre.DT_FIM_TITULO IS NOT NULL ";
		
		if (ValidatorUtil.isNotEmpty(idPessoaPre))
			sql += " AND "+SQLUtil.gerarStringIn("pessoaPre.ID_PESSOA", idPessoaPre);
		
		sql	+= "	 ORDER BY titulo.ID_TITULO_PESSOA DESC, grau.NR_ORDEM_HIERARQUIA ASC, tituloPre.ID_TITULO_PESSOA DESC, grauPre.NR_ORDEM_HIERARQUIA ASC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		List<Object[]> result = q.getResultList();
		
		Map<Long, TituloPessoaFisicaPre> resultados = new HashMap<Long, TituloPessoaFisicaPre>();
		
		for (Object[] obj : result){
			
			int i = 0;
			
			TituloPessoaFisicaPre tituloPre = new TituloPessoaFisicaPre();
			tituloPre.inicializaDados();
			
			tituloPre.setId(((BigDecimal) obj[i++]).longValue());
			tituloPre.setDataFimTitulo((Date) obj[i++]);
			tituloPre.getPessoaFisica().setId(((BigDecimal) obj[i++]).longValue());
			tituloPre.getPessoaFisica().setNome((String) obj[i++]);
			tituloPre.getInstituicaoEnsino().setPais(new Pais());
			tituloPre.getInstituicaoEnsino().setId(((BigDecimal) obj[i++]).longValue());
			tituloPre.getInstituicaoEnsino().setNmPessoa((String) obj[i++]);
			tituloPre.getInstituicaoEnsino().setSgInstituicaoEnsino((String) obj[i++]);
			tituloPre.getInstituicaoEnsino().getPais().setId(((BigDecimal) obj[i++]).longValue());
			tituloPre.getInstituicaoEnsino().getPais().setNmPais((String) obj[i++]);
			
			tituloPre.getGrauAcademico().setId((parseLong(obj[i++])));
			tituloPre.getGrauAcademico().setNome(parseString(obj[i++]));
			
			Object idAreaConPre = obj[i++];
			Object nmAreaConPre = obj[i++];
			Object idAreaPre = obj[i++];
			Object nmAreaPre = obj[i++];
			
			if (idAreaConPre != null){
				tituloPre.getAreaConhecimento().setId(((BigDecimal) idAreaConPre).longValue());
				tituloPre.getAreaConhecimento().setNome((String) nmAreaConPre);
				tituloPre.getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());
				if (idAreaPre != null){
					tituloPre.getAreaConhecimento().getAreaAvaliacao().setId(((BigDecimal) idAreaPre).longValue());
					tituloPre.getAreaConhecimento().getAreaAvaliacao().setNome((String) nmAreaPre);
				}
			} else {
				
				Object idTitulao = obj[i++];
				Object idGrau = obj[i++];
				Object nmGrau = obj[i++];
				Object idAreaCon = obj[i++];
				Object nmAreaCone = obj[i++];
				Object idArea = obj[i++];
				Object nmArea = obj[i++];
				
				if (idTitulao != null && idArea != null){
					tituloPre.getGrauAcademico().setId((parseLong(idGrau)));
					tituloPre.getGrauAcademico().setNome(parseString(nmGrau));
					tituloPre.getAreaConhecimento().setId(((BigDecimal) idAreaCon).longValue());
					tituloPre.getAreaConhecimento().setNome((String) nmAreaCone);
					tituloPre.getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());
					tituloPre.getAreaConhecimento().getAreaAvaliacao().setId(((BigDecimal) idArea).longValue());
					tituloPre.getAreaConhecimento().getAreaAvaliacao().setNome((String) nmArea);
				}
			}
			
			if (!resultados.containsKey(tituloPre.getPessoaFisica().getId()))
				resultados.put(tituloPre.getPessoaFisica().getId(), tituloPre);
			
		}
		
		return resultados;
	}
	
}