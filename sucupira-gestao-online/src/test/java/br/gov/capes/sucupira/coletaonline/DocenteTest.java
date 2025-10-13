package br.gov.capes.sucupira.coletaonline;

import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.junit.Ignore;
import org.junit.Test;
import org.mockito.Mock;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.teste.AbstractSucupiraTeste;
import br.gov.capes.arq.teste.NegocioExceptionMatcher;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.corporativo.dao.AreaConhecimentoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.InstituicaoEnsinoDao;
import br.gov.capes.corporativo.dao.PaisDao;
import br.gov.capes.corporativo.dao.PapelPessoaDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dao.PessoaFisicaDao;
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dao.TituloPessoaFisicaDao;
import br.gov.capes.corporativo.dao.VinculoEmpregoDao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RacaCor;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.corporativo.dominio.VinculoEmprego;
import br.gov.capes.corporativo.validador.PessoaFisicaValidador;
import br.gov.capes.corporativo.validador.TitulacaoValidador;
import br.gov.capes.sucupira.coletaonline.dao.AutorProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.BancaExaminadoraDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteAfastamentoDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteRelacionamentoCategoriaDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteTurmaDao;
import br.gov.capes.sucupira.coletaonline.dao.MembroProjetoDao;
import br.gov.capes.sucupira.coletaonline.dao.OrientacaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocVinculoDao;
import br.gov.capes.sucupira.coletaonline.dao.QuantitativoDocenteDao;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacaoCurso;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteIes;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteRelacionamentoCategoria;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacaoParticipanteExterno;
import br.gov.capes.sucupira.coletaonline.validador.DocenteValidador;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaMinterDinterDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaIesPeriodo;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

public class DocenteTest  extends AbstractSucupiraTeste {
	
	@Mock
	private CoordenadorProgramaDao coordenadorProgramaDao;
	
	@Mock
	private DocenteDao daoDocente;
	
	@Mock
	private PapelPessoaDao daoPapelPessoa;	
	
	@Mock
	private OrientacaoDao daoDiscenteOrientador;
	
	@Mock
	private RelacionamentoPessoaDao daoRelPessoa;
	
	@Mock
	private QuantitativoDocenteDao daoQuantitativo;
	
	@Mock
	private DocenteRelacionamentoCategoriaDao daoDocenteRelCategoria;
	
	@Mock
	private DocenteAfastamentoDao daoDocenteAfastamento;
	
	@Mock
	private AutorProducaoDao daoAutorProducao;
	
	@Mock
	private DiscenteDao discenteDao;
	
	@Mock
	private ParticipanteExternoDao participanteDao;
	
	@Mock
	private ProgramaDao programaDao;
	
	@Mock
	private PosDocVinculoDao posDocVinculoDao;
	
	@Mock
	private ProgramaInstituicaoEnsinoDao programaInstituicaoEnsinoDao;
	
	@Mock
	private RelacionamentoPessoaDao relPessoaDao;
	
	@Mock
	private AutorProducaoDao autorProducaoDao;
	
	@Mock
	private IdentificadorRegistradoDao daoIdentificadorRegistrado;
	
	@Mock
	private MembroProjetoDao membroProjetoDao;
	
	@Mock
	private PessoaDao pessoaDao;
	
	@Mock
	private BancaExaminadoraDao bancaDao;
	
	@Mock
	private VinculoEmpregoDao vinculoDao;
	
	@Mock
	private DocenteTurmaDao docenteTurmaDao;
	
	@Mock
	private OrientacaoDao orientacaoDao;
	
	@Mock
	private PaisDao daoPais;

	@Mock
	private PessoaFisicaDao daoPessoaFisica;
	
	@Mock
	private InstituicaoEnsinoDao daoIes;
	
	@Mock
	private AreaConhecimentoDao daoAreaConhecimento;
	
	@Mock
	private TituloPessoaFisicaDao titulacaoDao;
	
	@Mock
	private ProgramaMinterDinterDao minterDinterDao;
	
	
	private PessoaFisicaValidador validadorPessoa;
	
	private TitulacaoValidador validadorTitulacao;
	
	private DocenteValidador validadorDocente;
	

	@Override
	public void inicializaProcessador() {
		validadorPessoa = new PessoaFisicaValidador(daoPais, daoPessoaFisica, daoIdentificadorRegistrado);
		
		validadorTitulacao = new TitulacaoValidador(daoIes, daoAreaConhecimento, titulacaoDao);
		
		validadorDocente = new DocenteValidador(validadorPessoa, validadorTitulacao,
				coordenadorProgramaDao, autorProducaoDao, membroProjetoDao, bancaDao,
				programaDao, pessoaDao, daoDocente, discenteDao, posDocVinculoDao,
				participanteDao, daoDocenteRelCategoria, vinculoDao, docenteTurmaDao,
				orientacaoDao, minterDinterDao);
	}

	@Override
	public void inicializaDao() {
		
	}
	
	private Docente getDocente() {
		Docente docente = new Docente(1);
		
		docente.setRelacionamentoPessoa(new RelacionamentoPessoa(1));
		docente.setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino(1));
		docente.getProgramaInstituicaoEnsino().setPrograma(new Programa(1l));
		docente.getProgramaInstituicaoEnsino().setInstituicaoEnsino(new InstituicaoEnsino(1l));
		docente.getProgramaInstituicaoEnsino().getInstituicaoEnsino().setNmPessoa("UNIVERSIDADE SALVADOR");
		docente.getProgramaInstituicaoEnsino().getInstituicaoEnsino().setSgInstituicaoEnsino("UNIFACS");
		docente.setPrograma(new Programa(1));
		
		ProgramaIesPeriodo periodo = new ProgramaIesPeriodo();
		periodo.setId(1l);
		periodo.setDataInclusao(CalendarUtil.criarData("01/01/2025"));

		docente.getProgramaInstituicaoEnsino().setPeriodoAtual(periodo);
		
		docente.setCategorias(new ArrayList());
		docente.setAssociacaoDocenteMinterDinters(new ArrayList());
		docente.setAssociacaoIesDocenteAtual(new DocenteIes());
		docente.setAssociacoesDocente(new ArrayList());
		docente.setCategoriaDocente(new CategoriaDocente(CategoriaDocente.PERMANENTE));
		
		docente.getCategoriaDocente().setDataInicio(CalendarUtil.criarData("10/10/2024"));
		docente.getCategoriaDocente().setDataFim(CalendarUtil.criarData("01/10/2024"));
		
		docente.setRelacionamentoPessoa(new RelacionamentoPessoa());
		docente.getRelacionamentoPessoa().setSubPapel(new PapelPessoa());
		docente.getRelacionamentoPessoa().getSubPapel().setPessoa(getPessoaFisica());
		
		docente.setPessoaFisica(getPessoaFisica());
		
		return docente;
	}
	
	private TituloPessoaFisica getTitulacao() {
		TituloPessoaFisica titulo = new TituloPessoaFisica();
		titulo.setId(1);
		titulo.setDataFimTitulo(CalendarUtil.criarData("10/10/2010"));
		titulo.setGrauAcademico(new GrauAcademico(GrauAcademico.MESTRADO_ACADEMICO));
		titulo.setIdProgramaSnpg(1L);
		titulo.setInstituicaoEnsino(new InstituicaoEnsino(1L));
		titulo.setPessoaFisica(getPessoaFisica());
		titulo.setAreaConhecimento(new AreaConhecimento(92));
		titulo.getInstituicaoEnsino().setPais(new Pais(Pais.PAIS_BRASIL));
		
		return titulo;
	}
	
	private PessoaFisica getPessoaFisica() {
		PessoaFisica pf = new PessoaFisica(1L);
		pf.setAbreviatura(new NomeAbnt("SUCUPIRA"));
		pf.setIdentificadorRegistrado(new IdentificadorRegistrado());
		pf.getIdentificadorRegistrado().setId(1);
		pf.getIdentificadorRegistrado().setNumeroIdentificadorRegistrado("123456789");
		pf.getIdentificadorRegistrado().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(1l));
		pf.setTipoIdentificador(new TipoIdentificadorRegistrado());
		pf.setNecessidadeEspecial(false);
		pf.setRacaCor(new RacaCor());
		pf.getRacaCor().setId(1);
		pf.setTpGenero("M");
		pf.setPais(new Pais(Pais.PAIS_BRASIL));
		pf.setNomesAbreviados(new ArrayList<NomeAbnt>());
		pf.getNomesAbreviados().add(new NomeAbnt("NOME"));
		pf.getNomesAbreviados().get(0).setNomeAbntPrincipal(true);
		pf.setCorreioEletronico(new CorreioEletronico("emailp@email.com"));
		pf.getCorreioEletronico().setId(1);
		pf.setIdentificadoresRegistrados(new ArrayList<IdentificadorRegistrado>());
		pf.setEmails(new ArrayList<CorreioEletronico>());
		pf.getEmails().add(new CorreioEletronico());
		pf.getEmails().get(0).setDsCorreioEletronico("emailp@email.com");
		pf.setNmPessoa("Sucupira");
		pf.setDtNascimento(CalendarUtil.criarData("10/10/1995"));
		
		return pf;
	}
	
	private PessoaFisica getPessoaFisicaSemId() {
		PessoaFisica pf = getPessoaFisica();
		pf.setId(0l);
		
		return pf;
	}
	
	@Test
	public void quandoValidaCadastro_passandoDocenteNulo_entaoLancaNegocioException() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Dados do docente não informado."));
		
		validadorDocente.validaCadastro(null, null, null, null, null, null, null);
		
	}
	
	@Test
	public void quandoValidaCadastro_passandoPessoaNula_entaoLancaNegocioException() throws NegocioException, DAOException {
		exception.expect(NegocioExceptionMatcher.hasCode("Dados de pessoa não informado."));
		
		Programa p = new Programa(1l);
		
		when(programaDao.isProgramaEmAssociacao(p.getId())).thenReturn(false);
		
		validadorDocente.validaCadastro(getDocente(), null, getDocente().getProgramaInstituicaoEnsino(), null, null, null, null);
		
	}
	
	@Test
	public void quandoValidaCadastro_passandoDadosObrigatoriosPessoaNulos_entaoLancaNegocioException() throws NegocioException, DAOException {
		lancaNegocioException(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, "Número do Documento"));
		lancaNegocioException(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, "Nome"));
		lancaNegocioException(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, "Data de Nascimento"));
		lancaNegocioException(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, "Sexo"));
		lancaNegocioException(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, "Nacionalidade"));
		//lancaNegocioException(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, "E-mail"));
		//lancaNegocioException(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, "Abreviatura"));
		
		when(programaDao.isProgramaEmAssociacao(getDocente().getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(false);
		
		validadorDocente.validaCadastro(getDocente(), new PessoaFisica(), getDocente().getProgramaInstituicaoEnsino(), null, null, null, null);
		
	}
	
	@Ignore
	@Test
	public void quandoValidaCadastro_faltandoAbreviaturaPrincipalPessoa_entaoLancaNegocioException() throws NegocioException, DAOException {
		lancaNegocioException("É necessário informar uma abreviatura como principal.");
		
		PessoaFisica pessoa = getPessoaFisica();
		pessoa.getNomesAbreviados().get(0).setNomeAbntPrincipal(false);
		
		when(programaDao.isProgramaEmAssociacao(getDocente().getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(false);
		
		validadorDocente.validaCadastro(getDocente(), pessoa, getDocente().getProgramaInstituicaoEnsino(), null, null, null, null);
		
	}
	
	@Ignore
	@Test
	public void quandoValidaCadastro_passandoEmailInvalido_entaoLancaNegocioException() throws NegocioException, DAOException {
		lancaNegocioException("Está associado a esta pessoa um endereço de email inválido: emailInvalido.com. Entre em contato com a administração do sistema.");
		
		PessoaFisica pessoa = getPessoaFisica();
		pessoa.getNomesAbreviados().get(0).setNomeAbntPrincipal(false);
		pessoa.getEmails().get(0).setDsCorreioEletronico("emailInvalido.com");
		
		when(programaDao.isProgramaEmAssociacao(getDocente().getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(false);
		
		validadorDocente.validaCadastro(getDocente(), pessoa, getDocente().getProgramaInstituicaoEnsino(), null, null, null, null);
		
	}
	
	@Ignore
	@Test
	public void quandoValidaCadastro_passandoNumeroDocumentoDiferente_entaoLancaNegocioException() throws NegocioException, DAOException {
		lancaNegocioException("Não é permitida a alteração do Documento.");
		
		PessoaFisica pessoa = getPessoaFisicaSemId();
		
		List<IdentificadorRegistrado> identificadores = new ArrayList();
		
		IdentificadorRegistrado i = new IdentificadorRegistrado();
		i.setId(1l);
		i.setNumeroIdentificadorRegistrado("654321");
		identificadores.add(i);
		
		when(programaDao.isProgramaEmAssociacao(getDocente().getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(false);
		when(daoIdentificadorRegistrado.findAllIdentificadores(pessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId(), 
				pessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado())).thenReturn(identificadores);
		when(daoPais.findByIdOrCodigoIso(pessoa.getPais().getId(), pessoa.getPais().getCdPaisIso())).thenReturn(new Pais(Pais.PAIS_BRASIL));
		
		validadorDocente.validaCadastro(getDocente(), pessoa, getDocente().getProgramaInstituicaoEnsino(), null, null, null, null);
		
	}
	
	@Ignore
	@Test
	public void quandoValidaCadastro_passandoDadosIdentificadorNulos_entaoLancaNegocioException() throws NegocioException, DAOException {
		lancaNegocioException("O número do identificador é de preenchimento obrigatório.");
		lancaNegocioException("O tipo do identificador é de preenchimento obrigatório.");
		
		PessoaFisica pessoa = getPessoaFisicaSemId();
		
		List<IdentificadorRegistrado> identificadores = getIdentificadoresPessoa();
		
		List<IdentificadorRegistrado> identificadoresPessoa = new ArrayList();
		IdentificadorRegistrado identificadorPessoa = new IdentificadorRegistrado();
		identificadoresPessoa.add(identificadorPessoa);
		
		pessoa.setIdentificadoresRegistrados(identificadoresPessoa);
		
		when(programaDao.isProgramaEmAssociacao(getDocente().getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(false);
		when(daoIdentificadorRegistrado.findAllIdentificadores(pessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId(), 
				pessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado())).thenReturn(identificadores);
		when(daoPais.findByIdOrCodigoIso(pessoa.getPais().getId(), pessoa.getPais().getCdPaisIso())).thenReturn(new Pais(Pais.PAIS_BRASIL));
		
		validadorDocente.validaCadastro(getDocente(), pessoa, getDocente().getProgramaInstituicaoEnsino(), null, null, null, null);
		
	}
	
	@Ignore
	@Test
	public void quandoValidaCadastro_passandoCpfInvalido_entaoLancaNegocioException() throws NegocioException, DAOException {
		lancaNegocioException("O CPF informado é inválido.");
		lancaNegocioException("O país expedidor é de preenchimento obrigatório.");
		
		PessoaFisica pessoa = getPessoaFisicaSemId();
		
		List<IdentificadorRegistrado> identificadoresPessoa = new ArrayList();
		
		IdentificadorRegistrado identificadorPessoa = new IdentificadorRegistrado();
		identificadorPessoa.setNumeroIdentificadorRegistrado("123456789");
		identificadorPessoa.setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(1l));
		
		identificadoresPessoa.add(identificadorPessoa);

		pessoa.setIdentificadoresRegistrados(identificadoresPessoa);
		
		List<IdentificadorRegistrado> identificadores = getIdentificadoresPessoa();
		
		Docente docente = getDocente();
		
		when(programaDao.isProgramaEmAssociacao(getDocente().getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(false);
		when(daoIdentificadorRegistrado.findAllIdentificadores(pessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId(), 
				pessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado())).thenReturn(identificadores);
		when(daoPais.findByIdOrCodigoIso(pessoa.getPais().getId(), pessoa.getPais().getCdPaisIso())).thenReturn(new Pais(Pais.PAIS_BRASIL));
		
		validadorDocente.validaCadastro(docente, pessoa, getDocente().getProgramaInstituicaoEnsino(), null, null, null, null);
		
	}
	
	@Test
	public void quandoValidaCadastro_passandoDadosObrigatoriosNulos_entaoLancaNegocioException() throws NegocioException, DAOException {
		lancaNegocioException(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, "Instituição de Ensino"));
		lancaNegocioException(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, "Programa"));
		//lancaNegocioException(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, "Regime de Trabalho"));
		lancaNegocioException(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, "Vínculo com o programa"));
		//lancaNegocioException("Apenas docentes com categoria de visitante podem ser cadastrados com tipo de documento passaporte.");
		//lancaNegocioException("Para docente com nacionalidade brasileira é obrigatório informar o CPF.");
		lancaNegocioException("A data de nascimento deve ser no mínimo dezoito anos anterior à data atual.");
		
		PessoaFisica pessoa = getPessoaFisicaSemId();
		pessoa.getIdentificadorRegistrado().setNumeroIdentificadorRegistrado("123456789");
		pessoa.getIdentificadorRegistrado().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.PASSAPORTE));
		pessoa.setDtNascimento(CalendarUtil.criarData("10/10/2015"));
		
		Docente d = getDocente();
		d.setPessoaFisica(pessoa);
		d.getProgramaInstituicaoEnsino().setPrograma(new Programa());
		d.getProgramaInstituicaoEnsino().setInstituicaoEnsino(new InstituicaoEnsino());
		
		TituloPessoaFisica titulo = getTitulacao();
		
		List<IdentificadorRegistrado> identificadores = getIdentificadoresPessoa();
		identificadores.get(0).setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.PASSAPORTE));
		
		when(programaDao.isProgramaEmAssociacao(getDocente().getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(false);
		when(daoIdentificadorRegistrado.findAllIdentificadores(pessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId(), 
				pessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado())).thenReturn(identificadores);
		when(daoPais.findByIdOrCodigoIso(pessoa.getPais().getId(), pessoa.getPais().getCdPaisIso())).thenReturn(new Pais(Pais.PAIS_BRASIL));
		when(daoIes.findByIdOrCodigoCapes(titulo.getInstituicaoEnsino().getId(), 
				titulo.getInstituicaoEnsino().getCdInstituicaoCapes())).thenReturn(titulo.getInstituicaoEnsino());
		when(daoAreaConhecimento.findByIdOrCodigo(titulo.getAreaConhecimento().getId(), 
				titulo.getAreaConhecimento().getCodigo())).thenReturn(titulo.getAreaConhecimento());
		
		validadorDocente.validaCadastro(d, pessoa, d.getProgramaInstituicaoEnsino(), null, new VinculoEmprego(), getTitulacao(), null);
		
	}
	
	@Test
	public void quandoValidaCadastro_passandoDocenteComAssociacaoIes_entaoLancaNegocioException() throws NegocioException, DAOException {
		PessoaFisica pessoa = getPessoaFisicaSemId();
		
		Docente d = getDocente();
		d.setPessoaFisica(pessoa);
		d.getCategoriaDocente().setDataInicio(CalendarUtil.criarData("10/10/2024"));
		d.getCategoriaDocente().setDataFim(CalendarUtil.criarData("25/01/2025"));
		
		List<DocenteRelacionamentoCategoria> categorias = getCategoriasDocente();
		categorias.get(0).setDtFim(null);
		
		d.setCategorias(categorias);
		
		TituloPessoaFisica titulo = getTitulacao();
		
		lancaNegocioException("Não é possível cadastrar o docente, pois ele já possui associação com o programa na IES  \'" + d.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getCodigoNome() + "\'. ");
		
		when(programaDao.isProgramaEmAssociacao(getDocente().getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(false);
		when(daoIdentificadorRegistrado.findAllIdentificadores(pessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId(), 
				pessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado())).thenReturn(getIdentificadoresPessoa());
		when(daoPais.findByIdOrCodigoIso(pessoa.getPais().getId(), pessoa.getPais().getCdPaisIso())).thenReturn(new Pais(Pais.PAIS_BRASIL));
		when(daoIes.findByIdOrCodigoCapes(titulo.getInstituicaoEnsino().getId(), 
				titulo.getInstituicaoEnsino().getCdInstituicaoCapes())).thenReturn(titulo.getInstituicaoEnsino());
		when(daoAreaConhecimento.findByIdOrCodigo(titulo.getAreaConhecimento().getId(), 
				titulo.getAreaConhecimento().getCodigo())).thenReturn(titulo.getAreaConhecimento());
		when(daoDocente.findApenasUm(d.getPessoaFisica().getId(), d.getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(d);
		when(discenteDao.findSituacaoAtualDiscenteByIdPessoaIdProgramaIdDiscente(d.getPessoaFisica().getId(), d.getProgramaInstituicaoEnsino().getPrograma().getId(), 0,null))
				.thenReturn(new Discente(1l));
		
		validadorDocente.validaCadastro(d, pessoa, d.getProgramaInstituicaoEnsino(), null, getVinculoEmprego(), getTitulacao(), null);
		
	}
	
	@Test
	public void quandoValidaCadastro_passandoDocenteComAssociacaoIesComPpgRede_entaoLancaNegocioException() throws NegocioException, DAOException {
		PessoaFisica pessoa = getPessoaFisicaSemId();
		
		Docente d = getDocente();
		d.setPessoaFisica(pessoa);
		d.getCategoriaDocente().setDataInicio(CalendarUtil.criarData("10/10/2024"));
		d.getCategoriaDocente().setDataFim(CalendarUtil.criarData("25/01/2025"));
		
		d.setCategorias(getCategoriasDocente());
		d.getCategorias().get(0).setDtFim(CalendarUtil.criarData("01/01/2025"));
		
		TituloPessoaFisica titulo = getTitulacao();
		
		lancaNegocioException("Não é possível cadastrar o docente no programa, pois essa pessoa já possui um cadastro ativo/finalizado na IES \'" + d.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getCodigoNome() 
				+ "\' como docente no ano " + 2025 + ".");
		
		when(programaDao.isProgramaEmAssociacao(getDocente().getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(true);
		when(daoIdentificadorRegistrado.findAllIdentificadores(pessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId(), 
				pessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado())).thenReturn(getIdentificadoresPessoa());
		when(daoPais.findByIdOrCodigoIso(pessoa.getPais().getId(), pessoa.getPais().getCdPaisIso())).thenReturn(new Pais(Pais.PAIS_BRASIL));
		when(daoIes.findByIdOrCodigoCapes(titulo.getInstituicaoEnsino().getId(), 
				titulo.getInstituicaoEnsino().getCdInstituicaoCapes())).thenReturn(titulo.getInstituicaoEnsino());
		when(daoAreaConhecimento.findByIdOrCodigo(titulo.getAreaConhecimento().getId(), 
				titulo.getAreaConhecimento().getCodigo())).thenReturn(titulo.getAreaConhecimento());
		when(daoDocente.findApenasUm(d.getPessoaFisica().getId(), d.getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(d);
		when(discenteDao.findSituacaoAtualDiscenteByIdPessoaIdProgramaIdDiscente(d.getPessoaFisica().getId(), d.getProgramaInstituicaoEnsino().getPrograma().getId(), 0,null))
				.thenReturn(new Discente(1l));
		
		validadorDocente.validaCadastro(d, pessoa, d.getProgramaInstituicaoEnsino(), null, getVinculoEmprego(), getTitulacao(), null);
		
	}
	
	@Test
	public void quandoValidaCadastro_passandoDocenteComAssociacaoIesPpg_entaoLancaNegocioException() throws NegocioException, DAOException {
		PessoaFisica pessoa = getPessoaFisicaSemId();
		
		Docente d = getDocente();
		d.setPessoaFisica(pessoa);
		d.getCategoriaDocente().setDataInicio(CalendarUtil.criarData("10/10/2024"));
		d.getCategoriaDocente().setDataFim(CalendarUtil.criarData("25/01/2025"));
		
		List<DocenteRelacionamentoCategoria> categorias = getCategoriasDocente();
		categorias.get(0).setDtFim(CalendarUtil.criarData("25/01/2025"));
		
		d.setCategorias(categorias);
		
		TituloPessoaFisica titulo = getTitulacao();
		
		lancaNegocioException("Não é possível cadastrar o docente no programa, pois essa pessoa já possui um cadastro finalizado como docente no ano " + 2025 + ", no programa.");
		
		when(programaDao.isProgramaEmAssociacao(getDocente().getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(false);
		when(daoIdentificadorRegistrado.findAllIdentificadores(pessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId(), 
				pessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado())).thenReturn(getIdentificadoresPessoa());
		when(daoPais.findByIdOrCodigoIso(pessoa.getPais().getId(), pessoa.getPais().getCdPaisIso())).thenReturn(new Pais(Pais.PAIS_BRASIL));
		when(daoIes.findByIdOrCodigoCapes(titulo.getInstituicaoEnsino().getId(), 
				titulo.getInstituicaoEnsino().getCdInstituicaoCapes())).thenReturn(titulo.getInstituicaoEnsino());
		when(daoAreaConhecimento.findByIdOrCodigo(titulo.getAreaConhecimento().getId(), 
				titulo.getAreaConhecimento().getCodigo())).thenReturn(titulo.getAreaConhecimento());
		when(daoDocente.findApenasUm(d.getPessoaFisica().getId(), d.getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(d);
		when(discenteDao.findSituacaoAtualDiscenteByIdPessoaIdProgramaIdDiscente(d.getPessoaFisica().getId(), d.getProgramaInstituicaoEnsino().getPrograma().getId(), 0,null))
				.thenReturn(new Discente(1l));
		
		validadorDocente.validaCadastro(d, pessoa, d.getProgramaInstituicaoEnsino(), null, getVinculoEmprego(), getTitulacao(), null);
		
	}
	
	@Test
	public void quandoValidaCadastro_passandoDocenteCadastradoComoDiscente_entaoLancaNegocioException() throws NegocioException, DAOException {
		PessoaFisica pessoa = getPessoaFisicaSemId();
		
		Docente d = getDocente();
		d.setPessoaFisica(pessoa);
		
		d.setCategorias(getCategoriasDocente());
		
		TituloPessoaFisica titulo = getTitulacao();
		
		Discente discente = new Discente(1l) ;
		discente.setSituacaoAtual(new DiscenteSituacaoCurso());
		discente.getSituacaoAtual().setDiscenteSituacao(new DiscenteSituacao(1l));
		discente.getSituacaoAtual().getDiscenteSituacao().setCodigoValor('+');

		lancaNegocioException("Não é possível realizar o cadastro, pois essa pessoa já está cadastrada como discente no programa.");
		
		when(programaDao.isProgramaEmAssociacao(getDocente().getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(false);
		when(daoIdentificadorRegistrado.findAllIdentificadores(pessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId(), 
				pessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado())).thenReturn(getIdentificadoresPessoa());
		when(daoPais.findByIdOrCodigoIso(pessoa.getPais().getId(), pessoa.getPais().getCdPaisIso())).thenReturn(new Pais(Pais.PAIS_BRASIL));
		when(daoIes.findByIdOrCodigoCapes(titulo.getInstituicaoEnsino().getId(), 
				titulo.getInstituicaoEnsino().getCdInstituicaoCapes())).thenReturn(titulo.getInstituicaoEnsino());
		when(daoAreaConhecimento.findByIdOrCodigo(titulo.getAreaConhecimento().getId(), 
				titulo.getAreaConhecimento().getCodigo())).thenReturn(titulo.getAreaConhecimento());
		when(daoDocente.findApenasUm(d.getPessoaFisica().getId(), d.getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(null);
		when(discenteDao.findSituacaoAtualDiscenteByIdPessoaIdProgramaIdDiscente(d.getPessoaFisica().getId(), d.getProgramaInstituicaoEnsino().getPrograma().getId(), 0,null))
				.thenReturn(discente);
		
		validadorDocente.validaCadastro(d, pessoa, d.getProgramaInstituicaoEnsino(), null, getVinculoEmprego(), getTitulacao(), null);
		
	}
	
	@Ignore
	@Test
	public void quandoValidaCadastro_passandoDocenteComoCoordenadorEDataInicioVigencia_entaoLancaNegocioException() throws NegocioException, DAOException {
		PessoaFisica pessoa = getPessoaFisicaSemId();
		
		Docente d = getDocente();
		d.setPessoaFisica(pessoa);
		
		d.setCategorias(getCategoriasDocente());
		
		VinculoEmprego vinculo = getVinculoEmprego();
		vinculo.setDataInicio(CalendarUtil.criarData("10/01/1995"));
		
		TituloPessoaFisica titulo = getTitulacao();
		
		CoordenadorPrograma coordenadorPrograma = new CoordenadorPrograma();
		coordenadorPrograma.setId(1l);
		coordenadorPrograma.setRelacionamento(new RelacionamentoPessoa());
		coordenadorPrograma.getRelacionamento().setSuperPapel(new PapelPessoa());
		coordenadorPrograma.getRelacionamento().getSuperPapel().setPessoa(new PessoaFisica(30l));
		
		ProgramaInstituicaoEnsino programaIes = new ProgramaInstituicaoEnsino();
		programaIes.setId(2l);
		programaIes.setInstituicaoEnsino(new InstituicaoEnsino(2l));
		programaIes.setPrograma(new Programa(2l));
		
		ProgramaIesPeriodo periodo = new ProgramaIesPeriodo();
		periodo.setId(1l);
		periodo.setDataInclusao(CalendarUtil.criarData("10/10/2025"));
		
		programaIes.setPeriodoAtual(periodo);

		lancaNegocioException("A instituição de ensino do docente não pode ser alterada, pois o mesmo é atualmente coordenador do programa para uma instituição diferente da informada.");
		lancaNegocioException("Data de Início da Vigência não pode ser menor que a data de nascimento.");
		
		when(programaDao.isProgramaEmAssociacao(getDocente().getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(false);
		when(daoIdentificadorRegistrado.findAllIdentificadores(pessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId(), 
				pessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado())).thenReturn(getIdentificadoresPessoa());
		when(daoPais.findByIdOrCodigoIso(pessoa.getPais().getId(), pessoa.getPais().getCdPaisIso())).thenReturn(new Pais(Pais.PAIS_BRASIL));
		when(daoIes.findByIdOrCodigoCapes(titulo.getInstituicaoEnsino().getId(), 
				titulo.getInstituicaoEnsino().getCdInstituicaoCapes())).thenReturn(titulo.getInstituicaoEnsino());
		when(daoAreaConhecimento.findByIdOrCodigo(titulo.getAreaConhecimento().getId(), 
				titulo.getAreaConhecimento().getCodigo())).thenReturn(titulo.getAreaConhecimento());
		when(daoDocente.findApenasUm(d.getPessoaFisica().getId(), d.getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(null);
		when(discenteDao.findSituacaoAtualDiscenteByIdPessoaIdProgramaIdDiscente(d.getPessoaFisica().getId(), d.getProgramaInstituicaoEnsino().getPrograma().getId(), 0,null))
				.thenReturn(null);
		when(pessoaDao.findByPrimaryKey(Pessoa.class, d.getPessoaFisica().getId())).thenReturn(null);
		when(programaDao.findDataInicioFuncionamento(programaIes.getId())).thenReturn(d.getProgramaInstituicaoEnsino().getPrograma().getDataInicioFuncionamento());
		when(coordenadorProgramaDao.findCoordenadorProgramaVigenteByProgramaIes(
							d.getProgramaInstituicaoEnsino().getPrograma().getId(), 0, d.getPessoa().getId())).thenReturn(coordenadorPrograma);
		
		validadorDocente.validaCadastro(d, pessoa, programaIes, null, vinculo, getTitulacao(), null);
		
	}
	
	@Ignore
	@Test
	public void quandoValidaCadastro_passandoCategoriaInvalidaENomeAlterado_entaoLancaNegocioException() throws NegocioException, DAOException {
		PessoaFisica pessoa = getPessoaFisica();
		pessoa.getEmails().get(0).setDsCorreioEletronico("emailp@email.com");
		
		Docente d = getDocente();
		d.setPessoaFisica(pessoa);
		
//		PessoaFisica pessoa2 = new PessoaFisica();
//		pessoa2.setId(23l);
//		pessoa2.setNmPessoa("websucupira");
		
		d.setCategorias(getCategoriasDocente());
		d.getCategorias().get(0).setDtInicio(CalendarUtil.criarData("10/10/2024"));
		
		VinculoEmprego vinculo = getVinculoEmprego();
		vinculo.setDataInicio(CalendarUtil.criarData("10/12/2025"));
		
		TituloPessoaFisica titulo = getTitulacao();
		
		ProgramaInstituicaoEnsino programaIes = new ProgramaInstituicaoEnsino();
		programaIes.setId(2l);
		programaIes.setInstituicaoEnsino(new InstituicaoEnsino(2l));
		programaIes.setPrograma(new Programa(2l));
		
		ProgramaIesPeriodo periodo = new ProgramaIesPeriodo();
		periodo.setId(1l);
		periodo.setDataInclusao(CalendarUtil.criarData("01/01/2025"));
		
		programaIes.setPeriodoAtual(periodo);

		lancaNegocioException("O docente possui categoria(s) com vigência(s) anterior a data de início da instituição de ensino no programa "
				+ CalendarUtil.format(d.getProgramaInstituicaoEnsino().getPeriodoAtual().getDataInclusao(), "dd/MM/yyyy") + ".");
		lancaNegocioException("A data fim da última categoria deve ser maior ou igual ao início do vínculo com a Instituição de Ensino.");
		//lancaNegocioException("Não é possível alterar o nome de uma Pessoa já cadastrada.");
		
		when(programaDao.isProgramaEmAssociacao(getDocente().getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(false);
		when(daoIdentificadorRegistrado.findAllIdentificadores(pessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId(), 
				pessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado())).thenReturn(getIdentificadoresPessoa());
		when(daoPais.findByIdOrCodigoIso(pessoa.getPais().getId(), pessoa.getPais().getCdPaisIso())).thenReturn(new Pais(Pais.PAIS_BRASIL));
		when(daoIes.findByIdOrCodigoCapes(titulo.getInstituicaoEnsino().getId(), 
				titulo.getInstituicaoEnsino().getCdInstituicaoCapes())).thenReturn(titulo.getInstituicaoEnsino());
		when(daoAreaConhecimento.findByIdOrCodigo(titulo.getAreaConhecimento().getId(), 
				titulo.getAreaConhecimento().getCodigo())).thenReturn(titulo.getAreaConhecimento());
		when(daoDocente.findApenasUm(d.getPessoaFisica().getId(), d.getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(null);
		when(discenteDao.findSituacaoAtualDiscenteByIdPessoaIdProgramaIdDiscente(d.getPessoaFisica().getId(), d.getProgramaInstituicaoEnsino().getPrograma().getId(), 0,null))
				.thenReturn(null);
		when(coordenadorProgramaDao.findCoordenadorProgramaVigenteByProgramaIes(d.getProgramaInstituicaoEnsino().getPrograma().getId(), 0, d.getPessoaFisica().getId()))
				.thenReturn(null);
//		when(pessoaDao.findByPrimaryKey(Pessoa.class, d.getPessoaFisica().getId())).thenReturn(pessoa2);
//		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, d.getPessoaFisica().getId())).thenReturn(pessoa2);
		when(pessoaDao.findByPrimaryKey(Pessoa.class, d.getPessoaFisica().getId())).thenReturn(pessoa);
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, d.getPessoaFisica().getId())).thenReturn(pessoa);
		
		validadorDocente.validaCadastro(d, pessoa, programaIes, null, vinculo, getTitulacao(), null);
		
	}
	
	@Test
	public void quandoValidaCadastro_passandoCategoriaAnteriorAoInicioPrograma_entaoLancaNegocioException() throws NegocioException, DAOException {
		PessoaFisica pessoa = getPessoaFisica();
		
		Docente d = getDocente();
		d.setPessoaFisica(pessoa);
		d.getProgramaInstituicaoEnsino().getPeriodoAtual().setDataInclusao(CalendarUtil.criarData("01/01/2020"));
		
		List<DocenteRelacionamentoCategoria> categorias = getCategoriasDocente();
		categorias.get(0).setCargaHorariaSemanal(null);
		categorias.get(0).setCategoriaDocente(null);
		
		d.setCategorias(categorias);
		
		TituloPessoaFisica titulo = getTitulacao();
		
		lancaNegocioException("O docente possui categorias com vigências anterior a data de início do programa "
				+ "10/10/2025" + ". "
				+ "Todas as suas vigências devem ser igual ou posterior a data de início do programa.");
		lancaNegocioException("Todas as Categorias precisam ter Carga Horária Semanal maior que zero.");
		lancaNegocioException(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, "Categoria"));
		
		when(programaDao.isProgramaEmAssociacao(getDocente().getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(false);
		when(daoIdentificadorRegistrado.findAllIdentificadores(pessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId(), 
				pessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado())).thenReturn(getIdentificadoresPessoa());
		when(daoPais.findByIdOrCodigoIso(pessoa.getPais().getId(), pessoa.getPais().getCdPaisIso())).thenReturn(new Pais(Pais.PAIS_BRASIL));
		when(daoIes.findByIdOrCodigoCapes(titulo.getInstituicaoEnsino().getId(), 
				titulo.getInstituicaoEnsino().getCdInstituicaoCapes())).thenReturn(titulo.getInstituicaoEnsino());
		when(daoAreaConhecimento.findByIdOrCodigo(titulo.getAreaConhecimento().getId(), 
				titulo.getAreaConhecimento().getCodigo())).thenReturn(titulo.getAreaConhecimento());
		when(daoDocente.findApenasUm(d.getPessoaFisica().getId(), d.getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(null);
		when(discenteDao.findSituacaoAtualDiscenteByIdPessoaIdProgramaIdDiscente(d.getPessoaFisica().getId(), d.getProgramaInstituicaoEnsino().getPrograma().getId(), 0,null))
				.thenReturn(null);
		when(coordenadorProgramaDao.findCoordenadorProgramaVigenteByProgramaIes(d.getProgramaInstituicaoEnsino().getPrograma().getId(), 0, d.getPessoaFisica().getId()))
				.thenReturn(null);
		when(pessoaDao.findByPrimaryKey(Pessoa.class, d.getPessoaFisica().getId())).thenReturn(d.getPessoaFisica());
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, d.getPessoaFisica().getId())).thenReturn(d.getPessoaFisica());
		when(programaDao.findDataInicioFuncionamento(d.getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(CalendarUtil.criarData("10/10/2025"));
		
		validadorDocente.validaCadastro(d, pessoa, d.getProgramaInstituicaoEnsino(), null, getVinculoEmprego(), getTitulacao(), null);
		
	}
	
	@Test
	public void quandoValidaCadastro_passandoDataCategoriaNula_entaoLancaNegocioException() throws NegocioException, DAOException {
		PessoaFisica pessoa = getPessoaFisica();
		
		Docente d = getDocente();
		d.setPessoaFisica(pessoa);
		d.getProgramaInstituicaoEnsino().getPeriodoAtual().setDataInclusao(CalendarUtil.criarData("01/01/2020"));
		
		List<DocenteRelacionamentoCategoria> categorias = getCategoriasDocente();
		categorias.get(0).setDtInicio(null);
		categorias.get(0).setDtFim(null);
		
		d.setCategorias(categorias);
		
		TituloPessoaFisica titulo = getTitulacao();
		
		lancaNegocioException(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, "Data Início da Categoria"));
//		lancaNegocioException(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, "Data Fim da Categoria"));
		
		when(programaDao.isProgramaEmAssociacao(getDocente().getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(false);
		when(daoIdentificadorRegistrado.findAllIdentificadores(pessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId(), 
				pessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado())).thenReturn(getIdentificadoresPessoa());
		when(daoPais.findByIdOrCodigoIso(pessoa.getPais().getId(), pessoa.getPais().getCdPaisIso())).thenReturn(new Pais(Pais.PAIS_BRASIL));
		when(daoIes.findByIdOrCodigoCapes(titulo.getInstituicaoEnsino().getId(), 
				titulo.getInstituicaoEnsino().getCdInstituicaoCapes())).thenReturn(titulo.getInstituicaoEnsino());
		when(daoAreaConhecimento.findByIdOrCodigo(titulo.getAreaConhecimento().getId(), 
				titulo.getAreaConhecimento().getCodigo())).thenReturn(titulo.getAreaConhecimento());
		when(daoDocente.findApenasUm(d.getPessoaFisica().getId(), d.getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(null);
		when(discenteDao.findSituacaoAtualDiscenteByIdPessoaIdProgramaIdDiscente(d.getPessoaFisica().getId(), d.getProgramaInstituicaoEnsino().getPrograma().getId(), 0,null))
				.thenReturn(null);
		when(coordenadorProgramaDao.findCoordenadorProgramaVigenteByProgramaIes(d.getProgramaInstituicaoEnsino().getPrograma().getId(), 0, d.getPessoaFisica().getId()))
				.thenReturn(null);
		when(pessoaDao.findByPrimaryKey(Pessoa.class, d.getPessoaFisica().getId())).thenReturn(d.getPessoaFisica());
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, d.getPessoaFisica().getId())).thenReturn(d.getPessoaFisica());
		when(programaDao.findDataInicioFuncionamento(d.getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(CalendarUtil.criarData("10/10/2025"));
		
		validadorDocente.validaCadastro(d, pessoa, d.getProgramaInstituicaoEnsino(), null, getVinculoEmprego(), getTitulacao(), null);
		
	}
	
	@Test
	public void quandoValidaCadastro_passandoCategoriaComDataInicialMaiorQueDataFinal_entaoLancaNegocioException() throws NegocioException, DAOException {
		PessoaFisica pessoa = getPessoaFisica();
		
		Docente d = getDocente();
		d.setPessoaFisica(pessoa);
		
		List<DocenteRelacionamentoCategoria> categorias = getCategoriasDocente();
		categorias.get(0).setDtInicio(CalendarUtil.criarData("31/12/2025"));
		
		d.setCategorias(categorias);
		
		VinculoEmprego vinculo = getVinculoEmprego();
		vinculo.setDataInicio(CalendarUtil.criarData("01/01/2025"));
		
		TituloPessoaFisica titulo = getTitulacao();
		
		lancaNegocioException("Período da Categoria: Data final deve ser igual ou posterior à data inicial.");
		
		when(programaDao.isProgramaEmAssociacao(getDocente().getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(false);
		when(daoIdentificadorRegistrado.findAllIdentificadores(pessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId(), 
				pessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado())).thenReturn(getIdentificadoresPessoa());
		when(daoPais.findByIdOrCodigoIso(pessoa.getPais().getId(), pessoa.getPais().getCdPaisIso())).thenReturn(new Pais(Pais.PAIS_BRASIL));
		when(daoIes.findByIdOrCodigoCapes(titulo.getInstituicaoEnsino().getId(), 
				titulo.getInstituicaoEnsino().getCdInstituicaoCapes())).thenReturn(titulo.getInstituicaoEnsino());
		when(daoAreaConhecimento.findByIdOrCodigo(titulo.getAreaConhecimento().getId(), 
				titulo.getAreaConhecimento().getCodigo())).thenReturn(titulo.getAreaConhecimento());
		when(daoDocente.findApenasUm(d.getPessoaFisica().getId(), d.getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(null);
		when(discenteDao.findSituacaoAtualDiscenteByIdPessoaIdProgramaIdDiscente(d.getPessoaFisica().getId(), d.getProgramaInstituicaoEnsino().getPrograma().getId(), 0,null))
				.thenReturn(null);
		when(coordenadorProgramaDao.findCoordenadorProgramaVigenteByProgramaIes(d.getProgramaInstituicaoEnsino().getPrograma().getId(), 0, d.getPessoaFisica().getId()))
				.thenReturn(null);
		when(pessoaDao.findByPrimaryKey(Pessoa.class, d.getPessoaFisica().getId())).thenReturn(d.getPessoaFisica());
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, d.getPessoaFisica().getId())).thenReturn(d.getPessoaFisica());
		when(programaDao.findDataInicioFuncionamento(d.getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(CalendarUtil.criarData("10/10/2025"));
		
		validadorDocente.validaCadastro(d, pessoa, d.getProgramaInstituicaoEnsino(), null, vinculo, getTitulacao(), null);
		
	}
	
	@Test
	public void quandoValidaCadastro_passandoCategoriasCocomitantes_entaoLancaNegocioException() throws NegocioException, DAOException {
		PessoaFisica pessoa = getPessoaFisica();
		
		Docente d = getDocente();
		d.setPessoaFisica(pessoa);
		d.getProgramaInstituicaoEnsino().getPeriodoAtual().setDataInclusao(CalendarUtil.criarData("01/01/2020"));
		
		List<DocenteRelacionamentoCategoria> categorias = getCategoriasDocente();
		
		DocenteRelacionamentoCategoria categoria = new DocenteRelacionamentoCategoria();
		categoria.setDtInicio(CalendarUtil.criarData("10/10/2024"));
		categoria.setDtFim(CalendarUtil.criarData("10/01/2025"));
		categoria.setCargaHorariaSemanal(1);
		categoria.setCategoriaDocente(new CategoriaDocente(1l));
		
		categorias.add(categoria);
		
		d.setCategorias(categorias);
		
		VinculoEmprego vinculo = getVinculoEmprego();
		vinculo.setDataInicio(CalendarUtil.criarData("01/01/2020"));
		
		TituloPessoaFisica titulo = getTitulacao();
		
		lancaNegocioException("Não é possível existir concomitância de datas entre as categorias do docente.");
		
		when(programaDao.isProgramaEmAssociacao(getDocente().getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(false);
		when(daoIdentificadorRegistrado.findAllIdentificadores(pessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId(), 
				pessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado())).thenReturn(getIdentificadoresPessoa());
		when(daoPais.findByIdOrCodigoIso(pessoa.getPais().getId(), pessoa.getPais().getCdPaisIso())).thenReturn(new Pais(Pais.PAIS_BRASIL));
		when(daoIes.findByIdOrCodigoCapes(titulo.getInstituicaoEnsino().getId(), 
				titulo.getInstituicaoEnsino().getCdInstituicaoCapes())).thenReturn(titulo.getInstituicaoEnsino());
		when(daoAreaConhecimento.findByIdOrCodigo(titulo.getAreaConhecimento().getId(), 
				titulo.getAreaConhecimento().getCodigo())).thenReturn(titulo.getAreaConhecimento());
		when(daoDocente.findApenasUm(d.getPessoaFisica().getId(), d.getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(null);
		when(discenteDao.findSituacaoAtualDiscenteByIdPessoaIdProgramaIdDiscente(d.getPessoaFisica().getId(), d.getProgramaInstituicaoEnsino().getPrograma().getId(), 0,null))
				.thenReturn(null);
		when(coordenadorProgramaDao.findCoordenadorProgramaVigenteByProgramaIes(d.getProgramaInstituicaoEnsino().getPrograma().getId(), 0, d.getPessoaFisica().getId()))
				.thenReturn(null);
		when(pessoaDao.findByPrimaryKey(Pessoa.class, d.getPessoaFisica().getId())).thenReturn(d.getPessoaFisica());
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, d.getPessoaFisica().getId())).thenReturn(d.getPessoaFisica());
		when(programaDao.findDataInicioFuncionamento(d.getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(CalendarUtil.criarData("10/10/2020"));
		
		validadorDocente.validaCadastro(d, pessoa, d.getProgramaInstituicaoEnsino(), null, vinculo, getTitulacao(), null);
		
	}
	
	@Ignore
	@Test
	public void quandoValidaCadastro_passandoDocenteComPosDocAtivo_entaoLancaNegocioException() throws NegocioException, DAOException {
		PessoaFisica pessoa = getPessoaFisica();
		
		Docente d = getDocente();
		d.setPessoaFisica(pessoa);
		d.setCategorias(getCategoriasDocente());
		
		List<Pair<Date, Date>> datasPosDocPrograma = new ArrayList();
		datasPosDocPrograma.add(new Pair<Date, Date>(CalendarUtil.criarData("10/10/2024"), CalendarUtil.criarData("10/01/2025")));
		
		TituloPessoaFisica titulo = getTitulacao();
		
		lancaNegocioException("Não é possível realizar o cadastro, pois essa pessoa já está cadastrada como Pós-Doc no programa.");
		
		when(programaDao.isProgramaEmAssociacao(getDocente().getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(false);
		when(daoIdentificadorRegistrado.findAllIdentificadores(pessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId(), 
				pessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado())).thenReturn(getIdentificadoresPessoa());
		when(daoPais.findByIdOrCodigoIso(pessoa.getPais().getId(), pessoa.getPais().getCdPaisIso())).thenReturn(new Pais(Pais.PAIS_BRASIL));
		when(daoIes.findByIdOrCodigoCapes(titulo.getInstituicaoEnsino().getId(), 
				titulo.getInstituicaoEnsino().getCdInstituicaoCapes())).thenReturn(titulo.getInstituicaoEnsino());
		when(daoAreaConhecimento.findByIdOrCodigo(titulo.getAreaConhecimento().getId(), 
				titulo.getAreaConhecimento().getCodigo())).thenReturn(titulo.getAreaConhecimento());
		when(daoDocente.findApenasUm(d.getPessoaFisica().getId(), d.getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(null);
		when(discenteDao.findSituacaoAtualDiscenteByIdPessoaIdProgramaIdDiscente(d.getPessoaFisica().getId(), d.getProgramaInstituicaoEnsino().getPrograma().getId(), 0,null))
				.thenReturn(null);
		when(coordenadorProgramaDao.findCoordenadorProgramaVigenteByProgramaIes(d.getProgramaInstituicaoEnsino().getPrograma().getId(), 0, d.getPessoaFisica().getId()))
				.thenReturn(null);
		when(pessoaDao.findByPrimaryKey(Pessoa.class, d.getPessoaFisica().getId())).thenReturn(d.getPessoaFisica());
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, d.getPessoaFisica().getId())).thenReturn(d.getPessoaFisica());
		when(programaDao.findDataInicioFuncionamento(d.getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(CalendarUtil.criarData("10/10/2020"));
		when(posDocVinculoDao.findByProgramaPessoa(d.getPessoaFisica().getId(), d.getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(datasPosDocPrograma);
		
		validadorDocente.validaCadastro(d, pessoa, d.getProgramaInstituicaoEnsino(), null, getVinculoEmprego(), getTitulacao(), null);
		
	}
	
	@Ignore
	@Test
	public void quandoValidaCadastro_passandoDocenteComParticipanteAtivo_entaoLancaNegocioException() throws NegocioException, DAOException {
		PessoaFisica pessoa = getPessoaFisica();
		
		Docente d = getDocente();
		d.setPessoaFisica(pessoa);
		d.setCategorias(getCategoriasDocente());
		
		TituloPessoaFisica titulo = getTitulacao();
		
		List<ParticipanteProgramaIes> participantes = obterParticipanteExterno();
		
		lancaNegocioException("Não é possível realizar o cadastro, pois essa pessoa já está cadastrada como participante externo no programa.");
		
		when(programaDao.isProgramaEmAssociacao(getDocente().getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(false);
		when(daoIdentificadorRegistrado.findAllIdentificadores(pessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId(), 
				pessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado())).thenReturn(getIdentificadoresPessoa());
		when(daoPais.findByIdOrCodigoIso(pessoa.getPais().getId(), pessoa.getPais().getCdPaisIso())).thenReturn(new Pais(Pais.PAIS_BRASIL));
		when(daoIes.findByIdOrCodigoCapes(titulo.getInstituicaoEnsino().getId(), 
				titulo.getInstituicaoEnsino().getCdInstituicaoCapes())).thenReturn(titulo.getInstituicaoEnsino());
		when(daoAreaConhecimento.findByIdOrCodigo(titulo.getAreaConhecimento().getId(), 
				titulo.getAreaConhecimento().getCodigo())).thenReturn(titulo.getAreaConhecimento());
		when(daoDocente.findApenasUm(d.getPessoaFisica().getId(), d.getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(null);
		when(discenteDao.findSituacaoAtualDiscenteByIdPessoaIdProgramaIdDiscente(d.getPessoaFisica().getId(), d.getProgramaInstituicaoEnsino().getPrograma().getId(), 0,null))
				.thenReturn(null);
		when(coordenadorProgramaDao.findCoordenadorProgramaVigenteByProgramaIes(d.getProgramaInstituicaoEnsino().getPrograma().getId(), 0, d.getPessoaFisica().getId()))
				.thenReturn(null);
		when(pessoaDao.findByPrimaryKey(Pessoa.class, d.getPessoaFisica().getId())).thenReturn(d.getPessoaFisica());
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, d.getPessoaFisica().getId())).thenReturn(d.getPessoaFisica());
		when(programaDao.findDataInicioFuncionamento(d.getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(CalendarUtil.criarData("10/10/2020"));
		when(posDocVinculoDao.findByProgramaPessoa(d.getPessoaFisica().getId(), d.getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(new ArrayList());
		when(participanteDao.findListByPessoaPrograma(d.getPessoaFisica().getId(), d.getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(participantes);
		
		validadorDocente.validaCadastro(d, pessoa, d.getProgramaInstituicaoEnsino(), null, getVinculoEmprego(), getTitulacao(), null);
		
	}
	
	@Ignore
	@Test
	public void quandoValidaCadastro_passandoDocenteComParticipanteAtivoEmProgramaDeRede_entaoLancaNegocioException() throws NegocioException, DAOException {
		PessoaFisica pessoa = getPessoaFisica();
		
		Docente d = getDocente();
		d.setPessoaFisica(pessoa);
		d.setCategorias(getCategoriasDocente());
		
		TituloPessoaFisica titulo = getTitulacao();
		
		List<ParticipanteProgramaIes> participantes = obterParticipanteExterno();
		
		lancaNegocioException("Não é possível realizar o cadastro, pois essa pessoa já está cadastrada na IES \'" 
		+ participantes.get(0).getTiposParticipacao().get(0).getParticipanteProgramaIes().getInstituicaoEnsino().getCodigoNome()   + "\' como participante externo no programa.");
		
		when(programaDao.isProgramaEmAssociacao(getDocente().getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(true);
		when(daoIdentificadorRegistrado.findAllIdentificadores(pessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId(), 
				pessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado())).thenReturn(getIdentificadoresPessoa());
		when(daoPais.findByIdOrCodigoIso(pessoa.getPais().getId(), pessoa.getPais().getCdPaisIso())).thenReturn(new Pais(Pais.PAIS_BRASIL));
		when(daoIes.findByIdOrCodigoCapes(titulo.getInstituicaoEnsino().getId(), 
				titulo.getInstituicaoEnsino().getCdInstituicaoCapes())).thenReturn(titulo.getInstituicaoEnsino());
		when(daoAreaConhecimento.findByIdOrCodigo(titulo.getAreaConhecimento().getId(), 
				titulo.getAreaConhecimento().getCodigo())).thenReturn(titulo.getAreaConhecimento());
		when(daoDocente.findApenasUm(d.getPessoaFisica().getId(), d.getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(null);
		when(discenteDao.findSituacaoAtualDiscenteByIdPessoaIdProgramaIdDiscente(d.getPessoaFisica().getId(), d.getProgramaInstituicaoEnsino().getPrograma().getId(), 0,null))
				.thenReturn(null);
		when(coordenadorProgramaDao.findCoordenadorProgramaVigenteByProgramaIes(d.getProgramaInstituicaoEnsino().getPrograma().getId(), 0, d.getPessoaFisica().getId()))
				.thenReturn(null);
		when(pessoaDao.findByPrimaryKey(Pessoa.class, d.getPessoaFisica().getId())).thenReturn(d.getPessoaFisica());
		when(daoPessoaFisica.findByPrimaryKey(PessoaFisica.class, d.getPessoaFisica().getId())).thenReturn(d.getPessoaFisica());
		when(programaDao.findDataInicioFuncionamento(d.getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(CalendarUtil.criarData("10/10/2020"));
		when(posDocVinculoDao.findByProgramaPessoa(d.getPessoaFisica().getId(), d.getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(new ArrayList());
		when(participanteDao.findListByPessoaPrograma(d.getPessoaFisica().getId(), d.getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(participantes);
		
		validadorDocente.validaCadastro(d, pessoa, d.getProgramaInstituicaoEnsino(), null, getVinculoEmprego(), getTitulacao(), null);
		
	}

	private List<ParticipanteProgramaIes> obterParticipanteExterno() {
		List<ParticipanteProgramaIes> participantes = new ArrayList<>();
		
		ParticipanteProgramaIes part = new ParticipanteProgramaIes(1l);
		part.setTiposParticipacao(new ArrayList<TipoParticipacaoParticipanteExterno>());
		part.setProgramaInstituicaoEnsino(getDocente().getProgramaInstituicaoEnsino());
		
		TipoParticipacaoParticipanteExterno tpp = new TipoParticipacaoParticipanteExterno();
		tpp.setTipoParticipacao(new TipoParticipacao(1l));
		tpp.setDataInicio(CalendarUtil.criarData("01/01/2025"));
		tpp.setDataFim(CalendarUtil.criarData("01/03/2025"));
		tpp.setParticipanteProgramaIes(part);
		
		part.getTiposParticipacao().add(tpp);
		
		participantes.add(part);
		return participantes;
	}

	private List<DocenteRelacionamentoCategoria> getCategoriasDocente() {
		List<DocenteRelacionamentoCategoria> categorias = new ArrayList();

		DocenteRelacionamentoCategoria categoria = new DocenteRelacionamentoCategoria();
		categoria.setDtInicio(CalendarUtil.criarData("10/01/2025"));
		categoria.setDtFim(CalendarUtil.criarData("10/12/2025"));
		categoria.setCargaHorariaSemanal(1);
		categoria.setCategoriaDocente(new CategoriaDocente(1l));
		
		
		categorias.add(categoria);
		
		return categorias;
	}

	private VinculoEmprego getVinculoEmprego() {
		VinculoEmprego vinculo = new VinculoEmprego(1l);
		vinculo.setDataInicio(CalendarUtil.criarData("05/02/2025"));
		vinculo.setTipoRegimeTrabalho('1');
		vinculo.setTipoVinculo('1');
		
		return vinculo;
	}

	private List<IdentificadorRegistrado> getIdentificadoresPessoa() {
		List<IdentificadorRegistrado> identificadores = new ArrayList();
		
		IdentificadorRegistrado i = new IdentificadorRegistrado();
		i.setId(1l);
		i.setNumeroIdentificadorRegistrado("123456789");
		i.setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(1l));
		
		identificadores.add(i);
		
		return identificadores;
	}

}