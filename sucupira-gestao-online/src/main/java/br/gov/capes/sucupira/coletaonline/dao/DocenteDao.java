package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.VinculoEmprego;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteIes;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteRelacionamentoCategoria;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * DAO responsável por realizar consultas referentes ao docente
 * 
 * @author Thiago Adelino
 *
 */
public class DocenteDao extends GenericDao{

	private static final long serialVersionUID = 3902010136133948807L;
	
	@Inject
	private EntityManager em;

	/**
	 * Busca todos os docentes baseado nos filtros gerais
	 * @param ano
	 * @param idPrograma
	 * @param nomeDocente
	 * @param idCategoriaDocente
	 * @param idInstituicaoEnsino
	 * @param idMinterDinter
	 * @param paginacao
	 * @return
	 */
	public List<Docente> findGeral(int ano, long idPrograma, String nomeDocente, List<Long> idCategoriaDocente, long idInstituicaoEnsino, String bolsaProdutividade, long idMinterDinter, PaginacaoListagem paginacao, boolean pesquisaEmRede){
		
		String select = " SELECT DISTINCT docente.id_docente, docente.dh_ultima_importacao, " +
						" rel_pessoa.id_relacionamento, papel.id_papel_pessoa, " +
						" pessoa.id_pessoa, pessoa.nm_pessoa, pessoa.ds_identificador_registrado, pessoa.id_tipo_identificador, ident_cnpq.ds_identificador_registrado as nr_cnpq, " +
						
						" vinculo_emprego.id_vinculo_emprego, vinculo_emprego.DT_ADMISSAO, vinculo_emprego.DT_DESLIGAMENTO, "+
						
						" prog_ies.id_programa_instituicao_ensino, " +
						" programa.id_programa, programa.nm_programa, " +
						//" ies.id_instituicao_ensino, ies.sg_instituicao_ensino, pessoaIes.nm_pessoa as nomeIes, " +
						" iesDocente.id_instituicao_ensino as id,  iesDocente.sg_instituicao_ensino as sigla , pessoaIesDocente.nm_pessoa as iesDocente ,"+
						
						" orcid.ds_identificador_registrado as orcid ";
		
						//Docente e Categoria
		String sql = 	" FROM ppg_online.docente docente " +
						" JOIN ppg_online.docente_categoria docente_categoria ON docente_categoria.id_docente = docente.id_docente " +
						" JOIN ppg_online.categoria_docente categoria_docente ON categoria_docente.id_categoria_docente = docente_categoria.id_categoria_docente " +
						
						//IES Principal
						" INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = DOCENTE.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" +
						
						//Programa e Instituição de Ensino
						" JOIN ppg_gestao.programa_instituicao_ensino prog_ies ON prog_ies.id_programa_instituicao_ensino = docente.id_programa_instituicao_ensino " +
						
						//Novo join 28/07/22
						" JOIN ppg_online.docente_ies doIes on doIes.ID_DOCENTE_IES = docente.ID_DOCENTE_IES "+
						" JOIN corporativo.instituicao_ensino iesDocente ON iesDocente.id_instituicao_ensino = doIes.id_instituicao_ensino "+ 
						" JOIN corporativo.pessoa pessoaIesDocente on pessoaIesDocente.id_pessoa = iesDocente.ID_INSTITUICAO_ENSINO "+
						//Fim
						
						" JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = prog_ies.id_programa " +
						" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = prog_ies.id_instituicao_ensino " +
                        " JOIN corporativo.pessoa pessoaIes on pessoaIes.id_pessoa = ies.id_instituicao_ensino " +
		
						//Relacionamento Pessoa, Pessoa
						" JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = docente.id_relacionamento " +
						" JOIN corporativo.relacionamento_ocorrencia rel_ocorrencia ON rel_ocorrencia.id_relacionamento = rel_pessoa.id_relacionamento " +
						" JOIN corporativo.papel_pessoa papel ON papel.id_papel_pessoa = rel_pessoa.id_sub_papel " +
						" JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = papel.id_pessoa " +
						" left join corporativo.identificador_registrado ident_cnpq ON pessoa.id_pessoa = ident_cnpq.id_pessoa and ident_cnpq.id_tipo_identificador =   " + TipoIdentificadorRegistrado.LATTES + " " +
						
						// VinculoEmprego com o programa
						" LEFT JOIN corporativo.vinculo_emprego vinculo_emprego ON ( " +
						"	vinculo_emprego.id_relacionamento = rel_pessoa.id_relacionamento " +
						"	AND vinculo_emprego.id_programa_snpg = programa.id_programa" +
						" ) " +
						
						//Bolsa de Produtividade
						" LEFT JOIN corporativo.identificador_registrado ir ON (ir.id_pessoa = pessoa.id_pessoa AND ir.id_tipo_identificador = :idTipoDocumentoCPF) " +
						" LEFT JOIN sac_legado.sica_dados_pessoais dados_pessoais ON dados_pessoais.documento = ir.ds_identificador_registrado " +
						" LEFT JOIN sac_legado.sica_bolsa bolsa ON bolsa.identificador = dados_pessoais.identificador " +
						
						" LEFT JOIN ppg_online.DOCENTE_MINTER_DINTER dmd on dmd.id_docente = docente.id_docente " +
						
						" LEFT JOIN corporativo.identificador_registrado orcid ON (orcid.id_pessoa = pessoa.id_pessoa AND orcid.id_tipo_identificador = :idTipoDocumentoORCID) " +
						
						" WHERE 1=1 " ;
		
		if(ano > 0){
			sql += 	" AND EXTRACT(YEAR FROM docente_categoria.dt_inicio) <= :ano " +
					" AND ( " +
					"	docente_categoria.dt_fim IS NULL " +
					"	OR EXTRACT(YEAR FROM docente_categoria.dt_fim) >= :ano " +
					" ) ";
		}
		if(!isEmpty(idPrograma)) {
			sql +=" AND programa.id_programa = :idPrograma ";
		}
		if(!isEmpty(nomeDocente)) {
			sql += " AND " + SQLUtil.gerarLikeSemAcentos("pessoa.nm_pessoa", "'%' || :nomeDocente || '%'");
		}
		if(!isEmpty(idCategoriaDocente)) {
			sql += " AND " + SQLUtil.gerarStringIn("categoria_docente.id_categoria_docente", idCategoriaDocente);
		}
		if(!isEmpty(idInstituicaoEnsino)) {
			if (pesquisaEmRede) {
				sql += " AND (doIes.ID_INSTITUICAO_ENSINO = :idInstituicaoEnsino " +
			    	   "      OR IES.ID_INSTITUICAO_ENSINO = :idInstituicaoEnsino) ";
			} else {
				sql += " AND ies.id_instituicao_ensino = :idInstituicaoEnsino ";
			}
		}
		if(isNotEmpty(bolsaProdutividade)){
			sql += " AND UPPER(bolsa.categoria) = UPPER(:bolsaProdutividade) ";
		}
		if(isNotEmpty(idMinterDinter)) {
			sql += " AND dmd.id_minter_dinter = :idMinterDinter " +
				   " AND ( dmd.dt_inicio is null OR (" +
				   			" EXTRACT(YEAR FROM dmd.dt_inicio) <= :ano " +
				   			" AND (dmd.dt_fim is null OR EXTRACT(YEAR FROM dmd.dt_fim) >= :ano) " +
				   		" )) ";
		}

		sql += " ORDER BY pessoaIesDocente.nm_pessoa ASC, programa.nm_programa ASC, pessoa.nm_pessoa ASC ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		q.setParameter("idTipoDocumentoCPF", TipoIdentificadorRegistrado.CPF);
		q.setParameter("idTipoDocumentoORCID", TipoIdentificadorRegistrado.ORCID);
		
		if(ano > 0)
			q.setParameter("ano", ano);
		
		if(!isEmpty(idPrograma))
			q.setParameter("idPrograma", idPrograma);
		
		if(!isEmpty(nomeDocente))
			q.setParameter("nomeDocente", nomeDocente);
		
		if(!isEmpty(idInstituicaoEnsino))
			q.setParameter("idInstituicaoEnsino", idInstituicaoEnsino);
		
		if(isNotEmpty(bolsaProdutividade))
			q.setParameter("bolsaProdutividade", bolsaProdutividade);
		
		if(isNotEmpty(idMinterDinter))
			q.setParameter("idMinterDinter", idMinterDinter);
		
		if(paginacao != null){
			
			Query count = getEntityManager().createNativeQuery("SELECT count(distinct docente.id_docente) " + sql);
			count.setParameter("idTipoDocumentoCPF", TipoIdentificadorRegistrado.CPF);
			count.setParameter("idTipoDocumentoORCID", TipoIdentificadorRegistrado.ORCID);
			
			if(ano> 0)
				count.setParameter("ano", ano);
			
			if(!isEmpty(idPrograma))
				count.setParameter("idPrograma", idPrograma);
			
			if(!isEmpty(nomeDocente))
				count.setParameter("nomeDocente", nomeDocente);
			
			if(!isEmpty(idInstituicaoEnsino))
				count.setParameter("idInstituicaoEnsino", idInstituicaoEnsino);
			
			if(isNotEmpty(bolsaProdutividade))
				count.setParameter("bolsaProdutividade", bolsaProdutividade);
			
			if(isNotEmpty(idMinterDinter))
				count.setParameter("idMinterDinter", idMinterDinter);
			
			Long quant = ((BigDecimal) count.getSingleResult()).longValue();
			paginacao.setTotalRegistros(Integer.parseInt(""+quant));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<Docente> docentes = new ArrayList<Docente>();

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			Docente d = new Docente();
			d.setId(((BigDecimal)obj[i++]).longValue());
			d.setDataUltimaImportacao((Date)obj[i++]);
			
			d.setRelacionamentoPessoa(new RelacionamentoPessoa(((BigDecimal)obj[i++]).longValue()));
			d.getRelacionamentoPessoa().setSubPapel(new PapelPessoa(((BigDecimal)obj[i++]).longValue()));
			d.getRelacionamentoPessoa().getSubPapel().setPessoa(new PessoaFisica(((BigDecimal)obj[i++]).longValue()));
			d.getRelacionamentoPessoa().getSubPapel().getPessoa().setNmPessoa((String)obj[i++]);
			d.getRelacionamentoPessoa().getSubPapel().getPessoa().setDsIdentificadorRegistrado((String)obj[i++]);
			d.getRelacionamentoPessoa().getSubPapel().getPessoa().setTipoIdentificador(new TipoIdentificadorRegistrado(parseLong(obj[i++])));
			d.getRelacionamentoPessoa().getSubPapel().getPessoa().setNrCNPQLattes((String)obj[i++]);
			
			
			d.setVinculoAtual(new VinculoEmprego());
			d.getVinculoAtual().setId(parseLong(obj[i++]));
			d.getVinculoAtual().setDataInicio(parseDate(obj[i++]));
			d.getVinculoAtual().setDataFim(parseDate(obj[i++]));
			
			d.setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino(((BigDecimal)obj[i++]).longValue()));
			d.getProgramaInstituicaoEnsino().setPrograma(new Programa(((BigDecimal)obj[i++]).longValue()));
			d.getProgramaInstituicaoEnsino().getPrograma().setNome((String)obj[i++]);
			d.getProgramaInstituicaoEnsino().setInstituicaoEnsino(new InstituicaoEnsino(((BigDecimal)obj[i++]).longValue()));
			d.getProgramaInstituicaoEnsino().getInstituicaoEnsino().setSgInstituicaoEnsino((String)obj[i++]);
            d.getProgramaInstituicaoEnsino().getInstituicaoEnsino().setNmPessoa((String)obj[i++]);
			
            String irOrcid = (String)obj[i++];
            if (ValidatorUtil.isNotEmpty(irOrcid)) {
            	IdentificadorRegistrado orcid = new IdentificadorRegistrado();
            	orcid.setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.ORCID));
            	orcid.setNumeroIdentificadorRegistrado(irOrcid);
            	if (d.getPessoaFisica().getIdentificadoresRegistrados() == null) {
            		d.getPessoaFisica().setIdentificadoresRegistrados(new ArrayList<IdentificadorRegistrado>());
            	}
            	d.getPessoaFisica().getIdentificadoresRegistrados().add(orcid);
            }
            
			docentes.add(d);
		}
		
		return docentes;
	}
	
	/**
	 * Busca todos os docentes baseado nos filtros gerais
	 * Suprime o parâmetro idMinterDinter
	 * @param ano
	 * @param idPrograma
	 * @param nomeDocente
	 * @param idCategoriaDocente
	 * @param idInstituicaoEnsino
	 * @param paginacao
	 * @return
	 */
	public List<Docente> findGeral(int ano, long idPrograma, String nomeDocente, List<Long> idCategoriaDocente, long idInstituicaoEnsino, String bolsaProdutividade, PaginacaoListagem paginacao, boolean pesquisaEmRede){
		return findGeral(ano, idPrograma, nomeDocente, idCategoriaDocente, idInstituicaoEnsino, bolsaProdutividade,0 , paginacao, pesquisaEmRede);
	}

    public Docente findByIdWithMinterDinters(Long id) {
        String jpql =
                "select d from Docente d " +
                        "left join fetch d.associacaoDocenteMinterDinters md " +
                        "where d.id = :id";
        return (Docente) getEntityManager()
                .createQuery(jpql)
                .setParameter("id", id)
                .getSingleResult();
    }

	/**
	 * Método responsável por retornar o quantitativo de Docentes a partir da IES e do nome do Programa
	 * 
	 * @param ano
	 * @param idIes
	 * @param idPrograma
	 * @return
	 */
	public long findQuantitativoDocente (long ano, long idIes, long idPrograma){
		
		String select = "SELECT COUNT(DISTINCT docente.id_docente) ";
		
		String sql = " FROM ppg_online.docente docente " +  					
				" JOIN ppg_online.docente_categoria docente_categoria ON docente_categoria.id_docente = docente.id_docente " +
				" JOIN ppg_online.categoria_docente categoria_docente ON categoria_docente.id_categoria_docente = docente_categoria.id_categoria_docente " +
				
				//Programa e Instituição de Ensino
				" JOIN ppg_gestao.programa_instituicao_ensino prog_ies ON prog_ies.id_programa_instituicao_ensino = docente.id_programa_instituicao_ensino " +
				" JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = prog_ies.id_programa " +
				" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = prog_ies.id_instituicao_ensino " +

				//Relacionamento Pessoa, Pessoa
				" JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = docente.id_relacionamento " +
				" JOIN corporativo.relacionamento_ocorrencia rel_ocorrencia ON rel_ocorrencia.id_relacionamento = rel_pessoa.id_relacionamento " +
				" JOIN corporativo.papel_pessoa papel ON papel.id_papel_pessoa = rel_pessoa.id_sub_papel " +
				" JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = papel.id_pessoa " +
				
				// VinculoEmprego com o programa
				" LEFT JOIN corporativo.vinculo_emprego vinculo_emprego ON ( " +
				"	vinculo_emprego.id_relacionamento = rel_pessoa.id_relacionamento " +
				"	AND vinculo_emprego.id_programa_snpg = programa.id_programa" +
				" ) " +
				
				//Bolsa de Produtividade
				" LEFT JOIN corporativo.identificador_registrado ir ON (ir.id_pessoa = pessoa.id_pessoa AND ir.id_tipo_identificador = :idTipoDocumentoCPF) " +
				" LEFT JOIN sac_legado.sica_dados_pessoais dados_pessoais ON dados_pessoais.documento = ir.ds_identificador_registrado " +
				" LEFT JOIN sac_legado.sica_bolsa bolsa ON bolsa.identificador = dados_pessoais.identificador " +
				
				" WHERE 1=1 " ;
		
		if(ano > 0){
			sql += 	" AND EXTRACT(YEAR FROM docente_categoria.dt_inicio) <= :ano " +
					" AND ( " +
					"	docente_categoria.dt_fim IS NULL " +
					"	OR EXTRACT(YEAR FROM docente_categoria.dt_fim) >= :ano " +
					" ) ";
		}
		
		if(!isEmpty(idIes))
			sql += " AND ies.id_instituicao_ensino = :idInstituicaoEnsino ";
		
		if(!isEmpty(idPrograma))
			sql +=" AND programa.id_programa = :idPrograma ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		q.setParameter("idTipoDocumentoCPF", TipoIdentificadorRegistrado.CPF);
		
		if(ano > 0)
			q.setParameter("ano", ano);
		
		if(!isEmpty(idPrograma))
			q.setParameter("idPrograma", idPrograma);
		
		if(!isEmpty(idIes))
			q.setParameter("idInstituicaoEnsino", idIes);
		
		Long quant = ((BigDecimal) q.getSingleResult()).longValue();
		
		return quant;
	}
	
	/**
	 * Responsável por recuperar os {@link Docente} de acordo com o nome/cpf e programa
	 * Deve ser utilizada APENAS no autocomplete
	 * 
	 * @param cpfNome
	 * @param idPrograma
	 * @return
	 */
	public List<Docente> findByPessoaProgramaAno(String cpfNome, long idPrograma, int ano, Date dataConsulta, long idProgIes, long idIes, boolean trazerInativos){

		String sql = 	" SELECT DISTINCT pessoa.id_pessoa, pessoa.nm_pessoa, pessoa.ds_identificador_registrado, docente.id_docente, docente.id_relacionamento, docente.id_programa_instituicao_ensino, ies.ID_INSTITUICAO_ENSINO, ies.SG_INSTITUICAO_ENSINO " +
						
						" FROM ppg_online.docente docente " +
						" JOIN ppg_online.docente_categoria docente_categoria ON docente_categoria.id_docente = docente.id_docente " +
						" JOIN ppg_gestao.programa_instituicao_ensino pIes ON docente.id_programa_instituicao_ensino = pIes.id_programa_instituicao_ensino " +
						" JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = pies.ID_INSTITUICAO_ENSINO  " +

						//Relacionamento e Pessoa
						" JOIN corporativo.relacionamento_pessoa relPessoa ON docente.id_relacionamento = relPessoa.id_relacionamento " +
						" JOIN corporativo.papel_pessoa papel ON relPessoa.id_sub_papel = papel.id_papel_pessoa " +
						" JOIN corporativo.pessoa pessoa ON papel.id_pessoa = pessoa.id_pessoa " +
		
						//Identificador Registrado, Vinculo Emprego
						" JOIN corporativo.identificador_registrado ident ON " +
						"		ident.id_pessoa = pessoa.id_pessoa " +
						"		AND ident.id_tipo_identificador IN " + SQLUtil.gerarStringIn(TipoIdentificadorRegistrado.CPF, TipoIdentificadorRegistrado.ORCID, TipoIdentificadorRegistrado.PASSAPORTE, TipoIdentificadorRegistrado.IDENTIFICADOR_CAPES ) +
						" WHERE 1=1 ";

		if(isNotEmpty(cpfNome)) {
			sql += 	" AND ( " +
					"	" + SQLUtil.gerarLikeSemAcentos("pessoa.nm_pessoa", ":cpfNome") + " " +
					"	OR " + SQLUtil.gerarLikeSemAcentos("ident.ds_identificador_registrado", ":cpfNome") + " " +
					" ) ";
		}

		if(idProgIes > 0)
			sql += " AND pIes.id_programa_instituicao_ensino = :idProgIes   ";

		if(idIes > 0)
			sql += " AND pIes.id_instituicao_ensino = :idIes   ";

		if(idPrograma > 0)
			sql += " AND pIes.id_programa = :idPrograma ";
		
		if(!trazerInativos){
			if(ano > 0){
				sql += 	" AND EXTRACT(YEAR FROM docente_categoria.dt_inicio) <= :ano " +
						" AND ( " +
						"	docente_categoria.dt_fim IS NULL " +
						"	OR EXTRACT(YEAR FROM docente_categoria.dt_fim) >= :ano " +
						" ) ";
			}else if(dataConsulta != null){
				sql += 	" AND docente_categoria.dt_inicio <= :dataConsulta " +
						" AND ( " +
						"	docente_categoria.dt_fim IS NULL " +
						"	OR docente_categoria.dt_fim >= :dataConsulta " +
						" ) ";
			}
		}
		
		sql += " ORDER BY pessoa.nm_pessoa";

		Query q = getEntityManager().createNativeQuery(sql);

		if(idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		
		if(!trazerInativos){
			if(ano > 0)
				q.setParameter("ano", ano);
			else if(dataConsulta != null)
				q.setParameter("dataConsulta", dataConsulta);
		}
		
		if(isNotEmpty(cpfNome)) 
			q.setParameter("cpfNome", "%"+cpfNome.toUpperCase()+"%");

		if(idProgIes > 0)
			q.setParameter("idProgIes",idProgIes);			

		if(idIes > 0)
			q.setParameter("idIes",idIes);		

		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();

		List<Docente> docentes = new ArrayList<Docente>();

		for(int i = 0; i < lista.size(); i++){
			Docente d = new Docente();
			d.setRelacionamentoPessoa(new RelacionamentoPessoa());
			d.setPapelPessoa(new PapelPessoa());
			d.getPapelPessoa().setPessoa(new PessoaFisica());
			d.getPessoa().setIdentificadorRegistrado(new IdentificadorRegistrado());
			d.setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino());
			d.getProgramaInstituicaoEnsino().setInstituicaoEnsino(new InstituicaoEnsino());			

			Object[] obj = (Object[])lista.get(i);
			int j = 0;

			d.getPessoa().setId(((BigDecimal)obj[j++]).longValue());
			d.getPessoa().setNmPessoa((String)obj[j++]);
			d.getPessoa().getIdentificadorRegistrado().setNumeroIdentificadorRegistrado((String)obj[j++]);
			d.setId(((BigDecimal)obj[j++]).longValue());
			d.getRelacionamentoPessoa().setId(((BigDecimal)obj[j++]).longValue());
			
			d.getProgramaInstituicaoEnsino().setId(((BigDecimal)obj[j++]).longValue());
			d.getProgramaInstituicaoEnsino().getInstituicaoEnsino().setId(((BigDecimal)obj[j++]).longValue());			
			d.getProgramaInstituicaoEnsino().getInstituicaoEnsino().setSgInstituicaoEnsino((String)obj[j++]);			

			docentes.add(d);
		}

		return docentes;
	}
	
	
	
	/**
	 * Responsável por recuperar os {@link Docente} de acordo com o nome/cpf e programa
	 * Deve ser utilizada APENAS no autocomplete
	 * 
	 * @param cpfNome
	 * @param idPrograma
	 * @return
	 */
	public List<Docente> findByPessoaPrograma(String cpfNome, long idPrograma, int ano, Date dataConsulta ,boolean trazerInativos){

		String sql = 	" SELECT DISTINCT pessoa.id_pessoa, pessoa.nm_pessoa, pessoa.ds_identificador_registrado, docente.id_docente, docente.id_relacionamento, docente.id_programa_instituicao_ensino, ies.ID_INSTITUICAO_ENSINO, ies.SG_INSTITUICAO_ENSINO " +
						
						" FROM ppg_online.docente docente " +
						" JOIN ppg_online.docente_categoria docente_categoria ON docente_categoria.id_docente = docente.id_docente " +
						" JOIN ppg_gestao.programa_instituicao_ensino pIes ON docente.id_programa_instituicao_ensino = pIes.id_programa_instituicao_ensino " +
						" JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = pies.ID_INSTITUICAO_ENSINO  " +

						//Relacionamento e Pessoa
						" JOIN corporativo.relacionamento_pessoa relPessoa ON docente.id_relacionamento = relPessoa.id_relacionamento " +
						" JOIN corporativo.papel_pessoa papel ON relPessoa.id_sub_papel = papel.id_papel_pessoa " +
						" JOIN corporativo.pessoa pessoa ON papel.id_pessoa = pessoa.id_pessoa " +
		
						//Identificador Registrado, Vinculo Emprego
						" JOIN corporativo.identificador_registrado ident ON " +
						"		ident.id_pessoa = pessoa.id_pessoa " +
						"		AND ident.id_tipo_identificador IN " + SQLUtil.gerarStringIn(TipoIdentificadorRegistrado.CPF, TipoIdentificadorRegistrado.ORCID, TipoIdentificadorRegistrado.PASSAPORTE, TipoIdentificadorRegistrado.IDENTIFICADOR_CAPES ) +
						" WHERE 1=1 ";

		if(isNotEmpty(cpfNome)) {
			sql += 	" AND ( " +
					"	" + SQLUtil.gerarLikeSemAcentos("pessoa.nm_pessoa", ":cpfNome") + " " +
					"	OR " + SQLUtil.gerarLikeSemAcentos("ident.ds_identificador_registrado", ":cpfNome") + " " +
					" ) ";
		}

		if(idPrograma > 0)
			sql += " AND pIes.id_programa = :idPrograma ";
		
		if(!trazerInativos){
			if(ano > 0){
				sql += 	" AND EXTRACT(YEAR FROM docente_categoria.dt_inicio) <= :ano " +
						" AND ( " +
						"	docente_categoria.dt_fim IS NULL " +
						"	OR EXTRACT(YEAR FROM docente_categoria.dt_fim) >= :ano " +
						" ) ";
			}else if(dataConsulta != null){
				sql += 	" AND docente_categoria.dt_inicio <= :dataConsulta " +
						" AND ( " +
						"	docente_categoria.dt_fim IS NULL " +
						"	OR docente_categoria.dt_fim >= :dataConsulta " +
						" ) ";
			}
		}
		
		sql += " ORDER BY pessoa.nm_pessoa";

		Query q = getEntityManager().createNativeQuery(sql);

		if(idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		
		if(!trazerInativos){
			if(ano > 0)
				q.setParameter("ano", ano);
			else if(dataConsulta != null)
				q.setParameter("dataConsulta", dataConsulta);
		}
		
		if(isNotEmpty(cpfNome)) 
			q.setParameter("cpfNome", "%"+cpfNome.toUpperCase()+"%");

		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();

		List<Docente> docentes = new ArrayList<Docente>();

		for(int i = 0; i < lista.size(); i++){
			Docente d = new Docente();
			d.setRelacionamentoPessoa(new RelacionamentoPessoa());
			d.setPapelPessoa(new PapelPessoa());
			d.getPapelPessoa().setPessoa(new PessoaFisica());
			d.getPessoa().setIdentificadorRegistrado(new IdentificadorRegistrado());
			d.setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino());
			d.getProgramaInstituicaoEnsino().setInstituicaoEnsino(new InstituicaoEnsino());			

			Object[] obj = (Object[])lista.get(i);
			int j = 0;

			d.getPessoa().setId(((BigDecimal)obj[j++]).longValue());
			d.getPessoa().setNmPessoa((String)obj[j++]);
			d.getPessoa().getIdentificadorRegistrado().setNumeroIdentificadorRegistrado((String)obj[j++]);
			d.setId(((BigDecimal)obj[j++]).longValue());
			d.getRelacionamentoPessoa().setId(((BigDecimal)obj[j++]).longValue());
			
			d.getProgramaInstituicaoEnsino().setId(((BigDecimal)obj[j++]).longValue());
			d.getProgramaInstituicaoEnsino().getInstituicaoEnsino().setId(((BigDecimal)obj[j++]).longValue());			
			d.getProgramaInstituicaoEnsino().getInstituicaoEnsino().setSgInstituicaoEnsino((String)obj[j++]);			

			docentes.add(d);
		}

		return docentes;
	}


	/**
	 * Responsável pelo autocomplete do {@link Docente} permanentes associado ao programa
	 * 
	 * @param nome
	 * @param idPrograma
	 * @return
	 * @throws DAOException
	 */
	public List<Docente> findAutoCompleteDocentePermanentePrograma(String nome, long idPrograma) {
		StringBuilder hql = new StringBuilder();
		hql.append(" SELECT docente FROM DocenteRelacionamentoCategoria docenteCategoria" +
				" JOIN docenteCategoria.categoriaDocente categoria " +
				" JOIN docenteCategoria.docente docente " +
				" JOIN docente.relacionamentoPessoa rel_pessoa " +
				" JOIN rel_pessoa.subPapel pp " +
				" JOIN pp.pessoa p " +
				" JOIN p.identificadoresRegistrados ir " +
				" JOIN docente.programaInstituicaoEnsino programaIes "+
				" JOIN programaIes.programa programa "+
				" WHERE 1=1 and programa.id = :idPrograma " +
				" AND categoria.id = :idPermanente " +
				" AND docenteCategoria.dtFim IS NULL " + 
				" AND  ir.tipoIdentificadorRegistrado.id = :tipoIdentificador " +
				" AND ( " + SQLUtil.gerarLikeSemAcentos("p.nmPessoa", "'%' || :nome || '%'") + " " +
				" OR  " + SQLUtil.gerarLikeSemAcentos("ir.numeroIdentificadorRegistrado", "'%' || :nome || '%'") + " " +
				" ) " +
				" ORDER BY p.nmPessoa ");

		Query q = getEntityManager().createQuery(hql.toString());
		q.setParameter("nome", nome.toUpperCase());
		q.setParameter("tipoIdentificador", TipoIdentificadorRegistrado.CPF);
		q.setParameter("idPrograma",idPrograma);
		q.setParameter("idPermanente", CategoriaDocente.PERMANENTE);

		@SuppressWarnings("unchecked")
		List<Docente> docentes = q.getResultList();

		return docentes;
	}
	
	/**
	 * Retorma apenas um registro de {@link Docente} baseado nos parametros passados
	 * @param idPessoa
	 * @param idPrograma
	 * @return
	 */
	public Docente findApenasUm(long idPessoa, long idPrograma) {
		return findApenasUm(idPessoa, idPrograma, 0);
	}
	
	/**
	 * Retorma apenas um registro de {@link Docente} baseado nos parametros passados
	 * @param idPessoa
	 * @param idPrograma
	 * @param idProgramaIes
	 * @return
	 */
	public Docente findApenasUm(long idPessoa, long idPrograma, long idProgramaIes) {
		
		String hql = 	" SELECT docente " +

						" FROM Docente docente " +
						" JOIN docente.programaInstituicaoEnsino programaIES " +
						" JOIN docente.relacionamentoPessoa rel_pessoa " +
						" JOIN rel_pessoa.subPapel subPapel " +

						" WHERE 1=1 ";
		
		if(idProgramaIes > 0){
			hql += " AND programaIES.id = :idProgramaIes ";
		}
		if(idPrograma > 0){
			hql += " AND programaIES.programa.id = :idPrograma ";
		}
		if(idPessoa > 0){
			hql += " AND subPapel.pessoa.id = :idPessoa ";
		}

		Query q = getEntityManager().createQuery(hql);
		q.setMaxResults(1);
		
		if(idProgramaIes > 0){
			q.setParameter("idProgramaIes", idProgramaIes);
		}
		if(idPrograma > 0){
			q.setParameter("idPrograma", idPrograma);
		}
		if(idPessoa > 0){
			q.setParameter("idPessoa", idPessoa);
		}

		@SuppressWarnings("unchecked")
		List<Docente> docentes = q.getResultList();
		if(!docentes.isEmpty()){
			return docentes.get(0);
		}

		return null;
	}
	
	/**
	 * Responsável por recuperar os {@link Docente} de acordo com a instituição de ensino e programa
	 * 
	 * @param idPapelPessoa
	 * @return
	 */
	public List<Docente> findByPessoaProgramaIES(String cpfNome, long idProgramaIES){
		String hql = "SELECT DISTINCT(rel_pessoa.subPapel.pessoa.id), rel_pessoa.subPapel.pessoa.nmPessoa " +
				"FROM DocenteRelacionamentoCategoria drc " +
				"JOIN drc.docente docente " +
				"JOIN docente.programaInstituicaoEnsino programaIES " +
				"JOIN docente.relacionamentoPessoa rel_pessoa " +
				"JOIN rel_pessoa.relacionamentosOcorrencia rel_ocorrencia " +
				"LEFT JOIN rel_pessoa.subPapel.pessoa.identificadoresRegistrados idReg " +
				"WHERE programaIES.id = :idProgramaIES " +
				" AND (drc.dtFim IS NULL OR drc.dtFim > :dataAtual) " +
				" AND (" +
				"	" + SQLUtil.gerarLikeSemAcentos("rel_pessoa.subPapel.pessoa.nmPessoa", ":nome") + " OR " +
				"	" + SQLUtil.gerarLikeSemAcentos("idReg.numeroIdentificadorRegistrado", ":cpf") + " " +
				"	) " +
				"ORDER BY rel_pessoa.subPapel.pessoa.nmPessoa";

		Query q = getEntityManager().createQuery(hql);

		q.setParameter("idProgramaIES", idProgramaIES);
		q.setParameter("nome", "%"+cpfNome.toUpperCase()+"%");
		q.setParameter("cpf", "%"+cpfNome.toUpperCase()+"%");
		q.setParameter("dataAtual", new Date(), TemporalType.DATE);

		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();

		List<Docente> docentes = new ArrayList<Docente>();

		for (int i = 0; i < lista.size(); i++) {
			Docente d = new Docente();
			d.setPapelPessoa(new PapelPessoa());
			d.getPapelPessoa().setPessoa(new PessoaFisica());

			Object[] obj = (Object[]) lista.get(i);

			d.getPessoa().setId((Long)obj[0]);
			d.getPessoa().setNmPessoa((String)obj[1]);

			docentes.add(d);
		}

		return docentes;
	}

	/**
	 * Responsável por recuperar os {@link Docente} de acordo com o nome/cpf e o programa
	 * 
	 * @param cpfNome
	 * @param idPrograma
	 * @param notInRelacionamentos
	 * @return
	 */
	public List<Docente> findByPessoaProgramaRelacionamentos(String cpfNome, Long idPrograma, long[] notInRelacionamentos){
		boolean wherePrograma = (idPrograma != null && idPrograma > 0 ? true : false);

		String sql = "SELECT DISTINCT ppDo.ID_PESSOA AS ID_PESSOA_DO, relDo.ID_RELACIONAMENTO AS ID_RELACIONAMENTO_DO, peDo.NM_PESSOA AS NM_DOCENTE, do.ID_DOCENTE AS ID_DOCENTE "+
					 "	FROM PPG_ONLINE.DOCENTE_CATEGORIA doCat "+ 
					 "	JOIN PPG_ONLINE.DOCENTE do ON do.ID_DOCENTE = doCat.ID_DOCENTE "+
					 "	JOIN PPG_ONLINE.DOCENTE_IES doIes ON doIes.ID_DOCENTE_IES = do.ID_DOCENTE_IES "+ 
					 "	JOIN CORPORATIVO.INSTITUICAO_ENSINO iesDocente ON iesDocente.ID_INSTITUICAO_ENSINO = doIes.ID_INSTITUICAO_ENSINO "+
					 "	JOIN CORPORATIVO.PESSOA pessoaIesDocente ON pessoaIesDocente.id_pessoa = iesDocente.ID_INSTITUICAO_ENSINO    "+
					 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO ppgIesDo ON ppgIesDo.ID_PROGRAMA_INSTITUICAO_ENSINO = doIes.ID_PROGRAMA_INSTITUICAO_ENSINO "+  
					 "	JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relDo ON relDo.ID_RELACIONAMENTO = doIes.ID_RELACIONAMENTO  "+
					 "	LEFT JOIN CORPORATIVO.PAPEL_PESSOA ppDo ON ppDo.ID_PAPEL_PESSOA = relDo.ID_SUB_PAPEL  "+
					 "	LEFT JOIN  CORPORATIVO.PESSOA peDo ON peDo.ID_PESSOA = ppDo.ID_PESSOA  "+
					 "	LEFT JOIN  CORPORATIVO.IDENTIFICADOR_REGISTRADO identDo ON identDo.ID_PESSOA = peDo.ID_PESSOA  "+
					 "  WHERE (doCat.DT_FIM IS NULL OR doCat.DT_FIM > :dataAtual) "+
				     "    AND (" + SQLUtil.gerarLikeSemAcentos("peDo.NM_PESSOA", "'%' || :nome || '%'") + " OR "+
				                   SQLUtil.gerarLikeSemAcentos("identDo.DS_IDENTIFICADOR_REGISTRADO", "'%' || :cpf || '%'") +
		             "	      ) ";

		//Não retorna os docentes passados por parâmetro.
		if(!ValidatorUtil.isEmpty(notInRelacionamentos))
			sql+=" AND rel_pessoa.id NOT IN " + SQLUtil.gerarStringIn(notInRelacionamentos) + " ";
		
		if(wherePrograma)
			sql += " AND ppgIesDo.ID_PROGRAMA = :idPrograma ";		
			
		sql += "ORDER BY peDo.NM_PESSOA";			

	    Query q = getEntityManager().createNativeQuery(sql);

		if(wherePrograma)
			q.setParameter("idPrograma", idPrograma); 

		q.setParameter("nome", "%"+cpfNome.toUpperCase()+"%");
		q.setParameter("cpf", "%"+cpfNome.toUpperCase()+"%");
		q.setParameter("dataAtual", new Date(), TemporalType.DATE);

		List<Docente> docentes = new ArrayList<Docente>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {
			int i = 0;
			
			Docente d = new Docente();
			d.setPapelPessoa(new PapelPessoa());
			d.getPapelPessoa().setPessoa(new PessoaFisica());

			d.getPessoa().setId(((BigDecimal)obj[i++]).longValue());
			d.getRelacionamentoPessoa().setId(((BigDecimal)obj[i++]).longValue());
			d.getPessoa().setNmPessoa((String)obj[i++]);
			d.setId(((BigDecimal)obj[i++]).longValue());

			docentes.add(d);
		}

		return docentes;
	}


	/**
	 * Responsável por buscar os docentes pela Pessoa, Programa e Ano
	 * @param idPessoa
	 * @param idPrograma
	 * @param ano
	 * @return
	 */
	public List<Docente> findByPessoaProgramaAno(long idPessoa, long idPrograma, int ano){

		String sql = "SELECT DISTINCT papelpessoa.id_pessoa, " +
				"                     pessoa.nm_pessoa, " +
				"	                  docente.id_docente, " +
				"	                  vinculo.cd_carga_horaria " +

				"	 FROM ppg_online.docente_categoria categoria " +
				"	 INNER JOIN ppg_online.docente docente ON categoria.id_docente=docente.id_docente " +
				"	 INNER JOIN ppg_gestao.programa_instituicao_ensino pies ON docente.id_programa_instituicao_ensino=pies.ID_PROGRAMA_INSTITUICAO_ENSINO " +
				"	 INNER JOIN corporativo.relacionamento_pessoa relpessoa ON docente.id_relacionamento=relpessoa.id_relacionamento " +
				"	 INNER JOIN corporativo.papel_pessoa papelpessoa ON relpessoa.id_sub_papel = papelpessoa.id_papel_pessoa " +
				"	 INNER JOIN corporativo.pessoa pessoa ON papelpessoa.id_pessoa=pessoa.id_pessoa " +
				"	 LEFT JOIN corporativo.vinculo_emprego vinculo ON (vinculo.id_relacionamento = relpessoa.id_relacionamento AND vinculo.id_programa_snpg = pies.id_programa) " +
				
				"	WHERE 1=1 ";
		
		if(idPessoa > 0)
			sql += " AND pessoa.id_pessoa = :idPessoa ";
		
		if(idPrograma > 0)
			sql += " AND pies.ID_PROGRAMA = :idPrograma ";
		
		if(ano > 0) {
			sql += 	" AND (EXTRACT(YEAR FROM categoria.dt_Inicio) <= :ano) " +
					" AND ( " +
					"	categoria.dt_Fim IS NULL " +
					"	OR (EXTRACT(YEAR FROM categoria.dt_Fim)) >= :ano " +
					" ) ";
		}else{
			sql += 	" AND ( " +
					"	categoria.dt_Fim IS NULL " +
					"	OR TRUNC(categoria.dt_Fim) > TRUNC(sysdate) " +
					" ) ";
		}
		
		sql += " ORDER BY pessoa.nm_pessoa ";

		Query q = getEntityManager().createNativeQuery(sql);
		
		if(idPessoa > 0)
			q.setParameter("idPessoa", idPessoa);
		if(idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		if(ano > 0) 
			q.setParameter("ano", ano);

		List<Docente> docentes = new ArrayList<Docente>();

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {
			int i = 0;
			
			Docente d = new Docente();
			d.setPapelPessoa(new PapelPessoa());
			d.getPapelPessoa().setPessoa(new PessoaFisica());
			d.setVinculoAtual(new VinculoEmprego());

			d.getPessoa().setId(((BigDecimal)obj[i++]).longValue());
			d.getPessoa().setNmPessoa((String)obj[i++]);
			d.setId(((BigDecimal)obj[i++]).longValue());
			d.getVinculoAtual().setCargaHorariaSemanal((String)obj[i++]);

			docentes.add(d);
		}

		return docentes;
	}

	/**
	 * Retorna os ids dos {@link Docente} baseados no {@link RelacionamentoPessoa} e programa 
	 * de Insituição de Ensino
	 * 
	 * @param relDocentes
	 * @param ano 
	 * @param idProgramaIes
	 * @return
	 */
	public Map<Long, Docente> findDocentesByRelacionamentoPrograma(Collection<Long> relDocentes, long idPrograma, Integer ano){
		String sql = "SELECT D.ID_RELACIONAMENTO, " +
					 "       D.ID_DOCENTE   " +
					 "  FROM PPG_ONLINE.DOCENTE D " +
					 "       INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PIES ON PIES.ID_PROGRAMA_INSTITUICAO_ENSINO = D.ID_PROGRAMA_INSTITUICAO_ENSINO  " +
					 "       INNER JOIN PPG_ONLINE.DOCENTE_CATEGORIA DC ON DC.ID_DOCENTE = D.ID_DOCENTE " + 
					 "        INNER JOIN PPG_ONLINE.CATEGORIA_DOCENTE CD ON CD.ID_CATEGORIA_DOCENTE = DC.ID_CATEGORIA_DOCENTE " +
					 " WHERE PIES.ID_PROGRAMA = :idPrograma " +
					 "   AND " + SQLUtil.gerarStringIn("D.ID_RELACIONAMENTO", relDocentes) +
					 " 	 AND DC.DT_INICIO = (SELECT MAX(DC2.DT_INICIO) " + 
					 " 		                   FROM PPG_ONLINE.DOCENTE_CATEGORIA DC2" + 
					 " 		                  WHERE EXTRACT (YEAR FROM DC2.DT_INICIO) <= :ano " + 
					 "                          AND (DC2.DT_FIM IS NULL OR EXTRACT (YEAR FROM DC2.DT_FIM) >= :ano) " + 
					 "                          AND DC2.ID_DOCENTE = D.ID_DOCENTE) ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);

		Map<Long, Docente> retorno = new HashMap<Long, Docente>();

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			retorno.put(parseLong(obj[0]), new Docente(parseLong(obj[1])));
		}

		return retorno;
	}
	
	/**
	 * Recupera o número total de {@link Docente}
	 * 
	 * @param idPrograma
	 * @param idIes
	 * @param ano
	 * @return
	 */
	public HashMap<Long, Long> findTotalDocenteByCategoria(long idPrograma, long idIes, int ano) {

		String sql = 	" SELECT DISTINCT categoria.id_categoria_docente, COUNT(DISTINCT docente.id_docente) " +
				
						//Docente e Categoria
						" FROM ppg_online.docente docente " +  					
						" JOIN ppg_online.docente_categoria docente_categoria ON docente_categoria.id_docente = docente.id_docente " +
						" JOIN ppg_online.categoria_docente categoria ON categoria.id_categoria_docente = docente_categoria.id_categoria_docente " +
						
						// ProgramaIES e VinculoEmprego com o programa
						" JOIN ppg_gestao.programa_instituicao_ensino prog_ies ON prog_ies.id_programa_instituicao_ensino = docente.id_programa_instituicao_ensino " +
						
						" WHERE EXTRACT(YEAR FROM docente_categoria.dt_inicio) <= :ano " +
						" AND ( " +
						"	docente_categoria.dt_fim IS NULL " +
						"	OR EXTRACT(YEAR FROM docente_categoria.dt_fim) >= :ano " +
						" ) ";
		
		if(idPrograma > 0)
			sql += " AND prog_ies.id_programa = :idPrograma ";
		
		if(idIes > 0)
			sql += " AND prog_ies.id_instituicao_ensino = :idIes ";
				
		sql +=	" GROUP BY categoria.id_categoria_docente "; 

		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ano", ano);		
		
		if(idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		if(idIes > 0)
			q.setParameter("idIes", idIes);
		
		HashMap<Long, Long> mapa = new HashMap<Long, Long>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			mapa.put(parseLong(obj[i++]), parseLong(obj[i++]));
		}
		
		return mapa;
	}
	
	/**
	 * Recupera o número total de {@link Docente}
	 * 
	 * @param idPrograma
	 * @param idIes
	 * @param ano
	 * @return
	 */
	public int findTotalDocente(long idPrograma, long idIes, int ano) {

		String sql = 	" SELECT COUNT(DISTINCT docente.id_docente) " +
				
						//Docente e Categoria
						" FROM ppg_online.docente docente " +  					
						" JOIN ppg_online.docente_categoria docente_categoria ON docente_categoria.id_docente = docente.id_docente " +
						" JOIN ppg_online.categoria_docente categoria ON categoria.id_categoria_docente = docente_categoria.id_categoria_docente " +
						
						//IES Principal
						" INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = DOCENTE.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" +
						
						// ProgramaIES e VinculoEmprego com o programa
						" JOIN ppg_gestao.programa_instituicao_ensino prog_ies ON prog_ies.id_programa_instituicao_ensino = docente.id_programa_instituicao_ensino " +
						
						" WHERE EXTRACT(YEAR FROM docente_categoria.dt_inicio) <= :ano " +
						" AND ( " +
						"	docente_categoria.dt_fim IS NULL " +
						"	OR EXTRACT(YEAR FROM docente_categoria.dt_fim) >= :ano " +
						" ) ";
		
		if(idPrograma > 0)
			sql += " AND prog_ies.id_programa = :idPrograma ";
		
		if(idIes > 0)
			sql += " AND (PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes " +
			    	   "  OR PROG_IES.ID_INSTITUICAO_ENSINO = :idIes) ";

		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ano", ano);		
		
		if(idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		if(idIes > 0)
			q.setParameter("idIes", idIes);
		
		return parseInteger(q.getSingleResult());
	}
	
	/**
	 * Retorna as datas de início e fim de cada categoria do docente
	 * @param idDocente
	 * @return
	 */
	public List<Pair<Date, Date>> findDatasNoPrograma(long idDocente, long idPessoa, long idPrograma) {
		String hql = " SELECT DISTINCT categoria.dtInicio, categoria.dtFim " +
					 " FROM Docente docente " +
					 " JOIN docente.categorias categoria " +
					 " WHERE 1=1 ";
		
		if(idDocente > 0)
			hql+=" AND docente.id = :idDocente ";
		
		if(idPessoa > 0)
			hql+=" AND docente.relacionamentoPessoa.subPapel.pessoa.id = :idPessoa ";
		
		if(idPrograma > 0)
			hql+=" AND docente.programa.id = :idPrograma ";
		
		hql += " ORDER BY categoria.dtInicio ";
		
		Query q = getEntityManager().createQuery(hql);
		if(idDocente > 0)
			q.setParameter("idDocente", idDocente);
		if(idPessoa > 0)
			q.setParameter("idPessoa", idPessoa);
		if(idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		
		List<Pair<Date, Date>> datas = new ArrayList<Pair<Date, Date>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			datas.add(new Pair<Date, Date>((Date)obj[0], (Date)obj[1]));
		}
		
		return datas;
	}
	
	/**
	 * Busca o Docente para a visualização no portal público
	 * 
	 * @param idDocente
	 * @param ano
	 * @return
	 */
	public HashMap<String, Object> findDocentePUBLICO(long idDocente, int ano) {
		String sql = 	" SELECT DISTINCT docente.id_docente, pessoa.nm_pessoa, pessoa.id_pessoa, rel_pessoa.id_relacionamento, programa.id_programa, " +
						" categoria_docente.nm_categoria_docente, pais.nm_pais, programa.nm_programa, programa.cd_programa_ppg, " +
						" pessoa_ies.nm_pessoa AS nome_ies, ies.sg_instituicao_ensino, COALESCE(bolsa.categoria, '-') as bolsa, " +
						" nome_abnt.id_nome_abreviado_abnt, nome_abnt.nm_abreviado_abnt, nome_abnt.in_principal " +
		
						//Docente
						" FROM ppg_online.docente_categoria docente_categoria " +
						" JOIN ppg_online.categoria_docente categoria_docente ON categoria_docente.id_categoria_docente = docente_categoria.id_categoria_docente " +
						" JOIN ppg_online.docente docente ON docente.id_docente = docente_categoria.id_docente " +
				
						//Relacionamento Pessoa e Pessoa
						" JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = docente.id_relacionamento " +
						" JOIN corporativo.relacionamento_ocorrencia rel_ocorrencia ON rel_ocorrencia.id_relacionamento = rel_pessoa.id_relacionamento " +
						" JOIN corporativo.papel_pessoa papel ON papel.id_papel_pessoa = rel_pessoa.id_sub_papel " +
						" JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = papel.id_pessoa " +
						" JOIN corporativo.pais pais ON pais.id_pais = pessoa.id_pais " +
				
						//Programa e Instituição de Ensino
						" JOIN ppg_gestao.programa_instituicao_ensino prog_ies ON prog_ies.id_programa_instituicao_ensino = docente.id_programa_instituicao_ensino " +
						" JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = prog_ies.id_programa " +
						" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = prog_ies.id_instituicao_ensino " +
						" JOIN corporativo.pessoa pessoa_ies ON pessoa_ies.id_pessoa = ies.id_instituicao_ensino " +
						
						//Abreviatura
						" LEFT JOIN corporativo.nome_abnt nome_abnt ON nome_abnt.id_pessoa_fisica = pessoa.id_pessoa " +
						
						//Bolsa de Produtividade e Pesquisa
						" LEFT JOIN corporativo.identificador_registrado ir ON ir.id_pessoa = pessoa.id_pessoa " + 
						" LEFT JOIN sac_legado.sica_dados_pessoais dados_pessoais ON dados_pessoais.documento = ir.ds_identificador_registrado " +
						" LEFT JOIN sac_legado.sica_bolsa bolsa ON bolsa.identificador = dados_pessoais.identificador " +
						
						" WHERE docente.id_docente = :idDocente " +
						" AND ir.ID_TIPO_IDENTIFICADOR IN " + SQLUtil.gerarStringIn(TipoIdentificadorRegistrado.CPF, TipoIdentificadorRegistrado.PASSAPORTE);
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idDocente", idDocente);
		
		HashMap<String, Object> d = new HashMap<String, Object>();
		List<HashMap<String, Object>> abreviaturas = new ArrayList<HashMap<String, Object>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]>resultados = q.getResultList();
		
		for(Object[] obj: resultados){
			int i = 0;
			
			if(d.containsKey("idDocente"))
				i+=12;
			else{
				
				d.put("idDocente", ((BigDecimal)obj[i++]).longValue());
				d.put("nome", ((String)obj[i++]));
				d.put("idPessoa", ((BigDecimal)obj[i++]).longValue());
				d.put("idRelacionamento", ((BigDecimal)obj[i++]).longValue());
				d.put("idPrograma", ((BigDecimal)obj[i++]).longValue());
				d.put("categoria", ((String)obj[i++]));
				d.put("pais", ((String)obj[i++]));
				d.put("nomePrograma", ((String)obj[i++]));
				d.put("codigoPrograma", ((String)obj[i++]));
				d.put("nomeIES", ((String)obj[i++]));
				d.put("siglaIES", ((String)obj[i++]));
				d.put("bolsa", ((String)obj[i++]));
			}
			
			if(obj[i] != null){
				HashMap<String, Object> a = new HashMap<String, Object>();
				
				a.put("idAbreviatura",((BigDecimal)obj[i++]).longValue());
				a.put("nmAbreviatura",(String)obj[i++]);
				a.put("principal",((Character)obj[i++]).equals('S'));
				
				boolean existeAbreviatura = false;
				for(HashMap<String, Object> abre : abreviaturas){
					if(((Long)abre.get("idAbreviatura")).longValue() == ((Long)a.get("idAbreviatura")).longValue()){
						existeAbreviatura = true;
						break;
					}
				}
				
				if(!existeAbreviatura)
					abreviaturas.add(a);
			}
		}
		
		d.put("abreviaturas", abreviaturas);
		
		return d;
	}

	/**
	 * Dado um docente e o ano, verifica se o mesmo existe em um determinado ano
	 * @param idDocente
	 * @param ano
	 * @return
	 */
	public boolean isExisteDocenteAno(long idDocente, int ano) {
		
		String sql = 	" SELECT docente.id_docente " +
						" FROM ppg_online.docente docente " +  					
						" JOIN ppg_online.docente_categoria docente_categoria ON docente_categoria.id_docente = docente.id_docente " +
						" WHERE docente.id_docente = :idDocente " +
						" AND EXTRACT(YEAR FROM docente_categoria.dt_inicio) <= :ano " +
						" AND ( " +
						"	docente_categoria.dt_fim IS NULL " +
						"	OR EXTRACT(YEAR FROM docente_categoria.dt_fim) >= :ano " +
						" ) ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idDocente", idDocente);
		q.setParameter("ano", ano);
		
		@SuppressWarnings("unchecked")
		List<Object> resultados = q.getResultList();
		
		return !resultados.isEmpty();
	}
	
	/**
	 * Retorna o {@link Docente} permanentes associado ao programa, ies e pessoa
	 * 
	 * @param nome
	 * @param idPrograma
	 * @return
	 * @throws DAOException
	 */
	public Docente findPermanenteByPessoaProgramaInstituicaoEnsino(long idPessoa, long idPrograma, long idIes){
		StringBuilder hql = new StringBuilder();
		hql.append(" SELECT docente " +
				"FROM DocenteRelacionamentoCategoria docenteCategoria" +
				" JOIN docenteCategoria.categoriaDocente categoria " +
				" JOIN docenteCategoria.docente docente " +
				" JOIN docente.relacionamentoPessoa rel_pessoa " +
				" JOIN rel_pessoa.subPapel pp " +
				" JOIN pp.pessoa p " +
				" JOIN p.identificadoresRegistrados ir " +
				" JOIN docente.programaInstituicaoEnsino programaIes "+
				" JOIN programaIes.programa programa "+
				" WHERE 1=1 " +
				" and programa.id = :idPrograma " +
				" AND categoria.id = :idPermanente " +
				" AND docenteCategoria.dtFim IS NULL " + 
				" AND ir.tipoIdentificadorRegistrado.id = :tipoIdentificador " +
				" AND p.id = :idPessoa" +
				" ORDER BY p.nmPessoa ");

		Query q = getEntityManager().createQuery(hql.toString());
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("tipoIdentificador", TipoIdentificadorRegistrado.CPF);
		q.setParameter("idPrograma",idPrograma);
		q.setParameter("idPermanente", CategoriaDocente.PERMANENTE);
		
		q.setMaxResults(1);
		
		try {
			return (Docente) q.getSingleResult();
		} catch (NoResultException e) {
			return null;
		}
	}
	
	public List<Docente> findByProgramaPeriodo(long idPrograma, Date data, PaginacaoListagem paginacao){
		String sql = " SELECT docente.id_docente, " +
					 "		 rel_pessoa.id_relacionamento, " +
					 "		 papel.id_papel_pessoa, " +
					 "		 pessoa.id_pessoa, " +
					 "		 pessoa.nm_pessoa," +
					 "		 categoria_docente.NM_CATEGORIA_DOCENTE " +
					 " FROM ppg_online.docente docente " +
					 "	JOIN ppg_online.docente_categoria docente_categoria ON docente_categoria.id_docente = docente.id_docente " +
					 "	JOIN ppg_online.categoria_docente categoria_docente ON categoria_docente.id_categoria_docente = docente_categoria.id_categoria_docente " +
					 "	JOIN ppg_gestao.programa_instituicao_ensino prog_ies ON prog_ies.id_programa_instituicao_ensino = docente.id_programa_instituicao_ensino " +
					 "	JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = prog_ies.id_programa  " +
					 "	JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = prog_ies.id_instituicao_ensino  " +
					 "	JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = docente.id_relacionamento " +
					 "	JOIN corporativo.papel_pessoa papel ON papel.id_papel_pessoa = rel_pessoa.id_sub_papel  " +
					 "	JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = papel.id_pessoa  " +
					 " WHERE programa.ID_PROGRAMA = :idPrograma " +
					 "	AND ( (TRUNC(docente_categoria.dt_inicio) <= :data AND ( docente_categoria.dt_fim IS NULL OR TRUNC(docente_categoria.dt_fim) >= :data)) " +
					 "		OR TRUNC(docente_categoria.dt_inicio) > :data ) " +
					 " ORDER BY pessoa.nm_pessoa";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("data", data, TemporalType.DATE);
		
		if (paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(*) FROM ("+sql+")");
			count.setParameter("idPrograma", idPrograma);
			count.setParameter("data", data, TemporalType.DATE);
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<Object[]> lista = q.getResultList();
		List<Docente> resultado = new ArrayList<>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			Docente docente = new Docente(parseLong(obj[i++]));
			docente.setRelacionamentoPessoa(new RelacionamentoPessoa(parseLong(obj[i++])));
			docente.getRelacionamentoPessoa().setSubPapel(new PapelPessoa(parseLong(obj[i++])));
			docente.getRelacionamentoPessoa().getSubPapel().setPessoa(new PessoaFisica(parseLong(obj[i++])));
			docente.getRelacionamentoPessoa().getSubPapel().getPessoa().setNmPessoa(parseString(obj[i++]));
			docente.setCategoriaDocente(new CategoriaDocente());
			docente.getCategoriaDocente().setDenominacao(parseString(obj[i++]));
			
			resultado.add(docente);
			
		}
		
		return resultado;
	}
	
	public boolean isDocenteVigenteNaData(long idPrograma, long idRelacionamento, Date dataInicio, Date dataFim) {
		StringBuilder sql = new StringBuilder()
				.append(" SELECT COUNT(*) ")
				.append("   FROM PPG_ONLINE.DOCENTE D ")
				.append("        INNER JOIN PPG_ONLINE.DOCENTE_CATEGORIA DC ON DC.ID_DOCENTE = D.ID_DOCENTE ")
				.append("  WHERE 1 = 1 ")
				.append("    AND D.ID_PROGRAMA = :idPrograma ")
				.append("    AND D.ID_RELACIONAMENTO = :idRelacionamento ")
				.append("    AND (DC.DT_FIM IS NULL AND DC.DT_INICIO <= :dataInicio ") 
				.append("         OR DC.DT_FIM IS NOT NULL AND :dataInicio BETWEEN DC.DT_INICIO AND DC.DT_FIM ");

		if (dataFim != null) {
			sql.append(" AND :dataFim BETWEEN DC.DT_INICIO AND DC.DT_FIM ");
		}
		
		sql.append(")");
		
		Query q = getEntityManager().createNativeQuery(sql.toString());
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idRelacionamento", idRelacionamento);
		q.setParameter("dataInicio", dataInicio);
		if (dataFim != null) {
			q.setParameter("dataFim", dataFim);
		}
		return parseLong(q.getSingleResult()) > 0;
	}
	
	public List<Pair<Date, Date>> findDatasCategoriasDocente(long idPrograma, String nomePessoa) {
		StringBuilder sql = new StringBuilder()
				.append(" SELECT DC.DT_INICIO, DC.DT_FIM ")
				.append("   FROM PPG_ONLINE.DOCENTE D ")
				.append("        INNER JOIN PPG_ONLINE.DOCENTE_CATEGORIA DC ON DC.ID_DOCENTE = D.ID_DOCENTE ")
				.append(" INNER JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rp  ON rp.ID_RELACIONAMENTO  = d.ID_RELACIONAMENTO ")
				.append(" INNER JOIN CORPORATIVO.PAPEL_PESSOA pp ON pp.ID_PAPEL_PESSOA = rp.ID_SUB_PAPEL ")
				.append(" INNER JOIN CORPORATIVO.PESSOA p ON P.ID_PESSOA = PP.ID_PESSOA ")
				.append("  WHERE 1 = 1 ")
				.append("    AND D.ID_PROGRAMA = :idPrograma ")
		        .append("    AND P.NM_PESSOA  = :nomePessoa" );
		
		Query q = getEntityManager().createNativeQuery(sql.toString());
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("nomePessoa", nomePessoa);
		
		List<Object[]> lista = q.getResultList();
		List<Pair<Date, Date>> datasCategorias = new ArrayList<>();
		
		for (Object[] obj : lista){
			int i=0;
			
			DocenteRelacionamentoCategoria docenteCategoria = new DocenteRelacionamentoCategoria();
			docenteCategoria.setDtInicio(parseDate(obj[i++]));
			docenteCategoria.setDtFim(parseDate(obj[i++]));
			
			Pair datas = new Pair<Date, Date>(docenteCategoria.getDtInicio(), docenteCategoria.getDtFim());
			datasCategorias.add(datas);
		}
		
		return datasCategorias;
	}
	
	@SuppressWarnings({ "unchecked", "unused" })
	public String findCategoriaByIdRelacionamento(long idRelacionamento, Integer ano, long idProgramaIes) {
		String sql = "SELECT CATEGORIA.NM_CATEGORIA_DOCENTE " + 
					 "  FROM CORPORATIVO.RELACIONAMENTO_PESSOA REL " + 
					 "       JOIN CORPORATIVO.PAPEL_PESSOA SUB ON SUB.ID_PAPEL_PESSOA = REL.ID_SUB_PAPEL " + 
					 "       JOIN PPG_ONLINE.DOCENTE DOCENTE ON DOCENTE.ID_RELACIONAMENTO = REL.ID_RELACIONAMENTO " + 
					 "       JOIN PPG_ONLINE.DOCENTE_CATEGORIA CAT ON CAT.ID_DOCENTE = DOCENTE.ID_DOCENTE " + 
					 "       JOIN PPG_ONLINE.CATEGORIA_DOCENTE CATEGORIA ON CATEGORIA.ID_CATEGORIA_DOCENTE = CAT.ID_CATEGORIA_DOCENTE " + 
					 " WHERE REL.ID_RELACIONAMENTO = :idRelacionamento " + 
					 " AND DOCENTE.ID_PROGRAMA_INSTITUICAO_ENSINO = :idProgIes " +		
					 " AND CAT.ID_DOCENTE_CATEGORIA = (SELECT MAX(CAT2.ID_DOCENTE_CATEGORIA) " + 
					 " 		FROM PPG_ONLINE.DOCENTE_CATEGORIA CAT2 " + 
					 "      WHERE CAT2.ID_DOCENTE = DOCENTE.ID_DOCENTE " + 
					 "      	AND EXTRACT(YEAR FROM CAT2.DT_INICIO) <= :ano " + 
					 "      	AND (EXTRACT(YEAR FROM CAT2.DT_FIM) >= :ano OR CAT2.DT_FIM IS NULL))";
		
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idRelacionamento", idRelacionamento);
		q.setParameter("idProgIes", idProgramaIes);
		
		q.setParameter("ano", (ano != null && ano > 0) ? ano : CalendarUtil.getAnoAtual());
		
		
		try {
			return (String) q.getSingleResult();
		} catch (NoResultException e) {
			return null;
		}
	}
	
	public DocenteIes findAtualByDocente(long idDocente){
		String sql = "SELECT dIes FROM Docente d JOIN d.associacaoIesDocenteAtual dIes WHERE d.id = :idDocente";
		
		Query q = em.createQuery(sql);
		q.setParameter("idDocente", idDocente);
		
		try {
			return (DocenteIes) q.getSingleResult();
		} catch (NoResultException e) {
			return null;
		}
	}
	
	public List<DocenteIes> findAllByDocente(long idDocente){
		
		String sql = "SELECT doIes.ID_DOCENTE_IES, doIes.DH_FIM , doIes.DH_INICIO, doIes.DH_ULTIMA_ALTERACAO, doIes.ID_DOCENTE, "
				+ "			doIes.DS_USUARIO_ULTIMA_ALTERACAO, doIes.ID_INSTITUICAO_ENSINO,doIes.ID_PROGRAMA_INSTITUICAO_ENSINO , doIes.ID_RELACIONAMENTO  FROM PPG_ONLINE.DOCENTE_IES doIes WHERE doIes.ID_DOCENTE = :idDocente ORDER BY doIes.DH_FIM DESC";
		
		Query q = getEntityManager().createNativeQuery(sql.toString());
		q.setParameter("idDocente", idDocente);
		
		try {
			
			List<Object[]> resultList = q.getResultList();
			List<DocenteIes> listaDocenteIes = new ArrayList<>();;
			
			for (Object[] obj : resultList) {
				int i=0;
				DocenteIes docenteIes = new DocenteIes();
				docenteIes.setId(parseLong(obj[i++]));
				docenteIes.setDhFim((Date)obj[i++]);
				docenteIes.setDhInicio((Date)obj[i++]);
				docenteIes.setDhUltimaAlteracao((Date)obj[i++]);
				docenteIes.setDocente(new Docente(parseLong(obj[i++])));
				docenteIes.setDsUsuarioUltimaAlteracao((String)obj[i++]);	
				docenteIes.setInstituicaoEnsino(new InstituicaoEnsino(parseLong(obj[i++])));
				docenteIes.setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino(parseLong(obj[i++])));
				docenteIes.setRelacionamento(new RelacionamentoPessoa(parseLong(obj[i++])));
				listaDocenteIes.add(docenteIes);
				
			}
			
			return listaDocenteIes;
		} catch (NoResultException e) {
			return null;
		}
	}
	
	/**
	 * Retorna o ID da {@link InstituicaoEnsino} do docente.
	 * 
	 * @param idDocente
	 * @return
	 */
	public long findIdIesByDocente(long idDocente){
		String hql = 	" SELECT ies.id_instituicao_ensino " +						
						" FROM corporativo.instituicao_ensino ies " +
						" JOIN ppg_online.docente_ies dos_ies on dos_ies.id_instituicao_ensino = ies.id_instituicao_ensino " +
						" JOIN ppg_online.docente docente on docente.id_docente_ies = dos_ies.id_docente_ies " +						
						" where docente.id_docente = :idDocente ";		
		
		Query q = getEntityManager().createNativeQuery(hql);
		
		q.setParameter("idDocente", idDocente);	
		
		return  ((BigDecimal)q.getSingleResult()).longValue();	
	}
	
	public List<Docente> findDocentesByPpgIes(long idPrograma, long idIes) {
		String sql = "SELECT DISTINCT docente.id_docente, " + 
				"docente_categoria.id_docente_categoria, " + 
				"docente_categoria.dt_inicio,  " + 
				"docente_categoria.dt_fim, " + 
				"categoria_docente.id_categoria_docente, "+
				"categoria_docente.nm_categoria_docente, " + 
				"prog_ies.id_programa_instituicao_ensino, " + 
				"prog_ies.id_instituicao_ensino, " + 
				"programa.id_programa, " + 
				"rel_pessoa.id_relacionamento,  " + 
				"pessoa.id_pessoa " + 
				
				"FROM ppg_online.docente docente   " + 
				"JOIN ppg_online.docente_categoria docente_categoria ON docente_categoria.id_docente = docente.id_docente   " + 
				"JOIN ppg_online.categoria_docente categoria_docente ON categoria_docente.id_categoria_docente = docente_categoria.id_categoria_docente   " + 
				"JOIN ppg_gestao.programa_instituicao_ensino prog_ies ON prog_ies.id_programa_instituicao_ensino = docente.id_programa_instituicao_ensino   " + 
				"JOIN ppg_online.docente_ies doIes on doIes.ID_DOCENTE_IES = docente.ID_DOCENTE_IES  " + 
				"JOIN corporativo.instituicao_ensino iesDocente ON iesDocente.id_instituicao_ensino = doIes.id_instituicao_ensino   " + 
				"JOIN corporativo.pessoa pessoaIesDocente on pessoaIesDocente.id_pessoa = iesDocente.ID_INSTITUICAO_ENSINO 						 " + 
				"JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = prog_ies.id_programa   " + 
				"JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = prog_ies.id_instituicao_ensino   " + 
				"JOIN corporativo.pessoa pessoaIes on pessoaIes.id_pessoa = ies.id_instituicao_ensino   " + 
				"JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = docente.id_relacionamento   " + 
				"JOIN corporativo.relacionamento_ocorrencia rel_ocorrencia ON rel_ocorrencia.id_relacionamento = rel_pessoa.id_relacionamento   " + 
				"JOIN corporativo.papel_pessoa papel ON papel.id_papel_pessoa = rel_pessoa.id_sub_papel   " + 
				"JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = papel.id_pessoa  " + 
				
				"WHERE programa.id_programa = :idPrograma " + 
				"AND iesDocente.id_instituicao_ensino = :idIes " + 
				"AND docente_categoria.dt_fim IS NULL ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idIes", idIes);
		
		List<Docente> docentes = new ArrayList<>();
		List<Object[]> result = q.getResultList();
		
		for(Object[] obj: result) {
			int i =0;
			
			Docente d = new Docente(parseLong(obj[i++]));
			d.setCategorias(new ArrayList<DocenteRelacionamentoCategoria>());
			
			DocenteRelacionamentoCategoria docenteCategoria = new DocenteRelacionamentoCategoria(); 
			docenteCategoria.setId(parseLong(obj[i++]));
			docenteCategoria.setDtInicio(parseDate(obj[i++]));
			docenteCategoria.setDtFim(parseDate(obj[i++]));
			
			d.getCategorias().add(docenteCategoria);
			d.setCategoriaDocente(new CategoriaDocente(parseLong(obj[i++])));
			d.getCategoriaDocente().setDenominacao(parseString(obj[i++]));
			d.setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino(parseLong(obj[i++])));
			d.getProgramaInstituicaoEnsino().setInstituicaoEnsino(new InstituicaoEnsino(parseLong(obj[i++])));
			d.getProgramaInstituicaoEnsino().setPrograma(new Programa(parseLong(obj[i++])));
			d.setRelacionamentoPessoa(new RelacionamentoPessoa(parseLong(obj[i++])));
			d.getRelacionamentoPessoa().setSubPapel(new PapelPessoa());
			d.setPessoa(new PessoaFisica(parseLong(obj[i++])));
			d.setPrograma(new Programa(d.getProgramaInstituicaoEnsino().getPrograma().getId()));
			
			docentes.add(d);
		}
		
		return docentes;
	}
	
}
