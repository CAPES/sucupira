package br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio;

import java.util.ArrayList;
import java.util.Date;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dao.PessoaJuridicaDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.EnderecoURL;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.service.ServicoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.FinanciadorDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Financiador;
import br.gov.capes.sucupira.gestaoppg.dominio.InteressadoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.SolAgenciaFomentoPF;
import br.gov.capes.sucupira.gestaoppg.dominio.SolAgenciaFomentoPJ;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoFinanciador;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.InteressadoSolicitacaoDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoFinanciadorDao;

/**
 * Responsável por realizar as validações das regras de negócio do cadastro de financiador.
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorSolicitacaoFinanciador extends ProcessadorSolicitacao<SolicitacaoFinanciador>{
	
	/** Responsável pelas consultas referentes solicitação de financiador */
	@Inject
	private SolicitacaoFinanciadorDao daoSolFinanciador;
	
	/** Responsável pelas consultas referente a coordenador */
	@Inject
	private PessoaDao pessoaDao;
	
	/** Responsável pelas consultas referentes a financiador */
	@Inject
	private FinanciadorDao financiadorDao;
	
	/** Responsável pela gerência de pessoas */
	@Inject
	private ServicoPessoa servicoPessoa;
	
	/** Representa a pessoa jurídica */
	@Inject
	private PessoaJuridicaDao pessoaJuridicaDao;
	
	/**
	 * Responsável por solicitar o cadastro de financiador através do coordenador de programa
	 * 
	 * @param solicitacao
	 * @throws NegocioException 
	 * @throws DAOException
	 */
	public void solicitar(SolicitacaoFinanciador solicitacao) throws NegocioException, DAOException{
		
		solicitacao.getSolicitacao().setTipo(getGenericDao().findByPrimaryKey(TipoSolicitacao.class, TipoSolicitacao.CADASTRO_FINANCIADOR));				
		solicitacao.getSolicitacao().setNumero(processadorSequencial.gerarProximoNumeroSequencial(solicitacao.getSolicitacao().getTipo()));
		solicitacao.getSolicitacao().setAno(CalendarUtil.getAnoAtual());
		
		
		if(solicitacao.isTipoPessoaJuridica())
			solicitacaoPessoaJuridica(solicitacao);
		else
			solicitacaoPessoaFisica(solicitacao);
	}
	
	/**
	 * Faz a solicitação para Financiador
	 * 
	 * @param solicitacao
	 * @throws NegocioException
	 * @throws DAOException
	 */
	private void solicitacaoPessoaJuridica(SolicitacaoFinanciador solicitacao) throws NegocioException, DAOException{
		
		validatePessoaJuridica(solicitacao);
		
		Long idSolExistente = daoSolFinanciador.findSolicitacaoExistenteEmProgresso(solicitacao.getDadosPessoaJuridica().getDsIdentificadorRegistrado(), solicitacao.getDadosPessoaJuridica().getTipoIdentificadorRegistrado().getId());
		if(ValidatorUtil.isNotEmpty(idSolExistente)) {
			if(getDao(InteressadoSolicitacaoDao.class).existeInteressado(idSolExistente, solicitacao.getSolicitacao().getRelacionamento().getId())) {
				throw new NegocioException("O interesse deste programa ou instituição de ensino nesta solicitação já foi contabilizada e enviada para a CAPES.");
			} else {
				solicitacao.getSolicitacao().setId(idSolExistente);
				registrarInteressado(solicitacao);
			}
		} else {
			solicitacao.setDataSolicitacao(new Date());
			solicitacao.getSolicitacao().setObservacao(solicitacao.getDescricao());
			
			//daoSolFinanciador.save(solicitacao);
			save(solicitacao.getSolicitacao());
			solicitacao.getDadosPessoaJuridica().setUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
			solicitacao.getDadosPessoaJuridica().setUltimaAlteracao(new Date());
			copiarDadosPessoaJuridica(solicitacao, solicitacao.getDadosPessoaJuridica());
			save(solicitacao.getDadosPessoaJuridica());
			
			//alterarStatus(solicitacao.getSolicitacao(), StatusSolicitacao.ENVIADA);
			//OBS.: Não é mais necessária a autorização do Pró-Reito, vai direto para a DAV.
			alterarStatus(solicitacao.getDadosPessoaJuridica().getSolicitacao(), StatusSolicitacao.AUTORIZADA);
		}
	}
	
	/**
	 * Faz a solicitação para Financiador
	 * 
	 * @param solicitacao
	 * @throws NegocioException
	 * @throws DAOException
	 */
	private void solicitacaoPessoaFisica(SolicitacaoFinanciador solicitacao) throws NegocioException, DAOException{
		solicitacao.getDadosPessoaFisica().setDsIdentificadorRegistrado(StringUtil.formataCpfCnpj(solicitacao.getDadosPessoaFisica().getDsIdentificadorRegistrado()));
		
		validatePessoaFisica(solicitacao);

		Long idSolExistente = daoSolFinanciador.findSolicitacaoExistenteEmProgresso(solicitacao.getDadosPessoaFisica().getDsIdentificadorRegistrado(), solicitacao.getDadosPessoaFisica().getTipoIdentificadorRegistrado().getId());
		
		if( idSolExistente != null && idSolExistente > 0 ) {
			if(getDao(InteressadoSolicitacaoDao.class).existeInteressado(idSolExistente,	solicitacao.getSolicitacao().getRelacionamento().getId())) {
				throw new NegocioException("O interesse deste programa ou instituição de ensino nesta solicitação já foi contabilizada e enviada para a CAPES.");
			} else {
				solicitacao.getSolicitacao().setId(idSolExistente);
				registrarInteressado(solicitacao);
			}
		} else {
			solicitacao.setDataSolicitacao(new Date());
			solicitacao.getSolicitacao().setObservacao(solicitacao.getDescricao());
			
			//daoSolFinanciador.save(solicitacao);
			save(solicitacao.getSolicitacao());
			solicitacao.getDadosPessoaFisica().setUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
			solicitacao.getDadosPessoaFisica().setUltimaAlteracao(new Date());
			copiarDadosPessoaFisica(solicitacao, solicitacao.getDadosPessoaFisica());
			
			save(solicitacao.getDadosPessoaFisica());
			
			//alterarStatus(solicitacao.getSolicitacao(), StatusSolicitacao.ENVIADA);
			//OBS.: Não é mais necessária a autorização do Pró-Reito, vai direto para a DAV.
			alterarStatus(solicitacao.getDadosPessoaFisica().getSolicitacao(), StatusSolicitacao.AUTORIZADA);
			
		}
	}
	
	private void copiarDadosPessoaJuridica(SolicitacaoFinanciador solicitacao, SolAgenciaFomentoPJ dados) {
		
		dados.setSolicitacao(solicitacao.getSolicitacao());
		dados.setPapelPessoa(solicitacao.getPapelPessoa());
		dados.setTipoAgenciaFomento(solicitacao.getTipoAgenciaFomento());
		
	}
	
	private void copiarDadosPessoaFisica(SolicitacaoFinanciador solicitacao, SolAgenciaFomentoPF dados) {
		
		dados.setSolicitacao(solicitacao.getSolicitacao());
		dados.setPapelPessoa(solicitacao.getPapelPessoa());
		dados.setTipoAgenciaFomento(solicitacao.getTipoAgenciaFomento());
		
	}
	
	/**
	 * Responsável por registrar um interessado no cadastro de um financiador
	 * 
	 * @param solicitacao
	 * @throws DAOException
	 */
	private void registrarInteressado(SolicitacaoFinanciador solicitacao) throws DAOException{
		InteressadoSolicitacao interessado = super.registrarInteressado(solicitacao.getSolicitacao());
		
		if(solicitacao.getInteressados() == null)
			solicitacao.setInteressados(new ArrayList<InteressadoSolicitacao>());
		
		solicitacao.setSolicitacao(interessado.getSolicitacao());
		
		solicitacao.getInteressados().add(interessado);
	}

	/**
	 * Responsável por reenviar o cadastro de financiador através do coordenador de programa
	 * 
	 * @param solicitacao
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void reEnviar(SolicitacaoFinanciador solicitacao) throws NegocioException, DAOException{
		solicitacao.getSolicitacao().setObservacao(solicitacao.getDescricao());
		
		if(solicitacao.isTipoPessoaJuridica()) {
			
			if(ValidatorUtil.isEmpty(solicitacao.getDadosPessoaJuridica().getNaturezaJuridica())) {
				solicitacao.getDadosPessoaJuridica().setNaturezaJuridica(null);
			}
			
			daoSolFinanciador.update(solicitacao.getDadosPessoaJuridica());
			
		}
		else {
			daoSolFinanciador.update(solicitacao.getDadosPessoaFisica());
		}
		
		daoSolFinanciador.update(solicitacao.getSolicitacao());
		daoSolFinanciador.update(solicitacao);
		
		alterarStatus(solicitacao.getSolicitacao(), StatusSolicitacao.AUTORIZADA);
	}
	
	/**
	 * Responsável por autorizar a solicitação de cadastro do financiador através do Pró-Reitor
	 * 
	 * @param solicitacao
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void autorizar(SolicitacaoFinanciador solicitacao) throws DAOException, NegocioException{
		alterarStatus(solicitacao.getSolicitacao(), StatusSolicitacao.AUTORIZADA);
		solicitacao.setStatus(solicitacao.getSolicitacao().getStatus());
		notificarUsuario(solicitacao);
	}

	/**
	 * Responsável por homologar a solicitação de cadastro do financiador através da CAPES
	 * 
	 * @param solicitacao
	 * @throws Exception 
	 */
	public void homologar(SolicitacaoFinanciador solicitacao) throws Exception{
		
		Pessoa pessoaJuridicaIES = null;
		PessoaFisica pessoaFisica = new PessoaFisica();
		PapelPessoa papel = new PapelPessoa();
		Date hoje = new Date();
		

		
		//Carregando dados Identificador registrado
		IdentificadorRegistrado identificador = new IdentificadorRegistrado();
		
		if(solicitacao.isTipoPessoaJuridica()){
			identificador.setPaisExpedidor(solicitacao.getDadosPessoaJuridica().getPais());
			identificador.setTipoIdentificadorRegistrado(solicitacao.getDadosPessoaJuridica().getTipoIdentificadorRegistrado());
			identificador.setNumeroIdentificadorRegistrado(solicitacao.getDadosPessoaJuridica().getDsIdentificadorRegistrado());
		}else{
			identificador.setPaisExpedidor(solicitacao.getDadosPessoaFisica().getPais());
			identificador.setTipoIdentificadorRegistrado(solicitacao.getDadosPessoaFisica().getTipoIdentificadorRegistrado());
			identificador.setNumeroIdentificadorRegistrado(solicitacao.getDadosPessoaFisica().getDsIdentificadorRegistrado());
		}
		
		identificador.setDsUsuarioUltimaAlteracao(solicitacao.getUsuarioUltimaAlteracao());
		identificador.setDhUltimaAlteracao(hoje);
		
		
		//Carregar dados do banco
		if(solicitacao.isTipoPessoaJuridica()){
			//Busca a pessoa no banco
			PessoaJuridica juridicaAux =  new PessoaJuridica();
			
			if(solicitacao.getDadosPessoaJuridica().isEstrangeiro())
				juridicaAux = pessoaJuridicaDao.findPessoaJuridicaByIdentificador(TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL, solicitacao.getDadosPessoaJuridica().getDsIdentificadorRegistrado());
			else
				servicoPessoa.carregarPessoaJuridica(solicitacao.getDadosPessoaJuridica().getDsIdentificadorRegistrado(), juridicaAux, getUsuarioLogado().getLogin());
			
			//Caso exista seta os dados
			if(juridicaAux != null && juridicaAux.getId() != 0){
				if(juridicaAux.getTpPessoa() == Pessoa.TIPO_IES.charAt(0))
					pessoaJuridicaIES = (InstituicaoEnsino) servicoPessoa.recuperarPessoaServico(juridicaAux.getId());
				else
					pessoaJuridicaIES = juridicaAux;
			}else{
				pessoaJuridicaIES = new PessoaJuridica();
				
				//caso nao exista seta o identificador
				((PessoaJuridica)pessoaJuridicaIES).setIdentificadoresRegistrados(new ArrayList<IdentificadorRegistrado>());
				((PessoaJuridica)pessoaJuridicaIES).getIdentificadoresRegistrados().add(identificador);
				identificador.setPessoa(pessoaJuridicaIES);
				((PessoaJuridica)pessoaJuridicaIES).setTpPessoa('J');			
				((PessoaJuridica)pessoaJuridicaIES).setCsStatusJuridico(solicitacao.getDadosPessoaJuridica().getStatusJuridico());
				((PessoaJuridica)pessoaJuridicaIES).setDsIdentificadorRegistrado(identificador.getNumeroIdentificadorRegistrado());
				((PessoaJuridica)pessoaJuridicaIES).setIdentificadorRegistrado(identificador);
				((PessoaJuridica)pessoaJuridicaIES).setPaisExpedidor(identificador.getPaisExpedidor());
				((PessoaJuridica)pessoaJuridicaIES).setTipoIdentificador(identificador.getTipoIdentificadorRegistrado());
				((PessoaJuridica)pessoaJuridicaIES).setPais(identificador.getPaisExpedidor());
				((PessoaJuridica)pessoaJuridicaIES).setNmPessoa(solicitacao.getDadosPessoaJuridica().getNomePessoa());
				((PessoaJuridica)pessoaJuridicaIES).setNmFantasiaPessoaJuridica(solicitacao.getDadosPessoaJuridica().getNomeFantasia());
			}
			
			if(pessoaJuridicaIES.getDsIdentificadorRegistrado() == null){
				pessoaJuridicaIES.setDsIdentificadorRegistrado(identificador.getNumeroIdentificadorRegistrado());
				pessoaJuridicaIES.setTipoIdentificador(identificador.getTipoIdentificadorRegistrado());
				pessoaJuridicaIES.setPaisExpedidor(identificador.getPaisExpedidor());
			}
			
			if(((PessoaJuridica)pessoaJuridicaIES).getCsStatusJuridico() == 0){
				((PessoaJuridica)pessoaJuridicaIES).setCsStatusJuridico(solicitacao.getDadosPessoaJuridica().getStatusJuridico());
			}
			
			//Independente seta o resto das informações
			((PessoaJuridica)pessoaJuridicaIES).setCnaeClasse(solicitacao.getDadosPessoaJuridica().getCnaeClasse());
			((PessoaJuridica)pessoaJuridicaIES).setCnaeSubClasse(solicitacao.getDadosPessoaJuridica().getCnaeSubClasse());
			((PessoaJuridica)pessoaJuridicaIES).setNaturezaJuridica(solicitacao.getDadosPessoaJuridica().getNaturezaJuridica());
			
			//Cadastra endereco eletronico
			if(pessoaJuridicaIES.getTpPessoa() != 'I') {
				
				EnderecoURL endereco = new EnderecoURL();
				if(ValidatorUtil.isNotEmpty(solicitacao.getDadosPessoaJuridica().getDsEnderecoEletronico())){
					endereco.setDsUrl(solicitacao.getDadosPessoaJuridica().getDsEnderecoEletronico());
				}
				if(!contemEndereco(pessoaJuridicaIES, endereco)){
					endereco.setPessoa(pessoaJuridicaIES);
					endereco.setFinalidadeEndereco(new TipoFinalidadeEndereco(TipoFinalidadeEndereco.COMERCIAL));
					endereco.setDsUsuarioUltimaAlteracao(solicitacao.getUsuarioUltimaAlteracao());
					endereco.setDhUltimaAlteracao(hoje);
					endereco.setInPrincipalFinalidade("S");
					
					pessoaJuridicaIES.setEnderecosURL(new ArrayList<EnderecoURL>());
					pessoaJuridicaIES.getEnderecosURL().add(endereco);
				}
			} 
			
		}else{
			
			//Busca a pessoa no banco
			PessoaFisica fisicaAux = pessoaDao.findPessoaByIdentificadorRegistrado(solicitacao.getDadosPessoaFisica().getDsIdentificadorRegistrado(), identificador.getTipoIdentificadorRegistrado().getId());
			if(fisicaAux.getId() > 0){
				//Caso exista seta os dados
				pessoaFisica = fisicaAux;
			}else{
				//caso nao exista seta o identificador
				pessoaFisica.setIdentificadoresRegistrados(new ArrayList<IdentificadorRegistrado>());
				pessoaFisica.getIdentificadoresRegistrados().add(identificador);
			}
			//Independente seta o resto das informações
			identificador.setPessoa(pessoaFisica);
			pessoaFisica.setIdentificadorRegistrado(identificador);
			pessoaFisica.setPaisExpedidor(identificador.getPaisExpedidor());
			pessoaFisica.setTipoIdentificador(identificador.getTipoIdentificadorRegistrado());
			pessoaFisica.setPais(identificador.getPaisExpedidor());
			pessoaFisica.setNmPessoa(solicitacao.getDadosPessoaFisica().getNomePessoa());
			pessoaFisica.setDtNascimento(solicitacao.getDadosPessoaFisica().getDataNascimento());
			pessoaFisica.setTpGenero(solicitacao.getDadosPessoaFisica().getGenero());
			pessoaFisica.setDsIdentificadorRegistrado(pessoaFisica.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado());
			
			// Cadastra o email
			CorreioEletronico correioEletronico = getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoaDs(pessoaFisica.getId(), solicitacao.getDadosPessoaFisica().getEmail());
			//31/05/22 - Redmine 42143 - Realizado nova chamada do serviço para atualizar a lista de emails, evitando o erro de PROCESSO.FK_PROCESSO_PESSOA_12
			servicoPessoa.carregarPessoaFisica(solicitacao.getDadosPessoaFisica().getDadosPessoaFisica().getDsIdentificadorRegistrado().replace(".", "").replace("-", ""), pessoaFisica, getUsuarioLogado().getLogin());
			
			if(correioEletronico == null)
				correioEletronico = new CorreioEletronico();
					
			correioEletronico.setPessoa(pessoaFisica);
			correioEletronico.setDsCorreioEletronico(solicitacao.getDadosPessoaFisica().getEmail());
			correioEletronico.setFinalidadeEndereco(new TipoFinalidadeEndereco(TipoFinalidadeEndereco.CONTATO));
			//30/05/22 - Redmine 42143 - Alterado para sempre informar como false o email principal para evitar erro na UK do correio eletrônico.
			correioEletronico.setInPrincipalFinalidade('N');
			correioEletronico.setDhUltimaAlteracao(hoje);
			correioEletronico.setDsUsuarioUltimaAlteracao(solicitacao.getUsuarioUltimaAlteracao());
			
			pessoaFisica.setCorreioEletronico(correioEletronico);
		}
		
		if(solicitacao.isTipoPessoaJuridica()){
			if(pessoaJuridicaIES.isIES())
				servicoPessoa.cadastrarInstuicaoEnsino((InstituicaoEnsino) pessoaJuridicaIES, solicitacao.getDsUsuarioUltimaAlteracao());
			else
				servicoPessoa.cadastrarPessoaJuridica((PessoaJuridica) pessoaJuridicaIES, solicitacao.getDsUsuarioUltimaAlteracao());
			
			papel.setPessoa(pessoaJuridicaIES);
		}else{
			servicoPessoa.cadastrarPessoaFisica(pessoaFisica, solicitacao.getDsUsuarioUltimaAlteracao());	
			papel.setPessoa(pessoaFisica);
		}
		
		papel.getPessoa().setDhUltimaAlteracao(hoje);
		papel.getPessoa().setDsUsuarioUltimaAlteracao(solicitacao.getUsuarioUltimaAlteracao());
		papel.setTipoPapel(new TipoPapelPessoa(TipoPapelPessoa.TIPO_PAPEL_FINANCIADOR));
		papel.setDhUltimaAlteracao(hoje);
		papel.setDsUsuarioUltimaAlteracao(solicitacao.getUsuarioUltimaAlteracao());
		

		servicoPessoa.cadastrarPapel(papel);
		
		Financiador f = getGenericDao().findByPrimaryKey(Financiador.class,papel.getId());
		
		if(ValidatorUtil.isNotEmpty(f)){
			throw new NegocioException("A solicitação de cadastro de financiador não pode ser atendida pois o mesmo já encontra-se cadastrado na base");
		}
		
		Financiador financiador = new Financiador();
		financiador.setId(papel.getId());
		financiador.setDhInicio(hoje);
		financiador.setPapelPessoa(papel);
		financiador.setSolicitacao(solicitacao);
		financiador.setTipoAgenciaFomento(solicitacao.getTipoAgenciaFomento());
		
		pessoaFisica.setPaisExpedidor(null);
		pessoaFisica.setPais(null);
		
		getGenericDao().persist(financiador);
		alterarStatus(solicitacao.getSolicitacao(), StatusSolicitacao.HOMOLOGADA);
		solicitacao.setStatus(solicitacao.getSolicitacao().getStatus());		
		notificarUsuario(solicitacao);
	}
	
	/**
	 * Método responsável por verificar se existe endereço eletrônico
	 * 
	 * @param p
	 * @param endereco
	 * @return
	 */
	private boolean contemEndereco(Pessoa p, EnderecoURL endereco){
		boolean contem  = false;
		if(p.getEnderecosURL() != null){
		for (EnderecoURL end : p.getEnderecosURL()) {
			if(end.getDsUrl().equalsIgnoreCase(endereco.getDsUrl())){
				contem = true;
				break;
			}
		}
		}
		return contem;
	}
	
	/**
	 * Responsável por retornar a solicitação de cadastro de financiador
	 * 
	 * @param solicitacao
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void retornar(SolicitacaoFinanciador solicitacao) throws DAOException, NegocioException{
		
		if(solicitacao.isTipoPessoaJuridica()){
			solicitacao.getDadosPessoaJuridica().setDhUltimaAlteracao(new Date());
			solicitacao.getDadosPessoaJuridica().setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
			update(solicitacao.getDadosPessoaJuridica());
		} else if(!solicitacao.isTipoPessoaJuridica()) {
			solicitacao.getDadosPessoaFisica().setDhUltimaAlteracao(new Date());
			solicitacao.getDadosPessoaFisica().setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
			update(solicitacao.getDadosPessoaFisica());
		}
		
		alterarStatus(solicitacao.getSolicitacao(), StatusSolicitacao.RETORNADA);
		solicitacao.setStatus(solicitacao.getSolicitacao().getStatus());
		notificarUsuario(solicitacao);
	}

	/**
	 * Responsável por recusar a solicitação de cadastro de financiador
	 * 
	 * @param solicitacao
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void recusar(SolicitacaoFinanciador solicitacao) throws DAOException, NegocioException{
		if(solicitacao.isTipoPessoaJuridica()){
			solicitacao.getDadosPessoaJuridica().setDhUltimaAlteracao(new Date());
			solicitacao.getDadosPessoaJuridica().setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
			update(solicitacao.getDadosPessoaJuridica());
		}
		alterarStatus(solicitacao.getSolicitacao(), StatusSolicitacao.RECUSADA);
		solicitacao.setStatus(solicitacao.getSolicitacao().getStatus());
		notificarUsuario(solicitacao);
	}
	
	/**
	 * Responsável por enviar um email de notificação
	 * 
	 * @param solicitacao
	 * @throws DAOException 
	 */
	protected void notificarUsuario(SolicitacaoFinanciador solicitacao) throws DAOException{
		String nomeFinanciador;
		if(solicitacao.isTipoPessoaJuridica())
			nomeFinanciador = solicitacao.getDadosPessoaJuridica().getNomePessoa();
		else
			nomeFinanciador = solicitacao.getDadosPessoaFisica().getNomePessoa();
		
		String conteudo = "";
			
		
		if(solicitacao.getSolicitacao().getRelacionamento().getSubPapel().getTipoPapel().isCoordenadorPrograma()) {
			
			conteudo =  "Caro Coordenador de Programa,<br><br>" +
						"Sua solicitação de cadastro de financiador, com os seguintes dados:<br><br>" +
						"Instituição de Ensino: <b>" + solicitacao.getIes().getNmPessoa() + "</b><br>" +
						"Programa: <b>" + solicitacao.getPrograma().getDescricao() + "</b><br>" +
						"Financiador: <b>" + nomeFinanciador + "</b><br>" +
						"Data da Solicitação: <b>" + StringUtil.formataData(solicitacao.getDataSolicitacao()) + "</b><br>" +
						"Justificativa: <b>" + solicitacao.getDescricao() + "</b><br><br>" +
						"foi analisada por <b>" + pessoaDao.findNomeByIdentificador(solicitacao.getUsuarioUltimaAlteracao()) + 
						"</b>, no dia <b>" + StringUtil.formataData(new Date()) + "</b>, na qual " +
						"apresenta a situação atual de <b>" + solicitacao.getStatus().getDescricao() + "</b>.<br>" +
						"Parecer: <b>" + solicitacao.getSolicitacao().getObservacao() + "</b>";
			
		} else {
			
			conteudo =  "Caro Pró-reitor,<br><br>" +
						"Sua solicitação de cadastro de financiador, com os seguintes dados:<br><br>" +
						"Instituição de Ensino: <b>" + solicitacao.getSolicitacao().getRelacionamento().getSuperPapel().getPessoa().getNmPessoa() + "</b><br>" +						
						"Financiador: <b>" + nomeFinanciador + "</b><br>" +
						"Data da Solicitação: <b>" + StringUtil.formataData(solicitacao.getDataSolicitacao()) + "</b><br>" +
						"Justificativa: <b>" + solicitacao.getDescricao() + "</b><br><br>" +
						"foi analisada por <b>" + pessoaDao.findNomeByIdentificador(solicitacao.getUsuarioUltimaAlteracao()) + 
						"</b>, no dia <b>" + StringUtil.formataData(new Date()) + "</b>, na qual " +
						"apresenta a situação atual de <b>" + solicitacao.getStatus().getDescricao() + "</b>.<br>" +
						"Parecer: <b>" + solicitacao.getSolicitacao().getObservacao() + "</b>";
			
			
		}
				
		CorreioEletronico ce = getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(solicitacao.getSolicitacao().getRelacionamento().getSubPapel().getPessoa().getId());
		String contatos = ce.getDsCorreioEletronico();		
		
		if(solicitacao.getInteressados() != null && !solicitacao.getInteressados().isEmpty())
			for(InteressadoSolicitacao i : solicitacao.getInteressados())
				contatos += "; " + i.getEmail();
		
		enviarEmail(contatos, "Solicitação de Cadastro de Financiador", conteudo);
	}
	
	/**
	 * Responsável por validar as regras de negócio que envolve a solicitação de cadastro de financiador
	 * 
	 * @param solicitacao
	 * @throws NegocioException
	 * @throws DAOException 
	 */
	private void validatePessoaJuridica(SolicitacaoFinanciador solicitacao) throws NegocioException, DAOException{
		
		String numDoc = solicitacao.getDadosPessoaJuridica().getDsIdentificadorRegistrado();
		Long tipoDoc = solicitacao.getDadosPessoaJuridica().getTipoIdentificadorRegistrado().getId();
		
		if(financiadorDao.existeFinanciadorByNumeroIdentificadorTipo(numDoc, tipoDoc)) {
			throw new NegocioException("O financiador solicitado já foi aprovado para uso pela CAPES.");
		}		
	
		
		if(solicitacao.getSolicitacao().getRelacionamento().getSubPapel().getTipoPapel().isCoordenadorPrograma()) {
			if(daoSolFinanciador.existeSolicitacaoFinanciadorCoordenadorProgramaProReitor(numDoc,
													solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().getId(), null))
				throw new NegocioException("Já existe uma solicitação pendente de homologação para o financiador informado.");
			
//			if(daoSolFinanciador.existeSolicitacaoFinanciadorRecusadaPrograma(numDoc,solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().getId()))
//				solicitacao.getPapelPessoa().setId(daoSolFinanciador.findPrimaryKeyPapelByIdentificador(numDoc,tipoDoc.getId()));
			
			
		} else { //PróReitor
			if(daoSolFinanciador.existeSolicitacaoFinanciadorCoordenadorProgramaProReitor(numDoc,
					null, solicitacao.getSolicitacao().getRelacionamento().getSuperPapel().getPessoa().getId()))
				throw new NegocioException("Já existe uma solicitação pendente de homologação para o financiador informado.");
			
//			if(daoSolFinanciador.existeSolicitacaoFinanciadorRecusadaIes(numDoc, 
//					solicitacao.getSolicitacao().getRelacionamento().getSuperPapel().getPessoa().getId()))
//				solicitacao.getPapelPessoa().setId(daoSolFinanciador.findPrimaryKeyPapelByIdentificador(numDoc,tipoDoc.getId()));
			
		}
		
	}
	
	/**
	 * Responsável por validar as regras de negócio que envolve a solicitação de cadastro de financiador
	 * 
	 * @param solicitacao
	 * @throws NegocioException
	 * @throws DAOException
	 */
	private void validatePessoaFisica(SolicitacaoFinanciador solicitacao) throws NegocioException, DAOException{
		
		String 	numeroDocumento = solicitacao.getDadosPessoaFisica().getDsIdentificadorRegistrado();
		Long 	tipoDocumento = solicitacao.getDadosPessoaFisica().getTipoIdentificadorRegistrado().getId();		

		if(financiadorDao.existeFinanciadorByNumeroIdentificadorTipo(numeroDocumento, tipoDocumento)) {
			throw new NegocioException("O financiador solicitado já foi aprovado para uso pela CAPES.");
		}		
		
		if(solicitacao.getSolicitacao().getRelacionamento().getSubPapel().getTipoPapel().isCoordenadorPrograma()) {
			if(daoSolFinanciador.existeSolicitacaoFinanciadorCoordenadorProgramaProReitor(numeroDocumento,
					solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().getId(), null))
				throw new NegocioException("Já existe uma solicitação pendente de homologação para o financiador informado.");
			
//			if(daoSolFinanciador.existeSolicitacaoFinanciadorRecusadaPrograma(numeroDocumento, 
//					solicitacao.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().getId()))
//				solicitacao.getPapelPessoa().setId(daoSolFinanciador.findPrimaryKeyPapelByIdentificador(numeroDocumento,tipoDocumento));
			
			
		} else { //PróReitor
			if(daoSolFinanciador.existeSolicitacaoFinanciadorCoordenadorProgramaProReitor(numeroDocumento,
					null, solicitacao.getSolicitacao().getRelacionamento().getSuperPapel().getPessoa().getId()))
				throw new NegocioException("Já existe uma solicitação pendente de homologação para o financiador informado.");
			
//			if(daoSolFinanciador.existeSolicitacaoFinanciadorRecusadaIes(solicitacao.getPessoaFisica().getCpf(), 
//					solicitacao.getSolicitacao().getRelacionamento().getSuperPapel().getPessoa().getId()))
//				solicitacao.getPapelPessoa().setId(daoSolFinanciador.findPrimaryKeyPapelByIdentificador(numeroDocumento,tipoDocumento));
			
		}
		
	}
	
}
