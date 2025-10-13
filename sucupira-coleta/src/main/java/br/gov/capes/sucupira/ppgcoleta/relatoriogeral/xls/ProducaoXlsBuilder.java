package br.gov.capes.sucupira.ppgcoleta.relatoriogeral.xls;

import java.util.List;

import javax.inject.Inject;

import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.report.ParametrosRelatorio;
import br.gov.capes.arq.report.xls.AbstractXlsReportBuilder;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddAutorProducaoDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddDetalheProducaoDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddProducaoDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddAutorProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDetalheProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;

/**
 * Builder para relatorio de {@link Producao} em XLS
 * @author Jusabe Samuel
 */
public class ProducaoXlsBuilder extends AbstractXlsReportBuilder<AddProducao>{

	@Inject
	private AddProducaoDao addProducaoDao;
	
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
	public void buildRow(AddProducao obj) {
		addLinhasDetalhamento(obj);
		addLinhasAutor(obj);
	}

	private void addLinhasDetalhamento(AddProducao obj) {
		if(isNotEmpty(obj.getDetalhes())){
			for(AddDetalheProducao detalhe : obj.getDetalhes()){
				addRow( obj.getAddPrograma().getCalendario().getDenominacao(),
						obj.getAddPrograma().getCalendario().getAnoBase(),
						CalendarUtil.format(obj.getAddPrograma().getDataFoto(), "dd/MM/yyyy - HH:mm"),
						obj.getAddPrograma().getCodigoPrograma(),
						obj.getAddPrograma().getNomePrograma(),
						obj.getAddPrograma().getNomeAreaAvaliacao(),
						obj.getAddProgramaIes().getSiglaIes(),
						obj.getAddProgramaIes().getNomeIes(),
						CalendarUtil.getAno(obj.getDataProducao()),
						obj.getNome(),
						obj.isGlosa() ? "Sim" : "Não",
						obj.getTipoProducao(),
						obj.getSubtipoProducao(),
						obj.getAddContexto().getNomeAreaConcentracao(),
						obj.getAddContexto().getNomeLinhaPesquisa(),
						obj.getAddContexto().getNomeProjeto(),
						detalhe.getItemFormulario(),
						detalhe.getValorItem(),
						null, //Nome autor
						null, //Categoria autor
						null // numero ordem autor
				);
			}
		}
	}

	private void addLinhasAutor(AddProducao obj) {
		if(isNotEmpty(obj.getAutores())){
			for(AddAutorProducao autor : obj.getAutores()){
				addRow( obj.getAddPrograma().getCalendario().getDenominacao(),
						obj.getAddPrograma().getCalendario().getAnoBase(),
						CalendarUtil.format(obj.getAddPrograma().getDataFoto(), "dd/MM/yyyy - HH:mm"),
						obj.getAddPrograma().getCodigoPrograma(),
						obj.getAddPrograma().getNomePrograma(),
						obj.getAddPrograma().getNomeAreaAvaliacao(),
						obj.getAddProgramaIes().getSiglaIes(),
						obj.getAddProgramaIes().getNomeIes(),
						CalendarUtil.getAno(obj.getDataProducao()),
						obj.getNome(),
						obj.isGlosa() ? "Sim" : "Não",
						obj.getTipoProducao(),
						obj.getSubtipoProducao(),
						obj.getAddContexto().getNomeAreaConcentracao(),
						obj.getAddContexto().getNomeLinhaPesquisa(),
						obj.getAddContexto().getNomeProjeto(),
						null,//Nome detalhamento
						null,//Valor detallhamento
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
	
	private List<AddProducao> getDados(ParametrosRelatorio parametros, PaginacaoListagem paginacao){
		List<AddProducao> listaObj = addProducaoDao.findGeralProducaoIntelectual(parametros.idCalendario, parametros.idsIes, parametros.idsPrograma, parametros.idsAreaAvaliacao, parametros.idsAreaConhecimento, parametros.idTipoSituacao, paginacao);
		if(isNotEmpty(listaObj)){
			addAutorProducaoDao.fillAutoresProducao(listaObj);
			addDetalheProducaoDao.fillDetalhesProducao(listaObj);
		}
		return listaObj;
	}

}
