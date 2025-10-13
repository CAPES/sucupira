package br.gov.capes.arq.dao;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.seguranca.dominio.ErroOperacao;
import br.gov.capes.arq.seguranca.dominio.RastreioOperacao;
import br.gov.capes.arq.seguranca.dominio.RegistroEntrada;

/**
 * DAO responsável realizar as consultas que diz respeito aos registros de entrada
 * 
 * @author Anelisa Diógenes
 *
 */
public class RegistroEntradaDao extends GenericDao{
	
	/**
	 * Responsável por realizar uma consulta geral dos {@link RegistroEntrada}
	 * 
	 * @param id
	 * @param nomePessoa
	 * @param tempoOperacao
	 * @param dataEntrada
	 * @param dataSaida
	 * @return
	 */
	public ArrayList<RegistroEntrada> findGeral(boolean checkRegistroErro, Long id, String nomePessoa, String erroOperacao, Date dataEntrada, Date dataSaida, PaginacaoListagem paginacao){

		boolean whereId = (id != null ? true : false);
		boolean whereErroOperacao = (erroOperacao != null ? true : false);
		boolean whereNomePessoa = (nomePessoa != null ? true : false);
		boolean wherePeriodo = (dataEntrada != null && dataSaida != null ? true : false);
		
		String select = " SELECT distinct registro.id_registro_entrada, registro.DH_ENTRADA, registro.DH_SAIDA, " +
				" registro.NR_IP, registro.DS_NAVEGADOR, pessoaFisica.nm_pessoa,rastreio.ID_ERRO_OPERACAO ";
		
		String sql = " FROM ppg_auditoria.registro_entrada registro " +
				" JOIN ppg_auditoria.RASTREIO_OPERACAO rastreio " +
				" 	ON registro.id_registro_entrada = rastreio.ID_REGISTRO_ENTRADA " +
				" LEFT JOIN ppg_auditoria.ERRO_OPERACAO erroOperacao " +
				" 	ON rastreio.ID_ERRO_OPERACAO = erroOperacao.ID_ERRO_OPERACAO" +
				" JOIN corporativo.pessoa pessoaFisica " +
				"	ON registro.id_pessoa = pessoaFisica.id_pessoa ";
		
		sql += "where 1=1 ";
		
		if(whereId)
			sql += " AND registro.id_registro_entrada = :id ";
			
		if(whereNomePessoa)
			sql += " AND UPPER(pessoaFisica.nm_pessoa) LIKE :nomePessoa ";
		
		if(whereErroOperacao)
			sql += " AND UPPER (erroOperacao.DS_ERRO_OPERACAO) LIKE :erroOperacao ";
		
		if(wherePeriodo){
			sql += " AND (CAST(registro.DH_ENTRADA AS DATE) BETWEEN :dataEntrada AND :dataSaida) ";
		}else if (dataEntrada != null ){
			sql += " AND (CAST(registro.DH_ENTRADA AS DATE) >= :dataEntrada ) ";
		} else if (dataSaida != null) {
			sql += " AND (CAST(registro.DH_ENTRADA AS DATE) <= :dataSaida) ";
		}
		
		if(checkRegistroErro)
			sql += "AND erroOperacao.DS_ERRO_OPERACAO IS NOT NULL ";
		
		sql += "ORDER BY registro.DH_ENTRADA";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		
		if(whereId)
			q.setParameter("id", id);
		
		if(whereNomePessoa)
			q.setParameter("nomePessoa", "%"+nomePessoa.toUpperCase()+"%");
		
		if(whereErroOperacao)
			q.setParameter("erroOperacao", "%"+erroOperacao.toUpperCase()+"%");
		
		if(wherePeriodo){
			q.setParameter("dataEntrada", dataEntrada, TemporalType.DATE);
			q.setParameter("dataSaida", dataSaida, TemporalType.DATE);
		} else if (dataEntrada != null) {
			q.setParameter("dataEntrada", dataEntrada, TemporalType.DATE);
		} else if (dataSaida != null) {
			q.setParameter("dataSaida", dataSaida, TemporalType.DATE);
		}
		
		if(paginacao != null){
			
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT registro.id_registro_entrada) " + sql);

			if(whereId)
				count.setParameter("id", id);
		
			if(whereNomePessoa)
				count.setParameter("nomePessoa", "%"+nomePessoa.toUpperCase()+"%");
		
			if(whereErroOperacao)
				count.setParameter("erroOperacao", "%"+erroOperacao.toUpperCase()+"%");
		
			if(wherePeriodo){
				count.setParameter("dataEntrada", dataEntrada, TemporalType.DATE);
				count.setParameter("dataSaida", dataSaida, TemporalType.DATE);
			} else if (dataEntrada != null) {
				count.setParameter("dataEntrada", dataEntrada, TemporalType.DATE);
			} else if (dataSaida != null) {
				count.setParameter("dataSaida", dataSaida, TemporalType.DATE);
			}
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> resultados = q.getResultList(); 
		
		ArrayList<RegistroEntrada> lista = new ArrayList<RegistroEntrada>();
		
		boolean existe = false;
		for (Object[] obj : resultados) {
			int i = 0;
			RegistroEntrada re = new RegistroEntrada();
			
			re.setId(((BigDecimal)obj[i++]).longValue());
			re.setDataEntrada((Date)obj[i++]);
			re.setDataSaida((Date)obj[i++]);
			re.setIp((String)obj[i++]);
			re.setNavegador((String)obj[i++]);
			re.setNomePessoa((String)obj[i++]);
			
			if(obj[i++] != null){
				re.setExisteErro(true);
			}

			existe = false;
			for(RegistroEntrada r : lista){
				if(r.getId() == re.getId()){
					existe = true;
					break;
				}
			}
			
			if(!existe)
				lista.add(re);
		}		
		return lista;
	}
	
	/**
	 * Método responsável por retornar uma lista de {@link RastreioOperacao} associados 
	 * a um registro de entrada
	 * 
	 * @param idRegistroEntrada
	 * @return
	 * @throws IOException
	 * @throws SQLException
	 */
	public ArrayList<RastreioOperacao> findRastreioOperacaoById(Long idRegistroEntrada) throws IOException, SQLException{
		String select = " SELECT rastreio.ID_RASTREIO_OPERACAO, rastreio.DH_OPERACAO, rastreio.DS_URL, " +
				" rastreio.NR_TEMPO, rastreio.DS_PARAMETRO, erroOperacao.DS_ERRO_OPERACAO ";
		
		String sql = " FROM ppg_auditoria.RASTREIO_OPERACAO rastreio " +
				" LEFT JOIN ppg_auditoria.ERRO_OPERACAO erroOperacao " +
				" 	ON rastreio.ID_ERRO_OPERACAO = erroOperacao.ID_ERRO_OPERACAO " +
				" WHERE rastreio.ID_REGISTRO_ENTRADA = :idRegistroEntrada";
		
		sql += " ORDER BY rastreio.DH_OPERACAO ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		
		q.setParameter("idRegistroEntrada", idRegistroEntrada);
		
		ArrayList<RastreioOperacao> lista = new ArrayList<RastreioOperacao>();

		List<Object[]> resultados = q.getResultList();
		
		for (Object[] obj : resultados) {
			int i = 0;
			RastreioOperacao rp = new RastreioOperacao();
			
			rp.setId(((BigDecimal)obj[i++]).longValue());
			rp.setDataOperacao((Date)obj[i++]);
			rp.setUrl((String)obj[i++]);
			rp.setTempoOperacao(((BigDecimal)obj[i++]).longValue());
			rp.setParametro(parseString(obj[i++]));
			rp.setErroOperacao(new ErroOperacao());
			rp.getErroOperacao().setStackTrace(parseString(obj[i++]));
			
			lista.add(rp);
		}		
		return lista;			
	}
	
	/**
	 * Método responsável por retornar um {@link RegistroEntrada} passando como 
	 * parâmetro um ID
	 * 
	 * @param idRegistroEntrada
	 * @return
	 */
	public RegistroEntrada findRegistroEntradaoById(Long idRegistroEntrada){
		String select = " SELECT registro.id_registro_entrada, registro.DH_ENTRADA, registro.DH_SAIDA, " +
				" registro.NR_IP, registro.DS_NAVEGADOR, pessoaFisica.nm_pessoa, registro.DS_SERVIDOR ";
		
		String sql = " FROM ppg_auditoria.registro_entrada registro " +
				" INNER JOIN corporativo.pessoa pessoaFisica ON " +
				" registro.id_pessoa = pessoaFisica.id_pessoa "+
				" WHERE registro.id_registro_entrada = :idRegistroEntrada";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		
		q.setParameter("idRegistroEntrada", idRegistroEntrada);
		
		@SuppressWarnings("unchecked")
		List<Object[]> resultados = q.getResultList();
		
		RegistroEntrada re = new RegistroEntrada();
		
		for (Object[] obj : resultados) {
			int i = 0;

			re.setId(((BigDecimal)obj[i++]).longValue());
			re.setDataEntrada((Date)obj[i++]);
			re.setDataSaida((Date)obj[i++]);
			re.setIp((String)obj[i++]);
			re.setNavegador((String)obj[i++]);
			re.setNomePessoa((String)obj[i++]);
			re.setServidor((String)obj[i++]);
		}
		return re;
	}
	
	/**
	 * Método responsável por verificar se um registro de entrada contém erro de operação
	 * 
	 * @param idRegistroEntrada
	 * @return
	 * @throws IOException
	 * @throws SQLException
	 */
	public boolean existeErro(Long idRegistroEntrada) throws IOException, SQLException{
		String select = " SELECT erroOperacao.DS_ERRO_OPERACAO ";
		
		String sql = " FROM ppg_auditoria.ERRO_OPERACAO erroOperacao " +
				" LEFT JOIN ppg_auditoria.RASTREIO_OPERACAO rastreio " +
				" 	ON rastreio.ID_ERRO_OPERACAO = erroOperacao.ID_ERRO_OPERACAO " +
				" WHERE rastreio.ID_REGISTRO_ENTRADA = :idRegistroEntrada";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		
		q.setParameter("idRegistroEntrada", idRegistroEntrada);
		
		List<Object[]> resultados = q.getResultList();
		
		if(resultados.size() == 0)
			return false;	
		else
			return true;	
	}
}

