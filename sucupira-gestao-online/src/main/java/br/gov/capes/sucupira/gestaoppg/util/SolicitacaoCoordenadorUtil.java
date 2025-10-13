package br.gov.capes.sucupira.gestaoppg.util;

import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoAlteracaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCadastroAlteracao;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoEntidadeSolicitacao;

/**
 * Classe utilitária sobre para solicitações
 * @author Jusabe Samuel
 */
public class SolicitacaoCoordenadorUtil {

	/**
	 * Retorna uma descrição da operação em forma de html
	 * @return
	 */
	public static String getDescricaoOperacaoHtml(SolicitacaoCoordenador solicitacao){
		StringBuilder builder = new StringBuilder();
		
		if(solicitacao.getTipo().isDescredenciamento()){
			for(SolicitacaoAlteracaoCurso solCurso : solicitacao.getSolicitacaoAlteracaoCurso()){
				builder.append("Data de desativação do curso ");
				builder.append(solCurso.getCurso().getDescricao());
				builder.append(": ");
				builder.append(CalendarUtil.formatDate(solCurso.getAntigaDataFuncionamento()));
				builder.append("<br/>");
			}
		}else if(solicitacao.getTipo().isMudancaArea()){
			builder.append("Área antiga: ");
			builder.append(solicitacao.getSolicitacaoAlteracaoPrograma().getAreaAntiga().getCodigoNome());
			builder.append("<br/>");
			builder.append("Área nova: ");
			builder.append(solicitacao.getSolicitacaoAlteracaoPrograma().getNovaAreaConhecimento().getCodigoNome());
		} else if (solicitacao.getTipo().isMudancaModalidade()) {
			builder.append("Modalidade antiga: ");
			builder.append(solicitacao.getSolicitacaoAlteracaoPrograma().getModalidadeOrigem().getNome());
			builder.append("<br/>");
			builder.append("Modalidade nova: ");
			builder.append(solicitacao.getSolicitacaoAlteracaoPrograma().getModalidadeDestino().getNome());
			
			if(solicitacao.getSolicitacaoAlteracaoPrograma().isMundancaModalidadeEnsino()){
				builder.append("<br/>");
				builder.append("Modalidade de ensino antiga: ");
				builder.append(solicitacao.getSolicitacaoAlteracaoPrograma().getModalidadeEnsinoOrigem().getNome().toUpperCase());
				builder.append("<br/>");
				builder.append("Modalidade de ensino nova: ");
				builder.append(solicitacao.getSolicitacaoAlteracaoPrograma().getModalidadeEnsinoDestino().getNome().toUpperCase());
			}
		} else if (solicitacao.getTipo().isMudancaModalidadeEnsino()) {
			builder.append("Modalidade de ensino antiga: ");
			builder.append(solicitacao.getSolicitacaoAlteracaoPrograma().getModalidadeEnsinoOrigem().getNome().toUpperCase());
			builder.append("<br/>");
			builder.append("Modalidade de ensino nova: ");
			builder.append(solicitacao.getSolicitacaoAlteracaoPrograma().getModalidadeEnsinoDestino().getNome().toUpperCase());
		} else if(solicitacao.getTipo().isMudancaNomePrograma()){
			builder.append("Nome antigo: ");
			builder.append(solicitacao.getSolicitacaoAlteracaoPrograma().getNomeAntigoPrograma());
			builder.append("<br/>");
			builder.append("Nome novo: ");
			builder.append(solicitacao.getSolicitacaoAlteracaoPrograma().getNomeNovoPrograma());
		}else if(solicitacao.getTipo().isMudancaNomeCurso()){
			for(SolicitacaoAlteracaoCurso solCurso : solicitacao.getSolicitacaoAlteracaoCurso()){
				builder.append("Nome antigo: ");
				builder.append(solCurso.getNomeAntigoCurso());
				builder.append("<br/>");
				builder.append("Nome novo: ");
				builder.append(solCurso.getNomeNovoCurso());
				builder.append("<br/>");
			}
		}else if(solicitacao.getTipo().isMudancaDataCurso()){
			for(SolicitacaoAlteracaoCurso solCurso : solicitacao.getSolicitacaoAlteracaoCurso()){
				builder.append("Data de início antiga do curso ");
				builder.append(solCurso.getCurso().getDescricao());
				builder.append(": ");
				builder.append(StringUtil.formataData(solCurso.getAntigaDataFuncionamento(), "-"));
				builder.append("<br/>");
				builder.append("Data de início nova do curso ");
				builder.append(solCurso.getCurso().getDescricao());
				builder.append(": ");
				builder.append(CalendarUtil.formatDate(solCurso.getNovaDataFuncionamento()));
				builder.append("<br/>");
			}
		}else if(solicitacao.getTipo().isInicioFuncionamentoCurso()){
			for(SolicitacaoAlteracaoCurso solCurso : solicitacao.getSolicitacaoAlteracaoCurso()){
				builder.append("Data de início de funcionamento do curso ");
				builder.append(solCurso.getCurso().getDescricao());
				builder.append(": ");
				builder.append(CalendarUtil.formatDate(solCurso.getNovaDataFuncionamento()));
				builder.append("<br/>");
			}
		} else if (solicitacao.getTipo().isMudancaNome()) {
			boolean primeiroCurso = true;
			for (SolicitacaoCadastroAlteracao sca : solicitacao.getSolicitacaoCadastroAlteracoes()) {
				if (sca.getCodigoTipoEntidade().equals(TipoEntidadeSolicitacao.PROGRAMA))
					builder.append("<b>Programa</b><br/>");
				else {
					builder.append(primeiroCurso ? "<b>Cursos</b><br/>" : "<hr>");
					primeiroCurso = false;
				}
				builder.append("Nome Anterior: ");
				builder.append(sca.getConteudoOrigem());
				builder.append("<br/>");
				builder.append("Novo Nome: ");
				builder.append(sca.getConteudoDestino());
				builder.append("<br/>");
			}
		}
		
		return builder.toString();
	}
	
}
