package br.gov.capes.sucupira.pcn.negocio;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.MalformedURLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;

import javax.ejb.AsyncResult;
import javax.ejb.Asynchronous;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;

import com.itextpdf.text.BadElementException;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.factory_dao.facade.FacadeFabricaDao;
import br.gov.capes.comum.ppg_online.adapter.dominio.TipoProducaoAdapter;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.VeiculoPublicacaoAdapter;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.EnderecoFisicoDao;
import br.gov.capes.corporativo.dao.EnderecoURLDao;
import br.gov.capes.corporativo.dao.GrauAcademicoDao;
import br.gov.capes.corporativo.dao.TelefoneDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.EnderecoFisico;
import br.gov.capes.corporativo.dominio.EnderecoURL;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.Telefone;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo_pre.dao.CorreioEletronicoPreDao;
import br.gov.capes.corporativo_pre.dao.IdentificadorRegistradoPreDao;
import br.gov.capes.corporativo_pre.dao.NomeAbntPreDao;
import br.gov.capes.corporativo_pre.dao.TituloPessoaFisicaPreDao;
import br.gov.capes.corporativo_pre.dominio.CorreioEletronicoPre;
import br.gov.capes.corporativo_pre.dominio.IdentificadorRegistradoPre;
import br.gov.capes.corporativo_pre.dominio.NomeAbntPre;
import br.gov.capes.corporativo_pre.dominio.TituloPessoaFisicaPre;
import br.gov.capes.sucupira.avaliacao.dominio.Reconsideracao;
import br.gov.capes.sucupira.coletaonline.dao.FormularioMetadadoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dao.SubtipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.MetadadosPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProReitorDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProReitor;
import br.gov.capes.sucupira.pcn.dao.PropostaConteudoMetadadoDao;
import br.gov.capes.sucupira.pcn.dao.PropostaCursoDao;
import br.gov.capes.sucupira.pcn.dao.PropostaDocenteDao;
import br.gov.capes.sucupira.pcn.dao.PropostaDocenteDisciplinaDao;
import br.gov.capes.sucupira.pcn.dao.PropostaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.pcn.dao.PropostaPoloDao;
import br.gov.capes.sucupira.pcn.dao.PropostaProducaoDao;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dao.PropostaProjetoPesquisaDao;
import br.gov.capes.sucupira.pcn.dao.PropostaQuantProducaoDocenteDao;
import br.gov.capes.sucupira.pcn.dao.RelatorioGeralPropostaDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaAreaConcentracao;
import br.gov.capes.sucupira.pcn.dominio.PropostaCaracterizacao;
import br.gov.capes.sucupira.pcn.dominio.PropostaConteudoMetadado;
import br.gov.capes.sucupira.pcn.dominio.PropostaContextualizacao;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaDisciplina;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocente;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaLinhaPesquisa;
import br.gov.capes.sucupira.pcn.dominio.PropostaPolo;
import br.gov.capes.sucupira.pcn.dominio.PropostaProducao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.PropostaProjetoPesquisa;
import br.gov.capes.sucupira.pcn.dominio.PropostaQuantProducaoDocente;
import br.gov.capes.sucupira.pcn.relatorio.RelatorioPropostaPrograma;
import br.gov.capes.sucupira.pcn.relatorio.RelatorioPropostaProgramaXLS;
import br.gov.capes.sucupira.pcn.relatorio.componente.AreaConcentracaoRelatorioBuilder;
import br.gov.capes.sucupira.pcn.relatorio.componente.AtividadesDocentesRelatorioBuilder;
import br.gov.capes.sucupira.pcn.relatorio.componente.AtuacaoDocenteRelatorioBuilder;
import br.gov.capes.sucupira.pcn.relatorio.componente.AtuacaoDocenteRelatorioXLSBuilder;
import br.gov.capes.sucupira.pcn.relatorio.componente.CabecalhoRodapePagina;
import br.gov.capes.sucupira.pcn.relatorio.componente.CabecalhoRodapeProponenteProposta;
import br.gov.capes.sucupira.pcn.relatorio.componente.CaracteristicasCursoRelatorioBuilder;
import br.gov.capes.sucupira.pcn.relatorio.componente.CaracterizacaoRelatorioBuilder;
import br.gov.capes.sucupira.pcn.relatorio.componente.ComprovantePropostaProgramaBuilder;
import br.gov.capes.sucupira.pcn.relatorio.componente.ContextualizacaoRelatorioBuilder;
import br.gov.capes.sucupira.pcn.relatorio.componente.CursoRelatorioBuilder;
import br.gov.capes.sucupira.pcn.relatorio.componente.DadosGeraisDocenteRelatorioXLSBuilder;
import br.gov.capes.sucupira.pcn.relatorio.componente.DisciplinasRelatorioBuilder;
import br.gov.capes.sucupira.pcn.relatorio.componente.DocenteRelatorioBuilder;
import br.gov.capes.sucupira.pcn.relatorio.componente.InstituicaoRelatorioBuilder;
import br.gov.capes.sucupira.pcn.relatorio.componente.LinhaPesquisaRelatorioBuilder;
import br.gov.capes.sucupira.pcn.relatorio.componente.MetadadosRelatorioBuilder;
import br.gov.capes.sucupira.pcn.relatorio.componente.ProducaoDocenteRelatorioBuilder;
import br.gov.capes.sucupira.pcn.relatorio.componente.ProducaoDocenteRelatorioXLSBuilder;
import br.gov.capes.sucupira.pcn.relatorio.componente.ProjetoPesquisaRelatorioBuilder;
import br.gov.capes.sucupira.pcn.relatorio.componente.PropostaPoloRelatorioBuilder;
import br.gov.capes.sucupira.pcn.relatorio.componente.QuantitativoProdDocenteRelatorioBuilder;
import br.gov.capes.sucupira.pcn.relatorio.componente.QuantitativoProdDocenteRelatorioXLSBuilder;
import br.gov.capes.sucupira.pcn.relatorio.componente.QuantitativoTipoProducaoDocenteXLSBuilder;
import br.gov.capes.sucupira.pcn.relatorio.componente.QuantitativosPropostaRelatorioBuilder;
import br.gov.capes.sucupira.pcn.relatorio.dao.ColegioAreaAvaliacaoDao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações de regra negócio de geração de relatório de
 * propostas
 * 
 * @author Mário Melo
 *
 */
@Stateless
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class ProcessadorGeracaoRelatorioPropostas extends ProcessadorSucupira{

	@Inject
	private RelatorioGeralPropostaDao dao;
	
	
	/**
	 * Método responsável pela geração de relatório
	 * 
	 * @param proposta
	 * @return
	 * @throws DAOException 
	 * @throws NegocioException
	 */
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorio( PropostaPrograma p) throws DAOException, NegocioException {
		
		SucupiraTempFile pdf = new SucupiraTempFile(); 
		try {
			
			PropostaPrograma proposta = carregaDadosPropostaPrograma(p);
			RelatorioPropostaPrograma relatorio = criaBaseRelatorioProposta(proposta);
			
			carregaCorpoRelatorio(relatorio, proposta);
			
			pdf = relatorio.finish();
			
		} catch (IOException | DocumentException e) {
			e.printStackTrace();
			throw new NegocioException("Ocorreu um erro no processo de geração do relatório.", e.getCause());
		}
		
		return new AsyncResult<SucupiraTempFile>(pdf);
	}
	
	@Asynchronous
	public Future<SucupiraTempFile> gerarComprovante( PropostaPrograma p) throws DAOException, NegocioException {
		
		SucupiraTempFile pdf = new SucupiraTempFile(); 
		try {
			Reconsideracao rec = p.getReconsideracao();
			PropostaPrograma proposta = carregaDadosPropostaPrograma(p);
			proposta.setReconsideracao(rec);
			RelatorioPropostaPrograma relatorio = criaBaseComprovanteHomologacao(proposta);
			
			carregarCorpoComprovante(relatorio, proposta);
			
			pdf = relatorio.finish();
			
		} catch (IOException | DocumentException e) {
			e.printStackTrace();
			throw new NegocioException("Ocorreu um erro no processo de geração do comprovante.", e.getCause());
		}
		
		return new AsyncResult<SucupiraTempFile>(pdf);
	}
	
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorioProponenteProReitor(PropostaPrograma p) throws DAOException, NegocioException{
		SucupiraTempFile pdf = new SucupiraTempFile(); 
		
		try {
			
			PropostaPrograma proposta = carregaDadosPropostaPrograma(p);
			RelatorioPropostaPrograma relatorio = criaBaseRelatorioPropostaProponenteProReitor(proposta);
			
			carregaCorpoRelatorio(relatorio, proposta);
			
			pdf = relatorio.finish();
			
		} catch (IOException | DocumentException e) {
			e.printStackTrace();
			throw new NegocioException("Ocorreu um erro no processo de geração do relatório.", e.getCause());
		}
		
		return new AsyncResult<SucupiraTempFile>(pdf);
	}
	
	private RelatorioPropostaPrograma criaBaseRelatorioProposta(PropostaPrograma proposta) throws MalformedURLException, BadElementException, IOException, DocumentException, DAOException{
		return new RelatorioPropostaPrograma(new CabecalhoRodapePagina(proposta, carregaDadosGrauAcademicoPropostaPrograma(proposta)));
	}
	
	private RelatorioPropostaPrograma criaBaseComprovanteHomologacao(PropostaPrograma proposta) throws MalformedURLException, BadElementException, IOException, DocumentException, DAOException{
		return new RelatorioPropostaPrograma(new CabecalhoRodapePagina(proposta, carregaDadosGrauAcademicoPropostaPrograma(proposta)));
	}

	
	private RelatorioPropostaPrograma criaBaseRelatorioPropostaProponenteProReitor(PropostaPrograma proposta) throws MalformedURLException, BadElementException, IOException, DocumentException, DAOException{
		return new RelatorioPropostaPrograma(new CabecalhoRodapeProponenteProposta(proposta, carregaDadosGrauAcademicoPropostaPrograma(proposta)));
	}
	
	private void carregaCorpoRelatorio(RelatorioPropostaPrograma relatorio, PropostaPrograma proposta) throws DAOException, FileNotFoundException, DocumentException{
		if (relatorio != null && proposta != null){
			
			carregaDadosPropostaInsituicaoEnsino(relatorio,proposta);
			carregaDadosPropostaPolos(relatorio,proposta);
			carregaDadosPropostaCaracterizacao(relatorio,proposta);
			carregaDadosPropostaContextualizacao(relatorio, proposta);
			carregaDadosPropostaMetadados(relatorio,proposta);
			carregaDadosPropostaAreaLinha(relatorio,proposta);
			carregaDadosPropostaCursoDisciplina(relatorio, proposta);
			carregaDadosPropostaDocentes(relatorio, proposta);
			carregaDadosPropostaProjeto(relatorio,proposta);
			carregaDadosPropostaProducao(relatorio,proposta);
		}
	}
	
	
	private void carregarCorpoComprovante(RelatorioPropostaPrograma relatorio, PropostaPrograma proposta)throws DAOException, FileNotFoundException, DocumentException {
		if (relatorio != null && proposta != null){
			carregarDadosComprovante(relatorio,proposta);
		}
	}
	
	private void carregarDadosComprovante(RelatorioPropostaPrograma relatorio, PropostaPrograma proposta) throws DAOException, FileNotFoundException, DocumentException {
		
		relatorio.addSubRelatorio(new ComprovantePropostaProgramaBuilder(proposta));
	}
	
	private void carregaDadosPropostaDocentes(RelatorioPropostaPrograma relatorio, PropostaPrograma proposta) throws DAOException, FileNotFoundException, DocumentException {
		List<PropostaDocente> docentes = (getDao(PropostaDocenteDao.class).findDocentesByPropostaPrograma(proposta.getId()));
		
		if(ValidatorUtil.isNotEmpty(docentes)){
			recuperaDadosPessoaisDocentes(docentes);
			
			List<Long> idDocentes = SucupiraUtil.getIdsObjetos(docentes);
			relatorio.addSubRelatorio(new DocenteRelatorioBuilder(docentes));
			relatorio.addSubRelatorio(new AtividadesDocentesRelatorioBuilder(docentes, 
					getDao(PropostaProjetoPesquisaDao.class).getQuantitativoProjPesqByDocente(idDocentes), 
					getDao(PropostaDocenteDisciplinaDao.class).getQuantidadeDisciplinasByDocente(idDocentes)));
			
			Map<Long, List<PropostaQuantProducaoDocente>> qntProducaoReal = getDao(PropostaProducaoDao.class).findQuantProducaoRealByDocentes(idDocentes,proposta.getModalidade().getId());
			if (qntProducaoReal != null)
				relatorio.addSubRelatorio(new QuantitativoProdDocenteRelatorioBuilder(docentes, qntProducaoReal));
			
			relatorio.addSubRelatorio(new AtuacaoDocenteRelatorioBuilder(docentes, 
					getDao(PropostaDocenteDao.class).findPropostaDocenteByExcluiProposta(proposta.getId()), 
					dao.findDocentePartiticipanteProgramaByProposta(proposta.getId())));
		}
	}
	
	private void carregaRelatorioDadosGeraisDocenteXls(RelatorioPropostaProgramaXLS builder, PropostaPrograma proposta, List<PropostaDocente> docentes) {
		
		List<Long> idDocentes = SucupiraUtil.getIdsObjetos(docentes);
		builder.addReport("Dados Gerais", new DadosGeraisDocenteRelatorioXLSBuilder(docentes, 
				getDao(PropostaProjetoPesquisaDao.class).getQuantitativoProjPesqByDocente(idDocentes), 
				getDao(PropostaDocenteDisciplinaDao.class).getQuantidadeDisciplinasByDocente(idDocentes)));
	}
	
	private void carregaRelatorioDadosProducaoDocenteComparativoXls(RelatorioPropostaProgramaXLS builder, PropostaPrograma proposta, List<PropostaDocente> docentes){
		List<Long> idsDocente = SucupiraUtil.getIdsObjetos(docentes);
		Map<Long, List<PropostaQuantProducaoDocente>> qntProducaoReal = getDao(PropostaProducaoDao.class).findQuantProducaoRealByDocentes(idsDocente,proposta.getModalidade().getId());
		Map<TipoProducaoAdapter, List<SubtipoProducao>> mapaSubTipos = getDao(SubtipoProducaoDao.class).findAllTipoSubTipo();
		builder.addReport("Quantitativo", new QuantitativoProdDocenteRelatorioXLSBuilder(docentes, qntProducaoReal, mapaSubTipos));
	}
	
	private void carregaRelatorioDadosProducaoDocentePorTipoXls(RelatorioPropostaProgramaXLS builder, PropostaPrograma proposta, List<PropostaDocente> docentes, long idTipoProducao){
		
		Map<Long, Map<PropostaProducao, Long>> quantitativosBib =  dao.findQuantitativoProducaoByPropostaTipo(proposta.getId(),idTipoProducao, proposta.getModalidade().getId());
		Map<TipoProducaoAdapter, List<SubtipoProducao>> mapaSubTipos = getDao(SubtipoProducaoDao.class).findAllTipoSubTipo();
		TipoProducao tipo = new TipoProducao(idTipoProducao);
		Pair<TipoProducao, List<SubtipoProducao>> mapaTipoSubTipo = new Pair<TipoProducao, List<SubtipoProducao>>(tipo, mapaSubTipos.get(tipo));
		
		String titulo = "Quantitativo - " + tipo.getNome();
		
		builder.addReport(titulo, new QuantitativoTipoProducaoDocenteXLSBuilder(docentes, quantitativosBib, mapaTipoSubTipo));
		
	}
	
	private void carregaRelatorioDadosAtuacaoDocenteXls(RelatorioPropostaProgramaXLS builder, PropostaPrograma proposta, List<PropostaDocente> docentes){
		
		Map<Long, List<PropostaDocente>> outrasPropostas = getDao(PropostaDocenteDao.class).findPropostaDocenteByExcluiProposta(proposta.getId()); 
		Map<Long, List<Docente>> outrosProgramas = dao.findDocentePartiticipanteProgramaByProposta(proposta.getId());
		
		builder.addReport("Atuação Docente", new AtuacaoDocenteRelatorioXLSBuilder(docentes, outrasPropostas, outrosProgramas));
	}
	
	private void carregaDadosPropostaCursoDisciplina(RelatorioPropostaPrograma relatorio, PropostaPrograma proposta) throws DAOException, FileNotFoundException, DocumentException {
		
		Map<Long,PropostaCurso> mapaCursos = dao.findPropostaCursoByPropostaPrograma(proposta.getId());
		Map<Long, List<PropostaDisciplina>> disciplinas = dao.findDisciplinaAreaConcDocenteByProposta(proposta.getId());
		for (PropostaCurso curso : mapaCursos.values()){
			curso.setPropostaPrograma(proposta);
			
			relatorio.addSubRelatorio(new CursoRelatorioBuilder(curso));
			relatorio.addSubRelatorio(new CaracteristicasCursoRelatorioBuilder(curso));
			relatorio.addSubRelatorio(new DisciplinasRelatorioBuilder(disciplinas.get(curso.getId())));
		}
	}

	private void carregaDadosPropostaMetadados(RelatorioPropostaPrograma relatorio, PropostaPrograma proposta) throws DAOException, FileNotFoundException, DocumentException {
		
		Map<MetadadosPrograma, List<PropostaConteudoMetadado>> mapaMetadados = new HashMap<MetadadosPrograma, List<PropostaConteudoMetadado>>();
		List<MetadadosPrograma> meta = new ArrayList<MetadadosPrograma>();
		
		FormularioMetadadoPrograma formulario = getDao(FormularioMetadadoProgramaDao.class).findProjetadoCursosNovos();
		if(formulario != null && formulario.getMetadados() != null)
			meta = formulario.getMetadados();
		
		for (MetadadosPrograma m : meta){

			List<PropostaConteudoMetadado> conteudo = getDao(PropostaConteudoMetadadoDao.class).findByPropostaMetadado(proposta.getId(), m.getId());
			if (conteudo != null && !conteudo.isEmpty()){
				if (!mapaMetadados.containsKey(m))
					mapaMetadados.put(m, new ArrayList<PropostaConteudoMetadado>());
				mapaMetadados.get(m).addAll(conteudo);
			}

		}
		
		relatorio.addSubRelatorio(new MetadadosRelatorioBuilder(mapaMetadados));
	}

	private void carregaDadosPropostaAreaLinha(RelatorioPropostaPrograma relatorio, PropostaPrograma proposta) throws DAOException, FileNotFoundException, DocumentException{
		List<AbstractComponentSucupiraReport> areasLinhas = new ArrayList<AbstractComponentSucupiraReport>();
		carregaDadosQuantitativosProposta(areasLinhas,proposta);
		carregaDadosPropostaAreaConcentracao(areasLinhas,proposta);
		carregaDadosPropostaLinhaPesquisa(areasLinhas,proposta);
		relatorio.addSubRelatorio(areasLinhas);
	}
	
	private List<GrauAcademico> carregaDadosGrauAcademicoPropostaPrograma(PropostaPrograma proposta) {
		return getDao(GrauAcademicoDao.class).findByPropostaPrograma(proposta.getId());
	}

	private void carregaDadosPropostaProducao(RelatorioPropostaPrograma relatorio, PropostaPrograma proposta) throws DAOException, FileNotFoundException, DocumentException {
		
		Map<PropostaDocente, Map<SubtipoProducao, List<PropostaProducao>>> producoes = dao.findProducoesByProposta(proposta.getId(), getIdAutoCompleteISSN());
		Map<Long, List<String>> autores = dao.findPropostaProducaoDocenteAutorByPropostaPrograma(proposta.getId());
		Map<Long, Map<String, String>> detalhes = getDao(PropostaProducaoDao.class).recuperaDadosProducoes(proposta.getId());
		Map<Long, VeiculoPublicacaoAdapter> veiculos = FacadeFabricaDao.getFabricaQualis()
				.getVeiculoPublicacaoDao().findClassificacaoQualisProducoes(proposta.getAreaAvaliacao().getId(), proposta.getId(), getIdAutoCompleteISSN());
		
		relatorio.addSubRelatorio(new ProducaoDocenteRelatorioBuilder(producoes, autores, veiculos, detalhes));
	}

	private void carregaDadosPropostaProjeto(RelatorioPropostaPrograma relatorio,PropostaPrograma proposta) throws DAOException, FileNotFoundException, DocumentException {
		List<PropostaProjetoPesquisa> projetos = dao.findProjetoByProposta(proposta.getId());
		relatorio.addSubRelatorio(new ProjetoPesquisaRelatorioBuilder(projetos));
	}

	private void carregaDadosPropostaLinhaPesquisa(List<AbstractComponentSucupiraReport> areasLinhas, PropostaPrograma proposta) {
		/* Carrega os dados das linhas de pesquisas. */
		List<PropostaLinhaPesquisa> linhas = (getGenericDao().findByField(PropostaLinhaPesquisa.class, "propostaPrograma.id", proposta.getId()));
		areasLinhas.add(new LinhaPesquisaRelatorioBuilder(linhas));
	}

	private void carregaDadosPropostaAreaConcentracao(List<AbstractComponentSucupiraReport> areasLinhas, PropostaPrograma proposta) {
		/* Carrega os dados das áreas de concentração. */
		List<PropostaAreaConcentracao> areas = (getGenericDao().findByField(PropostaAreaConcentracao.class, "propostaPrograma.id", proposta.getId()));
		areasLinhas.add(new AreaConcentracaoRelatorioBuilder(areas));
	}

	private void carregaDadosPropostaCaracterizacao(RelatorioPropostaPrograma relatorio, PropostaPrograma proposta) throws DAOException, FileNotFoundException, DocumentException {
		PropostaCaracterizacao propCaracterizacao = getGenericDao().findUniqueByField(PropostaCaracterizacao.class, "proposta.id", proposta.getId());
		relatorio.addSubRelatorio(new CaracterizacaoRelatorioBuilder(propCaracterizacao, proposta.getMunicipioOfertado()));
	}
	
	private void carregaDadosPropostaContextualizacao(RelatorioPropostaPrograma relatorio, PropostaPrograma proposta) throws DAOException, FileNotFoundException, DocumentException {
		PropostaContextualizacao propContextualizacao = getGenericDao().findUniqueByField(PropostaContextualizacao.class, "proposta.id", proposta.getId());
		relatorio.addSubRelatorio(new ContextualizacaoRelatorioBuilder(propContextualizacao));
	}

	private void carregaDadosPropostaInsituicaoEnsino(RelatorioPropostaPrograma relatorio, PropostaPrograma proposta) throws DAOException, FileNotFoundException, DocumentException {
		/* Carrega os dados das instituições de ensino. */
		List<PropostaInstituicaoEnsino> pies = getDao(PropostaInstituicaoEnsinoDao.class).findPropostaIesProjetadaByPropostaPrograma(proposta.getId());
		
		if (ValidatorUtil.isNotEmpty(pies))
			recuperaDadosIesProposta(pies,proposta);
		
		relatorio.addSubRelatorio(new InstituicaoRelatorioBuilder(pies));
	}
	
	private void carregaDadosPropostaPolos(RelatorioPropostaPrograma relatorio, PropostaPrograma proposta) throws DAOException, FileNotFoundException, DocumentException {
		List<PropostaPolo> polos = getDao(PropostaPoloDao.class).findByProposta(proposta);
		relatorio.addSubRelatorio(new PropostaPoloRelatorioBuilder(polos));
	}

	private PropostaPrograma carregaDadosPropostaPrograma(PropostaPrograma p) {
		PropostaPrograma proposta = getDao(PropostaProgramaDao.class).findProjetadoByPrimaryKey(p.getId());
		
		if(ValidatorUtil.isNotEmpty(proposta.getAreaAvaliacao().getId()))
			proposta.setColegio(getDao(ColegioAreaAvaliacaoDao.class).findNomeColegioByAreaAvaliacao(proposta.getAreaAvaliacao().getId()));
		
		if(ValidatorUtil.isNotEmpty(proposta.getPrograma())){
			proposta.getPrograma().setCursos(getDao(CursoDao.class).findCursobyPrograma(proposta.getPrograma().getId()));
		}
		
		proposta.setInstituicoes(p.getInstituicoes());
		
		if(ValidatorUtil.isEmpty(proposta.getInstituicoes()))
			proposta.setInstituicoes(getDao(PropostaInstituicaoEnsinoDao.class).findByProposta(proposta.getId()));
		
		return proposta;
	}
	
	/**
	 * Método responsável por recuperar os dados de Instituição de Ensino referente a proposta
	 * 
	 * @param pIes
	 * @param proposta
	 */
	private void recuperaDadosIesProposta(List<PropostaInstituicaoEnsino> pIes, PropostaPrograma proposta){
		
		if(ValidatorUtil.isNotEmpty(pIes)){
			List<Long> idsIES = new ArrayList<Long>();
			
			for (PropostaInstituicaoEnsino p : pIes){
				idsIES.add(p.getInstituicao().getId());
			}
			
			Map<Long, EnderecoFisico> enderecosIes = getDao(EnderecoFisicoDao.class).findMapEnderecoFisicoPrincipalByPessoaIES(idsIES,TipoFinalidadeEndereco.CONTATO);
			Map<Long, String> emailsIes = getDao(CorreioEletronicoDao.class).emailPrincipalContato(idsIES,TipoFinalidadeEndereco.CONTATO);
			
			Map<Long, ProReitor> proReitoresIes = getDao(ProReitorDao.class).findProReitorByIes(idsIES);
			
			Map<Long, String> urlIes = getDao(EnderecoURLDao.class).findAllPrincipalByPessoa(idsIES,TipoFinalidadeEndereco.CONTATO,true);
			
			List<Long> finalidades = new ArrayList<Long>();
			finalidades.add(TipoFinalidadeEndereco.CONTATO);
			finalidades.add(TipoFinalidadeEndereco.COMERCIAL);
			
			Map<Long, Telefone> telefoneIes = getDao(TelefoneDao.class).findTelefonesByPessoaJuridicas(idsIES, false, TipoFinalidadeEndereco.CONTATO, TipoFinalidadeEndereco.COMERCIAL);
			
			proposta.setInstituicoes(pIes);
			
			for(PropostaInstituicaoEnsino p : pIes){
				long idies = p.getInstituicao().getId();
				
				if (emailsIes.containsKey(idies))
					p.setEmail(new CorreioEletronico(emailsIes.get(idies)));
				
				if (enderecosIes.containsKey(idies))
					p.setEndereco(enderecosIes.get(idies));
				
				if (proReitoresIes.containsKey(idies)){
					p.setProReitor(proReitoresIes.get(idies));
				}
				
				if (urlIes.containsKey(idies)){
					EnderecoURL url = new EnderecoURL();
					url.setDsUrl(urlIes.get(idies));
					p.setUrl(url);
				}
				
				if (telefoneIes.containsKey(idies)){
					p.getInstituicao().setTelefone(telefoneIes.get(idies));
				}
				
				if(p.isPrincipal()){

					proposta.getPessoa().setTelefone(getDao(TelefoneDao.class).findUltimoTelefoneByPessoa(proposta.getPessoa().getId(), TipoFinalidadeEndereco.CONTATO));
					
					proposta.getPessoa().setCorreioEletronico(getDao(CorreioEletronicoDao.class).findProjetadoByPessoa(proposta.getPessoa().getId(), TipoFinalidadeEndereco.CONTATO));

					proposta.setIntituicaoEnsino(p);
					
					p.setProposta(proposta);
					
				}
			}
		}
		
	}
	
	/**
	 * Responsável por recuperar alguns dados pessoais dos docentes
	 * 
	 * @param proposta 
	 * @return
	 */
	private void recuperaDadosPessoaisDocentes(List<PropostaDocente> docentes){
		if(!ValidatorUtil.isEmpty(docentes)){
			List<Long> idsPessoa = new ArrayList<Long>();
			List<Long> idsDocente = new ArrayList<Long>();

			for(PropostaDocente d : docentes){
				idsPessoa.add(d.getPessoa().getId());
				idsDocente.add(d.getId());
			}

			Map<Long, List<PropostaQuantProducaoDocente>> mapaPropostaQuant =  getDao(PropostaQuantProducaoDocenteDao.class).findMapaAllByDocente(idsDocente);
			Map<Long, TituloPessoaFisicaPre> mapaTitulo = getDao(TituloPessoaFisicaPreDao.class).findMapaTituloMaisRecenteByPessoa(idsPessoa);
			Map<Long, CorreioEletronicoPre> mapaEmail = getDao(CorreioEletronicoPreDao.class).findMapaCorreioEletronicoByPessoa(idsPessoa);

			for(PropostaDocente d : docentes){
				d.getPessoa().setTituloPessoaFisica(mapaTitulo.get(d.getPessoa().getId()));
				d.getPessoa().setCorreioEletronico(mapaEmail.get(d.getPessoa().getId()));
				d.setProducoesComplementares(mapaPropostaQuant.get(d.getId()));
			}

			Map<Long, IdentificadorRegistradoPre> identificadores = getDao(IdentificadorRegistradoPreDao.class).findUltimoIdentificadorByPessoas(idsPessoa);
			Map<Long, List<NomeAbntPre>> abreviaturas = getDao(NomeAbntPreDao.class).findAbreviaturasByPessoas(idsPessoa);

			for(PropostaDocente d : docentes){
				d.getPessoa().setIdentificador(identificadores.get(d.getPessoa().getId()));
				d.getPessoa().setNomesAbreviados(abreviaturas.get(d.getPessoa().getId()));
			}
		}
	}
	
	/**
	 * Método responsável em retornar os quantitativos de proposta
	 * 
	 * @param proposta
	 * @return
	 * @throws DAOException
	 */
	private void carregaDadosQuantitativosProposta(List<AbstractComponentSucupiraReport> areasLinhas, PropostaPrograma proposta) throws DAOException{
		
		List<Pair<Object,Object>> qnt = new ArrayList<Pair<Object,Object>>();
		
		qnt.add(new Pair<Object, Object>("Área(s) de Concentração", getGenericDao().countByField(PropostaAreaConcentracao.class, "propostaPrograma.id", proposta.getId())));
		qnt.add(new Pair<Object, Object>("Linha(s) de Pesquisa", getGenericDao().countByField(PropostaLinhaPesquisa.class, "propostaPrograma.id", proposta.getId())));
		qnt.add(new Pair<Object, Object>("Projeto(s) de Pesquisa", getGenericDao().countByField(PropostaProjetoPesquisa.class, "propostaPrograma.id", proposta.getId())));
		qnt.add(new Pair<Object, Object>("Disciplina(s)", getGenericDao().countByField(PropostaDisciplina.class, "propostaCurso.propostaPrograma.id", proposta.getId())));
		qnt.add(new Pair<Object, Object>("Docente(s) Permanente(s)", getGenericDao().countByFields(PropostaDocente.class, new String[]{"propostaPrograma.id","categoria.id"}, new Object[]{proposta.getId(),CategoriaDocente.PERMANENTE})));
		qnt.add(new Pair<Object, Object>("Docente(s) Colaborador(es)", getGenericDao().countByFields(PropostaDocente.class, new String[]{"propostaPrograma.id","categoria.id"}, new Object[]{proposta.getId(),CategoriaDocente.COLABORADOR})));
		//qnt.add(new Pair<Object, Object>("Docente(s) Visitante(s)", getGenericDao().countByFields(PropostaDocente.class, new String[]{"propostaPrograma.id","categoria.id"}, new Object[]{proposta.getId(),CategoriaDocente.VISITANTE})));
		
		areasLinhas.add(new QuantitativosPropostaRelatorioBuilder(qnt));
	}
	
	/**
	 * Método responsável pela geração de relatório em formato xls
	 * 
	 * @param proposta
	 * @param tiposRelatorios
	 * @return
	 * @throws IOException 
	 * @throws NegocioException 
	 * @throws DAOException 
	 */
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorioXLS(PropostaPrograma proposta, List<Integer> tiposRelatorios) throws IOException, DAOException, NegocioException{
		
		List<PropostaDocente> docentes = (getDao(PropostaDocenteDao.class).findDocentesByPropostaPrograma(proposta.getId()));
		
		recuperaDadosPessoaisDocentes(docentes);

		
		if (ValidatorUtil.isNotEmpty(docentes)){
			SucupiraTempFile xls = null;
			
			RelatorioPropostaProgramaXLS builder = new RelatorioPropostaProgramaXLS(proposta);

			recuperaDadosPessoaisDocentes(docentes);
			
			List<Long> idsDocente = new ArrayList<Long>();
			List<Long> idsPessoaPre = new ArrayList<Long>();
			
			for(PropostaDocente d : docentes){
				idsDocente.add(d.getId());
				idsPessoaPre.add(d.getPessoa().getId());
			}
			
			
			if (tiposRelatorios.contains((int)RelatorioPropostaProgramaXLS.RELATORIO_DADOS_GERAIS_DOCENTE) )
				carregaRelatorioDadosGeraisDocenteXls(builder,proposta,docentes);
			
			if (tiposRelatorios.contains((int)RelatorioPropostaProgramaXLS.RELATORIO_PRODUCAO_DOCENTE_COMPARATIVO))
				carregaRelatorioDadosProducaoDocenteComparativoXls(builder,proposta,docentes);
			
			if (tiposRelatorios.contains((int)RelatorioPropostaProgramaXLS.RELATORIO_PRODUCAO_DOCENTE_RECENTE_BIBLIOGRAFICA))
				carregaRelatorioDadosProducaoDocentePorTipoXls(builder,proposta,docentes,TipoProducao.BIBLIOGRAFICA);
			
			if (tiposRelatorios.contains((int)RelatorioPropostaProgramaXLS.RELATORIO_PRODUCAO_DOCENTE_RECENTE_TECNICA)) 
				carregaRelatorioDadosProducaoDocentePorTipoXls(builder,proposta,docentes,TipoProducao.TECNICA);
			
			if (tiposRelatorios.contains((int)RelatorioPropostaProgramaXLS.RELATORIO_PRODUCAO_DOCENTE_RECENTE_ARTISTICA))
				carregaRelatorioDadosProducaoDocentePorTipoXls(builder,proposta,docentes,TipoProducao.ARTISTICA);
			
			if (tiposRelatorios.contains((int)RelatorioPropostaProgramaXLS.RELATORIO_ATUACAO_DOCENTE))
				carregaRelatorioDadosAtuacaoDocenteXls(builder, proposta, docentes);
			
			if (tiposRelatorios.contains((int)RelatorioPropostaProgramaXLS.RELATORIO_PRODUCOES_DOCENTE)) {
				Map<PropostaDocente, Map<SubtipoProducao, List<PropostaProducao>>> producoes = dao.findProducoesByProposta(proposta.getId(), getIdAutoCompleteISSN());
				Map<Long, List<String>> autores = dao.findPropostaProducaoDocenteAutorByPropostaPrograma(proposta.getId());
				Map<Long, Map<String, String>> detalhes = getDao(PropostaProducaoDao.class).recuperaDadosProducoes(proposta.getId());
				Map<Long, VeiculoPublicacaoAdapter> veiculos = FacadeFabricaDao.getFabricaQualis()
						.getVeiculoPublicacaoDao().findClassificacaoQualisProducoes(proposta.getAreaAvaliacao().getId(), proposta.getId(), getIdAutoCompleteISSN());
				List<PropostaCurso> propCursos = getDao(PropostaCursoDao.class).findByPropostaPrograma(proposta.getId());
				
				builder.addReport("Produções", new ProducaoDocenteRelatorioXLSBuilder(proposta, docentes, producoes, autores, detalhes, veiculos, propCursos));
			}
			
			xls = builder.finish();		
			
			return new AsyncResult<SucupiraTempFile>(xls);
			
		} else {
			throw new NegocioException("Não foi possível encontrar as informações dos docentes associados a proposta.");
		}
	}
	
	public long getIdAutoCompleteISSN() throws DAOException {
		return ParametroHelper.getInstance().getParametroLong(ParametrosGerais.ID_LISTA_ISSN);
	}
}
