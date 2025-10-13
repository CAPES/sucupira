package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.EnderecoURL;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.NaturezaJuridica;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.StatusJuridicoIes;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoNaturezaJuridica;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoStatusJuridico;
import br.gov.capes.sucupira.gestaoppg.dominio.Financiador;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * Classe Dao que centraliza as consultas de Financiador
 * 
 * @author Thiago Adelino
 *
 */
public class FinanciadorDao extends GenericDao{
	

	/**
	 * Recupera o {@link Financiador} baseado no id da pessoa
	 * 
	 * @param idPessoa
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public Financiador findFinanciadoresByPessoa(long idPessoa){
		
		String hql = " SELECT f " +
					 " FROM Financiador f " +
					 " JOIN f.papelPessoa pp " +
					 " JOIN pp.tipoPapel tpp " +
					 " JOIN pp.pessoa p " +
					 " WHERE " +
					 " 	p.id = :idPessoa " +
					 "  AND tpp.id = :idTipoPapel ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idTipoPapel", TipoPapelPessoa.TIPO_PAPEL_FINANCIADOR);
		q.setMaxResults(1);
		
		List<Financiador> financiadores = new ArrayList<Financiador>();
		financiadores = q.getResultList();
		
		if(!isEmpty(financiadores))
			return financiadores.get(0);
		
		return null;
	}
	
	/**
	 * Verifica se existe {@link Financiador} pelo número identificador
	 * 
	 * @param numeroDocumento
	 * @param tipoIdentificador
	 * @return
	 */	
	public boolean existeFinanciadorByNumeroIdentificadorTipo(String numeroDocumento, Long tipoIdentificador){
		
		String sql = "SELECT f.ID_AGENCIA_FOMENTO " +
					 "FROM PPG_GESTAO.AGENCIA_FOMENTO f " +
					 "INNER JOIN CORPORATIVO.PAPEL_PESSOA pp ON pp.ID_PAPEL_PESSOA = f.ID_AGENCIA_FOMENTO " + 
					 "INNER JOIN CORPORATIVO.PESSOA p ON p.ID_PESSOA = pp.ID_PESSOA " + 
					 "INNER JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO ir ON p.ID_PESSOA = ir.ID_PESSOA " + 
					 "INNER JOIN CORPORATIVO.TIPO_IDENTIFICADOR_REGISTRADO tir ON ir.ID_TIPO_IDENTIFICADOR = tir.ID_TIPO_IDENTIFICADOR " + 
					 "WHERE ir.DS_IDENTIFICADOR_REGISTRADO = :numeroDocumento " + 
					 "AND tir.ID_TIPO_IDENTIFICADOR = :tipoIdentificador ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("numeroDocumento", numeroDocumento);
		q.setParameter("tipoIdentificador", tipoIdentificador);
		
		if(!q.getResultList().isEmpty())
			return true;
		
		return false;
	}
	
	/**
	 * Método que retorna uma coleção de {@link Financiador}, com base nos filtros passados como parâmetro
	 * 
	 * @param somenteFinanciadoresNacionais
	 * @param situacaoAtivo
	 * @param idNaturezaJuridica
	 * @param idClasseCNAE
	 * @param nomeFinanciador
	 * @param paginacao
	 * @param financiadoresIndicados
	 * @return
	 */
	public Collection<Financiador> filter(
			Boolean somenteFinanciadoresNacionais, Boolean situacaoAtivo, 
			Long idTipoNaturezaJuridica,
			Long idNaturezaJuridica, Long idClasseCNAE,
			Long idSubClasseCNAE,
			String nomeFinanciador, Character statusJuridico, PaginacaoListagem paginacao, Boolean pessoaFisica, Boolean pessoaJuridica){
		
		boolean whereFinanciadorNacional = somenteFinanciadoresNacionais;
		boolean whereAtivo = !isEmpty(situacaoAtivo);
		boolean whereTipoNatureza = (idTipoNaturezaJuridica != null && idTipoNaturezaJuridica > 0 ? true : false);
		boolean whereNatureza = (idNaturezaJuridica != null && idNaturezaJuridica > 0 ? true : false);
		boolean whereClasseCNAE = (idClasseCNAE != null && idClasseCNAE > 0 ? true : false);
		boolean whereSubClasseCNAE = (idSubClasseCNAE != null && idSubClasseCNAE > 0 ? true : false);
		boolean whereNome = (nomeFinanciador != null && nomeFinanciador != "" ? true : false);
		boolean whereStatus = (!ValidatorUtil.isEmpty(statusJuridico) ? true : false);
		
		
		String sql1 = " SELECT financiador.id_agencia_fomento, financiador.dh_fim, " +
					 " p.id_pessoa, p.nm_pessoa, p.tp_pessoa, " +
					 " identidicador.ID_IDENTIFICADOR_REGISTRADO, identidicador.ds_identificador_registrado, tipoId.id_tipo_identificador, " +
					 " pais.id_pais, pais.nm_pais, " +
					 " naturezaJuridica.id_natureza_juridica, naturezaJuridica.nm_natureza_juridica ";
			
		String sql2 = " FROM ppg_gestao.agencia_fomento financiador " +
				
					 " INNER JOIN corporativo.papel_pessoa pp " +
					 "	ON (financiador.id_agencia_fomento = pp.id_papel_pessoa) " +
					 " INNER JOIN corporativo.pessoa p " +
					 "	ON (pp.id_pessoa = p.id_pessoa) " +
					 
					 //Pessoa Juridica
					 " LEFT JOIN corporativo.pessoa_juridica pj " +
					 "	ON (p.id_pessoa = pj.id_pessoa_juridica) " +
					 " LEFT JOIN corporativo.natureza_juridica naturezaJuridica " + //Natureza Juridica
					 "	ON (pj.id_natureza_juridica = naturezaJuridica.id_natureza_juridica) " +
					 " LEFT JOIN corporativo.tipo_natureza_juridica tipoNatureza " + //Tipo Natureza Juridica
					 "	ON (naturezaJuridica.id_tipo_natureza_juridica = tipoNatureza.id_tipo_natureza_juridica) " +
					 " LEFT JOIN corporativo.cnae_classe cnaeClasse " + //Classe CNAE
					 " 	ON (pj.id_classe_cnae = cnaeClasse.id_classe_cnae) " +
					 " LEFT JOIN corporativo.cnae_subclasse cnaeSub " + //Subclasse CNAE:
					 " 	ON (pj.id_subclasse_cnae = cnaeSub.id_subclasse_cnae) " +
					 
					 //Pessoa Fisica
					 " LEFT JOIN corporativo.pessoa_fisica pf " +
					 "	ON (p.id_pessoa = pf.id_pessoa_fisica) " +

					 //Identificador Registrado
					 " JOIN corporativo.identificador_registrado identidicador " +
					 "	ON (p.id_pessoa = identidicador.id_pessoa) " +
					 " JOIN corporativo.tipo_identificador_registrado tipoId " +
					 "	ON (identidicador.id_tipo_identificador = tipoId.id_tipo_identificador) " +
					 
					 //Nacionalidade
					 " JOIN corporativo.pais pais " +
					 "	ON (p.id_pais = pais.id_pais) " +
					 " WHERE 1=1 ";
		
		if(pessoaFisica){
			sql2 += " and tipoId.id_tipo_identificador IN ("
				   + TipoIdentificadorRegistrado.CPF 
				   + "," + TipoIdentificadorRegistrado.PASSAPORTE + ") ";
		}
		if(pessoaJuridica){
			sql2 += " and tipoId.id_tipo_identificador IN ("
				   + TipoIdentificadorRegistrado.CNPJ 
				   + "," + TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL+ ") ";
		}
		
		if(!pessoaFisica && !pessoaJuridica){
			sql2 += " and tipoId.id_tipo_identificador IN ("
					   + TipoIdentificadorRegistrado.CPF 
					   + "," + TipoIdentificadorRegistrado.PASSAPORTE + "," +
					   + TipoIdentificadorRegistrado.CNPJ 
					   + "," + TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL+ ") ";
					   
		}
		
		if(whereFinanciadorNacional)
			sql2 += " AND p.id_pais = :idPais ";
		
		if(whereAtivo)
			if(situacaoAtivo)
				sql2 += " AND financiador.dh_fim IS NULL ";
			else
				sql2 += " AND financiador.dh_fim IS NOT NULL ";
		
		if(whereTipoNatureza)
			sql2 += " AND tipoNatureza.id_tipo_natureza_juridica = :idTipoNaturezaJuridica ";
		
		if(whereNatureza)
			sql2 += " AND naturezaJuridica.id_natureza_juridica = :idNaturezaJuridica ";
		
		if(whereClasseCNAE)
			sql2 += " AND cnaeClasse.id_classe_cnae = :idClasseCNAE ";
		
		if(whereSubClasseCNAE)
			sql2 += " AND cnaeSub.id_subclasse_cnae = :idSubClasseCNAE ";
		
		if(whereNome)
			sql2+= " 	AND ((" + SQLUtil.gerarLikeSemAcentos("p.nm_Pessoa", "'%' || :nomeFinanciador || '%'") + ") " +
				   " 	OR  (" + SQLUtil.gerarLikeSemAcentos("identidicador.ds_identificador_registrado", "'%' || :nomeFinanciador || '%'") + ") " +
				   "   	OR (" + SQLUtil.gerarLikeSemAcentos("pj.nm_fantasia_pessoa_juridica", "'%' || :nomeFinanciador || '%'") + ")) ";
			
		if(whereStatus)
			sql2 += " AND pj.cs_status_juridico = :statusJuridico ";
			
		
		Query q = getEntityManager().createNativeQuery(sql1 + sql2);
		
		
		if(whereFinanciadorNacional)
			q.setParameter("idPais", Pais.PAIS_BRASIL);
		
		if(whereTipoNatureza)
			q.setParameter("idTipoNaturezaJuridica", idTipoNaturezaJuridica);
		
		if(whereNatureza)
			q.setParameter("idNaturezaJuridica", idNaturezaJuridica);
		
		if(whereClasseCNAE)
			q.setParameter("idClasseCNAE", idClasseCNAE);
		
		if(whereSubClasseCNAE)
			q.setParameter("idSubClasseCNAE", idSubClasseCNAE);
		
		if(whereNome)
			q.setParameter("nomeFinanciador", nomeFinanciador.toUpperCase());
		
		if(whereStatus)
			q.setParameter("statusJuridico", statusJuridico);
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(financiador.id_agencia_fomento)  " + sql2);

			if(whereFinanciadorNacional)
				count.setParameter("idPais", Pais.PAIS_BRASIL);
			
			if(whereTipoNatureza)
				count.setParameter("idTipoNaturezaJuridica", idTipoNaturezaJuridica);
			
			if(whereNatureza)
				count.setParameter("idNaturezaJuridica", idNaturezaJuridica);
			
			if(whereClasseCNAE)
				count.setParameter("idClasseCNAE", idClasseCNAE);
			
			if(whereSubClasseCNAE)
				count.setParameter("idSubClasseCNAE", idSubClasseCNAE);
			
			if(whereNome)
				count.setParameter("nomeFinanciador", "%"+nomeFinanciador.toUpperCase()+"%");
			
			if(whereStatus)
				count.setParameter("statusJuridico", statusJuridico);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		Collection<Financiador> res = new ArrayList<Financiador>(); 
		
		for(Object[] obj: result){
			int i = 0;
			Financiador f = new Financiador();
			IdentificadorRegistrado ir = new IdentificadorRegistrado();
			Pessoa pessoa = new PessoaJuridica();
			PessoaJuridica pj = new PessoaJuridica();
			PapelPessoa pp = new PapelPessoa();
			Pais pais = new Pais();
			NaturezaJuridica natureza = new NaturezaJuridica();
			
			f.setId(((BigDecimal) obj[i++]).longValue());
			f.setDhFim((Date)obj[i++]);
			
			pessoa.setId(((BigDecimal) obj[i++]).longValue());
			pessoa.setNmPessoa((String)obj[i++]);
			pessoa.setTpPessoa((char)obj[i++]);
			
			ir.setId(((BigDecimal) obj[i++]).longValue());
			ir.setNumeroIdentificadorRegistrado((String)obj[i++]);
			
			ir.setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado());
			ir.getTipoIdentificadorRegistrado().setId(((BigDecimal) obj[i++]).longValue());
			
			BigDecimal idPais = (BigDecimal) obj[i++];
			if(idPais != null){
				pais.setId(idPais.longValue());
				pais.setNmPais((String)obj[i++]);
				
				pessoa.setPais(pais);
			}
			
			if(!pessoa.isPessoaFisica()){
				BigDecimal idNatureza = (BigDecimal) obj[i++];
				if(idNatureza != null) {
					natureza.setId(idNatureza.longValue());
					natureza.setNmNaturezaJuridica((String)obj[i++]);
					
					pj.setNaturezaJuridica(natureza);
				}
			}
			
			pessoa.setIdentificadorRegistrado(ir);
			pp.setPessoa(pessoa);
			pp.setPessoaJuridica(pj);
			f.setPapelPessoa(pp);
			
			res.add(f);	
		}
		
		return res;
	}
	
	/**
	 * Consulta que retorna {@link Financiador}, com base no nome ou parte do nome do Financiador
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public List<Financiador> findByNomeTipoPrograma(String nomeFinanciador, long tipoFinanciador, long idPrograma, boolean inPrograma, boolean notCapes) throws DAOException{
		
		String select = " SELECT DISTINCT f.id_agencia_fomento, pp.id_papel_pessoa, p.id_pessoa, " +
						" p.nm_pessoa, COALESCE(pj.nm_fantasia_pessoa_juridica, ' '), " +
						" tipo.id_tipo_identificador, tipo.ds_tipo_identificador, ir.ds_identificador_registrado ";
		
		String sql = 	" FROM ppg_gestao.agencia_fomento f " +
						" JOIN corporativo.papel_pessoa pp ON pp.id_papel_pessoa = f.id_agencia_fomento " + 
						" JOIN corporativo.pessoa p ON p.id_pessoa = pp.id_pessoa " +
						" LEFT JOIN corporativo.pessoa_juridica pj ON p.id_pessoa = pj.id_pessoa_juridica " +
						" JOIN corporativo.identificador_registrado ir ON ir.id_pessoa = p.id_pessoa " +  
						" JOIN corporativo.tipo_identificador_registrado tipo ON tipo.id_tipo_identificador = ir.id_tipo_identificador " +
						" WHERE f.dh_fim IS NULL " + 
				   		"  AND tipo.id_tipo_identificador IN ";
		
		if(tipoFinanciador > 0){
			if(tipoFinanciador == Financiador.BUSCA_FISICA)
				sql += 	SQLUtil.gerarStringIn(new long[]{TipoIdentificadorRegistrado.CPF, TipoIdentificadorRegistrado.PASSAPORTE});
			else
				sql += 	SQLUtil.gerarStringIn(new long[]{TipoIdentificadorRegistrado.CNPJ, TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL});
		
		}else
			sql += 	SQLUtil.gerarStringIn(new long[]{TipoIdentificadorRegistrado.CPF, 
														TipoIdentificadorRegistrado.PASSAPORTE, 
														TipoIdentificadorRegistrado.CNPJ, 
														TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL});
		
		if(!isEmpty(nomeFinanciador))
			sql += 	" 	AND (" +
			   		"			(" + SQLUtil.gerarLikeSemAcentos("p.nm_pessoa", "'%' || :nomeFinanciador || '%'") + ") " +
			   		" 			OR  (" + SQLUtil.gerarLikeSemAcentos("ir.ds_identificador_registrado", "'%' || :numDoc || '%'") + ") " +
			   		" 			OR  (" + SQLUtil.gerarLikeSemAcentos("pj.nm_fantasia_pessoa_juridica", "'%' || :nomeFinanciador || '%'") + ")" +
			   		"	) " ; 
		
		if(idPrograma > 0)
			sql += 	" AND f.id_agencia_fomento " + (inPrograma ? "" : " NOT ") + " IN (" +
					" 	SELECT ff.id_agencia_fomento FROM ppg_online.agencia_fomento_programa pf " +
					" 	JOIN ppg_gestao.agencia_fomento ff ON ff.id_agencia_fomento = pf.id_agencia_fomento " +
					" 	JOIN ppg_gestao.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = pf.id_programa " +
					" 	WHERE programa.ID_PROGRAMA = :idPrograma " +
					" 	AND pf.dt_fim IS NULL " +
					" ) ";
		
		if(notCapes)
			 sql += " AND p.id_pessoa <> " + ParametroHelper.getInstance().getParametroLong(ParametrosGerais.ID_PESSOA_CAPES) ;
		
		sql += " ORDER BY p.nm_pessoa ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);

		if(idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		
		if(!isEmpty(nomeFinanciador)){
			q.setParameter("nomeFinanciador", nomeFinanciador.toUpperCase());
			q.setParameter("numDoc", nomeFinanciador.replace(".","").replace("-", "").replace("/", ""));
		}
		
		List<Financiador> financiadores = new ArrayList<Financiador>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> resultados = q.getResultList();
		for(Object[] obj: resultados){
			int i = 0;
			
			Financiador f = new Financiador();
		
			f.setId(((BigDecimal) obj[i++]).longValue());
			f.setPapelPessoa(new PapelPessoa(((BigDecimal) obj[i++]).longValue()));
		
			f.setPessoa(new PessoaJuridica());
			f.getPessoa().setId(((BigDecimal) obj[i++]).longValue());
			f.getPessoa().setNmPessoa((String)obj[i++]);
			((PessoaJuridica)f.getPessoa()).setNmFantasiaPessoaJuridica((String)obj[i++]);
			
			f.getPessoa().setIdentificadorRegistrado(new IdentificadorRegistrado());
			f.getPessoa().getIdentificadorRegistrado().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado());
			
			f.getPessoa().getIdentificadorRegistrado().getTipoIdentificadorRegistrado().setId(((BigDecimal) obj[i++]).longValue());
			f.getPessoa().getIdentificadorRegistrado().getTipoIdentificadorRegistrado().setDsTipoIdentificador((String)obj[i++]);
			
			f.getPessoa().getIdentificadorRegistrado().setNumeroIdentificadorRegistrado((String)obj[i++]);
			
			financiadores.add(f);
		}
		
		return financiadores;
	}
	
	
	/**
	 * Responsável por recuperar uma lista de {@link Financiador} de acordo com o 
	 * programa e a pessoa
	 * 
	 * @param idPrograma
	 * @param idPessoa
	 * @return
	 */
	public List<Financiador> findByPrograma(long idPrograma, boolean capes, Long idFinanciador) throws DAOException{
		
		boolean whereNotFinanciador = ValidatorUtil.isEmpty(idFinanciador) ? false : true; 
		
		String hql = 	" SELECT distinct financiador.id, pessoa.id, pessoa.nmPessoa, " +
						" ir.tipoIdentificadorRegistrado.id, ir.numeroIdentificadorRegistrado " +
						" FROM ProgramaFinanciador pf, IdentificadorRegistrado ir " +
						" JOIN pf.financiador financiador " +
						" JOIN financiador.papelPessoa papelPessoa " +
						" JOIN papelPessoa.pessoa pessoa " +
						" WHERE ir.pessoa.id = pessoa.id " +
						" AND (pf.dtFim IS NULL OR pf.dtFim > :dataAtual) " +
						" AND pf.programa.id = :idPrograma " +
						" AND ir.tipoIdentificadorRegistrado.id IN " + SQLUtil.gerarStringIn(TipoIdentificadorRegistrado.CNPJ, 
																							 TipoIdentificadorRegistrado.CPF, 
																							 TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL, 
																							 TipoIdentificadorRegistrado.PASSAPORTE) +
																											
						(capes ? "" : " AND pessoa.id <> :idPessoaCapes ");
		
		if (whereNotFinanciador) {
			hql += " AND financiador.id != :idFinanciador ";
		}		
						
		hql+=" ORDER BY pessoa.nmPessoa ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("dataAtual", new Date(), TemporalType.DATE);
		
		if (whereNotFinanciador) {
			q.setParameter("idFinanciador", idFinanciador);
		}
		
		if(!capes)
			q.setParameter("idPessoaCapes", Pessoa.ID_CAPES);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<Financiador> financiadores = new ArrayList<Financiador>();
		
		for(Object[] obj : lista){
			int i = 0;
			
			Financiador f = new Financiador();
			f.setPapelPessoa(new PapelPessoa());
			f.getPapelPessoa().setPessoa(new PessoaJuridica());
			f.getPapelPessoa().getPessoa().setIdentificadorRegistrado(new IdentificadorRegistrado());
			
			f.setId((Long)obj[i++]);
			f.getPessoa().setId((Long)obj[i++]);
			f.getPessoa().setNmPessoa((String)obj[i++]);
			f.getPapelPessoa().getPessoa().getIdentificadorRegistrado().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado((Long)obj[i++]));
			f.getPapelPessoa().getPessoa().getIdentificadorRegistrado().setNumeroIdentificadorRegistrado((String)obj[i++]);
			
			financiadores.add(f);
		}
		
		return financiadores;
	}
	
	/**
	 * Responsável por recuperar os {@link Financiador} baseado no programa, nome e tipo de financiador
	 * 
	 * @param idPrograma
	 * @param nomeFinanciador
	 * @param tipoFinanciador
	 * @param paginacao
	 * @return
	 */
	public List<Financiador> findGeral(long idPrograma, String nomeFinanciador, long tipoFinanciador, PaginacaoListagem paginacao){
		
		String select = " SELECT DISTINCT f.id_agencia_fomento, prog.ID_PROGRAMA, pp.id_papel_pessoa, p.id_pessoa, p.nm_pessoa, " +
						" tipo.id_tipo_identificador, tipo.ds_tipo_identificador, ir.ds_identificador_registrado ";
		
		String sql = 	" FROM ppg_online.agencia_fomento_programa pf  " +
				   		" JOIN ppg_gestao.PROGRAMA_PPG prog ON prog.ID_PROGRAMA = pf.id_programa " +
				   		" JOIN ppg_gestao.agencia_fomento f ON f.id_agencia_fomento = pf.id_agencia_fomento" +
				   		" JOIN corporativo.papel_pessoa pp ON pp.id_papel_pessoa = f.id_agencia_fomento " +
				   		" JOIN corporativo.pessoa p ON p.id_pessoa = pp.id_pessoa " +
				   		" LEFT JOIN corporativo.pessoa_juridica pj ON pj.id_pessoa_juridica = p.id_pessoa " +	
				   		" JOIN corporativo.identificador_registrado ir ON ir.id_pessoa = p.id_pessoa " +
				   		" JOIN corporativo.tipo_identificador_registrado tipo ON tipo.id_tipo_identificador = ir.id_tipo_identificador " +

				   		" WHERE prog.ID_PROGRAMA = :idPrograma " +
				   		"  AND ir.id_pessoa = p.id_pessoa " +
				   		"  AND pf.dt_fim IS NULL " +
				   		"  AND tipo.id_tipo_identificador IN ";
		
		if(tipoFinanciador > 0){
			if(tipoFinanciador == Financiador.BUSCA_FISICA)
				sql += 	SQLUtil.gerarStringIn(new long[]{TipoIdentificadorRegistrado.CPF, TipoIdentificadorRegistrado.PASSAPORTE});
			else
				sql += 	SQLUtil.gerarStringIn(new long[]{TipoIdentificadorRegistrado.CNPJ, TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL});
		
		}else
			sql += 	SQLUtil.gerarStringIn(new long[]{TipoIdentificadorRegistrado.CPF, 
														TipoIdentificadorRegistrado.PASSAPORTE, 
														TipoIdentificadorRegistrado.CNPJ, 
														TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL});
		
		if(!isEmpty(nomeFinanciador))
			sql += 	" 	AND (" +
			   		"			" + SQLUtil.gerarLikeSemAcentos("p.nm_pessoa", "'%' || :nomeFinanciador || '%'") + " " +
			   		" 			OR  " + SQLUtil.gerarLikeSemAcentos("ir.ds_identificador_registrado", "'%' || :numDoc || '%'") + " " +
			   		" 			OR  " + SQLUtil.gerarLikeSemAcentos("pj.nm_fantasia_pessoa_juridica", "'%' || :nomeFinanciador || '%'") + " " +
			   		"	) " ; 
		
		sql += " ORDER BY p.nm_pessoa ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		q.setParameter("idPrograma", idPrograma);
		
		if(!isEmpty(nomeFinanciador)){
			q.setParameter("nomeFinanciador", nomeFinanciador.toUpperCase());
			q.setParameter("numDoc", nomeFinanciador.replace(".","").replace("-", "").replace("/", ""));
		}
		
		if(paginacao != null){
			
			Query count = getEntityManager().createNativeQuery("SELECT Count(distinct f.id_agencia_fomento)  " + sql.toString());
			count.setParameter("idPrograma", idPrograma);
			
			if(!isEmpty(nomeFinanciador)){
				count.setParameter("nomeFinanciador", nomeFinanciador.toUpperCase());
				count.setParameter("numDoc", nomeFinanciador.replace(".","").replace("-", "").replace("/", ""));
			}
			
			paginacao.setTotalRegistros(((BigDecimal)count.getSingleResult()).intValue());
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<Financiador> financiadores = new ArrayList<Financiador>();
						
		
		@SuppressWarnings("unchecked")
		List<Object[]> resultados = q.getResultList();
		for(Object[] obj: resultados){
			int i = 0;
			
			Financiador f = new Financiador();

			f.setId(((BigDecimal) obj[i++]).longValue());
			f.setPrograma(new Programa(((BigDecimal) obj[i++]).longValue()));
			f.setPapelPessoa(new PapelPessoa(((BigDecimal) obj[i++]).longValue()));

			f.setPessoa(new PessoaJuridica());
			f.getPessoa().setId(((BigDecimal) obj[i++]).longValue());
			f.getPessoa().setNmPessoa((String)obj[i++]);
			
			f.getPessoa().setIdentificadorRegistrado(new IdentificadorRegistrado());
			f.getPessoa().getIdentificadorRegistrado().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado());
			
			f.getPessoa().getIdentificadorRegistrado().getTipoIdentificadorRegistrado().setId(((BigDecimal) obj[i++]).longValue());
			f.getPessoa().getIdentificadorRegistrado().getTipoIdentificadorRegistrado().setDsTipoIdentificador((String)obj[i++]);
			
			f.getPessoa().getIdentificadorRegistrado().setNumeroIdentificadorRegistrado((String)obj[i++]);
			
			financiadores.add(f);
		}
		
		return financiadores;
	}
	
	/**
	 * Recupera o número total de {@link Financiador} baseado nos filtros passados como
	 * parâmentro 
	 * 
	 * @param idPrograma
	 * @param idIes
	 * @param anoReferencia
	 * @return
	 */
	
	public int findTotalFinanciadores(long idPrograma) {
		
		String sql = 	" SELECT count (  distinct  financiador.id_agencia_fomento ) " +
						" FROM ppg_online.agencia_fomento_programa afp " +
						" INNER JOIN ppg_gestao.PROGRAMA_PPG prog ON prog.id_programa = afp.id_programa " +
						" INNER JOIN ppg_gestao.agencia_fomento financiador ON financiador.id_agencia_fomento = afp.id_agencia_fomento " +
						" WHERE afp.dt_fim is null " +
						" AND prog.id_programa = :idPrograma " +						
						" AND ( financiador.dh_fim is null  ) ";		 
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		BigDecimal num = (BigDecimal) q.getSingleResult();
		return num.intValue();
	}
	
	

	
	
	/**
	 * Método que verifica se o {@link Financiador} tem vínculo com um Projeto de Pesquisa
	 * 
	 * @param idFinanciador
	 * @param idPrograma
	 * @return
	 */
	public boolean existeVinculoProjetoPesquisa(long idFinanciador, long idPrograma){
		String sql = " SELECT count(projeto.id_projeto_pesquisa) " +
	
					 " FROM ppg_online.projeto_pesquisa projeto " +
	
					 " INNER JOIN ppg_gestao.PROGRAMA_PPG programa " +
					 "	ON (programa.ID_PROGRAMA = projeto.id_programa) " +
					 " INNER JOIN ppg_online.agencia_fomento_projeto financiadorProjeto " +
					 "	ON (financiadorProjeto.id_projeto_pesquisa = projeto.id_projeto_pesquisa) " +
					 " INNER JOIN ppg_online.agencia_fomento_programa programaFinanciador " +
					 "	ON (programaFinanciador.id_programa_financiador = financiadorProjeto.id_programa_financiador) " +
					 " INNER JOIN ppg_gestao.agencia_fomento financiador " +
					 "	ON (financiador.id_agencia_fomento = programaFinanciador.id_agencia_fomento) " +
					
					 " WHERE financiador.id_agencia_fomento = :idFinanciador " +
					
					 " AND programa.ID_PROGRAMA = :idPrograma " +
					 " AND projeto.dt_fim IS NULL " +
					 " AND financiadorProjeto.dh_fim IS NULL ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idFinanciador", idFinanciador);

		BigDecimal result = (BigDecimal)q.getSingleResult();
		if(result != null)
			return result.longValue() > 0;

		return false;
	}

	/**
	 * Verifica se o {@link Financiador} possui vínculo com o trabalho de conclusão
	 * 
	 * Baseado no programa e calendário.
	 * @param idFinanciador
	 * @param idPrograma
	 * @param calendario
	 * @return
	 */
	public boolean existeVinculoTrabalhoConclusao(long idFinanciador, long idPrograma){
		String hql = " SELECT count(tc.id) " +
					 " FROM TrabalhoConclusaoFinanciador tcf " +
				
					 " JOIN tcf.trabalhoConclusao tc " +
					 " JOIN tcf.programaFinanciador pf " +
					 
					 " JOIN pf.financiador f " +
					 " JOIN pf.programa p " +
					 
					 " JOIN tc.producao prod " +
					 
					 " WHERE prod.dataExclusao IS NULL " +
					 " AND f.dhFim IS NULL " +
					 
					 " AND f.id = :idFinanciador " +
					 " AND p.id = :idPrograma " ;
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("idFinanciador", idFinanciador);
		q.setParameter("idPrograma", idPrograma);
		
		Long result = (Long)q.getSingleResult();
		return result > 0;
	}
	
	/**
	 * Recupera uma lista de {@link Financiador} baseado nos parâmetros passados
	 * 
	 * Baseado no identificador, nome fantasia, nome real e sigla.
	 * @param ds_identificador_registrado
	 * @param tipo_identificador_registrado
	 * @param nome_fantasia
	 * @param nome_real
	 * @param sigla
	 * @return
	 */
	public List<Financiador> findByfilters(String nome, Character statusJuridico, boolean somenteFinanciadoresNacionais, boolean pessoaFisica, boolean pessoaJuridica){
		
		boolean whereFinanciadorNacional = somenteFinanciadoresNacionais;
		boolean whereNome = (nome != null && nome != "" ? true : false);
		boolean whereStatus = (!ValidatorUtil.isEmpty(statusJuridico) ? true : false);
		
		String sql = "SELECT DISTINCT (f.ID_AGENCIA_FOMENTO), p.NM_PESSOA, pj.NM_FANTASIA_PESSOA_JURIDICA, pj.SG_PESSOA_JURIDICA, " + 
					 "ir.DS_IDENTIFICADOR_REGISTRADO, tir.DS_TIPO_IDENTIFICADOR, tir.ID_TIPO_IDENTIFICADOR " +
					 "FROM PPG_GESTAO.AGENCIA_FOMENTO f " +
					 "INNER JOIN CORPORATIVO.PAPEL_PESSOA pp ON pp.ID_PAPEL_PESSOA = f.ID_AGENCIA_FOMENTO " + 
					 "INNER JOIN CORPORATIVO.PESSOA p ON p.ID_PESSOA = pp.ID_PESSOA " + 
					 "LEFT JOIN CORPORATIVO.PESSOA_JURIDICA pj ON pj.ID_PESSOA_JURIDICA = p.ID_PESSOA " + 
					 "LEFT JOIN CORPORATIVO.PESSOA_FISICA pf ON pf.ID_PESSOA_FISICA = p.ID_PESSOA " + 
					 "INNER JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO ir ON p.ID_PESSOA = ir.ID_PESSOA " + 
					 "INNER JOIN CORPORATIVO.TIPO_IDENTIFICADOR_REGISTRADO tir ON ir.ID_TIPO_IDENTIFICADOR = tir.ID_TIPO_IDENTIFICADOR " + 
					 "WHERE 1=1 ";
		
		if(pessoaFisica)
			sql += "AND tir.ID_TIPO_IDENTIFICADOR IN " + SQLUtil.gerarStringIn(TipoIdentificadorRegistrado.CPF,	TipoIdentificadorRegistrado.PASSAPORTE);
		else if(pessoaJuridica)
			sql += "AND tir.ID_TIPO_IDENTIFICADOR IN " + SQLUtil.gerarStringIn(TipoIdentificadorRegistrado.CNPJ, TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL) ;
		else{
			sql += "AND tir.ID_TIPO_IDENTIFICADOR IN " + SQLUtil.gerarStringIn(	TipoIdentificadorRegistrado.CNPJ, 
																				TipoIdentificadorRegistrado.CPF, TipoIdentificadorRegistrado.PASSAPORTE, 
																				TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL);
		}
			
		if (whereNome)
			sql+=  "AND ((" + SQLUtil.gerarLikeSemAcentos("p.nm_Pessoa", "'%' || :nomeFinanciador || '%'") + ") " +
				   "OR  (" + SQLUtil.gerarLikeSemAcentos("ir.ds_identificador_registrado", "'%' || :nomeFinanciador || '%'") + ") " +
				   "OR (" + SQLUtil.gerarLikeSemAcentos("pj.nm_fantasia_pessoa_juridica", "'%' || :nomeFinanciador || '%'") + ")) ";
		
		if(whereStatus)
			sql += " AND pj.cs_status_juridico = :statusJuridico ";
		
		if(whereFinanciadorNacional)
			sql += " AND p.id_pais = :idPais ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if (whereNome)
			q.setParameter("nomeFinanciador", "%"+nome.toUpperCase()+"%");
		
		if (whereStatus)
			q.setParameter("statusJuridico", statusJuridico);
		
		if(whereFinanciadorNacional)
			q.setParameter("idPais", Pais.PAIS_BRASIL);
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		List<Financiador> financiadores = new ArrayList<Financiador>();
		
		for (Object[] obj : result) {
			int i = 0;
			
			Financiador f = new Financiador();
			PapelPessoa pp = new PapelPessoa();
			PessoaJuridica pj = new PessoaJuridica();
			IdentificadorRegistrado ir = new IdentificadorRegistrado();
			TipoIdentificadorRegistrado tir = new TipoIdentificadorRegistrado();
			
			f.setPapelPessoa(pp);
			f.getPapelPessoa().setPessoaJuridica(pj);
			f.getPapelPessoa().getPessoaJuridica().setIdentificadorRegistrado(ir);
			f.getPapelPessoa().getPessoaJuridica().getIdentificadorRegistrado().setTipoIdentificadorRegistrado(tir);
			
			f.setId(((BigDecimal) obj[i++]).longValue());
			f.getPapelPessoa().getPessoaJuridica().setNmPessoa((String)obj[i++]);
			f.getPapelPessoa().getPessoaJuridica().setNmFantasiaPessoaJuridica((String)obj[i++]);
			f.getPapelPessoa().getPessoaJuridica().setSgPessoaJuridica((String)obj[i++]);
			f.getPapelPessoa().getPessoaJuridica().getIdentificadorRegistrado().setNumeroIdentificadorRegistrado((String)obj[i++]);
			f.getPapelPessoa().getPessoaJuridica().getIdentificadorRegistrado().getTipoIdentificadorRegistrado().setDsTipoIdentificador((String)obj[i++]);
			f.getPapelPessoa().getPessoaJuridica().getIdentificadorRegistrado().getTipoIdentificadorRegistrado().setId(((BigDecimal) obj[i++]).longValue());
			
			financiadores.add(f);
		}
		
		return financiadores;
	}
	
	/**
	 * Recupera o número total de {@link Financiador} baseado nos filtros passados como
	 * parâmentro 
	 * 
	 * @param idPrograma
	 * @param idIes
	 * @param anoReferencia
	 * @param allProgramas 
	 * @return
	 */
	public Map<Long, Long> findTotalFinanciadores(List<Long> idsPrograma, Long idIesConsulta, Long anoReferencia, boolean allProgramas) {
		
		String sql = 	" SELECT DISTINCT prog.id_programa, count (  distinct  financiador.id_agencia_fomento ) " +
				" FROM ppg_online.agencia_fomento_programa afp " +
				" INNER JOIN ppg_gestao.PROGRAMA_PPG prog ON prog.id_programa = afp.id_programa " +
				" INNER JOIN ppg_gestao.agencia_fomento financiador ON financiador.id_agencia_fomento = afp.id_agencia_fomento " +
				" WHERE afp.dt_fim is null " +						
				" AND ( financiador.dh_fim is null  ) ";
		
		if(!allProgramas)
			sql += " AND " + SQLUtil.gerarStringIn("prog.id_programa",idsPrograma);
		
		sql += " GROUP BY prog.id_programa ";		 

		Query q = getEntityManager().createNativeQuery(sql);
		//q.setParameter("anoReferencia", anoReferencia);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();

		Map<Long, Long> mapa = new HashMap<Long, Long>();
		
		for(int i = 0; i < lista.size(); i++){
			
			Object[] obj = (Object[])lista.get(i);
			int j = 0;
			
			Long idprograma = ((BigDecimal)obj[j++]).longValue();
			Long TotalFinanciadores = ((BigDecimal)obj[j++]).longValue();
			
			if( ! mapa.containsKey(idprograma)) {
				mapa.put(idprograma, TotalFinanciadores);
			}	
		}

		return mapa;
	}
	
	/**
	 * Responsável pelas consultas de Financiador de Programa no banco no portal público
	 * 
	 * @param ano
	 * @param idPrograma
	 * @param nomeCpf
	 * @param idTipoAgencia
	 * @param statusJuridico
	 * @param idTipoPessoa
	 * @param paginacaoListagem
	 * @return
	 */
	public List<HashMap<String, Object>> consultaPublico(int ano, long idPrograma, String nomeCpf, long idTipoAgencia, char statusJuridico, boolean checkTipoPessoa, boolean pessoaJuridica, PaginacaoListagem paginacaoListagem) {
		String select = 	" SELECT distinct agencia_fomento.id_agencia_fomento, tipo_identificador.id_tipo_identificador, " +
						" tipo_identificador.ds_tipo_identificador, identificador.ds_identificador_registrado," +
						" pessoa.nm_pessoa, pais.id_pais, pais.nm_pais ";
					
		String sql =	" FROM ppg_online.agencia_fomento_programa programa_financiador " +
						" JOIN ppg_gestao.agencia_fomento agencia_fomento " +
						"	ON agencia_fomento.id_agencia_fomento = programa_financiador.id_agencia_fomento " +
						" JOIN corporativo.papel_pessoa papel_pessoa " +
						"	ON papel_pessoa.id_papel_pessoa = agencia_fomento.id_agencia_fomento " +
						" JOIN corporativo.pessoa pessoa " +
						"	ON pessoa.id_pessoa = papel_pessoa.id_pessoa ";
		
		if(ValidatorUtil.isNotEmpty(statusJuridico) || checkTipoPessoa && pessoaJuridica)
			sql += 		" JOIN corporativo.pessoa_juridica pessoa_juridica " +
						"	ON pessoa_juridica.id_pessoa_juridica = pessoa.id_pessoa " ;
		else if(checkTipoPessoa && !pessoaJuridica)
			sql += 		" JOIN corporativo.pessoa_fisica pessoa_fisica " +
						"	ON pessoa_fisica.id_pessoa_fisica = pessoa.id_pessoa " ;
		
		sql += 			" JOIN corporativo.pais pais ON pais.id_pais = pessoa.id_pais " +
						" JOIN corporativo.identificador_registrado identificador " +
						"	ON identificador.id_pessoa = pessoa.id_pessoa " +
						" LEFT JOIN corporativo.pessoa_juridica pj ON pj.id_pessoa_juridica = pessoa.id_pessoa " +
						" JOIN corporativo.tipo_identificador_registrado tipo_identificador " +
						"	ON tipo_identificador.id_tipo_identificador = identificador.id_tipo_identificador " + 
						" 		AND tipo_identificador.ID_TIPO_IDENTIFICADOR IN (1,2,3,20) " +
						" WHERE programa_financiador.id_programa = :idPrograma " +
						" AND agencia_fomento.dh_fim IS NULL " +
						" AND (EXTRACT(YEAR FROM programa_financiador.dt_inicio) <= :ano " +
						"		AND (programa_financiador.dt_fim IS NULL " +
						"			OR EXTRACT(YEAR FROM programa_financiador.dt_fim) >= :ano " +
						"		) " +
						" ) ";
		
		if(!nomeCpf.equals("")){
			sql += " 	AND (" + SQLUtil.gerarLikeSemAcentos("pessoa.nm_Pessoa", "'%' || :nomeCpf || '%'") + " " +
				   " 	OR  " + SQLUtil.gerarLikeSemAcentos("identificador.ds_identificador_registrado", "'%' || :nomeCpf || '%'") + " " +
				   " 	OR  " + SQLUtil.gerarLikeSemAcentos("pj.nm_fantasia_pessoa_juridica", "'%' || :nomeCpf || '%'") + ")" ;
		}
		
		if(idTipoAgencia > 0)
			sql += " AND agencia_fomento.id_tipo_agencia_fomento = :idTipoAgencia ";
		
		if(statusJuridico != ' ')
			sql += " AND pessoa_juridica.cs_status_juridico = :statusJuridico ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);
		
		if(!nomeCpf.equals(""))
			q.setParameter("nomeCpf", nomeCpf.toUpperCase());
		if(idTipoAgencia > 0)
			q.setParameter("idTipoAgencia", idTipoAgencia);
		if(statusJuridico != ' ')
			q.setParameter("statusJuridico", statusJuridico);
		
		if(paginacaoListagem != null){
			
			Query count = getEntityManager().createNativeQuery(" SELECT Count( distinct agencia_fomento.id_agencia_fomento) " + sql);
			count.setParameter("idPrograma", idPrograma);
			count.setParameter("ano", ano);
			
			if(!nomeCpf.equals(""))
				count.setParameter("nomeCpf", nomeCpf.toUpperCase());
			if(idTipoAgencia > 0)
				count.setParameter("idTipoAgencia", idTipoAgencia);
			if(statusJuridico != ' ')
				count.setParameter("statusJuridico", statusJuridico);
			
			paginacaoListagem.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacaoListagem.getFirstResult());
			q.setMaxResults(paginacaoListagem.getMaxResult());
		}
		
		List<HashMap<String, Object>> financiadores = new ArrayList<HashMap<String, Object>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			HashMap<String, Object> financiador = new HashMap<>();
			
			TipoIdentificadorRegistrado tipoIdentificador = new TipoIdentificadorRegistrado();
			
			financiador.put("idFinanciador", ((BigDecimal)obj[i++]).longValue());
			tipoIdentificador.setId(((BigDecimal)obj[i++]).longValue());
			tipoIdentificador.setDsTipoIdentificador((String)obj[i++]);
			financiador.put("tipoIdentificadorRegistrado", tipoIdentificador);
			financiador.put("numeroIdentificador", (String)obj[i++]);
			financiador.put("nome", (String)obj[i++]);
			financiador.put("idPais", ((BigDecimal)obj[i++]).longValue());
			financiador.put("pais", (String)obj[i++]);
			
			financiadores.add(financiador);
			
			
		}
		
		return financiadores;
	}
	
	
	/**
	 * Método responsável por retornar o quantitativo de Financiadores
	 * 
	 * @param ano
	 * @param idPrograma
	 * @return
	 */
	public long findQuantitativoFinanciador (long ano, long idPrograma) {
		
		String select = "SELECT COUNT(DISTINCT agencia_fomento.id_agencia_fomento) ";
		
		String sql =	" FROM ppg_online.agencia_fomento_programa programa_financiador " +
				" JOIN ppg_gestao.agencia_fomento agencia_fomento " +
				"	ON agencia_fomento.id_agencia_fomento = programa_financiador.id_agencia_fomento " +
				" JOIN corporativo.papel_pessoa papel_pessoa " +
				"	ON papel_pessoa.id_papel_pessoa = agencia_fomento.id_agencia_fomento " +
				" JOIN corporativo.pessoa pessoa " +
				"	ON pessoa.id_pessoa = papel_pessoa.id_pessoa " +
				" JOIN corporativo.pais pais ON pais.id_pais = pessoa.id_pais " +
				" JOIN corporativo.identificador_registrado identificador " +
				"	ON identificador.id_pessoa = pessoa.id_pessoa " +
				" LEFT JOIN corporativo.pessoa_juridica pj ON pj.id_pessoa_juridica = pessoa.id_pessoa " +
				" JOIN corporativo.tipo_identificador_registrado tipo_identificador " +
				"	ON tipo_identificador.id_tipo_identificador = identificador.id_tipo_identificador " +
				" WHERE programa_financiador.id_programa = :idPrograma " +
				" AND agencia_fomento.dh_fim IS NULL " +
				" AND (EXTRACT(YEAR FROM programa_financiador.dt_inicio) <= :ano " +
				"		AND (programa_financiador.dt_fim IS NULL " +
				"			OR EXTRACT(YEAR FROM programa_financiador.dt_fim) >= :ano " +
				"		) " +
				" ) ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);
		
		Long quant = ((BigDecimal) q.getSingleResult()).longValue();
		
		return quant;
	}
	
	/**
	 * Busca o financiador no banco normal no portal público
	 * 
	 * @param identificador
	 * @return
	 */
	public HashMap<String, Object> findFinanciadorPublico(long identificador) {
		String sql = 	" SELECT TIPO_AGENCIA_FOMENTO.NM_TIPO_AGENCIA_FOMENTO, tipo_identificador.id_tipo_identificador, tipo_identificador.ds_tipo_identificador, " +
					" identificador.ds_identificador_registrado, pessoa.id_pessoa, pessoa.nm_pessoa, pais.nm_pais " +
				
					" FROM ppg_gestao.agencia_fomento agencia_fomento " +
					" JOIN ppg_gestao.tipo_agencia_fomento tipo_agencia_fomento " +
					"	ON tipo_agencia_fomento.id_tipo_agencia_fomento = agencia_fomento.id_tipo_agencia_fomento " +
					" JOIN corporativo.papel_pessoa papel_pessoa " +
					"	ON papel_pessoa.id_papel_pessoa = agencia_fomento.id_agencia_fomento " +
					" JOIN corporativo.pessoa pessoa " +
					"	ON pessoa.id_pessoa = papel_pessoa.id_pessoa " +
					" JOIN corporativo.identificador_registrado identificador " +
					"	ON identificador.id_pessoa = pessoa.id_pessoa " +
					" JOIN corporativo.tipo_identificador_registrado tipo_identificador " +
					" 	ON tipo_identificador.id_tipo_identificador = identificador.id_tipo_identificador " + 
					" 		AND tipo_identificador.ID_TIPO_IDENTIFICADOR IN (1,2,3,20)" +
					" JOIN corporativo.pais pais " +
					"	ON pais.id_pais = pessoa.id_pais " +
					
					" WHERE agencia_fomento.id_agencia_fomento = :identificador " +
					" AND agencia_fomento.dh_fim IS NULL ";

		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("identificador", identificador);
		
		HashMap<String, Object> progFinanciador = new HashMap<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		TipoIdentificadorRegistrado tipoIdentificador = new TipoIdentificadorRegistrado();
		for(Object[] obj : lista){
			int i = 0;

			progFinanciador.put("nmAgenciaFomento", ((String)obj[i++]));
			tipoIdentificador.setId(((BigDecimal)obj[i++]).longValue());
			progFinanciador.put("tpIdentificador", (String)obj[i++]);
			progFinanciador.put("dsIdentificador", tipoIdentificador.isCPF() ? StringUtil.formatarCpfOutput((String)obj[i++]) : (tipoIdentificador.isCNPJ() ? StringUtil.formatarCnpjOutput((String)obj[i++]) : ((String)obj[i++])));
			progFinanciador.put("idPessoa", ((BigDecimal)obj[i++]).longValue());
			progFinanciador.put("nome", (String)obj[i++]);
			progFinanciador.put("pais", (String)obj[i++]);
		}
		
		if(tipoIdentificador.isCPF() || tipoIdentificador.isPassaporte())
			progFinanciador.put("pessoaFisica", findPessoaFisica((long) progFinanciador.get("idPessoa")));
		else
			progFinanciador.put("pessoaJuridica", findPessoaJuridica((long) progFinanciador.get("idPessoa")));
		
		return progFinanciador;
	}
	
	/**
	 * Retorna a pessoa fisica do financiador
	 * 
	 * @param idPessoa
	 * @return
	 */
	public PessoaFisica findPessoaFisica(long idPessoa){
		String sql = 	" SELECT pessoa_fisica.id_pessoa_fisica, pessoa_fisica.tp_genero " +
						" FROM corporativo.pessoa_fisica pessoa_fisica " +
						" WHERE pessoa_fisica.id_pessoa_fisica = :idPessoa ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPessoa", idPessoa);
		
		q.setMaxResults(1);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			PessoaFisica pf = new PessoaFisica();
			pf.setId(((BigDecimal)obj[i++]).longValue());
			pf.setTpGenero((String)obj[i++]);
			
			return pf;
		}
		
		return null;
	}
	
	/**
	 * Retorna a pessoa juridica do financiador
	 * 
	 * @param idPessoa
	 * @return
	 */
	public PessoaJuridica findPessoaJuridica(long idPessoa){
		String sql = 	" SELECT pessoa_juridica.id_pessoa_juridica, pessoa_juridica.cs_status_juridico, ies.id_instituicao_ensino, " +
						" natureza_juridica.NM_NATUREZA_JURIDICA, tipo_natureza_juridica.NM_TIPO_NATUREZA_JURIDICA,  " +
						" endereco_url.DS_URL " +
						
						" FROM corporativo.pessoa_juridica pessoa_juridica " +
						" LEFT JOIN corporativo.natureza_juridica natureza_juridica ON natureza_juridica.ID_NATUREZA_JURIDICA = pessoa_juridica.ID_NATUREZA_JURIDICA " +
						" LEFT JOIN corporativo.tipo_natureza_juridica tipo_natureza_juridica ON tipo_natureza_juridica.ID_TIPO_NATUREZA_JURIDICA = natureza_juridica.ID_TIPO_NATUREZA_JURIDICA " +
						" LEFT JOIN corporativo.endereco_url endereco_url " +
						"	ON (endereco_url.id_pessoa = pessoa_juridica.id_pessoa_juridica AND endereco_url.in_principal_finalidade = :principal ) " +
						" LEFT JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = pessoa_juridica.id_pessoa_juridica " +
						
						" WHERE pessoa_juridica.id_pessoa_juridica = :idPessoa ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("principal", "S");
		
		q.setMaxResults(1);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			PessoaJuridica pj = new PessoaJuridica();
			pj.setNaturezaJuridica(new NaturezaJuridica());
			pj.getNaturezaJuridica().setTipoNaturezaJuridica(new TipoNaturezaJuridica());
			pj.setEnderecoUrl(new EnderecoURL());
			
			pj.setId(((BigDecimal)obj[i++]).longValue());
			
			if(ValidatorUtil.isNotEmpty(obj[i])) {
				Character statusJuridico = (Character)obj[i++];
				if(ValidatorUtil.isNotEmpty(obj[i++]))
					pj.getNaturezaJuridica().setCdNaturezaJuridica(StatusJuridicoIes.getStatusCorporativo(statusJuridico).getDescricao());
				else
					pj.getNaturezaJuridica().setCdNaturezaJuridica(TipoStatusJuridico.getDenominacaoById(statusJuridico));
			} else
				i+=2;
			
			pj.getNaturezaJuridica().setNmNaturezaJuridica((String)obj[i++]);
			pj.getNaturezaJuridica().getTipoNaturezaJuridica().setNmTipoNaturezaJuridica((String)obj[i++]);
			pj.getEnderecoUrl().setDsUrl((String)obj[i++]);
			
			return pj;
		}
		
		return null;
	}
	
	/**
	 * Recupera o {@link Financiador} baseado no cnpj da pessoa
	 * 
	 * @param idPessoa
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public Financiador findFinanciadorByCnpj(String cnpj){
		
		String hql = " SELECT f " +
					 " FROM Financiador f " +
					 " JOIN FETCH f.papelPessoa pp " +
					 " JOIN FETCH pp.tipoPapel tpp " +
					 " JOIN FETCH pp.pessoa p " +
					 " WHERE " +
					 " 	p.dsIdentificadorRegistrado = :dsIdentificadorRegistrado " +
					 "	AND p.tipoIdentificador.id = :idTpCnpj " +
					 "  AND tpp.id = :idTipoPapel ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("dsIdentificadorRegistrado", cnpj);
		q.setParameter("idTpCnpj", TipoIdentificadorRegistrado.CNPJ);
		q.setParameter("idTipoPapel", TipoPapelPessoa.TIPO_PAPEL_FINANCIADOR);
		q.setMaxResults(1);
		
		List<Financiador> financiadores = new ArrayList<Financiador>();
		financiadores = q.getResultList();
		
		if(!isEmpty(financiadores))
			return financiadores.get(0);
		
		return null;
	}

	
}