package br.gov.capes.sucupira.coletaonline.negocio;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;

import javax.ejb.AsyncResult;
import javax.ejb.Asynchronous;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;

import org.apache.poi.ss.usermodel.Sheet;

import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.report.ParametrosRelatorio;
import br.gov.capes.arq.report.pdf.SucupiraPdfReportIText;
import br.gov.capes.arq.report.xls.AbstractXlsReportBuilder;
import br.gov.capes.arq.report.xls.XlsReportBuilder;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.InstituicaoEnsinoDao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.dao.FormularioProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoRelatorioDtoDao;
import br.gov.capes.sucupira.coletaonline.dominio.ItemFormularioProducao;
import br.gov.capes.sucupira.coletaonline.relatorios.dao.RelatorioProducaoIntelectualAutorConferenciaDao;
import br.gov.capes.sucupira.coletaonline.relatorios.dao.RelatorioProducaoIntelectualConferenciaDao;
import br.gov.capes.sucupira.coletaonline.relatorios.dao.RelatorioProducaoIntelectualDetalheConferenciaDao;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.RegistroRelatorioProducaoIntelectualAutorConferenciaDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.RegistroRelatorioProducaoIntelectualConferenciaDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.RegistroRelatorioProducaoIntelectualDetalheConferenciaDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.util.DadosGeraisRelatorioDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.util.ItemProducaoRelatorioDto;
import br.gov.capes.sucupira.coletaonline.relatorios.util.ProducaoRelatorioDto;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * Processador que gera o relatorio de conferência de produção intelectual
 * 
 * @author Jusabe Samuel
 *
 */
@Stateless
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class ProcessadorRelConfProducaoIntelectual extends ProcessadorRelatorioConferenciaExcel {
	
	private static final String NOME_RELATORIO_PRODUCOES = "Produções";
	private static final String NOME_RELATORIO_PRODUCOES_AUTORES = "Produções - Autores";
	private static final String NOME_RELATORIO_PRODUCOES_DETALHES = "Produções - Detalhes";
	
	private static final String[] RELATORIOS_EXCEL = new String[] {
			NOME_RELATORIO_PRODUCOES,
			NOME_RELATORIO_PRODUCOES_AUTORES,
			NOME_RELATORIO_PRODUCOES_DETALHES
		}; 
	
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorioSimples(int ano, long idPrograma, long idIes, Long idTipoProducao, Long idSubTipoProducao) throws IOException, InterruptedException, NegocioException{
		
		SucupiraTempFile xls = null;
		try {
			XlsReportBuilder builder = new XlsReportBuilder();
			Sheet planilha = builder.createSheet(NOME_RELATORIO_PRODUCOES);
			preencherPlanilhaDoRelatorioDeConferenciaDeProducoes(builder, planilha, ano, idPrograma, idIes, idTipoProducao, idSubTipoProducao);
			xls = builder.finish();
		} catch (Exception e) {
			Thread.sleep(2000);
			throw new NegocioException("Ocorreu um erro ao gerar o relatório do projeto. Tente novamente.",e);
		}
		return new AsyncResult<SucupiraTempFile>(xls);
	}
	
	private void preencherPlanilhaDoRelatorioDeConferenciaDeProducoes(XlsReportBuilder builder, Sheet planilha, int ano, long idPrograma, long idIes, Long idTipoProducao, Long idSubTipoProducao) {
		List<RegistroRelatorioProducaoIntelectualConferenciaDTO> registros = getDao(RelatorioProducaoIntelectualConferenciaDao.class).consultarDadosParaRelatorioDeConferencia(ano, idPrograma, idTipoProducao, idSubTipoProducao, idIes);
		Collections.sort(registros);
		builder.addReport(planilha, new ProducaoConferenciaSimplesXlsReportBuilder(registros));	
	}
	
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorioComAutores(int ano, long idPrograma, long idIes, Long idTipoProducao, Long idSubTipoProducao) throws IOException, InterruptedException, NegocioException{

		SucupiraTempFile xls = null;
		try {
			XlsReportBuilder builder = new XlsReportBuilder();
			Sheet planilha = builder.createSheet(NOME_RELATORIO_PRODUCOES_AUTORES);
			preencherPlanilhaDoRelatorioDeConferenciaDeProducoesComAutores(builder, planilha, ano, idPrograma, idIes, idTipoProducao, idSubTipoProducao);
			xls = builder.finish();
		} catch (Exception e) {
			Thread.sleep(2000);
			throw new NegocioException("Ocorreu um erro ao gerar o relatório do projeto. Tente novamente.",e);
		}
		return new AsyncResult<SucupiraTempFile>(xls);
	}
	
	private void preencherPlanilhaDoRelatorioDeConferenciaDeProducoesComAutores(XlsReportBuilder builder, Sheet planilha, int ano, long idPrograma, long idIes, Long idTipoProducao, Long idSubTipoProducao) {
		List<RegistroRelatorioProducaoIntelectualAutorConferenciaDTO> registros = getDao(RelatorioProducaoIntelectualAutorConferenciaDao.class).consultarDadosParaRelatorioDeConferencia(ano, idPrograma, idTipoProducao, idSubTipoProducao, idIes);
		Collections.sort(registros);
		builder.addReport(planilha, new ProducaoConferenciaComAutoresXlsReportBuilder(registros));	
	}
	
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorioComDetalhes(int ano, long idPrograma, long idIes, Long idTipoProducao, Long idSubTipoProducao) throws IOException, InterruptedException, NegocioException{
		
		SucupiraTempFile xls = null;
		try {
			XlsReportBuilder builder = new XlsReportBuilder();
			Sheet planilha = builder.createSheet(NOME_RELATORIO_PRODUCOES_DETALHES);
			preencherPlanilhaDoRelatorioDeConferenciaDeProducoesComDetalhes(builder, planilha, ano, idPrograma, idIes, idTipoProducao, idSubTipoProducao);
			xls = builder.finish();
		} catch (Exception e) {
			Thread.sleep(2000);
			throw new NegocioException("Ocorreu um erro ao gerar o relatório do projeto. Tente novamente.",e);
		}
		return new AsyncResult<SucupiraTempFile>(xls);
	}
	
	private void preencherPlanilhaDoRelatorioDeConferenciaDeProducoesComDetalhes(XlsReportBuilder builder, Sheet planilha, int ano, long idPrograma, long idIes, Long idTipoProducao, Long idSubTipoProducao) {
		List<RegistroRelatorioProducaoIntelectualDetalheConferenciaDTO> registros = getDao(RelatorioProducaoIntelectualDetalheConferenciaDao.class).consultarDadosParaRelatorioDeConferencia(ano, idPrograma, idTipoProducao, idSubTipoProducao, idIes);
		Map<Long, Long> mapaProdFormulario = new HashMap<>();
		
		for (RegistroRelatorioProducaoIntelectualDetalheConferenciaDTO dto : registros) {
			if (!mapaProdFormulario.containsKey(dto.getIdProducao()))
				mapaProdFormulario.put(dto.getIdProducao(), dto.getIdFormularioProducao());
		}
		
		List<Long> idsProds = new ArrayList<>();
		List<RegistroRelatorioProducaoIntelectualDetalheConferenciaDTO> novosItens = new ArrayList<>();
		
		// Adicionar itens do formulário que a produção não possui
		for (RegistroRelatorioProducaoIntelectualDetalheConferenciaDTO dto : registros) {
			if (!idsProds.contains(dto.getIdProducao()) && mapaProdFormulario.containsKey(dto.getIdProducao()) && mapaProdFormulario.get(dto.getIdProducao()) > 0){
				List<ItemFormularioProducao> itens =  getDao(FormularioProducaoDao.class).findItens(mapaProdFormulario.get(dto.getIdProducao()));
				
				for (ItemFormularioProducao itemFormulario : itens) {
					boolean adicionarItem = true;
					
					for (RegistroRelatorioProducaoIntelectualDetalheConferenciaDTO dtoItem : registros) {
						if (dtoItem.getIdProducao().longValue() == dto.getIdProducao().longValue() && itemFormulario.getId() == dtoItem.getIdItemFormulario()) {
							adicionarItem = false;						
							break;
						}
					}
					
					if (adicionarItem) {
						RegistroRelatorioProducaoIntelectualDetalheConferenciaDTO novoDto = CloneUtil.clone(dto);
						novoDto.setItemDetalhamento(itemFormulario.getLabel());
						novoDto.setValorItemDetalhamento("");
						
						novosItens.add(novoDto);
					}
				}
				
				idsProds.add(dto.getIdProducao());
			}
		}
		
		registros.addAll(novosItens);
		Collections.sort(registros);
		builder.addReport(planilha, new ProducaoConferenciaComDetalhesXlsReportBuilder(registros));	
	}
	
	private class ProducaoConferenciaSimplesXlsReportBuilder extends AbstractXlsReportBuilder<RegistroRelatorioProducaoIntelectualConferenciaDTO>{

		List<RegistroRelatorioProducaoIntelectualConferenciaDTO> listaDTOs;
		
				
		public ProducaoConferenciaSimplesXlsReportBuilder(List<RegistroRelatorioProducaoIntelectualConferenciaDTO> listaDTOs) {
			this.listaDTOs = listaDTOs;
		}

		@Override
		public void buildHeader() {
			addRow(	"Identificador do PPG",
					"Código do PPG",
					"Nome do PPG",
					"Área de Avaliação",
					"IES Sigla",
					"IES Nome",
					"Ano da Produção",
					"ID da Produção",
					"Nome da Produção",
					"Produção vinculada a TCC concluído",
					"Importada Lattes?",
					"Inconsistente",
					"Tipo de Produção",
					"Subtipo de Produção",
					"ISSN",
					"Título",
					"Estrato",
					"Área de Concentração",
					"Linha de Pesquisa",
					"Projeto",
					"Nome do Autor Principal",
					"Categoria do Autor Principal",
					"Entre as 5 produções mais relevantes do programa?");
		}

		@Override
		public void buildBody(ParametrosRelatorio parametros) {
			
			if (ValidatorUtil.isNotEmpty(listaDTOs))
				buildRows(listaDTOs);
			
		}

		@Override
		public void buildRow(RegistroRelatorioProducaoIntelectualConferenciaDTO registro) {
			addRowComLong( registro.getIdPrograma(),
					registro.getCodigoPrograma(),
					registro.getNomePrograma(),
					registro.getAreaAvaliacao(),
					registro.getSiglaIes(),
					registro.getNomeIes(),
					registro.getAnoProducao(),
					registro.getIdProducao(),
					registro.getNomeProducao(),
					registro.getVinculadoTCC(),
					registro.getImportadoLattes(),
					registro.getInconsistente(),
					registro.getTipoProducao(),
					registro.getSubtipoProducao(),
					registro.getIssn(),
					registro.getTitulo(),
					registro.getEstrato(),
					registro.getAreaConcentracao(),
					registro.getLinhaPesquisa(),
					registro.getProjeto(),
					registro.getNomeAutorPrincipal(),
					registro.getCategoriaAutorPrincipal(),
					registro.getProducaoRelevante());
		}
		
	}
	
	private class ProducaoConferenciaComAutoresXlsReportBuilder extends AbstractXlsReportBuilder<RegistroRelatorioProducaoIntelectualAutorConferenciaDTO>{

		List<RegistroRelatorioProducaoIntelectualAutorConferenciaDTO> listaDTOs;
		
				
		public ProducaoConferenciaComAutoresXlsReportBuilder(List<RegistroRelatorioProducaoIntelectualAutorConferenciaDTO> listaDTOs) {
			this.listaDTOs = listaDTOs;
		}

		@Override
		public void buildHeader() {
			addRow(	"Identificador do PPG",
					"Código do PPG",
					"Nome do PPG",
					"Área de Avaliação",
					"IES Sigla",
					"IES Nome",
					"Ano da Produção",
					"ID da Produção",
					"Nome da Produção",
					"Produção vinculada a TCC concluído",
					"Importada Lattes?",
					"Inconsistente",
					"Tipo de Produção",
					"Subtipo de Produção",
					"Área de Concentração",
					"Linha de Pesquisa",
					"Projeto",
					"ID Pessoa do Autor",
					"Nome do Autor",
					"Número de Ordem do Autor",
					"Categoria do Autor",
					"Entre as 5 produções mais relevantes do programa?");
		}

		@Override
		public void buildBody(ParametrosRelatorio parametros) {
			
			if (ValidatorUtil.isNotEmpty(listaDTOs))
				buildRows(listaDTOs);
			
		}

		@Override
		public void buildRow(RegistroRelatorioProducaoIntelectualAutorConferenciaDTO registro) {
			addRowComLong( registro.getIdPrograma(),
					registro.getCodigoPrograma(),
					registro.getNomePrograma(),
					registro.getAreaAvaliacao(),
					registro.getSiglaIes(),
					registro.getNomeIes(),
					registro.getAnoProducao(),
					registro.getIdProducao(),
					registro.getNomeProducao(),
					registro.getVinculadoTCC(),
					registro.getImportadoLattes(),
					registro.getInconsistente(),
					registro.getTipoProducao(),
					registro.getSubtipoProducao(),
					registro.getAreaConcentracao(),
					registro.getLinhaPesquisa(),
					registro.getProjeto(),
					registro.getIdPessoaAutor(),
					registro.getNomeAutor(),
					registro.getNumeroOrdem(),
					registro.getCategoriaAutor(),
					registro.getProducaoRelevante());
		}
		
	}
	
	private class ProducaoConferenciaComDetalhesXlsReportBuilder extends AbstractXlsReportBuilder<RegistroRelatorioProducaoIntelectualDetalheConferenciaDTO>{

		List<RegistroRelatorioProducaoIntelectualDetalheConferenciaDTO> listaDTOs;
		
				
		public ProducaoConferenciaComDetalhesXlsReportBuilder(List<RegistroRelatorioProducaoIntelectualDetalheConferenciaDTO> listaDTOs) {
			this.listaDTOs = listaDTOs;
		}

		@Override
		public void buildHeader() {
			addRow(	"Identificador do PPG",
					"Código do PPG",
					"Nome do PPG",
					"Área de Avaliação",
					"IES Sigla",
					"IES Nome",
					"Ano da Produção",
					"ID da Produção",
					"Nome da Produção",
					"Produção vinculada a TCC concluído",
					"Importada Lattes?",
					"Inconsistente",
					"Tipo de Produção",
					"Subtipo de Produção",
					"Item de Detalhamento",
					"Valor do Item de Detalhamento",
					"Área de Concentração",
					"Linha de Pesquisa",
					"Projeto",
					"Nome do Autor Principal",
					"Categoria do Autor Principal",
					"Entre as 5 produções mais relevantes do programa?");
		}

		@Override
		public void buildBody(ParametrosRelatorio parametros) {
			
			if (ValidatorUtil.isNotEmpty(listaDTOs))
				buildRows(listaDTOs);
			
		}

		@Override
		public void buildRow(RegistroRelatorioProducaoIntelectualDetalheConferenciaDTO registro) {
			addRowComLong( registro.getIdPrograma(),
					registro.getCodigoPrograma(),
					registro.getNomePrograma(),
					registro.getAreaAvaliacao(),
					registro.getSiglaIes(),
					registro.getNomeIes(),
					registro.getAnoProducao(),
					registro.getIdProducao(),
					registro.getNomeProducao(),
					registro.getVinculadoTCC(),
					registro.getImportadoLattes(),
					registro.getInconsistente(),
					registro.getTipoProducao(),
					registro.getSubtipoProducao(),
					registro.getItemDetalhamento(),
					registro.getValorItemDetalhamento(),
					registro.getAreaConcentracao(),
					registro.getLinhaPesquisa(),
					registro.getProjeto(),
					registro.getNomeAutorPrincipal(),
					registro.getCategoriaAutorPrincipal(),
					registro.getProducaoRelevante());
		}
		
	}
	
	/**
	 * Responsável pela geração de relatório de produções de participantes externos
	 * 
	 * @return
	 * @throws DocumentException 
	 * @throws Exception
	 */
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorio(long idIes, long idPrograma, boolean trazerTodasIes, long idTipoProducao, long idSubtipoProducao, int ano)throws IOException, DAOException, DocumentException{
		
		SucupiraPdfReportIText relatorio = new SucupiraPdfReportIText("Relatório de Conferência de Produção Intelectual");

		DadosGeraisRelatorioDTO dadosGerais = buildDadosGerais(idIes, idPrograma, ano);
		relatorio.addSubRelatorio(dadosGerais);
		
		boolean apenasQuadrienio = getDao(ProducaoRelatorioDtoDao.class).anoPossuiEventoQualisQuadrienio(ano);
		List<ProducaoRelatorioDto> producoes = getDao(ProducaoRelatorioDtoDao.class).findProducoesOnline(idIes, idPrograma, trazerTodasIes, idTipoProducao, idSubtipoProducao, ano, apenasQuadrienio);
		
		for (ProducaoRelatorioDto prod : producoes) {
			if (prod.getIdFormulario() > 0){
				List<ItemFormularioProducao> itens =  getDao(FormularioProducaoDao.class).findItens(prod.getIdFormulario());
				for (ItemFormularioProducao itemFormulario : itens) {
					boolean itemNaLista = false;
					for (ItemProducaoRelatorioDto itemDto : prod.getItens()) {
						if (itemFormulario.getId() == itemDto.id)
							itemNaLista = true;
					}
					
					if (!itemNaLista){
						ItemProducaoRelatorioDto novoItem = new ItemProducaoRelatorioDto();
						novoItem.id = itemFormulario.getId();
						novoItem.nome = itemFormulario.getLabel();
						novoItem.numeroOrdem = itemFormulario.getNumeroOrdem();
						prod.getItens().add(novoItem);
					}
				}
				
			}
		}
		
		relatorio.addSubRelatorio(producoes, "Produções Intelectuais");

		return new AsyncResult<SucupiraTempFile>(relatorio.finish());
	}

	/**
	 * Responsável por montar os dados gerais do relatório
	 */
	private DadosGeraisRelatorioDTO buildDadosGerais(long idIes, long idPrograma, int ano) {
		InstituicaoEnsino ies = getDao(InstituicaoEnsinoDao.class).findByIdInstituicaoEnsino(idIes);
		Programa programa = getDao(ProgramaDao.class).findNomePrograma(idPrograma);
		
		DadosGeraisRelatorioDTO dadosGerais = new DadosGeraisRelatorioDTO();
		dadosGerais.ano = ano;
		dadosGerais.idPrograma = programa.getId();
		dadosGerais.nomePrograma = programa.getNome();
		dadosGerais.codigoPrograma = programa.getCodigo();
		dadosGerais.idIes = ies.getId();
		dadosGerais.nomeIes = ies.getNmPessoa();
		dadosGerais.siglaIes = ies.getSgInstituicaoEnsino();
		
		return dadosGerais;
	}
	
	public List<String> getNomesDosRelatoriosEmExcel() {
		return Arrays.asList(RELATORIOS_EXCEL);
	}

	public Boolean preencherPlanilha(XlsReportBuilder builder, Sheet planilha, Integer ano, Long idIes, Long idPrograma) {
//		Date inicio = new Date(); 
//		System.out.println("Gerando relatório: " + planilha.getSheetName());
		if (NOME_RELATORIO_PRODUCOES.equals(planilha.getSheetName())) {
			preencherPlanilhaDoRelatorioDeConferenciaDeProducoes(builder, planilha, ano, idPrograma, idIes, null, null);
		} else if (NOME_RELATORIO_PRODUCOES_AUTORES.equals(planilha.getSheetName())) {
			preencherPlanilhaDoRelatorioDeConferenciaDeProducoesComAutores(builder, planilha, ano, idPrograma, idIes, null, null);
		} else if (NOME_RELATORIO_PRODUCOES_DETALHES.equals(planilha.getSheetName())) {
			preencherPlanilhaDoRelatorioDeConferenciaDeProducoesComDetalhes(builder, planilha, ano, idPrograma, idIes, null, null);
		}
//		Date fim = new Date();
//		System.out.println("Relatório Gerado em " + ((fim.getTime() - inicio.getTime()) / 1000) + " segundos: " + planilha.getSheetName());
		return true;
	}
	
}
