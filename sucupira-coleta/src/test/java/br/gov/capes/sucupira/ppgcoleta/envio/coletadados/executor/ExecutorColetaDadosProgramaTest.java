package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.Before;
import org.junit.Test;

import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.EnderecoFisico;
import br.gov.capes.corporativo.dominio.EnderecoURL;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.ModalidadeEnsino;
import br.gov.capes.corporativo.dominio.Municipio;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.Regiao;
import br.gov.capes.corporativo.dominio.Telefone;
import br.gov.capes.corporativo.dominio.Uf;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoProgramaCurso;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioColetaDados;
import br.gov.capes.sucupira.gestaoppg.dominio.ClientelaDetalhePeriodo;
import br.gov.capes.sucupira.gestaoppg.dominio.ClientelaPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaIesPeriodo;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaTipoRegimeLetivo;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoRegimeLetivo;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.MigracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.TipoMigracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.jsf.DadosMigracaoProgramaHelper;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddContexto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddCurso;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaIes;

/**
 * Realiza os testes unitários sobre o executor de coleta de dados do programa
 * @author Jusabe Samuel
 */
public class ExecutorColetaDadosProgramaTest {

	private ExecutorColetaDadosPrograma executor;
	
	private DadosMigracaoProgramaHelper dadosMigracaoProgramaHelper;
	
	@Before
	public void init(){
		executor = new ExecutorColetaDadosPrograma();
		dadosMigracaoProgramaHelper = new DadosMigracaoProgramaHelper();
	}
	
	@Test
	public void coletarPrograma_DadosPrograma_CorrectMappingToAddPrograma(){
	
		Programa programa = buildPrograma();
		ProgramaTipoRegimeLetivo programaTipoRegimeLetivo = buildProgramaTipoRegimeLetivo();
		TipoRegimeLetivo tipoRegimeLetivo = buildTipoRegimeLetivo();
		ClientelaPrograma clientelaPrograma = buildClientelaPrograma(programa);
		AreaConhecimento grandeArea = buildGrandeArea();
		String nomeIngles = "nome ingles";
		
		//07/03/22 - Ajuste para recuperar os dados da migracao.
		MigracaoPrograma migracao = buildMigracaoPrograma();
		AddPrograma addPrograma = executor.coletarPrograma(programa, programaTipoRegimeLetivo, clientelaPrograma, nomeIngles, grandeArea,migracao);
		
		assertEquals(clientelaPrograma.getCalendario().getId(), addPrograma.getCalendario().getId());
		assertEquals(clientelaPrograma.getClientela().getId(), addPrograma.getClientelaDetalhePeriodo().getId());
		assertEquals(clientelaPrograma.getId(), addPrograma.getClientelaPrograma().getId());
		assertEquals(programa.getId(), addPrograma.getIdPrograma());
		assertNotNull(addPrograma.getDataFoto());
		assertEquals(programa.getCodigo(), addPrograma.getCodigoPrograma());
		assertEquals(programa.getNome(), addPrograma.getNomePrograma());
		assertEquals(nomeIngles, addPrograma.getNomeProgramaIngles());
		assertEquals(programa.getModalidade().getId(), addPrograma.getIdModalidade());
		assertEquals(programa.getModalidade().getNome(), addPrograma.getNomeModalidade());
		assertEquals(programa.getObservacoes(), addPrograma.getObservacaoPrograma());
		assertEquals(tipoRegimeLetivo.getDenominacao().trim(), addPrograma.getNomeTipoRegimeLetivo());
		
		assertEquals(programa.getAreaConhecimento().getId(), addPrograma.getIdAreaBasica());
		assertEquals(programa.getAreaConhecimento().getCodigo(), addPrograma.getCodigoAreaBasica());
		assertEquals(programa.getAreaConhecimento().getNome(), addPrograma.getNomeAreaBasica());	
		
		assertEquals(grandeArea.getId(), addPrograma.getIdGrandeAreaConhecimento());
		assertEquals(grandeArea.getCodigo(), addPrograma.getCodigoGrandeAreaConhecimento());
		assertEquals(grandeArea.getNome(), addPrograma.getNomeGrandeAreaConhecimento());
		
		assertEquals(programa.getAreaConhecimento().getAreaAvaliacao().getId(), addPrograma.getIdAreaAvaliacao());
		assertEquals(programa.getAreaConhecimento().getAreaAvaliacao().getNome(), addPrograma.getNomeAreaAvaliacao());
		assertEquals(programa.getSituacaoPrograma().getTipoSituacao().getDenominacao(), addPrograma.getSituacaoPrograma());
		assertEquals(programa.getSituacaoPrograma().getDataAlteracaoSituacao(), addPrograma.getDataSituacaoPrograma());
		
		assertEquals(programa.isProgramaFormacao(), addPrograma.isProgramaFormacao());
		
		assertEquals(programa.getModalidadeEnsino().getId(), addPrograma.getIdModalidadeEnsino());
		
		programa.getModalidadeEnsino();
		assertEquals(ModalidadeEnsino.getDescricaoModalidade(programa.getModalidadeEnsino().getId()), addPrograma.getNomeModalidadeEnsino());
		
	}
	
	@Test
	public void coletaProgramaIes_InstituicaoEnsino_CorrectMappingToAddProgramaIes(){
		
		AddPrograma addPrograma = new AddPrograma();
		ProgramaInstituicaoEnsino pIes = buildProgramaIes();
		PessoaFisica proReitor = buildProReitor();
		Telefone telefone = buildTelefone(false);
		Telefone fax = buildTelefone(true);
		CoordenadorPrograma coordenadorPrograma = buildCoordenadorPrograma();
		
		AddProgramaIes addProgramaIes = executor.coletaProgramaIes(addPrograma, proReitor, telefone, fax, pIes, coordenadorPrograma);
		
		assertSame(addPrograma, addProgramaIes.getAddPrograma());
		assertEquals(pIes.getId(), addProgramaIes.getIdProgramaIes());
		assertEquals(pIes.getPrograma().getId(), addProgramaIes.getIdPrograma());
		
		assertEquals(pIes.getInstituicaoEnsino().getId(), addProgramaIes.getIdIes());
		assertEquals(pIes.getInstituicaoEnsino().getNmPessoa(), addProgramaIes.getNomeIes());
		assertEquals(pIes.getInstituicaoEnsino().getCdInstituicaoCapes(), addProgramaIes.getCodigoIes());
		assertEquals(pIes.getInstituicaoEnsino().getSgInstituicaoEnsino(), addProgramaIes.getSiglaIes());
		assertEquals(pIes.getPrincipal(), addProgramaIes.getProgramaIesPrincipal());
		
		assertEquals(pIes.getCorreioEletronico().getDsCorreioEletronico(), addProgramaIes.getEmailProgramaIes());
		
		assertEquals(telefone.getCdArea(), addProgramaIes.getDddTelefoneProgramaIes());
		assertEquals(telefone.getNrTelefone(), addProgramaIes.getTelefoneProgramaIes());
		assertEquals(telefone.getDsRamal(), addProgramaIes.getRamalProgramaIes());
	
		assertEquals(fax.getCdArea(), addProgramaIes.getDddFaxProgramaIes());
		assertEquals(fax.getNrTelefone(), addProgramaIes.getFaxProgramaIes());
		
		assertEquals(pIes.getEnderecoURL().getDsUrl(), addProgramaIes.getUrlProgramaIes());
		
		EnderecoFisico enderecoFisico = pIes.getEnderecoFisico();
		assertEquals(enderecoFisico.getDsLogradouro(), addProgramaIes.getLogradouroProgramaIes());
		assertEquals(enderecoFisico.getDsNumeroEndereco(), addProgramaIes.getNumeroEnderecoProgramaIes());
		assertEquals(enderecoFisico.getNmBairro(), addProgramaIes.getBairroProgramaIes());
		assertEquals(pIes.getComplemento(), addProgramaIes.getComplementoProgramaIes());
		assertEquals(enderecoFisico.getNrCep(), addProgramaIes.getCepProgramaIes());
		
		Municipio municipio = enderecoFisico.getMunicipio();
		assertEquals(municipio.getNmMunicipio(), addProgramaIes.getMunicipioProgramaIes());
		assertEquals(municipio.getCdMunicipioIbge(), addProgramaIes.getCodigoIbgeProgramaIes());
		assertEquals(municipio.getUf().getRegiao().getId(), addProgramaIes.getIdRegiao());
		assertEquals(municipio.getUf().getRegiao().getNmRegiao().trim(), addProgramaIes.getNomeRegiao());
		assertEquals(municipio.getUf().getId(), addProgramaIes.getIdUf());
		assertEquals(municipio.getUf().getNmUf().trim(), addProgramaIes.getNomeUf());
		assertEquals(municipio.getUf().getSgUf().trim(), addProgramaIes.getUfProgramaIes());
		
		assertEquals((Long)proReitor.getId(), addProgramaIes.getIdPessoaDirigente());
		assertEquals(proReitor.getNmPessoa(), addProgramaIes.getNomeDirigente());
		assertEquals((Long)proReitor.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId(), addProgramaIes.getIdTipoDocumentoDirigente());
		assertEquals(proReitor.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getDsTipoIdentificador(), addProgramaIes.getTipoDocumentoDirigente());
		assertEquals(proReitor.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado(), addProgramaIes.getNumeroDocumentoDirigente());
		assertEquals((Long)proReitor.getPapel().getTipoPapel().getId(), addProgramaIes.getIdTipoDirigente());
		assertEquals(proReitor.getPapel().getTipoPapel().getDescricao(), addProgramaIes.getNomeTipoDirigente());
		assertEquals(proReitor.getEmail(), addProgramaIes.getEmailDirigente());
		
		IdentificadorRegistrado identificador = coordenadorPrograma.getRelacionamento().getPessoaFisica().getIdentificadorRegistrado();
		
		assertEquals((Long)coordenadorPrograma.getRelacionamento().getSubPapel().getPessoa().getId(), addProgramaIes.getIdPessoaCoordenador());
		assertEquals((Long)identificador.getTipoIdentificadorRegistrado().getId(), addProgramaIes.getTipoIdentificadorCoordenador());
		assertEquals(identificador.getTipoIdentificadorRegistrado().getDsTipoIdentificador(), addProgramaIes.getNomeTipoIdentificadorCoordenador());
		assertEquals(identificador.getNumeroIdentificadorRegistrado(), addProgramaIes.getNumeroDocumentoCoordenador());
		assertEquals(coordenadorPrograma.getRelacionamento().getSubPapel().getPessoa().getNmPessoa(), addProgramaIes.getNomeCoordenador());
	}
	
	@Test
	public void coletaAreaConcentracao_AreaCocentracao_CorrectMappingToAddContexto(){
		
		AddPrograma addPrograma = new AddPrograma();
		Set<AreaConcentracaoPrograma> areas = buildAreaConcentracao();
		
		Map<AreaConcentracaoPrograma, AddContexto> mapaArea = executor.coletaAreaConcentracao(addPrograma, areas);
		
		for(AreaConcentracaoPrograma area : areas){
			AddContexto addContexto = mapaArea.get(area);
			assertSame(addPrograma, addContexto.getAddPrograma());
			assertEquals((Long)area.getId(), addContexto.getIdAreaConcentracao());
			assertEquals(area.getNome(), addContexto.getNomeAreaConcentracao());
			assertEquals(area.getDataInclusao(), addContexto.getDataInicioArea());
			assertEquals(area.getDataExclusao(), addContexto.getDataFimArea());
		}
		
	}
	
	@Test
	public void coletaCurso_Curso_CorrectMappingToAddCurso(){
		AddPrograma addPrograma = new AddPrograma();
		Curso curso = buildCurso();
		
		AddCurso addCurso = executor.coletarCurso(curso, addPrograma);
		
		assertSame(addPrograma, addCurso.getAddPrograma());
		assertEquals(curso.getId(), addCurso.getIdCurso());
		assertEquals(curso.getCreditosDisciplinas(), (Long)addCurso.getCreditoDisciplina());
		assertEquals(curso.getCreditosTrabConclusao(), (Long)addCurso.getCreditoTrabalhoConclusao());
		assertEquals(curso.getCreditosOutros(), (Long)addCurso.getCreditoOutros());
		assertEquals(curso.getEquivalenciaCreditoCargaHoraria(), (Long)addCurso.getCreditoCargaHoraria());
		assertEquals(curso.getCodigo(), addCurso.getCodigo());
		assertEquals(curso.getNome().trim(), addCurso.getNome());
		assertEquals(curso.getModalidade().getId(), addCurso.getIdModalidade());
		assertEquals(curso.getModalidade().getNome(), addCurso.getNomeModalidade());
		assertEquals(curso.getInicioFuncionamento(), addCurso.getDataPrevistaFuncionamento());
		assertEquals(curso.getDataRecomendacao(), addCurso.getDataRecomendacao());
		assertEquals(curso.getSituacaoCurso().getTipoSituacao().getDenominacao(), addCurso.getSituacaoCurso());
		assertEquals(curso.getSituacaoCurso().getDataAlteracaoSituacao(), addCurso.getDataSituacaoCurso());
		assertEquals(curso.getDataDesativacao(), addCurso.getDataDesativacao());
		assertEquals(curso.getGrauAcademico().getId(), addCurso.getIdGrauAcademico());
		assertEquals(curso.getGrauAcademico().getDenominacao(), addCurso.getNmGrauAcademico());
		assertEquals(String.valueOf(curso.getTipoCurso()), addCurso.getTipoCurso());
		assertEquals(curso.getOrigemConceito(), addCurso.getOrigemConceito());
		assertEquals(curso.getCsConceito(), addCurso.getCsConceito());
	}
	
	@Test
	public void coletarAreaConcentracaoCurso_AreaConcentracaoCurso_CorrectMappingToAddContexto(){
	
		AddPrograma addPrograma = new AddPrograma();
		AddCurso addCurso = new AddCurso();
		addCurso.setAddPrograma(addPrograma);
		
		Set<AreaConcentracaoPrograma> areas = buildAreaConcentracao();
		List<AreaConcentracaoProgramaCurso> areaConcentracaoProgramaCurso = buildAreaConcentracaoCurso(areas);
		
		Map<AreaConcentracaoPrograma, AddContexto> mapaAreaConcentracaoAddContexto = executor.coletaAreaConcentracao(addPrograma, areas);
		
		List<AddContexto> listaAddContextoCurso = executor.coletarAreaConcentracaoCurso(addCurso, areaConcentracaoProgramaCurso, mapaAreaConcentracaoAddContexto);
		
		assertFalse(listaAddContextoCurso.isEmpty());
		
		for(int i=0; i<areaConcentracaoProgramaCurso.size(); i++){
			
			AreaConcentracaoProgramaCurso areaCurso = areaConcentracaoProgramaCurso.get(i);
			AddContexto addContextoAreaConcentracao = mapaAreaConcentracaoAddContexto.get(areaCurso.getAreaConcentracaoPrograma());
			
			AddContexto addContexto = listaAddContextoCurso.get(i);
			assertEquals(addContextoAreaConcentracao.getIdAreaConcentracao(), addContexto.getIdAreaConcentracao());
			assertEquals(addContextoAreaConcentracao.getNomeAreaConcentracao(), addContexto.getNomeAreaConcentracao());
			assertSame(addCurso, addContexto.getAddCurso());
			assertSame(addPrograma, addContexto.getAddPrograma());
			
		}
		
	}

	/**
	 * Cria uma lista de {@link AreaConcentracaoProgramaCurso} com dados aleatórios
	 * @param areas
	 * @return
	 */
	private List<AreaConcentracaoProgramaCurso> buildAreaConcentracaoCurso(Set<AreaConcentracaoPrograma> areas) {
		List<AreaConcentracaoProgramaCurso> lista = new ArrayList<>();
		for(AreaConcentracaoPrograma area : areas){
			AreaConcentracaoProgramaCurso areaCurso = new AreaConcentracaoProgramaCurso();
			areaCurso.setId(area.getId()+2);
			areaCurso.setAreaConcentracaoPrograma(area);
			lista.add(areaCurso);
		}
		return lista;
	}

	/**
	 * Cria um {@link Curso} com dados aleatórios
	 * @return
	 */
	private Curso buildCurso() {
		Curso curso = new Curso();
		curso.setId(223);
		curso.setCreditosDisciplinas(1L);
		curso.setCreditosTrabConclusao(2L);
		curso.setCreditosOutros(3L);
		curso.setEquivalenciaCreditoCargaHoraria(4L);
		curso.setCodigo("codigo curso");
		curso.setNome("nome curso");
		curso.setModalidade(new ProgramaModalidade());
		curso.getModalidade().setId(33);
		curso.getModalidade().setNome("modalidade curso");
		curso.setInicioFuncionamento(new Date());
		curso.setDataRecomendacao(new Date());
		curso.setSituacaoCurso(new SituacaoCurso());
		curso.getSituacaoCurso().setTipoSituacao(new TipoSituacao());
		curso.getSituacaoCurso().getTipoSituacao().setDenominacao("nome situacao");
		curso.getSituacaoCurso().setDataAlteracaoSituacao(new Date());
		curso.setDataDesativacao(new Date());
		curso.setGrauAcademico(new GrauAcademico(9));
		curso.getGrauAcademico().setNome("grau academico");
		curso.setTipoCurso('P');
		curso.setOrigemConceito("origem s");
		curso.setCsConceito("String cs conceito");
		return curso;
	}

	/**
	 * Cria um set de {@link AreaConcentracaoPrograma} com dados aleatórios
	 * @return
	 */
	private Set<AreaConcentracaoPrograma> buildAreaConcentracao() {
		Set<AreaConcentracaoPrograma> hashSet = new HashSet<>();
		for(int idArea : new int[]{1,5}){
			AreaConcentracaoPrograma area = new AreaConcentracaoPrograma();
			area.setId(idArea);
			area.setNome("nome "+idArea);
			area.setDataInclusao(CalendarUtil.criarData(idArea, 1, 2015));
			area.setDataExclusao(CalendarUtil.criarData(idArea, 3, 2015));
			hashSet.add(area);
		}
		return hashSet;
	}

	/**
	 * Cria um pro-reitor com dados aleatórios
	 * @return
	 */
	private PessoaFisica buildProReitor() {
		PessoaFisica proReitor = ExecutorColetaDadosTestUtil.buildPessoaFisica();
		proReitor.setIdentificadorRegistrado(ExecutorColetaDadosTestUtil.buildIdentificadorRegistrado());
		proReitor.setPapel(ExecutorColetaDadosTestUtil.builPapelPessoa());
		proReitor.setEmail("emailProReitor@email.com");
		return proReitor;
	}

	/**
	 * Cria um telefone com dados aleatórios
	 * @param fax
	 * @return
	 */
	private Telefone buildTelefone(boolean fax) {
		Telefone telefone = new Telefone();
		if(fax){
			telefone.setId(93);
			telefone.setCdArea("61");
			telefone.setNrTelefone("999999-9999");
		}else{
			telefone.setId(90);
			telefone.setCdArea("51");
			telefone.setNrTelefone("773339-9999");
			telefone.setDsRamal("9928");
		}
		return telefone;
	}

	/**
	 * Cria um {@link ProgramaInstituicaoEnsino} com dados aleatórios
	 * @return
	 */
	private ProgramaInstituicaoEnsino buildProgramaIes() {
		
		ProgramaInstituicaoEnsino pIes = new ProgramaInstituicaoEnsino();
		
		pIes.setId(963);
		pIes.setPrograma(buildPrograma());
		pIes.setInstituicaoEnsino(ExecutorColetaDadosTestUtil.buildInstituicaoEnsino());
		pIes.setPrincipal(true);
		
		pIes.setEnderecoFisico(buildEnderecoFisico());
		
		pIes.setEnderecoURL(new EnderecoURL());
		pIes.getEnderecoURL().setId(9991);
		pIes.getEnderecoURL().setDsUrl("minha url aqui");
		
		pIes.setCorreioEletronico(new CorreioEletronico());
		pIes.getCorreioEletronico().setId(9993);
		pIes.getCorreioEletronico().setDsCorreioEletronico("email@emailssss.com");
		
		pIes.setPeriodoAtual(new ProgramaIesPeriodo());
		
		return pIes;
	}

	/**
	 * Cria um {@link CoordenadorPrograma} com dados aleatórios
	 * @return
	 */
	private CoordenadorPrograma buildCoordenadorPrograma() {
		PessoaFisica pessoaFisica = ExecutorColetaDadosTestUtil.buildPessoaFisica();
		pessoaFisica.setIdentificadorRegistrado(ExecutorColetaDadosTestUtil.buildIdentificadorRegistrado());
		
		CoordenadorPrograma coordenadorPrograma = new CoordenadorPrograma();
		coordenadorPrograma.getRelacionamento().getSubPapel().setPessoa(pessoaFisica);
		
		return coordenadorPrograma;
	}

	/**
	 * Cria um {@link EnderecoFisico} com dados aleatórios
	 * @return
	 */
	private EnderecoFisico buildEnderecoFisico() {
		EnderecoFisico enderecoFisico = new EnderecoFisico();
		enderecoFisico.setMunicipio(new Municipio());
		
		enderecoFisico.setDsLogradouro("logradouro");
		enderecoFisico.setDsNumeroEndereco("numero end");
		enderecoFisico.setNmBairro("bairsos");
		enderecoFisico.setDsComplemento("des comple");
		enderecoFisico.setNrCep("591588 2210");
		
		Municipio municipio = enderecoFisico.getMunicipio();
		municipio.setNmMunicipio("municicpio  s");
		municipio.setCdMunicipioIbge("codigo ig");
		
		municipio.setUf(new Uf());
		municipio.getUf().setId(933);
		municipio.getUf().setNmUf(" nome uf ");
		municipio.getUf().setSgUf("sigla uf ");
		
		municipio.getUf().setRegiao(new Regiao());
		municipio.getUf().getRegiao().setId(213);
		municipio.getUf().getRegiao().setNmRegiao(" gerigao  ");
		
		return enderecoFisico;
	}

	/**
	 * Cria uma {@link ClientelaPrograma} com dados aleatórios
	 * @param programa
	 * @return
	 */
	private ClientelaPrograma buildClientelaPrograma(Programa programa) {
		ClientelaPrograma clientela = new ClientelaPrograma();
		clientela.setId(44);
		clientela.setPrograma(programa);
		clientela.setClientela(new ClientelaDetalhePeriodo());
		clientela.getClientela().setId(33);
		clientela.setCalendario(new CalendarioColetaDados());
		clientela.getCalendario().setId(92);
		return clientela;
	}

	/**
	 * Cria um {@link Programa} com dados aleatórios
	 * @return
	 */
	private Programa buildPrograma() {
		Programa programa = new Programa();
		programa.setId(252);
		programa.setCodigo("codigo programa");
		programa.setNome("nome programa");
		programa.setModalidade(new ProgramaModalidade(4));
		programa.getModalidade().setNome("nome modalidade");
		programa.setObservacoes("observações programa");
		programa.setProgramaFormacao(false);
		
		programa.setAreaConhecimento(new AreaConhecimento());
		programa.getAreaConhecimento().setId(33);
		programa.getAreaConhecimento().setCodigo("coda area noemal");
		programa.getAreaConhecimento().setNome("nome area normal");
		
		programa.getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());
		programa.getAreaConhecimento().getAreaAvaliacao().setId(8884);
		programa.getAreaConhecimento().getAreaAvaliacao().setNome("nome avaliação");
		
		programa.setSituacaoPrograma(new SituacaoPrograma());
		programa.getSituacaoPrograma().setTipoSituacao(new TipoSituacao(TipoSituacao.EM_FUNCIONAMENTO));
		programa.getSituacaoPrograma().getTipoSituacao().setDenominacao("fufando");
		programa.getSituacaoPrograma().setDataAlteracaoSituacao(new Date());
		
		programa.setModalidadeEnsino(new ModalidadeEnsino(1));
		
		programa.getModalidadeEnsino().setNome("nome modalidade de ensino");
		
		return programa;
	}

	/**
	 * Cria uma {@link AreaConhecimento} com dados aleatórios
	 * @return
	 */
	private AreaConhecimento buildGrandeArea() {
		AreaConhecimento area = new AreaConhecimento();
		area.setId(8);
		area.setCodigo("codigo area");
		area.setNome("nome area");
		return area;
	}
	
	/**
	 * Cria um {@link TipoRegimeLetivo} com dados aleatórios
	 * @return
	 */
	private TipoRegimeLetivo buildTipoRegimeLetivo() {
		TipoRegimeLetivo tipo = new TipoRegimeLetivo();
		tipo.setId(33);
		tipo.setDenominacao("nome tipo regime");
		return tipo;
	}
	
	/**
	 * Cria um {@link TipoRegimeLetivo} com dados aleatórios
	 * @return
	 */
	private ProgramaTipoRegimeLetivo buildProgramaTipoRegimeLetivo() {
		
		TipoRegimeLetivo tipo = new TipoRegimeLetivo();
		tipo.setId(33);
		tipo.setDenominacao("nome tipo regime");
		
		ProgramaTipoRegimeLetivo tipoRegimeLetivo = new ProgramaTipoRegimeLetivo();
		tipoRegimeLetivo.setId(11441);
		tipoRegimeLetivo.setTipoRegimeLetivo(tipo);
		//tipo.set
		return tipoRegimeLetivo;
	}
	
	private MigracaoPrograma buildMigracaoPrograma() {
		
		MigracaoPrograma migracaoPrograma = new MigracaoPrograma();
		TipoMigracaoPrograma tipoMigracaoPrograma = null;
		
		migracaoPrograma.setId(201);
		migracaoPrograma.setDataMigracao(new Date());
		migracaoPrograma.setTipo(tipoMigracaoPrograma.DESMEMBRAMENTO);
		
		return migracaoPrograma;
	}
}
