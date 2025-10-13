package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.coletaonline.dominio.NaturezaAtuacao;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;

/**
 * DAO responsável por realizar consultas referentes ao autor da produção
 * 
 * @author Thiago Adelino
 *
 */
public class AutorProducaoDao extends GenericDao{

	private static final long serialVersionUID = 3169215014818191581L;

	/**
	 * Retorna o {@link AutorProducao} baseado no relacionamento pessoa e no programa
	 * 
	 * @param idRelacionamentoPessoa
	 * @param idPrograma
	 * @return
	 */
	public List<AutorProducao> findByRelacionamentoPrograma(long idRelacionamentoPessoa, long idPrograma){
		String hql =  	" SELECT DISTINCT autor.id, " +
						" autor.numeroOrdem, autor.nomeAutor, autor.nomeAbntAutor, " +
						" autor.producao.id, autor.producao.nome, autor.producao.dataProducao," +
						" autor.areaConhecimento.id, autor.naturezaAtuacao.id, autor.pais.id, " +
						" autor.relacionamento.id " +
						
						" FROM AutorProducao autor" +
						" JOIN autor.producao producao " + 
						
						" WHERE autor.relacionamento.id = :idRelacionamentoPessoa ";
		
		if(idPrograma > 0)
			hql += " AND producao.programa.id = :idPrograma";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idRelacionamentoPessoa", idRelacionamentoPessoa);
		
		if(idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);

		List<AutorProducao> autores = new ArrayList<AutorProducao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]>lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			AutorProducao autor = new AutorProducao();
			autor.setId((Long)obj[i++]);
			autor.setNumeroOrdem((Long)obj[i++]);
			autor.setNomeAutor((String)obj[i++]);
			autor.setNomeAbntAutor((String)obj[i++]);
			
			autor.setProducao(new Producao());
			autor.getProducao().setId((Long)obj[i++]);
			autor.getProducao().setNome(parseString(obj[i++]));
			autor.getProducao().setDataProducao(parseDate(obj[i++]));
			
			Object idAreaConhecimento = obj[i++];
			if(idAreaConhecimento != null)
				autor.setAreaConhecimento(new AreaConhecimento((Long)idAreaConhecimento));
			
			Object idNatureza = obj[i++];
			if(idNatureza != null)
				autor.setNaturezaAtuacao(new NaturezaAtuacao((Long)idNatureza));
			
			Object idPais = obj[i++];
			if(idPais != null)
				autor.setPais(new Pais((Long)idPais));
			
			Object idRelacionamentoAutor = obj[i++];
			if(idRelacionamentoAutor != null)
				autor.setRelacionamento(new RelacionamentoPessoa((Long)idRelacionamentoAutor));
			
			autores.add(autor);
		}
		
		return autores;
	}
	
	/**
	 * Retorna o {@link AutorProducao} baseado no relacionamento pessoa e no programa
	 * 
	 * @param idRelacionamentoPessoa
	 * @param idPrograma
	 * @return
	 */
	public List<AutorProducao> findByRelacionamentoProgramaParaMigracao(long idRelacionamentoPessoa, long idPrograma, Date dataInicioMigracao) {
		String hql = " SELECT DISTINCT autor.id " +
					 "   FROM AutorProducao autor" +
					 "        JOIN autor.producao producao " + 
					 "  WHERE autor.relacionamento.id = :idRelacionamentoPessoa " +
			         "    AND producao.programa.id = :idPrograma" +
			         "    AND CAST(TO_CHAR(producao.dataProducao, 'YYYY') AS int) >= CAST(TO_CHAR(:anoInicioMigracao, 'YYYY') AS int)";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idRelacionamentoPessoa", idRelacionamentoPessoa);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("anoInicioMigracao", dataInicioMigracao);

		List<AutorProducao> autores = new ArrayList<AutorProducao>();
		
		@SuppressWarnings("unchecked")
		List<Long>lista = q.getResultList();
		for(Long id : lista){
			AutorProducao autor = new AutorProducao();
			autor.setId(id);
			autores.add(autor);
		}
		
		return autores;
	}
	
	/**
	 * Verifica se a pessoa informada pertence ao grupo de autores de alguma produção 
	 * intelectual para o programa informado
	 * 
	 * @param idPessoa
	 * @return
	 */
	public boolean existeAutorAlgumaProducao(long idPessoa, long idPrograma) {
		return existeAutorAlgumaProducao(idPessoa,idPrograma,null);
	}
	
	/**
	 * Verifica se a pessoa informada pertence ao grupo de autores de alguma produção 
	 * intelectual para o programa posterior a data informada
	 * 
	 * @param idPessoa
	 * @return
	 * @throws DAOException
	 */
	public boolean existeAutorAlgumaProducao(long idPessoa, long idPrograma, Date dataVerificacao) {
		try{
			String hql = " SELECT COUNT(autor.id) " +
					" FROM AutorProducao autor " +
					" JOIN autor.producao prod " +
					" JOIN prod.programa prog " +
					" WHERE autor.relacionamento.subPapel.pessoa.id = :idPessoa " +
					" AND prod.dataExclusao is null " +
					" AND prod.tipo.id <> " + TipoProducao.TRABALHO_CONCLUSAO +
					" AND prog.id = :idPrograma ";
			
			if (isNotEmpty(dataVerificacao)){
				hql += " AND prod.dataProducao > :dataVerificacao";
			}
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idPessoa", idPessoa);
			q.setParameter("idPrograma", idPrograma);
			
			if (isNotEmpty(dataVerificacao))
				q.setParameter("dataVerificacao", dataVerificacao);
			
			Long result = (Long)q.getSingleResult();
		
			return result > 0;
		} catch (NoResultException e) {
			throw null;
		}
	}
	
	/**
	 * Verifica se a pessoa informada pertence ao grupo de autores de alguma produção 
	 * intelectual para o programa posterior a data informada
	 * 
	 * @param idPessoa
	 * @return
	 * @throws DAOException
	 */
	public boolean existeAutorAlgumaProducao(long idRelacionamento, long idTipoPapelPessoa, long idPrograma, Date dataVerificacao) {
		try{
			String hql = " SELECT COUNT(autor.id) " +
					" FROM AutorProducao autor " +
					" JOIN autor.producao prod " +
					" JOIN prod.programa prog " +
					" WHERE autor.relacionamento.id = :idRelacionamento " +
					" AND autor.relacionamento.subPapel.tipoPapel.id = :idTipoPapelPessoa " +
					" AND prod.dataExclusao is null " +
					" AND prod.tipo.id <> " + TipoProducao.TRABALHO_CONCLUSAO +
					" AND prog.id = :idPrograma ";
			
			if (isNotEmpty(dataVerificacao)){
				hql += " AND prod.dataProducao > :dataVerificacao";
			}
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idRelacionamento", idRelacionamento);
			q.setParameter("idTipoPapelPessoa", idTipoPapelPessoa);
			q.setParameter("idPrograma", idPrograma);
			
			if (isNotEmpty(dataVerificacao))
				q.setParameter("dataVerificacao", dataVerificacao);
			
			Long result = (Long)q.getSingleResult();
		
			return result > 0;
		} catch (NoResultException e) {
			throw null;
		}
	}


    /**
     * Verifica se a pessoa informada pertence ao grupo de autores de alguma produção
     * intelectual para o programa posterior a data informada
     *
     * @param idPessoa
     * @return
     * @throws DAOException
     */
    public boolean existeAutorProducaoByRelacionamentoTipoPapelPessoa(long idRelacionamento, long idTipoPapelPessoa, long idPrograma) {
        try{
            String hql = " SELECT COUNT(autor.id) " +
                    " FROM AutorProducao autor " +
                    " JOIN autor.producao prod " +
                    " JOIN prod.programa prog " +
                    " WHERE autor.relacionamento.id = :idRelacionamento " +
                    " AND prod.dataExclusao is null " +
                    " AND prod.tipo.id <> " + TipoProducao.TRABALHO_CONCLUSAO +
                    " AND autor.relacionamento.subPapel.tipoPapel.id = :idTipoPapelPessoa " +
                    " AND prog.id = :idPrograma ";



            Query q = getEntityManager().createQuery(hql);
            q.setParameter("idRelacionamento", idRelacionamento);
            q.setParameter("idTipoPapelPessoa", idTipoPapelPessoa);
            q.setParameter("idPrograma", idPrograma);



            Long result = (Long)q.getSingleResult();

            return result > 0;
        } catch (NoResultException e) {
            throw null;
        }
    }


	
	/**
	 * Retorna o total de produções de um relacionamento pelo programa, ies, tipoProducao e 
	 * tipo relacionamento
	 * 
	 * @param idRelacionamento
	 * @param idTipoProducao
	 * @param idTipoRelacionamento
	 * @param idPrograma
	 * @param idIes
	 * @return
	 */
	public long getTotalProducoesByRelProgramaIes(long idRelacionamento, long idTipoProducao, long idTipoRelacionamento, long idPrograma, long idIes)  {
		
		boolean whereRelacionamento = ValidatorUtil.isEmpty(idRelacionamento) ? false : true;
		boolean whereTipoProducao = ValidatorUtil.isEmpty(idTipoProducao) ? false : true;
		boolean whereTipoRelacionamento = ValidatorUtil.isEmpty(idTipoRelacionamento) ? false : true;
		boolean wherePrograma = ValidatorUtil.isEmpty(idPrograma) ? false : true;
		boolean whereIes = ValidatorUtil.isEmpty(idIes) ? false : true;
		
		String sql = "  select count(autor.id_autor) " +
					 "  from   ppg_online.autor autor " +
					 " 	inner  join ppg_online.producao producao on producao.ID_PRODUCAO_INTELECTUAL = autor.id_producao_intelectual " +
					 " 	inner  join ppg_online.tp_producao tipo on tipo.ID_TP_PRODUCAO = producao.id_tp_producao " +
					 " 	inner  join corporativo.relacionamento_pessoa relPessoa on relPessoa.id_relacionamento = autor.ID_REL_AUTOR " +
					 " 	inner  join corporativo.tipo_relacionamento_pessoa tiporel on tiporel.id_tipo_relacionamento = relPessoa.id_tipo_relacionamento " +
					 " 	inner  join corporativo.papel_pessoa papelPessoa on papelPessoa.id_papel_pessoa = relPessoa.id_sub_papel " +
					 " 	inner  join corporativo.pessoa pessoa on pessoa.id_pessoa = papelPessoa.id_pessoa " +
					 " 	where  producao.dh_exclusao IS NULL ";
		
		if(whereRelacionamento) {
			sql += " and relPessoa.id_relacionamento = :idRelacionamento ";
		}
		
		if(whereTipoProducao) {
			sql += " and tipo.ID_TP_PRODUCAO = :idTipoProducao ";
		}
		
		if(whereTipoRelacionamento) {
			sql += " and relPessoa.id_tipo_relacionamento = :idTipoRelacionamento ";
		}
		
		if(wherePrograma) {
			sql += " and producao.id_programa = :idPrograma ";
		}
		
		if(whereIes) {
			sql += " and producao.id_instituicao_ensino = :idIes ";
		}
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		
		if(whereRelacionamento) {
			q.setParameter("idRelacionamento", idRelacionamento);
		}
		
		if(whereTipoProducao) {
			q.setParameter("idTipoProducao", idTipoProducao);
		}
		
		if(whereTipoRelacionamento) {
			q.setParameter("idTipoRelacionamento", idTipoRelacionamento);
		}
		
		if(wherePrograma) {
			q.setParameter("idPrograma", idPrograma);
		}
		
		if(whereIes) {
			q.setParameter("idIes", idIes);
		}
		
		BigDecimal total = (BigDecimal) q.getSingleResult();
		
		return total.longValue();		
		
	}
	
	/**
	 * Método que retorna um mapa populado com o quantitativo de Produções de autoria do 
	 * docente passado como parâmetro, que não estejam associadas ao programa passado como parâmetro
	 * 
	 * @param idPessoa
	 * @param idPrograma
	 * @param inicio
	 * @param fim
	 * @return
	 */
	public Map<Long, Integer> findQuantitativoAutorProducaoPrograma(long idPessoa, long idPrograma, int ano){
		
		String sql = 	" select count(distinct producao.id_producao_intelectual), producao.id_programa " + 
						" from ppg_online.producao producao "+ 
						" join ppg_online.autor autor on producao.id_producao_intelectual = autor.id_producao_intelectual " +
						" join corporativo.relacionamento_pessoa rp on rp.id_relacionamento = autor.id_rel_autor " +
						" JOIN ppg_online.docente d ON d.id_relacionamento = rp.id_relacionamento " +
						" JOIN ppg_online.docente_categoria dc ON dc.id_docente = d.id_docente " +
						" JOIN corporativo.papel_pessoa papelPessoa ON papelPessoa.id_papel_pessoa = rp.id_sub_papel " + 
						" JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = papelPessoa.id_pessoa " +
						" where papelPessoa.id_pessoa = :idPessoa " +
						" and producao.id_programa <> :idPrograma " +
						" and producao.dh_exclusao is NULL " +
						" and EXTRACT(YEAR FROM producao.dh_cadastro) = :ano " + 
						" and producao.id_tp_producao <> " + TipoProducao.TRABALHO_CONCLUSAO + 
						" AND (" +
						" EXTRACT(YEAR FROM dc.dt_inicio) <= :ano " +
						" AND ( " +
						"	dc.dt_fim IS NULL " +
						"	OR EXTRACT(YEAR FROM dc.dt_fim) >= :ano " +
						" ) )"+
						
						" group by producao.id_programa " ;

		
		
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ano", ano);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idPrograma", idPrograma);
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		Map<Long, Integer> mapa = new HashMap<Long, Integer>();
		
		for(Object[] obj: result){
			int i = 0;
			Integer quant = ((BigDecimal)obj[i++]).intValue();
			Long idProg = ((BigDecimal)obj[i++]).longValue();
			mapa.put(idProg, quant);
		}
		return mapa;
	}
	
	/**
	 * Retorna um map com os {@link AutorProducao} relacionado as produções passadas como parâmetro
	 * 
	 * @param producoes
	 * @return
	 */
	public HashMap<Long, List<AutorProducao>> findByProducoes(List<Producao> producoes){
		
		
		HashMap<Long, List<AutorProducao>> map = new HashMap<Long, List<AutorProducao>>();
		if(ValidatorUtil.isEmpty(producoes)) {
			return map;
		}
		
		
		String sql = 	" SELECT autor.id_autor, autor.ID_REL_AUTOR, " +
						" autor.id_producao_intelectual, autor.nr_ordem, pessoa_autor.id_pessoa, pessoa_autor.nm_pessoa, autor.NM_AUTOR " +
						" FROM ppg_online.autor autor " +					
						" LEFT JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = autor.ID_REL_AUTOR " +
						" LEFT JOIN corporativo.papel_pessoa papel_pessoa ON papel_pessoa.id_papel_pessoa = rel_pessoa.id_sub_papel " +
						" LEFT JOIN corporativo.pessoa pessoa_autor ON pessoa_autor.id_pessoa = papel_pessoa.id_pessoa " +
						" WHERE "+ SQLUtil.gerarStringInPersistDB("autor.id_producao_intelectual", producoes);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			AutorProducao a = new AutorProducao();
			
			
			Long idAutor = ((BigDecimal)obj[i++]).longValue();
			Long idRel = (BigDecimal)obj[i] != null ? ((BigDecimal)obj[i++]).longValue() : i++;
			Long idProd = ((BigDecimal)obj[i++]).longValue();
			Long ordem = ((BigDecimal)obj[i++]).longValue();
			Long idPessoa = (BigDecimal)obj[i] != null ? ((BigDecimal)obj[i++]).longValue() : i++;
			String nomePessoaRel = ((String)obj[i++]);
			String nomePessoaAutor = ((String)obj[i++]);
			
			a.setId(idAutor);			
			a.getRelacionamento().setId(idRel);			
			a.getProducao().setId(idProd);
			a.setNumeroOrdem(ordem);			
			a.getPessoa().setId(idPessoa);
			
			if( ! ValidatorUtil.isEmpty(nomePessoaRel)){
				a.getPessoa().setNmPessoa(nomePessoaRel);
			} else {
				a.getPessoa().setNmPessoa(nomePessoaAutor);
			}
			
			
			if(!map.containsKey(a.getProducao().getId()))
				map.put(a.getProducao().getId(), new ArrayList<AutorProducao>());
			
			map.get(a.getProducao().getId()).add(a);
		}
		
		
		return map;
	}
	
	/**
	 * Retorna um map com os {@link AutorProducao} relacionado as produções passadas como parâmetro
	 * 
	 * @param producoes
	 * @return
	 */
	public HashMap<Long, AutorProducao> findPrincipalByProducoes(List<Producao> producoes){
		
		String sql = 	" SELECT DISTINCT autor.id_autor, autor.id_producao_intelectual, autor.nr_ordem, " +
						" COALESCE(autor.ID_REL_AUTOR, 0) as id_rel, " +
						" COALESCE(pessoa_autor.id_pessoa, 0) as id_pess, " +
						" COALESCE(pessoa_autor.nm_pessoa, autor.NM_AUTOR) as nome_autor " +
						
						" FROM ppg_online.autor autor " +					
						" LEFT JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = autor.ID_REL_AUTOR " +
						" LEFT JOIN corporativo.papel_pessoa papel_pessoa ON papel_pessoa.id_papel_pessoa = rel_pessoa.id_sub_papel " +
						" LEFT JOIN corporativo.pessoa pessoa_autor ON pessoa_autor.id_pessoa = papel_pessoa.id_pessoa " +
						" WHERE "+ SQLUtil.gerarStringInPersistDB("autor.id_producao_intelectual", producoes) +
						" AND autor.nr_ordem = (" +
						"	SELECT MIN(principal.nr_ordem) " +
						"	FROM ppg_online.autor principal " +
						"	WHERE principal.id_producao_intelectual = autor.id_producao_intelectual " +
						" ) ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		HashMap<Long, AutorProducao> map = new HashMap<Long, AutorProducao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			AutorProducao a = new AutorProducao();
			
			a.setId(((BigDecimal)obj[i++]).longValue());	
			a.getProducao().setId(((BigDecimal)obj[i++]).longValue());
			a.setNumeroOrdem(((BigDecimal)obj[i++]).longValue());			
			a.getRelacionamento().setId(((BigDecimal)obj[i++]).longValue());			
			a.getPessoa().setId(((BigDecimal)obj[i++]).longValue());
			a.getPessoa().setNmPessoa(((String)obj[i++]));
			
			map.put(a.getProducao().getId(), a);
		}
		
		return map;
	}
	
	/**
	 * Retorna os {@link AutorProducao}. Consulta projetada
	 * 
	 * @param idProducao
	 * @return
	 */
	public List<AutorProducao> findByProducao(long idProducao){
		
		String hql = 	" SELECT autor.id, autor.relacionamento.id, autor.numeroOrdem, " +
						" pessoa.nmPessoa, autor.nomeAutor, tipoPapel.id, tipoPapel.descricao " +
						" FROM AutorProducao autor " +
						" JOIN autor.producao producao " +
						" LEFT JOIN autor.relacionamento relacionamento " +
						" LEFT JOIN relacionamento.subPapel subPapel " +
						" LEFT JOIN subPapel.tipoPapel tipoPapel " +
						" LEFT JOIN subPapel.pessoa pessoa " +
						" WHERE producao.id = :idProducao " +
						" ORDER BY autor.numeroOrdem";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idProducao", idProducao);
		
		List<AutorProducao> autores = new ArrayList<AutorProducao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			AutorProducao autor = new AutorProducao();
			autor.getRelacionamento().getSubPapel().setTipoPapel(new TipoPapelPessoa());
			
			
			Long idAutor = (Long)obj[i++];
			Long idRelacionamento = (Long)obj[i++];
			Long nOrdem = (Long)obj[i++];
			String nomePeloRelacionamento = (String)obj[i++];
			String nomePeloAutor = (String)obj[i++];
			Long idTipoRelacionamento = parseLong(obj[i++]);
			String descricaoPapelPeloRelacionamento = (String)obj[i++];
			
			
			autor.setId(idAutor);
			autor.setNumeroOrdem(nOrdem);
			
			if( ! ValidatorUtil.isEmpty(nomePeloRelacionamento)){
				autor.getPessoa().setNmPessoa(nomePeloRelacionamento);
			} else {
				autor.getPessoa().setNmPessoa(nomePeloAutor);
			}
			
			if(isNotEmpty(idRelacionamento))
				autor.getRelacionamento().setId(idRelacionamento);
		
			if(! ValidatorUtil.isEmpty(descricaoPapelPeloRelacionamento)) {
				autor.getRelacionamento().getSubPapel().getTipoPapel().setId(idTipoRelacionamento);
				autor.getRelacionamento().getSubPapel().getTipoPapel().setDescricao(descricaoPapelPeloRelacionamento);
			} else {
				autor.getRelacionamento().getSubPapel().getTipoPapel().setDescricao("Sem categoria");
			}			
			
			
			autores.add(autor);
		}
		
		return autores;
	}
	
	/**
	 * Retorna os {@link AutorProducao}. Consulta projetada
	 * 
	 * @param idProducao
	 * @return
	 */
	public List<AutorProducao> findMapaPessoaAutorByProducao(long idProducao){
		String hql = " SELECT autor.id, autor.relacionamento.id, pessoa.id, pessoa.nmPessoa, " +
				"autor.nomeAutor, autor.numeroOrdem, autor.numeroOrdemLattes, tipoRelacionamento.id, " +
				"tipoRelacionamento.dsTipoRelacionamento, iesPessoa.id, " +
				"areaConhecimento.id, naturezaAtuacao.id, pais.id " +
				"FROM AutorProducao autor " +
				"JOIN autor.producao producao " +
				"LEFT JOIN autor.relacionamento relacionamento " +
				"LEFT JOIN relacionamento.tipoRelacionamento tipoRelacionamento " +
				"LEFT JOIN relacionamento.subPapel subPapel " +
				"LEFT JOIN relacionamento.superPapel superPapel " +
				"LEFT JOIN subPapel.pessoa pessoa " +
				"LEFT JOIN superPapel.pessoa iesPessoa " +
				"LEFT JOIN autor.areaConhecimento areaConhecimento " +
				"LEFT JOIN autor.naturezaAtuacao naturezaAtuacao " +
				"LEFT JOIN autor.pais pais " +
				"WHERE producao.id = :idProducao " +
				"ORDER BY autor.numeroOrdem";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idProducao", idProducao);
		
		List<AutorProducao> autores = new ArrayList<AutorProducao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj : lista){
			int i = 0;
			
			AutorProducao autor = new AutorProducao();
			autor.getRelacionamento().inicializarDados();
			autor.getRelacionamento().getSubPapel().setTipoPapel(new TipoPapelPessoa());
			autor.getRelacionamento().getSubPapel().setPessoa(new PessoaFisica());
			autor.getRelacionamento().getSuperPapel().setTipoPapel(new TipoPapelPessoa());
			autor.getRelacionamento().getSuperPapel().setPessoa(new PessoaFisica());
			autor.setPessoa(new PessoaFisica());
			autor.setPessoaFisica(new PessoaFisica());
			
			Long idAutor = parseLong(obj[i++]);
			Long idRelacionamento = parseLong(obj[i++]);
			Long idPessoa = parseLong(obj[i++]);
			String nomePeloRelacionamento = parseString(obj[i++]);
			String nomePeloAutor = parseString(obj[i++]);
			Long numeroOrdem = parseLong(obj[i++]);
			Long numeroOrdemLattes = parseLong(obj[i++]);
			Long idTipoRelacionamento = parseLong(obj[i++]);
			String dsTipoRelacionamento = parseString(obj[i++]);
			Long idIesPessoa = parseLong(obj[i++]);
			Long idAreaConhecimento = parseLong(obj[i++]);
			Long idNaturezaAtuacao = parseLong(obj[i++]);
			Long idPais = parseLong(obj[i++]);
			
			autor.setId(idAutor);
			autor.setNumeroOrdem(numeroOrdem);
			autor.setNumeroOrdemLattes(numeroOrdemLattes);
			autor.getRelacionamento().setId(idRelacionamento);
			autor.getPessoaFisica().setId(idPessoa);
			
			if(ValidatorUtil.isNotEmpty(nomePeloRelacionamento))
				autor.getPessoaFisica().setNmPessoa(nomePeloRelacionamento);
			else 
				autor.getPessoaFisica().setNmPessoa(nomePeloAutor);
			
			if(isNotEmpty(idRelacionamento))
				autor.getRelacionamento().setId(idRelacionamento);
		
			if(idTipoRelacionamento > 0){
				autor.getRelacionamento().getTipoRelacionamento().setId(idTipoRelacionamento);
				autor.getRelacionamento().getTipoRelacionamento().setDsTipoRelacionamento(dsTipoRelacionamento);
			} else {
				autor.getRelacionamento().getTipoRelacionamento().setId(0);
				autor.getRelacionamento().getTipoRelacionamento().setDsTipoRelacionamento("Sem categoria");
			}
			
			if(ValidatorUtil.isNotEmpty(idAreaConhecimento))
				autor.setAreaConhecimento(new AreaConhecimento(idAreaConhecimento));
			
			if(ValidatorUtil.isNotEmpty(idNaturezaAtuacao))
				autor.setNaturezaAtuacao(new NaturezaAtuacao(idNaturezaAtuacao));
			
			if(ValidatorUtil.isNotEmpty(idPais))
				autor.setPais(new Pais(idPais));
			
			autor.setPessoa(autor.getPessoaFisica());
			autor.getRelacionamento().getSubPapel().setPessoa(autor.getPessoaFisica());
			autor.getRelacionamento().getSuperPapel().getPessoa().setId(idIesPessoa);
			
			if(autor.getRelacionamento().isDiscente())
				autor.getPessoaFisica().setCategoria("Discente");
			else if(autor.getRelacionamento().isDocente())
				autor.getPessoaFisica().setCategoria("Docente");
			else if(autor.getRelacionamento().isParticipanteExterno())
				autor.getPessoaFisica().setCategoria("Participante Externo");
			else if(autor.getRelacionamento().isPosDoc())
				autor.getPessoaFisica().setCategoria("Pós-Doc");
			else if(autor.getRelacionamento().isEgresso())
				autor.getPessoaFisica().setCategoria("Egresso");
			
			autores.add(autor);
		}
		
		return autores;
	}
	
	/**
	  * Retorna os {@link AutorProducao}. Consulta projetada
	  * 
	  * @param idProducao
	  * @return
	  */
	public AutorProducao findByPessoa(long idPessoa){

		String hql =  " SELECT autor.id, autor.relacionamento.id, autor.numeroOrdem, " +
				" pessoa.nmPessoa, autor.nomeAutor, tipoPapel.descricao " +
				" FROM AutorProducao autor " +
				" JOIN autor.producao producao " +
				" LEFT JOIN autor.relacionamento relacionamento " +
				" LEFT JOIN relacionamento.subPapel subPapel " +
				" LEFT JOIN subPapel.tipoPapel tipoPapel " +
				" LEFT JOIN subPapel.pessoa pessoa " +
				" WHERE pessoa.id = :idPessoa " +
				" AND subPapel.tipoPapel.id = :idTipo " +
				" ORDER BY autor.numeroOrdem";

		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idTipo", TipoPapelPessoa.TIPO_PAPEL_DOCENTE);

		AutorProducao autor = new AutorProducao();

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;

			autor.getRelacionamento().getSubPapel().setTipoPapel(new TipoPapelPessoa());

			Long idAutor = (Long)obj[i++];
			Long idRelacionamento = (Long)obj[i++];
			Long nOrdem = (Long)obj[i++];
			String nomePeloRelacionamento = (String)obj[i++];
			String nomePeloAutor = (String)obj[i++];
			String descricaoPapelPeloRelacionamento = (String)obj[i++];


			autor.setId(idAutor);
			autor.setNumeroOrdem(nOrdem);

			if( ! ValidatorUtil.isEmpty(nomePeloRelacionamento)){
				autor.getPessoa().setNmPessoa(nomePeloRelacionamento);
			} else {
				autor.getPessoa().setNmPessoa(nomePeloAutor);
			}

			if(isNotEmpty(idRelacionamento))
				autor.getRelacionamento().setId(idRelacionamento);

			if(! ValidatorUtil.isEmpty(descricaoPapelPeloRelacionamento)) {
				autor.getRelacionamento().getSubPapel().getTipoPapel().setDescricao(descricaoPapelPeloRelacionamento);
			} else {
				autor.getRelacionamento().getSubPapel().getTipoPapel().setDescricao("Sem categoria");
			}   


		}

		return autor;
	}

	public String findCategoriaByIdRelacionamento(long idRelacionamento, int ano){
		
		String sql = " SELECT DISTINCT grau.ID_GRAU_ACADEMICO, grau.NM_GRAU_ACADEMICO " + 
				"        FROM ppg_online.discente discente " + 
				"        JOIN ppg_online.discente_ies                  dis_ies ON dis_ies.id_discente = discente.id_discente " + 
				"        JOIN corporativo.instituicao_ensino           ies ON ies.id_instituicao_ensino = dis_ies.id_instituicao_ensino " + 
				"        JOIN corporativo.pessoa                       pessoaies ON ( pessoaies.id_pessoa = ies.id_instituicao_ensino ) " + 
				"        JOIN ppg_gestao.programa_ppg                  programa ON programa.id_programa = discente.id_programa " + 
				"        JOIN corporativo.relacionamento_pessoa        rel_pessoa ON rel_pessoa.id_relacionamento = dis_ies.id_relacionamento " + 
				"        JOIN corporativo.relacionamento_ocorrencia    rel_ocorrencia ON rel_ocorrencia.id_relacionamento = rel_pessoa.id_relacionamento " + 
				"        JOIN corporativo.papel_pessoa                 papel ON papel.id_papel_pessoa = rel_pessoa.id_sub_papel " + 
				"        JOIN CORPORATIVO.GRAU_ACADEMICO grau ON grau.ID_GRAU_ACADEMICO = discente.ID_GRAU_ACADEMICO " + 
				"        JOIN ( " + 
				"            SELECT MAX(sit_ano.id_discente_situacao_curso) AS maior_id_situacao, " + 
				"                   sit_ano.id_discente " + 
				"            FROM ppg_online.discente_situacao_curso sit_ano " + 
				"            WHERE EXTRACT(YEAR FROM sit_ano.dt_situacao) <= :ano " + 
				"            GROUP BY sit_ano.id_discente " + 
				"        ) situacao_no_ano ON situacao_no_ano.id_discente = discente.id_discente " + 
				"        JOIN ppg_online.discente_situacao_curso       dsc_ano ON ( dsc_ano.id_discente = discente.id_discente " + 
				"        AND dsc_ano.id_discente_situacao_curso = situacao_no_ano.maior_id_situacao ) " + 
				"        JOIN ppg_online.tp_situacao_discente          sit_discente_ano ON dsc_ano.id_tp_discente_situacao = sit_discente_ano.id_tp_discente_situacao " + 
				"        WHERE rel_ocorrencia.dt_fim_relacionamento IS NULL " + 
				"        AND ( EXTRACT(YEAR FROM dsc_ano.dt_situacao) = :ano " + 
				"                    OR ( sit_discente_ano.cd_valor <> :codsaida " + 
				"                         AND EXTRACT(YEAR FROM dsc_ano.dt_situacao) <= :ano " + 
				"                         AND dsc_ano.id_discente NOT IN ( " + 
				"            SELECT id_discente " + 
				"            FROM ppg_online.discente_situacao_curso sitdisc " + 
				"            JOIN ppg_online.tp_situacao_discente tpsitdisc ON sitdisc.id_tp_discente_situacao = tpsitdisc.id_tp_discente_situacao " + 
				"            WHERE tpsitdisc.cd_valor = :codsaida " + 
				"                  AND EXTRACT(YEAR FROM sitdisc.dt_situacao) < :ano " + 
				"                  AND sitdisc.dt_situacao > dsc_ano.dt_situacao " + 
				"        ) ) ) " + 
				"              AND dis_ies.dh_inicio = ( " + 
				"            SELECT MAX(sit_ano_ies.dh_inicio) AS max_dh_inicio_ies " + 
				"            FROM ppg_online.discente_ies sit_ano_ies " + 
				"            WHERE ( EXTRACT(YEAR FROM sit_ano_ies.dh_inicio) <= :ano ) " + 
				"                  AND discente.id_discente = sit_ano_ies.id_discente " + 
				"        ) " + 
				" 		AND rel_pessoa.id_relacionamento = :idRelacionamento";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idRelacionamento", idRelacionamento);
		q.setParameter("ano", ano);
		q.setParameter("codsaida", DiscenteSituacao.COD_SAIDA);
		
		List<Object[]> lista = q.getResultList();
		String categoria = null;
		long id = 0;
		
		for (Object[] obj : lista){
			int i = 0;
			
			id = parseLong(obj[i++]);
			i++;
			
			if(id == 2)
				categoria = "BACHARELADO";
			if(id == 27)
				categoria = "MESTRADO ACADÊMICO";
			if(id == 28)
				categoria = "DOUTORADO";
			if(id == 30)
				categoria = "MESTRADO PROFISSIONAL";
			if(id == 31)
				categoria = "DOUTORADO PROFISSIONAL";			
		}
		
		return categoria;
	}
	
	public List<Long> findByParticipantesExternos(List<Long> ids){
		
		String sql = " SELECT autor.ID_AUTOR " + 
					 " FROM PPG_ONLINE.PARTICIPANTE_PPG_IES participante " + 
					 " JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relacionamento ON participante.ID_RELACIONAMENTO = relacionamento.ID_RELACIONAMENTO " + 
					 " JOIN PPG_ONLINE.AUTOR autor ON autor.ID_REL_AUTOR = relacionamento.ID_RELACIONAMENTO " +
					 " WHERE " + SQLUtil.gerarStringIn("participante.ID_PARTICIPANTE_PPG_IES", ids);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		List<Long> resultado = new ArrayList<>();
		for (Object obj : q.getResultList())
			resultado.add(parseLong(obj));
		
		return resultado;
	}
	
	public List<Long> findByDiscentes(List<Long> ids){
		
		String sql = " SELECT autor.ID_AUTOR " + 
					 " FROM PPG_ONLINE.DISCENTE discente " + 
					 " JOIN PPG_ONLINE.DISCENTE_IES discenteies ON discente.ID_DISCENTE_IES_ATUAL = discenteies.ID_DISCENTE_IES " + 
					 " JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relacionamento ON discenteies.ID_RELACIONAMENTO = relacionamento.ID_RELACIONAMENTO " +
					 " JOIN PPG_ONLINE.AUTOR autor ON autor.ID_REL_AUTOR = relacionamento.ID_RELACIONAMENTO " +
					 " WHERE " + SQLUtil.gerarStringIn("discente.ID_DISCENTE", ids);
	
		Query q = getEntityManager().createNativeQuery(sql);
		
		List<Long> resultado = new ArrayList<>();
		for (Object obj : q.getResultList())
			resultado.add(parseLong(obj));
		
		return resultado;
	}
	
}