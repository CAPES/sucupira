package br.gov.capes.sucupira.pcn.negocio;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;
import javax.ejb.Asynchronous;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;
import javax.inject.Inject;

import org.jboss.weld.context.bound.BoundSessionContext;

import br.gov.capes.arq.email.MailHelper;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dao.TituloPessoaFisicaDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.corporativo.helper.CorporativoConverter;
import br.gov.capes.corporativo_pre.dao.CorreioEletronicoPreDao;
import br.gov.capes.corporativo_pre.dao.IdentificadorRegistradoPreDao;
import br.gov.capes.corporativo_pre.dao.NomeAbntPreDao;
import br.gov.capes.corporativo_pre.dao.PessoaFisicaPreDao;
import br.gov.capes.corporativo_pre.dao.TituloPessoaFisicaPreDao;
import br.gov.capes.corporativo_pre.dominio.CorreioEletronicoPre;
import br.gov.capes.corporativo_pre.dominio.NomeAbntPre;
import br.gov.capes.corporativo_pre.dominio.PessoaFisicaPre;
import br.gov.capes.sucupira.coletaonline.dao.CategoriaDocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.pcn.dao.PropostaDisciplinaDao;
import br.gov.capes.sucupira.pcn.dao.PropostaDocenteDao;
import br.gov.capes.sucupira.pcn.dao.PropostaProjetoPesquisaDao;
import br.gov.capes.sucupira.pcn.dao.PropostaQuantProducaoDocenteDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocente;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocenteDisciplina;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocenteProjeto;
import br.gov.capes.sucupira.pcn.dominio.PropostaProducao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.PropostaQuantProducaoDocente;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve os 
 * docentes vinculados à proposta
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorPropostaDocente extends ProcessadorSucupira{
	
	@Inject
	private PropostaDocenteDao dao;
	
	@Inject
    private BoundSessionContext boundSessionContext;
	
	@Resource
    private SessionContext sessionContext;
	
	/**
	 * Método responsável por cadastrar um docente
	 * 
	 * @param docente
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void cadastrarDocente(PropostaDocente docente) throws NegocioException, DAOException{
		validaCadastro(docente);
		cadastraDadosPessoa(docente.getPessoa());
		saveOrUpdate(docente);
	}
	
	public void validaCadastro(PropostaDocente docente) throws NegocioException{
		if (docente == null)
			throw new NegocioException("Docente não informado.");
		
		if (ValidatorUtil.isEmpty(docente.getPropostaPrograma())
				|| ValidatorUtil.isEmpty(docente.getPessoaJuridica())
				|| ValidatorUtil.isEmpty(docente.getHorasDedicacaoIes())
				|| ValidatorUtil.isEmpty(docente.getHorasDedicacaoPrograma())
				|| ValidatorUtil.isEmpty(docente.getCategoria()))
			throw new NegocioException("Dados obrigatórios não foram preenchidos.");
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		if (docente.getPessoa() == null){
			throw new NegocioException("Dados obrigatórios não foram preenchidos.");
		} else {
			
			PessoaFisica pessoa = CorporativoConverter.parsePessoaFisica(docente.getPessoa());
			
			if (pessoa.getIdentificadorRegistrado() == null
					|| ValidatorUtil.isEmpty(pessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado())
					|| ValidatorUtil.isEmpty(pessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado())
					|| ValidatorUtil.isEmpty(pessoa.getNmPessoa())
					|| ValidatorUtil.isEmpty(pessoa.getDtNascimento())
					|| ValidatorUtil.isEmpty(pessoa.getTpGenero())
					|| ValidatorUtil.isEmpty(pessoa.getPais())
					|| (ValidatorUtil.isEmpty(pessoa.getDtNascimento()) || pessoa.getDtNascimento().after(CalendarUtil.descartarHoras(new Date())))
					|| (ValidatorUtil.isEmpty(pessoa.getCorreioEletronico().getDsCorreioEletronico()) || !MailHelper.emailValido(pessoa.getCorreioEletronico().getDsCorreioEletronico()))
					|| ValidatorUtil.isEmpty(pessoa.getNomesAbreviados())){
				erros.addErro("Algum(uns) dado(s) obrigatório(s) da pessoa não foi(ram) informado(s) ou apresenta(m) inconsistência(s).");
			} else {
				if (ValidatorUtil.isNotEmpty(pessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado()) 
						&& ValidatorUtil.isNotEmpty(pessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado())){
					
					//entra na validaçao se for cadastro se for alteraçao passa direto
					if(docente.getId() == 0) {
					validarPropostasDocente(pessoa.getIdentificadorRegistrado(), docente.getCategoria(), docente.getPropostaPrograma().getPrograma().getId() );	
					}
					
					
					PropostaDocente propostaDocente = dao.findByPropostaProgramaIdentificadorRegistrado(docente.getPropostaPrograma().getId(), 
							pessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId(), pessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado());
					
					if (ValidatorUtil.isNotEmpty(propostaDocente) && !propostaDocente.equals(docente)){
						erros.addErro("O docente '"+pessoa.getNmPessoa()+"' já foi adicionado a proposta.");
					}
				}
			}
			
			if (docente.getPessoa().getTituloPessoaFisica() == null){
				erros.addErro("Algum(uns) dado(s) obrigatório(s) da titulação do docente não foi(ram) informado(s) ou apresenta(m) inconsistência(s).");
			} else {
				if (ValidatorUtil.isEmpty(docente.getPessoa().getTituloPessoaFisica().getGrauAcademico())
						|| ValidatorUtil.isEmpty(docente.getPessoa().getTituloPessoaFisica().getInstituicaoEnsino())
						|| ValidatorUtil.isEmpty(docente.getPessoa().getTituloPessoaFisica().getDataFimTitulo())){
					erros.addErro("Algum(uns) dado(s) obrigatório(s) da titulação do docente não foi(ram) informado(s) ou apresenta(m) inconsistência(s).");
				} else {
					ListaMensagemNegocio errosTitulacao = new ListaMensagemNegocio();
					
					int anoTitulacao = CalendarUtil.getAno(docente.getPessoa().getTituloPessoaFisica().getDataFimTitulo());
					if(Integer.toString(anoTitulacao).length() != 4){
						errosTitulacao.addErro("Ano da Titulação: Não é um valor válido.");
					}else if(anoTitulacao > CalendarUtil.getAnoAtual()){
						errosTitulacao.addErro("Ano da Titulação: Deve ser menor ou igual ao ano atual.");
					}
					Date anoTitulo = CalendarUtil.criarData(1,1,anoTitulacao);
					if(!ValidatorUtil.isEmpty(pessoa.getDtNascimento()) && CalendarUtil.isAfterAno(pessoa.getDtNascimento(), anoTitulo))
						errosTitulacao.addErro("O ano da Titulação não pode ser menor que o ano de nascimento.");
						
					if (!errosTitulacao.isEmpty())
						erros.addErro("Algum(uns) dado(s) obrigatório(s) da titulação do docente não foi(ram) informado(s) ou apresenta(m) inconsistência(s).");
				}
			}
			
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
		
	}
	
	public void validarPropostasDocente(IdentificadorRegistrado identificadorRegistrado,
			CategoriaDocente categoriaDocente, long idPrograma) throws NegocioException {

		int contadorPropostasProgramasIguais = 0;
		int diferencaProgramasPropostas = 0;

		List<Long> programasPropostas = new ArrayList<>();
		List<Long> programas = new ArrayList<>();

		// verifica se a proposta criada é para algum programa que a pessoa já tem atuaçao
		int qtdPropostaExistentePrograma = dao.countPropostaDocenteByIdentificadorExistente(
				identificadorRegistrado.getNumeroIdentificadorRegistrado(),
				identificadorRegistrado.getTipoIdentificadorRegistrado().getId(), idPrograma);
		
		//verifica se o docente já participa do programa que o coordenador quer adiciona-lo
		int qtdParticipacoesProgramas = dao.countProgramaDocenteByIdentificadorExistente(
				identificadorRegistrado.getNumeroIdentificadorRegistrado(),
				identificadorRegistrado.getTipoIdentificadorRegistrado().getId(), idPrograma);
		
		

		// se retornar zero significa que ele nao tem associaçao com o programa informado na proposta
		if ((qtdPropostaExistentePrograma == 0) && (qtdParticipacoesProgramas == 0)) {
			
			// verifica as propostas e programas associados a pessoa e retorna o id_programa
			programasPropostas = dao.propostaDocenteByIdentificador(
					identificadorRegistrado.getNumeroIdentificadorRegistrado(),
					identificadorRegistrado.getTipoIdentificadorRegistrado().getId());

			programas = dao.programaDocenteByIdentificador(identificadorRegistrado.getNumeroIdentificadorRegistrado(),
					identificadorRegistrado.getTipoIdentificadorRegistrado().getId());

			// Percorre a lista de programas
			for (Long programa : programas) {
				// Percorre a lista de propostas comparando com a de programas para saber se existem propostas para os programas listados, 
				//na finalidade de nao contar duas vezes os programas e as propostas
				for (Long proposta : programasPropostas) {
						// Compare os valores
					if (proposta.equals(programa)) {
						contadorPropostasProgramasIguais++;
					}  
				}
			}
			  //soma os programas + as propostas que o docente tem e dimiui os programas iguais de cada 
			diferencaProgramasPropostas =  programas.size() + programasPropostas.size() - contadorPropostasProgramasIguais; 

			//tem que ser maior ou igual a 3 porque ele está contando o que já tem cadastrado de propostas e programas para a pessoa no BD
			if ((categoriaDocente.getId() == CategoriaDocente.PERMANENTE)&& (diferencaProgramasPropostas) >= 3) {
				throw new NegocioException(
						"Não é possível adicionar o docente pois já possui atuação em mais de três Programas e/ou Propostas do mesmo Calendário, ferindo a legislação vigente");
			} 

		} 
	    
	}	
	
	/**
	 * Método que remove um docente da proposta
	 * 
	 * @param docente
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void removerDocente(PropostaDocente docente) throws DAOException, NegocioException{
		validarRemocaoDocente(docente);
		removerAssociacoesDocente(docente);
	}
	
	/**
	 * Validações que bloqueiam a remoção do docente
	 * 
	 * @param docente
	 * @throws NegocioException
	 */
	private void validarRemocaoDocente(PropostaDocente docente) throws NegocioException {
		if(getGenericDao().countByField(PropostaProducao.class, "docente.id", docente.getId())>0)
			throw new NegocioException("Este docente possui uma ou mais produções associadas.");
		
		if(getDao(PropostaDocenteDao.class).isResponsavelProjetoPesquisa(docente.getId())){
			throw new NegocioException("Este docente é responsável por um ou mais projetos de pesquisa.");
		}
	}

	/**
	 * Método que remove as associações do docente antes de removê-lo
	 * 
	 * @param docente
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	private void removerAssociacoesDocente(PropostaDocente docente) throws DAOException, NegocioException {
		
		//Buscar Docentes Disciplinas
		List<PropostaDocenteDisciplina> docentesDisciplinas = getDao(PropostaDisciplinaDao.class).findByDocente(docente.getId());
		for(PropostaDocenteDisciplina docenteDisciplina : docentesDisciplinas){
			if(docenteDisciplina.getId() > 0)
				remove(docenteDisciplina);
		}
		
		//Buscar Docentes Projetos
		List<PropostaDocenteProjeto> docentesProjeto = getDao(PropostaProjetoPesquisaDao.class).findByDocente(docente.getId());
		for(PropostaDocenteProjeto docenteProjeto : docentesProjeto){
			if(docenteProjeto.getId() > 0)
				remove(docenteProjeto);
		}
		
		//Buscar Producoes Complementares.
		List<PropostaQuantProducaoDocente> producoes = getDao(PropostaQuantProducaoDocenteDao.class).findAllByDocente(docente.getId());
		for(PropostaQuantProducaoDocente producao : producoes){
			if(producao.getId() > 0)
				remove(producao);
		}
		
		if(docente.getId() > 0)
			remove(docente);
	}


	/**
	 * Responsável por cadastrar os docentes da proposta
	 * 
	 * @throws NegocioException 
	 * @throws DAOException 
	 */
	public void cadastrar(PropostaPrograma proposta) throws NegocioException, DAOException{

	}
	
	/**
	 * Responsável por atualizar o email, título e abreviaturas da pessoa
	 * 
	 * @param pessoa
	 * @throws DAOException
	 */
	public void cadastraDadosPessoa(PessoaFisicaPre pessoa) throws DAOException{
		long idPessoa = getDao(PessoaFisicaPreDao.class).findIdPessoa(
				pessoa.getIdentificador().getTipo().getId(),pessoa.getIdentificador().getNumero());
		
		if(idPessoa > 0)
			pessoa.setId(idPessoa);
		
		
		pessoa.setTipo('F');
		
		if(pessoa.getIdentificador().getTipo().isCPF())
			pessoa.getIdentificador().setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));
		
		pessoa.setPaisExpedidor(pessoa.getIdentificador().getPaisExpedidor());
		
		saveOrUpdate(pessoa);
		
		cadastraAtualizaIdentificador(pessoa);
		cadastraAtualizaCorreioEletronico(pessoa);
		cadastraAtualizaAbreviatura(pessoa);
		cadastraAtualizaTitulo(pessoa);
	}
	
	/**
	 * Método responsável por atualizar os dados de documento do Docente no cadastro
	 * 
	 * @param pessoa
	 * @throws DAOException
	 */
	private void cadastraAtualizaIdentificador(PessoaFisicaPre pessoa) throws DAOException{
		if(pessoa.getIdentificador() != null){
			long idIdentificador = getDao(IdentificadorRegistradoPreDao.class).findIdIdentificador(
					pessoa.getIdentificador().getTipo().getId(), pessoa.getIdentificador().getNumero());
			
			if(idIdentificador > 0)
				pessoa.getIdentificador().setId(idIdentificador);
			else{
				if(pessoa.getIdentificador().getTipo().isCPF())
					pessoa.getIdentificador().setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));
				else
					pessoa.getIdentificador().setPaisExpedidor(pessoa.getPais());
				pessoa.getIdentificador().setPessoa(pessoa);
				saveOrUpdate(pessoa.getIdentificador());
			}
		}
	}
	
	/**
	 * Método responsável em atualizar o email do Docente no cadastro
	 * 
	 * @param pessoa
	 * @throws DAOException
	 */
	private void cadastraAtualizaCorreioEletronico(PessoaFisicaPre pessoa) throws DAOException{
		if(pessoa.getCorreioEletronico() != null){
			
			long idEmail = getDao(CorreioEletronicoPreDao.class).findIdCorreioEletronico(
					pessoa.getId(), pessoa.getCorreioEletronico().getDsCorreioEletronico());
			
			if(idEmail > 0)
				pessoa.getCorreioEletronico().setId(idEmail);
			
			List<Long> ids = getDao(CorreioEletronicoPreDao.class).findIdsOutrosEmailsPrincipaisByPessoa(pessoa.getId(), pessoa.getCorreioEletronico().getId());
			if (ids != null && !ids.isEmpty())
				getGenericDao().updateField(CorreioEletronicoPre.class, ids, "inPrincipalFinalidade", 'N');
			
			pessoa.getCorreioEletronico().setFinalidadeEndereco(new TipoFinalidadeEndereco(TipoFinalidadeEndereco.CONTATO));
			pessoa.getCorreioEletronico().setEmailPrincipal(true);
			pessoa.getCorreioEletronico().setPessoa(pessoa);
			saveOrUpdate(pessoa.getCorreioEletronico());
		}
	}
	
	/**
	 * Método responsável em atualizar a abreviatura de nome do Docente no cadastro
	 * 
	 * @param pessoa
	 * @throws DAOException
	 */
	private void cadastraAtualizaAbreviatura(PessoaFisicaPre pessoa) throws DAOException{
		Map<String, Long> abreviaturas = getDao(NomeAbntPreDao.class).findAbreviaturasByPessoa(pessoa.getId());
		
		if(!ValidatorUtil.isEmpty(pessoa.getNomesAbreviadosRemovidos())){
			for(NomeAbntPre a : pessoa.getNomesAbreviadosRemovidos()){
				if(abreviaturas.containsKey(a.getNmAbreviadoAbnt())){
					a.setId(abreviaturas.get(a.getNmAbreviadoAbnt()));
					remove(a);
				}
			}
		}
		
		if(!ValidatorUtil.isEmpty(pessoa.getNomesAbreviados())){
			for(NomeAbntPre a : pessoa.getNomesAbreviados()){
				if(abreviaturas.containsKey(a.getNmAbreviadoAbnt()))
					a.setId(abreviaturas.get(a.getNmAbreviadoAbnt()));
				
				if(a.isNomeAbntPrincipal())
					a.setInPrincipal('S');
				else
					a.setInPrincipal('N');
				
				a.setPessoaFisica(pessoa);
				saveOrUpdate(a);
			}
		}
	}
	
	/**
	 * Método responsável pela atualização de titulação do Docente no cadastro
	 * 
	 * @param pessoa
	 * @throws DAOException
	 */
	private void cadastraAtualizaTitulo(PessoaFisicaPre pessoa) throws DAOException{
		if(pessoa.getTituloPessoaFisica() != null && !ValidatorUtil.isEmpty(pessoa.getTituloPessoaFisica().getGrauAcademico())){
			
			long idTitulo = getDao(TituloPessoaFisicaPreDao.class).findIdTitulo(pessoa.getId(), pessoa.getTituloPessoaFisica().getGrauAcademico().getId());
			
			if(idTitulo > 0)
				pessoa.getTituloPessoaFisica().setId(idTitulo);
			
			if(ValidatorUtil.isEmpty(pessoa.getTituloPessoaFisica().getAreaConhecimento()))
				pessoa.getTituloPessoaFisica().setAreaConhecimento(null);
			
			pessoa.getTituloPessoaFisica().setPessoaFisica(pessoa);
			saveOrUpdate(pessoa.getTituloPessoaFisica());
		}
	}
	
	/**
	 * Responsável por atualizar os Docentes de uma proposta
	 * 
	 * @param docente
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void atualizar(PropostaDocente docente) throws NegocioException, DAOException{
		if(!ValidatorUtil.isEmpty(docente)){
			for(PropostaQuantProducaoDocente p : docente.getProducoesComplementares()){
				p.setPropostaDocente(docente);
				saveOrUpdate(p);
			}
			
			update(docente);
		}
	}

	@Asynchronous
	public void copiarDocentesPrograma(PropostaPrograma proposta, String dsCorreioEletronico) throws DAOException {
		activateSessionContext();
		
		List<Docente> docentesPrograma = getDao(DocenteDao.class).findGeral(CalendarUtil.getAnoAtual(), proposta.getPrograma().getId(), null,
				Arrays.asList(CategoriaDocente.COLABORADOR, CategoriaDocente.PERMANENTE), proposta.getIntituicaoEnsino().getInstituicao().getId(), null, null, false);
		
		for(Docente d : docentesPrograma) {
			PropostaDocente pd = new PropostaDocente();
			pd.setPertenceIesVinculadaProposta(true);
			pd.setCategoria(getDao(CategoriaDocenteDao.class).findByDocenteAno(d.getId(), CalendarUtil.getAnoAtual()));
			pd.setPropostaPrograma(proposta);
			pd.setPessoaJuridica(getGenericDao().findByPrimaryKey(PessoaJuridica.class, proposta.getIntituicaoEnsino().getInstituicao().getId()));
			
			PessoaFisica pessoa = getDao(PessoaDao.class).findPessoaByIdentificadorRegistrado(d.getPessoa().getDsIdentificadorRegistrado(), 
					d.getPessoa().getTipoIdentificador().getId());
			
			pessoa.setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class).findByPessoa(pessoa.getId()));
			
			List<NomeAbnt> abreviaturas = getDao(NomeAbntDao.class).findAllByPessoaFisica(d.getPessoa().getId());
			if(!ValidatorUtil.isEmpty(abreviaturas)){
				pessoa.setNomesAbreviados(abreviaturas);
				for(NomeAbnt a : abreviaturas)
					a.setNomeAbntPrincipal(a.isPrincipal());
			}
			
			CorreioEletronico email = getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(d.getPessoa().getId());
			if(!ValidatorUtil.isEmpty(email))
				pessoa.setCorreioEletronico(email);
			
			TituloPessoaFisica titulo = getDao(TituloPessoaFisicaDao.class).findTituloMaisRecenteByPessoa(d.getPessoa().getId());
			if(!ValidatorUtil.isEmpty(titulo))
				pessoa.setTituloPessoaFisica(titulo);
			
			pd.setPessoa(CorporativoConverter.parsePessoaFisicaPre(pessoa));
			pd.getPessoa().setTituloPessoaFisica(CorporativoConverter.parseTituloPessoaFisicaPre(titulo));
			pd.setHorasDedicacaoIes(1l);
			pd.setHorasDedicacaoPrograma(1l);
			
			try {
				cadastrarDocente(pd);
			} catch (NegocioException e) {
				e.printStackTrace();
			} catch (DAOException e) {
				e.printStackTrace();
			} 
		}
		
		String conteudo = 
				"Prezado(a) Coordenador(a),<br><br>" +
				"A importação da lista dos docentes do Programa foi concluída. <br>" +
				"Em caso de dúvidas, entre em contato com a CAPES para maiores esclarecimentos.<br><br>" + 
				"Dados da Proposta: <br>" + 
				"Número/Ano: <b>" + proposta.getNumeroAno() + "</b><br>" +
				"Instituição de Ensino: <b>" + proposta.getIntituicaoEnsino().getInstituicao().getNomeSigla() + "</b><br>" +
				"Programa: <b>" + (ValidatorUtil.isEmpty(proposta.getPrograma()) ? proposta.getNomePrograma() : proposta.getPrograma().getNome()) + "</b><br>" +
				"Coordenador(a): <b>" + proposta.getPessoa().getNmPessoa() + "</b><br><br>" ;
		
		enviarEmail(dsCorreioEletronico, "Comunicado de importação de lista de docentes", conteudo);
		
		deactivateSessionContext();
	}
	
	
	private void activateSessionContext() {
		boundSessionContext.associate(sessionContext.getContextData());
		boundSessionContext.activate();
		getInfoUsuario().newUsuario(getUsuarioPublico());
	}
	
	/**
	 * Desativa o contexto de sessão
	 */
	private void deactivateSessionContext() {
		boundSessionContext.deactivate();
	}

}
