package br.gov.capes.sucupira.ppgcoleta.relatoriogeral.xls;

import javax.inject.Inject;

import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.report.ParametrosRelatorio;
import br.gov.capes.arq.report.xls.AbstractXlsReportBuilder;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddParticipanteExternoDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddParticipanteExterno;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddTipoParticipacao;

/**
 * Builder para relatorio de {@link ParticipanteProgramaIes} em XLS
 * @author Jusabe Samuel
 */
public class ParticipanteExternoXlsBuilder extends AbstractXlsReportBuilder<AddParticipanteExterno>{

	@Inject
	private AddParticipanteExternoDao addParticipanteDao;
	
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
				"Participante estrangeiro?",
				"Nome Participante",
				"Tipo de Participação",
				"Data Início",
				"Data Fim");
	}

	@Override
	public void buildRow(AddParticipanteExterno obj) {
		if(isNotEmpty(obj.getTiposParticipacao())){
			for(AddTipoParticipacao tipo : obj.getTiposParticipacao()){
				addRow( obj.getAddPrograma().getCalendario().getDenominacao(),
						obj.getAddPrograma().getCalendario().getAnoBase(),
						CalendarUtil.format(obj.getAddPrograma().getDataFoto(), "dd/MM/yyyy - HH:mm"),
						obj.getAddPrograma().getCodigoPrograma(),
						obj.getAddPrograma().getNomePrograma(),
						obj.getAddPrograma().getNomeAreaAvaliacao(),
						obj.getAddProgramaIes().getSiglaIes(),
						obj.getAddProgramaIes().getNomeIes(),
						obj.getIdNacionalidade() != Pais.PAIS_BRASIL,
						obj.getNome(),
						tipo.getTipoParticipacao(),
						tipo.getDataInicio(),
						tipo.getDataFim()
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
					obj.getIdNacionalidade() != Pais.PAIS_BRASIL,
					obj.getNome()
				);
		}
	}

	@Override
	public void buildBody(ParametrosRelatorio parametros) {
		PaginacaoListagem paginacao = criarPaginacao();
		buildRows(addParticipanteDao.findGeral(parametros.idCalendario, parametros.idsIes, parametros.idsPrograma, parametros.idsAreaAvaliacao, parametros.idsAreaConhecimento, parametros.idTipoSituacao, paginacao));
		for(int i = 2; i <= paginacao.getQuantidadePaginas(); i++){
			paginacao.setPaginaAtual(i);
			buildRows(addParticipanteDao.findGeral(parametros.idCalendario, parametros.idsIes, parametros.idsPrograma, parametros.idsAreaAvaliacao, parametros.idsAreaConhecimento, parametros.idTipoSituacao, paginacao));
		}
	}

}
