package br.gov.capes.sucupira.gestaoppg.dao;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.AssuntoNormativo;
import br.gov.capes.sucupira.gestaoppg.dominio.DetalhePortaria;
import br.gov.capes.sucupira.gestaoppg.dominio.Portaria;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoAssuntoNormativo;

/**
 * Responsável por realizar consultas referentes a detalhe de portaria
 * @author Jusabe Samuel
 *
 */
public class DetalhePortariaDao extends GenericDao{

	/**
	 * Consulta geral que torna os {@link DetalhePortaria}
	 * @param idPortaria
	 * @return
	 */
	public List<DetalhePortaria> findGeral(long idPortaria){

		String select = " SELECT DISTINCT detalhe.id, portaria.id, portaria.nrPortaria, " +
						" portaria.descricao, portaria.dataPubicacao, " +
						" assuntoNormativo.nome, tipoAssuntoNormativo.nome, " +
						" curso.id, curso.codigo, curso.nome, curso.dataRecomendacao, " +
						" grau.id, grau.nome, " +
						" programa.codigo, programa.nome, " +
						" ies.nmPessoa, ies.sgInstituicaoEnsino ";
		
		String hql = 	" FROM DetalhePortaria detalhe " +
						" JOIN detalhe.portaria portaria " +
						" JOIN portaria.assuntoNormativo assuntoNormativo " +
						" JOIN portaria.tipoAssuntoNormativo tipoAssuntoNormativo " +
						" JOIN detalhe.curso curso " +
						" JOIN curso.grauAcademico grau " +
						" JOIN curso.programa programa " +
						" JOIN programa.programasInstituicaoEnsino pies " +
						" JOIN pies.instituicaoEnsino ies " +
						
						" WHERE portaria.id = :idPortaria " +
						
						" ORDER BY assuntoNormativo.nome, TO_NUMBER(TRIM(portaria.nrPortaria)), curso.nome, grau.nome ";
		
		Query q = getEntityManager().createQuery(select + hql);
		q.setParameter("idPortaria", idPortaria);
		
		List<DetalhePortaria> detalhes = new ArrayList<DetalhePortaria>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			DetalhePortaria d = new DetalhePortaria();
			d.setPortaria(new Portaria());
			d.getPortaria().setAssuntoNormativo(new AssuntoNormativo());
			d.getPortaria().setTipoAssuntoNormativo(new TipoAssuntoNormativo());
			d.setCurso(new Curso());
			d.getCurso().setPrograma(new Programa());
			d.getCurso().getPrograma().setIesPrincipal(new InstituicaoEnsino());	
			
			d.setId((Long)obj[i++]);
			d.getPortaria().setId((Long)obj[i++]);
			d.getPortaria().setNrPortaria((String)obj[i++]);
			d.getPortaria().setDescricao((String)obj[i++]);
			d.getPortaria().setDataPubicacao((Date)obj[i++]);
			d.getPortaria().getAssuntoNormativo().setNome((String)obj[i++]);
			d.getPortaria().getTipoAssuntoNormativo().setNome((String)obj[i++]);
			d.getCurso().setId((Long)obj[i++]);
			d.getCurso().setCodigo((String)obj[i++]);
			d.getCurso().setNome((String)obj[i++]);
			d.getCurso().setDataRecomendacao((Date)obj[i++]);
			d.getCurso().getGrauAcademico().setId(parseLong(obj[i++]));
			d.getCurso().getGrauAcademico().setNome((String)obj[i++]);
			d.getCurso().getPrograma().setCodigo((String)obj[i++]);
			d.getCurso().getPrograma().setNome((String)obj[i++]);
			d.getCurso().getPrograma().getIesPrincipal().setNmPessoa((String)obj[i++]);
			d.getCurso().getPrograma().getIesPrincipal().setSgInstituicaoEnsino((String)obj[i++]);
			
			detalhes.add(d);
		}
		
		return detalhes;
	}
	
	
	
	/**
	 * Consulta geral que torna os {@link DetalhePortaria}
	 * @param idPortaria
	 * @return
	 */
	public List<DetalhePortaria> findPortariaPeriodoExclusao(long idPortaria){

		String select = " SELECT DISTINCT detalhe.id, portaria.id, portaria.nrPortaria, " +
						" portaria.descricao, portaria.dataPubicacao, " +
						" assuntoNormativo.nome, tipoAssuntoNormativo.nome, " +
						" curso.id, curso.codigo, curso.nome, curso.dataRecomendacao, " +
						" grau.id, grau.nome, " +
						" programa.codigo, programa.nome, " +
						" ies.nmPessoa, ies.sgInstituicaoEnsino ";
		
		String hql = 	" FROM DetalhePortaria detalhe " +
						" JOIN detalhe.portaria portaria " +
						" JOIN portaria.assuntoNormativo assuntoNormativo " +
						" JOIN portaria.tipoAssuntoNormativo tipoAssuntoNormativo " +
						" JOIN detalhe.curso curso " +
						" JOIN curso.grauAcademico grau " +
						" JOIN curso.programa programa " +
						" JOIN programa.programasInstituicaoEnsino pies " +
						" JOIN pies.periodoAtual piesPeriodo" +
						" JOIN pies.instituicaoEnsino ies " +
						
						" WHERE portaria.id = :idPortaria " +
						" and (piesPeriodo.dataExclusao IS NULL OR piesPeriodo.dataExclusao > sysdate) " +
						
						" ORDER BY assuntoNormativo.nome, TO_NUMBER(TRIM(portaria.nrPortaria)), curso.nome, grau.nome ";
		
		Query q = getEntityManager().createQuery(select + hql);
		q.setParameter("idPortaria", idPortaria);
		
		List<DetalhePortaria> detalhes = new ArrayList<DetalhePortaria>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			DetalhePortaria d = new DetalhePortaria();
			d.setPortaria(new Portaria());
			d.getPortaria().setAssuntoNormativo(new AssuntoNormativo());
			d.getPortaria().setTipoAssuntoNormativo(new TipoAssuntoNormativo());
			d.setCurso(new Curso());
			d.getCurso().setPrograma(new Programa());
			d.getCurso().getPrograma().setIesPrincipal(new InstituicaoEnsino());	
			
			d.setId((Long)obj[i++]);
			d.getPortaria().setId((Long)obj[i++]);
			d.getPortaria().setNrPortaria((String)obj[i++]);
			d.getPortaria().setDescricao((String)obj[i++]);
			d.getPortaria().setDataPubicacao((Date)obj[i++]);
			d.getPortaria().getAssuntoNormativo().setNome((String)obj[i++]);
			d.getPortaria().getTipoAssuntoNormativo().setNome((String)obj[i++]);
			d.getCurso().setId((Long)obj[i++]);
			d.getCurso().setCodigo((String)obj[i++]);
			d.getCurso().setNome((String)obj[i++]);
			d.getCurso().setDataRecomendacao((Date)obj[i++]);
			d.getCurso().getGrauAcademico().setId(parseLong(obj[i++]));
			d.getCurso().getGrauAcademico().setNome((String)obj[i++]);
			d.getCurso().getPrograma().setCodigo((String)obj[i++]);
			d.getCurso().getPrograma().setNome((String)obj[i++]);
			d.getCurso().getPrograma().getIesPrincipal().setNmPessoa((String)obj[i++]);
			d.getCurso().getPrograma().getIesPrincipal().setSgInstituicaoEnsino((String)obj[i++]);
			
			detalhes.add(d);
		}
		
		return detalhes;
	}

}
