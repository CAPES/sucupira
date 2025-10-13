package br.gov.capes.sucupira.indicadores.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.indicadores.dominio.FiltroParametroIndicadores;
import br.gov.capes.sucupira.indicadores.dominio.Indicador;
import br.gov.capes.sucupira.indicadores.dominio.ParametroInd;
import br.gov.capes.sucupira.indicadores.dominio.TipoParametro;
import br.gov.capes.sucupira.indicadores.dominio.TipoSituacaoIndicador;
import br.gov.capes.sucupira.indicadores.dominio.ValorParametro;

/**
 * Dao responsável por realizar consultas referentes à consulta de indicadores no portal público.
 * 
 * @author Alysson Lima
 *
 */

public class ConsultaIndicadoresPublicoDao extends GenericDao{
	
	/**
	 * Método responsável por retornar os indicadores de acordo com a categoria informada.
	 * 
	 * @param idCategoria
	 * @return
	 */
	public List<Indicador> findIndicadoresByCategoria(long idCategoria){
		
		StringBuilder sql =  new StringBuilder(
			" SELECT distinct(ind.ID_INDICADOR),ind.NM_INDICADOR " +
			" FROM PPG_PAINEL_INDICADORES.INDICADOR ind " +
			" INNER JOIN PPG_PAINEL_INDICADORES.CATEGORIA_INDICADOR categoria ON categoria.ID_CATEGORIA_INDICADOR = ind.ID_CATEGORIA_INDICADOR " +
			" INNER JOIN PPG_PAINEL_INDICADORES.INDICADOR_PARAMETRO ip ON ip.ID_INDICADOR = ind.ID_INDICADOR " +
			" INNER JOIN PPG_PAINEL_INDICADORES.PARAMETRO_URL_INDICADOR param ON param.ID_PARAMETRO_URL_INDICADOR = ip.ID_PARAMETRO_URL_INDICADOR " +
			" INNER JOIN PPG_PAINEL_INDICADORES.VALOR_PARAMETRO valor ON valor.ID_INDICADOR_PARAMETRO = ip.ID_INDICADOR_PARAMETRO " +
			" INNER JOIN ( " +
			" 		SELECT  situacao.ID_INDICADOR as idIndicador, MAX(situacao.DH_CADASTRO) as dhSituacao " +
			" 		FROM PPG_PAINEL_INDICADORES.SITUACAO_INDICADOR situacao " +
			" 		GROUP BY situacao.ID_INDICADOR) " +
			"	ultimaSituacao ON ( ultimaSituacao.idIndicador = ind.ID_INDICADOR) " +
			" JOIN PPG_PAINEL_INDICADORES.SITUACAO_INDICADOR sit ON (ultimaSituacao.dhSituacao = sit.DH_CADASTRO) " +
			" INNER JOIN PPG_PAINEL_INDICADORES.TIPO_SITUACAO_INDICADOR tipo ON tipo.ID_TIPO_SITUACAO_INDICADOR = sit.ID_TIPO_SITUACAO_INDICADOR " +	
			" WHERE ind.IN_ATIVO = 1 " +			
			" AND categoria.ID_CATEGORIA_INDICADOR = :idCategoria " +
			" AND tipo.ID_TIPO_SITUACAO_INDICADOR = " + TipoSituacaoIndicador.PUBLICADO
		);
				
		Query q = getEntityManager().createNativeQuery(sql.toString());
		q.setParameter("idCategoria", idCategoria);
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		List<Indicador> indicadores =  new ArrayList<Indicador>();
		
		for(Object[] obj: result){
			int j = 0;
			Indicador i = new Indicador();
			
			i.setId(((BigDecimal) obj[j++]).longValue());
			i.setNome((String) obj[j++]);
			
			indicadores.add(i); 
		}	
		
				
		return indicadores;
	}
	
	/**
	 * Método responsável por retornar os filtros de acordo com o indicador selecionado.
	 * 
	 * @param idIndicador
	 * @return
	 */
	public List<FiltroParametroIndicadores> findFiltrosByIndicador(long idIndicador){
		
		StringBuilder sql =  new StringBuilder(
			" SELECT  param.ID_PARAMETRO_URL_INDICADOR, param.NM_PARAMETRO, param.NM_PARAMETRO_URL, COALESCE(param.IN_VISIVEL, 1), param.IN_ATIVO, tipo.ID_TIPO_PARAMETRO, tipo.NM_TIPO_PARAMETRO, " +
			" valor.ID_VALOR_PARAMETRO, valor.VL_PARAMETRO, valor.IN_VALOR_PADRAO " +
			" FROM PPG_PAINEL_INDICADORES.VALOR_PARAMETRO valor " +
			" INNER JOIN PPG_PAINEL_INDICADORES.INDICADOR_PARAMETRO ip ON ip.ID_INDICADOR_PARAMETRO = valor.ID_INDICADOR_PARAMETRO " +
			" INNER JOIN PPG_PAINEL_INDICADORES.PARAMETRO_URL_INDICADOR param ON param.ID_PARAMETRO_URL_INDICADOR = ip.ID_PARAMETRO_URL_INDICADOR " +
			" INNER JOIN PPG_PAINEL_INDICADORES.TIPO_PARAMETRO tipo ON tipo.ID_TIPO_PARAMETRO = param.ID_TIPO_PARAMETRO " +
			" WHERE param.IN_ATIVO = 1 " +
			" AND ip.ID_INDICADOR = :idIndicador "
		);
		
		Query q = getEntityManager().createNativeQuery(sql.toString());
		q.setParameter("idIndicador", idIndicador);
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		List<FiltroParametroIndicadores> filtros = new ArrayList<FiltroParametroIndicadores>();
		
		for(Object[] obj: result){
			int j=0;
			
			FiltroParametroIndicadores filtro = new FiltroParametroIndicadores();			
			filtro.setValores(new ArrayList<ValorParametro>());
			ValorParametro valor = new ValorParametro();
			ParametroInd param =  new ParametroInd();
			TipoParametro tipo = new TipoParametro();
			
			param.setId(((BigDecimal) obj[j++]).longValue());
			param.setNome((String) obj[j++]);
			param.setUrl((String) obj[j++]);
			param.setVisivel(((BigDecimal) obj[j++]).intValue() == 1 ? true : false);
			param.setAtivo(((BigDecimal) obj[j++]).intValue() == 1);
			
			tipo.setId(((BigDecimal) obj[j++]).longValue());
			tipo.setNome((String) obj[j++]);
			
			param.setTipoParametro(tipo);
			
			valor.setId(((BigDecimal) obj[j++]).longValue());
			valor.setValor((String) obj[j++]);
			valor.setPadrao(((BigDecimal) obj[j++]).intValue() == 1 ? true : false);
			
			boolean naoExiste = true;
			for(FiltroParametroIndicadores f : filtros){
				if(f.getParametro().getId() == param.getId()){
					naoExiste = false;				
					f.getValores().add(valor);
				}				
			}
			
			if(naoExiste){
				filtro.setParametro(param);
				filtro.getValores().add(valor);
				filtros.add(filtro);
			}			
			
		}	
		
		//Preencher os parametros com o valor padrão.
		for(FiltroParametroIndicadores fi: filtros){
			for(ValorParametro va: fi.getValores()){
				if(va.isPadrao())
					fi.getParametro().setValor(va.getValor());
			}
		}
		
		return filtros;
	}
	
	public GrauAcademico findNivelByNome(String nome){
		String hql = "SELECT nivel " +
				" FROM NivelEnsino nivel " +
				" WHERE UPPER(nivel.nome) LIKE '%"+ nome.toUpperCase() +"%' ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setMaxResults(1);
		@SuppressWarnings("unchecked")
		List<GrauAcademico> niveis =(List<GrauAcademico>)q.getResultList();
		if(!ValidatorUtil.isEmpty(niveis))
			return niveis.get(0);
		return null;
	}
	
	/**
	 * Recupera os {@link Programa} de acordo com seu código ou nome
	 * 
	 * @param codigoNome
	 * @return
	 * @throws DAOException 
	 */
	public Programa findProgramaByCodigo(String codigoNome) throws DAOException{	
		Programa p = new Programa();

		try{
			String hql = "SELECT programa.id, programa.nome, programa.codigoSNPG, programa.codigo, programa.dataCadastro " +
					"FROM Programa programa " +
					" INNER JOIN programa.situacaoPrograma situacao " +
					"WHERE UPPER(programa.codigo) LIKE '%" + codigoNome.toUpperCase() +
					"%' and situacao.tipoSituacao.id NOT IN ("+TipoSituacao.CADASTRO_EM_ANDAMENTO+","+TipoSituacao.DESATIVADO+" ) ";
			
			Query q = getEntityManager().createQuery(hql);

			@SuppressWarnings("unchecked")
			List<Object[]> resultados = q.getResultList();
				
			for(Object[] obj: resultados){
				int i = 0;
				
				p.setId((Long)obj[i++]);
				p.setNome((String)obj[i++]);
				p.setCodigoSNPG((String)obj[i++]);
				p.setCodigo((String)obj[i++]);
				p.setDataCadastro((Date)obj[i++]);								
			}
		}catch(Exception e){
			e.printStackTrace();
			throw new DAOException(e);
		}
		
		return p;
	}
	
}
