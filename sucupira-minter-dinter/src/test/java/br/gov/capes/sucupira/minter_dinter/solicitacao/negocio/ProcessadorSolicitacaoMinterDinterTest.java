package br.gov.capes.sucupira.minter_dinter.solicitacao.negocio;

import static org.mockito.Mockito.when;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.seguranca.dominio.Usuario;
import br.gov.capes.arq.teste.AbstractSucupiraTeste;
import br.gov.capes.arq.util.ArquivoUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.corporativo.dao.InstituicaoEnsinoDao;
import br.gov.capes.corporativo.dao.PessoaJuridicaDao;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo_pre.dominio.CorreioEletronicoPre;
import br.gov.capes.corporativo_pre.dominio.IdentificadorRegistradoPre;
import br.gov.capes.corporativo_pre.dominio.NomeAbntPre;
import br.gov.capes.corporativo_pre.dominio.PessoaFisicaPre;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.curso.dominio.CursoConceito;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProReitorDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaMinterDinterDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.HistoricoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProReitor;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoDocumento;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.HistoricoSolicitacaoDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;
import br.gov.capes.sucupira.minter_dinter.dominio.SolicitacaoMinterDinterInstituicao;
import br.gov.capes.sucupira.minter_dinter.dominio.SolicitacaoProgramaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.solicitacao.dao.SolicitacaoProgramaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.solicitacao.helper.TipoMinterDinterHelper;
import br.gov.capes.sucupira.minter_dinter.solicitacao.mensagem.MensagemNegocioSolicitacaoMinterDinter;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;

public class ProcessadorSolicitacaoMinterDinterTest extends AbstractSucupiraTeste {

	@InjectMocks
	ProcessadorSolicitacaoMinterDinter processador;
	
	@Mock
	SolicitacaoProgramaMinterDinterDao dao;
	
	@Mock
	ProgramaInstituicaoEnsinoDao daoProgramaIes;
	
	@Mock
	CoordenadorProgramaDao daoCoordenadorPrograma;
	
	@Mock
	DocenteDao daoDocente;
	
	@Mock
	CursoDao daoCurso;
	
	@Mock
	ProgramaMinterDinterDao daoMinterDinter;
	
	@Mock
	InstituicaoEnsinoDao daoInstituicaoEnsino;
	
	@Mock
	HistoricoSolicitacaoDao daoHistoricoSolicitacao;
	
	@Mock
	ProgramaDao daoPrograma;
	
	@Mock
	ProReitorDao daoProReitor;
	
	@Mock
	InfoUsuarioBean infoUsuario;
	
	@Mock
	PessoaJuridicaDao daoPessoaJuridica;
	
	@Mock
	SolicitacaoCoordenadorDao daoSolicitacaoCoordenador;
	
	@Override
	public void inicializaProcessador() {
	}

	@Override
	public void inicializaDao() {
		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.MINTER);
		
		CoordenadorPrograma coordenador = getCoordenador();
		
		Docente docente = new Docente(1);
		
		UsuarioSucupira usuario = new UsuarioSucupira(new Usuario());
		usuario.setPessoaFisica(coordenador.getPessoaFisica());
		usuario.setId(coordenador.getPessoaFisica().getId());
		usuario.setNome(coordenador.getPessoaFisica().getNmPessoa());
		
		when(infoUsuario.getUsuario()).thenReturn(usuario);
		
		when(daoPessoaJuridica.findByField(PessoaJuridica.class, "id", new ArrayList<Long>(){{add(1L);}}))
			.thenReturn(new ArrayList<PessoaJuridica>(){{add(getInstituicao(2, Pais.PAIS_BRASIL));}});
		
		when(daoProgramaIes.findByPrimaryKey(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId()))
			.thenReturn(getProgramaInstituicaoEnsino(ProgramaModalidade.ACADEMICO));
		
		when(daoCoordenadorPrograma.findCoordenadorVigenteByProgramaIes(
				solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().getId(), 
				solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getInstituicaoEnsino().getId()))
			.thenReturn(coordenador);
		
		when(daoCoordenadorPrograma.findCoordenadorProgramaVigenteByProgramaIes(
				solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().getId(), 
				solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getInstituicaoEnsino().getId(), 
				infoUsuario.getUsuario().getId()))
			.thenReturn(coordenador);
		
		when(daoDocente.findPermanenteByPessoaProgramaInstituicaoEnsino(
				solicitacao.getCoordenadorPromotora().getId(),
				solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().getId(),
				solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getInstituicaoEnsino().getId()))
			.thenReturn(docente);
		
		when(daoCurso.findMapaGrauCursoAtivosByPrograma(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().getId()))
			.thenReturn(getMapaCurso());
		
		when(daoCurso.findMapaCursoConceito(new ArrayList<Curso>(getMapaCurso().values())))
			.thenReturn(getMapaConceito());
		
		when(daoMinterDinter.findByProgramaInstituicaoEnsinoTipoMinterDinter(
				solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId(), 
				(new Long(solicitacao.getTipo().getId())).intValue()))
			.thenReturn(null);
		
		when(dao.findByProgramaInstituicaoEnsinoTipoMinterDinterSituacao(
				solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId(), 
				solicitacao.getTipo().getId(), 
				Arrays.asList(StatusSolicitacao.ENVIADA,StatusSolicitacao.AUTORIZADA,StatusSolicitacao.RETORNADA)))
			.thenReturn(null);
		
		when(daoProReitor.findByIes(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getInstituicaoEnsino().getId()))
			.thenReturn(getProReitor());
		
		when(daoSolicitacaoCoordenador.getNextNumeroSolicitacao(new TipoSolicitacao(TipoSolicitacao.MINTER_DINTER_TURMA_FORA_SEDE))).thenReturn(5L);
		
		for (SolicitacaoMinterDinterInstituicao mdInst : solicitacao.getInstituicoes()) {
			when(daoInstituicaoEnsino.findByPrimaryKey(mdInst.getInstituicao())).thenReturn(getInstituicao(1, Pais.PAIS_BRASIL));
		}
	}

	private ProReitor getProReitor(){
		ProReitor proReitor = new ProReitor();
		proReitor.inicializaDados();
		proReitor.setId(1);
		proReitor.setPessoa(new PessoaFisica(1));
		
		return proReitor;
	}
	
	private PessoaJuridica getInstituicao(long id, long idPais) {
		PessoaJuridica pj = new PessoaJuridica();
		pj.setId(id);
		pj.setPais(new Pais(idPais));

		return pj;
	}
	
	private Map<GrauAcademico,Curso> getMapaCurso(){

		Curso curso = getCurso(getGrauAcademico(GrauAcademico.MESTRADO_ACADEMICO));
		Curso cursoDoutorado = getCurso(getGrauAcademico(GrauAcademico.DOUTORADO));
		cursoDoutorado.setId(2);
		Map<GrauAcademico, Curso> mapaCurso = new HashMap<>();
		mapaCurso.put(curso.getGrauAcademico(), curso);
		mapaCurso.put(cursoDoutorado.getGrauAcademico(), cursoDoutorado);
		
		return mapaCurso;
	}
	
	private Map<Long, String> getMapaConceito(){
		Map<Long, String> mapaCursoConceito = new HashMap<>();
		mapaCursoConceito.put(1L, String.valueOf(ProcessadorSolicitacaoMinterDinter.NOTA_MINIMA_SOLICITACAO));
		mapaCursoConceito.put(2L, String.valueOf(ProcessadorSolicitacaoMinterDinter.NOTA_MINIMA_SOLICITACAO));
		
		return mapaCursoConceito;
	}
	
	private Map<Long, String> getCursoConceito(Curso curso, int conceito) {
		
		Map<Long,String> mapaCursoConceito = new HashMap<>();
		mapaCursoConceito.put(curso.getId(), String.valueOf(conceito));
		return mapaCursoConceito;
	}

	private Map<GrauAcademico, Curso> getGrauCurso(GrauAcademico grau, Curso curso) {
		
		Map<GrauAcademico,Curso> mapaCurso = new HashMap<GrauAcademico,Curso>();
		mapaCurso.put(grau, curso);
		return mapaCurso;
	}

	private GrauAcademico getGrauAcademico(long id) {
		GrauAcademico mestradoAcad = new GrauAcademico(id);
		return mestradoAcad;
	}

	private Curso getCurso(GrauAcademico grau) {
		Curso curso = new Curso(1);
		curso.setGrauAcademico(grau);
		return curso;
	}

	private CoordenadorPrograma getCoordenador() {
		CoordenadorPrograma coordenador = new CoordenadorPrograma();
		coordenador.setId(1);
		coordenador.setRelacionamento(new RelacionamentoPessoa(1));
		coordenador.getRelacionamento().setSubPapel(new PapelPessoa(1));
		coordenador.getRelacionamento().getSubPapel().setPessoa(new PessoaFisica(1));
		coordenador.getRelacionamento().getSubPapel().getPessoa().setNmPessoa("USUARIO");
		return coordenador;
	}
	
	private SolicitacaoProgramaMinterDinter getSolicitacaoMinterDinter(long modalidade, long tipo) {

		SolicitacaoProgramaMinterDinter solicitacao = new SolicitacaoProgramaMinterDinter();
		solicitacao.setTipo(new TipoMinterDinter(tipo));
		solicitacao.setDataInicio(CalendarUtil.incrementarDias(1));
		
		PessoaFisica promotor = new PessoaFisica(1);
		promotor.setNmPessoa("COORDENADOR PROMOTOR");
		
		PessoaFisicaPre receptor = new PessoaFisicaPre();
		receptor.setId(1);
		receptor.setNome("COORDENADOR RECEPTOR");
		receptor.setCorreioEletronico(new CorreioEletronicoPre());
		receptor.getCorreioEletronico().setId(1);
		receptor.getCorreioEletronico().setDsCorreioEletronico("teste@teste.com");
		receptor.setNomesAbreviados(new ArrayList<NomeAbntPre>());
		receptor.getNomesAbreviados().add(new NomeAbntPre("teste"));
		receptor.setIdentificador(new IdentificadorRegistradoPre());
		receptor.getIdentificador().setNumero("123456");
		
		SolicitacaoCoordenador sol = new SolicitacaoCoordenador();
		sol.setTipo(new TipoSolicitacao());
		sol.getTipo().setId(TipoSolicitacao.PROJETOS_DE_COOPERACAO_ENTRE_INSTITUICOES);
		sol.setProgramaInstituicaoEnsino(getProgramaInstituicaoEnsino(modalidade));
		sol.setDescricao("DESCRIÇÃO");
		sol.setDocumentos(new ArrayList<SolicitacaoDocumento>());
		sol.getDocumentos().add(getSolicitacaoDocumento());
		sol.setObservacao("TESTE");
		
		SolicitacaoMinterDinterInstituicao inst = new SolicitacaoMinterDinterInstituicao();
		inst.setId(1);
		inst.setInstituicao(getInstituicao(2, Pais.PAIS_BRASIL));
		inst.setCoordenadorReceptora(receptor);
		solicitacao.getInstituicoes().add(inst);
		
		solicitacao.setCoordenadorPromotora(promotor);
		solicitacao.setSolicitacao(sol);
		return solicitacao;
	}

	private ProgramaInstituicaoEnsino getProgramaInstituicaoEnsino(long modalidade){
		ProgramaInstituicaoEnsino programaIes = new ProgramaInstituicaoEnsino(1);
		programaIes.setPrograma(new Programa(1));
		programaIes.getPrograma().setModalidade(new ProgramaModalidade(modalidade));
		programaIes.getPrograma().getModalidade().setNome(ProgramaModalidade.getNomeById(modalidade));
		programaIes.setInstituicaoEnsino(new InstituicaoEnsino(1));
		
		return programaIes;
	}
	
	private SolicitacaoDocumento getSolicitacaoDocumento(){
		SolicitacaoDocumento documento = new SolicitacaoDocumento();
		documento.setArquivo(new Arquivo(0));
		documento.getArquivo().setNome("TESTE.PDF");
		documento.getArquivo().setTamanho(ArquivoUtil.mbyteToByte(5));
		
		return documento;
	}
	
	private HistoricoSolicitacao getSituacao(int status){
		HistoricoSolicitacao situacao = new HistoricoSolicitacao(1L);
		situacao.setStatus(status);
		
		return situacao;
	}
	
	@Test
	public final void cadastro_solicitacaoProgramaMinterDinterNula_exception() throws DAOException, ArqException{
		lancaNegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG001.getMensagem());
		
		processador.solicitar(null);
	}
	
	@Test
	public final void cadastro_solicitacaoProgramaMinterDinterNaoPreenchida_exception() throws DAOException, ArqException{
		lancaNegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG001.getMensagem());
		
		processador.solicitar(new SolicitacaoProgramaMinterDinter());
	}
	
	@Test
	public final void cadastro_tipoMinterDinterIncompativelComModalidade_exception() throws DAOException, ArqException{		
		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.PROFISSIONAL,TipoMinterDinter.MINTER);
		ProgramaInstituicaoEnsino programaIes = getProgramaInstituicaoEnsino(ProgramaModalidade.PROFISSIONAL);
		when(daoProgramaIes.findByPrimaryKey(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId()))
			.thenReturn(programaIes);
		
		lancaNegocioException(
				String.format(
						MensagemNegocioSolicitacaoMinterDinter.MSG002.getMensagem(),
						solicitacao.getTipo().getDescricao(),
						solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().getModalidade().getNome()
						)
				);
		
		processador.solicitar(solicitacao);
	}
	
	@Test
	public final void cadastro_solicitanteDiferenteDoCoordenadorDoPrograma_exception() throws DAOException, ArqException{
		lancaNegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG003.getMensagem());
		
		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.MINTER);
		when(daoCoordenadorPrograma.findCoordenadorProgramaVigenteByProgramaIes(
				solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().getId(), 
				solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getInstituicaoEnsino().getId(), 
				infoUsuario.getUsuario().getId())).thenReturn(null);
		
		processador.solicitar(solicitacao);
	}
	
	@Test
	public final void cadastro_coordenadorProjetoMinterDinterDiferenteDocentePermanenteDoProgramaOuCoordenadorDoPrograma_exception() throws DAOException, ArqException{
		lancaNegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG004.getMensagem());
		
		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.PCI_MESTRADO);
		solicitacao.setCoordenadorPromotora(new PessoaFisica(2));
		
		List<Integer> situacoes = new ArrayList<Integer>();
		situacoes.add(StatusSolicitacao.ENVIADA);
		situacoes.add(StatusSolicitacao.AUTORIZADA);
		situacoes.add(StatusSolicitacao.RETORNADA);
		
		List<SolicitacaoProgramaMinterDinter> sol = new ArrayList<>();
		SolicitacaoProgramaMinterDinter solicitacaoMinterDinter = new SolicitacaoProgramaMinterDinter();
		solicitacaoMinterDinter.setId(1);
		sol.add(solicitacaoMinterDinter);
		
		Programa p = new Programa();
		p.setId(1);
		ProgramaInstituicaoEnsino programaIes = new ProgramaInstituicaoEnsino();
		programaIes.setId(1);
		programaIes.setPrograma(p);
		
		when(daoProgramaIes.findByPrimaryKey(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId()))
			.thenReturn(getProgramaInstituicaoEnsino(ProgramaModalidade.PROFISSIONAL));
		
		when(daoCurso.findMapaGrauCursoAtivosByPrograma(programaIes.getPrograma().getId())).thenReturn(null);
		
		when(daoPrograma.findConceitoByPrograma(programaIes.getPrograma().getId())).thenReturn("4");
		
		when(dao.findByProgramaInstituicaoEnsinoTipoMinterDinterSituacao(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId(), TipoMinterDinter.PCI_MESTRADO, situacoes)).thenReturn(sol);
		
		when(daoDocente.findPermanenteByPessoaProgramaInstituicaoEnsino(
				solicitacao.getCoordenadorPromotora().getId(),
				solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().getId(),
				solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getInstituicaoEnsino().getId())).thenReturn(null);
		
		processador.solicitar(solicitacao);
	}
	
	@Test
	public final void cadastro_dataDeInicioProjetoMinterDinterAnteriorDataSolicitacao_exception() throws DAOException, ArqException{
		lancaNegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG005.getMensagem());
		
		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.PCI_MESTRADO);
		solicitacao.setDataInicio(CalendarUtil.criarData(1, 1, CalendarUtil.getAnoAtual()-1));
		List<Integer> situacoes = new ArrayList<Integer>();
		situacoes.add(StatusSolicitacao.ENVIADA);
		situacoes.add(StatusSolicitacao.AUTORIZADA);
		situacoes.add(StatusSolicitacao.RETORNADA);
		
		List<SolicitacaoProgramaMinterDinter> sol = new ArrayList<>();
		SolicitacaoProgramaMinterDinter solicitacaoMinterDinter = new SolicitacaoProgramaMinterDinter();
		solicitacaoMinterDinter.setId(1);
		sol.add(solicitacaoMinterDinter);
		
		Programa p = new Programa();
		p.setId(1);
		ProgramaInstituicaoEnsino programaIes = new ProgramaInstituicaoEnsino();
		programaIes.setId(1);
		programaIes.setPrograma(p);
		
		when(daoProgramaIes.findByPrimaryKey(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId()))
			.thenReturn(getProgramaInstituicaoEnsino(ProgramaModalidade.PROFISSIONAL));
		
		when(daoCurso.findMapaGrauCursoAtivosByPrograma(programaIes.getPrograma().getId())).thenReturn(null);
		
		when(daoPrograma.findConceitoByPrograma(programaIes.getPrograma().getId())).thenReturn("4");
		
		when(dao.findByProgramaInstituicaoEnsinoTipoMinterDinterSituacao(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId(), TipoMinterDinter.PCI_MESTRADO, situacoes)).thenReturn(sol);
		
		processador.solicitar(solicitacao);
	}
	
	@Test
	public final void cadastro_dataDeInicioProjetoMinterDinterIgualDataSolicitacao_exception() throws DAOException, ArqException{
		lancaNegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG005.getMensagem());
		
		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.PCI_MESTRADO);
		solicitacao.setDataInicio(new Date());
		
		List<Integer> situacoes = new ArrayList<Integer>();
		situacoes.add(StatusSolicitacao.ENVIADA);
		situacoes.add(StatusSolicitacao.AUTORIZADA);
		situacoes.add(StatusSolicitacao.RETORNADA);
		
		List<SolicitacaoProgramaMinterDinter> sol = new ArrayList<>();
		SolicitacaoProgramaMinterDinter solicitacaoMinterDinter = new SolicitacaoProgramaMinterDinter();
		solicitacaoMinterDinter.setId(1);
		sol.add(solicitacaoMinterDinter);
		
		Programa p = new Programa();
		p.setId(1);
		ProgramaInstituicaoEnsino programaIes = new ProgramaInstituicaoEnsino();
		programaIes.setId(1);
		programaIes.setPrograma(p);
		
		when(daoProgramaIes.findByPrimaryKey(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId()))
			.thenReturn(getProgramaInstituicaoEnsino(ProgramaModalidade.PROFISSIONAL));
		
		when(daoCurso.findMapaGrauCursoAtivosByPrograma(programaIes.getPrograma().getId())).thenReturn(null);
		
		when(daoPrograma.findConceitoByPrograma(programaIes.getPrograma().getId())).thenReturn("4");
		
		when(dao.findByProgramaInstituicaoEnsinoTipoMinterDinterSituacao(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId(), TipoMinterDinter.PCI_MESTRADO, situacoes)).thenReturn(sol);
		
		processador.solicitar(solicitacao);
	}
	
	@Test
	public final void cadastro_solicitacaoDeMinterParaCursoMestradoNotaInferior4_exception() throws DAOException, ArqException{
		
		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.PCI_MESTRADO);
		
		Map<Long, String> mapaCursoConceito = getMapaConceito();
		mapaCursoConceito.put(1L, String.valueOf(ProcessadorSolicitacaoMinterDinter.NOTA_MINIMA_SOLICITACAO-1));
		
		ProgramaInstituicaoEnsino programaIes = new ProgramaInstituicaoEnsino();
		Programa p = new Programa();
		programaIes.setId(1);
		p.setId(1);
		programaIes.setPrograma(p);

		Curso curso = new Curso(1);
		curso.setGrauAcademico(new GrauAcademico());
		curso.getGrauAcademico().setId(28);
		curso.setCursoConceito(new CursoConceito());
		curso.getCursoConceito().setCsConceito("3");
		curso.getCursoConceito().setOrigemConceito("AVALIACAO");
		
		Curso curso2 = new Curso(2);
		curso2.setGrauAcademico(new GrauAcademico());
		curso2.getGrauAcademico().setId(28);
		curso2.setCursoConceito(new CursoConceito());
		curso2.getCursoConceito().setCsConceito("3");
		curso2.getCursoConceito().setOrigemConceito("AVALIACAO");
		
		List<Curso> cursos = new ArrayList<>();
		cursos.add(curso);
		cursos.add(curso2);
		
		Set<Long> idsCursos = new HashSet<>();
		idsCursos.add(curso.getId());
		idsCursos.add(curso2.getId());
		
		GrauAcademico grau = new GrauAcademico(27);
		
		when(daoCurso.findMapaGrauCursoAtivosByPrograma(programaIes.getPrograma().getId(), grau.getId())).thenReturn(getMapaCurso());
		
		when(daoCurso.findMapaCursoConceito(new ArrayList<Curso>(getMapaCurso().values()))).thenReturn(mapaCursoConceito);
		
		when(daoPrograma.findConceitoByPrograma(programaIes.getPrograma().getId())).thenReturn("5");
		
		when(daoCurso.findMapaGrauCursoAtivosByPrograma(programaIes.getPrograma().getId())).thenReturn(getMapaCurso());
		
		when(daoCurso.findConceitosByCursos(idsCursos)).thenReturn(cursos);
		
		when(daoCurso.findMapaCursoConceito(new ArrayList<Curso>(getMapaCurso().values()))).thenReturn(mapaCursoConceito);
		
		lancaNegocioException(
				String.format(
						MensagemNegocioSolicitacaoMinterDinter.MSG006.getMensagem(),
						solicitacao.getTipo().getDescricao(),
						TipoMinterDinterHelper.getDenominacaoGrausByTipo(solicitacao.getTipo()),
						ProcessadorSolicitacaoMinterDinter.NOTA_MINIMA_SOLICITACAO)
				);
		
		processador.solicitar(solicitacao);
	}
	
	@Test
	public final void cadastro_solicitacaoDeDinterParaCursoDoutoradoNotaInferior4_exception() throws DAOException, ArqException{

		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.PCI_DOUTORADO);
		
		Map<Long, String> mapaCursoConceito = getMapaConceito();
		mapaCursoConceito.put(2L, String.valueOf(ProcessadorSolicitacaoMinterDinter.NOTA_MINIMA_SOLICITACAO-1));
		
		ProgramaInstituicaoEnsino programaIes = new ProgramaInstituicaoEnsino();
		Programa p = new Programa();
		programaIes.setId(1);
		p.setId(1);
		programaIes.setPrograma(p);

		Curso curso = new Curso(1);
		curso.setGrauAcademico(new GrauAcademico());
		curso.getGrauAcademico().setId(28);
		curso.setCursoConceito(new CursoConceito());
		curso.getCursoConceito().setCsConceito("4");
		curso.getCursoConceito().setOrigemConceito("AVALIACAO");
		
		Curso curso2 = new Curso(2);
		curso2.setGrauAcademico(new GrauAcademico());
		curso2.getGrauAcademico().setId(28);
		curso2.setCursoConceito(new CursoConceito());
		curso2.getCursoConceito().setCsConceito("4");
		curso2.getCursoConceito().setOrigemConceito("AVALIACAO");
		
		Map<GrauAcademico, Curso> mapaCurso = new HashMap<>();
		mapaCurso.put(curso.getGrauAcademico(), curso);
		mapaCurso.put(curso2.getGrauAcademico(), curso2);
		
		List<Curso> cursos = new ArrayList<>();
		cursos.add(curso);
		cursos.add(curso2);
		
		Set<Long> idsCursos = new HashSet<>();
		idsCursos.add(curso.getId());
		idsCursos.add(curso2.getId());
		
		GrauAcademico grau = new GrauAcademico(27);
		
		
		when(daoCurso.findMapaCursoConceito(new ArrayList<Curso>(getMapaCurso().values()))).thenReturn(mapaCursoConceito);
		
		when(daoPrograma.findConceitoByPrograma(programaIes.getPrograma().getId())).thenReturn("5");
		
		when(daoCurso.findMapaGrauCursoAtivosByPrograma(programaIes.getPrograma().getId(), grau.getId())).thenReturn(mapaCurso);
		//when(daoCurso.findMapaGrauCursoAtivosByPrograma(programaIes.getPrograma().getId())).thenReturn(getMapaCurso());
		
		when(daoCurso.findConceitosByCursos(idsCursos)).thenReturn(cursos);
		

		lancaNegocioException(
				String.format(
						MensagemNegocioSolicitacaoMinterDinter.MSG007.getMensagem(),
						solicitacao.getTipo().getDescricao(),
						TipoMinterDinterHelper.getDenominacaoGrausByTipo(solicitacao.getTipo()),
						ProcessadorSolicitacaoMinterDinter.NOTA_MINIMA_SOLICITACAO)
				);
		
		processador.solicitar(solicitacao);
	}
	
	@Test
	public final void cadastro_solicitacaoDeMinterParaProgramaSemCursoDeMestrado_exception() throws DAOException, ArqException{

		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.PCI_MESTRADO);
		
		ProgramaInstituicaoEnsino programaIes = new ProgramaInstituicaoEnsino(1);
		programaIes.setPrograma(new Programa(1));
		
		when(daoCurso.findMapaGrauCursoAtivosByPrograma(programaIes.getPrograma().getId())).thenReturn(null);

		List<Integer> situacoes = new ArrayList<Integer>();
		situacoes.add(StatusSolicitacao.ENVIADA);
		situacoes.add(StatusSolicitacao.AUTORIZADA);
		situacoes.add(StatusSolicitacao.RETORNADA);
		
		List<SolicitacaoProgramaMinterDinter> sol = new ArrayList<>();
		SolicitacaoProgramaMinterDinter solicitacaoMinterDinter = new SolicitacaoProgramaMinterDinter();
		solicitacaoMinterDinter.setId(1);
		sol.add(solicitacaoMinterDinter);
		
		Programa p = new Programa();
		p.setId(1);
		programaIes.setPrograma(p);
		
		when(daoProgramaIes.findByPrimaryKey(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId()))
			.thenReturn(getProgramaInstituicaoEnsino(ProgramaModalidade.PROFISSIONAL));
		
		when(daoCurso.findMapaGrauCursoAtivosByPrograma(programaIes.getPrograma().getId())).thenReturn(null);
		
		when(daoPrograma.findConceitoByPrograma(programaIes.getPrograma().getId())).thenReturn("4");
		
		when(dao.findByProgramaInstituicaoEnsinoTipoMinterDinterSituacao(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId(), TipoMinterDinter.PCI_MESTRADO, situacoes)).thenReturn(sol);
		
		lancaNegocioException(
				String.format(
						MensagemNegocioSolicitacaoMinterDinter.MSG007.getMensagem(),
						solicitacao.getTipo().getDescricao(),
						TipoMinterDinterHelper.getDenominacaoGrausByTipo(solicitacao.getTipo()),
						ProcessadorSolicitacaoMinterDinter.NOTA_MINIMA_SOLICITACAO)
				);
		
		processador.solicitar(solicitacao);
	}
	
	@Test
	public final void cadastro_solicitacaoDeDinterParaProgramaSemCursoDeDoutorado_exception() throws DAOException, ArqException{
		
		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.PCI_DOUTORADO);
		
		ProgramaInstituicaoEnsino programaIes = new ProgramaInstituicaoEnsino(1);
		programaIes.setPrograma(new Programa(1));
		
		List<Integer> situacoes = new ArrayList<Integer>();
		situacoes.add(StatusSolicitacao.ENVIADA);
		situacoes.add(StatusSolicitacao.AUTORIZADA);
		situacoes.add(StatusSolicitacao.RETORNADA);
		
		List<SolicitacaoProgramaMinterDinter> sol = new ArrayList<>();
		SolicitacaoProgramaMinterDinter solicitacaoMinterDinter = new SolicitacaoProgramaMinterDinter();
		solicitacaoMinterDinter.setId(1);
		sol.add(solicitacaoMinterDinter);
		
		Programa p = new Programa();
		p.setId(1);
		programaIes.setPrograma(p);
		
		when(daoProgramaIes.findByPrimaryKey(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId()))
			.thenReturn(getProgramaInstituicaoEnsino(ProgramaModalidade.PROFISSIONAL));
		
		when(daoCurso.findMapaGrauCursoAtivosByPrograma(programaIes.getPrograma().getId())).thenReturn(null);
		
		when(daoPrograma.findConceitoByPrograma(programaIes.getPrograma().getId())).thenReturn("4");
		
		when(dao.findByProgramaInstituicaoEnsinoTipoMinterDinterSituacao(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId(), TipoMinterDinter.PCI_MESTRADO, situacoes)).thenReturn(sol);
		
		when(daoCurso.findMapaGrauCursoAtivosByPrograma(programaIes.getPrograma().getId())).thenReturn(null);
		
		when(daoCurso.findMapaGrauCursoAtivosByPrograma(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(null);
		
		lancaNegocioException(
				String.format(
						MensagemNegocioSolicitacaoMinterDinter.MSG007.getMensagem(),
						solicitacao.getTipo().getDescricao(),
						TipoMinterDinterHelper.getDenominacaoGrausByTipo(solicitacao.getTipo()),
						ProcessadorSolicitacaoMinterDinter.NOTA_MINIMA_SOLICITACAO)
				);
		
		processador.solicitar(solicitacao);
	}
	
	@Test
	public final void cadastro_solicitacaoDeTurmaForaDeSedeParaProgramaSemCursoDeMestradoOuDoutoradoProfissional_exception() throws DAOException, ArqException{
		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.PROFISSIONAL,TipoMinterDinter.PCI_MESTRADO);
		
		List<Integer> situacoes = new ArrayList<Integer>();
		situacoes.add(StatusSolicitacao.ENVIADA);
		situacoes.add(StatusSolicitacao.AUTORIZADA);
		situacoes.add(StatusSolicitacao.RETORNADA);
		
		List<SolicitacaoProgramaMinterDinter> sol = new ArrayList<>();
		SolicitacaoProgramaMinterDinter solicitacaoMinterDinter = new SolicitacaoProgramaMinterDinter();
		solicitacaoMinterDinter.setId(1);
		sol.add(solicitacaoMinterDinter);
		
		Programa p = new Programa();
		p.setId(1);
		ProgramaInstituicaoEnsino programaIes = new ProgramaInstituicaoEnsino();
		programaIes.setId(1);
		programaIes.setPrograma(p);
		
		when(daoProgramaIes.findByPrimaryKey(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId()))
			.thenReturn(getProgramaInstituicaoEnsino(ProgramaModalidade.PROFISSIONAL));
		
		when(daoCurso.findMapaGrauCursoAtivosByPrograma(programaIes.getPrograma().getId())).thenReturn(null);
		
		when(daoPrograma.findConceitoByPrograma(programaIes.getPrograma().getId())).thenReturn("4");
		
		when(dao.findByProgramaInstituicaoEnsinoTipoMinterDinterSituacao(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId(), TipoMinterDinter.PCI_MESTRADO, situacoes)).thenReturn(sol);
		
		lancaNegocioException(
				String.format(
						MensagemNegocioSolicitacaoMinterDinter.MSG007.getMensagem(),
						solicitacao.getTipo().getDescricao(),
						TipoMinterDinterHelper.getDenominacaoGrausByTipo(solicitacao.getTipo()),
						ProcessadorSolicitacaoMinterDinter.NOTA_MINIMA_SOLICITACAO)
				);
		
		processador.solicitar(solicitacao);
	}
	
	@Test
	public final void cadastro_solicitacaoDeMinterParaProgramaComProjetoMinterVigente_exception() throws DAOException, ArqException{
		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.PCI_MESTRADO);
		
		ProgramaMinterDinter programaMD = new ProgramaMinterDinter();
		programaMD.setId(1);
		programaMD.setTipoPrograma(solicitacao.getTipo());
		programaMD.setProgramaIes(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino());
		
		ProgramaInstituicaoEnsino programaIes = new ProgramaInstituicaoEnsino(1);
		programaIes.setPrograma(new Programa(1));
		
		GrauAcademico grau = new GrauAcademico(27);
		
		when(daoCurso.findMapaGrauCursoAtivosByPrograma(programaIes.getPrograma().getId(), grau.getId())).thenReturn(getMapaCurso());
		
		when(daoMinterDinter.findByProgramaInstituicaoEnsinoTipoMinterDinter(
				solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId(), 
				(new Long(solicitacao.getTipo().getId())).intValue())).thenReturn(programaMD);
		
		when(daoPrograma.findConceitoByPrograma(programaIes.getPrograma().getId())).thenReturn("4");
		
		lancaNegocioException(String.format(MensagemNegocioSolicitacaoMinterDinter.MSG008.getMensagem(),solicitacao.getTipo().getDescricao()));
		
		processador.solicitar(solicitacao);
	}
	
	@Test
	public final void cadastro_solicitacaoDeDinterParaProgramaComProjetoDinterVigente_exception() throws DAOException, ArqException{
		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.PCI_DOUTORADO);
		
		ProgramaMinterDinter programaMD = new ProgramaMinterDinter();
		programaMD.setId(1);
		programaMD.setTipoPrograma(solicitacao.getTipo());
		programaMD.setProgramaIes(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino());
		
		ProgramaInstituicaoEnsino programaIes = new ProgramaInstituicaoEnsino(1);
		programaIes.setPrograma(new Programa(1));
		
		GrauAcademico grau = new GrauAcademico(28);
		
		when(daoCurso.findMapaGrauCursoAtivosByPrograma(programaIes.getPrograma().getId(), grau.getId())).thenReturn(getMapaCurso());
		when(daoPrograma.findConceitoByPrograma(programaIes.getPrograma().getId())).thenReturn("4");
		
		when(daoMinterDinter.findByProgramaInstituicaoEnsinoTipoMinterDinter(
				solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId(), 
				(new Long(solicitacao.getTipo().getId())).intValue())).thenReturn(programaMD);
		
		lancaNegocioException(String.format(MensagemNegocioSolicitacaoMinterDinter.MSG008.getMensagem(),solicitacao.getTipo().getDescricao()));
		
		processador.solicitar(solicitacao);
	}
	
//	@Test
//	public final void cadastro_solicitacaoDeTurmaForaDeSedeParaProgramaComProjetoDeTurmaForaDeSedeVigente_exception() throws DAOException, ArqException{
//		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.PROFISSIONAL,TipoMinterDinter.TURMA_FORA_SEDE_DOUTORADO);
//		
//		GrauAcademico doutoradoProf = getGrauAcademico(GrauAcademico.DOUTORADO_PROFISSIONAL);
//		Curso curso = getCurso(doutoradoProf);
//		Map<GrauAcademico, Curso> mapaCurso = getGrauCurso(doutoradoProf, curso);
//		
//		Map<Long, String> mapaCursoConceito = getCursoConceito(curso,ProcessadorSolicitacaoMinterDinter.NOTA_MINIMA_SOLICITACAO);
//		
//		when(daoProgramaIes.findByPrimaryKey(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId()))
//			.thenReturn(getProgramaInstituicaoEnsino(ProgramaModalidade.PROFISSIONAL));
//		
//		when(daoCurso.findMapaGrauCursoAtivosByPrograma(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(mapaCurso);
//		
//		when(daoCurso.findMapaCursoConceito(new ArrayList<Curso>(mapaCurso.values()))).thenReturn(mapaCursoConceito);
//		
//		ProgramaMinterDinter programaMD = new ProgramaMinterDinter();
//		programaMD.setId(1);
//		programaMD.setTipoPrograma(solicitacao.getTipo());
//		programaMD.setProgramaIes(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino());
//		
//		when(daoMinterDinter.findByProgramaInstituicaoEnsinoTipoMinterDinter(
//				solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId(), 
//				(new Long(solicitacao.getTipo().getId())).intValue())).thenReturn(programaMD);
//		
//		lancaNegocioException(String.format(MensagemNegocioSolicitacaoMinterDinter.MSG008.getMensagem(),solicitacao.getTipo().getDescricao()));
//		
//		processador.solicitar(solicitacao);
//	}
	
	@Test
	public final void cadastro_solicitacaoDeMinterParaProgramaComSolicitacaoDeMinterEmAndamento_exception() throws DAOException, ArqException{
		
		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.PCI_MESTRADO);
		
		SolicitacaoProgramaMinterDinter solicitacaoEmAmdamento = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.PCI_MESTRADO);
		solicitacaoEmAmdamento.setId(1);
		
		ProgramaInstituicaoEnsino programaIes = new ProgramaInstituicaoEnsino(1);
		programaIes.setPrograma(new Programa(1));
		
		
		GrauAcademico grau = new GrauAcademico(27);
		
		when(daoCurso.findMapaGrauCursoAtivosByPrograma(programaIes.getPrograma().getId(), grau.getId())).thenReturn(getMapaCurso());
		
		when(daoPrograma.findConceitoByPrograma(programaIes.getPrograma().getId())).thenReturn("4");
		
		when(dao.findByProgramaInstituicaoEnsinoTipoMinterDinterSituacao(
				solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId(), 
				solicitacao.getTipo().getId(), 
				Arrays.asList(StatusSolicitacao.ENVIADA,StatusSolicitacao.AUTORIZADA,StatusSolicitacao.RETORNADA))).thenReturn(Arrays.asList(solicitacaoEmAmdamento));
		
		lancaNegocioException(String.format(MensagemNegocioSolicitacaoMinterDinter.MSG009.getMensagem(),solicitacao.getTipo().getDescricao()));
		
		processador.solicitar(solicitacao);
	}
	
	@Test
	public final void cadastro_solicitacaoDeDinterParaProgramaComSolicitacaoDeDinterEmAndamento_exception() throws DAOException, ArqException{
		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.PCI_DOUTORADO);
		
		SolicitacaoProgramaMinterDinter solicitacaoEmAmdamento = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.PCI_DOUTORADO);
		solicitacaoEmAmdamento.setId(1);
		
		ProgramaInstituicaoEnsino programaIes = new ProgramaInstituicaoEnsino(1);
		programaIes.setPrograma(new Programa(1));
		
		GrauAcademico grau = new GrauAcademico(28);
		
		when(daoCurso.findMapaGrauCursoAtivosByPrograma(programaIes.getPrograma().getId(), grau.getId())).thenReturn(getMapaCurso());
		
		when(dao.findByProgramaInstituicaoEnsinoTipoMinterDinterSituacao(
				solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId(), 
				solicitacao.getTipo().getId(), 
				Arrays.asList(StatusSolicitacao.ENVIADA,StatusSolicitacao.AUTORIZADA,StatusSolicitacao.RETORNADA))).thenReturn(Arrays.asList(solicitacaoEmAmdamento));
		
		when(daoPrograma.findConceitoByPrograma(programaIes.getPrograma().getId())).thenReturn("4");
		
		lancaNegocioException(String.format(MensagemNegocioSolicitacaoMinterDinter.MSG009.getMensagem(),solicitacao.getTipo().getDescricao()));
		
		processador.solicitar(solicitacao);
	}
	
	@Test
	public final void cadastro_anexosInvalidas_exception() throws NegocioException, DAOException, ArqException, IOException{
		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.PCI_MESTRADO);
		SolicitacaoDocumento doc = getSolicitacaoDocumento();
		doc.setArquivo(new Arquivo(0));
		
		solicitacao.getSolicitacao().getDocumentos().add(doc);
		ProgramaInstituicaoEnsino programaIes = new ProgramaInstituicaoEnsino(1);
		programaIes.setPrograma(new Programa(1));
		
		GrauAcademico grau = new GrauAcademico(27);
		
		when(daoCurso.findMapaGrauCursoAtivosByPrograma(programaIes.getPrograma().getId(), grau.getId())).thenReturn(getMapaCurso());
		
		when(daoPrograma.findConceitoByPrograma(programaIes.getPrograma().getId())).thenReturn("3");
		
		lancaNegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG012.getMensagem());
		
		processador.solicitar(solicitacao);
	}
	
	@Test
	public final void cadastro_extensaoAnexosInvalidas_exception() throws NegocioException, DAOException, ArqException{
		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.PCI_MESTRADO);
		SolicitacaoDocumento doc = getSolicitacaoDocumento();
		doc.getArquivo().setNome("TESTE.txt");
		
		solicitacao.getSolicitacao().getDocumentos().add(doc);
		ProgramaInstituicaoEnsino programaIes = new ProgramaInstituicaoEnsino(1);
		programaIes.setPrograma(new Programa(1));
		
		GrauAcademico grau = new GrauAcademico(27);
		
		when(daoCurso.findMapaGrauCursoAtivosByPrograma(programaIes.getPrograma().getId(), grau.getId())).thenReturn(getMapaCurso());
		
		when(daoPrograma.findConceitoByPrograma(programaIes.getPrograma().getId())).thenReturn("3");

		lancaNegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG010.getMensagem());
		processador.solicitar(solicitacao);
	}
	
	@Test
	public final void cadastro_anexosMuitoGrande_exception() throws NegocioException, DAOException, ArqException{
		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.PCI_MESTRADO);
		SolicitacaoDocumento doc = getSolicitacaoDocumento();
		doc.getArquivo().setTamanho(ArquivoUtil.mbyteToByte(20));
		
		GrauAcademico grau = new GrauAcademico(27);
		
		ProgramaInstituicaoEnsino programaIes = new ProgramaInstituicaoEnsino(1);
		Programa p = new Programa(1);
		programaIes.setPrograma(p);
		
		solicitacao.getSolicitacao().getDocumentos().add(doc);
		
		when(daoPrograma.findConceitoByPrograma(programaIes.getPrograma().getId())).thenReturn("5");
		when(daoCurso.findMapaGrauCursoAtivosByPrograma(programaIes.getPrograma().getId(), grau.getId())).thenReturn(getMapaCurso());
		lancaNegocioException(String.format(MensagemNegocioSolicitacaoMinterDinter.MSG011.getMensagem(),ProcessadorSolicitacaoMinterDinter.TAMANHO_MAXIMO_ANEXO_MB));
		
		processador.solicitar(solicitacao);
	}
	
	@Test
	public final void autorizacao_solicitacaoProgramaMinterDinterNula_exception() throws DAOException, ArqException{
		lancaNegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG001.getMensagem());
		
		processador.autorizar(null);
	}
	
	@Test
	public final void autorizacao_solicitacaoProgramaMinterDinterNaoPreenchida_exception() throws DAOException, ArqException{
		lancaNegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG001.getMensagem());
		
		processador.autorizar(new SolicitacaoProgramaMinterDinter());
	}
	
	@Test
	public final void autorizacao_solicitacaoSituacaoDiferenteEnviada_exception() throws DAOException, ArqException{
		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO, TipoMinterDinter.MINTER);
		solicitacao.setId(1);
		solicitacao.getSolicitacao().setId(1);
		
		when(daoHistoricoSolicitacao.findAtualBySolicitacao(solicitacao.getSolicitacao().getId())).thenReturn(getSituacao(StatusSolicitacao.HOMOLOGADA));
		
		lancaNegocioException(String.format(MensagemNegocioSolicitacaoMinterDinter.MSG016.getMensagem(),(new StatusSolicitacao(StatusSolicitacao.ENVIADA)).getDescricao()));
		
		processador.autorizar(solicitacao);
	}
	
	@Test
	public final void autorizacao_justificativaNaoPreenchida_exception() throws DAOException, ArqException{
		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO, TipoMinterDinter.MINTER);
		solicitacao.setId(1);
		solicitacao.getSolicitacao().setId(1);
		solicitacao.getSolicitacao().setObservacao(null);
		
		lancaNegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG001.getMensagem());
		
		processador.autorizar(solicitacao);
	}
	
	@Test
	public final void autorizacao_anexosInvalidas_exception() throws NegocioException, DAOException, ArqException, IOException{
		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.MINTER);
		solicitacao.setId(1);
		solicitacao.getSolicitacao().setId(1);
		
		SolicitacaoDocumento doc = getSolicitacaoDocumento();
		doc.setArquivo(new Arquivo(0));
		
		solicitacao.getSolicitacao().getDocumentos().add(doc);
		
		when(daoHistoricoSolicitacao.findAtualBySolicitacao(solicitacao.getSolicitacao().getId())).thenReturn(getSituacao(StatusSolicitacao.ENVIADA));
		
		lancaNegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG012.getMensagem());
		
		processador.autorizar(solicitacao);
	}
	
	@Test
	public final void autorizacao_extensaoAnexosInvalidas_exception() throws NegocioException, DAOException, ArqException{
		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.MINTER);
		solicitacao.setId(1);
		solicitacao.getSolicitacao().setId(1);
		
		SolicitacaoDocumento doc = getSolicitacaoDocumento();
		doc.getArquivo().setNome("TESTE.txt");
		
		solicitacao.getSolicitacao().getDocumentos().add(doc);
		
		when(daoHistoricoSolicitacao.findAtualBySolicitacao(solicitacao.getSolicitacao().getId())).thenReturn(getSituacao(StatusSolicitacao.ENVIADA));
		
		lancaNegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG010.getMensagem());
		
		processador.autorizar(solicitacao);
	}
	
	@Test
	public final void autorizacao_anexosMuitoGrande_exception() throws NegocioException, DAOException, ArqException{
		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.MINTER);
		solicitacao.setId(1);
		solicitacao.getSolicitacao().setId(1);
		
		SolicitacaoDocumento doc = getSolicitacaoDocumento();
		doc.getArquivo().setTamanho(ArquivoUtil.mbyteToByte(20));
		
		solicitacao.getSolicitacao().getDocumentos().add(doc);
		
		when(daoHistoricoSolicitacao.findAtualBySolicitacao(solicitacao.getSolicitacao().getId())).thenReturn(getSituacao(StatusSolicitacao.ENVIADA));
		
		lancaNegocioException(String.format(MensagemNegocioSolicitacaoMinterDinter.MSG011.getMensagem(),ProcessadorSolicitacaoMinterDinter.TAMANHO_MAXIMO_ANEXO_MB));
		
		processador.autorizar(solicitacao);
	}
	
	@Test
	public final void reEnviar_semIdentificadoUnico_exception() throws NegocioException, DAOException, ArqException{
		
		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.MINTER);
		
		when(daoHistoricoSolicitacao.findAtualBySolicitacao(solicitacao.getSolicitacao().getId())).thenReturn(getSituacao(StatusSolicitacao.RETORNADA));
		
		lancaNegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG001.getMensagem());
		
		processador.reEnviar(solicitacao);
	}
	
	@Test
	public final void reEnviar_tipoProjetoAlterado_exception() throws NegocioException, DAOException, ArqException{
		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.PCI_MESTRADO);
		solicitacao.setId(1);
		solicitacao.getSolicitacao().setId(1);
		
		ProgramaInstituicaoEnsino programaIes = new ProgramaInstituicaoEnsino();
		Programa p = new Programa();
		programaIes.setId(1);
		p.setId(1);
		programaIes.setPrograma(p);
		
		GrauAcademico grau = new GrauAcademico(27);

		when(daoCurso.findMapaGrauCursoAtivosByPrograma(programaIes.getPrograma().getId(), grau.getId())).thenReturn(getMapaCurso());
		when(daoHistoricoSolicitacao.findAtualBySolicitacao(solicitacao.getSolicitacao().getId())).thenReturn(getSituacao(StatusSolicitacao.RETORNADA));
		when(daoPrograma.findConceitoByPrograma(programaIes.getPrograma().getId())).thenReturn("5");
		
		SolicitacaoProgramaMinterDinter solicitacaoResultado = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.PCI_MESTRADO);
		solicitacaoResultado.setId(1);
		solicitacaoResultado.getSolicitacao().setId(1);
		solicitacaoResultado.getTipo().setId(TipoMinterDinter.PCI_DOUTORADO);
		when(dao.findByPrimaryKey(solicitacao.getId())).thenReturn(solicitacaoResultado);
		
		lancaNegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG018.getMensagem());
		
		processador.reEnviar(solicitacao);
	}
	
	@Test
	public final void reEnviar_dataInicioAnteriorAoReEnvio_exception() throws NegocioException, DAOException, ArqException{
		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.PCI_MESTRADO);
		solicitacao.setId(1);
		solicitacao.setDataInicio(CalendarUtil.decrementarDias(1));
		solicitacao.getSolicitacao().setId(1);
		
		when(daoHistoricoSolicitacao.findAtualBySolicitacao(solicitacao.getSolicitacao().getId())).thenReturn(getSituacao(StatusSolicitacao.RETORNADA));
		
		when(dao.findByPrimaryKey(solicitacao.getId())).thenReturn(solicitacao);
		
		lancaNegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG017.getMensagem());
		
		processador.reEnviar(solicitacao);
	}
	
	@Test
	public final void reEnviar_solicitacaoSituacaoDiferenteRetornada_exception() throws DAOException, ArqException{
		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO, TipoMinterDinter.PCI_MESTRADO);
		solicitacao.setId(1);
		solicitacao.getSolicitacao().setId(1);
		
		ProgramaInstituicaoEnsino programaIes = new ProgramaInstituicaoEnsino(1);
		programaIes.setPrograma(new Programa(1));

		GrauAcademico grau = new GrauAcademico(27);
		
		when(daoCurso.findMapaGrauCursoAtivosByPrograma(programaIes.getPrograma().getId(), grau.getId())).thenReturn(getMapaCurso());
		
		when(daoPrograma.findConceitoByPrograma(programaIes.getPrograma().getId())).thenReturn("4");
		
		when(daoHistoricoSolicitacao.findAtualBySolicitacao(solicitacao.getSolicitacao().getId())).thenReturn(getSituacao(StatusSolicitacao.HOMOLOGADA));
		
		lancaNegocioException(String.format(MensagemNegocioSolicitacaoMinterDinter.MSG016.getMensagem(),(new StatusSolicitacao(StatusSolicitacao.RETORNADA)).getDescricao()));
		
		processador.reEnviar(solicitacao);
	}
	
	@Test
	public final void autorizacao_usuarioNaoProReitorDaInstituicao() throws NegocioException, DAOException, ArqException{
		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO, TipoMinterDinter.MINTER);
		solicitacao.setId(1);
		solicitacao.getSolicitacao().setId(1);
		
		when(daoHistoricoSolicitacao.findAtualBySolicitacao(solicitacao.getSolicitacao().getId())).thenReturn(getSituacao(StatusSolicitacao.ENVIADA));
		
		when(daoProReitor.findByIes(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getInstituicaoEnsino().getId()))
		.thenReturn(new ProReitor());
		
		lancaNegocioException(MensagemNegocioSolicitacaoMinterDinter.MSG019.getMensagem());
		
		processador.autorizar(solicitacao);
	}
	
//	@Test
//	public final void cadastro_solicitacaoDinterComDinterInternacionalPendente_exception() throws NegocioException, DAOException, ArqException{
//		
//		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.PCI_DOUTORADO);
//		
//		lancaNegocioException(String.format(MensagemNegocioSolicitacaoMinterDinter.MSG024.getMensagem(),solicitacao.getTipo().getDescricao(), new TipoMinterDinter(TipoMinterDinter.PCI_DOUTORADO_INTERNACIONAL).getDescricao()));
//		
//		List<Integer> situacoes = new ArrayList<Integer>();
//		situacoes.add(StatusSolicitacao.ENVIADA);
//		situacoes.add(StatusSolicitacao.AUTORIZADA);
//		situacoes.add(StatusSolicitacao.RETORNADA);
//		situacoes.add(StatusSolicitacao.HOMOLOGADA);
//		
//		List<SolicitacaoProgramaMinterDinter> sol = new ArrayList<>();
//		SolicitacaoProgramaMinterDinter solicitacaoMinterDinter = new SolicitacaoProgramaMinterDinter();
//		solicitacaoMinterDinter.setId(1);
//		sol.add(solicitacaoMinterDinter);
//		
//		Programa p = new Programa();
//		p.setId(1);
//		ProgramaInstituicaoEnsino programaIes = new ProgramaInstituicaoEnsino();
//		programaIes.setId(1);
//		programaIes.setPrograma(p);
//		
//		when(daoProgramaIes.findByPrimaryKey(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId()))
//			.thenReturn(getProgramaInstituicaoEnsino(ProgramaModalidade.PROFISSIONAL));
//		
//		when(daoCurso.findMapaGrauCursoAtivosByPrograma(programaIes.getPrograma().getId())).thenReturn(null);
//		
//		when(daoPrograma.findConceitoByPrograma(programaIes.getPrograma().getId())).thenReturn("4");
//		
//		when(dao.findByProgramaInstituicaoEnsinoTipoMinterDinterSituacao(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId(), TipoMinterDinter.PCI_MESTRADO, situacoes)).thenReturn(sol);
//		
//		when(dao.findByProgramaInstituicaoEnsinoTipoMinterDinterSituacao(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId(), TipoMinterDinter.PCI_DOUTORADO_INTERNACIONAL, situacoes)).thenReturn(sol);
//		
//		List<Integer> tipos = new ArrayList<>();
//		tipos.add(TipoMinterDinter.PCI_DOUTORADO);
//		tipos.add(TipoMinterDinter.PCI_DOUTORADO_INTERNACIONAL);
//		
//		when(dao.findByProgramaInstituicaoEnsinoTipoMinterDinterNivel(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId(), tipos, situacoes, programaIes.getPrograma().getId())).thenReturn(sol);
//		
//		processador.solicitar(solicitacao);
//	}
	
//	@Test
//	public final void cadastro_solicitacaoDinterInternacionalComDinterPendente_exception() throws NegocioException, DAOException, ArqException{
//		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.PCI_DOUTORADO_INTERNACIONAL);
//		
//		lancaNegocioException(String.format(MensagemNegocioSolicitacaoMinterDinter.MSG024.getMensagem(),solicitacao.getTipo().getDescricao(), new TipoMinterDinter(TipoMinterDinter.PCI_DOUTORADO).getDescricao()));
//		
//		List<Integer> situacoes = new ArrayList<Integer>();
//		situacoes.add(StatusSolicitacao.ENVIADA);
//		situacoes.add(StatusSolicitacao.AUTORIZADA);
//		situacoes.add(StatusSolicitacao.RETORNADA);
//		situacoes.add(StatusSolicitacao.HOMOLOGADA);
//	
//		List<SolicitacaoProgramaMinterDinter> sol = new ArrayList<>();
//		SolicitacaoProgramaMinterDinter solicitacaoMinterDinter = new SolicitacaoProgramaMinterDinter();
//		solicitacaoMinterDinter.setId(1);
//		sol.add(solicitacaoMinterDinter);
//		
//		Programa p = new Programa();
//		p.setId(1);
//		ProgramaInstituicaoEnsino programaIes = new ProgramaInstituicaoEnsino();
//		programaIes.setId(1);
//		programaIes.setPrograma(p);
//		
//		when(daoProgramaIes.findByPrimaryKey(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId()))
//			.thenReturn(getProgramaInstituicaoEnsino(ProgramaModalidade.PROFISSIONAL));
//		
//		when(daoCurso.findMapaGrauCursoAtivosByPrograma(programaIes.getPrograma().getId())).thenReturn(null);
//		
//		when(daoPrograma.findConceitoByPrograma(programaIes.getPrograma().getId())).thenReturn("4");
//		
//		when(dao.findByProgramaInstituicaoEnsinoTipoMinterDinterSituacao(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId(), TipoMinterDinter.PCI_MESTRADO, situacoes)).thenReturn(sol);
//		
//		when(dao.findByProgramaInstituicaoEnsinoTipoMinterDinterSituacao(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId(), TipoMinterDinter.PCI_DOUTORADO, situacoes)).thenReturn(sol);
//		
//		List<Integer> tipos = new ArrayList<>();
//		tipos.add(TipoMinterDinter.PCI_DOUTORADO);
//		tipos.add(TipoMinterDinter.PCI_DOUTORADO_INTERNACIONAL);
//		
//		when(dao.findByProgramaInstituicaoEnsinoTipoMinterDinterNivel(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId(), tipos, situacoes, programaIes.getPrograma().getId())).thenReturn(sol);
//		
//		processador.solicitar(solicitacao);
//	}
	
//	@Test
//	public final void cadastro_solicitacaoMinterComMinterInternacionalPendente_exception() throws NegocioException, DAOException, ArqException{
//		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.PCI_MESTRADO);
//		
//		lancaNegocioException(String.format(MensagemNegocioSolicitacaoMinterDinter.MSG024.getMensagem(),solicitacao.getTipo().getDescricao(), new TipoMinterDinter(TipoMinterDinter.PCI_MESTRADO_INTERNACIONAL).getDescricao()));
//		
//		List<Integer> situacoes = new ArrayList<Integer>();
//		situacoes.add(StatusSolicitacao.ENVIADA);
//		situacoes.add(StatusSolicitacao.AUTORIZADA);
//		situacoes.add(StatusSolicitacao.RETORNADA);
//		situacoes.add(StatusSolicitacao.HOMOLOGADA);
//		
//		List<SolicitacaoProgramaMinterDinter> sol = new ArrayList<>();
//		SolicitacaoProgramaMinterDinter solicitacaoMinterDinter = new SolicitacaoProgramaMinterDinter();
//		solicitacaoMinterDinter.setId(1);
//		sol.add(solicitacaoMinterDinter);
//		
//		Programa p = new Programa();
//		p.setId(1);
//		ProgramaInstituicaoEnsino programaIes = new ProgramaInstituicaoEnsino();
//		programaIes.setId(1);
//		programaIes.setPrograma(p);
//		
//		when(daoProgramaIes.findByPrimaryKey(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId()))
//			.thenReturn(getProgramaInstituicaoEnsino(ProgramaModalidade.PROFISSIONAL));
//		
//		when(daoCurso.findMapaGrauCursoAtivosByPrograma(programaIes.getPrograma().getId())).thenReturn(null);
//		
//		when(daoPrograma.findConceitoByPrograma(programaIes.getPrograma().getId())).thenReturn("4");
//		
//		when(dao.findByProgramaInstituicaoEnsinoTipoMinterDinterSituacao(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId(), TipoMinterDinter.PCI_MESTRADO, situacoes)).thenReturn(sol);
//		
//		when(dao.findByProgramaInstituicaoEnsinoTipoMinterDinterSituacao(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId(), TipoMinterDinter.PCI_MESTRADO_INTERNACIONAL, situacoes)).thenReturn(sol);
//		
//		List<Integer> tipos = new ArrayList<>();
//		tipos.add(TipoMinterDinter.PCI_MESTRADO);
//		tipos.add(TipoMinterDinter.PCI_MESTRADO_INTERNACIONAL);
//		
//		when(dao.findByProgramaInstituicaoEnsinoTipoMinterDinterNivel(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId(), tipos, situacoes, programaIes.getPrograma().getId())).thenReturn(sol);
//		
//		processador.solicitar(solicitacao);	
//	}
//	@Test
//	public final void cadastro_solicitacaoMinterInternacionalComMinterPendente_exception() throws NegocioException, DAOException, ArqException{
//		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.PCI_MESTRADO_INTERNACIONAL);
//		
//		List<Integer> situacoes = new ArrayList<Integer>();
//		situacoes.add(StatusSolicitacao.ENVIADA);
//		situacoes.add(StatusSolicitacao.AUTORIZADA);
//		situacoes.add(StatusSolicitacao.RETORNADA);
//		situacoes.add(StatusSolicitacao.HOMOLOGADA);
//		
//		List<SolicitacaoProgramaMinterDinter> sol = new ArrayList<SolicitacaoProgramaMinterDinter>();
//		SolicitacaoProgramaMinterDinter s = new SolicitacaoProgramaMinterDinter();
//		s.setId(1);
//		sol.add(s);
//		
//		Programa p = new Programa();
//		p.setId(1);
//		ProgramaInstituicaoEnsino programaIes = new ProgramaInstituicaoEnsino();
//		programaIes.setId(1);
//		programaIes.setPrograma(p);
//		
//		when(daoProgramaIes.findByPrimaryKey(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId()))
//			.thenReturn(getProgramaInstituicaoEnsino(ProgramaModalidade.PROFISSIONAL));
//		
//		when(daoCurso.findMapaGrauCursoAtivosByPrograma(programaIes.getPrograma().getId())).thenReturn(null);
//		
//		when(daoPrograma.findConceitoByPrograma(programaIes.getPrograma().getId())).thenReturn("4");
//		
//		when(dao.findByProgramaInstituicaoEnsinoTipoMinterDinterSituacao(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId(), TipoMinterDinter.PCI_MESTRADO, situacoes)).thenReturn(sol);
//
//		when(dao.findByProgramaInstituicaoEnsinoTipoMinterDinterSituacao(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId(), TipoMinterDinter.PCI_MESTRADO, situacoes)).thenReturn(sol);
//		
//		List<Integer> tipos = new ArrayList<>();
//		tipos.add(TipoMinterDinter.PCI_MESTRADO);
//		tipos.add(TipoMinterDinter.PCI_MESTRADO_INTERNACIONAL);
//		
//		when(dao.findByProgramaInstituicaoEnsinoTipoMinterDinterNivel(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId(), tipos, situacoes, programaIes.getPrograma().getId())).thenReturn(sol);
//		
//		lancaNegocioException(String.format(MensagemNegocioSolicitacaoMinterDinter.MSG024.getMensagem(),solicitacao.getTipo().getDescricao(), new TipoMinterDinter(TipoMinterDinter.PCI_MESTRADO).getDescricao()));
//		processador.solicitar(solicitacao);	
//	}
	
	//não há um novo tipo correspondente para solicitação de minter/dinter/turma fora de sede
//	@Test
//	public final void cadastro_solicitacaoTFSMestradoComTFSInternacionalMestradoPendente_exception() throws NegocioException, DAOException, ArqException{
//		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.TURMA_FORA_SEDE_MESTRADO);
//		
//		lancaNegocioException(String.format(MensagemNegocioSolicitacaoMinterDinter.MSG022.getMensagem(),solicitacao.getTipo().getDescricao(), new TipoMinterDinter(TipoMinterDinter.TURMA_FORA_SEDE_INTERNACIONAL_MESTRADO).getDescricao()));
//		
//		List<Integer> situacoes = new ArrayList<Integer>();
//		situacoes.add(StatusSolicitacao.ENVIADA);
//		situacoes.add(StatusSolicitacao.AUTORIZADA);
//		situacoes.add(StatusSolicitacao.RETORNADA);
//		
//		List<SolicitacaoProgramaMinterDinter> sol = new ArrayList<SolicitacaoProgramaMinterDinter>();
//		SolicitacaoProgramaMinterDinter s = new SolicitacaoProgramaMinterDinter();
//		s.setId(1);
//		sol.add(s);
//		
//		when(dao.findByProgramaInstituicaoEnsinoTipoMinterDinterSituacao(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId(), TipoMinterDinter.TURMA_FORA_SEDE_INTERNACIONAL_MESTRADO, situacoes)).thenReturn(sol);
//		processador.solicitar(solicitacao);
//	}
	
//	@Test
//	public final void cadastro_solicitacaoTFSInternacionalMestradoComTFSMestradoPendente_exception() throws NegocioException, DAOException, ArqException{
//		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.TURMA_FORA_SEDE_INTERNACIONAL_MESTRADO);
//		
//		lancaNegocioException(String.format(MensagemNegocioSolicitacaoMinterDinter.MSG022.getMensagem(),solicitacao.getTipo().getDescricao(), new TipoMinterDinter(TipoMinterDinter.TURMA_FORA_SEDE_MESTRADO).getDescricao()));
//		
//		List<Integer> situacoes = new ArrayList<Integer>();
//		situacoes.add(StatusSolicitacao.ENVIADA);
//		situacoes.add(StatusSolicitacao.AUTORIZADA);
//		situacoes.add(StatusSolicitacao.RETORNADA);
//		
//		List<SolicitacaoProgramaMinterDinter> sol = new ArrayList<SolicitacaoProgramaMinterDinter>();
//		SolicitacaoProgramaMinterDinter s = new SolicitacaoProgramaMinterDinter();
//		s.setId(1);
//		sol.add(s);
//		
//		when(dao.findByProgramaInstituicaoEnsinoTipoMinterDinterSituacao(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId(), TipoMinterDinter.TURMA_FORA_SEDE_MESTRADO, situacoes)).thenReturn(sol);
//		processador.solicitar(solicitacao);
//	}
//	
//	@Test
//	public final void cadastro_solicitacaoTFSDoutoradoComTFSInternacionalDoutoradoPendente_exception() throws NegocioException, DAOException, ArqException{
//		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.TURMA_FORA_SEDE_DOUTORADO);
//		
//		lancaNegocioException(String.format(MensagemNegocioSolicitacaoMinterDinter.MSG022.getMensagem(),solicitacao.getTipo().getDescricao(), new TipoMinterDinter(TipoMinterDinter.TURMA_FORA_SEDE_INTERNACIONAL_DOUTORADO).getDescricao()));
//		
//		List<Integer> situacoes = new ArrayList<Integer>();
//		situacoes.add(StatusSolicitacao.ENVIADA);
//		situacoes.add(StatusSolicitacao.AUTORIZADA);
//		situacoes.add(StatusSolicitacao.RETORNADA);
//		
//		List<SolicitacaoProgramaMinterDinter> sol = new ArrayList<SolicitacaoProgramaMinterDinter>();
//		SolicitacaoProgramaMinterDinter s = new SolicitacaoProgramaMinterDinter();
//		s.setId(1);
//		sol.add(s);
//		
//		when(dao.findByProgramaInstituicaoEnsinoTipoMinterDinterSituacao(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId(), TipoMinterDinter.TURMA_FORA_SEDE_INTERNACIONAL_DOUTORADO, situacoes)).thenReturn(sol);
//		processador.solicitar(solicitacao);
//	}
//	@Test
//	public final void cadastro_solicitacaoTFSInternacionalDoutoradoComTFSDoutoradoPendente_exception() throws NegocioException, DAOException, ArqException{
//		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.ACADEMICO,TipoMinterDinter.TURMA_FORA_SEDE_INTERNACIONAL_DOUTORADO);
//		
//		lancaNegocioException(String.format(MensagemNegocioSolicitacaoMinterDinter.MSG022.getMensagem(),solicitacao.getTipo().getDescricao(), new TipoMinterDinter(TipoMinterDinter.TURMA_FORA_SEDE_DOUTORADO).getDescricao()));
//		
//		List<Integer> situacoes = new ArrayList<Integer>();
//		situacoes.add(StatusSolicitacao.ENVIADA);
//		situacoes.add(StatusSolicitacao.AUTORIZADA);
//		situacoes.add(StatusSolicitacao.RETORNADA);
//		
//		List<SolicitacaoProgramaMinterDinter> sol = new ArrayList<SolicitacaoProgramaMinterDinter>();
//		SolicitacaoProgramaMinterDinter s = new SolicitacaoProgramaMinterDinter();
//		s.setId(1);
//		sol.add(s);
//		
//		when(dao.findByProgramaInstituicaoEnsinoTipoMinterDinterSituacao(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId(), TipoMinterDinter.TURMA_FORA_SEDE_DOUTORADO, situacoes)).thenReturn(sol);
//		processador.solicitar(solicitacao);
//	}
	
//	@Test
//	public final void cadastro_solicitacaoDeTurmaForaDeSedeParaCursoMestradoProfissionalNotaInferior4_exception() throws DAOException, ArqException{
//
//		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.PROFISSIONAL,TipoMinterDinter.TURMA_FORA_SEDE_MESTRADO);
//		
//		GrauAcademico mestradoProf = getGrauAcademico(GrauAcademico.MESTRADO_PROFISSIONAL);
//		Curso curso = getCurso(mestradoProf);
//		Map<GrauAcademico, Curso> mapaCurso = getGrauCurso(mestradoProf, curso);
//		
//		Map<Long, String> mapaCursoConceito = getCursoConceito(curso,ProcessadorSolicitacaoMinterDinter.NOTA_MINIMA_SOLICITACAO-1);
//		
//		when(daoProgramaIes.findByPrimaryKey(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId()))
//			.thenReturn(getProgramaInstituicaoEnsino(ProgramaModalidade.PROFISSIONAL));
//		
//		when(daoCurso.findMapaGrauCursoAtivosByPrograma(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(mapaCurso);
//		
//		when(daoCurso.findMapaCursoConceito(new ArrayList<Curso>(mapaCurso.values()))).thenReturn(mapaCursoConceito);
//		
//		lancaNegocioException(
//				String.format(
//						MensagemNegocioSolicitacaoMinterDinter.MSG006.getMensagem(),
//						solicitacao.getTipo().getDescricao(),
//						TipoMinterDinterHelper.getDenominacaoGrausByTipo(solicitacao.getTipo()),
//						ProcessadorSolicitacaoMinterDinter.NOTA_MINIMA_SOLICITACAO)
//				);
//		
//		processador.solicitar(solicitacao);
//	}
	
//	@Test
//	public final void cadastro_solicitacaoDeTurmaForaDeSedeParaCursoDoutoradoProfissionalNotaInferior4_exception() throws DAOException, ArqException{
//
//		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.PROFISSIONAL,TipoMinterDinter.TURMA_FORA_SEDE_DOUTORADO);
//		
//		GrauAcademico doutoradoProf = getGrauAcademico(GrauAcademico.DOUTORADO_PROFISSIONAL);
//		Curso curso = getCurso(doutoradoProf);
//		Map<GrauAcademico, Curso> mapaCurso = getGrauCurso(doutoradoProf, curso);
//		
//		Map<Long, String> mapaCursoConceito = getCursoConceito(curso,ProcessadorSolicitacaoMinterDinter.NOTA_MINIMA_SOLICITACAO-1);
//		
//		when(daoProgramaIes.findByPrimaryKey(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId()))
//			.thenReturn(getProgramaInstituicaoEnsino(ProgramaModalidade.PROFISSIONAL));
//		
//		when(daoCurso.findMapaGrauCursoAtivosByPrograma(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(mapaCurso);
//		
//		when(daoCurso.findMapaCursoConceito(new ArrayList<Curso>(mapaCurso.values()))).thenReturn(mapaCursoConceito);
//		
//		lancaNegocioException(
//				String.format(
//						MensagemNegocioSolicitacaoMinterDinter.MSG006.getMensagem(),
//						solicitacao.getTipo().getDescricao(),
//						TipoMinterDinterHelper.getDenominacaoGrausByTipo(solicitacao.getTipo()),
//						ProcessadorSolicitacaoMinterDinter.NOTA_MINIMA_SOLICITACAO)
//				);
//		
//		processador.solicitar(solicitacao);
//	}
//	@Test
//	public final void cadastro_solicitacaoDeTurmaForaDeSedeParaProgramaComSolicitacaoDeTurmaForaDeSedeEmAndamento_exception() throws DAOException, ArqException{
//		SolicitacaoProgramaMinterDinter solicitacao = getSolicitacaoMinterDinter(ProgramaModalidade.PROFISSIONAL,TipoMinterDinter.TURMA_FORA_SEDE_DOUTORADO);
//		
//		GrauAcademico doutoradoProf = getGrauAcademico(GrauAcademico.DOUTORADO_PROFISSIONAL);
//		Curso curso = getCurso(doutoradoProf);
//		Map<GrauAcademico, Curso> mapaCurso = getGrauCurso(doutoradoProf, curso);
//		
//		Map<Long, String> mapaCursoConceito = getCursoConceito(curso,ProcessadorSolicitacaoMinterDinter.NOTA_MINIMA_SOLICITACAO);
//		
//		when(daoProgramaIes.findByPrimaryKey(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId()))
//			.thenReturn(getProgramaInstituicaoEnsino(ProgramaModalidade.PROFISSIONAL));
//		
//		when(daoCurso.findMapaGrauCursoAtivosByPrograma(solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().getId())).thenReturn(mapaCurso);
//		
//		when(daoCurso.findMapaCursoConceito(new ArrayList<Curso>(mapaCurso.values()))).thenReturn(mapaCursoConceito);
//		
//		SolicitacaoProgramaMinterDinter solicitacaoEmAmdamento = getSolicitacaoMinterDinter(ProgramaModalidade.PROFISSIONAL,TipoMinterDinter.TURMA_FORA_SEDE_DOUTORADO);
//		solicitacaoEmAmdamento.setId(1);
//		
//		when(dao.findByProgramaInstituicaoEnsinoTipoMinterDinterSituacao(
//				solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getId(), 
//				solicitacao.getTipo().getId(), 
//				Arrays.asList(StatusSolicitacao.ENVIADA,StatusSolicitacao.AUTORIZADA,StatusSolicitacao.RETORNADA))).thenReturn(Arrays.asList(solicitacaoEmAmdamento));
//		
//		lancaNegocioException(String.format(MensagemNegocioSolicitacaoMinterDinter.MSG009.getMensagem(),solicitacao.getTipo().getDescricao()));
//		
//		processador.solicitar(solicitacao);
//	}
	
}
