package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CollectionUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaConhecimentoDao;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.Idioma;
import br.gov.capes.corporativo.dominio.ModalidadeEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.Telefone;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoProgramaCurso;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaIdiomaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaTipoRegimeLetivoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.gestaoppg.dominio.ClientelaDetalhePeriodo;
import br.gov.capes.sucupira.gestaoppg.dominio.ClientelaPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaTipoRegimeLetivo;
import br.gov.capes.sucupira.gestaoppg.helper.SolicitacaoCoordenadorHelper;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dao.MigracaoProgramaDao;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.MigracaoPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddContexto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddCurso;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaIes;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.AreaConcentracaoProgramaColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.ProgramaColetaDao;

/**
 * Handler responsável por extrair as informações do programa para enviar o coleta
 * 
 * @author Jusabe Samuel
 *
 */
public class ExecutorColetaDadosPrograma extends AbstractExecutorColetaDados{

	@Inject
	private ProgramaColetaDao programaDao;
	
	@Inject
	private ProgramaTipoRegimeLetivoDao programaTipoRegimeLetivoDao;

	@Inject
	private CorreioEletronicoDao emailDao;
	
	@Inject
	private AreaConhecimentoDao areaDao;
	
	@Inject
	private ProgramaIdiomaDao programaIdiomaDao;
	
	@Inject
	private AreaConcentracaoProgramaColetaDao areaConcentracaoProgramaColetaDao;
	
	@Inject
	private MigracaoProgramaDao migracaoProgramaDao;
	
	@Inject
	private SolicitacaoCoordenadorHelper helper;
	
	@Override
	public void executarColetaDados() {
		
		String nomeIngles = programaIdiomaDao.findNomeByProgramaIdioma(getIdPrograma(), Idioma.IDIOMA_INGLES);
		AreaConhecimento grandeArea = areaDao.getInformacoesGrandeArea(parametros.getPrograma().getAreaConhecimento().getCodigo());
		ProgramaTipoRegimeLetivo programaTipoRegimeLetivo = programaTipoRegimeLetivoDao.findByProgramaAno(getIdPrograma(), getAnoBaseCalendario());
		
		MigracaoPrograma migracaoParam = setMigracaoPrograma();
		
		AddPrograma addPrograma = coletarPrograma(parametros.getPrograma(), programaTipoRegimeLetivo, parametros.getClientelaPrograma(), nomeIngles, grandeArea,migracaoParam);
		
		coletarProgramaInstituicaoEnsino(addPrograma);
		
		HashSet<AreaConcentracaoPrograma> areasPrograma = areaConcentracaoProgramaColetaDao.findAreasConcentracaoByPrograma(getIdPrograma(), getAnoBaseCalendario(), true);
		Map<AreaConcentracaoPrograma, AddContexto> mapaAreaConcentracaoAddContexto = coletaAreaConcentracao(addPrograma, areasPrograma);

		addPrograma.setAddContextos(CollectionUtil.toList(mapaAreaConcentracaoAddContexto.values()));
		
		List<Curso> cursos = programaDao.findCursosByPrograma(getIdPrograma(), getAnoBaseCalendario());

		List<AddCurso> listaAddCurso = coletaCursos(addPrograma, cursos, mapaAreaConcentracaoAddContexto);
		addPrograma.setAddCursos(listaAddCurso);
		
		getDadosEnvioColeta().setAddPrograma(addPrograma);

	}

	private MigracaoPrograma setMigracaoPrograma() {
		List<MigracaoPrograma> migracao;
		
		migracao = migracaoProgramaDao.findGeral(0, parametros.getPrograma().getId(), 0, 0, 0, null, 0l, 0l, null);
		if(ValidatorUtil.isEmpty(migracao)) {
			migracao = migracaoProgramaDao.findGeral(0, 0, 0, 0, parametros.getPrograma().getId(), null, 0l, 0l, null);
			
		}
		MigracaoPrograma migracaoParam = new  MigracaoPrograma();
		if(ValidatorUtil.isNotEmpty(migracao)) {
			migracaoParam = migracao.get(0);
		}
		return migracaoParam;
	}
	
	
	/**
	 * Coleta os dados do programa para a entidade {@link AddPrograma}
	 * @param programa
	 * @param nomeIngles
	 * @param grandeArea
	 * @return
	 */
	public AddPrograma coletarPrograma(Programa programa, ProgramaTipoRegimeLetivo programaTipoRegimeLetivo, ClientelaPrograma clientelaPrograma, String nomeIngles, AreaConhecimento grandeArea, MigracaoPrograma migracaoPrograma) {
		
		Programa ppg = new Programa();
		if(helper != null)
			ppg = helper.setSituacoesProgramaAnoBase(programa, getAnoBaseCalendario());
		
		boolean isAreaConhecimentoAlterada = false;
		boolean isModalidadeAlterada = ValidatorUtil.isNotEmpty(ppg.getModalidade()) && ppg.getModalidade().getId() != programa.getModalidade().getId() ;
		boolean isNomeAlterado = ValidatorUtil.isNotEmpty(ppg.getNome()) && ppg.getNome() != programa.getNome();
		boolean isSituacaoAlterada = ValidatorUtil.isNotEmpty(ppg.getSituacaoPrograma()) && ppg.getSituacaoPrograma().getId() != programa.getSituacaoPrograma().getId();
		
		if(ValidatorUtil.isNotEmpty(ppg.getAreaConhecimento()) 
				&& ppg.getAreaConhecimento().getId() != programa.getAreaConhecimento().getId()) {
			isAreaConhecimentoAlterada = true;
			grandeArea = areaDao.getInformacoesGrandeArea(ppg.getAreaConhecimento().getCodigo());
		}
		
		AddPrograma addPrograma = new AddPrograma();
		addPrograma.setCalendario(new CalendarioEvento(clientelaPrograma.getCalendario().getId()));
		addPrograma.setClientelaDetalhePeriodo(new ClientelaDetalhePeriodo());
		addPrograma.getClientelaDetalhePeriodo().setId(clientelaPrograma.getClientela().getId());
		addPrograma.setClientelaPrograma(new ClientelaPrograma());
		addPrograma.getClientelaPrograma().setId(clientelaPrograma.getId());
		addPrograma.setIdPrograma(programa.getId());
		addPrograma.setDataFoto(new Date());
		addPrograma.setCodigoPrograma(programa.getCodigo());
		addPrograma.setNomePrograma(isNomeAlterado? ppg.getNome() : programa.getNome());
		addPrograma.setNomeProgramaIngles(nomeIngles);
		addPrograma.setIdModalidade(isModalidadeAlterada ? ppg.getModalidade().getId() : programa.getModalidade().getId());
		addPrograma.setNomeModalidade(isModalidadeAlterada ? ppg.getModalidade().getNome() : programa.getModalidade().getNome());
		addPrograma.setObservacaoPrograma(programa.getObservacoes());
		addPrograma.setNomeTipoRegimeLetivo(programaTipoRegimeLetivo.getTipoRegimeLetivo().getDenominacao().trim());
		
		addPrograma.setIdAreaBasica(isAreaConhecimentoAlterada ? ppg.getAreaConhecimento().getId() : programa.getAreaConhecimento().getId());
		addPrograma.setCodigoAreaBasica(isAreaConhecimentoAlterada ? ppg.getAreaConhecimento().getCodigo() : programa.getAreaConhecimento().getCodigo());
		addPrograma.setNomeAreaBasica(isAreaConhecimentoAlterada ? ppg.getAreaConhecimento().getNome() : programa.getAreaConhecimento().getNome());	
		
		addPrograma.setIdGrandeAreaConhecimento(grandeArea.getId());
		addPrograma.setCodigoGrandeAreaConhecimento(grandeArea.getCodigo());
		addPrograma.setNomeGrandeAreaConhecimento(grandeArea.getNome());
		
		addPrograma.setIdAreaAvaliacao(isAreaConhecimentoAlterada ? ppg.getAreaConhecimento().getAreaAvaliacao().getId() : programa.getAreaConhecimento().getAreaAvaliacao().getId());
		addPrograma.setNomeAreaAvaliacao(isAreaConhecimentoAlterada ? ppg.getAreaConhecimento().getAreaAvaliacao().getNome() : programa.getAreaConhecimento().getAreaAvaliacao().getNome());
		addPrograma.setSituacaoPrograma(isSituacaoAlterada ? ppg.getSituacaoPrograma().getTipoSituacao().getDenominacao() : programa.getSituacaoPrograma().getTipoSituacao().getDenominacao());
		addPrograma.setDataSituacaoPrograma(isSituacaoAlterada ? ppg.getSituacaoPrograma().getDataAlteracaoSituacao() : programa.getSituacaoPrograma().getDataAlteracaoSituacao());
		
		addPrograma.setProgramaFormacao(programa.isProgramaFormacao());
		
		addPrograma.setIdModalidadeEnsino(programa.getModalidadeEnsino().getId());

		programa.getModalidadeEnsino();		 
		addPrograma.setNomeModalidadeEnsino(ModalidadeEnsino.getDescricaoModalidade(programa.getModalidadeEnsino().getId()));		
		
		Long tipoMigracao 	= null;
		Long idMigracao 	= null;
		Date dataMigracao 	= null;
		
		if(ValidatorUtil.isNotEmpty(migracaoPrograma)) {
			tipoMigracao 	= (long) migracaoPrograma.getTipo().getId();
			idMigracao 		= migracaoPrograma.getId();
			dataMigracao 	= migracaoPrograma.getDataMigracao();
		}
		addPrograma.setIdMigracaoPrograma(idMigracao);
		addPrograma.setTipoMigracao(tipoMigracao);
		addPrograma.setDhMigracao(dataMigracao);
		
		return addPrograma;
	}

	/**
	 * Método responsável pelos vínculos referentes aos programas da Instituição de Ensino
	 * 
	 * @param info
	 * @param programasIes
	 * @throws DAOException
	 */
	private void coletarProgramaInstituicaoEnsino(AddPrograma addPrograma){
		
		List<ProgramaInstituicaoEnsino> programasIes = programaDao.findProgramaIesByPrograma(getAnoBaseCalendario(), getIdPrograma(), 0);
		
		Collection<Long> idsProgramasIes = CollectionUtil.getIds(programasIes);
		
		Map<ProgramaInstituicaoEnsino, CoordenadorPrograma> mapaCoordenador = programaDao.findCoordenadorByProgramaIes(idsProgramasIes);
		Map<Long, Telefone> telefonePrincipalProgramaIes = programaDao.findTelefonesPrincipaisByProgramaIes(idsProgramasIes);
		Map<Long, Telefone> faxPrincipalProgramaIes = programaDao.findFaxPrincipaisByProgramaIes(idsProgramasIes);
		
		List<Long> idsIes = SucupiraUtil.getIdsObjetos(programasIes, "instituicaoEnsino.id");
		Map<Long, PessoaFisica> proReitores = programaDao.findProReitoresByIes(idsIes);

		Map<Long, String> mapaPessoaEmail = new HashMap<>();
		
		if(!proReitores.isEmpty()){
			List<Long> idsPessoaProReitor = SucupiraUtil.getIdsObjetos(proReitores.values());
			mapaPessoaEmail = emailDao.emailPrincipalContato(idsPessoaProReitor, TipoFinalidadeEndereco.CONTATO);
		}
		
		addPrograma.setAddProgramaInstituicoes(new ArrayList<AddProgramaIes>());
		
		for(ProgramaInstituicaoEnsino programaIes : programasIes){
			
			Telefone telefone = telefonePrincipalProgramaIes.get(programaIes.getId());
			Telefone fax = faxPrincipalProgramaIes.get(programaIes.getId());
			CoordenadorPrograma coordenador = mapaCoordenador.get(programaIes);
			
			PessoaFisica proReitor = proReitores.get(programaIes.getInstituicaoEnsino().getId());
			if(proReitor != null){
				proReitor.setEmail(mapaPessoaEmail.get(proReitor.getId()));
			}
			
			AddProgramaIes addProgramaIes = coletaProgramaIes(addPrograma, proReitor, telefone, fax, programaIes, coordenador);
			
			if(addProgramaIes.getProgramaIesPrincipal()){
				addPrograma.setAddProgramaIesPrincipal(addProgramaIes);
			}
			
			addPrograma.getAddProgramaInstituicoes().add(addProgramaIes);

		}
		
	}

	/**
	 * Coleta os dados do programaIES
	 * @param addPrograma
	 * @param proReitor
	 * @param telefone
	 * @param fax
	 * @param pIes
	 * @param coordenadorPrograma
	 * @return
	 */
	public AddProgramaIes coletaProgramaIes(AddPrograma addPrograma, PessoaFisica proReitor, Telefone telefone, Telefone fax, ProgramaInstituicaoEnsino pIes, CoordenadorPrograma coordenadorPrograma) {
		AddProgramaIes addProgramaIes = new AddProgramaIes();
		addProgramaIes.setAddPrograma(addPrograma);
		addProgramaIes.setIdProgramaIes(pIes.getId());
		addProgramaIes.setIdPrograma(pIes.getPrograma().getId());
		addProgramaIes.setDataInicioVigencia(pIes.getPeriodoAtual().getDataInclusao());
		addProgramaIes.setDataFimVigencia(pIes.getPeriodoAtual().getDataExclusao());
		
		addProgramaIes.setIdIes(pIes.getInstituicaoEnsino().getId());
		addProgramaIes.setNomeIes(pIes.getInstituicaoEnsino().getNmPessoa());
		addProgramaIes.setCodigoIes(pIes.getInstituicaoEnsino().getCdInstituicaoCapes());
		addProgramaIes.setSiglaIes(pIes.getInstituicaoEnsino().getSgInstituicaoEnsino());
		addProgramaIes.setProgramaIesPrincipal(pIes.getPrincipal());
		
		if(isNotEmpty(telefone)){
			addProgramaIes.setDddTelefoneProgramaIes(telefone.getCdArea());
			addProgramaIes.setTelefoneProgramaIes(telefone.getNrTelefone());
			addProgramaIes.setRamalProgramaIes(telefone.getDsRamal());
		}
		
		if(isNotEmpty(fax)){
			addProgramaIes.setDddFaxProgramaIes(fax.getCdArea());
			addProgramaIes.setFaxProgramaIes(fax.getNrTelefone());
		}
		
		if(isNotEmpty(pIes.getEnderecoURL()))
			addProgramaIes.setUrlProgramaIes(pIes.getEnderecoURL().getDsUrl());
		
		if(isNotEmpty(pIes.getCorreioEletronico())){
			addProgramaIes.setEmailProgramaIes(pIes.getCorreioEletronico().getDsCorreioEletronico());
		}
		
		if(pIes.getEnderecoFisico() != null){
			addProgramaIes.setLogradouroProgramaIes(pIes.getEnderecoFisico().getDsLogradouro());
			addProgramaIes.setNumeroEnderecoProgramaIes(pIes.getEnderecoFisico().getDsNumeroEndereco());
			addProgramaIes.setBairroProgramaIes(pIes.getEnderecoFisico().getNmBairro());
			addProgramaIes.setComplementoProgramaIes(pIes.getEnderecoFisico().getDsComplemento());
			addProgramaIes.setCepProgramaIes(pIes.getEnderecoFisico().getNrCep());
			
			if(pIes.getEnderecoFisico().getMunicipio() != null){
				addProgramaIes.setMunicipioProgramaIes(pIes.getEnderecoFisico().getMunicipio().getNmMunicipio());
				addProgramaIes.setCodigoIbgeProgramaIes(pIes.getEnderecoFisico().getMunicipio().getCdMunicipioIbge());
				addProgramaIes.setIdRegiao(pIes.getEnderecoFisico().getMunicipio().getUf().getRegiao().getId());
				addProgramaIes.setNomeRegiao(pIes.getEnderecoFisico().getMunicipio().getUf().getRegiao().getNmRegiao().trim());
				addProgramaIes.setIdUf(pIes.getEnderecoFisico().getMunicipio().getUf().getId());
				addProgramaIes.setNomeUf(pIes.getEnderecoFisico().getMunicipio().getUf().getNmUf().trim());
				addProgramaIes.setUfProgramaIes(pIes.getEnderecoFisico().getMunicipio().getUf().getSgUf().trim());
			}
		}
		
		if(!ValidatorUtil.isEmpty(proReitor)){
			addProgramaIes.setIdPessoaDirigente(proReitor.getId());
			addProgramaIes.setNomeDirigente(proReitor.getNmPessoa());
			addProgramaIes.setIdTipoDocumentoDirigente(proReitor.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId());
			addProgramaIes.setTipoDocumentoDirigente(proReitor.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getDsTipoIdentificador());
			addProgramaIes.setNumeroDocumentoDirigente(proReitor.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado());
			addProgramaIes.setIdTipoDirigente(proReitor.getPapel().getTipoPapel().getId());
			addProgramaIes.setNomeTipoDirigente(proReitor.getPapel().getTipoPapel().getDescricao());
			addProgramaIes.setEmailDirigente(proReitor.getEmail());
		}
		
		if(coordenadorPrograma != null){
			IdentificadorRegistrado identificador = coordenadorPrograma.getRelacionamento().getPessoaFisica().getIdentificadorRegistrado();
			addProgramaIes.setIdPessoaCoordenador(coordenadorPrograma.getRelacionamento().getSubPapel().getPessoa().getId());
			addProgramaIes.setTipoIdentificadorCoordenador(identificador.getTipoIdentificadorRegistrado().getId());
			addProgramaIes.setNomeTipoIdentificadorCoordenador(identificador.getTipoIdentificadorRegistrado().getDsTipoIdentificador());
			addProgramaIes.setNumeroDocumentoCoordenador(identificador.getNumeroIdentificadorRegistrado());
			addProgramaIes.setNomeCoordenador(coordenadorPrograma.getRelacionamento().getSubPapel().getPessoa().getNmPessoa());
		}
		
		return addProgramaIes;
	}

	/**
	 * Método responsável pelos vínculos referentes aos Cursos
	 * 
	 * @param info
	 * @throws DAOException
	 */
	private List<AddCurso> coletaCursos(AddPrograma addPrograma, List<Curso> cursos, Map<AreaConcentracaoPrograma, AddContexto> mapaAreaConcentracaoAddContexto){
		List<AddCurso> listaAddCurso = new ArrayList<>();
		if(ValidatorUtil.isNotEmpty(cursos)){
			for(Curso curso : cursos){

				AddCurso addCurso = coletarCurso(curso, addPrograma);
				listaAddCurso.add(addCurso);
				
				List<AddContexto> listaAddContextoCurso = coletarAreaConcentracaoCurso(addCurso, curso.getAreaConcentracaoProgramaCurso(), mapaAreaConcentracaoAddContexto);
				addCurso.setAddContextos(listaAddContextoCurso);
				
			}
		}
		return listaAddCurso;
	}

	/**
	 * Coleta as areas de concentração do curso
	 * @param addCurso
	 * @param areaConcentracaoProgramaCurso
	 * @param mapaAreaConcentracaoAddContexto
	 * @return
	 */
	public List<AddContexto> coletarAreaConcentracaoCurso(AddCurso addCurso, Collection<AreaConcentracaoProgramaCurso> areaConcentracaoProgramaCurso, Map<AreaConcentracaoPrograma, AddContexto> mapaAreaConcentracaoAddContexto) {
		List<AddContexto> listaAddContexto = new ArrayList<>();
		if(ValidatorUtil.isNotEmpty(areaConcentracaoProgramaCurso)){
			for(AreaConcentracaoProgramaCurso areaCurso : areaConcentracaoProgramaCurso){
	
				AddContexto addContextoAreaConcentracao = mapaAreaConcentracaoAddContexto.get(areaCurso.getAreaConcentracaoPrograma());
				if(addContextoAreaConcentracao != null){
					AddContexto addContexto = new AddContexto();
					addContexto.setIdAreaConcentracao(addContextoAreaConcentracao.getIdAreaConcentracao());
					addContexto.setNomeAreaConcentracao(addContextoAreaConcentracao.getNomeAreaConcentracao());
					addContexto.setAddCurso(addCurso);
					addContexto.setAddPrograma(addCurso.getAddPrograma());
					listaAddContexto.add(addContexto);
				}
				
			}
		}
		return listaAddContexto;
	}

	/**
	 * Coleta o curso do programa
	 * @param curso
	 * @param addPrograma
	 * @return
	 */
	public AddCurso coletarCurso(Curso curso, AddPrograma addPrograma) {
		Curso c = new Curso();
		if(helper != null)
			c = helper.setSituacoesCursoAnoBase(curso, addPrograma.getIdPrograma(), getAnoBaseCalendario());
		
		boolean isNomeAlterado = ValidatorUtil.isNotEmpty(c.getNome()) && c.getNome() != curso.getNome();
		boolean isDataInicioAlterada = ValidatorUtil.isNotEmpty(c.getInicioFuncionamento()) && !CalendarUtil.equals(c.getInicioFuncionamento(),  curso.getInicioFuncionamento(), true);
		boolean isModalidadeAlterada = ValidatorUtil.isNotEmpty(c.getModalidade()) && c.getModalidade().getId() != curso.getModalidade().getId();
		
		AddCurso addCurso = new AddCurso();
		addCurso.setAddPrograma(addPrograma);
		addCurso.setIdCurso(curso.getId());
		addCurso.setCreditoDisciplina(curso.getCreditosDisciplinas());
		addCurso.setCreditoTrabalhoConclusao(curso.getCreditosTrabConclusao());
		addCurso.setCreditoOutros(curso.getCreditosOutros());
		addCurso.setCreditoCargaHoraria(curso.getEquivalenciaCreditoCargaHoraria());
		addCurso.setCodigo(curso.getCodigo());
		addCurso.setNome(isNomeAlterado ? c.getNome().trim() : curso.getNome().trim());
		addCurso.setIdModalidade(isModalidadeAlterada ? c.getModalidade().getId() : curso.getModalidade().getId());
		addCurso.setNomeModalidade(isModalidadeAlterada ? c.getModalidade().getNome() : curso.getModalidade().getNome());
		addCurso.setDataPrevistaFuncionamento(isDataInicioAlterada ? c.getInicioFuncionamento() : curso.getInicioFuncionamento());
		addCurso.setDataRecomendacao(curso.getDataRecomendacao());
		addCurso.setSituacaoCurso(curso.getSituacaoCurso().getTipoSituacao().getDenominacao());
		addCurso.setDataSituacaoCurso(curso.getSituacaoCurso().getDataAlteracaoSituacao());
		addCurso.setDataDesativacao(curso.getDataDesativacao());
		addCurso.setIdGrauAcademico(isModalidadeAlterada? c.getGrauAcademico().getId() : curso.getGrauAcademico().getId());
		addCurso.setNmGrauAcademico(isModalidadeAlterada? c.getGrauAcademico().getDenominacao() : curso.getGrauAcademico().getDenominacao());
		addCurso.setTipoCurso(String.valueOf(curso.getTipoCurso()));
		addCurso.setOrigemConceito(curso.getOrigemConceito());
		addCurso.setCsConceito(curso.getCsConceito());
		return addCurso;
	}
	
	/**
	 * Método responsável pelos vínculos referentes a área de concentração
	 * 
	 * @param info
	 * @throws DAOException
	 */
	public Map<AreaConcentracaoPrograma, AddContexto> coletaAreaConcentracao(AddPrograma addPrograma, Set<AreaConcentracaoPrograma> areasPrograma){
		Map<AreaConcentracaoPrograma, AddContexto> mapaIdAreaConcentracaoAddContexto = new HashMap<>();
		if(ValidatorUtil.isNotEmpty(areasPrograma)){
			for(AreaConcentracaoPrograma area : areasPrograma){
				AddContexto addContexto = new AddContexto();
				addContexto.setAddPrograma(addPrograma);
				addContexto.setIdAreaConcentracao(area.getId());
				addContexto.setNomeAreaConcentracao(area.getNome());
				addContexto.setDataInicioArea(area.getDataInclusao());
				addContexto.setDataFimArea(area.getDataExclusao());
				mapaIdAreaConcentracaoAddContexto.put(area, addContexto);
			}
		}
		return mapaIdAreaConcentracaoAddContexto;
	}
	
}
