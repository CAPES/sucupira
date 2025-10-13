package br.gov.capes.sucupira.gestaoppg.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;
import javax.persistence.TemporalType;

import org.apache.commons.lang.StringUtils;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dao.ISecretarioProgramaDao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.SecretarioPrograma;

public class SecretarioProgramaDao extends GenericDao implements ISecretarioProgramaDao{

	public List<SecretarioPrograma> findGeral(Long idInstituicao, Long idPrograma, String docente, Date periodoInicial, Date periodoFinal, PaginacaoListagem paginacao){
		
		boolean whereInstituicao = (idInstituicao != null && idInstituicao > 0 ? true : false);
		boolean wherePrograma = (idPrograma != null && idPrograma > 0 ? true : false);
		boolean whereDocente = (docente != null && !docente.isEmpty() ? true : false);
		boolean wherePeriodo = (periodoInicial != null && periodoFinal != null ? true : false);

		String select = 	" SELECT secretario.id_relacionamento_programa_ies, programaModalidade.id_programa_modalidade, " + 
                			" programaModalidade.nm_programa_modalidade, pessoaIes.id_pessoa as id_ies, " + 
                			" pessoaIes.nm_pessoa as nome_ies, programa.id_programa, " + 
                			" programa.nm_programa, programa.cd_programa_ppg, pessoaCoord.id_pessoa, pessoaCoord.nm_pessoa, " +
                			" COALESCE(email.ID_CORREIO_ELETRONICO,0), COALESCE(email.DS_CORREIO_ELETRONICO,''), " +
                			" secretario.dt_inicio_vigencia, secretario.dt_fim_vigencia ";  
		
		String sql	= 	" FROM   corporativo.relacionamento_programa_ies secretario " +
						" INNER JOIN ppg_gestao.programa_ppg programa ON secretario.id_programa_snpg = programa.id_programa " +  
						" INNER JOIN ppg_gestao.programa_modalidade programaModalidade ON programa.id_programa_modalidade = programaModalidade.id_programa_modalidade " +
						" INNER JOIN corporativo.relacionamento_pessoa relPessoa ON secretario.id_relacionamento = relPessoa.id_relacionamento " + 
						" INNER JOIN corporativo.papel_pessoa papelPessoaCoord ON relPessoa.id_sub_papel = papelPessoaCoord.id_papel_pessoa " + 
						" INNER JOIN corporativo.pessoa pessoaCoord ON papelPessoaCoord.id_pessoa = pessoaCoord.id_pessoa  " +
						" LEFT JOIN CORPORATIVO.CORREIO_ELETRONICO email " +
						"	ON (email.ID_PESSOA = pessoaCoord.ID_PESSOA AND email.IN_PRINCIPAL_FINALIDADE = :principal " +
						" AND email.id_finalidade_endereco = :idfinalidade ) ";
		
		if (whereInstituicao)
			sql +=	" inner join CORPORATIVO.PAPEL_PESSOA pp on pp.ID_PAPEL_PESSOA = relPessoa.ID_SUPER_PAPEL " +
					" inner join CORPORATIVO.PESSOA pessoaIes on pessoaIes.id_pessoa = pp.ID_PESSOA ";
		else
			sql +=  " INNER JOIN corporativo.papel_pessoa papelPessoaIes " + 
					"	ON relPessoa.id_super_papel = papelPessoaIes.id_papel_pessoa " + 
					" INNER JOIN corporativo.pessoa pessoaIes " + 
					"	ON papelPessoaIes.id_pessoa = pessoaIes.id_pessoa ";	
		
		
		sql += " WHERE  papelPessoaCoord.id_tipo_papel = :idTipoPapel ";
		
		
		if(wherePeriodo) {
			sql += (" AND (((secretario.dt_inicio_vigencia BETWEEN :periodoInicial AND :periodoFinal) AND " +
					"(secretario.dt_fim_vigencia BETWEEN :periodoInicial AND :periodoFinal)) OR " +
					"(secretario.dt_inicio_vigencia BETWEEN :periodoInicial AND :periodoFinal) ) ");
		} else if(periodoInicial != null){
			sql += (" AND (secretario.dt_inicio_vigencia >= :periodoInicial) ");
		} else if(periodoFinal != null){
			sql += (" AND (secretario.dt_fim_vigencia <= :periodoFinal) ");
		}
		
		if (whereInstituicao)
			sql += " AND pessoaIes.id_pessoa = :idInstituicao ";
				
		if(wherePrograma)
			sql += (" AND programa.id_programa = :idPrograma ");

		if(whereDocente)
			if(!StringUtils.isNumeric(docente.replaceAll("[.-]", ""))) {
				sql += (" AND " + SQLUtil.gerarLikeSemAcentos("pessoaCoord.nm_pessoa", ":docente") + " ");
			}else {
				sql += (" AND pessoaCoord.ds_identificador_registrado = :docente");
			}
		
		sql += (" ORDER BY programa.nm_programa, pessoaCoord.nm_pessoa  ");
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		q.setParameter("idTipoPapel", TipoPapelPessoa.TIPO_PAPEL_SECRETARIO_PROGRAMA);
		q.setParameter("principal", new Character('S'));
		q.setParameter("idfinalidade", TipoFinalidadeEndereco.CONTATO);
		
		if(wherePeriodo) {
			q.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
			q.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
		} else if(periodoInicial != null){
			q.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
		} else if(periodoFinal != null){
			q.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
		}
		
		if (whereInstituicao)
			q.setParameter("idInstituicao", idInstituicao);
		
		if(wherePrograma)
			q.setParameter("idPrograma", idPrograma);
				
		if(whereDocente)
			if(!StringUtils.isNumeric(docente.replaceAll("[.-]", ""))) {
				q.setParameter("docente", "%"+docente.toUpperCase()+"%");
			}
			else {
				q.setParameter("docente",docente.replaceAll("[.-]", ""));
			}
			

		if(paginacao != null){
			
			Query count = getEntityManager().createNativeQuery("SELECT Count(distinct secretario.id_relacionamento_programa_ies)  " + sql);
			count.setParameter("idTipoPapel", TipoPapelPessoa.TIPO_PAPEL_SECRETARIO_PROGRAMA);
			count.setParameter("principal", new Character('S'));
			count.setParameter("idfinalidade", TipoFinalidadeEndereco.CONTATO);
			
			if(wherePeriodo) {
				count.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
				count.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
			} else if(periodoInicial != null){
				count.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
			} else if(periodoFinal != null){
				count.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
			}
			
			if (whereInstituicao)
				count.setParameter("idInstituicao", idInstituicao);
						
			if(wherePrograma)
				count.setParameter("idPrograma", idPrograma);
			
			if(whereDocente)
				
				if(!StringUtils.isNumeric(docente.replaceAll("[.-]", ""))) {
					count.setParameter("docente", "%"+docente.toUpperCase()+"%");	
				}else {
					count.setParameter("docente", docente.replaceAll("[.-]", ""));
				}
				
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<SecretarioPrograma> secretarios = new ArrayList<SecretarioPrograma>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			SecretarioPrograma coor = new SecretarioPrograma();
			coor.getRelacionamento().setSuperPapel(new PapelPessoa());
			coor.getRelacionamento().getSuperPapel().setPessoa(new PessoaFisica());
			coor.getPrograma().setModalidade(new ProgramaModalidade());
			
			coor.setId(((BigDecimal)obj[i++]).longValue());
			coor.getPrograma().getModalidade().setId(((BigDecimal)obj[i++]).longValue());
			coor.getPrograma().getModalidade().setNome((String)obj[i++]);
			coor.getPessoaIes().setId(((BigDecimal)obj[i++]).longValue());
			coor.getPessoaIes().setNmPessoa((String)obj[i++]);
			coor.getPrograma().setId(((BigDecimal)obj[i++]).longValue());
			coor.getPrograma().setNome((String)obj[i++]);
			coor.getPrograma().setCodigo((String)obj[i++]);
			
			coor.getPessoa().setId(((BigDecimal)obj[i++]).longValue());
			coor.getPessoa().setNmPessoa((String)obj[i++]);
			coor.getPessoa().setCorreioEletronico(new CorreioEletronico());
			coor.getPessoa().getCorreioEletronico().setId(parseLong(obj[i++]));
			coor.getPessoa().getCorreioEletronico().setDsCorreioEletronico(parseString(obj[i++]));
			coor.setInicioVigencia((Date)obj[i++]);
			coor.setFimVigencia((Date)obj[i++]);
			
			if (!secretarios.contains(coor))
				secretarios.add(coor);
		}
		
		return secretarios;
	}

	public SecretarioPrograma findByPrimaryKey(long idSecretarioPrograma) {
		SecretarioPrograma secretario = findByPrimaryKey(SecretarioPrograma.class, idSecretarioPrograma);
		
		secretario.setPrograma(findByPrimaryKey(Programa.class, secretario.getIdPrograma()));
		
		return secretario;
	}

	public List<SecretarioPrograma> findSecretarioByPrograma(long idPrograma, boolean somenteAtivo) {
		String sql = " SELECT DISTINCT secretaria.id_relacionamento_programa_ies, secretaria.id_relacionamento, " +
				" secretaria.id_programa_snpg, secretaria.st_situacao, " +
				" secretaria.dt_inicio_vigencia, secretaria.dt_fim_vigencia," +
				" secretaria.nr_versao, secretaria.ds_observacao, subPapel.ID_PESSOA  " +
				" FROM corporativo.relacionamento_programa_ies secretaria " +
				" JOIN corporativo.relacionamento_pessoa relacionamento ON secretaria.id_relacionamento = relacionamento.id_relacionamento " +
				" JOIN corporativo.papel_pessoa subPapel ON subPapel.id_papel_pessoa = relacionamento.id_sub_papel  " +
				" WHERE secretaria.id_programa_snpg = :idPrograma " +
				" AND relacionamento.id_tipo_relacionamento = " + TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_SECRETARIO_PPG +
				" AND subPapel.id_tipo_papel = " + TipoPapelPessoa.TIPO_PAPEL_SECRETARIO_PROGRAMA;
			
		if(somenteAtivo){
			sql += 	" AND TRUNC(secretaria.dt_inicio_vigencia) <= TRUNC(SYSDATE) " +
					" AND ( " +
					"	secretaria.dt_fim_vigencia IS NULL " +
					"	OR TRUNC(secretaria.dt_fim_vigencia) >= TRUNC(SYSDATE) " +
					" ) ";
		}
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);

		List<SecretarioPrograma> secretarios =  new ArrayList<SecretarioPrograma>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj : lista){
			int i = 0;
			
			SecretarioPrograma secretario = new SecretarioPrograma();
			
			secretario.setId(parseLong(obj[i++]));
			secretario.getRelacionamento().setId(parseLong(obj[i++]));
			secretario.getPrograma().setId(parseLong(obj[i++]));
			secretario.setIdPrograma(secretario.getPrograma().getId());
			secretario.setSituacao(parseString(obj[i++]));
			secretario.setInicioVigencia(parseDate(obj[i++]));
			secretario.setFimVigencia(parseDate(obj[i++]));
			secretario.setNrVersao(parseShort(obj[i++]));
			secretario.setObservacoes(parseString(obj[i++]));
			secretario.getPessoa().setId(parseLong(obj[i++]));
			secretarios.add(secretario);
		}
		
		return secretarios;
	}

	@Override
	public SecretarioPrograma findSecretarioProgramaByPessoa(long idPessoa) throws DAOException {
			
			String sql = "SELECT cp.id_relacionamento_programa_ies, cp.st_situacao, cp.dt_inicio_vigencia, cp.dt_fim_vigencia, " +
					" cp.ds_observacao, relacionamento.id_relacionamento, subPapel.id_papel_pessoa AS idSubPapel, pessoa.id_pessoa AS idPessoa, " +
					" pessoa.nm_pessoa AS nomePessoa, pessoa.ds_identificador_registrado, superPapel.id_papel_pessoa AS idSuperPapel, " +
					" pessoaIes.id_pessoa AS idPessoaIes, pessoaIes.nm_pessoa AS nomeIes, programa.id_programa, programa.nm_programa, " +
					" programa.cd_programa_snpg, programa.cd_programa_ppg, areaConhecimento.id_area_conhecimento, areaConhecimento.nm_area_conhecimento " +
					" FROM corporativo.relacionamento_programa_ies cp " +
					" JOIN ppg_gestao.programa_ppg programa 	ON cp.id_programa_snpg = programa.id_programa " +
					" JOIN corporativo.area_conhecimento areaConhecimento 	ON programa.id_area_conhecimento_atual = areaConhecimento.id_area_conhecimento " +
					" JOIN corporativo.relacionamento_pessoa relacionamento 	ON cp.id_relacionamento = relacionamento.id_relacionamento " +
					" JOIN corporativo.relacionamento_ocorrencia ocorrencia 	ON relacionamento.id_relacionamento = ocorrencia.id_relacionamento " +
					" JOIN corporativo.papel_pessoa subPapel 	ON relacionamento.id_sub_papel = subPapel.id_papel_pessoa " +
					" JOIN corporativo.pessoa pessoa 	ON subPapel.id_pessoa = pessoa.id_pessoa " +
					" JOIN corporativo.tipo_papel_pessoa tipoPapel 	ON subPapel.id_tipo_papel = tipoPapel.id_tipo_papel " +
					" JOIN corporativo.papel_pessoa superPapel 	ON relacionamento.id_super_papel = superPapel.id_papel_pessoa " +
					" JOIN corporativo.pessoa pessoaIes 	ON superPapel.id_pessoa = pessoaIes.id_pessoa " +
					" WHERE pessoa.id_pessoa = :idPessoa  AND cp.dt_inicio_vigencia <= sysdate " +
					" AND ( " +
					"	cp.dt_fim_vigencia >= sysdate " +
					"	OR cp.dt_fim_vigencia IS NULL " +
					" ) " +
					" AND (ocorrencia.dt_fim_relacionamento IS NULL) " +
					" AND " + SQLUtil.gerarStringIn("tipoPapel.id_tipo_papel", 	TipoPapelPessoa.TIPO_PAPEL_SECRETARIO_PROGRAMA);
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idPessoa", idPessoa);
			
			@SuppressWarnings("unchecked")
			List<Object[]> lista = q.getResultList();
			for(Object[] obj : lista){
				int i = 0;
				
				SecretarioPrograma cp = new SecretarioPrograma();
				cp.setRelacionamento(new RelacionamentoPessoa());
				cp.getRelacionamento().setSubPapel(new PapelPessoa());
				cp.getRelacionamento().setSuperPapel(new PapelPessoa());
				cp.getRelacionamento().getSubPapel().setTipoPapel(new TipoPapelPessoa());
				cp.getRelacionamento().getSubPapel().setPessoa(new PessoaFisica());
				cp.getRelacionamento().getSuperPapel().setPessoa(new InstituicaoEnsino());
				cp.getRelacionamento().getSubPapel().getPessoa().setTipoIdentificador(new TipoIdentificadorRegistrado());
				cp.getPessoa().setPais(new Pais());
				cp.setPrograma(new Programa());
				cp.getPrograma().setAreaConhecimento(new AreaConhecimento());
				
				cp.setId(parseLong(obj[i++]));
				cp.setSituacao(parseString(obj[i++]));
				cp.setInicioVigencia(parseDate(obj[i++]));
				cp.setFimVigencia(parseDate(obj[i++]));
				cp.setObservacoes(parseString(obj[i++]));

				cp.getRelacionamento().setId(parseLong(obj[i++]));
				cp.getRelacionamento().getSubPapel().setId(parseLong(obj[i++]));
				cp.getRelacionamento().getSubPapel().getPessoa().setId(parseLong(obj[i++]));
				cp.getRelacionamento().getSubPapel().getPessoa().setNmPessoa(parseString(obj[i++]));
				cp.getRelacionamento().getSubPapel().getPessoa().setDsIdentificadorRegistrado(parseString(obj[i++]));
				cp.getRelacionamento().getSubPapel().getPessoa().getTipoIdentificador().setId(TipoIdentificadorRegistrado.CPF);

				cp.getRelacionamento().getSuperPapel().setId(parseLong(obj[i++]));
				cp.getRelacionamento().getSuperPapel().getPessoa().setId(parseLong(obj[i++]));
				cp.getRelacionamento().getSuperPapel().getPessoa().setNmPessoa((parseString(obj[i++])));
				
				cp.getPrograma().setId(parseLong(obj[i++]));
				cp.getPrograma().setNome(parseString(obj[i++]));
				cp.getPrograma().setCodigoSNPG(parseString(obj[i++]));
				cp.getPrograma().setCodigo(parseString(obj[i++]));
				
				cp.getPrograma().getAreaConhecimento().setId(parseLong(obj[i++]));
				cp.getPrograma().getAreaConhecimento().setNome(parseString(obj[i++]));
				
				return cp;
			}
			
			return null;
	}

	@Override
	public SecretarioPrograma findSecretarioProgramaByProgramaIes(long idPrograma, long idIes, Long idPessoa) {
		String sql = 	" SELECT sec_prog.id_relacionamento_programa_ies, sec_prog.id_relacionamento, " +
				" sec_prog.id_programa_snpg, sec_prog.st_situacao, sec_prog.dt_inicio_vigencia, " +
				" sec_prog.dt_fim_vigencia, sec_prog.ds_observacao, " +
				" pessoa.id_pessoa AS id_pessoa_cord, " +
				" ir.ds_identificador_registrado, ir.id_tipo_identificador, pessoa.nm_pessoa AS nome_pessoa_cord, " +
				" sub_papel.id_tipo_papel, pessoa_ies.id_pessoa AS id_pessoa_ies, pessoa_ies.nm_pessoa AS nome_pessoa_ies, " +
				" pessoaFisica.dt_nascimento, pais.id_pais, pais.nm_pais, pais.nm_nacionalidade, pais.CD_PAIS_ISO " +
				
				//Coordenador
				" FROM corporativo.relacionamento_programa_ies sec_prog " +
				" JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = sec_prog.id_relacionamento " +
				" JOIN corporativo.relacionamento_ocorrencia ocorrencia ON ocorrencia.id_relacionamento = rel_pessoa.id_relacionamento " +
				
				//Instituição de Ensino
				" JOIN corporativo.papel_pessoa super_papel ON super_papel.id_papel_pessoa = rel_pessoa.id_super_papel " +
				" JOIN corporativo.pessoa pessoa_ies ON pessoa_ies.id_pessoa = super_papel.id_pessoa " +
				
				//Pessoa do Coordenador
				" JOIN corporativo.papel_pessoa sub_papel ON sub_papel.id_papel_pessoa = rel_pessoa.id_sub_papel " +
				" JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = sub_papel.id_pessoa " +
				" JOIN corporativo.pessoa_fisica pessoaFisica ON pessoa.id_pessoa = pessoaFisica.id_pessoa_fisica " +
				" JOIN corporativo.pais pais ON pessoa.id_pais = pais.id_pais " +
				" JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO ir ON ir.ID_PESSOA = pessoa.ID_PESSOA " +
				
				" WHERE ir.ID_TIPO_IDENTIFICADOR = :CPF " +
				" AND sec_prog.id_programa_snpg = :idPrograma " +						
				" AND sub_papel.id_tipo_papel = " + TipoPapelPessoa.TIPO_PAPEL_SECRETARIO_PROGRAMA;


		if(isNotEmpty(idIes)) 
			sql += 	" AND pessoa_ies.id_pessoa = :idIes ";
		
		if(isNotEmpty(idPessoa))
			sql += " AND pessoa.id_pessoa = :idPessoa ";
		
		sql += " ORDER BY sec_prog.dt_fim_vigencia DESC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setMaxResults(1);
		
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("CPF", TipoIdentificadorRegistrado.CPF);
		
		if(isNotEmpty(idPessoa))
			q.setParameter("idPessoa", idPessoa);
		
		if(isNotEmpty(idIes))
			q.setParameter("idIes", idIes);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista =  q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			SecretarioPrograma cp = new SecretarioPrograma();
			cp.setRelacionamento(new RelacionamentoPessoa()) ;
			cp.getRelacionamento().setSubPapel(new PapelPessoa());
			cp.getRelacionamento().setSuperPapel(new PapelPessoa());
			cp.getRelacionamento().getSubPapel().setTipoPapel(new TipoPapelPessoa());
			cp.getRelacionamento().getSubPapel().setPessoa(new PessoaFisica());
			cp.getRelacionamento().getSuperPapel().setPessoa(new InstituicaoEnsino());
			cp.setPrograma(new Programa());
			cp.getPessoa().setPais(new Pais());
			
			cp.setId(((BigDecimal)obj[i++]).longValue());
			cp.getRelacionamento().setId(((BigDecimal)obj[i++]).longValue());
			cp.getPrograma().setId(((BigDecimal)obj[i++]).longValue());
			cp.setSituacao(((Character)obj[i++]).toString());
			cp.setInicioVigencia((Date)obj[i++]);
			cp.setFimVigencia((Date)obj[i++]);
			cp.setObservacoes((String)obj[i++]);
			cp.getRelacionamento().getSubPapel().getPessoa().setId(((BigDecimal)obj[i++]).longValue());
			
			cp.getRelacionamento().getSubPapel().getPessoa().setDsIdentificadorRegistrado((String)obj[i++]);			
			cp.getRelacionamento().getSubPapel().getPessoa().setTipoIdentificador(new TipoIdentificadorRegistrado());			
			cp.getRelacionamento().getSubPapel().getPessoa().getTipoIdentificador().setId(((BigDecimal)obj[i++]).longValue());
			
			IdentificadorRegistrado ident = new IdentificadorRegistrado();			
			ident.setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado());
			ident.setNumeroIdentificadorRegistrado(cp.getRelacionamento().getSubPapel().getPessoa().getDsIdentificadorRegistrado());
			ident.getTipoIdentificadorRegistrado().setId(cp.getRelacionamento().getSubPapel().getPessoa().getTipoIdentificador().getId());
			cp.getPessoa().setIdentificadorRegistrado(ident);
			
			cp.getRelacionamento().getSubPapel().getPessoa().setNmPessoa((String)obj[i++]);
			cp.getRelacionamento().getSubPapel().getTipoPapel().setId(((BigDecimal)obj[i++]).longValue());
			cp.getRelacionamento().getSuperPapel().getPessoa().setId(((BigDecimal)obj[i++]).longValue());
			cp.getRelacionamento().getSuperPapel().getPessoa().setNmPessoa((String)obj[i++]);
			cp.getPessoaFisica().setDtNascimento((Date)obj[i++]);
			cp.getPessoa().getPais().setId(((BigDecimal)obj[i++]).longValue());
			cp.getPessoa().getPais().setNmPais((String)obj[i++]);
			cp.getPessoa().getPais().setNmNacionalidade((String)obj[i++]);
			cp.getPessoa().getPais().setCdPaisIso((String)obj[i++]);
			
			return cp;
		}
		
		return null;
	}

	/**
	 * Retorna o coordenador principal do programa. 
	 * Contem o identificador da entida, identificador e nome da pessoa e correio eletronico.
	 * 
	 * @param idPrograma
	 * @return
	 */
	public boolean isPrincipalByProgramaAndPessoa(long idPrograma, long idPessoa){
		String sql = " SELECT cord_prog.ID_RELACIONAMENTO_PROGRAMA_IES" +
					 " FROM corporativo.relacionamento_programa_ies cord_prog " +
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = cord_prog.ID_PROGRAMA_SNPG" +
					 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 "	JOIN PPG_GESTAO.PROGRAMA_IES_PERIODO periodoPpgIes ON periodoPpgIes.ID_PROGRAMA_IES_PERIODO = programaIes.ID_PROGRAMA_IES_PERIODO " +
					 "	JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = cord_prog.id_relacionamento " +
					 "	JOIN corporativo.papel_pessoa super_papel ON super_papel.id_papel_pessoa = rel_pessoa.id_super_papel " +
					 "	JOIN corporativo.papel_pessoa sub_papel ON sub_papel.id_papel_pessoa = rel_pessoa.id_sub_papel " +
					 " WHERE programaIes.IN_IES_PRINCIPAL = :principal" +
					 "	AND sub_papel.id_pessoa = :pessoa " +
					 "	AND programa.ID_PROGRAMA = :programa " +
					 "	AND super_papel.ID_PESSOA = programaIes.ID_INSTITUICAO_ENSINO " +
					 "	AND cord_prog.dt_inicio_vigencia <= :hoje " +
					 "	AND ( cord_prog.dt_fim_vigencia >= :hoje OR cord_prog.dt_fim_vigencia IS NULL )" +
					 "	AND ( periodoPpgIes.DH_FIM IS NULL OR TRUNC(periodoPpgIes.DH_FIM) >= :hoje)" + 
					 "  AND sub_papel.id_tipo_papel = " + TipoPapelPessoa.TIPO_PAPEL_SECRETARIO_PROGRAMA;
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("programa", idPrograma);
		q.setParameter("pessoa", idPessoa);
		q.setParameter("hoje", new Date(), TemporalType.DATE);
		
		q.setMaxResults(1);
		
		try {
			Object result = q.getSingleResult();
			if (result != null){
				Long id = parseLong(result);
				return id != null;
			}
		} catch (NoResultException e) {}
		
		return false;
	}
}
