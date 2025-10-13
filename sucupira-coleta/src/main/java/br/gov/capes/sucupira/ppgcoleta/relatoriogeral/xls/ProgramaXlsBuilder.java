package br.gov.capes.sucupira.ppgcoleta.relatoriogeral.xls;

import javax.inject.Inject;

import br.gov.capes.arq.report.ParametrosRelatorio;
import br.gov.capes.arq.report.xls.AbstractXlsReportBuilder;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddProgramaDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddCurso;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaIes;

/**
 * Builder para relatorio de {@link Programa} em XLS
 * @author Jusabe Samuel
 */
public class ProgramaXlsBuilder extends AbstractXlsReportBuilder<AddPrograma> {

	@Inject
	private AddProgramaDao addProgramaDao;
	
	@Override
	public void buildHeader() {
		addRow( "Calendário",
				"Ano do Calendário",
				"Data-Hora do Envio",
				"Código do PPG", 
				"Nome do PPG", 
				"Área de Avaliação", 
				"Área Básica", 
				"Regime Letivo", 
				"IES Sigla", "IES Nome", 
				"Data de Início",
				"Data de Fim",
				"Código do Curso", "Nome do Curso", "Nível do Curso");
	}

	@Override
	public void buildRow(AddPrograma obj) {
		for(AddProgramaIes addIes : obj.getAddProgramaInstituicoes()){
			for(AddCurso addCurso : obj.getAddCursos()){
				addRow( obj.getCalendario().getDenominacao(),
						obj.getCalendario().getAnoBase(),
						CalendarUtil.format(obj.getDataFoto(), "dd/MM/yyyy - HH:mm"),
						obj.getCodigoPrograma(), 
						obj.getNomePrograma(), 
						obj.getNomeAreaAvaliacao(),
						obj.getNomeAreaBasica(),
						obj.getNomeTipoRegimeLetivo(),
						addIes.getSiglaIes(),
						addIes.getNomeIes(),
						addIes.getDataInicioVigencia(),
						addIes.getDataFimVigencia(),
						addCurso.getCodigo(),
						addCurso.getNome(),
						addCurso.getNmGrauAcademico());
			}
		}
	}

	@Override
	public void buildBody(ParametrosRelatorio parametros) {
		buildRows(addProgramaDao.findGeralRelatorioXls(	parametros.idCalendario, 
														parametros.idsIes, 
														parametros.idsPrograma, 
														parametros.idsAreaAvaliacao, 
														parametros.idsAreaConhecimento, 
														parametros.idTipoSituacao));
	}

}
