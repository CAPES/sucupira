package br.gov.capes.sucupira.coletaonline.dao;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;

import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.jsf.ControladorLimiteConsulta;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;

/**
 * Responsável pela consulta geral de disciplinas.
 * 
 * @author Bernardo Souza
 *
 */
public class ConsultaGeralDisciplinaDao extends ConsultaGeralDao {


	/**
	 * Consulta Geral de {@link Disciplina}
	 * @param idIes
	 * @param idPrograma
	 * @param idGrauAcademico
	 * @param inicio
	 * @param fim
	 * @param nomeDisciplina
	 * @param limite
	 * @return
	 * @throws SQLException
	 * @throws IOException
	 */
	public LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<Disciplina>>> findDisciplinasConsultaGeral(Long idIes, Long idPrograma, Long idGrauAcademico, Date inicio, Date fim,  String nomeDisciplina, ControladorLimiteConsulta limite) throws SQLException, IOException{
		
		boolean whereIes = (idIes != null && idIes > 0 ? true : false);
		boolean wherePrograma = (idPrograma != null && idPrograma > 0 ? true : false);
		boolean whereGrauAcademico = (idGrauAcademico != null && idGrauAcademico > 0 ? true : false);
		boolean wherePeriodo = (inicio != null && fim != null ? true : false);
		boolean whereNomeDisciplina = (!isEmpty(nomeDisciplina) ? true : false);
		
		String sql1 = 	" SELECT DISTINCT progIes.id_instituicao_ensino, disc.id_programa, pesIes.nm_pessoa, prog.NM_PROGRAMA, " +
						" disc.id_disciplina, disc.nm_disciplina, " +
						" disc.sg_disciplina, disc.nr_disciplina, disc.qt_credito, disc.dh_inicio, disc.dh_fim, " +
						" prog.CD_PROGRAMA_SNPG, ies.sg_instituicao_ensino ";
		              
		String sql2 =   " FROM ppg_online.disciplina disc " +
						" JOIN ppg_gestao.programa_ppg prog ON prog.id_programa = disc.id_programa " +
		                " JOIN ppg_gestao.programa_instituicao_ensino progIes ON (progIes.ID_PROGRAMA_INSTITUICAO_ENSINO =  disc.id_programa_instituicao_ensino) " +
						" JOIN corporativo.pessoa pesIes ON pesIes.id_pessoa = progIes.id_instituicao_ensino " +
		                " JOIN ppg_online.disciplina_curso discCur ON (discCur.id_disciplina = disc.id_disciplina)" +
		                " JOIN curso.curso_ppg cursoPpg ON cursoPpg.id_curso = discCur.id_curso " +
		                " JOIN corporativo.instituicao_ensino ies on ies.id_instituicao_ensino = progIes.id_instituicao_ensino " +
		                
		                " WHERE disc.dh_fim IS NULL " +
		                " AND discCur.DH_FIM IS NULL ";
		
		if(whereIes)
			sql2 += "AND progIes.id_instituicao_ensino = :idIes ";
		
		if(wherePrograma)
			sql2 += "AND disc.id_programa = :idPrograma ";
		
		if(whereGrauAcademico)
			sql2 += "AND cursoPpg.id_grau_academico = :idGrauAcademico ";
		
		if(wherePeriodo){
			sql2 += "AND (disc.dh_inicio BETWEEN :inicio AND :fim) ";
		} else if (inicio != null){
			sql2 += "AND (:inicio <= disc.dh_inicio) ";
		} else if (fim != null){
			sql2 += "AND (disc.dh_inicio <= :fim) ";
		}
		
		if(whereNomeDisciplina)
			sql2 +=  " AND " + SQLUtil.gerarLikeSemAcentos("disc.nm_disciplina", ":nomeDisciplina") + " ";
		
		sql2 += " ORDER BY pesIes.nm_pessoa , prog.NM_PROGRAMA, disc.nm_disciplina ";
		
		String sql = sql1 + sql2;
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if(whereIes)
			q.setParameter("idIes", idIes);
		
		if(wherePrograma)
			q.setParameter("idPrograma", idPrograma);
		
		if(whereGrauAcademico)
			q.setParameter("idGrauAcademico", idGrauAcademico);
		
		if(whereNomeDisciplina)
			q.setParameter("nomeDisciplina", "%"+nomeDisciplina.toUpperCase()+"%");
		
		if(wherePeriodo){
			q.setParameter("inicio", inicio, TemporalType.DATE);
			q.setParameter("fim", fim, TemporalType.DATE);
		} else if (inicio != null) {
			q.setParameter("inicio", inicio, TemporalType.DATE);
		} else if (fim != null) {
			q.setParameter("fim", fim, TemporalType.DATE);
		}
		
		if(limite != null){
			Query count = getEntityManager().createNativeQuery(" SELECT COUNT(DISTINCT disc.id_disciplina) " + sql2);
			
			if(whereIes)
				count.setParameter("idIes", idIes);
			
			if(wherePrograma)
				count.setParameter("idPrograma", idPrograma);
			
			if(whereGrauAcademico)
				count.setParameter("idGrauAcademico", idGrauAcademico);
			
			if(whereNomeDisciplina)
				count.setParameter("nomeDisciplina", "%"+nomeDisciplina.toUpperCase()+"%");
			
			if(wherePeriodo){
				count.setParameter("inicio", inicio, TemporalType.DATE);
				count.setParameter("fim", fim, TemporalType.DATE);
			} else if (inicio != null) {
				count.setParameter("inicio", inicio, TemporalType.DATE);
			} else if (fim != null) {
				count.setParameter("fim", fim, TemporalType.DATE);
			}
			
			Long quant = ((BigDecimal) count.getSingleResult()).longValue();
			limite.setQuantidadeTotalRegistro(Integer.parseInt(quant.toString()));
		}
		
		if(limite != null){
			q.setMaxResults(limite.getLimiteMaximoConsulta());
		}
		
		LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<Disciplina>>> mapa = new LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<Disciplina>>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList(); 
		for(Object[] obj : lista){
			int i = 0;
			
			long idIesMapa = ((BigDecimal) obj[i++]).intValue();
			long idProgramaMapa = ((BigDecimal) obj[i++]).intValue();
			String nomeIes = (String) obj[i++];
			String nomePrograma = (String) obj[i++];
			long idDisciplina = ((BigDecimal) obj[i++]).longValue();
			String nomeDiscip = (String) obj[i++];
			String sgDisciplina = (String) obj[i++];
			String nrDisciplina = (String) obj[i++];
			long qtCreditos = ((BigDecimal) obj[i++]).longValue();
			Date dataInicio = (Date) obj[i++];
			Date dataFim = (Date) obj[i++];
			String cdPrograma = (String) obj[i++];
			String sgInstituicao = (String) obj[i++];
			
			i++;
			i++;
			
			if(!mapa.containsKey(idIesMapa))
				mapa.put(idIesMapa, new LinkedHashMap<Long, ArrayList<Disciplina>>());
			
			if(!mapa.get(idIesMapa).containsKey(idProgramaMapa))
				mapa.get(idIesMapa).put(idProgramaMapa, new ArrayList<Disciplina>());
			
			Disciplina d = new Disciplina();
			d.init();
			d.getProgramaInstituicao().inicializarVariaveis();
			d.setId(idDisciplina);
			d.setNome(nomeDiscip);
			d.setSigla(sgDisciplina);
			d.setNumero(nrDisciplina);
			d.setCreditos((int) qtCreditos);
			d.setDataInclusao(dataInicio);
			d.setDataExclusao(dataFim);
			d.getPrograma().setCodigoSNPG(cdPrograma);
			d.getPrograma().setNome(nomePrograma);
			d.getPrograma().setNomeIes(nomeIes);
			d.getProgramaInstituicao().getInstituicaoEnsino().setSgInstituicaoEnsino(sgInstituicao);
			
			mapa.get(idIesMapa).get(idProgramaMapa).add(d);
		}

		return mapa;
	}

}
