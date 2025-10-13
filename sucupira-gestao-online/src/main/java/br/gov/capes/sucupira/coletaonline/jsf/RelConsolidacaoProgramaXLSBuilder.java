package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.ArrayList;
import java.util.List;

import br.gov.capes.sucupira.coletaonline.relatorios.dominio.ConsolidacaoProgramaDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.QuantitativoDiscenteDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.QuantitativoDiscenteSituacaoDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.QuantitativoProducaoIntelectualDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.QuantitativoTrabalhoConclusaoDTO;

/**
 * Monta o relatório de consolidação programa em XLS
 * 
 * @author Jusabe Samuel
 *
 */
public class RelConsolidacaoProgramaXLSBuilder {

	/**
	 * Gerador das linhas para gravar os XLS
	 * @param relatorio
	 * @return
	 */
	public List<String[]> gerarLinhas(ConsolidacaoProgramaDTO relatorio){
		List<String[]> linhas = new ArrayList<String[]>();
		
		if(relatorio != null){
			List<String> head = new ArrayList<String>();
			List<String> valor = new ArrayList<String>();
			
			appendDadosGerais(relatorio, head, valor);
			
			appendDadosDiscentes(relatorio, head, valor);
			
			appendDadosDocentes(relatorio, head, valor);
			
			appendDadosParticipantesExternos(relatorio, head, valor);
			
			appendDadosPosDoc(relatorio, head, valor);
			
			appendDadosEgresso(relatorio, head, valor);
			
			appendDadosAssuntosPrograma(relatorio, head, valor);
			
			appendDadosContextoPesquisa(relatorio, head, valor);
			
			appendDadosProducoesIntelectuais(relatorio, head, valor);
			
			appendDadosTrabalhosConclusao(relatorio, head, valor);
			
			linhas.add(head.toArray(new String[head.size()]));
			linhas.add(valor.toArray(new String[valor.size()]));
		}
		
		return linhas;
	}

	/**
	 * Adiciona as colunas do trabalho de conclusão
	 * @param relatorio
	 * @param head
	 * @param valor
	 */
	public void appendDadosTrabalhosConclusao(ConsolidacaoProgramaDTO relatorio, List<String> head, List<String> valor) {
		if(relatorio.getTrabalhos() != null){
			for(QuantitativoTrabalhoConclusaoDTO t : relatorio.getTrabalhos()){
				head.add("Trabalhos de Conclusão de Nível "+t.getNomeGrauAcademico());
				valor.add(t.getQtTrabalhoConclusao()+"");
			}
			head.add("Total de Trabalhos de Conclusão");
			valor.add(relatorio.getTotalTrabalhoConclusao()+"");
		}
	}

	/**
	 * Adiciona as colunas das produções intelectuais
	 * @param relatorio
	 * @param head
	 * @param valor
	 */
	public void appendDadosProducoesIntelectuais(ConsolidacaoProgramaDTO relatorio, List<String> head, List<String> valor) {
		if(relatorio.getProducoes() != null){
			for(QuantitativoProducaoIntelectualDTO p : relatorio.getProducoes()){
				head.add("Produção - "+p.getNomeTipo()+" Com participação de discentes");
				valor.add(p.getQtAutorDiscente()+"");
				
				head.add("Produção - "+p.getNomeTipo()+" Sem participação de discentes");
				valor.add(p.getQtAutorNaoDiscente()+"");
				
				head.add("Produção - "+p.getNomeTipo()+" Com participação de egressos");
				valor.add(p.getQtAutorEgresso()+"");
				
				head.add("Total de Produções "+p.getNomeTipo()+"(S)");
				valor.add(p.getQtProducao()+"");
			}
		}
	}

	/**
	 * Adiciona as colunas do contexto de pesquisa
	 * @param relatorio
	 * @param head
	 * @param valor
	 */
	public void appendDadosContextoPesquisa(ConsolidacaoProgramaDTO relatorio, List<String> head, List<String> valor) {
		head.add("Áreas de Concentração");
		valor.add(relatorio.getQtAreaConcentracao()+"");
		
		head.add("Linhas de Pesquisa");
		valor.add(relatorio.getQtLinhaPesquisa()+"");
		
		head.add("Projetos de Pesquisa Em Andamento");
		valor.add(relatorio.getQtProjetoAndamento()+"");
		
		head.add("Projetos de Pesquisa Concluídos");
		valor.add(relatorio.getQtProjetoConcluido()+"");
	}

	/**
	 * Adiciona as colunas do assunto do programa
	 * @param relatorio
	 * @param head
	 * @param valor
	 */
	public void appendDadosAssuntosPrograma(ConsolidacaoProgramaDTO relatorio, List<String> head, List<String> valor) {
		head.add("Disciplinas");
		valor.add(relatorio.getQtDisciplina()+"");
		
		head.add("Financiadores");
		valor.add(relatorio.getQtFinanciador()+"");
		
		head.add("Turmas");
		valor.add(relatorio.getQtTurma()+"");
		
		head.add("Turmas Associadas a Projetos de Cooperação entre Instituições");
		valor.add(relatorio.getQtTurmaMinterDinter()+"");
	}

	/**
	 * Adidiona as colunas do participante externo
	 * @param relatorio
	 * @param head
	 * @param valor
	 */
	public void appendDadosParticipantesExternos(ConsolidacaoProgramaDTO relatorio, List<String> head, List<String> valor) {
		head.add("Participante Externo");
		valor.add(relatorio.getQtParticipanteExterno()+"");
	}
	
	/**
	 * Adidiona as colunas do pós-doc
	 * @param relatorio
	 * @param head
	 * @param valor
	 */
	public void appendDadosPosDoc(ConsolidacaoProgramaDTO relatorio, List<String> head, List<String> valor) {
		head.add("Pós-Doc");
		valor.add(relatorio.getQtPosDoc()+"");
	}
	
	/**
	 * Adidiona as colunas do egresso
	 * @param relatorio
	 * @param head
	 * @param valor
	 */
	public void appendDadosEgresso(ConsolidacaoProgramaDTO relatorio, List<String> head, List<String> valor) {
		for (String grau : relatorio.getGrauAcademicoEgresso().keySet()){
			head.add("Egresso - " + grau);
			valor.add(relatorio.getGrauAcademicoEgresso().get(grau).toString());
		}
		head.add("Egresso - Total");
		valor.add(String.valueOf(relatorio.getTotalEgressos()));
	}

	/**
	 * Adiciona as colunas dos docentes
	 * @param relatorio
	 * @param head
	 * @param valor
	 */
	public void appendDadosDocentes(ConsolidacaoProgramaDTO relatorio, List<String> head, List<String> valor) {
		if(relatorio.getDocente() != null){
			head.add("Docente - Permanente");
			valor.add(relatorio.getDocente().getQtPermanente()+"");
			head.add("Docente - Colaborador");
			valor.add(relatorio.getDocente().getQtColoborador()+"");
			head.add("Docente - Visitante");
			valor.add(relatorio.getDocente().getQtVisitante()+"");
			head.add("Docente - Total");
			valor.add(relatorio.getDocente().getQtTotalDocente()+"");
		}
	}

	/**
	 * Adiciona as colunas dos discentes
	 * @param relatorio
	 * @param head
	 * @param valor
	 */
	public void appendDadosDiscentes(ConsolidacaoProgramaDTO relatorio, List<String> head, List<String> valor) {
		if(relatorio.getDiscentes() != null){
			for(QuantitativoDiscenteDTO d : relatorio.getDiscentes()){
				if(d.getSituacoes() != null){
					for(QuantitativoDiscenteSituacaoDTO s : d.getSituacoes()){
						head.add("Discente - " + d.getNomeGrauAcademico() + " - " + s.getNomeDiscenteSituacao());
						valor.add(s.getQtDiscente()+"");
					}
				}
				
				head.add("Discente - " + d.getNomeGrauAcademico() + " - Total Ativos");
				valor.add(d.getTotalAtivos()+"");
				
				head.add("Discente - " + d.getNomeGrauAcademico() + " - Total Inativos");
				valor.add(d.getTotalInativos()+"");
				
				head.add("Discente - " + d.getNomeGrauAcademico() + " - Total");
				valor.add(d.getTotalDiscente()+"");
				
				head.add("Discente - " + d.getNomeGrauAcademico() + " - Tempo médio de titulação(Meses)");
				valor.add(d.getTempoMedioTitulacao()+"");
			}
		}
	}

	/**
	 * Adiciona as colunas dos dados gerais
	 * @param relatorio
	 * @param head
	 * @param valor
	 */
	public void appendDadosGerais(ConsolidacaoProgramaDTO relatorio, List<String> head, List<String> valor) {
		head.add("Instituição de Ensino");
		valor.add(relatorio.getDescricaoInstituicaoEnsino());
		
		head.add("Programa");
		valor.add(relatorio.getDescricaoPrograma());
		
		head.add("Ano Referência");
		valor.add(relatorio.getAno()+"");
	}
	
}
