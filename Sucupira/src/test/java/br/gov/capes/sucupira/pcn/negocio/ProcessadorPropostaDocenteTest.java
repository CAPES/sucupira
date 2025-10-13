package br.gov.capes.sucupira.pcn.negocio;

import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Arrays;

import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.teste.AbstractSucupiraTeste;
import br.gov.capes.arq.teste.NegocioExceptionMatcher;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo_pre.dominio.CorreioEletronicoPre;
import br.gov.capes.corporativo_pre.dominio.IdentificadorRegistradoPre;
import br.gov.capes.corporativo_pre.dominio.NomeAbntPre;
import br.gov.capes.corporativo_pre.dominio.PessoaFisicaPre;
import br.gov.capes.corporativo_pre.dominio.TituloPessoaFisicaPre;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.pcn.dao.PropostaDocenteDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocente;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

public class ProcessadorPropostaDocenteTest extends AbstractSucupiraTeste {
	
	@InjectMocks
	ProcessadorPropostaDocente processador;
	
	@Mock
	PropostaDocenteDao dao;
	
	@Override
	public void inicializaProcessador() {
		
	}
	
	@Override
	public void inicializaDao() {
		
		PropostaDocente docente = getPropostaDocente();
		
		when(dao.findByPropostaProgramaIdentificadorRegistrado(docente.getPropostaPrograma().getId(), 
				docente.getPessoa().getIdentificador().getTipo().getId(), docente.getPessoa().getIdentificador().getNumero())).thenReturn(null);
	}

	private PropostaDocente getPropostaDocente() {
		PropostaDocente docente = new PropostaDocente();
		docente.setId(1);
		docente.setPropostaPrograma(new PropostaPrograma(1));
		docente.getPropostaPrograma().setNumero(1);
		docente.getPropostaPrograma().setAno(CalendarUtil.getAnoAtual());
		docente.getPropostaPrograma().setPrograma(new Programa(1l));
		docente.setCategoria(new CategoriaDocente(CategoriaDocente.PERMANENTE));
		docente.setPessoaJuridica(new InstituicaoEnsino(1));
		docente.setHorasDedicacaoIes(10);
		docente.setHorasDedicacaoPrograma(10);
		
		docente.setPessoa(new PessoaFisicaPre());
		docente.getPessoa().setId(1);
		docente.getPessoa().setId(1);
		docente.getPessoa().setNome("NOME");
		docente.getPessoa().setDtNascimento(CalendarUtil.criarData(1, 1, 1900));
		docente.getPessoa().setPais(new Pais(Pais.PAIS_BRASIL));
		docente.getPessoa().setGenero("M");
		docente.getPessoa().setCorreioEletronico(new CorreioEletronicoPre("email@email.com"));
		
		docente.getPessoa().setNomesAbreviados(new ArrayList<NomeAbntPre>());
		docente.getPessoa().getNomesAbreviados().add(new NomeAbntPre("NOME"));
		
		docente.getPessoa().setIdentificador(new IdentificadorRegistradoPre());
		docente.getPessoa().getIdentificador().setId(1);
		docente.getPessoa().getIdentificador().setTipo(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.CPF));
		docente.getPessoa().getIdentificador().setNumero("12345678900");
		
		docente.getPessoa().setTituloPessoaFisica(new TituloPessoaFisicaPre());
		docente.getPessoa().getTituloPessoaFisica().setPais(new Pais(Pais.PAIS_BRASIL));
		docente.getPessoa().getTituloPessoaFisica().setGrauAcademico(new GrauAcademico(GrauAcademico.DOUTORADO));
		docente.getPessoa().getTituloPessoaFisica().setInstituicaoEnsino(new InstituicaoEnsino(1));
		docente.getPessoa().getTituloPessoaFisica().setDataFimTitulo(CalendarUtil.criarData(1, 1, 2000));
		return docente;
	}

	@Test
	public final void cadastro_propostaDocenteNula_excetion() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Docente não informado."));
		
		processador.cadastrarDocente(null);
	}
	
	@Test
	public final void cadastro_propostaDocenteNaoPreenchida_excetion() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Dados obrigatórios não foram preenchidos."));
		
		processador.cadastrarDocente(new PropostaDocente());
	}
	
	@Test
	public final void cadastro_dadosPessoaNula_excetion() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Dados obrigatórios não foram preenchidos."));
		
		PropostaDocente docente = getPropostaDocente();
		docente.setPessoa(null);
		
		processador.cadastrarDocente(docente);
	}
	
	@Test
	public final void cadastro_dadosPessoaNaoPreenchida_excetion() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Algum(uns) dado(s) obrigatório(s) da pessoa não foi(ram) informado(s) ou apresenta(m) inconsistência(s)."));
		
		PropostaDocente docente = getPropostaDocente();
		docente.setPessoa(new PessoaFisicaPre());
		
		processador.cadastrarDocente(docente);
	}

	@Test
	public final void cadastro_anoTitulacaoNulo_excetion() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Algum(uns) dado(s) obrigatório(s) da titulação do docente não foi(ram) informado(s) ou apresenta(m) inconsistência(s)."));
		
		PropostaDocente docente = getPropostaDocente();
		docente.getPessoa().setTituloPessoaFisica(null);
		
		processador.cadastrarDocente(docente);
	}
	
	@Test
	public final void cadastro_anoTitulacaoInvalido_excetion() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Algum(uns) dado(s) obrigatório(s) da titulação do docente não foi(ram) informado(s) ou apresenta(m) inconsistência(s)."));
		
		PropostaDocente docente = getPropostaDocente();
		int ano = 0;
		docente.getPessoa().getTituloPessoaFisica().setDataFimTitulo(CalendarUtil.criarData(1, 1, ano));
		
		processador.cadastrarDocente(docente);
	}
	
	@Test
	public final void cadastro_anoTitulacaoMaiorAnoAtual_excetion() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Algum(uns) dado(s) obrigatório(s) da titulação do docente não foi(ram) informado(s) ou apresenta(m) inconsistência(s)."));
		
		PropostaDocente docente = getPropostaDocente();
		int ano = CalendarUtil.getAnoAtual() + 1;
		docente.getPessoa().getTituloPessoaFisica().setDataFimTitulo(CalendarUtil.criarData(1, 1, ano));
		
		processador.cadastrarDocente(docente);
	}
	
	@Test
	public final void cadastro_anoTitulacaoAnteriorDataNascimentoPessoa_excetion() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Algum(uns) dado(s) obrigatório(s) da titulação do docente não foi(ram) informado(s) ou apresenta(m) inconsistência(s)."));
		
		PropostaDocente docente = getPropostaDocente();
		int ano = CalendarUtil.getAno(docente.getPessoa().getDtNascimento()) - 1;
		docente.getPessoa().getTituloPessoaFisica().setDataFimTitulo(CalendarUtil.criarData(1, 1, ano));
		
		processador.cadastrarDocente(docente);
	}
	
	@Test
	public final void cadastro_categoriaNula_excetion() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Dados obrigatórios não foram preenchidos."));
		
		PropostaDocente docente = getPropostaDocente();
		docente.setCategoria(null);
		
		processador.cadastrarDocente(docente);
	}
	
	@Test
	public final void cadastro_categoriaNaoPreenchida_excetion() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Dados obrigatórios não foram preenchidos."));
		
		PropostaDocente docente = getPropostaDocente();
		docente.setCategoria(new CategoriaDocente());
		
		processador.cadastrarDocente(docente);
	}
	
	@Test
	public final void cadastro_docenteJaAdicionadoNaProposta_excetion() throws NegocioException, DAOException {
		PropostaDocente docente = getPropostaDocente();

		exception.expect(NegocioExceptionMatcher.hasCode("O docente '"+docente.getPessoa().getNome()+"' já foi adicionado a proposta."));
		
		PropostaDocente docente2 = getPropostaDocente();
		docente2.setId(2);
		when(dao.findByPropostaProgramaIdentificadorRegistrado(docente.getPropostaPrograma().getId(), 
				docente.getPessoa().getIdentificador().getTipo().getId(), docente.getPessoa().getIdentificador().getNumero())).thenReturn(docente2);
		
		
		when(dao.countProgramaDocenteByIdentificadorExistente(docente.getPessoa().getIdentificador().getNumero(), 
				docente.getPessoa().getIdentificador().getTipo().getId(), 1l)).thenReturn(0);
		
		when(dao.countPropostaDocenteByIdentificadorExistente(docente.getPessoa().getIdentificador().getNumero(), 
				docente.getPessoa().getIdentificador().getTipo().getId(), 1l)).thenReturn(0);
		
		when(dao.propostaDocenteByIdentificador(docente.getPessoa().getIdentificador().getNumero(), 
				docente.getPessoa().getIdentificador().getTipo().getId())).thenReturn(Arrays.asList(2l));
		
		when(dao.programaDocenteByIdentificador(docente.getPessoa().getIdentificador().getNumero(),
				docente.getPessoa().getIdentificador().getTipo().getId())).thenReturn(Arrays.asList(1l));
		
		processador.cadastrarDocente(docente);
	}
}
