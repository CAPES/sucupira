package br.gov.capes.sucupira.lattes.negocio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.EgressoDao;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocDao;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorParticipanteExterno;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorProducao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.lattes.dao.AssociacaoPessoaDao;
import br.gov.capes.sucupira.lattes.dominio.AssociacaoPessoa;
import br.gov.capes.sucupira.lattes.dominio.AssociacaoProducao;
import br.gov.capes.sucupira.lattes.dominio.AutorProducaoLattes;
import br.gov.capes.sucupira.lattes.dominio.CurriculoProducaoLattes;
import br.gov.capes.sucupira.lattes.dominio.HistoricoAssociacaoPessoa;
import br.gov.capes.sucupira.lattes.dominio.MovimentoImportacaoLattes;
import br.gov.capes.sucupira.lattes.dominio.ProducaoLattes;
import br.gov.capes.sucupira.lattes.util.LattesUtil;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador responsável por cadastrar as produções vindas do lattes
 * 
 * @author Jusabe Samuel
 *
 */
@Stateless
public class ProcessadorProducaoLattes extends ProcessadorSucupira{
	
	@Inject
	private ProcessadorProducao processadorProducao;
	
	@Inject
	private ProcessadorAssociarProducao processadorAssociarProducao;
	
	@Inject
	private ProcessadorParticipanteLattes processadorParticipanteLattes;
	
	@Inject
	private ProcessadorParticipanteExterno processadorParticipante;
	
	public void cadastrarProducaoLattes(MovimentoImportacaoLattes movimento) throws DAOException, NegocioException{
		cadastrarProducaoLattes(movimento, movimento.getProducaoLattes(), null, movimento.getProgramaIes(), movimento.getDocente());
	}
	
	/**
	 * Usado apenas no cadastro de produções via importação de curriculo lattes
	 * 
	 * @param producoes
	 * @param mapProducoesSemelhante
	 * @param autores
	 * @param programaIes
	 * @throws DAOException
	 * @throws NegocioException
	 */
	private void cadastrarProducaoLattes(MovimentoImportacaoLattes movimento, ProducaoLattes producaoLattes, HashMap<Long, List<Producao>> mapProducoesSemelhante, ProgramaInstituicaoEnsino programaIes, Docente docenteSelcionadoImportacao) throws DAOException, NegocioException{
		if(producaoLattes.getProducao().getId() > 0)
			throw new NegocioException("Esta ação ja foi realizada. Por favor, reinicie o procedimento.");
		
		for(AutorProducaoLattes autorLattes : producaoLattes.getAutoresLattes()){
			autorLattes.getAutor().setAssociado(autorLattes.isAssociado());
			autorLattes.getAutor().setCriarSemRelacionamento(autorLattes.isCriarSemRelacionamento());
			autorLattes.getAutor().setPessoaForaPrograma(autorLattes.isPessoaForaPrograma());
		}
		
		validateCadastroProducaoLattes(producaoLattes, programaIes);

		List<AutorProducaoLattes> listaAutoresAssociados = new ArrayList<AutorProducaoLattes>();			
		for(AutorProducaoLattes autor : producaoLattes.getAutoresLattes())
			if(autor.isAssociado())
				listaAutoresAssociados.add(autor);
		
		producaoLattes.getProducao().setInstituicaoEnsino(programaIes.getInstituicaoEnsino());
		producaoLattes.getProducao().setPrograma(programaIes.getPrograma());
		
		/** Cadastra a produção */
		cadastrarProducaoIntelectual(producaoLattes, docenteSelcionadoImportacao);
		
		atualizaAssociacoesProducoes(movimento);
		
		atualizarProducoesLattesJaImportadasComNovaProducaoIntelectual(movimento, producaoLattes.getProducao());
		
		salvaProducaoLattes(producaoLattes, docenteSelcionadoImportacao);
		
		if(producaoLattes.getGrandeColaboracao() != null && producaoLattes.getCadastroTodosAutores() != null &&
				producaoLattes.getGrandeColaboracao() && !producaoLattes.getCadastroTodosAutores() && listaAutoresAssociados.size() == 1){
			
			listaAutoresAssociados.get(0).getAutor().setNumeroOrdem(1);
			listaAutoresAssociados.get(0).getAutor().setNumeroOrdemLattes(listaAutoresAssociados.get(0).getNumeroOrdem());
		} else {
			
			/** Evitar que uma produção fique sem autor principal, ou seja, produção sem 
			 *  autor cujo número de ordem seja igual a 1. */			
			Collections.sort((List<AutorProducaoLattes>)listaAutoresAssociados, new Comparator<AutorProducaoLattes>() {
				@Override
				public int compare(AutorProducaoLattes a1, AutorProducaoLattes a2) {					
					if(a1.getNumeroOrdem() < a2.getNumeroOrdem()) {
						return -1;
					} else if(a1.getNumeroOrdem() == a2.getNumeroOrdem()) {
						return 0;
					} else {
						return 1;
					}
				}				
			});
			
			for(AutorProducaoLattes autorAssociado: listaAutoresAssociados){
				autorAssociado.getAutor().setNumeroOrdem(autorAssociado.getNumeroOrdem());
				autorAssociado.getAutor().setNumeroOrdemLattes(autorAssociado.getNumeroOrdem());
			}
		}
		
		List<AutorProducaoLattes> autoresParaRelacionamento = new ArrayList<AutorProducaoLattes>();
		List<AutorProducaoLattes> autoresSemRelacionamento = new ArrayList<AutorProducaoLattes>();
		for(AutorProducaoLattes autorLattes : listaAutoresAssociados) {
			if(ValidatorUtil.isEmpty(autorLattes.getAutor().getAreaConhecimento()))
				autorLattes.getAutor().setAreaConhecimento(null);
			
			if(ValidatorUtil.isEmpty(autorLattes.getAutor().getNaturezaAtuacao()))
				autorLattes.getAutor().setNaturezaAtuacao(null);
			
			if(ValidatorUtil.isEmpty(autorLattes.getAutor().getPais()))
				autorLattes.getAutor().setPais(null);
			
			if (autorLattes.isPessoaForaPrograma() && autorLattes.getParticipante() != null) {
				
				processadorParticipante.cadastro(autorLattes.getParticipante());
				autorLattes.setPessoa(autorLattes.getParticipante().getPessoaFisica());
				
			}
			if(autorLattes.isCriarSemRelacionamento() || autorLattes.getPessoa() == null || autorLattes.getPessoa().getId() == 0) {
				
				AutorProducao autor = CloneUtil.clone(autorLattes.getAutor());
				
				if(autorLattes.getPessoa().getAbreviatura() == null || ValidatorUtil.isEmpty(autorLattes.getPessoa().getAbreviatura().getNmAbreviadoAbnt()))
					autorLattes.getPessoa().setAbreviatura(new NomeAbnt(autorLattes.getAbreviatura()));
				
				if(autorLattes.getPessoa().getNmPessoa() == null)
					autorLattes.getPessoa().setNmPessoa(autorLattes.getNome());
				
				autor.setNomeAbntAutor(autorLattes.getPessoa().getAbreviatura().getNmAbreviadoAbnt());
				autor.setNomeAutor(autorLattes.getPessoa().getNmPessoa());					
				autor.setRelacionamento(null);
				autor.setProducao(producaoLattes.getProducao());
				
				if(ValidatorUtil.isNotEmpty(autor.getRelacionamento())){
					autor.setNomeAutor(null);
					autor.setNomeAbntAutor(null);
				}
				
				save(autor);
				
				autorLattes.setAutor(autor);
				
				autoresSemRelacionamento.add(autorLattes);
			} else {
				autoresParaRelacionamento.add(autorLattes);
			}
		}
		
		listaAutoresAssociados = new ArrayList<AutorProducaoLattes>();
		listaAutoresAssociados.addAll(autoresParaRelacionamento);

		/** Cadastro dos autores */
		for(AutorProducaoLattes autorAssociado : listaAutoresAssociados){
			//Para não perder os dados pessoais originais que vieram do lattes.
			Pessoa pessoaLattes = autorAssociado.getAutor().getPessoa();
			
			if(autorAssociado.isPessoaForaPrograma()){
				/** Caso não ache nenhum discente, docente ou participante externo no programa, o autor será cadastrado como participante externo e vinculado ao programa */
				RelacionamentoPessoa relacionamentoParticipante = autorAssociado.getParticipante().getRelacionamentoPessoa();
				autorAssociado.getAutor().setRelacionamento(relacionamentoParticipante);
			}
			
			if(autorAssociado.getAutor().getNomeAutor() == null){
				autorAssociado.getAutor().getPessoa().setNmPessoa(autorAssociado.getNome());
				autorAssociado.getAutor().setNomeAutor(autorAssociado.getNome());
			}
			
			if(autorAssociado.getAutor().getPessoa().getAbreviatura() == null || ValidatorUtil.isEmpty(autorAssociado.getAutor().getPessoa().getAbreviatura().getNmAbreviadoAbnt())){
				autorAssociado.getPessoa().setAbreviatura(new NomeAbnt(autorAssociado.getAbreviatura()));
				autorAssociado.getAutor().setPessoaFisica(autorAssociado.getPessoa());
				autorAssociado.getAutor().setNomeAbntAutor(autorAssociado.getPessoa().getAbreviatura().getNmAbreviadoAbnt());
			}
			
			if(ValidatorUtil.isNotEmpty(autorAssociado.getAutor().getRelacionamento())){
				autorAssociado.getAutor().setNomeAutor(null);
				autorAssociado.getAutor().setNomeAbntAutor(null);
			}
			
			salvarAbreviaturas(autorAssociado.getAutor(), pessoaLattes);					
			autorAssociado.getAutor().setProducao(producaoLattes.getProducao());
			
			save(autorAssociado.getAutor());		
		}
		
		producaoLattes.getProducao().setAutores(getAutoresProducao(listaAutoresAssociados));
		producaoLattes.getProducao().getAutores().addAll(getAutoresProducao(autoresSemRelacionamento));
		
		List<AutorProducao> autoresSalvosComRelacionamento = new ArrayList<AutorProducao>();
		
		for(AutorProducao autor : producaoLattes.getProducao().getAutores()) {
			if(autor.isAssociado()){
				if(autor.getId() == 0){
					producaoLattes.getProducao().setId(0);
					throw new NegocioException("Ocorreu um erro ao importar a produção devido à inconsistência nos dados do autor \"" + autor.getPessoa().getNmPessoa() + "\". " +
							"Por favor, entre em contato com a CAPES, através do chamado de atendimento, informando os dados da produção que deseja importar.");
				} else if( ! ValidatorUtil.isEmpty(autor.getRelacionamento())) {
					if(autoresSalvosComRelacionamento.contains(autor)) {
						producaoLattes.getProducao().setId(0);
						throw new NegocioException("Ocorreu um erro ao importar a produção devido à inconsistência nos dados dos autores. Produção com autor duplicado.");
					} else {
						autoresSalvosComRelacionamento.add(autor);
					}
				}
			}
		}
		
		producaoLattes.setId(0);
		producaoLattes.getProducao().setId(0);
	}

	private void cadastrarProducaoIntelectual(ProducaoLattes producaoLattes, Docente docente) throws NegocioException, DAOException{
		producaoLattes.getProducao().getFormulario().removerCondicionaisFalso();
		producaoLattes.getProducao().setConsistente(processadorProducao.validateConsistencia(producaoLattes.getProducao(), producaoLattes.getProducao().getFormulario()));
		processadorProducao.cadastrar(producaoLattes.getProducao(), producaoLattes.getProducao().getFormulario(), false, true);
		getGenericDao().updateField(Docente.class, docente.getId(), "dataUltimaImportacao", new Date());
	}
	
	private void atualizarProducoesLattesJaImportadasComNovaProducaoIntelectual(MovimentoImportacaoLattes movimento, Producao novaProducaoIntelectual) throws DAOException, NegocioException{
		List<AssociacaoProducao> associacoesRemover = movimento.getProducoesSemelhantesAssociadas();
		
		if(ValidatorUtil.isNotEmpty(associacoesRemover)){
			/** Verifica se há produções a serem substituidas. */
			List<Long> prodRemover = new ArrayList<Long>();
			
			// remover os historicos
			for(AssociacaoProducao a : associacoesRemover){
				if(!prodRemover.contains(a.getProducao().getId()))
					prodRemover.add(a.getProducao().getId());
			}
			
			// atualiza as produções lattes já importadas para a nova produção
			if(ValidatorUtil.isNotEmpty(prodRemover))
				for(Long id : prodRemover)
					getGenericDao().updateFields(CurriculoProducaoLattes.class, new String[]{"producao.id","dhUltimaAlteracao"}, new Object[]{novaProducaoIntelectual.getId(),new Date()}, new String[]{"producao.id"}, new Object[]{id});
		
			// remover as produções
			for(AssociacaoProducao a : associacoesRemover){
				if(prodRemover.contains(a.getProducao().getId())){
					processadorProducao.remover(a.getProducao(), true);
					prodRemover.remove(a.getProducao().getId());
				}
			}
		}
	}
	
	private void atualizaAssociacoesProducoes(MovimentoImportacaoLattes movimento) throws DAOException{
		processadorAssociarProducao.atualizaAssociacoesProducoes(movimento.getProducaoLattes().getProducao(), movimento.getProducoesSemelhantesAssociadas(), movimento.getProducoesSemelhantesDesassociadas());
	}
	
	private List<AutorProducao> getAutoresProducao(List<AutorProducaoLattes> listaAutoresLattes){
		List<AutorProducao> lista = new ArrayList<AutorProducao>();
		
		if(ValidatorUtil.isNotEmpty(listaAutoresLattes))
			for(AutorProducaoLattes autor : listaAutoresLattes) 
				lista.add(autor.getAutor());
		
		return lista;
	}
	
	private void salvaProducaoLattes(ProducaoLattes producaoLattes, Docente docente) throws DAOException{
		if(producaoLattes.getId() > 0){
			update(producaoLattes);
			
			producaoLattes.setCurriculoProducaoLattes(new CurriculoProducaoLattes());
			producaoLattes.getCurriculoProducaoLattes().inicializa();
			
			producaoLattes.getCurriculoProducaoLattes().setCurriculo(producaoLattes.getCurriculo());
			producaoLattes.getCurriculoProducaoLattes().setProducaoLattes(producaoLattes);
			producaoLattes.getCurriculoProducaoLattes().setProducao(producaoLattes.getProducao());
			
			save(producaoLattes.getCurriculoProducaoLattes());
		}
		else{
			if(ValidatorUtil.isEmpty(producaoLattes.getCurriculo())){
				producaoLattes.getCurriculo().setIdPessoa(docente.getPessoa().getId());
				
				producaoLattes.getCurriculo().setDataUltimaAtualizacaoCurriculo(new Date());
				producaoLattes.getCurriculo().setDhUltimaAlteracao(new Date());
				
				save(producaoLattes.getCurriculo());
			}
			
			save(producaoLattes);
			
			producaoLattes.setCurriculoProducaoLattes(new CurriculoProducaoLattes());
			producaoLattes.getCurriculoProducaoLattes().inicializa();
			
			producaoLattes.getCurriculoProducaoLattes().setCurriculo(producaoLattes.getCurriculo());
			producaoLattes.getCurriculoProducaoLattes().setProducaoLattes(producaoLattes);
			producaoLattes.getCurriculoProducaoLattes().setProducao(producaoLattes.getProducao());
			
			save(producaoLattes.getCurriculoProducaoLattes());
		}
	}
	
	public void associarPessoa(Long idPessoaAutorProducao, String nome, String abreviatura, Long nrCNPQLattes, Long idRelacionamento, Long idPrograma) throws DAOException{
		AssociacaoPessoa ass = getDao(AssociacaoPessoaDao.class).findByIdDados(idPessoaAutorProducao, nome, abreviatura, nrCNPQLattes, idPrograma);

		if (ValidatorUtil.isNotEmpty(ass)){
			
			// Cria Historico Atual
			HistoricoAssociacaoPessoa historico = new HistoricoAssociacaoPessoa();
			
			historico.setAssociacao(ass);
			historico.setAtivo(true);
			historico.setDhUltimaAlteracao(new Date());
			historico.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
			historico.setPessoaOperacao(getUsuarioLogado().getPessoaFisica());
			
			save(historico);
			
			// Atualiza o historico atual da situação
			ass.setHistoricoAtual(historico);
			save(ass);
			
		} else {
			AssociacaoPessoa associacao = new AssociacaoPessoa();
			
			if(ValidatorUtil.isNotEmpty(nome) && LattesUtil.isNomeCompleto(nome)){
				associacao.setNomeAbreviatura(LattesUtil.getNomeFormatado(nome));
				associacao.setTipoDicionario(AssociacaoPessoa.DICIONARIO_NOME);
			} else if(ValidatorUtil.isNotEmpty(abreviatura)){
				associacao.setNomeAbreviatura(LattesUtil.getAbreviaturaFormatada(abreviatura));
				associacao.setTipoDicionario(AssociacaoPessoa.DICIONARIO_ABREVIATURA);
			} 
				
			if(ValidatorUtil.isNotEmpty(nrCNPQLattes))
				associacao.setNumCNPQ(nrCNPQLattes);
			
			associacao.setRelacionamento(new RelacionamentoPessoa(idRelacionamento));
			associacao.setPrograma(new Programa(idPrograma));
			associacao.setPessoa(new PessoaFisica(idPessoaAutorProducao));
			
			associacao.setDhUltimaAlteracao(new Date());
			associacao.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
			associacao.setHistoricoAtual(null);
			
			save(associacao);
			
			// Cria Historico Atual
			HistoricoAssociacaoPessoa historico = new HistoricoAssociacaoPessoa();
			
			historico.setAssociacao(associacao);
			historico.setAtivo(true);
			historico.setDhUltimaAlteracao(new Date());
			historico.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
			historico.setPessoaOperacao(getUsuarioLogado().getPessoaFisica());
			
			save(historico);
			
			// Atualiza o historico atual da situação
			associacao.setHistoricoAtual(historico);
			save(associacao);
		}
	}
	
	public void removerAssociacaoPessoa(AssociacaoPessoa a) throws DAOException{
		
		HistoricoAssociacaoPessoa historico = new HistoricoAssociacaoPessoa();
		
		historico.setAssociacao(a);
		historico.setAtivo(false);
		historico.setDhUltimaAlteracao(new Date());
		historico.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		historico.setPessoaOperacao(getUsuarioLogado().getPessoaFisica());
		
		save(historico);
		
		// Atualiza o historico atual da situação
		a.setHistoricoAtual(historico);
		save(a);
	}

	/**
	 * Valida os dados da produção a ser importada
	 * @param producao
	 * @param programaIes
	 * @throws NegocioException
	 */
	private void validateCadastroProducaoLattes(ProducaoLattes producaoLattes, ProgramaInstituicaoEnsino programaIes) throws NegocioException {
		List<AutorProducaoLattes> listaAutoresAssociados = new ArrayList<AutorProducaoLattes>();				
		for(AutorProducaoLattes autorLattes : producaoLattes.getAutoresLattes())			
			if(autorLattes.isAssociado()) 
				listaAutoresAssociados.add(autorLattes);
		
		if(ValidatorUtil.isEmpty(listaAutoresAssociados)) 
			throw new NegocioException("É necessário associar no mínimo um autor à produção");
		
		HashSet<Long> idsRelAdicionados = new HashSet<Long>();
		
		for(AutorProducaoLattes autorAssociado : listaAutoresAssociados){
			boolean semCategoria = true;
			if(isNotEmpty(autorAssociado.getAutor().getRelacionamento()))
				semCategoria = !(autorAssociado.getAutor().getRelacionamento().isDiscente() 
						|| autorAssociado.getAutor().getRelacionamento().isDocente() 
						|| autorAssociado.getAutor().getRelacionamento().isParticipanteExterno()
						|| autorAssociado.getAutor().getRelacionamento().isPosDoc()
						|| autorAssociado.getAutor().getRelacionamento().isEgresso()); 
			if(autorAssociado.getParticipante() != null)
				semCategoria = false;
			
			if(isNotEmpty(autorAssociado.getAutor().getRelacionamento()) && !idsRelAdicionados.add(autorAssociado.getAutor().getRelacionamento().getId()) && !semCategoria)
				throw new NegocioException("O autor " + autorAssociado.getPessoa().getNmPessoa() + " foi adicionado à produção mais de uma vez.");
			
			if(!autorAssociado.isCriarSemRelacionamento() && ValidatorUtil.isNotEmpty(autorAssociado.getPessoa())){
				Pessoa pessoaLattes = autorAssociado.getPessoa();
				long idTipoRel = (!autorAssociado.isPessoaForaPrograma() && autorAssociado.getAutor().getRelacionamento() != null) ? autorAssociado.getAutor().getRelacionamento().getTipoRelacionamento().getId() : 0;
				
				validateAutorAssociado(	pessoaLattes.getId(),
										pessoaLattes.getNmPessoa(), 
										programaIes.getPrograma().getId(),
										producaoLattes.getAno(),
										autorAssociado.isPessoaForaPrograma(), 
										idTipoRel);
			}
			
			if (semCategoria) {
				ListaMensagens lista = new ListaMensagens();
				
				ValidatorUtil.validateRequired(autorAssociado.getNome(), "Nome", lista);
				ValidatorUtil.validateRequired(autorAssociado.getAbreviatura(), "Abreviatura", lista);
				ValidatorUtil.validateRequired(autorAssociado.getAutor().getPais(), "Nacionalidade", lista);
				ValidatorUtil.validateRequired(autorAssociado.getAutor().getAreaConhecimento(), "Área de Conhecimento", lista);
				ValidatorUtil.validateRequired(autorAssociado.getAutor().getNaturezaAtuacao(), "Natureza da Atuação", lista);
				
				if (!lista.isEmpty())
					throw new NegocioException("Um autor associado como 'sem categoria' apresenta dados cadastrais incompletos.");
			}
		}
	}

	/**
	 * Valida a pessoa a ser associada à produção
	 * Verifica se o autor associado
	 * @param idPessoa
	 * @param nome
	 * @param idPrograma
	 * @param ano
	 * @param foraPrograma
	 * @param idTipoRelacionamento
	 * @throws NegocioException
	 */
	private void validateAutorAssociado(long idPessoa, String nome, long idPrograma, int ano, boolean foraPrograma, long idTipoRelacionamento) throws NegocioException {
		
		if(idTipoRelacionamento == 0 || idTipoRelacionamento == TipoRelacionamentoPessoa.TIPO_DOCENCIA){
			
			List<Docente> docentes = getDao(DocenteDao.class).findByPessoaProgramaAno(idPessoa, idPrograma, ano);
			if(	(foraPrograma && isNotEmpty(docentes)) || (!foraPrograma && isEmpty(docentes)))
				throwErroValiacaoAutor(nome, "docente", foraPrograma);
		}
		
		else if(idTipoRelacionamento == 0 || idTipoRelacionamento == TipoRelacionamentoPessoa.TIPO_DISCENCIA){
			
			List<Discente> discentes = getDao(DiscenteDao.class).findByPessoaProgramaAno(idPessoa, idPrograma, ano);
			if(	(foraPrograma && isNotEmpty(discentes)) || (!foraPrograma && isEmpty(discentes)))
				throwErroValiacaoAutor(nome, "discente", foraPrograma);
		}
		
		else if(idTipoRelacionamento == 0 || idTipoRelacionamento == TipoRelacionamentoPessoa.TIPO_PARTICIPANTE_EXTERNO){
			
			ParticipanteProgramaIes participantes = getDao(ParticipanteExternoDao.class).findByPessoaProgramasAno(idPessoa, idPrograma, ano);
			if(	(foraPrograma && isNotEmpty(participantes)) || (!foraPrograma && isEmpty(participantes)))
				throwErroValiacaoAutor(nome, "participante externo", foraPrograma);
		}
		
		else if(idTipoRelacionamento == 0 || idTipoRelacionamento == TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_PESQUISA_POS_DOC){
			
			List<PosDoc> posDoc = getDao(PosDocDao.class).findGeral(ano, null, idPessoa, null, idPrograma, null, null, null);
			if(	(foraPrograma && isNotEmpty(posDoc)) || (!foraPrograma && isEmpty(posDoc)))
				throwErroValiacaoAutor(nome, "pós-doc", foraPrograma);
		}
		
		else if(idTipoRelacionamento == 0 || idTipoRelacionamento == TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_EGRESSO){
			
			List<Egresso> egresso = getDao(EgressoDao.class).findGeral(0, null, idPessoa, null, idPrograma, null, true,null, false, true);
			if(	(foraPrograma && isNotEmpty(egresso)) || (!foraPrograma && isEmpty(egresso)))
				throwErroValiacaoAutor(nome, "egresso", foraPrograma);
		}
	}
	
	/**
	 * Responsável por lançar a mensagem de erro de pessoa inexistente
	 * @param nome
	 * @param tipo
	 * @param foraPrograma
	 * @throws NegocioException
	 */
	private void throwErroValiacaoAutor(String nome, String tipo, boolean foraPrograma) throws NegocioException {
		String msg = "O autor(a) "+nome+" selecionado(a) ";
		if(foraPrograma)
			msg += "é um "+tipo+" pertencente ao programa, por favor escolha o vínculo correto.";
		else 
			msg += "não é um "+tipo+" cadastrado ou ativo no programa para o ano da importação.";
		throw new NegocioException(msg);
	}
	
	public RelacionamentoPessoa saveParticipanteExterno(ProgramaInstituicaoEnsino programaIes, Date dataProducao, Pessoa pessoaLattes) throws DAOException {
		return processadorParticipanteLattes.saveParticipanteExterno(programaIes, dataProducao, pessoaLattes);
	}
	
	/**
	 * Método responsável por salvar as abreviaturas dos nomes de {@link AutorProducao}
	 * 
	 * @param autorAssociado
	 * @param pessoaLattes
	 * @throws DAOException
	 */
	private void salvarAbreviaturas(AutorProducao autorAssociado, Pessoa pessoaLattes) throws DAOException {

		//Salva a abreviatura vinda do lattes caso não exista no banco.
		if(!ValidatorUtil.isEmpty(autorAssociado.getPessoaFisica()) && pessoaLattes.getAbreviatura()!= null && 
				! ValidatorUtil.isEmpty(pessoaLattes.getAbreviatura().getNmAbreviadoAbnt()) ) {

			String abreviaturaLattes = pessoaLattes.getAbreviatura().getNmAbreviadoAbnt().trim();


			if( ! ValidatorUtil.isEmpty(abreviaturaLattes)
					//Restrição do banco					
					&& !abreviaturaLattes.substring(0, 1).matches("\\$|\\\\|''''|\"|!|@|#|%|\\*|\\)|\\(|-|_|\\+|§|[|]|´|`|\\{|\\}|ª|^|~|<|>|,|\\.|:|;|/|\\?") ) {

				List<NomeAbnt> abreviaturas = getDao(NomeAbntDao.class).findProjetadoByPessoaFisica(autorAssociado.getPessoaFisica().getId());
				Boolean existeBanco = false;

				for(NomeAbnt ab : abreviaturas) {
					if(abreviaturaLattes.trim().equals(ab.getNmAbreviadoAbnt().trim())) {
						existeBanco = true;
					}
				}

				if(!existeBanco) {
					NomeAbnt abrev = new NomeAbnt();
					abrev.setPessoaFisica((PessoaFisica)autorAssociado.getPessoa());
					abrev.setInPrincipal('N');
					abrev.setNmAbreviadoAbnt(abreviaturaLattes);						
					save(abrev);
				}

			}
		}
	}
	
}