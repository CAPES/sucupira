package br.gov.capes.sucupira.coletaonline.dao;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.ControladorLimiteConsulta;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * Responsável realizar as consultas que diz respeito às linhas de pesquisa
 * 
 * @author Bernardo Souza
 *
 */
public class LinhaPesquisaDao extends GenericDao{
	
	/**
	 * Busca todas as {@link LinhaPesquisa} com um Nome e {@link Programa}
	 * @param linhaPesquisa
	 * @param idPrograma
	 * @return
	 */
	public List<LinhaPesquisa> findByNomeExato(String linhaPesquisa, long idPrograma){
		return findGeral(true, linhaPesquisa, null, null, 0, null, null, idPrograma, false, false, null, false);
	}
	
	/**
	 * Busca todas as {@link LinhaPesquisa} de um {@link Programa}
	 * @param idPrograma
	 * @return
	 */
	public List<LinhaPesquisa> findByPrograma(long idPrograma){
		return findGeral(idPrograma, 0);
	}
	
	/**
	 * Busca todas as {@link LinhaPesquisa} de acordo com uma {@link AreaConcentracaoPrograma}
	 * @param idAreaConcentracao
	 * @return
	 */
	public List<LinhaPesquisa> findByAreaConcentracao(long idAreaConcentracao){
		HashMap<AreaConcentracaoPrograma, List<LinhaPesquisa>> mapaArea = findByAreaConcentracao(Arrays.asList(idAreaConcentracao));
		AreaConcentracaoPrograma area = new AreaConcentracaoPrograma(idAreaConcentracao);
		if(mapaArea.containsKey(area)){
			return mapaArea.get(area);
		}
		return new ArrayList<>();
	}
	
	/**
	 * Retorna as linhas de pesquisa agrupadas pela área de concentração
	 * @param idsAreas
	 * @return
	 */
	public HashMap<AreaConcentracaoPrograma, List<LinhaPesquisa>> findByAreaConcentracao(Collection<Long> idsAreas){
		
		HashMap<AreaConcentracaoPrograma, List<LinhaPesquisa>> mapa = new HashMap<AreaConcentracaoPrograma, List<LinhaPesquisa>>();
		
		List<LinhaPesquisa> linhas = findGeral(false, null, idsAreas, null, 0, null, null, 0, false, false, null, false);
		for(LinhaPesquisa linha : linhas){
			
			if(isNotEmpty(linha.getAreaConcentracaoPrograma())){
				if(!mapa.containsKey(linha.getAreaConcentracaoPrograma())){
					mapa.put(linha.getAreaConcentracaoPrograma(), new ArrayList<LinhaPesquisa>());
				}
				
				mapa.get(linha.getAreaConcentracaoPrograma()).add(linha);
			}
			
		}
		
		return mapa;
	}
	
	/**
	 * Busca todas as {@link LinhaPesquisa} baseadas nos parametros passados
	 * @param idPrograma
	 * @param ano
	 * @return
	 */
	public List<LinhaPesquisa> findGeral(long idPrograma, int ano){
		return findGeral(false, null, null, null, ano, null, null, idPrograma, false, false, null, false);
	}
	
	/**
	 * Busca as {@link LinhaPesquisa} criadas até um ano ou data específica.
	 * @param idPrograma
	 * @param data
	 * @param ano
	 * @return
	 */
	public List<LinhaPesquisa> findByProgramaCriadoAteDataAno(long idPrograma, Date data, int ano) {
		List<LinhaPesquisa> linhasRetorno = new ArrayList<>();
		List<LinhaPesquisa> linhas = findByPrograma(idPrograma);
		for(LinhaPesquisa linha : linhas){
			if(data != null){
				if(CalendarUtil.isOrdemTemporal(linha.getDhInicio(), data, true)){
					linhasRetorno.add(linha);
				}
			}else{
				if(CalendarUtil.getAno(linha.getDhInicio()) <= ano){
					linhasRetorno.add(linha);
				}
			}
		}
		return linhasRetorno;
	}
	
	/**
	 * Busca todas as {@link LinhaPesquisa} para a listagem da mesma com base nos filtros informados
	 * @param nomeLinhaConsulta
	 * @param nomeAreaConsulta
	 * @param dataInicio
	 * @param dataFim
	 * @param idPrograma
	 * @param excluirLinhaSemArea
	 * @param somenteLinhaSemArea
	 * @param paginacao
	 * @return
	 */
	public List<LinhaPesquisa> findGeralListagem(String nomeLinhaConsulta, String nomeAreaConsulta, Date dataInicio, Date dataFim, long idPrograma, boolean excluirLinhaSemArea, boolean somenteLinhaSemArea, PaginacaoListagem paginacao, boolean linhasAtivas) {
		return findGeral(false, nomeLinhaConsulta, null, nomeAreaConsulta, 0, dataInicio, dataFim, idPrograma, true, false, paginacao, linhasAtivas);
	}
	
	/**
	 * Busca todas as {@link LinhaPesquisa} baseadas nos parametros passados
	 * @param buscarPeloNomeExatoLinha
	 * @param linhaPesquisa
	 * @param idsAreas
	 * @param areaConcentracao
	 * @param ano
	 * @param inicio
	 * @param fim
	 * @param idPrograma
	 * @param excluirLinhaSemArea
	 * @param somenteLinhaSemArea
	 * @param paginacao
	 * @return
	 */
	public List<LinhaPesquisa> findGeral(boolean buscarPeloNomeExatoLinha, String linhaPesquisa, 
										Collection<Long> idsAreas, String areaConcentracao,
										int ano, Date inicio , Date fim, 
										long idPrograma, 
										boolean excluirLinhaSemArea, boolean somenteLinhaSemArea, 
										PaginacaoListagem paginacao, boolean linhasAtivas) {
		
		String select = " SELECT linha.id_linha_pesquisa, linha.nm_linha_pesquisa, " +
						" linha.dh_inicio, linha.dh_fim, linha.DS_LINHA_PESQUISA, " +
						" linha.id_programa, " +
						" area_concentracao.id_area_concentracao_programa, area_concentracao.nm_area_concentracao_programa ";
		
		String sql = 	" FROM ppg_online.linha_pesquisa linha " +
						" LEFT JOIN ppg_online.area_concentracao_programa area_concentracao ON area_concentracao.id_area_concentracao_programa = linha.id_area_concentracao_programa " +
						
						" WHERE 1=1 ";
		
		if(somenteLinhaSemArea){
			sql += " AND linha.id_area_concentracao_programa IS NULL ";
		}
		
		if(excluirLinhaSemArea){
			sql += " AND linha.id_area_concentracao_programa IS NOT NULL ";
		}
		
		if(isNotEmpty(linhaPesquisa)){
			if(buscarPeloNomeExatoLinha){
				sql += " AND UPPER(TRIM(linha.nm_linha_pesquisa)) = UPPER(TRIM(:linhaPesquisa)) ";
			}else{
				sql += " AND " + SQLUtil.gerarLikeSemAcentos("linha.nm_linha_pesquisa", ":linhaPesquisa") + " ";
			}
		}
		
		if(isNotEmpty(idsAreas)){
			sql += " AND " + SQLUtil.gerarStringIn("linha.id_area_concentracao_programa", idsAreas);
		}
		
		if(isNotEmpty(areaConcentracao)){
			sql += " AND " + SQLUtil.gerarLikeSemAcentos("area_concentracao.nm_area_concentracao_programa", ":areaConcentracao") + " ";
		}
		
		if(isNotEmpty(idPrograma)){
			sql += " AND linha.id_programa = :idPrograma ";
		}
		
		if(isNotEmpty(ano)){
			sql += 	" AND EXTRACT(YEAR FROM linha.dh_inicio) <= :ano " +
					" AND ( " +
					"	EXTRACT(YEAR FROM linha.dh_fim) >= :ano " +
					"	OR linha.dh_fim IS NULL " +
					" ) ";
		}
		
		if(isNotEmpty(inicio)){
			sql += " AND linha.dh_inicio >= :inicio ";
		}
		
		if(isNotEmpty(fim)){
			sql += 	" AND ( " +
					"	linha.dh_fim <= :fim " +
					"	OR linha.dh_fim IS NULL " +
					" ) ";
		}
		
		if(linhasAtivas){
			sql += "AND (linha.dh_fim IS NULL OR linha.dh_fim >= SYSDATE) ";
		}
		
		sql += " ORDER BY linha.nm_linha_pesquisa ASC ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		
		setParametrosFindGeral(buscarPeloNomeExatoLinha, linhaPesquisa, areaConcentracao, ano, inicio, fim, idPrograma, q);
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery(" SELECT COUNT(DISTINCT linha.id_linha_pesquisa) " + sql);

			setParametrosFindGeral(buscarPeloNomeExatoLinha, linhaPesquisa, areaConcentracao, ano, inicio, fim, idPrograma, count);
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<LinhaPesquisa> linhas = new ArrayList<LinhaPesquisa>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {
			int i = 0;
			
			LinhaPesquisa linha = new LinhaPesquisa();
			linha.setId(parseLong(obj[i++]));
			linha.setNome((String)obj[i++]);
			linha.setDhInicio(parseDate(obj[i++]));
			linha.setDhFim(parseDate(obj[i++]));
			linha.setDescricao(parseString(obj[i++]));
			linha.setPrograma(new Programa(parseLong(obj[i++])));
			
			linha.getAreaConcentracaoPrograma().setId(parseLong(obj[i++]));
			linha.getAreaConcentracaoPrograma().setNome(parseString(obj[i++]));				
			
			linhas.add(linha);
		}
		
		return linhas;
	}

	/**
	 * Seta os parâmetros da consulta geeral de {@link LinhaPesquisa}
	 * @param buscarPeloNomeExatoLinha
	 * @param linhaPesquisa
	 * @param areaConcentracao
	 * @param ano
	 * @param inicio
	 * @param fim
	 * @param idPrograma
	 * @param q
	 */
	private void setParametrosFindGeral(boolean buscarPeloNomeExatoLinha, String linhaPesquisa, String areaConcentracao, int ano, Date inicio, Date fim, long idPrograma, Query q) {
		if(isNotEmpty(linhaPesquisa)){
			if(buscarPeloNomeExatoLinha){
				q.setParameter("linhaPesquisa", linhaPesquisa.trim());
			}else{
				q.setParameter("linhaPesquisa", "%"+linhaPesquisa.toUpperCase().trim()+"%");
			}
		}
		if(isNotEmpty(areaConcentracao)){
			q.setParameter("areaConcentracao", "%"+areaConcentracao.toUpperCase().trim()+"%");
		}
		if(isNotEmpty(idPrograma)){
			q.setParameter("idPrograma", idPrograma);
		}
		if(isNotEmpty(ano)){
			q.setParameter("ano", ano);
		}
		if(isNotEmpty(inicio)){
			q.setParameter("inicio", inicio);
		}
		if(isNotEmpty(fim)){
			q.setParameter("fim", fim);
		}
	}
	
	/**
	 * Retorna a linha dos projetos de pesquisa em um determinado ano
	 * @param idsProjetos
	 * @return
	 */
	public HashMap<ProjetoPesquisa, LinhaPesquisa> findByProjetoPesquisaAno(Collection<Long> idsProjetos, int ano){
		
		HashMap<ProjetoPesquisa, LinhaPesquisa> mapa = new HashMap<ProjetoPesquisa, LinhaPesquisa>();
		
		String hql = " SELECT linha.nome " +
					 " FROM ppg_online.projeto_linha_pesquisa projeto_linha " +
					 " LEFT JOIN projeto.linhaPesquisa linha " +
					 " WHERE projeto_linha.dt_inicio = ( " +
					 "	SELECT MAX(max_ano.dt_inicio) " +
					 "	FROM " +
					 "	WHERE EXTRACT(YEAR FROM ) <= :ano " +
					 " ) ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("ano", ano);
		
		return mapa;
	}
	
	/**
	 * Recupera o número total de {@link LinhaPesquisa} que possuem {@link AreaConcentracaoPrograma} vigentes. 
	 * 
	 * @param idPrograma
	 * @param anoReferencia
	 * @return
	 */	
	public int findTotalLinhasPesquisa(long idPrograma, long anoReferencia) {
		
		String sql ="SELECT COUNT(DISTINCT linha.ID_LINHA_PESQUISA) " +
					" FROM PPG_ONLINE.LINHA_PESQUISA linha " +
					" INNER JOIN PPG_GESTAO.PROGRAMA_PPG prog ON prog.ID_PROGRAMA = linha.ID_PROGRAMA " +
					" INNER JOIN PPG_ONLINE.AREA_CONCENTRACAO_PROGRAMA area ON area.ID_AREA_CONCENTRACAO_PROGRAMA = linha.ID_AREA_CONCENTRACAO_PROGRAMA " +
					" WHERE (" +
					"			EXTRACT(YEAR FROM linha.DH_INICIO) <= :anoReferencia " +
					" 			AND ( EXTRACT(YEAR FROM linha.DH_FIM) IS NULL " +
					" 			OR EXTRACT(YEAR FROM linha.DH_FIM) >= :anoReferencia) " +
					"		) " +
					" AND prog.ID_PROGRAMA = :idPrograma " +
					" AND linha.ID_AREA_CONCENTRACAO_PROGRAMA IS NOT NULL " +
					" AND  (" +
					"			EXTRACT(YEAR FROM area.DH_INICIO) <= :anoReferencia " +
					" 			AND (EXTRACT(YEAR FROM area.DH_FIM) >= :anoReferencia " +
					" 			OR EXTRACT(YEAR FROM area.DH_FIM) IS NULL)" +
					"		)"; 	
									  
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("anoReferencia", anoReferencia);
		
		BigDecimal num = (BigDecimal) q.getSingleResult();
		return num.intValue();
	}

	/**
	 * Responsável por realizar uma consulta geral das {@link LinhaPesquisa}
	 * 
	 * @param linhaPesquisa
	 * @param areaConcentracao
	 * @param nmAreaAvaliacao 
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<LinhaPesquisa>>> findGeralLinhaPesquisa(String linhaPesquisa, String areaConcentracao, String nmAreaAvaliacao, long idPrograma, 
			Long idIes, Date dataInicial, Date dataFinal, ControladorLimiteConsulta limite) {
		
		boolean filtroLinhaPesquisa = !isEmpty(linhaPesquisa);
		boolean filtroAreaConcentracao = !isEmpty(areaConcentracao);
		boolean filtroPrograma = !isEmpty(idPrograma);
		boolean filtroIes = !isEmpty(idIes);
		boolean filtroDataInicial = !isEmpty(dataInicial);
		boolean filtroDataFinal = !isEmpty(dataFinal);
		boolean filtroAreaAvaliacao = !isEmpty(nmAreaAvaliacao);
		
		String select = "SELECT lp.id, lp.nome, lp.dhInicio, lp.dhFim , ac.id, ac.nome, p.id, p.nome, pIes.id, ies.id  ";
		
		String hql = " FROM LinhaPesquisa lp " +
				 	 " INNER JOIN lp.areaConcentracaoPrograma ac "+	
					 " INNER JOIN lp.programa p " +
					 " INNER JOIN p.programasInstituicaoEnsino pIes " +
					 " INNER JOIN pIes.instituicaoEnsino ies " +
					 " INNER JOIN p.areaConhecimento areaConhecimento " +
					 " INNER JOIN areaConhecimento.areaAvaliacao areaAvaliacao";		
				
		hql += " WHERE  pIes.principal = true ";
		
		if(filtroLinhaPesquisa)
			hql += "AND " + SQLUtil.gerarLikeSemAcentos("lp.nome", ":linhaPesquisa") + " ";
		
		if(filtroAreaConcentracao)
			hql += "AND " + SQLUtil.gerarLikeSemAcentos("ac.nome", ":areaConcentracao") + " ";
		
		if(filtroPrograma)
			hql += "AND p.id = :idPrograma ";
		
		if(filtroIes)
			hql += "AND ies.id = :idIes ";
		
		if(filtroDataInicial){
			hql += " AND lp.dhInicio >= :dataInicial " +
					" AND ac.dataInclusao >= :dataInicial ";			
		}
		
		if(filtroDataFinal){
			hql +=  " AND lp.dhFim <= :dataFinal " +
					" AND ac.dataExclusao <= :dataFinal ";			
		}
		
		if(filtroAreaAvaliacao)
			hql += "AND " + SQLUtil.gerarLikeSemAcentos("areaAvaliacao.nome", ":nmAreaAvaliacao") + " ";
			
		hql += " ORDER BY lp.nome";
		
		Query q = getEntityManager().createQuery(select + hql);
		
		if(filtroLinhaPesquisa)
			q.setParameter("linhaPesquisa", "%"+linhaPesquisa.toUpperCase()+"%");
		
		if(filtroAreaConcentracao)
			q.setParameter("areaConcentracao", "%"+areaConcentracao.toUpperCase()+"%");
		
		if(filtroPrograma)
			q.setParameter("idPrograma", idPrograma);	
		
		if(filtroIes)
			q.setParameter("idIes", idIes);
		
		if(filtroDataInicial)
			q.setParameter("dataInicial", dataInicial);
		
		if(filtroDataFinal)
			q.setParameter("dataFinal", dataFinal);
		
		if(filtroAreaAvaliacao)
			q.setParameter("nmAreaAvaliacao", "%" + nmAreaAvaliacao.toUpperCase() + "%");
				
		if(limite != null) {
			
			Query count = getEntityManager().createQuery(" SELECT COUNT(DISTINCT lp.id) " + hql);
			
			if(filtroLinhaPesquisa)
				count.setParameter("linhaPesquisa", "%"+linhaPesquisa.toUpperCase()+"%");
			
			if(filtroAreaConcentracao)
				count.setParameter("areaConcentracao", "%"+areaConcentracao.toUpperCase()+"%");
			
			if(filtroAreaAvaliacao)
				count.setParameter("nmAreaAvaliacao", "%" + nmAreaAvaliacao.toUpperCase() + "%");
			
			if(filtroPrograma)
				count.setParameter("idPrograma", idPrograma);	
			
			if(filtroIes)
				count.setParameter("idIes", idIes);
			
			if(filtroDataInicial)
				count.setParameter("dataInicial", dataInicial);
			
			if(filtroDataFinal)
				count.setParameter("dataFinal", dataFinal);
			
			
			Long quant = ((Long) count.getSingleResult());
			limite.setQuantidadeTotalRegistro(Integer.parseInt(quant.toString()));
			q.setMaxResults(limite.getLimiteMaximoConsulta());
		}
		
		return montarResultado(q.getResultList());	
	}

	/**
	 * Retorna um mapa com as {@link LinhaPesquisa}
	 * 
	 * @param lista
	 * @return
	 */
	private LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<LinhaPesquisa>>>  montarResultado(List<Object> lista) {
		
		LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<LinhaPesquisa>>>  mapa = new LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<LinhaPesquisa>>>();
		
		for(int i = 0; i < lista.size(); i++){
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			LinhaPesquisa lpesquisa = new LinhaPesquisa();			
			lpesquisa.setAreaConcentracaoPrograma(new AreaConcentracaoPrograma());
			
			Long idLinha = ((Long)obj[j++]);
			String nmLinha = ((String)obj[j++]);
			Date inicio = ((Date) obj[j++]);
			Date fim = ((Date) obj[j++]);
			Long idArea = ((Long)obj[j++]);
			String nmArea = ((String)obj[j++]);
			Long idPrograma = ((Long)obj[j++]);
			String nmPrograma = ((String)obj[j++]);
			j++; //idPies 
			Long idIes = ((Long)obj[j++]);
			
			lpesquisa.setId(idLinha);
			lpesquisa.setNome(nmLinha);
			lpesquisa.setDhInicio(inicio);
			lpesquisa.setDhFim(fim);
			lpesquisa.getAreaConcentracaoPrograma().setId(idArea);
			lpesquisa.getAreaConcentracaoPrograma().setNome(nmArea);
			lpesquisa.getPrograma().setId(idPrograma);
			lpesquisa.getPrograma().setNome(nmPrograma);
						
			
			if(!mapa.containsKey(idIes))
				mapa.put(idIes, new LinkedHashMap<Long, ArrayList<LinhaPesquisa>>());
			
			if(!mapa.get(idIes).containsKey(idPrograma))
				mapa.get(idIes).put(idPrograma, new ArrayList<LinhaPesquisa>());
			
			boolean existeLinhaPesquisa = false;
			for(LinhaPesquisa linha : mapa.get(idIes).get(idPrograma)) {
				if(linha.getId() == lpesquisa.getId()){
					existeLinhaPesquisa = true;
					break;
				}
			}
			
			if(!existeLinhaPesquisa) {
				mapa.get(idIes).get(idPrograma).add(lpesquisa);
			} 
		}
		return mapa;
	}
	
	/**
	 * Retorna as linhas de pesquisa associadas ao programa no portal público
	 * 
	 * @param idPrograma
	 * @param nomeLinha
	 * @param paginacao
	 * @return
	 */
	public List<HashMap<String, Object>> consultaPUBLICA(long idIes, long idPrograma, String nomeLinha, int ano, PaginacaoListagem paginacao) {
		
		String select = " SELECT ppg.cd_programa_ppg, ppg.NM_PROGRAMA, linha.NM_LINHA_PESQUISA, area.NM_AREA_CONCENTRACAO_PROGRAMA, " +
						" linha.DH_INICIO, linha.DH_FIM ";
		
		String sql = 	" FROM ppg_online.linha_pesquisa linha " +
				 		" JOIN ppg_online.area_concentracao_programa area  " +
				 			" ON area.id_area_concentracao_programa = linha.id_area_concentracao_programa  " +
				 		" INNER JOIN ppg_gestao.programa_ppg ppg on ppg.ID_PROGRAMA = linha.ID_PROGRAMA " + 
				 		" INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pies on pies.ID_PROGRAMA = ppg.id_programa " +
				 		" INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO ies on ies.ID_INSTITUICAO_ENSINO = pies.ID_INSTITUICAO_ENSINO " +
				 		" WHERE ( EXTRACT(YEAR FROM linha.dh_inicio) <= :ano " +  
				 		" AND (linha.dh_fim IS NULL OR EXTRACT(YEAR FROM linha.dh_fim) >= :ano)) ";
		
		if(idPrograma > 0)
			sql += " AND linha.id_programa = :idPrograma ";
		if(idIes > 0)
			sql += " AND ies.id_instituicao_ensino = :idIes ";
		if(!nomeLinha.equals(""))
			sql += " AND " + SQLUtil.gerarLikeSemAcentos("linha.NM_LINHA_PESQUISA", ":nomeLinha") + " ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		if(idIes > 0)
			q.setParameter("idIes", idIes);
		if(idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);
		
		if(!nomeLinha.equals(""))
			q.setParameter("nomeLinha", "%"+nomeLinha.toUpperCase()+"%");
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(linha.id_linha_pesquisa) " + sql);
			if(idIes > 0)
				count.setParameter("idIes", idIes);
			if(idPrograma > 0)
				count.setParameter("idPrograma", idPrograma);
			count.setParameter("ano", ano);
			
			if(!nomeLinha.equals(""))
				count.setParameter("nomeLinha", "%"+nomeLinha.toUpperCase()+"%");
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<HashMap<String, Object>> linhas = new ArrayList<HashMap<String, Object>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			HashMap<String, Object> l = new HashMap<String, Object>();
			l.put("codigoPrograma", (String)obj[i++]);
			l.put("nomePrograma", (String)obj[i++]);
			l.put("nome", (String)obj[i++]);
			l.put("areaPrograma", (String)obj[i++]);
			l.put("dataInicio", (Date) obj[i++] );
			l.put("dataFim", (Date) obj[i++]);
			
			linhas.add(l);
		}
		
		return linhas;
	}
	
	/**
	 * Método responsável por retornar o quantitativo de Linhas de Pesquisa
	 * 
	 * @param nomePrograma
	 * @param idIes
	 * @return
	 */
	public long findQuantitativoLinhaPesquisa (long ano, long idIes, long idPrograma) {
		
		String select = "SELECT COUNT(linha.id_linha_pesquisa) ";
		
		String sql = 	" FROM ppg_online.linha_pesquisa linha " +
		 		" JOIN ppg_online.area_concentracao_programa area  " +
		 			" ON area.id_area_concentracao_programa = linha.id_area_concentracao_programa  " +
		 		" INNER JOIN ppg_gestao.programa_ppg ppg on ppg.ID_PROGRAMA = linha.ID_PROGRAMA " + 
		 		" INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pies on pies.ID_PROGRAMA = ppg.id_programa " +
		 		" INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO ies on ies.ID_INSTITUICAO_ENSINO = pies.ID_INSTITUICAO_ENSINO " +
		 		" WHERE ( EXTRACT(YEAR FROM linha.dh_inicio) <= :ano " +  
		 		" AND (linha.dh_fim IS NULL OR EXTRACT(YEAR FROM linha.dh_fim) >= :ano)) ";

		if(idPrograma > 0)
			sql += " AND linha.id_programa = :idPrograma ";
		if(idIes > 0)
			sql += " AND ies.id_instituicao_ensino = :idIes ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		q.setParameter("ano", ano);
		if(idIes > 0)
			q.setParameter("idIes", idIes);
		if(idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		
		Long quant = ((BigDecimal) q.getSingleResult()).longValue();
		
		return quant;
	}
	
	/**
	 * Retorna {@link LinhaPesquisa} de forma projetada
	 * 
	 * @param idLinhaPesquisa
	 * @return
	 * @throws SQLException 
	 * @throws IOException 
	 */
	public LinhaPesquisa getLinhaPesquisaProjetada(long idLinhaPesquisa) throws IOException, SQLException{
		String sql = 	" SELECT linha_pesquisa.id_linha_pesquisa, linha_pesquisa.NM_LINHA_PESQUISA, linha_pesquisa.DS_LINHA_PESQUISA, " +
						" linha_pesquisa.DH_INICIO, linha_pesquisa.DH_FIM , " +
						" PROGRAMA_PPG.id_programa, PROGRAMA_PPG.NM_PROGRAMA, PROGRAMA_PPG.CD_PROGRAMA_PPG, " +
						" area.id_area_concentracao_programa, area.NM_AREA_CONCENTRACAO_PROGRAMA " +
						" FROM ppg_online.linha_pesquisa linha_pesquisa " +
						" JOIN ppg_gestao.PROGRAMA_PPG PROGRAMA_PPG " +
						"	ON PROGRAMA_PPG.id_programa = linha_pesquisa.id_programa " +
						" LEFT JOIN ppg_online.area_concentracao_programa area " +
						"	ON area.id_area_concentracao_programa = linha_pesquisa.id_area_concentracao_programa " +
						" WHERE linha_pesquisa.id_linha_pesquisa = :idLinhaPesquisa ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idLinhaPesquisa", idLinhaPesquisa);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int j = 0;
			
			LinhaPesquisa linha = new LinhaPesquisa();
			linha.setId(((BigDecimal)obj[j++]).longValue());
			linha.setNome((String)obj[j++]);
			linha.setDescricao(parseString(obj[j++]));
			linha.setDhInicio((Date) obj[j++]);
			linha.setDhFim((Date) obj[j++]);
			linha.getPrograma().setId(((BigDecimal)obj[j++]).longValue());
			linha.getPrograma().setNome((String)obj[j++]);
			linha.getPrograma().setCodigo((String)obj[j++]);
			
			BigDecimal 	idArea = ((BigDecimal)obj[j++]);
			String 	nomeArea = (String)obj[j++];
			
			if(idArea != null) {
				linha.getAreaConcentracaoPrograma().setId(idArea.longValue());
				linha.getAreaConcentracaoPrograma().setNome(nomeArea);
			}
			
			return linha;
		}
		
		return null;
	}

	public List<LinhaPesquisa> findByProgramaPeriodo(long idPrograma, Date data, PaginacaoListagem paginacao){
		
		String sql = " SELECT linha.ID_LINHA_PESQUISA, " +
					 "		  linha.NM_LINHA_PESQUISA, " +
					 "		  linha.DH_INICIO," +
					 "		  linha.DH_FIM, " +
					 "		  area.ID_AREA_CONCENTRACAO_PROGRAMA, " +
					 "		  area.NM_AREA_CONCENTRACAO_PROGRAMA " +
					 " FROM PPG_ONLINE.LINHA_PESQUISA linha " +
					 "	JOIN PPG_ONLINE.AREA_CONCENTRACAO_PROGRAMA area ON area.ID_AREA_CONCENTRACAO_PROGRAMA = linha.ID_AREA_CONCENTRACAO_PROGRAMA " +
					 " WHERE linha.ID_PROGRAMA = :idPrograma "+
					 " AND ((TRUNC(linha.DH_INICIO) <= :data AND (linha.DH_FIM IS NULL OR TRUNC(linha.DH_FIM) >= :data)) " +
					 "	OR TRUNC(linha.DH_INICIO) > :data) ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("data", data);
		
		if (paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(*) FROM ("+sql+")");
			count.setParameter("idPrograma", idPrograma);
			count.setParameter("data", data);
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<LinhaPesquisa> linhas = new ArrayList<>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			int i = 0;
			
			LinhaPesquisa linha = new LinhaPesquisa();
			linha.setId(parseLong(obj[i++]));
			linha.setNome(parseString(obj[i++]));
			linha.setDhInicio(parseDate(obj[i++]));
			linha.setDhFim(parseDate(obj[i++]));
			
			linha.setAreaConcentracaoPrograma(new AreaConcentracaoPrograma(parseLong(obj[i++])));
			linha.getAreaConcentracaoPrograma().setNome(parseString(obj[i++]));
			
			linhas.add(linha);
		}
		
		return linhas;
	}
	
	public long findQuantitativoProducaoLinhaPesquisa(long ano, long idIes, long idPrograma, boolean tcc) {
		
		String sql = 	" SELECT COUNT(linha.ID_LINHA_PESQUISA) " + 
						" FROM PPG_ONLINE.PRODUCAO producao " + 
						" JOIN PPG_ONLINE.LINHA_PESQUISA linha ON producao.ID_LINHA_PESQUISA = linha.ID_LINHA_PESQUISA " + 
						" JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO progIes ON (progIes.ID_PROGRAMA = linha.ID_PROGRAMA AND progIes.ID_PROGRAMA = producao.ID_PROGRAMA) " + 
						" WHERE extract (year from linha.DH_INICIO) <= :ano " + 
						" AND (linha.DH_FIM IS NULL OR extract (year from linha.DH_FIM) >= :ano) " + 
						" AND extract (year from producao.DT_PRODUCAO) = :ano " ;

		if(idPrograma > 0)
			sql +=  " AND linha.ID_PROGRAMA = :idPrograma " + 
					" AND producao.ID_PROGRAMA = :idPrograma ";
		if(idIes > 0)
			sql += 	" AND progIes.ID_INSTITUICAO_ENSINO = :idIes";
		
		if (tcc)
			sql += " AND producao.id_tp_producao = :trabalhoConclusao ";
		else
			sql += " AND producao.id_tp_producao <> :trabalhoConclusao ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ano", ano);
		q.setParameter("trabalhoConclusao", TipoProducao.TRABALHO_CONCLUSAO);
		if(idIes > 0)
			q.setParameter("idIes", idIes);
		if(idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		
		Long quant = ((BigDecimal) q.getSingleResult()).longValue();
		
		return quant;
	}
	
}