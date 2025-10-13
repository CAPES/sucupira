package br.gov.capes.sucupira.coletaonline.integracao.negocio;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.CoordenadorProgramaAdapter;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dao.PessoaFisicaDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteIesDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteSituacaoCursoDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteSituacaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteAfastamento;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteIes;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacaoCurso;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.integracao.dto.DiscenteIntegracaoDto;
import br.gov.capes.sucupira.coletaonline.integracao.dto.DiscenteIntegracaoResponseDto;
import br.gov.capes.sucupira.coletaonline.integracao.dto.IntegracaoColetaErrorMessage;
import br.gov.capes.sucupira.coletaonline.integracao.exception.AcessoNegadoIntegracaoException;
import br.gov.capes.sucupira.coletaonline.integracao.exception.DadosInvalidosIntegracaoException;
import br.gov.capes.sucupira.coletaonline.integracao.exception.NaoEncontradaIntegracaoException;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorDiscente;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ArquivoDto;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupirabase.jsf.UsuarioLogadoService;

@Stateless
public class ProcessadorIntegracaoDiscente extends AbstractProcessadorIntegracao<String, DiscenteIntegracaoDto, DiscenteIntegracaoResponseDto>{
	private final Logger log = LoggerFactory.getLogger(getClass());
	
	@Inject
	private ProcessadorDiscente processadorDiscente;
	
	@Inject
	private PessoaFisicaDao pessoaFisicaDao;
	
	@Inject
	private NomeAbntDao nomeAbntDao;

	@Inject
	private IdentificadorRegistradoDao identificadorRegistradoDao;
	
	@Inject
	private CorreioEletronicoDao correioEletronicoDao;
	
	@Inject
	private ProgramaInstituicaoEnsinoDao programaInstituicaoEnsinoDao;
	
	@Inject
	private CursoDao cursoDao;
	
	@Inject
	private DiscenteSituacaoDao discenteSituacaoDao;
	
	@Inject
	private DiscenteSituacaoCursoDao discenteSituacaoCursoDao;
	
	@Inject
	private DiscenteDao discenteDao;
	
	@Inject
	private DiscenteIesDao discenteIesDao;
	
	protected DiscenteIntegracaoResponseDto createInternal(DiscenteIntegracaoDto dto) throws Exception{
		
		validaDto(dto);
		
		PessoaFisica pessoa = getPessoaFisica(dto);
		CorreioEletronico correioEletronico = null;//getCorreioEletronico(dto);
		List<NomeAbnt> abreviaturas = getAbreviaturas(dto, pessoa);
		
		IdentificadorRegistrado orcid = getOrcid(dto);
		
		Curso curso = getCurso(dto);
		ProgramaInstituicaoEnsino programaIes = getProgramaIes(dto);
		validaAcessoProgramaIes(programaIes);
		
		Date matriculado = getDataMatriculado(dto);
		
		Long discenteAntigoId = null;
		if (curso != null && programaIes != null) {			
			List<DiscenteSituacaoCurso> discentesMesmoNivel = discenteSituacaoCursoDao.findAtualByPessoaGrauPrograma(pessoa.getId(), true, curso.getGrauAcademico().getId(), programaIes.getPrograma().getId());
			if (ValidatorUtil.isNotEmpty(discentesMesmoNivel)) {
				for (DiscenteSituacaoCurso antigo : discentesMesmoNivel) {
					if (antigo.getDiscenteSituacao().isMatriculado()) {
						discenteAntigoId = null;
						break;
					}
					
					if (antigo.getDiscenteSituacao().isTitulado() || antigo.getDiscenteSituacao().isMudancaComDefesa())
						continue;
					
					discenteAntigoId = antigo.getDiscente().getId();			
				}
			}
		}
		
		
		if (ValidatorUtil.isNotEmpty(discenteAntigoId)) {
			return update(String.valueOf(discenteAntigoId), dto);
		}
		
		Discente discente = new Discente();
		discente.setCurso(curso);
		discente.setSituacaoAtual(new DiscenteSituacaoCurso());
		discente.getSituacaoAtual().setData(matriculado);
		discente.getSituacaoAtual().setDiscenteSituacao(new DiscenteSituacao(DiscenteSituacao.MATRICULADO));
		
		if (ValidatorUtil.isNotEmpty(pessoa)) {
			IdentificadorRegistrado cpf = getCpf(dto);
			pessoa.setIdentificadorRegistrado(cpf);
			pessoa.setCorreioEletronico(correioEletronico);
			pessoa.setNomesAbreviados(abreviaturas);
			
			discente.setPessoaFisica(pessoa);
		}
		
		if (ValidatorUtil.isNotEmpty(curso)) {			
			discente.setPrograma(curso.getPrograma());
			discente.setGrauAcademico(curso.getGrauAcademico());
		}
		
		if (ValidatorUtil.isNotEmpty(programaIes)) {			
			discente.getAssociacaoIesDiscenteAtual().setProgramaInstituicaoEnsino(programaIes);
			discente.getAssociacaoIesDiscenteAtual().setInstituicaoEnsino(programaIes.getInstituicaoEnsino());
		}
		
		try {
			processadorDiscente.cadastra(discente, matriculado, null, null, abreviaturas, null, orcid, new ArrayList<DiscenteAfastamento>());
		} catch (DAOException e) {
			log.error("Dados de entrada: {}", dto);
			log.error(e.toString(), e);
			DadosInvalidosIntegracaoException di = new DadosInvalidosIntegracaoException("Erro ao cadastrar discente via integração");
			di.getError().getErrors().add(new IntegracaoColetaErrorMessage(e.getMessage()));
			throw di;
		} catch (NegocioException e) {
			log.error("Dados de entrada: {}", dto);
			log.error(e.toString(), e);
			DadosInvalidosIntegracaoException di = new DadosInvalidosIntegracaoException("Erro na validação dos dados de discente");
			for (String msg : e.getListaMensagens().getMensagens())
				di.getError().getErrors().add(new IntegracaoColetaErrorMessage(msg, "FIELD"));
			
			throw di;
		};
		
		return new DiscenteIntegracaoResponseDto(String.valueOf(discente.getId()), String.valueOf(discente.getCurso().getId()), String.valueOf(discente.getSituacaoAtual().getId()), String.valueOf(discente.getAssociacaoIesDiscenteAtual().getId()));
	}
	
	protected DiscenteIntegracaoResponseDto updateInternal(String id, DiscenteIntegracaoDto dto) throws Exception {
		
		ListaMensagens errors = new ListaMensagens();
		ValidatorUtil.validateRequired(id, "Identificador do discente", errors);
		if (!errors.isEmpty()) {
			NegocioException ne = new NegocioException("Erro na validação dos dados de entrada");
			ne.setListaMensagens(new ListaMensagemNegocio(errors));
		}
		
		Discente discenteBase = discenteDao.findByPrimaryKey(Discente.class, Long.valueOf(id));
		if (discenteBase == null) {
			throw new NaoEncontradaIntegracaoException("O discente informado não foi encontrado na Plataforma Sucupira");
		}
		
		dto.setId(String.valueOf(discenteBase.getId()));
		validaDto(dto);
		
		PessoaFisica pessoa = getPessoaFisica(dto);
		CorreioEletronico correioEletronico = null; //getCorreioEletronico(dto);
		List<NomeAbnt> abreviaturas = getAbreviaturas(dto, pessoa);
		
		IdentificadorRegistrado cpf = getCpf(dto);
		IdentificadorRegistrado orcid = getOrcid(dto);
		
		Curso curso = getCurso(dto);
		ProgramaInstituicaoEnsino programaIes = getProgramaIes(dto);
		validaAcessoProgramaIes(programaIes);
		
		DiscenteIes associacaoIes = getAssociacaoDiscenteIes(dto);
		
		DiscenteSituacaoCurso situacao = getDiscenteSituacaoCurso(dto);
		Date dataSituacao = null;
		if (situacao != null)
			dataSituacao = situacao.getData();
		
		List<Orientacao> orientacoes = getOrientacoes(dto);
		
		Discente discente = new Discente();
		discente.setId(discenteBase.getId());
		discente.setMinterDinter(discenteBase.getMinterDinter());
		discente.setDataCadastro(discenteBase.getDataCadastro());
		discente.setSituacaoAtual(discenteBase.getSituacaoAtual());
		discente.setCurso(discenteBase.getCurso());
		discente.setPrograma(discenteBase.getPrograma());
		discente.setGrauAcademico(discenteBase.getGrauAcademico());
		
		if (ValidatorUtil.isNotEmpty(pessoa)) {		
			discente.setPessoaFisica(pessoa);
		}
		
		if (ValidatorUtil.isNotEmpty(curso)) {			
			discente.setCurso(curso);
			discente.setPrograma(curso.getPrograma());
			discente.setGrauAcademico(curso.getGrauAcademico());
		}
		
		boolean realizarTransferencia = false;
		Date dataTranferencia = null;
		if (ValidatorUtil.isNotEmpty(associacaoIes)) {
			discente.getAssociacaoIesDiscenteAtual().setId(associacaoIes.getId());
			discente.getAssociacaoIesDiscenteAtual().setProgramaInstituicaoEnsino(associacaoIes.getProgramaInstituicaoEnsino());
			discente.getAssociacaoIesDiscenteAtual().setInstituicaoEnsino(associacaoIes.getInstituicaoEnsino());
			
			if (programaIes != null && !associacaoIes.getProgramaInstituicaoEnsino().equals(programaIes)) {
				realizarTransferencia = true;
				dataTranferencia = getDataInicioVinculoDiscenteIes(dto);
				if (dataTranferencia == null) {
					DadosInvalidosIntegracaoException di = new DadosInvalidosIntegracaoException("Erro na validação dos dados de entrada");
					di.getError().getErrors().add(new IntegracaoColetaErrorMessage("Data de início do vínculo do discente com a instituição de ensino: Campo de preenchimento obrigatório", "FIELD"));
					throw di;
				}
			}
		}
		
		try {
			processadorDiscente.altera(discente, dataSituacao, situacao, null, orientacoes, null, abreviaturas, null, orcid, cpf, correioEletronico, new ArrayList<DiscenteAfastamento>(), null, new ArrayList<ArquivoDto>());
			
			if (realizarTransferencia) {
				processadorDiscente.adicionarAssociacaoDiscenteIes(discente, programaIes.getInstituicaoEnsino(), dataTranferencia);
			}
		} catch (DAOException e) {
			log.error(e.toString(), e);
			DadosInvalidosIntegracaoException di = new DadosInvalidosIntegracaoException("Erro ao alterar discente via integração");
			di.getError().getErrors().add(new IntegracaoColetaErrorMessage(e.getMessage()));
			throw di;
		} catch (NegocioException e) {
			log.error(e.toString(), e);
			DadosInvalidosIntegracaoException di = new DadosInvalidosIntegracaoException("Erro na validação dos dados de discente");
			for (String msg : e.getListaMensagens().getMensagens())
				di.getError().getErrors().add(new IntegracaoColetaErrorMessage(msg, "FIELD"));
			
			throw di;
		};
		
		return new DiscenteIntegracaoResponseDto(String.valueOf(discente.getId()), String.valueOf(discente.getCurso().getId()), String.valueOf(discente.getSituacaoAtual().getId()), String.valueOf(discente.getAssociacaoIesDiscenteAtual().getId()));
	}
	
	protected void deleteInternal(String id) throws Exception {
		
		ListaMensagens errors = new ListaMensagens();
		ValidatorUtil.validateRequired(id, "Identificador do discente", errors);
		if (!errors.isEmpty()) {
			NegocioException ne = new NegocioException("Erro na validação dos dados de entrada");
			ne.setListaMensagens(new ListaMensagemNegocio(errors));
		}
		
		Discente discenteBase = discenteDao.findByPrimaryKey(Discente.class, Long.valueOf(id));
		if (discenteBase == null) {
			throw new NaoEncontradaIntegracaoException("O discente informado não foi encontrado na Plataforma Sucupira");
		}
		
		validaAcessoProgramaIes(discenteBase.getAssociacaoIesDiscenteAtual().getProgramaInstituicaoEnsino());
		
		try {
			processadorDiscente.removerDiscente(discenteBase);
		} catch (DAOException e) {
			log.error(e.toString(), e);
			DadosInvalidosIntegracaoException di = new DadosInvalidosIntegracaoException("Erro ao remover discente via integração");
			di.getError().getErrors().add(new IntegracaoColetaErrorMessage(e.getMessage()));
			throw di;
		} catch (NegocioException e) {
			DadosInvalidosIntegracaoException di = new DadosInvalidosIntegracaoException("Erro na validação dos dados de discente");
			for (String msg : e.getListaMensagens().getMensagens())
				di.getError().getErrors().add(new IntegracaoColetaErrorMessage(msg, "FIELD"));
			
			throw di;
		};
	}
	
	private void validaDto(DiscenteIntegracaoDto dto) throws Exception {
		if (dto == null)
			throw new NegocioException("Dados do docente não informados");
		
		ListaMensagens errors = new ListaMensagens();
		ValidatorUtil.validateRequired(dto.getPessoaId(), "Pessoa", errors);
		ValidatorUtil.validateNumeroInteiro(dto.getPessoaId(), "Pessoa", errors);
		ValidatorUtil.validateRequired(dto.getNivelEnsinoId(), "Nível de ensino", errors);
		ValidatorUtil.validateNumeroInteiro(dto.getNivelEnsinoId(), "Nível de ensino", errors);
		ValidatorUtil.validateRequired(dto.getInstituicaoEnsinoId(), "Instituição de ensino", errors);
		ValidatorUtil.validateNumeroInteiro(dto.getInstituicaoEnsinoId(), "Instituição de ensino", errors);
		ValidatorUtil.validateRequired(dto.getProgramaId(), "Programa de pós-graduação", errors);
		ValidatorUtil.validateNumeroInteiro(dto.getProgramaId(), "Programa de pós-graduação", errors);
		ValidatorUtil.validateRequired(dto.getDataIngresso(), "Data de matrícula", errors);
		ValidatorUtil.validateFormatoData(dto.getDataIngresso(), "Data de matrícula", errors);
		
		ValidatorUtil.validateRequired(dto.getSituacaoMatricula(), "Situação do discente", errors);
		if (ValidatorUtil.isNotEmpty(dto.getSituacaoMatricula())) {
			ValidatorUtil.validateRequired(dto.getSituacaoMatricula().getTipoSituacaoMatricula(), "Tipo da situação do discente", errors);
			ValidatorUtil.validateNumeroInteiro(dto.getSituacaoMatricula().getTipoSituacaoMatricula(), "Tipo da situação do discente", errors);
			ValidatorUtil.validateRequired(dto.getSituacaoMatricula().getDataSituacaoMatricula(), "Data da situação do discente", errors);
			ValidatorUtil.validateFormatoData(dto.getSituacaoMatricula().getDataSituacaoMatricula(), "Data da situação do discente", errors);
		}
		
		if (!errors.isEmpty()) {
			DadosInvalidosIntegracaoException di = new DadosInvalidosIntegracaoException("Erro na validação dos dados de entrada");
			for (String msg : errors.toListString())
				di.getError().getErrors().add(new IntegracaoColetaErrorMessage(msg, "FIELD"));
			throw di;
		}
	}
	
	private DiscenteSituacaoCurso getDiscenteSituacaoCurso(DiscenteIntegracaoDto dto) throws Exception{
		DiscenteSituacao situacao = discenteSituacaoDao.findProjetadoById(Long.valueOf(dto.getSituacaoMatricula().getTipoSituacaoMatricula()));
		if (ValidatorUtil.isEmpty(situacao))
			return null;
		
		SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
		Date dataSituacao = null;
		try {
			if (dto.getSituacaoMatricula().getDataSituacaoMatricula() != null)
				dataSituacao = sdf.parse(dto.getSituacaoMatricula().getDataSituacaoMatricula());
		} catch (ParseException e) {
			DadosInvalidosIntegracaoException di = new DadosInvalidosIntegracaoException("Erro na validação dos dados de entrada");
			di.getError().getErrors().add(new IntegracaoColetaErrorMessage("Data de situação do discente: Formato de data inválido", "FIELD"));
			throw di;
		}
		
		DiscenteSituacaoCurso situacaoCurso = new DiscenteSituacaoCurso();
		situacaoCurso.setDiscenteSituacao(situacao);
		situacaoCurso.setData(dataSituacao);
		
		return situacaoCurso;
	}
	
	private Date getDataMatriculado(DiscenteIntegracaoDto dto) throws Exception{
		
		SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
		Date dataMatricula = null;
		try {
			if (dto.getDataIngresso() != null)
				dataMatricula = sdf.parse(dto.getSituacaoMatricula().getDataSituacaoMatricula());
		} catch (ParseException e) {
			DadosInvalidosIntegracaoException di = new DadosInvalidosIntegracaoException("Erro na validação dos dados de entrada");
			di.getError().getErrors().add(new IntegracaoColetaErrorMessage("Data de situação do discente: Formato de data inválido", "FIELD"));
			throw di;
		}
		
		return dataMatricula;
	}
	
	private Curso getCurso(DiscenteIntegracaoDto dto) {
		return cursoDao.findAtivoByGrauAcademicoPrograma(Long.valueOf(dto.getNivelEnsinoId()), Long.valueOf(dto.getProgramaId()));
	}

	
	private ProgramaInstituicaoEnsino getProgramaIes(DiscenteIntegracaoDto dto) throws Exception {
		
		ProgramaInstituicaoEnsino programaIes = programaInstituicaoEnsinoDao.findByProgramaIntituicaoEnsino(Long.valueOf(dto.getInstituicaoEnsinoId()), Long.valueOf(dto.getProgramaId()));
		if (programaIes == null)
			return new ProgramaInstituicaoEnsino();

		return programaIes;
	}

	private List<NomeAbnt> getAbreviaturas(DiscenteIntegracaoDto dto, PessoaFisica pessoaFisica) {
		List<NomeAbnt> abreviaturas = nomeAbntDao.findAllByPessoaFisica(Long.valueOf(dto.getPessoaId()));
		if (ValidatorUtil.isEmpty(abreviaturas)) {
			String nome = ValidatorUtil.isNotEmpty(pessoaFisica) ? pessoaFisica.getNmPessoa() : null;
			NomeAbnt abreviatura = new NomeAbnt(StringUtil.geraAbreviaturaNome(nome));
			abreviatura.setInPrincipal('S');
			abreviatura.setNomeAbntPrincipal(true);
			abreviaturas = new ArrayList<>();
			abreviaturas.add(abreviatura);
		} else {
			Iterator<NomeAbnt> it = abreviaturas.iterator();
			while(it.hasNext()) {
				NomeAbnt abreviatura = it.next();
				if (abreviatura.isPrincipal() || abreviatura.isNomeAbntPrincipal()) {
					break;
				}
				
				if (!it.hasNext()) {
					abreviatura.setInPrincipal('S');
					abreviatura.setNomeAbntPrincipal(true);
				}
			}
		}
			
		return abreviaturas;
	}
	
	private PessoaFisica getPessoaFisica(DiscenteIntegracaoDto dto) {
		PessoaFisica pessoa = pessoaFisicaDao.findByPrimaryKey(PessoaFisica.class, Long.valueOf(dto.getPessoaId()));
		return pessoa;
	}

	private IdentificadorRegistrado getCpf(DiscenteIntegracaoDto dto) {
		IdentificadorRegistrado cpf = identificadorRegistradoDao.findByPessoaTipoIdentificador(Long.valueOf(dto.getPessoaId()), TipoIdentificadorRegistrado.CPF);
		return cpf;
	}
	
	private IdentificadorRegistrado getOrcid(DiscenteIntegracaoDto dto) {
		IdentificadorRegistrado orcid = identificadorRegistradoDao.findByPessoaTipoIdentificador(Long.valueOf(dto.getPessoaId()), TipoIdentificadorRegistrado.ORCID);
		return orcid;
	}
	
	private CorreioEletronico getCorreioEletronico(DiscenteIntegracaoDto dto) {
		return correioEletronicoDao.findGeralProjetado(Long.valueOf(dto.getPessoaId()), 0, Boolean.TRUE, null);
	}
	
	private DiscenteIes getAssociacaoDiscenteIes(DiscenteIntegracaoDto dto) {
		DiscenteIes discenteIes = discenteIesDao.findAtualByDiscente(Long.valueOf(dto.getId()));
		return discenteIes;
	}
	
	private List<Orientacao> getOrientacoes(DiscenteIntegracaoDto dto) {
		return discenteDao.findOrientadores(Long.valueOf(dto.getId()));
	}
	
	private Date getDataInicioVinculoDiscenteIes(DiscenteIntegracaoDto dto) throws DadosInvalidosIntegracaoException {
		SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
		Date data = null;
		try {
			if (dto.getDataInicioVinculoDiscenteIes() != null)
				data = sdf.parse(dto.getDataInicioVinculoDiscenteIes());
		} catch (ParseException e) {
			DadosInvalidosIntegracaoException di = new DadosInvalidosIntegracaoException("Erro na validação dos dados de entrada");
			di.getError().getErrors().add(new IntegracaoColetaErrorMessage("Data de início do vínculo do discente com a instituição de ensino: Formato de data inválido", "FIELD"));
		}
		
		return data;
	}
}
