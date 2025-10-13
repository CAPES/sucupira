package br.gov.capes.sucupira.ppgcoleta.relatoriogeral.xls;

import javax.inject.Inject;

import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.report.ParametrosRelatorio;
import br.gov.capes.arq.report.xls.AbstractXlsReportBuilder;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.sucupira.coletaonline.dominio.Turma;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddDisciplinaTurmaDocenteDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDisciplinaTurmaDocente;

/**
 * Builder para relatorio de {@link Turma} em XLS
 * @author Jusabe Samuel
 */
public class TurmaXlsBuilder extends AbstractXlsReportBuilder<AddDisciplinaTurmaDocente>{

	@Inject
	private AddDisciplinaTurmaDocenteDao addDisciplinaTurmaDocenteDao;
	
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
				"Nome do Curso",
				"Código do Curso",
				"Nível do Curso",
				"Período Turma",
				"Nome Turma",
				"Disciplina",
				"Nome membro da turma",
				"Categoria do membro da turma",
				"Responsável pela Turma?");
	}

	@Override
	public void buildRow(AddDisciplinaTurmaDocente obj) {
		addRow( obj.getAddPrograma().getCalendario().getDenominacao(),
				obj.getAddPrograma().getCalendario().getAnoBase(),
				CalendarUtil.format(obj.getAddPrograma().getDataFoto(), "dd/MM/yyyy - HH:mm"),
				obj.getAddPrograma().getCodigoPrograma(),
				obj.getAddPrograma().getNomePrograma(),
				obj.getAddPrograma().getNomeAreaAvaliacao(),
				obj.getAddProgramaIes().getSiglaIes(),
				obj.getAddProgramaIes().getNomeIes(),
				obj.getAddDisciplina().getAddCurso().getNome(),
				obj.getAddDisciplina().getAddCurso().getCodigo(),
				obj.getAddDisciplina().getAddCurso().getNmGrauAcademico(),
				obj.getCodigoRegimeLetivo(),
				obj.getNomeTurma(),
				obj.getAddDisciplina().getNomeDisciplina(),
				obj.getNome(),
				obj.getCategoria(),
				obj.isResponsavelTurma());
	}

	@Override
	public void buildBody(ParametrosRelatorio parametros) {
		PaginacaoListagem paginacao = criarPaginacao();
		buildRows(addDisciplinaTurmaDocenteDao.findGeralTurmas(parametros.idCalendario, parametros.idsIes, parametros.idsPrograma, parametros.idsAreaAvaliacao, parametros.idsAreaConhecimento, parametros.idTipoSituacao, paginacao));
		for(int i = 2; i <= paginacao.getQuantidadePaginas(); i++){
			paginacao.setPaginaAtual(i);
			buildRows(addDisciplinaTurmaDocenteDao.findGeralTurmas(parametros.idCalendario, parametros.idsIes, parametros.idsPrograma, parametros.idsAreaAvaliacao, parametros.idsAreaConhecimento, parametros.idTipoSituacao, paginacao));
		}
	}

}
