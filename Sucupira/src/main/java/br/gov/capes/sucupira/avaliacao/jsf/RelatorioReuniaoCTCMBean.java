package br.gov.capes.sucupira.avaliacao.jsf;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.poi.hssf.usermodel.HSSFClientAnchor;
import org.apache.poi.hssf.usermodel.HSSFPatriarch;
import org.apache.poi.hssf.usermodel.HSSFPicture;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.ClientAnchor;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.util.IOUtils;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.avaliacao.dao.EtapaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPropostaDao;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;
import br.gov.capes.sucupirabase.jsf.AbstractSucupiraMBean;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

/**
 * 
 * Responsável por gerenciar o caso de uso para geração de relatório das reuniões do CTC-ES
 * 
 * @author taeko
 *
 */

@Named
@SessionScoped
public class RelatorioReuniaoCTCMBean extends AbstractSucupiraMBean{

	private static final String TRANSACAO = "cursosNovos_pautaCTC_relatorio";
	
	private static final String CONSULTA = "/avaliacao/reuniaoCtc/consultaReunicaoCtc";
	
	private static final String RELATORIO = "/avaliacao/reuniaoCtc/relatorio";
	
	@Inject
	private FichaAvaliacaoPropostaDao dao;
	
	private InstituicaoEnsino instituicaoEnsino;
	
	private ProgramaModalidade modalidade;
	
	private EtapaAvaliacao etapa;
	
	private List<AreaAvaliacao> areas;
	
	private AreaAvaliacao areaAvaliacao;
	
	private Date dataInicio;
	
	private Date dataFim;
	
	private boolean checkIes;
	
	private boolean checkModalidade;
	
	private boolean checkEtapa;
	
	private boolean checkPeriodo;
	
	private boolean checkArea;
	
	private Map<EtapaAvaliacao,Map<ProgramaModalidade,List<FichaAvaliacaoProposta>>> fichasProposta;
	
	private Map<EtapaAvaliacao,Map<ProgramaModalidade,List<FichaAvaliacaoProposta>>> fichasPropostaDiligencia;
	
	private List<AreaAvaliacao> listaAreas;
	
	/** Indica se o campo de tipo de relatório será exibido na consulta. */
	private boolean exibirTipoRelatorio;

	/** Indica o tipo de Relatório que será gerado (HTML, PDF, XLS). */
	private String tipoExibicaoRelatorio;
	
	public RelatorioReuniaoCTCMBean() {
		reset();
	}
	
	public void reset(){
		
		instituicaoEnsino = new InstituicaoEnsino();
		modalidade = new ProgramaModalidade();
		etapa = new EtapaAvaliacao();
		areaAvaliacao = new AreaAvaliacao();
		areas = new ArrayList<AreaAvaliacao>();
		dataInicio = null;
		dataFim = null;
		
		checkArea = false;
		checkEtapa = false;
		checkIes = false;
		checkPeriodo = false;
		checkModalidade = false;
		
		listaAreas = getDao(AreaAvaliacaoDao.class).findAllAtivos();
		fichasProposta = new HashMap<EtapaAvaliacao,Map<ProgramaModalidade,List<FichaAvaliacaoProposta>>>();
		
		exibirTipoRelatorio = true;
		tipoExibicaoRelatorio = "xls";
	}
	
	public String iniciarConsulta(){
		reset();
		checkTransacao(TRANSACAO);
		return redirect(CONSULTA);
	}
	
	public String consultar() throws IOException{
		
		checkTransacao(TRANSACAO);
		
		Long idIes = null;
		Long idMod = null;
		Long idEtapa = null;
		List<Long> idsAreas = new ArrayList<Long>();
		Date dtInicio = null;
		Date dtFim = null;
		
		ListaMensagens erros = new ListaMensagens();
		
		if (checkArea){
			if(ValidatorUtil.validateRequiredFiltroBusca(areas, "Área de Avaliação", erros))
				idsAreas.addAll(SucupiraUtil.getIdsObjetos(areas));
		}
		
		if (checkPeriodo){
			if(ValidatorUtil.validaDatasNoPeriodoInformado(dataInicio, dataFim, "Período" , erros)){
				
				if (dataInicio != null)
					ValidatorUtil.validateCampoDate(dataInicio, "Período" , erros);
				
				if (dataFim != null)
					ValidatorUtil.validateCampoDate(dataFim, "Período" , erros);
				
				if (dataInicio != null && dataFim != null)
					ValidatorUtil.validaOrdemTemporalDatas(dataInicio, dataFim, false, "Período", erros);
				
				dtInicio = dataInicio;
				dtFim = dataFim;
			}
		}
		
		if (checkEtapa){
			if (ValidatorUtil.validateRequiredFiltroBusca(etapa, "Etapa de Avaliação", erros))
				idEtapa = etapa.getId();
		}
		
		if (checkModalidade){
			if (ValidatorUtil.validateRequiredFiltroBusca(modalidade, "Modalidade", erros))
				idMod = modalidade.getId();
		}
		
		if (checkIes){
			if (ValidatorUtil.validateRequiredFiltroBusca(instituicaoEnsino, "Instituição de Ensino", erros))
				idIes = instituicaoEnsino.getId();
		}
		
		if (!erros.isEmpty()){
			addMensagens(erros);
			return null;
		}
		
		fichasProposta = dao.findDadosRelatorioReuniaoCTC(idEtapa, idIes, idsAreas, idMod, dtInicio, dtFim, false);
		fichasPropostaDiligencia = dao.findDadosRelatorioReuniaoCTC(idEtapa, idIes, idsAreas, idMod, dtInicio, dtFim, true);
		
		if (fichasProposta.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		if(tipoExibicaoRelatorio.equals("xls"))
			return gerarXls();	
		
		return redirect(RELATORIO);
	}
	
	private String gerarXls() throws IOException {
		
		HSSFWorkbook xls = new HSSFWorkbook();
		HSSFSheet planilha = xls.createSheet();
		
		// Inserindo logo da capes na planilha
		InputStream inputStream = new FileInputStream(getCurrentRequest().getRealPath("/images/logo-capes.png"));
		byte[] imageBytes = IOUtils.toByteArray(inputStream);
		int pictureIdx = xls.addPicture(imageBytes, Workbook.PICTURE_TYPE_PNG);
		inputStream.close();
		HSSFPatriarch drawing = planilha.createDrawingPatriarch();
		ClientAnchor anchor = new HSSFClientAnchor();
		anchor.setCol1(0);
		anchor.setRow1(0);
		HSSFPicture picture = drawing.createPicture(anchor, pictureIdx);
		picture.resize();
		
		planilha.addMergedRegion(new CellRangeAddress(0, 3, 0, 2));
		
		planilha.createRow(1).createCell(3).setCellValue("Ministério da Educação - MEC");
		planilha.addMergedRegion(new CellRangeAddress(1, 1, 3, 15));
		planilha.createRow(2).createCell(3).setCellValue("Fundação Coordenação de Aperfeiçoamento de Pessoas de Nível Superior - Capes");
		planilha.addMergedRegion(new CellRangeAddress(2, 2, 3, 15));
		planilha.createRow(3).createCell(3).setCellValue("Diretoria de Avaliação - DAV");
		planilha.addMergedRegion(new CellRangeAddress(3, 3, 3, 15));
		
		Font font = xls.createFont();
		font.setBoldweight(Font.BOLDWEIGHT_BOLD);
		font.setFontHeightInPoints((short) 12);
		CellStyle styleTitulo = xls.createCellStyle();
		styleTitulo.setFont(font);
		styleTitulo.setAlignment(CellStyle.ALIGN_CENTER);
		
		CellStyle styleTituloTabela = xls.createCellStyle();
		styleTituloTabela.setFont(font);
		styleTituloTabela.setAlignment(CellStyle.ALIGN_CENTER);
		styleTituloTabela.setBorderBottom((short) 1);
		styleTituloTabela.setBorderTop((short) 1);
		styleTituloTabela.setBorderLeft((short) 1);
		styleTituloTabela.setBorderRight((short) 1);
		
		Font fontHeader = xls.createFont();
		fontHeader.setBoldweight(Font.BOLDWEIGHT_BOLD);
		fontHeader.setFontHeightInPoints((short) 10);
		CellStyle styleHeader = xls.createCellStyle();
		styleHeader.setFont(fontHeader);
		styleHeader.setAlignment(CellStyle.ALIGN_CENTER);
		styleHeader.setBorderBottom((short) 1);
		styleHeader.setBorderTop((short) 1);
		styleHeader.setBorderLeft((short) 1);
		styleHeader.setBorderRight((short) 1);
		styleHeader.setFillBackgroundColor(IndexedColors.GREY_40_PERCENT.index);
		styleHeader.setFillForegroundColor(IndexedColors.GREY_40_PERCENT.index);
		
		planilha.createRow(5).createCell(0).setCellValue("Proposta de Cursos Novos");
		planilha.getRow(5).getCell(0).setCellStyle(styleTitulo);
		planilha.getRow(5).setHeightInPoints(font.getFontHeightInPoints()+4);
		planilha.addMergedRegion(new CellRangeAddress(5,5,0,15));
		
		int i = 7;
		for (Entry<EtapaAvaliacao, Map<ProgramaModalidade, List<FichaAvaliacaoProposta>>> etapaMapa : fichasProposta.entrySet()){
			
			Row etapaRow = planilha.createRow(i);
			etapaRow.createCell(0).setCellValue(etapaMapa.getKey().getNmEtapaAvaliacao());
			etapaRow.getCell(0).setCellStyle(styleTitulo);
			etapaRow.setHeightInPoints(font.getFontHeightInPoints()+4);
			planilha.addMergedRegion(new CellRangeAddress(i,i++,0,15));
			
			String dataEtapa = StringUtil.formataData(etapaMapa.getKey().getDataInicial())+" à "+StringUtil.formataData(etapaMapa.getKey().getDataFinal());
			Row dataEtapaRow = planilha.createRow(i);
			dataEtapaRow.createCell(0).setCellValue(dataEtapa);
			dataEtapaRow.getCell(0).setCellStyle(styleTitulo);
			dataEtapaRow.setHeightInPoints(font.getFontHeightInPoints()+4);
			planilha.addMergedRegion(new CellRangeAddress(i,i++,0,15));
			
			planilha.createRow(i++).createCell(0);
			Row periodo = planilha.createRow(i++);
			periodo.createCell(0).setCellValue("Período "+anoSubmissaoEtapa(etapaMapa.getKey()));
			periodo.getCell(0).setCellStyle(styleTitulo);
			periodo.setHeightInPoints(font.getFontHeightInPoints()+4);
			
			String faseEtapa = etapaMapa.getKey().getSubtipoEtapa().isAnalise() ? "PRIMEIRA ANÁLISE NO CTC" : "RECONSIDERAÇÕES";
			Row faseEtapaRow = planilha.createRow(i);
			faseEtapaRow.createCell(0).setCellValue(faseEtapa);
			faseEtapaRow.getCell(0).setCellStyle(styleTitulo);
			faseEtapaRow.setHeightInPoints(font.getFontHeightInPoints()+4);
			planilha.addMergedRegion(new CellRangeAddress(i,i++,0,15));
			
			for (Entry<ProgramaModalidade, List<FichaAvaliacaoProposta>> modalFicha : etapaMapa.getValue().entrySet()){
				
				String modalidade = modalFicha.getKey().isAcademica() ? "PROPOSTAS ACADÊMICAS" : "PROPOSTAS PROFISSIONAIS";
				modalidade += " ("+modalFicha.getValue().size()+")";
				Row modalidadeRow = planilha.createRow(i);
				modalidadeRow.createCell(0).setCellValue(modalidade);
				modalidadeRow.getCell(0).setCellStyle(styleTituloTabela);
				modalidadeRow.setHeightInPoints(font.getFontHeightInPoints()+4);
				planilha.addMergedRegion(new CellRangeAddress(i,i++,0,15));
				
				int hIndex = 0;
				
				Row header = planilha.createRow(i++);
				Cell seq = header.createCell(hIndex++);
				seq.setCellValue("Seq.");
				seq.setCellStyle(styleHeader);
				Cell numAno = header.createCell(hIndex++);
				numAno.setCellValue("Nº/Ano");
				numAno.setCellStyle(styleHeader);
				Cell areaAval = header.createCell(hIndex++);
				areaAval.setCellValue("Área de Avaliação");
				areaAval.setCellStyle(styleHeader);
				Cell nmCurso = header.createCell(hIndex++);
				nmCurso.setCellValue("Nome do Curso");
				nmCurso.setCellStyle(styleHeader);
				Cell nivel = header.createCell(hIndex++);
				nivel.setCellValue("Nível");
				nivel.setCellStyle(styleHeader);
				Cell notaCA = header.createCell(hIndex++);
				notaCA.setCellValue("Nota CA");
				notaCA.setCellStyle(styleHeader);
				Cell notaCTC = header.createCell(hIndex++);
				notaCTC.setCellValue("Nota CTC-ES");
				notaCTC.setCellStyle(styleHeader);
				Cell siglaIes = header.createCell(hIndex++);
				siglaIes.setCellValue("Sigla IES");
				siglaIes.setCellStyle(styleHeader);
				Cell nmIes = header.createCell(hIndex++);
				nmIes.setCellValue("Nome IES");
				nmIes.setCellStyle(styleHeader);
				Cell uf = header.createCell(hIndex++);
				uf.setCellValue("UF");
				uf.setCellStyle(styleHeader);
				Cell regiao = header.createCell(hIndex++);
				regiao.setCellValue("Região");
				regiao.setCellStyle(styleHeader);
				
				int maxRelatores = maximoRelatores(modalFicha.getValue());
				for (int index = hIndex; index < hIndex+maxRelatores; index++){					
					Cell relator = header.createCell(index);
					relator.setCellValue("Relator");
					relator.setCellStyle(styleHeader);
				}

				int sequencia = 1;
				for (FichaAvaliacaoProposta ficha : modalFicha.getValue()){
					int j = 0;
					
					Row dadosProposta = planilha.createRow(i++);
					dadosProposta.createCell(j++).setCellValue(sequencia++);
					dadosProposta.createCell(j++).setCellValue(ficha.getProposta().getNumeroAno());
					dadosProposta.createCell(j++).setCellValue(ficha.getProposta().getAreaAvaliacao().getNome().trim());
					
					String nomeCurso = "";
					String nivelCurso = "";
					String notaArea = "";
					String notaRelator = "";
					for (PropostaCurso pc : ficha.getProposta().getPropostasCurso()){
						if (nomeCurso.equals(""))
							nomeCurso = pc.getNomeCurso();
						else
							nomeCurso += "/"+pc.getNomeCurso();
						
						if (nivelCurso.equals(""))
							nivelCurso = String.valueOf(pc.getGrauAcademico().getIdentificadorLetra());
						else	
							nivelCurso += "/" + pc.getGrauAcademico().getIdentificadorLetra();
						
						if (etapaMapa.getKey().getSubtipoEtapa().isAnalise()){
							if (pc.getGrauAcademico().isMestradoAcademico() || pc.getGrauAcademico().isMestradoProfissional()){
								if (notaArea.equals(""))
									notaArea = String.valueOf(ficha.getPreenchimentoFicha().getNota());
								else
									notaArea += "/"+String.valueOf(ficha.getPreenchimentoFicha().getNota());
								
								if (notaRelator.equals(""))
									notaRelator = String.valueOf(ficha.getPreenchimentoFicha().getNotaCtc());
								else
									notaRelator += "/"+String.valueOf(ficha.getPreenchimentoFicha().getNotaCtc());
							} else {
								if (notaArea.equals(""))
									notaArea = String.valueOf(ficha.getPreenchimentoFicha().getNotaDoutorado());
								else
									notaArea += "/"+String.valueOf(ficha.getPreenchimentoFicha().getNotaDoutorado());
								
								if (notaRelator.equals(""))
									notaRelator = String.valueOf(ficha.getPreenchimentoFicha().getNotaDoutoradoCtc());
								else
									notaRelator += "/"+String.valueOf(ficha.getPreenchimentoFicha().getNotaDoutoradoCtc());
							}
						} else {
							
							if (pc.getGrauAcademico().isMestradoAcademico() || pc.getGrauAcademico().isMestradoProfissional()){
								if (notaArea.equals(""))
									notaArea = String.valueOf(ficha.getPreenchimentoFicha().getReconsideracao().getNotaMestrado());
								else
									notaArea += "/"+String.valueOf(ficha.getPreenchimentoFicha().getReconsideracao().getNotaMestrado());
								
								if (notaRelator.equals(""))
									notaRelator = String.valueOf(ficha.getPreenchimentoFicha().getReconsideracao().getNotaMestradoCtc());
								else
									notaRelator += "/"+String.valueOf(ficha.getPreenchimentoFicha().getReconsideracao().getNotaMestradoCtc());
							} else {
								if (notaArea.equals(""))
									notaArea = String.valueOf(ficha.getPreenchimentoFicha().getReconsideracao().getNotaDoutorado());
								else
									notaArea += "/"+String.valueOf(ficha.getPreenchimentoFicha().getReconsideracao().getNotaDoutorado());
								
								if (notaRelator.equals(""))
									notaRelator = String.valueOf(ficha.getPreenchimentoFicha().getReconsideracao().getNotaDoutoradoCtc());
								else
									notaRelator += "/"+String.valueOf(ficha.getPreenchimentoFicha().getReconsideracao().getNotaDoutoradoCtc());
							}
							
						}
					}
					
					dadosProposta.createCell(j++).setCellValue(nomeCurso);
					dadosProposta.createCell(j++).setCellValue(nivelCurso);
					dadosProposta.createCell(j++).setCellValue(notaArea);
					dadosProposta.createCell(j++).setCellValue(notaRelator);
					dadosProposta.createCell(j++).setCellValue(ficha.getProposta().getIntituicaoEnsino().getInstituicao().getSgInstituicaoEnsino());
					dadosProposta.createCell(j++).setCellValue(ficha.getProposta().getIntituicaoEnsino().getInstituicao().getNmPessoa());
					dadosProposta.createCell(j++).setCellValue(ficha.getProposta().getIntituicaoEnsino().getInstituicao()
							.getEnderecoFisico().getMunicipio().getUf().getNmUf());
					dadosProposta.createCell(j++).setCellValue(ficha.getProposta().getIntituicaoEnsino().getInstituicao()
							.getEnderecoFisico().getMunicipio().getUf().getRegiao().getNmRegiao());
					
					for (RelacionamentoPessoa rel : ficha.getClientelaHomologacao().getConsultores())
						dadosProposta.createCell(j++).setCellValue(rel.getSubPapel().getPessoa().getNmPessoa());
					
				}
				
				planilha.createRow(i++);
			}
			
			if (fichasPropostaDiligencia.containsKey(etapaMapa.getKey())){
				
				String faseDiligencia = "DILIGÊNCIA";
				Row faseDiligenciaRow = planilha.createRow(i);
				faseDiligenciaRow.createCell(0).setCellValue(faseDiligencia);
				faseDiligenciaRow.getCell(0).setCellStyle(styleTitulo);
				faseDiligenciaRow.setHeightInPoints(font.getFontHeightInPoints()+4);
				planilha.addMergedRegion(new CellRangeAddress(i,i++,0,15));
				
				for (Entry<ProgramaModalidade, List<FichaAvaliacaoProposta>> modalFicha : fichasPropostaDiligencia.get(etapaMapa.getKey()).entrySet()){
					
					String modalidade = modalFicha.getKey().isAcademica() ? "PROPOSTAS ACADÊMICAS" : "PROPOSTAS PROFISSIONAIS";
					modalidade += " ("+modalFicha.getValue().size()+")";
					Row modalidadeRow = planilha.createRow(i);
					modalidadeRow.createCell(0).setCellValue(modalidade);
					modalidadeRow.getCell(0).setCellStyle(styleTituloTabela);
					modalidadeRow.setHeightInPoints(font.getFontHeightInPoints()+4);
					planilha.addMergedRegion(new CellRangeAddress(i,i++,0,15));
					
					int hIndex = 0;
					
					Row header = planilha.createRow(i++);
					Cell seq = header.createCell(hIndex++);
					seq.setCellValue("Seq.");
					seq.setCellStyle(styleHeader);
					Cell numAno = header.createCell(hIndex++);
					numAno.setCellValue("Nº/Ano");
					numAno.setCellStyle(styleHeader);
					Cell areaAval = header.createCell(hIndex++);
					areaAval.setCellValue("Área de Avaliação");
					areaAval.setCellStyle(styleHeader);
					Cell nmCurso = header.createCell(hIndex++);
					nmCurso.setCellValue("Nome do Curso");
					nmCurso.setCellStyle(styleHeader);
					Cell nivel = header.createCell(hIndex++);
					nivel.setCellValue("Nível");
					nivel.setCellStyle(styleHeader);
					Cell notaCA = header.createCell(hIndex++);
					notaCA.setCellValue("Nota CA");
					notaCA.setCellStyle(styleHeader);
					Cell notaCTC = header.createCell(hIndex++);
					notaCTC.setCellValue("Nota CTC-ES");
					notaCTC.setCellStyle(styleHeader);
					Cell siglaIes = header.createCell(hIndex++);
					siglaIes.setCellValue("Sigla IES");
					siglaIes.setCellStyle(styleHeader);
					Cell nmIes = header.createCell(hIndex++);
					nmIes.setCellValue("Nome IES");
					nmIes.setCellStyle(styleHeader);
					Cell uf = header.createCell(hIndex++);
					uf.setCellValue("UF");
					uf.setCellStyle(styleHeader);
					Cell regiao = header.createCell(hIndex++);
					regiao.setCellValue("Região");
					regiao.setCellStyle(styleHeader);
					
					int maxRelatores = maximoRelatores(modalFicha.getValue());
					for (int index = hIndex; index < hIndex+maxRelatores; index++){					
						Cell relator = header.createCell(index);
						relator.setCellValue("Relator");
						relator.setCellStyle(styleHeader);
					}
					
					int sequencia = 1;
					for (FichaAvaliacaoProposta ficha : modalFicha.getValue()){
						int j = 0;
						
						Row dadosProposta = planilha.createRow(i++);
						dadosProposta.createCell(j++).setCellValue(sequencia++);
						dadosProposta.createCell(j++).setCellValue(ficha.getProposta().getNumeroAno());
						dadosProposta.createCell(j++).setCellValue(ficha.getProposta().getAreaAvaliacao().getNome().trim());
						
						String nomeCurso = "";
						String nivelCurso = "";
						String notaArea = "";
						String notaRelator = "";
						for (PropostaCurso pc : ficha.getProposta().getPropostasCurso()){
							if (nomeCurso.equals(""))
								nomeCurso = pc.getNomeCurso();
							else
								nomeCurso += "/"+pc.getNomeCurso();
							
							if (nivelCurso.equals(""))
								nivelCurso = String.valueOf(pc.getGrauAcademico().getIdentificadorLetra());
							else
								nivelCurso += "/" + pc.getGrauAcademico().getIdentificadorLetra();
							
							if (etapaMapa.getKey().getSubtipoEtapa().isAnalise()){
								if (pc.getGrauAcademico().isMestradoAcademico() || pc.getGrauAcademico().isMestradoProfissional()){
									if (notaArea.equals(""))
										notaArea = String.valueOf(ficha.getPreenchimentoFicha().getNota());
									else
										notaArea += "/"+String.valueOf(ficha.getPreenchimentoFicha().getNota());
									
									if (notaRelator.equals(""))
										notaRelator = String.valueOf(ficha.getPreenchimentoFicha().getNotaCtc());
									else
										notaRelator += "/"+String.valueOf(ficha.getPreenchimentoFicha().getNotaCtc());
								} else {
									if (notaArea.equals(""))
										notaArea = String.valueOf(ficha.getPreenchimentoFicha().getNotaDoutorado());
									else
										notaArea += "/"+String.valueOf(ficha.getPreenchimentoFicha().getNotaDoutorado());
									
									if (notaRelator.equals(""))
										notaRelator = String.valueOf(ficha.getPreenchimentoFicha().getNotaDoutoradoCtc());
									else
										notaRelator += "/"+String.valueOf(ficha.getPreenchimentoFicha().getNotaDoutoradoCtc());
								}
							} else {
								
								if (pc.getGrauAcademico().isMestradoAcademico() || pc.getGrauAcademico().isMestradoProfissional()){
									if (notaArea.equals(""))
										notaArea = String.valueOf(ficha.getPreenchimentoFicha().getReconsideracao().getNotaMestrado());
									else
										notaArea += "/"+String.valueOf(ficha.getPreenchimentoFicha().getReconsideracao().getNotaMestrado());
									
									if (notaRelator.equals(""))
										notaRelator = String.valueOf(ficha.getPreenchimentoFicha().getReconsideracao().getNotaMestradoCtc());
									else
										notaRelator += "/"+String.valueOf(ficha.getPreenchimentoFicha().getReconsideracao().getNotaMestradoCtc());
								} else {
									if (notaArea.equals(""))
										notaArea = String.valueOf(ficha.getPreenchimentoFicha().getReconsideracao().getNotaDoutorado());
									else
										notaArea += "/"+String.valueOf(ficha.getPreenchimentoFicha().getReconsideracao().getNotaDoutorado());
									
									if (notaRelator.equals(""))
										notaRelator = String.valueOf(ficha.getPreenchimentoFicha().getReconsideracao().getNotaDoutoradoCtc());
									else
										notaRelator += "/"+String.valueOf(ficha.getPreenchimentoFicha().getReconsideracao().getNotaDoutoradoCtc());
								}
								
							}
						}
						
						dadosProposta.createCell(j++).setCellValue(nomeCurso);
						dadosProposta.createCell(j++).setCellValue(nivelCurso);
						dadosProposta.createCell(j++).setCellValue(notaArea);
						dadosProposta.createCell(j++).setCellValue(notaRelator);
						dadosProposta.createCell(j++).setCellValue(ficha.getProposta().getIntituicaoEnsino().getInstituicao().getSgInstituicaoEnsino());
						dadosProposta.createCell(j++).setCellValue(ficha.getProposta().getIntituicaoEnsino().getInstituicao().getNmPessoa());
						dadosProposta.createCell(j++).setCellValue(ficha.getProposta().getIntituicaoEnsino().getInstituicao()
								.getEnderecoFisico().getMunicipio().getUf().getNmUf());
						dadosProposta.createCell(j++).setCellValue(ficha.getProposta().getIntituicaoEnsino().getInstituicao()
								.getEnderecoFisico().getMunicipio().getUf().getRegiao().getNmRegiao());
						
						for (RelacionamentoPessoa rel : ficha.getClientelaHomologacao().getConsultores())
							dadosProposta.createCell(j++).setCellValue(rel.getSubPapel().getPessoa().getNmPessoa());
						
					}
					
					planilha.createRow(i++);
				}
			}
		}
		
		xls.write(getCurrentResponse().getOutputStream());
		getCurrentResponse().setContentType("application/vnd.ms-excel");
		getCurrentResponse().setHeader("Content-Disposition", "attachment; filename=relatorio.xls");
		getFacesContext().responseComplete();
		
		return null;
	}

	private String anoSubmissaoEtapa(EtapaAvaliacao etapa) {
		List<Long> lista = new ArrayList<Long>();
		
		if (fichasProposta.containsKey(etapa)){
			for ( Entry<ProgramaModalidade, List<FichaAvaliacaoProposta>> entryModal : fichasProposta.get(etapa).entrySet()){
				for (FichaAvaliacaoProposta ficha : entryModal.getValue()){
					if (!lista.contains(ficha.getProposta().getAno()))
						lista.add(ficha.getProposta().getAno());
				}
			}
		}
		
		if (fichasPropostaDiligencia.containsKey(etapa)){
			for ( Entry<ProgramaModalidade, List<FichaAvaliacaoProposta>> entryModal : fichasPropostaDiligencia.get(etapa).entrySet()){
				for (FichaAvaliacaoProposta ficha : entryModal.getValue()){
					if (!lista.contains(ficha.getProposta().getAno()))
						lista.add(ficha.getProposta().getAno());
				}
			}
		}
		String resultado = "";
		for (Long valor : lista){
			if (!resultado.equals(""))
				resultado += "/" +valor;
			else
				resultado = Long.toString(valor);
		}
		return resultado;
	}

	private int maximoRelatores(List<FichaAvaliacaoProposta> fichas){
		int max = 0;
		for (FichaAvaliacaoProposta ficha : fichas){
			if (ficha.getClientelaHomologacao().getConsultores().size() > max)
				max = ficha.getClientelaHomologacao().getConsultores().size();
		}
		
		return max;
	}
	
	public boolean isAutorizado(){
		return getMBean(SegurancaMBean.class).isAutorizado(TRANSACAO);
	}
	
	public void addArea(AjaxBehaviorEvent e){
		
		if(ValidatorUtil.isEmpty(areaAvaliacao)){
			addMensagemErroAjax("Selecione uma Área de Avaliação para Adicioná-la.", e.getComponent().getClientId());
			return;
		}
		
		if(areas.contains(areaAvaliacao)){
			addMensagemErroAjax("Esta Situação já foi adicionada.", e.getComponent().getClientId());
			return;
		} else {
			areas.add(listaAreas.get(listaAreas.indexOf(areaAvaliacao)));
			listaAreas.remove(areaAvaliacao);
		} 
	}
	
	public void removerArea(AreaAvaliacao a){
		
		if (areas.contains(a)){
			listaAreas.add(a);
			areas.remove(a);
			Collections.sort(listaAreas, new Comparator<AreaAvaliacao>(){
				
				@Override
				public int compare(AreaAvaliacao a1, AreaAvaliacao a2) {
					return a1.getNome().compareTo(a2.getNome());
				}
				
			});
		}
		areaAvaliacao = new AreaAvaliacao();
	}
	
	public Collection<SelectItem> getEtapas() throws ConfiguracaoAmbienteException, IOException, SQLException{
		return toSelectItens(getDao(EtapaAvaliacaoDao.class).findGeral(null, null, null, null, 
				TipoEtapa.HOMOLOGACAO_CTC, null, null, null), "id", "nmEtapaAvaliacao");
	}
	
	public Collection<SelectItem> getModalidades() throws DAOException{
		return toSelectItens(getGenericDao().findAll(ProgramaModalidade.class), "id", "nome");
	}
	
	public Collection<SelectItem> getAreasAvaliacao(){
		return toSelectItens(listaAreas, "id", "nome");
	}

	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicao) {
		this.instituicaoEnsino = instituicao;
	}

	public ProgramaModalidade getModalidade() {
		return modalidade;
	}

	public void setModalidade(ProgramaModalidade modalidade) {
		this.modalidade = modalidade;
	}

	public EtapaAvaliacao getEtapa() {
		return etapa;
	}

	public void setEtapa(EtapaAvaliacao etapa) {
		this.etapa = etapa;
	}

	public List<AreaAvaliacao> getAreas() {
		return areas;
	}

	public void setAreas(List<AreaAvaliacao> areas) {
		this.areas = areas;
	}

	public Date getDataInicio() {
		return dataInicio;
	}

	public void setDataInicio(Date dataInicio) {
		this.dataInicio = dataInicio;
	}

	public Date getDataFim() {
		return dataFim;
	}

	public void setDataFim(Date dataFim) {
		this.dataFim = dataFim;
	}

	public boolean isCheckIes() {
		return checkIes;
	}

	public void setCheckIes(boolean checkIes) {
		this.checkIes = checkIes;
	}

	public boolean isCheckModalidade() {
		return checkModalidade;
	}

	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}

	public boolean isCheckEtapa() {
		return checkEtapa;
	}

	public void setCheckEtapa(boolean checkEtapa) {
		this.checkEtapa = checkEtapa;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public boolean isCheckArea() {
		return checkArea;
	}

	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public Map<EtapaAvaliacao, Map<ProgramaModalidade, List<FichaAvaliacaoProposta>>> getFichasProposta() {
		return fichasProposta;
	}

	public void setFichasProposta(
			Map<EtapaAvaliacao, Map<ProgramaModalidade, List<FichaAvaliacaoProposta>>> fichasProposta) {
		this.fichasProposta = fichasProposta;
	}

	public boolean isExibirTipoRelatorio() {
		return exibirTipoRelatorio;
	}

	public void setExibirTipoRelatorio(boolean exibirTipoRelatorio) {
		this.exibirTipoRelatorio = exibirTipoRelatorio;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

	public Map<EtapaAvaliacao, Map<ProgramaModalidade, List<FichaAvaliacaoProposta>>> getFichasPropostaDiligencia() {
		return fichasPropostaDiligencia;
	}

	public void setFichasPropostaDiligencia(
			Map<EtapaAvaliacao, Map<ProgramaModalidade, List<FichaAvaliacaoProposta>>> fichasPropostaDiligencia) {
		this.fichasPropostaDiligencia = fichasPropostaDiligencia;
	}

}
