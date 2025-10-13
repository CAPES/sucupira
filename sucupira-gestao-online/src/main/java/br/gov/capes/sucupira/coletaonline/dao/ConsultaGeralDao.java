package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;

/**
 * DAO responsável por realizar consultas referentes à consulta geral
 * 
 * @author Jusabe Samuel
 *
 */	
public class ConsultaGeralDao extends GenericDao{
	
	/**
	 * Responsável por preencher os nomes e siglas das instituições de ensino
	 * 
	 * @param idsPessoaIes
	 * @return
	 */
	public Map<Long, String> preencherNomesIes(Collection<Long> idsPessoaIes) {
		
		Map<Long, String> mapa = new HashMap<Long, String>();
		
		if(ValidatorUtil.isEmpty(idsPessoaIes)){
			return mapa;
		}
		
		String sql = " SELECT pessoa.id_pessoa, pessoa.nm_pessoa, ies.sg_instituicao_ensino " +
					 " FROM corporativo.pessoa pessoa " +
					 " JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = pessoa.id_pessoa " +
					 " WHERE " + SQLUtil.gerarStringIn("pessoa.id_pessoa", idsPessoaIes);
	
		Query q = getEntityManager().createNativeQuery(sql);
		
		@SuppressWarnings("unchecked")
		List<Object[]>resultados = q.getResultList();
		
		for(Object[] obj: resultados){
			int i = 0;
			
			Long idPessoa = ((BigDecimal)obj[i++]).longValue();
			String nomePessoa = ((String)obj[i++]);
			String siglaIes = ((String)obj[i++]);
			
			mapa.put(idPessoa, siglaIes+" - "+nomePessoa);
		}
		
		return mapa;
	}
	
	/**
	 * Responsável por preencher os nomes e códigos dos programas
	 * 
	 * @param idsPrograma
	 * @return
	 */
	public Map<Long, String> preencherNomesPrograma(Collection<Long> idsPrograma) {
		
		
		Map<Long, String> mapa = new HashMap<Long, String>();
		
		if(ValidatorUtil.isEmpty(idsPrograma)){
			return mapa;
		}
		
		String sql = " SELECT programa.ID_PROGRAMA, programa.NM_PROGRAMA, programa.CD_PROGRAMA_PPG " +
					 " FROM ppg_gestao.PROGRAMA_PPG programa " +
					 " WHERE " + SQLUtil.gerarStringIn("programa.ID_PROGRAMA", idsPrograma);
	
		Query q = getEntityManager().createNativeQuery(sql);
		
		@SuppressWarnings("unchecked")
		List<Object[]>resultados = q.getResultList();
		
		for(Object[] obj: resultados){
			int i = 0;
			
			Long idPrograma = ((BigDecimal)obj[i++]).longValue();
			String nomePrograma = ((String)obj[i++]);
			String codigoPrograma = ((String)obj[i++]);
			
			mapa.put(idPrograma, nomePrograma+" ("+codigoPrograma+")");
		}
		
		return mapa;
	}
	
	/**
	 * Responsável por retornar à quantidade de projetos associados ao calendário
	 * 
	 * @param idRelacionamentoPessoa
	 * @param calendariosEvento
	 * @return
	 */
	public Map<Long, Integer> qtProjetosPesquisaByCalendario(long idRelacionamentoPessoa, List<CalendarioEvento> calendariosEvento){
		
		String sql = " SELECT pp.id_projeto_pesquisa, mp.dt_inicio " +
						
						" FROM ppg_online.projeto_pesquisa pp " +
						
						" JOIN ppg_online.membro_projeto mp ON mp.id_projeto_pesquisa = pp.id_projeto_pesquisa " +
						
						" JOIN corporativo.relacionamento_pessoa rp ON rp.id_relacionamento = mp.id_relacionamento " +
						
						" WHERE pp.dh_fim IS NULL " +
						" AND rp.id_relacionamento = :idRelacionamentoPessoa " +
						" AND mp.dt_fim IS NULL ";
		
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idRelacionamentoPessoa", idRelacionamentoPessoa);
		
		@SuppressWarnings("unchecked")
		List<Object[]>resultados = q.getResultList();
		
		Map<Long, Integer> mapa = new HashMap<Long, Integer>();
		for(Object[] obj: resultados){
			int i = 0;
			
			Date dataInicioMembro = (Date)obj[i++];
			
			for(CalendarioEvento calendario :calendariosEvento){
				if(dataEncaixa(calendario, dataInicioMembro)){
					
					if(!mapa.containsKey(calendario.getId()))
						mapa.put(calendario.getId(), 0);
					
					mapa.put(calendario.getId(), mapa.get(calendario.getId()) + 1);
				}
			}
		}
		
		return mapa;
	}

	private boolean dataEncaixa(CalendarioEvento calendario,
			Date dataInicioMembro) {
		
		return (
				(dataInicioMembro.equals(calendario.getDataInicial()) || dataInicioMembro.after(calendario.getDataInicial()))
				&&
				(dataInicioMembro.equals(calendario.getDataFinal()) || dataInicioMembro.before(calendario.getDataFinal()))
				);
	}
	
	/**
	 * Consulta que retorna num mapa o identificador e o nome das Instituições de ensino passadas como parâmetro.
	 * @param idsPessoaIes
	 * @return
	 */
	public Map<Long, String> preencherApenasNomesIes(Collection<Long> idsPessoaIes) {
		
		Map<Long, String> mapa = new HashMap<Long, String>();
		
		if(ValidatorUtil.isEmpty(idsPessoaIes)){
			return mapa;
		}
		
		String sql = " SELECT pessoa.id_pessoa, pessoa.nm_pessoa " +
					 " FROM corporativo.pessoa pessoa " +
					 " JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = pessoa.id_pessoa " +
					 " WHERE " + SQLUtil.gerarStringIn("pessoa.id_pessoa", idsPessoaIes);
	
		Query q = getEntityManager().createNativeQuery(sql);
		
		@SuppressWarnings("unchecked")
		List<Object[]>resultados = q.getResultList();
		
		for(Object[] obj: resultados){
			int i = 0;
			
			Long idPessoa = ((BigDecimal)obj[i++]).longValue();
			String nomePessoa = ((String)obj[i++]);
			
			mapa.put(idPessoa, nomePessoa);
		}
		
		return mapa;
	}
	
	/**
	 * Consulta que retorna num mapa o identificador e a sigla das Instituições de ensino passadas como parâmetro.
	 * @param idsPessoaIes
	 * @return
	 */
	public Map<Long, String> preencherApenasSiglasIes(Collection<Long> idsPessoaIes) {
		
		Map<Long, String> mapa = new HashMap<Long, String>();
		
		if(ValidatorUtil.isEmpty(idsPessoaIes)){
			return mapa;
		}
		
		String sql = " SELECT pessoa.id_pessoa, ies.sg_instituicao_ensino " +
					 " FROM corporativo.pessoa pessoa " +
					 " JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = pessoa.id_pessoa " +
					 " WHERE " + SQLUtil.gerarStringIn("pessoa.id_pessoa", idsPessoaIes);
	
		Query q = getEntityManager().createNativeQuery(sql);
		
		@SuppressWarnings("unchecked")
		List<Object[]>resultados = q.getResultList();
		
		for(Object[] obj: resultados){
			int i = 0;
			
			Long idPessoa = ((BigDecimal)obj[i++]).longValue();
			String sigla = ((String)obj[i++]);
			
			mapa.put(idPessoa, sigla);
		}
		
		return mapa;
	}
	
	/**
	 * Responsável por preencher no mapa apenas os identificadores e os nomes dos programas passados como parâmetro
	 * 
	 * @param idsPrograma
	 * @return
	 */
	public Map<Long, String> preencherApenasNomesPrograma(Collection<Long> idsPrograma) {
		
		
		Map<Long, String> mapa = new HashMap<Long, String>();
		
		if(ValidatorUtil.isEmpty(idsPrograma)){
			return mapa;
		}
		
		String sql = " SELECT programa.ID_PROGRAMA, programa.NM_PROGRAMA " +
					 " FROM ppg_gestao.PROGRAMA_PPG programa " +
					 " WHERE " + SQLUtil.gerarStringIn("programa.ID_PROGRAMA", idsPrograma);
	
		Query q = getEntityManager().createNativeQuery(sql);
		
		@SuppressWarnings("unchecked")
		List<Object[]>resultados = q.getResultList();
		
		for(Object[] obj: resultados){
			int i = 0;
			
			Long idPrograma = ((BigDecimal)obj[i++]).longValue();
			String nomePrograma = ((String)obj[i++]);
			
			mapa.put(idPrograma, nomePrograma);
		}
		
		return mapa;
	}
	/**
	 * Responsável por preencher apenas os identificadores e os códigos dos programas passados como parâmetro
	 * 
	 * @param idsPrograma
	 * @return
	 */
	public Map<Long, String> preencherApenasCodigosPrograma(Collection<Long> idsPrograma) {
		
		
		Map<Long, String> mapa = new HashMap<Long, String>();
		
		if(ValidatorUtil.isEmpty(idsPrograma)){
			return mapa;
		}
		
		String sql = " SELECT programa.ID_PROGRAMA, programa.CD_PROGRAMA_PPG " +
					 " FROM ppg_gestao.PROGRAMA_PPG programa " +
					 " WHERE " + SQLUtil.gerarStringIn("programa.ID_PROGRAMA", idsPrograma);
	
		Query q = getEntityManager().createNativeQuery(sql);
		
		@SuppressWarnings("unchecked")
		List<Object[]>resultados = q.getResultList();
		
		for(Object[] obj: resultados){
			int i = 0;
			
			Long idPrograma = ((BigDecimal)obj[i++]).longValue();
			String codigoPrograma = ((String)obj[i++]);
			
			mapa.put(idPrograma, codigoPrograma);
		}
		
		return mapa;
	}
	
}
