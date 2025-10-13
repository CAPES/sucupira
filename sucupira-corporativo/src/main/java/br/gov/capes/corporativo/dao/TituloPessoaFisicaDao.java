package br.gov.capes.corporativo.dao;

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
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;

/**
 * DAO responsável por realizar consultas no que diz respeito ao título pessoa física
 * 
 * @author Jusabe Samuel
 *
 */
public class TituloPessoaFisicaDao extends GenericDao{
	
	/**
	 * Busca o Título com base nos parâmetros.
	 * 
	 * @param idPessoaFisica
	 * @param anoInicio
	 * @param anoFim
	 * @param idAreaConhecimento
	 * @param idPrograma
	 * @param idIes
	 * @param idGrauAcademico
	 * @return
	 */
	public TituloPessoaFisica findTituloByPessoaPeriodoAreaProgramaIesGrau(
				long idPessoaFisica, 
				long anoInicio, 
				long anoFim, 
				long idAreaConhecimento, 
				long idPrograma, 
				long idIes, 
				long idGrauAcademico){
		
		String sql = " select " +
					 "  titulo.id_titulo_pessoa, " +
					 "  titulo.id_pessoa_fisica, " +
					 "  titulo.dt_inicio_titulo, " +
					 "  titulo.dt_fim_titulo, " +
					 "  titulo.id_area_conhecimento, " +
					 "  titulo.id_programa_snpg, " +
					 "  titulo.id_instituicao_ensino, " +
					 "  titulo.ds_usuario_ultima_alteracao, " +
					 "  titulo.dh_ultima_alteracao, " +
					 "  titulo.id_grau_academico " +
					 " from corporativo.titulo_pessoa titulo " +
					 " where " +
					 "  titulo.id_pessoa_fisica = :idPessoaFisica " + 
					 "  and extract (year from titulo.dt_inicio_titulo) = :anoInicio " + 
					 "  and extract (year from titulo.dt_fim_titulo) = :anoFim " +
					 "  and titulo.id_area_conhecimento = :idAreaConhecimento " +
					 "  and titulo.id_programa_snpg = :idPrograma " +
					 "  and titulo.id_instituicao_ensino = :idIes " + 
					 "  and titulo.id_grau_academico = :idGrauAcademico ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setMaxResults(1);
		
		q.setParameter("idPessoaFisica", idPessoaFisica);
		q.setParameter("anoInicio", anoInicio);
		q.setParameter("anoFim", anoFim);
		q.setParameter("idAreaConhecimento", idAreaConhecimento);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idIes", idIes);
		q.setParameter("idGrauAcademico", idGrauAcademico);
		
		List<Object[]> result = q.getResultList();
		
		for(Object[] obj: result){
			int i = 0;
			TituloPessoaFisica retorno = new TituloPessoaFisica();
			retorno.setId(((BigDecimal)obj[i++]).longValue());
			retorno.setPessoaFisica(new PessoaFisica(((BigDecimal)obj[i++]).longValue()));
			retorno.setDataInicioTitulo((Date)obj[i++]);
			retorno.setDataFimTitulo((Date)obj[i++]);
			retorno.setAreaConhecimento(new AreaConhecimento(((BigDecimal)obj[i++]).longValue()));
			retorno.setIdProgramaSnpg(((BigDecimal)obj[i++]).longValue());
			retorno.setInstituicaoEnsino(new InstituicaoEnsino(((BigDecimal)obj[i++]).longValue()));
			retorno.setDsUsuarioUltimaAlteracao((String)obj[i++]);
			retorno.setDhUltimaAlteracao((Date)obj[i++]);
			retorno.setGrauAcademico(new GrauAcademico(((BigDecimal)obj[i++]).longValue()));
			return retorno;
		}
		
		return null;
	}
	
	/**
	 * Responsável por encontrar os {@link TituloPessoaFisica}
	 * 
	 * @param idPessoa
	 * @return
	 */
	public Collection<TituloPessoaFisica> findTitulosByPessoa(long idPessoa){
		String hql =    " SELECT tpf FROM TituloPessoaFisica tpf " +
                        " JOIN tpf.pessoaFisica pf " +
                        " JOIN tpf.instituicaoEnsino ies " +
                        " JOIN tpf.grauAcademico grau " +
                        " WHERE pf.id = :idPessoa " +
                        " ORDER BY grau.ordemHierarquia ASC ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		return (Collection<TituloPessoaFisica>)q.getResultList();
	}
	
	/**
	 * Responsável por trazer uma lista de {@link TituloPessoaFisica} mais recente
	 * 
	 * @param idPessoa
	 * @return
	 */
	public TituloPessoaFisica findTituloMaisRecenteByPessoa(long idPessoa){
		String hql = "SELECT tpf FROM TituloPessoaFisica tpf " +
						"JOIN tpf.pessoaFisica pf " +
						"JOIN tpf.instituicaoEnsino ies " +
						" JOIN tpf.grauAcademico grau " +
						"WHERE pf.id = :idPessoa " +
						"	AND tpf.dataFimTitulo IS NOT NULL " +
						"	AND ies.id IS NOT NULL " +
						"ORDER BY grau.ordemHierarquia ASC, tpf.id DESC  ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		
		@SuppressWarnings("unchecked")
		List<TituloPessoaFisica> titulos = q.getResultList();
		
		if(!titulos.isEmpty()) 
			return titulos.get(0);
		
		return null;
	}

	/**
	 * Responsável por trazer uma lista de {@link TituloPessoaFisica} sem Pós-doc
	 * 
	 * @param idPessoa
	 * @return
	 */
	public TituloPessoaFisica findTituloMaisRecenteSucupiraByPessoa(long idPessoa){
		
		String hql = "SELECT tpf FROM TituloPessoaFisica tpf " +
						"JOIN tpf.pessoaFisica pf " +
						"JOIN tpf.instituicaoEnsino ies " +
						" JOIN tpf.grauAcademico grau " +
						" WHERE pf.id = :idPessoa " +
						"	AND tpf.dataFimTitulo IS NOT NULL " +
						"	AND ies.id IS NOT NULL " +
						"   AND grau.id <> " + GrauAcademico.POS_DOC +
						" ORDER BY grau.ordemHierarquia ASC, tpf.id DESC  ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		
		@SuppressWarnings("unchecked")
		List<TituloPessoaFisica> titulos = q.getResultList();
		
		if(!titulos.isEmpty()) 
			return titulos.get(0);
		
		return null;
	}

    public TituloPessoaFisica findTituloMaisRecenteByPessoaPrograma(long idPessoa, long idPrograma){
        String hql = "SELECT tpf FROM TituloPessoaFisica tpf " +
                "JOIN tpf.pessoaFisica pf " +
                "JOIN tpf.instituicaoEnsino ies " +
                " JOIN tpf.grauAcademico grau " +
                "WHERE pf.id = :idPessoa " +
                "	AND tpf.dataFimTitulo IS NOT NULL " +
                "	AND ies.id IS NOT NULL " +
                "	AND tpf.idProgramaSnpg =  " + idPrograma +
                "ORDER BY grau.ordemHierarquia ASC, tpf.id DESC  ";

        Query q = getEntityManager().createQuery(hql);
        q.setParameter("idPessoa", idPessoa);

        @SuppressWarnings("unchecked")
        List<TituloPessoaFisica> titulos = q.getResultList();

        if(!titulos.isEmpty())
            return titulos.get(0);

        return null;
    }

	/**
	 * Responsável por trazer o {@link TituloPessoaFisica} mais recente
	 * 
	 * @param idPessoa
	 * @return
	 */
	public TituloPessoaFisica findProjetadoTituloMaisRecenteByPessoa(long idPessoa){
		
		String hql = " SELECT tpf.id, pf.id, tpf.dataInicioTitulo, tpf.dataFimTitulo, " +
						" grauAcademico.id, grauAcademico.nome, areaConhecimento.id, areaConhecimento.nome, instituicaoEnsino.id,  instituicaoEnsino.nmPessoa, " +
						" instituicaoEnsino.pais.nmPais " +
				 	 " FROM TituloPessoaFisica tpf " +
					 " JOIN tpf.pessoaFisica pf " +
					 " JOIN tpf.grauAcademico grauAcademico  " +
					 " JOIN tpf.areaConhecimento areaConhecimento " +
					 " JOIN tpf.instituicaoEnsino instituicaoEnsino  " +
					 " WHERE pf.id = :idPessoa " +
					 "	AND tpf.dataFimTitulo IS NOT NULL " +
					 " 	AND tpf.instituicaoEnsino.id IS NOT NULL " +
					 " AND grauAcademico.id <> " + GrauAcademico.POS_DOC +
					 " ORDER BY grauAcademico.ordemHierarquia ASC, tpf.id DESC ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);		
		List<Object[]> result = q.getResultList();
		
		List<TituloPessoaFisica> titulos = new ArrayList<TituloPessoaFisica>();
		
	
		for(Object[] obj: result){
			int i = 0;
			TituloPessoaFisica tpf = new TituloPessoaFisica();
			tpf.setId((Long)obj[i++]);
			tpf.setPessoaFisica(new PessoaFisica());
			tpf.getPessoaFisica().setId((Long)obj[i++]);
			tpf.setDataInicioTitulo((Date)obj[i++]);
			tpf.setDataFimTitulo((Date)obj[i++]);
			tpf.setGrauAcademico(new GrauAcademico());
			tpf.getGrauAcademico().setId(parseLong(obj[i++]));
			tpf.getGrauAcademico().setNome(parseString(obj[i++]));
			tpf.setAreaConhecimento(new AreaConhecimento());
			tpf.getAreaConhecimento().setId((Long)obj[i++]);
			tpf.getAreaConhecimento().setNome((String)obj[i++]);
			tpf.setInstituicaoEnsino(new InstituicaoEnsino((Long) obj[i++]));
			tpf.getInstituicaoEnsino().setNmPessoa((String)obj[i++]);
			tpf.getInstituicaoEnsino().setPais(new Pais());
			tpf.getInstituicaoEnsino().getPais().setNmPais((String)obj[i++]);			
			titulos.add(tpf);	
		}
		
		if( ! titulos.isEmpty())
			return titulos.get(0);
				
		return null;
	}
	
	
	/**
	 * Responsável por trazer a titulação mais recente da pessoa
	 * 
	 * @param idPessoa
	 * @return
	 */
	public String findTitulacaoMaisRecenteByPessoa(long idPessoa){
		String hql = "SELECT tpf FROM TituloPessoaFisica tpf " +
						"JOIN tpf.pessoaFisica pf " +
						"WHERE pf.id = :idPessoa " +
						"	AND tpf.dataFimTitulo IS NOT NULL " +
						"ORDER BY tpf.grauAcademico.ordemHierarquia ASC, tpf.id DESC ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		
		@SuppressWarnings("unchecked")
		List<TituloPessoaFisica> titulos = q.getResultList();
		
		if( !titulos.isEmpty()) 
			return titulos.get(0).getGrauAcademico().getDenominacao();
		
		return null;
	}
	
	/**
	 * Responsável por recuperar o {@link TituloPessoaFisica} dos docentes e participantes externos
	 * 
	 * @param idsPessoa
	 * @param idPrograma
	 * @return
	 */
	public Map<Long, TituloPessoaFisica> findTituloMaisRecenteByPessoasPrograma(Collection<Long> idsPessoa, Long idPrograma){
		String sql = "SELECT titulo.id_titulo_pessoa, titulo.id_pessoa_fisica, titulo.dt_inicio_titulo, " +
				"titulo.dt_fim_titulo, grau.id_grau_academico, grau.nm_grau_academico, area.id_area_conhecimento, " +
				"area.cd_area_conhecimento, area.nm_area_conhecimento, " +
				"ies.id_instituicao_ensino, pessoaIes.nm_pessoa, " +
				"ies.sg_instituicao_ensino, paisIes.id_pais AS idPaisIes, paisIes.nm_pais AS nomePaisIes " +
				"FROM corporativo.titulo_pessoa titulo " +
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
				"WHERE " + SQLUtil.gerarStringIn("titulo.id_pessoa_fisica",idsPessoa) +
				"AND titulo.dt_fim_titulo IS NOT NULL ";
				
		if (idPrograma != null && idPrograma > 0)
			sql += " AND titulo.id_programa_snpg = :idPrograma ";
		
		sql += "ORDER BY grau.nr_ordem_hierarquia ASC, titulo.id_titulo_pessoa DESC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if (idPrograma != null && idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<Long, TituloPessoaFisica> mapa = new HashMap<Long, TituloPessoaFisica>();
		
		for (int i = 0; i < lista.size(); i++) {
			TituloPessoaFisica titulo = new TituloPessoaFisica();
			titulo.setPessoaFisica(new PessoaFisica());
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
			titulo.getGrauAcademico().setId(((BigDecimal)obj[j++]).longValue());
			titulo.getGrauAcademico().setNome((String)obj[j++]);
			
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
	
	public List<TituloPessoaFisica> findTitulosMaisRecenteByPessoasPrograma(Collection<Long> idsPessoa, Long idPrograma){
		String sql = "SELECT titulo.id_titulo_pessoa, titulo.id_pessoa_fisica, titulo.dt_inicio_titulo, " +
				"titulo.dt_fim_titulo, grau.id_grau_academico, grau.nm_grau_academico, area.id_area_conhecimento, " +
				"area.cd_area_conhecimento, area.nm_area_conhecimento, " +
				"ies.id_instituicao_ensino, pessoaIes.nm_pessoa, " +
				"ies.sg_instituicao_ensino, paisIes.id_pais AS idPaisIes, paisIes.nm_pais AS nomePaisIes " +
				"FROM corporativo.titulo_pessoa titulo " +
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
				"WHERE " + SQLUtil.gerarStringIn("titulo.id_pessoa_fisica",idsPessoa) +
				"AND titulo.dt_fim_titulo IS NOT NULL ";
				
		if (idPrograma != null && idPrograma > 0)
			sql += " AND titulo.id_programa_snpg = :idPrograma ";
		
		sql += "ORDER BY grau.nr_ordem_hierarquia ASC, titulo.id_titulo_pessoa DESC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if (idPrograma != null && idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<TituloPessoaFisica> titulos = new ArrayList<>();
		
		for (int i = 0; i < lista.size(); i++) {
			TituloPessoaFisica titulo = new TituloPessoaFisica();
			titulo.setPessoaFisica(new PessoaFisica());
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
			titulo.getGrauAcademico().setId(((BigDecimal)obj[j++]).longValue());
			titulo.getGrauAcademico().setNome((String)obj[j++]);
			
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
			
			titulos.add(titulo);
		}

		return titulos;
	}
	
	public List<TituloPessoaFisica> findTitulosByPessoaProgramaGrau(long idPessoa, long idPrograma, long idGrau){
		
		String hql = " SELECT titulo " +
					 " FROM TituloPessoaFisica titulo " +
					 " WHERE titulo.pessoaFisica.id = :idPessoa " + 
					 " AND titulo.idProgramaSnpg = :idPrograma " + 
					 " AND titulo.grauAcademico.id = :idGrau " + 
					 " ORDER BY titulo.dataFimTitulo DESC ";
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idGrau", idGrau);
		
		return q.getResultList();
	}

}
