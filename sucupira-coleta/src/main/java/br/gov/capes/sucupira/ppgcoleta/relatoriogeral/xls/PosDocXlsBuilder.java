package br.gov.capes.sucupira.ppgcoleta.relatoriogeral.xls;

import javax.inject.Inject;

import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.report.ParametrosRelatorio;
import br.gov.capes.arq.report.xls.AbstractXlsReportBuilder;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddPosDocDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPosDoc;

public class PosDocXlsBuilder extends AbstractXlsReportBuilder<AddPosDoc> {

    @Inject
    private AddPosDocDao addPosDocDao;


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
                "Nome Participante",
                "Data Início",
                "Data Fim");
    }

    @Override
    public void buildBody(ParametrosRelatorio parametros) {
        PaginacaoListagem paginacao = criarPaginacao();
        buildRows(addPosDocDao.findGeral(parametros.idCalendario, parametros.idsIes, parametros.idsPrograma, parametros.idsAreaAvaliacao, parametros.idsAreaConhecimento, parametros.idTipoSituacao, paginacao));

        for (int i = 2; i <= paginacao.getQuantidadePaginas(); i++) {
            paginacao.setPaginaAtual(i);
            buildRows(addPosDocDao.findGeral(parametros.idCalendario, parametros.idsIes, parametros.idsPrograma, parametros.idsAreaAvaliacao, parametros.idsAreaConhecimento, parametros.idTipoSituacao, paginacao));
        }
    }

    @Override
    public void buildRow(AddPosDoc obj) {
        addRow(obj.getAddPrograma().getCalendario().getDenominacao(),
               obj.getAddPrograma().getCalendario().getAnoBase(),
               CalendarUtil.format(obj.getAddPrograma().getDataFoto(), "dd/MM/yyyy - HH:mm"),
               obj.getAddPrograma().getCodigoPrograma(),
               obj.getAddPrograma().getNomePrograma(),
               obj.getAddPrograma().getNomeAreaAvaliacao(),
               obj.getAddProgramaIes().getSiglaIes(),
               obj.getAddProgramaIes().getNomeIes(),
               obj.getNomePessoaPosDoc(),
               CalendarUtil.format(obj.getDataInicioPosDoc(), "dd/MM/yyyy"),
               ValidatorUtil.isNotEmpty(obj.getDataFimPosDoc()) ? CalendarUtil.format(obj.getDataFimPosDoc(), "dd/MM/yyyy") : "-"
        );
    }
}