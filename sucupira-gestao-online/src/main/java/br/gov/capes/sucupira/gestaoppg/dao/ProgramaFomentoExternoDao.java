package br.gov.capes.sucupira.gestaoppg.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.inject.Named;
import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;
import br.gov.capes.sucupira.gestaoppg.dominio.Financiador;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaFomentoExterno;

/**
 * Dao responsável por centralizar as consultas referentes ao programa de fomento externo
 * 
 * @author Mário Melo
 *
 */
@Named
public class ProgramaFomentoExternoDao extends GenericDao {

	/**
	 * Retorna os {@link ProgramaFomentoExterno} de forma projetada, baseado no financiador
	 * 
	 * @param idPessoa
	 * @return
	 * @throws DAOException
	 */
	public List<ProgramaFomentoExterno> findProjetadoByPessoaFinanciador(long idPessoa) throws DAOException{
		String hql = 	" SELECT DISTINCT pfe.id, pfe.nmProgramaExterno, pfe.sgProgramaExterno " +
				" FROM ProgramaFinanciador pf " +
				" JOIN pf.financiador financiador " +
				" JOIN financiador.papelPessoa papelPessoa " +
				" LEFT JOIN pf.programaExterno pfe " +
				" WHERE papelPessoa.pessoa.id = :idPessoa " +
				" ORDER BY pfe.nmProgramaExterno ";

		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);

		List<ProgramaFomentoExterno> fomentos = new ArrayList<ProgramaFomentoExterno>();

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){

			int i = 0;

			ProgramaFomentoExterno pfe = new ProgramaFomentoExterno();

			if(obj[i] != null){
				pfe.setId((Long)obj[i++]);
				pfe.setNmProgramaExterno((String)obj[i++]);
				pfe.setSgProgramaExterno((String)obj[i++]);
			}else{
				pfe.setId(-1);
				pfe.setNmProgramaExterno("Não informado.");
			}

			fomentos.add(pfe);
		}
		return fomentos;
	}

	/**
	 * Retorna uma lista de {@link ProgramaFomentoExterno}, baseado no financiador
	 * 
	 * @param idPessoa
	 * @return
	 * @throws DAOException
	 */

	public List<ProgramaFomentoExterno> findProgramaFomentoExternoByPessoaFinanciador(long idPessoa) throws DAOException{
		String hql = " SELECT pfe FROM ProgramaFomentoExterno pfe " +
				" JOIN pfe.financiador financiador " +
				" WHERE financiador.papelPessoa.pessoa.id = :idPessoa " +
				" AND pfe.dataFim IS NULL order by pfe.nmProgramaExterno";

		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);

		return q.getResultList();
	}

	/**
	 * Retorna uma lista de {@link ProgramaFomentoExterno} baseado no financiador e no programa
	 *  
	 * @param idPessoa
	 * @param programa
	 * @return
	 * @throws DAOException
	 */
	public List<ProgramaFomentoExterno> findProgramaFomentoExternoByPessoaFinanciadorPrograma(long idPessoa, Programa programa) throws DAOException{
		String hql = " SELECT pfe.id, pfe.nmProgramaExterno FROM ProgramaFinanciador pf" +
				" JOIN pf.programaExterno pfe " +
				" JOIN pfe.financiador financiador " +
				" WHERE financiador.papelPessoa.pessoa.id = :idPessoa " +
				" AND pfe.dataFim IS NULL " +
				" AND pf.programa = :programa" +
				" AND pf.dtFim IS null";

		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("programa", programa);
		List<Object[]> lista = q.getResultList();
		List<ProgramaFomentoExterno> listaProgramas = new ArrayList<>();
		for(Object[] o :  lista){
			int i =0;
			ProgramaFomentoExterno pcapes = new ProgramaFomentoExterno();
			pcapes.setId((Long)o[i++]);
			pcapes.setNmProgramaExterno((String)o[i++]);

			listaProgramas.add(pcapes);
		}

		return listaProgramas;
	}

	/**
	 * 
	 * Recupera um  {@link ProgramaFomentoExterno}, baseado no financiador
	 * 
	 * @param idFinanciador
	 * @param nomeFomExterno
	 * @return
	 * @throws DAOException
	 */
	public ProgramaFomentoExterno findProgramaFomentoExternoByFinanciador(long idFinanciador, String nomeFomExterno) throws DAOException{
		try{
			String hql = " SELECT pfe FROM ProgramaFomentoExterno pfe " +
					" JOIN pfe.financiador financiador " +
					" WHERE financiador.id = :idFinanciador " +
					" AND pfe.nmProgramaExterno = :nomeFomExterno " +
					" AND pfe.dataFim IS NULL ";

			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idFinanciador", idFinanciador);
			q.setParameter("nomeFomExterno", nomeFomExterno);

			return (ProgramaFomentoExterno) q.getSingleResult();
		}catch(NoResultException e){
			return null;
		}
	}

	/**
	 * Responsável por fazer as consultas de {@link ProgramaFomentoExterno} que estão ativos,
	 * baseado no id do financiador
	 * 
	 * @param nome
	 * @param checkAtivos
	 * @param situacao
	 * @param idFinanciador
	 * @return
	 */
	public List<ProgramaFomentoExterno> consultaPorCampos(String nome, boolean checkAtivos, boolean situacao, long idFinanciador, PaginacaoListagem paginacao) {
		boolean checkNome = (nome != null && !nome.equals(""));
		
		
		String hql = " FROM ProgramaFomentoExterno e WHERE 1=1";

		if(checkNome)
			hql = hql+ " AND " + SQLUtil.gerarLikeSemAcentos("e.nmProgramaExterno", ":nome") + " ";

		if(checkAtivos){
			if(situacao)
				hql = hql+ " AND e.dataFim = null";
			else
				hql = hql+ " AND e.dataFim != null";
		}

		if(idFinanciador > 0)
			hql = hql+ " AND e.financiador.id = :idFinanciador";

		Query q = getEntityManager().createQuery("SELECT e " + hql);
		
		if(paginacao != null){
			Query count = getEntityManager().createQuery("SELECT COUNT(e.id) " + hql);
			if(checkNome)
				count.setParameter("nome", "%"+nome.toUpperCase()+"%");
			if(idFinanciador > 0)
				count.setParameter("idFinanciador", idFinanciador);
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));


			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}




		if(checkNome)
			q.setParameter("nome", "%"+nome.toUpperCase()+"%");
		if(idFinanciador > 0)
			q.setParameter("idFinanciador", idFinanciador);


		@SuppressWarnings("unchecked")
		List<ProgramaFomentoExterno> programas = q.getResultList();
		
		return programas;
	}

	/**
	 * Retorna uma lista de {@link ProgramaFinanciador} em que o financiador está associado
	 * 
	 * @param idFinanciador
	 * @param inTipoSituacao
	 * @param idTipoSituacaoPrograma
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public List<ProgramaFinanciador> findDependenciaFinanciadorPrograma(Long idFinanciador, boolean inTipoSituacao, long idTipoSituacaoPrograma){

		String hql = 	" SELECT distinct pf.id, pf.financiador.id " +
				" FROM ProgramaFinanciador pf " +
				" JOIN pf.programa programa " +
				" JOIN programa.situacaoPrograma situacaoPrograma " +
				" WHERE pf.financiador.id = :idFinanciador ";

		if(idTipoSituacaoPrograma > 0){
			if(inTipoSituacao)
				hql += " AND situacaoPrograma.tipoSituacao.id = :idTipoSituacaoPrograma ";
			else
				hql += " AND situacaoPrograma.tipoSituacao.id <> :idTipoSituacaoPrograma ";
		}

		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idFinanciador", idFinanciador);

		if(idTipoSituacaoPrograma > 0)
			q.setParameter("idTipoSituacaoPrograma", idTipoSituacaoPrograma);

		List<ProgramaFinanciador> financiadores = new ArrayList<ProgramaFinanciador>();

		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){

			ProgramaFinanciador pf = new ProgramaFinanciador();
			pf.setId((Long)obj[0]);
			pf.getFinanciador().setId((Long)obj[1]);

			financiadores.add(pf);
		}

		return financiadores;
	}

	/**
	 * Retorna um {@link ProgramaFomentoExterno} pelo nome do programa e financiador
	 * 
	 * @param nomePrograma
	 * @param idFinanciador
	 * @return
	 */
	public ProgramaFomentoExterno findSolicitacaoProgFomentoExistente(String nomePrograma, long idFinanciador){
		String hql = " SELECT pf " +
				" FROM ProgramaFomentoExterno pf " +
				" WHERE lower(pf.nmProgramaExterno) = :nomePrograma " +
				" AND pf.financiador.id = :idFinanciador ";

		Query q = getEntityManager().createQuery(hql);
		q.setParameter("nomePrograma", nomePrograma.toLowerCase());
		q.setParameter("idFinanciador", idFinanciador);

		@SuppressWarnings("unchecked")
		List<ProgramaFomentoExterno> solicitacoes = q.getResultList();

		if(solicitacoes.isEmpty())
			return null;

		return solicitacoes.get(0);

	}

	/**
	 * Recupera uma lista de {@link ProgramaFomentoExterno} baseado nos parâmetros passados
	 * 
	 * Baseado no identificador, nome fantasia, nome real e sigla.
	 * @param nomePrograma
	 * @param identificador
	 * @param tipoIdentificador
	 * @param nomeFinanciador
	 * @return
	 */
	public List<ProgramaFomentoExterno> findByfilters(String nomePrograma, String nomeFinanciador, boolean somenteFinanciadoresNacionais){

		boolean whereNome = (nomePrograma != null && nomePrograma != "" ? true : false);
		boolean whereNomeFinanciador = (nomeFinanciador != null && nomeFinanciador != "" ? true : false);
		boolean whereFinanciadorNacional = somenteFinanciadoresNacionais;

		String sql = "SELECT DISTINCT pfe.NM_PROGRAMA_EXTERNO, ir.DS_IDENTIFICADOR_REGISTRADO, p.NM_PESSOA, tir.DS_TIPO_IDENTIFICADOR, tir.ID_TIPO_IDENTIFICADOR " + 
				"FROM PPG_GESTAO.PROGRAMA_FOMENTO_EXTERNO pfe " + 
				"INNER JOIN PPG_GESTAO.AGENCIA_FOMENTO f ON f.ID_AGENCIA_FOMENTO = pfe.ID_AGENCIA_FOMENTO " + 
				"INNER JOIN CORPORATIVO.PAPEL_PESSOA pp ON pp.ID_PAPEL_PESSOA = f.ID_AGENCIA_FOMENTO " + 
				"INNER JOIN CORPORATIVO.PESSOA p ON p.ID_PESSOA = pp.ID_PESSOA " + 
				"LEFT JOIN CORPORATIVO.PESSOA_JURIDICA pj ON pj.ID_PESSOA_JURIDICA = p.ID_PESSOA " + 
				"LEFT JOIN CORPORATIVO.PESSOA_FISICA pf ON pf.ID_PESSOA_FISICA = p.ID_PESSOA " + 
				"INNER JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO ir ON p.ID_PESSOA = ir.ID_PESSOA " + 
				"INNER JOIN CORPORATIVO.TIPO_IDENTIFICADOR_REGISTRADO tir ON ir.ID_TIPO_IDENTIFICADOR = tir.ID_TIPO_IDENTIFICADOR " + 
				"WHERE 1=1 ";

		if (whereNome)
			sql += "AND " + SQLUtil.gerarLikeSemAcentos("pfe.NM_PROGRAMA_EXTERNO", ":nomePrograma") + " ";

		if (whereNomeFinanciador)
			sql+=   "AND ((" + SQLUtil.gerarLikeSemAcentos("p.nm_Pessoa", "'%' || :nomeFinanciador || '%'") + ") " +
					"OR  (" + SQLUtil.gerarLikeSemAcentos("ir.ds_identificador_registrado", "'%' || :nomeFinanciador || '%'") + ") " +
					"OR (" + SQLUtil.gerarLikeSemAcentos("pj.nm_fantasia_pessoa_juridica", "'%' || :nomeFinanciador || '%'") + ")) ";

		if(whereFinanciadorNacional)
			sql += " AND p.id_pais = :idPais ";

		Query q = getEntityManager().createNativeQuery(sql);

		if (whereNome)
			q.setParameter("nomePrograma", "%"+nomePrograma.toUpperCase()+"%");

		if (whereNomeFinanciador)
			q.setParameter("nomeFinanciador", "%"+nomeFinanciador.toUpperCase()+"%");

		if(whereFinanciadorNacional)
			q.setParameter("idPais", Pais.PAIS_BRASIL);

		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();

		List<ProgramaFomentoExterno> programasFomentoExterno = new ArrayList<ProgramaFomentoExterno>();

		for (Object[] obj : result) {
			int i = 0;

			ProgramaFomentoExterno pfe = new ProgramaFomentoExterno();
			Financiador f = new Financiador();
			PapelPessoa pp = new PapelPessoa();
			PessoaJuridica pj = new PessoaJuridica();
			IdentificadorRegistrado ir = new IdentificadorRegistrado();
			TipoIdentificadorRegistrado tir = new TipoIdentificadorRegistrado();

			pfe.setFinanciador(f);
			pfe.getFinanciador().setPapelPessoa(pp);
			pfe.getFinanciador().getPapelPessoa().setPessoaJuridica(pj);
			pfe.getFinanciador().getPapelPessoa().getPessoaJuridica().setIdentificadorRegistrado(ir);
			pfe.getFinanciador().getPapelPessoa().getPessoaJuridica().getIdentificadorRegistrado().setTipoIdentificadorRegistrado(tir);

			pfe.setNmProgramaExterno((String)obj[i++]);
			pfe.getFinanciador().getPapelPessoa().getPessoaJuridica().getIdentificadorRegistrado().setNumeroIdentificadorRegistrado((String)obj[i++]);
			pfe.getFinanciador().getPapelPessoa().getPessoaJuridica().setNmPessoa((String)obj[i++]);
			pfe.getFinanciador().getPapelPessoa().getPessoaJuridica().getIdentificadorRegistrado().getTipoIdentificadorRegistrado().setDsTipoIdentificador((String)obj[i++]);
			pfe.getFinanciador().getPapelPessoa().getPessoaJuridica().getIdentificadorRegistrado().getTipoIdentificadorRegistrado().setId(((BigDecimal) obj[i++]).longValue());

			programasFomentoExterno.add(pfe);
		}

		return programasFomentoExterno;
	}

}
