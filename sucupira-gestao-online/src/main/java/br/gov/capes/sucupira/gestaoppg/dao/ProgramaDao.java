package br.gov.capes.sucupira.gestaoppg.dao;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.persistence.NoResultException;
import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dao.IProgramaDao;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaAdapter;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.EnderecoFisico;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.Idioma;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.ModalidadeEnsino;
import br.gov.capes.corporativo.dominio.Municipio;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoInstituicao;
import br.gov.capes.corporativo.dominio.Uf;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ClientelaDetalhePeriodo;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaIesPeriodo;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaIesPrincipal;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.gestaoppg.dto.MudancaAreaBasicaDTO;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoDao;
/**
 * DAO responsável por realizar consultas referentes aos programas
 * 
 * @author Igor Linnik
 *
 */
public class ProgramaDao extends GenericDao implements IProgramaDao{
	
	@Inject
	private SolicitacaoDao solicitacaoDao;
	
	/**
	 * Retorna todas os programas das IES passadas
	 * @param idsIes
	 * @return
	 */
	public List<Programa> findByNomeCodigoInstituicaoEnsino(String nomeCodigo, List<Long> idsIes){
		String sql = " SELECT DISTINCT programa.id_programa, programa.cd_programa_ppg, programa.nm_programa " +
					 " FROM ppg_gestao.programa_instituicao_ensino pies " +
					 " JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = pies.id_programa" +
					 " JOIN ppg_gestao.programa_ies_periodo periodo on periodo.id_programa_ies_periodo = pies.id_programa_ies_periodo " +
					 " WHERE (periodo.DH_FIM IS NULL or periodo.DH_FIM > sysdate) " +
					 " AND ( " +
					 "	UPPER(programa.nm_programa) LIKE :nomeCodigo " +
					 "	OR UPPER(programa.cd_programa_ppg) LIKE :nomeCodigo " +
					 " ) " +
					 " AND " + SQLUtil.gerarStringIn("pies.id_instituicao_ensino", idsIes);
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("nomeCodigo", "%"+nomeCodigo.toUpperCase()+"%");
		
		List<Programa> programas = new ArrayList<Programa>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			Programa p = new Programa(parseLong(obj[i++]));
			p.setCodigo((String)obj[i++]);
			p.setNome((String)obj[i++]);
			
			programas.add(p);
		}
		
		return programas;
	}
	
	/**
	 * Recupera o {@link Programa} de acordo com o código, nome ou instituição de ensino
	 * 
	 * @param codigoNome
	 * @param idIES
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public List<Programa> findByCodigoNomeIES(String codigoNome, long idIES) {	
		String hql = "SELECT DISTINCT(p.id), p.nome, p.codigo " +
				"FROM ProgramaInstituicaoEnsino progIes " +
				"INNER JOIN progIes.programa p " +
				"INNER JOIN progIes.instituicaoEnsino ies " +
				"WHERE (UPPER(p.codigo) LIKE :codigo OR " +
				"UPPER(p.nome) LIKE :nome) AND " +
				"ies.id = :idIES";
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("codigo", "%"+codigoNome.toUpperCase()+"%");
		q.setParameter("nome", "%"+codigoNome.toUpperCase()+"%");
		q.setParameter("idIES", idIES);
		
		List<Object[]> lista = q.getResultList();
		
		List<Programa> programas = new ArrayList<Programa>();
		
		for(Object obj[] : lista){
			int i = 0;
			
			Programa p = new Programa();
			p.setId((long) obj[i++]);
			p.setNome((String) obj[i++]);
			p.setCodigo((String) obj[i++]);
			
			programas.add(p);
		}
		
		return programas;
	}
	
	/**
	 * Método que sobrecarrega a consulta de {@link Programa} por IES
	 * 
	 * @param idIES
	 * @return
	 */
	public List<Programa> findByIES(long idIES){
		return findByIES(idIES, null, true);
	}
	
	/**
	 * Método que sobrecarrega a consulta de {@link Programa} por IES
	 * filtrando pelas situações informadas
	 * 
	 * @param idIES
	 * @param situacoes
	 * @return
	 */
	public List<Programa> findByIESESituacao(long idIES, long... situacoes){
		return findByIESESituacao(idIES, null, situacoes);
	}
	
	/**
	 * Método que sobrecarrega a consulta de {@link Programa} por IES
	 * 
	 * @param idIES
	 * @return
	 */
	public List<ProgramaAdapter> findByInstituicaoEnsino(long idIES){
		List<Programa> programas = findByIES(idIES);
		
		List<ProgramaAdapter> programasAdapter = new ArrayList<ProgramaAdapter>();
		
		for(Programa p : programas)
			programasAdapter.add(p);
		
		return programasAdapter;
	}
	
	/**
	 * Método que retorna uma lista de {@link Programa} com base na instituição passada como parâmetro
	 * O boolean iesPrincipal indica se a instituição é a instituição principal do programa
	 * @param idIES
	 * @param iesPrincipal
	 * @param somenteAtivos
	 * @return
	 */
	public List<Programa> findByIES(long idIES, Boolean iesPrincipal, boolean somenteAtivos) {
		
		StringBuilder hql = new StringBuilder(	" select distinct p.id, p.nome,p.codigo, p.codigoSNPG, p.modalidade " +
												" from ProgramaInstituicaoEnsino progIes " +
												" inner join progIes.programa p " +
												" inner join progIes.instituicaoEnsino ies " +
												" inner join p.situacaoPrograma situacao " +
												" inner join progIes.periodoAtual periodo " +
												" where (periodo.dataExclusao IS NULL or periodo.dataExclusao > sysdate) " +
												" and ies.id = :idIES " +
												" and p.codigo is not null ");
		
		if(somenteAtivos){
			hql.append(" AND situacao.tipoSituacao.id NOT IN " + SQLUtil.gerarStringIn(TipoSituacao.CADASTRO_EM_ANDAMENTO, TipoSituacao.DESATIVADO, TipoSituacao.PERDA_EFICACIA));
		}
		
		if(!ValidatorUtil.isEmpty(iesPrincipal)){
			hql.append(" AND progIes.principal = :iesPrincipal ");
		}
		
		hql.append(" ORDER BY upper(p.nome) ");
		
		Query q = getEntityManager().createQuery(hql.toString());			
		q.setParameter("idIES", idIES);
		
		if(!ValidatorUtil.isEmpty(iesPrincipal)){
			q.setParameter("iesPrincipal", iesPrincipal);
		}
		
		List<Programa> resultado = new ArrayList<Programa>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object obj[] :lista){
			int i = 0;
		
			Programa p = new Programa();
		
			p.setId((long) obj[i++]); 
			p.setNome((String) obj[i++]);
			p.setCodigo((String) obj[i++]);			
			p.setCodigoSNPG((String) obj[i++]);
			p.setModalidade((ProgramaModalidade)obj[i++]);
			resultado.add(p);
		}
		
		return resultado;

	}
	
	public List<Programa> findNomeAndIES(String nome, long idIES, Boolean iesPrincipal, boolean somenteAtivos) {
		
		StringBuilder hql = new StringBuilder(	" select distinct p.id, p.nome,p.codigo, p.codigoSNPG, p.modalidade " +
												" from ProgramaInstituicaoEnsino progIes " +
												" inner join progIes.programa p " +
												" inner join progIes.instituicaoEnsino ies " +
												" inner join p.situacaoPrograma situacao " +
												" inner join progIes.periodoAtual periodo " +
												" where (periodo.dataExclusao IS NULL or periodo.dataExclusao > sysdate) " +
												" and ies.id = :idIES " +
												" and ( " +
												"	UPPER(p.codigo) LIKE :nome " +
												"	OR UPPER(p.nome) LIKE :nome " +
												"  )" +
												" and p.codigo is not null ");
		
		if(somenteAtivos){
			hql.append(" AND situacao.tipoSituacao.id NOT IN " + SQLUtil.gerarStringIn(TipoSituacao.CADASTRO_EM_ANDAMENTO, TipoSituacao.DESATIVADO, TipoSituacao.PERDA_EFICACIA));
		}
		
		if(!ValidatorUtil.isEmpty(iesPrincipal)){
			hql.append(" AND progIes.principal = :iesPrincipal ");
		}
		
		hql.append(" ORDER BY upper(p.nome) ");
		
		Query q = getEntityManager().createQuery(hql.toString());			
		q.setParameter("idIES", idIES);
		q.setParameter("nome", "%"+nome.toUpperCase()+"%");
		
		if(!ValidatorUtil.isEmpty(iesPrincipal)){
			q.setParameter("iesPrincipal", iesPrincipal);
		}
		
		List<Programa> resultado = new ArrayList<Programa>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object obj[] :lista){
			int i = 0;
		
			Programa p = new Programa();
		
			p.setId((long) obj[i++]); 
			p.setNome((String) obj[i++]);
			p.setCodigo((String) obj[i++]);			
			p.setCodigoSNPG((String) obj[i++]);
			p.setModalidade((ProgramaModalidade)obj[i++]);
			resultado.add(p);
		}
		
		return resultado;

	}

	public List<Programa> findProgramsByIES(long idIES, Boolean iesPrincipal, boolean somenteAtivos) {	
		
		String sql = (	"    SELECT DISTINCT p.ID_PROGRAMA, p.NM_PROGRAMA, p.CD_PROGRAMA_PPG, p.CD_PROGRAMA_SNPG, p.ID_PROGRAMA_MODALIDADE , pi.NM_PROGRAMA_IDIOMA " + 
				"   FROM ppg_gestao.PROGRAMA_INSTITUICAO_ENSINO progIes " + 
				"   	JOIN ppg_gestao.PROGRAMA_PPG p ON p.ID_PROGRAMA = progIes.ID_PROGRAMA " + 
				"   	LEFT JOIN ppg_gestao.PROGRAMA_IDIOMA pi ON pi.ID_PROGRAMA = p.ID_PROGRAMA " + 
				"   	JOIN corporativo.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = progIes.ID_INSTITUICAO_ENSINO " + 
				"   	JOIN PPG_GESTAO.PROGRAMA_SITUACAO situacao ON situacao.ID_PROGRAMA_SITUACAO = p.ID_PROGRAMA_SITUACAO_ATUAL " + 
				"   	JOIN ppg_gestao.PROGRAMA_IES_PERIODO periodo ON periodo.ID_PROGRAMA_INSTITUICAO_ENSINO = progIes.ID_PROGRAMA_INSTITUICAO_ENSINO " + 
				"   WHERE (periodo.DH_FIM IS NULL or periodo.DH_FIM > sysdate) " + 
				"   	AND ies.ID_INSTITUICAO_ENSINO = :idIES " + 
				"   	AND p.CD_PROGRAMA_PPG is not null " );
		
		if(somenteAtivos){
			sql += (" AND situacao.ID_PROGRAMA_SITUACAO NOT IN " + SQLUtil.gerarStringIn(TipoSituacao.CADASTRO_EM_ANDAMENTO, TipoSituacao.DESATIVADO));
		}
		
		if(!ValidatorUtil.isEmpty(iesPrincipal)){
			sql += (" AND progIes.principal = :iesPrincipal ");
		}
		
		sql += (" ORDER BY upper(p.NM_PROGRAMA) ");
		
		Query q = getEntityManager().createNativeQuery(sql);			
		q.setParameter("idIES", idIES);
		
		if(!ValidatorUtil.isEmpty(iesPrincipal)){
			q.setParameter("iesPrincipal", iesPrincipal);
		}
		
		List<Programa> resultado = new ArrayList<Programa>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object obj[] :lista){
			int i = 0;
			
			Programa p = new Programa();
			
			p.setId(parseLong(obj[i++]));
			p.setNome((String) obj[i++]);
			p.setCodigo((String) obj[i++]);			
			p.setCodigoSNPG((String) obj[i++]);
			p.setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			p.setNomeIngles((String) obj[i++]);
			
			resultado.add(p);
		}
		
		return resultado;
	}
	
	
	
	
	/**
	 * Método que retorna uma lista de {@link Programa} com base na instituição passada como parâmetro
	 * O boolean iesPrincipal indica se a instituição é a instituição principal do programa
	 * @param idIES
	 * @param iesPrincipal
	 * @param somenteAtivos
	 * @return
	 */
	public List<Programa> findByIESESituacao(long idIES, Boolean iesPrincipal, long[] situacoes) {	
		
		StringBuilder hql = new StringBuilder(	" select distinct p.id, p.nome,p.codigo, p.codigoSNPG, p.modalidade " +
												" from ProgramaInstituicaoEnsino progIes " +
												" inner join progIes.programa p " +
												" inner join progIes.instituicaoEnsino ies " +
												" inner join p.situacaoPrograma situacao " +
												" inner join progIes.periodoAtual periodo " +
												" where (periodo.dataExclusao IS NULL or periodo.dataExclusao > sysdate) " +
												" and ies.id = :idIES " +
												" and p.codigo is not null ");
		
		if(ValidatorUtil.isNotEmpty(situacoes)) {
			hql.append(" AND situacao.tipoSituacao.id IN " + SQLUtil.gerarStringIn(situacoes));
		}
		
		if(!ValidatorUtil.isEmpty(iesPrincipal)){
			hql.append(" AND progIes.principal = :iesPrincipal ");
		}
		
		hql.append(" ORDER BY upper(p.nome) ");
		
		Query q = getEntityManager().createQuery(hql.toString());			
		q.setParameter("idIES", idIES);
		
		if(!ValidatorUtil.isEmpty(iesPrincipal)){
			q.setParameter("iesPrincipal", iesPrincipal);
		}
		
		List<Programa> resultado = new ArrayList<Programa>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object obj[] :lista){
			int i = 0;
			
			Programa p = new Programa();
			
			p.setId((long) obj[i++]);
			p.setNome((String) obj[i++]);
			p.setCodigo((String) obj[i++]);			
			p.setCodigoSNPG((String) obj[i++]);
			p.setModalidade((ProgramaModalidade)obj[i++]);
			
			resultado.add(p);
		}
		
		return resultado;

	}
	
	
	/**
	 * Recupera os {@link Programa} de acordo com seu código ou nome
	 * 
	 * @param codigoNome
	 * @return
	 * @throws DAOException 
	 */
	public List<Programa> findCodigoNome(String codigoNome, boolean somenteAtivos) throws DAOException{
		List<Programa> programas = new ArrayList<Programa>();

		String hql = 	" SELECT programa.id, programa.nome, " +
						" programa.codigoSNPG, programa.codigo, programa.dataCadastro " +
						" FROM Programa programa " +
						" JOIN programa.situacaoPrograma situacao " +
						" WHERE ( " +
						"	UPPER(programa.codigo) LIKE :codigoNome " + 
						" 	OR UPPER(programa.nome) LIKE :codigoNome " +
						" ) ";
		
		if(somenteAtivos){
			hql += " AND situacao.tipoSituacao.id NOT IN " + SQLUtil.gerarStringIn(TipoSituacao.CADASTRO_EM_ANDAMENTO, TipoSituacao.DESATIVADO);
		}
		
		hql += " ORDER BY programa.nome, programa.codigo ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("codigoNome", "%"+codigoNome.toUpperCase()+"%");
		
		@SuppressWarnings("unchecked")
		List<Object[]> resultados = q.getResultList();
		for(Object[] obj: resultados){
			int i = 0;
			
			Programa p = new Programa();
			p.setId((Long)obj[i++]);
			p.setNome((String)obj[i++]);
			p.setCodigoSNPG((String)obj[i++]);
			p.setCodigo((String)obj[i++]);
			p.setDataCadastro((Date)obj[i++]);
			
			programas.add(p);
		}
		
		return programas;
	}
	
	/**
	 * Recupera os {@link Programa} de acordo com seu código ou nome
	 * 
	 * @param codigoNome
	 * @return
	 * @throws DAOException 
	 */
	public List<Programa> findCodigoNomeESituacoes(String codigoNome, long[] situacoes) throws DAOException{
		List<Programa> programas = new ArrayList<Programa>();

		String hql = 	" SELECT programa.id, programa.nome, " +
						" programa.codigoSNPG, programa.codigo, programa.dataCadastro " +
						" FROM Programa programa " +
						" JOIN programa.situacaoPrograma situacao " +
						" WHERE ( " +
						"	UPPER(programa.codigo) LIKE :codigoNome " + 
						" 	OR UPPER(programa.nome) LIKE :codigoNome " +
						" ) ";
		
		if(!ValidatorUtil.isEmpty(situacoes)){
			hql += " AND situacao.tipoSituacao.id IN " + SQLUtil.gerarStringIn(situacoes);
		}
		
		hql += " ORDER BY programa.nome, programa.codigo ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("codigoNome", "%"+codigoNome.toUpperCase()+"%");
		
		@SuppressWarnings("unchecked")
		List<Object[]> resultados = q.getResultList();
		for(Object[] obj: resultados){
			int i = 0;
			
			Programa p = new Programa();
			p.setId((Long)obj[i++]);
			p.setNome((String)obj[i++]);
			p.setCodigoSNPG((String)obj[i++]);
			p.setCodigo((String)obj[i++]);
			p.setDataCadastro((Date)obj[i++]);
			
			programas.add(p);
		}
		
		return programas;
	}
	
	/**
	 * Recupera o {@link ProgramaInstituicaoEnsino} de acordo com o código e o id da Instituição
	 * de Ensino
	 * 
	 * @param codigoNome
	 * @param idIes
	 * @return
	 * @throws DAOException
	 */
	public List<ProgramaInstituicaoEnsino> findCodigoNomeIes(String codigoNome, Long idIes) throws DAOException{
		List<ProgramaInstituicaoEnsino> programasIes = new ArrayList<ProgramaInstituicaoEnsino>();

		try{
			String hql = 	" SELECT progIes.id,  programa.id, programa.nome, programa.codigoSNPG, programa.codigo, programa.dataCadastro, progIes.principal " +
							" FROM ProgramaInstituicaoEnsino progIes " +
							" INNER JOIN progIes.programa programa " +
							" INNER JOIN progIes.instituicaoEnsino ies " +
							" INNER JOIN programa.situacaoPrograma situacao " +
							" WHERE ies.id = :idIes AND (UPPER(programa.codigo) LIKE '%" + codigoNome.toUpperCase() +
					"%' OR UPPER(programa.nome) LIKE '%" + codigoNome.toUpperCase() + "%' ) and situacao.tipoSituacao.id NOT IN ("+TipoSituacao.CADASTRO_EM_ANDAMENTO+","+TipoSituacao.DESATIVADO+" )  ";
			
			hql += " order by progIes.principal desc,  programa.nome ";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idIes", idIes);

			@SuppressWarnings("unchecked")
			List<Object[]> resultados = q.getResultList();
	
			
			for(Object[] obj: resultados){
				int i = 0;
				
				ProgramaInstituicaoEnsino pies = new ProgramaInstituicaoEnsino();
				pies.setId((Long)obj[i++]);
				pies.getPrograma().setId((Long)obj[i++]);
				pies.getPrograma().setNome((String)obj[i++]);
				pies.getPrograma().setCodigoSNPG((String)obj[i++]);
				pies.getPrograma().setCodigo((String)obj[i++]);
				pies.getPrograma().setDataCadastro((Date)obj[i++]);
				pies.setPrincipal((Boolean)obj[i++]);
				programasIes.add(pies);
				
			}
		}catch(Exception e){
			e.printStackTrace();
			throw new DAOException(e);
		}
		
		return programasIes;
	}
	
	
	/**
	 * Recupera os {@link Programa} de acordo com seu código, nome ou nível
	 * 
	 * @param codigoNome
	 * @param idGrauAcademico
	 * @return
	 * @throws DAOException
	 */
	public List<Programa> findCodigoNomeGrauAcademico(String codigoNome, long idGrauAcademico) throws DAOException{
		List<Programa> programas = new ArrayList<Programa>();

		try{
			String hql = "SELECT programa.id, programa.nome, programa.codigoSNPG, programa.codigo, programa.dataCadastro " +
					"FROM Programa programa " +
					"JOIN programa.cursos curso " +
					"WHERE (UPPER(programa.codigo) LIKE '%" + codigoNome.toUpperCase() +
					"%' OR UPPER(programa.nome) LIKE '%" + codigoNome.toUpperCase() + "%') " +
					"AND curso.grauAcademico.id = :idGrauAcademico ";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idGrauAcademico", idGrauAcademico);
			
			@SuppressWarnings("unchecked")
			List<Object[]> resultados = q.getResultList();
			
			for(Object[] obj: resultados){
				int i = 0;
				
				Programa p = new Programa();
				p.setId((Long)obj[i++]);
				p.setNome((String)obj[i++]);
				p.setCodigoSNPG((String)obj[i++]);
				p.setCodigo((String)obj[i++]);
				p.setDataCadastro((Date)obj[i++]);
				
				programas.add(p);
			}
		}catch(Exception e){
			e.printStackTrace();
			throw new DAOException(e);
		}
		
		return programas;
	}
	
	/**
	 * Recupera os {@link Programa} de acordo com seu código ou nome e área de avaliação
	 * 
	 * @param codigoNome
	 * @return
	 * @throws DAOException 
	 */
	public List<Programa> findCodigoNomeAreaAvaliacao(String codigoNome, List<Long> areasAvaliacao) throws DAOException{
		List<Programa> programas = new ArrayList<Programa>();

		String hql = 	" SELECT programa.id, programa.nome, " +
						" programa.codigoSNPG, programa.codigo, programa.dataCadastro " +
						" FROM Programa programa " +
						" JOIN programa.situacaoPrograma situacao " +
						" JOIN programa.areaConhecimento areaCon " +
						" WHERE ( " +
						"	UPPER(programa.codigo) LIKE :codigoNome " + 
						" 	OR UPPER(programa.nome) LIKE :codigoNome " +
						" ) " +
						" AND " + SQLUtil.gerarStringIn("areaCon.areaAvaliacao.id", areasAvaliacao);
				
		hql += " ORDER BY programa.nome, programa.codigo ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("codigoNome", "%"+codigoNome.toUpperCase()+"%");
		
		@SuppressWarnings("unchecked")
		List<Object[]> resultados = q.getResultList();
		for(Object[] obj: resultados){
			int i = 0;
			
			Programa p = new Programa();
			p.setId((Long)obj[i++]);
			p.setNome((String)obj[i++]);
			p.setCodigoSNPG((String)obj[i++]);
			p.setCodigo((String)obj[i++]);
			p.setDataCadastro((Date)obj[i++]);
			
			programas.add(p);
		}
		
		return programas;
	}
	
	/**
	 * Método que retorna o detalhamento de {@link Programa}
	 * 
	 * @param idPrograma
	 * @return
	 */
	public Programa findDetalhamentoById(long idPrograma){
		
		String sql = 	" SELECT programa.id_programa, programa.nm_programa, " +
						" programa.cd_programa_ppg, prog_idioma.NM_PROGRAMA_IDIOMA, "+
						" tscp.ID_TP_SITUACAO_CURSO_PROGRAMA, tscp.nm_tipo_situacao, "+
						" area_conhecimento.nm_area_conhecimento, area_conhecimento.cd_area_conhecimento, "+
						" area_avaliacao.nm_area_avaliacao, programa.DS_OBSERVACAO, " +
						" modalidade.id_modalidade_ensino, modalidade.nm_modalidade_ensino " +
						
						" FROM ppg_gestao.programa_ppg programa "+
						
						//Situação e Regime Letivo
						" JOIN ppg_gestao.programa_situacao situacao ON situacao.id_programa_situacao = programa.ID_PROGRAMA_SITUACAO_ATUAL"+
						" JOIN ppg_gestao.tp_situacao_curso_programa tscp ON tscp.id_tp_situacao_curso_programa = situacao.ID_TP_SITUACAO_PROGRAMA"+
						
						//Áreas
						" JOIN corporativo.area_conhecimento area_conhecimento ON area_conhecimento.id_area_conhecimento = programa.ID_AREA_CONHECIMENTO_ATUAL"+
						" JOIN corporativo.area_avaliacao area_Avaliacao ON area_Avaliacao.id_area_avaliacao = area_conhecimento.id_area_avaliacao " +
						
						//Modalidade de Ensino
						" JOIN corporativo.modalidade_ensino modalidade ON modalidade.id_modalidade_ensino = programa.id_modalidade_ensino " +
						
						" LEFT JOIN ppg_gestao.PROGRAMA_IDIOMA prog_idioma ON (prog_idioma.id_programa = programa.id_programa AND prog_idioma.id_idioma = :ingles ) " +
						" WHERE programa.id_programa = :idPrograma ";
		
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ingles", Idioma.ID_INGLES);
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		for(Object[] obj: result){
			
			int i = 0;
			
			Programa programa = new Programa();
			programa.setSituacaoPrograma(new SituacaoPrograma());
			programa.getSituacaoPrograma().setTipoSituacao(new TipoSituacao());
			programa.setAreaConhecimento(new AreaConhecimento());
			programa.getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());
			
			programa.setId(((BigDecimal)obj[i++]).longValue());
			programa.setNome((String)obj[i++]);
			programa.setCodigo((String)obj[i++]);
			programa.setNomeIngles((String)obj[i++]);
			programa.getSituacaoPrograma().getTipoSituacao().setId(parseLong(obj[i++]));
			programa.getSituacaoPrograma().getTipoSituacao().setDenominacao((String) obj[i++]);
			
			programa.getAreaConhecimento().setNome((String)obj[i++]);
			programa.getAreaConhecimento().setCodigo((String)obj[i++]);
			programa.getAreaConhecimento().getAreaAvaliacao().setNome((String)obj[i++]);
			
			programa.setObservacoes(parseString(obj[i++]));
			
			programa.setModalidadeEnsino(new ModalidadeEnsino(parseLong(obj[i++])));
			programa.getModalidadeEnsino().setNome(parseString(obj[i++]));
			
			return programa;
		}
		
		return null;
	}
	
	/**
	 * Responsável por recuperar a {@link Date} mais antiga de acordo com o código do
	 * Programa e nível
	 * 
	 * @param idsPrograma
	 * @param idGrauAcademico
	 * @return
	 */
	public Date findDataInicioMaisAntigoByCodigoProgramas(Collection<Long> idsPrograma, Long idGrauAcademico){
		try{

			String sql = " SELECT curso.DT_FUNCIONAMENTO_PREVISTA " +
						" FROM ppg_gestao.programa_ppg programa " +
						" JOIN curso.curso_ppg curso ON curso.id_programa = programa.id_programa " +
						" WHERE "+SQLUtil.gerarStringIn("programa.id_programa", idsPrograma) +
						" AND curso.id_grau_academico = :idGrauAcademico " +
						" ORDER BY curso.DT_FUNCIONAMENTO_PREVISTA ASC ";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idGrauAcademico", idGrauAcademico);
			q.setMaxResults(1);
			return (Date) q.getSingleResult();
		
		}catch(NoResultException nre){
			return null;
		}
	}
	
	public Programa findNomePrograma(long idPrograma){
		String sql = 	" SELECT programa.ID_PROGRAMA, programa.NM_PROGRAMA, programa.CD_PROGRAMA_PPG " +
						" FROM ppg_gestao.PROGRAMA_PPG programa " +
						" WHERE programa.ID_PROGRAMA = :idPrograma";
	
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		
		Programa programa = new Programa();

		@SuppressWarnings("unchecked")
		List<Object[]> resultados = q.getResultList();
		
		for (Object[] obj : resultados) {
			int i = 0;

			programa.setId(((BigDecimal)obj[i++]).longValue());
			programa.setNome((String)obj[i++]);
			programa.setCodigo((String)obj[i++]);
		}		
		return programa;			
	}
	
	/**
	 * Método responsável por retornar o total de alunos com situação curso
	 * 
	 * @param idsDiscenteSituacao
	 * @param ano
	 * @param anosNaoCorrente
	 * @param anosFuturos
	 * @param idCurso
	 * @return
	 */
	public HashMap<Long, Integer> getTotalAlunosSituacaoCurso(Collection<Long> idsDiscenteSituacao, int ano, long idCurso) {
		
		String sql = "SELECT dsc_ano.id_tp_discente_situacao, COUNT(DISTINCT(discente.id_discente)) " +
					 "FROM ppg_online.discente discente " +
				
					//Situação do discente no ANO
					" JOIN ppg_online.discente_situacao_curso dsc_ano ON dsc_ano.id_discente = discente.id_discente " +
					" JOIN ppg_online.tp_situacao_discente sit_discente_ano ON dsc_ano.id_tp_discente_situacao = sit_discente_ano.id_tp_discente_situacao " +
					 
					 //Relacionamento
					 " JOIN ppg_online.discente_ies dis_ies ON dis_ies.id_discente = discente.id_discente " +
					 " JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = dis_ies.id_relacionamento " +
					 " JOIN corporativo.relacionamento_ocorrencia rel_ocorrencia ON rel_ocorrencia.id_relacionamento = rel_pessoa.id_relacionamento " +

					 //Situação atual do discente
					 " JOIN ppg_online.discente_situacao_curso sit_curso ON discente.id_discente_sit_curso_atual = sit_curso.id_discente_situacao_curso " +
					 " JOIN ppg_online.tp_situacao_discente sit_discente ON sit_curso.id_tp_discente_situacao = sit_discente.id_tp_discente_situacao " +
					 
					 " WHERE discente.id_curso = :idCurso " +
					 " AND rel_ocorrencia.dt_fim_relacionamento IS NULL " +
					 " AND discente.dh_exclusao IS NULL " +
					 " AND discente.id_grau_academico <> :idGrauAcademico "+
					 " AND " + SQLUtil.gerarStringIn("dsc_ano.id_tp_discente_situacao", idsDiscenteSituacao) +
					 " AND EXTRACT(YEAR FROM dsc_ano.dt_situacao) = :ano " + 
					 DiscenteDao.FILTRO_SITUACAO_ANO + 
					 DiscenteDao.FILTRO_SITUACAO_ANO_IES + 
					 " GROUP BY dsc_ano.id_tp_discente_situacao ";
	
		Query q = getEntityManager().createNativeQuery(sql);
	
		q.setParameter("ano", ano);
		q.setParameter("idCurso", idCurso);
		q.setParameter("idGrauAcademico", GrauAcademico.BACHARELADO);
		
		HashMap<Long, Integer> mapa = new HashMap<Long, Integer>();
		
		@SuppressWarnings("unchecked")
		List<Object[]>resultados = q.getResultList();
		
		for(Object[] obj: resultados){
			int i = 0;
			
			Long idDiscenteSituacao = ((BigDecimal)obj[i++]).longValue();
			Integer qtDiscente = ((BigDecimal)obj[i++]).intValue();
			
			mapa.put(idDiscenteSituacao, qtDiscente);
		}
		
		return mapa;
	}
	
	
	/**
	 * Método responsável por verificar se o programa é em rede
	 * 
	 * @param idPrograma
	 * @return
	 */
	public boolean isProgramaEmAssociacao(long idPrograma){
		try {
			String sql = " SELECT COUNT(pies.ID_PROGRAMA_INSTITUICAO_ENSINO) " +
						 " FROM ppg_gestao.programa_instituicao_ensino pies " +
						 " JOIN ppg_gestao.programa_ies_periodo periodo on periodo.id_programa_ies_periodo = pies.id_programa_ies_periodo " +
						 " WHERE pies.ID_PROGRAMA = :idPrograma " +
						 " AND periodo.dh_inicio <= sysdate " +
						 " AND (periodo.DH_FIM IS NULL or periodo.DH_FIM > sysdate ) ";
			
			
			Query q = getEntityManager().createNativeQuery(sql);
			
			q.setParameter("idPrograma", idPrograma);
			
			int num =  ((BigDecimal) q.getSingleResult()).intValue();
			
			return num>1;
		} catch (NoResultException e){
			e.printStackTrace();
			return false;
		}
	}
	
	/**
	 * Método que dada uma lista de ids de programas, retorna uma lista contendo os ids apenas
	 * dos programas em rede
	 * 
	 * @return
	 */
	public List<Long> findProgramasRedeByProgramas(List<Programa> idsProgramas){
		
		String sql = " SELECT pies.ID_PROGRAMA, pies.ID_INSTITUICAO_ENSINO " +
					 " FROM ppg_gestao.programa_instituicao_ensino pies " +
					 " JOIN ppg_gestao.programa_ies_periodo periodo on periodo.id_programa_ies_periodo = pies.id_programa_ies_periodo " +
					 " WHERE " + SQLUtil.gerarStringInPersistDB("pies.ID_PROGRAMA", idsProgramas) +
					 " AND (periodo.DH_FIM IS NULL or periodo.DH_FIM > sysdate) ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		List<Long> programas = new ArrayList<Long>();
		List<Long> programasEmRede = new ArrayList<Long>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> resultados = q.getResultList();
		
		for (Object[] obj : resultados){
			int i = 0;
			long id = ((BigDecimal)obj[i++]).longValue();
			if (programas.contains(id)){
				if (!programasEmRede.contains(id)){
					programasEmRede.add(id);
				}
			} else {
				programas.add(id);
			}
		}
		
		return programasEmRede;
	}
	
	/**
	 * Retorna os programas e suas respectivas IES
	 * @param idIesPrincipal
	 * @param idIesAssociada
	 * @param idPrograma
	 * @param nomeCoordenador
	 * @param idArea
	 * @param anoInicio
	 * @param programaEmFuncionamento
	 * @param isXls 
	 * @return
	 */
	@SuppressWarnings("unused")
	public HashMap<Programa, List<ProgramaInstituicaoEnsino>> findProgramaProgramaInstituicaoEnsino (long idIesPrincipal, long idIesAssociada, long idPrograma, String nomeCoordenador, long idArea, int anoInicio, boolean programaEmFuncionamento, boolean programaMulticampi, boolean isXls){
		
		String sql= " SELECT DISTINCT programa.ID_PROGRAMA, programa.NM_PROGRAMA, " +
					" programa.CD_PROGRAMA_PPG, " +
					" ( " +
					"	SELECT MIN(c.DT_FUNCIONAMENTO_PREVISTA) " +
					"	FROM curso.curso_ppg c " +
					"	WHERE c.id_programa = programa.id_programa " +
					" ) as dt_inicio_funcionamento, " +
					" associado.nm_associado, " +
					" associado.correio, "+
					" sit.ID_TP_SITUACAO_PROGRAMA, " +
					" tpSit.NM_TIPO_SITUACAO, " +
					" areaconhecimento.id_area_conhecimento, " +
					" areaAvaliacao.id_area_avaliacao, areaAvaliacao.nm_area_avaliacao, " +
					" pies.ID_PROGRAMA_INSTITUICAO_ENSINO, pies.IN_IES_PRINCIPAL, " +
					" pessoaIes.id_pessoa AS idPessoasIes, pessoaIes.nm_pessoa AS nomePessoaIes, ies.sg_instituicao_ensino AS sgIes, " +
					" ies.cd_instituicao_capes, " +
					" tpIes.ds_tipo_instituicao, " +
			        " pies.ID_PROGRAMA_IES_PERIODO, periodo.DH_INICIO, periodo.DH_FIM, " +
					" modalidadeEnsino.id_modalidade_ensino, " + 
					" modalidadeEnsino.nm_modalidade_ensino, " + 
					//Novo campo nota
					" ppg_gestao.FC_PROGRAMA_CONCEITO(programa.id_programa, :anoNota) NOTA_PROGRAMA, "+
					// Novos campos nivel
					" (SELECT LISTAGG(grau.nm_grau_academico, ' | ')   " + 
							"    		WITHIN GROUP (ORDER BY grau.nm_grau_academico) AS grau  " + 
							"    		FROM curso.curso_ppg c1  " + 
							"    		JOIN corporativo.grau_academico grau ON c1.id_grau_academico = grau.id_grau_academico  " + 
							"    		WHERE c1.id_programa = programa.id_programa  " + 
							"		) AS NM_GRAU_PROGRAMA, " +
					//
					" modalidade.ID_PROGRAMA_MODALIDADE, " +
					" modalidade.NM_PROGRAMA_MODALIDADE," +
					
					" municipio.id_municipio, " + 
					" municipio.nm_municipio, " + 
					" uf.id_uf, " + 
					" uf.nm_uf, " +
					" uf.sg_uf, " +
					" programa.in_multicamp "+
		           	" FROM ppg_gestao.PROGRAMA_PPG programa " +
		           	" JOIN corporativo.modalidade_ensino             modalidadeEnsino ON modalidadeEnsino.id_modalidade_ensino = programa.id_modalidade_ensino " +
		           	" JOIN PPG_GESTAO.programa_modalidade            modalidade ON modalidade.id_programa_modalidade = programa.id_programa_modalidade " +
		           	
		           	//Ies
		           	" JOIN ppg_gestao.programa_instituicao_ensino pies ON pies.ID_PROGRAMA = programa.id_programa " +
		           	" JOIN CORPORATIVO.CORREIO_ELETRONICO ce ON ce.ID_CORREIO_ELETRONICO = pies.ID_CORREIO_ELETRONICO " +
		           	" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = pies.ID_INSTITUICAO_ENSINO " +
		           	" JOIN corporativo.tipo_instituicao tpIes ON tpIes.id_tipo_instituicao = ies.id_tipo_instituicao " +
		           	" JOIN corporativo.pessoa pessoaIes ON pessoaIes.id_pessoa = ies.id_instituicao_ensino " +
		           	
		           	" JOIN corporativo.endereco_fisico endereco ON endereco.id_endereco_fisico = pies.id_endereco_fisico   " + 
		           	" JOIN corporativo.municipio municipio ON municipio.id_municipio = endereco.id_municipio   " + 
		           	" JOIN corporativo.uf uf ON uf.id_uf = municipio.id_uf   " +
		           
		     		//Área de avaliação
		      		" JOIN corporativo.area_conhecimento areaConhecimento ON areaConhecimento.id_area_conhecimento = programa.ID_AREA_CONHECIMENTO_ATUAL " + 
		      		" JOIN corporativo.area_avaliacao areaAvaliacao ON areaAvaliacao.id_area_avaliacao = areaConhecimento.id_area_avaliacao " + 
		      		
		      		//Situação do Programa
		      		" JOIN PPG_GESTAO.PROGRAMA_SITUACAO sit ON programa.ID_PROGRAMA_SITUACAO_ATUAL = sit.ID_PROGRAMA_SITUACAO " +
		      		" JOIN ppg_gestao.TP_SITUACAO_CURSO_PROGRAMA tpSit ON sit.ID_TP_SITUACAO_PROGRAMA = tpSit.ID_TP_SITUACAO_CURSO_PROGRAMA " +
		      		" JOIN ppg_gestao.programa_ies_periodo periodo on periodo.id_programa_ies_periodo = pies.id_programa_ies_periodo " +
		      		
		      		//coordenadores 
		      		" LEFT JOIN ( " + 
		      		"    SELECT superAssoc.id_pessoa as id_ies,  " + 
		      		"    pessCoordAssoc.nm_pessoa as nm_associado, " +
		      		"    email.DS_CORREIO_ELETRONICO as correio, "+
		      		"    coordAssoc.id_programa_snpg  " + 
		      		" FROM corporativo.relacionamento_programa_ies coordAssoc " + 
		      		" JOIN corporativo.relacionamento_pessoa    relAssoc ON relAssoc.id_relacionamento = coordAssoc.id_relacionamento " + 
		      		" JOIN corporativo.papel_pessoa             subAssoc  ON subAssoc.id_papel_pessoa = relAssoc.id_sub_papel " + 
		      		" JOIN corporativo.papel_pessoa             superAssoc  ON  superAssoc.id_papel_pessoa  = relAssoc.id_super_papel " + 
		      		" JOIN corporativo.pessoa                   pessCoordAssoc ON pessCoordAssoc.id_pessoa = subAssoc.id_pessoa " + 
		      		" JOIN CORPORATIVO.CORREIO_ELETRONICO 		email ON email.ID_PESSOA = pessCoordAssoc.ID_PESSOA AND email.IN_PRINCIPAL_FINALIDADE = :finalidade " +
		      		" WHERE ( coordAssoc.dt_fim_vigencia IS NULL  " + 
		      		"    OR trunc(coordAssoc.dt_fim_vigencia) >= trunc(sysdate) )  " + 
		      		" ) associado ON associado.id_programa_snpg = programa.id_programa  " + 
		      		" AND associado.id_ies = ies.id_instituicao_ensino" +
		      		" WHERE 1=1 "+
		      		" AND programa.id_programa IN ( " +
		      		"	SELECT DISTINCT rede.ID_PROGRAMA as id_programa_rede " +
		      		" 	FROM PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO rede " +
		      		" 	JOIN ppg_gestao.programa_ies_periodo ppg_ies_periodo on ppg_ies_periodo.id_programa_ies_periodo = rede.id_programa_ies_periodo " +
		      		" 	WHERE (ppg_ies_periodo.DH_FIM IS NULL or ppg_ies_periodo.DH_FIM > sysdate) " +
		      		" 	GROUP BY rede.id_programa " +
		      		"	HAVING COUNT(rede.ID_PROGRAMA_INSTITUICAO_ENSINO) > 1 " +
		      		" ) ";					   
					   
		if(idIesPrincipal > 0){
			sql += 	" AND pies.id_programa IN ( " +
					" 	SELECT p.id_programa " +
					"	FROM ppg_gestao.programa_instituicao_ensino p " +
					"	JOIN ppg_gestao.programa_ies_periodo ppg_ies_periodo on ppg_ies_periodo.id_programa_ies_periodo = p.id_programa_ies_periodo " +
					"	WHERE p.IN_IES_PRINCIPAL = 1 " +
					"	AND p.id_instituicao_ensino = :idIesPrincipal " +
					"	AND (ppg_ies_periodo.DH_FIM IS NULL or ppg_ies_periodo.DH_FIM > sysdate) " +
					" ) ";
		}
		
		if(idIesAssociada > 0){
			sql += 	" AND pies.id_programa IN ( " +
					" 	SELECT p.id_programa " +
					"	FROM ppg_gestao.programa_instituicao_ensino p " +
					"	JOIN ppg_gestao.programa_ies_periodo ppg_ies_periodo on ppg_ies_periodo.id_programa_ies_periodo = p.id_programa_ies_periodo " +
					"	WHERE p.IN_IES_PRINCIPAL = 0 " +
					"	AND p.id_instituicao_ensino = :idIesAssociada " +
					"	AND (ppg_ies_periodo.DH_FIM IS NULL or ppg_ies_periodo.DH_FIM > sysdate) " +
					" ) ";
		}
		
		if(anoInicio > 0){
			sql += 	" AND :anoInicio = ( " +
					"	SELECT EXTRACT(YEAR FROM MIN(c.DT_FUNCIONAMENTO_PREVISTA)) " +
					"	FROM curso.curso_ppg c " +
					"	WHERE c.id_programa = programa.id_programa " +
					" ) ";
		}
		
		if(isNotEmpty(nomeCoordenador)){
			sql += 	" AND ( " +
					"	SELECT UPPER(MAX(pess_coord.nm_pessoa)) " +
					"	FROM corporativo.relacionamento_programa_ies coord " +
					"	JOIN corporativo.relacionamento_pessoa relCoord ON relCoord.id_relacionamento = coord.id_relacionamento " +
					"	JOIN corporativo.papel_pessoa sub ON sub.id_papel_pessoa = relCoord.id_sub_papel " +
					"	JOIN corporativo.papel_pessoa super ON super.id_papel_pessoa = relCoord.id_super_papel " +
					"	JOIN corporativo.pessoa pess_coord ON pess_coord.id_pessoa = sub.id_pessoa " +
					"	WHERE coord.id_programa_snpg = programa.id_programa " +
					"	AND super.id_pessoa = pies.ID_INSTITUICAO_ENSINO " +
					"	AND pies.IN_IES_PRINCIPAL = 1 " +
					"	AND ( " +
					" 		coord.DT_FIM_VIGENCIA is null " +  
					" 		OR TRUNC(coord.dt_fim_vigencia) >= TRUNC(sysdate) " +
					" 	) " +
					" ) LIKE :nomeCoordenador " ;
		}
		
		if(idPrograma > 0)
			sql += " AND programa.id_programa = :idPrograma ";
		
		if(programaMulticampi)
			sql += " AND programa.in_multicamp = :multiCampi ";		
		
		if(idArea > 0)
			sql += " AND areaAvaliacao.id_area_avaliacao = :idArea ";
		
		if(programaEmFuncionamento)
			sql += " AND tpSit.ID_TP_SITUACAO_CURSO_PROGRAMA = :tipoSituacao ";		

		

		sql +=" ORDER BY pies.IN_IES_PRINCIPAL DESC, programa.NM_PROGRAMA, pessoaIes.nm_pessoa ";

		Query q = getEntityManager().createNativeQuery(sql);
		
		if(idIesPrincipal > 0)
			q.setParameter("idIesPrincipal", idIesPrincipal);
		
		if(idIesAssociada > 0)
			q.setParameter("idIesAssociada", idIesAssociada);
		
		if(idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		
		if(isNotEmpty(nomeCoordenador))
			q.setParameter("nomeCoordenador", "%"+nomeCoordenador.toUpperCase()+"%");
		
		if(idArea > 0)
			q.setParameter("idArea", idArea);
		
		if(anoInicio > 0)
			q.setParameter("anoInicio", anoInicio);
		
		if(programaEmFuncionamento)
			q.setParameter("tipoSituacao", TipoSituacao.EM_FUNCIONAMENTO);
		
		if(programaMulticampi) {
			int isMultiCampi = programaMulticampi == true ? 1 :0;
			q.setParameter("multiCampi", isMultiCampi);
		}
		
		int anoNota = CalendarUtil.getAnoAtual();
		
		q.setParameter("anoNota",anoNota);
		q.setParameter("finalidade", new Character('S'));
		
		HashMap<Programa, List<ProgramaInstituicaoEnsino>> mapa = new HashMap<Programa, List<ProgramaInstituicaoEnsino>>();

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj : lista){
			int i = 0;
			
			Programa p = new Programa();
			p.setAreaConhecimento(new AreaConhecimento());
			p.setCoordenadorPrograma(new CoordenadorPrograma());
			p.setSituacaoPrograma(new SituacaoPrograma());
			
			p.setId(parseLong(obj[i++]));
			p.setNome(parseString(obj[i++]));
			p.setCodigo(parseString(obj[i++]));
			p.setDataInicioFuncionamento(parseDate(obj[i++]));
			p.getCoordenadorPrograma().setNome(parseString(obj[i++]));
			
			String correioEletronico = parseString(obj[i++]);
			p.setCorreioEletronico(correioEletronico);
			
			p.getSituacaoPrograma().setTipoSituacao(new TipoSituacao(parseLong(obj[i++])));
			p.getSituacaoPrograma().getTipoSituacao().setDenominacao(parseString(obj[i++]));
			
			p.getAreaConhecimento().setId(parseLong(obj[i++]));
			p.getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++])));
			p.getAreaConhecimento().getAreaAvaliacao().setNome(parseString(obj[i++]));
			
			ProgramaInstituicaoEnsino progIes = new ProgramaInstituicaoEnsino(parseLong(obj[i++]));
			progIes.setPrincipal(parseBoolean(obj[i++]));
			progIes.setInstituicaoEnsino(new InstituicaoEnsino(parseLong(obj[i++])));
			progIes.getInstituicaoEnsino().setNmPessoa(parseString(obj[i++]));
			progIes.getInstituicaoEnsino().setSgInstituicaoEnsino(parseString(obj[i++]));
			progIes.getInstituicaoEnsino().setCdInstituicaoEnsino(parseString(obj[i++]));
			progIes.getInstituicaoEnsino().setTipoInstituicao(new TipoInstituicao());
			progIes.getInstituicaoEnsino().getTipoInstituicao().setDescricao(parseString(obj[i++]));
			progIes.setPeriodoAtual(new ProgramaIesPeriodo()); 
			progIes.getPeriodoAtual().setId(parseLong(obj[i++]));
			progIes.getPeriodoAtual().setDataInclusao(parseDate(obj[i++]));
			progIes.getPeriodoAtual().setDataExclusao(parseDate(obj[i++]));
			
			p.setModalidadeEnsino(new ModalidadeEnsino(parseLong(obj[i++])));
			p.getModalidadeEnsino().setNome(parseString(obj[i++]));
			p.setNotaPrograma(parseString(obj[i++]));
			p.setNivelPrograma(parseString(obj[i++]));
			
			p.setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			p.getModalidade().setNome(parseString(obj[i++]));
			
			progIes.getInstituicaoEnsino().setEnderecoFisico(new EnderecoFisico());
			progIes.getInstituicaoEnsino().getEnderecoFisico().setMunicipio(new Municipio(parseLong(obj[i++])));
			progIes.getInstituicaoEnsino().getEnderecoFisico().getMunicipio().setNmMunicipio(parseString(obj[i++]));
			progIes.getInstituicaoEnsino().getEnderecoFisico().getMunicipio().setUf(new Uf());
			progIes.getInstituicaoEnsino().getEnderecoFisico().getMunicipio().getUf().setId(parseLong(obj[i++]));
			progIes.getInstituicaoEnsino().getEnderecoFisico().getMunicipio().getUf().setNmUf(parseString(obj[i++]));
			progIes.getInstituicaoEnsino().getEnderecoFisico().getMunicipio().getUf().setSgUf(parseString(obj[i++]));
			
			int isMultiCamp =parseInteger(obj[i++]); 
			p.setMulticamp(isMultiCamp == 1 ? true: false );
			
			
			
			progIes.setCoordenadorPrograma(p.getCoordenadorPrograma());
			CorreioEletronico correio = new CorreioEletronico();
			correio.setDsCorreioEletronico(p.getCorreioEletronico());
			progIes.setCorreioEletronico(correio);
			
			if (progIes.getPrincipal()) {
				p.setIesPrincipal(progIes.getInstituicaoEnsino());
				p.setProgramasInstituicaoEnsino(new ArrayList<ProgramaInstituicaoEnsino>());
				p.getProgramasInstituicaoEnsino().add(progIes);
			}
			
			if (!mapa.containsKey(p))
				mapa.put(p, new ArrayList<ProgramaInstituicaoEnsino>());
			
			if(isXls) {
				if(!mapa.get(p).contains(progIes))
					mapa.get(p).add(progIes);
			} else {
				if(!mapa.get(p).contains(progIes) && !progIes.getPrincipal())
					mapa.get(p).add(progIes);
			}
		}
		
		return mapa;
	}
	
	/**
	 * Método responsável por retornar todos os {@link Programa}
	 * 
	 * @return
	 */
	public List<Programa> findAllProgramas(){
		String sql = " SELECT p.id_programa, p.nm_programa, p.cd_programa_snpg, p.cd_programa_ppg " +
					 " FROM ppg_gestao.programa_ppg p ";
		Query q = getEntityManager().createNativeQuery(sql);
		
		List<Programa> programas = new ArrayList<Programa>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		for(Object[] obj: result){
			int i = 0;
			
			Programa p = new Programa();
			Long idPrograma = ((BigDecimal)obj[i++]).longValue();
			String nmPrograma = (String)obj[i++];
			String cdProgramaSnpg = (String)obj[i++];
			String cdProgramaPpg = (String) obj[i++];
			
			p.setId(idPrograma);
			p.setNome(nmPrograma);
			p.setCodigoSNPG(cdProgramaSnpg);
			p.setCodigo(cdProgramaPpg);
			
			programas.add(p);
		}
		if(!ValidatorUtil.isEmpty(programas))
			return programas;
		return null;
	}
	
	/**
	 * Método responsável pela geração de relatório para o envio em Pendência
	 * @param idCalendario
	 * @param idClientelaDetalhe
	 * @param idIes
	 * @return
	 */
	public Map<ClientelaDetalhePeriodo, Map<InstituicaoEnsino, ArrayList<Programa>>> gerarRelatorioEnvioPendencia(long idCalendario, long idClientelaDetalhe, long idIes){
		
		String sql = 	" SELECT DISTINCT p.ID_PROGRAMA, p.NM_PROGRAMA, p.CD_PROGRAMA_PPG, " +
						" clientela.id_clientela_detalhe_periodo, clientela.nm_clientela, " +
						" ies.id_instituicao_ensino, iesPessoa.nm_pessoa as iesNomePessoa, ies.sg_instituicao_ensino, " +
						" coord.nm_pessoa as coordNomePessoa, modalidade.ID_PROGRAMA_MODALIDADE, modalidade.NM_PROGRAMA_MODALIDADE " +
						
						//Programa, Modalidade e Clientela
						" FROM ppg_gestao.PROGRAMA_PPG p" +
						" JOIN PPG_GESTAO.programa_modalidade modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = p.id_programa_modalidade " +
						" JOIN ppg_gestao.clientela_programa cp ON cp.id_programa = p.id_programa" +
						" JOIN ppg_gestao.clientela_detalhe_periodo clientela ON clientela.id_clientela_detalhe_periodo = cp.id_clientela_detalhe_periodo " +
						
						//Calendário
						" JOIN ppg_gestao.calendario_evento calEvento ON calEvento.id_calendario_evento = clientela.id_calendario_evento " +
						
						//Intituição de Ensino
						" JOIN ppg_gestao.programa_instituicao_ensino progIes ON progIes.ID_PROGRAMA = p.ID_PROGRAMA " +
						" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = progIes.id_instituicao_ensino " +
						" JOIN corporativo.pessoa iesPessoa ON iesPessoa.id_pessoa = ies.id_instituicao_ensino " +
						
						//Coordenador do programa
						" LEFT JOIN corporativo.relacionamento_programa_ies relProIes ON ( " +
						"	relProIes.id_programa_snpg = p.id_programa " +
						" 	AND (" +
						"		( " +
						"			relProIes.dt_fim_vigencia IS NULL " +
						"			OR relProIes.dt_fim_vigencia >= sysdate " +
						"		) " +
						"		AND relProIes.dt_inicio_vigencia <= sysdate " +
						"	) " +
						" ) " +
						" LEFT JOIN corporativo.relacionamento_pessoa relPessoa ON relPessoa.id_relacionamento = relProIes.id_relacionamento " +
						" LEFT JOIN corporativo.papel_pessoa papelPessoa ON papelPessoa.id_papel_pessoa = relPessoa.id_sub_papel " +
						" LEFT JOIN corporativo.pessoa coord ON coord.id_pessoa = papelPessoa.id_pessoa " +
						
						" WHERE calEvento.id_calendario_evento = :idCalendario " +
						" AND clientela.dh_exclusao IS NULL " +
						" AND progIes.IN_IES_PRINCIPAL = :principal " +
						" AND NOT EXISTS ( " +
						" 	SELECT 1 " +
						"	FROM PPG_COLETA.ADD_FOTO_PROGRAMA addPrograma " +
						"	WHERE addPrograma.ID_CALENDARIO_EVENTO = calEvento.ID_CALENDARIO_EVENTO " +
						"	AND addPrograma.id_programa = p.id_programa " +
						"	AND addPrograma.id_clientela_detalhe_periodo = clientela.id_clientela_detalhe_periodo " +
						" ) ";
		
		if(idClientelaDetalhe > 0){
			sql += " AND clientela.id_clientela_detalhe_periodo = :idClientelaDetalhe ";
		}
		if(idIes > 0){
			sql += " AND ies.id_instituicao_ensino = :idIes ";
		}
		
		sql += " ORDER BY clientela.nm_clientela, iesPessoa.nm_pessoa, p.NM_PROGRAMA, p.CD_PROGRAMA_PPG ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idCalendario", idCalendario);
		q.setParameter("principal", true);
		
		if(idClientelaDetalhe > 0){
			q.setParameter("idClientelaDetalhe", idClientelaDetalhe);
		}
		if(idIes > 0){
			q.setParameter("idIes", idIes);
		}
		
		Map<ClientelaDetalhePeriodo, Map<InstituicaoEnsino, ArrayList<Programa>>> mapa = new LinkedHashMap<>();

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			Programa p = new Programa();
			p.setId(((BigDecimal)obj[i++]).longValue());
			p.setNome((String)obj[i++]);
			p.setCodigo((String)obj[i++]);
			
			ClientelaDetalhePeriodo cdp = new ClientelaDetalhePeriodo();
			cdp.setId(((BigDecimal)obj[i++]).longValue());
			cdp.setDenominacao((String)obj[i++]);
			
			InstituicaoEnsino ies = new InstituicaoEnsino();
			ies.setId(((BigDecimal)obj[i++]).longValue());
			ies.setNmPessoa((String)obj[i++]);
			ies.setSgInstituicaoEnsino((String)obj[i++]);
			
			CoordenadorPrograma cp = new CoordenadorPrograma();
			cp.setRelacionamento(new RelacionamentoPessoa());
			cp.getRelacionamento().setSubPapel(new PapelPessoa());
			cp.getRelacionamento().getSubPapel().setPessoa(new PessoaFisica());
			cp.getRelacionamento().getSubPapel().getPessoa().setNmPessoa((String)obj[i++]);;
			
			ProgramaModalidade pm = new ProgramaModalidade();
			pm.setId(((BigDecimal)obj[i++]).longValue());
			pm.setNome((String)obj[i++]);
			
			p.setModalidade(pm);
			p.setCoordenadorPrograma(cp);
			
			if(!mapa.containsKey(cdp)){
				mapa.put(cdp, new LinkedHashMap<InstituicaoEnsino, ArrayList<Programa>>());
			}
			
			if(!mapa.get(cdp).containsKey(ies)){
				mapa.get(cdp).put(ies, new ArrayList<Programa>());
			}
			
			mapa.get(cdp).get(ies).add(p);
		}
		
		return mapa;
	}
	
	/**
	 * Método responsável pelo envio de relatório em Pendência de acordo com o ID do programa
	 * 
	 * @param idsPrograma
	 * @return
	 */
	public List<Long> findIdsProgramaEnviaramColetaNoCalendario(List<Long> idsPrograma, Long idCalendario){
		String hql = " SELECT p.idPrograma " +
		" FROM AddProgramaIes p " +
		" WHERE " + SQLUtil.gerarStringIn(" p.idPrograma ", idsPrograma)+
		" AND p.idCalendarioEvento = :idCalendario";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idCalendario", idCalendario);
		
		@SuppressWarnings("unchecked")
		List<Long> lista = q.getResultList();
		if (!lista.isEmpty()){
			for(Long obj : lista){
				idsPrograma.remove(obj);
			}
		}
		return idsPrograma;
	}
	
	/**
	 * Método responsável por retornar o nome e código de todos os programas 
	 * passando como paramentros os Ids
	 * 
	 * @param idsPrograma
	 * @return
	 */
	public HashMap<Long, String> findNomeByIds(Collection<Long> idsPrograma){
		
		String hql = " SELECT p.id, p.nome, p.codigo " +
					 " FROM Programa p " +
					 " WHERE "+SQLUtil.gerarStringIn("p.id", idsPrograma);
		
		Query q = getEntityManager().createQuery(hql);
		
		HashMap<Long, String> map = new HashMap<Long, String>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			Programa p = new Programa();
			p.setId((Long)obj[0]);
			p.setNome((String)obj[1]);
			p.setCodigo((String)obj[2]);
			
			map.put(p.getId(), p.getDescricao());
		}
		
		return map;
	}
	
	public long getNextNumeroProgramaAno() {
		return getNextSeq("PPG_GESTAO", "SQ_NUM_PROGRAMAS_"+CalendarUtil.getAnoAtual());
	}
	
	/**
	 * Método que retorna os {@link Programa} com alteração de situação
	 * 
	 * @param dataInicio
	 * @param dataFim
	 * @return
	 */
	public Map<InstituicaoEnsino, ArrayList<Programa>> getProgramaAlteracaoSituacao (Long idIes, Long idPrograma, Date dataInicio, Date dataFim){
		
		boolean whereIes = (idIes != null && idIes > 0 ? true : false);
		boolean wherePrograma = (idPrograma != null && idPrograma > 0 ? true : false);
		boolean wherePeriodo = (!ValidatorUtil.isEmpty(dataInicio) && !ValidatorUtil.isEmpty(dataFim) ? true : false);
		
/*
		String sql = " SELECT ies.id_instituicao_ensino, ies.sg_instituicao_ensino, pessoa_ies.nm_pessoa,  " +
					 " programa.id_programa, programa.nm_programa, programa.CD_PROGRAMA_PPG, " +
					 " situacao.ID_PROGRAMA_SITUACAO, situacao.DT_SITUACAO_PROGRAMA, " +
					 " tipo_situacao.ID_TP_SITUACAO_CURSO_PROGRAMA, tipo_situacao.NM_TIPO_SITUACAO  " +
					
					" FROM ppg_gestao.PROGRAMA_PPG programa " + 
					
					" JOIN ppg_gestao.programa_instituicao_ensino progIes " +
					"	ON progIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
					" JOIN corporativo.instituicao_ensino ies " +
					"	ON ies.id_instituicao_ensino = progIes.ID_INSTITUICAO_ENSINO " +
					" JOIN corporativo.pessoa pessoa_ies " +
					"	ON pessoa_ies.id_pessoa = ies.id_instituicao_ensino " +
					" JOIN PPG_GESTAO.PROGRAMA_SITUACAO situacao " +
					"	ON situacao.ID_PROGRAMA = programa.ID_PROGRAMA " +
					" JOIN ppg_gestao.TP_SITUACAO_CURSO_PROGRAMA tipo_situacao " +
					 "	ON tipo_situacao.ID_TP_SITUACAO_CURSO_PROGRAMA = situacao.ID_TP_SITUACAO_PROGRAMA " +
					" WHERE 1=1 ";
*/
		String sql  = "SELECT DISTINCT\n" +
				"       ies.id_instituicao_ensino,\n" +
				"       ies.sg_instituicao_ensino,\n" +
				"       pessoa_ies.nm_pessoa,\n" +
				"       programa.id_programa,\n" +
				"       programa.nm_programa,\n" +
				"       programa.CD_PROGRAMA_PPG,\n" +
				"       situacao.ID_PROGRAMA_SITUACAO,\n" +
				"       situacao.DT_SITUACAO_PROGRAMA,\n" +
				"       tipo_situacao.ID_TP_SITUACAO_CURSO_PROGRAMA,\n" +
				"       tipo_situacao.NM_TIPO_SITUACAO,\n" +
				"       solicitacao.DH_SOLICITACAO AS \"Data da Solicitação\",\n" +
				"        status.DH_SITUACAO AS DataHomologacaoGestorCapes," +
				"        solAltCur.DT_FUNCIONAMENTO_DESTINO AS DataDesativacao\n" +
				"   FROM PPG_GESTAO.SOLICITACAO_ALTERACAO solicitacao\n" +
				"   LEFT JOIN PPG_GESTAO.SOL_ALTERACAO_CURSO solAltCur ON solAltCur.ID_SOLICITACAO = solicitacao.ID_SOLICITACAO\n" +
				"   LEFT JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel_pessoa ON rel_pessoa.ID_RELACIONAMENTO = solicitacao.ID_RELACIONAMENTO\n" +
				"   LEFT JOIN CORPORATIVO.PAPEL_PESSOA super_papel ON super_papel.ID_PAPEL_PESSOA = rel_pessoa.ID_SUPER_PAPEL\n" +
				"   LEFT JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pIes ON  pIes.ID_PROGRAMA_INSTITUICAO_ENSINO = solicitacao.ID_PROGRAMA_INSTITUICAO_ENSINO AND pIes.ID_INSTITUICAO_ENSINO = super_papel.ID_PESSOA AND pIes.IN_IES_PRINCIPAL = 1\n" +
				"   LEFT JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = pIes.ID_PROGRAMA\n" +
				"   LEFT JOIN CORPORATIVO.AREA_CONHECIMENTO areaconhecimento ON areaconhecimento.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL\n" +
				"   LEFT JOIN CORPORATIVO.AREA_AVALIACAO areaavaliacao ON areaconhecimento.ID_AREA_AVALIACAO = areaavaliacao.ID_AREA_AVALIACAO\n" +
				"   LEFT JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON super_papel.ID_PESSOA  = ies.ID_INSTITUICAO_ENSINO\n" +
				"   LEFT JOIN CORPORATIVO.PESSOA pessoa_ies ON ies.ID_INSTITUICAO_ENSINO = pessoa_ies.ID_PESSOA\n" +
				"   LEFT JOIN PPG_GESTAO.TIPO_SOL_ALTERACAO tipo ON solicitacao.ID_TIPO_SOLICITACAO_ALTERACAO = tipo.ID_TP_SOL_ALTERACAO\n" +
				"   LEFT JOIN PPG_GESTAO.SOL_ALTERACAO_SITUACAO status ON status.ID_SOL_ALTERACAO_SITUACAO = solicitacao.ID_SOL_ALT_SITUACAO_ATUAL and status.ST_SOLICITACAO_ALTERACAO = 3 \n" +
				"   LEFT JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE\n" +
				"   LEFT JOIN PPG_GESTAO.SOL_ALTERACAO_PROGRAMA SAP ON SAP.ID_SOLICITACAO = status.ID_SOLICITACAO\n" +
				"   LEFT JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidadeOrigem ON modalidadeOrigem.ID_PROGRAMA_MODALIDADE = sap.ID_MODALIDADE_ORIGEM\n" +
				"   LEFT JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidadeDestino ON modalidadeDestino.ID_PROGRAMA_MODALIDADE = sap.ID_MODALIDADE_DESTINO\n" +
				"   LEFT JOIN CURSO.CURSO_PPG curso ON curso.ID_PROGRAMA = programa.ID_PROGRAMA\n" +
				"   LEFT JOIN CORPORATIVO.GRAU_ACADEMICO grau ON grau.ID_GRAU_ACADEMICO = curso.ID_GRAU_ACADEMICO\n" +
				"   LEFT JOIN PPG_GESTAO.CURSO_SITUACAO situacao ON situacao.ID_CURSO_SITUACAO = curso.ID_CURSO_SITUACAO_ATUAL\n" +
				"   LEFT JOIN CORPORATIVO.AREA_CONHECIMENTO areaAtual ON areaAtual.ID_AREA_CONHECIMENTO = sap.ID_AREA_CONHECIMENTO_ATUAL\n" +
				"   LEFT JOIN CORPORATIVO.AREA_CONHECIMENTO areaNova ON areaNova.ID_AREA_CONHECIMENTO = sap.ID_AREA_CONHECIMENTO_NOVA\n" +
				"   LEFT JOIN PPG_GESTAO.TIPO_ORIGEM_SOLICITACAO origem ON origem.ID_TIPO_ORIGEM_SOLICITACAO = solicitacao.ID_TIPO_ORIGEM_SOLICITACAO\n" +
				"   LEFT JOIN PPG_GESTAO.PROGRAMA_SITUACAO situacao ON situacao.ID_PROGRAMA = programa.ID_PROGRAMA\n" +
				"   LEFT JOIN ppg_gestao.TP_SITUACAO_CURSO_PROGRAMA tipo_situacao ON tipo_situacao.ID_TP_SITUACAO_CURSO_PROGRAMA = situacao.ID_TP_SITUACAO_PROGRAMA\n" +
				"  WHERE 1 = 1";

		if(whereIes)
			sql += "AND ies.id_instituicao_ensino = :idIes ";
				
		if(wherePrograma)
			sql += "AND programa.id_programa = :idPrograma ";
		
		if(wherePeriodo)
			sql += " AND (situacao.DT_SITUACAO_PROGRAMA BETWEEN :dataInicio AND :dataFim) ";
		else if(dataInicio != null)
			sql += " AND :dataInicio <= situacao.DT_SITUACAO_PROGRAMA ";
		else if(dataFim != null)
			sql += " AND situacao.DT_SITUACAO_PROGRAMA <= :dataFim ";
		
		sql += " ORDER BY pessoa_ies.nm_pessoa ASC, programa.nm_programa ASC, situacao.ID_PROGRAMA_SITUACAO DESC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if(whereIes)
			q.setParameter("idIes", idIes);
		
		if(wherePrograma)
			q.setParameter("idPrograma", idPrograma);
		
		if(wherePeriodo){
			q.setParameter("dataInicio", dataInicio, TemporalType.DATE);
			q.setParameter("dataFim", dataFim, TemporalType.DATE);
		} else if(dataInicio != null){
			q.setParameter("dataInicio", dataInicio, TemporalType.DATE);
		} else if(dataFim != null){
			q.setParameter("dataFim", dataFim, TemporalType.DATE);
		}
		
		HashMap<InstituicaoEnsino, ArrayList<Programa>> mapa = new HashMap<InstituicaoEnsino, ArrayList<Programa>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			Programa programa = new Programa();
			programa.setSituacoesPrograma(new ArrayList<SituacaoPrograma>());
			
			SituacaoPrograma situacaoPrograma = new SituacaoPrograma();
			TipoSituacao tipoSituacaoProg = new TipoSituacao();
			
			InstituicaoEnsino instituicao = new InstituicaoEnsino();
			Long idInstituicao = ((BigDecimal)obj[i++]).longValue();
			String sgInstituicao = (String) obj[i++]; 
			String nmInstituicao = (String) obj[i++];
			
			instituicao.setId(idInstituicao);
			instituicao.setSgInstituicaoEnsino(sgInstituicao);
			instituicao.setNmPessoa(nmInstituicao);
			
			programa.setId(((BigDecimal)obj[i++]).longValue());
			programa.setNome((String)obj[i++]);
			programa.setCodigo((String)obj[i++]);
			
			situacaoPrograma.setId(((BigDecimal)obj[i++]).longValue());
			situacaoPrograma.setDataAlteracaoSituacao((Date)obj[i++]);
			
			tipoSituacaoProg.setId(((BigDecimal)obj[i++]).longValue());
			tipoSituacaoProg.setDenominacao((String)obj[i++]);
			situacaoPrograma.setTipoSituacao(tipoSituacaoProg);
			situacaoPrograma.setDataDesativacao((Date)obj[i++]);
			situacaoPrograma.setDataHomologaDesativacaoCapes((Date)obj[i++]);
			
			if(!mapa.containsKey(instituicao))
				mapa.put(instituicao, new ArrayList<Programa>());
			
			if(!mapa.get(instituicao).contains(programa))
				mapa.get(instituicao).add(programa);


/*			if(tipoSituacaoProg.isDesativado()) {


				List<Date> objDesativacao = solicitacaoDao.findDataDesativacaoPrograma(programa.getId());
				for (Date data : objDesativacao ) {
					if(situacaoPrograma.getDataDesativacao() == null)
						situacaoPrograma.setDataDesativacao(data);
					else
						situacaoPrograma.setDataHomologaDesativacaoCapes(data);
				}

			}*/
			
			int indexPrograma = mapa.get(instituicao).indexOf(programa); 
			//if(!mapa.get(instituicao).get(indexPrograma).getSituacoesPrograma().contains(situacaoPrograma))
				mapa.get(instituicao).get(indexPrograma).getSituacoesPrograma().add(situacaoPrograma);


		}


		return mapa;
	}
	public String isEmRede(String programa){
		String sql = "SELECT CASE WHEN COUNT(pies.ID_PROGRAMA_INSTITUICAO_ENSINO) <= 1 THEN 'NÃO' " +
				"                                 ELSE 'SIM' " +
				"                             END AS em_rede " +
				"from PPG_GESTAO.PROGRAMA_ppg ppg " +
				"inner join PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pies on pies.id_programa = ppg.id_programa " +
				"inner join ppg_gestao.programa_ies_periodo periodo ON periodo.ID_PROGRAMA_INSTITUICAO_ENSINO = pies.ID_PROGRAMA_INSTITUICAO_ENSINO " +
				"WHERE (ppg.CD_PROGRAMA_PPG = :programa ) " +
				"                      AND (periodo.DH_FIM IS NULL OR periodo.DH_FIM > sysdate)";

		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("programa", programa);

		Object obj = q.getSingleResult();
		return ((String) obj).toString();

	}
	/**
	 * Retorna um relatório sintetizado dos programa
	 * 
	 * @param idConhecimento 
	 * @param areasAvaliacaoSelecionadas 
	 * @param idGrauAcademico 
	 * @param idModalidade 
	 * @param idSituacao 
	 * @param idUf 
	 * @param idRegiao 
	 * @param conceitosSelecionados 
	 * @param nmPrograma 
	 * @param idIes 
	 * @return
	 */
	public List<HashMap<String, Object>> relatorioSintetizadoPrograma(long idIes, String nmPrograma, List<String> conceitosSelecionados, String statusJuridico, 
			long idRegiao, long idUf, long idSituacao, long idModalidade, long idGrauAcademico, List<AreaAvaliacao> areasAvaliacaoSelecionadas, long idConhecimento){
		
		boolean whereIes = idIes > 0; 
		boolean wherePrograma = (nmPrograma != null && !nmPrograma.equals(""));
		boolean whereStatusJuridico = (statusJuridico != null && !statusJuridico.equals(""));
		boolean whereConceito = (conceitosSelecionados != null && !conceitosSelecionados.isEmpty()); 
		boolean whereRegiao = idRegiao > 0; 
		boolean whereUf = idUf > 0; 
		boolean whereSituacao = idSituacao > 0;
		boolean whereModalidade = idModalidade > 0;
		boolean whereGrauAcademico = idGrauAcademico > 0;
		boolean whereArea = (areasAvaliacaoSelecionadas != null && !areasAvaliacaoSelecionadas.isEmpty()); 
		boolean whereConhecimento = idConhecimento > 0;
		
          String sql = 	  " SELECT DISTINCT programa.ID_PROGRAMA, "
          				+ "	programa.CD_PROGRAMA_PPG, "
          				+ " programa.NM_PROGRAMA,  "
          				+ " tprs.NM_TIPO_SITUACAO AS ppg_situacao, "
          				+ " modalidade.SG_PROGRAMA_MODALIDADE, "
          				+ " modalidade.NM_PROGRAMA_MODALIDADE, "
          				+ " modalidade_ensino.NM_MODALIDADE_ENSINO, "
          				+ " modalidade_ensino.ID_MODALIDADE_ENSINO, "
          				+ " ("
          				+ " SELECT tipo_regime.nm_tipo_regime_letivo "
          				+ " FROM ppg_gestao.programa_tipo_regime_letivo pt "
          				+ " JOIN ppg_gestao.tipo_regime_letivo tipo_regime ON tipo_regime.id_tipo_regime_letivo = pt.id_tipo_regime_letivo "
          				+ " WHERE pt.id_programa = programa.id_programa  "
          				+ " AND pt.ano_inicio = ( "
          				+ " SELECT MAX(max_pt.ano_inicio) "
          				+ " FROM ppg_gestao.programa_tipo_regime_letivo max_pt "
          				+ " WHERE max_pt.ano_inicio <= EXTRACT(YEAR FROM SYSDATE) "
          				+ " AND max_pt.id_programa = pt.id_programa "
          				+ " ) "
          				+ " ) AS nm_TIPO_REGIME_LETIVO, "
          				+ " ( "
          				+ " SELECT MIN(cppg.DT_FUNCIONAMENTO_PREVISTA) "
          				+ " FROM curso.curso_ppg cppg "
          				+ " WHERE cppg.id_programa = programa.id_programa  "
          				+ " ) AS DT_INICIO, "
          				+ " (  "
          				+ " SELECT MAX(dtcppg.DT_SITUACAO_CURSO) "
          				+ " FROM PPG_GESTAO.CURSO_SITUACAO dtcppg "
          				+ " INNER JOIN CURSO.CURSO_PPG CPPG ON CPPG.ID_CURSO_SITUACAO_ATUAL = dtcppg.ID_CURSO_SITUACAO "
          				+ " INNER JOIN PPG_GESTAO.PROGRAMA_PPG PPGDESATIVACAO ON PPGDESATIVACAO.ID_PROGRAMA = CPPG.ID_PROGRAMA "
          				+ " INNER JOIN PPG_GESTAO.PROGRAMA_SITUACAO situacao_programa ON situacao_programa.ID_PROGRAMA_SITUACAO = PPGDESATIVACAO.ID_PROGRAMA_SITUACAO_ATUAL "
          				+ " INNER JOIN PPG_GESTAO.TP_SITUACAO_CURSO_PROGRAMA tprs ON tprs.ID_TP_SITUACAO_CURSO_PROGRAMA = situacao_programa.ID_TP_SITUACAO_PROGRAMA "
          				+ " WHERE dtcppg.ID_TIPO_SITUACAO = 3 "
          				+ " AND tprs.ID_TP_SITUACAO_CURSO_PROGRAMA = 3  "
          				+ " AND PPGDESATIVACAO.ID_PROGRAMA = programa.ID_PROGRAMA "
          				+ " ) AS dt_desativacao_programa, "
          				+ " ce.DS_CORREIO_ELETRONICO, "
          				+ " av.NM_AREA_AVALIACAO, "
          				+ " ac.id_area_conhecimento, "
          				+ " ac.cd_area_conhecimento, "
          				+ " ac.nm_area_conhecimento, "
          				+ " curso.ID_CURSO, "
          				+ " curso.CD_CURSO_PPG, "
          				+ " curso.NM_CURSO, "
          				+ " curso.IN_TIPO_CURSO, "
          				+ " curso.DT_FUNCIONAMENTO_PREVISTA, "
          				+ " curso.DT_RECOMENDACAO, "
          				+ " tcs.NM_TIPO_SITUACAO AS tp_sit_curso, "
          				+ " curso.fc_curso_conceito(curso.id_curso) AS NOTA_CONCEITO, "
          				+ " grau.id_grau_academico, "
          				+ " grau.nm_grau_academico, "
          				+ " pie.ID_PROGRAMA_INSTITUICAO_ENSINO,"
          				+ " pie.IN_IES_PRINCIPAL, "
          				+ " ie.CD_INSTITUICAO_CAPES, "
          				+ " ie.AN_IGC, "
          				+ " ie.NR_CONTINUO_IGC, "
          				+ " ie.NR_FAIXA_IGC, "
          				+ " ie.NR_LATITUDE, "
          				+ " ie.NR_LONGITUDE,  "
          				+ " ie.SG_INSTITUICAO_ENSINO,  "
          				+ " ie.CD_INSTITUICAO_ENSINO,  "
          				+ " pessoa_ies.nm_pessoa AS nm_ies,  "
          				+ " COALESCE(ie.CS_STATUS_JURIDICO, '-') AS CS_STATUS_JURIDICO_IES, "
          				+ " COALESCE(coordenador.DS_CORREIO_ELETRONICO, '-') AS DS_CORREIO_ELETRONICO_COORDENADOR,  "
          				+ " COALESCE(endereco.NM_BAIRRO, '-') AS NM_BAIRRO_ENDERECO,  "
          				+ " COALESCE(municipio.NM_MUNICIPIO, '-') AS NM_MUNICIPIO_ENDERECO, "
          				+ " COALESCE(uf.NM_UF, '-') AS NM_UF_ENDERECO,  "
          				+ " COALESCE(REGIAO.NM_REGIAO, '-') AS NM_REGIAO_UF_ENDERECO, "
          				+ " telefone.cd_area, telefone.nr_telefone,   "
          				+ " COALESCE(coordenador.nm_pessoa, '-') AS NM_COORDENADOR, "
          				+ " COALESCE(endereco.ds_logradouro, '-') AS DS_LOGRADOURO_ENDERECO, "
          				+ " COALESCE(endereco.nr_cep, '-') AS NR_CEP_ENDERECO, "
          				+ "  (  "
          				+ "      SELECT situacao_curso.ID_TIPO_SITUACAO  "
          				+ "         FROM PPG_GESTAO.CURSO_SITUACAO situacao_curso  "
          				+ "           WHERE situacao_curso.ID_CURSO_SITUACAO = curso.ID_CURSO_SITUACAO_ATUAL  "
          				+ "  ) AS ID_TIPO_SITUACAO_CURSO,  "
          				+ "  (  "
          				+ "      SELECT situacao_curso.DT_SITUACAO_CURSO  "
          				+ "          FROM PPG_GESTAO.CURSO_SITUACAO situacao_curso  "
          				+ "           WHERE situacao_curso.ID_CURSO_SITUACAO = curso.ID_CURSO_SITUACAO_ATUAL  "
          				+ "  ) AS DT_SITUACAO_CURSO,  "
          				+ "  (  "
          				+ "  SELECT CONCEITO.DS_CONCEITO "
          				+ "    FROM PPG_GESTAO.V_PROGRAMA_PPG_CONCEITO_ATUAL CONCEITO "
          				+ "      WHERE CONCEITO.ID_PROGRAMA = programa.ID_PROGRAMA  "
          				+ "   ) AS DS_CONCEITO_PROGRAMA, "
          				+ "   ( "
          				+ "  SELECT LISTAGG( "
          				+ "     CASE  "
          				+ "      WHEN CURSO_PPG.ID_GRAU_ACADEMICO = 27 THEN 'ME'  "
          				+ "      WHEN CURSO_PPG.ID_GRAU_ACADEMICO = 28 THEN 'DO'  "
          				+ "      WHEN CURSO_PPG.ID_GRAU_ACADEMICO = 30 THEN 'MP'  "
          				+ "      WHEN CURSO_PPG.ID_GRAU_ACADEMICO = 31 THEN 'DP'  "
          				+ "   END, '/' "
          				+ "  ) WITHIN GROUP (ORDER BY CURSO_PPG.ID_GRAU_ACADEMICO) "
          				+ " FROM CURSO.CURSO_PPG CURSO_PPG "
          				+ "   WHERE CURSO_PPG.ID_PROGRAMA = programa.ID_PROGRAMA  "
          				+ " ) AS SGL_GRAU_ACADEMICO, "
          				+ " c.NM_COLEGIO , "
          		
          		 		//Subconsulta para verificar se e um Campus Nacional (Filho) se for diferente de 0  "
          		 
          				+ " ( "
          				+ " SELECT COUNT(*) AS QTD  "
          				+ "  FROM corporativo.RELACIONAMENTO_PESSOA filho  "
          				+ "    INNER JOIN corporativo.papel_pessoa pp ON pp.ID_PAPEL_PESSOA = filho.ID_SUB_PAPEL  "
          				+ "    INNER JOIN corporativo.TIPO_PAPEL_PESSOA tipoPP ON tipoPP.ID_TIPO_PAPEL = pp.ID_TIPO_PAPEL  "
          				+ "    INNER JOIN corporativo.pessoa unidade ON unidade.ID_PESSOA = pp.ID_PESSOA  "
          				+ "    INNER JOIN corporativo.tipo_relacionamento_pessoa tipoRel ON tipoRel.id_tipo_relacionamento = filho.id_tipo_relacionamento  "
          				+ "    INNER JOIN corporativo.relacionamento_ocorrencia ocorrencia ON ocorrencia.id_relacionamento = filho.id_relacionamento  "
          				+ "    WHERE tipoPP.id_tipo_papel = 285  "
          				+ "    AND unidade.ID_PESSOA = ie.ID_INSTITUICAO_ENSINO  "
          				+ "    AND filho.id_tipo_relacionamento IN (42)  "
          				+ "    AND (ocorrencia.dh_ultima_alteracao = "
          				+ "       (SELECT MAX(ultima_ocorrencia.dh_ultima_alteracao)  "
          				+ "          FROM corporativo.relacionamento_ocorrencia ultima_ocorrencia  "
          				+ "           WHERE ultima_ocorrencia.id_relacionamento = filho.id_relacionamento)  "
          				+ "            AND ocorrencia.dt_fim_relacionamento IS NULL)  "
          				+ "        ) AS ehUnidade  ,  "
          		
          		 		//  -- Subconsulta para verificar se é uma Instiuicao Nacional (Mae) se for diferente de 0  "
          		 		+ "           (  "
          		 		+ "   SELECT COUNT(*) AS QTD  "
          		 		+ "     FROM corporativo.relacionamento_pessoa  "
          		 		+ "      JOIN corporativo.papel_pessoa superPapel ON superPapel.id_papel_pessoa = relacionamento_pessoa.id_super_papel  "
          		 		+ "      JOIN corporativo.papel_pessoa subPapel ON subPapel.id_papel_pessoa = relacionamento_pessoa.id_sub_papel  "
          		 		+ "      JOIN corporativo.pessoa iesPrincipal ON iesPrincipal.id_pessoa = superPapel.id_pessoa  "
          		 		+ "      JOIN corporativo.pessoa iesUnidade ON iesUnidade.id_pessoa = subPapel.id_pessoa  "
          		 		+ "      JOIN corporativo.relacionamento_ocorrencia ON relacionamento_ocorrencia.id_relacionamento = relacionamento_pessoa.id_relacionamento  "
          		 		+ "     WHERE superPapel.id_pessoa = ie.ID_INSTITUICAO_ENSINO  "
          		 		+ "      AND relacionamento_pessoa.id_tipo_relacionamento IN (42)  "
          		 		+ "      AND relacionamento_ocorrencia.dt_fim_relacionamento IS NULL  "
          		 		+ "        ) AS temUnidades ,  "
          		
          				//	 -- Subconsulta para verificar se é uma Instituicao Nacional (Mae) se for diferente de 0  "
          		
          				+ "   ( CASE WHEN   "
          				+ "		(" 
          				+ "		 SELECT COUNT(*) AS QTD  "
          				+ "		  FROM corporativo.relacionamento_pessoa  "
          				+ "		   JOIN corporativo.papel_pessoa superPapel ON superPapel.id_papel_pessoa = relacionamento_pessoa.id_super_papel  "
          				+ "		   JOIN corporativo.papel_pessoa subPapel ON subPapel.id_papel_pessoa = relacionamento_pessoa.id_sub_papel  "
          				+ "		   JOIN corporativo.pessoa iesPrincipal ON iesPrincipal.id_pessoa = superPapel.id_pessoa  "
          				+ "		   JOIN corporativo.pessoa iesUnidade ON iesUnidade.id_pessoa = subPapel.id_pessoa  "
          				+ "		   JOIN corporativo.relacionamento_ocorrencia ON relacionamento_ocorrencia.id_relacionamento = relacionamento_pessoa.id_relacionamento  "
          				+ "		     WHERE superPapel.id_pessoa = ie.ID_INSTITUICAO_ENSINO  "
          				+ "		       AND relacionamento_pessoa.id_tipo_relacionamento IN (42)  "
          				+ "		       AND relacionamento_ocorrencia.dt_fim_relacionamento IS NULL  "
          				+ "		 ) > 0  "
          		
                		//  Subconsulta para buscar os dados da Instituicao Nacional (Mae)  "

          				+ "      THEN ( "
          			    + "      SELECT "
          			    + "       DISTINCT iesIesNacional.CD_INSTITUICAO_CAPES AS CD_INSTITUICAO_CAPES_IES_NACIONAL  "
          			    + "        FROM CORPORATIVO.INSTITUICAO_ENSINO iesCampus  "
          			    + "         JOIN CORPORATIVO.PAPEL_PESSOA ppIesCampus ON ppIesCampus.ID_PESSOA = iesCampus.ID_INSTITUICAO_ENSINO  "
          			    + "          AND ppIesCampus.ID_TIPO_PAPEL = 285   "
          			    + "         JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relIesCampus ON relIesCampus.ID_SUB_PAPEL = ppIesCampus.ID_PAPEL_PESSOA  "
          			    + "          AND relIesCampus.ID_TIPO_RELACIONAMENTO = 42   "
          			    + "         JOIN CORPORATIVO.RELACIONAMENTO_OCORRENCIA relOcIesCampus ON relOcIesCampus.ID_RELACIONAMENTO = relIesCampus.ID_RELACIONAMENTO  "
          			    + "         JOIN CORPORATIVO.PAPEL_PESSOA ppIesNacional ON ppIesNacional.ID_PAPEL_PESSOA = relIesCampus.ID_SUPER_PAPEL  "
          			    + "          AND ppIesNacional.ID_TIPO_PAPEL = 4  "
          			    + "         JOIN CORPORATIVO.INSTITUICAO_ENSINO iesIesNacional ON iesIesNacional.ID_INSTITUICAO_ENSINO = ppIesNacional.ID_PESSOA  "
          			    + "         WHERE relOcIesCampus.DH_ULTIMA_ALTERACAO = (SELECT MAX(relOc_UltimaOcorrencia.DH_ULTIMA_ALTERACAO)  "
          			    + "          FROM CORPORATIVO.RELACIONAMENTO_OCORRENCIA relOc_UltimaOcorrencia  "
          			    + "         WHERE relOc_UltimaOcorrencia.ID_RELACIONAMENTO = relIesCampus.ID_RELACIONAMENTO  "
          			    + "          AND relOcIesCampus.DT_FIM_RELACIONAMENTO IS NULL)  "
          			    + "          AND iesIesNacional.ID_INSTITUICAO_ENSINO = ie.ID_INSTITUICAO_ENSINO )  "
          			    
						//   Subconsulta para buscar os dados da Instituicao Nacional (Mae)  "
						
          			    + "     ELSE ( "
          			    + "      SELECT "
          			    + "       DISTINCT iesIesNacional.CD_INSTITUICAO_CAPES AS CD_INSTITUICAO_CAPES_IES_NACIONAL  "
          			    + "        FROM CORPORATIVO.INSTITUICAO_ENSINO iesCampus  "
          			    + "      JOIN CORPORATIVO.PAPEL_PESSOA ppIesCampus ON ppIesCampus.ID_PESSOA = iesCampus.ID_INSTITUICAO_ENSINO  "
          			    + "       AND ppIesCampus.ID_TIPO_PAPEL = 285   "
          			    + "      JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relIesCampus ON relIesCampus.ID_SUB_PAPEL = ppIesCampus.ID_PAPEL_PESSOA  "
          			    + "       AND relIesCampus.ID_TIPO_RELACIONAMENTO = 42 "
          			    + "      JOIN CORPORATIVO.RELACIONAMENTO_OCORRENCIA relOcIesCampus ON relOcIesCampus.ID_RELACIONAMENTO = relIesCampus.ID_RELACIONAMENTO  "
          			    + "      JOIN CORPORATIVO.PAPEL_PESSOA ppIesNacional ON ppIesNacional.ID_PAPEL_PESSOA = relIesCampus.ID_SUPER_PAPEL  "
          			    + "      AND ppIesNacional.ID_TIPO_PAPEL = 4   "
          			    + "      JOIN CORPORATIVO.INSTITUICAO_ENSINO iesIesNacional ON iesIesNacional.ID_INSTITUICAO_ENSINO = ppIesNacional.ID_PESSOA  "
          			    + "       WHERE relOcIesCampus.DH_ULTIMA_ALTERACAO = (SELECT MAX(relOc_UltimaOcorrencia.DH_ULTIMA_ALTERACAO)  "
          			    + "       FROM CORPORATIVO.RELACIONAMENTO_OCORRENCIA relOc_UltimaOcorrencia  "
          			    + "       WHERE relOc_UltimaOcorrencia.ID_RELACIONAMENTO = relIesCampus.ID_RELACIONAMENTO  "
          			    + "       AND relOcIesCampus.DT_FIM_RELACIONAMENTO IS NULL)  "
          			    + "       AND iesCampus.ID_INSTITUICAO_ENSINO = ie.ID_INSTITUICAO_ENSINO )  "
          			    + "       END  "
          			    + "    ) AS dados_ies_nacional_cd_ies_capes_ies_nacional,   "
          		
          				//	               -- Subconsulta para verificar se e uma Instituicao Nacional (Mae) se for diferente de 0  "
          		
          				+ "   ( CASE WHEN "
          				+ "   (  "
          				+ "		SELECT COUNT(*) AS QTD  "
          				+ "		 FROM corporativo.relacionamento_pessoa  "
          				+ "		  JOIN corporativo.papel_pessoa superPapel ON superPapel.id_papel_pessoa = relacionamento_pessoa.id_super_papel  "
          				+ "		  JOIN corporativo.papel_pessoa subPapel ON subPapel.id_papel_pessoa = relacionamento_pessoa.id_sub_papel  "
          				+ "		  JOIN corporativo.pessoa iesPrincipal ON iesPrincipal.id_pessoa = superPapel.id_pessoa  "
          				+ "		  JOIN corporativo.pessoa iesUnidade ON iesUnidade.id_pessoa = subPapel.id_pessoa  "
          				+ "		  JOIN corporativo.relacionamento_ocorrencia ON relacionamento_ocorrencia.id_relacionamento = relacionamento_pessoa.id_relacionamento  "
          				+ "		WHERE superPapel.id_pessoa = ie.ID_INSTITUICAO_ENSINO  "
          				+ "		  AND relacionamento_pessoa.id_tipo_relacionamento IN (42)  "
          				+ "		  AND relacionamento_ocorrencia.dt_fim_relacionamento IS NULL  "
          				+ "	  ) > 0 "
          		
               			//              -- Subconsulta para buscar os dados da Instituicao Nacional (Mae)  "
               
          				+ "  THEN ( "
          				+ "   SELECT   "
          				+ "  DISTINCT iesIesNacional.SG_INSTITUICAO_ENSINO AS SG_INSTITUICAO_CAPES_IES_NACIONAL  "
          				+ "   FROM CORPORATIVO.INSTITUICAO_ENSINO iesCampus  "
          				+ "    JOIN CORPORATIVO.PAPEL_PESSOA ppIesCampus ON ppIesCampus.ID_PESSOA = iesCampus.ID_INSTITUICAO_ENSINO  "
          				+ "     AND ppIesCampus.ID_TIPO_PAPEL = 285  "
          				+ "    JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relIesCampus ON relIesCampus.ID_SUB_PAPEL = ppIesCampus.ID_PAPEL_PESSOA  "
          				+ "     AND relIesCampus.ID_TIPO_RELACIONAMENTO = 42   "
          				+ "    JOIN CORPORATIVO.RELACIONAMENTO_OCORRENCIA relOcIesCampus ON relOcIesCampus.ID_RELACIONAMENTO = relIesCampus.ID_RELACIONAMENTO  "
          				+ "    JOIN CORPORATIVO.PAPEL_PESSOA ppIesNacional ON ppIesNacional.ID_PAPEL_PESSOA = relIesCampus.ID_SUPER_PAPEL  "
          				+ "     AND ppIesNacional.ID_TIPO_PAPEL = 4   "
          				+ "    JOIN CORPORATIVO.INSTITUICAO_ENSINO iesIesNacional ON iesIesNacional.ID_INSTITUICAO_ENSINO = ppIesNacional.ID_PESSOA  "
          				+ "   WHERE relOcIesCampus.DH_ULTIMA_ALTERACAO = (SELECT MAX(relOc_UltimaOcorrencia.DH_ULTIMA_ALTERACAO)  "
          				+ "                                                         FROM CORPORATIVO.RELACIONAMENTO_OCORRENCIA relOc_UltimaOcorrencia  "
          				+ "                                                         WHERE relOc_UltimaOcorrencia.ID_RELACIONAMENTO = relIesCampus.ID_RELACIONAMENTO  "
          				+ "                                                         AND relOcIesCampus.DT_FIM_RELACIONAMENTO IS NULL)  "
          				+ "    AND iesIesNacional.ID_INSTITUICAO_ENSINO = ie.ID_INSTITUICAO_ENSINO )  "
          				
						//             -- Subconsulta para buscar os dados da Instituicao Nacional (Mae)  "
						
          				+ "   ELSE (  "
          				+ "  SELECT"
          				+ "   DISTINCT iesIesNacional.SG_INSTITUICAO_ENSINO AS SG_INSTITUICAO_CAPES_IES_NACIONAL  "
          				+ "  FROM CORPORATIVO.INSTITUICAO_ENSINO iesCampus  "
          				+ "   JOIN CORPORATIVO.PAPEL_PESSOA ppIesCampus ON ppIesCampus.ID_PESSOA = iesCampus.ID_INSTITUICAO_ENSINO  "
          				+ "     AND ppIesCampus.ID_TIPO_PAPEL = 285   "
          				+ "   JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relIesCampus ON relIesCampus.ID_SUB_PAPEL = ppIesCampus.ID_PAPEL_PESSOA  "
          				+ "     AND relIesCampus.ID_TIPO_RELACIONAMENTO = 42   "
          				+ "   JOIN CORPORATIVO.RELACIONAMENTO_OCORRENCIA relOcIesCampus ON relOcIesCampus.ID_RELACIONAMENTO = relIesCampus.ID_RELACIONAMENTO  "
          				+ "   JOIN CORPORATIVO.PAPEL_PESSOA ppIesNacional ON ppIesNacional.ID_PAPEL_PESSOA = relIesCampus.ID_SUPER_PAPEL  "
          				+ "     AND ppIesNacional.ID_TIPO_PAPEL = 4  "
          				+ "   JOIN CORPORATIVO.INSTITUICAO_ENSINO iesIesNacional ON iesIesNacional.ID_INSTITUICAO_ENSINO = ppIesNacional.ID_PESSOA  "
          				+ "   WHERE relOcIesCampus.DH_ULTIMA_ALTERACAO = (SELECT MAX(relOc_UltimaOcorrencia.DH_ULTIMA_ALTERACAO)  "
          				+ "                                                         FROM CORPORATIVO.RELACIONAMENTO_OCORRENCIA relOc_UltimaOcorrencia  "
          				+ "                                                         WHERE relOc_UltimaOcorrencia.ID_RELACIONAMENTO = relIesCampus.ID_RELACIONAMENTO  "
          				+ "                                                         AND relOcIesCampus.DT_FIM_RELACIONAMENTO IS NULL)  "
          				+ "    AND iesCampus.ID_INSTITUICAO_ENSINO = ie.ID_INSTITUICAO_ENSINO )  "
          				+ "  END  "
          				+ " ) AS dados_ies_nacional_sg_ies_nacional  "
          		
          				//    Programa, Situação do programa, Modalidade
          				+ "   FROM PPG_GESTAO.PROGRAMA_PPG programa  "
          				+ "    INNER JOIN PPG_GESTAO.PROGRAMA_SITUACAO situacao_programa ON situacao_programa.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL  "
          				+ "    INNER JOIN PPG_GESTAO.TP_SITUACAO_CURSO_PROGRAMA tprs ON tprs.ID_TP_SITUACAO_CURSO_PROGRAMA = situacao_programa.ID_TP_SITUACAO_PROGRAMA  "
          				+ "    INNER JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE  "
          				+ "    LEFT JOIN CORPORATIVO.MODALIDADE_ENSINO modalidade_ensino ON modalidade_ensino.ID_MODALIDADE_ENSINO = programa.ID_MODALIDADE_ENSINO  "
          				//    Área conhecimento e Avaliação
          				+ "    INNER JOIN CORPORATIVO.area_conhecimento ac ON ac.id_area_conhecimento = programa.ID_AREA_CONHECIMENTO_ATUAL  "
          				+ "    INNER JOIN CORPORATIVO.AREA_AVALIACAO av ON av.id_area_avaliacao = ac.id_area_avaliacao  "
          				//    Colégio
          				+ "    INNER JOIN CORPORATIVO.COLEGIO_AREA_AVALIACAO cav ON cav.id_area_avaliacao = av.id_area_avaliacao  "
          				+ "    INNER JOIN CORPORATIVO.COLEGIO c ON c.id_colegio = cav.id_colegio  "
          				//    ProgramaInstituicaoEnsino, IES, 
          				+ "    INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pie ON pie.ID_PROGRAMA = programa.ID_PROGRAMA   "
          				+ "    INNER JOIN corporativo.INSTITUICAO_ENSINO ie ON ie.ID_INSTITUICAO_ENSINO = pie.ID_INSTITUICAO_ENSINO  "
          				+ "    INNER JOIN corporativo.pessoa pessoa_ies ON pessoa_ies.id_pessoa = ie.ID_INSTITUICAO_ENSINO  "
          				//    Endereço do Programa
          				+ "    INNER JOIN CORPORATIVO.ENDERECO_FISICO endereco ON endereco.ID_ENDERECO_FISICO = pie.ID_ENDERECO_FISICO  "
          				+ "    INNER JOIN CORPORATIVO.MUNICIPIO municipio ON municipio.ID_MUNICIPIO = endereco.ID_MUNICIPIO  "
          				+ "    INNER JOIN CORPORATIVO.uf uf ON uf.ID_UF = municipio.ID_UF  "
          				+ "    INNER JOIN CORPORATIVO.REGIAO REGIAO ON REGIAO.ID_REGIAO = uf.ID_REGIAO  "
          				//    Email do Programa e Telefone
          				+ "    LEFT JOIN CORPORATIVO.CORREIO_ELETRONICO ce ON ce.ID_CORREIO_ELETRONICO = pie.ID_CORREIO_ELETRONICO  "
          				+ "    LEFT JOIN ppg_gestao.PROG_INSTITUICAO_ENSINO_TEL prog_tel ON prog_tel.ID_PROGRAMA_INSTITUICAO_ENSINO = pie.ID_PROGRAMA_INSTITUICAO_ENSINO  "
          				+ "    LEFT JOIN corporativo.telefone telefone ON (telefone.id_telefone = prog_tel.id_telefone AND telefone.cs_tipo_fisico <> :notFax)  "
          				//    Curso, Situação do Curso, Nível
          				+ "    INNER JOIN curso.CURSO_PPG curso ON curso.ID_PROGRAMA = programa.ID_PROGRAMA  "
          				+ "    INNER JOIN PPG_GESTAO.CURSO_SITUACAO situacao_curso ON situacao_curso.ID_CURSO_SITUACAO = curso.ID_CURSO_SITUACAO_ATUAL    "
          				+ "    INNER JOIN PPG_GESTAO.TP_SITUACAO_CURSO_PROGRAMA tcs ON tcs.ID_TP_SITUACAO_CURSO_PROGRAMA = situacao_curso.ID_TIPO_SITUACAO  "
          				+ "    INNER JOIN corporativo.grau_academico grau ON grau.id_grau_academico = curso.id_grau_academico  "
          				+ "    JOIN ppg_gestao.programa_ies_periodo periodo ON periodo.id_programa_ies_periodo = pie.id_programa_ies_periodo  "
          				//    Coordenador do Programa
          				+ "     LEFT JOIN (  "
          				+ "           SELECT relProgIes.ID_PROGRAMA_SNPG,  "
          				+ "                  coord.ID_PESSOA,  "
          				+ "                  coord.NM_PESSOA,  "
          				+ "                  ir.ID_IDENTIFICADOR_REGISTRADO,  "
          				+ "                  ir.DS_IDENTIFICADOR_REGISTRADO,  "
          				+ "                  email.ID_CORREIO_ELETRONICO,  "
          				+ "                  email.DS_CORREIO_ELETRONICO,  "
          				+ "                  tel.ID_TELEFONE,  "
          				+ "                  tel.CD_AREA,  "
          				+ "                  tel.NR_TELEFONE,  "
          				+ "                  superPapel.ID_PESSOA AS ID_IES  "
          				+ "           FROM CORPORATIVO.RELACIONAMENTO_PROGRAMA_IES relProgIes  "
          				+ "           JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON relProgIes.ID_RELACIONAMENTO = rel.ID_RELACIONAMENTO  "
          				+ "           JOIN CORPORATIVO.RELACIONAMENTO_OCORRENCIA relO ON relO.ID_RELACIONAMENTO = rel.ID_RELACIONAMENTO  "
          				+ "           JOIN CORPORATIVO.PAPEL_PESSOA papel ON papel.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL  "
          				+ "           JOIN CORPORATIVO.PAPEL_PESSOA superPapel ON superPapel.ID_PAPEL_PESSOA = rel.ID_SUPER_PAPEL  "
          				+ "           JOIN CORPORATIVO.PESSOA coord ON papel.ID_PESSOA = coord.ID_PESSOA  "
          				+ "           JOIN CORPORATIVO.TIPO_PAPEL_PESSOA tpp  ON papel.ID_TIPO_PAPEL = tpp.ID_TIPO_PAPEL "
          				+ "           LEFT JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO ir ON ir.ID_PESSOA = coord.ID_PESSOA AND ir.ID_TIPO_IDENTIFICADOR IN (:CPF)  "
          				+ "           LEFT JOIN CORPORATIVO.CORREIO_ELETRONICO email ON email.ID_PESSOA = coord.ID_PESSOA AND email.ID_FINALIDADE_ENDERECO IN (:contato) AND email.IN_PRINCIPAL_FINALIDADE = :finalidade  "
          				+ "           LEFT JOIN CORPORATIVO.TELEFONE tel ON tel.ID_PESSOA = coord.ID_PESSOA AND tel.ID_FINALIDADE_ENDERECO IN (:contato) AND tel.IN_PRINCIPAL_FINALIDADE = :finalidade  "
          				+ "           WHERE (relProgIes.DT_FIM_VIGENCIA IS NULL OR relProgIes.DT_FIM_VIGENCIA >= :hoje)  "
          				+ "           AND (relO.dt_fim_relacionamento IS NULL OR TRUNC(relO.dt_fim_relacionamento) >= TRUNC(:hoje)) AND tpp.ID_TIPO_PAPEL  = 14 "
          				+ "           ) coordenador ON coordenador.ID_PROGRAMA_SNPG = programa.ID_PROGRAMA AND coordenador.ID_IES = pie.ID_INSTITUICAO_ENSINO  "
          				+ "     WHERE (periodo.DH_FIM IS NULL OR periodo.DH_FIM > sysdate) ";
		
        if(whereIes)
			sql += " AND ie.ID_INSTITUICAO_ENSINO = :idIes ";
		if(wherePrograma) 
			sql += 	" AND ( " + SQLUtil.gerarLikeSemAcentos("programa.NM_PROGRAMA",":nmPrograma ") +
					"		OR " + SQLUtil.gerarLikeSemAcentos("programa.CD_PROGRAMA_PPG",":nmPrograma ") +
					" ) ";
		
		if(whereConceito){
			sql += 	" AND programa.id_programa IN ( " +
					"	SELECT DISTINCT vwconceito.id_programa " +
					"	FROM curso.vw_curso_conceito vwconceito " +
					"	WHERE " + SQLUtil.gerarStringInAsString("vwconceito.cs_conceito", conceitosSelecionados) +
					" ) ";
		}
		if(whereStatusJuridico)
			sql += " AND UPPER(ie.CS_STATUS_JURIDICO) = :statusJuridico ";
		if(whereRegiao)
			sql += " AND REGIAO.ID_REGIAO = :idRegiao ";
		if(whereUf)
			sql += " AND uf.ID_UF = :idUf ";
		if(whereSituacao)
			sql += " AND tprs.ID_TP_SITUACAO_CURSO_PROGRAMA = :idSituacao ";
		if(whereModalidade)
			sql += " AND modalidade.ID_PROGRAMA_MODALIDADE = :idModalidade ";
		if(whereGrauAcademico)
			sql += " AND grau.id_grau_academico = :idGrauAcademico ";
		if(whereArea)
			sql += " AND "+ SQLUtil.gerarStringInPersistDB("av.id_area_avaliacao", areasAvaliacaoSelecionadas);
		if(whereConhecimento)
			sql += " AND ac.id_area_conhecimento = :idConhecimento ";
		
		sql += " AND pie.IN_IES_PRINCIPAL = 1 ";
		sql += " ORDER BY programa.NM_PROGRAMA ASC, pie.IN_IES_PRINCIPAL DESC, pessoa_ies.nm_pessoa ASC ";
			
		Query q = getEntityManager().createNativeQuery(sql);
		
		
		q.setParameter("notFax", "X");
		q.setParameter("CPF", TipoIdentificadorRegistrado.CPF);
		q.setParameter("hoje", new Date(), TemporalType.DATE);
		q.setParameter("contato", TipoFinalidadeEndereco.CONTATO);
		q.setParameter("finalidade", new Character('S'));
		
		if(whereIes)
			q.setParameter("idIes", idIes);
		if(wherePrograma)
			q.setParameter("nmPrograma", "%"+nmPrograma.toUpperCase()+"%");
		if(whereStatusJuridico)
			q.setParameter("statusJuridico", statusJuridico.toUpperCase());
		if(whereRegiao)
			q.setParameter("idRegiao", idRegiao);
		if(whereUf)
			q.setParameter("idUf", idUf);
		if(whereSituacao)
			q.setParameter("idSituacao", idSituacao);
		if(whereModalidade)
			q.setParameter("idModalidade", idModalidade);
		if(whereGrauAcademico)
			q.setParameter("idGrauAcademico", idGrauAcademico);
		if(whereConhecimento)
			q.setParameter("idConhecimento", idConhecimento);
		
		List<HashMap<String, Object>> retorno = new ArrayList<HashMap<String, Object>>();
	
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
       	
		String programa = "";
		externo:for(Object[] obj : lista){
			
			int i = 0;
			
			HashMap<String, Object> linha = new HashMap<String, Object>();
			
			long idPrograma = ((BigDecimal)obj[i++]).longValue();
			linha.put("idPrograma", idPrograma);
			programa = obj[i++].toString();
			linha.put("cdPrograma", programa);
			linha.put("nmPrograma", obj[i++]);
			linha.put("situacaoPrograma", obj[i++]);
			linha.put("sgModalidade", obj[i++]);
			linha.put("nmModalidade", obj[i++]);
			linha.put("modalidadeEnsino", obj[i++]);
			BigDecimal valor = (BigDecimal) obj[i++];
			long  codigoModalidadeEnsino  ;
			if (valor != null) {
			   codigoModalidadeEnsino = valor.longValue();
			}else {
				 codigoModalidadeEnsino = 0 ;	
			}
			linha.put("codigoModalidadeEnsino", codigoModalidadeEnsino);
			linha.put("regimeLetivo", obj[i++]);
			linha.put("dtInicio", obj[i++]);
			linha.put("emRede",isEmRede(programa));
			linha.put("dtDesativacaoPrograma", obj[i++]);
			linha.put("emailPpg", obj[i++]);
			linha.put("nmAvaliacao", obj[i++]);
			linha.put("idAreaConhecimento", obj[i++]);
			linha.put("cdConhecimento", obj[i++]);
			linha.put("nmConhecimento", obj[i++]);
			
			long idCurso = ((BigDecimal)obj[i++]).longValue();
			linha.put("idCurso", idCurso);
			linha.put("cdCurso", obj[i++]);
			linha.put("nmCurso", obj[i++]);
			linha.put("tpCurso", obj[i++]);
			linha.put("dtFuncionamento", obj[i++]);
			linha.put("dtRecomendacao", obj[i++]);
			linha.put("situacaoCurso", obj[i++]);
			linha.put("conceitoCurso", obj[i++]);
			
			GrauAcademico grau = new GrauAcademico(parseLong(obj[i++]));
			grau.setNome(parseString(obj[i++]));
			linha.put("nmNivel", grau.getDenominacao());
			linha.put("sgNivel", GrauAcademico.getSigla(grau.getId()));
			
			linha.put("idProgramaIes", obj[i++]);
			linha.put("iesPrincipal", obj[i++]);
			linha.put("cdInstituicaoCapes", obj[i++]);
			
			linha.put("anIgc", obj[i++]);
			linha.put("nrContinuoIgc", obj[i++]);
			linha.put("nrFaixaIgc", obj[i++]);
			
			linha.put("nrLatitude", obj[i++]);
			linha.put("nrLongitude", obj[i++]);
			linha.put("sgIes", obj[i++]);
			linha.put("cdEmec", obj[i++]);
			linha.put("nmIes", obj[i++]);
			
			
			linha.put("nmStatusJuridico", InstituicaoEnsino.getDsStatusJuridico((String)obj[i++]));
			
			linha.put("email", obj[i++]);
			
			linha.put("nmBairro", obj[i++]);
			linha.put("nmMunicipio", obj[i++]);
			linha.put("nmUf", obj[i++]);
			linha.put("nmRegiao", obj[i++]);
			
			String cdArea = (String) obj[i++];
			String telefone = (String) obj[i++];
			
			String tel = "";
			
			if(telefone != null){
				tel = "("+cdArea+") "+telefone;
				linha.put("telefone", tel);
			}else
				linha.put("telefone", "");
			
			linha.put("nmCoordenador", obj[i++]);
			linha.put("logradouro",(String)obj[i++]);
			linha.put("cep",(String)obj[i++]);
			
			long idSit = ((BigDecimal)obj[i++]).longValue();
			Object dtDesativacao = obj[i++];
			linha.put("dtDesativacao", idSit == TipoSituacao.DESATIVADO ? dtDesativacao : null );
			
			linha.put("notaPrograma", (Character)obj[i++]);
			linha.put("nivelPrograma",(String)obj[i++]);
			linha.put("nmColegio",(String)obj[i++]);
			
		    linha.put("ehUnidade", obj[i++]);
			linha.put("temUnidade", obj[i++]);
			linha.put("cdIesNacional", (String)obj[i++]);
			linha.put("SgIesNacional", (String)obj[i++]);
			
			for(HashMap<String, Object> prog : retorno){
				if(((Long)prog.get("idPrograma")).longValue() == idPrograma && ((Long)prog.get("idCurso")).longValue() == idCurso){
					String temp = String.valueOf(prog.get("telefone")); 
					if (temp.trim().isEmpty())
						prog.put("telefone", tel);
					else {
						if (!temp.contains(tel))
							prog.put("telefone", temp+" / "+ tel);
					}					
					retorno.set(retorno.indexOf(prog), prog);
					continue externo;
				}
			}
			
			retorno.add(linha);
		}
		
		return retorno;
	}
	
	
	/**
	 * Retorna um relatório sintetizado dos programa
	 * @param nrSolicitacao
	 * @param idIes
	 * @param nmPrograma
	 * @param idAreaOrigem
	 * @param idAreaDestino
	 * @param dataHom
	 * @return
	 * @throws SQLException 
	 */
	public List<MudancaAreaBasicaDTO> relatorioSintetizadoMudancaAreaBasica(long nrSolicitacao, long ano, long idIes, long idPrograma,  
			long idAreaOrigem, long idAreaDestino, Date dataHom) throws Exception{
		
		boolean whereNrSolicitacao = nrSolicitacao > 0;
		boolean whereAno = ano > 0;
		boolean whereIes = idIes > 0; 
		boolean wherePrograma = idPrograma > 0;
		boolean whereOrigem = idAreaOrigem > 0; 
		boolean whereDestino = idAreaDestino > 0; 
		boolean whereDataHom = dataHom != null;
		
		String sql =" SELECT "  
				 + " ppg.CD_PROGRAMA_PPG, "
				 + " ppg.NM_PROGRAMA, "
				 + " ies.sg_instituicao_ensino, " 
				 + " pessoaies.NM_PESSOA," 
				 + " modalidade.id_programa_modalidade, " 
				 + " modalidade.nm_programa_modalidade, "
				 + " areaAvaliacaoOrigem.ID_AREA_AVALIACAO as id_area_origem, "
				 + " areaAvaliacaoOrigem.NM_AREA_AVALIACAO as nm_area_origem, "
				 + " areaAvaliacaoDestino.ID_AREA_AVALIACAO as id_area_destino, "
				 + " areaAvaliacaoDestino.NM_AREA_AVALIACAO as nm_area_destino, "
				 + " solicitacao.NR_SOLICITACAO, "
				 + " solicitacao.AN_SOLICITACAO, "
				 + " situacao_hom_proreitor.data_situacao as data_homologacao_pro_reitor, " 
				 +" status.id_sol_alteracao_situacao as id_situacao_Atual, " 
				 +" status.ST_SOLICITACAO_ALTERACAO as st_situacao_atual,"
				 +" COALESCE(TO_CHAR(sitOrig.DS_OBSERVACAO),'-') as obsOrigem, "
				 +" COALESCE(TO_CHAR(sitDest.DS_OBSERVACAO),'-') as obsDestino, "
				 +" resulFinal.ds_observacao as resultadoFinal, "
				 + " status.ST_SOLICITACAO_ALTERACAO as statusSol, "
				 + " solicitacao.DH_SOLICITACAO as dataSolicitacao, "
				 + " origem.ID_TIPO_ORIGEM_SOLICITACAO, origem.NM_TIPO_ORIGEM_SOLICITACAO "

                +" FROM ppg_gestao.solicitacao_alteracao solicitacao " 
                +" INNER JOIN ppg_gestao.sol_alteracao_programa sol_programa ON  solicitacao.id_solicitacao = sol_programa.id_solicitacao "   
			    +" INNER JOIN ppg_gestao.programa_ppg ppg ON ppg.ID_PROGRAMA = sol_programa.ID_PROGRAMA  "
			    +" INNER JOIN ppg_gestao.programa_situacao ppg_sit ON ppg.ID_PROGRAMA_SITUACAO_ATUAL = ppg_sit.ID_PROGRAMA_SITUACAO "  
			    +" INNER JOIN ppg_gestao.programa_instituicao_ensino pies ON ppg.ID_PROGRAMA = pies.ID_PROGRAMA "
			    +" INNER JOIN corporativo.instituicao_ensino ies on ies.id_instituicao_ensino = pies.id_instituicao_ensino " 
			    +" LEFT JOIN corporativo.PESSOA pessoaies on pessoaies.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO   "
			    +" INNER JOIN ppg_gestao.programa_modalidade modalidade on modalidade.id_programa_modalidade = ppg.id_programa_modalidade " 
			    +" INNER JOIN corporativo.area_conhecimento area_origem on area_origem.id_Area_conhecimento = sol_programa.ID_AREA_CONHECIMENTO_ATUAL " 
			    +" JOIN CORPORATIVO.AREA_AVALIACAO areaAvaliacaoOrigem ON areaAvaliacaoOrigem.ID_AREA_AVALIACAO = area_origem.ID_AREA_AVALIACAO "
			    +" INNER JOIN corporativo.area_conhecimento area_destino on area_destino.id_area_conhecimento = sol_programa.ID_AREA_CONHECIMENTO_NOVA "
			    +" JOIN CORPORATIVO.AREA_AVALIACAO areaAvaliacaoDestino ON areaAvaliacaoDestino.ID_AREA_AVALIACAO = area_origem.ID_AREA_AVALIACAO "
			    +" INNER JOIN ppg_gestao.TP_SITUACAO_CURSO_PROGRAMA tipo ON  ppg_sit.ID_TP_SITUACAO_PROGRAMA = tipo.ID_TP_SITUACAO_CURSO_PROGRAMA  "
			    +" INNER JOIN ppg_gestao.sol_alteracao_situacao status on status.ID_SOL_ALTERACAO_SITUACAO = solicitacao.ID_SOL_ALT_SITUACAO_ATUAL  "
			    +" LEFT JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO ppies on solicitacao.ID_PROGRAMA_INSTITUICAO_ENSINO = ppies.ID_PROGRAMA_INSTITUICAO_ENSINO "  
                +" LEFT JOIN corporativo.AREA_CONHECIMENTO area_conhec on area_conhec.ID_AREA_CONHECIMENTO = sol_programa.ID_AREA_CONHECIMENTO_ATUAL "


               +" LEFt JOIN " 
               +" (SELECT max(sit.ID_SOL_ALTERACAO_SITUACAO) as ID_SOL_ALTERACAO_SITUACAO, sit.id_solicitacao FROM ppg_gestao.sol_alteracao_situacao sit "
               +"     join CORPORATIVO.PAPEL_PESSOA pp on pp.ID_PAPEL_PESSOA = sit.ID_PAPEL_PESSOA "
               +"       where sit.ST_SOLICITACAO_ALTERACAO = 8 and exists (SELECT 1 FROM CORPORATIVO.PAPEL_PESSOA where ID_PESSOA = pp.ID_PESSOA and " 
               +"       ID_TIPO_PAPEL in (20,262,18)) "
               +"       GROUP BY sit.id_solicitacao "
                      
               +" ) solDest on solDest.id_solicitacao = solicitacao.ID_SOLICITACAO  "

              +" LEFt JOIN "
              +"  (SELECT max(sit.ID_SOL_ALTERACAO_SITUACAO) as ID_SOL_ALTERACAO_SITUACAO , sit.id_solicitacao FROM ppg_gestao.sol_alteracao_situacao sit  "
              +"   join CORPORATIVO.PAPEL_PESSOA pp on pp.ID_PAPEL_PESSOA = sit.ID_PAPEL_PESSOA  "
              +" where sit.ST_SOLICITACAO_ALTERACAO = 7 and exists (SELECT 1 FROM CORPORATIVO.PAPEL_PESSOA where ID_PESSOA = pp.ID_PESSOA and  " 
              +"  ID_TIPO_PAPEL in (20,262,18))  "
              +"  GROUP BY sit.id_solicitacao  "
                      
              +" ) solOrig on solOrig.id_solicitacao = solicitacao.ID_SOLICITACAO  "
              +"   left join ppg_gestao.SOL_ALTERACAO_SITUACAO sitOrig on sitOrig.ID_SOL_ALTERACAO_SITUACAO = solOrig.ID_SOL_ALTERACAO_SITUACAO  "
			  +"  left join ppg_gestao.SOL_ALTERACAO_SITUACAO sitDest on sitDest.ID_SOL_ALTERACAO_SITUACAO = solDest.ID_SOL_ALTERACAO_SITUACAO  "
              +" LEFt JOIN  "
              +" (   "
	          +" select max(sit.DH_SITUACAO) as data_situacao, sit.id_solicitacao as id_solicitacao from ppg_gestao.sol_alteracao_situacao sit "  
	          +" where sit.ST_SOLICITACAO_ALTERACAO = 2  "
	          +" group by sit.id_solicitacao  "
		      +" )  "
			  +" situacao_hom_proreitor on situacao_hom_proreitor.id_solicitacao = solicitacao.id_solicitacao  "  
		      
			  +" LEFt JOIN ppg_gestao.sol_alteracao_situacao resulFinal on resulFinal.id_solicitacao = solicitacao.ID_SOLICITACAO and resulFinal.ST_SOLICITACAO_ALTERACAO = 9 "
			  +" LEFT JOIN PPG_GESTAO.TIPO_ORIGEM_SOLICITACAO origem ON origem.ID_TIPO_ORIGEM_SOLICITACAO = solicitacao.ID_TIPO_ORIGEM_SOLICITACAO "
			  +" where 1 = 1 " ;
				 
					  
		
		if(whereNrSolicitacao)
			sql += " and solicitacao.nr_solicitacao = :nrSolicitacao ";
		
		if(whereAno)
			sql += " and solicitacao.an_solicitacao = :ano ";
		
		if(whereIes)
			sql += " and ies.ID_INSTITUICAO_ENSINO = :idIes ";
		
		if(wherePrograma)
			sql += " AND ppg.id_programa = :idPrograma ";
		
		if(whereOrigem)
			sql += " and area_origem.id_area_conhecimento = :idAreaOrigem ";
		if(whereDestino)
			sql += " and area_destino.id_area_conhecimento = :idAreaDestino ";
		if(whereDataHom)
			sql += " and to_date(situacao_hom_proreitor.data_situacao, 'dd/mm/rrrr') = :dataHom ";
		
		sql += " order by ppg.NM_PROGRAMA ";
		
			
		Query q = getEntityManager().createNativeQuery(sql);
		
		if(whereNrSolicitacao)
			q.setParameter("nrSolicitacao", +nrSolicitacao);
		
		if(whereAno)
			q.setParameter("ano", +ano);
		
		if(whereIes)
			q.setParameter("idIes", idIes);
		
		if(wherePrograma)
			q.setParameter("idPrograma", idPrograma);
		
		if(whereOrigem)
			q.setParameter("idAreaOrigem", idAreaOrigem);
		
		if(whereDestino)
			q.setParameter("idAreaDestino", idAreaDestino);
		
		if(whereDataHom)
			q.setParameter("dataHom", dataHom, TemporalType.DATE);
		
		List<MudancaAreaBasicaDTO> retorno = new ArrayList<MudancaAreaBasicaDTO>();
		
		
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		
		for(Object[] obj : lista) {
			int i = 0;
			MudancaAreaBasicaDTO mudancaAreaBasicaDTO = new MudancaAreaBasicaDTO();
			
				mudancaAreaBasicaDTO.setCodigoPPG((String)obj[i++].toString());
				mudancaAreaBasicaDTO.setNomePPG((String)obj[i++]);
				mudancaAreaBasicaDTO.setSiglaIes((String)obj[i++]);
				mudancaAreaBasicaDTO.setNomeIes((String)obj[i++]);
				mudancaAreaBasicaDTO.setIdProgramaModalidade(((BigDecimal)obj[i++]).longValue());
				mudancaAreaBasicaDTO.setModalidade((String)obj[i++]);
				mudancaAreaBasicaDTO.setIdAreaOrigem(((BigDecimal)obj[i++]).longValue());
				mudancaAreaBasicaDTO.setAreaOrigem((String) obj[i++]);
				mudancaAreaBasicaDTO.setIdAreaDestino(((BigDecimal)obj[i++]).longValue());
				mudancaAreaBasicaDTO.setAreaDestino((String) obj[i++]);
				mudancaAreaBasicaDTO.setNrSolicitacao(((BigDecimal)obj[i++]).longValue());
				mudancaAreaBasicaDTO.setAnoSoliciatacao(((BigDecimal)obj[i++]).longValue());
				mudancaAreaBasicaDTO.setDataHomolog((Date)obj[i++]);
				mudancaAreaBasicaDTO.setIdSituacaoAtual(((BigDecimal)obj[i++]).longValue());
				mudancaAreaBasicaDTO.setStSituacaoAtual(((BigDecimal)obj[i++]).longValue());
				mudancaAreaBasicaDTO.setResultadoAreaOrigem((String)obj[i++]);
				mudancaAreaBasicaDTO.setResultadoAreaDestino((String)obj[i++]);
				mudancaAreaBasicaDTO.setResultadoFinal(parseString(obj[i++]));
				mudancaAreaBasicaDTO.setSituacao(new StatusSolicitacao(parseInteger(obj[i++])).getDescricao());
				mudancaAreaBasicaDTO.setDataSolicitacao((Date)obj[i++] );
				mudancaAreaBasicaDTO.setIdOrigemSolicitacao(parseLong(obj[i++]));
				mudancaAreaBasicaDTO.setNmOrigemSolicitacao(parseString(obj[i++]));
			
				retorno.add(mudancaAreaBasicaDTO);
		}
		return retorno;
	}
	
	
	/**
	 * Verifica se o programa é profissional
	 * 
	 * 
	 * @param idPrograma
	 * @return
	 */
	public boolean isModalidadeProfissional(long idPrograma){
		String sql = "  select count(programa.ID_PROGRAMA) "+
				" from PPG_GESTAO.PROGRAMA_PPG programa  "+
				" where programa.ID_PROGRAMA_MODALIDADE = "+ ProgramaModalidade.PROFISSIONAL  +
				"    and programa.ID_PROGRAMA =:idPrograma ";
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		Object obj = q.getSingleResult();
		if(((BigDecimal) obj).longValue() > 0)
			return true;
		else
			return false;

	}
	
	
	/**
	 * Responsável por retornar o programa criado a partir da proposta informada
	 * 
	 * @param idProposta
	 * @return
	 */
	public Programa findProgramaByPropostaPrograma(Long idProposta){
		
		String hql = " SELECT p FROM Curso c" +
				"		JOIN c.programa p " +
				"	   WHERE c.idProposta = :idProposta ";
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("idProposta", idProposta);
		q.setMaxResults(1);
		try {
			return (Programa) q.getSingleResult();
		} catch (NoResultException e) {
			return null;
		}
		
	}
	
	/**
	 * Busca a data de recomendação de um programa baseado na data de recomendação de seu curso mais antigo
	 * 
	 * @param idPrograma
	 * @return
	 */
	public Date findDataRecomendacao(long idPrograma){
		
		String sql = "SELECT COALESCE (MIN(DT_RECOMENDACAO),MIN(DT_FUNCIONAMENTO_PREVISTA)) " +
				"     FROM CURSO.CURSO_PPG " +
				"	  WHERE ID_PROGRAMA = :idPrograma ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		
		return parseDate(q.getSingleResult());
	}
	
	public Programa findByCodigo(String codigo){
		String sql = "SELECT ID_PROGRAMA, "
				+ "			 CD_PROGRAMA_PPG, "
				+ "			 NM_PROGRAMA "
				+ "	  FROM PPG_GESTAO.PROGRAMA_PPG "
				+ "	  WHERE CD_PROGRAMA_PPG = :codigo";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("codigo", codigo);
		q.setMaxResults(1);
		try {
			Object[] obj = (Object[]) q.getSingleResult();
			Programa p = new Programa(parseLong(obj[0]));
			p.setCodigo(parseString(obj[1]));
			p.setNome(parseString(obj[2]));
			return p;
		} catch (NoResultException nr){
			return null;
		}
		
	}
	
	public List<Programa> findByIesModalidade(Long idIes, Long idModalidade) {
		String sql = "SELECT programa.ID_PROGRAMA, "
				+ "			 UPPER(programa.NM_PROGRAMA), "
				+ "			 programa.CD_PROGRAMA_PPG "
				+ "	  FROM PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pIes "
				+ "		JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = pIes.ID_PROGRAMA "
				+ "		JOIN PPG_GESTAO.PROGRAMA_SITUACAO pSit ON pSit.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL "
				+ "	  WHERE pIes.IN_IES_PRINCIPAL = :principal "
				+ "		AND pSit.ID_TP_SITUACAO_PROGRAMA NOT IN (:desativado,:emCadastro) ";
		
		if (ValidatorUtil.isNotEmpty(idIes))
			sql += "		AND pIes.ID_INSTITUICAO_ENSINO = :idIes ";
		
		if (ValidatorUtil.isNotEmpty(idModalidade))
			sql += "		AND programa.ID_PROGRAMA_MODALIDADE = :idModalidade ";
		
		sql += "	  ORDER BY programa.NM_PROGRAMA ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("desativado", TipoSituacao.DESATIVADO);
		q.setParameter("emCadastro", TipoSituacao.CADASTRO_EM_ANDAMENTO);
		
		if (ValidatorUtil.isNotEmpty(idIes))
			q.setParameter("idIes",idIes);
		
		if (ValidatorUtil.isNotEmpty(idModalidade))
			q.setParameter("idModalidade",idModalidade);
		
		List<Object[]> lista = q.getResultList();
		List<Programa> resultado = new ArrayList<Programa>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			Programa p = new Programa(parseLong(obj[i++]));
			p.setNome(parseString(obj[i++]));
			p.setCodigo(parseString(obj[i++]));
			
			if (!resultado.contains(p))
				resultado.add(p);
		}
		
		return resultado;
	}

	/**
	 * Busca a data de inicio de funcionamento de um programa baseado na data de inicio de funcionamento de seu curso mais antigo
	 * 
	 * @param idPrograma
	 * @return
	 */
	public Date findDataInicioFuncionamento(long idPrograma){
		
		String sql = "SELECT MIN(DT_FUNCIONAMENTO_PREVISTA) " +
				"     FROM CURSO.CURSO_PPG " +
				"	  WHERE ID_PROGRAMA = :idPrograma ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		try {
			return parseDate(q.getSingleResult());
		} catch (NoResultException nre) {
			return null;
		}
	}
	
	/**
	 * Busca os programas e sua instituição principal baseado nos filtros
	 * 
	 * @param nomeCodigo
	 * @param idIesPrincipal
	 * @param idAreaConhecimento
	 * @param idAreaAvaliacao
	 * @param idModalidade
	 * @param idTpSituacao
	 * @return
	 */
	public List<Programa> findGeral (long idPrograma, String nomeCodigo, long idIes, long idAreaConhecimento, long idAreaAvaliacao, long idModalidade, 
			long idTpSituacao, PaginacaoListagem paginacao){
		
		boolean wherePrograma = ValidatorUtil.isNotEmpty(idPrograma);
		boolean whereNomeCodigo = ValidatorUtil.isNotEmpty(nomeCodigo);
		boolean whereIes = ValidatorUtil.isNotEmpty(idIes);
		boolean whereAreaConhecimento = ValidatorUtil.isNotEmpty(idAreaConhecimento);
		boolean whereAreaAvaliacao = ValidatorUtil.isNotEmpty(idAreaAvaliacao);
		boolean whereModalidade = ValidatorUtil.isNotEmpty(idModalidade);
		boolean whereSituacao = ValidatorUtil.isNotEmpty(idTpSituacao);
		
		String projecao = " SELECT programa.ID_PROGRAMA, programa.NM_PROGRAMA, programa.CD_PROGRAMA_PPG, ies.ID_INSTITUICAO_ENSINO, ies.SG_INSTITUICAO_ENSINO, " +
					 	  "		   pessoaIes.NM_PESSOA, areaC.ID_AREA_CONHECIMENTO, areaC.NM_AREA_CONHECIMENTO, areaA.ID_AREA_AVALIACAO, areaA.NM_AREA_AVALIACAO, " +
					 	  "		   modalidade.ID_PROGRAMA_MODALIDADE, modalidade.NM_PROGRAMA_MODALIDADE, situacao.ID_PROGRAMA_SITUACAO, tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA, " +
					 	  "		   tpSituacao.NM_TIPO_SITUACAO, programa.CD_PROGRAMA_SNPG, programa.DT_CADASTRO, programa.DT_PRORROGACAO_PERDA_EFICACIA ";
		
		String sql = " FROM PPG_GESTAO.PROGRAMA_PPG programa " +
					 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 "	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = programaIes.ID_INSTITUICAO_ENSINO " +
					 "	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
					 "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON areaC.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " +
					 "	JOIN CORPORATIVO.AREA_AVALIACAO areaA ON areaA.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO " +
					 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " +
					 "	JOIN PPG_GESTAO.PROGRAMA_SITUACAO situacao ON situacao.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL " +
					 "	JOIN PPG_GESTAO.TP_SITUACAO_CURSO_PROGRAMA tpSituacao ON tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA = situacao.ID_TP_SITUACAO_PROGRAMA ";
		
		String clausulas = " WHERE programaIes.IN_IES_PRINCIPAL = :principal ";
		
		if (wherePrograma)
			clausulas += "AND programa.ID_PROGRAMA = :idPrograma ";
		
		if (whereNomeCodigo) 
			clausulas += " AND ("+SQLUtil.gerarLikeSemAcentos("programa.NM_PROGRAMA", ":nomeCodigo")+
						 " OR "+SQLUtil.gerarLikeSemAcentos("programa.CD_PROGRAMA_PPG", ":nomeCodigo")+") ";
		
		if (whereIes)
			clausulas += " AND ies.ID_INSTITUICAO_ENSINO = :ies";
		
		if (whereAreaConhecimento)
			clausulas += " AND areaC.ID_AREA_CONHECIMENTO = :areaC";
		
		if (whereAreaAvaliacao)
			clausulas += "	AND areaA.ID_AREA_AVALIACAO = :areaA ";
		
		if (whereModalidade)
			clausulas += "	AND modalidade.ID_PROGRAMA_MODALIDADE = :modalidade ";
		
		if (whereSituacao)
			clausulas += "	AND tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA = :situacao ";
		
		String ordem = " ORDER BY programa.ID_PROGRAMA ASC ";
		
		Query q = getEntityManager().createNativeQuery(projecao + sql + clausulas + ordem);
		
		q.setParameter("principal", Boolean.TRUE);
		
		if (wherePrograma)
			q.setParameter("idPrograma",idPrograma);
		
		if (whereNomeCodigo) 
			q.setParameter("nomeCodigo", "%"+nomeCodigo+"%");
		
		if (whereIes)
			q.setParameter("ies",idIes);
		
		if (whereAreaConhecimento)
			q.setParameter("areaC",idAreaConhecimento);
		
		if (whereAreaAvaliacao)
			q.setParameter("areaA",idAreaAvaliacao);
		
		if (whereModalidade)
			q.setParameter("modalidade",idModalidade);
		
		if (whereSituacao)
			q.setParameter("situacao",idTpSituacao);
		
		if (paginacao != null) {
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT programa.ID_PROGRAMA) "+sql+clausulas);
			
			count.setParameter("principal", Boolean.TRUE);
			
			if (wherePrograma)
				count.setParameter("idPrograma",idPrograma);
			
			if (whereNomeCodigo) 
				count.setParameter("nomeCodigo", "%"+nomeCodigo+"%");
			
			if (whereIes)
				count.setParameter("ies",idIes);
			
			if (whereAreaConhecimento)
				count.setParameter("areaC",idAreaConhecimento);
			
			if (whereAreaAvaliacao)
				count.setParameter("areaA",idAreaAvaliacao);
			
			if (whereModalidade)
				count.setParameter("modalidade",idModalidade);
			
			if (whereSituacao)
				count.setParameter("situacao",idTpSituacao);
			
			paginacao.setTotalRegistros(((BigDecimal) count.getSingleResult()).intValue());

			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<Object[]> lista = q.getResultList();
		List<Programa> programas = new ArrayList<Programa>();
		
		for (Object[] obj : lista) {
			
			int i = 0;
			
			Programa ppg = new Programa();
			ppg.setId(parseLong(obj[i++]));
			ppg.setNome(parseString(obj[i++]));
			ppg.setCodigo(parseString(obj[i++]));
			
			ppg.setIesPrincipal(new InstituicaoEnsino(parseLong(obj[i++])));
			ppg.getIesPrincipal().setSgInstituicaoEnsino(parseString(obj[i++]));
			ppg.getIesPrincipal().setNmPessoa(parseString(obj[i++]));
			
			ppg.setAreaConhecimento(new AreaConhecimento(parseLong(obj[i++])));
			ppg.getAreaConhecimento().setNome(parseString(obj[i++]));
			ppg.getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));
			
			ppg.setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			ppg.getModalidade().setNome(parseString(obj[i++]));
			
			ppg.setSituacaoPrograma(new SituacaoPrograma());
			ppg.getSituacaoPrograma().setId(parseLong(obj[i++]));
			ppg.getSituacaoPrograma().setTipoSituacao(new TipoSituacao(parseLong(obj[i++])));
			ppg.getSituacaoPrograma().getTipoSituacao().setDenominacao(parseString(obj[i++]));
			ppg.setCodigoSNPG(parseString(obj[i++]));
			ppg.setDataCadastro(parseDate(obj[i++]));
			ppg.setDataProrrogacaoPerdaEficacia(parseDate(obj[i++]));
			
			if (!programas.contains(ppg))
				programas.add(ppg);
			
		}
		
		return programas;
		
	}
	
	public Programa findById(long idPrograma){
		List<Programa> programas = findGeral(idPrograma, null, 0, 0, 0, 0, 0, null);
		if (programas.isEmpty())
			return null;
		
		return programas.iterator().next();
	}
	
	/**
	 * Método que retorna o conceito do programa passado como parâmetro.
	 * @param idPrograma
	 * @return
	 */
	public String findConceitoByPrograma(long idPrograma){
		try{
			String sql = " SELECT " + 
						 " 	(SELECT CONCEITO.DS_CONCEITO FROM PPG_GESTAO.V_PROGRAMA_PPG_CONCEITO_ATUAL CONCEITO WHERE CONCEITO.ID_PROGRAMA = programa.ID_PROGRAMA) as conceito " +
						 " FROM ppg_gestao.programa_ppg programa where programa.id_programa = :idPrograma ";
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idPrograma", idPrograma);
			q.setMaxResults(1);
			return String.valueOf(q.getSingleResult());
		}catch(NoResultException nre){
			return null;
		}
	}

	public boolean isCoordenadoraDeProgramaEmAssociacao(long idPrograma, long idIes) {
		try {
			String sql = 
				" SELECT 1 " + 
				"  FROM PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PIES " + 
				"       INNER JOIN PPG_GESTAO.PROGRAMA_IES_PERIODO PIP ON PIP.ID_PROGRAMA_IES_PERIODO = PIES.ID_PROGRAMA_IES_PERIODO " + 
				" WHERE PIES.ID_PROGRAMA = :idPrograma " + 
				"   AND PIP.DH_INICIO <= SYSDATE " + 
				"   AND (PIP.DH_FIM IS NULL OR PIP.DH_FIM > SYSDATE) " + 
				"   AND PIES.ID_INSTITUICAO_ENSINO = :idIes " + 
				"   AND PIES.IN_IES_PRINCIPAL = 1 " + 
				"   AND (SELECT COUNT(*)  " + 
				"          FROM PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PIES2 " + 
				"               INNER JOIN PPG_GESTAO.PROGRAMA_IES_PERIODO PIP2 ON PIP2.ID_PROGRAMA_IES_PERIODO = PIES2.ID_PROGRAMA_IES_PERIODO " + 
				"         WHERE PIES2.ID_PROGRAMA = PIES.ID_PROGRAMA " + 
				"           AND PIP2.DH_INICIO <= SYSDATE " + 
				"           AND (PIP2.DH_FIM IS NULL OR PIP2.DH_FIM > SYSDATE)) > 1 ";
			
			Query q = getEntityManager().createNativeQuery(sql);
			
			q.setParameter("idPrograma", idPrograma);
			q.setParameter("idIes", idIes);
			
			int num =  ((BigDecimal) q.getSingleResult()).intValue();
			
			return num > 0;
		} catch (NoResultException e) {
			return false;
		}
	}
	
	public boolean countRelatorioSintetizadoPrograma(long idIes, String nmPrograma, List<String> conceitosSelecionados, String statusJuridico, 
			long idRegiao, long idUf, long idSituacao, long idModalidade, long idGrauAcademico, List<AreaAvaliacao> areasAvaliacaoSelecionadas, long idConhecimento){
		
		boolean whereIes = idIes > 0; 
		boolean wherePrograma = (nmPrograma != null && !nmPrograma.equals(""));
		boolean whereStatusJuridico = (statusJuridico != null && !statusJuridico.equals(""));
		boolean whereConceito = (conceitosSelecionados != null && !conceitosSelecionados.isEmpty()); 
		boolean whereRegiao = idRegiao > 0; 
		boolean whereUf = idUf > 0; 
		boolean whereSituacao = idSituacao > 0;
		boolean whereModalidade = idModalidade > 0;
		boolean whereGrauAcademico = idGrauAcademico > 0;
		boolean whereArea = (areasAvaliacaoSelecionadas != null && !areasAvaliacaoSelecionadas.isEmpty()); 
		boolean whereConhecimento = idConhecimento > 0;
		
		String sql = 	  " SELECT DISTINCT programa.ID_PROGRAMA, programa.CD_PROGRAMA_PPG, programa.NM_PROGRAMA,  "
						+ " tprs.NM_TIPO_SITUACAO as ppg_situacao, "
						+ " modalidade.SG_PROGRAMA_MODALIDADE, modalidade.NM_PROGRAMA_MODALIDADE, "
						+ " ( "
						+ "		SELECT tipo_regime.nm_tipo_regime_letivo "
						+ "		FROM ppg_gestao.programa_tipo_regime_letivo pt "
						+ "		JOIN ppg_gestao.tipo_regime_letivo tipo_regime ON tipo_regime.id_tipo_regime_letivo = pt.id_tipo_regime_letivo "
						+ "		WHERE pt.id_programa = programa.id_programa "
						+ "		AND pt.ano_inicio = ( "
						+ "			SELECT MAX(max_pt.ano_inicio) "
						+ "			FROM ppg_gestao.programa_tipo_regime_letivo max_pt "
						+ "			WHERE max_pt.ano_inicio <= EXTRACT(YEAR FROM SYSDATE) "
						+ "			AND max_pt.id_programa = pt.id_programa "
						+ "		) "
						+ " ) as nm_TIPO_REGIME_LETIVO, " 
						
						+ "("
						+ "		SELECT MIN(cppg.DT_FUNCIONAMENTO_PREVISTA) "
						+ "		FROM curso.curso_ppg cppg"
						+ "		WHERE cppg.id_programa = programa.id_programa"
						+ ") "
						+ "AS DT_INICIO, "
						
						/*+ "("
						+ "		SELECT CASE WHEN COUNT(pierede.ID_PROGRAMA_INSTITUICAO_ENSINO) <= 1 THEN 'NÃO'"
						+ "	      	   ELSE 'SIM' "
						+ "	    END AS em_rede "
						+ "	    FROM PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pierede"
						+ "			    INNER JOIN PPG_GESTAO.PROGRAMA_PPG programa ON pierede.ID_PROGRAMA = programa.ID_PROGRAMA "
						+ "			    INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pie ON pie.ID_PROGRAMA = programa.ID_PROGRAMA "
						+ "			    INNER JOIN ppg_gestao.programa_ies_periodo periodo ON periodo.id_programa_ies_periodo = pierede.id_programa "
						+ "	    WHERE pierede.ID_PROGRAMA = pie.ID_PROGRAMA AND (periodo.DH_FIM IS NULL OR periodo.DH_FIM > sysdate)"
						+ ")"
						+ " as em_rede,"*/
						
						+ "("
						+ "SELECT MAX(dtcppg.DT_SITUACAO_CURSO) " 
						+ "    FROM PPG_GESTAO.CURSO_SITUACAO dtcppg" 
						+ "    INNER JOIN CURSO.CURSO_PPG CPPG ON CPPG.ID_CURSO_SITUACAO_ATUAL = dtcppg.ID_CURSO_SITUACAO" 
						+ "    INNER JOIN PPG_GESTAO.PROGRAMA_PPG PPGDESATIVACAO ON PPGDESATIVACAO.ID_PROGRAMA = CPPG.ID_PROGRAMA " 
						+ "    WHERE dtcppg.ID_TIPO_SITUACAO = 3" 
						+ "    AND PPGDESATIVACAO.ID_PROGRAMA = programa.ID_PROGRAMA"
						+ ")"
						+ " AS dt_desativacao_programa,"
						
						+ " ce.DS_CORREIO_ELETRONICO, av.NM_AREA_AVALIACAO, ac.cd_area_conhecimento, ac.nm_area_conhecimento, "
						+ " curso.ID_CURSO, curso.CD_CURSO_PPG, curso.NM_CURSO, curso.IN_TIPO_CURSO, "
						+ " curso.DT_FUNCIONAMENTO_PREVISTA, curso.DT_RECOMENDACAO, "
						+ " tcs.NM_TIPO_SITUACAO as tp_sit_curso, "
						
						+ " curso.fc_curso_conceito(curso.id_curso) as NOTA_CONCEITO, "
						
						+ " grau.id_grau_academico, grau.nm_grau_academico, "
						+ " pie.ID_PROGRAMA_INSTITUICAO_ENSINO, pie.IN_IES_PRINCIPAL, "
						+ " ie.CD_INSTITUICAO_CAPES, ie.AN_IGC, ie.NR_CONTINUO_IGC, ie.NR_FAIXA_IGC, " 
						+ " ie.NR_LATITUDE, ie.NR_LONGITUDE, ie.SG_INSTITUICAO_ENSINO, "
						+ " pessoa_ies.nm_pessoa as nm_ies, COALESCE(ie.CS_STATUS_JURIDICO, '-'), "
						+ " COALESCE(coordenador.DS_CORREIO_ELETRONICO, '-'), "
						+ " COALESCE(endereco.NM_BAIRRO, '-'), COALESCE(municipio.NM_MUNICIPIO, '-'), COALESCE(uf.NM_UF, '-'), COALESCE(REGIAO.NM_REGIAO, '-'), "
						+ " telefone.cd_area, telefone.nr_telefone, COALESCE(coordenador.nm_pessoa, '-'),  COALESCE(endereco.ds_logradouro, '-'), COALESCE(endereco.nr_cep, '-'), " 
						+ "	situacao_curso.ID_TIPO_SITUACAO, situacao_curso.DT_SITUACAO_CURSO, "
						+ "	(SELECT CONCEITO.DS_CONCEITO FROM PPG_GESTAO.V_PROGRAMA_PPG_CONCEITO_ATUAL CONCEITO WHERE CONCEITO.ID_PROGRAMA = programa.ID_PROGRAMA), "
						+ " (SELECT LISTAGG(CASE " 
						+ "                   WHEN CURSO_PPG.ID_GRAU_ACADEMICO = 27 THEN 'ME' " 
						+ "                   WHEN CURSO_PPG.ID_GRAU_ACADEMICO = 28 THEN 'DO' "
						+ "                   WHEN CURSO_PPG.ID_GRAU_ACADEMICO = 30 THEN 'MP' "
						+ "                   WHEN CURSO_PPG.ID_GRAU_ACADEMICO = 31 THEN 'DP' "
						+ "                 END, '/') WITHIN GROUP (ORDER BY CURSO_PPG.ID_GRAU_ACADEMICO) " 
						+ "    FROM CURSO.CURSO_PPG CURSO_PPG "
						+ "   WHERE CURSO_PPG.ID_PROGRAMA = programa.ID_PROGRAMA), "
						+ "   c.NM_COLEGIO "
				 	
					  	//Programa, Situação do programa, Modalidade
					  	+ " FROM PPG_GESTAO.PROGRAMA_PPG programa "
						+ " INNER JOIN PPG_GESTAO.PROGRAMA_SITUACAO situacao_programa ON situacao_programa.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL "
						+ " INNER JOIN PPG_GESTAO.TP_SITUACAO_CURSO_PROGRAMA tprs ON tprs.ID_TP_SITUACAO_CURSO_PROGRAMA = situacao_programa.ID_TP_SITUACAO_PROGRAMA "
						+ " INNER JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa. ID_PROGRAMA_MODALIDADE "
						
						//Área conhecimento e Avaliação
						+ " INNER JOIN CORPORATIVO.area_conhecimento ac ON ac.id_area_conhecimento = programa.ID_AREA_CONHECIMENTO_ATUAL "
						+ " INNER JOIN CORPORATIVO.AREA_AVALIACAO av ON av.id_area_avaliacao = ac.id_area_avaliacao "
						
						//Colégio
						+ " INNER JOIN CORPORATIVO.COLEGIO_AREA_AVALIACAO cav ON cav.id_area_avaliacao = av.id_area_avaliacao "
						+ " INNER JOIN CORPORATIVO.COLEGIO c ON c.id_colegio = cav.id_colegio "
						
						//ProgramaInstituicaoEnsino, IES, 
						+ " INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pie ON pie.ID_PROGRAMA = programa.ID_PROGRAMA "
						+ " INNER JOIN corporativo.INSTITUICAO_ENSINO ie ON ie.ID_INSTITUICAO_ENSINO = pie.ID_INSTITUICAO_ENSINO "
						+ " INNER JOIN corporativo.pessoa pessoa_ies ON pessoa_ies.id_pessoa = ie.ID_INSTITUICAO_ENSINO "
						
						//Endereço do Programa
						+ " INNER JOIN CORPORATIVO.ENDERECO_FISICO endereco ON endereco.ID_ENDERECO_FISICO = pie.ID_ENDERECO_FISICO " 
						+ " INNER JOIN CORPORATIVO.MUNICIPIO municipio ON municipio.ID_MUNICIPIO = endereco.ID_MUNICIPIO "
						+ " INNER JOIN CORPORATIVO.uf uf ON uf.ID_UF = municipio.ID_UF " 
						+ " INNER JOIN CORPORATIVO.REGIAO REGIAO ON REGIAO.ID_REGIAO = uf.ID_REGIAO "
						
						//Email do Programa e Telefone
						+ " LEFT JOIN CORPORATIVO.CORREIO_ELETRONICO ce ON ce.ID_CORREIO_ELETRONICO = pie.ID_CORREIO_ELETRONICO "
						+ " LEFT JOIN ppg_gestao.PROG_INSTITUICAO_ENSINO_TEL prog_tel ON prog_tel.ID_PROGRAMA_INSTITUICAO_ENSINO = pie.ID_PROGRAMA_INSTITUICAO_ENSINO "
						+ " LEFT JOIN corporativo.telefone telefone ON (telefone.id_telefone = prog_tel.id_telefone AND telefone.cs_tipo_fisico <> :notFax)"
						
						
						//Curso, Situação do Curso, Nível
						+ " INNER JOIN curso.CURSO_PPG curso ON curso.ID_PROGRAMA = programa.ID_PROGRAMA "
						+ " INNER JOIN PPG_GESTAO.CURSO_SITUACAO situacao_curso ON situacao_curso.ID_CURSO_SITUACAO = curso.ID_CURSO_SITUACAO_ATUAL "  
						+ " INNER JOIN PPG_GESTAO.TP_SITUACAO_CURSO_PROGRAMA tcs ON tcs.ID_TP_SITUACAO_CURSO_PROGRAMA = situacao_curso.ID_TIPO_SITUACAO "
						+ " INNER JOIN corporativo.grau_academico grau ON grau.id_grau_academico = curso.id_grau_academico "
						+ " JOIN ppg_gestao.programa_ies_periodo periodo on periodo.id_programa_ies_periodo = pie.id_programa_ies_periodo "
				      	
						//Coordenador do Programa
						+ " LEFT JOIN ( "
						+ " 			SELECT relProgIes.ID_PROGRAMA_SNPG, coord.ID_PESSOA, coord.NM_PESSOA, ir.ID_IDENTIFICADOR_REGISTRADO, "
						+ "  			ir.DS_IDENTIFICADOR_REGISTRADO, email.ID_CORREIO_ELETRONICO, email.DS_CORREIO_ELETRONICO, tel.ID_TELEFONE, "
						+ " 			tel.CD_AREA, tel.NR_TELEFONE, superPapel.ID_PESSOA AS ID_IES "
						+ "  			FROM CORPORATIVO.RELACIONAMENTO_PROGRAMA_IES relProgIes "
						+ "  			JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel  ON relProgIes.ID_RELACIONAMENTO = rel.ID_RELACIONAMENTO "
						+ "  			JOIN CORPORATIVO.RELACIONAMENTO_OCORRENCIA relO ON relO.ID_RELACIONAMENTO = rel.ID_RELACIONAMENTO "
						+ "  			JOIN CORPORATIVO.PAPEL_PESSOA papel  ON papel.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL "
						+ "  			JOIN CORPORATIVO.PAPEL_PESSOA superPapel  ON superPapel.ID_PAPEL_PESSOA = rel.ID_SUPER_PAPEL "
						+ "  			JOIN CORPORATIVO.PESSOA coord  ON papel.ID_PESSOA = coord.ID_PESSOA "
						+ "  			LEFT JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO ir  ON ir.ID_PESSOA = coord.ID_PESSOA AND ir.ID_TIPO_IDENTIFICADOR IN (:CPF)"
						+ "  			LEFT JOIN CORPORATIVO.CORREIO_ELETRONICO email  ON email.ID_PESSOA = coord.ID_PESSOA "
						+ "					AND email.ID_FINALIDADE_ENDERECO IN (:contato) AND email.IN_PRINCIPAL_FINALIDADE = :finalidade "
						+ "  			LEFT JOIN CORPORATIVO.TELEFONE tel  ON tel.ID_PESSOA = coord.ID_PESSOA "
						+ "  				AND tel.ID_FINALIDADE_ENDERECO IN (:contato) AND tel.IN_PRINCIPAL_FINALIDADE = :finalidade "
						+ "  			WHERE (relProgIes.DT_FIM_VIGENCIA IS NULL OR relProgIes.DT_FIM_VIGENCIA >= :hoje) "
						+ "  				AND ( relO.dt_fim_relacionamento IS NULL OR TRUNC(relO.dt_fim_relacionamento) >= TRUNC(:hoje)) "
						+ " ) coordenador ON coordenador.ID_PROGRAMA_SNPG = programa.ID_PROGRAMA "
						+ " AND coordenador.ID_IES = pie.ID_INSTITUICAO_ENSINO "
						+ " WHERE ROWNUM = 1 "
						+ " AND (periodo.DH_FIM IS NULL or periodo.DH_FIM > sysdate) ";
		
		if(whereIes)
			sql += " AND ie.ID_INSTITUICAO_ENSINO = :idIes ";
		if(wherePrograma) 
			sql += 	" AND ( " + SQLUtil.gerarLikeSemAcentos("programa.NM_PROGRAMA",":nmPrograma ") +
					"		OR " + SQLUtil.gerarLikeSemAcentos("programa.CD_PROGRAMA_PPG",":nmPrograma ") +
					" ) ";
		
		if(whereConceito){
			sql += 	" AND programa.id_programa IN ( " +
					"	SELECT DISTINCT vwconceito.id_programa " +
					"	FROM curso.vw_curso_conceito vwconceito " +
					"	WHERE " + SQLUtil.gerarStringInAsString("vwconceito.cs_conceito", conceitosSelecionados) +
					" ) ";
		}
		if(whereStatusJuridico)
			sql += " AND UPPER(ie.CS_STATUS_JURIDICO) = :statusJuridico ";
		if(whereRegiao)
			sql += " AND REGIAO.ID_REGIAO = :idRegiao ";
		if(whereUf)
			sql += " AND uf.ID_UF = :idUf ";
		if(whereSituacao)
			sql += " AND tprs.ID_TP_SITUACAO_CURSO_PROGRAMA = :idSituacao ";
		if(whereModalidade)
			sql += " AND modalidade.ID_PROGRAMA_MODALIDADE = :idModalidade ";
		if(whereGrauAcademico)
			sql += " AND grau.id_grau_academico = :idGrauAcademico ";
		if(whereArea)
			sql += " AND "+ SQLUtil.gerarStringInPersistDB("av.id_area_avaliacao", areasAvaliacaoSelecionadas);
		if(whereConhecimento)
			sql += " AND ac.id_area_conhecimento = :idConhecimento ";
		
		sql += " ORDER BY programa.NM_PROGRAMA ASC, pie.IN_IES_PRINCIPAL DESC, pessoa_ies.nm_pessoa ASC ";
			
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("notFax", "X");
		q.setParameter("CPF", TipoIdentificadorRegistrado.CPF);
		q.setParameter("hoje", new Date(), TemporalType.DATE);
		q.setParameter("contato", TipoFinalidadeEndereco.CONTATO);
		q.setParameter("finalidade", new Character('S'));
		
		if(whereIes)
			q.setParameter("idIes", idIes);
		if(wherePrograma)
			q.setParameter("nmPrograma", "%"+nmPrograma.toUpperCase()+"%");
		if(whereStatusJuridico)
			q.setParameter("statusJuridico", statusJuridico.toUpperCase());
		if(whereRegiao)
			q.setParameter("idRegiao", idRegiao);
		if(whereUf)
			q.setParameter("idUf", idUf);
		if(whereSituacao)
			q.setParameter("idSituacao", idSituacao);
		if(whereModalidade)
			q.setParameter("idModalidade", idModalidade);
		if(whereGrauAcademico)
			q.setParameter("idGrauAcademico", idGrauAcademico);
		if(whereConhecimento)
			q.setParameter("idConhecimento", idConhecimento);
		
		return isNotEmpty(q.getResultList());
	}

	@Override
	public List<ProgramaAdapter> findByInstituicoesEnsino(List<Long> ids) {
		String sql = " select distinct p.id, p.nome,p.codigo, p.codigoSNPG, p.modalidade " +
				" from ProgramaInstituicaoEnsino progIes " +
				" inner join progIes.programa p " +
				" inner join progIes.instituicaoEnsino ies " +
				" inner join p.situacaoPrograma situacao " +
				" inner join progIes.periodoAtual periodo " +
				" where (periodo.dataExclusao IS NULL or periodo.dataExclusao > sysdate) " +
				" and p.codigo is not null "+
				" AND situacao.tipoSituacao.id NOT IN " + SQLUtil.gerarStringIn(TipoSituacao.CADASTRO_EM_ANDAMENTO, TipoSituacao.DESATIVADO);
		
		if(!ValidatorUtil.isEmpty(ids))
			sql += " AND " + SQLUtil.gerarStringIn("ies.id", ids);
		
		sql += " ORDER BY upper(p.nome) ";
		
		Query q = getEntityManager().createQuery(sql.toString());			
		
		List<Programa> resultado = new ArrayList<Programa>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object obj[] :lista){
			int i = 0;
			
			Programa p = new Programa();
			
			p.setId((long) obj[i++]);
			p.setNome((String) obj[i++]);
			p.setCodigo((String) obj[i++]);			
			p.setCodigoSNPG((String) obj[i++]);
			p.setModalidade((ProgramaModalidade)obj[i++]);
			
			resultado.add(p);
		}
		
		List<ProgramaAdapter> programasAdapter = new ArrayList<ProgramaAdapter>();
		
		for(Programa p : resultado)
			programasAdapter.add(p);
		
		return programasAdapter;
	}
	
	public List<ProgramaAdapter> findByCodigo(List<String> codigosPpg){
		
		String sql = " SELECT distinct(prog.ID_PROGRAMA), prog.NM_PROGRAMA, prog.CD_PROGRAMA_PPG " + 
					 " FROM PPG_GESTAO.PROGRAMA_PPG prog " +
					 " WHERE " + SQLUtil.gerarStringInAsString("prog.CD_PROGRAMA_PPG", codigosPpg);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		List<Object[]> lista = q.getResultList();
		List<ProgramaAdapter> programas = new ArrayList<>();
		
		for(Object[] obj : lista) {
			int i = 0;
			
			Programa ppg = new Programa(parseLong(obj[i++]));
			ppg.setNome(parseString(obj[i++]));
			ppg.setCodigo(parseString(obj[i++]));
			
			programas.add(ppg);
					
		}
		
		return programas;
	}

	/**
	 * Método que retorna uma lista de {@link Programa} com base na instituição passada como parâmetro
	 * O boolean iesPrincipal indica se a instituição é a instituição principal do programa
	 * @param idIES
	 * @param iesPrincipal
	 * @param somenteAtivos
	 * @return
	 */
	public List<Programa> findSuspensaoTemporariaByIES(long idIES, Boolean iesPrincipal, boolean somenteAtivos) {

		StringBuilder hql = new StringBuilder(	" select distinct p.id, p.nome,p.codigo, p.codigoSNPG, p.modalidade " +
				" from ProgramaInstituicaoEnsino progIes " +
				" inner join progIes.programa p " +
				" inner join progIes.instituicaoEnsino ies " +
				" inner join p.situacaoPrograma situacao " +
				" inner join progIes.periodoAtual periodo " +
				" where (periodo.dataExclusao IS NULL or periodo.dataExclusao > sysdate) " +
				" and ies.id = :idIES " +
				" and p.codigo is not null ");

		if(somenteAtivos){
			hql.append(" AND situacao.tipoSituacao.id NOT IN " + SQLUtil.gerarStringIn(TipoSituacao.CADASTRO_EM_ANDAMENTO, TipoSituacao.DESATIVADO, TipoSituacao.PERDA_EFICACIA, TipoSituacao.SUSPENSAO_TEMPORARIA));
		}

		if(!ValidatorUtil.isEmpty(iesPrincipal)){
			hql.append(" AND progIes.principal = :iesPrincipal ");
		}

		hql.append(" ORDER BY upper(p.nome) ");

		Query q = getEntityManager().createQuery(hql.toString());
		q.setParameter("idIES", idIES);

		if(!ValidatorUtil.isEmpty(iesPrincipal)){
			q.setParameter("iesPrincipal", iesPrincipal);
		}

		List<Programa> resultado = new ArrayList<Programa>();

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object obj[] :lista){
			int i = 0;

			Programa p = new Programa();

			p.setId((long) obj[i++]);
			p.setNome((String) obj[i++]);
			p.setCodigo((String) obj[i++]);
			p.setCodigoSNPG((String) obj[i++]);
			p.setModalidade((ProgramaModalidade)obj[i++]);

			resultado.add(p);
		}

		return resultado;

	}

	public HashMap<Programa, List<ProgramaIesPrincipal>> findAtuacaoIESPrincipal(Long idIes, Long idPrograma,
			Long idArea, Long grandeAreaConsulta, Long modalidadeEnsinoConsulta, Date dataInicio, Date dataFim) {

		Long idIesPrincipal;
		boolean whereIes = (idIes != null && idIes > 0 ? true : false);
		boolean wherePrograma = (idPrograma != null && idPrograma > 0 ? true : false);
		boolean whereArea = (idArea != null && idArea > 0 ? true : false);
		boolean whereGrandeArea = (grandeAreaConsulta != null && grandeAreaConsulta > 0 ? true : false);
		boolean whereModalidadeEnsinoConsulta = (modalidadeEnsinoConsulta != null && modalidadeEnsinoConsulta > 0 ? true
				: false);
		boolean wherePeriodo = (isNotEmpty(dataInicio) && isNotEmpty(dataFim)) ? true : false;

		String sql = " SELECT ppgIesPrinc.ID_PROGRAMA_IES_PRINCIPAL, ppg.ID_PROGRAMA, ppg.CD_PROGRAMA_SNPG, ppg.NM_PROGRAMA," + " av.NM_AREA_AVALIACAO ,"
				+ " CORPORATIVO.fc_grande_area_conhecimento(area.CD_AREA_CONHECIMENTO, 2) AS NM_GRANDE_AREA, "
				+ " ppgMod.NM_PROGRAMA_MODALIDADE, modEns.NM_MODALIDADE_ENSINO, ies.CD_INSTITUICAO_CAPES AS CD_IES, "
				+ " peIes.NM_PESSOA AS NM_IES, ies.SG_INSTITUICAO_ENSINO AS SG_IES, uf.SG_UF, ppgIesPrinc.DH_INICIO, "
				+ " ppgIesPrinc.DH_FIM " + " FROM PPG_GESTAO.PROGRAMA_IES_PRINCIPAL ppgIesPrinc "
				+ " JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO ppgIes ON ppgIes.ID_PROGRAMA_INSTITUICAO_ENSINO = ppgIesPrinc.ID_PROGRAMA_INSTITUICAO_ENSINO "
				+ " LEFT JOIN CORPORATIVO.ENDERECO_FISICO endIes ON endIes.ID_ENDERECO_FISICO = ppgIes.ID_ENDERECO_FISICO "
				+ " LEFT JOIN CORPORATIVO.MUNICIPIO mun ON mun.ID_MUNICIPIO = endIes.ID_MUNICIPIO "
				+ " LEFT JOIN CORPORATIVO.UF uf ON uf.ID_UF = mun.ID_UF "
				+ " JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = ppgIes.ID_INSTITUICAO_ENSINO "
				+ " JOIN CORPORATIVO.PESSOA peIes ON peIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO "
				+ " JOIN PPG_GESTAO.PROGRAMA_PPG ppg ON ppg.ID_PROGRAMA = ppgIes.ID_PROGRAMA "
				+ " JOIN PPG_GESTAO.PROGRAMA_MODALIDADE ppgMod ON ppgMod.ID_PROGRAMA_MODALIDADE = ppg.ID_PROGRAMA_MODALIDADE "
				+ " JOIN CORPORATIVO.MODALIDADE_ENSINO modEns ON modEns.ID_MODALIDADE_ENSINO = ppg.ID_MODALIDADE_ENSINO "
				+ " JOIN CORPORATIVO.AREA_CONHECIMENTO area ON area.ID_AREA_CONHECIMENTO = ppg.ID_AREA_CONHECIMENTO_ATUAL "
				+ " JOIN CORPORATIVO.AREA_AVALIACAO av ON av.ID_AREA_AVALIACAO = area.ID_AREA_AVALIACAO  "
				+ " WHERE 1=1 ";

		if (whereIes)
			sql += "AND ies.ID_INSTITUICAO_ENSINO = :idIes ";

		if (wherePrograma)
			sql += "AND ppg.ID_PROGRAMA = :idPrograma ";

		if (whereArea)
			sql += "AND area.ID_AREA_AVALIACAO = :idArea ";

		if (whereGrandeArea)
			sql += "AND CORPORATIVO.fc_grande_area_conhecimento(area.CD_AREA_CONHECIMENTO, 3) = :grandeAreaConsulta ";

		if (whereModalidadeEnsinoConsulta)
			sql += "AND modEns.ID_MODALIDADE_ENSINO = :modalidadeEnsinoConsulta ";

		if (wherePeriodo) {
			if (dataInicio != null)
				sql += " AND (:dataInicio = ppgIesPrinc.DH_INICIO) ";
			else if (dataFim != null)
				sql += " AND (:dataFim = ppgIesPrinc.DH_FIM) ";
		}
		sql += "ORDER BY ppg.ID_PROGRAMA, ppgIesPrinc.DH_INICIO DESC , ppgIesPrinc.DH_FIM DESC";

		Query q = getEntityManager().createNativeQuery(sql);

		if (whereIes)
			q.setParameter("idIes", idIes);

		if (wherePrograma)
			q.setParameter("idPrograma", idPrograma);

		if (whereArea)
			q.setParameter("idArea", idArea);

		if (whereGrandeArea)
			q.setParameter("grandeAreaConsulta", grandeAreaConsulta);

		if (whereModalidadeEnsinoConsulta)
			q.setParameter("modalidadeEnsinoConsulta", modalidadeEnsinoConsulta);

		if (wherePeriodo) {
			q.setParameter("dataInicio", dataInicio);
			q.setParameter("dataFim", dataFim);
		}

		HashMap<Programa, List<ProgramaIesPrincipal>> mapa = new HashMap<Programa, List<ProgramaIesPrincipal>>();

		long idProgramaOld = 0;

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object obj[] : lista) {
			int i = 0;

			Programa programa = new Programa();
			ProgramaIesPrincipal pIES = new ProgramaIesPrincipal();
            idIesPrincipal = ((BigDecimal) obj[i++]).longValue();
            pIES.setId(idIesPrincipal);
			idPrograma = ((BigDecimal) obj[i++]).longValue();
			programa.setId(idPrograma);
			programa.setCodigo((String) obj[i++]);
			programa.setNome((String) obj[i++]);
			programa.setNmAreaAvaliacao((String) obj[i++]);
			programa.setNmGrandeArea((String) obj[i++]);
			programa.setNmProgramaModalidade((String) obj[i++]);
			programa.setNmModalidadeEnsino((String) obj[i++]);

			pIES.setCdIES((String) obj[i++]);
			pIES.setNmIES((String) obj[i++]);
			pIES.setSgIES((String) obj[i++]);
			pIES.setSgUF((String) obj[i++]);
			pIES.setDataInclusao((Date) obj[i++]);
			pIES.setDataExclusao((Date) obj[i++]);

			if (idPrograma != idProgramaOld) {
				mapa.put(programa, new ArrayList<ProgramaIesPrincipal>());
				mapa.get(programa).add(pIES);
			} else {
				mapa.get(programa).add(pIES);
			}
			idProgramaOld = idPrograma;
		}
		return mapa;
	}

	public List<Programa> findByIesIncluiDesativados(long idIES) {
		
		StringBuilder hql = new StringBuilder(	" select distinct p.id, situacao.tipoSituacao.id, p.nome, p.codigo, p.codigoSNPG, p.modalidade " +
												" from ProgramaInstituicaoEnsino progIes " +
												" inner join progIes.programa p " +
												" inner join progIes.instituicaoEnsino ies " +
												" inner join p.situacaoPrograma situacao " +
												" inner join progIes.periodoAtual periodo " +
												" where (periodo.dataExclusao IS NULL or periodo.dataExclusao > sysdate) " +
												" and ies.id = :idIES " +
												" and p.codigo is not null ");
		
		
		hql.append(" ORDER BY upper(p.nome) ");
		
		Query q = getEntityManager().createQuery(hql.toString());			
		q.setParameter("idIES", idIES);
		
		
		List<Programa> resultado = new ArrayList<Programa>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object obj[] :lista){
			int i = 0;
		
			Programa p = new Programa();
		
			p.setId((long) obj[i++]); 
			SituacaoPrograma situacao = new SituacaoPrograma();
			situacao.setId((long) obj[i++]);
			p.setSituacaoPrograma(situacao);
			p.setNome((String) obj[i++]);
		
			p.setCodigo((String) obj[i++]);	
			p.setCodigoSNPG((String) obj[i++]);
			p.setModalidade((ProgramaModalidade)obj[i++]);
			resultado.add(p);
		}
		
		return resultado;
	}
	
	public List<ProgramaAdapter> findByInstituicaoEnsinoDesativados(long idIES){
		List<Programa> programas = findByIesIncluiDesativados(idIES);
		
		List<ProgramaAdapter> programasAdapter = new ArrayList<ProgramaAdapter>();
		
		for(Programa p : programas)
			programasAdapter.add(p);
		
		return programasAdapter;
	}
	
	
	
	@SuppressWarnings("unchecked")
	public List<ProgramaIesPrincipal> findExistePrograma() {
		String sql =
			    "WITH programa AS ( " +
			    "    SELECT DISTINCT ppg.ID_PROGRAMA " +
			    "    FROM PPG_GESTAO.PROGRAMA_PPG ppg " +
			    "    JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO ppgIes " +
			    "         ON ppgIes.ID_PROGRAMA = ppg.ID_PROGRAMA " +
			    "    WHERE 1=1 " +
			    "      AND ( ppgIes.IN_IES_PRINCIPAL = 1 " +
			    "            OR EXISTS ( " +
			    "                SELECT 1 " +
			    "                FROM PPG_GESTAO_LOG.PROGRAMA_INSTITUICAO_ENSINO ppgIesLog " +
			    "                WHERE ppgIesLog.ID_PROGRAMA_INSTITUICAO_ENSINO = ppgIes.ID_PROGRAMA_INSTITUICAO_ENSINO " +
			    "                  AND ppgIesLog.IN_IES_PRINCIPAL = 1 " +
			    "            ) " +
			    "      ) " +
			    "      AND NOT EXISTS ( " +
			    "            SELECT 1 " +
			    "            FROM PPG_GESTAO.PROGRAMA_IES_PRINCIPAL pip " +
			    "            WHERE pip.ID_PROGRAMA_INSTITUICAO_ENSINO = ppgIes.ID_PROGRAMA_INSTITUICAO_ENSINO " +
			    "      ) " +
			    "), " +
			    "base AS ( " +
			    "    SELECT r.ID_PROGRAMA, " +
			    "           r.ID_PROGRAMA_INSTITUICAO_ENSINO, " +
			    "           r.DT_ATUALIZACAO AS DATA_INICIO " +
			    "    FROM PPG_GESTAO_LOG.PROGRAMA_INSTITUICAO_ENSINO r " +
			    "    JOIN programa p ON r.ID_PROGRAMA = p.ID_PROGRAMA " +
			    "    WHERE r.IN_IES_PRINCIPAL = 1 " +
			    "      AND r.TP_ATUALIZACAO IN ('U','I') " +
			    "), " +
			    "mudancas AS ( " +
			    "    SELECT ID_PROGRAMA, " +
			    "           ID_PROGRAMA_INSTITUICAO_ENSINO, " +
			    "           DATA_INICIO " +
			    "    FROM ( " +
			    "        SELECT b.*, " +
			    "               LAG(ID_PROGRAMA_INSTITUICAO_ENSINO) OVER (PARTITION BY ID_PROGRAMA ORDER BY DATA_INICIO) AS anterior " +
			    "        FROM base b " +
			    "    ) " +
			    "    WHERE anterior IS NULL OR anterior <> ID_PROGRAMA_INSTITUICAO_ENSINO " +
			    "), " +
			    "com_data_fim AS ( " +
			    "    SELECT ID_PROGRAMA, " +
			    "           ID_PROGRAMA_INSTITUICAO_ENSINO, " +
			    "           DATA_INICIO, " +
			    "           LEAD(DATA_INICIO) OVER (PARTITION BY ID_PROGRAMA ORDER BY DATA_INICIO) AS DATA_FIM " +
			    "    FROM mudancas " +
			    "), " +
			    "ultima_historica AS ( " +
			    "    SELECT * " +
			    "    FROM ( " +
			    "        SELECT ID_PROGRAMA, " +
			    "               ID_PROGRAMA_INSTITUICAO_ENSINO, " +
			    "               DATA_INICIO, " +
			    "               ROW_NUMBER() OVER (PARTITION BY ID_PROGRAMA ORDER BY DATA_INICIO DESC) AS RN " +
			    "        FROM mudancas " +
			    "    ) " +
			    "    WHERE RN = 1 " +
			    "), " +
			    "ies_atual AS ( " +
			    "    SELECT pie.ID_PROGRAMA, " +
			    "           pie.ID_PROGRAMA_INSTITUICAO_ENSINO AS atual, " +
			    "           ueh.ID_PROGRAMA_INSTITUICAO_ENSINO AS historica, " +
			    "           ueh.DATA_INICIO AS historica_inicio " +
			    "    FROM PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pie " +
			    "    JOIN ultima_historica ueh ON ueh.ID_PROGRAMA = pie.ID_PROGRAMA " +
			    "    WHERE pie.IN_IES_PRINCIPAL = 1 " +
			    "), " +
			    "fechamento AS ( " +
			    "    SELECT cdf.ID_PROGRAMA, " +
			    "           cdf.ID_PROGRAMA_INSTITUICAO_ENSINO, " +
			    "           cdf.DATA_INICIO, " +
			    "           ia.historica_inicio AS DATA_FIM " +
			    "    FROM com_data_fim cdf " +
			    "    JOIN ies_atual ia ON ia.ID_PROGRAMA = cdf.ID_PROGRAMA " +
			    "    WHERE cdf.DATA_FIM IS NULL " +
			    "      AND ia.atual <> ia.historica " +
			    "), " +
			    "abertura AS ( " +
			    "    SELECT ia.ID_PROGRAMA, " +
			    "           ia.atual AS ID_PROGRAMA_INSTITUICAO_ENSINO, " +
			    "           ia.historica_inicio AS DATA_INICIO, " +
			    "           NULL AS DATA_FIM " +
			    "    FROM ies_atual ia " +
			    "    WHERE ia.atual <> ia.historica " +
			    "), " +
			    "historico_final AS ( " +
			    "    SELECT * FROM com_data_fim WHERE DATA_FIM IS NOT NULL " +
			    "    UNION ALL " +
			    "    SELECT * FROM fechamento " +
			    "    UNION ALL " +
			    "    SELECT * FROM abertura " +
			    "    UNION ALL " +
			    "    SELECT * FROM com_data_fim WHERE DATA_FIM IS NULL AND ID_PROGRAMA NOT IN ( " +
			    "        SELECT ID_PROGRAMA FROM fechamento " +
			    "    ) " +
			    ") " +
			    "SELECT hf.ID_PROGRAMA, " +
			    "       hf.ID_PROGRAMA_INSTITUICAO_ENSINO, " +
			    "       hf.DATA_INICIO, " +
			    "       hf.DATA_FIM, " +
			    "       'WEBSUCUPIRA' AS DS_USUARIO_ULTIMA_ALTERACAO, " +
			    "       SYSDATE AS DH_ULTIMA_ALTERACAO " +
			    "FROM historico_final hf " +
			    "WHERE NOT EXISTS ( " +
			    "    SELECT 1 " +
			    "    FROM PPG_GESTAO.PROGRAMA_IES_PRINCIPAL pip " +
			    "    WHERE pip.ID_PROGRAMA_INSTITUICAO_ENSINO = hf.ID_PROGRAMA_INSTITUICAO_ENSINO " +
			    "      AND pip.DH_INICIO = hf.DATA_INICIO " +
			    ") " +
			    "ORDER BY ID_PROGRAMA, DATA_INICIO, NVL(DATA_FIM, TO_DATE('9999','YYYY'))";


	    Query q = getEntityManager().createNativeQuery(sql);

	    List<Object[]> lista = q.getResultList(); 

	    List<ProgramaIesPrincipal> programas = new ArrayList<ProgramaIesPrincipal>();

	    for (Object[] obj : lista) {
	        ProgramaIesPrincipal pip = new ProgramaIesPrincipal();

	        if (obj[0] != null) {
	            pip.setIdPrograma(((Number) obj[0]).longValue());
	        }
	        if (obj[1] != null) {
	        	ProgramaInstituicaoEnsino programaInstituicaoEnsino = new ProgramaInstituicaoEnsino();
	   	        programaInstituicaoEnsino.setId(((Number) obj[1]).longValue());
	   	        pip.setProgramaInstituicaoEnsino(programaInstituicaoEnsino);  
	        }
	        if (obj[2] != null) {
	            pip.setDataInclusao((java.sql.Timestamp) obj[2]);
	          
	        }
	        	pip.setDataExclusao((java.sql.Timestamp) obj[3]);
	        
	        if (obj[4] != null) {
	            pip.setDsUsuarioUltimaAlteracao(obj[4].toString());
	        }
	        if (obj[5] != null) {
	            pip.setDhUltimaAlteracao((java.sql.Timestamp) obj[5]);
	        }

	        programas.add(pip);
	    }

	    return programas;
	}

}
