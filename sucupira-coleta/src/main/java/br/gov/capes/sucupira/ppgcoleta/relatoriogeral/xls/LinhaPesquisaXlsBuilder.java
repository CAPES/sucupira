package br.gov.capes.sucupira.ppgcoleta.relatoriogeral.xls;

import javax.inject.Inject;

import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.report.ParametrosRelatorio;
import br.gov.capes.arq.report.xls.AbstractXlsReportBuilder;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddContextoDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddContexto;

/**
 * Builder para o relatório de {@link LinhaPesquisa} em XLS 
 * @author Jusabe Samuel
 *
 */
public class LinhaPesquisaXlsBuilder extends AbstractXlsReportBuilder<AddContexto> {
	
	@Inject
	private AddContextoDao addContextoDao;
	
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
				"Nome Área de Concentração",
				"Nome Linha de Pesquisa");	
	}

	@Override
	public void buildRow(AddContexto obj) {
		addRow( obj.getAddPrograma().getCalendario().getDenominacao(),
				obj.getAddPrograma().getCalendario().getAnoBase(),
				CalendarUtil.format(obj.getAddPrograma().getDataFoto(), "dd/MM/yyyy - HH:mm"),
				obj.getAddPrograma().getCodigoPrograma(),
				obj.getAddPrograma().getNomePrograma(),
				obj.getAddPrograma().getNomeAreaAvaliacao(),
				obj.getAddPrograma().getAddProgramaIesPrincipal().getSiglaIes(),
				obj.getAddPrograma().getAddProgramaIesPrincipal().getNomeIes(),
				obj.getNomeAreaConcentracao(),
				obj.getNomeLinhaPesquisa());
	}

	@Override
	public void buildBody(ParametrosRelatorio parametros) {
		PaginacaoListagem paginacao = criarPaginacao();
		buildRows(addContextoDao.findGeralLinhas(parametros.idCalendario, parametros.idsIes, parametros.idsPrograma, parametros.idsAreaAvaliacao, parametros.idsAreaConhecimento, parametros.idTipoSituacao, paginacao));
		
		for(int i = 2; i <= paginacao.getQuantidadePaginas(); i++){
			paginacao.setPaginaAtual(i);
			buildRows(addContextoDao.findGeralLinhas(parametros.idCalendario, parametros.idsIes, parametros.idsPrograma, parametros.idsAreaAvaliacao, parametros.idsAreaConhecimento, parametros.idTipoSituacao, paginacao));
		}
	}

}
