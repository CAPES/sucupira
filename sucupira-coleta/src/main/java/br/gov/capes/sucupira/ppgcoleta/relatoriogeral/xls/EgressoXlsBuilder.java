package br.gov.capes.sucupira.ppgcoleta.relatoriogeral.xls;

import javax.inject.Inject;

import br.gov.capes.arq.report.ParametrosRelatorio;
import br.gov.capes.arq.report.xls.AbstractXlsReportBuilder;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddEgressoDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddEgresso;

public class EgressoXlsBuilder extends AbstractXlsReportBuilder<AddEgresso> {

    @Inject
    private AddEgressoDao addEgressoDao;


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
                "Nome",
                "Nível",
                "Ano");
    }

    @Override
    public void buildBody(ParametrosRelatorio parametros) {
        buildRows(addEgressoDao.findEgressos(parametros.idAddPrograma));
    }

    @Override
    public void buildRow(AddEgresso obj) {
        addRow(obj.getAddPrograma().getCalendario().getDenominacao(),
                obj.getAddPrograma().getCalendario().getAnoBase(),
                CalendarUtil.format(obj.getAddPrograma().getDataFoto(), "dd/MM/yyyy - HH:mm"),
                obj.getAddPrograma().getCodigoPrograma(),
                obj.getAddPrograma().getNomePrograma(),
                obj.getAddPrograma().getNomeAreaAvaliacao(),
                obj.getAddProgramaIes().getSiglaIes(),
                obj.getAddProgramaIes().getNomeIes(),
                obj.getNome(),
                obj.getNmGrauAcademico(),
                obj.getAno()
        );
    }
}