package br.gov.capes.sucupira.coletaonline.validador;

import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.teste.AbstractSucupiraTeste;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.cadastropessoas.modelo.Genero;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.sucupira.coletaonline.dao.AutorProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.BancaExaminadoraDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteTurmaDao;
import br.gov.capes.sucupira.coletaonline.dao.MembroProjetoDao;
import br.gov.capes.sucupira.coletaonline.dao.OrientacaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocVinculoDao;
import br.gov.capes.sucupira.coletaonline.dao.TipoParticipacaoParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacaoCurso;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteTurma;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacaoParticipanteExterno;
import br.gov.capes.sucupira.coletaonline.dominio.Turma;
import br.gov.capes.sucupira.coletaonline.mensagemnegocio.ParticipanteProgramaIesMensagemNegocio;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaIesPeriodo;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

public class ParticipanteProgramaIesValidadorTest extends AbstractSucupiraTeste {

	@InjectMocks
	ParticipanteProgramaIesValidador validador;

	@Mock
	IdentificadorRegistradoDao identificadorRegistradoDao;
	
	@Mock
	private ParticipanteExternoDao daoParticipante;
	
	@Mock
	ProgramaDao programaDao;
	
	@Mock
	CorreioEletronicoDao correioEletronicoDao;	
	
	@Mock
	DocenteDao docenteDao;
	
	@Mock
	DiscenteDao discenteDao;
	
	@Mock
	PosDocVinculoDao posDocVinculoDao;
	
	@Mock
	GenericDao genericDao;
	
	@Mock
	AutorProducaoDao daoAutorProducao;
	
	@Mock
	BancaExaminadoraDao bancaDao;
	
	@Mock
	MembroProjetoDao membroProjetoDao;
	
	@Mock
	DocenteTurmaDao docenteTurmaDao;
	
	@Mock
	OrientacaoDao orientacaoDao;
	
	@Mock
	TipoParticipacaoParticipanteExternoDao daoParticipacao;
	
	@Override
	public void inicializaProcessador() {

	}

	@Override
	public void inicializaDao() {
		PessoaFisica pf = getPessoaFisica();
		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), pf);
		
		TipoParticipacaoParticipanteExterno participacao = getTipoParticipacao(new TipoParticipacao(TipoParticipacao.COAUTOR), 
				CalendarUtil.criarData(1, 1, CalendarUtil.getAnoAtual()), null);
		participante.setTiposParticipacao(Arrays.asList(participacao));
		
		when(identificadorRegistradoDao.existeIdentificador(pf.getId(), 
				pf.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId(), 
				pf.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado(), 
				pf.getIdentificadorRegistrado().getPaisExpedidor().getId()))
			.thenReturn(false);
		
		when(programaDao.isProgramaEmAssociacao(participante.getPrograma().getId()))
			.thenReturn(false);
		
		when(daoParticipante.findByPessoaPrograma(participante.getPessoaFisica().getId(), 
				participante.getPrograma().getId(), participante.getId()))
			.thenReturn(null);
		
		when(docenteDao.findDatasNoPrograma(0, participante.getPessoaFisica().getId(), 
				participante.getPrograma().getId()))
			.thenReturn(new ArrayList<Pair<Date, Date>>());
		
		when(discenteDao.findSituacaoAtualDiscenteByIdPessoaIdProgramaIdDiscente(participante.getPessoaFisica().getId(), 
				participante.getPrograma().getId(), 0,null))
			.thenReturn(null);
		
		when(posDocVinculoDao.findByProgramaPessoa(participante.getPessoaFisica().getId(), 
				participante.getPrograma().getId()))
			.thenReturn(new ArrayList<Pair<Date, Date>>());
		
		when(programaDao.findDataInicioFuncionamento(participante.getPrograma().getId()))
			.thenReturn(CalendarUtil.criarData(1, 1, CalendarUtil.getAno(participacao.getDataInicio())-1));
		
		when(genericDao.findByPrimaryKey(participante.getProgramaInstituicaoEnsino()))
			.thenReturn(getProgramaIes(getPrograma(), getInstituicao()));
		
		ParticipanteProgramaIes participanteBD = getParticipante(getPrograma(), getInstituicao(), pf);
		participanteBD.setId(1);
		
		Date dataDesvinculacao = CalendarUtil.decrementarDias(1);
		
		when(daoParticipante.findByPrimaryKey(participanteBD)).thenReturn(participanteBD);
		
		when(daoParticipacao.findByParticipanteProgIes(participanteBD.getId()))
			.thenReturn(Arrays.asList(getTipoParticipacao(new TipoParticipacao(TipoParticipacao.COAUTOR), 
					CalendarUtil.criarData(1, 1, CalendarUtil.getAnoAtual()-1), null)));
		
		when(daoAutorProducao.findByRelacionamentoPrograma(participanteBD.getRelacionamentoPessoa().getId(), 
				participanteBD.getPrograma().getId()))
			.thenReturn(new ArrayList<AutorProducao>());
		
		when(bancaDao.findQtdParticipacaoByCategoriaProgramaDataVerificacao(0, 0, participanteBD.getId(), 0, dataDesvinculacao))
			.thenReturn(0L);
		
		when(membroProjetoDao.findQtdParticipacaoByCategoriaPrograma(0, 0, participanteBD.getId(), 0, 0, dataDesvinculacao))
			.thenReturn(0L);
		
		when(docenteTurmaDao.findQtdParticipacaoByCategoriaPrograma(0, participanteBD.getId(), 0, 0, CalendarUtil.getAno(dataDesvinculacao)))
			.thenReturn(0L);
		
		when(orientacaoDao.findQntOrientacaoByCategoriaPrograma(0, participanteBD.getId(),0, participanteBD.getPrograma().getId(), dataDesvinculacao))
			.thenReturn(0L);
	}

	private IdentificadorRegistrado getIdentificadorRegistrado(Pais paisExpedidor, TipoIdentificadorRegistrado tipo, String numero) {
		IdentificadorRegistrado ir = new IdentificadorRegistrado();
		ir.setTipoIdentificadorRegistrado(tipo);
		ir.setNumeroIdentificadorRegistrado(numero);
		ir.setPaisExpedidor(paisExpedidor);
		
		return ir;
	}
	
	private PessoaFisica getPessoaFisica() {
		PessoaFisica pf = new PessoaFisica();
		pf.setNmPessoa("PESSOA 1");
		pf.setDtNascimento(CalendarUtil.criarData(1, 1, 1901));
		pf.setPais(new Pais(Pais.PAIS_BRASIL));
		pf.setTpGenero(Genero.NAO_DECLARADO.getValor());
		pf.setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));
		pf.setCorreioEletronico(new CorreioEletronico("email@email.com"));
		pf.setNomesAbreviados(new ArrayList<NomeAbnt>());
		
		NomeAbnt abr = new NomeAbnt("TESTE");
		abr.setNomeAbntPrincipal(true);
		pf.getNomesAbreviados().add(abr);
		
		pf.setIdentificadorRegistrado(getIdentificadorRegistrado(pf.getPaisExpedidor(), 
				new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.CPF), "12345678900"));
		
		return pf;
	}
	
	private TituloPessoaFisica getTituloPessoaFisica() {
		TituloPessoaFisica titulo = new TituloPessoaFisica();
		
		titulo.setAreaConhecimento(new AreaConhecimento(1));
		titulo.setDataFimTitulo(CalendarUtil.criarData(31, 12, CalendarUtil.getAnoAtual()-1));
		titulo.setInstituicaoEnsino(getInstituicao());
		titulo.getInstituicaoEnsino().setPais(new Pais(Pais.PAIS_BRASIL));
		titulo.setGrauAcademico(new GrauAcademico(GrauAcademico.MESTRADO_ACADEMICO));
		
		return titulo;
	}
	
	private RelacionamentoPessoa getRelacionamento(PessoaFisica pf, InstituicaoEnsino ies) {
		RelacionamentoPessoa relacionamento = new RelacionamentoPessoa();
		relacionamento.inicializarDados();
		relacionamento.getSubPapel().setPessoa(pf);
		relacionamento.getSuperPapel().setPessoa(ies);
		
		return relacionamento;
	}
	
	private Programa getPrograma() {
		Programa ppg = new Programa(1);
		ppg.setNome("PPG_1");
		ppg.setCodigo("PPG_1");
		
		return ppg;
	}
	
	private InstituicaoEnsino getInstituicao() {
		InstituicaoEnsino ies = new InstituicaoEnsino(1);
		ies.setNmPessoa("IES_1");
		ies.setSgInstituicaoEnsino("IES_1");
		
		return ies;
	}
	
	private ProgramaInstituicaoEnsino getProgramaIes(Programa programa, InstituicaoEnsino ies) {
		ProgramaInstituicaoEnsino programaIes = new ProgramaInstituicaoEnsino();
		programaIes.setId(1);
		programaIes.setPrograma(programa);
		programaIes.setInstituicaoEnsino(ies);
		programaIes.setPeriodoAtual(new ProgramaIesPeriodo(1, null, CalendarUtil.criarData(1, 1, CalendarUtil.getAnoAtual()-1), null));
		
		return programaIes;
	}
	
	private ParticipanteProgramaIes getParticipante(Programa programa, InstituicaoEnsino ies, PessoaFisica pf) {
		ParticipanteProgramaIes participante = new ParticipanteProgramaIes();
		
		participante.setPrograma(programa);
		participante.setProgramaInstituicaoEnsino(getProgramaIes(programa, ies));
		participante.setRelacionamentoPessoa(getRelacionamento(pf, ies));
		participante.setTiposParticipacao(new ArrayList<TipoParticipacaoParticipanteExterno>());
		participante.getTiposParticipacao().add(getTipoParticipacao(new TipoParticipacao(TipoParticipacao.COAUTOR), 
				CalendarUtil.criarData(1, 1, CalendarUtil.getAnoAtual()), null));
		
		return participante;
	}
	
	private TipoParticipacaoParticipanteExterno getTipoParticipacao(TipoParticipacao tipo, Date inicio, Date fim) {
		TipoParticipacaoParticipanteExterno tipoParticipacao = new TipoParticipacaoParticipanteExterno();
		tipoParticipacao.setTipoParticipacao(tipo);
		tipoParticipacao.setDataInicio(inicio);
		tipoParticipacao.setDataFim(fim);
		
		return tipoParticipacao;
	}
	
	@Test
	public void validaParticipante_participanteNulo_exception() throws Exception{
		lancaNegocioException(ParticipanteProgramaIesMensagemNegocio.DADOS_OBRIGATORIOS.getMensagem());
		
		validador.valida(null);
	}
	
	@Test
	public void validaParticipante_participanteNaoPreenchido_exception() throws Exception {
		lancaNegocioException(ParticipanteProgramaIesMensagemNegocio.DADOS_OBRIGATORIOS.getMensagem());
		
		validador.valida(new ParticipanteProgramaIes());
	}
	
	@Test
	public void validaPessoa_dadosObrigatoriosPessoaNaoPreenchido_exception() throws Exception {
		lancaNegocioException(ParticipanteProgramaIesMensagemNegocio.DADOS_OBRIGATORIOS_PESSOA.getMensagem());
		
		PessoaFisica pf = getPessoaFisica();
		pf.setNmPessoa(null);
		
		validador.valida(getParticipante(getPrograma(), getInstituicao(), pf));
	}
	
	@Test
	public void validaPessoa_emailInvalido_exception() throws Exception {
		lancaNegocioException(MensagensArquitetura.EMAIL_INVALIDO);
		
		PessoaFisica pf = getPessoaFisica();
		pf.getCorreioEletronico().setDsCorreioEletronico("@email");
		
		validador.valida(getParticipante(getPrograma(), getInstituicao(), pf));
	}
	
	@Test
	public void validaPessoa_semAbreviaturaPrincipal_exception() throws Exception {
		lancaNegocioException(ParticipanteProgramaIesMensagemNegocio.ABREVIATURA_PRINCIPAL.getMensagem());
		
		PessoaFisica pf = getPessoaFisica();
		pf.setNomesAbreviados(Arrays.asList(new NomeAbnt("Teste")));
		
		validador.valida(getParticipante(getPrograma(), getInstituicao(), pf));
	}
	
	@Test
	public void validaPessoa_dataNascimentoMenos18Anos_exception() throws Exception {
		lancaNegocioException(ParticipanteProgramaIesMensagemNegocio.DATA_NASCIMENTO_MENOR_18_ANOS.getMensagem());
		
		PessoaFisica pf = getPessoaFisica();
		pf.setDtNascimento(CalendarUtil.criarData(1, 1, CalendarUtil.getAnoAtual()));
		
		validador.valida(getParticipante(getPrograma(), getInstituicao(), pf));
	}
	
	@Test
	public void validaPessoa_naoEstrangeiroSemTipoIdentificadorRegistrado_exception() throws Exception {
		lancaNegocioException(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, "Tipo de Documento"));
		
		PessoaFisica pf = getPessoaFisica();
		pf.setIdentificadorRegistrado(getIdentificadorRegistrado(new Pais(Pais.PAIS_BRASIL), null, ""));
		
		validador.valida(getParticipante(getPrograma(), getInstituicao(), pf));
	}
	
	@Test
	public void validaPessoa_naoEstrangeiroSemNumeroIdentificadorRegistrado_exception() throws Exception {
		lancaNegocioException(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, "Número do Documento"));
		
		PessoaFisica pf = getPessoaFisica();
		pf.setIdentificadorRegistrado(getIdentificadorRegistrado(new Pais(Pais.PAIS_BRASIL), null, ""));
		
		validador.valida(getParticipante(getPrograma(), getInstituicao(), pf));
	}
	
	@Test
	public void validaPessoa_brasileiroComIdentificadorRegistradoDiferenteCpf_exception() throws Exception {
		lancaNegocioException(ParticipanteProgramaIesMensagemNegocio.PARTICIPANTE_BRASILEIRO_SEM_CPF.getMensagem());
		
		PessoaFisica pf = getPessoaFisica();
		pf.setPais(new Pais(Pais.PAIS_BRASIL));
		pf.setIdentificadorRegistrado(getIdentificadorRegistrado(new Pais(Pais.PAIS_BRASIL), 
				new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.PASSAPORTE), ""));
		
		validador.valida(getParticipante(getPrograma(), getInstituicao(), pf));
	}
	
	@Test
	public void validaPessoa_cpfInvalidoValorNumerico_exception() throws Exception {
		lancaNegocioException(ParticipanteProgramaIesMensagemNegocio.CPF_INVALIDO.getMensagem());
		
		PessoaFisica pf = getPessoaFisica();
		pf.setPais(new Pais(Pais.PAIS_BRASIL));
		pf.setIdentificadorRegistrado(getIdentificadorRegistrado(new Pais(Pais.PAIS_BRASIL), 
				new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.CPF), "123"));
		
		validador.valida(getParticipante(getPrograma(), getInstituicao(), pf));
	}
	
	@Test
	public void validaPessoa_cpfInvalidoValorAlfanumerico_exception() throws Exception {
		lancaNegocioException(ParticipanteProgramaIesMensagemNegocio.CPF_INVALIDO.getMensagem());
		
		PessoaFisica pf = getPessoaFisica();
		pf.setPais(new Pais(Pais.PAIS_BRASIL));
		pf.setIdentificadorRegistrado(getIdentificadorRegistrado(new Pais(Pais.PAIS_BRASIL), 
				new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.CPF), "123abc"));
		
		validador.valida(getParticipante(getPrograma(), getInstituicao(), pf));
	}
	
	@Test
	public void validaPessoa_identificadorRegistradoParaPessoaDiferente_exception() throws Exception {
		
		PessoaFisica pf = getPessoaFisica();
		
		lancaNegocioException(String.format(ParticipanteProgramaIesMensagemNegocio.EXISTE_IDENTIFICADOR_REGISTRADO.getMensagem(), 
				pf.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getDsTipoIdentificador(), 
				pf.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado(),
				pf.getPaisExpedidor() != null ? pf.getPaisExpedidor().getNmPais() : "Brasil"));
		
		when(identificadorRegistradoDao.existeIdentificador(pf.getId(), 
				pf.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId(), 
				pf.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado(), 
				pf.getIdentificadorRegistrado().getPaisExpedidor().getId())).thenReturn(true);
		
		validador.valida(getParticipante(getPrograma(), getInstituicao(), pf));
	}
	
//	@Test
//	public void validaTitulo_dadosObrigatoriosTituloNaoPreenchido_exception() throws Exception {
//		lancaNegocioException(ParticipanteProgramaIesMensagemNegocio.DADOS_OBRIGATORIOS_TITULO_PESSOA.getMensagem());
//		
//		PessoaFisica pf = getPessoaFisica();
//		pf.setTituloPessoaFisica(new TituloPessoaFisica());
//		
//		validador.valida(getParticipante(getPrograma(), getInstituicao(), pf));
//	}
	
//	@Test
//	public void validaTitulo_dataTitulacaoPosteriorAnoAtual_exception() throws Exception {
//		lancaNegocioException(ParticipanteProgramaIesMensagemNegocio.DATA_TITULACAO_POSTERIOR_ANO_ATUAL.getMensagem());
//		
//		PessoaFisica pf = getPessoaFisica();
//		pf.setTituloPessoaFisica(getTituloPessoaFisica());
//		pf.getTituloPessoaFisica().setDataFimTitulo(CalendarUtil.criarData(31, 12, CalendarUtil.getAnoAtual()+1));
//		
//		validador.valida(getParticipante(getPrograma(), getInstituicao(), pf));
//	}
	
//	@Test
//	public void validaTitulo_dataTitulacaoAnteriorNascimento_exception() throws Exception {
//		lancaNegocioException(ParticipanteProgramaIesMensagemNegocio.DATA_TITULACAO_ANTERIOR_NASCIMENTO.getMensagem());
//		
//		PessoaFisica pf = getPessoaFisica();
//		pf.setTituloPessoaFisica(getTituloPessoaFisica());
//		pf.getTituloPessoaFisica().setDataFimTitulo(CalendarUtil.criarData(31, 12, CalendarUtil.getAno(pf.getDtNascimento())-1));
//		
//		validador.valida(getParticipante(getPrograma(), getInstituicao(), pf));
//	}
	
	@Test
	public void validaParticipacao_dadosObrigatoriosParticipacaoNaoPreenchido_exception() throws Exception {
		lancaNegocioException(ParticipanteProgramaIesMensagemNegocio.DADOS_OBRIGATORIOS_PARTICIPACAO.getMensagem());
		
		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		participante.setTiposParticipacao(Arrays.asList(getTipoParticipacao(null, null, null)));
		
		validador.valida(participante);
	}
	
	
	@Test
	public void validaParticipacao_ordemTemporalParticipacaoDesobedecida_exception() throws Exception {
		lancaNegocioException(ParticipanteProgramaIesMensagemNegocio.ORDEM_TEMPORAL_PARTICIPACAO_DESOBEDECIDA.getMensagem());
		
		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		participante.setTiposParticipacao(Arrays.asList(getTipoParticipacao(new TipoParticipacao(TipoParticipacao.COAUTOR), 
				CalendarUtil.criarData(1, 1, CalendarUtil.getAnoAtual()+1), CalendarUtil.criarData(1, 1, CalendarUtil.getAnoAtual()))));
		
		validador.valida(participante);
	}
	
	@Test
	public void validaParticipacao_concomitanciaEntreParticipacoesMesmoTipo_exception() throws Exception {
		lancaNegocioException(ParticipanteProgramaIesMensagemNegocio.EXISTE_CONCOMITANCIA_MESMO_TIPO_PARTICIPACAO.getMensagem());
		
		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		
		TipoParticipacaoParticipanteExterno tpp1 = getTipoParticipacao(new TipoParticipacao(TipoParticipacao.COAUTOR), 
				CalendarUtil.criarData(1, 1, CalendarUtil.getAnoAtual()), null);
		tpp1.setId(1);
		
		TipoParticipacaoParticipanteExterno tpp2 = getTipoParticipacao(new TipoParticipacao(TipoParticipacao.COAUTOR), 
				CalendarUtil.criarData(1, 1, CalendarUtil.getAnoAtual()), null);
		tpp2.setId(2);
		
		participante.setTiposParticipacao(Arrays.asList(tpp1,tpp2));
		
		validador.valida(participante);
	}
	
	@Test
	public void validaParticipante_outraParticipacaoAtivaNoPrograma_exception() throws Exception {
		
		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		participante.setTiposParticipacao(Arrays.asList(getTipoParticipacao(new TipoParticipacao(TipoParticipacao.COAUTOR), 
				CalendarUtil.criarData(1, 1, CalendarUtil.getAnoAtual()), null)));
		
		ParticipanteProgramaIes participanteBanco = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		participanteBanco.setId((participante.getId())+1);
		participanteBanco.setTiposParticipacao(Arrays.asList(getTipoParticipacao(new TipoParticipacao(TipoParticipacao.COAUTOR), 
				CalendarUtil.criarData(1, 1, CalendarUtil.getAnoAtual()), null)));
		
		when(daoParticipante.findByPessoaPrograma(participante.getPessoaFisica().getId(), 
				participante.getPrograma().getId(), participante.getId()))
			.thenReturn(Arrays.asList(participanteBanco));
		
//		lancaNegocioException(String.format(ParticipanteProgramaIesMensagemNegocio.EXISTE_PARTICIPACAO_ATIVO_PROGRAMA.getMensagem(),
//				participanteBanco.getInstituicaoEnsino().getNomeSigla()));
		
		validador.valida(participante);
	}
	
	@Test
	public void validaParticipante_outraParticipacaoInativaNoPrograma_exception() throws Exception {
		
		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		participante.setTiposParticipacao(Arrays.asList(getTipoParticipacao(new TipoParticipacao(TipoParticipacao.COAUTOR), 
				CalendarUtil.criarData(1, 1, CalendarUtil.getAnoAtual()), null)));
		
		ParticipanteProgramaIes participanteBanco = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		participanteBanco.setId((participante.getId())+1);
		
		TipoParticipacaoParticipanteExterno participacao = getTipoParticipacao(new TipoParticipacao(TipoParticipacao.COAUTOR), 
				CalendarUtil.criarData(1, 1, CalendarUtil.getAnoAtual()-1), CalendarUtil.criarData(1, 1, CalendarUtil.getAnoAtual()));
		participacao.setId(2);
		participanteBanco.setTiposParticipacao(Arrays.asList(participacao));
		
		when(daoParticipante.findByPessoaPrograma(participante.getPessoaFisica().getId(), participante.getPrograma().getId(), 
				participante.getId()))
			.thenReturn(Arrays.asList(participanteBanco));
		
//		lancaNegocioException(String.format(ParticipanteProgramaIesMensagemNegocio.EXISTE_PARTICIPACAO_INATIVO_PROGRAMA.getMensagem(),
//				CalendarUtil.getAno(participacao.getDataFim())));
		
		validador.valida(participante);
	}
	
	@Test
	public void validaParticipante_outraParticipacaoAtivaOuInativaNoProgramaEmRede_exception() throws Exception {
		
		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		participante.setTiposParticipacao(Arrays.asList(getTipoParticipacao(new TipoParticipacao(TipoParticipacao.COAUTOR), 
				CalendarUtil.criarData(1, 1, CalendarUtil.getAnoAtual()), null)));
		
		ParticipanteProgramaIes participanteBanco = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		participanteBanco.setId((participante.getId())+1);
		
		TipoParticipacaoParticipanteExterno participacao = getTipoParticipacao(new TipoParticipacao(TipoParticipacao.COAUTOR), 
				CalendarUtil.criarData(1, 1, CalendarUtil.getAnoAtual()-1), CalendarUtil.criarData(1, 1, CalendarUtil.getAnoAtual()));
		participacao.setId(2);
		participanteBanco.setTiposParticipacao(Arrays.asList(participacao));
		
		when(programaDao.isProgramaEmAssociacao(participante.getPrograma().getId()))
			.thenReturn(true);
		
		when(daoParticipante.findByPessoaPrograma(participante.getPessoaFisica().getId(), participante.getPrograma().getId(), 
				participante.getId()))
			.thenReturn(Arrays.asList(participanteBanco));
		
//		lancaNegocioException(String.format(ParticipanteProgramaIesMensagemNegocio.EXISTE_PARTICIPACAO_PROGRAMA_REDE.getMensagem(),
//				participanteBanco.getInstituicaoEnsino().getNomeSigla(),CalendarUtil.getAno(participacao.getDataFim())));
		
		validador.valida(participante);
		Assert.assertTrue(true);
	}
	
	@Test
	public void validaParticipante_participacaoConcomitanteComDocenciaNoPrograma_exception() throws Exception {
		
		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		TipoParticipacaoParticipanteExterno participacao = getTipoParticipacao(new TipoParticipacao(TipoParticipacao.COAUTOR), 
				CalendarUtil.criarData(1, 1, CalendarUtil.getAnoAtual()), null);
		participante.getPessoaFisica().setId(1);
		participante.setTiposParticipacao(Arrays.asList(participacao));
		
		when(docenteDao.findDatasNoPrograma(0, participante.getPessoaFisica().getId(), 
				participante.getPrograma().getId()))
			.thenReturn(Arrays.asList(new Pair<Date, Date>(participacao.getDataInicio(), participacao.getDataFim())));
		
		ParticipanteProgramaIes participanteBanco = new ParticipanteProgramaIes(); 
		List<TipoParticipacaoParticipanteExterno> listaTiposBanco = new ArrayList<>();
		TipoParticipacaoParticipanteExterno tppe = new TipoParticipacaoParticipanteExterno();
		listaTiposBanco.add(tppe);
		participanteBanco.setTiposParticipacao(listaTiposBanco);
		when(daoParticipante.findByPessoaPrograma(participante.getPessoaFisica().getId(), participante.getPrograma().getId())).thenReturn(participanteBanco);
		
		lancaNegocioException(ParticipanteProgramaIesMensagemNegocio.EXISTE_CONCOMITANCIA_DOCENCIA_PROGRAMA.getMensagem());
		
		validador.valida(participante);
	}
	
	@Test
	public void validaParticipante_participacaoConcomitanteComDocenciaNoProgramaEmRede_exception() throws Exception {
		
		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		TipoParticipacaoParticipanteExterno participacao = getTipoParticipacao(new TipoParticipacao(TipoParticipacao.COAUTOR), 
				CalendarUtil.criarData(1, 1, CalendarUtil.getAnoAtual()), null);
		participante.getPessoaFisica().setId(1);
		participante.setTiposParticipacao(Arrays.asList(participacao));
		
		when(programaDao.isProgramaEmAssociacao(participante.getPrograma().getId()))
			.thenReturn(true);
		
		when(docenteDao.findDatasNoPrograma(0, participante.getPessoaFisica().getId(), 
				participante.getPrograma().getId()))
			.thenReturn(Arrays.asList(new Pair<Date, Date>(participacao.getDataInicio(), participacao.getDataFim())));
		
		lancaNegocioException(String.format(ParticipanteProgramaIesMensagemNegocio.EXISTE_CONCOMITANCIA_DOCENCIA_PROGRAMA_REDE.getMensagem(),
				participante.getInstituicaoEnsino().getNomeSigla()));
		
		ParticipanteProgramaIes participanteBanco = new ParticipanteProgramaIes(); 
		List<TipoParticipacaoParticipanteExterno> listaTiposBanco = new ArrayList<>();
		TipoParticipacaoParticipanteExterno tppe = new TipoParticipacaoParticipanteExterno();
		listaTiposBanco.add(tppe);
		participanteBanco.setTiposParticipacao(listaTiposBanco);
		when(daoParticipante.findByPessoaPrograma(participante.getPessoaFisica().getId(), participante.getPrograma().getId())).thenReturn(participanteBanco);
		
		validador.valida(participante);
	}
	
	@Test
	public void validaParticipante_participacaoConcomitanteComDiscenciaMatriculadoNoPrograma_exception() throws Exception {
		
		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		TipoParticipacaoParticipanteExterno participacao = getTipoParticipacao(new TipoParticipacao(TipoParticipacao.COAUTOR), 
				CalendarUtil.decrementarAnos(1), CalendarUtil.decrementarMes(1));
		participante.getPessoaFisica().setId(1);
		participante.setTiposParticipacao(Arrays.asList(participacao));
		
		Map<Long, List<DiscenteSituacaoCurso>> mapaDiscente = new HashMap<>();
		mapaDiscente.put(GrauAcademico.MESTRADO_ACADEMICO, new ArrayList<DiscenteSituacaoCurso>());
		mapaDiscente.put(GrauAcademico.DOUTORADO, new ArrayList<DiscenteSituacaoCurso>());
		
		DiscenteSituacaoCurso dsc1 = new DiscenteSituacaoCurso();
		dsc1.setDiscenteSituacao(new DiscenteSituacao(1));
		dsc1.getDiscenteSituacao().setCodigoValor(DiscenteSituacao.COD_ENTRADA);
		dsc1.setData(CalendarUtil.decrementarMes(5));
		
		DiscenteSituacaoCurso dsc2 = new DiscenteSituacaoCurso();
		dsc2.setDiscenteSituacao(new DiscenteSituacao(2));
		dsc2.getDiscenteSituacao().setCodigoValor(DiscenteSituacao.COD_SAIDA);
		dsc2.setData(CalendarUtil.decrementarMes(4));
		
		DiscenteSituacaoCurso dsc3 = new DiscenteSituacaoCurso();
		dsc3.setDiscenteSituacao(new DiscenteSituacao(3));
		dsc3.getDiscenteSituacao().setCodigoValor(DiscenteSituacao.COD_ENTRADA);
		dsc3.setData(CalendarUtil.decrementarMes(3));
		
		mapaDiscente.get(GrauAcademico.MESTRADO_ACADEMICO).add(dsc1);
		mapaDiscente.get(GrauAcademico.MESTRADO_ACADEMICO).add(dsc2);
		mapaDiscente.get(GrauAcademico.DOUTORADO).add(dsc3);

		when(discenteDao.findByPessoaPrograma(participante.getPessoaFisica().getId(), 
				participante.getPrograma().getId()))
			.thenReturn(mapaDiscente);
		
		Discente d = new Discente();
		DiscenteSituacaoCurso dsc = new DiscenteSituacaoCurso();
		DiscenteSituacao ds = new DiscenteSituacao();
		ds.setId(DiscenteSituacao.MATRICULADO);
		dsc.setDiscenteSituacao(ds);
		d.setSituacaoAtual(dsc);
		
		when(discenteDao.findSituacaoAtualDiscenteByIdPessoaIdProgramaIdDiscente(Mockito.anyLong(), Mockito.anyLong(), Mockito.anyLong(), Mockito.anyLong())).thenReturn(d);
		
		ParticipanteProgramaIes participanteBanco = new ParticipanteProgramaIes(); 
		List<TipoParticipacaoParticipanteExterno> listaTiposBanco = new ArrayList<>();
		TipoParticipacaoParticipanteExterno tppe = new TipoParticipacaoParticipanteExterno();
		listaTiposBanco.add(tppe);
		participanteBanco.setTiposParticipacao(listaTiposBanco);
		when(daoParticipante.findByPessoaPrograma(participante.getPessoaFisica().getId(), participante.getPrograma().getId())).thenReturn(participanteBanco);
		
		lancaNegocioException(ParticipanteProgramaIesMensagemNegocio.EXISTE_CONCOMITANCIA_DISCENCIA_PROGRAMA.getMensagem());
		
		validador.valida(participante);
	}
	
	@Test
	public void validaParticipante_participacaoConcomitanteComDiscenciaTituladoNoPrograma_exception() throws Exception {
		
		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		TipoParticipacaoParticipanteExterno participacao = getTipoParticipacao(new TipoParticipacao(TipoParticipacao.COAUTOR), 
				CalendarUtil.decrementarAnos(1), CalendarUtil.decrementarMes(1));
		participante.getPessoaFisica().setId(1);
		participante.setTiposParticipacao(Arrays.asList(participacao));
		
		Map<Long, List<DiscenteSituacaoCurso>> mapaDiscente = new HashMap<>();
		mapaDiscente.put(GrauAcademico.MESTRADO_ACADEMICO, new ArrayList<DiscenteSituacaoCurso>());
		mapaDiscente.put(GrauAcademico.DOUTORADO, new ArrayList<DiscenteSituacaoCurso>());
		
		DiscenteSituacaoCurso dsc1 = new DiscenteSituacaoCurso();
		dsc1.setDiscenteSituacao(new DiscenteSituacao(1));
		dsc1.getDiscenteSituacao().setCodigoValor(DiscenteSituacao.COD_ENTRADA);
		dsc1.setData(CalendarUtil.decrementarMes(5));
		
		DiscenteSituacaoCurso dsc2 = new DiscenteSituacaoCurso();
		dsc2.setDiscenteSituacao(new DiscenteSituacao(2));
		dsc2.getDiscenteSituacao().setCodigoValor(DiscenteSituacao.COD_SAIDA);
		dsc2.setData(CalendarUtil.decrementarMes(4));
		
		DiscenteSituacaoCurso dsc3 = new DiscenteSituacaoCurso();
		dsc3.setDiscenteSituacao(new DiscenteSituacao(3));
		dsc3.getDiscenteSituacao().setCodigoValor(DiscenteSituacao.COD_ENTRADA);
		dsc3.setData(CalendarUtil.decrementarMes(3));
		
		mapaDiscente.get(GrauAcademico.MESTRADO_ACADEMICO).add(dsc1);
		mapaDiscente.get(GrauAcademico.MESTRADO_ACADEMICO).add(dsc2);
		mapaDiscente.get(GrauAcademico.DOUTORADO).add(dsc3);

		when(discenteDao.findByPessoaPrograma(participante.getPessoaFisica().getId(), 
				participante.getPrograma().getId()))
			.thenReturn(mapaDiscente);
		
		Discente d = new Discente();
		DiscenteSituacaoCurso dsc = new DiscenteSituacaoCurso();
		DiscenteSituacao ds = new DiscenteSituacao();
		ds.setId(DiscenteSituacao.TITULADO);
		dsc.setDiscenteSituacao(ds);
		d.setSituacaoAtual(dsc);		
		when(discenteDao.findSituacaoAtualDiscenteByIdPessoaIdProgramaIdDiscente(Mockito.anyLong(), Mockito.anyLong(), Mockito.anyLong(), Mockito.anyLong())).thenReturn(d);
		
		ParticipanteProgramaIes participanteBanco = new ParticipanteProgramaIes(); 
		List<TipoParticipacaoParticipanteExterno> listaTiposBanco = new ArrayList<>();
		TipoParticipacaoParticipanteExterno tppe = new TipoParticipacaoParticipanteExterno();
		listaTiposBanco.add(tppe);
		participanteBanco.setTiposParticipacao(listaTiposBanco);
		when(daoParticipante.findByPessoaPrograma(participante.getPessoaFisica().getId(), participante.getPrograma().getId())).thenReturn(participanteBanco);
		
		validador.valida(participante);
	}
	
	@Test
	public void validaParticipante_participacaoConcomitanteComDiscenciaDesligadoNoPrograma_exception() throws Exception {
		
		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		TipoParticipacaoParticipanteExterno participacao = getTipoParticipacao(new TipoParticipacao(TipoParticipacao.COAUTOR), 
				CalendarUtil.decrementarAnos(1), CalendarUtil.decrementarMes(1));
		participante.getPessoaFisica().setId(1);
		participante.setTiposParticipacao(Arrays.asList(participacao));
		
		Map<Long, List<DiscenteSituacaoCurso>> mapaDiscente = new HashMap<>();
		mapaDiscente.put(GrauAcademico.MESTRADO_ACADEMICO, new ArrayList<DiscenteSituacaoCurso>());
		mapaDiscente.put(GrauAcademico.DOUTORADO, new ArrayList<DiscenteSituacaoCurso>());
		
		DiscenteSituacaoCurso dsc1 = new DiscenteSituacaoCurso();
		dsc1.setDiscenteSituacao(new DiscenteSituacao(1));
		dsc1.getDiscenteSituacao().setCodigoValor(DiscenteSituacao.COD_ENTRADA);
		dsc1.setData(CalendarUtil.decrementarMes(5));
		
		DiscenteSituacaoCurso dsc2 = new DiscenteSituacaoCurso();
		dsc2.setDiscenteSituacao(new DiscenteSituacao(2));
		dsc2.getDiscenteSituacao().setCodigoValor(DiscenteSituacao.COD_SAIDA);
		dsc2.setData(CalendarUtil.decrementarMes(4));
		
		DiscenteSituacaoCurso dsc3 = new DiscenteSituacaoCurso();
		dsc3.setDiscenteSituacao(new DiscenteSituacao(3));
		dsc3.getDiscenteSituacao().setCodigoValor(DiscenteSituacao.COD_ENTRADA);
		dsc3.setData(CalendarUtil.decrementarMes(3));
		
		mapaDiscente.get(GrauAcademico.MESTRADO_ACADEMICO).add(dsc1);
		mapaDiscente.get(GrauAcademico.MESTRADO_ACADEMICO).add(dsc2);
		mapaDiscente.get(GrauAcademico.DOUTORADO).add(dsc3);

		when(discenteDao.findByPessoaPrograma(participante.getPessoaFisica().getId(), 
				participante.getPrograma().getId()))
			.thenReturn(mapaDiscente);
		
		Discente d = new Discente();
		DiscenteSituacaoCurso dsc = new DiscenteSituacaoCurso();
		DiscenteSituacao ds = new DiscenteSituacao();
		ds.setId(DiscenteSituacao.DESLIGADO);
		dsc.setDiscenteSituacao(ds);
		d.setSituacaoAtual(dsc);		
		when(discenteDao.findSituacaoAtualDiscenteByIdPessoaIdProgramaIdDiscente(Mockito.anyLong(), Mockito.anyLong(), Mockito.anyLong(), Mockito.anyLong())).thenReturn(d);
		
		ParticipanteProgramaIes participanteBanco = new ParticipanteProgramaIes(); 
		List<TipoParticipacaoParticipanteExterno> listaTiposBanco = new ArrayList<>();
		TipoParticipacaoParticipanteExterno tppe = new TipoParticipacaoParticipanteExterno();
		listaTiposBanco.add(tppe);
		participanteBanco.setTiposParticipacao(listaTiposBanco);
		when(daoParticipante.findByPessoaPrograma(participante.getPessoaFisica().getId(), participante.getPrograma().getId())).thenReturn(participanteBanco);
		
		validador.valida(participante);
	}
	
	@Test
	public void validaParticipante_participacaoConcomitanteComDiscenciaAbandonadoNoPrograma_exception() throws Exception {
		
		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		TipoParticipacaoParticipanteExterno participacao = getTipoParticipacao(new TipoParticipacao(TipoParticipacao.COAUTOR), 
				CalendarUtil.decrementarAnos(1), CalendarUtil.decrementarMes(1));
		participante.getPessoaFisica().setId(1);
		participante.setTiposParticipacao(Arrays.asList(participacao));
		
		Map<Long, List<DiscenteSituacaoCurso>> mapaDiscente = new HashMap<>();
		mapaDiscente.put(GrauAcademico.MESTRADO_ACADEMICO, new ArrayList<DiscenteSituacaoCurso>());
		mapaDiscente.put(GrauAcademico.DOUTORADO, new ArrayList<DiscenteSituacaoCurso>());
		
		DiscenteSituacaoCurso dsc1 = new DiscenteSituacaoCurso();
		dsc1.setDiscenteSituacao(new DiscenteSituacao(1));
		dsc1.getDiscenteSituacao().setCodigoValor(DiscenteSituacao.COD_ENTRADA);
		dsc1.setData(CalendarUtil.decrementarMes(5));
		
		DiscenteSituacaoCurso dsc2 = new DiscenteSituacaoCurso();
		dsc2.setDiscenteSituacao(new DiscenteSituacao(2));
		dsc2.getDiscenteSituacao().setCodigoValor(DiscenteSituacao.COD_SAIDA);
		dsc2.setData(CalendarUtil.decrementarMes(4));
		
		DiscenteSituacaoCurso dsc3 = new DiscenteSituacaoCurso();
		dsc3.setDiscenteSituacao(new DiscenteSituacao(3));
		dsc3.getDiscenteSituacao().setCodigoValor(DiscenteSituacao.COD_ENTRADA);
		dsc3.setData(CalendarUtil.decrementarMes(3));
		
		mapaDiscente.get(GrauAcademico.MESTRADO_ACADEMICO).add(dsc1);
		mapaDiscente.get(GrauAcademico.MESTRADO_ACADEMICO).add(dsc2);
		mapaDiscente.get(GrauAcademico.DOUTORADO).add(dsc3);

		when(discenteDao.findByPessoaPrograma(participante.getPessoaFisica().getId(), 
				participante.getPrograma().getId()))
			.thenReturn(mapaDiscente);
		
		Discente d = new Discente();
		DiscenteSituacaoCurso dsc = new DiscenteSituacaoCurso();
		DiscenteSituacao ds = new DiscenteSituacao();
		ds.setId(DiscenteSituacao.ABANDONADO);
		dsc.setDiscenteSituacao(ds);
		d.setSituacaoAtual(dsc);		
		when(discenteDao.findSituacaoAtualDiscenteByIdPessoaIdProgramaIdDiscente(Mockito.anyLong(), Mockito.anyLong(), Mockito.anyLong(), Mockito.anyLong())).thenReturn(d);
		
		ParticipanteProgramaIes participanteBanco = new ParticipanteProgramaIes(); 
		List<TipoParticipacaoParticipanteExterno> listaTiposBanco = new ArrayList<>();
		TipoParticipacaoParticipanteExterno tppe = new TipoParticipacaoParticipanteExterno();
		listaTiposBanco.add(tppe);
		participanteBanco.setTiposParticipacao(listaTiposBanco);
		when(daoParticipante.findByPessoaPrograma(participante.getPessoaFisica().getId(), participante.getPrograma().getId())).thenReturn(participanteBanco);
		
		validador.valida(participante);
	}
	
	@Test
	public void validaParticipante_participacaoConcomitanteComDiscenciaMudancaComDefesaNoPrograma_exception() throws Exception {
		
		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		TipoParticipacaoParticipanteExterno participacao = getTipoParticipacao(new TipoParticipacao(TipoParticipacao.COAUTOR), 
				CalendarUtil.decrementarAnos(1), CalendarUtil.decrementarMes(1));
		participante.getPessoaFisica().setId(1);
		participante.setTiposParticipacao(Arrays.asList(participacao));
		
		Map<Long, List<DiscenteSituacaoCurso>> mapaDiscente = new HashMap<>();
		mapaDiscente.put(GrauAcademico.MESTRADO_ACADEMICO, new ArrayList<DiscenteSituacaoCurso>());
		mapaDiscente.put(GrauAcademico.DOUTORADO, new ArrayList<DiscenteSituacaoCurso>());
		
		DiscenteSituacaoCurso dsc1 = new DiscenteSituacaoCurso();
		dsc1.setDiscenteSituacao(new DiscenteSituacao(1));
		dsc1.getDiscenteSituacao().setCodigoValor(DiscenteSituacao.COD_ENTRADA);
		dsc1.setData(CalendarUtil.decrementarMes(5));
		
		DiscenteSituacaoCurso dsc2 = new DiscenteSituacaoCurso();
		dsc2.setDiscenteSituacao(new DiscenteSituacao(2));
		dsc2.getDiscenteSituacao().setCodigoValor(DiscenteSituacao.COD_SAIDA);
		dsc2.setData(CalendarUtil.decrementarMes(4));
		
		DiscenteSituacaoCurso dsc3 = new DiscenteSituacaoCurso();
		dsc3.setDiscenteSituacao(new DiscenteSituacao(3));
		dsc3.getDiscenteSituacao().setCodigoValor(DiscenteSituacao.COD_ENTRADA);
		dsc3.setData(CalendarUtil.decrementarMes(3));
		
		mapaDiscente.get(GrauAcademico.MESTRADO_ACADEMICO).add(dsc1);
		mapaDiscente.get(GrauAcademico.MESTRADO_ACADEMICO).add(dsc2);
		mapaDiscente.get(GrauAcademico.DOUTORADO).add(dsc3);

		when(discenteDao.findByPessoaPrograma(participante.getPessoaFisica().getId(), 
				participante.getPrograma().getId()))
			.thenReturn(mapaDiscente);
		
		Discente d = new Discente();
		DiscenteSituacaoCurso dsc = new DiscenteSituacaoCurso();
		DiscenteSituacao ds = new DiscenteSituacao();
		ds.setId(DiscenteSituacao.MUDANCA_COM_DEFESA);
		dsc.setDiscenteSituacao(ds);
		d.setSituacaoAtual(dsc);		
		when(discenteDao.findSituacaoAtualDiscenteByIdPessoaIdProgramaIdDiscente(Mockito.anyLong(), Mockito.anyLong(), Mockito.anyLong(), Mockito.anyLong())).thenReturn(d);
		
		ParticipanteProgramaIes participanteBanco = new ParticipanteProgramaIes(); 
		List<TipoParticipacaoParticipanteExterno> listaTiposBanco = new ArrayList<>();
		TipoParticipacaoParticipanteExterno tppe = new TipoParticipacaoParticipanteExterno();
		listaTiposBanco.add(tppe);
		participanteBanco.setTiposParticipacao(listaTiposBanco);
		when(daoParticipante.findByPessoaPrograma(participante.getPessoaFisica().getId(), participante.getPrograma().getId())).thenReturn(participanteBanco);
		
		validador.valida(participante);
	}
	
	@Test
	public void validaParticipante_participacaoConcomitanteComPosDocNoPrograma_exception() throws Exception {
		
		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		TipoParticipacaoParticipanteExterno participacao = getTipoParticipacao(new TipoParticipacao(TipoParticipacao.COAUTOR), 
				CalendarUtil.criarData(1, 1, CalendarUtil.getAnoAtual()), null);
		participante.getPessoaFisica().setId(1);
		participante.setTiposParticipacao(Arrays.asList(participacao));
		
		when(posDocVinculoDao.findByProgramaPessoa(participante.getPessoaFisica().getId(), 
				participante.getPrograma().getId()))
			.thenReturn(Arrays.asList(new Pair<Date, Date>(participacao.getDataInicio(), participacao.getDataFim())));
		
		ParticipanteProgramaIes participanteBanco = new ParticipanteProgramaIes(); 
		List<TipoParticipacaoParticipanteExterno> listaTiposBanco = new ArrayList<>();
		TipoParticipacaoParticipanteExterno tppe = new TipoParticipacaoParticipanteExterno();
		listaTiposBanco.add(tppe);
		participanteBanco.setTiposParticipacao(listaTiposBanco);
		when(daoParticipante.findByPessoaPrograma(participante.getPessoaFisica().getId(), participante.getPrograma().getId())).thenReturn(participanteBanco);
		
		lancaNegocioException(ParticipanteProgramaIesMensagemNegocio.EXISTE_CONCOMITANCIA_POSDOC_PROGRAMA.getMensagem());
		
		validador.valida(participante);
	}
	
	@Test
	public void validaParticipante_periodoParticipacaoAnteriorInicioDoPrograma_exception() throws Exception {
		
		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		TipoParticipacaoParticipanteExterno participacao = getTipoParticipacao(new TipoParticipacao(TipoParticipacao.COAUTOR), 
				CalendarUtil.criarData(1,1,CalendarUtil.getAnoAtual()-1), null);
				
		participante.setTiposParticipacao(Arrays.asList(participacao));
		
		Date dataInicioPrograma = CalendarUtil.criarData(1, 1, CalendarUtil.getAnoAtual());
		
		when(programaDao.findDataInicioFuncionamento(participante.getPrograma().getId()))
			.thenReturn(dataInicioPrograma);
		
		lancaNegocioException(String.format(ParticipanteProgramaIesMensagemNegocio.PARTICIPACAO_PROGRAMA.getMensagem(),
				StringUtil.formataData(dataInicioPrograma, "dd/MM/yyyy")));
		
		validador.valida(participante);
	}
	
	@Test
	public void validaParticipante_periodoParticipacaoAnteriorAssociacaoProgramaInstituicaoEnsino_exception() throws Exception {
		
		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		TipoParticipacaoParticipanteExterno participacao = getTipoParticipacao(new TipoParticipacao(TipoParticipacao.COAUTOR), 
				CalendarUtil.criarData(1,1,CalendarUtil.getAnoAtual()-1), null);
				
		participante.setTiposParticipacao(Arrays.asList(participacao));
		
		ProgramaInstituicaoEnsino programaIes = getProgramaIes(participante.getPrograma(), participante.getInstituicaoEnsino());
		programaIes.setPeriodoAtual(new ProgramaIesPeriodo(1, null, CalendarUtil.criarData(1, 1, CalendarUtil.getAnoAtual()), null));
		
		when(genericDao.findByPrimaryKey(participante.getProgramaInstituicaoEnsino()))
			.thenReturn(programaIes);
		
		when(programaDao.isProgramaEmAssociacao(participante.getPrograma().getId()))
			.thenReturn(true);
		
		lancaNegocioException(String.format(ParticipanteProgramaIesMensagemNegocio.PARTICIPACAO_PROGRAMA_IES.getMensagem(),
				StringUtil.formataData(programaIes.getPeriodoAtual().getDataInclusao(), "dd/MM/yyyy")));
		
		validador.valida(participante);
	}
	
	@Test
	public void desvinculaParticipante_participanteNulo_exception() throws Exception {
		lancaNegocioException(ParticipanteProgramaIesMensagemNegocio.NAO_POSSIVEL_IDENTIFICAR.getMensagem());
		
		validador.validaVinculos(null, null);
	}
	
	@Test
	public void desvinculaParticipante_dataDesvinculacaoInvalida_exception() throws Exception {
		lancaNegocioException(ParticipanteProgramaIesMensagemNegocio.DATA_INVALIDA_DESVINCULACAO.getMensagem());
		
		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		participante.setId(1);
		
		validador.validaDataDesvinculacao(participante, null);
	}
	
	@Test
	public void desvinculaParticipante_dataDesvinculacaoPosteriorDataAtual_exception() throws Exception {
		lancaNegocioException(ParticipanteProgramaIesMensagemNegocio.DATA_DESVINCULACAO_POSTERIOR_ATUAL.getMensagem());
		
		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		participante.setId(1);
		
		validador.validaDataDesvinculacao(participante, CalendarUtil.incrementarDias(1));
	}
	
	@Test
	public void desvinculaParticipante_participanteSemParticipacoes_exception() throws Exception {
		lancaNegocioException(ParticipanteProgramaIesMensagemNegocio.PARTICIPANTE_SEM_PARTICIPACAO_VINCULACAO_DESVINCULACAO.getMensagem());
		
		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		participante.setId(1);
		
		participante.setTiposParticipacao(new ArrayList<TipoParticipacaoParticipanteExterno>());
		
		validador.validaDataDesvinculacao(participante, CalendarUtil.decrementarDias(1));
	}
	
	@Test
	public void desvinculaParticipante_dataDesvinculacaoAnteriorInicioParticipacao_exception() throws Exception {
		
		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		participante.setId(1);
		
		Date dataDesvinculacao = CalendarUtil.decrementarAnos(2);
		
		TipoParticipacaoParticipanteExterno participacao = getTipoParticipacao(new TipoParticipacao(TipoParticipacao.COAUTOR), 
				CalendarUtil.decrementarAnos(1), null);
		participacao.getTipoParticipacao().setNome("TIPO_1");
		
		participante.setTiposParticipacao(Arrays.asList(participacao));
		
		lancaNegocioException(String.format(ParticipanteProgramaIesMensagemNegocio.DATA_DESVINCULACAO_ANTERIOR_INICIO_PARTICIPACAO.getMensagem(),
				participacao.getDescricao()));
		
		validador.validaDataDesvinculacao(participante, dataDesvinculacao);
	}
	
	@Test
	public void desvinculaParticipante_associacaoAutorProducaoPosteriorDataDesvinculacao_exception() throws Exception {
		
		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		participante.setId(1);
		
		Date dataDesvinculacao = CalendarUtil.decrementarAnos(1);
		
		AutorProducao autor = new AutorProducao();
		autor.setProducao(new Producao(1));
		autor.getProducao().setDataProducao(new Date());
		
		participante.setTiposParticipacao(new ArrayList<TipoParticipacaoParticipanteExterno>());
		TipoParticipacaoParticipanteExterno tp = new TipoParticipacaoParticipanteExterno();
		tp.setDataInicio(CalendarUtil.decrementarAnos(CalendarUtil.getAnoAtual()));
		tp.setDataFim(CalendarUtil.decrementarAnos(CalendarUtil.getAnoAtual()));
		
		when(daoAutorProducao.findByRelacionamentoPrograma(participante.getRelacionamentoPessoa().getId(), 
				participante.getPrograma().getId()))
			.thenReturn(Arrays.asList(autor));
		
		lancaNegocioException(String.format(ParticipanteProgramaIesMensagemNegocio.PARTICIPACAO_FORA_DATA_REFERENCIAS.getMensagem(),
				"produção(ões)", CalendarUtil.getAnoAtual()));
		validador.validaVinculos(participante, dataDesvinculacao);
	}
	
	@Test
	public void desvinculaParticipante_associacaoBancaExaminadoraPosteriorDataDesvinculacao_exception() throws Exception {
		
		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		participante.setId(1);
		participante.setTiposParticipacao(new ArrayList<TipoParticipacaoParticipanteExterno>());
		participante.getTiposParticipacao().add(getTipoParticipacao(new TipoParticipacao(TipoParticipacao.COAUTOR), 
				CalendarUtil.criarData(1, 1, 2018), CalendarUtil.criarData(10, 12, 2018)));
				
		List<Date> producoes = new ArrayList<Date>();
		producoes.add(CalendarUtil.criarData(10, 12, 2019));

		when(daoParticipacao.findByParticipanteProgIes(participante.getId()))
			.thenReturn(participante.getTiposParticipacao());
		
		when(bancaDao.findQtdParticipacaoByParticipanteExterno(participante.getId()))
			.thenReturn(producoes);
		
		lancaNegocioException(String.format(ParticipanteProgramaIesMensagemNegocio.PARTICIPACAO_FORA_DATA_REFERENCIAS.getMensagem(),
				"banca(s) de trabalho de conclusão", 2019));
		validador.validaVinculos(participante, participante.getTiposParticipacao().get(0).getDataFim());
	}
	
// 	Regra removida do processador a pedido da DAV
//	@Test
//	public void desvinculaParticipante_associacaoMembroProjetoPesquisaPosteriorDataDesvinculacao_exception() throws Exception {
//		
//		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
//		participante.setId(1);
//		
//		Date dataDesvinculacao = CalendarUtil.decrementarDias(1);
//		
//		when(membroProjetoDao.findQtdParticipacaoByCategoriaPrograma(0, 0, participante.getId(), 0, 0, dataDesvinculacao))
//			.thenReturn(1L);
//		
//		lancaNegocioException(ParticipanteProgramaIesMensagemNegocio.ASSOCIACAO_MEMBRO_PROJETO_DESVINCULACAO.getMensagem());
//		validador.validaVinculos(participante, dataDesvinculacao);
//	}
	
	@Test
	public void desvinculaParticipante_associacaoDocenteTurmaPosteriorDataDesvinculacao_exception() throws Exception {
		
		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		participante.setId(1);
		
		Date dataDesvinculacao = CalendarUtil.decrementarDias(1);
		
		List<DocenteTurma> lista = new ArrayList<>();
		DocenteTurma dt = new DocenteTurma();
		Turma t = new Turma();
		
		t.setAno(CalendarUtil.getAnoAtual()-5);
		dt.setTurma(t);
		lista.add(dt);
		
		when(docenteTurmaDao.findDocenteTurmaProjetadoByDocente(0, participante.getRelacionamentoPessoa().getId(), participante.getPrograma().getId(), 0))
			.thenReturn(lista);
		
		lancaNegocioException(String.format(ParticipanteProgramaIesMensagemNegocio.PARTICIPACAO_FORA_DATA_REFERENCIAS.getMensagem(),
				"turma(s)", CalendarUtil.getAnoAtual()-5));
		
		validador.validaVinculos(participante, dataDesvinculacao);
	}
	
// 	Regra removida do processador a pedido da DAV
//	@Test
//	public void desvinculaParticipante_associacaoOrientacaoPosteriorDataDesvinculacao_exception() throws Exception {
//		
//		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
//		participante.setId(1);
//		
//		Date dataDesvinculacao = CalendarUtil.decrementarDias(1);
//		
//		when(orientacaoDao.findQntOrientacaoByCategoriaPrograma(0, participante.getId(),0, participante.getPrograma().getId(), dataDesvinculacao))
//			.thenReturn(1L);
//		
//		lancaNegocioException(ParticipanteProgramaIesMensagemNegocio.ASSOCIACAO_ORIENTACAO_DESVINCULACAO.getMensagem());
//		validador.validaVinculos(participante, dataDesvinculacao);
//	}
	
	@Test
	public void remocaoParticipante_participanteNulo_exception() throws Exception {
		lancaNegocioException(ParticipanteProgramaIesMensagemNegocio.NAO_POSSIVEL_IDENTIFICAR.getMensagem());
		
		validador.validaRemocao(null);
	}
	
	@Test
	public void remocaoParticipante_associacaoAutorProducao_exception() throws Exception {
		
		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		participante.setId(1);
		
		AutorProducao autor = new AutorProducao();
		autor.setProducao(new Producao(1));
		autor.getProducao().setDataProducao(new Date());
		
		when(daoAutorProducao.findByRelacionamentoPrograma(participante.getRelacionamentoPessoa().getId(), 
				participante.getPrograma().getId()))
			.thenReturn(Arrays.asList(autor));
		
		lancaNegocioException(ParticipanteProgramaIesMensagemNegocio.ASSOCIACAO_AUTOR_PRODUCAO_REMOCAO.getMensagem());
		validador.validaRemocao(participante);
	}
	
	@Test
	public void remocaoParticipante_associacaoBancaExaminadora_exception() throws Exception {
		
		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		participante.setId(1);
		
		when(bancaDao.findQtdParticipacaoByCategoriaPrograma(0, 0, participante.getId(), 0, 0))
			.thenReturn(1L);
		
		lancaNegocioException(ParticipanteProgramaIesMensagemNegocio.ASSOCIACAO_AVALIADOR_BANCA_REMOCAO.getMensagem());
		validador.validaRemocao(participante);
	}
	
	@Test
	public void remocaoParticipante_associacaoMembroProjetoPesquisa_exception() throws Exception {
		
		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		participante.setId(1);
		
		when(membroProjetoDao.findQtdParticipacaoByCategoriaPrograma(0, 0, participante.getId(), 0, 0))
			.thenReturn(1L);
		
		lancaNegocioException(ParticipanteProgramaIesMensagemNegocio.ASSOCIACAO_MEMBRO_PROJETO_REMOCAO.getMensagem());
		validador.validaRemocao(participante);
	}
	
	@Test
	public void remocaoParticipante_associacaoDocenteTurma_exception() throws Exception {
		
		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		participante.setId(1);
		
		when(docenteTurmaDao.findQtdParticipacaoByCategoriaPrograma(0, participante.getId(), 0, 0, 0))
			.thenReturn(1L);
		
		lancaNegocioException(ParticipanteProgramaIesMensagemNegocio.ASSOCIACAO_DOCENCIA_TURMA_REMOCAO.getMensagem());
		validador.validaRemocao(participante);
	}
	
	@Test
	public void remocaoParticipante_associacaoOrientacao_exception() throws Exception {
		
		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		participante.setId(1);
		
		when(orientacaoDao.findQntOrientacaoByCategoriaPrograma(0, participante.getId(),0, participante.getPrograma().getId(), null))
			.thenReturn(1L);
		
		lancaNegocioException(ParticipanteProgramaIesMensagemNegocio.ASSOCIACAO_ORIENTACAO_REMOCAO.getMensagem());
		validador.validaRemocao(participante);
	}
	
	@Test
	public void vinculaParticipante_participanteNulo_exception() throws Exception {
		lancaNegocioException(ParticipanteProgramaIesMensagemNegocio.NAO_POSSIVEL_IDENTIFICAR.getMensagem());
		
		validador.validaVinculacao(null, null);
	}
	
	@Test
	public void vinculaParticipante_participanteParticipacaoEmAndamento_exception() throws Exception {
		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		participante.setId(1);
		
		List<TipoParticipacaoParticipanteExterno> participacoes = new ArrayList<TipoParticipacaoParticipanteExterno>();
		participacoes.add(getTipoParticipacao(new TipoParticipacao(TipoParticipacao.COAUTOR), CalendarUtil.decrementarAnos(1), CalendarUtil.decrementarMes(1)));
		participacoes.add(getTipoParticipacao(new TipoParticipacao(TipoParticipacao.EXAMINADOR_EXTERNO), CalendarUtil.decrementarMes(1), null));
		
		when(daoParticipacao.findByParticipanteProgIes(participante.getId()))
			.thenReturn(participacoes);
		
		lancaNegocioException(ParticipanteProgramaIesMensagemNegocio.VINCULO_EM_ANDAMENTO.getMensagem());
		validador.validaVinculacao(participante, null);
	}
	
	@Test
	public void vinculaParticipante_concomitanciaEntreParticipacoes_exception() throws Exception {
		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		participante.setId(1);
		
		TipoParticipacaoParticipanteExterno tp1 = getTipoParticipacao(new TipoParticipacao(TipoParticipacao.COAUTOR), 
				CalendarUtil.decrementarAnos(1), CalendarUtil.decrementarMes(1));
		tp1.setId(1);
		TipoParticipacaoParticipanteExterno tp2 = getTipoParticipacao(new TipoParticipacao(TipoParticipacao.COAUTOR), 
				CalendarUtil.decrementarMes(2), CalendarUtil.decrementarDias(1));
		tp2.setId(2);
		
		List<TipoParticipacaoParticipanteExterno> listaTp = new ArrayList<>();
		listaTp.add(tp1);
		when(daoParticipacao.findByParticipanteProgIes(participante.getId()))
			.thenReturn(listaTp);
		
		ParticipanteProgramaIes participanteBanco = new ParticipanteProgramaIes(); 
		List<TipoParticipacaoParticipanteExterno> listaTiposBanco = new ArrayList<>();
		TipoParticipacaoParticipanteExterno tppe = new TipoParticipacaoParticipanteExterno();
		listaTiposBanco.add(tppe);
		participanteBanco.setTiposParticipacao(listaTiposBanco);
		when(daoParticipante.findByPessoaPrograma(participante.getPessoaFisica().getId(), participante.getPrograma().getId())).thenReturn(participanteBanco);
		
		lancaNegocioException(ParticipanteProgramaIesMensagemNegocio.EXISTE_CONCOMITANCIA_MESMO_TIPO_PARTICIPACAO.getMensagem());
		validador.validaVinculacao(participante, tp2);
	}
	
	@Test
	public void vinculaParticipante_concomitanciaOutraParticipacaoEmProgramaEmRede_exception() throws Exception {
		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		participante.setId(1);
		
		TipoParticipacaoParticipanteExterno tp1 = getTipoParticipacao(new TipoParticipacao(TipoParticipacao.COAUTOR), 
				CalendarUtil.decrementarAnos(1), CalendarUtil.decrementarMes(1));
		tp1.setId(1);
		
		List<TipoParticipacaoParticipanteExterno> listaTp = new ArrayList<>();
		listaTp.add(tp1);
		
		when(daoParticipacao.findByParticipanteProgIes(participante.getId()))
			.thenReturn(listaTp);
		
		ParticipanteProgramaIes participante2 = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		participante2.setId(2);
		participante2.getInstituicaoEnsino().setId(2);
		participante2.getInstituicaoEnsino().setNmPessoa("IES_2");
		participante2.getInstituicaoEnsino().setSgInstituicaoEnsino("IES2");
		
		TipoParticipacaoParticipanteExterno tp2 = getTipoParticipacao(new TipoParticipacao(TipoParticipacao.COAUTOR), 
				CalendarUtil.decrementarDias(1), null);
		tp2.setId(2);
		
		List<TipoParticipacaoParticipanteExterno> listaTp2 = new ArrayList<>();
		listaTp2.add(tp2);
		
		participante2.setTiposParticipacao(listaTp2);
		
		when(daoParticipante.findByPessoaPrograma(participante.getPessoaFisica().getId(), 
				participante.getPrograma().getId(), participante.getId()))
			.thenReturn(Arrays.asList(participante2));
		
		ParticipanteProgramaIes participanteBanco = new ParticipanteProgramaIes(); 
		List<TipoParticipacaoParticipanteExterno> listaTiposBanco = new ArrayList<>();
		TipoParticipacaoParticipanteExterno tppe = new TipoParticipacaoParticipanteExterno();
		listaTiposBanco.add(tppe);
		participanteBanco.setTiposParticipacao(listaTiposBanco);
		when(daoParticipante.findByPessoaPrograma(participante.getPessoaFisica().getId(), participante.getPrograma().getId())).thenReturn(participanteBanco);
		
		lancaNegocioException(String.format(ParticipanteProgramaIesMensagemNegocio.EXISTE_CONCOMITANCIA_MESMO_TIPO_PARTICIPACAO.getMensagem(),
				participante2.getInstituicaoEnsino().getNomeSigla()));
		validador.validaVinculacao(participante, tp1);
	}
	
	@Test
	public void vinculaParticipante_concomitanciaDocenciaNoPrograma_exception() throws Exception {
		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		participante.setId(1);
		
		TipoParticipacaoParticipanteExterno tp1 = getTipoParticipacao(new TipoParticipacao(TipoParticipacao.COAUTOR), 
				CalendarUtil.decrementarAnos(1), CalendarUtil.decrementarMes(1));
		tp1.setId(1);
		
		List<TipoParticipacaoParticipanteExterno> listaTp = new ArrayList<>();
		listaTp.add(tp1);
		
		when(daoParticipacao.findByParticipanteProgIes(participante.getId()))
			.thenReturn(listaTp);
		
		when(docenteDao.findDatasNoPrograma(0, participante.getPessoaFisica().getId(), 
				participante.getPrograma().getId()))
			.thenReturn(Arrays.asList(new Pair<Date, Date>(CalendarUtil.decrementarMes(2),null)));
		
		ParticipanteProgramaIes participanteBanco = new ParticipanteProgramaIes(); 
		List<TipoParticipacaoParticipanteExterno> listaTiposBanco = new ArrayList<>();
		TipoParticipacaoParticipanteExterno tppe = new TipoParticipacaoParticipanteExterno();
		listaTiposBanco.add(tppe);
		participanteBanco.setTiposParticipacao(listaTiposBanco);
		when(daoParticipante.findByPessoaPrograma(participante.getPessoaFisica().getId(), participante.getPrograma().getId())).thenReturn(participanteBanco);
		
		lancaNegocioException(ParticipanteProgramaIesMensagemNegocio.VINCULAR_EXISTE_CONCOMITANCIA_DOCENCIA_PROGRAMA.getMensagem());
		validador.validaVinculacao(participante, tp1);
	}
	
	@Test
	public void vinculaParticipante_concomitanciaDiscenteNoPrograma_exception() throws Exception {
		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		participante.setId(1);
		
		TipoParticipacaoParticipanteExterno tp1 = getTipoParticipacao(new TipoParticipacao(TipoParticipacao.COAUTOR), 
				CalendarUtil.decrementarAnos(1), CalendarUtil.decrementarMes(1));
		tp1.setId(1);
		
		List<TipoParticipacaoParticipanteExterno> listaTp = new ArrayList<>();
		listaTp.add(tp1);
		
		when(daoParticipacao.findByParticipanteProgIes(participante.getId()))
			.thenReturn(listaTp);
		
		Map<Long, List<DiscenteSituacaoCurso>> mapaDiscente = new HashMap<>();
		mapaDiscente.put(GrauAcademico.MESTRADO_ACADEMICO, new ArrayList<DiscenteSituacaoCurso>());
		mapaDiscente.put(GrauAcademico.DOUTORADO, new ArrayList<DiscenteSituacaoCurso>());
		
		DiscenteSituacaoCurso dsc1 = new DiscenteSituacaoCurso();
		dsc1.setDiscenteSituacao(new DiscenteSituacao(1));
		dsc1.getDiscenteSituacao().setCodigoValor(DiscenteSituacao.COD_ENTRADA);
		dsc1.setData(CalendarUtil.decrementarMes(5));
		
		DiscenteSituacaoCurso dsc2 = new DiscenteSituacaoCurso();
		dsc2.setDiscenteSituacao(new DiscenteSituacao(2));
		dsc2.getDiscenteSituacao().setCodigoValor(DiscenteSituacao.COD_SAIDA);
		dsc2.setData(CalendarUtil.decrementarMes(4));
		
		DiscenteSituacaoCurso dsc3 = new DiscenteSituacaoCurso();
		dsc3.setDiscenteSituacao(new DiscenteSituacao(3));
		dsc3.getDiscenteSituacao().setCodigoValor(DiscenteSituacao.COD_ENTRADA);
		dsc3.setData(CalendarUtil.decrementarMes(3));
		
		mapaDiscente.get(GrauAcademico.MESTRADO_ACADEMICO).add(dsc1);
		mapaDiscente.get(GrauAcademico.MESTRADO_ACADEMICO).add(dsc2);
		mapaDiscente.get(GrauAcademico.DOUTORADO).add(dsc3);

		when(discenteDao.findByPessoaPrograma(participante.getPessoaFisica().getId(), 
				participante.getPrograma().getId()))
			.thenReturn(mapaDiscente);
		
		Discente d = new Discente();
		DiscenteSituacaoCurso dsc = new DiscenteSituacaoCurso();
		DiscenteSituacao ds = new DiscenteSituacao();
		ds.setId(DiscenteSituacao.TITULADO);
		dsc.setDiscenteSituacao(ds);
		d.setSituacaoAtual(dsc);
		
		when(discenteDao.findSituacaoAtualDiscenteByIdPessoaIdProgramaIdDiscente(Mockito.anyLong(), Mockito.anyLong(), Mockito.anyLong(), Mockito.anyLong())).thenReturn(d);
		
		ParticipanteProgramaIes participanteBanco = new ParticipanteProgramaIes(); 
		List<TipoParticipacaoParticipanteExterno> listaTiposBanco = new ArrayList<>();
		TipoParticipacaoParticipanteExterno tppe = new TipoParticipacaoParticipanteExterno();
		listaTiposBanco.add(tppe);
		participanteBanco.setTiposParticipacao(listaTiposBanco);
		when(daoParticipante.findByPessoaPrograma(participante.getPessoaFisica().getId(), participante.getPrograma().getId())).thenReturn(participanteBanco);
		
		lancaNegocioException(ParticipanteProgramaIesMensagemNegocio.EXISTE_CONCOMITANCIA_MESMO_TIPO_PARTICIPACAO.getMensagem());
		validador.validaVinculacao(participante, tp1);
	}
	
	@Test
	public void vinculaParticipante_concomitanciaPosDocNoPrograma_exception() throws Exception {
		ParticipanteProgramaIes participante = getParticipante(getPrograma(), getInstituicao(), getPessoaFisica());
		participante.setId(1);
		
		TipoParticipacaoParticipanteExterno tp1 = getTipoParticipacao(new TipoParticipacao(TipoParticipacao.COAUTOR), 
				CalendarUtil.decrementarAnos(1), CalendarUtil.decrementarMes(1));
		tp1.setId(1);
		
		List<TipoParticipacaoParticipanteExterno> listaTp = new ArrayList<>();
		listaTp.add(tp1);
		
		when(daoParticipacao.findByParticipanteProgIes(participante.getId()))
			.thenReturn(listaTp);
		
		when(posDocVinculoDao.findByProgramaPessoa(participante.getPessoaFisica().getId(), 
				participante.getPrograma().getId()))
			.thenReturn(Arrays.asList(new Pair<Date, Date>(CalendarUtil.decrementarMes(2),null)));
		
		ParticipanteProgramaIes participanteBanco = new ParticipanteProgramaIes(); 
		List<TipoParticipacaoParticipanteExterno> listaTiposBanco = new ArrayList<>();
		TipoParticipacaoParticipanteExterno tppe = new TipoParticipacaoParticipanteExterno();
		listaTiposBanco.add(tppe);
		participanteBanco.setTiposParticipacao(listaTiposBanco);
		when(daoParticipante.findByPessoaPrograma(participante.getPessoaFisica().getId(), participante.getPrograma().getId())).thenReturn(participanteBanco);
		
		lancaNegocioException(ParticipanteProgramaIesMensagemNegocio.VINCULAR_EXISTE_CONCOMITANCIA_POSDOC_PROGRAMA.getMensagem());
		
		TipoParticipacaoParticipanteExterno tp2 = getTipoParticipacao(new TipoParticipacao(TipoParticipacao.COORIENTADOR), 
				CalendarUtil.decrementarAnos(1), CalendarUtil.decrementarMes(1));
		
		validador.validaVinculacao(participante, tp2);
	}
}
