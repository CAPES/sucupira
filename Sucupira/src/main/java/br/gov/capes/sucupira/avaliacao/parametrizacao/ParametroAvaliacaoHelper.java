package br.gov.capes.sucupira.avaliacao.parametrizacao;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.sucupira.avaliacao.dao.ConfiguracaoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.ConfiguracaoAvaliacao;

/**
 * Classe helper de auxílio nas operações de parâmetro
 * 
 * @author Jusabe Samuel
 *
 */
public class ParametroAvaliacaoHelper {

	/** Instância da classe */
	private static ParametroAvaliacaoHelper singleton = new ParametroAvaliacaoHelper();

	/** Cache com os valores dos parâmetros */
	private static Map<String, String> cache = new HashMap<String, String>();
	
	/** Cache com os valores dos parâmetros em objeto */
	private static Map<String, ConfiguracaoAvaliacao> cacheObjeto = new HashMap<String, ConfiguracaoAvaliacao>();

	/** Tempo da última vez em que o valor do parâmetro foi buscado */
	private static Map<String, Long> cacheTime = new HashMap<String, Long>();
	
	/** Cache com o tempo máximo em que o cache de parâmetros é válido */
	private static Map<String, Integer> cacheMaxTime = new HashMap<String, Integer>();

	/** Tempo máximo default para o cache dos parâmetros. */
	private static final int CACHE_TIME = 5*60*1000;

	/**
	 * Construtor
	 */
	private ParametroAvaliacaoHelper() {
	}

	public static ParametroAvaliacaoHelper getInstance() {
		return singleton;
	}

	/**
	 * Busca o objeto do parametro com o código informado.
	 *
	 * @param codigo
	 * @param sistema
	 * @return
	 * @throws DAOException 
	 */
	public ConfiguracaoAvaliacao getObjetoParametro(String codigo) throws DAOException {
		// verifica tempo do cache

		if (cacheObjeto.get(codigo) != null) {
			Long tempo = cacheTime.get(codigo);
			Integer tempoMaximo = cacheMaxTime.get(codigo);
			
			if ( System.currentTimeMillis() - tempo > tempoMaximo ) {
				cacheObjeto.put(codigo, null);
				cache.put(codigo, null);
			}
		}

		if (cacheObjeto.get(codigo) == null) {
			ConfiguracaoAvaliacaoDao dao = BeanUtil.getBean(ConfiguracaoAvaliacaoDao.class);
			ConfiguracaoAvaliacao param = dao.findByNome(codigo);
			
			if (param != null) { 
				String parametro = param.getValor();
				
				if (parametro == null)
					throw new ConfiguracaoAmbienteException("Parâmetro não definido. É necessário ter esse parâmetro para que o sistema funcione corretamente. Código do parâmetro: " + codigo + ".");
				
				cache.put(codigo, parametro);
				cacheObjeto.put(codigo,param);
				cacheTime.put(codigo, System.currentTimeMillis());
				cacheMaxTime.put(codigo, CACHE_TIME);
				
				return param;
			} else {
				throw new ConfiguracaoAmbienteException("Parâmetro não definido. É necessário ter esse parâmetro para que o sistema funcione corretamente. Código do parâmetro: " + codigo + ".");
			}
		} else {
			return cacheObjeto.get(codigo);
		}
	}
	
	/**
	 * Busca um parâmetro com o código informado para o sistema informado.
	 *
	 * @param codigo
	 * @param sistema
	 * @return
	 * @throws DAOException 
	 */
	public String getParametro(String codigo) throws DAOException {
		// verifica tempo do cache

		if (cache.get(codigo) != null) {
			Long tempo = cacheTime.get(codigo);
			Integer tempoMaximo = cacheMaxTime.get(codigo);
			
			if ( System.currentTimeMillis() - tempo > tempoMaximo ) {
				cache.put(codigo, null);
			}
		}

		if (cache.get(codigo) == null) {
			ConfiguracaoAvaliacaoDao dao = BeanUtil.getBean(ConfiguracaoAvaliacaoDao.class);
			ConfiguracaoAvaliacao param = dao.findByNome(codigo);
			
			if (param != null) { 
				String parametro = param.getValor();
				
				if (parametro == null)
					throw new ConfiguracaoAmbienteException("Parâmetro não definido. É necessário ter esse parâmetro para que o sistema funcione corretamente. Código do parâmetro: " + codigo + ".");
				
				cache.put(codigo, parametro);
				cacheTime.put(codigo, System.currentTimeMillis());
				cacheMaxTime.put(codigo, CACHE_TIME);
				
				return parametro;
			} else {
				throw new ConfiguracaoAmbienteException("Parâmetro não definido. É necessário ter esse parâmetro para que o sistema funcione corretamente. Código do parâmetro: " + codigo + ".");
			}
		} else {
			return cache.get(codigo);
		}
	}

	/**
	 * Esse método retorna o parâmetro que possui o código passado, convertido
	 * para int
	 *
	 * @param codigo
	 * @return
	 * @throws DAOException 
	 */
	public int getParametroInt(String codigo) throws DAOException {
		String param = getParametro(codigo);
		
		try {
			return Integer.parseInt(param.trim());			
		} catch(NumberFormatException e) {
			cache.remove(codigo);
			throw new ConfiguracaoAmbienteException("O parâmetro de código \"" + codigo + "\" deveria ser numérico, mas o seu valor está \"" + param + "\".");			
		}
	}

	/**
	 * Esse método retorna o parâmetro que possui o código passado, convertido
	 * para um array de ints
	 * 
	 * @param codigo
	 * @return
	 * @throws DAOException 
	 */
	public int[] getParametroIntArray(String codigo) throws DAOException {
		String[] partes = getParametroStringArray(codigo);
		int[] result = new int[partes.length];

		try {
			int i = 0;
			for (String p : partes)
				result[i++] = Integer.parseInt(p.trim());
			return result;	
		} catch(NumberFormatException e) {
			String valor = getParametro(codigo);
			cache.remove(codigo);
			throw new ConfiguracaoAmbienteException("O parâmetro de código \"" + codigo + "\" deveria ser uma lista de números separados por vírgulas, mas o seu valor está \"" + valor + "\".");			
		}
	}
	
	/**
	 * Esse método retorna o parâmetro que possui o código passado, convertido
	 * para um array de Long
	 * 
	 * @param codigo
	 * @return
	 * @throws DAOException 
	 */
	public Long[] getParametroLongArray(String codigo) throws DAOException {
		String[] partes = getParametroStringArray(codigo);
		Long[] result = new Long[partes.length];
		
		try {
			int i = 0;
			for (String p : partes)
				result[i++] = Long.parseLong(p.trim());
			return result;	
		} catch(NumberFormatException e) {
			String valor = getParametro(codigo);
			cache.remove(codigo);
			throw new ConfiguracaoAmbienteException("O parâmetro de código \"" + codigo + "\" deveria ser uma lista de números separados por vírgulas, mas o seu valor está \"" + valor + "\".");			
		}
	}

	/**
	 * Esse método retorna o parâmetro que possui o código passado, convertido
	 * para um array de Integer
	 * 
	 * @param codigo
	 * @return
	 * @throws DAOException 
	 */
	public Integer[] getParametroIntegerArray(String codigo) throws DAOException {
		String[] partes = getParametroStringArray(codigo);
		Integer[] result = new Integer[partes.length];
		
		try {
			int i = 0;
			for (String p : partes)
				result[i++] = Integer.parseInt(p.trim());
			return result;	
		} catch(NumberFormatException e) {
			String valor = getParametro(codigo);
			cache.remove(codigo);
			throw new ConfiguracaoAmbienteException("O parâmetro de código \"" + codigo + "\" deveria ser uma lista de números separados por vírgulas, mas o seu valor está \"" + valor + "\".");			
		}
	}

	/**
	 * Esse método retorna o parâmetro que possui o código passado, convertido
	 * para um array de Strings
	 * 
	 * @param codigo
	 * @return
	 * @throws DAOException 
	 */
	public String[] getParametroStringArray(String codigo) throws DAOException {
		String param = getParametro(codigo);
		return param.split(",");
	}

	/**
	 * Esse método retorna o parâmetro que possui o cádigo passado, convertido
	 * para int
	 *
	 * @param codigo
	 * @return
	 * @throws DAOException 
	 */
	public long getParametroLong(String codigo) throws DAOException {
		String param = getParametro(codigo);
		
		try {
			return Long.parseLong(param);	
		} catch(NumberFormatException e) {
			cache.remove(codigo);
			throw new ConfiguracaoAmbienteException("O parâmetro de código \"" + codigo + "\" deveria ser numérico, mas o seu valor está \"" + param + "\".");			
		}
	}

	/**
	 * Esse método retorna o parâmetro que possui o código passado no formato
	 * double
	 *
	 * @param codigo
	 * @return
	 * @throws DAOException 
	 */
	public double getParametroDouble(String codigo) throws DAOException {
		String param = getParametro(codigo);
		
		try {
			return Double.parseDouble(param);	
		} catch(NumberFormatException e) {
			cache.remove(codigo);
			throw new ConfiguracaoAmbienteException("O parâmetro de código \"" + codigo + "\" deveria ser numérico decimal, mas o seu valor está \"" + param + "\".");			
		}
		
	}

	/**
	 * Esse método retorna o parâmetro que possui o código passado no formato
	 * double
	 *
	 * @param codigo
	 * @return
	 * @throws DAOException 
	 */
	public Date getParametroDate(String codigo) throws DAOException {
		String param = getParametro(codigo);
		
		try {
			return new Date(Long.parseLong(param));	
		} catch(NumberFormatException e) {
			cache.remove(codigo);
			throw new ConfiguracaoAmbienteException("O parâmetro de código \"" + codigo + "\" deveria ser um valor numérico, mas o seu valor está \"" + param + "\".");			
		}
	}

	/**
	 * Retorna o parâmetro que possui o código informado no formato boolean
	 *
	 * @param bloqueioConsolidacaoAvaliacao
	 * @return
	 * @throws DAOException 
	 */
	public boolean getParametroBoolean(String codigo) throws DAOException {
		String param = getParametro(codigo);
		return new Boolean(param);
	}

	/**
	 * Retorna o parâmetro que possui o código informado no formato Map
	 * @param codigo
	 * @return
	 * @throws DAOException 
	 */
	public Map<String, String> getParametroMap(String codigo) throws DAOException {
		String param = getParametro(codigo);
		Map<String, String> result = new HashMap<String, String>();
		
		for (String linha : param.split("\n")) {
			String[] partes = linha.split("=");
			result.put(partes[0].trim(), partes[1].trim());
		}
		
		return result;
	}
	
	/**
	 * Apaga todo o cache de parâmetros do sistema informado
	 *
	 * @param sistema
	 */
	public void resetCache() {
		cache = new HashMap<String, String>();
		cacheObjeto = new HashMap<String, ConfiguracaoAvaliacao>();
	}
}
