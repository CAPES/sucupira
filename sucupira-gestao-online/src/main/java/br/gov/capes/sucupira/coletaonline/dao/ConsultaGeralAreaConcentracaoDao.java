package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.ControladorLimiteConsulta;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * DAO responsável por realizar a consulta geral das Áreas de Concentração
 * 
 * @author Cristiano Gomes
 *
 */
public class ConsultaGeralAreaConcentracaoDao extends GenericDao {

	/**
	 * Retorna as {@link AreaConcentracaoPrograma}
	 * 
	 * @param idIes
	 * @param idPrograma
	 * @param nomeAreaConcentracao
	 * @param dataInicial
	 * @param dataFinal
	 * @param limite
	 * @return
	 * @throws DAOException
	 */
	public Map<Long, Map<Long, List<AreaConcentracaoPrograma>>> findGeralAreaConcentracao(
			Long idIes, Long idPrograma, String nomeAreaConcentracao, Date dataInicial, Date dataFinal, ControladorLimiteConsulta limite) throws DAOException{

		boolean whereIes = (!ValidatorUtil.isEmpty(idIes) ? true : false);
		boolean wherePrograma = (!ValidatorUtil.isEmpty(idPrograma) ? true : false);
		boolean whereNomeArea = (!ValidatorUtil.isEmpty(nomeAreaConcentracao) ? true : false);
		boolean wherePeriodo = (!ValidatorUtil.isEmpty(dataInicial) && !ValidatorUtil.isEmpty(dataFinal) ? true : false);
		
		String sql1 = " SELECT ies.id_instituicao_ensino, programa.ID_PROGRAMA," +
					  " ies.sg_instituicao_ensino, pessoa_ies.nm_pessoa, " +
					  " programa.NM_PROGRAMA, programa.CD_PROGRAMA_PPG, " +
					  " area.id_area_concentracao_programa, area.NM_AREA_CONCENTRACAO_PROGRAMA, area.DH_INICIO, area.DH_FIM ";
		
		String sql2 =" FROM ppg_online.area_concentracao_programa area " +
				
					 " INNER JOIN ppg_gestao.PROGRAMA_PPG programa " +
					 "	ON (programa.ID_PROGRAMA = area.id_programa) " +
					 " INNER JOIN ppg_gestao.programa_instituicao_ensino progIes " +
					 "	ON (progIes.ID_PROGRAMA = programa.ID_PROGRAMA) " +
					 " INNER JOIN corporativo.instituicao_ensino ies " +
					 " 	ON (ies.id_instituicao_ensino = progIes.ID_INSTITUICAO_ENSINO) " +
					 " INNER JOIN corporativo.pessoa pessoa_ies " +
					 " 	ON (ies.id_instituicao_ensino = pessoa_ies.id_pessoa) " +
					 
					 " WHERE 1=1 ";
		
		if(whereIes)
			sql2 += " AND ies.id_instituicao_ensino = :idIes ";
		
		if(wherePrograma)
			sql2 += " AND programa.ID_PROGRAMA = :idPrograma ";
		
		if(whereNomeArea)
			sql2 += " AND " + SQLUtil.gerarLikeSemAcentos("area.NM_AREA_CONCENTRACAO_PROGRAMA ", ":nomeAreaConcentracao") + " ";
		
		if(wherePeriodo){
			sql2 += " AND area.DH_INICIO BETWEEN :dataInicial AND :dataFinal " +
					" AND area.DH_FIM <= :dataFinal ";
		} else if(dataInicial != null)
			sql2 += " AND :dataInicial <= area.DH_INICIO ";
		else if(dataFinal != null)
			sql2 += " AND area.DH_FIM <= :dataFinal ";
		
		sql2 += " ORDER BY pessoa_ies.nm_pessoa, programa.NM_PROGRAMA, area.NM_AREA_CONCENTRACAO_PROGRAMA ";
		
		Query q = getEntityManager().createNativeQuery(sql1 + sql2);
		
		if(whereIes)
			q.setParameter("idIes", idIes);
		
		if(wherePrograma)
			q.setParameter("idPrograma", idPrograma);
		
		if(whereNomeArea)
			q.setParameter("nomeAreaConcentracao", "%"+nomeAreaConcentracao.toUpperCase()+"%");
		
		if(wherePeriodo){
			q.setParameter("dataInicial", dataInicial);
			q.setParameter("dataFinal", dataFinal);
		} else if(dataInicial != null){
			q.setParameter("dataInicial", dataInicial);
		} else if(dataFinal != null){
			q.setParameter("dataFinal", dataFinal);
		}
		
		if(limite != null){
			Query count = getEntityManager().createNativeQuery(" SELECT COUNT(DISTINCT area.id_area_concentracao_programa) " + sql2);
			
			if(whereIes)
				count.setParameter("idIes", idIes);
			
			if(wherePrograma)
				count.setParameter("idPrograma", idPrograma);
			
			if(whereNomeArea)
				count.setParameter("nomeAreaConcentracao", "%"+nomeAreaConcentracao+"%");
			
			if(wherePeriodo){
				count.setParameter("dataInicial", dataInicial);
				count.setParameter("dataFinal", dataFinal);
			} else if(dataInicial != null){
				count.setParameter("dataInicial", dataInicial);
			} else if(dataFinal != null){
				count.setParameter("dataFinal", dataFinal);
			}
			
			Long quant = ((BigDecimal) count.getSingleResult()).longValue();
			limite.setQuantidadeTotalRegistro(Integer.parseInt(quant.toString()));
			
			if(limite != null)
			    q.setMaxResults(limite.getLimiteMaximoConsulta());
		}

		return montarResultado(q.getResultList());
	}

	/**
	 * Método responsável por mostrar os resultados de uma {@link AreaConcentracaoPrograma}
	 * 
	 * @param lista
	 * @return
	 */
	private Map<Long, Map<Long, List<AreaConcentracaoPrograma>>> montarResultado(List<Object[]> lista) {
		Map<Long, Map<Long, List<AreaConcentracaoPrograma>>> mapa = new LinkedHashMap<Long, Map<Long, List<AreaConcentracaoPrograma>>>();
		
		for(int i = 0; i < lista.size(); i++){
			Object[] obj = (Object[])lista.get(i);
			
			int j = 0;
			
			AreaConcentracaoPrograma area = new AreaConcentracaoPrograma();
			area.setInstituicaoEnsino(new InstituicaoEnsino());
			area.setPrograma(new Programa());
			
			Long idIes = ((BigDecimal)obj[j++]).longValue();
			Long idPrograma = ((BigDecimal)obj[j++]).longValue();
			
			area.getInstituicaoEnsino().setId(idIes);
			area.getInstituicaoEnsino().setNmPessoa((String)obj[j++]);
			area.getInstituicaoEnsino().setSgInstituicaoEnsino((String)obj[j++]);
			
			area.getPrograma().setId(idPrograma);
			area.getPrograma().setNome((String)obj[j++]);
			area.getPrograma().setCodigo((String)obj[j++]);
			
			area.setId(((BigDecimal)obj[j++]).longValue());
			area.setNome((String)obj[j++]);
			area.setDataInclusao((Date) obj[j++]);
			area.setDataExclusao((Date) obj[j++]);			
			
			if(!mapa.containsKey(idIes))
				mapa.put(idIes, new LinkedHashMap<Long, List<AreaConcentracaoPrograma>>());
			
			if(!mapa.get(idIes).containsKey(idPrograma))
				mapa.get(idIes).put(idPrograma, new ArrayList<AreaConcentracaoPrograma>());
			
			boolean existeArea = false;
			for(AreaConcentracaoPrograma areaConc : mapa.get(idIes).get(idPrograma)){
				if(areaConc.getId() == area.getId()){
					existeArea = true;
					break;
				}
			}
			
			if(!existeArea)
				mapa.get(idIes).get(idPrograma).add(area);
			
		}
		
		return mapa;
	}
}
