package br.gov.capes.sucupira.gestaoppg;

import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.parametrizacao.Parametro;
import br.gov.capes.arq.parametrizacao.ParametroDao;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.teste.AbstractSucupiraTeste;
import br.gov.capes.arq.teste.NegocioExceptionMatcher;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.EnderecoFisicoDao;
import br.gov.capes.corporativo.dao.EnderecoURLDao;
import br.gov.capes.corporativo.dao.TelefoneDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.EnderecoFisico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Municipio;
import br.gov.capes.corporativo.dominio.Telefone;
import br.gov.capes.corporativo.service.ServicoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.AreaConcentracaoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dao.LinhaPesquisaDao;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoTelefoneDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaIesPeriodo;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsinoTelefone;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.validador.DadosCadastraisValidador;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;

/**
 * Classe que realiza os testes unitários referentes ao processo de cadastro/alteração de um programaInstituicaoEnsino.
 * @author thiagoad
 *
 */
public class ProgramaInstituicaoEnsinoTest extends AbstractSucupiraTeste{

	@InjectMocks
	private ProcessadorProgramaInstituicaoEnsino processadorProgramaIes;
	
//	@Mock
	private DadosCadastraisValidador validador;
	
	@Mock
	private AreaConcentracaoProgramaDao areaConcentracaoDao;
	
	@Mock
	private LinhaPesquisaDao linhaPesquisaDao;
	
	@Mock
	private CursoDao cursoDao;

	@Mock
	private ProgramaInstituicaoEnsinoDao programaIesDao;
	
	@Mock
	private ParametroDao parametroDao;
	
	@Mock
	private ServicoPessoa servicoPessoa;
	
	@Mock
	private TelefoneDao telefoneDao;
	
	@Mock
	private EnderecoURLDao enderecoUrlDao;
	
	@Mock
	private CorreioEletronicoDao correioDao;
	
	@Mock
	private EnderecoFisicoDao enderecoFisicoDao;
	
	@Mock
	private ProgramaInstituicaoEnsinoTelefoneDao programaIesTelefoneDao;
	
	@Mock
	private InfoUsuarioBean usuarioInfo;
	
	@Mock
	private GenericDao genericDao;
	
	@Override
	public void inicializaProcessador() {
		validador = new DadosCadastraisValidador(areaConcentracaoDao, linhaPesquisaDao, programaIesDao, cursoDao);
		
		processadorProgramaIes.setValidador(validador);
		processadorProgramaIes.setProgramaIesDao(programaIesDao);
		processadorProgramaIes.setParametroDao(parametroDao);
		processadorProgramaIes.setServicoPessoa(servicoPessoa);
		processadorProgramaIes.setTelefoneDao(telefoneDao);
		processadorProgramaIes.setEnderecoUrlDao(enderecoUrlDao);
		processadorProgramaIes.setCorreioDao(correioDao);
		processadorProgramaIes.setEnderecoFisicoDao(enderecoFisicoDao);
		processadorProgramaIes.setProgramaIesTelefoneDao(programaIesTelefoneDao);
		processadorProgramaIes.setUsuarioInfo(usuarioInfo);
		processadorProgramaIes.setGenericDao(genericDao);
	}

	@Override
	public void inicializaDao() {

	}
	
	@Test
	public void cadastro_programaIesNulo_excecao() throws DAOException, NegocioException{
		exception.expect(NegocioException.class);
		exception.expectMessage("O Programa Instituição de Ensino não foi preenchido.");
		
		processadorProgramaIes.cadastrar(null);
	}
	
	@Test
	public void cadastro_programaIesNaoPreenchido_excecao() throws DAOException, NegocioException{
		exception.expect(NegocioException.class);
		exception.expectMessage("Dados obrigatórios não foram preenchidos.");
		
		processadorProgramaIes.cadastrar(new ProgramaInstituicaoEnsino());
	}
	
	@Test
	public void cadastro_iesDuplicada_excecao() throws DAOException, NegocioException {
 		exception.expect(NegocioExceptionMatcher.hasCode("A instituição de ensino informada já se encontra associada ao programa."));
		
		ProgramaInstituicaoEnsino piesBD = new ProgramaInstituicaoEnsino();
		piesBD.setId(1);
		piesBD.setPrograma(new Programa(1));
		piesBD.setInstituicaoEnsino(new InstituicaoEnsino(1));
		
		ProgramaInstituicaoEnsino pies = new ProgramaInstituicaoEnsino();
		pies.setPrograma(new Programa(1));
		pies.setInstituicaoEnsino(new InstituicaoEnsino(1));
		
		ProgramaIesPeriodo periodo = new ProgramaIesPeriodo();
		periodo.setDataInclusao(new Date());
		pies.setPeriodos(new ArrayList<ProgramaIesPeriodo>());
		pies.getPeriodos().add(periodo);
		
		CorreioEletronico email = new CorreioEletronico();
		email.setId(1);
		email.setDsCorreioEletronico("teste@teste.capes.gov.br");
		pies.setCorreioEletronico(email);
		
		EnderecoFisico e = new EnderecoFisico();
		e.setId(1);
		pies.setEnderecoFisico(e);
		
		List<ProgramaInstituicaoEnsinoTelefone> tel = new ArrayList<ProgramaInstituicaoEnsinoTelefone>();
		ProgramaInstituicaoEnsinoTelefone ptel = new ProgramaInstituicaoEnsinoTelefone();
		ptel.setId(1);
		tel.add(ptel);
		pies.setProgramaInstituicaoEnsinoTelefone(tel);
		
		Parametro p = new Parametro();
		p.setId(1);
		p.setValor("gmail,yahoo,globo,ig,uol,bol,hotmail,ymail,icloud,terra,aol");
		
		Mockito.when(parametroDao.findByCodigo(ParametrosGerais.EMAILS_INVALIDOS)).thenReturn(p);
		Mockito.when(programaIesDao.findProjetadoByIesPrograma(1, 1)).thenReturn(piesBD);
		Mockito.doNothing().when(genericDao).save(pies);
		
		processadorProgramaIes.cadastrar(pies);
	}
	
	@Test
	public void cadastro_umOuMaisPeriodosComOrdemTemporalErrada_excecao() throws DAOException, NegocioException{
		exception.expect(NegocioExceptionMatcher.hasCode("Existem Períodos Concomitantes de Associação da Instituição de Ensino com o Programa."));
		
		ProgramaInstituicaoEnsino piesBD = new ProgramaInstituicaoEnsino();
		piesBD.setId(1);
		piesBD.setPrograma(new Programa(1));
		piesBD.setInstituicaoEnsino(new InstituicaoEnsino(1));
		
		ProgramaInstituicaoEnsino pies = new ProgramaInstituicaoEnsino();
		pies.setPrograma(new Programa(1));
		pies.setInstituicaoEnsino(new InstituicaoEnsino(1));
		
		ProgramaIesPeriodo periodo = new ProgramaIesPeriodo();
		periodo.setDataInclusao(new Date());
		
		ProgramaIesPeriodo periodo2 = new ProgramaIesPeriodo();
		periodo2.setDataInclusao(new Date());
		periodo2.setDataExclusao(CalendarUtil.criarData(1, 1, 1900));
		
		pies.setPeriodos(new ArrayList<ProgramaIesPeriodo>());
		pies.getPeriodos().add(periodo);
		pies.getPeriodos().add(periodo2);
		
		CorreioEletronico email = new CorreioEletronico();
		email.setId(1);
		email.setDsCorreioEletronico("teste@teste.capes.gov.br");
		pies.setCorreioEletronico(email);
		
		EnderecoFisico e = new EnderecoFisico();
		e.setId(1);
		pies.setEnderecoFisico(e);
		
		List<ProgramaInstituicaoEnsinoTelefone> tel = new ArrayList<ProgramaInstituicaoEnsinoTelefone>();
		ProgramaInstituicaoEnsinoTelefone ptel = new ProgramaInstituicaoEnsinoTelefone();
		ptel.setId(1);
		tel.add(ptel);
		pies.setProgramaInstituicaoEnsinoTelefone(tel);
		
		Parametro p = new Parametro();
		p.setId(1);
		p.setValor("gmail,yahoo,globo,ig,uol,bol,hotmail,ymail,icloud,terra,aol");
		
		Mockito.when(parametroDao.findByCodigo(ParametrosGerais.EMAILS_INVALIDOS)).thenReturn(p);
		Mockito.when(programaIesDao.findProjetadoByIesPrograma(1, 1)).thenReturn(piesBD);
		
		processadorProgramaIes.cadastrar(pies);
		
	}
	
	@Test
	public void cadastro_periodosConcomitantes_excecao() throws DAOException, NegocioException{
		exception.expect(NegocioExceptionMatcher.hasCode("Existem Períodos Concomitantes de Associação da Instituição de Ensino com o Programa."));
		
		ProgramaInstituicaoEnsino piesBD = new ProgramaInstituicaoEnsino();
		piesBD.setId(1);
		piesBD.setPrograma(new Programa(1));
		piesBD.setInstituicaoEnsino(new InstituicaoEnsino(1));
		
		ProgramaInstituicaoEnsino pies = new ProgramaInstituicaoEnsino();
		pies.setPrograma(new Programa(1));
		pies.setInstituicaoEnsino(new InstituicaoEnsino(1));
		
		ProgramaIesPeriodo periodo = new ProgramaIesPeriodo();
		periodo.setDataInclusao(CalendarUtil.criarData(1, 1, 1900));
		periodo.setDataExclusao(CalendarUtil.criarData(1, 1, 1920));
		ProgramaIesPeriodo periodo2 = new ProgramaIesPeriodo();
		periodo2.setDataInclusao(CalendarUtil.criarData(1, 1, 1910));
		periodo2.setDataExclusao(CalendarUtil.criarData(1, 1, 1930));
		
		pies.setPeriodos(new ArrayList<ProgramaIesPeriodo>());
		pies.getPeriodos().add(periodo);
		pies.getPeriodos().add(periodo2);
		
		CorreioEletronico email = new CorreioEletronico();
		email.setId(1);
		email.setDsCorreioEletronico("teste@teste.capes.gov.br");
		pies.setCorreioEletronico(email);
		
		EnderecoFisico e = new EnderecoFisico();
		e.setId(1);
		pies.setEnderecoFisico(e);
		
		List<ProgramaInstituicaoEnsinoTelefone> tel = new ArrayList<ProgramaInstituicaoEnsinoTelefone>();
		ProgramaInstituicaoEnsinoTelefone ptel = new ProgramaInstituicaoEnsinoTelefone();
		ptel.setId(1);
		tel.add(ptel);
		pies.setProgramaInstituicaoEnsinoTelefone(tel);
		
		Parametro p = new Parametro();
		p.setId(1);
		p.setValor("gmail,yahoo,globo,ig,uol,bol,hotmail,ymail,icloud,terra,aol");
		
		Mockito.when(parametroDao.findByCodigo(ParametrosGerais.EMAILS_INVALIDOS)).thenReturn(p);
		Mockito.when(programaIesDao.findProjetadoByIesPrograma(1, 1)).thenReturn(piesBD);
		
		processadorProgramaIes.cadastrar(pies);
	}
	
	@Test
	public void cadastro_periodosNaoConcomitantes_ok() throws DAOException, NegocioException{
		
		ProgramaInstituicaoEnsino piesBD = new ProgramaInstituicaoEnsino();
		piesBD.setId(1);
		piesBD.setPrograma(new Programa(1));
		piesBD.setInstituicaoEnsino(new InstituicaoEnsino(1));
		
		ProgramaInstituicaoEnsino pies = new ProgramaInstituicaoEnsino();
		pies.setId(1);
		pies.setPrograma(new Programa(1));
		pies.setInstituicaoEnsino(new InstituicaoEnsino(1));
		pies.setNrLatitude(-12.0909090);
		pies.setNrLongitude(-35.0930293029);
		
		ProgramaIesPeriodo periodo = new ProgramaIesPeriodo();
		periodo.setDataInclusao(CalendarUtil.criarData(1, 1, 1900));
		periodo.setDataExclusao(CalendarUtil.criarData(1, 1, 1910));
		
		ProgramaIesPeriodo periodo2 = new ProgramaIesPeriodo();
		periodo2.setDataInclusao(CalendarUtil.criarData(1, 1, 1911));
		periodo2.setDataExclusao(CalendarUtil.criarData(1, 1, 1920));
		
		List<ProgramaIesPeriodo> periodosPpg = new ArrayList<ProgramaIesPeriodo>();
		periodosPpg.add(periodo);
		periodosPpg.add(periodo2);
		
		pies.setPeriodos(periodosPpg);
		
		CorreioEletronico email = new CorreioEletronico();
		email.setId(0);
		email.setDsCorreioEletronico("teste@teste.capes.gov.br");
		pies.setCorreioEletronico(email);
		
		EnderecoFisico e = new EnderecoFisico();
		e.setId(0);
		e.setDsLogradouro("teste"); 
		e.setDsNumeroEndereco("1"); 
		e.setDsComplemento("teste"); 
		e.setNmBairro("teste"); 
		e.setNrCep("888888888"); 
		e.setMunicipio(new Municipio(1));
		
		pies.setEnderecoFisico(e);
		pies.setEnderecoURL(null);
		List<ProgramaInstituicaoEnsinoTelefone> tel = new ArrayList<ProgramaInstituicaoEnsinoTelefone>();
		ProgramaInstituicaoEnsinoTelefone ptel = new ProgramaInstituicaoEnsinoTelefone();
		
		ptel.setId(1);
		ptel.setTelefone(new Telefone());
		ptel.setDdd("88");
		ptel.setNumero("99999999");
		ptel.setRamal("11");
		
		tel.add(ptel);
		pies.setProgramaInstituicaoEnsinoTelefone(tel);
		
		Parametro p = new Parametro();
		p.setId(1);
		p.setValor("gmail,yahoo,globo,ig,uol,bol,hotmail,ymail,icloud,terra,aol");
		
		Mockito.when(parametroDao.findByCodigo(ParametrosGerais.EMAILS_INVALIDOS)).thenReturn(p);
		Mockito.when(programaIesDao.findProjetadoByIesPrograma(1, 1)).thenReturn(piesBD);
		Mockito.when(genericDao.findByField(ProgramaIesPeriodo.class, "programaInstituicaoEnsino.id", pies.getId())).thenReturn(periodosPpg);
		
		UsuarioSucupira u = new UsuarioSucupira();
		u.setLogin("00000000000");
		
		Mockito.when(usuarioInfo.getUsuario()).thenReturn(u);
		processadorProgramaIes.cadastrar(pies);
		assertTrue(true);
	}
	
	public void cadastro_emailInvalido_excecao(){
		
	}
}