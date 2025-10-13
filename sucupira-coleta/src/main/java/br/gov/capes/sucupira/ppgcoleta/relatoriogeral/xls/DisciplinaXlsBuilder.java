package br.gov.capes.sucupira.ppgcoleta.relatoriogeral.xls;

import javax.inject.Inject;

import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.report.ParametrosRelatorio;
import br.gov.capes.arq.report.xls.AbstractXlsReportBuilder;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddDisciplinaDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDisciplina;

/**
 * Builder para relatorio de {@link Disciplina} em XLS
 * @author Jusabe Samuel
 */
public class DisciplinaXlsBuilder extends AbstractXlsReportBuilder<AddDisciplina>{

	@Inject
	private AddDisciplinaDao addDisciplinaDao;
	
	@Override
	public void buildHeader() {
		addRow(	"Calendário",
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
				"Nome da Disciplina",
				"Quantidade de Créditos");
	}

	@Override
	public void buildRow(AddDisciplina obj) {
		addRow( obj.getAddPrograma().getCalendario().getDenominacao(),
				obj.getAddPrograma().getCalendario().getAnoBase(),
				CalendarUtil.format(obj.getAddPrograma().getDataFoto(), "dd/MM/yyyy - HH:mm"),
				obj.getAddPrograma().getCodigoPrograma(),
				obj.getAddPrograma().getNomePrograma(),
				obj.getAddPrograma().getNomeAreaAvaliacao(),
				obj.getAddProgramaIes().getSiglaIes(),
				obj.getAddProgramaIes().getNomeIes(),
				obj.getAddCurso().getNome(),
				obj.getAddCurso().getCodigo(),
				obj.getAddCurso().getNmGrauAcademico(),
				obj.getNomeDisciplina(),
				obj.getQtdCreditos());
	}

	@Override
	public void buildBody(ParametrosRelatorio parametros) {
		PaginacaoListagem paginacao = criarPaginacao();
		buildRows(addDisciplinaDao.findGeral(parametros.idCalendario, parametros.idsIes, parametros.idsPrograma, parametros.idsAreaAvaliacao, parametros.idsAreaConhecimento, parametros.idTipoSituacao, paginacao));
		for(int i = 2; i <= paginacao.getQuantidadePaginas(); i++){
			paginacao.setPaginaAtual(i);
			buildRows(addDisciplinaDao.findGeral(parametros.idCalendario, parametros.idsIes, parametros.idsPrograma, parametros.idsAreaAvaliacao, parametros.idsAreaConhecimento, parametros.idTipoSituacao, paginacao));
		}
	}

}
