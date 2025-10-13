package br.gov.capes.corporativo.dominio;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.persistence.Column;
import javax.persistence.DiscriminatorColumn;
import javax.persistence.DiscriminatorType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.Where;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.cadastropessoas.modelo.Email;
import br.gov.capes.cadastropessoas.modelo.InstituicaoEnsino;
import br.gov.capes.cadastropessoas.modelo.PessoaJuridica;

/**
 * Entidade que representa a Pessoa
 * 
 * @author Mario Melo
 *
 */
@Entity
@Table(name="pessoa",schema="corporativo")
@Immutable
@Inheritance(strategy=InheritanceType.JOINED)
@DiscriminatorColumn(name = "tp_pessoa", discriminatorType = DiscriminatorType.STRING)
public abstract class Pessoa implements PersistDB, ICloneable<Pessoa> {
	
	private static final long serialVersionUID = -7027694210044562179L;

	/** Identificador CAPES */
	public static final long ID_CAPES = 1;
	
	/** Constante que representa se é Pessoa Física */
	public static final String TIPO_FISICA = "F";
	
	/** Constante que representa se é Pessoa Jurídica */
	public static final String TIPO_JURIDICA = "J";
	
	/** Identificador do Tipo da Instituição de Ensino */ 
	public static final String TIPO_IES = "I";

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "corporativo.sq_pessoa", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_pessoa")
	private long id;
	
	/** Nome da Pessoa */
	@Column(name="nm_pessoa")
	private String nmPessoa;
	
	/** Nome da Pessoa Fiscal */
	@Column(name="nm_pessoa_fiscal")
	private String nmPessoaFiscal;
	
	/** Tipo da pessoa */
	@Column(name="tp_pessoa")
	private char tpPessoa;
	
	/** Identetificador da pessoa base */
	@Column(name="id_pessoa_sybase")
	private Long idPessoaSybase;
	
	/** Usuário que realizou a última alteração */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Versão */
	@Column(name="nr_versao")
	private Long nrVersao;
	
	/** Data e hora da última alteração */
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Associa o Documento a uma pessoa */
	@OneToMany(fetch=FetchType.LAZY, mappedBy = "pessoa")
	private Collection<IdentificadorRegistrado> identificadoresRegistrados;
	
	/** Associa o Endereço Físico a uma pessoa */
	@OneToMany(fetch=FetchType.LAZY, mappedBy = "pessoa")
	private List<EnderecoFisico> enderecosFisicos;
	
	/** Associa o email a uma pessoa */
	@OneToMany(fetch=FetchType.LAZY, mappedBy = "pessoa")
	@Where(clause="dt_desativacao IS NULL")
	private List<CorreioEletronico> emails;
	
	/** Associa o telefone a uma pessoa */
	@OneToMany(fetch=FetchType.LAZY, mappedBy = "pessoa")
	private Collection<Telefone> telefones;
	
	/** Associa o endereço eletrônico a uma pessoa */
	@OneToMany(fetch=FetchType.LAZY, mappedBy = "pessoa")
	private Collection<EnderecoURL> enderecosURL;
	
	/** Associa o País a uma pessoa */
	@ManyToOne
	@JoinColumn(name="id_pais",nullable=false)
	private Pais pais;
	
	/** Associa o País Expedidor a uma pessoa */
	@ManyToOne
	@JoinColumn(name="id_pais_expedidor")
	private Pais paisExpedidor;
	
	/** Documento */
	@Column(name="ds_identificador_registrado")
	private String dsIdentificadorRegistrado;
	
	/** Tipo do documento */
	@ManyToOne
	@JoinColumn(name="id_tipo_identificador")
	private TipoIdentificadorRegistrado tipoIdentificador;

	/** Transient que indica o correiro eletrônico */
	@Transient
	private CorreioEletronico correioEletronico ;
	
	/** Transient que indica os documentos da pessoa */
	@Transient
	private IdentificadorRegistrado identificadorRegistrado ;
	
	/** Transient que indica o endereço físico */
	@Transient
	private EnderecoFisico enderecoFisico;
	
	/** Transient que indica os emails removidos */
	@Transient
	private Collection<CorreioEletronico> emailsRemovidos;
	
	/** Transient que representa o telefone associado a pessoa */
	@Transient 
	private Telefone telefone; 
	
	/** Transient que representa os telefones removidos */
	@Transient 
	private Collection<Telefone> telefonesRemovidos;

	/** Transient que representa os emails */
	@Transient
	private Map<Long, CorreioEletronico> mapaEmails;

	/** Transient que representa o email */
	@Transient
	private String email;

	/** Transient que presenta a titulação de pessoas */
	@Transient
	private Map<Long, TituloPessoaFisica> mapaTitulos; 

	/** Representa o papel pessooa */
	@Transient
	private PapelPessoa papel;

	/** Representa a abreviatura de nome */
	@Transient
	private NomeAbnt abreviatura;
	
	/** Número do CNPQ que vem do Lattes */
	@Transient
	private String nrCNPQLattes;
	
	/**
	 * Método que inicializa os objetos
	 */
	public void inicializarVariaveis() {
		correioEletronico = new CorreioEletronico();
		identificadorRegistrado = new IdentificadorRegistrado();
		enderecoFisico = new EnderecoFisico();
		emailsRemovidos =  new ArrayList<CorreioEletronico>();
		telefone = new Telefone();
		telefonesRemovidos = new ArrayList<Telefone>();
		mapaEmails = new HashMap<Long, CorreioEletronico>();
		email = "";
		mapaTitulos = new HashMap<Long, TituloPessoaFisica>() ;
		papel = new PapelPessoa();
		abreviatura =new NomeAbnt();		
	}
	
	/**
	 * Método que recupera a descrição do documento
	 * 
	 * @return
	 */
	public String getDescricaoNomeDocumento(){
		return getNmPessoa() + 
				" (" + getIdentificadorRegistrado().getNumeroIdentificadorRegistradoFormatado() + 
				") ";
	}
	
	/**
	 * Método que retorna o tipo de documento, se é CPF ou Passaporte
	 * 
	 * @return
	 */
	public IdentificadorRegistrado getCPFouPassaporte() {

		IdentificadorRegistrado passaporte = new IdentificadorRegistrado();
		passaporte.setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado());
		if( ! ValidatorUtil.isEmpty(identificadoresRegistrados)) {
			for(IdentificadorRegistrado ir: identificadoresRegistrados) {
				if(!ValidatorUtil.isEmpty(ir) && !ValidatorUtil.isEmpty(ir.getTipoIdentificadorRegistrado())) {
					if(ir.getTipoIdentificadorRegistrado().getId() == TipoIdentificadorRegistrado.CPF) {
						return ir;
					} else if(ir.getTipoIdentificadorRegistrado().getId() == TipoIdentificadorRegistrado.PASSAPORTE){
						passaporte = ir;
					}else if(ir.getTipoIdentificadorRegistrado().getId() == TipoIdentificadorRegistrado.IDENTIFICADOR_CAPES){
						passaporte = ir;
					} else if(ir.getTipoIdentificadorRegistrado().getId() == TipoIdentificadorRegistrado.ORCID){
						passaporte = ir;
					}
				}
			}
		}	
		return passaporte;
	}

	@Override
	public Pessoa clone(){
		return CloneUtil.clone(this);
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNmPessoa() {
		return nmPessoa;
	}

	public void setNmPessoa(String nmPessoa) {
		this.nmPessoa = nmPessoa;
	}

	public String getNmPessoaFiscal() {
		return nmPessoaFiscal;
	}

	public void setNmPessoaFiscal(String nmPessoaFiscal) {
		this.nmPessoaFiscal = nmPessoaFiscal;
	}

	/**
	 * Responsável por recuperar o nome e CPF da pessoa
	 * 
	 * @return
	 */
	public String getNomeCpf(){
		String descricao = nmPessoa;

		if(identificadorRegistrado != null)
			descricao += " (" +identificadorRegistrado.getNumeroIdentificadorRegistradoFormatado() + ")";

		return descricao;
	}

	public char getTpPessoa() {
		return tpPessoa;
	}

	public void setTpPessoa(char tpPessoa) {
		this.tpPessoa = tpPessoa;
	}

	public Long getIdPessoaSybase() {
		return idPessoaSybase;
	}

	public void setIdPessoaSybase(Long idPessoaSybase) {
		this.idPessoaSybase = idPessoaSybase;
	}

	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	public Long getNrVersao() {
		return nrVersao;
	}

	public void setNrVersao(Long nrVersao) {
		this.nrVersao = nrVersao;
	}

	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	public Pais getPais() {
		return pais;
	}

	public void setPais(Pais pais) {
		this.pais = pais;
	}

	public String getNmNacionalidade(){
		return getPais().getNmNacionalidade();
	}

	public Collection<IdentificadorRegistrado> getIdentificadoresRegistrados() {
		return identificadoresRegistrados;
	}

	public void setIdentificadoresRegistrados(
			Collection<IdentificadorRegistrado> identificadoresRegistrados) {
		this.identificadoresRegistrados = identificadoresRegistrados;
	}


	public List<EnderecoFisico> getEnderecosFisicos() {
		return enderecosFisicos;
	}


	public void setEnderecosFisicos(List<EnderecoFisico> enderecosFisicos) {
		this.enderecosFisicos = enderecosFisicos;
	}


	public CorreioEletronico getCorreioEletronico() {
		return correioEletronico;
	}


	public void setCorreioEletronico(CorreioEletronico correioEletronico) {
		this.correioEletronico = correioEletronico;
	}


	public IdentificadorRegistrado getIdentificadorRegistrado() {
		return identificadorRegistrado;
	}


	public void setIdentificadorRegistrado(IdentificadorRegistrado identificadorRegistrado) {
		this.identificadorRegistrado = identificadorRegistrado;
	}

	public List<CorreioEletronico> getEmails() {
		return emails;
	}


	public void setEmails(List<CorreioEletronico> emails) {
		this.emails = emails;
	}


	public Collection<Telefone> getTelefones() {
		return telefones;
	}


	public void setTelefones(Collection<Telefone> telefones) {
		this.telefones = telefones;
	}


	public EnderecoFisico getEnderecoFisico() {
		return enderecoFisico;
	}


	public void setEnderecoFisico(EnderecoFisico enderecoFisico) {
		this.enderecoFisico = enderecoFisico;
	}


	public Collection<CorreioEletronico> getEmailsRemovidos() {
		return emailsRemovidos;
	}


	public void setEmailsRemovidos(Collection<CorreioEletronico> emailsRemovidos) {
		this.emailsRemovidos = emailsRemovidos;
	}


	public Telefone getTelefone() {
		return telefone;
	}


	public void setTelefone(Telefone telefone) {
		this.telefone = telefone;
	}


	public Collection<Telefone> getTelefonesRemovidos() {
		return telefonesRemovidos;
	}


	public void setTelefonesRemovidos(Collection<Telefone> telefonesRemovidos) {
		this.telefonesRemovidos = telefonesRemovidos;
	}


	public Map<Long, CorreioEletronico> getMapaEmails() {
		return mapaEmails;
	}


	public void setMapaEmails(Map<Long, CorreioEletronico> mapaEmails) {
		this.mapaEmails = mapaEmails;
	}


	public Map<Long, TituloPessoaFisica> getMapaTitulos() {
		return mapaTitulos;
	}

	public void setMapaTitulos(Map<Long, TituloPessoaFisica> mapaTitulos) {
		this.mapaTitulos = mapaTitulos;
	}
	
	/**
	 * Método que retoma o email principal da pessoa
	 * 
	 * @return
	 */
	public String getEmailPrincipalMapa() {

		if( ! ValidatorUtil.isEmpty(email)) {
			return email;
		} else {

			Collection<CorreioEletronico> emailsMapa = mapaEmails.values();			
			for(CorreioEletronico e : emailsMapa) {
				if(e.isEmailPrincipal()) {
					email = e.getDsCorreioEletronico();
					break;
				}
			}

		}		

		return email;

	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public PapelPessoa getPapel() {
		return papel;
	}

	public void setPapel(PapelPessoa papel) {
		this.papel = papel;
	}

	public NomeAbnt getAbreviatura() {
		return abreviatura;
	}

	public void setAbreviatura(NomeAbnt abreviatura) {
		this.abreviatura = abreviatura;
	}
	
	public String getNrCNPQLattes() {
		return nrCNPQLattes;
	}

	public void setNrCNPQLattes(String nrCNPQLattes) {
		this.nrCNPQLattes = nrCNPQLattes;
	}

	public boolean isPessoaFisica(){
		return (getTpPessoa() == TIPO_FISICA.charAt(0));
	}
	
	public boolean isIES(){
		return (getTpPessoa() == TIPO_IES.charAt(0));
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}

	public boolean equals(Object obj) {
		if(obj == null)
			return false;

		if(obj instanceof Pessoa){
			if(this.getId() != 0)
				return ((Pessoa)obj).getId() == this.getId();
		}
		
		if(obj instanceof InstituicaoEnsino){
			if(this.getId() != 0)
				return ((InstituicaoEnsino)obj).getId() == this.getId();
		}
		
		return false;
	}

	public Pais getPaisExpedidor() {
		return paisExpedidor;
	}

	public void setPaisExpedidor(Pais paisExpedidor) {
		this.paisExpedidor = paisExpedidor;
	}

	public String getDsIdentificadorRegistrado() {
		return dsIdentificadorRegistrado;
	}
	
	/**
	 * Método que retorna o identificador registrado formatado, se existir
	 * 
	 * @return
	 */
	public String getDsIdentificadorRegistradoFormatado(){
		if(tipoIdentificador!=null && tipoIdentificador.getId() == TipoIdentificadorRegistrado.CNPJ)
			return StringUtil.formatarCnpjOutput(dsIdentificadorRegistrado);
		if(tipoIdentificador!=null && tipoIdentificador.getId() == TipoIdentificadorRegistrado.CPF)
			return StringUtil.formatarCpfOutput(dsIdentificadorRegistrado);
		return dsIdentificadorRegistrado;
	}

	public void setDsIdentificadorRegistrado(String dsIdentificadorRegistrado) {
		this.dsIdentificadorRegistrado = dsIdentificadorRegistrado;
	}

	public TipoIdentificadorRegistrado getTipoIdentificador() {
		return tipoIdentificador;
	}

	public void setTipoIdentificador(TipoIdentificadorRegistrado tipoIdentificador) {
		this.tipoIdentificador = tipoIdentificador;
	}

	public Collection<EnderecoURL> getEnderecosURL() {
		return enderecosURL;
	}

	public void setEnderecosURL(Collection<EnderecoURL> enderecosURL) {
		this.enderecosURL = enderecosURL;
	}

	public void dtoToDominio(br.gov.capes.cadastropessoas.modelo.Pessoa pessoa){
		if(pessoa == null)
			return;
		
		//Dados básicos
		if(pessoa.getId() != null && pessoa.getId() != 0)
			this.setId(pessoa.getId());
		
		if(pessoa instanceof InstituicaoEnsino){
			this.setTpPessoa(TIPO_IES.charAt(0));
		}else if(pessoa instanceof PessoaJuridica){
			this.setTpPessoa(TIPO_JURIDICA.charAt(0));
		}else{
			this.setTpPessoa(TIPO_FISICA.charAt(0));
		}
		this.setNmPessoa(pessoa.getNome());
		this.setNmPessoaFiscal(pessoa.getNomeFiscal());

		this.setDsUsuarioUltimaAlteracao(pessoa.getUsuarioUltimaAlteracao());
		this.setNrVersao(pessoa.getVersao());

		//Emails
		if(pessoa.getEmails() != null){
			this.setEmails(new ArrayList<CorreioEletronico>());
			for (Email emailDTO : pessoa.getEmails()) {
				CorreioEletronico correio = new CorreioEletronico();
				correio.dtoToDominio(emailDTO);
				this.getEmails().add(correio);
			}
		}else{
			this.setEmails(new ArrayList<CorreioEletronico>());
		}

		//Dados do identificador na pessoa
		
		if(pessoa.getPaisExpedidor() != null){
			this.setPaisExpedidor(new Pais());
			this.getPaisExpedidor().dtoToDominio(pessoa.getPaisExpedidor());
		}
		
		if( this.getTipoIdentificador() == null ) {
			this.setTipoIdentificador(new TipoIdentificadorRegistrado());
		}
		
		if(pessoa.getTipoIdentificador() != null){
			this.getTipoIdentificador().dtoToDominio(pessoa.getTipoIdentificador());
		}


		/*Identificador registrado*/
		
		
		if(this.getIdentificadorRegistrado() == null) {
			this.setIdentificadorRegistrado(new IdentificadorRegistrado());
		}
		
		if(pessoa.getIdentificadorRegistrado() != null && !pessoa.getIdentificadorRegistrado().isEmpty()) {
			this.getIdentificadorRegistrado().setNumeroIdentificadorRegistrado(pessoa.getIdentificadorRegistrado());
			this.setDsIdentificadorRegistrado(pessoa.getIdentificadorRegistrado());
			
			if(this.getTipoIdentificador().isCPF())
				this.getIdentificadorRegistrado().setPaisExpedidor(getPaisExpedidor());
		}
		
		
		//País Expedidor
		this.getIdentificadorRegistrado().setPaisExpedidor(new Pais());
		if(pessoa.getPaisExpedidor() != null){
			this.getIdentificadorRegistrado().getPaisExpedidor().dtoToDominio(pessoa.getPaisExpedidor());
		}

		//Pais
		if(pessoa.getPais() != null){
			this.setPais(new Pais());
			this.getPais().dtoToDominio(pessoa.getPais());
		}

		//Tipo		
		if(this.getIdentificadorRegistrado() != null  ) {
			this.getIdentificadorRegistrado().setTipoIdentificadorRegistrado(new br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado());
		}		
		
		if(pessoa.getTipoIdentificador() != null){
			this.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().dtoToDominio(pessoa.getTipoIdentificador());
		}

		//Lista de identificadores
		if(pessoa.getIdentificadoresRegistrados() != null && !pessoa.getIdentificadoresRegistrados().isEmpty()){
			this.setIdentificadoresRegistrados(new ArrayList<IdentificadorRegistrado>());
			for (br.gov.capes.cadastropessoas.modelo.IdentificadorRegistrado ident : pessoa.getIdentificadoresRegistrados()) {

				IdentificadorRegistrado identificador = new  IdentificadorRegistrado();
				identificador.dtoToDominio(ident);
				
				if((identificador.getTipoIdentificadorRegistrado().isCPF() || identificador.getTipoIdentificadorRegistrado().isLogin()) && ValidatorUtil.isEmpty(identificador.getPaisExpedidor()))
					identificador.setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));
				
				this.getIdentificadoresRegistrados().add(identificador);
			}
		}

		//Carregando os enderecos
		if(pessoa.getEnderecos() != null){
			this.setEnderecosFisicos(new ArrayList<EnderecoFisico>());
			for (br.gov.capes.cadastropessoas.modelo.EnderecoFisico enderecoFisico : pessoa.getEnderecos()) {
				EnderecoFisico endereco = new EnderecoFisico();
				endereco.dtoToDominio(enderecoFisico);
				this.getEnderecosFisicos().add(endereco);
			}
		}
		
		if(pessoa.getUrls() != null){
			this.setEnderecosURL(new ArrayList<EnderecoURL>());
			for (br.gov.capes.cadastropessoas.modelo.EnderecoURL enderecoURL : pessoa.getUrls()) {
				EnderecoURL endereco = new EnderecoURL();
				endereco.dtoToDominio(enderecoURL);
				this.getEnderecosURL().add(endereco);
			}
		}
		
		if(pessoa.getTelefones() != null){
			this.setTelefones(new ArrayList<Telefone>());
			for (br.gov.capes.cadastropessoas.modelo.Telefone telefoneDTO : pessoa.getTelefones()) {
				Telefone telefone = new Telefone();
				telefone.dtoToDominio(telefoneDTO);
				this.getTelefones().add(telefone);
			}
		}
	}

	public void dominioToDto(br.gov.capes.cadastropessoas.modelo.Pessoa pessoaDTO){
		//Passando dados com tipos básicos
		if(this.getId() > 0)
			pessoaDTO.setId(this.getId());

		pessoaDTO.setNome(this.getNmPessoa());
		pessoaDTO.setNomeFiscal(this.getNmPessoaFiscal());
		pessoaDTO.setVersao(getNrVersao());
		
		//Identificador Registrado
		//Seta o identificador 
		pessoaDTO.setIdentificadorRegistrado(this.getDsIdentificadorRegistrado());
		pessoaDTO.setPaisExpedidor(new br.gov.capes.cadastropessoas.modelo.Pais());
		pessoaDTO.setTipoIdentificador(new br.gov.capes.cadastropessoas.modelo.TipoIdentificadorRegistrado());
		
		if(this.getPaisExpedidor() != null)
			this.getPaisExpedidor().paisToPaisDTO(pessoaDTO.getPaisExpedidor());
		
		if(this.getTipoIdentificador() != null)
			this.getTipoIdentificador().dominioToDto(pessoaDTO.getTipoIdentificador());

		br.gov.capes.cadastropessoas.modelo.IdentificadorRegistrado identificadorDTO = new br.gov.capes.cadastropessoas.modelo.IdentificadorRegistrado();
		//Seta o hash de identificadores persistentes
		if(ValidatorUtil.isNotEmpty(this.getIdentificadoresRegistrados())){
			for (IdentificadorRegistrado identificador : this.getIdentificadoresRegistrados()) {
				identificadorDTO = new br.gov.capes.cadastropessoas.modelo.IdentificadorRegistrado();
				if(identificador != null){
					identificador.dominioToDto(identificadorDTO);
					pessoaDTO.getIdentificadoresRegistrados().add(identificadorDTO);
					
					if(identificador.getTipoIdentificadorRegistrado().isCPF()){
						pessoaDTO.setIdentificadorRegistrado(identificador.getNumeroIdentificadorRegistrado());
						identificador.getPaisExpedidor().dominioToDto(pessoaDTO.getPaisExpedidor());
						identificador.getTipoIdentificadorRegistrado().dominioToDto(pessoaDTO.getTipoIdentificador());
					}
				}
			}
		}

		if (ValidatorUtil.isEmpty(pessoaDTO.getTipoIdentificador().getId()))
			pessoaDTO.setTipoIdentificador(null);
		
		pessoaDTO.setUsuarioUltimaAlteracao(this.getDsUsuarioUltimaAlteracao());

		//Dados com objetos que precisam de transformação
		//Passadno emails
		Set<Email> listaEmailsDTO = new HashSet<Email>();
		
		if(ValidatorUtil.isNotEmpty(this.getEmails())){
			for (CorreioEletronico email : this.getEmails()) {
				if(email.getDsCorreioEletronico() != null){
					Email emailDTO = new Email();
					email.dominioToDto(emailDTO);
					listaEmailsDTO.add(emailDTO);
				}
			}
			
		}
		
//		if(this.getCorreioEletronico() != null && !listaEmailsDTO.contains(this.getCorreioEletronico())){
//			Email emailDTO = new Email();
//			this.getCorreioEletronico().dominioToDto(emailDTO);
//			listaEmailsDTO.add(emailDTO);
//		}
		
		pessoaDTO.setEmails(listaEmailsDTO);
		
		//Carregando os enderecos
		Set<br.gov.capes.cadastropessoas.modelo.EnderecoFisico> listaEnderecosDTO = new HashSet<br.gov.capes.cadastropessoas.modelo.EnderecoFisico>();
		if(this.getEnderecosFisicos() != null){
			for (EnderecoFisico enderecoFisico : this.getEnderecosFisicos()) {
				br.gov.capes.cadastropessoas.modelo.EnderecoFisico enderecoDTO = new br.gov.capes.cadastropessoas.modelo.EnderecoFisico();
				enderecoFisico.dominioToDto(enderecoDTO);
				listaEnderecosDTO.add(enderecoDTO);
			}
		}
		if(this.getEnderecoFisico() != null){
			br.gov.capes.cadastropessoas.modelo.EnderecoFisico edenrecoDTO = new br.gov.capes.cadastropessoas.modelo.EnderecoFisico();
			this.getEnderecoFisico().dominioToDto(edenrecoDTO);
			if(edenrecoDTO != null && !listaEnderecosDTO.contains(edenrecoDTO)){
				listaEnderecosDTO.add(edenrecoDTO);
			}
		}
		pessoaDTO.setEnderecos(listaEnderecosDTO);
		
		Set<br.gov.capes.cadastropessoas.modelo.EnderecoURL> listaEnderecosURLDTO = new HashSet<br.gov.capes.cadastropessoas.modelo.EnderecoURL>();
		if(this.getEnderecosURL() != null){
			for (br.gov.capes.corporativo.dominio.EnderecoURL url : this.getEnderecosURL()) {
				br.gov.capes.cadastropessoas.modelo.EnderecoURL urlDto = new br.gov.capes.cadastropessoas.modelo.EnderecoURL();
				url.dominioToDto(urlDto);
				listaEnderecosURLDTO.add(urlDto);
			}
			pessoaDTO.setUrls(listaEnderecosURLDTO);
		}
		
		//Pais
		if(this.getPais() != null){
			pessoaDTO.setPais(new br.gov.capes.cadastropessoas.modelo.Pais());
			this.getPais().paisToPaisDTO(pessoaDTO.getPais());
		}

		//Telefones
		Set<br.gov.capes.cadastropessoas.modelo.Telefone> listaTelefonesDTO = new HashSet<br.gov.capes.cadastropessoas.modelo.Telefone>();
		if(this.getTelefones() != null){
			for (Telefone telefone : this.getTelefones()) {
				br.gov.capes.cadastropessoas.modelo.Telefone telefoneDTO = new br.gov.capes.cadastropessoas.modelo.Telefone();
				telefone.dominioToDto(telefoneDTO);
				listaTelefonesDTO.add(telefoneDTO);
			}
			pessoaDTO.setTelefones(listaTelefonesDTO);
		}
	}

}