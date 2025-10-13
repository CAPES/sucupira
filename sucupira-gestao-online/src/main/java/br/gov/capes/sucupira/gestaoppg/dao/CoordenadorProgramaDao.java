package br.gov.capes.sucupira.gestaoppg.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;
import javax.persistence.TemporalType;

import org.apache.commons.lang.StringUtils;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dao.ICoordenadorProgramaDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoOcorrencia;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.SicaBolsaPessoa;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;

/**
 * Responsável por centralizar todas as consultas de coordenador de programa
 * 
 * @author Mário Melo
 *
 */
public class CoordenadorProgramaDao extends GenericDao implements ICoordenadorProgramaDao{
	
	/**
	 * 
	 * @param id
	 * @return
	 * @throws DAOException
	 */
	public CoordenadorPrograma findByPrimaryKey(long id) throws DAOException{
		CoordenadorPrograma coordenador = findByPrimaryKey(CoordenadorPrograma.class, id);
		
		coordenador.setPrograma(findByPrimaryKey(Programa.class, coordenador.getIdPrograma()));
		
		return coordenador;
	}
	
	/**
	 * Recupera o {@link CoordenadorPrograma}, desde que esteja no período vigente.
	 * 
	 * @param idPrograma
	 * @param idIes
	 * @return
	 * @throws DAOException
	 */
	public CoordenadorPrograma findCoordenadorProgramaVigenteByProgramaIes(long idPrograma, long idIes, Long idPessoa) {
		String sql = 	" SELECT cord_prog.id_relacionamento_programa_ies, cord_prog.id_relacionamento, " +
						" cord_prog.id_programa_snpg, cord_prog.st_situacao, cord_prog.dt_inicio_vigencia, " +
						" cord_prog.dt_fim_vigencia, cord_prog.ds_observacao, " +
						" pessoa.id_pessoa AS id_pessoa_cord, " +
						" ir.ds_identificador_registrado, ir.id_tipo_identificador, pessoa.nm_pessoa AS nome_pessoa_cord, " +
						" sub_papel.id_tipo_papel, pessoa_ies.id_pessoa AS id_pessoa_ies, pessoa_ies.nm_pessoa AS nome_pessoa_ies, " +
						" pessoaFisica.dt_nascimento, pais.id_pais, pais.nm_pais, pais.nm_nacionalidade, pais.CD_PAIS_ISO " +
						
						//Coordenador
						" FROM corporativo.relacionamento_programa_ies cord_prog " +
						" JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = cord_prog.id_relacionamento " +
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
						" AND (ocorrencia.dt_fim_relacionamento IS NULL OR trunc(ocorrencia.dt_fim_relacionamento) >= trunc(sysdate)) " +
						" AND cord_prog.id_programa_snpg = :idPrograma " +						
						" AND cord_prog.dt_inicio_vigencia <= :data " +
						" AND ( " +
						"	cord_prog.dt_fim_vigencia >= :data " +
						"	OR cord_prog.dt_fim_vigencia IS NULL " +
						" ) " +
						" AND sub_papel.id_tipo_papel IN " + SQLUtil.gerarStringIn(TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA, TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA_LOCAL);
		
		
		if(isNotEmpty(idIes)) 
			sql += 	" AND pessoa_ies.id_pessoa = :idIes ";
		
		if(isNotEmpty(idPessoa))
			sql += " AND pessoa.id_pessoa = :idPessoa ";

		sql += " ORDER BY cord_prog.dt_fim_vigencia DESC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setMaxResults(1);
		
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("data", new Date(), TemporalType.DATE);
		q.setParameter("CPF", TipoIdentificadorRegistrado.CPF);

		if(isNotEmpty(idPessoa))
			q.setParameter("idPessoa", idPessoa);
		
		if(isNotEmpty(idIes))
			q.setParameter("idIes", idIes);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista =  q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			CoordenadorPrograma cp = new CoordenadorPrograma();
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
	 * Recupera o {@link CoordenadorPrograma} atual, desde que esteja no período vigente
	 * @param idPrograma
	 * @param idIes
	 * @param nomePessoa
	 * @param periodoInicial
	 * @param periodoFinal
	 * @param conceitos
	 * @param idsAreasAvaliacao
	 * @param vigencia
	 * @param idModalidade
	 * @param idsTipoSituacaoPrograma
	 * @return
	 * @throws DAOException
	 */
	@SuppressWarnings("unchecked")
	public LinkedHashMap<InstituicaoEnsino, LinkedHashMap<Programa, ArrayList<CoordenadorPrograma>>>  findCoordenadorProgramaVigente(long idPrograma, 
			long idIes, String nomePessoa, 
			Date periodoInicial, Date periodoFinal, 
			Collection<Integer> conceitos, Collection<AreaAvaliacao> idsAreasAvaliacao, long idModalidade, boolean somenteVigentes,
			Collection<TipoSituacao> idsTipoSituacaoPrograma) throws DAOException{
						
						//Instituicao de Ensino
		String sql = 	" SELECT instituicaoEnsino.id_instituicao_ensino, instituicaoEnsino.sg_instituicao_ensino, pessoa_ies.nm_pessoa as nm_ies, " +
						
						//Programa
						" programa.id_programa, programa.NM_PROGRAMA, programa.CD_PROGRAMA_PPG, tp_situacao_programa.NM_TIPO_SITUACAO, " +
						" area_conhecimento.nm_area_conhecimento, area_avaliacao.nm_area_avaliacao, modalidade.NM_PROGRAMA_MODALIDADE, " +
						
						//Coordenador
						" cord_prog.id_relacionamento_programa_ies, " +
						" cord_prog.st_situacao, cord_prog.dt_inicio_vigencia, cord_prog.dt_fim_vigencia, " +
						" cord_prog.id_relacionamento, sub_papel.id_tipo_papel, " +
						" pessoa.id_pessoa as id_pessoa_cord, pessoa.nm_pessoa as nome_pessoa_cord, " +
						" pessoaFisica.TP_GENERO as tipoGenero, " +
						" pessoa.DS_IDENTIFICADOR_REGISTRADO, " +
						" pessoaFisica.dt_nascimento, " +
						" pais.id_pais, pais.nm_pais, pais.nm_nacionalidade, " +
						" bolsa.categoria as bolsa " +
						
						//Relacionamento ProgramaIes e Pessoa
						" FROM corporativo.relacionamento_programa_ies cord_prog " +
						" JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = cord_prog.id_relacionamento " +
						" JOIN corporativo.papel_pessoa sub_papel ON sub_papel.id_papel_pessoa = rel_pessoa.id_sub_papel " +
						" JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = sub_papel.id_pessoa " +
						" JOIN corporativo.pessoa_fisica pessoaFisica ON pessoa.id_pessoa = pessoaFisica.id_pessoa_fisica " +
						" JOIN corporativo.pais pais ON pessoa.id_pais = pais.id_pais " +
						
						//Instituição de Ensino
						" JOIN corporativo.papel_pessoa super_papel ON super_papel.id_papel_pessoa = rel_pessoa.id_super_papel " +
						" JOIN corporativo.pessoa pessoa_ies ON pessoa_ies.id_pessoa = super_papel.id_pessoa " +
						" JOIN corporativo.instituicao_ensino instituicaoEnsino ON instituicaoEnsino.id_instituicao_ensino = pessoa_ies.id_pessoa " +
						
						//Programa, Situação Programa, Modalidade 
						" JOIN ppg_gestao.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = cord_prog.id_programa_snpg " +
						" JOIN ppg_gestao.PROGRAMA_SITUACAO PROGRAMA_SITUACAO ON PROGRAMA_SITUACAO.id_PROGRAMA_SITUACAO = programa.id_PROGRAMA_SITUACAO_atual " +
						" JOIN ppg_gestao.TP_SITUACAO_CURSO_PROGRAMA tp_situacao_programa ON tp_situacao_programa.ID_TP_SITUACAO_CURSO_PROGRAMA = programa_situacao.ID_TP_SITUACAO_PROGRAMA " +
						" JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " +
						
						//Áreas
						" JOIN corporativo.area_conhecimento area_conhecimento ON programa.ID_AREA_CONHECIMENTO_ATUAL = area_conhecimento.id_area_conhecimento " +
				        " JOIN corporativo.area_avaliacao area_avaliacao ON area_avaliacao.id_area_avaliacao = area_conhecimento.id_area_avaliacao " +
				        
				        //Bolsa de Produtividade e Pesquisa
						" LEFT JOIN sac_legado.sica_dados_pessoais dados_pessoais ON dados_pessoais.documento = pessoa.DS_IDENTIFICADOR_REGISTRADO " +
						" LEFT JOIN sac_legado.sica_bolsa bolsa ON bolsa.identificador = dados_pessoais.identificador " +
						
						" WHERE sub_papel.id_tipo_papel IN " + SQLUtil.gerarStringIn(TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA, TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA_LOCAL);			
		
		if(!ValidatorUtil.isEmpty(idPrograma))
			sql += (" AND cord_prog.id_programa_snpg = :idPrograma ");
		
		
		if(!ValidatorUtil.isEmpty(idIes))
			sql += (" AND pessoa_ies.id_pessoa = :idIes ");
		
		
		if(!ValidatorUtil.isEmpty(nomePessoa))
			sql += (" AND UPPER(pessoa.nm_pessoa) LIKE :nomePessoa ");
		
		if(!ValidatorUtil.isEmpty(conceitos)){
			sql += 	" AND programa.id_programa IN ( " +
					"	SELECT DISTINCT vwconceito.id_programa " +
					"	FROM curso.vw_curso_conceito vwconceito " +
					"	WHERE " + SQLUtil.gerarStringInAsString("vwconceito.cs_conceito", conceitos) +
					" ) ";
		}
		
		if(!ValidatorUtil.isEmpty(idsTipoSituacaoPrograma)){
			sql += " AND " + SQLUtil.gerarStringInPersistDB("tp_situacao_programa.ID_TP_SITUACAO_CURSO_PROGRAMA", idsTipoSituacaoPrograma);
		}
		
		if(!ValidatorUtil.isEmpty(idsAreasAvaliacao)){
			sql += (" AND " + SQLUtil.gerarStringInPersistDB("area_avaliacao.id_area_avaliacao", idsAreasAvaliacao));
		}
		
		if(somenteVigentes){
			sql +=  " AND TRUNC(cord_prog.dt_inicio_vigencia) <= TRUNC(SYSDATE) " +
					" AND ( " +
					"	cord_prog.dt_fim_vigencia IS NULL" +
					"	OR TRUNC(cord_prog.dt_fim_vigencia) >= TRUNC(SYSDATE) " +
					" ) ";
		}else{
			if(ValidatorUtil.isNotEmpty(periodoInicial)){
				sql += (" AND TRUNC(cord_prog.dt_inicio_vigencia) >= TRUNC(:periodoInicial) ");
			}
			
			if(ValidatorUtil.isNotEmpty(periodoFinal)){
				sql += (" AND TRUNC(cord_prog.dt_fim_vigencia) <= TRUNC(:periodoFinal) ");
			}
		}
		
		if(idModalidade > 0){
			sql += " AND modalidade.ID_PROGRAMA_MODALIDADE = :idModalidade ";
		}
		
		sql += "  ORDER BY pessoa_ies.nm_pessoa, programa.NM_PROGRAMA, pessoa.nm_pessoa ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if(!ValidatorUtil.isEmpty(nomePessoa)){
			q.setParameter("nomePessoa", "%"+nomePessoa.toUpperCase()+"%");
		}
		if(!ValidatorUtil.isEmpty(idPrograma)){
			q.setParameter("idPrograma", idPrograma);
		}
		if(!ValidatorUtil.isEmpty(idIes)){
			q.setParameter("idIes", idIes);
		}
		if(!somenteVigentes){
			if(ValidatorUtil.isNotEmpty(periodoInicial)){
				q.setParameter("periodoInicial", periodoInicial);
			}
			if(ValidatorUtil.isNotEmpty(periodoFinal)){
				q.setParameter("periodoFinal", periodoFinal);
			}
		}
		if(idModalidade > 0){
			q.setParameter("idModalidade", idModalidade);
		}
		
		LinkedHashMap<InstituicaoEnsino, LinkedHashMap<Programa, ArrayList<CoordenadorPrograma>>> mapa = new LinkedHashMap<>();
		
		List<Object[]> lista =  q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			InstituicaoEnsino ies = new InstituicaoEnsino();
			ies.setId(parseLong(obj[i++]));
			ies.setSgInstituicaoEnsino(parseString(obj[i++]));
			ies.setNmPessoa(parseString(obj[i++]));
			
			Programa programa = new Programa();
			programa.setId(parseLong(obj[i++]));
			programa.setNome(parseString(obj[i++]));
			programa.setCodigo(parseString(obj[i++]));
			
			programa.setSituacaoPrograma(new SituacaoPrograma());
			programa.getSituacaoPrograma().setTipoSituacao(new TipoSituacao());
			programa.getSituacaoPrograma().getTipoSituacao().setDenominacao(parseString(obj[i++]));
			
			programa.setAreaConhecimento(new AreaConhecimento());
			programa.getAreaConhecimento().setNome(parseString(obj[i++]));
			
			programa.getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());
			programa.getAreaConhecimento().getAreaAvaliacao().setNome(parseString(obj[i++]));
			
			programa.setModalidade(new ProgramaModalidade());
			programa.getModalidade().setNome(parseString(obj[i++]));
			
			CoordenadorPrograma cp = new CoordenadorPrograma();
			cp.setId(parseLong(obj[i++]));
			cp.setSituacao(((Character)obj[i++]).toString());
			cp.setInicioVigencia((Date)obj[i++]);
			cp.setFimVigencia((Date)obj[i++]);
			
			cp.setRelacionamento(new RelacionamentoPessoa(parseLong(obj[i++]))) ;
			cp.getRelacionamento().setSubPapel(new PapelPessoa());
			cp.getRelacionamento().getSubPapel().setTipoPapel(new TipoPapelPessoa(parseLong(obj[i++])));
			
			PessoaFisica pessoaFisica = new PessoaFisica(parseLong(obj[i++]));
			pessoaFisica.setNmPessoa((String)obj[i++]);
			pessoaFisica.setTpGenero((String) obj[i++]);
			pessoaFisica.setDsIdentificadorRegistrado(parseString(obj[i++]));
			pessoaFisica.setDtNascimento((Date)obj[i++]);
			
			pessoaFisica.setPais(new Pais(parseLong(obj[i++])));
			pessoaFisica.getPais().setNmPais(parseString(obj[i++]));
			pessoaFisica.getPais().setNmNacionalidade(parseString(obj[i++]));
			
			cp.getRelacionamento().getSubPapel().setPessoa(pessoaFisica);
			
			cp.setSicaBolsaPessoa(new SicaBolsaPessoa());
			cp.getSicaBolsaPessoa().inicializaDados();
			cp.getSicaBolsaPessoa().getSicaBolsa().setCategoria((String)obj[i++]);
				
			if(!mapa.containsKey(ies)){
				mapa.put(ies, new LinkedHashMap<Programa, ArrayList<CoordenadorPrograma>>());
			}
			if(!mapa.get(ies).containsKey(programa)){
				mapa.get(ies).put(programa, new ArrayList<CoordenadorPrograma>());
			}
			
			mapa.get(ies).get(programa).add(cp);
		}
		
		return mapa;
	}

	/**
	 * Recupera o {@link CoordenadorPrograma} atual
	 * @param idPrograma
	 * @param idIes
	 * @param nomePessoa
	 * @param periodoInicial
	 * @param periodoFinal
	 * @param conceitos
	 * @param idsAreasAvaliacao
	 * @param vigencia
	 * @param idModalidade
	 * @param idsTipoSituacaoPrograma
	 * @return
	 * @throws DAOException
	 */
	@SuppressWarnings("unchecked")
	public LinkedHashMap<InstituicaoEnsino, LinkedHashMap<Programa, ArrayList<CoordenadorPrograma>>>  findCoordenadorPrograma(long idPrograma, 
			long idIes, String nomePessoa, 
			Date periodoInicial, Date periodoFinal, 
			Collection<String> conceitos, Collection<AreaAvaliacao> idsAreasAvaliacao, long idModalidade, boolean tambemInativos,
			Collection<TipoSituacao> idsTipoSituacaoPrograma) throws DAOException{
		
						//Instituicao de Ensino
		String sql = 	" SELECT instituicaoEnsino.id_instituicao_ensino, instituicaoEnsino.sg_instituicao_ensino, pessoa_ies.nm_pessoa as nm_ies, " +
						" ce.ds_correio_eletronico, "+
						//Programa
						" programa.id_programa, programa.NM_PROGRAMA, programa.CD_PROGRAMA_PPG, tp_situacao_programa.NM_TIPO_SITUACAO, " +
						" area_conhecimento.nm_area_conhecimento, area_avaliacao.nm_area_avaliacao, modalidade.NM_PROGRAMA_MODALIDADE, " +
						
						//Coordenador
						" cord_prog.id_relacionamento_programa_ies, " +
						" cord_prog.st_situacao, cord_prog.dt_inicio_vigencia, cord_prog.dt_fim_vigencia, " +
						" cord_prog.id_relacionamento, sub_papel.id_tipo_papel, " +
						" pessoa.id_pessoa as id_pessoa_cord, pessoa.nm_pessoa as nome_pessoa_cord, " +
						" pessoaFisica.TP_GENERO as tipoGenero, " +
						" pessoa.DS_IDENTIFICADOR_REGISTRADO, " +
						" pessoaFisica.dt_nascimento, " +
						" pais.id_pais, pais.nm_pais, pais.nm_nacionalidade, " +
						" bolsa.categoria as bolsa " +
						
						//Relacionamento ProgramaIes e Pessoa
						" FROM corporativo.relacionamento_programa_ies cord_prog " +
						" JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = cord_prog.id_relacionamento " +
						" JOIN corporativo.papel_pessoa sub_papel ON sub_papel.id_papel_pessoa = rel_pessoa.id_sub_papel " +
						" JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = sub_papel.id_pessoa " +
						" JOIN corporativo.pessoa_fisica pessoaFisica ON pessoa.id_pessoa = pessoaFisica.id_pessoa_fisica " +
						" JOIN corporativo.pais pais ON pessoa.id_pais = pais.id_pais " +
						
						//Instituição de Ensino
						" JOIN corporativo.papel_pessoa super_papel ON super_papel.id_papel_pessoa = rel_pessoa.id_super_papel " +
						" JOIN corporativo.pessoa pessoa_ies ON pessoa_ies.id_pessoa = super_papel.id_pessoa " +
						" JOIN corporativo.instituicao_ensino instituicaoEnsino ON instituicaoEnsino.id_instituicao_ensino = pessoa_ies.id_pessoa " +
						" JOIN ppg_gestao.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = cord_prog.id_programa_snpg " +
						" JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pie ON pie.ID_PROGRAMA = programa.ID_PROGRAMA AND pie.ID_INSTITUICAO_ENSINO = pessoa_ies.ID_PESSOA" +
						" LEFT JOIN CORPORATIVO.CORREIO_ELETRONICO ce ON ce.ID_CORREIO_ELETRONICO = pie.ID_CORREIO_ELETRONICO " +
							
						//Programa, Situação Programa, Modalidade 
						" JOIN ppg_gestao.PROGRAMA_SITUACAO PROGRAMA_SITUACAO ON PROGRAMA_SITUACAO.id_PROGRAMA_SITUACAO = programa.id_PROGRAMA_SITUACAO_atual " +
						" JOIN ppg_gestao.TP_SITUACAO_CURSO_PROGRAMA tp_situacao_programa ON tp_situacao_programa.ID_TP_SITUACAO_CURSO_PROGRAMA = programa_situacao.ID_TP_SITUACAO_PROGRAMA " +
						" JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " +
						
						//Áreas
						" JOIN corporativo.area_conhecimento area_conhecimento ON programa.ID_AREA_CONHECIMENTO_ATUAL = area_conhecimento.id_area_conhecimento " +
				        " JOIN corporativo.area_avaliacao area_avaliacao ON area_avaliacao.id_area_avaliacao = area_conhecimento.id_area_avaliacao " +
				        
				        //Bolsa de Produtividade e Pesquisa
						" LEFT JOIN sac_legado.sica_dados_pessoais dados_pessoais ON dados_pessoais.documento = pessoa.DS_IDENTIFICADOR_REGISTRADO " +
						" LEFT JOIN sac_legado.sica_bolsa bolsa ON bolsa.identificador = dados_pessoais.identificador " +
						
						" WHERE sub_papel.id_tipo_papel IN " + SQLUtil.gerarStringIn(TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA, TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA_LOCAL);			
							
		if(!ValidatorUtil.isEmpty(idPrograma))
			sql += (" AND cord_prog.id_programa_snpg = :idPrograma ");
		
		
		if(!ValidatorUtil.isEmpty(idIes))
			sql += (" AND pessoa_ies.id_pessoa = :idIes ");
		
		
		if(!ValidatorUtil.isEmpty(nomePessoa))
			if(!StringUtils.isNumeric(nomePessoa.replaceAll("[.-]", ""))) {
				sql += (" AND UPPER(pessoa.nm_pessoa) LIKE :nomePessoa ");
			}else {
				sql += (" AND pessoa.ds_identificador_registrado = :nomePessoa");
			}
			
		
		if(!ValidatorUtil.isEmpty(conceitos)){
			sql += 	" AND programa.id_programa IN ( " +
					"	SELECT DISTINCT vwconceito.id_programa " +
					"	FROM curso.vw_curso_conceito vwconceito " +
					"	WHERE " + SQLUtil.gerarStringInAsString("vwconceito.cs_conceito", conceitos) +
					" ) ";
		}
		
		if(!ValidatorUtil.isEmpty(idsTipoSituacaoPrograma)){
			sql += " AND " + SQLUtil.gerarStringInPersistDB("tp_situacao_programa.ID_TP_SITUACAO_CURSO_PROGRAMA", idsTipoSituacaoPrograma);
		}
		
		if(!ValidatorUtil.isEmpty(idsAreasAvaliacao)){
			sql += (" AND " + SQLUtil.gerarStringInPersistDB("area_avaliacao.id_area_avaliacao", idsAreasAvaliacao));
		}
		
//		sql +=" AND (ce.id_finalidade_endereco = 8 or ce.id_finalidade_endereco is null)";
		
		if(tambemInativos){
			if(ValidatorUtil.isNotEmpty(periodoInicial)){
				sql += (" AND TRUNC(cord_prog.dt_inicio_vigencia) >= TRUNC(:periodoInicial) ");
			}
			
			if(ValidatorUtil.isNotEmpty(periodoFinal)){
				sql += (" AND TRUNC(cord_prog.dt_fim_vigencia) <= TRUNC(:periodoFinal) ");
			}
			
			if(ValidatorUtil.isEmpty(periodoInicial) && ValidatorUtil.isEmpty(periodoFinal))
				sql += (" AND (TRUNC(cord_prog.dt_fim_vigencia) <= TRUNC(SYSDATE) " +
						" OR ( TRUNC(cord_prog.dt_inicio_vigencia) <= TRUNC(SYSDATE) " +
						" 	AND ( " +
						"		cord_prog.dt_fim_vigencia IS NULL" +
						"		OR TRUNC(cord_prog.dt_fim_vigencia) >= TRUNC(SYSDATE) " +
						" 		) " + 
						" 	) " +
						" ) ");
			
		}else{
			sql +=  " AND TRUNC(cord_prog.dt_inicio_vigencia) <= TRUNC(SYSDATE) " +
					" AND ( " +
					"	cord_prog.dt_fim_vigencia IS NULL" +
					"	OR TRUNC(cord_prog.dt_fim_vigencia) >= TRUNC(SYSDATE) " +
					" ) ";			
		}
		
		if(idModalidade > 0){
			sql += " AND modalidade.ID_PROGRAMA_MODALIDADE = :idModalidade ";
		}
		
		sql += "  ORDER BY pessoa_ies.nm_pessoa, programa.NM_PROGRAMA, cord_prog.dt_inicio_vigencia DESC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if(!ValidatorUtil.isEmpty(nomePessoa)){
			if(!StringUtils.isNumeric(nomePessoa.replaceAll("[.-]", ""))) {
				q.setParameter("nomePessoa", "%"+nomePessoa.toUpperCase()+"%");
			}else {
				q.setParameter("nomePessoa", nomePessoa.replaceAll("[.-]", ""));
			}
			
			
		}
		if(!ValidatorUtil.isEmpty(idPrograma)){
			q.setParameter("idPrograma", idPrograma);
		}
		if(!ValidatorUtil.isEmpty(idIes)){
			q.setParameter("idIes", idIes);
		}
		if(tambemInativos){
			if(ValidatorUtil.isNotEmpty(periodoInicial)){
				q.setParameter("periodoInicial", periodoInicial);
			}
			if(ValidatorUtil.isNotEmpty(periodoFinal)){
				q.setParameter("periodoFinal", periodoFinal);
			}
		}
		if(idModalidade > 0){
			q.setParameter("idModalidade", idModalidade);
		}
		
		LinkedHashMap<InstituicaoEnsino, LinkedHashMap<Programa, ArrayList<CoordenadorPrograma>>> mapa = new LinkedHashMap<>();
		
		List<Object[]> lista =  q.getResultList();
		
		for(Object[] obj : lista){
			int i = 0;
			
			InstituicaoEnsino ies = new InstituicaoEnsino();
			ies.setId(parseLong(obj[i++]));
			ies.setSgInstituicaoEnsino(parseString(obj[i++]));
			ies.setNmPessoa(parseString(obj[i++]));
			ies.setCorreioEletronico(new CorreioEletronico());
			
			Programa programa = new Programa();
			programa.setCorreioEletronico(parseString(obj[i++]));
			programa.setId(parseLong(obj[i++]));
			programa.setNome(parseString(obj[i++]));
			programa.setCodigo(parseString(obj[i++]));
			
			programa.setSituacaoPrograma(new SituacaoPrograma());
			programa.getSituacaoPrograma().setTipoSituacao(new TipoSituacao());
			programa.getSituacaoPrograma().getTipoSituacao().setDenominacao(parseString(obj[i++]));
			
			programa.setAreaConhecimento(new AreaConhecimento());
			programa.getAreaConhecimento().setNome(parseString(obj[i++]));
			
			programa.getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());
			programa.getAreaConhecimento().getAreaAvaliacao().setNome(parseString(obj[i++]));
			
			programa.setModalidade(new ProgramaModalidade());
			programa.getModalidade().setNome(parseString(obj[i++]));
			
			CoordenadorPrograma cp = new CoordenadorPrograma();
			cp.setId(parseLong(obj[i++]));
			cp.setSituacao(((Character)obj[i++]).toString());
			cp.setInicioVigencia((Date)obj[i++]);
			cp.setFimVigencia((Date)obj[i++]);
			
			cp.setRelacionamento(new RelacionamentoPessoa(parseLong(obj[i++]))) ;
			cp.getRelacionamento().setSubPapel(new PapelPessoa());
			cp.getRelacionamento().getSubPapel().setTipoPapel(new TipoPapelPessoa(parseLong(obj[i++])));
			
			PessoaFisica pessoaFisica = new PessoaFisica(parseLong(obj[i++]));
			pessoaFisica.setNmPessoa((String)obj[i++]);
			pessoaFisica.setTpGenero((String) obj[i++]);
			pessoaFisica.setDsIdentificadorRegistrado(parseString(obj[i++]));
			pessoaFisica.setDtNascimento((Date)obj[i++]);
			
			pessoaFisica.setPais(new Pais(parseLong(obj[i++])));
			pessoaFisica.getPais().setNmPais(parseString(obj[i++]));
			pessoaFisica.getPais().setNmNacionalidade(parseString(obj[i++]));
			
			cp.getRelacionamento().getSubPapel().setPessoa(pessoaFisica);
			
			cp.setSicaBolsaPessoa(new SicaBolsaPessoa());
			cp.getSicaBolsaPessoa().inicializaDados();
			cp.getSicaBolsaPessoa().getSicaBolsa().setCategoria((String)obj[i++]);
				
			if(!mapa.containsKey(ies)){
				mapa.put(ies, new LinkedHashMap<Programa, ArrayList<CoordenadorPrograma>>());
				mapa.get(ies).put(programa, new ArrayList<CoordenadorPrograma>());
			}
			if(!mapa.get(ies).containsKey(programa)){
				mapa.get(ies).put(programa, new ArrayList<CoordenadorPrograma>());
			}
			
			mapa.get(ies).get(programa).add(cp);
		}
		
		return mapa;
	}

	
	/**
	 * Sobrecarregando o método para consulta de {@link CoordenadorPrograma}
	 * 
	 * @param idPrograma
	 * @param idIes
	 * @return
	 * @throws DAOException
	 */
	public CoordenadorPrograma findCoordenadorVigenteByProgramaIes(long idPrograma,long idIes) {
		return findCoordenadorProgramaVigenteByProgramaIes(idPrograma, idIes, null);
	}
	
	/**
	 * Retorna os {@link CoordenadorPrograma} ativos de um determinado {@link Programa}
	 * @param idPrograma
	 * @return
	 */
	public List<CoordenadorPrograma> findAtivosByPrograma(long idPrograma){
		return findCoordenadorByProgramaPeriodo(idPrograma, null, null, null, true);
	}
	
	/**
	 * Verifica se existe algum {@link CoordenadorPrograma} vigente em um determinado período
	 * 
	 * @param idInstituicao
	 * @param idPrograma
	 * @param periodoInicial
	 * @param periodoFinal
	 * @return
	 */
	public List<CoordenadorPrograma> findCoordenadorByProgramaPeriodo(Long idPrograma, Long idIes, Date periodoInicial, Date periodoFinal, boolean somenteAtivo){
		String sql = " SELECT DISTINCT coordenador.id_relacionamento_programa_ies, " +
				" coordenador.id_relacionamento, " +
				" coordenador.id_programa_snpg, " +
				" coordenador.st_situacao, " +
				" coordenador.dt_inicio_vigencia, coordenador.dt_fim_vigencia," +
				" coordenador.nr_versao," +
				" coordenador.ds_observacao " +
				
				" FROM corporativo.relacionamento_programa_ies coordenador " +
				" JOIN corporativo.relacionamento_pessoa relacionamento ON coordenador.id_relacionamento = relacionamento.id_relacionamento " +
				" JOIN corporativo.papel_pessoa superPapel ON relacionamento.id_super_papel = superPapel.id_papel_pessoa " +
				
				" WHERE coordenador.id_programa_snpg = :idPrograma " +
				" AND relacionamento.id_tipo_relacionamento = " + TipoRelacionamentoPessoa.COORDENADOR_PROGRAMA_GERAL;
		
		if(isNotEmpty(idIes)){
			sql += " AND superPapel.id_pessoa = :idIes ";
		}
		
		if(periodoFinal != null){
			sql += 	" AND (	(TRUNC(coordenador.dt_inicio_vigencia) BETWEEN TRUNC(:periodoInicial) AND TRUNC(:periodoFinal)) " +
					"		OR (TRUNC(coordenador.dt_fim_vigencia) BETWEEN TRUNC(:periodoInicial) AND TRUNC(:periodoFinal)) " +
					"		OR (coordenador.dt_fim_vigencia IS NULL AND TRUNC(coordenador.dt_inicio_vigencia) <= :periodoInicial) " +
					" ) ";
		}else if(periodoInicial != null){
			sql += 	" AND (coordenador.dt_inicio_vigencia >= :periodoInicial " +
					"	OR (coordenador.dt_fim_vigencia IS NULL OR coordenador.dt_fim_vigencia >= :periodoInicial) " +
					" ) ";
		}
		
		if(somenteAtivo){
			sql += 	" AND TRUNC(coordenador.dt_inicio_vigencia) <= TRUNC(SYSDATE) " +
					" AND ( " +
					"	coordenador.dt_fim_vigencia IS NULL " +
					"	OR TRUNC(coordenador.dt_fim_vigencia) >= TRUNC(SYSDATE) " +
					" ) ";
		}
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);

		if(isNotEmpty(idIes)){
			q.setParameter("idIes", idIes);
		}
		if(periodoInicial != null){
			q.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
		}
		if(periodoFinal != null){
			q.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
		}
		
		List<CoordenadorPrograma> coordenadores =  new ArrayList<CoordenadorPrograma>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj : lista){
			int i = 0;
			
			CoordenadorPrograma coord = new CoordenadorPrograma();
			
			coord.setId(parseLong(obj[i++]));
			coord.getRelacionamento().setId(parseLong(obj[i++]));
			coord.getPrograma().setId(parseLong(obj[i++]));
			coord.setIdPrograma(coord.getPrograma().getId());
			coord.setSituacao(parseString(obj[i++]));
			coord.setInicioVigencia(parseDate(obj[i++]));
			coord.setFimVigencia(parseDate(obj[i++]));
			coord.setNrVersao(parseShort(obj[i++]));
			coord.setObservacoes(parseString(obj[i++]));
			
			coordenadores.add(coord);
		}
		
		return coordenadores;
	}
	
	/**
	 * Responsável por recuperar o email do coordenador
	 * 
	 * @param idCoordenador
	 * @return
	 */
	public String findEmail(long idCoordenador){
		String sql = "SELECT email.ds_correio_eletronico " +
				"FROM corporativo.relacionamento_programa_ies coordenador " +
				"JOIN corporativo.relacionamento_pessoa relacionamento " +
				"	ON coordenador.id_relacionamento = relacionamento.id_relacionamento " +
				"JOIN corporativo.papel_pessoa subPapel " +
				"	ON relacionamento.id_sub_papel = subPapel.id_papel_pessoa " +
				"JOIN corporativo.correio_eletronico email " +
				"	ON subPapel.id_pessoa = email.id_pessoa " +
				"WHERE coordenador.id_relacionamento_programa_ies = :idCoordenador " +
				"AND email.in_principal_finalidade = 'S'";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idCoordenador", idCoordenador);
		
		@SuppressWarnings("unchecked")
		List<String> emails = q.getResultList();
		
		if(emails != null && !emails.isEmpty())
			return emails.get(0);
		else
			return "";
	}
	
	/**
	 * Responsável por recuperar o email do coordenador
	 * 
	 * @param idCoordenador
	 * @return
	 */
	public String findEmailByRelacionamento(long idRelacionamento){
		String sql = "SELECT email.ds_correio_eletronico " +
				"FROM corporativo.relacionamento_programa_ies coordenador " +
				"JOIN corporativo.relacionamento_pessoa relacionamento " +
				"	ON coordenador.id_relacionamento = relacionamento.id_relacionamento " +
				"JOIN corporativo.papel_pessoa subPapel " +
				"	ON relacionamento.id_sub_papel = subPapel.id_papel_pessoa " +
				"JOIN corporativo.correio_eletronico email " +
				"	ON subPapel.id_pessoa = email.id_pessoa " +
				"WHERE coordenador.id_relacionamento = :idRelacionamento " +
				"AND email.in_principal_finalidade = 'S'";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idRelacionamento", idRelacionamento);
		
		@SuppressWarnings("unchecked")
		List<String> emails = q.getResultList();
		
		if(emails != null && !emails.isEmpty())
			return emails.get(0);
		else
			return "";
	}
	
	/**
	 * Responsável por realizar uma consulta geral dos {@link CoordenadorPrograma} 
	 * incluindo uma paginação
	 * 
	 * @param idInstituicao
	 * @param idPrograma
	 * @param docente
	 * @param periodoInicial
	 * @param periodoFinal
	 * @param coordenadorGeral
	 * @param paginacao
	 * @return
	 */
	
	public List<CoordenadorPrograma> findGeral(Long idInstituicao, Long idPrograma, String docente, Date periodoInicial, Date periodoFinal,
			boolean mostrarNaoVigentes, Long idModalidade, PaginacaoListagem paginacao){
		
		boolean whereInstituicao = (idInstituicao != null && idInstituicao > 0 ? true : false);
		boolean wherePrograma = (idPrograma != null && idPrograma > 0 ? true : false);
		boolean whereDocente = (docente != null && !docente.isEmpty() ? true : false);
		boolean wherePeriodo = (periodoInicial != null && periodoFinal != null ? true : false);
		boolean whereModalidade = (idModalidade != null && idModalidade > 0 ? true : false);

		String select = 	" SELECT coordenador.id_relacionamento_programa_ies, " +
                			" programaModalidade.id_programa_modalidade, " +
                			" programaModalidade.nm_programa_modalidade, " +
                			" pessoaIes.id_pessoa as id_ies, " +
                			" pessoaIes.nm_pessoa as nome_ies, " +
                			" programa.id_programa, " +
                			" programa.nm_programa, " +
                			" programa.cd_programa_ppg, " +
                			" pessoaCoord.id_pessoa, " +
                			" pessoaCoord.nm_pessoa, " +
                			" COALESCE(email.ID_CORREIO_ELETRONICO,0), " +
                			" COALESCE(email.DS_CORREIO_ELETRONICO,''), " +
                			" coordenador.dt_inicio_vigencia, " +
                			" coordenador.dt_fim_vigencia ";

		String sql	= 	" FROM   corporativo.relacionamento_programa_ies coordenador " +
						" INNER JOIN ppg_gestao.programa_ppg programa " +
						" 	ON coordenador.id_programa_snpg = programa.id_programa " +
						" INNER JOIN ppg_gestao.programa_modalidade programaModalidade " +
						"	ON programa.id_programa_modalidade = programaModalidade.id_programa_modalidade " +
						" INNER JOIN corporativo.relacionamento_pessoa relPessoa " +
						"	ON coordenador.id_relacionamento = relPessoa.id_relacionamento " +
						" INNER JOIN corporativo.papel_pessoa papelPessoaCoord " +
						"	ON relPessoa.id_sub_papel = papelPessoaCoord.id_papel_pessoa " +
						" INNER JOIN corporativo.pessoa pessoaCoord " +
						"	ON papelPessoaCoord.id_pessoa = pessoaCoord.id_pessoa  " +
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
		
		if (!mostrarNaoVigentes)
			sql += " AND ((coordenador.dt_fim_vigencia IS NULL OR coordenador.dt_fim_vigencia >= :hoje ) AND coordenador.dt_inicio_vigencia <= :hoje) ";
		
		if(wherePeriodo) {
			sql += (" AND (((coordenador.dt_inicio_vigencia BETWEEN :periodoInicial AND :periodoFinal) AND " +
					"(coordenador.dt_fim_vigencia BETWEEN :periodoInicial AND :periodoFinal)) OR " +
					"(coordenador.dt_inicio_vigencia BETWEEN :periodoInicial AND :periodoFinal) ) ");
		} else if(periodoInicial != null){
			sql += (" AND (coordenador.dt_inicio_vigencia >= :periodoInicial) ");
		} else if(periodoFinal != null){
			sql += (" AND (coordenador.dt_fim_vigencia <= :periodoFinal) ");
		}
		
		if (whereInstituicao)
			sql += " AND pessoaIes.id_pessoa = :idInstituicao ";
		
		if(whereModalidade)
			sql += (" AND programaModalidade.id_programa_modalidade = :idModalidade ");
		
		if(wherePrograma)
			sql += (" AND programa.id_programa = :idPrograma ");

		if(whereDocente)
			if(!StringUtils.isNumeric(docente.replaceAll("[.-]", ""))) {
				sql += (" AND " + SQLUtil.gerarLikeSemAcentos("pessoaCoord.nm_pessoa", ":docente") + " ");
			}else {
				sql += (" AND pessoaCoord.ds_identificador_registrado = :docente");
			}
		
		sql += (" ORDER BY programa.nm_programa ASC, coordenador.dt_inicio_vigencia DESC, " +
				" coordenador.dt_fim_vigencia DESC, pessoaCoord.nm_pessoa ASC, " +
				" email.DH_ULTIMA_ALTERACAO DESC ");
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		q.setParameter("idTipoPapel", TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA);
		q.setParameter("principal", new Character('S'));
		q.setParameter("idfinalidade", TipoFinalidadeEndereco.CONTATO);
		
		if (!mostrarNaoVigentes)
			q.setParameter("hoje", new Date(), TemporalType.DATE);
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
		
		if(whereModalidade)
			q.setParameter("idModalidade", idModalidade);
		
		if(whereDocente)
			if(!StringUtils.isNumeric(docente.replaceAll("[.-]", ""))) {
				q.setParameter("docente", "%"+docente.toUpperCase()+"%");
			}
			else {
				q.setParameter("docente",docente.replaceAll("[.-]", ""));
			}
			

		if(paginacao != null){
			
			Query count = getEntityManager().createNativeQuery("SELECT Count(distinct coordenador.id_relacionamento_programa_ies)  " + sql);
			count.setParameter("idTipoPapel", TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA);
			count.setParameter("principal", new Character('S'));
			count.setParameter("idfinalidade", TipoFinalidadeEndereco.CONTATO);
			
			if (!mostrarNaoVigentes)
				count.setParameter("hoje", new Date(), TemporalType.DATE);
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
				
			
			if(whereModalidade)
				count.setParameter("idModalidade", idModalidade);

			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<CoordenadorPrograma> coordenadores = new ArrayList<CoordenadorPrograma>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			CoordenadorPrograma coor = new CoordenadorPrograma();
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
			
			if (!coordenadores.contains(coor))
				coordenadores.add(coor);
		}
		
		return coordenadores;
	}
	
	/**
	 * Verifica se há existencia de um processamento pelo Coordenador de Programa
	 * 
	 *@return 
	 * @throws DAOException
	 */
	public boolean existeProcessamentoGeralCoodernador(long idCoordenador) throws DAOException{
		String sql =  " select COUNT(relacionamento.ID_RELACIONAMENTO_PROGRAMA_IES) "+
					   " FROM PPG_COLETA.FILA_PROCESSAMENTO fila "+
					   " JOIN CORPORATIVO.RELACIONAMENTO_PROGRAMA_IES relacionamento "+
					   		" ON fila.ID_RELACIONAMENTO_PROGRAMA_IES = "+
					   			" relacionamento.ID_RELACIONAMENTO_PROGRAMA_IES "+
					" WHERE relacionamento.ID_RELACIONAMENTO_PROGRAMA_IES= :idCoordenador ";
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idCoordenador", idCoordenador);
		Long solicitacao = ((BigDecimal)q.getSingleResult()).longValue();
		
		if(solicitacao > 0)
			return true;
		
		return false;
	}
	
	
	
	
	/**
	 * Método responsável pela consulta geral de coordenador de programa no portal público
	 * 
	 * @param idIes
	 * @param idPrograma
	 * @param nomeCoordenador
	 * @param paginacao
	 * @return
	 */
	public List<HashMap<String, Object>> consultaPUBLICO(long idIes, long idPrograma, String nomeCoordenador, PaginacaoListagem paginacao){

		String select = " SELECT distinct pessoa.id_pessoa, programa.nm_programa, programa.cd_programa_ppg, pessoa.nm_pessoa as pessoa_coordenador, email.in_principal_finalidade," +
				" email.ds_correio_eletronico, programa.id_programa, pessoa_ies.id_pessoa as pessoa_ies, email.id_correio_eletronico, coordenador.id_relacionamento_programa_ies ";

		String sql = 	"  FROM CORPORATIVO.relacionamento_programa_ies coordenador " +
				"  JOIN PPG_GESTAO.programa_ppg programa " +
				"  ON coordenador.id_programa_snpg = programa.id_programa " +
				"  JOIN CORPORATIVO.relacionamento_pessoa rel_pessoa " +
				"  ON rel_pessoa.id_relacionamento = coordenador.id_relacionamento " +
				"  JOIN CORPORATIVO.papel_pessoa super_papel " +
				"  ON rel_pessoa.id_super_papel = super_papel.id_papel_pessoa " +
				"  JOIN CORPORATIVO.pessoa pessoa_ies " +
				"  ON super_papel.id_pessoa = pessoa_ies.id_pessoa " +
				"  JOIN CORPORATIVO.papel_pessoa sub_papel " +
				"  ON sub_papel.id_papel_pessoa = rel_pessoa.id_sub_papel " +
				"  JOIN CORPORATIVO.pessoa pessoa " +
				"  ON pessoa.id_pessoa = sub_papel.id_pessoa " +
				"  JOIN PPG_GESTAO.programa_instituicao_ensino pies " +
				"  ON pies.id_programa = programa.id_programa " +
				"  LEFT JOIN CORPORATIVO.correio_eletronico email " +
				"  ON pies.id_correio_eletronico = email.id_correio_eletronico " +
				"  WHERE  ( coordenador.dt_inicio_vigencia <= :data AND " +
				"		(coordenador.dt_fim_vigencia >= :data OR coordenador.dt_fim_vigencia IS NULL) ) "+
				"	AND sub_papel.id_tipo_papel = " + TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA;

		if(idIes > 0){
			sql += " AND pies.ID_INSTITUICAO_ENSINO = :idIes ";
		}

		if (idPrograma > 0){
			sql += " AND programa.id_programa = :idPrograma ";
		}

		if (!nomeCoordenador.equals("")){
			sql += " AND " + SQLUtil.gerarLikeSemAcentos("pessoa.nm_pessoa", ":nomeCoordenador") + " ";
		}

		Query q = getEntityManager().createNativeQuery(select + sql);

		if (idIes > 0)
			q.setParameter("idIes", idIes);
		if (idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		if (!nomeCoordenador.equals(""))
			q.setParameter("nomeCoordenador", "%"+nomeCoordenador.toUpperCase()+"%");
		q.setParameter("data", new Date(), TemporalType.DATE);



		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(pessoa.id_pessoa) " + sql);


			if (idIes > 0)
				count.setParameter("idIes", idIes);
			if (idPrograma > 0)
				count.setParameter("idPrograma", idPrograma);
			if (!nomeCoordenador.equals(""))
				count.setParameter("nomeCoordenador", "%"+nomeCoordenador.toUpperCase()+"%");
			count.setParameter("data", new Date(), TemporalType.DATE);

			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));

			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}

		List<HashMap<String, Object>> coordenadores = new ArrayList<HashMap<String, Object>>();

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();

		for (Object[] obj : lista){
			int i = 0;
			// Indica se o coordenador ja foi adicionado na lista
			boolean jaTem = false;
			for (HashMap<String, Object> coordenador : coordenadores){
				if (((BigDecimal)obj[i]).longValue() == ((BigDecimal)coordenador.get("idCoordenador")).longValue())
					jaTem = true;
			}	
			if (!jaTem){
				HashMap<String, Object> mapa = new HashMap<String, Object>();
				mapa.put("idCoordenador", (obj[i++]));
				mapa.put("nomePrograma", obj[i++]);
				mapa.put("codigoPrograma", obj[i++]);
				mapa.put("nomeCoordenador", obj[i++]);
				char isPrincipal = 'N';
				if (obj[i] != null)
					isPrincipal = (char) obj[i];
				//So insere o email caso ele seja o principal
				/*
				if (isPrincipal == 'S'){
					mapa.put("isEmailPrincipal", obj[i++]);
					mapa.put("email", obj[i++]);
				} else
					i = i + 2;
				 */
				mapa.put("isEmailPrincipal", obj[i++]);
				mapa.put("email", obj[i++]);

				mapa.put("idPrograma", obj[i++]);
				mapa.put("idIes", obj[i++]);
				if (isPrincipal == 'S')
					mapa.put("idEmail", obj[i++]);
				else
					i++;
				mapa.put("idRelProgIes", obj[i++]);

				coordenadores.add(mapa);
			} else {
				// Se o coordenador ja tiver sido adicionado na lista, verificar se o email da consulta é principal
				i = 4;
				char isPrincipal = (char) obj[i];
				HashMap<String, Object> mapa = new HashMap<String, Object>();
				if (isPrincipal == 'S'){
					for (HashMap<String, Object> coordenador : coordenadores){
						if (((BigDecimal)obj[0]).longValue() == ((BigDecimal)coordenador.get("idCoordenador")).longValue())
							mapa = coordenador;
					}		
					mapa.put("isEmailPrincipal", obj[i++]);
					mapa.put("email", obj[i++]);
					i = 8;
					mapa.put("idEmail", obj[i++]);
				}
			}
		}

		return coordenadores;
	}


	/**
	 * Método responável por retornar o coordenador de programa no portal público
	 * 
	 * @param idCoordenador
	 * @param idPrograma
	 * @param idIes
	 * @param idEmail
	 * @param idRelProgIes
	 * @return
	 */
	public HashMap<String, Object> findCoordenadorProgramaPUBLICO(long idCoordenador, long idPrograma, long idIes, long idEmail, long idRelProgIes){

		String select = " SELECT distinct pessoa_coordenador.id_pessoa, " +
				" pessoa_coordenador.nm_pessoa as nome_coordenador, COALESCE(bolsa.categoria, '-') as bolsa, " +
				" pais.nm_nacionalidade, " +
				" email.ds_correio_eletronico, " +
				" rel_prog_ies.dt_inicio_vigencia, " +
				" rel_prog_ies.dt_fim_vigencia, " +
				" pessoaies.nm_pessoa as nome_ies, " +
				" programa.nm_programa, " +
				" programa.cd_programa_ppg, " +
				" endereco.nr_cep, " +
				" endereco.ds_logradouro, " +
				" endereco.ds_numero_endereco, " +
				" endereco.ds_complemento, " +
				" endereco.nm_bairro, " +
				" municipio.nm_municipio, " +
				" telFax.cd_area, " +
				" telFax.nr_telefone, " +
				" url.ds_url";


		String sql =" FROM CORPORATIVO.pessoa pessoa_coordenador " +
				" JOIN CORPORATIVO.pais pais " +
				" ON pessoa_coordenador.id_pais = pais.id_pais " +
				" JOIN PPG_GESTAO.programa_ppg programa " +
				" ON programa.id_programa = :idPrograma " +
				" JOIN CORPORATIVO.instituicao_ensino ies " +
				" ON ies.id_instituicao_ensino = :idIes " +
				" LEFT JOIN CORPORATIVO.correio_eletronico email " +
				" ON email.id_correio_eletronico = :idEmail " +
				" JOIN CORPORATIVO.relacionamento_programa_ies rel_prog_ies " +
				" ON rel_prog_ies.id_relacionamento_programa_ies = :idRelProgIes " +
				" JOIN CORPORATIVO.pessoa pessoaies " +
				" ON pessoaies.id_pessoa = ies.id_instituicao_ensino " +
				" JOIN CORPORATIVO.endereco_fisico endereco " +
				" ON endereco.id_pessoa = pessoaies.id_pessoa " +
				" JOIN CORPORATIVO.municipio municipio " +
				" ON endereco.id_municipio = municipio.id_municipio " +
				" JOIN ppg_gestao.programa_instituicao_ensino prog_ies " +
				" ON prog_ies.id_programa = programa.id_programa " +
				" JOIN ppg_gestao.prog_instituicao_ensino_tel prog_ies_tel " +
				" ON prog_ies_tel.id_programa_instituicao_ensino = prog_ies.id_programa_instituicao_ensino " +
				" JOIN corporativo.telefone telFax " +
				" ON prog_ies_tel.id_telefone = telFax.id_telefone " +
				" JOIN CORPORATIVO.endereco_url url " +
				" ON url.id_endereco_url = prog_ies.id_endereco_url " +
				
				//Bolsa de Produtividade e Pesquisa
				" LEFT JOIN corporativo.identificador_registrado ir ON ir.id_pessoa = pessoa_coordenador.id_pessoa " + 
				" LEFT JOIN sac_legado.sica_dados_pessoais dados_pessoais ON dados_pessoais.documento = ir.ds_identificador_registrado " +
				" LEFT JOIN sac_legado.sica_bolsa bolsa ON bolsa.identificador = dados_pessoais.identificador " +
				
				" WHERE pessoa_coordenador.id_pessoa = :idCoordenador " +
				" AND endereco.in_principal_finalidade = 'S' " +
				" AND endereco.id_finalidade_endereco = :finalidadeEndereco " +
				" AND ir.ID_TIPO_IDENTIFICADOR IN " + SQLUtil.gerarStringIn(TipoIdentificadorRegistrado.CPF, TipoIdentificadorRegistrado.PASSAPORTE);

		Query q = getEntityManager().createNativeQuery(select + sql);

		q.setParameter("idCoordenador", idCoordenador);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idIes", idIes);
		q.setParameter("idEmail", idEmail);
		q.setParameter("idRelProgIes", idRelProgIes);
		q.setParameter("finalidadeEndereco", TipoFinalidadeEndereco.COMERCIAL );

		@SuppressWarnings("unchecked")
		List<Object[]> lista =  q.getResultList();

		HashMap<String, Object> coordenador = new HashMap<String, Object>();

		if (!lista.isEmpty()){
			Object[] obj = lista.get(0);
			int i = 0;
			coordenador.put("idCoordenador", ((BigDecimal)obj[i++]).longValue());
			coordenador.put("nomeCoordenador", obj[i++]);
			coordenador.put("bolsa", obj[i++]);
			coordenador.put("nacionalidade", obj[i++]);
			if (obj[i] != null)
				coordenador.put("email", obj[i]);
			else
				coordenador.put("email", "-");
			i++;
			coordenador.put("dtInicio", obj[i++]);
			coordenador.put("dtFim", obj[i++]);
			coordenador.put("nomeIes", obj[i++]);
			coordenador.put("nomePrograma", obj[i++]);
			coordenador.put("codPrograma", obj[i++]);
			coordenador.put("cep", obj[i++]);
			coordenador.put("logradouro", obj[i++]);
			coordenador.put("numero", obj[i++]);
			coordenador.put("complemento", obj[i++]);
			coordenador.put("bairro", obj[i++]);
			coordenador.put("municipio", obj[i++]);
			coordenador.put("cdAreaFax", obj[i++]);
			coordenador.put("nrTelFax", obj[i++]);
			coordenador.put("url", obj[i++]);
		}

		return coordenador;
	}
	
	/**
	 * Responsável por recuperar o {@link CorreioEletronico} principal do Programa no portal público
	 * 
	 * @param idPessoa
	 * @return
	 */
	public String findEmailProgramaPUBLICO(long idPrograma, long idIes){
		try {
			String sql = " select email.DS_CORREIO_ELETRONICO "+ 
		                " from ppg_gestao.programa_ppg programa " +
					" JOIN ppg_gestao.programa_instituicao_ensino pies "+
					" ON pies.id_programa = programa.id_programa " +
					" LEFT JOIN corporativo.correio_eletronico email "+
					" ON pies.id_correio_eletronico = email.id_correio_eletronico " +
					" where programa.id_programa =:idPrograma "+ 
                    " and pies.ID_INSTITUICAO_ENSINO =:idIes "+
					" ORDER BY email.dh_ultima_alteracao DESC ";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idPrograma", idPrograma);
			q.setParameter("idIes", idIes);
			q.setMaxResults(1);
			
			String email = (String)q.getSingleResult();
			
			return email;
		} catch (NoResultException e) {
			return "";
		}
	}
	
	public List<HashMap<String, Object>> findTelefonesPUBLICO(long idPrograma,long idIes){

		String sql = " SELECT DISTINCT tel.cd_area, tel.nr_telefone, tel.ds_ramal " +
				" FROM   ppg_gestao.programa_instituicao_ensino pies " +
				" LEFT JOIN ppg_gestao.prog_instituicao_ensino_tel progIesTel "+
				"  ON progiestel.id_programa_instituicao_ensino = pies.id_programa_instituicao_ensino "+
				" LEFT JOIN corporativo.telefone tel "+
				" ON progiestel.id_telefone = tel.id_telefone "+
				"  WHERE  pies.id_programa = :idPrograma "+
				" AND tel.nr_telefone !='-' "+
				" AND tel.cd_area !='-' "+
				" AND pies.ID_INSTITUICAO_ENSINO=:idIes ";

		Query q = getEntityManager().createNativeQuery(sql);

		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idIes", idIes);
		
		List<HashMap<String, Object>> telefones = new ArrayList<HashMap<String, Object>>();

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();

		for (Object[] obj : lista){
			HashMap<String, Object> mapa = new HashMap<String, Object>();
			mapa.put("ddd", obj[0]);
			mapa.put("numero", obj[1]);
			mapa.put("ramal", obj[2]);
			if(!telefones.contains(mapa))
				telefones.add(mapa);
		}

		return telefones;
	}

	/**
	 * Recupera o {@link CoordenadorPrograma} atual de acordo com a pessoa, desde que 
	 * esteja no período vigente
	 * 
	 * @param idPrograma
	 * @param idIes
	 * @return
	 * @throws DAOException
	 */
	public CoordenadorPrograma findCoordenadorProgramaVigenteByPessoa(long idPessoa) throws DAOException{
		
		String sql = "SELECT cp.id_relacionamento_programa_ies, cp.st_situacao, cp.dt_inicio_vigencia, cp.dt_fim_vigencia, " +
				"cp.ds_observacao, relacionamento.id_relacionamento, subPapel.id_papel_pessoa AS idSubPapel, pessoa.id_pessoa AS idPessoa, " +
				"pessoa.nm_pessoa AS nomePessoa, pessoa.ds_identificador_registrado, superPapel.id_papel_pessoa AS idSuperPapel, " +
				"pessoaIes.id_pessoa AS idPessoaIes, pessoaIes.nm_pessoa AS nomeIes, programa.id_programa, programa.nm_programa, " +
				"programa.cd_programa_snpg, programa.cd_programa_ppg, areaConhecimento.id_area_conhecimento, areaConhecimento.nm_area_conhecimento " +
				"FROM corporativo.relacionamento_programa_ies cp " +
				"JOIN ppg_gestao.programa_ppg programa " +
				"	ON cp.id_programa_snpg = programa.id_programa " +
				"JOIN corporativo.area_conhecimento areaConhecimento " +
				"	ON programa.id_area_conhecimento_atual = areaConhecimento.id_area_conhecimento " +
				"JOIN corporativo.relacionamento_pessoa relacionamento " +
				"	ON cp.id_relacionamento = relacionamento.id_relacionamento " +
				"JOIN corporativo.relacionamento_ocorrencia ocorrencia " +
				"	ON relacionamento.id_relacionamento = ocorrencia.id_relacionamento " +
				"JOIN corporativo.papel_pessoa subPapel " +
				"	ON relacionamento.id_sub_papel = subPapel.id_papel_pessoa " +
				"JOIN corporativo.pessoa pessoa " +
				"	ON subPapel.id_pessoa = pessoa.id_pessoa " +
				"JOIN corporativo.tipo_papel_pessoa tipoPapel " +
				"	ON subPapel.id_tipo_papel = tipoPapel.id_tipo_papel " +
				"JOIN corporativo.papel_pessoa superPapel " +
				"	ON relacionamento.id_super_papel = superPapel.id_papel_pessoa " +
				"JOIN corporativo.pessoa pessoaIes " +
				"	ON superPapel.id_pessoa = pessoaIes.id_pessoa " +
				"WHERE pessoa.id_pessoa = :idPessoa " +
				" AND cp.dt_inicio_vigencia <= sysdate " +
				" AND ( " +
				"	TRUNC(cp.dt_fim_vigencia) >= TRUNC(SYSDATE)" +
				"	OR cp.dt_fim_vigencia IS NULL " +
				" ) " +
				" AND (ocorrencia.dt_fim_relacionamento IS NULL) " +
				" AND " + SQLUtil.gerarStringIn("tipoPapel.id_tipo_papel", 	TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA, 
																			TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA_LOCAL);
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPessoa", idPessoa);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			CoordenadorPrograma cp = new CoordenadorPrograma();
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
	
	public String findCoordenadorByPessoa(long idPessoa) throws DAOException{
		List<Long> tiposIds = new ArrayList<Long>();
		tiposIds.add(TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_AREA);
		tiposIds.add(TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA);
		tiposIds.add(TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA_LOCAL);
		
		String sql = " SELECT CASE WHEN pessoa.id_pessoa = area.id_pessoa_adjunto THEN 'Coordenador Adjunto' " +
				" WHEN pessoa.id_pessoa = area.id_pessoa_adjunto_profis  THEN 'Coordenador Profissional' " +
				" WHEN pessoa.id_pessoa = area.id_pessoa_coordenador  THEN 'Coordenador' " +
				" ELSE tpp.DS_TIPO_PAPEL END as ds_tipo_papel " +
				" FROM CORPORATIVO.pessoa pessoa " + 
				" INNER JOIN CORPORATIVO.PAPEL_PESSOA pp ON (pp.ID_PESSOA = pessoa.ID_PESSOA) " +				
				" INNER JOIN corporativo.tipo_papel_pessoa tpp ON tpp.id_tipo_papel = pp.id_tipo_papel " +
				" LEFT JOIN corporativo.area_avaliacao area ON pessoa.id_pessoa = area.id_pessoa_coordenador AND area.ID_AREA_AVALIACAO <> 99 " +  	
				" 	OR pessoa.id_pessoa = area.id_pessoa_adjunto OR pessoa.id_pessoa = area.id_pessoa_adjunto_profis  " +
				"  WHERE pessoa.id_pessoa=:idPessoa AND tpp.ID_TIPO_PAPEL IN (" +
					TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_AREA + "," + TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA + "," +
					TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA_LOCAL + ")" ;
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPessoa", idPessoa);
		
		String resultado = "";
		try {
			resultado = (String) q.getSingleResult();
		}catch (NoResultException e) {
			// TODO: handle exception
		}
		return resultado;
	}																	  
	/**
	 * Responsável por recuperar o {@link CorreioEletronico} principal do coordenador dos programas
	 * 
	 * @return
	 */
	public Map<Programa,String> findEmailPrincipalByPrograma(List<Long> idsPrograma){
			String sql = " 	SELECT coordenador.ID_PROGRAMA_SNPG, email.DS_CORREIO_ELETRONICO" +
						 " FROM CORPORATIVO.RELACIONAMENTO_PROGRAMA_IES coordenador" +
						 " 	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = coordenador.ID_PROGRAMA_SNPG " + 
						 " 	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA" + 
						 " 	JOIN PPG_GESTAO.PROGRAMA_IES_PERIODO periodoPpgIes ON periodoPpgIes.ID_PROGRAMA_IES_PERIODO = programaIes.ID_PROGRAMA_IES_PERIODO" + 
						 " 	JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = coordenador.id_relacionamento" + 
						 " 	JOIN corporativo.papel_pessoa super_papel ON super_papel.id_papel_pessoa = rel_pessoa.id_super_papel" + 
						 " 	JOIN corporativo.papel_pessoa sub_papel ON sub_papel.id_papel_pessoa = rel_pessoa.id_sub_papel" + 
						 " 	JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = sub_papel.id_pessoa" + 
						 " 	LEFT JOIN corporativo.CORREIO_ELETRONICO email ON email.ID_PESSOA = pessoa.ID_PESSOA " + 
						 " 	AND email.ID_FINALIDADE_ENDERECO = :contato AND email.IN_PRINCIPAL_FINALIDADE = :principal " + 
						 " WHERE programaIes.IN_IES_PRINCIPAL = 1 " + 
						 " 	AND " + SQLUtil.gerarStringIn("programa.ID_PROGRAMA", idsPrograma) +
						 " 	AND super_papel.ID_PESSOA = programaIes.ID_INSTITUICAO_ENSINO" + 
						 " 	AND coordenador.dt_inicio_vigencia <= :hoje" + 
						 " 	AND ( coordenador.dt_fim_vigencia >= :hoje OR coordenador.dt_fim_vigencia IS NULL ) " + 
						 " 	AND ( periodoPpgIes.DH_FIM IS NULL OR TRUNC(periodoPpgIes.DH_FIM) >= :hoje)";
						 		
			Query q = getEntityManager().createNativeQuery(sql);
			
			q.setParameter("contato", TipoFinalidadeEndereco.CONTATO);
			q.setParameter("principal", new Character('S'));
			q.setParameter("hoje", new Date(),TemporalType.DATE);
			
			Map<Programa,String> resultado = new HashMap<Programa, String>();
			
			List<Object[]> lista = q.getResultList();
			
			for (Object[] obj : lista){
				Programa p = new Programa(parseLong(obj[0]));
				if (!resultado.containsKey(p))
					resultado.put(p, parseString(obj[1]));
			}
			
			return resultado;
	}
	
	/**
	 * Retorna o coordenador principal do programa. 
	 * Contem o identificador da entida, identificador e nome da pessoa e correio eletronico.
	 * 
	 * @param idPrograma
	 * @return
	 */
	public CoordenadorPrograma findPrincipalByPrograma(long idPrograma){
		String sql = " SELECT cord_prog.ID_RELACIONAMENTO_PROGRAMA_IES," +
					 "		  pessoa.ID_PESSOA," +
					 "		  pessoa.NM_PESSOA," +
					 "		  pessoa.DS_IDENTIFICADOR_REGISTRADO," +
					 "		  email.ID_CORREIO_ELETRONICO," +
					 "		  email.DS_CORREIO_ELETRONICO" +
					 " FROM corporativo.relacionamento_programa_ies cord_prog " +
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = cord_prog.ID_PROGRAMA_SNPG" +
					 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 "	JOIN PPG_GESTAO.PROGRAMA_IES_PERIODO periodoPpgIes ON periodoPpgIes.ID_PROGRAMA_IES_PERIODO = programaIes.ID_PROGRAMA_IES_PERIODO " +
					 "	JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = cord_prog.id_relacionamento " +
					 "	JOIN corporativo.papel_pessoa super_papel ON super_papel.id_papel_pessoa = rel_pessoa.id_super_papel " +
					 "	JOIN corporativo.papel_pessoa sub_papel ON sub_papel.id_papel_pessoa = rel_pessoa.id_sub_papel " +
					 "	JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = sub_papel.id_pessoa " +
					 "	LEFT JOIN corporativo.CORREIO_ELETRONICO email ON email.ID_PESSOA = pessoa.ID_PESSOA" +
					 "		AND email.ID_FINALIDADE_ENDERECO = :contato AND email.IN_PRINCIPAL_FINALIDADE = :finalidade " +
					 " WHERE programaIes.IN_IES_PRINCIPAL = :principal" +
					 "	AND programa.ID_PROGRAMA = :programa " +
					 "	AND super_papel.ID_PESSOA = programaIes.ID_INSTITUICAO_ENSINO " +
					 "	AND cord_prog.dt_inicio_vigencia <= :hoje " +
					 "	AND ( cord_prog.dt_fim_vigencia >= :hoje OR cord_prog.dt_fim_vigencia IS NULL )" +
					 "	AND ( periodoPpgIes.DH_FIM IS NULL OR TRUNC(periodoPpgIes.DH_FIM) >= :hoje)" + 
					 "  AND sub_papel.id_tipo_papel = " + TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA;
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("contato", TipoFinalidadeEndereco.CONTATO);
		q.setParameter("finalidade", new Character('S'));
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("programa", idPrograma);
		q.setParameter("hoje", new Date(), TemporalType.DATE);
		
		List<Object[]> result = q.getResultList();
		CoordenadorPrograma coordenador = new CoordenadorPrograma();
		coordenador.inicializaDados();
		for (Object[] obj : result){
			int i = 0;
			
			coordenador.setId(parseLong(obj[i++]));
			coordenador.getRelacionamento().getSubPapel().getPessoa().setId(parseLong(obj[i++]));
			coordenador.getRelacionamento().getSubPapel().getPessoa().setNmPessoa(parseString(obj[i++]));
			coordenador.getRelacionamento().getSubPapel().getPessoa().setDsIdentificadorRegistrado(parseString(obj[i++]));
			coordenador.getRelacionamento().getSubPapel().getPessoa().setCorreioEletronico(new CorreioEletronico());
			coordenador.getRelacionamento().getSubPapel().getPessoa().getCorreioEletronico().setId(parseLong(obj[i++]));
			coordenador.getRelacionamento().getSubPapel().getPessoa().getCorreioEletronico().setDsCorreioEletronico(parseString(obj[i++]));
			
		}
		
		return coordenador;
	}
	
	/**
	 * Retorna os coordenador principal dos programas. 
	 * Contem o identificador da entida, identificador e nome da pessoa e correio eletronico.
	 * 
	 * @param idPrograma
	 * @return
	 */
	public Map<Programa,CoordenadorPrograma> findPrincipalByPrograma(List<Long> idsPrograma){
		String sql = " SELECT cord_prog.ID_RELACIONAMENTO_PROGRAMA_IES," +
					 "		  programa.ID_PROGRAMA, " +
					 "		  pessoa.ID_PESSOA," +
					 "		  pessoa.NM_PESSOA," +
					 "		  pessoa.DS_IDENTIFICADOR_REGISTRADO," +
					 "		  email.ID_CORREIO_ELETRONICO," +
					 "		  email.DS_CORREIO_ELETRONICO" +
					 " FROM corporativo.relacionamento_programa_ies cord_prog " +
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = cord_prog.ID_PROGRAMA_SNPG" +
					 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA" +
					 "	JOIN PPG_GESTAO.PROGRAMA_IES_PERIODO periodoPpgIes ON periodoPpgIes.ID_PROGRAMA_IES_PERIODO = programaIes.ID_PROGRAMA_IES_PERIODO " +
					 "	JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = cord_prog.id_relacionamento " +
					 "	JOIN corporativo.papel_pessoa super_papel ON super_papel.id_papel_pessoa = rel_pessoa.id_super_papel " +
					 "	JOIN corporativo.papel_pessoa sub_papel ON sub_papel.id_papel_pessoa = rel_pessoa.id_sub_papel " +
					 "	JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = sub_papel.id_pessoa " +
					 "	LEFT JOIN corporativo.CORREIO_ELETRONICO email ON email.ID_PESSOA = pessoa.ID_PESSOA" +
					 "		AND email.ID_FINALIDADE_ENDERECO = :contato AND email.IN_PRINCIPAL_FINALIDADE = :finalidade " +
					 " WHERE programaIes.IN_IES_PRINCIPAL = :principal" +
					 "	AND " +SQLUtil.gerarStringIn("programa.ID_PROGRAMA", idsPrograma)+
					 "	AND super_papel.ID_PESSOA = programaIes.ID_INSTITUICAO_ENSINO " +
					 "	AND cord_prog.dt_inicio_vigencia <= :hoje " +
					 "	AND ( cord_prog.dt_fim_vigencia >= :hoje OR cord_prog.dt_fim_vigencia IS NULL )" +
					 "	AND ( periodoPpgIes.DH_FIM IS NULL OR TRUNC(periodoPpgIes.DH_FIM) >= :hoje)";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("contato", TipoFinalidadeEndereco.CONTATO);
		q.setParameter("finalidade", new Character('S'));
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("hoje", new Date(), TemporalType.DATE);
		
		List<Object[]> result = q.getResultList();
		Map<Programa,CoordenadorPrograma> resultado = new HashMap<Programa,CoordenadorPrograma>();
		
		for (Object[] obj : result){
			int i = 0;
			
			CoordenadorPrograma coordenador = new CoordenadorPrograma();
			coordenador.inicializaDados();
			coordenador.setId(parseLong(obj[i++]));
			coordenador.setPrograma(new Programa(parseLong(obj[i++])));
			coordenador.getRelacionamento().getSubPapel().getPessoa().setId(parseLong(obj[i++]));
			coordenador.getRelacionamento().getSubPapel().getPessoa().setNmPessoa(parseString(obj[i++]));
			coordenador.getRelacionamento().getSubPapel().getPessoa().setDsIdentificadorRegistrado(parseString(obj[i++]));
			coordenador.getRelacionamento().getSubPapel().getPessoa().setCorreioEletronico(new CorreioEletronico());
			coordenador.getRelacionamento().getSubPapel().getPessoa().getCorreioEletronico().setId(parseLong(obj[i++]));
			coordenador.getRelacionamento().getSubPapel().getPessoa().getCorreioEletronico().setDsCorreioEletronico(parseString(obj[i++]));
			
			if (!resultado.containsKey(coordenador.getPrograma()))
				resultado.put(coordenador.getPrograma(), coordenador);
		}
		
		return resultado;
	}
	
	public List<String> findEmailsAllCoordenadores() {
		
		String sql = " SELECT email.ID_PESSOA, email.DS_CORREIO_ELETRONICO" + 
				"    FROM corporativo.relacionamento_pessoa relPessoa " + 
				"        JOIN corporativo.papel_pessoa papelPessoa ON relPessoa.id_sub_papel = papelPessoa.id_papel_pessoa" + 
				"        JOIN CORPORATIVO.CORREIO_ELETRONICO email ON (email.ID_PESSOA = papelPessoa.ID_PESSOA" + 
				"            AND email.IN_PRINCIPAL_FINALIDADE = :principal" + 
				"            AND email.id_finalidade_endereco  = :finalidade )" + 
				"    WHERE (" + 
				"        EXISTS (SELECT 1 FROM corporativo.relacionamento_programa_ies coordenador " + 
				"                WHERE coordenador.id_relacionamento = relPessoa.id_relacionamento" + 
				"                    AND (coordenador.dt_fim_vigencia   IS NULL" + 
				"                        OR coordenador.dt_fim_vigencia      >= :hoje )" + 
				"                        AND coordenador.dt_inicio_vigencia  <= :hoje)" +  
				"    )";
		
		
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("principal", 'S');
		q.setParameter("finalidade", TipoFinalidadeEndereco.CONTATO);
		q.setParameter("hoje", new Date(), TemporalType.DATE);
		
		List<String> emails = new ArrayList<>();
		
		List<Object[]> list = q.getResultList();
		
		for(Object[] obj : list) {
			int i = 0;
			
			long id = parseLong(obj[i++]);
			String email = parseString(obj[i++]);
			
			emails.add(email);
		}
		
		return emails;
	}


	/**
	 * Recupera o CoordenadorPrograma atual de acordo com o programa e e IES, desde que
	 * esteja no período vigente
	 *
	 * @param idPrograma
	 * @param idIes
	 * @return
	 * @throws DAOException
	 */
	public CoordenadorPrograma findCoordenadorProgramaVigenteByProgramaEIes(long idPrograma, long idIes, long idPessoaIes) throws DAOException{

		String sql = "SELECT distinct cp.id_relacionamento_programa_ies, cp.st_situacao, cp.dt_inicio_vigencia, cp.dt_fim_vigencia, " +
				"cp.ds_observacao, relacionamento.id_relacionamento, subPapel.id_papel_pessoa AS idSubPapel, pessoa.id_pessoa AS idPessoa, " +
				"pessoa.nm_pessoa AS nomePessoa, pessoa.ds_identificador_registrado, superPapel.id_papel_pessoa AS idSuperPapel, " +
				"pessoaIes.id_pessoa AS idPessoaIes, pessoaIes.nm_pessoa AS nomeIes, programa.id_programa, programa.nm_programa, " +
				"programa.cd_programa_snpg, programa.cd_programa_ppg, areaConhecimento.id_area_conhecimento, areaConhecimento.nm_area_conhecimento," +
				"ocorrencia.ID_RELACIONAMENTO_OCORRENCIA, ocorrencia.DT_INICIO_RELACIONAMENTO, ocorrencia.DT_FIM_RELACIONAMENTO " +
				"FROM corporativo.relacionamento_programa_ies cp " +
				"JOIN ppg_gestao.programa_ppg programa " +
				"	ON cp.id_programa_snpg = programa.id_programa " +
				"JOIN corporativo.area_conhecimento areaConhecimento " +
				"	ON programa.id_area_conhecimento_atual = areaConhecimento.id_area_conhecimento " +
				"JOIN corporativo.relacionamento_pessoa relacionamento " +
				"	ON cp.id_relacionamento = relacionamento.id_relacionamento " +
				"JOIN corporativo.relacionamento_ocorrencia ocorrencia " +
				"	ON relacionamento.id_relacionamento = ocorrencia.id_relacionamento " +
				"JOIN PPG_ONLINE.PARTICIPANTE_PPG_IES partProgIes  " +
				"	ON partProgIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
				"JOIN ppg_gestao.programa_instituicao_ensino programaIes " +
				"	ON partProgIes.id_programa_instituicao_ensino = programaIes.id_programa_instituicao_ensino " +
				"JOIN corporativo.papel_pessoa subPapel " +
				"	ON relacionamento.id_sub_papel = subPapel.id_papel_pessoa " +
				"JOIN corporativo.pessoa pessoa " +
				"	ON subPapel.id_pessoa = pessoa.id_pessoa " +
				"JOIN corporativo.tipo_papel_pessoa tipoPapel " +
				"	ON subPapel.id_tipo_papel = tipoPapel.id_tipo_papel " +
				"JOIN corporativo.papel_pessoa superPapel " +
				"	ON relacionamento.id_super_papel = superPapel.id_papel_pessoa " +
				"JOIN corporativo.pessoa pessoaIes " +
				"	ON superPapel.id_pessoa = pessoaIes.id_pessoa " +
				"WHERE programa.ID_PROGRAMA = :idPrograma " +
				" AND partProgIes.ID_PROGRAMA_INSTITUICAO_ENSINO = :idIes " +
				" AND pessoaIes.id_pessoa = :idPessoaIes " +
				" AND cp.dt_inicio_vigencia <= sysdate " +
				" AND ( " +
				"	cp.dt_fim_vigencia >= sysdate " +
				"	OR cp.dt_fim_vigencia IS NULL " +
				" ) " +
				" AND (ocorrencia.dt_fim_relacionamento IS NULL) " +
				" AND " + SQLUtil.gerarStringIn("tipoPapel.id_tipo_papel", 	TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA,
				TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA_LOCAL);

		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idIes", idIes);
		q.setParameter("idPessoaIes", idPessoaIes);

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		List<RelacionamentoOcorrencia> relacionamentoOcorrenciaList = new ArrayList<>();
		CoordenadorPrograma cp = new CoordenadorPrograma();

		for(Object[] obj : lista){
			int i = 0;

			RelacionamentoOcorrencia ro = new RelacionamentoOcorrencia();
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

			Long idRelacionamento = parseLong(obj[i++]);
			cp.getRelacionamento().setId(idRelacionamento);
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
			ro.setId(parseLong(obj[i++]));
			ro.setRelacionamento(new RelacionamentoPessoa(idRelacionamento));
			ro.setDtInicioRelacionamento(parseDate(obj[i++]));
			ro.setDtFimRelacionamento(parseDate(obj[i++]));


			relacionamentoOcorrenciaList.add(ro);
			ro.getRelacionamento().setRelacionamentosOcorrencia(relacionamentoOcorrenciaList);


		}
		cp.getRelacionamento().setRelacionamentosOcorrencia(relacionamentoOcorrenciaList);


		return cp;
	}
	
		
	
}