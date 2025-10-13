package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import java.util.ArrayList;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeFactory;

import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.parametrizacao.ParametroDao;
import br.gov.capes.arq.teste.AbstractSucupiraTeste;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.discentelegado.dominio.PessoaBolsaLegado;
import br.gov.capes.sucupira.coletaonline.dao.FinanciadorDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteIes;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacaoCurso;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaCnpqDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaDeclaratoriaDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaExteriorLegadoDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaSacDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaSacLegadoDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaScbaDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaSgbCapesDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.BolsaSgbFndeDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.DadosBolsaDTO;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.Financiador;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddBolsaDiscente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDiscente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddOrientacao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;


/**
 * Responsável por testar o executor de coleta de dados do discente
 * @author Jusabe Samuel
 */
public class ExecutorColetaDadosDiscenteTest extends AbstractSucupiraTeste {
	
	private static final String SUCUPIRA_CNPJ_CNPQ = "sucupira.cnpjCNPq";
	
	@InjectMocks
	private ExecutorColetaDadosDiscente executor;
	
	@Mock
	private ParametroDao parametroDao;
	
	@Mock
	private FinanciadorDao financiadorDao;
	
	@Test
	public void coletarDiscente_DiscenteAndInformation_CorrectMappingToAddDiscente(){
		
		Discente discente = buildDiscente();
		NomeAbnt nomeAbnt = ExecutorColetaDadosTestUtil.buildNomeAbnt();
		IdentificadorRegistrado ident = ExecutorColetaDadosTestUtil.buildIdentificadorRegistrado();
		String email = "email_x@email.com";
		
		ExecutorColetaDadosDiscente executor = new ExecutorColetaDadosDiscente();
		AddDiscente addDiscente = executor.coletarDiscente(discente, ident, email, nomeAbnt);
		
		assertEquals(discente.getCurso().getId(), addDiscente.getIdCurso());
		assertEquals(discente.getId(), addDiscente.getIdDiscente());
		assertEquals(discente.getAssociacaoIesDiscenteAtual().getIdDiscenteLegado(), addDiscente.getIdDiscenteLegado());
		assertEquals(discente.getPessoa().getId(), addDiscente.getIdPessoa());
		assertEquals(discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId(), addDiscente.getAddProgramaIes().getIdIes());
		
		assertEquals(ident.getTipoIdentificadorRegistrado().getId(), addDiscente.getIdTipoDocumento());
		assertEquals(ident.getTipoIdentificadorRegistrado().getDsTipoIdentificador(), addDiscente.getTipoDocumento());
		assertEquals(ident.getNumeroIdentificadorRegistrado(), addDiscente.getNumeroDocumento());
		assertEquals(ident.getPaisExpedidor().getId(), addDiscente.getIdPaisDocumento());
		assertEquals(ident.getPaisExpedidor().getNmPais(), addDiscente.getPaisDocumento());
		
		assertEquals(discente.getNome(), addDiscente.getNome());
		assertEquals(discente.getRelacionamentoPessoa().getPessoaFisica().getTpGenero(), addDiscente.getSexo());
		assertEquals(discente.getRelacionamentoPessoa().getPessoaFisica().getDtNascimento(), addDiscente.getDataNascimento());
		
		if(discente.getRelacionamentoPessoa().getPessoaFisica().getRacaCor()!=null){
			assertEquals(discente.getRelacionamentoPessoa().getPessoaFisica().getRacaCor().getId(), addDiscente.getIdRacaCor().longValue());
			assertEquals(discente.getRelacionamentoPessoa().getPessoaFisica().getRacaCor().getNome(), addDiscente.getNmRacaCor());
		}
		
		assertEquals(discente.getPessoa().getPais().getId(), addDiscente.getIdPaisNacionalidade());
		assertEquals(discente.getPessoa().getPais().getNmPais(), addDiscente.getPaisNacionalidade());
		
		assertEquals(discente.getSituacaoAtual().getDiscenteSituacao().getId(), addDiscente.getIdSituacao());
		assertEquals(discente.getSituacaoAtual().getDiscenteSituacao().getDenominacao(), addDiscente.getSituacao());
		assertEquals(discente.getSituacaoAtual().getData(), addDiscente.getDataSituacao());
		assertEquals(discente.getDataMatricula(), addDiscente.getDataMatricula());
		
		assertEquals(discente.getGrauAcademico().getId(), addDiscente.getIdGrauAcademico());
		assertEquals(discente.getGrauAcademico().getNome(), addDiscente.getNmGrauAcademico());
		
		assertEquals(discente.isAutorizaComplFinanceira(), addDiscente.isAutorizaComplFinanceira());
		assertEquals(discente.getMinterDinter().getId(), addDiscente.getIdMinterDinter());
		assertEquals(email, addDiscente.getEmail());
		
		assertEquals(nomeAbnt.getNmAbreviadoAbnt(), addDiscente.getAbreviatura());
		
	}
	
	@Test
	public void coletarBolsas_DiscenteAndBolsas_CorrectMappingToAddBolsaDiscente() throws DatatypeConfigurationException, DAOException{
		
		// Objetos base para a gera??o da lista de AddBolsaDiscente
		Financiador financiador = criarFinanciador();
		AddDiscente addDiscente = new AddDiscente();
		DadosBolsaDTO dadosBolsa = buildListaBolsaDiscente();
		
		// Transforma??o dos dados base em uma lista de AddBolsaDiscente
		List<AddBolsaDiscente> listaAddBolsa = executor.coletarBolsas(addDiscente, dadosBolsa);
		
		// Compara??o das listas pr? e p?s execu??o para verificar se os dados informados batem
		testarAderenciaDeListasDeBolsasSac(addDiscente, dadosBolsa, listaAddBolsa);
		testarAderenciaDeListasDeBolsasSacLegado(addDiscente, dadosBolsa, listaAddBolsa);
		testarAderenciaDeListasDeBolsasExteriorLegado(addDiscente, dadosBolsa, listaAddBolsa);
		testarAderenciaDeListasDeBolsasSgbCapes(addDiscente, dadosBolsa, listaAddBolsa);
		testarAderenciaDeListasDeBolsasScba(addDiscente, dadosBolsa, listaAddBolsa);
		testarAderenciaDeListasDeBolsasDeclatarorias(addDiscente, dadosBolsa, listaAddBolsa);
		testarAderenciaDeListasDeBolsasSgbFnde(addDiscente, dadosBolsa, listaAddBolsa);
		testarAderenciaDeListasDeBolsasCnpq(addDiscente, dadosBolsa, listaAddBolsa, financiador);
	}

	private void testarAderenciaDeListasDeBolsasSac(AddDiscente addDiscente, DadosBolsaDTO dadosBolsa, List<AddBolsaDiscente> listaAddBolsa) {
		List<AddBolsaDiscente> bolsasSacAdd = capturarListaDeBolsaADDPorTipo(listaAddBolsa, AddBolsaDiscente.BOLSA_SAC);
		for(int i=0; i< dadosBolsa.getBolsasSacDTO().size(); i++){
			BolsaSacDTO bolsa = dadosBolsa.getBolsasSacDTO().get(i);
			AddBolsaDiscente addBolsa = bolsasSacAdd.get(i);
			
			assertSame(addDiscente, addBolsa.getAddDiscente());
			
			assertEquals(addBolsa.getSituacao(), bolsa.getSituacaoBolsa());
			assertEquals(addBolsa.getDataInicio(), bolsa.getInicioBolsa().toGregorianCalendar().getTime());
			assertEquals(addBolsa.getDataFim(), bolsa.getFimBolsa().toGregorianCalendar().getTime());
			
			assertEquals(addBolsa.getNmIes(), bolsa.getSiglaIes());
			assertEquals(addBolsa.getModalidadeBolsa(), bolsa.getModalidadeBolsa());
			
			assertEquals(addBolsa.getIdProgramaCapes(), (Long) bolsa.getIdBolsa());
			assertEquals(addBolsa.getNmProgramaCapes(), bolsa.getNomeBolsa());
			assertEquals(addBolsa.getSgProgramaCapes(), bolsa.getSiglaBolsa());
			
			assertEquals(addBolsa.getIdFinanciador(), bolsa.getIdAgenciaFomento());
			assertEquals(addBolsa.getNomeFinanciador(), bolsa.getNomeAgenciaFomento());
			assertEquals(addBolsa.getIdTipoDocumento(), TipoIdentificadorRegistrado.getIdTipoIdentificador(bolsa.getTipoDocumentoAgenciaFomento()));
			assertEquals(addBolsa.getTipoDocumento(), bolsa.getTipoDocumentoAgenciaFomento());
			assertEquals(addBolsa.getNumeroDocumento(), bolsa.getDocumentoAgenciaFomento());
		}
	}
	
	private void testarAderenciaDeListasDeBolsasCnpq(AddDiscente addDiscente, DadosBolsaDTO dadosBolsa, List<AddBolsaDiscente> listaAddBolsa, Financiador financiador) {
		List<AddBolsaDiscente> bolsasSacAdd = capturarListaDeBolsaADDPorTipo(listaAddBolsa, AddBolsaDiscente.BOLSA_CNPQ);
		for(int i=0; i< dadosBolsa.getBolsasCnpqDTO().size(); i++){
			BolsaCnpqDTO bolsa = dadosBolsa.getBolsasCnpqDTO().get(i);
			AddBolsaDiscente addBolsa = bolsasSacAdd.get(i);
			
			assertSame(addDiscente, addBolsa.getAddDiscente());
			
			assertEquals(addBolsa.getDataInicio(), CalendarUtil.criarData(bolsa.getInicioBolsa(), "yyyyMM"));
			assertEquals(addBolsa.getDataFim(), CalendarUtil.criarData(bolsa.getInicioBolsa(), "yyyyMM"));
			
			assertEquals(addBolsa.getModalidadeBolsa(), bolsa.getModalidadeBolsa());
			
			assertEquals(addBolsa.getIdFinanciador(), (Long) financiador.getId());
			assertEquals(addBolsa.getNomeFinanciador(), financiador.getPessoa().getNmPessoa());
			assertEquals(addBolsa.getIdTipoDocumento(), (Long) financiador.getPessoa().getTipoIdentificador().getId());
			assertEquals(addBolsa.getTipoDocumento(), financiador.getPessoa().getTipoIdentificador().getDsTipoIdentificador());
			assertEquals(addBolsa.getNumeroDocumento(), financiador.getPessoa().getDsIdentificadorRegistrado());
		}
	}
	
	private void testarAderenciaDeListasDeBolsasSgbFnde(AddDiscente addDiscente, DadosBolsaDTO dadosBolsa, List<AddBolsaDiscente> listaAddBolsa) {
		List<AddBolsaDiscente> bolsasSacAdd = capturarListaDeBolsaADDPorTipo(listaAddBolsa, AddBolsaDiscente.BOLSA_SGB_FNDE);
		for(int i=0; i< dadosBolsa.getBolsasSgbFndeDTO().size(); i++){
			BolsaSgbFndeDTO bolsa = dadosBolsa.getBolsasSgbFndeDTO().get(i);
			AddBolsaDiscente addBolsa = bolsasSacAdd.get(i);
			
			assertSame(addDiscente, addBolsa.getAddDiscente());
			
			assertEquals(addBolsa.getSituacao(), bolsa.getSituacaoBolsa());
			assertEquals(addBolsa.getDataInicio(), bolsa.getInicioBolsa().toGregorianCalendar().getTime());
			assertEquals(addBolsa.getDataFim(), bolsa.getFimBolsa().toGregorianCalendar().getTime());
			
			assertEquals(addBolsa.getNmIes(), bolsa.getSiglaIes());
			assertEquals(addBolsa.getModalidadeBolsa(), bolsa.getModalidadeBolsa());
			
			assertEquals(addBolsa.getNmProgramaCapes(), bolsa.getNomeBolsa());
			assertEquals(addBolsa.getSgProgramaCapes(), bolsa.getSiglaBolsa());
		}
	}
	
	private void testarAderenciaDeListasDeBolsasDeclatarorias(AddDiscente addDiscente, DadosBolsaDTO dadosBolsa, List<AddBolsaDiscente> listaAddBolsa) {
		List<AddBolsaDiscente> bolsasSacAdd = capturarListaDeBolsaADDPorTipo(listaAddBolsa, AddBolsaDiscente.BOLSA_DECLARATORIA);
		for(int i=0; i< dadosBolsa.getBolsasDeclaratoriaDTO().size(); i++){
			BolsaDeclaratoriaDTO bolsa = dadosBolsa.getBolsasDeclaratoriaDTO().get(i);
			AddBolsaDiscente addBolsa = bolsasSacAdd.get(i);
			
			assertSame(addDiscente, addBolsa.getAddDiscente());
			
			assertEquals(addBolsa.getSituacao(), bolsa.getSituacaoBolsa());
			assertEquals(addBolsa.getDataInicio(), bolsa.getInicioBolsa().toGregorianCalendar().getTime());
			assertEquals(addBolsa.getDataFim(), bolsa.getFimBolsa().toGregorianCalendar().getTime());
			
			assertEquals(addBolsa.getNmIes(), bolsa.getSiglaIes());
			assertEquals(addBolsa.getModalidadeBolsa(), bolsa.getModalidadeBolsa());
			
			assertEquals(addBolsa.getIdProgramaCapes(), (Long) bolsa.getIdBolsa());
			assertEquals(addBolsa.getNmProgramaCapes(), "DECLARATORIA");
			assertEquals(addBolsa.getSgProgramaCapes(), "DEC");
			
			assertEquals(addBolsa.getIdFinanciador(), bolsa.getIdAgenciaFomento());
			assertEquals(addBolsa.getNomeFinanciador(), bolsa.getNomeAgenciaFomento());
			assertEquals(addBolsa.getIdTipoDocumento(), TipoIdentificadorRegistrado.getIdTipoIdentificador(bolsa.getTipoDocumentoAgenciaFomento()));
			assertEquals(addBolsa.getTipoDocumento(), bolsa.getTipoDocumentoAgenciaFomento());
			assertEquals(addBolsa.getNumeroDocumento(), bolsa.getDocumentoAgenciaFomento());
		}
	}
	
	private void testarAderenciaDeListasDeBolsasSacLegado(AddDiscente addDiscente, DadosBolsaDTO dadosBolsa, List<AddBolsaDiscente> listaAddBolsa) {
		List<AddBolsaDiscente> bolsasSacLegadoAdd = capturarListaDeBolsaADDPorTipo(listaAddBolsa, AddBolsaDiscente.BOLSA_SAC_LEGADO);
		for(int i=0; i< dadosBolsa.getBolsasSacLegadoDTO().size(); i++){
			BolsaSacLegadoDTO bolsa = dadosBolsa.getBolsasSacLegadoDTO().get(i);
			AddBolsaDiscente addBolsa = bolsasSacLegadoAdd.get(i);
			
			assertSame(addDiscente, addBolsa.getAddDiscente());
			
			assertEquals(addBolsa.getSituacao(), bolsa.getSituacaoBolsa());
			assertEquals(addBolsa.getDataInicio(), bolsa.getInicioBolsa().toGregorianCalendar().getTime());
			assertEquals(addBolsa.getDataFim(), bolsa.getFimBolsa().toGregorianCalendar().getTime());
			
			assertEquals(addBolsa.getNmIes(), bolsa.getSiglaIes());
			assertEquals(addBolsa.getModalidadeBolsa(), bolsa.getModalidadeBolsa());
			
			assertEquals(addBolsa.getNmProgramaCapes(), bolsa.getNomeBolsa());
			assertEquals(addBolsa.getSgProgramaCapes(), bolsa.getSiglaBolsa());
			
			assertEquals(addBolsa.getIdFinanciador(), bolsa.getIdAgenciaFomento());
			assertEquals(addBolsa.getNomeFinanciador(), bolsa.getNomeAgenciaFomento());
			assertEquals(addBolsa.getIdTipoDocumento(), TipoIdentificadorRegistrado.getIdTipoIdentificador(bolsa.getTipoDocumentoAgenciaFomento()));
			assertEquals(addBolsa.getTipoDocumento(), bolsa.getTipoDocumentoAgenciaFomento());
			assertEquals(addBolsa.getNumeroDocumento(), bolsa.getDocumentoAgenciaFomento());
		}
	}
	
	private void testarAderenciaDeListasDeBolsasExteriorLegado(AddDiscente addDiscente, DadosBolsaDTO dadosBolsa, List<AddBolsaDiscente> listaAddBolsa) {
		List<AddBolsaDiscente> bolsasSacLegadoAdd = capturarListaDeBolsaADDPorTipo(listaAddBolsa, AddBolsaDiscente.BOLSA_EXTERIOR_LEGADO);
		for(int i=0; i< dadosBolsa.getBolsasExteriorLegadoDTO().size(); i++){
			BolsaExteriorLegadoDTO bolsa = dadosBolsa.getBolsasExteriorLegadoDTO().get(i);
			AddBolsaDiscente addBolsa = bolsasSacLegadoAdd.get(i);
			
			assertSame(addDiscente, addBolsa.getAddDiscente());
			
			assertEquals(addBolsa.getSituacao(), bolsa.getSituacaoBolsa());
			assertEquals(addBolsa.getDataInicio(), bolsa.getInicioBolsa().toGregorianCalendar().getTime());
			assertEquals(addBolsa.getDataFim(), bolsa.getFimBolsa().toGregorianCalendar().getTime());
			
			assertEquals(addBolsa.getNmIes(), bolsa.getSiglaIes());
			assertEquals(addBolsa.getModalidadeBolsa(), bolsa.getModalidadeBolsa());

			assertEquals(addBolsa.getIdProgramaCapes(), (Long) bolsa.getIdBolsa());
			assertEquals(addBolsa.getNmProgramaCapes(), bolsa.getNomeBolsa());
			assertEquals(addBolsa.getSgProgramaCapes(), bolsa.getSiglaBolsa());
		}
	}
	
	private void testarAderenciaDeListasDeBolsasSgbCapes(AddDiscente addDiscente, DadosBolsaDTO dadosBolsa, List<AddBolsaDiscente> listaAddBolsa) {
		List<AddBolsaDiscente> bolsasSacAdd = capturarListaDeBolsaADDPorTipo(listaAddBolsa, AddBolsaDiscente.BOLSA_SGB_CAPES);
		for(int i=0; i< dadosBolsa.getBolsasSgbCapesDTO().size(); i++){
			BolsaSgbCapesDTO bolsa = dadosBolsa.getBolsasSgbCapesDTO().get(i);
			AddBolsaDiscente addBolsa = bolsasSacAdd.get(i);
			
			assertSame(addDiscente, addBolsa.getAddDiscente());
			
			assertEquals(addBolsa.getSituacao(), bolsa.getSituacaoBolsa());
			assertEquals(addBolsa.getDataInicio(), bolsa.getInicioBolsa().toGregorianCalendar().getTime());
			assertEquals(addBolsa.getDataFim(), bolsa.getFimBolsa().toGregorianCalendar().getTime());
			
			assertEquals(addBolsa.getNmIes(), bolsa.getSiglaIes());
			assertEquals(addBolsa.getModalidadeBolsa(), bolsa.getModalidadeBolsa());
			
			assertEquals(addBolsa.getIdProgramaCapes(), (Long) bolsa.getIdBolsa());
			assertEquals(addBolsa.getNmProgramaCapes(), bolsa.getNomeBolsa());
			assertEquals(addBolsa.getSgProgramaCapes(), bolsa.getSiglaBolsa());
			
			assertEquals(addBolsa.getIdFinanciador(), bolsa.getIdAgenciaFomento());
			assertEquals(addBolsa.getNomeFinanciador(), bolsa.getNomeAgenciaFomento());
			assertEquals(addBolsa.getIdTipoDocumento(), TipoIdentificadorRegistrado.getIdTipoIdentificador(bolsa.getTipoDocumentoAgenciaFomento()));
			assertEquals(addBolsa.getTipoDocumento(), bolsa.getTipoDocumentoAgenciaFomento());
			assertEquals(addBolsa.getNumeroDocumento(), bolsa.getDocumentoAgenciaFomento());
		}
	}
	
	private void testarAderenciaDeListasDeBolsasScba(AddDiscente addDiscente, DadosBolsaDTO dadosBolsa, List<AddBolsaDiscente> listaAddBolsa) {
		List<AddBolsaDiscente> bolsasSacAdd = capturarListaDeBolsaADDPorTipo(listaAddBolsa, AddBolsaDiscente.BOLSA_SCBA);
		for(int i=0; i< dadosBolsa.getBolsasScbaDTO().size(); i++){
			BolsaScbaDTO bolsa = dadosBolsa.getBolsasScbaDTO().get(i);
			AddBolsaDiscente addBolsa = bolsasSacAdd.get(i);
			
			assertSame(addDiscente, addBolsa.getAddDiscente());
			
			assertEquals(addBolsa.getSituacao(), bolsa.getSituacaoBolsa());
			assertEquals(addBolsa.getDataInicio(), bolsa.getInicioBolsa().toGregorianCalendar().getTime());
			assertEquals(addBolsa.getDataFim(), bolsa.getFimBolsa().toGregorianCalendar().getTime());
			
			assertEquals(addBolsa.getNmIes(), bolsa.getSiglaIes());
			assertEquals(addBolsa.getModalidadeBolsa(), bolsa.getModalidadeBolsa());
			
			assertEquals(addBolsa.getNmProgramaCapes(), bolsa.getNomeBolsa());
			assertEquals(addBolsa.getSgProgramaCapes(), bolsa.getSiglaBolsa());
			
			assertEquals(addBolsa.getIdFinanciador(), bolsa.getIdAgenciaFomento());
			assertEquals(addBolsa.getNomeFinanciador(), bolsa.getNomeAgenciaFomento());
			assertEquals(addBolsa.getIdTipoDocumento(), TipoIdentificadorRegistrado.getIdTipoIdentificador(bolsa.getTipoDocumentoAgenciaFomento()));
			assertEquals(addBolsa.getTipoDocumento(), bolsa.getTipoDocumentoAgenciaFomento());
			assertEquals(addBolsa.getNumeroDocumento(), bolsa.getDocumentoAgenciaFomento());
		}
	}
	
	private List<AddBolsaDiscente> capturarListaDeBolsaADDPorTipo(List<AddBolsaDiscente> listaOriginal, long tipoDeBolsa) {
		List<AddBolsaDiscente> listaFiltrada = new ArrayList<>();
		for (AddBolsaDiscente bolsaOriginal : listaOriginal) {
			if (bolsaOriginal.getTipoBolsa().equals((Long) tipoDeBolsa)) {
				listaFiltrada.add(bolsaOriginal);
			}
		}
		return listaFiltrada;
	}

	@Test
	public void coletarOrientadores_DiscenteAndOrientacoes_CorrectMappingToAddOrientacao(){
		
		AddDiscente addDiscente = new AddDiscente();
		addDiscente.setAddPrograma(new AddPrograma());
		
		Map<RelacionamentoPessoa, Docente> mapaDocente = new HashMap<>();
		Map<RelacionamentoPessoa, ParticipanteProgramaIes> mapaParticipante = new HashMap<>();
		Map<RelacionamentoPessoa, PosDoc> mapaPosDoc = new HashMap<>();
		List<Orientacao> listaOrientacao = buildListaOrientacao(mapaDocente, mapaParticipante, mapaPosDoc);
		
		ExecutorColetaDadosDiscente executor = new ExecutorColetaDadosDiscente();
		List<AddOrientacao> listaAddOrientacao = executor.coletarOrientadores(addDiscente, listaOrientacao, mapaDocente, mapaParticipante, mapaPosDoc);
		
		for(int i=0; i<listaOrientacao.size(); i++){
		
			Orientacao orientador = listaOrientacao.get(i);
			AddOrientacao addOrientador = listaAddOrientacao.get(i);
			
			assertSame(addDiscente, addOrientador.getAddDiscente());
			assertSame(addDiscente.getAddPrograma(), addOrientador.getAddPrograma());
			assertEquals(orientador.getId(), addOrientador.getIdOrientacao());
			assertEquals(orientador.getInicio(), addOrientador.getDataInicio());
			assertEquals(orientador.getFim(), addOrientador.getDataFim());
			assertEquals(orientador.isInPrincipal(), addOrientador.isPrincipal());
			
			if(orientador.getRelacionamentoOrientador().isDocente()){
				
				Docente docente = mapaDocente.get(orientador.getRelacionamentoOrientador());
				if(ValidatorUtil.isNotEmpty(docente)){
					assertEquals(docente.getId(), addOrientador.getIdDocente());
				}
				
			}else if(orientador.getRelacionamentoOrientador().isParticipanteExterno()){
				
				ParticipanteProgramaIes part = mapaParticipante.get(orientador.getRelacionamentoOrientador());
				if(ValidatorUtil.isNotEmpty(part)){
					assertEquals(part.getId(), addOrientador.getIdParticipante());
				}
				
			} else if (orientador.getRelacionamentoOrientador().isPosDoc()) {
				PosDoc posDoc = mapaPosDoc.get(orientador.getRelacionamentoOrientador());
				if (ValidatorUtil.isNotEmpty(posDoc))
					assertEquals(posDoc.getId(), addOrientador.getIdPosDoc());
			}
		}
	}
	
	/**
	 * Cria um {@link Discente} com dados aleat?rios
	 * @return
	 */
	private Discente buildDiscente() {
		Discente discente = new Discente();
		
		discente.setId(1);
		discente.getAssociacaoIesDiscenteAtual().setIdDiscenteLegado(98L);
		
		discente.setCurso(new Curso());
		discente.getCurso().setId(19);
		
		discente.setAssociacaoIesDiscenteAtual(new DiscenteIes());
		discente.getAssociacaoIesDiscenteAtual().inicializarDados();
		discente.getAssociacaoIesDiscenteAtual().setInstituicaoEnsino(new InstituicaoEnsino(4344));
		
		PessoaFisica pessoaFisica = ExecutorColetaDadosTestUtil.buildPessoaFisica();
		discente.getRelacionamentoPessoa().inicializarDados();
		discente.getRelacionamentoPessoa().getSubPapel().setPessoa(pessoaFisica);
		
		discente.setSituacaoAtual(new DiscenteSituacaoCurso());
		discente.getSituacaoAtual().setData(CalendarUtil.criarData(1,1,2015));
		
		discente.getSituacaoAtual().setDiscenteSituacao(new DiscenteSituacao());
		discente.getSituacaoAtual().getDiscenteSituacao().setId(2);
		discente.getSituacaoAtual().getDiscenteSituacao().setDenominacao("situacao");
		
		discente.setGrauAcademico(new GrauAcademico());
		discente.getGrauAcademico().setId(5);
		discente.getGrauAcademico().setNome("grau_academico");
		
		discente.setDataMatricula(CalendarUtil.criarData(1,1,2014));
		discente.setAutorizaComplFinanceira(true);
		
		discente.setMinterDinter(new ProgramaMinterDinter());
		discente.getMinterDinter().setId(3);
		
		
		return discente;
	}

	/**
	 * Cria uma lista de orienta??es com dados aleat?rios
	 * @param mapaDocente
	 * @param mapaParticipante
	 * @return
	 */
	private List<Orientacao> buildListaOrientacao(Map<RelacionamentoPessoa, Docente> mapaDocente, Map<RelacionamentoPessoa, ParticipanteProgramaIes> mapaParticipante, Map<RelacionamentoPessoa, PosDoc> mapaPosDoc) {
		List<Orientacao> listaOrientacao = new ArrayList<>();
		
		long[] idsTipoRelacionamento = new long[]{TipoRelacionamentoPessoa.TIPO_DOCENCIA, TipoRelacionamentoPessoa.TIPO_PARTICIPANTE_EXTERNO};
		for(long idTipoRelacionamento : idsTipoRelacionamento){
			Orientacao ori = new Orientacao();
			ori.setRelacionamentoOrientador(new RelacionamentoPessoa(idTipoRelacionamento+1));
			ori.getRelacionamentoOrientador().setTipoRelacionamento(new TipoRelacionamentoPessoa(idTipoRelacionamento));
		
			if(ori.getRelacionamentoOrientador().isDocente()){
				mapaDocente.put(ori.getRelacionamentoOrientador(), new Docente(idTipoRelacionamento-1));
			}else if(ori.getRelacionamentoOrientador().isParticipanteExterno()){
				mapaParticipante.put(ori.getRelacionamentoOrientador(), new ParticipanteProgramaIes(idTipoRelacionamento-1));
			} else if (ori.getRelacionamentoOrientador().isPosDoc())
				mapaPosDoc.put(ori.getRelacionamentoOrientador(), new PosDoc(idTipoRelacionamento-1));
			
			listaOrientacao.add(ori);
		}
		
		return listaOrientacao;
	}
	
	private DadosBolsaDTO buildListaBolsaDiscente() throws DatatypeConfigurationException {
		DadosBolsaDTO dadosBolsa = new DadosBolsaDTO();
		inicializarListasDeDadosDeBolsa(dadosBolsa);

		dadosBolsa.getBolsasSacDTO().add(criarBolsaSacDTO());
		dadosBolsa.getBolsasSacLegadoDTO().add(criarBolsaSacLegadoDTO());
		dadosBolsa.getBolsasExteriorLegadoDTO().add(criarBolsaExteriorLegadoDTO());
		dadosBolsa.getBolsasSgbCapesDTO().add(criarBolsaSgbCapesDTO());
		dadosBolsa.getBolsasScbaDTO().add(criarBolsaScbaDTO());
		dadosBolsa.getBolsasDeclaratoriaDTO().add(criarBolsaDeclaratoriaDTO());
		dadosBolsa.getBolsasSgbFndeDTO().add(criarBolsaSgbFndeDTO());
		dadosBolsa.getBolsasCnpqDTO().add(criarBolsaCnpqDTO());
		
		return dadosBolsa;
	}

	private void inicializarListasDeDadosDeBolsa(DadosBolsaDTO dadosBolsa) {
		dadosBolsa.setBolsasSacDTO(new ArrayList<BolsaSacDTO>());
		dadosBolsa.setBolsasSacLegadoDTO(new ArrayList<BolsaSacLegadoDTO>());
		dadosBolsa.setBolsasExteriorLegadoDTO(new ArrayList<BolsaExteriorLegadoDTO>());
		dadosBolsa.setBolsasSgbCapesDTO(new ArrayList<BolsaSgbCapesDTO>());
		dadosBolsa.setBolsasScbaDTO(new ArrayList<BolsaScbaDTO>());
		dadosBolsa.setBolsasDeclaratoriaDTO(new ArrayList<BolsaDeclaratoriaDTO>());
		dadosBolsa.setBolsasSgbFndeDTO(new ArrayList<BolsaSgbFndeDTO>());
		dadosBolsa.setBolsasCnpqDTO(new ArrayList<BolsaCnpqDTO>());
	}

	private BolsaSacDTO criarBolsaSacDTO() throws DatatypeConfigurationException {
		BolsaSacDTO bolsaSac = new BolsaSacDTO();
		bolsaSac.setSituacaoBolsa(PessoaBolsaLegado.ATIVA.toString());
		bolsaSac.setInicioBolsa(DatatypeFactory.newInstance().newXMLGregorianCalendar(new GregorianCalendar()));
		bolsaSac.setFimBolsa(DatatypeFactory.newInstance().newXMLGregorianCalendar(new GregorianCalendar()));

		bolsaSac.setSiglaIes("sg_programa");	
		bolsaSac.setModalidadeBolsa("3");					
		
		bolsaSac.setIdBolsa(3L);
		bolsaSac.setNomeBolsa("programa_capes");
		bolsaSac.setSiglaBolsa("sg_programa");
		
		bolsaSac.setIdAgenciaFomento((Long) 4344L);
		bolsaSac.setNomeAgenciaFomento("nome_ies_x");
		bolsaSac.setTipoDocumentoAgenciaFomento(TipoIdentificadorRegistrado.PASSAPORTE + "");
		bolsaSac.setDocumentoAgenciaFomento("093048");
		return bolsaSac;
	}
	
	private BolsaSacLegadoDTO criarBolsaSacLegadoDTO() throws DatatypeConfigurationException {
		BolsaSacLegadoDTO bolsaSacLegado = new BolsaSacLegadoDTO();
		bolsaSacLegado.setSituacaoBolsa(PessoaBolsaLegado.ATIVA.toString());
		bolsaSacLegado.setInicioBolsa(DatatypeFactory.newInstance().newXMLGregorianCalendar(new GregorianCalendar()));
		bolsaSacLegado.setFimBolsa(DatatypeFactory.newInstance().newXMLGregorianCalendar(new GregorianCalendar()));

		bolsaSacLegado.setSiglaIes("sg_programa");	
		bolsaSacLegado.setModalidadeBolsa("3");					
		
		bolsaSacLegado.setNomeBolsa("programa_capes");
		bolsaSacLegado.setSiglaBolsa("sg_programa");
		
		bolsaSacLegado.setIdAgenciaFomento((Long) 4344L);
		bolsaSacLegado.setNomeAgenciaFomento("nome_ies_x");
		bolsaSacLegado.setTipoDocumentoAgenciaFomento(TipoIdentificadorRegistrado.PASSAPORTE + "");
		bolsaSacLegado.setDocumentoAgenciaFomento("093048");
		
		return bolsaSacLegado;
	}
	
	private BolsaExteriorLegadoDTO criarBolsaExteriorLegadoDTO() throws DatatypeConfigurationException {
		BolsaExteriorLegadoDTO bolsaExteriorLegado = new BolsaExteriorLegadoDTO();
		bolsaExteriorLegado.setSituacaoBolsa(PessoaBolsaLegado.ATIVA.toString());
		bolsaExteriorLegado.setInicioBolsa(DatatypeFactory.newInstance().newXMLGregorianCalendar(new GregorianCalendar()));
		bolsaExteriorLegado.setFimBolsa(DatatypeFactory.newInstance().newXMLGregorianCalendar(new GregorianCalendar()));

		bolsaExteriorLegado.setSiglaIes("sg_programa");	
		bolsaExteriorLegado.setModalidadeBolsa("3");					
		
		bolsaExteriorLegado.setIdBolsa(3L);
		bolsaExteriorLegado.setNomeBolsa("programa_capes");
		bolsaExteriorLegado.setSiglaBolsa("sg_programa");
		
		return bolsaExteriorLegado;
	}
	
	private BolsaSgbCapesDTO criarBolsaSgbCapesDTO() throws DatatypeConfigurationException {
		BolsaSgbCapesDTO bolsaSgbCapes = new BolsaSgbCapesDTO();
		bolsaSgbCapes.setSituacaoBolsa(PessoaBolsaLegado.ATIVA.toString());
		bolsaSgbCapes.setInicioBolsa(DatatypeFactory.newInstance().newXMLGregorianCalendar(new GregorianCalendar()));
		bolsaSgbCapes.setFimBolsa(DatatypeFactory.newInstance().newXMLGregorianCalendar(new GregorianCalendar()));

		bolsaSgbCapes.setSiglaIes("sg_programa");	
		bolsaSgbCapes.setModalidadeBolsa("3");					
		
		bolsaSgbCapes.setIdBolsa(3L);
		bolsaSgbCapes.setNomeBolsa("programa_capes");
		bolsaSgbCapes.setSiglaBolsa("sg_programa");
		
		bolsaSgbCapes.setIdAgenciaFomento((Long) 4344L);
		bolsaSgbCapes.setNomeAgenciaFomento("nome_ies_x");
		bolsaSgbCapes.setTipoDocumentoAgenciaFomento(TipoIdentificadorRegistrado.PASSAPORTE + "");
		bolsaSgbCapes.setDocumentoAgenciaFomento("093048");
		
		return bolsaSgbCapes;
	}
	
	private BolsaScbaDTO criarBolsaScbaDTO() throws DatatypeConfigurationException {
		BolsaScbaDTO bolsaScba = new BolsaScbaDTO();
		bolsaScba.setSituacaoBolsa(PessoaBolsaLegado.ATIVA.toString());
		bolsaScba.setInicioBolsa(DatatypeFactory.newInstance().newXMLGregorianCalendar(new GregorianCalendar()));
		bolsaScba.setFimBolsa(DatatypeFactory.newInstance().newXMLGregorianCalendar(new GregorianCalendar()));

		bolsaScba.setSiglaIes("sg_programa");	
		bolsaScba.setModalidadeBolsa("3");					
		
		bolsaScba.setNomeBolsa("programa_capes");
		bolsaScba.setSiglaBolsa("sg_programa");
		
		bolsaScba.setIdAgenciaFomento((Long) 4344L);
		bolsaScba.setNomeAgenciaFomento("nome_ies_x");
		bolsaScba.setTipoDocumentoAgenciaFomento(TipoIdentificadorRegistrado.PASSAPORTE + "");
		bolsaScba.setDocumentoAgenciaFomento("093048");
		
		return bolsaScba;
	}
	
	private BolsaDeclaratoriaDTO criarBolsaDeclaratoriaDTO() throws DatatypeConfigurationException {
		BolsaDeclaratoriaDTO bolsaDeclaratoria = new BolsaDeclaratoriaDTO();
		bolsaDeclaratoria.setSituacaoBolsa(PessoaBolsaLegado.ATIVA.toString());
		bolsaDeclaratoria.setInicioBolsa(DatatypeFactory.newInstance().newXMLGregorianCalendar(new GregorianCalendar()));
		bolsaDeclaratoria.setFimBolsa(DatatypeFactory.newInstance().newXMLGregorianCalendar(new GregorianCalendar()));

		bolsaDeclaratoria.setSiglaIes("sg_programa");	
		bolsaDeclaratoria.setModalidadeBolsa("3");					
		
		bolsaDeclaratoria.setIdBolsa(3L);
		
		bolsaDeclaratoria.setIdAgenciaFomento((Long) 4344L);
		bolsaDeclaratoria.setNomeAgenciaFomento("nome_ies_x");
		bolsaDeclaratoria.setTipoDocumentoAgenciaFomento(TipoIdentificadorRegistrado.PASSAPORTE + "");
		bolsaDeclaratoria.setDocumentoAgenciaFomento("093048");
		
		return bolsaDeclaratoria;
	}
	
	private BolsaSgbFndeDTO criarBolsaSgbFndeDTO() throws DatatypeConfigurationException {
		BolsaSgbFndeDTO bolsaSgbFnde = new BolsaSgbFndeDTO();
		bolsaSgbFnde.setSituacaoBolsa(PessoaBolsaLegado.ATIVA.toString());
		bolsaSgbFnde.setInicioBolsa(DatatypeFactory.newInstance().newXMLGregorianCalendar(new GregorianCalendar()));
		bolsaSgbFnde.setFimBolsa(DatatypeFactory.newInstance().newXMLGregorianCalendar(new GregorianCalendar()));

		bolsaSgbFnde.setSiglaIes("sg_programa");	
		bolsaSgbFnde.setModalidadeBolsa("3");					
		
		bolsaSgbFnde.setNomeBolsa("programa_capes");
		bolsaSgbFnde.setSiglaBolsa("sg_programa");
		
		return bolsaSgbFnde;
	}
	
	private BolsaCnpqDTO criarBolsaCnpqDTO() throws DatatypeConfigurationException {
		BolsaCnpqDTO bolsaCnpq = new BolsaCnpqDTO();

		bolsaCnpq.setInicioBolsa("201904");
		bolsaCnpq.setFimBolsa("201904");
		bolsaCnpq.setModalidadeBolsa("3");					
		
		return bolsaCnpq;
	}

	@Override
	public void inicializaProcessador() {
		
	}

	@Override
	public void inicializaDao() {
		String cnpj = "00.000.000-0000/00";
		Mockito.when(parametroDao.getParametro(SUCUPIRA_CNPJ_CNPQ)).thenReturn(cnpj);
		Mockito.when(financiadorDao.findFinanciadorByCnpj(cnpj)).thenReturn(criarFinanciador());
	}

	private Financiador criarFinanciador() {
		Financiador financiadorCnpq = new Financiador();
		financiadorCnpq.setId(1);
		financiadorCnpq.setPessoa(new PessoaJuridica());
		financiadorCnpq.getPessoa().setNmPessoa("Nome");
		
		financiadorCnpq.getPessoa().setTipoIdentificador(new TipoIdentificadorRegistrado());
		financiadorCnpq.getPessoa().getTipoIdentificador().setId(TipoIdentificadorRegistrado.CNPJ);
		financiadorCnpq.getPessoa().getTipoIdentificador().setDsTipoIdentificador("CNPJ");
		financiadorCnpq.getPessoa().setDsIdentificadorRegistrado("00.000.000-0000/00");
		return financiadorCnpq;
	}
	
}