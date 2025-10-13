package br.gov.capes.sucupira.coletaonline.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dao.TituloPessoaFisicaDao;
import br.gov.capes.corporativo.dao.VinculoEmpregoDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.coletaonline.dao.ConsultaGeralDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteAfastamentoDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteRelacionamentoCategoriaDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteTurmaDao;
import br.gov.capes.sucupira.coletaonline.dao.OrientacaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.QuantitativoDocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoOrientadorDao;
import br.gov.capes.sucupira.coletaonline.dao.TurmaDao;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteRelacionamentoCategoria;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.QuantitativoDocente;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoOrientador;
import br.gov.capes.sucupira.coletaonline.dominio.ValorItemFormularioProducao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;

/**
 * Managedbean que controla a consolidação do docente
 * 
 * @author Thiago Adelino
 *
 */
@Named
@SessionScoped
public class RelConsolidacaoDocenteMBean extends ProgramaIesMBean<Docente>{

	/**
	 * Strings que represetam os caminhos para as páginas de geração do relatório, e do relatório
	 */
	private static final String FORM_CONSULTA = "/coleta_online/relConsolidacaoDocente/formRelConsolidacaoDocente";
	private static final String CONSULTA = "/coleta_online/relConsolidacaoDocente/relConsolidacaoDocente";
	private static final String RELATORIO_DADOS_DOCENTE = "/coleta_online/relConsolidacaoDocente/relatorioDocente";
	
	private Docente docente;
	private HashMap<Long, List<ValorItemFormularioProducao>> mapProducaoValores;
	private HashMap<Long, String> mapTipoParticipacaoTrabalho; 
	
	/**
	 * Booleans associados ao checkbox
	 */
	private boolean filtroDocente;
	private boolean filtroCategoriaDocente;
	private boolean filtroAtividade;
	
	/**
	 * Atividades que podem ser selecionadas para a exibição no relatório
	 */
	private boolean atividadeOrientacao;
	private boolean atividadeProducao;
	private boolean atividadeAtuacaoAcademica;
	
	/**
	 * Filtros da consulta
	 */
	private String nomeDocente;
	private CategoriaDocente categoriaDocente;
	
	/** Utilizado como parâmetro para geração de relatório de consolidação de docente  */
	private Long anoReferencia;
	

	/** Representa a categoria de Docentes */
	private Collection<DocenteRelacionamentoCategoria> docentesRelCategoria;
	
	/** HasMap com o resultado da consulta referente aos Docentes */
	private LinkedHashMap<Long, ArrayList<DocenteRelacionamentoCategoria>> resultadoConsulta;
	
	/** Mapa com o nome das Intituições de Ensino */
	private Map<Long, String> mapIdNomeIes;
	
	/** Mapa com o quantitativo de Docentes */
	private Map<Long, QuantitativoDocente> mapDocenteQuantitativo;
	
	/** Mapa com a quantidade de turmas */
	private Map<Long, Integer> quantidadeTurmas;
	
	/** Mapa com a quantidade de projetos de pesquisa */
	private Map<Long, Integer> quantidadeProjetosPesquisa;
	
	/** Mapa com a quantidade de produções bibliográficas */
	private Map<Long, Integer> quantidadeProducoesBibliografica;
	
	/** Mapa com a quantidade de produções técnicas */
	private Map<Long, Integer> quantidadeProducoesTecnica;
	
	/** Mapa com a quantidade de produções artísticas */
	private Map<Long, Integer> quantidadeProducoesArtistica;
	
	/** Indica o tipo de Relatório que será gerado (HTML, PDF, XLS) */
	private String tipoExibicaoRelatorio;
	
	/**
	 * Método que realiza a inicialização dos dados para a utilização do caso de uso
	 */
	private void limparDados() {
		filtroAtividade = false;
		filtroCategoriaDocente = false;
		filtroDocente = false;
		
		atividadeOrientacao = false;
		atividadeProducao = false;
		atividadeAtuacaoAcademica = false;
		
		nomeDocente = "";
		categoriaDocente = new CategoriaDocente();
		docente = new Docente();
		anoReferencia = getAnoAtual().longValue();
		tipoExibicaoRelatorio = "html";
	}
	
	
	
	/**
	 * Realiza o redirecionamento para a página de relatório de Docente
	 * 
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 * @throws SQLException 
	 * @throws IOException 
	 * @returno
	 */
	public String entrarRelatorioDocente() throws DAOException, ConfiguracaoAmbienteException, IOException, SQLException{		
		limparDados();
		return gerarRelatorio();
	}
	
	public String entrarFormRelatorioDocente() throws DAOException, ConfiguracaoAmbienteException{		
		limparDados();
		
		return  redirect(FORM_CONSULTA);
	}
	
	/**
	 * Usado para exebir os docentes de um programa em um combo
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getAllDocentesPrograma() throws Exception{
		if( anoReferencia == null || anoReferencia <= 0 ){ 
			limparDados();	
			return null;
		}
		return toSelectItens(getDao(DocenteDao.class).findByPessoaProgramaAno(0, getProgramaIesAtual().getPrograma().getId(),anoReferencia.intValue()), "id", "pessoa.nmPessoa");
	}
	
	
	/**
	 * Método que realiza a validação dos campos para a consulta
	 */
	private void validarCamposConsulta(){
		
		if( anoReferencia == null || anoReferencia <= 0 ) {
			addMensagemErro("Ano Referência: Campo obrigatório não informado.");
		}
		
		if(filtroDocente){
			if(isEmpty(nomeDocente))
				addMensagemErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Docente");
		}else{
			nomeDocente = "";
		}
		
		if(filtroCategoriaDocente){
			if(isEmpty(categoriaDocente))
				addMensagemErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Categoria do Docente");
		}else{
			categoriaDocente = new CategoriaDocente();
		}
		
		if(filtroAtividade){
			if(!atividadeAtuacaoAcademica && !atividadeOrientacao && !atividadeProducao)
				addMensagemErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Atividades");
		}else{
			atividadeAtuacaoAcademica = false;
			atividadeOrientacao = false;
			atividadeProducao = false;
		}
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
				
		//Se selecionou docente no form, deve gerar outro relatório diferente.
		if( ! ValidatorUtil.isEmpty(docente) && tipoExibicaoRelatorio.equals("html") ) {			
			return realizarConsultaDocenteEspecifico();
		}
		
		realizarConsulta();
		
		if(isEmpty(resultadoConsulta)){
			addMensagemAviso("Não foi possível gerar o relatório com os dados informados.");
			return null;
		}
		
		if(tipoExibicaoRelatorio.equals("xls"))
			return gerarXLS();
		
		return CONSULTA;
	}
	
	/**
	 * Responsável por gerar o relatório em xls
	 * 
	 * @return
	 * @throws IOException
	 * @throws DAOException 
	 */
	private String gerarXLS() throws IOException, DAOException {
		
		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[]{" "});
		
		Date dataAtual = CalendarUtil.descartarHoras(new Date());
		
		linhas.add(new String[]{"", "Sucupira, Consolidação Docentes, " + StringUtil.formataData(dataAtual), "", "Orientações", "", 
								"", "Produções", "", 
								"", ""
								});
		
		linhas.add(new String[]{"", "", "Mestrado Acadêmico", "Mestrado Profissional", "Doutorado", "Doutorado Profissional",
				"Bibliográficas", "Técnicas", "Artísticas", 
				"Turmas Ministradas", "Projetos de  Pesquisa"
				});
		
		if(ValidatorUtil.isNotEmpty(docente)){
			docente = getGenericDao().findByPrimaryKey(Docente.class, docente.getId());
			docente.setCategorias(getDao(DocenteRelacionamentoCategoriaDao.class).findByDocenteAno(docente.getId(), 0, false));
			
			docentesRelCategoria = new ArrayList<DocenteRelacionamentoCategoria>();
			
			if(ValidatorUtil.isNotEmpty(docente.getCategorias())){
				DocenteRelacionamentoCategoria drc = new DocenteRelacionamentoCategoria();
				drc.setDocente(docente);
				drc.setCategoriaDocente(docente.getCategorias().get(0).getCategoriaDocente());
				docentesRelCategoria.add(drc);
			}
		}
		
		for(DocenteRelacionamentoCategoria drc : docentesRelCategoria){
			Docente docenteAtual = drc.getDocente();
			QuantitativoDocente quant = mapDocenteQuantitativo.get(docenteAtual.getId());
			
			if (quant == null){
				quant = new QuantitativoDocente();
			}
			
			String mestradoAcademico = String.valueOf(quant.getQtOrientandoMestrado());
			String mestradoProfissional = String.valueOf(quant.getQtOrientandoMestradoProf());
			String doutorado = String.valueOf(quant.getQtOrientandoDoutorado());
			String doutoradoProfissional = String.valueOf(quant.getQtOrientandoDoutoradoProf());
			String prodBibliograficas =  String.valueOf(quantidadeProducoesBibliografica.get(docenteAtual.getRelacionamentoPessoa().getId()));
			String prodTecnica = String.valueOf(quantidadeProducoesTecnica.get(docenteAtual.getRelacionamentoPessoa().getId()));
			String prodArtistica = String.valueOf(quantidadeProducoesArtistica.get(docenteAtual.getRelacionamentoPessoa().getId()));
			String quantTurmas = String.valueOf(quantidadeTurmas.get(docenteAtual.getRelacionamentoPessoa().getId()));
			String quantProjetoPesquisa = String.valueOf(quantidadeProjetosPesquisa.get(docenteAtual.getId()));
			
			if (prodBibliograficas == null || prodBibliograficas.equals("null"))
				prodBibliograficas = "0";
			if (prodTecnica == null || prodTecnica.equals("null"))
				prodTecnica = "0";
			if (prodArtistica == null || prodArtistica.equals("null"))
				prodArtistica = "0";
			if (quantTurmas == null || quantTurmas.equals("null"))
				quantTurmas = "0";
			if (quantProjetoPesquisa == null || quantProjetoPesquisa.equals("null"))
				quantProjetoPesquisa = "0";
			
			linhas.add(new String[]{"", 
									"Docente: " + docenteAtual.getNome(), 
									mestradoAcademico, 
									mestradoProfissional, 
									doutorado,
									doutoradoProfissional,
									prodBibliograficas, 
									prodTecnica, 
									prodArtistica, 
									quantTurmas, 
									quantProjetoPesquisa});
		}
		
		return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
	}
	
	/**
	 * Indica a realização de consulta de um Docente em específico
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 * @throws IOException
	 * @throws SQLException
	 */
	private String realizarConsultaDocenteEspecifico() throws DAOException, ConfiguracaoAmbienteException, IOException, SQLException {
		
		int anoConsiderado = anoReferencia != null ? anoReferencia.intValue() : 0;
		
		docente = getGenericDao().findByPrimaryKey(Docente.class, docente.getId());
		
		if(isEmpty(docente)){
			addMensagemAviso("Não foi possível gerar o relatório com os dados informados.");
			return null;
		}
		
		docente.getProgramaInstituicaoEnsino().getPrograma().setSelecionado(getDao(ProgramaDao.class).isProgramaEmAssociacao(docente.getProgramaInstituicaoEnsino().getPrograma().getId()));
			
		docente.setPessoaFisica(new PessoaFisica());
		
		docente.setCategorias(getDao(DocenteRelacionamentoCategoriaDao.class).findByDocenteAno(docente.getId(), anoConsiderado, true));
		
		CorreioEletronico email = getDao(CorreioEletronicoDao.class).findProjetadoByPessoa(docente.getPessoa().getId());
		docente.getPessoaFisica().setEmail(email == null ? "" : email.getDsCorreioEletronico());
		
		docente.getPessoa().setIdentificadoresRegistrados(getDao(IdentificadorRegistradoDao.class).findAllIdentificadores(docente.getPessoa().getId()));
		
		docente.getPessoaFisica().setAbreviatura(getDao(NomeAbntDao.class).findProjetadoByPessoaFisica(docente.getPessoa().getId(), true));
		
		docente.setAfastamentos(getDao(DocenteAfastamentoDao.class).findProjetadoByDocente(docente.getId()));
		
		docente.getPessoaFisica().setTituloPessoaFisica(getDao(TituloPessoaFisicaDao.class).findProjetadoTituloMaisRecenteByPessoa(docente.getPessoa().getId()));
			
		docente.setVinculoAtual(getDao(VinculoEmpregoDao.class).findByRelPessoaPrograma(docente.getRelacionamentoPessoa().getId(),
																						docente.getProgramaInstituicaoEnsino().getPrograma().getId()));
		
		docente.setOrientacoes(getDao(OrientacaoDao.class).findByProgramaDocenteAno(docente.getProgramaInstituicaoEnsino().getPrograma().getId(), 
																					docente.getId(), 
																					anoReferencia.intValue(),null));
		
		docente.setDocentesTurma(getDao(DocenteTurmaDao.class).findDocenteTurmaProjetadoByDocente(0,	docente.getRelacionamentoPessoa().getId(),
																									docente.getProgramaInstituicaoEnsino().getPrograma().getId(),
																									anoReferencia.intValue()));
		
		docente.setProjetos(getDao(ProjetoPesquisaDao.class).findByCategoriaPrograma(anoReferencia.intValue(), 0, docente.getId(), 0, 0,0));
		
		docente.setProducoes(getDao(ProducaoDao.class).findProjetadoByProgramaIes(	docente.getProgramaInstituicaoEnsino().getPrograma().getId(), 
																					0, 
																					anoReferencia.intValue(),
																					docente.getRelacionamentoPessoa().getId(), 
																					null));
		
		if( ! ValidatorUtil.isEmpty(docente.getProducoes())) 
			mapProducaoValores = getDao(ProducaoDao.class).findValoresItensByProducoes((List<Producao>)docente.getProducoes());
		
		docente.setTrabalhosConclusao(getDao(TrabalhoConclusaoDao.class).findByMembroBanca(	docente.getRelacionamentoPessoa().getId(), 
																							docente.getProgramaInstituicaoEnsino().getPrograma().getId(),
																							anoReferencia.intValue()));
		
		mapTipoParticipacaoTrabalho = new HashMap<Long, String>();
		for (TrabalhoConclusao tc: docente.getTrabalhosConclusao()){
			mapTipoParticipacaoTrabalho.put(tc.getId(), "Membro de Banca");
		}
		
		List<TrabalhoConclusaoOrientador> trabalhosComoOrientador = getDao(TrabalhoConclusaoOrientadorDao.class).findByidRelacionamentoOrientadorPrograma(docente.getRelacionamentoPessoa().getId(),
				docente.getProgramaInstituicaoEnsino().getPrograma().getId(), anoReferencia.intValue(),0);
		
		for (TrabalhoConclusaoOrientador tco : trabalhosComoOrientador){
			AutorProducao autor = new AutorProducao();
			autor.getPessoa().setNmPessoa(tco.getOrientacao().getDiscente().getPessoa().getNmPessoa());
			tco.getTrabalhoConclusao().setAutorSelecionado(autor);
			
			if(!docente.getTrabalhosConclusao().contains(tco.getTrabalhoConclusao()))
				docente.getTrabalhosConclusao().add(tco.getTrabalhoConclusao());
			
			mapTipoParticipacaoTrabalho.put(tco.getTrabalhoConclusao().getId(), "Orientador");
		}
		
		return RELATORIO_DADOS_DOCENTE;
	}
	
	/**
	 * Método responsável pela realização da consulta
	 * 
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 * @throws SQLException 
	 * @throws IOException 
	 */
	private void realizarConsulta() throws DAOException, ConfiguracaoAmbienteException, IOException, SQLException {
		
		resultadoConsulta = getDao(DocenteRelacionamentoCategoriaDao.class).findByProgramaCategoria(getProgramaIesAtual().getPrograma().getId(), 0, 
																									anoReferencia.intValue());		 

		docentesRelCategoria = new ArrayList<DocenteRelacionamentoCategoria>();
		
		if(!resultadoConsulta.isEmpty()){
			
			mapIdNomeIes = getDao(ConsultaGeralDao.class).preencherNomesIes(resultadoConsulta.keySet());
			
			for(Long idIes : resultadoConsulta.keySet()){
				docentesRelCategoria.addAll(resultadoConsulta.get(idIes));
			}			
			
			List<Long> idsRelacionamentoDocente = SucupiraUtil.getPropertyValueFromList(docentesRelCategoria, "docente.relacionamentoPessoa.id");
			List<Long> idsDocente = SucupiraUtil.getPropertyValueFromList(docentesRelCategoria, "docente.id");
			
			mapDocenteQuantitativo = getDao(QuantitativoDocenteDao.class).findOrientacoesByDocentesAno(	idsDocente, 
																										anoReferencia.intValue());
			
			//Turmas Ministradas			
			quantidadeTurmas = getDao(TurmaDao.class).findQuantitativoTurma(getProgramaIesAtual().getPrograma().getId(),
																			0, 
																			idsRelacionamentoDocente,																			
																			anoReferencia.intValue());
			
			
			//Projetos de Pesquisa			
			quantidadeProjetosPesquisa = getDao(ProjetoPesquisaDao.class).findQuantitativoProjetoDocente(	anoReferencia.intValue(),
																											getProgramaIesAtual().getPrograma().getId(),
																											idsDocente,
																											null);
				
			quantidadeProducoesBibliografica = getDao(ProducaoDao.class).findQuantitativoProducoesByAutorProgramaIesTipo(	idsRelacionamentoDocente, 
																															getProgramaIesAtual().getPrograma().getId(),
																															0,
																															TipoProducao.BIBLIOGRAFICA,																				
																															anoReferencia);
		 
			quantidadeProducoesTecnica = getDao(ProducaoDao.class).findQuantitativoProducoesByAutorProgramaIesTipo(	idsRelacionamentoDocente, 
																													getProgramaIesAtual().getPrograma().getId(),
																													0,
																													TipoProducao.TECNICA,																					
																													anoReferencia);
			
			quantidadeProducoesArtistica = getDao(ProducaoDao.class).findQuantitativoProducoesByAutorProgramaIesTipo(	idsRelacionamentoDocente, 
																														getProgramaIesAtual().getPrograma().getId(),
																														0,
																														TipoProducao.ARTISTICA,																					
																														anoReferencia);
			
		}
	}
	
	public boolean isFiltroDocente() {
		return filtroDocente;
	}

	public void setFiltroDocente(boolean filtroDocente) {
		this.filtroDocente = filtroDocente;
	}

	public boolean isFiltroCategoriaDocente() {
		return filtroCategoriaDocente;
	}

	public void setFiltroCategoriaDocente(boolean filtroCategoriaDocente) {
		this.filtroCategoriaDocente = filtroCategoriaDocente;
	}

	public boolean isFiltroAtividade() {
		return filtroAtividade;
	}

	public void setFiltroAtividade(boolean filtroAtividade) {
		this.filtroAtividade = filtroAtividade;
	}

	public boolean isAtividadeOrientacao() {
		return atividadeOrientacao;
	}

	public void setAtividadeOrientacao(boolean atividadeOrientacao) {
		this.atividadeOrientacao = atividadeOrientacao;
	}

	public boolean isAtividadeProducao() {
		return atividadeProducao;
	}

	public void setAtividadeProducao(boolean atividadeProducao) {
		this.atividadeProducao = atividadeProducao;
	}

	public boolean isAtividadeAtuacaoAcademica() {
		return atividadeAtuacaoAcademica;
	}

	public void setAtividadeAtuacaoAcademica(boolean atividadeAtuacaoAcademica) {
		this.atividadeAtuacaoAcademica = atividadeAtuacaoAcademica;
	}

	public String getNomeDocente() {
		return nomeDocente;
	}

	public void setNomeDocente(String nomeDocente) {
		this.nomeDocente = nomeDocente;
	}

	public CategoriaDocente getCategoriaDocente() {
		return categoriaDocente;
	}

	public void setCategoriaDocente(CategoriaDocente categoriaDocente) {
		this.categoriaDocente = categoriaDocente;
	}

	public Map<Long, Integer> getQuantidadeTurmas() {
		return quantidadeTurmas;
	}

	public void setQuantidadeTurmas(Map<Long, Integer> quantidadeTurmas) {
		this.quantidadeTurmas = quantidadeTurmas;
	}

	public Map<Long, Integer> getQuantidadeProjetosPesquisa() {
		return quantidadeProjetosPesquisa;
	}
	
	public Collection<DocenteRelacionamentoCategoria> getDocentesRelCategoria() {
		return docentesRelCategoria;
	}

	public void setDocentesRelCategoria(
			Collection<DocenteRelacionamentoCategoria> docentesRelCategoria) {
		this.docentesRelCategoria = docentesRelCategoria;
	}

	public Map<Long, Integer> getQuantidadeProducoesBibliografica() {
		return quantidadeProducoesBibliografica;
	}

	public void setQuantidadeProducoesBibliografica(
			Map<Long, Integer> quantidadeProducoesBibliografica) {
		this.quantidadeProducoesBibliografica = quantidadeProducoesBibliografica;
	}

	public Map<Long, Integer> getQuantidadeProducoesTecnica() {
		return quantidadeProducoesTecnica;
	}

	public void setQuantidadeProducoesTecnica(
			Map<Long, Integer> quantidadeProducoesTecnica) {
		this.quantidadeProducoesTecnica = quantidadeProducoesTecnica;
	}

	public Map<Long, Integer> getQuantidadeProducoesArtistica() {
		return quantidadeProducoesArtistica;
	}

	public void setQuantidadeProducoesArtistica(
			Map<Long, Integer> quantidadeProducoesArtistica) {
		this.quantidadeProducoesArtistica = quantidadeProducoesArtistica;
	}

	public LinkedHashMap<Long, ArrayList<DocenteRelacionamentoCategoria>> getResultadoConsulta() {
		return resultadoConsulta;
	}

	public void setResultadoConsulta(
			LinkedHashMap<Long, ArrayList<DocenteRelacionamentoCategoria>> resultadoConsulta) {
		this.resultadoConsulta = resultadoConsulta;
	}

	public Map<Long, String> getMapIdNomeIes() {
		return mapIdNomeIes;
	}

	public void setMapIdNomeIes(Map<Long, String> mapIdNomeIes) {
		this.mapIdNomeIes = mapIdNomeIes;
	}

	public Map<Long, QuantitativoDocente> getMapDocenteQuantitativo() {
		return mapDocenteQuantitativo;
	}

	public void setMapDocenteQuantitativo(
			Map<Long, QuantitativoDocente> mapDocenteQuantitativo) {
		this.mapDocenteQuantitativo = mapDocenteQuantitativo;
	}

	public void setQuantidadeProjetosPesquisa(
			Map<Long, Integer> quantidadeProjetosPesquisa) {
		this.quantidadeProjetosPesquisa = quantidadeProjetosPesquisa;
	}

	public Docente getDocente() {
		return docente;
	}

	public void setDocente(Docente docente) {
		this.docente = docente;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

	public Long getAnoReferencia() {
		return anoReferencia;
	}

	public void setAnoReferencia(Long anoReferencia) {
		this.anoReferencia = anoReferencia;
	}

	public HashMap<Long, List<ValorItemFormularioProducao>> getMapProducaoValores() {
		return mapProducaoValores;
	}

	public void setMapProducaoValores(
			HashMap<Long, List<ValorItemFormularioProducao>> mapProducaoValores) {
		this.mapProducaoValores = mapProducaoValores;
	}

	public HashMap<Long, String> getMapTipoParticipacaoTrabalho() {
		return mapTipoParticipacaoTrabalho;
	}

	public void setMapTipoParticipacaoTrabalho(
			HashMap<Long, String> mapTipoParticipacaoTrabalho) {
		this.mapTipoParticipacaoTrabalho = mapTipoParticipacaoTrabalho;
	}
	
}