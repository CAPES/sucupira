package br.gov.capes.sucupira.gestaoppg.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Named;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dao.IProgramaInstituicaoEnsinoDao;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaInstituicaoEnsinoAdapter;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.EnderecoFisico;
import br.gov.capes.corporativo.dominio.EnderecoURL;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Municipio;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.Telefone;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.Uf;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dto.ProgramaIesCategoriaDocente;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaIesPeriodo;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaIesPrincipal;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsinoTelefone;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;

/**
 * DAO responsável por realizar consultas referentes aos programaIes
 * 
 * @author Mario Melo
 *
 */
@Named 
public class ProgramaInstituicaoEnsinoDao extends GenericDao implements IProgramaInstituicaoEnsinoDao{
	
	public ProgramaInstituicaoEnsino findByPrimaryKey(long idProgramaIes) {
		return findByPrimaryKey(ProgramaInstituicaoEnsino.class, idProgramaIes);
	}
	
	public List<ProgramaInstituicaoEnsino> findProgramaIesComEnderecoFisicoByPrograma(long idPrograma){
		
		String sql = 	" SELECT DISTINCT pies.ID_PROGRAMA_INSTITUICAO_ENSINO, "+
						" periodo.id_programa_ies_periodo, " +
						" periodo.DH_INICIO, periodo.dh_fim, pies.IN_IES_PRINCIPAL, " +
						" pessoa_ies.nm_pessoa, ies.sg_instituicao_ensino, " +
						" municipio.nm_municipio, uf.sg_uf, uf.nm_uf " +
						
						//Programa e Instituição de Ensino
						" FROM ppg_gestao.programa_instituicao_ensino pies " +
						" JOIN ppg_gestao.programa_ies_periodo periodo on periodo.id_programa_ies_periodo = pies.id_programa_ies_periodo " +
						" JOIN ppg_gestao.programa_ppg programa ON pies.id_programa = programa.id_programa " +
						" JOIN corporativo.instituicao_ensino ies ON pies.id_instituicao_ensino = ies.id_instituicao_ensino " +
						" JOIN corporativo.pessoa pessoa_ies ON pessoa_ies.id_pessoa = ies.id_instituicao_ensino " +
						
						//Endereço
						" LEFT JOIN corporativo.ENDERECO_FISICO ENDERECO_FISICO ON ENDERECO_FISICO.ID_ENDERECO_FISICO = pies.id_ENDERECO_FISICO " +
						" LEFT JOIN corporativo.municipio municipio ON municipio.id_municipio = endereco_fisico.id_municipio " +
						" LEFT JOIN corporativo.uf uf ON uf.id_uf = municipio.id_uf " +
						
						" WHERE programa.id_programa = :idPrograma " +
						" ORDER BY pessoa_ies.nm_pessoa, ies.sg_instituicao_ensino ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		
		List<ProgramaInstituicaoEnsino> listaPies = new ArrayList<ProgramaInstituicaoEnsino>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			ProgramaInstituicaoEnsino pies = new ProgramaInstituicaoEnsino();
			pies.setEnderecoFisico(new EnderecoFisico());
			pies.getEnderecoFisico().setMunicipio(new Municipio());
			pies.getEnderecoFisico().getMunicipio().setUf(new Uf());
			
			pies.setId(parseLong(obj[i++]));
			
			ProgramaIesPeriodo periodo = new ProgramaIesPeriodo();
			periodo.setId(parseLong(obj[i++]));
			periodo.setDataInclusao((Date)obj[i++]);
			periodo.setDataExclusao((Date)obj[i++]);
			pies.setPeriodoAtual(periodo);
			
			pies.setPrincipal(parseBoolean(obj[i++]));
			pies.getInstituicaoEnsino().setNmPessoa((String)obj[i++]);
			pies.getInstituicaoEnsino().setSgInstituicaoEnsino((String)obj[i++]);
			
			pies.getEnderecoFisico().getMunicipio().setNmMunicipio((String)obj[i++]);
			pies.getEnderecoFisico().getMunicipio().getUf().setSgUf((String)obj[i++]);
			pies.getEnderecoFisico().getMunicipio().getUf().setNmUf((String)obj[i++]);
			
			listaPies.add(pies);
		}
		
		return listaPies;
	}
	
	/**
	 * Busca as intituições de ensino associadas ao programa
	 * 
	 * @param idPrograma
	 * @return
	 */
	public List<ProgramaInstituicaoEnsino> findByPrograma(long idPrograma){
		
		String sql = 	" SELECT pies.ID_PROGRAMA_INSTITUICAO_ENSINO, pies.IN_IES_PRINCIPAL, " +
						" periodo.id_programa_ies_periodo, periodo.dh_inicio, periodo.dh_fim, " +
						" pies.nr_latitude, pies.nr_longitude, " +
						" ies.id_instituicao_ensino, " +
						" pessoa_ies.nm_pessoa, ENDERECO_FISICO.nr_cep, " +
						" ENDERECO_FISICO.ds_logradouro, ENDERECO_FISICO.ds_numero_endereco, " +
						" ENDERECO_FISICO.ds_complemento, ENDERECO_FISICO.nm_bairro, " +
						" municipio.nm_municipio, uf.sg_uf, " +
						" ENDERECO_URL.ds_url, email.ds_correio_eletronico, " +
						" pies_telefone.ID_PROGRAMA_IES_TELEFONE, telefone.cd_area, telefone.nr_telefone, " +
						" telefone.ds_ramal, telefone.cs_tipo_fisico, finalidade_telefone.id_finalidade_endereco " +
						
						//Programa e Instituição de Ensino
						" FROM ppg_gestao.programa_instituicao_ensino pies " +
						" JOIN ppg_gestao.programa_ies_periodo periodo on periodo.id_programa_ies_periodo = pies.id_programa_ies_periodo " +
						" JOIN ppg_gestao.programa_ppg programa ON pies.id_programa = programa.id_programa " +
						" JOIN corporativo.instituicao_ensino ies ON pies.id_instituicao_ensino = ies.id_instituicao_ensino " +
						" JOIN corporativo.pessoa pessoa_ies ON pessoa_ies.id_pessoa = ies.id_instituicao_ensino " +
						
						//Telefone e Correio Eletronico
						" LEFT JOIN ppg_gestao.PROG_INSTITUICAO_ENSINO_TEL pies_telefone ON pies_telefone.ID_PROGRAMA_INSTITUICAO_ENSINO = pies.ID_PROGRAMA_INSTITUICAO_ENSINO " +
						" LEFT JOIN corporativo.telefone telefone ON telefone.id_telefone = pies_telefone.id_telefone " +
						" LEFT JOIN corporativo.tipo_finalidade_endereco finalidade_telefone ON finalidade_telefone.id_finalidade_endereco = telefone.id_finalidade_endereco " +
						" LEFT JOIN corporativo.correio_eletronico email ON email.id_correio_eletronico = pies.id_correio_eletronico " +
						
						//Endereço e URL
						" LEFT JOIN corporativo.ENDERECO_URL ENDERECO_URL ON ENDERECO_URL.id_ENDERECO_URL = pies.id_ENDERECO_URL " +
						" LEFT JOIN corporativo.ENDERECO_FISICO ENDERECO_FISICO ON ENDERECO_FISICO.ID_ENDERECO_FISICO = pies.id_ENDERECO_FISICO " +
						" LEFT JOIN corporativo.municipio municipio ON municipio.id_municipio = endereco_fisico.id_municipio " +
						" LEFT JOIN corporativo.uf uf ON uf.id_uf = municipio.id_uf " +
						
						
						" WHERE programa.id_programa = :idPrograma " +
						" AND (periodo.DH_FIM IS NULL OR periodo.dh_fim > sysdate) ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		
		List<ProgramaInstituicaoEnsino> listaPies = new ArrayList<ProgramaInstituicaoEnsino>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			ProgramaInstituicaoEnsino pies = new ProgramaInstituicaoEnsino();
			pies.setEnderecoURL(new EnderecoURL());
			pies.setEnderecoFisico(new EnderecoFisico());
			pies.setCorreioEletronico(new CorreioEletronico());
			pies.getEnderecoFisico().setMunicipio(new Municipio());
			pies.getEnderecoFisico().getMunicipio().setUf(new Uf());
			
			pies.setId(((BigDecimal)obj[i++]).longValue());
			pies.setPrincipal(parseBoolean(obj[i++]));

			ProgramaIesPeriodo periodo = new ProgramaIesPeriodo();
			periodo.setId(parseLong(obj[i++]));
			periodo.setProgramaInstituicaoEnsino(pies);
			periodo.setDataInclusao((Date)obj[i++]);
			Object dataExclusao = obj[i++];  
			periodo.setDataExclusao(dataExclusao != null?(Date)dataExclusao: null);

			pies.setPeriodoAtual(periodo);
			
			Object latitude = obj[i++];
			Object longitude = obj[i++];
			
			if(latitude!=null)
				pies.setNrLatitude(((BigDecimal)latitude).doubleValue());
			
			if(longitude!=null)
				pies.setNrLongitude(((BigDecimal)longitude).doubleValue());
			
			pies.getInstituicaoEnsino().setId(((BigDecimal)obj[i++]).longValue());
			pies.getInstituicaoEnsino().setNmPessoa((String)obj[i++]);
			
			pies.getEnderecoFisico().setNrCep((String)obj[i++]);
			pies.getEnderecoFisico().setDsLogradouro((String)obj[i++]);
			pies.getEnderecoFisico().setDsNumeroEndereco((String)obj[i++]);
			pies.getEnderecoFisico().setDsComplemento((String)obj[i++]);
			pies.getEnderecoFisico().setNmBairro((String)obj[i++]);
			pies.getEnderecoFisico().getMunicipio().setNmMunicipio((String)obj[i++]);
			pies.getEnderecoFisico().getMunicipio().getUf().setSgUf((String)obj[i++]);
			
			pies.getEnderecoURL().setDsUrl((String)obj[i++]);
			pies.getCorreioEletronico().setDsCorreioEletronico((String)obj[i++]);
			
			ProgramaInstituicaoEnsinoTelefone piesTelefone = new ProgramaInstituicaoEnsinoTelefone();
			if (obj[i] != null){
				piesTelefone.setId(((BigDecimal)obj[i++]).longValue());
				piesTelefone.setTelefone(new Telefone());
				piesTelefone.getTelefone().setCdArea((String)obj[i++]);
				piesTelefone.getTelefone().setNrTelefone((String)obj[i++]);
				piesTelefone.getTelefone().setDsRamal((String)obj[i++]);
				piesTelefone.getTelefone().setCsTipoFisico(((Character)obj[i++]));
				piesTelefone.setTipoFinalidadeEndereco(new TipoFinalidadeEndereco(((BigDecimal)obj[i++]).longValue()));
			} else
				i += 5;
			
			
			if(!listaPies.contains(pies)){
				pies.setProgramaInstituicaoEnsinoTelefone(new ArrayList<ProgramaInstituicaoEnsinoTelefone>());
				listaPies.add(pies);
			}
			
			int indexPies =  listaPies.indexOf(pies);
			
			if(piesTelefone.getId() > 0){
				if(piesTelefone.getTelefone().getCsTipoFisico() == Telefone.CS_TIPO_FAX)
					listaPies.get(indexPies).setFax(piesTelefone);
				else if(!listaPies.get(indexPies).getProgramaInstituicaoEnsinoTelefone().contains(piesTelefone))
					listaPies.get(indexPies).getProgramaInstituicaoEnsinoTelefone().add(piesTelefone);
			}
		}
		
		return listaPies;
	}
	
	/**
	 * Retornas todos os {@link ProgramaInstituicaoEnsino} baseado no id do programa
	 * 
	 * @param idPrograma
	 * @param anoBase
	 * @param isProjetado
	 * @return
	 */
	public List<ProgramaInstituicaoEnsino> findByPrograma(long idPrograma, Integer anoBase, boolean isProjetado){
		return findByPrograma(idPrograma, anoBase, isProjetado, true);
	}
	
	/**
	 * 
	 * TODO
	 * Método que deve ser verificaso se o ano base busca apenas o periodo atual, ou todos.
	 * @param idPrograma
	 * @param anoBase
	 * @param isProjetado
	 * @param somenteAtivos
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public List<ProgramaInstituicaoEnsino> findByPrograma(long idPrograma, Integer anoBase, boolean isProjetado, boolean somenteAtivos){
		String hql = null;
		
		if(isProjetado){
			hql = 	" SELECT DISTINCT pies.id, ies.id, ies.nmPessoa, ies.sgInstituicaoEnsino, programa.nome, pies.principal ";
		}else{
			hql = 	" SELECT pies ";
		}
		
		hql += " FROM ProgramaInstituicaoEnsino pies " +
			  " JOIN pies.programa programa " +
			  " JOIN pies.instituicaoEnsino ies " +
			  " WHERE programa.id = :idPrograma ";
		
		if(somenteAtivos){
			hql += " AND pies.periodoAtual.dataExclusao IS NULL ";
		}
		
		if( ! ValidatorUtil.isEmpty(anoBase)) {
			hql += " AND EXTRACT( YEAR FROM pies.periodoAtual.dataInclusao ) = :anoBase ";
		}
		
		hql+=" ORDER BY ies.nmPessoa asc ";
	
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPrograma", idPrograma);		
		if( ! ValidatorUtil.isEmpty(anoBase)) {
			q.setParameter("anoBase", anoBase);
		}
		
		List<ProgramaInstituicaoEnsino> retorno = new ArrayList<ProgramaInstituicaoEnsino>();
		
		if(isProjetado){
			
			List<Object[]> lista = q.getResultList();
			for(Object[] obj : lista){
				int i = 0;
				
				ProgramaInstituicaoEnsino pies = new ProgramaInstituicaoEnsino();
				pies.setId((Long) obj[i++]);
				pies.getInstituicaoEnsino().setId((Long) obj[i++]);
				pies.getInstituicaoEnsino().setNmPessoa((String) obj[i++]);
				pies.getInstituicaoEnsino().setSgInstituicaoEnsino((String) obj[i++]);
				
				pies.getPrograma().setId(idPrograma);
				pies.getPrograma().setNome((String) obj[i++]);
				pies.setPrincipal((Boolean) obj[i++]);
				
				retorno.add(pies);
			}
			
		}else{
			retorno = q.getResultList();
		}

		return retorno;
	}
	
	/**
	 * Método respondável por buscar os {@link ProgramaInstituicaoEnsino}
	 * @param nomePrograma
	 * @param idIes
	 * @param idAreaBasica
	 * @param idAreaAvaliacao
	 * @param conceitos
	 * @param situacaoPrograma
	 * @param idModalidade
	 * @param somenteProgramaEmRede
	 * @param minterDinter
	 * @param idRegiao
	 * @param idUf
	 * @param paginacao
	 * @return
	 */
	public List<ProgramaInstituicaoEnsino> findGeral(String nomePrograma, long idIes, long idAreaBasica, long idAreaAvaliacao, 
			Collection<String> conceitos, long situacaoPrograma, long idModalidade, boolean somenteProgramaEmRede, boolean minterDinter, 
			long idRegiao, long idUf, boolean considerarProgramaFormacao, boolean programaFormacao, PaginacaoListagem paginacao ) {
		
		boolean wherePrograma = isNotEmpty(nomePrograma);
		boolean whereIes = idIes > 0;
		boolean whereAreaBasica = idAreaBasica > 0;
		boolean whereAreaAvaliacao = idAreaAvaliacao > 0;
		boolean whereConceitos = isNotEmpty(conceitos);
		boolean whereSituacaoPrograma = situacaoPrograma > 0;
		boolean whereModalidade = idModalidade > 0;
		boolean whereUf = idUf > 0;
		boolean whereRegiao = idRegiao > 0;
		
		String select = 	" SELECT DISTINCT pIes.ID_PROGRAMA_INSTITUICAO_ENSINO, pessoa.nm_pessoa, ies.id_instituicao_ensino, ies.sg_instituicao_ensino," +
							" p.CD_PROGRAMA_PPG, p.NM_PROGRAMA, p.id_programa, " +
							" areaAv.nm_area_avaliacao, area.nm_area_conhecimento, " +
							" sit.id_programa_situacao, tipoSit.ID_TP_SITUACAO_CURSO_PROGRAMA, tipoSit.NM_TIPO_SITUACAO, " +
							" progModalidade.ID_PROGRAMA_MODALIDADE, progModalidade.NM_PROGRAMA_MODALIDADE, p.IN_PROGRAMA_FORMACAO ";

						//Programa, Situação e Modalidade
		String sql = 	" FROM ppg_gestao.programa_instituicao_ensino  pIes "+
						" JOIN ppg_gestao.programa_ies_periodo periodo on periodo.id_programa_ies_periodo = pIes.id_programa_ies_periodo " +
						" JOIN ppg_gestao.programa_ppg  p on p.id_programa = pIes.id_programa " +
						" JOIN ppg_gestao.PROGRAMA_SITUACAO sit on sit.ID_PROGRAMA_SITUACAO =  p.ID_PROGRAMA_SITUACAO_ATUAL "+
						" JOIN ppg_gestao.TP_SITUACAO_CURSO_PROGRAMA  tipoSit on tiposit.id_tp_situacao_curso_programa = sit.ID_TP_SITUACAO_PROGRAMA " +
						" JOIN PPG_GESTAO.programa_modalidade progModalidade on progModalidade.ID_PROGRAMA_MODALIDADE = p.id_programa_modalidade " +
						
						//Endereço
						" JOIN corporativo.endereco_fisico endereco ON endereco.id_endereco_fisico = pies.id_endereco_fisico " +
						" JOIN corporativo.municipio municipio ON municipio.id_municipio = endereco.id_municipio " +
						" JOIN corporativo.uf uf ON uf.id_uf = municipio.id_uf " +
						
						//Areas Conhecimento/Avaliação
						" JOIN corporativo.area_conhecimento area on area.id_area_conhecimento = p.id_area_conhecimento_atual "+
						" JOIN corporativo.area_avaliacao areaAv on areaav.id_area_avaliacao = area.id_area_avaliacao "+
						
						//Instituicao Ensino
						" JOIN corporativo.instituicao_ensino  ies on ies.id_instituicao_ensino = pIes.id_instituicao_ensino "+
						" JOIN CORPORATIVO.pessoa pessoa on pessoa.id_pessoa = ies.id_instituicao_ensino ";
		
		String where =	" WHERE (periodo.DH_FIM IS NULL OR periodo.dh_fim > sysdate) " +
						" AND tipoSit.ID_TP_SITUACAO_CURSO_PROGRAMA <>  " + TipoSituacao.CADASTRO_EM_ANDAMENTO ;
		
		if (minterDinter)
			sql += " JOIN PPG_GESTAO.MINTER_DINTER minterDinter on minterDinter.ID_PROGRAMA_INSTITUICAO_ENSINO = pIes.ID_PROGRAMA_INSTITUICAO_ENSINO ";
		
		if(whereIes) 
			where +=" AND  ies.id_instituicao_ensino = :idIes ";
		
		if(wherePrograma) 
			where += 	" AND ( " + SQLUtil.gerarLikeSemAcentos("p.NM_PROGRAMA",":nomePrograma ") +
					"		OR " + SQLUtil.gerarLikeSemAcentos("p.CD_PROGRAMA_PPG",":nomePrograma ") +
					" ) ";
		
		if(whereSituacaoPrograma) 
			where += " AND tipoSit.ID_TP_SITUACAO_CURSO_PROGRAMA = :situacaoPrograma ";
		
		if(whereAreaBasica) 
			where +=" AND area.id_area_conhecimento = :idAreaBasica ";
		
		if(whereAreaAvaliacao) 
			where +=" AND areaAv.id_area_avaliacao = :idAreaAvaliacao ";
		
		if(whereConceitos)
			where +=	" AND p.id_programa IN ( " +
						"	SELECT DISTINCT vwconceito.id_programa " +
						"	FROM curso.vw_curso_conceito vwconceito " +
						"	WHERE " + SQLUtil.gerarStringInAsString("vwconceito.cs_conceito", conceitos) +
						" ) ";
		
		if(whereModalidade) 
			where +=" AND  progModalidade.ID_PROGRAMA_MODALIDADE = :idModalidade ";
		
		if(whereRegiao)
			where += " AND uf.id_regiao = :idRegiao ";
		
		if(somenteProgramaEmRede){
			where += 	" AND EXISTS ( " +
						"	SELECT 1 " +
						"	FROM ppg_gestao.programa_instituicao_ensino rede" +
						"   JOIN ppg_gestao.programa_ies_periodo periodo_rede on periodo_rede.id_programa_ies_periodo = rede.id_programa_ies_periodo " +
						"	WHERE periodo_rede.DH_FIM IS NULL " +
						"	AND rede.id_programa = p.id_programa " +
						"	HAVING COUNT(DISTINCT rede.id_instituicao_ensino) > 1 " +
						" ) ";
		}
		
		if(whereUf)
			where += " AND uf.id_uf = :idUf ";
		
		if(considerarProgramaFormacao)
			where += " AND p.IN_PROGRAMA_FORMACAO = :programaFormacao ";
		
		String order = " ORDER BY p.NM_PROGRAMA, p.ID_PROGRAMA ";		
		
		Query q = getEntityManager().createNativeQuery(select+sql+where+order);	
		
		if(whereSituacaoPrograma) 	
			q.setParameter("situacaoPrograma",  situacaoPrograma);

		if(whereAreaAvaliacao) 	
			q.setParameter("idAreaAvaliacao",  idAreaAvaliacao);
		
		if(whereAreaBasica) 
			q.setParameter("idAreaBasica",  idAreaBasica);
		
		if(whereIes) 	
			q.setParameter("idIes",  idIes);
		
		if(wherePrograma) 	
			q.setParameter("nomePrograma",  "%"+nomePrograma.toUpperCase()+"%");
		
		if(whereModalidade) 	
			q.setParameter("idModalidade",  idModalidade);
		
		if(whereRegiao)
			q.setParameter("idRegiao",  idRegiao);
		
		if(whereUf)
			q.setParameter("idUf",  idUf);
		
		if(considerarProgramaFormacao)
			q.setParameter("programaFormacao", programaFormacao);
		
		if(paginacao != null){
			
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT pIes.ID_PROGRAMA_INSTITUICAO_ENSINO) " + sql+where);
			
			if(whereSituacaoPrograma) 	
				count.setParameter("situacaoPrograma",  situacaoPrograma);

			if(whereAreaAvaliacao) 	
				count.setParameter("idAreaAvaliacao",  idAreaAvaliacao);
			
			if(whereAreaBasica) 
				count.setParameter("idAreaBasica",  idAreaBasica);
			
			if(whereIes) 	
				count.setParameter("idIes",  idIes);
			
			if(wherePrograma) 	
				count.setParameter("nomePrograma",  "%"+nomePrograma.toUpperCase()+"%");
			
			if(whereModalidade) 	
				count.setParameter("idModalidade",  idModalidade);
			
			if(whereRegiao)
				count.setParameter("idRegiao",  idRegiao);
			
			if(whereUf)
				count.setParameter("idUf",  idUf);
			
			if(considerarProgramaFormacao)
				count.setParameter("programaFormacao", programaFormacao);
			
			Long quant = ((BigDecimal) count.getSingleResult()).longValue();
			paginacao.setTotalRegistros(Integer.parseInt(""+quant));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}

		List<ProgramaInstituicaoEnsino> programasIes = new ArrayList<ProgramaInstituicaoEnsino>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();	
		for(Object[] obj : lista) {
			
			ProgramaInstituicaoEnsino pIes = new ProgramaInstituicaoEnsino();
			pIes.setInstituicaoEnsino(new InstituicaoEnsino());
			pIes.setPrograma(new Programa());
			pIes.getPrograma().setAreaConhecimento(new AreaConhecimento());
			pIes.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());			
			pIes.getPrograma().setSituacaoPrograma(new SituacaoPrograma());
			pIes.getPrograma().getSituacaoPrograma().setTipoSituacao(new TipoSituacao());
			pIes.getPrograma().setModalidade(new ProgramaModalidade());
			
			int j = 0;
			
			pIes.setId(((BigDecimal) obj[j++]).longValue());
			pIes.getInstituicaoEnsino().setNmPessoa((String) obj[j++]);
			pIes.getInstituicaoEnsino().setId(parseLong(obj[j++]));
			pIes.getInstituicaoEnsino().setSgInstituicaoEnsino((String) obj[j++]);
			pIes.getPrograma().setCodigo((String) obj[j++]);
			pIes.getPrograma().setNome((String) obj[j++]);
			pIes.getPrograma().setId(((BigDecimal) obj[j++]).longValue());
			pIes.getPrograma().getAreaConhecimento().getAreaAvaliacao().setNome((String) obj[j++]);
			pIes.getPrograma().getAreaConhecimento().setNome((String) obj[j++]);			
			pIes.getPrograma().getSituacaoPrograma().setId(((BigDecimal) obj[j++]).longValue());
			pIes.getPrograma().getSituacaoPrograma().getTipoSituacao().setId(parseLong(obj[j++]));
			pIes.getPrograma().getSituacaoPrograma().getTipoSituacao().setDenominacao((String) obj[j++]);
			pIes.getPrograma().getModalidade().setId(((BigDecimal) obj[j++]).longValue());
			pIes.getPrograma().getModalidade().setNome((String) obj[j++]);
			pIes.getPrograma().setProgramaFormacao(parseBoolean(obj[j++]));
			
			programasIes.add(pIes);				
		}
		
		return programasIes;		
	}
	
	/**
	 * Método responsável por retornar o quantitativo de Dados de Programa a partir da IES e do nome do Programa 
	 * 
	 * @param nomePrograma
	 * @param idIes
	 * @return
	 */
	public long findQuantitativoPrograma (long idPrograma, long idIes){
		
		boolean wherePrograma = idPrograma > 0;
		boolean whereIes = idIes > 0;
		
		String select = "SELECT COUNT(DISTINCT pIes.ID_PROGRAMA_INSTITUICAO_ENSINO) ";
		
		String sql = " FROM ppg_gestao.programa_instituicao_ensino  pIes "+
				" JOIN ppg_gestao.programa_ies_periodo periodo on periodo.id_programa_ies_periodo = pIes.id_programa_ies_periodo " +
				" JOIN ppg_gestao.programa_ppg  p on p.id_programa = pIes.id_programa " +
				" JOIN ppg_gestao.PROGRAMA_SITUACAO sit on sit.ID_PROGRAMA_SITUACAO =  p.ID_PROGRAMA_SITUACAO_ATUAL "+
				" JOIN ppg_gestao.TP_SITUACAO_CURSO_PROGRAMA  tipoSit on tiposit.id_tp_situacao_curso_programa = sit.ID_TP_SITUACAO_PROGRAMA " +
				" JOIN PPG_GESTAO.programa_modalidade progModalidade on progModalidade.ID_PROGRAMA_MODALIDADE = p.id_programa_modalidade " +
				
				//Endereço
				" JOIN corporativo.endereco_fisico endereco ON endereco.id_endereco_fisico = pies.id_endereco_fisico " +
				" JOIN corporativo.municipio municipio ON municipio.id_municipio = endereco.id_municipio " +
				" JOIN corporativo.uf uf ON uf.id_uf = municipio.id_uf " +
				
				//Areas Conhecimento/Avaliação
				" JOIN corporativo.area_conhecimento area on area.id_area_conhecimento = p.id_area_conhecimento_atual "+
				" JOIN corporativo.area_avaliacao areaAv on areaav.id_area_avaliacao = area.id_area_avaliacao "+
				
				//Instituicao Ensino
				" JOIN corporativo.instituicao_ensino  ies on ies.id_instituicao_ensino = pIes.id_instituicao_ensino "+
				" JOIN CORPORATIVO.pessoa pessoa on pessoa.id_pessoa = ies.id_instituicao_ensino ";

		String where =	" WHERE periodo.DH_FIM IS NULL " +
				" AND tipoSit.ID_TP_SITUACAO_CURSO_PROGRAMA <>  " + TipoSituacao.CADASTRO_EM_ANDAMENTO ;
		
		if(wherePrograma) 
			where += 	" AND p.ID_PROGRAMA = :idPrograma ";
		
		if(whereIes) 
			where +=" AND  ies.id_instituicao_ensino = :idIes ";
		
		Query q = getEntityManager().createNativeQuery(select+sql+where);
		
		if(whereIes) 	
			q.setParameter("idIes", idIes);
		
		if(wherePrograma) 	
			q.setParameter("idPrograma", idPrograma);
		
		Long quant = ((BigDecimal) q.getSingleResult()).longValue();
		
		return quant;
	}
	
	/**
	 * Realiza a busca dos {@link ProgramaInstituicaoEnsino} para um programa e uma IES
	 * 
	 * @param idPrograma
	 * @return
	 */
	public ProgramaInstituicaoEnsino findAtivoByProgramaInstituicaoEnsino(long idInstituicaoEnsino, long idPrograma){	
		return findUnicoGeral(idInstituicaoEnsino, idPrograma, false, true);
	}
	
	/**
	 * Realiza a busca dos {@link ProgramaInstituicaoEnsino} para um programa e uma IES
	 * 
	 * @param idPrograma
	 * @return
	 */
	public ProgramaInstituicaoEnsino findAtivoByProgramaInstituicaoEnsinoByIdProgramaInstituicaoEnsino(long idProgramaInstituicaoEnsino, long idPrograma){	
		return findUnicoGeraProgramaInstituicaoEnsino(idProgramaInstituicaoEnsino, idPrograma, false, true);
	}
	
	/**
	 * Realiza a busca dos {@link ProgramaInstituicaoEnsino} para um programa e uma IES
	 * 
	 * @param idPrograma
	 * @return
	 */
	public ProgramaInstituicaoEnsino findAtivoPrincipalByProgramaInstituicaoEnsino(long idInstituicaoEnsino, long idPrograma){	
		return findUnicoGeral(idInstituicaoEnsino, idPrograma, true, true);
	}
	
	/**
	 * Busca um {@link ProgramaInstituicaoEnsino} com base no programa e na instituição de ensino
	 * @param idPrograma
	 * @param idInstituicaoEnsino
	 * @return
	 */
	public ProgramaInstituicaoEnsino findByProgramaIntituicaoEnsino(long idInstituicaoEnsino, long idPrograma){
		return findUnicoGeral(idInstituicaoEnsino, idPrograma, false, false);
	}
	
	private ProgramaInstituicaoEnsino findUnicoGeral(long idIes, long idPrograma, boolean somentePrincipal, boolean somenteAtivos){
		List<Long> idsIes = new ArrayList<Long>();
		
		if(idIes>0)
			idsIes.add(idIes);
		
		List<ProgramaInstituicaoEnsino> pies = findProgramaIesGeralByIesPPG(idsIes, idPrograma, somentePrincipal, somenteAtivos);
		
		if(!ValidatorUtil.isEmpty(pies))
			return pies.get(0);
		return null;
	}
	
	private ProgramaInstituicaoEnsino findUnicoGeraProgramaInstituicaoEnsino(long idProgramaInstituicaoEnsino, long idPrograma, boolean somentePrincipal, boolean somenteAtivos){
		List<Long> idsIes = new ArrayList<Long>();
		
		if(idProgramaInstituicaoEnsino>0)
			idsIes.add(idProgramaInstituicaoEnsino);
		
		List<ProgramaInstituicaoEnsino> pies = findProgramaIesGeralByIesPPG(idsIes, idPrograma, somentePrincipal, somenteAtivos);
		
		if(!ValidatorUtil.isEmpty(pies))
			return pies.get(0);
		return null;
	}
	
	public List<ProgramaInstituicaoEnsino> findByIesPPG(List<Long> idIes, long idPrograma){
		return findProgramaIesGeralByIesPPG(idIes, idPrograma, false, true);
	}
	
	/**
	 * Retorna apenas um {@link ProgramaInstituicaoEnsino} com base nos filtros passados
	 * @param idIes
	 * @param idPrograma
	 * @param somentePrincipal
	 * @param somenteAtivos
	 * @return
	 */
	public List<ProgramaInstituicaoEnsino> findProgramaIesGeralByIesPPG(List<Long> idIes, long idPrograma, boolean somentePrincipal, boolean somenteAtivos){
		
		String hql = 	" SELECT pies " +
						" FROM ProgramaInstituicaoEnsino pies" +
						//" JOIN pies.id = doIes.programaInstituicaoEnsino.id"	+
						" WHERE 1=1 ";
		
		if(somenteAtivos){
			hql += " AND pies.periodoAtual.dataExclusao IS NULL ";
		}
		if(somentePrincipal){
			hql += " AND pies.principal = :principal ";
		}
		if(!ValidatorUtil.isEmpty(idIes)){
			hql += " AND " + SQLUtil.gerarStringIn("pies.instituicaoEnsino.id", idIes) + " ";
		}
		if(idPrograma > 0){
			hql += " AND pies.programa.id = :idPrograma ";
		}
		
		hql += " ORDER BY pies.principal DESC ";
		
		Query q = getEntityManager().createQuery(hql);
		
		if(somentePrincipal)
			q.setParameter("principal", somentePrincipal);
		if(idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		
		@SuppressWarnings("unchecked")
		List<ProgramaInstituicaoEnsino> result = q.getResultList();
		
		return result;
	}

	/**
	 * Retorna apenas um {@link ProgramaInstituicaoEnsino} com base nos filtros passados
	 * @param idIes
	 * @param idPrograma
	 * @param somentePrincipal
	 * @param somenteAtivos
	 * @return
	 */
	private List<ProgramaInstituicaoEnsino> findProgramaIesGeralByProgramaInstituicaoEnsino(List<Long> idPogramaIntituicaoEnsino, long idPrograma, boolean somentePrincipal, boolean somenteAtivos){
		
		String hql = 	" SELECT pies " +
						" FROM ProgramaInstituicaoEnsino pies " +
						" WHERE 1=1 ";
		
		if(somenteAtivos){
			hql += " AND pies.periodoAtual.dataExclusao IS NULL ";
		}
		if(somentePrincipal){
			hql += " AND pies.principal = :principal ";
		}
		if(!ValidatorUtil.isEmpty(idPogramaIntituicaoEnsino)){
			hql += " AND " + SQLUtil.gerarStringIn("pies.id", idPogramaIntituicaoEnsino) + " ";
		}
		if(idPrograma > 0){
			hql += " AND pies.programa.id = :idPrograma ";
		}
		
		hql += " ORDER BY pies.principal DESC ";
		
		Query q = getEntityManager().createQuery(hql);
		
		if(somentePrincipal)
			q.setParameter("principal", somentePrincipal);
		if(idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		
		@SuppressWarnings("unchecked")
		List<ProgramaInstituicaoEnsino> result = q.getResultList();
		
		return result;
	}

	
	/**
	 * Retorna o {@link ProgramaInstituicaoEnsino} projetado baseado no idPrograma e idIes
	 * 
	 * @param idIes
	 * @param idPrograma
	 * @return
	 */
	public ProgramaInstituicaoEnsino findProjetadoByIesPrograma(long idIes,long idPrograma){	
		String hql = 	" SELECT pies.id, instituicaoEnsino.id, programa.id " +
						" FROM ProgramaInstituicaoEnsino pies " +
						" JOIN pies.programa programa " +
						" JOIN pies.instituicaoEnsino instituicaoEnsino " +
						" WHERE instituicaoEnsino.id = :idIes " +
						" AND programa.id = :idPrograma " +
						" AND pies.periodoAtual.dataExclusao IS NULL ";
		
		Query q = getEntityManager().createQuery(hql.toString());			
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idIes", idIes);
		
		q.setMaxResults(1);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			ProgramaInstituicaoEnsino pies = new ProgramaInstituicaoEnsino();
			pies.setPrograma(new Programa());
			pies.setInstituicaoEnsino(new InstituicaoEnsino());
			
			pies.setId((Long)obj[i++]);
			pies.getInstituicaoEnsino().setId((Long)obj[i++]);
			pies.getPrograma().setId((Long)obj[i++]);
			
			return pies;
		}
		
		return null;
	}
	
	/**
	 * Método responsável por buscar os {@link Curso} de um programa
	 * 
	 * @param idPrograma
	 * @return
	 */
	public List<Curso> buscarCursosByPrograma(long idPrograma) {	
		
		StringBuilder hql = new StringBuilder(	" select distinct c.id, " +
												" c.nome, c.equivalenciaCreditoCargaHoraria, " +
												" grau.id, grau.nome, c.situacaoCurso.id, c.situacaoCurso.tipoSituacao.id " +
												" from  Curso c " +
												" inner join c.grauAcademico grau " +
												" inner join c.programa p " +
												" inner join c.situacoesCurso sit " +												
												" where p.id = :idPrograma and c.situacaoCurso.id != " + TipoSituacao.DESATIVADO + 
												" and c.situacaoCurso.id != " + TipoSituacao.EM_DESATIVACAO);		
		
		Query q = getEntityManager().createQuery(hql.toString());			
		q.setParameter("idPrograma", idPrograma);	
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<Curso> cursos = new ArrayList<Curso>();
		for(int i = 0; i < lista.size(); i++){
			Object[] obj = (Object[])lista.get(i);
			int j = 0;
			
			Curso curso = new Curso();
			curso.setId((Long)obj[j++]);
			curso.setNome((String)obj[j++]);
			curso.setEquivalenciaCreditoCargaHoraria((Long)obj[j++]);
			
			curso.getGrauAcademico().setId((Long)obj[j++]);
			curso.getGrauAcademico().setNome((String)obj[j++]);

			curso.setSituacaoCurso(new SituacaoCurso());
			curso.getSituacaoCurso().setId((Long)obj[j++]);
			curso.getSituacaoCurso().setTipoSituacao(new TipoSituacao((Long)obj[j++]));
			cursos.add(curso);
		}
		
		return cursos;	
	}
	
	@SuppressWarnings("unchecked")
	public List<AreaConcentracaoPrograma> buscarAreasConcentracaoByCursos(List<Curso> cursos) {	
		
		StringBuilder hql = new StringBuilder(	" select DISTINCT a " +
												" from  Curso c " +
												" join c.areaConcentracaoProgramaCurso apc " +
												" join apc.areaConcentracaoPrograma a " +
												" where " + SQLUtil.gerarStringInPersistDB("c.id", cursos));		
		
		Query q = getEntityManager().createQuery(hql.toString());			
		List<AreaConcentracaoPrograma> retorno = q.getResultList();
		
		return retorno;	
	}
	
	/**
	 * Recupera os {@link ProgramaInstituicaoEnsino} de um programa
	 * @param idPrograma
	 * @return
	 */
	public List<HashMap<String, Object>> findProgramasInstituicaoEnsinoByPrograma(Long idPrograma){
		
		String sql = 	" select distinct ies.id_instituicao_ensino, pessoaies.nm_pessoa, programa.nm_programa, programa.cd_programa_ppg, endereco.nr_cep, endereco.ds_logradouro, endereco.ds_numero_endereco, " +
						" endereco.ds_complemento, endereco.nm_bairro, municipio.nm_municipio, email.ds_correio_eletronico, url.ds_url, " +
						" tel.cd_area, tel.nr_telefone, tel.ds_ramal, tel.id_telefone, tel.cs_tipo_fisico, pies.id_programa_instituicao_ensino  " +
						" from PPG_GESTAO.programa_instituicao_ensino pies " +
						" inner join ppg_gestao.programa_ies_periodo periodo on periodo.id_programa_ies_periodo = pies.id_programa_ies_periodo " +
						" inner join PPG_GESTAO.programa_ppg programa " +
						"	on pies.id_programa = programa.id_programa " +
						" inner join CORPORATIVO.instituicao_ensino ies " +
						"	on pies.id_instituicao_ensino = ies.id_instituicao_ensino " +
						" inner join CORPORATIVO.pessoa pessoaIes " +
						"	on ies.id_instituicao_ensino = pessoaIes.id_pessoa " +
						" left join CORPORATIVO.endereco_fisico endereco " +
						"	on pies.id_endereco_fisico = endereco.id_endereco_fisico " +
						" left join PPG_GESTAO.prog_instituicao_ensino_tel progIesTel " +
						"	on progiestel.id_programa_instituicao_ensino = pies.id_programa_instituicao_ensino " +
						" left join CORPORATIVO.telefone tel " +
						"	on progiestel.id_telefone = tel.id_telefone " + 
						" left join CORPORATIVO.municipio municipio " +
						"	on endereco.id_municipio = municipio.id_municipio " +
						" left join CORPORATIVO.correio_eletronico email " +
						"	on pies.id_correio_eletronico = email.id_correio_eletronico " +
						" left join CORPORATIVO.endereco_url url " +
						"	on pies.id_endereco_url = url.id_endereco_url " +	
						" where pies.id_programa = :idPrograma " +
						" and periodo.dh_fim IS NULL ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		
		List<HashMap<String, Object>> retorno = new ArrayList<HashMap<String, Object>>();

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista){
			HashMap<String, Object> map = new HashMap<String, Object>();
			int i = 0;
			
			// indica se uma ies ja foi adicionada no mapa
			boolean jaAdd = false; 
			for (HashMap<String, Object> m : retorno){
				if (((BigDecimal)obj[0]).longValue() == (Long)m.get("idIes")){
					map = m;
					jaAdd = true;
				}
			}
			
			Long idIes = ((BigDecimal)obj[i++]).longValue();
			String nomeIes = (String)obj[i++];
			String nomeProg = (String)obj[i++];
			String codProg = (String)obj[i++];
			String cep = (String)obj[i++];
			String logradouro = (String)obj[i++];
			String numEndereco = (String)obj[i++];
			String complemento = (String)obj[i++];
			String bairro = (String)obj[i++];
			String municipio = (String)obj[i++];
			String email = (String)obj[i++];
			String url = (String)obj[i++];
			String codArea = (String)obj[i++];
			String nrTel = (String)obj[i++];
			String ramal = (String)obj[i++];
			BigDecimal idTel = ((BigDecimal)obj[i++]);
			Character csTipoFisico = (Character)obj[i++];  
			Long idProgIes = ((BigDecimal)obj[i++]).longValue();
			
			if (!jaAdd){
				map.put("idIes",idIes);
				map.put("nomeIes",nomeIes);
				map.put("nomePrograma", nomeProg);
				map.put("cdPrograma", codProg);
				map.put("cep", cep);
				map.put("logradouro",logradouro);
				map.put("numeroEndereco", numEndereco);
				map.put("complemento", complemento);
				map.put("bairro", bairro);
				map.put("municipio", municipio);
				map.put("email", email);
				map.put("url", url);
				map.put("telefones", new ArrayList<Telefone>());
				map.put("idProgIes",idProgIes);
			}
			
			if(idTel != null) {
				
				Telefone tel = new Telefone();
				tel.setCdArea(codArea);
				tel.setNrTelefone(nrTel);
				tel.setDsRamal(ramal);
				tel.setId(idTel.longValue());
				tel.setCsTipoFisico(csTipoFisico);
				List<Telefone> tels= (List<Telefone>) map.get("telefones");
				tels.add(tel);
				map.put("telefones", tels);
				if (tel.getCsTipoFisico() == 'X')
					map.put("fax", "(" + tel.getCdArea() + ") " + tel.getNrTelefone());
				else
					map.put("fax", "-");
				
			}
			
			
			if (!jaAdd)
				retorno.add(map);
		}
		return retorno;
	}
	
	/**
	 * Verifica se o programaIes está associado a alguma coleta de dados.
	 * 
	 * @param idPies
	 * @return
	 */
	public boolean existePiesNaFoto(long idPies){
		
		StringBuilder sql = new StringBuilder(	
				" SELECT count(fotoIes.ID_ADD_FOTO_PROGRAMA_IES) " +
				" FROM PPG_COLETA.ADD_FOTO_PROGRAMA_IES fotoIes " +
				" WHERE fotoIes.ID_PROGRAMA_IES = :idPies ");
		
		Query q = getEntityManager().createNativeQuery(sql.toString());
		q.setParameter("idPies", idPies);		
		
		long resultado = ((BigDecimal)q.getSingleResult()).longValue();
		
		return resultado > 0;
	}
	
	/**
	 * Dada uma lista de ids de programas, retorna seus respectivos ProgramaInstituicaoEnsino
	 * @return
	 */
	public Map<Long, Long> findProgramasIesByProgramas(List<Long> idsProgramas){
		
		String sql = " SELECT prog.ID_PROGRAMA, progIes.ID_PROGRAMA_INSTITUICAO_ENSINO " + 
					 " FROM PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO progIes " +
					 " JOIN PPG_GESTAO.PROGRAMA_IES_PERIODO periodo on periodo.id_programa_ies_periodo = progIes.id_programa_ies_periodo " +
					 " JOIN PPG_GESTAO.PROGRAMA_PPG prog ON progIes.ID_PROGRAMA = prog.ID_PROGRAMA " +
					 " WHERE periodo.dh_fim IS NULL " +
					 " AND " + SQLUtil.gerarStringIn("prog.ID_PROGRAMA", idsProgramas);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();	
		
		Map<Long, Long> mapa = new HashMap<Long, Long>();
		
		for (Object[] obj : lista){
			
			if (!mapa.containsKey(((BigDecimal) obj[0]).longValue()))
				mapa.put(((BigDecimal) obj[0]).longValue(), ((BigDecimal) obj[1]).longValue()); 
			
		}
		
		return mapa;
	}
	
	/**
	 * Recupera a {@link InstituicaoEnsino} baseada no id do Programa
	 * 
	 * @param idPrograma
	 * @return
	 */
	public List<ProgramaInstituicaoEnsino> findInstituicoesRedeCoordenadorLocal(Long idPrograma){
		
		String sql =  	" select distinct pies.ID_PROGRAMA_INSTITUICAO_ENSINO, ies.id_instituicao_ensino , pessoa.nm_pessoa , ies.sg_instituicao_ensino , ies.cd_instituicao_capes, pais.nm_pais " +
						" from  ppg_gestao.programa_instituicao_ensino pies " +
						" JOIN PPG_GESTAO.PROGRAMA_IES_PERIODO periodo ON periodo.id_programa_ies_periodo = pies.id_programa_ies_periodo "+
	 					" inner join corporativo.instituicao_ensino ies on ies.id_instituicao_ensino = pies.id_instituicao_ensino " +
						" inner join corporativo.pessoa pessoa on ies.id_instituicao_ensino=pessoa.id_pessoa " +
						" inner join corporativo.pais pais on pessoa.id_pais=pais.id_pais " +
						" where (periodo.DH_FIM is null or periodo.DH_FIM > SYSDATE) " +
						" and ies.cs_situacao_instituicao = :ativa " +
						" and pessoa.tp_pessoa = :tipo " +					
						" and ( " +
						"	ies.cd_instituicao_capes is not null " +
						"	or pessoa.id_pais <> :paisBrasil " +
						" ) " +
						" and pies.IN_IES_PRINCIPAL != 1 ";
		
		if(idPrograma != null && idPrograma > 0 )
			sql += " and pies.ID_PROGRAMA = :idPrograma ";
		
		sql += " order by pessoa.nm_pessoa";
			
		Query q = getEntityManager().createNativeQuery(sql);
		
		
		q.setParameter("ativa", 'A');
		q.setParameter("tipo", Pessoa.TIPO_IES);
		q.setParameter("paisBrasil", Pais.PAIS_BRASIL);
		
		if(idPrograma != null && idPrograma > 0 )
			q.setParameter("idPrograma",idPrograma);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<ProgramaInstituicaoEnsino> programasIes = new ArrayList<ProgramaInstituicaoEnsino>();
		
		for(int i = 0; i < lista.size(); i++){
			
			ProgramaInstituicaoEnsino pies = new ProgramaInstituicaoEnsino();
			
			Object[] obj = (Object[]) lista.get(i);
			
			pies.setId(((BigDecimal)obj[0]).longValue());
			pies.getInstituicaoEnsino().setId(((BigDecimal)obj[1]).longValue());
			pies.getInstituicaoEnsino().setNmPessoa((String)obj[2]);
			pies.getInstituicaoEnsino().setSgInstituicaoEnsino((String)obj[3]);
			pies.getInstituicaoEnsino().setCdInstituicaoCapes((String)obj[4]);		
			
			programasIes.add(pies);			
			
		}
		
		return programasIes;
	}
	
	/**
	 * Recupera o {@link ProgramaInstituicaoEnsino} baseado no id do Programa
	 * 
	 * @param idPrograma
	 * @return
	 */
	public List<ProgramaInstituicaoEnsino> findInstituicoesPrograma(Long idPrograma){
		
		String sql =  	" select distinct pies.ID_PROGRAMA_INSTITUICAO_ENSINO, ies.id_instituicao_ensino , pessoa.nm_pessoa , ies.sg_instituicao_ensino , ies.cd_instituicao_capes, pais.nm_pais, pies.IN_IES_PRINCIPAL " +
						" from  ppg_gestao.programa_instituicao_ensino pies " +
						" JOIN PPG_GESTAO.PROGRAMA_IES_PERIODO periodo ON periodo.id_programa_ies_periodo = pies.id_programa_ies_periodo " +
						" inner join corporativo.instituicao_ensino ies on ies.id_instituicao_ensino = pies.id_instituicao_ensino " +
						" inner join corporativo.pessoa pessoa on ies.id_instituicao_ensino=pessoa.id_pessoa " +
						" inner join corporativo.pais pais on pessoa.id_pais=pais.id_pais "	+				
						" where periodo.dh_fim IS NULL " +
						" and ies.cs_situacao_instituicao = :ativa " +
						" and pessoa.tp_pessoa = :tipo " +				
						" and ( " +
						"	ies.cd_instituicao_capes is not null " +
						"	or pessoa.id_pais <> :paisBrasil " +
						" ) ";
		
		if(idPrograma != null && idPrograma > 0 )
			sql += " and pies.ID_PROGRAMA = :idPrograma ";
		
		sql += " order by pessoa.nm_pessoa";
			
		Query q = getEntityManager().createNativeQuery(sql);
		
		
		q.setParameter("ativa", 'A');
		q.setParameter("tipo", Pessoa.TIPO_IES);
		q.setParameter("paisBrasil", Pais.PAIS_BRASIL);
		
		if(idPrograma != null && idPrograma > 0 )
			q.setParameter("idPrograma",idPrograma);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<ProgramaInstituicaoEnsino> programasIes = new ArrayList<ProgramaInstituicaoEnsino>();
		
		for(int i = 0; i < lista.size(); i++){
			
			ProgramaInstituicaoEnsino pies = new ProgramaInstituicaoEnsino();
			
			Object[] obj = (Object[]) lista.get(i);
			
			pies.setId(((BigDecimal)obj[0]).longValue());			
			pies.getInstituicaoEnsino().setId(((BigDecimal)obj[1]).longValue());
			pies.getInstituicaoEnsino().setNmPessoa((String)obj[2]);
			pies.getInstituicaoEnsino().setSgInstituicaoEnsino((String)obj[3]);
			pies.getInstituicaoEnsino().setCdInstituicaoCapes((String)obj[4]);
			pies.setPrincipal(((BigDecimal)obj[6]).longValue() == 1  ? true : false);
			
			programasIes.add(pies);			
			
		}
		
		return programasIes;
	}
	
	/**
	 * Lista as {@link InstituicaoEnsino} de forma projetada baseada no programa
	 * 
	 * @param idPrograma
	 * @param iesPrincipal
	 * @return
	 */
	public List<InstituicaoEnsino> findProjetadoByPrograma(long idPrograma, Long idIes, Boolean iesPrincipal){
		
		String hql = " SELECT DISTINCT ie.id, ie.nmPessoa, ie.sgInstituicaoEnsino " +
					 " FROM ProgramaInstituicaoEnsino pie " +
					 " JOIN pie.instituicaoEnsino ie " +
					 " WHERE pie.programa.id = :idPrograma " +
					 " AND pie.periodoAtual.dataExclusao IS NULL ";
		
		if(!ValidatorUtil.isEmpty(iesPrincipal))
			hql+=" AND pie.principal = :iesPrincipal ";
		
		if(!ValidatorUtil.isEmpty(idIes))
			hql+=" AND ie.id = :idIes ";

        hql+=" ORDER BY ie.nmPessoa ";
		
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPrograma", idPrograma);
		
		if(!ValidatorUtil.isEmpty(idIes))
			q.setParameter("idIes", idIes);
		
		if(!ValidatorUtil.isEmpty(iesPrincipal))
			q.setParameter("iesPrincipal", iesPrincipal);
		
		List<InstituicaoEnsino> listaIes = new ArrayList<InstituicaoEnsino>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			InstituicaoEnsino ies = new InstituicaoEnsino();
			
			ies.setId((Long)obj[i++]);
			ies.setNmPessoa((String)obj[i++]);
			ies.setSgInstituicaoEnsino((String)obj[i++]);
			
			listaIes.add(ies);
		}
		
		return listaIes;
	}
	
	/**
	 * Recupera a {@link InstituicaoEnsino} Principal baseada no id do Programa
	 * 
	 * @param idPrograma
	 * @return
	 */
	public ProgramaInstituicaoEnsino findPrincipalProjetadoByPrograma(long idPrograma){		
		String hql = " SELECT pies.id, " +
					 " programa.id, programa.nome, programa.codigo, " +
					 " ies.id, ies.nmPessoa, ies.sgInstituicaoEnsino " +
					 
					 " FROM ProgramaInstituicaoEnsino pies " +
					 " JOIN pies.instituicaoEnsino ies " +
					 " JOIN pies.programa programa " +
		
					 " WHERE programa.id = :idPrograma " +
					 " AND pies.periodoAtual.dataExclusao IS NULL " +
					 " AND pies.principal = :iesPrincipal ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPrograma", idPrograma);		
		q.setParameter("iesPrincipal", Boolean.TRUE);	
		q.setMaxResults(1);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			ProgramaInstituicaoEnsino pies = new ProgramaInstituicaoEnsino();
			
			pies.setId(parseLong(obj[i++]));
			pies.setPrograma(new Programa(parseLong(obj[i++])));
			pies.getPrograma().setNome(parseString(obj[i++]));
			pies.getPrograma().setCodigo(parseString(obj[i++]));
			pies.setInstituicaoEnsino(new InstituicaoEnsino(parseLong(obj[i++])));
			pies.getInstituicaoEnsino().setNmPessoa(parseString(obj[i++]));
			pies.getInstituicaoEnsino().setSgInstituicaoEnsino(parseString(obj[i++]));
			
			return pies;
		}
		
		return null;
	}
	
	/**
	 * Retorna um map relacionando o programa com nome e sigla da {@link InstituicaoEnsino} 
	 * principal ao qual ele pertence
	 * 
	 * @param idsPrograma
	 * @return
	 */
	public HashMap<Integer, ProgramaIesCategoriaDocente> findPrincipalByProgramas(List<Long> idsPrograma, Long idPessoa){
		/*String hql = " SELECT DISTINCT pie.programa.id, ie.id, ie.nmPessoa, ie.sgInstituicaoEnsino " +
					 " FROM ProgramaInstituicaoEnsino pie " +
					 " JOIN pie.instituicaoEnsino ie " +
					 " WHERE " + SQLUtil.gerarStringIn("pie.programa.id", idsPrograma) +
					 " AND pie.periodoAtual.dataExclusao IS NULL " +
					 " AND pie.principal = :iesPrincipal ";*/
		String sql = " select distinct docente.ID_PROGRAMA, " +
				"                ies.id_instituicao_ensino, " +
				"                p.nm_pessoa, " +
				"                ies.sg_instituicao_ensino, " +
				"                categoria_docente.NM_CATEGORIA_DOCENTE " +
				" from ppg_gestao.programa_instituicao_ensino pies " +
				"        inner JOIN  PPG_ONLINE.DOCENTE docente on docente.ID_PROGRAMA = pies.ID_PROGRAMA " +
				"        JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relDo ON relDo.ID_RELACIONAMENTO = docente.ID_RELACIONAMENTO " + 
				"        JOIN CORPORATIVO.PAPEL_PESSOA ppDo ON ppDo.ID_PAPEL_PESSOA = relDo.ID_SUB_PAPEL " +
				"        JOIN CORPORATIVO.PESSOA peDo ON peDo.ID_PESSOA = ppDo.ID_PESSOA " +				
				"        JOIN ppg_online.docente_ies doIes on doIes.ID_DOCENTE_IES = docente.ID_DOCENTE_IES " +
				"        JOIN ppg_online.docente_categoria docente_categoria ON docente_categoria.id_docente = docente.id_docente " +
				"        JOIN ppg_online.categoria_docente categoria_docente ON categoria_docente.id_categoria_docente = docente_categoria.id_categoria_docente " +
				"        inner join corporativo.instituicao_ensino ies on doIes.id_instituicao_ensino = ies.id_instituicao_ensino " +
				"        inner join corporativo.pessoa_juridica pj on ies.id_instituicao_ensino = pj.id_pessoa_juridica " +
				"        inner join corporativo.pessoa p on ies.id_instituicao_ensino = p.id_pessoa " +
			    "        inner join ppg_gestao.programa_ies_periodo piesPeriodo ON pies.id_programa_ies_periodo = piesPeriodo.id_programa_ies_periodo " +
				" WHERE " + SQLUtil.gerarStringIn("docente.ID_PROGRAMA", idsPrograma) +
				"  AND peDo.ID_PESSOA = :idPessoa " +
				//"  and (pies.ID_PROGRAMA in (2085, 2085)) " +
				"  and piesPeriodo.dh_fim is null " +
				"  AND (docente_categoria.DT_FIM IS NULL OR docente_categoria.DT_FIM > :dataAtual) " +
				"  and pies.IN_IES_PRINCIPAL = :iesPrincipal" ;
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("iesPrincipal", true);	
		q.setParameter("dataAtual", new Date());
		
		HashMap<Long, String> mapProgramaIes = new HashMap<Long, String>();
		HashMap<Integer, ProgramaIesCategoriaDocente> mapProgramaIesCategoria = new HashMap<Integer, ProgramaIesCategoriaDocente>();


		int count = 0;
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){

			int i = 0;
			String strCategoriaDocente = "";
			ProgramaIesCategoriaDocente programaIesCategoriaDocente = new ProgramaIesCategoriaDocente();
			
			Long idPrograma = Long.parseLong(obj[i++].toString());
			
			InstituicaoEnsino ies = new InstituicaoEnsino();
			ies.setId(Long.parseLong(obj[i++].toString()));
			ies.setNmPessoa((String) obj[i++]);
			ies.setSgInstituicaoEnsino((String) obj[i++]);
			strCategoriaDocente = (String) obj[i++];

			programaIesCategoriaDocente.setIdPrograma(idPrograma);
			programaIesCategoriaDocente.setSiglaIes(ies.getNomeSigla());
			programaIesCategoriaDocente.setNomeIes(ies.getNmPessoa());
			programaIesCategoriaDocente.setCategoriaDocente(strCategoriaDocente);

			mapProgramaIesCategoria.put(count++, programaIesCategoriaDocente);
			
			mapProgramaIes.put(idPrograma, ies.getNomeSigla());
		}

		return mapProgramaIesCategoria;
	}
	
	/**
	 * Retorna um map relacionando o programa com a instituicao principal
	 * principal ao qual ele pertence
	 * 
	 * @param idsPrograma
	 * @return
	 */
	public HashMap<Long, InstituicaoEnsino> findIesPrincipalByProgramas(List<Long> idsPrograma){		
		String hql = " SELECT DISTINCT pie.programa.id, ie.id, ie.nmPessoa, ie.sgInstituicaoEnsino " +
					 " FROM ProgramaInstituicaoEnsino pie " +
					 " JOIN pie.instituicaoEnsino ie " +
					 " WHERE " + SQLUtil.gerarStringIn("pie.programa.id", idsPrograma) +
					 " AND pie.periodoAtual.dataExclusao IS NULL " +
					 " AND pie.principal = :iesPrincipal ";		
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("iesPrincipal", true);	
		
		HashMap<Long, InstituicaoEnsino> mapProgramaIes = new HashMap<Long, InstituicaoEnsino>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			Long idPrograma = (Long) obj[i++];
			
			InstituicaoEnsino ies = new InstituicaoEnsino();
			ies.setId((Long) obj[i++]);
			ies.setNmPessoa((String) obj[i++]);
			ies.setSgInstituicaoEnsino((String) obj[i++]);
			
			mapProgramaIes.put(idPrograma, ies);
		}

		return mapProgramaIes;
	}

	/**
	 * Método responsável por recuperar os {@link ProgramaInstituicaoEnsino} de 
	 * acordo com o id do Coordenador e o id da Instituição de Ensino
	 * 
	 * @param idCoordenador
	 * @param idIes
	 * @return
	 */
	public ProgramaInstituicaoEnsino findByCoordenadorIes(long idCoordenador, long idIes){
		String sql = "SELECT coordenador.dt_inicio_vigencia, coordenador.dt_fim_vigencia, " +
				"pIes.id_programa_instituicao_ensino, " +
				"programa.id_programa, programa.nm_programa, programa.cd_programa_ppg, " +
				"ies.id_instituicao_ensino, pessoaIes.nm_pessoa, ies.sg_instituicao_ensino, " +
				"ies.cd_instituicao_ensino " +
				"FROM corporativo.relacionamento_programa_ies coordenador " +
				"JOIN ppg_gestao.programa_ppg programa " +
				"	ON coordenador.id_programa_snpg = programa.id_programa " +
				"JOIN ppg_gestao.programa_instituicao_ensino pIes " +
				"	ON programa.id_programa = pIes.id_programa " +
				"JOIN corporativo.instituicao_ensino ies " +
				"	ON pIes.ID_INSTITUICAO_ENSINO = ies.id_instituicao_ensino " +
				"JOIN corporativo.pessoa pessoaIes " +
				"	ON ies.ID_INSTITUICAO_ENSINO = pessoaIes.id_pessoa " +
				"WHERE ies.id_instituicao_ensino =  :idIes " +
				" AND coordenador.id_relacionamento_programa_ies = :idCoordenador " +
				"ORDER BY programa.nm_programa";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idCoordenador", idCoordenador);
		q.setParameter("idIes", idIes);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		ProgramaInstituicaoEnsino pIes = new ProgramaInstituicaoEnsino();
		
		for (int i = 0; i < lista.size(); i++) {
			
			pIes.setPrograma(new Programa());
			pIes.setInstituicaoEnsino(new InstituicaoEnsino());
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			Date dataAtual = new Date();
			Date inicioVigencia = ((Date)obj[j++]);
			Date fimVigencia = ((Date)obj[j++]);
			
			if(CalendarUtil.isContidoPeriodo(dataAtual, inicioVigencia, fimVigencia == null ? dataAtual : fimVigencia )){
				pIes.setId(((BigDecimal)obj[j++]).longValue());
				pIes.getPrograma().setId(((BigDecimal)obj[j++]).longValue());
				pIes.getPrograma().setNome((String)obj[j++]);
				pIes.getPrograma().setCodigo((String)obj[j++]);
				pIes.getInstituicaoEnsino().setId(((BigDecimal)obj[j++]).longValue());
				pIes.getInstituicaoEnsino().setNmPessoa((String)obj[j++]);
				pIes.getInstituicaoEnsino().setSgInstituicaoEnsino((String)obj[j++]);
				pIes.getInstituicaoEnsino().setCdInstituicaoEnsino((String)obj[j++]);
				
				
			}
		}
		
		return pIes;
		
	}
	
	public List<ProgramaInstituicaoEnsinoAdapter> findAdapterByPessoaCoordenador(long idPessoa){
		List<ProgramaInstituicaoEnsino> lista = findByPessoaCoordenador(idPessoa);
		List<ProgramaInstituicaoEnsinoAdapter> listaAdapter = new ArrayList<>();
		for(ProgramaInstituicaoEnsino pies : lista){
			listaAdapter.add(pies);
		}
		return listaAdapter;
	}
	
	/**
	 * Responsável por recuperar os {@link ProgramaInstituicaoEnsino} que o 
	 * coordenador é responsável
	 * 
	 * @param idPessoa
	 * @return
	 */
	public List<ProgramaInstituicaoEnsino> findByPessoaCoordenador(long idPessoa){
		String sql = "SELECT coordenador.dt_inicio_vigencia, coordenador.dt_fim_vigencia, " +
				"pIes.id_programa_instituicao_ensino, " +
				"programa.id_programa, programa.nm_programa, programa.cd_programa_ppg, " +
				"pIes.IN_IES_PRINCIPAL, " +
				"ies.id_instituicao_ensino, pessoaIes.nm_pessoa, ies.sg_instituicao_ensino, " +
				"ies.cd_instituicao_ensino " +
				
				"FROM corporativo.relacionamento_programa_ies coordenador " +
				"JOIN corporativo.relacionamento_pessoa relPessoa " +
				"	ON coordenador.id_relacionamento = relPessoa.id_relacionamento " +
				"JOIN corporativo.papel_pessoa papelPessoa " +
				"	ON relPessoa.id_sub_papel = papelPessoa.id_papel_pessoa " +
				"JOIN corporativo.papel_pessoa papelIes " +
				"	ON relPessoa.id_super_papel = papelIes.id_papel_pessoa " +
				"JOIN corporativo.pessoa pessoaIes " +
				"	ON papelIes.id_pessoa = pessoaIes.id_pessoa " +
				"JOIN corporativo.instituicao_ensino ies " +
				"	ON pessoaIes.id_pessoa = ies.id_instituicao_ensino " +
				"JOIN ppg_gestao.programa_ppg programa " +
				"	ON coordenador.id_programa_snpg = programa.id_programa " +
				"JOIN ppg_gestao.programa_instituicao_ensino pIes " +
				"	ON programa.id_programa = pIes.id_programa " +
				"WHERE  " +
				" pIes.id_instituicao_ensino = ies.id_instituicao_ensino " +
				"AND papelPessoa.id_pessoa = :idPessoa " +
				"AND (coordenador.dt_fim_vigencia >= :hoje or coordenador.dt_fim_vigencia IS NULL) " +
				"ORDER BY programa.nm_programa";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("hoje", new Date());
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<ProgramaInstituicaoEnsino> programas = new ArrayList<ProgramaInstituicaoEnsino>();
		
		for (Object[] obj : lista) {
			ProgramaInstituicaoEnsino pIes = new ProgramaInstituicaoEnsino();
			pIes.setPrograma(new Programa());
			pIes.setInstituicaoEnsino(new InstituicaoEnsino());
			
			int j = 0;
			
			Date dataAtual = new Date();
			Date inicioVigencia = ((Date)obj[j++]);
			Date fimVigencia = ((Date)obj[j++]);
			
			if(CalendarUtil.isContidoPeriodo(dataAtual, inicioVigencia, fimVigencia == null ? dataAtual : fimVigencia )){
				pIes.setId(((BigDecimal)obj[j++]).longValue());
				pIes.getPrograma().setId(((BigDecimal)obj[j++]).longValue());
				pIes.getPrograma().setNome((String)obj[j++]);
				pIes.getPrograma().setCodigo((String)obj[j++]);
				pIes.setPrincipal(parseLong(obj[j++])==1);
				pIes.getInstituicaoEnsino().setId(((BigDecimal)obj[j++]).longValue());
				pIes.getInstituicaoEnsino().setNmPessoa((String)obj[j++]);
				pIes.getInstituicaoEnsino().setSgInstituicaoEnsino((String)obj[j++]);
				pIes.getInstituicaoEnsino().setCdInstituicaoEnsino((String)obj[j++]);
				
				if(!programas.contains(pIes))
					programas.add(pIes);
			}
		}
		
		return programas;
	}
	
	/**
	 * 
	 * @return
	 */
	public List<ProgramaInstituicaoEnsino> findAllProjetado(){
		String sql = "SELECT pIes.ID_PROGRAMA_INSTITUICAO_ENSINO, " +
				"pIes.ID_INSTITUICAO_ENSINO, pIes.ID_PROGRAMA " +
				"FROM PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pIes " +
				" JOIN PPG_GESTAO.PROGRAMA_IES_PERIODO periodo ON periodo.id_programa_ies_periodo = pIes.id_programa_ies_periodo " +
				"JOIN PPG_GESTAO.PROGRAMA_PPG p " +
				"  ON pIes.ID_PROGRAMA = p.ID_PROGRAMA " +
				"JOIN PPG_GESTAO.PROGRAMA_SITUACAO situacao " +
				"  ON situacao.ID_PROGRAMA_SITUACAO = p.ID_PROGRAMA_SITUACAO_ATUAL " +
				"WHERE periodo.dh_inicio <= sysdate and (periodo.DH_FIM IS NULL or periodo.dh_fim > sysdate) " +
				"AND situacao.ID_TP_SITUACAO_PROGRAMA NOT IN (:cadastroAndamento, :desativado) " +
				"ORDER BY pIes.ID_INSTITUICAO_ENSINO, pIes.ID_PROGRAMA";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("cadastroAndamento", TipoSituacao.CADASTRO_EM_ANDAMENTO);
		q.setParameter("desativado", TipoSituacao.DESATIVADO);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<ProgramaInstituicaoEnsino> programasIes = new ArrayList<ProgramaInstituicaoEnsino>();
		
		for(Object[] obj : lista){
			int i = 0;
			
			ProgramaInstituicaoEnsino pies = new ProgramaInstituicaoEnsino();
			pies.setPrograma(new Programa());
			pies.setInstituicaoEnsino(new InstituicaoEnsino());
			
			pies.setId(parseLong(obj[i++]));
			pies.getInstituicaoEnsino().setId(parseLong(obj[i++]));
			pies.getPrograma().setId(parseLong(obj[i++]));
			
			programasIes.add(pies);
		}
		
		return programasIes;
	}
	
	public Map<Curso,ProgramaInstituicaoEnsino> findByCursos(List<Long> idCursos){
		
		String sql = " SELECT pIes.ID_PROGRAMA_INSTITUICAO_ENSINO," +
					 "		  ppg.ID_PROGRAMA," +
					 "		  ppg.NM_PROGRAMA," +
					 "		  ppg.CD_PROGRAMA_PPG," +
					 "		  ies.ID_INSTITUICAO_ENSINO," +
					 "		  ies.SG_INSTITUICAO_ENSINO," +
					 "		  pessoaIes.NM_PESSOA," +
					 "		  curso.ID_CURSO," +
					 "		  curso.NM_CURSO," +
					 "		  curso.CD_CURSO_SNPG," +
					 "		  grau.ID_GRAU_ACADEMICO," +
					 "		  grau.NM_GRAU_ACADEMICO" +
					 " FROM PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pIes " +
					 "	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = pIes.ID_INSTITUICAO_ENSINO" +
					 "	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO" +
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG ppg ON ppg.ID_PROGRAMA = pIes.ID_PROGRAMA" +
					 "	JOIN CURSO.CURSO_PPG curso ON curso.ID_PROGRAMA = ppg.ID_PROGRAMA" +
					 "	JOIN CORPORATIVO.GRAU_ACADEMICO grau ON grau.ID_GRAU_ACADEMICO = curso.ID_GRAU_ACADEMICO" +
					 " WHERE pIes.IN_IES_PRINCIPAL = :principal " +
					 "	AND "+SQLUtil.gerarStringIn("curso.ID_CURSO", idCursos);
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("principal", Boolean.TRUE);
		
		Map<Curso,ProgramaInstituicaoEnsino> result = new HashMap<>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			int i = 0;
			
			ProgramaInstituicaoEnsino pIes = new ProgramaInstituicaoEnsino(parseLong(obj[i++]));
			pIes.setPrograma(new Programa(parseLong(obj[i++])));
			pIes.getPrograma().setNome(parseString(obj[i++]));
			pIes.getPrograma().setCodigo(parseString(obj[i++]));
			pIes.setInstituicaoEnsino(new InstituicaoEnsino(parseLong(obj[i++])));
			pIes.getInstituicaoEnsino().setSgInstituicaoEnsino(parseString(obj[i++]));
			pIes.getInstituicaoEnsino().setNmPessoa(parseString(obj[i++]));
			
			Curso c = new Curso(parseLong(obj[i++]));
			c.setNome(parseString(obj[i++]));
			c.setCodigo(parseString(obj[i++]));
			c.setGrauAcademico(new GrauAcademico(parseLong(obj[i++]), parseString(obj[i++])));
			
			result.put(c, pIes);
		}
		
		return result;
	}
	
	public List<ProgramaInstituicaoEnsino> findByProgramaPublico(long idPrograma){
		
		String sql = 	" SELECT pies.ID_PROGRAMA_INSTITUICAO_ENSINO, pies.IN_IES_PRINCIPAL, " +
						" periodo.id_programa_ies_periodo, periodo.dh_inicio, periodo.dh_fim, " +
						" pies.nr_latitude, pies.nr_longitude, " +
						" ies.id_instituicao_ensino, " +
						" pessoa_ies.nm_pessoa, ENDERECO_FISICO.nr_cep, " +
						" ENDERECO_FISICO.ds_logradouro, ENDERECO_FISICO.ds_numero_endereco, " +
						" ENDERECO_FISICO.ds_complemento, ENDERECO_FISICO.nm_bairro, " +
						" municipio.nm_municipio, uf.sg_uf, " +
						" ENDERECO_URL.ds_url, email.ds_correio_eletronico, " +
						" pies_telefone.ID_PROGRAMA_IES_TELEFONE, telefone.cd_area, telefone.nr_telefone, " +
						" telefone.ds_ramal, telefone.cs_tipo_fisico, finalidade_telefone.id_finalidade_endereco " +
						
						//Programa e Instituição de Ensino
						" FROM ppg_gestao.programa_instituicao_ensino pies " +
						" JOIN ppg_gestao.programa_ies_periodo periodo on periodo.id_programa_ies_periodo = pies.id_programa_ies_periodo " +
						" JOIN ppg_gestao.programa_ppg programa ON pies.id_programa = programa.id_programa " +
						" JOIN corporativo.instituicao_ensino ies ON pies.id_instituicao_ensino = ies.id_instituicao_ensino " +
						" JOIN corporativo.pessoa pessoa_ies ON pessoa_ies.id_pessoa = ies.id_instituicao_ensino " +
						
						//Telefone e Correio Eletronico
						" LEFT JOIN ppg_gestao.PROG_INSTITUICAO_ENSINO_TEL pies_telefone ON pies_telefone.ID_PROGRAMA_INSTITUICAO_ENSINO = pies.ID_PROGRAMA_INSTITUICAO_ENSINO " +
						" LEFT JOIN corporativo.telefone telefone ON telefone.id_telefone = pies_telefone.id_telefone " +
						" LEFT JOIN corporativo.tipo_finalidade_endereco finalidade_telefone ON finalidade_telefone.id_finalidade_endereco = telefone.id_finalidade_endereco " +
						" LEFT JOIN corporativo.correio_eletronico email ON email.id_correio_eletronico = pies.id_correio_eletronico " +
						
						//Endereço e URL
						" LEFT JOIN corporativo.ENDERECO_URL ENDERECO_URL ON ENDERECO_URL.id_ENDERECO_URL = pies.id_ENDERECO_URL " +
						" LEFT JOIN corporativo.ENDERECO_FISICO ENDERECO_FISICO ON ENDERECO_FISICO.ID_PESSOA = ies.id_instituicao_ensino " +
						" LEFT JOIN corporativo.municipio municipio ON municipio.id_municipio = endereco_fisico.id_municipio " +
						" LEFT JOIN corporativo.uf uf ON uf.id_uf = municipio.id_uf " +
						
						" WHERE programa.id_programa = :idPrograma " +
						" AND (periodo.DH_FIM IS NULL OR periodo.dh_fim > sysdate)" +
						" AND ENDERECO_FISICO.in_principal_finalidade = 'S' " +
						" AND ENDERECO_FISICO.id_finalidade_endereco = " + TipoFinalidadeEndereco.CONTATO;

		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		
		List<ProgramaInstituicaoEnsino> listaPies = new ArrayList<ProgramaInstituicaoEnsino>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			ProgramaInstituicaoEnsino pies = new ProgramaInstituicaoEnsino();
			pies.setEnderecoURL(new EnderecoURL());
			pies.setEnderecoFisico(new EnderecoFisico());
			pies.setCorreioEletronico(new CorreioEletronico());
			pies.getEnderecoFisico().setMunicipio(new Municipio());
			pies.getEnderecoFisico().getMunicipio().setUf(new Uf());
			
			pies.setId(((BigDecimal)obj[i++]).longValue());
			pies.setPrincipal(parseBoolean(obj[i++]));

			ProgramaIesPeriodo periodo = new ProgramaIesPeriodo();
			periodo.setId(parseLong(obj[i++]));
			periodo.setProgramaInstituicaoEnsino(pies);
			periodo.setDataInclusao((Date)obj[i++]);
			Object dataExclusao = obj[i++];  
			periodo.setDataExclusao(dataExclusao != null?(Date)dataExclusao: null);

			pies.setPeriodoAtual(periodo);
			
			Object latitude = obj[i++];
			Object longitude = obj[i++];
			
			if(latitude!=null)
				pies.setNrLatitude(((BigDecimal)latitude).doubleValue());
			
			if(longitude!=null)
				pies.setNrLongitude(((BigDecimal)longitude).doubleValue());
			
			pies.getInstituicaoEnsino().setId(((BigDecimal)obj[i++]).longValue());
			pies.getInstituicaoEnsino().setNmPessoa((String)obj[i++]);
			
			pies.getEnderecoFisico().setNrCep((String)obj[i++]);
			pies.getEnderecoFisico().setDsLogradouro((String)obj[i++]);
			pies.getEnderecoFisico().setDsNumeroEndereco((String)obj[i++]);
			pies.getEnderecoFisico().setDsComplemento((String)obj[i++]);
			pies.getEnderecoFisico().setNmBairro((String)obj[i++]);
			pies.getEnderecoFisico().getMunicipio().setNmMunicipio((String)obj[i++]);
			pies.getEnderecoFisico().getMunicipio().getUf().setSgUf((String)obj[i++]);
			
			pies.getEnderecoURL().setDsUrl((String)obj[i++]);
			pies.getCorreioEletronico().setDsCorreioEletronico((String)obj[i++]);
			
			ProgramaInstituicaoEnsinoTelefone piesTelefone = new ProgramaInstituicaoEnsinoTelefone();
			if (obj[i] != null){
				piesTelefone.setId(((BigDecimal)obj[i++]).longValue());
				piesTelefone.setTelefone(new Telefone());
				piesTelefone.getTelefone().setCdArea((String)obj[i++]);
				piesTelefone.getTelefone().setNrTelefone((String)obj[i++]);
				piesTelefone.getTelefone().setDsRamal((String)obj[i++]);
				piesTelefone.getTelefone().setCsTipoFisico(((Character)obj[i++]));
				piesTelefone.setTipoFinalidadeEndereco(new TipoFinalidadeEndereco(((BigDecimal)obj[i++]).longValue()));
			} else
				i += 5;
			
			
			if(!listaPies.contains(pies)){
				pies.setProgramaInstituicaoEnsinoTelefone(new ArrayList<ProgramaInstituicaoEnsinoTelefone>());
				listaPies.add(pies);
			}
			
			int indexPies =  listaPies.indexOf(pies);
			
			if(piesTelefone.getId() > 0){
				if(piesTelefone.getTelefone().getCsTipoFisico() == Telefone.CS_TIPO_FAX)
					listaPies.get(indexPies).setFax(piesTelefone);
				else if(!listaPies.get(indexPies).getProgramaInstituicaoEnsinoTelefone().contains(piesTelefone))
					listaPies.get(indexPies).getProgramaInstituicaoEnsinoTelefone().add(piesTelefone);
			}
		}
		
		return listaPies;
	}

	/**
	 * Método respondável por buscar os {@link ProgramaInstituicaoEnsino}
	 * @param periodo
	 * @param paginacao
	 * @return
	 */
	public List<ProgramaInstituicaoEnsino> findBySuspensaoTemporaria(Integer grauAcademico, PaginacaoListagem paginacao ) {
		Integer periodo;

		if(grauAcademico == 30)
			periodo = 2*365;
		else periodo = 4*365;

		String select = 	" SELECT DISTINCT sit.DT_SITUACAO_PROGRAMA, pIes.ID_PROGRAMA_INSTITUICAO_ENSINO, " +
				" pessoa.nm_pessoa, ies.id_instituicao_ensino, ies.sg_instituicao_ensino, " +
				" p.CD_PROGRAMA_PPG, p.NM_PROGRAMA, p.id_programa, " +
				" areaAv.nm_area_avaliacao, area.nm_area_conhecimento, " +
				" sit.id_programa_situacao, tipoSit.ID_TP_SITUACAO_CURSO_PROGRAMA, tipoSit.NM_TIPO_SITUACAO, " +
				" progModalidade.ID_PROGRAMA_MODALIDADE, progModalidade.NM_PROGRAMA_MODALIDADE, p.IN_PROGRAMA_FORMACAO ";

		//Programa, Situação e Modalidade
		String sql = 	" FROM ppg_gestao.programa_instituicao_ensino  pIes "+
				" JOIN ppg_gestao.programa_ies_periodo periodo on periodo.id_programa_ies_periodo = pIes.id_programa_ies_periodo " +
				" JOIN ppg_gestao.programa_ppg  p on p.id_programa = pIes.id_programa " +
				" JOIN ppg_gestao.PROGRAMA_SITUACAO sit on sit.ID_PROGRAMA_SITUACAO =  p.ID_PROGRAMA_SITUACAO_ATUAL "+
				" JOIN ppg_gestao.TP_SITUACAO_CURSO_PROGRAMA  tipoSit on tiposit.id_tp_situacao_curso_programa = sit.ID_TP_SITUACAO_PROGRAMA " +
				" JOIN PPG_GESTAO.programa_modalidade progModalidade on progModalidade.ID_PROGRAMA_MODALIDADE = p.id_programa_modalidade " +

				//Endereço
				" JOIN corporativo.endereco_fisico endereco ON endereco.id_endereco_fisico = pies.id_endereco_fisico " +
				" JOIN corporativo.municipio municipio ON municipio.id_municipio = endereco.id_municipio " +
				" JOIN corporativo.uf uf ON uf.id_uf = municipio.id_uf " +

				//Areas Conhecimento/Avaliação
				" JOIN corporativo.area_conhecimento area on area.id_area_conhecimento = p.id_area_conhecimento_atual "+
				" JOIN corporativo.area_avaliacao areaAv on areaav.id_area_avaliacao = area.id_area_avaliacao "+

				//Instituicao Ensino
				" JOIN corporativo.instituicao_ensino  ies on ies.id_instituicao_ensino = pIes.id_instituicao_ensino "+
				" JOIN CORPORATIVO.pessoa pessoa on pessoa.id_pessoa = ies.id_instituicao_ensino " +

				//Grau Acadêmico
				" JOIN CURSO.CURSO_PPG curso on curso.ID_PROGRAMA = p.ID_PROGRAMA " +
				" JOIN CORPORATIVO.GRAU_ACADEMICO grau on curso.ID_GRAU_ACADEMICO = grau.ID_GRAU_ACADEMICO ";

		String where =	" WHERE (periodo.DH_FIM IS NULL OR periodo.dh_fim > sysdate) " +
				" AND tipoSit.ID_TP_SITUACAO_CURSO_PROGRAMA <>  " + TipoSituacao.CADASTRO_EM_ANDAMENTO  +
				" AND tipoSit.ID_TP_SITUACAO_CURSO_PROGRAMA = 7 " +
				" AND progModalidade.ID_PROGRAMA_MODALIDADE = 2 " +
				" AND TRUNC(p.DT_OPERACAO +:periodo) = trunc(SYSDATE) " +
				" AND grau.id_grau_academico = :grauAcademico " ;


		String order = " ORDER BY p.NM_PROGRAMA, p.ID_PROGRAMA ";

		Query q = getEntityManager().createNativeQuery(select+sql+where+order);


		q.setParameter("periodo", periodo);
		q.setParameter("grauAcademico", grauAcademico);


		if(paginacao != null){

			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT pIes.ID_PROGRAMA_INSTITUICAO_ENSINO) " + sql+where);

			count.setParameter("periodo", periodo);
			count.setParameter("grauAcademico", grauAcademico);



			Long quant = ((BigDecimal) count.getSingleResult()).longValue();
			paginacao.setTotalRegistros(Integer.parseInt(""+quant));

			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}

		List<ProgramaInstituicaoEnsino> programasIes = new ArrayList<ProgramaInstituicaoEnsino>();

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista) {

			ProgramaInstituicaoEnsino pIes = new ProgramaInstituicaoEnsino();
			pIes.setInstituicaoEnsino(new InstituicaoEnsino());
			pIes.setPrograma(new Programa());
			pIes.getPrograma().setAreaConhecimento(new AreaConhecimento());
			pIes.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());
			pIes.getPrograma().setSituacaoPrograma(new SituacaoPrograma());
			pIes.getPrograma().getSituacaoPrograma().setTipoSituacao(new TipoSituacao());
			pIes.getPrograma().setModalidade(new ProgramaModalidade());

			int j = 0;

			pIes.getPrograma().getSituacaoPrograma().setDataAlteracaoSituacao((Date)obj[j++]);
			pIes.setId(((BigDecimal) obj[j++]).longValue());
			pIes.getInstituicaoEnsino().setNmPessoa((String) obj[j++]);
			pIes.getInstituicaoEnsino().setId(parseLong(obj[j++]));
			pIes.getInstituicaoEnsino().setSgInstituicaoEnsino((String) obj[j++]);
			pIes.getPrograma().setCodigo((String) obj[j++]);
			pIes.getPrograma().setNome((String) obj[j++]);
			pIes.getPrograma().setId(((BigDecimal) obj[j++]).longValue());
			pIes.getPrograma().getAreaConhecimento().getAreaAvaliacao().setNome((String) obj[j++]);
			pIes.getPrograma().getAreaConhecimento().setNome((String) obj[j++]);
			pIes.getPrograma().getSituacaoPrograma().setId(((BigDecimal) obj[j++]).longValue());
			pIes.getPrograma().getSituacaoPrograma().getTipoSituacao().setId(parseLong(obj[j++]));
			pIes.getPrograma().getSituacaoPrograma().getTipoSituacao().setDenominacao((String) obj[j++]);
			pIes.getPrograma().getModalidade().setId(((BigDecimal) obj[j++]).longValue());
			pIes.getPrograma().getModalidade().setNome((String) obj[j++]);
			pIes.getPrograma().setProgramaFormacao(parseBoolean(obj[j++]));

			programasIes.add(pIes);
		}

		return programasIes;
	}

	/**
	 * Verifica se o programaIes está com suspensão temporária.
	 *
	 * @param idPies
	 * @param codigo
	 * @return
	 */
	public boolean existeSuspensaoTemporaria(long idPies, long codigo){

		StringBuilder sql = new StringBuilder(
				" select count(*)\n" +
						"FROM ppg_gestao.programa_instituicao_ensino pIes\n" +
						"         JOIN ppg_gestao.programa_ies_periodo periodo on periodo.id_programa_ies_periodo = pIes.id_programa_ies_periodo\n" +
						"         JOIN ppg_gestao.programa_ppg p on p.id_programa = pIes.id_programa\n" +
						"         JOIN ppg_gestao.PROGRAMA_SITUACAO sit on sit.ID_PROGRAMA_SITUACAO = p.ID_PROGRAMA_SITUACAO_ATUAL\n" +
						"         JOIN ppg_gestao.TP_SITUACAO_CURSO_PROGRAMA tipoSit\n" +
						"              on tiposit.id_tp_situacao_curso_programa = sit.ID_TP_SITUACAO_PROGRAMA\n" +
						"         JOIN PPG_GESTAO.programa_modalidade progModalidade\n" +
						"              on progModalidade.ID_PROGRAMA_MODALIDADE = p.id_programa_modalidade\n" +
						"         JOIN corporativo.endereco_fisico endereco ON endereco.id_endereco_fisico = pies.id_endereco_fisico\n" +
						"         JOIN corporativo.municipio municipio ON municipio.id_municipio = endereco.id_municipio\n" +
						"         JOIN corporativo.uf uf ON uf.id_uf = municipio.id_uf\n" +
						"         JOIN corporativo.area_conhecimento area on area.id_area_conhecimento = p.id_area_conhecimento_atual\n" +
						"         JOIN corporativo.area_avaliacao areaAv on areaav.id_area_avaliacao = area.id_area_avaliacao\n" +
						"         JOIN corporativo.instituicao_ensino ies on ies.id_instituicao_ensino = pIes.id_instituicao_ensino\n" +
						"         JOIN CORPORATIVO.pessoa pessoa on pessoa.id_pessoa = ies.id_instituicao_ensino\n" +
						"WHERE (periodo.DH_FIM IS NULL OR periodo.dh_fim > sysdate)\n" +
						"  AND tipoSit.ID_TP_SITUACAO_CURSO_PROGRAMA <> 4\n" +
						"  AND tipoSit.ID_TP_SITUACAO_CURSO_PROGRAMA = 7\n" +
						"  AND progModalidade.ID_PROGRAMA_MODALIDADE = 2\n" +
						"  AND pIes.ID_PROGRAMA = :codigo"+
						"  AND ies.ID_INSTITUICAO_ENSINO = :idPies");

		Query q = getEntityManager().createNativeQuery(sql.toString());
		q.setParameter("idPies", idPies);
		q.setParameter("codigo", codigo);
		long resultado = ((BigDecimal)q.getSingleResult()).longValue();

		return resultado > 0;
	}

	public List<Long> getGrauAcademico(long idPies){
		String sql = "SELECT DISTINCT grau.ID_GRAU_ACADEMICO \n" +
				"FROM ppg_gestao.programa_instituicao_ensino pIes \n" +
				"         JOIN ppg_gestao.programa_ies_periodo periodo on periodo.id_programa_ies_periodo = pIes.id_programa_ies_periodo \n" +
				"         JOIN ppg_gestao.programa_ppg p on p.id_programa = pIes.id_programa \n" +
				"         JOIN ppg_gestao.PROGRAMA_SITUACAO sit on sit.ID_PROGRAMA_SITUACAO = p.ID_PROGRAMA_SITUACAO_ATUAL \n" +
				"         JOIN ppg_gestao.TP_SITUACAO_CURSO_PROGRAMA tipoSit on tiposit.id_tp_situacao_curso_programa = sit.ID_TP_SITUACAO_PROGRAMA \n" +
				"         JOIN PPG_GESTAO.programa_modalidade progModalidade on progModalidade.ID_PROGRAMA_MODALIDADE = p.id_programa_modalidade \n" +
				"         JOIN corporativo.instituicao_ensino ies on ies.id_instituicao_ensino = pIes.id_instituicao_ensino \n" +
				"         JOIN CORPORATIVO.pessoa pessoa on pessoa.id_pessoa = ies.id_instituicao_ensino \n" +
				"         JOIN CURSO.CURSO_PPG curso on curso.ID_PROGRAMA = p.ID_PROGRAMA \n" +
				"         JOIN CORPORATIVO.GRAU_ACADEMICO grau on curso.ID_GRAU_ACADEMICO = grau.ID_GRAU_ACADEMICO \n" +
				"WHERE (periodo.DH_FIM IS NULL OR periodo.dh_fim > sysdate) \n" +
				"  AND tipoSit.ID_TP_SITUACAO_CURSO_PROGRAMA <> 4 \n" +
				"  AND tipoSit.ID_TP_SITUACAO_CURSO_PROGRAMA = 7 \n" +
				"  AND progModalidade.ID_PROGRAMA_MODALIDADE = 2 \n" +
				"  and pIes.ID_INSTITUICAO_ENSINO = :idPies \n" +
				"ORDER BY grau.ID_GRAU_ACADEMICO";

		Query q = getEntityManager().createNativeQuery(sql.toString());
		q.setParameter("idPies", idPies);
		List<Long> listGrauAcademico = new ArrayList<Long>();

		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista) {
			int i = 0;
			listGrauAcademico.add((Long) obj[i++]);
		}

		return listGrauAcademico;

	}

	/**
	 * Verifica se o programaIes está com suspensão temporária.
	 *
	 * @param idPrograma
	 * @return
	 */
	public List<String> programaComSuspensaoTemporaria(long idIes){

		StringBuilder sql = new StringBuilder(
				" select distinct p.CD_PROGRAMA_PPG \n" +
						"FROM ppg_gestao.programa_instituicao_ensino pIes\n" +
						"         JOIN ppg_gestao.programa_ies_periodo periodo on periodo.id_programa_ies_periodo = pIes.id_programa_ies_periodo\n" +
						"         JOIN ppg_gestao.programa_ppg p on p.id_programa = pIes.id_programa\n" +
						"         JOIN ppg_gestao.PROGRAMA_SITUACAO sit on sit.ID_PROGRAMA_SITUACAO = p.ID_PROGRAMA_SITUACAO_ATUAL\n" +
						"         JOIN ppg_gestao.TP_SITUACAO_CURSO_PROGRAMA tipoSit\n" +
						"              on tiposit.id_tp_situacao_curso_programa = sit.ID_TP_SITUACAO_PROGRAMA\n" +
						"         JOIN PPG_GESTAO.programa_modalidade progModalidade\n" +
						"              on progModalidade.ID_PROGRAMA_MODALIDADE = p.id_programa_modalidade\n" +
						"         JOIN corporativo.endereco_fisico endereco ON endereco.id_endereco_fisico = pies.id_endereco_fisico\n" +
						"         JOIN corporativo.municipio municipio ON municipio.id_municipio = endereco.id_municipio\n" +
						"         JOIN corporativo.uf uf ON uf.id_uf = municipio.id_uf\n" +
						"         JOIN corporativo.area_conhecimento area on area.id_area_conhecimento = p.id_area_conhecimento_atual\n" +
						"         JOIN corporativo.area_avaliacao areaAv on areaav.id_area_avaliacao = area.id_area_avaliacao\n" +
						"         JOIN corporativo.instituicao_ensino ies on ies.id_instituicao_ensino = pIes.id_instituicao_ensino\n" +
						"         JOIN CORPORATIVO.pessoa pessoa on pessoa.id_pessoa = ies.id_instituicao_ensino\n" +
						"WHERE (periodo.DH_FIM IS NULL OR periodo.dh_fim > sysdate)\n" +
						"  AND tipoSit.ID_TP_SITUACAO_CURSO_PROGRAMA <> 4\n" +
						"  AND tipoSit.ID_TP_SITUACAO_CURSO_PROGRAMA = 7\n" +
						"  AND progModalidade.ID_PROGRAMA_MODALIDADE = 2\n" +
						"  AND ies.ID_INSTITUICAO_ENSINO = :idIes");

		Query q = getEntityManager().createNativeQuery(sql.toString());
		q.setParameter("idIes", idIes);

		List<String> listPrograma = new ArrayList<String>();

		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista) {
			int i = 0;
			listPrograma.add(parseString(obj[i++]));
		}


		return listPrograma;
	}
	
public List<ProgramaIesPrincipal> findProgramaIesPrincipal(long idProgramaIes){
		
		String sql = 	" SELECT pip.ID_PROGRAMA_IES_PRINCIPAL, "
				      + " pip.ID_PROGRAMA_INSTITUICAO_ENSINO, "
				      + " pip.DH_INICIO, "
				      + " pip.DH_FIM "
				      + " FROM PPG_GESTAO.PROGRAMA_IES_PRINCIPAL pip WHERE pip.ID_PROGRAMA_INSTITUICAO_ENSINO = :idProgramaIes " 
				      + " AND pip.DH_FIM is null ";
	
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idProgramaIes", idProgramaIes);
		
		List<ProgramaIesPrincipal> programaIES = new ArrayList<ProgramaIesPrincipal>();
		ProgramaIesPrincipal piePrincipal = new ProgramaIesPrincipal();
		
		
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int count = 0;
			
			long idProgramaIesPrincipal = ((BigDecimal) obj[count++]).longValue();
			Long idProgramaInstituicao = ((BigDecimal) obj[count++]).longValue();
			Date dataInclusao = (Date)obj[count++];
			Date dataExclusao = (Date)obj[count++];
			
			piePrincipal.setId(idProgramaIesPrincipal);
			piePrincipal.setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino());
		    piePrincipal.getProgramaInstituicaoEnsino().setId(idProgramaInstituicao);
		   
		   
		    if(ValidatorUtil.isNotEmpty(dataInclusao)) {
		    	piePrincipal.setDataInclusao(dataInclusao);	
		    }else {
		    	piePrincipal.setDataInclusao(null);	
		    }
		    if(ValidatorUtil.isNotEmpty(dataExclusao)) {
		    	piePrincipal.setDataExclusao(dataExclusao);	
		    }else {
		    	piePrincipal.setDataExclusao(dataExclusao);	
		    }
			
			
			
			
			programaIES.add(piePrincipal);
		}
		
		return programaIES;
	}

@Override
public TipoPapelPessoa findProgramaRelPessoa(long idPrograma, String nomePessoa) {
	String sql = 	" SELECT tpPp.DS_TIPO_PAPEL "
			+ "  FROM CORPORATIVO.RELACIONAMENTO_PESSOA rp "
			+ "  JOIN CORPORATIVO.TIPO_RELACIONAMENTO_PESSOA tpRp ON tpRp.ID_TIPO_RELACIONAMENTO = rp.ID_TIPO_RELACIONAMENTO   "
			+ "  JOIN CORPORATIVO.PAPEL_PESSOA pp ON pp.ID_PAPEL_PESSOA = rp.ID_SUB_PAPEL  "
			+ "  JOIN CORPORATIVO.TIPO_PAPEL_PESSOA tpPp ON tpPp.ID_TIPO_PAPEL = pp.ID_TIPO_PAPEL  "
			+ "  JOIN CORPORATIVO.PESSOA pe ON pe.ID_PESSOA = pp.ID_PESSOA "
			+ "  JOIN CORPORATIVO.RELACIONAMENTO_PROGRAMA_IES rpi ON rpi.ID_RELACIONAMENTO = rp.ID_RELACIONAMENTO"
			+ "  JOIN PPG_GESTAO.PROGRAMA_PPG ppg ON ppg.ID_PROGRAMA = rpi.ID_PROGRAMA_SNPG"
			+ "  JOIN CORPORATIVO.PAPEL_PESSOA ppIes ON ppIes.ID_PAPEL_PESSOA = rp.ID_SUPER_PAPEL"
			+ "  JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = ppIes.ID_PESSOA"
			+ "  JOIN CORPORATIVO.PESSOA peIes ON peIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO"
			+ " WHERE 1=1 "
			+ "  AND ppg.ID_PROGRAMA = :idPrograma "
			+ "  AND pe.NM_PESSOA = :nomePessoa "
			+ " AND (rpi.DT_FIM_VIGENCIA IS NULL OR rpi.DT_FIM_VIGENCIA >= SYSDATE) ";

	    Query q = getEntityManager().createNativeQuery(sql);
	    q.setParameter("idPrograma", idPrograma);
	    q.setParameter("nomePessoa", nomePessoa);

	    TipoPapelPessoa tpp = new TipoPapelPessoa();

	    @SuppressWarnings("unchecked")
	    List<String> lista = q.getResultList();
	    if (!lista.isEmpty()) {
	        tpp.setDescricao(lista.get(0));
	    }

	    return tpp;
}







}
