package br.gov.capes.sucupira.curso.dao;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.persistence.NoResultException;
import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.factory_dominio.facade.FacadeFabricaDominio;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.GrupoGrauAcademico;
import br.gov.capes.corporativo.dominio.GrupoNivelAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.NivelAcademico;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoProgramaCurso;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.curso.dominio.CursoConceito;
import br.gov.capes.sucupira.curso.dominio.TipoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;

/**
 * DAO responsável por realizar consultas referentes aos cursos
 * 
 * @author Igor Linnik
 *
 */
public class CursoDao extends GenericDao{
	
	/**
	 * Retorna uma lista de {@link Curso} com base da disciplina informada
	 * @param idDisciplina
	 * @return
	 */
	public List<Curso> findByDisciplina(long idDisciplina) {	
		return findListByParams(0, null, 0, null, idDisciplina, false);
	}
	
	/**
	 * Retorna uma lista de {@link Curso} com base no programa e no grau acadêmico
	 * @param idPrograma
	 * @param idGrauAcademico
	 * @return
	 */
	public List<Curso> findCursosByProgramaGrauAcademico(long idPrograma, long idGrauAcademico){
		return findListByParams(idPrograma, null, idGrauAcademico, null, 0, false);
	}
	
	/**
	 * Retorna um mapa de {@link GrauAcademico} com {@link Curso} com base no programa
	 * @param idPrograma
	 * @param idGrauAcademico
	 * @return
	 */
	public Map<GrauAcademico, Curso> findMapaGrauCursoByPrograma(long idPrograma){
		Map<GrauAcademico, Curso> mapa = new HashMap<GrauAcademico, Curso>();
		
		List<Curso> listaCurso = findListByParams(idPrograma, null, 0, null, 0, false);
		for(Curso curso : listaCurso){
			mapa.put(curso.getGrauAcademico(), curso);
		}
		
		return mapa;
	}
	
	/**
	 * Retorna um mapa de {@link GrauAcademico} com {@link Curso} ativos com base no programa
	 * @param idPrograma
	 * @param idGrauAcademico
	 * @return
	 */
	public Map<GrauAcademico, Curso> findMapaGrauCursoAtivosByPrograma(long idPrograma){
		Map<GrauAcademico, Curso> mapa = new HashMap<GrauAcademico, Curso>();
		
		List<Curso> listaCurso = findListByParams(idPrograma, null, 0, Arrays.asList(TipoSituacao.EM_FUNCIONAMENTO), 0, false);
		for(Curso curso : listaCurso){
			mapa.put(curso.getGrauAcademico(), curso);
		}
		
		return mapa;
	}
	
	public Map<GrauAcademico, Curso> findMapaGrauCursoAtivosByPrograma(long idPrograma, long idGrau){
		Map<GrauAcademico, Curso> mapa = new HashMap<GrauAcademico, Curso>();
		
		List<Curso> listaCurso = findListByParams(idPrograma, null, idGrau, Arrays.asList(TipoSituacao.EM_FUNCIONAMENTO), 0, false);
		for(Curso curso : listaCurso){
			mapa.put(curso.getGrauAcademico(), curso);
		}
		
		return mapa;
	}
	
	/**
	 * Retorna o curso baseado no programa e no grau acadêmico
	 * @param idPrograma
	 * @param idGrauAcademico
	 * @return
	 */
	public Curso findByProgramaGrauAcademico(long idPrograma, long idGrauAcademico){
		return findOnlyOneByParams(idPrograma, null, idGrauAcademico, null, 0);
	}
	
	/**
	 * Retorna um {@link Curso} com base no código do programa e no grau acadêmico
	 * @param codigoPrograma
	 * @param idGrauAcademico
	 * @return
	 */
	public Curso findByCodigoProgramaGrauAcademico(String codigoPrograma, long idGrauAcademico){
		return findOnlyOneByParams(0, codigoPrograma, idGrauAcademico, null, 0);
	}
	
	/**
	 * Retorna um {@link Curso} ativo (em funcionamento ou projeto) com base no programe no grau acadêmico
	 * @param idGrauAcademico
	 * @param idPrograma
	 * @return
	 */
	public Curso findAtivoByGrauAcademicoPrograma(long idGrauAcademico, long idPrograma){
		return findOnlyOneByParams(idPrograma, null, idGrauAcademico, Arrays.asList(TipoSituacao.EM_FUNCIONAMENTO, TipoSituacao.PROJETO), 0);
	}
	
	/**
	 * Retorna um mapa de {@link Curso} com base no programa, onde a chave é o código do {@link Curso}.
	 * @param idPrograma
	 * @return
	 */
	public Map<String, Curso> findMapaCursosByPrograma(long idPrograma){
		
		Map<String, Curso> mapaCursos = new HashMap<String, Curso>();
		
		List<Curso> cursos = findListByParams(idPrograma, null, 0, null, 0, false);
		for(Curso curso: cursos){
			mapaCursos.put(curso.getCodigo(), curso);
		}
		
		return mapaCursos;
	}
	
	/**
	 * Retorna apenas um {@link Curso} com base nos parametros passados
	 * @param idPrograma
	 * @param codigoPrograma
	 * @param idGrauAcademico
	 * @param idsSituacaoCurso
	 * @param idDisciplina
	 * @return
	 */
	private Curso findOnlyOneByParams(long idPrograma, String codigoPrograma, long idGrauAcademico, Collection<Long> idsSituacaoCurso, long idDisciplina){
		
		List<Curso> cursos = findListByParams(idPrograma, codigoPrograma, idGrauAcademico, idsSituacaoCurso, idDisciplina, true);
		
		if(isNotEmpty(cursos)){
			return cursos.get(0);
		}
		
		return null;
	}
	
	/**
	 * Retorna uma lista de {@link Curso} com base nos parametros passados
	 * @param idPrograma
	 * @param codigoPrograma
	 * @param idGrauAcademico
	 * @param idsSituacaoCurso
	 * @param idDisciplina
	 * @param onlyOne
	 * @return
	 */
	private List<Curso> findListByParams(long idPrograma, String codigoPrograma, long idGrauAcademico, Collection<Long> idsSituacaoCurso, long idDisciplina, boolean onlyOne){
		
		String hql = " SELECT curso " +
					 " FROM Curso curso " +
					 " JOIN curso.programa programa " +
					 " JOIN curso.situacaoCurso situacaoCurso";
		
		if(idDisciplina > 0){
			hql += " JOIN curso.disciplinasCurso disciplinaCurso ";
		}
		
		hql += " WHERE 1=1 ";
		
		if(idPrograma > 0){
			hql += " AND programa.id = :idPrograma ";
		}
		if(isNotEmpty(codigoPrograma)){
			hql += " AND UPPER(programa.codigo) = UPPER(:codigoPrograma) ";
		}
		if(idGrauAcademico > 0){
			hql += " AND curso.grauAcademico.id = :idGrauAcademico ";
		}
		if(isNotEmpty(idsSituacaoCurso)){
			hql += " AND " + SQLUtil.gerarStringIn("situacaoCurso.tipoSituacao.id", idsSituacaoCurso);
		}
		if(idDisciplina > 0){
			hql += " AND disciplinaCurso.disciplina.id = :idDisciplina ";
		}
		
		Query q = getEntityManager().createQuery(hql);
		if(onlyOne){
			q.setMaxResults(1);
		}
		
		if(idPrograma > 0){
			q.setParameter("idPrograma", idPrograma);
		}
		if(isNotEmpty(codigoPrograma)){
			q.setParameter("codigoPrograma", codigoPrograma.toUpperCase());
		}
		if(idGrauAcademico > 0){
			q.setParameter("idGrauAcademico", idGrauAcademico);
		}
		if(idDisciplina > 0){
			q.setParameter("idDisciplina", idDisciplina);
		}
		
		@SuppressWarnings("unchecked")
		List<Curso> cursos = (List<Curso>)q.getResultList();
		
		return cursos;
	}
	
	/**
	 * Método que retorna os cursos com base na situação passada como parâmetro.
	 * 
	 * @param idTipoSituacao
	 * @return
	 */
	public List<Curso> findCursosByTipoSituacao(long idTipoSituacao){
		
		String hql = " SELECT DISTINCT " +
						" curso.id, curso.nome, " +
						" grau.id, grau.nome, grau.codigo, " +
						" programa.id, programa.nome, programa.codigo " +
				     " FROM Curso curso " +
					 " JOIN curso.grauAcademico grau "+
				     " JOIN curso.programa programa "+
				     " JOIN curso.situacaoCurso situacaoCurso " +
					 " WHERE situacaoCurso.tipoSituacao.id = :idTipoSituacao ";

		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idTipoSituacao", idTipoSituacao);
		
		List<Curso> cursos = new ArrayList<Curso>();

		@SuppressWarnings("unchecked")
		List<Object[]> objetos = q.getResultList();
		for(Object[]obj: objetos){
			int i = 0;
			Curso c = new Curso();
			c.setId(((Long)obj[i++]).longValue());
			c.setNome((String)obj[i++]);
			
			c.getGrauAcademico().setId(((Long)obj[i++]).longValue());
			c.getGrauAcademico().setNome((String)obj[i++]);
			c.getGrauAcademico().setCodigo((Long)obj[i++]);
			
			Programa p = new Programa();
			p.setId(((Long)obj[i++]).longValue());
			p.setNome((String)obj[i++]);
			p.setCodigo((String)obj[i++]);
			c.setPrograma(p);

			cursos.add(c);
		}
		
		return cursos;
	}
	
	/**
	 * Recupera os {@link Curso} de um programa e grau acadêmico que não esteja desativado
	 * 
	 * @param idPrograma
	 * @param idGrauAcademico
	 * @return
	 */
	public Curso findCursoNaoDesativado(long idPrograma, long idGrauAcademico){
		String hql = 	" SELECT curso.id, curso.nome, curso.codigo " +
						" FROM Curso curso " +
						" JOIN curso.situacaoCurso situacaoCurso " +
						" WHERE curso.programa.id = :idPrograma " +
						" AND curso.grauAcademico.id = :idGrauAcademico " +
						" AND situacaoCurso.tipoSituacao.id <> :idSituacaoDesativado ";

		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idGrauAcademico", idGrauAcademico);
		q.setParameter("idSituacaoDesativado", TipoSituacao.DESATIVADO);
		q.setMaxResults(1);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			Curso c = new Curso();
			c.setPrograma(new Programa());
			
			c.setId((Long)obj[i++]);
			c.setNome((String)obj[i++]);
			c.setCodigo((String)obj[i++]);
			c.getPrograma().setId(idPrograma);
			c.getGrauAcademico().setId(idGrauAcademico);
			
			return c;
		}
		
		return null;
	}
	
	/**
	 * @param idPrograma
	 * @return
	 */
	public Date findDataDesativacaoCurso(long idCurso) {
        String sql = "SELECT DISTINCT historico.dt_funcionamento_destino " +
                " FROM PPG_GESTAO.sol_alteracao_curso historico " +
        		" JOIN PPG_GESTAO.solicitacao_alteracao solicitacao ON solicitacao.id_solicitacao = historico.id_solicitacao " +
                " JOIN PPG_GESTAO.sol_alteracao_situacao situacao ON situacao.id_sol_alteracao_situacao = solicitacao.id_sol_alt_situacao_atual " +
                " JOIN curso.curso_ppg curso ON curso.id_curso = historico.id_curso " +
                " JOIN PPG_GESTAO.tipo_sol_alteracao tipoSol ON tipoSol.ID_TP_SOL_ALTERACAO = solicitacao.ID_TIPO_SOLICITACAO_ALTERACAO " +
                " JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = curso.ID_PROGRAMA " +
                " JOIN PPG_GESTAO.programa_instituicao_ensino progIes ON progIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
                " JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = progIes.id_instituicao_ensino " +
                " WHERE curso.ID_CURSO = :idCurso AND tipoSol.ID_TP_SOL_ALTERACAO= "+TipoSolicitacao.DESATIVACAO_CURSO_PROGRAMA + 
                " AND situacao.st_solicitacao_alteracao= " + StatusSolicitacao.HOMOLOGADA;


        Query q = getEntityManager().createNativeQuery(sql);

        q.setParameter("idCurso", idCurso);
        
        Date retorno = null;
        try {
	        Object resultado = q.getSingleResult();
	        if(ValidatorUtil.isNotEmpty(resultado)) {
	        	retorno = parseDate(resultado);
	        }
		} catch (NoResultException e) {
			return null;
		}
       return retorno;
    }
	/**
	 * Responsável por recuperar todos os {@link Curso} ativos de um programa
	 * 
	 * @param idPrograma
	 * @return
	 */
	public List<Curso> findAtivosByPrograma(long idPrograma, boolean naoEmDesativacao) {	
		String hql = "SELECT c.id, c.nome, c.codigo,c.grauAcademico, c.inicioFuncionamento, c.dhUltimaAlteracao, c.situacaoCurso, s " +
				" FROM Curso c " +
				" INNER JOIN c.programa p " +
				" INNER JOIN c.situacoesCurso s " +
				" WHERE p.id = :idPrograma AND c.situacaoCurso.tipoSituacao.id != " + TipoSituacao.DESATIVADO + " ";
		if(naoEmDesativacao)
			hql += " AND c.situacaoCurso.tipoSituacao.id != " + TipoSituacao.EM_DESATIVACAO + " "; 
		
		hql += " ORDER BY s.dataCadastro DESC ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPrograma", idPrograma);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<Curso> cursos = new ArrayList<Curso>();
		
		for(Object[] obj: lista){
			int i = 0;
			
			Curso c = new Curso();
			c.setId((Long)obj[i++]);
			
			if(cursos.contains(c))
				c = cursos.get(cursos.indexOf(c));
			else
				cursos.add(c);

			c.setNome((String)obj[i++]);
			c.setCodigo(parseString(obj[i++]));
			c.setGrauAcademico((GrauAcademico)obj[i++]);
			c.setInicioFuncionamento((Date)obj[i++]);
			c.setDhUltimaAlteracao((Date)obj[i++]);
			c.setSituacaoCurso((SituacaoCurso)obj[i++]);
			
			SituacaoCurso s = (SituacaoCurso)obj[i++];
			
			if(!ValidatorUtil.isEmpty(s)){
				if(ValidatorUtil.isEmpty(c.getSituacoesCurso()))
					c.setSituacoesCurso(new ArrayList<SituacaoCurso>());
				if(!c.getSituacoesCurso().contains(s))
					c.getSituacoesCurso().add(s);
			}
		}
		
		return cursos;
	}
	
	public List<Curso> findCursobyPrograma(long idPrograma){
		return findCursobyPrograma(idPrograma, false);
	}
	
	
	public List<Curso> findCursoAtivoByPrograma(long idPrograma){
		return findCursobyPrograma(idPrograma, true);
	}
	
	private List<Curso> findCursobyPrograma(long idPrograma, boolean apenasAtivos){
	
		String sql =" SELECT cursoPGG.ID_CURSO,cursoPGG.CD_CURSO_PPG,cursoPGG.NM_CURSO, " +
					" grau.id_grau_academico, grau.nm_grau_academico, "+ 
					" cursoPGG.DT_FUNCIONAMENTO_PREVISTA,"+ 
					" sit.ID_TIPO_SITUACAO, tp.NM_TIPO_SITUACAO, sit.ID_CURSO_SITUACAO, " +
					" curso.fc_curso_conceito(cursoPGG.id_curso) as NOTA_CONCEITO " +
					
					" FROM CURSO.CURSO_PPG cursoPGG " +
					" JOIN PPG_GESTAO.PROGRAMA_PPG programa on programa.ID_PROGRAMA = cursoPGG.ID_PROGRAMA"+
					" JOIN PPG_PCN.PROP_PROGRAMA propPrograma on propPrograma.ID_PROGRAMA = programa.ID_PROGRAMA"+ 
					" JOIN PPG_GESTAO.CURSO_SITUACAO sit on sit.ID_CURSO=cursoPGG.ID_CURSO "+
					" JOIN PPG_GESTAO.TP_SITUACAO_CURSO_PROGRAMA tp ON tp.ID_TP_SITUACAO_CURSO_PROGRAMA = sit.id_tipo_situacao "+
					" JOIN CORPORATIVO.grau_academico grau on cursoPGG.id_grau_academico = grau.id_grau_academico "+
					" WHERE programa.ID_PROGRAMA = :idPrograma ";
		
		if(apenasAtivos)
			sql += " AND sit.ID_TIPO_SITUACAO <> :idSituacaoDesativado ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		
		if(apenasAtivos)
			q.setParameter("idSituacaoDesativado", TipoSituacao.DESATIVADO);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<Curso> cursos = new ArrayList<Curso>();
		
		for(Object[] obj: lista){
			int i = 0;
			
			Curso c = new Curso();
			c.setId(((BigDecimal)obj[i++]).longValue());
			
			if(cursos.contains(c))
				c = cursos.get(cursos.indexOf(c));
			else
				cursos.add(c);
            
			SituacaoCurso sit = new SituacaoCurso();
            TipoSituacao tip = new TipoSituacao();
            CursoConceito conceito = new CursoConceito();
            
			c.setCodigo((String)obj[i++]);
			c.setNome((String)obj[i++]);
			c.getGrauAcademico().setId(parseLong(obj[i++]));
			c.getGrauAcademico().setNome((String)obj[i++]);
			c.setInicioFuncionamento((Date)obj[i++]);
			tip.setId(((BigDecimal)obj[i++]).longValue());
			tip.setDenominacao(parseString(obj[i++]));
			sit.setId(((BigDecimal)obj[i++]).longValue());
			sit.setTipoSituacao(tip);
			c.setSituacaoCurso(sit);
			
			conceito.setCsConceito(parseString(obj[i++]));
			c.setCursoConceito(conceito);
		}
		
		return cursos;
			
	}
	
	/**
	 * Retorna os {@link Curso} de um programa
	 * @param idPrograma
	 * @return
	 */
	public List<Curso> findGeralProjetado(long idPrograma){
		
		String sql = " SELECT DISTINCT curso.id_curso, curso.cd_curso_ppg, curso.nm_curso, " +
					 " curso.dt_funcionamento_prevista, curso.dt_recomendacao, " +
					 " curso.fc_curso_conceito(curso.id_curso) as NOTA_CONCEITO, " +
					 " grau.id_grau_academico, grau.nm_grau_academico, " +
					 " situacao.id_curso_situacao, situacao.id_curso as id_curso2, " +
					 " situacao.dh_situacao_curso, situacao.dt_situacao_curso, " +
					 " tipoSituacao.id_tp_situacao_curso_programa, tipoSituacao.nm_tipo_situacao " +
					 
					 " FROM curso.curso_ppg curso " +
					 " JOIN corporativo.grau_academico grau ON grau.id_grau_academico = curso.id_grau_academico " +
					 " JOIN ppg_gestao.curso_situacao situacao ON situacao.id_curso_situacao = curso.id_curso_situacao_atual " +
					 " JOIN ppg_gestao.TP_SITUACAO_CURSO_PROGRAMA tipoSituacao ON tipoSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA = situacao.id_tipo_situacao " +
					 
					 " WHERE curso.id_programa = :idPrograma " +
					 " ORDER BY curso.nm_curso, grau.nm_grau_academico ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		
		List<Curso> cursos = new ArrayList<Curso>();

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			Curso curso = new Curso();
			curso.setId(parseLong(obj[i++]));
			curso.setCodigo(parseString(obj[i++]));
			curso.setNome(parseString(obj[i++]));
			curso.setInicioFuncionamento(parseDate(obj[i++]));
			curso.setDataRecomendacao(parseDate(obj[i++]));
			curso.setCsConceito(parseString(obj[i++]));
			
			curso.setGrauAcademico(new GrauAcademico(parseLong(obj[i++])));
			curso.getGrauAcademico().setNome(parseString(obj[i++]));
			
			curso.setSituacaoCurso(new SituacaoCurso());
			curso.getSituacaoCurso().setId(parseLong(obj[i++]));
			curso.getSituacaoCurso().setCurso(new Curso(parseLong(obj[i++])));
			curso.getSituacaoCurso().setDataCadastro(parseDate(obj[i++]));
			curso.getSituacaoCurso().setDataAlteracaoSituacao(parseDate(obj[i++]));
			curso.getSituacaoCurso().setTipoSituacao(new TipoSituacao(parseLong(obj[i++])));
			curso.getSituacaoCurso().getTipoSituacao().setDenominacao(parseString(obj[i++]));
			
			cursos.add(curso);
		}
		
		return cursos;
	}

	/**
	 * Responsável por recuperar todos os {@link Curso} de um programa
	 * 
	 * @param idPrograma
	 * @return
	 */
	public List<Curso> findByPrograma(long idPrograma) {	
		String hql = "SELECT c.id, " +
				"			 c.nome, " +
				"            c.grauAcademico, " +
				"    		 c.inicioFuncionamento, " +
				"			 c.dhUltimaAlteracao, " +
				"			 c.nrVersao," +
				"			 c.nivelAcademico," +
				"			 c.tipoCurso," +
				"			 sitAtual, s " +
				"FROM Curso c " +
				"INNER JOIN c.programa p " +
				"INNER JOIN c.situacaoCurso sitAtual " +
				"INNER JOIN c.situacoesCurso s " +
				"WHERE p.id = :idPrograma " +
				"ORDER BY s.dataCadastro DESC ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPrograma", idPrograma);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<Curso> cursos = new ArrayList<Curso>();
		
		for(Object[] obj: lista){
			int i = 0;
			
			Curso c = new Curso();
			c.setId((Long)obj[i++]);
			c.setNome((String)obj[i++]);
			c.setGrauAcademico((GrauAcademico)obj[i++]);
			c.setInicioFuncionamento((Date)obj[i++]);
			c.setDhUltimaAlteracao((Date)obj[i++]);
			c.setNrVersao((short)obj[i++]);
			c.setNivelAcademico((NivelAcademico)obj[i++]);
			c.setTipo(new TipoCurso((char)obj[i++]));
			c.setSituacaoCurso((SituacaoCurso)obj[i++]);
			
			SituacaoCurso s = (SituacaoCurso)obj[i++];
			
			if(!ValidatorUtil.isEmpty(s)){
				if(ValidatorUtil.isEmpty(c.getSituacoesCurso()))
					c.setSituacoesCurso(new ArrayList<SituacaoCurso>());
				if(!c.getSituacoesCurso().contains(s))
					c.getSituacoesCurso().add(s);
			}
			if(cursos.contains(c))
				c = cursos.get(cursos.indexOf(c));
			else
				cursos.add(c);

		}
		
		return cursos;
	}

	/**
	 * Responsável por recuperar todos os {@link Curso} de um programa
	 *
	 * @param idPrograma
	 * @return
	 */
	public List<Curso> findByProgramaESituacao(long idPrograma) {
		String sql = " select curso.id_curso,\n" +
				"    cursoPPG.NM_CURSO,\n" +
				"    curso.dh_ultima_alteracao,\n" +
				"    curso.nr_versao,\n" +
				"    curso.id_nivel_academico as idNivelAcademicoCurso,\n" +
				"    curso.tp_curso,\n" +
				"    cursoPPG.DT_FUNCIONAMENTO_PREVISTA,\n" +
				"	 cursoPPG.IN_TIPO_CURSO,\n"+
				"	 cursoPPG.CD_CURSO_SNPG,\n"+
		//"    cursoPPG.id_grau_academico as idGrauCursoPPg,\n" +
				"	 grauAcademico.ID_GRAU_ACADEMICO,\n"+
				"    grauAcademico.cd_grau_academico,\n" +
				"    grauAcademico.id_grupo_grau_academico,\n" +
				"    grauAcademico.nm_grau_academico,\n" +
				"    grauAcademico.nr_ordem_hierarquia,\n" +
				"	 nivelAcademico.ID_NIVEL_ACADEMICO,\n"+
				"    nivelAcademico.cd_nivel_academico,\n" +
				"    nivelAcademico.id_grupo_nivel_academico,\n" +
				"    nivelAcademico.nm_nivel_academico,\n" +
				"    nivelAcademico.sg_nivel_academico,\n" +
				"    cursoSituacao.ID_CURSO_SITUACAO,\n" +
				"    cursoSituacao.DT_SITUACAO_CURSO,\n" +
				"    cursoSituacao.DH_SITUACAO_CURSO,\n" +
				"    cursoSituacao.ID_TIPO_SITUACAO\n" +
				"from curso.curso_ppg cursoPPG\n" +
				"         inner join curso.curso curso on cursoPPG.id_curso = curso.id_curso\n" +
				"         inner join ppg_gestao.PROGRAMA_PPG programa on cursoPPG.ID_PROGRAMA = programa.ID_PROGRAMA\n" +
				"         inner join PPG_GESTAO.CURSO_SITUACAO cursoSituacao\n" +
				"                    on cursoPPG.ID_CURSO_SITUACAO_ATUAL = cursoSituacao.ID_CURSO_SITUACAO\n" +
				"         inner join corporativo.grau_academico grauAcademico\n" +
				"                    on cursoPPG.id_grau_academico = grauAcademico.id_grau_academico\n" +
				"         inner join corporativo.nivel_academico nivelAcademico\n" +
				"                    on curso.id_nivel_academico = nivelAcademico.id_nivel_academico\n" +
				"where programa.ID_PROGRAMA = :idPrograma\n" +
				"order by cursoSituacao.DH_SITUACAO_CURSO DESC";

		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();

		List<Curso> cursos = new ArrayList<Curso>();

		for(Object[] obj: lista){
			int i = 0;

			Curso c = new Curso();
			c.setId(((BigDecimal) obj[i++]).longValue());
			c.setNome((String)obj[i++]);
			c.setDhUltimaAlteracao((Date)obj[i++]);
			c.setNrVersao(parseShort(obj[i++]));
			c.setNivelAcademico(new NivelAcademico(parseLong(obj[i++])));
			c.setTipoCurso(parseCharacter(obj[i++]));
			c.setInicioFuncionamento(parseDate(obj[i++]));
			c.setTipoProg(parseString(obj[i++]));
			c.setCodigoSNPG(parseString(obj[i++]));
			c.setGrauAcademico(new GrauAcademico(parseLong(obj[i++])));
			c.getGrauAcademico().setCodigo(parseLong(obj[i++]));
			c.getGrauAcademico().setGrupoGrauAcedemico(new GrupoGrauAcademico());
			c.getGrauAcademico().getGrupoGrauAcedemico().setId(parseLong(obj[i++]));
			c.getGrauAcademico().setNome(parseString(obj[i++]));
			c.getGrauAcademico().setOrdemHierarquia(parseInteger(obj[i++]));
			c.setNivelAcademico(new NivelAcademico(parseLong(obj[i++])));
			c.getNivelAcademico().setCodigo(parseString(obj[i++]));
			c.getNivelAcademico().setGrupoNivelAcademico(new GrupoNivelAcademico());
			c.getNivelAcademico().getGrupoNivelAcademico().setId(parseLong(obj[i++]));
			c.getNivelAcademico().setNome(parseString(obj[i++]));
			c.getNivelAcademico().setSigla(parseString(obj[i++]));
			c.setSituacaoCurso(new SituacaoCurso());
			c.getSituacaoCurso().setId(parseLong(obj[i++]));
			c.getSituacaoCurso().setDataAlteracaoSituacao(parseDate(obj[i++]));
			c.getSituacaoCurso().setDataAlteracaoSituacao(parseDate(obj[i++]));
			c.getSituacaoCurso().setTipoSituacao(new TipoSituacao(parseLong(obj[i++])));

			if(cursos.contains(c))
				c = cursos.get(cursos.indexOf(c));
			else
				cursos.add(c);

		}

		return cursos;
	}

	
	/**
	 * Responsável por recuperar todos os cursos de um programa
	 * 
	 * @param idPrograma
	 * @return
	 * @throws SQLException 
	 * @throws IOException 
	 */
	public List<Curso> findByProgramaProjetado(long idPrograma) {	
		String sql = 	" SELECT curso.id_curso, curso.NM_CURSO, curso.cd_curso_snpg, " +
						" grau.id_grau_academico, grau.nm_grau_academico, " +
						" curso.QT_CREDITO_DISCIPLINA, curso.QT_CREDITO_CONCLUSAO, " +
						" curso.QT_CREDITO_OUTRO, curso.QT_CREDITO_CARGA_HORARIA, " +
						" curso.DT_FUNCIONAMENTO_PREVISTA, curso.DT_RECOMENDACAO,  " +
						" tipo_situacao.NM_TIPO_SITUACAO, " +
						" curso.DS_OBSERVACAO, " +
						" curso.fc_curso_conceito(curso.id_curso) as NOTA_CONCEITO, curso.id_prop_programa, " +
						" COALESCE(area_con_curso.ID_AREA_CONCEN_PROGRAMA_CURSO, 0), area_concentracao.NM_AREA_CONCENTRACAO_PROGRAMA " +
						
						" FROM curso.curso_ppg curso " +
						" JOIN corporativo.grau_academico grau ON grau.id_grau_academico = curso.id_grau_academico " +
						" JOIN ppg_gestao.CURSO_SITUACAO situacao ON situacao.ID_CURSO_SITUACAO = curso.ID_CURSO_SITUACAO_ATUAL " +
						" JOIN ppg_gestao.TP_SITUACAO_CURSO_PROGRAMA tipo_situacao ON tipo_situacao.ID_TP_SITUACAO_CURSO_PROGRAMA = situacao.ID_TIPO_SITUACAO " +
						
						" LEFT JOIN ppg_online.area_concentracao_prog_curso area_con_curso ON area_con_curso.id_curso = curso.id_curso " +
						" LEFT JOIN ppg_online.area_concentracao_programa area_concentracao ON area_concentracao.id_area_concentracao_programa = area_con_curso.id_area_concentracao_programa " +
						
						" WHERE curso.id_programa = :idPrograma ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		
		List<Curso> cursos = new ArrayList<Curso>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj: lista){
			int i = 0;
			
			Curso c = new Curso();
			c.setSituacaoCurso(new SituacaoCurso());
			c.getSituacaoCurso().setTipoSituacao(new TipoSituacao());
			c.setAreaConcentracaoProgramaCurso(new ArrayList<AreaConcentracaoProgramaCurso>());

			c.setId(((BigDecimal)obj[i++]).longValue());
			c.setNome((String)obj[i++]);
			c.setCodigoSNPG((String)obj[i++]);
			c.getGrauAcademico().setId(parseLong(obj[i++]));
			c.getGrauAcademico().setNome((String)obj[i++]);
			c.setCreditosDisciplinas(parseLong(obj[i++]));
			c.setCreditosTrabConclusao(parseLong(obj[i++]));
			c.setCreditosOutros(parseLong(obj[i++]));
			c.setEquivalenciaCreditoCargaHoraria(parseLong(obj[i++]));
			c.setInicioFuncionamento((Date)obj[i++]);
			c.setDataRecomendacao((Date)obj[i++]);
			c.getSituacaoCurso().getTipoSituacao().setDenominacao((String)obj[i++]);
			c.setObservacoes(parseString(obj[i++]));
			c.setCsConceito(parseString(obj[i++]));
			c.setIdProposta(parseLong(obj[i++]));
			
			AreaConcentracaoProgramaCurso acpc = new AreaConcentracaoProgramaCurso();
			acpc.setId(((BigDecimal)obj[i++]).longValue());
			acpc.getAreaConcentracaoPrograma().setNome((String)obj[i++]);
			
			if(!cursos.contains(c))
				cursos.add(c);
			
			int indexArea = cursos.indexOf(c);
			if(acpc.getId() > 0 && !cursos.get(indexArea).getAreaConcentracaoProgramaCurso().contains(acpc))
				cursos.get(indexArea).getAreaConcentracaoProgramaCurso().add(acpc);
		}
		
		return cursos;
	}
	
	/**
	 * Responsável por recuperar todos os {@link Curso} ativos de um programa
	 * 
	 * @param idPrograma
	 * @return
	 */
	public List<Curso> findAtivosByPrograma(long idPrograma, Integer anoBase) {
		String hql = 	" SELECT c "+
						" FROM Curso c " +
						" JOIN c.grauAcademico grau " +
						" JOIN c.programa p " +
						" JOIN c.situacaoCurso s " +
						" JOIN s.tipoSituacao tipoSituacao " +
						" WHERE p.id = :idPrograma " +
						" AND tipoSituacao.id != :desativado ";
		
		if( anoBase != null ) {
			hql+=" AND EXTRACT(YEAR FROM c.inicioFuncionamento) = :anoBase ";
		}
		
		hql+="ORDER BY s.dataCadastro DESC ";
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("desativado", TipoSituacao.DESATIVADO);
		
		if( anoBase != null ) {
			q.setParameter("anoBase", anoBase);
		}
		
		List<Curso> cursos = new ArrayList<Curso>();
		
		@SuppressWarnings("unchecked")
		List<Curso> lista = q.getResultList();
		
		return lista;
	}
	
	public List<Curso> findCursosByPrograma(long idPrograma) {
		String hql = 	" SELECT c" +
						" FROM Curso c " +
						" JOIN c.grauAcademico grau " +
						" JOIN c.programa p " +
						" JOIN c.situacaoCurso s " +
						" JOIN s.tipoSituacao tipoSituacao " +
						" WHERE p.id = :idPrograma " +
						" ORDER BY s.dataCadastro DESC  ";
		
		Query q = getEntityManager().createQuery(hql, Curso.class);
		q.setParameter("idPrograma", idPrograma);		
		
		@SuppressWarnings("unchecked")
		List<Curso> lista = q.getResultList();
		
		return lista;
	}
	
	/**
	 * Método que retorna os {@link Curso} com alteração de situação
	 * 
	 * @param dataInicio
	 * @param dataFim
	 * @return
	 */
	public Map<InstituicaoEnsino, ArrayList<Programa>> getCursoAlteracaoSituacao (Long idIes, Long idPrograma, Date dataInicio, Date dataFim){
		
		boolean whereIes = (idIes != null && idIes > 0 ? true : false);
		boolean wherePrograma = (idPrograma != null && idPrograma > 0 ? true : false);
		boolean wherePeriodo = (!ValidatorUtil.isEmpty(dataInicio) && !ValidatorUtil.isEmpty(dataFim) ? true : false);
		
		String sql = " SELECT ies.id_instituicao_ensino, pessoa_ies.nm_pessoa, ies.sg_instituicao_ensino, " +
					 " programa.id_programa, programa.nm_programa, programa.CD_PROGRAMA_PPG, " +
					 " programa_situacao.ID_PROGRAMA_SITUACAO, " +
					 " tipo_sit_programa.ID_TP_SITUACAO_CURSO_PROGRAMA AS id_tipo_sit_prog, tipo_sit_programa.NM_TIPO_SITUACAO AS nm_tipo_sit_prog, " +
					 " curso.ID_CURSO, curso.NM_CURSO, " +
					 " grau.id_grau_academico, grau.nm_grau_academico, " +
					 " situacao.ID_CURSO_SITUACAO, situacao.DT_SITUACAO_CURSO, " +
					 " tipo.ID_TP_SITUACAO_CURSO_PROGRAMA, tipo.NM_TIPO_SITUACAO " +
		
					 " FROM curso.curso_ppg curso " +
					 
					 //Nível
					 " JOIN corporativo.grau_academico grau ON grau.id_grau_academico = curso.id_grau_academico " + 
					 
					 //Situação do curso
					 " JOIN PPG_GESTAO.CURSO_SITUACAO situacao " +
					 "	ON situacao.ID_CURSO = curso.ID_CURSO " +
					 " JOIN ppg_gestao.TP_SITUACAO_CURSO_PROGRAMA tipo " +
					 "	ON tipo.ID_TP_SITUACAO_CURSO_PROGRAMA = situacao.ID_TIPO_SITUACAO " +
					 
					 //Programa
					 " JOIN ppg_gestao.PROGRAMA_PPG programa " +
					 "	ON programa.ID_PROGRAMA = curso.ID_PROGRAMA " +
					 
					 //Situação do Programa
					 " JOIN ppg_gestao.PROGRAMA_SITUACAO programa_situacao " +
					 "	ON programa_situacao.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL " +
					 " JOIN ppg_gestao.TP_SITUACAO_CURSO_PROGRAMA tipo_sit_programa " +
					 "	ON tipo_sit_programa.ID_TP_SITUACAO_CURSO_PROGRAMA = programa_situacao.ID_TP_SITUACAO_PROGRAMA " +
					 
					 //ProgIES e Instituição de Ensino
					 " JOIN ppg_gestao.programa_instituicao_ensino progIes " +
					 "	ON progIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 " JOIN corporativo.instituicao_ensino ies " +
					 "	ON ies.id_instituicao_ensino = progIes.ID_INSTITUICAO_ENSINO " +
					 " JOIN corporativo.pessoa pessoa_ies " +
					 "	ON pessoa_ies.id_pessoa = ies.id_instituicao_ensino " +
					 " WHERE 1=1 ";
				
		if(whereIes)
			sql += "AND ies.id_instituicao_ensino = :idIes ";
		
		if(wherePrograma)
			sql += "AND programa.id_programa = :idPrograma ";
		
		if(wherePeriodo)
			sql += " AND (situacao.DT_SITUACAO_CURSO BETWEEN :dataInicio AND :dataFim) ";
		else if(dataInicio != null)
			sql += " AND :dataInicio <= situacao.DT_SITUACAO_CURSO ";
		else if(dataFim != null)
			sql += " AND situacao.DT_SITUACAO_CURSO <= :dataFim ";
		
		sql += " ORDER BY pessoa_ies.nm_pessoa ASC, programa.nm_programa ASC, situacao.ID_CURSO_SITUACAO DESC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if(!ValidatorUtil.isEmpty(dataInicio)&&!ValidatorUtil.isEmpty(dataFim)){
			q.setParameter("dataInicio", dataInicio, TemporalType.DATE);
			q.setParameter("dataFim", dataFim, TemporalType.DATE);
		}else{
			if(!ValidatorUtil.isEmpty(dataInicio))
				q.setParameter("dataInicio", dataInicio, TemporalType.DATE);
		}
		
		if(whereIes)
			q.setParameter("idIes", idIes);
		
		if(wherePrograma)
			q.setParameter("idPrograma", idPrograma);
		
		if(wherePeriodo){
			q.setParameter("dataInicio", dataInicio, TemporalType.DATE);
			q.setParameter("dataFim", dataFim, TemporalType.DATE);
		} else if(dataInicio != null){
			q.setParameter("dataInicio", dataInicio, TemporalType.DATE);
		} else if(dataFim != null){
			q.setParameter("dataFim", dataFim, TemporalType.DATE);
		}
		
		HashMap<InstituicaoEnsino, ArrayList<Programa>> mapa = new HashMap<InstituicaoEnsino, ArrayList<Programa>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			Programa programa = new Programa();
			programa.setCursos(new ArrayList<Curso>());

			SituacaoPrograma situacaoPrograma = new SituacaoPrograma();
			TipoSituacao tipoSituacaoProg = new TipoSituacao();
			
			Curso curso = new Curso();
			curso.setSituacoesCurso(new ArrayList<SituacaoCurso>());
			
			SituacaoCurso situacao = new SituacaoCurso();
			TipoSituacao tipo = new TipoSituacao();

			Long idInstituicao = ((BigDecimal) obj[i++]).longValue();
			String sgInstituicao = (String) obj[i++];
			String nmInstituicao = (String) obj[i++];
			
			InstituicaoEnsino instituicao = new InstituicaoEnsino();
			instituicao.setId(idInstituicao);
			instituicao.setSgInstituicaoEnsino(sgInstituicao);
			instituicao.setNmPessoa(nmInstituicao);
			
			programa.setId(((BigDecimal)obj[i++]).longValue());
			programa.setNome((String)obj[i++]);
			programa.setCodigo((String)obj[i++]);
			
			situacaoPrograma.setId(((BigDecimal)obj[i++]).longValue());
			
			tipoSituacaoProg.setId(((BigDecimal)obj[i++]).longValue());
			tipoSituacaoProg.setDenominacao((String)obj[i++]);
			situacaoPrograma.setTipoSituacao(tipoSituacaoProg);
			programa.setSituacaoPrograma(situacaoPrograma);
			
			curso.setId(((BigDecimal)obj[i++]).longValue());
			curso.setNome((String)obj[i++]);
			
			curso.getGrauAcademico().setId(parseLong(obj[i++]));
			curso.getGrauAcademico().setNome((String)obj[i++]);
			
			situacao.setId(((BigDecimal)obj[i++]).longValue());
			situacao.setDataAlteracaoSituacao((Date)obj[i++]);
			
			tipo.setId(((BigDecimal)obj[i++]).longValue());
			tipo.setDenominacao((String)obj[i++]);
			situacao.setTipoSituacao(tipo);
			
			if(tipo.isDesativado())
				curso.setDataDesativacao(findDataDesativacaoCurso(curso.getId()));
			
			if(!mapa.containsKey(instituicao))
				mapa.put(instituicao, new ArrayList<Programa>());
			
			if(!mapa.get(instituicao).contains(programa))
				mapa.get(instituicao).add(programa);
			
			int indexPrograma = mapa.get(instituicao).indexOf(programa); 
			if(!mapa.get(instituicao).get(indexPrograma).getCursos().contains(curso))
				mapa.get(instituicao).get(indexPrograma).getCursos().add(curso);
			
			int indexCurso = mapa.get(instituicao).get(indexPrograma).getCursos().indexOf(curso);
			if(!mapa.get(instituicao).get(indexPrograma).getCursos().get(indexCurso).getSituacoesCurso().contains(situacao))
				mapa.get(instituicao).get(indexPrograma).getCursos().get(indexCurso).getSituacoesCurso().add(situacao);
		}

		return mapa;
	}
	
	/**
	 * Retorna uma lista com todos os códios de curso de uma instituição de ensino
	 * @param idIes
	 * @return
	 */
	public List<String> findCodigosSNPGByIes(long idIes){
		
		String sql = 	" SELECT DISTINCT curso.cd_curso_snpg " +
						
						" FROM PPG_GESTAO.programa_instituicao_ensino progies " +
						" JOIN PPG_GESTAO.programa_ppg prog  ON progies.id_programa = prog.id_programa " +
						" JOIN CURSO.curso_ppg curso ON prog.id_programa = curso.id_programa " +
						
						" WHERE id_instituicao_ensino = :idIes ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idIes", idIes);
		
		@SuppressWarnings("unchecked")
		List<String> lista = q.getResultList();
		
		return lista;
	}
	
	/**
	 * Retorna o ID do documento associado ao {@link Curso}
	 * @param idCurso
	 * @return
	 */
	public Date findInicioFuncionamentoByIdPrograma(long idPrograma){
		try {
			String sql = " SELECT min(DT_FUNCIONAMENTO_PREVISTA) " +
						" FROM CURSO.CURSO_PPG curso " + 
						" JOIN PPG_GESTAO.PROGRAMA_PPG programa ON " + 
						" programa.ID_PROGRAMA = CURSO.ID_PROGRAMA " + 
						" JOIN PPG_GESTAO.CURSO_SITUACAO sit ON "+ 
						" sit.ID_CURSO_SITUACAO = curso.ID_CURSO_SITUACAO_ATUAL " + 
						" WHERE programa.ID_PROGRAMA = :idPrograma " + 
						" AND sit.ID_TIPO_SITUACAO != :idSituacao";
						
			Query q = getEntityManager().createNativeQuery(sql);
			
			q.setParameter("idPrograma", idPrograma);
			q.setParameter("idSituacao", TipoSituacao.DESATIVADO);
			
			return parseDate(q.getSingleResult());
			
		}catch (NoResultException e) {
			
			return null;
			
		}
		
	}
	/**
	 * Retorna o ID do documento associado ao {@link Curso}
	 * @param idCurso
	 * @return
	 */
	public Long findIdArquivoById(long idCurso){
		
		String sql = " SELECT id_documento " +
					 " FROM CURSO.curso_ppg " +
					 " WHERE id_curso = :idCurso ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idCurso", idCurso);
		
		long idRetorno = 0;
		
		try {
			
			BigDecimal idDoc = (BigDecimal)q.getSingleResult();
			if(idDoc != null){
				idRetorno = idDoc.longValue();
			}
			
		} catch (NoResultException e) {
			//Faz nada
		}
		
		return idRetorno;
	}
	
	/**
	 * Método que retorna o ultimo CTC da proposta de curso
	 * @param id
	 * @return string
	 */
	public String findUltimoCTC(Long id){
		
		String select = " SELECT 	AV.NM_ETAPA_AVALIACAO AS ULT_CTC ";
		String hql = 	" FROM	CURSO.CURSO_PPG C " +
						" INNER JOIN PPG_GESTAO.PROGRAMA_PPG PG" +
						" ON PG.ID_PROGRAMA = C.ID_PROGRAMA " +
						" INNER JOIN PPG_PCN.PROP_PROGRAMA P " +
						" ON	C.ID_PROP_PROGRAMA = P.ID_PROP_PROGRAMA " +
						" INNER JOIN (" +
						"				SELECT MAX(contexto.ID_CONTEXTO_AVALIACAO) AS MAX_CONTEXTO, " +
						"					   proposta.ID_PROP_PROGRAMA AS ID_PROPOSTA " +
						"				FROM PPG_AVALIACAO.CONTEXTO_AVALIACAO contexto " +
						"					JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA entidade ON entidade.ID_CONTEXTO_AVALIACAO = contexto.ID_CONTEXTO_AVALIACAO " +
						"					JOIN PPG_PCN.PROP_PROGRAMA proposta on proposta.ID_PROP_PROGRAMA = entidade.ID_PROP_PROGRAMA " +
						"					JOIN PPG_PCN.PROP_SITUACAO situacao ON situacao.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA " +
						"						AND ID_PROP_TP_SITUACAO IN (:analisadoCTC,:reconsideracaoCTC) " +
						"				WHERE (situacao.DH_CADASTRO BETWEEN contexto.DH_INICIO_CONTEXTO AND contexto.DH_FIM_CONTEXTO) " +
						"				GROUP BY proposta.ID_PROP_PROGRAMA " +
						"			) ultimoContexto ON ultimoContexto.ID_PROPOSTA = P.ID_PROP_PROGRAMA " +
						" INNER JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA EAP " +
						" ON	P.ID_PROP_PROGRAMA = EAP.ID_PROP_PROGRAMA " +
						" 	AND EAP.ID_CONTEXTO_AVALIACAO = ultimoContexto.MAX_CONTEXTO  " +
						" INNER JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO CA " +
						" ON EAP.ID_CONTEXTO_AVALIACAO = CA.ID_CONTEXTO_AVALIACAO " +
						" INNER JOIN PPG_AVALIACAO.ETAPA_AVALIACAO AV " +
						" ON CA.ID_ETAPA_AVALIACAO = AV.ID_ETAPA_AVALIACAO " +
						" WHERE	AV.ID_TP_ETAPA = :homologacaoCtc " +
						" AND		C.ID_CURSO = :idCurso ";
		Query q = getEntityManager().createNativeQuery(select + hql);
		q.setParameter("analisadoCTC", FacadeFabricaDominio.getFabricaPcn().newTipoSituacaoProposta().ANALISADA_CTC());
		q.setParameter("reconsideracaoCTC", FacadeFabricaDominio.getFabricaPcn().newTipoSituacaoProposta().RECONSIDERACAO_ANALISADA_CTC());
		q.setParameter("homologacaoCtc", FacadeFabricaDominio.getFabricaAvaliacao().newTipoEtapa().getHomologacaoCTC());
		q.setParameter("idCurso", id);
		
		String result = "";
		if (q.getResultList().size() > 0) {
			result = (String) q.getSingleResult();
		}
		
		return result;
		
	}
	
	
	/**
	 * Retorna os cursos que filtrado por ies, programa ou grau academico
	 * @param idIes
	 * @param idPrograma
	 * @param idGrauAcademico
	 * @param idsCurso
	 * @param paginacao
	 * @return
	 */
	public List<Curso> findByIesProgramaGrauAcademico(long idIes, List<Long> idsPrograma, long idGrauAcademico, long idEtapa, List<Long> idsCurso,
			long idAreaBasica, long idAreaAvaliacao, Collection<String> conceitos, long situacaoPrograma, long idModalidade, 
			boolean somenteProgramaEmRede, boolean minterDinter,PaginacaoListagem paginacao) {
		
		boolean whereIes = !ValidatorUtil.isEmpty(idIes);
		boolean wherePrograma = !ValidatorUtil.isEmpty(idsPrograma);
		boolean whereGrauAcademico = !ValidatorUtil.isEmpty(idGrauAcademico);
		boolean whereEtapa = ValidatorUtil.isNotEmpty(idEtapa);
		boolean whereAreaBasica = idAreaBasica > 0;
		boolean whereAreaAvaliacao = idAreaAvaliacao > 0;
		boolean whereConceitos = isNotEmpty(conceitos);
		boolean whereSituacaoPrograma = situacaoPrograma > 0;
		boolean whereModalidade = idModalidade > 0;
		
		String select = " SELECT curso_ppg.id_curso, curso_ppg.nm_curso, curso_ppg.DT_RECOMENDACAO, " +
						" grau.id_grau_academico, grau.nm_grau_academico, " +
						" programa.id_programa, programa.nm_programa, programa.CD_PROGRAMA_PPG, " +
						" ies.id_instituicao_ensino, ies.sg_instituicao_ensino, " +
						" pessoaies.nm_pessoa ";
		
		String hql = 	" FROM ppg_gestao.programa_instituicao_ensino pies " +
						" JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = pies.id_programa " +
						" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = pies.id_instituicao_ensino " +
						" JOIN corporativo.pessoa pessoaies ON pessoaies.id_pessoa = ies.id_instituicao_ensino " +
						" JOIN curso.curso_ppg curso_ppg ON curso_ppg.id_programa = programa.id_programa " +
						" JOIN curso.curso curso ON curso.id_curso = curso_ppg.id_curso " +
						" JOIN ppg_gestao.programa_situacao psituacao ON psituacao.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL " +
						" JOIN corporativo.grau_academico grau ON curso_ppg.id_grau_academico = grau.id_grau_academico "+
						" JOIN ppg_gestao.TP_SITUACAO_CURSO_PROGRAMA  tipoSit on tiposit.id_tp_situacao_curso_programa = psituacao.ID_TP_SITUACAO_PROGRAMA " +
						" JOIN PPG_GESTAO.programa_modalidade progModalidade on progModalidade.ID_PROGRAMA_MODALIDADE = programa.id_programa_modalidade " +
						" JOIN corporativo.area_conhecimento area on area.id_area_conhecimento = programa.id_area_conhecimento_atual "+
						" JOIN corporativo.area_avaliacao areaAv on areaav.id_area_avaliacao = area.id_area_avaliacao ";
		
		
		if (whereEtapa)
			hql += "	JOIN PPG_PCN.PROP_PROGRAMA proposta ON proposta.ID_PROP_PROGRAMA = curso_ppg.ID_PROP_PROGRAMA " +
				   "	JOIN (" +
				   "			SELECT MAX(contexto.ID_CONTEXTO_AVALIACAO) AS MAX_CONTEXTO, " +
				   "				   proposta.ID_PROP_PROGRAMA AS ID_PROPOSTA " +
				   "			FROM PPG_AVALIACAO.CONTEXTO_AVALIACAO contexto " +
				   "				JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA entidade ON entidade.ID_CONTEXTO_AVALIACAO = contexto.ID_CONTEXTO_AVALIACAO " +
				   "				JOIN PPG_PCN.PROP_PROGRAMA proposta on proposta.ID_PROP_PROGRAMA = entidade.ID_PROP_PROGRAMA " +
				   "				JOIN PPG_PCN.PROP_SITUACAO situacao ON situacao.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA " +
				   "					AND ID_PROP_TP_SITUACAO IN (:analisadaCTC,:reconsideracaoCTC) " +
				   "			WHERE (situacao.DH_CADASTRO BETWEEN contexto.DH_INICIO_CONTEXTO AND contexto.DH_FIM_CONTEXTO) " +
				   "			GROUP BY proposta.ID_PROP_PROGRAMA " +
				   "		) ultimoContexto ON ultimoContexto.ID_PROPOSTA = proposta.ID_PROP_PROGRAMA " +
				   "	JOIN PPG_AVALIACAO.ENTIDADE_AVALIATIVA_PROPOSTA entidade ON entidade.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA " +
				   "		AND entidade.ID_CONTEXTO_AVALIACAO = ultimoContexto.MAX_CONTEXTO " +
				   "	JOIN PPG_AVALIACAO.CONTEXTO_AVALIACAO contexto ON contexto.ID_CONTEXTO_AVALIACAO = entidade.ID_CONTEXTO_AVALIACAO " +
				   "	JOIN PPG_AVALIACAO.ETAPA_AVALIACAO etapa ON etapa.ID_ETAPA_AVALIACAO = contexto.ID_ETAPA_AVALIACAO ";
		
		if (minterDinter)
			hql += " JOIN PPG_GESTAO.MINTER_DINTER minterDinter on minterDinter.ID_PROGRAMA_INSTITUICAO_ENSINO = pies.ID_PROGRAMA_INSTITUICAO_ENSINO ";
		
		hql += " WHERE pies.IN_IES_PRINCIPAL = :iesPrincipal ";
		
		if(idsCurso != null && !idsCurso.isEmpty())
			hql += " AND " + SQLUtil.gerarStringNotIn("curso_ppg.id_curso", idsCurso);
		
		if(whereIes)
			hql += " AND ies.id_instituicao_ensino = :idIesBusca ";
		
		if(wherePrograma){
			hql += " AND " + SQLUtil.gerarStringIn("programa.id_programa ", idsPrograma);
		}
		if(whereGrauAcademico)
			hql += " AND grau.id_grau_academico = :idGrauAcademico ";
		
		if(whereEtapa)
			hql += " AND etapa.ID_ETAPA_AVALIACAO = :idEtapa ";
		
		if (whereAreaBasica) 
			hql +=" AND area.id_area_conhecimento = :idAreaBasica ";
		
		if (whereAreaAvaliacao) 
			hql +=" AND areaAv.id_area_avaliacao = :idAreaAvaliacao ";
		
		if (whereConceitos)
			hql +=	" AND programa.id_programa IN ( " +
						"	SELECT DISTINCT vwconceito.id_programa " +
						"	FROM curso.vw_curso_conceito vwconceito " +
						"	WHERE " + SQLUtil.gerarStringInAsString("vwconceito.cs_conceito", conceitos) +
						" ) ";
		if (whereSituacaoPrograma) 
			hql += " AND tipoSit.ID_TP_SITUACAO_CURSO_PROGRAMA = :situacaoPrograma ";
		
		if (whereModalidade) 
			hql +=" AND  progModalidade.ID_PROGRAMA_MODALIDADE = :idModalidade ";
		
		if(somenteProgramaEmRede){
			hql += 	" AND EXISTS ( " +
						"	SELECT 1 " +
						"	FROM ppg_gestao.programa_instituicao_ensino rede " +
						" 	JOIN PPG_GESTAO.PROGRAMA_IES_PERIODO periodo ON periodo.id_programa_ies_periodo = rede.id_programa_ies_periodo "+
						"	WHERE (periodo.DH_FIM IS NULL OR periodo.DH_FIM > SYSDATE ) " +
						"	AND rede.id_programa = programa.id_programa " +
						"	HAVING COUNT(DISTINCT rede.id_instituicao_ensino) > 1 " +
						" ) ";
		}
		hql += " order by curso_ppg.nm_curso ";
		
		Query q = getEntityManager().createNativeQuery(select + hql);
		q.setParameter("iesPrincipal", Boolean.TRUE);
		
		if(whereIes)
			q.setParameter("idIesBusca", idIes);
		
		if(whereGrauAcademico)
			q.setParameter("idGrauAcademico", idGrauAcademico);
		
		long analisada_ctc = FacadeFabricaDominio.getFabricaPcn().newTipoSituacaoProposta().ANALISADA_CTC();
		long reconsideracao_analisada_ctc = FacadeFabricaDominio.getFabricaPcn().newTipoSituacaoProposta().RECONSIDERACAO_ANALISADA_CTC();
		
		if(whereEtapa) {
			q.setParameter("analisadaCTC", analisada_ctc);
			q.setParameter("reconsideracaoCTC", reconsideracao_analisada_ctc);
			q.setParameter("idEtapa", idEtapa);
		}

		if(whereAreaBasica)
			q.setParameter("idAreaBasica", idAreaBasica);
		if(whereAreaAvaliacao)
			q.setParameter("idAreaAvaliacao", idAreaAvaliacao);
		if(whereSituacaoPrograma) 	
			q.setParameter("situacaoPrograma",  situacaoPrograma);
		if(whereModalidade) 	
			q.setParameter("idModalidade",  idModalidade);
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery(" SELECT COUNT(DISTINCT curso_ppg.id_curso) " + hql);
			count.setParameter("iesPrincipal", Boolean.TRUE);
			
			if(whereIes)
				count.setParameter("idIesBusca", idIes);
		
			if(whereGrauAcademico)
				count.setParameter("idGrauAcademico", idGrauAcademico);
			
			if(whereEtapa) {
				count.setParameter("analisadaCTC", analisada_ctc);
				count.setParameter("reconsideracaoCTC", reconsideracao_analisada_ctc);
				count.setParameter("idEtapa", idEtapa);
			}
			if(whereAreaBasica)
				count.setParameter("idAreaBasica", idAreaBasica);
			if(whereAreaAvaliacao)
				count.setParameter("idAreaAvaliacao", idAreaAvaliacao);
			if(whereSituacaoPrograma) 	
				count.setParameter("situacaoPrograma",  situacaoPrograma);
			if(whereModalidade) 	
				count.setParameter("idModalidade",  idModalidade);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}

		List<Curso> cursos = new ArrayList<Curso>();

		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		for(Object[] obj: result){
			int i = 0;

			Curso c = new Curso();
			c.setPrograma(new Programa());
			c.getPrograma().setIesPrincipal(new InstituicaoEnsino());
			
			c.setId(((BigDecimal)obj[i++]).longValue());
			c.setNome((String)obj[i++]);
			c.setDataRecomendacao((Date) obj[i++]);
			
			c.getGrauAcademico().setId(((BigDecimal)obj[i++]).longValue());
			c.getGrauAcademico().setNome((String)obj[i++]);

			c.getPrograma().setId(((BigDecimal)obj[i++]).longValue());
			c.getPrograma().setNome((String)obj[i++]);
			c.getPrograma().setCodigo((String)obj[i++]);
			c.getPrograma().getIesPrincipal().setId(((BigDecimal)obj[i++]).longValue());
			c.getPrograma().getIesPrincipal().setSgInstituicaoEnsino((String)obj[i++]);
			c.getPrograma().getIesPrincipal().setNmPessoa((String)obj[i++]);
			
			cursos.add(c);
		}
		
		return cursos;
	}
	
	/**
	 * Método responsável por recuperar um map com os {@link Curso} auxiliares
	 * 
	 * @param idsPrograma
	 * @return
	 */
	public Map<Programa ,List<Curso>> findCursoComConceitoByPrograma(List<Long> idsPrograma) {
		
		String sql = 	" SELECT DISTINCT curso.id_curso, curso.ID_PROGRAMA, " +
						" grau.id_grau_academico, grau.nm_grau_academico, " +
						" curso.fc_curso_conceito(curso.id_curso) as NOTA_CONCEITO " +
						" FROM curso.curso_ppg curso " +
						" JOIN corporativo.grau_academico grau ON grau.id_grau_academico = curso.id_grau_academico " +
						" WHERE " + SQLUtil.gerarStringIn("curso.id_programa",idsPrograma);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		Map<Programa, List<Curso>> mapaCursos = new HashMap<Programa, List<Curso>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();	
		for (Object[] obj : lista) {
			
			int j = 0;
			
			Curso curso = new Curso(parseLong(obj[j++]));
			curso.setPrograma(new Programa(parseLong(obj[j++])));
			curso.setGrauAcademico(new GrauAcademico(parseLong(obj[j++])));
			curso.getGrauAcademico().setNome(parseString(obj[j++]));
			curso.setCursoConceito(new CursoConceito());
			curso.getCursoConceito().setCurso(curso);
			curso.getCursoConceito().setCsConceito(parseString(obj[j++]));
			curso.setCsConceito(curso.getCursoConceito().getCsConceito());

			if(!mapaCursos.containsKey(curso.getPrograma())){
				List<Curso> listaCurso = new ArrayList<Curso>();
				listaCurso.add(curso);
				mapaCursos.put(curso.getPrograma(), listaCurso);
			}else{
				List<Curso> listaCurso = mapaCursos.get(curso.getPrograma());
				listaCurso.add(curso);
			}
		}		
		
		return mapaCursos;
		
	}

	public Map<Programa ,List<Curso>> findCursoComConceitoByProgramaOrderByDataFuncionamento(List<Long> idsPrograma) {

		String sql = 	" SELECT DISTINCT curso.id_curso, curso.ID_PROGRAMA, " +
				" grau.id_grau_academico, grau.nm_grau_academico, " +
				" curso.fc_curso_conceito(curso.id_curso) as NOTA_CONCEITO, " +
				" curso.DT_FUNCIONAMENTO_PREVISTA " +
				" FROM curso.curso_ppg curso " +
				" JOIN corporativo.grau_academico grau ON grau.id_grau_academico = curso.id_grau_academico " +
				" WHERE " + SQLUtil.gerarStringIn("curso.id_programa",idsPrograma) +
				" ORDER BY curso.DT_FUNCIONAMENTO_PREVISTA desc ";

		Query q = getEntityManager().createNativeQuery(sql);

		Map<Programa, List<Curso>> mapaCursos = new HashMap<Programa, List<Curso>>();

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {

			int j = 0;

			Curso curso = new Curso(parseLong(obj[j++]));
			curso.setPrograma(new Programa(parseLong(obj[j++])));
			curso.setGrauAcademico(new GrauAcademico(parseLong(obj[j++])));
			curso.getGrauAcademico().setNome(parseString(obj[j++]));
			curso.setCursoConceito(new CursoConceito());
			curso.getCursoConceito().setCurso(curso);
			curso.getCursoConceito().setCsConceito(parseString(obj[j++]));
			curso.setCsConceito(curso.getCursoConceito().getCsConceito());

			if(!mapaCursos.containsKey(curso.getPrograma())){
				List<Curso> listaCurso = new ArrayList<Curso>();
				listaCurso.add(curso);
				mapaCursos.put(curso.getPrograma(), listaCurso);
			}else{
				List<Curso> listaCurso = mapaCursos.get(curso.getPrograma());
				listaCurso.add(curso);
			}
		}

		return mapaCursos;

	}
	
	/**
	 * Retorna um mapa com os conceitos dos cursos passadas como parâmetro.
	 * @param idsCursos
	 * @return
	 */
	public Map<Long, String> findMapaCursoConceito(List<Curso> cursos){
		
		String sql = " SELECT DISTINCT " +
					 " curso.id_curso, " +
					 " curso.fc_curso_conceito(curso.id_curso) as NOTA_CONCEITO " +
					 " FROM curso.curso_ppg curso " +
					 " WHERE " + SQLUtil.gerarStringInPersistDB("curso.id_curso", cursos);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		Map<Long, String> retorno = new HashMap<Long, String>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		for(Object[] obj: result){
			retorno.put(parseLong(obj[0]), parseString(obj[1]));
		}
		
		return retorno;
	}
	
	/**
	 * Método que retorna um mapa contendo o id do programa como chave e os cursos com seus respectivos conceitos em uma lista como valor.
	 * @param idsPpg
	 * @return
	 */
	public Map<Long, List<Curso>> buscarCursosConceitoByPrograma(List<Programa> ppgs) {
		
		String sql = " SELECT DISTINCT " +
					 "  curso.id_programa, curso.id_curso, curso.id_grau_academico, " + 
					 " 	curso.fc_curso_conceito(curso.id_curso) as NOTA_CONCEITO " +
					 " FROM curso.curso_ppg curso " +
					 " WHERE " + SQLUtil.gerarStringInPersistDB("curso.id_programa", ppgs);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		Map<Long, List<Curso>> retorno = new HashMap<Long, List<Curso>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		for(Object[] obj: result){
			
			int i = 0;
			
			long idPrograma = parseLong(obj[i++]);
			
			if(isEmpty(retorno.get(idPrograma))){
				retorno.put(idPrograma, new ArrayList<Curso>());
			}
			
			Curso c = new Curso();
			c.setId(parseLong(obj[i++]));
			c.setGrauAcademico(new GrauAcademico(parseLong(obj[i++])));
			c.setCsConceito(parseString(obj[i++]));
			
			retorno.get(idPrograma).add(c);
		}
		
		return retorno;
	}
	
	/**
	 * Responsável por recuperar todos os {@link Curso} ativos dos programa
	 * 
	 * @param idPrograma
	 * @return
	 */
	public Map<Programa,List<Curso>> findAtivosByProgramas(List<Long> idsPrograma, boolean naoEmDesativacao) {	
		String hql = "SELECT c.id, c.nome, p.id, c.grauAcademico, c.inicioFuncionamento, c.dhUltimaAlteracao, c.situacaoCurso" +
				" FROM Curso c " +
				" INNER JOIN c.programa p " +
				" WHERE " +SQLUtil.gerarStringIn("p.id", idsPrograma) +
				"	AND c.situacaoCurso.tipoSituacao.id != " + TipoSituacao.DESATIVADO + " ";
		if(naoEmDesativacao)
			hql += " AND c.situacaoCurso.tipoSituacao.id != " + TipoSituacao.EM_DESATIVACAO + " "; 
		
		Query q = getEntityManager().createQuery(hql);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		Map<Programa,List<Curso>> cursos = new HashMap<Programa,List<Curso>>();
		
		for(Object[] obj: lista){
			int i = 0;
			
			Curso c = new Curso();
			c.setId((Long)obj[i++]);
			c.setNome((String)obj[i++]);
			c.setPrograma(new Programa(parseLong(obj[i++])));
			c.setGrauAcademico((GrauAcademico)obj[i++]);
			c.setInicioFuncionamento((Date)obj[i++]);
			c.setDhUltimaAlteracao((Date)obj[i++]);
			c.setSituacaoCurso((SituacaoCurso)obj[i++]);
			
			if (!cursos.containsKey(c.getPrograma()))
				cursos.put(c.getPrograma(), new ArrayList<Curso>());
			
			cursos.get(c.getPrograma()).add(c);
		}
		
		return cursos;
	}
	
	public List<Curso> findById(List<Long> idCursos){
		
		String sql = " SELECT curso.ID_CURSO, " +
					 "		  curso.NM_CURSO, " +
					 "        curso.id_prop_programa, " +
					 "		  curso.CD_CURSO_SNPG, " +
					 "		  grau.ID_GRAU_ACADEMICO, " +
					 "		  grau.NM_GRAU_ACADEMICO " +
					 " FROM CURSO.CURSO_PPG curso " +
					 "	JOIN CORPORATIVO.GRAU_ACADEMICO grau ON grau.ID_GRAU_ACADEMICO = curso.ID_GRAU_ACADEMICO " +
					 " WHERE " + SQLUtil.gerarStringIn("curso.ID_CURSO", idCursos);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		List<Curso> result = new ArrayList<>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			int i = 0;
			
			Curso c = new Curso(parseLong(obj[i++]));
			c.setNome(parseString(obj[i++]));
			c.setIdProposta(parseLong(obj[i++]));
			c.setCodigo(parseString(obj[i++]));
			c.setGrauAcademico(new GrauAcademico(parseLong(obj[i++]), parseString(obj[i++])));
			
			result.add(c);
		}
		
		return result;
	}
	
	public Curso findById(long idCurso){
		List<Curso> resultado = findById(Arrays.asList(idCurso));
		if (ValidatorUtil.isNotEmpty(resultado))
			return resultado.get(0);
		
		return null;
	}
	
	public List<Curso> findConceitosByCursos(Set<Long> idsCursos) {
		String sql = "SELECT curso.ID_CURSO, conceito.CS_CONCEITO, conceito.DS_ORIGEM_CONCEITO, c.ID_GRAU_ACADEMICO " + 
				"FROM CURSO.CURSO curso " +
				"JOIN CURSO.CURSO_PPG c ON c.ID_CURSO = curso.ID_CURSO " + 
				"JOIN CURSO.CURSO_CONCEITO conceito ON conceito.ID_CURSO = curso.ID_CURSO " + 
				"JOIN ( " + 
				"    SELECT ID_CURSO, MAX(DH_CADASTRO) MAX_ANO_BASE " + 
				"    FROM CURSO.CURSO_CONCEITO " + 
				"    GROUP BY ID_CURSO " + 
				"    ) maxCC ON maxCC.ID_CURSO = conceito.ID_CURSO " +
				" AND maxCC.MAX_ANO_BASE = conceito.DH_CADASTRO " +
				" WHERE " + SQLUtil.gerarStringIn("curso.ID_CURSO", idsCursos);
		
		Query q = getEntityManager().createNativeQuery(sql);
		List<Curso> cursos = new ArrayList<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj: lista){
			int i = 0;
			
			Curso c = new Curso();
			c.setId(parseLong(obj[i++]));
			c.setCursoConceito(new CursoConceito());
			c.getCursoConceito().setCsConceito(parseString(obj[i++]));
			c.getCursoConceito().setOrigemConceito(parseString(obj[i++]));
			c.setGrauAcademico(new GrauAcademico(parseLong(obj[i++])));
			
			cursos.add(c);
		}
		
		return cursos;
	}
	
	public Date findDataPublicacaoRecursoByIdPropostaPrograma(Long idProposta) {
		try {
			String sql = "SELECT recurso.DT_PUBLICACAO" +
				" FROM PPG_AVALIACAO.RECURSO recurso  " + 
				" LEFT JOIN PPG_AVALIACAO.RECURSO_AVALIACAO_PROGRAMA recursoPrograma ON recursoPrograma.ID_RECURSO_AVALIACAO_PROGRAMA = recurso.ID_RECURSO " +
				" LEFT JOIN PPG_AVALIACAO.RECURSO_AVALIACAO_PROPOSTA recursoProposta ON recursoProposta.ID_RECURSO_AVALIACAO_PROPOSTA = recurso.ID_RECURSO " +
				"	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProposta ON fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA = recursoProposta.ID_FICHA_AVALIACAO_PROPOSTA  " + 
				"	JOIN PPG_PCN.PROP_PROGRAMA proposta ON proposta.ID_PROP_PROGRAMA = fichaProposta.ID_PROP_PROGRAMA  " + 
				"	LEFT JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = proposta.ID_PROGRAMA  " + 
				"	JOIN PPG_PCN.PROP_PROGRAMA_IES propIes ON propIes.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA  " + 
				"	AND propIes.IN_IES_PRINCIPAL = :principal  " + 
				"	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = propIes.ID_INSTITUICAO_ENSINO  " + 
				"	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO  " + 
				"	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = proposta.ID_PROGRAMA_MODALIDADE  " + 
				"	JOIN CORPORATIVO.AREA_AVALIACAO areaA ON areaA.ID_AREA_AVALIACAO = proposta.ID_AREA_AVALIACAO  " + 
				"WHERE proposta.ID_PROP_PROGRAMA = :idProposta"; 

			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("principal", Boolean.TRUE);
			q.setParameter("idProposta", idProposta);
			
			return (Date) q.getSingleResult();
		} catch (NoResultException e) {
			return null;
		}
	}
	public String findNumeroSEIRecursoByIdProgramaAndProposta(long idPrograma, Long idProposta) {
		try {
			String sql =" SELECT CD_PROCESSO_SEI " + 
					  " FROM PPG_AVALIACAO.RECURSO recurso " + 
					  " 	LEFT JOIN PPG_AVALIACAO.RECURSO_AVALIACAO_PROPOSTA recursoProposta ON recursoProposta.ID_RECURSO_AVALIACAO_PROPOSTA = recurso.ID_RECURSO " + 
					  " 	LEFT JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProposta ON fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA = recursoProposta.ID_FICHA_AVALIACAO_PROPOSTA " + 
					  " 	LEFT JOIN PPG_PCN.PROP_PROGRAMA proposta ON proposta.ID_PROP_PROGRAMA = fichaProposta.ID_PROP_PROGRAMA " + 
					  " 	LEFT JOIN PPG_AVALIACAO.RECURSO_AVALIACAO_PROGRAMA recursoPrograma ON recursoPrograma.ID_RECURSO_AVALIACAO_PROGRAMA = recurso.ID_RECURSO " + 
					  " 	LEFT JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma ON fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA = recursoPrograma.ID_FICHA_AVALIACAO_PROGRAMA " +   
					  " WHERE 1=1 " + 
					  " AND fichaPrograma.ID_PROGRAMA = :idPrograma " +
					  " OR proposta.ID_PROP_PROGRAMA = :idProposta ";

			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idPrograma", idPrograma);
			q.setParameter("idProposta", idProposta);
			
			@SuppressWarnings("unchecked")
			List<Object> listaResult = q.getResultList();
			if(listaResult.size()>0)
				return (String) listaResult.get(0);

			return null; 
			
		} catch (NoResultException e) {
			return null;
		}
	}
	public List<String> findListaNumeroSEIRecursoByIdProgramaAndProposta(long idPrograma, Long idProposta) {
		try {
			String sql =" SELECT CD_PROCESSO_SEI " + 
					  " FROM PPG_AVALIACAO.RECURSO recurso " + 
					  " 	LEFT JOIN PPG_AVALIACAO.RECURSO_AVALIACAO_PROPOSTA recursoProposta ON recursoProposta.ID_RECURSO_AVALIACAO_PROPOSTA = recurso.ID_RECURSO " + 
					  " 	LEFT JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProposta ON fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA = recursoProposta.ID_FICHA_AVALIACAO_PROPOSTA " + 
					  " 	LEFT JOIN PPG_PCN.PROP_PROGRAMA proposta ON proposta.ID_PROP_PROGRAMA = fichaProposta.ID_PROP_PROGRAMA " + 
					  " 	LEFT JOIN PPG_AVALIACAO.RECURSO_AVALIACAO_PROGRAMA recursoPrograma ON recursoPrograma.ID_RECURSO_AVALIACAO_PROGRAMA = recurso.ID_RECURSO " + 
					  " 	LEFT JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma ON fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA = recursoPrograma.ID_FICHA_AVALIACAO_PROGRAMA " +   
					  " WHERE 1=1 " + 
					  " AND fichaPrograma.ID_PROGRAMA = :idPrograma " +
					  " OR proposta.ID_PROP_PROGRAMA = :idProposta ";

			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idPrograma", idPrograma);
			q.setParameter("idProposta", idProposta);
			
			@SuppressWarnings("unchecked")
			List<String> listaResult = q.getResultList();
			if(listaResult.size()>0)
				return listaResult;

			return null; 
			
		} catch (NoResultException e) {
			return null;
		}
	}
	public String findNumeroSEIRecursoByIdPropostaPrograma(Long idProposta) {
		try {
			String sql = "SELECT recurso.CD_PROCESSO_SEI " +
					" FROM PPG_AVALIACAO.RECURSO recurso  " + 
					"	JOIN PPG_AVALIACAO.RECURSO_AVALIACAO_PROPOSTA recursoProposta ON recursoProposta.ID_RECURSO_AVALIACAO_PROPOSTA = recurso.ID_RECURSO  " + 
					"	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProposta ON fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA = recursoProposta.ID_FICHA_AVALIACAO_PROPOSTA  " + 
					"	JOIN PPG_PCN.PROP_PROGRAMA proposta ON proposta.ID_PROP_PROGRAMA = fichaProposta.ID_PROP_PROGRAMA  " + 
					"	LEFT JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = proposta.ID_PROGRAMA  " + 
					"	JOIN PPG_PCN.PROP_PROGRAMA_IES propIes ON propIes.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA  " + 
					"	AND propIes.IN_IES_PRINCIPAL = :principal  " + 
					"	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = propIes.ID_INSTITUICAO_ENSINO  " + 
					"	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO  " + 
					"	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = proposta.ID_PROGRAMA_MODALIDADE  " + 
					"	JOIN CORPORATIVO.AREA_AVALIACAO areaA ON areaA.ID_AREA_AVALIACAO = proposta.ID_AREA_AVALIACAO  " + 
				"WHERE proposta.ID_PROP_PROGRAMA = :idProposta"; 	
		
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("principal", Boolean.TRUE);
			q.setParameter("idProposta", idProposta);
			
			return (String) q.getSingleResult();
		} catch (NoResultException e) {
			return null;
		}
	}

	public String findNumeroProcessoSeiAtualizadoByProgramaAndProposta(Long idPrograma, Long idProposta) {
		try {
			String sql =
					"SELECT informacaoAdicional.CD_PROCESSO_SEI " +
							"FROM PPG_AVALIACAO.RECURSO_INFORMACAO_ADICIONAL informacaoAdicional " +
							"WHERE informacaoAdicional.CD_PROCESSO_SEI IS NOT NULL " +
							"  AND informacaoAdicional.ID_RECURSO = ( " +
							"      SELECT recurso.ID_RECURSO " +
							"      FROM PPG_AVALIACAO.RECURSO recurso " +
							"      LEFT JOIN PPG_AVALIACAO.RECURSO_AVALIACAO_PROPOSTA recursoProposta " +
							"ON recursoProposta.ID_RECURSO_AVALIACAO_PROPOSTA = recurso.ID_RECURSO " +
							"      LEFT JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProposta " +
							"ON fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA = recursoProposta.ID_FICHA_AVALIACAO_PROPOSTA " +
							"      LEFT JOIN PPG_PCN.PROP_PROGRAMA proposta " +
							"ON proposta.ID_PROP_PROGRAMA = fichaProposta.ID_PROP_PROGRAMA " +
							"      LEFT JOIN PPG_AVALIACAO.RECURSO_AVALIACAO_PROGRAMA recursoPrograma " +
							"ON recursoPrograma.ID_RECURSO_AVALIACAO_PROGRAMA = recurso.ID_RECURSO " +
							"      LEFT JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma " +
							"ON fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA = recursoPrograma.ID_FICHA_AVALIACAO_PROGRAMA " +
							"      WHERE 1=1 " +
							"        AND fichaPrograma.ID_PROGRAMA = :idPrograma " +
							"        OR proposta.ID_PROP_PROGRAMA = :idProposta " +
							"  ) " +
							"ORDER BY informacaoAdicional.NR_VERSAO DESC";

			Query q = getEntityManager().createNativeQuery(sql);
			q.setMaxResults(1);

			q.setParameter("idPrograma", idPrograma);
			q.setParameter("idProposta", idProposta);

			return  (String) q.getSingleResult();
		} catch (NoResultException nre) {
			return null;
		}
	}

	public Boolean findExistePortariaSuspensaoTemporariaCurso(Long idCurso){

		try {
			String sql = "select count(*) " +
					"      from ppg_gestao.PORTARIA portaria0_ " +
					"               inner join ppg_gestao.assunto_normativo assuntonor1_ " +
					"                          on portaria0_.id_assunto_normativo = assuntonor1_.id_assunto_normativo " +
					"               inner join ppg_gestao.tp_assunto_normativo tipoassunt2_ " +
					"                          on portaria0_.id_tp_assunto_normativo = tipoassunt2_.id_tp_assunto_normativo " +
					"               left outer join ppg_gestao.DETALHE_PORTARIA detalhes3_ on portaria0_.ID_PORTARIA = detalhes3_.ID_PORTARIA " +
					"               left outer join curso.curso_ppg curso4_ on detalhes3_.ID_CURSO = curso4_.id_curso " +
					"               left outer join curso.curso curso4_1_ on curso4_.id_curso = curso4_1_.id_curso " +
					"               left outer join ppg_gestao.PROGRAMA_PPG programa5_ on curso4_.ID_PROGRAMA = programa5_.ID_PROGRAMA " +
					"               left outer join ppg_gestao.programa_instituicao_ensino programasi6_ " +
					"                               on programa5_.ID_PROGRAMA = programasi6_.ID_PROGRAMA " +
					"               left outer join corporativo.instituicao_ensino instituica7_ " +
					"                               on programasi6_.id_instituicao_ensino = instituica7_.id_instituicao_ensino " +
					"               left outer join corporativo.pessoa_juridica instituica7_1_ " +
					"                               on instituica7_.id_instituicao_ensino = instituica7_1_.id_pessoa_juridica " +
					"               left outer join corporativo.pessoa instituica7_2_ " +
					"                               on instituica7_.id_instituicao_ensino = instituica7_2_.id_pessoa " +
					"      where 1 = 1  AND curso4_.ID_CURSO = :idCurso "
					//+ "AND  DT_PUBLICACAO <= sysdate "
					+ "AND assuntonor1_.ID_ASSUNTO_NORMATIVO = 304 ";  //Suspensão de PPG

			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idCurso", idCurso);

			int qtde = Integer.parseInt(""+q.getSingleResult());
				if(qtde > 0)
					return true;
				else
					return false;
		} catch (NoResultException e) {
			return null;
		}


	}
	
	public Date findDataPublicacaoPortariaSuspensaoTemporariaCurso(Long idCurso){

		try {
			String sql = "select DT_PUBLICACAO " +
					"      from ppg_gestao.PORTARIA portaria0_ " +
					"               inner join ppg_gestao.assunto_normativo assuntonor1_ " +
					"                          on portaria0_.id_assunto_normativo = assuntonor1_.id_assunto_normativo " +
					"               inner join ppg_gestao.tp_assunto_normativo tipoassunt2_ " +
					"                          on portaria0_.id_tp_assunto_normativo = tipoassunt2_.id_tp_assunto_normativo " +
					"               left outer join ppg_gestao.DETALHE_PORTARIA detalhes3_ on portaria0_.ID_PORTARIA = detalhes3_.ID_PORTARIA " +
					"               left outer join curso.curso_ppg curso4_ on detalhes3_.ID_CURSO = curso4_.id_curso " +
					"               left outer join curso.curso curso4_1_ on curso4_.id_curso = curso4_1_.id_curso " +
					"               left outer join ppg_gestao.PROGRAMA_PPG programa5_ on curso4_.ID_PROGRAMA = programa5_.ID_PROGRAMA " +
					"               left outer join ppg_gestao.programa_instituicao_ensino programasi6_ " +
					"                               on programa5_.ID_PROGRAMA = programasi6_.ID_PROGRAMA " +
					"               left outer join corporativo.instituicao_ensino instituica7_ " +
					"                               on programasi6_.id_instituicao_ensino = instituica7_.id_instituicao_ensino " +
					"               left outer join corporativo.pessoa_juridica instituica7_1_ " +
					"                               on instituica7_.id_instituicao_ensino = instituica7_1_.id_pessoa_juridica " +
					"               left outer join corporativo.pessoa instituica7_2_ " +
					"                               on instituica7_.id_instituicao_ensino = instituica7_2_.id_pessoa " +
					"      where 1 = 1  "
					+ "AND curso4_.ID_CURSO = :idCurso " 
					//AND  DT_PUBLICACAO <= sysdate "
					+ "AND assuntonor1_.ID_ASSUNTO_NORMATIVO = 304 ";

			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idCurso", idCurso);

			return (Date) q.getSingleResult();
		} catch (NoResultException e) {
			return null;
		}


	}
	
	/**
	 * Responsável por recuperar o último curso alterado {@link Curso} de um programa
	 * 
	 * @param idPrograma
	 * @return
	 */
	public String findUltimaAlteracaoCursoByPrograma(long idPrograma) {	
		String sql = " SELECT INITCAP(tscp.NM_TIPO_SITUACAO) "
				+ "  FROM CURSO.CURSO_PPG cr"
				+ " INNER JOIN PPG_GESTAO.CURSO_SITUACAO sitCur ON sitCur.ID_CURSO_SITUACAO = cr.ID_CURSO_SITUACAO_ATUAL "
				+ " INNER JOIN PPG_GESTAO.TP_SITUACAO_CURSO_PROGRAMA tscp ON tscp.ID_TP_SITUACAO_CURSO_PROGRAMA  = sitCur.ID_TIPO_SITUACAO  "
				+ " WHERE cr.ID_PROGRAMA = :idPrograma"
				+ "   AND sitCur.DH_ULTIMA_ALTERACAO = ( SELECT MAX(sitCurMax.DH_ULTIMA_ALTERACAO) "
				+ "                                        FROM CURSO.CURSO_PPG crMax "
				+ "                                       INNER JOIN PPG_GESTAO.CURSO_SITUACAO sitCurMax ON sitCurMax.ID_CURSO_SITUACAO = crMax.ID_CURSO_SITUACAO_ATUAL "
				+ "                                       WHERE crMax.ID_PROGRAMA = cr.ID_PROGRAMA "
				+ "                                     ) ";
				
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		
		Object descricaoUltimaAlteracaoDeTipo =q.getSingleResult();
		
		String ultimaAlteracao =  descricaoUltimaAlteracaoDeTipo != null ? (String)descricaoUltimaAlteracaoDeTipo : ""; 
				
		return ultimaAlteracao;
	}

}
