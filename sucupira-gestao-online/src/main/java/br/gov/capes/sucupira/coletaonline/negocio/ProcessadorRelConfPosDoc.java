package br.gov.capes.sucupira.coletaonline.negocio;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;

import javax.ejb.AsyncResult;
import javax.ejb.Asynchronous;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;

import org.apache.poi.ss.usermodel.Sheet;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.report.ParametrosRelatorio;
import br.gov.capes.arq.report.xls.AbstractXlsReportBuilder;
import br.gov.capes.arq.report.xls.XlsReportBuilder;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dao.TituloPessoaFisicaDao;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.sucupira.coletaonline.dao.PosDocDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocVinculoDao;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.PosDocVinculo;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.RelatorioConferenciaPosDocDTO;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;

/**
 * 
 * @author Rafael Amorim
 *
 */
@Stateless
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class ProcessadorRelConfPosDoc extends ProcessadorRelatorioConferenciaExcel {
	
	private static final String NOME_RELATORIO_POS_DOC = "Pós-Doc";
	
	private static final String[] RELATORIOS_EXCEL = new String[] {
			NOME_RELATORIO_POS_DOC
		}; 
	
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorio(int ano, long idPrograma, long idIes) throws IOException, NegocioException, InterruptedException{
		

		SucupiraTempFile xls = null;
		try {
			XlsReportBuilder builder = new XlsReportBuilder();
			Sheet planilha = builder.createSheet(NOME_RELATORIO_POS_DOC);
			preencherPlanilhaDoRelatorioDeConferenciaDePosDocs(builder, planilha, ano, idPrograma, idIes);
			xls = builder.finish();
		} catch (Exception e) {
			Thread.sleep(2000);
			throw new NegocioException("Ocorreu um erro ao gerar o relatório do projeto. Tente novamente.",e);
		}
		return new AsyncResult<SucupiraTempFile>(xls);
	}
	
	private void preencherPlanilhaDoRelatorioDeConferenciaDePosDocs(XlsReportBuilder builder, Sheet planilha, int ano, long idPrograma, long idIes) {
		List<PosDoc> listaPosDoc = getDao(PosDocDao.class).findGeral(ano, null, null, idIes > 0 ? idIes : null, idPrograma > 0 ? idPrograma : null, null, null, null);
		
		List<RelatorioConferenciaPosDocDTO> dtos = new ArrayList<RelatorioConferenciaPosDocDTO>();
		
		if (!listaPosDoc.isEmpty()) {
			Map<Long, TituloPessoaFisica> mapPessoaTitulo = getDao(TituloPessoaFisicaDao.class).findTituloMaisRecenteByPessoasPrograma(getIdsPessoa(listaPosDoc), null);
			Map<Long, String> mapPessoaEmail = getDao(CorreioEletronicoDao.class).emailPrincipalContato(getIdsPessoa(listaPosDoc), TipoFinalidadeEndereco.CONTATO);
			Map<Long, List<IdentificadorRegistrado>> mapIdentificadores = getDao(IdentificadorRegistradoDao.class).findIdentRegisByPessoa(getPessoas(listaPosDoc));
			Map<Long, InstituicaoEnsino> mapIesPrincipal = getDao(ProgramaInstituicaoEnsinoDao.class).findIesPrincipalByProgramas(getIdsProgramas(listaPosDoc));
			Map<Long, List<NomeAbnt>> mapAbreviaturas = getDao(NomeAbntDao.class).findAbreviaturasByPessoas(getIdsPessoa(listaPosDoc));
			Map<Long, List<PosDocVinculo>> mapVinculos = getDao(PosDocVinculoDao.class).findVinculosByPosDoc(getIdsPosDoc(listaPosDoc), ano);
			dtos = gerarDTOs(listaPosDoc, mapPessoaTitulo, mapIdentificadores, mapPessoaEmail, mapIesPrincipal, mapAbreviaturas, mapVinculos);
		}
		
		builder.addReport(planilha, new PosDocConferenciaXlsReportBuilder(dtos));	
	}
	
	private List<RelatorioConferenciaPosDocDTO> gerarDTOs(List<PosDoc> listaPosDoc, Map<Long, TituloPessoaFisica> mapPessoaTitulo, Map<Long, List<IdentificadorRegistrado>> mapIdentificadores, Map<Long, String> mapPessoaEmail,
			Map<Long, InstituicaoEnsino> mapIesPrincipal, Map<Long, List<NomeAbnt>> mapAbreviaturas, Map<Long, List<PosDocVinculo>> mapVinculos) {

		List<RelatorioConferenciaPosDocDTO> dtos = new ArrayList<RelatorioConferenciaPosDocDTO>();
		
		for (PosDoc p : listaPosDoc) {
			
			p.getPessoa().setIdentificadoresRegistrados(mapIdentificadores.get(p.getPessoa().getId()));
			
			if (mapIesPrincipal.containsKey(p.getPrograma().getId()))
				p.getPrograma().setIesPrincipal(mapIesPrincipal.get(p.getPrograma().getId()));
			else
				p.getPrograma().setIesPrincipal(new InstituicaoEnsino());
			
			if (mapAbreviaturas.containsKey(p.getPessoa().getId())) {
				for (NomeAbnt ab : mapAbreviaturas.get(p.getPessoa().getId())) {
					if (p.getPessoa().getAbreviatura() == null || !p.getPessoa().getAbreviatura().isPrincipal())
						p.getPessoa().setAbreviatura(ab);
				}
			}
			
			p.setVinculos(mapVinculos.get(p.getId()));
			
			RelatorioConferenciaPosDocDTO dto = new RelatorioConferenciaPosDocDTO(  
					p.getPrograma().getId(),
					p.getPrograma().getCodigo(),
					p.getPrograma().getNome(),
					p.getPrograma().getAreaConhecimento().getAreaAvaliacao().getNome(),
					p.getPrograma().getIesPrincipal().getSgInstituicaoEnsino(),
					p.getPrograma().getIesPrincipal().getNmPessoa(),
					p.getId(),
					p.getPessoa().getId(),
					p.getPessoa().getNmPessoa(),
					p.getPessoa().getCPFouPassaporte().getTipoIdentificadorRegistrado().getDsTipoIdentificador(),
					p.getPessoa().getCPFouPassaporte().getNumeroIdentificadorRegistrado(),
					CalendarUtil.formatDate(p.getPessoaFisica().getDtNascimento()),
					p.getPessoaFisica().getDescricaoTpGenero(),
					p.getPessoa().getPais().getNmPais(),
					p.getPessoa().getPais().getNmNacionalidade() != null ? p.getPessoa().getPais().getNmNacionalidade() : "Estrangeiro",
					p.getPessoaFisica().getOrcid() == null ? "" : p.getPessoaFisica().getOrcid().getNumeroIdentificadorRegistrado(),
					p.getPessoa().getAbreviatura() == null ? "" : p.getPessoa().getAbreviatura().getNmAbreviadoAbnt(),
					mapPessoaEmail.get(p.getPessoa().getId()),
					p.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getSgInstituicaoEnsino(),
					p.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getNmPessoa(),
					mapVinculos.get(p.getId()),
					p.getInstituicaoEnsinoOrigem() == null ? "" : p.getInstituicaoEnsinoOrigem().getSgInstituicaoEnsino(),
					p.getInstituicaoEnsinoOrigem() == null ? "" : p.getInstituicaoEnsinoOrigem().getNmPessoa(),
                    !mapPessoaTitulo.containsKey(p.getPessoa().getId()) ? "" : mapPessoaTitulo.get(p.getPessoa().getId()).getGrauAcademico().getDenominacao(),
                    !mapPessoaTitulo.containsKey(p.getPessoa().getId()) ? 0l : CalendarUtil.getAno(mapPessoaTitulo.get(p.getPessoa().getId()).getDataFimTitulo()),
                    !mapPessoaTitulo.containsKey(p.getPessoa().getId()) ? "" : mapPessoaTitulo.get(p.getPessoa().getId()).getAreaConhecimento().getNome(),
                    !mapPessoaTitulo.containsKey(p.getPessoa().getId()) ? "" : mapPessoaTitulo.get(p.getPessoa().getId()).getInstituicaoEnsino().getSgInstituicaoEnsino(),
                    !mapPessoaTitulo.containsKey(p.getPessoa().getId()) ? "" : mapPessoaTitulo.get(p.getPessoa().getId()).getInstituicaoEnsino().getNmPessoa(),
                    !mapPessoaTitulo.containsKey(p.getPessoa().getId()) ? "" : mapPessoaTitulo.get(p.getPessoa().getId()).getInstituicaoEnsino().getPais().getNmPais()
			);
				
			dtos.add(dto);
		}
		return dtos;
	}
		
	/**
	 * Método responsável por retornar os participantes externos selecionados
	 * 
	 * @return
	 */
	private List<Long> getIdsPessoa(List<PosDoc> listaPosDoc) {
		List<Long> retorno = new ArrayList<Long>();
		for(PosDoc pIes : listaPosDoc){
			retorno.add(pIes.getPessoa().getId());
		}
		return retorno;
	}
	
	private List<Long> getIdsPosDoc(List<PosDoc> listaPosDoc) {
		List<Long> retorno = new ArrayList<Long>();
		for(PosDoc p : listaPosDoc){
			retorno.add(p.getId());
		}
		return retorno;
	}
	
	private List<Pessoa> getPessoas(List<PosDoc> listaPosDoc){
		List<Pessoa> retorno = new ArrayList<Pessoa>();
		for(PosDoc pIes : listaPosDoc){
			retorno.add(pIes.getPessoa());
		}
		return retorno;
	}
	
	private List<Long> getIdsProgramas(List<PosDoc> listaPosDoc){
		List<Long> retorno = new ArrayList<>();
		for(PosDoc p : listaPosDoc){
			retorno.add(p.getPrograma().getId());
		}
		
		return retorno;
	}
	
	private class PosDocConferenciaXlsReportBuilder extends AbstractXlsReportBuilder<RelatorioConferenciaPosDocDTO>{

		List<RelatorioConferenciaPosDocDTO> listaDTOs;
		
		public PosDocConferenciaXlsReportBuilder(List<RelatorioConferenciaPosDocDTO> listaDTOs) {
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
					"Identificador do Pós-Doc",
					"Identificador da Pessoa",
					"Pós-Doc Nome",
					"Tipo do Documento",
					"Número do Documento",
					"Data de Nascimento",
					"Gênero",
					"País", 
					"Nacionalidade",
					"ORCID",
					"Abreviatura",  
					"E-mail", 
					"Pós-Doc IES Sigla", 
					"Pós-Doc IES Nome",
					"Vínculo Início",
					"Vínculo Fim",
					"Origem IES Sigla", 
					"Origem IES Nome", 
					"Titulação Nível", 
					"Titulação Ano",
					"Titulação Área", 
					"Titulação IES Sigla", 
					"Titulação IES Nome", 
					"Titulação País");
		}

		@Override
		public void buildBody(ParametrosRelatorio parametros) {
			
			if (ValidatorUtil.isNotEmpty(listaDTOs))
				buildRows(listaDTOs);
			
		}

		@Override
		public void buildRow(RelatorioConferenciaPosDocDTO obj) {
			
			if (ValidatorUtil.isNotEmpty(obj.getVinculos())) {
				for (PosDocVinculo vinculo : obj.getVinculos()) {
					
					addRowComLong(obj.getIdProg(), obj.getCdProg(), obj.getNmProg(), obj.getNmAreaAvaliacao().trim(), obj.getSgIes(), obj.getNmIes(), obj.getIdPosDoc(), obj.getIdPessoa(),
							obj.getNmPosDoc(), obj.getTpDocumento(), obj.getNrDocumento(), obj.getDtNascimento(), obj.getGereno(), obj.getNmPais(),
							obj.getNacionalidade(), obj.getOrcid(), obj.getAbreviatura(), obj.getEmail(), obj.getSgIesPosDoc(), obj.getNmIesPosDoc(),
							CalendarUtil.formatDate(vinculo.getDataInicio()), vinculo.getDataFim() == null ? "" : CalendarUtil.formatDate(vinculo.getDataFim()),
							obj.getSgIesOrigem(), obj.getNmIesOrigem(), obj.getNivelTitulacao(), obj.getAnoTitulacao() == 0l ? "" : obj.getAnoTitulacao(), obj.getAreaTitulacao(),
							obj.getSgIesTitulacao(), obj.getNmIesTitulacao(), obj.getPaisTitulacao());
					
				}
			}
		}
		
	}
	
	public List<String> getNomesDosRelatoriosEmExcel() {
		return Arrays.asList(RELATORIOS_EXCEL);
	}

	public Boolean preencherPlanilha(XlsReportBuilder builder, Sheet planilha, Integer ano, Long idIes, Long idPrograma) {
//		Date inicio = new Date(); 
//		System.out.println("Gerando relatório: " + planilha.getSheetName());
		if (NOME_RELATORIO_POS_DOC.equals(planilha.getSheetName())) {
			preencherPlanilhaDoRelatorioDeConferenciaDePosDocs(builder, planilha, ano, idPrograma, idIes);
		}
//		Date fim = new Date();
//		System.out.println("Relatório Gerado em " + ((fim.getTime() - inicio.getTime()) / 1000) + " segundos: " + planilha.getSheetName());
		return true;
	}
	
}
