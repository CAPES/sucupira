package br.gov.capes.sucupira.coletaonline.relatorios.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.RelatorioSolicitacaoAlteracaoNomeDTO;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoCampoSolicitacao;

public class RelatorioSolicitacaoAlteracaoNomeProgramaCursoDao extends GenericDao {
	public Map<SolicitacaoCoordenador, RelatorioSolicitacaoAlteracaoNomeDTO> findDetalhamentoBySolicitacao(List<Long> id){
		
		
		
		String sql = " SELECT sol.ID_SOLICITACAO, " + 
				"               solNomePrograma.DS_CONTEUDO_ORIGEM as Nome_Programa_Origem, solNomePrograma.DS_CONTEUDO_DESTINO as Nome_Programa_Destino," + 
				"                solNomeCursoM.DS_CONTEUDO_ORIGEM as Nome_Mestrado_Origem, solNomeCursoM.DS_CONTEUDO_DESTINO as Nome_Mestrado_Destino," + 
				"                solNomeCursoD.DS_CONTEUDO_ORIGEM as Nome_Doutorado_Origem, solNomeCursoD.DS_CONTEUDO_DESTINO Nome_Doutorado_Destino," + 
				"                pm.NM_PROGRAMA_MODALIDADE as Nome_Modalidade" + 
				"        FROM PPG_GESTAO.SOLICITACAO_ALTERACAO sol" + 
				"            JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pIes ON pIes.ID_PROGRAMA_INSTITUICAO_ENSINO = sol.ID_PROGRAMA_INSTITUICAO_ENSINO" + 
				"            JOIN PPG_GESTAO.PROGRAMA_PPG ppg ON ppg.ID_PROGRAMA = pIes.ID_PROGRAMA" + 
				"            JOIN PPG_GESTAO.PROGRAMA_MODALIDADE pm ON pm.ID_PROGRAMA_MODALIDADE = ppg.ID_PROGRAMA_MODALIDADE" + 
				"          LEFT JOIN PPG_GESTAO.SOL_CADASTRO_ALTERACAO solNomePrograma ON sol.id_solicitacao = solNomePrograma.ID_SOLICITACAO" + 
				"            AND solNomePrograma.CD_TIPO_ENTIDADE = :cdAlteracaoPrograma" + 
				"          LEFT JOIN (" + 
				"            SELECT  solNomeCursoM.ID_SOL_CADASTRO_ALTERACAO," + 
				"                  solNomeCursoM.ID_SOLICITACAO," + 
				"                  solNomeCursoM.DS_CONTEUDO_ORIGEM," + 
				"                  solNomeCursoM.DS_CONTEUDO_DESTINO" + 
				"            FROM PPG_GESTAO.SOL_CADASTRO_ALTERACAO solNomeCursoM" + 
				"            JOIN CURSO.CURSO_PPG cursoM ON cursoM.ID_CURSO = solNomeCursoM.CD_ENTIDADE_ID" + 
				"            WHERE cursoM.ID_GRAU_ACADEMICO IN ( :mestradoAcademico, :mestradoProfissional)" + 
				"              AND solNomeCursoM.CD_TIPO_ENTIDADE = :cdAlteracaoCurso) solNomeCursoM ON sol.id_solicitacao = solNomeCursoM.ID_SOLICITACAO" + 
				"          LEFT JOIN (" + 
				"            SELECT  solNomeCursoD.ID_SOL_CADASTRO_ALTERACAO," + 
				"                  solNomeCursoD.ID_SOLICITACAO," + 
				"                  solNomeCursoD.DS_CONTEUDO_ORIGEM," + 
				"                  solNomeCursoD.DS_CONTEUDO_DESTINO" + 
				"            FROM PPG_GESTAO.SOL_CADASTRO_ALTERACAO solNomeCursoD" + 
				"            JOIN CURSO.CURSO_PPG cursoD ON cursoD.ID_CURSO = solNomeCursoD.CD_ENTIDADE_ID" + 
				"            WHERE cursoD.ID_GRAU_ACADEMICO IN ( :doutoradoAcademico, :doutoradoProfissional)" + 
				"              AND solNomeCursoD.CD_TIPO_ENTIDADE = :cdAlteracaoCurso) solNomeCursoD ON sol.id_solicitacao = solNomeCursoD.ID_SOLICITACAO" + 
				"        WHERE " + SQLUtil.gerarStringIn("sol.ID_SOLICITACAO", id);
			Query q = getEntityManager().createNativeQuery(sql);
			
			q.setParameter("cdAlteracaoPrograma", TipoCampoSolicitacao.getCamposPrograma().CAMPO_NOME_PROGRAMA);
			q.setParameter("cdAlteracaoCurso", TipoCampoSolicitacao.getCamposCurso().CAMPO_DATA_CURSO);
			q.setParameter("mestradoAcademico", GrauAcademico.MESTRADO_ACADEMICO);
			q.setParameter("mestradoProfissional", GrauAcademico.MESTRADO_PROFISSIONAL);
			q.setParameter("doutoradoAcademico", GrauAcademico.DOUTORADO);
			q.setParameter("doutoradoProfissional", GrauAcademico.DOUTORADO_PROFISSIONAL);
			
			Map<SolicitacaoCoordenador, RelatorioSolicitacaoAlteracaoNomeDTO> retorno = new HashMap<>();
			
			List<Object []> lista = q.getResultList();
			for(Object [] obj : lista) {
				int i = 0;
				
				SolicitacaoCoordenador sol = new SolicitacaoCoordenador();
				sol.setId(parseLong(obj[i++]));
				
				RelatorioSolicitacaoAlteracaoNomeDTO dto = new RelatorioSolicitacaoAlteracaoNomeDTO();
				dto.setNmProgramaAnterior(parseString(obj[i++]));
				dto.setNmProgramaNovo(parseString(obj[i++]));
				dto.setNmCursoMestradoAnterior(parseString(obj[i++]));
				dto.setNmCursoMestradoNovo(parseString(obj[i++]));
				dto.setNmCursoDoutoradoAnterior(parseString(obj[i++]));
				dto.setNmCursoDoutoradoNovo(parseString(obj[i++]));
				dto.setNmModalidadePrograma(parseString(obj[i++]));
				
				retorno.put(sol, dto);
				
			}		
			return retorno;
	}
}
