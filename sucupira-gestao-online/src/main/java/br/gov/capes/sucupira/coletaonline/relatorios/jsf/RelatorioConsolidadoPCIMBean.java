package br.gov.capes.sucupira.coletaonline.relatorios.jsf;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.xls.XlsReportBuilder;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.relatorios.dao.RelatorioConsolidadoPCIDao;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.DiscenteParticipantePCIDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.DisciplinaDocentePCIDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.DocenteParticipantePCIDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.FiltroRelatorioConsolidadoPCIDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.ProducaoIntelectualDiscentePCIDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.ProjetoPesquisaPCIDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.RegistroRelatorioConsolidadoPCIDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.TrabalhoConclusaoDiscentePCIDTO;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;
import br.gov.capes.sucupirabase.jsf.AbstractSucupiraMBean;

/**
 * MBean responsável por gerar o relatório consolidado de Projetos de Cooperação entre Instituições 
 * 
 * @author César Awawdeh
 */
@Named
@SessionScoped
public class RelatorioConsolidadoPCIMBean extends AbstractSucupiraMBean {

	private static final long serialVersionUID = 3420863725967057010L;
	
	public final static String TRANSACAO = "coletaOnline_minterDinterTFS_gerenciar"; 
	
	public final static String FORMULARIO_CONSULTA = "/coleta_online/relatorios/relConsolidadoPropostaCooperacao/formRelConsolidadoPropostaCooperacao";
	
	public final static String REL_CONSOLIDADO_PROJETOS_COOPERACAO_INSTITUICAO = "/coleta_online/relatorios/relConsolidadoPropostaCooperacao/relConsolidadoPropostaCooperacao";
	
	@Inject
	private RelatorioConsolidadoPCIDao relatorioConsolidadoPCIDao;
	
	private FiltroRelatorioConsolidadoPCIDTO filtro;
	
	private ArrayList<RegistroRelatorioConsolidadoPCIDTO> registros;
	
	private RegistroRelatorioConsolidadoPCIDTO conteudoRelatorioConsolidadoPCI;
	
	/** Indica o tipo de Relatório que será gerado (HTML, PDF, XLS) */
	private String tipoExibicaoRelatorio;
	
	Map<Long, RegistroRelatorioConsolidadoPCIDTO> mapRegistros;
	
	@PostConstruct
	public String carregarFormularioDeConsulta() {
		checkTransacao(TRANSACAO);
		reset();
		
		return FORMULARIO_CONSULTA;
	}
	
	private void reset() {
		filtro = new FiltroRelatorioConsolidadoPCIDTO();
		tipoExibicaoRelatorio = "html";
	}
	
	/**
	 * Método responsável pela geração de relatório
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 * @throws SQLException 
	 * @throws IOException 
	 */
	public String gerarRelatorio() throws DAOException, ConfiguracaoAmbienteException, IOException, SQLException{
		
		validarCamposConsulta();
		
		if(isExisteMensagensErro())
			return null;
		
		realizarConsulta();
		
		if(mapRegistros.size() == 0 ){
			addMensagemAviso("Não existem dados cadastrados para a pesquisa realizada.");
			return null;
		}
		
		if(tipoExibicaoRelatorio != null && tipoExibicaoRelatorio.equals("xls"))
			return gerarRelatorioXLS();
		
		return REL_CONSOLIDADO_PROJETOS_COOPERACAO_INSTITUICAO;
	}
	
	public void realizarConsulta() throws SQLException, IOException {
		long idPrograma  	= getUsuarioLogado().getPrograma() != null ?	getUsuarioLogado().getPrograma().getId(): 0;
		long ano		 	= filtro.isCkeckAno() ? Long.parseLong(filtro.getAno()) : 0;
		long tipoProjeto 	= filtro.isCheckTipoProjeto() ? filtro.getIdTipoProjeto() : 0;
		long idIesReceptora = filtro.isCkeckIesReceptora() ? filtro.getIdIesReceptora() : 0;
		
		this.registros = (ArrayList<RegistroRelatorioConsolidadoPCIDTO>) relatorioConsolidadoPCIDao.findCabecalhoRelatorioConsolidadoPCI(ano,idPrograma,tipoProjeto,idIesReceptora,filtro.getDataInicio(),filtro.getDataFim());
		List<Long> idsDiscentes = new ArrayList();
		
		for (RegistroRelatorioConsolidadoPCIDTO registroRelatorioConsolidadoPCIDTO : registros) {
			
			registroRelatorioConsolidadoPCIDTO.setListaDisciplinas(relatorioConsolidadoPCIDao.findDisciplinasPorProjeto(registroRelatorioConsolidadoPCIDTO.getIdMinterDinter()));
			registroRelatorioConsolidadoPCIDTO.setListaDocentesParticipantesPCI(relatorioConsolidadoPCIDao.findDocentesPorProjeto(idPrograma, registroRelatorioConsolidadoPCIDTO.getIdMinterDinter()));
			registroRelatorioConsolidadoPCIDTO.setListaDiscentesParticipantePCI(relatorioConsolidadoPCIDao.findDiscentesPorProjeto(idPrograma, registroRelatorioConsolidadoPCIDTO.getIdMinterDinter()));
			
			for(DiscenteParticipantePCIDTO d : registroRelatorioConsolidadoPCIDTO.getListaDiscentesParticipantePCI())
				idsDiscentes.add(d.getIdDiscente());
			
			if(ValidatorUtil.isNotEmpty(idsDiscentes)) {
				registroRelatorioConsolidadoPCIDTO.setListaProjetosPesquisaDiscentePCI(relatorioConsolidadoPCIDao.findProjetoPesquisaDiscentesPorProjeto(idsDiscentes));
				registroRelatorioConsolidadoPCIDTO.setListaTrabalhoConclusaoDiscentePCI(relatorioConsolidadoPCIDao.findTrabalhoConclusaoDiscentesPorProjeto(idsDiscentes));
				registroRelatorioConsolidadoPCIDTO.setListaProducaoIntelectualDiscentePCI(relatorioConsolidadoPCIDao.findProducoesIntelectuaisDiscentesPorProjeto(idsDiscentes));
			}
	
			
		}
		//Prepara o map com o resultado para conseguir interar na página, caso tenha mais de um projeto.
		mapRegistros = new HashMap<>();
		int i=0;
		for (Iterator iterator = registros.iterator(); iterator.hasNext();) {
			RegistroRelatorioConsolidadoPCIDTO registroRelatorioConsolidadoPCIDTO = (RegistroRelatorioConsolidadoPCIDTO) iterator.next();
			mapRegistros.put(new Long(i), registroRelatorioConsolidadoPCIDTO);
			i++;
			
		}
		
	}
	
	public String gerarRelatorioXLS() throws SQLException, IOException {
		
		XlsReportBuilder builder = new XlsReportBuilder();

        Sheet disciplinas = builder.createSheet("Disciplinas ofertadas");
        Sheet docentes = builder.createSheet("Docentes");
        Sheet discentes = builder.createSheet("Discentes");
        Sheet projetos = builder.createSheet("Projetos");
        Sheet trabalhos = builder.createSheet("Trabalho de conclusão");
        Sheet producoes = builder.createSheet("Produções intelectuais");
        
        gerarDisciplinas(disciplinas);
        
        gerarDocentes(docentes);
        
        gerarDiscentes(discentes);
        
        gerarProjetos(projetos);
        
        gerarTrabalhosConclusao(trabalhos);
        
        gerarProducoes(producoes);
        
        SucupiraTempFile file = builder.finish();
        
        realizarDownloadArquivo(file, "xls", "Relatório_pci");
		
		return null;
	}

	private void gerarProducoes(Sheet producoes) {
		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[]{"Id Projeto", "Tipo de Projeto", "Instituição Promotora", "Instituição Receptora", "Título da produção", 
				"Autor discente", "Tipo da produção", "Subtipo da produção", "Ano da publicação"});
        
    	for(RegistroRelatorioConsolidadoPCIDTO dto : mapRegistros.values()) {
    		for(ProducaoIntelectualDiscentePCIDTO prod : dto.getListaProducaoIntelectualDiscentePCI()) {
    			linhas.add(new String[]{dto.getCodigoProposta(),
    									dto.getTipoSolicitacao().getDescricao(),
    									dto.getInstituicaoEnsinoPromotora(),
    									dto.getInstituicaoEnsinoReceptora(),
    									prod.getTitulo(),
    									prod.getDiscente(),
    									prod.getTipoProducao(),
    									prod.getSubTipoProducao(),
    									prod.getAnoPublicacao()
        		});
    		}
    		
    		createRows(producoes, linhas);
    	}
	}

	private void createRows(Sheet sheet, List<String[]> linhas) {
		int rowNum = 0;
		for (String[] linha : linhas) {
		    Row row = sheet.createRow(rowNum++);
		    for (int nrColumn = 0; nrColumn < linha.length; nrColumn++) {
		        Cell cell = row.createCell(nrColumn, Cell.CELL_TYPE_STRING);
		        cell.setCellValue(linha[nrColumn]);
		    }
		}
	}

	private void gerarTrabalhosConclusao(Sheet trabalhos) {
		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[]{"Id Projeto", "Tipo de Projeto", "Instituição Promotora", "Instituição Receptora", "Título do trabalho de conclusão", 
				"Autor", "Tipo do trabalho de conclusão", "Data da defesa"});
        
    	for(RegistroRelatorioConsolidadoPCIDTO dto : mapRegistros.values()) {
    		for(TrabalhoConclusaoDiscentePCIDTO tcc : dto.getListaTrabalhoConclusaoDiscentePCI()) {
    			linhas.add(new String[]{dto.getCodigoProposta(),
    									dto.getTipoSolicitacao().getDescricao(),
    									dto.getInstituicaoEnsinoPromotora(),
    									dto.getInstituicaoEnsinoReceptora(),
    									tcc.getTitulo(),
    									tcc.getAutor(),
    									tcc.getTipoTrabalhoConclusao(),
    									tcc.getDataDefesa()
        		});
    		}
    		
    		createRows(trabalhos, linhas);
    	}
	}

	private void gerarProjetos(Sheet projetos) {
		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[]{"Id Projeto", "Tipo de Projeto", "Instituição Promotora", "Instituição Receptora", "Nome do projeto", "Linha de pesquisa",
								"Área de concentração", "Natureza do projeto", "Situação ano", "Situação atual"});
        
    	for(RegistroRelatorioConsolidadoPCIDTO dto : mapRegistros.values()) {
    		for(ProjetoPesquisaPCIDTO pp : dto.getListaProjetosPesquisaDiscentePCI()) {
    			linhas.add(new String[]{dto.getCodigoProposta(),
    									dto.getTipoSolicitacao().getDescricao(),
    									dto.getInstituicaoEnsinoPromotora(),
    									dto.getInstituicaoEnsinoReceptora(),
    									pp.getNomeDoProjeto(),
    									pp.getLinhaPesquisa(),
    									pp.getAreaConcentracao(),
    									pp.getNaturezaProjeto(),
    									pp.getSituacaoAno(),
    									pp.getSituacaoAtual()
        		});
    		}
    		
    		createRows(projetos, linhas);
    	}
	}

	private void gerarDiscentes(Sheet discentes) {
		List<String[]> linhas = new ArrayList<String[]>();
				
		linhas.add(new String[]{"Id Projeto", "Tipo de Projeto", "Instituição Promotora", "Instituição Receptora", "Nome do discente", "CPF do discente",
								"Nível", "Situação"});
        
    	for(RegistroRelatorioConsolidadoPCIDTO dto : mapRegistros.values()) {
    		for(DiscenteParticipantePCIDTO dis : dto.getListaDiscentesParticipantePCI()) {
    			linhas.add(new String[]{dto.getCodigoProposta(),
    									dto.getTipoSolicitacao().getDescricao(),
    									dto.getInstituicaoEnsinoPromotora(),
    									dto.getInstituicaoEnsinoReceptora(),
    									dis.getNomeDiscente(),
    									StringUtil.formatarCpfOutput(dis.getCpfDiscente()),
    									dis.getNivel(),
    									dis.getSituacao()
        		});
    		}
    		
    		createRows(discentes, linhas);
    	}
	}

	private void gerarDocentes(Sheet docentes) {
		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[]{"Id Projeto", "Tipo de Projeto", "Instituição Promotora", "Instituição Receptora", "Nome do docente", "CPF do docente",
								"Categoria", "Período de atuação"});
        
    	for(RegistroRelatorioConsolidadoPCIDTO dto : mapRegistros.values()) {
    		for(DocenteParticipantePCIDTO doc : dto.getListaDocentesParticipantesPCI()) {
    			linhas.add(new String[]{dto.getCodigoProposta(),
    									dto.getTipoSolicitacao().getDescricao(),
    									dto.getInstituicaoEnsinoPromotora(),
    									dto.getInstituicaoEnsinoReceptora(),
    									doc.getNomeDocente(),
    									StringUtil.formatarCpfOutput(doc.getCpfDocente()),
    									doc.getCategoriaDocente(),
    									doc.getPeriodoAtuacao()
        		});
    		}
    		
    		createRows(docentes, linhas);
    	}
	}

	private void gerarDisciplinas(Sheet disciplinas) {
		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[]{"Id Projeto", "Tipo de Projeto", "Instituição Promotora", "Instituição Receptora", "Nome da disciplina", "Período da Turma",
								"Docente responsável", "Cursos"});
        
        if(ValidatorUtil.isNotEmpty(mapRegistros.values())) {
        	
        	for(RegistroRelatorioConsolidadoPCIDTO dto : mapRegistros.values()) {
        		for(DisciplinaDocentePCIDTO dis : dto.getListaDisciplinas()) {
        			linhas.add(new String[]{dto.getCodigoProposta(),
        									dto.getTipoSolicitacao().getDescricao(),
        									dto.getInstituicaoEnsinoPromotora(),
        									dto.getInstituicaoEnsinoReceptora(),
        									dis.getDisciplina(),
        									dis.getPeriodoAno(),
        									dis.getDocente(),
        									dis.getCurso()
            		});
        		}
        		
        		createRows(disciplinas, linhas);
        	}
        }
	}
	
	public void realizarDownloadArquivo(File arquivo, String extensao, String nomeArquivo) throws FileNotFoundException, IOException {
		getCurrentResponse().setContentType("application/"+extensao);

		try(InputStream is = new FileInputStream(arquivo)){
			OutputStream out = getCurrentResponse().getOutputStream();
        	int c = 0;
        	byte[] buf = new byte[8192];
        	while((c = is.read(buf, 0, buf.length)) > 0){
        		out.write(buf, 0, c);
        		out.flush();
        	}
        }

		getCurrentResponse().setHeader("Content-Disposition", "attachment; filename=\"" + nomeArquivo + "." + extensao + "\""); 

		getFacesContext().responseComplete();

	}
	
	/**
	 * Método que realiza a validação dos campos para a consulta
	 */
	private void validarCamposConsulta(){
		
		if(filtro.isCkeckAno()) {
			if( filtro.getAno() == null || filtro.getAno().equals("")) {
				addMensagemErro("Ano: Campo obrigatório não informado.");
			}
		}
		if(filtro.isCheckTipoProjeto()) {
			if( filtro.getIdTipoProjeto() == 0) {
				addMensagemErro("Tipo Projeto: Campo obrigatório não informado.");
			}
		}
		
		if(filtro.isCkeckIesReceptora()) {
			if(filtro.getIdIesReceptora() == 0) {
				addMensagemErro("Instituição de Ensino Receptora: Campo obrigatório não informado.");
			}
		}
		if(filtro.isCheckPeriodo()) {
			if(filtro.getDataInicio() == null || filtro.getDataInicio().equals("") && filtro.getDataFim() == null || filtro.getDataFim().equals("")) {
				addMensagemErro("Período de vigência: Campo obrigatório não informado.");
			}
		}
		
		
	}

	public FiltroRelatorioConsolidadoPCIDTO getFiltro() {
		if (filtro == null) {
			filtro = new FiltroRelatorioConsolidadoPCIDTO();
		}
		return filtro;
	}
	
	public List<SelectItem> getTiposProjeto() throws Exception {
		return toSelectItens(getGenericDao().findAll(TipoMinterDinter.class), "id", "denominacao");
	}

	public void setFiltro(FiltroRelatorioConsolidadoPCIDTO filtro) {
		this.filtro = filtro;
	}

	public ArrayList<RegistroRelatorioConsolidadoPCIDTO> getRegistros() {
		return registros;
	}

	public void setRegistros(ArrayList<RegistroRelatorioConsolidadoPCIDTO> registros) {
		this.registros = registros;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

	public RelatorioConsolidadoPCIDao getRelatorioConsolidadoPCIDao() {
		return relatorioConsolidadoPCIDao;
	}

	public void setRelatorioConsolidadoPCIDao(RelatorioConsolidadoPCIDao relatorioConsolidadoPCIDao) {
		this.relatorioConsolidadoPCIDao = relatorioConsolidadoPCIDao;
	}

	public RegistroRelatorioConsolidadoPCIDTO getConteudoRelatorioConsolidadoPCI() {
		return conteudoRelatorioConsolidadoPCI;
	}

	public void setConteudoRelatorioConsolidadoPCI(RegistroRelatorioConsolidadoPCIDTO conteudoRelatorioConsolidadoPCI) {
		this.conteudoRelatorioConsolidadoPCI = conteudoRelatorioConsolidadoPCI;
	}

	public Map<Long, RegistroRelatorioConsolidadoPCIDTO> getMapRegistros() {
		return mapRegistros;
	}

	public void setMapRegistros(Map<Long, RegistroRelatorioConsolidadoPCIDTO> mapRegistros) {
		this.mapRegistros = mapRegistros;
	}

	
	

}
