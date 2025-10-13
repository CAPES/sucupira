package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.jsf.ControladorLimiteConsulta;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.coletaonline.dominio.Turma;
import br.gov.capes.sucupira.coletaonline.dominio.TurmaDisciplinaCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.RegimeLetivo;

/**
 * DAO responsável por realizar consultas referentes à consulta geral da turma
 * 
 * @author Jusabe Samuel
 *
 */
public class ConsultaGeralTurmaDao extends ConsultaGeralDao{

	/**
	 * Responsável pela consulta geral da {@link Turma}
	 * @param idIes
	 * @param idPrograma
	 * @param anoInicio
	 * @param anoFim
	 * @param nomeTurma
	 * @param limite
	 * @return
	 */
	public LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<Turma>>> consultaGeral(long idIes, long idPrograma, int anoInicio, int anoFim, String nomeTurma, ControladorLimiteConsulta limite) {
		
		boolean whereIes = idIes > 0;
		boolean wherePrograma = idPrograma > 0;
		boolean whereNomeTurma = isNotEmpty(nomeTurma);
		
		String select = 	" SELECT pessoaIes.id_pessoa AS id_Ies, programa.id_programa AS id_Programa, " +
							" t.id_turma, t.tx_sub_titulo, " +
							" d.nm_disciplina, " +
							" tdc.id_turma_disciplina_curso, " +
							" cursoPpg.NM_CURSO, " +
							" grau.id_grau_academico, " +
							" grau.nm_grau_academico, " +
							
							" regime_letivo.CD_REGIME_LETIVO, " +
							" t.an_turma " ;
						
		String sql =  " FROM ppg_online.turma t " +
				
						//Disciplina, Curso e Nível
						" JOIN ppg_online.disciplina d ON d.id_disciplina = t.id_disciplina " +
						" JOIN ppg_online.turma_disciplina_curso tdc ON tdc.id_turma = t.id_turma " +
						" JOIN ppg_online.disciplina_curso dc ON dc.id_disciplina_curso = tdc.id_disciplina_curso " +
						" JOIN curso.curso_ppg cursoPpg ON dc.id_curso = cursoPpg.id_curso " +
						" JOIN corporativo.grau_academico grau on grau.id_grau_academico = cursoPpg.id_grau_academico " +
						//Programa e Instituição de Ensino
						" JOIN ppg_gestao.programa_instituicao_ensino pies ON pies.ID_PROGRAMA_INSTITUICAO_ENSINO = t.id_programa_instituicao_ensino " +
						" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = pies.ID_INSTITUICAO_ENSINO " +
						" JOIN corporativo.pessoa pessoaIes ON pessoaIes.id_pessoa = ies.id_instituicao_ensino " +
						" JOIN ppg_gestao.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = pies.ID_PROGRAMA " +

						//Regime Letivo, Tipo Regime Letivo						
						" JOIN PPG_GESTAO.regime_letivo regime_letivo ON (t.ID_TIPO_REGIME_LETIVO = regime_letivo.ID_TIPO_REGIME_LETIVO and  t.CD_REGIME_LETIVO = regime_letivo.CD_REGIME_LETIVO)  " +
						" JOIN ppg_gestao.TIPO_REGIME_LETIVO tipo_regime ON tipo_regime.ID_TIPO_REGIME_LETIVO = regime_letivo.ID_TIPO_REGIME_LETIVO " +
						
						" WHERE t.DH_FIM IS NULL ";
		
		if(whereIes)
			sql += " AND pessoaIes.id_pessoa = :idIes ";
		
		if(wherePrograma)
			sql += " AND programa.id_programa = :idPrograma ";
		
		if(anoInicio > 0)
			sql += " AND t.an_turma >= :anoInicio ";
		
		if(anoFim > 0)
			sql += " AND t.an_turma <= :anoFim ";
	
		if(whereNomeTurma)
			sql +=  " AND " + SQLUtil.gerarLikeSemAcentos("t.tx_sub_titulo", ":nomeTurma") + " ";
		
		sql += " ORDER BY pessoaIes.nm_pessoa , programa.NM_PROGRAMA, d.nm_disciplina ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		
		if(whereIes)
			q.setParameter("idIes", idIes);
		
		if(wherePrograma)
			q.setParameter("idPrograma", idPrograma);
		
		if(anoInicio > 0)
			q.setParameter("anoInicio", anoInicio);
		
		if(anoFim > 0)
			q.setParameter("anoFim", anoFim);
		
		if(whereNomeTurma)
			q.setParameter("nomeTurma", "%"+nomeTurma.toUpperCase()+"%");
		
		if(limite != null){
			Query count = getEntityManager().createNativeQuery(" SELECT COUNT(DISTINCT t.id_turma) " + sql);
			
			if(whereIes)
				count.setParameter("idIes", idIes);
			
			if(wherePrograma)
				count.setParameter("idPrograma", idPrograma);
			
			if(anoInicio > 0)
				count.setParameter("anoInicio", anoInicio);
			
			if(anoFim > 0)
				count.setParameter("anoFim", anoFim);
			
			if(whereNomeTurma){ 
				count.setParameter("nomeTurma", "%"+nomeTurma.toUpperCase()+"%");
			}
			
			
			Long quant = ((BigDecimal) count.getSingleResult()).longValue();
			limite.setQuantidadeTotalRegistro(Integer.parseInt(quant.toString()));
			
			q.setMaxResults(limite.getLimiteMaximoConsulta());
		}
		
		LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<Turma>>> mapResultado = new LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<Turma>>>();

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {
			int j = 0;
			
			Turma turma = new Turma();
			turma.setRegimeLetivo(new RegimeLetivo());
			TurmaDisciplinaCurso tdc = new TurmaDisciplinaCurso();
			
			Long idPessoaIes = ((BigDecimal)obj[j++]).longValue();
			Long idProgramaRetorno = ((BigDecimal)obj[j++]).longValue();
			Long idTurma = ((BigDecimal)obj[j++]).longValue();

			turma.setId(idTurma);
			turma.setNome((String)obj[j++]);
			
			turma.getDisciplina().setNome((String)obj[j++]);
			
			tdc.setId(((BigDecimal)obj[j++]).intValue());
			tdc.getCurso().setNome((String)obj[j++]);
			tdc.getCurso().getGrauAcademico().setId(parseLong(obj[j++]));
			tdc.getCurso().getGrauAcademico().setNome((String)obj[j++]);
			
			turma.getRegimeLetivo().setCodigoRegimeLetivo(((BigDecimal) obj[j++]).intValue());
			
			turma.setAno(((BigDecimal) obj[j++]).intValue());
			
			if(!mapResultado.containsKey(idPessoaIes))
				mapResultado.put(idPessoaIes, new LinkedHashMap<Long, ArrayList<Turma>>());
			
			if(!mapResultado.get(idPessoaIes).containsKey(idProgramaRetorno))
				mapResultado.get(idPessoaIes).put(idProgramaRetorno, new ArrayList<Turma>());
			
			if(!mapResultado.get(idPessoaIes).get(idProgramaRetorno).contains(turma)){
				List<TurmaDisciplinaCurso> listaTDC = new ArrayList<TurmaDisciplinaCurso>();
				listaTDC.add(tdc);
				
				turma.setTurmaDisciplinaCurso(listaTDC);
					
				mapResultado.get(idPessoaIes).get(idProgramaRetorno).add(turma);
			}else{
				
				int index = mapResultado.get(idPessoaIes).get(idProgramaRetorno).indexOf(turma);
				
				if(!mapResultado.get(idPessoaIes).get(idProgramaRetorno).get(index).getTurmaDisciplinaCurso().contains(tdc))
					mapResultado.get(idPessoaIes).get(idProgramaRetorno).get(index).getTurmaDisciplinaCurso().add(tdc);
			}
		}

		return mapResultado;
	}

}
