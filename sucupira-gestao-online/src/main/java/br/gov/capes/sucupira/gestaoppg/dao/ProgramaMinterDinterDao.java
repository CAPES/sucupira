package br.gov.capes.sucupira.gestaoppg.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.persistence.NoResultException;
import javax.persistence.Query;
import javax.persistence.TemporalType;

import org.apache.commons.lang.ArrayUtils;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dao.IProgramaMinterDinterDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.EnderecoFisico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Municipio;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.Telefone;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.Uf;
import br.gov.capes.sucupira.coletaonline.dominio.Turma;
import br.gov.capes.sucupira.gestaoppg.dominio.HistoricoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterInstituicao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.HistoricoSolicitacaoDao;

/**
 * Responsável realizar as consultas que diz respeito ao Programas Interinstitucionais.
 * 
 * @author Thalisson Muriel
 *
 */
public class ProgramaMinterDinterDao extends GenericDao implements IProgramaMinterDinterDao{

    @Inject
    HistoricoSolicitacaoDao historicoSolicitacaoDao;
	
	/**
	 * Verifica se existe um programa minter/dinter em vigência para as mesmas instituições de ensino
	 * 
	 * @param idProgramaMinterDinter
	 * @param idProgramaIes
	 * @param idIesReceptora
	 * @param integer 
	 * @return
	 */
	public boolean existePrograma(long idProgramaMinterDinter, long idProgramaIes, List<Long> idIesReceptoras, Integer tipo, String cdProposta){
		try {
			String sql = " SELECT COUNT(md.ID_MINTER_DINTER) " +
					" FROM PPG_GESTAO.MINTER_DINTER md " +
					" 	JOIN PPG_GESTAO.MINTER_DINTER_INSTITUICAO mdIns ON mdIns.ID_MINTER_DINTER = md.ID_MINTER_DINTER " +
					" WHERE (md.DT_FIM IS NULL OR md.DT_FIM >= :hoje) " + 
					" 	AND md.ID_PROGRAMA_INSTITUICAO_ENSINO = :idProgramaIes " + 
					" 	AND " + SQLUtil.gerarStringIn("mdIns.ID_PESSOA_JURIDICA", idIesReceptoras) + " " +
					"	AND md.ID_TIPO_MINTER_DINTER = :tipo " +
					" 	AND md.CD_PROPOSTA = :cdProposta ";
			
			if(idProgramaMinterDinter > 0)
				sql += " AND md.ID_MINTER_DINTER != :idProgramaMinterDinter";
			
			Query q = getEntityManager().createNativeQuery(sql);
			
			q.setParameter("hoje", new Date(), TemporalType.DATE);
			q.setParameter("idProgramaIes", idProgramaIes);
			q.setParameter("tipo", tipo);
			q.setParameter("cdProposta", cdProposta);
			
			if(idProgramaMinterDinter > 0)
				q.setParameter("idProgramaMinterDinter", idProgramaMinterDinter);
			
			Long programas = parseLong(q.getSingleResult());
			
			if(programas > 0)
				return true;
			else
				return false;
		} catch (NoResultException e) {
			return false;
		}
	}
	
	/**
	 *
	 */
	public boolean existeByProgramaIes(long idProgramaIes) {
		String sql = " SELECT COUNT(md.ID_MINTER_DINTER) " +
                "      FROM PPG_GESTAO.MINTER_DINTER md " +
                "      WHERE md.ID_PROGRAMA_INSTITUICAO_ENSINO = :idProgramaIes ";

        sql += " AND ((md.DT_INICIO is not null AND md.DT_FIM is not null AND md.DT_INICIO <> md.DT_FIM) "
        		+ " OR (md.DT_INICIO is null AND md.DT_FIM is null) "
        		+ " OR (md.DT_INICIO is null OR md.DT_FIM is null)) "; // Segundo a DAV, estes minter dinter com data início igual a data fim nunca existiu - Significa cancelados.
        
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idProgramaIes", idProgramaIes);
		
		Long programas = parseLong(q.getSingleResult());
		
		if(programas > 0)
			return true;
		else
			return false;
	}
	
	/**
	 * Busca um {@link ProgramaMinterDinter} de acordo com a {@link Turma}
	 * @param idTurma
	 * @return
	 */
	public ProgramaMinterDinter findByTurma(long idTurma){
		
		String sql = " SELECT minter_dinter.id_minter_dinter, " +
					 " minter_dinter.dt_inicio, minter_dinter.dt_fim " +
					 
					 " FROM ppg_online.turma turma " +
					 " JOIN ppg_gestao.minter_dinter minter_dinter ON minter_dinter.id_minter_dinter = turma.id_minter_dinter " +
					 
					 " WHERE turma.id_turma = :idTurma ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idTurma", idTurma);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			ProgramaMinterDinter pmd = new ProgramaMinterDinter();
			pmd.setId(parseLong(obj[i++]));
			pmd.setInicio(parseDate(obj[i++]));
			pmd.setFim(parseDate(obj[i++]));
			
			return pmd;
		}
		
		return null;
	}
	
	/**
	 * Método que retorna os programas minter/dinter de um programa
	 * @param idPrograma
	 * @return
	 */
	public List<ProgramaMinterDinter> findByPrograma(long idPrograma, Boolean temInicio){
		
		String sql = " SELECT progMD.ID_MINTER_DINTER, progMD.ID_TIPO_MINTER_DINTER, prog.NM_PROGRAMA, pessoaIesProm.NM_PESSOA as iesProm, progMD.DT_INICIO, progMD.DT_FIM, progMD.cd_proposta, " +
					 "	mdInst.ID_MINTER_DINTER_INSTITUICAO, pessoaIesRec.NM_PESSOA AS nmRecep " +
					 " FROM PPG_GESTAO.MINTER_DINTER progMD " +
					 " JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO progIes on progMD.ID_PROGRAMA_INSTITUICAO_ENSINO = progIes.ID_PROGRAMA_INSTITUICAO_ENSINO " +
					 " JOIN PPG_GESTAO.PROGRAMA_PPG prog on progIes.ID_PROGRAMA = prog.ID_PROGRAMA " +
					 " JOIN CORPORATIVO.PESSOA pessoaIesProm on progIes.ID_INSTITUICAO_ENSINO = pessoaIesProm.ID_PESSOA " +
					 " JOIN PPG_GESTAO.MINTER_DINTER_INSTITUICAO mdInst ON mdInst.ID_MINTER_DINTER = progMD.ID_MINTER_DINTER " +
					 " JOIN CORPORATIVO.PESSOA pessoaIesRec on mdInst.ID_PESSOA_JURIDICA = pessoaIesRec.ID_PESSOA " +
					 " WHERE prog.ID_PROGRAMA = :idPrograma ";
		
		if (temInicio != null){
			if (!temInicio)
				sql += " AND progMD.DT_INICIO IS NULL ";
			else
				sql += " AND progMD.DT_INICIO IS NOT NULL ";
		}
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idPrograma", idPrograma);
		
		List<ProgramaMinterDinter> programas = new ArrayList<ProgramaMinterDinter>();		
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			int i = 0;
			
			ProgramaMinterDinter p = new ProgramaMinterDinter();
			p.setId(((BigDecimal) obj[i++]).longValue());
			p.setTipoPrograma(new TipoMinterDinter(((BigDecimal) obj[i++]).intValue()));
			p.setProgramaIes(new ProgramaInstituicaoEnsino());
			p.getProgramaIes().setPrograma(new Programa());
			p.getProgramaIes().getPrograma().setNome((String) obj[i++]);
			p.getProgramaIes().setInstituicaoEnsino(new InstituicaoEnsino());
			p.getProgramaIes().getInstituicaoEnsino().setNmPessoa((String) obj[i++]);
			p.setInicio((Date) obj[i++]);
			p.setFim((Date) obj[i++]);
			p.setCodigoProposta((String) obj[i++]);
			
			programas.add(p);
			
			MinterDinterInstituicao mdInst = new MinterDinterInstituicao();
			mdInst.setId(parseLong(obj[i++]));
			mdInst.getInstituicao().setNmPessoa(parseString(obj[i++]));
			
			programas.get(programas.indexOf(p)).getInstituicoes().add(mdInst);
		}
		
		return programas;
	}
	
	/**
	 * Método que retorna os programas minter/dinter de um programa
	 * @param idPrograma
	 * @return
	 */
	public List<ProgramaMinterDinter> findByProgramaSolicitacaoFim(long idPrograma, Boolean temInicio){
		
		String sql = " SELECT progMD.ID_MINTER_DINTER, progMD.ID_TIPO_MINTER_DINTER, prog.NM_PROGRAMA, pessoaIesProm.NM_PESSOA as iesProm, progMD.DT_INICIO, progMD.DT_FIM, progMD.cd_proposta, " +
					 "	mdInst.ID_MINTER_DINTER_INSTITUICAO, pessoaIesRec.NM_PESSOA AS nmRecep " +
					 " FROM PPG_GESTAO.MINTER_DINTER progMD " +
					 " JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO progIes on progMD.ID_PROGRAMA_INSTITUICAO_ENSINO = progIes.ID_PROGRAMA_INSTITUICAO_ENSINO " +
					 " JOIN PPG_GESTAO.PROGRAMA_PPG prog on progIes.ID_PROGRAMA = prog.ID_PROGRAMA " +
					 " JOIN CORPORATIVO.PESSOA pessoaIesProm on progIes.ID_INSTITUICAO_ENSINO = pessoaIesProm.ID_PESSOA " +
					 " JOIN PPG_GESTAO.MINTER_DINTER_INSTITUICAO mdInst ON mdInst.ID_MINTER_DINTER = progMD.ID_MINTER_DINTER " +
					 " JOIN CORPORATIVO.PESSOA pessoaIesRec on mdInst.ID_PESSOA_JURIDICA = pessoaIesRec.ID_PESSOA " +
					 " WHERE prog.ID_PROGRAMA = :idPrograma " + 
					 "   AND progMD.ID_MINTER_DINTER NOT IN (SELECT PROGMD.ID_MINTER_DINTER " +
					 "  FROM ppg_gestao.SOL_ALTERACAO_MINTER_DINTER samd " +
					 "  JOIN PPG_GESTAO.MINTER_DINTER progMD ON samd.ID_MINTER_DINTER = progMD.ID_MINTER_DINTER " +
					 "  JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO progIes on progMD.ID_PROGRAMA_INSTITUICAO_ENSINO = progIes.ID_PROGRAMA_INSTITUICAO_ENSINO " +
					 "  JOIN PPG_GESTAO.PROGRAMA_PPG prog on progIes.ID_PROGRAMA = prog.ID_PROGRAMA " +
					 "  JOIN ppg_gestao.solicitacao_alteracao sol ON samd.ID_SOLICITACAO = sol.ID_SOLICITACAO " +
					 "  JOIN ppg_gestao.SOL_ALTERACAO_SITUACAO sas ON sol.ID_SOL_ALT_SITUACAO_ATUAL = sas.ID_SOL_ALTERACAO_SITUACAO  " +
					 "  WHERE prog.ID_PROGRAMA = :idPrograma AND progMD.DT_INICIO IS NOT NULL AND sas.ST_SOLICITACAO_ALTERACAO <> :situacao " + 
					 "    AND sol.ID_TIPO_SOLICITACAO_ALTERACAO = :tipoAlteracao)";
		
		
		
		if (temInicio != null){
			if (!temInicio)
				sql += " AND progMD.DT_INICIO IS NULL ";
			else
				sql += " AND progMD.DT_INICIO IS NOT NULL ";
		}
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("situacao", StatusSolicitacao.RECUSADA);
		q.setParameter("tipoAlteracao", TipoSolicitacao.FIM_DE_PROJETOS_DE_COOPERACAO_ENTRE_INSTITUICOES);
		
		List<ProgramaMinterDinter> programas = new ArrayList<ProgramaMinterDinter>();		
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			int i = 0;
			
			ProgramaMinterDinter p = new ProgramaMinterDinter();
			p.setId(((BigDecimal) obj[i++]).longValue());
			p.setTipoPrograma(new TipoMinterDinter(((BigDecimal) obj[i++]).intValue()));
			p.setProgramaIes(new ProgramaInstituicaoEnsino());
			p.getProgramaIes().setPrograma(new Programa());
			p.getProgramaIes().getPrograma().setNome((String) obj[i++]);
			p.getProgramaIes().setInstituicaoEnsino(new InstituicaoEnsino());
			p.getProgramaIes().getInstituicaoEnsino().setNmPessoa((String) obj[i++]);
			p.setInicio((Date) obj[i++]);
			p.setFim((Date) obj[i++]);
			p.setCodigoProposta((String) obj[i++]);
			
			programas.add(p);
			
			MinterDinterInstituicao mdInst = new MinterDinterInstituicao();
			mdInst.setId(parseLong(obj[i++]));
			mdInst.getInstituicao().setNmPessoa(parseString(obj[i++]));
			
			programas.get(programas.indexOf(p)).getInstituicoes().add(mdInst);
		}
		
		return programas;
	}

	/**
	 * Método que retorna os programas minter/dinter de um programa que não contenham solicitação de data de inicio ou
	 * @param idPrograma
	 * @return
	 */
	public List<ProgramaMinterDinter> findByProgramaSemDataSolicitada(long idPrograma, Boolean temInicio){

		String sql = " SELECT progMD.ID_MINTER_DINTER, " +
				" progMD.ID_TIPO_MINTER_DINTER, " +
				" prog.NM_PROGRAMA, " +
				" pessoaIesProm.NM_PESSOA as iesProm, " +
				" progMD.DT_INICIO, " +
				" progMD.DT_FIM, " +
				" progMD.cd_proposta, " +
				" mdInst.ID_MINTER_DINTER_INSTITUICAO, " +
				" pessoaIesRec.NM_PESSOA  AS nmRecep " +
				" FROM PPG_GESTAO.MINTER_DINTER progMD " +
				" JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO progIes on progMD.ID_PROGRAMA_INSTITUICAO_ENSINO = progIes.ID_PROGRAMA_INSTITUICAO_ENSINO " +
				" JOIN PPG_GESTAO.PROGRAMA_PPG prog on progIes.ID_PROGRAMA = prog.ID_PROGRAMA " +
				" JOIN CORPORATIVO.PESSOA pessoaIesProm on progIes.ID_INSTITUICAO_ENSINO = pessoaIesProm.ID_PESSOA " +
				" JOIN PPG_GESTAO.MINTER_DINTER_INSTITUICAO mdInst ON mdInst.ID_MINTER_DINTER = progMD.ID_MINTER_DINTER " +
				" JOIN CORPORATIVO.PESSOA pessoaIesRec on mdInst.ID_PESSOA_JURIDICA = pessoaIesRec.ID_PESSOA " +
				" LEFT JOIN ppg_gestao.SOL_ALTERACAO_MINTER_DINTER solmd on progMD.ID_MINTER_DINTER = solmd.ID_MINTER_DINTER " +
				" LEFT JOIN PPG_GESTAO.SOLICITACAO_ALTERACAO solicitacao on solmd.ID_SOLICITACAO = solicitacao.ID_SOLICITACAO " +
				" LEFT JOIN PPG_GESTAO.SOL_ALTERACAO_SITUACAO situacao on solicitacao.ID_SOL_ALT_SITUACAO_ATUAL = situacao.ID_SOL_ALTERACAO_SITUACAO " +
				" WHERE prog.ID_PROGRAMA = :idPrograma " +
				" AND solicitacao.ID_SOLICITACAO IS NULL ";

		if (temInicio != null){
			if (!temInicio)
				sql += " AND progMD.DT_INICIO IS NULL";
			else
				sql += " AND progMD.DT_INICIO IS NOT NULL ";
		}

		Query q = getEntityManager().createNativeQuery(sql);

		q.setParameter("idPrograma", idPrograma);

		List<ProgramaMinterDinter> programas = new ArrayList<ProgramaMinterDinter>();

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();

		for (Object[] obj : lista){
			int i = 0;

			ProgramaMinterDinter p = new ProgramaMinterDinter();
			p.setId(((BigDecimal) obj[i++]).longValue());
			p.setTipoPrograma(new TipoMinterDinter(((BigDecimal) obj[i++]).intValue()));
			p.setProgramaIes(new ProgramaInstituicaoEnsino());
			p.getProgramaIes().setPrograma(new Programa());
			p.getProgramaIes().getPrograma().setNome((String) obj[i++]);
			p.getProgramaIes().setInstituicaoEnsino(new InstituicaoEnsino());
			p.getProgramaIes().getInstituicaoEnsino().setNmPessoa((String) obj[i++]);
			p.setInicio((Date) obj[i++]);
			p.setFim((Date) obj[i++]);
			p.setCodigoProposta((String) obj[i++]);

			programas.add(p);

			MinterDinterInstituicao mdInst = new MinterDinterInstituicao();
			mdInst.setId(parseLong(obj[i++]));
			mdInst.getInstituicao().setNmPessoa(parseString(obj[i++]));

			p.setPrograma(new Programa());

			programas.get(programas.indexOf(p)).getInstituicoes().add(mdInst);
		}

		return programas;
	}

	
	/**
	 * Método responsável por encontrar as propostas MinterDinter de uma programaIes
	 * 
	 * @param idProgramaIes
	 * @return
	 */
	public List<ProgramaMinterDinter> findPropostasByProgramaIes(long idProgramaIes){
		String sql = " SELECT md.ID_MINTER_DINTER, md.ID_TIPO_MINTER_DINTER, md.CD_PROPOSTA, mdInst.ID_MINTER_DINTER_INSTITUICAO, mdInst.ID_PESSOA_JURIDICA, pRecep.NM_PESSOA " +
				" FROM PPG_GESTAO.MINTER_DINTER md " +
				" 	JOIN PPG_GESTAO.MINTER_DINTER_INSTITUICAO mdInst ON mdInst.ID_MINTER_DINTER = md.ID_MINTER_DINTER " +
				"	JOIN CORPORATIVO.PESSOA pRecep ON pRecep.ID_PESSOA = mdInst.ID_PESSOA_JURIDICA " +
				" WHERE (md.DT_FIM >= :hoje OR md.DT_FIM IS NULL) " +
				" 	AND md.DT_INICIO IS NOT NULL " +
				" 	AND md.DT_INICIO <= :hoje " +
				" 	AND md.ID_PROGRAMA_INSTITUICAO_ENSINO = :idProgramaIes ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("hoje", new Date());
		q.setParameter("idProgramaIes", idProgramaIes);
		
		List<ProgramaMinterDinter> programas = new ArrayList<ProgramaMinterDinter>();		
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj : lista){
			int i = 0;
			
			ProgramaMinterDinter prog = new ProgramaMinterDinter();
			prog.setId(parseLong(obj[i++]));
			prog.setTipoPrograma(new TipoMinterDinter(parseInteger(obj[i++])));
			prog.setCodigoProposta(parseString(obj[i++]));
			
			MinterDinterInstituicao mdInst = new MinterDinterInstituicao();
			mdInst.setId(parseLong(obj[i++]));
			mdInst.getInstituicao().setId(parseLong(obj[i++]));
			mdInst.getInstituicao().setNmPessoa(parseString(obj[i++]));
			
			if (!programas.contains(prog))
				programas.add(prog);
			programas.get(programas.indexOf(prog)).getInstituicoes().add(mdInst);
		}
		
		return programas;
	}

    public List<ProgramaMinterDinter> findGeralComHistoricoSituacaoSolicitacoes(long idTipo, String nomePrograma, long idAreaAvaliacao, long idIesMantenedora, long idIesReceptora,
                                                Date inicio, Date fim, long idProgramaIes, PaginacaoListagem paginacao){

        List<ProgramaMinterDinter> programas = findGeral(false,null,idTipo,nomePrograma,0,idAreaAvaliacao,idIesMantenedora, idIesReceptora,inicio,fim,idProgramaIes,paginacao);

        List<Long> idsSolicitacao = new ArrayList<Long>();
        for(ProgramaMinterDinter prog : programas) {
            if(ValidatorUtil.isNotEmpty(prog.getSolicitacaoCoordenador())) {
                idsSolicitacao.add(prog.getSolicitacaoCoordenador().getId());
            }
        }

        if(ValidatorUtil.isNotEmpty(idsSolicitacao)) {
            Map<Long, Collection<HistoricoSolicitacao>> historicos = historicoSolicitacaoDao.findHistoricoSolicitacoes(ArrayUtils.toPrimitive(idsSolicitacao.toArray(new Long[0])));

            for(ProgramaMinterDinter prog : programas) {
                if(ValidatorUtil.isNotEmpty(prog.getSolicitacaoCoordenador())) {
                    prog.getSolicitacaoCoordenador().setHistoricoSolicitacao(historicos.get(prog.getSolicitacaoCoordenador().getId()));
                    for(HistoricoSolicitacao h : prog.getSolicitacaoCoordenador().getHistoricoSolicitacao()) {
                        if(h.getStatus() == StatusSolicitacao.HOMOLOGADA) {
                            prog.getSolicitacaoCoordenador().setDataHomologacaoDAV(h.getDataCadastro());
                        }
                    }
                }
            }
        }



	    return programas;
    }
	
	/**
	 * Responsável por realizar uma consulta geral das disciplinas
	 * 
	 * @param idTipo
	 * @param nomePrograma
	 * @param idIesMantenedora
	 * @param idIesReceptora
	 * @param idAreaAvaliacao 
	 * @param inicio
	 * @param fim
	 * @return
	 */
	public List<ProgramaMinterDinter> findGeral(boolean somenteVigente, Integer ano, long idTipo, String nomePrograma, long idPrograma, long idAreaAvaliacao, long idIesMantenedora, long idIesReceptora,
			Date inicio, Date fim, long idProgramaIes, PaginacaoListagem paginacao){
		
		boolean whereTipo = (idTipo > 0);
		boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
		boolean whereAreaAvaliacao = (idAreaAvaliacao > 0);
		boolean whereIdPrograma = (idPrograma > 0);
		boolean whereIesMantenedora = (idIesMantenedora > 0);
		boolean whereIesReceptora = (idIesReceptora > 0);
		boolean wherePeriodo = (inicio != null && fim != null ? true : false);
		boolean whereProgramaIes = idProgramaIes > 0;
        boolean whereAno = ano != null && ano > 0;
		
		String sql = " select "+
				" minterdinter.id_minter_dinter, "+
				" minterdinter.id_programa_instituicao_ensino, "+
				" pies.id_instituicao_ensino AS idIes, "+
				" pessoaIes.nm_pessoa AS nomeIes, " +
				" instituicao.sg_instituicao_ensino AS siglaIesP, "+
				" ufIesProm.sg_uf AS siglaPromotora,"+
				" prog.id_programa, "+
				" prog.nm_programa, " +
				" prog.CD_PROGRAMA_PPG, "+
				
				" areaC.ID_AREA_CONHECIMENTO, " + 
				" areaA.ID_AREA_AVALIACAO, " + 
				" areaA.NM_AREA_AVALIACAO, " +

				" minterDinterIes.ID_MINTER_DINTER_INSTITUICAO,  " +
				" iesreceptora.id_pessoa_juridica AS idIesReceptora, "+
				" pessoaIesReceptora.nm_pessoa AS nomeIesReceptora, " +				
				" ufIesRecp.sg_uf AS siglaReceptora,"+
				" minterdinter.ID_TIPO_MINTER_DINTER, "+
				" minterdinter.cd_proposta, "+
				" minterdinter.dt_inicio, "+
				" minterdinter.dt_fim, " +
                " sol.id_solicitacao, " +
                " sol.dh_solicitacao  ";
		
		String from = " from ppg_gestao.minter_dinter minterdinter "+
                "       left join PPG_MINTER_DINTER.SOL_PROGRAMA_MINTER_DINTER solProgMinterDinter on solProgMinterDinter.ID_SOL_PROGRAMA_MINTER_DINTER =  minterdinter.ID_SOL_PROGRAMA_MINTER_DINTER   " +
                "       left join ppg_gestao.solicitacao_alteracao sol on sol.id_solicitacao =  solProgMinterDinter.id_solicitacao " +
				" 		join ppg_gestao.programa_instituicao_ensino pies on pies.id_programa_instituicao_ensino = minterdinter.id_programa_instituicao_ensino "+
				" 		join ppg_gestao.programa_ppg prog on prog.id_programa = pies.id_programa "+
				" 		join corporativo.instituicao_ensino instituicao on instituicao.id_instituicao_ensino = pies.id_instituicao_ensino "+
				//Novos joins campos uf promotor
				"		LEFT JOIN CORPORATIVO.ENDERECO_FISICO endIesPromContato ON endIesPromContato.ID_PESSOA = instituicao.ID_INSTITUICAO_ENSINO "+
				"		AND endIesPromContato.ID_FINALIDADE_ENDERECO = 5 "+
				"		AND endIesPromContato.IN_PRINCIPAL_FINALIDADE = 'S' "+  
		        "		LEFT JOIN CORPORATIVO.ENDERECO_FISICO endIesPromComercial ON endIesPromComercial.ID_PESSOA = instituicao.ID_INSTITUICAO_ENSINO "+
		        "		AND endIesPromComercial.ID_FINALIDADE_ENDERECO = 1 "+
		        "		AND endIesPromComercial.IN_PRINCIPAL_FINALIDADE = 'S' "+   
				"		LEFT JOIN CORPORATIVO.ENDERECO_FISICO endIesPromResidencial ON endIesPromResidencial.ID_PESSOA = instituicao.ID_INSTITUICAO_ENSINO 	"+	
				"		AND endIesPromResidencial.ID_FINALIDADE_ENDERECO = 2 		"+
				"		AND endIesPromResidencial.IN_PRINCIPAL_FINALIDADE = 'S' 	"+
		        "		LEFT JOIN CORPORATIVO.MUNICIPIO municipioIesProm ON municipioIesProm.ID_MUNICIPIO = COALESCE(endIesPromContato.ID_MUNICIPIO,endIesPromComercial.ID_MUNICIPIO) "+  
		        "		LEFT JOIN CORPORATIVO.UF ufIesProm ON ufIesProm.ID_UF = municipioIesProm.ID_UF "+   
				"		join corporativo.area_conhecimento areac on areac.id_area_conhecimento = prog.id_area_conhecimento_atual"+
				"		join corporativo.area_avaliacao areaa on areaa.id_area_avaliacao = areac.id_area_avaliacao "+
				" 		join corporativo.pessoa pessoaIes on pessoaIes.id_pessoa = instituicao.id_instituicao_ensino " +
				"		JOIN PPG_GESTAO.MINTER_DINTER_INSTITUICAO minterDinterIes on minterDinterIes.ID_MINTER_DINTER = minterdinter.ID_MINTER_DINTER  "+
				" 		join corporativo.PESSOA_JURIDICA iesreceptora on iesreceptora.id_pessoa_juridica = minterDinterIes.ID_PESSOA_JURIDICA "+
				//novo join uf receptora
				" 		LEFT JOIN CORPORATIVO.ENDERECO_FISICO endIesRecepContato ON endIesRecepContato.ID_PESSOA = iesreceptora.id_pessoa_juridica "+ 
				" 		AND endIesRecepContato.ID_FINALIDADE_ENDERECO = 5 "+
				"		AND endIesRecepContato.IN_PRINCIPAL_FINALIDADE = 'S' "+
		  		" 		LEFT JOIN CORPORATIVO.ENDERECO_FISICO endIesRecepComercial ON endIesRecepComercial.ID_PESSOA = iesreceptora.id_pessoa_juridica "+ 
				" 		AND endIesRecepComercial.ID_FINALIDADE_ENDERECO = 1 "+
				" 		AND endIesRecepComercial.IN_PRINCIPAL_FINALIDADE = 'S' "+  
				"		LEFT JOIN CORPORATIVO.ENDERECO_FISICO endIesRecepResidencial ON endIesRecepResidencial.ID_PESSOA = iesreceptora.id_pessoa_juridica  		"+
				"		AND endIesRecepResidencial.ID_FINALIDADE_ENDERECO = 2  		"+
				"		AND endIesRecepResidencial.IN_PRINCIPAL_FINALIDADE = 'S' "+
		 		" 		LEFT JOIN CORPORATIVO.MUNICIPIO municipioIesRecep ON municipioIesRecep.ID_MUNICIPIO = COALESCE(endIesRecepContato.ID_MUNICIPIO,endIesRecepComercial.ID_MUNICIPIO)"+
		  	    " 		LEFT JOIN CORPORATIVO.UF ufIesRecp ON ufIesRecp.ID_UF = municipioIesRecep.ID_UF   "+				
				" 		join corporativo.pessoa pessoaIesReceptora on pessoaIesReceptora.id_pessoa = iesreceptora.id_pessoa_juridica " +
				"		LEFT JOIN CORPORATIVO.INSTITUICAO_ENSINO ies on ies.ID_INSTITUICAO_ENSINO = pessoaIesReceptora.id_pessoa ";
		String where = " where 1=1 ";


		if(somenteVigente) {
		    where +=" AND minterdinter.dt_inicio is not null AND " +
                    " (" +
                    "   (minterdinter.dt_inicio <= SYSDATE AND minterdinter.dt_fim is null) OR  " +
                    "   (minterdinter.dt_inicio <= SYSDATE AND minterdinter.dt_fim >= SYSDATE)   " +
                    " )";
        }

		if(whereTipo)
			where += " AND minterdinter.ID_TIPO_MINTER_DINTER = :idTipo ";
		
		if(whereIdPrograma)
			where += " AND prog.ID_PROGRAMA = :idPrograma ";
		
		if(wherePrograma)
			where += " AND (" + SQLUtil.gerarLikeSemAcentos("prog.nm_programa", ":nomePrograma") + 
					" OR " + SQLUtil.gerarLikeSemAcentos("prog.cd_programa_ppg", ":nomePrograma") + ") ";
		
		if(whereAreaAvaliacao)
			where += " AND areaA.id_area_avaliacao = :idAreaAvaliacao ";
		
		if(whereIesMantenedora)
			where += " AND instituicao.id_instituicao_ensino = :idIesMantenedora ";
		
		if(whereIesReceptora)
			where += " AND EXISTS(SELECT 1 FROM PPG_GESTAO.MINTER_DINTER_INSTITUICAO mdIes " +
					"		WHERE mdIes.id_pessoa_juridica = :idIesReceptora AND mdIes.ID_MINTER_DINTER = minterdinter.id_minter_dinter) ";

        if(whereAno) {
            where += 	" AND  minterdinter.dt_inicio is not null " +
                    " AND EXTRACT(YEAR FROM minterdinter.dt_inicio) <= :ano " +
                    " AND ( " +
                    "   minterdinter.dt_fim IS NULL " +
                    "   OR EXTRACT(YEAR FROM minterdinter.dt_fim) >= :ano " +
                    " ) ";
        }
		
		if(wherePeriodo) {
			where += " AND ((:inicio <= minterdinter.dt_inicio AND minterdinter.dt_fim <= :fim) " +
				   "  OR (:inicio >= minterdinter.dt_inicio AND minterdinter.dt_fim >= :fim)) ";
		} else if (inicio != null) {
			where += " AND (:inicio <= minterdinter.dt_inicio) ";
		} else if (fim != null) {
			where += " AND (minterdinter.dt_fim <= :fim) ";
		}
		
		if (whereProgramaIes)
			where += " AND minterdinter.id_programa_instituicao_ensino = :idProgramaIes ";
		
		String order = " ORDER BY " +
				" prog.nm_programa, " +
				" minterdinter.ID_TIPO_MINTER_DINTER, " +
			    " pessoaIes.nm_pessoa, " +
			    " pessoaIesReceptora.nm_pessoa ";
		
		Query q = null;
		
		if (paginacao != null) {
			
			String sql_itens = "SELECT DISTINCT minterdinter.id_minter_dinter "+from+where;
			
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(1) FROM ("+sql_itens+")");
			
			if(whereTipo)
				count.setParameter("idTipo", idTipo);
			
			if(whereIdPrograma)
				count.setParameter("idPrograma", idPrograma);
			
			if(wherePrograma)
				count.setParameter("nomePrograma", "%"+nomePrograma.toUpperCase()+"%");
			
			if(whereAreaAvaliacao)
				count.setParameter("idAreaAvaliacao", idAreaAvaliacao);
			
			if(whereIesMantenedora)
				count.setParameter("idIesMantenedora", idIesMantenedora);
			
			if(whereIesReceptora)
				count.setParameter("idIesReceptora", idIesReceptora);


			if(whereAno) {
                count.setParameter("ano", ano);
            }
			if(wherePeriodo) {
				count.setParameter("fim", fim, TemporalType.DATE);
				count.setParameter("inicio", inicio, TemporalType.DATE);
			} else if (inicio != null) {
				count.setParameter("inicio", inicio, TemporalType.DATE);
			} else if (fim != null) {
				count.setParameter("fim", fim, TemporalType.DATE);
			}
			
			if (whereProgramaIes)
				count.setParameter("idProgramaIes", idProgramaIes);
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			
			Query base = getEntityManager().createNativeQuery(sql_itens);
			base.setFirstResult(paginacao.getFirstResult());
			base.setMaxResults(paginacao.getMaxResult());
			
			if(whereTipo)
				base.setParameter("idTipo", idTipo);
			
			if(whereIdPrograma)
				base.setParameter("idPrograma", idPrograma);
			
			
			if(wherePrograma)
				base.setParameter("nomePrograma", "%"+nomePrograma.toUpperCase()+"%");
			
			if(whereAreaAvaliacao)
				base.setParameter("idAreaAvaliacao", idAreaAvaliacao);
			
			if(whereIesMantenedora)
				base.setParameter("idIesMantenedora", idIesMantenedora);
			
			if(whereIesReceptora)
				base.setParameter("idIesReceptora", idIesReceptora);

            if(whereAno) {
                base.setParameter("ano", ano);
            }

			if(wherePeriodo) {
				base.setParameter("fim", fim, TemporalType.DATE);
				base.setParameter("inicio", inicio, TemporalType.DATE);
			} else if (inicio != null) {
				base.setParameter("inicio", inicio, TemporalType.DATE);
			} else if (fim != null) {
				base.setParameter("fim", fim, TemporalType.DATE);
			}
			
			if (whereProgramaIes)
				base.setParameter("idProgramaIes", idProgramaIes);
			
			List<Object> lista = base.getResultList();
			if (ValidatorUtil.isEmpty(lista))
				return new ArrayList<>();
			
			List<Long> ids = new ArrayList<>();
			for (Object obj : lista){
				if (obj instanceof Object[])
					ids.add(parseLong(((Object[]) obj)[0]));
				else
					ids.add(parseLong(obj));
			}
			
			q = getEntityManager().createNativeQuery(sql+from+" WHERE "+SQLUtil.gerarStringIn("minterdinter.id_minter_dinter", ids)+order);
		} else {
			
			q = getEntityManager().createNativeQuery(sql+from+where+order);
			
			if(whereTipo)
				q.setParameter("idTipo", idTipo);
			
			if(whereIdPrograma)
				q.setParameter("idPrograma", idPrograma);
			
			if(wherePrograma)
				q.setParameter("nomePrograma", "%"+nomePrograma.toUpperCase()+"%");
			
			if(whereAreaAvaliacao)
				q.setParameter("idAreaAvaliacao", idAreaAvaliacao);
			
			if(whereIesMantenedora)
				q.setParameter("idIesMantenedora", idIesMantenedora);
			
			if(whereIesReceptora)
				q.setParameter("idIesReceptora", idIesReceptora);

			if(whereAno) {
			    q.setParameter("ano",ano);
            }
			
			if(wherePeriodo) {
				q.setParameter("fim", fim, TemporalType.DATE);
				q.setParameter("inicio", inicio, TemporalType.DATE);
			} else if (inicio != null) {
				q.setParameter("inicio", inicio, TemporalType.DATE);
			} else if (fim != null) {
				q.setParameter("fim", fim, TemporalType.DATE);
			}
			
			if (whereProgramaIes)
				q.setParameter("idProgramaIes", idProgramaIes);
		}

		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		List<ProgramaMinterDinter> programas = new ArrayList<ProgramaMinterDinter>();
		
		for(Object[] obj: result){
			int i = 0;
			
			ProgramaMinterDinter minterDinter = new ProgramaMinterDinter();
            minterDinter.setSolicitacaoCoordenador(new SolicitacaoCoordenador());
			minterDinter.setId(((BigDecimal)obj[i++]).longValue());
			
			ProgramaInstituicaoEnsino pies = new ProgramaInstituicaoEnsino();
			pies.setId(((BigDecimal)obj[i++]).longValue());
			
			InstituicaoEnsino ies = new InstituicaoEnsino();
			ies.setId(((BigDecimal)obj[i++]).longValue());
			ies.setNmPessoa((String)obj[i++]);
			ies.setSgInstituicaoEnsino(parseString(obj[i++]));
			
			minterDinter.setUfIesPromotora((String)(obj[i++]));
			
			Programa p = new Programa();
			p.setId(((BigDecimal)obj[i++]).longValue());
			p.setNome((String)obj[i++]);
			p.setCodigo(parseString(obj[i++]));
			
			AreaConhecimento areaConhecimento = new AreaConhecimento();
			areaConhecimento.setId(((BigDecimal)obj[i++]).longValue());
			
			AreaAvaliacao areaAvaliacao = new AreaAvaliacao();
			areaAvaliacao.setId(((BigDecimal)obj[i++]).longValue());
			areaAvaliacao.setNome((String)obj[i++]);
			
			areaConhecimento.setAreaAvaliacao(areaAvaliacao);
			p.setAreaConhecimento(areaConhecimento);
			pies.setPrograma(p);
			pies.setInstituicaoEnsino(ies);
			
			minterDinter.setProgramaIes(pies);
			
			MinterDinterInstituicao mdIes = new MinterDinterInstituicao();
			mdIes.setInstituicao(new PessoaJuridica());
			mdIes.setId(parseLong(obj[i++]));
			mdIes.getInstituicao().setId(((BigDecimal)obj[i++]).longValue());
			mdIes.getInstituicao().setNmPessoa((String)obj[i++]);
			
			minterDinter.setUfIesReceptora((String)(obj[i++]));
			
			minterDinter.setInstituicoes(new ArrayList<MinterDinterInstituicao>());
			minterDinter.getInstituicoes().add(mdIes);
			
			minterDinter.setTipoPrograma(new TipoMinterDinter(((BigDecimal)obj[i++]).intValue()));
			minterDinter.setCodigoProposta((String)obj[i++]);
			minterDinter.setInicio((Date)obj[i++]);
			minterDinter.setFim((Date)obj[i++]);
			
			Long idSolicitacao = parseLong((obj[i++]));
			if(idSolicitacao != null) {
			    minterDinter.getSolicitacaoCoordenador().setId(idSolicitacao);
			    minterDinter.getSolicitacaoCoordenador().setDataSolicitacao(parseDate(obj[i++]));
            }

			if (programas.contains(minterDinter)) {
				if (!programas.get(programas.indexOf(minterDinter)).getInstituicoes().contains(mdIes))
					programas.get(programas.indexOf(minterDinter)).getInstituicoes().add(mdIes);
			} else
				programas.add(minterDinter);
		}
		
		return programas;
	}
	
	/**
	 * Verifica se o Minter/Dinter está sendo usado por alguma turma
	 * 
	 * @param idMinterDinter
	 * @return
	 */
	public boolean temTurmaUsando(long idMinterDinter){
		
		String sql = " SELECT COUNT(*) FROM PPG_ONLINE.turma WHERE id_minter_dinter = :idMinterDinter";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idMinterDinter", idMinterDinter);		
		
		BigDecimal count = (BigDecimal) q.getSingleResult();
		
		return (count.longValue() > 0);
	}
	
	/**
	 * Verifica se o Minter/Dinter está sendo usado por algum discente
	 * 
	 * @param idMinterDinter
	 * @return
	 */
	public boolean temDiscenteUsando(long idMinterDinter){
		
		String sql = " SELECT COUNT(*) FROM PPG_ONLINE.discente WHERE id_minter_dinter = :idMinterDinter";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idMinterDinter", idMinterDinter);		
		
		BigDecimal count = (BigDecimal) q.getSingleResult();
		
		return (count.longValue() > 0);
	}
	
	/**
	 * Verifica se o Minter/Dinter está sendo usado por algum docente
	 * 
	 * @param idMinterDinter
	 * @return
	 */
	public boolean temDocenteUsando(long idMinterDinter){
		
		String sql = " SELECT COUNT(*) FROM PPG_ONLINE.DOCENTE_MINTER_DINTER WHERE id_minter_dinter = :idMinterDinter";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idMinterDinter", idMinterDinter);		
		
		BigDecimal count = (BigDecimal) q.getSingleResult();
		
		return (count.longValue() > 0);
	}
	
	/**
	 * Método responsável por encontrar as propostas MinterDinter de uma programaIes vigentes ou nao
	 * 
	 * @param idProgramaIes
	 * @return
	 */
	public List<ProgramaMinterDinter> findPropostasByProgramaIesSemVigencia(long idProgramaIes){
		String sql = " SELECT md.ID_MINTER_DINTER, md.ID_TIPO_MINTER_DINTER, md.CD_PROPOSTA, mdInst.ID_MINTER_DINTER_INSTITUICAO, mdInst.ID_PESSOA_JURIDICA, pRecep.NM_PESSOA, " +
			" md.DT_INICIO, md.DT_FIM " + 
			" FROM PPG_GESTAO.MINTER_DINTER md " +
			" 	JOIN PPG_GESTAO.MINTER_DINTER_INSTITUICAO mdInst ON mdInst.ID_MINTER_DINTER = md.ID_MINTER_DINTER " +
			"	JOIN CORPORATIVO.PESSOA pRecep ON pRecep.ID_PESSOA = mdInst.ID_PESSOA_JURIDICA " +
			" WHERE md.ID_PROGRAMA_INSTITUICAO_ENSINO = :idProgramaIes ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idProgramaIes", idProgramaIes);
		
		List<ProgramaMinterDinter> programas = new ArrayList<ProgramaMinterDinter>();		
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj : lista){
			int i = 0;
			
			ProgramaMinterDinter prog = new ProgramaMinterDinter();
			prog.setId(parseLong(obj[i++]));
			prog.setTipoPrograma(new TipoMinterDinter(parseInteger(obj[i++])));
			prog.setCodigoProposta(parseString(obj[i++]));
			
			MinterDinterInstituicao mdInst = new MinterDinterInstituicao();
			mdInst.setId(parseLong(obj[i++]));
			mdInst.getInstituicao().setId(parseLong(obj[i++]));
			mdInst.getInstituicao().setNmPessoa(parseString(obj[i++]));
			
			prog.setInicio(parseDate(obj[i++]));
			prog.setFim(parseDate(obj[i++]));
			
			if (!programas.contains(prog))
				programas.add(prog);
			programas.get(programas.indexOf(prog)).getInstituicoes().add(mdInst);
		}
		
		return programas;
	}
	
	/**
	 * Responsável por realizar uma consulta geral de {@link ProgramaMinterDinter} no portal público
	 * 
	 * @param idTipo
	 * @param nomePrograma
	 * @param idIesMantenedora
	 * @param idIesReceptora
	 * @param inicio
	 * @param fim
	 * @param paginacaoListagem 
	 * @return
	 */
	public List<ProgramaMinterDinter> findGeralPUBLICO(long idTipo, String nomePrograma, long idPrograma, long idIesMantenedora, long idInstReceptora, Date inicio, Date fim, PaginacaoListagem paginacaoListagem){
		return findGeral(false,null,idTipo, nomePrograma, idPrograma, 0, idIesMantenedora, idInstReceptora, inicio, fim, 0, paginacaoListagem);
	}

	/**
	 * Responsável pela consulta de {@link ProgramaMinterDinter} no portal público
	 * 
	 * @param idPrograma
	 * @return
	 */
	public ProgramaMinterDinter findProgramaMinterDinterPUBLICO(Long idMinterDinter){
		String sql = " SELECT md.ID_MINTER_DINTER, md.CD_PROPOSTA, md.DT_INICIO, md.DT_FIM, md.ID_TIPO_MINTER_DINTER, " +
			" 	pIes.ID_PROGRAMA_INSTITUICAO_ENSINO, ies.ID_INSTITUICAO_ENSINO, ies.CD_INSTITUICAO_CAPES, p.NM_PESSOA AS NM_MANTENEDORA, ies.SG_INSTITUICAO_ENSINO, " + 
			" 	endMant.NR_CEP, endMant.DS_LOGRADOURO, endMant.DS_NUMERO_ENDERECO, endMant.DS_COMPLEMENTO, endMant.NM_BAIRRO, munMant.NM_MUNICIPIO, ufMant.SG_UF, " +
			" 	telMant.CD_AREA, telMant.NR_TELEFONE, ceMant.DS_CORREIO_ELETRONICO, " +
			" 	mdInst.ID_MINTER_DINTER_INSTITUICAO, pRecep.NM_PESSOA AS NM_RECEPTORA, endRecep.NR_CEP AS CEP_RECEP, endRecep.DS_LOGRADOURO AS LOGRA_RECEP, endRecep.DS_NUMERO_ENDERECO AS ENDERECO_RECEP, endRecep.DS_COMPLEMENTO AS COMPLEMENTO_RECEP, " +
			" 	endRecep.NM_BAIRRO AS BAIRRO_RECEP, munRecep.NM_MUNICIPIO AS MUN_RECEPTORA, ufRecep.SG_UF AS UF_RECEP, telRecep.CD_AREA AS AREA_RECEP, telRecep.NR_TELEFONE AS TEL_RECEP, ceRecep.DS_CORREIO_ELETRONICO AS CE_RECEP " +
			" FROM PPG_GESTAO.MINTER_DINTER md " +
			" 	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pIes ON pIes.ID_PROGRAMA_INSTITUICAO_ENSINO = md.ID_PROGRAMA_INSTITUICAO_ENSINO " +
			" 		AND pIes.IN_IES_PRINCIPAL = :principal " +
			" 	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = pIes.ID_INSTITUICAO_ENSINO " +
			" 	JOIN CORPORATIVO.PESSOA p ON p.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
			" 	LEFT JOIN CORPORATIVO.ENDERECO_FISICO endMant ON endMant.ID_PESSOA = p.ID_PESSOA " +
			" 		AND endMant.ID_FINALIDADE_ENDERECO = :finalidadeContato  " +
			" 		AND endMant.IN_PRINCIPAL_FINALIDADE = :principalFinalidade " +
			" 	LEFT JOIN CORPORATIVO.MUNICIPIO munMant ON munMant.ID_MUNICIPIO = endMant.ID_MUNICIPIO " +
			" 	LEFT JOIN CORPORATIVO.UF ufMant ON ufMant.ID_UF = munMant.ID_UF " +
			" 	LEFT JOIN CORPORATIVO.TELEFONE telMant ON telMant.ID_PESSOA = pIes.ID_INSTITUICAO_ENSINO " + 
			" 		AND telMant.ID_FINALIDADE_ENDERECO = :finalidadeContato " +
			" 		AND telMant.CS_TIPO_FISICO = :tpFisico " +
			" 		AND telMant.IN_PRINCIPAL_FINALIDADE = :principalFinalidade " +
			" 	LEFT JOIN CORPORATIVO.CORREIO_ELETRONICO ceMant ON ceMant.ID_PESSOA = pIes.ID_INSTITUICAO_ENSINO " +
			" 		AND ceMant.ID_FINALIDADE_ENDERECO = :finalidadeContato " +
			" 		AND ceMant.IN_PRINCIPAL_FINALIDADE = :principalFinalidade " +
			" 	JOIN PPG_GESTAO.MINTER_DINTER_INSTITUICAO mdInst ON mdInst.ID_MINTER_DINTER = md.ID_MINTER_DINTER " +
			" 	JOIN CORPORATIVO.PESSOA pRecep ON pRecep.ID_PESSOA = mdInst.ID_PESSOA_JURIDICA " +
			" 	LEFT JOIN CORPORATIVO.ENDERECO_FISICO endRecep ON endRecep.ID_PESSOA = pRecep.ID_PESSOA " +
			" 		AND endRecep.ID_FINALIDADE_ENDERECO = :finalidadeContato  " +
			" 		AND endRecep.IN_PRINCIPAL_FINALIDADE = :principalFinalidade " +
			" 	LEFT JOIN CORPORATIVO.MUNICIPIO munRecep ON munRecep.ID_MUNICIPIO = endRecep.ID_MUNICIPIO " +
			" 	LEFT JOIN CORPORATIVO.UF ufRecep ON ufRecep.ID_UF = munRecep.ID_UF " +
			" 	LEFT JOIN CORPORATIVO.TELEFONE telRecep ON telRecep.ID_PESSOA = mdInst.ID_PESSOA_JURIDICA " + 
			" 		AND telRecep.ID_FINALIDADE_ENDERECO = :finalidadeContato  " +
			" 		AND telRecep.CS_TIPO_FISICO = :tpFisico  " +
			" 		AND telRecep.IN_PRINCIPAL_FINALIDADE = :principalFinalidade " +
			" 	LEFT JOIN CORPORATIVO.CORREIO_ELETRONICO ceRecep ON ceRecep.ID_PESSOA = mdInst.ID_PESSOA_JURIDICA " + 
			" 		AND ceRecep.IN_PRINCIPAL_FINALIDADE = :principalFinalidade " +
			" 		AND ceRecep.ID_FINALIDADE_ENDERECO = :finalidadeContato " +
			" WHERE md.ID_MINTER_DINTER = :idMinterDinter ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idMinterDinter", idMinterDinter);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("tpFisico", Telefone.CS_TIPO_FAX);
		q.setParameter("principalFinalidade", 'S');
		q.setParameter("finalidadeContato", TipoFinalidadeEndereco.CONTATO);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		ProgramaMinterDinter md = new ProgramaMinterDinter();
		
		for (Object[] obj : lista) {
			
			int i = 0;
			md.setId(parseLong(obj[i++]));
			md.setCodigoProposta(parseString(obj[i++]));
			md.setInicio(parseDate(obj[i++]));
			md.setFim(parseDate(obj[i++]));
			md.setTipoPrograma(new TipoMinterDinter(parseInteger(obj[i++])));
			
			md.setProgramaIes(new ProgramaInstituicaoEnsino(parseLong(obj[i++])));
			md.getProgramaIes().setInstituicaoEnsino(new InstituicaoEnsino(parseLong(obj[i++])));
			md.getProgramaIes().getInstituicaoEnsino().setCdInstituicaoCapes(parseString(obj[i++]));
			md.getProgramaIes().getInstituicaoEnsino().setNmPessoa(parseString(obj[i++]));
			md.getProgramaIes().getInstituicaoEnsino().setSgInstituicaoEnsino(parseString(obj[i++]));
			
			md.getProgramaIes().getInstituicaoEnsino().setEnderecoFisico(new EnderecoFisico());
			md.getProgramaIes().getInstituicaoEnsino().getEnderecoFisico().setNrCep(parseString(obj[i++]));
			md.getProgramaIes().getInstituicaoEnsino().getEnderecoFisico().setDsLogradouro(parseString(obj[i++]));
			md.getProgramaIes().getInstituicaoEnsino().getEnderecoFisico().setDsNumeroEndereco(parseString(obj[i++]));
			md.getProgramaIes().getInstituicaoEnsino().getEnderecoFisico().setDsComplemento(parseString(obj[i++]));
			md.getProgramaIes().getInstituicaoEnsino().getEnderecoFisico().setNmBairro(parseString(obj[i++]));
			md.getProgramaIes().getInstituicaoEnsino().getEnderecoFisico().setMunicipio(new Municipio());
			md.getProgramaIes().getInstituicaoEnsino().getEnderecoFisico().getMunicipio().setNmMunicipio(parseString(obj[i++]));
			md.getProgramaIes().getInstituicaoEnsino().getEnderecoFisico().getMunicipio().setUf(new Uf());
			md.getProgramaIes().getInstituicaoEnsino().getEnderecoFisico().getMunicipio().getUf().setSgUf(parseString(obj[i++]));
			
			md.getProgramaIes().getInstituicaoEnsino().setTelefone(new Telefone());
			md.getProgramaIes().getInstituicaoEnsino().getTelefone().setCdArea(parseString(obj[i++]));
			md.getProgramaIes().getInstituicaoEnsino().getTelefone().setNrTelefone(parseString(obj[i++]));
			
			md.getProgramaIes().getInstituicaoEnsino().setCorreioEletronico(new CorreioEletronico());
			md.getProgramaIes().getInstituicaoEnsino().getCorreioEletronico().setDsCorreioEletronico(parseString(obj[i++]));
			
			MinterDinterInstituicao mdInst = new MinterDinterInstituicao();
			mdInst.setId(parseLong(obj[i++]));
			mdInst.getInstituicao().setNmPessoa(parseString(obj[i++]));
			
			mdInst.getInstituicao().setEnderecoFisico(new EnderecoFisico());
			mdInst.getInstituicao().getEnderecoFisico().setNrCep(parseString(obj[i++]));
			mdInst.getInstituicao().getEnderecoFisico().setDsLogradouro(parseString(obj[i++]));
			mdInst.getInstituicao().getEnderecoFisico().setDsNumeroEndereco(parseString(obj[i++]));
			mdInst.getInstituicao().getEnderecoFisico().setDsComplemento(parseString(obj[i++]));
			mdInst.getInstituicao().getEnderecoFisico().setNmBairro(parseString(obj[i++]));
			mdInst.getInstituicao().getEnderecoFisico().setMunicipio(new Municipio());
			mdInst.getInstituicao().getEnderecoFisico().getMunicipio().setNmMunicipio(parseString(obj[i++]));
			mdInst.getInstituicao().getEnderecoFisico().getMunicipio().setUf(new Uf());
			mdInst.getInstituicao().getEnderecoFisico().getMunicipio().getUf().setSgUf(parseString(obj[i++]));
			
			mdInst.getInstituicao().setTelefone(new Telefone());
			mdInst.getInstituicao().getTelefone().setCdArea(parseString(obj[i++]));
			mdInst.getInstituicao().getTelefone().setNrTelefone(parseString(obj[i++]));
			
			mdInst.getInstituicao().setCorreioEletronico(new CorreioEletronico());
			mdInst.getInstituicao().getCorreioEletronico().setDsCorreioEletronico(parseString(obj[i++]));
			
			if (md.getInstituicoes() == null)
				md.setInstituicoes(new ArrayList<MinterDinterInstituicao>());
			md.getInstituicoes().add(mdInst);
		}
		
		return md;
	}
	
	/**
	 * Busca {@link ProgramaMinterDinter} vigente para o {@link ProgramaInstituicaoEnsino} e {@link TipoMinterDinter}
	 * 
	 * @param idProgramaMinterDinter
	 * @param idProgramaIes
	 * @param idIesReceptora
	 * @param integer 
	 * @return
	 */
	public ProgramaMinterDinter findByProgramaInstituicaoEnsinoTipoMinterDinter(long idProgramaIes, long tipo){
		try {
			String hql = "SELECT programa " +
					"FROM ProgramaMinterDinter programa " +
					"WHERE (programa.fim IS NULL OR programa.fim >= :hoje) " + 
					"AND programa.programaIes.id = :idProgramaIes " + 
					"AND programa.tipoPrograma.id = :tipo ";
			
			
			Query q = getEntityManager().createQuery(hql);
			
			q.setParameter("hoje", new Date(), TemporalType.DATE);
			q.setParameter("idProgramaIes", idProgramaIes);
			q.setParameter("tipo", tipo);
			
			return (ProgramaMinterDinter) q.getSingleResult();
		} catch (NoResultException e) {
			return null;
		}
	}
	
	public ProgramaMinterDinter findByIdDiscente(long idDiscente) {
		String sql = " SELECT md.ID_MINTER_DINTER, md.ID_TIPO_MINTER_DINTER, md.CD_PROPOSTA, mdInst.ID_MINTER_DINTER_INSTITUICAO, mdInst.ID_PESSOA_JURIDICA, pRecep.NM_PESSOA " +
			" FROM PPG_ONLINE.DISCENTE d " +
			" 	JOIN PPG_GESTAO.MINTER_DINTER md ON md.ID_MINTER_DINTER = d.ID_MINTER_DINTER " +
			" 	JOIN PPG_GESTAO.MINTER_DINTER_INSTITUICAO mdInst ON mdInst.ID_MINTER_DINTER = md.ID_MINTER_DINTER " +
			" 	JOIN CORPORATIVO.PESSOA pRecep ON pRecep.ID_PESSOA = mdInst.ID_PESSOA_JURIDICA " +
			" WHERE d.ID_DISCENTE = :idDiscente ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idDiscente", idDiscente);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		ProgramaMinterDinter md = new ProgramaMinterDinter();
		
		for (Object[] obj : lista) {
			int i = 0;
			
			md.setId(parseLong(obj[i++]));
			md.setTipoPrograma(new TipoMinterDinter(parseLong(obj[i++])));
			md.setCodigoProposta(parseString(obj[i++]));
			
			MinterDinterInstituicao mdInst = new MinterDinterInstituicao();
			mdInst.setId(parseLong(obj[i++]));
			mdInst.getInstituicao().setId(parseLong(obj[i++]));
			mdInst.getInstituicao().setNmPessoa(parseString(obj[i++]));
			
			md.getInstituicoes().add(mdInst);
		}
		
		return md;
	}
	
	public List<ProgramaMinterDinter> findByNomePessoaJurdica(String nomePessoaJuridica) {
		String sql = " select minter_dinter.id_minter_dinter, " + 
				"    pessoa.id_pessoa, " + 
				"    pessoa.nm_pessoa, " +
				"	 pessoa_juridica.nm_fantasia_pessoa_juridica "  + 
				"from ppg_gestao.minter_dinter " + 
				"join corporativo.pessoa on pessoa.id_pessoa = minter_dinter.id_instituicao_ensino " +
				"join corporativo.pessoa_juridica on pessoa_juridica.id_pessoa_juridica = minter_dinter.id_instituicao_ensino " +
				"where " + SQLUtil.gerarLikeSemAcentos("pessoa.nm_pessoa", ":nomePessoaJuridica") +
					" or "  + SQLUtil.gerarLikeSemAcentos("pessoa_juridica.nm_fantasia_pessoa_juridica", ":nomePessoaJuridica");
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("nomePessoaJuridica", "%"+nomePessoaJuridica+"%");
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		
		List<ProgramaMinterDinter> listaProgramaMinterDinter = new ArrayList<ProgramaMinterDinter>();
		
		for (Object[] obj : lista) {
			int i = 0;
			ProgramaMinterDinter md = new ProgramaMinterDinter();
			md.setInstituicaoEnsino(new InstituicaoEnsino());
			
			md.setId(parseLong(obj[i++]));
			md.getInstituicaoEnsino().setId(parseLong(obj[i++]));
			md.getInstituicaoEnsino().setNmPessoa(parseString(obj[i++]));
			md.getInstituicaoEnsino().setNmFantasiaPessoaJuridica(parseString(obj[i++]));
			
			listaProgramaMinterDinter.add(md);
		}
		
		return listaProgramaMinterDinter;
	}	
	
	/**
	 * Verifica se existe um programa minter/dinter em vigência para as mesmas instituições de ensino
	 * 
	 * @param idProgramaMinterDinter
	 * @param idProgramaIes
	 * @param idIesReceptora
	 * @param integer 
	 * @return
	 */
	public boolean existeProgramaMinterDinterVigenteByPrograma(long idPrograma){
		try {
			String hql = " SELECT COUNT(programa.id) " +
					" FROM ProgramaMinterDinter programa " +
					" WHERE (programa.fim IS NULL OR programa.fim >= :hoje) " + 
					" AND programa.programaIes.programa.id = :idPrograma ";
			
			Query q = getEntityManager().createQuery(hql);
			
			q.setParameter("hoje", new Date(), TemporalType.DATE);
			q.setParameter("idPrograma", idPrograma);
			
			Long programas = (Long)q.getSingleResult();
			
			if(programas > 0)
				return true;
			else
				return false;
		} catch (NoResultException e) {
			return false;
		}
	}
	
	public int findProgramaMinterDinterAtivoByProgramaIes(long idProgramaIes, long tipo){
		try {
			String hql = "SELECT COUNT(programa) " +
					"FROM ProgramaMinterDinter programa " +
					"WHERE (programa.fim IS NULL OR programa.fim >= :hoje) " + 
					"AND programa.programaIes.id = :idProgramaIes " + 
					"AND programa.tipoPrograma.id = :tipo ";
			
			
			Query q = getEntityManager().createQuery(hql);
			
			q.setParameter("hoje", new Date(), TemporalType.DATE);
			q.setParameter("idProgramaIes", idProgramaIes);
			q.setParameter("tipo", tipo);
			
			return parseInteger(q.getSingleResult());
		} catch (NoResultException e) {
			return 0;
		}
	}


	public Date findDataRecomendacaoProjeto(String cdProposta) {
		try {
			String sql = " SELECT MAX(spMinDin.DH_CADASTRO) " +
					" FROM PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER spMinDin " +
					" JOIN PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER proposta on proposta.ID_PROPOSTA_MINTER_DINTER = spMinDin.ID_PROPOSTA_MINTER_DINTER " +
					" WHERE proposta.NR_PROP_MINTER_DINTER = :nrProposta AND proposta.AN_PROP_MINTER_DINTER = :anProposta " +
					" AND spMinDin.ID_PROP_TP_SITUACAO = :idTipoSituacao ";

			Query q = getEntityManager().createNativeQuery(sql);

			String[] cdPropostaSeparado = cdProposta != null ? cdProposta.split("/", 2) : new String[0];
			String nrProposta = cdPropostaSeparado.length > 1 ? cdPropostaSeparado[0] : null;
			String anProposta = cdPropostaSeparado.length > 1 ? cdPropostaSeparado[1] : null;

			//TipoSituacaoProjeto PROJETO_RECOMENDADO
			q.setParameter("idTipoSituacao", 41);
			q.setParameter("nrProposta", nrProposta);
			q.setParameter("anProposta", anProposta);


			return (Date) q.getSingleResult();

		}  catch (NoResultException e) {
			return null;
		}
	}

}
