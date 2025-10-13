package br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.factory_dao.facade.FacadeFabricaDao;
import br.gov.capes.comum.factory_dominio.facade.FacadeFabricaDominio;
import br.gov.capes.comum.factory_negocio.facade.FacadeFabricaNegocio;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.VeiculoPublicacaoAdapter;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dao.PessoaFisicaDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.IdentificadorSolicitacaoCadastroVeiculo;
import br.gov.capes.sucupira.coletaonline.dominio.SolicitacaoCadastroVeiculo;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.InteressadoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCadastroVeiculoDao;
import br.gov.capes.webqualislegado.negocio.ProcessadorWebQualis;

/**
 * Responsável por realizar as validações das regras de negócio do cadastro de veículos.
 * 
 * @author Bernardo Souza
 *
 */
@Stateless
public class ProcessadorSolicitacaoCadastroVeiculo extends ProcessadorSolicitacao<SolicitacaoCadastroVeiculo>{
	
	/** Responsável pelas consultas de solicitação de cadastro de veículo */
	@Inject
	private SolicitacaoCadastroVeiculoDao daoSol;
	
	@Inject
	private ProcessadorWebQualis processadorWebQualis;
	
	/** Responsável pelas consultas de coordenador */
	@Inject
	private PessoaDao pessoaDao;
	
	@Inject
	private PessoaFisicaDao pessoaFisicaDao;
	
	/** Responsável pelas consultas referente ao coordenador de programa */
	@Inject
	private CoordenadorProgramaDao coordenadorDao;
	
	@Inject
	private CorreioEletronicoDao correioDao;
	
	private boolean validateSolicitar(SolicitacaoCadastroVeiculo solicitacao) throws NegocioException, DAOException {
		// Verifica se já existe um veículo cadastrado com o identificador informado
		if (FacadeFabricaDao.getFabricaQualis().getIdentificadorVeiculoDao().existeCodigoIdentificador(solicitacao.getIdentificadorSolicitacaoCadastroVeiculo().getCdIdentificadorRegistrado()))
			throw new NegocioException("O veículo com o identificador informado já se encontra cadastrado na Plataforma Sucupira.");
		
		// Busca a última situação de uma solicitação previamente cadastrada para o identificador informado
		SolicitacaoCadastroVeiculo solicitacaoAnterior = getDao(SolicitacaoCadastroVeiculoDao.class).findSolicitacaoCadastroVeiculo(solicitacao.getIdentificadorSolicitacaoCadastroVeiculo().getCdIdentificadorRegistrado());

		// Se achou alguma solicitação, faz a verificação de situações. Se não achou, vai direto pro cadastro da solicitação.
		if (ValidatorUtil.isNotEmpty(solicitacaoAnterior)) {
			// Se já houver uma solicitação homologada para o identificador informado, informa ao usuário e sai do caso de uso
			if (solicitacaoAnterior.getStatus().isHomologado()) {
				throw new NegocioException("O veículo com o identificador informado já se encontra cadastrado na Plataforma Sucupira.");
			// Se a solicitação anterior estiver em alguma fase de pendência, e o usuário solicitante for diferente do usuário inicial da solicitação, cadastra o mesmo como interessado.
			} else if (solicitacaoAnterior.getStatus().isSolicitacaoPendente()) {
				if (ValidatorUtil.isEmpty(getUsuarioPublico())) {
					if (solicitacao.getSolicitacao().getRelacionamento().equals(solicitacaoAnterior.getSolicitacao().getRelacionamento()))
						throw new NegocioException("Já existe uma solicitação pendente de homologação para o veículo informado. Para maiores informações, envie um e-mail para qualis@capes.gov.br.");
					else {
						solicitacao.getSolicitacao().setId(solicitacaoAnterior.getSolicitacao().getId());
						solicitacao.getSolicitacao().setRelacionamento(getGenericDao().findByPrimaryKey(RelacionamentoPessoa.class, solicitacao.getSolicitacao().getRelacionamento().getId()));
						
						solicitacaoAnterior.setInteressados(getGenericDao().findByField(InteressadoSolicitacao.class, "solicitacao.id", solicitacaoAnterior.getSolicitacao().getId()));
						
						// Verifica se o usuário fazendo a solicitação já está cadastrado como interessado
						boolean interessadoJaCadastrado = false;
						for (InteressadoSolicitacao interessado : solicitacaoAnterior.getInteressados()) {
							if (interessado.getRelacionamento().equals(solicitacao.getSolicitacao().getRelacionamento()))
								interessadoJaCadastrado = true;
						}
						
						if (!interessadoJaCadastrado)
							registrarInteressado(solicitacao);
						return false;
					}
				} else
					throw new NegocioException("Já existe uma solicitação pendente de homologação para o veículo informado. Para maiores informações, envie um e-mail para qualis@capes.gov.br.");
			}
		}
		
		return true;
	}
	
	/**
	 * Responsável por solicitar o cadastro de veículo através do coordenador de programa
	 * 
	 * @param solicitacao
	 * @throws NegocioException 
	 * @throws DAOException
	 */
	public void solicitar(SolicitacaoCadastroVeiculo solicitacao) throws NegocioException, DAOException {
		if (!validateSolicitar(solicitacao))
			return;
		
		// Se não houver uma solicitação prévia, ou a última tiver sido recusada, cadastra uma nova solicitação de cadastro de veículo
		solicitacao.getSolicitacao().setTipo(getGenericDao().findByPrimaryKey(TipoSolicitacao.class, TipoSolicitacao.CADASTRO_VEICULO));
		solicitacao.getSolicitacao().setNumero(processadorSequencial.gerarProximoNumeroSequencial(solicitacao.getSolicitacao().getTipo()));
		solicitacao.getSolicitacao().setAno(CalendarUtil.getAnoAtual());
		solicitacao.setDataSolicitacao(new Date());
		
		if(ValidatorUtil.isNotEmpty(solicitacao.getPropostaPrograma()) && ValidatorUtil.isEmpty(solicitacao.getUsuarioSolicitacao()))
			solicitacao.setUsuarioSolicitacao(null);
		
		daoSol.save(solicitacao.getSolicitacao());
		daoSol.save(solicitacao);
		
		solicitacao.getIdentificadorSolicitacaoCadastroVeiculo().setTipoProducaoQualis(solicitacao.getTipoProducaoQualis());
		if(ValidatorUtil.isNotEmpty(solicitacao.getIdentificadorSolicitacaoCadastroVeiculo().getCdIdentificadorRegistrado()))
			daoSol.save(solicitacao.getIdentificadorSolicitacaoCadastroVeiculo());
		
		alterarStatus(solicitacao.getSolicitacao(), StatusSolicitacao.AUTORIZADA);
	}
	
	/**
	 * Responsável por registrar um interessado no cadastro de um veículo
	 * 
	 * @param solicitacao
	 * @throws DAOException
	 */
	private void registrarInteressado(SolicitacaoCadastroVeiculo solicitacao) throws DAOException {
		InteressadoSolicitacao interessado = super.registrarInteressado(solicitacao.getSolicitacao());
		
		if(solicitacao.getInteressados() == null)
			solicitacao.setInteressados(new ArrayList<InteressadoSolicitacao>());
		
		solicitacao.setSolicitacao(interessado.getSolicitacao());
		
		solicitacao.getInteressados().add(interessado);
	}
	
	/**
	 * Responsável por reenviar o cadastro de veículo através do coordenador de programa
	 * 
	 * @param solicitacao
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void reEnviar(SolicitacaoCadastroVeiculo solicitacao) throws NegocioException, DAOException {
		validateReenviar(solicitacao);
		
		daoSol.save(solicitacao.getSolicitacao());
		daoSol.save(solicitacao);
		
		solicitacao.getIdentificadorSolicitacaoCadastroVeiculo().setTipoProducaoQualis(solicitacao.getTipoProducaoQualis());
		if(ValidatorUtil.isNotEmpty(solicitacao.getIdentificadorSolicitacaoCadastroVeiculo().getCdIdentificadorRegistrado()))
			daoSol.save(solicitacao.getIdentificadorSolicitacaoCadastroVeiculo());
		
		alterarStatus(solicitacao.getSolicitacao(), StatusSolicitacao.AUTORIZADA);
	}

	private void validateReenviar(SolicitacaoCadastroVeiculo solicitacao) throws NegocioException {
		// Busca a última situação de uma solicitação previamente cadastrada para o identificador informado
		SolicitacaoCadastroVeiculo solicitacaoAnterior = getDao(SolicitacaoCadastroVeiculoDao.class).findSolicitacaoCadastroVeiculo(solicitacao.getIdentificadorSolicitacaoCadastroVeiculo().getCdIdentificadorRegistrado());
		
		// Verifica se é a solicitação anterior cadastrada no banco é a mesma solicitação que deseja-se enviar
		if (ValidatorUtil.isNotEmpty(solicitacaoAnterior) && solicitacaoAnterior.getId() != solicitacao.getId()) {
			// Se for diferente, verifica todas as validações necessárias para que a nova solicitação esteja apta a ser enviada
			if (FacadeFabricaDao.getFabricaQualis().getIdentificadorVeiculoDao().existeCodigoIdentificador(solicitacao.getIdentificadorSolicitacaoCadastroVeiculo().getCdIdentificadorRegistrado()))
				throw new NegocioException("O veículo com o identificador informado já se encontra cadastrado na Plataforma Sucupira.");

			// Se achou alguma solicitação, faz a verificação de situações. Se não achou, vai direto pro cadastro da solicitação.
			if (ValidatorUtil.isNotEmpty(solicitacaoAnterior)) {
				// Se já houver uma solicitação homologada para o identificador informado, informa ao usuário e sai do caso de uso
				if (solicitacaoAnterior.getStatus().isHomologado()) {
					throw new NegocioException("O veículo com o identificador informado já se encontra cadastrado na Plataforma Sucupira.");
				// Se a solicitação anterior estiver em alguma fase de pendência, informa ao usuário que já existe uma pendente, e como essa solicitação é diferente, ele não é cadastrado como interessado
				} else if (solicitacaoAnterior.getStatus().isSolicitacaoPendente())
					throw new NegocioException("Já existe uma solicitação pendente de homologação para o veículo informado. Para maiores informações, envie um e-mail para qualis@capes.gov.br.");
			}
		}
	}
	
	/**
	 * Método dummy. A solicitação em questão não passa por autorização da pró-reitoria
	 * 
	 * @param solicitacao
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void autorizar(SolicitacaoCadastroVeiculo solicitacao) throws DAOException, NegocioException {
	}

	/**
	 * Responsável por homologar a solicitação de cadastro do veículo
	 * 
	 * @param solicitacao
	 * @throws DAOException
	 */
	public void homologar(SolicitacaoCadastroVeiculo solicitacao) throws NegocioException, DAOException {

		IdentificadorSolicitacaoCadastroVeiculo identificadorBD = solicitacao.getIdentificadorSolicitacaoCadastroVeiculo();
		if(!ValidatorUtil.isEmpty(identificadorBD))
			remove(identificadorBD);
		
		save(solicitacao);
		
		VeiculoPublicacaoAdapter veiculo = FacadeFabricaDominio.getFabricaQualis().newVeiculoPublicacao();
		veiculo = FacadeFabricaNegocio.getFabricaQualis().getProcessadorVeiculo().cadastrarVeiculoPeriodico(solicitacao.getNmVeiculo(), solicitacao.getIdentificadorSolicitacaoCadastroVeiculo().getCdIdentificadorRegistrado(), "Solicitação de Cadastro de Veículo");
		
//		processadorWebQualis.cadastrarVeiculo(veiculo.getId(), veiculo.getSubtipoProducao().getTipoProducaoQualis().getId(), veiculo.getTitulo());
		
//		processadorWebQualis.cadastrarIdentificadorVeiculo(veiculo.getIdentificador().getId(), veiculo.getId(), veiculo.getIdentificador().getTipo().getId(), veiculo.getIdentificador().getCodigo());
		
		solicitacao.setIdVeiculoPublicacao(veiculo.getId());
		update(solicitacao);

		//Alterando o status da solicitação.
		alterarStatus(solicitacao.getSolicitacao(), StatusSolicitacao.HOMOLOGADA);
		notificarUsuario(solicitacao);
	}
	
	/**
	 * Responsável por retornar a solicitação de cadastro de veículo
	 * 
	 * @param solicitacao
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void retornar(SolicitacaoCadastroVeiculo solicitacao) throws DAOException, NegocioException {
		alterarStatus(solicitacao.getSolicitacao(), StatusSolicitacao.RETORNADA);
		notificarUsuario(solicitacao);
	}

	/**
	 * Responsável por recusar a solicitação de cadastro de veículo
	 * 
	 * @param solicitacao
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void recusar(SolicitacaoCadastroVeiculo solicitacao) throws DAOException, NegocioException {
		alterarStatus(solicitacao.getSolicitacao(), StatusSolicitacao.RECUSADA);
		notificarUsuario(solicitacao);
	}
	
	/**
	 * Responsável por enviar um email de notificação
	 * 
	 * @param solicitacao
	 * @throws DAOException 
	 */
	protected void notificarUsuario(SolicitacaoCadastroVeiculo solicitacao) throws DAOException {
		String data = new SimpleDateFormat("dd/MM/yyyy").format(solicitacao.getSolicitacao().getDataSolicitacao());

		String conteudo = 
			"Caro(a) "+ (ValidatorUtil.isNotEmpty(solicitacao.getUsuarioSolicitacao())?solicitacao.getUsuarioSolicitacao().getSubPapel().getTipoPapel().getDescricao()
					:"Proponente da Proposta")+",<br><br>" +
			"A solicitação de cadastro de veículo com os seguintes dados:" +"<br><br>" +
			"Número da Solicitação: <b>" + solicitacao.getSolicitacao().getNumero() +"/"+ solicitacao.getSolicitacao().getAno() +"</b><br>" +
			"Instituição de Ensino: <b>" + solicitacao.getIes().getNmPessoa() + " (" + solicitacao.getIes().getSgInstituicaoEnsino() + ")</b>";
		
			
		if(ValidatorUtil.isNotEmpty(solicitacao.getPrograma().getDescricao()))
			conteudo +="</b><br>Programa: <b>" + solicitacao.getPrograma().getDescricao() + "</b>";
		
		conteudo += "<br>Data da Solicitação: <b>"+ data +"</b><br>" +
			"Título do Veículo: <b>"+ solicitacao.getNmVeiculo() +"</b><br>" +
			"ISSN: <b>" + solicitacao.getIdentificadorSolicitacaoCadastroVeiculo().getCdIdentificadorRegistrado() +"</b><br>" +
			"foi analisada  no dia <b>" + StringUtil.formataData(new Date()) + "</b> e apresenta a situação atual de <b>" + solicitacao.getSolicitacao().getStatus().getDescricao() + "</b><br>" ;
			
		if(ValidatorUtil.isNotEmpty(solicitacao.getParecerGestorDavHomologacao()))
			 conteudo += "</b>Parecer: <b>" + solicitacao.getParecerGestorDavHomologacao() + "</b><br>";

		if(ValidatorUtil.isNotEmpty(solicitacao.getProgramasInteressados())){
			conteudo += "<br></b>Programa(s) Interessado(s): <br>";
			for(InteressadoSolicitacao p : solicitacao.getProgramasInteressados())
			    if( p.getProgramaInstituicaoEnsino()!=null && p.getProgramaInstituicaoEnsino().getPrograma()!=null
                        &&  ValidatorUtil.isNotEmpty(p.getProgramaInstituicaoEnsino().getPrograma().getNome())
                        &&  ValidatorUtil.isNotEmpty(p.getProgramaInstituicaoEnsino().getPrograma().getCodigo())
                        && p.getProgramaInstituicaoEnsino().getInstituicaoEnsino()!=null
                        && ValidatorUtil.isNotEmpty(p.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getSgInstituicaoEnsino())
                ) {
			        conteudo += "<b>" + p.getProgramaInstituicaoEnsino().getPrograma().getNome() +" (" + p.getProgramaInstituicaoEnsino().getPrograma().getCodigo() + "), "+ p.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getSgInstituicaoEnsino() +"</b> - Data da Solicitação: <b>" + new SimpleDateFormat("dd/MM/yyyy").format(p.getDataSolicitacao())+"</b><br>";
                }

		}

            if(ValidatorUtil.isNotEmpty(solicitacao.getInstituicoesInteressadas())){
			conteudo += "<br></b>Instituição(ões) de Ensino Interessada(s): <br>";
			for(InteressadoSolicitacao pies : solicitacao.getInstituicoesInteressadas())
				conteudo += "<b>" + pies.getRelacionamento().getSuperPapel().getPessoa().getNmPessoa()+ "</b> - Data da Solicitação: <b>" + new SimpleDateFormat("dd/MM/yyyy").format(pies.getSolicitacao().getDataSolicitacao())  +" </b><br>";
		}
		
		String contatos = "";
		if (solicitacao.getUsuarioSolicitacao() != null)
			if(solicitacao.getUsuarioSolicitacao().getSubPapel().getTipoPapel().isProReitor()) {
				CorreioEletronico correio = pessoaFisicaDao.findEmailPessoaFisica(solicitacao.getUsuarioSolicitacao().getPessoa().getId());
				contatos = correio.getDsCorreioEletronico();
			}else
				contatos = coordenadorDao.findEmailByRelacionamento(solicitacao.getUsuarioSolicitacao().getId());
		
		
		
		else if (solicitacao.getPropostaPrograma() != null)
			contatos = correioDao.findEmailPrincipal(solicitacao.getPropostaPrograma().getPessoa().getId());
		
		if(solicitacao.getInteressados() != null && !solicitacao.getInteressados().isEmpty()){
			for(InteressadoSolicitacao i : solicitacao.getInteressados())
					contatos += "; " + i.getEmail();
		}
		enviarEmail(contatos, "Solicitação de Cadastro de Veículo", conteudo);
	}
	
}	