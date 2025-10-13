package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.ejb.EJBException;
import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.persistence.NoResultException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.exceptions.SegurancaException;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.negocio.AcessoPermitido;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.PeriodoUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.cadastropessoas.exceptions.FalhaDeValidacao;
import br.gov.capes.cadastropessoas.exceptions.FalhaDominio;
import br.gov.capes.comum.ppg_gestao.util.ProgramaUtil;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dao.PapelPessoaDao;
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dao.VinculoEmpregoDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.corporativo.dominio.VinculoEmprego;
import br.gov.capes.corporativo.validador.TitulacaoValidador;
import br.gov.capes.sucupira.coletaonline.dao.AutorProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.BancaExaminadoraDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteAfastamentoDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteRelacionamentoCategoriaDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteTurmaDao;
import br.gov.capes.sucupira.coletaonline.dao.MembroProjetoDao;
import br.gov.capes.sucupira.coletaonline.dao.OrientacaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocVinculoDao;
import br.gov.capes.sucupira.coletaonline.dao.QuantitativoDocenteDao;
import br.gov.capes.sucupira.coletaonline.dominio.AssociacaoDocenteMinterDinter;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteAfastamento;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteIes;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteRelacionamentoCategoria;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteTurma;
import br.gov.capes.sucupira.coletaonline.dominio.MembroProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.QuantitativoDocente;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacaoParticipanteExterno;
import br.gov.capes.sucupira.coletaonline.validador.DocenteValidador;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.StatusMigracaoNotificacao;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.helper.MigracaoProgramaHelper;
import br.gov.capes.sucupira.lattes.negocio.ProcessadorLattesAsync;

/**
 * Processador responsável por realizar a operação de cadastro de Docente
 * 
 * @author Thiago Adelino
 *
 */
@Stateless
public class ProcessadorCadastroDocente extends ProcessadorPessoa  {

	private final Logger log = LoggerFactory.getLogger(getClass());
	
	/** Responsável pelas consultas referentes ao coordenador de programa */
	@Inject
	private CoordenadorProgramaDao daoCoorPrograma;

	/** Responsável pelas consultas referentes a Docente */
	@Inject
	private DocenteDao daoDocente;

	/** Responsável pelas consultas referentes ao Papel Pessoa */
	@Inject
	private PapelPessoaDao daoPapelPessoa;	

	/** Responsável pelas consultas de Orientação relacionada ao Discente */
	@Inject
	private OrientacaoDao daoDiscenteOrientador;

	/** Responsável pelas consultas referentes ao relacionamento Pessoa */
	@Inject
	private RelacionamentoPessoaDao daoRelPessoa;

	/** Responsável pelas consultas referentes ao quantitativo do Docente*/
	@Inject 
	private QuantitativoDocenteDao daoQuantitativo;
	
	@Inject
	private DocenteRelacionamentoCategoriaDao daoDocenteRelCategoria;
	
	@Inject 
	DocenteAfastamentoDao daoDocenteAfastamento;

	/** Responsável pelas consultas referente ao autor de produção intelectual */
	@Inject
	private AutorProducaoDao daoAutorProducao;

	@Inject
	private DiscenteDao discenteDao;
	
	@Inject
	private ParticipanteExternoDao participanteDao;
	
	@Inject
	private ProgramaDao programaDao;

	@Inject
	private ProcessadorLattesAsync processadorLattes;

	@Inject
	private PosDocVinculoDao posDocVinculoDao;
	
	@EJB
	private ProcessadorAfastamentoDocente processadorAfastamento;
	
	@EJB
	private ProcessadorQuantitativoDocente processadorQuantitativo;
	
	@Inject
	private ProgramaInstituicaoEnsinoDao programaInstituicaoEnsinoDao;
	
	@Inject
	private RelacionamentoPessoaDao relPessoaDao;
	
	@Inject
	private AutorProducaoDao autorProducaoDao;
	
	@Inject
	private IdentificadorRegistradoDao daoIdentificadorRegistrado;
	
	@Inject
	private DocenteValidador validadorDocente;
	
	@Inject
	private TitulacaoValidador validadorTitulacao;
	
	
	public ProcessadorCadastroDocente() {
		super();
	}
	
	public ProcessadorCadastroDocente(CoordenadorProgramaDao daoCoorPrograma, DocenteDao daoDocente,
			PapelPessoaDao daoPapelPessoa, OrientacaoDao daoDiscenteOrientador, RelacionamentoPessoaDao daoRelPessoa,
			QuantitativoDocenteDao daoQuantitativo, DocenteRelacionamentoCategoriaDao daoDocenteRelCategoria,
			DocenteAfastamentoDao daoDocenteAfastamento, AutorProducaoDao daoAutorProducao, DiscenteDao discenteDao,
			ParticipanteExternoDao participanteDao, ProgramaDao programaDao, PosDocVinculoDao posDocVinculoDao,
			ProgramaInstituicaoEnsinoDao programaInstituicaoEnsinoDao, RelacionamentoPessoaDao relPessoaDao,
			AutorProducaoDao autorProducaoDao, DocenteValidador validadorDocente,
			IdentificadorRegistradoDao daoIdentificadorRegistrado,
			ProcessadorAfastamentoDocente processadorAfastamentoDocente,
			ProcessadorLattesAsync processadorLattesAsync,
			ProcessadorQuantitativoDocente processadorQuantitativoDocente) {
		super();
		this.daoCoorPrograma = daoCoorPrograma;
		this.daoDocente = daoDocente;
		this.daoPapelPessoa = daoPapelPessoa;
		this.daoDiscenteOrientador = daoDiscenteOrientador;
		this.daoRelPessoa = daoRelPessoa;
		this.daoQuantitativo = daoQuantitativo;
		this.daoDocenteRelCategoria = daoDocenteRelCategoria;
		this.daoDocenteAfastamento = daoDocenteAfastamento;
		this.daoAutorProducao = daoAutorProducao;
		this.discenteDao = discenteDao;
		this.participanteDao = participanteDao;
		this.programaDao = programaDao;
		this.posDocVinculoDao = posDocVinculoDao;
		this.programaInstituicaoEnsinoDao = programaInstituicaoEnsinoDao;
		this.relPessoaDao = relPessoaDao;
		this.autorProducaoDao = autorProducaoDao;
		this.validadorDocente = validadorDocente;
		this.daoIdentificadorRegistrado = daoIdentificadorRegistrado;
		
		this.processadorAfastamento = processadorAfastamentoDocente;
		this.processadorLattes = processadorLattesAsync;
		this.processadorQuantitativo = processadorQuantitativoDocente;
	}

	
	/**
	 * Método que realiza o cadastro do docente
	 * 
	 * @param docente
	 * @param programaIES
	 * @param pessoaFisica
	 * @param vinculo
	 * @param docenteRelCategoria
	 * @param tituloPessoaFisica
	 * @param abreviaturas
	 * @param identificadorRegistrado 
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void cadastraDocente(TituloPessoaFisica tituloPessoaFisicaBase, Docente docente, ProgramaInstituicaoEnsino programaIES,
			PessoaFisica pessoaFisica, VinculoEmprego vinculo, List<DocenteRelacionamentoCategoria> docenteRelCategoria,
			TituloPessoaFisica tituloPessoaFisica, List<NomeAbnt> abreviaturas, IdentificadorRegistrado orcid) throws NegocioException, DAOException {
		
		ordernarCategoriasDocente(docente);
		
		docente.setPessoaFisica(pessoaFisica);
		
		validadorDocente.validaCadastro(docente, pessoaFisica, programaIES, orcid, vinculo, tituloPessoaFisica, tituloPessoaFisicaBase);

		obterPessoa(pessoaFisica.getIdentificadorRegistrado(), pessoaFisica, pessoaFisica.getCorreioEletronico(), vinculo, tituloPessoaFisica,programaIES.getPrograma());

		RelacionamentoPessoa relPessoaDocente = obterRelacionamento(pessoaFisica, programaIES.getInstituicaoEnsino());

		if (tituloPessoaFisica != null) {			
			tituloPessoaFisica.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
			
			atualizarTitulo(tituloPessoaFisica);
		}
		
		obterVinculoEmprego(docente,vinculo, relPessoaDocente, programaIES.getPrograma());
		docente.setRelacionamentoPessoa(relPessoaDocente);
		docente.setProgramaInstituicaoEnsino(programaIES);
		docente.setAssociacaoIesDocenteAtual(null);
		docente.setDataCadastro(new Date());
		
		obterDocente(docente);
		
		obterDocenteIes(docente, relPessoaDocente);
				
		processarCategoria(docente);

		salvarAbreviaturas(pessoaFisica, abreviaturas, null);

		verificaDuplicidade(docente);
		
		validadorDocente.verificaDuplicidade(docente);

        try {
            salvarAtualizarLattes(pessoaFisica);
        } catch (Exception e) {
            log.error("Erro ao salvar atualizar lattes para o docente: " + docente.getId(), e);
        }

        gerenciarAssociacoesMinterDinter(docente);
        
        cadastrarORCId(pessoaFisica, orcid);

	}
	
	public void validaCadastroCategoria(DocenteRelacionamentoCategoria docenteRelCategoria, Docente docente) throws NegocioException {
		validadorDocente.validaCadastroCategoria(docenteRelCategoria, docente);
	}
	
	public void validaMinterDinter(AssociacaoDocenteMinterDinter docenteMinterDinter, Docente docente) throws NegocioException {
		validadorDocente.validateMinterDinter(docenteMinterDinter, docente);
	}

	private void obterDocenteIes(Docente docente, RelacionamentoPessoa relPessoaDocente) throws DAOException {
		DocenteIes associacaoIesDocenteAtual = docente.getAssociacaoIesDocenteAtual();
		if(associacaoIesDocenteAtual == null) {
			associacaoIesDocenteAtual = new DocenteIes();
		}
		
		ordernarCategoriasDocente(docente);
		
		associacaoIesDocenteAtual.setProgramaInstituicaoEnsino(docente.getProgramaInstituicaoEnsino());
		associacaoIesDocenteAtual.setDocente(docente);
		associacaoIesDocenteAtual.setDhInicio(docente.getCategorias().get(0).getDtInicio());
		associacaoIesDocenteAtual.setDhFim(null);
		associacaoIesDocenteAtual.setRelacionamento(relPessoaDocente);
		associacaoIesDocenteAtual.setInstituicaoEnsino(docente.getProgramaInstituicaoEnsino().getInstituicaoEnsino());
		save(associacaoIesDocenteAtual);
		
		docente.setAssociacaoIesDocenteAtual(associacaoIesDocenteAtual);
		update(docente);
	}

    private void cadastrarORCId(PessoaFisica pessoaFisica, IdentificadorRegistrado orcid) throws DAOException {
    	if (orcid != null && orcid.getId() == 0 && ValidatorUtil.isNotEmpty(orcid.getNumeroIdentificadorRegistrado())) {
    		orcid.setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.ORCID));
    		orcid.setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));
    		orcid.setPessoa(pessoaFisica);
    		orcid.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getPessoaFisica().getDsIdentificadorRegistrado());
    		servicoPessoa.cadastrarIdentificadorRegistrado(orcid, getUsuarioLogado());
    	}
	}

	private void gerenciarAssociacoesMinterDinter(Docente docente) throws DAOException {

    	// Associações que estão no banco de dados
	    List<AssociacaoDocenteMinterDinter> associacoesBanco = daoDocente.findByField(AssociacaoDocenteMinterDinter.class,"docente.id",docente.getId());
	    // Associações a serem removidas
	    List<AssociacaoDocenteMinterDinter> associacoesRemove = new ArrayList<>();
	    
	    // Se alguma associacao encontrada no banco não estiver na lista das associações, então esta deve ser removida
	    List<Long> idsRemovidos = new ArrayList<>();
	    for (AssociacaoDocenteMinterDinter assBanco : associacoesBanco){
	    	boolean remover = true;
	    	for (AssociacaoDocenteMinterDinter associacao : docente.getAssociacaoDocenteMinterDinters()){
	    		if (assBanco.getId() == associacao.getId())
	    			remover = false;
	    	}	   
	    	if (remover)
	    		associacoesRemove.add(assBanco);
	    }
	    
	    
	    getGenericDao().clearSession();
	    
	    if (ValidatorUtil.isNotEmpty(docente.getAssociacaoDocenteMinterDinters())){
		    for (AssociacaoDocenteMinterDinter associacao : docente.getAssociacaoDocenteMinterDinters())
		    	associacao.setDocente(docente);
	    	save(docente.getAssociacaoDocenteMinterDinters());
	    }
	    
	    if (ValidatorUtil.isNotEmpty(associacoesRemove))
	    	remove(associacoesRemove);
    }
	
	private void validateCategoriasTurmas(Docente docente, Programa programa) throws NegocioException {
		
		List<DocenteTurma> turmas = getDao(DocenteTurmaDao.class).findDocenteTurmaProjetadoByDocente(0, docente.getRelacionamentoPessoa().getId(), programa.getId(), 0);
		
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

	/**
	 * Método que valida a obrigatoriedade da data de inicio do vínculo do docente ser igual ou posterior a data de inclusão da instituição de ensino no programa.
	 * @param docente
	 * @param programaIes
	 * @throws NegocioException
	 */
	private void validatePeriodoAtividadeDocenteProgramaIES(Docente docente, ProgramaInstituicaoEnsino programaIes) throws NegocioException{
		ProgramaInstituicaoEnsino pies = getGenericDao().findByPrimaryKey(programaIes);

		boolean emAssociacao = ProgramaUtil.isProgramaEmAssociacao(pies.getPrograma());
		
		if (emAssociacao){
			
			Comparator<DocenteRelacionamentoCategoria> comparadorCategorias = new Comparator<DocenteRelacionamentoCategoria>() {
				@Override
				public int compare(DocenteRelacionamentoCategoria o1, DocenteRelacionamentoCategoria o2) {
					return o1.getDtInicio().compareTo(o2.getDtInicio());
				}
			};

			DocenteRelacionamentoCategoria ultimaCategoria = Collections.max(docente.getCategorias(), comparadorCategorias);

			if(CalendarUtil.descartarHoras(ultimaCategoria.getDtInicio()).before(CalendarUtil.descartarHoras(pies.getPeriodoAtual().getDataInclusao())))
				throw new NegocioException("Para que seja possível cadastrar o docente é necessário que sua data de vínculo com o programa seja maior ou igual a "
						+ "data da associação da instituição de ensino com o programa (" + StringUtil.formataData(pies.getPeriodoAtual().getDataInclusao(), "dd/MM/yyyy") + ").");
		}
		
		
	}
	
	/**
	 * Método que realiza a alteração do docente
	 * 
	 * @param docente
	 * @param pessoaFisica
	 * @param correioEletronico
	 * @param tituloPessoaFisica
	 * @param vinculo
	 * @param docenteRelCategoria
	 * @param abreviaturas
	 * @param abreviaturasRemovidas
	 * @param orcid 
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void alteraDocente(TituloPessoaFisica tituloPessoaFisicaBase, ProgramaInstituicaoEnsino programaIes, CorreioEletronico correioEletronico, Docente docente, PessoaFisica pessoaFisica, TituloPessoaFisica tituloPessoaFisica, VinculoEmprego vinculo, List<DocenteRelacionamentoCategoria> docenteRelCategoria, List<NomeAbnt> abreviaturas, List<NomeAbnt> abreviaturasRemovidas, IdentificadorRegistrado orcid) throws DAOException, NegocioException {
		
		pessoaFisica.setCorreioEletronico(correioEletronico);
		pessoaFisica.setNomesAbreviados(abreviaturas);
		docente.setPessoaFisica(pessoaFisica);
		
		validadorDocente.validaAlteracao(docente, pessoaFisica, programaIes, orcid, vinculo, tituloPessoaFisica, tituloPessoaFisicaBase);
		docente.setProgramaInstituicaoEnsino(getGenericDao().findByPrimaryKey(programaIes));

		//Caso o relacionamento tenha mudado, é atualizado as suas referências no programa
		long idRelacionamentoAtual = docente.getRelacionamentoPessoa().getId();						
		
		atualizarDadosPessoais(tituloPessoaFisicaBase,correioEletronico, docente, pessoaFisica, tituloPessoaFisica);
		
		
		atualizarReferenciasPrograma(idRelacionamentoAtual, docente.getRelacionamentoPessoa().getId(), docente.getProgramaInstituicaoEnsino().getPrograma().getId(), 0, docente.getId(), 0, 0);
		getGenericDao().updateField(Docente.class, docente.getId(), "programaInstituicaoEnsino", docente.getProgramaInstituicaoEnsino());
		getGenericDao().updateField(Docente.class, docente.getId(), "relacionamentoPessoa", docente.getRelacionamentoPessoa());
			
		processarCategoria(docente);		

		RelacionamentoPessoa relVinculo = getGenericDao().findByPrimaryKey(docente.getRelacionamentoPessoa());
		Programa prog = getGenericDao().findByPrimaryKey(docente.getProgramaInstituicaoEnsino().getPrograma());
		
		obterVinculoEmprego(docente, vinculo, relVinculo, prog);

		salvarAbreviaturas(pessoaFisica, abreviaturas, abreviaturasRemovidas);

		validadorDocente.verificaDuplicidade(docente);
		try {
            salvarAtualizarLattes(pessoaFisica);
        } catch (Exception e) {
            log.error("Erro ao salvar atualizar lattes para o docente: " + docente.getId(), e);
        }

        Docente docenteGerenciado = daoDocente.findByIdWithMinterDinters(docente.getId());
        gerenciarAssociacoesMinterDinter(docenteGerenciado);
        
        cadastrarORCId(pessoaFisica, orcid);
        
        for (DocenteRelacionamentoCategoria categorias : docente.getCategorias()) {
			if(docente.getDrc() == null || docente.getDrc().getDtInicio().before(categorias.getDtInicio())) {
				docente.setDrc(categorias);
			}
		}
        
        ordernarCategoriasDocente(docente);
        
        if(!docente.getAssociacaoIesDocenteAtual().getDhInicio().equals(docente.getCategorias().get(0).getDtInicio())) {
        	docente.getAssociacaoIesDocenteAtual().setDhInicio(docente.getCategorias().get(0).getDtInicio());
        	update(docente.getAssociacaoIesDocenteAtual());
        }

        fecharParticipacoesProjetoPesquisaOrientacaoAlteracao(docente);
	}

	public void ordernarCategoriasDocente(Docente docente) {
		Collections.sort(docente.getCategorias(), new Comparator<DocenteRelacionamentoCategoria>() {
			@Override
			public int compare(DocenteRelacionamentoCategoria o1, DocenteRelacionamentoCategoria o2) {
				return o1.getDtInicio().compareTo(o2.getDtInicio());
			}
		});
	}
	
	/**
	 * Atualiza os dados que envolvem pessoa usando o serviço de pessoas
	 * @param correioEletronico
	 * @param docente
	 * @param pessoaFisica
	 * @param tituloPessoaFisica
	 * @throws DAOException
	 * @throws NegocioException
	 */
	private void atualizarDadosPessoais(TituloPessoaFisica tituloPessoaFisicaBase, CorreioEletronico correioEletronico, Docente docente, PessoaFisica pessoaFisica, TituloPessoaFisica tituloPessoaFisica) throws DAOException, NegocioException{
		
		docente.setRelacionamentoPessoa(obterRelacionamento(docente.getPessoa(), docente.getProgramaInstituicaoEnsino().getInstituicaoEnsino()));
		
		PessoaFisica pf = (PessoaFisica) servicoPessoa.recuperarPessoaServico(pessoaFisica.getId());

		atualizarEmails(pessoaFisica, correioEletronico);

		atualizarEndereco(pf.getEnderecosFisicos(), docente.getProgramaInstituicaoEnsino().getPrograma());

		//Pessoa, Identificadores.
		servicoPessoa.cadastrarPessoaFisica(pessoaFisica, pessoaFisica.getDsUsuarioUltimaAlteracao());

		//TITULACAO
		if (tituloPessoaFisica != null) {			
			tituloPessoaFisica.setDsUsuarioUltimaAlteracao(pessoaFisica.getDsUsuarioUltimaAlteracao());
			
			tituloPessoaFisica.setPessoaFisica(new PessoaFisica(pessoaFisica.getId()));
			InstituicaoEnsino iesTitulacao = tituloPessoaFisica.getInstituicaoEnsino();
			tituloPessoaFisica.setInstituicaoEnsino(new InstituicaoEnsino(iesTitulacao.getId()));
			
			tituloPessoaFisica.setInstituicaoEnsino(iesTitulacao);
			
			atualizarTitulo(tituloPessoaFisica);
		}
	}

	/**
	 * Atualiza Maior Titulação do Docente através do serviço Pessoa  
	 * 
	 * @param tituloPessoaFisicaBase, tituloPessoaFisica
	 * @throws NegocioException
	 */
	public void atualizarTitulo(TituloPessoaFisica tituloPessoaFisica) throws NegocioException {
		if(validadorTitulacao.isPermiteAlterarTitulacao(tituloPessoaFisica)){
			verificarTituloExterior(tituloPessoaFisica);
			servicoPessoa.cadastrarTitulo(tituloPessoaFisica);
		}
	}
    
	/**
	 * Verifica se o Título que será inserido é do exterior
	 * 
	 * @param tituloPessoaFisica
	 */
	public void verificarTituloExterior(TituloPessoaFisica tituloPessoaFisica) {
		if(!tituloPessoaFisica.getInstituicaoEnsino().getPais().getNmPais().equals("Brasil")) {
			tituloPessoaFisica.setId(0);
			tituloPessoaFisica.setIdProgramaSnpg(null);
		}
	}
	
	

	/**
	 * Verifica se foi gerado a duplicidade do registro de docente
	 * 
	 * @param idDocente
	 * @throws NegocioException 
	 * @throws DAOException 
	 */
	public void verificaDuplicidade(Docente docente) throws NegocioException, DAOException{

		//Está sendo lançado um DAO exception para ver se conseguimos identificar o problema.
		if(getDao(DocenteRelacionamentoCategoriaDao.class).existeDuplicidade(docente.getId()))
			throw new DAOException("Foi encontrado uma duplicidade de registros para o docente.");
		
		Docente dBanco = getGenericDao().findByPrimaryKey(docente);
		VinculoEmprego vinculoBanco = getDao(VinculoEmpregoDao.class).findByRelPessoaPrograma(dBanco.getRelacionamentoPessoa().getId(), docente.getProgramaInstituicaoEnsino().getPrograma().getId());
		if(ValidatorUtil.isEmpty(vinculoBanco)) {
			throw new DAOException("Não Foi encontrado um vínculo de emprego para o docente.");
		}	
	}

	/**
	 * Responsável por obter um obterDocenteRelacionamentoCategoria para o docente
	 * 
	 * @param docente
	 * @param docenteRelCategoria
	 * @throws NegocioException
	 * @throws DAOException
	 */
	private void processarCategoria(Docente docente) throws NegocioException, DAOException{		
		if(ValidatorUtil.isNotEmpty(docente.getCategoriasRemovidas())) {
			for(DocenteRelacionamentoCategoria docenteRelCategoria : docente.getCategoriasRemovidas()) {
				if(docenteRelCategoria.getId() != 0) {
					remove(docenteRelCategoria);
				}
				
			}
		}
		//daoDiscenteOrientador.clearSession();
		for(DocenteRelacionamentoCategoria docenteRelCategoria : docente.getCategorias()) {
			docenteRelCategoria.setDocente(docente);
			save(docenteRelCategoria);			
		}		
	}

	/**
	 * Responsável por obter um registro de Docente
	 * 
	 * @param docente
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	private void obterDocente(Docente docente) throws DAOException, NegocioException{

		docente.setDataCadastro(new Date());
		docente.setPrograma(docente.getProgramaInstituicaoEnsino().getPrograma());
		save(docente);
		
	}

	/**
	 * Responsável por obter um relacionamentoPessoa para o Docente
	 * 
	 * @param pessoaDocente
	 * @param pessoaIes
	 * @return
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public RelacionamentoPessoa obterRelacionamento(Pessoa pessoaDocente, Pessoa pessoaIes) throws DAOException, NegocioException{

		PapelPessoa subP = obterPapelPessoa(pessoaDocente, TipoPapelPessoa.TIPO_PAPEL_DOCENTE);
		PapelPessoa superP = obterPapelPessoa(pessoaIes, TipoPapelPessoa.TIPO_PAPEL_IES);

		RelacionamentoPessoa relPessoaDocente = daoRelPessoa.findBySubPapelSuperPapelTipoRelacinamento(subP.getId(), superP.getId(), TipoRelacionamentoPessoa.TIPO_DOCENCIA);
		if(isEmpty(relPessoaDocente)){
			relPessoaDocente = new RelacionamentoPessoa();
			relPessoaDocente.setSubPapel(subP);
			relPessoaDocente.setSuperPapel(superP);
			relPessoaDocente.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
			TipoRelacionamentoPessoa trp = new TipoRelacionamentoPessoa();
			trp.setId(TipoRelacionamentoPessoa.TIPO_DOCENCIA);
			relPessoaDocente.setTipoRelacionamento(trp);
		}
		try {
			servicoPessoa.ativarRelacionamento(relPessoaDocente);
		} catch (Exception e){
			if(e instanceof SegurancaException)
				throw e;
			
			String msg = null;
			if (e instanceof FalhaDominio)
				msg = "Não é possível realizar a ativação do relacionamento com os dados informados.";
			else if (e instanceof FalhaDeValidacao)
				msg = "Alguns dados do relacionamento estão inconsistentes.";
			else
				msg = "Erro ao ativar relacionamento.";
			
			e.printStackTrace();
			throw new NegocioException(msg,e.getCause());
		}
		return relPessoaDocente;
	}

	/**
	 * Responsável por obter um papel pessoa baseado na pessoa e o tipo do papel
	 * 
	 * @param pessoa
	 * @param idTipoPapelPessoa
	 * @return
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	private PapelPessoa obterPapelPessoa(Pessoa pessoa, long idTipoPapelPessoa) throws DAOException, NegocioException{

		PapelPessoa papel = daoPapelPessoa.findProjetadoByPessoaTipoPapel(pessoa.getId(), idTipoPapelPessoa);
		if(isEmpty(papel)){
			papel = new PapelPessoa();
			papel.setPessoa(pessoa);
			papel.setDsUsuarioUltimaAlteracao(pessoa.getDsUsuarioUltimaAlteracao());

			papel.setTipoPapel(new TipoPapelPessoa(idTipoPapelPessoa));
			papel.setNrVersao(1);

			try {
				servicoPessoa.cadastrarPapel(papel);
			} catch (Exception e){
				String msg = null;
				if (e instanceof FalhaDominio)
					msg = "Não é possível realizar o cadastro do papel com os dados informados.";
				else if (e instanceof FalhaDeValidacao)
					msg = "Alguns dados do papel estão inconsistentes.";
				else
					msg = "Erro ao cadastrar papel.";
				
				e.printStackTrace();
				throw new NegocioException(msg,e.getCause());
			}
		}

		return papel;
	}

	/**
	 * Salva ou atualiza um vínculo de emprego do Docente
	 * 
	 * @param vinculo
	 * @param relacionamento
	 * @param programa
	 * @throws NegocioException 
	 */
	private void obterVinculoEmprego(Docente docente, VinculoEmprego vinculo, RelacionamentoPessoa relacionamento, Programa programa) throws NegocioException {
		VinculoEmprego vinculoBanco = getDao(VinculoEmpregoDao.class).findByRelPessoaPrograma(relacionamento.getId(), programa.getId());

		if(isNotEmpty(vinculoBanco)) {
			vinculo.setId(vinculoBanco.getId());
		}else{

			//Cadastra um novo vínculo caso o relacionamento tenha mudado
			if(isEmpty(vinculo.getRelacionamentoPessoa()) || vinculo.getRelacionamentoPessoa().getId() != relacionamento.getId())
				vinculo.setId(0);
		}
		
		vinculo.setIdPrograma(programa.getId());
		vinculo.setRelacionamentoPessoa(relacionamento);
		if(vinculo.getTipoRegimeTrabalho() != null && vinculo.getTipoRegimeTrabalho() != '2'  && ValidatorUtil.isEmpty(vinculo.getCargaHorariaSemanal())) {
			vinculo.setCargaHorariaSemanal("40");
		}		
		
		//Categoria mais recente
		ordenarCategorias(docente.getCategorias());
		DocenteRelacionamentoCategoria drc = docente.getCategorias().get(0);
		
		vinculo.setDataFim(drc.getDtFim());
		vinculo.setInServidorAtivo('S');
		vinculo.setInServidorPublico('N');
		vinculo.setInProfessorSubstituto('N');
		vinculo.setDhUltimaAlteracao(new Date());
		vinculo.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());

		if(isEmpty(vinculo.getTipoRegimeTrabalho()) || vinculo.getTipoRegimeTrabalho().toString().equals("0"))
			vinculo.setTipoRegimeTrabalho(null);

		try {
			servicoPessoa.cadastrarVinculo(vinculo);
		} catch (Exception e){
			String msg = null;
			if (e instanceof FalhaDominio)
				msg = "Não é possível realizar o cadastro do vínculo empregatício com os dados informados.";
			else if (e instanceof FalhaDeValidacao)
				msg = "Alguns dados do vínculo estão inconsistentes.";
			else
				msg = "Erro ao cadastrar vínculo empregatício.";
			
			e.printStackTrace();
			throw new NegocioException(msg,e.getCause());
		}
	}

	/**
	 * Método responsável por obter uma pessoa para o Docente
	 * 
	 * @param identificador
	 * @param pessoaFisica
	 * @param correioEletronico
	 * @param vinculo
	 * @param tituloPessoaFisica
	 * @throws DAOException
	 * @throws NegocioException
	 */
	private void obterPessoa(IdentificadorRegistrado identificador, PessoaFisica pessoaFisica, 
			CorreioEletronico correioEletronico,VinculoEmprego vinculo, TituloPessoaFisica tituloPessoaFisica,Programa programa) throws DAOException, NegocioException{

		pessoaFisica.setNmPessoa(pessoaFisica.getNmPessoa().toUpperCase());

		//tratamento para pessoas que possuem somente ORCID
		if((pessoaFisica.getTipoIdentificador().getDsTipoIdentificador().equals("ORCID"))||
				(pessoaFisica.getTipoIdentificador().getDsTipoIdentificador().equals("Pessoa Física Estrangeira"))) {
			pessoaFisica.setTipoIdentificador(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.PESSOA_FISICA_ESTRANGEIRA));
			pessoaFisica.getPaisExpedidor().setId(251);
		}else {
			pessoaFisica.setIdentificadorRegistrado(pessoaFisica.getIdentificadorRegistrado());
			pessoaFisica.setDsIdentificadorRegistrado(pessoaFisica.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado());
			if(!ValidatorUtil.isEmpty(pessoaFisica.getIdentificadorRegistrado().getPaisExpedidor())){
				pessoaFisica.setPaisExpedidor(daoDocente.findByPrimaryKey(pessoaFisica.getIdentificadorRegistrado().getPaisExpedidor()));
			}else {
				pessoaFisica.setPaisExpedidor(pessoaFisica.getIdentificadorRegistrado().getPaisExpedidor());
				pessoaFisica.setTipoIdentificador(pessoaFisica.getIdentificadorRegistrado().getTipoIdentificadorRegistrado());

			}
		}
			
		if (pessoaFisica.getIdentificadoresRegistrados() != null) {
			for (IdentificadorRegistrado ir : pessoaFisica.getIdentificadoresRegistrados()) {
				//se a pessoa tiver cpf, o mesmo será preferencial
				if(TipoIdentificadorRegistrado.CPF == ir.getTipoIdentificadorRegistrado().getId()) {
					pessoaFisica.setDsIdentificadorRegistrado(ir.getTipoIdentificadorRegistrado().getDsTipoIdentificador());
					pessoaFisica.getIdentificadorRegistrado().setTipoIdentificadorRegistrado(ir.getTipoIdentificadorRegistrado());
					pessoaFisica.getIdentificadorRegistrado().setNumeroIdentificadorRegistrado(ir.getNumeroIdentificadorRegistrado());
					pessoaFisica.setPaisExpedidor(ir.getPaisExpedidor());
				}
			}}
		
		/*if(pessoaFisica.getId() == 0){

			pessoaFisica.setNmPessoa(pessoaFisica.getNmPessoa().toUpperCase());

			if(pessoaFisica.getIdentificadoresRegistrados() == null || pessoaFisica.getIdentificadoresRegistrados().size() == 0){
				pessoaFisica.setIdentificadoresRegistrados(new ArrayList<IdentificadorRegistrado>());
				pessoaFisica.getIdentificadoresRegistrados().add(identificador);
			}


		}else{
			Pais paisPessoa = pessoaFisica.getPais();
			pessoaFisica = (PessoaFisica) servicoPessoa.recuperarPessoaServico(pessoaFisica.getId());
			pessoaFisica.setIdentificadorRegistrado(identificador);
			pessoaFisica.setPais(paisPessoa);
			pessoaFisica.setNacionalidade(paisPessoa);
		}*/

		if(pessoaFisica.getEmails() == null)
			pessoaFisica.setEmails(new ArrayList<CorreioEletronico>());

		atualizarEmails(pessoaFisica, correioEletronico);
		atualizarEndereco(pessoaFisica.getEnderecosFisicos(), programa);

		try {
			servicoPessoa.cadastrarPessoaFisica(pessoaFisica, getUsuarioLogado().getLogin());
		} 
		catch (EJBException e) {
			log.error("Erro servicoPessoa.cadastrarPessoaFisica", e.getCause());
			ListaMensagemNegocio errors = extractCadastroPessoasError(e);
			NegocioException ne = new NegocioException(e);
			ne.getListaMensagens().addAll(errors);
			throw ne;
		}
		catch (NegocioException e) {
			log.error("Erro servicoPessoa.cadastrarPessoaFisica", e.getCause());
			throw new NegocioException(e.getListaMensagens());
		}
		catch (Exception e){
			log.error("Erro servicoPessoa.cadastrarPessoaFisica", e.getCause());
			if (e instanceof FalhaDeValidacao) {
				ListaMensagemNegocio errors = extractCadastroPessoasError(e);
				errors.addErro("Alguns dados da pessoa estão inconsistentes.");
				NegocioException ne = new NegocioException(e);
				ne.getListaMensagens().addAll(errors);
				throw ne;
			}
			else if (e instanceof FalhaDominio) {
				ListaMensagemNegocio errors = extractCadastroPessoasError(e);
				errors.addErro("Não é possível realizar o cadastro da pessoa com os dados informados.");
				NegocioException ne = new NegocioException(e);
				ne.getListaMensagens().addAll(errors);
				throw ne;
			}
			
			throw new NegocioException("Erro ao cadastrar pessoa.",e.getCause());
		}
	}
	
	/**
	 * Salva as abreviaturas de nome de Docentes
	 * @param pessoaFisica
	 * @param abreviaturas
	 * @param abreviaturasRemovidas
	 * @throws DAOException
	 */
	public void salvarAbreviaturas(PessoaFisica pessoaFisica, List<NomeAbnt> abreviaturas, List<NomeAbnt> abreviaturasRemovidas) throws DAOException{
		
		if(abreviaturasRemovidas != null){
			for(NomeAbnt n: abreviaturasRemovidas){
				if(n.getId() != 0)
					remove(n);
			}
		}
		
		if(abreviaturas != null){ 
			List<NomeAbnt> abreviaturasBanco = getDao(NomeAbntDao.class).findAllByPessoaFisica(pessoaFisica.getId());
			for (NomeAbnt abBanco : abreviaturasBanco) {
				for (NomeAbnt ab : abreviaturas) {
					if (abBanco.getId() != ab.getId() && abBanco.getNmAbreviadoAbnt().equals(ab.getNmAbreviadoAbnt())) {
						abreviaturas.remove(ab);
						break;
					}					
				}
			}
			
			abreviaturasBanco = null;
		}
		
		daoDiscenteOrientador.clearSession();

		if(abreviaturas != null){
			for(NomeAbnt n: abreviaturas){
				n.setPessoaFisica(pessoaFisica);
				n.setInPrincipal(n.isNomeAbntPrincipal() ? 'S' : 'N');

				save(n);
			}
		}
	}

	/**
	 * Método que valida as regras para persitir um Docente
	 * 
	 * @param progInst 
	 * @param pFisica 
	 * @param identificadorRegistrado 
	 * @param vinculo 
	 * @throws NegocioException 
	 */
	private void validaRegras(IdentificadorRegistrado identificadorRegistrado, PessoaFisica pessoaFisica, ProgramaInstituicaoEnsino programaInstituicaoEnsino,
							  VinculoEmprego vinculo, DocenteRelacionamentoCategoria docenteRelCategoria) throws NegocioException {

		/*
		 * Verifica se o documento não foi alterado.
		 * -Não é permitido alterar o documento.
		 * -Caso não exista, permite o cadastro.
		 * 
		 */
		List<IdentificadorRegistrado> identificadores = daoIdentificadorRegistrado.findAllIdentificadores(	identificadorRegistrado.getTipoIdentificadorRegistrado().getId(), 
				identificadorRegistrado.getNumeroIdentificadorRegistrado()); 

		IdentificadorRegistrado ident; 
		if(!isEmpty(identificadores)){
			ident = identificadores.get(0);

			if(!ident.getNumeroIdentificadorRegistrado().equals(identificadorRegistrado.getNumeroIdentificadorRegistrado())||
					ident.getTipoIdentificadorRegistrado().getId() != identificadorRegistrado.getTipoIdentificadorRegistrado().getId()){
				throw new NegocioException("Não é permitida a alteração do Documento.");
			}
		}
		
		boolean emAssociacao = programaDao.isProgramaEmAssociacao(programaInstituicaoEnsino.getPrograma().getId());

		if(pessoaFisica.getId() > 0) {
			Pessoa p = getGenericDao().findByPrimaryKey(Pessoa.class, pessoaFisica.getId());
			if(!isEmpty(p)){
				if(!p.getNmPessoa().equalsIgnoreCase(pessoaFisica.getNmPessoa())){
					throw new NegocioException("Não é possível alterar o nome de uma Pessoa já cadastrada.");
				}
			}
			
			getGenericDao().detach(p);
			
			Docente docenteFromBanco = daoDocente.findApenasUm(pessoaFisica.getId(), programaInstituicaoEnsino.getPrograma().getId());
			
			// Mesma categoria
			if (ValidatorUtil.isNotEmpty(docenteFromBanco)) {
				
				Long anoDesativacao = docenteFromBanco.anoDesativacao();
				
				//Ativo na mesma categoria
				if (ValidatorUtil.isEmpty(anoDesativacao))
					throw new NegocioException("Não é possível cadastrar o docente, pois ele já possui associação com o programa na IES  \'" + docenteFromBanco.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getCodigoNome() + "\'. ");
				else {
					if (emAssociacao)
						throw new NegocioException("Não é possível cadastrar o docente no programa, pois essa pessoa já possui um cadastro ativo/finalizado na IES \'" + docenteFromBanco.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getCodigoNome() 
							+ "\' como docente no ano " + anoDesativacao + ".");
					else
						throw new NegocioException("Não é possível cadastrar o docente no programa, pois essa pessoa já possui um cadastro finalizado como docente no ano ano " + anoDesativacao + ", no programa.");
				}
			}
			
			if (!emAssociacao) {
				Discente d = discenteDao.findSituacaoAtualDiscenteByIdPessoaIdProgramaIdDiscente(pessoaFisica.getId(), programaInstituicaoEnsino.getPrograma().getId(), 0,null);
				if (ValidatorUtil.isNotEmpty(d)) {
					if (d.getSituacaoAtual().isEntrada())
						throw new NegocioException("Não é possível realizar o cadastro, pois essa pessoa já está cadastrada como discente no programa.");
				}
			}

			validaAssociacaoPosDoc(pessoaFisica, programaInstituicaoEnsino, docenteRelCategoria);
		}
		
		if(identificadorRegistrado.getTipoIdentificadorRegistrado().isPassaporte() && !docenteRelCategoria.getCategoriaDocente().isVisitante()){
			throw new NegocioException("Apenas docentes com categoria de visitante podem ser cadastrados com tipo de documento passaporte.");
		}
		
		validaAssociacaoParticipanteExterno(pessoaFisica, programaInstituicaoEnsino, docenteRelCategoria,emAssociacao);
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
			try {
				 tiposParticipacoes = participanteDao.findListByPessoaPrograma(pessoaFisica.getId(), programaInstituicaoEnsino.getPrograma().getId());	
			} catch (NoResultException e) {
				// TODO: handle exception
			}
			
			Date dataAtual = new Date();
			
			for (ParticipanteProgramaIes p : tiposParticipacoes){ 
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

	/**
	 * Método que valida se os campos necessários para o cadastro foram informados
	 * 
	 * @param progInst 
	 * @param correioEletronico2 
	 * @param pFisica 
	 * @param identificadorRegistrado 
	 * @param docente
	 * @param pessoaFisica
	 * @param correioEletronico
	 * @param orcid 
	 * @param identificador
	 * @throws NegocioException 
	 */
	private void validaCampos(IdentificadorRegistrado identificadorRegistrado, PessoaFisica pessoaFisica, 
			CorreioEletronico correioEletronico, ProgramaInstituicaoEnsino programaInstituicaoEnsino, IdentificadorRegistrado orcid) throws NegocioException{

		/* Erro de objeto nulo */
		if(identificadorRegistrado == null || pessoaFisica == null || correioEletronico == null || programaInstituicaoEnsino == null)
			throw new NegocioException("Campo(s) de preenchimento obrigatório(s) ausente(s). ");

		if(isEmpty(programaInstituicaoEnsino.getInstituicaoEnsino()))
			throw new NegocioException(MensagensArquitetura.CAMPO_OBRIGATORIO, "Instituição de Ensino");	
		if(isEmpty(programaInstituicaoEnsino.getPrograma()))
			throw new NegocioException(MensagensArquitetura.CAMPO_OBRIGATORIO, "Programa");

		if(identificadorRegistrado != null){
			if(isEmpty(identificadorRegistrado.getTipoIdentificadorRegistrado()))
				throw new NegocioException(MensagensArquitetura.CAMPO_OBRIGATORIO, "Tipo de Documento");
			if(isEmpty(identificadorRegistrado.getNumeroIdentificadorRegistrado()))
				throw new NegocioException(MensagensArquitetura.CAMPO_OBRIGATORIO, "Número do Documento");
		}

		if(pessoaFisica != null){
			if(isEmpty(pessoaFisica.getNmPessoa()))
				throw new NegocioException(MensagensArquitetura.CAMPO_OBRIGATORIO, "Nome");
			if(isEmpty(pessoaFisica.getDtNascimento()))
				throw new NegocioException(MensagensArquitetura.CAMPO_OBRIGATORIO, "Data de Nascimento");
			if(isEmpty(pessoaFisica.getPais()))
				throw new NegocioException(MensagensArquitetura.CAMPO_OBRIGATORIO, "Nacionalidade");
			if(isEmpty(pessoaFisica.getPaisExpedidor()))
				if (isEmpty(identificadorRegistrado.getPaisExpedidor()))
					throw new NegocioException(MensagensArquitetura.CAMPO_OBRIGATORIO, "País do Documento");
				else
					pessoaFisica.setPaisExpedidor(identificadorRegistrado.getPaisExpedidor());
			if(isEmpty(pessoaFisica.getTpGenero()))
				throw new NegocioException(MensagensArquitetura.CAMPO_OBRIGATORIO, "Sexo");
			pessoaFisica.setTpPessoa('F');
		}
		
		validarORCid(orcid);

		if(correioEletronico != null){
			if(isEmpty(correioEletronico.getDsCorreioEletronico()))
				throw new NegocioException(MensagensArquitetura.CAMPO_OBRIGATORIO, "E-mail");
		}
	}

	private void validarORCid(IdentificadorRegistrado orcid) throws NegocioException {
		if (orcid != null && orcid.getId() == 0 && ValidatorUtil.isNotEmpty(orcid.getNumeroIdentificadorRegistrado()) 
				&& !ValidatorUtil.isORCIdValido(orcid.getNumeroIdentificadorRegistrado())) {
			throw new NegocioException(MensagensArquitetura.CAMPO_INVALIDO, "ORCid");
		}
	}

	/**
	 * Método que remove o Docente
	 * @param docente
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void removerDocente(Docente docente) throws DAOException, NegocioException{

		
		validadorDocente.validaRemocaoDocente(docente);

		removerDependenciasDocente(docente.getId());

		try {
			remove(docente);
			
			removerVinculoDocente(docente.getRelacionamentoPessoa().getId(), docente.getPrograma().getId());
		} catch (Exception e) {
			if (e.getMessage().contains("campo=constraintViolation") || e.getMessage().contains("org.hibernate.exception.ConstraintViolationException"))
				throw new NegocioException("O docente selecionado não pode ser removido, pois possui associação com outros registros e/ou aplicações da CAPES, tais como: Editais, Processos no SISUAB ou vínculo com projetos PCI.");
			else
				throw e;
		}

	}
	
	/**
	 * Remove todas as dependências de um docente
	 * @param idDocente
	 * @throws DAOException
	 */
	private void removerDependenciasDocente(long idDocente) throws DAOException{

		List<QuantitativoDocente> quantitativos =  daoQuantitativo.findProjetadoByDocenteCalendario(idDocente, null, null);
		for(QuantitativoDocente q :quantitativos){
			remove(q);
		}
		
		List<DocenteAfastamento> afastamentos = daoDocenteAfastamento.findProjetadoByDocente(idDocente);
		for(DocenteAfastamento a : afastamentos){
			remove(a);
		}
		
		List<DocenteRelacionamentoCategoria> categorias = daoDocenteRelCategoria.findByDocenteAno(idDocente, 0, false);
		for(DocenteRelacionamentoCategoria c : categorias){
			remove(c);
		}
		
		daoDocente.updateField(Docente.class,idDocente, "associacaoIesDocenteAtual.id", null);
		
		List<DocenteIes> docenteIes = daoDocente.findAllByDocente(idDocente);
		for(DocenteIes docenteIesTransferencia : docenteIes){
			remove(docenteIesTransferencia);
		}
		
	}

	/**
	 * Remove o vínculo do docente
	 * @param idRelacionamento
	 * @param idPrograma
	 */
	private void removerVinculoDocente(long idRelacionamento, long idPrograma) {
		VinculoEmprego vinculo = getDao(VinculoEmpregoDao.class).findByRelPessoaPrograma(idRelacionamento, idPrograma);
		if(vinculo != null){
			servicoPessoa.removerVinculo(vinculo);
		}
	}

	/**
	 * Responsável por validar se é permitido a remoção do Docente
	 * 
	 * @param idPessoa
	 * @param idCalendario
	 * @param progIes
	 * @throws DAOException
	 * @throws NegocioException
	 */
	private void validateRemocao(long idDocente, long idPessoa, long idRelacionamento, ProgramaInstituicaoEnsino progIes) throws DAOException, NegocioException{

		ListaMensagemNegocio erros = new ListaMensagemNegocio();

		if(isNotEmpty(daoDiscenteOrientador.findByRelacionamentoPrograma(idRelacionamento, 0, progIes.getPrograma().getId()))) 
			erros.addErro("O docente não pôde ser removido, pois o docente possui orientação associada com algum discente no programa no ano atual ou em outros anos.");			

		if(!isEmpty(daoCoorPrograma.findCoordenadorProgramaVigenteByProgramaIes(progIes.getPrograma().getId(), progIes.getInstituicaoEnsino().getId(), idPessoa))) 
			erros.addErro("Não é possível remover o docente, pois o mesmo é Coordenador de Programa.");			

		if(ValidatorUtil.isNotEmpty(daoAutorProducao.findByRelacionamentoPrograma(idRelacionamento, progIes.getPrograma().getId())))
			erros.addErro("O docente não pôde ser removido, pois possui referência com alguma produção intelectual no ano atual ou em outros anos.");			

		if(getDao(MembroProjetoDao.class).findQtdParticipacaoByCategoriaPrograma(0, idDocente, 0, 0, 0) > 0)
			erros.addErro("O docente não pôde ser removido, pois possui referência(s) com projeto(s) de pesquisa no ano atual ou em outros anos.");			

		if(getDao(BancaExaminadoraDao.class).findQtdParticipacaoByCategoriaPrograma(0, idDocente, 0, 0, 0) > 0)
			erros.addErro("O docente não pôde ser removido, pois possui referência com alguma banca examinadora no ano atual ou em outros anos.");			

		if(getDao(DocenteTurmaDao.class).findQtdParticipacaoByCategoriaPrograma(0, 0, idDocente, 0, 0) > 0)
			erros.addErro("O docente não pôde ser removido, pois possui referência(s) com turma(s) no programa no ano atual ou em outros anos.");			

		if( ! erros.isEmpty()) 
			throw new NegocioException(erros);
	}
//
//	@AcessoPermitido
//	public void vincular(Docente docente) throws DAOException, NegocioException {
//
//		VinculoEmprego vinculo = getDao(VinculoEmpregoDao.class).findByRelPessoaPrograma(docente.getRelacionamentoPessoa().getId(), docente.getPrograma().getId());
//		//Se é null então é vinculação do docente
//		Date dataAtual = new Date();
//		if (dtFimVinculo == null) {
//
//			validaAssociacaoParticipanteExterno(docente.getPessoaFisica(), docente.getProgramaInstituicaoEnsino(), docente.getDrc(), ProgramaUtil.isProgramaEmAssociacao(docente.getProgramaInstituicaoEnsino().getPrograma()));
//			validaAssociacaoPosDoc(docente.getPessoaFisica(), docente.getProgramaInstituicaoEnsino(), docente.getDrc());
//
//			DocenteRelacionamentoCategoria ultimaCategoria = getDao(DocenteRelacionamentoCategoriaDao.class).findUltimoByDocente(docente.getId());
//			
//			if(isNotEmpty(ultimaCategoria)){
//				DocenteRelacionamentoCategoria docenteNovaCategria = new DocenteRelacionamentoCategoria();
//				docenteNovaCategria.setDocente(docente);
//				docenteNovaCategria.setCategoriaDocente(ultimaCategoria.getCategoriaDocente());
//				docenteNovaCategria.setCargaHorariaSemanal(ultimaCategoria.getCargaHorariaSemanal());
//				docenteNovaCategria.setDtInicio(dataAtual);
//				docente.getCategorias().add(docenteNovaCategria);
//	
//				processarCategoria(docente);
//			}
//		}else{
//			//Se não é null, então é desvinculação
//			validateDesvinculacaoDocente(docente, dtFimVinculo);
//			fecharCategoriasDocente(docente, dtFimVinculo);
//			fecharParticipacoesProjetoPesquisa(docente, dtFimVinculo);
//			
//		}
//		//Atualiza o vinculo emprego do docente
//		vinculo.setDataFim(dtFimVinculo);
//		if(!CalendarUtil.isOrdemTemporal(vinculo.getDataInicio(), vinculo.getDataFim(), true))
//			vinculo.setDataInicio(vinculo.getDataFim());
//		servicoPessoa.cadastrarVinculo(vinculo);
//		
//	}
//	
//	@AcessoPermitido
//	public void desvincular(Docente docente) throws DAOException, NegocioException {
//		VinculoEmprego vinculo = getDao(VinculoEmpregoDao.class).findByRelPessoaPrograma(docente.getRelacionamentoPessoa().getId(), docente.getPrograma().getId());
//		
//		//Se não é null, então é desvinculação
//		validateDesvinculacaoDocente(docente, docente.getVinculoAtual().getDataFim());
//		fecharCategoriasDocente(docente, docente.getVinculoAtual().getDataFim());
//		fecharParticipacoesProjetoPesquisa(docente, docente.getVinculoAtual().getDataFim());
//		
//		//Atualiza o vinculo emprego do docente
//		vinculo.setDataFim(docente.getVinculoAtual().getDataFim());
//		
//		servicoPessoa.cadastrarVinculo(vinculo);
//	}
	
	/**
	 * Responsável por atualizar o vinculo do Docente
	 * 
	 * @param vinculo
	 * @throws DAOException 
	 * @throws NegocioException
	 */
	@AcessoPermitido
	public void atualizarVinculo(Docente docente, Date dtInicioVinculo, Date dtFimVinculo, CategoriaDocente categoria) throws DAOException, NegocioException {
		
		if (dtInicioVinculo != null && categoria == null)
			throw new NegocioException("Categoria do Docente: Campo obrigatório.");
		
		if (dtFimVinculo == null) {

			validaAssociacaoParticipanteExterno(docente.getPessoaFisica(), docente.getProgramaInstituicaoEnsino(), docente.getDrc(), ProgramaUtil.isProgramaEmAssociacao(docente.getProgramaInstituicaoEnsino().getPrograma()));
			validaAssociacaoPosDoc(docente.getPessoaFisica(), docente.getProgramaInstituicaoEnsino(), docente.getDrc());

			DocenteRelacionamentoCategoria ultimaCategoria = getDao(DocenteRelacionamentoCategoriaDao.class).findUltimoByDocente(docente.getId());
			getGenericDao().detach(ultimaCategoria);
			if(isNotEmpty(ultimaCategoria)){
				DocenteRelacionamentoCategoria docenteNovaCategria = new DocenteRelacionamentoCategoria();
				docenteNovaCategria.setDocente(docente);
				docenteNovaCategria.setCategoriaDocente(categoria != null ? categoria : ultimaCategoria.getCategoriaDocente());
				docenteNovaCategria.setCargaHorariaSemanal(ultimaCategoria.getCargaHorariaSemanal());
				docenteNovaCategria.setDtInicio(dtInicioVinculo);
				docente.getCategorias().add(docenteNovaCategria);
	
				processarCategoria(docente);
			}
		}else{
			//Se não é null, então é desvinculação
			
			for (DocenteRelacionamentoCategoria categorias : docente.getCategorias()) {
				if(docente.getDrc() == null || docente.getDrc().getDtInicio().before(categorias.getDtInicio())) {
					docente.setDrc(categorias);
				}
			}
			
			validateDesvinculacaoDocente(docente, dtFimVinculo);
			fecharCategoriasDocente(docente, dtFimVinculo);
			fecharParticipacoesProjetoPesquisa(docente, docente.getDrc().getDtInicio(), dtFimVinculo);
			
		}
		//Atualiza o vinculo emprego do docente
		VinculoEmprego vinculo = getDao(VinculoEmpregoDao.class).findByRelPessoaPrograma(docente.getRelacionamentoPessoa().getId(), docente.getPrograma().getId());
		vinculo.setDataFim(dtFimVinculo);
		if(!CalendarUtil.isOrdemTemporal(vinculo.getDataInicio(), vinculo.getDataFim(), true))
			vinculo.setDataInicio(vinculo.getDataFim());
		
		docente.setRelacionamentoPessoa(getGenericDao().findByPrimaryKey(docente.getRelacionamentoPessoa()));
		obterVinculoEmprego(docente, vinculo, docente.getRelacionamentoPessoa(), docente.getPrograma());
	}

	private void validateVinculosDocente(Docente docente) throws NegocioException {
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		List<Orientacao> orientacoes = getDao(OrientacaoDao.class).findOrientacaoByCategoriaPrograma(docente.getId(), 0, 0, docente.getPrograma().getId(), null);
		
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
		
		List<MembroProjeto> projetos = getDao(MembroProjetoDao.class).findByProgramaDocente(docente.getId(), docente.getPrograma().getId());
		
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
	
	/**
	 * Valida a desvinculação de um docente
	 * @param partProgIes
	 * @param programa
	 * @throws DAOException
	 * @throws NegocioException
	 */
	private void validateDesvinculacaoDocente(Docente docente, Date dataDesvinculo) throws DAOException, NegocioException {
		ListaMensagemNegocio erros = new ListaMensagemNegocio();

		if(daoAutorProducao.existeAutorAlgumaProducao(docente.getRelacionamentoPessoa().getPessoa().getId(), docente.getPrograma().getId(),dataDesvinculo)) 			
			erros.addErro("O docente não pôde ser desvinculado na data informada, pois possui referência com alguma produção intelectual com data posterior a informada.");			

		if(getDao(BancaExaminadoraDao.class).findQtdParticipacaoByCategoriaProgramaDataVerificacao(0, docente.getId(), 0, 0, dataDesvinculo) > 0)
			erros.addErro("O docente não pôde ser desvinculado na data informada, pois ele possui referência(s) com banca(s) de trabalho de conclusão com data posterior a informada.");
		
		if(!validatePeriodoConcomitanteOrientacao(docente, dataDesvinculo)) {
			erros.addErro("O docente não pode ser desvinculado na data informada, pois possui referência(s) em orientação(ões) com data inicial maior que a data fim do vínculo informada.");
		}
		
		if(!validatePeriodoConcomitanteProjeto(docente, dataDesvinculo)) {
			erros.addErro("O docente não pode ser desvinculado na data informada, pois possui referência(s) em projetos de pesquisa com data inicial maior que a data fim do vínculo informada.");
		}

//		if(getDao(MembroProjetoDao.class).findQtdParticipacaoByCategoriaPrograma(0, docente.getId(), 0, 0, 0, dataDesvinculo) > 0)
//			erros.addErro("O docente não pôde ser desvinculado, pois ele possui referência(s) em projeto(s) de pesquisa com data posterior à informada.");			
		
		if(getDao(DocenteTurmaDao.class).findQtdParticipacaoByCategoriaPrograma(0, 0, docente.getId(), 0, 0, CalendarUtil.getAno(dataDesvinculo), false) > 0)
			erros.addErro("O docente possui vínculo(s) em turmas de anos diferentes do seu período de atuação no programa. Faça essa correção antes de realizar outras alterações no cadastro do docente.");
		

//		if(getDao(OrientacaoDao.class).findQntOrientacaoByCategoriaPrograma(docente.getId(), 0, 0, docente.getPrograma().getId(), dataDesvinculo) > 0)
//			erros.addErro("O docente não pôde ser desvinculado, pois ele possui referência(s) em orientação(ões) com data posterior à informada.");		
//		
		if( ! erros.isEmpty()) 
			throw new NegocioException(erros);
	}
	
	/**
	 * Fecha as categorias do docente passando a data de fim de vinculo
	 * @param docente
	 * @param dtFimVinculo
	 * @throws DAOException
	 */
	private void fecharCategoriasDocente(Docente docente, Date dtFimVinculo) throws DAOException {
		List<DocenteRelacionamentoCategoria> categorias = getDao(DocenteRelacionamentoCategoriaDao.class).findByDocenteAno(docente.getId(), 0, false);
		if(isNotEmpty(categorias)){
			for(DocenteRelacionamentoCategoria drc : categorias) {
				if(isEmpty(drc.getDtFim()) || !CalendarUtil.isOrdemTemporal(drc.getDtFim(), dtFimVinculo, true)) {
					drc.setDtFim(dtFimVinculo);
					
					//Se o INÍCIO ficou maior que o FIM, então ambos devem ser iguais
					if(!CalendarUtil.isOrdemTemporal(drc.getDtInicio(), drc.getDtFim(), true))
						drc.setDtInicio(drc.getDtFim());
					
					update(drc);
				}
			}
		}
	}
	
	/**
	 * Ordena as situações pela data de início
	 * @param categorias
	 */
	private void ordenarCategorias(List<DocenteRelacionamentoCategoria> categorias) {		
		Collections.sort(categorias, new Comparator<Object>() {			
			public int compare(Object obj1, Object obj2) {				
				DocenteRelacionamentoCategoria drc1 = (DocenteRelacionamentoCategoria) obj1;
				DocenteRelacionamentoCategoria drc2 = (DocenteRelacionamentoCategoria) obj2;				
				return (drc2.getDtInicio().compareTo(drc1.getDtInicio()));
			}
		});		
	}
	
	private void salvarAtualizarLattes(Pessoa pessoa){
		processadorLattes.cadastrar(pessoa);
	}
	
	public Map<Docente,Docente> migraDocente(List<Docente> docentes, Map<ProgramaInstituicaoEnsino,ProgramaInstituicaoEnsino> programaIesDePara, 
			Map<RelacionamentoPessoa, RelacionamentoPessoa> relacionamentoDePara, Programa programaOrigem, Programa programaDestino, 
			Date dataReferencia) throws NegocioException{
		
		if (relacionamentoDePara == null)
			relacionamentoDePara = new HashMap<>();
		
		if (ValidatorUtil.isEmpty(docentes))
			throw new NegocioException("Não foram informados docentes para migração.");
		
		List<Docente> docentesBD = getGenericDao().findByField(Docente.class, "programa.id", programaOrigem.getId());
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		for (Docente docente : docentes){
			
			if (!docentesBD.contains(docente))
				erros.addErro("O docente "+docente.getDescricaoDocente()+" não pertence ao programa "+programaOrigem.getDescricao()+".");
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
		Map<Docente,Docente> docenteDePara = new HashMap<>();
		
		for (Docente docente : docentesBD){
			
			try {
				if (docentes.contains(docente)){
					Docente novoDocente = CloneUtil.clone(docente);
					novoDocente.setId(0);
					novoDocente.setPrograma(programaDestino);
					novoDocente.setProgramaInstituicaoEnsino(programaIesDePara.get(docente.getProgramaInstituicaoEnsino()));
					novoDocente.setCategorias(new ArrayList<DocenteRelacionamentoCategoria>());
					novoDocente.setQuantitativosDocente(new ArrayList<QuantitativoDocente>());
					novoDocente.setAfastamentos(new ArrayList<DocenteAfastamento>());
					
					RelacionamentoPessoa novoRelacionamento = obterRelacionamento(docente.getPessoa(), programaIesDePara.get(docente.getProgramaInstituicaoEnsino()).getInstituicaoEnsino());
					novoDocente.setRelacionamentoPessoa(novoRelacionamento);
					
					obterDocente(novoDocente);
					
					for (DocenteRelacionamentoCategoria categoria : docente.getCategorias()){
						getGenericDao().detach(categoria);
						
						DocenteRelacionamentoCategoria novaCategoria = CloneUtil.clone(categoria);
						novaCategoria.setId(0);
						novaCategoria.setDocente(novoDocente);			
						
						novoDocente.getCategorias().add(novaCategoria);
					}
					save(novoDocente.getCategorias());
					
					if (ValidatorUtil.isNotEmpty(docente.getQuantitativosDocente())){
						List<QuantitativoDocente> quantitativoDocentes = new ArrayList<>();
						for (QuantitativoDocente quantitativo : docente.getQuantitativosDocente()){
							QuantitativoDocente novoQuantitativo = CloneUtil.clone(quantitativo);
							novoQuantitativo.setId(0);
							novoQuantitativo.setDocente(novoDocente);
							
							quantitativoDocentes.add(novoQuantitativo);
						}
						processadorQuantitativo.save(quantitativoDocentes);
					}
					
					if (ValidatorUtil.isNotEmpty(docente.getAfastamentos())){
						List<DocenteAfastamento> docenteAfastamentos = new ArrayList<>();
						for (DocenteAfastamento afastamento : docente.getAfastamentos()){
							DocenteAfastamento novoAfastamento = CloneUtil.clone(afastamento);
							novoAfastamento.setId(0);
							novoAfastamento.setDocente(novoDocente);
							
							docenteAfastamentos.add(novoAfastamento);
						}
						processadorAfastamento.save(docenteAfastamentos);
					}
					
					fecharCategoriasDocente(docente, dataReferencia);
					
					relacionamentoDePara.put(docente.getRelacionamentoPessoa(), novoRelacionamento);
					docenteDePara.put(docente, novoDocente);
					
				}
			} catch (Exception e) {
				NegocioException ex = new NegocioException("Ocorreu um erro ao salvar o docente "+docente.getDescricaoDocente()+" migradas.", e);
				if (e instanceof NegocioException)
					ex.getListaMensagens().addAll((((NegocioException) e).getListaMensagens()));
				
				throw ex;
			}
		}
		
		return docenteDePara;
			
	}
	
	public Map<Docente,Docente> migraDocente(List<Docente> docentes, Map<ProgramaInstituicaoEnsino,ProgramaInstituicaoEnsino> programaIesDePara, 
			Map<RelacionamentoPessoa, RelacionamentoPessoa> relacionamentoDePara, Programa programaOrigem, Programa programaDestino, 
			Date dataReferencia, StatusMigracaoNotificacao status, Map<Curso, Curso> cursoDePara) throws NegocioException{
		
		if (relacionamentoDePara == null)
			relacionamentoDePara = new HashMap<>();
		
		if (ValidatorUtil.isEmpty(docentes))
			throw new NegocioException("Não foram informados docentes para migração.");
		
		List<Docente> docentesBD = getGenericDao().findByField(Docente.class, "programa.id", programaOrigem.getId());
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		for (Docente docente : docentes){
			
			if (!docentesBD.contains(docente))
				erros.addErro("O docente "+docente.getDescricaoDocente()+" não pertence ao programa "+programaOrigem.getDescricao()+".");
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
		Map<Docente,Docente> docenteDePara = new HashMap<>();
		
		List<Curso> cursos = new ArrayList<>();
		
		for(Curso c : cursoDePara.keySet())
			if(c.getInicioFuncionamento() != null)
				cursos.add(c);
		
		Collections.sort(cursos, new Comparator<Curso>() {
			@Override
			public int compare(Curso o1, Curso o2) {
				return o1.getInicioFuncionamento().compareTo(o2.getInicioFuncionamento());
			}
		});
		
		for (Docente docente : docentesBD){
			
			try {
				if (docentes.contains(docente)){
					Docente novoDocente = CloneUtil.clone(docente);
					novoDocente.setId(0);
					novoDocente.setPrograma(programaDestino);
					novoDocente.setProgramaInstituicaoEnsino(programaIesDePara.get(docente.getProgramaInstituicaoEnsino()));
					novoDocente.setCategorias(new ArrayList<DocenteRelacionamentoCategoria>());
					novoDocente.setQuantitativosDocente(new ArrayList<QuantitativoDocente>());
					novoDocente.setAfastamentos(new ArrayList<DocenteAfastamento>());
					novoDocente.setAssociacaoDocenteMinterDinters(new ArrayList<AssociacaoDocenteMinterDinter>());
					novoDocente.setAssociacoesDocente(new ArrayList<DocenteIes>());
					
					RelacionamentoPessoa novoRelacionamento = obterRelacionamento(docente.getPessoa(), programaIesDePara.get(docente.getProgramaInstituicaoEnsino()).getInstituicaoEnsino());
					novoDocente.setRelacionamentoPessoa(novoRelacionamento);
					
					obterDocente(novoDocente);
					
					ordernarCategoriasDocente(docente);
					DocenteRelacionamentoCategoria maiorCategoria = docente.getCategorias().get(docente.getCategorias().size() -1);
					maiorCategoria.setDtInicio(cursos.get(0).getInicioFuncionamento());
					
					docente.setCategorias(new ArrayList<DocenteRelacionamentoCategoria>());
					docente.getCategorias().add(maiorCategoria);
					
					for (DocenteRelacionamentoCategoria categoria : docente.getCategorias()){
						getGenericDao().detach(categoria);
						
						DocenteRelacionamentoCategoria novaCategoria = CloneUtil.clone(categoria);
						novaCategoria.setId(0);
						novaCategoria.setDocente(novoDocente);			
						
						novoDocente.getCategorias().add(novaCategoria);
					}
					save(novoDocente.getCategorias());
					
					obterDocenteIes(novoDocente, novoRelacionamento);
					
					if (ValidatorUtil.isNotEmpty(docente.getQuantitativosDocente())){
						List<QuantitativoDocente> quantitativoDocentes = new ArrayList<>();
						for (QuantitativoDocente quantitativo : docente.getQuantitativosDocente()){
							QuantitativoDocente novoQuantitativo = CloneUtil.clone(quantitativo);
							novoQuantitativo.setId(0);
							novoQuantitativo.setDocente(novoDocente);
							
							quantitativoDocentes.add(novoQuantitativo);
						}
						processadorQuantitativo.save(quantitativoDocentes);
					}
					
					if (ValidatorUtil.isNotEmpty(docente.getAfastamentos())){
						List<DocenteAfastamento> docenteAfastamentos = new ArrayList<>();
						for (DocenteAfastamento afastamento : docente.getAfastamentos()){
							DocenteAfastamento novoAfastamento = CloneUtil.clone(afastamento);
							novoAfastamento.setId(0);
							novoAfastamento.setDocente(novoDocente);
							
							docenteAfastamentos.add(novoAfastamento);
						}
						processadorAfastamento.save(docenteAfastamentos);
					}
					
					fecharCategoriasDocente(docente, dataReferencia);
					
					relacionamentoDePara.put(docente.getRelacionamentoPessoa(), novoRelacionamento);
					docenteDePara.put(docente, novoDocente);
					
					if (status != null)
						status.notificaValorStatusMigracao(Docente.class, docente.getId(), novoDocente.getId());
				}
			} catch (Exception e) {
				NegocioException ex = new NegocioException("Ocorreu um erro ao salvar o docente "+docente.getDescricaoDocente()+" migradas.", e);
				if (e instanceof NegocioException)
					ex.getListaMensagens().addAll((((NegocioException) e).getListaMensagens()));
				
				throw ex;
			}
		}
		
		return docenteDePara;
			
	}
	
	public Map<Docente,Docente> fundiDocente(List<Docente> docentes, Map<ProgramaInstituicaoEnsino,ProgramaInstituicaoEnsino> programaIesDePara, 
			Map<RelacionamentoPessoa, RelacionamentoPessoa> relacionamentoDePara, Programa programaOrigem, Programa programaDestino, 
			Date dataReferencia, StatusMigracaoNotificacao status, Map<Curso, Curso> cursoDePara) throws NegocioException{
		
		if (relacionamentoDePara == null)
			relacionamentoDePara = new HashMap<>();
		
		if (ValidatorUtil.isEmpty(docentes))
			throw new NegocioException("Não foram informados docentes para migração.");
		
		List<Docente> docentesBD = getGenericDao().findByField(Docente.class, "programa.id", programaOrigem.getId());
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		for (Docente docente : docentes){
			
			if (!docentesBD.contains(docente))
				erros.addErro("O docente "+docente.getDescricaoDocente()+" não pertence ao programa "+programaOrigem.getDescricao()+".");
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
		Map<Docente,Docente> docenteDePara = new HashMap<>();
		
		List<Docente> docentesDestino = getDao(DocenteDao.class).findGeral(0, programaDestino.getId(), null, null, 0, null, null, false);
		getGenericDao().refresh(programaDestino);
		
		List<Curso> cursos = new ArrayList<>();
		
		for(Curso c : cursoDePara.values())
			if(c.getInicioFuncionamento() != null)
				cursos.add(c);
		
		Collections.sort(cursos, new Comparator<Curso>() {
			@Override
			public int compare(Curso o1, Curso o2) {
				return o1.getInicioFuncionamento().compareTo(o2.getInicioFuncionamento());
			}
		});
		
		for (Docente docente : docentesBD){
			
			try {
				if (docentes.contains(docente)){
					
					for (Docente docenteDestino : docentesDestino){
						if (docenteDestino.getPessoa().equals(docente.getPessoa())){
							relacionamentoDePara.put(docente.getRelacionamentoPessoa(), docenteDestino.getRelacionamentoPessoa());
							docenteDePara.put(docente, docenteDestino);

							if (status != null)
								status.notificaValorStatusMigracao(Docente.class, docente.getId(), docenteDestino.getId());
							
							break;
						}
					}
					
					if (!docenteDePara.containsKey(docente)){
						
						Docente novoDocente = CloneUtil.clone(docente);
						novoDocente.setId(0);
						novoDocente.setPrograma(programaDestino);
						novoDocente.setProgramaInstituicaoEnsino(programaIesDePara.get(docente.getProgramaInstituicaoEnsino()));
						
						novoDocente.getProgramaInstituicaoEnsino().setPrograma(programaDestino);
						
						novoDocente.setCategorias(new ArrayList<DocenteRelacionamentoCategoria>());
						novoDocente.setQuantitativosDocente(new ArrayList<QuantitativoDocente>());
						novoDocente.setAfastamentos(new ArrayList<DocenteAfastamento>());
						novoDocente.setAssociacaoDocenteMinterDinters(new ArrayList<AssociacaoDocenteMinterDinter>());
						novoDocente.setAssociacoesDocente(new ArrayList<DocenteIes>());
						
						RelacionamentoPessoa novoRelacionamento = obterRelacionamento(docente.getPessoa(), programaIesDePara.get(docente.getProgramaInstituicaoEnsino()).getInstituicaoEnsino());
						novoDocente.setRelacionamentoPessoa(novoRelacionamento);
						
						obterDocente(novoDocente);
						
						ordernarCategoriasDocente(docente);
						DocenteRelacionamentoCategoria maiorCategoria = docente.getCategorias().get(docente.getCategorias().size() -1);
						maiorCategoria.setDtInicio(cursos.get(0).getInicioFuncionamento());
						
						docente.setCategorias(new ArrayList<DocenteRelacionamentoCategoria>());
						docente.getCategorias().add(maiorCategoria);
						
						for (DocenteRelacionamentoCategoria categoria : docente.getCategorias()){
							getGenericDao().detach(categoria);
							if (MigracaoProgramaHelper.isDataReferenciaNoPeriodo(dataReferencia, categoria.getDtInicio(), categoria.getDtFim())){
								DocenteRelacionamentoCategoria novaCategoria = CloneUtil.clone(categoria);
								novaCategoria.setId(0);
								novaCategoria.setDocente(novoDocente);
								
								novoDocente.getCategorias().add(novaCategoria);
							}
						}
						save(novoDocente.getCategorias());
						
						obterDocenteIes(novoDocente, novoRelacionamento);
						
						if (ValidatorUtil.isNotEmpty(docente.getQuantitativosDocente())){
							List<QuantitativoDocente> quantitativoDocentes = new ArrayList<>();
							for (QuantitativoDocente quantitativo : docente.getQuantitativosDocente()){
								QuantitativoDocente novoQuantitativo = CloneUtil.clone(quantitativo);
								novoQuantitativo.setId(0);
								novoQuantitativo.setDocente(novoDocente);
								
								quantitativoDocentes.add(novoQuantitativo);
							}
							processadorQuantitativo.save(quantitativoDocentes);
						}
						
						if (ValidatorUtil.isNotEmpty(docente.getAfastamentos())){
							List<DocenteAfastamento> docenteAfastamentos = new ArrayList<>();
							for (DocenteAfastamento afastamento : docente.getAfastamentos()){
								DocenteAfastamento novoAfastamento = CloneUtil.clone(afastamento);
								novoAfastamento.setId(0);
								novoAfastamento.setDocente(novoDocente);
								
								docenteAfastamentos.add(novoAfastamento);
							}
							processadorAfastamento.save(docenteAfastamentos);
						}
						
						fecharCategoriasDocente(docente, dataReferencia);
						
						relacionamentoDePara.put(docente.getRelacionamentoPessoa(), novoRelacionamento);
						docenteDePara.put(docente, novoDocente);

						if (status != null)
							status.notificaValorStatusMigracao(Docente.class, docente.getId(), novoDocente.getId());
					}
				}
			} catch (Exception e) {
				NegocioException ex = new NegocioException("Ocorreu um erro ao salvar a fusão do docente "+docente.getDescricaoDocente()+".", e);
				if (e instanceof NegocioException)
					ex.getListaMensagens().addAll((((NegocioException) e).getListaMensagens()));
				
				throw ex;
			}
		}
		
		return docenteDePara;
			
	}
	
	/**
	 * Fecha participações em projetos de pesquisa e orientações do docente passando a data de fim de vinculo
	 * @param docente
	 * @param dtFimVinculo
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	private void fecharParticipacoesProjetoPesquisa(Docente docente, Date dtInicioVinculo, Date dtFimVinculo) throws DAOException, NegocioException {
		
		List<MembroProjeto> projetos = getDao(MembroProjetoDao.class).findByProgramaDocente(docente.getId(), docente.getPrograma().getId());
		List<Orientacao> orientacoes = getDao(OrientacaoDao.class).findOrientacaoByCategoriaPrograma(docente.getId(), 0, 0, docente.getPrograma().getId(), dtFimVinculo);

		if (isNotEmpty(projetos)) {
			for (MembroProjeto membro : projetos) {
				if (membro.getDataFim() == null && (!dtFimVinculo.before(membro.getDataInicio()))) {
					membro.setDataFim(dtFimVinculo);
					daoDocente.updateField(MembroProjeto.class, membro.getId(), "dataFim", dtFimVinculo);
				}
			}
		}
		
		if (isNotEmpty(orientacoes)) {
			for (Orientacao orientacao : orientacoes) {
				if (orientacao.getFim() == null && (!dtFimVinculo.before(orientacao.getInicio()))) {
					orientacao.setFim(dtFimVinculo);
					daoDocente.updateField(Orientacao.class, orientacao.getId(), "fim", dtFimVinculo);
				}
			}
		}
	}

	private boolean validatePeriodoConcomitanteOrientacao(Docente docente, Date dataDesvinculo) {
		
		List<Orientacao> orientacoes = getDao(OrientacaoDao.class).findOrientacaoByCategoriaPrograma(docente.getId(), 0, 0, docente.getPrograma().getId(), null);
		
		for (Orientacao orientacao : orientacoes) {
			if(orientacao.getInicio().after(dataDesvinculo) || (orientacao.getFim() != null && orientacao.getFim().after(dataDesvinculo)))
				return false;
		}
			return true;
	}

	private boolean validatePeriodoConcomitanteProjeto(Docente docente, Date dataDesvinculo) throws NegocioException {
		
		List<MembroProjeto> projetos = getDao(MembroProjetoDao.class).findByProgramaDocente(docente.getId(), docente.getPrograma().getId());
		
    	for (MembroProjeto membro : projetos) {
    		if(membro.getDataInicio().after(dataDesvinculo) || (membro.getDataFim() != null && membro.getDataFim().after(dataDesvinculo)))
    			return false;
    	}
    	return true;
	}

	private void fecharParticipacoesProjetoPesquisaOrientacaoAlteracao(Docente docente) throws NegocioException, DAOException {
		
		List<MembroProjeto> projetos = getDao(MembroProjetoDao.class).findByProgramaDocente(docente.getId(), docente.getPrograma().getId());
		List<Orientacao> orientacoes = getDao(OrientacaoDao.class).findOrientacaoByCategoriaPrograma(docente.getId(), 0, 0, docente.getPrograma().getId(), null);

		List<Pair<Date, Date>> datas = new ArrayList<>();
		
		for(DocenteRelacionamentoCategoria vinculo : docente.getCategorias()) {
			datas.add(new Pair<Date, Date>(vinculo.getDtInicio(), vinculo.getDtFim()));
		}
		
		List<Pair<Date, Date>> datasValidacao = PeriodoUtil.getPeriodoContinuo(datas);
		
		if (isNotEmpty(projetos)) {
			for (MembroProjeto membro : projetos) {
				//boolean fechar = false;
				for(Pair<Date, Date> categoria : datasValidacao) {					
					if (membro.getDataFim() == null && (categoria.getSecond() != null && !categoria.getSecond().before(membro.getDataInicio())) && !categoria.getFirst().after(membro.getDataInicio())) {
						membro.setDataFim(categoria.getSecond());						
						daoDocente.updateField(MembroProjeto.class, membro.getId(), "dataFim", categoria.getSecond());
						break;
					}
				}
			}
		}
		
		if (isNotEmpty(orientacoes)) {
			for (Orientacao orientacao : orientacoes) {
				//boolean fechar = false;
				for(Pair<Date, Date> categoria : datasValidacao) {					
					if (orientacao.getFim() == null && (categoria.getSecond() != null && !categoria.getSecond().before(orientacao.getInicio())) && !categoria.getFirst().after(orientacao.getInicio())) {
						orientacao.setFim(categoria.getSecond());						
						daoDocente.updateField(Orientacao.class, orientacao.getId(), "fim", categoria.getSecond());
						break;
					}
				}
			}
		}
	}
	
	
	public void adicionarAssociacaoDoscenteIes(Docente docente,InstituicaoEnsino ies,Date dataInicioDocenteIes,VinculoEmprego vinculo) throws NegocioException, DAOException {
		
		validarAdicaoAssociacaoDocenteIes(docente, ies, dataInicioDocenteIes);
		docente = getGenericDao().findByPrimaryKey(docente);
		//Atualiza a data de saída da antiga IES.
		Date dataSaida = CalendarUtil.incrementarDias(dataInicioDocenteIes, -1);
		DocenteIes doIes = daoDocente.findAtualByDocente(docente.getId());
		if(ValidatorUtil.isNotEmpty(doIes)) {
			doIes.setDhFim(dataSaida);
			saveOrUpdate(doIes);
		}

		DocenteIes novaAssociacao = new DocenteIes();
		novaAssociacao.setDhInicio(dataInicioDocenteIes);
		
		novaAssociacao.setDhFim(null);
		
		verificaDuplicidade(docente);
		novaAssociacao.setDocente(doIes.getDocente());
		
		ProgramaInstituicaoEnsino programaIes = programaInstituicaoEnsinoDao.findAtivoByProgramaInstituicaoEnsinoByIdProgramaInstituicaoEnsino(ies.getId(), docente.getPrograma().getId());
		
		//validateCategoriasTurmas(docente, programaIes.getPrograma());
		
		VinculoEmprego vinculoAntigo = getDao(VinculoEmpregoDao.class).findByRelPessoaPrograma(docente.getRelacionamentoPessoa().getId(), docente.getPrograma().getId());
		
		novaAssociacao.setProgramaInstituicaoEnsino(programaIes);
		
		novaAssociacao.setInstituicaoEnsino(programaIes.getInstituicaoEnsino());
		
		Pessoa p = docente.getPessoa();
		
		docente.setAssociacaoIesDocenteAtual(novaAssociacao);
		
		novaAssociacao.setDocente(docente);
		docente.setPessoa(p);
		//obrigatório para evitar erro de constraints.
		obterRelacionamento(p,programaIes.getInstituicaoEnsino());

		novaAssociacao.setRelacionamento(docente.getRelacionamentoPessoa());
		novaAssociacao.setDhUltimaAlteracao(new Date());
		novaAssociacao.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		
		save(novaAssociacao);
		docente.setProgramaInstituicaoEnsino(programaIes);
		daoDocente.save(docente);
		//Caso o relacionamento tenha mudado, é atualizado as suas referências no programa
		long idRelacionamentoAtual = docente.getRelacionamentoPessoa().getId();				
		
		atualizarReferenciasPrograma(idRelacionamentoAtual, docente.getRelacionamentoPessoa().getId(), docente.getProgramaInstituicaoEnsino().getPrograma().getId(), 0, docente.getId(), 0, 0);
			
		processarCategoria(docente);
		
		Programa prog = getGenericDao().findByPrimaryKey(docente.getProgramaInstituicaoEnsino().getPrograma());
		
		obterVinculoEmprego(docente, vinculoAntigo, docente.getRelacionamentoPessoa(), prog);

		//////Fim
		
	}
	
public void adicionarAssociacaoDoscenteIesTransferencia(Docente docente,InstituicaoEnsino ies,Date dataInicioDocenteIes,VinculoEmprego vinculo) throws NegocioException, DAOException {
		
		validarAdicaoAssociacaoDocenteIes(docente, ies, dataInicioDocenteIes);
		docente = getGenericDao().findByPrimaryKey(docente);
		//Atualiza a data de saída da antiga IES.
		Date dataSaida = CalendarUtil.incrementarDias(dataInicioDocenteIes, -1);
		DocenteIes doIes = daoDocente.findAtualByDocente(docente.getId());
		if(ValidatorUtil.isNotEmpty(doIes)) {
			doIes.setDhFim(dataSaida);
			saveOrUpdate(doIes);
		}

		DocenteIes novaAssociacao = new DocenteIes();
		novaAssociacao.setDhInicio(dataInicioDocenteIes);
		
		novaAssociacao.setDhFim(null);
		
		verificaDuplicidade(docente);
		novaAssociacao.setDocente(doIes.getDocente());
		
		ProgramaInstituicaoEnsino programaIes = programaInstituicaoEnsinoDao.findAtivoByProgramaInstituicaoEnsinoByIdProgramaInstituicaoEnsino(ies.getId(), docente.getPrograma().getId());
		
		validateCategoriasTurmas(docente, programaIes.getPrograma());
		
		VinculoEmprego vinculoAntigo = getDao(VinculoEmpregoDao.class).findByRelPessoaPrograma(docente.getRelacionamentoPessoa().getId(), docente.getPrograma().getId());
		
		novaAssociacao.setProgramaInstituicaoEnsino(programaIes);
		
		novaAssociacao.setInstituicaoEnsino(programaIes.getInstituicaoEnsino());
		
		Pessoa p = docente.getPessoa();
		
		docente.setAssociacaoIesDocenteAtual(novaAssociacao);
		
		novaAssociacao.setDocente(docente);
		docente.setPessoa(p);
		//obrigatório para evitar erro de constraints.
		RelacionamentoPessoa relPessoa = obterRelacionamento(p,programaIes.getInstituicaoEnsino());

		novaAssociacao.setRelacionamento(relPessoa);
		novaAssociacao.setDhUltimaAlteracao(new Date());
		novaAssociacao.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		
		save(novaAssociacao);
		
		//Caso o relacionamento tenha mudado, é atualizado as suas referências no programa
		long idRelacionamentoAtual = docente.getRelacionamentoPessoa().getId();				
				
		atualizarReferenciasPrograma(docente.getRelacionamentoPessoa().getId(),relPessoa.getId(), docente.getProgramaInstituicaoEnsino().getPrograma().getId(), 0, docente.getId(), 0, 0);
		
		docente.setProgramaInstituicaoEnsino(programaIes);
		docente.setRelacionamentoPessoa(relPessoa);
		daoDocente.save(docente);
		
			
		processarCategoria(docente);
		
		Programa prog = getGenericDao().findByPrimaryKey(docente.getProgramaInstituicaoEnsino().getPrograma());
		
		obterVinculoEmprego(docente, vinculoAntigo, relPessoa , prog);

		//////Fim
		
	}
	
	
	
	private void atualizarReferenciasProducoes(long idRelacionamentoPessoaAntigo, long idPrograma, long idRelacionamentoPessoaNovo, Date dataInicioDocenteIes) throws DAOException{
		List<AutorProducao> autorias = autorProducaoDao.findByRelacionamentoProgramaParaMigracao(idRelacionamentoPessoaAntigo, idPrograma, dataInicioDocenteIes);
		for(AutorProducao ap: autorias){
			daoDocente.updateField(AutorProducao.class, ap.getId(), "relacionamento.id", idRelacionamentoPessoaNovo);
		}
	}
	
private void validarAdicaoAssociacaoDocenteIes(Docente docente, InstituicaoEnsino ies, Date dataTransferencia) throws NegocioException{
		
		//Busca associação atual. Caso seja a mesma ies bloqueia.
		DocenteIes ddocenteIesAtual = daoDocente.findAtualByDocente(docente.getId());
		if(!ValidatorUtil.isEmpty(ddocenteIesAtual)) {
			if(ddocenteIesAtual.getInstituicaoEnsino().equals(ies))
				throw new NegocioException("Não é possível cadastrar uma nova associação com a mesma instituição de ensino.");

			//Caso a situação atual do discente seja de saída, e a data seja igual ou menor que a dataInicioDiscenteIes, bloqueia.
	//		DiscenteSituacaoCurso dscAtual = discenteSituacaoDao.findAtualByDiscente(discente.getId());
	//		
	//		if(dscAtual.isSaida())
	//			throw new NegocioException("Não é possível realizar transferências de instituição para discentes na situação '"+dscAtual.getDiscenteSituacao().getDenominacao()+"'.");
	//		//&& dataInicioDiscenteIes.after(dscAtual.getData()))
			
			//A data de início não pode ser igual ou anterior a data de início da associação atual do discente com uma ies.
			if(ddocenteIesAtual.getDhInicio().after(dataTransferencia)||CalendarUtil.equals(ddocenteIesAtual.getDhInicio(), dataTransferencia, true))
				throw new NegocioException("Não é possível associar uma nova Instituição para o docente com data anterior ou igual à última associação cadastrada.");
			
			ProgramaInstituicaoEnsino pies = programaInstituicaoEnsinoDao.findAtivoByProgramaInstituicaoEnsino(ies.getId(), docente.getPrograma().getId());
			
			if(ValidatorUtil.isEmpty(pies))
				throw new NegocioException("Não existe associação ativa da Instituição de Ensino informada com o Programa.");
			
			Date dataFimIes = pies.getPeriodoAtual().getDataExclusao() == null ? new Date(Long.MAX_VALUE) : pies.getPeriodoAtual().getDataExclusao();
			
			if(!CalendarUtil.isContidoPeriodo(dataTransferencia, pies.getPeriodoAtual().getDataInclusao(), dataFimIes))
				throw new NegocioException("A data informada não está contida no período de associação da Instituição de Ensino no Programa.");
			
	//		Docente docenteBd = daoDocente.findAtualByDocente(docente.getId());
	//		if(dBd.getGrauAcademico().isGraduacao())
	//			throw new NegocioException("Não é possível transferir um discente com nível de 'GRADUAÇÃO'");
			
			//validaAlteracaoDiscenteCursoDesativado(dBd);
		}
	}	

/**
 * Responsável por obter um relacionamento para o {@link Docente}
 * 
 * @param docente
 * @throws NegocioException 
 * @throws DAOException 
 */
private void obterRelacionamento(Docente docente) throws DAOException, NegocioException {

	RelacionamentoPessoa relPessoa = null;
	
	Docente d =  getGenericDao().findByPrimaryKey(docente);
	
	if(ValidatorUtil.isEmpty(docente.getRelacionamentoPessoa()) 
			|| d.getId() != docente.getAssociacaoIesDocenteAtual().getInstituicaoEnsino().getId() ) {
		
		/* Recupera o papel da Instituição de Ensino. */
		PapelPessoa papelIes = obterPapelPessoa(docente.getPessoa(), TipoPapelPessoa.TIPO_PAPEL_IES);
		papelIes.setPessoaJuridica(docente.getAssociacaoIesDocenteAtual().getInstituicaoEnsino());

		/* Recupera o papel do docente, se já existir. Caso não exista, cria o papel. */
		PapelPessoa papelDocente = obterPapelPessoa(docente.getPessoa(), TipoPapelPessoa.TIPO_PAPEL_DOCENTE);
		papelDocente.setPessoaJuridica(docente.getAssociacaoIesDocenteAtual().getInstituicaoEnsino());
		
		/* Verifica se já existe um RelacionamentoPessoa */
		relPessoa = relPessoaDao.findRelacionamentoPessoaBySubPapelSuperPapel(
				docente.getPessoa().getId(), papelDocente.getTipoPapel().getId(), 
				docente.getAssociacaoIesDocenteAtual().getInstituicaoEnsino().getId(), 
						papelIes.getTipoPapel().getId(),0);

		if(relPessoa == null){
			relPessoa = new RelacionamentoPessoa();
			relPessoa.setSuperPapel(papelIes);
			relPessoa.setSubPapel(papelDocente);
			relPessoa.setTipoRelacionamento(new TipoRelacionamentoPessoa(TipoRelacionamentoPessoa.TIPO_DOCENCIA));
			relPessoa.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		}
		
	} else {
		relPessoa = getGenericDao().findByPrimaryKey(docente.getRelacionamentoPessoa());			
	}		
	
	/* Seta o RelacionamentoPessoa do Docente. */
	servicoPessoa.ativarRelacionamento(relPessoa);	
	
	docente.setRelacionamentoPessoa(relPessoa);
}

private void validaAssociacaoParticipanteExternoCadastroDocente(PessoaFisica pessoaFisica, ProgramaInstituicaoEnsino programaInstituicaoEnsino, DocenteRelacionamentoCategoria docenteRelCategoria, boolean emAssociacao) throws NegocioException {
	if (pessoaFisica.getId() > 0) {
		
		ParticipanteProgramaIes tiposParticipacoes = participanteDao.findByPessoaPrograma(pessoaFisica.getId(), programaInstituicaoEnsino.getPrograma().getId());
		
		List<ParticipanteProgramaIes> participacoes = participanteDao.findByPessoaPrograma(pessoaFisica.getId(), programaInstituicaoEnsino.getPrograma().getId(), 0);
		
		Date dataAtual = new Date();
		
		for (ParticipanteProgramaIes p : participacoes){
			for (TipoParticipacaoParticipanteExterno tpp : tiposParticipacoes.getTiposParticipacao()) {
				if (CalendarUtil.isConcomitante(tpp.getDataInicio(),(tpp.getDataFim() != null ? tpp.getDataFim() : dataAtual), docenteRelCategoria.getDtInicio(), (docenteRelCategoria.getDtFim() != null ? docenteRelCategoria.getDtFim() : dataAtual))){
					if (emAssociacao)
						throw new NegocioException("Não é possível realizar o cadastro, pois essa pessoa já está cadastrada na IES \'" + p.getInstituicaoEnsino().getCodigoNome() + "\' como participante externo no programa.");
					else
						throw new NegocioException("Não é possível realizar o cadastro, pois essa pessoa já está cadastrada como participante externo no programa.");
				}
			}
		}
		
	}
}

	/**
	 * Método responsável por verificar os vínculos do docente antes de tranferir de IES
	 * @param docente
	 * @param dataTransferencia
	 * @return
	 * @throws NegocioException
	 */

	public String validaTransferenciaDocente(Docente docente, Date dataTransferencia) throws NegocioException {
	
		String msgValidacao  ="Caro(a) Coordenador(a), o(a) docente possui vínculos na instituição de origem em datas posteriores àquela informada para a transferência. "
				+ "Recomendamos verificar ";
		
		String msgCategorias="";
		int countParticipacoes = 0;
		
		if(getDao(MembroProjetoDao.class).findQtdParticipacaoByCategoriaPrograma(0, docente.getId(), 0, 0, 0, dataTransferencia) > 0) {
				msgCategorias+="projetos de pesquisa";
			countParticipacoes++;
		}
		
		if(getDao(BancaExaminadoraDao.class).findQtdParticipacaoByCategoriaProgramaDataVerificacao(0, docente.getId(), 0, 0, dataTransferencia) > 0) {
			if(msgCategorias.isEmpty()) {
				msgCategorias+="bancas";
			}else {
				msgCategorias+=", bancas";
			}
			countParticipacoes++;
		}
	
		if(daoAutorProducao.existeAutorAlgumaProducao(docente.getRelacionamentoPessoa().getPessoa().getId(), docente.getPrograma().getId(),dataTransferencia)) {
			if(msgCategorias.isEmpty()) {
				msgCategorias +="produções";
			}else {
				msgCategorias+=", produções";
			}
			countParticipacoes++;
		}
	
		if(getDao(DocenteTurmaDao.class).findQtdParticipacaoByCategoriaPrograma(0, 0, docente.getId(), 0, 0, CalendarUtil.getAno(dataTransferencia), false) > 0){
			if(msgCategorias.isEmpty()) {
				msgCategorias+="turmas";
			}else {
				msgCategorias+=", turmas";
			}
			countParticipacoes++;
		}
		
		if(getDao(OrientacaoDao.class).findQntOrientacaoByCategoriaPrograma(docente.getId(), 0, 0, docente.getPrograma().getId(), dataTransferencia) > 0){
			if(msgCategorias.isEmpty()) {
				msgCategorias+="orientações";
			}else {
				msgCategorias+=", orientações";
			}
			countParticipacoes++;
		}
	
		if(msgCategorias.isEmpty()) {
			return null;
		}
	
	return msgValidacao + msgCategorias + ". ";
}



}