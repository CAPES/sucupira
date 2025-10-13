package br.gov.capes.sucupira.coletaonline.validador;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.PeriodoUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.PessoaFisicaDao;
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.corporativo.validador.PessoaFisicaValidador;
import br.gov.capes.discentelegado.dominio.DiscenteLegado;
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
import br.gov.capes.sucupira.coletaonline.dao.PosDocDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocVinculoDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoOrientadorDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteAfastamento;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteIes;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacaoCurso;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoOrientador;
import br.gov.capes.sucupira.coletaonline.integracaodiscentelegado.ServicoDiscenteLegado;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.DadosBolsaDTO;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaMinterDinterDao;
import br.gov.capes.sucupira.gestaoppg.dao.SituacaoCursoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ArquivoDto;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.gestaoppg.helper.BolsaServiceHelper;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dao.MigracaoProgramaDao;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.MigracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.helper.MigracaoProgramaHelper;

@Named
public class DiscenteValidador {
	
	@Inject
	private PessoaFisicaValidador validadorPessoa;
	
	@Inject
	private DiscenteDao discenteDao;
	
	@Inject
	private DiscenteSituacaoCursoDao discenteSituacaoDao;
	
	@Inject
	private ProgramaDao programaDao;
	
	@Inject
	private SituacaoCursoDao situacaoCursoDao;
	
	@Inject
	private DiscenteIesDao discenteIesDao;
	
	@Inject
	private CursoDao cursoDao;
	
	@Inject
	private ProgramaInstituicaoEnsinoDao programaInstituicaoEnsinoDao;
	
	@Inject
	private ProgramaMinterDinterDao minterDinterDao;
	
	@Inject
	private TrabalhoConclusaoOrientadorDao trabalhoConclusaoOrientadorDao;
	
	@Inject
	private ParticipanteExternoDao participanteDao;
	
	@Inject
	private PosDocDao posDocDao;
	
	@Inject
	private DocenteDao docenteDao;
	
	@Inject
	private RelacionamentoPessoaDao relacionamentoDao;
	
	@Inject
	private MigracaoProgramaDao daoMigracao;
	
	@Inject
	private DiscenteBolsaDeclaratoriaDao discenteBolsaDeclaratoriaDao;
	
	@Inject
    private PosDocVinculoDao posDocVinculoDao;
	
	@Inject
	private TrabalhoConclusaoDao trabalhoConclusaoDao;
	
	@Inject
	private MembroProjetoDao membroProjetoDao;
	
	@Inject
	private BancaExaminadoraDao bancaExaminadoraDao;
	
	@Inject
	private DocenteTurmaDao docenteTurmaDao;
	
	@Inject
	private AutorProducaoDao daoAutorProducao;
	
	@Inject
	private ServicoDiscenteLegado servicoDiscenteLegado;
	
	@Inject
	private MigracaoProgramaHelper migracaoProgramaHelper;
	
	@Inject
	private BolsaServiceHelper bolsaServiceHelper;
	
	private ParametroHelper parametroHelper;
	
	public DiscenteValidador() {

	}
	
	public DiscenteValidador(PessoaFisicaValidador validadorPessoa,
							DiscenteValidador discenteValidador,
							ProgramaDao programaDao,
							DiscenteDao dao2,
							CursoDao cursoDao2,
							DiscenteBolsaDeclaratoriaDao discenteBolsaDeclaratoriaDao2,
							PosDocVinculoDao posDocVinculoDao2,
							TrabalhoConclusaoOrientadorDao trabalhoConclusaoOrientadorDao2,
							TrabalhoConclusaoDao trabalhoConclusaoDao2,
							ParticipanteExternoDao participanteDao2,
							DocenteDao docenteDao2,
							DocenteTurmaDao docenteTurmaDao2,
							BancaExaminadoraDao bancaExaminadoraDao2,
							MembroProjetoDao membroProjetoDao2,
							ProgramaInstituicaoEnsinoDao programaInstituicaoEnsinoDao,
							ServicoDiscenteLegado servicoDiscenteLegado2,
							BolsaServiceHelper bolsaServiceHelper2,
							AutorProducaoDao daoAutorProducao, 
							MigracaoProgramaDao migracaoDao, 
							MigracaoProgramaHelper migracaoProgramaHelper2,
							SituacaoCursoDao situacaoCursoDao2, 
							PessoaFisicaDao pessoaDao, 
							DiscenteSituacaoCursoDao discenteSituacaoDao2,
							DiscenteIesDao discenteIesDao2,
							ProgramaMinterDinterDao minterDinterDao2,
							ParametroHelper parametroHelper2) {
		super();
		this.validadorPessoa = validadorPessoa;
		this.programaDao = programaDao;
		this.discenteDao = dao2;
		this.cursoDao = cursoDao2;
		this.discenteBolsaDeclaratoriaDao = discenteBolsaDeclaratoriaDao2;
		this.posDocVinculoDao = posDocVinculoDao2;
		this.trabalhoConclusaoOrientadorDao = trabalhoConclusaoOrientadorDao2;
		this.trabalhoConclusaoDao = trabalhoConclusaoDao2;
		this.participanteDao = participanteDao2;
		this.docenteDao = docenteDao2;
		this.docenteTurmaDao = docenteTurmaDao2;
		this.bancaExaminadoraDao = bancaExaminadoraDao2;
		this.membroProjetoDao = membroProjetoDao2;
		this.programaInstituicaoEnsinoDao = programaInstituicaoEnsinoDao;
		this.servicoDiscenteLegado = servicoDiscenteLegado2;
		this.bolsaServiceHelper = bolsaServiceHelper2;
		this.daoAutorProducao = daoAutorProducao;
		this.daoMigracao = migracaoDao;
		this.migracaoProgramaHelper = migracaoProgramaHelper2;
		this.situacaoCursoDao = situacaoCursoDao2;
		this.discenteSituacaoDao = discenteSituacaoDao2;
		this.discenteIesDao = discenteIesDao2;
		this.minterDinterDao = minterDinterDao2;
		this.migracaoProgramaHelper = migracaoProgramaHelper2;
		this.parametroHelper = parametroHelper2;
	}
	
	
	public void validaAlteracao(Discente discente, List<ArquivoDto> anexos, DiscenteSituacaoCurso situacaoCurso,
			List<Orientacao> orientacoes, Date dataSituacao, ProgramaMinterDinter minterDinter, 
			List<Orientacao> orientacoesRemovidas, List<DiscenteAfastamento> afastamentos) throws NegocioException {
		
		validadorPessoa.validaCadastro(discente.getPessoaFisica());

		//validaArquivoGrauInstrucaoArquivo(discente, situacaoCurso, anexos);
		
		//validaOrientacoesGraduacao(discente, orientacoes, dataSituacao);
			
		validaDadosObrigatoriosAlteracao(discente, situacaoCurso, dataSituacao);
		
		validaGrauAcademicoAlteracao(discente);
		
		boolean emAssociacao = programaDao.isProgramaEmAssociacao(discente.getPrograma().getId());
		
		Date dataMatriculaBD = discenteSituacaoDao.findDataMatriculaDiscente(discente.getId());
		
		Date dataMatricula = situacaoCurso.getDiscenteSituacao().isMatriculado() ? dataSituacao : dataMatriculaBD;
		
		validaDiscenteNivel(discente, dataMatricula);
		
		validaSituacaoCurso(discente, dataMatriculaBD, dataSituacao, situacaoCurso.getDiscenteSituacao());
		
		validaDadosAssociacaoIesAlteracao(discente, dataMatricula, emAssociacao);
		
		//validaDadosMinterDinter(minterDinter, discente);
		
		//validaDadosOrientacaoAlteracao(discente, dataMatricula, orientacoes, orientacoesRemovidas);
		
		validaDataMatricula(dataMatricula);
		
		if (!discente.getGrauAcademico().isGraduacao() && situacaoCurso.getDiscenteSituacao().isMatriculado())
			validaDataInicioCurso(discente, dataSituacao, true);
		
		//validaAfastamentos(afastamentos);
		
	}
	
	public void validaCadastro(Discente discente, Date dataMatricula, ProgramaMinterDinter minterDinter, List<Orientacao> orientacoes, List<DiscenteAfastamento> afastamentos) throws NegocioException {
		
		validaDadosObrigatoriosCadastroDiscente(discente, dataMatricula);
		
		validadorPessoa.validaCadastro(discente.getPessoaFisica());
		
		boolean emAssociacao = programaDao.isProgramaEmAssociacao(discente.getPrograma().getId());
		
		validaDadosAssociacaoIesCadastro(discente, dataMatricula, emAssociacao);
		
		DiscenteSituacao dsMatriculado = new DiscenteSituacao(DiscenteSituacao.MATRICULADO);
		dsMatriculado.setCodigoValor('+');
		
		validateCadastroPessoaDiscente(discente, dsMatriculado, dataMatricula, emAssociacao);
		
		validaParticipacaoPrograma(discente, emAssociacao);
		
		//validaDadosMinterDinter(minterDinter, discente);
		
		if (discente.getGrauAcademico().isGraduacao()){
			validaOrientacoesGraduacao(discente, orientacoes, dataMatricula);
		} else {
			validaDataInicioCurso(discente, dataMatricula, false);
			validaDadosGrauCurso(discente);
			//validaDadosOrientacao(discente, dataMatricula, orientacoes);
		}
		
		//validaAfastamentos(afastamentos);
		
		validaDiscenteNivel(discente, dataMatricula);
		
		validaDiscenteTituladoMudancaDeNivelComDefesa(discente);
		
	}
	
	public void validateRemocao(Discente discente) throws DAOException, NegocioException {
		
		String msnErro = "O discente não pôde ser removido";
		
		ListaMensagemNegocio lista = new ListaMensagemNegocio();

		if(servicoDiscenteLegado.isSacFechado(discente))
			lista.addErro(msnErro + ", pois o SAC (Sistema de Acompanhamento de Concessões) encontra-se fechado.");
		
		if(!ValidatorUtil.isEmpty(discente.getAssociacaoIesDiscenteAtual().getIdDiscenteLegado())){
			if(!discenteBolsaDeclaratoriaDao.findBolsasByDiscenteToView(discente.getId()).isEmpty())
				lista.addErro(msnErro+", pois possui bolsa(s) associada(s).");
		}
		
		DiscenteLegado dl = new DiscenteLegado();
		DadosBolsaDTO dadosBolsa = bolsaServiceHelper.populaDadosBolsaPagamentos(dl, discente.getPessoa().getDsIdentificadorRegistrado(), discente.getId());
		
		List<Object> bolsas = new ArrayList<>();
		bolsas.addAll(dadosBolsa.getBolsasSacDTO());
		bolsas.addAll(dadosBolsa.getBolsasSacLegadoDTO());
		bolsas.addAll(dadosBolsa.getBolsasExteriorLegadoDTO());
		bolsas.addAll(dadosBolsa.getBolsasSgbCapesDTO());
		bolsas.addAll(dadosBolsa.getBolsasScbaDTO());
		bolsas.addAll(dadosBolsa.getBolsasDeclaratoriaDTO());
		bolsas.addAll(dadosBolsa.getBolsasSgbFndeDTO());
		bolsas.addAll(dadosBolsa.getBolsasCnpqDTO());
		
		if(!bolsas.isEmpty() && isIdDeDiscenteExistenteNasBolsas(discente, bolsas)){
			lista.addErro(msnErro+", pois possui bolsa(s) associada(s).");
		}
		
		boolean existeOutro = discenteDao.existeOutroDiscente(0, discente.getRelacionamentoPessoa().getId(), discente.getPrograma().getId(), false);
		
		if(!existeOutro && ValidatorUtil.isNotEmpty(daoAutorProducao.findByRelacionamentoPrograma(discente.getRelacionamentoPessoa().getId(), discente.getPrograma().getId())))
			lista.addErro(msnErro+", pois possui referência com alguma produção intelectual no ano atual ou em outros anos.");
		
		if(membroProjetoDao.findQtdParticipacaoByCategoriaPrograma(discente.getId(), 0, 0, 0, 0) > 0)
			lista.addErro(msnErro+", pois possui referência(s) com projeto(s) de pesquisa no ano atual ou em outros anos.");

		if(bancaExaminadoraDao.findQtdParticipacaoByCategoriaPrograma(discente.getId(), 0, 0, 0, 0) > 0)
			lista.addErro(msnErro+", pois possui referência(s) com banca(s) de trabalho de conclusão no ano atual ou em outros anos.");
		
		if(docenteTurmaDao.findQtdParticipacaoByCategoriaPrograma(discente.getId(), 0, 0, 0, 0) > 0)
			lista.addErro(msnErro+", pois possui referência(s) com turma(s) no programa no ano atual ou em outros anos.");
		
		if(trabalhoConclusaoDao.possuiTrabalho(discente.getId()))
			lista.addErro(msnErro+", pois está associado a algum trabalho de conclusão no ano atual ou em outros anos.");
		
		if(!lista.isEmpty())
			throw new NegocioException(lista);
	}
	
	private boolean isIdDeDiscenteExistenteNasBolsas(Discente discente, List<Object> bolsas) {
		for (Object bolsa : bolsas) {
			try {
					String getIdDiscenteString = "getIdDiscente";
					if (bolsa.getClass().getDeclaredMethod(getIdDiscenteString) != null) {
						Method getIdDiscente = bolsa.getClass().getMethod(getIdDiscenteString);
						Long idDiscente = (Long) getIdDiscente.invoke(bolsa);
						if (idDiscente != null && discente.getId() == idDiscente.longValue()) {
							return true;
						}
					}
			} catch (SecurityException e) {
				e.printStackTrace();
				throw new RuntimeException(e);
			} catch (NoSuchMethodException e) {
				// Não faça nada aqui, pois se não houver o getIdDiscente é pq é uma bolsa 
				// que não utiliza o valor 
			} catch (IllegalAccessException e) {
				e.printStackTrace();
				throw new RuntimeException(e);
			} catch (IllegalArgumentException e) {
				e.printStackTrace();
				throw new RuntimeException(e);
			} catch (InvocationTargetException e) {
				e.printStackTrace();
				throw new RuntimeException(e);
			}
		}
		return false;
	}

	private void validaDadosObrigatoriosCadastroDiscente(Discente discente, Date dataMatricula)
			throws NegocioException {
		if(discente == null)
			throw new NegocioException("O discente não foi preenchido.");
		
		if (ValidatorUtil.isEmpty(discente.getPrograma())
				|| ValidatorUtil.isEmpty(discente.getGrauAcademico())
				|| ValidatorUtil.isEmpty(dataMatricula))
			throw new NegocioException("Dados obrigatórios do cadastro não foram preenchidos.");
		
		if(ValidatorUtil.isEmpty(discente.getPessoaFisica()))
			throw new NegocioException("Dados obrigatórios do discente não foram preenchidos.");
	}

	private void validaDadosObrigatoriosAlteracao(Discente discente, DiscenteSituacaoCurso situacaoCurso, Date dataSituacao) throws NegocioException {
		if(discente == null || discente.getId() == 0)
			throw new NegocioException("Dados do discente não informado.");
		
		if(ValidatorUtil.isEmpty(dataSituacao) || ValidatorUtil.isEmpty(situacaoCurso.getDiscenteSituacao()))
			throw new NegocioException("Não é possível alterar a situação do discente.");
	}
	
    private void validaArquivoGrauInstrucaoArquivo(Discente discente, DiscenteSituacaoCurso situacaoAtual, List<ArquivoDto> anexos) throws NegocioException {
    	if (!discente.getGrauAcademico().isGraduacao() && 
    		(situacaoAtual.getDiscenteSituacao().isAbandonado() 
    				|| situacaoAtual.getDiscenteSituacao().isDesligado()) && anexos.size()==0) {
    		throw new NegocioException(MensagensArquitetura.CAMPO_OBRIGATORIO, "Arquivo de justificativa");
        }
    }
    
    private void validaOrientacoesGraduacao(Discente discente, List<Orientacao> orientacoes, Date dataSituacao) throws NegocioException {
		if(discente.getGrauAcademico().isGraduacao()){
			ListaMensagemNegocio erros = new ListaMensagemNegocio();
			if (ValidatorUtil.isNotEmpty(orientacoes))
				erros.addErro("Discente no nível de 'GRADUAÇÃO' não podem possuir orientador.");
			
			if(!ValidatorUtil.validaDate(dataSituacao))
				erros.addErro("Data Matrícula inválida.");
			
			if (discente.getCurso() != null)
				erros.addErro("Discente no nível de 'GRADUAÇÃO' não podem possuir associação com cursos do programa.");	
			
			if(!erros.isEmpty())
				throw new NegocioException(erros);
		}
	}
    
	private void validaGrauAcademicoAlteracao(Discente discente) throws NegocioException {
		Discente discenteBase = discenteDao.findByDiscente(discente.getId());
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		if(ValidatorUtil.isEmpty(discente.getGrauAcademico())) {
			erros.addErro("Não é possível alterar o nível do discente.");
			throw new NegocioException(erros);
		}
		
		if(!discenteBase.getGrauAcademico().equals(discente.getGrauAcademico())) {			
			erros.addErro("Não é possível alterar o nível do discente.");
			throw new NegocioException(erros);
		}
		
		if(!discenteBase.getGrauAcademico().isGraduacao()){
			if(!ValidatorUtil.isNotEmpty(discenteBase.getCurso()) && !ValidatorUtil.isNotEmpty(discente.getCurso())){
				if(discenteBase.getCurso().getId()!=discente.getCurso().getId()) {					
					erros.addErro("Não é possível alterar o nível do discente.");
					throw new NegocioException(erros);
				}
			}
		}
	}
	
	private void validaDiscenteNivel(Discente discente, Date dataMatricula) throws NegocioException{
		
		if(ValidatorUtil.isEmpty(discente.getPessoa()))
			return;
		
		List<Discente> discentes = discenteDao.findByPessoaProgramaGrauAcademico(discente.getPessoa().getId(), discente.getPrograma().getId(), 0);
		
		Discente outroNivel = null;
		
		for(Discente disOutronivel : discentes){
			if(disOutronivel.getGrauAcademico().getId() != discente.getGrauAcademico().getId()){
				outroNivel = disOutronivel;
				break;
			}
		}
		
		boolean possuiMudancaSemDefesa = false;
		boolean possuiTitulacaoOuMudancaComDefesa = false;
		
		if(outroNivel != null)
			possuiMudancaSemDefesa = discenteSituacaoDao.findSituacaoDiscente(outroNivel.getId(), DiscenteSituacao.MUDANCA_SEM_DEFESA);
		List<DiscenteSituacaoCurso> listaDsc = discenteSituacaoDao.findAtualByPessoaGrauPrograma(discente.getPessoa().getId(), false, discente.getGrauAcademico().getId(), discente.getPrograma().getId());

		for(DiscenteSituacaoCurso dsc1 : listaDsc){
			
			if(dsc1.getDiscenteSituacao().getId()== DiscenteSituacao.TITULADO || dsc1.getDiscenteSituacao().getId()== DiscenteSituacao.MUDANCA_COM_DEFESA) {
				possuiTitulacaoOuMudancaComDefesa = true;
			}
		}
		/*
		 * D1 - MESTRADO - NOVO
		 * 
		 * D2 - MESTRADO - ANTIGO 
		 * 	1 - MATRICULADO -> ERRO
		 * 	2 - TITULADO/MNCD -> OK
		 * 	*3 - ABANDONO/DESLIGADO/MNSD -> RECUPERA O REGISTRO E ADICIONA NOVA MATRICULA?
		 */
		for(DiscenteSituacaoCurso dsc : listaDsc){
			if(discente.getId() != dsc.getDiscente().getId()){
								
				if(discente.getId() == 0 && !dsc.isSaida())
					if(!possuiTitulacaoOuMudancaComDefesa)
						throw new NegocioException("Não é possível cadastrar o discente, pois ele já possui associação com o programa na IES \'" + outroNivel.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getNomeSigla() + "\'.");
				
				
				if(discente.getGrauAcademico().isDoutoradoAcademicoOrProfissional() && !dsc.getDiscenteSituacao().isMudancaSemDefesa() && dsc.getData().after(dataMatricula) && !possuiMudancaSemDefesa)
					throw new NegocioException(	"A data da situação deve ser maior que última data registrada para a situação no nível anterior. "+
												"Caso o nível anterior não esteja listado para o ano corrente, " +
												"por favor, verifique em outros anos.");
			}
		}
		
		List<DiscenteSituacaoCurso> discentesMesmoNivel = discenteSituacaoDao.findAtualByPessoaGrauPrograma(discente.getPessoa().getId(), true, discente.getGrauAcademico().getId(), discente.getPrograma().getId());
		for(DiscenteSituacaoCurso dsc : discentesMesmoNivel){
			if(discente.getId() != dsc.getDiscente().getId()){
				if(!dsc.getData().before(discente.getSituacaoAtual().getData()))
					throw new NegocioException(	"A data da situação deve ser maior que última data registrada para a situação no mesmo nível. "+
							"Caso o nível não esteja listado para o ano corrente, por favor, verifique em outros anos.");
			}
		}
		
	}

	private void validaSituacaoCurso(Discente discente, Date dataMatriculaBD, Date dataSituacao, DiscenteSituacao tpSituacao) throws NegocioException {
		// - Não inserir o discente caso o curso esteja em desativação, desativado, ou em projeto.
		Discente d = discenteDao.findByDiscente(discente.getId());
		
		validaAlteracaoDiscenteCursoDesativado(d);
		
		tpSituacao = discenteSituacaoDao.findByPrimaryKey(tpSituacao);
		
		DiscenteSituacaoCurso sitAtual = discenteSituacaoDao.findAtualByDiscente(d.getId());
		boolean permiteMudancaMatricula = getParametroHelper().getParametroBoolean(ParametrosGerais.PERMITE_ALTERAR_MATRICULA_DISCENTE_MN_SEM_DEFESA);
		if(!permiteMudancaMatricula){
			if(d.getGrauAcademico().isMestradoAcademicoOrProfissional()){
				List<DiscenteSituacaoCurso> dscs = discenteSituacaoDao.findByTipoSituacaoDiscente(d.getId(), DiscenteSituacao.MUDANCA_SEM_DEFESA,0L);
				if(!ValidatorUtil.isEmpty(dscs)){
					if(tpSituacao.isMatriculado()){
						if(!sitAtual.getDiscenteSituacao().equals(tpSituacao) && !CalendarUtil.equals(dataSituacao, dataMatriculaBD, true)){
							throw new NegocioException("Não é possível cadastrar uma nova data de matrícula para o(a) discente pois anteriormente ele(a) estava na situação mudança de nível sem defesa.");
						}
						if(sitAtual.getDiscenteSituacao().equals(tpSituacao) && !CalendarUtil.equals(dataSituacao, sitAtual.getData(), true)){
								throw new NegocioException("Não é possível cadastrar uma nova data de matrícula para o(a) discente pois anteriormente ele(a) estava na situação mudança de nível sem defesa." );
						}
					}
				}
			}
		}
		/*
		 * Caso exista alguma situacao de saida para o discente, 
		 * E seja data de matricula a ser cadastrada.
		 * A data de matricula nao pode ser anterior a saida .
		 */
		if(sitAtual.getDiscenteSituacao().isSaida() && tpSituacao.isSaida() && !tpSituacao.equals(sitAtual.getDiscenteSituacao()))
			throw new NegocioException("Não é possível cadastrar uma situação de saída para um discente que possua situação atual de saída.");

		if(tpSituacao.isMatriculado()){
			DiscenteSituacaoCurso ultimaSitSaida = discenteSituacaoDao.findUltimaDataSaidaDiscente(discente.getId());
			if(ValidatorUtil.isNotEmpty(ultimaSitSaida)){
				
				discenteSituacaoDao.detach(ultimaSitSaida);
				
				if(!dataSituacao.after(ultimaSitSaida.getData()) && !ultimaSitSaida.getDiscenteSituacao().isMudancaSemDefesa())
					throw new NegocioException("Não é possível cadastrar uma situação " + tpSituacao.getDenominacao() + " com data igual ou anterior a última data de saída do discente.");
				
			}
		}
		
		// - Caso seja mudança de nivel sem defesa o nivel atual do discente deve ser mestrado e o programa deve possuir um curso de doutorado.
		if(tpSituacao.isMudancaSemDefesa()){
			
			if(discente.getCurso().getGrauAcademico().isDoutorado())
				throw new NegocioException("Não é possível cadastrar a situação " + tpSituacao.getDenominacao() + " para um curso de " + GrauAcademico.getDescricao(discente.getCurso().getGrauAcademico().getId())+".");

			Curso curso = cursoDao.findAtivoByGrauAcademicoPrograma(discente.getCurso().getGrauAcademico().isMestradoAcademico() ? GrauAcademico.DOUTORADO : GrauAcademico.DOUTORADO_PROFISSIONAL, discente.getPrograma().getId());

			if(curso == null)
				throw new NegocioException("Não é possível cadastrar a situação " + tpSituacao.getDenominacao() + " para um programa que não possui curso de "+GrauAcademico.getDescricao(GrauAcademico.DOUTORADO)+".");
		}
		
		if(tpSituacao.isSaida() && (dataMatriculaBD.after(dataSituacao)|| CalendarUtil.equals(dataMatriculaBD, dataSituacao, true))){
			String msgData = StringUtil.formataData(dataMatriculaBD);
			throw new NegocioException("Data da Situação: Deve ser maior que a data da matrícula do discente: "+msgData+".");
		}
		
		d.setPrograma(discenteSituacaoDao.findByPrimaryKey(d.getPrograma()));

		
		boolean emAssociacao = programaDao.isProgramaEmAssociacao(discente.getPrograma().getId());
		

		if(tpSituacao.isSaida() && discenteIesDao.qtAssociacoesByDiscente(d.getId()) > 1 ){
			DiscenteIes ultimaAssociacaoDiscenteIes = discenteIesDao.findAtualByDiscente(d.getId());
			if(CalendarUtil.equals(dataSituacao, ultimaAssociacaoDiscenteIes.getDhInicio(), true) || dataSituacao.before(ultimaAssociacaoDiscenteIes.getDhInicio())){
				throw new NegocioException("A data da situação deve ser posterior a "
						+ "data de início do último vínculo do discente com a Instituição de Ensino: " +StringUtil.formataData(ultimaAssociacaoDiscenteIes.getDhInicio()));
				
			}
		}
		
		if(tpSituacao.isSaida() && emAssociacao){
			List<DiscenteIes> dIes = discenteDao.findByField(DiscenteIes.class, "discente.id", discente.getId());
			for(DiscenteIes dI: dIes){
				if(dI.getDhInicio() != null && CalendarUtil.equals(dataSituacao, dI.getDhInicio()))
					throw new NegocioException("A data da situação não pode ser igual a uma data de início de associação do discente na Instituição de Ensino.");
			}
		}
		
		DiscenteSituacaoCurso situacaoAtual = discenteSituacaoDao.findAtualByDiscente(discente.getId());
		if(tpSituacao.isMatriculado() && situacaoAtual.getDiscenteSituacao().isMatriculado() &&
			!CalendarUtil.equals(dataMatriculaBD, dataSituacao, true) && discenteSituacaoDao.qtSituacoesByDiscente(discente.getId())==1){
			
			int qtAssociacoes = discenteIesDao.qtAssociacoesByDiscente(discente.getId());
			if(qtAssociacoes > 1)
				throw new NegocioException("Não é permitido alterar a data de matrícula pois o discente realizou transferência entre Instituições de Ensino.");
		}
	}
	
	private ParametroHelper getParametroHelper() {
		if(parametroHelper==null)
			parametroHelper = ParametroHelper.getInstance();
		return parametroHelper;
	}
	
	private void validaAlteracaoDiscenteCursoDesativado(Discente d) throws NegocioException{
		if(!d.getGrauAcademico().isGraduacao()){
			SituacaoCurso situacaoCurso = situacaoCursoDao.findAtualByCurso(d.getCurso().getId());
			if(situacaoCurso.getTipoSituacao().isDesativado())
				throw new NegocioException("Não é possível alterar o discente, pois o curso está desativado.");
		}
	}
	
	private void validaDadosAssociacaoIesAlteracao(Discente discente, Date dataMatricula, boolean ppgAssociacao) throws NegocioException {
		if (discente.getAssociacaoIesDiscenteAtual() != null){
			if (ValidatorUtil.isEmpty(discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino()))
				throw new NegocioException("Dados obrigatórios do cadastro não foram preenchidos.");
			
			ProgramaInstituicaoEnsino pIes = programaInstituicaoEnsinoDao.findAtivoByProgramaInstituicaoEnsino(discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId(), discente.getPrograma().getId());
			
			if (ValidatorUtil.isEmpty(pIes))
				throw new NegocioException("O programa não possui associação com a instituição de ensino selecionada ou está associação não está mais vigente.");
			
			if(ppgAssociacao){
				if(discente.getId()> 0){

					List<DiscenteIes> associacoesDiscenteIes = discenteIesDao.findAllByDiscente(discente.getId());
					List<Long> idsIesDiscente = new ArrayList<Long>();
					for(DiscenteIes dI: associacoesDiscenteIes){
						idsIesDiscente.add(dI.getInstituicaoEnsino().getId());
					}
			
					int qtAssociacoes = discenteIesDao.qtAssociacoesByDiscente(discente.getId());
					if(qtAssociacoes == 1){
						
						List<ProgramaInstituicaoEnsino> programasIes = programaInstituicaoEnsinoDao.findByIesPPG(idsIesDiscente, discente.getPrograma().getId());
					
						boolean possuiMatriculaContidaNaAssociacaoIes = false;
						Date menorData = null;
						for(ProgramaInstituicaoEnsino pIess: programasIes){
							
							Date dataFimIes = pIess.getPeriodoAtual().getDataExclusao() == null ? new Date(Long.MAX_VALUE) : pIess.getPeriodoAtual().getDataExclusao();
							
							if(menorData == null || CalendarUtil.isAfterAno(menorData, pIess.getPeriodoAtual().getDataInclusao()))
								menorData = pIess.getPeriodoAtual().getDataInclusao();
							
							if(CalendarUtil.isContidoPeriodo(dataMatricula, pIess.getPeriodoAtual().getDataInclusao(), dataFimIes))
								possuiMatriculaContidaNaAssociacaoIes = true;
						}
						
						if(!possuiMatriculaContidaNaAssociacaoIes)
							throw new NegocioException("Para que seja possível alterar o discente é necessário que sua data de vínculo com o programa seja maior ou igual a " +
									"data da associação da instituição de ensino com o programa (" + StringUtil.formataData(menorData, "dd/MM/yyyy") + ").");
					}
				}
			}
		} else
			throw new NegocioException("Dados obrigatórios do cadastro não foram preenchidos.");
	}
	
	private void validaDadosMinterDinter(ProgramaMinterDinter minterDinter, Discente discente) throws NegocioException {
		if (ValidatorUtil.isNotEmpty(minterDinter)){
			ListaMensagemNegocio erros = new ListaMensagemNegocio();
			
			Date dataAtual = CalendarUtil.descartarHoras(new Date());
			ProgramaMinterDinter progMD = minterDinterDao.findByPrimaryKey(minterDinter);
			
			if(ValidatorUtil.isNotEmpty(progMD)){
				long tipo = progMD.getTipoPrograma().getId();
				if(discente.getGrauAcademico().isMestradoAcademicoOrProfissional() && (tipo == TipoMinterDinter.DINTER || tipo == TipoMinterDinter.DINTER_INTERNACIONAL))
					erros.addErro("Não é possível cadastrar um discente no nível de Mestrado em uma Turma de Dinter.");
				if(discente.getGrauAcademico().isDoutoradoAcademicoOrProfissional() && (tipo == TipoMinterDinter.MINTER || tipo == TipoMinterDinter.MINTER_INTERNACIONAL))
					erros.addErro("Não é possível cadastrar um discente no nível de Doutorado em uma Turma de Minter.");
				
				if (!(ValidatorUtil.isNotEmpty(progMD.getInicio()) 
						&& CalendarUtil.isOrdemTemporal(progMD.getInicio(), dataAtual, true) 
						&& (ValidatorUtil.isEmpty(progMD.getFim()) 
								|| CalendarUtil.isOrdemTemporal(dataAtual, progMD.getFim(), true)))){
					erros.addErro("A Proposta Minter/Dinter selecionada já foi encerrada.");
				}
			}
			
			if(discente.getGrauAcademico()!= null && discente.getGrauAcademico().isGraduacao() && ValidatorUtil.isNotEmpty(minterDinter) ) {
				erros.addErro("Não é permitido vincular projetos de minter/dinter/turma fora de sede para discentes do nível de graduação.");
	        }
			
			if(!erros.isEmpty())
				throw new NegocioException(erros);
		}
	}
	
	private void validaDadosOrientacaoAlteracao(Discente discente, Date dataMatricula,
			List<Orientacao> orientacoes, List<Orientacao> orientacoesRemovidas) throws NegocioException {

		if(ValidatorUtil.isNotEmpty(orientacoesRemovidas)) {
			ListaMensagemNegocio erros = new ListaMensagemNegocio();
			List<Orientacao> orientacoesDis = orientacoes;
			
			if(!ValidatorUtil.isEmpty(orientacoesRemovidas) && !ValidatorUtil.isEmpty(orientacoesDis))
				orientacoesDis.remove(orientacoesRemovidas);
			
			validateAlterarRemocaoOrientadorTCC(orientacoesRemovidas, discente);
			validaDadosOrientacao(discente, dataMatricula, orientacoesDis);
			
			if(!erros.isEmpty())
				throw new NegocioException(erros);
		}

	}
	
	private void validateAlterarRemocaoOrientadorTCC(List<Orientacao> orientacoesRemovidas, Discente discente) throws NegocioException{
		if(ValidatorUtil.isEmpty(orientacoesRemovidas))
			return;
		
		TrabalhoConclusaoOrientador orientadorTcc = trabalhoConclusaoOrientadorDao.findByDiscente(discente.getId());
		
		if(!ValidatorUtil.isEmpty(orientadorTcc)){
			for(Orientacao or: orientacoesRemovidas){
				if(or.getId()>0 && orientadorTcc.getRelacionamentoOrientador().getId() == or.getRelacionamentoOrientador().getId()){
					throw new NegocioException("Não é possível realizar a remoção do orientador associado ao trabalho de conclusão do discente.");
				}
			}
		}
	}
	
	private void validaDadosOrientacao(Discente discente, Date dataMatricula, List<Orientacao> orientacoes) throws NegocioException {
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		if (ValidatorUtil.isNotEmpty(orientacoes)){
			
			Map<RelacionamentoPessoa,List<Pair<Date, Date>>> datasOrientacao = new HashMap<RelacionamentoPessoa,List<Pair<Date, Date>>>();
			
			for(Orientacao o : orientacoes) {

			    List<Pair> periodosOrientaveis = getPeriodosOrientacao(discente,dataMatricula);

                if (ValidatorUtil.isEmpty(o.getRelacionamentoOrientador()))
					throw new NegocioException("Um ou mais orientadores não foram preenchidos corretamente.");
				
				RelacionamentoPessoa rp = null;

				if(ValidatorUtil.isEmpty(o.getPessoaOrientador()))
					rp = relacionamentoDao.findByPrimaryKey(o.getRelacionamentoOrientador());
				
				if(discente.getPessoa().getId() == (ValidatorUtil.isEmpty(o.getPessoaOrientador())?rp.getPessoa().getId(): o.getPessoaOrientador().getId()))
					erros.addErro("O discente não pode ter como orientador a si próprio.");
				
				if (ValidatorUtil.isEmpty(o.getInicio()))
					erros.addErro("Não foi informada a data de início da orientação de "+o.getPessoaOrientador().getNmPessoa()+".");
				else {
                    Boolean deAcordoComMatricula = false;
                    String strDatas = "";
                    int i = 1;
                    for(Pair periodo : periodosOrientaveis) {

                        Date inicioPerido = ((DiscenteSituacaoCurso)periodo.getFirst()).getData();
                        Date fimPerido    =  periodo.getSecond() != null ? ((DiscenteSituacaoCurso)periodo.getSecond()).getData() : null;
                        Date inicioOrientacao = o.getInicio();
                        Date fimOrientacao    = o.getFim();

                        if(  fimPerido != null  ) {
                            strDatas += StringUtil.formataData(inicioPerido) + " a " + StringUtil.formataData(fimPerido);
                        }
                        if( i+1 <= periodosOrientaveis.size() ) {
                            strDatas += ", ";
                        }

                        if ( inicioOrientacao.getTime() >= inicioPerido.getTime() &&
                                fimOrientacao!= null && fimPerido!=null &&  fimOrientacao.getTime() <= fimPerido.getTime()   ) {
                            deAcordoComMatricula = true;
                        }

                        if ( inicioOrientacao.getTime() >= inicioPerido.getTime() && fimPerido == null ) {
                            deAcordoComMatricula = true;
                        }

                        if(fimOrientacao == null && fimPerido!=null && CalendarUtil.isContidoPeriodo(inicioOrientacao,inicioPerido,fimPerido)) {
                            deAcordoComMatricula = true;
                        }

                        i++;
                    }

                    if(!deAcordoComMatricula) {
                        if(periodosOrientaveis.size() == 1) {
                            erros.addErro("O período da orientação de " + o.getPessoaOrientador().getNmPessoa() + " deve estar compreendido no período em que o discente esteve ativo: " + StringUtil.formataData(dataMatricula) + ".");
                        } else {
                        	erros.addErro("O período da orientação de " + o.getPessoaOrientador().getNmPessoa() + " deve estar compreendido em algum dos períodos em que o discente esteve ativo: " + strDatas + ".");
                        }
                    }
                    
                    if(o.getRelacionamentoOrientador().getTipoRelacionamento().getId() == TipoRelacionamentoPessoa.TIPO_DOCENCIA) {
                    	 List<Pair<Date, Date>> datasCategoriasDocente = docenteDao.findDatasCategoriasDocente(discente.getPrograma().getId(), o.getRelacionamentoOrientador().getPessoa().getNmPessoa());
                         List<Pair<Date, Date>> datasValidacao = PeriodoUtil.getPeriodoContinuo(datasCategoriasDocente);
                         
                         
                        if(!CalendarUtil.isOrdemTemporal(o.getInicio(), o.getFim(), true))
     						erros.addErro("O período de orientação de "+o.getPessoaOrientador().getNmPessoa().toUpperCase()+" é inválido.");
     					
     					if (!datasOrientacao.containsKey(o.getRelacionamentoOrientador()))
      						datasOrientacao.put(o.getRelacionamentoOrientador(), new ArrayList<Pair<Date, Date>>());
     					 
     					datasOrientacao.get(o.getRelacionamentoOrientador()).add(new Pair<Date, Date>(o.getInicio(), o.getFim()));
     					 
     					
     						List<Boolean> temPeriodo = new ArrayList<>();
     						
     						for(Pair<Date, Date> par : datasValidacao) {
     							if (!par.getFirst().after(o.getInicio()) && 
     									(		(o.getFim() == null && par.getSecond() != null && !par.getSecond().before(o.getInicio())) 
     											|| par.getSecond() == null || ( o.getFim() != null && !o.getFim().after(par.getSecond())))) {
     								temPeriodo.add(true);					
     							} else {
     								temPeriodo.add(false);
     							}
     						}
     						
     						if (!temPeriodo.contains(true))
     							erros.addErro("O docente não está ativo para o período informado.");
                    }else {
                    	Date dataInicioOrientacao = CalendarUtil.descartarHoras(o.getInicio());
    					Date dataFimOrientacao = (o.getFim() == null) ? new Date() : CalendarUtil.descartarHoras(o.getFim());
    					if(!CalendarUtil.isOrdemTemporal(dataInicioOrientacao, dataFimOrientacao, true))
    						erros.addErro("O período de orientação de "+o.getPessoaOrientador().getNmPessoa().toUpperCase()+" é inválido.");
    					
    					if (!datasOrientacao.containsKey(o.getRelacionamentoOrientador()))
    						datasOrientacao.put(o.getRelacionamentoOrientador(), new ArrayList<Pair<Date, Date>>());
    						
    					datasOrientacao.get(o.getRelacionamentoOrientador()).add(new Pair<Date, Date>(dataInicioOrientacao, dataFimOrientacao));
    					
    					validaVigenciaDeOrientador(o.getRelacionamentoOrientador(), discente.getPrograma(), dataInicioOrientacao, dataFimOrientacao, null, true);
                    }
				}
			}
			
			if (!datasOrientacao.isEmpty()){
				for (Entry<RelacionamentoPessoa,List<Pair<Date, Date>>> pares : datasOrientacao.entrySet())
					if (CalendarUtil.isConcomitante(pares.getValue()))
						erros.addErro("O orientador "+pares.getKey().getPessoa().getNmPessoa()+" possui períodos concomitante.");
			}			
		}
		
		if(!erros.isEmpty())
			throw new NegocioException(erros);
	}
	
	private List<Pair> getPeriodosOrientacao(Discente discente, Date dataMatricula) {
        List<DiscenteSituacaoCurso> situacoesDiscenteDB = discenteSituacaoDao.findAllProjetadoByDiscente(discente.getId());


        boolean contemDataMatricula = false;
        for(DiscenteSituacaoCurso dsc : situacoesDiscenteDB) {
            if(CalendarUtil.descartarHoras(dsc.getData()).equals(CalendarUtil.descartarHoras(dataMatricula))) {
                contemDataMatricula = true;
            }
        }
        if(!contemDataMatricula) {
            DiscenteSituacaoCurso dscUltimaMatricula = new DiscenteSituacaoCurso();
            dscUltimaMatricula.setData(dataMatricula);
            dscUltimaMatricula.setDiscenteSituacao(new DiscenteSituacao());
            dscUltimaMatricula.getDiscenteSituacao().setId(DiscenteSituacao.MATRICULADO);
            dscUltimaMatricula.getDiscenteSituacao().setCodigoValor(DiscenteSituacao.COD_ENTRADA);
            situacoesDiscenteDB.add(dscUltimaMatricula);
        }
        Collections.sort(situacoesDiscenteDB, new Comparator<DiscenteSituacaoCurso>() {
            public int compare(DiscenteSituacaoCurso obj1, DiscenteSituacaoCurso obj2) {
                return obj1.getData().compareTo(obj2.getData());
            }
        });

        List<Pair> periodosOrientaveis = new ArrayList<Pair>();


        DiscenteSituacaoCurso[] situacoesArray = situacoesDiscenteDB.toArray(new DiscenteSituacaoCurso[0]);

        int i = 0;
        DiscenteSituacaoCurso inicioPeriodo = situacoesArray[0];
        Boolean situcaoAnteriorEntrada = false;
        
        List<Long> idsSaidasAdicionadas = new ArrayList<>();
        
        // O array precisa está ordenado pela data da situação
        for (DiscenteSituacaoCurso sit1 : situacoesArray) {
        	if (sit1.isEntrada()) {
        		boolean possuiSaida = false;
        		for (DiscenteSituacaoCurso sit2 : situacoesArray) {
        			if (sit2.isSaida() && !idsSaidasAdicionadas.contains(sit2.getId())) {
        				possuiSaida = true;
        				idsSaidasAdicionadas.add(sit2.getId());
        				Pair<DiscenteSituacaoCurso,DiscenteSituacaoCurso> periodo = new Pair<DiscenteSituacaoCurso,DiscenteSituacaoCurso>(sit1,sit2);
        				periodosOrientaveis.add(periodo);
        				break;
        			}
        		}
        		if (!possuiSaida) {
        			Pair<DiscenteSituacaoCurso,DiscenteSituacaoCurso> periodo = new Pair<DiscenteSituacaoCurso,DiscenteSituacaoCurso>(sit1,null);
    				periodosOrientaveis.add(periodo);
        		}
        	}
        }
        
	    return periodosOrientaveis;
    }
	
	private ListaMensagens validaVigenciaDeOrientador(RelacionamentoPessoa relacionamentoOrientador, Programa programa, 
			Date inicio, Date fim, ListaMensagens lista, boolean isLancarExcecao) throws NegocioException {
		
		if (relacionamentoOrientador.getTipoRelacionamento().getId() == TipoRelacionamentoPessoa.TIPO_PARTICIPANTE_EXTERNO
				&& !participanteDao.isParticipanteExternoVigenteNaData(programa.getId(), relacionamentoOrientador.getId(), inicio, fim)) {
			lista.addErro("O participante externo não está ativo para o período informado.");
		} else if (relacionamentoOrientador.getTipoRelacionamento().getId() == TipoRelacionamentoPessoa.TIPO_DOCENCIA){
			
			List<Pair<Date, Date>> datasCategoriasDocente = docenteDao.findDatasCategoriasDocente(programa.getId(), relacionamentoOrientador.getPessoa().getNmPessoa());
            List<Pair<Date, Date>> datasValidacao = PeriodoUtil.getPeriodoContinuo(datasCategoriasDocente);
			
			List<Boolean> temPeriodo = new ArrayList<>();
				
				for(Pair<Date, Date> par : datasValidacao) {
					if (!par.getFirst().after(inicio) && (
							(fim == null && par.getSecond() == null)
							|| par.getSecond() == null 
							|| ( fim != null && !fim.after(par.getSecond()))
							)) {
						temPeriodo.add(true);					
					} else {
						temPeriodo.add(false);
					}
				}
				
				if (!temPeriodo.contains(true))
					lista.addErro("O docente não está ativo para o período informado.");
				
		} else if (relacionamentoOrientador.getTipoRelacionamento().getId() == TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_PESQUISA_POS_DOC
				&& !posDocDao.isPosDocVigenteNaData(programa.getId(), relacionamentoOrientador.getId(), inicio, fim)) {
			lista.addErro("O pós-doc não está ativo para o período informado.");
		}
		
		if(isLancarExcecao && lista != null && !lista.isEmpty())
			throw new NegocioException(lista);
		
		return lista;
	}
	
	private void validaDataMatricula(Date dataMatricula) throws NegocioException {
//		if(!CalendarUtil.isOrdemTemporal(dataMatricula, (CalendarUtil.descartarHoras(new Date())), true))
//			throw new NegocioException("Não é possível realizar o cadastro, pois a data de matricula é superior a data atual.");
//		
	}
	
	private void validaDataInicioCurso(Discente discente, Date dataMatricula, boolean isAlteracao) throws NegocioException {
		
		List<MigracaoPrograma> migracoes = daoMigracao.findGeral(0l, 0l, 0l, 0l, discente.getPrograma().getId(), null, 0l, 0l, null);
		
		if (migracaoProgramaHelper.isDiscenteResultadoMigracao(discente)) {
			if (ValidatorUtil.isNotEmpty(migracoes)) {
				for (MigracaoPrograma mig : migracoes) {
					for (Curso c : mig.getProgramaOrigem().getCursos()) {
						if (c.getGrauAcademico().getId() == discente.getCurso().getGrauAcademico().getId()) {
							if (c.getInicioFuncionamento() !=null) {
								if (!dataMatricula.before(c.getInicioFuncionamento()))
									return;
								else if (discente.getCurso().getInicioFuncionamento() == null && dataMatricula.before(c.getInicioFuncionamento())) {
									if(isAlteracao && !discente.getSituacao().isMudancaSemDefesa())
										throw new NegocioException("A data da matrícula deve ser igual ou posterior à data de início do Curso.");	
								}
															
							}
						}
					}
				}
			}
		}
			
		if (TipoSituacao.PROJETO == discente.getCurso().getSituacaoCurso().getTipoSituacao().getId())
			throw new NegocioException("Não é possível realizar o cadastro do discente, pois o nível " 
					+ discente.getCurso().getGrauAcademico().getDenominacao().toLowerCase() 
					+ " está com situação \"EM PROJETO\".");
		else if (discente.getCurso().getInicioFuncionamento().after(dataMatricula)) {
			if(isAlteracao && !discente.getSituacao().isMudancaSemDefesa())
				throw new NegocioException("A data da matrícula deve ser igual ou posterior à data de início do Curso.");	
		}
	}
	
	private void validaAfastamentos(List<DiscenteAfastamento> afastamentos) throws NegocioException {
		if(afastamentos != null && !afastamentos.isEmpty()) {
			List<Pair<Date, Date>> periodos = new ArrayList<>();
			
			for(DiscenteAfastamento a : afastamentos)
				periodos.add(new Pair<Date, Date>(a.getDtInicioAfastamento(), a.getDtFimAfastamento()));
			
			if(CalendarUtil.isConcomitante(periodos))
				throw new NegocioException("Não pode haver período concomitante para afastamento.");
		}
	}
	
	private void validaDadosAssociacaoIesCadastro(Discente discente, Date dataMatricula, boolean ppgAssociacao) throws NegocioException {
		if (discente.getAssociacaoIesDiscenteAtual() != null){

			validaDataMatricula(dataMatricula);
			
			if (ValidatorUtil.isEmpty(discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino()))
				throw new NegocioException("Dados obrigatórios do cadastro não foram preenchidos.");
			
			ProgramaInstituicaoEnsino pIes = programaInstituicaoEnsinoDao.findAtivoByProgramaInstituicaoEnsino(discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId(), discente.getPrograma().getId());
			
			if (ValidatorUtil.isEmpty(pIes))
				throw new NegocioException("O programa não possui associação com a instituição de ensino selecionada ou está associação não está mais vigente.");
			
			if(ppgAssociacao){
				if(discente.getId()== 0){
					Date dataFimIes = pIes.getPeriodoAtual().getDataExclusao() == null ? new Date() : pIes.getPeriodoAtual().getDataExclusao();

					if ( !CalendarUtil.isContidoPeriodo(dataMatricula, pIes.getPeriodoAtual().getDataInclusao(), dataFimIes)){
						throw new NegocioException("Para que seja possível cadastrar o discente é necessário que sua data de vínculo com o programa seja maior ou igual a " +
								"data da associação da instituição de ensino com o programa (" + StringUtil.formataData(pIes.getPeriodoAtual().getDataInclusao(), "dd/MM/yyyy") + ").");
					}
				}
			}
		} else
			throw new NegocioException("Dados obrigatórios do cadastro não foram preenchidos.");
	}
	
	private void validateCadastroPessoaDiscente(Discente discente, DiscenteSituacao tpSituacao, Date dataMatricula, boolean emAssociacao) throws NegocioException{
//		if (!emAssociacao && tpSituacao.isEntrada() && discente.getPessoa().getId()>0) {
//			if (isPeriodoConcomitanteParticipanteExterno(discente, dataMatricula))
//				throw new NegocioException("Não é possível realizar o cadastro, pois essa pessoa já está cadastrada como participante externo no programa.");
//			
//			if(isPeriodoConcomitanteDocente(discente, dataMatricula))
//				throw new NegocioException("Não é possível realizar o cadastro, pois essa pessoa já está cadastrada como docente no programa.");
//
//			List<Pair<Date, Date>> datasPosDocPrograma = posDocVinculoDao.findByProgramaPessoa(discente.getPessoa().getId(), discente.getPrograma().getId());
//            for (Pair<Date, Date> pares : datasPosDocPrograma) {
//                if (CalendarUtil.isConcomitante(pares.getFirst(),(pares.getSecond() != null ? pares.getSecond() : new Date()), dataMatricula, new Date()))
//                    throw new NegocioException("Não é possível realizar o cadastro, pois essa pessoa já está cadastrada como Pós-Doc no programa.");
//            }
//		}
	}
	
	private boolean isPeriodoConcomitanteParticipanteExterno(Discente discente, Date dataMatricula) {
		
		List<Pair<Date, Date>> datasNoPrograma = participanteDao.findDatasNoPrograma(0, discente.getPessoa().getId(), discente.getPrograma().getId());
		
		Date dataAtual = new Date();
		for (Pair<Date, Date> pares : datasNoPrograma){
			if (CalendarUtil.isConcomitante(pares.getFirst(),(pares.getSecond() != null ? pares.getSecond() : dataAtual), dataMatricula, dataAtual))
				return true;
		}

		return false;
	}
	
	private boolean isPeriodoConcomitanteDocente(Discente discente, Date dataMatricula) {
		
		List<Pair<Date, Date>> datasNoPrograma =  docenteDao.findDatasNoPrograma(0, discente.getPessoa().getId(), discente.getPrograma().getId());
		
		Date dataAtual = new Date();
		for (Pair<Date, Date> pares : datasNoPrograma) {
			if (CalendarUtil.isConcomitante(pares.getFirst(),(pares.getSecond() != null ? pares.getSecond() : dataAtual), dataMatricula, dataAtual))
				return true;
		}
		
		return false;
	}
	
	 private void validaParticipacaoPrograma(Discente discente, boolean emAssociacao) throws NegocioException {
        if (discente.getPessoa().getId() > 0) {
            Discente dBanco = discenteDao.findSituacaoAtualDiscenteByIdPessoaIdProgramaIdDiscente(discente.getPessoa().getId(), discente.getPrograma().getId(), discente.getId(),discente.getGrauAcademico().getId());
            if (ValidatorUtil.isNotEmpty(dBanco)) {
                if (dBanco.getSituacaoAtual().isEntrada())
                    throw new NegocioException("Não é possível cadastrar o discente, pois ele já possui associação com o programa na IES \'" + dBanco.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getNomeSigla() + "\'.");
            }
        }
    }
	 
	private void validaDadosGrauCurso(Discente discente) throws NegocioException {
		if (ValidatorUtil.isEmpty(discente.getCurso()))
			throw new NegocioException("Dados obrigatórios do cadastro não foram preenchidos.");
		
		SituacaoCurso situacaoCurso = situacaoCursoDao.findAtualByCurso(discente.getCurso().getId());
		
		if (ValidatorUtil.isEmpty(situacaoCurso))
			throw new NegocioException("Não é possível alterar a situação do discente.");
		else if(situacaoCurso.getTipoSituacao().isDesativado())
			throw new NegocioException("Não é possível cadastrar o discente, pois o curso está desativado.");
		List<Curso> cursoList = cursoDao.findByPrograma(discente.getPrograma().getId());
		for (Curso curso : cursoList) {
			if (discente.getCurso().getId() != curso.getId())
				continue;

			if(curso.isEmDesativacao() && curso.getGrauAcademico().getId() == discente.getGrauAcademico().getId())
				throw new NegocioException("Não é possível inserir discentes para este nível, pois o curso está em desativação.");
			
			if(curso.isEmProjeto() && curso.getGrauAcademico().getId() == discente.getGrauAcademico().getId())
				throw new NegocioException("Não é possível inserir discentes para este nível, pois o curso está em projeto.");
			
		}
	}
	
	private void validaDiscenteTituladoMudancaDeNivelComDefesa(Discente discente) throws NegocioException {
		boolean possuiTitulacaoOuMudancaComDefesa = false;
		boolean possuiMatriculaOutroNivel = false;
		Discente outroNivel = null;
		
		List<Discente> discentes = discenteDao.findByPessoaProgramaGrauAcad(discente.getPessoa().getId(), discente.getPrograma().getId());

		for(Discente d : discentes){
			if(discente.getGrauAcademico().getId()!= d.getGrauAcademico().getId()) {
		        if (CalendarUtil.equals(d.getDataSituacao(), discente.getSituacaoAtual().getData(), true)) {
		        	throw new NegocioException("Não é possível concluir a operação, pois a pessoa já possui um " + d.getGrauAcademico().getDenominacao() + " com a situação " +d.getNmTpDiscenteSituacao()+ " na data informada.");
		        }
			}
			if (discente.getGrauAcademico().isGraduacao() && d.getGrauAcademico().isGraduacao()
					&& (discente.getSituacaoAtual().getDiscenteSituacao().isMatriculado())
					&& (d.getIdTpDiscenteSituacao() == DiscenteSituacao.DESLIGADO || d.getIdTpDiscenteSituacao() == DiscenteSituacao.ABANDONADO)) {
				throw new NegocioException("Não é possível concluir a operação, pois a pessoa possui um cadastro com a situação  " + d.getNmTpDiscenteSituacao() +" para no nível de " + d.getGrauAcademico().getDenominacao() +" no ano de "+  d.getAno_situacao() +". Realize a alteração do registro existente." );
			}
			
			if((discente.getGrauAcademico().isMestradoAcademicoOrProfissional() && d.getGrauAcademico().isMestradoAcademicoOrProfissional()) 
						&& (discente.getSituacaoAtual().getDiscenteSituacao().isMatriculado())
							&& (d.getIdTpDiscenteSituacao() == DiscenteSituacao.DESLIGADO || d.getIdTpDiscenteSituacao() == DiscenteSituacao.ABANDONADO))  {
				throw new NegocioException("Não é possível concluir a operação, pois a pessoa possui um cadastro com a situação  " + d.getNmTpDiscenteSituacao() +" para no nível de " + d.getGrauAcademico().getDenominacao() +" no ano de "+  d.getAno_situacao() +". Realize a alteração do registro existente." );	
			} else if((discente.getGrauAcademico().isDoutoradoAcademicoOrProfissional() && d.getGrauAcademico().isDoutoradoAcademicoOrProfissional()) 
							&& (discente.getSituacaoAtual().getDiscenteSituacao().isMatriculado())
								&& (d.getIdTpDiscenteSituacao() == DiscenteSituacao.DESLIGADO || d.getIdTpDiscenteSituacao() == DiscenteSituacao.ABANDONADO))  {
				throw new NegocioException("Não é possível concluir a operação, pois a pessoa possui um cadastro com a situação  " + d.getNmTpDiscenteSituacao() +" para no nível de " + d.getGrauAcademico().getDenominacao() +" no ano de "+  d.getAno_situacao() +". Realize a alteração do registro existente." );	
			}
		}
		
		for(Discente disOutronivel : discentes){
			if(disOutronivel.getGrauAcademico().getId() != discente.getGrauAcademico().getId()){
				outroNivel = disOutronivel;
				break;
			}
		}
		if (outroNivel != null) {
			DiscenteSituacaoCurso situacaoOutroNivel = discenteSituacaoDao.findMaximaSituacaoAtualByPessoaPrograma(
					outroNivel.getRelacionamentoPessoa().getSubPapel().getPessoaFisica().getId(),
					discente.getPrograma().getId());
			if (ValidatorUtil.isNotEmpty(situacaoOutroNivel.getDiscenteSituacao())) {
				if (situacaoOutroNivel.getDiscenteSituacao().getId() == DiscenteSituacao.MATRICULADO) {
					possuiMatriculaOutroNivel = true;
				}
			}
		}
		List<DiscenteSituacaoCurso> listaDsc = discenteSituacaoDao.findAtualByPessoaGrauPrograma(discente.getPessoa().getId(), false, discente.getGrauAcademico().getId(), discente.getPrograma().getId());

		for(DiscenteSituacaoCurso dsc1 : listaDsc){
			
			if(dsc1.getDiscenteSituacao().getId()== DiscenteSituacao.TITULADO || dsc1.getDiscenteSituacao().getId()== DiscenteSituacao.MUDANCA_COM_DEFESA) {
				possuiTitulacaoOuMudancaComDefesa = true;
			}
		}
		
		
		List<DiscenteSituacaoCurso> listaDsc1 = discenteSituacaoDao.findAtualByPessoaGrauPrograma(discente.getPessoa().getId(), true, discente.getGrauAcademico().getId(), discente.getPrograma().getId());
		for(DiscenteSituacaoCurso dsc1 : listaDsc1){
			
			if(dsc1.getDiscenteSituacao().getId()== DiscenteSituacao.TITULADO || dsc1.getDiscenteSituacao().getId()== DiscenteSituacao.MUDANCA_COM_DEFESA) {
				possuiTitulacaoOuMudancaComDefesa = true;
			}
		}
		
		if(listaDsc1 != null && listaDsc1.size() > 0 && !discente.getGrauAcademico().isGraduacao())	
			if(possuiMatriculaOutroNivel || !possuiTitulacaoOuMudancaComDefesa) {
				throw new NegocioException("Não é possível fazer uma nova matrícula para o discente no nível " + discente.getCurso().getGrauAcademico().getDenominacao() +" pois ele já possui associação com o programa na IES "+  discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getNomeSigla() +" em situação diferente de TITULADO. Atualize a situação do discente no registro cadastrado anteriormente"+"\'.");
			}
			
	
	}
	
	public ListaMensagens validaOrientador(Orientacao orientador, Discente discente, int indiceOrientador, List<Orientacao> orientadores, 
			Date dataMatricula, Programa programa, ListaMensagens lista) throws NegocioException {

        ValidatorUtil.validateRequired(orientador.getRelacionamentoOrientador().getSubPapel().getPessoa().getNmPessoa(), "Orientador", lista);

        if (!isEmpty(orientador.getInicio())) {
            boolean isValid = ValidatorUtil.validateCampoDate(orientador.getInicio(), "Início da Orientação", lista);
            if (isValid) {
                ValidatorUtil.validaOrdemDataMatricula(dataMatricula, orientador.getInicio(), "Início da Orientação", lista);
            } else {
                orientador.setInicio(null);
            }
        } else {
            ValidatorUtil.validateRequiredData(orientador.getInicio(), "Início da Orientação", lista);
        }
        if (!isEmpty(orientador.getFim())) {
            boolean isFimValid = ValidatorUtil.validateCampoDate(orientador.getFim(), "Fim da Orientação", lista);
            if (!isFimValid)
                orientador.setFim(null);
        }

        if (!isEmpty(orientador.getInicio()) && !isEmpty(orientador.getFim())) {
            ValidatorUtil.validaOrdemTemporalDatas(orientador.getInicio(), orientador.getFim(), true, "Período de Orientação", lista);
        }

        if (!ValidatorUtil.isEmpty(discente.getPessoa())) {
            RelacionamentoPessoa rp = relacionamentoDao.findByPrimaryKey(orientador.getRelacionamentoOrientador());

            if (!ValidatorUtil.isEmpty(rp))
                if (rp.getId() == discente.getPessoa().getId())
                    lista.addErro("O discente não pode ter como orientador a si próprio.");
        }
        
        if(!lista.isEmpty())
        	return lista;

        validaVigenciaDeOrientador(orientador.getRelacionamentoOrientador(), programa, orientador.getInicio(), orientador.getFim(), lista, false);
        
        if(!lista.isEmpty())
        	return lista;
       
        int indice = indiceOrientador > -1 ? indiceOrientador : -1;
        //Verifica se há concomitancia de datas de orientação.
        for (int i = 0; i < orientadores.size(); i++) {
            Orientacao o = orientadores.get(i);
            if (ValidatorUtil.existeConcomitancia(orientador.getInicio(), orientador.getFim(), o.getInicio(), o.getFim())) {

                if (i != indice) {

                    if (o.getRelacionamentoOrientador().getId() == orientador.getRelacionamentoOrientador().getId()) {
                        lista.addErro("Não pode haver período concomitante para um orientador já informado.");
                        break;
                    } else if (o.isInPrincipal() && orientador.isInPrincipal()) {
                        lista.addErro("Não pode haver período concomitante para orientadores principais.");
                        break;
                    }
                }
            }
            i++;
        }

        return lista;
    }
	
	public ListaMensagens validaRemocaoOrientador(Orientacao orientacao, Discente obj) {
		ListaMensagens lista = new ListaMensagens();

        TrabalhoConclusaoOrientador orientadorTcc = trabalhoConclusaoOrientadorDao.findByDiscente(obj.getId());
        if (!isEmpty(orientadorTcc)) {
            if (orientadorTcc.getRelacionamentoOrientador().getId() == orientacao.getRelacionamentoOrientador().getId()) {
                lista.addErro("Não é possível realizar a remoção do orientador '" + orientacao.getPessoaOrientador().getNmPessoa() + "' pois está associado ao trabalho de conclusão do discente.");
            }
        }

        return lista;
	}
	
	public ListaMensagens validaAfastamento(DiscenteAfastamento afastamento, List<DiscenteAfastamento> afastamentos, Date data, boolean isAlteracaoAfastamento, int indexAfastamento) {
        ListaMensagens lista = new ListaMensagens();

        ValidatorUtil.validateRequired(afastamento.getMotivoAfastamento().getId(), "Motivo do afastamento", lista);
        ValidatorUtil.validateRequired(afastamento.getDtInicioAfastamento(), "Início do afastamento", lista);

        if (!ValidatorUtil.validaOrdemDataMatricula(data, afastamento.getDtInicioAfastamento(), "", null))
            lista.addErro("A data do afastamento deve ser posterior à data da matrícula do discente.");

        if (ValidatorUtil.isNotEmpty(afastamento.getDtFimAfastamento()))
            ValidatorUtil.validaOrdemTemporalDatas(afastamento.getDtInicioAfastamento(), afastamento.getDtFimAfastamento(), true, "Período do afastamento", lista);

        if (!isAlteracaoAfastamento) {
            for (DiscenteAfastamento a : afastamentos) {
                if (ValidatorUtil.existeConcomitancia(afastamento.getDtInicioAfastamento(), afastamento.getDtFimAfastamento(), a.getDtInicioAfastamento(), a.getDtFimAfastamento()))
                    lista.addErro("Não pode haver período concomitante para afastamento.");
            }
        } else {
            int i = 0;
            for (DiscenteAfastamento a : afastamentos) {
                if (i != indexAfastamento && ValidatorUtil.existeConcomitancia(afastamento.getDtInicioAfastamento(), afastamento.getDtFimAfastamento(), a.getDtInicioAfastamento(), a.getDtFimAfastamento()))
                    lista.addErro("Não pode haver período concomitante para afastamento.");
                i++;
            }
        }

        return lista;
    }
	
	public void validaAdicaoAssociacaoDiscenteIes(Discente discente, InstituicaoEnsino ies, Date dataTransferencia) throws NegocioException{
		
		//Busca associação atual. Caso seja a mesma ies bloqueia.
		DiscenteIes discenteIesAtual = discenteIesDao.findAtualByDiscente(discente.getId());
		if(discenteIesAtual.getInstituicaoEnsino().equals(ies))
			throw new NegocioException("Não é possível cadastrar uma nova associação com a mesma instituição de ensino.");
		
		//Caso a situação atual do discente seja de saída, e a data seja igual ou menor que a dataInicioDiscenteIes, bloqueia.
		DiscenteSituacaoCurso dscAtual = discenteSituacaoDao.findAtualByDiscente(discente.getId());
		
		if(dscAtual.isSaida())
			throw new NegocioException("Não é possível realizar transferências de instituição para discentes na situação '"+dscAtual.getDiscenteSituacao().getDenominacao()+"'.");
		//&& dataInicioDiscenteIes.after(dscAtual.getData()))
		
		//A data de início não pode ser igual ou anterior a data de início da associação atual do discente com uma ies.
		if(discenteIesAtual.getDhInicio().after(dataTransferencia)||CalendarUtil.equals(discenteIesAtual.getDhInicio(), dataTransferencia, true))
			throw new NegocioException("Não é possível associar uma nova Instituição para o discente com data anterior ou igual à última associação cadastrada.");
		
		ProgramaInstituicaoEnsino pies = programaInstituicaoEnsinoDao.findAtivoByProgramaInstituicaoEnsino(ies.getId(), discente.getPrograma().getId());
		
		if(ValidatorUtil.isEmpty(pies))
			throw new NegocioException("Não existe associação ativa da Instituição de Ensino informada com o Programa.");
		
		Date dataFimIes = pies.getPeriodoAtual().getDataExclusao() == null ? new Date(Long.MAX_VALUE) : pies.getPeriodoAtual().getDataExclusao();
		
		if(!CalendarUtil.isContidoPeriodo(dataTransferencia, pies.getPeriodoAtual().getDataInclusao(), dataFimIes))
			throw new NegocioException("A data informada não está contida no período de associação da Instituição de Ensino no Programa.");
		
		Discente dBd = discenteDao.findByDiscente(discente.getId());
		if(dBd.getGrauAcademico().isGraduacao())
			throw new NegocioException("Não é possível transferir um discente com nível de 'GRADUAÇÃO'");
		
		validaAlteracaoDiscenteCursoDesativado(dBd);
	}
	
}
