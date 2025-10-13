package br.gov.capes.sucupira.ppgcoleta.relatoriogeral.xls;

import javax.inject.Inject;

import br.gov.capes.arq.report.ParametrosRelatorio;
import br.gov.capes.arq.report.xls.AbstractXlsReportBuilder;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddMinterDinterDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddMinterDinter;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddMinterDinterInstituicao;

public class ProgramaMinterDinterXlsBuilder extends AbstractXlsReportBuilder<AddMinterDinter> {

    @Inject
    private AddMinterDinterDao addMinterDinterDao;

    @Override
    public void buildHeader() {
        addRow("Calendário",
                "Ano do Calendário",
                "Data-Hora do Envio",
                "Código do PPG",
                "Nome do PPG",
                "Área de Avaliação",
                "IES Sigla",
                "IES Nome",
                "Minter Dinter",
                "Período",
                "UF",
                "Município",
                "Coordenador da Instituição Promotora",
                "Tipo de Identificador do Coordenador",
                "Identificador do Coordenador",
                "Plano Acadêmico",
                "Infraestrutura",
                "Cronograma",
                "Observações",
                "Data Fim Prevista do Projeto",
                "Instituição Receptora",
                "Código da Instituição",
                "Sigla da Instituição",
                "Coordenador da Instituição",
                "Tipo do Identificador do Coordenador",
                "Identificador do Coordenador");
    }

    @Override
    public void buildBody(ParametrosRelatorio parametros) {
        buildRows(addMinterDinterDao.findGeralRelatorioXls(parametros.idCalendario, parametros.idsIes, parametros.idsPrograma,
                parametros.idsAreaAvaliacao, parametros.idsAreaConhecimento, parametros.idTipoSituacao));
    }

    @Override
    public void buildRow(AddMinterDinter obj) {
        for (AddMinterDinterInstituicao addMinterDinterInstituicao : obj.getInstituicoes()) {
            addRow(obj.getAddPrograma().getCalendario().getDenominacao(),
                obj.getAddPrograma().getCalendario().getAnoBase(),
                CalendarUtil.format(obj.getAddPrograma().getDataFoto(), "dd/MM/yyyy - HH:mm"),
                obj.getAddPrograma().getCodigoPrograma(),
                obj.getAddPrograma().getNomePrograma(),
                obj.getAddPrograma().getNomeAreaAvaliacao(),
                obj.getAddProgramaIes().getSiglaIes(),
                obj.getAddProgramaIes().getNomeIes(),
                obj.getTipo().getDescricao(),
                CalendarUtil.format(obj.getInicio(), "dd/MM/yyyy") + " a " + (ValidatorUtil.isNotEmpty(obj.getFim()) ? CalendarUtil.format(obj.getFim(), "dd/MM/yyyy") : " - "),
                obj.getNmUfExecucao(),
                obj.getNomeMunicipioExecucao(),
                obj.getNmPessoaCoordPromo(),
                obj.getNmTpIdentCoordPromo(),
                obj.getDsIdentCoordPromo(),
                obj.getPlanoAcademico(),
                obj.getInfraestrutura(),
                obj.getCronograma(),
                ValidatorUtil.isNotEmpty(obj.getObservacoes()) ? obj.getObservacoes() : "-",
                ValidatorUtil.isNotEmpty(obj.getFimPrevisto()) ? CalendarUtil.format(obj.getFimPrevisto(), "dd/MM/yyyy") : " - ",
                addMinterDinterInstituicao.getNmInstituicaoReceptora(),
                ValidatorUtil.isNotEmpty(addMinterDinterInstituicao.getCdInstituicaoReceptora()) ? addMinterDinterInstituicao.getCdInstituicaoReceptora() : "-",
                ValidatorUtil.isNotEmpty(addMinterDinterInstituicao.getSgInstituicaoReceptora()) ? addMinterDinterInstituicao.getSgInstituicaoReceptora() : "-",
                addMinterDinterInstituicao.getNmPessoaCoordRecep(),
                addMinterDinterInstituicao.getNmTpIdentCoordRecep(),
                addMinterDinterInstituicao.getDsIdentCoordRecep()
            );
        }
    }
}