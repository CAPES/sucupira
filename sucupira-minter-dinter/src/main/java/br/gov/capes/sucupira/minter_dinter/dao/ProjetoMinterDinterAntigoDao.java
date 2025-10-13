package br.gov.capes.sucupira.minter_dinter.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.ProjetoMinterDinterAntigo;

public class ProjetoMinterDinterAntigoDao extends GenericDao {

	public List<ProjetoMinterDinterAntigo> findProjetosSubmetidosByProjetoMinterDinter(long idProjeto){
		return findProjetosAntigosByProjeto(idProjeto, true, false);
	}
	
	public List<ProjetoMinterDinterAntigo> findProjetosImplantadosByProjetoMinterDinter(long idProjeto){
		return findProjetosAntigosByProjeto(idProjeto, false, true);
	}
	
	private List<ProjetoMinterDinterAntigo> findProjetosAntigosByProjeto(long idProjeto, boolean projetosSubmetidos, boolean projetosImplantados){
		
		String sql = " SELECT projeto.ID_PROJETO_ANTIGO, " +
					 "		  projeto.ID_IES_RECEPTORA, " +
					 "		  pessoaIesReceptora.NM_PESSOA, " +
					 "		  projeto.ID_PROGRAMA, " +
					 "		  programa.NM_PROGRAMA, " +
					 "		  iesPrograma.ID_INSTITUICAO_ENSINO as idIesPrograma, " +
					 "		  iesPrograma.SG_INSTITUICAO_ENSINO as sgIesPrograma, " +
					 "		  pessoaIes.NM_PESSOA as nmIesPrograma, " +
					 " 		  projeto.id_tipo_minter_dinter, " +
					 "		  projeto.qt_vaga_ofertada, " +
					 "		  projeto.dh_submissao, " +
					 "		  projeto.dh_inicio_curso, " +
					 "		  projeto.dh_fim_curso, " +
					 "		  projeto.projeto_aprovado, " +
					 "		  projeto.tx_descricao_execucao " +
					 " FROM PPG_MINTER_DINTER.PROJETO_MINTER_DINTER_ANTIGO projeto " +
					 " LEFT JOIN CORPORATIVO.PESSOA pessoaIesReceptora ON projeto.ID_IES_RECEPTORA = pessoaIesReceptora.ID_PESSOA " +
					 " LEFT JOIN PPG_GESTAO.PROGRAMA_PPG programa ON projeto.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 " LEFT JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 "	AND programaIes.IN_IES_PRINCIPAL = :principal " +
					 " LEFT JOIN CORPORATIVO.INSTITUICAO_ENSINO iesPrograma ON iesPrograma.ID_INSTITUICAO_ENSINO = programaIes.ID_INSTITUICAO_ENSINO " +
					 " LEFT JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = iesPrograma.ID_INSTITUICAO_ENSINO " +
					 " LEFT JOIN ppg_minter_dinter.prop_tp_situacao tpSituacao ON tpSituacao.ID_PROP_TP_SITUACAO = projeto.ID_PROP_TP_SITUACAO " +
					 " WHERE projeto.ID_PROPOSTA_MINTER_DINTER = :idProjeto ";
		
		if (projetosSubmetidos)
			sql += "	AND pessoaIesReceptora.ID_PESSOA IS NOT NULL ";
		
		if (projetosImplantados)
			sql += " AND programa.ID_PROGRAMA IS NOT NULL ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("idProjeto", idProjeto);
		
		List<Object[]> lista = q.getResultList();
		List<ProjetoMinterDinterAntigo> projetos = new ArrayList<ProjetoMinterDinterAntigo>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			ProjetoMinterDinterAntigo projeto = new ProjetoMinterDinterAntigo();
			projeto.setId(((BigDecimal) obj[i++]).longValue());
			
			Object idIes = obj[i++];
			Object nmIes = obj[i++];
			if (idIes != null){
				projeto.setIesReceptora(new InstituicaoEnsino(parseLong(idIes)));
				projeto.getIesReceptora().setNmPessoa(parseString(nmIes));
			}
			
			Object idPrograma = obj[i++];
			Object nmPrograma = obj[i++];
			Object idIesPrograma = obj[i++];
			Object sgIesPrograma = obj[i++];
			Object nmIesPrograma = obj[i++];
			if (idPrograma != null){
				projeto.setPrograma(new Programa(parseLong(idPrograma)));
				projeto.getPrograma().setNome(parseString(nmPrograma));
				projeto.getPrograma().setIesPrincipal(new InstituicaoEnsino(parseLong(idIesPrograma)));
				projeto.getPrograma().getIesPrincipal().setSgInstituicaoEnsino(parseString(sgIesPrograma));
				projeto.getPrograma().getIesPrincipal().setNmPessoa(parseString(nmIesPrograma));
			}
			
			projeto.setTipo(new TipoMinterDinter(((BigDecimal) obj[i++]).longValue()));
			projeto.setQtVagasOfertadas(((BigDecimal) obj[i++]).longValue());
			projeto.setDhSubmissao((Date) obj[i++]);
			
			if (obj[i] != null)
				projeto.setDhInicioCurso((Date) obj[i]);
			i++;
			if (obj[i] != null)
				projeto.setDhFimCurso((Date) obj[i]);
			i++;
			
			projeto.setProjetoAprovado(((BigDecimal) obj[i++]).intValue() > 0);
			projeto.setDescricaoExecucao(parseString(obj[i++]));
			
			projetos.add(projeto);
			
		}
		
		return projetos;
		
	}
	

	public List<ProjetoMinterDinterAntigo> findSituacaoProjetosAntigosByIdProjeto(long idProjeto){

		String sql = " SELECT DISTINCT pmda.ID_PROPOSTA_MINTER_DINTER , pmda.PROJETO_APROVADO ,"
				+ " DBMS_LOB.SUBSTR(pmda.TX_DESCRICAO_EXECUCAO, 40000, 1)   FROM PPG_MINTER_DINTER.PROJETO_MINTER_DINTER_ANTIGO pmda "
				+ " JOIN PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER pmd ON pmd.ID_PROPOSTA_MINTER_DINTER = pmda.ID_PROPOSTA_MINTER_DINTER "
				+ " WHERE pmda.ID_PROPOSTA_MINTER_DINTER = :idProjeto ";
	
	
	Query q = getEntityManager().createNativeQuery(sql);
	q.setParameter("idProjeto", idProjeto);
	
	List<Object[]> lista = q.getResultList();
	List<ProjetoMinterDinterAntigo> projetos = new ArrayList<ProjetoMinterDinterAntigo>();
	
	for (Object[] obj : lista){
		int i = 0;
		
		ProjetoMinterDinterAntigo projeto = new ProjetoMinterDinterAntigo();
		projeto.setId(((BigDecimal) obj[i++]).longValue());
		
		Object projetoAprovado = obj[i++];
		Object descricaoExecucao = obj[i++];
		if (projetoAprovado != null){
			projeto.setProjetoAprovado((parseBoolean(projetoAprovado)));
			
		}
		if(descricaoExecucao != null) {
			projeto.setDescricaoExecucao(parseString(descricaoExecucao));
		}
		
		projetos.add(projeto);
		
	}
	
	return projetos;

		
	}
	
}
