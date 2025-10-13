package br.gov.capes.sucupira.ppgcoleta.relatoriogeral.xls;

import java.util.Date;
import java.util.List;

import javax.inject.Inject;

import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.report.ParametrosRelatorio;
import br.gov.capes.arq.report.xls.AbstractXlsReportBuilder;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddDiscenteDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddOrientacaoDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDiscente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDiscenteAfastamento;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddOrientacao;

/**
 * Builder para relatorio de {@link Discente} em XLS
 * @author Jusabe Samuel
 */
public class DiscenteXlsBuilder extends AbstractXlsReportBuilder<AddDiscente>{

	@Inject
	private AddDiscenteDao addDiscentDao;
	
	@Inject
	private AddOrientacaoDao addOrientacaoDao;
	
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
				"Nome Discente",
				/*"Raça/Cor",
				"Portador de Deficiência",*/
				"Nível Discente",
				"Situação Discente",
				"Data Matrícula",
				"Data Titulação",
				"Nome Orientador",
				"Categoria Orientador",
				"Início da Orientação",
				"Fim da Orientação",
				"Orientador Principal?",
				"Motivo do Afastamento",
				"Data inicio do Afastamento",
				"Data fim do Afastamento"
				);
	}

	@Override
	public void buildRow(AddDiscente obj) {
		if(isNotEmpty(obj.getOrientadores()) && isNotEmpty(obj.getAddDiscenteAfastamentos())){
			for(AddOrientacao orientacao : obj.getOrientadores()){
				for(AddDiscenteAfastamento afastamento : obj.getAddDiscenteAfastamentos()) {
				addRow(	obj.getAddPrograma().getCalendario().getDenominacao(),
						obj.getAddPrograma().getCalendario().getAnoBase(),
						CalendarUtil.format(obj.getAddPrograma().getDataFoto(), "dd/MM/yyyy - HH:mm"),
						obj.getAddPrograma().getCodigoPrograma(),
						obj.getAddPrograma().getNomePrograma(),
						obj.getAddPrograma().getNomeAreaAvaliacao(),
						obj.getAddProgramaIes().getSiglaIes(),
						obj.getAddProgramaIes().getNomeIes(),
						obj.getNome(),
						/*obj.getNmRacaCor() == null ? "-" : obj.getNmRacaCor(),
						(obj.getNecessidadeEspecial() == null ? "-" : (obj.getNecessidadeEspecial() == true ? "Sim" : "Não")),*/
						obj.getDenominacao(),
						obj.getSituacao(),
						obj.getDataMatricula(),
						getDataTitulacao(obj),
						orientacao.getNome(),
						orientacao.getCategoria(),
						orientacao.getDataInicio(),
						orientacao.getDataFim(),
						orientacao.isPrincipal(),
						afastamento.getDsMotivoAfastamento(),
						afastamento.getDtInicioAfastamento(),
						afastamento.getDtFimAfastamento()
					);
				}
			}
		}
			if(!isNotEmpty(obj.getOrientadores()) && isNotEmpty(obj.getAddDiscenteAfastamentos())){
					for(AddDiscenteAfastamento afastamento : obj.getAddDiscenteAfastamentos()) {
					addRow(	obj.getAddPrograma().getCalendario().getDenominacao(),
							obj.getAddPrograma().getCalendario().getAnoBase(),
							CalendarUtil.format(obj.getAddPrograma().getDataFoto(), "dd/MM/yyyy - HH:mm"),
							obj.getAddPrograma().getCodigoPrograma(),
							obj.getAddPrograma().getNomePrograma(),
							obj.getAddPrograma().getNomeAreaAvaliacao(),
							obj.getAddProgramaIes().getSiglaIes(),
							obj.getAddProgramaIes().getNomeIes(),
							obj.getNome(),
							/*obj.getNmRacaCor() == null ? "-" : obj.getNmRacaCor(),
							(obj.getNecessidadeEspecial() == null ? "-" : (obj.getNecessidadeEspecial() == true ? "Sim" : "Não")),*/
							obj.getDenominacao(),
							obj.getSituacao(),
							obj.getDataMatricula(),
							getDataTitulacao(obj),
							"",
							"",
							"",
							"",
							"",
							afastamento.getDsMotivoAfastamento(),
							afastamento.getDtInicioAfastamento(),
							afastamento.getDtFimAfastamento()
						);
					}
			}
					if(isNotEmpty(obj.getOrientadores()) && !isNotEmpty(obj.getAddDiscenteAfastamentos())){
						for(AddOrientacao orientacao : obj.getOrientadores()){
							addRow(	obj.getAddPrograma().getCalendario().getDenominacao(),
									obj.getAddPrograma().getCalendario().getAnoBase(),
									CalendarUtil.format(obj.getAddPrograma().getDataFoto(), "dd/MM/yyyy - HH:mm"),
									obj.getAddPrograma().getCodigoPrograma(),
									obj.getAddPrograma().getNomePrograma(),
									obj.getAddPrograma().getNomeAreaAvaliacao(),
									obj.getAddProgramaIes().getSiglaIes(),
									obj.getAddProgramaIes().getNomeIes(),
									obj.getNome(),
									/*obj.getNmRacaCor() == null ? "-" : obj.getNmRacaCor(),
									(obj.getNecessidadeEspecial() == null ? "-" : (obj.getNecessidadeEspecial() == true ? "Sim" : "Não")),*/
									obj.getDenominacao(),
									obj.getSituacao(),
									obj.getDataMatricula(),
									getDataTitulacao(obj),
									orientacao.getNome(),
									orientacao.getCategoria(),
									orientacao.getDataInicio(),
									orientacao.getDataFim(),
									orientacao.isPrincipal(),
									"",
									"",
									""
								);
							}
					}
						if(!isNotEmpty(obj.getOrientadores()) && !isNotEmpty(obj.getAddDiscenteAfastamentos())){
								addRow(	obj.getAddPrograma().getCalendario().getDenominacao(),
										obj.getAddPrograma().getCalendario().getAnoBase(),
										CalendarUtil.format(obj.getAddPrograma().getDataFoto(), "dd/MM/yyyy - HH:mm"),
										obj.getAddPrograma().getCodigoPrograma(),
										obj.getAddPrograma().getNomePrograma(),
										obj.getAddPrograma().getNomeAreaAvaliacao(),
										obj.getAddProgramaIes().getSiglaIes(),
										obj.getAddProgramaIes().getNomeIes(),
										obj.getNome(),
										/*obj.getNmRacaCor() == null ? "-" : obj.getNmRacaCor(),
										(obj.getNecessidadeEspecial() == null ? "-" : (obj.getNecessidadeEspecial() == true ? "Sim" : "Não")),*/
										obj.getDenominacao(),
										obj.getSituacao(),
										obj.getDataMatricula(),
										getDataTitulacao(obj)
									);
								}
							
	}

	private Date getDataTitulacao(AddDiscente obj) {
		Date dataTitulacao = null;
		if(obj.getIdSituacao() == DiscenteSituacao.TITULADO || obj.getIdSituacao() == DiscenteSituacao.MUDANCA_COM_DEFESA)
			dataTitulacao = obj.getDataSituacao();
		return dataTitulacao;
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
	
	private List<AddDiscente> getDados(ParametrosRelatorio parametros, PaginacaoListagem paginacao){
		List<AddDiscente> listaObj = addDiscentDao.findGeral(parametros.idCalendario, parametros.idsIes, parametros.idsPrograma, parametros.idsAreaAvaliacao, parametros.idsAreaConhecimento, parametros.idTipoSituacao, paginacao);
		if(isNotEmpty(listaObj)){
			addOrientacaoDao.fillOrientacao(listaObj);
		}
		return listaObj;
	}

}
