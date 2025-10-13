package br.gov.capes.corporativo.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

import javax.inject.Named;
import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;

/**
 * Classe Dao que centraliza as consultas referentes as pessoas
 * 
 * @author Mário Melo
 *
 */
@Named
public class PessoaDao extends GenericDao{

	/**
	 * Método que raeliza a busca de uma {@link PessoaFisica} por CPF e tipo do papel
	 * 
	 * @param cpf
	 * @param idTipoPapel
	 * @return
	 * @throws DAOException
	 */
	@SuppressWarnings("unchecked")
	public List<PessoaFisica> findPessoaFisicaoByIndentificadorTipoPapelIES(String identificador, long idTipoPapelPessoa,long idTipoRelacionamento,long idIes) throws DAOException{

		StringBuilder sql = new StringBuilder( "select pf.id_pessoa_fisica,p.nm_pessoa from corporativo.papel_pessoa pp,corporativo.pessoa_fisica pf ");
		sql.append("inner join corporativo.pessoa p on pf.id_pessoa_fisica=p.id_pessoa, corporativo.instituicao_ensino ies ");
		sql.append("inner join corporativo.pessoa pfies on ies.id_instituicao_ensino=pfies.id_pessoa,corporativo.papel_pessoa ppIes ");
		sql.append(",corporativo.relacionamento_pessoa rel " );
		sql.append("where pp.id_pessoa=pf.id_pessoa_fisica and pp.id_tipo_papel=:idTipoPapelPessoa and rel.id_sub_papel = pp.id_papel_pessoa ");
		sql.append("and rel.id_super_papel = ppIes.id_papel_pessoa  and ppIes.id_tipo_papel="+TipoPapelPessoa.TIPO_PAPEL_IES+" and ies.id_instituicao_ensino = ppIes.id_pessoa and ies.id_instituicao_ensino=ppIes.id_pessoa ");
		sql.append("and ies.id_instituicao_ensino = :idIes and rel.id_tipo_relacionamento = :idTipoRelacionamento and rel.dt_fim_relacionamento is null ");
		sql.append("and  (p.nm_pessoa like :nome) ");

		Query q = getEntityManager().createNativeQuery(sql.toString());
		q.setParameter("identificador", identificador);
		q.setParameter("nome", identificador.toUpperCase()+"%");
		q.setParameter("idTipoPapelPessoa", idTipoPapelPessoa);
		q.setParameter("idIes", idIes);
		q.setParameter("idTipoRelacionamento", idTipoRelacionamento);

		List<Object[]> lista = q.getResultList();

		List<PessoaFisica> pessoas = new ArrayList<PessoaFisica>();

		for(Object[] obj : lista){
			int i = 0;
			PessoaFisica p = new PessoaFisica();

			p.setId(((BigDecimal)obj[i++]).longValue());
			p.setNmPessoa((String) obj[i++]);
			pessoas.add(p);
		}

		return pessoas;
	}

	/**
	 * Retorna a {@link PessoaFisica} baseado no numero e tipo do identificador
	 * 
	 * @param numIdentificadorRegistrado
	 * @param idTipoIdentificadorRegistrado
	 * @return
	 * @throws DAOException 
	 */
	public PessoaFisica findPessoaByIdentificadorRegistrado(String numIdentificadorRegistrado, long idTipoIdentificadorRegistrado) throws DAOException {
		String sql = " SELECT DISTINCT p.id_pessoa " +
					 " FROM corporativo.pessoa p " +
					 " JOIN corporativo.identificador_registrado ir ON ir.id_pessoa = p.id_pessoa " +
					 " WHERE p.tp_pessoa = :tipoPessoa " +
					 " AND ir.ds_identificador_registrado = :numIdentificadorRegistrado " +
					 " AND ir.id_tipo_identificador =  :idTipoIdentificadorRegistrado ";

		Query q = getEntityManager().createNativeQuery(sql.toString());
		q.setParameter("idTipoIdentificadorRegistrado", idTipoIdentificadorRegistrado);
		q.setParameter("numIdentificadorRegistrado", numIdentificadorRegistrado);
		q.setParameter("tipoPessoa" , Pessoa.TIPO_FISICA);

		PessoaFisica p = new PessoaFisica();
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		for(Object obj : lista){
			if(parseLong(obj) > 0){
				p = findByPrimaryKey(PessoaFisica.class, parseLong(obj));
				break;
			}
		}

		return p;
	}

	/**
	 * Retorna a {@link PessoaJuridica} baseado no número e tipo do identificador
	 * 
	 * @param numIdentificadorRegistrado
	 * @param idTipoIdentificadorRegistrado
	 * @return
	 */
	public PessoaJuridica findPessoaJuridicaByIdentificadorRegistrado(String numIdentificadorRegistrado, long idTipoIdentificadorRegistrado) {
		StringBuilder hql = new StringBuilder();
		hql.append( " SELECT pf  " +
				" FROM IdentificadorRegistrado ir, PessoaJuridica pf " +
				" JOIN ir.pessoa p  " +
				" WHERE pf.id = p.id " +
				" AND ir.numeroIdentificadorRegistrado = '"+numIdentificadorRegistrado+"' " +
				" AND ir.tipoIdentificadorRegistrado.id = :idTipoIdentificadorRegistrado ");

		Query q = getEntityManager().createQuery(hql.toString());
		q.setParameter("idTipoIdentificadorRegistrado", idTipoIdentificadorRegistrado);
		q.setMaxResults(1);

		@SuppressWarnings("unchecked")
		List<PessoaJuridica> lista = q.getResultList();

		if(lista.isEmpty())
			return null;

		return lista.get(0);
	}

	/**
	 * Retorna um mapa de {@link Pessoa} baseado no número e o tipo do identificador
	 * @param listaDocumento
	 * @param idTipoIdentificadorRegistrado
	 * @return
	 */
	public Map<String, Pessoa> findMapPessoaByIdentificadorRegistrado(List<String> listaDocumento, long idTipoIdentificadorRegistrado) {

		StringBuilder builder = new StringBuilder();
		
		builder.append(	" SELECT DISTINCT ir.numeroIdentificadorRegistrado, " +
					 	" p.id, p.nmPessoa " +
					 	" FROM IdentificadorRegistrado ir " +
					 	" JOIN ir.pessoa p  " +
					 	" WHERE ir.tipoIdentificadorRegistrado.id = :idTipoIdentificadorRegistrado ");
		
		builder.append(" AND ( ");
		
		for(int i = 0; i < listaDocumento.size(); i++){
			builder.append(" ir.numeroIdentificadorRegistrado = ");
			builder.append(":doc"+i);
			if(i < listaDocumento.size()-1){
				builder.append(" OR ");
			}
		}
		
		builder.append(" ) ");
		
		Query q = getEntityManager().createQuery(builder.toString());
		q.setParameter("idTipoIdentificadorRegistrado", idTipoIdentificadorRegistrado);
		
		for(int i = 0; i < listaDocumento.size(); i++){
			q.setParameter("doc"+i, listaDocumento.get(i));
		}

		Map<String, Pessoa> mapa = new HashMap<String, Pessoa>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			String documento = parseString(obj[i++]);
			PessoaFisica p = new PessoaFisica(parseLong(obj[i++]));
			p.setNmPessoa(parseString(obj[i++]));
			
			mapa.put(documento, p);
		}

		return mapa;	
	}

	/**
	 * Responsável por recuperar o nome {@link Pessoa} a partir do seu número de identificação
	 * 
	 * @param numeroIdentificador
	 * @return
	 */
	public String findNomeByIdentificador(String numeroIdentificador) {
		try {
			String hql = "SELECT DISTINCT(p.nmPessoa) " +
					"FROM Pessoa p " +
					"INNER JOIN p.identificadoresRegistrados identificador " +
					"WHERE identificador.numeroIdentificadorRegistrado = :numero";

			Query q = getEntityManager().createQuery(hql);

			q.setParameter("numero", numeroIdentificador);

			return (String)q.getSingleResult();
		} catch (NoResultException e) {
			return "";
		}
	}
	
	/**
	 * Recupera as {@link Pessoa} de acordo com Filtros
	 * 
	 * @param filtros
	 * @param paginacao
	 * @return
	 */
	public List<PessoaFisica> findByFiltros(Map<String, Object> filtros, PaginacaoListagem paginacao){
		String nome = (String) filtros.get("nome");
		Long idInstituicao = (Long) filtros.get("idInstituicao");
		Long idArea = (Long) filtros.get("idArea");
		Long idTipoPapel = (Long) filtros.get("idTipoPapel");
		Long idPrograma = (Long) filtros.get("idPrograma");
		
		boolean isCoordArea = idTipoPapel!=null && idTipoPapel.longValue()==262 ? true : false;
		boolean isCoordProg = idTipoPapel!=null && idTipoPapel.longValue()==14 ? true : false;
		boolean isGestorDav = idTipoPapel!=null && idTipoPapel.longValue()==21 ? true : false;
		boolean isProReitor = idTipoPapel!=null && idTipoPapel.longValue()==45 ? true : false;
		boolean isConsultor = idTipoPapel!=null && idTipoPapel.longValue()==18 ? true : false;
				
		String sql = " SELECT DISTINCT pessoa.id_pessoa, pessoa.nm_pessoa, pessoa.ds_identificador_registrado, ";
		if(!isGestorDav) {
			sql += " CONCAT(pessoaIes.nm_pessoa, '(' || ies.SG_INSTITUICAO_ENSINO || ')')  as instituicao,  ";
		}else {
			sql += " '-'  as instituicao,  ";
		}
			     
		if(idTipoPapel!=null) {
			if(isCoordArea) {
				sql += " CASE WHEN pessoa.id_pessoa = area.id_pessoa_adjunto THEN 'Coordenador Adjunto' "
						+ " WHEN pessoa.id_pessoa = area.id_pessoa_adjunto_profis  THEN 'Coordenador Profissional' "
						+ " WHEN pessoa.id_pessoa = area.id_pessoa_coordenador  THEN 'Coordenador' "
						+ " ELSE tpp.DS_TIPO_PAPEL END as ds_tipo_papel ";
			  
			}
			if(isGestorDav) {
				sql += " 'Gestor DAV' as ds_tipo_papel ";
			}
			else if(!isGestorDav && !isCoordArea){
				sql += " tpp.ds_tipo_papel ";	
			}
			
		}
		if(isCoordArea) {
			sql += ", area.NM_AREA_AVALIACAO "; 
		}
		if(isCoordProg) {
			sql += ", programa.nm_programa "; 
		}
		
		String from = " FROM CORPORATIVO.pessoa pessoa " + 
						" INNER JOIN CORPORATIVO.PAPEL_PESSOA pp ON (pp.ID_PESSOA = pessoa.ID_PESSOA) " +				
						" INNER JOIN corporativo.tipo_papel_pessoa tpp ON tpp.id_tipo_papel = pp.id_tipo_papel ";
		if(isCoordArea) {
			from += " AND tpp.ID_TIPO_PAPEL = 18 ";
		}
		if(!isGestorDav) {
			from +=" INNER JOIN corporativo.relacionamento_pessoa rel ON rel.id_sub_papel = pp.id_papel_pessoa ";
		}
		if(isCoordArea) {
			from += " AND rel.ID_TIPO_RELACIONAMENTO = 12 ";
		}
		if(!isGestorDav) {
			from += " INNER JOIN corporativo.papel_pessoa ppIes ON ppIes.id_papel_pessoa = rel.id_super_papel ";
		}
		if(isCoordArea) {
			from += " and ppIes.ID_TIPO_PAPEL = 273	 ";
		}
		if(!isGestorDav) {
			from +=" INNER JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = ppIes.id_pessoa " +
					" INNER JOIN corporativo.pessoa pessoaIes ON pessoaIes.id_pessoa = ies.ID_INSTITUICAO_ENSINO " ;	
		}
		if(isCoordArea) {
			from += " AND pessoaIes.TP_PESSOA = 'I'	 ";
		}
		if(isCoordArea) {
			from +=" INNER JOIN corporativo.area_avaliacao area ON pessoa.id_pessoa = area.id_pessoa_coordenador AND area.ID_AREA_AVALIACAO <> 99 " +  	
					" OR pessoa.id_pessoa = area.id_pessoa_adjunto OR pessoa.id_pessoa = area.id_pessoa_adjunto_profis  ";
		}
		if(isCoordArea) { 
			from +=" JOIN CORPORATIVO.RELACIONAMENTO_OCORRENCIA relOCoord ON(   relOCoord.ID_RELACIONAMENTO = rel.ID_RELACIONAMENTO " +   
					" AND relOCoord.DT_FIM_RELACIONAMENTO IS NULL " +
					" AND relOCoord.ID_RELACIONAMENTO_OCORRENCIA = (SELECT MAX(relO.ID_RELACIONAMENTO_OCORRENCIA) " + 
					" FROM CORPORATIVO.RELACIONAMENTO_OCORRENCIA relO " +
					" JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel2 ON (rel2.ID_RELACIONAMENTO = relO.ID_RELACIONAMENTO " + 
					" AND rel2.ID_TIPO_RELACIONAMENTO = 12) " +
					" JOIN CORPORATIVO.PAPEL_PESSOA subP ON (subP.ID_PAPEL_PESSOA = rel2.ID_SUB_PAPEL " + 
					" AND subP.ID_TIPO_PAPEL = 18) " +
					" WHERE relO.DT_FIM_RELACIONAMENTO IS NULL " + 
					" AND subP.ID_PESSOA = pessoa.ID_PESSOA)) ";
		}
		if(isConsultor) {
			from +=" JOIN CORPORATIVO.RELACIONAMENTO_OCORRENCIA relOc ON ( relOc.ID_RELACIONAMENTO = rel.ID_RELACIONAMENTO "
					+ " AND relOc.DT_FIM_RELACIONAMENTO IS NULL "
					+ " AND relOc.ID_RELACIONAMENTO_OCORRENCIA = ( SELECT MAX(relO.ID_RELACIONAMENTO_OCORRENCIA) "
					+ " FROM CORPORATIVO.RELACIONAMENTO_OCORRENCIA relO "
					+ " JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON (rel.ID_RELACIONAMENTO = relO.ID_RELACIONAMENTO "
					+ " AND rel.ID_TIPO_RELACIONAMENTO = 12) "
					+ " JOIN CORPORATIVO.PAPEL_PESSOA subP ON (subP.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL AND subP.ID_TIPO_PAPEL = 18) "
					+ " WHERE relO.DT_FIM_RELACIONAMENTO IS NULL AND subP.ID_PESSOA = pessoa.ID_PESSOA) )";
			
			from +=" JOIN CORPORATIVO.TIPO_RELACIONAMENTO_PESSOA tpRel ON tpRel.ID_TIPO_RELACIONAMENTO = rel.ID_TIPO_RELACIONAMENTO "
				 + " JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO cpf ON cpf.ID_PESSOA = pessoa.ID_PESSOA AND cpf.ID_TIPO_IDENTIFICADOR = 1 ";
		}
			      
		if(isCoordProg) {
			from +=" INNER JOIN ppg_gestao.programa_instituicao_ensino ppgIes ON ppgIes.id_instituicao_ensino = ies.id_instituicao_ensino " +
					" INNER JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = ppgIes.id_programa " +
					" INNER JOIN corporativo.relacionamento_programa_ies coordenador ON " +
					" coordenador.id_programa_snpg = programa.id_programa AND coordenador.id_relacionamento = rel.id_relacionamento ";
		}
		if(isProReitor) {
			from +=" JOIN corporativo.relacionamento_ocorrencia relOcorrencia ON rel.id_relacionamento = relOcorrencia.id_relacionamento "
					+ " JOIN CORPORATIVO.TIPO_PAPEL_PESSOA tp_papelIES ON (ppIes.ID_TIPO_PAPEL = tp_papelIES.ID_TIPO_PAPEL) "
					+ " JOIN corporativo.PESSOA_FISICA pesf ON (pessoa.ID_PESSOA = pesf.ID_PESSOA_FISICA) "
					+ " JOIN corporativo.identificador_registrado ir ON ir.id_pessoa = pessoa.id_pessoa ";
		}
		String clausulas = " WHERE 1=1 ";
		
		if(isCoordProg) {
			clausulas +=" AND ((coordenador.dt_fim_vigencia IS NULL OR TRUNC(coordenador.dt_fim_vigencia) >= TRUNC(SYSDATE) ) " +
					" AND coordenador.dt_inicio_vigencia <= SYSDATE) " +
					" AND (ppgIes.ID_INSTITUICAO_ENSINO = pessoaIes.ID_PESSOA AND ppgIes.IN_IES_PRINCIPAL = 1) ";
		}
		
		if(idTipoPapel!=null && !isCoordArea) {
			clausulas +=" AND pp.ID_TIPO_PAPEL = :idTipoPapel ";
		}	
			
		if(idInstituicao!=null && idInstituicao.longValue() !=0 && !isGestorDav)
			clausulas +=" AND ies.id_instituicao_ensino = :idInstituicao ";
		
		if(idArea!=null && isCoordArea) {
			clausulas += " AND area.id_area_avaliacao = :idArea ";
		}
		
		if(idPrograma != null && !isProReitor) {
			clausulas += " AND programa.id_programa = :idPrograma ";
		}
			
		if(nome!=null)
			clausulas += " AND UPPER (pessoa.nm_pessoa) LIKE :nome ";
		
		if(isProReitor) {
			clausulas += " AND relOcorrencia.dt_fim_relacionamento IS NULL "
					+ " AND EXISTS ( SELECT 1 FROM ppg_gestao.programa_instituicao_ensino programaIes "
					+ " JOIN PPG_GESTAO.PROGRAMA_IES_PERIODO periodo ON periodo.id_programa_ies_periodo = programaIes.id_programa_ies_periodo "
					+ " JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = programaIes.id_programa ";
			if(idPrograma!=null) {
				clausulas += " AND programa.id_programa = :idPrograma ";
			}
			clausulas += " JOIN ppg_gestao.programa_situacao programa_situacao on programa_situacao.id_programa_situacao = programa.id_programa_situacao_atual "
					+ " WHERE programaIes.id_instituicao_ensino = ies.id_instituicao_ensino "
					+ " AND (periodo.dh_fim IS NULL or periodo.dh_fim > sysdate) AND programa_situacao.id_tp_situacao_programa IN (1,2,5)) ";
		}
		
		String order = " ORDER by pessoa.nm_pessoa ";
		
		
		Query q = getEntityManager().createNativeQuery(sql + from + clausulas + order);
		
		if(idInstituicao != null && idInstituicao != 0 && !isGestorDav)
			q.setParameter("idInstituicao", idInstituicao);
		
		if(idArea != null && isCoordArea)
			q.setParameter("idArea", idArea);
		
		if(idTipoPapel != null && !isCoordArea)
			q.setParameter("idTipoPapel", idTipoPapel);
		
		if(idPrograma != null) {
			q.setParameter("idPrograma", idPrograma);
		}
		
		if(nome != null)
			q.setParameter("nome", "%"+nome.trim().toUpperCase()+"%");
		
		
		if (paginacao != null) {
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT pessoa.nm_pessoa) "+ from + clausulas);
			
			if(idInstituicao != null && idInstituicao != 0 && !isGestorDav)
				count.setParameter("idInstituicao", idInstituicao);
			
			if(idArea != null && isCoordArea)
				count.setParameter("idArea", idArea);
			
			if(idTipoPapel != null && !isCoordArea)
				count.setParameter("idTipoPapel", idTipoPapel);
			
			if(idPrograma != null ) {
				count.setParameter("idPrograma", idPrograma);
			}
			
			if(nome != null)
				count.setParameter("nome", "%"+nome.toUpperCase()+"%");
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();

		Map<Long, List<String>> instituicoes = new HashMap<Long, List<String>>();
		
		List<PessoaFisica> pessoas = new ArrayList<PessoaFisica>();
	
		for (int i = 0; i < lista.size(); i++) {
			PessoaFisica p = new PessoaFisica();
			p.setIdentificadorRegistrado(new IdentificadorRegistrado());

			Object[] obj = (Object[]) lista.get(i);
			int j = 0;

			p.setId(((BigDecimal)obj[j++]).longValue());
			p.setNmPessoa((String)obj[j++]);
			p.getIdentificadorRegistrado().setNumeroIdentificadorRegistrado((String)obj[j++]);
			p.setInstituicaoEnsino(new InstituicaoEnsino());
			//p.getInstituicaoEnsino().setNmPessoa((String)obj[j++]);
			List<String> insts = instituicoes.get(new Long(p.getId()));
			insts = insts==null ? new ArrayList<String>() : instituicoes.get(new Long(p.getId()));
			insts.add( (String)obj[j++]);
			instituicoes.put(new Long(p.getId()), insts);
			
			p.setPapel(new PapelPessoa());
			p.getPapel().setTipoPapel(new TipoPapelPessoa());
			p.getPapel().getTipoPapel().setDescricao(((String)obj[j++]));
			if(isCoordArea) {
				p.getPapel().getTipoPapel().setInInfAreaConhecimento(((String)obj[j++]));	
			}
			if(isCoordProg) {
				p.setPrograma((String)obj[j++]);
			}
			if(!pessoas.contains(p))
				pessoas.add(p);
		}
		for (PessoaFisica pessoaFisica : pessoas) {
			pessoaFisica.setInstituicaoEnsino(new InstituicaoEnsino());
			String insts = "";
			for (String nomeIes : instituicoes.get(pessoaFisica.getId())) {
				insts +=  nomeIes+  " <br/> ";
			}
			pessoaFisica.getInstituicaoEnsino().setNmPessoa(insts);
		}
		
		return pessoas;
	}
	
	/**
	 * @param filtros
	 * @param paginacao
	 * @return
	 */
	public List<PessoaFisica> findSociedadeByFiltros(Map<String, Object> filtros, PaginacaoListagem paginacao) {
		String nome = (String) filtros.get("nome");
		Long idSociedade = (Long) filtros.get("idSociedade");
		Long idArea = (Long) filtros.get("idArea");
		
		String sql = "SELECT DISTINCT dirigente.id_pessoa,  dirigente.NM_PESSOA , dirigente.ds_identificador_registrado, "
				+ " sociedade.NM_PESSOA  as instituicao, tpp.DS_TIPO_PAPEL, area.nm_area_avaliacao ";
		String from = " FROM INSTITUICAO.SOCIEDADE_CIENTIFICA sc "
				+ " JOIN CORPORATIVO.PAPEL_PESSOA papelsc ON PAPELsc.ID_PAPEL_PESSOA = SC.ID_PAPEL_PESSOA "
				+ " JOIN CORPORATIVO.PESSOA sociedade ON SOCIEDADE.ID_PESSOA = PAPELsc.ID_PESSOA "
				+ " JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rp ON RP.ID_SUPER_PAPEL = PAPELsc.ID_PAPEL_PESSOA "
				+ " and RP.ID_TIPO_RELACIONAMENTO = 58 "
				+ " JOIN CORPORATIVO.RELACIONAMENTO_OCORRENCIA oc ON oc.ID_RELACIONAMENTO = rp.ID_RELACIONAMENTO "
				+ " and oc.DT_FIM_RELACIONAMENTO IS NULL "
				+ " JOIN CORPORATIVO.PAPEL_PESSOA papeldir ON PAPELDIR.ID_PAPEL_PESSOA = RP.ID_SUB_PAPEL "
				+ " JOIN CORPORATIVO.PESSOA dirigente ON DIRIGENTE.ID_PESSOA = PAPELDIR.ID_PESSOA "
				+ " JOIN corporativo.tipo_papel_pessoa tpp ON tpp.id_tipo_papel = papeldir.id_tipo_papel "
				+ " JOIN INSTITUICAO.SOCIEDADE_CIENTIFICA_AREA_AVAL sociedade_area ON sociedade_area.ID_SOCIEDADE_CIENTIFICA = sc.ID_SOCIEDADE_CIENTIFICA "
				+ " JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = sociedade_area.ID_AREA_AVALIACAO ";
		
		String clausulas = " WHERE 1=1 ";
		if(nome!=null) 
			clausulas += " AND UPPER (dirigente.nm_pessoa) LIKE :nome ";
		
		if(idSociedade!=null) 
			clausulas += " AND sociedade.ID_PESSOA = :idSociedade ";
		
		if(idArea!=null) 
			clausulas += " AND area.ID_AREA_AVALIACAO = :idArea ";
		
		String order = "  ORDER by dirigente.nm_pessoa ";
		
		Query q = getEntityManager().createNativeQuery(sql + from + clausulas + order);
		
		if(nome != null)
			q.setParameter("nome", "%"+nome.toUpperCase()+"%");
		
		if(idSociedade != null && idSociedade != 0)
			q.setParameter("idSociedade", idSociedade);

		if(idArea != null && idArea != 0)
			q.setParameter("idArea", idArea);
		
		
		if (paginacao != null) {
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT dirigente.NM_PESSOA) "+ from + clausulas);
			
			if(idSociedade != null && idSociedade != 0 )
				count.setParameter("idSociedade", idSociedade);
			
			if(idArea != null)
				count.setParameter("idArea", idArea);
			
			if(nome != null)
				count.setParameter("nome", "%"+nome.toUpperCase()+"%");
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
				
		List<PessoaFisica> pessoas = new ArrayList<PessoaFisica>();
		
		for (int i = 0; i < lista.size(); i++) {
			PessoaFisica p = new PessoaFisica();
			p.setIdentificadorRegistrado(new IdentificadorRegistrado());

			Object[] obj = (Object[]) lista.get(i);
			int j = 0;

			p.setId(((BigDecimal)obj[j++]).longValue());
			p.setNmPessoa((String)obj[j++]);
			p.getIdentificadorRegistrado().setNumeroIdentificadorRegistrado((String)obj[j++]);
			p.setInstituicaoEnsino(new InstituicaoEnsino());
			p.getInstituicaoEnsino().setNmPessoa((String)obj[j++]);
			p.setPapel(new PapelPessoa());
			p.getPapel().setTipoPapel(new TipoPapelPessoa());
			p.getPapel().getTipoPapel().setDescricao(((String)obj[j++]));
			p.getPapel().getTipoPapel().setInInfAreaConhecimento((String)obj[j++]);
			
			if(!pessoas.contains(p))
				pessoas.add(p);
		}
		
		return pessoas;
	}
	
	public boolean isSociedadeCientifica(long idPessoa){
		String sql = " SELECT COUNT (sociedade.id_sociedade_cientifica) " +
					 " FROM corporativo.pessoa pessoa " + 
					 " JOIN corporativo.papel_pessoa papelPessoa " + 
					 " ON papelPessoa.id_pessoa = pessoa.id_pessoa " + 
					 " JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relacionamento " +
					 " ON relacionamento.ID_SUB_PAPEL = papelPessoa.ID_PAPEL_PESSOA " +
					 " JOIN CORPORATIVO.RELACIONAMENTO_OCORRENCIA oc ON oc.ID_RELACIONAMENTO = relacionamento.ID_RELACIONAMENTO "+
					 " AND ( oc.DT_FIM_RELACIONAMENTO IS NULL OR oc.DT_FIM_RELACIONAMENTO >= SYSDATE ) "+
					 " JOIN CORPORATIVO.PAPEL_PESSOA papelSoc " +
					 " ON papelSoc.ID_PAPEL_PESSOA = relacionamento.ID_SUPER_PAPEL " +
					 " JOIN INSTITUICAO.SOCIEDADE_CIENTIFICA sociedade " +
					 " ON sociedade.ID_PAPEL_PESSOA = papelSoc.ID_PAPEL_PESSOA " +
					 " JOIN INSTITUICAO.SOCIEDADE_CIENTIFICA_AREA_AVAL sociedadeArea " +
					 " ON sociedadeArea.ID_SOCIEDADE_CIENTIFICA = sociedade.ID_SOCIEDADE_CIENTIFICA " +
					 " WHERE pessoa.id_pessoa = :idPessoa " +
					 " AND papelPessoa.ID_TIPO_PAPEL = :tipoDir " +
					 " AND papelSoc.ID_TIPO_PAPEL = :tipoSoc ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("tipoDir", TipoPapelPessoa.DIRIGENTE_SOCIEDADE_CIENTIFICA);
		q.setParameter("tipoSoc", TipoPapelPessoa.SOCIEDADE_CIENTIFICA);
		
		Long qtdSociedades = parseLong(q.getSingleResult());
		
		return qtdSociedades > 0;
	}
	
	public boolean isGestorDav(long idPessoa) {
		String sql = " SELECT COUNT (pessoa.id_pessoa) " +
				 " FROM corporativo.pessoa pessoa " + 
				 " JOIN corporativo.papel_pessoa papelPessoa ON papelPessoa.id_pessoa = pessoa.id_pessoa " + 
				 " WHERE pessoa.id_pessoa = :idPessoa AND papelPessoa.ID_TIPO_PAPEL = :tipo ";
	
	Query q = getEntityManager().createNativeQuery(sql);
	q.setParameter("idPessoa", idPessoa);
	q.setParameter("tipo", TipoPapelPessoa.TIPO_PAPEL_GESTOR_DAV);
	
	Long qtd = parseLong(q.getSingleResult());
	
	return qtd > 0;
	}

	/**
	 * Recupera as {@link Pessoa} de acordo com seu nome e o programa em que estão vinculadas
	 * 
	 * @param cpfNome
	 * @param idPrograma
	 * @return
	 */
	public List<Pessoa> findByNomeCpfPrograma(String cpfNome, Long idPrograma) {
		boolean wherePrograma = (ValidatorUtil.isEmpty(idPrograma)) ? false : true;

		String sql = " SELECT DISTINCT pessoa.id_pessoa, pessoa.nm_pessoa,  ident.ID_IDENTIFICADOR_REGISTRADO, ident.ds_identificador_registrado " + 
				" FROM corporativo.pessoa_fisica p " + 
				" JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = p.id_pessoa_fisica " +
				" JOIN CORPORATIVO.identificador_registrado ident ON (ident.id_pessoa = p.id_pessoa_fisica) "+  
				" JOIN CORPORATIVO.papel_pessoa pp ON (p.id_pessoa_fisica = pp.id_pessoa ) " + 
				" JOIN CORPORATIVO.relacionamento_pessoa rp ON (rp.id_sub_papel = pp.id_papel_pessoa ) " + 
				" LEFT JOIN PPG_ONLINE.docente d on (d.id_relacionamento = rp.id_relacionamento) " +
				" LEFT JOIN PPG_ONLINE.discente_ies dis_ies on (dis_ies.id_relacionamento = rp.id_relacionamento and d.dh_exclusao is null) " +
				" LEFT JOIN PPG_ONLINE.discente dis on (dis.id_discente = dis_ies.id_discente) " +
				" LEFT JOIN PPG_ONLINE.participante_externo pe on (pe.id_relacionamento = rp.id_relacionamento) " +
				" LEFT JOIN PPG_ONLINE.participante_ppg_ies ppi on (pe.id_participante_externo = ppi.id_participante_externo and ppi.dh_exclusao is null) " + 
				" JOIN PPG_gestao.programa_instituicao_ensino pies on (d.id_programa_instituicao_ensino = pies.id_programa_instituicao_ensino " +  	
				" OR ppi.id_programa_instituicao_ensino = pies.id_programa_instituicao_ensino " + 	
				" OR (dis.id_instituicao_ensino = pies.id_instituicao_ensino and dis.id_programa = pies.id_programa)) " +  
				" WHERE (UPPER (pessoa.nm_pessoa) LIKE :nome " +
				" OR UPPER (ident.ds_identificador_registrado) LIKE :cpf ) ";

		if(wherePrograma)
			sql += "AND pies.id_programa = :idPrograma ";

		sql += " ORDER BY pessoa.nm_pessoa ";

		Query q = getEntityManager().createNativeQuery(sql);

		q.setParameter("nome", "%"+cpfNome.toUpperCase()+"%");
		q.setParameter("cpf", "%"+cpfNome.toUpperCase()+"%");

		if(wherePrograma)
			q.setParameter("idPrograma", idPrograma);

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();

		List<Pessoa> pessoas = new ArrayList<Pessoa>();

		for (int i = 0; i < lista.size(); i++) {
			Pessoa p = new PessoaFisica();
			p.setIdentificadorRegistrado(new IdentificadorRegistrado());

			Object[] obj = (Object[]) lista.get(i);
			int j = 0;

			p.setId(((BigDecimal)obj[j++]).longValue());
			p.setNmPessoa((String)obj[j++]);
			p.getIdentificadorRegistrado().setId(((BigDecimal)obj[j++]).longValue());
			p.getIdentificadorRegistrado().setNumeroIdentificadorRegistrado((String)obj[j++]);

			if(!pessoas.contains(p))
				pessoas.add(p);
		}
		return pessoas;
	}

	/**
	 * Responsável por recuperar o nome da {@link Pessoa} de acordo com o id informado
	 * 
	 * @param idPessoa
	 * @return
	 */
	public String findNomeById(long idPessoa){
		try {
			String hql = "SELECT p.nmPessoa " +
					"FROM Pessoa p " +
					"WHERE p.id = :idPessoa";

			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idPessoa", idPessoa);

			return (String)q.getSingleResult();
		} catch (NoResultException e) {
			return "";
		}
	}

	/**
	 * Retorna um map com as {@link PessoaFisica} baseada nos ids
	 * 
	 * @param idsPessoa
	 * @return
	 */
	public Map<Long, PessoaFisica> findPessoaFisicabyIds(Collection<Long> idsPessoa){
		String hql = " SELECT pf.id, pf.nmPessoa, pf.dtNascimento, pf.tpGenero, pais.nmPais " +
				" FROM PessoaFisica pf" +
				" LEFT JOIN pf.pais pais " +
				" WHERE " + SQLUtil.gerarStringIn("pf.id", idsPessoa);

		Query q = getEntityManager().createQuery(hql);

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();

		HashMap<Long, PessoaFisica> mapa = new HashMap<Long, PessoaFisica>();
		for(Object[] obj : lista){
			int i = 0;

			PessoaFisica pf = new PessoaFisica();
			pf.setId((Long)obj[i++]);
			pf.setNmPessoa(parseString(obj[i++]));
			pf.setDtNascimento((Date)obj[i++]);
			pf.setTpGenero((String)obj[i++]);
			if(obj[i] != null){
				pf.setPais(new Pais());
				pf.getPais().setNmPais((String)obj[i++]);
			}

			mapa.put(pf.getId(), pf);
		}
		return mapa;
	}

	/**
	 * Recupera a coordenação baseado no id da área de avaliação
	 * 
	 * @param idAreaAvaliacao
	 * @return
	 */
	public Pessoa findCoordenacaoAreaByAreaAvaliacao (long idAreaAvaliacao){
		String sql = " SELECT pessoa.id_pessoa, pessoa.nm_pessoa" +
				" FROM CORPORATIVO.coordenacao_area coordenacaoArea " +
				" JOIN corporativo.relacionamento_pessoa rp ON rp.id_relacionamento = coordenacaoarea.id_relacionamento_pessoa " +
				" JOIN CORPORATIVO.papel_pessoa pp ON pp.id_papel_pessoa = rp.id_super_papel " +
				" JOIN CORPORATIVO.pessoa pessoa ON pessoa.id_pessoa = pp.id_pessoa " +
				" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = pessoa.id_pessoa " +
				" WHERE coordenacaoarea.id_area_avaliacao = :idAreaAvaliacao " +
				" ORDER BY coordenacaoarea.dt_fim_coordenacao ";

		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idAreaAvaliacao", idAreaAvaliacao);

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();

		if (lista.isEmpty())
			return null;

		int tamanho = lista.size() - 1;

		Pessoa pessoa = new PessoaFisica(((BigDecimal)lista.get(tamanho)[0]).longValue());
		pessoa.setNmPessoa(((String)lista.get(tamanho)[1]));

		return pessoa;
	}

	/**
	 * Responsável por recuperar o email das pessoas baseado no id
	 * 
	 * @param idsPessoa
	 * @return
	 */
	public Map<Long, String> findEmailsByPessoa(Collection<Long> idsPessoa){
		try {
			String sql = "SELECT email.id_pessoa, COALESCE(email.ds_correio_eletronico, '') " +
					"FROM corporativo.correio_eletronico email " +
					"WHERE email.in_principal_finalidade = 'S' AND " +
					SQLUtil.gerarStringIn("email.id_pessoa", idsPessoa) +
					"ORDER BY email.dh_ultima_alteracao DESC";

			Query q = getEntityManager().createNativeQuery(sql);

			@SuppressWarnings("unchecked")
			List<Object> lista = q.getResultList();

			Map<Long, String> mapa = new HashMap<Long, String>();

			for (int i = 0; i < lista.size(); i++) {
				Object[] obj = (Object[]) lista.get(i);
				int j = 0;

				long idPessoa = ((BigDecimal)obj[j++]).longValue();
				String email = (String)obj[j++];

				if(!mapa.containsKey(idPessoa))
					mapa.put(idPessoa, email);
			}

			return mapa;
		} catch (NoResultException e) {
			throw null;
		}
	}
	
	/**
	 * Responsável por a {@link Pessoa} de acorodo com o id do Coordenador
	 * 
	 * @param idCoordenador
	 * @return
	 */
	
	public Pessoa findPessoaByRelacionamento(long idRelacionamento) {
		String sql = "SELECT p.id_pessoa, p.nm_pessoa " +
						" FROM corporativo.relacionamento_pessoa rel " + 
						  " INNER JOIN corporativo.papel_pessoa sub ON (sub.id_papel_pessoa = rel.id_sub_papel) " + 
						  " INNER JOIN corporativo.pessoa p ON (sub.id_pessoa = p.id_pessoa) " + 
						" WHERE rel.id_relacionamento = :idRelacionamento ";

		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idRelacionamento", idRelacionamento);
		
		@SuppressWarnings("unchecked")
		List<Object[]> list = q.getResultList();
		
		Object[] linha = list.get(0);
		
		int pos = 0;
		
		Pessoa result = new PessoaFisica();
		
		result.setId(((BigDecimal) linha[pos++]).longValue());
		result.setNmPessoa((String) linha[pos++]);
		
		return result;
	}
	
	/**
	 * Retorna a {@link PessoaFisica} baseada no id
	 * 
	 * @param idPessoa
	 * @return
	 */
	public PessoaFisica findPessoaFisicabyId(Long idPessoa){
		String hql = " SELECT pf.id, pf.nmPessoa, pf.dtNascimento, pf.tpGenero, pais.nmPais " +
				" FROM PessoaFisica pf" +
				" LEFT JOIN pf.pais pais " +
				" WHERE pf.id = :idPessoa ";

		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();

		for(Object[] obj : lista){
			int i = 0;

			PessoaFisica pf = new PessoaFisica();
			pf.setId((Long)obj[i++]);
			pf.setNmPessoa(parseString(obj[i++]));
			pf.setDtNascimento((Date)obj[i++]);
			pf.setTpGenero((String)obj[i++]);
			if(obj[i] != null){
				pf.setPais(new Pais());
				pf.getPais().setNmPais((String)obj[i++]);
			}

			return pf;
		}
		return null;
	}


    public CopyOnWriteArrayList<Pessoa> findIdPessoasDiscenteByPrograma(long idPrograma) {

        String sql = " SELECT distinct pess_discente.id_pessoa,  pess_discente.nm_pessoa " +
                " FROM   ppg_online.discente discente " +
                " join ppg_online.discente_ies dis_ies ON dis_ies.id_discente = discente.id_discente " +
                " join ppg_gestao.programa_ppg programa      ON programa.id_programa = discente.id_programa " +
                " join corporativo.instituicao_ensino ies       ON dis_ies.id_instituicao_ensino = ies.id_instituicao_ensino " +
                " join corporativo.pessoa pessoa_ies        ON ies.id_instituicao_ensino = pessoa_ies.id_pessoa " +
                " join corporativo.relacionamento_pessoa rel_pessoa      ON dis_ies.id_relacionamento = rel_pessoa.id_relacionamento " +
                " join corporativo.papel_pessoa sub        ON sub.id_papel_pessoa = rel_pessoa.id_sub_papel " +
                " join corporativo.pessoa pess_discente       ON pess_discente.id_pessoa = sub.id_pessoa " +
                " WHERE  discente.dh_exclusao IS NULL " +
                " AND discente.id_programa = :idPrograma ";


        Query q = getEntityManager().createNativeQuery(sql);
        q.setParameter("idPrograma", idPrograma);
        @SuppressWarnings("unchecked")
        List<Object[]> list = q.getResultList();

        CopyOnWriteArrayList<Pessoa> pessoas = new CopyOnWriteArrayList<Pessoa>();

        for(Object[] obj : list){
            int i = 0;
            Pessoa result = new PessoaFisica();
            result.setId(parseLong(obj[i++]));
            result.setNmPessoa((String) obj[i++]);
            pessoas.add(result);
        }
        return pessoas;
    }

	


}