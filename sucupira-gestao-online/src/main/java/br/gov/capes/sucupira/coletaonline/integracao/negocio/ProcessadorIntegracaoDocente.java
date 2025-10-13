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
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dao.TituloPessoaFisicaDao;
import br.gov.capes.corporativo.dao.VinculoEmpregoDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.corporativo.dominio.VinculoEmprego;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteRelacionamentoCategoriaDao;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteIes;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteRelacionamentoCategoria;
import br.gov.capes.sucupira.coletaonline.integracao.dto.DocenteIntegracaoDto;
import br.gov.capes.sucupira.coletaonline.integracao.dto.DocenteIntegracaoResponseDto;
import br.gov.capes.sucupira.coletaonline.integracao.dto.IntegracaoColetaErrorMessage;
import br.gov.capes.sucupira.coletaonline.integracao.exception.AcessoNegadoIntegracaoException;
import br.gov.capes.sucupira.coletaonline.integracao.exception.DadosInvalidosIntegracaoException;
import br.gov.capes.sucupira.coletaonline.integracao.exception.NaoEncontradaIntegracaoException;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorCadastroDocente;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupirabase.jsf.UsuarioLogadoService;

@Stateless
public class ProcessadorIntegracaoDocente extends AbstractProcessadorIntegracao<String, DocenteIntegracaoDto, DocenteIntegracaoResponseDto>{
	private final Logger log = LoggerFactory.getLogger(getClass());
	
	@Inject
	private ProcessadorCadastroDocente processadorDocente;
	
	@Inject
	private PessoaFisicaDao pessoaFisicaDao;
	
	@Inject
	private TituloPessoaFisicaDao tituloPessoaFisicaDao;
	
	@Inject
	private NomeAbntDao nomeAbntDao;

	@Inject
	private IdentificadorRegistradoDao identificadorRegistradoDao;
	
	@Inject
	private CorreioEletronicoDao correioEletronicoDao;
	
	@Inject
	private VinculoEmpregoDao vinculoEmpregoDao;
	
	@Inject
	private RelacionamentoPessoaDao relacionamentoPessoaDao;
	
	@Inject
	private ProgramaInstituicaoEnsinoDao programaInstituicaoEnsinoDao;
	
	@Inject
	private DocenteRelacionamentoCategoriaDao docenteRelacionamentoCategoriaDao;
	
	@Inject
	private DocenteDao docenteDao;
	
	protected DocenteIntegracaoResponseDto createInternal(DocenteIntegracaoDto dto) throws Exception {
		
		validaDto(dto);
		
		PessoaFisica pessoa = getPessoaFisica(dto);
		TituloPessoaFisica titulacao = null;
		CorreioEletronico correioEletronico = null;//getCorreioEletronico(dto);
		List<NomeAbnt> abreviaturas = getAbreviaturas(dto, pessoa);
		
		if (pessoa != null) {
			IdentificadorRegistrado cpf = getCpf(dto);
			pessoa.setIdentificadorRegistrado(cpf);
			pessoa.setCorreioEletronico(correioEletronico);
			pessoa.setNomesAbreviados(abreviaturas);
		}
		
		IdentificadorRegistrado orcid = getOrcid(dto);
		
		List<DocenteRelacionamentoCategoria> vinculos = getDocenteRelacionamentoCategoria(dto);
		
		ProgramaInstituicaoEnsino programaIes = getProgramaIes(dto);
		validaAcessoProgramaIes(programaIes);
		
		RelacionamentoPessoa relacionamento = getRelacionamento(dto, programaIes);
		
		VinculoEmprego vinculoEmprego = getVinculoEmprego(dto, relacionamento, programaIes);
		
		Docente docente = new Docente();
		docente.setPessoaFisica(pessoa);
		docente.setCategorias(vinculos);
		
		if (ValidatorUtil.isNotEmpty(relacionamento)) {
			docente.getRelacionamentoPessoa().setId(relacionamento.getId());
		}
		
		// Reativa um docente desvinculado
		if (ValidatorUtil.isNotEmpty(pessoa) && ValidatorUtil.isNotEmpty(programaIes)) {
			Docente docenteBase = docenteDao.findApenasUm(pessoa.getId(), programaIes.getPrograma().getId(), programaIes.getId());
			if (ValidatorUtil.isNotEmpty(docenteBase)) {
				DocenteRelacionamentoCategoria ultimaCategoria = docenteRelacionamentoCategoriaDao.findUltimoByDocente(docenteBase.getId());
				if (ValidatorUtil.isNotEmpty(ultimaCategoria) && ValidatorUtil.isNotEmpty(ultimaCategoria.getDtFim())) {
					return update(String.valueOf(docenteBase.getId()), dto);
				}
			}
		}
		
		try {
			processadorDocente.cadastraDocente(titulacao, docente, programaIes, pessoa, vinculoEmprego, vinculos, titulacao, abreviaturas, orcid);
		} catch (DAOException e) {
			log.error("Dados de entrada: {}", dto);
			log.error(e.toString(), e);
			DadosInvalidosIntegracaoException di = new DadosInvalidosIntegracaoException("Erro ao cadastrar docente via integração");
			di.getError().getErrors().add(new IntegracaoColetaErrorMessage(e.getMessage()));
			throw di;
		} catch (NegocioException e) {
			log.error("Dados de entrada: {}", dto);
			log.error(e.toString(), e);
			DadosInvalidosIntegracaoException di = new DadosInvalidosIntegracaoException("Erro na validação dos dados de docente");
			for (String msg : e.getListaMensagens().getMensagens())
				di.getError().getErrors().add(new IntegracaoColetaErrorMessage(msg, "FIELD"));
			
			throw di;
		};
		
		DocenteRelacionamentoCategoria ultimaCategoria = docente.getCategorias().get(0);
		return new DocenteIntegracaoResponseDto(String.valueOf(docente.getId()), String.valueOf(docente.getProgramaInstituicaoEnsino().getId()), String.valueOf(ultimaCategoria.getId()), String.valueOf(docente.getAssociacaoIesDocenteAtual().getId()));
	}
	
	protected DocenteIntegracaoResponseDto updateInternal(String id, DocenteIntegracaoDto dto) throws Exception {
		
		ListaMensagens errors = new ListaMensagens();
		ValidatorUtil.validateRequired(id, "Identificador do docente", errors);
		if (!errors.isEmpty()) {
			NegocioException ne = new NegocioException("Erro na validação dos dados de entrada");
			ne.setListaMensagens(new ListaMensagemNegocio(errors));
		}
		
		Docente docenteBase = docenteDao.findByPrimaryKey(Docente.class, Long.valueOf(id));
		if (docenteBase == null) {
			throw new NaoEncontradaIntegracaoException("O docente informado não foi encontrado na Plataforma Sucupira");
		}
		
		validaDto(dto);
		dto.setId(String.valueOf(docenteBase.getId()));
		
		PessoaFisica pessoa = getPessoaFisica(dto);
		CorreioEletronico correioEletronico = null;//getCorreioEletronico(dto);
		TituloPessoaFisica titulacao = null;
		List<NomeAbnt> abreviaturas = getAbreviaturas(dto, pessoa);
		
		if (pessoa != null) {
			IdentificadorRegistrado cpf = getCpf(dto);
			pessoa.setIdentificadorRegistrado(cpf);
			pessoa.setCorreioEletronico(correioEletronico);
			pessoa.setNomesAbreviados(abreviaturas);
		}
		
		IdentificadorRegistrado orcid = getOrcid(dto);
		
		List<DocenteRelacionamentoCategoria> vinculos = getDocenteRelacionamentoCategoria(dto);
		
		ProgramaInstituicaoEnsino programaIes = getProgramaIes(dto);
		validaAcessoProgramaIes(programaIes);
		
		RelacionamentoPessoa relacionamento = getRelacionamento(dto, programaIes);
		
		VinculoEmprego vinculoEmprego = getVinculoEmprego(dto, relacionamento, programaIes);
		
		DocenteIes docenteIes = getDocenteIes(dto);
		
		Docente docente = new Docente(docenteBase.getId());
		docente.setPessoa(pessoa);
		docente.setCategorias(vinculos);
		
		if (ValidatorUtil.isNotEmpty(relacionamento)) {
			docente.getRelacionamentoPessoa().setId(relacionamento.getId());
		}
		
		boolean realizarTranferencia = false;
		if (ValidatorUtil.isNotEmpty(docenteIes)) {
			docente.setAssociacaoIesDocenteAtual(docenteIes);
			
			if (ValidatorUtil.isNotEmpty(programaIes) && !docenteIes.getProgramaInstituicaoEnsino().equals(programaIes)) {
				realizarTranferencia = true;
			}
		}
		
		try {
			processadorDocente.alteraDocente(titulacao, programaIes, correioEletronico, docente, pessoa, titulacao, vinculoEmprego, vinculos, abreviaturas, null, orcid);
		} catch (DAOException e) {
			log.error(e.toString(), e);
			DadosInvalidosIntegracaoException di = new DadosInvalidosIntegracaoException("Erro ao alterar docente via integração");
			di.getError().getErrors().add(new IntegracaoColetaErrorMessage(e.getMessage()));
			throw di;
		} catch (NegocioException e) {
			DadosInvalidosIntegracaoException di = new DadosInvalidosIntegracaoException("Erro na validação dos dados de docente");
			for (String msg : e.getListaMensagens().getMensagens())
				di.getError().getErrors().add(new IntegracaoColetaErrorMessage(msg, "FIELD"));
			
			throw di;
		};
		
		DocenteRelacionamentoCategoria ultimaCategoria = docente.getCategorias().get(0);
		return new DocenteIntegracaoResponseDto(String.valueOf(docente.getId()), String.valueOf(docente.getProgramaInstituicaoEnsino().getId()), String.valueOf(ultimaCategoria.getId()), String.valueOf(docente.getAssociacaoIesDocenteAtual().getId()));
	}
	
	protected void deleteInternal(String id) throws Exception {
		
		ListaMensagens errors = new ListaMensagens();
		ValidatorUtil.validateRequired(id, "Identificador do docente", errors);
		if (!errors.isEmpty()) {
			NegocioException ne = new NegocioException("Erro na validação dos dados de entrada");
			ne.setListaMensagens(new ListaMensagemNegocio(errors));
		}
		
		Docente docenteBase = docenteDao.findByPrimaryKey(Docente.class, Long.valueOf(id));
		if (docenteBase == null) {
			throw new NaoEncontradaIntegracaoException("O docente informado não foi encontrado na Plataforma Sucupira");
		}
		
		validaAcessoProgramaIes(docenteBase.getProgramaInstituicaoEnsino());
		
		try {
			processadorDocente.removerDocente(docenteBase);
		} catch (DAOException e) {
			log.error(e.toString(), e);
			DadosInvalidosIntegracaoException di = new DadosInvalidosIntegracaoException("Erro ao remover docente via integração");
			di.getError().getErrors().add(new IntegracaoColetaErrorMessage(e.getMessage()));
			throw di;
		} catch (NegocioException e) {
			DadosInvalidosIntegracaoException di = new DadosInvalidosIntegracaoException("Erro na validação dos dados de docente");
			for (String msg : e.getListaMensagens().getMensagens())
				di.getError().getErrors().add(new IntegracaoColetaErrorMessage(msg, "FIELD"));
			
			throw di;
		};
	}
	
	private void validaDto(DocenteIntegracaoDto dto) throws Exception {
		if (dto == null)
			throw new NegocioException("Dados do docente não informados");
		
		ListaMensagens errors = new ListaMensagens();
		ValidatorUtil.validateRequired(dto.getPessoaId(), "Identificador da pessoa", errors);
		ValidatorUtil.validateNumeroInteiro(dto.getPessoaId(), "Identificador da pessoa", errors);
		ValidatorUtil.validateRequired(dto.getProgramaId(), "Programa de pós-graduação", errors);
		ValidatorUtil.validateNumeroInteiro(dto.getProgramaId(), "Programa de pós-graduação", errors);
		ValidatorUtil.validateRequired(dto.getInstituicaoEnsinoId(), "Instituição de ensino", errors);
		ValidatorUtil.validateNumeroInteiro(dto.getInstituicaoEnsinoId(), "Instituição de ensino", errors);
		
		ValidatorUtil.validateRequired(dto.getTipoVinculoDocenteId(), "Tipo de vínculo docente", errors);
		ValidatorUtil.validateNumeroInteiro(dto.getTipoVinculoDocenteId(), "Tipo de vínculo docente", errors);
		
		ValidatorUtil.validateRequired(dto.getDataInicioVinculo(), "Data de início do vínculo docente", errors);
		ValidatorUtil.validateFormatoData(dto.getDataInicioVinculo(), "Data de início do vínculo docente", errors);
		
		if (dto.getDataFimVinculo() != null) {
			ValidatorUtil.validateRequired(dto.getDataFimVinculo(), "Data de término do vínculo docente", errors);
			ValidatorUtil.validateFormatoData(dto.getDataFimVinculo(), "Data de término do vínculo docente", errors);
		}
		
		ValidatorUtil.validateRequired(dto.getVinculoDocenteIes(), "Vínculo docente com a instituição de ensino", errors);			
		if (dto.getVinculoDocenteIes() != null) {
			ValidatorUtil.validateRequired(dto.getVinculoDocenteIes().getCargaHoraria(), "Carga horária do docente na instituição de ensino", errors);
			ValidatorUtil.validateNumeroInteiro(dto.getVinculoDocenteIes().getCargaHoraria(), "Carga horária do docente na instituição de ensino", errors);
		}
		
		if (!errors.isEmpty()) {
			DadosInvalidosIntegracaoException di = new DadosInvalidosIntegracaoException("Erro na validação dos dados de entrada");
			for (String msg : errors.toListString())
				di.getError().getErrors().add(new IntegracaoColetaErrorMessage(msg, "FIELD"));
			throw di;
		}
	}
	
	private List<DocenteRelacionamentoCategoria> getDocenteRelacionamentoCategoria(DocenteIntegracaoDto dto) throws Exception {
		
		List<DocenteRelacionamentoCategoria> categorias = new ArrayList<>();
		SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
		Date inicio = null;
		Date fim = null;
		try {
			if (dto.getDataInicioVinculo() != null)
				inicio = sdf.parse(dto.getDataInicioVinculo());
		} catch (ParseException e) {
			DadosInvalidosIntegracaoException di = new DadosInvalidosIntegracaoException("Erro na validação dos dados de entrada");
			di.getError().getErrors().add(new IntegracaoColetaErrorMessage("Data de início do vínculo docente: Formato de data inválido", "FIELD"));
			throw di;
		}
		
		try {
			if (dto.getDataFimVinculo() != null)
				fim = sdf.parse(dto.getDataFimVinculo());
		} catch (ParseException e) {
			DadosInvalidosIntegracaoException di = new DadosInvalidosIntegracaoException("Erro na validação dos dados de entrada");
			di.getError().getErrors().add(new IntegracaoColetaErrorMessage("Data de término do vínculo docente: Formato de data inválido", "FIELD"));
			throw di;
		}
		
		DocenteRelacionamentoCategoria vinculoDocente = new DocenteRelacionamentoCategoria();
		vinculoDocente.setCargaHorariaSemanal(Integer.valueOf(dto.getVinculoDocenteIes().getCargaHoraria()));
		vinculoDocente.setDtInicio(inicio);
		vinculoDocente.setDtFim(fim);
		vinculoDocente.setCategoriaDocente(new CategoriaDocente(Long.valueOf(dto.getTipoVinculoDocenteId())));
		
		if (ValidatorUtil.isNotEmpty(dto.getId())) {
			
			categorias = docenteRelacionamentoCategoriaDao.findByDocenteAno(Long.valueOf(dto.getId()), 0, true);
			DocenteRelacionamentoCategoria ultimaCategoria = docenteRelacionamentoCategoriaDao.findUltimoByDocente(Long.valueOf(dto.getId()));
			
			if (ValidatorUtil.isNotEmpty(ultimaCategoria)) {
				
				docenteRelacionamentoCategoriaDao.detach(ultimaCategoria);
				
				boolean isCategoriaIgual = ultimaCategoria.getCategoriaDocente().equals(vinculoDocente.getCategoriaDocente());
				
				if (isCategoriaIgual) {
					
					boolean isDataInicioIgual = ValidatorUtil.isNotEmpty(vinculoDocente.getDtInicio()) && ultimaCategoria.getDtInicio().equals(vinculoDocente.getDtInicio());
					
					boolean isDataFimIgual = (ValidatorUtil.isEmpty(ultimaCategoria.getDtFim()) && ValidatorUtil.isEmpty(vinculoDocente.getDtFim())) 
							|| ( ValidatorUtil.isNotEmpty(ultimaCategoria.getDtFim()) 
									&& ValidatorUtil.isNotEmpty(vinculoDocente.getDtFim()) 
									&& ultimaCategoria.getDtFim().equals(vinculoDocente.getDtFim()));
					
					int index = categorias.indexOf(ultimaCategoria);
					if (isDataInicioIgual) {
						if (isDataFimIgual) {
							categorias.get(index).setCargaHorariaSemanal(vinculoDocente.getCargaHorariaSemanal());
							return categorias;
						}
						
						if (ValidatorUtil.isEmpty(ultimaCategoria.getDtFim()) && ValidatorUtil.isNotEmpty(vinculoDocente.getDtFim())) {
							categorias.get(index).setCargaHorariaSemanal(vinculoDocente.getCargaHorariaSemanal());
							categorias.get(index).setDtFim(vinculoDocente.getDtFim());
							return categorias;
						}
					} else if (ValidatorUtil.isEmpty(ultimaCategoria.getDtFim())) {
						categorias.get(index).setCargaHorariaSemanal(vinculoDocente.getCargaHorariaSemanal());
						categorias.get(index).setDtInicio(vinculoDocente.getDtInicio());
						categorias.get(index).setDtFim(vinculoDocente.getDtFim());
						return categorias;
					}

				}						
				
			}		
		}
		
		categorias.add(vinculoDocente);
		
		return categorias;
	}
	
	private ProgramaInstituicaoEnsino getProgramaIes(DocenteIntegracaoDto dto) throws Exception {
		ProgramaInstituicaoEnsino programaIes = programaInstituicaoEnsinoDao.findAtivoByProgramaInstituicaoEnsino(Long.valueOf(dto.getInstituicaoEnsinoId()), Long.valueOf(dto.getProgramaId()));
		if (programaIes == null)
			return new ProgramaInstituicaoEnsino();
		
		return programaIes;
	}

	private List<NomeAbnt> getAbreviaturas(DocenteIntegracaoDto dto, PessoaFisica pessoaFisica) {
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

	private TituloPessoaFisica getTitulacao(DocenteIntegracaoDto dto) {
		TituloPessoaFisica titulacao = tituloPessoaFisicaDao.findTituloMaisRecenteSucupiraByPessoa(Long.valueOf(dto.getPessoaId()));
		return titulacao;
	}

	private PessoaFisica getPessoaFisica(DocenteIntegracaoDto dto) {
		PessoaFisica pessoa = pessoaFisicaDao.findByPrimaryKey(PessoaFisica.class, Long.valueOf(dto.getPessoaId()));
		return pessoa;
	}

	private IdentificadorRegistrado getCpf(DocenteIntegracaoDto dto) {
		IdentificadorRegistrado cpf = identificadorRegistradoDao.findByPessoaTipoIdentificador(Long.valueOf(dto.getPessoaId()), TipoIdentificadorRegistrado.CPF);
		return cpf;
	}

	private IdentificadorRegistrado getOrcid(DocenteIntegracaoDto dto) {
		IdentificadorRegistrado orcid = identificadorRegistradoDao.findByPessoaTipoIdentificador(Long.valueOf(dto.getPessoaId()), TipoIdentificadorRegistrado.ORCID);
		return orcid;
	}
	
	private CorreioEletronico getCorreioEletronico(DocenteIntegracaoDto dto) {
		return correioEletronicoDao.findGeralProjetado(Long.valueOf(dto.getPessoaId()), 0, Boolean.TRUE, null);
	}
	
	private VinculoEmprego getVinculoEmprego(DocenteIntegracaoDto dto, RelacionamentoPessoa rel, ProgramaInstituicaoEnsino programaIes) throws Exception {
		
		VinculoEmprego vinculoEmprego = new VinculoEmprego();
		vinculoEmprego.setCargaHorariaSemanal(String.valueOf(dto.getVinculoDocenteIes().getCargaHoraria()));
		
		SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
		Date inicio = null;
		Date fim = null;
		try {
			if (ValidatorUtil.isNotEmpty(dto.getVinculoDocenteIes().getDataInicio()))
				inicio = sdf.parse(dto.getVinculoDocenteIes().getDataInicio());
		} catch (ParseException e) {
			DadosInvalidosIntegracaoException di = new DadosInvalidosIntegracaoException("Erro na validação dos dados de entrada");
			di.getError().getErrors().add(new IntegracaoColetaErrorMessage("Data de início do vínculo docente com a instituição de ensino: Formato de data inválido", "FIELD"));
			throw di;
		}
		
		try {
			if (ValidatorUtil.isNotEmpty(dto.getVinculoDocenteIes().getDataFim()))
				fim = sdf.parse(dto.getVinculoDocenteIes().getDataFim());
		} catch (ParseException e) {
			DadosInvalidosIntegracaoException di = new DadosInvalidosIntegracaoException("Erro na validação dos dados de entrada");
			di.getError().getErrors().add(new IntegracaoColetaErrorMessage("Data de término do vínculo docente com a instituição de ensino: Formato de data inválido", "FIELD"));
			throw di;
		}

		if (ValidatorUtil.isNotEmpty(dto.getVinculoDocenteIes().getTipoVinculoDocenteIesId()))
			vinculoEmprego.setTipoRegimeTrabalho(dto.getVinculoDocenteIes().getTipoVinculoDocenteIesId().charAt(0));
		
		vinculoEmprego.setDataInicio(inicio);
		vinculoEmprego.setDataFim(fim);
		
		if (ValidatorUtil.isNotEmpty(rel) && ValidatorUtil.isNotEmpty(programaIes)) {
			
			VinculoEmprego vinculoEmpregoBase = vinculoEmpregoDao.findByRelPessoaPrograma(rel.getId(), programaIes.getPrograma().getId());
			if (ValidatorUtil.isNotEmpty(vinculoEmpregoBase)) {
				
				vinculoEmpregoBase.setCargaHorariaSemanal(vinculoEmprego.getCargaHorariaSemanal());
				vinculoEmpregoBase.setDataInicio(vinculoEmprego.getDataInicio());
				vinculoEmpregoBase.setDataInicio(vinculoEmprego.getDataFim());
				vinculoEmpregoBase.setTipoRegimeTrabalho(vinculoEmprego.getTipoRegimeTrabalho());
				
				return vinculoEmpregoBase;
			}
		}
		return vinculoEmprego;
	}
	
	private RelacionamentoPessoa getRelacionamento(DocenteIntegracaoDto dto, ProgramaInstituicaoEnsino programaIes) {
		RelacionamentoPessoa rel = relacionamentoPessoaDao.findRelacionamentoPessoaBySubPapelSuperPapel(
				Long.valueOf(dto.getPessoaId()), TipoPapelPessoa.TIPO_PAPEL_DOCENTE, 
				programaIes.getInstituicaoEnsino().getId(), TipoPapelPessoa.TIPO_PAPEL_IES, 
				TipoRelacionamentoPessoa.TIPO_DOCENCIA);
	
		return rel;
	}
	
	private DocenteIes getDocenteIes(DocenteIntegracaoDto dto) {
		return docenteDao.findAtualByDocente(Long.valueOf(dto.getId()));
	}
}
