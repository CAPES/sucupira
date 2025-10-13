package br.gov.capes.sucupira.ppgcoleta.relatoriogeral.xls;

import java.util.List;

import javax.inject.Inject;

import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.report.ParametrosRelatorio;
import br.gov.capes.arq.report.xls.AbstractXlsReportBuilder;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddBancaProducaoDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddFinanciadorProducaoDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddOrientacaoDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddProducaoDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddBancaProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDiscente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddFinanciadorProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddOrientacao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;

/**
 * Builder para relatorio de {@link TrabalhoConclusao} em XLS
 * @author Jusabe Samuel
 */
public class TrabalhoConclusaoXlsBuilder extends AbstractXlsReportBuilder<AddProducao>{

	@Inject
	private AddProducaoDao addProducaoDao;
	
	@Inject
	private AddBancaProducaoDao addBancaProducaoDao;
	
	@Inject
	private AddOrientacaoDao addOrientacaoDao;
	
	@Inject
	private AddFinanciadorProducaoDao addFinanciadorProducaoDao;
	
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
				
				"Nome Trabalho de Conclusão",
				"Nome Autor",
				"Tipo do Trabalho de Conclusão",
				"Data da Defesa",
				
				"Orientador principal participou da banca?",
				"Nome Orientador",
				"Principal?",
				"Nome Membro da Banca",
				"Categoria Membro da Banca",
				
				"Tipo do Documento",
				"Número do Documento",				
				"Nome do Financiador",
				"Quantidade de Meses");
	}

	@Override
	public void buildRow(AddProducao obj) {
		addLinhasOrientador(obj);
		addLinhasBancaExaminadora(obj);
		addLinhasFinanciador(obj);
	}
	
	/**
	 * Adiciona as linhas da banca
	 * @param obj
	 */
	private void addLinhasBancaExaminadora(AddProducao obj) {
		if(isNotEmpty(obj.getBanca())){
			for(AddBancaProducao banca : obj.getBanca()){
				addRow( obj.getAddPrograma().getCalendario().getDenominacao(),
						obj.getAddPrograma().getCalendario().getAnoBase(),
						CalendarUtil.format(obj.getAddPrograma().getDataFoto(), "dd/MM/yyyy - HH:mm"),
						obj.getAddPrograma().getCodigoPrograma(),
						obj.getAddPrograma().getNomePrograma(),
						obj.getAddPrograma().getNomeAreaAvaliacao(),
						obj.getAddProgramaIes().getSiglaIes(),
						obj.getAddProgramaIes().getNomeIes(),
						obj.getNome(),
						obj.getAddAutorPrincipal().getNome(),
						obj.getSubtipoProducao(),
						obj.getDataDefesa(),
						obj.getOrienPrincipalPartBanca(),
						null, //nome orientadar
						null, //principal orientador
						banca.getNome(),
						banca.getCategoria(),
						null, //tipo documento financiador
						null, //numero documento financiador
						null, // nome financiador
						null); // qtd de meses
			}
		}
	}

	/**
	 * Adiciona as linhas dos orientadores
	 * @param obj
	 */
	private void addLinhasOrientador(AddProducao obj){
		if(isNotEmpty(obj.getAddAutorPrincipal().getAddDiscente().getOrientadores())){
			for(AddOrientacao ori : obj.getAddAutorPrincipal().getAddDiscente().getOrientadores()){
				addRow( obj.getAddPrograma().getCalendario().getDenominacao(),
						obj.getAddPrograma().getCalendario().getAnoBase(),
						CalendarUtil.format(obj.getAddPrograma().getDataFoto(), "dd/MM/yyyy - HH:mm"),
						obj.getAddPrograma().getCodigoPrograma(),
						obj.getAddPrograma().getNomePrograma(),
						obj.getAddPrograma().getNomeAreaAvaliacao(),
						obj.getAddProgramaIes().getSiglaIes(),
						obj.getAddProgramaIes().getNomeIes(),
						obj.getNome(),
						obj.getAddAutorPrincipal().getNome(),
						obj.getSubtipoProducao(),
						obj.getDataDefesa(),
						obj.getOrienPrincipalPartBanca(),
						ori.getNome(),
						ori.isPrincipal(),
						null,//nome membro
						null,//categoria membro
						null, //tipo documento financiador
						null, //numero documento financiador
						null, // nome financiador
						null); // qtd de meses
			}
		}
	}
	
	private void addLinhasFinanciador(AddProducao obj){
		if(isNotEmpty(obj.getFinanciadores())){
			for(AddFinanciadorProducao fin : obj.getFinanciadores()){
				addRow( obj.getAddPrograma().getCalendario().getDenominacao(),
						obj.getAddPrograma().getCalendario().getAnoBase(),
						CalendarUtil.format(obj.getAddPrograma().getDataFoto(), "dd/MM/yyyy - HH:mm"),
						obj.getAddPrograma().getCodigoPrograma(),
						obj.getAddPrograma().getNomePrograma(),
						obj.getAddPrograma().getNomeAreaAvaliacao(),
						obj.getAddProgramaIes().getSiglaIes(),
						obj.getAddProgramaIes().getNomeIes(),
						obj.getNome(),
						obj.getAddAutorPrincipal().getNome(),
						obj.getSubtipoProducao(),
						obj.getDataDefesa(),
						obj.getOrienPrincipalPartBanca(),
						null, //nome orientadar
						null, //principal orientador
						null,//nome membro
						null,//categoria membro
						fin.getAddFinanciador().getTipoDocumento(), //tipo documento financiador
						fin.getAddFinanciador().getNumeroDocumento(), //numero documento financiador
						fin.getAddFinanciador().getNome(), // nome financiador
						fin.getQtdMeses()); 
			}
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
	
	private List<AddProducao> getDados(ParametrosRelatorio parametros, PaginacaoListagem paginacao){
		List<AddProducao> listaObj = addProducaoDao.findGeralTrabalhoConlusao(parametros.idCalendario, parametros.idsIes, parametros.idsPrograma, parametros.idsAreaAvaliacao, parametros.idsAreaConhecimento, parametros.idTipoSituacao, paginacao);
		if(isNotEmpty(listaObj)){
			List<AddDiscente> discentes = SucupiraUtil.getPropertyValueFromList(listaObj, "addAutorPrincipal.addDiscente");
			addBancaProducaoDao.fillBancaExaminadora(listaObj);
			addOrientacaoDao.fillOrientacao(discentes);
			addFinanciadorProducaoDao.fillFinanciador(listaObj);
		}
		return listaObj;
	}

}
