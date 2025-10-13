package br.gov.capes.sucupira.coletaonline;

import static org.mockito.Matchers.any;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.junit.Ignore;
import org.junit.Test;
import org.mockito.Mock;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.teste.AbstractSucupiraTeste;
import br.gov.capes.arq.teste.NegocioExceptionMatcher;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.PaisDao;
import br.gov.capes.corporativo.dao.PapelPessoaDao;
import br.gov.capes.corporativo.dao.PessoaFisicaDao;
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RacaCor;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.corporativo.service.ServicoPessoa;
import br.gov.capes.corporativo.validador.PessoaFisicaValidador;
import br.gov.capes.discentelegado.dao.DiscenteLegadoDao;
import br.gov.capes.discentelegado.dominio.DiscenteLegado;
import br.gov.capes.discentelegado.dominio.PessoaBolsaLegado;
import br.gov.capes.sucupira.coletaonline.dao.AutorProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.BancaExaminadoraDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteBolsaDeclaratoriaDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteIesDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteSituacaoCursoDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteTurmaDao;
import br.gov.capes.sucupira.coletaonline.dao.MembroProjetoDao;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocVinculoDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoOrientadorDao;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteAfastamento;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteBolsaDeclaratoria;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteIes;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacaoCurso;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoOrientador;
import br.gov.capes.sucupira.coletaonline.integracaodiscentelegado.ServicoDiscenteLegado;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorDiscente;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaCnpqDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaDeclaratoriaDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaExteriorLegadoDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaSacDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaSacLegadoDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaScbaDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaSgbCapesDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaSgbFndeDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.DadosBolsaDTO;
import br.gov.capes.sucupira.coletaonline.validador.DiscenteValidador;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaMinterDinterDao;
import br.gov.capes.sucupira.gestaoppg.dao.SituacaoCursoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ArquivoDto;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaIesPeriodo;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.gestaoppg.helper.BolsaServiceHelper;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dao.MigracaoProgramaDao;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.MigracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.helper.MigracaoProgramaHelper;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;

public class DiscenteTest extends AbstractSucupiraTeste {

//	@InjectMocks
	ProcessadorDiscente processador;

    @Mock
    InfoUsuarioBean infoUsuarioBean;
	
	@Mock
	DiscenteDao dao;
	
	@Mock
	CursoDao cursoDao;
	
	@Mock
	MigracaoProgramaHelper migracaoProgramaHelper;
	
	@Mock
	MigracaoProgramaDao migracaoDao;
	
	@Mock
	SituacaoCursoDao situacaoCursoDao;
	
	@Mock
	IdentificadorRegistradoDao identificadorRegistradoDao;

    @Mock
	private RelacionamentoPessoaDao relPessoaDao;
	
	@Mock
	ProgramaDao programaDao;
	
	@Mock
	ProgramaInstituicaoEnsinoDao programaInstituicaoEnsinoDao;
	
	@Mock
	ProgramaMinterDinterDao minterDinterDao;
	
	@Mock
	DiscenteSituacaoCursoDao discenteSituacaoDao;
	
	@Mock
	ServicoDiscenteLegado servicoDiscenteLegado;

    @Mock
    ServicoPessoa servicoPessoa;

    @Mock
    private PapelPessoaDao papelDao;
	
	@Mock
	DiscenteLegadoDao discenteLegadoDao;
	
	@Mock
	AutorProducaoDao autorProducaoDao;
	
	@Mock
	MembroProjetoDao membroProjetoDao;
	
	@Mock
	BancaExaminadoraDao bancaExaminadoraDao;
	
	@Mock
	DocenteTurmaDao docenteTurmaDao;
	
	@Mock
	TrabalhoConclusaoDao trabalhoConclusaoDao;
	
	@Mock
	DiscenteIesDao discenteIesDao;
	
	@Mock
	DocenteDao docenteDao;
	
	@Mock
	ParticipanteExternoDao participanteDao;
	
	@Mock
	TrabalhoConclusaoOrientadorDao trabalhoConclusaoOrientadorDao;
	
	@Mock
	ParametroHelper parametroHelper;

    @Mock
    CorreioEletronicoDao correioEletronicoDao;

    @Mock
	PosDocVinculoDao posDocVinculoDao;
    
    @Mock
    BolsaServiceHelper bolsaServiceHelper;
    
    @Mock
    DiscenteBolsaDeclaratoriaDao discenteBolsaDeclaratoriaDao;
    
    @Mock
    PessoaFisicaDao pessoaDao;
    
	private DiscenteValidador discenteValidador;
	
	private PessoaFisicaValidador pessoaValidador;
	
	@Mock
	private PaisDao daoPais;
	
	@Mock
	private PessoaFisicaDao daoPessoaFisica;
	
	@Mock
	private IdentificadorRegistradoDao daoIdentificador;
	
	public void inicializaProcessador() {
		pessoaValidador = new PessoaFisicaValidador(daoPais, daoPessoaFisica, daoIdentificador);
		
		discenteValidador = new DiscenteValidador(pessoaValidador, discenteValidador, programaDao, dao, cursoDao, 
				discenteBolsaDeclaratoriaDao, posDocVinculoDao, trabalhoConclusaoOrientadorDao, trabalhoConclusaoDao,
				participanteDao, docenteDao, docenteTurmaDao, bancaExaminadoraDao, membroProjetoDao, programaInstituicaoEnsinoDao, servicoDiscenteLegado, bolsaServiceHelper, autorProducaoDao, migracaoDao, migracaoProgramaHelper, situacaoCursoDao, pessoaDao, discenteSituacaoDao, discenteIesDao, minterDinterDao,
				parametroHelper);
		
		processador = new ProcessadorDiscente(discenteValidador, programaDao, dao, cursoDao, 
												discenteBolsaDeclaratoriaDao, posDocVinculoDao, correioEletronicoDao, trabalhoConclusaoOrientadorDao, trabalhoConclusaoDao,
												participanteDao, docenteDao, docenteTurmaDao, bancaExaminadoraDao, membroProjetoDao, autorProducaoDao, papelDao,
												programaInstituicaoEnsinoDao, servicoDiscenteLegado, bolsaServiceHelper, autorProducaoDao, identificadorRegistradoDao,
												migracaoDao, migracaoProgramaHelper, situacaoCursoDao, pessoaDao, discenteSituacaoDao, discenteIesDao, minterDinterDao,
												parametroHelper);
	}

	public void inicializaDao() {

        UsuarioSucupira u = new UsuarioSucupira();
        u.setLogin("05517004407");
        when(infoUsuarioBean.getUsuario()).thenReturn(u);
		
		Discente discente = getDiscente();
		
		when(identificadorRegistradoDao.existeIdentificador(discente.getPessoa().getId(), 
				discente.getIdentificador().getTipoIdentificadorRegistrado().getId(), 
				discente.getIdentificador().getNumeroIdentificadorRegistrado(), 
				discente.getPessoa().getPaisExpedidor() != null ? discente.getPessoa().getPaisExpedidor().getId() : Pais.PAIS_BRASIL))
			.thenReturn(false);
		
		when(situacaoCursoDao.findAtualByCurso(discente.getCurso().getId())).thenReturn(discente.getCurso().getSituacaoCurso());
		
		List<Curso> cursos = new ArrayList<Curso>();
		cursos.add(discente.getCurso());
		when(cursoDao.findByPrograma(discente.getPrograma().getId())).thenReturn(cursos);

		if(ValidatorUtil.isEmpty(discente.getGrauAcademico())) {
            discente.setGrauAcademico(new GrauAcademico());
        }
		
		when(dao.findSituacaoAtualDiscenteByIdPessoaIdProgramaIdDiscente(discente.getPessoa().getId(), discente.getPrograma().getId(), discente.getId(),discente.getGrauAcademico().getId()))
			.thenReturn(null);
		
		ProgramaInstituicaoEnsino pIes = getProgramaIes(discente.getPrograma().getId(),discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId());
		when(programaInstituicaoEnsinoDao.findAtivoByProgramaInstituicaoEnsino(discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId(), 
				discente.getPrograma().getId())).thenReturn(pIes);
		
		when(programaDao.isProgramaEmAssociacao(discente.getPrograma().getId())).thenReturn(false);
		
		ProgramaMinterDinter programaMD = getMinterDinter();
		when(minterDinterDao.findByPrimaryKey(programaMD)).thenReturn(programaMD);

		when(programaDao.isProgramaEmAssociacao(discente.getPrograma().getId())).thenReturn(false);
	}

	private ProgramaMinterDinter getMinterDinter() {
		ProgramaMinterDinter programaMD = new ProgramaMinterDinter();
		programaMD.setId(1);
		programaMD.setProgramaIes(new ProgramaInstituicaoEnsino(1));
		programaMD.setTipoPrograma(new TipoMinterDinter(TipoMinterDinter.MINTER));
		programaMD.setInicio(CalendarUtil.criarData(1, 1, 2017));
		programaMD.setFim(CalendarUtil.criarData(1, 1, 2020));
		return programaMD;
	}

	private ProgramaInstituicaoEnsino getProgramaIes(long idPrograma, long idIes) {
		ProgramaInstituicaoEnsino pIes = new ProgramaInstituicaoEnsino(1);
		pIes.setPrograma(new Programa(idPrograma));
		pIes.setInstituicaoEnsino(new InstituicaoEnsino(idIes));
		pIes.setPeriodoAtual(new ProgramaIesPeriodo());
		pIes.getPeriodoAtual().setId(1);
		pIes.getPeriodoAtual().setDataInclusao(CalendarUtil.criarData(1, 1, 2017));
		return pIes;
	}

	private Discente getDiscente() {
		Discente d = new Discente(1);
		d.inicializarVariaveis();
		
		d.getPrograma().setId(1);
		d.getCurso().setId(1);
		d.getCurso().setGrauAcademico(new GrauAcademico(GrauAcademico.MESTRADO_ACADEMICO));
		d.getCurso().setSituacaoCurso(new SituacaoCurso());
		d.getCurso().getSituacaoCurso().setId(1);
		d.getCurso().getSituacaoCurso().setTipoSituacao(new TipoSituacao(TipoSituacao.EM_FUNCIONAMENTO));
		d.getCurso().setInicioFuncionamento(CalendarUtil.criarData(1, 1, 1990));
		
		d.setGrauAcademico(new GrauAcademico(GrauAcademico.MESTRADO_ACADEMICO));
		d.setCorreioDiscente(new CorreioEletronico("email@email.com"));
		d.getAssociacaoIesDiscenteAtual().setInstituicaoEnsino(new InstituicaoEnsino(1));
		
		d.getPessoa().setId(1);
		d.getPessoa().setNmPessoa("NOME");
		d.getPessoa().setIdentificadorRegistrado(new IdentificadorRegistrado());
		d.getPessoaFisica().setIdentificadorRegistrado(new IdentificadorRegistrado());
		d.getPessoaFisica().getIdentificadorRegistrado().setNumeroIdentificadorRegistrado("123456789");
		d.getPessoaFisica().setTipoIdentificador(new TipoIdentificadorRegistrado());
		d.getPessoaFisica().getTipoIdentificador().setDsTipoIdentificador(TipoIdentificadorRegistrado.getDescricao(TipoIdentificadorRegistrado.CPF));
		d.getPessoaFisica().setNecessidadeEspecial(false);
		d.getPessoaFisica().setRacaCor(new RacaCor());
		d.getPessoaFisica().getRacaCor().setId(1);
		d.getPessoaFisica().setTpGenero("M");
		d.getPessoaFisica().setDtNascimento(CalendarUtil.criarData("01/01/1900"));
		d.getPessoaFisica().setPais(new Pais(Pais.PAIS_BRASIL));
		d.getPessoaFisica().setNomesAbreviados(new ArrayList<NomeAbnt>());
		d.getPessoaFisica().getNomesAbreviados().add(new NomeAbnt("NOME"));
		d.getPessoaFisica().getNomesAbreviados().get(0).setNomeAbntPrincipal(true);
		d.getPessoaFisica().setCorreioEletronico(new CorreioEletronico("emailp@email.com"));
		d.getPessoaFisica().getCorreioEletronico().setId(1);
		d.getPessoaFisica().setIdentificadoresRegistrados(new ArrayList<IdentificadorRegistrado>());
		d.getPessoaFisica().setEmails(new ArrayList<CorreioEletronico>());
		
		d.getIdentificador().setId(1);
		d.getIdentificador().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.CPF));
		d.getIdentificador().setNumeroIdentificadorRegistrado("12345678900");
		d.getIdentificador().setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));
		
		d.getSituacaoAtual().setDiscenteSituacao(new DiscenteSituacao(1));
		d.getSituacaoAtual().setData(new Date());
		d.getSituacaoAtual().getDiscenteSituacao().setCodigoValor(DiscenteSituacao.COD_ENTRADA);
		
		d.getAssociacaoIesDiscenteAtual().setId(1);
		d.getAssociacaoIesDiscenteAtual().setInstituicaoEnsino(new InstituicaoEnsino(1));
		d.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().setNmPessoa("UNIVERSIDADE FEDERAL DO RIO GRANDE DO NORTE");
		d.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().setSgInstituicaoEnsino("UFRN");
		
		return d;
	}
	
	private DadosBolsaDTO getDadosBolsaDTO() {
		DadosBolsaDTO dadosBolsa = new DadosBolsaDTO();
		dadosBolsa.setBolsasSacDTO(new ArrayList<BolsaSacDTO>());
		dadosBolsa.setBolsasSacLegadoDTO(new ArrayList<BolsaSacLegadoDTO>());
		dadosBolsa.setBolsasExteriorLegadoDTO(new ArrayList<BolsaExteriorLegadoDTO>());
		dadosBolsa.setBolsasSgbCapesDTO(new ArrayList<BolsaSgbCapesDTO>());
		dadosBolsa.setBolsasScbaDTO(new ArrayList<BolsaScbaDTO>());
		dadosBolsa.setBolsasSgbFndeDTO(new ArrayList<BolsaSgbFndeDTO>());
		dadosBolsa.setBolsasCnpqDTO(new ArrayList<BolsaCnpqDTO>());
		dadosBolsa.setBolsasDeclaratoriaDTO(new ArrayList<BolsaDeclaratoriaDTO>());
		return dadosBolsa;
	}
	
	private List<DiscenteBolsaDeclaratoria> getDadosBolsaDeclaratorias() {
		List<DiscenteBolsaDeclaratoria> list = new ArrayList<>();
		
		DiscenteBolsaDeclaratoria db = new DiscenteBolsaDeclaratoria();
		db.setId(1L);
		db.setDiscente(getDiscente());
		db.setDtFimBolsa(new Date());
		db.setDtInicioBolsa(new Date());
		db.setDtSituacaoBolsa(new Date());
		db.setProgramaFinanciador(new ProgramaFinanciador());
		db.setProgramaIes(new ProgramaInstituicaoEnsino(1L));
		db.setRelacionamento(new RelacionamentoPessoa(1L));
		db.setSituacaoBolsa('A');
		
		list.add(db);
		
		return list;
	}
	
	@Test
	public final void cadastro_DiscenteNulo_exception() throws NegocioException, DAOException{
		exception.expect(NegocioExceptionMatcher.hasCode("O discente não foi preenchido."));
		processador.cadastra(null, null, null, null, null, null, null, null);
	}
	
	@Test
	public final void cadastro_DiscenteVazio_exception() throws NegocioException, DAOException{
		exception.expect(NegocioExceptionMatcher.hasCode("Dados obrigatórios do cadastro não foram preenchidos."));
		processador.cadastra(new Discente(), null, null, null, null, null, null, null);
	}
	
	@Test
	public final void cadastro_DiscenteDadosPessoaVazio_exception() throws NegocioException, DAOException{
		exception.expect(NegocioExceptionMatcher.hasCode("Dados obrigatórios do discente não foram preenchidos."));
		
		Discente d = getDiscente();
		d.setPessoaFisica(new PessoaFisica());
		
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, d.getPessoa().getId())).thenReturn(d.getPessoaFisica());
		
		processador.cadastra(d, new Date(), null, null, null, null, null, null);
	}
	
	@Test
	public final void cadastro_DiscenteCursoDesativado_exception() throws NegocioException, DAOException{
		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível cadastrar o discente, pois o curso está desativado."));
		
		Discente d = getDiscente();
		SituacaoCurso sc = new SituacaoCurso();
		sc.setId(1);
		sc.setTipoSituacao(new TipoSituacao(TipoSituacao.DESATIVADO));
		when(situacaoCursoDao.findAtualByCurso(d.getCurso().getId())).thenReturn(sc);
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, d.getPessoa().getId())).thenReturn(d.getPessoaFisica());
		
		processador.cadastra(d, new Date(), null, null, null, null, null, null);
	}
	
	@Test
	public final void cadastro_DiscenteCursoEmDesativacao_exception() throws NegocioException, DAOException{
		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível inserir discentes para este nível, pois o curso está em desativação."));
		
		Discente d = getDiscente();
		d.getCurso().getSituacaoCurso().getTipoSituacao().setId(TipoSituacao.EM_DESATIVACAO);
		List<Curso> cursos = new ArrayList<Curso>();
		cursos.add(d.getCurso());
		when(cursoDao.findByPrograma(d.getPrograma().getId())).thenReturn(cursos);
		when(migracaoDao.findGeral(0l, 0l, 0l, 0l, d.getPrograma().getId(), null, 0l, 0l, null)).thenReturn(new ArrayList<MigracaoPrograma>());
		when(migracaoProgramaHelper.isDiscenteResultadoMigracao(d)).thenReturn(false);
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, d.getPessoa().getId())).thenReturn(d.getPessoaFisica());
		
		processador.cadastra(d, new Date(), null, null, null, null, null, null);
	}
	
	@Test
	public final void cadastro_DiscenteCursoEmProjeto_exception() throws NegocioException, DAOException{
		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível realizar o cadastro do discente, pois o nível mestrado está com situação \"EM PROJETO\"."));
		
		Discente d = getDiscente();
		d.getCurso().getSituacaoCurso().getTipoSituacao().setId(TipoSituacao.PROJETO);
		d.getCurso().getGrauAcademico().setNome("Mestrado");
		List<Curso> cursos = new ArrayList<Curso>();
		cursos.add(d.getCurso());
		when(cursoDao.findByPrograma(d.getPrograma().getId())).thenReturn(cursos);
		when(migracaoProgramaHelper.isDiscenteResultadoMigracao(d)).thenReturn(false);
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, d.getPessoa().getId())).thenReturn(d.getPessoaFisica());
		
		processador.cadastra(d, new Date(), null, null, null, null, null, null);
	}
	
	@Test
	public final void cadastro_DiscenteAtivoJaNoPrograma_exception() throws NegocioException, DAOException{
		Discente discente = getDiscente();

        if(ValidatorUtil.isEmpty(discente.getGrauAcademico())) {
            discente.setGrauAcademico(new GrauAcademico());
        }

		when(dao.findSituacaoAtualDiscenteByIdPessoaIdProgramaIdDiscente(discente.getPessoa().getId(), discente.getPrograma().getId(), discente.getId(),discente.getGrauAcademico().getId()))
			.thenReturn(discente);
		
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, discente.getPessoa().getId())).thenReturn(discente.getPessoaFisica());

		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível cadastrar o discente, pois ele já possui associação com o programa na IES \'" + discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getNomeSigla() + "\'."));
		
		processador.cadastra(discente, new Date(), null, null, null, null, null, null);
	}

	/*@Test
	public final void cadastro_discenteInativoJaNoPrograma_exception() throws NegocioException, DAOException {
		Discente discente = getDiscente();

        if(ValidatorUtil.isEmpty(discente.getGrauAcademico())) {
            discente.setGrauAcademico(new GrauAcademico());
        }

		discente.getSituacaoAtual().getDiscenteSituacao().setCodigoValor(DiscenteSituacao.COD_SAIDA);

		when(dao.findSituacaoAtualDiscenteByIdPessoaIdProgramaIdDiscente(discente.getPessoa().getId(), discente.getPrograma().getId(), discente.getId(),discente.getGrauAcademico().getId()))
				.thenReturn(discente);

		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível cadastrar o discente no programa, pois essa pessoa já possui um cadastro finalizado como discente no ano "
				+ CalendarUtil.getAno(discente.getSituacaoAtual().getData()) + ", no programa."));

		processador.cadastra(discente, new Date(), null, null, null, null, null, null);
	}

	@Test
	public final void cadastro_discenteInativoJaNoProgramaFormaAssociativa_exception() throws NegocioException, DAOException {
		Discente discente = getDiscente();

		when(programaDao.isProgramaEmAssociacao(discente.getPrograma().getId())).thenReturn(true);

		discente.getSituacaoAtual().getDiscenteSituacao().setCodigoValor(DiscenteSituacao.COD_SAIDA);

        if(ValidatorUtil.isEmpty(discente.getGrauAcademico())) {
            discente.setGrauAcademico(new GrauAcademico());
        }

		when(dao.findSituacaoAtualDiscenteByIdPessoaIdProgramaIdDiscente(discente.getPessoa().getId(), discente.getPrograma().getId(), discente.getId(),discente.getGrauAcademico().getId()))
				.thenReturn(discente);

		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível cadastrar o discente no programa, pois essa pessoa já possui um cadastro ativo/finalizado na IES \'" + discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getNomeSigla() + "\' " +
				"como discente no ano " + CalendarUtil.getAno(discente.getSituacaoAtual().getData()) + "."));

		processador.cadastra(discente, new Date(), null, null, null, null, null, null);
	}*/
	
	@Test
	public final void cadastro_DiscenteIesNaoAssociadaPrograma_exception() throws NegocioException, DAOException{
		exception.expect(NegocioExceptionMatcher.hasCode("O programa não possui associação com a instituição de ensino selecionada ou está associação não está mais vigente."));
		
		Discente discente = getDiscente();
		
		when(programaInstituicaoEnsinoDao.findAtivoByProgramaInstituicaoEnsino(discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId(), 
				discente.getPrograma().getId())).thenReturn(new ProgramaInstituicaoEnsino());
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, discente.getPessoa().getId())).thenReturn(discente.getPessoaFisica());
		
		processador.cadastra(discente, new Date(), null, null, null, null, null, null);
	}
	
	@Test
	public final void cadastro_DiscenteDataMatriculaForaDataAssociacaoIesPrograma_exception() throws NegocioException, DAOException{
		
		Discente discente = getDiscente();
		discente.setId(0);
		ProgramaInstituicaoEnsino pIes = getProgramaIes(discente.getPrograma().getId(), discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId());
		pIes.getPeriodoAtual().setDataInclusao(new Date());
		when(programaInstituicaoEnsinoDao.findAtivoByProgramaInstituicaoEnsino(discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId(), 
				discente.getPrograma().getId())).thenReturn(pIes);
		
		when(programaDao.isProgramaEmAssociacao(discente.getPrograma().getId())).thenReturn(true);
		
		exception.expect(NegocioExceptionMatcher.hasCode("Para que seja possível cadastrar o discente é necessário que sua data de vínculo com o programa seja maior ou igual a " +
				"data da associação da instituição de ensino com o programa (" + StringUtil.formataData(pIes.getPeriodoAtual().getDataInclusao(), "dd/MM/yyyy") + ")."));
		
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, discente.getPessoa().getId())).thenReturn(discente.getPessoaFisica());
		
		processador.cadastra(discente, CalendarUtil.criarData(1, 1, 2018), null, null, null, null, null, null);
	}
	
	@Test
	public final void cadastro_DiscenteGraduacaoComOrientacao_exception() throws NegocioException, DAOException{
		exception.expect(NegocioExceptionMatcher.hasCode("Discente no nível de 'GRADUAÇÃO' não podem possuir orientador."));
		
		List<Orientacao> orientadores = new ArrayList<>();
		orientadores.add(new Orientacao());
		Discente discente = getDiscente();
		discente.setGrauAcademico(new GrauAcademico(GrauAcademico.BACHARELADO));
		
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, discente.getPessoa().getId())).thenReturn(discente.getPessoaFisica());
		
		processador.cadastra(discente, new Date(), null, orientadores, null, null, null, null);
	}
	
	@Test
	public final void cadastro_DiscenteGraduacaoAssociadoComCurso_exception() throws NegocioException, DAOException{
		exception.expect(NegocioExceptionMatcher.hasCode("Discente no nível de 'GRADUAÇÃO' não podem possuir associação com cursos do programa."));
		
		Discente discente = getDiscente();
		discente.setGrauAcademico(new GrauAcademico(GrauAcademico.BACHARELADO));
		
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, discente.getPessoa().getId())).thenReturn(discente.getPessoaFisica());
		
		processador.cadastra(discente, new Date(), null, null, null, null, null, null);
	}
	
	@Ignore
	@Test
	public final void cadastro_MinterDinterEncerado_exception() throws NegocioException, DAOException{
		exception.expect(NegocioExceptionMatcher.hasCode("A Proposta Minter/Dinter selecionada já foi encerrada."));
		
		Discente discente = getDiscente();
		ProgramaMinterDinter md = getMinterDinter();
		md.setFim(CalendarUtil.criarData(1, 1, 2018));
		
		when(minterDinterDao.findByPrimaryKey(md)).thenReturn(md);
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, discente.getPessoa().getId())).thenReturn(discente.getPessoaFisica());
		
		processador.cadastra(discente, new Date(), md, null, null, null, null, null);
	}
	
	@Ignore
	@Test
	public final void cadastro_OrientadorNaoPreenchido_exception() throws NegocioException, DAOException{
		exception.expect(NegocioExceptionMatcher.hasCode("Um ou mais orientadores não foram preenchidos corretamente."));
		
		Discente discente = getDiscente();
		Orientacao o1 = new Orientacao();
		o1.getRelacionamentoOrientador().setSubPapel(new PapelPessoa());
		o1.getRelacionamentoOrientador().getSubPapel().setPessoa(new PessoaFisica());
		
		List<Orientacao> orientadores = new ArrayList<>();
		orientadores.add(o1);
		
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, discente.getPessoa().getId())).thenReturn(discente.getPessoaFisica());
		
		processador.cadastra(discente, new Date(), null, orientadores, null, null, null, null);
	}
	
	@Ignore
	@Test
	public final void cadastro_OrientadorDataInicioNaoInformada_exception() throws NegocioException, DAOException{
		
		Discente discente = getDiscente();
		Orientacao o1 = new Orientacao();
		o1.getRelacionamentoOrientador().setId(1);
		o1.getRelacionamentoOrientador().setSubPapel(new PapelPessoa());
		o1.getRelacionamentoOrientador().getSubPapel().setPessoa(new PessoaFisica(1));
		o1.getPessoaOrientador().setNmPessoa("ORIENTADOR 1");
		
		List<Orientacao> orientadores = new ArrayList<>();
		orientadores.add(o1);
		
		exception.expect(NegocioExceptionMatcher.hasCode("Não foi informada a data de início da orientação de "+o1.getPessoaOrientador().getNmPessoa()+"."));
		
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, discente.getPessoa().getId())).thenReturn(discente.getPessoaFisica());
		
		processador.cadastra(discente, new Date(), null, orientadores, null, null, null, new ArrayList<DiscenteAfastamento>());
	}
	
	@Ignore
	@Test
	public final void cadastro_ProprioDiscenteComoOrientador_exception() throws NegocioException, DAOException{
		Discente discente = getDiscente();
		
		Orientacao o1 = new Orientacao();
		o1.setRelacionamentoOrientador(discente.getRelacionamentoPessoa());
		o1.getRelacionamentoOrientador().setId(1);
		o1.setInicio(new Date());
		
		List<Orientacao> orientadores = new ArrayList<>();
		orientadores.add(o1);
		
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, discente.getPessoa().getId())).thenReturn(discente.getPessoaFisica());
		
		exception.expect(NegocioExceptionMatcher.hasCode("O discente não pode ter como orientador a si próprio."));
		processador.cadastra(discente, new Date(), null, orientadores, null, null, null, new ArrayList<DiscenteAfastamento>());
	}
	
	@Ignore
	@Test
	public final void cadastro_PeriodoOrientacaoInvalido_exception() throws NegocioException, DAOException{
		Discente discente = getDiscente();
		Orientacao o1 = new Orientacao();
		o1.getRelacionamentoOrientador().setId(1);
		o1.getRelacionamentoOrientador().setSubPapel(new PapelPessoa());
		o1.getRelacionamentoOrientador().getSubPapel().setPessoa(new PessoaFisica(1));
		o1.getRelacionamentoOrientador().setTipoRelacionamento(new TipoRelacionamentoPessoa(4));
		o1.getPessoaOrientador().setNmPessoa("ORIENTADOR 1");
		o1.setInicio(new Date());
		o1.setFim(CalendarUtil.criarData(1, 1, 2018));
		
		List<Orientacao> orientadores = new ArrayList<>();
		orientadores.add(o1);
		
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, discente.getPessoa().getId())).thenReturn(discente.getPessoaFisica());
		
		exception.expect(NegocioExceptionMatcher.hasCode("O período de orientação de "+o1.getPessoaOrientador().getNmPessoa().toUpperCase()+" é inválido."));
		processador.cadastra(discente, new Date(), null, orientadores, null, null, null, new ArrayList<DiscenteAfastamento>());
	}
	
	@Ignore
	@Test
	public final void cadastro_DataOrientacaoForaDataMatricula_exception() throws NegocioException, DAOException{
		Discente discente = getDiscente();
		Orientacao o1 = new Orientacao();
		o1.getRelacionamentoOrientador().setId(1);
		o1.getRelacionamentoOrientador().setSubPapel(new PapelPessoa());
		o1.getRelacionamentoOrientador().getSubPapel().setPessoa(new PessoaFisica(1));
		o1.getRelacionamentoOrientador().setTipoRelacionamento(new TipoRelacionamentoPessoa(4));
		o1.getPessoaOrientador().setNmPessoa("ORIENTADOR 1");
		o1.setInicio(CalendarUtil.criarData(1, 1, 2018));
		
		List<Orientacao> orientadores = new ArrayList<>();
		orientadores.add(o1);
		
		Date dataMatricula = new Date();
		
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, discente.getPessoa().getId())).thenReturn(discente.getPessoaFisica());
		
		exception.expect(NegocioExceptionMatcher.hasCode("O período da orientação de "+o1.getPessoaOrientador().getNmPessoa()+" deve estar compreendido no período em que o discente esteve ativo: "+StringUtil.formataData(dataMatricula)+"."));
		processador.cadastra(discente, dataMatricula, null, orientadores, null, null, null, new ArrayList<DiscenteAfastamento>());
	}
	
	@Ignore
	@Test
	public final void cadastro_OrientadorComDatasConcomitantes_exception() throws NegocioException, DAOException{
		Discente discente = getDiscente();
		
		Orientacao o1 = new Orientacao();
		o1.getRelacionamentoOrientador().setId(2);
		o1.getRelacionamentoOrientador().setSubPapel(new PapelPessoa());
		o1.getRelacionamentoOrientador().getSubPapel().setPessoa(new PessoaFisica(2));
		o1.getRelacionamentoOrientador().setTipoRelacionamento(new TipoRelacionamentoPessoa(4));
		o1.getPessoaOrientador().setNmPessoa("ORIENTADOR 2");
		o1.setInicio(CalendarUtil.criarData(1, 1, 2018));
		o1.setFim(CalendarUtil.criarData(31, 1, 2018));
		
		Orientacao o2 = new Orientacao();
		o2.getRelacionamentoOrientador().setId(2);
		o2.getRelacionamentoOrientador().setSubPapel(new PapelPessoa());
		o2.getRelacionamentoOrientador().getSubPapel().setPessoa(new PessoaFisica(2));
		o2.getRelacionamentoOrientador().setTipoRelacionamento(new TipoRelacionamentoPessoa(4));
		o2.getPessoaOrientador().setNmPessoa("ORIENTADOR 2");
		o2.setInicio(CalendarUtil.criarData(30, 1, 2018));
		
		List<Orientacao> orientadores = new ArrayList<>();
		orientadores.add(o1);
		orientadores.add(o2);
		
		Date dataMatricula = CalendarUtil.criarData(1, 1, 2018);
		
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, discente.getPessoa().getId())).thenReturn(discente.getPessoaFisica());
		
		exception.expect(NegocioExceptionMatcher.hasCode("O orientador "+o1.getPessoaOrientador().getNmPessoa()+" possui períodos concomitante."));
		processador.cadastra(discente, dataMatricula, null, orientadores, null, null, null, new ArrayList<DiscenteAfastamento>());
	}
	
	//- Alterar o nível do discente (Exceção) ok
	@Test
	public final void altera_NivelDiscente_exception() throws NegocioException, DAOException{
		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível alterar o nível do discente."));
		
		Discente d = getDiscente();
		d.setId(1);
		d.setCurso(new Curso(1));
		d.getCurso().setGrauAcademico(new GrauAcademico(GrauAcademico.MESTRADO_ACADEMICO));
		d.setGrauAcademico(new GrauAcademico(GrauAcademico.MESTRADO_ACADEMICO));
		d.setPrograma(new Programa(1));
		when(dao.findByDiscente(1L)).thenReturn(d);
		
		Discente discente = getDiscente();
		discente.setId(1);
		discente.getCurso().setGrauAcademico(new GrauAcademico(GrauAcademico.DOUTORADO));
		discente.setGrauAcademico(new GrauAcademico(GrauAcademico.DOUTORADO));
		
		when(programaDao.isProgramaEmAssociacao(1)).thenReturn(false);
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, discente.getPessoa().getId())).thenReturn(discente.getPessoaFisica());
		
		DiscenteSituacaoCurso situacao = new DiscenteSituacaoCurso();
		situacao.setDiscenteSituacao(new DiscenteSituacao(DiscenteSituacao.MATRICULADO));
		
		List<ArquivoDto> anexos = new ArrayList<>();
		
		processador.altera(discente, CalendarUtil.criarData(1, 1, 1999), situacao, 
				null, null, null, d.getPessoaFisica().getNomesAbreviados(), null, null, d.getIdentificador(), d.getCorreioDiscente(), null, null, anexos);
	}
	
	//- Alterar discente caso o curso esteja desativado (Exceção).
	@Test
	public final void alterar_DiscenteCursoDesativado_exception() throws NegocioException, DAOException{
		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível alterar o discente, pois o curso está desativado."));
		
		Discente d = new Discente();
		d = getDiscente();
		d.setId(1);
		d.setCurso(new Curso(1));
		d.getCurso().setGrauAcademico(new GrauAcademico(GrauAcademico.MESTRADO_ACADEMICO));
		d.setGrauAcademico(new GrauAcademico(GrauAcademico.MESTRADO_ACADEMICO));
		
		SituacaoCurso c = new SituacaoCurso();
		c.setId(1);
		c.setTipoSituacao(new TipoSituacao(TipoSituacao.DESATIVADO));
		d.getCurso().setSituacaoCurso(c);
		d.setPrograma(new Programa(1));
		
		SituacaoCurso sc = new SituacaoCurso();
		sc.setTipoSituacao(new TipoSituacao(TipoSituacao.DESATIVADO));
		
		when(dao.findByDiscente(1L)).thenReturn(d);
		when(situacaoCursoDao.findAtualByCurso(d.getCurso().getId())).thenReturn(sc);
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, d.getPessoa().getId())).thenReturn(d.getPessoaFisica());
		
		DiscenteSituacaoCurso situacao = new DiscenteSituacaoCurso();
		situacao.setDiscenteSituacao(new DiscenteSituacao(DiscenteSituacao.MATRICULADO));
		
		processador.altera(d, CalendarUtil.criarData(1, 1, 1999), situacao, 
				null, null, null, d.getPessoaFisica().getNomesAbreviados(), null, null, d.getIdentificador(), d.getCorreioDiscente(), null, null, null);
	}

	//- Cadastrar Mudança de nivel sem defesa de discente em um programa que não possui doutorado (Exceção).
	@Test
	public final void alterar_MudancaNivelSemDefesaDiscenteProgramaSemDoutorado_exception() throws NegocioException, DAOException{
		DiscenteSituacao situacaoMudancaNivelSemDefesa = new DiscenteSituacao(DiscenteSituacao.MUDANCA_SEM_DEFESA);
		situacaoMudancaNivelSemDefesa.setDenominacao("Mudança de Nível Sem Defesa");
		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível cadastrar a situação " + situacaoMudancaNivelSemDefesa.getDenominacao() + " para um programa que não possui curso de "+GrauAcademico.getDescricao(GrauAcademico.DOUTORADO)+"."));
		
		Discente d = getDiscente();
		d.setId(1);
		
		d.setCurso(new Curso());
		d.getCurso().setGrauAcademico(new GrauAcademico(GrauAcademico.MESTRADO_ACADEMICO));
		d.setGrauAcademico(new GrauAcademico(GrauAcademico.MESTRADO_ACADEMICO));
		
		when(discenteSituacaoDao.findByPrimaryKey(situacaoMudancaNivelSemDefesa)).thenReturn(situacaoMudancaNivelSemDefesa);
		when(cursoDao.findAtivoByGrauAcademicoPrograma(GrauAcademico.DOUTORADO, d.getPrograma().getId())).thenReturn(null);
		when(dao.findByDiscente(1L)).thenReturn(d);
		SituacaoCurso sc = new SituacaoCurso();
		sc.setTipoSituacao(new TipoSituacao(TipoSituacao.EM_FUNCIONAMENTO));
		when(situacaoCursoDao.findAtualByCurso(d.getCurso().getId())).thenReturn(sc);
		
		
		

		DiscenteSituacao matriculado = new DiscenteSituacao(DiscenteSituacao.MATRICULADO);
		matriculado.setId(1);
		matriculado.setCodigoValor('+');
		DiscenteSituacaoCurso dscMatriculado = new DiscenteSituacaoCurso();
		dscMatriculado.setData(CalendarUtil.criarData(1,1,1998));
		dscMatriculado.setDiscenteSituacao(matriculado);
		
		when(parametroHelper.getParametroBoolean(ParametrosGerais.PERMITE_ALTERAR_MATRICULA_DISCENTE_MN_SEM_DEFESA)).thenReturn(true);
		when(discenteSituacaoDao.findByPrimaryKey(matriculado)).thenReturn(matriculado);
		when(discenteSituacaoDao.findAtualByDiscente(d.getId())).thenReturn(dscMatriculado);
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, d.getPessoa().getId())).thenReturn(d.getPessoaFisica());
		
		DiscenteSituacaoCurso situacao = new DiscenteSituacaoCurso();
		situacao.setDiscenteSituacao(situacaoMudancaNivelSemDefesa);
		
		processador.altera(d, CalendarUtil.criarData(1, 1, 1999), situacao, 
				null, null, null, d.getPessoaFisica().getNomesAbreviados(), null, null, d.getIdentificador(), d.getCorreioDiscente(), null, null, null);
	}
	
	
	//- Cadastrar Mudança de nível sem defesa para um discente que está no doutorado (Exceção).
	@Test
	public final void alterar_MudancaNivelSemDefesaDiscenteEmDoutorado_exception() throws NegocioException, DAOException{
		DiscenteSituacao situacaoMudancaNivelSemDefesa = new DiscenteSituacao(DiscenteSituacao.MUDANCA_SEM_DEFESA);
		situacaoMudancaNivelSemDefesa.setDenominacao("Mudança de Nível Sem Defesa");
		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível cadastrar a situação " + situacaoMudancaNivelSemDefesa.getDenominacao() + " para um curso de " +GrauAcademico.getDescricao(GrauAcademico.DOUTORADO)+"."));
		
		Discente d = getDiscente();
		d.setId(1);
		d.setGrauAcademico(new GrauAcademico(GrauAcademico.DOUTORADO));

		Curso c = new Curso();
		c.setId(1);
		c.setGrauAcademico(new GrauAcademico(GrauAcademico.DOUTORADO));

		d.setCurso(c);
		
		when(discenteSituacaoDao.findByPrimaryKey(situacaoMudancaNivelSemDefesa)).thenReturn(situacaoMudancaNivelSemDefesa);
		when(cursoDao.findAtivoByGrauAcademicoPrograma(GrauAcademico.DOUTORADO, d.getPrograma().getId())).thenReturn(null);
		when(dao.findByDiscente(1L)).thenReturn(d);
		
		
		DiscenteSituacao matriculado = new DiscenteSituacao(DiscenteSituacao.MATRICULADO);
		matriculado.setId(1);
		matriculado.setCodigoValor('+');
		DiscenteSituacaoCurso dscMatriculado = new DiscenteSituacaoCurso();
		dscMatriculado.setData(CalendarUtil.criarData(1,1,1999));
		dscMatriculado.setDiscenteSituacao(matriculado);
		
		when(parametroHelper.getParametroBoolean(ParametrosGerais.PERMITE_ALTERAR_MATRICULA_DISCENTE_MN_SEM_DEFESA)).thenReturn(true);
		when(discenteSituacaoDao.findByPrimaryKey(matriculado)).thenReturn(matriculado);
		when(discenteSituacaoDao.findAtualByDiscente(d.getId())).thenReturn(dscMatriculado);
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, d.getPessoa().getId())).thenReturn(d.getPessoaFisica());
		
		DiscenteSituacaoCurso situacao = new DiscenteSituacaoCurso();
		situacao.setDiscenteSituacao(situacaoMudancaNivelSemDefesa);
		
		processador.altera(d, CalendarUtil.criarData(1, 1, 1999), situacao, 
				null, null, null, d.getPessoaFisica().getNomesAbreviados(), null, null, d.getIdentificador(), d.getCorreioDiscente(), null, null, null);
	}
	
	//- Alterar uma situação do discente para uma data igual ou menor que a matrícula (Exceção).
	@Test
	public final void alterar_DataSituacaoSaidaAnteriorADataMatriculaCadastrada_exception() throws NegocioException, DAOException{
		DiscenteSituacao desligado = new DiscenteSituacao(DiscenteSituacao.DESLIGADO);
		desligado.setCodigoValor('-');
		Date dataMatricula = CalendarUtil.criarData(1, 2, 1999);
		String msgData = StringUtil.formataData(dataMatricula);
		
		exception.expect(NegocioExceptionMatcher.hasCode("Data da Situação: Deve ser maior que a data da matrícula do discente: "+msgData+"."));
		
		Discente d = getDiscente();
		d.setId(1);
		when(parametroHelper.getParametroBoolean(ParametrosGerais.PERMITE_ALTERAR_MATRICULA_DISCENTE_MN_SEM_DEFESA)).thenReturn(true);
		when(discenteSituacaoDao.findByPrimaryKey(desligado)).thenReturn(desligado);
		
		DiscenteSituacaoCurso dsc2 = new DiscenteSituacaoCurso();
		dsc2.setId(2);
		dsc2.setDiscenteSituacao(desligado);
		dsc2.setDiscente(new Discente(1L));
		dsc2.setData(CalendarUtil.criarData(1, 2, 2000));
		
		when(discenteSituacaoDao.findAtualByDiscente(d.getId())).thenReturn(dsc2);
		when(dao.findByDiscente(1L)).thenReturn(d);
		when(discenteSituacaoDao.findDataMatriculaDiscente(d.getId())).thenReturn(dataMatricula);
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, d.getPessoa().getId())).thenReturn(d.getPessoaFisica());
		
		DiscenteSituacaoCurso situacao = new DiscenteSituacaoCurso();
		situacao.setDiscenteSituacao(desligado);
		
		List<ArquivoDto> anexos = new ArrayList<>();
		ArquivoDto arquivo = new ArquivoDto();
		arquivo.setId(1);
		anexos.add(arquivo);
		
		processador.altera(d, CalendarUtil.criarData(1, 1, 1999), situacao, 
				null, null, null, d.getPessoaFisica().getNomesAbreviados(), null, null, d.getIdentificador(), d.getCorreioDiscente(), null, null, anexos);
	}

	@Test
	public final void alterar_NovaSituacaoMatriculadoComDataMenorQueAUltimaSituacaoSaida_exception() throws NegocioException, DAOException{
		Discente d = getDiscente();
		d.setId(1);
		d.getPrograma().setModalidade(new ProgramaModalidade(ProgramaModalidade.ACADEMICO));
		List<DiscenteSituacaoCurso> listaDsc = new ArrayList<DiscenteSituacaoCurso>();
		
		DiscenteSituacao dsMatriculado = new DiscenteSituacao(DiscenteSituacao.MATRICULADO);
		dsMatriculado.setCodigoValor('+');
		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível cadastrar uma situação " + dsMatriculado.getDenominacao() + " com data igual ou anterior a última data de saída do discente."));

		DiscenteSituacaoCurso dsc = new DiscenteSituacaoCurso();
		dsc.setId(1);
		dsc.setDiscenteSituacao(dsMatriculado);
		dsc.setDiscente(new Discente(2L));
		dsc.setData(CalendarUtil.criarData(1, 2, 1999));
		listaDsc.add(dsc);
		
		DiscenteSituacao discenteAbandonado = new DiscenteSituacao(DiscenteSituacao.ABANDONADO);
		discenteAbandonado.setCodigoValor('-');
		
		DiscenteSituacaoCurso dsc2 = new DiscenteSituacaoCurso();
		dsc2.setId(2);
		dsc2.setDiscenteSituacao(discenteAbandonado);
		dsc2.setDiscente(new Discente(2L));
		dsc2.setData(CalendarUtil.criarData(1, 2, 2000));
		
		listaDsc.add(dsc2);
		
		when(discenteSituacaoDao.
				findAtualByPessoaGrauPrograma(
					d.getPessoa().getId(), 
					true, 
					(d.getPrograma().getModalidade().isAcademica()?
					GrauAcademico.MESTRADO_ACADEMICO:
					GrauAcademico.MESTRADO_PROFISSIONAL),
					d.getPrograma().getId())).
							thenReturn(listaDsc);
		
		when(dao.findByDiscente(d.getId())).thenReturn(d);
		when(programaDao.isProgramaEmAssociacao(d.getPrograma().getId())).thenReturn(false);
		// Primeira data de Matrícula
		when(discenteSituacaoDao.findDataMatriculaDiscente(d.getId())).thenReturn(dsc.getData());
		// Ultima Data de Saída
		when(discenteSituacaoDao.findUltimaDataSaidaDiscente(d.getId())).thenReturn(dsc2);
		when(discenteSituacaoDao.findByPrimaryKey(dsMatriculado)).thenReturn(dsMatriculado);
		
		

		DiscenteSituacao sitAbandonado = new DiscenteSituacao(DiscenteSituacao.ABANDONADO);
		sitAbandonado.setId(1);
		sitAbandonado.setCodigoValor('+');
		DiscenteSituacaoCurso dscMatriculado = new DiscenteSituacaoCurso();
		dscMatriculado.setData(CalendarUtil.criarData(1,1,1999));
		dscMatriculado.setDiscenteSituacao(sitAbandonado);
		
		when(parametroHelper.getParametroBoolean(ParametrosGerais.PERMITE_ALTERAR_MATRICULA_DISCENTE_MN_SEM_DEFESA)).thenReturn(true);
		when(discenteSituacaoDao.findByPrimaryKey(sitAbandonado)).thenReturn(sitAbandonado);
		when(discenteSituacaoDao.findAtualByDiscente(d.getId())).thenReturn(dscMatriculado);
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, d.getPessoa().getId())).thenReturn(d.getPessoaFisica());
		
		DiscenteSituacaoCurso situacao = new DiscenteSituacaoCurso();
		situacao.setDiscenteSituacao(dsMatriculado);
		
		processador.altera(d, CalendarUtil.criarData(1, 2, 1998), situacao, null, null, null, d.getPessoaFisica().getNomesAbreviados(), null, null, 
				d.getIdentificador(), d.getCorreioDiscente(), null, null, null);
		
	}

	/*
	@Test
	public final void alterar_NovaSituacaoMatriculadoComAtualMudancaNivelSemDefesa_exception() throws NegocioException, DAOException{
		Discente d = getDiscente();
		d.setId(1);
		d.getPrograma().setModalidade(new ProgramaModalidade(ProgramaModalidade.ACADEMICO));
		List<DiscenteSituacaoCurso> listaDsc = new ArrayList<DiscenteSituacaoCurso>();
		
		DiscenteSituacao dsMatriculado = new DiscenteSituacao(DiscenteSituacao.MATRICULADO);
		dsMatriculado.setCodigoValor('+');
		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível cadastrar uma situação " + dsMatriculado.getDenominacao() + " com data igual ou anterior a última data de saída do discente."));
		//TODO
		DiscenteSituacaoCurso dsc = new DiscenteSituacaoCurso();
		dsc.setId(1);
		dsc.setDiscenteSituacao(dsMatriculado);
		dsc.setDiscente(new Discente(2L));
		dsc.setData(CalendarUtil.criarData(1, 2, 1999));
		listaDsc.add(dsc);
		
		DiscenteSituacao discenteMudancaNivelSemDefesa = new DiscenteSituacao(DiscenteSituacao.MUDANCA_SEM_DEFESA);
		discenteMudancaNivelSemDefesa.setCodigoValor('-');
		
		DiscenteSituacaoCurso dsc2 = new DiscenteSituacaoCurso();
		dsc2.setId(2);
		dsc2.setDiscenteSituacao(discenteMudancaNivelSemDefesa);
		dsc2.setDiscente(new Discente(2L));
		dsc2.setData(CalendarUtil.criarData(1, 2, 2000));
		
		listaDsc.add(dsc2);
		
		when(discenteSituacaoDao.
				findAtualByPessoaGrauPrograma(
						d.getPessoa().getId(), 
						true, 
						(d.getPrograma().getModalidade().isAcademica()?
								GrauAcademico.MESTRADO_ACADEMICO:
									GrauAcademico.MESTRADO_PROFISSIONAL),
						d.getPrograma().getId())).
		thenReturn(listaDsc);
		
		when(dao.findByDiscente(d.getId())).thenReturn(d);
		when(programaDao.isProgramaEmAssociacao(d.getPrograma().getId())).thenReturn(false);
		// Primeira data de Matrícula
		when(discenteSituacaoDao.findDataMatriculaDiscente(d.getId())).thenReturn(dsc.getData());
		// Ultima Data de Saída
		when(discenteSituacaoDao.findUltimaDataSaidaDiscente(d.getId())).thenReturn(dsc2);
		when(discenteSituacaoDao.findByPrimaryKey(dsMatriculado)).thenReturn(dsMatriculado);
		
		
		processador.altera(d, CalendarUtil.criarData(1, 2, 1998), dsMatriculado, null, null, null, null, null);
		
	}
	*/
	//- Alterar a data de matrícula de um discente de doutorado para uma data anterior a data de mudança de nível sem defesa no nível anterior (Exceção).
	/*
	@Test
	public final void alterar_MatriculaDoutoradoAcademicoAnteriorAMudancaNivelSemDefesaMestrado_exception() throws NegocioException, DAOException{
		exception.expect(NegocioExceptionMatcher.hasCode("A data da situação deve ser maior que última data registrada para a situação no nível anterior. "+
				"Caso o nível anterior não esteja listado para o ano corrente, " +
				"por favor, verifique em outros anos."));
		
		Discente d = getDiscente();
		d.setId(1);
		d.getPessoa().setPaisExpedidor(new Pais(31));
		d.getPrograma().setModalidade(new ProgramaModalidade(ProgramaModalidade.ACADEMICO));
		Curso c = new Curso(1);
		c.setGrauAcademico(new GrauAcademico(GrauAcademico.DOUTORADO));
		d.setCurso(c);
		d.setGrauAcademico(new GrauAcademico(GrauAcademico.DOUTORADO));
		
		List<DiscenteSituacaoCurso> listaDsc = new ArrayList<DiscenteSituacaoCurso>();
		DiscenteSituacaoCurso dsc = new DiscenteSituacaoCurso();
		dsc.setDiscenteSituacao(new DiscenteSituacao(DiscenteSituacao.MUDANCA_SEM_DEFESA));
		dsc.setDiscente(new Discente(2L));
		dsc.setData(CalendarUtil.criarData(1, 2, 1999));
		listaDsc.add(dsc);
		
		DiscenteSituacao ds = new DiscenteSituacao(DiscenteSituacao.MATRICULADO);
		ds.setCodigoValor('+');

		when(discenteSituacaoDao.
				findAtualByPessoaGrauPrograma(
					d.getPessoa().getId(), 
					true, 
					(d.getPrograma().getModalidade().isAcademica()?
					GrauAcademico.MESTRADO_ACADEMICO:
					GrauAcademico.MESTRADO_PROFISSIONAL),
					d.getPrograma().getId())).
							thenReturn(listaDsc);
		
		when(dao.findByDiscente(1L)).thenReturn(d);
		when(discenteSituacaoDao.findDataMatriculaDiscente(d.getId())).thenReturn(CalendarUtil.criarData(1, 1, 1999));
		when(discenteSituacaoDao.findByPrimaryKey(ds)).thenReturn(ds);
		when(discenteSituacaoDao.findByPrimaryKey(d.getPrograma())).thenReturn(d.getPrograma());
		SituacaoCurso sc = new SituacaoCurso();
		sc.setTipoSituacao(new TipoSituacao(TipoSituacao.EM_FUNCIONAMENTO));
		when(situacaoCursoDao.findAtualByCurso(d.getCurso().getId())).thenReturn(sc);
		processador.altera(d, CalendarUtil.criarData(1, 1, 1999), ds, 
				null, null, null, null, null);
	}
	*/
	/*
	@Test
	public final void alterar_MatriculaDoutoradoProfissionalAnteriorAMudancaNivelSemDefesaMestrado_exception() throws NegocioException, DAOException{
		exception.expect(NegocioExceptionMatcher.hasCode("A data da situação deve ser maior que última data registrada para a situação no nível anterior. "+
				"Caso o nível anterior não esteja listado para o ano corrente, " +
				"por favor, verifique em outros anos."));
		
		Discente d = getDiscente();
		d.setId(1);
		d.getPessoa().setPaisExpedidor(new Pais(31));
		d.getPrograma().setModalidade(new ProgramaModalidade(ProgramaModalidade.PROFISSIONAL));
		Curso c = new Curso(1);
		c.setGrauAcademico(new GrauAcademico(GrauAcademico.DOUTORADO_PROFISSIONAL));
		d.setCurso(c);
		d.setGrauAcademico(new GrauAcademico(GrauAcademico.DOUTORADO_PROFISSIONAL));
		
		List<DiscenteSituacaoCurso> listaDsc = new ArrayList<DiscenteSituacaoCurso>();
		DiscenteSituacaoCurso dsc = new DiscenteSituacaoCurso();
		dsc.setDiscenteSituacao(new DiscenteSituacao(DiscenteSituacao.MUDANCA_SEM_DEFESA));
		dsc.setDiscente(new Discente(2L));
		dsc.setData(CalendarUtil.criarData(1, 2, 1999));
		listaDsc.add(dsc);
		
		DiscenteSituacao ds = new DiscenteSituacao(DiscenteSituacao.MATRICULADO);
		ds.setCodigoValor('+');

		when(discenteSituacaoDao.
				findAtualByPessoaGrauPrograma(
					d.getPessoa().getId(), 
					true, 
					(d.getPrograma().getModalidade().isAcademica()?
					GrauAcademico.MESTRADO_ACADEMICO:
					GrauAcademico.MESTRADO_PROFISSIONAL),
					d.getPrograma().getId())).
							thenReturn(listaDsc);
		
		when(dao.findByDiscente(1L)).thenReturn(d);
		when(discenteSituacaoDao.findDataMatriculaDiscente(d.getId())).thenReturn(CalendarUtil.criarData(1, 1, 1999));
		when(discenteSituacaoDao.findByPrimaryKey(ds)).thenReturn(ds);
		when(discenteSituacaoDao.findByPrimaryKey(d.getPrograma())).thenReturn(d.getPrograma());
		SituacaoCurso sc = new SituacaoCurso();
		sc.setTipoSituacao(new TipoSituacao(TipoSituacao.EM_FUNCIONAMENTO));
		when(situacaoCursoDao.findAtualByCurso(d.getCurso().getId())).thenReturn(sc);
		
		processador.altera(d, CalendarUtil.criarData(1, 1, 1999), ds, 
				null, null, null, null, null);
	}
	*/
	@Test
	public final void alterar_CursoDesativado_exception() throws NegocioException, DAOException{
		Discente d = getDiscente();
		d.setId(1);
		d.getPrograma().setModalidade(new ProgramaModalidade(ProgramaModalidade.ACADEMICO));
		d.getCurso().getSituacaoCurso().setTipoSituacao(new TipoSituacao(TipoSituacao.DESATIVADO));
		
		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível alterar o discente, pois o curso está desativado."));
		SituacaoCurso sc = new SituacaoCurso();
		sc.setTipoSituacao(new TipoSituacao(TipoSituacao.DESATIVADO));
		when(situacaoCursoDao.findAtualByCurso(d.getCurso().getId())).thenReturn(sc);
		when(dao.findByDiscente(d.getId())).thenReturn(d);
		when(programaDao.isProgramaEmAssociacao(d.getPrograma().getId())).thenReturn(false);
		when(discenteSituacaoDao.findDataMatriculaDiscente(d.getId())).thenReturn(CalendarUtil.criarData(1, 2, 1998));
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, d.getPessoa().getId())).thenReturn(d.getPessoaFisica());
		
		DiscenteSituacaoCurso situacao = new DiscenteSituacaoCurso();
		situacao.setDiscenteSituacao(new DiscenteSituacao(DiscenteSituacao.MATRICULADO));
		
		processador.altera(d, CalendarUtil.criarData(1, 2, 1998), situacao,
				null, null, null, d.getPessoaFisica().getNomesAbreviados(), null, null, d.getIdentificador(), d.getCorreioDiscente(), null, null, null);
	}
	
	@Test
	public final void alterar_AlterarDataMatriculaDiscenteTransferidoEntreIes_exception() throws NegocioException, DAOException{
		Discente d = getDiscente();
		d.setId(1);
		d.getPrograma().setModalidade(new ProgramaModalidade(ProgramaModalidade.ACADEMICO));
		
		exception.expect(NegocioExceptionMatcher.hasCode("Não é permitido alterar a data de matrícula pois o discente realizou transferência entre Instituições de Ensino."));

		
		DiscenteSituacao dsMatriculado = new DiscenteSituacao(DiscenteSituacao.MATRICULADO);
		dsMatriculado.setCodigoValor('+');
		DiscenteSituacaoCurso dsc = new DiscenteSituacaoCurso();
		dsc.setId(1);
		dsc.setDiscenteSituacao(dsMatriculado);
		dsc.setDiscente(new Discente(2L));
		dsc.setData(CalendarUtil.criarData(1, 2, 1999));
		
		when(dao.findByDiscente(d.getId())).thenReturn(d);
		
		DiscenteIes associacao = new DiscenteIes(1,d, d.getRelacionamentoPessoa(), new ProgramaInstituicaoEnsino(1), new InstituicaoEnsino(1), 1L, CalendarUtil.criarData(1, 2, 1997), null);
		List<DiscenteIes> associacoes = new ArrayList<DiscenteIes>();
		associacoes.add(associacao);
		when(discenteIesDao.findAllByDiscente(d.getId())).thenReturn(associacoes);

		List<Long> idsIesDiscente = new ArrayList<Long>();
		idsIesDiscente.add(1L);
		
		List<ProgramaInstituicaoEnsino> programasIes = new ArrayList<ProgramaInstituicaoEnsino>();
		
		ProgramaInstituicaoEnsino piess = new ProgramaInstituicaoEnsino(1);
		piess.setPeriodoAtual(new ProgramaIesPeriodo(1, piess,  CalendarUtil.criarData(1, 2, 1997), null));
		programasIes.add(piess);
				
		when(programaInstituicaoEnsinoDao.findByIesPPG(idsIesDiscente, d.getPrograma().getId())).thenReturn(programasIes);
		
		when(discenteSituacaoDao.findDataMatriculaDiscente(d.getId())).thenReturn(CalendarUtil.criarData(1, 2, 1999));
		when(discenteSituacaoDao.findAtualByDiscente(d.getId())).thenReturn(dsc);
		when(discenteSituacaoDao.qtSituacoesByDiscente(d.getId())).thenReturn(1);
		when(discenteIesDao.qtAssociacoesByDiscente(d.getId())).thenReturn(2);
		when(discenteSituacaoDao.findByPrimaryKey(dsMatriculado)).thenReturn(dsMatriculado);
		when(programaDao.isProgramaEmAssociacao(d.getPrograma().getId())).thenReturn(true);
		when(discenteSituacaoDao.findByPrimaryKey(d.getPrograma())).thenReturn(d.getPrograma());
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, d.getPessoa().getId())).thenReturn(d.getPessoaFisica());
		
		DiscenteSituacaoCurso situacao = new DiscenteSituacaoCurso();
		situacao.setDiscenteSituacao(new DiscenteSituacao(DiscenteSituacao.MATRICULADO));
		
		processador.altera(d, CalendarUtil.criarData(1, 2, 1997), situacao, null, null, null, d.getPessoaFisica().getNomesAbreviados(), null, null,
				d.getIdentificador(), d.getCorreioDiscente(), null, null, null);
	}
	
	@Ignore
	@Test
	public final void alterar_OrientacoesParaDiscenteGraduacao_exception() throws NegocioException, DAOException{
		DiscenteSituacao ds = new DiscenteSituacao(DiscenteSituacao.MATRICULADO);
		Discente discente = getDiscente();
		
		discente.setCurso(null);
		discente.setGrauAcademico(new GrauAcademico(GrauAcademico.BACHARELADO));
		
		List<Orientacao> orientadores = new ArrayList<>();
		
		Orientacao o1 = new Orientacao();
		
		orientadores.add(o1);
		when(dao.findByDiscente(discente.getId())).thenReturn(discente);
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, discente.getPessoaFisica().getId())).thenReturn(discente.getPessoaFisica());
		
		exception.expect(NegocioExceptionMatcher.hasCode("Discente no nível de 'GRADUAÇÃO' não podem possuir orientador."));
		
		DiscenteSituacaoCurso situacao = new DiscenteSituacaoCurso();
		situacao.setDiscenteSituacao(ds);
		
		List<ArquivoDto> anexos = new ArrayList<>();
		
		processador.altera(discente, CalendarUtil.criarData(1, 1, 1999), situacao,  null, orientadores, null, discente.getPessoaFisica().getNomesAbreviados(), null, null, discente.getIdentificador(), discente.getPessoaFisica().getCorreioEletronico(), null, null, anexos);
	}
	
	@Ignore
	@Test
	public final void alterar_DiscenteGraduacaoAssociadoACurso_exception() throws NegocioException, DAOException{
		DiscenteSituacao ds = new DiscenteSituacao(DiscenteSituacao.MATRICULADO);
		Discente discente = getDiscente();
		
		discente.setCurso(new Curso(1));
		discente.setGrauAcademico(new GrauAcademico(GrauAcademico.BACHARELADO));
		
		List<Orientacao> orientadores = new ArrayList<>();
		
		when(dao.findByDiscente(discente.getId())).thenReturn(discente);
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, discente.getPessoaFisica().getId())).thenReturn(discente.getPessoaFisica());
		
		exception.expect(NegocioExceptionMatcher.hasCode("Discente no nível de 'GRADUAÇÃO' não podem possuir associação com cursos do programa."));
		
		DiscenteSituacaoCurso situacao = new DiscenteSituacaoCurso();
		situacao.setDiscenteSituacao(ds);
		
		processador.altera(discente, CalendarUtil.criarData(1, 1, 1999), situacao,  null, orientadores, null, discente.getPessoaFisica().getNomesAbreviados(), null, null, discente.getIdentificador(), discente.getPessoaFisica().getCorreioEletronico(), null, null, null);
	}
	
	@Ignore
	@Test
	public final void alterar_DiscenteRemoverOrientadorAssociadoTCC_exception() throws NegocioException, DAOException{
		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível realizar a remoção do orientador associado ao trabalho de conclusão do discente."));
		DiscenteSituacao ds = new DiscenteSituacao(DiscenteSituacao.TITULADO);
		ds.setCodigoValor('-');
		
		Discente discente = getDiscente();
		discente.setPrograma(new Programa(1));
		Orientacao ori = new Orientacao(1);
		ori.setDiscente(discente);
		ori.setRelacionamentoOrientador(new RelacionamentoPessoa(2));
		
		List<Orientacao> orientacoesRemovidas = new ArrayList<Orientacao>();
		orientacoesRemovidas.add(ori);

		TrabalhoConclusaoOrientador tcOrient = new TrabalhoConclusaoOrientador(1, new TrabalhoConclusao(), new RelacionamentoPessoa(1),  ori, true);
		
		
		DiscenteSituacaoCurso sitAtual = new DiscenteSituacaoCurso();
		sitAtual.setId(1);
		sitAtual.setData(CalendarUtil.criarData(1, 1, 1999));
		sitAtual.setDiscenteSituacao(ds);
		
		when(dao.findByDiscente(discente.getId())).thenReturn(discente);
		when(discenteSituacaoDao.findAtualByDiscente(discente.getId())).thenReturn(sitAtual);
		when(trabalhoConclusaoOrientadorDao.findByDiscente(discente.getId())).thenReturn(tcOrient);
		when(discenteSituacaoDao.findByPrimaryKey(ds)).thenReturn(ds);
		when(discenteSituacaoDao.findDataMatriculaDiscente(discente.getId())).thenReturn(CalendarUtil.criarData(1,1,1998));
		when(programaDao.isProgramaEmAssociacao(discente.getPrograma().getId())).thenReturn(false);
		when(discenteSituacaoDao.findByPrimaryKey(discente.getPrograma())).thenReturn(discente.getPrograma());
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, discente.getPessoa().getId())).thenReturn(discente.getPessoaFisica());
		
		DiscenteSituacaoCurso situacao = new DiscenteSituacaoCurso();
		situacao.setDiscenteSituacao(ds);
		
		processador.altera(discente, CalendarUtil.criarData(1, 1, 1999), situacao,  null, null, orientacoesRemovidas, discente.getPessoaFisica().getNomesAbreviados(),
				null, null, discente.getIdentificador(), discente.getCorreioDiscente(), null, null, null);
	}
	
	
	@Ignore
	@Test
	public final void cadastro_DiscenteConcomitanteParticipanteExterno_exception() throws NegocioException, DAOException{
		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível realizar o cadastro, pois essa pessoa já está cadastrada como participante externo no programa."));
		
		Discente d = getDiscente();
		
		Date dataMatricula = CalendarUtil.criarData(1, 1, 2000);
		List<Curso> cursos = new ArrayList<Curso>();
		cursos.add(d.getCurso());
		
		when(programaDao.isProgramaEmAssociacao(d.getPrograma().getId())).thenReturn(false);
		when(cursoDao.findByPrograma(d.getPrograma().getId())).thenReturn(cursos);
		
		List<Pair<Date,Date>> datasNoPPG = new ArrayList<Pair<Date, Date>>();
		Pair<Date, Date> parData = new Pair<Date, Date>(CalendarUtil.criarData(1, 1, 1999), CalendarUtil.criarData(1, 1, 2001));
		datasNoPPG.add(parData);
		
		when(participanteDao.findDatasNoPrograma(0, d.getPessoa().getId(), d.getPrograma().getId())).thenReturn(datasNoPPG);
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, d.getPessoa().getId())).thenReturn(d.getPessoaFisica());
		
		processador.cadastra(d, dataMatricula, null, null, null, null, null, null);
	}
	
	@Ignore
	@Test
	public final void cadastro_DiscenteConcomitanteDocente_exception() throws NegocioException, DAOException{
		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível realizar o cadastro, pois essa pessoa já está cadastrada como docente no programa."));
		Discente d = getDiscente();
		
		Date dataMatricula = CalendarUtil.criarData(1, 1, 2000);
		List<Curso> cursos = new ArrayList<Curso>();
		cursos.add(d.getCurso());
		
		when(programaDao.isProgramaEmAssociacao(d.getPrograma().getId())).thenReturn(false);
		when(cursoDao.findByPrograma(d.getPrograma().getId())).thenReturn(cursos);
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, d.getPessoa().getId())).thenReturn(d.getPessoaFisica());
		
		List<Pair<Date,Date>> datasNoPPG = new ArrayList<Pair<Date, Date>>();
		Pair<Date, Date> parData = new Pair<Date, Date>(CalendarUtil.criarData(1, 1, 1999), CalendarUtil.criarData(1, 1, 2001));
		datasNoPPG.add(parData);
		
		when(docenteDao.findDatasNoPrograma(0, d.getPessoa().getId(), d.getPrograma().getId())).thenReturn(datasNoPPG);
		processador.cadastra(d, dataMatricula, null, null, null, null, null, null);
	}

	@Ignore
	@Test
	public final void cadastro_discenteConcomitantePosDoc_exception() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível realizar o cadastro, pois essa pessoa já está cadastrada como Pós-Doc no programa."));

		Discente d = getDiscente();
		Date dataMatricula = CalendarUtil.criarData(1, 1, 2000);

		List<Pair<Date, Date>> parDatasVinculoPosDoc = new ArrayList<>();
		parDatasVinculoPosDoc.add(new Pair<Date, Date>(CalendarUtil.criarData(1, 1, 2017), null));

		when(posDocVinculoDao.findByProgramaPessoa(d.getPessoa().getId(), d.getPrograma().getId())).thenReturn(parDatasVinculoPosDoc);
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, d.getPessoa().getId())).thenReturn(d.getPessoaFisica());

		processador.cadastra(d, dataMatricula, null, null, null, null, null, null);
	}
	
	@Ignore
	@Test
	public final void cadastro_DiscenteDataMatriculaPosteriorAtual_exception() throws NegocioException, DAOException{
		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível realizar o cadastro, pois a data de matricula é superior a data atual."));
		Date dataAtual = new Date();
		Calendar c = Calendar.getInstance();
		c.setTime(dataAtual);
		c.add(Calendar.DAY_OF_MONTH, 1);
		Discente d = getDiscente();
		Date dataMatricula = c.getTime();
		List<Curso> cursos = new ArrayList<Curso>();
		cursos.add(d.getCurso());
		when(programaDao.isProgramaEmAssociacao(d.getPrograma().getId())).thenReturn(false);
		when(cursoDao.findByPrograma(d.getPrograma().getId())).thenReturn(cursos);
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, d.getPessoa().getId())).thenReturn(d.getPessoaFisica());
		
		processador.cadastra(d, dataMatricula, null, null, null, null, null, null);
	}
	
	@Test
	public final void remover_SacFechado_exception() throws NegocioException, DAOException{
		exception.expect(NegocioExceptionMatcher.hasCode("O discente não pôde ser removido, pois o SAC (Sistema de Acompanhamento de Concessões) encontra-se fechado."));

		Discente d = getDiscente();
		
		d.getAssociacaoIesDiscenteAtual().setIdDiscenteLegado(1L);
		d.getAssociacaoIesDiscenteAtual().getRelacionamento().setId(1);
		DadosBolsaDTO dadosBolsa = getDadosBolsaDTO();
		when(servicoDiscenteLegado.isSacFechado(d)).thenReturn(true);
		when(bolsaServiceHelper.populaDadosBolsaPagamentos(any(DiscenteLegado.class), eq(d.getPessoa().getDsIdentificadorRegistrado()), eq(d.getId()))).thenReturn(dadosBolsa);
		
		processador.removerDiscente(d);
		
	}
	
	@Test
	public final void remover_DiscentePossuiBolsaAssociada_exception() throws NegocioException, DAOException{
		exception.expect(NegocioExceptionMatcher.hasCode("O discente não pôde ser removido, pois possui bolsa(s) associada(s)."));

		Discente d = getDiscente();
		
		d.getAssociacaoIesDiscenteAtual().setIdDiscenteLegado(1L);
		d.getAssociacaoIesDiscenteAtual().getRelacionamento().setId(1);
		d.getPessoa().setDsIdentificadorRegistrado("1");
		List<PessoaBolsaLegado> bolsas = new ArrayList<PessoaBolsaLegado>();
		bolsas.add(new PessoaBolsaLegado());
		
		DadosBolsaDTO dadosBolsa = getDadosBolsaDTO();
		
		when(discenteLegadoDao.findBolsasDiscenteLegadoSituacao(d.getId(), true, null)).thenReturn(bolsas);
		when(discenteLegadoDao.findBolsasDeclaratorias(d.getId(), true, null)).thenReturn(bolsas);
		when(bolsaServiceHelper.populaDadosBolsaPagamentos(any(DiscenteLegado.class), eq(d.getPessoa().getDsIdentificadorRegistrado()), eq(d.getId()))).thenReturn(dadosBolsa);
		when(discenteBolsaDeclaratoriaDao.findBolsasByDiscenteToView(d.getId())).thenReturn(getDadosBolsaDeclaratorias());
		
		processador.removerDiscente(d);
		
	}
	
	@Test
	public final void remover_DiscentePossuiBolsaCapesAssociada_exception() throws NegocioException, DAOException{
		exception.expect(NegocioExceptionMatcher.hasCode("O discente não pôde ser removido, pois possui bolsa(s) associada(s)."));

		Discente d = getDiscente();
		
		d.getAssociacaoIesDiscenteAtual().setIdDiscenteLegado(1L);
		d.getAssociacaoIesDiscenteAtual().getRelacionamento().setId(1);
		
		d.getPessoa().setDsIdentificadorRegistrado("1");
		List<PessoaBolsaLegado> bolsas = new ArrayList<PessoaBolsaLegado>();
		
		DadosBolsaDTO dadosBolsa = getDadosBolsaDTO();
		BolsaScbaDTO bolsaScbaDTO = new BolsaScbaDTO();
		bolsaScbaDTO.setIdDiscente(1L);
		dadosBolsa.getBolsasScbaDTO().add(bolsaScbaDTO);
		
		when(discenteLegadoDao.findBolsasDiscenteLegadoSituacao(d.getId(), true, 'A')).thenReturn(bolsas);
		
		when(discenteLegadoDao.findBolsasDeclaratorias(d.getId(), true, null)).thenReturn(bolsas);
		when(discenteBolsaDeclaratoriaDao.findBolsasByDiscenteToView(d.getId())).thenReturn(new ArrayList<DiscenteBolsaDeclaratoria>());
		when(bolsaServiceHelper.populaDadosBolsaPagamentos(any(DiscenteLegado.class), eq(d.getPessoa().getDsIdentificadorRegistrado()), eq(d.getId()))).thenReturn(dadosBolsa);
		when(discenteBolsaDeclaratoriaDao.findBolsasByDiscenteToView(d.getId())).thenReturn(new ArrayList<DiscenteBolsaDeclaratoria>());
		
		processador.removerDiscente(d);
		
	}
	@Test
	public final void remover_DiscentePossuiReferenciaProducaoIntelectual_exception() throws NegocioException, DAOException{
		exception.expect(NegocioExceptionMatcher.hasCode("O discente não pôde ser removido, pois possui referência com alguma produção intelectual no ano atual ou em outros anos."));
		
		Discente d = getDiscente();
		
		d.getAssociacaoIesDiscenteAtual().setIdDiscenteLegado(1L);
		d.getAssociacaoIesDiscenteAtual().getRelacionamento().setId(1);
		List<PessoaBolsaLegado> bolsas = new ArrayList<PessoaBolsaLegado>();
		bolsas.add(new PessoaBolsaLegado());
		DadosBolsaDTO dadosBolsa = getDadosBolsaDTO();
		
		List<AutorProducao> producoes = new ArrayList<AutorProducao>();
		producoes.add(new AutorProducao());
		
		when(dao.existeOutroDiscente(0, d.getRelacionamentoPessoa().getId(), d.getPrograma().getId(), false)).thenReturn(false);
		when(autorProducaoDao.existeAutorAlgumaProducao(d.getPessoa().getId(), d.getPrograma().getId())).thenReturn(true);
		when(bolsaServiceHelper.populaDadosBolsaPagamentos(any(DiscenteLegado.class), eq(d.getPessoa().getDsIdentificadorRegistrado()), eq(d.getId()))).thenReturn(dadosBolsa);
		when(autorProducaoDao.findByRelacionamentoPrograma(d.getRelacionamentoPessoa().getId(), d.getPrograma().getId())).thenReturn(producoes);
		
		processador.removerDiscente(d);
		
	}
	
	@Test
	public final void remover_DiscentePossuiReferenciaProjetoPesquisa_exception() throws NegocioException, DAOException{
		exception.expect(NegocioExceptionMatcher.hasCode("O discente não pôde ser removido, pois possui referência(s) com projeto(s) de pesquisa no ano atual ou em outros anos."));
		
		Discente d = getDiscente();
		
		d.getAssociacaoIesDiscenteAtual().setIdDiscenteLegado(1L);
		d.getAssociacaoIesDiscenteAtual().getRelacionamento().setId(1);
		List<PessoaBolsaLegado> bolsas = new ArrayList<PessoaBolsaLegado>();
		bolsas.add(new PessoaBolsaLegado());
		DadosBolsaDTO dadosBolsa = getDadosBolsaDTO();
		
		when(membroProjetoDao.findQtdParticipacaoByCategoriaPrograma(d.getId(), 0, 0, 0, 0)).thenReturn(1L);
		when(bolsaServiceHelper.populaDadosBolsaPagamentos(any(DiscenteLegado.class), eq(d.getPessoa().getDsIdentificadorRegistrado()), eq(d.getId()))).thenReturn(dadosBolsa);
		
		processador.removerDiscente(d);
		
	}
	
	@Test
	public final void remover_DiscentePossuiReferenciaBancaExaminadora_exception() throws NegocioException, DAOException{
		exception.expect(NegocioExceptionMatcher.hasCode("O discente não pôde ser removido, pois possui referência(s) com banca(s) de trabalho de conclusão no ano atual ou em outros anos."));
		
		Discente d = getDiscente();
		
		d.getAssociacaoIesDiscenteAtual().setIdDiscenteLegado(1L);
		d.getAssociacaoIesDiscenteAtual().getRelacionamento().setId(1);
		List<PessoaBolsaLegado> bolsas = new ArrayList<PessoaBolsaLegado>();
		bolsas.add(new PessoaBolsaLegado());
		DadosBolsaDTO dadosBolsa = getDadosBolsaDTO();
		
		when(bancaExaminadoraDao.findQtdParticipacaoByCategoriaPrograma(d.getId(), 0, 0, 0, 0)).thenReturn(1L);
		when(bolsaServiceHelper.populaDadosBolsaPagamentos(any(DiscenteLegado.class), eq(d.getPessoa().getDsIdentificadorRegistrado()), eq(d.getId()))).thenReturn(dadosBolsa);
		
		processador.removerDiscente(d);
		
	}
	
	@Test
	public final void remover_DiscentePossuiReferenciaTurma_exception() throws NegocioException, DAOException{
		exception.expect(NegocioExceptionMatcher.hasCode("O discente não pôde ser removido, pois possui referência(s) com turma(s) no programa no ano atual ou em outros anos."));
		
		Discente d = getDiscente();
		
		d.getAssociacaoIesDiscenteAtual().setIdDiscenteLegado(1L);
		d.getAssociacaoIesDiscenteAtual().getRelacionamento().setId(1);
		List<PessoaBolsaLegado> bolsas = new ArrayList<PessoaBolsaLegado>();
		bolsas.add(new PessoaBolsaLegado());
		DadosBolsaDTO dadosBolsa = getDadosBolsaDTO();
		
		when(docenteTurmaDao.findQtdParticipacaoByCategoriaPrograma(d.getId(), 0, 0, 0, 0)).thenReturn(1L);
		when(bolsaServiceHelper.populaDadosBolsaPagamentos(any(DiscenteLegado.class), eq(d.getPessoa().getDsIdentificadorRegistrado()), eq(d.getId()))).thenReturn(dadosBolsa);

		processador.removerDiscente(d);
	}
	
	@Test
	public final void remover_DiscentePossuiTrabalho_exception() throws NegocioException, DAOException{
		exception.expect(NegocioExceptionMatcher.hasCode("O discente não pôde ser removido, pois está associado a algum trabalho de conclusão no ano atual ou em outros anos."));
		
		Discente d = getDiscente();
		
		d.getAssociacaoIesDiscenteAtual().setIdDiscenteLegado(1L);
		d.getAssociacaoIesDiscenteAtual().getRelacionamento().setId(1);
		List<PessoaBolsaLegado> bolsas = new ArrayList<PessoaBolsaLegado>();
		bolsas.add(new PessoaBolsaLegado());
		DadosBolsaDTO dadosBolsa = getDadosBolsaDTO();
		
		when(trabalhoConclusaoDao.possuiTrabalho(d.getId())).thenReturn(true);
		when(bolsaServiceHelper.populaDadosBolsaPagamentos(any(DiscenteLegado.class), eq(d.getPessoa().getDsIdentificadorRegistrado()), eq(d.getId()))).thenReturn(dadosBolsa);
		
		processador.removerDiscente(d);
	}
	
	
	@Test
	public final void transferir_DiscenteComAMesmaIES_exception() throws NegocioException, DAOException{
		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível cadastrar uma nova associação com a mesma instituição de ensino."));
		
		Discente discente = getDiscente();
		discente.setId(1);
		
		InstituicaoEnsino ies = new InstituicaoEnsino(1);
		
		DiscenteIes dIes = new DiscenteIes(1, discente, new RelacionamentoPessoa(1), new ProgramaInstituicaoEnsino(1), ies, 1L, CalendarUtil.criarData(1, 1, 2000), null);
		
		when(discenteIesDao.findAtualByDiscente(1)).thenReturn(dIes);
		
		processador.adicionarAssociacaoDiscenteIes(discente, ies, CalendarUtil.criarData(1, 1, 2001));
	}
	
	@Test
	public final void transferir_DiscenteComSituacaoSaida_exception() throws NegocioException, DAOException{
		
		Discente discente = getDiscente();
		discente.setId(1);
		
		DiscenteSituacaoCurso dsc = new DiscenteSituacaoCurso();
		dsc.setId(1);
		dsc.setDiscenteSituacao(new DiscenteSituacao(DiscenteSituacao.ABANDONADO));
		dsc.getDiscenteSituacao().setCodigoValor('-');

		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível realizar transferências de instituição para discentes na situação '"+dsc.getDiscenteSituacao().getDenominacao()+"'."));
		
		InstituicaoEnsino ies = new InstituicaoEnsino(1);
		
		DiscenteIes dIes = new DiscenteIes(1, discente, new RelacionamentoPessoa(1), new ProgramaInstituicaoEnsino(1), ies, 1L, CalendarUtil.criarData(1, 1, 2000), null);
		
		when(discenteIesDao.findAtualByDiscente(1)).thenReturn(dIes);
		when(discenteSituacaoDao.findAtualByDiscente(discente.getId())).thenReturn(dsc);
		
		processador.adicionarAssociacaoDiscenteIes(discente, new InstituicaoEnsino(2), CalendarUtil.criarData(1, 1, 2000));
	}
	
	@Test
	public final void transferir_DiscenteDataTransferenciaIgualOuMenorUltimaAssociacao_exception() throws NegocioException, DAOException{
		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível associar uma nova Instituição para o discente com data anterior ou igual à última associação cadastrada."));
		
		Discente discente = getDiscente();
		discente.setId(1);
		
		
		DiscenteSituacaoCurso dsc = new DiscenteSituacaoCurso();
		dsc.setId(1);
		dsc.setDiscenteSituacao(new DiscenteSituacao(DiscenteSituacao.MATRICULADO));
		dsc.getDiscenteSituacao().setCodigoValor('+');
		
		InstituicaoEnsino ies = new InstituicaoEnsino(1);
		
		DiscenteIes dIes = new DiscenteIes(1, discente, new RelacionamentoPessoa(1), new ProgramaInstituicaoEnsino(1), ies, 1L, CalendarUtil.criarData(1, 1, 2000), null);
		
		when(discenteIesDao.findAtualByDiscente(1)).thenReturn(dIes);
		when(discenteSituacaoDao.findAtualByDiscente(discente.getId())).thenReturn(dsc);
		
		processador.adicionarAssociacaoDiscenteIes(discente, new InstituicaoEnsino(2), CalendarUtil.criarData(1, 1, 2000));
	}
	
	public final void transferir_InstituicaoEnsinoNaoAtivaNoPPG_exception() throws NegocioException, DAOException{
		exception.expect(NegocioExceptionMatcher.hasCode("Não existe associação ativa da Instituição de Ensino informada com o Programa."));
		
		Discente discente = getDiscente();
		discente.setId(1);
		
		
		DiscenteSituacaoCurso dsc = new DiscenteSituacaoCurso();
		dsc.setId(1);
		dsc.setDiscenteSituacao(new DiscenteSituacao(DiscenteSituacao.MATRICULADO));
		dsc.getDiscenteSituacao().setCodigoValor('+');
		
		InstituicaoEnsino ies = new InstituicaoEnsino(1);
		
		DiscenteIes dIes = new DiscenteIes(1, discente, new RelacionamentoPessoa(1), new ProgramaInstituicaoEnsino(1), ies, 1L, CalendarUtil.criarData(1, 1, 2000), null);
		
		when(discenteIesDao.findAtualByDiscente(1)).thenReturn(dIes);
		when(discenteSituacaoDao.findAtualByDiscente(discente.getId())).thenReturn(dsc);
		when(programaInstituicaoEnsinoDao.findAtivoByProgramaInstituicaoEnsino(ies.getId(), discente.getPrograma().getId())).thenReturn(null);
		processador.adicionarAssociacaoDiscenteIes(discente, new InstituicaoEnsino(2), CalendarUtil.criarData(1, 1, 2001));
	}
	
	@Test
	public final void transferir_DataTransferenciaNaoContidaPeriodoIesPPG_exception() throws NegocioException, DAOException{
		exception.expect(NegocioExceptionMatcher.hasCode("A data informada não está contida no período de associação da Instituição de Ensino no Programa."));
		
		Discente discente = getDiscente();
		discente.setId(1);
		
		DiscenteSituacaoCurso dsc = new DiscenteSituacaoCurso();
		dsc.setId(1);
		dsc.setDiscenteSituacao(new DiscenteSituacao(DiscenteSituacao.MATRICULADO));
		dsc.getDiscenteSituacao().setCodigoValor('+');
		
		InstituicaoEnsino ies = new InstituicaoEnsino(1);
		
		DiscenteIes dIes = new DiscenteIes(1, discente, new RelacionamentoPessoa(1), new ProgramaInstituicaoEnsino(1), ies, 1L, CalendarUtil.criarData(1, 1, 2000), null);
		
		when(discenteIesDao.findAtualByDiscente(1)).thenReturn(dIes);
		when(discenteSituacaoDao.findAtualByDiscente(discente.getId())).thenReturn(dsc);
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, discente.getPessoa().getId())).thenReturn(discente.getPessoaFisica());
		
		ProgramaInstituicaoEnsino pies = new ProgramaInstituicaoEnsino(1);
		pies.setId(1);
		pies.setInstituicaoEnsino(new InstituicaoEnsino(2));
		pies.setPrograma(discente.getPrograma());
		ProgramaIesPeriodo periodo = new ProgramaIesPeriodo(1, pies, CalendarUtil.criarData(1, 2, 2001), null);
		pies.setPeriodoAtual(periodo);
		
		when(programaInstituicaoEnsinoDao.findAtivoByProgramaInstituicaoEnsino(pies.getInstituicaoEnsino().getId(), discente.getPrograma().getId())).thenReturn(pies);
		
		processador.adicionarAssociacaoDiscenteIes(discente, new InstituicaoEnsino(2), CalendarUtil.criarData(1, 1, 2001));
	}
	
	@Test
	public final void transferir_DiscenteGraduacao_exception() throws NegocioException, DAOException{
		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível transferir um discente com nível de 'GRADUAÇÃO'"));
		
		Discente discente = getDiscente();
		discente.setId(1);
		discente.setCurso(null);
		discente.setGrauAcademico(new GrauAcademico(GrauAcademico.BACHARELADO));
		
		when(dao.findByDiscente(discente.getId())).thenReturn(discente);
		
		DiscenteSituacaoCurso dsc = new DiscenteSituacaoCurso();
		dsc.setId(1);
		dsc.setDiscenteSituacao(new DiscenteSituacao(DiscenteSituacao.MATRICULADO));
		dsc.getDiscenteSituacao().setCodigoValor('+');
		
		InstituicaoEnsino ies = new InstituicaoEnsino(1);
		
		DiscenteIes dIes = new DiscenteIes(1, discente, new RelacionamentoPessoa(1), new ProgramaInstituicaoEnsino(1), ies, 1L, CalendarUtil.criarData(1, 1, 2000), null);
		
		when(discenteIesDao.findAtualByDiscente(1)).thenReturn(dIes);
		when(discenteSituacaoDao.findAtualByDiscente(discente.getId())).thenReturn(dsc);
		
		ProgramaInstituicaoEnsino pies = new ProgramaInstituicaoEnsino(1);
		pies.setId(1);
		pies.setInstituicaoEnsino(new InstituicaoEnsino(2));
		pies.setPrograma(discente.getPrograma());
		ProgramaIesPeriodo periodo = new ProgramaIesPeriodo(1, pies, CalendarUtil.criarData(1, 1, 2001), null);
		pies.setPeriodoAtual(periodo);
		
		when(programaInstituicaoEnsinoDao.findAtivoByProgramaInstituicaoEnsino(pies.getInstituicaoEnsino().getId(), discente.getPrograma().getId())).thenReturn(pies);
		
		processador.adicionarAssociacaoDiscenteIes(discente, new InstituicaoEnsino(2), CalendarUtil.criarData(1, 1, 2001));
	}
	
	@Test
	public final void transferir_DiscenteEmCursoDesativado_exception() throws NegocioException, DAOException{
		exception.expect(NegocioExceptionMatcher.hasCode("Não é possível alterar o discente, pois o curso está desativado."));
		
		Discente discente = getDiscente();
		discente.setId(1);
		
		when(dao.findByDiscente(discente.getId())).thenReturn(discente);
		
		DiscenteSituacaoCurso dsc = new DiscenteSituacaoCurso();
		dsc.setId(1);
		dsc.setDiscenteSituacao(new DiscenteSituacao(DiscenteSituacao.MATRICULADO));
		dsc.getDiscenteSituacao().setCodigoValor('+');
		
		InstituicaoEnsino ies = new InstituicaoEnsino(1);
		
		DiscenteIes dIes = new DiscenteIes(1, discente, new RelacionamentoPessoa(1), new ProgramaInstituicaoEnsino(1), ies, 1L, CalendarUtil.criarData(1, 1, 2000), null);
		
		when(discenteIesDao.findAtualByDiscente(1)).thenReturn(dIes);
		when(discenteSituacaoDao.findAtualByDiscente(discente.getId())).thenReturn(dsc);
		
		ProgramaInstituicaoEnsino pies = new ProgramaInstituicaoEnsino(1);
		pies.setId(1);
		pies.setInstituicaoEnsino(new InstituicaoEnsino(2));
		pies.setPrograma(discente.getPrograma());
		ProgramaIesPeriodo periodo = new ProgramaIesPeriodo(1, pies, CalendarUtil.criarData(1, 1, 2001), null);
		pies.setPeriodoAtual(periodo);
		
		when(programaInstituicaoEnsinoDao.findAtivoByProgramaInstituicaoEnsino(pies.getInstituicaoEnsino().getId(), discente.getPrograma().getId())).thenReturn(pies);
		
		SituacaoCurso situacaoDesativado = new SituacaoCurso();
		situacaoDesativado.setId(1);
		situacaoDesativado.setTipoSituacao(new TipoSituacao(TipoSituacao.DESATIVADO));
		
		when(situacaoCursoDao.findAtualByCurso(discente.getCurso().getId())).thenReturn(situacaoDesativado);
		
		processador.adicionarAssociacaoDiscenteIes(discente, new InstituicaoEnsino(2), CalendarUtil.criarData(1, 1, 2001));
	}
}
