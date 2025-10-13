package br.gov.capes.sucupira.coletaonline;

import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.junit.Test;
import org.mockito.Mock;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.teste.AbstractSucupiraTeste;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.sucupira.coletaonline.dao.LinhaPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorLinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.validador.LinhaPesquisaValidador;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

public class LinhaPesquisaTest extends AbstractSucupiraTeste{
	
	@Mock
	private ProducaoDao daoProd;
	
	@Mock
	private Producao producao;
	
//	@InjectMocks
	ProcessadorLinhaPesquisa processadorLinhaPesquisa;
	
	@Mock 
	private TrabalhoConclusaoDao daoTrabConcl;
	
	@Mock
	LinhaPesquisaDao linhaPesquisaDao;
	
	@Mock 
	ProjetoPesquisaDao projetoPesquisaDao;
	
	@Mock 
	ProjetoPesquisa projetoPesquisa;
	
	@Mock 
	private LinhaPesquisaValidador validador;
	
	@Override
	public void inicializaProcessador() {
		
		validador = new LinhaPesquisaValidador(projetoPesquisaDao, daoTrabConcl, daoProd, linhaPesquisaDao);
		
		processadorLinhaPesquisa = new ProcessadorLinhaPesquisa(validador);
	}
	
	@Override
	public void inicializaDao() {
		
	}

	private LinhaPesquisa getLinhaPreenchida() {
		
		LinhaPesquisa linhaPesquisa = new LinhaPesquisa();
    	linhaPesquisa.setNome("Linha");
    	linhaPesquisa.setId(16);
    	linhaPesquisa.setDescricao("Descrição");
    	linhaPesquisa.setDsUsuarioUltimaAlteracao("Rubens");
    	
    	Date dtAlteracao= CalendarUtil.criarData(10, 2, 2018);
    	linhaPesquisa.setDhUltimaAlteracao(dtAlteracao);
    	
    	Date dtInicio= CalendarUtil.criarData(10, 8, 2018);
    	linhaPesquisa.setDhInicio(dtInicio);
    	
    	Date dtFim = CalendarUtil.criarData(10, 10, 2018);
    	linhaPesquisa.setDhFim(dtFim);
    	
    	AreaConcentracaoPrograma area = new AreaConcentracaoPrograma();
    	Date dtInicioArea= CalendarUtil.criarData(1, 2, 2018);
    	area.setDataInclusao(dtInicioArea);
    	Date dtFimArea = CalendarUtil.criarData(10, 3, 2018);
    	area.setDataExclusao(dtFimArea);
    	area.setId(21);
    	area.setNome("Area");
    	linhaPesquisa.setAreaConcentracaoPrograma(area);	
    	
    	Programa programa = new Programa();    	
    	programa.setNome("Program");
    	programa.setId(52);
    	linhaPesquisa.setPrograma(programa);
    	
		return linhaPesquisa;
    	
	}
	
	@Test
	public void testCadastrarLinhaSemPrograma() throws NegocioException, DAOException  {		
		
		LinhaPesquisa linhaPesquisa = getLinhaPreenchida();
		
		linhaPesquisa.setPrograma(null);
		
		lancaNegocioException("Nenhum programa foi informado para a linha de pesquisa.");
		
		processadorLinhaPesquisa.cadastrar(linhaPesquisa);

	}
	
	@Test
	public void testCadastrarLinhaSemNome() throws NegocioException, DAOException  {		
		
		LinhaPesquisa linhaPesquisa = getLinhaPreenchida();
		
		linhaPesquisa.setNome(null);
		
		lancaNegocioException("Nome não preenchido.");
		
		processadorLinhaPesquisa.cadastrar(linhaPesquisa);

	}
	
	@Test
	public void testPeriodoConcomitante() throws NegocioException, DAOException  {		
		
		LinhaPesquisa linhaPesquisa = getLinhaPreenchida();
		
		Date dtInicio= CalendarUtil.criarData(10, 4, 2018);
		Date dtFim= CalendarUtil.criarData(11, 4, 2018);
		
		linhaPesquisa.setDhInicio(dtInicio);
		linhaPesquisa.setDhFim(dtFim);
		linhaPesquisa.setNome("Area");
		linhaPesquisa.setId(23);

    	AreaConcentracaoPrograma area = new AreaConcentracaoPrograma();
    	Date dtInicioArea= CalendarUtil.criarData(1, 2, 2018);
    	area.setDataInclusao(dtInicioArea);
    	Date dtFimArea = CalendarUtil.criarData(1, 3, 2018);
    	area.setDataExclusao(dtFimArea);
    	area.setId(20);
    	area.setNome("Area");
    	
    	linhaPesquisa.setAreaConcentracaoPrograma(area);	
    	
    	LinhaPesquisa l1 = new LinhaPesquisa();
    	l1.setNome("L1");
    	l1.setDhInicio(dtInicio);
    	l1.setDhFim(dtFim);
    	l1.setId(21);
    	l1.setAreaConcentracaoPrograma(area);
    	
    	List<LinhaPesquisa> linhasFromBD = new ArrayList<LinhaPesquisa>();
    	linhasFromBD.add(l1);
    
    	when(linhaPesquisaDao.findByNomeExato(linhaPesquisa.getNome().toUpperCase().trim(), linhaPesquisa.getPrograma().getId()))
		.thenReturn(linhasFromBD);	
    	
    	when(daoProd.findByPrimaryKey(linhaPesquisa.getAreaConcentracaoPrograma())).thenReturn(area);
    	
		lancaNegocioException("Já existe uma linha de pesquisa com o mesmo nome e período de vigência concomitante.");
		
		processadorLinhaPesquisa.cadastrar(linhaPesquisa);
		

	}
	
	@Test
	public void testPeriodoConcomitante2() throws NegocioException, DAOException  {
		
		
		LinhaPesquisa linhaPesquisa = getLinhaPreenchida();
    	
    	AreaConcentracaoPrograma area = new AreaConcentracaoPrograma();
    	
    	Date dtInicioArea= CalendarUtil.criarData(10, 1, 2018);
    	Date dtFimArea = CalendarUtil.criarData(10, 3, 2018);
    	
    	area.setDataInclusao(dtInicioArea);
    	area.setDataExclusao(dtFimArea);
    	area.setId(21);
    	area.setNome("Area");
    	
    	linhaPesquisa.setAreaConcentracaoPrograma(area);
    	
    	Date dtInicio= CalendarUtil.criarData(10, 4, 2018);
    	Date dtFim = CalendarUtil.criarData(10, 6, 2018);
		
    	LinhaPesquisa l1 = new LinhaPesquisa();
    	l1.setNome("L1");
    	l1.setDhInicio(dtInicio);
    	l1.setDhFim(dtFim);
    	l1.setId(21);
    	l1.setAreaConcentracaoPrograma(area);
    	
    	List<LinhaPesquisa> linhasFromBD = new ArrayList<LinhaPesquisa>();
    	linhasFromBD.add(l1);

    	Date dt1 =CalendarUtil.criarData(11, 1, 2018);
		Date dt2= CalendarUtil.criarData(12, 1, 2018);
		linhaPesquisa.setDhInicio(dt1);
		linhaPesquisa.setDhFim(dt2);
    	
    
    	when(linhaPesquisaDao.findByNomeExato(linhaPesquisa.getNome().toUpperCase().trim(), linhaPesquisa.getPrograma().getId()))
		.thenReturn(linhasFromBD);	
    	
    	when(daoProd.findByPrimaryKey(linhaPesquisa.getAreaConcentracaoPrograma())).thenReturn(area);
    	
		lancaNegocioException("Já existe uma linha de pesquisa com o mesmo nome e área de concentração.");
		
		processadorLinhaPesquisa.cadastrar(linhaPesquisa);
		
    	}
	
	@Test
	public void testPeriodoConcomitante3() throws NegocioException, DAOException  {
		
		LinhaPesquisa linhaPesquisa = getLinhaPreenchida();
    	
    	AreaConcentracaoPrograma area = new AreaConcentracaoPrograma();
    	
    	Date dtInicioArea= CalendarUtil.criarData(10, 1, 2018);
    	Date dtFimArea = CalendarUtil.criarData(10, 3, 2018);
    	
    	area.setDataInclusao(dtInicioArea);
    	area.setDataExclusao(dtFimArea);
    	area.setId(21);
    	area.setNome("Area");
    	
    	linhaPesquisa.setAreaConcentracaoPrograma(area);
    	
    	List<LinhaPesquisa> linhasFromBD = new ArrayList<LinhaPesquisa>();
    	linhasFromBD.add(linhaPesquisa);
   	
    	when(linhaPesquisaDao.findByNomeExato(linhaPesquisa.getNome().toUpperCase().trim(), linhaPesquisa.getPrograma().getId()))
		.thenReturn(linhasFromBD);	
    	
    	when(daoProd.findByPrimaryKey(linhaPesquisa.getAreaConcentracaoPrograma())).thenReturn(area);
    	
		lancaNegocioException("A data de início da linha de pesquisa não deve ser anterior à data de início da área de concentração.");
		
		processadorLinhaPesquisa.cadastrar(linhaPesquisa);
		
    	}
	@Test
	public void testeRemoverAssociadoProjetoPesquisa() throws NegocioException, DAOException {	
		
		LinhaPesquisa linhaPesquisa = getLinhaPreenchida();
		
		List<ProjetoPesquisa> lista  = new ArrayList<ProjetoPesquisa>();
		
		ProjetoPesquisa pp = new ProjetoPesquisa();
		pp.setId(416546545);
		lista.add(pp);		
		
		
		
		List<Producao> lt = new ArrayList<Producao>();
		Producao p = new Producao();
		p.setId(48);
		lt.add(p);
		
		when(projetoPesquisaDao.findByLinhaArea(0, linhaPesquisa.getId(), 0, linhaPesquisa.getPrograma().getId()))
		.thenReturn(lista);		
		
		lancaNegocioException(String.format(MensagensArquitetura.POSSUI_REFERENCIAS, "Linha de Pesquisa"));		

		processadorLinhaPesquisa.remover(linhaPesquisa);

	}
	
	@Test
	public void testeRemoverTrabalhoConclusão() throws NegocioException, DAOException {	
		
		LinhaPesquisa linhaPesquisa = getLinhaPreenchida();
	
		List<TrabalhoConclusao> lista1 = new ArrayList<TrabalhoConclusao>();
		TrabalhoConclusao t = new TrabalhoConclusao();
		t.setId(20);
		lista1.add(t);
		
		when(daoTrabConcl.findByLinhaEProjetoPesquisa(linhaPesquisa.getId(), 0)).thenReturn(lista1);		
		
		lancaNegocioException(String.format(MensagensArquitetura.POSSUI_REFERENCIAS, "Linha de Pesquisa"));		
		
		processadorLinhaPesquisa.remover(linhaPesquisa);

	}
	
	@Test
	public void testeRemoverProducao() throws NegocioException, DAOException {	
		
		LinhaPesquisa linhaPesquisa = getLinhaPreenchida();
	
		List<Producao> lista1 = new ArrayList<Producao>();
		Producao producao = new Producao();
		producao.setId(12);
		lista1.add(producao);
		
		when(daoTrabConcl.findByLinhaEProjetoPesquisa(linhaPesquisa.getId(), 0)).thenReturn(null);
		
		when(daoProd.findGeral(null, null, null, null, null, null, linhaPesquisa.getId(), null, null, null, null, null)).thenReturn(lista1);		
		
		lancaNegocioException(String.format(MensagensArquitetura.POSSUI_REFERENCIAS, "Linha de Pesquisa"));		
		
		processadorLinhaPesquisa.remover(linhaPesquisa);

	}
	
	@Test
	public void testeRemover() throws NegocioException, DAOException {	
		
		LinhaPesquisa linhaPesquisa = new LinhaPesquisa();
		linhaPesquisa.setId(85);		
		Programa programa = new Programa();
		
		linhaPesquisa.setPrograma(programa);    	
		
		List<ProjetoPesquisa> lista  = new ArrayList<ProjetoPesquisa>();
		ProjetoPesquisa pp = new ProjetoPesquisa();
		pp.setId(416546545);
		lista.add(pp);		
		
		List<TrabalhoConclusao> lista1 = new ArrayList<TrabalhoConclusao>();
		TrabalhoConclusao t = new TrabalhoConclusao();
		
		List<Producao> lt = new ArrayList<Producao>();
		Producao p = new Producao();
		p.setId(48);
		lt.add(p);
		
		when(projetoPesquisaDao.findByLinhaArea(0, linhaPesquisa.getId(), 0, linhaPesquisa.getPrograma().getId()))
		.thenReturn(lista);		
		
		lancaNegocioException("A Linha de Pesquisa não pode ser removida, pois possui referência (s) associada (s).");		
		
		when(daoTrabConcl.findByLinhaEProjetoPesquisa(linhaPesquisa.getId(), 0))
		.thenReturn(lista1);
		
		when(daoProd.findGeral(null, null, null, null, null, null, linhaPesquisa.getId(), null, null, null, null, null))
		.thenReturn(lt);

		processadorLinhaPesquisa.remover(linhaPesquisa);

	}
}
