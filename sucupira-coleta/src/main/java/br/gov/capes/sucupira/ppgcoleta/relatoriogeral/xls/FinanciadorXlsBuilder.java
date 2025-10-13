package br.gov.capes.sucupira.ppgcoleta.relatoriogeral.xls;

import javax.inject.Inject;

import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.report.ParametrosRelatorio;
import br.gov.capes.arq.report.xls.AbstractXlsReportBuilder;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.sucupira.gestaoppg.dominio.Financiador;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddFinanciadorDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddFinanciador;

/**
 * Builder para relatorio de {@link Financiador} em XLS
 * @author Jusabe Samuel
 */
public class FinanciadorXlsBuilder extends AbstractXlsReportBuilder<AddFinanciador>{

	@Inject
	private AddFinanciadorDao addFinanciadorDao;
	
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
				"Financiador Estrangeiro?",
				"Tipo Documento Financiador",
				"Documento Financiador",
				"Nome Financiador",
				"Programa de Fomento Externo");
	}

	@Override
	public void buildRow(AddFinanciador obj) {
		addRow( obj.getAddPrograma().getCalendario().getDenominacao(),
				obj.getAddPrograma().getCalendario().getAnoBase(),
				CalendarUtil.format(obj.getAddPrograma().getDataFoto(), "dd/MM/yyyy - HH:mm"),
				obj.getAddPrograma().getCodigoPrograma(),
				obj.getAddPrograma().getNomePrograma(),
				obj.getAddPrograma().getNomeAreaAvaliacao(),
				obj.getAddPrograma().getAddProgramaIesPrincipal().getSiglaIes(),
				obj.getAddPrograma().getAddProgramaIesPrincipal().getNomeIes(),
				obj.getIdPaisFinanciador() != Pais.PAIS_BRASIL,
				obj.getTipoDocumento(),
				obj.getNumeroDocumento(),
				obj.getNome(),
				obj.getNomeProgramaFomento()
			);
	}

	@Override
	public void buildBody(ParametrosRelatorio parametros) {
		PaginacaoListagem paginacao = criarPaginacao();
		buildRows(addFinanciadorDao.findGeral(parametros.idCalendario, parametros.idsIes, parametros.idsPrograma, parametros.idsAreaAvaliacao, parametros.idsAreaConhecimento, parametros.idTipoSituacao, paginacao));
		for(int i = 2; i <= paginacao.getQuantidadePaginas(); i++){
			paginacao.setPaginaAtual(i);
			buildRows(addFinanciadorDao.findGeral(parametros.idCalendario, parametros.idsIes, parametros.idsPrograma, parametros.idsAreaAvaliacao, parametros.idsAreaConhecimento, parametros.idTipoSituacao, paginacao));
		}
	}

}
