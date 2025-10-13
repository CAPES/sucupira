package br.gov.capes.sucupira.gestaoppg.migracaoPrograma.helper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Named;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.EnderecoFisicoDao;
import br.gov.capes.corporativo.dao.EnderecoURLDao;
import br.gov.capes.corporativo.dao.TelefoneDao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.ETipoFisicoTelefone;
import br.gov.capes.corporativo.dominio.EnderecoFisico;
import br.gov.capes.corporativo.dominio.EnderecoURL;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.Telefone;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaIesPeriodo;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsinoTelefone;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.gestaoppg.geradorCodigo.EEstrategiaGeracaoCodigo;
import br.gov.capes.sucupira.gestaoppg.geradorCodigo.FabricaEstrategiaGeracaoCodigo;
import br.gov.capes.sucupira.gestaoppg.geradorCodigo.IEstrategiaGeracaoCodigo;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dao.MigracaoProgramaDao;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.DadosMigradosDto;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.MigracaoPrograma;

@Named
public class MigracaoProgramaHelper {
	
	@Inject
	private MigracaoProgramaDao dao;
	
	public static Map<GrauAcademico,GrauAcademico> EQUIVALENCIA_GRAU_ACADEMICO;
	
	static{
		EQUIVALENCIA_GRAU_ACADEMICO = new HashMap<>();
		
		EQUIVALENCIA_GRAU_ACADEMICO.put(new GrauAcademico(GrauAcademico.MESTRADO_PROFISSIONAL), new GrauAcademico(GrauAcademico.MESTRADO_ACADEMICO));
		EQUIVALENCIA_GRAU_ACADEMICO.put(new GrauAcademico(GrauAcademico.DOUTORADO_PROFISSIONAL), new GrauAcademico(GrauAcademico.DOUTORADO));
		EQUIVALENCIA_GRAU_ACADEMICO.put(new GrauAcademico(GrauAcademico.MESTRADO_ACADEMICO), new GrauAcademico(GrauAcademico.MESTRADO_PROFISSIONAL));
		EQUIVALENCIA_GRAU_ACADEMICO.put(new GrauAcademico(GrauAcademico.DOUTORADO), new GrauAcademico(GrauAcademico.DOUTORADO_PROFISSIONAL));
	}
	
	public static List<RelacionamentoPessoa> getRelacionamentosSelecionados(MigracaoPrograma migracao){
		return getRelacionamentosSelecionados(migracao.getDiscentes(), migracao.getDocentes(), migracao.getParticipantes());
	}
	
	public static List<RelacionamentoPessoa> getRelacionamentosSelecionados(List<Discente> discentes, List<Docente> docentes, List<ParticipanteProgramaIes> participantes){
		List<RelacionamentoPessoa> relacionamentos = new ArrayList<>();
		
		if (ValidatorUtil.isNotEmpty(docentes))
			for (Docente docente : docentes){
				relacionamentos.add(docente.getRelacionamentoPessoa());
			}
		
		if (ValidatorUtil.isNotEmpty(participantes))
			for (ParticipanteProgramaIes participante : participantes){
				relacionamentos.add(participante.getRelacionamentoPessoa());
			}
		
		if (ValidatorUtil.isNotEmpty(discentes))
			for (Discente discente : discentes){
				relacionamentos.add(discente.getRelacionamentoPessoa());
			}
		
		return relacionamentos;
	}
	
	/**
	 * Monta o programa a partir dos dados passados, para ser cadastrado
	 * @return
	 */
	public static Programa buildPrograma(String nome, String nomeIngles, ProgramaModalidade modalidade, AreaConhecimento areaConhecimento, 
			Date dataRecomendacao, InstituicaoEnsino instituicaoPrincipal, TipoSituacao tpSituacao){
		Programa programa = new Programa();
		
		programa.setNome(nome.toUpperCase());
		if (ValidatorUtil.isNotEmpty(nomeIngles))
			programa.setNomeIngles(nomeIngles.toUpperCase());
		programa.setModalidade(modalidade);
		programa.setAreaConhecimento(areaConhecimento);
		programa.setDataCadastro(new Date());
		
		programa.setDataRecomendacao(dataRecomendacao);
		
		IEstrategiaGeracaoCodigo estrategia = FabricaEstrategiaGeracaoCodigo.createEstrategiaGeracao(EEstrategiaGeracaoCodigo.ANTIGA);
		String codigoPrograma = estrategia.gerarCodigoPrograma(instituicaoPrincipal);
		programa.setCodigo(codigoPrograma);
		programa.setCodigoSNPG(codigoPrograma);
		
		SituacaoPrograma sitAtualPrograma = new SituacaoPrograma();
		sitAtualPrograma.setPrograma(programa);
		sitAtualPrograma.setTipoSituacao(tpSituacao);
		sitAtualPrograma.setDataAlteracaoSituacao(new Date());		
		sitAtualPrograma.setDataCadastro(new Date());
		
		programa.setSituacaoPrograma(sitAtualPrograma);
		
		return programa;
	}
	
	/**
	 * Monta os cursos a serem salvos a partir da proposta do curso
	 * @param fichaAvaliacao
	 * @param propostaCurso
	 * @param programa
	 * @param reconsideracao
	 * @return
	 */
	public static Curso buildCurso(String nome, Programa programa, ProgramaModalidade modalidade, GrauAcademico grau, Long idProposta, 
			Date dataRecomendacao, Date dataInicioFuncionamento, Long creditosOutros, Long creditosDisciplina, Long creditosTrabalhoConclusao, 
			Long equivalenciaCargaHoraria,TipoSituacao tpSituacao, String conceito, String origemConceito) {
		
		Curso curso = new Curso();

		curso.setNome(nome.toUpperCase());
		curso.setIdProposta(idProposta);
		curso.setPrograma(programa);
		curso.setModalidade(modalidade);
		curso.setGrauAcademico(grau);
		curso.setCreditosOutros(creditosOutros);
		curso.setCreditosDisciplinas(creditosDisciplina);
		curso.setCreditosTrabConclusao(creditosTrabalhoConclusao);
		curso.setEquivalenciaCreditoCargaHoraria(equivalenciaCargaHoraria);
		
		IEstrategiaGeracaoCodigo estrategia = FabricaEstrategiaGeracaoCodigo.createEstrategiaGeracao(EEstrategiaGeracaoCodigo.ANTIGA);
		String codigoCursoGerado = estrategia.gerarCodigoCurso(programa, grau);
		curso.setCodigo(codigoCursoGerado);
		curso.setCodigoSNPG(codigoCursoGerado);
		
		curso.setDataRecomendacao(dataRecomendacao);
		
		SituacaoCurso sitAtualCurso = new SituacaoCurso();
		sitAtualCurso.setCurso(curso);
		sitAtualCurso.setDataCadastro(new Date());		
		sitAtualCurso.setDataAlteracaoSituacao(new Date());		
		sitAtualCurso.setTipoSituacao(tpSituacao);
		curso.setSituacaoCurso(sitAtualCurso);

		curso.setOrigemConceito(origemConceito);
		curso.setCsConceito(conceito);
		
		return curso;
	}
	
	/**
	 * Monta um {@link ProgramaInstituicaoEnsino} com base no programa e na propostaIes
	 * @param programa
	 * @param propostaIes
	 * @return
	 */
	public static ProgramaInstituicaoEnsino buildProgramaInstituicaoEnsino(Programa programa, InstituicaoEnsino ies, Date inclusao, boolean principal) {
		
		ProgramaInstituicaoEnsino programaIes = new ProgramaInstituicaoEnsino();

		programaIes.setInstituicaoEnsino(ies);
		programaIes.setPrograma(programa);
		programaIes.setPrincipal(principal);
		
		ProgramaIesPeriodo periodo = new ProgramaIesPeriodo();
		periodo.setDataInclusao(new Date());
		
		programaIes.setPeriodos(new ArrayList<ProgramaIesPeriodo>());
		programaIes.getPeriodos().add(periodo);
		
		programaIes.setCorreioEletronico(null);
		programaIes.setEnderecoURL(buildEnderecoURL(ies));
		programaIes.setEnderecoFisico(buildEnderecoFisico(ies));
		
		programaIes.setNrLatitude(null);
		programaIes.setNrLongitude(null);
		
		Telefone telefoneFax = buildTelefone(ies, ETipoFisicoTelefone.FAX);
		if(telefoneFax != null){
			programaIes.setFax(buildProgramaInstituicaoEnsinoTelefone(programaIes, telefoneFax));
		}
		
		Telefone telefoneFixo = buildTelefone(ies, ETipoFisicoTelefone.FIXO);
		if(telefoneFixo != null){
			programaIes.setProgramaInstituicaoEnsinoTelefone(new ArrayList<ProgramaInstituicaoEnsinoTelefone>());
			programaIes.getProgramaInstituicaoEnsinoTelefone().add(buildProgramaInstituicaoEnsinoTelefone(programaIes, telefoneFixo));
		}
		
		return programaIes;
	}

	/**
	 * Monta um {@link ProgramaInstituicaoEnsinoTelefone} com base no ProgramaIEs e o telefone
	 * @param programaIes
	 * @param telefoneFixo
	 * @return
	 */
	private static ProgramaInstituicaoEnsinoTelefone buildProgramaInstituicaoEnsinoTelefone(ProgramaInstituicaoEnsino programaIes, Telefone telefone) {
		ProgramaInstituicaoEnsinoTelefone ptel = new ProgramaInstituicaoEnsinoTelefone();
		ptel.setTelefone(telefone);
		ptel.setTipoFinalidadeEndereco(new TipoFinalidadeEndereco(TipoFinalidadeEndereco.REFERENCIA_PROGRAMA));
		ptel.setProgramaInstituicaoEnsino(programaIes);
		ptel.setInstituicaoEnsino(programaIes.getInstituicaoEnsino());
		return ptel;
	}

	/**
	 * Monta um {@link Telefone} que tenha a IES e o tipo fisico informado
	 * @param instituicao
	 * @param tipoFisico
	 * @return
	 */
	private static Telefone buildTelefone(InstituicaoEnsino instituicao, ETipoFisicoTelefone tipoFisico) {
		
		TelefoneDao telefoneDao = BeanUtil.getBean(TelefoneDao.class);
		Telefone telefone = telefoneDao.findUltimoTelefoneByPessoa(instituicao.getId(), TipoFinalidadeEndereco.CONTATO, tipoFisico.getCodigo());
		if(telefone != null){
			telefone = CloneUtil.clone(telefone);
			telefone.setId(0);
			telefone.setTipoFinalidadeEndereco(new TipoFinalidadeEndereco(TipoFinalidadeEndereco.REFERENCIA_PROGRAMA));
		}
		return telefone;
	}
	
	/**
	 * Monta um novo {@link EnderecoFisico} para ser salvo no {@link ProgramaInstituicaoEnsino}
	 * @param instituicao
	 * @return
	 */
	private static EnderecoFisico buildEnderecoFisico(InstituicaoEnsino instituicao) {
		
		EnderecoFisicoDao enderecoFisicoDao = BeanUtil.getBean(EnderecoFisicoDao.class);
		
		EnderecoFisico enderecoFisico = enderecoFisicoDao.findEnderecoFisicoPrincipalByPessoa(instituicao.getId(), TipoFinalidadeEndereco.CONTATO);

		if (ValidatorUtil.isEmpty(enderecoFisico)){

			enderecoFisico = enderecoFisicoDao.findEnderecoFisicoPrincipalByPessoa(instituicao.getId(), TipoFinalidadeEndereco.COMERCIAL);
			if (ValidatorUtil.isEmpty(enderecoFisico)){
				enderecoFisico = enderecoFisicoDao.findEnderecoFisicoPrincipalByPessoa(instituicao.getId(), null);
			}
			
		}
		
		if(enderecoFisico != null){
			enderecoFisico = CloneUtil.clone(enderecoFisico);
			enderecoFisico.setId(0);
			enderecoFisico.setTipoFinalidadeEndereco(new TipoFinalidadeEndereco(TipoFinalidadeEndereco.REFERENCIA_PROGRAMA));
		}

		return enderecoFisico;
	}

	/**
	 * Monta um novo {@link EnderecoURL} para ser salvo no {@link ProgramaInstituicaoEnsino}
	 * @param instituicao
	 * @return
	 */
	private static EnderecoURL buildEnderecoURL(InstituicaoEnsino instituicao) {
		
		EnderecoURLDao enderecoURLDao = BeanUtil.getBean(EnderecoURLDao.class);
		
		EnderecoURL endUrl = enderecoURLDao.findEnderecoByPessoa(instituicao.getId());
		if(endUrl != null){
			endUrl = CloneUtil.clone(endUrl);
			endUrl.setId(0);
			endUrl.setFinalidadeEndereco(new TipoFinalidadeEndereco(TipoFinalidadeEndereco.REFERENCIA_PROGRAMA));
		}
		return endUrl;
	}

	public static boolean isDataReferenciaNoPeriodo (Date dataReferencia, Date inicio, Date fim){
		
		if (ValidatorUtil.isEmpty(inicio))
			return false;
		
		if (dataReferencia.before(inicio))
			return true;
		
		if (ValidatorUtil.isNotEmpty(fim))
			return CalendarUtil.isContidoPeriodo(dataReferencia, inicio, fim, true);
		else
			return inicio.before(dataReferencia); 
	}

	public static String dadosMigracaoToString(DadosMigradosDto dto) throws NegocioException{
		
		try {
			ObjectMapper mapper = new ObjectMapper();
			return mapper.writeValueAsString(dto);
		} catch (JsonProcessingException e) {
			throw new NegocioException("Ocorreu um erro ao converter os dados da migração para texto.",e.getCause());
		}
	}
	
	public static DadosMigradosDto StringToDadosMigracaoDto(String text) throws NegocioException{
		try {
			ObjectMapper mapper = new ObjectMapper();
			return mapper.readValue(text, DadosMigradosDto.class);
		} catch (IOException e) {
			throw new NegocioException("Ocorreu um erro ao converter o texto para os dados da migração.",e.getCause());
		}
	}
	
	public static boolean isDestinoMigracao(Programa programa){
		return (ValidatorUtil.isNotEmpty(programa) && BeanUtil.getBean(MigracaoProgramaDao.class).existeMigracao(0, 0, 0, 0, 0, programa.getId(), null));
	}
	
	public static boolean isOrigemMigracao(Programa programa){
		return (ValidatorUtil.isNotEmpty(programa) && BeanUtil.getBean(MigracaoProgramaDao.class).existeMigracao(0, 0, programa.getId(), 0, 0, 0, null));
	}
	
	/**
	 * Recupera as migrações originárias do programa informado.
	 * @param programa
	 * @return
	 */
	public static List<MigracaoPrograma> getMigracoesOrigem(Programa programa){
		if (ValidatorUtil.isNotEmpty(programa)){
			return BeanUtil.getBean(MigracaoProgramaDao.class).findGeral(0, 0, 0, 0, programa.getId(), null, 0l, 0l, null);
		}
		return null;
	}
	
	/**
	 * Recupera as migrações que o programa informado originou.
	 * @param programa
	 * @return
	 */
	public static List<MigracaoPrograma> getMigracoesDestino(Programa programa){
		if (ValidatorUtil.isNotEmpty(programa)){
			return BeanUtil.getBean(MigracaoProgramaDao.class).findGeral(0, programa.getId(), 0, 0, 0, null, 0l, 0l, null);
		}
		return null;
	}
	
	/**
	 * Recupera os dados da migração que originou o discente
	 * @param discente
	 * @return
	 * @throws NegocioException
	 */
	public static MigracaoPrograma getMigracaoOrigemDiscente(Discente discente) throws NegocioException{
		if (ValidatorUtil.isEmpty(discente) || ValidatorUtil.isEmpty(discente.getPrograma()))
			return null;
		
		List<MigracaoPrograma> migracoes = getMigracoesOrigem(discente.getPrograma());
		if (ValidatorUtil.isNotEmpty(migracoes)){
			for (MigracaoPrograma migracao : migracoes){
				DadosMigradosDto dados = StringToDadosMigracaoDto(migracao.getDetalheMigracao());
				if (ValidatorUtil.isNotEmpty(dados.getDiscentes()) && dados.getDiscentes().containsValue(discente.getId()))
					return migracao;
			}
		}
		return null;
	}
	
	/**
	 * Recupera os dados de migração que o discente originou
	 * @param discente
	 * @param programa
	 * @return
	 * @throws NegocioException
	 */
	public static MigracaoPrograma getMigracaoDestinoDiscente(Discente discente) throws NegocioException{
		if (ValidatorUtil.isEmpty(discente) || ValidatorUtil.isEmpty(discente.getPrograma()))
			return null;
		
		List<MigracaoPrograma> migracoes = getMigracoesDestino(discente.getPrograma());
		if (ValidatorUtil.isNotEmpty(migracoes)){
			for (MigracaoPrograma migracao : migracoes){
				DadosMigradosDto dados = StringToDadosMigracaoDto(migracao.getDetalheMigracao());
				if (ValidatorUtil.isNotEmpty(dados.getDiscentes()) && dados.getDiscentes().containsKey(discente.getId()))
					return migracao;
			}
		}
		return null;
	}
	
	/**
	 * Recupera os dados de migração que o discente originou
	 * @param discente
	 * @param programa
	 * @return
	 * @throws NegocioException
	 */
	public boolean isDiscenteResultadoMigracao(Discente discente) throws NegocioException{
		if (ValidatorUtil.isEmpty(discente) || ValidatorUtil.isEmpty(discente.getPrograma()))
			return false;
		
		List<MigracaoPrograma> migracoes = dao.findGeral(0, 0, 0, 0, discente.getPrograma().getId(), null, 0l, 0l, null);
		if (ValidatorUtil.isNotEmpty(migracoes)){
			for (MigracaoPrograma migracao : migracoes){
				DadosMigradosDto dados = StringToDadosMigracaoDto(migracao.getDetalheMigracao());
				if (ValidatorUtil.isNotEmpty(dados.getDiscentes()) && dados.getDiscentes().containsValue(discente.getId()))
					return true;
			}
		}
		return false;
	}
	
	public static List<MigracaoPrograma> getMigracoesOrigemView(Programa programa){
		if (ValidatorUtil.isNotEmpty(programa)){
			return BeanUtil.getBean(MigracaoProgramaDao.class).findGeralView(programa.getId(), 0l);
		}
		return null;
	}
	
	public static List<MigracaoPrograma> getMigracoesDestinoView(Programa programa){
		if (ValidatorUtil.isNotEmpty(programa)){
			return BeanUtil.getBean(MigracaoProgramaDao.class).findGeralView(0, programa.getId());
		}
		return null;
	}
	
}