package br.gov.capes.sucupira.ppgcoleta.relatoriogeral.xls;

import java.util.List;

import javax.inject.Inject;

import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.report.ParametrosRelatorio;
import br.gov.capes.arq.report.xls.AbstractXlsReportBuilder;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.ppgcoleta.dao.RelatorioGeralEnvioColetaDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddDocenteDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddCategoriaDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocente;

/**
 * Builder para relatorio de {@link Docente} em XLS
 * @author Jusabe Samuel
 */
public class DocenteXlsBuilder extends AbstractXlsReportBuilder<AddDocente>{

	@Inject
	private AddDocenteDao addDocenteDao;

    @Inject
    private RelatorioGeralEnvioColetaDao relatorioGeralEnvioColetaDao;
	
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
				"Nome Docente",
				"Ano Titulação",
				"Regime de Trabalho",
				"Projetos Minter Dinter",
				"Categoria",
				"Início da Carga Horária",
				"Fim da Carga Horária",
				"Carga Horária");
	}

	@Override
	public void buildRow(AddDocente obj) {
		if(isNotEmpty(obj.getCategorias())){
			for(AddCategoriaDocente categoria : obj.getCategorias()){
				addRow( obj.getAddPrograma().getCalendario().getDenominacao(),
						obj.getAddPrograma().getCalendario().getAnoBase(),
						CalendarUtil.format(obj.getAddPrograma().getDataFoto(), "dd/MM/yyyy - HH:mm"),
						obj.getAddPrograma().getCodigoPrograma(),
						obj.getAddPrograma().getNomePrograma(),
						obj.getAddPrograma().getNomeAreaAvaliacao(),
						obj.getAddProgramaIes().getSiglaIes(),
						obj.getAddProgramaIes().getNomeIes(),
						obj.getNome(),
						obj.getDataFimTitulacao() != null ? CalendarUtil.getAno(obj.getDataFimTitulacao()) : null,
						obj.getRegimeTrabalho(),
						obj.getDescricaoMinterDinters(),
						categoria.getDenominacao(),
						categoria.getDataInicio(),
						categoria.getDataFim(),
						categoria.getCargaHorariaSemanal()
					);
			}
		}else{
			addRow( obj.getAddPrograma().getCalendario().getDenominacao(),
					obj.getAddPrograma().getCalendario().getAnoBase(),
					CalendarUtil.format(obj.getAddPrograma().getDataFoto(), "dd/MM/yyyy - HH:mm"),
					obj.getAddPrograma().getCodigoPrograma(),
					obj.getAddPrograma().getNomePrograma(),
					obj.getAddPrograma().getNomeAreaAvaliacao(),
					obj.getAddProgramaIes().getSiglaIes(),
					obj.getAddProgramaIes().getNomeIes(),
					obj.getNome(),
					obj.getDataFimTitulacao() != null ? CalendarUtil.getAno(obj.getDataFimTitulacao()) : null,
					obj.getRegimeTrabalho(),
                    obj.getDescricaoMinterDinters()
            );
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
	
	private List<AddDocente> getDados(ParametrosRelatorio parametros, PaginacaoListagem paginacao){
	      List<AddDocente> lista = addDocenteDao.findGeral(parametros.idCalendario, parametros.idsIes, parametros.idsPrograma, parametros.idsAreaAvaliacao, parametros.idsAreaConhecimento, parametros.idTipoSituacao, paginacao);
	      if(ValidatorUtil.isNotEmpty(lista)) {
	          relatorioGeralEnvioColetaDao.preencherMinterDinter(lista);
	      }
		return lista;
	}

}
