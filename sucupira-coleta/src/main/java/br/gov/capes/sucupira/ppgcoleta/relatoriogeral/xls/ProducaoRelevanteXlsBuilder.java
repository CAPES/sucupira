package br.gov.capes.sucupira.ppgcoleta.relatoriogeral.xls;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.report.ParametrosRelatorio;
import br.gov.capes.arq.report.xls.AbstractXlsReportBuilder;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.sucupira.coletaonline.dominio.ProducaoRelevante;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddAutorProducaoDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddDetalheProducaoDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddProducaoRelevanteDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddAutorProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDetalheProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducaoRelevante;

/**
 * Builder para relatorio de {@link ProducaoRelevante} em XLS
 * @author Jusabe Samuel
 */
public class ProducaoRelevanteXlsBuilder extends AbstractXlsReportBuilder<AddProducaoRelevante>{

	@Inject
	private AddProducaoRelevanteDao addProducaoRelevanteDao;
	
	@Inject
	private AddAutorProducaoDao addAutorProducaoDao;
	
	@Inject
	private AddDetalheProducaoDao addDetalheProducaoDao;
	
	@Override
	public void buildHeader() {
		addRow( "Calendário",
				"Ano do Calendário",
				"Data-Hora do Envio",
				"Código do PPG",
				"Nome do PPG",
				"Área de Avaliação",
				"IES Sigla",
				"IES Nome",
				"Ano da Produção",
				"Número de Ordem",
				"Título da Produção",
				"Produção Glosada?",
				"Tipo da Produção",
				"Subtipo da Produção",
				"Área de Concentração",
				"Linha de Pesquisa",
				"Projeto de Pesquisa",
				"Nome do Detalhamento",
				"Valor do Detalhamento",
				"Nome do Autor",
				"Categoria do Autor",
				"Número de Ordem Autor");
	}

	@Override
	public void buildRow(AddProducaoRelevante obj) {
		addLinhasDetalhamento(obj);
		addLinhasAutor(obj);
	}

	private void addLinhasDetalhamento(AddProducaoRelevante obj) {
		if(isNotEmpty(obj.getAddProducao().getDetalhes())){
			for(AddDetalheProducao detalhe : obj.getAddProducao().getDetalhes()){
				addRow( obj.getAddPrograma().getCalendario().getDenominacao(),
						obj.getAddPrograma().getCalendario().getAnoBase(),
						CalendarUtil.format(obj.getAddPrograma().getDataFoto(), "dd/MM/yyyy - HH:mm"),
						obj.getAddPrograma().getCodigoPrograma(),
						obj.getAddPrograma().getNomePrograma(),
						obj.getAddPrograma().getNomeAreaAvaliacao(),
						obj.getAddProducao().getAddProgramaIes().getSiglaIes(),
						obj.getAddProducao().getAddProgramaIes().getNomeIes(),
						CalendarUtil.getAno(obj.getAddProducao().getDataProducao()),
						obj.getNrOrdem(),
						obj.getAddProducao().getNome(),
						obj.getAddProducao().isGlosa() ? "Sim" : "Não",
						obj.getAddProducao().getTipoProducao(),
						obj.getAddProducao().getSubtipoProducao(),
						obj.getAddProducao().getAddContexto().getNomeAreaConcentracao(),
						obj.getAddProducao().getAddContexto().getNomeLinhaPesquisa(),
						obj.getAddProducao().getAddContexto().getNomeProjeto(),
						detalhe.getItemFormulario(),
						detalhe.getValorItem(),
						null, //Nome autor
						null, //Categoria autor
						null  // numero ordem autor
				);
			}
		}
	}

	private void addLinhasAutor(AddProducaoRelevante obj) {
		if(isNotEmpty(obj.getAddProducao().getAutores())){
			for(AddAutorProducao autor : obj.getAddProducao().getAutores()){
				addRow( obj.getAddPrograma().getCalendario().getDenominacao(),
						obj.getAddPrograma().getCalendario().getAnoBase(),
						CalendarUtil.format(obj.getAddPrograma().getDataFoto(), "dd/MM/yyyy - HH:mm"),
						obj.getAddPrograma().getCodigoPrograma(),
						obj.getAddPrograma().getNomePrograma(),
						obj.getAddPrograma().getNomeAreaAvaliacao(),
						obj.getAddProducao().getAddProgramaIes().getSiglaIes(),
						obj.getAddProducao().getAddProgramaIes().getNomeIes(),
						CalendarUtil.getAno(obj.getAddProducao().getDataProducao()),
						obj.getNrOrdem(),
						obj.getAddProducao().getNome(),
						obj.getAddProducao().isGlosa() ? "Sim" : "Não",
						obj.getAddProducao().getTipoProducao(),
						obj.getAddProducao().getSubtipoProducao(),
						obj.getAddProducao().getAddContexto().getNomeAreaConcentracao(),
						obj.getAddProducao().getAddContexto().getNomeLinhaPesquisa(),
						obj.getAddProducao().getAddContexto().getNomeProjeto(),
						null,//Nome detalhamento
						null,//Valor detalhamento
						autor.getNome(),
						autor.getCategoria(),
						autor.getNumeroOrdem());
			}
		}
	}

	@Override
	public void buildBody(ParametrosRelatorio parametros) {
		PaginacaoListagem paginacao = criarPaginacao();
		buildRows(getDados(parametros, paginacao));
		for(int i = 2; i <= paginacao.getQuantidadePaginas(); i++){
			paginacao.setPaginaAtual(i);
			buildRows(getDados(parametros, paginacao));
		}
	}
	
	private List<AddProducaoRelevante> getDados(ParametrosRelatorio parametros, PaginacaoListagem paginacao){
		List<AddProducaoRelevante> listaObj = addProducaoRelevanteDao.findGeral(parametros.idCalendario, parametros.idsIes, parametros.idsPrograma, parametros.idsAreaAvaliacao, parametros.idsAreaConhecimento, parametros.idTipoSituacao, paginacao);
		if(isNotEmpty(listaObj)){
			List<AddProducao> listaProducao = getListaAddProducao(listaObj);
			addAutorProducaoDao.fillAutoresProducao(listaProducao);
			addDetalheProducaoDao.fillDetalhesProducao(listaProducao);
		}
		return listaObj;
	}
	
	private List<AddProducao> getListaAddProducao(List<AddProducaoRelevante> listaRelevante){
		List<AddProducao> listaProducao = new ArrayList<>();
		for(AddProducaoRelevante relevante : listaRelevante){
			listaProducao.add(relevante.getAddProducao());
		}
		return listaProducao;
	}

}
