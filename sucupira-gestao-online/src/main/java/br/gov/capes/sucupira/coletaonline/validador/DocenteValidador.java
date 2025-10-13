package br.gov.capes.sucupira.coletaonline.validador;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.PeriodoUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dao.VinculoEmpregoDao;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.corporativo.dominio.VinculoEmprego;
import br.gov.capes.corporativo.validador.PessoaFisicaValidador;
import br.gov.capes.corporativo.validador.TitulacaoValidador;
import br.gov.capes.sucupira.coletaonline.dao.AutorProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.BancaExaminadoraDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteRelacionamentoCategoriaDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteTurmaDao;
import br.gov.capes.sucupira.coletaonline.dao.MembroProjetoDao;
import br.gov.capes.sucupira.coletaonline.dao.OrientacaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocVinculoDao;
import br.gov.capes.sucupira.coletaonline.dominio.AssociacaoDocenteMinterDinter;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteRelacionamentoCategoria;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteTurma;
import br.gov.capes.sucupira.coletaonline.dominio.MembroProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacaoParticipanteExterno;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaMinterDinterDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;

@Named
public class DocenteValidador {
	
	@Inject
	private PessoaFisicaValidador validadorPessoa;
	
	@Inject
	private TitulacaoValidador validadorTitulacao;
	
	@Inject
	private CoordenadorProgramaDao coordenadorProgramaDao;
	
	@Inject
	private AutorProducaoDao autorProducaoDao;
	
	@Inject
	private MembroProjetoDao membroProjetoDao;
	
	@Inject
	private BancaExaminadoraDao bancaDao;
	
	@Inject
	private ProgramaDao programaDao;
	
	@Inject
	private PessoaDao pessoaDao;
	
	@Inject
	private DocenteDao docenteDao;
	
	@Inject
	private DiscenteDao discenteDao;
	
	@Inject
	private PosDocVinculoDao posDocVinculoDao;
	
	@Inject
	private ParticipanteExternoDao participanteDao;
	
	@Inject
	private DocenteRelacionamentoCategoriaDao docenteCategoriaDao;
	
	@Inject
	private VinculoEmpregoDao vinculoDao;
	
	@Inject
	private DocenteTurmaDao docenteTurmaDao;
	
	@Inject
	private OrientacaoDao orientacaoDao;
	
	@Inject
	private ProgramaMinterDinterDao minterDinterDao;
	

	public DocenteValidador() {
		super();
	}

	public DocenteValidador(PessoaFisicaValidador validadorPessoa, TitulacaoValidador validadorTitulacao,
			CoordenadorProgramaDao coordenadorProgramaDao, AutorProducaoDao autorProducaoDao,
			MembroProjetoDao membroProjetoDao, BancaExaminadoraDao bancaDao, ProgramaDao programaDao,
			PessoaDao pessoaDao, DocenteDao docenteDao, DiscenteDao discenteDao, PosDocVinculoDao posDocVinculoDao,
			ParticipanteExternoDao participanteDao, DocenteRelacionamentoCategoriaDao docenteCategoriaDao,
			VinculoEmpregoDao vinculoDao, DocenteTurmaDao docenteTurmaDao, OrientacaoDao orientacaoDao, ProgramaMinterDinterDao minterDinterDao2) {
		super();
		this.validadorPessoa = validadorPessoa;
		this.validadorTitulacao = validadorTitulacao;
		this.coordenadorProgramaDao = coordenadorProgramaDao;
		this.autorProducaoDao = autorProducaoDao;
		this.membroProjetoDao = membroProjetoDao;
		this.bancaDao = bancaDao;
		this.programaDao = programaDao;
		this.pessoaDao = pessoaDao;
		this.docenteDao = docenteDao;
		this.discenteDao = discenteDao;
		this.posDocVinculoDao = posDocVinculoDao;
		this.participanteDao = participanteDao;
		this.docenteCategoriaDao = docenteCategoriaDao;
		this.vinculoDao = vinculoDao;
		this.docenteTurmaDao = docenteTurmaDao;
		this.orientacaoDao = orientacaoDao;
		this.minterDinterDao = minterDinterDao2;
	}

	public void validaCadastro(Docente docente, PessoaFisica pessoaFisica, ProgramaInstituicaoEnsino programaIES,
			IdentificadorRegistrado orcid, VinculoEmprego vinculo, 
			TituloPessoaFisica tituloPessoaFisica, TituloPessoaFisica tituloPessoaFisicaBase) throws NegocioException {
		
		if (docente == null) {
			throw new NegocioException("Dados do docente não informado.");
		}
		
		boolean emAssociacao = programaDao.isProgramaEmAssociacao(programaIES.getPrograma().getId());
		
		validadorPessoa.validaCadastro(pessoaFisica);
		//validadorTitulacao.validaCadastro(tituloPessoaFisica);
		
		validaDadosObrigatorios(docente, programaIES, vinculo);
		
		validaVinculoCadastro(docente, programaIES, emAssociacao);
		
		validaVinculosPrograma(docente, programaIES, vinculo, emAssociacao);
		
		validaCategoriaDocente(docente, programaIES);
		
		//validaAssociacaoPosDoc(docente.getPessoaFisica(), programaIES, docente.getCategorias().get(docente.getCategorias().size()-1));
		
		//validaAssociacaoParticipanteExterno(pessoaFisica, programaIES, docente.getCategorias().get(docente.getCategorias().size()-1), emAssociacao);
		
		//validaTitulacao(tituloPessoaFisica, tituloPessoaFisicaBase, programaIES, true);
		
	}
	
	public void validaAlteracao(Docente docente, PessoaFisica pessoaFisica, ProgramaInstituicaoEnsino programaIES,
			IdentificadorRegistrado orcid, VinculoEmprego vinculo, 
			TituloPessoaFisica tituloPessoaFisica, TituloPessoaFisica tituloPessoaFisicaBase) throws NegocioException {
		
		if (docente == null) {
			throw new NegocioException("Dados do docente não informado.");
		}
		
		boolean emAssociacao = programaDao.isProgramaEmAssociacao(programaIES.getPrograma().getId());
		
		validadorPessoa.validaCadastro(pessoaFisica);
		//validadorTitulacao.validaCadastro(tituloPessoaFisica);
		
		validaDadosObrigatorios(docente, programaIES, vinculo);

		validaVinculosPrograma(docente, programaIES, vinculo, emAssociacao);
		
		validaCategoriaDocente(docente, programaIES);
		
		//validaAssociacaoPosDoc(docente.getPessoaFisica(), programaIES, docente.getCategorias().get(docente.getCategorias().size()-1));
		
		//validaAssociacaoParticipanteExterno(pessoaFisica, programaIES, docente.getCategorias().get(docente.getCategorias().size()-1), emAssociacao);
		
		//validateCategoriasTurmas(docente, programaIES.getPrograma());
		
		//validateVinculosDocente(docente);
		
		//validaTitulacao(tituloPessoaFisica, tituloPessoaFisicaBase, programaIES, false);
		
	}
	
	public void validaCadastroCategoria(DocenteRelacionamentoCategoria docenteRelCategoria, Docente docente) throws NegocioException {
		ListaMensagens lista = new ListaMensagens();

		ValidatorUtil.validateRequired(docenteRelCategoria.getCategoriaDocente().getId(), "Categoria", lista);
		ValidatorUtil.validateRequired(docenteRelCategoria.getDtInicio(), "Data Início da Categoria", lista);
		ValidatorUtil.validateRequired(docenteRelCategoria.getCargaHorariaSemanal(), "Carga Horária Semanal", lista);
		ValidatorUtil.validaDataMaiorDataAtual(docenteRelCategoria.getDtInicio(), "Data Início da Categoria", lista);
		ValidatorUtil.validaDataMaiorDataAtual(docenteRelCategoria.getDtFim(), "Data Fim da Categoria", lista);
		ValidatorUtil.validaOrdemTemporalDatas(docenteRelCategoria.getDtInicio(), docenteRelCategoria.getDtFim(), true,
				"Período da Categoria", lista);

		if (lista.isEmpty()) {
			for (DocenteRelacionamentoCategoria drc : docente.getCategorias()) {
				if (ValidatorUtil.existeConcomitancia(docenteRelCategoria.getDtInicio(), docenteRelCategoria.getDtFim(),
						drc.getDtInicio(), drc.getDtFim())) {
					lista.addErro("Não é possível existir concomitância de datas entre as categorias do docente.");
					break;
				}
			}
		}

		if (!lista.isEmpty()) 
			throw new NegocioException(lista);
	}
	
	public void validaRemocaoDocente(Docente docente) throws NegocioException {
		ListaMensagemNegocio erros = new ListaMensagemNegocio();

		if(ValidatorUtil.isNotEmpty(orientacaoDao.findByRelacionamentoPrograma(docente.getRelacionamentoPessoa().getId(), 0, docente.getProgramaInstituicaoEnsino().getPrograma().getId()))) 
			erros.addErro("O docente não pôde ser removido, pois o docente possui orientação associada com algum discente no programa no ano atual ou em outros anos.");			

		if(!isEmpty(coordenadorProgramaDao.findCoordenadorProgramaVigenteByProgramaIes(docente.getProgramaInstituicaoEnsino().getPrograma().getId(),
				docente.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getId(), docente.getPessoa().getId()))) 
			erros.addErro("Não é possível remover o docente, pois o mesmo é Coordenador de Programa.");			

		if(ValidatorUtil.isNotEmpty(autorProducaoDao.findByRelacionamentoPrograma(docente.getRelacionamentoPessoa().getId(), docente.getProgramaInstituicaoEnsino().getPrograma().getId())))
			erros.addErro("O docente não pôde ser removido, pois possui referência com alguma produção intelectual no ano atual ou em outros anos.");			

		if(membroProjetoDao.findQtdParticipacaoByCategoriaPrograma(0, docente.getId(), 0, 0, 0) > 0)
			erros.addErro("O docente não pôde ser removido, pois possui referência(s) com projeto(s) de pesquisa no ano atual ou em outros anos.");			

		if(bancaDao.findQtdParticipacaoByCategoriaPrograma(0, docente.getId(), 0, 0, 0) > 0)
			erros.addErro("O docente não pôde ser removido, pois possui referência com alguma banca examinadora no ano atual ou em outros anos.");			

		if(docenteTurmaDao.findQtdParticipacaoByCategoriaPrograma(0, 0, docente.getId(), 0, 0) > 0)
			erros.addErro("O docente não pôde ser removido, pois possui referência(s) com turma(s) no programa no ano atual ou em outros anos.");			

		if( ! erros.isEmpty()) 
			throw new NegocioException(erros);
	}
	
	public boolean validateMinterDinter(AssociacaoDocenteMinterDinter docenteMinterDinter, Docente docente) throws NegocioException {

		ListaMensagens lista = new ListaMensagens();

		ValidatorUtil.validateRequired(docenteMinterDinter.getProgramaMinterDinter().getId(), "Projeto Minter/Dinter",
				lista);
		ValidatorUtil.validateRequired(docenteMinterDinter.getDataInicio(), "Data Início", lista);
		ValidatorUtil.validaDataMaiorDataAtual(docenteMinterDinter.getDataInicio(), "Data Início", lista);
		ValidatorUtil.validaDataMaiorDataAtual(docenteMinterDinter.getDataFim(), "Data Fim", lista);
		ValidatorUtil.validaOrdemTemporalDatas(docenteMinterDinter.getDataInicio(), docenteMinterDinter.getDataFim(),
				true, "Período", lista);

		for (AssociacaoDocenteMinterDinter associacao : docente.getAssociacaoDocenteMinterDinters()) {
			if (associacao.getIndex() != docenteMinterDinter.getIndex()) {
				if (associacao.getProgramaMinterDinter().getId() == docenteMinterDinter.getProgramaMinterDinter()
						.getId()) {
					if (ValidatorUtil.existeConcomitancia(associacao.getDataInicio(), associacao.getDataFim(),
							docenteMinterDinter.getDataInicio(), docenteMinterDinter.getDataFim())) {
						lista.addErro(
								"O período informado é concomitante com outro período do docente no mesmo projeto");
					}
				}
			}
		}

		docenteMinterDinter.setProgramaMinterDinter(minterDinterDao.findByPrimaryKey(docenteMinterDinter.getProgramaMinterDinter()));

		if (ValidatorUtil.isNotEmpty(docenteMinterDinter.getProgramaMinterDinter())) {
			if (docenteMinterDinter.getDataInicio().before(docenteMinterDinter.getProgramaMinterDinter().getInicio())
					|| (docenteMinterDinter.getDataFim() != null
							&& docenteMinterDinter.getProgramaMinterDinter().getFim() != null && docenteMinterDinter
									.getDataFim().after(docenteMinterDinter.getProgramaMinterDinter().getFim()))) {
				lista.addErro(
						"Não é possível inserir uma data fora do intervalo de início e fim do programa minter/dinter selecionado.");
			}
		}

		if (docenteMinterDinter.getProgramaMinterDinter() == null)
			docenteMinterDinter.setProgramaMinterDinter(new ProgramaMinterDinter());

		if (!lista.isEmpty())
			throw new NegocioException(lista);

		return lista.isEmpty();

	}

	private void validaVinculosPrograma(Docente docente, ProgramaInstituicaoEnsino programaIES, VinculoEmprego vinculo, boolean emAssociacao) throws NegocioException {
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
//		if(ValidatorUtil.isNotEmpty(docente.getProgramaInstituicaoEnsino()) && 
//				docente.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getId() != programaIES.getInstituicaoEnsino().getId()) {
//			CoordenadorPrograma coordenadorPrograma = coordenadorProgramaDao.findCoordenadorProgramaVigenteByProgramaIes(
//							docente.getProgramaInstituicaoEnsino().getPrograma().getId(), 0, docente.getPessoa().getId());
//
//			if (coordenadorPrograma != null) {
//				if (coordenadorPrograma.getRelacionamento().getSuperPapel().getPessoa().getId() != programaIES.getInstituicaoEnsino().getId()) {
//					erros.addErro(
//							"A instituição de ensino do docente não pode ser alterada, pois o mesmo é atualmente coordenador do programa para uma instituição diferente da informada.");
//				}
//			}
//		}
		
		if (!isEmpty(vinculo.getDataInicio())
				&& !ValidatorUtil.isEmpty(docente.getPessoaFisica().getDtNascimento())
				&& vinculo.getDataInicio().before(docente.getPessoaFisica().getDtNascimento()))
			erros.addErro("Data de Início da Vigência não pode ser menor que a data de nascimento.");
		
		
		if (ValidatorUtil.isNotEmpty(programaIES) && ValidatorUtil.isNotEmpty(docente.getCategorias()) && docente.getCategorias().get(0).getDtInicio() != null) {
			if (docente.getCategorias().get(0).getDtInicio().before(programaIES.getPeriodoAtual().getDataInclusao()))
				erros.addErro(
						"O docente possui categoria(s) com vigência(s) anterior a data de início da instituição de ensino no programa "
								+ CalendarUtil.format(programaIES.getPeriodoAtual().getDataInclusao(), "dd/MM/yyyy") + ".");
		}
		
//		if(docente.getPessoaFisica().getId() > 0) {
//			Pessoa p = pessoaDao.findByPrimaryKey(Pessoa.class, docente.getPessoaFisica().getId());
//			if(!isEmpty(p)){
//				if(!p.getNmPessoa().equalsIgnoreCase(docente.getPessoaFisica().getNmPessoa())){
//					erros.addErro("Não é possível alterar o nome de uma Pessoa já cadastrada.");
//				}
//			}
//		}
		
//		DocenteRelacionamentoCategoria drcMaisRecente = docente.getCategorias().get(0);
//		
//		if(drcMaisRecente.getDtFim()!= null && !drcMaisRecente.getDtFim().after(vinculo.getDataInicio())) 
//			erros.addErro("A data fim da última categoria deve ser maior ou igual ao início do vínculo com a Instituição de Ensino.");
		
		if(!erros.isEmpty())
			throw new NegocioException(erros);
		
	}

	private void validaCategoriaDocente(Docente docente, ProgramaInstituicaoEnsino programaIES) throws NegocioException {
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		int totalDocenteComDataFimNaoSetada = 0;
		if (ValidatorUtil.isNotEmpty(docente.getCategorias())) {

			Date dataInicioPrograma = programaDao.findDataInicioFuncionamento(programaIES.getPrograma().getId());  
			String dataInicioFormatada = null;

			for (DocenteRelacionamentoCategoria drc1 : docente.getCategorias()) {

				if (dataInicioPrograma != null) {
					if (dataInicioFormatada == null
							&& !CalendarUtil.isOrdemTemporal(dataInicioPrograma, drc1.getDtInicio(), true)) {
						dataInicioFormatada = StringUtil.formataData(dataInicioPrograma);
						erros.addErro("O docente possui categorias com vigências anterior a data de início do programa "
								+ dataInicioFormatada + ". "
								+ "Todas as suas vigências devem ser igual ou posterior a data de início do programa.");
					}
				}

				if (drc1.getDtFim() == null) {
					totalDocenteComDataFimNaoSetada++;
				}

				if (drc1.getCargaHorariaSemanal() == null || drc1.getCargaHorariaSemanal() <= 0) {
					erros.addErro("Todas as Categorias precisam ter Carga Horária Semanal maior que zero.");
				}
				
				if (ValidatorUtil.isEmpty(drc1.getCategoriaDocente())) {
					erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO,"Categoria");
				}
				
				if (ValidatorUtil.isEmpty(drc1.getDtInicio())) {
					erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO,"Data Início da Categoria");
				}
				
//				if (ValidatorUtil.isEmpty(drc1.getDtFim())) {
//					erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO,"Data Fim da Categoria");
//				}
				
				ValidatorUtil.validaOrdemTemporal(drc1.getDtInicio(), drc1.getDtFim(), true, "Período da Categoria", erros);

				if (!erros.isEmpty()) {
					break;
				}

				for (DocenteRelacionamentoCategoria drc2 : docente.getCategorias()) {
					if (drc1 != drc2 && ValidatorUtil.existeConcomitancia(drc1.getDtInicio(), drc1.getDtFim(),
							drc2.getDtInicio(), drc2.getDtFim())) {
						erros.addErro("Não é possível existir concomitância de datas entre as categorias do docente.");
						break;
					}
				}
			}
		}

		if (docente.getId() == 0 && totalDocenteComDataFimNaoSetada != 1 && erros.isEmpty()) {
			erros.addErro("O docente deve possuir uma, e apenas uma, categoria sem data fim preenchida.");
		}
		
		if(!erros.isEmpty())
			throw new NegocioException(erros);
	}

	private void validaVinculoCadastro(Docente docente, ProgramaInstituicaoEnsino programaIES, boolean emAssociacao)
			throws NegocioException {
		Docente docenteFromBanco = docenteDao.findApenasUm(docente.getPessoaFisica().getId(), programaIES.getPrograma().getId());
		
		if (ValidatorUtil.isNotEmpty(docenteFromBanco)) {
			
			Long anoDesativacao = docenteFromBanco.anoDesativacao();
			
			if (ValidatorUtil.isEmpty(anoDesativacao))
				throw new NegocioException("Não é possível cadastrar o docente, pois ele já possui associação com o programa na IES  \'" + docenteFromBanco.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getCodigoNome() + "\'. ");
			else {
				if (emAssociacao)
					throw new NegocioException("Não é possível cadastrar o docente no programa, pois essa pessoa já possui um cadastro ativo/finalizado na IES \'" + docenteFromBanco.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getCodigoNome() 
						+ "\' como docente no ano " + anoDesativacao + ".");
				else
					throw new NegocioException("Não é possível cadastrar o docente no programa, pois essa pessoa já possui um cadastro finalizado como docente no ano " + anoDesativacao + ", no programa.");
			}
		}
		
		if (!emAssociacao) {
			Discente d = discenteDao.findSituacaoAtualDiscenteByIdPessoaIdProgramaIdDiscente(docente.getPessoaFisica().getId(), programaIES.getPrograma().getId(), 0,null);
			if (ValidatorUtil.isNotEmpty(d)) {
				if (d.getSituacaoAtual().isEntrada())
					throw new NegocioException("Não é possível realizar o cadastro, pois essa pessoa já está cadastrada como discente no programa.");
			}
		}
	}

	private void validaTitulacao(TituloPessoaFisica tituloPessoaFisica, TituloPessoaFisica tituloPessoaFisicaBase, ProgramaInstituicaoEnsino programaIES, boolean isCadastro) throws NegocioException {
		if(ValidatorUtil.isNotEmpty(tituloPessoaFisica) && CalendarUtil.getAno(tituloPessoaFisica.getDataFimTitulo()) < CalendarUtil.getAno(tituloPessoaFisicaBase.getDataFimTitulo())) {
			throw new NegocioException("O Ano da Titulação informado (" + CalendarUtil.getAno(tituloPessoaFisica.getDataFimTitulo()) +
					") deve ser maior que o ano do título (" + CalendarUtil.getAno(tituloPessoaFisicaBase.getDataFimTitulo()) + ") cadastrado na base da CAPES. Por favor verifique!");
		}
		
		if(isCadastro && tituloPessoaFisica.getInstituicaoEnsino().getPais().getNmPais().equals("Brasil") 
				&& CalendarUtil.getAno(tituloPessoaFisica.getDataFimTitulo()) > 2013
					&& ( (tituloPessoaFisica.getIdProgramaSnpg() == null) || 
							(tituloPessoaFisica.getIdProgramaSnpg() != null && programaIES.getPrograma().getId() != tituloPessoaFisica.getIdProgramaSnpg()))  )
			throw new NegocioException("Não é possível realizar o cadastro da titulação com os dados informados. Titulações a partir de 2013"
					+ " só podem ser registradas/alteradas pelo Coordenador do Programa responsável pelo diploma.");
		
	}

	private void validaDadosObrigatorios(Docente docente, ProgramaInstituicaoEnsino programaIES, VinculoEmprego vinculo) throws NegocioException {
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		if(programaIES == null)
			throw new NegocioException("Os campos Instituição de Ensino e Programa são de preenchimento obrigatório.");

		if(ValidatorUtil.isEmpty(programaIES.getInstituicaoEnsino()))
			erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Instituição de Ensino");	
		
		if(ValidatorUtil.isEmpty(programaIES.getPrograma()))
			erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Programa");
		
//		if (vinculo.getTipoRegimeTrabalho() == null || vinculo.getTipoRegimeTrabalho() == '0') {
//			erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Regime de Trabalho");
//		}
		
		if (ValidatorUtil.isEmpty(docente.getCategorias())) {
			erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Vínculo com o programa");
		}
		
//		if(docente.getPessoaFisica().getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isPassaporte() && !docente.getCategoriaDocente().isVisitante()){
//			erros.addErro("Apenas docentes com categoria de visitante podem ser cadastrados com tipo de documento passaporte.");
//		}
		
//		if (docente.getPessoaFisica() != null
//				&& docente.getPessoaFisica().getPais() != null
//				&& docente.getPessoaFisica().getIdentificadorRegistrado() != null
//				&& docente.getPessoaFisica().getIdentificadorRegistrado().getTipoIdentificadorRegistrado() != null) {
//
//			if(docente.getPessoaFisica().getPais().getId() == Pais.PAIS_BRASIL &&
//					!docente.getPessoaFisica().getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isCPF()) {
//				erros.addErro("Para docente com nacionalidade brasileira é obrigatório informar o CPF.");
//			}
//		}
		
		if (!isEmpty(docente.getPessoaFisica().getDtNascimento())
				&& CalendarUtil.getIdade(docente.getPessoaFisica().getDtNascimento()) < 18)
			erros.addErro("A data de nascimento deve ser no mínimo dezoito anos anterior à data atual.");
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
	}
	
	private void validaAssociacaoPosDoc(PessoaFisica pessoaFisica, ProgramaInstituicaoEnsino programaInstituicaoEnsino, DocenteRelacionamentoCategoria docenteRelCategoria) throws NegocioException {
		if (ValidatorUtil.isNotEmpty(pessoaFisica)) {
			List<Pair<Date, Date>> datasPosDocPrograma = posDocVinculoDao.findByProgramaPessoa(pessoaFisica.getId(), programaInstituicaoEnsino.getPrograma().getId());
			for (Pair<Date, Date> pares : datasPosDocPrograma) {
				if (CalendarUtil.isConcomitante(pares.getFirst(),(pares.getSecond() != null ? pares.getSecond() : new Date()), docenteRelCategoria.getDtInicio(), (docenteRelCategoria.getDtFim() != null ? docenteRelCategoria.getDtFim() : new Date())))
					throw new NegocioException("Não é possível realizar o cadastro, pois essa pessoa já está cadastrada como Pós-Doc no programa.");
			}
		}
	}
	
	private void validaAssociacaoParticipanteExterno(PessoaFisica pessoaFisica, ProgramaInstituicaoEnsino programaInstituicaoEnsino, DocenteRelacionamentoCategoria docenteRelCategoria, boolean emAssociacao) throws NegocioException {
		if (pessoaFisica.getId() > 0) {
			List<ParticipanteProgramaIes> tiposParticipacoes = new ArrayList<ParticipanteProgramaIes>();
		    tiposParticipacoes = participanteDao.findListByPessoaPrograma(pessoaFisica.getId(), programaInstituicaoEnsino.getPrograma().getId());	
			
			Date dataAtual = new Date();
			
			for (ParticipanteProgramaIes p : tiposParticipacoes) {
				for (TipoParticipacaoParticipanteExterno tpp : p.getTiposParticipacao()) {
					if (CalendarUtil.isConcomitante(tpp.getDataInicio(),(tpp.getDataFim() != null ? tpp.getDataFim() : dataAtual), docenteRelCategoria.getDtInicio(), (docenteRelCategoria.getDtFim() != null ? docenteRelCategoria.getDtFim() : dataAtual))){
						if (emAssociacao)
							throw new NegocioException("Não é possível realizar o cadastro, pois essa pessoa já está cadastrada na IES \'" +tpp.getParticipanteProgramaIes().getInstituicaoEnsino().getCodigoNome()   + "\' como participante externo no programa.");
						else
							throw new NegocioException("Não é possível realizar o cadastro, pois essa pessoa já está cadastrada como participante externo no programa.");
					}
				}
			}
		}
	}
	
	public void verificaDuplicidade(Docente docente) throws NegocioException, DAOException{

		if(docenteCategoriaDao.existeDuplicidade(docente.getId()))
			throw new DAOException("Foi encontrado uma duplicidade de registros para o docente.");
		
		Docente dBanco = docenteDao.findByPrimaryKey(docente);
		VinculoEmprego vinculoBanco = vinculoDao.findByRelPessoaPrograma(dBanco.getRelacionamentoPessoa().getId(), docente.getProgramaInstituicaoEnsino().getPrograma().getId());
		if(ValidatorUtil.isEmpty(vinculoBanco)) {
			throw new DAOException("Não Foi encontrado um vínculo de emprego para o docente.");
		}	
	}
	
	private void validateCategoriasTurmas(Docente docente, Programa programa) throws NegocioException {
		
		List<DocenteTurma> turmas = docenteTurmaDao.findDocenteTurmaProjetadoByDocente(0, docente.getRelacionamentoPessoa().getId(), programa.getId(), 0);
		
		for (DocenteTurma dt : turmas) {
			boolean possuiPeriodo = false;
			for (DocenteRelacionamentoCategoria drc : docente.getCategorias()) {
				if (CalendarUtil.getAno(drc.getDtInicio()) <= dt.getTurma().getAno() &&
					(drc.getDtFim() == null || CalendarUtil.getAno(drc.getDtFim()) >= dt.getTurma().getAno())	) {
					
					possuiPeriodo = true;
					break;
					
				}
			}
			
			if (!possuiPeriodo)
				throw new NegocioException("O docente possui vínculo(s) em turmas de anos diferentes do seu período de atuação no programa. Faça essa correção antes de realizar outras alterações no cadastro do docente.");
		}
		
	}
	
	private void validateVinculosDocente(Docente docente) throws NegocioException {
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		List<Orientacao> orientacoes = orientacaoDao.findOrientacaoByCategoriaPrograma(docente.getId(), 0, 0, docente.getPrograma().getId(), null);
		
		List<Pair<Date, Date>> datas = new ArrayList<>();
		
		for(DocenteRelacionamentoCategoria vinculo : docente.getCategorias()) {
			datas.add(new Pair<Date, Date>(vinculo.getDtInicio(), vinculo.getDtFim()));
		}
		
		List<Pair<Date, Date>> datasValidacao = PeriodoUtil.getPeriodoContinuo(datas);
		
		for (Orientacao orientacao : orientacoes) {
			boolean temPeriodo = false;
			
			for(Pair<Date, Date> par : datasValidacao) {
				if (!par.getFirst().after(orientacao.getInicio()) && 
						(		(orientacao.getFim() == null && par.getSecond() != null && !par.getSecond().before(orientacao.getInicio())) 
								|| par.getSecond() == null || ( orientacao.getFim() != null && !orientacao.getFim().after(par.getSecond())))) {
					temPeriodo = true;					
				}
			}
			
			if (!temPeriodo)
				erros.addErro("O período de orientação do discente " + orientacao.getRelacionamentoDiscente().getPessoa().getNmPessoa() + " está fora do período de atuação do docente no Programa. Faça a correção no cadastro do discente.");
		}
		
		List<MembroProjeto> projetos = membroProjetoDao.findByProgramaDocente(docente.getId(), docente.getPrograma().getId());
		
    	for (MembroProjeto membro : projetos) {
    		boolean temPeriodo = false;
    		
    		for(Pair<Date, Date> par : datasValidacao) {
				if (!par.getFirst().after(membro.getDataInicio()) && 
						(		(membro.getDataFim() == null && par.getSecond() != null && !par.getSecond().before(membro.getDataInicio())) 
								|| par.getSecond() == null || (membro.getDataFim()!= null && !membro.getDataFim().after(par.getSecond())))) {
					temPeriodo = true;							
				}
			}
			
			if (!temPeriodo)
				erros.addErro("O período de atuação do docente no projeto \"" + membro.getProjeto().getNome() + "\" está fora do período de atuação no Programa. Faça a correção no cadastro do projeto de pesquisa.");
    	}
    	
    	if(!erros.isEmpty())
    		throw new NegocioException(erros);
	}

}
