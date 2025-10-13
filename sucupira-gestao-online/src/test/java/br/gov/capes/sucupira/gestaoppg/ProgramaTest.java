package br.gov.capes.sucupira.gestaoppg;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.teste.AbstractSucupiraTeste;
import br.gov.capes.arq.teste.NegocioExceptionMatcher;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.TipoAreaConhecimento;
import br.gov.capes.sucupira.coletaonline.dao.AreaConcentracaoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dao.LinhaPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaTipoRegimeLetivo;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoRegimeLetivo;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorAreaConcentracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorPrograma;
import br.gov.capes.sucupira.gestaoppg.validador.DadosCadastraisValidador;

public class ProgramaTest extends AbstractSucupiraTeste {

//	@InjectMocks
	private ProcessadorPrograma processadorPrograma;
	
	@InjectMocks
	private ProcessadorAreaConcentracaoPrograma processadorAreaConcentracao;
	
	@Mock
	private DadosCadastraisValidador validador;
	
	@Mock
	private AreaConcentracaoProgramaDao areaConcentracaoDao;
	
	@Mock
	private LinhaPesquisaDao linhaPesquisaDao;
	
	@Mock
	private ProgramaInstituicaoEnsinoDao programaIesDao;
	
	@Mock
	private CursoDao cursoDao;
	
	
	@Override
	public void inicializaProcessador() {
		
		validador = new DadosCadastraisValidador(areaConcentracaoDao, linhaPesquisaDao, programaIesDao, cursoDao);
		processadorAreaConcentracao = new ProcessadorAreaConcentracaoPrograma(areaConcentracaoDao, linhaPesquisaDao);
		processadorPrograma = new ProcessadorPrograma(processadorAreaConcentracao, validador);
		
		processadorAreaConcentracao.setLinhaPesquisaDao(linhaPesquisaDao);
		processadorPrograma.setProcessadorAreaConcentracao(processadorAreaConcentracao);
	}

	@Override
	public void inicializaDao() {
	}

	@Test
	public void cadastro_ProgramaNulo_excecao() throws DAOException, NegocioException{
		exception.expect(NegocioException.class);
		exception.expectMessage("O programa não foi preenchido.");

		processadorPrograma.cadastrar(null);
	}
	
	@Test
	public void cadastro_ProgramaNaoPreenchido_excecao() throws DAOException, NegocioException{
		exception.expect(NegocioException.class);
		exception.expectMessage("Dados obrigatórios do programa não foram preenchidos.");
		
		processadorPrograma.cadastrar(new Programa());
	}
	
	@Test
	public void cadastro_ProgramaSelecionadaGrandeAreaComoAreaBasica_excecao() throws DAOException, NegocioException{
		exception.expect(NegocioExceptionMatcher.hasCode("Não é permitido selecionar uma Grande área para a área Básica do Programa."));
		
		Programa p = getProgramaPreenchido();
		p.getAreaConhecimento().getTipoAreaConhecimento().setId(TipoAreaConhecimento.GRANDE_AREA);
		
		processadorPrograma.cadastrar(p);
	}
	
	@Test
	public void cadastro_ProgramaHistoricoTipoRegimeLetivoComAnoPosteriorAoAtual_excecao() throws DAOException, NegocioException{
		exception.expect(NegocioExceptionMatcher.hasCode("O ano de início do tipo de regime letivo deve ser anterior ou igual ao ano atual."));
		
		Programa p = getProgramaPreenchido();
		p.getHistoricoTipoRegimeLetivo().add(getProgramaTipoRegimeLetivo(2, CalendarUtil.getAnoAtual()+1, p, TipoRegimeLetivo.ANUAL));
		
		processadorPrograma.cadastrar(p);
	}
	
	@Test
	public void cadastro_ProgramaHistoricoTipoRegimeLetivoComAnosRepetidos_excecao() throws DAOException, NegocioException{
		exception.expect(NegocioExceptionMatcher.hasCode("Não é permitido que haja mais de um tipo de regime letivo com o mesmo ano de início."));
		
		Programa p = getProgramaPreenchido();
		p.getHistoricoTipoRegimeLetivo().add(getProgramaTipoRegimeLetivo(2, CalendarUtil.getAnoAtual(), p, TipoRegimeLetivo.ANUAL));
		p.getHistoricoTipoRegimeLetivo().add(getProgramaTipoRegimeLetivo(3, CalendarUtil.getAnoAtual(), p, TipoRegimeLetivo.ANUAL));
		
		processadorPrograma.cadastrar(p);
	}
	
	@Test
	public void cadastro_ProgramaAreaConcentracaoNomeNaoPreenchidos_excecao() throws DAOException, NegocioException{
		exception.expect(NegocioExceptionMatcher.hasCode("Existe uma ou mais áreas de concentração com o nome vazio."));
		
		Programa p = getProgramaPreenchido();
		AreaConcentracaoPrograma a = getAreaConcentracaoPrograma(1, p, CalendarUtil.criarData(1, 1, CalendarUtil.getAnoAtual()), null);
		a.setNome(null);
		
		p.getAreasConcentracaoPrograma().clear();
		p.getAreasConcentracaoPrograma().add(a);
		
		Mockito.doReturn(new HashMap<AreaConcentracaoPrograma,List<LinhaPesquisa>>())
			.when(linhaPesquisaDao).findByAreaConcentracao(new ArrayList<Long>());
		
		processadorPrograma.cadastrar(p);
	}
	
	@Test
	public void cadastro_ProgramaAreaConcentracaoDataInicioNaoPreenchidos_excecao() throws DAOException, NegocioException{
		exception.expect(NegocioExceptionMatcher.hasCode("Existe uma ou mais áreas de concentração com a data de início inválida ou vazia."));
		
		Programa p = getProgramaPreenchido();
		AreaConcentracaoPrograma a = getAreaConcentracaoPrograma(1, p, null, null);
		
		p.getAreasConcentracaoPrograma().clear();
		p.getAreasConcentracaoPrograma().add(a);
		
		Mockito.doReturn(new HashMap<AreaConcentracaoPrograma,List<LinhaPesquisa>>())
			.when(linhaPesquisaDao).findByAreaConcentracao(new ArrayList<Long>());
		
		processadorPrograma.cadastrar(p);
	}
	
	@Test
	public void cadastro_ProgramaAreaConcentracaoNaoVigenteAberta_excecao() throws DAOException, NegocioException{
		exception.expect(NegocioExceptionMatcher.hasCode("É necessário que haja pelo menos uma área de concentração com vigência em aberto."));
		
		Programa p = getProgramaPreenchido();
		p.getAreasConcentracaoPrograma().clear();
		p.getAreasConcentracaoPrograma().add(getAreaConcentracaoPrograma(1, p, CalendarUtil.criarData(1, 1, CalendarUtil.getAnoAtual()), 
				CalendarUtil.criarData(31, 12, CalendarUtil.getAnoAtual())));
		
		Mockito.doReturn(new HashMap<AreaConcentracaoPrograma,List<LinhaPesquisa>>())
			.when(linhaPesquisaDao).findByAreaConcentracao(new ArrayList<Long>());
		
		processadorPrograma.cadastrar(p);
	}
	
	@Test
	public void cadastro_ProgramaAreaConcentracaoDatasForaOrdemTemporal_excecao() throws DAOException, NegocioException{
		exception.expect(NegocioExceptionMatcher.hasCode("A data de início da área de concentração deve ser posterior ou igual a data de fim."));
		
		Programa p = getProgramaPreenchido();
		p.getAreasConcentracaoPrograma().add(getAreaConcentracaoPrograma(1, p, CalendarUtil.criarData(31, 12, CalendarUtil.getAnoAtual()), 
				CalendarUtil.criarData(1, 1, CalendarUtil.getAnoAtual())));
		
		Mockito.doReturn(new HashMap<AreaConcentracaoPrograma,List<LinhaPesquisa>>())
			.when(linhaPesquisaDao).findByAreaConcentracao(new ArrayList<Long>());
		
		processadorPrograma.cadastrar(p);
	}
	
	@Test
	public void cadastro_ProgramaAreaConcentracaoDataInclusaoPosteriorAtual_excecao() throws DAOException, NegocioException{
		exception.expect(NegocioExceptionMatcher.hasCode("A data de início da área de concentração deve ser anterior ou igual a data atual."));
		
		Programa p = getProgramaPreenchido();
		p.getAreasConcentracaoPrograma().add(getAreaConcentracaoPrograma(1, p, CalendarUtil.incrementarDias(1), 
				null));
		
		Mockito.doReturn(new HashMap<AreaConcentracaoPrograma,List<LinhaPesquisa>>())
			.when(linhaPesquisaDao).findByAreaConcentracao(new ArrayList<Long>());
		
		processadorPrograma.cadastrar(p);
	}
	
	@Test
	public void cadastro_ProgramaLinhaPesquisaForaVigenciaAreaConcentracao_excecao() throws DAOException, NegocioException{
		Programa p = getProgramaPreenchido();
		
		AreaConcentracaoPrograma area = getProgramaPreenchido().getAreasConcentracaoPrograma().iterator().next();
		
		LinhaPesquisa linha = new LinhaPesquisa();
		linha.setId(1);
		linha.setNome("LINHA DE PESQUISA");
		linha.setDhInicio(CalendarUtil.criarData(1, 1, 1999));
		List<LinhaPesquisa> lp = new ArrayList<>();
		lp.add(linha);
		
		Map<AreaConcentracaoPrograma,List<LinhaPesquisa>> resultado = new HashMap<AreaConcentracaoPrograma,List<LinhaPesquisa>>();
		resultado.put(area, lp);
		
		List<Long> idsArea = SucupiraUtil.getIdsObjetos(getProgramaPreenchido().getAreasConcentracaoPrograma());
		
		Mockito.doReturn(resultado).when(linhaPesquisaDao).findByAreaConcentracao(idsArea);
		
		exception.expect(NegocioExceptionMatcher.hasCode(
				String.format("A vigência da linha de pesquisa %s (%s a %s) deve está contida na vigência da área de concentração %s (%s a %s).", 
				linha.getNome(),
				StringUtil.formataData(linha.getDhInicio(), "-"),
				StringUtil.formataData(linha.getDhFim(), "-"),
				area.getNome(), 
				StringUtil.formataData(area.getDataInclusao(), "-"), 
				StringUtil.formataData(area.getDataExclusao(), "-"))));
		
		processadorPrograma.cadastrar(p);
	}
	
	private Programa getProgramaPreenchido(){
		Programa p = getPrograma(1);
		
		p.setAreaConhecimento(getAreaConhecimento(1, TipoAreaConhecimento.AREA));
		
		p.setHistoricoTipoRegimeLetivo(new HashSet<ProgramaTipoRegimeLetivo>());
		p.getHistoricoTipoRegimeLetivo().add(getProgramaTipoRegimeLetivo(1,2000,p,TipoRegimeLetivo.SEMESTRAL));
		
		p.setAreasConcentracaoPrograma(new ArrayList<AreaConcentracaoPrograma>());
		p.getAreasConcentracaoPrograma().add(getAreaConcentracaoPrograma(1,p,CalendarUtil.criarData("01/01/2000"),null));
		
		return p;
	}
	
	private Programa getPrograma(long id){
		Programa p = new Programa();
		p.setId(id);
		p.setCodigo("999999999P9");
		p.setCodigoSNPG("999999999P9");
		p.setNome("Nome do Programa".toUpperCase());
		p.setNomeIngles("ENGLISH NAME");
		p.setDataCadastro(CalendarUtil.criarData(1, 1, 1990));
		p.setModalidade(new ProgramaModalidade(ProgramaModalidade.ACADEMICO));
		
		p.setSituacaoPrograma(new SituacaoPrograma());
		p.getSituacaoPrograma().setId(1);
		
		return p;
	}

	private AreaConhecimento getAreaConhecimento(long id, long tipo){
		AreaConhecimento a = new AreaConhecimento(id);
		a.setTipoAreaConhecimento(new TipoAreaConhecimento());
		a.getTipoAreaConhecimento().setId(tipo);
		
		return a;
	}
	
	private ProgramaTipoRegimeLetivo getProgramaTipoRegimeLetivo(long id, int ano, Programa p, long tipoRegime) {
		ProgramaTipoRegimeLetivo regime = new ProgramaTipoRegimeLetivo();
		regime.setId(id);
		regime.setAnoInicio(ano);
		regime.setPrograma(p);
		regime.setTipoRegimeLetivo(new TipoRegimeLetivo());
		regime.getTipoRegimeLetivo().setId(tipoRegime);
		return regime;
	}
	
	private AreaConcentracaoPrograma getAreaConcentracaoPrograma(long id, Programa p, Date dataInicio, Date dataFim){
		AreaConcentracaoPrograma a = new AreaConcentracaoPrograma(id);
		a.setNome("Área de Concentração".toUpperCase());
		a.setPrograma(p);
		a.setDataInclusao(dataInicio);
		a.setDataExclusao(dataFim);
		
		return a;
	}
}
