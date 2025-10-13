package br.gov.capes.sucupira.qualis.jsf;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import javax.ejb.EJB;

import org.apache.myfaces.custom.fileupload.UploadedFile;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupira.qualis.dao.ComissaoClientelaQualisDao;
import br.gov.capes.sucupira.qualis.dominio.AnoEventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.ClassificacaoVeiculo;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.VeiculoPublicacao;
import br.gov.capes.sucupira.qualis.negocio.ProcessadorRelatorioClassificacao;
import br.gov.capes.sucupira.qualis.relatorio.DadosRelatorioBaseProducao;
import br.gov.capes.sucupira.qualis.relatorio.DadosRelatorioBaseVeiculo;
import br.gov.capes.sucupira.qualis.relatorio.DadosVeiculoExtracao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import jxl.read.biff.BiffException;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public abstract class AbstractRelatorioClassificacao extends SucupiraMBean<ClassificacaoVeiculo>{
	
	private static final long COMISSAO = 1;
	
	private static final long COORDENADOR = 2;
	
	private static final long DAV = 3;
	
	private static final long TODOS_VEICULOS_POR_AREA = 4;
	
	@EJB
	private ProcessadorRelatorioClassificacao processadorRelatorio;
	
	private DadosRelatorioBaseVeiculo dados;
	
	private DadosRelatorioBaseProducao dadosProducao;
	
	private long tipoRelatorio;
	
	protected UploadedFile anexoArquivoXls;
	
	protected UploadedFile anexoArquivoXlsDav;
	
	private Future<SucupiraTempFile> result;
	
	private SucupiraTempFile arquivo;
	
	private void inicializa(){
		dados = new DadosRelatorioBaseVeiculo();
		dadosProducao = new DadosRelatorioBaseProducao();
	}
	
	/**
	 * 
	 */
	public void inicializaArquivos(){
		result = null;
		arquivo = null;
	}
	
	/**
	 * 
	 * @param evento
	 * @param area
	 * @param subtipoProducao
	 * @param veiculos
	 * @throws Exception
	 */
	public synchronized void gerarRelatorio(EventoClassificacao evento, AreaAvaliacao area, SubtipoProducao subtipoProducao, List<VeiculoPublicacao> veiculos) throws Exception{
		inicializa();
		inicializaArquivos();
		
		if(result != null)
			addMensagemErro("Existe outro relatório sendo gerado, por favor aguarde alguns minutos e tente novamente.");
		else{
			dados.setArea(area);
			dados.setEvento(evento);
			dados.setSubtipoProducao(getGenericDao().findByPrimaryKey(subtipoProducao));
			dados.setComissao(getDao(ComissaoClientelaQualisDao.class).findByEventoArea(evento.getId(), area.getId(), null));
			dados.setVeiculos(veiculos);
		}
		
		gerarRelatorio();
	}
	
	public synchronized void gerarRelatorio(Map<Long, List<VeiculoPublicacao>> mapaAreaVeiculos) throws Exception{
		inicializa();
		inicializaArquivos();
		
		if(result != null)
			addMensagemErro("Existe outro relatório sendo gerado, por favor aguarde alguns minutos e tente novamente.");
		else
			dados.setMapaAreaVeiculos(mapaAreaVeiculos);
		
		gerarRelatorio();
	}
	
	public synchronized void gerarRelatorioProducao(EventoClassificacao evento, AreaAvaliacao area, SubtipoProducao subtipoProducao, List<AddProducao> producoes) throws Exception{
		inicializa();
		inicializaArquivos();
		
		if(result != null)
			addMensagemErro("Existe outro relatório sendo gerado, por favor aguarde alguns minutos e tente novamente.");
		else{
			dadosProducao.setArea(area);
			dadosProducao.setEvento(evento);
			dadosProducao.setSubtipoProducao(getGenericDao().findByPrimaryKey(subtipoProducao));
			dadosProducao.setComissao(getDao(ComissaoClientelaQualisDao.class).findByEventoArea(evento.getId(), area.getId(), null));
			dadosProducao.setProducoes(producoes);
			dadosProducao.getEvento().setAnosEvento(getGenericDao().findByField(AnoEventoClassificacao.class, "evento.id", dadosProducao.getEvento().getId()));
		}		
		
		if(isRelatorioComissao()){
			result = processadorRelatorio.gerarRelatorioIndicacaoComissao(dadosProducao);
		} else if(isRelatorioCoordenador()) {
			result = processadorRelatorio.gerarRelatorioClassificacaoCoordenador(dadosProducao);
		} else if(isRelatorioDav())
			result = processadorRelatorio.gerarRelatorioProducaoDav(dadosProducao);
	}
	
	/**
	 * 
	 * @throws Exception
	 */
	private void gerarRelatorio() throws Exception{
		if(isRelatorioComissao())
			gerarRelatorioComissao();
		else if(isRelatorioCoordenador())
			gerarRelatorioCoordenador();
		else if(isRelatorioDav())
			gerarRelatorioDav();
		else if(isRelatorioTodosVeiculosPorArea())
			gerarRelatorioTodasAreasVeiculos();
	}
	
	/**
	 * 
	 * @throws Exception
	 */
	private void gerarRelatorioComissao() throws Exception{
		result = processadorRelatorio.gerarRelatorioComissao(dados);
	}
	
	/**
	 * 
	 * @throws Exception
	 */
	private void gerarRelatorioCoordenador() throws Exception{
		result = processadorRelatorio.gerarRelatorioCoordenador(dados);
	}
	
	private void gerarRelatorioDav() throws Exception{
		result = processadorRelatorio.gerarRelatorioDav(dados);
	}
	
	private void gerarRelatorioTodasAreasVeiculos() throws Exception{
		result = processadorRelatorio.gerarRelatorioTodasAreasVeiculos(dados);
	}
	
	/**
	 * 
	 * @return
	 * @throws Exception
	 */
	public boolean isAtivo() throws Exception{
		return !isRelatorioPronto() && isLoadAtivo();
	}
	
	/**
	 * 
	 * @return
	 * @throws Exception
	 */
	public boolean isRelatorioPronto() throws Exception{
		if(arquivo != null )
			return true;
					
		if(result != null && result.isDone()){
			
			try {
				arquivo =  result.get();
			} catch (CancellationException | InterruptedException | ExecutionException e) {
				result = null;
				throw new Exception(e);
			}
			
			result = null;
			return true;
		}else{
			return false;
		}
	}
	
	/**
	 * 
	 * @return
	 */
	private boolean isLoadAtivo(){
		return result != null && !result.isDone();
	}
	
	/**
	 * 
	 * @return
	 * @throws Exception
	 */
	public String realizarDownload() throws Exception{
		if(arquivo == null)
			return null;
		
		realizarDownloadArquivo(arquivo, "xls", StringUtil.removeEnd(arquivo.getName(), ".tmp"));
		
		return null;
	}
	
	public Map<Long, DadosVeiculoExtracao> getConteudoRelatorio() throws BiffException, NegocioException, IOException{
		if(!validaArquivo())
			return null;
		
		if(!validaLayoutArquivoPeriodicos())
			return null;
		
		Map<Long, DadosVeiculoExtracao> dados = new HashMap<Long, DadosVeiculoExtracao>();
		
		if(isXLSX())
			dados = extrairDadosXLSX(anexoArquivoXls.getInputStream());
		else if(isXLS())
			dados = extrairDadosXLS(anexoArquivoXls.getInputStream());
		
		anexoArquivoXls = null;
		
		return dados;
	}
	
	public Map<Long, DadosVeiculoExtracao> getConteudoRelatorioDav() throws BiffException, NegocioException, IOException{
		if(!validaArquivoDav())
			return null;
		
		if(!validaLayoutArquivoDavPeriodicos())
			return null;
		
		Map<Long, DadosVeiculoExtracao> dados = new HashMap<Long, DadosVeiculoExtracao>();
		
		if(isXLSXDav())
			dados = extrairDadosXLSXDav(anexoArquivoXlsDav.getInputStream());
		else if(isXLSDav())
			dados = extrairDadosXLSDav(anexoArquivoXlsDav.getInputStream());
		
		anexoArquivoXlsDav = null;
		
		return dados;
	}
	
	public Map<Long, String> getConteudoRelatorioProducao() throws BiffException, NegocioException, IOException{
		if(!validaArquivo())
			return null;
		
		Map<Long, String> dados = new HashMap<Long, String>();
		
		if(isXLSX())
			dados = extrairDadosXLSXProducao(anexoArquivoXls.getInputStream());
		else if(isXLS())
			dados = extrairDadosXLSProducao(anexoArquivoXls.getInputStream());
		
		anexoArquivoXls = null;
		
		return dados;
	}
	
	/**
	 * Responsável por extrair os dados do arquivo importado de classificação de veículos.
	 * 
	 * @param arquivo
	 * @return
	 * @throws BiffException
	 * @throws IOException
	 * @throws NegocioException 
	 */
	private Map<Long, DadosVeiculoExtracao> extrairDadosXLS(InputStream arquivo) throws BiffException, IOException, NegocioException {
		HSSFWorkbook workbook = new HSSFWorkbook(arquivo);
		
		HSSFSheet sheet = workbook.getSheetAt(0);
		
//		processadorRelatorio.verificaRelatorioValido(sheet.getPassword());
		
		Map<Long, DadosVeiculoExtracao> dados = new HashMap<Long, DadosVeiculoExtracao>();
		
		try {
			Iterator<Row> rowIterator = sheet.iterator();
			
			while(rowIterator.hasNext()){
	            Row row = rowIterator.next();
	            
	           if(row.getCell(0) != null && row.getCell(0).getCellType() == Cell.CELL_TYPE_NUMERIC){
	        		DadosVeiculoExtracao linha = new DadosVeiculoExtracao();
	        		linha.setIdVeiculo((long) row.getCell(0).getNumericCellValue());
	        		
	        		if(row.getCell(1) != null)
	        			linha.setIssn(row.getCell(1).getStringCellValue());
	        		
	        		linha.setTitulo(row.getCell(3).getStringCellValue());
	        		
	        		if(row.getCell(4) != null)
	        			linha.setEstrato(StringUtil.trim(row.getCell(4).toString().toUpperCase()));
	        		
	        		if(row.getCell(5) != null)
	        			linha.setPeriodico(row.getCell(5).getStringCellValue());
	        		
	        		linha.verificaEstratosPeriodico();
	        		
	        		dados.put(linha.getIdVeiculo(), linha);
	        	}
	        }
		} catch (IllegalStateException e) {
			dados = new HashMap<Long, DadosVeiculoExtracao>();
		}
		
		return dados;
	}
	
	private Map<Long, DadosVeiculoExtracao> extrairDadosXLSDav(InputStream arquivo) throws BiffException, IOException, NegocioException {
		HSSFWorkbook workbook = new HSSFWorkbook(arquivo);
		
		HSSFSheet sheet = workbook.getSheetAt(0);
		
//		processadorRelatorio.verificaRelatorioValido(sheet.getPassword());
		
		Map<Long, DadosVeiculoExtracao> dados = new HashMap<Long, DadosVeiculoExtracao>();
		
		try {
			Iterator<Row> rowIterator = sheet.iterator();
			
			while(rowIterator.hasNext()){
	            Row row = rowIterator.next();
	            
	           if((row.getRowNum() == 0 && row.getCell(5) == null) || 
	            	(row.getRowNum() == 1 && (row.getCell(0) == null || row.getCell(0).getCellType() != Cell.CELL_TYPE_NUMERIC)))
	            	return dados;
	            
	            if(row.getRowNum() > 0){
	            	DadosVeiculoExtracao linha = new DadosVeiculoExtracao();
	        		linha.setIdVeiculo((long) row.getCell(0).getNumericCellValue());
	        		
	        		if(row.getCell(1) != null)
	        			linha.setIssn(row.getCell(1).getStringCellValue());
	        		
	        		if(row.getCell(2) != null && row.getCell(2).getCellType() == Cell.CELL_TYPE_NUMERIC)
	        			linha.setIdVeiculoUnificado((long) row.getCell(2).getNumericCellValue());
	        		
	        		if(row.getCell(3) != null)
	        			linha.setIssnL(row.getCell(3).getStringCellValue());
	        		
	        		if(row.getCell(4) != null)
	        			linha.setEstrato(StringUtil.trim(row.getCell(4).toString().toUpperCase()));
	        		
	        		if(row.getCell(5) != null)
	        			linha.setPeriodico(row.getCell(5).getStringCellValue());
	        		
	        		linha.verificaEstratosPeriodico();
	        		
	        		dados.put(linha.getIdVeiculo(), linha);
	            }
	        }
		} catch (IllegalStateException e) {
			dados = new HashMap<Long, DadosVeiculoExtracao>();
		}
		
		return dados;
	}
	
	/**
	 * Responsável por extrair os dados do arquivo importado de classificação de veículos.
	 * 
	 * @param arquivo
	 * @return
	 * @throws BiffException
	 * @throws IOException
	 * @throws NegocioException 
	 */
	private Map<Long, String> extrairDadosXLSProducao(InputStream arquivo) throws BiffException, IOException, NegocioException {
		HSSFWorkbook workbook = new HSSFWorkbook(arquivo);
		
		HSSFSheet sheet = workbook.getSheetAt(0);
		
		processadorRelatorio.verificaRelatorioValido(sheet.getPassword());
		
		Map<Long, String> dados = new HashMap<Long, String>();
		
		try {
			Iterator<Row> rowIterator = sheet.iterator();
			
			boolean chegouNosDadosDaProducao = false;
			while(rowIterator.hasNext()){
	            Row row = rowIterator.next();            
	            if(row.getCell(0) != null && row.getCell(0).getStringCellValue().equals("Produção")) {
	            	chegouNosDadosDaProducao = true;
	            	continue;
	            }
	            
	            if(chegouNosDadosDaProducao && row.getCell(4) != null)
	            	dados.put((long) row.getCell(100).getNumericCellValue(), StringUtil.trim(row.getCell(4).toString().toUpperCase()));
	        }
			
			return dados;
		} catch(IllegalStateException e) {
			dados = new HashMap<Long, String>();
		}
		
		return dados;
	}
	
	/**
	 * 
	 * @param arquivo
	 * @return
	 * @throws BiffException
	 * @throws IOException
	 * @throws NegocioException
	 */
	private Map<Long, DadosVeiculoExtracao> extrairDadosXLSX(InputStream arquivo) throws BiffException, IOException, NegocioException {
		XSSFWorkbook workbook = new XSSFWorkbook(arquivo);
		
		XSSFSheet sheet = workbook.getSheetAt(0);
		
		Map<Long, DadosVeiculoExtracao> dados = new HashMap<Long, DadosVeiculoExtracao>();
		
		try {
			Iterator<Row> rowIterator = sheet.iterator();
			
			while(rowIterator.hasNext()) {
	            Row row = rowIterator.next();
	            
	            if(row.getCell(0) != null && row.getCell(0).getCellType() == Cell.CELL_TYPE_NUMERIC){
            		DadosVeiculoExtracao linha = new DadosVeiculoExtracao();
            		linha.setIdVeiculo((long) row.getCell(0).getNumericCellValue());
            		
            		if(row.getCell(1) != null)
	        			linha.setIssn(row.getCell(1).getStringCellValue());
            		
            		linha.setTitulo(row.getCell(3).getStringCellValue());
            		
            		if(row.getCell(4) != null)
            			linha.setEstrato(StringUtil.trim(row.getCell(4).toString().toUpperCase()));
            		
            		if(row.getCell(5) != null)
            			linha.setPeriodico(row.getCell(5).getStringCellValue());
            		
            		linha.verificaEstratosPeriodico();
            		
            		dados.put(linha.getIdVeiculo(), linha);
            	}
	        }
		} catch (IllegalStateException e) {
			dados = new HashMap<Long, DadosVeiculoExtracao>();
		}
		
		return dados;
	}
	
	private Map<Long, DadosVeiculoExtracao> extrairDadosXLSXDav(InputStream arquivo) throws BiffException, IOException, NegocioException {
		XSSFWorkbook workbook = new XSSFWorkbook(arquivo);
		
		XSSFSheet sheet = workbook.getSheetAt(0);
		
		Map<Long, DadosVeiculoExtracao> dados = new HashMap<Long, DadosVeiculoExtracao>();
		
		try {
			Iterator<Row> rowIterator = sheet.iterator();
			
			while(rowIterator.hasNext()) {
				Row row = rowIterator.next();
				
				if((row.getRowNum() == 0 && row.getCell(5) == null) || 
	            	(row.getRowNum() == 1 && (row.getCell(0) == null || row.getCell(0).getCellType() != Cell.CELL_TYPE_NUMERIC)))
	            	return dados;
	            
				if(row.getRowNum() > 0){
					DadosVeiculoExtracao linha = new DadosVeiculoExtracao();
	        		linha.setIdVeiculo((long) row.getCell(0).getNumericCellValue());
	        		
	        		if(row.getCell(1) != null)
	        			linha.setIssn(row.getCell(1).getStringCellValue());
	        		
	        		if(row.getCell(2) != null && row.getCell(2).getCellType() == Cell.CELL_TYPE_NUMERIC)
	        			linha.setIdVeiculoUnificado((long) row.getCell(2).getNumericCellValue());
	        		
	        		if(row.getCell(3) != null)
	        			linha.setIssnL(row.getCell(3).getStringCellValue());
	        		
	        		if(row.getCell(4) != null)
	        			linha.setEstrato(StringUtil.trim(row.getCell(4).toString().toUpperCase()));
	        		
	        		if(row.getCell(5) != null)
	        			linha.setPeriodico(row.getCell(5).getStringCellValue());
	        		
	        		linha.verificaEstratosPeriodico();
	        		
	        		dados.put(linha.getIdVeiculo(), linha);
				}
	        }
		} catch (IllegalStateException e) {
			dados = new HashMap<Long, DadosVeiculoExtracao>();
		}
		
		return dados;
	}
	
	/**
	 * 
	 * @param arquivo
	 * @return
	 * @throws BiffException
	 * @throws IOException
	 * @throws NegocioException
	 */
	private Map<Long, String> extrairDadosXLSXProducao(InputStream arquivo) throws BiffException, IOException, NegocioException {
		XSSFWorkbook workbook = new XSSFWorkbook(arquivo);
		
		XSSFSheet sheet = workbook.getSheetAt(0);
		
		Map<Long, String> dados = new HashMap<Long, String>();
		
		try {
			Iterator<Row> rowIterator = sheet.iterator();
			
			boolean chegouNosDadosDaProducao = false;
			while(rowIterator.hasNext()) {
	            Row row = rowIterator.next();            
	            if(row.getCell(0) != null && row.getCell(0).getStringCellValue().equals("Produção")) {
	            	chegouNosDadosDaProducao = true;
	            	continue;
	            }            
	            if(chegouNosDadosDaProducao && row.getCell(4) != null)            		
	            	dados.put((long) row.getCell(100).getNumericCellValue(), StringUtil.trim(row.getCell(4).toString().toUpperCase()));
	        }
		} catch (IllegalStateException e) {
			dados = new HashMap<Long, String>();
		}
		
		return dados;
	}
	
	/**
	 * Valida os arquivos de classificação que serão importados.
	 * 
	 * @return
	 */
	public boolean validaArquivo(){
		if(anexoArquivoXls == null){
			addMensagemErro("É necessário informar um arquivo para enviar.");
			return false;
		}
		
		if(!isXLS() && !isXLSX()){
			addMensagemErro("Não é possível anexar este documento. Extensão inválida.");
			return false;
		}
		
		if(anexoArquivoXls.getSize() > 5242880){
			addMensagemErro("Não é possível enviar um arquivo cujo tamanho seja superior a 5MB.");
			return false;
		}
		
		return true;
	}
	
	public boolean validaArquivoDav(){
		if(anexoArquivoXlsDav == null){
			addMensagemErro("É necessário informar um arquivo para enviar.");
			return false;
		}
		
		if(!isXLSDav() && !isXLSXDav()){
			addMensagemErro("Não é possível anexar este documento. Extensão inválida.");
			return false;
		}
		
		if(anexoArquivoXlsDav.getSize() > 5242880){
			addMensagemErro("Não é possível enviar um arquivo cujo tamanho seja superior a 5MB.");
			return false;
		}
		
		return true;
	}
	
	private boolean validaLayoutArquivoPeriodicos() throws IOException{
		Iterator<Row> rowIterator = null;
		
		if(isXLSX()){
			XSSFWorkbook workbook = new XSSFWorkbook(anexoArquivoXls.getInputStream());
			XSSFSheet sheet = workbook.getSheetAt(0);
			rowIterator = sheet.iterator();
		} else if(isXLS()){
			HSSFWorkbook workbook = new HSSFWorkbook(anexoArquivoXls.getInputStream());
			HSSFSheet sheet = workbook.getSheetAt(0);
			rowIterator = sheet.iterator();
		}
		
		while(rowIterator.hasNext()) {
            Row row = rowIterator.next();
            
            if((row.getRowNum() == 0 && (row.getCell(0).getCellType() != Cell.CELL_TYPE_STRING || 
            		!row.getCell(0).getStringCellValue().equals("Dados da Classificação de Veículos de Publicação"))) 
    			||
    			(row.getRowNum() == 1 && row.getCell(0) != null)
    			||
    			(row.getRowNum() == 2 &&
    				(row.getCell(0).getCellType() != Cell.CELL_TYPE_STRING || !row.getCell(0).getStringCellValue().equalsIgnoreCase("ID_VEICULO") ||
    				row.getCell(1).getCellType() != Cell.CELL_TYPE_STRING || !row.getCell(1).getStringCellValue().equalsIgnoreCase("ISSN") ||
    				row.getCell(2).getCellType() != Cell.CELL_TYPE_STRING || !row.getCell(2).getStringCellValue().equalsIgnoreCase("ISSN-L") ||
    				row.getCell(3).getCellType() != Cell.CELL_TYPE_STRING || !row.getCell(3).getStringCellValue().equalsIgnoreCase("Veículo") ||
    				row.getCell(4).getCellType() != Cell.CELL_TYPE_STRING || !row.getCell(4).getStringCellValue().equalsIgnoreCase("Estrato") ||
    				row.getCell(5).getCellType() != Cell.CELL_TYPE_STRING || !row.getCell(5).getStringCellValue().equalsIgnoreCase("Periódico?"))))
    			return false;
            
            if(row.getRowNum() > 2)
            	return true;
        }
		
		return false;
	}
	
	private boolean validaLayoutArquivoDavPeriodicos() throws IOException{
		Iterator<Row> rowIterator = null;
		
		if(isXLSXDav()){
			XSSFWorkbook workbook = new XSSFWorkbook(anexoArquivoXlsDav.getInputStream());
			XSSFSheet sheet = workbook.getSheetAt(0);
			rowIterator = sheet.iterator();
		} else if(isXLSDav()){
			HSSFWorkbook workbook = new HSSFWorkbook(anexoArquivoXlsDav.getInputStream());
			HSSFSheet sheet = workbook.getSheetAt(0);
			rowIterator = sheet.iterator();
		}
		
		while(rowIterator.hasNext()) {
            Row row = rowIterator.next();
            
            if(row.getRowNum() == 0 &&
    			(row.getCell(0).getCellType() != Cell.CELL_TYPE_STRING || !row.getCell(0).getStringCellValue().equalsIgnoreCase("id_veiculo_publicacao") ||
    			row.getCell(1).getCellType() != Cell.CELL_TYPE_STRING || !row.getCell(1).getStringCellValue().equalsIgnoreCase("issn_veiculo_principal") ||
    			row.getCell(2).getCellType() != Cell.CELL_TYPE_STRING || !row.getCell(2).getStringCellValue().equalsIgnoreCase("id_veiculo_unificado") ||
    			row.getCell(3).getCellType() != Cell.CELL_TYPE_STRING || !row.getCell(3).getStringCellValue().equalsIgnoreCase("issn_l") ||
    			row.getCell(4).getCellType() != Cell.CELL_TYPE_STRING || !row.getCell(4).getStringCellValue().equalsIgnoreCase("ESTRATO") ||
    			row.getCell(5).getCellType() != Cell.CELL_TYPE_STRING || !row.getCell(5).getStringCellValue().equalsIgnoreCase("PERIÓDICO")))
    			return false;
            
            if(row.getRowNum() > 0)
            	return true;
        }
		
		return false;
	}
	
	private boolean isXLS(){
		return anexoArquivoXls != null && anexoArquivoXls.getName().toLowerCase().endsWith("xls");
	}
	
	private boolean isXLSX(){
		return anexoArquivoXls != null && anexoArquivoXls.getName().toLowerCase().endsWith("xlsx");
	}
	
	private boolean isXLSDav(){
		return anexoArquivoXlsDav != null && anexoArquivoXlsDav.getName().toLowerCase().endsWith("xls");
	}
	
	private boolean isXLSXDav(){
		return anexoArquivoXlsDav != null && anexoArquivoXlsDav.getName().toLowerCase().endsWith("xlsx");
	}
	
	public String getMensagemAviso(){
		return "O relatório exportado de classificações de veículos está sendo gerado, por favor aguarde. Isso poderá levar alguns minutos.";
	}
	
	public void setRelatorioComissao(){
		tipoRelatorio = COMISSAO;
	}
	
	private boolean isRelatorioComissao(){
		return tipoRelatorio == COMISSAO;
	}
	
	public void setRelatorioCoordenador(){
		tipoRelatorio = COORDENADOR;
	}
	
	private boolean isRelatorioCoordenador(){
		return tipoRelatorio == COORDENADOR;
	}
	
	public void setRelatorioDav(){
		tipoRelatorio = DAV;
	}
	
	public void setRelatorioTodosVeiculosPorArea(){
		tipoRelatorio = TODOS_VEICULOS_POR_AREA;
	}
	
	private boolean isRelatorioDav(){
		return tipoRelatorio == DAV;
	}
	
	private boolean isRelatorioTodosVeiculosPorArea(){
		return tipoRelatorio == TODOS_VEICULOS_POR_AREA;
	}

	public UploadedFile getAnexoArquivoXls() {
		return anexoArquivoXls;
	}

	public void setAnexoArquivoXls(UploadedFile anexoArquivoXls) {
		this.anexoArquivoXls = anexoArquivoXls;
	}

	public UploadedFile getAnexoArquivoXlsDav() {
		return anexoArquivoXlsDav;
	}

	public void setAnexoArquivoXlsDav(UploadedFile anexoArquivoXlsDav) {
		this.anexoArquivoXlsDav = anexoArquivoXlsDav;
	}
	
}