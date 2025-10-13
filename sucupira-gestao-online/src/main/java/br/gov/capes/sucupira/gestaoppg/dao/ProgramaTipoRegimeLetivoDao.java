package br.gov.capes.sucupira.gestaoppg.dao;

import static br.gov.capes.arq.util.CalendarUtil.getAnoAtual;

import java.util.Collection;
import java.util.List;
import java.util.TreeSet;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaTipoRegimeLetivo;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoRegimeLetivo;

/**
 * Cuida das consultas que envolvem a relação entre programa e tipo regime letivo 
 * @author Jusabe Samuel
 */
public class ProgramaTipoRegimeLetivoDao extends GenericDao {

	/**
	 * Busca o {@link ProgramaTipoRegimeLetivo} com base no programa e ano atual
	 * @param idPrograma
	 * @return
	 */
	public ProgramaTipoRegimeLetivo findAtualByPrograma(long idPrograma){
		return findByProgramaAno(idPrograma, getAnoAtual() );
	}


	/**
	 * Busca o {@link ProgramaTipoRegimeLetivo} com base no programa em ano
	 * @param idPrograma
	 * @param
	 * @return
	 */
	public ProgramaTipoRegimeLetivo findByProgramaAno(long idPrograma, int ano){
		TreeSet<ProgramaTipoRegimeLetivo> listaPt = privateFindGeral(idPrograma, ano, false, null);
		if(!listaPt.isEmpty()){
			return listaPt.first();
		}
		return null;
	}
	
	/**
	 * Busca os {@link ProgramaTipoRegimeLetivo} com base no {@link Programa}
	 * @param idPrograma
	 * @return
	 */
	public TreeSet<ProgramaTipoRegimeLetivo> findByPrograma(long idPrograma){
		return privateFindGeral(idPrograma, 0, false, null);
	}
	
	public Collection<ProgramaTipoRegimeLetivo> findByProgramaNotIn(long idPrograma, Collection<Long> idsProgramaTipoRegimeLetivo){
		return privateFindGeral(idPrograma, 0, false, idsProgramaTipoRegimeLetivo);
	}
	
	/**
	 * Busca todos os {@link ProgramaTipoRegimeLetivo} com base nos parametros passados 
	 * @param idPrograma
	 * @param ano
	 * @return
	 */
	private TreeSet<ProgramaTipoRegimeLetivo> privateFindGeral(long idPrograma, int ano, boolean inNotIn, Collection<Long> idsProgramaTipoRegimeLetivo){
		
		String sql = " SELECT pt.id_programa_tipo_regime_letivo, pt.ano_inicio, pt.id_programa, " +
					 " tipoRegimeLetivo.id_tipo_regime_letivo, tipoRegimeLetivo.nm_tipo_regime_letivo, " +
					 " tipoRegimeLetivo.qt_ocorrencia_anual, " +
					 " mp.ID_MIGRACAO_PROGRAMA , mp.DH_MIGRACAO   , mp.TP_MIGRACAO "+ 
					 " FROM ppg_gestao.PROGRAMA_TIPO_REGIME_LETIVO pt " +
					 " LEFT JOIN ppg_gestao.MIGRACAO_PROGRAMA mp  ON mp.ID_PROGRAMA_DESTINO = pt.ID_PROGRAMA ";
					 
					 if(ano > 0) {
						 sql += " AND EXTRACT(YEAR FROM mp.DH_MIGRACAO) = :ano";
					 } 
		
					sql+= " JOIN ppg_gestao.TIPO_REGIME_LETIVO tipoRegimeLetivo ON tipoRegimeLetivo.id_tipo_regime_letivo = pt.id_tipo_regime_letivo " +					 
					 " WHERE 1=1 ";
		
		if(idPrograma > 0){
			sql += " AND pt.id_programa = :idPrograma ";
		}

		if(ano > 0){
			sql += 	" AND pt.ano_inicio = ( " +
					"	SELECT MAX(pt_w.ano_inicio) " +
					"	FROM ppg_gestao.PROGRAMA_TIPO_REGIME_LETIVO pt_w " +
					"	WHERE pt_w.id_programa = pt.id_programa " +
					"	AND pt_w.ano_inicio <= :ano " +
					" ) ";
		}
		
		if(isNotEmpty(idsProgramaTipoRegimeLetivo)){
			if(inNotIn){
				sql += " AND " + SQLUtil.gerarStringIn("pt.id_programa_tipo_regime_letivo", idsProgramaTipoRegimeLetivo);
			}else{
				sql += " AND " + SQLUtil.gerarStringNotIn("pt.id_programa_tipo_regime_letivo", idsProgramaTipoRegimeLetivo);
			}
		}
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if(idPrograma > 0){
			q.setParameter("idPrograma", idPrograma);
		}
		if(ano > 0){
			q.setParameter("ano", ano);
		}
		
		TreeSet<ProgramaTipoRegimeLetivo> retorno = new TreeSet<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			ProgramaTipoRegimeLetivo pt = new ProgramaTipoRegimeLetivo();
			pt.setTipoRegimeLetivo(new TipoRegimeLetivo());
			pt.setPrograma(new Programa());
			
			pt.setId(parseLong(obj[i++]));
			pt.setAnoInicio(parseInteger(obj[i++]));
			pt.getPrograma().setId(parseLong(obj[i++]));
			pt.getTipoRegimeLetivo().setId(parseLong(obj[i++]));
			pt.getTipoRegimeLetivo().setDenominacao(parseString(obj[i++]));
			pt.getTipoRegimeLetivo().setQuantidadeOcorrenciasAnual(parseInteger(obj[i++]));
			
			pt.setIdMigracaoPrograma(parseLong(obj[i++]));
			pt.setDhMigracao(parseDate(obj[i++]));
			pt.setTipoMigracao(parseLong(obj[i++]));
			
			retorno.add(pt);
		}
		
		return retorno;
		
	}
	
}
