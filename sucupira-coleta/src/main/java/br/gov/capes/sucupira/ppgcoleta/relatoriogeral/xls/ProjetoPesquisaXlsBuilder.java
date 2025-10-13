package br.gov.capes.sucupira.ppgcoleta.relatoriogeral.xls;

import java.util.List;

import javax.inject.Inject;

import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.report.ParametrosRelatorio;
import br.gov.capes.arq.report.xls.AbstractXlsReportBuilder;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddContextoDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddFinanciadorProjetoDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddMembroProjetoDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddContexto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddFinanciadorProjeto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddMembroProjeto;

/**
 * Builder para a geração de relatório de {@link ProjetoPesquisa} em XLS
 * @author Jusabe Samuel
 *
 */
public class ProjetoPesquisaXlsBuilder extends AbstractXlsReportBuilder<AddContexto>{

	@Inject
	private AddContextoDao addContextoDao;
	
	@Inject
	private AddMembroProjetoDao addMembroProjetoDao;
	
	@Inject
	private AddFinanciadorProjetoDao addFinanciadorProjetoDao;
	
	@Override
	public void buildHeader() {
		addRow( "Calendário",
				"Ano do Calendário",
				"Data-Hora do Envio",
				"Código do PPG", 
				"Nome do PPG", 
				"Área de Avaliação", 
				"IES Sigla", "IES Nome",
				"Nome do Projeto de Pesquisa",
				"Linha de Pesquisa",
				"Área de Concentração",
				"Natureza do Projeto de Pesquisa",
				"Situação",
				"Data de Início",
				"Nome Membro do Projeto",
				"Categoria Membro do Projeto",
				"Membro Responsável",
				"Data Início Membro",
				"Data Fim Membro",
				"Nome do Financiador",
				"Documento do Financiador",
				"Financiador Estrangeiro (Sim/Não)",
				"Data Início Financiador",
				"Data Fim Financiador");
	}

	@Override
	public void buildRow(AddContexto obj) {
		if(isNotEmpty(obj.getAddMembros()) || isNotEmpty(obj.getAddFinanciadores())){
			
			if(isNotEmpty(obj.getAddMembros()))
				addRowSomenteProjetoMembro(obj);

			if(isNotEmpty(obj.getAddFinanciadores()))
				addRowSomenteProjetoFinanciador(obj);

		}else
			addRowSomenteProjeto(obj);
	}
	
	/**
	 * Adiciona os dados comuns do projeto de pesquisa
	 * @param addProjeto
	 * @param addIes
	 * @param values
	 */
	private void addRowSomenteProjeto(AddContexto obj) {
		addRow( obj.getAddPrograma().getCalendario().getDenominacao(),
				obj.getAddPrograma().getCalendario().getAnoBase(),
				CalendarUtil.format(obj.getAddPrograma().getDataFoto(), "dd/MM/yyyy - HH:mm"),
				obj.getAddPrograma().getCodigoPrograma(),
				obj.getAddPrograma().getNomePrograma(),
				obj.getAddPrograma().getNomeAreaAvaliacao(),
				obj.getAddPrograma().getAddProgramaIesPrincipal().getSiglaIes(),
				obj.getAddPrograma().getAddProgramaIesPrincipal().getNomeIes(),
				obj.getNomeProjeto(),
				obj.getNomeLinhaPesquisa(),
				obj.getNomeAreaConcentracao(),
				obj.getNomeNaturezaProjeto(),
				obj.getNomeTipoSituacaoAtual(),
				obj.getDataInicio());
	}
	
	/**
	 * Adiciona as linhas somente com os dados de projeto e membro de projeto
	 */
	private void addRowSomenteProjetoMembro(AddContexto obj) {
		for(AddMembroProjeto membro : obj.getAddMembros()){
			addRow( obj.getAddPrograma().getCalendario().getDenominacao(),
					obj.getAddPrograma().getCalendario().getAnoBase(),
					CalendarUtil.format(obj.getAddPrograma().getDataFoto(), "dd/MM/yyyy - HH:mm"),
					obj.getAddPrograma().getCodigoPrograma(),
					obj.getAddPrograma().getNomePrograma(),
					obj.getAddPrograma().getNomeAreaAvaliacao(),
					obj.getAddPrograma().getAddProgramaIesPrincipal().getSiglaIes(),
					obj.getAddPrograma().getAddProgramaIesPrincipal().getNomeIes(),
					obj.getNomeProjeto(),
					obj.getNomeLinhaPesquisa(),
					obj.getNomeAreaConcentracao(),
					obj.getNomeNaturezaProjeto(),
					obj.getNomeTipoSituacaoAtual(),
					obj.getDataInicio(),
					
					membro.getNome(),
					membro.getCategoria(),
					membro.isResponsavelProjeto(),
					membro.getDataInicio(),
					membro.getDataFim());
		}
	}

	/**
	 * Adiciona os dados dos financiadores do projeto
	 * @param addFinanciadores
	 * @param values
	 */
	private void addRowSomenteProjetoFinanciador(AddContexto obj) {
		for(AddFinanciadorProjeto financiador : obj.getAddFinanciadores()){
			addRow( obj.getAddPrograma().getCalendario().getDenominacao(),
					obj.getAddPrograma().getCalendario().getAnoBase(),
					CalendarUtil.format(obj.getAddPrograma().getDataFoto(), "dd/MM/yyyy - HH:mm"),
					obj.getAddPrograma().getCodigoPrograma(),
					obj.getAddPrograma().getNomePrograma(),
					obj.getAddPrograma().getNomeAreaAvaliacao(),
					obj.getAddPrograma().getAddProgramaIesPrincipal().getSiglaIes(),
					obj.getAddPrograma().getAddProgramaIesPrincipal().getNomeIes(),
					obj.getNomeProjeto(),
					obj.getNomeLinhaPesquisa(),
					obj.getNomeAreaConcentracao(),
					obj.getNomeNaturezaProjeto(),
					obj.getNomeTipoSituacaoAtual(),
					obj.getDataInicio(),
					
					//Colunas no membro
					"", //Nome
					"", //Categoria
					"", //Responsável
					"", //Inicio
					"", //Fim
					
					financiador.getAddFinanciador().getNome(),
					financiador.getAddFinanciador().getNumeroDocumento(),
					financiador.getAddFinanciador().getIdPaisFinanciador() > 0 ? financiador.getAddFinanciador().getIdPaisFinanciador() != Pais.PAIS_BRASIL : null,
					financiador.getDataInicio(),
					financiador.getDataFim());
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
	
	private List<AddContexto> getDados(ParametrosRelatorio parametros, PaginacaoListagem paginacao){
		List<AddContexto> listaObj = addContextoDao.findGeralProjetos(parametros.idCalendario, parametros.idsIes, parametros.idsPrograma, parametros.idsAreaAvaliacao, parametros.idsAreaConhecimento, parametros.idTipoSituacao, paginacao);
		if(isNotEmpty(listaObj)){
			addMembroProjetoDao.fillMembroProjeto(listaObj);
			addFinanciadorProjetoDao.fillFinanciadoresProjeto(listaObj);
		}
		return listaObj;
	}
	
}
