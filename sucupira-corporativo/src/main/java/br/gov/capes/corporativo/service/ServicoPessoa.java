package br.gov.capes.corporativo.service;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;

import org.joda.time.LocalDateTime;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.exceptions.SegurancaException;
import br.gov.capes.arq.jsf.UsuarioMBean;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.seguranca.dominio.Usuario;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.cadastropessoas.client.CadastroPessoas;
import br.gov.capes.cadastropessoas.modelo.Papel;
import br.gov.capes.cadastropessoas.modelo.Relacionamento;
import br.gov.capes.cadastropessoas.modelo.TituloPessoa;
import br.gov.capes.cadastropessoas.servicos.dnit.Dnit;
import br.gov.capes.cadastropessoas.servicos.dnit.ServicoConsultaDnit;
import br.gov.capes.cadastropessoas.vo.ManutencaoRelacionamento;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.MunicipioDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.EnderecoFisico;
import br.gov.capes.corporativo.dominio.EnderecoURL;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.corporativo.dominio.VinculoEmprego;

/**
 * A classe tem por finalidade reunir todos os métodos relacionados a gerência de pessoas
 * que são feitos utilzando os webservices da receita e da capes 
 * 
 * @author Caio Cesar
 * @param <ProgramaIntituicaoEnsino>
 *
 */
@RequestScoped
public class ServicoPessoa implements Serializable{

	
	private static final long serialVersionUID = 1L;
	
	/**Cliente que busca os dados de endereço no endpoint privado do dnit */
	@Inject
	private ServicoConsultaDnit servicoConsultaDnit;
	
	/** Bean de Usuário para obter informações de usuário logado da operação. */
	@Inject
	private UsuarioMBean info;
	
	/** Realiza a consulta referente aos Municípios */
	@Inject
	private MunicipioDao MunicipioDao;
	
	/** Realiza a consulta referente ao Documento */
	@Inject
	private IdentificadorRegistradoDao identificadorRegistradoDao;

	/** Cliente que busca os dados das pessaos e endereço no webservice da receita 
	 * (Impelentação CAPES) */
	private CadastroPessoas servico;

	/**
	 * Construtor inicia a string de resposta e o endereco de proxy utilziado 
	 * pelo sistema para acessar o serviço da receita
	 * 
	 * @throws DAOException
	 * 
	 */
	public ServicoPessoa() throws DAOException {

		String pontoEntrada = ParametroHelper.getInstance().getParametro(ParametrosGerais.ENDRECO_CADASTRO_PESSOAS);
		//String pontoEntrada = "http://172.19.200.87:8080/cadastropessoas/rest";
		//String pontoEntrada = "http://localhost:9000/cadastropessoas/rest";
		
		//String pontoEntrada = "http://hom.capes.gov.br/cadastropessoas-service/rest";
		servico = new CadastroPessoas(pontoEntrada);
	}

	public ServicoPessoa(String pontoEntrada) throws DAOException {

		servico = new CadastroPessoas(pontoEntrada);
	}
	
	/**
	 * Carrega uma pessoa física na receita a partir do cpf
	 * (usando cliente de implementação própria ou o clinete da CAPES)
	 *  
	 * @param identificador
	 * @param pessoa
	 * @return
	 * @throws ArqException
	 */
	public boolean carregarPessoaFisica(String identificador, PessoaFisica pessoa, String loginUsuario) throws ArqException{
		if(ValidatorUtil.isEmpty(identificador) || StringUtil.isAlpha(identificador)){
			identificador = new String();
			return false;
		}

		//Usa o cliente da capes
		br.gov.capes.cadastropessoas.modelo.PessoaFisica pessoaDTO = (br.gov.capes.cadastropessoas.modelo.PessoaFisica) carregarPessoaFisica(identificador, loginUsuario);
		if(pessoaDTO.getNome() != null){
			pessoa.dtoToDominio(pessoaDTO);
		}else{
			throw new ArqException("Pessoa Inexistente");
		}
		
		return true;

	}

	public boolean carregarPessoaFisicaPorIdentificadorTipo(String identificador, TipoIdentificadorRegistrado tipo, PessoaFisica pessoa) throws ArqException{
		if(ValidatorUtil.isEmpty(identificador) || StringUtil.isAlpha(identificador)){
			identificador = new String();
			return false;
		}
		
		br.gov.capes.cadastropessoas.modelo.TipoIdentificadorRegistrado tipoIdent = new br.gov.capes.cadastropessoas.modelo.TipoIdentificadorRegistrado();
		
		if (tipo.isCPF())
			tipoIdent = br.gov.capes.cadastropessoas.modelo.TipoIdentificadorRegistrado.CPF;
		else if (tipo.isPassaporte())
			tipoIdent = br.gov.capes.cadastropessoas.modelo.TipoIdentificadorRegistrado.PASSAPORTE;
		else if (tipo.isCNPJ())
			tipoIdent = br.gov.capes.cadastropessoas.modelo.TipoIdentificadorRegistrado.CNPJ;
		else if (tipo.isORCID())
			tipoIdent = new br.gov.capes.cadastropessoas.modelo.TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.ORCID, "Orcid");
		
		//Usa o cliente da capes
		br.gov.capes.cadastropessoas.modelo.PessoaFisica pessoaDTO = (br.gov.capes.cadastropessoas.modelo.PessoaFisica) carregarPessoaFisica(identificador, tipoIdent);
		if(pessoaDTO.getNome() != null){
			pessoa.dtoToDominio(pessoaDTO);
		}else{
			throw new ArqException("Pessoa Inexistente");
		}
		
		return true;

	}
	
	public boolean existeIdentificadorLattes(String identificador) throws ArqException{
		if(ValidatorUtil.isEmpty(identificador) || StringUtil.isAlpha(identificador))
			return false;
		
		br.gov.capes.cadastropessoas.modelo.TipoIdentificadorRegistrado tipoIdent = new br.gov.capes.cadastropessoas.modelo.TipoIdentificadorRegistrado();
		tipoIdent = br.gov.capes.cadastropessoas.modelo.TipoIdentificadorRegistrado.IDENTIFICADOR_LATTES;
		
		try {
			br.gov.capes.cadastropessoas.modelo.PessoaFisica pessoaDTO = (br.gov.capes.cadastropessoas.modelo.PessoaFisica) carregarPessoaFisica(identificador, tipoIdent);
			
			if(pessoaDTO.getNome() != null)
				return true;
			else
				return false;
		} catch (br.gov.capes.cadastropessoas.exceptions.FalhaRegistroInexistente e) {
			return false;
		}
	}
	
	/**
	 * Busca a pessoa física a partir do tipo e valor do identificador registrado
	 * 
	 * @param cpf
	 * @return
	 */
	private br.gov.capes.cadastropessoas.modelo.Pessoa carregarPessoaFisica(String identificador,br.gov.capes.cadastropessoas.modelo.TipoIdentificadorRegistrado tipo){
		br.gov.capes.cadastropessoas.modelo.Pessoa p = servico.getServicoPessoas().recuperarPessoaPeloTipoDoIdentificadorEIdentificador(tipo, identificador);
		return p;
	}
	
	/**
	 * Busca a pessoa física na receita usando o cliente da CAPES
	 * 
	 * @param cpf
	 * @return
	 */
	private br.gov.capes.cadastropessoas.modelo.PessoaFisica carregarPessoaFisica(String cpf, String loginUsuario){
		br.gov.capes.cadastropessoas.modelo.PessoaFisica p = servico.getServicoPessoas().recuperarPessoaFisica(cpf, 
				ParametroHelper.getInstance().getParametro(ParametrosGerais.SIGLA_SISTEMA_SUCUPIRA), 
				loginUsuario);
		return p;
	}

	/**
	 * Carrega uma pessoa jurídica na receita a partir do CNPJ
	 * (usando cliente de implementação propria ou o clinete da CAPES)
	 *  
	 * @param cnpj
	 * @param pessoa
	 * @return
	 * @throws Exception
	 */
	public boolean carregarPessoaJuridica(String cnpj, PessoaJuridica pessoa, String loginUsuario) throws Exception{
		pessoa.dtoToDominio((br.gov.capes.cadastropessoas.modelo.PessoaJuridica) carregarPessoaJuridica(cnpj, loginUsuario));
		return true;
	}

	/**
	 * Busca a pessoa física na receita usando o cliente da CAPES
	 * 
	 * @param cnpj
	 * @return
	 */
	private br.gov.capes.cadastropessoas.modelo.PessoaJuridica carregarPessoaJuridica(String cnpj, String loginUsuario){
		br.gov.capes.cadastropessoas.modelo.PessoaJuridica p = servico.getServicoPessoas().recuperarPessoaJuridica(cnpj, 
				ParametroHelper.getInstance().getParametro(ParametrosGerais.SIGLA_SISTEMA_SUCUPIRA), 
				loginUsuario);
		return p;
	}

	/**
	 * Carrega o endereco a partir da consulta de um serviço do DNIT a partir do cep
	 * (usando cliente de implementação própria ou o clinete da CAPES)
	 *  
	 * @param cep
	 * @param endereco
	 * @param token
	 * @return
	 * @throws Exception
	 */
		
	public void carregarEndereco(String cep, EnderecoFisico endereco, String token) throws Exception{
		try {
			
			Dnit dnit = servicoConsultaDnit.consultaCep(cep, token);			
			dnit.enderecoToEnderecoFisico(endereco);
			
			endereco.setMunicipio(MunicipioDao.findByNomeEstado(endereco.getMunicipio().getNmMunicipio(), endereco.getMunicipio().getUf().getNmUf()));
			endereco.getMunicipio().setLatitute(dnit.getMunicipio().getLatitude());
			endereco.getMunicipio().setLongitude(dnit.getMunicipio().getLongitude());
					
		} catch(Exception e) {
			throw new NegocioException("O serviço de consultas de CEP esta temporariamente indisponível.");
		}
		
	}

	/**
	 * Cadastra uma pessoa física usando o serviço fornecido pela CAPES
	 * 
	 * @param pessoa
	 * @param usuarioLogado
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void cadastrarPessoaFisica(PessoaFisica pessoa, String usuarioLogado) throws NegocioException{
		verificaAcessoPermitido();
		
		br.gov.capes.cadastropessoas.modelo.PessoaFisica pessoaDTO = new br.gov.capes.cadastropessoas.modelo.PessoaFisica();
		
		
		///Importante para quando o identificador está presente na pessoa e não presente no corporativo.identificador_registrado
		///Se a pessoa ainda não tem o identificador registrado do tipo PASSAPORTE criado no banco ou não estiver presente na coleção de identificadores a ser cadastrados, adiciona o mesmo.
		///Caso o identificador seja CPF não haverá problema, pois o servico irá criar o identificador se ele não tiver no corporativo.identificador_registrado(MAS NAO FAZ COM PASSAPORTE).		
		Collection<br.gov.capes.corporativo.dominio.IdentificadorRegistrado> identificadoresBanco = identificadorRegistradoDao.findProjetadoByPessoa(pessoa.getId());			
		if( ValidatorUtil.isNotEmpty(pessoa.getTipoIdentificador()) && 
				ValidatorUtil.isNotEmpty(pessoa.getPaisExpedidor()) &&
				pessoa.getTipoIdentificador().getId() == br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado.IDENTIFICADOR_CAPES) {
			
			Boolean contemBanco = false;
			for(br.gov.capes.corporativo.dominio.IdentificadorRegistrado irBanco : identificadoresBanco) {
				if(irBanco.getTipoIdentificadorRegistrado().getId() == pessoa.getTipoIdentificador().getId()) {
					contemBanco = true;
				}
			}
			
			Boolean contemNaColecao = false;	
			if( ValidatorUtil.isNotEmpty(pessoa.getIdentificadoresRegistrados()) ) {
				for(br.gov.capes.corporativo.dominio.IdentificadorRegistrado ir : pessoa.getIdentificadoresRegistrados()) {
					if(ir.getTipoIdentificadorRegistrado()!= null && ir.getTipoIdentificadorRegistrado().getId() == pessoa.getTipoIdentificador().getId()) {
						contemNaColecao = true;
					}
				}
			}			
			
			if( !contemBanco && !contemNaColecao) {
				
				br.gov.capes.corporativo.dominio.IdentificadorRegistrado identificadorNovo = new br.gov.capes.corporativo.dominio.IdentificadorRegistrado();
				identificadorNovo.setDsUsuarioUltimaAlteracao("SUCUPIRA");
				identificadorNovo.setDataExpedicao(null);
				identificadorNovo.setDhUltimaAlteracao(new Date());
				identificadorNovo.setFimValidade(null);
				identificadorNovo.setInicioValidade(null);
				identificadorNovo.setNomeOrgaoExpedidor(null);
				identificadorNovo.setNrVersao(1);
				identificadorNovo.setNumeroIdentificadorRegistrado(pessoa.getDsIdentificadorRegistrado());
				identificadorNovo.setPaisExpedidor(pessoa.getPaisExpedidor());
				identificadorNovo.setPessoa(pessoa);
				identificadorNovo.setTipoIdentificadorRegistrado(pessoa.getTipoIdentificador());
				identificadorNovo.setUfOrgaoExpediror(null);
				
				if(pessoa.getIdentificadoresRegistrados() == null) {
					pessoa.setIdentificadoresRegistrados(new ArrayList<br.gov.capes.corporativo.dominio.IdentificadorRegistrado>());
				}				
				pessoa.getIdentificadoresRegistrados().add(identificadorNovo);
				
			}
			
		}
		///
		
		
		//Passa os dados da pessoa que será cadastrada para o DTO (entidade que deve ser apssada para o servico)
		pessoa.dominioToDto(pessoaDTO);

		//Setando ultimas atualizações
		pessoaDTO.setUsuarioUltimaAlteracao(usuarioLogado);
		for (br.gov.capes.cadastropessoas.modelo.IdentificadorRegistrado ident : pessoaDTO.getIdentificadoresRegistrados()) {
			if (ident.getUsuarioUltimaAlteracao() == null) {
				ident.setUsuarioUltimaAlteracao(usuarioLogado);
			}
		}
		for (br.gov.capes.cadastropessoas.modelo.Telefone telefone : pessoaDTO.getTelefones()) {
			if (telefone.getUsuarioUltimaAlteracao() == null) {
				telefone.setUsuarioUltimaAlteracao(usuarioLogado);
			}
		}

		if(pessoaDTO.getUsuarioUltimaAlteracao() == null){
			pessoaDTO.setUsuarioUltimaAlteracao(usuarioLogado);
		}		
		
		if( pessoa.getId() > 0 ) {			
			
			
			if( ! ValidatorUtil.isEmpty(pessoa.getIdentificadoresRegistrados())) {
				
				for(br.gov.capes.corporativo.dominio.IdentificadorRegistrado ir : pessoa.getIdentificadoresRegistrados()) {
					for(br.gov.capes.corporativo.dominio.IdentificadorRegistrado irBanco : identificadoresBanco) {
						if(ir.getId() == 0 && ir.getTipoIdentificadorRegistrado() != null && ir.getTipoIdentificadorRegistrado().getId() == irBanco.getTipoIdentificadorRegistrado().getId()) {
							throw new NegocioException("Tentativa de cadastrar o mesmo tipo de Identificador para a mesma Pessoa");
						}
					}
				}				
			}			
		}
		
		pessoaDTO = (br.gov.capes.cadastropessoas.modelo.PessoaFisica) servico.getServicoPessoas().salvar(pessoaDTO);
		pessoa.dtoToDominio(pessoaDTO);
	}

	/**
	 * Cadastra uma pessoa jurídica usando o serviço fornecido pela CAPES
	 * 
	 * @param pessoa
	 * @param usuarioLogado
	 * @throws DAOException
	 */
	public void cadastrarPessoaJuridica(PessoaJuridica pessoa, String usuarioLogado) throws DAOException{
		verificaAcessoPermitido();
		
		br.gov.capes.cadastropessoas.modelo.PessoaJuridica pessoaDTO = new br.gov.capes.cadastropessoas.modelo.PessoaJuridica();
		
		///Importante para quando o identificador está presente na pessoa e não presente no corporativo.identificador_registrado
		///Se a pessoa ainda não tem o identificador registrado do tipo NUM_IDENTIFICACAO_GOVERNAMENTAL criado no banco ou não estiver presente na coleção de identificadores a ser cadastrados, adiciona o mesmo.
		///Caso o identificador seja CNPJ não haverá problema, pois o servico irá criar o identificador se ele não tiver no corporativo.identificador_registrado(MAS NAO FAZ COM NUM_IDENTIFICACAO_GOVERNAMENTAL).		
		Collection<br.gov.capes.corporativo.dominio.IdentificadorRegistrado> identificadoresBanco = identificadorRegistradoDao.findProjetadoByPessoa(pessoa.getId());			
		if( ValidatorUtil.isNotEmpty(pessoa.getDsIdentificadorRegistrado()) && 
				ValidatorUtil.isNotEmpty(pessoa.getTipoIdentificador()) && 
				ValidatorUtil.isNotEmpty(pessoa.getPaisExpedidor()) &&
				pessoa.getTipoIdentificador().getId() == br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL  ) {
			
			Boolean contemBanco = false;
			for(br.gov.capes.corporativo.dominio.IdentificadorRegistrado irBanco : identificadoresBanco) {
				if(irBanco.getTipoIdentificadorRegistrado().getId() == pessoa.getTipoIdentificador().getId()) {
					contemBanco = true;
				}
			}
			
			Boolean contemNaColecao = false;	
			if( ValidatorUtil.isNotEmpty(pessoa.getIdentificadoresRegistrados()) ) {
				for(br.gov.capes.corporativo.dominio.IdentificadorRegistrado ir : pessoa.getIdentificadoresRegistrados()) {
					if(ir.getTipoIdentificadorRegistrado()!= null && ir.getTipoIdentificadorRegistrado().getId() == pessoa.getTipoIdentificador().getId()) {
						contemNaColecao = true;
					}
				}
			}			
			
			if( !contemBanco && !contemNaColecao) {
				
				br.gov.capes.corporativo.dominio.IdentificadorRegistrado identificadorNovo = new br.gov.capes.corporativo.dominio.IdentificadorRegistrado();
				identificadorNovo.setDsUsuarioUltimaAlteracao("SUCUPIRA");
				identificadorNovo.setDataExpedicao(null);
				identificadorNovo.setDhUltimaAlteracao(new Date());
				identificadorNovo.setFimValidade(null);
				identificadorNovo.setInicioValidade(null);
				identificadorNovo.setNomeOrgaoExpedidor(null);
				identificadorNovo.setNrVersao(1);
				identificadorNovo.setNumeroIdentificadorRegistrado(pessoa.getDsIdentificadorRegistrado());
				identificadorNovo.setPaisExpedidor(pessoa.getPaisExpedidor());
				identificadorNovo.setPessoa(pessoa);
				identificadorNovo.setTipoIdentificadorRegistrado(pessoa.getTipoIdentificador());
				identificadorNovo.setUfOrgaoExpediror(null);
				
				if(pessoa.getIdentificadoresRegistrados() == null) {
					pessoa.setIdentificadoresRegistrados(new ArrayList<br.gov.capes.corporativo.dominio.IdentificadorRegistrado>());
				}				
				pessoa.getIdentificadoresRegistrados().add(identificadorNovo);
				
			}
			
		}
		///
		
		

		//Passa os dados da pessoa que será cadastrada para o DTO (entidade que deve ser apssada para o servico)
		pessoa.dominioToDto(pessoaDTO);
		for (br.gov.capes.cadastropessoas.modelo.IdentificadorRegistrado ident : pessoaDTO.getIdentificadoresRegistrados()) {
			if (ident.getUsuarioUltimaAlteracao() == null) {
				ident.setUsuarioUltimaAlteracao(usuarioLogado);
			}
		}
		for (br.gov.capes.cadastropessoas.modelo.Telefone telefone : pessoaDTO.getTelefones()) {
			if (telefone.getUsuarioUltimaAlteracao() == null) {
				telefone.setUsuarioUltimaAlteracao(usuarioLogado);
			}
		}
		if(pessoaDTO.getUsuarioUltimaAlteracao() == null){
			pessoaDTO.setUsuarioUltimaAlteracao(usuarioLogado);
		}
		pessoaDTO = (br.gov.capes.cadastropessoas.modelo.PessoaJuridica) servico.getServicoPessoas().salvar(pessoaDTO);
		pessoa.dtoToDominio(pessoaDTO);
	}
	
	public br.gov.capes.corporativo.dominio.Pessoa recuperarPessoaServico(Long id){

		br.gov.capes.cadastropessoas.modelo.Pessoa p =  servico.getServicoPessoas().recuperar(id);

		if(p == null)
			return null;

		if(p instanceof br.gov.capes.cadastropessoas.modelo.PessoaFisica){
			return new PessoaFisica((br.gov.capes.cadastropessoas.modelo.PessoaFisica) p);
		}else if(p instanceof br.gov.capes.cadastropessoas.modelo.InstituicaoEnsino){
			return new InstituicaoEnsino((br.gov.capes.cadastropessoas.modelo.InstituicaoEnsino) p);
		}else{
			return new PessoaJuridica((br.gov.capes.cadastropessoas.modelo.PessoaJuridica) p);
		}
	}
	
	/**
	 * Cadastra uma Instituição de Ensino usando o serviço fornecido pela Capes
	 * 
	 * @param ies
	 * @param usuarioLogado
	 */
	public void cadastrarInstuicaoEnsino(InstituicaoEnsino ies, String usuarioLogado){
		verificaAcessoPermitido();
		
		br.gov.capes.cadastropessoas.modelo.InstituicaoEnsino iesDTO = new br.gov.capes.cadastropessoas.modelo.InstituicaoEnsino();
		ies.dominioToDto(iesDTO);

		if(iesDTO.getUsuarioUltimaAlteracao() == null){
			iesDTO.setUsuarioUltimaAlteracao(usuarioLogado);
		}
		
		for (br.gov.capes.cadastropessoas.modelo.IdentificadorRegistrado ident : iesDTO.getIdentificadoresRegistrados()) {
			if (ident.getUsuarioUltimaAlteracao() == null) {
				ident.setUsuarioUltimaAlteracao(usuarioLogado);
			}
		}
		for (br.gov.capes.cadastropessoas.modelo.Telefone telefone : iesDTO.getTelefones()) {
			if (telefone.getUsuarioUltimaAlteracao() == null) {
				telefone.setUsuarioUltimaAlteracao(usuarioLogado);
			}
		}
		
		iesDTO = (br.gov.capes.cadastropessoas.modelo.InstituicaoEnsino) servico.getServicoPessoas().salvar(iesDTO);
		ies.dtoToDominio(iesDTO);
	}
	
	/**
	 * Método responsável pelo cadastro do Papel Pessoa
	 * 
	 * @param papel
	 */
	public void cadastrarPapel(PapelPessoa papel){
		verificaAcessoPermitido();
		
		Papel papelDTO = new Papel();

		papel.dominioToDto(papelDTO);

		papelDTO = servico.getServicoPapeis().atribuirPapel(papelDTO);
		papel.dtoToDominio(papelDTO);

	}
	
	/**
	 * Método responsável por ativar o relacionamento Pessoa
	 * 
	 * @param relacionamento
	 */
	public void ativarRelacionamento(RelacionamentoPessoa relacionamento){
		verificaAcessoPermitido();
		
		Relacionamento relacionamentoDTO = new Relacionamento();
		relacionamento.dominioToDto(relacionamentoDTO);
		ManutencaoRelacionamento manutencaoRelacionamento = new ManutencaoRelacionamento();
		manutencaoRelacionamento.setDataFimRelacionamento(null);
		manutencaoRelacionamento.setDataInicioRelacionamento(new LocalDateTime());
		manutencaoRelacionamento.setUsuarioUltimaAlteracao(relacionamento.getDsUsuarioUltimaAlteracao());
		
		relacionamentoDTO = servico.getServicoRelacionamentos().ativarRelacionamento(relacionamentoDTO, manutencaoRelacionamento);
		relacionamento.setId(relacionamentoDTO.getId());

	}
	
	/**
	 * Método responsável por desativar o relacionamento passando o usário como parâmetro
	 * 
	 * @param idRelacionamento
	 * @param usuario
	 */
	public void desativarRelacionamento(long idRelacionamento, String usuario){
		verificaAcessoPermitido();

		Relacionamento relacionamentoDTO = servico.getServicoRelacionamentos().recuperarRelacionamento(idRelacionamento);
		ManutencaoRelacionamento manutencaoRelacionamento = new ManutencaoRelacionamento();
		manutencaoRelacionamento.setDataFimRelacionamento(new LocalDateTime());
		manutencaoRelacionamento.setDataInicioRelacionamento(new LocalDateTime());
		manutencaoRelacionamento.setUsuarioUltimaAlteracao(usuario);

		servico.getServicoRelacionamentos().desativarRelacionamento(relacionamentoDTO, manutencaoRelacionamento);
	}
	
	/**
	 * Método responsável por desativar o relacionamento data
	 * 
	 * @param idRelacionamento
	 * @param dataFim
	 * @param usuario
	 */
	public void desativarRelacionamentoDate(long idRelacionamento, Date dataFim,  String usuario){
		verificaAcessoPermitido();

		Relacionamento relacionamentoDTO = servico.getServicoRelacionamentos().recuperarRelacionamento(idRelacionamento);
		ManutencaoRelacionamento manutencaoRelacionamento = new ManutencaoRelacionamento();
		manutencaoRelacionamento.setDataInicioRelacionamento(new LocalDateTime());
		manutencaoRelacionamento.setDataFimRelacionamento(LocalDateTime.fromDateFields(dataFim));		
		manutencaoRelacionamento.setUsuarioUltimaAlteracao(usuario);

		servico.getServicoRelacionamentos().desativarRelacionamento(relacionamentoDTO, manutencaoRelacionamento);
	}
	
	/**
	 * Cadastra um Identificador Registrado
	 * @param identificador
	 */
	public void cadastrarIdentificadorRegistrado(IdentificadorRegistrado identificador, Usuario usuarioLogado){
		verificaAcessoPermitido(usuarioLogado);
		
		br.gov.capes.cadastropessoas.modelo.IdentificadorRegistrado dto = new br.gov.capes.cadastropessoas.modelo.IdentificadorRegistrado();
		
		identificador.dominioToDto(dto);
		
		dto.setPessoa(new br.gov.capes.cadastropessoas.modelo.PessoaFisica());
		dto.getPessoa().setId(identificador.getPessoa().getId());
		
		servico.getServicoIdentificadores().salvar(dto);
		
		identificador.dtoToDominio(dto);
	}
	
	/**
	 * Método responsável pelo cadastro da Titulação
	 * 
	 * @param titulo
	 */
	public void cadastrarTitulo(TituloPessoaFisica titulo){
		verificaAcessoPermitido();
		
		TituloPessoa tituloDTO = new TituloPessoa();
		titulo.dominioToDto(tituloDTO);
		titulo.setPessoaFisica(new PessoaFisica(titulo.getPessoaFisica().getId()));
		try{
		tituloDTO = servico.getServicoTitulos().salvar(tituloDTO);
		} catch(Exception e) {
			e.printStackTrace();
			throw e;
		}
		titulo.dtoToDominio(tituloDTO);
	}
	
	/**
	 * Método responsável pela atualização da Titulação
	 * 
	 * @param titulo
	 */
	public void atulizarTitulo(TituloPessoaFisica titulo){
		verificaAcessoPermitido();
		
		TituloPessoa tituloDTO = new TituloPessoa();
		titulo.dominioToDto(tituloDTO);
		titulo.setPessoaFisica(new PessoaFisica(titulo.getPessoaFisica().getId()));
		tituloDTO = servico.getServicoTitulos().salvar(tituloDTO);
		titulo.dtoToDominio(tituloDTO);
	}
	
	/**
	 * Método responsável por remover a titulação passada como parâmetro
	 * 
	 * @param titulo
	 */
	public void removerTitulo(TituloPessoaFisica titulo){
		verificaAcessoPermitido();
		
		TituloPessoa tituloDTO = new TituloPessoa();
		titulo.dominioToDto(tituloDTO);
		servico.getServicoTitulos().remover(tituloDTO);
	}
	
	
	/**
	 * Método responsável pelo Vínculo de emprego de uma pessoa
	 * 
	 * @param vinculo 
	 */
	public void cadastrarVinculo(VinculoEmprego vinculo) {
		verificaAcessoPermitido();
		
		br.gov.capes.cadastropessoas.modelo.VinculoEmprego vinculoDTO = new br.gov.capes.cadastropessoas.modelo.VinculoEmprego();
		vinculo.dominioToDto(vinculoDTO);
		vinculo.setRelacionamentoPessoa(new RelacionamentoPessoa(vinculo.getRelacionamentoPessoa().getId()));
		vinculoDTO = servico.getServicoVinculosEmpregaticios().salvar(vinculoDTO);
		vinculo.dtoToDominio(vinculoDTO);
	}
	
	public void removerVinculo(VinculoEmprego vinculo) {
		br.gov.capes.cadastropessoas.modelo.VinculoEmprego vinculoDTO = new br.gov.capes.cadastropessoas.modelo.VinculoEmprego();
		vinculo.dominioToDto(vinculoDTO);
		servico.getServicoVinculosEmpregaticios().removerVinculoEmprego(vinculoDTO);
	}
	
	/**
	 * Método responsável pelo cadastro de um telefone o serviço fornecido pela CAPES
	 * 
	 * @param telefone
	 * @return
	 */
	public br.gov.capes.corporativo.dominio.Telefone cadastrarTelefone(br.gov.capes.corporativo.dominio.Telefone telefone){
		verificaAcessoPermitido();
		
		br.gov.capes.cadastropessoas.modelo.Telefone telefoneDTO = new br.gov.capes.cadastropessoas.modelo.Telefone();
		telefone.dominioToDto(telefoneDTO);
		
		telefoneDTO  = servico.getServicoTelefones().salvar(telefoneDTO);
		telefone.dtoToDominio(telefoneDTO);
		
		return telefone;
		
	}
	
	/**
	 * Método responsável pelo cadastro de um email
	 * 
	 * @param email
	 * @return
	 */
	public CorreioEletronico cadastrarEmail(CorreioEletronico email){
		verificaAcessoPermitido();
		
		br.gov.capes.cadastropessoas.modelo.Email emailDTO = new br.gov.capes.cadastropessoas.modelo.Email();
		email.dominioToDto(emailDTO);
		emailDTO = servico.getServicoEmails().salvar(emailDTO);
		
		email.dtoToDominio(emailDTO);
		
		return email;
		
	}
	
	/**
	 * Método responsável pelo cadastro de endereço eletrônico
	 * 
	 * @param enderecoURL
	 * @return
	 */
	public EnderecoURL cadastrarEnderecoURL(EnderecoURL enderecoURL){
		verificaAcessoPermitido();
		
		br.gov.capes.cadastropessoas.modelo.EnderecoURL enderecoURLDTO = new br.gov.capes.cadastropessoas.modelo.EnderecoURL();
		enderecoURL.dominioToDto(enderecoURLDTO);
		
		List<br.gov.capes.cadastropessoas.modelo.EnderecoURL> urls = servico.getServicoUrls().listarEnderecosUrlDaPessoa(enderecoURLDTO.getPessoa());
		
		br.gov.capes.cadastropessoas.modelo.EnderecoURL existe = null;
		
		for (br.gov.capes.cadastropessoas.modelo.EnderecoURL url : urls){
			if (url.getPessoa().equals(enderecoURLDTO.getPessoa()) 
					& url.getFinalidadeEndereco().equals(enderecoURLDTO.getFinalidadeEndereco()) 
					& url.getUrl().equals(enderecoURLDTO.getUrl())){
				existe = url;
				break;
			}
		}
		
		if (existe == null)
			enderecoURLDTO = servico.getServicoUrls().salvar(enderecoURLDTO);
		else
			enderecoURLDTO = existe;
		
		enderecoURL.dtoToDominio(enderecoURLDTO);
		
		return enderecoURL;
		
	}
	
	/**
	 * Método responsável pelo cadastro de um endereço físico
	 *  
	 * @param enderecoFisico
	 * @return
	 */
	public EnderecoFisico cadastrarEnderecoFisico(EnderecoFisico enderecoFisico){
		verificaAcessoPermitido();
		
		br.gov.capes.cadastropessoas.modelo.EnderecoFisico enderecoFisicoDTO = new br.gov.capes.cadastropessoas.modelo.EnderecoFisico();
		enderecoFisico.dominioToDto(enderecoFisicoDTO);		
		
		enderecoFisicoDTO = servico.getServicoEnderecos().salvar(enderecoFisicoDTO);
		
		enderecoFisico.dtoToDominio(enderecoFisicoDTO);
		
		return enderecoFisico;
		
	}
	
	/**
	 * Caso seja um usuário logado não permite a utilização das operações de cadastro/alteração/remoção.
	 * 
	 */
	private void verificaAcessoPermitido(){
		verificaAcessoPermitido(info.getUsuario());
	}
	
	private void verificaAcessoPermitido(Usuario usuario){
		if(usuario != null && usuario.getUsuarioLogado() != null){
			throw new SegurancaException("Não é possível realizar operações de alteração de dados como usuário logado.");
		}
	}
	
	public void setInfo(UsuarioMBean info) {
		this.info = info;
	}
}
