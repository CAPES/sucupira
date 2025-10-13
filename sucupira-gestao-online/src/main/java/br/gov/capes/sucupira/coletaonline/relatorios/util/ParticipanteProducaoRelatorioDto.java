package br.gov.capes.sucupira.coletaonline.relatorios.util;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.util.CalendarUtil;

/**
 * Entidade que agrupa o participante externo e suas produções
 * usado na geração do relatório de produções dos participantes.
 * @author Jusabe Samuel
 */
public class ParticipanteProducaoRelatorioDto  extends AbstractComponentSucupiraReport {

	public ParticipanteRelatorioDto participante;
	
	public List<ProducaoRelatorioDto> producoes;
	
	public ParticipanteProducaoRelatorioDto(){
		this.participante = new ParticipanteRelatorioDto();
		this.producoes = new ArrayList<ProducaoRelatorioDto>();
	}

	private void buildDadosParticipante() throws DocumentException {
		addTituloSubRelatorio(participante.nome);
		addTextoLabelConteudo("Tipos de Participação", participante.getNomesTiposParticipacao());
	}

	private void buildDadosProducoes() throws DocumentException {
		for(ProducaoRelatorioDto producao : producoes){
			addQuebraLinha();
			addTituloTopico("Produção: "+producao.nome);
			addTextoLabelConteudo("Instituição de Ensino", producao.getNomeSiglaIes());
			addTextoLabelConteudo("Programa", producao.getNomeCodigoPrograma());
			addTextoLabelConteudo("Ano da Publicação", CalendarUtil.getAno(producao.dataProducao));
			
			if(producao.numeroOrdem > 0){
				addTextoLabelConteudo("Número de Ordem", producao.numeroOrdem);
			}
			
			addTextoLabelConteudo("A Produção é vinculada a Trabalho de Conclusão concluído", producao.possuiTrabalhoVinculado);
			addTextoLabelConteudo("É um dos 5 trabalhos mais relevantes do seu programa", producao.relevante);
			
			addQuebraLinha();
			addSubTitulo("Detalhamento");
			addTextoLabelConteudo("Tipo", producao.tipo);
			addTextoLabelConteudo("Subtipo", producao.subTipo);
			
			for(ItemProducaoRelatorioDto i : producao.itens){
				addTextoLabelConteudo(i.nome, i.valor);
			}
			
			addQuebraLinha();
			addSubTitulo("Contexto");
			addTextoLabelConteudo("Área de Concentração", producao.area);
			addTextoLabelConteudo("Linha de Pesquisa", producao.linhaPesquisa);
			addTextoLabelConteudo("Projeto de Pesquisa", producao.projetoPesquisa);
			
			addQuebraLinha();
		}
	}

	public ParticipanteRelatorioDto getParticipante() {
		return participante;
	}

	public void setParticipante(ParticipanteRelatorioDto participante) {
		this.participante = participante;
	}

	public List<ProducaoRelatorioDto> getProducoes() {
		return producoes;
	}

	public void setProducoes(List<ProducaoRelatorioDto> producoes) {
		this.producoes = producoes;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + participante.id);
		return result;
	}
	
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof ParticipanteProducaoRelatorioDto){
			if(participante.id != 0)
				return ((ParticipanteProducaoRelatorioDto)obj).participante.id == this.participante.id;
		}
		return false;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		
		buildDadosParticipante();
		buildDadosProducoes();
		
	}
	
}
