package br.gov.capes.sucupira.pcn.negocio.concluirProposta;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.cadastropessoas.exceptions.FalhaRegistroInexistente;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;

import br.gov.capes.corporativo.dominio.CargaHorariaVinculo;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoRegimeTrabalho;

import br.gov.capes.corporativo.dominio.VinculoEmprego;
import br.gov.capes.corporativo.helper.CorporativoConverter;
import br.gov.capes.corporativo.service.ServicoPessoa;
import br.gov.capes.corporativo_pre.dao.CorreioEletronicoPreDao;
import br.gov.capes.corporativo_pre.dao.IdentificadorRegistradoPreDao;
import br.gov.capes.corporativo_pre.dao.TituloPessoaFisicaPreDao;
import br.gov.capes.corporativo_pre.dominio.CorreioEletronicoPre;
import br.gov.capes.corporativo_pre.dominio.IdentificadorRegistradoPre;

import br.gov.capes.corporativo_pre.dominio.TituloPessoaFisicaPre;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteRelacionamentoCategoriaDao;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteIes;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteRelacionamentoCategoria;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorCadastroDocente;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dao.PropostaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocente;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.exception.concluirproposta.ConcluirPropostaDocenteException;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador usado na conclusão da proposta de programa, salvando os dados do docente
 * @author Jusabe Samuel
 */
@Stateless
public class ProcessadorConcluirPropostaDocente extends ProcessadorSucupira{

	@Inject
	private ServicoPessoa servicoPessoa;
	
	@EJB
	private ProcessadorCadastroDocente processadorDocente;
	
	/**
	 * Salva todos os docentes da proposta no online
	 * @param propostaPrograma
	 * @param programa
	 * @param mapaPropostaMensagem
	 * @return
	 * @throws ArqException
	 * @throws ConcluirPropostaDocenteException
	 */
	public List<Docente> cadastrarDocentes(PropostaPrograma propostaPrograma, Programa programa, Map<PropostaPrograma, List<String>> mapaPropostaMensagem) throws ArqException, ConcluirPropostaDocenteException{
		
		List<PropostaDocente> listaPropostaDocente = getGenericDao().findByField(PropostaDocente.class, "propostaPrograma.id", propostaPrograma.getId());
		
		//Se não tem docentes, então faz nada
		if(isEmpty(listaPropostaDocente)){
			return null;
		}
		
		PropostaDocente propostaDocenteAtual = null;
		
		List<Docente> docentesCadastrados = new ArrayList<Docente>();
		
		try{
			
			ProgramaInstituicaoEnsino programaIesPrincipal = getDao(ProgramaInstituicaoEnsinoDao.class).findPrincipalProjetadoByPrograma(programa.getId());
			
			for(PropostaDocente propostaDocente : listaPropostaDocente){
				
				propostaDocenteAtual = propostaDocente;
				
				IdentificadorRegistradoPre identificadorBancoPre = getDao(IdentificadorRegistradoPreDao.class).findByPessoa(propostaDocente.getPessoa().getId());
				propostaDocente.getPessoa().setIdentificador(identificadorBancoPre);
				
				PessoaFisica pessoaFisica = tryGetPessoaFisicaExistente(propostaDocente);
				
				Docente docente = getDao(DocenteDao.class).findApenasUm(pessoaFisica.getId(), programa.getId());
				
				if(docente == null){
					docente = cadastrarNovoDocente(propostaDocente, programaIesPrincipal, pessoaFisica);
					docente.setSelecionado(propostaDocente.isDedicacaoExclusiva());
					docentesCadastrados.add(docente);
				}
				
				cadastrarNovaCategoriaDocente(propostaPrograma, propostaDocente, docente, pessoaFisica.getIdentificadorRegistrado(), mapaPropostaMensagem);
				
			}
			
		} catch (Exception e) {
			if (propostaDocenteAtual != null){
				throw new ConcluirPropostaDocenteException(propostaDocenteAtual, e);
			}else{
				throw new ConcluirPropostaDocenteException(propostaPrograma, e);
			}
		}
		
		return docentesCadastrados;
	}
	
	/**
	 * Cadastra um novo docente no online
	 * @param propostaDocente
	 * @param programaIes
	 * @param pessoaFisica
	 * @return
	 * @throws NegocioException
	 * @throws DAOException
	 */
	private Docente cadastrarNovoDocente(PropostaDocente propostaDocente, ProgramaInstituicaoEnsino programaIes, PessoaFisica pessoaFisica) throws NegocioException, DAOException {
		
		RelacionamentoPessoa relacionamentoDocente = processadorDocente.obterRelacionamento(pessoaFisica, programaIes.getInstituicaoEnsino());
		
		Docente docente = new Docente();
		docente.setRelacionamentoPessoa(relacionamentoDocente);
		docente.setPrograma(programaIes.getPrograma());
		docente.setProgramaInstituicaoEnsino(programaIes);
		docente.setDataCadastro(new Date());
		docente.setAssociacaoIesDocenteAtual(null);
		save(docente);
		
		DocenteIes docenteIes = new DocenteIes();
		docenteIes.setDocente(docente);
		docenteIes.setProgramaInstituicaoEnsino(programaIes);
		docenteIes.setInstituicaoEnsino(programaIes.getInstituicaoEnsino());
		docenteIes.setRelacionamento(relacionamentoDocente);
		docenteIes.setDhInicio(new Date());
		save(docenteIes);
		
		docente.setAssociacaoIesDocenteAtual(docenteIes);
		save(docente);

		return docente;
	}

	/**
	 * Cadastra uma nova categoria para o docente no online
	 * @param propostaPrograma
	 * @param propostaDocente
	 * @param docente
	 * @param identificadorRegistrado
	 * @param mapaPropostaMensagem
	 * @throws DAOException
	 */
	private void cadastrarNovaCategoriaDocente(PropostaPrograma propostaPrograma, PropostaDocente propostaDocente, Docente docente, IdentificadorRegistrado identificadorRegistrado, Map<PropostaPrograma, List<String>> mapaPropostaMensagem) throws DAOException {
		
		DocenteRelacionamentoCategoria drcAtual = getDao(DocenteRelacionamentoCategoriaDao.class).findUltimoByDocente(docente.getId());

		if(isNecessarioCadastrarNovaCategoria(drcAtual)){
			
			CategoriaDocente categoria = propostaDocente.getCategoria();
			
			if(identificadorRegistrado.getTipoIdentificadorRegistrado().isPassaporte()){
				if(!categoria.isVisitante()){
					String mensagem = String.format("Devido às restrições da plataforma, o docente %s foi cadastrado como VISITANTE e não como %s (informado na proposta).", docente.getPessoa().getNmPessoa().toUpperCase(), propostaDocente.getCategoria().getDenominacao());
					addLogConclusao(propostaPrograma, mensagem, mapaPropostaMensagem);
					categoria = new CategoriaDocente(CategoriaDocente.VISITANTE);
				}
			}
			
			DocenteRelacionamentoCategoria drcToSave = new DocenteRelacionamentoCategoria();
			drcToSave.setDocente(docente);
			drcToSave.setDtInicio(new Date());
			drcToSave.setCargaHorariaSemanal((int)propostaDocente.getHorasDedicacaoPrograma());
			drcToSave.setCategoriaDocente(categoria);
			
			save(drcToSave);
		}
		
	}

	/**
	 * Verifica se é necessário criar uma nova categoria para o docente
	 * @param drcAtual
	 * @return
	 */
	private boolean isNecessarioCadastrarNovaCategoria(DocenteRelacionamentoCategoria drcAtual) {
		
		if(drcAtual == null){
			return true;
		}
		
		Date dataAtual = new Date();
		
		if(drcAtual.getDtFim() != null && drcAtual.getDtFim().getTime() < dataAtual.getTime()){
			return true;
		}
		
		return false;
	}
	
	/**
	 * Cadastra todos os vínculos dos docentes no programa
	 * @param docentesCadastrados
	 */
	public void cadastrarVinculosDocente(List<Docente> docentesCadastrados) {
		if(isNotEmpty(docentesCadastrados)){
			
			for(Docente docente : docentesCadastrados){
				cadastrarNovoVinculoDocente(docente.getRelacionamentoPessoa(), docente.getPrograma(), docente.isSelecionado());
			}
			
		}
	}

	/**
	 * Cadastra um novo vínculo emprego para o docente
	 * @param relacionamentoDocente
	 * @param programa
	 * @param isDedicacaoExclusiva
	 * @throws NegocioException
	 */
	private void cadastrarNovoVinculoDocente(RelacionamentoPessoa relacionamentoDocente, Programa programa, boolean isDedicacaoExclusiva) {
		VinculoEmprego vinculo = new VinculoEmprego();
		
		vinculo.setRelacionamentoPessoa(relacionamentoDocente);
		vinculo.setDataInicio(new Date());
		vinculo.setIdPrograma(programa.getId());
		vinculo.setInServidorAtivo('S');
		vinculo.setInServidorPublico('N');
		vinculo.setInProfessorSubstituto('N');
		vinculo.setDhUltimaAlteracao(new Date());
		vinculo.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		
		if(isDedicacaoExclusiva) {
			vinculo.setTipoRegimeTrabalho(TipoRegimeTrabalho.DEDICACAO_EXCLUSIVA.getId());
			vinculo.setCargaHorariaSemanal(CargaHorariaVinculo.CH_DE.getId());
		} else {
			vinculo.setTipoRegimeTrabalho(TipoRegimeTrabalho.PARCIAL.getId());
			vinculo.setCargaHorariaSemanal(CargaHorariaVinculo.CH_40.getId());
		}
		
		servicoPessoa.cadastrarVinculo(vinculo);
	}

	/**
	 * Cadastra as pessoas dos docentes contidos na proposta
	 * @param propostaPrograma
	 * @param listaPropostaDocente
	 * @throws ConcluirPropostaDocenteException
	 */
	public void cadastrarPessoasDocente(PropostaPrograma propostaPrograma, boolean salvarRelacionamento) throws ConcluirPropostaDocenteException{
		
		List<PropostaDocente> listaPropostaDocente = getGenericDao().findByField(PropostaDocente.class, "propostaPrograma.id", propostaPrograma.getId());
		
		//Se é vazio, então faz nada
		if(isEmpty(listaPropostaDocente)){
			return;
		}
		
		
		PropostaDocente propostaDocenteAtual = null;
		
		try{
			PropostaInstituicaoEnsino propostaIesPrincipal = getDao(PropostaInstituicaoEnsinoDao.class).findPrincipalByProposta(propostaPrograma.getId());
			
			for(PropostaDocente propostaDocente : listaPropostaDocente){
				
				propostaDocenteAtual = propostaDocente;
				
				preencherDadosPessoaFisicaPre(propostaDocente);
				
				PessoaFisica pessoaFisica = tryGetPessoaFisicaExistente(propostaDocente);
				
				//Se está 0, então tem que cadastrar uma nova pessoa física na base
				if(pessoaFisica.getId() == 0){
					pessoaFisica = cadastrarNovaPessoaFisica(propostaDocente);
				}
				
				if(salvarRelacionamento)
					cadastrarRelacionamentoDocente(propostaPrograma, pessoaFisica, propostaIesPrincipal.getInstituicao());
				
			}
		}catch(Exception exception){
			
			if (propostaDocenteAtual != null){
				throw new ConcluirPropostaDocenteException(propostaDocenteAtual, exception);
			}else{
				throw new ConcluirPropostaDocenteException(propostaPrograma, exception);
			}
			
		}
	}

	/**
	 * Cadastra um novo relacionamento pessoa para o docente, caso necessário
	 * @param propostaPrograma
	 * @param pessoaFisica
	 * @param instituicao
	 * @throws DAOException
	 * @throws NegocioException
	 */
	private void cadastrarRelacionamentoDocente(PropostaPrograma propostaPrograma, PessoaFisica pessoaFisica, InstituicaoEnsino instituicao) throws DAOException, NegocioException {
		
		//Se é vazio, então quer dizer que é um programa novo.
		//Dessa forma deve ser salvo o relacionamento do docente
		if(propostaPrograma.getPrograma() == null){
			processadorDocente.obterRelacionamento(pessoaFisica, instituicao);
		}else{

			//Caso exista o programa, então deve verificar se já existe o docente
			Docente docente = getDao(DocenteDao.class).findApenasUm(pessoaFisica.getId(), propostaPrograma.getPrograma().getId());
			
			//Se não existe o docente no programa, então cadastra o relacionamento 
			if(docente == null){
				processadorDocente.obterRelacionamento(pessoaFisica, instituicao);
			}
		}
		
	}

	/**
	 * Preenche os dados necessários para o save da PessoaFisica
	 * @param propostaDocente
	 */
	private void preencherDadosPessoaFisicaPre(PropostaDocente propostaDocente) {
		IdentificadorRegistradoPre identificadorBancoPre = getDao(IdentificadorRegistradoPreDao.class).findByPessoa(propostaDocente.getPessoa().getId());
		propostaDocente.getPessoa().setIdentificador(identificadorBancoPre);
		
		CorreioEletronicoPre emailPre = getDao(CorreioEletronicoPreDao.class).findCorreioEletronicoByPessoa(propostaDocente.getPessoa().getId());
		propostaDocente.getPessoa().setCorreioEletronico(emailPre);
		
		TituloPessoaFisicaPre tituloPre = getDao(TituloPessoaFisicaPreDao.class).findTituloMaisRecenteByPessoa(propostaDocente.getPessoa().getId());
		propostaDocente.getPessoa().setTituloPessoaFisica(tituloPre);
	}


	/**
	 * Cadastra uma nova pessoa usando o Serviço de Pessoas
	 * @param propostaDocente
	 * @return
	 * @throws DAOException
	 * @throws NegocioException
	 */
	private PessoaFisica cadastrarNovaPessoaFisica(PropostaDocente propostaDocente) throws DAOException, NegocioException {
		PessoaFisica pessoaFisica = CorporativoConverter.parsePessoaFisica(propostaDocente.getPessoa());
		
		pessoaFisica.setEnderecosFisicos(null);
		pessoaFisica.setTelefones(null);
		
		pessoaFisica.setDsIdentificadorRegistrado(pessoaFisica.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado());
		pessoaFisica.setPaisExpedidor(pessoaFisica.getIdentificadorRegistrado().getPaisExpedidor());
		pessoaFisica.setTipoIdentificador(pessoaFisica.getIdentificadorRegistrado().getTipoIdentificadorRegistrado());
		
		servicoPessoa.cadastrarPessoaFisica(pessoaFisica, getUsuarioLogado().getLogin());
		
		pessoaFisica.setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class).findByPessoa(pessoaFisica.getId()));
		
		return pessoaFisica;
	}

	/**
	 * Tenta recuperar uma pessoa física da base do corporativo usando o Serviço de Pessoas
	 * @param propostaDocente
	 * @return
	 * @throws ArqException
	 */
	private PessoaFisica tryGetPessoaFisicaExistente(PropostaDocente propostaDocente) throws ArqException {
		PessoaFisica pessoaFisica = new PessoaFisica();
		
		try {
			String numero = null;
			TipoIdentificadorRegistrado tipo = null;
			
			if (propostaDocente.getPessoa().getIdentificador() != null){
				numero = propostaDocente.getPessoa().getIdentificador().getNumero();
				tipo = propostaDocente.getPessoa().getIdentificador().getTipo();
			} else {
				numero = propostaDocente.getPessoa().getDsIdentificadorRegistrado();
				tipo = propostaDocente.getPessoa().getTipoIdentificador();
			}
			
			if (tipo.isCPF()){
				servicoPessoa.carregarPessoaFisica(numero, pessoaFisica, getUsuarioLogado().getLogin());
			}else{
				servicoPessoa.carregarPessoaFisicaPorIdentificadorTipo(numero, tipo, pessoaFisica);
			}
		} catch (FalhaRegistroInexistente registroInexistenteException){
			pessoaFisica.setId(0);
		}
		
		return pessoaFisica;
	}
	
	/**
	 * Adiciona uma mensagem de log a proposta
	 * @param propostaPrograma
	 * @param mensagem
	 * @param mapaPropostaMensagens
	 */
	private void addLogConclusao(PropostaPrograma propostaPrograma, String mensagem, Map<PropostaPrograma,List<String>> mapaPropostaMensagens) {
		if (!mapaPropostaMensagens.containsKey(propostaPrograma)){
			mapaPropostaMensagens.put(propostaPrograma, new ArrayList<String>());
		}
		mapaPropostaMensagens.get(propostaPrograma).add(mensagem);
	}

}
