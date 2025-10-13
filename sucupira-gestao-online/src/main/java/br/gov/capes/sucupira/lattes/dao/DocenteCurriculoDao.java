package br.gov.capes.sucupira.lattes.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.lattes.dominio.PessoaConsultaLattes;

/**
 * 
 * @author Thalisson Muriel
 *
 */
public class DocenteCurriculoDao extends GenericDao{
	
	/**
	 * Busca todos os docentes de acordo com a instituição de ensino e programa.
	 * 
	 * @param idIes
	 * @param idPrograma
	 * @return
	 */
	public List<PessoaConsultaLattes> findAllPessoasDocentes(Long idIes, Long idPrograma){
		boolean whereIes = ValidatorUtil.isNotEmpty(idIes);
		boolean wherePrograma = ValidatorUtil.isNotEmpty(idPrograma);
		
		String sql = " SELECT DISTINCT pessoa.id_pessoa, pessoa.nm_pessoa, ir.ds_identificador_registrado as cpf, " +
				"ip.ds_identificador_registrado as passaporte, ident_cnpq.ds_identificador_registrado as lattes " +
				"FROM ppg_online.docente docente ";
				
				if(whereIes || wherePrograma)
					sql += "JOIN ppg_gestao.programa_instituicao_ensino prog_ies " +
						"	ON prog_ies.id_programa_instituicao_ensino = docente.id_programa_instituicao_ensino " +
						"JOIN ppg_gestao.programa_ppg programa " +
						"	ON programa.id_programa = prog_ies.id_programa " +
						"JOIN corporativo.instituicao_ensino ies " +
						"	ON ies.id_instituicao_ensino = prog_ies.id_instituicao_ensino ";
				
				sql += "JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = docente.id_relacionamento " +
					"JOIN corporativo.relacionamento_ocorrencia rel_ocorrencia ON rel_ocorrencia.id_relacionamento = rel_pessoa.id_relacionamento " +
					"JOIN corporativo.papel_pessoa papel ON papel.id_papel_pessoa = rel_pessoa.id_sub_papel " +
					"JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = papel.id_pessoa " +
					"LEFT JOIN corporativo.identificador_registrado ident_cnpq " +
					"	ON (pessoa.id_pessoa = ident_cnpq.id_pessoa and ident_cnpq.id_tipo_identificador = :idTipoDocumentoLattes) " +
					"LEFT JOIN corporativo.identificador_registrado ir " +
					"	ON (ir.id_pessoa = pessoa.id_pessoa AND ir.id_tipo_identificador = :idTipoDocumentoCPF) " +
					"LEFT JOIN corporativo.identificador_registrado ip " +
					"	ON (ip.id_pessoa = pessoa.id_pessoa AND ip.id_tipo_identificador = :idTipoDocumentoPASSAPORTE) " +
					"WHERE 1 = 1 ";
		
		if(whereIes)
			sql += " AND ies.id_instituicao_ensino = :idIes ";
		
		if(wherePrograma)
			sql +=" AND programa.id_programa = :idPrograma ";
		
		sql += " ORDER BY pessoa.nm_pessoa ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idTipoDocumentoLattes", TipoIdentificadorRegistrado.LATTES);
		q.setParameter("idTipoDocumentoCPF", TipoIdentificadorRegistrado.CPF);
		q.setParameter("idTipoDocumentoPASSAPORTE", TipoIdentificadorRegistrado.PASSAPORTE);
		
		if(whereIes)
			q.setParameter("idIes", idIes);
		
		if(wherePrograma)
			q.setParameter("idPrograma", idPrograma);
		
		List<PessoaConsultaLattes> pessoasDocente = new ArrayList<PessoaConsultaLattes>();

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj : lista){
			int i = 0;
			
			PessoaConsultaLattes pessoa = new PessoaConsultaLattes();
			pessoa.setId(parseLong(obj[i++]));
			pessoa.setNome(parseString(obj[i++]));
			pessoa.setCpf(parseString(obj[i++]));
			pessoa.setPassaporte(parseString(obj[i++]));
			pessoa.setLattes(parseString(obj[i++]));
			
			pessoasDocente.add(pessoa);
		}
		
		return pessoasDocente;
	}
	
	public PessoaConsultaLattes findByPessoa(Long idPessoa){
		String sql = " SELECT DISTINCT pessoa.id_pessoa, pessoa.nm_pessoa, ir.ds_identificador_registrado as cpf, " +
				"ip.ds_identificador_registrado as passaporte, ident_cnpq.ds_identificador_registrado as lattes " +
				"FROM corporativo.relacionamento_pessoa rel_pessoa " +
				"JOIN corporativo.relacionamento_ocorrencia rel_ocorrencia ON rel_ocorrencia.id_relacionamento = rel_pessoa.id_relacionamento " +
				"JOIN corporativo.papel_pessoa papel ON papel.id_papel_pessoa = rel_pessoa.id_sub_papel " +
				"JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = papel.id_pessoa " +
				"LEFT JOIN corporativo.identificador_registrado ident_cnpq " +
				"	ON (pessoa.id_pessoa = ident_cnpq.id_pessoa and ident_cnpq.id_tipo_identificador = :idTipoDocumentoLattes) " +
				"LEFT JOIN corporativo.identificador_registrado ir " +
				"	ON (ir.id_pessoa = pessoa.id_pessoa AND ir.id_tipo_identificador = :idTipoDocumentoCPF) " +
				"LEFT JOIN corporativo.identificador_registrado ip " +
				"	ON (ip.id_pessoa = pessoa.id_pessoa AND ip.id_tipo_identificador = :idTipoDocumentoPASSAPORTE) " +
				"WHERE pessoa.id_pessoa = :idPessoa";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idTipoDocumentoLattes", TipoIdentificadorRegistrado.LATTES);
		q.setParameter("idTipoDocumentoCPF", TipoIdentificadorRegistrado.CPF);
		q.setParameter("idTipoDocumentoPASSAPORTE", TipoIdentificadorRegistrado.PASSAPORTE);
		q.setParameter("idPessoa", idPessoa);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		PessoaConsultaLattes pessoa = new PessoaConsultaLattes();
		
		for(Object[] obj : lista){
			int i = 0;
			
			pessoa.setId(parseLong(obj[i++]));
			pessoa.setNome(parseString(obj[i++]));
			pessoa.setCpf(parseString(obj[i++]));
			pessoa.setPassaporte(parseString(obj[i++]));
			pessoa.setLattes(parseString(obj[i++]));
		}
		
		return pessoa;
	}
	
}